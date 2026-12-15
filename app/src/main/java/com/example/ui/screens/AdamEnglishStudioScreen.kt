package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ai.AdamEnglishUiState
import com.example.ai.ClarityChallenge
import com.example.ai.ClarityDrillCategory
import com.example.ai.DefaultGrammarMissions
import com.example.ai.EnglishCoachMode
import com.example.ai.GrammarMissionPrompt
import com.example.ui.theme.ClayVanillaLight
import com.example.ui.theme.LocalKinNestAccessibility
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

/**
 * Playful Holy Moly Best-Friend Voice Playground for Zayn Adam:
 * 1. Say & Play — Adam tells Holy Moly fun ideas; Holy Moly listens hands-free (auto-stops when
 *    Adam pauses — no second tap!), cheers like a buddy, and playfully models smoother lines.
 * 2. Turtle Talk — A silly Turtle vs. Sneaky Cheetah game where Adam talks smoothly so Holy Moly's
 *    magic ears catch every glowing word bubble.
 */
@Composable
fun AdamEnglishStudioScreen(
    uiState: AdamEnglishUiState,
    onSelectMode: (EnglishCoachMode) -> Unit,
    onSelectGrammarMission: (GrammarMissionPrompt) -> Unit,
    onUpdateTypedDraft: (String) -> Unit,
    onSubmitTypedGrammar: () -> Unit,
    onStartRetryMagicSentence: (String) -> Unit,
    onClearRetryTarget: () -> Unit,
    onSelectClarityCategory: (ClarityDrillCategory) -> Unit,
    onSelectClarityChallenge: (String) -> Unit,
    onNextClarityChallenge: () -> Unit,
    onGenerateFreshClarityChallenges: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecordingAndEvaluate: () -> Unit,
    onCancelRecording: () -> Unit,
    onSpeakSlowAndClear: (String) -> Unit,
    onSpeakSingleWordSlowly: (String) -> Unit,
    onToggleAutoSpeakCoach: () -> Unit,
    onClearError: () -> Unit,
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
            onStartRecording()
        } else {
            micPermissionDeniedHint = true
        }
    }

    val requestMicAndStart: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            micPermissionDeniedHint = false
            onStartRecording()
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
            item {
                BuddyPlaygroundHeader(
                    autoSpeak = uiState.autoSpeakCoach,
                    onToggleAutoSpeak = onToggleAutoSpeakCoach,
                    onOpenBedtimeStories = onOpenBedtimeStories
                )
            }

            item {
                AdamTrophyProgressBar(progress = uiState.progress)
            }

            item {
                BuddyGameModeSwitcher(
                    activeMode = uiState.activeMode,
                    onSelectMode = onSelectMode
                )
            }

            if (micPermissionDeniedHint || uiState.errorMessage != null) {
                item {
                    StudioNoticeBanner(
                        message = uiState.errorMessage
                            ?: "Turn on the microphone so Holy Moly can hear Adam play! You can also type below.",
                        onDismiss = {
                            micPermissionDeniedHint = false
                            onClearError()
                        }
                    )
                }
            }

            item {
                HolyMolyPlayStageCard(
                    uiState = uiState,
                    reducedMotion = accessibility.reducedMotion,
                    onMicClick = {
                        if (uiState.isRecording) {
                            onStopRecordingAndEvaluate()
                        } else {
                            requestMicAndStart()
                        }
                    },
                    onCancelRecording = onCancelRecording,
                    onSpeakSlow = onSpeakSlowAndClear,
                    onClearRetry = onClearRetryTarget
                )
            }

            when (uiState.activeMode) {
                EnglishCoachMode.GRAMMAR_HERO -> {
                    item {
                        AdventureTopicStrip(
                            selectedMission = uiState.selectedMission,
                            onSelectMission = onSelectGrammarMission
                        )
                    }

                    uiState.latestGrammarResult?.let { result ->
                        item {
                            GrammarResultGameCard(
                                result = result,
                                onSpeakText = onSpeakSlowAndClear,
                                onStartRetry = { target ->
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        onStartRetryMagicSentence(target)
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            )
                        }
                    }

                    item {
                        TypeFunMessageCard(
                            draft = uiState.typedSentenceDraft,
                            isAnalyzing = uiState.isAnalyzing,
                            onDraftChange = onUpdateTypedDraft,
                            onSubmit = onSubmitTypedGrammar
                        )
                    }

                    if (uiState.recentGrammarWins.isNotEmpty()) {
                        item {
                            FunMomentsCard(
                                wins = uiState.recentGrammarWins.take(4),
                                onSpeak = onSpeakSlowAndClear
                            )
                        }
                    }
                }

                EnglishCoachMode.CLEAR_VOICE -> {
                    item {
                        TurtleThemePills(
                            selectedCategory = uiState.selectedClarityCategory,
                            onSelectCategory = onSelectClarityCategory
                        )
                    }

                    item {
                        TurtleAdventureCard(
                            challenge = uiState.activeClarityChallenge,
                            challengesInCategory = uiState.filteredClarityChallenges,
                            masteredIds = uiState.progress.masteredChallengeIds,
                            isGenerating = uiState.isGeneratingChallenges,
                            onSelectChallenge = onSelectClarityChallenge,
                            onSpeakSlow = { onSpeakSlowAndClear(uiState.activeClarityChallenge.targetSentence) },
                            onGenerateFresh = onGenerateFreshClarityChallenges
                        )
                    }

                    uiState.latestClarityResult?.let { clarityResult ->
                        item {
                            ClearVoiceResultCard(
                                result = clarityResult,
                                onSpeakSingleWord = onSpeakSingleWordSlowly,
                                onTryAgain = requestMicAndStart,
                                onNextChallenge = onNextClarityChallenge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BuddyPlaygroundHeader(
    autoSpeak: Boolean,
    onToggleAutoSpeak: () -> Unit,
    onOpenBedtimeStories: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "BEST FRIEND PLAYTIME",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.1.sp
                ),
                color = StoryMutedOlive
            )
            Text(
                text = "Play with Holy Moly",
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
                    .clickable(onClick = onToggleAutoSpeak)
                    .testTag("english_auto_speak_toggle"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (autoSpeak) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = if (autoSpeak) "Mute Holy Moly voice" else "Unmute Holy Moly voice",
                    tint = if (autoSpeak) StoryHolyMint else StoryMutedOlive,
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
private fun BuddyGameModeSwitcher(
    activeMode: EnglishCoachMode,
    onSelectMode: (EnglishCoachMode) -> Unit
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
        EnglishCoachMode.entries.forEach { mode ->
            val selected = mode == activeMode
            val bg by animateColorAsState(
                targetValue = if (selected) StoryForestDeep else Color.Transparent,
                animationSpec = tween(220),
                label = "mode_bg"
            )
            val icon = if (mode == EnglishCoachMode.GRAMMAR_HERO) {
                Icons.Rounded.AutoAwesome
            } else {
                Icons.Rounded.GraphicEq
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
private fun HolyMolyPlayStageCard(
    uiState: AdamEnglishUiState,
    reducedMotion: Boolean,
    onMicClick: () -> Unit,
    onCancelRecording: () -> Unit,
    onSpeakSlow: (String) -> Unit,
    onClearRetry: () -> Unit
) {
    val activePromptText = when {
        uiState.isRecording && uiState.hasDetectedVoice ->
            "Ooh, I hear you! Just pause when you finish!"
        uiState.isRecording ->
            "Go ahead, Adam! Talk naturally — no need to tap again!"
        uiState.isAnalyzing ->
            uiState.analyzingHint
        uiState.activeMode == EnglishCoachMode.GRAMMAR_HERO && uiState.retryTargetSentence != null ->
            "Say it with me: \"${uiState.retryTargetSentence}\""
        uiState.activeMode == EnglishCoachMode.GRAMMAR_HERO ->
            uiState.selectedMission.promptForAdam
        else ->
            "Beat the cheetah! Say: \"${uiState.activeClarityChallenge.targetSentence}\""
    }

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
            .padding(horizontal = 18.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ProfessorHolyMoly3DMedallion(
            isRecording = uiState.isRecording,
            isCoachSpeaking = uiState.isCoachSpeaking,
            isAnalyzing = uiState.isAnalyzing,
            micAmplitude = uiState.micAmplitude,
            reducedMotion = reducedMotion,
            size = 136.dp,
            onClick = if (!uiState.isAnalyzing && !uiState.isRecording) onMicClick else null
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(StoryRecessedSand.copy(alpha = 0.72f))
                .border(1.dp, StoryHairlineSand, RoundedCornerShape(20.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = activePromptText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    lineHeight = 20.sp
                ),
                color = StoryForestInk,
                textAlign = TextAlign.Center
            )

            if (uiState.activeMode == EnglishCoachMode.GRAMMAR_HERO && uiState.retryTargetSentence == null && !uiState.isRecording && !uiState.isAnalyzing) {
                Text(
                    text = uiState.selectedMission.exampleHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = StoryMutedOlive,
                    textAlign = TextAlign.Center
                )
            }

            if (uiState.retryTargetSentence != null && uiState.activeMode == EnglishCoachMode.GRAMMAR_HERO) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🔊 Hear Again",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = StoryHolyMint,
                        modifier = Modifier
                            .clickable { onSpeakSlow(uiState.retryTargetSentence) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                    Text(
                        text = "✕ New Idea",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = StoryMutedOlive,
                        modifier = Modifier
                            .clickable(onClick = onClearRetry)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Single-Tap Hands-Free Voice Capsule (auto-stops when Adam pauses!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(58.dp)
                    .shadow(
                        elevation = if (uiState.isRecording) 12.dp else 8.dp,
                        shape = RoundedCornerShape(22.dp),
                        ambientColor = StoryForestDeep.copy(alpha = 0.25f),
                        spotColor = StoryForestDeep.copy(alpha = 0.32f)
                    )
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = if (uiState.isRecording) {
                                listOf(StoryHolyMint, StoryForestMid)
                            } else {
                                listOf(StoryForestDeep, StoryForestMid)
                            }
                        )
                    )
                    .clickable(enabled = !uiState.isAnalyzing, onClick = onMicClick)
                    .testTag("english_mic_button"),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.isAnalyzing) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = StoryAmberGlow,
                            strokeWidth = 2.5.dp
                        )
                        Text(
                            text = uiState.analyzingHint,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = StoryCardIvory
                        )
                    }
                } else if (uiState.isRecording) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = "Holy Moly is listening",
                            tint = StoryAmberGlow,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = if (uiState.hasDetectedVoice) {
                                "Listening… pause when done!"
                            } else {
                                "Listening to Adam…"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = StoryCardIvory
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Tap to talk to Holy Moly",
                            tint = StoryAmberGlow,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = if (uiState.activeMode == EnglishCoachMode.GRAMMAR_HERO) {
                                if (uiState.retryTargetSentence != null) "Tap & Say It Together!"
                                else "Tap & Talk to Holy Moly!"
                            } else {
                                "Tap & Start Turtle Talk!"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = StoryCardIvory
                        )
                    }
                }
            }

            AnimatedVisibility(visible = uiState.isRecording) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(StoryRecessedSand)
                        .border(1.dp, StoryHairlineSand, RoundedCornerShape(20.dp))
                        .clickable(onClick = onCancelRecording)
                        .testTag("english_cancel_recording_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cancel",
                        tint = StoryForestInk,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AdventureTopicStrip(
    selectedMission: GrammarMissionPrompt,
    onSelectMission: (GrammarMissionPrompt) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "PICK AN ADVENTURE",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.9.sp
            ),
            color = StoryMutedOlive
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DefaultGrammarMissions.forEach { mission ->
                val selected = mission.id == selectedMission.id
                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (selected) StoryForestDeep else StoryCardIvory)
                        .border(
                            width = 1.dp,
                            color = if (selected) StoryAmberGlow.copy(alpha = 0.5f) else StoryHairlineSand,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { onSelectMission(mission) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("grammar_mission_${mission.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = mission.emoji, fontSize = 16.sp)
                    Text(
                        text = mission.title,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) StoryCardIvory else StoryForestInk
                    )
                }
            }
        }
    }
}

@Composable
private fun TypeFunMessageCard(
    draft: String,
    isAnalyzing: Boolean,
    onDraftChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(StoryCardIvory)
            .border(1.dp, StoryHairlineSand, RoundedCornerShape(22.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = draft,
            onValueChange = onDraftChange,
            placeholder = {
                Text(
                    text = "Or type something fun to tell Holy Moly…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StoryMutedOlive
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { if (!isAnalyzing) onSubmit() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedTextColor = StoryForestInk,
                unfocusedTextColor = StoryForestInk
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("grammar_type_input")
        )

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (draft.isNotBlank() && !isAnalyzing) StoryForestDeep else StoryRecessedSand)
                .clickable(enabled = draft.isNotBlank() && !isAnalyzing, onClick = onSubmit)
                .testTag("grammar_type_send_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Send,
                contentDescription = "Send to Holy Moly",
                tint = if (draft.isNotBlank() && !isAnalyzing) StoryAmberGlow else StoryMutedOlive,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun FunMomentsCard(
    wins: List<com.example.ai.GrammarEvaluationResult>,
    onSpeak: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(StoryCardIvory)
            .border(1.dp, StoryHairlineSand, RoundedCornerShape(24.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "OUR FUN MOMENTS",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            ),
            color = StoryMutedOlive
        )
        wins.forEach { win ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(StoryCanvasIvory)
                    .clickable { onSpeak(win.correctedSentence) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "⭐ \"${win.correctedSentence}\"",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = StoryForestInk,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Play fun line",
                    tint = StoryHolyMint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun TurtleThemePills(
    selectedCategory: ClarityDrillCategory,
    onSelectCategory: (ClarityDrillCategory) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ClarityDrillCategory.entries.forEach { category ->
            val selected = category == selectedCategory
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (selected) StoryForestDeep else StoryCardIvory)
                    .border(
                        width = 1.dp,
                        color = if (selected) StoryAmberGlow.copy(alpha = 0.55f) else StoryHairlineSand,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable { onSelectCategory(category) }
                    .padding(horizontal = 8.dp, vertical = 10.dp)
                    .testTag("clarity_cat_${category.name.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = category.emoji, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = category.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (selected) StoryCardIvory else StoryForestInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TurtleAdventureCard(
    challenge: ClarityChallenge,
    challengesInCategory: List<ClarityChallenge>,
    masteredIds: Set<String>,
    isGenerating: Boolean,
    onSelectChallenge: (String) -> Unit,
    onSpeakSlow: () -> Unit,
    onGenerateFresh: () -> Unit
) {
    val isMastered = masteredIds.contains(challenge.id)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = StoryForestDeep.copy(alpha = 0.24f),
                spotColor = StoryForestDeep.copy(alpha = 0.30f)
            )
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(StoryForestDeep, StoryForestMid)
                )
            )
            .border(1.dp, StoryAmberGlow.copy(alpha = 0.35f), RoundedCornerShape(28.dp))
            .padding(18.dp)
            .testTag("clarity_challenge_card"),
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
                    .background(StoryAmberGlow.copy(alpha = 0.18f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(text = challenge.emoji, fontSize = 14.sp)
                Text(
                    text = challenge.focusSound.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    ),
                    color = StoryAmberGlow
                )
            }

            if (isMastered) {
                Text(
                    text = "★ WON!",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = StoryHolyMint
                )
            }
        }

        Text(
            text = "\"${challenge.targetSentence}\"",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 29.sp
            ),
            color = StoryCardIvory
        )

        Text(
            text = challenge.syllableGuide,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.4.sp
            ),
            color = StoryAmberGlow.copy(alpha = 0.92f)
        )

        Text(
            text = "🐢 ${challenge.mouthTip}",
            style = MaterialTheme.typography.bodySmall,
            color = StoryCardIvory.copy(alpha = 0.84f)
        )

        if (challengesInCategory.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                challengesInCategory.forEachIndexed { idx, item ->
                    val selected = item.id == challenge.id
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .widthIn(min = 38.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(
                                if (selected) StoryAmberGlow else ClayVanillaLight.copy(alpha = 0.12f)
                            )
                            .clickable { onSelectChallenge(item.id) }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (masteredIds.contains(item.id)) "★ ${idx + 1}" else "${idx + 1}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (selected) StoryForestInk else StoryCardIvory
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ClayVanillaLight.copy(alpha = 0.14f))
                    .border(1.dp, ClayVanillaLight.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                    .clickable(onClick = onSpeakSlow)
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .testTag("clarity_hear_slow_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Hear Holy Moly",
                        tint = StoryAmberGlow,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Hear Holy Moly",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = StoryCardIvory
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1.05f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(StoryAmberGlow.copy(alpha = 0.20f))
                    .border(1.dp, StoryAmberGlow.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .clickable(enabled = !isGenerating, onClick = onGenerateFresh)
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .testTag("clarity_new_phrases_button"),
                contentAlignment = Alignment.Center
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = StoryAmberGlow,
                        strokeWidth = 2.dp
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "More fun lines",
                            tint = StoryAmberGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "More Lines",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = StoryAmberGlow
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioNoticeBanner(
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
