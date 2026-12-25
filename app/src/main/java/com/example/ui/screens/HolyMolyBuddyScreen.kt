package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.media.AudioManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.media.imageProxyToHolyMolyJpeg
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong
import com.example.data.model.FamilyActivityEvent
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyUnit
import com.example.data.model.HolyMolyConversationTurn
import com.example.data.model.HolyMolyLiveUiState
import com.example.data.model.HolyMolyMemoryFact
import com.example.data.model.HolyMolyMemoryState
import com.example.data.model.HolyMolyVoiceOption
import com.example.data.model.HolyMolyVoiceStatus
import com.example.ui.components.ClayCircleButton
import com.example.ui.components.ClayTextOnLight
import com.example.ui.components.MagicGoldLight
import com.example.ui.components.MagicLagoonBright
import com.example.ui.components.MagicObsidian
import com.example.ui.components.MagicPaperCream
import com.example.ui.components.MagicSunsetAmber
import com.example.ui.components.Text3D
import com.example.ui.game.ArcadeAudioEngine
import com.example.ui.theme.ClayAqua
import com.example.ui.theme.ClayAquaDeep
import com.example.ui.theme.ClayCocoaInk
import com.example.ui.theme.ClayCoral
import com.example.ui.theme.ClayCoralDeep
import com.example.ui.theme.ClayDeepTealInk
import com.example.ui.theme.ClayHoney
import com.example.ui.theme.ClayHoneyDeep
import com.example.ui.theme.ClayMutedInk
import com.example.ui.theme.ClayPeach
import com.example.ui.theme.ClaySage
import com.example.ui.theme.ClaySageDeep
import com.example.ui.theme.ClayTealShadow
import com.example.ui.theme.ClayTextCream
import com.example.ui.theme.ClayVanillaLight
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.VibrantViolet
import com.example.ui.theme.clayPressScale
import com.example.ui.theme.claymorphic
import kotlinx.coroutines.delay

/**
 * Full-screen interactive Live Voice & Shared Memory hangout for Holy Moly —
 * the playful 4th member of the family (powered by Gemini Live Audio).
 */
@Composable
fun HolyMolyBuddyScreen(
    selfMember: FamilyMemberId,
    memoryState: HolyMolyMemoryState,
    liveUiState: HolyMolyLiveUiState,
    startWithVideo: Boolean = false,
    onStartVoice: (withVideo: Boolean) -> Unit,
    onStopVoice: () -> Unit,
    onSendCameraFrame: (ByteArray) -> Unit,
    onSetCameraStreaming: (Boolean) -> Unit,
    onToggleMicMute: () -> Unit,
    onToggleSpeakerphone: () -> Unit,
    onSelectVoice: (HolyMolyVoiceOption) -> Unit,
    onSendText: (String) -> Unit,
    onAddManualMemory: (aboutMember: String, fact: String) -> Unit,
    onDeleteMemoryFact: (String) -> Unit,
    onClearError: () -> Unit,
    onClearMemoryBanner: () -> Unit,
    onBack: () -> Unit,
    familyUnit: FamilyUnit = FamilyUnit.legacyDefault()
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val a11y = LocalKinNestAccessibility.current

    var draftText by remember { mutableStateOf("") }
    var showMemoryBook by remember { mutableStateOf(false) }
    var micPermissionDeniedHint by remember { mutableStateOf<String?>(null) }
    var isVideoCamOn by remember { mutableStateOf(false) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var pendingPermAction by remember { mutableStateOf<String?>(null) }
    var autoLaunchedVideo by remember { mutableStateOf(false) }

    val isLiveVoiceActive = liveUiState.status == HolyMolyVoiceStatus.CONNECTING ||
        liveUiState.status == HolyMolyVoiceStatus.LISTENING ||
        liveUiState.status == HolyMolyVoiceStatus.SPEAKING

    // Bind device hardware volume keys to the voice call stream while live voice is active
    // so the user can turn Holy Moly up or down naturally.
    DisposableEffect(context, isLiveVoiceActive) {
        val activity = context.findHostActivity()
        activity?.volumeControlStream = if (isLiveVoiceActive) {
            AudioManager.STREAM_VOICE_CALL
        } else {
            AudioManager.USE_DEFAULT_STREAM_TYPE
        }
        onDispose {
            activity?.volumeControlStream = AudioManager.USE_DEFAULT_STREAM_TYPE
        }
    }

    val mediaPermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val micGranted = grants[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        val camGranted = grants[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        val action = pendingPermAction
        pendingPermAction = null

        when (action) {
            "VIDEO" -> {
                if (micGranted && camGranted) {
                    micPermissionDeniedHint = null
                    isVideoCamOn = true
                    onSetCameraStreaming(true)
                    onStartVoice(true)
                } else if (micGranted) {
                    micPermissionDeniedHint = "Camera permission is needed so Holy Moly can see you. Starting voice chat instead!"
                    isVideoCamOn = false
                    onStartVoice(false)
                } else {
                    micPermissionDeniedHint = "Microphone & Camera access are needed for a Holy Moly Video Call."
                }
            }
            "CAM_ONLY" -> {
                if (camGranted) {
                    micPermissionDeniedHint = null
                    isVideoCamOn = true
                    onSetCameraStreaming(true)
                } else {
                    micPermissionDeniedHint = "Camera permission is needed so Holy Moly can see your camera."
                }
            }
            else -> {
                if (micGranted) {
                    micPermissionDeniedHint = null
                    onStartVoice(false)
                } else {
                    micPermissionDeniedHint = "Microphone access is needed so Holy Moly can hear your voice."
                }
            }
        }
    }

    // Auto-dismiss "Remembered!" celebration chip after 4 seconds
    LaunchedEffect(liveUiState.lastSavedMemoryBanner) {
        if (!liveUiState.lastSavedMemoryBanner.isNullOrBlank()) {
            if (!isLiveVoiceActive) {
                ArcadeAudioEngine.playSuperGem()
            }
            delay(4_200L)
            onClearMemoryBanner()
        }
    }

    // Ensure voice & camera stop cleanly if the user navigates away
    DisposableEffect(Unit) {
        onDispose {
            isVideoCamOn = false
            onStopVoice()
        }
    }

    fun requestOrStartVoice(withVideo: Boolean) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        onClearError()
        val hasMic = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        val hasCam = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (withVideo) {
            if (hasMic && hasCam) {
                micPermissionDeniedHint = null
                isVideoCamOn = true
                onSetCameraStreaming(true)
                onStartVoice(true)
            } else {
                pendingPermAction = "VIDEO"
                val needed = buildList {
                    if (!hasMic) add(Manifest.permission.RECORD_AUDIO)
                    if (!hasCam) add(Manifest.permission.CAMERA)
                }
                mediaPermissionsLauncher.launch(needed.toTypedArray())
            }
        } else {
            if (hasMic) {
                micPermissionDeniedHint = null
                isVideoCamOn = false
                onSetCameraStreaming(false)
                onStartVoice(false)
            } else {
                pendingPermAction = "VOICE"
                mediaPermissionsLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
            }
        }
    }

    fun toggleLiveCameraDuringCall() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (isVideoCamOn) {
            isVideoCamOn = false
            onSetCameraStreaming(false)
        } else {
            val hasCam = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
            if (hasCam) {
                micPermissionDeniedHint = null
                isVideoCamOn = true
                onSetCameraStreaming(true)
            } else {
                pendingPermAction = "CAM_ONLY"
                mediaPermissionsLauncher.launch(arrayOf(Manifest.permission.CAMERA))
            }
        }
    }

    LaunchedEffect(startWithVideo) {
        if (startWithVideo && !autoLaunchedVideo) {
            autoLaunchedVideo = true
            requestOrStartVoice(withVideo = true)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "holy_moly_character_anim")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )
    val bounceOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (a11y.reducedMotion) 0f else {
            when (liveUiState.status) {
                HolyMolyVoiceStatus.SPEAKING -> -10f
                HolyMolyVoiceStatus.LISTENING -> -5f
                HolyMolyVoiceStatus.CONNECTING, HolyMolyVoiceStatus.THINKING -> -7f
                else -> -3f
            }
        },
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (liveUiState.status == HolyMolyVoiceStatus.SPEAKING) 420 else 1_400,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "character_bounce"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Top Header Bar: Back + Holy Moly 4th Member Badge + Memory Book Button
        Row(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ClayCircleButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back to family app",
                clayColor = ClayVanillaLight,
                iconTint = ClayDeepTealInk,
                size = 48.dp,
                testTag = "holy_moly_back_button",
                onClick = {
                    onStopVoice()
                    onBack()
                }
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = "Holy Moly",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 21.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(ClaySage)
                            .border(1.2.dp, Color.White, CircleShape)
                    )
                    Text(
                        text = "Family Companion • Talking with ${familyUnit.displayNameFor(selfMember).substringBefore(" ")}",
                        color = Color(0xFFCBD5E1),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Family Memory Journal Button with count badge
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clayPressScale(reducedMotion = a11y.reducedMotion)
                    .claymorphic(
                        cornerRadius = 24.dp,
                        surfaceColor = ClayHoney,
                        elevation = 8.dp,
                        ledgeDepth = 3.5.dp
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showMemoryBook = true
                    }
                    .padding(horizontal = 12.dp)
                    .testTag("holy_moly_memory_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = "Open what Holy Moly remembers",
                        tint = ClayTextCream,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${memoryState.facts.size}",
                        color = ClayTextCream,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 2. Hero Interactive Character Stage + Live Sound-Wave Aura
        Box(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth()
                .claymorphic(
                    cornerRadius = 32.dp,
                    surfaceColor = MagicObsidian,
                    elevation = 16.dp,
                    shadowTint = ClayTealShadow,
                    ledgeDepth = 6.dp
                )
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF0E3947), Color(0xFF0A2535), Color(0xFF101C2E))
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Animated Acoustic Aura + Pixar Clay Holy Moly Portrait (+ Live Camera PiP when Video Call ON)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(if (isVideoCamOn) 142.dp else 164.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!a11y.reducedMotion && liveUiState.status != HolyMolyVoiceStatus.IDLE) {
                            val ringColor = when (liveUiState.status) {
                                HolyMolyVoiceStatus.SPEAKING -> MagicGoldLight
                                HolyMolyVoiceStatus.LISTENING -> MagicLagoonBright
                                HolyMolyVoiceStatus.CONNECTING, HolyMolyVoiceStatus.THINKING -> MagicSunsetAmber
                                else -> ClayCoral
                            }
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                for (i in 0 until 3) {
                                    val p = (wavePhase + i * 0.33f) % 1f
                                    val radius = (size.minDimension * 0.34f) + p * (size.minDimension * 0.16f)
                                    drawCircle(
                                        color = ringColor.copy(alpha = (1f - p) * 0.65f),
                                        radius = radius,
                                        style = Stroke(width = (5f * (1f - p)).coerceAtLeast(1.5f))
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .offset(y = bounceOffset.dp)
                                .size(if (isVideoCamOn) 112.dp else 126.dp)
                                .shadow(
                                    elevation = 16.dp,
                                    shape = CircleShape,
                                    ambientColor = MagicLagoonBright,
                                    spotColor = MagicGoldLight
                                )
                                .clip(CircleShape)
                                .border(
                                    width = 3.5.dp,
                                    brush = Brush.linearGradient(
                                        listOf(MagicGoldLight, MagicLagoonBright, MagicSunsetAmber)
                                    ),
                                    shape = CircleShape
                                )
                                .clickable {
                                    if (isLiveVoiceActive) {
                                        isVideoCamOn = false
                                        onStopVoice()
                                    } else {
                                        requestOrStartVoice(withVideo = false)
                                    }
                                }
                                .testTag("holy_moly_character_portrait")
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_avatar_holy_moly_1796646224637),
                                contentDescription = "Holy Moly character portrait",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Live state corner badge on character
                        if (isLiveVoiceActive || liveUiState.status == HolyMolyVoiceStatus.THINKING) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 10.dp, bottom = 10.dp)
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (liveUiState.status) {
                                            HolyMolyVoiceStatus.SPEAKING -> MagicGoldLight
                                            HolyMolyVoiceStatus.LISTENING -> MagicLagoonBright
                                            else -> MagicSunsetAmber
                                        }
                                    )
                                    .border(2.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (liveUiState.status == HolyMolyVoiceStatus.CONNECTING ||
                                    liveUiState.status == HolyMolyVoiceStatus.THINKING
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = MagicObsidian,
                                        strokeWidth = 2.4.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (liveUiState.status == HolyMolyVoiceStatus.SPEAKING) {
                                            Icons.Rounded.GraphicEq
                                        } else if (isVideoCamOn) {
                                            Icons.Rounded.Visibility
                                        } else {
                                            Icons.Rounded.Mic
                                        },
                                        contentDescription = null,
                                        tint = MagicObsidian,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Live Camera Preview Card streaming real video frames to Holy Moly's eyes!
                    if (isVideoCamOn) {
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .width(136.dp)
                                .height(152.dp)
                                .shadow(12.dp, RoundedCornerShape(22.dp))
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color(0xFF0A1424))
                                .border(
                                    width = 2.4.dp,
                                    brush = Brush.linearGradient(
                                        listOf(MagicLagoonBright, MagicGoldLight)
                                    ),
                                    shape = RoundedCornerShape(22.dp)
                                )
                                .testTag("holy_moly_live_camera_preview")
                        ) {
                            HolyMolyCameraXVisionPreview(
                                useFrontCamera = useFrontCamera,
                                isStreamingEnabled = isLiveVoiceActive,
                                onJpegFrame = onSendCameraFrame,
                                modifier = Modifier.fillMaxSize()
                            )

                            // LIVE EYES pill top-left
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(6.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.Black.copy(alpha = 0.62f))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF22C55E))
                                )
                                Text(
                                    text = if (liveUiState.framesSentCount > 0) "SEEING" else "CAM ON",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }

                            // Flip front/back camera button bottom-right
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(6.dp)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.65f))
                                    .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        useFrontCamera = !useFrontCamera
                                    }
                                    .testTag("holy_moly_flip_camera_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Cameraswitch,
                                    contentDescription = "Flip camera",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Live Hint / Caption Box
                Text(
                    text = liveUiState.statusHint,
                    color = MagicGoldLight,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Real-time spoken captions while talking or thinking
                val liveCaption = liveUiState.liveModelTranscript.ifBlank { liveUiState.liveUserTranscript }
                AnimatedVisibility(visible = liveCaption.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.11f))
                            .border(1.dp, MagicLagoonBright.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (liveUiState.liveModelTranscript.isNotBlank()) {
                                "“${liveUiState.liveModelTranscript}”"
                            } else {
                                "${selfMember.displayName.substringBefore(" ")}: ${liveUiState.liveUserTranscript}"
                            },
                            color = MagicPaperCream,
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Memory Saved Celebration Banner
                AnimatedVisibility(
                    visible = !liveUiState.lastSavedMemoryBanner.isNullOrBlank(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ClaySage.copy(alpha = 0.9f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = liveUiState.lastSavedMemoryBanner.orEmpty(),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Transparent Error / Mic Permission Notice
                val activeError = micPermissionDeniedHint ?: liveUiState.errorMessage
                AnimatedVisibility(visible = !activeError.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF5A1E2E))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = activeError.orEmpty(),
                            color = Color(0xFFFFD1DC),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("holy_moly_error_text")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Voice Picker Strip (Sparky / Breezy / Starry / Captain)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    HolyMolyVoiceOption.entries.forEach { voice ->
                        val selected = memoryState.selectedVoice == voice
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) MagicGoldLight else Color.White.copy(alpha = 0.12f)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable(enabled = !isLiveVoiceActive) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    ArcadeAudioEngine.playBoardTap(isPlayerX = true)
                                    onSelectVoice(voice)
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("holy_moly_voice_${voice.voiceId.lowercase()}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RecordVoiceOver,
                                contentDescription = null,
                                tint = if (selected) MagicObsidian else MagicGoldLight,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = voice.label,
                                color = if (selected) MagicObsidian else MagicPaperCream,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Primary Live Voice & Video Call Action Buttons
                if (!isLiveVoiceActive) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clayPressScale(reducedMotion = a11y.reducedMotion)
                                .claymorphic(
                                    cornerRadius = 27.dp,
                                    surfaceColor = ClayAqua,
                                    elevation = 10.dp,
                                    ledgeDepth = 4.dp
                                )
                                .clickable { requestOrStartVoice(withVideo = false) }
                                .padding(horizontal = 12.dp)
                                .testTag("holy_moly_talk_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = "Start voice conversation with Holy Moly",
                                tint = ClayTextCream,
                                modifier = Modifier.size(21.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text3D(
                                text = "Voice Talk",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.5.sp
                                ),
                                depthDp = 1.dp
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1.08f)
                                .height(54.dp)
                                .clayPressScale(reducedMotion = a11y.reducedMotion)
                                .claymorphic(
                                    cornerRadius = 27.dp,
                                    surfaceColor = ClayCoral,
                                    elevation = 10.dp,
                                    ledgeDepth = 4.dp
                                )
                                .clickable { requestOrStartVoice(withVideo = true) }
                                .padding(horizontal = 12.dp)
                                .testTag("holy_moly_video_call_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Videocam,
                                contentDescription = "Start live video call with Holy Moly",
                                tint = ClayTextCream,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text3D(
                                text = "Video Call",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.5.sp
                                ),
                                depthDp = 1.dp
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clayPressScale(reducedMotion = a11y.reducedMotion)
                                .claymorphic(
                                    cornerRadius = 26.dp,
                                    surfaceColor = if (liveUiState.isMicMuted) ClayHoney else ClaySage,
                                    elevation = 8.dp,
                                    ledgeDepth = 3.5.dp
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleMicMute()
                                }
                                .testTag("holy_moly_mute_button")
                        ) {
                            Icon(
                                imageVector = if (liveUiState.isMicMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                contentDescription = if (liveUiState.isMicMuted) "Unmute mic" else "Mute mic",
                                tint = ClayTextCream,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (liveUiState.isMicMuted) "Unmute" else "Mic",
                                color = ClayTextCream,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.5.sp,
                                maxLines = 1
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1.05f)
                                .height(52.dp)
                                .clayPressScale(reducedMotion = a11y.reducedMotion)
                                .claymorphic(
                                    cornerRadius = 26.dp,
                                    surfaceColor = if (isVideoCamOn) ClayAqua else Color(0xFF42506B),
                                    elevation = 8.dp,
                                    ledgeDepth = 3.5.dp
                                )
                                .clickable { toggleLiveCameraDuringCall() }
                                .testTag("holy_moly_video_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isVideoCamOn) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                                contentDescription = if (isVideoCamOn) "Turn Holy Moly camera off" else "Turn Holy Moly camera on",
                                tint = ClayTextCream,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isVideoCamOn) "Cam On" else "Cam Off",
                                color = ClayTextCream,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.5.sp,
                                maxLines = 1
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(52.dp)
                                .clayPressScale(reducedMotion = a11y.reducedMotion)
                                .claymorphic(
                                    cornerRadius = 26.dp,
                                    surfaceColor = if (liveUiState.isSpeakerphoneOn) ClayHoney else Color(0xFF42506B),
                                    elevation = 8.dp,
                                    ledgeDepth = 3.5.dp
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleSpeakerphone()
                                }
                                .testTag("holy_moly_speaker_button")
                        ) {
                            Icon(
                                imageVector = if (liveUiState.isSpeakerphoneOn) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.Rounded.Hearing
                                },
                                contentDescription = if (liveUiState.isSpeakerphoneOn) {
                                    "Loudspeaker on, tap for earpiece"
                                } else {
                                    "Earpiece mode, tap for loudspeaker"
                                },
                                tint = ClayTextCream,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(0.95f)
                                .height(52.dp)
                                .clayPressScale(reducedMotion = a11y.reducedMotion)
                                .claymorphic(
                                    cornerRadius = 26.dp,
                                    surfaceColor = ClayCoral,
                                    elevation = 8.dp,
                                    ledgeDepth = 3.5.dp
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    isVideoCamOn = false
                                    onStopVoice()
                                }
                                .testTag("holy_moly_end_voice_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CallEnd,
                                contentDescription = "End Holy Moly call",
                                tint = ClayTextCream,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Bye",
                                color = ClayTextCream,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.5.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 3. Shared Family Conversation History with Holy Moly
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (memoryState.recentTurns.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .claymorphic(
                                cornerRadius = 22.dp,
                                surfaceColor = ClayVanillaLight,
                                elevation = 6.dp,
                                ledgeDepth = 3.dp
                            )
                            .padding(16.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Hi ${familyUnit.displayNameFor(selfMember).substringBefore(" ")}! I’m Holy Moly ✨",
                                color = ClayDeepTealInk,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Tap Voice Talk or Video Call to chat with Holy Moly!",
                                color = ClayMutedInk,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else {
                items(memoryState.recentTurns.asReversed(), key = { it.id }) { turn ->
                    HolyMolyTurnCard(turn = turn)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 4. Bottom Text Input Bar (sends directly to Live Voice if active, or streams Gemini text chat)
        Row(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth()
                .claymorphic(
                    cornerRadius = 26.dp,
                    surfaceColor = ClayVanillaLight,
                    elevation = 8.dp,
                    ledgeDepth = 3.5.dp
                )
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (draftText.isEmpty()) {
                    Text(
                        text = if (isLiveVoiceActive) "Or type for Holy Moly to answer out loud…" else "Say or type something to Holy Moly…",
                        color = ClayMutedInk,
                        fontSize = 13.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = draftText,
                    onValueChange = { draftText = it },
                    textStyle = TextStyle(
                        color = ClayDeepTealInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    cursorBrush = SolidColor(ClayAquaDeep),
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("holy_moly_text_input")
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (draftText.isNotBlank() && !liveUiState.isSendingText) ClayAqua else ClayPeach)
                    .clickable(enabled = draftText.isNotBlank() && !liveUiState.isSendingText) {
                        val msg = draftText.trim()
                        draftText = ""
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSendText(msg)
                    }
                    .testTag("holy_moly_send_text_button")
            ) {
                if (liveUiState.isSendingText) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = ClayDeepTealInk,
                        strokeWidth = 2.2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send message to Holy Moly",
                        tint = if (draftText.isNotBlank()) ClayTextCream else ClayMutedInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    if (showMemoryBook) {
        HolyMolyMemoryBookDialog(
            facts = memoryState.facts,
            activityLog = memoryState.activityLog,
            familyUnit = familyUnit,
            onDismiss = { showMemoryBook = false },
            onAddFact = onAddManualMemory,
            onDeleteFact = onDeleteMemoryFact
        )
    }
}

@Composable
private fun HolyMolyTurnCard(turn: HolyMolyConversationTurn) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .claymorphic(
                cornerRadius = 20.dp,
                surfaceColor = ClayVanillaLight,
                elevation = 5.dp,
                ledgeDepth = 2.5.dp
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(ClayPeach)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${turn.speakerMember.displayName.substringBefore(" ")} (${turn.speakerMember.title})",
                    color = ClayCocoaInk,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            if (turn.isVoice) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = "Voice conversation",
                    tint = ClayAquaDeep,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Text(
            text = turn.userText,
            color = ClayDeepTealInk,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ClayAqua.copy(alpha = 0.14f))
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_avatar_holy_moly_1796646224637),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .border(1.4.dp, ClayHoney, CircleShape)
            )
            Text(
                text = turn.holyMolyReply,
                color = ClayDeepTealInk,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun HolyMolyMemoryBookDialog(
    facts: List<HolyMolyMemoryFact>,
    activityLog: List<FamilyActivityEvent>,
    familyUnit: FamilyUnit = FamilyUnit.legacyDefault(),
    onDismiss: () -> Unit,
    onAddFact: (aboutMember: String, fact: String) -> Unit,
    onDeleteFact: (String) -> Unit
) {
    var selectedAbout by remember(familyUnit) {
        mutableStateOf(familyUnit.activeSlots.firstOrNull()?.name ?: "FAMILY")
    }
    var newFactText by remember { mutableStateOf("") }
    val memberChips = remember(familyUnit) {
        familyUnit.members.map { it.slot.name to it.displayName } + ("FAMILY" to "Family")
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .claymorphic(
                    cornerRadius = 28.dp,
                    surfaceColor = ClayVanillaLight,
                    elevation = 20.dp,
                    ledgeDepth = 5.dp
                )
                .padding(16.dp)
                .testTag("holy_moly_memory_book_dialog")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_avatar_holy_moly_1796646224637),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .border(2.dp, ClayHoney, CircleShape)
                    )
                    Column {
                        ClayTextOnLight(
                            text = "Holy Moly’s Memory",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            textColor = ClayDeepTealInk,
                            maxLines = 1
                        )
                        Text(
                            text = "Shared across family phones",
                            color = ClayMutedInk,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close memory book",
                        tint = ClayDeepTealInk
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Add a new memory note
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(ClayPeach)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Teach Holy Moly something to remember:",
                    color = ClayCocoaInk,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    memberChips.forEach { (key, label) ->
                        val active = selectedAbout == key
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) ClayAqua else ClayVanillaLight)
                                .clickable { selectedAbout = key }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = label,
                                color = if (active) ClayTextCream else ClayDeepTealInk,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ClayVanillaLight)
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        if (newFactText.isEmpty()) {
                            Text(
                                text = "e.g. Adam loves mango ice cream!",
                                color = ClayMutedInk,
                                fontSize = 12.5.sp
                            )
                        }
                        BasicTextField(
                            value = newFactText,
                            onValueChange = { newFactText = it },
                            textStyle = TextStyle(
                                color = ClayDeepTealInk,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            cursorBrush = SolidColor(ClayAquaDeep),
                            maxLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("holy_moly_add_memory_input")
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (newFactText.isNotBlank()) ClaySage else ClayMutedInk.copy(alpha = 0.3f))
                            .clickable(enabled = newFactText.isNotBlank()) {
                                onAddFact(selectedAbout, newFactText.trim())
                                newFactText = ""
                            }
                            .testTag("holy_moly_save_memory_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Save memory fact",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (activityLog.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ClayAqua.copy(alpha = 0.12f))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Recent Activity",
                        color = ClayAquaDeep,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.5.sp,
                        maxLines = 1
                    )
                    activityLog.takeLast(6).reversed().forEach { ev ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ClayAqua.copy(alpha = 0.2f))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = ev.area,
                                    color = ClayAquaDeep,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 9.sp,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = ev.summary,
                                color = ClayDeepTealInk,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // List of all remembered family facts
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                items(facts.asReversed(), key = { it.id }) { item ->
                    val badgeBg = when (item.aboutMember) {
                        "ZAYN" -> ClayHoney
                        "MITHUN" -> ClayAqua
                        "MAFITHA" -> ClayCoral
                        "KID_2" -> ClaySage
                        "KID_3" -> VibrantViolet
                        else -> VibrantViolet
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.72f))
                            .border(1.dp, ClayPeach, RoundedCornerShape(16.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(badgeBg)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = run {
                                        val slot = runCatching { FamilyMemberId.valueOf(item.aboutMember) }.getOrNull()
                                        val profile = slot?.let { familyUnit.memberOrNull(it) }
                                        when {
                                            profile != null && profile.callSign.isNotBlank() && !profile.role.isParent -> profile.displayName
                                            profile != null && profile.callSign.isNotBlank() -> "${profile.displayName} (${profile.callSign})"
                                            profile != null -> profile.displayName
                                            item.aboutMember == "FAMILY" -> "Whole Family"
                                            else -> item.aboutMember
                                        }
                                    },
                                    color = Color.White,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Text(
                                text = item.fact,
                                color = ClayDeepTealInk,
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (!item.id.startsWith("seed_")) {
                            IconButton(
                                onClick = { onDeleteFact(item.id) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Forget this memory",
                                    tint = ClayCoralDeep,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private tailrec fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

/**
 * Live CameraX preview + background [ImageAnalysis] frame sampler (~1 fps) that streams
 * rotated 512px JPEG frames straight into Holy Moly's Gemini Live session during a 1-on-1 video call.
 */
@Composable
private fun HolyMolyCameraXVisionPreview(
    useFrontCamera: Boolean,
    isStreamingEnabled: Boolean,
    onJpegFrame: (ByteArray) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val streamingState = androidx.compose.runtime.rememberUpdatedState(isStreamingEnabled)
    val onFrameState = androidx.compose.runtime.rememberUpdatedState(onJpegFrame)
    val lastSampleMs = remember { AtomicLong(0L) }
    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    var boundProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }

    DisposableEffect(lifecycleOwner, useFrontCamera) {
        var disposed = false
        val analysisExecutor = Executors.newSingleThreadExecutor()
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            if (disposed) return@addListener
            runCatching {
                val cameraProvider = providerFuture.get()
                boundProvider = cameraProvider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { useCase ->
                        useCase.setAnalyzer(analysisExecutor) { imageProxy ->
                            try {
                                if (streamingState.value) {
                                    val now = System.currentTimeMillis()
                                    if (now - lastSampleMs.get() >= 1_200L) {
                                        lastSampleMs.set(now)
                                        val jpeg = imageProxyToHolyMolyJpeg(imageProxy)
                                        if (jpeg != null && jpeg.isNotEmpty()) {
                                            onFrameState.value.invoke(jpeg)
                                        }
                                    }
                                }
                            } finally {
                                imageProxy.close()
                            }
                        }
                    }
                val selector = if (useFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            disposed = true
            runCatching { boundProvider?.unbindAll() }
            boundProvider = null
            runCatching { analysisExecutor.shutdownNow() }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}


