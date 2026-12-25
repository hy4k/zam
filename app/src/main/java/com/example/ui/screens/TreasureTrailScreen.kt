package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyUnit
import com.example.data.model.TreasureChallenge
import com.example.data.model.TreasureTileType
import com.example.data.model.TreasureTrailEngine
import com.example.data.model.TreasureTrailState
import com.example.ui.game.ArcadeAudioEngine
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
import com.example.ui.theme.PearlClayBevel
import com.example.ui.theme.PearlClayLight
import com.example.ui.theme.PearlClaySurface
import com.example.ui.theme.SeafoamShadowTint
import com.example.ui.theme.clayPressScale
import com.example.ui.theme.claymorphic
import com.example.ui.theme.magicalGlass
import com.example.ui.theme.pearlClay3D
import kotlin.math.PI
import kotlin.math.sin

// Winding S-curve normalized (x, y) coordinates for the 24 stepping-stones from Harbor (bottom-left) to Star Castle (top-right).
private val TRAIL_NODE_COORDS: List<Pair<Float, Float>> = listOf(
    // Row 0 (bottom, left -> right): Sunlit Harbor
    0.13f to 0.87f,
    0.27f to 0.89f,
    0.42f to 0.86f,
    0.58f to 0.88f,
    0.73f to 0.85f,
    0.86f to 0.79f,
    // Row 1 (right -> left): Emerald Meadow
    0.84f to 0.67f,
    0.70f to 0.64f,
    0.55f to 0.67f,
    0.40f to 0.64f,
    0.25f to 0.66f,
    0.13f to 0.59f,
    // Row 2 (left -> right): Crystal Lagoon
    0.15f to 0.46f,
    0.29f to 0.43f,
    0.44f to 0.46f,
    0.59f to 0.42f,
    0.74f to 0.45f,
    0.86f to 0.37f,
    // Row 3 (right -> top-center): Golden Ridge -> Star Castle
    0.82f to 0.25f,
    0.67f to 0.22f,
    0.52f to 0.25f,
    0.36f to 0.21f,
    0.24f to 0.14f,
    0.48f to 0.11f // Tile 23: Star Castle!
)

private fun tokenColorForKey(playerKey: String): Color = when (playerKey) {
    FamilyMemberId.MITHUN.name -> LagoonTeal
    FamilyMemberId.MAFITHA.name -> ClayCoral
    FamilyMemberId.ZAYN.name -> ButtercupGold
    FamilyMemberId.KID_2.name -> MeadowLeafBright
    FamilyMemberId.KID_3.name -> Color(0xFF8B7BF0)
    TreasureTrailState.HOLY_MOLY_TOKEN_KEY -> MintGlowCta
    else -> LagoonTealLight
}

/**
 * Full-screen Treasure Trail Multi-Day Family Board Game.
 * Supports live evening sessions OR drop-in turns across days with Holy Moly as Player & Judge.
 */
@Composable
fun TreasureTrailScreen(
    state: TreasureTrailState,
    familyUnit: FamilyUnit,
    selfMember: FamilyMemberId,
    onRollForSelf: () -> Unit,
    onRollForHolyMoly: () -> Unit,
    onAnswerChallenge: (Int) -> Unit,
    onToggleHolyMolyPlayer: () -> Unit,
    onStartNextChapter: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val a11y = LocalKinNestAccessibility.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.25f

    val synced = remember(state, familyUnit) {
        TreasureTrailEngine.ensurePlayersSynced(state, familyUnit)
    }
    val playerKeys = remember(synced, familyUnit) { synced.activePlayerKeys(familyUnit) }
    val selfShortName = familyUnit.shortNameFor(selfMember)
    val dayCount = synced.currentDayCount()
    val isHolyMolyTurnSuggested = synced.includeHolyMolyPlayer &&
        synced.suggestedTurnKey == TreasureTrailState.HOLY_MOLY_TOKEN_KEY

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Clean Top Header Bar
        Row(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clayPressScale(reducedMotion = a11y.reducedMotion)
                    .pearlClay3D(
                        cornerRadius = 14.dp,
                        darkMode = isDark,
                        surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                        elevation = 6.dp,
                        ledgeDepth = 2.5.dp
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBack()
                    }
                    .testTag("treasure_trail_back"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Family Play",
                    tint = if (isDark) DarkOnSurface else LagoonTealInk,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Treasure Trail • Ch.${synced.chapterNumber}",
                    color = if (isDark) DarkOnSurface else LagoonTealInk,
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Day $dayCount • ${TreasureTrailEngine.displayNameForKey(synced.suggestedTurnKey, familyUnit)}'s turn",
                    color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Toggle Holy Moly as Player + Judge vs Judge Only
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .clayPressScale(reducedMotion = a11y.reducedMotion)
                    .pearlClay3D(
                        cornerRadius = 16.dp,
                        darkMode = isDark,
                        surfaceColor = if (synced.includeHolyMolyPlayer) {
                            if (isDark) Color(0xFF17555F) else Color(0xFFDDF5F3)
                        } else {
                            if (isDark) LagoonGlassSurface else PearlClaySurface
                        },
                        elevation = 5.dp,
                        ledgeDepth = 2.4.dp
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleHolyMolyPlayer()
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("treasure_toggle_moly_player")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = if (isDark) MintGlowCta else LagoonTealDeep,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (synced.includeHolyMolyPlayer) "Moly: Player" else "Moly: Judge",
                    color = if (isDark) DarkOnSurface else LagoonTealInk,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }

        // 2. Judge Moly 1-Line Live Commentary Strip
        Row(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .pearlClay3D(
                    cornerRadius = 20.dp,
                    darkMode = isDark,
                    surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                    elevation = 6.dp,
                    ledgeDepth = 2.6.dp
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_avatar_holy_moly_1796646224637),
                contentDescription = "Judge Holy Moly",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .border(1.6.dp, MintGlowCta, CircleShape)
            )
            Text(
                text = synced.judgeBanner,
                color = if (isDark) DarkOnSurface else LagoonTealInk,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }

        // 3. 3D Miniature Storybook Island Board (Weight 1f)
        Box(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .weight(1f)
                .magicalGlass(
                    cornerRadius = 30.dp,
                    darkMode = isDark,
                    tintColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                    surfaceAlpha = if (isDark) 0.65f else 0.78f,
                    elevation = 14.dp
                )
                .padding(6.dp)
                .testTag("treasure_trail_board")
        ) {
            TreasureTrailIslandCanvas(
                state = synced,
                playerKeys = playerKeys,
                isDark = isDark,
                reducedMotion = a11y.reducedMotion,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))
            )

            // Judge Moly Challenge Overlay (when someone lands on a Judge tile)
            val challenge = synced.activeChallenge
            val challengePlayerKey = synced.activeChallengePlayerKey
            this@Column.AnimatedVisibility(
                visible = challenge != null && challengePlayerKey != null,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(150)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(12.dp)
            ) {
                if (challenge != null && challengePlayerKey != null) {
                    JudgeMolyChallengeCard(
                        challenge = challenge,
                        playerName = TreasureTrailEngine.displayNameForKey(challengePlayerKey, familyUnit),
                        isDark = isDark,
                        reducedMotion = a11y.reducedMotion,
                        onSelectOption = { optIndex ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (optIndex == challenge.correctIndex) {
                                ArcadeAudioEngine.playVictoryFanfare()
                            } else {
                                ArcadeAudioEngine.playStarCatch(1)
                            }
                            onAnswerChallenge(optIndex)
                        }
                    )
                }
            }
        }

        // 4. Compact Player Progress Strip (Tile #, Golden Keys, Season Crowns)
        Row(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            playerKeys.forEach { key ->
                val isSuggested = key == synced.suggestedTurnKey && synced.winnerKey == null
                val name = TreasureTrailEngine.displayNameForKey(key, familyUnit)
                val pos = synced.positionOf(key) + 1
                val keys = synced.keysOf(key)
                val crowns = synced.crownsOf(key)
                val tokenColor = tokenColorForKey(key)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .pearlClay3D(
                            cornerRadius = 18.dp,
                            darkMode = isDark,
                            surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                            elevation = if (isSuggested) 8.dp else 4.dp,
                            ledgeDepth = 2.4.dp
                        )
                        .border(
                            width = if (isSuggested) 1.8.dp else 0.dp,
                            color = if (isSuggested) MintGlowCta else Color.Transparent,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(tokenColor)
                            .border(1.4.dp, PearlClayLight, CircleShape)
                    )
                    Text(
                        text = "$name #$pos",
                        color = if (isDark) DarkOnSurface else LagoonTealInk,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        maxLines = 1
                    )
                    if (keys > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                tint = ButtercupGoldDeep,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "$keys",
                                color = if (isDark) ButtercupGoldLight else ButtercupGoldDeep,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                        }
                    }
                    if (crowns > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = ButtercupGold,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "$crowns",
                                color = if (isDark) ButtercupGoldLight else ButtercupGoldDeep,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // 5. Bottom Action Bar (Roll Die / Moly's Turn / Next Chapter)
        if (synced.winnerKey != null) {
            val winnerName = TreasureTrailEngine.displayNameForKey(synced.winnerKey, familyUnit)
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .pearlClay3D(
                        cornerRadius = 24.dp,
                        darkMode = isDark,
                        surfaceColor = if (isDark) LagoonGlassSurface else PearlClaySurface,
                        elevation = 10.dp
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = ButtercupGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "$winnerName wins Ch.${synced.chapterNumber}!",
                        color = if (isDark) DarkOnSurface else LagoonTealInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .clayPressScale(reducedMotion = a11y.reducedMotion)
                        .claymorphic(
                            cornerRadius = 20.dp,
                            surfaceColor = MintGlowCta,
                            elevation = 8.dp,
                            shadowTint = MintGlowCtaDeep,
                            ledgeDepth = 3.dp
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            ArcadeAudioEngine.playVictoryFanfare()
                            onStartNextChapter()
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("treasure_next_chapter_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Chapter ${synced.chapterNumber + 1}",
                        color = MintGlowInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }
            }
        } else {
            val canRoll = synced.activeChallenge == null
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Primary Roll Button for current user (Drop-in friendly anytime!)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1.3f)
                        .clayPressScale(enabled = canRoll, reducedMotion = a11y.reducedMotion)
                        .claymorphic(
                            cornerRadius = 22.dp,
                            surfaceColor = if (canRoll) MintGlowCta else PearlClayBevel,
                            elevation = 9.dp,
                            shadowTint = MintGlowCtaDeep,
                            ledgeDepth = 3.2.dp
                        )
                        .clickable(enabled = canRoll) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            ArcadeAudioEngine.playStarCatch(4)
                            onRollForSelf()
                        }
                        .padding(horizontal = 14.dp, vertical = 13.dp)
                        .testTag("treasure_roll_self_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Casino,
                        contentDescription = null,
                        tint = MintGlowInk,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = "Roll ($selfShortName)",
                        color = MintGlowInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Secondary Holy Moly Turn Button when Holy Moly is playing on the board
                if (synced.includeHolyMolyPlayer) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clayPressScale(enabled = canRoll, reducedMotion = a11y.reducedMotion)
                            .pearlClay3D(
                                cornerRadius = 22.dp,
                                darkMode = isDark,
                                surfaceColor = if (isHolyMolyTurnSuggested) {
                                    ButtercupGold
                                } else if (isDark) {
                                    LagoonGlassSurface
                                } else {
                                    PearlClayLight
                                },
                                elevation = 7.dp,
                                ledgeDepth = 3.dp
                            )
                            .clickable(enabled = canRoll) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                ArcadeAudioEngine.playStarCatch(6)
                                onRollForHolyMoly()
                            }
                            .padding(horizontal = 12.dp, vertical = 13.dp)
                            .testTag("treasure_roll_moly_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (isHolyMolyTurnSuggested) LagoonTealInk else if (isDark) MintGlowCta else LagoonTeal,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Moly Turn",
                            color = if (isHolyMolyTurnSuggested) LagoonTealInk else if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Miniature live board preview embedded directly inside the Hero Card on the Family Play Hub!
 */
@Composable
fun TreasureTrailMiniPreview(
    state: TreasureTrailState,
    familyUnit: FamilyUnit,
    isDark: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val synced = remember(state, familyUnit) {
        TreasureTrailEngine.ensurePlayersSynced(state, familyUnit)
    }
    val playerKeys = remember(synced, familyUnit) { synced.activePlayerKeys(familyUnit) }
    TreasureTrailIslandCanvas(
        state = synced,
        playerKeys = playerKeys,
        isDark = isDark,
        reducedMotion = reducedMotion,
        isMiniPreview = true,
        modifier = modifier
    )
}

@Composable
private fun TreasureTrailIslandCanvas(
    state: TreasureTrailState,
    playerKeys: List<String>,
    isDark: Boolean,
    reducedMotion: Boolean,
    isMiniPreview: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "treasure_island_water")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (reducedMotion) 0f else (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "island_wave"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = if (reducedMotion) 1f else 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "castle_pulse"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // 1. Coastal Lagoon Water Backdrop
        drawRect(
            brush = Brush.verticalGradient(
                colors = if (isDark) {
                    listOf(Color(0xFF062A31), LagoonNightMid, LagoonNightBottom)
                } else {
                    listOf(Color(0xFF9EDCE1), Color(0xFF7CCCD4), Color(0xFF63BAC4))
                }
            )
        )

        // Gentle water ripple rings around the island
        val rippleShift = if (reducedMotion) 0f else sin(wavePhase) * 4.dp.toPx()
        drawOval(
            color = PearlClayLight.copy(alpha = if (isDark) 0.14f else 0.36f),
            topLeft = Offset(w * 0.04f - rippleShift, h * 0.05f),
            size = Size(w * 0.92f + rippleShift * 2f, h * 0.90f),
            style = Stroke(width = 2.dp.toPx())
        )

        // 2. Sculpted 3D Sandy Shore Rim
        drawOval(
            brush = Brush.verticalGradient(
                colors = if (isDark) {
                    listOf(Color(0xFF225B5A), Color(0xFF123B3E))
                } else {
                    listOf(PearlClayLight, PearlClaySurface, PearlClayBevel)
                }
            ),
            topLeft = Offset(w * 0.06f, h * 0.06f),
            size = Size(w * 0.88f, h * 0.88f)
        )

        // 3. Lush Miniature Botanical Meadow Island Body (Ref 2)
        drawOval(
            brush = Brush.verticalGradient(
                colors = if (isDark) {
                    listOf(Color(0xFF1F6E65), Color(0xFF134B4A), Color(0xFF0B3236))
                } else {
                    listOf(MeadowLeafBright, MeadowBokehTop, MeadowMossMid)
                }
            ),
            topLeft = Offset(w * 0.09f, h * 0.085f),
            size = Size(w * 0.82f, h * 0.82f)
        )

        // Soft sunlit ridge highlight on top of island
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (isDark) MintGlowCta else ButtercupGoldLight).copy(alpha = 0.24f),
                    Color.Transparent
                ),
                center = Offset(w * 0.48f, h * 0.14f),
                radius = w * 0.34f
            ),
            center = Offset(w * 0.48f, h * 0.14f),
            radius = w * 0.34f
        )

        // 4. Winding Pearl Trail Path Connecting All 24 Stones
        val path = Path()
        TRAIL_NODE_COORDS.forEachIndexed { index, (nx, ny) ->
            val pt = Offset(w * nx, h * ny)
            if (index == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
        }
        drawPath(
            path = path,
            color = (if (isDark) LagoonGlassRim else PearlClayLight).copy(alpha = 0.55f),
            style = Stroke(
                width = if (isMiniPreview) 4.dp.toPx() else 9.dp.toPx(),
                cap = StrokeCap.Round
            )
        )

        // 5. 24 Sculpted 3D Stepping Stones
        val baseStoneR = if (isMiniPreview) 4.2.dp.toPx() else 10.5.dp.toPx()
        TreasureTrailEngine.boardTiles.forEach { tile ->
            val (nx, ny) = TRAIL_NODE_COORDS[tile.index]
            val center = Offset(w * nx, h * ny)
            val stoneRadius = if (tile.type == TreasureTileType.CASTLE) baseStoneR * 1.45f else baseStoneR
            val stoneColor = when (tile.type) {
                TreasureTileType.START -> LagoonTealLight
                TreasureTileType.NORMAL -> PearlClayLight
                TreasureTileType.BOOST -> MintGlowCta
                TreasureTileType.SLIDE -> ClayCoral
                TreasureTileType.CHEST -> ButtercupGold
                TreasureTileType.JUDGE_CHALLENGE -> LagoonTeal
                TreasureTileType.CASTLE -> ButtercupGoldLight
            }

            if (tile.type == TreasureTileType.CASTLE) {
                drawCircle(
                    color = ButtercupGoldLight.copy(alpha = 0.35f),
                    radius = stoneRadius * 1.65f * pulse,
                    center = center
                )
            }

            // 3D bottom lip shadow
            drawCircle(
                color = SeafoamShadowTint.copy(alpha = 0.32f),
                radius = stoneRadius,
                center = Offset(center.x, center.y + (if (isMiniPreview) 1.5.dp.toPx() else 3.dp.toPx()))
            )
            // Stone top face
            drawCircle(
                color = stoneColor,
                radius = stoneRadius,
                center = center
            )
            // Crisp specular rim
            drawCircle(
                color = Color.White.copy(alpha = 0.72f),
                radius = stoneRadius * 0.85f,
                center = center,
                style = Stroke(width = if (isMiniPreview) 0.8.dp.toPx() else 1.4.dp.toPx())
            )
        }

        // 6. Active Family Tokens + Holy Moly Token (grouped neatly if sharing a stone)
        val groupedByTile = playerKeys.groupBy { state.positionOf(it).coerceIn(0, TRAIL_NODE_COORDS.lastIndex) }
        val tokenR = if (isMiniPreview) 5.5.dp.toPx() else 11.5.dp.toPx()
        groupedByTile.forEach { (tileIdx, keysOnTile) ->
            val (nx, ny) = TRAIL_NODE_COORDS[tileIdx]
            val baseCenter = Offset(w * nx, h * ny)
            keysOnTile.forEachIndexed { offsetIdx, playerKey ->
                val spread = if (keysOnTile.size == 1) 0f else (offsetIdx - (keysOnTile.size - 1) / 2f) * tokenR * 1.15f
                val tokenCenter = Offset(baseCenter.x + spread, baseCenter.y - (if (isMiniPreview) 2.dp.toPx() else 6.dp.toPx()))
                val fill = tokenColorForKey(playerKey)
                val isSuggested = playerKey == state.suggestedTurnKey

                if (isSuggested && !isMiniPreview) {
                    drawCircle(
                        color = MintGlowCta.copy(alpha = 0.38f),
                        radius = tokenR * 1.55f * pulse,
                        center = tokenCenter
                    )
                }

                // Token ground drop shadow
                drawCircle(
                    color = Color(0x44062228),
                    radius = tokenR,
                    center = Offset(tokenCenter.x, tokenCenter.y + 2.5.dp.toPx())
                )
                // Sculpted 3D Pawn Orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.85f), fill, fill),
                        center = Offset(tokenCenter.x - tokenR * 0.28f, tokenCenter.y - tokenR * 0.28f),
                        radius = tokenR * 1.4f
                    ),
                    radius = tokenR,
                    center = tokenCenter
                )
                drawCircle(
                    color = PearlClayLight,
                    radius = tokenR,
                    center = tokenCenter,
                    style = Stroke(width = if (isMiniPreview) 1.2.dp.toPx() else 2.2.dp.toPx())
                )
            }
        }
    }
}

@Composable
private fun JudgeMolyChallengeCard(
    challenge: TreasureChallenge,
    playerName: String,
    isDark: Boolean,
    reducedMotion: Boolean,
    onSelectOption: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .pearlClay3D(
                cornerRadius = 26.dp,
                darkMode = isDark,
                surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                elevation = 16.dp,
                ledgeDepth = 4.dp
            )
            .padding(16.dp)
            .testTag("treasure_judge_challenge_card"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_avatar_holy_moly_1796646224637),
                contentDescription = "Judge Holy Moly",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .border(2.dp, ButtercupGold, CircleShape)
            )
            Column {
                Text(
                    text = "Judge Moly • For $playerName",
                    color = if (isDark) MintGlowCta else LagoonTealDeep,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    maxLines = 1
                )
                Text(
                    text = "+${challenge.rewardSteps} bonus steps & +${challenge.rewardStars} ★",
                    color = if (isDark) ButtercupGoldLight else ButtercupGoldDeep,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }

        Text(
            text = challenge.prompt,
            color = if (isDark) DarkOnSurface else LagoonTealInk,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.5.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            challenge.options.forEachIndexed { index, optionLabel ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clayPressScale(reducedMotion = reducedMotion)
                        .claymorphic(
                            cornerRadius = 18.dp,
                            surfaceColor = if (challenge.isRealWorldDare && index == 0) {
                                MintGlowCta
                            } else if (isDark) {
                                Color(0xFF1A525C)
                            } else {
                                PearlClaySurface
                            },
                            elevation = 6.dp,
                            shadowTint = SeafoamShadowTint,
                            ledgeDepth = 2.6.dp
                        )
                        .clickable { onSelectOption(index) }
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                        .testTag("treasure_challenge_option_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = optionLabel,
                        color = if (challenge.isRealWorldDare && index == 0) {
                            MintGlowInk
                        } else if (isDark) {
                            DarkOnSurface
                        } else {
                            LagoonTealInk
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
