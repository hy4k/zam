package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.ai.AdamEnglishProgress
import com.example.ai.ClarityEvaluationResult
import com.example.ai.GrammarEvaluationResult
import com.example.ai.WordClarityFeedback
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
 * halo rings while Adam talks or Holy Moly chats back.
 */
@Composable
internal fun ProfessorHolyMoly3DMedallion(
    isRecording: Boolean,
    isCoachSpeaking: Boolean,
    isAnalyzing: Boolean,
    micAmplitude: Float,
    reducedMotion: Boolean,
    size: Dp = 138.dp,
    onClick: (() -> Unit)? = null
) {
    val smoothAmp by animateFloatAsState(
        targetValue = if (isRecording) micAmplitude.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 100),
        label = "hm_buddy_amp"
    )
    val pulseScale = if ((isCoachSpeaking || isAnalyzing) && !reducedMotion) {
        val infinite = rememberInfiniteTransition(label = "hm_buddy_pulse")
        infinite.animateFloat(
            initialValue = 0.985f,
            targetValue = 1.035f,
            animationSpec = infiniteRepeatable(
                animation = tween(780),
                repeatMode = RepeatMode.Reverse
            ),
            label = "hm_buddy_scale"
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
        animationSpec = tween(240),
        label = "hm_buddy_ring_color"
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
            contentDescription = "Tap to talk to Holy Moly",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size - 22.dp)
                .clip(CircleShape)
                .border(1.5.dp, ClayVanillaLight.copy(alpha = 0.85f), CircleShape)
        )
    }
}

/**
 * Playful Holy Moly Club Trophy Strip showing Adam's buddy badge, stars, and streak.
 */
@Composable
internal fun AdamTrophyProgressBar(
    progress: AdamEnglishProgress,
    modifier: Modifier = Modifier
) {
    val levelFraction = (progress.starsIntoCurrentLevel.toFloat() / progress.starsPerLevel.toFloat())
        .coerceIn(0f, 1f)

    Column(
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
                Brush.linearGradient(
                    colors = listOf(StoryForestDeep, StoryForestMid)
                )
            )
            .border(1.dp, StoryAmberGlow.copy(alpha = 0.28f), RoundedCornerShape(24.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("adam_trophy_bar")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "HOLY MOLY CLUB • ${progress.levelTitle.uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.9.sp
                    ),
                    color = StoryAmberGlow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${progress.starsIntoCurrentLevel} / ${progress.starsPerLevel} stars to next surprise",
                    style = MaterialTheme.typography.labelSmall,
                    color = StoryCardIvory.copy(alpha = 0.78f),
                    maxLines = 1
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TrophyStatPill(
                    icon = Icons.Rounded.Star,
                    iconTint = VibrantYellow,
                    value = "${progress.totalStars}"
                )
                TrophyStatPill(
                    icon = Icons.Rounded.LocalFireDepartment,
                    iconTint = StoryCaramelAccent,
                    value = "${progress.currentStreak}"
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { levelFraction.coerceAtLeast(0.06f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(99.dp)),
            color = StoryAmberGlow,
            trackColor = ClayVanillaLight.copy(alpha = 0.14f)
        )
    }
}

@Composable
private fun TrophyStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    value: String
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .background(ClayVanillaLight.copy(alpha = 0.12f))
            .border(1.dp, ClayVanillaLight.copy(alpha = 0.16f), RoundedCornerShape(99.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = StoryCardIvory
        )
    }
}

/**
 * Playful Best-Friend Reaction Card for Say & Play:
 * Feels like Holy Moly cheering and riffing with Adam — never like a classroom grade!
 */
@Composable
internal fun GrammarResultGameCard(
    result: GrammarEvaluationResult,
    onSpeakText: (String) -> Unit,
    onStartRetry: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isSmooth = result.isGrammarCorrect
    val accentColor = if (isSmooth) StoryHolyMint else StoryCaramelAccent
    val badgeTitle = when {
        result.isRetrySuccess -> "MAGIC ECHO WIN! +${result.starsEarned} ★"
        isSmooth -> "WOOHOO, ADAM! +${result.starsEarned} ★"
        else -> "OOOH FUN IDEA! +${result.starsEarned} ★"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = StoryCaramelShadow.copy(alpha = 0.25f),
                spotColor = StoryCaramelShadow.copy(alpha = 0.30f)
            )
            .clip(RoundedCornerShape(28.dp))
            .background(StoryCardIvory)
            .border(1.5.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(28.dp))
            .padding(18.dp)
            .testTag("grammar_result_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(accentColor.copy(alpha = 0.16f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isSmooth) Icons.Rounded.AutoAwesome else Icons.Rounded.Star,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = badgeTitle,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp
                    ),
                    color = StoryForestInk
                )
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(StoryRecessedSand)
                    .clickable {
                        onSpeakText(
                            if (isSmooth) result.holyMolyReply
                            else "${result.holyMolyReply} ${result.correctedSentence}"
                        )
                    }
                    .testTag("grammar_speak_reply_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Hear Holy Moly",
                    tint = StoryForestDeep,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Holy Moly's warm best-friend reaction
        Text(
            text = result.holyMolyReply,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                lineHeight = 23.sp
            ),
            color = StoryForestInk
        )

        if (isSmooth) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(StoryCanvasIvory)
                    .border(1.dp, StoryHairlineSand, RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "✨", fontSize = 16.sp)
                Text(
                    text = "\"${result.heardSentence}\"",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = StoryForestDeep
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(StoryHolyMint.copy(alpha = 0.11f))
                    .border(1.dp, StoryHolyMint.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "SAY IT LIKE A SUPERHERO!",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = StoryHolyMint
                )
                Text(
                    text = "\"${result.correctedSentence}\"",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = StoryForestDeep
                )
                if (result.simpleRuleTip.isNotBlank()) {
                    Text(
                        text = "✨ ${result.simpleRuleTip}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = StoryMutedOlive
                    )
                }
            }
        }

        if (!isSmooth) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.95f)
                        .heightIn(min = 50.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(StoryRecessedSand)
                        .border(1.dp, StoryHairlineSand, RoundedCornerShape(18.dp))
                        .clickable { onSpeakText(result.correctedSentence) }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("grammar_hear_magic_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Hear Holy Moly say it",
                            tint = StoryForestDeep,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Hear It",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = StoryForestDeep
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1.55f)
                        .heightIn(min = 50.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(StoryForestDeep, StoryForestMid)
                            )
                        )
                        .clickable { onStartRetry(result.correctedSentence) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("grammar_retry_magic_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Say it with Holy Moly for bonus stars",
                            tint = StoryAmberGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Say It With Me! (+10 ★)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = StoryCardIvory
                        )
                    }
                }
            }
        } else if (result.upgradedBonusSentence.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(StoryHolyMint.copy(alpha = 0.12f))
                    .border(1.dp, StoryHolyMint.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                    .clickable { onSpeakText(result.upgradedBonusSentence) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("grammar_bonus_sentence_card"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "FUN SUPERHERO TWIST (TAP TO HEAR)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        ),
                        color = StoryHolyMint
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "\"${result.upgradedBonusSentence}\"",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = StoryForestInk
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Listen to superhero twist",
                    tint = StoryHolyMint,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

/**
 * Playful Turtle Talk Game Result Card:
 * - Animated Turtle Power dial + 1–3 golden stars.
 * - Turtle vs. Sneaky Cheetah race badge.
 * - Interactive Magic Word Bubbles Adam can tap to hear Holy Moly say slowly.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ClearVoiceResultCard(
    result: ClarityEvaluationResult,
    onSpeakSingleWord: (String) -> Unit,
    onTryAgain: () -> Unit,
    onNextChallenge: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inspectedWord by remember(result.id) {
        mutableStateOf(result.wordResults.firstOrNull { !it.isClear } ?: result.wordResults.firstOrNull())
    }

    val scoreColor = when {
        result.clarityScore >= 80 -> StoryHolyMint
        result.clarityScore >= 58 -> StoryCaramelAccent
        else -> StoryAmberGlow
    }

    val (paceEmoji, paceTitle, paceTint) = when (result.paceLabel) {
        "TOO_FAST" -> Triple("🐆", "Sneaky Cheetah! Go Turtle Speed!", StoryCaramelAccent)
        "SUPER_CAREFUL" -> Triple("🐢", "Super Turtle Champion!", StoryHolyMint)
        else -> Triple("🐢", "Turtle Wins the Race!", StoryHolyMint)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = StoryCaramelShadow.copy(alpha = 0.25f),
                spotColor = StoryCaramelShadow.copy(alpha = 0.30f)
            )
            .clip(RoundedCornerShape(28.dp))
            .background(StoryCardIvory)
            .border(1.5.dp, scoreColor.copy(alpha = 0.55f), RoundedCornerShape(28.dp))
            .padding(18.dp)
            .testTag("clarity_result_card"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TurtlePowerDial(
                score = result.clarityScore,
                ringColor = scoreColor
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    repeat(3) { idx ->
                        Icon(
                            imageVector = if (idx < result.starRating) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = null,
                            tint = if (idx < result.starRating) VibrantYellow else StoryHairlineSand,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "+${result.starsEarned} ★",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = StoryForestDeep
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(paceTint.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(text = paceEmoji, fontSize = 14.sp)
                    Text(
                        text = paceTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = StoryForestInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = result.paceFeedback,
                    style = MaterialTheme.typography.bodySmall,
                    color = StoryMutedOlive
                )
            }
        }

        Text(
            text = result.holyMolyCheer,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                lineHeight = 21.sp
            ),
            color = StoryForestInk
        )

        if (result.wordResults.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "MAGIC WORD BUBBLES • TAP ANY BUBBLE TO HEAR HOLY MOLY",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    ),
                    color = StoryMutedOlive
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    result.wordResults.forEachIndexed { index, item ->
                        MagicWordBubbleChip(
                            item = item,
                            isSelected = inspectedWord == item,
                            onClick = {
                                inspectedWord = item
                                onSpeakSingleWord(item.word)
                            },
                            modifier = Modifier.testTag("clarity_word_chip_$index")
                        )
                    }
                }

                inspectedWord?.let { selected ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(StoryCanvasIvory)
                            .border(1.dp, StoryHairlineSand, RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (selected.isClear) "🫧" else "✨",
                            fontSize = 16.sp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${selected.word}  (${selected.syllables})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = StoryForestDeep
                            )
                            Text(
                                text = selected.coachTip,
                                style = MaterialTheme.typography.bodySmall,
                                color = StoryMutedOlive
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(StoryRecessedSand.copy(alpha = 0.7f))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "🐢", fontSize = 16.sp)
            Text(
                text = result.mouthTip,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = StoryForestInk
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(StoryRecessedSand)
                    .border(1.dp, StoryHairlineSand, RoundedCornerShape(18.dp))
                    .clickable(onClick = onTryAgain)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("clarity_try_again_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Play again",
                        tint = StoryForestDeep,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Play Again",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = StoryForestDeep
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1.25f)
                    .heightIn(min = 50.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(StoryForestDeep, StoryForestMid)
                        )
                    )
                    .clickable(onClick = onNextChallenge)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("clarity_next_phrase_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Next Adventure",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = StoryCardIvory
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Next adventure",
                        tint = StoryAmberGlow,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TurtlePowerDial(
    score: Int,
    ringColor: Color
) {
    val sweep by animateFloatAsState(
        targetValue = (score.coerceIn(0, 100) / 100f) * 360f,
        animationSpec = tween(durationMillis = 550),
        label = "turtle_dial_sweep"
    )
    Box(
        modifier = Modifier.size(76.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 8.dp.toPx()
            val inset = stroke / 2f
            drawArc(
                color = StoryRecessedSand,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$score%",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = StoryForestDeep,
                textAlign = TextAlign.Center
            )
            Text(
                text = "TURTLE",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp
                ),
                color = StoryMutedOlive
            )
        }
    }
}

@Composable
private fun MagicWordBubbleChip(
    item: WordClarityFeedback,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (item.isClear) {
        StoryHolyMint.copy(alpha = if (isSelected) 0.26f else 0.14f)
    } else {
        StoryCaramelAccent.copy(alpha = if (isSelected) 0.30f else 0.18f)
    }
    val borderColor = if (item.isClear) StoryHolyMint else StoryCaramelAccent

    Row(
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor.copy(alpha = if (isSelected) 0.95f else 0.50f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = if (item.isClear) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = if (item.isClear) "Caught word" else "Tap to hear Holy Moly",
            tint = if (item.isClear) StoryHolyMint else StoryForestDeep,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = item.word,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = StoryForestInk
        )
    }
}
