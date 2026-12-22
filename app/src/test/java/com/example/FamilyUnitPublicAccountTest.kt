package com.example

import com.example.data.model.FamilyMemberDraft
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyMemberProfile
import com.example.data.model.FamilyRole
import com.example.data.model.FamilyUnit
import com.example.data.model.FamilyUnitValidationResult
import com.example.data.model.FamilyUnitValidator
import com.example.data.model.HolyMolyMemoryState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FamilyUnitPublicAccountTest {

    private fun validFiveMemberDrafts(): List<FamilyMemberDraft> = listOf(
        FamilyMemberDraft(FamilyMemberId.MITHUN, FamilyRole.FATHER, "Ravi", "Appa", "1234"),
        FamilyMemberDraft(FamilyMemberId.MAFITHA, FamilyRole.MOTHER, "Priya", "Amma", "2345"),
        FamilyMemberDraft(FamilyMemberId.ZAYN, FamilyRole.KID, "Aarav", "Aru", "3456"),
        FamilyMemberDraft(FamilyMemberId.KID_2, FamilyRole.KID, "Diya", "Didi", "4567"),
        FamilyMemberDraft(FamilyMemberId.KID_3, FamilyRole.KID, "Kabir", "Kabi", "5678")
    )

    @Test
    fun validatorAcceptsValidFiveMemberAndSingleParentFamilies() {
        assertEquals(
            FamilyUnitValidationResult.Valid,
            FamilyUnitValidator.validateRoster("Sharma Family", validFiveMemberDrafts())
        )
        assertEquals(
            FamilyUnitValidationResult.Valid,
            FamilyUnitValidator.validateRoster(
                "Solo Crew",
                listOf(
                    FamilyMemberDraft(FamilyMemberId.MAFITHA, FamilyRole.MOTHER, "Maya", "Mom", "4321"),
                    FamilyMemberDraft(FamilyMemberId.ZAYN, FamilyRole.KID, "Leo", "Captain", "8765")
                )
            )
        )
    }

    @Test
    fun validatorEnforcesParentKidTotalCapAndPinRules() {
        // 0 parents rejected
        val noParents = listOf(FamilyMemberDraft(FamilyMemberId.ZAYN, FamilyRole.KID, "Leo", "Kid", "1234"))
        assertTrue(FamilyUnitValidator.validateRoster("Kids Only", noParents) is FamilyUnitValidationResult.Invalid)

        // 2 Fathers rejected
        val twoFathers = listOf(
            FamilyMemberDraft(FamilyMemberId.MITHUN, FamilyRole.FATHER, "A", "Dad", "1111"),
            FamilyMemberDraft(FamilyMemberId.MAFITHA, FamilyRole.FATHER, "B", "Dad2", "2222")
        )
        assertTrue(FamilyUnitValidator.validateRoster("Two Dads", twoFathers) is FamilyUnitValidationResult.Invalid)

        // 2 Mothers rejected
        val twoMothers = listOf(
            FamilyMemberDraft(FamilyMemberId.MITHUN, FamilyRole.MOTHER, "A", "Mom", "1111"),
            FamilyMemberDraft(FamilyMemberId.MAFITHA, FamilyRole.MOTHER, "B", "Mom2", "2222")
        )
        assertTrue(FamilyUnitValidator.validateRoster("Two Moms", twoMothers) is FamilyUnitValidationResult.Invalid)

        // 4 kids rejected
        val fourKids = listOf(
            FamilyMemberDraft(null, FamilyRole.FATHER, "Dad", "Dad", "1111"),
            FamilyMemberDraft(null, FamilyRole.KID, "K1", "K1", "2222"),
            FamilyMemberDraft(null, FamilyRole.KID, "K2", "K2", "3333"),
            FamilyMemberDraft(null, FamilyRole.KID, "K3", "K3", "4444"),
            FamilyMemberDraft(null, FamilyRole.KID, "K4", "K4", "5555")
        )
        assertTrue(FamilyUnitValidator.validateRoster("Too Many Kids", fourKids) is FamilyUnitValidationResult.Invalid)

        // 6 total humans rejected
        val sixHumans = validFiveMemberDrafts() +
            FamilyMemberDraft(null, FamilyRole.KID, "Extra", "E", "9999")
        assertTrue(FamilyUnitValidator.validateRoster("Six Family", sixHumans) is FamilyUnitValidationResult.Invalid)

        // 3 parents rejected
        val threeParents = listOf(
            FamilyMemberDraft(null, FamilyRole.FATHER, "D", "D", "1111"),
            FamilyMemberDraft(null, FamilyRole.MOTHER, "M", "M", "2222"),
            FamilyMemberDraft(null, FamilyRole.FATHER, "D2", "D2", "3333")
        )
        assertTrue(FamilyUnitValidator.validateRoster("Three Parents", threeParents) is FamilyUnitValidationResult.Invalid)

        // Invalid PINs rejected
        val badPinShort = listOf(FamilyMemberDraft(FamilyMemberId.MITHUN, FamilyRole.FATHER, "Dad", "Dad", "123"))
        assertTrue(FamilyUnitValidator.validateRoster("Short Pin", badPinShort) is FamilyUnitValidationResult.Invalid)
        val badPinLetters = listOf(FamilyMemberDraft(FamilyMemberId.MITHUN, FamilyRole.FATHER, "Dad", "Dad", "abcd"))
        assertTrue(FamilyUnitValidator.validateRoster("Alpha Pin", badPinLetters) is FamilyUnitValidationResult.Invalid)

        // Blank/short family name rejected
        assertTrue(FamilyUnitValidator.validateRoster("A", noParents.map { it.copy(role = FamilyRole.FATHER) }) is FamilyUnitValidationResult.Invalid)
    }

    @Test
    fun inviteCodeUsesSixUnambiguousCharacters() {
        val allowed = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toSet()
        val generated = (1..40).map { FamilyUnitValidator.generateInviteCode() }
        generated.forEach { code ->
            assertEquals(6, code.length)
            assertTrue("Unexpected char in $code", code.all { it in allowed })
            assertFalse(code.contains('0'))
            assertFalse(code.contains('O'))
            assertFalse(code.contains('1'))
            assertFalse(code.contains('I'))
        }
        assertTrue(generated.toSet().size > 30)
    }

    @Test
    fun familyUnitIsolationHelpersAndSlotAllocationWorkCleanly() {
        val legacy = FamilyUnit.legacyDefault()
        assertTrue(legacy.isLegacyDefault())
        assertEquals("holymoly-family-signal", legacy.realtimeChannelName())
        assertEquals("holymoly-family-room", legacy.webRtcRoomName())
        assertEquals("", legacy.storagePrefix())
        assertNull(legacy.nextAvailableParentSlot(FamilyRole.FATHER))
        assertNull(legacy.nextAvailableParentSlot(FamilyRole.MOTHER))
        assertEquals(FamilyMemberId.KID_2, legacy.nextAvailableKidSlot())

        val publicFam = FamilyUnit(
            familyId = "fam_abc123",
            familyName = "Sharma Family",
            inviteCode = "K7M2P9",
            members = validFiveMemberDrafts().map {
                FamilyMemberProfile(
                    slot = it.slot!!,
                    role = it.role,
                    displayName = it.displayName,
                    callSign = it.callSign
                )
            }
        )
        assertFalse(publicFam.isLegacyDefault())
        assertEquals("holymoly-family-fam_abc123", publicFam.realtimeChannelName())
        assertEquals("holymoly-call-fam_abc123", publicFam.webRtcRoomName())
        assertEquals("families/fam_abc123/", publicFam.storagePrefix())
        assertNull(publicFam.nextAvailableKidSlot())
        assertNull(publicFam.nextAvailableParentSlot(FamilyRole.FATHER))
        assertNotEquals(
            FamilyUnitValidator.hashLocalPin(legacy.familyId, FamilyMemberId.MITHUN, "1234"),
            FamilyUnitValidator.hashLocalPin(publicFam.familyId, FamilyMemberId.MITHUN, "1234")
        )
    }

    @Test
    fun seedFactsForPublicFamilyContainZeroHardcodedFounderNames() {
        val publicFam = FamilyUnit(
            familyId = "fam_sharma",
            familyName = "Sharma Crew",
            inviteCode = "SHRM26",
            members = validFiveMemberDrafts().map {
                FamilyMemberProfile(
                    slot = it.slot!!,
                    role = it.role,
                    displayName = it.displayName,
                    callSign = it.callSign
                )
            }
        )
        val facts = HolyMolyMemoryState.seedFactsForFamily(publicFam)
        val combined = facts.joinToString("\n") { it.fact }
        assertEquals(6, facts.size)
        assertTrue(combined.contains("Sharma Crew"))
        assertTrue(combined.contains("Ravi"))
        assertTrue(combined.contains("Priya"))
        assertTrue(combined.contains("Aarav"))
        assertTrue(combined.contains("Diya"))
        assertTrue(combined.contains("Kabir"))
        assertFalse(combined.contains("Mithun", ignoreCase = true))
        assertFalse(combined.contains("Mafitha", ignoreCase = true))
        assertFalse(combined.contains("Zayn", ignoreCase = true))
    }
}
