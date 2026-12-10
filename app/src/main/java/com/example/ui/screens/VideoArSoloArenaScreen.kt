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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.ArFilterType
import com.example.data.model.FACE_MIMIC_CHALLENGES
import com.example.data.model.FamilyMemberId
import com.example.data.model.VideoArGameMode
import com.example.data.model.VideoArGameSyncState
import com.example.ui.components.CallArFilterOverlay
import com.example.ui.components.CallArVideoGameOverlay
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.PurpleChest
import kotlin.random.Random

/**
 * Full-screen Solo Live Camera AR Video Game Studio launched directly from the Video page!
 * Runs live CameraX video + Funny AR Masks + 60fps AR Video Arcade games, with a 1-tap
 * "Video Call Family" upgrade button to invite Mithun, Mafitha & Zayn right into the game!
 */
@Composable
fun VideoArSoloArenaScreen(
    selfMember: FamilyMemberId,
    initialMode: VideoArGameMode,
    onInviteFamilyToVideoGame: (VideoArGameMode) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val a11y = LocalKinNestAccessibility.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var isFrontCamera by remember { mutableStateOf(true) }
    var activeFilter by remember { mutableStateOf(ArFilterType.NONE) }

    var soloState by remember {
        mutableStateOf(
            VideoArGameSyncState(
                isActive = true,
                mode = initialMode,
                roundId = System.currentTimeMillis(),
                roundSeed = Random.nextLong(),
                roundStartedAtMs = System.currentTimeMillis(),
                scores = mapOf(selfMember to 0),
                mimicChallengeIndex = Random.nextInt(FACE_MIMIC_CHALLENGES.size),
                mimicRoundNumber = 1
            )
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF090E1E), Color(0xFF151030), Color(0xFF080D1A)))
            )
            .safeDrawingPadding()
            .testTag("video_ar_solo_arena_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Studio Bar: Back + AR Arena Title + Camera Flip + Invite Family Video!
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("solo_ar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Magic Video Studio",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "LIVE AR VIDEO ARCADE",
                        color = Color(0xFF00F0FF),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.1.sp
                    )
                    Text(
                        text = "${soloState.mode.emoji} ${soloState.mode.title}",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                            .clickable { isFrontCamera = !isFrontCamera }
                            .testTag("solo_ar_flip_camera_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cameraswitch,
                            contentDescription = "Flip camera",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .height(44.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFFFF3B8D), Color(0xFFFF8C42))))
                            .clickable { onInviteFamilyToVideoGame(soloState.mode) }
                            .padding(horizontal = 12.dp)
                            .testTag("solo_ar_invite_family_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Videocam,
                            contentDescription = "Invite family to video call and play together",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Play Live",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // Main Full-Bleed Live CameraX Stage + Funny AR Mask + 60fps AR Game Engine!
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .border(
                        width = 1.6.dp,
                        brush = Brush.verticalGradient(listOf(Color(0xFF00F0FF).copy(alpha = 0.55f), Color(0xFF7C3AED).copy(alpha = 0.55f))),
                        shape = RoundedCornerShape(28.dp)
                    )
            ) {
                if (hasCameraPermission) {
                    SoloArenaCameraPreview(
                        isFrontCamera = isFrontCamera,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(listOf(Color(0xFF2E1065), Color(0xFF0F172A)))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Text(text = "📸", fontSize = 40.sp)
                            Text(
                                text = "Allow Camera for Live Video AR!",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF06B6D4),
                                modifier = Modifier.clickable {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            ) {
                                Text(
                                    text = "Enable Camera",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // Live Funny AR Mask layered directly over your live camera face!
                if (activeFilter != ArFilterType.NONE) {
                    CallArFilterOverlay(
                        filter = activeFilter,
                        audioLevel = 0.55f,
                        reducedMotion = a11y.reducedMotion,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // 60fps Holographic AR Game Overlay!
                CallArVideoGameOverlay(
                    selfMember = selfMember,
                    participants = listOf(selfMember),
                    gameState = soloState,
                    reducedMotion = a11y.reducedMotion,
                    isSoloPreview = true,
                    onSelectMode = { mode ->
                        soloState = VideoArGameSyncState(
                            isActive = true,
                            mode = mode,
                            roundId = System.currentTimeMillis(),
                            roundSeed = Random.nextLong(),
                            roundStartedAtMs = System.currentTimeMillis(),
                            scores = mapOf(selfMember to 0),
                            mimicChallengeIndex = Random.nextInt(FACE_MIMIC_CHALLENGES.size),
                            mimicRoundNumber = 1
                        )
                    },
                    onRestartRound = { mode ->
                        soloState = VideoArGameSyncState(
                            isActive = true,
                            mode = mode,
                            roundId = System.currentTimeMillis(),
                            roundSeed = Random.nextLong(),
                            roundStartedAtMs = System.currentTimeMillis(),
                            scores = mapOf(selfMember to 0),
                            mimicChallengeIndex = Random.nextInt(FACE_MIMIC_CHALLENGES.size),
                            mimicRoundNumber = 1
                        )
                    },
                    onReportTargetHit = { _, points ->
                        val nextScore = (soloState.scores[selfMember] ?: 0) + points
                        soloState = soloState.copy(scores = soloState.scores + (selfMember to nextScore))
                    },
                    onApplySuggestedFilter = { suggested ->
                        activeFilter = suggested
                    },
                    onNextFaceMimicRound = {
                        soloState = soloState.copy(
                            mimicChallengeIndex = (soloState.mimicChallengeIndex + 1 + Random.nextInt(3))
                                .mod(FACE_MIMIC_CHALLENGES.size),
                            mimicRoundNumber = soloState.mimicRoundNumber + 1,
                            mimicVotesByVoter = emptyMap()
                        )
                    },
                    onVoteFaceMimicWinner = { winner ->
                        val nextScore = (soloState.scores[winner] ?: 0) + 50
                        soloState = soloState.copy(
                            scores = soloState.scores + (winner to nextScore),
                            mimicVotesByVoter = soloState.mimicVotesByVoter + (selfMember to winner)
                        )
                    },
                    onCloseGame = onBack,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Bottom Funny AR Mask Quick Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ArFilterType.entries.forEach { filter ->
                    val selected = activeFilter == filter
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) PurpleChest else Color.White.copy(alpha = 0.13f),
                        modifier = Modifier
                            .height(42.dp)
                            .border(
                                width = if (selected) 1.6.dp else 1.dp,
                                color = if (selected) Color(0xFFFFD60A) else Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { activeFilter = filter }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = filter.emoji, fontSize = 17.sp)
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SoloArenaCameraPreview(
    isFrontCamera: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    DisposableEffect(isFrontCamera, lifecycleOwner) {
        val future = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        var providerRef: ProcessCameraProvider? = null
        future.addListener({
            runCatching {
                val provider = future.get()
                providerRef = provider
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val selector = if (isFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, selector, preview)
            }
        }, executor)

        onDispose {
            runCatching { providerRef?.unbindAll() }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}
