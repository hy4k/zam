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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Cameraswitch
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.theme.CrimsonDecline
import com.example.ui.theme.ElectricRocket
import com.example.ui.theme.EmeraldAccept
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.MintTreehouse
import com.example.ui.theme.PurpleChest
import com.example.ui.theme.WalkieAmber
import com.example.ui.theme.liquidGlass
import org.webrtc.EglBase
import org.webrtc.VideoTrack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
    BackHandler { onEndCall() }

    val context = LocalContext.current
    val a11y = LocalKinNestAccessibility.current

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
            // Default: put remote family member on top so you see them largest first!
            val remoteFirst = participants.firstOrNull { it.memberId != selfMember }
            if (remoteFirst != null) {
                listOf(remoteFirst) + participants.filterNot { it.memberId == remoteFirst.memberId }
            } else {
                participants
            }
        }
    }

    val missingThirdMember = familyUnit.activeSlots.firstOrNull { m ->
        participants.none { it.memberId == m }
    }

    val mins = callState.durationSeconds / 60
    val secs = callState.durationSeconds % 60
    val formattedDuration = "%02d:%02d".format(mins, secs)

    val anyVideoActive = callState.isLocalCameraOn || videoTracksByMember.isNotEmpty()
    val isVoiceStage = !anyVideoActive
    val hasAnyDoodles = liveStrokes.isNotEmpty() || doodleStamps.isNotEmpty()

    val (audioRouteIcon, audioRouteDesc) = when (callState.audioRoute) {
        AudioRoute.SPEAKER -> Icons.Rounded.SpeakerPhone to "Speaker"
        AudioRoute.BLUETOOTH -> Icons.Rounded.BluetoothAudio to "Bluetooth"
        AudioRoute.EARPIECE -> Icons.Rounded.Hearing to "Earpiece"
    }

    val stageBgBrush = if (isVoiceStage) {
        Brush.verticalGradient(
            listOf(Color(0xFF0E172A), Color(0xFF1E1B3A), Color(0xFF121826))
        )
    } else {
        Brush.verticalGradient(
            listOf(Color(0xFF0B1120), Color(0xFF111827), Color(0xFF090D16))
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(stageBgBrush)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Sleek Top Studio HUD Pill
            StudioCallTopHud(
                isVoiceStage = isVoiceStage,
                formattedDuration = formattedDuration,
                phase = callState.phase,
                isLiveStreamActive = isLiveStreamActive,
                networkQualityLabel = callState.networkQualityLabel,
                audioRouteDesc = audioRouteDesc,
                activeFilter = callState.activeFilter,
                missingThirdMember = missingThirdMember,
                familyUnit = familyUnit,
                reducedMotion = a11y.reducedMotion,
                onInviteMember = onInviteMember
            )

            // 2. Main Stage: Orbital Starlight Voice Campfire OR Magic Cinema Video + AR Doodle Studio
            if (isVoiceStage) {
                OrbitalStarlightVoiceStage(
                    selfMember = selfMember,
                    participants = participants,
                    profiles = profiles,
                    isLiveStreamActive = isLiveStreamActive,
                    connectedLiveMembers = connectedLiveMembers,
                    tapPulseMember = callState.screenTapPulseMember,
                    reducedMotion = a11y.reducedMotion,
                    onUpgradeToVideo = {
                        if (!hasCameraPerm) {
                            pendingEnableCameraAfterPerm = true
                            permLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                        } else {
                            onToggleCamera()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .then(
                            if (callState.showLiveDrawingOverlay) {
                                Modifier.border(
                                    width = 2.5.dp,
                                    brush = Brush.linearGradient(
                                        listOf(Color(0xFFFF3B8D), Color(0xFF00E5FF), Color(0xFFFFD60A))
                                    ),
                                    shape = RoundedCornerShape(28.dp)
                                )
                            } else {
                                Modifier
                            }
                        )
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val primary = orderedParticipants.first()
                        val primaryProfile = profiles.firstOrNull { it.memberId == primary.memberId.name }
                        key(primary.memberId) {
                            CinemaVideoParticipantTile(
                                participant = primary,
                                profile = primaryProfile,
                                isLocalSelf = primary.memberId == selfMember,
                                isSpotlight = orderedParticipants.size > 1,
                                isSharingToHolyMoly = holyMolyVisionState.ownerMember == primary.memberId,
                                eglBaseContext = eglBaseContext,
                                liveVideoTrack = videoTracksByMember[primary.memberId],
                                isLiveStreamActive = isLiveStreamActive,
                                isMemberJoinedLive = primary.memberId in connectedLiveMembers,
                                isCameraOn = if (primary.memberId == selfMember) callState.isLocalCameraOn else primary.isCameraEnabled,
                                isFrontCamera = callState.isFrontCamera,
                                tapPulseActive = callState.screenTapPulseMember == primary.memberId,
                                reducedMotion = a11y.reducedMotion,
                                onTapTile = {
                                    if (!callState.showLiveDrawingOverlay && orderedParticipants.size > 1) {
                                        spotlightMember = if (spotlightMember == primary.memberId) null else primary.memberId
                                    }
                                },
                                modifier = Modifier
                                    .weight(1.35f)
                                    .fillMaxWidth()
                            )
                        }

                        if (orderedParticipants.size > 1) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                orderedParticipants.drop(1).forEach { p ->
                                    val prof = profiles.firstOrNull { it.memberId == p.memberId.name }
                                    key(p.memberId) {
                                        CinemaVideoParticipantTile(
                                            participant = p,
                                            profile = prof,
                                            isLocalSelf = p.memberId == selfMember,
                                            isSpotlight = false,
                                            isSharingToHolyMoly = holyMolyVisionState.ownerMember == p.memberId,
                                            eglBaseContext = eglBaseContext,
                                            liveVideoTrack = videoTracksByMember[p.memberId],
                                            isLiveStreamActive = isLiveStreamActive,
                                            isMemberJoinedLive = p.memberId in connectedLiveMembers,
                                            isCameraOn = if (p.memberId == selfMember) callState.isLocalCameraOn else p.isCameraEnabled,
                                            isFrontCamera = callState.isFrontCamera,
                                            tapPulseActive = callState.screenTapPulseMember == p.memberId,
                                            reducedMotion = a11y.reducedMotion,
                                            onTapTile = {
                                                if (!callState.showLiveDrawingOverlay) {
                                                    spotlightMember = p.memberId
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxSize()
                                        )
                                    }
                                }
                            }
                        }
                    }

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

                    // Super-Advanced 60fps Synchronized AR Video Arcade Layer right over the live video!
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
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Subtle live-mode chip when drawing OR quick clear pill when doodles persist
                    if (callState.showLiveDrawingOverlay) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xCC1E1035),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 10.dp)
                                .border(1.dp, Color(0xFFFFD60A).copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD60A),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (selectedStampEmoji != null) {
                                        "Tap anywhere to stick $selectedStampEmoji"
                                    } else {
                                        "AR Doodle Live • Draw right on video!"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White
                                )
                            }
                        }
                    } else if (hasAnyDoodles) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Black.copy(alpha = 0.62f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .clickable(onClick = onClearDoodles)
                                .testTag("quick_clear_doodles_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteSweep,
                                    contentDescription = "Clear AR doodles",
                                    tint = Color(0xFFFCA5A5),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Clear AR",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // 2.5. Exclusive 1-Camera Holy Moly Live Video Vision Dock (all callers see status; ONLY 1 caller can switch ON at a time!)
            if (!isVoiceStage && !callState.showLiveDrawingOverlay && !callState.showVideoArGameOverlay) {
                HolyMolyExclusiveCamBar(
                    selfMember = selfMember,
                    visionState = holyMolyVisionState,
                    reducedMotion = a11y.reducedMotion,
                    onToggleHolyMolyCam = {
                        val isLockedByOther = holyMolyVisionState.ownerMember != null &&
                            holyMolyVisionState.ownerMember != selfMember
                        if (isLockedByOther) {
                            // Still invoke so ViewModel emits the friendly lock notice snackbar
                            onToggleHolyMolyCamera()
                        } else if (holyMolyVisionState.ownerMember == selfMember) {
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
                )
            }

            // 3. Floating AR Doodle Studio Dock (when drawing) OR Funny AR Filter + Reaction Carousel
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
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isVoiceStage) {
                        ArFilterType.entries.forEach { filter ->
                            val selected = callState.activeFilter == filter
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (selected) PurpleChest else Color.White.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .height(44.dp)
                                    .border(
                                        width = if (selected) 1.8.dp else 1.dp,
                                        color = if (selected) Color(0xFFFFD60A) else Color.White.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .clickable { onSelectArFilter(filter) }
                                    .testTag("ar_filter_${filter.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = filter.emoji, fontSize = 18.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = filter.label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    } else {
                        // Voice Call Vibe Reactions
                        listOf(
                            "😂" to "Haha!",
                            "💖" to "Hug",
                            "🚀" to "Zoom!",
                            "🎉" to "Yay!",
                            "🦕" to "Roar!",
                            "👏" to "Bravo!"
                        ).forEach { (emoji, label) ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .height(44.dp)
                                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(20.dp))
                                    .clickable { onTriggerEmojiBurst(emoji) }
                                    .testTag("emoji_burst_$emoji")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(text = emoji, fontSize = 18.sp)
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    if (!isVoiceStage) {
                        listOf("🚀", "💖", "😂", "🦕", "👋", "🎉").forEach { emoji ->
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .size(44.dp)
                                    .clickable { onTriggerEmojiBurst(emoji) }
                                    .testTag("emoji_burst_$emoji")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = emoji, fontSize = 20.sp)
                                }
                            }
                        }
                    }
                }
            }

            // 4. Lower-Third Tactile Control Deck (48dp+ accessible targets)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .liquidGlass(
                        shape = RoundedCornerShape(30.dp),
                        surfaceAlpha = 0.24f,
                        tintColor = Color.White,
                        reducedMotion = a11y.reducedMotion
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(30.dp))
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CallClayControlButton(
                    icon = if (callState.isLocalMicMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                    contentDescription = if (callState.isLocalMicMuted) "Unmute microphone" else "Mute microphone",
                    color = if (callState.isLocalMicMuted) WalkieAmber else Color.White.copy(alpha = 0.22f),
                    testTag = "call_mute_button",
                    onClick = {
                        if (callState.isLocalMicMuted && !hasAudioPerm) {
                            pendingUnmuteAfterPerm = true
                            permLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
                        } else {
                            onToggleMic()
                        }
                    }
                )
                CallClayControlButton(
                    icon = if (callState.isLocalCameraOn) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                    contentDescription = if (callState.isLocalCameraOn) "Turn camera off" else "Turn camera on",
                    color = if (!callState.isLocalCameraOn) WalkieAmber else Color.White.copy(alpha = 0.22f),
                    testTag = "call_camera_button",
                    onClick = {
                        if (!callState.isLocalCameraOn && !hasCameraPerm) {
                            pendingEnableCameraAfterPerm = true
                            permLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                        } else {
                            onToggleCamera()
                        }
                    }
                )
                if (callState.isLocalCameraOn) {
                    CallClayControlButton(
                        icon = Icons.Rounded.Cameraswitch,
                        contentDescription = "Flip camera",
                        color = Color.White.copy(alpha = 0.22f),
                        testTag = "call_flip_camera_button",
                        onClick = onFlipCamera
                    )
                }
                CallClayControlButton(
                    icon = audioRouteIcon,
                    contentDescription = "Switch audio route ($audioRouteDesc)",
                    color = MintTreehouse.copy(alpha = 0.82f),
                    testTag = "call_audio_route_button",
                    onClick = onCycleAudioRoute
                )
                CallClayControlButton(
                    icon = Icons.Rounded.TouchApp,
                    contentDescription = "Tap pulse all screens",
                    color = ElectricRocket,
                    testTag = "call_tap_pulse_button",
                    onClick = onTriggerScreenTap
                )
                if (!isVoiceStage) {
                    CallClayControlButton(
                        icon = Icons.Rounded.SportsEsports,
                        contentDescription = "AR Video Arcade Games",
                        color = if (callState.showVideoArGameOverlay) Color(0xFF06B6D4) else Color(0xFF0EA5E9).copy(alpha = 0.72f),
                        testTag = "call_ar_video_game_button",
                        onClick = onToggleVideoArGame
                    )
                    CallClayControlButton(
                        icon = Icons.Rounded.Brush,
                        contentDescription = "AR Doodle Studio",
                        color = if (callState.showLiveDrawingOverlay) PurpleChest else Color(0xFF7C3AED).copy(alpha = 0.72f),
                        testTag = "call_drawing_overlay_button",
                        onClick = onToggleDrawingOverlay
                    )
                }
                CallClayControlButton(
                    icon = Icons.Rounded.CallEnd,
                    contentDescription = "End family call",
                    color = CrimsonDecline,
                    testTag = "call_end_button",
                    onClick = onEndCall
                )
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
private fun StudioCallTopHud(
    isVoiceStage: Boolean,
    formattedDuration: String,
    phase: CallPhase,
    isLiveStreamActive: Boolean,
    networkQualityLabel: String,
    audioRouteDesc: String,
    activeFilter: ArFilterType,
    missingThirdMember: FamilyMemberId?,
    familyUnit: FamilyUnit = FamilyUnit.legacyDefault(),
    reducedMotion: Boolean,
    onInviteMember: (FamilyMemberId) -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "live_dot")
    val dotAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "live_dot_alpha"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                shape = RoundedCornerShape(24.dp),
                surfaceAlpha = 0.22f,
                tintColor = Color.White,
                reducedMotion = reducedMotion
            )
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(
                    (if (phase is CallPhase.Reconnecting) WalkieAmber else EmeraldAccept)
                        .copy(alpha = if (reducedMotion) 1f else dotAlpha)
                )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = when {
                        phase is CallPhase.Reconnecting -> phase.reason
                        isVoiceStage -> "Starlight Voice • $formattedDuration"
                        else -> "Magic Video • $formattedDuration"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isLiveStreamActive) EmeraldAccept else WalkieAmber
                ) {
                    Text(
                        text = if (isLiveStreamActive) "ON AIR" else "RINGING",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = buildString {
                    append("$networkQualityLabel • $audioRouteDesc")
                    if (!isVoiceStage && activeFilter != ArFilterType.NONE) {
                        append(" • ${activeFilter.emoji} ${activeFilter.label}")
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.78f),
                maxLines = 1
            )
        }
        if (missingThirdMember != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElectricRocket,
                modifier = Modifier
                    .clickable { onInviteMember(missingThirdMember) }
                    .testTag("invite_third_member_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = "Invite ${familyUnit.displayNameFor(missingThirdMember)}",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "+ ${familyUnit.shortNameFor(missingThirdMember)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * Unique "Orbital Starlight Campfire" voice stage with animated constellations,
 * multi-ring circular audio visualizers, and reactive aurora glow.
 */
@Composable
private fun OrbitalStarlightVoiceStage(
    selfMember: FamilyMemberId,
    participants: List<CallParticipantState>,
    profiles: List<UserProfileEntity>,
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
        targetValue = if (reducedMotion) 1.0f else 1.15f,
        animationSpec = infiniteRepeatable(tween(820, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "voice_ring_scale"
    )

    val activeSpeakerHalo = participants.firstOrNull { it.isSpeaking }?.memberId?.haloColor()
        ?: Color(0xFF38BDF8)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        activeSpeakerHalo.copy(alpha = 0.24f),
                        Color(0xFF171E38),
                        Color(0xFF0C1222)
                    )
                )
            )
            .border(1.5.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(30.dp))
            .testTag("voice_call_stage")
    ) {
        // Animated Starfield + Orbital Resonance Rings behind the speakers
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.48f
            val baseR = minOf(size.width, size.height) * 0.24f

            // Subtle rotating constellation orbits
            listOf(1f, 1.48f, 1.92f).forEachIndexed { idx, mult ->
                drawCircle(
                    color = activeSpeakerHalo.copy(alpha = 0.12f - idx * 0.03f),
                    radius = baseR * mult,
                    center = Offset(cx, cy),
                    style = Stroke(
                        width = 1.4.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 16f), orbitPhase * 120f)
                    )
                )
            }

            // Drifting golden & starlight twinkles
            val starCoords = listOf(
                0.12f to 0.16f, 0.85f to 0.14f, 0.22f to 0.78f,
                0.78f to 0.74f, 0.50f to 0.10f, 0.10f to 0.48f,
                0.90f to 0.46f, 0.36f to 0.86f, 0.68f to 0.88f
            )
            starCoords.forEachIndexed { i, (sx, sy) ->
                val twinkle = if (reducedMotion) 0.75f else {
                    0.35f + 0.65f * sin(orbitPhase * 2f * PI.toFloat() * 2f + i * 1.1f).coerceAtLeast(0f)
                }
                drawCircle(
                    color = if (i % 2 == 0) Color(0xFFFFF59D).copy(alpha = twinkle) else Color.White.copy(alpha = twinkle * 0.8f),
                    radius = (2.5f + (i % 3) * 1.4f).dp.toPx(),
                    center = Offset(size.width * sx, size.height * sy)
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
            // Cozy Radio Room Badge
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.10f),
                modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhoneInTalk,
                        contentDescription = null,
                        tint = EmeraldAccept,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Starlight Family Radio",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                }
            }

            // Participants Row with Circular Radial Audio Visualizers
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

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier.size(126.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // Radial Circular Audio Visualizer Bars around speaking avatar
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val bars = 24
                                val innerR = 46.dp.toPx()
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val energy = if (p.isMuted || !isJoined) 0.08f else (p.audioLevel.coerceIn(0.12f, 1f))
                                for (i in 0 until bars) {
                                    val angle = (i.toFloat() / bars) * 2f * PI.toFloat() + orbitPhase * 2f * PI.toFloat()
                                    val wave = 0.5f + 0.5f * sin(angle * 3f + orbitPhase * 12f)
                                    val barLen = if (isPulsing) {
                                        (5.dp.toPx() + energy * wave * 14.dp.toPx())
                                    } else {
                                        3.dp.toPx()
                                    }
                                    val start = Offset(
                                        center.x + cos(angle) * innerR,
                                        center.y + sin(angle) * innerR
                                    )
                                    val end = Offset(
                                        center.x + cos(angle) * (innerR + barLen),
                                        center.y + sin(angle) * (innerR + barLen)
                                    )
                                    drawLine(
                                        color = halo.copy(alpha = if (isPulsing) 0.85f else 0.25f),
                                        start = start,
                                        end = end,
                                        strokeWidth = 2.6.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }
                            }

                            if (isPulsing) {
                                Box(
                                    modifier = Modifier
                                        .size(102.dp)
                                        .graphicsLayer {
                                            scaleX = pulseScale
                                            scaleY = pulseScale
                                        }
                                        .clip(CircleShape)
                                        .background(halo.copy(alpha = 0.22f))
                                        .border(2.5.dp, halo.copy(alpha = 0.82f), CircleShape)
                                )
                            }
                            FamilyMemberAvatar(
                                member = p.memberId,
                                customPhotoUri = prof?.customPhotoUri,
                                badge = badge,
                                size = 86.dp,
                                showBadge = true
                            )
                            if (p.isMuted) {
                                Surface(
                                    shape = CircleShape,
                                    color = CrimsonDecline,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(10.dp)
                                        .size(26.dp)
                                        .border(2.dp, Color(0xFF0C1222), CircleShape)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.MicOff,
                                            contentDescription = "Muted",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = if (isSelf) "${p.memberId.displayName.substringBefore(" ")} (You)" else p.memberId.displayName.substringBefore(" "),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AudioWaveformBars(
                                level = if (p.isMuted || !isJoined) 0f else p.audioLevel,
                                barColor = halo
                            )
                            Text(
                                text = when {
                                    p.isMuted -> "Muted"
                                    !isSelf && isLiveStreamActive && !isJoined -> "Ringing…"
                                    p.isSpeaking -> "Speaking"
                                    else -> "On Air"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }
                }
            }

            // 1-tap Upgrade to Magic Video + AR Masks
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF7C3AED).copy(alpha = 0.85f),
                modifier = Modifier
                    .border(1.2.dp, Color(0xFFFFD60A).copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                    .clickable(onClick = onUpgradeToVideo)
                    .testTag("upgrade_voice_to_video_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Videocam,
                        contentDescription = "Switch to video with funny AR filters",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = "Turn On Camera & Funny AR Masks ✨",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * Compact, unmistakable Exclusive 1-Camera Holy Moly Vision Dock inside 2- or 3-person video calls.
 * - Unlocked: any caller can tap "Cam ON" first to let Holy Moly see through their camera.
 * - Owned by YOU: shows live vision status & captions + a clear "Switch OFF" button to unlock for others.
 * - Owned by ANOTHER caller: clearly shows who owns Holy Moly's camera + a "Locked" pill until they switch it OFF.
 */
@Composable
private fun HolyMolyExclusiveCamBar(
    selfMember: FamilyMemberId,
    visionState: HolyMolyInCallVisionState,
    reducedMotion: Boolean,
    onToggleHolyMolyCam: () -> Unit
) {
    val owner = visionState.ownerMember
    val isOwnedByMe = owner == selfMember
    val isLockedByOther = owner != null && owner != selfMember
    val ownerFirstName = owner?.displayName?.substringBefore(" ").orEmpty()

    val infinite = rememberInfiniteTransition(label = "hm_incall_pulse")
    val speakScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = if (reducedMotion || !visionState.isSpeaking) 1f else 1.12f,
        animationSpec = infiniteRepeatable(tween(460, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hm_speak_scale"
    )

    val borderBrush = when {
        isOwnedByMe -> Brush.horizontalGradient(listOf(Color(0xFF00E5FF), Color(0xFFFFD60A)))
        isLockedByOther -> Brush.horizontalGradient(listOf(Color(0xFFF59E0B).copy(alpha = 0.7f), Color(0xFF8B5CF6).copy(alpha = 0.65f)))
        else -> Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.24f), Color(0xFF38BDF8).copy(alpha = 0.42f)))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                when {
                    isOwnedByMe -> Color(0xE60B2A38)
                    isLockedByOther -> Color(0xDF1E1938)
                    else -> Color(0xCC121B2E)
                }
            )
            .border(1.5.dp, borderBrush, RoundedCornerShape(22.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp)
            .testTag("holy_moly_incall_vision_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        // Holy Moly live avatar with speaking pulse ring
        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_avatar_holy_moly_1796646224637),
                contentDescription = "Holy Moly 4th family member",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(38.dp)
                    .graphicsLayer {
                        scaleX = speakScale
                        scaleY = speakScale
                    }
                    .clip(CircleShape)
                    .border(
                        width = if (visionState.isSpeaking) 2.4.dp else 1.5.dp,
                        color = when {
                            visionState.isSpeaking -> Color(0xFFFFD60A)
                            visionState.isActive -> Color(0xFF00E5FF)
                            else -> Color.White.copy(alpha = 0.55f)
                        },
                        shape = CircleShape
                    )
            )
            if (visionState.isSpeaking) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFD60A))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = Color(0xFF0B1120),
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }

        // Status + real-time synced caption
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = when {
                        isOwnedByMe && visionState.isConnecting -> "Holy Moly • Connecting…"
                        isOwnedByMe -> "Holy Moly • Seeing YOUR Cam"
                        isLockedByOther -> "Holy Moly • $ownerFirstName's Cam"
                        else -> "Holy Moly Video Cam"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    ),
                    color = when {
                        isOwnedByMe -> Color(0xFF7DD3FC)
                        isLockedByOther -> Color(0xFFFDE68A)
                        else -> Color.White
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = when {
                    visionState.liveCaption.isNotBlank() -> "“${visionState.liveCaption}”"
                    isOwnedByMe && visionState.framesSentCount > 0 -> "👀 Live camera active • Switch OFF to pass turn"
                    isOwnedByMe -> "Opening Holy Moly's eyes on your camera…"
                    isLockedByOther -> "🔒 Wait until $ownerFirstName switches off to use yours"
                    else -> "Only 1 caller at a time — switch ON first!"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = Color.White.copy(alpha = 0.80f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Exclusive 1-Camera ON / OFF / LOCKED Toggle Pill (48dp touch height)
        val buttonBg = when {
            isOwnedByMe -> CrimsonDecline
            isLockedByOther -> Color(0xFF334155).copy(alpha = 0.85f)
            else -> EmeraldAccept
        }
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = buttonBg,
            modifier = Modifier
                .height(48.dp)
                .border(
                    width = 1.2.dp,
                    color = when {
                        isOwnedByMe -> Color(0xFFFFD1DC)
                        isLockedByOther -> Color.White.copy(alpha = 0.22f)
                        else -> Color(0xFFA7F3D0)
                    },
                    shape = RoundedCornerShape(18.dp)
                )
                .clickable(onClick = onToggleHolyMolyCam)
                .testTag("holy_moly_incall_cam_toggle")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (isOwnedByMe && visionState.isConnecting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(15.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = when {
                            isOwnedByMe -> Icons.Rounded.VideocamOff
                            isLockedByOther -> Icons.Rounded.Lock
                            else -> Icons.Rounded.Videocam
                        },
                        contentDescription = when {
                            isOwnedByMe -> "Switch off Holy Moly camera"
                            isLockedByOther -> "Holy Moly camera locked by $ownerFirstName"
                            else -> "Switch on your camera for Holy Moly"
                        },
                        tint = if (isLockedByOther) Color(0xFFCBD5E1) else Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Text(
                    text = when {
                        isOwnedByMe -> "Cam OFF"
                        isLockedByOther -> "Locked"
                        else -> "Cam ON"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    ),
                    color = if (isLockedByOther) Color(0xFFCBD5E1) else Color.White
                )
            }
        }
    }
}

@Composable
private fun CinemaVideoParticipantTile(
    participant: CallParticipantState,
    profile: UserProfileEntity?,
    isLocalSelf: Boolean,
    isSpotlight: Boolean,
    isSharingToHolyMoly: Boolean = false,
    eglBaseContext: EglBase.Context?,
    liveVideoTrack: VideoTrack?,
    isLiveStreamActive: Boolean,
    isMemberJoinedLive: Boolean,
    isCameraOn: Boolean,
    isFrontCamera: Boolean,
    tapPulseActive: Boolean,
    reducedMotion: Boolean,
    onTapTile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val halo = participant.memberId.haloColor()
    val badge = runCatching {
        BadgeElement.valueOf(profile?.badgeElement ?: BadgeElement.STARLIGHT.name)
    }.getOrDefault(BadgeElement.STARLIGHT)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .background(Color(0xFF161D2F))
            .border(
                width = when {
                    tapPulseActive -> 4.5.dp
                    isSharingToHolyMoly -> 3.4.dp
                    participant.isSpeaking -> 3.dp
                    else -> 1.4.dp
                },
                color = when {
                    tapPulseActive -> WalkieAmber
                    isSharingToHolyMoly -> Color(0xFF00E5FF)
                    participant.isSpeaking -> halo
                    else -> Color.White.copy(alpha = 0.20f)
                },
                shape = RoundedCornerShape(26.dp)
            )
            .clickable(onClick = onTapTile)
    ) {
        // Native WebRTC TextureView video surface for both local & remote 3-way mesh tracks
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
                            listOf(halo.copy(alpha = 0.25f), Color(0xFF141B2D))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FamilyMemberAvatar(
                        member = participant.memberId,
                        customPhotoUri = profile?.customPhotoUri,
                        badge = badge,
                        size = if (isSpotlight) 94.dp else 72.dp
                    )
                    if (isLiveStreamActive && !isLocalSelf && !isMemberJoinedLive) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.55f)
                        ) {
                            Text(
                                text = "Ringing • Waiting to join…",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    } else if (!isCameraOn) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.45f)
                        ) {
                            Text(
                                text = "Camera off • Voice active",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Rich, Audio-Reactive Animated Funny AR Filter Mask over the video!
        CallArFilterOverlay(
            filter = participant.activeFilter,
            audioLevel = if (participant.isMuted) 0f else participant.audioLevel,
            reducedMotion = reducedMotion,
            modifier = Modifier.fillMaxSize()
        )

        // Holy Moly live camera eyes badge top-left when this caller holds the exclusive camera lock
        if (isSharingToHolyMoly) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xDD0B2A38))
                    .border(1.2.dp, Color(0xFF00E5FF), RoundedCornerShape(14.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("holy_moly_owner_tile_badge")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Visibility,
                    contentDescription = "Holy Moly is seeing this camera",
                    tint = Color(0xFFFFD60A),
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Holy Moly Sees Cam",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 10.5.sp
                    ),
                    color = Color.White
                )
            }
        }

        // Muted indicator pill in top-right corner
        if (participant.isMuted) {
            Surface(
                shape = CircleShape,
                color = CrimsonDecline,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.MicOff,
                        contentDescription = "${participant.memberId.displayName} is muted",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Cinema Nameplate + Live Equalizer + Active Mask Chip
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.58f))
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (participant.activeFilter != ArFilterType.NONE) {
                Text(
                    text = participant.activeFilter.emoji,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(end = 5.dp)
                )
            }
            Text(
                text = if (isLocalSelf) "${participant.memberId.displayName.substringBefore(" ")} (You)" else participant.memberId.displayName,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            AudioWaveformBars(
                level = if (participant.isMuted) 0f else participant.audioLevel,
                barColor = halo
            )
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
            val h = (5 + (level * factor * 15)).dp
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(h)
                    .clip(CircleShape)
                    .background(if (level > 0.05f) barColor else Color.White.copy(alpha = 0.32f))
            )
        }
    }
}

@Composable
private fun CallClayControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    color: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val resolvedPlush = if (color.alpha < 0.45f) {
        com.example.ui.theme.PlushCobalt
    } else {
        color
    }
    com.example.ui.components.PlushCircleButton(
        icon = icon,
        contentDescription = contentDescription,
        plushColor = resolvedPlush,
        iconTint = Color.White,
        size = 48.dp,
        furLength = 4.dp,
        testTag = testTag,
        onClick = onClick
    )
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
