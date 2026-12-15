package com.example.ai

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

private const val COACH_TAG = "HolyMolyPlayCoach"
// Fast-first model ordering for low-latency live kid play:
// gemini-3.5-flash-lite (ThinkingLevel.MINIMAL) responds in ~1-2s; automatic failover to gemini-4-hydrogen (ThinkingLevel.LOW).
private const val COACH_FAST_MODEL = "gemini-3.5-flash-lite"
private const val COACH_FALLBACK_MODEL = "gemini-4-hydrogen"
private const val COACH_FAST_TIMEOUT_MS = 14_000L
private const val COACH_FALLBACK_TIMEOUT_MS = 24_000L

private const val PREFS_ENGLISH_COACH = "adam_english_coach_prefs"
private const val KEY_ENGLISH_PROGRESS = "adam_english_progress_json"

private const val CAPTURE_SAMPLE_RATE_HZ = 16_000
private const val UPLOAD_SAMPLE_RATE_HZ = 8_000 // 2x smaller WAV payload -> much faster upload & audio tokenization
private const val MAX_RECORD_SECONDS = 11
private const val MIN_AUDIO_PCM_BYTES = CAPTURE_SAMPLE_RATE_HZ * 2 / 3 // ~0.33s minimum speech
private const val VAD_SILENCE_STOP_MS = 1_050L // Auto-stop ~1.05s after Adam pauses speaking (no 2nd tap!)
private const val VAD_MIN_SPEECH_MS = 420L
private const val VAD_NO_SPEECH_TIMEOUT_MS = 6_500L
private const val VAD_CALIBRATION_MS = 180L

private val COACH_TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val COACH_NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val COACH_TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

private val BUDDY_THINKING_LINES = listOf(
    "Holy Moly is giggling…",
    "Ooh, magic ears tuning in…",
    "Catching your super words…"
)

/**
 * Playful Best-Friend Voice Engine for 6-year-old Zayn Adam powered by Holy Moly + Firebase AI Logic:
 * - Hands-free Voice Activity Detection (VAD): Adam taps once, talks naturally, and as soon as he
 *   pauses (~1.05s) Holy Moly automatically stops listening and replies immediately — no 2nd tap!
 * - Ultra-low-latency pipeline: Trims silence, downsamples speech to crisp 8kHz mono WAV (3x–4x smaller),
 *   uses `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`) with compact schemas + automatic failover to
 *   `gemini-4-hydrogen` (`ThinkingLevel.LOW`), and pre-warms Android TTS so Holy Moly speaks instantly.
 * - Pure play, zero classroom/teacher vibe: Holy Moly reacts like an excited best friend!
 */
class AdamEnglishCoachManager(
    private val appContext: Context,
    private val scope: CoroutineScope,
    private val onAwardFamilyStars: (Int) -> Unit = {}
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val _uiState = MutableStateFlow(AdamEnglishUiState())
    val uiState: StateFlow<AdamEnglishUiState> = _uiState.asStateFlow()

    private val isRecordingFlag = AtomicBoolean(false)
    private var recordingJob: Job? = null
    private var analysisJob: Job? = null
    private var challengeGenJob: Job? = null
    private var recordedPcmBuffer: ByteArrayOutputStream? = null

    @Volatile
    private var ttsEngine: TextToSpeech? = null
    @Volatile
    private var ttsReady: Boolean = false

    init {
        // Hydrate saved stars/streak off the Main Thread
        scope.launch(Dispatchers.IO) {
            val prefs = appContext.getSharedPreferences(PREFS_ENGLISH_COACH, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_ENGLISH_PROGRESS, null) ?: return@launch
            val decoded = runCatching { json.decodeFromString<AdamEnglishProgress>(raw) }.getOrNull()
                ?: return@launch
            _uiState.update { it.copy(progress = decoded) }
        }
        // Pre-warm TTS engine early so Holy Moly's very first reply speaks with zero cold-start delay
        scope.launch(Dispatchers.Main) {
            warmUpTts()
        }
    }

    // =========================================================================
    // COMPACT LOW-LATENCY JSON SCHEMAS & LAZY GEMINI MODELS
    // =========================================================================

    private val grammarSchema = Schema.obj(
        properties = mapOf(
            "heard" to Schema.string(description = "Exact English words Adam spoke."),
            "ok" to Schema.boolean(description = "True if natural English for a 6yo; false if a word needs a smooth fix."),
            "fix" to Schema.string(description = "Smooth natural version of Adam's sentence."),
            "reply" to Schema.string(description = "1 super short, excited best-friend sentence from Holy Moly to Adam (max 16 words). Never sound like a teacher or mention grammar!"),
            "tip" to Schema.string(description = "Tiny playful 5-10 word friend spark (no school words!)."),
            "bonus" to Schema.string(description = "Optional short fun superhero upgrade line (empty if not needed).")
        )
    )

    private val claritySchema = Schema.obj(
        properties = mapOf(
            "heard" to Schema.string(description = "What Adam's voice sounded like."),
            "score" to Schema.integer(description = "Speech clarity 0-100."),
            "stars" to Schema.integer(description = "1, 2, or 3 stars (3 for >=80, 2 for 58-79, 1 for <58)."),
            "pace" to Schema.enumeration(
                values = listOf("JUST_RIGHT", "TOO_FAST", "SUPER_CAREFUL"),
                description = "TOO_FAST if rushed like a cheetah, JUST_RIGHT or SUPER_CAREFUL if smooth like a turtle."
            ),
            "paceNote" to Schema.string(description = "Tiny 6-12 word playful turtle-vs-cheetah line."),
            "cheer" to Schema.string(description = "1 joyful best-friend cheer from Holy Moly to Adam (max 16 words)."),
            "tip" to Schema.string(description = "1 playful 6-12 word game tip (no clinical/school words)."),
            "words" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "w" to Schema.string(description = "Target word."),
                        "clear" to Schema.boolean(description = "True if clearly spoken."),
                        "syl" to Schema.string(description = "Syllables like 'Spi·der·Man'.")
                    )
                ),
                description = "Each word in the target sentence."
            )
        )
    )

    private val freshChallengesSchema = Schema.obj(
        properties = mapOf(
            "challenges" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "emoji" to Schema.string(description = "1 fun emoji."),
                        "targetSentence" to Schema.string(description = "Fun 6-8 word Spider-Man/Papa Pig/dino/rocket sentence."),
                        "syllableGuide" to Schema.string(description = "Syllables separated by ' • '."),
                        "focusSound" to Schema.string(description = "Short 2-word fun game badge."),
                        "mouthTip" to Schema.string(description = "1 short playful cue."),
                        "difficulty" to Schema.integer(description = "1, 2, or 3.")
                    )
                ),
                description = "Exactly 3 fun adventure sentences."
            )
        )
    )

    private fun buddyPlaySystemInstruction(): String = """
        You are HOLY MOLY — the goofy, loving, super excited best friend of 6-year-old ZAYN ADAM!
        Adam loves Spider-Man, Papa Pig, dinosaurs, space rockets, and Vapi & Ummi.
        CRITICAL RULE: NEVER sound like a teacher, school, or parent correcting homework. NEVER use words like "grammar", "correct", "mistake", "wrong", "verb", or "rule".
        You are just his buddy playing a fun talking game!
        - Transcribe Adam's EXACT spoken words in `heard`.
        - If his English sounds natural (`ok = true`): cheer excitedly like a best friend ("Woohoo Adam! That rocket sounds epic!") and suggest a fun `bonus` line.
        - If a word was off (like "goed", "he don't", "Spider-Man are fast", missing "is/a"): set `ok = false`, put the smooth natural version in `fix`, and react enthusiastically to his cool idea FIRST before playfully inviting him to say it the superhero way (e.g., "Haha awesome Adam! Say it like a hero with me: 'Spider-Man went fast!'").
        - Keep EVERY string super brief so you reply lightning fast!
        - If silent or only noise, set `ok = false`, `heard = ""`, and playfully say "Whoa my magic ears missed that, Adam! Tell me again!"
    """.trimIndent()

    private fun turtleTalkSystemInstruction(): String = """
        You are HOLY MOLY — 6-year-old ZAYN ADAM's playful best friend playing the "Turtle Talk" game!
        Adam talks super fast when excited, so in this game you pretend a sneaky Cheetah tries to rush his words while Super Turtle helps every word pop out bright and clear!
        CRITICAL RULE: NEVER sound like a teacher or speech therapist. NEVER mention "pronunciation", "articulation", or "clarity test". Just be a cheering buddy!
        - Listen to Adam's REAL audio saying the target sentence.
        - Mark each target word honestly (`clear = true` if crisp, `false` if rushed/blurred).
        - Set `pace` to `TOO_FAST` if he zoomed like a cheetah, or `JUST_RIGHT`/`SUPER_CAREFUL` if smooth like a turtle.
        - Keep EVERY string ultra-short, cheerful, and playful!
    """.trimIndent()

    private fun createSchemaModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        systemPrompt: String,
        maxTokens: Int = 1024
    ): GenerativeModel = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content { text(systemPrompt) }
    )

    private val fastGrammarModel by lazy {
        createSchemaModel(COACH_FAST_MODEL, ThinkingLevel.MINIMAL, grammarSchema, buddyPlaySystemInstruction(), maxTokens = 1024)
    }
    private val fallbackGrammarModel by lazy {
        createSchemaModel(COACH_FALLBACK_MODEL, ThinkingLevel.LOW, grammarSchema, buddyPlaySystemInstruction(), maxTokens = 2048)
    }

    private val fastClarityModel by lazy {
        createSchemaModel(COACH_FAST_MODEL, ThinkingLevel.MINIMAL, claritySchema, turtleTalkSystemInstruction(), maxTokens = 1536)
    }
    private val fallbackClarityModel by lazy {
        createSchemaModel(COACH_FALLBACK_MODEL, ThinkingLevel.LOW, claritySchema, turtleTalkSystemInstruction(), maxTokens = 2048)
    }

    private val fastChallengeGenModel by lazy {
        createSchemaModel(
            COACH_FAST_MODEL,
            ThinkingLevel.MINIMAL,
            freshChallengesSchema,
            "Create 3 super fun 6-to-8 word adventure lines for 6-year-old Zayn Adam starring Spider-Man, Papa Pig, dinosaurs, or rockets.",
            maxTokens = 1536
        )
    }
    private val fallbackChallengeGenModel by lazy {
        createSchemaModel(
            COACH_FALLBACK_MODEL,
            ThinkingLevel.LOW,
            freshChallengesSchema,
            "Create 3 super fun 6-to-8 word adventure lines for 6-year-old Zayn Adam starring Spider-Man, Papa Pig, dinosaurs, or rockets.",
            maxTokens = 2048
        )
    }

    // =========================================================================
    // UI ACTIONS & STATE SELECTION
    // =========================================================================

    fun selectMode(mode: EnglishCoachMode) {
        if (_uiState.value.isRecording) cancelRecording()
        stopCoachSpeech()
        _uiState.update {
            it.copy(
                activeMode = mode,
                errorMessage = null
            )
        }
    }

    fun selectGrammarMission(mission: GrammarMissionPrompt) {
        _uiState.update {
            it.copy(
                selectedMission = mission,
                retryTargetSentence = null,
                errorMessage = null
            )
        }
    }

    fun updateTypedSentenceDraft(text: String) {
        _uiState.update { it.copy(typedSentenceDraft = text.take(180)) }
    }

    fun startRetryMagicSentence(targetSentence: String) {
        stopCoachSpeech()
        _uiState.update {
            it.copy(
                retryTargetSentence = targetSentence,
                errorMessage = null
            )
        }
        // Start hands-free listening immediately on that single tap so Adam never needs a 2nd tap!
        startRecording()
    }

    fun clearRetryTarget() {
        _uiState.update { it.copy(retryTargetSentence = null) }
    }

    fun selectClarityCategory(category: ClarityDrillCategory) {
        if (_uiState.value.isRecording) cancelRecording()
        stopCoachSpeech()
        _uiState.update { state ->
            val firstInCategory = state.clarityChallenges.firstOrNull { it.categoryName == category.name }
            state.copy(
                selectedClarityCategory = category,
                selectedClarityChallengeId = firstInCategory?.id ?: state.selectedClarityChallengeId,
                latestClarityResult = null,
                errorMessage = null
            )
        }
    }

    fun selectClarityChallenge(challengeId: String) {
        if (_uiState.value.isRecording) cancelRecording()
        stopCoachSpeech()
        _uiState.update {
            it.copy(
                selectedClarityChallengeId = challengeId,
                latestClarityResult = null,
                errorMessage = null
            )
        }
    }

    fun nextClarityChallenge() {
        val state = _uiState.value
        val list = state.filteredClarityChallenges
        if (list.isEmpty()) return
        val idx = list.indexOfFirst { it.id == state.selectedClarityChallengeId }
        val next = list[(idx + 1) % list.size]
        selectClarityChallenge(next.id)
    }

    fun toggleAutoSpeakCoach() {
        val next = !_uiState.value.autoSpeakCoach
        if (!next) stopCoachSpeech()
        _uiState.update { it.copy(autoSpeakCoach = next) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // =========================================================================
    // HANDS-FREE VOICE CAPTURE WITH SMART PAUSE AUTO-STOP (VAD)
    // =========================================================================

    @SuppressLint("MissingPermission")
    fun startRecording() {
        if (isRecordingFlag.get() || _uiState.value.isAnalyzing) return
        stopCoachSpeech()

        val minBuf = AudioRecord.getMinBufferSize(
            CAPTURE_SAMPLE_RATE_HZ,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuf <= 0) {
            _uiState.update {
                it.copy(errorMessage = "Oops! Mic isn't ready right now. You can type a fun message below!")
            }
            return
        }

        val bufferSize = maxOf(minBuf * 2, CAPTURE_SAMPLE_RATE_HZ / 2)
        val recorder = runCatching {
            AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                CAPTURE_SAMPLE_RATE_HZ,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize
            )
        }.getOrNull()

        if (recorder == null || recorder.state != AudioRecord.STATE_INITIALIZED) {
            runCatching { recorder?.release() }
            _uiState.update {
                it.copy(errorMessage = "Couldn't wake up the mic. Check mic permission and tap Holy Moly again!")
            }
            return
        }

        val pcmOut = ByteArrayOutputStream(CAPTURE_SAMPLE_RATE_HZ * 2 * 5)
        recordedPcmBuffer = pcmOut
        isRecordingFlag.set(true)

        _uiState.update {
            it.copy(
                isRecording = true,
                hasDetectedVoice = false,
                micAmplitude = 0.08f,
                recordingSeconds = 0,
                errorMessage = null
            )
        }

        recordingJob?.cancel()
        recordingJob = scope.launch(Dispatchers.IO) {
            val startMs = System.currentTimeMillis()
            // 640 samples @ 16kHz = 40ms snappy VAD frames
            val chunk = ShortArray(640)
            val byteChunk = ByteArray(chunk.size * 2)

            var ambientSum = 0.0
            var ambientFrames = 0
            var ambientNoiseFloor = 0.025

            var hasSpeech = false
            var firstSpeechMs = 0L
            var lastVoiceMs = 0L
            var speechStartByte = 0
            var speechEndByte = 0
            var autoSubmit = false
            var timedOutWithoutSpeech = false

            try {
                recorder.startRecording()
                while (isActive && isRecordingFlag.get()) {
                    val read = recorder.read(chunk, 0, chunk.size)
                    if (read > 0) {
                        var sumSq = 0.0
                        for (i in 0 until read) {
                            val s = chunk[i].toInt()
                            sumSq += s * s
                            byteChunk[i * 2] = (s and 0xFF).toByte()
                            byteChunk[i * 2 + 1] = ((s shr 8) and 0xFF).toByte()
                        }
                        val beforeWritePos = pcmOut.size()
                        pcmOut.write(byteChunk, 0, read * 2)

                        val nowMs = System.currentTimeMillis()
                        val elapsedMs = nowMs - startMs
                        val rmsNorm = sqrt(sumSq / read) / 14000.0
                        val level = rmsNorm.toFloat().coerceIn(0.05f, 1.0f)

                        if (elapsedMs <= VAD_CALIBRATION_MS) {
                            ambientSum += rmsNorm
                            ambientFrames++
                            ambientNoiseFloor = (ambientSum / ambientFrames).coerceIn(0.012, 0.14)
                        } else {
                            val startThreshold = max(ambientNoiseFloor * 2.5, 0.048)
                            val continueThreshold = max(ambientNoiseFloor * 1.85, 0.035)
                            val isVoiced = if (hasSpeech) rmsNorm >= continueThreshold else rmsNorm >= startThreshold

                            if (isVoiced) {
                                if (!hasSpeech) {
                                    hasSpeech = true
                                    firstSpeechMs = nowMs
                                    // Keep ~280ms pre-roll so the first syllable is never clipped
                                    val preRollBytes = (CAPTURE_SAMPLE_RATE_HZ * 2 * 280 / 1000) and 0xFFFFFFFE.toInt()
                                    speechStartByte = max(0, beforeWritePos - preRollBytes)
                                }
                                lastVoiceMs = nowMs
                                speechEndByte = pcmOut.size()
                            } else if (!hasSpeech) {
                                // Smoothly adapt background floor while waiting
                                ambientNoiseFloor = (ambientNoiseFloor * 0.94 + rmsNorm * 0.06).coerceIn(0.012, 0.14)
                            }
                        }

                        val elapsedSec = (elapsedMs / 1000L).toInt()
                        _uiState.update {
                            it.copy(
                                micAmplitude = it.micAmplitude * 0.40f + level * 0.60f,
                                recordingSeconds = elapsedSec,
                                hasDetectedVoice = hasSpeech
                            )
                        }

                        // HANDS-FREE AUTO-STOP #1: Adam finished speaking and paused ~1.05s!
                        if (hasSpeech &&
                            (nowMs - firstSpeechMs) >= VAD_MIN_SPEECH_MS &&
                            (nowMs - lastVoiceMs) >= VAD_SILENCE_STOP_MS
                        ) {
                            autoSubmit = true
                            isRecordingFlag.set(false)
                            break
                        }

                        // HANDS-FREE AUTO-STOP #2: Nobody spoke within 6.5s
                        if (!hasSpeech && elapsedMs >= VAD_NO_SPEECH_TIMEOUT_MS) {
                            timedOutWithoutSpeech = true
                            isRecordingFlag.set(false)
                            break
                        }

                        // Safety cap at MAX_RECORD_SECONDS
                        if (elapsedSec >= MAX_RECORD_SECONDS) {
                            autoSubmit = hasSpeech
                            timedOutWithoutSpeech = !hasSpeech
                            isRecordingFlag.set(false)
                            break
                        }
                    } else {
                        delay(10L)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(COACH_TAG, "Audio capture error", e)
            } finally {
                runCatching {
                    if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                        recorder.stop()
                    }
                }
                runCatching { recorder.release() }
                isRecordingFlag.set(false)
                _uiState.update {
                    it.copy(isRecording = false, hasDetectedVoice = false, micAmplitude = 0f)
                }

                if (timedOutWithoutSpeech) {
                    recordedPcmBuffer = null
                    _uiState.update {
                        it.copy(errorMessage = "Holy Moly didn't hear you yet! Tap the mic and tell me your idea!")
                    }
                } else if (autoSubmit) {
                    val fullPcm = pcmOut.toByteArray()
                    recordedPcmBuffer = null
                    val trimmedPcm = trimSpeechWindow(fullPcm, speechStartByte, speechEndByte)
                    submitRecordedAudio(trimmedPcm)
                }
            }
        }
    }

    fun stopRecordingAndEvaluate() {
        if (!isRecordingFlag.get()) return
        isRecordingFlag.set(false)
        val jobToJoin = recordingJob
        scope.launch(Dispatchers.IO) {
            runCatching { jobToJoin?.join() }
            val pcmBytes = recordedPcmBuffer?.toByteArray() ?: ByteArray(0)
            recordedPcmBuffer = null
            if (pcmBytes.isNotEmpty()) {
                submitRecordedAudio(pcmBytes)
            }
        }
    }

    fun cancelRecording() {
        isRecordingFlag.set(false)
        recordingJob?.cancel()
        recordingJob = null
        recordedPcmBuffer = null
        _uiState.update {
            it.copy(isRecording = false, hasDetectedVoice = false, micAmplitude = 0f, recordingSeconds = 0)
        }
    }

    private fun trimSpeechWindow(fullPcm: ByteArray, startByte: Int, endByte: Int): ByteArray {
        if (fullPcm.size <= MIN_AUDIO_PCM_BYTES || endByte <= startByte) return fullPcm
        // Keep ~240ms tail padding so final consonants (-t, -d, -s) are crystal clear
        val tailPadBytes = (CAPTURE_SAMPLE_RATE_HZ * 2 * 240 / 1000) and 0xFFFFFFFE.toInt()
        val safeStart = startByte.coerceIn(0, fullPcm.size - 2) and 0xFFFFFFFE.toInt()
        val safeEnd = min(fullPcm.size, endByte + tailPadBytes) and 0xFFFFFFFE.toInt()
        if (safeEnd - safeStart < MIN_AUDIO_PCM_BYTES) return fullPcm
        return fullPcm.copyOfRange(safeStart, safeEnd)
    }

    private fun submitRecordedAudio(pcmBytes: ByteArray) {
        if (pcmBytes.size < MIN_AUDIO_PCM_BYTES) {
            _uiState.update {
                it.copy(errorMessage = "Whoa, that was super fast! Tap and tell Holy Moly your whole idea!")
            }
            return
        }
        // Downsample 16kHz -> 8kHz mono (2x smaller payload, still crisp for voice -> much lower latency!)
        val compactPcm = downsample16kTo8k(pcmBytes)
        val wavBytes = encodePcm16ToWav(compactPcm, UPLOAD_SAMPLE_RATE_HZ)
        when (_uiState.value.activeMode) {
            EnglishCoachMode.GRAMMAR_HERO -> evaluateGrammarAudio(wavBytes)
            EnglishCoachMode.CLEAR_VOICE -> evaluateClarityAudio(wavBytes)
        }
    }

    // =========================================================================
    // FEATURE 1: SAY & PLAY (PLAYFUL BUDDY GRAMMAR GAME)
    // =========================================================================

    fun submitTypedGrammarSentence() {
        val sentence = _uiState.value.typedSentenceDraft.trim()
        if (sentence.isEmpty() || _uiState.value.isAnalyzing) return
        _uiState.update { it.copy(typedSentenceDraft = "") }
        evaluateGrammarInternal(wavBytes = null, typedSentence = sentence)
    }

    private fun evaluateGrammarAudio(wavBytes: ByteArray) {
        evaluateGrammarInternal(wavBytes = wavBytes, typedSentence = null)
    }

    private fun evaluateGrammarInternal(wavBytes: ByteArray?, typedSentence: String?) {
        val state = _uiState.value
        val mission = state.selectedMission
        val retryTarget = state.retryTargetSentence

        analysisJob?.cancel()
        analysisJob = scope.launch {
            _uiState.update {
                it.copy(
                    isAnalyzing = true,
                    analyzingHint = BUDDY_THINKING_LINES.random(),
                    errorMessage = null
                )
            }
            try {
                val promptText = buildString {
                    append("Topic: ${mission.title}. ")
                    if (!retryTarget.isNullOrBlank()) {
                        append("Adam is echoing the fun line: \"$retryTarget\". ")
                    }
                    if (wavBytes != null) {
                        append("Listen to Adam's audio and reply as his best friend Holy Moly in JSON.")
                    } else {
                        append("Adam said: \"${typedSentence.orEmpty()}\". Reply as his best friend Holy Moly in JSON.")
                    }
                }

                val requestContent = content {
                    if (wavBytes != null) {
                        inlineData(wavBytes, "audio/wav")
                    }
                    text(promptText)
                }

                val rawJson = runWithCoachFallback(fastGrammarModel, fallbackGrammarModel) { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(requestContent).collect { chunk ->
                        chunk.text?.let { if (it.isNotEmpty()) buffer.append(it) }
                    }
                    buffer.toString()
                }

                if (rawJson.isBlank()) {
                    _uiState.update {
                        it.copy(
                            isAnalyzing = false,
                            errorMessage = "Holy Moly missed that! Tap and tell me again!"
                        )
                    }
                    return@launch
                }

                val root = JSONObject(rawJson)
                val heard = root.optString("heard", typedSentence.orEmpty()).trim()
                val isCorrect = root.optBoolean("ok", false) && heard.isNotBlank()
                val corrected = root.optString("fix", heard).trim().ifBlank { heard }
                val reply = root.optString("reply", "").trim().ifBlank {
                    if (isCorrect) "Woohoo Adam! That sounded awesome!"
                    else "Haha cool idea Adam! Try saying it with me!"
                }
                val ruleTip = root.optString("tip", "").trim()
                val bonus = root.optString("bonus", "").trim()

                val isRetryWin = !retryTarget.isNullOrBlank() && isCorrect
                val earnedStars = when {
                    heard.isBlank() -> 0
                    isRetryWin -> 10
                    isCorrect -> 15
                    else -> 5
                }

                val result = GrammarEvaluationResult(
                    id = "gram_${UUID.randomUUID().toString().take(8)}",
                    heardSentence = heard.ifBlank { "(My magic ears missed that!)" },
                    isGrammarCorrect = isCorrect,
                    correctedSentence = corrected,
                    holyMolyReply = reply,
                    simpleRuleTip = ruleTip,
                    upgradedBonusSentence = bonus,
                    starsEarned = earnedStars,
                    isRetrySuccess = isRetryWin,
                    usedAudio = wavBytes != null
                )

                val updatedProgress = updateProgressLocked(
                    starsDelta = earnedStars,
                    wonGrammar = isCorrect,
                    resetStreak = !isCorrect && heard.isNotBlank() && retryTarget.isNullOrBlank()
                )

                _uiState.update { current ->
                    val nextRecent = if (heard.isNotBlank()) {
                        (listOf(result) + current.recentGrammarWins).take(6)
                    } else {
                        current.recentGrammarWins
                    }
                    current.copy(
                        isAnalyzing = false,
                        progress = updatedProgress,
                        latestGrammarResult = result,
                        recentGrammarWins = nextRecent,
                        retryTargetSentence = if (isCorrect) null else current.retryTargetSentence,
                        celebrationBurstId = if (isCorrect) System.currentTimeMillis() else current.celebrationBurstId,
                        errorMessage = null
                    )
                }

                if (_uiState.value.autoSpeakCoach) {
                    val spokenFeedback = if (isCorrect) {
                        reply
                    } else if (corrected.isNotBlank() && heard.isNotBlank() && !reply.contains(corrected, ignoreCase = true)) {
                        "$reply $corrected"
                    } else {
                        reply
                    }
                    speakCoachFeedback(spokenFeedback, slow = false)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(COACH_TAG, "Buddy voice reply timed out", e)
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        errorMessage = "Holy Moly got distracted by a butterfly! Tap and tell me again!"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(COACH_TAG, "Buddy evaluation failed", e)
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        errorMessage = formatFriendlyAiError(e, "Oops, Holy Moly couldn't hear that just now.")
                    )
                }
            }
        }
    }

    // =========================================================================
    // FEATURE 2: TURTLE TALK (PLAYFUL SMOOTH-VOICE GAME)
    // =========================================================================

    private fun evaluateClarityAudio(wavBytes: ByteArray) {
        val challenge = _uiState.value.activeClarityChallenge
        analysisJob?.cancel()
        analysisJob = scope.launch {
            _uiState.update {
                it.copy(
                    isAnalyzing = true,
                    analyzingHint = "Racing the turtle…",
                    errorMessage = null
                )
            }
            try {
                val promptText = "Target line: \"${challenge.targetSentence}\". Listen to Adam's audio and score the Turtle Talk game in JSON."

                val requestContent = content {
                    inlineData(wavBytes, "audio/wav")
                    text(promptText)
                }

                val rawJson = runWithCoachFallback(fastClarityModel, fallbackClarityModel) { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(requestContent).collect { chunk ->
                        chunk.text?.let { if (it.isNotEmpty()) buffer.append(it) }
                    }
                    buffer.toString()
                }

                if (rawJson.isBlank()) {
                    _uiState.update {
                        it.copy(
                            isAnalyzing = false,
                            errorMessage = "My magic ears missed that! Tap and try once more!"
                        )
                    }
                    return@launch
                }

                val root = JSONObject(rawJson)
                val heard = root.optString("heard", "").trim()
                val score = root.optInt("score", 72).coerceIn(0, 100)
                val stars = root.optInt("stars", if (score >= 80) 3 else if (score >= 58) 2 else 1)
                    .coerceIn(1, 3)
                val paceLabel = root.optString("pace", "JUST_RIGHT").uppercase()
                    .takeIf { it in setOf("JUST_RIGHT", "TOO_FAST", "SUPER_CAREFUL") }
                    ?: "JUST_RIGHT"
                val paceFeedback = root.optString("paceNote", "Smooth turtle cruising, Adam!").trim()
                val cheer = root.optString("cheer", "Woohoo Adam, super turtle voice!").trim()
                val mouthTip = root.optString("tip", challenge.mouthTip).trim()

                val wordsArray = root.optJSONArray("words")
                val wordFeedbacks = buildList {
                    if (wordsArray != null) {
                        for (i in 0 until wordsArray.length()) {
                            val item = wordsArray.optJSONObject(i) ?: continue
                            val w = item.optString("w", "").trim()
                            if (w.isNotEmpty()) {
                                val clear = item.optBoolean("clear", true)
                                add(
                                    WordClarityFeedback(
                                        word = w,
                                        isClear = clear,
                                        syllables = item.optString("syl", w).trim().ifBlank { w },
                                        coachTip = if (clear) "Boom! Holy Moly caught this bubble!" else "Tap to hear Holy Moly say it slow!"
                                    )
                                )
                            }
                        }
                    }
                }.ifEmpty {
                    challenge.targetSentence.split(" ").filter { it.isNotBlank() }.map { word ->
                        WordClarityFeedback(
                            word = word,
                            isClear = score >= 75,
                            syllables = word,
                            coachTip = challenge.mouthTip
                        )
                    }
                }

                val earnedStars = when (stars) {
                    3 -> 20
                    2 -> 12
                    else -> 6
                }
                val mastered = score >= 80

                val result = ClarityEvaluationResult(
                    id = "clar_${UUID.randomUUID().toString().take(8)}",
                    targetSentence = challenge.targetSentence,
                    heardTranscript = heard.ifBlank { "(Listening…)" },
                    clarityScore = score,
                    starRating = stars,
                    paceLabel = paceLabel,
                    paceFeedback = paceFeedback,
                    holyMolyCheer = cheer,
                    mouthTip = mouthTip,
                    wordResults = wordFeedbacks,
                    starsEarned = earnedStars
                )

                val updatedProgress = updateProgressLocked(
                    starsDelta = earnedStars,
                    wonClarity = mastered,
                    masteredChallengeId = if (mastered) challenge.id else null
                )

                _uiState.update { current ->
                    current.copy(
                        isAnalyzing = false,
                        progress = updatedProgress,
                        latestClarityResult = result,
                        celebrationBurstId = if (stars >= 3) System.currentTimeMillis() else current.celebrationBurstId,
                        errorMessage = null
                    )
                }

                if (_uiState.value.autoSpeakCoach) {
                    speakCoachFeedback("$cheer $paceFeedback", slow = false)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(COACH_TAG, "Turtle Talk timed out", e)
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        errorMessage = "The turtle took a nap! Tap and try once more!"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(COACH_TAG, "Turtle Talk evaluation failed", e)
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        errorMessage = formatFriendlyAiError(e, "Oops, couldn't play that round right now.")
                    )
                }
            }
        }
    }

    /**
     * Generates 3 brand-new fun Turtle Talk adventure lines for the selected theme.
     */
    fun generateFreshClarityChallenges() {
        if (_uiState.value.isGeneratingChallenges) return
        val category = _uiState.value.selectedClarityCategory
        challengeGenJob?.cancel()
        challengeGenJob = scope.launch {
            _uiState.update { it.copy(isGeneratingChallenges = true, errorMessage = null) }
            try {
                val prompt = "Make 3 brand-new fun 6-to-8 word adventure lines for Adam in theme '${category.label}' (${category.description})."

                val rawJson = runWithCoachFallback(fastChallengeGenModel, fallbackChallengeGenModel) { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        chunk.text?.let { if (it.isNotEmpty()) buffer.append(it) }
                    }
                    buffer.toString()
                }

                val root = JSONObject(rawJson)
                val arr = root.optJSONArray("challenges")
                val generated = buildList {
                    if (arr != null) {
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            val sentence = obj.optString("targetSentence", "").trim()
                            if (sentence.isNotBlank()) {
                                add(
                                    ClarityChallenge(
                                        id = "gen_${UUID.randomUUID().toString().take(8)}",
                                        categoryName = category.name,
                                        emoji = obj.optString("emoji", "✨").trim().ifBlank { "✨" },
                                        targetSentence = sentence,
                                        syllableGuide = obj.optString("syllableGuide", sentence).trim(),
                                        focusSound = obj.optString("focusSound", category.label).trim(),
                                        mouthTip = obj.optString("mouthTip", "Go smooth like a floating turtle!").trim(),
                                        difficulty = obj.optInt("difficulty", 2).coerceIn(1, 3)
                                    )
                                )
                            }
                        }
                    }
                }

                if (generated.isNotEmpty()) {
                    _uiState.update { state ->
                        val others = state.clarityChallenges.filter { it.categoryName != category.name }
                        val combined = generated + state.clarityChallenges.filter { it.categoryName == category.name }.take(3) + others
                        state.copy(
                            isGeneratingChallenges = false,
                            clarityChallenges = combined,
                            selectedClarityChallengeId = generated.first().id,
                            latestClarityResult = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isGeneratingChallenges = false,
                            errorMessage = "Couldn't cook up new lines right now. Try again!"
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(COACH_TAG, "Generating fresh lines failed", e)
                _uiState.update {
                    it.copy(
                        isGeneratingChallenges = false,
                        errorMessage = formatFriendlyAiError(e, "Couldn't cook up new lines right now.")
                    )
                }
            }
        }
    }

    // =========================================================================
    // WARM PRE-WARMED BUDDY VOICE (INSTANT TTS PLAYBACK)
    // =========================================================================

    private fun warmUpTts() {
        if (ttsEngine != null) return
        runCatching {
            lateinit var created: TextToSpeech
            created = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    runCatching { created.language = Locale.US }
                    ttsReady = true
                }
            }
            ttsEngine = created
        }
    }

    fun speakSlowAndClear(text: String) {
        speakCoachFeedback(text, slow = true)
    }

    fun speakSingleWordSlowly(word: String) {
        val clean = word.replace(Regex("[^A-Za-z0-9'\\- ]"), "").trim()
        if (clean.isNotEmpty()) {
            speakCoachFeedback(clean, slow = true, ultraSlow = true)
        }
    }

    fun speakCoachFeedback(text: String, slow: Boolean, ultraSlow: Boolean = false) {
        val clean = text
            .replace(Regex("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF]+"), " ")
            .replace("·", "")
            .replace("•", ", ")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (clean.isEmpty()) return

        val rate = when {
            ultraSlow -> 0.65f
            slow -> 0.74f
            else -> 0.98f
        }
        val pitch = if (slow) 1.06f else 1.14f
        val utteranceId = "holy_moly_buddy_${System.currentTimeMillis()}"

        fun enqueue(tts: TextToSpeech) {
            runCatching {
                tts.stop()
                tts.setPitch(pitch)
                tts.setSpeechRate(rate)
                tts.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(id: String?) {
                        scope.launch(Dispatchers.Main) {
                            _uiState.update { it.copy(isCoachSpeaking = true) }
                        }
                    }

                    override fun onDone(id: String?) {
                        scope.launch(Dispatchers.Main) {
                            _uiState.update { it.copy(isCoachSpeaking = false) }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(id: String?) {
                        scope.launch(Dispatchers.Main) {
                            _uiState.update { it.copy(isCoachSpeaking = false) }
                        }
                    }
                })
                tts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            }.onFailure {
                Log.w(COACH_TAG, "TTS speak failed", it)
            }
        }

        val existing = ttsEngine
        if (existing != null && ttsReady) {
            enqueue(existing)
            return
        }

        scope.launch(Dispatchers.Main) {
            runCatching {
                lateinit var created: TextToSpeech
                created = TextToSpeech(appContext) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        runCatching { created.language = Locale.US }
                        ttsReady = true
                        enqueue(created)
                    }
                }
                ttsEngine = created
            }.onFailure {
                Log.w(COACH_TAG, "TTS init failed", it)
            }
        }
    }

    fun stopCoachSpeech() {
        runCatching { ttsEngine?.stop() }
        _uiState.update { it.copy(isCoachSpeaking = false) }
    }

    fun release() {
        isRecordingFlag.set(false)
        recordingJob?.cancel()
        analysisJob?.cancel()
        challengeGenJob?.cancel()
        recordedPcmBuffer = null
        runCatching { ttsEngine?.stop() }
        runCatching { ttsEngine?.shutdown() }
        ttsEngine = null
        ttsReady = false
    }

    // =========================================================================
    // PROGRESS PERSISTENCE, 8kHz DOWNSAMPLING & WAV ENCODING
    // =========================================================================

    private fun updateProgressLocked(
        starsDelta: Int,
        wonGrammar: Boolean = false,
        wonClarity: Boolean = false,
        resetStreak: Boolean = false,
        masteredChallengeId: String? = null
    ): AdamEnglishProgress {
        val prev = _uiState.value.progress
        val nextStreak = when {
            wonGrammar || wonClarity -> prev.currentStreak + 1
            resetStreak -> 0
            else -> prev.currentStreak
        }
        val updated = prev.copy(
            totalStars = prev.totalStars + starsDelta.coerceAtLeast(0),
            grammarWins = prev.grammarWins + if (wonGrammar) 1 else 0,
            clarityHighScores = prev.clarityHighScores + if (wonClarity) 1 else 0,
            currentStreak = nextStreak,
            bestStreak = maxOf(prev.bestStreak, nextStreak),
            masteredChallengeIds = if (masteredChallengeId != null) {
                prev.masteredChallengeIds + masteredChallengeId
            } else {
                prev.masteredChallengeIds
            }
        )
        if (starsDelta > 0) {
            onAwardFamilyStars(starsDelta)
        }
        scope.launch(Dispatchers.IO) {
            runCatching {
                val encoded = json.encodeToString(updated)
                appContext.getSharedPreferences(PREFS_ENGLISH_COACH, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_ENGLISH_PROGRESS, encoded)
                    .apply()
            }
        }
        return updated
    }

    /**
     * Fast 2:1 box-filter downsample (16kHz -> 8kHz, 16-bit mono little-endian PCM).
     * Cuts WAV size in half with built-in anti-aliasing for much snappier voice responses.
     */
    private fun downsample16kTo8k(pcm16k: ByteArray): ByteArray {
        val sampleCount16k = pcm16k.size / 2
        val sampleCount8k = sampleCount16k / 2
        if (sampleCount8k <= 0) return pcm16k
        val out = ByteArray(sampleCount8k * 2)
        var inIdx = 0
        var outIdx = 0
        repeat(sampleCount8k) {
            val s0 = (pcm16k[inIdx].toInt() and 0xFF) or (pcm16k[inIdx + 1].toInt() shl 8)
            val s1 = (pcm16k[inIdx + 2].toInt() and 0xFF) or (pcm16k[inIdx + 3].toInt() shl 8)
            val avg = (s0 + s1) / 2
            out[outIdx] = (avg and 0xFF).toByte()
            out[outIdx + 1] = ((avg shr 8) and 0xFF).toByte()
            inIdx += 4
            outIdx += 2
        }
        return out
    }

    private fun encodePcm16ToWav(pcmData: ByteArray, sampleRate: Int): ByteArray {
        val totalDataLen = pcmData.size + 36
        val byteRate = sampleRate * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(totalDataLen)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1)
            putShort(1)
            putInt(sampleRate)
            putInt(byteRate)
            putShort(2)
            putShort(16)
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(pcmData.size)
        }.array()
        return ByteArray(header.size + pcmData.size).also { out ->
            System.arraycopy(header, 0, out, 0, header.size)
            System.arraycopy(pcmData, 0, out, header.size, pcmData.size)
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is TimeoutCancellationException || e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        val msg = e.message?.lowercase().orEmpty()
        if (msg.contains("spending cap") || msg.contains("ai.studio/spend")) return false
        if (COACH_NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
        return COACH_TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
            COACH_TRANSIENT_PHRASES.any { it in msg } ||
            e is ServerException
    }

    private suspend fun <T> runWithCoachFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        return try {
            withTimeout(COACH_FAST_TIMEOUT_MS) { block(primary) }
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(COACH_TAG, "Fast model timed out; failing over to $COACH_FALLBACK_MODEL")
                withTimeout(COACH_FALLBACK_TIMEOUT_MS) { block(fallback) }
            } else {
                throw e
            }
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(COACH_TAG, "Fast model transient error; failing over to $COACH_FALLBACK_MODEL", e)
            withTimeout(COACH_FALLBACK_TIMEOUT_MS) { block(fallback) }
        }
    }

    private fun formatFriendlyAiError(e: Exception, fallback: String): String {
        val msg = e.message.orEmpty()
        if (msg.contains("spending cap", ignoreCase = true) || msg.contains("ai.studio/spend", ignoreCase = true)) {
            return "Your AI Studio project reached its monthly spending cap. Please adjust it at ai.studio/spend."
        }
        return fallback
    }
}
