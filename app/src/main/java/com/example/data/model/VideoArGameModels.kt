package com.example.data.model

import kotlinx.serialization.Serializable

/**
 * Super-advanced, video-native AR games played directly over live camera & family video calls!
 * Synchronized peer-to-peer in real time via WebRTC DataChannels (zero extra backend SQL needed).
 */
@Serializable
enum class VideoArGameMode(
    val title: String,
    val shortTitle: String,
    val emoji: String,
    val tagline: String,
    val badgeText: String,
    val durationSeconds: Int
) {
    METEOR_BLITZ(
        title = "Meteor Blitz AR",
        shortTitle = "Meteor Blitz",
        emoji = "☄️",
        tagline = "Blast glowing meteors & Boss UFOs right across live video!",
        badgeText = "LASER + BOSS",
        durationSeconds = 45
    ),
    FACE_MIMIC(
        title = "Face Mimic AR",
        shortTitle = "Face Mimic",
        emoji = "🎭",
        tagline = "Spin hilarious live-camera face challenges & vote the funniest!",
        badgeText = "LIVE FACES",
        durationSeconds = 0 // Round-based
    ),
    BUBBLE_STORM(
        title = "Bubble Storm AR",
        shortTitle = "Bubble Storm",
        emoji = "🫧",
        tagline = "Swipe & pop iridescent 3D rainbow bubbles floating over video!",
        badgeText = "SWIPE COMBO",
        durationSeconds = 45
    )
}

@Serializable
data class FaceMimicChallenge(
    val id: Int,
    val emoji: String,
    val title: String,
    val instruction: String,
    val suggestedFilter: ArFilterType
)

val FACE_MIMIC_CHALLENGES: List<FaceMimicChallenge> = listOf(
    FaceMimicChallenge(
        id = 0,
        emoji = "👀",
        title = "Wacky Googly Surprise",
        instruction = "Open your eyes SUPER wide and look as shocked as a cartoon!",
        suggestedFilter = ArFilterType.GOOGLY_EYES
    ),
    FaceMimicChallenge(
        id = 1,
        emoji = "🦖",
        title = "T-Rex Freeze Statue",
        instruction = "Make tiny T-Rex arms and freeze with a giant dinosaur roar face!",
        suggestedFilter = ArFilterType.DINO_ROAR
    ),
    FaceMimicChallenge(
        id = 2,
        emoji = "🏴‍☠️",
        title = "Captain Arrrgh!",
        instruction = "Squint one eye, point at the camera, and give your best pirate smirk!",
        suggestedFilter = ArFilterType.PIRATE_CAPTAIN
    ),
    FaceMimicChallenge(
        id = 3,
        emoji = "🐰",
        title = "Bouncy Bunny Nose",
        instruction = "Wiggle your nose fast and hold bunny paws right up to the lens!",
        suggestedFilter = ArFilterType.BUNNY_EARS
    ),
    FaceMimicChallenge(
        id = 4,
        emoji = "👩‍🚀",
        title = "Zero-Gravity Astronaut",
        instruction = "Float in slow motion like you're drifting inside a spaceship!",
        suggestedFilter = ArFilterType.ASTRO_HELMET
    ),
    FaceMimicChallenge(
        id = 5,
        emoji = "👑",
        title = "Royal Majesty Wave",
        instruction = "Give your fanciest king or queen royal wave without giggling!",
        suggestedFilter = ArFilterType.STAR_CROWN
    ),
    FaceMimicChallenge(
        id = 6,
        emoji = "😎",
        title = "Superstar Shades Pose",
        instruction = "Drop your coolest movie-star thumbs-up pose right to the lens!",
        suggestedFilter = ArFilterType.COOL_SHADES
    ),
    FaceMimicChallenge(
        id = 7,
        emoji = "🌈",
        title = "Find Something Bright!",
        instruction = "Hold something super colorful right up to the camera in 8 seconds!",
        suggestedFilter = ArFilterType.RAINBOW_GLOW
    ),
    FaceMimicChallenge(
        id = 8,
        emoji = "🤪",
        title = "Puff-Cheek Goofball",
        instruction = "Puff both cheeks out huge — first one to laugh loses!",
        suggestedFilter = ArFilterType.GOOGLY_EYES
    ),
    FaceMimicChallenge(
        id = 9,
        emoji = "🦸",
        title = "Superhero Laser Eyes",
        instruction = "Hands on hips, chin up, and stare heroically into the horizon!",
        suggestedFilter = ArFilterType.ASTRO_HELMET
    )
)

/**
 * Synchronized in-call AR Video Game state shared across family phones over WebRTC DataChannels.
 */
data class VideoArGameSyncState(
    val isActive: Boolean = false,
    val mode: VideoArGameMode = VideoArGameMode.METEOR_BLITZ,
    val roundId: Long = 0L,
    val roundSeed: Long = 1L,
    val roundStartedAtMs: Long = 0L,
    val scores: Map<FamilyMemberId, Int> = emptyMap(),
    val hitTargetIds: Set<Int> = emptySet(),
    val mimicChallengeIndex: Int = 0,
    val mimicRoundNumber: Int = 1,
    val mimicVotesByVoter: Map<FamilyMemberId, FamilyMemberId> = emptyMap(),
    val lastCelebrationText: String? = null
)
