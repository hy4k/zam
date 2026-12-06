package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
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
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.game.ArcadeAudioEngine
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Palette fused directly from all 3 user visual references:
// 1. Living Turquoise Ocean Waves  2. Obsidian Peeled Corner + Sunset-Amber Carved Clock  3. 3D Clay Diorama
val MagicObsidian = Color(0xFF10151E)
val MagicObsidianCard = Color(0xFF131A24)
val MagicSunsetAmber = Color(0xFFF08A3C)
val MagicSunsetAmberDeep = Color(0xFFD66A20)
val MagicSunsetAmberBright = Color(0xFFFFBC6E)
val MagicLagoonBright = Color(0xFF28E7D3)
val MagicLagoonMid = Color(0xFF06A9A2)
val MagicLagoonDeep = Color(0xFF044D5A)
val MagicLagoonAbyss = Color(0xFF042834)
val MagicGoldLight = Color(0xFFFFE58F)
val MagicGoldPrimary = Color(0xFFFFB224)
val MagicGoldDeep = Color(0xFFCA6B00)
val MagicPaperCream = Color(0xFFF6F2EA)

/**
 * Reference 1 (Liquid Water Video):
 * Multi-layered living translucent turquoise ocean waves flowing gently across the lagoon horizon,
 * with sunlit specular crests, shimmering underwater caustics, rising air bubbles, dynamic tide
 * surge when a family member boards, and interactive water tap splash ripples!
 */
@Composable
fun LiquidOceanWaveOverlay(
    tideFraction: Float,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val animatedTide by animateFloatAsState(
        targetValue = tideFraction.coerceIn(0.32f, 0.72f),
        animationSpec = if (reducedMotion) tween(120) else spring(dampingRatio = 0.72f, stiffness = 120f),
        label = "ocean_tide_fraction"
    )

    val infinite = rememberInfiniteTransition(label = "magic_ocean_waves")
    val wavePhaseA by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (reducedMotion) 0f else (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase_a"
    )
    val wavePhaseB by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (reducedMotion) 0f else (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase_b"
    )
    val bubbleCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (reducedMotion) 0f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bubble_cycle"
    )

    // Interactive tap splash ripple in the ocean lagoon
    var splashOrigin by remember { mutableStateOf<Offset?>(null) }
    val splashProgress = remember { Animatable(1f) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val waterTopY = size.height * animatedTide
                    if (offset.y >= waterTopY - 36f) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        ArcadeAudioEngine.playBoardTap(isPlayerX = false)
                        splashOrigin = offset
                        scope.launch {
                            splashProgress.snapTo(0f)
                            splashProgress.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(
                                    durationMillis = if (reducedMotion) 240 else 860,
                                    easing = FastOutSlowInEasing
                                )
                            )
                        }
                    }
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val baseWaterY = h * animatedTide

        // Layer 1: Distant sunlit translucent aqua swell
        val backPath = Path().apply {
            moveTo(0f, h)
            lineTo(0f, baseWaterY)
            val steps = 32
            for (i in 0..steps) {
                val frac = i / steps.toFloat()
                val x = frac * w
                val y = baseWaterY - 8.dp.toPx() +
                    sin(frac * 2.4f * PI.toFloat() + wavePhaseB) * 9.dp.toPx() +
                    cos(frac * 4.2f * PI.toFloat() - wavePhaseA * 0.7f) * 3.5.dp.toPx()
                lineTo(x, y)
            }
            lineTo(w, h)
            close()
        }
        drawPath(
            path = backPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    MagicLagoonBright.copy(alpha = 0.34f),
                    MagicLagoonMid.copy(alpha = 0.56f),
                    MagicLagoonDeep.copy(alpha = 0.78f),
                    MagicLagoonAbyss.copy(alpha = 0.94f)
                ),
                startY = baseWaterY - 16.dp.toPx(),
                endY = h
            )
        )

        // Layer 2: Primary foreground glassy turquoise ocean wave with specular seafoam crest!
        val frontPoints = mutableListOf<Offset>()
        val frontSteps = 36
        for (i in 0..frontSteps) {
            val frac = i / frontSteps.toFloat()
            val x = frac * w
            val y = baseWaterY + 8.dp.toPx() +
                sin(frac * 2.0f * PI.toFloat() - wavePhaseA) * 11.dp.toPx() +
                sin(frac * 4.8f * PI.toFloat() + wavePhaseB) * 3.dp.toPx()
            frontPoints.add(Offset(x, y))
        }
        val frontPath = Path().apply {
            moveTo(0f, h)
            frontPoints.forEach { lineTo(it.x, it.y) }
            lineTo(w, h)
            close()
        }
        drawPath(
            path = frontPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF4CF8E4).copy(alpha = 0.42f),
                    MagicLagoonMid.copy(alpha = 0.68f),
                    Color(0xFF045864).copy(alpha = 0.88f),
                    MagicLagoonAbyss.copy(alpha = 0.97f)
                ),
                startY = baseWaterY,
                endY = h
            )
        )

        // Crisp sunlit glass crest shimmer ribbon riding along the front wave!
        val crestPath = Path().apply {
            frontPoints.forEachIndexed { idx, pt ->
                if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
            }
        }
        drawPath(
            path = crestPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.25f),
                    Color(0xFFD6FFF9).copy(alpha = 0.88f),
                    Color.White.copy(alpha = 0.92f),
                    Color(0xFF9EFFF4).copy(alpha = 0.42f)
                )
            ),
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
        )

        // Shimmering underwater caustic light ribbons
        for (band in 0..2) {
            val bandY = baseWaterY + (34 + band * 48).dp.toPx()
            if (bandY < h - 20f) {
                val causticPath = Path().apply {
                    for (s in 0..20) {
                        val f = s / 20f
                        val x = f * w
                        val y = bandY + sin(f * 3.2f * PI.toFloat() + wavePhaseA + band * 1.4f) * 6.dp.toPx()
                        if (s == 0) moveTo(x, y) else lineTo(x, y)
                    }
                }
                drawPath(
                    path = causticPath,
                    color = Color(0xFF7BFFF2).copy(alpha = 0.10f - band * 0.022f),
                    style = Stroke(width = (3.5f - band * 0.6f).dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        // Gentle glowing ocean bubbles drifting upward inside the lagoon
        if (!reducedMotion) {
            for (b in 0 until 10) {
                val seedX = ((b * 0.137f + 0.08f) % 0.88f) + 0.06f
                val phase = (bubbleCycle + b * 0.11f) % 1f
                val bx = w * seedX + sin(phase * 2f * PI.toFloat() + b) * 9.dp.toPx()
                val by = h - phase * (h - baseWaterY - 12.dp.toPx()).coerceAtLeast(40f)
                val r = (2.2f + (b % 3) * 1.5f).dp.toPx()
                val alpha = (sin(phase * PI.toFloat())).coerceIn(0f, 1f) * 0.45f
                if (by > baseWaterY + 10.dp.toPx()) {
                    drawCircle(
                        color = Color(0xFFB5FFF8).copy(alpha = alpha),
                        radius = r,
                        center = Offset(bx, by)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = alpha * 0.9f),
                        radius = r * 0.36f,
                        center = Offset(bx - r * 0.25f, by - r * 0.25f)
                    )
                }
            }
        }

        // Interactive Ocean Splash Ripple Rings when Adam taps the water!
        val origin = splashOrigin
        val sp = splashProgress.value
        if (origin != null && sp < 0.99f) {
            val fade = (1f - sp).coerceIn(0f, 1f)
            val rx1 = 10.dp.toPx() + sp * 74.dp.toPx()
            val rx2 = 4.dp.toPx() + sp * 46.dp.toPx()
            drawOval(
                color = Color(0xFFC8FFF8).copy(alpha = fade * 0.85f),
                topLeft = Offset(origin.x - rx1, origin.y - rx1 * 0.34f),
                size = Size(rx1 * 2f, rx1 * 0.68f),
                style = Stroke(width = (3.dp.toPx() * fade).coerceAtLeast(1f))
            )
            drawOval(
                color = MagicGoldLight.copy(alpha = fade * 0.72f),
                topLeft = Offset(origin.x - rx2, origin.y - rx2 * 0.34f),
                size = Size(rx2 * 2f, rx2 * 0.68f),
                style = Stroke(width = (2.dp.toPx() * fade).coerceAtLeast(1f))
            )
            // Tiny joyful water droplets popping up
            for (d in 0 until 6) {
                val angle = -PI.toFloat() * (0.15f + (d / 5f) * 0.70f)
                val dist = 12.dp.toPx() + sp * 36.dp.toPx()
                val dx = origin.x + cos(angle) * dist
                val dy = origin.y + sin(angle) * dist + sp * sp * 20.dp.toPx()
                drawCircle(
                    color = Color.White.copy(alpha = fade * 0.9f),
                    radius = 2.6.dp.toPx() * fade,
                    center = Offset(dx, dy)
                )
            }
        }
    }
}

/**
 * Reference 3 (3D Clay Airplane Diorama):
 * A richly sculpted, Pixar-warm golden toy airliner soaring across the pastel sky with glowing
 * turbofans and a shimmering stardust trail. Tapping the plane makes it perform a celebratory
 * 360° barrel-roll / sky loop with bursting golden stars & a playful surprise bubble for Adam!
 */
@Composable
fun InteractiveGoldenAirplaneSky(
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val infinite = rememberInfiniteTransition(label = "golden_plane_flight")

    val cruiseBob by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "plane_bob"
    )
    val cruiseDrift by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "plane_drift"
    )
    val sparklePulse by infinite.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkle_pulse"
    )

    val barrelRollAnim = remember { Animatable(0f) }
    val starBurstAnim = remember { Animatable(1f) }
    var tapCount by remember { mutableIntStateOf(0) }
    var activeGreeting by remember { mutableStateOf<String?>(null) }

    val greetings = remember {
        listOf(
            "Captain Adam ready for takeoff! ✈️",
            "Woohoo! Loop-the-loop! ✨",
            "Flying to Holy Moly Island! 🌴",
            "Turbo clouds engaged! ⭐"
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(126.dp)
            .semantics {
                role = Role.Button
                contentDescription = "Tap the golden airplane for a magic sky loop"
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                ArcadeAudioEngine.playSuperGem()
                val msg = greetings[tapCount % greetings.size]
                tapCount++
                activeGreeting = msg
                scope.launch {
                    launch {
                        barrelRollAnim.snapTo(0f)
                        barrelRollAnim.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = if (reducedMotion) 180 else 920,
                                easing = FastOutSlowInEasing
                            )
                        )
                        barrelRollAnim.snapTo(0f)
                    }
                    launch {
                        starBurstAnim.snapTo(0f)
                        starBurstAnim.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = if (reducedMotion) 200 else 1050,
                                easing = FastOutSlowInEasing
                            )
                        )
                    }
                    delay(2100L)
                    if (activeGreeting == msg) {
                        activeGreeting = null
                    }
                }
            }
            .testTag("login_magic_airplane")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val rollT = barrelRollAnim.value
            val loopOffsetX = if (rollT > 0f && !reducedMotion) sin(rollT * 2f * PI.toFloat()) * 22.dp.toPx() else 0f
            val loopOffsetY = if (rollT > 0f && !reducedMotion) -sin(rollT * PI.toFloat()) * 24.dp.toPx() else 0f

            val planeCenter = Offset(
                x = w * 0.56f + (if (reducedMotion) 0f else cruiseDrift * 18.dp.toPx()) + loopOffsetX,
                y = h * 0.54f + (if (reducedMotion) 0f else cruiseBob * 7.dp.toPx()) + loopOffsetY
            )
            val pitchDeg = -10f +
                (if (reducedMotion) 0f else cruiseBob * 3.2f) +
                (if (rollT > 0f && !reducedMotion) -360f * rollT else 0f)

            // 1. Dreamy curving white-gold stardust contrail behind the golden airliner
            val trailPath = Path().apply {
                moveTo(planeCenter.x - 58.dp.toPx(), planeCenter.y + 18.dp.toPx())
                cubicTo(
                    planeCenter.x - 105.dp.toPx(), planeCenter.y + 28.dp.toPx(),
                    w * 0.14f, h * 0.88f,
                    -10.dp.toPx(), h * 0.78f
                )
            }
            drawPath(
                path = trailPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.42f),
                        MagicGoldLight.copy(alpha = 0.78f)
                    )
                ),
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = trailPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.72f),
                        Color.White.copy(alpha = 0.95f)
                    )
                ),
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )

            // Twinkling mini trail stars
            for (s in 0..4) {
                val frac = s / 4f
                val sx = planeCenter.x - (62 + s * 26).dp.toPx()
                val sy = planeCenter.y + (16 + s * 8).dp.toPx() + sin(s * 1.9f + cruiseBob) * 5.dp.toPx()
                val starAlpha = (0.35f + sparklePulse * 0.55f) * (1f - frac * 0.45f)
                drawFourPointStar(
                    center = Offset(sx, sy),
                    radius = (4.5f - s * 0.5f).dp.toPx(),
                    color = if (s % 2 == 0) MagicGoldLight.copy(alpha = starAlpha) else Color.White.copy(alpha = starAlpha)
                )
            }

            // 2. Interactive Starburst Shower when Adam taps the airplane!
            val burstP = starBurstAnim.value
            if (burstP < 0.99f) {
                val fade = (1f - burstP).coerceIn(0f, 1f)
                for (i in 0 until 14) {
                    val angle = (i.toFloat() / 14f) * 2f * PI.toFloat() + 0.25f
                    val dist = 18.dp.toPx() + burstP * (58 + (i % 3) * 18).dp.toPx()
                    val bx = planeCenter.x + cos(angle) * dist
                    val by = planeCenter.y + sin(angle) * dist
                    val starColor = when (i % 3) {
                        0 -> MagicGoldLight
                        1 -> MagicLagoonBright
                        else -> Color.White
                    }
                    drawFourPointStar(
                        center = Offset(bx, by),
                        radius = (7.dp.toPx() * fade).coerceAtLeast(1.5f),
                        color = starColor.copy(alpha = fade)
                    )
                }
            }

            // 3. Sculpted 3D Clay Golden Toy Airliner (inspired directly by Image 3!)
            withTransform({
                translate(left = planeCenter.x, top = planeCenter.y)
                rotate(degrees = pitchDeg, pivot = Offset.Zero)
            }) {
                val s = 1.04f

                // Soft volumetric sky shadow under the fuselage
                drawOval(
                    color = Color(0x2A6E3810),
                    topLeft = Offset(-52.dp.toPx() * s, 18.dp.toPx() * s),
                    size = Size(102.dp.toPx() * s, 14.dp.toPx() * s)
                )

                // Far upper wing (behind fuselage)
                val farWing = Path().apply {
                    moveTo(-4.dp.toPx() * s, -8.dp.toPx() * s)
                    lineTo(-28.dp.toPx() * s, -30.dp.toPx() * s)
                    lineTo(-10.dp.toPx() * s, -31.dp.toPx() * s)
                    lineTo(18.dp.toPx() * s, -8.dp.toPx() * s)
                    close()
                }
                drawPath(
                    path = farWing,
                    brush = Brush.linearGradient(
                        colors = listOf(MagicGoldLight, MagicGoldPrimary, MagicGoldDeep),
                        start = Offset(-20.dp.toPx(), -30.dp.toPx()),
                        end = Offset(12.dp.toPx(), -6.dp.toPx())
                    )
                )

                // Sculpted tall vertical tail fin
                val tailFin = Path().apply {
                    moveTo(-54.dp.toPx() * s, -4.dp.toPx() * s)
                    lineTo(-70.dp.toPx() * s, -34.dp.toPx() * s)
                    lineTo(-56.dp.toPx() * s, -35.dp.toPx() * s)
                    lineTo(-36.dp.toPx() * s, -6.dp.toPx() * s)
                    close()
                }
                drawPath(
                    path = tailFin,
                    brush = Brush.linearGradient(
                        colors = listOf(MagicGoldLight, MagicGoldPrimary, MagicGoldDeep),
                        start = Offset(-64.dp.toPx(), -34.dp.toPx()),
                        end = Offset(-40.dp.toPx(), -4.dp.toPx())
                    )
                )
                // Rear horizontal stabilizer
                drawOval(
                    brush = Brush.linearGradient(listOf(MagicGoldLight, MagicGoldDeep)),
                    topLeft = Offset(-67.dp.toPx() * s, -5.dp.toPx() * s),
                    size = Size(24.dp.toPx() * s, 8.dp.toPx() * s)
                )

                // Main plump 3D clay fuselage body
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFFF2B8),
                            MagicGoldPrimary,
                            Color(0xFFEA8412),
                            Color(0xFFB35300)
                        ),
                        startY = -16.dp.toPx() * s,
                        endY = 14.dp.toPx() * s
                    ),
                    topLeft = Offset(-60.dp.toPx() * s, -15.dp.toPx() * s),
                    size = Size(124.dp.toPx() * s, 28.dp.toPx() * s),
                    cornerRadius = CornerRadius(15.dp.toPx() * s, 15.dp.toPx() * s)
                )
                // Glossy top sunlight ridge on fuselage
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.48f),
                    topLeft = Offset(-46.dp.toPx() * s, -12.dp.toPx() * s),
                    size = Size(92.dp.toPx() * s, 5.5.dp.toPx() * s),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )

                // Glossy teal-sapphire cockpit windshield
                val cockpit = Path().apply {
                    moveTo(38.dp.toPx() * s, -10.5.dp.toPx() * s)
                    lineTo(54.dp.toPx() * s, -6.5.dp.toPx() * s)
                    lineTo(52.dp.toPx() * s, -0.5.dp.toPx() * s)
                    lineTo(35.dp.toPx() * s, -1.5.dp.toPx() * s)
                    close()
                }
                drawPath(
                    path = cockpit,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF8CFFF5), Color(0xFF147480), Color(0xFF0A3945)),
                        start = Offset(38.dp.toPx(), -11.dp.toPx()),
                        end = Offset(54.dp.toPx(), 0f)
                    )
                )
                // Cute glowing passenger cabin portholes
                for (win in 0 until 7) {
                    val wx = (-30 + win * 9.2f).dp.toPx() * s
                    drawCircle(
                        color = Color(0xFF184D59),
                        radius = 2.6.dp.toPx() * s,
                        center = Offset(wx, -4.5.dp.toPx() * s)
                    )
                    drawCircle(
                        color = Color(0xFFD6FFF9).copy(alpha = 0.85f),
                        radius = 1.2.dp.toPx() * s,
                        center = Offset(wx - 0.6.dp.toPx(), -5.2.dp.toPx() * s)
                    )
                }

                // Foreground swept 3D golden wing popping out toward the viewer!
                val nearWing = Path().apply {
                    moveTo(14.dp.toPx() * s, 2.dp.toPx() * s)
                    lineTo(-22.dp.toPx() * s, 26.dp.toPx() * s)
                    lineTo(-42.dp.toPx() * s, 24.dp.toPx() * s)
                    lineTo(-12.dp.toPx() * s, 2.dp.toPx() * s)
                    close()
                }
                drawPath(
                    path = nearWing,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFFFEC9E), MagicGoldPrimary, MagicGoldDeep),
                        start = Offset(10.dp.toPx(), 2.dp.toPx()),
                        end = Offset(-36.dp.toPx(), 26.dp.toPx())
                    )
                )

                // Twin sculpted 3D turbofan jet engines under the foreground wing
                listOf(Offset(-4.dp.toPx() * s, 14.dp.toPx() * s), Offset(-24.dp.toPx() * s, 21.dp.toPx() * s)).forEach { eng ->
                    // Soft cyan-gold engine glow
                    drawCircle(
                        color = MagicLagoonBright.copy(alpha = 0.35f * sparklePulse),
                        radius = 8.dp.toPx() * s,
                        center = Offset(eng.x - 6.dp.toPx(), eng.y)
                    )
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(MagicGoldLight, MagicGoldDeep)),
                        topLeft = Offset(eng.x - 6.dp.toPx() * s, eng.y - 4.5.dp.toPx() * s),
                        size = Size(16.dp.toPx() * s, 9.dp.toPx() * s),
                        cornerRadius = CornerRadius(4.5.dp.toPx(), 4.5.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFF1F2B38),
                        radius = 3.8.dp.toPx() * s,
                        center = Offset(eng.x + 8.5.dp.toPx() * s, eng.y)
                    )
                    drawCircle(
                        color = MagicLagoonBright.copy(alpha = 0.85f),
                        radius = 1.6.dp.toPx() * s,
                        center = Offset(eng.x + 8.5.dp.toPx() * s, eng.y)
                    )
                }
            }
        }

        // Playful floating Captain Adam greeting pill when the airplane is tapped!
        AnimatedVisibility(
            visible = activeGreeting != null,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.8f, animationSpec = spring(dampingRatio = 0.58f)),
            exit = fadeOut(tween(240)) + scaleOut(targetScale = 0.85f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MagicObsidian.copy(alpha = 0.86f))
                    .border(1.2.dp, MagicGoldLight.copy(alpha = 0.72f), CircleShape)
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Text(
                    text = activeGreeting.orEmpty(),
                    style = TextStyle(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = MagicGoldLight
                )
            }
        }
    }
}

/**
 * Reference 2 (Obsidian Top Card with Tactile Curled Page Peel):
 * Crisp dark matte obsidian welcome plaque featuring live Date, Day, Time-of-Day script,
 * "Holy Moly" wordmark, and an interactive curled paper peel in the bottom-right corner
 * revealing a warm golden-amber secret hint for Adam!
 */
@Composable
fun ObsidianPeeledDayHeader(
    nowMillis: Long,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var peeledOpen by remember { mutableStateOf(false) }

    val cal = remember(nowMillis / 60_000L) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }
    val dayNum = remember(cal) { SimpleDateFormat("dd", Locale.getDefault()).format(cal.time) }
    val monthUpper = remember(cal) { SimpleDateFormat("MMMM", Locale.getDefault()).format(cal.time).uppercase() }
    val weekdayUpper = remember(cal) { SimpleDateFormat("EEEE", Locale.getDefault()).format(cal.time).uppercase() }
    val timeLabel = remember(cal) { SimpleDateFormat("hh:mm a", Locale.getDefault()).format(cal.time) }
    val dayPart = remember(cal) {
        when (cal.get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Morning"
            in 12..16 -> "Afternoon"
            in 17..20 -> "Evening"
            else -> "Starlight"
        }
    }

    val peelSizeFactor by animateFloatAsState(
        targetValue = if (peeledOpen) 1.55f else 1f,
        animationSpec = if (reducedMotion) tween(100) else spring(dampingRatio = 0.62f, stiffness = 240f),
        label = "page_peel_factor"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(26.dp),
                ambientColor = Color(0x8804101C),
                spotColor = Color(0xAA04101C)
            )
            .clip(RoundedCornerShape(26.dp))
            .background(MagicSunsetAmber) // Warm glowing sunset-orange revealed behind the curled page corner!
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                ArcadeAudioEngine.playBoardTap(isPlayerX = true)
                peeledOpen = !peeledOpen
            }
            .testTag("login_peeled_header")
    ) {
        // Hidden golden secret under the bottom-right curled corner!
        Text(
            text = if (peeledOpen) "Tap the plane & waves!" else "✨",
            style = TextStyle(
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.5.sp
            ),
            color = MagicObsidian,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 7.dp)
        )

        // Obsidian top page with realistic curved bottom-right page curl!
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val peelW = (52.dp.toPx() * peelSizeFactor).coerceAtMost(w * 0.44f)
            val peelH = (36.dp.toPx() * peelSizeFactor).coerceAtMost(h * 0.56f)

            // Main obsidian sheet clipped along the peeled diagonal curve
            val sheetPath = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w, h - peelH)
                quadraticTo(w - peelW * 0.45f, h - peelH * 0.10f, w - peelW, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = sheetPath,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF151C26), MagicObsidian, Color(0xFF0B0F16)),
                    start = Offset.Zero,
                    end = Offset(w, h)
                )
            )

            // Deep drop shadow under the curled page flap onto the revealed sunset-orange backing
            val curlShadow = Path().apply {
                moveTo(w - peelW, h)
                quadraticTo(w - peelW * 0.42f, h - peelH * 0.88f, w, h - peelH)
                lineTo(w - peelW * 0.08f, h - peelH * 0.05f)
                close()
            }
            drawPath(path = curlShadow, color = Color.Black.copy(alpha = 0.28f))

            // 3D Curled Paper Underside Flap (exact glossy metallic-paper curl from Reference 2!)
            val flapPath = Path().apply {
                moveTo(w - peelW, h)
                quadraticTo(w - peelW * 0.60f, h - peelH * 0.84f, w, h - peelH)
                quadraticTo(w - peelW * 0.34f, h - peelH * 0.36f, w - peelW, h)
                close()
            }
            drawPath(
                path = flapPath,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF7D828B), MagicPaperCream, Color(0xFFD5D2CB), Color(0xFF646972)),
                    start = Offset(w - peelW, h),
                    end = Offset(w, h - peelH)
                )
            )
            // Thin specular crease edge on the curled flap
            drawPath(
                path = flapPath,
                color = Color.White.copy(alpha = 0.42f),
                style = Stroke(width = 0.8.dp.toPx())
            )
        }

        // Crisp Editorial Content inside the Obsidian Sheet
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 18.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1.2f)) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = dayNum,
                        style = TextStyle(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Light,
                            fontSize = 32.sp,
                            lineHeight = 32.sp,
                            letterSpacing = (-1).sp
                        ),
                        color = MagicSunsetAmber
                    )
                    Column(modifier = Modifier.padding(bottom = 3.dp)) {
                        Text(
                            text = monthUpper,
                            style = TextStyle(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 1.4.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = timeLabel,
                            style = TextStyle(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.5.sp
                            ),
                            color = Color(0xFF9BA8BA)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Holy Moly",
                    style = TextStyle(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        lineHeight = 29.sp,
                        letterSpacing = (-0.5).sp
                    ),
                    color = MagicPaperCream,
                    modifier = Modifier.testTag("login_brand_title")
                )

                Text(
                    text = "Magical family island • Tap the sky or peel corner",
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    ),
                    color = Color(0xFFB5C2D4),
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(
                    text = weekdayUpper,
                    style = TextStyle(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Light,
                        fontSize = 14.sp,
                        letterSpacing = 1.8.sp
                    ),
                    color = Color.White
                )
                Text(
                    text = dayPart,
                    style = TextStyle(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Normal,
                        fontSize = 18.sp
                    ),
                    color = MagicGoldLight
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(68.dp)
                        .height(1.6.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, MagicSunsetAmber, MagicGoldLight)
                            )
                        )
                )
            }
        }
    }
}

/**
 * Reference 2 (Carved-In Neumorphic 3D Sunset-Amber Analog Clock Bowl):
 * Sculpted debossed warm sunset-orange dial with realistic deep top-left inner shadow,
 * warm sunlit bottom-right rim, bold clock numerals, live date, and real-time ticking hands!
 * Tapping the clock chimes softly and releases a joyful burst of glowing golden fireflies!
 */
@Composable
fun SculptedRecessedAnalogClock(
    nowMillis: Long,
    reducedMotion: Boolean,
    size: Dp = 122.dp,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val chimeBurst = remember { Animatable(1f) }
    val pulseScale by animateFloatAsState(
        targetValue = if (chimeBurst.value < 0.45f && !reducedMotion) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = 360f),
        label = "clock_tap_bounce"
    )

    val cal = remember(nowMillis) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }
    val hours = cal.get(Calendar.HOUR)
    val minutes = cal.get(Calendar.MINUTE)
    val seconds = cal.get(Calendar.SECOND)
    val shortDate = remember(nowMillis / 60_000L) {
        SimpleDateFormat("d MMM", Locale.getDefault()).format(cal.time)
    }

    val cardinalPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#141414")
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
    }
    val minorPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#2A1B10")
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
    }
    val datePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#2B190C")
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .semantics {
                role = Role.Button
                contentDescription = "Live carved sunset clock, tap to chime"
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                ArcadeAudioEngine.playStarCatch(combo = 3)
                scope.launch {
                    chimeBurst.snapTo(0f)
                    chimeBurst.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = if (reducedMotion) 200 else 850,
                            easing = FastOutSlowInEasing
                        )
                    )
                }
            }
            .testTag("login_carved_clock"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val outerR = (this.size.minDimension / 2f) * 0.94f * pulseScale
            val bowlR = outerR * 0.84f

            // Outer warm sunset clay bezel halo (sits seamlessly over the 3D diorama)
            drawCircle(
                color = Color(0x55221105),
                radius = outerR,
                center = Offset(cx, cy + 4.dp.toPx())
            )
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(MagicSunsetAmberBright, MagicSunsetAmber, MagicSunsetAmberDeep),
                    start = Offset(cx - outerR, cy - outerR),
                    end = Offset(cx + outerR, cy + outerR)
                ),
                radius = outerR,
                center = Offset(cx, cy)
            )
            // Soft outer bright bottom-right highlight rim (exact neumorphic look from Image 2!)
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0x55471C04), Color.Transparent, Color.White.copy(alpha = 0.72f)),
                    start = Offset(cx - bowlR, cy - bowlR),
                    end = Offset(cx + bowlR, cy + bowlR)
                ),
                radius = bowlR + 2.dp.toPx(),
                center = Offset(cx, cy),
                style = Stroke(width = 4.dp.toPx())
            )

            // Recessed Carved-In Bowl Interior (top-left deep shadow -> warm orange bottom-right!)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        MagicSunsetAmber,
                        Color(0xFFE0772A),
                        Color(0xFF9E440C)
                    ),
                    center = Offset(cx + bowlR * 0.28f, cy + bowlR * 0.28f),
                    radius = bowlR * 1.48f
                ),
                radius = bowlR,
                center = Offset(cx, cy)
            )
            // Inner upper-left concave shadow arc to give unmistakable 3D bowl depth!
            drawArc(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xAA4D1E03), Color.Transparent),
                    start = Offset(cx - bowlR, cy - bowlR),
                    end = Offset(cx + bowlR * 0.3f, cy + bowlR * 0.3f)
                ),
                startAngle = 135f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - bowlR + 3.dp.toPx(), cy - bowlR + 3.dp.toPx()),
                size = Size((bowlR - 3.dp.toPx()) * 2f, (bowlR - 3.dp.toPx()) * 2f),
                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
            )

            // Numerals 1..12 matching Reference 2's iconic bold 12/3/6/9 carved dial!
            val numRadius = bowlR * 0.72f
            cardinalPaint.textSize = bowlR * 0.34f
            minorPaint.textSize = bowlR * 0.19f
            datePaint.textSize = bowlR * 0.16f

            for (n in 1..12) {
                val angle = ((n * 30f) - 90f) * (PI.toFloat() / 180f)
                val isCardinal = n % 3 == 0
                val p = if (isCardinal) cardinalPaint else minorPaint
                val nx = cx + cos(angle) * numRadius
                val ny = cy + sin(angle) * numRadius + p.textSize * 0.36f
                drawContext.canvas.nativeCanvas.drawText(n.toString(), nx, ny, p)
            }

            // Crisp live date text inside the upper-center of the dial
            drawContext.canvas.nativeCanvas.drawText(
                shortDate,
                cx,
                cy - bowlR * 0.20f,
                datePaint
            )

            // Real-time ticking Clock Hands (crisp white with dark edge shadow — just like Reference 2!)
            val hourAngleDeg = ((hours % 12) + minutes / 60f) * 30f - 90f
            val minAngleDeg = (minutes + seconds / 60f) * 6f - 90f
            val secAngleDeg = seconds * 6f - 90f

            // Hour hand
            drawClockHand(
                center = Offset(cx, cy),
                angleDeg = hourAngleDeg,
                length = bowlR * 0.44f,
                strokeWidth = 4.6.dp.toPx(),
                color = Color.White
            )
            // Minute hand
            drawClockHand(
                center = Offset(cx, cy),
                angleDeg = minAngleDeg,
                length = bowlR * 0.64f,
                strokeWidth = 3.dp.toPx(),
                color = Color.White
            )
            // Sweeping turquoise-gold second hand
            val secRad = secAngleDeg * (PI.toFloat() / 180f)
            drawLine(
                color = MagicLagoonBright,
                start = Offset(cx - cos(secRad) * bowlR * 0.14f, cy - sin(secRad) * bowlR * 0.14f),
                end = Offset(cx + cos(secRad) * bowlR * 0.70f, cy + sin(secRad) * bowlR * 0.70f),
                strokeWidth = 1.4.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Center pivot pin
            drawCircle(color = Color(0xFF1A1410), radius = 4.2.dp.toPx(), center = Offset(cx, cy))
            drawCircle(color = MagicGoldLight, radius = 2.dp.toPx(), center = Offset(cx, cy))

            // Golden firefly burst when tapped!
            val cp = chimeBurst.value
            if (cp < 0.99f) {
                val fade = (1f - cp).coerceIn(0f, 1f)
                for (i in 0 until 10) {
                    val a = (i / 10f) * 2f * PI.toFloat() + cp * 0.8f
                    val dist = outerR * (0.95f + cp * 0.36f)
                    drawFourPointStar(
                        center = Offset(cx + cos(a) * dist, cy + sin(a) * dist),
                        radius = 5.dp.toPx() * fade,
                        color = if (i % 2 == 0) MagicGoldLight.copy(alpha = fade) else Color.White.copy(alpha = fade)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawClockHand(
    center: Offset,
    angleDeg: Float,
    length: Float,
    strokeWidth: Float,
    color: Color
) {
    val rad = angleDeg * (PI.toFloat() / 180f)
    val end = Offset(center.x + cos(rad) * length, center.y + sin(rad) * length)
    // Soft cast shadow onto the carved sunset bowl
    drawLine(
        color = Color(0x552E1202),
        start = Offset(center.x + 1.5.dp.toPx(), center.y + 2.dp.toPx()),
        end = Offset(end.x + 1.5.dp.toPx(), end.y + 2.dp.toPx()),
        strokeWidth = strokeWidth + 0.6.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = center,
        end = end,
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawFourPointStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val inner = radius * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path = path, color = color)
}
