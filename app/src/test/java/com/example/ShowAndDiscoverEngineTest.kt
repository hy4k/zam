package com.example

import com.example.data.model.ShowAndDiscoverEngine
import com.example.data.model.ShowAndDiscoverState
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShowAndDiscoverEngineTest {

    private val day1Ms = 20_500L * ShowAndDiscoverState.MILLIS_PER_DAY + 3_600_000L
    private val day2Ms = 20_501L * ShowAndDiscoverState.MILLIS_PER_DAY + 3_600_000L

    @Test
    fun `mysteries catalog has 2 complete 5-day mysteries with 10 unique collectible stickers`() {
        assertEquals(2, ShowAndDiscoverEngine.mysteries.size)
        assertEquals(10, ShowAndDiscoverEngine.totalStickerCount)
        assertEquals(10, ShowAndDiscoverEngine.allSteps.map { it.id }.distinct().size)
        ShowAndDiscoverEngine.mysteries.forEach { mystery ->
            assertEquals(5, mystery.steps.size)
            assertEquals(listOf(1, 2, 3, 4, 5), mystery.steps.map { it.dayNumber })
        }
    }

    @Test
    fun `completing all 5 steps of mystery 1 unlocks stickers without duplicates and advances to mystery 2`() {
        var state = ShowAndDiscoverState()
        val mystery1 = ShowAndDiscoverEngine.mysteries[0]

        mystery1.steps.forEachIndexed { idx, step ->
            val outcome = ShowAndDiscoverEngine.completeStep(
                current = state,
                stepId = step.id,
                actorName = "Zayn",
                nowMs = day1Ms + idx * 1_000L
            )
            state = outcome.state
            assertEquals(step.starReward, outcome.earnedStars)
            assertNotNull(outcome.unlockedSticker)
            assertEquals(idx + 1, state.unlockedStickerCount())
            if (idx < 4) {
                assertNull(outcome.completedMysteryTitle)
            } else {
                assertEquals(mystery1.title, outcome.completedMysteryTitle)
            }
        }

        // Automatically advanced to Mystery 2
        assertEquals(1, state.activeMysteryIndex)
        assertEquals(5, ShowAndDiscoverEngine.completedCountForMystery(state, 0))

        // Replaying an already completed step awards 2 bonus stars and does not duplicate sticker IDs
        val replay = ShowAndDiscoverEngine.completeStep(
            current = state,
            stepId = mystery1.steps.first().id,
            actorName = "Vapi",
            nowMs = day2Ms
        )
        assertEquals(2, replay.earnedStars)
        assertNull(replay.unlockedSticker)
        assertEquals(5, replay.state.unlockedStickerCount())
    }

    @Test
    fun `daily wonder meter activates sleepy lamp at budget, resets next day, and supports one more override`() {
        var state = ShowAndDiscoverState(dailyWonderBudget = 3)
        assertFalse(state.isSleepyLampActive(day1Ms))

        state = ShowAndDiscoverEngine.recordWonderActivity(state, day1Ms)
        state = ShowAndDiscoverEngine.recordWonderActivity(state, day1Ms + 1_000L)
        assertEquals(2, state.effectiveTodaySparks(day1Ms + 2_000L))
        assertFalse(state.isSleepyLampActive(day1Ms + 2_000L))

        state = ShowAndDiscoverEngine.recordWonderActivity(state, day1Ms + 3_000L)
        assertEquals(3, state.effectiveTodaySparks(day1Ms + 4_000L))
        assertTrue(state.isSleepyLampActive(day1Ms + 4_000L))

        // Parent "Play 1 More" override pauses Sleepy Lamp for today
        val overridden = ShowAndDiscoverEngine.allowOneMoreToday(state, day1Ms + 5_000L)
        assertFalse(overridden.isSleepyLampActive(day1Ms + 6_000L))

        // Midnight rollover resets today's sparks to 0 and clears Sleepy Lamp automatically
        assertEquals(0, state.effectiveTodaySparks(day2Ms))
        assertFalse(state.isSleepyLampActive(day2Ms))
    }

    @Test
    fun `show and discover state serializes cleanly for supabase cloud sync`() {
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        val step = ShowAndDiscoverEngine.mysteries[0].steps[0]
        val state = ShowAndDiscoverEngine.completeStep(
            current = ShowAndDiscoverState(),
            stepId = step.id,
            actorName = "Ummi",
            nowMs = day1Ms
        ).state

        val encoded = json.encodeToString(state)
        val decoded = json.decodeFromString<ShowAndDiscoverState>(encoded)
        assertEquals(state, decoded)
        assertEquals(listOf(step.id), decoded.completedStepIds)
    }
}
