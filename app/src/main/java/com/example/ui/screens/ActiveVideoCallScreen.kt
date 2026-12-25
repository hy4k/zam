package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.SpeakerPhone
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.local.UserProfileEntity
import com.example.data.model.ArDoodleStamp
import com.example.data.model.ArFilterType
import com.example.data.model.AudioRoute
import com.example.data.model.BadgeElement
import com.example.data.model.CallParticipantState
import com.example.data.model.CallPhase
import com.example.data.model.CallState
import com.example.data.model.DoodleBrushStyle
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyUnit
import com.example.data.model.HolyMolyInCallVisionState
import com.example.data.model.LiveStroke
import com.example.data.model.VideoArGameMode
import com.example.data.model.VideoArGameSyncState
import com.example.data.model.haloColor
import com.example.media.WebRtcTextureVideoView
import com.example.ui.components.ArDoodleStudioDock
import com.example.ui.components.CallArDoodleCanvasLayer
import com.example.ui.components.CallArFilterOverlay
import com.example.ui.components.CallArVideoGameOverlay
import com.example.ui.components.EmojiPhysicsBurstOverlay
import com.example.ui.components.FamilyMemberAvatar
import com.example.ui.theme.ButtercupGold
import com.example.ui.theme.ButtercupGoldDeep
import com.example.ui.theme.ClayCoral
import com.example.ui.theme.ClayCoralDeep
import com.example.ui.theme.DarkOnSurface
import com.example.ui.theme.DarkOnSurfaceMuted
import com.example.ui.theme.LagoonGlassRim
import com.example.ui.theme.LagoonGlassSurface
import com.example.ui.theme.LagoonMutedInk
import com.example.ui.theme.LagoonNightBottom
import com.example.ui.theme.LagoonNightMid
import com.example.ui.theme.LagoonNightTop
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LagoonTealDeep
import com.example.ui.theme.LagoonTealInk
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.MintGlowCta
import com.example.ui.theme.MintGlowCtaDeep
import com.example.ui.theme.MintGlowInk
import com.example.ui.theme.PearlClayLight
import com.example.ui.theme.SeafoamShadowTint
import com.example.ui.theme.WalkieAmber
import com.example.ui.theme.clayPressScale
import com.example.ui.theme.claymorphic
import com.example.ui.theme.magicalGlass
import com.example.ui.theme.pearlClay3D
import org.webrtc.EglBase
import org.webrtc.VideoTrack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Step 4 Decluttered Live Video Call with Judge Moly:
 * - Full-bleed main video stream + crisp floating top-right self/family PiP card(s)
 * - Single clean top-left Lagoon-Glass Live Pill + compact audio/flip/invite icons
 * - Floating warm Pearl-Clay "Judge Moly" Companion Card (1-tap exclusive AI camera vision & cheers)
 * - Clean frosted 4-button dock: Mic, Cam, Buttercup Gold Magic Play (opens sheet for AR Games/Filters/Doodles/Reactions), End Call
 */
@Composable
fun ActiveVideoCallScreen(
    selfMember: FamilyMemberId,
    callState: CallState,
    profiles: List<UserProfileEntity>,
    eglBaseContext: EglBase.Context?,
    isLiveStreamActive: Boolean,
    videoTracksByMember: Map<FamilyMemberId, VideoTrack>,
    connectedLiveMembers: Set<FamilyMemberId>,
    liveStrokes: List<LiveStroke>,
    doodleStamps: List<ArDoodleStamp>,
    videoArGameState: VideoArGameSyncState,
    holyMolyVisionState: HolyMolyInCallVisionState,
    onToggleMic: () -> Unit,
    onToggleCamera: () -> Unit,
    onFlipCamera: () -> Unit,
    onCycleAudioRoute: () -> Unit,
    onInviteMember: (FamilyMemberId) -> Unit,
    onToggleHolyMolyCamera: () -> Unit,
    onSelectArFilter: (ArFilterType) -> Unit,
    onTriggerEmojiBurst: (String) -> Unit,
    onTriggerScreenTap: () -> Unit,
    onToggleDrawingOverlay: () -> Unit,
    onToggleVideoArGame: () -> Unit,
    onSelectVideoArGameMode: (VideoArGameMode) -> Unit,
    onRestartVideoArGame: (VideoArGameMode) -> Unit,
    onReportVideoArGameHit: (targetId: Int, pointsDelta: Int) -> Unit,
    onNextFaceMimicRound: () -> Unit,
    onVoteFaceMimicWinner: (FamilyMemberId) -> Unit,
    onCloseVideoArGame: () -> Unit,
    onCommitDrawingStroke: (Color, Float, List<Pair<Float, Float>>, DoodleBrushStyle) -> Unit,
    onPlaceDoodleStamp: (String, Float, Float) -> Unit,
    onUndoDoodle: () -> Unit,
    onClearDoodles: () -> Unit,
    onMediaPermissionsChanged: (cameraGranted: Boolean, audioGranted: Boolean) -> Unit,
    onEndCall: () -> Unit,
    familyUnit: FamilyUnit = FamilyUnit.legacyDefault()
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val a11y = LocalKinNestAccessibility.current

    var showMagicPlaySheet by remember { mutableStateOf(false) }

    BackHandler {
        when {
            showMagicPlaySheet -> showMagicPlaySheet = false
            callState.showLiveDrawingOverlay -> onToggleDrawingOverlay()
            callState.showVideoArGameOverlay -> onCloseVideoArGame()
            else -> onEndCall()
        }
    }

    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var hasAudioPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var pendingEnableCameraAfterPerm by remember { mutableStateOf(false) }
    var pendingUnmuteAfterPerm by remember { mutableStateOf(false) }
    var pendingHolyMolyCamAfterPerm by remember { mutableStateOf(false) }

    // AR Doodle Studio local brush state
    var selectedBrush by remember { mutableStateOf(DoodleBrushStyle.NEON_GLOW) }
    var selectedDoodleColor by remember { mutableStateOf(Color(0xFFFF3B8D)) }
    var selectedStrokeWidthDp by remember { mutableFloatStateOf(7.5f) }
    var selectedStampEmoji by remember { mutableStateOf<String?>(null) }

    // Tap-to-spotlight participant on video calls
    var spotlightMember by remember { mutableStateOf<FamilyMemberId?>(null) }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val camGranted = result[Manifest.permission.CAMERA] == true || hasCameraPerm
        val audGranted = result[Manifest.permission.RECORD_AUDIO] == true || hasAudioPerm
        hasCameraPerm = camGranted
        hasAudioPerm = audGranted
        onMediaPermissionsChanged(camGranted, audGranted)
        if (pendingEnableCameraAfterPerm) {
            pendingEnableCameraAfterPerm = false
            if (camGranted && !callState.isLocalCameraOn) {
                onToggleCamera()
            }
        }
        if (pendingUnmuteAfterPerm) {
            pendingUnmuteAfterPerm = false
            if (audGranted && callState.isLocalMicMuted) {
                onToggleMic()
            }
        }
        if (pendingHolyMolyCamAfterPerm) {
            pendingHolyMolyCamAfterPerm = false
            if (camGranted && audGranted) {
                onToggleHolyMolyCamera()
            }
        }
    }

    LaunchedEffect(callState.isLocalCameraOn) {
        val needed = buildList {
            if (!hasAudioPerm) add(Manifest.permission.RECORD_AUDIO)
            if (callState.isLocalCameraOn && !hasCameraPerm) add(Manifest.permission.CAMERA)
        }
        if (needed.isNotEmpty()) {
            permLauncher.launch(needed.toTypedArray())
        }
    }

    // Auto-close sheet when doodle mode or AR game launches
    LaunchedEffect(callState.showLiveDrawingOverlay, callState.showVideoArGameOverlay) {
        if (callState.showLiveDrawingOverlay || callState.showVideoArGameOverlay) {
            showMagicPlaySheet = false
        }
    }

    val participants = callState.participants.ifEmpty {
        listOf(
            CallParticipantState(
                memberId = selfMember,
                isConnected = true,
                isSpeaking = false,
                audioLevel = 0.2f,
                isMuted = callState.isLocalMicMuted,
                isCameraEnabled = callState.isLocalCameraOn,
                activeFilter = callState.activeFilter
            )
        )
    }
    val orderedParticipants = remember(participants, spotlightMember) {
        val spotlight = spotlightMember?.let { id -> participants.firstOrNull { it.memberId == id } }
        if (spotlight != null) {
            listOf(spotlight) + participants.filterNot { it.memberId == spotlight.memberId }
        } else {
            // Put remote family member full-bleed first so you see them largest!
            val remoteFirst = participants.firstOrNull { it.memberId != selfMember }
            if (remoteFirst != null) {
                listOf(remoteFirst) + participants.filterNot { it.memberId == remoteFirst.memberId }
            } else {
                participants
            }
        }
    }

    val missingFamilyMember = familyUnit.activeSlots.firstOrNull { m ->
        participants.none { it.memberId == m }
    }

    val mins = callState.durationSeconds / 60
    val secs = callState.durationSeconds % 60
    val formattedDuration = "%02d:%02d".format(mins, secs)

    val anyVideoActive = callState.isLocalCameraOn || videoTracksByMember.isNotEmpty()
    val isVoiceStage = !anyVideoActive
    val hasAnyDoodles = liveStrokes.isNotEmpty() || doodleStamps.isNotEmpty()
    val hasMagicPlayActive = callState.showVideoArGameOverlay ||
        callState.showLiveDrawingOverlay ||
        callState.activeFilter != ArFilterType.NONE

    val (audioRouteIcon, audioRouteDesc) = when (callState.audioRoute) {
        AudioRoute.SPEAKER -> Icons.Rounded.SpeakerPhone to "Speaker"
        AudioRoute.BLUETOOTH -> Icons.Rounded.BluetoothAudio to "Bluetooth"
        AudioRoute.EARPIECE -> Icons.Rounded.Hearing to "Earpiece"
    }

    val stageBgBrush = Brush.verticalGradient(
        listOf(LagoonNightTop, LagoonNightMid, LagoonNightBottom)
    )

    val triggerJudgeMolyToggle: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val isLockedByOther = holyMolyVisionState.ownerMember != null &&
            holyMolyVisionState.ownerMember != selfMember
        if (isLockedByOther || holyMolyVisionState.ownerMember == selfMember) {
            onToggleHolyMolyCamera()
        } else if (!hasCameraPerm || !hasAudioPerm) {
            pendingHolyMolyCamAfterPerm = true
            val needed = buildList {
                if (!hasCameraPerm) add(Manifest.permission.CAMERA)
                if (!hasAudioPerm) add(Manifest.permission.RECORD_AUDIO)
            }
            permLauncher.launch(needed.toTypedArray())
        } else {
            onToggleHolyMolyCamera()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(stageBgBrush)
    ) {
        // =========================================================================
        // 1. FULL-BLEED VIDEO STAGE (OR COSMIC LAGOON VOICE CAMPFIRE)
        // =========================================================================
        if (isVoiceStage) {
            OrbitalLagoonVoiceStage(
                selfMember = selfMember,
                participants = participants,
                profiles = profiles,
                familyUnit = familyUnit,
                isLiveStreamActive = isLiveStreamActive,
                connectedLiveMembers = connectedLiveMembers,
                tapPulseMember = callState.screenTapPulseMember,
                reducedMotion = a11y.reducedMotion,
                onUpgradeToVideo = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (!hasCameraPerm) {
                        pendingEnableCameraAfterPerm = true
                        permLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                    } else {
                        onToggleCamera()
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(top = 64.dp, bottom = 108.dp, start = 14.dp, end = 14.dp)
            )
        } else {
            val primary = orderedParticipants.first()
            val secondaryList = orderedParticipants.drop(1)
            val primaryProfile = profiles.firstOrNull { it.memberId == primary.memberId.name }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (callState.showLiveDrawingOverlay) {
                            Modifier.border(
                                width = 3.dp,
                                brush = Brush.linearGradient(
                                    listOf(MintGlowCta, ButtercupGold, ClayCoral)
                                ),
                                shape = RoundedCornerShape(0.dp)
                            )
                        } else {
                            Modifier
                        }
                    )
            ) {
                // Full-bleed Primary Video Feed
                key(primary.memberId) {
                    CinemaVideoParticipantTile(
                        participant = primary,
                        profile = primaryProfile,
                        familyUnit = familyUnit,
                        isLocalSelf = primary.memberId == selfMember,
                        isSpotlight = true,
                        isCompactPip = false,
                        isSharingToHolyMoly = holyMolyVisionState.ownerMember == primary.memberId,
                        eglBaseContext = eglBaseContext,
                        liveVideoTrack = videoTracksByMember[primary.memberId],
                        isLiveStreamActive = isLiveStreamActive,
                        isMemberJoinedLive = primary.memberId in connectedLiveMembers,
                        isCameraOn = if (primary.memberId == selfMember) callState.isLocalCameraOn else primary.isCameraEnabled,
                        isFrontCamera = callState.isFrontCamera,
                        tapPulseActive = callState.screenTapPulseMember == primary.memberId,
                        reducedMotion = a11y.reducedMotion,
                        cornerRadius = 0.dp,
                        onTapTile = {
                            if (showMagicPlaySheet) {
                                showMagicPlaySheet = false
                            } else if (!callState.showLiveDrawingOverlay && secondaryList.isNotEmpty()) {
                                spotlightMember = if (spotlightMember == primary.memberId) null else primary.memberId
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Subtle top & bottom gradient scrims so floating controls stay crystal clear
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x8803161B), Color.Transparent)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xAA03161B))
                            )
                        )
                )

                // Always-visible AR Doodle & Sticker Stamp Layer directly over the video stage!
                CallArDoodleCanvasLayer(
                    liveStrokes = liveStrokes,
                    doodleStamps = doodleStamps,
                    isEditMode = callState.showLiveDrawingOverlay && !callState.showVideoArGameOverlay,
                    selectedBrush = selectedBrush,
                    selectedColor = selectedDoodleColor,
                    strokeWidthDp = selectedStrokeWidthDp,
                    selectedStampEmoji = selectedStampEmoji,
                    reducedMotion = a11y.reducedMotion,
                    onCommitStroke = onCommitDrawingStroke,
                    onPlaceStamp = onPlaceDoodleStamp,
                    modifier = Modifier.fillMaxSize()
                )

                // Floating Top-Right PiP Card(s) for Self / Other Family Callers
                if (secondaryList.isNotEmpty() && !callState.showVideoArGameOverlay) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .safeDrawingPadding()
                            .padding(top = 12.dp, end = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        secondaryList.forEach { p ->
                            val prof = profiles.firstOrNull { it.memberId == p.memberId.name }
                            val pipWidth = if (secondaryList.size > 1) 92.dp else 110.dp
                            val pipHeight = if (secondaryList.size > 1) 124.dp else 150.dp
                            key(p.memberId) {
                                CinemaVideoParticipantTile(
                                    participant = p,
                                    profile = prof,
                                    familyUnit = familyUnit,
                                    isLocalSelf = p.memberId == selfMember,
                                    isSpotlight = false,
                                    isCompactPip = true,
                                    isSharingToHolyMoly = holyMolyVisionState.ownerMember == p.memberId,
                                    eglBaseContext = eglBaseContext,
                                    liveVideoTrack = videoTracksByMember[p.memberId],
                                    isLiveStreamActive = isLiveStreamActive,
                                    isMemberJoinedLive = p.memberId in connectedLiveMembers,
                                    isCameraOn = if (p.memberId == selfMember) callState.isLocalCameraOn else p.isCameraEnabled,
                                    isFrontCamera = callState.isFrontCamera,
                                    tapPulseActive = callState.screenTapPulseMember == p.memberId,
                                    reducedMotion = a11y.reducedMotion,
                                    cornerRadius = 22.dp,
                                    onTapTile = {
                                        if (!callState.showLiveDrawingOverlay) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            spotlightMember = p.memberId
                                        }
                                    },
                                    modifier = Modifier.size(width = pipWidth, height = pipHeight)
                                )
                            }
                        }
                    }
                }

                // Synchronized AR Video Arcade Layer when launched from Magic Play
                if (callState.showVideoArGameOverlay) {
                    CallArVideoGameOverlay(
                        selfMember = selfMember,
                        participants = participants.map { it.memberId },
                        gameState = videoArGameState,
                        reducedMotion = a11y.reducedMotion,
                        isSoloPreview = false,
                        onSelectMode = onSelectVideoArGameMode,
                        onRestartRound = onRestartVideoArGame,
                        onReportTargetHit = onReportVideoArGameHit,
                        onApplySuggestedFilter = onSelectArFilter,
                        onNextFaceMimicRound = onNextFaceMimicRound,
                        onVoteFaceMimicWinner = onVoteFaceMimicWinner,
                        onCloseGame = onCloseVideoArGame,
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                            .padding(top = 58.dp, bottom = 94.dp)
                    )
                }

                // Live Doodle Indicator / Quick Clear AR Pill
                if (callState.showLiveDrawingOverlay) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .safeDrawingPadding()
                            .padding(top = 60.dp)
                            .magicalGlass(cornerRadius = 18.dp, darkMode = true, surfaceAlpha = 0.78f)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = ButtercupGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (selectedStampEmoji != null) {
                                "Tap to stick $selectedStampEmoji"
                            } else {
                                "AR Doodle Live"
                            },
                            color = DarkOnSurface,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                } else if (hasAnyDoodles) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .safeDrawingPadding()
                            .padding(top = 60.dp, start = 14.dp)
                            .magicalGlass(cornerRadius = 16.dp, darkMode = true, surfaceAlpha = 0.72f)
                            .clickable(onClick = onClearDoodles)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("quick_clear_doodles_pill"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear AR doodles",
                            tint = ClayCoral,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Clear AR",
                            color = DarkOnSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // =========================================================================
        // 2. MINIMAL FLOATING TOP-LEFT PILL + COMPACT UTILITY ICONS
        // =========================================================================
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .safeDrawingPadding()
                .padding(top = 12.dp, start = 14.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LagoonLiveStatusPill(
                isVoiceStage = isVoiceStage,
                isArGameActive = callState.showVideoArGameOverlay,
                formattedDuration = formattedDuration,
                phase = callState.phase,
                isLiveStreamActive = isLiveStreamActive,
                reducedMotion = a11y.reducedMotion
            )

            // Compact Audio Route Glass Button
            FrostedTopIconButton(
                icon = audioRouteIcon,
                contentDescription = "Switch audio route ($audioRouteDesc)",
                testTag = "call_audio_route_button",
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCycleAudioRoute()
                }
            )

            // Compact Flip Camera Glass Button (only when local camera is on)
            if (callState.isLocalCameraOn) {
                FrostedTopIconButton(
                    icon = Icons.Rounded.Cameraswitch,
                    contentDescription = "Flip camera",
                    testTag = "call_flip_camera_button",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onFlipCamera()
                    }
                )
            }

            // Compact 1-tap "+ Invite" pill if another family member isn't in the call yet
            if (missingFamilyMember != null && (isVoiceStage || orderedParticipants.size < 2)) {
                Row(
                    modifier = Modifier
                        .height(38.dp)
                        .clayPressScale(reducedMotion = a11y.reducedMotion)
                        .claymorphic(
                            cornerRadius = 19.dp,
                            surfaceColor = MintGlowCta,
                            elevation = 6.dp,
                            shadowTint = MintGlowCtaDeep,
                            ledgeDepth = 2.dp
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onInviteMember(missingFamilyMember)
                        }
                        .padding(horizontal = 11.dp)
                        .testTag("invite_third_member_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = "Invite ${familyUnit.displayNameFor(missingFamilyMember)}",
                        tint = MintGlowInk,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = familyUnit.shortNameFor(missingFamilyMember),
                        color = MintGlowInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }
        }

        // =========================================================================
        // 3. BOTTOM OVERLAY STACK: JUDGE MOLY CARD + MAGIC PLAY SHEET + 4-BUTTON DOCK
        // =========================================================================
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Floating Pearl-Clay Judge Moly Companion Card (matches mockup bottom-left!)
            AnimatedVisibility(
                visible = !isVoiceStage &&
                    !callState.showLiveDrawingOverlay &&
                    !callState.showVideoArGameOverlay &&
                    !showMagicPlaySheet,
                enter = fadeIn() + slideInVertically { it / 3 },
                exit = fadeOut() + slideOutVertically { it / 3 },
                modifier = Modifier.align(Alignment.Start)
            ) {
                JudgeMolyFloatingCard(
                    selfMember = selfMember,
                    visionState = holyMolyVisionState,
                    familyUnit = familyUnit,
                    reducedMotion = a11y.reducedMotion,
                    onToggleJudgeMoly = triggerJudgeMolyToggle
                )
            }

            // Sleek Frosted Magic Play Sheet (AR Games, Doodles, Filters, Tap Pulse, Emoji Reactions)
            AnimatedVisibility(
                visible = showMagicPlaySheet && !callState.showLiveDrawingOverlay,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 }
            ) {
                MagicPlayFrostedSheet(
                    isVoiceStage = isVoiceStage,
                    activeFilter = callState.activeFilter,
                    isArGameActive = callState.showVideoArGameOverlay,
                    missingFamilyMember = missingFamilyMember,
                    familyUnit = familyUnit,
                    reducedMotion = a11y.reducedMotion,
                    onToggleArGame = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showMagicPlaySheet = false
                        onToggleVideoArGame()
                    },
                    onToggleDoodle = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showMagicPlaySheet = false
                        onToggleDrawingOverlay()
                    },
                    onTriggerScreenTap = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTriggerScreenTap()
                    },
                    onSelectFilter = { filter ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectArFilter(filter)
                    },
                    onTriggerEmoji = { emoji ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTriggerEmojiBurst(emoji)
                    },
                    onInviteMember = { member ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onInviteMember(member)
                        showMagicPlaySheet = false
                    },
                    onDismiss = { showMagicPlaySheet = false }
                )
            }

            // Bottom Control Dock: AR Doodle Studio when drawing, otherwise our clean 4-Button Lagoon-Glass Dock!
            if (!isVoiceStage && callState.showLiveDrawingOverlay) {
                ArDoodleStudioDock(
                    visible = true,
                    selectedBrush = selectedBrush,
                    selectedColor = selectedDoodleColor,
                    strokeWidthDp = selectedStrokeWidthDp,
                    selectedStampEmoji = selectedStampEmoji,
                    hasAnyDoodles = hasAnyDoodles,
                    reducedMotion = a11y.reducedMotion,
                    onSelectBrush = { selectedBrush = it },
                    onSelectColor = { selectedDoodleColor = it },
                    onCycleStrokeSize = {
                        selectedStrokeWidthDp = when {
                            selectedStrokeWidthDp <= 5.5f -> 7.5f
                            selectedStrokeWidthDp <= 9.5f -> 12.5f
                            else -> 4.5f
                        }
                    },
                    onSelectStamp = { selectedStampEmoji = it },
                    onUndo = onUndoDoodle,
                    onClearAll = onClearDoodles,
                    onCloseDoodleMode = onToggleDrawingOverlay
                )
            } else {
                Row(
                    modifier = Modifier
                        .widthIn(max = 360.dp)
                        .fillMaxWidth()
                        .magicalGlass(
                            cornerRadius = 36.dp,
                            darkMode = true,
                            tintColor = LagoonGlassSurface,
                            surfaceAlpha = 0.72f,
                            elevation = 16.dp
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. Mic
                    LagoonCallDockButton(
                        icon = if (callState.isLocalMicMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        contentDescription = if (callState.isLocalMicMuted) "Unmute microphone" else "Mute microphone",
                        surfaceColor = if (callState.isLocalMicMuted) WalkieAmber else Color.White.copy(alpha = 0.20f),
                        iconTint = Color.White,
                        shadowTint = if (callState.isLocalMicMuted) Color(0xFF92400E) else LagoonNightTop,
                        reducedMotion = a11y.reducedMotion,
                        testTag = "call_mute_button",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (callState.isLocalMicMuted && !hasAudioPerm) {
                                pendingUnmuteAfterPerm = true
                                permLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
                            } else {
                                onToggleMic()
                            }
                        }
                    )

                    // 2. Camera
                    LagoonCallDockButton(
                        icon = if (callState.isLocalCameraOn) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                        contentDescription = if (callState.isLocalCameraOn) "Turn camera off" else "Turn camera on",
                        surfaceColor = if (!callState.isLocalCameraOn) WalkieAmber else Color.White.copy(alpha = 0.20f),
                        iconTint = Color.White,
                        shadowTint = if (!callState.isLocalCameraOn) Color(0xFF92400E) else LagoonNightTop,
                        reducedMotion = a11y.reducedMotion,
                        testTag = "call_camera_button",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (!callState.isLocalCameraOn && !hasCameraPerm) {
                                pendingEnableCameraAfterPerm = true
                                permLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                            } else {
                                onToggleCamera()
                            }
                        }
                    )

                    // 3. Buttercup Gold Magic Play / Games Button (opens Magic Play Sheet)
                    LagoonCallDockButton(
                        icon = if (showMagicPlaySheet) Icons.Rounded.Close else Icons.Rounded.SportsEsports,
                        contentDescription = "Magic Play, AR Games & Filters",
                        surfaceColor = ButtercupGold,
                        iconTint = LagoonTealInk,
                        shadowTint = ButtercupGoldDeep,
                        showActiveDot = hasMagicPlayActive && !showMagicPlaySheet,
                        reducedMotion = a11y.reducedMotion,
                        testTag = "call_magic_play_button",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showMagicPlaySheet = !showMagicPlaySheet
                        }
                    )

                    // 4. Coral Red End Call Button
                    LagoonCallDockButton(
                        icon = Icons.Rounded.CallEnd,
                        contentDescription = "End family call",
                        surfaceColor = ClayCoral,
                        iconTint = Color.White,
                        shadowTint = ClayCoralDeep,
                        reducedMotion = a11y.reducedMotion,
                        testTag = "call_end_button",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onEndCall()
                        }
                    )
                }
            }
        }

        // Flying Emoji Physics Bursts
        EmojiPhysicsBurstOverlay(
            bursts = callState.activeEmojiBursts,
            reducedMotion = a11y.reducedMotion
        )
    }
}

@Composable
private fun LagoonLiveStatusPill(
    isVoiceStage: Boolean,
    isArGameActive: Boolean,
    formattedDuration: String,
    phase: CallPhase,
    isLiveStreamActive: Boolean,
    reducedMotion: Boolean
) {
    val infinite = rememberInfiniteTransition(label = "live_dot")
    val dotAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "live_dot_alpha"
    )

    val label = when {
        phase is CallPhase.Reconnecting -> phase.reason
        isArGameActive -> "AR Game • $formattedDuration"
        !isLiveStreamActive -> "Ringing • $formattedDuration"
        isVoiceStage -> "Voice • $formattedDuration"
        else -> "Family • $formattedDuration"
    }

    Row(
        modifier = Modifier
            .height(38.dp)
            .magicalGlass(
                cornerRadius = 20.dp,
                darkMode = true,
                tintColor = LagoonGlassSurface,
                surfaceAlpha = 0.68f,
                elevation = 8.dp
            )
            .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(
                    (if (phase is CallPhase.Reconnecting || !isLiveStreamActive) ButtercupGold else MintGlowCta)
                        .copy(alpha = if (reducedMotion) 1f else dotAlpha)
                )
        )
        Text(
            text = label,
            color = DarkOnSurface,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FrostedTopIconButton(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .magicalGlass(
                cornerRadius = 19.dp,
                darkMode = true,
                tintColor = LagoonGlassSurface,
                surfaceAlpha = 0.66f,
                elevation = 6.dp
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = DarkOnSurface,
            modifier = Modifier.size(19.dp)
        )
    }
}

/**
 * Floating Warm Pearl-Ivory 3D Clay "Judge Moly" Companion Card (bottom-left above the 4-button dock).
 * Preserves exclusive 1-camera Vision lock so only one caller streams video to Holy Moly at a time.
 */
@Composable
private fun JudgeMolyFloatingCard(
    selfMember: FamilyMemberId,
    visionState: HolyMolyInCallVisionState,
    familyUnit: FamilyUnit,
    reducedMotion: Boolean,
    onToggleJudgeMoly: () -> Unit
) {
    val owner = visionState.ownerMember
    val isOwnedByMe = owner == selfMember
    val isLockedByOther = owner != null && owner != selfMember
    val ownerShortName = owner?.let { familyUnit.shortNameFor(it) }.orEmpty()

    val infinite = rememberInfiniteTransition(label = "judge_moly_pulse")
    val speakScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = if (reducedMotion || !visionState.isSpeaking) 1f else 1.09f,
        animationSpec = infiniteRepeatable(tween(460, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "judge_moly_speak_scale"
    )

    val statusLine = when {
        visionState.liveCaption.isNotBlank() -> visionState.liveCaption
        isOwnedByMe && visionState.isConnecting -> "Opening my eyes on your cam…"
        isOwnedByMe -> "Watching your cam! Tap to stop"
        isLockedByOther -> "Watching $ownerShortName's cam right now"
        else -> "Tap to let Judge Moly watch & cheer!"
    }

    Row(
        modifier = Modifier
            .widthIn(max = 278.dp)
            .clayPressScale(reducedMotion = reducedMotion)
            .pearlClay3D(
                cornerRadius = 24.dp,
                darkMode = false,
                surfaceColor = PearlClayLight,
                elevation = 12.dp,
                ledgeDepth = 3.5.dp
            )
            .clickable(onClick = onToggleJudgeMoly)
            .padding(horizontal = 11.dp, vertical = 9.dp)
            .testTag("holy_moly_incall_cam_toggle"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_avatar_holy_moly_1796646224637),
                contentDescription = "Judge Holy Moly",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(46.dp)
                    .graphicsLayer {
                        scaleX = speakScale
                        scaleY = speakScale
                    }
                    .clip(CircleShape)
                    .border(
                        width = if (visionState.isSpeaking || isOwnedByMe) 2.5.dp else 1.6.dp,
                        color = when {
                            visionState.isSpeaking -> ButtercupGold
                            isOwnedByMe -> MintGlowCta
                            isLockedByOther -> WalkieAmber
                            else -> LagoonTeal
                        },
                        shape = CircleShape
                    )
            )
            when {
                isOwnedByMe && visionState.isConnecting -> {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(16.dp),
                        color = LagoonTeal,
                        strokeWidth = 2.dp
                    )
                }
                visionState.isSpeaking -> {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(ButtercupGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = LagoonTealInk,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
                isLockedByOther -> {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(WalkieAmber),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Locked",
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Judge Moly",
                    color = LagoonTealDeep,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when {
                                isOwnedByMe -> MintGlowCta
                                isLockedByOther -> ButtercupGold.copy(alpha = 0.45f)
                                else -> SeafoamShadowTint.copy(alpha = 0.25f)
                            }
                        )
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = when {
                            isOwnedByMe -> "ON"
                            isLockedByOther -> "BUSY"
                            else -> "CAM"
                        },
                        color = LagoonTealInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 9.5.sp,
                        maxLines = 1
                    )
                }
            }

            Text(
                text = statusLine,
                color = LagoonTealInk,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                lineHeight = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Clean Frosted Lagoon-Glass "Magic Play" Sheet opened from the Buttercup Gold Gamepad button.
 * Houses AR Games, Live AR Doodles, Tap Pulse, Funny AR Filters, and Emoji Reactions cleanly off the video stage.
 */
@Composable
private fun MagicPlayFrostedSheet(
    isVoiceStage: Boolean,
    activeFilter: ArFilterType,
    isArGameActive: Boolean,
    missingFamilyMember: FamilyMemberId?,
    familyUnit: FamilyUnit,
    reducedMotion: Boolean,
    onToggleArGame: () -> Unit,
    onToggleDoodle: () -> Unit,
    onTriggerScreenTap: () -> Unit,
    onSelectFilter: (ArFilterType) -> Unit,
    onTriggerEmoji: (String) -> Unit,
    onInviteMember: (FamilyMemberId) -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .widthIn(max = 460.dp)
            .fillMaxWidth()
            .magicalGlass(
                cornerRadius = 26.dp,
                darkMode = true,
                tintColor = LagoonNightMid,
                surfaceAlpha = 0.88f,
                elevation = 16.dp
            )
            .padding(14.dp)
            .testTag("call_magic_play_sheet"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Magic Play",
                color = DarkOnSurface,
                fontWeight = FontWeight.Black,
                fontSize = 15.5.sp,
                maxLines = 1
            )
            if (missingFamilyMember != null) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(MintGlowCta)
                        .clickable { onInviteMember(missingFamilyMember) }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        tint = MintGlowInk,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "+ ${familyUnit.shortNameFor(missingFamilyMember)}",
                        color = MintGlowInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.5.sp,
                        maxLines = 1
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close Magic Play",
                    tint = DarkOnSurfaceMuted,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(onClick = onDismiss)
                )
            }
        }

        // Quick Action Tiles: AR Games, AR Doodle, Tap Pulse
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!isVoiceStage) {
                MagicPlayActionTile(
                    label = if (isArGameActive) "Stop Game" else "AR Games",
                    icon = Icons.Rounded.SportsEsports,
                    surfaceColor = ButtercupGold,
                    contentColor = LagoonTealInk,
                    shadowTint = ButtercupGoldDeep,
                    reducedMotion = reducedMotion,
                    testTag = "call_ar_video_game_button",
                    modifier = Modifier.weight(1f),
                    onClick = onToggleArGame
                )
                MagicPlayActionTile(
                    label = "Doodle",
                    icon = Icons.Rounded.Brush,
                    surfaceColor = MintGlowCta,
                    contentColor = MintGlowInk,
                    shadowTint = MintGlowCtaDeep,
                    reducedMotion = reducedMotion,
                    testTag = "call_drawing_overlay_button",
                    modifier = Modifier.weight(1f),
                    onClick = onToggleDoodle
                )
            }
            MagicPlayActionTile(
                label = "Tap Pulse",
                icon = Icons.Rounded.TouchApp,
                surfaceColor = LagoonTeal,
                contentColor = Color.White,
                shadowTint = LagoonTealDeep,
                reducedMotion = reducedMotion,
                testTag = "call_tap_pulse_button",
                modifier = Modifier.weight(1f),
                onClick = onTriggerScreenTap
            )
        }

        // Funny AR Filters Row (Video Call Only)
        if (!isVoiceStage) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ArFilterType.entries.forEach { filter ->
                    val selected = activeFilter == filter
                    Row(
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (selected) MintGlowCta else Color.White.copy(alpha = 0.12f)
                            )
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) ButtercupGold else LagoonGlassRim.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { onSelectFilter(filter) }
                            .padding(horizontal = 11.dp)
                            .testTag("ar_filter_${filter.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(text = filter.emoji, fontSize = 16.sp)
                        Text(
                            text = filter.label,
                            color = if (selected) MintGlowInk else DarkOnSurface,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 1-Tap Emoji Reactions Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("😂", "💖", "🚀", "🦕", "👋", "🎉").forEach { emoji ->
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clayPressScale(reducedMotion = reducedMotion)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, LagoonGlassRim.copy(alpha = 0.32f), CircleShape)
                        .clickable { onTriggerEmoji(emoji) }
                        .testTag("emoji_burst_$emoji"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 20.sp)
                }
            }
        }
    }
}

@Composable
private fun MagicPlayActionTile(
    label: String,
    icon: ImageVector,
    surfaceColor: Color,
    contentColor: Color,
    shadowTint: Color,
    reducedMotion: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(44.dp)
            .clayPressScale(reducedMotion = reducedMotion)
            .claymorphic(
                cornerRadius = 18.dp,
                surfaceColor = surfaceColor,
                elevation = 6.dp,
                shadowTint = shadowTint,
                ledgeDepth = 2.6.dp
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = contentColor,
            fontWeight = FontWeight.Black,
            fontSize = 12.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LagoonCallDockButton(
    icon: ImageVector,
    contentDescription: String,
    surfaceColor: Color,
    iconTint: Color,
    shadowTint: Color,
    reducedMotion: Boolean,
    testTag: String,
    showActiveDot: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clayPressScale(reducedMotion = reducedMotion)
            .claymorphic(
                cornerRadius = 28.dp,
                surfaceColor = surfaceColor,
                elevation = 8.dp,
                shadowTint = shadowTint,
                ledgeDepth = 2.8.dp
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(25.dp)
        )
        if (showActiveDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(9.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(MintGlowCta)
                    .border(1.4.dp, LagoonTealInk, CircleShape)
            )
        }
    }
}

/**
 * Calm Cosmic Lagoon Voice Campfire stage when cameras are off.
 */
@Composable
private fun OrbitalLagoonVoiceStage(
    selfMember: FamilyMemberId,
    participants: List<CallParticipantState>,
    profiles: List<UserProfileEntity>,
    familyUnit: FamilyUnit,
    isLiveStreamActive: Boolean,
    connectedLiveMembers: Set<FamilyMemberId>,
    tapPulseMember: FamilyMemberId?,
    reducedMotion: Boolean,
    onUpgradeToVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "voice_constellation")
    val orbitPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "orbit_phase"
    )
    val pulseScale by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = if (reducedMotion) 1.0f else 1.12f,
        animationSpec = infiniteRepeatable(tween(820, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "voice_ring_scale"
    )

    val activeSpeakerHalo = participants.firstOrNull { it.isSpeaking }?.memberId?.haloColor()
        ?: MintGlowCta

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        activeSpeakerHalo.copy(alpha = 0.22f),
                        LagoonNightMid,
                        LagoonNightTop
                    )
                )
            )
            .border(1.4.dp, LagoonGlassRim.copy(alpha = 0.28f), RoundedCornerShape(30.dp))
            .testTag("voice_call_stage")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.48f
            val baseR = minOf(size.width, size.height) * 0.24f

            listOf(1f, 1.48f, 1.92f).forEachIndexed { idx, mult ->
                drawCircle(
                    color = MintGlowCta.copy(alpha = 0.12f - idx * 0.03f),
                    radius = baseR * mult,
                    center = Offset(cx, cy),
                    style = Stroke(
                        width = 1.4.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 16f), orbitPhase * 120f)
                    )
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .magicalGlass(cornerRadius = 18.dp, darkMode = true, surfaceAlpha = 0.65f)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhoneInTalk,
                    contentDescription = null,
                    tint = MintGlowCta,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = "Family Voice Radio",
                    color = DarkOnSurface,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    maxLines = 1
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                participants.forEach { p ->
                    val prof = profiles.firstOrNull { it.memberId == p.memberId.name }
                    val badge = runCatching {
                        BadgeElement.valueOf(prof?.badgeElement ?: BadgeElement.STARLIGHT.name)
                    }.getOrDefault(BadgeElement.STARLIGHT)
                    val halo = p.memberId.haloColor()
                    val isSelf = p.memberId == selfMember
                    val isJoined = isSelf || (p.memberId in connectedLiveMembers) || p.isConnected
                    val isPulsing = p.isSpeaking || tapPulseMember == p.memberId
                    val shortName = familyUnit.shortNameFor(p.memberId)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier.size(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val bars = 24
                                val innerR = 44.dp.toPx()
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val energy = if (p.isMuted || !isJoined) 0.08f else p.audioLevel.coerceIn(0.12f, 1f)
                                for (i in 0 until bars) {
                                    val angle = (i.toFloat() / bars) * 2f * PI.toFloat() + orbitPhase * 2f * PI.toFloat()
                                    val wave = 0.5f + 0.5f * sin(angle * 3f + orbitPhase * 12f)
                                    val barLen = if (isPulsing) 5.dp.toPx() + energy * wave * 13.dp.toPx() else 3.dp.toPx()
                                    drawLine(
                                        color = MintGlowCta.copy(alpha = if (isPulsing) 0.85f else 0.24f),
                                        start = Offset(center.x + cos(angle) * innerR, center.y + sin(angle) * innerR),
                                        end = Offset(center.x + cos(angle) * (innerR + barLen), center.y + sin(angle) * (innerR + barLen)),
                                        strokeWidth = 2.4.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }
                            }

                            if (isPulsing) {
                                Box(
                                    modifier = Modifier
                                        .size(98.dp)
                                        .graphicsLayer {
                                            scaleX = pulseScale
                                            scaleY = pulseScale
                                        }
                                        .clip(CircleShape)
                                        .background(halo.copy(alpha = 0.22f))
                                        .border(2.2.dp, MintGlowCta, CircleShape)
                                )
                            }
                            FamilyMemberAvatar(
                                member = p.memberId,
                                customPhotoUri = prof?.customPhotoUri,
                                badge = badge,
                                size = 82.dp,
                                showBadge = true
                            )
                            if (p.isMuted) {
                                Surface(
                                    shape = CircleShape,
                                    color = ClayCoral,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(10.dp)
                                        .size(24.dp)
                                        .border(2.dp, LagoonNightTop, CircleShape)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.MicOff,
                                            contentDescription = "Muted",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = if (isSelf) "$shortName (Me)" else shortName,
                            color = DarkOnSurface,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            AudioWaveformBars(
                                level = if (p.isMuted || !isJoined) 0f else p.audioLevel,
                                barColor = MintGlowCta
                            )
                            Text(
                                text = when {
                                    p.isMuted -> "Muted"
                                    !isSelf && isLiveStreamActive && !isJoined -> "Ringing…"
                                    p.isSpeaking -> "Speaking"
                                    else -> "Live"
                                },
                                color = DarkOnSurfaceMuted,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // 1-tap Upgrade to Video
            Row(
                modifier = Modifier
                    .clayPressScale(reducedMotion = reducedMotion)
                    .claymorphic(
                        cornerRadius = 22.dp,
                        surfaceColor = MintGlowCta,
                        elevation = 8.dp,
                        shadowTint = MintGlowCtaDeep,
                        ledgeDepth = 3.dp
                    )
                    .clickable(onClick = onUpgradeToVideo)
                    .padding(horizontal = 18.dp, vertical = 11.dp)
                    .testTag("upgrade_voice_to_video_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Videocam,
                    contentDescription = "Turn on camera",
                    tint = MintGlowInk,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = "Turn On Camera",
                    color = MintGlowInk,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.5.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun CinemaVideoParticipantTile(
    participant: CallParticipantState,
    profile: UserProfileEntity?,
    familyUnit: FamilyUnit,
    isLocalSelf: Boolean,
    isSpotlight: Boolean,
    isCompactPip: Boolean,
    isSharingToHolyMoly: Boolean = false,
    eglBaseContext: EglBase.Context?,
    liveVideoTrack: VideoTrack?,
    isLiveStreamActive: Boolean,
    isMemberJoinedLive: Boolean,
    isCameraOn: Boolean,
    isFrontCamera: Boolean,
    tapPulseActive: Boolean,
    reducedMotion: Boolean,
    cornerRadius: Dp,
    onTapTile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val halo = participant.memberId.haloColor()
    val badge = runCatching {
        BadgeElement.valueOf(profile?.badgeElement ?: BadgeElement.STARLIGHT.name)
    }.getOrDefault(BadgeElement.STARLIGHT)
    val shortName = familyUnit.shortNameFor(participant.memberId)

    val tileShape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(tileShape)
            .background(LagoonNightTop)
            .then(
                if (cornerRadius > 0.dp) {
                    Modifier.border(
                        width = when {
                            tapPulseActive -> 3.5.dp
                            isSharingToHolyMoly -> 2.8.dp
                            participant.isSpeaking -> 2.6.dp
                            else -> 2.dp
                        },
                        color = when {
                            tapPulseActive -> ButtercupGold
                            isSharingToHolyMoly -> MintGlowCta
                            participant.isSpeaking -> MintGlowCta
                            else -> PearlClayLight.copy(alpha = 0.88f)
                        },
                        shape = tileShape
                    )
                } else if (tapPulseActive) {
                    Modifier.border(4.dp, ButtercupGold)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onTapTile)
    ) {
        if (eglBaseContext != null && liveVideoTrack != null && (if (isLocalSelf) isCameraOn else true)) {
            NativeWebRtcVideoView(
                eglBaseContext = eglBaseContext,
                videoTrack = liveVideoTrack,
                mirror = isLocalSelf && isFrontCamera,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            listOf(halo.copy(alpha = 0.24f), LagoonNightMid, LagoonNightTop)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (isCompactPip) 4.dp else 10.dp)
                ) {
                    FamilyMemberAvatar(
                        member = participant.memberId,
                        customPhotoUri = profile?.customPhotoUri,
                        badge = badge,
                        size = if (isCompactPip) 52.dp else if (isSpotlight) 104.dp else 72.dp
                    )
                    if (!isCompactPip) {
                        val subLabel = when {
                            isLiveStreamActive && !isLocalSelf && !isMemberJoinedLive -> "Ringing…"
                            !isCameraOn -> "Camera off"
                            else -> null
                        }
                        if (subLabel != null) {
                            Text(
                                text = subLabel,
                                color = DarkOnSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Audio-Reactive Funny AR Filter Mask over the video
        CallArFilterOverlay(
            filter = participant.activeFilter,
            audioLevel = if (participant.isMuted) 0f else participant.audioLevel,
            reducedMotion = reducedMotion,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle Holy Moly Eye badge when this caller owns Judge Moly's camera
        if (isSharingToHolyMoly && !isCompactPip) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .safeDrawingPadding()
                    .padding(top = 58.dp, start = 14.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(LagoonGlassSurface.copy(alpha = 0.85f))
                    .border(1.2.dp, MintGlowCta, RoundedCornerShape(14.dp))
                    .padding(horizontal = 9.dp, vertical = 4.dp)
                    .testTag("holy_moly_owner_tile_badge")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Visibility,
                    contentDescription = "Judge Moly sees this camera",
                    tint = ButtercupGold,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Judge Moly Live",
                    color = DarkOnSurface,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }

        // Muted dot top-right on PiP or bottom-right
        if (participant.isMuted) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(if (isCompactPip) 6.dp else 14.dp)
                    .size(if (isCompactPip) 22.dp else 28.dp)
                    .clip(CircleShape)
                    .background(ClayCoral),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MicOff,
                    contentDescription = "$shortName is muted",
                    tint = Color.White,
                    modifier = Modifier.size(if (isCompactPip) 13.dp else 16.dp)
                )
            }
        }

        // Crisp Nameplate (compact "Me" pill on PiP; subtle nameplate on primary)
        if (isCompactPip) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(7.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Videocam,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(11.dp)
                )
                Text(
                    text = if (isLocalSelf) "Me" else shortName,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else if (!isSpotlight) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.52f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isLocalSelf) "$shortName (Me)" else shortName,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun AudioWaveformBars(level: Float, barColor: Color) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(0.45f, 0.95f, 0.65f, 0.85f, 0.5f).forEach { factor ->
            val h = (5 + (level * factor * 14)).dp
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(h)
                    .clip(CircleShape)
                    .background(if (level > 0.05f) barColor else Color.White.copy(alpha = 0.30f))
            )
        }
    }
}

@Composable
fun CameraXLivePreview(
    useFrontCamera: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            id = R.id.camerax_live_preview
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    var boundCameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }

    DisposableEffect(lifecycleOwner, useFrontCamera) {
        var disposed = false
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            if (disposed) return@addListener
            runCatching {
                val cameraProvider = cameraProviderFuture.get()
                boundCameraProvider = cameraProvider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val selector = if (useFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            disposed = true
            runCatching { boundCameraProvider?.unbindAll() }
            boundCameraProvider = null
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}

@Composable
private fun NativeWebRtcVideoView(
    eglBaseContext: EglBase.Context,
    videoTrack: VideoTrack,
    mirror: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val renderer = remember(eglBaseContext) {
        WebRtcTextureVideoView(context).apply {
            init(eglBaseContext)
        }
    }
    var attachedTrack by remember(renderer) { mutableStateOf<VideoTrack?>(null) }

    LaunchedEffect(renderer, mirror) {
        runCatching { renderer.setMirror(mirror) }
    }

    DisposableEffect(videoTrack, renderer) {
        runCatching {
            videoTrack.addSink(renderer)
            attachedTrack = videoTrack
        }
        onDispose {
            runCatching { videoTrack.removeSink(renderer) }
            if (attachedTrack == videoTrack) {
                attachedTrack = null
            }
        }
    }

    AndroidView(
        factory = { renderer },
        onRelease = { view ->
            runCatching { attachedTrack?.removeSink(view) }
            attachedTrack = null
            runCatching { view.release() }
        },
        modifier = modifier
    )
}
