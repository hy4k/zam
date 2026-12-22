package com.example

import com.example.data.model.FamilyMemberDraft
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyMemberProfile
import com.example.data.model.FamilyRole
import com.example.data.model.FamilyUnit
import com.example.data.model.FamilyUnitValidationResult
import com.example.data.model.FamilyUnitValidator
import com.example.data.model.HolyMolyMemoryState
import com.example.sync.SupabaseAuthResultDto
import com.example.sync.SupabaseCallLogDto
import com.example.sync.SupabaseFamilyMessageDto
import com.example.sync.SupabaseFamilyUnitDto
import com.example.sync.SupabaseLiveStateDto
import com.example.sync.SupabaseParentLogDto
import com.example.sync.SupabasePresenceDto
import com.example.sync.SupabaseProfileDto
import com.example.sync.SupabaseXoxoGameDto
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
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

    @Test
    fun allSupabaseTableDtosCarryFamilyIdWithLegacyDefault() {
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        val custom = "fam_abc123"

        val profile = json.decodeFromString<SupabaseProfileDto>(
            json.encodeToString(SupabaseProfileDto(family_id = custom, member_id = "KID_2", display_name = "Diya", role_label = "Kid"))
        )
        assertEquals(custom, profile.family_id)
        assertEquals(FamilyUnit.LEGACY_FAMILY_ID, SupabaseProfileDto(member_id = "MITHUN", display_name = "Mithun", role_label = "Vapi").family_id)

        val msg = json.decodeFromString<SupabaseFamilyMessageDto>(
            json.encodeToString(SupabaseFamilyMessageDto(family_id = custom, id = "m1", thread_id = "family_group", sender_id = "MITHUN", timestamp_ms = 1L))
        )
        assertEquals(custom, msg.family_id)
        assertEquals(FamilyUnit.LEGACY_FAMILY_ID, SupabaseFamilyMessageDto(id = "m0", thread_id = "family_group", sender_id = "MITHUN", timestamp_ms = 1L).family_id)

        val xoxo = json.decodeFromString<SupabaseXoxoGameDto>(
            json.encodeToString(SupabaseXoxoGameDto(family_id = custom, id = "$custom:xoxo_main"))
        )
        assertEquals(custom, xoxo.family_id)
        assertEquals(FamilyUnit.LEGACY_FAMILY_ID, SupabaseXoxoGameDto().family_id)

        val presence = json.decodeFromString<SupabasePresenceDto>(
            json.encodeToString(SupabasePresenceDto(family_id = custom, member_id = "MAFITHA", is_online = true))
        )
        assertEquals(custom, presence.family_id)
        assertEquals(FamilyUnit.LEGACY_FAMILY_ID, SupabasePresenceDto(member_id = "MAFITHA").family_id)

        val live = json.decodeFromString<SupabaseLiveStateDto>(
            json.encodeToString(SupabaseLiveStateDto(family_id = custom, room_key = "$custom:play_hub", sender_id = "ZAYN", state_json = "{}"))
        )
        assertEquals(custom, live.family_id)
        assertEquals(FamilyUnit.LEGACY_FAMILY_ID, SupabaseLiveStateDto(room_key = "play_hub", sender_id = "ZAYN", state_json = "{}").family_id)

        val parentLog = json.decodeFromString<SupabaseParentLogDto>(
            json.encodeToString(SupabaseParentLogDto(family_id = custom, id = "p1", author_id = "MITHUN", title = "Note", created_at_ms = 2L))
        )
        assertEquals(custom, parentLog.family_id)
        assertEquals(FamilyUnit.LEGACY_FAMILY_ID, SupabaseParentLogDto(id = "p0", author_id = "MITHUN", title = "Note", created_at_ms = 2L).family_id)

        val callLog = json.decodeFromString<SupabaseCallLogDto>(
            json.encodeToString(SupabaseCallLogDto(family_id = custom, id = "c1", caller_id = "MITHUN", participants_csv = "MITHUN,MAFITHA", started_at_ms = 3L))
        )
        assertEquals(custom, callLog.family_id)
        assertEquals(FamilyUnit.LEGACY_FAMILY_ID, SupabaseCallLogDto(id = "c0", caller_id = "MITHUN", participants_csv = "MITHUN", started_at_ms = 3L).family_id)
    }

    @Test
    fun familyUnitAndAuthDtosDeserializeSessionTokensCleanly() {
        val json = Json { ignoreUnknownKeys = true }

        val withoutSession = json.decodeFromString<SupabaseFamilyUnitDto>(
            """{"family_id":"fam_1","family_name":"Test Fam","invite_code":"AB23CD","members":[]}"""
        )
        assertNull(withoutSession.session_token)
        assertNull(withoutSession.session_slot)

        val withSession = json.decodeFromString<SupabaseFamilyUnitDto>(
            """{"family_id":"fam_1","family_name":"Test Fam","invite_code":"AB23CD","session_token":"tok_abc","session_slot":"MITHUN","members":[]}"""
        )
        assertEquals("tok_abc", withSession.session_token)
        assertEquals("MITHUN", withSession.session_slot)

        val authOk = json.decodeFromString<SupabaseAuthResultDto>(
            """{"ok":true,"session_token":"tok_xyz","family_id":"fam_1","slot_id":"MITHUN","role":"FATHER","family_unit":{"family_id":"fam_1","family_name":"Test Fam","invite_code":"AB23CD","members":[]}}"""
        )
        assertTrue(authOk.ok)
        assertEquals("tok_xyz", authOk.session_token)
        assertEquals("fam_1", authOk.family_unit?.family_id)

        val authFail = json.decodeFromString<SupabaseAuthResultDto>("""{"ok":false}""")
        assertFalse(authFail.ok)
        assertNull(authFail.session_token)
        assertNull(authFail.family_unit)
    }
}
