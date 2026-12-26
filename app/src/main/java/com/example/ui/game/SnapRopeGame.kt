package com.example.ui.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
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
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyUnit
import com.example.data.model.SnapRopeAimUpdate
import com.example.ui.components.ClayActionButton
import com.example.ui.components.FamilyMemberAvatar
import com.example.ui.components.Text3D
import com.example.ui.theme.ClayAqua
import com.example.ui.theme.ClayCoral
import com.example.ui.theme.ClayHoney
import com.example.ui.theme.ClayHoneyLight
import com.example.ui.theme.ClaySage
import com.example.ui.theme.ClayTealShadow
import com.example.ui.theme.ClayTextCream
import com.example.ui.theme.ClayVanillaLight
import com.example.ui.theme.VibrantViolet
import com.example.ui.theme.claymorphic
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val ArenaMatCenter = Color(0xFF0F4A54)
private val ArenaMatMid = Color(0xFF0A333B)
private val ArenaMatOuter = Color(0xFF041D22)
private val ArenaTraySurface = Color(0xFF123B43)
private val ArenaTrayTileBg = Color(0xFF184C56)
private val NeonCyan = Color(0xFF1FE3C4)
private val NeonMagenta = Color(0xFFF06A6A)
private val NeonAmber = Color(0xFFF4C450)

/**
 * 3rd Play Menu Game: "SNAP ROPE! — Infinity Stones"
 * Live synchronized multiplayer magnetic tabletop game with:
 * - Strict turn & personal Infinity Stone ownership per logged-in family member
 * - Active Rope Tighten/Shrink after every full quiet round + 1-per-player Magnetic Pulse
 * - Vibrant glowing fluorescent neon gemstones on a dark cosmic-velvet arena
 * - Ultra-clean decluttered layout designed for immersive full-screen play
 */
@Composable
fun SnapRopeGame(
    state: SnapRopeGameState,
    selfMember: FamilyMemberId,
    remoteAim: SnapRopeAimUpdate?,
    profiles: List<UserProfileEntity>,
    showRulebook: Boolean,
    onCloseRulebook: () -> Unit,
    reducedMotion: Boolean,
    onSelectStone: (MagnetStoneType) -> Unit,
    onAimChange: (Float?, Float?) -> Unit,
    onDropAt: (Float, Float) -> Unit,
    onTriggerMagneticPulse: () -> Unit,
    onToggleAllFamilyWithHolyMoly: (Boolean) -> Unit = {},
    onRestart: () -> Unit,
    familyUnit: FamilyUnit = FamilyUnit.legacyDefault(),
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var localAimPointNorm by remember { mutableStateOf<Offset?>(null) }

    val currentPlayer = state.currentPlayer
    // Strict multiplayer ownership: ONLY the logged-in user whose turn it is may act (never during Holy Moly's turn!)
    val isMyTurn = !currentPlayer.isHolyMoly && currentPlayer.member == selfMember
    // Always display ONLY the logged-in user's own Infinity Stone pouch
    val myPlayer = remember(state.players, selfMember) {
        state.players.firstOrNull { !it.isHolyMoly && it.member == selfMember } ?: SnapRopePlayer(selfMember)
    }

    // Clear local aiming preview whenever turn or phase changes
    LaunchedEffect(state.phase, state.activePlayerIndex, state.roundId, isMyTurn) {
        if (state.phase != SnapRopeTurnPhase.AIMING || !isMyTurn) {
            localAimPointNorm = null
        }
    }

    // Synced drop tap sound across all phones
    LaunchedEffect(state.nextStoneId, state.roundId) {
        if (state.nextStoneId > 1 && state.phase == SnapRopeTurnPhase.SIMULATING) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            ArcadeAudioEngine.playBoardTap(isPlayerX = state.selectedStoneType != MagnetStoneType.NORMAL)
        }
    }

    // Synced snap collection shockwave + flying cluster progress (0f..1f)
    val snapAnimProgress = remember { Animatable(0f) }
    LaunchedEffect(state.activeReward?.eventId) {
        val reward = state.activeReward
        if (reward != null) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            if (reward.pointsEarned >= 20) {
                ArcadeAudioEngine.playSuperGem()
            } else {
                ArcadeAudioEngine.playStarCatch(combo = reward.collectedStones.size.coerceIn(1, 4))
            }
            snapAnimProgress.snapTo(0f)
            snapAnimProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (reducedMotion) 420 else 1180,
                    easing = LinearEasing
                )
            )
        } else {
            snapAnimProgress.snapTo(0f)
        }
    }

    // Synced expanding Magnetic Pulse wave animation (0f..1f)
    val pulseWaveProgress = remember { Animatable(0f) }
    LaunchedEffect(state.pulseWaveId) {
        if (state.pulseWaveId > 0L) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            ArcadeAudioEngine.playSuperGem()
            pulseWaveProgress.snapTo(0f)
            pulseWaveProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (reducedMotion) 320 else 950,
                    easing = FastOutSlowInEasing
                )
            )
        } else {
            pulseWaveProgress.snapTo(0f)
        }
    }

    // Synced Rope Tightening flash pulse (0f..1f)
    val shrinkFlashProgress = remember { Animatable(0f) }
    LaunchedEffect(state.lastShrinkEventId) {
        if (state.lastShrinkEventId > 0L) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            shrinkFlashProgress.snapTo(0f)
            shrinkFlashProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (reducedMotion) 250 else 780,
                    easing = FastOutSlowInEasing
                )
            )
        } else {
            shrinkFlashProgress.snapTo(0f)
        }
    }

    LaunchedEffect(state.phase, state.roundId) {
        if (state.phase == SnapRopeTurnPhase.GAME_OVER) {
            ArcadeAudioEngine.playVictoryFanfare()
        }
    }

    if (showRulebook) {
        SnapRopeRulebookView(
            onStartPlaying = onCloseRulebook,
            modifier = modifier.fillMaxSize()
        )
        return
    }

    // Resolve local vs live remote aiming ghost
    val remoteAimPoint = remember(remoteAim, isMyTurn, state.phase) {
        if (!isMyTurn && state.phase == SnapRopeTurnPhase.AIMING &&
            remoteAim?.x != null && remoteAim.y != null
        ) {
            Offset(remoteAim.x, remoteAim.y)
        } else {
            null
        }
    }
    val effectiveAimPoint = if (isMyTurn) localAimPointNorm else remoteAimPoint
    val effectiveAimStoneType = if (!isMyTurn && remoteAim != null && remoteAimPoint != null) {
        runCatching { MagnetStoneType.valueOf(remoteAim.stoneTypeName) }
            .getOrDefault(state.selectedStoneType)
    } else {
        state.selectedStoneType
    }
    val remoteAimingName = if (!isMyTurn && remoteAimPoint != null) {
        if (remoteAim?.isHolyMoly == true) "Holy Moly" else remoteAim?.member?.let { familyUnit.displayNameFor(it) }
    } else null

    val collectorTargetNormX = remember(state.activeReward, state.players) {
        val reward = state.activeReward
        val idx = if (reward == null) -1 else state.players.indexOfFirst { p ->
            if (reward.collectorIsHolyMoly) p.isHolyMoly else (!p.isHolyMoly && p.member == reward.collectorMember)
        }
        val count = state.players.size.coerceAtLeast(1)
        if (idx < 0) 0f else {
            val fraction = (idx + 0.5f) / count.toFloat()
            (fraction - 0.5f) * 1.8f
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Compact Player Score Cards (Avatar, Name, Live Points)
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (state.players.size >= 4) 5.dp else 7.dp)
            ) {
                state.players.forEachIndexed { idx, player ->
                    val isCurrent = idx == state.activePlayerIndex && state.phase != SnapRopeTurnPhase.GAME_OVER
                    val isWinner = if (state.winnerIsHolyMoly) player.isHolyMoly else (!player.isHolyMoly && state.winnerMember == player.member)
                    val isCelebrating = if (state.activeReward?.collectorIsHolyMoly == true) {
                        player.isHolyMoly
                    } else {
                        !player.isHolyMoly && state.activeReward?.collectorMember == player.member
                    }
                    val cardColor = when {
                        player.isHolyMoly -> Color(0xFF16A085)
                        player.member == FamilyMemberId.ZAYN -> ClayHoney
                        player.member == FamilyMemberId.MAFITHA -> ClayCoral
                        player.member == FamilyMemberId.KID_2 -> ClaySage
                        player.member == FamilyMemberId.KID_3 -> VibrantViolet
                        else -> ClayAqua
                    }
                    SnapRopePlayerScoreCard(
                        player = player,
                        profile = if (player.isHolyMoly) null else profiles.firstOrNull { it.memberId == player.member.name },
                        isCurrent = isCurrent,
                        isWinner = isWinner,
                        isCelebrating = isCelebrating,
                        reducedMotion = reducedMotion,
                        clayColor = cardColor,
                        compact = state.players.size >= 4,
                        labelOverride = if (player.isHolyMoly) null else familyUnit.shortNameFor(player.member),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Optional 1-tap Solo + Holy Moly vs All Family + Holy Moly mode pill
        if (state.includeHolyMoly) {
            item {
                val isAllFamily = state.players.count { !it.isHolyMoly } > 1
                Row(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ArenaTraySurface.copy(alpha = 0.85f))
                            .border(1.dp, NeonCyan.copy(alpha = 0.28f), CircleShape)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (!isAllFamily) Color(0xFF16A085) else Color.Transparent)
                                .clickable { onToggleAllFamilyWithHolyMoly(false) }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                                .testTag("snap_rope_mode_solo_hm")
                        ) {
                            Text3D(
                                text = "Me + Holy Moly",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                textColor = if (!isAllFamily) Color.White else Color(0xFFCBD5E1),
                                depthDp = 0.dp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isAllFamily) VibrantViolet else Color.Transparent)
                                .clickable { onToggleAllFamilyWithHolyMoly(true) }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                                .testTag("snap_rope_mode_family_hm")
                        ) {
                            Text3D(
                                text = "All Family + Holy Moly",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                textColor = if (isAllFamily) Color.White else Color(0xFFCBD5E1),
                                depthDp = 0.dp
                            )
                        }
                    }
                }
            }
        }

        // 2. Single Crisp Turn / Waiting / Snap Status Badge
        item {
            val statusText = when {
                state.phase == SnapRopeTurnPhase.GAME_OVER -> state.lastEventBanner
                state.phase == SnapRopeTurnPhase.SNAP_FEEDBACK -> state.lastEventBanner
                state.phase == SnapRopeTurnPhase.SIMULATING -> state.lastEventBanner
                currentPlayer.isHolyMoly -> "Holy Moly is aiming a glowing stone…"
                !isMyTurn -> "Waiting for ${currentPlayer.displayLabel}'s turn…"
                state.ropeShrinkCount > 0 && state.safeTurnsSinceShrink == 0 ->
                    "Rope tightened! Your turn — drop an Infinity Stone!"
                else -> "Your turn! Tap or drag an Infinity Stone into the rope"
            }
            val bannerColor = when {
                state.phase == SnapRopeTurnPhase.GAME_OVER -> ClayHoney
                state.phase == SnapRopeTurnPhase.SNAP_FEEDBACK -> ClaySage
                currentPlayer.isHolyMoly -> Color(0xFF16A085)
                !isMyTurn -> Color(0xFF283552)
                else -> VibrantViolet
            }
            Row(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .claymorphic(
                        cornerRadius = 18.dp,
                        surfaceColor = bannerColor,
                        elevation = 7.dp,
                        shadowTint = ClayTealShadow,
                        ledgeDepth = 3.dp
                    )
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .testTag("snap_rope_status_banner"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                when {
                    state.phase == SnapRopeTurnPhase.GAME_OVER -> {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Winner",
                            tint = ClayTextCream,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    state.phase == SnapRopeTurnPhase.SNAP_FEEDBACK -> {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Snap collected",
                            tint = ClayTextCream,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    !isMyTurn && state.phase == SnapRopeTurnPhase.AIMING -> {
                        Icon(
                            imageVector = Icons.Rounded.HourglassTop,
                            contentDescription = "Waiting for turn",
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                }
                Text3D(
                    text = statusText,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    depthDp = 0.9.dp
                )
            }
        }

        // 3. ENLARGED Glowing Cosmic-Velvet Braided Rope Arena Canvas!
        item {
            val canInteract = state.phase == SnapRopeTurnPhase.AIMING &&
                isMyTurn &&
                (myPlayer.pouch[state.selectedStoneType] ?: 0) > 0

            SnapRopeArenaCanvas(
                stones = state.boardStones,
                ropeRadiusNorm = state.ropeRadiusNorm,
                aimPointNorm = effectiveAimPoint,
                aimStoneType = effectiveAimStoneType,
                activeReward = state.activeReward,
                snapAnimProgress = snapAnimProgress.value,
                pulseWaveProgress = pulseWaveProgress.value,
                shrinkFlashProgress = shrinkFlashProgress.value,
                collectorTargetNormX = collectorTargetNormX,
                canInteract = canInteract,
                waitingLabel = if (!isMyTurn && state.phase == SnapRopeTurnPhase.AIMING) {
                    if (currentPlayer.isHolyMoly) "Holy Moly is aiming…" else "Waiting for ${currentPlayer.displayLabel}'s turn…"
                } else {
                    "Tap or drag inside the rope!"
                },
                remoteAimingName = remoteAimingName,
                reducedMotion = reducedMotion,
                onAimChange = { pt ->
                    localAimPointNorm = pt
                    onAimChange(pt?.x, pt?.y)
                },
                onDropAt = { x, y ->
                    localAimPointNorm = null
                    onDropAt(x, y)
                },
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
            )
        }

        // 4. Logged-In Player's OWN Glowing Infinity Stone Tray + 1-Per-Match Magnetic Pulse!
        item {
            val canUsePulse = isMyTurn &&
                state.phase == SnapRopeTurnPhase.AIMING &&
                myPlayer.hasMagneticPulse &&
                state.boardStones.size >= 2

            Box(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .claymorphic(
                        cornerRadius = 24.dp,
                        surfaceColor = ArenaTraySurface,
                        elevation = 10.dp,
                        shadowTint = Color(0x99030712),
                        ledgeDepth = 4.dp
                    )
                    .border(
                        width = 1.2.dp,
                        color = if (isMyTurn) NeonCyan.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(horizontal = 11.dp, vertical = 10.dp)
                    .testTag("snap_rope_stone_tray")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text3D(
                                text = "${myPlayer.displayLabel}'s Stones",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                ),
                                textColor = Color.White,
                                depthDp = 0.5.dp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text3D(
                                text = if (isMyTurn) "Select & drag into the rope" else "Locked • ${currentPlayer.shortLabel}'s turn",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.5.sp
                                ),
                                textColor = if (isMyTurn) NeonCyan.copy(alpha = 0.85f) else Color(0xFF94A3B8),
                                depthDp = 0.dp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // 1-Per-Match Magnetic Pulse Power Button!
                        Box(
                            modifier = Modifier
                                .height(38.dp)
                                .clip(CircleShape)
                                .background(
                                    brush = if (canUsePulse) {
                                        Brush.horizontalGradient(listOf(NeonMagenta, VibrantViolet))
                                    } else {
                                        Brush.horizontalGradient(listOf(Color(0xFF222E4A), Color(0xFF1A243B)))
                                    }
                                )
                                .border(
                                    width = 1.4.dp,
                                    color = if (canUsePulse) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.14f),
                                    shape = CircleShape
                                )
                                .clickable(enabled = canUsePulse) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onTriggerMagneticPulse()
                                }
                                .padding(horizontal = 12.dp)
                                .testTag("snap_rope_magnetic_pulse_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = "Magnetic Pulse",
                                    tint = if (canUsePulse) Color.White else Color(0xFF64748B),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text3D(
                                    text = if (myPlayer.hasMagneticPulse) "Pulse" else "Used",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp
                                    ),
                                    textColor = if (canUsePulse) Color.White else Color(0xFF64748B),
                                    depthDp = if (canUsePulse) 0.7.dp else 0.dp
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { alpha = if (isMyTurn) 1f else 0.48f },
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        MagnetStoneType.entries.forEach { stoneType ->
                            val remaining = myPlayer.pouch[stoneType] ?: 0
                            val isSelected = isMyTurn && state.selectedStoneType == stoneType && remaining > 0
                            StonePouchTile(
                                stoneType = stoneType,
                                remaining = remaining,
                                selected = isSelected,
                                enabled = state.phase == SnapRopeTurnPhase.AIMING && isMyTurn && remaining > 0,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectStone(stoneType)
                                }
                            )
                        }
                    }
                }
            }
        }

        // 5. Compact Restart / Play Again Button
        item {
            ClayActionButton(
                text = if (state.phase == SnapRopeTurnPhase.GAME_OVER) "Play Again!" else "New Match",
                containerColor = if (state.phase == SnapRopeTurnPhase.GAME_OVER) ClaySage else ClayCoral,
                icon = Icons.Rounded.Refresh,
                testTag = "snap_rope_restart_button",
                minHeight = 48.dp,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onRestart()
                }
            )
        }

        item { Spacer(modifier = Modifier.height(6.dp)) }
    }
}

@Composable
private fun SnapRopeArenaCanvas(
    stones: List<PlacedMagnetStone>,
    ropeRadiusNorm: Float,
    aimPointNorm: Offset?,
    aimStoneType: MagnetStoneType,
    activeReward: SnapRewardEvent?,
    snapAnimProgress: Float,
    pulseWaveProgress: Float,
    shrinkFlashProgress: Float,
    collectorTargetNormX: Float,
    canInteract: Boolean,
    waitingLabel: String,
    remoteAimingName: String?,
    reducedMotion: Boolean,
    onAimChange: (Offset?) -> Unit,
    onDropAt: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedRopeRadiusNorm by animateFloatAsState(
        targetValue = ropeRadiusNorm.coerceIn(MIN_ROPE_RADIUS_NORM, ROPE_RADIUS_NORM),
        animationSpec = if (reducedMotion) tween(120) else spring(dampingRatio = 0.72f, stiffness = 210f),
        label = "animated_rope_radius"
    )

    val pulseTransition = rememberInfiniteTransition(label = "infinity_magnet_pulse")
    val fieldPulse by pulseTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = if (reducedMotion) 1f else 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(1050, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "magnet_field_pulse"
    )
    val energySpin by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (reducedMotion) 0f else (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "diamond_energy_spin"
    )
    val wobblePhase by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (reducedMotion) 0f else (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "magnetic_wobble_phase"
    )

    val previewLinks = remember(aimPointNorm, aimStoneType, stones) {
        if (aimPointNorm != null) {
            computePreviewTensionLinks(
                aimX = aimPointNorm.x,
                aimY = aimPointNorm.y,
                aimType = aimStoneType,
                boardStones = stones
            )
        } else {
            emptyList()
        }
    }
    val previewLinkByStoneId = remember(previewLinks) {
        previewLinks.associateBy { it.targetStoneId }
    }
    val collectedIds = remember(activeReward) {
        activeReward?.collectedStones?.map { it.id }?.toSet() ?: emptySet()
    }

    val currentOnAimChange by rememberUpdatedState(onAimChange)
    val currentOnDropAt by rememberUpdatedState(onDropAt)
    val currentRopeRadius by rememberUpdatedState(ropeRadiusNorm)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .claymorphic(
                cornerRadius = 30.dp,
                surfaceColor = Color(0xFF0B1120),
                elevation = 16.dp,
                shadowTint = Color(0xBB020617),
                ledgeDepth = 5.dp
            )
            .border(
                width = 1.5.dp,
                color = NeonCyan.copy(alpha = 0.22f),
                shape = RoundedCornerShape(30.dp)
            )
            .padding(5.dp)
            .testTag("snap_rope_board")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(canInteract, aimStoneType) {
                    if (!canInteract) return@pointerInput
                    detectTapGestures { pos ->
                        val half = size.width.coerceAtMost(size.height) / 2f
                        if (half <= 1f) return@detectTapGestures
                        val nx = (pos.x - size.width / 2f) / half
                        val ny = (pos.y - size.height / 2f) / half
                        currentOnDropAt(nx, ny)
                    }
                }
                .pointerInput(canInteract, aimStoneType) {
                    if (!canInteract) return@pointerInput
                    var activeDragNorm: Offset? = null
                    detectDragGestures(
                        onDragStart = { pos ->
                            val half = size.width.coerceAtMost(size.height) / 2f
                            if (half <= 1f) return@detectDragGestures
                            val nx = (pos.x - size.width / 2f) / half
                            val ny = (pos.y - size.height / 2f) / half
                            val (cx, cy) = clampInsideRope(nx, ny, aimStoneType.stoneRadiusNorm, currentRopeRadius)
                            val clamped = Offset(cx, cy)
                            activeDragNorm = clamped
                            currentOnAimChange(clamped)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val half = size.width.coerceAtMost(size.height) / 2f
                            if (half <= 1f) return@detectDragGestures
                            val nx = (change.position.x - size.width / 2f) / half
                            val ny = (change.position.y - size.height / 2f) / half
                            val (cx, cy) = clampInsideRope(nx, ny, aimStoneType.stoneRadiusNorm, currentRopeRadius)
                            val clamped = Offset(cx, cy)
                            activeDragNorm = clamped
                            currentOnAimChange(clamped)
                        },
                        onDragEnd = {
                            val pt = activeDragNorm
                            activeDragNorm = null
                            if (pt != null) {
                                currentOnDropAt(pt.x, pt.y)
                            } else {
                                currentOnAimChange(null)
                            }
                        },
                        onDragCancel = {
                            activeDragNorm = null
                            currentOnAimChange(null)
                        }
                    )
                }
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val half = minOf(size.width, size.height) / 2f
            val maxRopeRadiusPx = half * ROPE_RADIUS_NORM
            val activeRopeRadiusPx = half * animatedRopeRadiusNorm

            // 1. Deep Obsidian-Velvet Backdrop + Original Rope Ring Guide (shows shrinkage!)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF0C1324), ArenaMatOuter),
                    center = center,
                    radius = maxRopeRadiusPx
                ),
                radius = maxRopeRadiusPx,
                center = center
            )

            // Faint ghost outline of starting rope size when tightened inward
            if (animatedRopeRadiusNorm < ROPE_RADIUS_NORM - 0.02f) {
                drawCircle(
                    color = NeonAmber.copy(alpha = 0.16f),
                    radius = maxRopeRadiusPx,
                    center = center,
                    style = Stroke(
                        width = 1.4.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                    )
                )
            }

            // Active cosmic-velvet playing arena inside the tightened braided rope
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ArenaMatCenter, ArenaMatMid, ArenaMatOuter),
                    center = center,
                    radius = activeRopeRadiusPx
                ),
                radius = activeRopeRadiusPx,
                center = center
            )

            // Subtle luminous radar spacing rings inside the active rope
            drawCircle(
                color = NeonCyan.copy(alpha = 0.11f),
                radius = activeRopeRadiusPx * 0.66f,
                center = center,
                style = Stroke(
                    width = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 10f))
                )
            )
            drawCircle(
                color = NeonCyan.copy(alpha = 0.09f),
                radius = activeRopeRadiusPx * 0.33f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            // 2. Braided Golden Hemp Rope Loop (Shrinks dynamically after quiet rounds!)
            val ropeStrokePx = 8.5.dp.toPx()
            drawCircle(
                color = Color.Black.copy(alpha = 0.45f),
                radius = activeRopeRadiusPx,
                center = Offset(center.x, center.y + 3.dp.toPx()),
                style = Stroke(width = ropeStrokePx)
            )
            drawCircle(
                color = Color(0xFFD99B43),
                radius = activeRopeRadiusPx,
                center = center,
                style = Stroke(width = ropeStrokePx)
            )
            val braidCount = 42
            for (i in 0 until braidCount) {
                val angle = (i.toFloat() / braidCount) * 2f * PI.toFloat()
                val nextAngle = ((i + 0.55f) / braidCount) * 2f * PI.toFloat()
                val p1 = Offset(
                    center.x + cos(angle) * (activeRopeRadiusPx - 2.dp.toPx()),
                    center.y + sin(angle) * (activeRopeRadiusPx - 2.dp.toPx())
                )
                val p2 = Offset(
                    center.x + cos(nextAngle) * (activeRopeRadiusPx + 2.dp.toPx()),
                    center.y + sin(nextAngle) * (activeRopeRadiusPx + 2.dp.toPx())
                )
                drawLine(
                    color = if (i % 2 == 0) Color(0xFFFFE4A8) else Color(0xFF9C611D),
                    start = p1,
                    end = p2,
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Glowing inward flash when rope tightens after a full quiet round
            if (shrinkFlashProgress > 0.01f && shrinkFlashProgress < 0.99f) {
                val flashAlpha = (1f - shrinkFlashProgress).coerceIn(0f, 1f)
                drawCircle(
                    color = NeonAmber.copy(alpha = flashAlpha * 0.72f),
                    radius = activeRopeRadiusPx + (1f - shrinkFlashProgress) * 14.dp.toPx(),
                    center = center,
                    style = Stroke(width = (5.dp.toPx() * flashAlpha).coerceAtLeast(1.2f))
                )
            }

            // Expanding neon Magnetic Pulse energy wave sweeping across the arena
            if (pulseWaveProgress > 0.01f && pulseWaveProgress < 0.99f) {
                val waveAlpha = (1f - pulseWaveProgress).coerceIn(0f, 1f)
                val waveR = activeRopeRadiusPx * (0.14f + pulseWaveProgress * 0.92f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            NeonMagenta.copy(alpha = waveAlpha * 0.28f),
                            NeonCyan.copy(alpha = waveAlpha * 0.45f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = waveR.coerceAtLeast(8f)
                    ),
                    radius = waveR,
                    center = center
                )
                drawCircle(
                    color = NeonMagenta.copy(alpha = waveAlpha * 0.85f),
                    radius = waveR,
                    center = center,
                    style = Stroke(width = (4.5.dp.toPx() * waveAlpha).coerceAtLeast(1f))
                )
                drawCircle(
                    color = NeonCyan.copy(alpha = waveAlpha * 0.80f),
                    radius = (waveR * 0.76f).coerceAtLeast(4f),
                    center = center,
                    style = Stroke(width = (2.8.dp.toPx() * waveAlpha).coerceAtLeast(1f))
                )
            }

            // 3. Fluorescent Power-Scaled Magnetic Field Auras around placed Infinity Stones
            stones.forEach { stone ->
                if (activeReward != null && stone.id in collectedIds) return@forEach
                val sx = center.x + stone.x * half
                val sy = center.y + stone.y * half
                drawTierMagneticAura(
                    center = Offset(sx, sy),
                    type = stone.type,
                    halfPx = half,
                    fieldPulse = fieldPulse,
                    energySpin = energySpin,
                    tugIntensity = maxOf(stone.tugIntensity, previewLinkByStoneId[stone.id]?.intensity ?: 0f),
                    reducedMotion = reducedMotion
                )
            }

            // 4. Live Aiming Magnetic Preview Ring & Power-Based Tension Arcs
            if (aimPointNorm != null) {
                val ax = center.x + aimPointNorm.x * half
                val ay = center.y + aimPointNorm.y * half
                val aimFieldPx = aimStoneType.fieldRadiusNorm * half

                val dangerMax = previewLinks.maxOfOrNull { it.intensity } ?: 0f
                val ringColor = when {
                    dangerMax > 0.65f -> NeonMagenta
                    dangerMax > 0.30f -> NeonAmber
                    else -> aimStoneType.auraColor
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ringColor.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(ax, ay),
                        radius = aimFieldPx
                    ),
                    radius = aimFieldPx,
                    center = Offset(ax, ay)
                )
                drawCircle(
                    color = ringColor.copy(alpha = 0.82f),
                    radius = aimFieldPx,
                    center = Offset(ax, ay),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                    )
                )

                // Luminous neon tension arcs between aiming stone and nearby stones
                previewLinks.forEach { link ->
                    val target = stones.firstOrNull { it.id == link.targetStoneId } ?: return@forEach
                    val tx = center.x + target.x * half
                    val ty = center.y + target.y * half
                    val lineTint = if (link.intensity > 0.58f) NeonMagenta else NeonAmber
                    drawLine(
                        color = lineTint.copy(alpha = 0.42f + link.intensity * 0.58f),
                        start = Offset(ax, ay),
                        end = Offset(tx, ty),
                        strokeWidth = (2.dp.toPx() + link.intensity * 3.2.dp.toPx()),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 6f))
                    )
                }

                // Glowing ghost preview gemstone at finger tip
                val ghostJitter = if (!reducedMotion && dangerMax > 0.42f) {
                    sin(wobblePhase) * dangerMax * 2.5.dp.toPx()
                } else 0f
                drawFluorescentInfinityStone(
                    center = Offset(ax + ghostJitter, ay - ghostJitter * 0.5f),
                    radiusPx = aimStoneType.stoneRadiusNorm * half,
                    type = aimStoneType,
                    isSnapped = dangerMax > 0.72f,
                    isGhost = true,
                    tugGlow = dangerMax,
                    fieldPulse = fieldPulse
                )
            }

            // 5. Render Resting / Gliding Fluorescent Infinity Stones (with visible pre-snap wobble!)
            stones.forEach { stone ->
                if (activeReward != null && stone.id in collectedIds) return@forEach
                val previewLink = previewLinkByStoneId[stone.id]
                val totalTug = maxOf(stone.tugIntensity, previewLink?.intensity ?: 0f)

                var sx = center.x + stone.x * half
                var sy = center.y + stone.y * half

                if (!reducedMotion && totalTug > 0.08f) {
                    val wobbleAmp = totalTug * 3.4.dp.toPx()
                    val phase = wobblePhase + stone.id * 1.37f
                    sx += sin(phase) * wobbleAmp
                    sy += cos(phase * 1.3f) * wobbleAmp * 0.8f
                    if (aimPointNorm != null && previewLink != null) {
                        val ax = center.x + aimPointNorm.x * half
                        val ay = center.y + aimPointNorm.y * half
                        val dx = ax - sx
                        val dy = ay - sy
                        val d = hypot(dx, dy).coerceAtLeast(1f)
                        val leanPx = previewLink.intensity * 4.5.dp.toPx()
                        sx += (dx / d) * leanPx
                        sy += (dy / d) * leanPx
                    }
                }

                drawFluorescentInfinityStone(
                    center = Offset(sx, sy),
                    radiusPx = stone.type.stoneRadiusNorm * half,
                    type = stone.type,
                    isSnapped = stone.isSnapped,
                    isGhost = false,
                    tugGlow = totalTug,
                    fieldPulse = fieldPulse
                )
            }

            // 6. SNAP & COLLECTION SEQUENCE: Neon Shockwave + Sparks + Flying Cluster!
            if (activeReward != null) {
                val p = snapAnimProgress.coerceIn(0f, 1f)
                val colCenter = Offset(
                    center.x + activeReward.collisionX * half,
                    center.y + activeReward.collisionY * half
                )

                // A. Magnetic Snap Shockwave & 12 Neon Sparks
                if (p < 0.48f) {
                    val shockT = (p / 0.48f).coerceIn(0f, 1f)
                    val easeShock = FastOutSlowInEasing.transform(shockT)
                    val ringAlpha = (1f - shockT).coerceIn(0f, 1f)
                    val primaryRadius = 12.dp.toPx() + easeShock * half * 0.50f
                    val secondaryRadius = 6.dp.toPx() + easeShock * half * 0.32f

                    drawCircle(
                        color = Color.White.copy(alpha = ringAlpha * 0.92f),
                        radius = primaryRadius,
                        center = colCenter,
                        style = Stroke(width = (5.dp.toPx() * ringAlpha).coerceAtLeast(1f))
                    )
                    drawCircle(
                        color = NeonAmber.copy(alpha = ringAlpha * 0.95f),
                        radius = secondaryRadius,
                        center = colCenter,
                        style = Stroke(width = (3.5.dp.toPx() * ringAlpha).coerceAtLeast(1f))
                    )

                    val sparkCount = 12
                    for (i in 0 until sparkCount) {
                        val angle = (i.toFloat() / sparkCount) * 2f * PI.toFloat() + 0.18f
                        val innerR = 8.dp.toPx() + easeShock * half * 0.14f
                        val outerR = innerR + (18.dp.toPx() * ringAlpha)
                        val sp1 = Offset(colCenter.x + cos(angle) * innerR, colCenter.y + sin(angle) * innerR)
                        val sp2 = Offset(colCenter.x + cos(angle) * outerR, colCenter.y + sin(angle) * outerR)
                        drawLine(
                            color = when (i % 3) {
                                0 -> NeonCyan.copy(alpha = ringAlpha)
                                1 -> NeonMagenta.copy(alpha = ringAlpha)
                                else -> Color.White.copy(alpha = ringAlpha)
                            },
                            start = sp1,
                            end = sp2,
                            strokeWidth = 2.8.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // B. Attached Cluster Flying Smoothly Toward the Collector's Score Badge!
                val flyT = ((p - 0.16f) / 0.82f).coerceIn(0f, 1f)
                val easedFly = FastOutSlowInEasing.transform(flyT)
                val destOffset = Offset(
                    x = center.x + collectorTargetNormX * half,
                    y = center.y - half * 1.18f
                )
                val ctrlOffset = Offset(
                    x = (colCenter.x + destOffset.x) * 0.5f + (colCenter.x - center.x) * 0.18f,
                    y = minOf(colCenter.y, destOffset.y) - 18.dp.toPx()
                )
                val inv = 1f - easedFly
                val clusterPos = Offset(
                    x = inv * inv * colCenter.x + 2f * inv * easedFly * ctrlOffset.x + easedFly * easedFly * destOffset.x,
                    y = inv * inv * colCenter.y + 2f * inv * easedFly * ctrlOffset.y + easedFly * easedFly * destOffset.y
                )
                val clusterScale = (1.12f - easedFly * 0.50f).coerceIn(0.45f, 1.15f)
                val clusterAlpha = if (p > 0.86f) ((1f - p) / 0.14f).coerceIn(0f, 1f) else 1f

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            NeonAmber.copy(alpha = 0.62f * clusterAlpha),
                            NeonMagenta.copy(alpha = 0.30f * clusterAlpha),
                            Color.Transparent
                        ),
                        center = clusterPos,
                        radius = 48.dp.toPx() * clusterScale
                    ),
                    radius = 48.dp.toPx() * clusterScale,
                    center = clusterPos
                )

                activeReward.collectedStones.forEach { stone ->
                    val relX = (stone.x - activeReward.collisionX) * half * (0.65f * clusterScale)
                    val relY = (stone.y - activeReward.collisionY) * half * (0.65f * clusterScale)
                    drawFluorescentInfinityStone(
                        center = Offset(clusterPos.x + relX, clusterPos.y + relY),
                        radiusPx = stone.type.stoneRadiusNorm * half * clusterScale,
                        type = stone.type,
                        isSnapped = p < 0.30f,
                        isGhost = false,
                        tugGlow = 0.9f,
                        fieldPulse = fieldPulse,
                        alphaOverride = clusterAlpha
                    )
                }
            }
        }

        // Floating +Points Reward Pop-Up synced for every connected phone!
        if (activeReward != null) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val p = snapAnimProgress.coerceIn(0f, 1f)
                val popScale = when {
                    p < 0.18f -> 0.5f + (p / 0.18f) * 0.68f
                    p < 0.34f -> 1.18f - ((p - 0.18f) / 0.16f) * 0.18f
                    else -> 1f
                }
                val popAlpha = when {
                    p < 0.08f -> p / 0.08f
                    p > 0.78f -> ((1f - p) / 0.22f).coerceIn(0f, 1f)
                    else -> 1f
                }
                val normX = ((activeReward.collisionX + 1f) * 0.5f).coerceIn(0.18f, 0.78f)
                val normY = ((activeReward.collisionY + 1f) * 0.5f).coerceIn(0.22f, 0.78f)
                val floatLiftFraction = FastOutSlowInEasing.transform(p) * 0.24f

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .graphicsLayer {
                            translationX = (normX * maxWidth.toPx()) - 48.dp.toPx()
                            translationY = ((normY - floatLiftFraction).coerceAtLeast(0.04f) * maxHeight.toPx()) - 24.dp.toPx()
                            scaleX = popScale
                            scaleY = popScale
                            alpha = popAlpha
                        }
                        .claymorphic(
                            cornerRadius = 20.dp,
                            surfaceColor = if (activeReward.pointsEarned >= 100) NeonMagenta else ClayHoney,
                            elevation = 10.dp,
                            ledgeDepth = 3.5.dp
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text3D(
                        text = "+${activeReward.pointsEarned} pts!",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        ),
                        textColor = Color.White,
                        depthDp = 1.4.dp
                    )
                }
            }
        }

        // Live remote aiming pill
        if (remoteAimingName != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
                    .clip(CircleShape)
                    .background(NeonMagenta.copy(alpha = 0.90f))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text3D(
                    text = "$remoteAimingName is aiming…",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    textColor = Color.White,
                    depthDp = 0.6.dp
                )
            }
        }

        // Empty-board friendly prompt
        if (stones.isEmpty() && aimPointNorm == null && activeReward == null) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ArenaTraySurface.copy(alpha = 0.88f))
                    .border(1.dp, NeonCyan.copy(alpha = 0.40f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text3D(
                    text = waitingLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    textColor = Color.White,
                    depthDp = 0.dp
                )
            }
        }
    }
}

/**
 * Renders neon fluorescent power-scaled magnetic field auras around placed Infinity Stones:
 * - Normal (#00F0FF): subtle electric cyan halo ring
 * - Silver (#39FF14): glowing fluorescent lime energy field
 * - Golden (#FFBE0B): radiant double solar-amber pulse rings
 * - Diamond (#FF007F / #B5179E): intense pulsing neon magenta-violet aura + orbiting plasma sparks
 */
private fun DrawScope.drawTierMagneticAura(
    center: Offset,
    type: MagnetStoneType,
    halfPx: Float,
    fieldPulse: Float,
    energySpin: Float,
    tugIntensity: Float,
    reducedMotion: Boolean
) {
    val fieldPx = type.fieldRadiusNorm * halfPx * (if (type == MagnetStoneType.DIAMOND) fieldPulse else 1f)
    val tugBoost = tugIntensity * 0.16f

    when (type) {
        MagnetStoneType.NORMAL -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(type.auraColor.copy(alpha = 0.14f + tugBoost * 0.6f), Color.Transparent),
                    center = center,
                    radius = fieldPx
                ),
                radius = fieldPx,
                center = center
            )
            drawCircle(
                color = type.auraColor.copy(alpha = 0.28f + tugBoost),
                radius = fieldPx * 0.86f,
                center = center,
                style = Stroke(
                    width = 1.1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f))
                )
            )
        }
        MagnetStoneType.SILVER -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(type.auraColor.copy(alpha = 0.20f + tugBoost), Color.Transparent),
                    center = center,
                    radius = fieldPx
                ),
                radius = fieldPx,
                center = center
            )
            drawCircle(
                color = type.auraColor.copy(alpha = 0.44f + tugBoost),
                radius = fieldPx * 0.84f,
                center = center,
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f))
                )
            )
        }
        MagnetStoneType.GOLDEN -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        type.primaryColor.copy(alpha = 0.26f + tugBoost),
                        type.auraColor.copy(alpha = 0.12f + tugBoost * 0.5f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = fieldPx
                ),
                radius = fieldPx,
                center = center
            )
            drawCircle(
                color = type.primaryColor.copy(alpha = 0.54f + tugBoost),
                radius = fieldPx * 0.84f * fieldPulse,
                center = center,
                style = Stroke(
                    width = 1.8.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(11f, 6f))
                )
            )
            drawCircle(
                color = type.highlightColor.copy(alpha = 0.40f),
                radius = fieldPx * 0.48f,
                center = center,
                style = Stroke(width = 1.1.dp.toPx())
            )
        }
        MagnetStoneType.DIAMOND -> {
            // Intense pulsing Neon Magenta / Violet energy field + orbiting plasma sparks!
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        type.primaryColor.copy(alpha = 0.34f + tugBoost),
                        type.deepColor.copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = fieldPx
                ),
                radius = fieldPx,
                center = center
            )
            drawCircle(
                color = type.primaryColor.copy(alpha = 0.72f + tugBoost),
                radius = fieldPx * 0.88f,
                center = center,
                style = Stroke(
                    width = 2.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f))
                )
            )
            drawCircle(
                color = type.highlightColor.copy(alpha = 0.55f),
                radius = fieldPx * 0.54f * (2f - fieldPulse),
                center = center,
                style = Stroke(width = 1.4.dp.toPx())
            )
            if (!reducedMotion) {
                val sparkOrbit = fieldPx * 0.74f
                for (i in 0 until 6) {
                    val a = energySpin + (i * (2f * PI.toFloat()) / 6f)
                    val px = center.x + cos(a) * sparkOrbit
                    val py = center.y + sin(a) * sparkOrbit
                    drawCircle(
                        color = type.primaryColor.copy(alpha = 0.45f),
                        radius = 5.dp.toPx(),
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = if (i % 2 == 0) Color.White.copy(alpha = 0.92f) else type.highlightColor,
                        radius = 2.4.dp.toPx(),
                        center = Offset(px, py)
                    )
                }
            }
        }
    }
}

/**
 * Renders vibrant glowing fluorescent Infinity Stones with outer neon bloom halos,
 * faceted crystalline geometry, luminous inner cores, and crisp white specular glints!
 */
private fun DrawScope.drawFluorescentInfinityStone(
    center: Offset,
    radiusPx: Float,
    type: MagnetStoneType,
    isSnapped: Boolean,
    isGhost: Boolean,
    tugGlow: Float = 0f,
    fieldPulse: Float = 1f,
    alphaOverride: Float? = null
) {
    val alpha = alphaOverride ?: if (isGhost) 0.82f else 1f
    val bloomMult = when (type) {
        MagnetStoneType.DIAMOND -> 2.35f * fieldPulse
        MagnetStoneType.GOLDEN -> 2.05f
        MagnetStoneType.SILVER -> 1.85f
        MagnetStoneType.NORMAL -> 1.72f
    } + tugGlow * 0.35f

    // 1. Vibrant Outer Fluorescent Neon Bloom Halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                type.primaryColor.copy(alpha = (0.58f + tugGlow * 0.25f) * alpha),
                type.deepColor.copy(alpha = 0.26f * alpha),
                Color.Transparent
            ),
            center = center,
            radius = radiusPx * bloomMult
        ),
        radius = radiusPx * bloomMult,
        center = center
    )

    if (type == MagnetStoneType.DIAMOND) {
        // Ultra-bright faceted Neon Magenta / Violet Diamond Crystal!
        val outer = Path().apply {
            moveTo(center.x, center.y - radiusPx * 1.18f)
            lineTo(center.x + radiusPx * 1.06f, center.y)
            lineTo(center.x, center.y + radiusPx * 1.18f)
            lineTo(center.x - radiusPx * 1.06f, center.y)
            close()
        }
        val innerCrown = Path().apply {
            moveTo(center.x, center.y - radiusPx * 0.62f)
            lineTo(center.x + radiusPx * 0.56f, center.y)
            lineTo(center.x, center.y + radiusPx * 0.62f)
            lineTo(center.x - radiusPx * 0.56f, center.y)
            close()
        }

        drawPath(
            path = outer,
            brush = Brush.radialGradient(
                colors = listOf(Color.White, type.highlightColor, type.primaryColor, type.deepColor),
                center = Offset(center.x - radiusPx * 0.22f, center.y - radiusPx * 0.25f),
                radius = radiusPx * 1.55f
            ),
            alpha = alpha
        )
        // Faceted crystal lines connecting outer vertices to inner crown
        val facetAlpha = 0.68f * alpha
        drawPath(
            path = innerCrown,
            color = Color.White.copy(alpha = facetAlpha),
            style = Stroke(width = 1.2.dp.toPx())
        )
        drawLine(
            color = Color.White.copy(alpha = facetAlpha),
            start = Offset(center.x, center.y - radiusPx * 1.18f),
            end = Offset(center.x, center.y - radiusPx * 0.62f),
            strokeWidth = 1.1.dp.toPx()
        )
        drawLine(
            color = Color.White.copy(alpha = facetAlpha),
            start = Offset(center.x + radiusPx * 1.06f, center.y),
            end = Offset(center.x + radiusPx * 0.56f, center.y),
            strokeWidth = 1.1.dp.toPx()
        )
        drawLine(
            color = Color.White.copy(alpha = facetAlpha),
            start = Offset(center.x, center.y + radiusPx * 1.18f),
            end = Offset(center.x, center.y + radiusPx * 0.62f),
            strokeWidth = 1.1.dp.toPx()
        )
        drawLine(
            color = Color.White.copy(alpha = facetAlpha),
            start = Offset(center.x - radiusPx * 1.06f, center.y),
            end = Offset(center.x - radiusPx * 0.56f, center.y),
            strokeWidth = 1.1.dp.toPx()
        )
        // Crisp luminous crystal rim
        drawPath(
            path = outer,
            color = if (isSnapped) NeonAmber else Color.White.copy(alpha = 0.96f * alpha),
            style = Stroke(width = if (isSnapped) 2.8.dp.toPx() else 1.8.dp.toPx())
        )
        // 4-point star glint highlight
        val glintX = center.x - radiusPx * 0.20f
        val glintY = center.y - radiusPx * 0.26f
        val glintLen = radiusPx * 0.36f
        drawLine(
            color = Color.White.copy(alpha = 0.96f * alpha),
            start = Offset(glintX - glintLen, glintY),
            end = Offset(glintX + glintLen, glintY),
            strokeWidth = 1.7.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color.White.copy(alpha = 0.96f * alpha),
            start = Offset(glintX, glintY - glintLen),
            end = Offset(glintX, glintY + glintLen),
            strokeWidth = 1.7.dp.toPx(),
            cap = StrokeCap.Round
        )
    } else {
        // Brilliant-cut octagonal fluorescent gemstone for Normal (Cyan), Silver (Lime), Golden (Solar Amber)
        val sides = 8
        val gemPath = Path().apply {
            for (i in 0 until sides) {
                val angle = (i.toFloat() / sides) * 2f * PI.toFloat() - (PI.toFloat() / 8f)
                val x = center.x + cos(angle) * radiusPx
                val y = center.y + sin(angle) * radiusPx
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        val innerFacetPath = Path().apply {
            for (i in 0 until sides) {
                val angle = (i.toFloat() / sides) * 2f * PI.toFloat() - (PI.toFloat() / 8f)
                val x = center.x + cos(angle) * (radiusPx * 0.56f)
                val y = center.y + sin(angle) * (radiusPx * 0.56f)
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }

        drawPath(
            path = gemPath,
            brush = Brush.radialGradient(
                colors = listOf(Color.White, type.highlightColor, type.primaryColor, type.deepColor),
                center = Offset(center.x - radiusPx * 0.28f, center.y - radiusPx * 0.28f),
                radius = radiusPx * 1.48f
            ),
            alpha = alpha
        )
        // Inner luminous table facet
        drawPath(
            path = innerFacetPath,
            color = Color.White.copy(alpha = 0.42f * alpha),
            style = Stroke(width = 1.dp.toPx())
        )
        // Neon crisp outer gem border
        drawPath(
            path = gemPath,
            color = if (isSnapped) Color.White else type.highlightColor.copy(alpha = 0.92f * alpha),
            style = Stroke(width = if (isSnapped) 2.8.dp.toPx() else 1.5.dp.toPx())
        )
        // Specular jewel highlight dot
        drawCircle(
            color = Color.White.copy(alpha = 0.90f * alpha),
            radius = radiusPx * 0.23f,
            center = Offset(center.x - radiusPx * 0.28f, center.y - radiusPx * 0.28f)
        )
    }
}

@Composable
private fun SnapRopePlayerScoreCard(
    player: SnapRopePlayer,
    profile: UserProfileEntity?,
    isCurrent: Boolean,
    isWinner: Boolean,
    isCelebrating: Boolean,
    reducedMotion: Boolean,
    clayColor: Color,
    compact: Boolean = false,
    labelOverride: String? = null,
    modifier: Modifier = Modifier
) {
    val playerKey = if (player.isHolyMoly) "holy_moly" else player.member.name.lowercase()
    val animatedScore by animateIntAsState(
        targetValue = player.score,
        animationSpec = tween(durationMillis = if (reducedMotion) 120 else 650, easing = FastOutSlowInEasing),
        label = "snap_score_counter_$playerKey"
    )
    val scale by animateFloatAsState(
        targetValue = when {
            isCelebrating && !reducedMotion -> 1.08f
            isCurrent || isWinner -> 1.03f
            else -> 0.97f
        },
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "snap_player_scale_$playerKey"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .claymorphic(
                cornerRadius = 18.dp,
                surfaceColor = clayColor,
                elevation = if (isCurrent || isWinner || isCelebrating) 10.dp else 5.dp,
                shadowTint = ClayTealShadow,
                ledgeDepth = 3.dp
            )
            .then(
                if (isCurrent || isWinner || isCelebrating) {
                    Modifier.border(
                        width = if (isCelebrating) 2.6.dp else 2.dp,
                        color = if (isCelebrating) Color.White else ClayHoneyLight,
                        shape = RoundedCornerShape(18.dp)
                    )
                } else Modifier
            )
            .padding(horizontal = if (compact) 5.dp else 7.dp, vertical = 6.dp)
            .testTag("snap_rope_score_$playerKey")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
        ) {
            if (player.isHolyMoly) {
                Image(
                    painter = painterResource(id = R.drawable.img_holy_moly_play_costume_1797011666136),
                    contentDescription = "Holy Moly in Play Costume",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(if (compact) 24.dp else 28.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, ClayHoneyLight, CircleShape)
                )
            } else {
                FamilyMemberAvatar(
                    member = player.member,
                    customPhotoUri = profile?.customPhotoUri,
                    size = if (compact) 24.dp else 28.dp,
                    showBadge = false
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text3D(
                    text = labelOverride ?: player.shortLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (compact) 9.5.sp else 11.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    depthDp = 0.7.dp
                )
                Text3D(
                    text = "$animatedScore pts",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = if (compact) 11.5.sp else 13.5.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    textColor = ClayVanillaLight,
                    maxLines = 1,
                    depthDp = 0.9.dp
                )
            }
        }
    }
}

@Composable
private fun StonePouchTile(
    stoneType: MagnetStoneType,
    remaining: Int,
    selected: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.05f else 0.97f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 460f),
        label = "stone_pouch_${stoneType.name}"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (remaining > 0) 1f else 0.35f
            }
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (selected) stoneType.primaryColor.copy(alpha = 0.22f) else ArenaTrayTileBg
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) stoneType.primaryColor else stoneType.primaryColor.copy(alpha = 0.34f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 7.dp)
            .testTag("snap_rope_stone_${stoneType.name.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            // Glowing Neon Gem Thumbnail
            Box(
                modifier = Modifier.size(34.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawFluorescentInfinityStone(
                        center = Offset(size.width / 2f, size.height / 2f),
                        radiusPx = size.minDimension * 0.34f,
                        type = stoneType,
                        isSnapped = selected,
                        isGhost = false,
                        tugGlow = if (selected) 0.5f else 0f
                    )
                }
            }
            Text3D(
                text = stoneType.shortName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.5.sp
                ),
                textColor = if (selected) Color.White else stoneType.highlightColor,
                maxLines = 1,
                depthDp = 0.4.dp
            )
            Text3D(
                text = "${stoneType.points}pt • ×$remaining",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp
                ),
                textColor = Color(0xFFCBD5E1),
                maxLines = 1,
                depthDp = 0.dp
            )
        }
    }
}
