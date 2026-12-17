package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ai.AdamMagicProgress
import com.example.ai.MagicGiftReward
import com.example.ui.theme.ClayVanillaLight
import com.example.ui.theme.StoryAmberGlow
import com.example.ui.theme.StoryCanvasIvory
import com.example.ui.theme.StoryCaramelAccent
import com.example.ui.theme.StoryCaramelShadow
import com.example.ui.theme.StoryCardIvory
import com.example.ui.theme.StoryForestDeep
import com.example.ui.theme.StoryForestInk
import com.example.ui.theme.StoryForestMid
import com.example.ui.theme.StoryHairlineSand
import com.example.ui.theme.StoryHolyMint
import com.example.ui.theme.StoryMutedOlive
import com.example.ui.theme.StoryRecessedSand
import com.example.ui.theme.VibrantYellow

/**
 * 3D Recessed Studio Medallion framing Holy Moly with reactive soundwave
 * halo rings while Adam talks or Holy Moly narrates.
 */
@Composable
internal fun ProfessorHolyMoly3DMedallion(
    isRecording: Boolean,
    isCoachSpeaking: Boolean,
    isAnalyzing: Boolean,
    micAmplitude: Float,
    reducedMotion: Boolean,
    size: Dp = 132.dp,
    onClick: (() -> Unit)? = null
) {
    val smoothAmp by animateFloatAsState(
        targetValue = if (isRecording) micAmplitude.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 100),
        label = "hm_magic_amp"
    )
    val pulseScale = if ((isCoachSpeaking || isAnalyzing) && !reducedMotion) {
        val infinite = rememberInfiniteTransition(label = "hm_magic_pulse")
        infinite.animateFloat(
            initialValue = 0.985f,
            targetValue = 1.035f,
            animationSpec = infiniteRepeatable(
                animation = tween(760),
                repeatMode = RepeatMode.Reverse
            ),
            label = "hm_magic_scale"
        ).value
    } else if (isRecording && !reducedMotion) {
        1f + (smoothAmp * 0.06f)
    } else {
        1f
    }

    val ringAccent by animateColorAsState(
        targetValue = when {
            isRecording -> StoryCaramelAccent
            isCoachSpeaking -> StoryHolyMint
            isAnalyzing -> StoryAmberGlow
            else -> StoryHairlineSand
        },
        animationSpec = tween(220),
        label = "hm_magic_ring"
    )

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = this.size.minDimension / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            if (isRecording || isCoachSpeaking || isAnalyzing) {
                val auraAlpha = if (isRecording) (0.20f + smoothAmp * 0.36f) else 0.24f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ringAccent.copy(alpha = auraAlpha),
                            ringAccent.copy(alpha = 0.04f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius * (1.04f + smoothAmp * 0.08f)
                    ),
                    radius = radius * (1.04f + smoothAmp * 0.08f),
                    center = center
                )
            }

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        StoryCaramelShadow.copy(alpha = 0.42f),
                        StoryCaramelShadow.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = center + Offset(4.dp.toPx(), 8.dp.toPx()),
                    radius = radius * 1.02f
                ),
                radius = radius * 1.02f,
                center = center + Offset(4.dp.toPx(), 8.dp.toPx())
            )

            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        ClayVanillaLight,
                        StoryRecessedSand,
                        StoryCaramelShadow.copy(alpha = 0.72f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(this.size.width, this.size.height)
                ),
                radius = radius - 4.dp.toPx(),
                center = center
            )

            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        StoryCaramelShadow.copy(alpha = 0.50f),
                        StoryCanvasIvory,
                        ClayVanillaLight
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(this.size.width, this.size.height)
                ),
                radius = radius - 10.dp.toPx(),
                center = center
            )

            drawCircle(
                color = ringAccent.copy(alpha = if (isRecording || isCoachSpeaking) 0.92f else 0.45f),
                radius = radius - 5.dp.toPx(),
                center = center,
                style = Stroke(width = if (isRecording || isCoachSpeaking) 3.dp.toPx() else 1.5.dp.toPx())
            )
        }

        AsyncImage(
            model = R.drawable.img_holy_moly_english_coach_3d_1797325875257,
            contentDescription = "Holy Moly adventure friend",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size - 22.dp)
                .clip(CircleShape)
                .border(1.5.dp, ClayVanillaLight.copy(alpha = 0.85f), CircleShape)
        )
    }
}

/**
 * Compact Botanical-Forest Game HUD showing Adam's rank, Points, Stars, and Unlocked Gifts.
 */
@Composable
internal fun MagicClubHudBar(
    progress: AdamMagicProgress,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = StoryForestDeep.copy(alpha = 0.28f),
                spotColor = StoryForestDeep.copy(alpha = 0.34f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(StoryForestDeep, StoryForestMid)
                )
            )
            .border(1.dp, StoryAmberGlow.copy(alpha = 0.30f), RoundedCornerShape(24.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("adam_magic_hud"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "HOLY MOLY CLUB",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.9.sp,
                    fontSize = 10.sp
                ),
                color = StoryAmberGlow
            )
            Text(
                text = progress.playerRank,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = StoryCardIvory,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MagicHudPill(
                icon = Icons.Rounded.EmojiEvents,
                tint = StoryAmberGlow,
                label = "${progress.totalPoints}"
            )
            MagicHudPill(
                icon = Icons.Rounded.Star,
                tint = VibrantYellow,
                label = "${progress.totalStars}"
            )
            MagicHudPill(
                icon = Icons.Rounded.CardGiftcard,
                tint = StoryHolyMint,
                label = "${progress.unlockedGifts.size}"
            )
        }
    }
}

@Composable
private fun MagicHudPill(
    icon: ImageVector,
    tint: Color,
    label: String
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .background(ClayVanillaLight.copy(alpha = 0.13f))
            .border(1.dp, ClayVanillaLight.copy(alpha = 0.16f), RoundedCornerShape(99.dp))
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = StoryCardIvory
        )
    }
}

/**
 * Interactive 3D Surprise Gift Unboxing Card shown when Adam completes a Word Match level!
 * Tap the bouncing wrapped gift box to unwrap it and claim bonus points + permanent shelf trophy.
 */
@Composable
internal fun GiftBoxUnwrapOverlay(
    gift: MagicGiftReward,
    isUnwrapped: Boolean,
    roundPoints: Int,
    reducedMotion: Boolean,
    onUnwrapTap: () -> Unit,
    onContinueNextLevel: () -> Unit
) {
    val giftBounce = if (!isUnwrapped && !reducedMotion) {
        val inf = rememberInfiniteTransition(label = "gift_bounce")
        inf.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(
                animation = tween(520),
                repeatMode = RepeatMode.Reverse
            ),
            label = "gift_scale"
        ).value
    } else {
        animateFloatAsState(
            targetValue = if (isUnwrapped) 1.08f else 1f,
            animationSpec = spring(dampingRatio = 0.55f, stiffness = 360f),
            label = "gift_open_pop"
        ).value
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StoryForestDeep.copy(alpha = 0.72f))
            .padding(24.dp)
            .testTag("gift_unwrap_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(20.dp, RoundedCornerShape(32.dp))
                .clip(RoundedCornerShape(32.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(StoryCardIvory, StoryCanvasIvory)
                    )
                )
                .border(2.dp, StoryAmberGlow.copy(alpha = 0.8f), RoundedCornerShape(32.dp))
                .padding(horizontal = 22.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(StoryHolyMint.copy(alpha = 0.16f))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = StoryHolyMint,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isUnwrapped) "GIFT UNLOCKED! +75 BONUS PTS" else "LEVEL COMPLETE! +$roundPoints PTS",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = StoryForestDeep
                )
            }

            Box(
                modifier = Modifier
                    .size(124.dp)
                    .graphicsLayer {
                        scaleX = giftBounce
                        scaleY = giftBounce
                    }
                    .shadow(14.dp, CircleShape, ambientColor = StoryAmberGlow, spotColor = StoryCaramelShadow)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                if (isUnwrapped) StoryAmberGlow.copy(alpha = 0.55f) else StoryCaramelAccent.copy(alpha = 0.45f),
                                StoryCardIvory
                            )
                        )
                    )
                    .border(2.5.dp, StoryAmberGlow, CircleShape)
                    .clickable(enabled = !isUnwrapped, onClick = onUnwrapTap)
                    .testTag("gift_box_tap_target"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isUnwrapped) gift.emoji else "🎁",
                    fontSize = 60.sp
                )
            }

            Text(
                text = if (isUnwrapped) gift.name else "Tap Your Surprise Gift!",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = StoryForestInk,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (isUnwrapped) {
                    gift.funNote
                } else {
                    "Woohoo Adam! Tap the glowing gift box to open your new treasure!"
                },
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = StoryMutedOlive,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(StoryForestDeep, StoryForestMid)
                        )
                    )
                    .clickable(onClick = if (isUnwrapped) onContinueNextLevel else onUnwrapTap)
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .testTag("gift_overlay_cta"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isUnwrapped) "Next Level!" else "Open Gift Box!",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = StoryCardIvory
                    )
                    Icon(
                        imageVector = if (isUnwrapped) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.CardGiftcard,
                        contentDescription = null,
                        tint = StoryAmberGlow,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
