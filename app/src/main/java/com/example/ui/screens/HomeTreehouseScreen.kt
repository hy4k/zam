package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserProfileEntity
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyUnit
import com.example.data.model.HolyMolyIslandState
import com.example.data.model.IslandFireworkEvent
import com.example.data.model.IslandToyType
import com.example.data.model.MemberPresenceStatus
import com.example.data.model.PresenceAvailability
import com.example.data.model.UserSessionState
import com.example.data.model.statusColor
import com.example.ui.components.ClayCircleButton
import com.example.ui.components.ClayTextOnLight
import com.example.ui.components.HolyMolyIslandCanvas
import com.example.ui.components.IslandToyChestDialog
import com.example.ui.components.Text3D
import com.example.ui.game.ArcadeAudioEngine
import com.example.ui.theme.ClayCocoaInk
import com.example.ui.theme.ClayDeepTealInk
import com.example.ui.theme.ClayMutedInk
import com.example.ui.theme.ClayTextCream
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.XmasCranberry
import com.example.ui.theme.XmasCranberryDeep
import com.example.ui.theme.XmasGoldGlow
import com.example.ui.theme.XmasGoldWarm
import com.example.ui.theme.XmasNightHorizon
import com.example.ui.theme.XmasNightMid
import com.example.ui.theme.XmasNightTop
import com.example.ui.theme.XmasPineBright
import com.example.ui.theme.XmasPineDeep
import com.example.ui.theme.XmasPineMid
import com.example.ui.theme.XmasSnowMid
import com.example.ui.theme.XmasSnowWhite
import com.example.ui.theme.claymorphic

/**
 * Page 1 — Holy Moly Winter Wonderland!
 * Animated Christmas landing world synced across Mithun, Mafitha, and Zayn Adam:
 * - Live presence cards + 1-tap self status switcher + golden Settings button
 * - Full-screen animated Christmas Winter Wonderland (snowfall, aurora, cabin, glowing tree, Santa sleigh)
 * - Tap-anywhere synchronized holiday starburst fireworks
 * - 1-tap family voice calling & Holy Moly live buddy chat
 * - Shared Family Stars & unlockable interactive Winter Toys!
 */
@Composable
fun HomeTreehouseScreen(
    session: UserSessionState,
    profiles: List<UserProfileEntity>,
    memberPresence: Map<FamilyMemberId, MemberPresenceStatus>,
    islandState: HolyMolyIslandState,
    latestIslandFirework: IslandFireworkEvent?,
    onSelectPresenceStatus: (PresenceAvailability) -> Unit,
    onRequestIslandSync: () -> Unit,
    onLaunchIslandFirework: (Float, Float) -> Unit,
    onUnlockIslandToy: (IslandToyType) -> Unit,
    onTriggerIslandToy: (IslandToyType) -> Unit,
    onStartIndividualVoiceCall: (FamilyMemberId) -> Unit,
    onStartGroupVoiceCall: () -> Unit,
    onOpenHolyMolyBuddy: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPlay: () -> Unit = {},
    familyUnit: FamilyUnit = FamilyUnit.legacyDefault()
) {
    val haptic = LocalHapticFeedback.current
    val a11y = LocalKinNestAccessibility.current
    val selfMember = session.deviceOwner ?: session.activeMember ?: FamilyMemberId.MITHUN
    val selfPresence = memberPresence[selfMember]
    val selfAvailability = selfPresence?.availability ?: PresenceAvailability.OFFLINE

    var showStatusPicker by remember { mutableStateOf(false) }
    var showToyChestDialog by remember { mutableStateOf(false) }
    var fireworkStep by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        onRequestIslandSync()
    }

    // Play a festive chime when a live toy is triggered on ANY family phone
    LaunchedEffect(islandState.lastToyTriggerId) {
        if (islandState.lastToyTriggerId > 0L) {
            when (islandState.lastToyTriggered) {
                IslandToyType.CONFETTI_VOLCANO -> ArcadeAudioEngine.playVictoryFanfare()
                IslandToyType.SPACE_ROCKET -> ArcadeAudioEngine.playSuperGem()
                IslandToyType.LAGOON_SUBMARINE -> ArcadeAudioEngine.playHeartPickup()
                IslandToyType.LIGHTHOUSE_BEAM -> ArcadeAudioEngine.playStarCatch(3)
                IslandToyType.RAINBOW_BRIDGE -> ArcadeAudioEngine.playStarCatch(6)
                null -> Unit
            }
        }
    }

    // Play a soft sparkle pop when a synchronized sky firework arrives
    LaunchedEffect(latestIslandFirework?.eventId) {
        if (latestIslandFirework != null) {
            ArcadeAudioEngine.playStarCatch(combo = (latestIslandFirework.colorSeed % 5) + 1)
        }
    }

    val canUnlockAnyToy = IslandToyType.entries.any { toy ->
        toy !in islandState.unlockedToys && islandState.familyStars >= toy.starCost
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        XmasNightTop.copy(alpha = 0.94f),
                        XmasNightMid.copy(alpha = 0.92f),
                        XmasNightHorizon.copy(alpha = 0.88f)
                    )
                )
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Top Bar: Live Family Presence Cards (Mithun, Mafitha, Zayn, Moly) + Festive Gold Settings Gear
        Row(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                familyUnit.activeSlots.forEach { member ->
                    val status = memberPresence[member] ?: MemberPresenceStatus(member)
                    val availability = status.availability
                    val dotColor = availability.statusColor()
                    val isSelf = member == selfMember
                    val shortName = familyUnit.shortNameFor(member)
                    val statusText = status.shortBadgeLabel()

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .claymorphic(
                                cornerRadius = 18.dp,
                                surfaceColor = if (isSelf) XmasSnowWhite else XmasSnowMid,
                                elevation = 7.dp,
                                ledgeDepth = 3.dp
                            )
                            .then(
                                if (isSelf) {
                                    Modifier.clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        showStatusPicker = !showStatusPicker
                                    }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 4.dp, vertical = 5.dp)
                            .testTag("presence_card_${member.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.5.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                                    .border(1.dp, XmasSnowWhite, CircleShape)
                            )
                            ClayTextOnLight(
                                text = shortName,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.5.sp
                                ),
                                textColor = if (isSelf) ClayDeepTealInk else ClayCocoaInk,
                                depthDp = 0.6.dp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        ClayTextOnLight(
                            text = if (isSelf) "$statusText ▾" else statusText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.sp
                            ),
                            textColor = when (availability) {
                                PresenceAvailability.ONLINE -> XmasPineMid
                                PresenceAvailability.AWAY -> XmasGoldWarm
                                PresenceAvailability.BUSY -> XmasCranberryDeep
                                PresenceAvailability.OFFLINE -> ClayMutedInk
                            },
                            depthDp = 0.4.dp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // 4th Family Member Card: Holy Moly (Festive Cranberry Red — tap to talk live!)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .claymorphic(
                            cornerRadius = 18.dp,
                            surfaceColor = XmasCranberry,
                            elevation = 8.dp,
                            ledgeDepth = 3.dp
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onOpenHolyMolyBuddy()
                        }
                        .padding(horizontal = 4.dp, vertical = 5.dp)
                        .testTag("presence_card_holy_moly")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.5.dp)
                                .clip(CircleShape)
                                .background(XmasGoldGlow)
                                .border(1.dp, XmasSnowWhite, CircleShape)
                        )
                        Text(
                            text = "Moly",
                            color = ClayTextCream,
                            fontWeight = FontWeight.Black,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Talk ✨",
                        color = XmasGoldGlow,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            ClayCircleButton(
                icon = Icons.Rounded.Settings,
                contentDescription = "Open settings and profile editor",
                clayColor = XmasGoldWarm,
                iconTint = ClayTextCream,
                size = 48.dp,
                testTag = "home_settings_button",
                onClick = onOpenSettings
            )
        }

        // Expandable 1-Tap Self Status Switcher (Online / Away / Busy)
        AnimatedVisibility(
            visible = showStatusPicker,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 2.dp, start = 2.dp, end = 2.dp)
                    .claymorphic(
                        cornerRadius = 20.dp,
                        surfaceColor = XmasSnowWhite,
                        elevation = 8.dp,
                        ledgeDepth = 3.5.dp
                    )
                    .padding(horizontal = 10.dp, vertical = 7.dp)
                    .testTag("presence_status_picker_bar"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    PresenceAvailability.ONLINE,
                    PresenceAvailability.AWAY,
                    PresenceAvailability.BUSY
                ).forEach { option ->
                    val selected = selfAvailability == option
                    val pillColor = when {
                        selected && option == PresenceAvailability.ONLINE -> XmasPineBright
                        selected && option == PresenceAvailability.AWAY -> XmasGoldWarm
                        selected && option == PresenceAvailability.BUSY -> XmasCranberry
                        else -> XmasSnowMid
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .claymorphic(
                                cornerRadius = 15.dp,
                                surfaceColor = pillColor,
                                elevation = if (selected) 7.dp else 4.dp,
                                ledgeDepth = if (selected) 3.dp else 2.dp
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectPresenceStatus(option)
                                showStatusPicker = false
                            }
                            .padding(horizontal = 8.dp, vertical = 7.dp)
                            .testTag("set_status_${option.name.lowercase()}"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (selected) ClayTextCream else option.statusColor())
                                .border(1.dp, XmasSnowWhite, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        if (selected) {
                            Text3D(
                                text = option.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp
                                ),
                                depthDp = 1.dp
                            )
                        } else {
                            ClayTextOnLight(
                                text = option.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp
                                ),
                                textColor = ClayDeepTealInk,
                                depthDp = 0.6.dp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 2. Centerpiece Living Animated Christmas Winter Wonderland!
        HolyMolyIslandCanvas(
            selfMember = selfMember,
            islandState = islandState,
            latestFirework = latestIslandFirework,
            profiles = profiles,
            memberPresence = memberPresence,
            reducedMotion = a11y.reducedMotion,
            onTapSkyFirework = onLaunchIslandFirework,
            onTapIslandToy = { toy ->
                onTriggerIslandToy(toy)
            },
            onStartIndividualVoiceCall = onStartIndividualVoiceCall,
            onStartGroupVoiceCall = onStartGroupVoiceCall,
            onTapHolyMolyBuddy = onOpenHolyMolyBuddy,
            familyUnit = familyUnit,
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .weight(1f)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 3. Festive Christmas Action Dock: Shared Stars + Holiday Sparkle Sky + Winter Toy Chest
        Row(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Shared Family Stars Pill (tapping opens Winter Toy Chest)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .height(52.dp)
                    .claymorphic(
                        cornerRadius = 18.dp,
                        surfaceColor = XmasSnowWhite,
                        elevation = 7.dp,
                        ledgeDepth = 3.dp
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showToyChestDialog = true
                    }
                    .padding(horizontal = 12.dp)
                    .testTag("island_star_counter")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "Shared family stars",
                    tint = XmasGoldWarm,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${islandState.familyStars}",
                    color = XmasPineDeep,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
            }

            // Primary Festive Action: Launch Synchronized Holiday Starburst in the Night Sky!
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .claymorphic(
                        cornerRadius = 18.dp,
                        surfaceColor = XmasCranberry,
                        elevation = 9.dp,
                        ledgeDepth = 3.5.dp
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val skySpots = listOf(
                            0.28f to 0.24f,
                            0.52f to 0.20f,
                            0.72f to 0.26f,
                            0.40f to 0.30f,
                            0.64f to 0.18f
                        )
                        val (fx, fy) = skySpots[fireworkStep % skySpots.size]
                        fireworkStep++
                        onLaunchIslandFirework(fx, fy)
                    }
                    .padding(horizontal = 12.dp)
                    .testTag("island_holiday_firework_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "Launch holiday sparkle fireworks in the starry sky",
                    tint = XmasGoldGlow,
                    modifier = Modifier.size(21.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text3D(
                    text = "Sparkle Sky",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    ),
                    depthDp = 1.dp
                )
            }

            // Winter Toy Chest Button (Evergreen Pine — lights up when a toy is affordable!)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .height(52.dp)
                    .claymorphic(
                        cornerRadius = 18.dp,
                        surfaceColor = if (canUnlockAnyToy) XmasPineBright else XmasPineMid,
                        elevation = 8.dp,
                        ledgeDepth = 3.dp
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showToyChestDialog = true
                    }
                    .padding(horizontal = 10.dp)
                    .testTag("island_toy_chest_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = "Open winter toy chest",
                        tint = XmasGoldGlow,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (canUnlockAnyToy) "Gifts!" else "${islandState.unlockedToys.size}/${IslandToyType.entries.size}",
                        color = ClayTextCream,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }

            // 1-tap Bridge to Play Arena
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .height(52.dp)
                    .claymorphic(
                        cornerRadius = 18.dp,
                        surfaceColor = XmasGoldWarm,
                        elevation = 8.dp,
                        ledgeDepth = 3.dp
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenPlay()
                    }
                    .padding(horizontal = 10.dp)
                    .testTag("island_open_play_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsEsports,
                        contentDescription = "Open Play Arena",
                        tint = ClayTextCream,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Play",
                        color = ClayTextCream,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }

    // Shared Winter Toy Chest Dialog
    if (showToyChestDialog) {
        IslandToyChestDialog(
            islandState = islandState,
            onDismiss = { showToyChestDialog = false },
            onUnlockToy = { toy ->
                ArcadeAudioEngine.playVictoryFanfare()
                onUnlockIslandToy(toy)
            },
            onTriggerToy = { toy ->
                onTriggerIslandToy(toy)
            }
        )
    }
}
