package com.example

import com.example.data.model.DailySparkCatalog
import com.example.data.model.FamilyActivityEvent
import com.example.data.model.FamilyMemberId
import com.example.data.model.HolyMolyMemoryState
import com.example.data.model.PlayTabGame
import com.example.data.model.SparkLaunchAction
import com.example.ui.WorkspaceTab
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HolyMolyContinuityTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `workspace has exactly three serene tabs Home Play Jar`() {
        val tabs = WorkspaceTab.entries
        assertEquals(3, tabs.size)
        assertEquals(WorkspaceTab.HOME, tabs[0])
        assertEquals("Home", tabs[0].label)
        assertEquals(WorkspaceTab.PLAY, tabs[1])
        assertEquals("Play", tabs[1].label)
        assertEquals(WorkspaceTab.JAR, tabs[2])
        assertEquals("Jar", tabs[2].label)
    }

    @Test
    fun `daily family spark catalog rotates cleanly with single-line prompts`() {
        val day0 = DailySparkCatalog.sparkForEpochDay(0L)
        val day1 = DailySparkCatalog.sparkForEpochDay(1L)
        val wrapped = DailySparkCatalog.sparkForEpochDay(DailySparkCatalog.sparks.size.toLong())

        assertNotEquals(day0, day1)
        assertEquals(day0, wrapped)
        assertTrue(DailySparkCatalog.sparks.all { it.title.isNotBlank() && it.prompt.isNotBlank() && !it.prompt.contains("\n") })
        assertTrue(DailySparkCatalog.sparks.map { it.action }.toSet().containsAll(
            setOf(SparkLaunchAction.HOLY_MOLY_VIDEO, SparkLaunchAction.FAMILY_PLAY, SparkLaunchAction.FAMILY_VIDEO_CALL)
        ))
    }

    @Test
    fun `play arena includes all four games including Word Match`() {
        val games = PlayTabGame.entries
        assertEquals(4, games.size)
        assertEquals(
            listOf(
                PlayTabGame.SKY_CATCH,
                PlayTabGame.XOXO,
                PlayTabGame.SNAP_ROPE,
                PlayTabGame.WORD_MATCH
            ),
            games
        )
        assertEquals("Words", PlayTabGame.WORD_MATCH.displayName)
    }

    @Test
    fun `holy moly memory round-trips activityLog and supports legacy json`() {
        val event = FamilyActivityEvent(
            id = "act_1",
            actor = FamilyMemberId.ZAYN,
            area = "WORDS",
            summary = "Zayn cleared Word Match: Space Rocket!",
            targetTabIndex = WorkspaceTab.PLAY.index,
            timestampMs = 1_700_000_000_000L
        )
        val original = HolyMolyMemoryState(
            activityLog = listOf(event),
            lastUpdatedMs = 1_700_000_000_000L
        )

        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<HolyMolyMemoryState>(encoded)
        assertEquals(1, decoded.activityLog.size)
        assertEquals(event, decoded.activityLog.first())

        val legacyJson = """{"selectedVoiceId":"Puck","facts":[],"recentTurns":[],"totalConversations":2,"lastUpdatedMs":10}"""
        val decodedLegacy = json.decodeFromString<HolyMolyMemoryState>(legacyJson)
        assertTrue(decodedLegacy.activityLog.isEmpty())
        assertEquals(2, decodedLegacy.totalConversations)
    }
}
