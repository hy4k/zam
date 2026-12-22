package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.SpeakerPhone
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.UserProfileEntity
import com.example.data.model.AudioRoute
import com.example.data.model.BadgeElement
import com.example.data.model.CallState
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyUnit
import com.example.data.model.MemberPresenceStatus
import com.example.data.model.PresenceAvailability
import com.example.data.model.UserSessionState
import com.example.data.model.VideoArGameMode
import com.example.data.model.statusColor
import com.example.ui.components.ClayTextOnLight
import com.example.ui.components.FamilyMemberAvatar
import com.example.ui.theme.ClayAqua
import com.example.ui.theme.ClayAquaDeep
import com.example.ui.theme.ClayCoral
import com.example.ui.theme.ClayCoralDeep
import com.example.ui.theme.ClayDeepTealInk
import com.example.ui.theme.ClayHoney
import com.example.ui.theme.ClayHoneyDeep
import com.example.ui.theme.ClayMutedInk
import com.example.ui.theme.ClayPeach
import com.example.ui.theme.ClaySageDeep
import com.example.ui.theme.ClayTealShadow
import com.example.ui.theme.ClayTextCream
import com.example.ui.theme.ClayVanillaLight
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.clayDisc3D
import com.example.ui.theme.clayPressScale
import com.example.ui.theme.claymorphic
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Page 2 — "Magic Video Studio & Live AR Video Arcade"
 * Dedicated Video Call Launcher (voice calling now lives directly on the Landing Page's
 * circled profile pics!) paired with our super-advanced, 60fps Live AR Video Game Arena.
 */
@Composable
fun CallLauncherScreen(
    session: UserSessionState,
    callState: CallState,
    profiles: List<UserProfileEntity>,
    memberPresence: Map<FamilyMemberId, MemberPresenceStatus>,
    onCycleMyPresenceStatus: () -> Unit,
    onStartGroupVideoCall: () -> Unit,
    onStartIndividualVideoCall: (FamilyMemberId) -> Unit,
    onStartHolyMolyVideoCall: () -> Unit,
    onStartGroupVideoCallWithArGame: (VideoArGameMode) -> Unit,
    onLaunchSoloVideoArGame: (VideoArGameMode) -> Unit,
    onCycleAudioRoute: () -> Unit,
    onOpenPlay: () -> Unit = {},
    familyUnit: FamilyUnit = FamilyUnit.legacyDefault()
) {
    val self = session.deviceOwner ?: session.activeMember ?: FamilyMemberId.MITHUN
    val otherMembers = familyUnit.activeSlots.filterNot { it == self }
    val a11y = LocalKinNestAccessibility.current
    val haptic = LocalHapticFeedback.current

    var selectedArGame by remember { mutableStateOf(VideoArGameMode.METEOR_BLITZ) }

    val infinite = rememberInfiniteTransition(label = "magic_video_studio_anim")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4600, easing = LinearEasing), RepeatMode.Restart),
        label = "studio_wave"
    )
    val sonarPulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = if (a11y.reducedMotion) 1f else 1.12f,
        animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "online_sonar_pulse"
    )

    val (audioLabel, audioIcon) = when (callState.audioRoute) {
        AudioRoute.SPEAKER -> "Speaker" to Icons.Rounded.SpeakerPhone
        AudioRoute.BLUETOOTH -> "Bluetooth" to Icons.Rounded.BluetoothAudio
        AudioRoute.EARPIECE -> "Ear" to Icons.Rounded.Hearing
    }

    val activePresence = familyUnit.activeSlots.mapNotNull { memberPresence[it] }
    val onlineCount = activePresence.count { it.availability == PresenceAvailability.ONLINE }
    val groupAvailability = when {
        activePresence.any { it.availability == PresenceAvailability.ONLINE } -> PresenceAvailability.ONLINE
        activePresence.any { it.availability == PresenceAvailability.BUSY } -> PresenceAvailability.BUSY
        activePresence.any { it.availability == PresenceAvailability.AWAY } -> PresenceAvailability.AWAY
        else -> PresenceAvailability.OFFLINE
    }
    val groupStatusLabel = when {
        onlineCount >= 2 -> "$onlineCount Online"
        onlineCount == 1 -> "1 Online"
        else -> groupAvailability.label
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Minimal Top Row — Live Presence Switch + 3D Clay Audio Output Toggle Pill
        Row(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val myPresence = memberPresence[self] ?: MemberPresenceStatus(self)
            Row(
                modifier = Modifier
                    .height(42.dp)
                    .clayPressScale(reducedMotion = a11y.reducedMotion)
                    .claymorphic(
                        cornerRadius = 21.dp,
                        surfaceColor = ClayPeach,
                        elevation = 8.dp,
                        ledgeDepth = 3.5.dp
                    )
                    .clickable(onClick = onCycleMyPresenceStatus)
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 2.dp)
                    .testTag("call_self_presence_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(myPresence.availability.statusColor())
                        .border(1.4.dp, Color.White, CircleShape)
                )
                ClayTextOnLight(
                    text = "${familyUnit.shortNameFor(self)} • ${myPresence.shortBadgeLabel()}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    textColor = ClayDeepTealInk,
                    depthDp = 0.7.dp,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .height(42.dp)
                        .clayPressScale(reducedMotion = a11y.reducedMotion)
                        .claymorphic(
                            cornerRadius = 21.dp,
                            surfaceColor = ClayVanillaLight,
                            elevation = 8.dp,
                            ledgeDepth = 3.5.dp
                        )
                        .clickable(onClick = onCycleAudioRoute)
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 2.dp)
                        .testTag("cycle_audio_route_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = audioIcon,
                        contentDescription = "Switch call audio output",
                        tint = ClayAquaDeep,
                        modifier = Modifier.size(17.dp)
                    )
                    ClayTextOnLight(
                        text = audioLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        textColor = ClayDeepTealInk,
                        depthDp = 0.8.dp,
                        maxLines = 1
                    )
                }

                Row(
                    modifier = Modifier
                        .height(42.dp)
                        .clayPressScale(reducedMotion = a11y.reducedMotion)
                        .claymorphic(
                            cornerRadius = 21.dp,
                            surfaceColor = ClayAqua,
                            elevation = 8.dp,
                            ledgeDepth = 3.5.dp
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenPlay()
                        }
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 2.dp)
                        .testTag("call_jump_to_play_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsEsports,
                        contentDescription = "Jump to Play Arena",
                        tint = ClayTextCream,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "Play",
                        color = ClayTextCream,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }
        }

        // =====================================================================
        // TOP DECK — MAGIC VIDEO BOOTH (Dedicated Family Video Calls)
        // =====================================================================
        Box(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .weight(0.92f)
                .claymorphic(
                    cornerRadius = 34.dp,
                    surfaceColor = ClayPeach,
                    elevation = 16.dp,
                    shadowTint = ClayTealShadow,
                    ledgeDepth = 7.dp
                )
                .clip(RoundedCornerShape(34.dp))
                .drawBehind {
                    val bracketLen = 18.dp.toPx()
                    val pad = 12.dp.toPx()
                    val strokeWidth = 2.4.dp.toPx()
                    val bracketColor = ClayCoral.copy(alpha = 0.24f)
                    drawLine(bracketColor, Offset(pad, pad + bracketLen), Offset(pad, pad), strokeWidth, StrokeCap.Round)
                    drawLine(bracketColor, Offset(pad, pad), Offset(pad + bracketLen, pad), strokeWidth, StrokeCap.Round)
                    drawLine(bracketColor, Offset(size.width - pad, pad + bracketLen), Offset(size.width - pad, pad), strokeWidth, StrokeCap.Round)
                    drawLine(bracketColor, Offset(size.width - pad, pad), Offset(size.width - pad - bracketLen, pad), strokeWidth, StrokeCap.Round)

                    val drift = if (a11y.reducedMotion) 0f else sin(wavePhase * 2f * PI.toFloat()) * 6.dp.toPx()
                    drawCircle(Color.White.copy(alpha = 0.22f), radius = 38.dp.toPx(), center = Offset(size.width * 0.88f, size.height * 0.22f + drift))
                    drawCircle(ClayHoney.copy(alpha = 0.14f), radius = 26.dp.toPx(), center = Offset(size.width * 0.14f, size.height * 0.78f - drift))
                }
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp)
                .testTag("video_call_half_section")
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clayDisc3D(
                                surfaceColor = ClayCoral,
                                elevation = 8.dp,
                                ledgeDepth = 3.5.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Videocam,
                            contentDescription = "Magic Video Call",
                            tint = ClayTextCream,
                            modifier = Modifier
                                .offset(y = (-1).dp)
                                .size(23.dp)
                        )
                    }
                    ClayTextOnLight(
                        text = "Magic Video",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        ),
                        textColor = ClayCoralDeep,
                        depthDp = 1.6.dp,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ClayCoral.copy(alpha = 0.18f),
                        modifier = Modifier.border(1.dp, ClayCoral.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    ) {
                        Text(
                            text = "👀 AR + 🎨",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ClayCoralDeep,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // 4 Sculpted 3D Clay Squircle Video Tiles (All 3 + Holy Moly + Other Family Members)
                val useScrollTiles = otherMembers.size >= 3
                val tileRowModifier = if (useScrollTiles) {
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                } else {
                    Modifier.fillMaxWidth()
                }
                Row(
                    modifier = tileRowModifier,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tileMod = if (useScrollTiles) Modifier.width(88.dp) else Modifier.weight(1f)
                    CompactStudioClayCallTile(
                        title = "All ${familyUnit.members.size}",
                        statusSubtitle = groupStatusLabel,
                        clayColor = ClayAqua,
                        badgeIcon = Icons.Rounded.Groups,
                        customAvatarResId = null,
                        member = null,
                        profile = null,
                        availability = groupAvailability,
                        callTypeIcon = Icons.Rounded.Videocam,
                        sonarScale = if (groupAvailability == PresenceAvailability.ONLINE) sonarPulse else 1f,
                        testTag = "launch_3way_call_button",
                        modifier = tileMod,
                        onClick = onStartGroupVideoCall
                    )

                    CompactStudioClayCallTile(
                        title = "Holy Moly",
                        statusSubtitle = "Live Cam",
                        clayColor = Color(0xFF7C3AED),
                        badgeIcon = null,
                        customAvatarResId = R.drawable.img_avatar_holy_moly_1796646224637,
                        member = null,
                        profile = null,
                        availability = PresenceAvailability.ONLINE,
                        callTypeIcon = Icons.Rounded.Videocam,
                        sonarScale = sonarPulse,
                        testTag = "call_1on1_holy_moly_video",
                        modifier = tileMod,
                        onClick = onStartHolyMolyVideoCall
                    )

                    otherMembers.forEachIndexed { idx, target ->
                        val prof = profiles.firstOrNull { it.memberId == target.name }
                        val presence = memberPresence[target] ?: MemberPresenceStatus(target)
                        val clayTint = when (idx % 3) {
                            0 -> ClayCoral
                            1 -> ClayHoney
                            else -> Color(0xFF4FB286)
                        }
                        CompactStudioClayCallTile(
                            title = familyUnit.shortNameFor(target),
                            statusSubtitle = presence.shortBadgeLabel(),
                            clayColor = clayTint,
                            badgeIcon = null,
                            customAvatarResId = null,
                            member = target,
                            profile = prof,
                            availability = presence.availability,
                            callTypeIcon = Icons.Rounded.Videocam,
                            sonarScale = if (presence.availability == PresenceAvailability.ONLINE) sonarPulse else 1f,
                            testTag = "call_1on1_${target.name.lowercase()}",
                            modifier = tileMod,
                            onClick = { onStartIndividualVideoCall(target) }
                        )
                    }
                }
            }
        }

        // =====================================================================
        // BOTTOM DECK — HOLOGRAPHIC LIVE AR VIDEO ARCADE (Super-Advanced Feature!)
        // =====================================================================
        Box(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .weight(1.08f)
                .shadow(18.dp, RoundedCornerShape(34.dp), ambientColor = Color(0xFF7C3AED), spotColor = Color(0xFF06B6D4))
                .clip(RoundedCornerShape(34.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0D142E), Color(0xFF1B1242), Color(0xFF0B1124))
                    )
                )
                .border(
                    width = 1.8.dp,
                    brush = Brush.linearGradient(
                        listOf(Color(0xFF00F0FF).copy(alpha = 0.72f), Color(0xFFA855F7).copy(alpha = 0.65f), Color(0xFFFF3B8D).copy(alpha = 0.72f))
                    ),
                    shape = RoundedCornerShape(34.dp)
                )
                .drawBehind {
                    // Animated Holographic AR Radar Rings & Drifting Neon Star Sparks
                    val cx = size.width * 0.84f
                    val cy = size.height * 0.24f
                    val spin = if (a11y.reducedMotion) 0f else wavePhase * 120f
                    listOf(28.dp.toPx(), 54.dp.toPx(), 82.dp.toPx()).forEachIndexed { idx, r ->
                        drawCircle(
                            color = if (idx % 2 == 0) Color(0xFF00F0FF).copy(alpha = 0.14f) else Color(0xFFFF3B8D).copy(alpha = 0.11f),
                            radius = r,
                            center = Offset(cx, cy),
                            style = Stroke(
                                width = 1.4.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 12f), spin * (idx + 1))
                            )
                        )
                    }
                    // Subtle glowing ambient orb bottom-left
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF7C3AED).copy(alpha = 0.28f), Color.Transparent),
                            center = Offset(size.width * 0.16f, size.height * 0.85f),
                            radius = 110.dp.toPx()
                        ),
                        radius = 110.dp.toPx(),
                        center = Offset(size.width * 0.16f, size.height * 0.85f)
                    )
                    // Twinkling holographic AR dots
                    val phaseRad = wavePhase * 2f * PI.toFloat()
                    listOf(
                        0.12f to 0.22f, 0.45f to 0.12f, 0.74f to 0.36f,
                        0.26f to 0.64f, 0.88f to 0.68f
                    ).forEachIndexed { i, (nx, ny) ->
                        val alpha = 0.25f + 0.55f * ((cos(phaseRad + i * 1.4f) + 1f) / 2f)
                        drawCircle(
                            color = if (i % 2 == 0) Color(0xFFFFD60A).copy(alpha = alpha) else Color(0xFF00F0FF).copy(alpha = alpha),
                            radius = (2.2f + (i % 2) * 1.3f).dp.toPx(),
                            center = Offset(size.width * nx, size.height * ny)
                        )
                    }
                }
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("video_ar_arcade_deck")
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Arcade Deck Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(Color(0xFF06B6D4), Color(0xFF7C3AED)))
                            )
                            .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = "AR Video Arcade",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = "AR Video Arcade",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0x3300F0FF),
                        modifier = Modifier.border(1.dp, Color(0xFF00F0FF).copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                    ) {
                        Text(
                            text = selectedArGame.badgeText,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF7DD3FC),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // 3 Selectable Neon Holographic Video Game Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VideoArGameMode.entries.forEach { mode ->
                        val selected = selectedArGame == mode
                        val accentGradient = when (mode) {
                            VideoArGameMode.METEOR_BLITZ -> listOf(Color(0xFFFF3B8D), Color(0xFF7C3AED))
                            VideoArGameMode.FACE_MIMIC -> listOf(Color(0xFFFFD60A), Color(0xFFFF7A00))
                            VideoArGameMode.BUBBLE_STORM -> listOf(Color(0xFF00F0FF), Color(0xFF3B82F6))
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clayPressScale(reducedMotion = a11y.reducedMotion)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (selected) {
                                        Brush.verticalGradient(
                                            listOf(accentGradient[0].copy(alpha = 0.34f), accentGradient[1].copy(alpha = 0.24f))
                                        )
                                    } else {
                                        Brush.verticalGradient(
                                            listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.04f))
                                        )
                                    }
                                )
                                .border(
                                    width = if (selected) 1.8.dp else 1.dp,
                                    brush = if (selected) {
                                        Brush.linearGradient(accentGradient)
                                    } else {
                                        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.10f)))
                                    },
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedArGame = mode
                                }
                                .padding(horizontal = 6.dp, vertical = 10.dp)
                                .testTag("select_ar_video_game_${mode.name.lowercase()}")
                        ) {
                            Text(text = mode.emoji, fontSize = 24.sp)
                            Text(
                                text = mode.shortTitle,
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.78f),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                textAlign = TextAlign.Center,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Twin Launch Buttons: Solo Live Camera Arena OR Video Call + AR Game Together!
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clayPressScale(reducedMotion = a11y.reducedMotion)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFF06B6D4), Color(0xFF6366F1)))
                            )
                            .border(1.2.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onLaunchSoloVideoArGame(selectedArGame)
                            }
                            .testTag("launch_solo_ar_video_game_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Play solo on live camera",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Solo Cam",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1.2f)
                            .height(50.dp)
                            .clayPressScale(reducedMotion = a11y.reducedMotion)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFFFF3B8D), Color(0xFFFF8C42)))
                            )
                            .border(1.2.dp, Color(0xFFFFF59D).copy(alpha = 0.7f), RoundedCornerShape(22.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onStartGroupVideoCallWithArGame(selectedArGame)
                            }
                            .testTag("launch_group_video_ar_game_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Videocam,
                            contentDescription = "Start family video call with live AR game",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Video + Play",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
private fun CompactStudioClayCallTile(
    title: String,
    statusSubtitle: String,
    clayColor: Color,
    badgeIcon: ImageVector?,
    customAvatarResId: Int? = null,
    member: FamilyMemberId?,
    profile: UserProfileEntity?,
    availability: PresenceAvailability,
    callTypeIcon: ImageVector,
    sonarScale: Float,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val a11y = LocalKinNestAccessibility.current
    val badge = runCatching {
        BadgeElement.valueOf(profile?.badgeElement ?: BadgeElement.STARLIGHT.name)
    }.getOrDefault(BadgeElement.STARLIGHT)
    val dotColor = availability.statusColor()
    val statusInk = when (availability) {
        PresenceAvailability.ONLINE -> ClaySageDeep
        PresenceAvailability.AWAY -> ClayHoneyDeep
        PresenceAvailability.BUSY -> ClayCoralDeep
        PresenceAvailability.OFFLINE -> ClayMutedInk
    }

    Column(
        modifier = modifier
            .clayPressScale(reducedMotion = a11y.reducedMotion)
            .clickable(onClick = onClick)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .claymorphic(
                    cornerRadius = 26.dp,
                    surfaceColor = clayColor,
                    elevation = 12.dp,
                    shadowTint = ClayTealShadow,
                    ledgeDepth = 5.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            if (availability == PresenceAvailability.ONLINE && !a11y.reducedMotion) {
                Box(
                    modifier = Modifier
                        .offset(y = (-2).dp)
                        .size(62.dp)
                        .graphicsLayer {
                            scaleX = sonarScale
                            scaleY = sonarScale
                        }
                        .clip(CircleShape)
                        .border(2.dp, Color.White.copy(alpha = 0.42f), CircleShape)
                )
            }

            if (customAvatarResId != null) {
                Image(
                    painter = painterResource(id = customAvatarResId),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .offset(y = (-2).dp)
                        .size(52.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color(0xFFFFD60A), CircleShape)
                )
            } else if (member != null) {
                FamilyMemberAvatar(
                    member = member,
                    customPhotoUri = profile?.customPhotoUri,
                    badge = badge,
                    size = 50.dp,
                    showBadge = false,
                    availability = availability,
                    modifier = Modifier.offset(y = (-2).dp)
                )
            } else if (badgeIcon != null) {
                Box(
                    modifier = Modifier
                        .offset(y = (-2).dp)
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                        .border(1.8.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = badgeIcon,
                        contentDescription = null,
                        tint = Color(0x3616484C),
                        modifier = Modifier
                            .offset(y = 1.8.dp)
                            .size(31.dp)
                    )
                    Icon(
                        imageVector = badgeIcon,
                        contentDescription = title,
                        tint = ClayTextCream,
                        modifier = Modifier.size(31.dp)
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = ClayVanillaLight,
                shadowElevation = 5.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 7.dp, bottom = 9.dp)
                    .size(24.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = callTypeIcon,
                        contentDescription = null,
                        tint = clayColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.5.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                        .border(1.dp, Color.White, CircleShape)
                )
                ClayTextOnLight(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    ),
                    textColor = ClayDeepTealInk,
                    depthDp = 1.dp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
            ClayTextOnLight(
                text = statusSubtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.5.sp
                ),
                textColor = statusInk,
                depthDp = 0.5.dp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
