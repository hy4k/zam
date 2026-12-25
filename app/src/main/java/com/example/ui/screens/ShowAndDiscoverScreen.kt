package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DiscoveryMysteryStep
import com.example.data.model.ShowAndDiscoverEngine
import com.example.data.model.ShowAndDiscoverState
import com.example.ui.theme.ButtercupGold
import com.example.ui.theme.ButtercupGoldDeep
import com.example.ui.theme.ButtercupGoldLight
import com.example.ui.theme.DarkOnSurface
import com.example.ui.theme.DarkOnSurfaceMuted
import com.example.ui.theme.LagoonGlassRim
import com.example.ui.theme.LagoonGlassSurface
import com.example.ui.theme.LagoonMutedInk
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LagoonTealDeep
import com.example.ui.theme.LagoonTealInk
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.MintGlowCta
import com.example.ui.theme.MintGlowCtaDeep
import com.example.ui.theme.MintGlowInk
import com.example.ui.theme.PearlClayBevel
import com.example.ui.theme.PearlClayLight
import com.example.ui.theme.PearlClaySurface
import com.example.ui.theme.SeafoamBackdropTop
import com.example.ui.theme.clayPressScale
import com.example.ui.theme.claymorphic
import com.example.ui.theme.pearlClay3D

/**
 * Show & Discover — 5-day real-world mystery quests judged by Holy Moly,
 * Collectible Family Sticker Album, and the healthy daily Wonder Meter / Sleepy Lamp.
 */
@Composable
fun ShowAndDiscoverScreen(
    state: ShowAndDiscoverState,
    onBack: () -> Unit,
    onSelectMystery: (Int) -> Unit,
    onCompleteStep: (String) -> Unit,
    onOpenHolyMolyVideo: () -> Unit,
    onOpenWordMatch: () -> Unit,
    onDismissSleepyLamp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val a11y = LocalKinNestAccessibility.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.25f

    val activeMystery = remember(state.activeMysteryIndex) {
        ShowAndDiscoverEngine.activeMystery(state)
    }
    val doneSet = remember(state.completedStepIds) { state.completedStepIds.toSet() }
    val defaultStep = remember(state, activeMystery) {
        activeMystery.steps.firstOrNull { it.id !in doneSet } ?: activeMystery.steps.last()
    }
    var inspectedStepId by remember(activeMystery.id, state.completedStepIds.size) {
        mutableStateOf(defaultStep.id)
    }
    val focusedStep: DiscoveryMysteryStep = remember(inspectedStepId, activeMystery) {
        activeMystery.steps.firstOrNull { it.id == inspectedStepId } ?: defaultStep
    }
    val isFocusedDone = focusedStep.id in doneSet
    val mysteryCompletedCount = activeMystery.steps.count { it.id in doneSet }
    val totalUnlocked = state.unlockedStickerCount()
    val todaySparks = state.effectiveTodaySparks()
    val isSleepyActive = state.isSleepyLampActive()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(top = 6.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Clean Top Bar: Back + Title + Words shortcut
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clayPressScale(reducedMotion = a11y.reducedMotion)
                            .pearlClay3D(
                                cornerRadius = 15.dp,
                                darkMode = isDark,
                                surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                                elevation = 7.dp,
                                ledgeDepth = 2.5.dp
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onBack()
                            }
                            .testTag("show_discover_back"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Play",
                            tint = if (isDark) DarkOnSurface else LagoonTealInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Show & Discover",
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$totalUnlocked/${ShowAndDiscoverEngine.totalStickerCount} family stickers",
                            color = if (isDark) MintGlowCta else LagoonTealDeep,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            maxLines = 1
                        )
                    }
                }

                // Quick Word Match pill button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clayPressScale(reducedMotion = a11y.reducedMotion)
                        .pearlClay3D(
                            cornerRadius = 18.dp,
                            darkMode = isDark,
                            surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                            elevation = 7.dp,
                            ledgeDepth = 2.6.dp
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenWordMatch()
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("show_discover_words_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Spellcheck,
                        contentDescription = null,
                        tint = if (isDark) ButtercupGold else LagoonTealDeep,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Words",
                        color = if (isDark) DarkOnSurface else LagoonTealInk,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }
        }

        // 2. Mystery Switcher Pills (Mystery 1 / Mystery 2)
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShowAndDiscoverEngine.mysteries.forEachIndexed { idx, mystery ->
                    val selected = idx == activeMystery.number - 1
                    val solved = ShowAndDiscoverEngine.completedCountForMystery(state, idx)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clayPressScale(reducedMotion = a11y.reducedMotion)
                            .pearlClay3D(
                                cornerRadius = 20.dp,
                                darkMode = isDark,
                                surfaceColor = when {
                                    selected && isDark -> LagoonTealDeep
                                    selected -> ButtercupGoldLight
                                    isDark -> LagoonGlassSurface
                                    else -> PearlClaySurface
                                },
                                elevation = if (selected) 9.dp else 5.dp,
                                ledgeDepth = if (selected) 3.dp else 2.dp
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectMystery(idx)
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Mystery ${mystery.number}",
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$solved/5",
                            color = if (selected && !isDark) LagoonTealDeep else if (isDark) MintGlowCta else LagoonMutedInk,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 3. Active Mystery Clue Hero Card
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .pearlClay3D(
                        cornerRadius = 28.dp,
                        darkMode = isDark,
                        surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                        elevation = 12.dp,
                        ledgeDepth = 4.dp
                    )
                    .padding(16.dp)
                    .testTag("show_discover_clue_card"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_avatar_holy_moly_1796646224637),
                        contentDescription = "Judge Holy Moly",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .border(2.2.dp, MintGlowCta, CircleShape)
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Day ${focusedStep.dayNumber} of 5",
                                color = if (isDark) MintGlowCta else LagoonTealDeep,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                            Text(
                                text = "•",
                                color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                                fontSize = 12.sp
                            )
                            Text(
                                text = activeMystery.title,
                                color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Text(
                            text = "${focusedStep.stickerEmoji} ${focusedStep.title}",
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 19.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Concise clue prompt pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (isDark) Color(0xFF0A2B33) else SeafoamBackdropTop.copy(alpha = 0.55f)
                        )
                        .border(
                            1.dp,
                            if (isDark) LagoonGlassRim.copy(alpha = 0.35f) else PearlClayBevel,
                            RoundedCornerShape(18.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = focusedStep.cluePrompt,
                        color = if (isDark) DarkOnSurface else LagoonTealInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Action Row: Show Moly (Cam) + Claim Sticker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clayPressScale(reducedMotion = a11y.reducedMotion)
                            .claymorphic(
                                cornerRadius = 20.dp,
                                surfaceColor = MintGlowCta,
                                elevation = 8.dp,
                                shadowTint = MintGlowCtaDeep,
                                ledgeDepth = 3.2.dp
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenHolyMolyVideo()
                            }
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .testTag("show_discover_camera_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            tint = MintGlowInk,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Show Moly",
                            color = MintGlowInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.5.sp,
                            maxLines = 1
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clayPressScale(reducedMotion = a11y.reducedMotion)
                            .claymorphic(
                                cornerRadius = 20.dp,
                                surfaceColor = if (isFocusedDone) PearlClaySurface else ButtercupGold,
                                elevation = 8.dp,
                                shadowTint = if (isFocusedDone) PearlClayBevel else ButtercupGoldDeep,
                                ledgeDepth = 3.2.dp
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onCompleteStep(focusedStep.id)
                            }
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .testTag("show_discover_claim_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isFocusedDone) Icons.Rounded.AutoAwesome else Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = LagoonTealInk,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isFocusedDone) "Replay +2★" else "Claim +${focusedStep.starReward}★",
                            color = LagoonTealInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.5.sp,
                            maxLines = 1
                        )
                    }
                }

                // Latest Judge Moly celebratory banner
                if (state.lastBanner.isNotBlank()) {
                    Text(
                        text = state.lastBanner,
                        color = if (isDark) ButtercupGoldLight else LagoonTealDeep,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 4. Collectible Family Sticker Album (5 sculpted tiles for active mystery)
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .pearlClay3D(
                        cornerRadius = 26.dp,
                        darkMode = isDark,
                        surfaceColor = if (isDark) LagoonGlassSurface else PearlClaySurface,
                        elevation = 9.dp,
                        ledgeDepth = 3.2.dp
                    )
                    .padding(14.dp)
                    .testTag("show_discover_sticker_album"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Family Sticker Album",
                        color = if (isDark) DarkOnSurface else LagoonTealInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.5.sp,
                        maxLines = 1
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = ButtercupGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "$mysteryCompletedCount/5 collected",
                            color = if (isDark) MintGlowCta else LagoonTealDeep,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeMystery.steps.forEach { step ->
                        val unlocked = step.id in doneSet
                        val selected = step.id == focusedStep.id
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clayPressScale(reducedMotion = a11y.reducedMotion)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    when {
                                        unlocked && isDark -> LagoonTealDeep.copy(alpha = 0.85f)
                                        unlocked -> ButtercupGoldLight
                                        isDark -> Color(0xFF0A2A32)
                                        else -> PearlClayLight
                                    }
                                )
                                .border(
                                    width = if (selected) 2.2.dp else 1.dp,
                                    color = when {
                                        selected -> MintGlowCta
                                        unlocked -> ButtercupGold
                                        isDark -> LagoonGlassRim.copy(alpha = 0.35f)
                                        else -> PearlClayBevel
                                    },
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    inspectedStepId = step.id
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (unlocked) {
                                Text(
                                    text = step.stickerEmoji,
                                    fontSize = 24.sp
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isDark) LagoonGlassSurface else SeafoamBackdropTop.copy(alpha = 0.65f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Locked sticker",
                                        tint = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (unlocked) step.stickerName else "Day ${step.dayNumber}",
                                color = if (isDark) DarkOnSurface else LagoonTealInk,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // 5. Healthy Daily Wonder Meter & Cozy Sleepy Lamp Wind-Down Card
        item {
            val budget = state.dailyWonderBudget.coerceAtLeast(1)
            val progress = (todaySparks.toFloat() / budget.toFloat()).coerceIn(0f, 1f)
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .pearlClay3D(
                        cornerRadius = 24.dp,
                        darkMode = isDark,
                        surfaceColor = when {
                            isSleepyActive && isDark -> Color(0xFF153742)
                            isSleepyActive -> Color(0xFFFFF8DF)
                            isDark -> LagoonGlassSurface
                            else -> PearlClayLight
                        },
                        elevation = 8.dp,
                        ledgeDepth = 3.dp
                    )
                    .padding(14.dp)
                    .testTag("show_discover_sleepy_lamp_card"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isSleepyActive) Icons.Rounded.Bedtime else Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = if (isSleepyActive) ButtercupGold else LagoonTeal,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isSleepyActive) "Sleepy Lamp On" else "Today's Wonder Meter",
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.5.sp,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = "$todaySparks/$budget sparks",
                        color = if (isDark) MintGlowCta else LagoonTealDeep,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }

                // Sculpted progress groove
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isDark) Color(0xFF072229) else SeafoamBackdropTop.copy(alpha = 0.7f)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.coerceAtLeast(if (todaySparks > 0) 0.14f else 0f))
                            .height(12.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.horizontalGradient(
                                    if (isSleepyActive) {
                                        listOf(ButtercupGold, ButtercupGoldDeep)
                                    } else {
                                        listOf(MintGlowCta, LagoonTeal)
                                    }
                                )
                            )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isSleepyActive) {
                            "Moly's belly is full! Play offline & see me tomorrow!"
                        } else {
                            "Healthy rhythm: $budget joyful sparks a day keeps screens light"
                        },
                        color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (isSleepyActive) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Play 1 More",
                            color = if (isDark) MintGlowCta else LagoonTealDeep,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            maxLines = 1,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDismissSleepyLamp()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("show_discover_play_one_more")
                        )
                    }
                }
            }
        }
    }
}
