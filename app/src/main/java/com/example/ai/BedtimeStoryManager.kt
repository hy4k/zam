package com.example.ai

import android.content.Context
import android.media.AudioAttributes
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.data.model.FamilyMemberId
import com.example.data.model.HolyMolyMemoryState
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
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.Locale
import java.util.UUID

private const val STORY_TAG = "BedtimeStoryMgr"
private const val STORY_PRIMARY_MODEL = "gemini-4-hydrogen"
private const val STORY_FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val STORY_PRIMARY_TIMEOUT_MS = 25_000L
private const val STORY_FALLBACK_TIMEOUT_MS = 35_000L

private val STORY_TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val STORY_NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val STORY_TRANSIENT_PHRASES = listOf(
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

enum class StoryHeroCompanion(
    val displayName: String,
    val emoji: String,
    val tagline: String,
    val promptDetail: String
) {
    SPIDER_MAN(
        displayName = "Spider-Man",
        emoji = "🕸️",
        tagline = "Thwip! Web-swinging hero",
        promptDetail = "Spider-Man (friendly, funny Spidey with web-shooters that go 'Thwip! Thwip!' and a tingling Spider-Sense)"
    ),
    PAPA_PIG(
        displayName = "Papa Pig",
        emoji = "🐷",
        tagline = "Muddy puddles & giggles!",
        promptDetail = "Papa Pig (also affectionately called Peppa Pig — joyful, giggly, loves jumping in magical muddy puddles with cheerful 'Oink oink! Snort!' laughs)"
    ),
    GEORGE_DINO(
        displayName = "George & Dino",
        emoji = "🦕",
        tagline = "Grrr! Mr. Dinosaur",
        promptDetail = "little brother George carrying his beloved green toy Mr. Dinosaur ('Grrr! Dine-saw!')"
    ),
    VAPI_UMMI(
        displayName = "Vapi & Ummi",
        emoji = "💛",
        tagline = "Mithun & Mafitha",
        promptDetail = "Zayn Adam's loving dad Mithun (Vapi) and mom Mafitha (Ummi) cheering warmly from their cozy starlit treehouse"
    ),
    BLUEY_BINGO(
        displayName = "Bluey & Bingo",
        emoji = "🐾",
        tagline = "Keepy Uppy magic!",
        promptDetail = "playful sisters Bluey and Bingo bringing silly games like Keepy Uppy and Magic Xylophone"
    ),
    ELSA_OLAF(
        displayName = "Elsa & Olaf",
        emoji = "❄️",
        tagline = "Snowflakes & warm hugs",
        promptDetail = "Queen Elsa with gentle starry snowflake magic and goofy snowman Olaf who loves warm bedtime hugs"
    )
}

enum class StoryWorldTheme(
    val displayName: String,
    val emoji: String,
    val subtitle: String,
    val promptSetting: String
) {
    MOONLIGHT_TREEHOUSE(
        displayName = "Moonlight Cloud Castle",
        emoji = "🌙",
        subtitle = "Floating lanterns & starry treehouse",
        promptSetting = "a cozy floating Moonlight Cloud Castle wrapped around a glowing golden crescent moon with warm paper lanterns drifting through the sky"
    ),
    SPIDER_CANDY_FOREST(
        displayName = "Web-Swing Candy Forest",
        emoji = "🕸️",
        subtitle = "Marshmallow trees & glowing webs",
        promptSetting = "an enchanted Candy Forest where glowing silver spider-webs stretch like bouncy trampolines between fluffy marshmallow and cotton-candy trees"
    ),
    STARRY_PUDDLE_KINGDOM(
        displayName = "Starry Puddle Kingdom",
        emoji = "💦",
        subtitle = "Sparkly golden puddles & boots",
        promptSetting = "the Starry Muddy Puddle Kingdom where puddles shimmer like liquid gold stardust and splash tiny musical rainbows whenever you jump in"
    ),
    SLEEPY_DRAGON_ISLAND(
        displayName = "Sleepy Dragon Island",
        emoji = "🐉",
        subtitle = "Baby dragon's lost lullaby",
        promptSetting = "friendly Sleepy Dragon Island where a tiny puff-cloud baby dragon sneezes glowing glitter bubbles and needs help finding its bedtime lullaby"
    ),
    DREAMLAND_ROCKET(
        displayName = "Rocket to Dreamland",
        emoji = "🚀",
        subtitle = "Giggling planets & pillow moons",
        promptSetting = "a cozy pajama Rocket Ship zooming past smiling sleepy planets, ring-around Saturn slides, and a soft pillow moon"
    ),
    ENCHANTED_TOY_CASTLE(
        displayName = "Enchanted Toy Castle",
        emoji = "🏰",
        subtitle = "Starry parade of friendly toys",
        promptSetting = "an Enchanted Toy Castle where wooden airplanes, cuddly plushies, and glowing star blocks wake up for a gentle midnight friendship parade"
    )
}

enum class StoryMood(
    val displayName: String,
    val emoji: String,
    val ttsRate: Float,
    val promptTone: String
) {
    COZY_SLEEPY(
        displayName = "Cozy & Sleepy",
        emoji = "🌙",
        ttsRate = 0.86f,
        promptTone = "extra soothing, gentle, warm, calm bedtime rhythm with cozy sensory details (soft clouds, warm glow, gentle yawns, snuggly blankets)"
    ),
    SILLY_GIGGLY(
        displayName = "Silly & Giggly",
        emoji = "😄",
        ttsRate = 0.94f,
        promptTone = "bouncy, funny, lighthearted 6-year-old giggles, goofy sound effects, playful surprises, still winding down warmly for bedtime"
    ),
    HEROIC_FAIRY_TALE(
        displayName = "Heroic Fairy Tale",
        emoji = "⭐",
        ttsRate = 0.91f,
        promptTone = "magical classic fairy-tale wonder where 6-year-old Zayn Adam is the brave kind-hearted Sky Captain leading Spider-Man and Papa Pig on a joyful quest"
    )
}

data class StoryChoice(
    val id: String,
    val emoji: String,
    val label: String,
    val teaser: String
)

data class StoryChapter(
    val chapterNumber: Int,
    val storyTitle: String,
    val chapterTitle: String,
    val narrationParagraphs: List<String>,
    val soundEffectCue: String,
    val characterQuoteSpeaker: String,
    val characterQuoteLine: String,
    val choices: List<StoryChoice>,
    val goodnightBlessing: String = ""
) {
    val isFinalChapter: Boolean
        get() = chapterNumber >= MAX_STORY_CHAPTERS || choices.isEmpty()

    companion object {
        const val MAX_STORY_CHAPTERS = 4
    }
}

data class SavedBedtimeTale(
    val id: String,
    val title: String,
    val world: StoryWorldTheme,
    val companions: List<StoryHeroCompanion>,
    val chapters: List<StoryChapter>,
    val createdAtMs: Long
)

data class BedtimeStoryUiState(
    val selectedCompanions: Set<StoryHeroCompanion> = setOf(
        StoryHeroCompanion.SPIDER_MAN,
        StoryHeroCompanion.PAPA_PIG
    ),
    val selectedWorld: StoryWorldTheme = StoryWorldTheme.MOONLIGHT_TREEHOUSE,
    val selectedMood: StoryMood = StoryMood.COZY_SLEEPY,
    val customWish: String = "",
    val activeChapters: List<StoryChapter> = emptyList(),
    val viewingChapterIndex: Int = 0,
    val isGenerating: Boolean = false,
    val generatingHint: String = "Holy Moly is opening the golden storybook…",
    val isNarratingAloud: Boolean = false,
    val autoNarrateEnabled: Boolean = true,
    val activeParagraphIndex: Int = -1,
    val errorMessage: String? = null,
    val savedTales: List<SavedBedtimeTale> = emptyList()
) {
    val currentChapter: StoryChapter?
        get() = activeChapters.getOrNull(viewingChapterIndex)

    val hasActiveStory: Boolean
        get() = activeChapters.isNotEmpty()
}

/**
 * Interactive Bedtime Story & Fairy Tale Engine powered by Firebase AI Logic (`Firebase.ai`):
 * - Uses `gemini-4-hydrogen` (`ThinkingLevel.LOW`) with automatic split-timeout failover to
 *   `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`).
 * - Streams structured JSON (`Schema.obj(...)` + `generateContentStream`) so Holy Moly weaves
 *   interactive multi-chapter fairy tales starring Zayn Adam alongside Spider-Man and Papa Pig.
 * - Includes gentle expressive Android TTS narration with real-time paragraph highlighting.
 */
class BedtimeStoryManager(
    private val appContext: Context,
    private val scope: CoroutineScope
) {
    private val _uiState = MutableStateFlow(BedtimeStoryUiState())
    val uiState: StateFlow<BedtimeStoryUiState> = _uiState.asStateFlow()

    private var generationJob: Job? = null
    private var currentNarrationParagraphs: List<String> = emptyList()
    private var currentNarrationSessionId: String = ""

    @Volatile
    private var ttsEngine: TextToSpeech? = null
    @Volatile
    private var ttsReady: Boolean = false

    private val chapterSchema = Schema.obj(
        properties = mapOf(
            "storyTitle" to Schema.string(
                description = "A charming, magical fairy-tale title featuring Zayn Adam and his friends."
            ),
            "chapterTitle" to Schema.string(
                description = "Short chapter title like 'Chapter 1: The Glowing Web Bridge'."
            ),
            "narrationParagraphs" to Schema.array(
                items = Schema.string(
                    description = "One warm, vivid read-aloud paragraph (2 to 3 short sentences, easy for a 4-to-7-year-old)."
                ),
                description = "Exactly 3 short paragraphs narrated warmly by Holy Moly in pajama storyteller costume."
            ),
            "soundEffectCue" to Schema.string(
                description = "Playful read-aloud sound effect cue, e.g. '✨ Twinkle… Thwip! Oink oink!'."
            ),
            "characterQuoteSpeaker" to Schema.string(
                description = "Name of the co-star speaking a fun line (e.g., 'Spider-Man', 'Papa Pig', or 'Holy Moly')."
            ),
            "characterQuoteLine" to Schema.string(
                description = "One short, joyful, in-character spoken quote to Zayn Adam."
            ),
            "choices" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "emoji" to Schema.string(description = "One cute single emoji for this choice."),
                        "label" to Schema.string(description = "Short 3-to-7 word action button label for Zayn Adam."),
                        "teaser" to Schema.string(description = "Short 4-to-9 word playful hint of what might happen.")
                    )
                ),
                description = "Exactly 3 magical choices for what Zayn Adam, Spider-Man, and Papa Pig do next. Must be an empty array ONLY on the final sleepy ending chapter."
            ),
            "goodnightBlessing" to Schema.string(
                description = "A warm, cozy goodnight tuck-in wish for Zayn Adam (filled on the final chapter, empty string on earlier chapters)."
            )
        ),
        optionalProperties = listOf("goodnightBlessing")
    )

    private fun storySystemInstruction(): String = """
        You are HOLY MOLY in your cozy velvet starry-nightcap and golden-storybook Bedtime Storyteller costume!
        You are narrating an interactive, wholesome, magical bedtime fairy tale for 6-year-old ZAYN ADAM (the brave, kind Sky Captain of Holy Moly Island, whose loving dad is Mithun/Vapi and loving mom is Mafitha/Ummi).

        ESSENTIAL STORYTELLING RULES:
        - Zayn Adam is ALWAYS the star hero of the story! Address him warmly by name ("Zayn Adam").
        - Keep every sentence joyful, vivid, cozy, 100% safe, gentle, and super easy for a 4-to-7-year-old child to picture and hear read aloud.
        - Never include anything scary, violent, dark, or stressful — even any tiny obstacle (like a lost star, a sleepy dragon's hiccups, or a missing puddle rainbow) is cute, silly, and solved with kindness, laughter, and teamwork!
        - When Spider-Man is in the story, include cheerful web-slinging moments ("Thwip! Thwip!"), gentle Spider-Sense tingles, and superhero teamwork!
        - When Papa Pig (Peppa Pig) is in the story, include cheerful giggles ("Oink oink! Snort!"), shiny rainbow boots, and magical muddy puddle splashes!
        - Keep each paragraph concise (2–3 sentences, warm rhythmic read-aloud cadence).
        - On non-final chapters (Chapters 1 to 3), provide exactly 3 fun, distinct interactive choices so Zayn Adam gets to pick where the adventure goes next!
        - On the final chapter (Chapter 4 or when a sleepy ending is requested), wrap up the adventure joyfully with everyone cozy under twinkling stars, return an EMPTY `choices` array `[]`, and include a heartfelt `goodnightBlessing` wishing sweet dreams to Zayn Adam, Vapi, and Ummi.
    """.trimIndent()

    private fun createStoryModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = chapterSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(storySystemInstruction()) }
        )

    private val primaryStoryModel: GenerativeModel by lazy {
        createStoryModel(STORY_PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackStoryModel: GenerativeModel by lazy {
        createStoryModel(STORY_FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    fun toggleCompanion(companion: StoryHeroCompanion) {
        _uiState.update { state ->
            val current = state.selectedCompanions
            val updated = if (companion in current) {
                if (current.size <= 1) current else current - companion
            } else {
                current + companion
            }
            state.copy(selectedCompanions = updated)
        }
    }

    fun selectWorld(world: StoryWorldTheme) {
        _uiState.update { it.copy(selectedWorld = world) }
    }

    fun selectMood(mood: StoryMood) {
        _uiState.update { it.copy(selectedMood = mood) }
    }

    fun updateCustomWish(wish: String) {
        _uiState.update { it.copy(customWish = wish.take(90)) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun toggleAutoNarrate() {
        val next = !_uiState.value.autoNarrateEnabled
        _uiState.update { it.copy(autoNarrateEnabled = next) }
        if (!next) {
            stopNarration()
        }
    }

    fun viewChapterAt(index: Int) {
        val chapters = _uiState.value.activeChapters
        if (index !in chapters.indices) return
        stopNarration()
        _uiState.update { it.copy(viewingChapterIndex = index, activeParagraphIndex = -1) }
    }

    fun resetToStoryBuilder() {
        generationJob?.cancel()
        stopNarration()
        _uiState.update {
            it.copy(
                activeChapters = emptyList(),
                viewingChapterIndex = 0,
                isGenerating = false,
                activeParagraphIndex = -1,
                errorMessage = null
            )
        }
    }

    fun openSavedTale(tale: SavedBedtimeTale) {
        generationJob?.cancel()
        stopNarration()
        _uiState.update {
            it.copy(
                selectedWorld = tale.world,
                selectedCompanions = tale.companions.toSet().ifEmpty {
                    setOf(StoryHeroCompanion.SPIDER_MAN, StoryHeroCompanion.PAPA_PIG)
                },
                activeChapters = tale.chapters,
                viewingChapterIndex = 0,
                isGenerating = false,
                activeParagraphIndex = -1,
                errorMessage = null
            )
        }
        val first = tale.chapters.firstOrNull()
        if (first != null && _uiState.value.autoNarrateEnabled) {
            narrateChapter(first)
        }
    }

    /**
     * Generates Chapter 1 of a brand-new personalized bedtime fairy tale starring
     * Zayn Adam alongside Spider-Man, Papa Pig, and any extra chosen buddies.
     */
    fun startNewStory(
        speaker: FamilyMemberId,
        familyMemory: HolyMolyMemoryState
    ) {
        val snapshot = _uiState.value
        val companions = snapshot.selectedCompanions.ifEmpty {
            setOf(StoryHeroCompanion.SPIDER_MAN, StoryHeroCompanion.PAPA_PIG)
        }
        val companionsPrompt = companions.joinToString("; ") { it.promptDetail }
        val wishBlock = snapshot.customWish.trim().takeIf { it.isNotEmpty() }?.let {
            "Special bedtime magic wish to weave in: \"$it\"."
        }.orEmpty()
        val zaynFacts = familyMemory.facts
            .filter { it.aboutMember == "ZAYN" || it.aboutMember == "FAMILY" }
            .takeLast(4)
            .joinToString("; ") { it.fact }
            .takeIf { it.isNotBlank() }
            ?.let { "Warm family details Holy Moly knows: $it." }
            .orEmpty()

        val prompt = """
            Begin Chapter 1 (of 4) of a brand-new interactive bedtime fairy tale!
            Star Hero: Zayn Adam (6 years old, listening right now with ${speaker.displayName}).
            Co-Stars joining Zayn Adam: $companionsPrompt.
            Magical Setting: ${snapshot.selectedWorld.promptSetting}.
            Story Mood: ${snapshot.selectedMood.promptTone}.
            $wishBlock
            $zaynFacts

            Open warmly with Holy Moly tucked in its starry nightcap welcoming Zayn Adam, set the sparkling fairy-tale scene right away, give Spider-Man and Papa Pig (or the chosen buddies) fun lively moments, and end Chapter 1 with 3 exciting, kid-friendly choices for what happens next!
        """.trimIndent()

        launchChapterGeneration(
            chapterNumber = 1,
            resetExisting = true,
            loadingHint = "Holy Moly is sprinkling stardust on Zayn Adam's new story…",
            prompt = prompt
        )
    }

    /**
     * Continues the active bedtime story based on the magical choice Zayn Adam tapped,
     * or wraps up with a cozy sleepy goodnight finale if [forceSleepyEnding] is true.
     */
    fun chooseNextBranch(
        choice: StoryChoice?,
        customTwist: String? = null,
        forceSleepyEnding: Boolean = false
    ) {
        val snapshot = _uiState.value
        val previousChapters = snapshot.activeChapters
        if (previousChapters.isEmpty() || snapshot.isGenerating) return

        val nextNumber = if (forceSleepyEnding) {
            StoryChapter.MAX_STORY_CHAPTERS
        } else {
            (previousChapters.size + 1).coerceAtMost(StoryChapter.MAX_STORY_CHAPTERS)
        }
        val isFinale = forceSleepyEnding || nextNumber >= StoryChapter.MAX_STORY_CHAPTERS
        val storyTitle = previousChapters.first().storyTitle
        val companions = snapshot.selectedCompanions.joinToString(", ") { it.displayName }

        val recap = previousChapters.joinToString("\n") { ch ->
            "Chapter ${ch.chapterNumber} (${ch.chapterTitle}): ${ch.narrationParagraphs.joinToString(" ")}"
        }.takeLast(1400)

        val chosenLine = when {
            !customTwist.isNullOrBlank() -> "Zayn Adam added a special magic twist: \"${customTwist.trim()}\""
            choice != null -> "Zayn Adam chose: ${choice.emoji} ${choice.label} (${choice.teaser})"
            else -> "Time to gently wind down the adventure into a cozy bedtime ending!"
        }

        val finaleInstructions = if (isFinale) {
            "THIS IS THE FINAL SLEEPY CHAPTER! Gently solve the fairy-tale quest with huge smiles and hugs between Zayn Adam, Spider-Man, Papa Pig, and Holy Moly, slow the rhythm into cozy stardust yawns and soft blankets, return an EMPTY choices array `[]`, and write a warm heartfelt `goodnightBlessing` for Zayn Adam, Vapi, and Ummi."
        } else {
            "Continue the adventure seamlessly in Chapter $nextNumber of 4! Build wonder and joyful teamwork with $companions, and return 3 brand-new magical choices for what Zayn Adam wants to do in Chapter ${nextNumber + 1}!"
        }

        val prompt = """
            Continue the interactive bedtime fairy tale titled "$storyTitle".
            Setting: ${snapshot.selectedWorld.promptSetting}.
            Mood: ${snapshot.selectedMood.promptTone}.
            Co-Stars: $companions.

            Story so far:
            $recap

            What Zayn Adam just picked:
            $chosenLine

            $finaleInstructions
        """.trimIndent()

        val hint = if (isFinale) {
            "Holy Moly is weaving a cozy goodnight ending for Zayn Adam…"
        } else {
            "Turning the golden page to Chapter $nextNumber…"
        }

        launchChapterGeneration(
            chapterNumber = nextNumber,
            resetExisting = false,
            loadingHint = hint,
            prompt = prompt
        )
    }

    private fun launchChapterGeneration(
        chapterNumber: Int,
        resetExisting: Boolean,
        loadingHint: String,
        prompt: String
    ) {
        stopNarration()
        generationJob?.cancel()
        generationJob = scope.launch {
            _uiState.update {
                it.copy(
                    isGenerating = true,
                    generatingHint = loadingHint,
                    errorMessage = null,
                    activeParagraphIndex = -1
                )
            }
            try {
                val jsonString = runWithStoryFallback { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                        }
                    }
                    buffer.toString()
                }
                if (jsonString.isBlank()) {
                    _uiState.update {
                        it.copy(
                            isGenerating = false,
                            errorMessage = "Holy Moly's storybook page came back blank. Tap to try again!"
                        )
                    }
                    return@launch
                }

                val parsed = parseChapterJson(jsonString, chapterNumber)
                val updatedChapters = if (resetExisting) {
                    listOf(parsed)
                } else {
                    _uiState.value.activeChapters + parsed
                }

                val currentState = _uiState.value
                val savedUpdated = upsertSavedTale(
                    existing = currentState.savedTales,
                    chapters = updatedChapters,
                    world = currentState.selectedWorld,
                    companions = currentState.selectedCompanions.toList()
                )

                _uiState.update {
                    it.copy(
                        activeChapters = updatedChapters,
                        viewingChapterIndex = updatedChapters.lastIndex,
                        isGenerating = false,
                        errorMessage = null,
                        savedTales = savedUpdated
                    )
                }

                if (_uiState.value.autoNarrateEnabled) {
                    narrateChapter(parsed)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(STORY_TAG, "Bedtime story generation timed out", e)
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        errorMessage = "The fairy tale took a little too long to arrive. Tap to try again!"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(STORY_TAG, "Bedtime story generation failed", e)
                val rawMessage = e.localizedMessage.orEmpty()
                val friendlyMessage = if (
                    rawMessage.contains("spending cap", ignoreCase = true) ||
                    rawMessage.contains("spend cap", ignoreCase = true)
                ) {
                    "Your AI Studio project has reached its monthly spending cap. Visit ai.studio/spend to manage your spend cap, then try again."
                } else {
                    rawMessage.ifBlank { "Couldn't open the magic storybook right now." }
                }
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        errorMessage = friendlyMessage
                    )
                }
            }
        }
    }

    private fun parseChapterJson(rawJson: String, chapterNumber: Int): StoryChapter {
        val root = JSONObject(rawJson)
        val storyTitle = root.optString("storyTitle", "").trim()
            .ifBlank { "Zayn Adam's Starlight Adventure" }
        val chapterTitle = root.optString("chapterTitle", "").trim()
            .ifBlank { "Chapter $chapterNumber" }

        val paragraphsArray = root.optJSONArray("narrationParagraphs")
        val paragraphs = buildList {
            if (paragraphsArray != null) {
                for (i in 0 until paragraphsArray.length()) {
                    val p = paragraphsArray.optString(i, "").trim()
                    if (p.isNotEmpty()) add(p)
                }
            }
        }.ifEmpty {
            listOf("Holy Moly opened the glowing golden book and smiled warmly at Zayn Adam under the twinkling stars.")
        }

        val soundCue = root.optString("soundEffectCue", "✨ Twinkle…").trim()
        val speaker = root.optString("characterQuoteSpeaker", "Spider-Man").trim()
            .ifBlank { "Holy Moly" }
        val quoteLine = root.optString("characterQuoteLine", "").trim()
        val blessing = root.optString("goodnightBlessing", "").trim()

        val choicesArray = root.optJSONArray("choices")
        val choices = if (chapterNumber >= StoryChapter.MAX_STORY_CHAPTERS) {
            emptyList()
        } else {
            buildList {
                if (choicesArray != null) {
                    for (i in 0 until choicesArray.length()) {
                        val item = choicesArray.optJSONObject(i) ?: continue
                        val label = item.optString("label", "").trim()
                        if (label.isNotEmpty()) {
                            add(
                                StoryChoice(
                                    id = "ch_${chapterNumber}_opt_$i",
                                    emoji = item.optString("emoji", "✨").trim().ifBlank { "✨" },
                                    label = label,
                                    teaser = item.optString("teaser", "").trim()
                                )
                            )
                        }
                    }
                }
            }.take(3)
        }

        return StoryChapter(
            chapterNumber = chapterNumber,
            storyTitle = storyTitle,
            chapterTitle = chapterTitle,
            narrationParagraphs = paragraphs,
            soundEffectCue = soundCue,
            characterQuoteSpeaker = speaker,
            characterQuoteLine = quoteLine,
            choices = choices,
            goodnightBlessing = blessing
        )
    }

    private fun upsertSavedTale(
        existing: List<SavedBedtimeTale>,
        chapters: List<StoryChapter>,
        world: StoryWorldTheme,
        companions: List<StoryHeroCompanion>
    ): List<SavedBedtimeTale> {
        val title = chapters.firstOrNull()?.storyTitle ?: return existing
        val filtered = existing.filterNot { it.title == title }
        val entry = SavedBedtimeTale(
            id = "tale_${UUID.randomUUID().toString().take(8)}",
            title = title,
            world = world,
            companions = companions,
            chapters = chapters,
            createdAtMs = System.currentTimeMillis()
        )
        return (listOf(entry) + filtered).take(6)
    }

    /**
     * Builds a compact context summary of the current story so Holy Moly Live Voice
     * can co-narrate and chat in-character about Zayn Adam's active bedtime fairy tale!
     */
    fun buildLiveVoiceStoryContext(): String {
        val state = _uiState.value
        val companions = state.selectedCompanions.joinToString(", ") { it.displayName }
        val chapter = state.currentChapter
        return if (chapter != null) {
            """
                Current Bedtime Story: "${chapter.storyTitle}" (${chapter.chapterTitle}, Chapter ${chapter.chapterNumber} of ${StoryChapter.MAX_STORY_CHAPTERS}).
                Magical World: ${state.selectedWorld.displayName}.
                Co-Stars with Zayn Adam: $companions.
                Latest page summary: ${chapter.narrationParagraphs.joinToString(" ").take(420)}
            """.trimIndent()
        } else {
            """
                Zayn Adam is in the Bedtime Stories room with you!
                Selected co-stars ready for tonight's fairy tale: $companions (especially Spider-Man and Papa Pig!).
                Selected dream world: ${state.selectedWorld.displayName}.
                Ask Zayn Adam what magical adventure he wants to hear tonight, or start telling a cozy live bedtime tale starring Zayn Adam, Spider-Man, and Papa Pig right now!
            """.trimIndent()
        }
    }

    // =========================================================================
    // WARM BEDTIME VOICE NARRATION (ANDROID TTS WITH PARAGRAPH TRACKING)
    // =========================================================================

    fun togglePlayPauseNarration() {
        val state = _uiState.value
        if (state.isNarratingAloud) {
            stopNarration()
        } else {
            val chapter = state.currentChapter ?: return
            narrateChapter(chapter)
        }
    }

    fun narrateChapter(chapter: StoryChapter) {
        val segments = buildList {
            chapter.narrationParagraphs.forEach { add(it) }
            if (chapter.characterQuoteLine.isNotBlank()) {
                add("${chapter.characterQuoteSpeaker} says: ${chapter.characterQuoteLine}")
            }
            if (chapter.goodnightBlessing.isNotBlank()) {
                add(chapter.goodnightBlessing)
            }
        }
        if (segments.isEmpty()) return

        currentNarrationParagraphs = segments
        val sessionId = UUID.randomUUID().toString().take(8)
        currentNarrationSessionId = sessionId
        val rate = _uiState.value.selectedMood.ttsRate

        fun enqueueAll(tts: TextToSpeech) {
            runCatching {
                tts.stop()
                tts.setPitch(1.08f)
                tts.setSpeechRate(rate)
                tts.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        val id = utteranceId ?: return
                        if (!id.startsWith("story_${sessionId}_")) return
                        val idx = id.substringAfterLast("_").toIntOrNull() ?: 0
                        scope.launch(Dispatchers.Main) {
                            _uiState.update {
                                it.copy(
                                    isNarratingAloud = true,
                                    activeParagraphIndex = idx
                                )
                            }
                        }
                    }

                    override fun onDone(utteranceId: String?) {
                        val id = utteranceId ?: return
                        if (!id.startsWith("story_${sessionId}_")) return
                        val idx = id.substringAfterLast("_").toIntOrNull() ?: return
                        if (idx >= segments.lastIndex) {
                            scope.launch(Dispatchers.Main) {
                                _uiState.update {
                                    it.copy(isNarratingAloud = false, activeParagraphIndex = -1)
                                }
                            }
                        }
                    }

                    @Deprecated("Deprecated in Android API")
                    override fun onError(utteranceId: String?) {
                        scope.launch(Dispatchers.Main) {
                            _uiState.update {
                                it.copy(isNarratingAloud = false, activeParagraphIndex = -1)
                            }
                        }
                    }
                })

                val params = Bundle()
                segments.forEachIndexed { idx, rawText ->
                    val cleanText = rawText
                        .replace(Regex("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF]+"), " ")
                        .replace(Regex("\\s+"), " ")
                        .trim()
                    if (cleanText.isNotEmpty()) {
                        val mode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                        tts.speak(cleanText, mode, params, "story_${sessionId}_$idx")
                    }
                }
                _uiState.update { it.copy(isNarratingAloud = true, activeParagraphIndex = 0) }
            }.onFailure { err ->
                Log.w(STORY_TAG, "Bedtime TTS speak failed", err)
                _uiState.update { it.copy(isNarratingAloud = false, activeParagraphIndex = -1) }
            }
        }

        val existing = ttsEngine
        if (existing != null && ttsReady) {
            enqueueAll(existing)
            return
        }

        runCatching {
            var created: TextToSpeech? = null
            created = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                    created?.let { engine ->
                        engine.language = Locale.US
                        if (currentNarrationSessionId == sessionId) {
                            enqueueAll(engine)
                        }
                    }
                }
            }
            ttsEngine = created
        }.onFailure { err ->
            Log.w(STORY_TAG, "Failed creating Bedtime TTS engine", err)
        }
    }

    fun stopNarration() {
        currentNarrationSessionId = ""
        runCatching { ttsEngine?.stop() }
        _uiState.update { it.copy(isNarratingAloud = false, activeParagraphIndex = -1) }
    }

    fun release() {
        generationJob?.cancel()
        stopNarration()
        runCatching { ttsEngine?.shutdown() }
        ttsEngine = null
        ttsReady = false
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException) return true
        val msg = e.message.orEmpty().lowercase()
        if ("spending cap" in msg || "spend cap" in msg || "billing" in msg) return false
        if (e is QuotaExceededException) return true
        if (e is ServerException) {
            if ("app check" in msg || STORY_NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return STORY_TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
                STORY_TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithStoryFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(STORY_PRIMARY_TIMEOUT_MS) { block(primaryStoryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(STORY_TAG, "Primary story model timed out; falling back to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(STORY_TAG, "Primary story model hit transient error; falling back", e)
        }
        return withTimeout(STORY_FALLBACK_TIMEOUT_MS) { block(fallbackStoryModel) }
    }
}
