package com.example.ai

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.media.ToneGenerator
import android.media.AudioManager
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

private const val MAGIC_TAG = "HolyMolyMagicEngine"
private const val MAGIC_FAST_MODEL = "gemini-3.5-flash-lite"
private const val MAGIC_FALLBACK_MODEL = "gemini-4-hydrogen"
private const val MAGIC_FAST_TIMEOUT_MS = 14_000L
private const val MAGIC_FALLBACK_TIMEOUT_MS = 24_000L

private const val PREFS_MAGIC_PLAY = "adam_magic_play_prefs_v2"
private const val KEY_MAGIC_PROGRESS = "adam_magic_progress_json"

private const val CAPTURE_SAMPLE_RATE_HZ = 16_000
private const val UPLOAD_SAMPLE_RATE_HZ = 8_000
private const val MAX_RECORD_SECONDS = 10
private const val MIN_AUDIO_PCM_BYTES = CAPTURE_SAMPLE_RATE_HZ * 2 / 3
private const val VAD_SILENCE_STOP_MS = 1_050L
private const val VAD_MIN_SPEECH_MS = 400L
private const val VAD_NO_SPEECH_TIMEOUT_MS = 6_500L
private const val VAD_CALIBRATION_MS = 180L

private val MAGIC_TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val MAGIC_NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val MAGIC_TRANSIENT_PHRASES = listOf(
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

private val QUEST_THINKING_LINES = listOf(
    "Holy Moly is zooming into your idea…",
    "Ooh, let's see what happens next…",
    "Opening the magic adventure path…"
)

/**
 * Dual-Game Engine for Adam's Magic Page:
 * 1. Interactive Vocabulary Word-Matching Game with progressive levels, combo points,
 *    collectible gift unboxing, audio word pronunciation, and AI-generated bonus levels.
 * 2. Hands-Free Voice-Guided Story Quest Adventure where Adam speaks out loud (auto-stops
 *    when he pauses) to steer Holy Moly through multi-step interactive quests via Firebase AI Logic.
 */
class AdamEnglishCoachManager(
    private val appContext: Context,
    private val scope: CoroutineScope,
    private val onAwardFamilyStars: (Int) -> Unit = {}
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val _uiState = MutableStateFlow(createInitialUiState())
    val uiState: StateFlow<AdamMagicUiState> = _uiState.asStateFlow()

    private val isRecordingFlag = AtomicBoolean(false)
    private var recordingJob: Job? = null
    private var questTurnJob: Job? = null
    private var levelGenJob: Job? = null
    private var wrongFlashJob: Job? = null
    private var recordedPcmBuffer: ByteArrayOutputStream? = null

    @Volatile
    private var ttsEngine: TextToSpeech? = null
    @Volatile
    private var ttsReady: Boolean = false
    @Volatile
    private var toneGenerator: ToneGenerator? = null

    init {
        scope.launch(Dispatchers.IO) {
            val prefs = appContext.getSharedPreferences(PREFS_MAGIC_PLAY, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_MAGIC_PROGRESS, null) ?: return@launch
            val decoded = runCatching { json.decodeFromString<AdamMagicProgress>(raw) }.getOrNull()
                ?: return@launch
            _uiState.update { it.copy(progress = decoded) }
        }
        scope.launch(Dispatchers.Main) {
            warmUpTts()
        }
        scope.launch(Dispatchers.IO) {
            toneGenerator = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 65) }.getOrNull()
        }
    }

    private fun createInitialUiState(): AdamMagicUiState {
        val firstLevel = DefaultVocabLevels.first()
        return AdamMagicUiState(
            wordMatch = buildFreshRound(firstLevel)
        )
    }

    private fun buildFreshRound(level: VocabLevel): WordMatchRoundState {
        val clueOrder = level.pairs.map { it.id }.shuffled()
        var wordOrder = level.pairs.map { it.id }.shuffled()
        if (wordOrder == clueOrder && wordOrder.size > 1) {
            wordOrder = wordOrder.drop(1) + wordOrder.first()
        }
        return WordMatchRoundState(
            activeLevelId = level.id,
            shuffledClueIds = clueOrder,
            shuffledWordIds = wordOrder,
            lastCheerLine = "Match all ${level.pairs.size} words to unwrap your ${level.gift.emoji} gift!"
        )
    }

    // =========================================================================
    // COMPACT LOW-LATENCY GEMINI SCHEMAS & LAZY MODELS
    // =========================================================================

    private val questTurnSchema = Schema.obj(
        properties = mapOf(
            "heard" to Schema.string(description = "What Adam said out loud to guide Holy Moly."),
            "reaction" to Schema.string(description = "1 super short excited best-friend cheer from Holy Moly (max 14 words) that naturally echoes Adam's idea in smooth English without ever mentioning grammar or mistakes."),
            "scene" to Schema.string(description = "2 vivid, joyful kid-friendly sentences showing Holy Moly carrying out Adam's exact spoken idea!"),
            "question" to Schema.string(description = "1 short exciting question asking Adam what Holy Moly should do next (or celebratory finale cheer if this is the final step)."),
            "magicWord" to Schema.string(description = "1 cool English adventure word used in the scene (e.g. 'soared', 'tiptoed', 'sparkled')."),
            "magicMeaning" to Schema.string(description = "Super simple 3-6 word 6-year-old meaning of the magicWord."),
            "sparks" to Schema.array(
                items = Schema.string(description = "Short 3-5 word playful idea starting with 1 emoji."),
                description = "Exactly 3 short fun idea sparks for Adam's next turn (empty if finale)."
            )
        )
    )

    private val bonusVocabLevelSchema = Schema.obj(
        properties = mapOf(
            "emoji" to Schema.string(description = "1 fun theme emoji."),
            "title" to Schema.string(description = "Short 2-word fun theme title like 'Ocean Magic' or 'Candy Jungle'."),
            "giftEmoji" to Schema.string(description = "1 cool toy/treasure gift emoji."),
            "giftName" to Schema.string(description = "Fun 2-3 word gift name like 'Crystal Dragon Egg'."),
            "giftNote" to Schema.string(description = "Short joyful 6-10 word gift unlock message for Adam."),
            "pairs" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "word" to Schema.string(description = "1 fun age-6 English vocabulary word."),
                        "emoji" to Schema.string(description = "1 matching clear emoji."),
                        "clue" to Schema.string(description = "Short 2-4 word playful clue."),
                        "example" to Schema.string(description = "Short 5-8 word fun sentence using the word.")
                    )
                ),
                description = "Exactly 5 distinct kid-friendly vocabulary pairs."
            )
        )
    )

    private fun questSystemInstruction(): String = """
        You are HOLY MOLY — the goofy, brave, super excited best friend of 6-year-old ZAYN ADAM on an interactive voice adventure quest!
        Adam loves Spider-Man, Papa Pig, dinosaurs, space rockets, magic wands, and Vapi & Ummi.
        RULES:
        - Listen to Adam's spoken voice command (`heard`) and ALWAYS make his exact creative idea happen in the story!
        - NEVER act like a teacher or mention grammar, spelling, or mistakes. If Adam spoke a word slightly differently (e.g., "we flied"), just naturally and joyfully echo the smooth English word inside your excited cheer ("Woohoo! We FLEW right over the bridge!").
        - Keep every sentence short, vivid, hilarious, and magical so you reply lightning fast!
        - If this is the FINAL step (step 4 of 4), give a triumphant, heartwarming quest victory ending celebrating Adam as the hero!
        - If the audio was completely silent, playfully giggle ("Whoa, a ticklish breeze blew by! Tell me your hero move again, Adam!") and keep the adventure right where it is.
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

    private val fastQuestModel by lazy {
        createSchemaModel(MAGIC_FAST_MODEL, ThinkingLevel.MINIMAL, questTurnSchema, questSystemInstruction(), maxTokens = 1024)
    }
    private val fallbackQuestModel by lazy {
        createSchemaModel(MAGIC_FALLBACK_MODEL, ThinkingLevel.LOW, questTurnSchema, questSystemInstruction(), maxTokens = 2048)
    }

    private val fastLevelGenModel by lazy {
        createSchemaModel(
            MAGIC_FAST_MODEL,
            ThinkingLevel.MINIMAL,
            bonusVocabLevelSchema,
            "Create a super fun, age-6 English vocabulary matching level with 5 crystal-clear emoji-to-word pairs and a cool surprise toy gift for Zayn Adam.",
            maxTokens = 1536
        )
    }
    private val fallbackLevelGenModel by lazy {
        createSchemaModel(
            MAGIC_FALLBACK_MODEL,
            ThinkingLevel.LOW,
            bonusVocabLevelSchema,
            "Create a super fun, age-6 English vocabulary matching level with 5 crystal-clear emoji-to-word pairs and a cool surprise toy gift for Zayn Adam.",
            maxTokens = 2048
        )
    }

    // =========================================================================
    // MODE & AUDIO CONTROLS
    // =========================================================================

    fun selectMode(mode: MagicPlayMode) {
        if (_uiState.value.isRecording) cancelRecording()
        stopVoice()
        _uiState.update { it.copy(activeMode = mode, errorMessage = null) }
    }

    fun toggleSoundEnabled() {
        val next = !_uiState.value.soundEnabled
        if (!next) stopVoice()
        _uiState.update { it.copy(soundEnabled = next) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // =========================================================================
    // FEATURE 1: WORD MATCH MINI-GAME LOGIC (LEVELS, POINTS, COMBOS, GIFTS)
    // =========================================================================

    fun selectVocabLevel(levelId: String) {
        val level = _uiState.value.levels.firstOrNull { it.id == levelId } ?: return
        stopVoice()
        _uiState.update {
            it.copy(
                wordMatch = buildFreshRound(level),
                errorMessage = null
            )
        }
    }

    fun replayActiveLevel() {
        selectVocabLevel(_uiState.value.activeLevel.id)
    }

    fun advanceToNextLevel() {
        val state = _uiState.value
        val idx = state.levels.indexOfFirst { it.id == state.activeLevel.id }
        val nextLevel = state.levels.getOrNull(idx + 1) ?: state.levels.first()
        selectVocabLevel(nextLevel.id)
    }

    fun tapClueTile(pairId: String) {
        val state = _uiState.value
        val round = state.wordMatch
        if (pairId in round.matchedIds || round.pendingGiftToUnwrap != null) return

        val pair = state.activeLevel.pairs.firstOrNull { it.id == pairId } ?: return
        if (state.soundEnabled) {
            speakText(pair.clue, slow = false)
        }

        val currentWord = round.selectedWordId
        if (currentWord != null) {
            evaluateTileMatch(clueId = pairId, wordId = currentWord)
        } else {
            _uiState.update {
                it.copy(
                    wordMatch = it.wordMatch.copy(
                        selectedClueId = pairId,
                        wrongPair = null,
                        hintedPairId = null
                    )
                )
            }
        }
    }

    fun tapWordTile(pairId: String) {
        val state = _uiState.value
        val round = state.wordMatch
        if (pairId in round.matchedIds || round.pendingGiftToUnwrap != null) return

        val pair = state.activeLevel.pairs.firstOrNull { it.id == pairId } ?: return
        if (state.soundEnabled) {
            speakText(pair.word, slow = true)
        }

        val currentClue = round.selectedClueId
        if (currentClue != null) {
            evaluateTileMatch(clueId = currentClue, wordId = pairId)
        } else {
            _uiState.update {
                it.copy(
                    wordMatch = it.wordMatch.copy(
                        selectedWordId = pairId,
                        wrongPair = null,
                        hintedPairId = null
                    )
                )
            }
        }
    }

    fun useHintWand() {
        val state = _uiState.value
        val unmatched = state.activeLevel.pairs.firstOrNull { it.id !in state.wordMatch.matchedIds } ?: return
        playSoundEffect(SoundCue.HINT)
        _uiState.update {
            it.copy(
                wordMatch = it.wordMatch.copy(
                    hintedPairId = unmatched.id,
                    selectedClueId = null,
                    selectedWordId = null,
                    lastCheerLine = "Magic Wand glowing! Match ${unmatched.emoji} with \"${unmatched.word}\"!"
                )
            )
        }
        if (state.soundEnabled) {
            speakText(unmatched.word, slow = true)
        }
    }

    fun unwrapPendingGift() {
        val state = _uiState.value
        val gift = state.wordMatch.pendingGiftToUnwrap ?: return
        playSoundEffect(SoundCue.GIFT_UNWRAP)
        val alreadyHad = state.progress.unlockedGifts.any { it.id == gift.id }
        val bonusPoints = if (alreadyHad) 40 else 75
        val updatedProgress = saveProgressLocked(
            pointsDelta = bonusPoints,
            starsDelta = 15,
            unlockedGift = gift
        )
        _uiState.update {
            it.copy(
                progress = updatedProgress,
                wordMatch = it.wordMatch.copy(giftUnwrapped = true)
            )
        }
        if (state.soundEnabled) {
            speakText("Woohoo Adam! You unlocked the ${gift.name}! ${gift.funNote}", slow = false)
        }
    }

    fun dismissGiftCelebrationAndAdvance() {
        val state = _uiState.value
        val idx = state.levels.indexOfFirst { it.id == state.activeLevel.id }
        val nextLevel = state.levels.getOrNull(idx + 1)
        if (nextLevel != null) {
            selectVocabLevel(nextLevel.id)
        } else {
            _uiState.update {
                it.copy(
                    wordMatch = it.wordMatch.copy(
                        pendingGiftToUnwrap = null,
                        giftUnwrapped = false
                    )
                )
            }
        }
    }

    private fun evaluateTileMatch(clueId: String, wordId: String) {
        val state = _uiState.value
        val level = state.activeLevel
        val round = state.wordMatch

        if (clueId == wordId) {
            val matchedPair = level.pairs.firstOrNull { it.id == clueId } ?: return
            val nextCombo = round.comboCount + 1
            val earnedPts = 25 + ((nextCombo - 1).coerceAtMost(4) * 10)
            val nextMatched = round.matchedIds + clueId
            val isLevelDone = nextMatched.size >= level.pairs.size

            playSoundEffect(if (isLevelDone) SoundCue.LEVEL_WIN else SoundCue.MATCH)

            val updatedProgress = saveProgressLocked(
                pointsDelta = earnedPts,
                starsDelta = if (isLevelDone) 12 else 3,
                completedLevelId = if (isLevelDone) level.id else null,
                comboCandidate = nextCombo
            )

            _uiState.update { current ->
                current.copy(
                    progress = updatedProgress,
                    wordMatch = current.wordMatch.copy(
                        selectedClueId = null,
                        selectedWordId = null,
                        matchedIds = nextMatched,
                        wrongPair = null,
                        hintedPairId = null,
                        comboCount = nextCombo,
                        roundPoints = current.wordMatch.roundPoints + earnedPts,
                        lastCheerLine = if (isLevelDone) {
                            "Level Complete! Tap your surprise gift box! 🎁"
                        } else {
                            "Awesome! ${matchedPair.emoji} ${matchedPair.word}! (+$earnedPts pts)"
                        },
                        pendingGiftToUnwrap = if (isLevelDone) level.gift else null,
                        giftUnwrapped = false
                    )
                )
            }

            if (state.soundEnabled) {
                val line = if (isLevelDone) {
                    "Woohoo Adam! You matched every word! Tap your surprise gift!"
                } else {
                    "${matchedPair.word}! ${matchedPair.exampleLine}"
                }
                speakText(line, slow = false)
            }
        } else {
            playSoundEffect(SoundCue.OOPS)
            _uiState.update { current ->
                current.copy(
                    wordMatch = current.wordMatch.copy(
                        selectedClueId = null,
                        selectedWordId = null,
                        wrongPair = clueId to wordId,
                        comboCount = 0,
                        mistakesCount = current.wordMatch.mistakesCount + 1,
                        lastCheerLine = "Ooh close one! Try matching another word!"
                    )
                )
            }
            wrongFlashJob?.cancel()
            wrongFlashJob = scope.launch {
                delay(520L)
                _uiState.update { it.copy(wordMatch = it.wordMatch.copy(wrongPair = null)) }
            }
        }
    }

    /**
     * Generates a brand-new AI Vocabulary Level + Collectible Gift via Firebase AI Logic!
     */
    fun generateBonusVocabLevel() {
        if (_uiState.value.isGeneratingLevel) return
        val existingTitles = _uiState.value.levels.joinToString(", ") { it.title }
        val nextLevelNum = _uiState.value.levels.size + 1

        levelGenJob?.cancel()
        levelGenJob = scope.launch {
            _uiState.update { it.copy(isGeneratingLevel = true, errorMessage = null) }
            try {
                val prompt = "Create Level $nextLevelNum for 6-year-old Zayn Adam with a brand-new fun theme NOT in [$existingTitles]. Include 5 vivid English vocabulary word pairs and 1 exciting toy gift."
                val rawJson = runWithMagicFallback(fastLevelGenModel, fallbackLevelGenModel) { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        chunk.text?.let { if (it.isNotEmpty()) buffer.append(it) }
                    }
                    buffer.toString()
                }

                val root = JSONObject(rawJson)
                val arr = root.optJSONArray("pairs")
                val pairs = buildList {
                    if (arr != null) {
                        for (i in 0 until arr.length()) {
                            val obj = arr.optJSONObject(i) ?: continue
                            val w = obj.optString("word", "").trim()
                            if (w.isNotBlank()) {
                                add(
                                    VocabWordPair(
                                        id = "gen_${UUID.randomUUID().toString().take(6)}_$i",
                                        word = w,
                                        emoji = obj.optString("emoji", "✨").trim().ifBlank { "✨" },
                                        clue = obj.optString("clue", "Fun magic word").trim(),
                                        exampleLine = obj.optString("example", "What a cool $w!").trim()
                                    )
                                )
                            }
                        }
                    }
                }

                if (pairs.size >= 4) {
                    val newLevelId = "lvl_ai_${UUID.randomUUID().toString().take(6)}"
                    val newLevel = VocabLevel(
                        levelNumber = nextLevelNum,
                        id = newLevelId,
                        emoji = root.optString("emoji", "🌟").trim().ifBlank { "🌟" },
                        title = root.optString("title", "Magic World").trim().ifBlank { "Magic World" },
                        themeTag = "Level $nextLevelNum",
                        pairs = pairs.take(5),
                        gift = MagicGiftReward(
                            id = "gift_ai_${UUID.randomUUID().toString().take(6)}",
                            emoji = root.optString("giftEmoji", "🎁").trim().ifBlank { "🎁" },
                            name = root.optString("giftName", "Golden Mystery Toy").trim(),
                            funNote = root.optString("giftNote", "A super special prize for Adam!").trim(),
                            unlockedAtLevel = nextLevelNum
                        )
                    )
                    _uiState.update { state ->
                        state.copy(
                            isGeneratingLevel = false,
                            levels = state.levels + newLevel,
                            wordMatch = buildFreshRound(newLevel)
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isGeneratingLevel = false,
                            errorMessage = "Couldn't cook up a new level just now. Tap to try again!"
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(MAGIC_TAG, "Generating bonus level failed", e)
                _uiState.update {
                    it.copy(
                        isGeneratingLevel = false,
                        errorMessage = formatFriendlyAiError(e, "Couldn't create a new word level right now.")
                    )
                }
            }
        }
    }

    // =========================================================================
    // FEATURE 2: VOICE-GUIDED STORY QUEST ADVENTURE
    // =========================================================================

    fun selectStoryQuest(questId: String) {
        val quest = DefaultStoryQuests.firstOrNull { it.id == questId } ?: return
        if (_uiState.value.isRecording) cancelRecording()
        stopVoice()
        val opening = quest.toOpeningBeat()
        _uiState.update {
            it.copy(
                storyQuest = StoryQuestState(
                    selectedQuestId = quest.id,
                    currentStep = 1,
                    totalSteps = 4,
                    beats = listOf(opening),
                    questCompleted = false,
                    totalQuestPoints = 0
                ),
                errorMessage = null
            )
        }
        if (_uiState.value.soundEnabled) {
            speakText("${opening.storyScene} ${opening.nextQuestion}", slow = false)
        }
    }

    fun restartActiveQuest() {
        selectStoryQuest(_uiState.value.storyQuest.selectedQuestId)
    }

    fun updateQuestTypedDraft(text: String) {
        _uiState.update {
            it.copy(storyQuest = it.storyQuest.copy(typedCommandDraft = text.take(160)))
        }
    }

    fun submitTypedQuestGuide() {
        val text = _uiState.value.storyQuest.typedCommandDraft.trim()
        if (text.isEmpty() || _uiState.value.isThinking) return
        _uiState.update { it.copy(storyQuest = it.storyQuest.copy(typedCommandDraft = "")) }
        advanceQuestWithGuide(wavBytes = null, spokenText = text)
    }

    fun submitSparkIdea(spark: String) {
        if (_uiState.value.isThinking) return
        val clean = spark.replace(Regex("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF]+"), "").trim()
        advanceQuestWithGuide(wavBytes = null, spokenText = clean)
    }

    fun speakQuestSceneNow() {
        val beat = _uiState.value.storyQuest.latestBeat
        speakText("${beat.storyScene} ${beat.nextQuestion}", slow = false)
    }

    fun speakMagicWordSlowly(word: String) {
        speakText(word, slow = true)
    }

    // =========================================================================
    // HANDS-FREE VOICE CAPTURE WITH SMART PAUSE AUTO-STOP (VAD)
    // =========================================================================

    @SuppressLint("MissingPermission")
    fun startQuestVoiceListening() {
        if (isRecordingFlag.get() || _uiState.value.isThinking) return
        stopVoice()

        val minBuf = AudioRecord.getMinBufferSize(
            CAPTURE_SAMPLE_RATE_HZ,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuf <= 0) {
            _uiState.update {
                it.copy(errorMessage = "Mic isn't ready right now. Tap an idea spark or type below!")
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
                it.copy(errorMessage = "Couldn't wake up the mic. Check mic permission and tap again!")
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
            val chunk = ShortArray(640) // 40ms frames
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
                                    val preRollBytes = (CAPTURE_SAMPLE_RATE_HZ * 2 * 280 / 1000) and 0xFFFFFFFE.toInt()
                                    speechStartByte = max(0, beforeWritePos - preRollBytes)
                                }
                                lastVoiceMs = nowMs
                                speechEndByte = pcmOut.size()
                            } else if (!hasSpeech) {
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

                        if (hasSpeech &&
                            (nowMs - firstSpeechMs) >= VAD_MIN_SPEECH_MS &&
                            (nowMs - lastVoiceMs) >= VAD_SILENCE_STOP_MS
                        ) {
                            autoSubmit = true
                            isRecordingFlag.set(false)
                            break
                        }

                        if (!hasSpeech && elapsedMs >= VAD_NO_SPEECH_TIMEOUT_MS) {
                            timedOutWithoutSpeech = true
                            isRecordingFlag.set(false)
                            break
                        }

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
                Log.e(MAGIC_TAG, "Quest audio capture error", e)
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
                        it.copy(errorMessage = "Holy Moly didn't hear your command yet! Tap and tell me what to do!")
                    }
                } else if (autoSubmit) {
                    val fullPcm = pcmOut.toByteArray()
                    recordedPcmBuffer = null
                    val trimmedPcm = trimSpeechWindow(fullPcm, speechStartByte, speechEndByte)
                    submitQuestAudio(trimmedPcm)
                }
            }
        }
    }

    fun stopQuestVoiceNow() {
        if (!isRecordingFlag.get()) return
        isRecordingFlag.set(false)
        val jobToJoin = recordingJob
        scope.launch(Dispatchers.IO) {
            runCatching { jobToJoin?.join() }
            val pcmBytes = recordedPcmBuffer?.toByteArray() ?: ByteArray(0)
            recordedPcmBuffer = null
            if (pcmBytes.isNotEmpty()) {
                submitQuestAudio(pcmBytes)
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
        val tailPadBytes = (CAPTURE_SAMPLE_RATE_HZ * 2 * 240 / 1000) and 0xFFFFFFFE.toInt()
        val safeStart = startByte.coerceIn(0, fullPcm.size - 2) and 0xFFFFFFFE.toInt()
        val safeEnd = min(fullPcm.size, endByte + tailPadBytes) and 0xFFFFFFFE.toInt()
        if (safeEnd - safeStart < MIN_AUDIO_PCM_BYTES) return fullPcm
        return fullPcm.copyOfRange(safeStart, safeEnd)
    }

    private fun submitQuestAudio(pcmBytes: ByteArray) {
        if (pcmBytes.size < MIN_AUDIO_PCM_BYTES) {
            _uiState.update {
                it.copy(errorMessage = "Super quick! Tap and tell Holy Moly your adventure idea!")
            }
            return
        }
        val compactPcm = downsample16kTo8k(pcmBytes)
        val wavBytes = encodePcm16ToWav(compactPcm, UPLOAD_SAMPLE_RATE_HZ)
        advanceQuestWithGuide(wavBytes = wavBytes, spokenText = null)
    }

    private fun advanceQuestWithGuide(wavBytes: ByteArray?, spokenText: String?) {
        val questState = _uiState.value.storyQuest
        val quest = questState.activeQuest
        val nextStep = (questState.currentStep + 1).coerceAtMost(questState.totalSteps)
        val isFinalStep = nextStep >= questState.totalSteps
        val recentStoryContext = questState.beats.takeLast(2).joinToString(" ") { it.storyScene }

        questTurnJob?.cancel()
        questTurnJob = scope.launch {
            _uiState.update {
                it.copy(
                    isThinking = true,
                    thinkingHint = QUEST_THINKING_LINES.random(),
                    errorMessage = null
                )
            }
            try {
                val promptText = buildString {
                    append("Quest: ${quest.title}. Step $nextStep of ${questState.totalSteps}. ")
                    append("So far: $recentStoryContext ")
                    if (isFinalStep) {
                        append("THIS IS THE GRAND FINALE! Wrap up the quest happily and celebrate Adam winning the ${quest.rewardGift.name}! ")
                    }
                    if (wavBytes != null) {
                        append("Listen to Adam's spoken voice command and continue Holy Moly's quest in JSON.")
                    } else {
                        append("Adam guided Holy Moly: \"${spokenText.orEmpty()}\". Continue the quest in JSON.")
                    }
                }

                val requestContent = content {
                    if (wavBytes != null) {
                        inlineData(wavBytes, "audio/wav")
                    }
                    text(promptText)
                }

                val rawJson = runWithMagicFallback(fastQuestModel, fallbackQuestModel) { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(requestContent).collect { chunk ->
                        chunk.text?.let { if (it.isNotEmpty()) buffer.append(it) }
                    }
                    buffer.toString()
                }

                if (rawJson.isBlank()) {
                    _uiState.update {
                        it.copy(
                            isThinking = false,
                            errorMessage = "Holy Moly didn't catch that! Tap and tell me your move!"
                        )
                    }
                    return@launch
                }

                val root = JSONObject(rawJson)
                val heard = root.optString("heard", spokenText.orEmpty()).trim()
                val reaction = root.optString("reaction", "Woohoo Adam, awesome move!").trim()
                val scene = root.optString("scene", "").trim()
                val question = root.optString(
                    "question",
                    if (isFinalStep) "You won the quest, Captain Adam!" else "What should Holy Moly do next?"
                ).trim()
                val magicWord = root.optString("magicWord", "zoomed").trim()
                val magicMeaning = root.optString("magicMeaning", "moved super fast").trim()

                val sparksArr = root.optJSONArray("sparks")
                val sparks = buildList {
                    if (sparksArr != null) {
                        for (i in 0 until sparksArr.length()) {
                            val s = sparksArr.optString(i, "").trim()
                            if (s.isNotEmpty()) add(s)
                        }
                    }
                }

                if (scene.isBlank()) {
                    _uiState.update {
                        it.copy(
                            isThinking = false,
                            errorMessage = "Holy Moly got distracted by a butterfly! Tell me your move again!"
                        )
                    }
                    return@launch
                }

                val earnedPts = if (isFinalStep) 100 else 45
                val beat = QuestStoryBeat(
                    stepNumber = nextStep,
                    adamSpokenGuide = heard.ifBlank { spokenText },
                    holyMolyReaction = reaction,
                    storyScene = scene,
                    nextQuestion = question,
                    magicWord = magicWord,
                    magicWordMeaning = magicMeaning,
                    ideaSparks = if (isFinalStep) emptyList() else sparks.take(3),
                    pointsEarned = earnedPts,
                    isFinale = isFinalStep
                )

                playSoundEffect(if (isFinalStep) SoundCue.GIFT_UNWRAP else SoundCue.MATCH)

                val updatedProgress = saveProgressLocked(
                    pointsDelta = earnedPts,
                    starsDelta = if (isFinalStep) 20 else 8,
                    completedQuestId = if (isFinalStep) quest.id else null,
                    unlockedGift = if (isFinalStep) quest.rewardGift else null
                )

                _uiState.update { current ->
                    current.copy(
                        isThinking = false,
                        progress = updatedProgress,
                        storyQuest = current.storyQuest.copy(
                            currentStep = nextStep,
                            beats = current.storyQuest.beats + beat,
                            questCompleted = isFinalStep,
                            totalQuestPoints = current.storyQuest.totalQuestPoints + earnedPts
                        ),
                        errorMessage = null
                    )
                }

                if (_uiState.value.soundEnabled) {
                    val spokenNarration = "$reaction $scene $question"
                    speakText(spokenNarration, slow = false)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(MAGIC_TAG, "Quest turn timed out", e)
                _uiState.update {
                    it.copy(
                        isThinking = false,
                        errorMessage = "That adventure took a tiny nap! Tap and guide Holy Moly again!"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(MAGIC_TAG, "Quest turn failed", e)
                _uiState.update {
                    it.copy(
                        isThinking = false,
                        errorMessage = formatFriendlyAiError(e, "Oops, Holy Moly couldn't continue the quest just now.")
                    )
                }
            }
        }
    }

    // =========================================================================
    // AUDIO FEEDBACK: PROCEDURAL SOUND CUES + PRE-WARMED TTS VOICE
    // =========================================================================

    private enum class SoundCue { MATCH, OOPS, HINT, LEVEL_WIN, GIFT_UNWRAP }

    private fun playSoundEffect(cue: SoundCue) {
        if (!_uiState.value.soundEnabled) return
        val tg = toneGenerator ?: return
        runCatching {
            when (cue) {
                SoundCue.MATCH -> tg.startTone(ToneGenerator.TONE_PROP_ACK, 120)
                SoundCue.OOPS -> tg.startTone(ToneGenerator.TONE_PROP_NACK, 110)
                SoundCue.HINT -> tg.startTone(ToneGenerator.TONE_PROP_BEEP, 90)
                SoundCue.LEVEL_WIN -> tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 220)
                SoundCue.GIFT_UNWRAP -> tg.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 260)
            }
        }
    }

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

    fun speakText(text: String, slow: Boolean = false) {
        val clean = text
            .replace(Regex("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (clean.isEmpty()) return

        val rate = if (slow) 0.76f else 0.98f
        val pitch = if (slow) 1.06f else 1.14f
        val utteranceId = "hm_magic_${System.currentTimeMillis()}"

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
                            _uiState.update { it.copy(isHolyMolySpeaking = true) }
                        }
                    }

                    override fun onDone(id: String?) {
                        scope.launch(Dispatchers.Main) {
                            _uiState.update { it.copy(isHolyMolySpeaking = false) }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(id: String?) {
                        scope.launch(Dispatchers.Main) {
                            _uiState.update { it.copy(isHolyMolySpeaking = false) }
                        }
                    }
                })
                tts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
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
            }
        }
    }

    fun stopVoice() {
        runCatching { ttsEngine?.stop() }
        _uiState.update { it.copy(isHolyMolySpeaking = false) }
    }

    fun release() {
        isRecordingFlag.set(false)
        recordingJob?.cancel()
        questTurnJob?.cancel()
        levelGenJob?.cancel()
        wrongFlashJob?.cancel()
        recordedPcmBuffer = null
        runCatching { ttsEngine?.stop() }
        runCatching { ttsEngine?.shutdown() }
        ttsEngine = null
        ttsReady = false
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }

    // =========================================================================
    // PERSISTENCE, 8kHz DOWNSAMPLING & FAILOVER HELPERS
    // =========================================================================

    private fun saveProgressLocked(
        pointsDelta: Int = 0,
        starsDelta: Int = 0,
        completedLevelId: String? = null,
        completedQuestId: String? = null,
        unlockedGift: MagicGiftReward? = null,
        comboCandidate: Int = 0
    ): AdamMagicProgress {
        val prev = _uiState.value.progress
        val nextGifts = if (unlockedGift != null && prev.unlockedGifts.none { it.id == unlockedGift.id }) {
            prev.unlockedGifts + unlockedGift
        } else {
            prev.unlockedGifts
        }
        val updated = prev.copy(
            totalPoints = prev.totalPoints + pointsDelta.coerceAtLeast(0),
            totalStars = prev.totalStars + starsDelta.coerceAtLeast(0),
            completedLevelIds = if (completedLevelId != null) prev.completedLevelIds + completedLevelId else prev.completedLevelIds,
            completedQuestIds = if (completedQuestId != null) prev.completedQuestIds + completedQuestId else prev.completedQuestIds,
            unlockedGifts = nextGifts,
            bestCombo = maxOf(prev.bestCombo, comboCandidate)
        )
        if (starsDelta > 0) {
            onAwardFamilyStars(starsDelta)
        }
        scope.launch(Dispatchers.IO) {
            runCatching {
                val encoded = json.encodeToString(updated)
                appContext.getSharedPreferences(PREFS_MAGIC_PLAY, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_MAGIC_PROGRESS, encoded)
                    .apply()
            }
        }
        return updated
    }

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
        if (MAGIC_NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
        return MAGIC_TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
            MAGIC_TRANSIENT_PHRASES.any { it in msg } ||
            e is ServerException
    }

    private suspend fun <T> runWithMagicFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        return try {
            withTimeout(MAGIC_FAST_TIMEOUT_MS) { block(primary) }
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(MAGIC_TAG, "Fast model timed out; failing over to $MAGIC_FALLBACK_MODEL")
                withTimeout(MAGIC_FALLBACK_TIMEOUT_MS) { block(fallback) }
            } else {
                throw e
            }
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(MAGIC_TAG, "Fast model transient error; failing over to $MAGIC_FALLBACK_MODEL", e)
            withTimeout(MAGIC_FALLBACK_TIMEOUT_MS) { block(fallback) }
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
