package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.ai.AdamMagicUiState
import com.example.ai.MagicGiftReward
import com.example.data.local.UserProfileEntity
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyUnit
import com.example.data.model.HolyMolyLiveUiState
import com.example.data.model.HolyMolyVoiceStatus
import com.example.data.model.LivePlayHubState
import com.example.data.model.MemberPresenceStatus
import com.example.data.model.PlayTabGame
import com.example.data.model.SkyCatchLiveState
import com.example.data.model.SnapRopeAimUpdate
import com.example.data.model.XoxoGameState
import com.example.data.model.XoxoMark
import com.example.data.model.XoxoPlayMode
import com.example.ui.components.FamilyMemberAvatar
import com.example.ui.game.ArcadeAudioEngine
import com.example.ui.game.MagnetStoneType
import com.example.ui.game.SkyHopArcadeGame
import com.example.ui.game.SnapRopeGame
import com.example.ui.game.SnapRopeGameState
import com.example.ui.theme.ButtercupGold
import com.example.ui.theme.ButtercupGoldDeep
import com.example.ui.theme.ButtercupGoldLight
import com.example.ui.theme.ClayCoral
import com.example.ui.theme.ClayCoralDeep
import com.example.ui.theme.DarkOnSurface
import com.example.ui.theme.DarkOnSurfaceMuted
import com.example.ui.theme.EmeraldAccept
import com.example.ui.theme.LagoonGlassRim
import com.example.ui.theme.LagoonGlassSurface
import com.example.ui.theme.LagoonMutedInk
import com.example.ui.theme.LagoonNightTop
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LagoonTealDeep
import com.example.ui.theme.LagoonTealInk
import com.example.ui.theme.LagoonTealLight
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.MintGlowCta
import com.example.ui.theme.MintGlowCtaDeep
import com.example.ui.theme.MintGlowInk
import com.example.ui.theme.PearlClayBevel
import com.example.ui.theme.PearlClayLight
import com.example.ui.theme.PearlClaySurface
import com.example.ui.theme.SeafoamShadowTint
import com.example.ui.theme.clayPressScale
import com.example.ui.theme.claymorphic
import com.example.ui.theme.pearlClay3D

/**
 * Smart Duels & Word Match Arena — unified 3D Seafoam-Pearl & Lagoon-Glass aesthetic.
 * Synchronizes Sky Catch, XOXO, Snap Rope, and Word Match across family phones.
 */
@Composable
fun PlayChestScreen(
    playHubState: LivePlayHubState,
    xoxoState: XoxoGameState,
    snapRopeState: SnapRopeGameState,
    remoteSnapRopeAim: SnapRopeAimUpdate?,
    skyCatchState: SkyCatchLiveState,
    skyCatchRemoteRockets: Map<FamilyMemberId, Float>,
    holyMolyLiveUiState: HolyMolyLiveUiState,
    isHolyMolyInPlayGames: Boolean,
    selfMember: FamilyMemberId,
    profiles: List<UserProfileEntity>,
    memberPresence: Map<FamilyMemberId, MemberPresenceStatus>,
    isImmersiveMode: Boolean,
    showSnapRopeRulebook: Boolean,
    onExitImmersiveMode: () -> Unit,
    onToggleSnapRopeRulebook: () -> Unit,
    onSelectPlayGame: (PlayTabGame) -> Unit,
    onRequestLiveSync: () -> Unit,
    onToggleHolyMolyInPlayGames: (Boolean) -> Unit,
    onStartHolyMolyPlayVoice: () -> Unit,
    onStopHolyMolyPlayVoice: () -> Unit,
    onToggleHolyMolyMicMute: () -> Unit,
    onToggleSnapRopeAllFamilyWithHolyMoly: (Boolean) -> Unit,
    onSelectPlayers: (playerX: FamilyMemberId, playerO: FamilyMemberId) -> Unit,
    onToggleXoxoVsHolyMoly: (Boolean) -> Unit,
    onSwapSides: () -> Unit,
    onChangePlayMode: (XoxoPlayMode) -> Unit,
    onMakeMove: (Int) -> Unit,
    onNextRound: () -> Unit,
    onResetScores: () -> Unit,
    onSelectSnapRopeStone: (MagnetStoneType) -> Unit,
    onSnapRopeAimChange: (Float?, Float?) -> Unit,
    onDropSnapRopeStone: (Float, Float, Boolean) -> Unit,
    onTriggerSnapRopeMagneticPulse: (Boolean) -> Unit,
    onRestartSnapRope: () -> Unit,
    onStartSkyCatchMatch: () -> Unit,
    onSetSkyCatchPaused: (Boolean) -> Unit,
    onReportSkyCatchCatch: (pointsDelta: Int, combo: Int) -> Unit,
    onReportSkyCatchHolyMolyCatch: (pointsDelta: Int, itemLabel: String) -> Unit,
    onReportSkyCatchHeartPickup: () -> Unit,
    onReportSkyCatchHazardHit: () -> Unit,
    onBroadcastSkyCatchRocket: (Float) -> Unit,
    wordMatchState: AdamMagicUiState = AdamMagicUiState(),
    onSelectVocabLevel: (String) -> Unit = {},
    onGenerateBonusVocabLevel: () -> Unit = {},
    onTapVocabClue: (String) -> Unit = {},
    onTapVocabWord: (String) -> Unit = {},
    onSpeakVocabWord: (String) -> Unit = {},
    onUseVocabHint: () -> Unit = {},
    onReplayVocabLevel: () -> Unit = {},
    onUnwrapMagicGift: () -> Unit = {},
    onDismissMagicGiftAndAdvance: () -> Unit = {},
    onTapUnlockedGift: (MagicGiftReward) -> Unit = {},
    onToggleVocabSound: () -> Unit = {},
    onClearVocabError: () -> Unit = {},
    onStartFamilyVideoCall: () -> Unit = {},
    familyUnit: FamilyUnit = FamilyUnit.legacyDefault()
) {
    val context = LocalContext.current
    val a11y = LocalKinNestAccessibility.current
    val haptic = LocalHapticFeedback.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.25f
    val activeGame = playHubState.activeGame
    var pickingSlot by remember { mutableStateOf<XoxoMark?>(null) }

    val isVoiceLive = holyMolyLiveUiState.status == HolyMolyVoiceStatus.CONNECTING ||
        holyMolyLiveUiState.status == HolyMolyVoiceStatus.LISTENING ||
        holyMolyLiveUiState.status == HolyMolyVoiceStatus.SPEAKING ||
        holyMolyLiveUiState.status == HolyMolyVoiceStatus.THINKING
    val currentVoiceLive by rememberUpdatedState(isVoiceLive)
    val currentStopVoice by rememberUpdatedState(onStopHolyMolyPlayVoice)

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartHolyMolyPlayVoice()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (currentVoiceLive) {
                currentStopVoice()
            }
        }
    }

    LaunchedEffect(Unit) {
        onRequestLiveSync()
    }

    val isLiveMode = xoxoState.playMode == XoxoPlayMode.LIVE_TWO_PHONES
    val isSpectator = !xoxoState.isHolyMolyPlaying && isLiveMode &&
        selfMember != xoxoState.playerX && selfMember != xoxoState.playerO
    val isMyTurnNow = !xoxoState.isGameOver && !xoxoState.isHolyMolyTurn &&
        (xoxoState.isHolyMolyPlaying || !isLiveMode || xoxoState.currentTurnMember == selfMember)

    LaunchedEffect(xoxoState.winnerMark, xoxoState.roundNumber) {
        if (activeGame == PlayTabGame.XOXO && xoxoState.winnerMark != null) {
            ArcadeAudioEngine.playVictoryFanfare()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Unified 3D Top Bar: Pearl Back Squircle + 4-Game Segmented Switcher + Rules / Video Call
        Row(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (!showSnapRopeRulebook) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clayPressScale(reducedMotion = a11y.reducedMotion)
                        .pearlClay3D(
                            cornerRadius = 14.dp,
                            darkMode = isDark,
                            surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                            elevation = 6.dp,
                            ledgeDepth = 2.5.dp
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onExitImmersiveMode()
                        }
                        .testTag("play_exit_immersive_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Family Play",
                        tint = if (isDark) DarkOnSurface else LagoonTealInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .pearlClay3D(
                        cornerRadius = 20.dp,
                        darkMode = isDark,
                        surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                        elevation = 6.dp,
                        ledgeDepth = 2.4.dp
                    )
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PlayGameSwitcherPill(
                    label = "XOXO",
                    icon = Icons.Rounded.GridView,
                    selected = activeGame == PlayTabGame.XOXO,
                    isDark = isDark,
                    testTag = "play_switch_xoxo",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectPlayGame(PlayTabGame.XOXO)
                    }
                )
                PlayGameSwitcherPill(
                    label = "Rope",
                    icon = Icons.Rounded.AutoAwesome,
                    selected = activeGame == PlayTabGame.SNAP_ROPE,
                    isDark = isDark,
                    testTag = "play_switch_snap_rope",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectPlayGame(PlayTabGame.SNAP_ROPE)
                    }
                )
                PlayGameSwitcherPill(
                    label = "Sky",
                    icon = Icons.Rounded.SportsEsports,
                    selected = activeGame == PlayTabGame.SKY_CATCH,
                    isDark = isDark,
                    testTag = "play_switch_sky_catch",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectPlayGame(PlayTabGame.SKY_CATCH)
                    }
                )
                PlayGameSwitcherPill(
                    label = "Words",
                    icon = Icons.Rounded.Spellcheck,
                    selected = activeGame == PlayTabGame.WORD_MATCH,
                    isDark = isDark,
                    testTag = "play_switch_word_match",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectPlayGame(PlayTabGame.WORD_MATCH)
                    }
                )
            }

            if (activeGame == PlayTabGame.SNAP_ROPE) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clayPressScale(reducedMotion = a11y.reducedMotion)
                        .pearlClay3D(
                            cornerRadius = 14.dp,
                            darkMode = isDark,
                            surfaceColor = if (showSnapRopeRulebook) MintGlowCta else ButtercupGold,
                            elevation = 6.dp,
                            ledgeDepth = 2.5.dp
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleSnapRopeRulebook()
                        }
                        .testTag("snap_rope_rules_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (showSnapRopeRulebook) {
                            Icons.AutoMirrored.Rounded.ArrowBack
                        } else {
                            Icons.AutoMirrored.Rounded.HelpOutline
                        },
                        contentDescription = "Snap Rope rules",
                        tint = LagoonTealInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clayPressScale(reducedMotion = a11y.reducedMotion)
                    .claymorphic(
                        cornerRadius = 14.dp,
                        surfaceColor = LagoonTeal,
                        elevation = 6.dp,
                        shadowTint = LagoonTealDeep,
                        ledgeDepth = 2.5.dp
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onStartFamilyVideoCall()
                    }
                    .testTag("play_start_video_call_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Videocam,
                    contentDescription = "Start family video call",
                    tint = PearlClayLight,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        // 2. Compact Holy Moly Buddy Strip (hidden in Word Match)
        if (activeGame != PlayTabGame.WORD_MATCH) {
            HolyMolyPlayBuddyBar(
                liveUiState = holyMolyLiveUiState,
                isHolyMolyPlaying = isHolyMolyInPlayGames,
                activeGame = activeGame,
                isDark = isDark,
                reducedMotion = a11y.reducedMotion,
                onToggleHolyMolyPlaying = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleHolyMolyInPlayGames(!isHolyMolyInPlayGames)
                },
                onStartVoice = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    val hasMic = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasMic) {
                        onStartHolyMolyPlayVoice()
                    } else {
                        audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                onStopVoice = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onStopHolyMolyPlayVoice()
                },
                onToggleMute = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleHolyMolyMicMute()
                },
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp)
            )
        }

        if (activeGame == PlayTabGame.SKY_CATCH) {
            SkyHopArcadeGame(
                selfMember = selfMember,
                liveState = skyCatchState,
                remoteRockets = skyCatchRemoteRockets,
                isHolyMolyPlaying = isHolyMolyInPlayGames,
                reducedMotion = a11y.reducedMotion,
                onStartMatch = onStartSkyCatchMatch,
                onTogglePause = onSetSkyCatchPaused,
                onCatchPoints = onReportSkyCatchCatch,
                onHolyMolyCatchPoints = onReportSkyCatchHolyMolyCatch,
                onHeartPickup = onReportSkyCatchHeartPickup,
                onHazardHit = onReportSkyCatchHazardHit,
                onRocketMoved = onBroadcastSkyCatchRocket,
                familyUnit = familyUnit,
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
            return@Column
        }

        if (activeGame == PlayTabGame.SNAP_ROPE) {
            SnapRopeGame(
                state = snapRopeState,
                selfMember = selfMember,
                remoteAim = remoteSnapRopeAim,
                profiles = profiles,
                showRulebook = showSnapRopeRulebook,
                onCloseRulebook = onToggleSnapRopeRulebook,
                reducedMotion = a11y.reducedMotion,
                onSelectStone = onSelectSnapRopeStone,
                onAimChange = onSnapRopeAimChange,
                onDropAt = { x, y -> onDropSnapRopeStone(x, y, a11y.reducedMotion) },
                onTriggerMagneticPulse = { onTriggerSnapRopeMagneticPulse(a11y.reducedMotion) },
                onToggleAllFamilyWithHolyMoly = onToggleSnapRopeAllFamilyWithHolyMoly,
                onRestart = onRestartSnapRope,
                familyUnit = familyUnit,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            return@Column
        }

        if (activeGame == PlayTabGame.WORD_MATCH) {
            WordMatchArena(
                state = wordMatchState,
                reducedMotion = a11y.reducedMotion,
                onSelectLevel = onSelectVocabLevel,
                onGenerateBonusLevel = onGenerateBonusVocabLevel,
                onTapClue = onTapVocabClue,
                onTapWord = onTapVocabWord,
                onSpeakWord = onSpeakVocabWord,
                onUseHint = onUseVocabHint,
                onReplayLevel = onReplayVocabLevel,
                onUnwrapGift = onUnwrapMagicGift,
                onDismissGiftAndAdvance = onDismissMagicGiftAndAdvance,
                onTapUnlockedGift = onTapUnlockedGift,
                onToggleSound = onToggleVocabSound,
                onClearError = onClearVocabError,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            return@Column
        }

        // 3. XOXO Smart Duel Arena (Unified Pearl-Clay & Lagoon-Teal)
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .pearlClay3D(
                            cornerRadius = 24.dp,
                            darkMode = isDark,
                            surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                            elevation = 8.dp,
                            ledgeDepth = 3.dp
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Round ${xoxoState.roundNumber} • Ties ${xoxoState.drawScore}",
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.5.sp,
                            maxLines = 1
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DuelModeChip(
                                label = "Live",
                                icon = Icons.Rounded.Wifi,
                                selected = isLiveMode,
                                isDark = isDark,
                                testTag = "xoxo_mode_live",
                                onClick = { onChangePlayMode(XoxoPlayMode.LIVE_TWO_PHONES) }
                            )
                            DuelModeChip(
                                label = "1 Phone",
                                icon = Icons.Rounded.PhoneAndroid,
                                selected = !isLiveMode,
                                isDark = isDark,
                                testTag = "xoxo_mode_local",
                                onClick = { onChangePlayMode(XoxoPlayMode.PASS_AND_PLAY) }
                            )
                            Box(
                                modifier = Modifier
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (xoxoState.isHolyMolyPlaying) MintGlowCta
                                        else if (isDark) LagoonNightTop else PearlClaySurface
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (xoxoState.isHolyMolyPlaying) MintGlowCtaDeep else PearlClayBevel,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        pickingSlot = null
                                        onToggleXoxoVsHolyMoly(!xoxoState.isHolyMolyPlaying)
                                    }
                                    .padding(horizontal = 9.dp)
                                    .testTag("xoxo_pick_holy_moly"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (xoxoState.isHolyMolyPlaying) "vs Moly ✓" else "vs Moly",
                                    color = if (xoxoState.isHolyMolyPlaying) MintGlowInk else if (isDark) DarkOnSurface else LagoonTealInk,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Player X vs Player O Score Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        XoxoPlayerCard(
                            mark = XoxoMark.X,
                            member = xoxoState.playerX,
                            displayName = familyUnit.shortNameFor(xoxoState.playerX),
                            profile = profiles.firstOrNull { it.memberId == xoxoState.playerX.name },
                            score = xoxoState.xScore,
                            isOnline = memberPresence[xoxoState.playerX]?.isOnline == true,
                            isActiveTurn = !xoxoState.isGameOver && xoxoState.currentTurn == XoxoMark.X,
                            isWinner = xoxoState.winnerMark == XoxoMark.X,
                            isSelecting = pickingSlot == XoxoMark.X,
                            accentColor = ClayCoral,
                            isDark = isDark,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                pickingSlot = if (pickingSlot == XoxoMark.X) null else XoxoMark.X
                            }
                        )

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clayPressScale(reducedMotion = a11y.reducedMotion)
                                .pearlClay3D(
                                    cornerRadius = 18.dp,
                                    darkMode = isDark,
                                    surfaceColor = ButtercupGold,
                                    elevation = 5.dp,
                                    ledgeDepth = 2.2.dp
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSwapSides()
                                }
                                .testTag("xoxo_swap_sides_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = "Swap X and O",
                                tint = LagoonTealInk,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        XoxoPlayerCard(
                            mark = XoxoMark.O,
                            member = xoxoState.playerO,
                            displayName = if (xoxoState.isHolyMolyPlaying) "Holy Moly" else familyUnit.shortNameFor(xoxoState.playerO),
                            profile = if (xoxoState.isHolyMolyPlaying) null else profiles.firstOrNull { it.memberId == xoxoState.playerO.name },
                            score = xoxoState.oScore,
                            isOnline = if (xoxoState.isHolyMolyPlaying) true else memberPresence[xoxoState.playerO]?.isOnline == true,
                            isActiveTurn = !xoxoState.isGameOver && xoxoState.currentTurn == XoxoMark.O,
                            isWinner = xoxoState.winnerMark == XoxoMark.O,
                            isSelecting = !xoxoState.isHolyMolyPlaying && pickingSlot == XoxoMark.O,
                            isHolyMoly = xoxoState.isHolyMolyPlaying,
                            accentColor = LagoonTeal,
                            isDark = isDark,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (xoxoState.isHolyMolyPlaying) {
                                    onToggleXoxoVsHolyMoly(false)
                                } else {
                                    pickingSlot = if (pickingSlot == XoxoMark.O) null else XoxoMark.O
                                }
                            }
                        )
                    }

                    // Expandable Family Slot Picker
                    if (pickingSlot != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            familyUnit.activeSlots.forEach { member ->
                                val online = memberPresence[member]?.isOnline == true
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isDark) LagoonNightTop else PearlClaySurface)
                                        .border(
                                            width = 1.dp,
                                            color = if (isDark) LagoonGlassRim.copy(alpha = 0.3f) else PearlClayBevel,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            when (pickingSlot) {
                                                XoxoMark.X -> {
                                                    val other = if (member == xoxoState.playerO) xoxoState.playerX else xoxoState.playerO
                                                    onSelectPlayers(member, other)
                                                }
                                                XoxoMark.O -> {
                                                    val other = if (member == xoxoState.playerX) xoxoState.playerO else xoxoState.playerX
                                                    onSelectPlayers(other, member)
                                                }
                                                null -> Unit
                                            }
                                            pickingSlot = null
                                        }
                                        .padding(horizontal = 6.dp)
                                        .testTag("xoxo_pick_${member.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(if (online) EmeraldAccept else LagoonMutedInk)
                                        )
                                        Text(
                                            text = familyUnit.shortNameFor(member),
                                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Turn / Winner Banner
            item {
                val winnerMember = xoxoState.winnerMember
                val statusText = when {
                    xoxoState.winnerIsHolyMoly -> "Holy Moly Wins Round ${xoxoState.roundNumber}!"
                    winnerMember != null -> "${familyUnit.shortNameFor(winnerMember)} Wins Round ${xoxoState.roundNumber}!"
                    xoxoState.isDraw -> "Friendly Draw! Play Again!"
                    xoxoState.isHolyMolyTurn -> "Holy Moly is thinking… (O)"
                    xoxoState.isHolyMolyPlaying -> "Your Turn vs Holy Moly (X)"
                    isSpectator -> "Watching Live • ${familyUnit.shortNameFor(xoxoState.currentTurnMember)}'s Turn"
                    isLiveMode && isMyTurnNow -> "Your Turn! Place ${xoxoState.currentTurn.name}"
                    isLiveMode -> "Waiting for ${familyUnit.shortNameFor(xoxoState.currentTurnMember)} (${xoxoState.currentTurn.name})"
                    else -> "${familyUnit.shortNameFor(xoxoState.currentTurnMember)}'s Turn (${xoxoState.currentTurn.name})"
                }
                val bannerColor = when {
                    xoxoState.isGameOver -> ButtercupGold
                    xoxoState.isHolyMolyTurn -> MintGlowCta
                    xoxoState.currentTurn == XoxoMark.X -> ClayCoral
                    else -> LagoonTeal
                }
                val bannerInk = when {
                    xoxoState.isGameOver || xoxoState.isHolyMolyTurn -> LagoonTealInk
                    else -> Color.White
                }

                Row(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .claymorphic(
                            cornerRadius = 18.dp,
                            surfaceColor = bannerColor,
                            elevation = 6.dp,
                            shadowTint = SeafoamShadowTint,
                            ledgeDepth = 2.6.dp
                        )
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                        .testTag("xoxo_status_banner"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (xoxoState.winnerMark != null) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Winner",
                            tint = bannerInk,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = statusText,
                        color = bannerInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Sculpted 3D Pearl-Clay 3x3 Board
            item {
                StudioClayXoxoBoard(
                    state = xoxoState,
                    isDark = isDark,
                    reducedMotion = a11y.reducedMotion,
                    onTapCell = { idx ->
                        if (!xoxoState.isGameOver && xoxoState.board[idx].isEmpty()) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            ArcadeAudioEngine.playBoardTap(isPlayerX = xoxoState.currentTurn == XoxoMark.X)
                        }
                        onMakeMove(idx)
                    },
                    modifier = Modifier
                        .widthIn(max = 350.dp)
                        .fillMaxWidth()
                )
            }

            // Bottom Action Row
            item {
                Row(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(50.dp)
                            .clayPressScale(reducedMotion = a11y.reducedMotion)
                            .claymorphic(
                                cornerRadius = 22.dp,
                                surfaceColor = if (xoxoState.isGameOver) MintGlowCta else LagoonTeal,
                                elevation = 8.dp,
                                shadowTint = SeafoamShadowTint,
                                ledgeDepth = 3.dp
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onNextRound()
                            }
                            .testTag("xoxo_next_round_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = if (xoxoState.isGameOver) MintGlowInk else PearlClayLight,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (xoxoState.isGameOver) "Next Round" else "New Board",
                            color = if (xoxoState.isGameOver) MintGlowInk else PearlClayLight,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.5.sp,
                            maxLines = 1
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(0.9f)
                            .height(50.dp)
                            .clayPressScale(reducedMotion = a11y.reducedMotion)
                            .pearlClay3D(
                                cornerRadius = 22.dp,
                                darkMode = isDark,
                                surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                                elevation = 6.dp,
                                ledgeDepth = 2.6.dp
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onResetScores()
                            }
                            .testTag("xoxo_reset_scores_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = if (isDark) DarkOnSurface else LagoonTealInk,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Reset",
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayGameSwitcherPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    isDark: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(
                if (selected) MintGlowCta else Color.Transparent
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) MintGlowInk else if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                modifier = Modifier.size(13.5.dp)
            )
            Text(
                text = label,
                color = if (selected) MintGlowInk else if (isDark) DarkOnSurface else LagoonTealInk,
                fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DuelModeChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    isDark: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier
            .height(30.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) LagoonTeal
                else if (isDark) LagoonNightTop else PearlClaySurface
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) PearlClayLight else if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            color = if (selected) PearlClayLight else if (isDark) DarkOnSurface else LagoonTealInk,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun HolyMolyPlayBuddyBar(
    liveUiState: HolyMolyLiveUiState,
    isHolyMolyPlaying: Boolean,
    activeGame: PlayTabGame,
    isDark: Boolean,
    reducedMotion: Boolean,
    onToggleHolyMolyPlaying: () -> Unit,
    onStartVoice: () -> Unit,
    onStopVoice: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isConnecting = liveUiState.status == HolyMolyVoiceStatus.CONNECTING
    val isSpeaking = liveUiState.status == HolyMolyVoiceStatus.SPEAKING
    val isListening = liveUiState.status == HolyMolyVoiceStatus.LISTENING
    val isThinking = liveUiState.status == HolyMolyVoiceStatus.THINKING
    val isLive = isConnecting || isSpeaking || isListening || isThinking

    val pulseTransition = rememberInfiniteTransition(label = "hm_play_bar_pulse")
    val avatarScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = when {
            reducedMotion -> 1f
            isSpeaking -> 1.08f
            isListening -> 1.04f
            else -> 1f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(if (isSpeaking) 420 else 950, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hm_play_avatar_scale"
    )

    val subtitleText = when {
        !liveUiState.errorMessage.isNullOrBlank() -> liveUiState.errorMessage
        isSpeaking && liveUiState.liveModelTranscript.isNotBlank() -> liveUiState.liveModelTranscript
        isConnecting -> "Connecting…"
        isListening && liveUiState.isMicMuted -> "Mic muted"
        isListening -> "Listening…"
        isThinking -> "Thinking…"
        isHolyMolyPlaying -> "Playing ${activeGame.displayName} with you"
        else -> "Judge & player • Tap Talk to chat"
    }

    Row(
        modifier = modifier
            .pearlClay3D(
                cornerRadius = 20.dp,
                darkMode = isDark,
                surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                elevation = 6.dp,
                ledgeDepth = 2.5.dp
            )
            .border(
                width = if (isLive) 1.6.dp else 0.dp,
                color = if (isLive) MintGlowCta else Color.Transparent,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("play_holy_moly_buddy_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_avatar_holy_moly_1796646224637),
            contentDescription = "Holy Moly",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(36.dp)
                .graphicsLayer {
                    scaleX = avatarScale
                    scaleY = avatarScale
                }
                .clip(CircleShape)
                .border(1.8.dp, if (isLive) MintGlowCta else ButtercupGold, CircleShape)
        )

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "Holy Moly",
                    color = if (isDark) DarkOnSurface else LagoonTealInk,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    maxLines = 1
                )
                if (isLive) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = MintGlowCta,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Text(
                text = subtitleText,
                color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Join / Playing toggle
        Box(
            modifier = Modifier
                .height(34.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (isHolyMolyPlaying) MintGlowCta
                    else if (isDark) LagoonNightTop else PearlClaySurface
                )
                .clickable(onClick = onToggleHolyMolyPlaying)
                .padding(horizontal = 10.dp)
                .testTag("play_holy_moly_join_toggle"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (isHolyMolyPlaying) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MintGlowInk,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Text(
                    text = if (isHolyMolyPlaying) "Playing" else "Join",
                    color = if (isHolyMolyPlaying) MintGlowInk else if (isDark) DarkOnSurface else LagoonTealInk,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }

        if (isLive) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (liveUiState.isMicMuted) ButtercupGold else LagoonTeal)
                    .clickable(onClick = onToggleMute)
                    .testTag("play_holy_moly_mute_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (liveUiState.isMicMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                    contentDescription = "Mute",
                    tint = if (liveUiState.isMicMuted) LagoonTealInk else Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ClayCoral)
                    .clickable(onClick = onStopVoice)
                    .testTag("play_holy_moly_stop_voice_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CallEnd,
                    contentDescription = "Stop voice",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .height(34.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(LagoonTeal)
                    .clickable(onClick = onStartVoice)
                    .padding(horizontal = 10.dp)
                    .testTag("play_holy_moly_voice_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = "Talk",
                    tint = PearlClayLight,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Talk",
                    color = PearlClayLight,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun XoxoPlayerCard(
    mark: XoxoMark,
    member: FamilyMemberId,
    displayName: String,
    profile: UserProfileEntity?,
    score: Int,
    isOnline: Boolean,
    isActiveTurn: Boolean,
    isWinner: Boolean,
    isSelecting: Boolean,
    accentColor: Color,
    isDark: Boolean,
    isHolyMoly: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val cardScale by animateFloatAsState(
        targetValue = if (isActiveTurn || isWinner) 1.02f else 0.99f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 380f),
        label = "player_tile_scale_${mark.name}"
    )

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .pearlClay3D(
                cornerRadius = 20.dp,
                darkMode = isDark,
                surfaceColor = if (isDark) LagoonNightTop else PearlClaySurface,
                elevation = if (isActiveTurn || isWinner) 8.dp else 4.dp,
                ledgeDepth = 2.4.dp
            )
            .border(
                width = if (isSelecting || isActiveTurn || isWinner) 2.dp else 1.dp,
                color = if (isWinner) ButtercupGold else if (isActiveTurn || isSelecting) accentColor else Color.Transparent,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("xoxo_slot_${mark.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isHolyMoly) {
            Image(
                painter = painterResource(id = R.drawable.img_avatar_holy_moly_1796646224637),
                contentDescription = "Holy Moly",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .border(2.dp, MintGlowCta, CircleShape)
            )
        } else {
            FamilyMemberAvatar(
                member = member,
                customPhotoUri = profile?.customPhotoUri,
                size = 36.dp,
                showBadge = false,
                isOnline = isOnline
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${mark.name} • $displayName",
                color = accentColor,
                fontWeight = FontWeight.Black,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$score ${if (score == 1) "win" else "wins"}",
                color = if (isDark) DarkOnSurface else LagoonTealInk,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StudioClayXoxoBoard(
    state: XoxoGameState,
    isDark: Boolean,
    reducedMotion: Boolean,
    onTapCell: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val winLineProgress by animateFloatAsState(
        targetValue = if (state.winningLine.size == 3) 1f else 0f,
        animationSpec = if (reducedMotion) tween(60) else tween(420, easing = FastOutSlowInEasing),
        label = "xoxo_win_line_progress"
    )

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .pearlClay3D(
                cornerRadius = 30.dp,
                darkMode = isDark,
                surfaceColor = if (isDark) LagoonGlassSurface else PearlClaySurface,
                elevation = 14.dp,
                ledgeDepth = 5.dp
            )
            .padding(14.dp)
            .testTag("xoxo_game_board")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (row in 0..2) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (col in 0..2) {
                        val idx = row * 3 + col
                        val markStr = state.board[idx]
                        val isWinningCell = idx in state.winningLine
                        val dimCell = state.winningLine.isNotEmpty() && !isWinningCell

                        StudioClayXoxoCell(
                            index = idx,
                            mark = markStr,
                            isWinningCell = isWinningCell,
                            isDimmed = dimCell,
                            isDark = isDark,
                            reducedMotion = reducedMotion,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                            onClick = { onTapCell(idx) }
                        )
                    }
                }
            }
        }

        if (state.winningLine.size == 3 && winLineProgress > 0.01f) {
            val startIdx = state.winningLine.first()
            val endIdx = state.winningLine.last()

            Canvas(modifier = Modifier.fillMaxSize()) {
                fun centerOf(index: Int): Offset {
                    val r = index / 3
                    val c = index % 3
                    val cellW = size.width / 3f
                    val cellH = size.height / 3f
                    return Offset(c * cellW + cellW / 2f, r * cellH + cellH / 2f)
                }

                val p1 = centerOf(startIdx)
                val p2 = centerOf(endIdx)
                val currentEnd = Offset(
                    x = p1.x + (p2.x - p1.x) * winLineProgress,
                    y = p1.y + (p2.y - p1.y) * winLineProgress
                )

                drawLine(
                    color = ButtercupGold.copy(alpha = 0.7f),
                    start = p1,
                    end = currentEnd,
                    strokeWidth = 16.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White,
                    start = p1,
                    end = currentEnd,
                    strokeWidth = 5.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun StudioClayXoxoCell(
    index: Int,
    mark: String,
    isWinningCell: Boolean,
    isDimmed: Boolean,
    isDark: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var revealed by remember(mark) { mutableStateOf(false) }
    LaunchedEffect(mark) {
        revealed = mark.isNotEmpty()
    }

    val drawProgress by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = if (reducedMotion) tween(50) else tween(240, easing = FastOutSlowInEasing),
        label = "xoxo_cell_draw_$index"
    )
    val tileScale by animateFloatAsState(
        targetValue = if (isWinningCell && !reducedMotion) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 380f),
        label = "xoxo_cell_scale_$index"
    )

    val tileColor = when {
        isWinningCell -> ButtercupGold
        mark == "X" -> ClayCoral
        mark == "O" -> LagoonTeal
        isDark -> LagoonNightTop
        else -> PearlClayLight
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = tileScale
                scaleY = tileScale
                alpha = if (isDimmed) 0.55f else 1f
            }
            .claymorphic(
                cornerRadius = 20.dp,
                surfaceColor = tileColor,
                elevation = if (isWinningCell) 10.dp else 6.dp,
                shadowTint = SeafoamShadowTint,
                ledgeDepth = 3.5.dp
            )
            .clickable(enabled = mark.isEmpty(), onClick = onClick)
            .testTag("xoxo_cell_$index"),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = mark.isNotEmpty(),
            enter = fadeIn(tween(110)) + scaleIn(initialScale = 0.76f, animationSpec = spring(dampingRatio = 0.58f))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                val strokeMain = 10.5.dp.toPx()
                val strokeColor = if (isWinningCell) LagoonTealInk else Color.White

                if (mark == "X") {
                    val p1 = (drawProgress * 2f).coerceIn(0f, 1f)
                    val p2 = ((drawProgress - 0.45f) / 0.55f).coerceIn(0f, 1f)
                    if (p1 > 0f) {
                        drawLine(
                            color = strokeColor,
                            start = Offset(0f, 0f),
                            end = Offset(size.width * p1, size.height * p1),
                            strokeWidth = strokeMain,
                            cap = StrokeCap.Round
                        )
                    }
                    if (p2 > 0f) {
                        drawLine(
                            color = strokeColor,
                            start = Offset(size.width, 0f),
                            end = Offset(size.width * (1f - p2), size.height * p2),
                            strokeWidth = strokeMain,
                            cap = StrokeCap.Round
                        )
                    }
                } else if (mark == "O") {
                    val sweep = 360f * drawProgress
                    val inset = strokeMain / 2f
                    drawArc(
                        color = strokeColor,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - strokeMain, size.height - strokeMain),
                        style = Stroke(width = strokeMain, cap = StrokeCap.Round)
                    )
                }
            }
        }
    }
}
