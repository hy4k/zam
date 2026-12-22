package com.example.ai

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.ToneGenerator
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.json.JSONObject
import java.util.Locale
import java.util.UUID

private const val MAGIC_TAG = "HolyMolyWordMatch"
private const val MAGIC_FAST_MODEL = "gemini-3.5-flash-lite"
private const val MAGIC_FALLBACK_MODEL = "gemini-4-neon"
private const val MAGIC_FAST_TIMEOUT_MS = 14_000L
private const val MAGIC_FALLBACK_TIMEOUT_MS = 24_000L

private const val PREFS_MAGIC_PLAY = "adam_magic_play_prefs_v2"
private const val KEY_MAGIC_PROGRESS = "adam_magic_progress_json"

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

/**
 * Pure Word Match engine for Holy Moly Play Arena:
 * progressive levels, combos, hint wand, TTS pronunciation, collectible gifts,
 * shared Family Star rewards, and AI-generated bonus levels.
 */
class AdamEnglishCoachManager(
    private val appContext: Context,
    private val scope: CoroutineScope,
    private val onAwardFamilyStars: (Int) -> Unit = {},
    private val onLevelCompleted: (VocabLevel, Int) -> Unit = { _, _ -> }
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val _uiState = MutableStateFlow(createInitialUiState())
    val uiState: StateFlow<AdamMagicUiState> = _uiState.asStateFlow()

    private var levelGenJob: Job? = null
    private var wrongFlashJob: Job? = null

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
            lastCheerLine = "Match ${level.pairs.size} pairs for ${level.gift.emoji}!"
        )
    }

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

    private fun createSchemaModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        systemPrompt: String,
        maxTokens: Int = 1536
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

    private val fastLevelGenModel by lazy {
        createSchemaModel(
            MAGIC_FAST_MODEL,
            ThinkingLevel.MINIMAL,
            bonusVocabLevelSchema,
            "Create a super fun, age-6 English vocabulary matching level with 5 crystal-clear emoji-to-word pairs and a cool surprise toy gift.",
            maxTokens = 1536
        )
    }
    private val fallbackLevelGenModel by lazy {
        createSchemaModel(
            MAGIC_FALLBACK_MODEL,
            ThinkingLevel.LOW,
            bonusVocabLevelSchema,
            "Create a super fun, age-6 English vocabulary matching level with 5 crystal-clear emoji-to-word pairs and a cool surprise toy gift.",
            maxTokens = 2048
        )
    }

    // =========================================================================
    // AUDIO & ERROR CONTROLS
    // =========================================================================

    fun toggleSoundEnabled() {
        val next = !_uiState.value.soundEnabled
        if (!next) stopVoice()
        _uiState.update { it.copy(soundEnabled = next) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun speakWord(word: String) {
        if (!_uiState.value.soundEnabled) return
        speakText(word, slow = true)
    }

    // =========================================================================
    // WORD MATCH MINI-GAME LOGIC (LEVELS, POINTS, COMBOS, GIFTS)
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
                    lastCheerLine = "Hint: ${unmatched.emoji} = ${unmatched.word}"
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
            speakText("Woohoo! You unlocked ${gift.name}!", slow = false)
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
            val totalRoundPoints = round.roundPoints + earnedPts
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
                        roundPoints = totalRoundPoints,
                        lastCheerLine = if (isLevelDone) {
                            "Level Clear! Tap 🎁"
                        } else {
                            "${matchedPair.emoji} ${matchedPair.word}! +$earnedPts"
                        },
                        pendingGiftToUnwrap = if (isLevelDone) level.gift else null,
                        giftUnwrapped = false
                    )
                )
            }

            if (isLevelDone) {
                onLevelCompleted(level, totalRoundPoints)
            }

            if (state.soundEnabled) {
                val line = if (isLevelDone) {
                    "Woohoo! You cleared ${level.title}! Tap your gift!"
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
                        lastCheerLine = "Oops! Try another pair"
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
                val prompt = "Create Level $nextLevelNum for a 6-year-old with a brand-new fun theme NOT in [$existingTitles]. Include 5 vivid English vocabulary word pairs and 1 exciting toy gift."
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
                                        clue = obj.optString("clue", "Fun word").trim(),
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
                            name = root.optString("giftName", "Golden Toy").trim(),
                            funNote = root.optString("giftNote", "A special prize!").trim(),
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
                            errorMessage = "Couldn't build level. Try again!"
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
                        errorMessage = formatFriendlyAiError(e, "Couldn't create level right now.")
                    )
                }
            }
        }
    }

    // =========================================================================
    // TTS & SOUND EFFECTS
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
        levelGenJob?.cancel()
        wrongFlashJob?.cancel()
        runCatching { ttsEngine?.stop() }
        runCatching { ttsEngine?.shutdown() }
        ttsEngine = null
        ttsReady = false
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }

    // =========================================================================
    // PERSISTENCE & AI FAILOVER HELPERS
    // =========================================================================

    private fun saveProgressLocked(
        pointsDelta: Int = 0,
        starsDelta: Int = 0,
        completedLevelId: String? = null,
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
            return "Monthly spending cap reached at ai.studio/spend."
        }
        return fallback
    }
}
