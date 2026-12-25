package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.HolyMolyLiveUiState
import com.example.data.model.HolyMolyMemoryState
import com.example.data.model.HolyMolyVoiceStatus
import com.example.ui.WorkspaceTab
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import com.example.ui.theme.ButtercupGold
import com.example.ui.theme.ButtercupGoldDeep
import com.example.ui.theme.DarkOnSurface
import com.example.ui.theme.LagoonGlassRim
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LagoonTealDeep
import com.example.ui.theme.LagoonTealInk
import com.example.ui.theme.MintGlowCta
import com.example.ui.theme.MintGlowInk
import com.example.ui.theme.PearlClayLight
import com.example.ui.theme.PearlClaySurface
import com.example.ui.theme.pearlClay3D

/**
 * Calm, single-line Holy Moly companion strip shown on Play and Jar tabs
 * (hidden on Home where Holy Moly is the full-screen centerpiece).
 */
@Composable
fun HolyMolyCompanionRibbon(
    selectedTab: WorkspaceTab,
    familyStars: Int,
    memoryState: HolyMolyMemoryState,
    liveUiState: HolyMolyLiveUiState,
    reducedMotion: Boolean,
    onOpenHolyMoly: () -> Unit,
    onJumpToTab: (WorkspaceTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val isDark = MaterialTheme.colorScheme.background.red < 0.25f || isSystemInDarkTheme()
    val isVoiceLive = liveUiState.status == HolyMolyVoiceStatus.CONNECTING ||
        liveUiState.status == HolyMolyVoiceStatus.LISTENING ||
        liveUiState.status == HolyMolyVoiceStatus.SPEAKING ||
        liveUiState.status == HolyMolyVoiceStatus.THINKING

    val latestEvent = memoryState.activityLog.lastOrNull()
    val jumpTab = latestEvent?.targetTabIndex?.let { idx ->
        WorkspaceTab.entries.firstOrNull { it.index == idx && it != selectedTab }
    }

    val ribbonText = when {
        liveUiState.status == HolyMolyVoiceStatus.SPEAKING && liveUiState.liveModelTranscript.isNotBlank() ->
            liveUiState.liveModelTranscript
        isVoiceLive -> "Holy Moly live…"
        latestEvent != null -> latestEvent.summary
        else -> "Holy Moly • Player & Judge"
    }

    val pulseTransition = rememberInfiniteTransition(label = "hm_ribbon_pulse")
    val avatarScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isVoiceLive && !reducedMotion) 1.08f else 1f,
        animationSpec = infiniteRepeatable(tween(480, easing = LinearEasing), RepeatMode.Reverse),
        label = "hm_ribbon_avatar_scale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .height(48.dp)
                .pearlClay3D(
                    cornerRadius = 24.dp,
                    darkMode = isDark,
                    surfaceColor = if (isDark) MaterialTheme.colorScheme.surface else PearlClayLight,
                    elevation = 8.dp,
                    ledgeDepth = 3.dp
                )
                .border(
                    width = if (isVoiceLive) 1.6.dp else 0.dp,
                    color = if (isVoiceLive) MintGlowCta else Color.Transparent,
                    shape = RoundedCornerShape(24.dp)
                )
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenHolyMoly()
                }
                .padding(horizontal = 8.dp)
                .testTag("holy_moly_companion_ribbon")
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .graphicsLayer {
                        scaleX = avatarScale
                        scaleY = avatarScale
                    }
                    .clip(CircleShape)
                    .border(
                        width = 1.8.dp,
                        color = if (isVoiceLive) MintGlowCta else LagoonTeal,
                        shape = CircleShape
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_avatar_holy_moly_1796646224637),
                    contentDescription = "Talk to Holy Moly",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = if (isDark) LagoonGlassRim else LagoonTeal,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = ribbonText,
                    color = if (isDark) DarkOnSurface else LagoonTealInk,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (jumpTab != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) MintGlowCta.copy(alpha = 0.22f) else LagoonTeal.copy(alpha = 0.14f))
                        .border(
                            width = 1.dp,
                            color = if (isDark) LagoonGlassRim.copy(alpha = 0.50f) else LagoonTeal.copy(alpha = 0.40f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onJumpToTab(jumpTab)
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("ribbon_jump_${jumpTab.name.lowercase()}")
                ) {
                    Text(
                        text = "${jumpTab.label} →",
                        color = if (isDark) LagoonGlassRim else LagoonTealDeep,
                        fontWeight = FontWeight.Black,
                        fontSize = 10.5.sp,
                        maxLines = 1
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isDark) MintGlowCta else ButtercupGold)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (selectedTab != WorkspaceTab.JAR) onJumpToTab(WorkspaceTab.JAR) else onOpenHolyMoly()
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("ribbon_stars_pill")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "Shared family stars",
                    tint = if (isDark) MintGlowInk else LagoonTealInk,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "$familyStars",
                    color = if (isDark) MintGlowInk else LagoonTealInk,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.5.sp,
                    maxLines = 1
                )
            }
        }
    }
}
