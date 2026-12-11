package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ai.BedtimeStoryUiState
import com.example.ai.SavedBedtimeTale
import com.example.ai.StoryChapter
import com.example.ai.StoryChoice
import com.example.ai.StoryHeroCompanion
import com.example.ai.StoryMood
import com.example.ai.StoryWorldTheme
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
import com.example.ui.theme.StoryPapaRose
import com.example.ui.theme.StoryRecessedSand
import com.example.ui.theme.StorySpiderRed

/**
 * Recessed 3D Circular Studio Medallion framing the sculpted 3D Holy Moly storyteller bust,
 * matching the concentric raised porcelain bezel & warm caramel cast shadow of the reference design.
 */
@Composable
internal fun HolyMoly3DMedallion(
    isSpeaking: Boolean,
    isLiveActive: Boolean,
    reducedMotion: Boolean,
    size: Dp = 152.dp
) {
    val floatScale = if (isSpeaking && !reducedMotion) {
        val pulse = rememberInfiniteTransition(label = "hm_3d_pulse")
        pulse.animateFloat(
            initialValue = 0.99f,
            targetValue = 1.035f,
            animationSpec = infiniteRepeatable(
                animation = tween(900),
                repeatMode = RepeatMode.Reverse
            ),
            label = "hm_3d_scale"
        ).value
    } else {
        1f
    }

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = floatScale
                scaleY = floatScale
            },
        contentAlignment = Alignment.Center
    ) {
        // Multi-layer 3D sculpted bezel ring (specular ivory top-left, warm caramel cast shadow bottom-right)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = this.size.minDimension / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            // Soft warm ambient cast shadow offset down-right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        StoryCaramelShadow.copy(alpha = 0.44f),
                        StoryCaramelShadow.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = center + Offset(4.dp.toPx(), 9.dp.toPx()),
                    radius = radius * 1.04f
                ),
                radius = radius * 1.04f,
                center = center + Offset(4.dp.toPx(), 9.dp.toPx())
            )

            // Outer sculpted ring lip
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFDF8), StoryRecessedSand, StoryCaramelShadow.copy(alpha = 0.72f)),
                    start = Offset(0f, 0f),
                    end = Offset(this.size.width, this.size.height)
                ),
                radius = radius - 3.dp.toPx(),
                center = center
            )

            // Inner recessed studio cavity well
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(StoryCaramelShadow.copy(alpha = 0.55f), StoryCanvasIvory, Color(0xFFFFFDF8)),
                    start = Offset(0f, 0f),
                    end = Offset(this.size.width, this.size.height)
                ),
                radius = radius - 10.dp.toPx(),
                center = center
            )

            // Live speaking / active halo hairline
            if (isSpeaking || isLiveActive) {
                drawCircle(
                    color = if (isLiveActive) StoryHolyMint else StoryCaramelAccent,
                    radius = radius - 6.dp.toPx(),
                    center = center,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        // Sculpted 3D Holy Moly Bust Portrait inside the recessed cavity
        AsyncImage(
            model = R.drawable.img_holy_moly_story_3d_sculpt_1797018458840,
            contentDescription = "3D Holy Moly in Forest Velvet Bedtime Storyteller Costume",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size - 24.dp)
                .clip(CircleShape)
                .border(1.2.dp, Color(0xFFFFFDF8).copy(alpha = 0.85f), CircleShape)
        )
    }
}

/**
 * Sculpted 3D tactile amber-caramel orb button (echoing the top-right dial sphere on the reference UI).
 */
@Composable
internal fun SculptedAmberOrbButton(
    isActive: Boolean,
    contentDescription: String,
    testTagName: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .shadow(
                elevation = if (isActive) 10.dp else 7.dp,
                shape = CircleShape,
                ambientColor = StoryCaramelShadow,
                spotColor = StoryCaramelShadow
            )
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = if (isActive) {
                        listOf(Color(0xFF7BE8D8), StoryHolyMint, StoryForestDeep)
                    } else {
                        listOf(Color(0xFFFFE7C2), StoryCaramelAccent, Color(0xFFB5773E))
                    },
                    center = Offset(34f, 28f),
                    radius = 96f
                )
            )
            .border(1.2.dp, Color(0xFFFFFBF2).copy(alpha = 0.78f), CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTagName),
        contentAlignment = Alignment.Center
    ) {
        icon()
    }
}

/**
 * Subtle engraved 3-line industrial-design detail flanking the 3D medallion.
 */
@Composable
internal fun EngravedTriHairlines(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(3) { idx ->
            Box(
                modifier = Modifier
                    .width(if (idx == 1) 24.dp else 18.dp)
                    .height(1.4.dp)
                    .clip(CircleShape)
                    .background(StoryHairlineSand)
            )
        }
    }
}

/**
 * Clean, uncluttered luxury Story Builder panel:
 * - Single horizontal scrollable Cast row (Zayn Adam + Spider-Man + Papa Pig pre-selected)
 * - Clean horizontal Forest-Slate World cards with golden numerals (01..06)
 * - Recessed 3-segment Mood bar
 * - Single tidy optional Magic Wish field
 */
@Composable
internal fun TidyBedtimeBuilderPanel(
    state: BedtimeStoryUiState,
    onToggleCompanion: (StoryHeroCompanion) -> Unit,
    onSelectWorld: (StoryWorldTheme) -> Unit,
    onSelectMood: (StoryMood) -> Unit,
    onUpdateWish: (String) -> Unit,
    onOpenSavedTale: (SavedBedtimeTale) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Cast Strip (Single tidy horizontal row — zero vertical bloat)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "STAR CAST",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    ),
                    color = StoryMutedOlive
                )
                Text(
                    text = "Zayn Adam + ${state.selectedCompanions.size} friends",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = StoryForestInk
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Always-on Zayn Adam Hero Pill
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(StoryForestDeep)
                        .border(1.2.dp, StoryAmberGlow.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        .padding(start = 6.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    AsyncImage(
                        model = R.drawable.img_avatar_zayn,
                        contentDescription = "Zayn Adam Star Hero",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, StoryAmberGlow, CircleShape)
                    )
                    Text(
                        text = "Zayn Adam",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = StoryCardIvory
                    )
                }

                // Co-Star Toggle Pills (Spider-Man & Papa Pig pre-selected)
                StoryHeroCompanion.entries.forEach { buddy ->
                    val selected = buddy in state.selectedCompanions
                    val bg by animateColorAsState(
                        targetValue = if (selected) StoryForestDeep else StoryCardIvory,
                        label = "cast_bg_${buddy.name}"
                    )
                    val borderCol = when {
                        selected && buddy == StoryHeroCompanion.SPIDER_MAN -> StorySpiderRed
                        selected && buddy == StoryHeroCompanion.PAPA_PIG -> StoryPapaRose
                        selected -> StoryAmberGlow
                        else -> StoryHairlineSand
                    }
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(bg)
                            .border(if (selected) 1.5.dp else 1.dp, borderCol, RoundedCornerShape(16.dp))
                            .clickable { onToggleCompanion(buddy) }
                            .padding(horizontal = 12.dp)
                            .testTag("story_buddy_${buddy.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = buddy.emoji, fontSize = 15.sp)
                        Text(
                            text = buddy.displayName,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) StoryCardIvory else StoryForestInk
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = StoryAmberGlow,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Story World Horizontal Gallery (Forest-Slate Cards with Golden Numerals 01..06)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "FAIRY-TALE WORLD",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    ),
                    color = StoryMutedOlive
                )
                Text(
                    text = state.selectedWorld.displayName,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = StoryForestInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StoryWorldTheme.entries.forEachIndexed { idx, world ->
                    val selected = world == state.selectedWorld
                    Column(
                        modifier = Modifier
                            .width(148.dp)
                            .height(104.dp)
                            .shadow(
                                elevation = if (selected) 9.dp else 3.dp,
                                shape = RoundedCornerShape(22.dp),
                                ambientColor = StoryCaramelShadow,
                                spotColor = StoryForestDeep
                            )
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (selected) StoryForestDeep else StoryCardIvory)
                            .border(
                                width = if (selected) 1.6.dp else 1.dp,
                                color = if (selected) StoryAmberGlow else StoryHairlineSand,
                                shape = RoundedCornerShape(22.dp)
                            )
                            .clickable { onSelectWorld(world) }
                            .padding(12.dp)
                            .testTag("story_world_${world.name.lowercase()}"),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "0${idx + 1}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.8.sp
                                ),
                                color = if (selected) StoryAmberGlow else StoryCaramelShadow
                            )
                            Text(text = world.emoji, fontSize = 18.sp)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = world.displayName,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (selected) StoryCardIvory else StoryForestInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = world.subtitle,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (selected) StoryCardIvory.copy(alpha = 0.72f) else StoryMutedOlive,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 3. Recessed Tactile 3-Segment Mood Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(StoryRecessedSand)
                .border(1.dp, StoryHairlineSand, RoundedCornerShape(20.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            StoryMood.entries.forEach { mood ->
                val selected = mood == state.selectedMood
                val shortName = when (mood) {
                    StoryMood.COZY_SLEEPY -> "Sleepy"
                    StoryMood.SILLY_GIGGLY -> "Giggly"
                    StoryMood.HEROIC_FAIRY_TALE -> "Heroic"
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) StoryForestDeep else Color.Transparent)
                        .clickable { onSelectMood(mood) }
                        .testTag("story_mood_${mood.name.lowercase()}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = mood.emoji, fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = shortName,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) StoryAmberGlow else StoryForestInk
                    )
                }
            }
        }

        // 4. Clean Single-Line Optional Magic Wish Field
        OutlinedTextField(
            value = state.customWish,
            onValueChange = onUpdateWish,
            placeholder = {
                Text(
                    text = "Optional wish: flying dinosaur, rainbow web, golden boots…",
                    color = StoryMutedOlive.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = StoryForestDeep,
                unfocusedBorderColor = StoryHairlineSand,
                focusedTextColor = StoryForestInk,
                unfocusedTextColor = StoryForestInk,
                cursorColor = StoryForestDeep,
                focusedContainerColor = StoryCardIvory,
                unfocusedContainerColor = StoryCardIvory
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("bedtime_wish_input")
        )

        // 5. Tonight's Saved Tales (only when user has generated stories)
        if (state.savedTales.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "TONIGHT'S LIBRARY",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    ),
                    color = StoryMutedOlive
                )
                state.savedTales.forEach { tale ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(StoryCardIvory)
                            .border(1.dp, StoryHairlineSand, RoundedCornerShape(18.dp))
                            .clickable { onOpenSavedTale(tale) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = tale.world.emoji, fontSize = 18.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tale.title,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = StoryForestInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${tale.chapters.size} chapters • Tap to reopen",
                                style = MaterialTheme.typography.labelSmall,
                                color = StoryMutedOlive
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(StoryForestDeep),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Open saved story",
                                tint = StoryAmberGlow,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun BedtimeStoryLoadingCard(hint: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(24.dp), ambientColor = StoryCaramelShadow)
            .clip(RoundedCornerShape(24.dp))
            .background(StoryForestDeep)
            .border(1.2.dp, StoryAmberGlow.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
            .padding(horizontal = 18.dp, vertical = 18.dp)
            .testTag("bedtime_story_loading"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CircularProgressIndicator(
            color = StoryAmberGlow,
            trackColor = StoryCardIvory.copy(alpha = 0.16f),
            strokeWidth = 3.dp,
            modifier = Modifier.size(34.dp)
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = hint,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = StoryAmberGlow
            )
            Text(
                text = "Zayn Adam, Spider-Man & Papa Pig are getting ready…",
                style = MaterialTheme.typography.labelSmall,
                color = StoryCardIvory.copy(alpha = 0.78f)
            )
        }
    }
}

/**
 * Right-Screen Inspired Sculpted Forest-to-Ivory Wave Storybook Reader!
 * Features a deep forest-slate header with golden chapter numerals transitioning via
 * a sculpted 3D cream-sand wave ridge into an ultra-clean alabaster reading sheet.
 */
@Composable
internal fun TidyBedtimeReaderPanel(
    state: BedtimeStoryUiState,
    chapter: StoryChapter,
    onSelectChapterIndex: (Int) -> Unit,
    onChooseBranch: (StoryChoice) -> Unit,
    onSubmitCustomTwist: (String) -> Unit,
    onRequestSleepyEnding: () -> Unit,
    onNewStory: () -> Unit
) {
    var twistText by remember(chapter.chapterNumber) { mutableStateOf("") }
    val isViewingLatest = state.viewingChapterIndex == state.activeChapters.lastIndex

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Sculpted Forest-Header + 3D Wave Ridge + Alabaster Reading Sheet Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = StoryCaramelShadow,
                    spotColor = StoryForestDeep
                )
                .clip(RoundedCornerShape(28.dp))
                .background(StoryCardIvory)
                .border(1.2.dp, StoryHairlineSand, RoundedCornerShape(28.dp))
                .testTag("bedtime_story_page")
        ) {
            // Deep Forest Slate Theater Header (echoing the right reference screen!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StoryForestDeep)
                    .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "0${chapter.chapterNumber} / 0${StoryChapter.MAX_STORY_CHAPTERS}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp
                        ),
                        color = StoryAmberGlow
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (1..StoryChapter.MAX_STORY_CHAPTERS).forEach { num ->
                            val idx = state.activeChapters.indexOfFirst { it.chapterNumber == num }
                            val unlocked = idx >= 0
                            val current = idx == state.viewingChapterIndex
                            Box(
                                modifier = Modifier
                                    .size(if (current) 10.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            current -> StoryAmberGlow
                                            unlocked -> StoryCardIvory.copy(alpha = 0.65f)
                                            else -> StoryCardIvory.copy(alpha = 0.22f)
                                        }
                                    )
                                    .clickable(enabled = unlocked) {
                                        if (idx >= 0) onSelectChapterIndex(idx)
                                    }
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(StoryForestMid)
                                .border(1.dp, StoryAmberGlow.copy(alpha = 0.35f), CircleShape)
                                .clickable { onNewStory() }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("bedtime_new_story_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "New story",
                                    tint = StoryAmberGlow,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "New",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = StoryCardIvory
                                )
                            }
                        }
                    }
                }

                Text(
                    text = chapter.storyTitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = StoryCardIvory.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = chapter.chapterTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = StoryCardIvory
                )

                if (chapter.soundEffectCue.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(StoryForestMid)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = chapter.soundEffectCue,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = StoryAmberGlow,
                            maxLines = 1
                        )
                    }
                }
            }

            // Sculpted 3D Cream-Sand Ridge Transition (echoing the right reference phone's sculptural peaks!)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .background(StoryForestDeep)
            ) {
                val w = size.width
                val h = size.height
                // Back caramel shadow ridge
                val backRidge = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, h * 0.62f)
                    cubicTo(w * 0.22f, h * 0.12f, w * 0.36f, h * 0.85f, w * 0.56f, h * 0.36f)
                    cubicTo(w * 0.76f, h * 0.05f, w * 0.88f, h * 0.68f, w, h * 0.42f)
                    lineTo(w, h)
                    close()
                }
                drawPath(
                    path = backRidge,
                    brush = Brush.verticalGradient(
                        listOf(StoryCaramelShadow.copy(alpha = 0.75f), StoryRecessedSand)
                    )
                )
                // Front clean ivory ridge
                val frontRidge = Path().apply {
                    moveTo(0f, h)
                    lineTo(0f, h * 0.78f)
                    cubicTo(w * 0.25f, h * 0.36f, w * 0.46f, h * 0.94f, w * 0.68f, h * 0.52f)
                    cubicTo(w * 0.84f, h * 0.22f, w * 0.94f, h * 0.72f, w, h * 0.66f)
                    lineTo(w, h)
                    close()
                }
                drawPath(path = frontRidge, color = StoryCardIvory)
            }

            // Crisp Editorial Alabaster Reading Sheet
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                chapter.narrationParagraphs.forEachIndexed { idx, paragraph ->
                    val isSpokenNow = state.isNarratingAloud && state.activeParagraphIndex == idx
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSpokenNow) StoryRecessedSand else Color.Transparent)
                            .padding(
                                horizontal = if (isSpokenNow) 12.dp else 0.dp,
                                vertical = if (isSpokenNow) 8.dp else 0.dp
                            )
                    ) {
                        Text(
                            text = paragraph,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 16.sp,
                                lineHeight = 25.sp,
                                fontWeight = if (isSpokenNow) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = StoryForestInk
                        )
                    }
                }

                // Clean Minimal Character Quote Callout
                if (chapter.characterQuoteLine.isNotBlank()) {
                    val accent = when {
                        chapter.characterQuoteSpeaker.contains("Spider", ignoreCase = true) -> StorySpiderRed
                        chapter.characterQuoteSpeaker.contains("Pig", ignoreCase = true) ||
                            chapter.characterQuoteSpeaker.contains("Peppa", ignoreCase = true) -> StoryPapaRose
                        else -> StoryHolyMint
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(StoryCanvasIvory)
                            .border(1.dp, StoryHairlineSand, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.5.dp)
                                .height(38.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = chapter.characterQuoteSpeaker.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.8.sp
                                ),
                                color = accent
                            )
                            Text(
                                text = "\"${chapter.characterQuoteLine}\"",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontStyle = FontStyle.Italic
                                ),
                                color = StoryForestInk
                            )
                        }
                    }
                }
            }
        }

        // Choices OR Cozy Goodnight Tuck-In Finale
        if (chapter.isFinalChapter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(24.dp), ambientColor = StoryCaramelShadow)
                    .clip(RoundedCornerShape(24.dp))
                    .background(StoryForestDeep)
                    .border(1.2.dp, StoryAmberGlow.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                    .padding(18.dp)
                    .testTag("bedtime_goodnight_card"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bedtime,
                        contentDescription = "Goodnight Moon",
                        tint = StoryAmberGlow,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Sweet Dreams, Zayn Adam",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = StoryAmberGlow
                    )
                }
                Text(
                    text = chapter.goodnightBlessing.ifBlank {
                        "Goodnight Zayn Adam, Vapi, and Ummi. Spider-Man, Papa Pig, and Holy Moly wish you the coziest starry dreams."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = StoryCardIvory
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(StoryAmberGlow)
                        .clickable { onNewStory() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Create Another Bedtime Tale",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                        color = StoryForestInk
                    )
                }
            }
        } else if (isViewingLatest && !state.isGenerating) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "WHAT HAPPENS NEXT?",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    ),
                    color = StoryMutedOlive
                )

                chapter.choices.forEachIndexed { idx, choice ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = StoryCaramelShadow)
                            .clip(RoundedCornerShape(18.dp))
                            .background(StoryCardIvory)
                            .border(1.dp, StoryHairlineSand, RoundedCornerShape(18.dp))
                            .clickable { onChooseBranch(choice) }
                            .padding(horizontal = 14.dp, vertical = 11.dp)
                            .testTag("bedtime_choice_$idx"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(StoryRecessedSand),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = choice.emoji, fontSize = 17.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = choice.label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = StoryForestInk
                            )
                            if (choice.teaser.isNotBlank()) {
                                Text(
                                    text = choice.teaser,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StoryMutedOlive
                                )
                            }
                        }
                    }
                }

                // Slim Custom Twist Bar + Sleepy Ending Shortcut
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = twistText,
                        onValueChange = { twistText = it.take(80) },
                        placeholder = {
                            Text(
                                text = "Or add your own story twist…",
                                color = StoryMutedOlive,
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StoryForestDeep,
                            unfocusedBorderColor = StoryHairlineSand,
                            focusedTextColor = StoryForestInk,
                            unfocusedTextColor = StoryForestInk,
                            cursorColor = StoryForestDeep,
                            focusedContainerColor = StoryCardIvory,
                            unfocusedContainerColor = StoryCardIvory
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bedtime_custom_twist_input")
                    )
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(if (twistText.isNotBlank()) StoryForestDeep else StoryRecessedSand)
                            .clickable(enabled = twistText.isNotBlank()) {
                                val submitted = twistText.trim()
                                twistText = ""
                                onSubmitCustomTwist(submitted)
                            }
                            .testTag("bedtime_custom_twist_send"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send custom twist",
                            tint = if (twistText.isNotBlank()) StoryAmberGlow else StoryMutedOlive,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(StoryRecessedSand)
                        .border(1.dp, StoryHairlineSand, RoundedCornerShape(16.dp))
                        .clickable { onRequestSleepyEnding() }
                        .testTag("bedtime_sleepy_ending_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = "Sleepy goodnight ending",
                            tint = StoryForestDeep,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "Wrap Up with a Cozy Goodnight Ending",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = StoryForestDeep
                        )
                    }
                }
            }
        }
    }
}
