package com.example.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

/**
 * A single real-world discovery quest step inside a 5-day family mystery.
 * Pulls kids and parents off passive screens to find, make, or show something real to Holy Moly.
 */
@Immutable
data class DiscoveryMysteryStep(
    val id: String,
    val dayNumber: Int,
    val title: String,
    val cluePrompt: String,
    val stickerEmoji: String,
    val stickerName: String,
    val starReward: Int = 6
)

/**
 * A 5-day story mystery with 5 collectible family stickers judged by Holy Moly.
 */
@Immutable
data class DiscoveryMystery(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val steps: List<DiscoveryMysteryStep>
)

/**
 * Persistent multi-day Show & Discover + Family Sticker Album + Daily Wonder Meter state,
 * synced across all family phones via Supabase `family_live_states` (`show_discover`) + Realtime.
 */
@Serializable
@Immutable
data class ShowAndDiscoverState(
    val activeMysteryIndex: Int = 0,
    val completedStepIds: List<String> = emptyList(),
    val todaySparksCompleted: Int = 0,
    val lastSparkEpochDay: Long = 0L,
    val dailyWonderBudget: Int = DEFAULT_DAILY_WONDER_BUDGET,
    val sleepyOverrideEpochDay: Long = 0L,
    val lastBanner: String = "Find a real-world clue & show Holy Moly!",
    val lastUpdatedMs: Long = 0L
) {
    fun effectiveTodaySparks(nowMs: Long = System.currentTimeMillis()): Int {
        val today = nowMs / MILLIS_PER_DAY
        return if (lastSparkEpochDay == today) todaySparksCompleted.coerceAtLeast(0) else 0
    }

    fun isSleepyLampActive(nowMs: Long = System.currentTimeMillis()): Boolean {
        val today = nowMs / MILLIS_PER_DAY
        if (sleepyOverrideEpochDay == today) return false
        return effectiveTodaySparks(nowMs) >= dailyWonderBudget.coerceAtLeast(1)
    }

    fun unlockedStickerCount(): Int = completedStepIds.distinct().size

    companion object {
        const val DEFAULT_DAILY_WONDER_BUDGET = 3
        const val MILLIS_PER_DAY = 86_400_000L
    }
}

@Immutable
data class DiscoveryStepOutcome(
    val state: ShowAndDiscoverState,
    val earnedStars: Int,
    val unlockedSticker: DiscoveryMysteryStep?,
    val completedMysteryTitle: String?,
    val activitySummary: String
)

/**
 * Pure deterministic engine for Show & Discover 5-day mysteries, collectible stickers,
 * and the healthy daily Wonder Meter / Sleepy Lamp wind-down rhythm.
 */
object ShowAndDiscoverEngine {

    val mysteries: List<DiscoveryMystery> = listOf(
        DiscoveryMystery(
            id = "star_crown",
            number = 1,
            title = "The Missing Star Crown",
            subtitle = "5 real-world clues to rebuild Moly's crown",
            steps = listOf(
                DiscoveryMysteryStep(
                    id = "star_crown_d1",
                    dayNumber = 1,
                    title = "Sunbeam Treasure",
                    cluePrompt = "Find something yellow or gold in your room & show Moly!",
                    stickerEmoji = "🌟",
                    stickerName = "Sunbeam",
                    starReward = 6
                ),
                DiscoveryMysteryStep(
                    id = "star_crown_d2",
                    dayNumber = 2,
                    title = "Garden Clue",
                    cluePrompt = "Show Moly a real leaf, plant, or fresh fruit from home!",
                    stickerEmoji = "🌿",
                    stickerName = "Leaf Gem",
                    starReward = 6
                ),
                DiscoveryMysteryStep(
                    id = "star_crown_d3",
                    dayNumber = 3,
                    title = "Moon Circle",
                    cluePrompt = "Hunt for something round like a full moon & hold it up!",
                    stickerEmoji = "🌕",
                    stickerName = "Moon Orb",
                    starReward = 6
                ),
                DiscoveryMysteryStep(
                    id = "star_crown_d4",
                    dayNumber = 4,
                    title = "Paper Magic",
                    cluePrompt = "Draw a tiny star or smiling animal on paper for Judge Moly!",
                    stickerEmoji = "🎨",
                    stickerName = "Star Sketch",
                    starReward = 8
                ),
                DiscoveryMysteryStep(
                    id = "star_crown_d5",
                    dayNumber = 5,
                    title = "Royal Family Pose",
                    cluePrompt = "Strike your funniest superhero or royal pose together!",
                    stickerEmoji = "👑",
                    stickerName = "Star Crown",
                    starReward = 10
                )
            )
        ),
        DiscoveryMystery(
            id = "ocean_map",
            number = 2,
            title = "Captain Moly's Ocean Map",
            subtitle = "5 cozy adventures across your house",
            steps = listOf(
                DiscoveryMysteryStep(
                    id = "ocean_map_d1",
                    dayNumber = 1,
                    title = "Lagoon Shell",
                    cluePrompt = "Spot something ocean-blue nearby & bring it to Moly!",
                    stickerEmoji = "🐚",
                    stickerName = "Sea Shell",
                    starReward = 6
                ),
                DiscoveryMysteryStep(
                    id = "ocean_map_d2",
                    dayNumber = 2,
                    title = "First Mate Toy",
                    cluePrompt = "Introduce your favorite plushie or toy to Captain Moly!",
                    stickerEmoji = "🧸",
                    stickerName = "First Mate",
                    starReward = 6
                ),
                DiscoveryMysteryStep(
                    id = "ocean_map_d3",
                    dayNumber = 3,
                    title = "Story Compass",
                    cluePrompt = "Show Moly a picture book or favorite story page!",
                    stickerEmoji = "📖",
                    stickerName = "Story Map",
                    starReward = 6
                ),
                DiscoveryMysteryStep(
                    id = "ocean_map_d4",
                    dayNumber = 4,
                    title = "Explorer Fuel",
                    cluePrompt = "Show Moly a sip of water or a crunchy healthy snack!",
                    stickerEmoji = "🥭",
                    stickerName = "Island Fuel",
                    starReward = 8
                ),
                DiscoveryMysteryStep(
                    id = "ocean_map_d5",
                    dayNumber = 5,
                    title = "Cozy Island Fort",
                    cluePrompt = "Build a quick pillow fort or block tower together!",
                    stickerEmoji = "🏰",
                    stickerName = "Island Fort",
                    starReward = 10
                )
            )
        )
    )

    val allSteps: List<DiscoveryMysteryStep> = mysteries.flatMap { it.steps }
    val totalStickerCount: Int = allSteps.size

    fun activeMystery(state: ShowAndDiscoverState): DiscoveryMystery {
        val safeIdx = state.activeMysteryIndex.coerceIn(0, mysteries.lastIndex)
        return mysteries[safeIdx]
    }

    fun nextPendingStep(state: ShowAndDiscoverState): DiscoveryMysteryStep? {
        val done = state.completedStepIds.toSet()
        val current = activeMystery(state)
        return current.steps.firstOrNull { it.id !in done }
            ?: allSteps.firstOrNull { it.id !in done }
    }

    fun completedCountForMystery(state: ShowAndDiscoverState, mysteryIndex: Int): Int {
        val mystery = mysteries.getOrNull(mysteryIndex) ?: return 0
        val done = state.completedStepIds.toSet()
        return mystery.steps.count { it.id in done }
    }

    fun selectMystery(
        current: ShowAndDiscoverState,
        index: Int,
        nowMs: Long = System.currentTimeMillis()
    ): ShowAndDiscoverState {
        val safeIdx = index.coerceIn(0, mysteries.lastIndex)
        val mystery = mysteries[safeIdx]
        return current.copy(
            activeMysteryIndex = safeIdx,
            lastBanner = "Mystery ${mystery.number}: ${mystery.title}",
            lastUpdatedMs = nowMs
        )
    }

    fun completeStep(
        current: ShowAndDiscoverState,
        stepId: String,
        actorName: String,
        nowMs: Long = System.currentTimeMillis()
    ): DiscoveryStepOutcome {
        val step = allSteps.firstOrNull { it.id == stepId }
            ?: return DiscoveryStepOutcome(
                state = current,
                earnedStars = 0,
                unlockedSticker = null,
                completedMysteryTitle = null,
                activitySummary = ""
            )

        val today = nowMs / ShowAndDiscoverState.MILLIS_PER_DAY
        val alreadyDone = step.id in current.completedStepIds
        val updatedIds = if (alreadyDone) current.completedStepIds else (current.completedStepIds + step.id).distinct()
        val earnedStars = if (alreadyDone) 2 else step.starReward

        val nextSparksToday = (if (current.lastSparkEpochDay == today) current.todaySparksCompleted else 0) + 1
        val ownerMysteryIdx = mysteries.indexOfFirst { m -> m.steps.any { it.id == step.id } }
            .coerceAtLeast(0)
        val ownerMystery = mysteries[ownerMysteryIdx]
        val mysteryJustCompleted = !alreadyDone && ownerMystery.steps.all { it.id in updatedIds }

        val nextMysteryIdx = if (mysteryJustCompleted && ownerMysteryIdx + 1 < mysteries.size) {
            ownerMysteryIdx + 1
        } else {
            current.activeMysteryIndex.coerceIn(0, mysteries.lastIndex)
        }

        val banner = when {
            mysteryJustCompleted -> "🎉 $actorName solved ${ownerMystery.title}! +$earnedStars ★"
            alreadyDone -> "✨ $actorName replayed ${step.stickerName}! +$earnedStars ★"
            else -> "${step.stickerEmoji} $actorName unlocked ${step.stickerName}! +$earnedStars ★"
        }

        val nextState = current.copy(
            activeMysteryIndex = nextMysteryIdx,
            completedStepIds = updatedIds,
            todaySparksCompleted = nextSparksToday,
            lastSparkEpochDay = today,
            lastBanner = banner,
            lastUpdatedMs = nowMs
        )

        val summary = if (mysteryJustCompleted) {
            "Solved Mystery ${ownerMystery.number}: ${ownerMystery.title} (${step.stickerEmoji} ${step.stickerName})"
        } else {
            "Unlocked ${step.stickerEmoji} ${step.stickerName} in Show & Discover"
        }

        return DiscoveryStepOutcome(
            state = nextState,
            earnedStars = earnedStars,
            unlockedSticker = if (alreadyDone) null else step,
            completedMysteryTitle = if (mysteryJustCompleted) ownerMystery.title else null,
            activitySummary = summary
        )
    }

    /**
     * Records a Wonder burst from another Play activity (e.g. Treasure Trail turn or Word Match clear)
     * so Holy Moly's Sleepy Lamp gently reminds the family after healthy daily play bursts.
     */
    fun recordWonderActivity(
        current: ShowAndDiscoverState,
        nowMs: Long = System.currentTimeMillis()
    ): ShowAndDiscoverState {
        val today = nowMs / ShowAndDiscoverState.MILLIS_PER_DAY
        val nextSparksToday = (if (current.lastSparkEpochDay == today) current.todaySparksCompleted else 0) + 1
        return current.copy(
            todaySparksCompleted = nextSparksToday,
            lastSparkEpochDay = today,
            lastUpdatedMs = nowMs
        )
    }

    /**
     * Parent/family override when they want one extra play burst after Sleepy Lamp lights up today.
     */
    fun allowOneMoreToday(
        current: ShowAndDiscoverState,
        nowMs: Long = System.currentTimeMillis()
    ): ShowAndDiscoverState {
        val today = nowMs / ShowAndDiscoverState.MILLIS_PER_DAY
        return current.copy(
            sleepyOverrideEpochDay = today,
            lastBanner = "🌙 Sleepy Lamp paused for 1 bonus round today!",
            lastUpdatedMs = nowMs
        )
    }
}
