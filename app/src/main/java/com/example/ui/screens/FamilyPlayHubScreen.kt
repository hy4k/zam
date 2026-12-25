package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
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
import com.example.data.model.FamilyUnit
import com.example.data.model.PlayTabGame
import com.example.data.model.ShowAndDiscoverEngine
import com.example.data.model.ShowAndDiscoverState
import com.example.data.model.TreasureTrailEngine
import com.example.data.model.TreasureTrailState
import com.example.ui.theme.ButtercupGold
import com.example.ui.theme.ButtercupGoldDeep
import com.example.ui.theme.DarkOnSurface
import com.example.ui.theme.DarkOnSurfaceMuted
import com.example.ui.theme.LagoonGlassSurface
import com.example.ui.theme.LagoonMutedInk
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LagoonTealDeep
import com.example.ui.theme.LagoonTealInk
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.MintGlowCta
import com.example.ui.theme.MintGlowCtaDeep
import com.example.ui.theme.MintGlowInk
import com.example.ui.theme.PearlClayLight
import com.example.ui.theme.PearlClaySurface
import com.example.ui.theme.SeafoamShadowTint
import com.example.ui.theme.clayPressScale
import com.example.ui.theme.claymorphic
import com.example.ui.theme.pearlClay3D

/**
 * Clean 3-Card Family Play Hub (matching our calm 3D Seafoam & Pearl design):
 * 1. Treasure Trail (Hero Multi-Day Family Board Game with live miniature island preview)
 * 2. Show & Discover (5-day real-world mysteries, sticker album & Word Match judged by Holy Moly)
 * 3. Smart Duels (XOXO, Snap Rope, and Sky Catch vs Holy Moly or Family)
 */
@Composable
fun FamilyPlayHubScreen(
    treasureTrailState: TreasureTrailState,
    showDiscoverState: ShowAndDiscoverState,
    familyUnit: FamilyUnit,
    xoxoRoundNumber: Int,
    onRequestLiveSync: () -> Unit,
    onOpenTreasureTrail: () -> Unit,
    onOpenShowAndDiscover: () -> Unit,
    onOpenWordMatch: () -> Unit,
    onOpenSmartDuel: (PlayTabGame) -> Unit,
    onOpenHolyMoly: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val a11y = LocalKinNestAccessibility.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.25f

    val syncedTrail = remember(treasureTrailState, familyUnit) {
        TreasureTrailEngine.ensurePlayersSynced(treasureTrailState, familyUnit)
    }
    val dayCount = syncedTrail.currentDayCount()
    val turnName = TreasureTrailEngine.displayNameForKey(syncedTrail.suggestedTurnKey, familyUnit)
    val activeMystery = remember(showDiscoverState.activeMysteryIndex) {
        ShowAndDiscoverEngine.activeMystery(showDiscoverState)
    }
    val unlockedStickers = showDiscoverState.unlockedStickerCount()

    LaunchedEffect(Unit) {
        onRequestLiveSync()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(top = 6.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Clean Top Header: "Family Play" + Sculpted Holy Moly "Player & Judge" Badge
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Family Play",
                        color = if (isDark) DarkOnSurface else LagoonTealInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 25.sp,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = ButtercupGold,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Holy Moly Player & Judge Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clayPressScale(reducedMotion = a11y.reducedMotion)
                        .pearlClay3D(
                            cornerRadius = 24.dp,
                            darkMode = isDark,
                            surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                            elevation = 8.dp,
                            ledgeDepth = 3.dp
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenHolyMoly()
                        }
                        .padding(start = 12.dp, end = 6.dp, top = 5.dp, bottom = 5.dp)
                        .testTag("play_hub_moly_badge")
                ) {
                    Text(
                        text = "Player & Judge",
                        color = if (isDark) DarkOnSurface else LagoonTealDeep,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        maxLines = 1
                    )
                    Image(
                        painter = painterResource(id = R.drawable.img_avatar_holy_moly_1796646224637),
                        contentDescription = "Talk to Holy Moly",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .border(1.8.dp, MintGlowCta, CircleShape)
                    )
                }
            }
        }

        // 2. HERO CARD 1: Treasure Trail (Multi-Day Family Board Game)
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .clayPressScale(reducedMotion = a11y.reducedMotion)
                    .pearlClay3D(
                        cornerRadius = 28.dp,
                        darkMode = isDark,
                        surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                        elevation = 12.dp,
                        ledgeDepth = 4.dp
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenTreasureTrail()
                    }
                    .padding(16.dp)
                    .testTag("play_hub_treasure_trail_card"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Treasure Trail",
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 21.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Chapter ${syncedTrail.chapterNumber} • Day $dayCount",
                            color = if (isDark) MintGlowCta else LagoonTealDeep,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            maxLines = 1
                        )
                        Text(
                            text = "$turnName's turn · Continues daily",
                            color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Live Miniature 3D Island Preview
                    TreasureTrailMiniPreview(
                        state = syncedTrail,
                        familyUnit = familyUnit,
                        isDark = isDark,
                        reducedMotion = a11y.reducedMotion,
                        modifier = Modifier
                            .size(width = 132.dp, height = 98.dp)
                            .clip(RoundedCornerShape(20.dp))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (syncedTrail.includeHolyMolyPlayer) "Live or drop-in • With Holy Moly" else "Live or drop-in • Judge Moly",
                        color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .claymorphic(
                                cornerRadius = 20.dp,
                                surfaceColor = MintGlowCta,
                                elevation = 8.dp,
                                shadowTint = MintGlowCtaDeep,
                                ledgeDepth = 3.dp
                            )
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (syncedTrail.turnCount > 0) "Continue" else "Start",
                            color = MintGlowInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.5.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 3. CARD 2: Show & Discover (5-Day Real-World Mysteries, Sticker Album & Word Match)
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .clayPressScale(reducedMotion = a11y.reducedMotion)
                    .pearlClay3D(
                        cornerRadius = 26.dp,
                        darkMode = isDark,
                        surfaceColor = if (isDark) LagoonGlassSurface else PearlClaySurface,
                        elevation = 10.dp,
                        ledgeDepth = 3.6.dp
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenShowAndDiscover()
                    }
                    .padding(horizontal = 15.dp, vertical = 15.dp)
                    .testTag("play_hub_show_discover_card"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .claymorphic(
                            cornerRadius = 18.dp,
                            surfaceColor = ButtercupGold,
                            elevation = 7.dp,
                            shadowTint = ButtercupGoldDeep,
                            ledgeDepth = 3.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        tint = PearlClayLight,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Show & Discover",
                        color = if (isDark) DarkOnSurface else LagoonTealInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Mystery ${activeMystery.number} • $unlockedStickers/${ShowAndDiscoverEngine.totalStickerCount} stickers",
                        color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Quick Word Match Shortcut Pill
                Box(
                    modifier = Modifier
                        .clayPressScale(reducedMotion = a11y.reducedMotion)
                        .claymorphic(
                            cornerRadius = 16.dp,
                            surfaceColor = LagoonTeal,
                            elevation = 5.dp,
                            shadowTint = LagoonTealDeep,
                            ledgeDepth = 2.5.dp
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenWordMatch()
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("play_hub_words_btn")
                ) {
                    Text(
                        text = "Words",
                        color = PearlClayLight,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }
        }

        // 4. CARD 3: Smart Duels (XOXO, Snap Rope, Sky Catch)
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .clayPressScale(reducedMotion = a11y.reducedMotion)
                    .pearlClay3D(
                        cornerRadius = 26.dp,
                        darkMode = isDark,
                        surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                        elevation = 10.dp,
                        ledgeDepth = 3.6.dp
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenSmartDuel(PlayTabGame.XOXO)
                    }
                    .padding(horizontal = 15.dp, vertical = 15.dp)
                    .testTag("play_hub_smart_duels_card"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .claymorphic(
                            cornerRadius = 18.dp,
                            surfaceColor = LagoonTeal,
                            elevation = 7.dp,
                            shadowTint = SeafoamShadowTint,
                            ledgeDepth = 3.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = null,
                        tint = PearlClayLight,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Smart Duels",
                        color = if (isDark) DarkOnSurface else LagoonTealInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "XOXO, Snap Rope & Sky Catch • Round $xoxoRoundNumber",
                        color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
