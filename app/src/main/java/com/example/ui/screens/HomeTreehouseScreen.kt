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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserProfileEntity
import com.example.data.model.DoodleStrokeData
import com.example.data.model.FamilyMemberId
import com.example.data.model.HolyMolyIslandState
import com.example.data.model.IslandFireworkEvent
import com.example.data.model.IslandSoundEffect
import com.example.data.model.IslandToyType
import com.example.data.model.MemberPresenceStatus
import com.example.data.model.ParachuteDropItem
import com.example.data.model.ParachuteDropKind
import com.example.data.model.PresenceAvailability
import com.example.data.model.UserSessionState
import com.example.data.model.statusColor
import com.example.ui.components.ClayCircleButton
import com.example.ui.components.ClayTextOnLight
import com.example.ui.components.HolyMolyIslandCanvas
import com.example.ui.components.IslandToyChestDialog
import com.example.ui.components.ParachuteCrateRevealDialog
import com.example.ui.components.SendParachuteDropDialog
import com.example.ui.components.Text3D
import com.example.ui.game.ArcadeAudioEngine
import com.example.ui.theme.ClayAqua
import com.example.ui.theme.ClayCocoaInk
import com.example.ui.theme.ClayCoral
import com.example.ui.theme.ClayCoralDeep
import com.example.ui.theme.ClayDeepTealInk
import com.example.ui.theme.ClayHoney
import com.example.ui.theme.ClayHoneyDeep
import com.example.ui.theme.ClayMutedInk
import com.example.ui.theme.ClayPeach
import com.example.ui.theme.ClaySage
import com.example.ui.theme.ClaySageDeep
import com.example.ui.theme.ClayTextCream
import com.example.ui.theme.ClayVanillaLight
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.claymorphic

/**
 * Page 1 — Holy Moly Island!
 * Live, shared interactive family island world synced across Mithun, Mafitha, and Zayn Adam:
 * - Live Supabase Realtime presence pills + 1-tap self status switcher + Settings gear
 * - Tap-anywhere synchronized neon sky fireworks
 * - Golden Airplane Parachute Drops (Neon Doodles, Photo Peeks, Captain Adam Mini-Missions, Sound Notes)
 * - Shared Family Stars economy & unlockable interactive 3D Island Toys!
 */
@Composable
fun HomeTreehouseScreen(
    session: UserSessionState,
    profiles: List<UserProfileEntity>,
    memberPresence: Map<FamilyMemberId, MemberPresenceStatus>,
    islandState: HolyMolyIslandState,
    latestIslandFirework: IslandFireworkEvent?,
    isSendingParachute: Boolean,
    onSelectPresenceStatus: (PresenceAvailability) -> Unit,
    onRequestIslandSync: () -> Unit,
    onLaunchIslandFirework: (Float, Float) -> Unit,
    onSendParachuteDrop: (
        kind: ParachuteDropKind,
        title: String,
        message: String,
        doodleStrokes: List<DoodleStrokeData>,
        localPhotoUri: String?,
        soundEffect: IslandSoundEffect,
        onComplete: (Boolean) -> Unit
    ) -> Unit,
    onOpenParachuteDrop: (String) -> Unit,
    onCompleteIslandMission: (String) -> Unit,
    onUnlockIslandToy: (IslandToyType) -> Unit,
    onTriggerIslandToy: (IslandToyType) -> Unit,
    onStartIndividualVoiceCall: (FamilyMemberId) -> Unit,
    onStartGroupVoiceCall: () -> Unit,
    onOpenHolyMolyBuddy: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val a11y = LocalKinNestAccessibility.current
    val selfMember = session.deviceOwner ?: session.activeMember ?: FamilyMemberId.MITHUN
    val selfPresence = memberPresence[selfMember]
    val selfAvailability = selfPresence?.availability ?: PresenceAvailability.OFFLINE

    var showStatusPicker by remember { mutableStateOf(false) }
    var showSendDropDialog by remember { mutableStateOf(false) }
    var showToyChestDialog by remember { mutableStateOf(false) }
    var revealedDrop by remember { mutableStateOf<ParachuteDropItem?>(null) }

    LaunchedEffect(Unit) {
        onRequestIslandSync()
    }

    fun playIslandSound(effect: IslandSoundEffect) {
        when (effect) {
            IslandSoundEffect.ROCKET_BLAST -> ArcadeAudioEngine.playSuperGem()
            IslandSoundEffect.TREASURE_CHIME -> ArcadeAudioEngine.playStarCatch(4)
            IslandSoundEffect.ROBOT_BEEP -> ArcadeAudioEngine.playBoardTap(isPlayerX = true)
            IslandSoundEffect.VICTORY_HORN -> ArcadeAudioEngine.playVictoryFanfare()
        }
    }

    // Play a fun chime when a live toy is triggered on ANY family phone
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
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Top Bar: Live Family Presence Cards (Mithun, Mafitha, Zayn) + Honey-Gold Settings Gear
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
                FamilyMemberId.entries.forEach { member ->
                    val status = memberPresence[member] ?: MemberPresenceStatus(member)
                    val availability = status.availability
                    val dotColor = availability.statusColor()
                    val isSelf = member == selfMember
                    val shortName = member.displayName.substringBefore(" ")
                    val statusText = status.shortBadgeLabel()

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .claymorphic(
                                cornerRadius = 18.dp,
                                surfaceColor = if (isSelf) ClayVanillaLight else ClayPeach,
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
                                    .border(1.dp, Color.White, CircleShape)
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
                                PresenceAvailability.ONLINE -> ClaySageDeep
                                PresenceAvailability.AWAY -> ClayHoneyDeep
                                PresenceAvailability.BUSY -> ClayCoralDeep
                                PresenceAvailability.OFFLINE -> ClayMutedInk
                            },
                            depthDp = 0.4.dp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // 4th Family Member Card: Holy Moly (Always Awake — tap to talk live!)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .claymorphic(
                            cornerRadius = 18.dp,
                            surfaceColor = ClayAqua,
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
                                .background(ClayHoney)
                                .border(1.dp, Color.White, CircleShape)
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
                        color = ClayVanillaLight,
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
                clayColor = ClayHoney,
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
                        surfaceColor = ClayVanillaLight,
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
                        selected && option == PresenceAvailability.ONLINE -> ClaySage
                        selected && option == PresenceAvailability.AWAY -> ClayHoney
                        selected && option == PresenceAvailability.BUSY -> ClayCoral
                        else -> ClayPeach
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
                                .border(1.dp, Color.White, CircleShape)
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

        // 2. Centerpiece Living Interactive World: Holy Moly Island!
        HolyMolyIslandCanvas(
            selfMember = selfMember,
            islandState = islandState,
            latestFirework = latestIslandFirework,
            profiles = profiles,
            memberPresence = memberPresence,
            reducedMotion = a11y.reducedMotion,
            onTapSkyFirework = onLaunchIslandFirework,
            onTapParachuteDrop = { drop ->
                onOpenParachuteDrop(drop.id)
                if (drop.kind == ParachuteDropKind.SOUND_SURPRISE) {
                    playIslandSound(drop.soundEffect)
                } else {
                    ArcadeAudioEngine.playVictoryFanfare()
                }
                revealedDrop = drop.copy(isOpened = true)
            },
            onTapIslandToy = { toy ->
                onTriggerIslandToy(toy)
            },
            onStartIndividualVoiceCall = onStartIndividualVoiceCall,
            onStartGroupVoiceCall = onStartGroupVoiceCall,
            onTapHolyMolyBuddy = onOpenHolyMolyBuddy,
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .weight(1f)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 3. Tactile Clay Action Dock: Shared Family Stars + Air-Drop Surprise + Island Toy Chest
        Row(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Shared Family Stars Pill (tapping opens Toy Chest)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .height(52.dp)
                    .claymorphic(
                        cornerRadius = 18.dp,
                        surfaceColor = ClayVanillaLight,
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
                    tint = ClayHoneyDeep,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${islandState.familyStars}",
                    color = ClayDeepTealInk,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
            }

            // Primary Hero Action: Air-Drop a Parachute Surprise!
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .claymorphic(
                        cornerRadius = 18.dp,
                        surfaceColor = ClayHoney,
                        elevation = 9.dp,
                        ledgeDepth = 3.5.dp
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showSendDropDialog = true
                    }
                    .padding(horizontal = 12.dp)
                    .testTag("island_drop_parachute_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.FlightTakeoff,
                    contentDescription = "Drop a surprise parachute onto Holy Moly Island",
                    tint = ClayTextCream,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text3D(
                    text = "Drop Surprise",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    ),
                    depthDp = 1.dp
                )
            }

            // Island Toy Chest & Vault Button (glows when a toy is affordable!)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .height(52.dp)
                    .claymorphic(
                        cornerRadius = 18.dp,
                        surfaceColor = if (canUnlockAnyToy) ClaySage else ClayAqua,
                        elevation = 8.dp,
                        ledgeDepth = 3.dp
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showToyChestDialog = true
                    }
                    .padding(horizontal = 12.dp)
                    .testTag("island_toy_chest_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RocketLaunch,
                        contentDescription = "Open island toy chest",
                        tint = ClayTextCream,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (canUnlockAnyToy) "Build!" else "${islandState.unlockedToys.size}/${IslandToyType.entries.size}",
                        color = ClayTextCream,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }

    // Dialog 1: Create & Launch Parachute Drop
    if (showSendDropDialog) {
        SendParachuteDropDialog(
            isSending = isSendingParachute,
            onDismiss = { if (!isSendingParachute) showSendDropDialog = false },
            onPreviewSound = ::playIslandSound,
            onLaunchDrop = { kind, title, message, strokes, photoUri, soundEffect ->
                onSendParachuteDrop(kind, title, message, strokes, photoUri, soundEffect) { ok ->
                    if (ok) {
                        ArcadeAudioEngine.playSuperGem()
                        showSendDropDialog = false
                    }
                }
            }
        )
    }

    // Dialog 2: Reveal Parachute Crate
    revealedDrop?.let { activeDrop ->
        ParachuteCrateRevealDialog(
            drop = activeDrop,
            onDismiss = { revealedDrop = null },
            onPlaySound = ::playIslandSound,
            onCompleteMission = { dropId ->
                ArcadeAudioEngine.playVictoryFanfare()
                onCompleteIslandMission(dropId)
            }
        )
    }

    // Dialog 3: Shared Island Toy Chest & Drops Vault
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
            },
            onReopenDrop = { drop ->
                if (!drop.isOpened) onOpenParachuteDrop(drop.id)
                if (drop.kind == ParachuteDropKind.SOUND_SURPRISE) {
                    playIslandSound(drop.soundEffect)
                }
                revealedDrop = drop
            }
        )
    }
}
