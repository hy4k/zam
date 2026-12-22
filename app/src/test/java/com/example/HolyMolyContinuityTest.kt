package com.example

import com.example.data.model.FamilyActivityEvent
import com.example.data.model.FamilyMemberId
import com.example.data.model.HolyMolyMemoryState
import com.example.data.model.PlayTabGame
import com.example.ui.WorkspaceTab
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HolyMolyContinuityTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `workspace has exactly three game-focused tabs`() {
        val tabs = WorkspaceTab.entries
        assertEquals(3, tabs.size)
        assertEquals(WorkspaceTab.HOME, tabs[0])
        assertEquals("World", tabs[0].label)
        assertEquals(WorkspaceTab.CALL, tabs[1])
        assertEquals("Video", tabs[1].label)
        assertEquals(WorkspaceTab.PLAY, tabs[2])
        assertEquals("Play", tabs[2].label)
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
