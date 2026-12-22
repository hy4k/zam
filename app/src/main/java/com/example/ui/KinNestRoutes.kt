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
 * 3 clean, game-focused workspace tabs connected by Holy Moly everywhere!
 */
enum class WorkspaceTab(
    val index: Int,
    val label: String,
    val funTitle: String,
    val accessibleTitle: String,
    val malayalamLabel: String
) {
    HOME(0, "World", "Holy Moly World", "Holy Moly Family World", "ലോകം"),
    CALL(1, "Video", "Magic Video", "Magic Video & AR Studio", "വീഡിയോ"),
    PLAY(2, "Play", "Play Arena", "Family Play Arena", "കളി")
}
