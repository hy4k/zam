package com.example.ai

import kotlinx.serialization.Serializable

enum class MagicPlayMode(
    val title: String,
    val subtitle: String
) {
    WORD_MATCH(
        title = "Word Match",
        subtitle = "Match words, win points & unwrap gifts!"
    ),
    STORY_QUEST(
        title = "Story Quest",
        subtitle = "Guide Holy Moly with your voice!"
    )
}

// =============================================================================
// FEATURE 1: INTERACTIVE VOCABULARY WORD-MATCHING MINI-GAME
// =============================================================================

@Serializable
data class VocabWordPair(
    val id: String,
    val word: String,
    val emoji: String,
    val clue: String,
    val exampleLine: String
)

@Serializable
data class MagicGiftReward(
    val id: String,
    val emoji: String,
    val name: String,
    val funNote: String,
    val unlockedAtLevel: Int
)

@Serializable
data class VocabLevel(
    val levelNumber: Int,
    val id: String,
    val emoji: String,
    val title: String,
    val themeTag: String,
    val pairs: List<VocabWordPair>,
    val gift: MagicGiftReward
)

data class WordMatchRoundState(
    val activeLevelId: String = DefaultVocabLevels.first().id,
    val shuffledClueIds: List<String> = DefaultVocabLevels.first().pairs.map { it.id },
    val shuffledWordIds: List<String> = DefaultVocabLevels.first().pairs.map { it.id }.reversed(),
    val selectedClueId: String? = null,
    val selectedWordId: String? = null,
    val matchedIds: Set<String> = emptySet(),
    val wrongPair: Pair<String, String>? = null,
    val hintedPairId: String? = null,
    val comboCount: Int = 0,
    val roundPoints: Int = 0,
    val mistakesCount: Int = 0,
    val lastCheerLine: String = "Tap a picture and match its magic word!",
    val pendingGiftToUnwrap: MagicGiftReward? = null,
    val giftUnwrapped: Boolean = false
)

// =============================================================================
// FEATURE 2: VOICE-GUIDED STORYTELLING ADVENTURE QUESTS
// =============================================================================

data class QuestTheme(
    val id: String,
    val emoji: String,
    val title: String,
    val subtitle: String,
    val openingScene: String,
    val openingQuestion: String,
    val openingMagicWord: String,
    val openingMagicMeaning: String,
    val starterSparks: List<String>,
    val rewardGift: MagicGiftReward
)

data class QuestStoryBeat(
    val stepNumber: Int,
    val adamSpokenGuide: String?,
    val holyMolyReaction: String,
    val storyScene: String,
    val nextQuestion: String,
    val magicWord: String,
    val magicWordMeaning: String,
    val ideaSparks: List<String>,
    val pointsEarned: Int,
    val isFinale: Boolean = false
)

data class StoryQuestState(
    val selectedQuestId: String = DefaultStoryQuests.first().id,
    val currentStep: Int = 1,
    val totalSteps: Int = 4,
    val beats: List<QuestStoryBeat> = listOf(DefaultStoryQuests.first().toOpeningBeat()),
    val typedCommandDraft: String = "",
    val questCompleted: Boolean = false,
    val totalQuestPoints: Int = 0
) {
    val activeQuest: QuestTheme
        get() = DefaultStoryQuests.firstOrNull { it.id == selectedQuestId } ?: DefaultStoryQuests.first()

    val latestBeat: QuestStoryBeat
        get() = beats.lastOrNull() ?: activeQuest.toOpeningBeat()
}

fun QuestTheme.toOpeningBeat(): QuestStoryBeat = QuestStoryBeat(
    stepNumber = 1,
    adamSpokenGuide = null,
    holyMolyReaction = "Woohoo Adam! Ready for our adventure?",
    storyScene = openingScene,
    nextQuestion = openingQuestion,
    magicWord = openingMagicWord,
    magicWordMeaning = openingMagicMeaning,
    ideaSparks = starterSparks,
    pointsEarned = 0,
    isFinale = false
)

// =============================================================================
// PERSISTENT PROGRESS & COMBINED UI STATE
// =============================================================================

@Serializable
data class AdamMagicProgress(
    val totalPoints: Int = 0,
    val totalStars: Int = 0,
    val completedLevelIds: Set<String> = emptySet(),
    val completedQuestIds: Set<String> = emptySet(),
    val unlockedGifts: List<MagicGiftReward> = emptyList(),
    val bestCombo: Int = 0
) {
    val playerRank: String
        get() = when {
            totalPoints >= 1500 -> "Super Legend"
            totalPoints >= 900 -> "Rocket Hero"
            totalPoints >= 450 -> "Treasure Explorer"
            totalPoints >= 180 -> "Star Sidekick"
            else -> "Magic Pal"
        }
}

data class AdamMagicUiState(
    val activeMode: MagicPlayMode = MagicPlayMode.WORD_MATCH,
    val progress: AdamMagicProgress = AdamMagicProgress(),
    val levels: List<VocabLevel> = DefaultVocabLevels,
    val wordMatch: WordMatchRoundState = WordMatchRoundState(),
    val storyQuest: StoryQuestState = StoryQuestState(),
    val isRecording: Boolean = false,
    val hasDetectedVoice: Boolean = false,
    val micAmplitude: Float = 0f,
    val recordingSeconds: Int = 0,
    val isThinking: Boolean = false,
    val thinkingHint: String = "Holy Moly is zooming into the story…",
    val isGeneratingLevel: Boolean = false,
    val isHolyMolySpeaking: Boolean = false,
    val soundEnabled: Boolean = true,
    val errorMessage: String? = null
) {
    val activeLevel: VocabLevel
        get() = levels.firstOrNull { it.id == wordMatch.activeLevelId } ?: levels.first()
}

// =============================================================================
// HANDCRAFTED PROGRESSIVE VOCABULARY LEVELS (WITH COLLECTIBLE GIFTS)
// =============================================================================

val DefaultVocabLevels: List<VocabLevel> = listOf(
    VocabLevel(
        levelNumber = 1,
        id = "lvl_space",
        emoji = "🚀",
        title = "Space Rocket",
        themeTag = "Level 1",
        pairs = listOf(
            VocabWordPair("sp_1", "Rocket", "🚀", "Zooms to space", "My red rocket blasts off!"),
            VocabWordPair("sp_2", "Moon", "🌙", "Glows at night", "The silver moon smiles down."),
            VocabWordPair("sp_3", "Star", "⭐", "Twinkles bright", "A golden star twinkled!"),
            VocabWordPair("sp_4", "Planet", "🪐", "Spins with rings", "That giant planet has rings!")
        ),
        gift = MagicGiftReward(
            id = "gift_space_helmet",
            emoji = "🪖",
            name = "Golden Space Helmet",
            funNote = "Captain Adam is ready to fly to the stars!",
            unlockedAtLevel = 1
        )
    ),
    VocabLevel(
        levelNumber = 2,
        id = "lvl_hero",
        emoji = "🕸️",
        title = "Super Heroes",
        themeTag = "Level 2",
        pairs = listOf(
            VocabWordPair("hr_1", "Hero", "🦸", "Helps everyone", "A brave hero saves the day!"),
            VocabWordPair("hr_2", "Shield", "🛡️", "Blocks bumps", "Raise your shiny shield!"),
            VocabWordPair("hr_3", "Bridge", "🌉", "Crosses water", "Spider-Man swung over the bridge!"),
            VocabWordPair("hr_4", "Lightning", "⚡", "Super fast flash", "Fast as a flash of lightning!")
        ),
        gift = MagicGiftReward(
            id = "gift_web_blaster",
            emoji = "🕸️",
            name = "Silver Web Blaster",
            funNote = "Thwip! Swing across Holy Moly Island!",
            unlockedAtLevel = 2
        )
    ),
    VocabLevel(
        levelNumber = 3,
        id = "lvl_dino",
        emoji = "🦕",
        title = "Dino Valley",
        themeTag = "Level 3",
        pairs = listOf(
            VocabWordPair("dn_1", "Dinosaur", "🦕", "Giant friendly reptile", "The green dinosaur loves leaves."),
            VocabWordPair("dn_2", "Volcano", "🌋", "Bubbling mountain", "The volcano glows orange!"),
            VocabWordPair("dn_3", "Jungle", "🌴", "Tall leafy trees", "Monkeys swing in the jungle."),
            VocabWordPair("dn_4", "Footprint", "🐾", "Big step mark", "Whoa, a giant dino footprint!")
        ),
        gift = MagicGiftReward(
            id = "gift_baby_trex",
            emoji = "🦖",
            name = "Baby T-Rex Pal",
            funNote = "Roar! A mini dino buddy for Adam!",
            unlockedAtLevel = 3
        )
    ),
    VocabLevel(
        levelNumber = 4,
        id = "lvl_park",
        emoji = "🐷",
        title = "Sunny Park",
        themeTag = "Level 4",
        pairs = listOf(
            VocabWordPair("pk_1", "Puddle", "💦", "Splashy rain pool", "Papa Pig jumped in the puddle!"),
            VocabWordPair("pk_2", "Boots", "🥾", "Keeps feet dry", "Wear bright yellow boots!"),
            VocabWordPair("pk_3", "Rainbow", "🌈", "Seven sky colors", "A rainbow arched in the sky!"),
            VocabWordPair("pk_4", "Picnic", "🧺", "Snacks on grass", "Let's eat strawberries at our picnic!")
        ),
        gift = MagicGiftReward(
            id = "gift_splash_boots",
            emoji = "🥾",
            name = "Magic Splash Boots",
            funNote = "Jump in the biggest muddy puddles!",
            unlockedAtLevel = 4
        )
    ),
    VocabLevel(
        levelNumber = 5,
        id = "lvl_ocean",
        emoji = "🏴‍☠️",
        title = "Treasure Cove",
        themeTag = "Level 5",
        pairs = listOf(
            VocabWordPair("oc_1", "Treasure", "💎", "Sparkling jewels", "We found hidden treasure!"),
            VocabWordPair("oc_2", "Compass", "🧭", "Shows the way", "The compass points north!"),
            VocabWordPair("oc_3", "Island", "🏝️", "Land in the sea", "Welcome to Holy Moly Island!"),
            VocabWordPair("oc_4", "Dolphin", "🐬", "Playful sea jumper", "The dolphin leaped over waves!"),
            VocabWordPair("oc_5", "Anchor", "⚓", "Stops the ship", "Drop the heavy anchor!")
        ),
        gift = MagicGiftReward(
            id = "gift_spyglass",
            emoji = "🔭",
            name = "Captain's Spyglass",
            funNote = "Spot secret islands far across the sea!",
            unlockedAtLevel = 5
        )
    ),
    VocabLevel(
        levelNumber = 6,
        id = "lvl_action",
        emoji = "⚡",
        title = "Action Moves",
        themeTag = "Level 6",
        pairs = listOf(
            VocabWordPair("ac_1", "Climb", "🧗", "Go up high", "Climb up to the treehouse!"),
            VocabWordPair("ac_2", "Whisper", "🤫", "Talk super soft", "Whisper a secret to Holy Moly."),
            VocabWordPair("ac_3", "Glide", "🪁", "Float on wind", "Glide smoothly like a kite!"),
            VocabWordPair("ac_4", "Sparkle", "✨", "Shine and twinkle", "The magic wand sparkles!"),
            VocabWordPair("ac_5", "Discover", "🔍", "Find something new", "Let's discover a hidden cave!")
        ),
        gift = MagicGiftReward(
            id = "gift_turbo_sneakers",
            emoji = "👟",
            name = "Turbo Glow Sneakers",
            funNote = "Super bouncy shoes for awesome jumps!",
            unlockedAtLevel = 6
        )
    ),
    VocabLevel(
        levelNumber = 7,
        id = "lvl_castle",
        emoji = "🏰",
        title = "Magic Castle",
        themeTag = "Level 7",
        pairs = listOf(
            VocabWordPair("cs_1", "Dragon", "🐉", "Friendly fire flyer", "A sleepy dragon snores softly."),
            VocabWordPair("cs_2", "Crown", "👑", "Shiny royal hat", "A golden crown shines bright!"),
            VocabWordPair("cs_3", "Lantern", "🏮", "Warm glowing lamp", "Carry a lantern in the dark."),
            VocabWordPair("cs_4", "Wizard", "🧙", "Does cool tricks", "The wizard waved a star wand!"),
            VocabWordPair("cs_5", "Castle", "🏰", "Tall stone fort", "The castle sits on a cloud!")
        ),
        gift = MagicGiftReward(
            id = "gift_star_wand",
            emoji = "🪄",
            name = "Starlight Magic Wand",
            funNote = "One wave makes golden stars rain down!",
            unlockedAtLevel = 7
        )
    ),
    VocabLevel(
        levelNumber = 8,
        id = "lvl_legend",
        emoji = "🏆",
        title = "Hero Words",
        themeTag = "Level 8",
        pairs = listOf(
            VocabWordPair("lg_1", "Brave", "🦁", "Not afraid to try", "Adam is super brave!"),
            VocabWordPair("lg_2", "Clever", "🦉", "Smart with puzzles", "What a clever idea!"),
            VocabWordPair("lg_3", "Gentle", "🦋", "Soft and kind", "Be gentle with the butterfly."),
            VocabWordPair("lg_4", "Mighty", "🐘", "Big and strong", "A mighty elephant lifted a log!"),
            VocabWordPair("lg_5", "Cozy", "🧸", "Warm and comfy", "Snuggle in a cozy blanket!")
        ),
        gift = MagicGiftReward(
            id = "gift_royal_trophy",
            emoji = "🏆",
            name = "Holy Moly Crown Trophy",
            funNote = "Master of Magic Words on Holy Moly Island!",
            unlockedAtLevel = 8
        )
    )
)

// =============================================================================
// INTERACTIVE VOICE-GUIDED STORY QUESTS
// =============================================================================

val DefaultStoryQuests: List<QuestTheme> = listOf(
    QuestTheme(
        id = "quest_spidey_star",
        emoji = "🕸️",
        title = "Missing Star",
        subtitle = "Help Spider-Man & Holy Moly find the glowing sky star!",
        openingScene = "Holy Moly and Spider-Man landed on a tall rooftop! Suddenly a giggly cloud floated away with the Island's glowing Golden Star!",
        openingQuestion = "Tell Holy Moly what we should do first to chase the cloud!",
        openingMagicWord = "soared",
        openingMagicMeaning = "flew high through the sky",
        starterSparks = listOf(
            "🕸️ Shoot a giant web!",
            "🚀 Jump into our jetpack!",
            "📣 Shout nicely to the cloud!"
        ),
        rewardGift = MagicGiftReward(
            id = "gift_quest_star",
            emoji = "🌟",
            name = "Golden Sky Star",
            funNote = "Rescued by Captain Adam & Spider-Man!",
            unlockedAtLevel = 0
        )
    ),
    QuestTheme(
        id = "quest_papa_rainbow",
        emoji = "🐷",
        title = "Rainbow Bridge",
        subtitle = "Cross giggling puddles with Papa Pig & Holy Moly!",
        openingScene = "Papa Pig drove his red car right up to a sparkling Rainbow Bridge—but a giant bouncy frog is napping in the middle of the road!",
        openingQuestion = "Tell Holy Moly how we should get past the sleepy frog!",
        openingMagicWord = "tiptoed",
        openingMagicMeaning = "walked super softly on toes",
        starterSparks = listOf(
            "🎵 Sing a funny frog song!",
            "🥾 Jump over with magic boots!",
            "🍓 Offer the frog a berry!"
        ),
        rewardGift = MagicGiftReward(
            id = "gift_quest_rainbow",
            emoji = "🌈",
            name = "Pocket Rainbow Prism",
            funNote = "Won on Papa Pig's Rainbow Bridge quest!",
            unlockedAtLevel = 0
        )
    ),
    QuestTheme(
        id = "quest_dino_rocket",
        emoji = "🦕",
        title = "Dino Rocket",
        subtitle = "Blast off with a friendly baby dinosaur!",
        openingScene = "A tiny green dinosaur climbed into Adam's shiny space rocket and accidentally pressed the purple wobble button! Now we are floating near a candy asteroid!",
        openingQuestion = "Captain Adam, tell Holy Moly where we should steer the rocket!",
        openingMagicWord = "steered",
        openingMagicMeaning = "guided the rocket where to go",
        starterSparks = listOf(
            "🍬 Land on the candy moon!",
            "🦕 Give the dino a snack!",
            "⚡ Hit the turbo star boost!"
        ),
        rewardGift = MagicGiftReward(
            id = "gift_quest_dino_medal",
            emoji = "🛸",
            name = "Cosmic Dino Cruiser",
            funNote = "Flown by Captain Adam across the galaxy!",
            unlockedAtLevel = 0
        )
    ),
    QuestTheme(
        id = "quest_treasure_forest",
        emoji = "🌲",
        title = "Secret Forest",
        subtitle = "Unlock the singing treehouse treasure chest!",
        openingScene = "Deep inside the Whispering Forest, Holy Moly discovered two glowing doors: a sparkly blue waterfall door and a funny ticklish tree door!",
        openingQuestion = "Tell Holy Moly which door to open and what magic trick to try!",
        openingMagicWord = "discovered",
        openingMagicMeaning = "found something cool and new",
        starterSparks = listOf(
            "🌊 Open the blue waterfall door!",
            "🌳 Tickle the funny tree door!",
            "🪄 Wave our starlight wand!"
        ),
        rewardGift = MagicGiftReward(
            id = "gift_quest_emerald",
            emoji = "💎",
            name = "Whispering Emerald Gem",
            funNote = "Found inside the Secret Forest treehouse!",
            unlockedAtLevel = 0
        )
    )
)
