package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AdamMagicProgress
import com.example.ai.MagicGiftReward
import com.example.ai.VocabLevel
import com.example.ai.VocabWordPair
import com.example.ai.WordMatchRoundState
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
import com.example.ui.theme.StorySpiderRed

/**
 * Interactive Vocabulary Word-Matching Game Section:
 * - Level selector strip with AI "+ New Level" creator
 * - Combo/progress bar + Magic Hint Wand + Replay
 * - Tactile two-column Picture Clue <-> Glowing Word matching board
 * - Collectible Treasure Gift Shelf showing unlocked gifts & upcoming mystery boxes
 */
@Composable
internal fun MagicWordMatchSection(
    levels: List<VocabLevel>,
    activeLevel: VocabLevel,
    round: WordMatchRoundState,
    progress: AdamMagicProgress,
    isGeneratingLevel: Boolean,
    onSelectLevel: (String) -> Unit,
    onGenerateBonusLevel: () -> Unit,
    onTapClueTile: (String) -> Unit,
    onTapWordTile: (String) -> Unit,
    onUseHintWand: () -> Unit,
    onReplayLevel: () -> Unit,
    onTapUnlockedGift: (MagicGiftReward) -> Unit
) {
    val pairById = activeLevel.pairs.associateBy { it.id }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Progressive Level Selector + AI Bonus Level Generator
        VocabLevelSelectorStrip(
            levels = levels,
            activeLevelId = activeLevel.id,
            completedIds = progress.completedLevelIds,
            isGenerating = isGeneratingLevel,
            onSelectLevel = onSelectLevel,
            onGenerateBonusLevel = onGenerateBonusLevel
        )

        // 2. Active Round Stage Card (Progress, Combo, Cheer, Hint Wand & Board)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(30.dp),
                    ambientColor = StoryCaramelShadow.copy(alpha = 0.28f),
                    spotColor = StoryCaramelShadow.copy(alpha = 0.34f)
                )
                .clip(RoundedCornerShape(30.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(StoryCardIvory, StoryCanvasIvory)
                    )
                )
                .border(1.5.dp, ClayVanillaLight.copy(alpha = 0.9f), RoundedCornerShape(30.dp))
                .padding(16.dp)
                .testTag("word_match_board_card"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Level title, match progress & combo streak
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = activeLevel.emoji, fontSize = 24.sp)
                    Column {
                        Text(
                            text = "${activeLevel.themeTag.uppercase()} • ${activeLevel.title}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = StoryForestInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${round.matchedIds.size} of ${activeLevel.pairs.size} matched • Prize: ${activeLevel.gift.emoji}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StoryMutedOlive
                        )
                    }
                }

                if (round.comboCount >= 2) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(StoryCaramelAccent.copy(alpha = 0.22f))
                            .border(1.dp, StoryCaramelAccent, RoundedCornerShape(99.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = StoryCaramelAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "x${round.comboCount}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = StoryForestInk
                        )
                    }
                }
            }

            // Progress bar
            val fraction = if (activeLevel.pairs.isNotEmpty()) {
                round.matchedIds.size.toFloat() / activeLevel.pairs.size.toFloat()
            } else 0f
            LinearProgressIndicator(
                progress = { fraction.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = StoryHolyMint,
                trackColor = StoryRecessedSand
            )

            // Cheer Banner + Hint Wand + Replay
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(StoryRecessedSand.copy(alpha = 0.72f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = round.lastCheerLine,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = StoryForestInk,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(StoryAmberGlow.copy(alpha = 0.30f))
                        .border(1.dp, StoryAmberGlow, CircleShape)
                        .clickable(onClick = onUseHintWand)
                        .testTag("word_match_hint_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🪄", fontSize = 18.sp)
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(StoryCardIvory)
                        .border(1.dp, StoryHairlineSand, CircleShape)
                        .clickable(onClick = onReplayLevel)
                        .testTag("word_match_replay_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Shuffle level",
                        tint = StoryForestDeep,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            // Two-Column Tactile Matching Board
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Left Column: Picture + Fun Clue Cards
                Column(
                    modifier = Modifier.weight(1.08f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "PICTURES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                            fontSize = 10.sp
                        ),
                        color = StoryMutedOlive,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    round.shuffledClueIds.forEach { id ->
                        val pair = pairById[id] ?: return@forEach
                        ClueMatchTile(
                            pair = pair,
                            isSelected = round.selectedClueId == id,
                            isMatched = id in round.matchedIds,
                            isWrong = round.wrongPair?.first == id,
                            isHinted = round.hintedPairId == id,
                            onClick = { onTapClueTile(id) }
                        )
                    }
                }

                // Right Column: Magic English Word Cards
                Column(
                    modifier = Modifier.weight(0.92f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "WORDS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                            fontSize = 10.sp
                        ),
                        color = StoryMutedOlive,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    round.shuffledWordIds.forEach { id ->
                        val pair = pairById[id] ?: return@forEach
                        WordMatchTile(
                            pair = pair,
                            isSelected = round.selectedWordId == id,
                            isMatched = id in round.matchedIds,
                            isWrong = round.wrongPair?.second == id,
                            isHinted = round.hintedPairId == id,
                            onClick = { onTapWordTile(id) }
                        )
                    }
                }
            }
        }

        // 3. Collectible Treasure Gift Shelf
        AdamGiftTreasureShelf(
            levels = levels,
            unlockedGifts = progress.unlockedGifts,
            onTapUnlockedGift = onTapUnlockedGift
        )
    }
}

@Composable
private fun VocabLevelSelectorStrip(
    levels: List<VocabLevel>,
    activeLevelId: String,
    completedIds: Set<String>,
    isGenerating: Boolean,
    onSelectLevel: (String) -> Unit,
    onGenerateBonusLevel: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        levels.forEach { level ->
            val selected = level.id == activeLevelId
            val completed = level.id in completedIds

            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        when {
                            selected -> StoryForestDeep
                            completed -> StoryHolyMint.copy(alpha = 0.16f)
                            else -> StoryCardIvory
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = when {
                            selected -> StoryAmberGlow.copy(alpha = 0.65f)
                            completed -> StoryHolyMint.copy(alpha = 0.55f)
                            else -> StoryHairlineSand
                        },
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable { onSelectLevel(level.id) }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("vocab_level_${level.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = level.emoji, fontSize = 16.sp)
                Text(
                    text = if (completed) "★ Lvl ${level.levelNumber}" else "Lvl ${level.levelNumber}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (selected) StoryCardIvory else StoryForestInk
                )
            }
        }

        // AI Bonus Level Generator Pill
        Row(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(StoryAmberGlow.copy(alpha = 0.25f))
                .border(1.dp, StoryCaramelAccent, RoundedCornerShape(18.dp))
                .clickable(enabled = !isGenerating, onClick = onGenerateBonusLevel)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("vocab_generate_level_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isGenerating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = StoryForestDeep,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "Create new word level",
                    tint = StoryForestDeep,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = if (isGenerating) "Making…" else "+ New Level",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = StoryForestDeep
            )
        }
    }
}

@Composable
private fun ClueMatchTile(
    pair: VocabWordPair,
    isSelected: Boolean,
    isMatched: Boolean,
    isWrong: Boolean,
    isHinted: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = when {
            isSelected || isHinted -> 1.03f
            isMatched -> 0.97f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
        label = "clue_tile_scale"
    )
    val bg by animateColorAsState(
        targetValue = when {
            isMatched -> StoryHolyMint.copy(alpha = 0.20f)
            isWrong -> StorySpiderRed.copy(alpha = 0.18f)
            isSelected -> StoryForestDeep
            isHinted -> StoryAmberGlow.copy(alpha = 0.35f)
            else -> ClayVanillaLight
        },
        animationSpec = tween(160),
        label = "clue_tile_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isMatched -> StoryHolyMint
            isWrong -> StorySpiderRed
            isSelected -> StoryAmberGlow
            isHinted -> StoryCaramelAccent
            else -> StoryHairlineSand
        },
        animationSpec = tween(160),
        label = "clue_tile_border"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (isSelected) 8.dp else if (isMatched) 1.dp else 4.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = StoryCaramelShadow.copy(alpha = 0.22f)
            )
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(if (isSelected || isHinted || isWrong) 2.dp else 1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable(enabled = !isMatched, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag("clue_tile_${pair.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = pair.emoji, fontSize = 26.sp)
        Text(
            text = pair.clue,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                lineHeight = 16.sp
            ),
            color = if (isSelected) StoryCardIvory else StoryForestInk,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (isMatched) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Matched",
                tint = StoryHolyMint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun WordMatchTile(
    pair: VocabWordPair,
    isSelected: Boolean,
    isMatched: Boolean,
    isWrong: Boolean,
    isHinted: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = when {
            isSelected || isHinted -> 1.03f
            isMatched -> 0.97f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
        label = "word_tile_scale"
    )
    val bg by animateColorAsState(
        targetValue = when {
            isMatched -> StoryHolyMint.copy(alpha = 0.20f)
            isWrong -> StorySpiderRed.copy(alpha = 0.18f)
            isSelected -> StoryForestDeep
            isHinted -> StoryAmberGlow.copy(alpha = 0.35f)
            else -> StoryRecessedSand.copy(alpha = 0.85f)
        },
        animationSpec = tween(160),
        label = "word_tile_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isMatched -> StoryHolyMint
            isWrong -> StorySpiderRed
            isSelected -> StoryAmberGlow
            isHinted -> StoryCaramelAccent
            else -> StoryHairlineSand
        },
        animationSpec = tween(160),
        label = "word_tile_border"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (isSelected) 8.dp else if (isMatched) 1.dp else 4.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = StoryCaramelShadow.copy(alpha = 0.22f)
            )
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(if (isSelected || isHinted || isWrong) 2.dp else 1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable(enabled = !isMatched, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("word_tile_${pair.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = pair.word,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = if (isSelected) StoryCardIvory else StoryForestDeep,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = if (isMatched) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = if (isMatched) "Matched word" else "Hear word",
            tint = when {
                isMatched -> StoryHolyMint
                isSelected -> StoryAmberGlow
                else -> StoryMutedOlive
            },
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun AdamGiftTreasureShelf(
    levels: List<VocabLevel>,
    unlockedGifts: List<MagicGiftReward>,
    onTapUnlockedGift: (MagicGiftReward) -> Unit
) {
    val unlockedById = unlockedGifts.associateBy { it.id }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(StoryCardIvory)
            .border(1.dp, StoryHairlineSand, RoundedCornerShape(24.dp))
            .padding(14.dp)
            .testTag("gift_treasure_shelf"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "ADAM'S GIFT TREASURE CHEST",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                ),
                color = StoryMutedOlive
            )
            Text(
                text = "${unlockedGifts.size} unlocked",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = StoryHolyMint
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Show all unlocked gifts (including Quest gifts) first, then locked level mystery boxes
            val displayedIds = mutableSetOf<String>()
            unlockedGifts.forEach { gift ->
                displayedIds.add(gift.id)
                GiftShelfSlot(
                    emoji = gift.emoji,
                    label = gift.name,
                    unlocked = true,
                    onClick = { onTapUnlockedGift(gift) }
                )
            }
            levels.forEach { level ->
                if (level.gift.id !in displayedIds && level.gift.id !in unlockedById) {
                    GiftShelfSlot(
                        emoji = "🎁",
                        label = "Lvl ${level.levelNumber}",
                        unlocked = false,
                        onClick = null
                    )
                }
            }
        }
    }
}

@Composable
private fun GiftShelfSlot(
    emoji: String,
    label: String,
    unlocked: Boolean,
    onClick: (() -> Unit)?
) {
    Column(
        modifier = Modifier
            .width(86.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (unlocked) StoryAmberGlow.copy(alpha = 0.22f) else StoryCanvasIvory)
            .border(
                width = 1.dp,
                color = if (unlocked) StoryCaramelAccent.copy(alpha = 0.7f) else StoryHairlineSand,
                shape = RoundedCornerShape(18.dp)
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = emoji,
            fontSize = 28.sp,
            modifier = Modifier.graphicsLayer { alpha = if (unlocked) 1f else 0.55f }
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (unlocked) FontWeight.ExtraBold else FontWeight.Medium,
                fontSize = 10.sp
            ),
            color = if (unlocked) StoryForestInk else StoryMutedOlive,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
