package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ai.BedtimeStoryUiState
import com.example.ai.SavedBedtimeTale
import com.example.ai.StoryChapter
import com.example.ai.StoryChoice
import com.example.ai.StoryHeroCompanion
import com.example.ai.StoryMood
import com.example.ai.StoryWorldTheme
import com.example.data.model.HolyMolyLiveUiState
import com.example.data.model.HolyMolyVoiceStatus
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.StoryAmberGlow
import com.example.ui.theme.StoryCanvasIvory
import com.example.ui.theme.StoryCaramelShadow
import com.example.ui.theme.StoryCardIvory
import com.example.ui.theme.StoryForestDeep
import com.example.ui.theme.StoryForestInk
import com.example.ui.theme.StoryHairlineSand
import com.example.ui.theme.StoryHolyMint
import com.example.ui.theme.StoryMutedOlive
import com.example.ui.theme.StoryRecessedSand
import com.example.ui.theme.StorySpiderRed

/**
 * Tidy, minimalist luxury Bedtime Stories screen styled directly after the user's
 * warm alabaster-ivory, caramel-sand, and deep botanical forest 3D industrial-design reference.
 * Showcases Holy Moly in a recessed 3D circular medallion wearing its forest-velvet storyteller costume.
 */
@Composable
fun BedtimeStoryScreen(
    storyState: BedtimeStoryUiState,
    holyMolyLiveUiState: HolyMolyLiveUiState,
    onToggleCompanion: (StoryHeroCompanion) -> Unit,
    onSelectWorld: (StoryWorldTheme) -> Unit,
    onSelectMood: (StoryMood) -> Unit,
    onUpdateWish: (String) -> Unit,
    onStartStory: () -> Unit,
    onChooseBranch: (StoryChoice) -> Unit,
    onSubmitCustomTwist: (String) -> Unit,
    onRequestSleepyEnding: () -> Unit,
    onToggleNarration: () -> Unit,
    onToggleAutoNarrate: () -> Unit,
    onStopNarration: () -> Unit,
    onViewChapterIndex: (Int) -> Unit,
    onResetStoryBuilder: () -> Unit,
    onOpenSavedTale: (SavedBedtimeTale) -> Unit,
    onClearStoryError: () -> Unit,
    onStartLiveStoryVoice: () -> Unit,
    onStopLiveStoryVoice: () -> Unit,
    onToggleLiveMicMute: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val a11y = LocalKinNestAccessibility.current

    val isLiveVoiceActive = holyMolyLiveUiState.status == HolyMolyVoiceStatus.CONNECTING ||
        holyMolyLiveUiState.status == HolyMolyVoiceStatus.LISTENING ||
        holyMolyLiveUiState.status == HolyMolyVoiceStatus.SPEAKING ||
        holyMolyLiveUiState.status == HolyMolyVoiceStatus.THINKING

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartLiveStoryVoice()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            onStopNarration()
            if (holyMolyLiveUiState.status != HolyMolyVoiceStatus.IDLE) {
                onStopLiveStoryVoice()
            }
        }
    }

    fun handleLiveVoiceToggle() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (isLiveVoiceActive) {
            onStopLiveStoryVoice()
        } else {
            val hasMic = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasMic) {
                onStartLiveStoryVoice()
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(StoryCanvasIvory, StoryRecessedSand.copy(alpha = 0.72f), StoryCanvasIvory)
                )
            )
            .testTag("bedtime_story_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Zone 1: Signature Ivory 3D Medallion Showcase Card (Reference Left Screen)
                Luxury3DStorytellerHeroCard(
                    storyState = storyState,
                    holyMolyLiveUiState = holyMolyLiveUiState,
                    isLiveVoiceActive = isLiveVoiceActive,
                    reducedMotion = a11y.reducedMotion,
                    onTapLiveVoiceOrb = ::handleLiveVoiceToggle,
                    onToggleMicMute = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleLiveMicMute()
                    },
                    onToggleAutoNarrate = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleAutoNarrate()
                    },
                    onPrimaryCapsuleAction = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (storyState.hasActiveStory) {
                            onToggleNarration()
                        } else {
                            onStartStory()
                        }
                    }
                )

                // Clean Error Strip if Gemini Story or Live Voice reports an error
                val activeError = storyState.errorMessage ?: holyMolyLiveUiState.errorMessage
                if (!activeError.isNullOrBlank() && !isLiveVoiceActive) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(StorySpiderRed.copy(alpha = 0.12f))
                            .border(1.dp, StorySpiderRed.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("bedtime_story_error"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = activeError,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = StoryForestInk,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(StoryForestDeep)
                                .clickable {
                                    onClearStoryError()
                                    if (!storyState.hasActiveStory) onStartStory()
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Retry",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = StoryAmberGlow
                            )
                        }
                    }
                }

                // Zone 2: Builder OR Sculpted Forest-Wave Reader
                AnimatedContent(
                    targetState = Triple(
                        storyState.isGenerating && !storyState.hasActiveStory,
                        storyState.hasActiveStory,
                        storyState.viewingChapterIndex
                    ),
                    label = "bedtime_luxury_stage"
                ) { (isInitialLoading, hasStory, _) ->
                    when {
                        isInitialLoading -> {
                            BedtimeStoryLoadingCard(hint = storyState.generatingHint)
                        }
                        hasStory -> {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                storyState.currentChapter?.let { chapter ->
                                    TidyBedtimeReaderPanel(
                                        state = storyState,
                                        chapter = chapter,
                                        onSelectChapterIndex = onViewChapterIndex,
                                        onChooseBranch = { choice ->
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onChooseBranch(choice)
                                        },
                                        onSubmitCustomTwist = { twist ->
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onSubmitCustomTwist(twist)
                                        },
                                        onRequestSleepyEnding = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onRequestSleepyEnding()
                                        },
                                        onNewStory = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onResetStoryBuilder()
                                        }
                                    )
                                }
                                if (storyState.isGenerating) {
                                    BedtimeStoryLoadingCard(hint = storyState.generatingHint)
                                }
                            }
                        }
                        else -> {
                            TidyBedtimeBuilderPanel(
                                state = storyState,
                                onToggleCompanion = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleCompanion(it)
                                },
                                onSelectWorld = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectWorld(it)
                                },
                                onSelectMood = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectMood(it)
                                },
                                onUpdateWish = onUpdateWish,
                                onOpenSavedTale = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenSavedTale(it)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

/**
 * The signature matte-ivory 3D tactile hero card modeled directly after the user's reference image:
 * - Minimal editorial header + sculpted amber-caramel Live Voice orb top-right
 * - Centered 3D Recessed Circular Medallion with sculpted Holy Moly figurine flanked by engraved hairlines
 * - Symmetric dark-forest micro-badges (Auto-Read / Mic) + dot progress rail
 * - Raised sculpted dark-forest primary capsule CTA button
 */
@Composable
private fun Luxury3DStorytellerHeroCard(
    storyState: BedtimeStoryUiState,
    holyMolyLiveUiState: HolyMolyLiveUiState,
    isLiveVoiceActive: Boolean,
    reducedMotion: Boolean,
    onTapLiveVoiceOrb: () -> Unit,
    onToggleMicMute: () -> Unit,
    onToggleAutoNarrate: () -> Unit,
    onPrimaryCapsuleAction: () -> Unit
) {
    val isSpeaking = storyState.isNarratingAloud ||
        holyMolyLiveUiState.status == HolyMolyVoiceStatus.SPEAKING

    val chapterCounter = if (storyState.hasActiveStory) {
        "CH 0${(storyState.currentChapter?.chapterNumber ?: 1)} / 0${StoryChapter.MAX_STORY_CHAPTERS}"
    } else {
        "ZAYN ADAM • TALES"
    }

    val statusCaption = when {
        isLiveVoiceActive && holyMolyLiveUiState.liveModelTranscript.isNotBlank() ->
            "\"${holyMolyLiveUiState.liveModelTranscript}\""
        isLiveVoiceActive -> holyMolyLiveUiState.statusHint
        storyState.isNarratingAloud -> "Holy Moly is narrating aloud…"
        storyState.hasActiveStory -> storyState.currentChapter?.storyTitle ?: "Bedtime Fairy Tale"
        else -> "Zayn Adam, Spider-Man & Papa Pig"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(30.dp),
                ambientColor = StoryCaramelShadow,
                spotColor = StoryCaramelShadow
            )
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFFDF8), StoryCardIvory, StoryCanvasIvory)
                )
            )
            .border(1.2.dp, Color(0xFFFFFDF8), RoundedCornerShape(30.dp))
            .padding(horizontal = 18.dp, vertical = 16.dp)
            .testTag("bedtime_hero_stage"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Minimal Editorial Header + Sculpted Top-Right Caramel Live Voice Orb
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = chapterCounter,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.4.sp
                    ),
                    color = StoryMutedOlive
                )
                Text(
                    text = "Holy Moly Stories",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.3).sp
                    ),
                    color = StoryForestInk
                )
            }

            SculptedAmberOrbButton(
                isActive = isLiveVoiceActive,
                contentDescription = if (isLiveVoiceActive) "End Live Story Voice" else "Talk Live to Storyteller Holy Moly",
                testTagName = "bedtime_live_voice_button",
                onClick = onTapLiveVoiceOrb
            ) {
                Icon(
                    imageVector = if (isLiveVoiceActive) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                    contentDescription = null,
                    tint = if (isLiveVoiceActive) Color.White else StoryForestDeep,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Centered 3D Holy Moly Medallion flanked by subtle engraved hairlines
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EngravedTriHairlines()
            HolyMoly3DMedallion(
                isSpeaking = isSpeaking,
                isLiveActive = isLiveVoiceActive,
                reducedMotion = reducedMotion,
                size = 152.dp
            )
            EngravedTriHairlines()
        }

        // Caption line (clean, centered, max 2 lines)
        Text(
            text = statusCaption,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (isLiveVoiceActive) StoryHolyMint else StoryMutedOlive,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        // Symmetric Left/Right Sculpted Forest Badges + Center Dot Rail (Reference Left Phone!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Tactile Forest Badge: Auto-Read Aloud Toggle
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(6.dp, RoundedCornerShape(16.dp), ambientColor = StoryCaramelShadow)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (storyState.autoNarrateEnabled) StoryForestDeep else StoryRecessedSand)
                    .border(1.dp, Color(0xFFFFFDF8), RoundedCornerShape(16.dp))
                    .clickable { onToggleAutoNarrate() }
                    .testTag("bedtime_autonarrate_toggle"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (storyState.autoNarrateEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    contentDescription = if (storyState.autoNarrateEnabled) "Auto-read on" else "Auto-read off",
                    tint = if (storyState.autoNarrateEnabled) StoryAmberGlow else StoryMutedOlive,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Precision Dot Row (like the 7-dot indicator on the left reference phone)
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val activeDot = if (storyState.hasActiveStory) {
                    (storyState.viewingChapterIndex).coerceIn(0, 3)
                } else {
                    storyState.selectedMood.ordinal
                }
                val dotCount = if (storyState.hasActiveStory) 4 else 5
                repeat(dotCount) { i ->
                    val filled = i <= activeDot
                    Box(
                        modifier = Modifier
                            .size(if (i == activeDot) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (filled) StoryForestDeep else StoryHairlineSand)
                    )
                }
            }

            // Right Tactile Forest Badge: Mic Mute (when Live) or Start Live Voice
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(6.dp, RoundedCornerShape(16.dp), ambientColor = StoryCaramelShadow)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        when {
                            isLiveVoiceActive && holyMolyLiveUiState.isMicMuted -> StorySpiderRed
                            isLiveVoiceActive -> StoryHolyMint
                            else -> StoryForestDeep
                        }
                    )
                    .border(1.dp, Color(0xFFFFFDF8), RoundedCornerShape(16.dp))
                    .clickable {
                        if (isLiveVoiceActive) onToggleMicMute() else onTapLiveVoiceOrb()
                    }
                    .testTag(if (isLiveVoiceActive) "bedtime_live_mic_mute" else "bedtime_live_voice_badge"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        isLiveVoiceActive && holyMolyLiveUiState.isMicMuted -> Icons.Rounded.MicOff
                        isLiveVoiceActive -> Icons.Rounded.Mic
                        else -> Icons.Rounded.GraphicEq
                    },
                    contentDescription = if (isLiveVoiceActive) "Toggle microphone mute" else "Start live voice story",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Sculpted 3D Dark-Forest Primary Capsule Button (identical silhouette to left reference phone!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(27.dp),
                        ambientColor = StoryCaramelShadow,
                        spotColor = StoryForestDeep
                    )
                    .clip(RoundedCornerShape(27.dp))
                    .background(StoryForestDeep)
                    .border(1.5.dp, Color(0xFFFFFDF8), RoundedCornerShape(27.dp))
                    .clickable(enabled = !storyState.isGenerating) { onPrimaryCapsuleAction() }
                    .testTag(if (storyState.hasActiveStory) "bedtime_narrate_toggle" else "bedtime_start_story_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = when {
                            storyState.hasActiveStory && storyState.isNarratingAloud -> Icons.Rounded.Pause
                            storyState.hasActiveStory -> Icons.Rounded.VolumeUp
                            else -> Icons.Rounded.AutoStories
                        },
                        contentDescription = null,
                        tint = StoryAmberGlow,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = when {
                            storyState.isGenerating -> "Weaving Story…"
                            storyState.hasActiveStory && storyState.isNarratingAloud -> "Pause Narration"
                            storyState.hasActiveStory -> "Read Page Aloud"
                            else -> "Begin Bedtime Story"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.3.sp
                        ),
                        color = StoryCardIvory
                    )
                }
            }

            if (isLiveVoiceActive) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .shadow(8.dp, CircleShape, ambientColor = StoryCaramelShadow)
                        .clip(CircleShape)
                        .background(StorySpiderRed)
                        .border(1.5.dp, Color(0xFFFFFDF8), CircleShape)
                        .clickable { onTapLiveVoiceOrb() }
                        .testTag("bedtime_live_voice_stop"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CallEnd,
                        contentDescription = "End live voice story",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
