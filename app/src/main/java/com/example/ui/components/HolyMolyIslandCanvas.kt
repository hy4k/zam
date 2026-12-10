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
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.UserProfileEntity
import com.example.data.model.FamilyMemberId
import com.example.data.model.HolyMolyIslandState
import com.example.data.model.IslandFireworkEvent
import com.example.data.model.IslandToyType
import com.example.data.model.MemberPresenceStatus
import com.example.data.model.ParachuteDropItem
import com.example.data.model.ParachuteDropKind
import com.example.data.model.statusColor
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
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

private val FireworkNeonPalettes: List<List<Color>> = listOf(
    listOf(Color(0xFF00F0FF), Color(0xFFFFBE0B), Color(0xFFFFFFFF)),
    listOf(Color(0xFFFF007F), Color(0xFFB5179E), Color(0xFFFFE066)),
    listOf(Color(0xFF39FF14), Color(0xFF00F0FF), Color(0xFFFFFFFF)),
    listOf(Color(0xFFFF8C42), Color(0xFFFFD166), Color(0xFFFF007F)),
    listOf(Color(0xFF72EFDD), Color(0xFFFF4D6D), Color(0xFFFFF3B0)),
    listOf(Color(0xFFFFBE0B), Color(0xFF39FF14), Color(0xFFFF007F))
)

/**
 * Living, shared 3D clay diorama of Holy Moly Island:
 * - Live flowing ocean waves
 * - Tap-anywhere synchronized neon sky fireworks
 * - Golden plane air-drop flyover
 * - Interactive unlockable island toys (Volcano, Submarine, Rocket, Lighthouse, Rainbow)
 * - Floating mystery parachute crates & live family avatars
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
    onTapParachuteDrop: (ParachuteDropItem) -> Unit,
    onTapIslandToy: (IslandToyType) -> Unit,
    onStartIndividualVoiceCall: (FamilyMemberId) -> Unit,
    onStartGroupVoiceCall: () -> Unit,
    onTapHolyMolyBuddy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val activeBursts = remember { mutableStateListOf<ActiveFireworkBurst>() }
    var animClockMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Trigger plane flyover when a new parachute drop arrives
    val planeProgress = remember { Animatable(1.3f) }
    LaunchedEffect(islandState.lastPlaneFlyoverId) {
        if (islandState.lastPlaneFlyoverId > 0L) {
            planeProgress.snapTo(-0.22f)
            planeProgress.animateTo(
                targetValue = 1.25f,
                animationSpec = tween(durationMillis = if (reducedMotion) 900 else 2400, easing = LinearEasing)
            )
        }
    }

    // Track toy activation pulse animation synced across phones
    val toyActionProgress = remember { Animatable(1f) }
    LaunchedEffect(islandState.lastToyTriggerId) {
        if (islandState.lastToyTriggerId > 0L) {
            toyActionProgress.snapTo(0f)
            toyActionProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = if (reducedMotion) 650 else 1850, easing = FastOutSlowInEasing)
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

    val infiniteTransition = rememberInfiniteTransition(label = "island_ambient")
    val ambientPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5_200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_phase"
    )
    val cratePulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crate_pulse"
    )

    val unopenedDrops = remember(islandState.drops) {
        islandState.drops.filter { !it.isOpened }.take(5)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .border(
                width = 2.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.72f), MagicLagoonBright.copy(alpha = 0.50f))
                ),
                shape = RoundedCornerShape(28.dp)
            )
            .shadow(14.dp, RoundedCornerShape(28.dp), ambientColor = MagicLagoonDeep)
            .testTag("holy_moly_island_canvas")
    ) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        // 1. Living 3D Clay Island Diorama Backdrop (continuous from magical login world!)
        Image(
            painter = painterResource(id = R.drawable.img_login_magic_world_1796595746111),
            contentDescription = "Holy Moly Island tropical lagoon and palm beach world",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Soft twilight/golden atmospheric shimmer over the sky for crisp firework contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xFF0E1730).copy(alpha = 0.24f),
                            0.42f to Color.Transparent,
                            0.74f to MagicLagoonMid.copy(alpha = 0.14f),
                            1.0f to MagicLagoonAbyss.copy(alpha = 0.42f)
                        )
                    )
                )
        )

        // 2. Tap-anywhere Sky Fireworks + Rainbow Arch + Plane Flyover + Toy VFX Canvas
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
            // Twinkling sky stars at top
            drawTwinklingSkyStars(ambientPhase)

            // Unlocked Rainbow Arch spanning across the tropical sky
            if (IslandToyType.RAINBOW_BRIDGE in islandState.unlockedToys) {
                val rainbowBoost = if (islandState.lastToyTriggered == IslandToyType.RAINBOW_BRIDGE) {
                    1f - toyActionProgress.value
                } else {
                    0f
                }
                drawRainbowBridgeToy(ambientPhase, rainbowBoost)
            }

            // Unlocked Lighthouse sweeping sunbeam
            if (IslandToyType.LIGHTHOUSE_BEAM in islandState.unlockedToys) {
                val towerBoost = if (islandState.lastToyTriggered == IslandToyType.LIGHTHOUSE_BEAM) {
                    1f - toyActionProgress.value
                } else {
                    0f
                }
                drawLighthouseToy(
                    center = Offset(size.width * IslandToyType.LIGHTHOUSE_BEAM.normX, size.height * IslandToyType.LIGHTHOUSE_BEAM.normY),
                    phase = ambientPhase,
                    boost = towerBoost
                )
            }

            // Unlocked Confetti Volcano on the mountain peak
            if (IslandToyType.CONFETTI_VOLCANO in islandState.unlockedToys) {
                val eruptProgress = if (islandState.lastToyTriggered == IslandToyType.CONFETTI_VOLCANO) {
                    toyActionProgress.value
                } else {
                    1f
                }
                drawConfettiVolcanoToy(
                    center = Offset(size.width * IslandToyType.CONFETTI_VOLCANO.normX, size.height * IslandToyType.CONFETTI_VOLCANO.normY),
                    eruptProgress = eruptProgress,
                    ambientPhase = ambientPhase
                )
            }

            // Unlocked Space Rocket on the cliff launchpad
            if (IslandToyType.SPACE_ROCKET in islandState.unlockedToys) {
                val launchProgress = if (islandState.lastToyTriggered == IslandToyType.SPACE_ROCKET) {
                    toyActionProgress.value
                } else {
                    1f
                }
                drawSpaceRocketToy(
                    base = Offset(size.width * IslandToyType.SPACE_ROCKET.normX, size.height * IslandToyType.SPACE_ROCKET.normY),
                    launchProgress = launchProgress,
                    ambientPhase = ambientPhase
                )
            }

            // Unlocked Lagoon Submarine gliding through the water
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

            // Golden Plane Flyover when a parachute drop is launched!
            if (planeProgress.value in -0.2f..1.22f) {
                drawGoldenDropPlane(progress = planeProgress.value, phase = ambientPhase)
            }

            // Live Synchronized Neon Sky Fireworks!
            activeBursts.forEach { burst ->
                val elapsed = ((animClockMs - burst.startedAtMs).coerceAtLeast(0L)) / 1_450f
                if (elapsed in 0f..1f) {
                    drawNeonFireworkBurst(
                        center = Offset(size.width * burst.normX, size.height * burst.normY),
                        progress = elapsed,
                        palette = FireworkNeonPalettes[burst.colorSeed.mod(FireworkNeonPalettes.size)]
                    )
                }
            }
        }

        // 3. Live Animated Turquoise Lagoon Ocean Waves at bottom shore
        LiquidOceanWaveOverlay(
            tideFraction = 0.58f,
            reducedMotion = reducedMotion,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(86.dp)
        )

        // 3b. Brief floating sender tags on live sky fireworks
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
                        .background(MagicObsidian.copy(alpha = 0.72f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${burst.senderName} ✨",
                        color = MagicGoldLight,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
            }
        }

        // 4. Interactive Transparent Tap Targets for Unlocked Toys (48dp+ accessible touch targets!)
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
                // Tiny floating action chip below toy so Adam knows it's tappable!
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MagicObsidian.copy(alpha = 0.72f))
                        .border(1.dp, MagicGoldLight.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = toy.shortAction,
                        color = MagicPaperCream,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }

        // 5. Floating Mystery Parachute Crates (Bobbing gently with glowing halos!)
        unopenedDrops.forEachIndexed { idx, drop ->
            val bobPx = if (reducedMotion) 0 else (sin(ambientPhase * 1.4f + idx * 1.3f) * 8f).roundToInt()
            val pxX = (widthPx * drop.normX).roundToInt()
            val pxY = (heightPx * drop.normY).roundToInt() + bobPx
            ParachuteCrateMarker(
                drop = drop,
                pulseScale = if (reducedMotion) 1f else cratePulse,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTapParachuteDrop(drop)
                },
                modifier = Modifier
                    .offset { IntOffset(pxX - 36.dp.roundToPx(), pxY - 42.dp.roundToPx()) }
                    .testTag("parachute_crate_${drop.id}")
            )
        }

        // 6. Live Family Avatars on Holy Moly Island Beach — 1-Tap Voice Calling right on the circled profile pics!
        val avatarPositions = mapOf(
            FamilyMemberId.MITHUN to Pair(0.14f, 0.80f),
            FamilyMemberId.ZAYN to Pair(0.38f, 0.78f),
            FamilyMemberId.MAFITHA to Pair(0.86f, 0.80f)
        )
        FamilyMemberId.entries.forEach { member ->
            val (ax, ay) = avatarPositions[member] ?: Pair(0.5f, 0.8f)
            val presence = memberPresence[member] ?: MemberPresenceStatus(member)
            val isOnline = presence.isOnline
            val isSelf = member == selfMember
            val profile = profiles.firstOrNull { it.memberId == member.name }
            val hopPx = if (!reducedMotion && (isOnline || isSelf)) {
                (sin(ambientPhase * 1.8f + member.ordinal * 2f) * 5f).roundToInt()
            } else {
                0
            }
            val pxX = (widthPx * ax).roundToInt()
            val pxY = (heightPx * ay).roundToInt() + hopPx
            val ringColor = if (isSelf) MagicGoldLight else presence.availability.statusColor()

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .offset { IntOffset(pxX - 31.dp.roundToPx(), pxY - 34.dp.roundToPx()) }
                    .alpha(if (isOnline || isSelf) 1f else 0.88f)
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
                    // Subtle pulsing sonar ring when Online or ready to Ring All
                    if (!reducedMotion && (isOnline || isSelf)) {
                        Box(
                            modifier = Modifier
                                .size((54f * cratePulse).dp)
                                .clip(CircleShape)
                                .border(
                                    width = 1.6.dp,
                                    color = if (isSelf) MagicGoldLight.copy(alpha = 0.55f) else Color(0xFF22C55E).copy(alpha = 0.55f),
                                    shape = CircleShape
                                )
                        )
                    }

                    // Circled Profile Picture
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(50.dp)
                            .shadow(if (isOnline || isSelf) 12.dp else 6.dp, CircleShape, ambientColor = ringColor)
                            .clip(CircleShape)
                            .background(if (isOnline || isSelf) MagicPaperCream else Color(0xFFD7E3E8))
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

                    // Gleaming Voice Call Badge pinned on the circled avatar rim
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(22.dp)
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                if (isSelf) {
                                    Brush.linearGradient(listOf(MagicGoldLight, MagicSunsetAmber))
                                } else {
                                    Brush.linearGradient(listOf(Color(0xFF22C55E), Color(0xFF06B6D4)))
                                }
                            )
                            .border(1.5.dp, Color.White, CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isSelf) Icons.Rounded.PhoneInTalk else Icons.Rounded.Call,
                            contentDescription = if (isSelf) {
                                "Start 3-way family voice call"
                            } else {
                                "Voice call ${member.displayName}"
                            },
                            tint = if (isSelf) MagicObsidian else Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .offset(y = (-5).dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            if (isSelf) MagicObsidian.copy(alpha = 0.86f) else MagicObsidian.copy(alpha = 0.80f)
                        )
                        .border(
                            width = 0.8.dp,
                            color = if (isSelf) MagicGoldLight.copy(alpha = 0.7f) else Color(0xFF22C55E).copy(alpha = 0.65f),
                            shape = RoundedCornerShape(9.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 1.5.dp)
                ) {
                    Text(
                        text = if (isSelf) {
                            "Ring All"
                        } else {
                            member.displayName.substringBefore(" ")
                        },
                        color = if (isSelf) MagicGoldLight else MagicPaperCream,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }

        // 4th Family Member: Holy Moly floating happily on the beach — tap to talk live!
        val holyMolyHopPx = if (!reducedMotion) {
            (sin(ambientPhase * 2.1f + 1.2f) * 6.5f).roundToInt()
        } else {
            0
        }
        val hmX = (widthPx * 0.62f).roundToInt()
        val hmY = (heightPx * 0.78f).roundToInt() + holyMolyHopPx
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
                    .shadow(12.dp, CircleShape, ambientColor = MagicGoldLight, spotColor = MagicLagoonBright)
                    .clip(CircleShape)
                    .background(MagicPaperCream)
                    .border(
                        width = 2.8.dp,
                        brush = Brush.linearGradient(listOf(MagicGoldLight, MagicLagoonBright)),
                        shape = CircleShape
                    )
                    .padding(2.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_avatar_holy_moly_1796646224637),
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
                    .background(Brush.horizontalGradient(listOf(MagicGoldLight, MagicSunsetAmber)))
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "Holy Moly ✨",
                    color = MagicObsidian,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
        }

        // 7. Top Floating Island Live Event Pill (subtle translucent obsidian glass)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp, start = 12.dp, end = 12.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MagicObsidian.copy(alpha = 0.68f))
                .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MagicGoldLight,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = islandState.statusBanner,
                    color = MagicPaperCream,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ParachuteCrateMarker(
    drop: ParachuteDropItem,
    pulseScale: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeColor = when (drop.kind) {
        ParachuteDropKind.DOODLE -> Color(0xFF00F0FF)
        ParachuteDropKind.PHOTO_PEEK -> Color(0xFFFF007F)
        ParachuteDropKind.MINI_MISSION -> Color(0xFFFFBE0B)
        ParachuteDropKind.SOUND_SURPRISE -> Color(0xFF39FF14)
    }
    val icon = when (drop.kind) {
        ParachuteDropKind.DOODLE -> Icons.Rounded.AutoAwesome
        ParachuteDropKind.PHOTO_PEEK -> Icons.Rounded.PhotoCamera
        ParachuteDropKind.MINI_MISSION -> Icons.Rounded.Flag
        ParachuteDropKind.SOUND_SURPRISE -> Icons.Rounded.MusicNote
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .size(width = 72.dp, height = 84.dp)
            .clickable(onClick = onClick)
    ) {
        // Striped colorful parachute canopy + cords
        Canvas(modifier = Modifier.size(width = 52.dp, height = 28.dp)) {
            val w = size.width
            val h = size.height
            val canopyPath = Path().apply {
                moveTo(w * 0.08f, h * 0.62f)
                quadraticTo(w * 0.50f, -h * 0.25f, w * 0.92f, h * 0.62f)
                close()
            }
            drawPath(
                path = canopyPath,
                brush = Brush.horizontalGradient(listOf(badgeColor, MagicGoldLight, Color(0xFFFF5E7E)))
            )
            drawPath(
                path = canopyPath,
                color = Color.White.copy(alpha = 0.85f),
                style = Stroke(width = 2f)
            )
            // Parachute suspension cords
            drawLine(Color.White.copy(alpha = 0.85f), Offset(w * 0.14f, h * 0.60f), Offset(w * 0.36f, h), strokeWidth = 1.6f)
            drawLine(Color.White.copy(alpha = 0.85f), Offset(w * 0.50f, h * 0.56f), Offset(w * 0.50f, h), strokeWidth = 1.6f)
            drawLine(Color.White.copy(alpha = 0.85f), Offset(w * 0.86f, h * 0.60f), Offset(w * 0.64f, h), strokeWidth = 1.6f)
        }

        // Glowing mystery gift crate
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size((36 * pulseScale).dp)
                .shadow(10.dp, RoundedCornerShape(12.dp), ambientColor = badgeColor, spotColor = badgeColor)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.verticalGradient(listOf(MagicGoldLight, MagicSunsetAmber)))
                .border(2.dp, Color.White, RoundedCornerShape(12.dp))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Open ${drop.kind.label} parachute drop from ${drop.sender.displayName}",
                tint = MagicObsidian,
                modifier = Modifier.size(20.dp)
            )
        }

        // Tiny sender pill
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(badgeColor)
                .padding(horizontal = 6.dp, vertical = 1.dp)
        ) {
            Text(
                text = "TAP!",
                color = MagicObsidian,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}

private fun DrawScope.drawTwinklingSkyStars(phase: Float) {
    val spots = listOf(
        Offset(0.11f, 0.14f), Offset(0.26f, 0.09f), Offset(0.42f, 0.15f),
        Offset(0.64f, 0.10f), Offset(0.84f, 0.16f), Offset(0.91f, 0.25f)
    )
    spots.forEachIndexed { idx, norm ->
        val twinkle = (0.35f + 0.65f * ((sin(phase * 1.5f + idx * 1.4f) + 1f) / 2f))
        val pos = Offset(size.width * norm.x, size.height * norm.y)
        drawCircle(
            color = Color(0xFFFFF7CC).copy(alpha = twinkle * 0.85f),
            radius = 2.5f + twinkle * 2.5f,
            center = pos
        )
    }
}

private fun DrawScope.drawNeonFireworkBurst(
    center: Offset,
    progress: Float,
    palette: List<Color>
) {
    val alpha = (1f - progress * progress).coerceIn(0f, 1f)
    val maxRadius = size.minDimension * 0.22f
    val radius = maxRadius * (0.15f + 0.85f * (1f - (1f - progress) * (1f - progress)))

    // Outer glowing bloom shockwave
    drawCircle(
        color = palette[0].copy(alpha = alpha * 0.32f),
        radius = radius * 1.15f,
        center = center,
        style = Stroke(width = (6f * (1f - progress)).coerceAtLeast(1.2f))
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(palette[2].copy(alpha = alpha * 0.55f), Color.Transparent),
            center = center,
            radius = radius * 0.8f
        ),
        radius = radius * 0.8f,
        center = center
    )

    val rayCount = 16
    for (i in 0 until rayCount) {
        val angle = (i.toFloat() / rayCount) * (2f * PI.toFloat())
        val dist = radius * (if (i % 2 == 0) 1f else 0.72f)
        val tailDist = (dist - maxRadius * 0.24f).coerceAtLeast(0f)
        val gravityDrop = progress * progress * 24f
        val start = Offset(
            center.x + cos(angle) * tailDist,
            center.y + sin(angle) * tailDist + gravityDrop * 0.5f
        )
        val end = Offset(
            center.x + cos(angle) * dist,
            center.y + sin(angle) * dist + gravityDrop
        )
        val sparkColor = palette[i % palette.size]
        drawLine(
            color = sparkColor.copy(alpha = alpha),
            start = start,
            end = end,
            strokeWidth = (4.8f * (1f - progress * 0.6f)).coerceAtLeast(1.5f),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = (3.8f * (1f - progress * 0.5f)).coerceAtLeast(1.2f),
            center = end
        )
    }
}

private fun DrawScope.drawGoldenDropPlane(progress: Float, phase: Float) {
    val x = size.width * progress
    val y = size.height * (0.20f + sin(progress * PI.toFloat()) * -0.05f + sin(phase * 2f) * 0.008f)

    // Sparkling vapor trail behind plane
    for (i in 1..10) {
        val trailX = x - i * 16f
        val trailY = y + sin(i * 0.7f) * 3f
        val puffAlpha = ((1f - i / 11f) * 0.7f).coerceIn(0f, 1f)
        drawCircle(
            color = Color.White.copy(alpha = puffAlpha),
            radius = (8f - i * 0.55f).coerceAtLeast(2f),
            center = Offset(trailX, trailY)
        )
    }

    // Golden toy jet body
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(MagicGoldLight, MagicGoldPrimary, MagicGoldDeep)),
        topLeft = Offset(x - 24f, y - 10f),
        size = Size(48f, 20f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    // Tail fin
    val tail = Path().apply {
        moveTo(x - 22f, y - 8f)
        lineTo(x - 32f, y - 22f)
        lineTo(x - 12f, y - 10f)
        close()
    }
    drawPath(tail, color = MagicSunsetAmber)
    // Cockpit glass
    drawOval(
        color = Color(0xFF00F0FF),
        topLeft = Offset(x + 8f, y - 7f),
        size = Size(12f, 8f)
    )
    // Wing
    val wing = Path().apply {
        moveTo(x - 2f, y)
        lineTo(x - 14f, y + 16f)
        lineTo(x + 8f, y + 4f)
        close()
    }
    drawPath(wing, color = MagicGoldLight)
}

private fun DrawScope.drawConfettiVolcanoToy(
    center: Offset,
    eruptProgress: Float,
    ambientPhase: Float
) {
    val volcanoPath = Path().apply {
        moveTo(center.x - 32f, center.y + 24f)
        lineTo(center.x - 12f, center.y - 18f)
        lineTo(center.x + 12f, center.y - 18f)
        lineTo(center.x + 32f, center.y + 24f)
        close()
    }
    drawPath(
        volcanoPath,
        brush = Brush.verticalGradient(listOf(Color(0xFF8C3B2B), Color(0xFF4A2018)))
    )
    // Glowing lava crater rim
    drawOval(
        color = Color(0xFFFF6B35),
        topLeft = Offset(center.x - 13f, center.y - 22f),
        size = Size(26f, 9f)
    )
    val glowPulse = 0.5f + 0.5f * sin(ambientPhase * 2f)
    drawCircle(
        color = Color(0xFFFFBE0B).copy(alpha = 0.35f + glowPulse * 0.25f),
        radius = 16f + glowPulse * 6f,
        center = Offset(center.x, center.y - 20f)
    )

    // Erupting neon confetti burst when tapped!
    if (eruptProgress < 0.98f) {
        val alpha = (1f - eruptProgress).coerceIn(0f, 1f)
        val confettiColors = listOf(Color(0xFF00F0FF), Color(0xFFFF007F), Color(0xFF39FF14), Color(0xFFFFBE0B))
        for (i in 0 until 14) {
            val spreadAngle = -PI.toFloat() * 0.85f + (i / 13f) * (PI.toFloat() * 0.70f)
            val dist = 24f + eruptProgress * 92f * (0.7f + (i % 3) * 0.2f)
            val cx = center.x + cos(spreadAngle) * dist
            val cy = center.y - 20f + sin(spreadAngle) * dist + eruptProgress * eruptProgress * 46f
            drawCircle(
                color = confettiColors[i % confettiColors.size].copy(alpha = alpha),
                radius = 5.5f * (1f - eruptProgress * 0.4f),
                center = Offset(cx, cy)
            )
        }
    }
}

private fun DrawScope.drawLagoonSubmarineToy(
    center: Offset,
    bubbleProgress: Float,
    ambientPhase: Float
) {
    // Periscope
    drawLine(MagicGoldLight, Offset(center.x, center.y - 12f), Offset(center.x, center.y - 24f), strokeWidth = 4f, cap = StrokeCap.Round)
    drawLine(MagicGoldLight, Offset(center.x, center.y - 24f), Offset(center.x + 8f, center.y - 24f), strokeWidth = 4f, cap = StrokeCap.Round)
    // Hull
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFE066), MagicGoldPrimary, Color(0xFFE07A22))),
        topLeft = Offset(center.x - 28f, center.y - 13f),
        size = Size(56f, 26f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    // Porthole windows
    listOf(-12f, 0f, 12f).forEach { dx ->
        drawCircle(Color(0xFF00F0FF), radius = 5.2f, center = Offset(center.x + dx, center.y))
        drawCircle(Color.White.copy(alpha = 0.8f), radius = 5.2f, center = Offset(center.x + dx, center.y), style = Stroke(1.6f))
    }
    // Ambient bubbles + active bubble torpedo burst
    val count = if (bubbleProgress < 0.98f) 10 else 3
    for (i in 0 until count) {
        val t = if (bubbleProgress < 0.98f) bubbleProgress else ((ambientPhase / (2f * PI.toFloat()) + i * 0.3f) % 1f)
        val bx = center.x + 30f + i * 7f + sin(t * 6f + i) * 5f
        val by = center.y - t * 65f
        drawCircle(
            color = Color(0xFF00F0FF).copy(alpha = (1f - t) * 0.85f),
            radius = 3.5f + (i % 3) * 2f,
            center = Offset(bx, by),
            style = Stroke(2f)
        )
    }
}

private fun DrawScope.drawSpaceRocketToy(
    base: Offset,
    launchProgress: Float,
    ambientPhase: Float
) {
    // Rocket blasts high into the sky then floats gently back to pad!
    val lift = if (launchProgress < 0.98f) {
        sin(launchProgress * PI.toFloat()) * (size.height * 0.34f)
    } else {
        sin(ambientPhase * 1.5f) * 3f
    }
    val cy = base.y - lift

    // Exhaust fire & stars during blastoff
    if (launchProgress < 0.95f) {
        val flameLen = 28f + sin(launchProgress * 28f) * 10f
        val flame = Path().apply {
            moveTo(base.x - 10f, cy + 16f)
            lineTo(base.x, cy + 16f + flameLen)
            lineTo(base.x + 10f, cy + 16f)
            close()
        }
        drawPath(flame, brush = Brush.verticalGradient(listOf(Color(0xFFFFBE0B), Color(0xFFFF007F))))
    }

    // Rocket fins
    val leftFin = Path().apply {
        moveTo(base.x - 11f, cy + 4f)
        lineTo(base.x - 22f, cy + 20f)
        lineTo(base.x - 8f, cy + 16f)
        close()
    }
    val rightFin = Path().apply {
        moveTo(base.x + 11f, cy + 4f)
        lineTo(base.x + 22f, cy + 20f)
        lineTo(base.x + 8f, cy + 16f)
        close()
    }
    drawPath(leftFin, color = Color(0xFFFF007F))
    drawPath(rightFin, color = Color(0xFFFF007F))

    // Fuselage
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color.White, Color(0xFFE8F1F8), Color(0xFFC2D7EA))),
        topLeft = Offset(base.x - 12f, cy - 20f),
        size = Size(24f, 38f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    // Nose cone
    val nose = Path().apply {
        moveTo(base.x - 12f, cy - 12f)
        lineTo(base.x, cy - 34f)
        lineTo(base.x + 12f, cy - 12f)
        close()
    }
    drawPath(nose, color = Color(0xFFFF007F))
    // Window
    drawCircle(Color(0xFF00F0FF), radius = 5.5f, center = Offset(base.x, cy - 2f))
    drawCircle(MagicObsidian, radius = 5.5f, center = Offset(base.x, cy - 2f), style = Stroke(1.8f))
}

private fun DrawScope.drawLighthouseToy(
    center: Offset,
    phase: Float,
    boost: Float
) {
    val sweepDeg = sin(phase) * 28f
    rotate(degrees = sweepDeg, pivot = Offset(center.x, center.y - 22f)) {
        val beam = Path().apply {
            moveTo(center.x, center.y - 22f)
            lineTo(center.x - 110f, center.y - 52f)
            lineTo(center.x - 110f, center.y + 8f)
            close()
        }
        drawPath(
            beam,
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, MagicGoldLight.copy(alpha = 0.34f + boost * 0.4f)),
                startX = center.x - 110f,
                endX = center.x
            )
        )
    }

    // Tower body
    val tower = Path().apply {
        moveTo(center.x - 14f, center.y + 24f)
        lineTo(center.x - 9f, center.y - 18f)
        lineTo(center.x + 9f, center.y - 18f)
        lineTo(center.x + 14f, center.y + 24f)
        close()
    }
    drawPath(tower, color = Color.White)
    // Red stripe
    drawLine(Color(0xFFFF4D6D), Offset(center.x - 11f, center.y + 2f), Offset(center.x + 11f, center.y + 2f), strokeWidth = 8f)
    // Glowing beacon lamp
    drawCircle(
        color = MagicGoldLight.copy(alpha = 0.65f + boost * 0.35f),
        radius = 12f + boost * 14f,
        center = Offset(center.x, center.y - 22f)
    )
    drawCircle(Color.White, radius = 6f, center = Offset(center.x, center.y - 22f))
}

private fun DrawScope.drawRainbowBridgeToy(
    phase: Float,
    boost: Float
) {
    val bands = listOf(
        Color(0xFFFF007F),
        Color(0xFFFFBE0B),
        Color(0xFF39FF14),
        Color(0xFF00F0FF),
        Color(0xFFB5179E)
    )
    val baseAlpha = (0.48f + 0.14f * sin(phase) + boost * 0.38f).coerceIn(0.3f, 0.95f)
    bands.forEachIndexed { idx, col ->
        val inset = idx * 8f
        drawArc(
            color = col.copy(alpha = baseAlpha),
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(size.width * 0.12f + inset, size.height * 0.16f + inset),
            size = Size(size.width * 0.76f - inset * 2f, size.height * 0.46f - inset * 2f),
            style = Stroke(width = 7f, cap = StrokeCap.Round)
        )
    }
}
