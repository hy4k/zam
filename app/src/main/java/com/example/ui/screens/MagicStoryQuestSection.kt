package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.DefaultStoryQuests
import com.example.ai.QuestTheme
import com.example.ai.StoryQuestState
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

/**
 * Interactive Voice-Guided Storytelling Adventure Section:
 * - Quest selector strip (Spider-Man, Papa Pig, Dino Rocket, Secret Forest)
 * - 4-Step live Quest Trail Map leading to the Quest Treasure Gift
 * - 3D Holy Moly Theater Stage with hands-free voice guidance (auto-stops on pause!)
 * - Magic Word sparkle chip + playable Idea Spark chips + compact type fallback
 */
@Composable
internal fun MagicStoryQuestSection(
    questState: StoryQuestState,
    completedQuestIds: Set<String>,
    isRecording: Boolean,
    hasDetectedVoice: Boolean,
    micAmplitude: Float,
    isThinking: Boolean,
    thinkingHint: String,
    isHolyMolySpeaking: Boolean,
    reducedMotion: Boolean,
    onSelectQuest: (String) -> Unit,
    onRestartQuest: () -> Unit,
    onVoiceGuideTap: () -> Unit,
    onCancelRecording: () -> Unit,
    onSpeakScene: () -> Unit,
    onSpeakMagicWord: (String) -> Unit,
    onSelectSparkIdea: (String) -> Unit,
    onUpdateTypedDraft: (String) -> Unit,
    onSubmitTypedGuide: () -> Unit
) {
    val activeQuest = questState.activeQuest
    val latestBeat = questState.latestBeat

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Quest Adventure Picker
        QuestSelectorStrip(
            activeQuestId = activeQuest.id,
            completedQuestIds = completedQuestIds,
            onSelectQuest = onSelectQuest
        )

        // 2. Sculpted Deep-Forest Quest Trail & Live Story Scene Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(30.dp),
                    ambientColor = StoryForestDeep.copy(alpha = 0.28f),
                    spotColor = StoryForestDeep.copy(alpha = 0.34f)
                )
                .clip(RoundedCornerShape(30.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(StoryForestDeep, StoryForestMid)
                    )
                )
                .border(1.5.dp, StoryAmberGlow.copy(alpha = 0.38f), RoundedCornerShape(30.dp))
                .padding(18.dp)
                .testTag("story_quest_scene_card"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Quest header + 4-step trail progress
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
                    Text(text = activeQuest.emoji, fontSize = 22.sp)
                    Column {
                        Text(
                            text = activeQuest.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = StoryCardIvory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Chapter ${questState.currentStep} of ${questState.totalSteps} • Prize: ${activeQuest.rewardGift.emoji}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StoryAmberGlow.copy(alpha = 0.9f)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(ClayVanillaLight.copy(alpha = 0.14f))
                        .clickable(onClick = onSpeakScene)
                        .testTag("quest_speak_scene_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Hear Holy Moly read the adventure",
                        tint = StoryAmberGlow,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            // 4-Step Visual Quest Trail Map
            QuestTrailProgressMap(
                currentStep = questState.currentStep,
                totalSteps = questState.totalSteps,
                rewardEmoji = activeQuest.rewardGift.emoji
            )

            // What Adam just guided (if past opening)
            latestBeat.adamSpokenGuide?.takeIf { it.isNotBlank() }?.let { command ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(StoryAmberGlow.copy(alpha = 0.16f))
                        .border(1.dp, StoryAmberGlow.copy(alpha = 0.32f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "🗣️", fontSize = 15.sp)
                    Text(
                        text = "Adam guided: \"$command\"",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = StoryAmberGlow,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Holy Moly's excited cheer + Story Scene
            Text(
                text = latestBeat.holyMolyReaction,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = StoryHolyMint
            )

            Text(
                text = latestBeat.storyScene,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 24.sp
                ),
                color = StoryCardIvory
            )

            // Magic Word Sparkle Discovery Chip (tap to hear slowly!)
            if (latestBeat.magicWord.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ClayVanillaLight.copy(alpha = 0.10f))
                        .border(1.dp, StoryHolyMint.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .clickable { onSpeakMagicWord(latestBeat.magicWord) }
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                        .testTag("quest_magic_word_chip"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = StoryAmberGlow,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Magic Word: ${latestBeat.magicWord} — ${latestBeat.magicWordMeaning}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = StoryCardIvory
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Hear magic word",
                        tint = StoryHolyMint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // 3. Interactive Holy Moly Voice Command Deck OR Quest Victory Card
        if (questState.questCompleted) {
            QuestVictoryCard(
                quest = activeQuest,
                totalQuestPoints = questState.totalQuestPoints,
                onReplayQuest = onRestartQuest,
                onPickNextQuest = {
                    val idx = DefaultStoryQuests.indexOfFirst { it.id == activeQuest.id }
                    val next = DefaultStoryQuests[(idx + 1) % DefaultStoryQuests.size]
                    onSelectQuest(next.id)
                }
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = StoryCaramelShadow.copy(alpha = 0.25f)
                    )
                    .clip(RoundedCornerShape(28.dp))
                    .background(StoryCardIvory)
                    .border(1.5.dp, ClayVanillaLight.copy(alpha = 0.9f), RoundedCornerShape(28.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ProfessorHolyMoly3DMedallion(
                        isRecording = isRecording,
                        isCoachSpeaking = isHolyMolySpeaking,
                        isAnalyzing = isThinking,
                        micAmplitude = micAmplitude,
                        reducedMotion = reducedMotion,
                        size = 96.dp,
                        onClick = if (!isThinking && !isRecording) onVoiceGuideTap else null
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "YOUR TURN, CAPTAIN ADAM!",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            ),
                            color = StoryHolyMint
                        )
                        Text(
                            text = if (isRecording && hasDetectedVoice) {
                                "Ooh awesome! Keep telling me… pause when done!"
                            } else if (isRecording) {
                                "Listening! Speak out loud to guide Holy Moly!"
                            } else {
                                latestBeat.nextQuestion
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                lineHeight = 20.sp
                            ),
                            color = StoryForestInk
                        )
                    }
                }

                // Single-Tap Hands-Free Voice Mic Capsule
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = if (isRecording) {
                                        listOf(StoryHolyMint, StoryForestMid)
                                    } else {
                                        listOf(StoryForestDeep, StoryForestMid)
                                    }
                                )
                            )
                            .clickable(enabled = !isThinking, onClick = onVoiceGuideTap)
                            .testTag("quest_voice_mic_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isThinking) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(19.dp),
                                    color = StoryAmberGlow,
                                    strokeWidth = 2.5.dp
                                )
                                Text(
                                    text = thinkingHint,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = StoryCardIvory
                                )
                            }
                        } else if (isRecording) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = "Listening to Adam",
                                    tint = StoryAmberGlow,
                                    modifier = Modifier.size(21.dp)
                                )
                                Text(
                                    text = if (hasDetectedVoice) "Listening… pause when done!" else "Tell Holy Moly what to do!",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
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
                                    contentDescription = "Speak to guide Holy Moly",
                                    tint = StoryAmberGlow,
                                    modifier = Modifier.size(21.dp)
                                )
                                Text(
                                    text = "Speak to Guide Holy Moly!",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = StoryCardIvory
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = isRecording) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(StoryRecessedSand)
                                .border(1.dp, StoryHairlineSand, RoundedCornerShape(18.dp))
                                .clickable(onClick = onCancelRecording)
                                .testTag("quest_cancel_mic_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cancel",
                                tint = StoryForestInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Playful Idea Spark Chips (say out loud OR tap!)
                if (latestBeat.ideaSparks.isNotEmpty() && !isRecording) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "OR SAY / TAP A FUN IDEA:",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.7.sp,
                                fontSize = 10.sp
                            ),
                            color = StoryMutedOlive
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            latestBeat.ideaSparks.forEachIndexed { idx, spark ->
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 44.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(StoryCanvasIvory)
                                        .border(1.dp, StoryHairlineSand, RoundedCornerShape(16.dp))
                                        .clickable(enabled = !isThinking) { onSelectSparkIdea(spark) }
                                        .padding(horizontal = 12.dp, vertical = 9.dp)
                                        .testTag("quest_spark_$idx"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = spark,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = StoryForestInk
                                    )
                                }
                            }
                        }
                    }
                }

                // Compact type-a-move fallback
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(StoryCanvasIvory)
                        .border(1.dp, StoryHairlineSand, RoundedCornerShape(18.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = questState.typedCommandDraft,
                        onValueChange = onUpdateTypedDraft,
                        placeholder = {
                            Text(
                                text = "Or type what Holy Moly should do…",
                                style = MaterialTheme.typography.bodySmall,
                                color = StoryMutedOlive
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { if (!isThinking) onSubmitTypedGuide() }),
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
                            .testTag("quest_type_input")
                    )

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (questState.typedCommandDraft.isNotBlank() && !isThinking) StoryForestDeep
                                else StoryRecessedSand
                            )
                            .clickable(
                                enabled = questState.typedCommandDraft.isNotBlank() && !isThinking,
                                onClick = onSubmitTypedGuide
                            )
                            .testTag("quest_type_send_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send quest move",
                            tint = if (questState.typedCommandDraft.isNotBlank() && !isThinking) StoryAmberGlow else StoryMutedOlive,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestSelectorStrip(
    activeQuestId: String,
    completedQuestIds: Set<String>,
    onSelectQuest: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DefaultStoryQuests.forEach { quest ->
            val selected = quest.id == activeQuestId
            val done = quest.id in completedQuestIds
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        when {
                            selected -> StoryForestDeep
                            done -> StoryHolyMint.copy(alpha = 0.16f)
                            else -> StoryCardIvory
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = if (selected) StoryAmberGlow.copy(alpha = 0.6f) else StoryHairlineSand,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable { onSelectQuest(quest.id) }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("quest_pick_${quest.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = quest.emoji, fontSize = 16.sp)
                Text(
                    text = if (done) "★ ${quest.title}" else quest.title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) StoryCardIvory else StoryForestInk
                )
            }
        }
    }
}

@Composable
private fun QuestTrailProgressMap(
    currentStep: Int,
    totalSteps: Int,
    rewardEmoji: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (step in 1..totalSteps) {
            val reached = step <= currentStep
            val isCurrent = step == currentStep
            Box(
                modifier = Modifier
                    .size(if (isCurrent) 34.dp else 28.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isCurrent -> StoryAmberGlow
                            reached -> StoryHolyMint
                            else -> ClayVanillaLight.copy(alpha = 0.14f)
                        }
                    )
                    .border(
                        width = if (isCurrent) 2.dp else 1.dp,
                        color = if (reached) StoryCardIvory else ClayVanillaLight.copy(alpha = 0.25f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (step == totalSteps) rewardEmoji else "$step",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (isCurrent) StoryForestInk else StoryCardIvory
                )
            }

            if (step < totalSteps) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(
                            if (step < currentStep) StoryHolyMint else ClayVanillaLight.copy(alpha = 0.18f)
                        )
                )
            }
        }
    }
}

@Composable
private fun QuestVictoryCard(
    quest: QuestTheme,
    totalQuestPoints: Int,
    onReplayQuest: () -> Unit,
    onPickNextQuest: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(StoryCardIvory)
            .border(2.dp, StoryAmberGlow, RoundedCornerShape(28.dp))
            .padding(20.dp)
            .testTag("quest_victory_card"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(text = quest.rewardGift.emoji, fontSize = 52.sp)
        Text(
            text = "QUEST HERO! +$totalQuestPoints PTS",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = StoryHolyMint
        )
        Text(
            text = "You Unlocked ${quest.rewardGift.name}!",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = StoryForestInk,
            textAlign = TextAlign.Center
        )
        Text(
            text = quest.rewardGift.funNote,
            style = MaterialTheme.typography.bodySmall,
            color = StoryMutedOlive,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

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
                    .clickable(onClick = onReplayQuest)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("quest_replay_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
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
                    .clickable(onClick = onPickNextQuest)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("quest_next_adventure_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Next Quest ✨",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = StoryCardIvory
                )
            }
        }
    }
}
