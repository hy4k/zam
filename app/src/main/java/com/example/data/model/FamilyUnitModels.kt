package com.example.data.model

import kotlinx.serialization.Serializable
import java.security.MessageDigest
import java.security.SecureRandom

@Serializable
data class FamilyMemberProfile(
    val slot: FamilyMemberId,
    val role: FamilyRole,
    val displayName: String,
    val callSign: String,
    val avatarEmoji: String = "",
    val haloHex: Long = FamilyUnit.defaultHaloHexFor(slot),
    val hasPin: Boolean = true,
    val isChild: Boolean = !role.isParent
)

@Serializable
data class FamilyMemberDraft(
    val slot: FamilyMemberId? = null,
    val role: FamilyRole,
    val displayName: String,
    val callSign: String,
    val pin: String
)

@Serializable
data class FamilyUnit(
    val familyId: String = LEGACY_FAMILY_ID,
    val familyName: String = LEGACY_FAMILY_NAME,
    val inviteCode: String = LEGACY_INVITE_CODE,
    val inviteExpiresAtMs: Long? = null,
    val members: List<FamilyMemberProfile> = legacyDefaultMembers(),
    val createdAtMs: Long = 0L,
    val isCloudSynced: Boolean = false
) {
    val activeSlots: List<FamilyMemberId>
        get() = members.map { it.slot }

    val parents: List<FamilyMemberProfile>
        get() = members.filter { it.role.isParent }

    val kids: List<FamilyMemberProfile>
        get() = members.filter { !it.role.isParent }

    val canAddParent: Boolean
        get() = parents.size < FamilyMemberId.MAX_PARENTS &&
            members.size < FamilyMemberId.MAX_FAMILY_HUMANS

    val canAddKid: Boolean
        get() = kids.size < FamilyMemberId.MAX_KIDS &&
            members.size < FamilyMemberId.MAX_FAMILY_HUMANS

    fun nextAvailableParentSlot(role: FamilyRole): FamilyMemberId? {
        if (!role.isParent || !canAddParent) return null
        if (parents.any { it.role == role }) return null
        val preferred = if (role == FamilyRole.FATHER) FamilyMemberId.MITHUN else FamilyMemberId.MAFITHA
        val used = activeSlots.toSet()
        return if (preferred !in used) {
            preferred
        } else {
            FamilyMemberId.PARENT_SLOTS.firstOrNull { it !in used }
        }
    }

    fun nextAvailableKidSlot(): FamilyMemberId? {
        if (!canAddKid) return null
        val used = activeSlots.toSet()
        return FamilyMemberId.KID_SLOTS.firstOrNull { it !in used }
    }

    fun memberOrNull(slot: FamilyMemberId): FamilyMemberProfile? =
        members.firstOrNull { it.slot == slot }

    fun displayNameFor(slot: FamilyMemberId): String =
        memberOrNull(slot)?.displayName?.takeIf { it.isNotBlank() } ?: slot.displayName

    fun callSignFor(slot: FamilyMemberId): String =
        memberOrNull(slot)?.callSign?.takeIf { it.isNotBlank() } ?: slot.title

    fun shortNameFor(slot: FamilyMemberId): String {
        val profile = memberOrNull(slot)
        if (profile != null) {
            return profile.callSign.takeIf { it.isNotBlank() }
                ?: profile.displayName.substringBefore(' ').takeIf { it.isNotBlank() }
                ?: slot.title
        }
        return slot.title
    }

    fun isLegacyDefault(): Boolean = familyId == LEGACY_FAMILY_ID

    private fun sanitizedId(): String =
        familyId.lowercase().replace(Regex("[^a-z0-9_-]"), "-").trim('-').ifBlank { "family" }

    fun realtimeChannelName(): String =
        if (isLegacyDefault()) "holymoly-family-signal" else "holymoly-family-${sanitizedId()}"

    fun webRtcRoomName(): String =
        if (isLegacyDefault()) "holymoly-family-room" else "holymoly-call-${sanitizedId()}"

    fun storagePrefix(): String =
        if (isLegacyDefault()) "" else "families/${sanitizedId()}/"

    companion object {
        const val LEGACY_FAMILY_ID = "mzafam_default"
        const val LEGACY_FAMILY_NAME = "MZA Family"
        const val LEGACY_INVITE_CODE = "MZAFAM"

        fun defaultHaloHexFor(slot: FamilyMemberId): Long = when (slot) {
            FamilyMemberId.MITHUN -> 0xFF4A90D9L
            FamilyMemberId.MAFITHA -> 0xFFE86F8FL
            FamilyMemberId.ZAYN -> 0xFFF4B942L
            FamilyMemberId.KID_2 -> 0xFF4FB286L
            FamilyMemberId.KID_3 -> 0xFF9C7CE8L
        }

        fun legacyDefaultMembers(): List<FamilyMemberProfile> = listOf(
            FamilyMemberProfile(
                slot = FamilyMemberId.MITHUN,
                role = FamilyRole.FATHER,
                displayName = "Mithun",
                callSign = "Vapi",
                haloHex = defaultHaloHexFor(FamilyMemberId.MITHUN),
                isChild = false
            ),
            FamilyMemberProfile(
                slot = FamilyMemberId.MAFITHA,
                role = FamilyRole.MOTHER,
                displayName = "Mafitha",
                callSign = "Ummi",
                haloHex = defaultHaloHexFor(FamilyMemberId.MAFITHA),
                isChild = false
            ),
            FamilyMemberProfile(
                slot = FamilyMemberId.ZAYN,
                role = FamilyRole.KID,
                displayName = "Zayn Adam",
                callSign = "Explorer",
                haloHex = defaultHaloHexFor(FamilyMemberId.ZAYN),
                isChild = true
            )
        )

        fun legacyDefault(): FamilyUnit = FamilyUnit(
            familyId = LEGACY_FAMILY_ID,
            familyName = LEGACY_FAMILY_NAME,
            inviteCode = LEGACY_INVITE_CODE,
            inviteExpiresAtMs = null,
            members = legacyDefaultMembers(),
            createdAtMs = 0L,
            isCloudSynced = false
        )
    }
}

sealed interface FamilyUnitValidationResult {
    data object Valid : FamilyUnitValidationResult
    data class Invalid(val message: String) : FamilyUnitValidationResult
}

object FamilyUnitValidator {
    private const val INVITE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private val PIN_REGEX = Regex("^\\d{4,6}$")

    fun isValidPin(pin: String): Boolean = PIN_REGEX.matches(pin.trim())

    fun validateRoster(
        familyName: String,
        drafts: List<FamilyMemberDraft>
    ): FamilyUnitValidationResult {
        val cleanName = familyName.trim()
        if (cleanName.length !in 2..32) {
            return FamilyUnitValidationResult.Invalid("Family name must be 2–32 chars")
        }
        if (drafts.isEmpty()) {
            return FamilyUnitValidationResult.Invalid("Add at least 1 parent")
        }
        if (drafts.size > FamilyMemberId.MAX_FAMILY_HUMANS) {
            return FamilyUnitValidationResult.Invalid("Max ${FamilyMemberId.MAX_FAMILY_HUMANS} family members (+ Holy Moly)")
        }
        val parentCount = drafts.count { it.role.isParent }
        val fatherCount = drafts.count { it.role == FamilyRole.FATHER }
        val motherCount = drafts.count { it.role == FamilyRole.MOTHER }
        val kidCount = drafts.count { it.role == FamilyRole.KID }

        if (parentCount == 0) {
            return FamilyUnitValidationResult.Invalid("Add at least 1 parent")
        }
        if (parentCount > FamilyMemberId.MAX_PARENTS) {
            return FamilyUnitValidationResult.Invalid("Max ${FamilyMemberId.MAX_PARENTS} parents")
        }
        if (fatherCount > 1) {
            return FamilyUnitValidationResult.Invalid("Max 1 Father allowed")
        }
        if (motherCount > 1) {
            return FamilyUnitValidationResult.Invalid("Max 1 Mother allowed")
        }
        if (kidCount > FamilyMemberId.MAX_KIDS) {
            return FamilyUnitValidationResult.Invalid("Max ${FamilyMemberId.MAX_KIDS} kids allowed")
        }

        val usedSlots = mutableSetOf<FamilyMemberId>()
        for (draft in drafts) {
            val cleanMemberName = draft.displayName.trim()
            if (cleanMemberName.length !in 1..24) {
                return FamilyUnitValidationResult.Invalid("Member name must be 1–24 chars")
            }
            if (draft.callSign.trim().length > 16) {
                return FamilyUnitValidationResult.Invalid("Call sign max 16 chars")
            }
            if (!isValidPin(draft.pin)) {
                return FamilyUnitValidationResult.Invalid("PIN must be 4–6 digits for $cleanMemberName")
            }
            if (draft.slot != null) {
                if (!usedSlots.add(draft.slot)) {
                    return FamilyUnitValidationResult.Invalid("Duplicate family slot selected")
                }
            }
        }
        return FamilyUnitValidationResult.Valid
    }

    fun generateInviteCode(random: SecureRandom = SecureRandom()): String = buildString(6) {
        repeat(6) {
            append(INVITE_ALPHABET[random.nextInt(INVITE_ALPHABET.length)])
        }
    }

    fun hashLocalPin(familyId: String, slot: FamilyMemberId, pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$familyId:${slot.name}:${pin.trim()}".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
