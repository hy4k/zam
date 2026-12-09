package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ArFilterType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Audio-reactive, custom-drawn Canvas Funny AR Filter overlay rendered directly
 * atop each participant's live WebRTC video feed without interfering with Camera2.
 *
 * Reacts dynamically to [audioLevel] so talking & laughing makes googly eyes wiggle,
 * T-Rex jaws chomp, bunny ears bounce, and sparkles burst faster!
 */
@Composable
fun CallArFilterOverlay(
    filter: ArFilterType,
    audioLevel: Float,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    if (filter == ArFilterType.NONE) return

    val infinite = rememberInfiniteTransition(label = "ar_filter_anim")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ar_phase"
    )
    val bounce by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ar_bounce"
    )

    val motion = if (reducedMotion) 0f else 1f
    val voiceBoost = (audioLevel.coerceIn(0f, 1f) * 1.4f).coerceIn(0f, 1f)

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (filter) {
                ArFilterType.NONE -> Unit
                ArFilterType.GOOGLY_EYES -> drawGooglyEyesMask(phase * motion, bounce * motion, voiceBoost)
                ArFilterType.DINO_ROAR -> drawDinoRoarMask(phase * motion, bounce * motion, voiceBoost)
                ArFilterType.ASTRO_HELMET -> drawAstroHelmetMask(phase * motion, voiceBoost)
                ArFilterType.BUNNY_EARS -> drawBunnyEarsMask(bounce * motion, voiceBoost)
                ArFilterType.PIRATE_CAPTAIN -> drawPirateCaptainMask(phase * motion, bounce * motion, voiceBoost)
                ArFilterType.COOL_SHADES -> drawCoolShadesMask(phase * motion, bounce * motion, voiceBoost)
                ArFilterType.STAR_CROWN -> drawStarCrownMask(phase * motion, bounce * motion, voiceBoost)
                ArFilterType.RAINBOW_GLOW -> drawRainbowPrismAura(phase * motion, voiceBoost)
            }
        }

        // Playful comic badge for Dino Roar / Pirate / Space HUD
        val comicCallout = when (filter) {
            ArFilterType.DINO_ROAR -> if (voiceBoost > 0.25f) "ROAAAR!! 🦖" else "CHOMP! 🦖"
            ArFilterType.ASTRO_HELMET -> "O2 100% • ORBIT LIVE 🚀"
            ArFilterType.PIRATE_CAPTAIN -> "AHOY CAPTAIN! 🏴‍☠️"
            ArFilterType.COOL_SHADES -> "TOO COOL 😎"
            else -> null
        }
        if (comicCallout != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.Black.copy(alpha = 0.52f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = comicCallout,
                    color = Color(0xFFFFF59D),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawGooglyEyesMask(phase: Float, bounce: Float, voiceBoost: Float) {
    val cx = size.width * 0.5f
    val eyeY = size.height * 0.38f
    val eyeRadius = min(size.width, size.height) * (0.115f + voiceBoost * 0.018f)
    val eyeOffsetX = eyeRadius * 1.45f
    val wobbleAngle = phase * 2f * PI.toFloat() * (1f + voiceBoost * 1.2f)

    listOf(-1f, 1f).forEach { side ->
        val ex = cx + side * eyeOffsetX
        val ey = eyeY + bounce * 4.dp.toPx() * side
        // Soft drop shadow
        drawCircle(
            color = Color.Black.copy(alpha = 0.28f),
            radius = eyeRadius * 1.08f,
            center = Offset(ex, ey + 4.dp.toPx())
        )
        // Glossy white sclera
        drawCircle(color = Color.White, radius = eyeRadius, center = Offset(ex, ey))
        drawCircle(
            color = Color(0xFF1F2937),
            radius = eyeRadius,
            center = Offset(ex, ey),
            style = Stroke(width = 3.5.dp.toPx())
        )
        // Googly rolling pupil (opposite spin per eye for maximum silliness!)
        val pupilOrbit = eyeRadius * 0.36f
        val px = ex + cos(wobbleAngle * side) * pupilOrbit
        val py = ey + sin(wobbleAngle * side * 1.3f) * pupilOrbit
        drawCircle(color = Color(0xFF0F172A), radius = eyeRadius * 0.46f, center = Offset(px, py))
        // Cartoon specular glint
        drawCircle(
            color = Color.White,
            radius = eyeRadius * 0.16f,
            center = Offset(px - eyeRadius * 0.14f, py - eyeRadius * 0.14f)
        )
    }

    // Silly curly handlebar mustache beneath the eyes
    val stacheY = eyeY + eyeRadius * 2.05f + voiceBoost * 6.dp.toPx()
    val stacheW = eyeRadius * 2.5f
    val stacheH = eyeRadius * 0.72f
    val stachePath = Path().apply {
        moveTo(cx, stacheY - stacheH * 0.15f)
        cubicTo(
            cx - stacheW * 0.35f, stacheY - stacheH * 0.9f,
            cx - stacheW * 0.95f, stacheY + stacheH * 0.8f,
            cx - stacheW, stacheY - stacheH * 0.25f
        )
        cubicTo(
            cx - stacheW * 0.85f, stacheY + stacheH * 1.15f,
            cx - stacheW * 0.25f, stacheY + stacheH * 0.55f,
            cx, stacheY + stacheH * 0.22f
        )
        cubicTo(
            cx + stacheW * 0.25f, stacheY + stacheH * 0.55f,
            cx + stacheW * 0.85f, stacheY + stacheH * 1.15f,
            cx + stacheW, stacheY - stacheH * 0.25f
        )
        cubicTo(
            cx + stacheW * 0.95f, stacheY + stacheH * 0.8f,
            cx + stacheW * 0.35f, stacheY - stacheH * 0.9f,
            cx, stacheY - stacheH * 0.15f
        )
        close()
    }
    drawPath(stachePath, color = Color(0xFF4A2511))
    drawPath(stachePath, color = Color(0xFF291206), style = Stroke(width = 2.5.dp.toPx(), join = StrokeJoin.Round))
}

private fun DrawScope.drawDinoRoarMask(phase: Float, bounce: Float, voiceBoost: Float) {
    val w = size.width
    val h = size.height
    val chompOffset = (bounce * 0.5f + 0.5f) * 8.dp.toPx() + voiceBoost * 16.dp.toPx()
    val dinoGreen = Color(0xFF22C55E)
    val dinoDark = Color(0xFF14532D)

    // Upper Dino Jaw arch with bumpy scales
    val topJawHeight = h * 0.16f + chompOffset * 0.35f
    val topJaw = Path().apply {
        moveTo(0f, 0f)
        lineTo(w, 0f)
        lineTo(w, topJawHeight)
        quadraticTo(w * 0.5f, topJawHeight * 0.58f, 0f, topJawHeight)
        close()
    }
    drawPath(topJaw, color = dinoGreen.copy(alpha = 0.92f))
    drawPath(topJaw, color = dinoDark, style = Stroke(width = 3.dp.toPx()))

    // Upper Sharp Cartoon Teeth
    val teethCount = 7
    val toothW = w / teethCount
    for (i in 0 until teethCount) {
        val x0 = i * toothW + toothW * 0.12f
        val xm = i * toothW + toothW * 0.5f
        val x1 = (i + 1) * toothW - toothW * 0.12f
        val baseY = topJawHeight * (0.76f + 0.22f * kotlin.math.abs((i - 3) / 3f))
        val tipY = baseY + h * 0.075f + chompOffset * 0.25f
        val tooth = Path().apply {
            moveTo(x0, baseY)
            lineTo(xm, tipY)
            lineTo(x1, baseY)
            close()
        }
        drawPath(tooth, color = Color(0xFFFFFBEB))
        drawPath(tooth, color = dinoDark, style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round))
    }

    // Cute Dino Nostrils & Spikes along top corners
    drawCircle(dinoDark, radius = 5.dp.toPx(), center = Offset(w * 0.38f, topJawHeight * 0.38f))
    drawCircle(dinoDark, radius = 5.dp.toPx(), center = Offset(w * 0.62f, topJawHeight * 0.38f))

    // Lower Dino Jaw + Teeth rising from bottom
    val bottomJawTop = h - (h * 0.12f + chompOffset * 0.3f)
    val botJaw = Path().apply {
        moveTo(0f, h)
        lineTo(w, h)
        lineTo(w, bottomJawTop)
        quadraticTo(w * 0.5f, bottomJawTop + h * 0.05f, 0f, bottomJawTop)
        close()
    }
    drawPath(botJaw, color = dinoGreen.copy(alpha = 0.88f))
    for (i in 0 until teethCount - 1) {
        val x0 = (i + 0.5f) * toothW + toothW * 0.14f
        val xm = (i + 1f) * toothW
        val x1 = (i + 1.5f) * toothW - toothW * 0.14f
        val baseY = bottomJawTop + h * 0.025f
        val tipY = baseY - h * 0.058f - chompOffset * 0.2f
        val tooth = Path().apply {
            moveTo(x0, baseY)
            lineTo(xm, tipY)
            lineTo(x1, baseY)
            close()
        }
        drawPath(tooth, color = Color(0xFFFFFBEB))
        drawPath(tooth, color = dinoDark, style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round))
    }

    // Playful yellow comic burst sparks when roaring
    val sparkAngle = phase * 2f * PI.toFloat()
    drawCallArSparkleStar(
        center = Offset(w * 0.14f, h * 0.45f + sin(sparkAngle) * 8.dp.toPx()),
        radius = 10.dp.toPx() * (1f + voiceBoost * 0.5f),
        color = Color(0xFFFACC15)
    )
    drawCallArSparkleStar(
        center = Offset(w * 0.86f, h * 0.42f + cos(sparkAngle) * 8.dp.toPx()),
        radius = 12.dp.toPx() * (1f + voiceBoost * 0.5f),
        color = Color(0xFFF97316)
    )
}

private fun DrawScope.drawAstroHelmetMask(phase: Float, voiceBoost: Float) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.47f
    val rx = w * 0.43f
    val ry = h * 0.40f

    // Translucent cyan glass visor tint around perimeter
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Transparent,
                Color(0x2238BDF8),
                Color(0x770EA5E9)
            ),
            center = Offset(cx, cy),
            radius = min(w, h) * 0.58f
        ),
        topLeft = Offset(cx - rx, cy - ry),
        size = Size(rx * 2f, ry * 2f)
    )
    // Heavy padded white space helmet ring
    drawOval(
        color = Color(0xFFE2E8F0),
        topLeft = Offset(cx - rx, cy - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = 12.dp.toPx())
    )
    drawOval(
        color = Color(0xFF38BDF8),
        topLeft = Offset(cx - rx + 6.dp.toPx(), cy - ry + 6.dp.toPx()),
        size = Size(rx * 2f - 12.dp.toPx(), ry * 2f - 12.dp.toPx()),
        style = Stroke(width = 2.5.dp.toPx())
    )

    // Sweeping specular visor reflection arc
    drawArc(
        color = Color.White.copy(alpha = 0.42f),
        startAngle = 205f,
        sweepAngle = 58f,
        useCenter = false,
        topLeft = Offset(cx - rx * 0.84f, cy - ry * 0.84f),
        size = Size(rx * 1.68f, ry * 1.68f),
        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
    )

    // Orbiting miniature ringed planet & twinkling stars
    val orbitAngle = phase * 2f * PI.toFloat()
    val px = cx + cos(orbitAngle) * rx * 0.96f
    val py = cy + sin(orbitAngle) * ry * 0.86f
    drawCircle(color = Color(0xFFF59E0B), radius = 9.dp.toPx(), center = Offset(px, py))
    drawOval(
        color = Color(0xFFFDE68A),
        topLeft = Offset(px - 15.dp.toPx(), py - 4.dp.toPx()),
        size = Size(30.dp.toPx(), 8.dp.toPx()),
        style = Stroke(width = 2.dp.toPx())
    )

    // HUD radar pulse dots
    val radarAlpha = 0.5f + 0.5f * sin(orbitAngle * 2f)
    drawCircle(
        color = Color(0xFF34D399).copy(alpha = (radarAlpha + voiceBoost * 0.4f).coerceIn(0f, 1f)),
        radius = 5.dp.toPx(),
        center = Offset(w * 0.86f, h * 0.16f)
    )
}

private fun DrawScope.drawBunnyEarsMask(bounce: Float, voiceBoost: Float) {
    val cx = size.width * 0.5f
    val earBaseY = size.height * 0.24f
    val earW = min(size.width, size.height) * 0.16f
    val earH = size.height * 0.28f
    val earTilt = 14f + bounce * 6f + voiceBoost * 10f

    // Left & Right Plush Bunny Ears
    listOf(-1f, 1f).forEach { side ->
        val pivot = Offset(cx + side * earW * 0.95f, earBaseY)
        rotate(degrees = side * earTilt, pivot = pivot) {
            drawOval(
                color = Color(0xFFFFF8FA),
                topLeft = Offset(pivot.x - earW * 0.5f, pivot.y - earH),
                size = Size(earW, earH)
            )
            drawOval(
                color = Color(0xFFE5A4B4),
                topLeft = Offset(pivot.x - earW * 0.5f, pivot.y - earH),
                size = Size(earW, earH),
                style = Stroke(width = 3.dp.toPx())
            )
            drawOval(
                color = Color(0xFFFFB6C9),
                topLeft = Offset(pivot.x - earW * 0.28f, pivot.y - earH * 0.82f),
                size = Size(earW * 0.56f, earH * 0.68f)
            )
        }
    }

    // Rosy glowing cheeks
    val cheekY = size.height * 0.55f
    val cheekR = min(size.width, size.height) * 0.085f
    listOf(-1f, 1f).forEach { side ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x88FF7CA8), Color.Transparent),
                center = Offset(cx + side * cheekR * 2.5f, cheekY),
                radius = cheekR * 1.4f
            ),
            radius = cheekR * 1.4f,
            center = Offset(cx + side * cheekR * 2.5f, cheekY)
        )
    }

    // Cute twitching pink bunny nose + 3 whiskers per side
    val noseY = size.height * 0.52f + bounce * 2.dp.toPx()
    val noseW = min(size.width, size.height) * 0.085f
    drawOval(
        color = Color(0xFFFF6B9D),
        topLeft = Offset(cx - noseW * 0.5f, noseY - noseW * 0.34f),
        size = Size(noseW, noseW * 0.68f)
    )
    val whiskerLen = min(size.width, size.height) * 0.20f
    listOf(-1f, 1f).forEach { side ->
        listOf(-0.22f, 0f, 0.22f).forEach { slope ->
            val startX = cx + side * noseW * 0.7f
            val endX = startX + side * whiskerLen
            drawLine(
                color = Color.White.copy(alpha = 0.88f),
                start = Offset(startX, noseY + slope * 14.dp.toPx()),
                end = Offset(endX, noseY + slope * (34.dp.toPx() + bounce * 4.dp.toPx())),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawPirateCaptainMask(phase: Float, bounce: Float, voiceBoost: Float) {
    val cx = size.width * 0.5f
    val hatBottomY = size.height * 0.24f + bounce * 3.dp.toPx()
    val hatW = size.width * 0.68f
    val hatH = size.height * 0.21f

    // Classic Pirate Tricorn Hat
    val hatPath = Path().apply {
        moveTo(cx - hatW * 0.5f, hatBottomY)
        quadraticTo(cx - hatW * 0.42f, hatBottomY - hatH * 1.05f, cx, hatBottomY - hatH * 0.92f)
        quadraticTo(cx + hatW * 0.42f, hatBottomY - hatH * 1.05f, cx + hatW * 0.5f, hatBottomY)
        quadraticTo(cx, hatBottomY + hatH * 0.18f, cx - hatW * 0.5f, hatBottomY)
        close()
    }
    drawPath(hatPath, color = Color(0xFF1E1B24))
    drawPath(hatPath, color = Color(0xFFF59E0B), style = Stroke(width = 3.5.dp.toPx(), join = StrokeJoin.Round))

    // Cute white skull emblem on hat
    val skullCenter = Offset(cx, hatBottomY - hatH * 0.44f)
    val sr = min(size.width, size.height) * 0.048f
    drawLine(Color.White, Offset(skullCenter.x - sr * 1.5f, skullCenter.y - sr * 0.9f), Offset(skullCenter.x + sr * 1.5f, skullCenter.y + sr * 0.9f), 3.dp.toPx(), StrokeCap.Round)
    drawLine(Color.White, Offset(skullCenter.x + sr * 1.5f, skullCenter.y - sr * 0.9f), Offset(skullCenter.x - sr * 1.5f, skullCenter.y + sr * 0.9f), 3.dp.toPx(), StrokeCap.Round)
    drawCircle(Color.White, radius = sr, center = skullCenter)
    drawCircle(Color(0xFF1E1B24), radius = sr * 0.24f, center = Offset(skullCenter.x - sr * 0.36f, skullCenter.y))
    drawCircle(Color(0xFF1E1B24), radius = sr * 0.24f, center = Offset(skullCenter.x + sr * 0.36f, skullCenter.y))

    // Pirate Eye Patch strap + glossy patch on right eye
    val eyeY = size.height * 0.40f
    val patchR = min(size.width, size.height) * 0.09f
    val patchCenter = Offset(cx + patchR * 1.4f, eyeY)
    drawLine(
        color = Color(0xFF18181B),
        start = Offset(cx - hatW * 0.42f, hatBottomY + 4.dp.toPx()),
        end = Offset(cx + hatW * 0.42f, eyeY + patchR * 0.6f),
        strokeWidth = 4.dp.toPx()
    )
    drawCircle(Color(0xFF111116), radius = patchR, center = patchCenter)
    drawCircle(Color(0xFFF59E0B), radius = patchR, center = patchCenter, style = Stroke(width = 2.dp.toPx()))

    // Sparkling treasure glint
    val glint = 0.6f + 0.4f * sin(phase * 2f * PI.toFloat())
    drawCallArSparkleStar(
        center = Offset(cx + hatW * 0.38f, hatBottomY - hatH * 0.4f),
        radius = (9.dp.toPx() + voiceBoost * 5.dp.toPx()) * glint,
        color = Color(0xFFFDE047)
    )
}

private fun DrawScope.drawCoolShadesMask(phase: Float, bounce: Float, voiceBoost: Float) {
    val cx = size.width * 0.5f
    val eyeY = size.height * 0.41f + bounce * 2.5.dp.toPx()
    val lensW = size.width * 0.27f
    val lensH = min(size.width, size.height) * 0.135f
    val gap = size.width * 0.045f

    // Top bridge & temples
    drawLine(
        color = Color(0xFF0F172A),
        start = Offset(cx - lensW - gap * 0.5f - 18.dp.toPx(), eyeY - lensH * 0.25f),
        end = Offset(cx + lensW + gap * 0.5f + 18.dp.toPx(), eyeY - lensH * 0.25f),
        strokeWidth = 6.dp.toPx(),
        cap = StrokeCap.Round
    )

    val shineProgress = (phase * 1.6f) % 1f
    listOf(-1f, 1f).forEach { side ->
        val left = if (side < 0f) cx - gap * 0.5f - lensW else cx + gap * 0.5f
        val top = eyeY - lensH * 0.5f
        drawRoundRect(
            color = Color(0xFF090D16),
            topLeft = Offset(left, top),
            size = Size(lensW, lensH),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
        )
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFF43F5E))),
            topLeft = Offset(left, top),
            size = Size(lensW, lensH),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
            style = Stroke(width = 3.dp.toPx())
        )
        // Animated retro Deal-With-It white diagonal pixel glare
        val glareX = left + lensW * (0.15f + shineProgress * 0.65f)
        drawLine(
            color = Color.White.copy(alpha = 0.85f),
            start = Offset(glareX, top + 5.dp.toPx()),
            end = Offset(glareX - 10.dp.toPx(), top + lensH - 5.dp.toPx()),
            strokeWidth = 5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // Starburst glint off the right corner of the shades
    drawCallArSparkleStar(
        center = Offset(cx + gap * 0.5f + lensW, eyeY - lensH * 0.45f),
        radius = 12.dp.toPx() * (0.85f + voiceBoost * 0.55f),
        color = Color(0xFFFEF08A)
    )
}

private fun DrawScope.drawStarCrownMask(phase: Float, bounce: Float, voiceBoost: Float) {
    val cx = size.width * 0.5f
    val baseY = size.height * 0.24f + bounce * 4.dp.toPx()
    val crownW = size.width * 0.46f
    val crownH = size.height * 0.15f

    val crownPath = Path().apply {
        moveTo(cx - crownW * 0.5f, baseY)
        lineTo(cx - crownW * 0.56f, baseY - crownH * 0.85f)
        lineTo(cx - crownW * 0.22f, baseY - crownH * 0.42f)
        lineTo(cx, baseY - crownH * 1.15f)
        lineTo(cx + crownW * 0.22f, baseY - crownH * 0.42f)
        lineTo(cx + crownW * 0.56f, baseY - crownH * 0.85f)
        lineTo(cx + crownW * 0.5f, baseY)
        close()
    }
    drawPath(
        path = crownPath,
        brush = Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFFD97706)))
    )
    drawPath(crownPath, color = Color(0xFF78350F), style = Stroke(width = 2.5.dp.toPx(), join = StrokeJoin.Round))

    // Sparkling crown jewels
    val gemY = baseY - crownH * 0.24f
    drawCircle(Color(0xFFEF4444), radius = 6.dp.toPx(), center = Offset(cx, gemY))
    drawCircle(Color(0xFF38BDF8), radius = 5.dp.toPx(), center = Offset(cx - crownW * 0.26f, gemY))
    drawCircle(Color(0xFF34D399), radius = 5.dp.toPx(), center = Offset(cx + crownW * 0.26f, gemY))

    // Orbiting royal sparkles
    for (i in 0 until 5) {
        val a = phase * 2f * PI.toFloat() + i * (2f * PI.toFloat() / 5f)
        val sx = cx + cos(a) * crownW * 0.72f
        val sy = baseY - crownH * 0.65f + sin(a) * crownH * 0.42f
        drawCallArSparkleStar(
            center = Offset(sx, sy),
            radius = (6.dp.toPx() + voiceBoost * 4.dp.toPx()),
            color = if (i % 2 == 0) Color(0xFFFFF59D) else Color(0xFFFDA4AF)
        )
    }
}

private fun DrawScope.drawRainbowPrismAura(phase: Float, voiceBoost: Float) {
    val w = size.width
    val h = size.height
    val colors = listOf(
        Color(0xFFFF4D6D),
        Color(0xFFFFB703),
        Color(0xFF34D399),
        Color(0xFF38BDF8),
        Color(0xFFA855F7),
        Color(0xFFFF4D6D)
    )
    val shift = (phase * colors.size).toInt()
    val rotated = colors.drop(shift % colors.size) + colors.take(shift % colors.size)

    // Shimmering rainbow frame glow
    drawRoundRect(
        brush = Brush.sweepGradient(rotated),
        topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
        size = Size(w - 8.dp.toPx(), h - 8.dp.toPx()),
        cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
        style = Stroke(width = (8.dp.toPx() + voiceBoost * 6.dp.toPx()))
    )

    // Floating iridescent bubbles rising along edges
    for (i in 0 until 8) {
        val t = (phase + i * 0.13f) % 1f
        val x = if (i % 2 == 0) w * (0.08f + (i % 3) * 0.06f) else w * (0.92f - (i % 3) * 0.06f)
        val y = h * (1.05f - t * 1.15f)
        val r = (8f + (i % 4) * 4f).dp.toPx()
        drawCircle(
            color = rotated[i % rotated.size].copy(alpha = 0.28f),
            radius = r,
            center = Offset(x, y)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.65f),
            radius = r,
            center = Offset(x, y),
            style = Stroke(width = 1.6.dp.toPx())
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = r * 0.22f,
            center = Offset(x - r * 0.3f, y - r * 0.3f)
        )
    }
}

internal fun DrawScope.drawCallArSparkleStar(center: Offset, radius: Float, color: Color) {
    val inner = radius * 0.32f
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
    drawPath(path, color = color)
}
