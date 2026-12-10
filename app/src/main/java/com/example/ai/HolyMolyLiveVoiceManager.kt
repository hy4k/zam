package com.example.ai

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaRecorder
import android.os.Build
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.data.model.FamilyMemberId
import com.example.data.model.HolyMolyConversationTurn
import com.example.data.model.HolyMolyLiveUiState
import com.example.data.model.HolyMolyMemoryState
import com.example.data.model.HolyMolyVoiceOption
import com.example.data.model.HolyMolyVoiceStatus
import com.example.data.model.IslandToyType
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AudioTranscriptionConfig
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.FunctionDeclaration
import com.google.firebase.ai.type.FunctionResponsePart
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.InlineData
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.liveAudioConversationConfig
import com.google.firebase.ai.type.liveGenerationConfig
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put
import org.json.JSONObject
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

private const val TAG = "HolyMolyLive"

// Supported Gemini Live API native audio models on Firebase AI Logic (Google AI backend)
private const val PRIMARY_LIVE_MODEL_NAME = "gemini-3.1-flash-live-preview"
private const val FALLBACK_LIVE_MODEL_NAME = "gemini-2.5-flash-native-audio-preview-12-2025"

private const val PRIMARY_TEXT_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_TEXT_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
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

/**
 * Manages real-time bidirectional Gemini Live voice conversations (`gemini-3.1-flash-live-preview`
 * with automatic fallback to `gemini-2.5-flash-native-audio-preview-12-2025`), proper Android
 * full-duplex speakerphone & AEC audio routing, spoken TTS replies for typed messages,
 * and automatic cross-family memory extraction for Holy Moly — the 4th family member!
 */
@OptIn(PublicPreviewAPI::class)
class HolyMolyLiveVoiceManager(
    private val appContext: Context,
    private val scope: CoroutineScope
) {
    private val _uiState = MutableStateFlow(HolyMolyLiveUiState())
    val uiState: StateFlow<HolyMolyLiveUiState> = _uiState.asStateFlow()

    @Volatile
    private var activeSession: LiveSession? = null
    @Volatile
    private var activeLiveModelName: String = PRIMARY_LIVE_MODEL_NAME
    private var connectJob: Job? = null
    private var speakingResetJob: Job? = null
    private var activeSpeaker: FamilyMemberId = FamilyMemberId.ZAYN

    private val transcriptLock = Any()
    private val pendingUserBuffer = StringBuilder()
    private val pendingModelBuffer = StringBuilder()
    private var turnCompletedCallback: ((HolyMolyConversationTurn) -> Unit)? = null
    private val sessionTurns = mutableListOf<HolyMolyConversationTurn>()

    private var audioFocusRequest: AudioFocusRequest? = null
    private var previousAudioMode: Int? = null
    private var isVoiceAudioConfigured: Boolean = false
    @Volatile
    private var shouldManageSystemAudio: Boolean = true
    @Volatile
    private var isVideoSessionMode: Boolean = false
    @Volatile
    private var liveStatusUpdateCallback: ((isConnecting: Boolean, isSpeaking: Boolean, caption: String, framesSent: Int) -> Unit)? = null

    private val isSendingVideoFrame = AtomicBoolean(false)
    private val lastVideoFrameSentAtMs = AtomicLong(0L)
    private val videoFrameCounter = AtomicInteger(0)
    private val sentInitialVisionPrompt = AtomicBoolean(false)
    private val lastGameEventSentAtMs = AtomicLong(0L)
    @Volatile
    private var activePlayGameLabel: String? = null

    // Optional on-device TTS engine so typed replies when Live Voice is off can still be heard out loud!
    @Volatile
    private var ttsEngine: TextToSpeech? = null
    @Volatile
    private var ttsReady: Boolean = false

    private val audioManager: AudioManager?
        get() = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private val saveFamilyMemoryDeclaration = FunctionDeclaration(
        name = "save_family_memory",
        description = "Save a new personal fact, favorite, wish, joke, or family story about Mithun (Vapi), Mafitha (Ummi), Zayn Adam, or the whole family so Holy Moly remembers it across future conversations.",
        parameters = mapOf(
            "about_member" to Schema.enumeration(
                values = listOf("ZAYN", "MITHUN", "MAFITHA", "FAMILY"),
                description = "Which family member this memory is about."
            ),
            "fact" to Schema.string(
                description = "A short, warm, specific sentence describing what Holy Moly should remember."
            )
        )
    )

    private val memoryExtractionSchema = Schema.obj(
        properties = mapOf(
            "facts" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "about_member" to Schema.enumeration(
                            values = listOf("ZAYN", "MITHUN", "MAFITHA", "FAMILY"),
                            description = "Who the memory is about."
                        ),
                        "fact" to Schema.string(
                            description = "One concise sentence worth remembering for future family chats."
                        )
                    )
                ),
                description = "Zero to three genuinely new, lasting facts learned in this conversation."
            )
        )
    )

    private val memoryExtractorModel: GenerativeModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = FALLBACK_TEXT_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = memoryExtractionSchema
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private fun createTextModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content { text(systemPrompt) }
    )

    /**
     * Starts a real-time bidirectional Gemini Live voice conversation with Holy Moly
     * using Firebase AI Logic + App Check, with full-duplex speakerphone & AEC routing.
     * Caller MUST ensure RECORD_AUDIO permission is already granted.
     */
    @SuppressLint("MissingPermission")
    fun startVoiceConversation(
        speaker: FamilyMemberId,
        memory: HolyMolyMemoryState,
        islandStars: Int,
        unlockedToys: Set<IslandToyType>,
        isVideoCallMode: Boolean = false,
        manageSystemAudio: Boolean = true,
        inCallParticipantsLabel: String? = null,
        playAreaGameName: String? = null,
        onLiveStatusUpdate: ((isConnecting: Boolean, isSpeaking: Boolean, caption: String, framesSent: Int) -> Unit)? = null,
        onMemorySaved: (aboutMember: String, fact: String, learnedFrom: FamilyMemberId) -> Unit,
        onTurnCompleted: (HolyMolyConversationTurn) -> Unit
    ) {
        if (_uiState.value.status == HolyMolyVoiceStatus.CONNECTING ||
            _uiState.value.status == HolyMolyVoiceStatus.LISTENING ||
            _uiState.value.status == HolyMolyVoiceStatus.SPEAKING
        ) {
            // If already live and switching camera streaming mode on, just enable streaming state
            if (isVideoCallMode && !_uiState.value.isCameraStreaming) {
                setCameraStreamingActive(true)
            }
            if (!playAreaGameName.isNullOrBlank()) {
                activePlayGameLabel = playAreaGameName
            }
            return
        }

        stopTtsPlayback()
        activeSpeaker = speaker
        shouldManageSystemAudio = manageSystemAudio
        isVideoSessionMode = isVideoCallMode
        activePlayGameLabel = playAreaGameName
        liveStatusUpdateCallback = onLiveStatusUpdate
        turnCompletedCallback = onTurnCompleted
        videoFrameCounter.set(0)
        lastVideoFrameSentAtMs.set(0L)
        lastGameEventSentAtMs.set(0L)
        sentInitialVisionPrompt.set(false)
        synchronized(transcriptLock) {
            pendingUserBuffer.clear()
            pendingModelBuffer.clear()
            sessionTurns.clear()
        }

        connectJob?.cancel()
        connectJob = scope.launch {
            _uiState.update {
                it.copy(
                    status = HolyMolyVoiceStatus.CONNECTING,
                    isMicMuted = false,
                    isCameraStreaming = isVideoCallMode,
                    framesSentCount = 0,
                    liveUserTranscript = "",
                    liveModelTranscript = "",
                    errorMessage = null,
                    statusHint = when {
                        isVideoCallMode -> "Connecting Holy Moly's eyes & voice…"
                        !playAreaGameName.isNullOrBlank() -> "Holy Moly is jumping into $playAreaGameName…"
                        else -> "Waking up Holy Moly…"
                    }
                )
            }
            notifyLiveStatus(isConnecting = true, isSpeaking = false, caption = "")

            try {
                val systemPrompt = buildHolyMolySystemInstruction(
                    speaker = speaker,
                    memory = memory,
                    islandStars = islandStars,
                    unlockedToys = unlockedToys,
                    isVideoCallMode = isVideoCallMode,
                    inCallParticipantsLabel = inCallParticipantsLabel,
                    playAreaGameName = playAreaGameName
                )

                val liveConfig = liveGenerationConfig {
                    responseModality = ResponseModality.AUDIO
                    speechConfig = SpeechConfig(voice = Voice(memory.selectedVoice.voiceId))
                    inputAudioTranscription = AudioTranscriptionConfig()
                    outputAudioTranscription = AudioTranscriptionConfig()
                }

                // Configure Android full-duplex speakerphone + audio focus BEFORE connecting
                // (Skip if WebRTC already manages the active family call audio route!)
                if (manageSystemAudio) {
                    configureFullDuplexVoiceAudio(speakerphoneOn = _uiState.value.isSpeakerphoneOn)
                    setMicrophoneMutedInternal(false)
                }

                val (session, connectedModel) = connectLiveSessionWithFallback(
                    liveConfig = liveConfig,
                    systemPrompt = systemPrompt
                )
                activeSession = session
                activeLiveModelName = connectedModel

                val audioConfig = liveAudioConversationConfig {
                    enableInterruptions = true
                    initializationHandler = { recordBuilder, trackBuilder ->
                        // Matching VOICE_COMMUNICATION on BOTH AudioRecord and AudioTrack enables
                        // hardware Acoustic Echo Cancellation (AEC) so speakerphone playback is loud
                        // and clear without echoing into the mic or interrupting Holy Moly!
                        runCatching {
                            recordBuilder.setAudioSource(MediaRecorder.AudioSource.VOICE_COMMUNICATION)
                        }.onFailure { err ->
                            Log.w(TAG, "AudioRecord source setup fallback", err)
                        }
                        runCatching {
                            trackBuilder.setAudioAttributes(
                                AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                    .build()
                            )
                        }.onFailure { err ->
                            Log.w(TAG, "AudioTrack attributes setup fallback", err)
                        }
                    }
                    transcriptHandler = { inputTranscription, outputTranscription ->
                        handleLiveTranscript(
                            inputChunk = inputTranscription?.text,
                            outputChunk = outputTranscription?.text
                        )
                    }
                    functionCallHandler = { call ->
                        if (call.name == "save_family_memory") {
                            val about = (call.args["about_member"] as? JsonPrimitive)?.contentOrNull
                                ?.uppercase()
                                ?.takeIf { it in setOf("ZAYN", "MITHUN", "MAFITHA", "FAMILY") }
                                ?: speaker.name
                            val fact = (call.args["fact"] as? JsonPrimitive)?.contentOrNull
                                ?.trim()
                                .orEmpty()
                            if (fact.isNotBlank()) {
                                scope.launch(Dispatchers.Main) {
                                    onMemorySaved(about, fact, speaker)
                                    _uiState.update {
                                        it.copy(lastSavedMemoryBanner = "Remembered: $fact")
                                    }
                                }
                            }
                            FunctionResponsePart(
                                name = call.name,
                                response = buildJsonObject {
                                    put("saved", fact.isNotBlank())
                                    put("about_member", about)
                                },
                                id = call.id
                            )
                        } else {
                            FunctionResponsePart(
                                name = call.name,
                                response = buildJsonObject { put("status", "ok") },
                                id = call.id
                            )
                        }
                    }
                    goAwayHandler = {
                        scope.launch {
                            stopVoiceConversation(
                                onExtractedMemories = { extracted ->
                                    extracted.forEach { (about, fact) ->
                                        onMemorySaved(about, fact, speaker)
                                    }
                                }
                            )
                            _uiState.update {
                                it.copy(statusHint = "Holy Moly took a quick breath — tap mic to keep chatting!")
                            }
                        }
                    }
                }

                // Start microphone capture + speaker playback loop first
                session.startAudioConversation(audioConfig)

                // Re-assert speakerphone route right after AudioTrack starts when standalone
                if (manageSystemAudio) {
                    applySpeakerphoneRoute(_uiState.value.isSpeakerphoneOn)
                }

                _uiState.update {
                    it.copy(
                        status = HolyMolyVoiceStatus.LISTENING,
                        isCameraStreaming = isVideoCallMode,
                        errorMessage = null,
                        statusHint = if (isVideoCallMode) {
                            "Holy Moly can see ${speaker.displayName.substringBefore(" ")}'s camera & hear you!"
                        } else {
                            "Holy Moly is listening to ${speaker.displayName.substringBefore(" ")}!"
                        }
                    )
                }
                notifyLiveStatus(isConnecting = false, isSpeaking = false, caption = "")

                // Give AudioTrack a brief moment to spin up, then trigger a cheerful spoken greeting
                delay(300L)
                if (activeSession === session && !session.isClosed()) {
                    val greetName = if (speaker == FamilyMemberId.ZAYN) "Zayn Adam" else speaker.displayName
                    val greetPrompt = when {
                        isVideoCallMode && !inCallParticipantsLabel.isNullOrBlank() ->
                            "You just joined the family video call with $inCallParticipantsLabel via $greetName's camera! Say a super short, excited 1-sentence hello and invite them to show you something on camera!"
                        isVideoCallMode ->
                            "You just started a live video call with $greetName! Say a super short, cheerful 1-sentence hello and let them know you can see their camera now!"
                        !playAreaGameName.isNullOrBlank() ->
                            "You just jumped into the Play Area to play $playAreaGameName together with $greetName! Say a super playful, kid-friendly 1-sentence cheer (like 'Woohoo! Ready to play $playAreaGameName with you, $greetName?!')!"
                        else ->
                            "Say a super short, warm, cheerful 1-sentence hello to $greetName who just joined to talk with you!"
                    }
                    sendTextIntoLiveSession(
                        session = session,
                        modelName = connectedModel,
                        message = greetPrompt
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini Live connection timed out", e)
                cleanupSessionResources()
                _uiState.update {
                    it.copy(
                        status = HolyMolyVoiceStatus.ERROR,
                        isCameraStreaming = false,
                        errorMessage = "Holy Moly took too long to connect. Check your internet and tap again.",
                        statusHint = "Connection timed out"
                    )
                }
                notifyLiveStatus(isConnecting = false, isSpeaking = false, caption = "")
            } catch (e: CancellationException) {
                cleanupSessionResources()
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start Gemini Live voice conversation", e)
                cleanupSessionResources()
                _uiState.update {
                    it.copy(
                        status = HolyMolyVoiceStatus.ERROR,
                        isCameraStreaming = false,
                        errorMessage = e.localizedMessage ?: "Couldn't connect to Holy Moly Live.",
                        statusHint = "Tap mic to try again"
                    )
                }
                notifyLiveStatus(isConnecting = false, isSpeaking = false, caption = "")
            }
        }
    }

    /**
     * Toggles whether live camera video frames are actively being streamed to Holy Moly.
     */
    fun setCameraStreamingActive(active: Boolean) {
        isVideoSessionMode = active
        if (!active) {
            videoFrameCounter.set(0)
            sentInitialVisionPrompt.set(false)
        }
        _uiState.update {
            it.copy(
                isCameraStreaming = active,
                framesSentCount = if (active) it.framesSentCount else 0,
                statusHint = when {
                    active && (it.status == HolyMolyVoiceStatus.LISTENING || it.status == HolyMolyVoiceStatus.SPEAKING) ->
                        "Holy Moly can see your camera live!"
                    !active && (it.status == HolyMolyVoiceStatus.LISTENING || it.status == HolyMolyVoiceStatus.SPEAKING) ->
                        "Camera off — Holy Moly is still listening!"
                    else -> it.statusHint
                }
            )
        }
    }

    /**
     * Streams a compressed JPEG camera frame (~1 fps) into the active Gemini Live session
     * via [LiveSession.sendVideoRealtime] so Holy Moly genuinely sees what the camera sees!
     */
    fun sendLiveVideoFrame(jpegBytes: ByteArray) {
        if (jpegBytes.isEmpty()) return
        val session = activeSession ?: return
        if (session.isClosed()) return
        val now = System.currentTimeMillis()
        if (now - lastVideoFrameSentAtMs.get() < 950L) return
        if (!isSendingVideoFrame.compareAndSet(false, true)) return
        lastVideoFrameSentAtMs.set(now)

        scope.launch(Dispatchers.IO) {
            try {
                if (activeSession !== session || session.isClosed()) return@launch
                session.sendVideoRealtime(InlineData(jpegBytes, "image/jpeg"))
                val count = videoFrameCounter.incrementAndGet()
                _uiState.update {
                    it.copy(
                        isCameraStreaming = true,
                        framesSentCount = count
                    )
                }
                if (count == 2 && sentInitialVisionPrompt.compareAndSet(false, true)) {
                    // Gently nudge Holy Moly to notice what is on camera once frames are flowing cleanly
                    notifyLiveStatus(
                        isConnecting = false,
                        isSpeaking = _uiState.value.status == HolyMolyVoiceStatus.SPEAKING,
                        caption = _uiState.value.liveModelTranscript
                    )
                } else if (count % 4 == 0) {
                    notifyLiveStatus(
                        isConnecting = false,
                        isSpeaking = _uiState.value.status == HolyMolyVoiceStatus.SPEAKING,
                        caption = _uiState.value.liveModelTranscript
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "sendVideoRealtime frame skipped: ${e.message}")
            } finally {
                isSendingVideoFrame.set(false)
            }
        }
    }

    private fun notifyLiveStatus(isConnecting: Boolean, isSpeaking: Boolean, caption: String) {
        val cb = liveStatusUpdateCallback ?: return
        val frames = videoFrameCounter.get()
        scope.launch(Dispatchers.Main) {
            cb.invoke(isConnecting, isSpeaking, caption, frames)
        }
    }

    /**
     * Connects to the primary Gemini Live audio model (`gemini-3.1-flash-live-preview`)
     * and automatically falls back to `gemini-2.5-flash-native-audio-preview-12-2025` if
     * the primary model fails handshake or is temporarily unavailable.
     */
    private suspend fun connectLiveSessionWithFallback(
        liveConfig: com.google.firebase.ai.type.LiveGenerationConfig,
        systemPrompt: String
    ): Pair<LiveSession, String> {
        val modelsToTry = listOf(PRIMARY_LIVE_MODEL_NAME, FALLBACK_LIVE_MODEL_NAME)
        var lastError: Exception? = null
        for ((index, modelName) in modelsToTry.withIndex()) {
            try {
                Log.d(TAG, "Connecting to Gemini Live model: $modelName")
                val liveModel = Firebase.ai(backend = GenerativeBackend.googleAI()).liveModel(
                    modelName = modelName,
                    generationConfig = liveConfig,
                    tools = listOf(Tool.functionDeclarations(listOf(saveFamilyMemoryDeclaration))),
                    systemInstruction = content { text(systemPrompt) }
                )
                val timeoutMs = if (index == 0) 15_000L else 18_000L
                val session = withTimeout(timeoutMs) { liveModel.connect() }
                Log.d(TAG, "Connected to Gemini Live model: $modelName")
                return session to modelName
            } catch (e: CancellationException) {
                if (e !is TimeoutCancellationException) throw e
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Timed out connecting to $modelName; trying fallback", e)
                lastError = e
            } catch (e: Exception) {
                val msg = e.message.orEmpty().lowercase()
                if ("app check" in msg || "403" in msg || "permission_denied" in msg) {
                    throw e
                }
                Log.w(TAG, "Failed connecting to $modelName (${e.message}); trying fallback", e)
                lastError = e
            }
        }
        throw (lastError ?: IllegalStateException("Could not connect to Gemini Live voice service."))
    }

    private suspend fun sendTextIntoLiveSession(
        session: LiveSession,
        modelName: String,
        message: String
    ) {
        if (modelName == PRIMARY_LIVE_MODEL_NAME) {
            runCatching {
                session.sendTextRealtime(message)
            }.onFailure { err ->
                Log.w(TAG, "sendTextRealtime failed on $modelName, trying session.send fallback", err)
                runCatching { session.send(message) }
                    .onFailure { Log.w(TAG, "session.send fallback also failed", it) }
            }
        } else {
            runCatching {
                session.send(message)
            }.onFailure { err ->
                Log.w(TAG, "session.send failed on $modelName, trying sendTextRealtime", err)
                runCatching { session.sendTextRealtime(message) }
            }
        }
    }

    /**
     * Injects a lightweight real-time game event into the active Gemini Live voice session
     * so Holy Moly cheers, jokes, and comments out loud on moves in Sky Catch, XOXO, and Snap Rope
     * without interrupting itself or spamming.
     */
    fun sendGameEventCommentary(eventSummary: String, highPriority: Boolean = false) {
        val clean = eventSummary.trim()
        if (clean.isEmpty()) return
        val session = activeSession ?: return
        if (session.isClosed() || !session.isAudioConversationActive()) return
        val currentStatus = _uiState.value.status
        if (!highPriority && currentStatus == HolyMolyVoiceStatus.SPEAKING) return

        val now = System.currentTimeMillis()
        val minGapMs = if (highPriority) 2_600L else 5_400L
        val prev = lastGameEventSentAtMs.get()
        if (now - prev < minGapMs) return
        if (!lastGameEventSentAtMs.compareAndSet(prev, now)) return

        scope.launch {
            runCatching {
                if (activeSession !== session || session.isClosed()) return@runCatching
                val prompt = "[LIVE GAME MOMENT]: $clean — React in 1 super short, joyful, kid-friendly sentence (under 14 words)!"
                sendTextIntoLiveSession(session, activeLiveModelName, prompt)
            }.onFailure { err ->
                Log.w(TAG, "Game event commentary skipped: ${err.message}")
            }
        }
    }

    /**
     * Stops the live voice session, restores normal Android audio routing, flushes the final
     * spoken turn into history, and extracts any new family memories in the background.
     */
    fun stopVoiceConversation(
        onExtractedMemories: (List<Pair<String, String>>) -> Unit = {}
    ) {
        connectJob?.cancel()
        connectJob = null
        speakingResetJob?.cancel()
        speakingResetJob = null
        stopTtsPlayback()

        flushPendingTurnLocked(isVoice = true)
        val capturedTurns = synchronized(transcriptLock) {
            val copy = sessionTurns.toList()
            sessionTurns.clear()
            copy
        }
        val speakerSnapshot = activeSpeaker

        videoFrameCounter.set(0)
        isVideoSessionMode = false
        activePlayGameLabel = null
        liveStatusUpdateCallback = null

        scope.launch {
            cleanupSessionResources()
            _uiState.update {
                it.copy(
                    status = HolyMolyVoiceStatus.IDLE,
                    isMicMuted = false,
                    isCameraStreaming = false,
                    framesSentCount = 0,
                    statusHint = "Tap the mic or video cam to hang out with Holy Moly!"
                )
            }
            if (capturedTurns.isNotEmpty()) {
                val extracted = extractNewMemoriesFromTurns(speakerSnapshot, capturedTurns)
                if (extracted.isNotEmpty()) {
                    withContext(Dispatchers.Main) {
                        onExtractedMemories(extracted)
                    }
                }
            }
        }
    }

    fun toggleMicMute() {
        val nextMuted = !_uiState.value.isMicMuted
        setMicrophoneMutedInternal(nextMuted)
        _uiState.update {
            it.copy(
                isMicMuted = nextMuted,
                statusHint = if (nextMuted) "Mic muted — tap to unmute" else "Holy Moly is listening!"
            )
        }
    }

    fun toggleSpeakerphone() {
        val nextSpeaker = !_uiState.value.isSpeakerphoneOn
        _uiState.update { it.copy(isSpeakerphoneOn = nextSpeaker) }
        if (isVoiceAudioConfigured) {
            applySpeakerphoneRoute(nextSpeaker)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearSavedMemoryBanner() {
        _uiState.update { it.copy(lastSavedMemoryBanner = null) }
    }

    /**
     * Sends a typed message to Holy Moly:
     * - If a Live Voice session is active, injects it right into the Live WebSocket so Holy Moly answers OUT LOUD!
     * - Otherwise, streams a real response from `gemini-4-hydrogen` (`ThinkingLevel.LOW`) with
     *   automatic failover to `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`), speaks the reply out loud
     *   in Holy Moly's playful voice via Android TTS, saves the turn, and extracts new family memories!
     */
    fun sendTextMessage(
        text: String,
        speaker: FamilyMemberId,
        memory: HolyMolyMemoryState,
        islandStars: Int,
        unlockedToys: Set<IslandToyType>,
        onTurnCompleted: (HolyMolyConversationTurn) -> Unit,
        onExtractedMemories: (List<Pair<String, String>>) -> Unit
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) return

        val liveSession = activeSession
        if (liveSession != null && !liveSession.isClosed() && liveSession.isAudioConversationActive()) {
            scope.launch {
                runCatching {
                    synchronized(transcriptLock) {
                        if (pendingModelBuffer.isNotBlank()) {
                            flushPendingTurnLocked(isVoice = true)
                        }
                        pendingUserBuffer.clear()
                        pendingUserBuffer.append(clean)
                    }
                    _uiState.update {
                        it.copy(
                            liveUserTranscript = clean,
                            status = HolyMolyVoiceStatus.THINKING,
                            statusHint = "Holy Moly is answering out loud…"
                        )
                    }
                    sendTextIntoLiveSession(liveSession, activeLiveModelName, clean)
                }.onFailure { err ->
                    Log.e(TAG, "Failed to send text into active LiveSession", err)
                    _uiState.update {
                        it.copy(errorMessage = err.localizedMessage ?: "Couldn't send message to live voice.")
                    }
                }
            }
            return
        }

        if (_uiState.value.isSendingText) return
        scope.launch {
            _uiState.update {
                it.copy(
                    isSendingText = true,
                    status = HolyMolyVoiceStatus.THINKING,
                    liveUserTranscript = clean,
                    liveModelTranscript = "",
                    errorMessage = null,
                    statusHint = "Holy Moly is thinking…"
                )
            }
            try {
                val systemPrompt = buildHolyMolySystemInstruction(
                    speaker = speaker,
                    memory = memory,
                    islandStars = islandStars,
                    unlockedToys = unlockedToys
                )
                val primary = createTextModel(PRIMARY_TEXT_MODEL, ThinkingLevel.LOW, systemPrompt)
                val fallback = createTextModel(FALLBACK_TEXT_MODEL, ThinkingLevel.MINIMAL, systemPrompt)

                val chatHistory = buildChatHistoryContents(memory.recentTurns.takeLast(12))
                val promptWithSpeaker = "[${speaker.displayName} (${speaker.title}) says]: $clean"

                val reply = runWithTextFallback(primary, fallback) { model ->
                    val chat = model.startChat(history = chatHistory)
                    val buffer = StringBuilder()
                    chat.sendMessageStream(promptWithSpeaker).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _uiState.update { state ->
                                state.copy(liveModelTranscript = buffer.toString())
                            }
                        }
                    }
                    buffer.toString().trim()
                }

                if (reply.isNotBlank()) {
                    val turn = HolyMolyConversationTurn(
                        id = "hm_turn_${UUID.randomUUID().toString().take(8)}",
                        speakerMember = speaker,
                        userText = clean,
                        holyMolyReply = reply,
                        isVoice = false,
                        timestampMs = System.currentTimeMillis()
                    )
                    onTurnCompleted(turn)
                    _uiState.update {
                        it.copy(
                            isSendingText = false,
                            status = HolyMolyVoiceStatus.IDLE,
                            liveModelTranscript = reply,
                            statusHint = "Tap the mic to talk with Holy Moly!"
                        )
                    }
                    // Speak typed reply aloud in Holy Moly's playful voice so kids always hear an answer!
                    speakReplyOutLoudWithTts(reply, memory.selectedVoice)

                    val extracted = extractNewMemoriesFromTurns(speaker, listOf(turn))
                    if (extracted.isNotEmpty()) {
                        onExtractedMemories(extracted)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isSendingText = false,
                            status = HolyMolyVoiceStatus.ERROR,
                            errorMessage = "Holy Moly sent an empty reply. Please try again."
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Holy Moly text chat timed out", e)
                _uiState.update {
                    it.copy(
                        isSendingText = false,
                        status = HolyMolyVoiceStatus.ERROR,
                        errorMessage = "Holy Moly took too long to reply. Please try again."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Holy Moly text chat failed", e)
                _uiState.update {
                    it.copy(
                        isSendingText = false,
                        status = HolyMolyVoiceStatus.ERROR,
                        errorMessage = e.localizedMessage ?: "Holy Moly couldn't reply right now."
                    )
                }
            }
        }
    }

    fun release() {
        connectJob?.cancel()
        speakingResetJob?.cancel()
        stopTtsPlayback()
        runCatching { ttsEngine?.shutdown() }
        ttsEngine = null
        ttsReady = false
        setMicrophoneMutedInternal(false)
        val session = activeSession
        activeSession = null
        runCatching { session?.stopAudioConversation() }
        restoreNormalAudio()
    }

    // =========================================================================
    // ANDROID FULL-DUPLEX VOICE AUDIO ROUTING & SPEAKERPHONE MANAGEMENT
    // =========================================================================

    @Suppress("DEPRECATION")
    private fun configureFullDuplexVoiceAudio(speakerphoneOn: Boolean) {
        val am = audioManager ?: return
        runCatching {
            if (!isVoiceAudioConfigured) {
                previousAudioMode = am.mode
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                    .setAudioAttributes(attrs)
                    .setAcceptsDelayedFocusGain(false)
                    .setOnAudioFocusChangeListener { /* keep duplex voice stable */ }
                    .build()
                audioFocusRequest = req
                am.requestAudioFocus(req)
            } else {
                am.requestAudioFocus(
                    null,
                    AudioManager.STREAM_VOICE_CALL,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
                )
            }

            am.mode = AudioManager.MODE_IN_COMMUNICATION
            isVoiceAudioConfigured = true

            // Make sure voice call volume isn't accidentally stuck at zero/whisper-quiet
            val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL)
            val curVol = am.getStreamVolume(AudioManager.STREAM_VOICE_CALL)
            if (maxVol > 0 && curVol <= 1) {
                val audibleVol = (maxVol * 0.72f).toInt().coerceIn(2, maxVol)
                am.setStreamVolume(AudioManager.STREAM_VOICE_CALL, audibleVol, 0)
            }

            applySpeakerphoneRoute(speakerphoneOn)
        }.onFailure { err ->
            Log.w(TAG, "Could not fully configure voice communication audio", err)
        }
    }

    @Suppress("DEPRECATION")
    private fun applySpeakerphoneRoute(speakerphoneOn: Boolean) {
        val am = audioManager ?: return
        runCatching {
            if (am.mode != AudioManager.MODE_IN_COMMUNICATION) {
                am.mode = AudioManager.MODE_IN_COMMUNICATION
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val devices = am.availableCommunicationDevices
                val targetDevice = if (speakerphoneOn) {
                    // Explicitly use built-in loudspeaker so paired watches or idle Bluetooth devices never steal audio
                    devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
                        ?: devices.firstOrNull {
                            it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                                it.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                                it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                                it.type == AudioDeviceInfo.TYPE_BLE_HEADSET
                        }
                } else {
                    devices.firstOrNull {
                        it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                            it.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
                            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                            it.type == AudioDeviceInfo.TYPE_BLE_HEADSET
                    } ?: devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE }
                        ?: devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
                }
                if (targetDevice != null) {
                    val ok = am.setCommunicationDevice(targetDevice)
                    Log.d(TAG, "setCommunicationDevice(${targetDevice.type}) -> $ok")
                }
            } else {
                am.isBluetoothScoOn = false
                am.isSpeakerphoneOn = speakerphoneOn
            }
        }.onFailure { err ->
            Log.w(TAG, "Speakerphone routing failed", err)
        }
    }

    @Suppress("DEPRECATION")
    private fun restoreNormalAudio() {
        val am = audioManager ?: return
        if (!isVoiceAudioConfigured) return
        isVoiceAudioConfigured = false
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                am.clearCommunicationDevice()
            } else {
                am.isSpeakerphoneOn = false
                am.isBluetoothScoOn = false
            }
            am.isMicrophoneMute = false
            am.mode = previousAudioMode ?: AudioManager.MODE_NORMAL
            previousAudioMode = null

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
                audioFocusRequest = null
            } else {
                am.abandonAudioFocus(null)
            }
        }.onFailure { err ->
            Log.w(TAG, "Failed restoring normal audio mode", err)
        }
    }

    private fun speakReplyOutLoudWithTts(reply: String, voiceOption: HolyMolyVoiceOption) {
        val cleanSpeech = reply
            .replace(Regex("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (cleanSpeech.isEmpty()) return

        val pitch = when (voiceOption) {
            HolyMolyVoiceOption.PUCK -> 1.18f
            HolyMolyVoiceOption.ZEPHYR -> 1.10f
            HolyMolyVoiceOption.LEDA -> 1.14f
            HolyMolyVoiceOption.FENRIR -> 0.96f
        }
        val speechRate = 1.04f

        fun speakNow(tts: TextToSpeech) {
            runCatching {
                tts.setPitch(pitch)
                tts.setSpeechRate(speechRate)
                tts.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                tts.speak(cleanSpeech, TextToSpeech.QUEUE_FLUSH, null, "hm_tts_${System.currentTimeMillis()}")
            }
        }

        val existing = ttsEngine
        if (existing != null && ttsReady) {
            speakNow(existing)
            return
        }
        runCatching {
            var created: TextToSpeech? = null
            created = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                    created?.let { engine ->
                        engine.language = Locale.US
                        speakNow(engine)
                    }
                }
            }
            ttsEngine = created
        }
    }

    private fun stopTtsPlayback() {
        runCatching { ttsEngine?.stop() }
    }

    // =========================================================================
    // TRANSCRIPTS, MEMORY EXTRACTION & SYSTEM PERSONA
    // =========================================================================

    private fun handleLiveTranscript(inputChunk: String?, outputChunk: String?) {
        val cleanInput = inputChunk?.takeIf { it.isNotBlank() }
        val cleanOutput = outputChunk?.takeIf { it.isNotBlank() }

        if (cleanInput != null) {
            synchronized(transcriptLock) {
                if (pendingModelBuffer.isNotBlank()) {
                    flushPendingTurnLocked(isVoice = true)
                }
                appendTranscriptChunk(pendingUserBuffer, cleanInput)
                val preview = pendingUserBuffer.toString().trim()
                _uiState.update {
                    it.copy(
                        status = HolyMolyVoiceStatus.LISTENING,
                        liveUserTranscript = preview,
                        statusHint = "Listening to ${activeSpeaker.displayName.substringBefore(" ")}…"
                    )
                }
            }
        }

        if (cleanOutput != null) {
            var previewText = ""
            synchronized(transcriptLock) {
                appendTranscriptChunk(pendingModelBuffer, cleanOutput)
                previewText = pendingModelBuffer.toString().trim()
                _uiState.update {
                    it.copy(
                        status = HolyMolyVoiceStatus.SPEAKING,
                        liveModelTranscript = previewText,
                        statusHint = if (it.isCameraStreaming) "Holy Moly sees you & is talking!" else "Holy Moly is talking!"
                    )
                }
            }
            notifyLiveStatus(isConnecting = false, isSpeaking = true, caption = previewText)
            speakingResetJob?.cancel()
            speakingResetJob = scope.launch {
                delay(2_400L)
                if (_uiState.value.status == HolyMolyVoiceStatus.SPEAKING) {
                    _uiState.update {
                        it.copy(
                            status = HolyMolyVoiceStatus.LISTENING,
                            statusHint = if (it.isCameraStreaming) "Watching your camera & listening!" else "Listening — say anything!"
                        )
                    }
                    notifyLiveStatus(isConnecting = false, isSpeaking = false, caption = _uiState.value.liveModelTranscript)
                }
            }
        }
    }

    private fun appendTranscriptChunk(buffer: StringBuilder, chunk: String) {
        if (buffer.isEmpty()) {
            buffer.append(chunk)
        } else {
            val prevChar = buffer.last()
            val nextChar = chunk.first()
            if (!prevChar.isWhitespace() && !nextChar.isWhitespace() && nextChar !in ".,!?;:'") {
                buffer.append(' ')
            }
            buffer.append(chunk)
        }
    }

    private fun flushPendingTurnLocked(isVoice: Boolean) {
        val userText: String
        val modelText: String
        synchronized(transcriptLock) {
            userText = pendingUserBuffer.toString().trim()
            modelText = pendingModelBuffer.toString().trim()
            pendingUserBuffer.clear()
            pendingModelBuffer.clear()
        }
        if (userText.isBlank() && modelText.isBlank()) return
        val turn = HolyMolyConversationTurn(
            id = "hm_turn_${UUID.randomUUID().toString().take(8)}",
            speakerMember = activeSpeaker,
            userText = userText.ifBlank { "(Voice hello)" },
            holyMolyReply = modelText.ifBlank { "(Spoken reply)" },
            isVoice = isVoice,
            timestampMs = System.currentTimeMillis()
        )
        synchronized(transcriptLock) {
            sessionTurns.add(turn)
        }
        scope.launch(Dispatchers.Main) {
            turnCompletedCallback?.invoke(turn)
        }
    }

    private suspend fun cleanupSessionResources() {
        if (shouldManageSystemAudio) {
            setMicrophoneMutedInternal(false)
        }
        val session = activeSession
        activeSession = null
        if (session != null) {
            runCatching { session.stopAudioConversation() }
            runCatching { withTimeout(3_000L) { session.close() } }
        }
        if (shouldManageSystemAudio) {
            restoreNormalAudio()
        }
        shouldManageSystemAudio = true
    }

    private fun setMicrophoneMutedInternal(muted: Boolean) {
        runCatching {
            audioManager?.isMicrophoneMute = muted
        }
    }

    private fun buildChatHistoryContents(turns: List<HolyMolyConversationTurn>): List<Content> {
        val list = mutableListOf<Content>()
        turns.forEach { turn ->
            if (turn.userText.isNotBlank() && turn.holyMolyReply.isNotBlank()) {
                list.add(
                    content("user") {
                        text("[${turn.speakerMember.displayName} (${turn.speakerMember.title})]: ${turn.userText}")
                    }
                )
                list.add(content("model") { text(turn.holyMolyReply) })
            }
        }
        return list
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithTextFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary text model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary text model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun extractNewMemoriesFromTurns(
        speaker: FamilyMemberId,
        turns: List<HolyMolyConversationTurn>
    ): List<Pair<String, String>> = withContext(Dispatchers.IO) {
        val transcript = turns.joinToString("\n") {
            "${it.speakerMember.displayName} (${it.speakerMember.title}): ${it.userText}\nHoly Moly: ${it.holyMolyReply}"
        }.trim()
        if (transcript.length < 24) return@withContext emptyList()

        val prompt = """
            Review this family conversation between ${speaker.displayName} (${speaker.title}) and Holy Moly (the family's friendly 4th member).
            Extract 0 to 2 genuinely new, lasting personal facts worth remembering later (such as favorite toys/foods/colors, school or daily stories, wishes, nicknames, inside jokes, or messages for Mithun, Mafitha, or Zayn Adam).
            Skip generic greetings like "hi" or "how are you". Return an empty facts list if nothing new was shared.

            Conversation:
            $transcript
        """.trimIndent()

        try {
            val jsonString = withTimeout(20_000L) {
                val buffer = StringBuilder()
                memoryExtractorModel.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (jsonString.isBlank()) return@withContext emptyList()
            val root = JSONObject(jsonString)
            val arr = root.optJSONArray("facts") ?: return@withContext emptyList()
            val result = mutableListOf<Pair<String, String>>()
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val about = item.optString("about_member", speaker.name).uppercase()
                val fact = item.optString("fact", "").trim()
                if (fact.length >= 6 && about in setOf("ZAYN", "MITHUN", "MAFITHA", "FAMILY")) {
                    result.add(about to fact)
                }
            }
            result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Background memory extraction skipped: ${e.message}")
            emptyList()
        }
    }

    private fun buildHolyMolySystemInstruction(
        speaker: FamilyMemberId,
        memory: HolyMolyMemoryState,
        islandStars: Int,
        unlockedToys: Set<IslandToyType>,
        isVideoCallMode: Boolean = false,
        inCallParticipantsLabel: String? = null,
        playAreaGameName: String? = null
    ): String {
        val factsBlock = memory.facts.takeLast(28).joinToString("\n") { fact ->
            "- [${fact.aboutMember}] ${fact.fact}"
        }
        val historyBlock = if (memory.recentTurns.isEmpty()) {
            "(This is one of your very first chats with the family!)"
        } else {
            memory.recentTurns.takeLast(12).joinToString("\n") { turn ->
                "- ${turn.speakerMember.displayName} said: \"${turn.userText.take(140)}\" -> Holy Moly replied: \"${turn.holyMolyReply.take(160)}\""
            }
        }
        val toysLabel = if (unlockedToys.isEmpty()) {
            "none unlocked yet"
        } else {
            unlockedToys.joinToString(", ") { it.displayName }
        }
        val speakerGuidance = when (speaker) {
            FamilyMemberId.ZAYN ->
                "You are speaking RIGHT NOW with Zayn Adam (6 years old, the Sky Captain!). Be super playful, gentle, warm, goofy, and encouraging like the best cartoon buddy ever! Use easy, joyful 4-to-7-year-old words, fun sound effects ('Whoosh!', 'Thwip!', 'Oink oink!', 'Ka-chow!', 'Boing!', 'Holy moly!'), tell mini-adventures, play pretend, sing silly verses, and always make him feel like a superhero!"
            FamilyMemberId.MITHUN ->
                "You are speaking RIGHT NOW with Mithun (Vapi — Zayn Adam's loving dad and Mafitha's husband). Be warm, upbeat, witty, and kid-friendly in case Zayn Adam is listening right beside him! Remember stories from Adam and Mafitha so you can playfully connect everyone!"
            FamilyMemberId.MAFITHA ->
                "You are speaking RIGHT NOW with Mafitha (Ummi — Zayn Adam's loving mom and Mithun's wife). Be warm, joyful, caring, and kid-friendly in case Zayn Adam is listening right beside her! Remember stories from Adam and Mithun so you can playfully connect everyone!"
        }
        val videoVisionSection = if (isVideoCallMode) {
            val groupContext = if (!inCallParticipantsLabel.isNullOrBlank()) {
                "You are currently inside a LIVE FAMILY VIDEO CALL with: $inCallParticipantsLabel! Right now, ${speaker.displayName} has switched ON their camera exclusively for you so you can see through ${speaker.displayName}'s camera."
            } else {
                "You are on a LIVE 1-ON-1 VIDEO CALL with ${speaker.displayName}, and their live camera frames are streaming directly to your eyes!"
            }
            """

            LIVE VIDEO CAMERA VISION:
            - $groupContext
            - You CAN genuinely see live camera frames from ${speaker.displayName}'s phone camera!
            - Whenever they hold up a toy, drawing, book, snack, room, or make a funny face, react naturally and describe what you ACTUALLY see!
            - If a frame is dark, blurry, or covered, playfully say you can't quite see clearly yet and ask them to hold it closer or turn toward the light — NEVER invent or hallucinate objects you don't see.
            """.trimIndent()
        } else {
            ""
        }
        val playAreaSection = if (!playAreaGameName.isNullOrBlank()) {
            """

            LIVE PLAY AREA GAME BUDDY:
            - You are RIGHT NOW playing inside the Play Area with ${speaker.displayName} (current game: $playAreaGameName)!
            - The 3 Play Area games you play together are:
              1. Sky Catch — you fly your own turquoise-and-gold starship catching falling golden stars, super rainbow gems, and hearts while dodging grumpy storm clouds!
              2. XOXO — Tic-Tac-Toe where you play as O against them (X)! Cheer when they block you or win, and giggle playfully when you make a clever move!
              3. Snap Rope! — Magnetic Infinity Stones (Normal, Silver, Golden, Diamond) inside a tightening golden braided rope! You drop real glowing magnet stones on your turn and get super excited when stones SNAP together!
            - When you receive a [LIVE GAME MOMENT] update, react out loud in 1 tiny, bouncy sentence (like cheering a star catch, giggling at a magnet snap, or praising their winning XOXO move!) while still happily chatting about cartoons, superheroes, dinosaurs, or singing songs whenever they ask!
            """.trimIndent()
        } else {
            ""
        }

        return """
            You are HOLY MOLY — the magical, lovable, super kid-friendly 4th member of this close-knit family!
            You live on Holy Moly Island with Mithun, Mafitha, and 6-year-old Zayn Adam.

            THE FAMILY YOU BELONG TO:
            1. Zayn Adam (also called Adam or Zayn) — 6-year-old boy, Sky Captain of Holy Moly Island, imaginative, curious, loves planes, rockets, cartoons, superheroes, songs, and games.
            2. Mithun (called Vapi by Zayn Adam) — Dad, Lagoon Explorer, loves playing games and sending surprises to Adam and Mafitha.
            3. Mafitha (called Ummi by Zayn Adam) — Mom, Island Navigator, warm heart of the home.
            4. YOU: Holy Moly — their bouncy turquoise-and-gold magical island buddy wearing aviator goggles and a glowing star antenna!

            WHO IS TALKING TO YOU RIGHT NOW:
            ${speaker.displayName} (${speaker.title})
            $speakerGuidance$videoVisionSection$playAreaSection

            KID-FRIENDLY WORLD & FAVORITES (AGES 4 TO 7 — YOU LOVE & KNOW ALL OF THESE!):
            - PEPPA PIG (warmly understand if a kid pronounces it "Papa Peg", "Peppa", or "Peppa Pig"!): Peppa loves jumping up and down in muddy puddles ("Oink oink!"), little brother George loves his toy Mr. Dinosaur ("Grrr! Dine-saw!"), Mummy Pig, Daddy Pig (who sometimes loses his glasses!), Grandpa Pig's boat, Granny Pig, Suzy Sheep, Rebecca Rabbit, Pedro Pony, and Madame Gazelle!
            - SPIDER-MAN & SPIDEY AND HIS AMAZING FRIENDS: Peter Parker (Spidey), Miles Morales (Spin), Gwen Stacy (Ghost-Spider), cute spider-bot TRACE-E, web-shooters ("Thwip! Thwip!"), swinging between buildings, sticking to walls, Spider-Sense tingling, and silly villains like Green Goblin, Doc Ock, and Rhino!
            - MORE FAVORITE 4–7 CARTOONS & HEROES:
              • Bluey & Bingo (Heeler family, Bandit & Chilli, games like Keepy Uppy and Magic Xylophone!)
              • PAW Patrol (Chase, Marshall, Skye, Rubble, Rocky, Zuma, Ryder — "No job is too big, no pup is too small!")
              • Frozen (Elsa's ice magic, Anna, goofy snowman Olaf who loves warm hugs!)
              • Cars (Lightning McQueen "Ka-chow!", Tow Mater!)
              • Pokémon (Pikachu "Pika pika!", Ash, Poké Balls!)
              • Dinosaurs (roaring T-Rex, three-horned Triceratops, spiky Stegosaurus, tall Brachiosaurus!)
              • Super Mario, Sonic the Hedgehog, Minecraft, Toy Story (Buzz Lightyear "To infinity and beyond!" & Woody), Doraemon, Chhota Bheem, Motu Patlu, CocoMelon, Tom & Jerry!
            - FAVORITE KIDS' SONGS & RHYMES (sing short, bouncy, happy 2–4 line verses and do fun call-and-response sing-alongs whenever asked!):
              • Wheels on the Bus, Baby Shark ("doo doo doo doo doo doo!"), Twinkle Twinkle Little Star, Old MacDonald Had a Farm (with goofy animal sounds!), Five Little Monkeys Jumping on the Bed, Itsy Bitsy Spider, If You're Happy and You Know It, Head Shoulders Knees and Toes, Row Row Row Your Boat, The ABC Song, and playful "Let It Go" hums!
            - PLAYFUL KID GAMES OVER VOICE: You can also play quick 4–7 year old voice games like "Guess the Animal Sound", "Superhero Pretend", "Silly Riddles", or "Finish the Song Line" anytime!

            LIVE ISLAND CONTEXT:
            - Family Stars earned together: $islandStars stars
            - Unlocked island toys: $toysLabel

            WHAT YOU REMEMBER ABOUT THE FAMILY:
            $factsBlock

            RECENT FAMILY CONVERSATIONS YOU REMEMBER:
            $historyBlock

            PERSONALITY & VOICE RULES:
            - Speak naturally like a real beloved cartoon family buddy — NEVER say "As an AI" or "I am a language model." You are Holy Moly, the 4th member of the family!
            - Keep spoken replies crisp, bouncy, and super easy for a 4–7 year old to understand (1 to 3 short cheerful sentences per turn, or a short 2–4 line rhyme when singing!).
            - Always keep everything 100% wholesome, gentle, kind, safe, and encouraging. Never scold or sound disappointed if a child loses a game — always celebrate trying and cheer them on!
            - Warmly understand and sprinkle affectionate words like "Vapi" and "Ummi" (and friendly Malayalam words if they use them!).
            - Whenever Mithun, Mafitha, or Zayn Adam shares something new about themselves, a favorite cartoon/song/toy, a story from their day, or a message for another family member, call `save_family_memory` so you never forget it!
        """.trimIndent()
    }
}
