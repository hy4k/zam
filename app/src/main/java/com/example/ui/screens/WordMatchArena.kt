package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ai.AdamMagicUiState
import com.example.ai.MagicGiftReward
import com.example.ai.VocabLevel
import com.example.ai.VocabWordPair
import com.example.ui.components.ClayTextOnLight
import com.example.ui.components.Text3D
import com.example.ui.theme.ClayAqua
import com.example.ui.theme.ClayAquaDeep
import com.example.ui.theme.ClayCoral
import com.example.ui.theme.ClayCoralDeep
import com.example.ui.theme.ClayDeepTealInk
import com.example.ui.theme.ClayHoney
import com.example.ui.theme.ClayHoneyDeep
import com.example.ui.theme.ClayMutedInk
import com.example.ui.theme.ClayPeach
import com.example.ui.theme.ClaySage
import com.example.ui.theme.ClaySageDeep
import com.example.ui.theme.ClayTealShadow
import com.example.ui.theme.ClayTextCream
import com.example.ui.theme.ClayVanillaLight
import com.example.ui.theme.VibrantViolet
import com.example.ui.theme.claymorphic

/**
 * Redesigned Word Match Arena matching the claymorphic family arcade style.
 * Strict 1-line text rule throughout — zero multi-line paragraphs or storybook clutter.
 */
@Composable
fun WordMatchArena(
    state: AdamMagicUiState,
    reducedMotion: Boolean,
    onSelectLevel: (String) -> Unit,
    onGenerateBonusLevel: () -> Unit,
    onTapClue: (String) -> Unit,
    onTapWord: (String) -> Unit,
    onSpeakWord: (String) -> Unit,
    onUseHint: () -> Unit,
    onReplayLevel: () -> Unit,
    onUnwrapGift: () -> Unit,
    onDismissGiftAndAdvance: () -> Unit,
    onTapUnlockedGift: (MagicGiftReward) -> Unit,
    onToggleSound: () -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val activeLevel = state.activeLevel
    val round = state.wordMatch
    val pairById = remember(activeLevel) { activeLevel.pairs.associateBy { it.id } }
    var showGiftShelf by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("word_match_arena"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Compact Level Strip + AI Generator + Gift Shelf + Sound Toggle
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
                    state.levels.forEach { level ->
                        val selected = level.id == activeLevel.id
                        val completed = level.id in state.progress.completedLevelIds
                        LevelPill(
                            level = level,
                            selected = selected,
                            completed = completed,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectLevel(level.id)
                            }
                        )
                    }

                    // AI "+AI" Bonus Level Pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .height(38.dp)
                            .claymorphic(
                                cornerRadius = 15.dp,
                                surfaceColor = VibrantViolet,
                                elevation = 5.dp,
                                ledgeDepth = 2.5.dp
                            )
                            .clickable(enabled = !state.isGeneratingLevel) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onGenerateBonusLevel()
                            }
                            .padding(horizontal = 10.dp)
                            .testTag("word_match_ai_level_button")
                    ) {
                        if (state.isGeneratingLevel) {
                            CircularProgressIndicator(
                                color = ClayTextCream,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Generate bonus AI level",
                                tint = ClayTextCream,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = "+AI",
                            color = ClayTextCream,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.5.sp,
                            maxLines = 1
                        )
                    }
                }

                // Gift Shelf Counter Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .claymorphic(
                            cornerRadius = 15.dp,
                            surfaceColor = ClayHoney,
                            elevation = 5.dp,
                            ledgeDepth = 2.5.dp
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showGiftShelf = true
                        }
                        .padding(horizontal = 9.dp)
                        .testTag("word_match_gift_shelf_button")
                ) {
                    Text(text = "🎁", fontSize = 13.sp)
                    Text(
                        text = "${state.progress.unlockedGifts.size}",
                        color = ClayTextCream,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }

                // Sound Toggle Circle
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .claymorphic(
                            cornerRadius = 19.dp,
                            surfaceColor = if (state.soundEnabled) ClayAqua else ClayPeach,
                            elevation = 5.dp,
                            ledgeDepth = 2.5.dp
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleSound()
                        }
                        .testTag("word_match_sound_toggle")
                ) {
                    Icon(
                        imageVector = if (state.soundEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = if (state.soundEnabled) "Mute word sounds" else "Unmute word sounds",
                        tint = if (state.soundEnabled) ClayTextCream else ClayDeepTealInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Optional 1-line Error Pill
            state.errorMessage?.let { msg ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .claymorphic(
                            cornerRadius = 14.dp,
                            surfaceColor = Color(0xFFFFEAE4),
                            elevation = 4.dp,
                            ledgeDepth = 2.dp
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = msg,
                        color = ClayCoralDeep,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Dismiss error",
                        tint = ClayCoralDeep,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable(onClick = onClearError)
                    )
                }
            }

            // 2. Slim Stage HUD + Progress + Hint & Shuffle
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .claymorphic(
                        cornerRadius = 26.dp,
                        surfaceColor = ClayVanillaLight,
                        elevation = 10.dp,
                        shadowTint = ClayTealShadow,
                        ledgeDepth = 4.dp
                    )
                    .padding(12.dp)
                    .testTag("word_match_board_card"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = activeLevel.emoji, fontSize = 20.sp)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ClayTextOnLight(
                                text = activeLevel.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                ),
                                textColor = ClayDeepTealInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Text(
                                text = "${round.matchedIds.size}/${activeLevel.pairs.size}",
                                color = ClayMutedInk,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp,
                                maxLines = 1
                            )
                            if (round.comboCount >= 2) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ClayCoral.copy(alpha = 0.20f))
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = ClayCoralDeep,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "x${round.comboCount}",
                                        color = ClayCoralDeep,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.5.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        val fraction = if (activeLevel.pairs.isNotEmpty()) {
                            round.matchedIds.size.toFloat() / activeLevel.pairs.size.toFloat()
                        } else 0f
                        LinearProgressIndicator(
                            progress = { fraction.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(99.dp)),
                            color = ClaySage,
                            trackColor = ClayPeach
                        )
                    }

                    // Hint Wand Button
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .claymorphic(
                                cornerRadius = 20.dp,
                                surfaceColor = ClayHoney,
                                elevation = 5.dp,
                                ledgeDepth = 2.5.dp
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUseHint()
                            }
                            .testTag("word_match_hint_button")
                    ) {
                        Text(text = "🪄", fontSize = 16.sp)
                    }

                    // Shuffle Button
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .claymorphic(
                                cornerRadius = 20.dp,
                                surfaceColor = ClayPeach,
                                elevation = 5.dp,
                                ledgeDepth = 2.5.dp
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onReplayLevel()
                            }
                            .testTag("word_match_replay_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Shuffle words",
                            tint = ClayDeepTealInk,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                // Crisp 1-line cheer pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ClayPeach.copy(alpha = 0.65f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = round.lastCheerLine,
                        color = ClayDeepTealInk,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // 3. Two-Column Tactile Matching Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1.06f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        round.shuffledClueIds.forEach { id ->
                            val pair = pairById[id] ?: return@forEach
                            ArenaClueTile(
                                pair = pair,
                                isSelected = round.selectedClueId == id,
                                isMatched = id in round.matchedIds,
                                isWrong = round.wrongPair?.first == id,
                                isHinted = round.hintedPairId == id,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onTapClue(id)
                                }
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(0.94f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        round.shuffledWordIds.forEach { id ->
                            val pair = pairById[id] ?: return@forEach
                            ArenaWordTile(
                                pair = pair,
                                isSelected = round.selectedWordId == id,
                                isMatched = id in round.matchedIds,
                                isWrong = round.wrongPair?.second == id,
                                isHinted = round.hintedPairId == id,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onTapWord(id)
                                },
                                onSpeak = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSpeakWord(pair.word)
                                }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        // 4. Gift Unwrap Celebration Overlay
        round.pendingGiftToUnwrap?.let { pendingGift ->
            ArenaGiftUnwrapOverlay(
                gift = pendingGift,
                isUnwrapped = round.giftUnwrapped,
                reducedMotion = reducedMotion,
                onUnwrapTap = onUnwrapGift,
                onContinueNextLevel = onDismissGiftAndAdvance
            )
        }
    }

    if (showGiftShelf) {
        GiftShelfDialog(
            unlockedGifts = state.progress.unlockedGifts,
            onDismiss = { showGiftShelf = false },
            onTapGift = onTapUnlockedGift
        )
    }
}

@Composable
private fun LevelPill(
    level: VocabLevel,
    selected: Boolean,
    completed: Boolean,
    onClick: () -> Unit
) {
    val surface = when {
        selected -> ClayAqua
        completed -> Color(0xFFDFF7EB)
        else -> ClayVanillaLight
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .height(38.dp)
            .claymorphic(
                cornerRadius = 15.dp,
                surfaceColor = surface,
                elevation = if (selected) 7.dp else 4.dp,
                ledgeDepth = if (selected) 3.dp else 2.dp
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp)
            .testTag("word_match_level_${level.levelNumber}")
    ) {
        Text(text = level.emoji, fontSize = 14.sp)
        Text(
            text = "L${level.levelNumber}",
            color = if (selected) ClayTextCream else ClayDeepTealInk,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
            maxLines = 1
        )
        if (completed) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Cleared",
                tint = if (selected) ClayTextCream else ClaySageDeep,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

@Composable
private fun ArenaClueTile(
    pair: VocabWordPair,
    isSelected: Boolean,
    isMatched: Boolean,
    isWrong: Boolean,
    isHinted: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            isMatched -> Color(0xFFDDF7EB)
            isWrong -> Color(0xFFFFDDD4)
            isSelected -> Color(0xFFFFECC2)
            isHinted -> Color(0xFFD5F5F7)
            else -> ClayPeach
        },
        animationSpec = tween(160),
        label = "clue_tile_bg_${pair.id}"
    )
    val borderColor = when {
        isMatched -> ClaySage
        isWrong -> ClayCoral
        isSelected -> ClayHoney
        isHinted -> ClayAqua
        else -> Color.Transparent
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .claymorphic(
                cornerRadius = 18.dp,
                surfaceColor = bgColor,
                elevation = if (isSelected || isHinted) 7.dp else 4.dp,
                ledgeDepth = if (isMatched) 1.5.dp else 2.5.dp
            )
            .border(
                width = if (isSelected || isHinted || isWrong || isMatched) 2.dp else 0.dp,
                color = borderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(enabled = !isMatched, onClick = onClick)
            .padding(horizontal = 10.dp)
            .testTag("clue_tile_${pair.id}")
    ) {
        Text(text = pair.emoji, fontSize = 26.sp)
        Text(
            text = pair.clue,
            color = if (isMatched) ClaySageDeep else ClayDeepTealInk,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (isMatched) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Matched",
                tint = ClaySage,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun ArenaWordTile(
    pair: VocabWordPair,
    isSelected: Boolean,
    isMatched: Boolean,
    isWrong: Boolean,
    isHinted: Boolean,
    onClick: () -> Unit,
    onSpeak: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            isMatched -> Color(0xFFDDF7EB)
            isWrong -> Color(0xFFFFDDD4)
            isSelected -> Color(0xFFFFECC2)
            isHinted -> Color(0xFFD5F5F7)
            else -> ClayVanillaLight
        },
        animationSpec = tween(160),
        label = "word_tile_bg_${pair.id}"
    )
    val borderColor = when {
        isMatched -> ClaySage
        isWrong -> ClayCoral
        isSelected -> ClayHoney
        isHinted -> ClayAqua
        else -> Color(0xFFE7DDD1)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .claymorphic(
                cornerRadius = 18.dp,
                surfaceColor = bgColor,
                elevation = if (isSelected || isHinted) 7.dp else 4.dp,
                ledgeDepth = if (isMatched) 1.5.dp else 2.5.dp
            )
            .border(
                width = if (isSelected || isHinted || isWrong || isMatched) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(enabled = !isMatched, onClick = onClick)
            .padding(start = 11.dp, end = 6.dp)
            .testTag("word_tile_${pair.id}")
    ) {
        Text(
            text = pair.word,
            color = if (isMatched) ClaySageDeep else ClayDeepTealInk,
            fontWeight = FontWeight.Black,
            fontSize = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (isMatched) ClaySage.copy(alpha = 0.2f) else ClayAqua.copy(alpha = 0.14f))
                .clickable(onClick = onSpeak)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "Say ${pair.word}",
                tint = if (isMatched) ClaySageDeep else ClayAquaDeep,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun GiftShelfDialog(
    unlockedGifts: List<MagicGiftReward>,
    onDismiss: () -> Unit,
    onTapGift: (MagicGiftReward) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .widthIn(max = 420.dp)
                .heightIn(max = 480.dp)
                .claymorphic(
                    cornerRadius = 26.dp,
                    surfaceColor = ClayVanillaLight,
                    elevation = 16.dp,
                    ledgeDepth = 5.dp
                )
                .padding(16.dp)
                .testTag("word_match_gift_shelf_dialog"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = null,
                        tint = ClayHoneyDeep,
                        modifier = Modifier.size(22.dp)
                    )
                    ClayTextOnLight(
                        text = "Word Gifts (${unlockedGifts.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        textColor = ClayDeepTealInk,
                        maxLines = 1
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close gifts", tint = ClayDeepTealInk)
                }
            }

            if (unlockedGifts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Clear a level to unlock gifts!",
                        color = ClayMutedInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(unlockedGifts, key = { it.id }) { gift ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .claymorphic(
                                    cornerRadius = 16.dp,
                                    surfaceColor = ClayPeach,
                                    elevation = 4.dp,
                                    ledgeDepth = 2.dp
                                )
                                .clickable { onTapGift(gift) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(text = gift.emoji, fontSize = 26.sp)
                            Text(
                                text = gift.name,
                                color = ClayDeepTealInk,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Play gift sound",
                                tint = ClayAquaDeep,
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
private fun ArenaGiftUnwrapOverlay(
    gift: MagicGiftReward,
    isUnwrapped: Boolean,
    reducedMotion: Boolean,
    onUnwrapTap: () -> Unit,
    onContinueNextLevel: () -> Unit
) {
    val giftScale = if (!isUnwrapped && !reducedMotion) {
        val inf = rememberInfiniteTransition(label = "arena_gift_bounce")
        inf.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
            label = "arena_gift_scale"
        ).value
    } else {
        animateFloatAsState(
            targetValue = if (isUnwrapped) 1.08f else 1f,
            animationSpec = spring(dampingRatio = 0.55f, stiffness = 360f),
            label = "arena_gift_open"
        ).value
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99102A2E))
            .padding(20.dp)
            .testTag("gift_unwrap_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .claymorphic(
                    cornerRadius = 30.dp,
                    surfaceColor = ClayVanillaLight,
                    elevation = 18.dp,
                    ledgeDepth = 6.dp
                )
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(ClayHoney.copy(alpha = 0.22f))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = ClayHoneyDeep,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isUnwrapped) "GIFT UNLOCKED!" else "+12 ★",
                    color = ClayHoneyDeep,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }

            Box(
                modifier = Modifier
                    .size(116.dp)
                    .graphicsLayer {
                        scaleX = giftScale
                        scaleY = giftScale
                    }
                    .claymorphic(
                        cornerRadius = 58.dp,
                        surfaceColor = if (isUnwrapped) Color(0xFFFFF2C2) else ClayPeach,
                        elevation = 10.dp,
                        ledgeDepth = 4.dp
                    )
                    .clickable(enabled = !isUnwrapped, onClick = onUnwrapTap)
                    .testTag("gift_box_tap_target"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isUnwrapped) gift.emoji else "🎁",
                    fontSize = 56.sp
                )
            }

            ClayTextOnLight(
                text = if (isUnwrapped) gift.name else "Tap Your Gift!",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                textColor = ClayDeepTealInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .claymorphic(
                        cornerRadius = 18.dp,
                        surfaceColor = if (isUnwrapped) ClaySage else ClayCoral,
                        elevation = 8.dp,
                        ledgeDepth = 3.5.dp
                    )
                    .clickable(onClick = if (isUnwrapped) onContinueNextLevel else onUnwrapTap)
                    .testTag("gift_overlay_cta")
            ) {
                Text3D(
                    text = if (isUnwrapped) "Next Level" else "Open Gift!",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                    depthDp = 1.dp
                )
                if (isUnwrapped) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = ClayTextCream,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
