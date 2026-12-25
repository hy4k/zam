package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.data.local.UserProfileEntity
import com.example.data.model.DailySparkCatalog
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyUnit
import com.example.data.model.HolyMolyIslandState
import com.example.data.model.HolyMolyLiveUiState
import com.example.data.model.HolyMolyMemoryState
import com.example.data.model.HolyMolyVoiceStatus
import com.example.data.model.IslandFireworkEvent
import com.example.data.model.IslandToyType
import com.example.data.model.MemberPresenceStatus
import com.example.data.model.PresenceAvailability
import com.example.data.model.SparkLaunchAction
import com.example.data.model.UserSessionState
import com.example.data.model.statusColor
import com.example.ui.components.FamilyMemberAvatar
import com.example.ui.theme.ButtercupGold
import com.example.ui.theme.ButtercupGoldDeep
import com.example.ui.theme.ButtercupGoldLight
import com.example.ui.theme.ClayCoral
import com.example.ui.theme.DarkOnSurface
import com.example.ui.theme.DarkOnSurfaceMuted
import com.example.ui.theme.LagoonGlassRim
import com.example.ui.theme.LagoonGlassSurface
import com.example.ui.theme.LagoonMutedInk
import com.example.ui.theme.LagoonNightBottom
import com.example.ui.theme.LagoonNightMid
import com.example.ui.theme.LagoonNightTop
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LagoonTealDeep
import com.example.ui.theme.LagoonTealInk
import com.example.ui.theme.LagoonTealLight
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.MeadowBokehTop
import com.example.ui.theme.MeadowLeafBright
import com.example.ui.theme.MeadowMossDeep
import com.example.ui.theme.MeadowMossMid
import com.example.ui.theme.MintGlowCta
import com.example.ui.theme.MintGlowCtaDeep
import com.example.ui.theme.MintGlowInk
import com.example.ui.theme.PearlClayLight
import com.example.ui.theme.PearlClaySurface
import com.example.ui.theme.SeafoamShadowTint
import com.example.ui.theme.clayDisc3D
import com.example.ui.theme.clayPressScale
import com.example.ui.theme.claymorphic
import com.example.ui.theme.magicalGlass
import com.example.ui.theme.pearlClay3D
import kotlin.math.PI
import kotlin.math.sin

/**
 * Tab 1 — Holy Moly Home (Serene 3D Magical-Realism Hub):
 * - Top: 1-tap Family Video Call face bubbles + sculpted 3D Settings squircle
 * - Center (Hero): Living Holy Moly in a miniature 3D botanical/lagoon diorama + frosted "Tap to Talk"
 * - Bottom: ONE single sculpted Pearl-Clay card for Today's Family Spark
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
    familyUnit: FamilyUnit = FamilyUnit.legacyDefault(),
    memoryState: HolyMolyMemoryState = HolyMolyMemoryState(),
    liveUiState: HolyMolyLiveUiState = HolyMolyLiveUiState(),
    onStartIndividualVideoCall: (FamilyMemberId) -> Unit = onStartIndividualVoiceCall,
    onStartGroupVideoCall: () -> Unit = onStartGroupVoiceCall,
    onOpenHolyMolyVideo: () -> Unit = onOpenHolyMolyBuddy,
    onOpenJar: () -> Unit = {},
    isSleepyLampActive: Boolean = false
) {
    val haptic = LocalHapticFeedback.current
    val a11y = LocalKinNestAccessibility.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.25f
    val selfMember = session.deviceOwner ?: session.activeMember ?: FamilyMemberId.MITHUN
    val otherMembers = remember(familyUnit.activeSlots, selfMember) {
        familyUnit.activeSlots.filter { it != selfMember }
    }
    val profileBySlot = remember(profiles) {
        profiles.associateBy { it.memberId }
    }
    val todaySpark = remember { DailySparkCatalog.todaySpark() }

    val isVoiceLive = liveUiState.status == HolyMolyVoiceStatus.CONNECTING ||
        liveUiState.status == HolyMolyVoiceStatus.LISTENING ||
        liveUiState.status == HolyMolyVoiceStatus.SPEAKING ||
        liveUiState.status == HolyMolyVoiceStatus.THINKING

    val whisperLine = remember(memoryState.activityLog, liveUiState, selfMember, familyUnit) {
        when {
            liveUiState.status == HolyMolyVoiceStatus.SPEAKING && liveUiState.liveModelTranscript.isNotBlank() ->
                liveUiState.liveModelTranscript
            isVoiceLive -> "Holy Moly is listening…"
            memoryState.activityLog.isNotEmpty() -> memoryState.activityLog.last().summary
            else -> "Hi ${familyUnit.shortNameFor(selfMember)}! Ready to play?"
        }
    }

    LaunchedEffect(Unit) {
        onRequestIslandSync()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. TOP BAR: 1-Tap Family Video Call Bubbles + Sculpted 3D Settings Squircle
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
                otherMembers.take(4).forEach { member ->
                    val status = memberPresence[member] ?: MemberPresenceStatus(member)
                    val profile = profileBySlot[member.name]
                    FamilyCallBubble(
                        member = member,
                        shortName = familyUnit.shortNameFor(member),
                        avatarUrl = profile?.customPhotoUri,
                        dotColor = status.availability.statusColor(),
                        isDark = isDark,
                        reducedMotion = a11y.reducedMotion,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onStartIndividualVideoCall(member)
                        }
                    )
                }

                if (otherMembers.size >= 2) {
                    FamilyGroupCallBubble(
                        isDark = isDark,
                        reducedMotion = a11y.reducedMotion,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onStartGroupVideoCall()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Sculpted 3D Pearl-Clay Settings Squircle
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clayPressScale(reducedMotion = a11y.reducedMotion)
                    .pearlClay3D(
                        cornerRadius = 16.dp,
                        darkMode = isDark,
                        surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                        elevation = 8.dp,
                        ledgeDepth = 3.dp
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenSettings()
                    }
                    .testTag("home_settings_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Family settings",
                    tint = if (isDark) LagoonGlassRim else LagoonTealDeep,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // 2. CENTER HERO (~62% of screen): Living 3D Magical-Realism Holy Moly Diorama
        HolyMolyDioramaHero(
            whisperLine = whisperLine,
            isVoiceLive = isVoiceLive,
            isDark = isDark,
            reducedMotion = a11y.reducedMotion,
            onTapHolyMoly = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpenHolyMolyBuddy()
            },
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .weight(1f)
        )

        // 3. BOTTOM CARD: ONE Single Sculpted Pearl-Clay Card — Today's Family Spark (or cozy Sleepy Lamp)
        TodayFamilySparkCard(
            dayNumber = todaySpark.dayNumber,
            title = todaySpark.title,
            prompt = todaySpark.prompt,
            badgeEmoji = todaySpark.badgeEmoji,
            isSleepyLampActive = isSleepyLampActive,
            isDark = isDark,
            reducedMotion = a11y.reducedMotion,
            onStartSpark = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                if (isSleepyLampActive) {
                    onOpenJar()
                } else {
                    when (todaySpark.action) {
                        SparkLaunchAction.HOLY_MOLY_VIDEO -> onOpenHolyMolyVideo()
                        SparkLaunchAction.HOLY_MOLY_VOICE -> onOpenHolyMolyBuddy()
                        SparkLaunchAction.FAMILY_PLAY -> onOpenPlay()
                        SparkLaunchAction.FAMILY_VIDEO_CALL -> onStartGroupVideoCall()
                    }
                }
            },
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
        )
    }
}

@Composable
private fun FamilyCallBubble(
    member: FamilyMemberId,
    shortName: String,
    avatarUrl: String?,
    dotColor: Color,
    isDark: Boolean,
    reducedMotion: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier
            .clayPressScale(reducedMotion = reducedMotion)
            .clickable(onClick = onClick)
            .testTag("home_call_bubble_${member.name.lowercase()}")
    ) {
        Box(modifier = Modifier.size(52.dp)) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .align(Alignment.Center)
                    .clayDisc3D(
                        surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                        elevation = 6.dp,
                        shadowTint = SeafoamShadowTint,
                        ledgeDepth = 2.5.dp
                    )
                    .padding(3.dp)
            ) {
                FamilyMemberAvatar(
                    member = member,
                    customPhotoUri = avatarUrl,
                    size = 42.dp,
                    showBadge = false
                )
            }

            // Online dot (top-right)
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(dotColor)
                    .border(1.8.dp, if (isDark) LagoonNightTop else PearlClayLight, CircleShape)
            )

            // Subtle 1-tap video call badge (bottom-right)
            Box(
                modifier = Modifier
                    .size(19.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(if (isDark) MintGlowCta else ClayCoral)
                    .border(1.6.dp, if (isDark) LagoonNightTop else PearlClayLight, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Videocam,
                    contentDescription = "Video call $shortName",
                    tint = if (isDark) MintGlowInk else PearlClayLight,
                    modifier = Modifier.size(11.dp)
                )
            }
        }

        Text(
            text = shortName,
            color = if (isDark) DarkOnSurface else LagoonTealInk,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FamilyGroupCallBubble(
    isDark: Boolean,
    reducedMotion: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier
            .clayPressScale(reducedMotion = reducedMotion)
            .clickable(onClick = onClick)
            .testTag("home_call_bubble_all")
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .padding(2.dp)
                .clayDisc3D(
                    surfaceColor = if (isDark) MintGlowCta else LagoonTeal,
                    elevation = 7.dp,
                    shadowTint = SeafoamShadowTint,
                    ledgeDepth = 2.8.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Groups,
                contentDescription = "Call whole family",
                tint = if (isDark) MintGlowInk else PearlClayLight,
                modifier = Modifier.size(23.dp)
            )
        }
        Text(
            text = "All",
            color = if (isDark) DarkOnSurface else LagoonTealInk,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

/**
 * 3D Magical-Realism Diorama Stage for Holy Moly:
 * Blends Ref 1's coastal serenity, Ref 2's lush miniature sunlit botanical depth-of-field,
 * and Ref 3's twilight lagoon luminescence & frosted glass "Tap to Talk" pill.
 */
@Composable
private fun HolyMolyDioramaHero(
    whisperLine: String,
    isVoiceLive: Boolean,
    isDark: Boolean,
    reducedMotion: Boolean,
    onTapHolyMoly: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "holy_moly_diorama")
    val floatPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (reducedMotion) 0f else (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "diorama_float"
    )
    val auraPulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = if (reducedMotion) 1f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "diorama_aura"
    )

    val bobOffsetDp = if (reducedMotion) 0f else sin(floatPhase) * 6f

    Box(
        modifier = modifier
            .magicalGlass(
                cornerRadius = 34.dp,
                darkMode = isDark,
                tintColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                surfaceAlpha = if (isDark) 0.56f else 0.72f,
                elevation = 16.dp
            )
            .clickable(onClick = onTapHolyMoly)
            .testTag("home_holy_moly_hero"),
        contentAlignment = Alignment.Center
    ) {
        // Living Miniature 3D Botanical / Lagoon Diorama Canvas (Ref 2 + Ref 3)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            // Sky / Twilight Atmospheric Gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(
                            LagoonNightTop,
                            LagoonNightMid,
                            Color(0xFF0E4952),
                            Color(0xFF145C56)
                        )
                    } else {
                        listOf(
                            Color(0xFFE7F6F7),
                            Color(0xFFCDE9E8),
                            Color(0xFFBCE3C6),
                            Color(0xFF9AD48E)
                        )
                    }
                )
            )

            // Celestial Sun / Luminous Emerald Moon Halo (Ref 3)
            val orbCenter = Offset(w * 0.50f, h * 0.36f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (isDark) MintGlowCta.copy(alpha = 0.30f) else ButtercupGoldLight.copy(alpha = 0.55f),
                        if (isDark) LagoonTeal.copy(alpha = 0.14f) else PearlClayLight.copy(alpha = 0.25f),
                        Color.Transparent
                    ),
                    center = orbCenter,
                    radius = w * 0.54f * auraPulse
                ),
                center = orbCenter,
                radius = w * 0.54f * auraPulse
            )

            // Soft Shallow-Depth-of-Field Bokeh Foliage Behind Holy Moly (Ref 2)
            val bokehSpots = listOf(
                Triple(Offset(w * 0.18f, h * 0.62f), w * 0.26f, if (isDark) LagoonTeal.copy(alpha = 0.22f) else MeadowLeafBright.copy(alpha = 0.26f)),
                Triple(Offset(w * 0.84f, h * 0.60f), w * 0.28f, if (isDark) MintGlowCta.copy(alpha = 0.18f) else MeadowBokehTop.copy(alpha = 0.24f)),
                Triple(Offset(w * 0.50f, h * 0.72f), w * 0.44f, if (isDark) Color(0xFF1A6B62).copy(alpha = 0.26f) else MeadowLeafBright.copy(alpha = 0.32f))
            )
            bokehSpots.forEach { (center, radius, color) ->
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color, Color.Transparent),
                        center = center,
                        radius = radius
                    ),
                    center = center,
                    radius = radius
                )
            }

            // Back Miniature Botanical Hill
            val backHill = Path().apply {
                moveTo(0f, h * 0.76f)
                quadraticTo(w * 0.28f, h * 0.63f, w * 0.56f, h * 0.72f)
                quadraticTo(w * 0.80f, h * 0.79f, w, h * 0.68f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = backHill,
                brush = Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF155B57), Color(0xFF0A343A))
                    } else {
                        listOf(MeadowBokehTop.copy(alpha = 0.82f), MeadowMossMid)
                    },
                    startY = h * 0.62f,
                    endY = h
                )
            )

            // Front Miniature Lush Moss Meadow (Ref 2)
            val frontHill = Path().apply {
                moveTo(0f, h * 0.82f)
                quadraticTo(w * 0.50f, h * 0.72f, w, h * 0.83f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = frontHill,
                brush = Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF1E7068), Color(0xFF092A30))
                    } else {
                        listOf(MeadowLeafBright, MeadowMossMid, MeadowMossDeep)
                    },
                    startY = h * 0.72f,
                    endY = h
                )
            )

            // Subtle Floating Firefly / Sunlight Motes
            val moteCoords = listOf(
                Triple(0.18f, 0.22f, 0f),
                Triple(0.82f, 0.20f, 1.4f),
                Triple(0.24f, 0.48f, 2.6f),
                Triple(0.78f, 0.44f, 3.8f),
                Triple(0.36f, 0.16f, 4.9f),
                Triple(0.66f, 0.18f, 5.5f)
            )
            moteCoords.forEach { (fx, fy, phaseShift) ->
                val driftY = if (reducedMotion) 0f else sin(floatPhase + phaseShift) * 7.dp.toPx()
                val glowAlpha = if (reducedMotion) 0.55f else 0.40f + 0.35f * ((sin(floatPhase + phaseShift) + 1f) * 0.5f)
                val center = Offset(w * fx, h * fy + driftY)
                drawCircle(
                    color = (if (isDark) MintGlowCta else ButtercupGoldLight).copy(alpha = glowAlpha * 0.45f),
                    radius = 7.dp.toPx(),
                    center = center
                )
                drawCircle(
                    color = PearlClayLight.copy(alpha = glowAlpha),
                    radius = 2.6.dp.toPx(),
                    center = center
                )
            }
        }

        // Foreground Content: Title + Floating 3D Holy Moly + Luminous "Tap to Talk" Pill
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Subtle Brand Title Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .magicalGlass(
                        cornerRadius = 20.dp,
                        darkMode = isDark,
                        surfaceAlpha = if (isDark) 0.62f else 0.76f,
                        elevation = 4.dp
                    )
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = if (isDark) MintGlowCta else ButtercupGoldDeep,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Holy Moly",
                    color = if (isDark) DarkOnSurface else LagoonTealInk,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    maxLines = 1
                )
            }

            // Floating 3D Sculpted Holy Moly Portrait Medallion
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .graphicsLayer {
                        translationY = bobOffsetDp
                        scaleX = if (isVoiceLive) auraPulse else 1f
                        scaleY = if (isVoiceLive) auraPulse else 1f
                    }
            ) {
                // Soft Ground Shadow Ellipse
                Box(
                    modifier = Modifier
                        .size(width = 128.dp, height = 22.dp)
                        .align(Alignment.BottomCenter)
                        .graphicsLayer { translationY = 18f }
                        .clip(CircleShape)
                        .background(Color(0x330A3038))
                )

                // Luminous Pearl-Rim Medallion around Holy Moly
                Box(
                    modifier = Modifier
                        .size(182.dp)
                        .clayDisc3D(
                            surfaceColor = if (isVoiceLive) MintGlowCta else if (isDark) LagoonGlassSurface else PearlClayLight,
                            elevation = 16.dp,
                            shadowTint = if (isDark) MintGlowCta else SeafoamShadowTint,
                            ledgeDepth = 4.5.dp
                        )
                        .padding(7.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_avatar_holy_moly_1796646224637),
                        contentDescription = "Talk to Holy Moly",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .border(
                                width = 2.dp,
                                color = if (isDark) LagoonGlassRim.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.92f),
                                shape = CircleShape
                            )
                    )
                }
            }

            // Frosted Glass "Tap to Talk" Pill + 1-Line Continuity Whisper
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clayPressScale(reducedMotion = reducedMotion)
                        .claymorphic(
                            cornerRadius = 26.dp,
                            surfaceColor = if (isVoiceLive) MintGlowCta else if (isDark) MintGlowCta else PearlClayLight,
                            elevation = 10.dp,
                            shadowTint = if (isDark) MintGlowCta else SeafoamShadowTint,
                            ledgeDepth = 3.5.dp
                        )
                        .clickable(onClick = onTapHolyMoly)
                        .padding(horizontal = 22.dp, vertical = 11.dp)
                        .testTag("home_tap_to_talk_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = if (isDark || isVoiceLive) MintGlowInk else LagoonTealDeep,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = if (isVoiceLive) "Listening…" else "Tap to Talk",
                        color = if (isDark || isVoiceLive) MintGlowInk else LagoonTealInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        maxLines = 1
                    )
                }

                Text(
                    text = whisperLine,
                    color = PearlClayLight.copy(alpha = 0.94f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x45042429))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

/**
 * Single Calm Pearl-Clay Card at Bottom of Home: Today's Family Spark.
 */
@Composable
private fun TodayFamilySparkCard(
    dayNumber: Int,
    title: String,
    prompt: String,
    badgeEmoji: String,
    isSleepyLampActive: Boolean,
    isDark: Boolean,
    reducedMotion: Boolean,
    onStartSpark: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .pearlClay3D(
                cornerRadius = 26.dp,
                darkMode = isDark,
                surfaceColor = if (isDark) LagoonGlassSurface else PearlClaySurface,
                elevation = 10.dp,
                ledgeDepth = 3.8.dp
            )
            .clickable(onClick = onStartSpark)
            .padding(horizontal = 14.dp, vertical = 13.dp)
            .testTag("home_today_spark_card"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Sculpted 3D Golden Spark (or cozy Sleepy Lamp Moon) Tile
        Box(
            modifier = Modifier
                .size(46.dp)
                .claymorphic(
                    cornerRadius = 16.dp,
                    surfaceColor = ButtercupGold,
                    elevation = 6.dp,
                    shadowTint = ButtercupGoldDeep,
                    ledgeDepth = 3.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSleepyLampActive) Icons.Rounded.Bedtime else Icons.Rounded.Star,
                contentDescription = if (isSleepyLampActive) "Sleepy Lamp" else badgeEmoji,
                tint = PearlClayLight,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = if (isSleepyLampActive) "Sleepy Lamp • Wonder Full" else "Today's Spark • $title",
                color = if (isDark) DarkOnSurface else LagoonTealInk,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isSleepyLampActive) "Play offline & see Moly tomorrow!" else "Day $dayNumber • $prompt",
                color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Glowing Mint-Aqua CTA Pill (Reference Image 3)
        Box(
            modifier = Modifier
                .clayPressScale(reducedMotion = reducedMotion)
                .claymorphic(
                    cornerRadius = 20.dp,
                    surfaceColor = MintGlowCta,
                    elevation = 8.dp,
                    shadowTint = MintGlowCtaDeep,
                    ledgeDepth = 3.dp
                )
                .clickable(onClick = onStartSpark)
                .padding(horizontal = 16.dp, vertical = 9.dp)
                .testTag("home_today_spark_start"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isSleepyLampActive) "Jar" else "Start",
                color = MintGlowInk,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                maxLines = 1
            )
        }
    }
}
