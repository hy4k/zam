package com.example.data.model

import kotlinx.serialization.Serializable

/**
 * Unlockable interactive 3D clay & neon toys placed directly on Holy Moly Island.
 * Shared & synced live across Mithun, Mafitha, and Zayn Adam's phones!
 */
@Serializable
enum class IslandToyType(
    val displayName: String,
    val shortAction: String,
    val description: String,
    val starCost: Int,
    val normX: Float,
    val normY: Float
) {
    CONFETTI_VOLCANO(
        displayName = "Confetti Volcano",
        shortAction = "Erupt!",
        description = "Tap the volcano peak to launch a giant neon confetti explosion!",
        starCost = 40,
        normX = 0.22f,
        normY = 0.47f
    ),
    LAGOON_SUBMARINE(
        displayName = "Lagoon Sub",
        shortAction = "Bubbles!",
        description = "Cruises the turquoise bay and blasts glowing bubble torpedoes!",
        starCost = 75,
        normX = 0.28f,
        normY = 0.72f
    ),
    SPACE_ROCKET(
        displayName = "Space Rocket",
        shortAction = "Blastoff!",
        description = "Tap to ignite boosters and rocket straight into the starry sky!",
        starCost = 110,
        normX = 0.77f,
        normY = 0.49f
    ),
    LIGHTHOUSE_BEAM(
        displayName = "Starlight Tower",
        shortAction = "Shine!",
        description = "Sweeps a magical golden lighthouse beam across the lagoon!",
        starCost = 145,
        normX = 0.81f,
        normY = 0.67f
    ),
    RAINBOW_BRIDGE(
        displayName = "Rainbow Arch",
        shortAction = "Sparkle!",
        description = "A shimmering neon rainbow arching high over Holy Moly Island!",
        starCost = 180,
        normX = 0.50f,
        normY = 0.31f
    )
}

@Serializable
enum class ParachuteDropKind(val label: String) {
    DOODLE("Neon Doodle"),
    PHOTO_PEEK("Photo Peek"),
    MINI_MISSION("Mini-Mission"),
    SOUND_SURPRISE("Sound Note")
}

@Serializable
enum class IslandSoundEffect(val label: String, val tagline: String) {
    ROCKET_BLAST("Rocket Zoom", "3... 2... 1... BLASTOFF!"),
    TREASURE_CHIME("Magic Sparkle", "Shimmering treasure chimes!"),
    ROBOT_BEEP("Silly Robot", "Beep-boop boing from Captain Bot!"),
    VICTORY_HORN("Hero Fanfare", "Ta-da! Champion trumpet!")
}

/**
 * Compact normalized stroke data (x0, y0, x1, y1, ... in 0f..1f) for live neon doodles.
 */
@Serializable
data class DoodleStrokeData(
    val colorHex: Long,
    val points: List<Float>
)

@Serializable
data class ParachuteDropItem(
    val id: String,
    val sender: FamilyMemberId,
    val kind: ParachuteDropKind,
    val title: String,
    val message: String = "",
    val doodleStrokes: List<DoodleStrokeData> = emptyList(),
    val photoUrl: String? = null,
    val soundEffect: IslandSoundEffect = IslandSoundEffect.TREASURE_CHIME,
    val starReward: Int = 20,
    val normX: Float = 0.5f,
    val normY: Float = 0.52f,
    val isOpened: Boolean = false,
    val openedBy: FamilyMemberId? = null,
    val isMissionCompleted: Boolean = false,
    val completedBy: FamilyMemberId? = null,
    val createdAtMs: Long = 0L
)

/**
 * Ephemeral live firework burst synced across all connected family phones.
 */
@Serializable
data class IslandFireworkEvent(
    val eventId: String,
    val sender: FamilyMemberId,
    val normX: Float,
    val normY: Float,
    val colorSeed: Int,
    val timestampMs: Long = 0L
)

/**
 * Canonical shared state for Holy Moly Island persisted to Supabase and broadcast live.
 */
@Serializable
data class HolyMolyIslandState(
    val familyStars: Int = 60,
    val unlockedToys: List<IslandToyType> = emptyList(),
    val drops: List<ParachuteDropItem> = emptyList(),
    val totalMissionsCompleted: Int = 0,
    val totalFireworksLaunched: Int = 0,
    val lastPlaneFlyoverId: Long = 0L,
    val lastPlaneSender: FamilyMemberId? = null,
    val lastToyTriggerId: Long = 0L,
    val lastToyTriggered: IslandToyType? = null,
    val lastToyTriggeredBy: FamilyMemberId? = null,
    val statusBanner: String = "Tap the sky for live fireworks or drop a mystery parachute!",
    val lastUpdatedMs: Long = 0L
) {
    val unopenedDropCount: Int
        get() = drops.count { !it.isOpened }
}

val CaptainAdamMissionPresets: List<Pair<String, String>> = listOf(
    "Red Treasure Hunt!" to "Find something RED nearby and show everyone!",
    "Superhero Jumps!" to "Do 5 giant superhero jumps right now!",
    "Dinosaur Roar!" to "Make your funniest T-Rex dinosaur face!",
    "Mega Bear Hug!" to "Give Mom or Dad a super giant bear hug!",
    "Pillow Fortress!" to "Build the tallest pillow tower you can!",
    "Secret Spy Walk!" to "Tiptoe like a ninja to the kitchen and back!"
)
