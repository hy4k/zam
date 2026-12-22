package com.example.data.model

import kotlinx.serialization.Serializable

/**
 * Curated kid-friendly & family-friendly Gemini Live prebuilt voices for Holy Moly.
 * Defaults to "Puck" — an upbeat, playful, expressive buddy voice kids love!
 */
@Serializable
enum class HolyMolyVoiceOption(
    val voiceId: String,
    val label: String,
    val tagline: String
) {
    PUCK("Puck", "Sparky", "Bouncy & playful buddy"),
    ZEPHYR("Zephyr", "Breezy", "Bright & sunny friend"),
    LEDA("Leda", "Starry", "Magical storyteller"),
    FENRIR("Fenrir", "Captain", "Goofy sky explorer");

    companion object {
        fun fromVoiceId(id: String?): HolyMolyVoiceOption =
            entries.firstOrNull { it.voiceId.equals(id, ignoreCase = true) } ?: PUCK
    }
}

@Serializable
data class HolyMolyMemoryFact(
    val id: String,
    val aboutMember: String, // "ZAYN", "MITHUN", "MAFITHA", or "FAMILY"
    val fact: String,
    val learnedFrom: String = "FAMILY",
    val timestampMs: Long = 0L
)

@Serializable
data class HolyMolyConversationTurn(
    val id: String,
    val speakerMember: FamilyMemberId,
    val userText: String,
    val holyMolyReply: String,
    val isVoice: Boolean = true,
    val timestampMs: Long = 0L
)

@Serializable
data class FamilyActivityEvent(
    val id: String,
    val actor: FamilyMemberId,
    val area: String, // "WORLD", "VIDEO", "PLAY", "WORDS", "HOLY_MOLY"
    val summary: String, // Short 1-line human-readable milestone
    val targetTabIndex: Int = 0, // 0=World, 1=Video, 2=Play
    val timestampMs: Long = 0L
)

/**
 * Shared persistent memory of Holy Moly (the 4th family member), synced across
 * Mithun, Mafitha, and Zayn Adam's phones via Supabase `family_live_states` + local cache.
 */
@Serializable
data class HolyMolyMemoryState(
    val selectedVoiceId: String = HolyMolyVoiceOption.PUCK.voiceId,
    val facts: List<HolyMolyMemoryFact> = defaultSeedFacts(),
    val recentTurns: List<HolyMolyConversationTurn> = emptyList(),
    val activityLog: List<FamilyActivityEvent> = emptyList(),
    val lastSpokenWith: FamilyMemberId? = null,
    val totalConversations: Int = 0,
    val lastUpdatedMs: Long = 0L
) {
    val selectedVoice: HolyMolyVoiceOption
        get() = HolyMolyVoiceOption.fromVoiceId(selectedVoiceId)

    companion object {
        fun defaultSeedFacts(): List<HolyMolyMemoryFact> = listOf(
            HolyMolyMemoryFact(
                id = "seed_zayn",
                aboutMember = "ZAYN",
                fact = "Zayn Adam is 6 years old, the Sky Captain of Holy Moly Island, and loves airplanes, rockets, fireworks, submarines, and playful adventures.",
                learnedFrom = "FAMILY",
                timestampMs = 1L
            ),
            HolyMolyMemoryFact(
                id = "seed_mithun",
                aboutMember = "MITHUN",
                fact = "Mithun is Zayn Adam's loving dad (called Vapi) and the Lagoon Explorer of the family.",
                learnedFrom = "FAMILY",
                timestampMs = 2L
            ),
            HolyMolyMemoryFact(
                id = "seed_mafitha",
                aboutMember = "MAFITHA",
                fact = "Mafitha is Zayn Adam's loving mom (called Ummi) and the Island Navigator of the family.",
                learnedFrom = "FAMILY",
                timestampMs = 3L
            ),
            HolyMolyMemoryFact(
                id = "seed_family",
                aboutMember = "FAMILY",
                fact = "Holy Moly is the joyful 4th member of the family who lives on Holy Moly Island with Mithun, Mafitha, and Zayn Adam.",
                learnedFrom = "FAMILY",
                timestampMs = 4L
            )
        )

        fun seedFactsForFamily(family: FamilyUnit): List<HolyMolyMemoryFact> {
            if (family.isLegacyDefault()) return defaultSeedFacts()
            val memberFacts = family.members.mapIndexed { idx, member ->
                val roleNote = when (member.role) {
                    FamilyRole.FATHER -> "Dad (${member.callSign.ifBlank { "Parent" }})"
                    FamilyRole.MOTHER -> "Mom (${member.callSign.ifBlank { "Parent" }})"
                    FamilyRole.KID -> "Kid (${member.callSign.ifBlank { "Explorer" }})"
                }
                HolyMolyMemoryFact(
                    id = "seed_${member.slot.name.lowercase()}",
                    aboutMember = member.slot.name,
                    fact = "${member.displayName} is part of ${family.familyName} — $roleNote on Holy Moly Island.",
                    learnedFrom = "FAMILY",
                    timestampMs = (idx + 1).toLong()
                )
            }
            val namesSummary = family.members.joinToString(", ") { it.displayName }
            val familyFact = HolyMolyMemoryFact(
                id = "seed_family",
                aboutMember = "FAMILY",
                fact = "Holy Moly is the joyful AI buddy of ${family.familyName}, living on Holy Moly Island with $namesSummary.",
                learnedFrom = "FAMILY",
                timestampMs = (memberFacts.size + 1).toLong()
            )
            return memberFacts + familyFact
        }
    }
}

enum class HolyMolyVoiceStatus {
    IDLE,
    CONNECTING,
    LISTENING,
    SPEAKING,
    THINKING,
    ERROR
}

data class HolyMolyLiveUiState(
    val status: HolyMolyVoiceStatus = HolyMolyVoiceStatus.IDLE,
    val isMicMuted: Boolean = false,
    val isSpeakerphoneOn: Boolean = true,
    val isCameraStreaming: Boolean = false,
    val framesSentCount: Int = 0,
    val liveUserTranscript: String = "",
    val liveModelTranscript: String = "",
    val isSendingText: Boolean = false,
    val errorMessage: String? = null,
    val statusHint: String = "Tap the mic to talk with Holy Moly!",
    val lastSavedMemoryBanner: String? = null
)

/**
 * Shared exclusive 1-camera lock state when Holy Moly joins a 2- or 3-person family video call.
 * Only ONE caller (the first to switch it ON) can share their camera with Holy Moly at a time.
 * Every other caller's Holy Moly Cam switch stays locked until [ownerMember] switches it OFF.
 */
data class HolyMolyInCallVisionState(
    val ownerMember: FamilyMemberId? = null,
    val claimedAtMs: Long = 0L,
    val isConnecting: Boolean = false,
    val isSpeaking: Boolean = false,
    val liveCaption: String = "",
    val framesSentCount: Int = 0
) {
    val isActive: Boolean
        get() = ownerMember != null
}

