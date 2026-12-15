package com.example.ai

import kotlinx.serialization.Serializable

enum class EnglishCoachMode(
    val title: String,
    val subtitle: String,
    val badge: String
) {
    GRAMMAR_HERO(
        title = "Say & Play",
        subtitle = "Tell Holy Moly anything!",
        badge = "BUDDY"
    ),
    CLEAR_VOICE(
        title = "Turtle Talk",
        subtitle = "Beat the sneaky cheetah!",
        badge = "TURTLE"
    )
}

data class GrammarMissionPrompt(
    val id: String,
    val emoji: String,
    val title: String,
    val promptForAdam: String,
    val exampleHint: String
)

enum class ClarityDrillCategory(
    val label: String,
    val emoji: String,
    val description: String
) {
    MAGIC_ECHO("Hero Echo", "✨", "Fun superhero lines to play together"),
    SOUND_HERO("Pop Sounds", "🎯", "Playful S, SH, TH, R, and L adventures"),
    TURTLE_PACE("Turtle Race", "🐢", "Go smooth like a turtle to beat the cheetah")
}

@Serializable
data class ClarityChallenge(
    val id: String,
    val categoryName: String,
    val emoji: String,
    val targetSentence: String,
    val syllableGuide: String,
    val focusSound: String,
    val mouthTip: String,
    val difficulty: Int = 1
)

data class GrammarEvaluationResult(
    val id: String,
    val heardSentence: String,
    val isGrammarCorrect: Boolean,
    val correctedSentence: String,
    val holyMolyReply: String,
    val simpleRuleTip: String,
    val upgradedBonusSentence: String,
    val starsEarned: Int,
    val isRetrySuccess: Boolean = false,
    val usedAudio: Boolean = true
)

data class WordClarityFeedback(
    val word: String,
    val isClear: Boolean,
    val syllables: String,
    val coachTip: String
)

data class ClarityEvaluationResult(
    val id: String,
    val targetSentence: String,
    val heardTranscript: String,
    val clarityScore: Int,
    val starRating: Int,
    val paceLabel: String, // JUST_RIGHT | TOO_FAST | SUPER_CAREFUL
    val paceFeedback: String,
    val holyMolyCheer: String,
    val mouthTip: String,
    val wordResults: List<WordClarityFeedback>,
    val starsEarned: Int
)

@Serializable
data class AdamEnglishProgress(
    val totalStars: Int = 0,
    val grammarWins: Int = 0,
    val clarityHighScores: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val masteredChallengeIds: Set<String> = emptySet()
) {
    val levelNumber: Int
        get() = (totalStars / 45) + 1

    val levelTitle: String
        get() = when {
            totalStars >= 250 -> "Super Legend"
            totalStars >= 160 -> "Rocket Buddy"
            totalStars >= 90 -> "Web Hero"
            totalStars >= 40 -> "Star Sidekick"
            else -> "Magic Pal"
        }

    val starsIntoCurrentLevel: Int
        get() = totalStars % 45

    val starsPerLevel: Int
        get() = 45
}

data class AdamEnglishUiState(
    val activeMode: EnglishCoachMode = EnglishCoachMode.GRAMMAR_HERO,
    val progress: AdamEnglishProgress = AdamEnglishProgress(),
    val selectedMission: GrammarMissionPrompt = DefaultGrammarMissions.first(),
    val typedSentenceDraft: String = "",
    val isRecording: Boolean = false,
    val hasDetectedVoice: Boolean = false,
    val micAmplitude: Float = 0f,
    val recordingSeconds: Int = 0,
    val isAnalyzing: Boolean = false,
    val analyzingHint: String = "Holy Moly is giggling…",
    val isGeneratingChallenges: Boolean = false,
    val isCoachSpeaking: Boolean = false,
    val autoSpeakCoach: Boolean = true,
    val retryTargetSentence: String? = null,
    val latestGrammarResult: GrammarEvaluationResult? = null,
    val recentGrammarWins: List<GrammarEvaluationResult> = emptyList(),
    val selectedClarityCategory: ClarityDrillCategory = ClarityDrillCategory.MAGIC_ECHO,
    val clarityChallenges: List<ClarityChallenge> = DefaultClarityChallenges,
    val selectedClarityChallengeId: String = DefaultClarityChallenges.first().id,
    val latestClarityResult: ClarityEvaluationResult? = null,
    val celebrationBurstId: Long = 0L,
    val errorMessage: String? = null
) {
    val filteredClarityChallenges: List<ClarityChallenge>
        get() = clarityChallenges.filter { it.categoryName == selectedClarityCategory.name }
            .ifEmpty { clarityChallenges }

    val activeClarityChallenge: ClarityChallenge
        get() = filteredClarityChallenges.firstOrNull { it.id == selectedClarityChallengeId }
            ?: filteredClarityChallenges.first()
}

val DefaultGrammarMissions: List<GrammarMissionPrompt> = listOf(
    GrammarMissionPrompt(
        id = "free_talk",
        emoji = "🌟",
        title = "Anything!",
        promptForAdam = "Tell Holy Moly something fun about your day or toys!",
        exampleHint = "\"Today I played with my red rocket!\""
    ),
    GrammarMissionPrompt(
        id = "spidey_mission",
        emoji = "🕸️",
        title = "Spider-Man",
        promptForAdam = "What cool trick did Spider-Man do today?",
        exampleHint = "\"Spider-Man swung across the tall bridge!\""
    ),
    GrammarMissionPrompt(
        id = "papa_pig_mission",
        emoji = "🐷",
        title = "Papa Pig",
        promptForAdam = "What funny thing happened to Papa Pig?",
        exampleHint = "\"Papa Pig jumped into a big muddy puddle!\""
    ),
    GrammarMissionPrompt(
        id = "dino_mission",
        emoji = "🦕",
        title = "Dinosaurs",
        promptForAdam = "Tell me about a silly dinosaur adventure!",
        exampleHint = "\"The green dinosaur ate crunchy leaves!\""
    ),
    GrammarMissionPrompt(
        id = "family_mission",
        emoji = "💛",
        title = "Vapi & Ummi",
        promptForAdam = "Tell Holy Moly a happy secret about Vapi or Ummi!",
        exampleHint = "\"I love playing games with Vapi and Ummi!\""
    ),
    GrammarMissionPrompt(
        id = "rocket_mission",
        emoji = "🚀",
        title = "Space Rocket",
        promptForAdam = "Where is your space rocket zooming tonight?",
        exampleHint = "\"My rocket is flying to the shiny moon!\""
    )
)

val DefaultClarityChallenges: List<ClarityChallenge> = listOf(
    // Hero Echo — Fun superhero lines
    ClarityChallenge(
        id = "echo_1",
        categoryName = ClarityDrillCategory.MAGIC_ECHO.name,
        emoji = "🕸️",
        targetSentence = "Spider-Man shoots a shiny silver web.",
        syllableGuide = "Spi·der·Man  •  shoots  •  a  •  shi·ny  •  sil·ver  •  web",
        focusSound = "Spider-Man Power",
        mouthTip = "Try a big superhero smile on 'shiny' and 'silver'!",
        difficulty = 1
    ),
    ClarityChallenge(
        id = "echo_2",
        categoryName = ClarityDrillCategory.MAGIC_ECHO.name,
        emoji = "🐷",
        targetSentence = "Papa Pig jumps in bright yellow boots.",
        syllableGuide = "Pa·pa  •  Pig  •  jumps  •  in  •  bright  •  yel·low  •  boots",
        focusSound = "Splash Pop!",
        mouthTip = "Give 'jumps', 'bright', and 'boots' a fun little pop!",
        difficulty = 1
    ),
    ClarityChallenge(
        id = "echo_3",
        categoryName = ClarityDrillCategory.MAGIC_ECHO.name,
        emoji = "🚀",
        targetSentence = "Captain Zayn Adam flies a fast blue rocket.",
        syllableGuide = "Cap·tain  •  Zayn  •  A·dam  •  flies  •  a  •  fast  •  blue  •  rock·et",
        focusSound = "Rocket Captain",
        mouthTip = "Give every word its own little space like rocket boosters!",
        difficulty = 2
    ),
    // Pop Sounds — Playful sound adventures
    ClarityChallenge(
        id = "sound_1",
        categoryName = ClarityDrillCategory.SOUND_HERO.name,
        emoji = "⚡",
        targetSentence = "Three thunderstorms thrilled the brave hero.",
        syllableGuide = "Three  •  thun·der·storms  •  thrilled  •  the  •  brave  •  he·ro",
        focusSound = "Thunder Whoosh",
        mouthTip = "Let your tongue peek out like a tiny turtle on 'Three'!",
        difficulty = 2
    ),
    ClarityChallenge(
        id = "sound_2",
        categoryName = ClarityDrillCategory.SOUND_HERO.name,
        emoji = "🦁",
        targetSentence = "Little Leo loves roaring red race cars.",
        syllableGuide = "Lit·tle  •  Le·o  •  loves  •  roar·ing  •  red  •  race  •  cars",
        focusSound = "Lion Roar",
        mouthTip = "Give a playful little tiger roar on 'roaring red race'!",
        difficulty = 2
    ),
    ClarityChallenge(
        id = "sound_3",
        categoryName = ClarityDrillCategory.SOUND_HERO.name,
        emoji = "⭐",
        targetSentence = "The robot walked, stopped, and waved.",
        syllableGuide = "The  •  ro·bot  •  walked,  •  stopped,  •  and  •  waved",
        focusSound = "Robot Beep!",
        mouthTip = "Finish 'walked', 'stopped', and 'waved' like a crisp robot!",
        difficulty = 2
    ),
    // Turtle Race — Smooth pace to beat the sneaky cheetah
    ClarityChallenge(
        id = "turtle_1",
        categoryName = ClarityDrillCategory.TURTLE_PACE.name,
        emoji = "🐢",
        targetSentence = "Slow and steady turtles win the race.",
        syllableGuide = "Slow  •  and  •  stea·dy  •  tur·tles  •  win  •  the  •  race",
        focusSound = "Turtle Cruise",
        mouthTip = "Go smooth like a floating turtle — don't let the cheetah rush you!",
        difficulty = 1
    ),
    ClarityChallenge(
        id = "turtle_2",
        categoryName = ClarityDrillCategory.TURTLE_PACE.name,
        emoji = "🦕",
        targetSentence = "A friendly green dinosaur walked to the treehouse.",
        syllableGuide = "A  •  friend·ly  •  green  •  di·no·saur  •  walked  •  to  •  the  •  tree·house",
        focusSound = "Dino Stomp",
        mouthTip = "Stomp along smoothly on every beat of 'di-no-saur'!",
        difficulty = 2
    ),
    ClarityChallenge(
        id = "turtle_3",
        categoryName = ClarityDrillCategory.TURTLE_PACE.name,
        emoji = "🌙",
        targetSentence = "Tonight we saw sparkling stars above the island.",
        syllableGuide = "To·night  •  we  •  saw  •  spark·ling  •  stars  •  a·bove  •  the  •  is·land",
        focusSound = "Starlight Cruise",
        mouthTip = "Smooth and breezy like floating over Holy Moly Island!",
        difficulty = 3
    )
)
