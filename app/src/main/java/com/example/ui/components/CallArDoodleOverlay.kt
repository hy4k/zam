package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ArDoodleStamp
import com.example.data.model.DoodleBrushStyle
import com.example.data.model.LiveStroke
import com.example.ui.theme.liquidGlass
import kotlin.math.roundToInt

private val DoodlePalette = listOf(
    Color(0xFFFF3B8D), // Neon Pink
    Color(0xFF00E5FF), // Electric Cyan
    Color(0xFFFFD60A), // Sunny Gold
    Color(0xFF4ADE80), // Slime Green
    Color(0xFFFF7A00), // Rocket Orange
    Color(0xFFC084FC), // Cosmic Purple
    Color(0xFFFFFFFF)  // Crisp White
)

private val ArStickerStamps = listOf(
    "🥸", "👑", "🕶️", "💥", "💖", "🦖", "⭐", "🦋", "🎩", "🌈"
)

private val RainbowSpectrum = listOf(
    Color(0xFFFF3B8D),
    Color(0xFFFF8800),
    Color(0xFFFFD60A),
    Color(0xFF34D399),
    Color(0xFF38BDF8),
    Color(0xFFA855F7)
)

/**
 * Full-screen synchronized AR Doodle & Sticker Stamp canvas layered over live video calls.
 *
 * - Keeps existing strokes & stamps visible even when [isEditMode] is false so everyone
 *   can enjoy funny doodles drawn over each other's video!
 * - When [isEditMode] is true, captures touch drags (freehand Magic Brushes) OR taps (AR Stamps).
 */
@Composable
fun CallArDoodleCanvasLayer(
    liveStrokes: List<LiveStroke>,
    doodleStamps: List<ArDoodleStamp>,
    isEditMode: Boolean,
    selectedBrush: DoodleBrushStyle,
    selectedColor: Color,
    strokeWidthDp: Float,
    selectedStampEmoji: String?,
    reducedMotion: Boolean,
    onCommitStroke: (Color, Float, List<Pair<Float, Float>>, DoodleBrushStyle) -> Unit,
    onPlaceStamp: (emoji: String, xFraction: Float, yFraction: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val activePoints = remember { mutableStateListOf<Pair<Float, Float>>() }
    val infinite = rememberInfiniteTransition(label = "doodle_sparkle")
    val shimmerPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "doodle_shimmer_phase"
    )

    val touchModifier = if (isEditMode) {
        if (selectedStampEmoji != null) {
            Modifier.pointerInput(selectedStampEmoji) {
                detectTapGestures { offset ->
                    val xf = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0.05f, 0.95f)
                    val yf = (offset.y / size.height.coerceAtLeast(1)).coerceIn(0.05f, 0.95f)
                    onPlaceStamp(selectedStampEmoji, xf, yf)
                }
            }
        } else {
            Modifier.pointerInput(selectedBrush, selectedColor, strokeWidthDp) {
                detectDragGestures(
                    onDragStart = { offset ->
                        activePoints.clear()
                        activePoints.add(
                            (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f) to
                                (offset.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                        )
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val pt = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f) to
                            (change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                        val prev = activePoints.lastOrNull()
                        if (prev == null ||
                            kotlin.math.hypot(pt.first - prev.first, pt.second - prev.second) > 0.005f
                        ) {
                            activePoints.add(pt)
                        }
                    },
                    onDragEnd = {
                        if (activePoints.size >= 2) {
                            onCommitStroke(selectedColor, strokeWidthDp, activePoints.toList(), selectedBrush)
                        }
                        activePoints.clear()
                    },
                    onDragCancel = { activePoints.clear() }
                )
            }
        }
    } else {
        Modifier
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize().then(touchModifier)) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        Canvas(modifier = Modifier.fillMaxSize()) {
            liveStrokes.forEach { stroke ->
                drawMagicStroke(
                    points = stroke.points,
                    baseColor = Color(stroke.colorArgb),
                    widthDp = stroke.strokeWidthDp,
                    style = stroke.brushStyle,
                    shimmerPhase = if (reducedMotion) 0f else shimmerPhase
                )
            }
            if (activePoints.size >= 2) {
                drawMagicStroke(
                    points = activePoints,
                    baseColor = selectedColor,
                    widthDp = strokeWidthDp,
                    style = selectedBrush,
                    shimmerPhase = if (reducedMotion) 0f else shimmerPhase
                )
            }
        }

        // Render Placed Animated AR Doodle Stickers
        doodleStamps.forEach { stamp ->
            AnimatedArStampBubble(
                stamp = stamp,
                parentWidthPx = widthPx,
                parentHeightPx = heightPx,
                reducedMotion = reducedMotion
            )
        }
    }
}

@Composable
private fun AnimatedArStampBubble(
    stamp: ArDoodleStamp,
    parentWidthPx: Float,
    parentHeightPx: Float,
    reducedMotion: Boolean
) {
    var poppedIn by remember(stamp.id) { mutableStateOf(reducedMotion) }
    LaunchedEffect(stamp.id) { poppedIn = true }
    val popScale by animateFloatAsState(
        targetValue = if (poppedIn) stamp.scale else 0.15f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "stamp_pop_${stamp.id}"
    )

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (stamp.xFraction * parentWidthPx).roundToInt() - 32.dp.roundToPx(),
                    y = (stamp.yFraction * parentHeightPx).roundToInt() - 32.dp.roundToPx()
                )
            }
            .size(64.dp)
            .graphicsLayer {
                scaleX = popScale
                scaleY = popScale
                rotationZ = stamp.rotationDeg
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stamp.emoji,
            fontSize = 44.sp
        )
    }
}

private fun DrawScope.drawMagicStroke(
    points: List<Pair<Float, Float>>,
    baseColor: Color,
    widthDp: Float,
    style: DoodleBrushStyle,
    shimmerPhase: Float
) {
    if (points.size < 2) return
    val path = Path().apply {
        moveTo(points.first().first * size.width, points.first().second * size.height)
        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val curr = points[i]
            val midX = (prev.first + curr.first) * 0.5f * size.width
            val midY = (prev.second + curr.second) * 0.5f * size.height
            quadraticTo(prev.first * size.width, prev.second * size.height, midX, midY)
        }
        lineTo(points.last().first * size.width, points.last().second * size.height)
    }

    val pxWidth = widthDp.dp.toPx()

    when (style) {
        DoodleBrushStyle.NEON_GLOW -> {
            drawPath(
                path = path,
                color = baseColor.copy(alpha = 0.28f),
                style = Stroke(width = pxWidth * 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = path,
                color = baseColor.copy(alpha = 0.72f),
                style = Stroke(width = pxWidth * 1.35f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = path,
                color = Color.White.copy(alpha = 0.92f),
                style = Stroke(width = pxWidth * 0.48f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        DoodleBrushStyle.RAINBOW_MAGIC -> {
            val shift = (shimmerPhase * RainbowSpectrum.size).toInt()
            val shifted = RainbowSpectrum.drop(shift % RainbowSpectrum.size) +
                RainbowSpectrum.take(shift % RainbowSpectrum.size)
            drawPath(
                path = path,
                brush = Brush.linearGradient(shifted),
                style = Stroke(width = pxWidth * 1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                alpha = 0.35f
            )
            drawPath(
                path = path,
                brush = Brush.linearGradient(shifted),
                style = Stroke(width = pxWidth * 1.15f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        DoodleBrushStyle.SPARKLE_TRAIL -> {
            drawPath(
                path = path,
                color = baseColor.copy(alpha = 0.45f),
                style = Stroke(width = pxWidth * 1.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = path,
                color = Color.White.copy(alpha = 0.85f),
                style = Stroke(width = pxWidth * 0.45f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            val step = (points.size / 10).coerceAtLeast(3)
            for (i in points.indices step step) {
                val p = points[i]
                val starR = (5f + ((i + (shimmerPhase * 6).toInt()) % 3) * 3f).dp.toPx()
                drawCallArSparkleStar(
                    center = Offset(p.first * size.width, p.second * size.height),
                    radius = starR,
                    color = if (i % 2 == 0) Color(0xFFFFF59D) else baseColor
                )
            }
        }
        DoodleBrushStyle.CHALK_MARKER -> {
            drawPath(
                path = path,
                color = Color.Black.copy(alpha = 0.35f),
                style = Stroke(width = pxWidth * 1.45f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = path,
                color = baseColor,
                style = Stroke(width = pxWidth * 1.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

/**
 * Compact, tactile floating AR Doodle Studio palette dock shown when Doodle Mode is active.
 */
@Composable
fun ArDoodleStudioDock(
    visible: Boolean,
    selectedBrush: DoodleBrushStyle,
    selectedColor: Color,
    strokeWidthDp: Float,
    selectedStampEmoji: String?,
    hasAnyDoodles: Boolean,
    reducedMotion: Boolean,
    onSelectBrush: (DoodleBrushStyle) -> Unit,
    onSelectColor: (Color) -> Unit,
    onCycleStrokeSize: () -> Unit,
    onSelectStamp: (String?) -> Unit,
    onUndo: () -> Unit,
    onClearAll: () -> Unit,
    onCloseDoodleMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + slideInVertically { it / 2 },
        exit = fadeOut(tween(150)) + slideOutVertically { it / 2 },
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(
                    shape = RoundedCornerShape(24.dp),
                    surfaceAlpha = 0.34f,
                    tintColor = Color(0xFF1A1026),
                    reducedMotion = reducedMotion
                )
                .border(1.2.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("ar_doodle_studio_dock"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Row 1: Mode Hint + Brush Style Pills + Undo / Clear / Done
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DoodleBrushStyle.entries.forEach { style ->
                        val active = selectedStampEmoji == null && selectedBrush == style
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) Color(0xFF8B5CF6) else Color.White.copy(alpha = 0.14f),
                            modifier = Modifier
                                .height(36.dp)
                                .clickable {
                                    onSelectStamp(null)
                                    onSelectBrush(style)
                                }
                                .testTag("doodle_brush_${style.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(text = style.emoji, fontSize = 14.sp)
                                Text(
                                    text = style.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // AR Sticker Stamp Mode toggle
                    val isStampMode = selectedStampEmoji != null
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isStampMode) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .height(36.dp)
                            .clickable {
                                onSelectStamp(if (isStampMode) null else ArStickerStamps.first())
                            }
                            .testTag("doodle_stamp_mode_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "AR Stickers",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Stickers",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }

                // Undo
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = if (hasAnyDoodles) 0.22f else 0.08f),
                    modifier = Modifier
                        .size(36.dp)
                        .clickable(enabled = hasAnyDoodles, onClick = onUndo)
                        .testTag("doodle_undo_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = "Undo last doodle",
                            tint = Color.White.copy(alpha = if (hasAnyDoodles) 1f else 0.4f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Clear All
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFEF4444).copy(alpha = if (hasAnyDoodles) 0.72f else 0.18f),
                    modifier = Modifier
                        .size(36.dp)
                        .clickable(enabled = hasAnyDoodles, onClick = onClearAll)
                        .testTag("doodle_clear_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear all AR doodles",
                            tint = Color.White.copy(alpha = if (hasAnyDoodles) 1f else 0.4f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Close Doodle Mode
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.22f),
                    modifier = Modifier
                        .size(36.dp)
                        .clickable(onClick = onCloseDoodleMode)
                        .testTag("doodle_close_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close AR doodle toolbar",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Row 2: Color Swatches + Size Toggle OR AR Sticker Stamp Tray
            if (selectedStampEmoji != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tap video:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFFDE68A)
                    )
                    ArStickerStamps.forEach { emoji ->
                        val picked = selectedStampEmoji == emoji
                        Surface(
                            shape = CircleShape,
                            color = if (picked) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.14f),
                            modifier = Modifier
                                .size(38.dp)
                                .border(
                                    width = if (picked) 2.dp else 0.dp,
                                    color = if (picked) Color.White else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { onSelectStamp(emoji) }
                                .testTag("doodle_stamp_$emoji")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = emoji, fontSize = 20.sp)
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DoodlePalette.forEach { swatch ->
                            val isSelected = selectedColor == swatch
                            Box(
                                modifier = Modifier
                                    .size(if (isSelected) 30.dp else 25.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.5.dp,
                                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.45f),
                                        shape = CircleShape
                                    )
                                    .clickable { onSelectColor(swatch) }
                            )
                        }
                    }

                    // Brush Size Cycle Pill (Fine / Med / Jumbo)
                    val sizeLabel = when {
                        strokeWidthDp <= 5.5f -> "S"
                        strokeWidthDp <= 9.5f -> "M"
                        else -> "L"
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier
                            .height(32.dp)
                            .clickable(onClick = onCycleStrokeSize)
                            .testTag("doodle_size_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size((strokeWidthDp.coerceIn(5f, 14f)).dp)
                                    .clip(CircleShape)
                                    .background(selectedColor)
                            )
                            Text(
                                text = sizeLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
