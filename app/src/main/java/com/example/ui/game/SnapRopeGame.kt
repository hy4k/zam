package com.example.ui.game

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserProfileEntity
import com.example.data.model.FamilyMemberId
import com.example.ui.components.ClayActionButton
import com.example.ui.components.ClayTextOnLight
import com.example.ui.components.FamilyMemberAvatar
import com.example.ui.components.Text3D
import com.example.ui.theme.ClayAqua
import com.example.ui.theme.ClayAquaDeep
import com.example.ui.theme.ClayCoral
import com.example.ui.theme.ClayCoralDeep
import com.example.ui.theme.ClayDeepTealInk
import com.example.ui.theme.ClayHoney
import com.example.ui.theme.ClayHoneyDeep
import com.example.ui.theme.ClayHoneyLight
import com.example.ui.theme.ClayMutedInk
import com.example.ui.theme.ClayPeach
import com.example.ui.theme.ClaySage
import com.example.ui.theme.ClaySageDeep
import com.example.ui.theme.ClayTealShadow
import com.example.ui.theme.ClayTextCream
import com.example.ui.theme.ClayVanilla
import com.example.ui.theme.ClayVanillaLight
import com.example.ui.theme.VibrantViolet
import com.example.ui.theme.VibrantVioletDeep
import com.example.ui.theme.claymorphic
import com.example.ui.theme.liquidGlass
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 3rd Play Menu Game: "SNAP ROPE! — The Magnetic Treasure Ring"
 * Interactive 2–3 player magnetic tabletop game with braided rope loop boundary,
 * 4 magnetic stone tiers (1 / 5 / 10 / 100 pts), live magnetic pull physics,
 * Lucky Magnet Shield catch-up mechanic, and built-in kid-friendly Rulebook!
 */
@Composable
fun SnapRopeGame(
    profiles: List<UserProfileEntity>,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var showRulebook by remember { mutableStateOf(false) }
    var activeMembers by remember {
        mutableStateOf(listOf(FamilyMemberId.ZAYN, FamilyMemberId.MAFITHA, FamilyMemberId.MITHUN))
    }
    var state by remember { mutableStateOf(SnapRopeGameState(players = buildPlayersForMembers(activeMembers))) }
    var aimPointNorm by remember { mutableStateOf<Offset?>(null) }

    fun resetGame(members: List<FamilyMemberId> = activeMembers) {
        val freshPlayers = buildPlayersForMembers(members)
        aimPointNorm = null
        state = SnapRopeGameState(
            players = freshPlayers,
            activePlayerIndex = 0,
            selectedStoneType = MagnetStoneType.NORMAL,
            useShieldThisTurn = false,
            boardStones = emptyList(),
            nextStoneId = 1,
            phase = SnapRopeTurnPhase.AIMING,
            lastEventBanner = "${freshPlayers.first().member.displayName} starts! Pick a stone & drop inside the rope.",
            lastEventPositive = true,
            snappedStoneIds = emptySet(),
            turnNumber = 1,
            winnerMember = null
        )
    }

    fun dropStoneAt(normX: Float, normY: Float) {
        if (state.phase != SnapRopeTurnPhase.AIMING) return
        val player = state.currentPlayer
        val stoneType = state.selectedStoneType
        val count = player.pouch[stoneType] ?: 0
        if (count <= 0) return

        val (cx, cy) = clampInsideRope(normX, normY, stoneType.stoneRadiusNorm)
        val shieldUsed = state.useShieldThisTurn && player.hasMagnetShield
        val newStone = PlacedMagnetStone(
            id = state.nextStoneId,
            type = stoneType,
            owner = player.member,
            x = cx,
            y = cy,
            shieldFactor = if (shieldUsed) 0.52f else 1f
        )

        val updatedPouch = player.pouch.toMutableMap().apply {
            put(stoneType, (count - 1).coerceAtLeast(0))
        }
        val updatedPlayers = state.players.mapIndexed { idx, p ->
            if (idx == state.activePlayerIndex) {
                p.copy(
                    pouch = updatedPouch,
                    hasMagnetShield = if (shieldUsed) false else p.hasMagnetShield
                )
            } else p
        }

        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        ArcadeAudioEngine.playBoardTap(isPlayerX = stoneType != MagnetStoneType.NORMAL)
        aimPointNorm = null

        state = state.copy(
            players = updatedPlayers,
            boardStones = state.boardStones + newStone,
            nextStoneId = state.nextStoneId + 1,
            phase = SnapRopeTurnPhase.SIMULATING,
            lastEventBanner = if (shieldUsed) {
                "Shield active! Holding breath… 1… 2… 3…"
            } else {
                "Let go & freeze… 1… 2… 3…"
            },
            lastEventPositive = true,
            snappedStoneIds = emptySet()
        )
    }

    // 60fps Real-Time Magnetic Pull Simulation Loop when a stone is dropped!
    LaunchedEffect(state.phase, state.nextStoneId) {
        if (state.phase != SnapRopeTurnPhase.SIMULATING) return@LaunchedEffect

        var currentStones = state.boardStones
        var elapsedSec = 0f
        var lastFrameNs = 0L
        var snappedIds: Set<Int> = emptySet()

        while (elapsedSec < 1.35f) {
            val frameNs = withFrameNanos { it }
            val dt = if (lastFrameNs == 0L) 0.016f else ((frameNs - lastFrameNs) / 1_000_000_000f).coerceIn(0.008f, 0.032f)
            lastFrameNs = frameNs
            elapsedSec += dt

            val result = stepMagneticPhysics(currentStones, dt)
            currentStones = result.stones
            state = state.copy(boardStones = currentStones)

            if (result.snappedIds.isNotEmpty()) {
                snappedIds = result.snappedIds
                break
            }
            if (result.isSettled && elapsedSec > 0.36f) {
                break
            }
        }

        val currentIdx = state.activePlayerIndex
        val activePlayer = state.players[currentIdx]
        val droppedType = state.selectedStoneType

        if (snappedIds.isNotEmpty()) {
            // MAGNETIC SNAP! Show dramatic clump highlight, then scoop snapped stones + grant Catch-Up Shield!
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            ArcadeAudioEngine.playHazardBump()
            val snappedList = currentStones.filter { it.id in snappedIds }
            state = state.copy(
                boardStones = currentStones,
                snappedStoneIds = snappedIds,
                phase = SnapRopeTurnPhase.SNAP_FEEDBACK,
                lastEventBanner = "SNAP! ${activePlayer.member.displayName} scoops ${snappedList.size} stones & gets a Lucky Magnet Shield!",
                lastEventPositive = false
            )
            delay(if (reducedMotion) 450L else 1150L)

            val remainingBoard = currentStones.filterNot { it.id in snappedIds }
            val updatedPouch = activePlayer.pouch.toMutableMap()
            snappedList.forEach { scooped ->
                updatedPouch[scooped.type] = (updatedPouch[scooped.type] ?: 0) + 1
            }
            val updatedPlayers = state.players.mapIndexed { idx, p ->
                if (idx == currentIdx) {
                    p.copy(
                        pouch = updatedPouch,
                        hasMagnetShield = true, // Catch-up mechanic earned!
                        snapCount = p.snapCount + 1
                    )
                } else p
            }
            val nextIdx = (currentIdx + 1) % updatedPlayers.size
            val nextPlayer = updatedPlayers[nextIdx]
            state = state.copy(
                players = updatedPlayers,
                activePlayerIndex = nextIdx,
                selectedStoneType = firstAvailableStoneType(nextPlayer.pouch),
                useShieldThisTurn = false,
                boardStones = remainingBoard,
                snappedStoneIds = emptySet(),
                phase = SnapRopeTurnPhase.AIMING,
                turnNumber = state.turnNumber + 1,
                lastEventBanner = "${nextPlayer.member.displayName}'s turn! The ring is wider now."
            )
        } else {
            // SAFE PLACEMENT! Award stone points (+20 Empty-Pouch Bonus if out of stones!)
            val emptiedPouch = activePlayer.totalStonesLeft == 0
            val earnedPoints = droppedType.points + if (emptiedPouch) EMPTY_POUCH_BONUS else 0

            if (droppedType == MagnetStoneType.DIAMOND || emptiedPouch) {
                ArcadeAudioEngine.playSuperGem()
            } else {
                ArcadeAudioEngine.playStarCatch(combo = droppedType.ordinal + 1)
            }

            val updatedPlayers = state.players.mapIndexed { idx, p ->
                if (idx == currentIdx) p.copy(score = p.score + earnedPoints) else p
            }

            if (emptiedPouch) {
                ArcadeAudioEngine.playVictoryFanfare()
                val winner = updatedPlayers.maxByOrNull { it.score }?.member ?: activePlayer.member
                val topScore = updatedPlayers.maxOf { it.score }
                state = state.copy(
                    players = updatedPlayers,
                    boardStones = currentStones,
                    phase = SnapRopeTurnPhase.GAME_OVER,
                    winnerMember = winner,
                    useShieldThisTurn = false,
                    lastEventBanner = "${activePlayer.member.displayName} emptied their pouch (+$EMPTY_POUCH_BONUS)! ${winner.displayName} wins with $topScore pts!",
                    lastEventPositive = true
                )
            } else {
                val nextIdx = (currentIdx + 1) % updatedPlayers.size
                val nextPlayer = updatedPlayers[nextIdx]
                val celebratePrefix = if (droppedType == MagnetStoneType.DIAMOND) {
                    "WHOA! +100 DIAMOND by ${activePlayer.member.displayName}!"
                } else {
                    "Nice! +${droppedType.points} pts for ${activePlayer.member.displayName}!"
                }
                state = state.copy(
                    players = updatedPlayers,
                    activePlayerIndex = nextIdx,
                    selectedStoneType = firstAvailableStoneType(nextPlayer.pouch),
                    useShieldThisTurn = false,
                    boardStones = currentStones,
                    phase = SnapRopeTurnPhase.AIMING,
                    turnNumber = state.turnNumber + 1,
                    lastEventBanner = "$celebratePrefix Now ${nextPlayer.member.displayName}'s turn.",
                    lastEventPositive = true
                )
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Compact Sub-Header: 2–3 Player Selector + Play / Rulebook Switcher
        Row(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // 2–3 Player Toggle Chips (Mithun, Mafitha, Zayn Adam)
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf(FamilyMemberId.ZAYN, FamilyMemberId.MAFITHA, FamilyMemberId.MITHUN).forEach { member ->
                    val included = member in activeMembers
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(CircleShape)
                            .background(if (included) VibrantViolet else ClayVanillaLight)
                            .border(
                                width = 1.2.dp,
                                color = if (included) VibrantVioletDeep else ClayMutedInk.copy(alpha = 0.25f),
                                shape = CircleShape
                            )
                            .clickable {
                                val next = if (included) {
                                    if (activeMembers.size > 2) activeMembers - member else activeMembers
                                } else {
                                    activeMembers + member
                                }
                                if (next != activeMembers) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    activeMembers = next
                                    resetGame(next)
                                }
                            }
                            .padding(horizontal = 10.dp)
                            .testTag("snap_rope_player_toggle_${member.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (included) {
                            Text3D(
                                text = member.title,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                depthDp = 0.6.dp
                            )
                        } else {
                            ClayTextOnLight(
                                text = member.title,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                textColor = ClayMutedInk,
                                depthDp = 0.dp
                            )
                        }
                    }
                }
            }

            // Play vs Rulebook Pill
            Row(
                modifier = Modifier
                    .liquidGlass(
                        shape = RoundedCornerShape(20.dp),
                        surfaceAlpha = 0.90f,
                        tintColor = ClayVanillaLight,
                        cornerRadius = 20.dp
                    )
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                SnapSubModeChip(
                    label = "Play",
                    icon = Icons.Rounded.SportsEsports,
                    selected = !showRulebook,
                    activeColor = ClaySage,
                    testTag = "snap_rope_mode_play",
                    onClick = { showRulebook = false }
                )
                SnapSubModeChip(
                    label = "Rules",
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    selected = showRulebook,
                    activeColor = ClayHoney,
                    testTag = "snap_rope_mode_rules",
                    onClick = { showRulebook = true }
                )
            }
        }

        if (showRulebook) {
            SnapRopeRulebookView(
                onStartPlaying = { showRulebook = false },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
            return@Column
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Live 2–3 Player Scoreboard
            item {
                Row(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.players.forEachIndexed { idx, player ->
                        val isCurrent = idx == state.activePlayerIndex && state.phase != SnapRopeTurnPhase.GAME_OVER
                        val isWinner = state.winnerMember == player.member
                        val cardColor = when (player.member) {
                            FamilyMemberId.ZAYN -> ClayHoney
                            FamilyMemberId.MAFITHA -> ClayCoral
                            FamilyMemberId.MITHUN -> ClayAqua
                        }
                        SnapRopePlayerScoreCard(
                            player = player,
                            profile = profiles.firstOrNull { it.memberId == player.member.name },
                            isCurrent = isCurrent,
                            isWinner = isWinner,
                            clayColor = cardColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 2. Dynamic Turn / Snap / Victory Status Banner
            item {
                val bannerColor = when {
                    state.phase == SnapRopeTurnPhase.GAME_OVER -> ClayHoney
                    state.phase == SnapRopeTurnPhase.SNAP_FEEDBACK -> ClayCoral
                    state.useShieldThisTurn -> ClaySage
                    else -> VibrantViolet
                }
                Row(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .claymorphic(
                            cornerRadius = 22.dp,
                            surfaceColor = bannerColor,
                            elevation = 9.dp,
                            shadowTint = ClayTealShadow,
                            ledgeDepth = 4.dp
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("snap_rope_status_banner"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (state.phase == SnapRopeTurnPhase.GAME_OVER) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Winner",
                            tint = ClayTextCream,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    } else if (state.useShieldThisTurn) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Shield active",
                            tint = ClayTextCream,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text3D(
                        text = state.lastEventBanner,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        depthDp = 1.dp
                    )
                }
            }

            // 3. Braided Rope Loop Magnetic Tabletop Canvas
            item {
                val currentPlayer = state.currentPlayer
                val canInteract = state.phase == SnapRopeTurnPhase.AIMING &&
                    (currentPlayer.pouch[state.selectedStoneType] ?: 0) > 0

                SnapRopeArenaCanvas(
                    stones = state.boardStones,
                    aimPointNorm = aimPointNorm,
                    aimStoneType = state.selectedStoneType,
                    shieldActive = state.useShieldThisTurn && currentPlayer.hasMagnetShield,
                    canInteract = canInteract,
                    reducedMotion = reducedMotion,
                    onAimChange = { aimPointNorm = it },
                    onDropAt = { x, y -> dropStoneAt(x, y) },
                    modifier = Modifier
                        .widthIn(max = 360.dp)
                        .fillMaxWidth()
                )
            }

            // 4. Catch-Up Mechanic Bar: Lucky Magnet Shield (Appears whenever active player earned one!)
            if (state.phase == SnapRopeTurnPhase.AIMING && state.currentPlayer.hasMagnetShield) {
                item {
                    val shieldOn = state.useShieldThisTurn
                    val bgColor by animateColorAsState(
                        targetValue = if (shieldOn) ClaySage else ClayPeach,
                        animationSpec = tween(180),
                        label = "shield_bg"
                    )
                    Row(
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxWidth()
                            .claymorphic(
                                cornerRadius = 20.dp,
                                surfaceColor = bgColor,
                                elevation = 8.dp,
                                shadowTint = ClayTealShadow,
                                ledgeDepth = 3.5.dp
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                state = state.copy(useShieldThisTurn = !state.useShieldThisTurn)
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("snap_rope_shield_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Lucky Magnet Shield",
                            tint = if (shieldOn) ClayTextCream else ClaySageDeep,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            if (shieldOn) {
                                Text3D(
                                    text = "Lucky Magnet Shield ON! (Half Pull)",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    depthDp = 0.8.dp
                                )
                                Text3D(
                                    text = "Your stone's magnetic pull is halved for this drop!",
                                    style = MaterialTheme.typography.labelSmall,
                                    textColor = ClayVanillaLight,
                                    depthDp = 0.4.dp
                                )
                            } else {
                                ClayTextOnLight(
                                    text = "Tap to use Lucky Magnet Shield!",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    textColor = ClayDeepTealInk,
                                    depthDp = 0.4.dp
                                )
                                ClayTextOnLight(
                                    text = "Earned from your last SNAP — cuts magnetic pull in half!",
                                    style = MaterialTheme.typography.labelSmall,
                                    textColor = ClayMutedInk,
                                    depthDp = 0.dp
                                )
                            }
                        }
                    }
                }
            }

            // 5. Active Player's 4 Magnetic Stone Selector Pouch (1 / 5 / 10 / 100 pts)
            item {
                val activePlayer = state.currentPlayer
                Box(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .claymorphic(
                            cornerRadius = 26.dp,
                            surfaceColor = ClayVanilla,
                            elevation = 10.dp,
                            shadowTint = ClayTealShadow,
                            ledgeDepth = 4.5.dp
                        )
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ClayTextOnLight(
                                text = "${activePlayer.member.displayName}'s Stone Pouch",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                textColor = ClayDeepTealInk,
                                depthDp = 0.4.dp
                            )
                            ClayTextOnLight(
                                text = "Tap or drag inside the rope!",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                textColor = ClayMutedInk,
                                depthDp = 0.dp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MagnetStoneType.entries.forEach { stoneType ->
                                val remaining = activePlayer.pouch[stoneType] ?: 0
                                val isSelected = state.selectedStoneType == stoneType && remaining > 0
                                StonePouchTile(
                                    stoneType = stoneType,
                                    remaining = remaining,
                                    selected = isSelected,
                                    enabled = state.phase == SnapRopeTurnPhase.AIMING && remaining > 0,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        state = state.copy(selectedStoneType = stoneType)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 6. Controls: New Game + Rulebook Shortcut
            item {
                Row(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ClayActionButton(
                        text = if (state.phase == SnapRopeTurnPhase.GAME_OVER) "Play Again!" else "Restart Game",
                        containerColor = if (state.phase == SnapRopeTurnPhase.GAME_OVER) ClaySage else ClayCoral,
                        icon = Icons.Rounded.Refresh,
                        testTag = "snap_rope_restart_button",
                        minHeight = 50.dp,
                        modifier = Modifier.weight(1.25f),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            resetGame()
                        }
                    )
                    ClayActionButton(
                        text = "Rulebook",
                        containerColor = ClayHoney,
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        testTag = "snap_rope_open_rules_button",
                        minHeight = 50.dp,
                        modifier = Modifier.weight(0.95f),
                        onClick = { showRulebook = true }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun SnapRopeArenaCanvas(
    stones: List<PlacedMagnetStone>,
    aimPointNorm: Offset?,
    aimStoneType: MagnetStoneType,
    shieldActive: Boolean,
    canInteract: Boolean,
    reducedMotion: Boolean,
    onAimChange: (Offset?) -> Unit,
    onDropAt: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "magnet_pulse")
    val fieldPulse by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = if (reducedMotion) 1f else 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "magnet_field_pulse"
    )

    val previewLinks = remember(aimPointNorm, aimStoneType, shieldActive, stones) {
        if (aimPointNorm != null) {
            computePreviewTensionLinks(
                aimX = aimPointNorm.x,
                aimY = aimPointNorm.y,
                aimType = aimStoneType,
                shieldActive = shieldActive,
                boardStones = stones
            )
        } else {
            emptyList()
        }
    }

    val currentOnAimChange by rememberUpdatedState(onAimChange)
    val currentOnDropAt by rememberUpdatedState(onDropAt)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .claymorphic(
                cornerRadius = 34.dp,
                surfaceColor = ClayPeach,
                elevation = 16.dp,
                shadowTint = ClayTealShadow,
                ledgeDepth = 7.dp
            )
            .padding(14.dp)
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
                            val (cx, cy) = clampInsideRope(nx, ny, aimStoneType.stoneRadiusNorm)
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
                            val (cx, cy) = clampInsideRope(nx, ny, aimStoneType.stoneRadiusNorm)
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
            val ropeRadiusPx = half * ROPE_RADIUS_NORM

            // 1. Soft sunlit tabletop felt mat inside the rope loop
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFFCF7), Color(0xFFF3F8FC), Color(0xFFE5F0F9)),
                    center = center,
                    radius = ropeRadiusPx
                ),
                radius = ropeRadiusPx,
                center = center
            )

            // Subtle concentric ring guide lines for kid-friendly spatial awareness
            drawCircle(
                color = ClayAqua.copy(alpha = 0.12f),
                radius = ropeRadiusPx * 0.62f,
                center = center,
                style = Stroke(
                    width = 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                )
            )
            drawCircle(
                color = ClayAqua.copy(alpha = 0.12f),
                radius = ropeRadiusPx * 0.30f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            // 2. Braided Hemp Rope Loop Boundary!
            val ropeStrokePx = 9.dp.toPx()
            // Soft cast shadow beneath rope
            drawCircle(
                color = ClayTealShadow.copy(alpha = 0.22f),
                radius = ropeRadiusPx,
                center = Offset(center.x, center.y + 3.dp.toPx()),
                style = Stroke(width = ropeStrokePx)
            )
            // Base warm rope ring
            drawCircle(
                color = Color(0xFFD69A4B),
                radius = ropeRadiusPx,
                center = center,
                style = Stroke(width = ropeStrokePx)
            )
            // Twisting braided rope segments around the loop
            val braidCount = 36
            for (i in 0 until braidCount) {
                val angle = (i.toFloat() / braidCount) * 2f * PI.toFloat()
                val nextAngle = ((i + 0.55f) / braidCount) * 2f * PI.toFloat()
                val p1 = Offset(
                    center.x + cos(angle) * (ropeRadiusPx - 2.dp.toPx()),
                    center.y + sin(angle) * (ropeRadiusPx - 2.dp.toPx())
                )
                val p2 = Offset(
                    center.x + cos(nextAngle) * (ropeRadiusPx + 2.dp.toPx()),
                    center.y + sin(nextAngle) * (ropeRadiusPx + 2.dp.toPx())
                )
                drawLine(
                    color = if (i % 2 == 0) Color(0xFFFFE0A3) else Color(0xFF9E6624),
                    start = p1,
                    end = p2,
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // 3. Draw magnetic field auras for placed stones
            stones.forEach { stone ->
                val sx = center.x + stone.x * half
                val sy = center.y + stone.y * half
                val fieldPx = stone.type.fieldRadiusNorm * stone.shieldFactor * half * fieldPulse
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            stone.type.auraColor.copy(alpha = if (stone.isSnapped) 0.38f else 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(sx, sy),
                        radius = fieldPx
                    ),
                    radius = fieldPx,
                    center = Offset(sx, sy)
                )
                drawCircle(
                    color = if (stone.isSnapped) {
                        ClayCoral.copy(alpha = 0.72f)
                    } else {
                        stone.type.auraColor.copy(alpha = 0.28f)
                    },
                    radius = fieldPx * 0.72f,
                    center = Offset(sx, sy),
                    style = Stroke(
                        width = if (stone.isSnapped) 2.4.dp.toPx() else 1.2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                    )
                )
            }

            // 4. Live magnetic tension warning lines when aiming!
            if (aimPointNorm != null) {
                val ax = center.x + aimPointNorm.x * half
                val ay = center.y + aimPointNorm.y * half
                val aimShieldFactor = if (shieldActive) 0.52f else 1f
                val aimFieldPx = aimStoneType.fieldRadiusNorm * aimShieldFactor * half

                // Aim magnetic pull ring
                val dangerMax = previewLinks.maxOfOrNull { it.intensity } ?: 0f
                val ringColor = when {
                    dangerMax > 0.65f -> ClayCoral
                    dangerMax > 0.30f -> ClayHoney
                    shieldActive -> ClaySage
                    else -> aimStoneType.auraColor
                }
                drawCircle(
                    color = ringColor.copy(alpha = 0.15f),
                    radius = aimFieldPx,
                    center = Offset(ax, ay)
                )
                drawCircle(
                    color = ringColor.copy(alpha = 0.75f),
                    radius = aimFieldPx,
                    center = Offset(ax, ay),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                    )
                )

                // Magnetic pull tether lines to nearby stones
                previewLinks.forEach { link ->
                    val target = stones.firstOrNull { it.id == link.targetStoneId } ?: return@forEach
                    val tx = center.x + target.x * half
                    val ty = center.y + target.y * half
                    val lineTint = if (link.intensity > 0.60f) ClayCoral else ClayHoney
                    drawLine(
                        color = lineTint.copy(alpha = 0.35f + link.intensity * 0.6f),
                        start = Offset(ax, ay),
                        end = Offset(tx, ty),
                        strokeWidth = (1.8f + link.intensity * 3.2f).dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f))
                    )
                }

                // Ghost preview stone at finger tip
                drawMagneticStone(
                    center = Offset(ax, ay),
                    radiusPx = aimStoneType.stoneRadiusNorm * half,
                    type = aimStoneType,
                    isSnapped = dangerMax > 0.72f,
                    isGhost = true
                )
            }

            // 5. Render all placed 3D magnetic stones on the felt mat
            stones.forEach { stone ->
                val sx = center.x + stone.x * half
                val sy = center.y + stone.y * half
                drawMagneticStone(
                    center = Offset(sx, sy),
                    radiusPx = stone.type.stoneRadiusNorm * half,
                    type = stone.type,
                    isSnapped = stone.isSnapped,
                    isGhost = false
                )
            }
        }

        // Empty-board friendly hint for first turn
        if (stones.isEmpty() && aimPointNorm == null) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ClayVanillaLight.copy(alpha = 0.88f))
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                ClayTextOnLight(
                    text = "Tap or drag inside the rope!",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    textColor = ClayDeepTealInk,
                    depthDp = 0.dp
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMagneticStone(
    center: Offset,
    radiusPx: Float,
    type: MagnetStoneType,
    isSnapped: Boolean,
    isGhost: Boolean
) {
    val alpha = if (isGhost) 0.78f else 1f

    // Cast shadow
    drawCircle(
        color = ClayTealShadow.copy(alpha = 0.30f * alpha),
        radius = radiusPx,
        center = Offset(center.x, center.y + 3.dp.toPx())
    )

    if (type == MagnetStoneType.DIAMOND) {
        // Faceted crystalline Diamond gem silhouette!
        val path = Path().apply {
            moveTo(center.x, center.y - radiusPx * 1.08f)
            lineTo(center.x + radiusPx * 1.02f, center.y)
            lineTo(center.x, center.y + radiusPx * 1.08f)
            lineTo(center.x - radiusPx * 1.02f, center.y)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.radialGradient(
                colors = listOf(type.highlightColor, type.primaryColor, type.deepColor),
                center = Offset(center.x - radiusPx * 0.25f, center.y - radiusPx * 0.25f),
                radius = radiusPx * 1.5f
            ),
            alpha = alpha
        )
        drawPath(
            path = path,
            color = if (isSnapped) ClayCoral else Color.White.copy(alpha = 0.90f * alpha),
            style = Stroke(width = if (isSnapped) 2.8.dp.toPx() else 1.8.dp.toPx())
        )
        // Sparkling inner facet highlight
        drawCircle(
            color = Color.White.copy(alpha = 0.85f * alpha),
            radius = radiusPx * 0.22f,
            center = Offset(center.x - radiusPx * 0.18f, center.y - radiusPx * 0.22f)
        )
    } else {
        // Smooth polished 3D clay-metal magnetic orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(type.highlightColor, type.primaryColor, type.deepColor),
                center = Offset(center.x - radiusPx * 0.3f, center.y - radiusPx * 0.3f),
                radius = radiusPx * 1.45f
            ),
            radius = radiusPx,
            center = center,
            alpha = alpha
        )
        drawCircle(
            color = if (isSnapped) ClayCoral else Color.White.copy(alpha = 0.78f * alpha),
            radius = radiusPx - 0.8.dp.toPx(),
            center = center,
            style = Stroke(width = if (isSnapped) 2.8.dp.toPx() else 1.4.dp.toPx())
        )
        // Specular gloss dot
        drawCircle(
            color = Color.White.copy(alpha = 0.72f * alpha),
            radius = radiusPx * 0.24f,
            center = Offset(center.x - radiusPx * 0.30f, center.y - radiusPx * 0.30f)
        )
    }
}

@Composable
private fun SnapRopePlayerScoreCard(
    player: SnapRopePlayer,
    profile: UserProfileEntity?,
    isCurrent: Boolean,
    isWinner: Boolean,
    clayColor: Color,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isCurrent || isWinner) 1.03f else 0.97f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
        label = "snap_player_scale_${player.member.name}"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .claymorphic(
                cornerRadius = 20.dp,
                surfaceColor = clayColor,
                elevation = if (isCurrent || isWinner) 10.dp else 5.dp,
                shadowTint = ClayTealShadow,
                ledgeDepth = 3.5.dp
            )
            .then(
                if (isCurrent || isWinner) {
                    Modifier.border(2.2.dp, ClayHoneyLight, RoundedCornerShape(20.dp))
                } else Modifier
            )
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .testTag("snap_rope_score_${player.member.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                FamilyMemberAvatar(
                    member = player.member,
                    customPhotoUri = profile?.customPhotoUri,
                    size = 28.dp,
                    showBadge = false
                )
                Text3D(
                    text = player.member.title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    depthDp = 0.8.dp
                )
                if (player.hasMagnetShield) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = "Has Lucky Magnet Shield",
                        tint = ClayVanillaLight,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Text3D(
                text = "${player.score} pts",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                ),
                textColor = ClayVanillaLight,
                depthDp = 1.dp
            )
            Text3D(
                text = "${player.totalStonesLeft} left",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                textColor = ClayVanillaLight.copy(alpha = 0.90f),
                depthDp = 0.5.dp
            )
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
                alpha = if (remaining > 0) 1f else 0.42f
            }
            .claymorphic(
                cornerRadius = 18.dp,
                surfaceColor = if (selected) stoneType.primaryColor else ClayVanillaLight,
                elevation = if (selected) 9.dp else 4.dp,
                shadowTint = ClayTealShadow,
                ledgeDepth = if (selected) 3.5.dp else 2.dp
            )
            .then(
                if (selected) {
                    Modifier.border(2.dp, Color.White, RoundedCornerShape(18.dp))
                } else Modifier
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp)
            .testTag("snap_rope_stone_${stoneType.name.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(stoneType.highlightColor, stoneType.primaryColor, stoneType.deepColor)
                        )
                    )
                    .border(1.4.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (stoneType == MagnetStoneType.DIAMOND) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                } else {
                    Text3D(
                        text = "${stoneType.points}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp
                        ),
                        depthDp = 0.5.dp
                    )
                }
            }
            if (selected) {
                Text3D(
                    text = stoneType.shortName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp
                    ),
                    maxLines = 1,
                    depthDp = 0.7.dp
                )
                Text3D(
                    text = "${stoneType.points}pt • ×$remaining",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp
                    ),
                    textColor = ClayVanillaLight,
                    maxLines = 1,
                    depthDp = 0.5.dp
                )
            } else {
                ClayTextOnLight(
                    text = stoneType.shortName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp
                    ),
                    textColor = ClayDeepTealInk,
                    maxLines = 1,
                    depthDp = 0.dp
                )
                ClayTextOnLight(
                    text = "${stoneType.points}pt • ×$remaining",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp
                    ),
                    textColor = ClayMutedInk,
                    maxLines = 1,
                    depthDp = 0.dp
                )
            }
        }
    }
}

@Composable
private fun SnapSubModeChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    activeColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(32.dp)
            .clip(CircleShape)
            .background(if (selected) activeColor else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) ClayTextCream else ClayMutedInk,
                modifier = Modifier.size(14.dp)
            )
            if (selected) {
                Text3D(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    depthDp = 0.6.dp
                )
            } else {
                ClayTextOnLight(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    textColor = ClayMutedInk,
                    depthDp = 0.dp
                )
            }
        }
    }
}
