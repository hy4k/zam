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
 * 3 serene, magical-realism workspace spaces connected by Holy Moly everywhere:
 * 1. Home — Living Holy Moly 3D diorama, 1-tap family video bubbles, and Today's Family Spark
 * 2. Play — Real multi-day family games & productive discovery quests with Holy Moly
 * 3. Jar  — Shared Family Memory Jar & gentle healthy play rhythm
 */
enum class WorkspaceTab(
    val index: Int,
    val label: String,
    val funTitle: String,
    val accessibleTitle: String,
    val malayalamLabel: String
) {
    HOME(0, "Home", "Holy Moly", "Holy Moly Home", "ഹോം"),
    PLAY(1, "Play", "Family Play", "Family Play", "കളി"),
    JAR(2, "Jar", "Memory Jar", "Family Memory Jar", "ഓർമ്മകൾ")
}
