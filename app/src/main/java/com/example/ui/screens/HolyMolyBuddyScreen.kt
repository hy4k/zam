package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.media.AudioManager
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.data.model.FamilyMemberId
import com.example.data.model.HolyMolyConversationTurn
import com.example.data.model.HolyMolyLiveUiState
import com.example.data.model.HolyMolyMemoryFact
import com.example.data.model.HolyMolyMemoryState
import com.example.data.model.HolyMolyVoiceOption
import com.example.data.model.HolyMolyVoiceStatus
import com.example.media.imageProxyToHolyMolyJpeg
import com.example.ui.game.ArcadeAudioEngine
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
import com.example.ui.theme.LagoonTealLight
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.MintGlowCta
import com.example.ui.theme.MintGlowCtaDeep
import com.example.ui.theme.MintGlowInk
import com.example.ui.theme.PearlClayBevel
import com.example.ui.theme.PearlClayLight
import com.example.ui.theme.PearlClaySurface
import com.example.ui.theme.SeafoamBackdropBottom
import com.example.ui.theme.SeafoamBackdropMid
import com.example.ui.theme.SeafoamBackdropTop
import com.example.ui.theme.SeafoamShadowTint
import com.example.ui.theme.clayPressScale
import com.example.ui.theme.claymorphic
import com.example.ui.theme.pearlClay3D
import kotlinx.coroutines.delay
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong

/**
 * Pure, distraction-free full-screen Holy Moly AI Voice & Vision experience.
 */
@Composable
fun HolyMolyBuddyScreen(
    @Suppress("UNUSED_PARAMETER") selfMember: FamilyMemberId,
    memoryState: HolyMolyMemoryState,
    liveUiState: HolyMolyLiveUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onStartVoice: (withVideo: Boolean) -> Unit,
    onStopVoice: () -> Unit,
    onSendCameraFrame: (ByteArray) -> Unit,
    onSetCameraStreaming: (Boolean) -> Unit,
    onToggleMicMute: () -> Unit,
    onToggleSpeakerphone: () -> Unit,
    onSelectVoice: (HolyMolyVoiceOption) -> Unit,
    onSendText: (String) -> Unit,
    onAddManualMemory: (fact: String) -> Unit,
    onDeleteMemoryFact: (String) -> Unit,
    onClearError: () -> Unit,
    onClearMemoryBanner: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val a11y = LocalKinNestAccessibility.current
    val isDark = isDarkTheme

    var draftText by remember { mutableStateOf("") }
    var showMemoryBook by remember { mutableStateOf(false) }
    var micPermissionDeniedHint by remember { mutableStateOf<String?>(null) }
    var isVideoCamOn by remember { mutableStateOf(false) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var pendingPermAction by remember { mutableStateOf<String?>(null) }

    val userFacts = remember(memoryState.facts) {
        memoryState.facts.filterNot { it.id.startsWith("seed_") }
    }

    val isLiveVoiceActive = liveUiState.status == HolyMolyVoiceStatus.CONNECTING ||
        liveUiState.status == HolyMolyVoiceStatus.LISTENING ||
        liveUiState.status == HolyMolyVoiceStatus.SPEAKING

    BackHandler(enabled = isLiveVoiceActive) {
        isVideoCamOn = false
        onStopVoice()
    }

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
                    micPermissionDeniedHint = "Camera permission needed to see you — starting voice talk!"
                    isVideoCamOn = false
                    onStartVoice(false)
                } else {
                    micPermissionDeniedHint = "Allow Microphone & Camera to video chat with Holy Moly."
                }
            }
            "CAM_ONLY" -> {
                if (camGranted) {
                    micPermissionDeniedHint = null
                    isVideoCamOn = true
                    onSetCameraStreaming(true)
                } else {
                    micPermissionDeniedHint = "Allow Camera so Holy Moly can see what you show."
                }
            }
            else -> {
                if (micGranted) {
                    micPermissionDeniedHint = null
                    onStartVoice(false)
                } else {
                    micPermissionDeniedHint = "Allow Microphone so Holy Moly can hear you."
                }
            }
        }
    }

    LaunchedEffect(liveUiState.lastSavedMemoryBanner) {
        if (!liveUiState.lastSavedMemoryBanner.isNullOrBlank()) {
            if (!isLiveVoiceActive) {
                ArcadeAudioEngine.playSuperGem()
            }
            delay(4_200L)
            onClearMemoryBanner()
        }
    }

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

    val infiniteTransition = rememberInfiniteTransition(label = "holy_moly_stage_anim")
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
                HolyMolyVoiceStatus.SPEAKING -> -8f
                HolyMolyVoiceStatus.LISTENING -> -4f
                HolyMolyVoiceStatus.CONNECTING, HolyMolyVoiceStatus.THINKING -> -6f
                else -> -2.5f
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(LagoonNightTop, LagoonNightMid, LagoonNightBottom)
                    } else {
                        listOf(SeafoamBackdropTop, SeafoamBackdropMid, SeafoamBackdropBottom)
                    }
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Minimalist Top Bar: Theme Toggle + "Holy Moly" + Notes Button
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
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
                            onToggleTheme()
                        }
                        .testTag("holy_moly_theme_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = "Toggle light or dark mode",
                        tint = if (isDark) ButtercupGold else LagoonTealInk,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = "Holy Moly",
                    fontWeight = FontWeight.Black,
                    fontSize = 23.sp,
                    color = if (isDark) DarkOnSurface else LagoonTealInk,
                    maxLines = 1
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .height(42.dp)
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
                            showMemoryBook = true
                        }
                        .padding(horizontal = 11.dp)
                        .testTag("holy_moly_memory_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = "Holy Moly Notes",
                        tint = if (isDark) MintGlowCta else LagoonTealDeep,
                        modifier = Modifier.size(18.dp)
                    )
                    if (userFacts.isNotEmpty()) {
                        Text(
                            text = "${userFacts.size}",
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.5.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            // 2. Sculpted 3D Holy Moly Stage Card
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .pearlClay3D(
                        cornerRadius = 30.dp,
                        darkMode = isDark,
                        surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                        elevation = 12.dp,
                        ledgeDepth = 4.dp
                    )
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(if (isVideoCamOn) 138.dp else 160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!a11y.reducedMotion && liveUiState.status != HolyMolyVoiceStatus.IDLE) {
                            val ringColor = when (liveUiState.status) {
                                HolyMolyVoiceStatus.SPEAKING -> ButtercupGold
                                HolyMolyVoiceStatus.LISTENING -> MintGlowCta
                                else -> LagoonTealLight
                            }
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                for (i in 0 until 3) {
                                    val p = (wavePhase + i * 0.33f) % 1f
                                    val radius = (size.minDimension * 0.35f) + p * (size.minDimension * 0.15f)
                                    drawCircle(
                                        color = ringColor.copy(alpha = (1f - p) * 0.65f),
                                        radius = radius,
                                        style = Stroke(width = (5f * (1f - p)).coerceAtLeast(1.5f))
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(if (isVideoCamOn) 124.dp else 144.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isDark) MintGlowCta.copy(alpha = 0.12f)
                                        else LagoonTealLight.copy(alpha = 0.22f)
                                    )
                            )
                        }

                        Box(
                            modifier = Modifier
                                .offset(y = bounceOffset.dp)
                                .size(if (isVideoCamOn) 110.dp else 128.dp)
                                .shadow(12.dp, CircleShape)
                                .clip(CircleShape)
                                .border(
                                    width = 3.2.dp,
                                    brush = Brush.linearGradient(
                                        listOf(MintGlowCta, ButtercupGold, LagoonTealLight)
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
                                contentDescription = "Holy Moly",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        if (isLiveVoiceActive || liveUiState.status == HolyMolyVoiceStatus.THINKING) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 10.dp, bottom = 8.dp)
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (liveUiState.status) {
                                            HolyMolyVoiceStatus.SPEAKING -> ButtercupGold
                                            else -> MintGlowCta
                                        }
                                    )
                                    .border(2.dp, PearlClayLight, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (liveUiState.status == HolyMolyVoiceStatus.CONNECTING ||
                                    liveUiState.status == HolyMolyVoiceStatus.THINKING
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = LagoonTealInk,
                                        strokeWidth = 2.2.dp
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
                                        tint = LagoonTealInk,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Live Camera Vision Preview when Show & Talk is active
                    if (isVideoCamOn) {
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .width(134.dp)
                                .height(148.dp)
                                .shadow(10.dp, RoundedCornerShape(22.dp))
                                .clip(RoundedCornerShape(22.dp))
                                .background(LagoonNightTop)
                                .border(
                                    width = 2.4.dp,
                                    color = MintGlowCta,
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

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(6.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(LagoonNightTop.copy(alpha = 0.72f))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(MintGlowCta)
                                )
                                Text(
                                    text = if (liveUiState.framesSentCount > 0) "SEEING" else "CAM ON",
                                    color = PearlClayLight,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(6.dp)
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(LagoonNightTop.copy(alpha = 0.72f))
                                    .border(1.dp, LagoonGlassRim.copy(alpha = 0.5f), CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        useFrontCamera = !useFrontCamera
                                    }
                                    .testTag("holy_moly_flip_camera_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Cameraswitch,
                                    contentDescription = "Flip camera",
                                    tint = PearlClayLight,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                // Single clean status line
                Text(
                    text = liveUiState.statusHint,
                    color = if (isDark) MintGlowCta else LagoonTealDeep,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Live spoken transcript bubble
                val liveCaption = liveUiState.liveModelTranscript.ifBlank { liveUiState.liveUserTranscript }
                AnimatedVisibility(visible = liveCaption.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isDark) LagoonNightTop.copy(alpha = 0.55f)
                                else LagoonTeal.copy(alpha = 0.10f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isDark) LagoonGlassRim.copy(alpha = 0.35f) else LagoonTeal.copy(alpha = 0.28f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (liveUiState.liveModelTranscript.isNotBlank()) {
                                "“${liveUiState.liveModelTranscript}”"
                            } else {
                                "You: ${liveUiState.liveUserTranscript}"
                            },
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                AnimatedVisibility(
                    visible = !liveUiState.lastSavedMemoryBanner.isNullOrBlank(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(MintGlowCta)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MintGlowInk,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = liveUiState.lastSavedMemoryBanner.orEmpty(),
                            color = MintGlowInk,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val activeError = micPermissionDeniedHint ?: liveUiState.errorMessage
                AnimatedVisibility(visible = !activeError.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ClayCoral.copy(alpha = if (isDark) 0.28f else 0.16f))
                            .border(1.dp, ClayCoral, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = activeError.orEmpty(),
                            color = if (isDark) Color(0xFFFFD6D6) else ClayCoralDeep,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("holy_moly_error_text")
                        )
                    }
                }

                // Voice Tone Chips (only shown when idle)
                if (!isLiveVoiceActive) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally)
                    ) {
                        HolyMolyVoiceOption.entries.forEach { voice ->
                            val selected = memoryState.selectedVoice == voice
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) {
                                            ButtercupGold
                                        } else if (isDark) {
                                            LagoonNightTop.copy(alpha = 0.55f)
                                        } else {
                                            PearlClaySurface
                                        }
                                    )
                                    .border(
                                        width = 1.2.dp,
                                        color = if (selected) ButtercupGoldDeep else if (isDark) LagoonGlassRim.copy(alpha = 0.28f) else PearlClayBevel,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        ArcadeAudioEngine.playBoardTap(isPlayerX = true)
                                        onSelectVoice(voice)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                    .testTag("holy_moly_voice_${voice.voiceId.lowercase()}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = if (selected) LagoonTealInk else if (isDark) MintGlowCta else LagoonTeal,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = voice.label,
                                    color = if (selected) LagoonTealInk else if (isDark) DarkOnSurface else LagoonTealInk,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Primary Talk & Show Controls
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
                                    cornerRadius = 24.dp,
                                    surfaceColor = MintGlowCta,
                                    elevation = 9.dp,
                                    shadowTint = MintGlowCtaDeep,
                                    ledgeDepth = 3.4.dp
                                )
                                .clickable { requestOrStartVoice(withVideo = false) }
                                .padding(horizontal = 12.dp)
                                .testTag("holy_moly_talk_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = "Talk",
                                tint = MintGlowInk,
                                modifier = Modifier.size(21.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Talk",
                                color = MintGlowInk,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                maxLines = 1
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1.1f)
                                .height(54.dp)
                                .clayPressScale(reducedMotion = a11y.reducedMotion)
                                .claymorphic(
                                    cornerRadius = 24.dp,
                                    surfaceColor = LagoonTeal,
                                    elevation = 9.dp,
                                    shadowTint = LagoonTealDeep,
                                    ledgeDepth = 3.4.dp
                                )
                                .clickable { requestOrStartVoice(withVideo = true) }
                                .padding(horizontal = 12.dp)
                                .testTag("holy_moly_video_call_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Videocam,
                                contentDescription = "Show & Talk",
                                tint = PearlClayLight,
                                modifier = Modifier.size(21.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Show & Talk",
                                color = PearlClayLight,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                maxLines = 1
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
                                .height(50.dp)
                                .clayPressScale(reducedMotion = a11y.reducedMotion)
                                .claymorphic(
                                    cornerRadius = 24.dp,
                                    surfaceColor = if (liveUiState.isMicMuted) ButtercupGold else MintGlowCta,
                                    elevation = 7.dp,
                                    shadowTint = SeafoamShadowTint,
                                    ledgeDepth = 3.dp
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleMicMute()
                                }
                                .testTag("holy_moly_mute_button")
                        ) {
                            Icon(
                                imageVector = if (liveUiState.isMicMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                contentDescription = if (liveUiState.isMicMuted) "Unmute" else "Mute",
                                tint = LagoonTealInk,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (liveUiState.isMicMuted) "Unmute" else "Mic",
                                color = LagoonTealInk,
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
                                .height(50.dp)
                                .clayPressScale(reducedMotion = a11y.reducedMotion)
                                .pearlClay3D(
                                    cornerRadius = 24.dp,
                                    darkMode = isDark,
                                    surfaceColor = if (isVideoCamOn) LagoonTeal else if (isDark) LagoonNightTop else PearlClaySurface,
                                    elevation = 7.dp,
                                    ledgeDepth = 3.dp
                                )
                                .clickable { toggleLiveCameraDuringCall() }
                                .testTag("holy_moly_video_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isVideoCamOn) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                                contentDescription = "Toggle Camera",
                                tint = if (isVideoCamOn) PearlClayLight else if (isDark) DarkOnSurface else LagoonTealInk,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isVideoCamOn) "Cam On" else "Cam",
                                color = if (isVideoCamOn) PearlClayLight else if (isDark) DarkOnSurface else LagoonTealInk,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.5.sp,
                                maxLines = 1
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(50.dp)
                                .clayPressScale(reducedMotion = a11y.reducedMotion)
                                .pearlClay3D(
                                    cornerRadius = 25.dp,
                                    darkMode = isDark,
                                    surfaceColor = if (liveUiState.isSpeakerphoneOn) ButtercupGold else if (isDark) LagoonNightTop else PearlClaySurface,
                                    elevation = 7.dp,
                                    ledgeDepth = 3.dp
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
                                contentDescription = "Toggle Speaker",
                                tint = if (liveUiState.isSpeakerphoneOn) LagoonTealInk else if (isDark) DarkOnSurface else LagoonTealInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(0.92f)
                                .height(50.dp)
                                .clayPressScale(reducedMotion = a11y.reducedMotion)
                                .claymorphic(
                                    cornerRadius = 24.dp,
                                    surfaceColor = ClayCoral,
                                    elevation = 7.dp,
                                    shadowTint = ClayCoralDeep,
                                    ledgeDepth = 3.dp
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
                                contentDescription = "End",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "End",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.5.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // 3. Clean Conversation Turns
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (memoryState.recentTurns.isEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .pearlClay3D(
                                    cornerRadius = 22.dp,
                                    darkMode = isDark,
                                    surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                                    elevation = 5.dp,
                                    ledgeDepth = 2.4.dp
                                )
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = if (isDark) MintGlowCta else LagoonTeal,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Hi! I’m Holy Moly ✨",
                                    color = if (isDark) DarkOnSurface else LagoonTealInk,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Tap Talk, Show & Talk, or ask me anything below.",
                                    color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                } else {
                    items(memoryState.recentTurns.asReversed(), key = { it.id }) { turn ->
                        HolyMolyTurnCard(turn = turn, isDark = isDark)
                    }
                }
            }

            // 4. Sculpted Pearl Input Bar
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .pearlClay3D(
                        cornerRadius = 24.dp,
                        darkMode = isDark,
                        surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                        elevation = 8.dp,
                        ledgeDepth = 3.dp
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
                            text = if (isLiveVoiceActive) "Type for Holy Moly to answer out loud…" else "Ask Holy Moly…",
                            color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        textStyle = TextStyle(
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        cursorBrush = SolidColor(if (isDark) MintGlowCta else LagoonTeal),
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("holy_moly_text_input")
                    )
                }

                val canSend = draftText.isNotBlank() && !liveUiState.isSendingText
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (canSend) MintGlowCta
                            else if (isDark) LagoonNightTop else PearlClaySurface
                        )
                        .clickable(enabled = canSend) {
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
                            color = if (isDark) MintGlowCta else LagoonTealInk,
                            strokeWidth = 2.2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send",
                            tint = if (canSend) MintGlowInk else if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }

    if (showMemoryBook) {
        HolyMolyNotesDialog(
            facts = userFacts,
            isDark = isDark,
            onDismiss = { showMemoryBook = false },
            onAddFact = onAddManualMemory,
            onDeleteFact = onDeleteMemoryFact
        )
    }
}

@Composable
private fun HolyMolyTurnCard(
    turn: HolyMolyConversationTurn,
    isDark: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .pearlClay3D(
                cornerRadius = 20.dp,
                darkMode = isDark,
                surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                elevation = 5.dp,
                ledgeDepth = 2.4.dp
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
                    .background(if (isDark) LagoonNightTop else PearlClaySurface)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "You",
                    color = if (isDark) MintGlowCta else LagoonTealDeep,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
            if (turn.isVoice) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = "Voice",
                    tint = if (isDark) MintGlowCta else LagoonTeal,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Text(
            text = turn.userText,
            color = if (isDark) DarkOnSurface else LagoonTealInk,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (isDark) LagoonNightTop.copy(alpha = 0.55f)
                    else LagoonTeal.copy(alpha = 0.11f)
                )
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_avatar_holy_moly_1796646224637),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .border(1.4.dp, MintGlowCta, CircleShape)
            )
            Text(
                text = turn.holyMolyReply,
                color = if (isDark) DarkOnSurface else LagoonTealInk,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun HolyMolyNotesDialog(
    facts: List<HolyMolyMemoryFact>,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onAddFact: (fact: String) -> Unit,
    onDeleteFact: (String) -> Unit
) {
    var newFactText by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .pearlClay3D(
                    cornerRadius = 28.dp,
                    darkMode = isDark,
                    surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                    elevation = 18.dp,
                    ledgeDepth = 4.dp
                )
                .padding(16.dp)
                .testTag("holy_moly_memory_book_dialog"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            .size(34.dp)
                            .clip(CircleShape)
                            .border(2.dp, ButtercupGold, CircleShape)
                    )
                    Text(
                        text = "Holy Moly’s Memory",
                        color = if (isDark) DarkOnSurface else LagoonTealInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.5.sp,
                        maxLines = 1
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = if (isDark) DarkOnSurface else LagoonTealInk
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isDark) LagoonNightTop.copy(alpha = 0.6f) else PearlClaySurface)
                    .padding(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) LagoonGlassSurface else PearlClayLight)
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    if (newFactText.isEmpty()) {
                        Text(
                            text = "Teach Holy Moly something to remember…",
                            color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = newFactText,
                        onValueChange = { newFactText = it },
                        textStyle = TextStyle(
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        cursorBrush = SolidColor(if (isDark) MintGlowCta else LagoonTeal),
                        maxLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("holy_moly_add_memory_input")
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (newFactText.isNotBlank()) MintGlowCta else PearlClayBevel)
                        .clickable(enabled = newFactText.isNotBlank()) {
                            onAddFact(newFactText.trim())
                            newFactText = ""
                        }
                        .testTag("holy_moly_save_memory_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Save note",
                        tint = MintGlowInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (facts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No saved notes yet.",
                        color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    items(facts.asReversed(), key = { it.id }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isDark) LagoonNightTop.copy(alpha = 0.5f) else PearlClaySurface)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = item.fact,
                                color = if (isDark) DarkOnSurface else LagoonTealInk,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onDeleteFact(item.id) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete note",
                                    tint = ClayCoral,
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
 * rotated 512px JPEG frames straight into Holy Moly's Gemini Live session during Show & Talk.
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
