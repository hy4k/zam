package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.UserProfileEntity
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyUnit
import com.example.data.model.HolyMolyIslandState
import com.example.data.model.IslandFireworkEvent
import com.example.data.model.IslandToyType
import com.example.data.model.MemberPresenceStatus
import com.example.data.model.statusColor
import com.example.ui.theme.XmasAuroraEmerald
import com.example.ui.theme.XmasCranberry
import com.example.ui.theme.XmasCranberryLight
import com.example.ui.theme.XmasFrostBlue
import com.example.ui.theme.XmasGlassMidnight
import com.example.ui.theme.XmasGoldGlow
import com.example.ui.theme.XmasGoldWarm
import com.example.ui.theme.XmasNightTop
import com.example.ui.theme.XmasPineBright
import com.example.ui.theme.XmasSnowMid
import com.example.ui.theme.XmasSnowWhite
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private data class ActiveFireworkBurst(
    val id: String,
    val normX: Float,
    val normY: Float,
    val colorSeed: Int,
    val senderName: String,
    val startedAtMs: Long
)

/**
 * Animated Christmas Winter Wonderland Canvas for Holy Moly Island:
 * - Starry twilight sky with undulating Northern Lights & glowing winter moon
 * - Gliding Santa sleigh & Rudolph silhouette with golden stardust trail
 * - Cozy snow-roofed cabin with flickering fireplace windows & chimney smoke
 * - Illuminated Christmas tree with twinkling fairy lights, gifts & Bethlehem star
 * - Multi-layer 60fps falling snowfall & tap-anywhere Christmas starburst fireworks
 * - Interactive unlocked toys, 1-tap family voice-call avatars & Holy Moly buddy!
 */
@Composable
fun HolyMolyIslandCanvas(
    selfMember: FamilyMemberId,
    islandState: HolyMolyIslandState,
    latestFirework: IslandFireworkEvent?,
    profiles: List<UserProfileEntity>,
    memberPresence: Map<FamilyMemberId, MemberPresenceStatus>,
    reducedMotion: Boolean,
    onTapSkyFirework: (Float, Float) -> Unit,
    onTapIslandToy: (IslandToyType) -> Unit,
    onStartIndividualVoiceCall: (FamilyMemberId) -> Unit,
    onStartGroupVoiceCall: () -> Unit,
    onTapHolyMolyBuddy: () -> Unit,
    familyUnit: FamilyUnit = FamilyUnit.legacyDefault(),
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val activeBursts = remember { mutableStateListOf<ActiveFireworkBurst>() }
    var animClockMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Track toy activation pulse animation synced across phones
    val toyActionProgress = remember { Animatable(1f) }
    LaunchedEffect(islandState.lastToyTriggerId) {
        if (islandState.lastToyTriggerId > 0L) {
            toyActionProgress.snapTo(0f)
            toyActionProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (reducedMotion) 650 else 1850,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    // Add incoming local or remote fireworks to active animation list
    LaunchedEffect(latestFirework?.eventId) {
        val fw = latestFirework ?: return@LaunchedEffect
        val now = System.currentTimeMillis()
        activeBursts.add(
            ActiveFireworkBurst(
                id = fw.eventId,
                normX = fw.normX,
                normY = fw.normY,
                colorSeed = fw.colorSeed,
                senderName = fw.sender.displayName.substringBefore(" "),
                startedAtMs = now
            )
        )
        if (activeBursts.size > 12) {
            activeBursts.removeAt(0)
        }
    }

    // Lightweight frame ticker only while fireworks are actively bursting
    LaunchedEffect(activeBursts.size) {
        while (activeBursts.isNotEmpty()) {
            val now = System.currentTimeMillis()
            animClockMs = now
            activeBursts.removeAll { now - it.startedAtMs > 1_450L }
            delay(20L)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "christmas_wonderland")
    val ambientPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5_600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_phase"
    )
    val snowProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snow_fall"
    )
    val smokeProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4_800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "chimney_smoke"
    )
    val sleighProgress by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "santa_sleigh"
    )
    val avatarPulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "avatar_pulse"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .border(
                width = 2.dp,
                brush = Brush.verticalGradient(
                    listOf(XmasGoldGlow.copy(alpha = 0.72f), XmasFrostBlue.copy(alpha = 0.55f))
                ),
                shape = RoundedCornerShape(28.dp)
            )
            .shadow(16.dp, RoundedCornerShape(28.dp), ambientColor = XmasNightTop)
            .testTag("holy_moly_island_canvas")
    ) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        // 1. Full-Frame 60fps Animated Christmas Winter Wonderland Scene + Tap-Anywhere Fireworks
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val normX = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0.08f, 0.92f)
                        val normY = (offset.y / size.height.coerceAtLeast(1)).coerceIn(0.08f, 0.62f)
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTapSkyFirework(normX, normY)
                    }
                }
        ) {
            // Sky, Aurora Borealis, Starfield & Glowing Winter Moon
            drawChristmasNightSky(ambientPhase)
            drawNorthernAurora(ambientPhase, reducedMotion)
            drawWinterMoonAndStars(ambientPhase)

            // Unlocked Rainbow Arch spanning across the starry sky
            if (IslandToyType.RAINBOW_BRIDGE in islandState.unlockedToys) {
                val rainbowBoost = if (islandState.lastToyTriggered == IslandToyType.RAINBOW_BRIDGE) {
                    1f - toyActionProgress.value
                } else {
                    0f
                }
                drawRainbowBridgeToy(ambientPhase, rainbowBoost)
            }

            // Gliding Santa's Sleigh & Rudolph across the moonlit sky!
            if (!reducedMotion) {
                drawSantaSleighFlyover(sleighProgress, ambientPhase)
            } else {
                drawSantaSleighFlyover(0.36f, 0f)
            }

            // Snowy Mountains, Evergreen Pine Ridge, Cozy Cabin & Hero Christmas Tree
            drawSnowyMountainsAndForest(ambientPhase)
            drawCozyChristmasCabin(ambientPhase, smokeProgress, reducedMotion)
            drawHeroChristmasTree(ambientPhase, reducedMotion)

            // Unlocked Interactive Island Toys layered naturally on the wonderland
            if (IslandToyType.LIGHTHOUSE_BEAM in islandState.unlockedToys) {
                val towerBoost = if (islandState.lastToyTriggered == IslandToyType.LIGHTHOUSE_BEAM) {
                    1f - toyActionProgress.value
                } else {
                    0f
                }
                drawLighthouseToy(
                    center = Offset(
                        size.width * IslandToyType.LIGHTHOUSE_BEAM.normX,
                        size.height * IslandToyType.LIGHTHOUSE_BEAM.normY
                    ),
                    phase = ambientPhase,
                    boost = towerBoost
                )
            }

            if (IslandToyType.CONFETTI_VOLCANO in islandState.unlockedToys) {
                val eruptProgress = if (islandState.lastToyTriggered == IslandToyType.CONFETTI_VOLCANO) {
                    toyActionProgress.value
                } else {
                    1f
                }
                drawConfettiVolcanoToy(
                    center = Offset(
                        size.width * IslandToyType.CONFETTI_VOLCANO.normX,
                        size.height * IslandToyType.CONFETTI_VOLCANO.normY
                    ),
                    eruptProgress = eruptProgress,
                    ambientPhase = ambientPhase
                )
            }

            if (IslandToyType.SPACE_ROCKET in islandState.unlockedToys) {
                val launchProgress = if (islandState.lastToyTriggered == IslandToyType.SPACE_ROCKET) {
                    toyActionProgress.value
                } else {
                    1f
                }
                drawSpaceRocketToy(
                    base = Offset(
                        size.width * IslandToyType.SPACE_ROCKET.normX,
                        size.height * IslandToyType.SPACE_ROCKET.normY
                    ),
                    launchProgress = launchProgress,
                    ambientPhase = ambientPhase
                )
            }

            // Foreground velvety snow hills & glowing festive lamp posts
            drawForegroundSnowDriftsAndLanterns(ambientPhase)

            if (IslandToyType.LAGOON_SUBMARINE in islandState.unlockedToys) {
                val subProgress = if (islandState.lastToyTriggered == IslandToyType.LAGOON_SUBMARINE) {
                    toyActionProgress.value
                } else {
                    1f
                }
                val cruiseShift = if (reducedMotion) 0f else sin(ambientPhase) * (size.width * 0.05f)
                drawLagoonSubmarineToy(
                    center = Offset(
                        size.width * IslandToyType.LAGOON_SUBMARINE.normX + cruiseShift,
                        size.height * IslandToyType.LAGOON_SUBMARINE.normY
                    ),
                    bubbleProgress = subProgress,
                    ambientPhase = ambientPhase
                )
            }

            // Multi-layer 60fps Drifting Snowfall over the entire scene
            drawAnimatedSnowfall(snowProgress, ambientPhase, reducedMotion)

            // Live Synchronized Christmas Starburst Fireworks!
            activeBursts.forEach { burst ->
                val elapsed = ((animClockMs - burst.startedAtMs).coerceAtLeast(0L)) / 1_450f
                if (elapsed in 0f..1f) {
                    drawChristmasFireworkBurst(
                        center = Offset(size.width * burst.normX, size.height * burst.normY),
                        progress = elapsed,
                        palette = ChristmasFireworkPalettes[burst.colorSeed.mod(ChristmasFireworkPalettes.size)]
                    )
                }
            }
        }

        // 2. Brief floating sender tags on live sky fireworks
        activeBursts.forEach { burst ->
            val elapsed = ((animClockMs - burst.startedAtMs).coerceAtLeast(0L)) / 1_450f
            if (elapsed in 0.05f..0.85f) {
                val fx = (widthPx * burst.normX).roundToInt()
                val fy = (heightPx * burst.normY - elapsed * 26f).roundToInt()
                Box(
                    modifier = Modifier
                        .offset { IntOffset(fx - 26.dp.roundToPx(), fy - 12.dp.roundToPx()) }
                        .alpha((1f - elapsed).coerceIn(0f, 1f))
                        .clip(RoundedCornerShape(10.dp))
                        .background(XmasGlassMidnight.copy(alpha = 0.78f))
                        .border(0.8.dp, XmasGoldGlow.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${burst.senderName} ✨",
                        color = XmasGoldGlow,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
            }
        }

        // 3. Interactive Tap Targets for Unlocked Toys (48dp+ accessible touch targets!)
        islandState.unlockedToys.forEach { toy ->
            val targetX = (widthPx * toy.normX).roundToInt()
            val targetY = (heightPx * toy.normY).roundToInt()
            val bobY = if (reducedMotion) 0 else (sin(ambientPhase + toy.ordinal) * 4f).roundToInt()
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset { IntOffset(targetX - 36.dp.roundToPx(), targetY - 36.dp.roundToPx() + bobY) }
                    .size(72.dp)
                    .clip(CircleShape)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTapIslandToy(toy)
                    }
                    .testTag("island_toy_${toy.name.lowercase()}")
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .clip(RoundedCornerShape(10.dp))
                        .background(XmasGlassMidnight.copy(alpha = 0.76f))
                        .border(1.dp, XmasGoldGlow.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = toy.shortAction,
                        color = XmasSnowWhite,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }

        // 4. Live Family Avatars on the Snowy Foreground Hill — 1-Tap Voice Calling!
        val activeSlots = familyUnit.activeSlots.ifEmpty { FamilyMemberId.LEGACY_SLOTS }
        val coordsForCount = when (activeSlots.size) {
            1 -> listOf(Pair(0.34f, 0.81f))
            2 -> listOf(Pair(0.18f, 0.82f), Pair(0.40f, 0.81f))
            3 -> listOf(Pair(0.14f, 0.83f), Pair(0.38f, 0.81f), Pair(0.86f, 0.83f))
            4 -> listOf(Pair(0.11f, 0.83f), Pair(0.28f, 0.78f), Pair(0.44f, 0.84f), Pair(0.87f, 0.82f))
            else -> listOf(Pair(0.10f, 0.84f), Pair(0.25f, 0.77f), Pair(0.40f, 0.84f), Pair(0.80f, 0.76f), Pair(0.90f, 0.84f))
        }
        activeSlots.forEachIndexed { idx, member ->
            val (ax, ay) = coordsForCount.getOrElse(idx) { Pair(0.5f, 0.82f) }
            val presence = memberPresence[member] ?: MemberPresenceStatus(member)
            val isOnline = presence.isOnline
            val isSelf = member == selfMember
            val profile = profiles.firstOrNull { it.memberId == member.name }
            val hopPx = if (!reducedMotion && (isOnline || isSelf)) {
                (sin(ambientPhase * 1.8f + member.ordinal * 2f) * 4.5f).roundToInt()
            } else {
                0
            }
            val pxX = (widthPx * ax).roundToInt()
            val pxY = (heightPx * ay).roundToInt() + hopPx
            val ringColor = if (isSelf) XmasGoldGlow else presence.availability.statusColor()

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .offset { IntOffset(pxX - 31.dp.roundToPx(), pxY - 34.dp.roundToPx()) }
                    .alpha(if (isOnline || isSelf) 1f else 0.90f)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (isSelf) {
                            onStartGroupVoiceCall()
                        } else {
                            onStartIndividualVoiceCall(member)
                        }
                    }
                    .testTag(if (isSelf) "island_voice_call_all" else "island_voice_call_${member.name.lowercase()}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(58.dp)
                ) {
                    if (!reducedMotion && (isOnline || isSelf)) {
                        Box(
                            modifier = Modifier
                                .size((54f * avatarPulse).dp)
                                .clip(CircleShape)
                                .border(
                                    width = 1.6.dp,
                                    color = if (isSelf) XmasGoldGlow.copy(alpha = 0.62f) else XmasAuroraEmerald.copy(alpha = 0.62f),
                                    shape = CircleShape
                                )
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(50.dp)
                            .shadow(if (isOnline || isSelf) 12.dp else 6.dp, CircleShape, ambientColor = ringColor)
                            .clip(CircleShape)
                            .background(if (isOnline || isSelf) XmasSnowWhite else XmasSnowMid)
                            .border(2.6.dp, ringColor, CircleShape)
                            .padding(2.dp)
                    ) {
                        FamilyMemberAvatar(
                            member = member,
                            customPhotoUri = profile?.customPhotoUri,
                            size = 44.dp,
                            showBadge = false
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(22.dp)
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                if (isSelf) {
                                    Brush.linearGradient(listOf(XmasGoldGlow, XmasGoldWarm))
                                } else {
                                    Brush.linearGradient(listOf(XmasPineBright, XmasAuroraEmerald))
                                }
                            )
                            .border(1.5.dp, XmasSnowWhite, CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isSelf) Icons.Rounded.PhoneInTalk else Icons.Rounded.Call,
                            contentDescription = if (isSelf) {
                                "Start 3-way family voice call"
                            } else {
                                "Voice call ${familyUnit.displayNameFor(member)}"
                            },
                            tint = if (isSelf) XmasNightTop else XmasSnowWhite,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .offset(y = (-5).dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(XmasGlassMidnight.copy(alpha = 0.84f))
                        .border(
                            width = 0.9.dp,
                            color = if (isSelf) XmasGoldGlow.copy(alpha = 0.75f) else XmasFrostBlue.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(9.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 1.5.dp)
                ) {
                    Text(
                        text = if (isSelf) {
                            "Ring All"
                        } else {
                            familyUnit.shortNameFor(member)
                        },
                        color = if (isSelf) XmasGoldGlow else XmasSnowWhite,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }

        // 5. 4th Family Member: Holy Moly floating happily in the winter snow — tap to talk live!
        val holyMolyHopPx = if (!reducedMotion) {
            (sin(ambientPhase * 2.1f + 1.2f) * 6f).roundToInt()
        } else {
            0
        }
        val hmX = (widthPx * 0.62f).roundToInt()
        val hmY = (heightPx * 0.81f).roundToInt() + holyMolyHopPx
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .offset { IntOffset(hmX - 30.dp.roundToPx(), hmY - 34.dp.roundToPx()) }
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTapHolyMolyBuddy()
                }
                .testTag("island_avatar_holy_moly")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .shadow(12.dp, CircleShape, ambientColor = XmasGoldGlow, spotColor = XmasCranberryLight)
                    .clip(CircleShape)
                    .background(XmasSnowWhite)
                    .border(
                        width = 2.8.dp,
                        brush = Brush.linearGradient(listOf(XmasGoldGlow, XmasCranberryLight)),
                        shape = CircleShape
                    )
                    .padding(2.dp)
            ) {
                AsyncImage(
                    model = R.drawable.img_avatar_holy_moly_1796646224637,
                    contentDescription = "Talk to Holy Moly, the 4th family member",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
            Box(
                modifier = Modifier
                    .offset(y = (-4).dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.horizontalGradient(listOf(XmasCranberry, XmasCranberryLight)))
                    .border(0.8.dp, XmasGoldGlow.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 6.dp, vertical = 1.5.dp)
            ) {
                Text(
                    text = "Holy Moly ✨",
                    color = XmasSnowWhite,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
        }

        // 6. Top Floating Festive Winter Wonderland Status Pill
        val festiveBanner = remember(islandState.statusBanner) {
            val raw = islandState.statusBanner.trim()
            if (raw.isEmpty() || raw.contains("parachute", ignoreCase = true) || raw.contains("island", ignoreCase = true)) {
                "Winter Wonderland • Tap sky!"
            } else {
                raw
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp, start = 12.dp, end = 12.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(XmasGlassMidnight.copy(alpha = 0.74f))
                .border(1.dp, XmasGoldGlow.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = XmasGoldGlow,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = festiveBanner,
                    color = XmasSnowWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
