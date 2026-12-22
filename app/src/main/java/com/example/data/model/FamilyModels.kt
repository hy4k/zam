package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.MafithaRoseHalo
import com.example.ui.theme.MithunSkyHalo
import com.example.ui.theme.ZaynSunHalo
import kotlinx.serialization.Serializable

@Serializable
enum class FamilyRole(val label: String, val isParent: Boolean) {
    FATHER("Father", true),
    MOTHER("Mother", true),
    KID("Kid", false)
}

@Serializable
enum class FamilyMemberId(
    val displayName: String,
    val title: String,
    val isChild: Boolean,
    val role: FamilyRole
) {
    MITHUN("Mithun", "Vapi", false, FamilyRole.FATHER),
    MAFITHA("Mafitha", "Ummi", false, FamilyRole.MOTHER),
    ZAYN("Zayn Adam", "Explorer", true, FamilyRole.KID),
    KID_2("Kid 2", "Buddy", true, FamilyRole.KID),
    KID_3("Kid 3", "Star", true, FamilyRole.KID);

    companion object {
        const val MAX_FAMILY_HUMANS = 5
        const val MAX_PARENTS = 2
        const val MAX_KIDS = 3
        val PARENT_SLOTS: List<FamilyMemberId> = listOf(MITHUN, MAFITHA)
        val KID_SLOTS: List<FamilyMemberId> = listOf(ZAYN, KID_2, KID_3)
        val LEGACY_SLOTS: List<FamilyMemberId> = listOf(MITHUN, MAFITHA, ZAYN)
    }
}

fun FamilyMemberId.defaultAvatarRes(): Int = when (this) {
    FamilyMemberId.MITHUN -> R.drawable.img_avatar_mithun
    FamilyMemberId.MAFITHA -> R.drawable.img_avatar_mafitha
    FamilyMemberId.ZAYN -> R.drawable.img_zayn_welcome_portrait
    FamilyMemberId.KID_2 -> R.drawable.img_avatar_zayn
    FamilyMemberId.KID_3 -> R.drawable.img_avatar_holy_moly_1796646224637
}

fun FamilyMemberId.haloColor(): Color = when (this) {
    FamilyMemberId.MITHUN -> MithunSkyHalo
    FamilyMemberId.MAFITHA -> MafithaRoseHalo
    FamilyMemberId.ZAYN -> ZaynSunHalo
    FamilyMemberId.KID_2 -> Color(0xFF4FB286)
    FamilyMemberId.KID_3 -> Color(0xFF9C7CE8)
}

@Serializable
enum class BadgeElement(val label: String, val emoji: String) {
    ROCKET("Rocket", "🚀"),
    STARLIGHT("Starlight", "🌟"),
    DINO("Dino", "🦕"),
    HEARTBEAT("Heart", "💖"),
    COMPASS("Compass", "🧭"),
    CROWN("Crown", "👑")
}

@Serializable
enum class VoiceLanguage(val localeTag: String, val label: String) {
    ENGLISH("en-US", "English"),
    MALAYALAM("ml-IN", "മലയാളം (Malayalam)")
}

@Serializable
enum class ArFilterType(val label: String, val emoji: String) {
    NONE("Clear", "✨"),
    GOOGLY_EYES("Googly", "👀"),
    DINO_ROAR("T-Rex", "🦖"),
    ASTRO_HELMET("Astronaut", "👩‍🚀"),
    BUNNY_EARS("Bunny", "🐰"),
    PIRATE_CAPTAIN("Pirate", "🏴‍☠️"),
    COOL_SHADES("Cool Shades", "😎"),
    STAR_CROWN("Royal Crown", "👑"),
    RAINBOW_GLOW("Prism Aura", "🌈")
}

@Serializable
enum class DoodleBrushStyle(val label: String, val emoji: String) {
    NEON_GLOW("Neon", "⚡"),
    RAINBOW_MAGIC("Rainbow", "🌈"),
    SPARKLE_TRAIL("Sparkle", "✨"),
    CHALK_MARKER("Marker", "🖍️")
}

@Serializable
data class ArDoodleStamp(
    val id: Long,
    val author: FamilyMemberId,
    val emoji: String,
    val xFraction: Float,
    val yFraction: Float,
    val scale: Float = 1f,
    val rotationDeg: Float = 0f,
    val createdAtMs: Long = System.currentTimeMillis()
)

enum class AudioRoute {
    SPEAKER,
    BLUETOOTH,
    EARPIECE
}

@Serializable
enum class MessageType {
    TEXT,
    VOICE_AAC,
    VIDEO_MP4,
    PHOTO,
    HEARTBEAT_ALERT,
    DRAWING_SNAPSHOT
}

@Serializable
enum class DeliveryStatus {
    QUEUED_OFFLINE,
    SENDING,
    SENT,
    DELIVERED,
    READ,
    FAILED
}

@Serializable
enum class MomentCategory(val title: String, val subtitle: String) {
    CONNECT("Connect", "Warm check-in together"),
    PLAY("Play", "Spontaneous silly spark"),
    REMEMBER("Remember", "Save a little story")
}

@Serializable
enum class PresenceAvailability(val label: String) {
    ONLINE("Online"),
    AWAY("Away"),
    BUSY("Busy"),
    OFFLINE("Offline")
}

fun PresenceAvailability.statusColor(): Color = when (this) {
    PresenceAvailability.ONLINE -> Color(0xFF4F7B55)   // Botanical Studio Sage
    PresenceAvailability.AWAY -> Color(0xFFC99043)     // Warm Honey Oak
    PresenceAvailability.BUSY -> Color(0xFFC25B44)     // Earthy Terracotta
    PresenceAvailability.OFFLINE -> Color(0xFFA89989)  // Warm Stone
}

data class MemberPresenceStatus(
    val memberId: FamilyMemberId,
    val availability: PresenceAvailability = PresenceAvailability.OFFLINE,
    val statusNote: String? = null,
    val lastSeenMs: Long? = null
) {
    val isOnline: Boolean
        get() = availability != PresenceAvailability.OFFLINE

    fun shortBadgeLabel(): String = when (availability) {
        PresenceAvailability.ONLINE -> "Online"
        PresenceAvailability.AWAY -> "Away"
        PresenceAvailability.BUSY -> statusNote?.takeIf { it.isNotBlank() && it.length <= 10 } ?: "Busy"
        PresenceAvailability.OFFLINE -> "Offline"
    }

    fun statusLabel(isSelf: Boolean, nowMs: Long = System.currentTimeMillis()): String {
        if (isSelf) {
            return when (availability) {
                PresenceAvailability.ONLINE -> "You • Online"
                PresenceAvailability.AWAY -> "You • Away"
                PresenceAvailability.BUSY -> statusNote?.takeIf { it.isNotBlank() }?.let { "You • $it" } ?: "You • Busy"
                PresenceAvailability.OFFLINE -> "You • Offline"
            }
        }
        return when (availability) {
            PresenceAvailability.ONLINE -> "Online"
            PresenceAvailability.AWAY -> statusNote?.takeIf { it.isNotBlank() } ?: "Away"
            PresenceAvailability.BUSY -> statusNote?.takeIf { it.isNotBlank() } ?: "Busy"
            PresenceAvailability.OFFLINE -> {
                val seen = lastSeenMs ?: return "Offline"
                val elapsedMin = ((nowMs - seen) / 60_000L).coerceAtLeast(0L)
                when {
                    elapsedMin < 1L -> "Offline"
                    elapsedMin < 60L -> "Seen ${elapsedMin}m ago"
                    else -> "Offline"
                }
            }
        }
    }
}

data class UserSessionState(
    val familyId: String = FamilyUnit.LEGACY_FAMILY_ID,
    val familyName: String = FamilyUnit.LEGACY_FAMILY_NAME,
    val deviceOwner: FamilyMemberId? = null,
    val activeMember: FamilyMemberId? = null,
    val isAuthenticated: Boolean = false,
    val isDeviceTrusted: Boolean = true,
    val hardwareKeyAlias: String = "",
    val hardwareKeyFingerprint: String = "",
    val isParentalUnlocked: Boolean = false,
    val quietHoursEnabled: Boolean = false,
    val reducedMotionEnabled: Boolean = false,
    val darkModeOverride: Boolean? = null,
    val voiceLanguage: VoiceLanguage = VoiceLanguage.ENGLISH,
    val selectedThreadId: String = "family_group"
)

sealed interface CallPhase {
    data object Idle : CallPhase
    data class DialingOutgoing(
        val targetMembers: List<FamilyMemberId>,
        val videoEnabled: Boolean = true
    ) : CallPhase
    data class RingingIncoming(
        val caller: FamilyMemberId,
        val isThreeWay: Boolean,
        val roomName: String,
        val videoEnabled: Boolean = true
    ) : CallPhase
    data object Active : CallPhase
    data class Reconnecting(val reason: String) : CallPhase
    data class Ended(val summary: String) : CallPhase
}

data class CallParticipantState(
    val memberId: FamilyMemberId,
    val isConnected: Boolean,
    val isSpeaking: Boolean,
    val audioLevel: Float = 0f,
    val isMuted: Boolean = false,
    val isCameraEnabled: Boolean = true,
    val activeFilter: ArFilterType = ArFilterType.NONE
)

data class EmojiBurstEvent(
    val id: Long,
    val emoji: String,
    val sender: FamilyMemberId,
    val startXFraction: Float
)

data class LiveStroke(
    val id: Long,
    val author: FamilyMemberId,
    val colorArgb: Long,
    val strokeWidthDp: Float,
    val points: List<Pair<Float, Float>>,
    val brushStyle: DoodleBrushStyle = DoodleBrushStyle.NEON_GLOW,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class CallState(
    val phase: CallPhase = CallPhase.Idle,
    val roomName: String = "holymoly-family-room",
    val participants: List<CallParticipantState> = emptyList(),
    val isLocalMicMuted: Boolean = false,
    val isLocalCameraOn: Boolean = true,
    val isVoiceCallMode: Boolean = false,
    val isFrontCamera: Boolean = true,
    val audioRoute: AudioRoute = AudioRoute.SPEAKER,
    val activeFilter: ArFilterType = ArFilterType.NONE,
    val showLiveDrawingOverlay: Boolean = false,
    val showVideoArGameOverlay: Boolean = false,
    val durationSeconds: Long = 0L,
    val networkQualityLabel: String = "Family video & voice",
    val activeEmojiBursts: List<EmojiBurstEvent> = emptyList(),
    val screenTapPulseMember: FamilyMemberId? = null,
    val recentCallLogs: List<CallLogEntry> = emptyList()
)

data class CallLogEntry(
    val id: String,
    val participantsLabel: String,
    val callTypeLabel: String,
    val isMissed: Boolean,
    val timestampLabel: String,
    val durationLabel: String
)

data class OfflineSyncState(
    val isOnline: Boolean = true,
    val pendingQueueCount: Int = 0,
    val failedQueueCount: Int = 0,
    val isSyncingNow: Boolean = false,
    val lastSyncedLabel: String = "Synced just now",
    val supabaseConfigured: Boolean = false,
    val webRtcSignalingConfigured: Boolean = false
)

@Serializable
enum class XoxoMark {
    X,
    O;

    fun opposite(): XoxoMark = if (this == X) O else X
}

@Serializable
enum class XoxoPlayMode {
    LIVE_TWO_PHONES,
    PASS_AND_PLAY
}

@Serializable
data class XoxoGameState(
    val board: List<String> = List(9) { "" },
    val playerX: FamilyMemberId = FamilyMemberId.MITHUN,
    val playerO: FamilyMemberId = FamilyMemberId.ZAYN,
    val currentTurn: XoxoMark = XoxoMark.X,
    val startingMark: XoxoMark = XoxoMark.X,
    val winnerMark: XoxoMark? = null,
    val winningLine: List<Int> = emptyList(),
    val isDraw: Boolean = false,
    val xScore: Int = 0,
    val oScore: Int = 0,
    val drawScore: Int = 0,
    val roundNumber: Int = 1,
    val playMode: XoxoPlayMode = XoxoPlayMode.LIVE_TWO_PHONES,
    val isHolyMolyPlaying: Boolean = false,
    val lastUpdatedMs: Long = 0L
) {
    val currentTurnMember: FamilyMemberId
        get() = if (currentTurn == XoxoMark.X) playerX else playerO

    val isHolyMolyTurn: Boolean
        get() = isHolyMolyPlaying && !isGameOver && currentTurn == XoxoMark.O

    val winnerIsHolyMoly: Boolean
        get() = isHolyMolyPlaying && winnerMark == XoxoMark.O

    val winnerMember: FamilyMemberId?
        get() = when (winnerMark) {
            XoxoMark.X -> playerX
            XoxoMark.O -> if (isHolyMolyPlaying) null else playerO
            null -> null
        }

    val isGameOver: Boolean
        get() = winnerMark != null || isDraw

    fun displayNameForMark(mark: XoxoMark): String = when {
        isHolyMolyPlaying && mark == XoxoMark.O -> "Holy Moly"
        mark == XoxoMark.X -> playerX.displayName
        else -> playerO.displayName
    }

    fun titleForMark(mark: XoxoMark): String = when {
        isHolyMolyPlaying && mark == XoxoMark.O -> "Holy Moly"
        mark == XoxoMark.X -> playerX.title
        else -> playerO.title
    }
}

@Serializable
enum class PlayTabGame(val displayName: String) {
    SKY_CATCH("Sky Catch"),
    XOXO("XOXO"),
    SNAP_ROPE("Snap Rope"),
    WORD_MATCH("Words")
}

@Serializable
data class LivePlayHubState(
    val activeGame: PlayTabGame = PlayTabGame.SKY_CATCH,
    val startedBy: FamilyMemberId? = null,
    val updatedAtMs: Long = 0L
)

@Serializable
enum class SkyCatchLivePhase {
    TITLE,
    PLAYING,
    PAUSED,
    GAME_OVER
}

@Serializable
data class SkyCatchLiveState(
    val matchId: Long = 1L,
    val phase: SkyCatchLivePhase = SkyCatchLivePhase.TITLE,
    val seed: Long = 20260402L,
    val hostMember: FamilyMemberId = FamilyMemberId.ZAYN,
    val scoreByMember: Map<String, Int> = emptyMap(),
    val bestFamilyScore: Int = 0,
    val lives: Int = 3,
    val level: Int = 1,
    val starsCaught: Int = 0,
    val maxCombo: Int = 0,
    val isHolyMolyPlaying: Boolean = true,
    val startedAtMs: Long = 0L,
    val lastUpdatedMs: Long = 0L
) {
    val totalFamilyScore: Int
        get() = scoreByMember.values.sum()
}

@Serializable
data class SkyCatchRocketUpdate(
    val matchId: Long,
    val member: FamilyMemberId,
    val rocketX: Float,
    val score: Int = 0,
    val timestampMs: Long = 0L
)

@Serializable
data class SnapRopeAimUpdate(
    val member: FamilyMemberId,
    val stoneTypeName: String,
    val x: Float?,
    val y: Float?,
    val timestampMs: Long = 0L,
    val isHolyMoly: Boolean = false
)


