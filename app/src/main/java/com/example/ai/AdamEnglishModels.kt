package com.example.ai

import kotlinx.serialization.Serializable

// =============================================================================
// INTERACTIVE VOCABULARY WORD-MATCHING MINI-GAME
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
    val lastCheerLine: String = "Tap a picture + word!",
    val pendingGiftToUnwrap: MagicGiftReward? = null,
    val giftUnwrapped: Boolean = false
)

// =============================================================================
// PERSISTENT PROGRESS & UI STATE
// =============================================================================

@Serializable
data class AdamMagicProgress(
    val totalPoints: Int = 0,
    val totalStars: Int = 0,
    val completedLevelIds: Set<String> = emptySet(),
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
    val progress: AdamMagicProgress = AdamMagicProgress(),
    val levels: List<VocabLevel> = DefaultVocabLevels,
    val wordMatch: WordMatchRoundState = WordMatchRoundState(),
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
