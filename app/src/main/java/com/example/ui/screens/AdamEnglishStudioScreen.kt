package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ai.AdamMagicUiState
import com.example.ai.MagicGiftReward
import com.example.ai.MagicPlayMode
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.StoryAmberGlow
import com.example.ui.theme.StoryCanvasIvory
import com.example.ui.theme.StoryCaramelAccent
import com.example.ui.theme.StoryCardIvory
import com.example.ui.theme.StoryForestDeep
import com.example.ui.theme.StoryForestInk
import com.example.ui.theme.StoryForestMid
import com.example.ui.theme.StoryHairlineSand
import com.example.ui.theme.StoryHolyMint
import com.example.ui.theme.StoryMutedOlive
import com.example.ui.theme.StoryRecessedSand

/**
 * Holy Moly Magic Page for Zayn Adam featuring two interactive English play adventures:
 * 1. Word Match — Vocabulary word-matching mini-game with levels, combos, points & collectible gifts.
 * 2. Story Quest — Voice-guided interactive storytelling adventure where Adam speaks out loud
 *    to steer Holy Moly through magical quests.
 */
@Composable
fun AdamEnglishStudioScreen(
    uiState: AdamMagicUiState,
    onSelectMode: (MagicPlayMode) -> Unit,
    onToggleSound: () -> Unit,
    onClearError: () -> Unit,
    // Feature 1: Word Match
    onSelectVocabLevel: (String) -> Unit,
    onGenerateBonusLevel: () -> Unit,
    onTapClueTile: (String) -> Unit,
    onTapWordTile: (String) -> Unit,
    onUseHintWand: () -> Unit,
    onReplayVocabLevel: () -> Unit,
    onUnwrapPendingGift: () -> Unit,
    onDismissGiftAndAdvance: () -> Unit,
    onTapUnlockedGift: (MagicGiftReward) -> Unit,
    // Feature 2: Story Quest
    onSelectStoryQuest: (String) -> Unit,
    onRestartStoryQuest: () -> Unit,
    onStartQuestVoice: () -> Unit,
    onStopQuestVoice: () -> Unit,
    onCancelQuestVoice: () -> Unit,
    onSpeakQuestScene: () -> Unit,
    onSpeakMagicWord: (String) -> Unit,
    onSelectSparkIdea: (String) -> Unit,
    onUpdateQuestTypedDraft: (String) -> Unit,
    onSubmitTypedQuestGuide: () -> Unit,
    onOpenBedtimeStories: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val accessibility = LocalKinNestAccessibility.current
    var micPermissionDeniedHint by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micPermissionDeniedHint = false
            onStartQuestVoice()
        } else {
            micPermissionDeniedHint = true
        }
    }

    val requestMicAndListen: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            micPermissionDeniedHint = false
            onStartQuestVoice()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(StoryCanvasIvory, StoryRecessedSand.copy(alpha = 0.65f))
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Clean Top Header Bar
            item {
                MagicPlaygroundHeader(
                    soundEnabled = uiState.soundEnabled,
                    onToggleSound = onToggleSound,
                    onOpenBedtimeStories = onOpenBedtimeStories
                )
            }

            // 2. Points, Stars & Gift Chest HUD
            item {
                MagicClubHudBar(progress = uiState.progress)
            }

            // 3. 2-Mode Switcher (Word Match vs Story Quest)
            item {
                MagicModeSegmentedSwitcher(
                    activeMode = uiState.activeMode,
                    onSelectMode = onSelectMode
                )
            }

            // 4. Optional Notice Banner
            if (micPermissionDeniedHint || uiState.errorMessage != null) {
                item {
                    MagicNoticeBanner(
                        message = uiState.errorMessage
                            ?: "Turn on the microphone so Adam can guide Holy Moly out loud! You can also tap an idea spark below.",
                        onDismiss = {
                            micPermissionDeniedHint = false
                            onClearError()
                        }
                    )
                }
            }

            // 5. Active Game Feature
            when (uiState.activeMode) {
                MagicPlayMode.WORD_MATCH -> {
                    item {
                        MagicWordMatchSection(
                            levels = uiState.levels,
                            activeLevel = uiState.activeLevel,
                            round = uiState.wordMatch,
                            progress = uiState.progress,
                            isGeneratingLevel = uiState.isGeneratingLevel,
                            onSelectLevel = onSelectVocabLevel,
                            onGenerateBonusLevel = onGenerateBonusLevel,
                            onTapClueTile = onTapClueTile,
                            onTapWordTile = onTapWordTile,
                            onUseHintWand = onUseHintWand,
                            onReplayLevel = onReplayVocabLevel,
                            onTapUnlockedGift = onTapUnlockedGift
                        )
                    }
                }

                MagicPlayMode.STORY_QUEST -> {
                    item {
                        MagicStoryQuestSection(
                            questState = uiState.storyQuest,
                            completedQuestIds = uiState.progress.completedQuestIds,
                            isRecording = uiState.isRecording,
                            hasDetectedVoice = uiState.hasDetectedVoice,
                            micAmplitude = uiState.micAmplitude,
                            isThinking = uiState.isThinking,
                            thinkingHint = uiState.thinkingHint,
                            isHolyMolySpeaking = uiState.isHolyMolySpeaking,
                            reducedMotion = accessibility.reducedMotion,
                            onSelectQuest = onSelectStoryQuest,
                            onRestartQuest = onRestartStoryQuest,
                            onVoiceGuideTap = {
                                if (uiState.isRecording) onStopQuestVoice() else requestMicAndListen()
                            },
                            onCancelRecording = onCancelQuestVoice,
                            onSpeakScene = onSpeakQuestScene,
                            onSpeakMagicWord = onSpeakMagicWord,
                            onSelectSparkIdea = onSelectSparkIdea,
                            onUpdateTypedDraft = onUpdateQuestTypedDraft,
                            onSubmitTypedGuide = onSubmitTypedQuestGuide
                        )
                    }
                }
            }
        }

        // Full-Screen Surprise Gift Unboxing Celebration Modal
        uiState.wordMatch.pendingGiftToUnwrap?.let { pendingGift ->
            GiftBoxUnwrapOverlay(
                gift = pendingGift,
                isUnwrapped = uiState.wordMatch.giftUnwrapped,
                roundPoints = uiState.wordMatch.roundPoints,
                reducedMotion = accessibility.reducedMotion,
                onUnwrapTap = onUnwrapPendingGift,
                onContinueNextLevel = onDismissGiftAndAdvance
            )
        }
    }
}

@Composable
private fun MagicPlaygroundHeader(
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenBedtimeStories: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "WORD MATCH & STORY QUEST",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.0.sp
                ),
                color = StoryMutedOlive
            )
            Text(
                text = "Holy Moly Magic",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = StoryForestInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(StoryCardIvory)
                    .border(1.dp, StoryHairlineSand, CircleShape)
                    .clickable(onClick = onToggleSound)
                    .testTag("magic_sound_toggle"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = if (soundEnabled) "Mute game sounds" else "Unmute game sounds",
                    tint = if (soundEnabled) StoryHolyMint else StoryMutedOlive,
                    modifier = Modifier.size(22.dp)
                )
            }

            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(StoryCardIvory)
                    .border(1.dp, StoryHairlineSand, RoundedCornerShape(99.dp))
                    .clickable(onClick = onOpenBedtimeStories)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("open_bedtime_stories_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoStories,
                    contentDescription = "Open Bedtime Stories",
                    tint = StoryForestDeep,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Stories",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = StoryForestDeep
                )
            }
        }
    }
}

@Composable
private fun MagicModeSegmentedSwitcher(
    activeMode: MagicPlayMode,
    onSelectMode: (MagicPlayMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(StoryRecessedSand)
            .border(1.dp, StoryHairlineSand, RoundedCornerShape(22.dp))
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        MagicPlayMode.entries.forEach { mode ->
            val selected = mode == activeMode
            val bg by animateColorAsState(
                targetValue = if (selected) StoryForestDeep else Color.Transparent,
                animationSpec = tween(200),
                label = "magic_mode_bg"
            )
            val icon = if (mode == MagicPlayMode.WORD_MATCH) {
                Icons.Rounded.Extension
            } else {
                Icons.Rounded.AutoAwesome
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(bg)
                    .clickable { onSelectMode(mode) }
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .testTag("mode_tab_${mode.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) StoryAmberGlow else StoryForestMid,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = mode.title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (selected) StoryCardIvory else StoryForestInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MagicNoticeBanner(
    message: String,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(StoryCaramelAccent.copy(alpha = 0.18f))
            .border(1.dp, StoryCaramelAccent.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = StoryForestInk,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Dismiss",
                tint = StoryForestInk,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
