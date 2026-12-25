package com.example

import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyMemberProfile
import com.example.data.model.FamilyRole
import com.example.data.model.FamilyUnit
import com.example.data.model.TreasureTileType
import com.example.data.model.TreasureTrailEngine
import com.example.data.model.TreasureTrailState
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TreasureTrailEngineTest {

    private val json = Json { ignoreUnknownKeys = true }
    private val legacyFamily = FamilyUnit.legacyDefault()

    @Test
    fun `board has 24 tiles from Start to Star Castle and multi-day counter advances across days`() {
        assertEquals(24, TreasureTrailEngine.boardTiles.size)
        assertEquals(TreasureTileType.START, TreasureTrailEngine.boardTiles.first().type)
        assertEquals(TreasureTileType.CASTLE, TreasureTrailEngine.boardTiles.last().type)

        val day1Ms = 20_000L * 86_400_000L
        val state = TreasureTrailEngine.createInitialState(legacyFamily, nowMs = day1Ms)
        assertEquals(1, state.currentDayCount(day1Ms))
        assertEquals(4, state.currentDayCount(day1Ms + 3L * 86_400_000L))
        assertEquals(
            listOf("MITHUN", "MAFITHA", "ZAYN", TreasureTrailState.HOLY_MOLY_TOKEN_KEY),
            state.activePlayerKeys(legacyFamily)
        )
    }

    @Test
    fun `drop-in turns work for any player and trigger Chest, Boost, Slide, and Judge Moly challenges`() {
        val start = TreasureTrailEngine.createInitialState(legacyFamily, nowMs = 1_700_000_000_000L)

        // Tile 2 = CHEST (+1 golden key, +5 stars)
        val chestOutcome = TreasureTrailEngine.applyRoll(start, legacyFamily, FamilyMemberId.MITHUN.name, diceRoll = 2)
        assertEquals(2, chestOutcome.state.positionOf(FamilyMemberId.MITHUN.name))
        assertEquals(1, chestOutcome.state.keysOf(FamilyMemberId.MITHUN.name))
        assertEquals(5, chestOutcome.bonusFamilyStars)

        // Tile 4 = BOOST (+2 extra steps -> Tile 6, which is index 6)
        val boostOutcome = TreasureTrailEngine.applyRoll(start, legacyFamily, FamilyMemberId.MAFITHA.name, diceRoll = 4)
        assertEquals(6, boostOutcome.state.positionOf(FamilyMemberId.MAFITHA.name))
        assertEquals(3, boostOutcome.bonusFamilyStars)

        // Tile 3 = JUDGE_CHALLENGE -> Kid gets kid challenge, Parent gets parent challenge
        val kidJudge = TreasureTrailEngine.applyRoll(start, legacyFamily, FamilyMemberId.ZAYN.name, diceRoll = 3)
        assertNotNull(kidJudge.state.activeChallenge)
        assertTrue(kidJudge.state.activeChallenge!!.forKid)

        val resolvedKid = TreasureTrailEngine.resolveChallenge(
            kidJudge.state,
            legacyFamily,
            selectedOptionIndex = kidJudge.state.activeChallenge.correctIndex
        )
        assertNull(resolvedKid.state.activeChallenge)
        assertEquals(5, resolvedKid.state.positionOf(FamilyMemberId.ZAYN.name))
        assertEquals(4, resolvedKid.bonusFamilyStars)

        val parentJudge = TreasureTrailEngine.applyRoll(start, legacyFamily, FamilyMemberId.MITHUN.name, diceRoll = 3)
        assertNotNull(parentJudge.state.activeChallenge)
        assertFalse(parentJudge.state.activeChallenge!!.forKid)
    }

    @Test
    fun `holy moly token plays independently and castle victory increments season crowns and serializes cleanly`() {
        val fiveMemberFamily = FamilyUnit(
            familyId = "fam_public_5",
            familyName = "Star Squad",
            members = listOf(
                FamilyMemberProfile(slot = FamilyMemberId.MITHUN, role = FamilyRole.FATHER, displayName = "Alex", callSign = "Dad"),
                FamilyMemberProfile(slot = FamilyMemberId.MAFITHA, role = FamilyRole.MOTHER, displayName = "Maya", callSign = "Mom"),
                FamilyMemberProfile(slot = FamilyMemberId.ZAYN, role = FamilyRole.KID, displayName = "Leo", callSign = "Explorer"),
                FamilyMemberProfile(slot = FamilyMemberId.KID_2, role = FamilyRole.KID, displayName = "Mia", callSign = "Pilot"),
                FamilyMemberProfile(slot = FamilyMemberId.KID_3, role = FamilyRole.KID, displayName = "Sam", callSign = "Scout")
            )
        )
        val initial = TreasureTrailEngine.createInitialState(fiveMemberFamily, nowMs = 1_700_000_000_000L)
        assertEquals(6, initial.activePlayerKeys(fiveMemberFamily).size)

        // Holy Moly landing on Tile 3 (Judge Challenge) auto-solves and advances +1 to Tile 4
        val molyRoll = TreasureTrailEngine.applyRoll(
            initial,
            fiveMemberFamily,
            TreasureTrailState.HOLY_MOLY_TOKEN_KEY,
            diceRoll = 3
        )
        assertNull(molyRoll.state.activeChallenge)
        assertEquals(4, molyRoll.state.positionOf(TreasureTrailState.HOLY_MOLY_TOKEN_KEY))

        // Near-castle victory -> awards crown + 15 stars
        val nearEnd = initial.copy(positions = initial.positions + (FamilyMemberId.ZAYN.name to 21))
        val winOutcome = TreasureTrailEngine.applyRoll(nearEnd, fiveMemberFamily, FamilyMemberId.ZAYN.name, diceRoll = 4)
        assertEquals(FamilyMemberId.ZAYN.name, winOutcome.state.winnerKey)
        assertEquals(1, winOutcome.state.crownsOf(FamilyMemberId.ZAYN.name))
        assertEquals(15, winOutcome.bonusFamilyStars)

        // Full multi-day JSON round-trip for Supabase family_live_states persistence
        val encoded = json.encodeToString(winOutcome.state)
        val decoded = json.decodeFromString<TreasureTrailState>(encoded)
        assertEquals(winOutcome.state, decoded)
    }
}
