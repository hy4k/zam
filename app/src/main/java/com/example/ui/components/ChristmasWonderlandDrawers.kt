package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.XmasAuroraEmerald
import com.example.ui.theme.XmasAuroraTeal
import com.example.ui.theme.XmasAuroraViolet
import com.example.ui.theme.XmasCabinWood
import com.example.ui.theme.XmasCabinWoodDark
import com.example.ui.theme.XmasCranberry
import com.example.ui.theme.XmasCranberryDeep
import com.example.ui.theme.XmasCranberryLight
import com.example.ui.theme.XmasFrostBlue
import com.example.ui.theme.XmasGoldGlow
import com.example.ui.theme.XmasGoldWarm
import com.example.ui.theme.XmasNightHorizon
import com.example.ui.theme.XmasNightMid
import com.example.ui.theme.XmasNightTop
import com.example.ui.theme.XmasPineBright
import com.example.ui.theme.XmasPineDeep
import com.example.ui.theme.XmasPineFrost
import com.example.ui.theme.XmasPineMid
import com.example.ui.theme.XmasSnowMid
import com.example.ui.theme.XmasSnowShadow
import com.example.ui.theme.XmasSnowWhite
import com.example.ui.theme.XmasWarmHearth
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal val ChristmasFireworkPalettes: List<List<Color>> = listOf(
    listOf(XmasGoldGlow, XmasCranberryLight, XmasSnowWhite),
    listOf(XmasFrostBlue, XmasAuroraTeal, XmasSnowWhite),
    listOf(XmasCranberry, XmasGoldGlow, XmasAuroraEmerald),
    listOf(XmasWarmHearth, XmasGoldGlow, XmasFrostBlue),
    listOf(XmasAuroraEmerald, XmasGoldGlow, XmasSnowWhite),
    listOf(XmasAuroraViolet, XmasFrostBlue, XmasGoldGlow)
)

internal fun DrawScope.drawChristmasNightSky(ambientPhase: Float) {
    // Rich deep Christmas twilight gradient
    drawRect(
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to XmasNightTop,
                0.42f to XmasNightMid,
                0.76f to XmasNightHorizon,
                1.0f to XmasPineDeep
            )
        )
    )

    // Subtle warm festive horizon glow behind the tree and cottage
    val horizonPulse = 0.22f + 0.06f * sin(ambientPhase)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                XmasWarmHearth.copy(alpha = horizonPulse),
                XmasGoldWarm.copy(alpha = horizonPulse * 0.4f),
                Color.Transparent
            ),
            center = Offset(size.width * 0.52f, size.height * 0.62f),
            radius = size.width * 0.65f
        ),
        radius = size.width * 0.65f,
        center = Offset(size.width * 0.52f, size.height * 0.62f)
    )
}

internal fun DrawScope.drawNorthernAurora(ambientPhase: Float, reducedMotion: Boolean) {
    val shift = if (reducedMotion) 0f else ambientPhase
    val ribbonHeight = size.height * 0.16f

    // Ribbon 1 — Emerald-Teal Borealis Curtain
    val path1 = Path().apply {
        moveTo(-20f, size.height * 0.24f)
        val steps = 16
        for (i in 0..steps) {
            val t = i / steps.toFloat()
            val x = -20f + (size.width + 40f) * t
            val y = size.height * 0.19f +
                sin(t * PI.toFloat() * 2.2f + shift) * (size.height * 0.032f) +
                cos(t * PI.toFloat() * 1.1f - shift * 0.6f) * (size.height * 0.018f)
            lineTo(x, y)
        }
        for (i in steps downTo 0) {
            val t = i / steps.toFloat()
            val x = -20f + (size.width + 40f) * t
            val y = size.height * 0.19f + ribbonHeight +
                sin(t * PI.toFloat() * 2.2f + shift + 0.8f) * (size.height * 0.025f)
            lineTo(x, y)
        }
        close()
    }
    drawPath(
        path = path1,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                XmasAuroraTeal.copy(alpha = 0.18f),
                XmasAuroraEmerald.copy(alpha = 0.12f),
                Color.Transparent
            ),
            startY = size.height * 0.10f,
            endY = size.height * 0.38f
        )
    )

    // Ribbon 2 — Soft Violet-Ice Upper Shimmer
    val path2 = Path().apply {
        moveTo(-20f, size.height * 0.15f)
        val steps = 14
        for (i in 0..steps) {
            val t = i / steps.toFloat()
            val x = -20f + (size.width + 40f) * t
            val y = size.height * 0.13f +
                sin(t * PI.toFloat() * 1.8f - shift * 0.85f) * (size.height * 0.024f)
            lineTo(x, y)
        }
        for (i in steps downTo 0) {
            val t = i / steps.toFloat()
            val x = -20f + (size.width + 40f) * t
            val y = size.height * 0.25f +
                cos(t * PI.toFloat() * 1.5f + shift * 0.5f) * (size.height * 0.02f)
            lineTo(x, y)
        }
        close()
    }
    drawPath(
        path = path2,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                XmasAuroraViolet.copy(alpha = 0.14f),
                XmasFrostBlue.copy(alpha = 0.10f),
                Color.Transparent
            ),
            startY = size.height * 0.06f,
            endY = size.height * 0.30f
        )
    )
}

internal fun DrawScope.drawWinterMoonAndStars(ambientPhase: Float) {
    // Twinkling multi-depth starfield
    for (i in 0 until 34) {
        val sx = size.width * (((i * 37 + 11) % 94 + 3) / 100f)
        val sy = size.height * (((i * 23 + 7) % 44 + 4) / 100f)
        val twinkle = 0.35f + 0.65f * ((sin(ambientPhase * 1.4f + i * 1.37f) + 1f) * 0.5f)
        val starColor = when (i % 5) {
            0 -> XmasGoldGlow
            1 -> XmasFrostBlue
            else -> XmasSnowWhite
        }
        val radius = 1.4f + (i % 3) * 1.1f
        drawCircle(
            color = starColor.copy(alpha = twinkle * 0.92f),
            radius = radius,
            center = Offset(sx, sy)
        )
        // Cross-sparkle rays on the brightest stars
        if (i % 5 == 0) {
            val ray = (4.5f + twinkle * 5.5f)
            drawLine(
                color = starColor.copy(alpha = twinkle * 0.72f),
                start = Offset(sx - ray, sy),
                end = Offset(sx + ray, sy),
                strokeWidth = 1.3f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = starColor.copy(alpha = twinkle * 0.72f),
                start = Offset(sx, sy - ray),
                end = Offset(sx, sy + ray),
                strokeWidth = 1.3f,
                cap = StrokeCap.Round
            )
        }
    }

    // Glowing Winter Moon in upper-right sky
    val moonCenter = Offset(size.width * 0.82f, size.height * 0.16f)
    val moonRadius = (size.minDimension * 0.072f).coerceIn(18f, 36f)
    val haloPulse = 1f + 0.08f * sin(ambientPhase)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                XmasGoldGlow.copy(alpha = 0.34f),
                XmasFrostBlue.copy(alpha = 0.14f),
                Color.Transparent
            ),
            center = moonCenter,
            radius = moonRadius * 3.2f * haloPulse
        ),
        radius = moonRadius * 3.2f * haloPulse,
        center = moonCenter
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(XmasSnowWhite, XmasGoldGlow),
            center = Offset(moonCenter.x - moonRadius * 0.25f, moonCenter.y - moonRadius * 0.2f),
            radius = moonRadius * 1.25f
        ),
        radius = moonRadius,
        center = moonCenter
    )
    // Soft moon craters for gentle storybook depth
    drawCircle(
        color = XmasGoldWarm.copy(alpha = 0.18f),
        radius = moonRadius * 0.22f,
        center = Offset(moonCenter.x + moonRadius * 0.25f, moonCenter.y + moonRadius * 0.18f)
    )
    drawCircle(
        color = XmasGoldWarm.copy(alpha = 0.14f),
        radius = moonRadius * 0.15f,
        center = Offset(moonCenter.x - moonRadius * 0.22f, moonCenter.y + moonRadius * 0.3f)
    )
}

internal fun DrawScope.drawSantaSleighFlyover(sleighProgress: Float, ambientPhase: Float) {
    if (sleighProgress !in -0.18f..1.18f) return

    val cx = size.width * sleighProgress
    val cy = size.height * (0.23f - sin(sleighProgress.coerceIn(0f, 1f) * PI.toFloat()) * 0.09f)

    // Sparkling golden stardust ribbon trailing behind Santa's sleigh
    for (i in 1..14) {
        val t = i / 14f
        val tx = cx - i * 11f
        val ty = cy + 6f + sin(ambientPhase * 2f + i * 0.7f) * 5f + t * 10f
        val alpha = ((1f - t) * 0.85f).coerceIn(0f, 1f)
        drawCircle(
            color = if (i % 2 == 0) XmasGoldGlow.copy(alpha = alpha) else XmasSnowWhite.copy(alpha = alpha * 0.9f),
            radius = (3.4f * (1f - t * 0.65f)).coerceAtLeast(1f),
            center = Offset(tx, ty)
        )
    }

    // Sleigh silhouette & golden runner
    val sleighPath = Path().apply {
        moveTo(cx - 22f, cy + 4f)
        lineTo(cx - 18f, cy - 8f)
        lineTo(cx - 4f, cy - 6f)
        lineTo(cx + 8f, cy - 3f)
        lineTo(cx + 12f, cy + 4f)
        close()
    }
    drawPath(sleighPath, color = XmasCranberryDeep)
    // Gift sack & Santa hat silhouette
    drawCircle(color = XmasGoldWarm, radius = 6f, center = Offset(cx - 11f, cy - 9f))
    drawCircle(color = XmasCranberry, radius = 4.5f, center = Offset(cx - 1f, cy - 11f))
    drawCircle(color = XmasSnowWhite, radius = 2f, center = Offset(cx - 4f, cy - 14f))

    // Golden sleigh runner
    drawLine(
        color = XmasGoldGlow,
        start = Offset(cx - 24f, cy + 7f),
        end = Offset(cx + 14f, cy + 7f),
        strokeWidth = 2.4f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = XmasGoldGlow,
        start = Offset(cx + 14f, cy + 7f),
        end = Offset(cx + 19f, cy + 2f),
        strokeWidth = 2.2f,
        cap = StrokeCap.Round
    )

    // Reins connecting sleigh to 2 leaping reindeer
    drawLine(
        color = XmasGoldGlow.copy(alpha = 0.65f),
        start = Offset(cx + 10f, cy - 1f),
        end = Offset(cx + 46f, cy - 7f),
        strokeWidth = 1.2f
    )

    // Two leaping reindeer silhouettes (lead reindeer = Rudolph!)
    listOf(28f to -4f, 46f to -8f).forEachIndexed { idx, (dx, dy) ->
        val gallop = sin(ambientPhase * 4.5f + idx * 1.4f) * 2.5f
        val rx = cx + dx
        val ry = cy + dy + gallop
        // Reindeer body
        drawRoundRect(
            color = XmasCabinWoodDark,
            topLeft = Offset(rx - 7f, ry - 3f),
            size = Size(13f, 6f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        // Neck & head
        drawCircle(color = XmasCabinWoodDark, radius = 3.2f, center = Offset(rx + 6.5f, ry - 4.5f))
        // Tiny golden antlers
        drawLine(XmasGoldGlow.copy(alpha = 0.7f), Offset(rx + 6f, ry - 7f), Offset(rx + 4f, ry - 11f), strokeWidth = 1.1f)
        drawLine(XmasGoldGlow.copy(alpha = 0.7f), Offset(rx + 7f, ry - 7f), Offset(rx + 9f, ry - 11f), strokeWidth = 1.1f)
        // Rudolph's glowing red nose on the lead reindeer!
        if (idx == 1) {
            drawCircle(
                color = XmasCranberryLight.copy(alpha = 0.5f),
                radius = 5.5f,
                center = Offset(rx + 10.5f, ry - 4.5f)
            )
            drawCircle(
                color = XmasCranberryLight,
                radius = 2.2f,
                center = Offset(rx + 10.5f, ry - 4.5f)
            )
        }
    }
}

internal fun DrawScope.drawSnowyMountainsAndForest(ambientPhase: Float) {
    val w = size.width
    val h = size.height

    // Far misty alpine peaks
    val farPeaks = Path().apply {
        moveTo(0f, h * 0.62f)
        lineTo(w * 0.16f, h * 0.44f)
        lineTo(w * 0.34f, h * 0.56f)
        lineTo(w * 0.54f, h * 0.41f)
        lineTo(w * 0.76f, h * 0.53f)
        lineTo(w * 0.92f, h * 0.43f)
        lineTo(w, h * 0.52f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(
        path = farPeaks,
        brush = Brush.verticalGradient(
            colors = listOf(
                XmasFrostBlue.copy(alpha = 0.28f),
                XmasNightHorizon.copy(alpha = 0.92f)
            ),
            startY = h * 0.40f,
            endY = h * 0.70f
        )
    )

    // Mid rolling snow hill
    val midHill = Path().apply {
        moveTo(0f, h * 0.60f)
        quadraticTo(w * 0.26f, h * 0.51f, w * 0.55f, h * 0.59f)
        quadraticTo(w * 0.80f, h * 0.65f, w, h * 0.56f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(
        path = midHill,
        brush = Brush.verticalGradient(
            colors = listOf(XmasSnowMid, XmasSnowShadow),
            startY = h * 0.52f,
            endY = h * 0.84f
        )
    )

    // Background silhouetted frosted evergreen pine trees along the snow ridge
    val backTrees = listOf(
        Triple(0.06f, 0.58f, 0.82f),
        Triple(0.13f, 0.55f, 0.70f),
        Triple(0.41f, 0.56f, 0.76f),
        Triple(0.47f, 0.58f, 0.64f),
        Triple(0.84f, 0.58f, 0.88f),
        Triple(0.93f, 0.56f, 0.96f)
    )
    backTrees.forEach { (nx, ny, scale) ->
        drawFrostedPineTree(
            baseCenter = Offset(w * nx, h * ny),
            treeHeight = h * 0.14f * scale,
            treeWidth = w * 0.10f * scale,
            bodyColor = XmasPineDeep,
            highlightColor = XmasPineMid
        )
    }

    // Subtle shimmer on distant ridge snow
    val snowGlint = 0.35f + 0.35f * sin(ambientPhase * 1.5f)
    drawCircle(XmasSnowWhite.copy(alpha = snowGlint), radius = 2.4f, center = Offset(w * 0.16f, h * 0.45f))
    drawCircle(XmasSnowWhite.copy(alpha = snowGlint), radius = 2.6f, center = Offset(w * 0.54f, h * 0.42f))
}

private fun DrawScope.drawFrostedPineTree(
    baseCenter: Offset,
    treeHeight: Float,
    treeWidth: Float,
    bodyColor: Color,
    highlightColor: Color
) {
    // 3 stacked pine triangles + frost caps
    for (tier in 0 until 3) {
        val tierFraction = tier / 3f
        val yBottom = baseCenter.y - tierFraction * treeHeight * 0.68f
        val yTop = yBottom - treeHeight * (0.48f - tier * 0.06f)
        val halfW = treeWidth * 0.5f * (1f - tier * 0.22f)

        val bough = Path().apply {
            moveTo(baseCenter.x, yTop)
            lineTo(baseCenter.x - halfW, yBottom)
            lineTo(baseCenter.x + halfW, yBottom)
            close()
        }
        drawPath(
            path = bough,
            brush = Brush.verticalGradient(
                colors = listOf(highlightColor, bodyColor),
                startY = yTop,
                endY = yBottom
            )
        )
        // Soft snow cap on tip
        val snowCap = Path().apply {
            moveTo(baseCenter.x, yTop)
            lineTo(baseCenter.x - halfW * 0.42f, yTop + (yBottom - yTop) * 0.36f)
            quadraticTo(
                baseCenter.x,
                yTop + (yBottom - yTop) * 0.44f,
                baseCenter.x + halfW * 0.42f,
                yTop + (yBottom - yTop) * 0.36f
            )
            close()
        }
        drawPath(snowCap, color = XmasSnowWhite.copy(alpha = 0.82f))
    }
}

internal fun DrawScope.drawCozyChristmasCabin(
    ambientPhase: Float,
    smokeProgress: Float,
    reducedMotion: Boolean
) {
    val cx = size.width * 0.25f
    val baseY = size.height * 0.66f
    val cabinW = (size.width * 0.25f).coerceIn(78f, 132f)
    val cabinH = cabinW * 0.64f
    val roofPeakY = baseY - cabinH - cabinW * 0.34f

    // Warm golden glow spilled onto the snow in front of the cottage
    val hearthFlicker = 0.30f + 0.09f * sin(ambientPhase * 3.2f)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                XmasWarmHearth.copy(alpha = hearthFlicker),
                XmasGoldWarm.copy(alpha = hearthFlicker * 0.35f),
                Color.Transparent
            ),
            center = Offset(cx, baseY + 6f),
            radius = cabinW * 0.95f
        ),
        topLeft = Offset(cx - cabinW * 0.95f, baseY - cabinH * 0.35f),
        size = Size(cabinW * 1.9f, cabinH * 0.85f)
    )

    // Chimney + curling warm smoke puffs
    val chimneyX = cx + cabinW * 0.24f
    val chimneyTopY = roofPeakY + cabinW * 0.06f
    drawRoundRect(
        color = XmasCranberryDeep,
        topLeft = Offset(chimneyX - 7f, chimneyTopY),
        size = Size(14f, cabinH * 0.48f),
        cornerRadius = CornerRadius(3f, 3f)
    )
    // Snow cap on chimney rim
    drawRoundRect(
        color = XmasSnowWhite,
        topLeft = Offset(chimneyX - 9f, chimneyTopY - 3f),
        size = Size(18f, 5.5f),
        cornerRadius = CornerRadius(3f, 3f)
    )

    // Animated rising chimney smoke puffs
    val puffCount = 5
    for (i in 0 until puffCount) {
        val t = if (reducedMotion) (i + 0.5f) / puffCount else ((smokeProgress + i / puffCount.toFloat()) % 1f)
        val px = chimneyX + sin(t * 5f + i) * 9f + t * 18f
        val py = chimneyTopY - 8f - t * (size.height * 0.14f)
        val alpha = ((1f - t) * 0.44f).coerceIn(0f, 0.44f)
        drawCircle(
            color = XmasSnowWhite.copy(alpha = alpha),
            radius = 5f + t * 13f,
            center = Offset(px, py)
        )
    }

    // Timber cabin body
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(XmasCabinWood, XmasCabinWoodDark),
            startY = baseY - cabinH,
            endY = baseY
        ),
        topLeft = Offset(cx - cabinW * 0.48f, baseY - cabinH),
        size = Size(cabinW * 0.96f, cabinH),
        cornerRadius = CornerRadius(8f, 8f)
    )

    // Pitched snowy roof triangle
    val roofPath = Path().apply {
        moveTo(cx, roofPeakY)
        lineTo(cx - cabinW * 0.62f, baseY - cabinH + 6f)
        lineTo(cx + cabinW * 0.62f, baseY - cabinH + 6f)
        close()
    }
    drawPath(roofPath, color = XmasCabinWoodDark)

    // Thick sculpted snow blanket draped on roof
    val snowRoof = Path().apply {
        moveTo(cx, roofPeakY - 3f)
        lineTo(cx - cabinW * 0.64f, baseY - cabinH + 4f)
        quadraticTo(cx - cabinW * 0.30f, baseY - cabinH + 11f, cx, baseY - cabinH + 4f)
        quadraticTo(cx + cabinW * 0.30f, baseY - cabinH + 11f, cx + cabinW * 0.64f, baseY - cabinH + 4f)
        close()
    }
    drawPath(
        path = snowRoof,
        brush = Brush.verticalGradient(
            colors = listOf(XmasSnowWhite, XmasSnowMid),
            startY = roofPeakY,
            endY = baseY - cabinH + 12f
        )
    )

    // Twinkling festive fairy bulbs strung along the cottage eaves
    val eaveColors = listOf(XmasGoldGlow, XmasCranberryLight, XmasAuroraEmerald, XmasFrostBlue)
    for (i in 0..6) {
        val frac = i / 6f
        val bx = (cx - cabinW * 0.52f) + cabinW * 1.04f * frac
        val by = baseY - cabinH + 9f + sin(frac * PI.toFloat()) * 4f
        val bulbAlpha = 0.62f + 0.38f * sin(ambientPhase * 2.4f + i * 1.1f)
        val col = eaveColors[i % eaveColors.size]
        drawCircle(col.copy(alpha = bulbAlpha * 0.45f), radius = 6f, center = Offset(bx, by))
        drawCircle(col.copy(alpha = bulbAlpha), radius = 2.6f, center = Offset(bx, by))
    }

    // Warm glowing cozy windows (left & right of door)
    val winSize = cabinW * 0.21f
    val winY = baseY - cabinH * 0.64f
    listOf(cx - cabinW * 0.27f, cx + cabinW * 0.27f).forEach { wx ->
        // Window outer warm halo
        drawCircle(
            color = XmasWarmHearth.copy(alpha = hearthFlicker * 0.85f),
            radius = winSize * 0.95f,
            center = Offset(wx, winY + winSize * 0.5f)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(XmasGoldGlow, XmasWarmHearth)),
            topLeft = Offset(wx - winSize * 0.5f, winY),
            size = Size(winSize, winSize),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Window wooden mullions
        drawLine(XmasCabinWoodDark, Offset(wx, winY), Offset(wx, winY + winSize), strokeWidth = 1.8f)
        drawLine(XmasCabinWoodDark, Offset(wx - winSize * 0.5f, winY + winSize * 0.5f), Offset(wx + winSize * 0.5f, winY + winSize * 0.5f), strokeWidth = 1.8f)
    }

    // Arched festive cabin door + miniature evergreen wreath with red bow
    val doorW = cabinW * 0.20f
    val doorH = cabinH * 0.48f
    drawRoundRect(
        color = XmasCranberryDeep,
        topLeft = Offset(cx - doorW * 0.5f, baseY - doorH),
        size = Size(doorW, doorH),
        cornerRadius = CornerRadius(doorW * 0.45f, doorW * 0.45f)
    )
    // Wreath on door
    drawCircle(
        color = XmasPineBright,
        radius = doorW * 0.30f,
        center = Offset(cx, baseY - doorH * 0.58f),
        style = Stroke(width = 3.2f)
    )
    drawCircle(
        color = XmasCranberryLight,
        radius = 2.6f,
        center = Offset(cx, baseY - doorH * 0.58f - doorW * 0.26f)
    )
}

internal fun DrawScope.drawHeroChristmasTree(ambientPhase: Float, reducedMotion: Boolean) {
    val cx = size.width * 0.67f
    val baseY = size.height * 0.68f
    val treeH = (size.height * 0.35f).coerceIn(130f, 240f)
    val maxHalfW = (size.width * 0.20f).coerceIn(58f, 108f)
    val topY = baseY - treeH

    // Magical golden snow glow beneath the illuminated tree
    val treeGlow = 0.28f + 0.08f * sin(ambientPhase * 1.8f)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                XmasGoldGlow.copy(alpha = treeGlow),
                XmasAuroraEmerald.copy(alpha = treeGlow * 0.35f),
                Color.Transparent
            ),
            center = Offset(cx, baseY + 4f),
            radius = maxHalfW * 1.45f
        ),
        topLeft = Offset(cx - maxHalfW * 1.45f, baseY - 26f),
        size = Size(maxHalfW * 2.9f, 56f)
    )

    // Sturdy tree trunk
    drawRoundRect(
        color = XmasCabinWoodDark,
        topLeft = Offset(cx - maxHalfW * 0.14f, baseY - 18f),
        size = Size(maxHalfW * 0.28f, 26f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // 5 sculpted lush pine tiers from bottom to top
    val tiers = 5
    for (tier in 0 until tiers) {
        val frac = tier / tiers.toFloat()
        val yBottom = baseY - 12f - frac * (treeH * 0.72f)
        val yTop = yBottom - treeH * (0.31f - tier * 0.024f)
        val halfW = maxHalfW * (1f - tier * 0.16f)

        val boughPath = Path().apply {
            moveTo(cx, yTop)
            quadraticTo(cx - halfW * 0.55f, yBottom - 10f, cx - halfW, yBottom)
            quadraticTo(cx - halfW * 0.45f, yBottom + 8f, cx, yBottom + 3f)
            quadraticTo(cx + halfW * 0.45f, yBottom + 8f, cx + halfW, yBottom)
            quadraticTo(cx + halfW * 0.55f, yBottom - 10f, cx, yTop)
            close()
        }
        drawPath(
            path = boughPath,
            brush = Brush.verticalGradient(
                colors = listOf(XmasPineBright, XmasPineMid, XmasPineDeep),
                startY = yTop,
                endY = yBottom + 8f
            )
        )

        // Delicate frosted snow trim along the lower bough tips
        val snowTrim = Path().apply {
            moveTo(cx - halfW * 0.94f, yBottom - 1f)
            quadraticTo(cx - halfW * 0.45f, yBottom + 6f, cx, yBottom + 1f)
            quadraticTo(cx + halfW * 0.45f, yBottom + 6f, cx + halfW * 0.94f, yBottom - 1f)
        }
        drawPath(
            path = snowTrim,
            color = XmasSnowWhite.copy(alpha = 0.62f),
            style = Stroke(width = 3.2f, cap = StrokeCap.Round)
        )

        // Sweeping golden tinsel garland draped across each tier
        if (tier < tiers - 1) {
            val garlandY = yBottom - (yBottom - yTop) * 0.24f
            val garland = Path().apply {
                moveTo(cx - halfW * 0.72f, garlandY - 4f)
                quadraticTo(cx, garlandY + 12f, cx + halfW * 0.72f, garlandY - 4f)
            }
            drawPath(
                path = garland,
                color = XmasGoldGlow.copy(alpha = 0.55f),
                style = Stroke(width = 2.4f, cap = StrokeCap.Round)
            )
        }
    }

    // Twinkling multicolor Christmas fairy lights & glossy ornaments!
    val lightPalette = listOf(XmasGoldGlow, XmasCranberryLight, XmasFrostBlue, XmasAuroraEmerald, XmasWarmHearth)
    val lightSpots = listOf(
        Pair(0.00f, 0.20f), Pair(-0.18f, 0.30f), Pair(0.18f, 0.32f),
        Pair(-0.34f, 0.44f), Pair(-0.06f, 0.46f), Pair(0.28f, 0.45f),
        Pair(-0.48f, 0.58f), Pair(-0.18f, 0.61f), Pair(0.14f, 0.60f), Pair(0.46f, 0.58f),
        Pair(-0.62f, 0.73f), Pair(-0.30f, 0.75f), Pair(0.02f, 0.76f), Pair(0.32f, 0.74f), Pair(0.62f, 0.72f),
        Pair(-0.74f, 0.87f), Pair(-0.42f, 0.89f), Pair(-0.12f, 0.88f), Pair(0.22f, 0.89f), Pair(0.54f, 0.88f), Pair(0.76f, 0.86f)
    )
    lightSpots.forEachIndexed { idx, (nx, ny) ->
        val lx = cx + nx * maxHalfW
        val ly = topY + ny * (treeH - 12f)
        val col = lightPalette[idx % lightPalette.size]
        val pulse = if (reducedMotion) {
            0.85f
        } else {
            0.42f + 0.58f * ((sin(ambientPhase * 2.5f + idx * 1.15f) + 1f) * 0.5f)
        }
        // Soft glowing bokeh halo
        drawCircle(
            color = col.copy(alpha = pulse * 0.42f),
            radius = 8.5f + pulse * 3.5f,
            center = Offset(lx, ly)
        )
        // Bright fairy bulb core
        drawCircle(
            color = col.copy(alpha = 0.72f + pulse * 0.28f),
            radius = 3.6f,
            center = Offset(lx, ly)
        )
        // Tiny white specular dot
        drawCircle(
            color = XmasSnowWhite.copy(alpha = pulse * 0.9f),
            radius = 1.4f,
            center = Offset(lx - 0.8f, ly - 0.8f)
        )
    }

    // Colorful wrapped Christmas gifts nestled in the snow under the tree!
    drawChristmasGiftBox(Offset(cx - maxHalfW * 0.54f, baseY + 2f), 20f, 16f, XmasCranberry, XmasGoldGlow)
    drawChristmasGiftBox(Offset(cx - maxHalfW * 0.14f, baseY + 6f), 24f, 18f, XmasGoldWarm, XmasCranberry)
    drawChristmasGiftBox(Offset(cx + maxHalfW * 0.34f, baseY + 3f), 22f, 17f, XmasFrostBlue, XmasCranberryLight)
    drawChristmasGiftBox(Offset(cx + maxHalfW * 0.68f, baseY + 5f), 17f, 14f, XmasAuroraEmerald, XmasGoldGlow)

    // Radiant pulsing 5-point Bethlehem Star on treetop!
    val starCenter = Offset(cx, topY - 4f)
    val starPulse = if (reducedMotion) 1f else 0.90f + 0.18f * sin(ambientPhase * 2.2f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                XmasGoldGlow.copy(alpha = 0.70f),
                XmasWarmHearth.copy(alpha = 0.24f),
                Color.Transparent
            ),
            center = starCenter,
            radius = 30f * starPulse
        ),
        radius = 30f * starPulse,
        center = starCenter
    )
    drawFivePointStar(
        center = starCenter,
        outerRadius = 13.5f * starPulse,
        innerRadius = 5.8f * starPulse,
        fillColor = XmasGoldGlow
    )
    drawCircle(XmasSnowWhite, radius = 3.2f, center = starCenter)
}

private fun DrawScope.drawChristmasGiftBox(
    bottomCenter: Offset,
    width: Float,
    height: Float,
    boxColor: Color,
    ribbonColor: Color
) {
    val left = bottomCenter.x - width * 0.5f
    val top = bottomCenter.y - height
    drawRoundRect(
        color = boxColor,
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(3.5f, 3.5f)
    )
    // Vertical & horizontal ribbon
    drawRect(
        color = ribbonColor,
        topLeft = Offset(bottomCenter.x - 2f, top),
        size = Size(4f, height)
    )
    drawRect(
        color = ribbonColor,
        topLeft = Offset(left, top + height * 0.42f),
        size = Size(width, 3.5f)
    )
    // Little ribbon bow loops on top
    drawCircle(ribbonColor, radius = 3f, center = Offset(bottomCenter.x - 3f, top - 1.5f))
    drawCircle(ribbonColor, radius = 3f, center = Offset(bottomCenter.x + 3f, top - 1.5f))
}

private fun DrawScope.drawFivePointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    fillColor: Color
) {
    val path = Path()
    for (i in 0 until 10) {
        val angle = (-PI / 2.0) + i * (PI / 5.0)
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = fillColor)
}

internal fun DrawScope.drawForegroundSnowDriftsAndLanterns(ambientPhase: Float) {
    val w = size.width
    val h = size.height

    // Soft glowing foreground snowdrift bank (left-to-right sweep)
    val driftBack = Path().apply {
        moveTo(0f, h * 0.67f)
        quadraticTo(w * 0.25f, h * 0.61f, w * 0.52f, h * 0.68f)
        quadraticTo(w * 0.80f, h * 0.74f, w, h * 0.65f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(
        path = driftBack,
        brush = Brush.verticalGradient(
            colors = listOf(XmasSnowWhite, XmasSnowMid, XmasSnowShadow),
            startY = h * 0.62f,
            endY = h
        )
    )

    // Front velvety snow hill right where family avatars gather
    val driftFront = Path().apply {
        moveTo(0f, h * 0.76f)
        quadraticTo(w * 0.34f, h * 0.70f, w * 0.68f, h * 0.76f)
        quadraticTo(w * 0.88f, h * 0.79f, w, h * 0.73f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(
        path = driftFront,
        brush = Brush.verticalGradient(
            colors = listOf(XmasSnowWhite, XmasSnowMid, XmasFrostBlue.copy(alpha = 0.55f)),
            startY = h * 0.70f,
            endY = h
        )
    )

    // Vintage warm Christmas lamp posts flanking the cozy snow village
    drawSnowLampPost(Offset(w * 0.08f, h * 0.71f), ambientPhase)
    drawSnowLampPost(Offset(w * 0.92f, h * 0.70f), ambientPhase + 1.4f)

    // Shimmering snow crystal glints along the drifts
    for (i in 0 until 12) {
        val sx = w * (((i * 41 + 9) % 90 + 5) / 100f)
        val sy = h * (0.71f + ((i * 19) % 22) / 100f)
        val spark = 0.25f + 0.75f * ((sin(ambientPhase * 2f + i * 1.7f) + 1f) * 0.5f)
        drawCircle(XmasSnowWhite.copy(alpha = spark), radius = 2.2f, center = Offset(sx, sy))
    }
}

private fun DrawScope.drawSnowLampPost(base: Offset, phase: Float) {
    val lampTop = Offset(base.x, base.y - 34f)
    val glow = 0.45f + 0.15f * sin(phase * 2.4f)

    // Post pole
    drawLine(
        color = XmasNightTop,
        start = base,
        end = lampTop,
        strokeWidth = 3.5f,
        cap = StrokeCap.Round
    )
    // Warm amber lamp halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(XmasWarmHearth.copy(alpha = glow), Color.Transparent),
            center = lampTop,
            radius = 22f
        ),
        radius = 22f,
        center = lampTop
    )
    drawCircle(XmasGoldGlow, radius = 5f, center = lampTop)
    drawCircle(XmasSnowWhite, radius = 2.3f, center = lampTop)
}

internal fun DrawScope.drawAnimatedSnowfall(
    snowProgress: Float,
    ambientPhase: Float,
    reducedMotion: Boolean
) {
    val w = size.width
    val h = size.height
    val flakeCount = if (reducedMotion) 24 else 52

    for (i in 0 until flakeCount) {
        val layer = i % 3 // 0 = far, 1 = mid, 2 = close soft bokeh
        val speedMul = when (layer) {
            0 -> 1f
            1 -> 1.5f
            else -> 2.1f
        }
        val baseX = ((i * 67 + 13) % 100) / 100f
        val baseY = ((i * 43 + 7) % 100) / 100f

        val progressY = if (reducedMotion) {
            baseY
        } else {
            (baseY + snowProgress * speedMul) % 1f
        }
        val driftX = if (reducedMotion) {
            0f
        } else {
            sin(ambientPhase + i * 0.9f + progressY * 4f) * (6f + layer * 6f)
        }

        val x = ((baseX * w + driftX) % w + w) % w
        val y = progressY * h

        val radius = when (layer) {
            0 -> 1.8f
            1 -> 3.0f
            else -> 4.6f
        }
        val alpha = when (layer) {
            0 -> 0.52f
            1 -> 0.78f
            else -> 0.88f
        }

        if (layer == 2) {
            drawCircle(
                color = XmasSnowWhite.copy(alpha = alpha * 0.35f),
                radius = radius * 1.65f,
                center = Offset(x, y)
            )
        }
        drawCircle(
            color = XmasSnowWhite.copy(alpha = alpha),
            radius = radius,
            center = Offset(x, y)
        )
    }
}

internal fun DrawScope.drawChristmasFireworkBurst(
    center: Offset,
    progress: Float,
    palette: List<Color>
) {
    val ease = 1f - (1f - progress) * (1f - progress)
    val fade = (1f - progress).coerceIn(0f, 1f)
    val maxRadius = size.minDimension * 0.23f * ease

    // Radiant golden core flash
    if (progress < 0.35f) {
        drawCircle(
            color = XmasGoldGlow.copy(alpha = (1f - progress / 0.35f) * 0.85f),
            radius = 24f * (1f - progress),
            center = center
        )
    }

    // 18 sparkling Christmas rays
    val rays = 18
    for (i in 0 until rays) {
        val angle = (i.toFloat() / rays) * (2.0 * PI)
        val rayRadius = maxRadius * (if (i % 2 == 0) 1f else 0.68f)
        val gravityDrop = progress * progress * 30f
        val tip = Offset(
            x = center.x + (cos(angle) * rayRadius).toFloat(),
            y = center.y + (sin(angle) * rayRadius).toFloat() + gravityDrop
        )
        val tail = Offset(
            x = center.x + (cos(angle) * rayRadius * 0.55f).toFloat(),
            y = center.y + (sin(angle) * rayRadius * 0.55f).toFloat() + gravityDrop * 0.45f
        )
        val rayColor = palette[i % palette.size]
        drawLine(
            color = rayColor.copy(alpha = fade * 0.90f),
            start = tail,
            end = tip,
            strokeWidth = (5.2f * fade).coerceAtLeast(1.4f),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = XmasSnowWhite.copy(alpha = fade),
            radius = (3.8f * fade).coerceAtLeast(1.1f),
            center = tip
        )
    }

    // Expanding frost ring
    drawCircle(
        color = palette.first().copy(alpha = fade * 0.45f),
        radius = maxRadius * 0.82f,
        center = center,
        style = Stroke(width = 3.2f * fade)
    )
}

internal fun DrawScope.drawConfettiVolcanoToy(
    center: Offset,
    eruptProgress: Float,
    ambientPhase: Float
) {
    val cone = Path().apply {
        moveTo(center.x - 28f, center.y + 22f)
        lineTo(center.x - 10f, center.y - 18f)
        lineTo(center.x + 10f, center.y - 18f)
        lineTo(center.x + 28f, center.y + 22f)
        close()
    }
    drawPath(
        path = cone,
        brush = Brush.verticalGradient(listOf(XmasCabinWood, XmasNightTop))
    )
    // Snow rim on crater
    drawLine(
        color = XmasSnowWhite,
        start = Offset(center.x - 11f, center.y - 17f),
        end = Offset(center.x + 11f, center.y - 17f),
        strokeWidth = 4f,
        cap = StrokeCap.Round
    )
    val glowPulse = 0.5f + 0.5f * sin(ambientPhase * 2f)
    drawCircle(
        color = XmasGoldGlow.copy(alpha = 0.38f + glowPulse * 0.25f),
        radius = 15f + glowPulse * 5f,
        center = Offset(center.x, center.y - 20f)
    )
    if (eruptProgress < 0.98f) {
        val alpha = (1f - eruptProgress).coerceIn(0f, 1f)
        val confettiColors = listOf(XmasGoldGlow, XmasCranberryLight, XmasFrostBlue, XmasAuroraEmerald)
        for (i in 0 until 14) {
            val spreadAngle = -PI.toFloat() * 0.85f + (i / 13f) * (PI.toFloat() * 0.70f)
            val dist = 24f + eruptProgress * 90f * (0.7f + (i % 3) * 0.2f)
            val cx = center.x + cos(spreadAngle) * dist
            val cy = center.y - 20f + sin(spreadAngle) * dist + eruptProgress * eruptProgress * 46f
            drawCircle(
                color = confettiColors[i % confettiColors.size].copy(alpha = alpha),
                radius = 5.5f * (1f - eruptProgress * 0.4f),
                center = Offset(cx, cy)
            )
        }
    }
}

internal fun DrawScope.drawLagoonSubmarineToy(
    center: Offset,
    bubbleProgress: Float,
    ambientPhase: Float
) {
    drawLine(XmasGoldGlow, Offset(center.x, center.y - 12f), Offset(center.x, center.y - 24f), strokeWidth = 4f, cap = StrokeCap.Round)
    drawLine(XmasGoldGlow, Offset(center.x, center.y - 24f), Offset(center.x + 8f, center.y - 24f), strokeWidth = 4f, cap = StrokeCap.Round)
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(XmasGoldGlow, XmasGoldWarm, XmasCranberry)),
        topLeft = Offset(center.x - 28f, center.y - 13f),
        size = Size(56f, 26f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    listOf(-12f, 0f, 12f).forEach { dx ->
        drawCircle(XmasFrostBlue, radius = 5.2f, center = Offset(center.x + dx, center.y))
        drawCircle(XmasSnowWhite.copy(alpha = 0.85f), radius = 5.2f, center = Offset(center.x + dx, center.y), style = Stroke(1.6f))
    }
    val count = if (bubbleProgress < 0.98f) 10 else 3
    for (i in 0 until count) {
        val t = if (bubbleProgress < 0.98f) bubbleProgress else ((ambientPhase / (2f * PI.toFloat()) + i * 0.3f) % 1f)
        val bx = center.x + 30f + i * 7f + sin(t * 6f + i) * 5f
        val by = center.y - t * 65f
        drawCircle(
            color = XmasFrostBlue.copy(alpha = (1f - t) * 0.85f),
            radius = 3.5f + (i % 3) * 2f,
            center = Offset(bx, by),
            style = Stroke(2f)
        )
    }
}

internal fun DrawScope.drawSpaceRocketToy(
    base: Offset,
    launchProgress: Float,
    ambientPhase: Float
) {
    val lift = if (launchProgress < 0.98f) {
        sin(launchProgress * PI.toFloat()) * (size.height * 0.34f)
    } else {
        sin(ambientPhase * 1.5f) * 3f
    }
    val cy = base.y - lift

    if (launchProgress < 0.95f) {
        val flameLen = 28f + sin(launchProgress * 28f) * 10f
        val flame = Path().apply {
            moveTo(base.x - 10f, cy + 16f)
            lineTo(base.x, cy + 16f + flameLen)
            lineTo(base.x + 10f, cy + 16f)
            close()
        }
        drawPath(flame, brush = Brush.verticalGradient(listOf(XmasGoldGlow, XmasCranberryLight)))
    }

    val leftFin = Path().apply {
        moveTo(base.x - 11f, cy + 4f)
        lineTo(base.x - 22f, cy + 20f)
        lineTo(base.x - 8f, cy + 16f)
        close()
    }
    val rightFin = Path().apply {
        moveTo(base.x + 11f, cy + 4f)
        lineTo(base.x + 22f, cy + 20f)
        lineTo(base.x + 8f, cy + 16f)
        close()
    }
    drawPath(leftFin, color = XmasCranberry)
    drawPath(rightFin, color = XmasCranberry)

    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(XmasSnowWhite, XmasSnowMid, XmasSnowShadow)),
        topLeft = Offset(base.x - 12f, cy - 20f),
        size = Size(24f, 38f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    val nose = Path().apply {
        moveTo(base.x - 12f, cy - 12f)
        lineTo(base.x, cy - 34f)
        lineTo(base.x + 12f, cy - 12f)
        close()
    }
    drawPath(nose, color = XmasCranberry)
    drawCircle(XmasFrostBlue, radius = 5.5f, center = Offset(base.x, cy - 2f))
    drawCircle(XmasNightTop, radius = 5.5f, center = Offset(base.x, cy - 2f), style = Stroke(1.8f))
}

internal fun DrawScope.drawLighthouseToy(
    center: Offset,
    phase: Float,
    boost: Float
) {
    val sweepDeg = sin(phase) * 28f
    rotate(degrees = sweepDeg, pivot = Offset(center.x, center.y - 22f)) {
        val beam = Path().apply {
            moveTo(center.x, center.y - 22f)
            lineTo(center.x - 110f, center.y - 52f)
            lineTo(center.x - 110f, center.y + 8f)
            close()
        }
        drawPath(
            beam,
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, XmasGoldGlow.copy(alpha = 0.34f + boost * 0.4f)),
                startX = center.x - 110f,
                endX = center.x
            )
        )
    }

    val tower = Path().apply {
        moveTo(center.x - 14f, center.y + 24f)
        lineTo(center.x - 9f, center.y - 18f)
        lineTo(center.x + 9f, center.y - 18f)
        lineTo(center.x + 14f, center.y + 24f)
        close()
    }
    drawPath(tower, color = XmasSnowWhite)
    drawLine(XmasCranberry, Offset(center.x - 11f, center.y + 2f), Offset(center.x + 11f, center.y + 2f), strokeWidth = 8f)
    drawCircle(
        color = XmasGoldGlow.copy(alpha = 0.65f + boost * 0.35f),
        radius = 12f + boost * 14f,
        center = Offset(center.x, center.y - 22f)
    )
    drawCircle(XmasSnowWhite, radius = 6f, center = Offset(center.x, center.y - 22f))
}

internal fun DrawScope.drawRainbowBridgeToy(
    phase: Float,
    boost: Float
) {
    val bands = listOf(
        XmasCranberryLight,
        XmasGoldGlow,
        XmasAuroraEmerald,
        XmasFrostBlue,
        XmasAuroraViolet
    )
    val baseAlpha = (0.45f + 0.14f * sin(phase) + boost * 0.38f).coerceIn(0.28f, 0.94f)
    bands.forEachIndexed { idx, col ->
        val inset = idx * 8f
        drawArc(
            color = col.copy(alpha = baseAlpha),
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(size.width * 0.12f + inset, size.height * 0.16f + inset),
            size = Size(size.width * 0.76f - inset * 2f, size.height * 0.46f - inset * 2f),
            style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
