package com.example.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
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
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ArFilterType
import com.example.data.model.FACE_MIMIC_CHALLENGES
import com.example.data.model.FamilyMemberId
import com.example.data.model.VideoArGameMode
import com.example.data.model.VideoArGameSyncState
import com.example.data.model.haloColor
import com.example.ui.game.ArcadeAudioEngine
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private enum class ArTargetKind {
    NEON_METEOR,
    STAR_CORE,
    BOSS_UFO,
    NOVA_ORB,
    FREEZE_ORB,
    BUBBLE_NORMAL,
    BUBBLE_RAINBOW,
    BUBBLE_CROWN
}

private data class ArGameTarget(
    val id: Int,
    val kind: ArTargetKind,
    var x: Float, // normalized 0..1
    var y: Float, // normalized 0..1
    var vx: Float,
    var vy: Float,
    val radiusNorm: Float,
    val wobblePhase: Float,
    val spinSpeed: Float,
    var hp: Int,
    val maxHp: Int,
    val points: Int,
    val primaryColor: Color,
    val accentColor: Color,
    var hitFlash: Float = 0f
)

private data class ArParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float, // 1f -> 0f
    val radiusDp: Float,
    val color: Color
)

private data class ArLaserShot(
    val targetX: Float,
    val targetY: Float,
    val color: Color,
    var life: Float // 1f -> 0f
)

private data class ArShockwave(
    val cx: Float,
    val cy: Float,
    val maxRadiusNorm: Float,
    val color: Color,
    var life: Float // 1f -> 0f
)

private data class ArFloatingScore(
    val id: Long,
    val x: Float,
    val y: Float,
    val label: String,
    val color: Color,
    var life: Float // 1f -> 0f
)

private data class SwipeTrailNode(
    val x: Float,
    val y: Float,
    var life: Float
)

/**
 * Super-advanced, 60fps Video-Native AR Gaming Overlay!
 * Renders directly over live family video calls OR the solo CameraX AR Studio with:
 * - Real-time accelerometer parallax targeting HUD
 * - 3 distinct video-native AR games (Meteor Blitz AR, Face Mimic AR, Bubble Storm AR)
 * - Laser beams, multi-HP Boss UFOs, swipe-pop 3D iridescent bubbles, Freeze/Nova powerups
 * - Peer-to-peer WebRTC DataChannel live score & target synchronization
 */
@Composable
fun CallArVideoGameOverlay(
    selfMember: FamilyMemberId,
    participants: List<FamilyMemberId>,
    gameState: VideoArGameSyncState,
    reducedMotion: Boolean,
    isSoloPreview: Boolean = false,
    onSelectMode: (VideoArGameMode) -> Unit,
    onRestartRound: (VideoArGameMode) -> Unit,
    onReportTargetHit: (targetId: Int, pointsDelta: Int) -> Unit,
    onApplySuggestedFilter: (ArFilterType) -> Unit,
    onNextFaceMimicRound: () -> Unit,
    onVoteFaceMimicWinner: (FamilyMemberId) -> Unit,
    onCloseGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    // Live device accelerometer parallax tilt (subtle 3D AR depth over video!)
    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }
    DisposableEffect(context, reducedMotion) {
        if (reducedMotion) {
            onDispose { }
        } else {
            val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val accel = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val nx = (-event.values[0] / 9.8f).coerceIn(-1f, 1f)
                    val ny = ((event.values[1] - 5.5f) / 9.8f).coerceIn(-1f, 1f)
                    tiltX = tiltX * 0.85f + nx * 0.15f
                    tiltY = tiltY * 0.85f + ny * 0.15f
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            if (sm != null && accel != null) {
                runCatching { sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_GAME) }
            }
            onDispose {
                runCatching { sm?.unregisterListener(listener) }
            }
        }
    }

    val targets = remember { mutableStateListOf<ArGameTarget>() }
    val particles = remember { mutableStateListOf<ArParticle>() }
    val lasers = remember { mutableStateListOf<ArLaserShot>() }
    val shockwaves = remember { mutableStateListOf<ArShockwave>() }
    val popups = remember { mutableStateListOf<ArFloatingScore>() }
    val swipeTrail = remember { mutableStateListOf<SwipeTrailNode>() }

    var animTick by remember { mutableLongStateOf(0L) }
    var remainingSeconds by remember(gameState.roundId, gameState.mode) {
        mutableIntStateOf(gameState.mode.durationSeconds)
    }
    var comboCount by remember(gameState.roundId) { mutableIntStateOf(0) }
    var bestCombo by remember(gameState.roundId) { mutableIntStateOf(0) }
    var lastHitAtMs by remember(gameState.roundId) { mutableLongStateOf(0L) }
    var freezeRemainingMs by remember(gameState.roundId) { mutableLongStateOf(0L) }
    var isRoundFinished by remember(gameState.roundId, gameState.mode) { mutableStateOf(false) }

    // Face Mimic countdown state (8s dramatic ring)
    var mimicCountdown by remember(gameState.mimicRoundNumber, gameState.mimicChallengeIndex) {
        mutableIntStateOf(8)
    }
    var mimicRouletteSpinning by remember(gameState.mimicRoundNumber, gameState.mimicChallengeIndex) {
        mutableStateOf(true)
    }
    var mimicSpinDisplayIdx by remember { mutableIntStateOf(gameState.mimicChallengeIndex) }

    val activeChallenge = FACE_MIMIC_CHALLENGES[
        gameState.mimicChallengeIndex.mod(FACE_MIMIC_CHALLENGES.size)
    ]

    // Reset local physics buffers when a new round or mode begins
    LaunchedEffect(gameState.roundId, gameState.mode) {
        targets.clear()
        particles.clear()
        lasers.clear()
        shockwaves.clear()
        popups.clear()
        swipeTrail.clear()
        comboCount = 0
        bestCombo = 0
        freezeRemainingMs = 0L
        isRoundFinished = false
        remainingSeconds = gameState.mode.durationSeconds
    }

    // Remove targets already blasted by remote family players!
    LaunchedEffect(gameState.hitTargetIds.size) {
        if (gameState.hitTargetIds.isNotEmpty()) {
            val remoteRemoved = targets.filter { it.id in gameState.hitTargetIds }
            remoteRemoved.forEach { t ->
                shockwaves.add(ArShockwave(t.x, t.y, t.radiusNorm * 2.2f, t.accentColor, 1f))
                repeat(8) {
                    val ang = Random.nextFloat() * 2f * PI.toFloat()
                    val spd = 0.22f + Random.nextFloat() * 0.35f
                    particles.add(
                        ArParticle(
                            x = t.x,
                            y = t.y,
                            vx = cos(ang) * spd,
                            vy = sin(ang) * spd,
                            life = 1f,
                            radiusDp = 3f + Random.nextFloat() * 3.5f,
                            color = t.primaryColor
                        )
                    )
                }
            }
            targets.removeAll { it.id in gameState.hitTargetIds }
        }
    }

    // Face Mimic roulette spin + 8-second pose timer
    LaunchedEffect(gameState.mode, gameState.mimicRoundNumber, gameState.mimicChallengeIndex) {
        if (gameState.mode != VideoArGameMode.FACE_MIMIC) return@LaunchedEffect
        mimicRouletteSpinning = true
        mimicCountdown = 8
        repeat(9) { step ->
            mimicSpinDisplayIdx = (gameState.mimicChallengeIndex + step + 3).mod(FACE_MIMIC_CHALLENGES.size)
            ArcadeAudioEngine.playBoardTap(isPlayerX = step % 2 == 0)
            delay(85L)
        }
        mimicSpinDisplayIdx = gameState.mimicChallengeIndex.mod(FACE_MIMIC_CHALLENGES.size)
        mimicRouletteSpinning = false
        ArcadeAudioEngine.playStarCatch(4)

        // Automatically equip suggested AR mask for instant fun!
        val suggested = FACE_MIMIC_CHALLENGES[mimicSpinDisplayIdx].suggestedFilter
        onApplySuggestedFilter(suggested)

        for (sec in 8 downTo 1) {
            mimicCountdown = sec
            if (sec <= 3) ArcadeAudioEngine.playBoardTap(isPlayerX = true)
            delay(1_000L)
        }
        mimicCountdown = 0
        ArcadeAudioEngine.playSuperGem()
    }

    // Trigger celebratory confetti burst when a Face Mimic vote lands!
    LaunchedEffect(gameState.mimicVotesByVoter.size) {
        if (gameState.mode == VideoArGameMode.FACE_MIMIC && gameState.mimicVotesByVoter.isNotEmpty()) {
            ArcadeAudioEngine.playVictoryFanfare()
            val confettiColors = listOf(
                Color(0xFFFFD60A), Color(0xFFFF3B8D), Color(0xFF00F0FF),
                Color(0xFF39FF14), Color(0xFFA855F7)
            )
            repeat(34) {
                val ang = Random.nextFloat() * 2f * PI.toFloat()
                val spd = 0.18f + Random.nextFloat() * 0.55f
                particles.add(
                    ArParticle(
                        x = 0.5f,
                        y = 0.42f,
                        vx = cos(ang) * spd,
                        vy = sin(ang) * spd - 0.15f,
                        life = 1.2f,
                        radiusDp = 4f + Random.nextFloat() * 4.5f,
                        color = confettiColors.random()
                    )
                )
            }
            shockwaves.add(ArShockwave(0.5f, 0.42f, 0.55f, Color(0xFFFFD60A), 1f))
        }
    }

    // 60fps physics, wave spawner & countdown engine for Meteor Blitz AR and Bubble Storm AR
    LaunchedEffect(gameState.roundId, gameState.mode) {
        if (gameState.mode == VideoArGameMode.FACE_MIMIC) {
            // Lightweight particle tick for Face Mimic confetti
            while (true) {
                delay(18L)
                val dt = 0.018f
                updateEffects(particles, lasers, shockwaves, popups, swipeTrail, dt)
                animTick++
            }
        }

        val rng = Random(gameState.roundSeed)
        var nextId = 1
        var spawnAccumulator = 0f
        var bossSpawnedCount = 0
        val startMs = System.currentTimeMillis()
        val durationMs = gameState.mode.durationSeconds * 1_000L

        while (true) {
            val frameStart = System.currentTimeMillis()
            val elapsedMs = frameStart - startMs
            val leftSec = ((durationMs - elapsedMs + 999L) / 1_000L).toInt().coerceAtLeast(0)
            remainingSeconds = leftSec

            if (leftSec <= 0 && !isRoundFinished) {
                isRoundFinished = true
                targets.clear()
                ArcadeAudioEngine.playVictoryFanfare()
                repeat(40) {
                    val ang = Random.nextFloat() * 2f * PI.toFloat()
                    val spd = 0.2f + Random.nextFloat() * 0.55f
                    particles.add(
                        ArParticle(
                            x = 0.5f,
                            y = 0.45f,
                            vx = cos(ang) * spd,
                            vy = sin(ang) * spd,
                            life = 1.3f,
                            radiusDp = 4f + Random.nextFloat() * 4f,
                            color = listOf(Color(0xFFFFD60A), Color(0xFF00F0FF), Color(0xFFFF3B8D), Color(0xFF39FF14)).random()
                        )
                    )
                }
            }

            val dt = 0.016f
            if (freezeRemainingMs > 0L) {
                freezeRemainingMs = (freezeRemainingMs - 16L).coerceAtLeast(0L)
            }
            if (comboCount > 0 && frameStart - lastHitAtMs > 2_300L) {
                comboCount = 0
            }

            val timeScale = if (freezeRemainingMs > 0L) 0.28f else 1f

            if (!isRoundFinished) {
                spawnAccumulator += dt
                val spawnInterval = when (gameState.mode) {
                    VideoArGameMode.METEOR_BLITZ -> if (leftSec < 15) 0.56f else 0.78f
                    VideoArGameMode.BUBBLE_STORM -> if (leftSec < 15) 0.36f else 0.52f
                    VideoArGameMode.FACE_MIMIC -> 999f
                }

                if (spawnAccumulator >= spawnInterval && targets.size < 13) {
                    spawnAccumulator = 0f
                    val id = nextId++
                    if (id !in gameState.hitTargetIds) {
                        val spawned = when (gameState.mode) {
                            VideoArGameMode.METEOR_BLITZ -> {
                                val shouldSpawnBoss = (leftSec in 12..34 && bossSpawnedCount == 0 && targets.none { it.kind == ArTargetKind.BOSS_UFO }) ||
                                    (leftSec in 4..11 && bossSpawnedCount == 1 && targets.none { it.kind == ArTargetKind.BOSS_UFO })
                                if (shouldSpawnBoss) {
                                    bossSpawnedCount++
                                    spawnMeteorTarget(id, ArTargetKind.BOSS_UFO, rng)
                                } else {
                                    val roll = rng.nextFloat()
                                    val kind = when {
                                        roll < 0.09f -> ArTargetKind.NOVA_ORB
                                        roll < 0.17f -> ArTargetKind.FREEZE_ORB
                                        roll < 0.42f -> ArTargetKind.STAR_CORE
                                        else -> ArTargetKind.NEON_METEOR
                                    }
                                    spawnMeteorTarget(id, kind, rng)
                                }
                            }
                            VideoArGameMode.BUBBLE_STORM -> {
                                val roll = rng.nextFloat()
                                val kind = when {
                                    roll < 0.14f -> ArTargetKind.BUBBLE_CROWN
                                    roll < 0.36f -> ArTargetKind.BUBBLE_RAINBOW
                                    else -> ArTargetKind.BUBBLE_NORMAL
                                }
                                spawnBubbleTarget(id, kind, rng)
                            }
                            VideoArGameMode.FACE_MIMIC -> null
                        }
                        if (spawned != null) {
                            targets.add(spawned)
                        }
                    }
                }

                // Advance targets smoothly
                val iterator = targets.listIterator()
                while (iterator.hasNext()) {
                    val t = iterator.next()
                    if (t.hitFlash > 0f) t.hitFlash = (t.hitFlash - dt * 5f).coerceAtLeast(0f)
                    if (t.kind == ArTargetKind.BOSS_UFO) {
                        // Boss UFO hovers menacingly across upper-mid screen!
                        t.x += t.vx * dt * timeScale
                        t.y = (0.28f + sin(elapsedMs * 0.0025f + t.wobblePhase) * 0.08f)
                        if (t.x < 0.18f || t.x > 0.82f) t.vx = -t.vx
                    } else if (gameState.mode == VideoArGameMode.BUBBLE_STORM) {
                        t.y += t.vy * dt * timeScale
                        t.x += (t.vx + sin(elapsedMs * 0.003f + t.wobblePhase) * 0.08f) * dt * timeScale
                        if (t.x < 0.08f) t.x = 0.08f
                        if (t.x > 0.92f) t.x = 0.92f
                        if (t.y < -0.12f) iterator.remove()
                    } else {
                        t.x += t.vx * dt * timeScale
                        t.y += t.vy * dt * timeScale
                        if (t.x < -0.15f || t.x > 1.15f || t.y > 1.14f || t.y < -0.15f) {
                            iterator.remove()
                        }
                    }
                }
            }

            updateEffects(particles, lasers, shockwaves, popups, swipeTrail, dt)
            animTick++
            delay(16L)
        }
    }

    fun triggerBlastAt(normX: Float, normY: Float, isSwipe: Boolean) {
        if (isRoundFinished || gameState.mode == VideoArGameMode.FACE_MIMIC) return
        val hitTarget = targets.lastOrNull { t ->
            val dx = (t.x - normX)
            val dy = (t.y - normY)
            // Generous forgiving hit radius for fun on live video!
            hypot(dx, dy) <= (t.radiusNorm * 1.48f).coerceAtLeast(0.095f)
        }

        if (gameState.mode == VideoArGameMode.METEOR_BLITZ && !isSwipe) {
            lasers.add(
                ArLaserShot(
                    targetX = hitTarget?.x ?: normX,
                    targetY = hitTarget?.y ?: normY,
                    color = hitTarget?.accentColor ?: Color(0xFF00F0FF),
                    life = 1f
                )
            )
        }

        if (hitTarget == null) return

        val now = System.currentTimeMillis()
        haptic.performHapticFeedback(
            if (hitTarget.kind == ArTargetKind.BOSS_UFO || hitTarget.kind == ArTargetKind.NOVA_ORB) {
                HapticFeedbackType.LongPress
            } else {
                HapticFeedbackType.TextHandleMove
            }
        )

        hitTarget.hp -= 1
        hitTarget.hitFlash = 1f

        if (hitTarget.hp > 0) {
            // Boss UFO damaged but still alive!
            ArcadeAudioEngine.playBoardTap(isPlayerX = false)
            shockwaves.add(ArShockwave(hitTarget.x, hitTarget.y, 0.14f, Color(0xFFFFD60A), 1f))
            repeat(10) {
                val ang = Random.nextFloat() * 2f * PI.toFloat()
                val spd = 0.22f + Random.nextFloat() * 0.35f
                particles.add(
                    ArParticle(hitTarget.x, hitTarget.y, cos(ang) * spd, sin(ang) * spd, 0.85f, 3.5f, Color(0xFFFFD60A))
                )
            }
            popups.add(
                ArFloatingScore(
                    id = System.nanoTime(),
                    x = hitTarget.x,
                    y = hitTarget.y - 0.05f,
                    label = "ZAP! ${hitTarget.hp} HP",
                    color = Color(0xFFFFD60A),
                    life = 1f
                )
            )
            onReportTargetHit(-1, 5)
            return
        }

        // Target destroyed!
        targets.remove(hitTarget)
        comboCount = if (now - lastHitAtMs <= 2_300L) comboCount + 1 else 1
        lastHitAtMs = now
        if (comboCount > bestCombo) bestCombo = comboCount
        val mult = when {
            comboCount >= 8 -> 4
            comboCount >= 5 -> 3
            comboCount >= 3 -> 2
            else -> 1
        }
        val earned = hitTarget.points * mult

        when (hitTarget.kind) {
            ArTargetKind.NOVA_ORB -> {
                // Full-screen Rainbow Nova clears EVERY visible target!
                ArcadeAudioEngine.playSuperGem()
                shockwaves.add(ArShockwave(hitTarget.x, hitTarget.y, 0.95f, Color(0xFFFF3B8D), 1f))
                val cleared = targets.toList()
                targets.clear()
                var bonusTotal = earned
                cleared.forEach { other ->
                    bonusTotal += other.points
                    repeat(8) {
                        val ang = Random.nextFloat() * 2f * PI.toFloat()
                        val spd = 0.2f + Random.nextFloat() * 0.42f
                        particles.add(ArParticle(other.x, other.y, cos(ang) * spd, sin(ang) * spd, 1f, 4f, other.primaryColor))
                    }
                    onReportTargetHit(other.id, 0)
                }
                popups.add(
                    ArFloatingScore(
                        id = System.nanoTime(),
                        x = hitTarget.x,
                        y = hitTarget.y,
                        label = "🌈 MEGA NOVA +$bonusTotal!",
                        color = Color(0xFFFFD60A),
                        life = 1.25f
                    )
                )
                onReportTargetHit(hitTarget.id, bonusTotal)
            }
            ArTargetKind.FREEZE_ORB -> {
                ArcadeAudioEngine.playHeartPickup()
                freezeRemainingMs = 4_200L
                shockwaves.add(ArShockwave(hitTarget.x, hitTarget.y, 0.65f, Color(0xFF38BDF8), 1f))
                popups.add(
                    ArFloatingScore(
                        id = System.nanoTime(),
                        x = hitTarget.x,
                        y = hitTarget.y,
                        label = "❄️ TIME FREEZE +$earned!",
                        color = Color(0xFF7DD3FC),
                        life = 1.2f
                    )
                )
                onReportTargetHit(hitTarget.id, earned)
            }
            ArTargetKind.BUBBLE_RAINBOW -> {
                ArcadeAudioEngine.playStarCatch(comboCount.coerceAtMost(7))
                shockwaves.add(ArShockwave(hitTarget.x, hitTarget.y, 0.22f, Color(0xFFFF3B8D), 1f))
                // Split into 2 bonus mini star-bubbles!
                repeat(2) { idx ->
                    val offset = if (idx == 0) -0.07f else 0.07f
                    targets.add(
                        ArGameTarget(
                            id = 50_000 + Random.nextInt(90_000),
                            kind = ArTargetKind.BUBBLE_NORMAL,
                            x = (hitTarget.x + offset).coerceIn(0.1f, 0.9f),
                            y = hitTarget.y,
                            vx = offset * 1.4f,
                            vy = -0.22f,
                            radiusNorm = 0.048f,
                            wobblePhase = Random.nextFloat() * 6.28f,
                            spinSpeed = 1f,
                            hp = 1,
                            maxHp = 1,
                            points = 20,
                            primaryColor = Color(0xFFFFD60A),
                            accentColor = Color(0xFF00F0FF)
                        )
                    )
                }
                popups.add(
                    ArFloatingScore(
                        id = System.nanoTime(),
                        x = hitTarget.x,
                        y = hitTarget.y,
                        label = "+$earned ✨" + if (mult > 1) " x$mult" else "",
                        color = Color(0xFFFFD60A),
                        life = 1f
                    )
                )
                onReportTargetHit(hitTarget.id, earned)
            }
            ArTargetKind.BOSS_UFO -> {
                ArcadeAudioEngine.playVictoryFanfare()
                shockwaves.add(ArShockwave(hitTarget.x, hitTarget.y, 0.72f, Color(0xFF39FF14), 1f))
                popups.add(
                    ArFloatingScore(
                        id = System.nanoTime(),
                        x = hitTarget.x,
                        y = hitTarget.y,
                        label = "🛸 BOSS SHATTERED +$earned!",
                        color = Color(0xFF39FF14),
                        life = 1.35f
                    )
                )
                onReportTargetHit(hitTarget.id, earned)
            }
            else -> {
                ArcadeAudioEngine.playStarCatch(comboCount.coerceAtMost(7))
                shockwaves.add(ArShockwave(hitTarget.x, hitTarget.y, hitTarget.radiusNorm * 2.4f, hitTarget.accentColor, 1f))
                popups.add(
                    ArFloatingScore(
                        id = System.nanoTime(),
                        x = hitTarget.x,
                        y = hitTarget.y,
                        label = "+$earned" + if (mult > 1) " 🔥x$mult" else "",
                        color = if (mult >= 3) Color(0xFFFFD60A) else hitTarget.accentColor,
                        life = 1f
                    )
                )
                onReportTargetHit(hitTarget.id, earned)
            }
        }

        // Particle burst!
        val burstCount = if (hitTarget.kind == ArTargetKind.BOSS_UFO) 28 else 14
        repeat(burstCount) {
            val ang = Random.nextFloat() * 2f * PI.toFloat()
            val spd = 0.16f + Random.nextFloat() * 0.42f
            particles.add(
                ArParticle(
                    x = hitTarget.x,
                    y = hitTarget.y,
                    vx = cos(ang) * spd,
                    vy = sin(ang) * spd,
                    life = 1f,
                    radiusDp = 3f + Random.nextFloat() * 4f,
                    color = if (it % 2 == 0) hitTarget.primaryColor else hitTarget.accentColor
                )
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "ar_game_hud")
    val hudPulse by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hud_pulse"
    )
    val reticleSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(7_000, easing = LinearEasing), RepeatMode.Restart),
        label = "reticle_spin"
    )

    val sortedLeaderboard = remember(participants, gameState.scores) {
        val allMembers = (participants + selfMember).distinct()
        allMembers.map { m -> m to (gameState.scores[m] ?: 0) }
            .sortedByDescending { it.second }
    }
    val leaderMember = sortedLeaderboard.firstOrNull()?.takeIf { it.second > 0 }?.first

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("call_ar_video_game_overlay")
    ) {
        // 1. Interactive 60fps Transparent AR Canvas directly over the Live Video Feed!
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(gameState.mode, gameState.roundId, isRoundFinished) {
                    if (gameState.mode == VideoArGameMode.FACE_MIMIC || isRoundFinished) return@pointerInput
                    detectTapGestures { offset ->
                        val nx = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        val ny = (offset.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                        triggerBlastAt(nx, ny, isSwipe = false)
                    }
                }
                .pointerInput(gameState.mode, gameState.roundId, isRoundFinished) {
                    if (gameState.mode != VideoArGameMode.BUBBLE_STORM || isRoundFinished) return@pointerInput
                    detectDragGestures { change, _ ->
                        val nx = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        val ny = (change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                        swipeTrail.add(SwipeTrailNode(nx, ny, 1f))
                        if (swipeTrail.size > 24) swipeTrail.removeAt(0)
                        triggerBlastAt(nx, ny, isSwipe = true)
                    }
                }
        ) {
            val tick = animTick // triggers 60fps redraw
            val w = size.width
            val h = size.height
            val minDim = minOf(w, h)
            val parallaxX = tiltX * 22.dp.toPx()
            val parallaxY = tiltY * 18.dp.toPx()

            // Fever Mode neon rainbow edge aura OR Time-Freeze icy vignette
            if (freezeRemainingMs > 0L) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color(0xFF38BDF8).copy(alpha = 0.28f)),
                        center = Offset(w / 2f, h / 2f),
                        radius = maxOf(w, h) * 0.72f
                    )
                )
            } else if (comboCount >= 4 && !isRoundFinished) {
                drawRoundRect(
                    brush = Brush.sweepGradient(
                        listOf(Color(0xFFFF3B8D), Color(0xFF00F0FF), Color(0xFFFFD60A), Color(0xFF39FF14), Color(0xFFFF3B8D))
                    ),
                    style = Stroke(width = (3.5f + hudPulse * 2.5f).dp.toPx())
                )
            }

            // Holographic Parallax AR Targeting Reticle (Meteor Blitz mode)
            if (gameState.mode == VideoArGameMode.METEOR_BLITZ && !isRoundFinished) {
                val rx = w * 0.5f + parallaxX * 1.6f
                val ry = h * 0.5f + parallaxY * 1.6f
                val rr = 28.dp.toPx()
                rotate(degrees = if (reducedMotion) 0f else reticleSpin, pivot = Offset(rx, ry)) {
                    drawArc(
                        color = Color(0xFF00F0FF).copy(alpha = 0.32f),
                        startAngle = 0f,
                        sweepAngle = 65f,
                        useCenter = false,
                        topLeft = Offset(rx - rr, ry - rr),
                        size = Size(rr * 2f, rr * 2f),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFFFFD60A).copy(alpha = 0.32f),
                        startAngle = 180f,
                        sweepAngle = 65f,
                        useCenter = false,
                        topLeft = Offset(rx - rr, ry - rr),
                        size = Size(rr * 2f, rr * 2f),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                // Bottom holographic plasma turret emitter
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF00F0FF).copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(w * 0.5f, h - 8.dp.toPx()),
                        radius = 34.dp.toPx()
                    ),
                    radius = 34.dp.toPx(),
                    center = Offset(w * 0.5f, h - 8.dp.toPx())
                )
            }

            // Glowing Neon Swipe Trail (Bubble Storm)
            if (swipeTrail.size >= 2) {
                for (i in 1 until swipeTrail.size) {
                    val prev = swipeTrail[i - 1]
                    val curr = swipeTrail[i]
                    drawLine(
                        color = Color(0xFF00F0FF).copy(alpha = (curr.life * 0.8f).coerceIn(0f, 1f)),
                        start = Offset(prev.x * w, prev.y * h),
                        end = Offset(curr.x * w, curr.y * h),
                        strokeWidth = (curr.life * 10.dp.toPx()).coerceAtLeast(2f),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Laser Beams
            lasers.forEach { shot ->
                val start = Offset(w * 0.5f, h - 12.dp.toPx())
                val end = Offset(shot.targetX * w, shot.targetY * h)
                drawLine(
                    color = shot.color.copy(alpha = (shot.life * 0.45f).coerceIn(0f, 1f)),
                    start = start,
                    end = end,
                    strokeWidth = 14.dp.toPx() * shot.life,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White.copy(alpha = shot.life.coerceIn(0f, 1f)),
                    start = start,
                    end = end,
                    strokeWidth = 4.dp.toPx() * shot.life,
                    cap = StrokeCap.Round
                )
            }

            // Active AR Targets (Meteors, Star Cores, Boss UFOs, Power Orbs, 3D Iridescent Bubbles)
            targets.forEach { t ->
                val cx = t.x * w + parallaxX * 0.35f
                val cy = t.y * h + parallaxY * 0.35f
                val r = t.radiusNorm * minDim
                drawArTarget(t, Offset(cx, cy), r, tick)
            }

            // Expanding Neon Shockwaves
            shockwaves.forEach { sw ->
                val progress = 1f - sw.life
                val radius = sw.maxRadiusNorm * minDim * progress
                drawCircle(
                    color = sw.color.copy(alpha = (sw.life * 0.85f).coerceIn(0f, 1f)),
                    radius = radius,
                    center = Offset(sw.cx * w, sw.cy * h),
                    style = Stroke(width = (5.dp.toPx() * sw.life).coerceAtLeast(1.5f))
                )
            }

            // Glowing Sparks & Confetti Particles
            particles.forEach { p ->
                val alpha = p.life.coerceIn(0f, 1f)
                drawCircle(
                    color = p.color.copy(alpha = alpha),
                    radius = p.radiusDp.dp.toPx() * (0.4f + 0.6f * alpha),
                    center = Offset(p.x * w, p.y * h)
                )
            }
        }

        // 2. Floating Neon Score Popups (+25! 🔥x3) using dynamic container constraints
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val wPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
            val hPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
            popups.forEach { pop ->
                val yShift = (1f - pop.life) * 0.08f
                val pxX = (pop.x.coerceIn(0.10f, 0.72f) * wPx).roundToInt()
                val pxY = ((pop.y - yShift).coerceIn(0.14f, 0.80f) * hPx).roundToInt()
                Text(
                    text = pop.label,
                    color = pop.color.copy(alpha = pop.life.coerceIn(0f, 1f)),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.offset { IntOffset(pxX - 28.dp.roundToPx(), pxY) }
                )
            }
        }

        // 3. Sleek Translucent Top AR Arcade HUD (Mode Pills + Timer + Live Family Scoreboard)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Compact 3-Game Switcher Strip
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xB80B1024))
                        .border(1.dp, Color(0xFF00F0FF).copy(alpha = 0.42f), RoundedCornerShape(18.dp))
                        .padding(horizontal = 5.dp, vertical = 4.dp)
                ) {
                    VideoArGameMode.entries.forEach { m ->
                        val selected = gameState.mode == m
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) {
                                        Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFF06B6D4)))
                                    } else {
                                        Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                    }
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectMode(m)
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("ar_game_mode_${m.name.lowercase()}")
                        ) {
                            Text(text = m.emoji, fontSize = 13.sp)
                            if (selected) {
                                Text(
                                    text = m.shortTitle,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Right cluster: Timer / Combo + Close
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (gameState.mode != VideoArGameMode.FACE_MIMIC) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (remainingSeconds <= 5 && !isRoundFinished) Color(0xDDDC2626) else Color(0xCC0F172A),
                            modifier = Modifier.border(
                                1.2.dp,
                                if (remainingSeconds <= 5) Color(0xFFFFD60A) else Color(0xFF00F0FF).copy(alpha = 0.55f),
                                RoundedCornerShape(14.dp)
                            )
                        ) {
                            Text(
                                text = "00:${remainingSeconds.toString().padStart(2, '0')}",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xCC1E1B4B))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            .clickable(onClick = onCloseGame)
                            .testTag("close_ar_video_game_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close AR Video Game",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Live Family Scoreboard + Combo Flame Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                sortedLeaderboard.forEach { (member, score) ->
                    val isLeader = member == leaderMember
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xB80E162B))
                            .border(
                                width = if (isLeader) 1.5.dp else 1.dp,
                                color = if (isLeader) Color(0xFFFFD60A) else member.haloColor().copy(alpha = 0.55f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        if (isLeader) {
                            Text(text = "👑", fontSize = 11.sp)
                        }
                        Text(
                            text = member.displayName.substringBefore(" "),
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "$score",
                            color = if (isLeader) Color(0xFFFFD60A) else Color(0xFF00F0FF),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                if (comboCount >= 2 && gameState.mode != VideoArGameMode.FACE_MIMIC) {
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xDDFF3B8D)
                    ) {
                        Text(
                            text = "🔥 x$comboCount",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // 4. FACE MIMIC AR — Floating Holographic Challenge & Live Family Vote Deck (bottom of video so faces stay wide open!)
        if (gameState.mode == VideoArGameMode.FACE_MIMIC) {
            val displayChallenge = FACE_MIMIC_CHALLENGES[mimicSpinDisplayIdx.mod(FACE_MIMIC_CHALLENGES.size)]
            val hasVoted = selfMember in gameState.mimicVotesByVoter
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xD8151232), Color(0xEA0C1224))
                        )
                    )
                    .border(
                        width = 1.6.dp,
                        brush = Brush.horizontalGradient(listOf(Color(0xFFFF3B8D), Color(0xFFFFD60A), Color(0xFF00F0FF))),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(1.5.dp, Color(0xFFFFD60A), CircleShape)
                    ) {
                        Text(text = displayChallenge.emoji, fontSize = 24.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (mimicRouletteSpinning) {
                                "SPINNING CHALLENGE…"
                            } else {
                                "ROUND ${gameState.mimicRoundNumber} • ${displayChallenge.title}"
                            },
                            color = Color(0xFFFFD60A),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = displayChallenge.instruction,
                            color = Color.White,
                            fontSize = 12.5.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2
                        )
                    }

                    // Dramatic Neon Countdown Ring OR Next Spin Button
                    if (!mimicRouletteSpinning && mimicCountdown > 0) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0x33FF3B8D))
                                .border(2.5.dp, Color(0xFF00F0FF), CircleShape)
                        ) {
                            Text(
                                text = "$mimicCountdown",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    } else if (!mimicRouletteSpinning) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFF7C3AED), Color(0xFF06B6D4))))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onNextFaceMimicRound()
                                }
                                .testTag("face_mimic_next_spin_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Casino,
                                contentDescription = "Spin next face challenge",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Vote Bar once countdown finishes!
                AnimatedVisibility(visible = !mimicRouletteSpinning && mimicCountdown == 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isSoloPreview) {
                                "🎉 Nailed it! Tap your badge for +50 pts or spin again!"
                            } else if (hasVoted) {
                                "👑 Vote counted! Tap the dice to spin the next hilarious face!"
                            } else {
                                "👑 Tap who made the funniest face on live video (+50 pts):"
                            },
                            color = Color(0xFF7DD3FC),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val voteTargets = (participants + selfMember).distinct()
                            voteTargets.forEach { candidate ->
                                val alreadyPicked = gameState.mimicVotesByVoter[selfMember] == candidate
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (alreadyPicked) Color(0xFFFFD60A) else Color.White.copy(alpha = 0.14f)
                                        )
                                        .border(
                                            1.dp,
                                            if (alreadyPicked) Color.White else candidate.haloColor(),
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable(enabled = !hasVoted) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onVoteFaceMimicWinner(candidate)
                                        }
                                        .padding(vertical = 8.dp, horizontal = 6.dp)
                                        .testTag("mimic_vote_${candidate.name.lowercase()}")
                                ) {
                                    Text(
                                        text = "👑 ${candidate.displayName.substringBefore(" ")}",
                                        color = if (alreadyPicked) Color(0xFF0F172A) else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Round-End Holographic Victory Podium (Meteor Blitz & Bubble Storm)
        AnimatedVisibility(
            visible = isRoundFinished && gameState.mode != VideoArGameMode.FACE_MIMIC,
            enter = fadeIn() + scaleIn(initialScale = 0.9f),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xEB151238), Color(0xF20A1022)))
                    )
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(listOf(Color(0xFFFFD60A), Color(0xFF00F0FF), Color(0xFFFF3B8D))),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .padding(18.dp)
                    .testTag("ar_game_victory_podium")
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = "Victory trophy",
                    tint = Color(0xFFFFD60A),
                    modifier = Modifier.size(42.dp)
                )
                Text(
                    text = "${gameState.mode.emoji} ${gameState.mode.title} Complete!",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                if (bestCombo >= 2) {
                    Text(
                        text = "Best Streak: 🔥 x$bestCombo Combo!",
                        color = Color(0xFF7DD3FC),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    sortedLeaderboard.forEachIndexed { idx, (member, score) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (idx == 0) Color(0x33FFD60A) else Color.White.copy(alpha = 0.08f)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${if (idx == 0) "👑" else "#${idx + 1}"} ${member.displayName}",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "$score pts",
                                color = if (idx == 0) Color(0xFFFFD60A) else Color(0xFF00F0FF),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF06B6D4), Color(0xFF7C3AED))))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onRestartRound(gameState.mode)
                            }
                            .testTag("ar_game_play_again_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = "Play again",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Play Again",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                            .clickable {
                                val nextIdx = (gameState.mode.ordinal + 1).mod(VideoArGameMode.entries.size)
                                onSelectMode(VideoArGameMode.entries[nextIdx])
                            }
                            .testTag("ar_game_next_mode_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Try next game",
                            tint = Color(0xFFFFD60A),
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Next Game",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

private fun updateEffects(
    particles: MutableList<ArParticle>,
    lasers: MutableList<ArLaserShot>,
    shockwaves: MutableList<ArShockwave>,
    popups: MutableList<ArFloatingScore>,
    swipeTrail: MutableList<SwipeTrailNode>,
    dt: Float
) {
    val pIt = particles.listIterator()
    while (pIt.hasNext()) {
        val p = pIt.next()
        p.x += p.vx * dt
        p.y += p.vy * dt
        p.vy += 0.28f * dt
        p.life -= dt * 1.45f
        if (p.life <= 0f) pIt.remove()
    }
    val lIt = lasers.listIterator()
    while (lIt.hasNext()) {
        val l = lIt.next()
        l.life -= dt * 6.2f
        if (l.life <= 0f) lIt.remove()
    }
    val sIt = shockwaves.listIterator()
    while (sIt.hasNext()) {
        val s = sIt.next()
        s.life -= dt * 2.4f
        if (s.life <= 0f) sIt.remove()
    }
    val fIt = popups.listIterator()
    while (fIt.hasNext()) {
        val f = fIt.next()
        f.life -= dt * 1.15f
        if (f.life <= 0f) fIt.remove()
    }
    val tIt = swipeTrail.listIterator()
    while (tIt.hasNext()) {
        val node = tIt.next()
        node.life -= dt * 4.5f
        if (node.life <= 0f) tIt.remove()
    }
}

private fun spawnMeteorTarget(id: Int, kind: ArTargetKind, rng: Random): ArGameTarget {
    val fromSide = rng.nextBoolean()
    val startX = if (fromSide) (if (rng.nextBoolean()) -0.06f else 1.06f) else (0.14f + rng.nextFloat() * 0.72f)
    val startY = if (fromSide) (0.16f + rng.nextFloat() * 0.45f) else -0.06f
    val vx = if (fromSide) (if (startX < 0f) 0.16f + rng.nextFloat() * 0.14f else -(0.16f + rng.nextFloat() * 0.14f)) else (rng.nextFloat() - 0.5f) * 0.16f
    val vy = if (fromSide) (0.04f + rng.nextFloat() * 0.10f) else (0.18f + rng.nextFloat() * 0.14f)

    return when (kind) {
        ArTargetKind.BOSS_UFO -> ArGameTarget(
            id = id,
            kind = kind,
            x = 0.5f,
            y = 0.28f,
            vx = if (rng.nextBoolean()) 0.20f else -0.20f,
            vy = 0f,
            radiusNorm = 0.105f,
            wobblePhase = rng.nextFloat() * 6.28f,
            spinSpeed = 1.5f,
            hp = 5,
            maxHp = 5,
            points = 100,
            primaryColor = Color(0xFF39FF14),
            accentColor = Color(0xFF00F0FF)
        )
        ArTargetKind.NOVA_ORB -> ArGameTarget(
            id = id,
            kind = kind,
            x = startX,
            y = startY,
            vx = vx * 0.9f,
            vy = vy * 0.9f,
            radiusNorm = 0.072f,
            wobblePhase = rng.nextFloat() * 6.28f,
            spinSpeed = 4f,
            hp = 1,
            maxHp = 1,
            points = 35,
            primaryColor = Color(0xFFFF3B8D),
            accentColor = Color(0xFFFFD60A)
        )
        ArTargetKind.FREEZE_ORB -> ArGameTarget(
            id = id,
            kind = kind,
            x = startX,
            y = startY,
            vx = vx * 0.9f,
            vy = vy * 0.9f,
            radiusNorm = 0.068f,
            wobblePhase = rng.nextFloat() * 6.28f,
            spinSpeed = 3f,
            hp = 1,
            maxHp = 1,
            points = 25,
            primaryColor = Color(0xFF38BDF8),
            accentColor = Color(0xFFE0F2FE)
        )
        ArTargetKind.STAR_CORE -> ArGameTarget(
            id = id,
            kind = kind,
            x = startX,
            y = startY,
            vx = vx * 1.15f,
            vy = vy * 1.15f,
            radiusNorm = 0.068f,
            wobblePhase = rng.nextFloat() * 6.28f,
            spinSpeed = 3.5f,
            hp = 1,
            maxHp = 1,
            points = 25,
            primaryColor = Color(0xFFFFD60A),
            accentColor = Color(0xFFFF8C42)
        )
        else -> ArGameTarget(
            id = id,
            kind = ArTargetKind.NEON_METEOR,
            x = startX,
            y = startY,
            vx = vx,
            vy = vy,
            radiusNorm = 0.064f + rng.nextFloat() * 0.016f,
            wobblePhase = rng.nextFloat() * 6.28f,
            spinSpeed = 2.4f,
            hp = 1,
            maxHp = 1,
            points = 10,
            primaryColor = listOf(Color(0xFFFF3B8D), Color(0xFFA855F7), Color(0xFFFF7A00)).random(rng),
            accentColor = Color(0xFF00F0FF)
        )
    }
}

private fun spawnBubbleTarget(id: Int, kind: ArTargetKind, rng: Random): ArGameTarget {
    val startX = 0.12f + rng.nextFloat() * 0.76f
    return when (kind) {
        ArTargetKind.BUBBLE_CROWN -> ArGameTarget(
            id = id,
            kind = kind,
            x = startX,
            y = 1.08f,
            vx = (rng.nextFloat() - 0.5f) * 0.06f,
            vy = -(0.20f + rng.nextFloat() * 0.08f),
            radiusNorm = 0.072f,
            wobblePhase = rng.nextFloat() * 6.28f,
            spinSpeed = 1f,
            hp = 1,
            maxHp = 1,
            points = 60,
            primaryColor = Color(0xFFFFD60A),
            accentColor = Color(0xFFFFF59D)
        )
        ArTargetKind.BUBBLE_RAINBOW -> ArGameTarget(
            id = id,
            kind = kind,
            x = startX,
            y = 1.08f,
            vx = (rng.nextFloat() - 0.5f) * 0.05f,
            vy = -(0.14f + rng.nextFloat() * 0.07f),
            radiusNorm = 0.092f,
            wobblePhase = rng.nextFloat() * 6.28f,
            spinSpeed = 1f,
            hp = 1,
            maxHp = 1,
            points = 40,
            primaryColor = Color(0xFFFF3B8D),
            accentColor = Color(0xFF00F0FF)
        )
        else -> ArGameTarget(
            id = id,
            kind = ArTargetKind.BUBBLE_NORMAL,
            x = startX,
            y = 1.08f,
            vx = (rng.nextFloat() - 0.5f) * 0.06f,
            vy = -(0.16f + rng.nextFloat() * 0.10f),
            radiusNorm = 0.060f + rng.nextFloat() * 0.022f,
            wobblePhase = rng.nextFloat() * 6.28f,
            spinSpeed = 1f,
            hp = 1,
            maxHp = 1,
            points = 15,
            primaryColor = listOf(Color(0xFF00F0FF), Color(0xFFA855F7), Color(0xFF38BDF8), Color(0xFFFF7EB6)).random(rng),
            accentColor = Color.White
        )
    }
}

private fun DrawScope.drawArTarget(
    t: ArGameTarget,
    center: Offset,
    r: Float,
    tick: Long
) {
    val angle = (tick * 0.016f * t.spinSpeed * 57.3f + t.wobblePhase * 57.3f) % 360f
    when (t.kind) {
        ArTargetKind.NEON_METEOR -> {
            // Plasma tail
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(t.primaryColor.copy(alpha = 0.72f), Color.Transparent),
                    start = center,
                    end = Offset(center.x - t.vx * 180f, center.y - t.vy * 180f)
                ),
                start = center,
                end = Offset(center.x - t.vx * 180f, center.y - t.vy * 180f),
                strokeWidth = r * 0.9f,
                cap = StrokeCap.Round
            )
            // Outer neon halo
            drawCircle(
                brush = Brush.radialGradient(listOf(t.primaryColor.copy(alpha = 0.45f), Color.Transparent), center, r * 1.65f),
                radius = r * 1.65f,
                center = center
            )
            // Rotating faceted meteor crystal polygon
            rotate(degrees = angle, pivot = center) {
                val poly = Path()
                val sides = 7
                for (i in 0 until sides) {
                    val a = (i.toFloat() / sides) * 2f * PI.toFloat()
                    val rad = r * if (i % 2 == 0) 1.0f else 0.78f
                    val px = center.x + cos(a) * rad
                    val py = center.y + sin(a) * rad
                    if (i == 0) poly.moveTo(px, py) else poly.lineTo(px, py)
                }
                poly.close()
                drawPath(poly, color = t.primaryColor)
                drawPath(poly, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 2.2.dp.toPx()))
            }
        }

        ArTargetKind.STAR_CORE -> {
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFFD60A).copy(alpha = 0.55f), Color.Transparent), center, r * 1.8f),
                radius = r * 1.8f,
                center = center
            )
            rotate(degrees = angle, pivot = center) {
                val star = Path()
                for (i in 0 until 10) {
                    val a = (i.toFloat() / 10f) * 2f * PI.toFloat() - PI.toFloat() / 2f
                    val rad = if (i % 2 == 0) r * 1.1f else r * 0.48f
                    val px = center.x + cos(a) * rad
                    val py = center.y + sin(a) * rad
                    if (i == 0) star.moveTo(px, py) else star.lineTo(px, py)
                }
                star.close()
                drawPath(star, brush = Brush.radialGradient(listOf(Color.White, Color(0xFFFFD60A), Color(0xFFFF8C42)), center, r))
                drawPath(star, color = Color.White, style = Stroke(width = 2.dp.toPx()))
            }
        }

        ArTargetKind.BOSS_UFO -> {
            val flashColor = if (t.hitFlash > 0.2f) Color.White else t.primaryColor
            // Tractor beam glow underneath
            val beam = Path().apply {
                moveTo(center.x - r * 0.5f, center.y + r * 0.25f)
                lineTo(center.x - r * 0.95f, center.y + r * 1.6f)
                lineTo(center.x + r * 0.95f, center.y + r * 1.6f)
                lineTo(center.x + r * 0.5f, center.y + r * 0.25f)
                close()
            }
            drawPath(
                beam,
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF00F0FF).copy(alpha = 0.36f), Color.Transparent),
                    startY = center.y,
                    endY = center.y + r * 1.6f
                )
            )
            // Glass alien dome
            drawOval(
                brush = Brush.radialGradient(listOf(Color(0xFFE0F2FE), Color(0xFF06B6D4)), Offset(center.x, center.y - r * 0.25f), r * 0.7f),
                topLeft = Offset(center.x - r * 0.55f, center.y - r * 0.65f),
                size = Size(r * 1.1f, r * 0.85f)
            )
            // Saucer body hull
            drawOval(
                brush = Brush.horizontalGradient(listOf(Color(0xFF4C1D95), flashColor, Color(0xFF4C1D95))),
                topLeft = Offset(center.x - r, center.y - r * 0.24f),
                size = Size(r * 2f, r * 0.68f)
            )
            drawOval(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = Offset(center.x - r, center.y - r * 0.24f),
                size = Size(r * 2f, r * 0.68f),
                style = Stroke(width = 2.dp.toPx())
            )
            // Blinking hull rim lights
            for (i in -2..2) {
                val lx = center.x + i * r * 0.36f
                val ly = center.y + r * 0.1f
                drawCircle(
                    color = if ((tick / 6 + i).mod(2) == 0) Color(0xFFFFD60A) else Color(0xFFFF3B8D),
                    radius = 4.dp.toPx(),
                    center = Offset(lx, ly)
                )
            }
            // Circular Boss HP arc around saucer
            val hpFraction = (t.hp.toFloat() / t.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
            drawArc(
                color = Color(0xFFFF3B8D),
                startAngle = -90f,
                sweepAngle = 360f * hpFraction,
                useCenter = false,
                topLeft = Offset(center.x - r * 1.18f, center.y - r * 0.92f),
                size = Size(r * 2.36f, r * 1.84f),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        ArTargetKind.NOVA_ORB -> {
            rotate(degrees = angle, pivot = center) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(Color(0xFFFF3B8D), Color(0xFFFFD60A), Color(0xFF00F0FF), Color(0xFF39FF14), Color(0xFFFF3B8D)),
                        center = center
                    ),
                    radius = r * 1.15f,
                    center = center,
                    style = Stroke(width = 4.dp.toPx())
                )
            }
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White, Color(0xFFFF3B8D), Color(0xFF7C3AED)), center, r),
                radius = r * 0.85f,
                center = center
            )
        }

        ArTargetKind.FREEZE_ORB -> {
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White, Color(0xFF38BDF8), Color(0xFF0284C7)), center, r),
                radius = r,
                center = center
            )
            // Snowflake cross spokes
            rotate(degrees = angle * 0.5f, pivot = center) {
                for (i in 0 until 3) {
                    val a = i * 60f * (PI.toFloat() / 180f)
                    drawLine(
                        color = Color.White,
                        start = Offset(center.x - cos(a) * r * 0.72f, center.y - sin(a) * r * 0.72f),
                        end = Offset(center.x + cos(a) * r * 0.72f, center.y + sin(a) * r * 0.72f),
                        strokeWidth = 2.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        ArTargetKind.BUBBLE_NORMAL,
        ArTargetKind.BUBBLE_RAINBOW,
        ArTargetKind.BUBBLE_CROWN -> {
            // Translucent 3D Iridescent Soap Bubble!
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.08f),
                        t.primaryColor.copy(alpha = if (t.kind == ArTargetKind.BUBBLE_CROWN) 0.42f else 0.24f),
                        t.accentColor.copy(alpha = 0.52f)
                    ),
                    center = Offset(center.x - r * 0.22f, center.y - r * 0.22f),
                    radius = r * 1.15f
                ),
                radius = r,
                center = center
            )
            // Iridescent soap rim
            val rimBrush = if (t.kind == ArTargetKind.BUBBLE_RAINBOW) {
                Brush.sweepGradient(
                    listOf(Color(0xFFFF3B8D), Color(0xFFFFD60A), Color(0xFF00F0FF), Color(0xFF39FF14), Color(0xFFFF3B8D)),
                    center = center
                )
            } else {
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.92f), t.primaryColor, t.accentColor),
                    start = Offset(center.x - r, center.y - r),
                    end = Offset(center.x + r, center.y + r)
                )
            }
            drawCircle(
                brush = rimBrush,
                radius = r,
                center = center,
                style = Stroke(width = if (t.kind == ArTargetKind.BUBBLE_RAINBOW) 3.5.dp.toPx() else 2.2.dp.toPx())
            )
            // Glossy curved specular highlight top-left
            drawOval(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = Offset(center.x - r * 0.56f, center.y - r * 0.58f),
                size = Size(r * 0.38f, r * 0.22f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.72f),
                radius = r * 0.09f,
                center = Offset(center.x - r * 0.20f, center.y - r * 0.62f)
            )
            // Tiny golden star core inside Crown bubbles
            if (t.kind == ArTargetKind.BUBBLE_CROWN) {
                drawCircle(
                    color = Color(0xFFFFD60A),
                    radius = r * 0.28f,
                    center = center
                )
                drawCircle(
                    color = Color.White,
                    radius = r * 0.13f,
                    center = center
                )
            }
        }
    }
}
