package com.example.ui

import kotlinx.serialization.Serializable

@Serializable
sealed interface KinNestRoute {
    @Serializable
    data object LoginPortal : KinNestRoute

    @Serializable
    data class Workspace(val initialTab: Int = 0) : KinNestRoute

    @Serializable
    data object ActiveCall : KinNestRoute

    @Serializable
    data object IncomingCall : KinNestRoute

    @Serializable
    data object ParentalSettings : KinNestRoute

    @Serializable
    data class HolyMolyBuddy(val startWithVideo: Boolean = false) : KinNestRoute

    @Serializable
    data class VideoArSoloArena(val initialModeName: String = "METEOR_BLITZ") : KinNestRoute
}

/**
 * 4 fun, 6-year-old-friendly workspace pages matching Holy Moly !
 */
enum class WorkspaceTab(
    val index: Int,
    val label: String,
    val funTitle: String,
    val accessibleTitle: String,
    val malayalamLabel: String
) {
    HOME(0, "Island", "Holy Moly Island", "Holy Moly Island Family World", "ദ്വീപ്"),
    CALL(1, "Video", "Magic Video", "Magic Video Studio and AR Arcade", "വീഡിയോ"),
    MAGIC(2, "Magic", "Holy Moly Magic", "Play with Holy Moly Magic Games", "മാജിക്"),
    PLAY(3, "Play", "Play Zone", "Play Zone Arcade Games", "കളി")
}
