package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyUnit
import com.example.data.model.TreasureChallenge
import com.example.data.model.TreasureTileDef
import com.example.data.model.TreasureTileType
import com.example.data.model.TreasureTrailEngine
import com.example.data.model.TreasureTrailState
import com.example.ui.game.ArcadeAudioEngine
import com.example.ui.theme.ButtercupGold
import com.example.ui.theme.ButtercupGoldDeep
import com.example.ui.theme.ButtercupGoldLight
import com.example.ui.theme.ClayCoral
import com.example.ui.theme.ClayCoralDeep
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
import com.example.ui.theme.MeadowLeafBright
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
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

private const val BOARD_COLS = 6
private const val BOARD_ROWS = 4

/**
 * Maps tile index 0..23 (#1..#24) to a crystal-clear Snakes-&-Ladders 4x6 grid:
 * - Bottom row (row 3): #1 START (left) -> #6 (right)
 * - Row 2:              #7 (right)      -> #12 (left)
 * - Row 1:              #13 (left)      -> #18 (right)
 * - Top row (row 0):    #19 (right)     -> #24 WIN! (top-left)
 */
private fun tileGridCell(tileIndex: Int): Pair<Int, Int> {
    val clamped = tileIndex.coerceIn(0, 23)
    val bandFromBottom = clamped / BOARD_COLS
    val row = (BOARD_ROWS - 1) - bandFromBottom
    val offsetInRow = clamped % BOARD_COLS
    val col = if (bandFromBottom % 2 == 0) offsetInRow else (BOARD_COLS - 1) - offsetInRow
    return col to row
}

private fun nextDirectionArrow(tileIndex: Int): String {
    if (tileIndex >= 23) return "👑"
    val (c1, r1) = tileGridCell(tileIndex)
    val (c2, r2) = tileGridCell(tileIndex + 1)
    return when {
        r2 < r1 -> "↑"
        c2 > c1 -> "→"
        else -> "←"
    }
}

private fun tokenColorForKey(playerKey: String): Color = when (playerKey) {
    FamilyMemberId.MITHUN.name -> LagoonTeal
    FamilyMemberId.MAFITHA.name -> ClayCoral
    FamilyMemberId.ZAYN.name -> ButtercupGold
    FamilyMemberId.KID_2.name -> MeadowLeafBright
    FamilyMemberId.KID_3.name -> Color(0xFF7B6EF6)
    TreasureTrailState.HOLY_MOLY_TOKEN_KEY -> MintGlowCta
    else -> LagoonTealLight
}

private fun shortPawnLabel(playerKey: String, familyUnit: FamilyUnit): String {
    if (playerKey == TreasureTrailState.HOLY_MOLY_TOKEN_KEY) return "Moly"
    val full = TreasureTrailEngine.displayNameForKey(playerKey, familyUnit).trim()
    return if (full.length <= 5) full else full.take(4)
}

/**
 * Full-screen Treasure Trail Multi-Day Family Board Game.
 * Built with large numbered 3D squares (1-24), clear action icons, hopping named tokens,
 * and a tactile tumbling 3D die so a 6-year-old understands it in 2 seconds.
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
    val turnPlayerName = TreasureTrailEngine.displayNameForKey(synced.suggestedTurnKey, familyUnit)
    val isHolyMolyTurnSuggested = synced.includeHolyMolyPlayer &&
        synced.suggestedTurnKey == TreasureTrailState.HOLY_MOLY_TOKEN_KEY

    val friendlyBanner = remember(synced.turnCount, synced.judgeBanner, turnPlayerName) {
        if (synced.turnCount == 0 && synced.winnerKey == null) {
            "Tap ROLL DICE below! First to reach 👑 #24 wins!"
        } else {
            synced.judgeBanner
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    text = "Race #1 → 👑 #24 • $turnPlayerName's turn",
                    color = if (isDark) MintGlowCta else LagoonTealDeep,
                    fontWeight = FontWeight.ExtraBold,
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
                    text = if (synced.includeHolyMolyPlayer) "Moly: Playing" else "Moly: Judge",
                    color = if (isDark) DarkOnSurface else LagoonTealInk,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }

        // 2. Judge Moly Live Callout + Instant Visual Tile Key
        Column(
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
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                        .size(30.dp)
                        .clip(CircleShape)
                        .border(1.6.dp, MintGlowCta, CircleShape)
                )
                Text(
                    text = friendlyBanner,
                    color = if (isDark) DarkOnSurface else LagoonTealInk,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            // Kid-friendly 1-line Legend Strip explaining every board icon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BoardLegendPill("⚡ +2 Ahead", Color(0xFF17B897), isDark)
                BoardLegendPill("🌊 -2 Back", ClayCoral, isDark)
                BoardLegendPill("🎁 +1 Key", ButtercupGoldDeep, isDark)
                BoardLegendPill("❓ Quiz +2", LagoonTeal, isDark)
                BoardLegendPill("👑 #24 Win", ButtercupGoldDeep, isDark)
            }
        }

        // 3. Crystal-Clear 24-Square Numbered 3D Snake Board (Weight 1f)
        Box(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .weight(1f)
                .magicalGlass(
                    cornerRadius = 26.dp,
                    darkMode = isDark,
                    tintColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                    surfaceAlpha = if (isDark) 0.78f else 0.88f,
                    elevation = 12.dp
                )
                .padding(8.dp)
                .testTag("treasure_trail_board")
        ) {
            TreasureTrailNumberedBoard(
                state = synced,
                familyUnit = familyUnit,
                playerKeys = playerKeys,
                isDark = isDark,
                reducedMotion = a11y.reducedMotion,
                modifier = Modifier.fillMaxSize()
            )

            // Judge Moly Quiz / Dare Overlay when landing on a ❓ QUIZ square
            val challenge = synced.activeChallenge
            val challengePlayerKey = synced.activeChallengePlayerKey
            this@Column.AnimatedVisibility(
                visible = challenge != null && challengePlayerKey != null,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(150)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(10.dp)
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

        // 4. Player Standings Strip (Shows Name + Exact Square #/24 + Keys + Crowns)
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
                            cornerRadius = 16.dp,
                            darkMode = isDark,
                            surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                            elevation = if (isSuggested) 8.dp else 4.dp,
                            ledgeDepth = 2.2.dp
                        )
                        .border(
                            width = if (isSuggested) 2.dp else 0.dp,
                            color = if (isSuggested) MintGlowCta else Color.Transparent,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(tokenColor)
                            .border(1.5.dp, PearlClayLight, CircleShape)
                    )
                    Text(
                        text = "$name • Sq $pos/24",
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

        // 5. Bottom Action Bar: Big Animated 3D Die + Roll Buttons
        if (synced.winnerKey != null) {
            val winnerName = TreasureTrailEngine.displayNameForKey(synced.winnerKey, familyUnit)
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .pearlClay3D(
                        cornerRadius = 24.dp,
                        darkMode = isDark,
                        surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                        elevation = 10.dp
                    )
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "👑", fontSize = 22.sp)
                    Text(
                        text = "$winnerName won Chapter ${synced.chapterNumber}!",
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
                        text = "Play Ch.${synced.chapterNumber + 1}",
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
                // Big Tactile 3D Tumbling Die (shows pips 1..6 and tumbles on every roll)
                Animated3DDieCube(
                    lastRoll = synced.lastDiceRoll,
                    turnCount = synced.turnCount,
                    isDark = isDark,
                    reducedMotion = a11y.reducedMotion,
                    enabled = canRoll,
                    onTapDie = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        ArcadeAudioEngine.playStarCatch(4)
                        onRollForSelf()
                    }
                )

                // Primary Roll Dice CTA
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1.35f)
                        .height(54.dp)
                        .clayPressScale(enabled = canRoll, reducedMotion = a11y.reducedMotion)
                        .claymorphic(
                            cornerRadius = 22.dp,
                            surfaceColor = if (canRoll) MintGlowCta else PearlClayBevel,
                            elevation = 9.dp,
                            shadowTint = MintGlowCtaDeep,
                            ledgeDepth = 3.4.dp
                        )
                        .clickable(enabled = canRoll) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            ArcadeAudioEngine.playStarCatch(4)
                            onRollForSelf()
                        }
                        .padding(horizontal = 12.dp)
                        .testTag("treasure_roll_self_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Casino,
                        contentDescription = null,
                        tint = MintGlowInk,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = "ROLL DICE ($selfShortName)",
                        color = MintGlowInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Secondary Holy Moly Turn Button when Holy Moly is playing
                if (synced.includeHolyMolyPlayer) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(0.95f)
                            .height(54.dp)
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
                            .padding(horizontal = 10.dp)
                            .testTag("treasure_roll_moly_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (isHolyMolyTurnSuggested) LagoonTealInk else if (isDark) MintGlowCta else LagoonTeal,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Moly Roll",
                            color = if (isHolyMolyTurnSuggested) LagoonTealInk else if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.5.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BoardLegendPill(
    text: String,
    accent: Color,
    isDark: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isDark) accent.copy(alpha = 0.22f) else accent.copy(alpha = 0.14f)
            )
            .border(
                width = 1.dp,
                color = accent.copy(alpha = if (isDark) 0.55f else 0.35f),
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = if (isDark) DarkOnSurface else LagoonTealInk,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.5.sp,
            maxLines = 1
        )
    }
}

/**
 * 24-Square Numbered 3D Snake Board with directional track connectors and step-by-step hopping player tokens.
 */
@Composable
private fun TreasureTrailNumberedBoard(
    state: TreasureTrailState,
    familyUnit: FamilyUnit,
    playerKeys: List<String>,
    isDark: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val infinite = rememberInfiniteTransition(label = "treasure_board_pulse")
    val winPulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = if (reducedMotion) 1f else 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "win_tile_pulse"
    )

    // Per-player animated floating board position (0f..23f) + vertical hop arc (0f..1f)
    val posAnimatables = remember { HashMap<String, Animatable<Float, *>>() }
    val hopArcAnimatables = remember { HashMap<String, Animatable<Float, *>>() }

    playerKeys.forEach { key ->
        val targetIdx = state.positionOf(key).coerceIn(0, 23).toFloat()
        val posAnim = posAnimatables.getOrPut(key) { Animatable(targetIdx) }
        val hopAnim = hopArcAnimatables.getOrPut(key) { Animatable(0f) }

        LaunchedEffect(key, targetIdx, reducedMotion) {
            val current = posAnim.value
            val diff = targetIdx - current
            if (abs(diff) < 0.01f) return@LaunchedEffect

            if (reducedMotion || abs(diff) > 10f) {
                posAnim.snapTo(targetIdx)
                hopAnim.snapTo(0f)
            } else {
                val startInt = current.roundToInt()
                val endInt = targetIdx.roundToInt()
                val stepDir = if (endInt >= startInt) 1 else -1
                var cursor = startInt
                while (cursor != endInt) {
                    val nextTile = cursor + stepDir
                    ArcadeAudioEngine.playBoardTap(stepDir > 0)
                    // Animate smooth hop arc across this square
                    hopAnim.snapTo(1f)
                    posAnim.animateTo(
                        targetValue = nextTile.toFloat(),
                        animationSpec = tween(durationMillis = 145, easing = FastOutSlowInEasing)
                    )
                    hopAnim.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 55)
                    )
                    cursor = nextTile
                }
                posAnim.snapTo(targetIdx)
                hopAnim.snapTo(0f)
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(LagoonNightTop, LagoonNightMid, LagoonNightBottom)
                    } else {
                        listOf(Color(0xFFD5F1F3), Color(0xFFBFE7EB), Color(0xFFCDEEE9))
                    }
                )
            )
            .padding(6.dp)
    ) {
        val boardW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val boardH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val gapPx = with(density) { 5.dp.toPx() }
        val cellW = ((boardW - gapPx * (BOARD_COLS - 1)) / BOARD_COLS).coerceAtLeast(10f)
        val cellH = ((boardH - gapPx * (BOARD_ROWS - 1)) / BOARD_ROWS).coerceAtLeast(10f)

        fun cellTopLeftPx(col: Int, row: Int): Offset = Offset(
            x = col * (cellW + gapPx),
            y = row * (cellH + gapPx)
        )

        fun tileCenterPx(tileIndex: Int): Offset {
            val (col, row) = tileGridCell(tileIndex)
            val tl = cellTopLeftPx(col, row)
            return Offset(tl.x + cellW * 0.5f, tl.y + cellH * 0.5f)
        }

        // Layer 1: Glowing Snake Track Connectors between consecutive squares 1 -> 2 -> ... -> 24
        Canvas(modifier = Modifier.fillMaxSize()) {
            val path = Path()
            for (idx in 0..23) {
                val c = tileCenterPx(idx)
                if (idx == 0) path.moveTo(c.x, c.y) else path.lineTo(c.x, c.y)
            }
            drawPath(
                path = path,
                color = if (isDark) LagoonGlassRim.copy(alpha = 0.35f) else LagoonTeal.copy(alpha = 0.28f),
                style = Stroke(
                    width = 8.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }

        // Layer 2: 24 Crisp Numbered 3D Tiles
        val cellWDp = with(density) { cellW.toDp() }
        val cellHDp = with(density) { cellH.toDp() }
        TreasureTrailEngine.boardTiles.forEach { tileDef ->
            val (col, row) = tileGridCell(tileDef.index)
            val tl = cellTopLeftPx(col, row)
            val isCastle = tileDef.type == TreasureTileType.CASTLE
            Box(
                modifier = Modifier
                    .offset { IntOffset(tl.x.roundToInt(), tl.y.roundToInt()) }
                    .size(width = cellWDp, height = cellHDp)
                    .graphicsLayer {
                        if (isCastle) {
                            scaleX = winPulse
                            scaleY = winPulse
                        }
                    }
            ) {
                BoardSquare3DTile(
                    tile = tileDef,
                    directionArrow = nextDirectionArrow(tileDef.index),
                    isDark = isDark
                )
            }
        }

        // Layer 3: Named & Illustrated 3D Player Pawns hopping square-by-square
        val restingGroups = playerKeys.groupBy { state.positionOf(it).coerceIn(0, 23) }
        val pawnWidthDp = 34.dp
        val pawnHeightDp = 40.dp
        val pawnHalfWPx = with(density) { (pawnWidthDp / 2).toPx() }
        val pawnHalfHPx = with(density) { (pawnHeightDp / 2).toPx() }
        val hopBounceMaxPx = with(density) { 12.dp.toPx() }

        playerKeys.forEach { playerKey ->
            val animPos = posAnimatables[playerKey]?.value ?: state.positionOf(playerKey).toFloat()
            val hopArc = hopArcAnimatables[playerKey]?.value ?: 0f
            val lowIdx = floor(animPos).toInt().coerceIn(0, 23)
            val highIdx = ceil(animPos).toInt().coerceIn(0, 23)
            val frac = (animPos - lowIdx).coerceIn(0f, 1f)

            val p1 = tileCenterPx(lowIdx)
            val p2 = tileCenterPx(highIdx)
            val interpX = p1.x + (p2.x - p1.x) * frac
            val interpY = p1.y + (p2.y - p1.y) * frac

            // Fan out slightly when multiple resting players share the same square
            val restingTile = state.positionOf(playerKey).coerceIn(0, 23)
            val siblings = restingGroups[restingTile].orEmpty()
            val sibIdx = siblings.indexOf(playerKey).coerceAtLeast(0)
            val isMoving = abs(animPos - restingTile) > 0.05f
            val spreadX = if (siblings.size <= 1 || isMoving) {
                0f
            } else {
                (sibIdx - (siblings.size - 1) / 2f) * with(density) { 13.dp.toPx() }
            }
            val spreadY = if (siblings.size <= 2 || isMoving) {
                0f
            } else {
                if (sibIdx % 2 == 0) -with(density) { 4.dp.toPx() } else with(density) { 5.dp.toPx() }
            }

            val bounceOffsetPx = sin(frac * PI).toFloat().coerceAtLeast(hopArc * 0.6f) * hopBounceMaxPx
            val finalX = (interpX + spreadX - pawnHalfWPx).roundToInt()
            val finalY = (interpY + spreadY - pawnHalfHPx - bounceOffsetPx).roundToInt()
            val isTurn = playerKey == state.suggestedTurnKey && state.winnerKey == null

            PlayerBoardPawn(
                playerKey = playerKey,
                shortLabel = shortPawnLabel(playerKey, familyUnit),
                isSuggestedTurn = isTurn,
                isDark = isDark,
                modifier = Modifier
                    .offset { IntOffset(finalX, finalY) }
                    .size(width = pawnWidthDp, height = pawnHeightDp)
            )
        }
    }
}

@Composable
private fun BoardSquare3DTile(
    tile: TreasureTileDef,
    directionArrow: String,
    isDark: Boolean
) {
    val numberLabel = "${tile.index + 1}"
    val (bgColor, rimColor, badgeEmoji, actionTag) = when (tile.type) {
        TreasureTileType.START -> TileVisualSpec(
            bg = if (isDark) Color(0xFF145E56) else Color(0xFFCCF8EC),
            rim = MintGlowCta,
            emoji = "🏁",
            tag = "START"
        )
        TreasureTileType.CASTLE -> TileVisualSpec(
            bg = if (isDark) Color(0xFF6E5110) else ButtercupGoldLight,
            rim = ButtercupGold,
            emoji = "👑",
            tag = "WIN!"
        )
        TreasureTileType.CHEST -> TileVisualSpec(
            bg = if (isDark) Color(0xFF5A4514) else Color(0xFFFFEBA8),
            rim = ButtercupGold,
            emoji = "🎁",
            tag = "KEY"
        )
        TreasureTileType.BOOST -> TileVisualSpec(
            bg = if (isDark) Color(0xFF125A4E) else Color(0xFFC4F7E5),
            rim = MintGlowCta,
            emoji = "⚡",
            tag = "+2"
        )
        TreasureTileType.SLIDE -> TileVisualSpec(
            bg = if (isDark) Color(0xFF5E252B) else Color(0xFFFFDADA),
            rim = ClayCoral,
            emoji = "🌊",
            tag = "-2"
        )
        TreasureTileType.JUDGE_CHALLENGE -> TileVisualSpec(
            bg = if (isDark) Color(0xFF164F5E) else Color(0xFFCBEFF5),
            rim = LagoonTealLight,
            emoji = "❓",
            tag = "QUIZ"
        )
        TreasureTileType.NORMAL -> TileVisualSpec(
            bg = if (isDark) Color(0xFF133D46) else PearlClayLight,
            rim = if (isDark) LagoonGlassRim.copy(alpha = 0.35f) else PearlClayBevel,
            emoji = "",
            tag = directionArrow
        )
    }

    val shape = RoundedCornerShape(13.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pearlClay3D(
                cornerRadius = 13.dp,
                darkMode = isDark,
                surfaceColor = bgColor,
                elevation = if (tile.type == TreasureTileType.CASTLE) 8.dp else 4.dp,
                ledgeDepth = 2.4.dp
            )
            .border(
                width = if (tile.type == TreasureTileType.NORMAL) 1.dp else 1.6.dp,
                color = rimColor,
                shape = shape
            )
            .padding(horizontal = 4.dp, vertical = 3.dp)
    ) {
        // Top-left crisp square number 1..24
        Text(
            text = numberLabel,
            color = if (isDark) DarkOnSurface else LagoonTealInk,
            fontWeight = FontWeight.Black,
            fontSize = 10.5.sp,
            maxLines = 1,
            modifier = Modifier.align(Alignment.TopStart)
        )

        // Top-right subtle direction arrow on special tiles so path flow is always clear
        if (tile.type != TreasureTileType.NORMAL && tile.type != TreasureTileType.CASTLE) {
            Text(
                text = directionArrow,
                color = (if (isDark) DarkOnSurfaceMuted else LagoonMutedInk).copy(alpha = 0.75f),
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                maxLines = 1,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }

        if (tile.type == TreasureTileType.NORMAL) {
            // Clean pearl stone with clear direction arrow in center
            Text(
                text = directionArrow,
                color = if (isDark) LagoonGlassRim.copy(alpha = 0.7f) else LagoonTeal.copy(alpha = 0.75f),
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = badgeEmoji,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Text(
                    text = actionTag,
                    color = if (isDark) DarkOnSurface else LagoonTealInk,
                    fontWeight = FontWeight.Black,
                    fontSize = 8.5.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
        }
    }
}

private data class TileVisualSpec(
    val bg: Color,
    val rim: Color,
    val emoji: String,
    val tag: String
)

@Composable
private fun PlayerBoardPawn(
    playerKey: String,
    shortLabel: String,
    isSuggestedTurn: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val fill = tokenColorForKey(playerKey)
    val isHolyMoly = playerKey == TreasureTrailState.HOLY_MOLY_TOKEN_KEY
    val initial = shortLabel.firstOrNull()?.uppercaseChar()?.toString() ?: "★"

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(if (isSuggestedTurn) 26.dp else 23.dp)
                .clip(CircleShape)
                .background(fill)
                .border(
                    width = if (isSuggestedTurn) 2.4.dp else 1.8.dp,
                    color = if (isSuggestedTurn) Color.White else PearlClayLight,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isHolyMoly) {
                Image(
                    painter = painterResource(id = R.drawable.img_avatar_holy_moly_1796646224637),
                    contentDescription = "Holy Moly token",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = initial,
                    color = if (fill == ButtercupGold || fill == MintGlowCta) LagoonTealInk else Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.5.sp,
                    maxLines = 1
                )
            }
        }

        // Crisp mini name tag pill directly under pawn
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(
                    if (isSuggestedTurn) {
                        MintGlowCta
                    } else if (isDark) {
                        Color(0xE6082930)
                    } else {
                        Color(0xF0FFFDF8)
                    }
                )
                .border(
                    width = 0.8.dp,
                    color = if (isSuggestedTurn) MintGlowInk.copy(alpha = 0.35f) else fill,
                    shape = RoundedCornerShape(6.dp)
                )
                .padding(horizontal = 3.5.dp, vertical = 0.5.dp)
        ) {
            Text(
                text = shortLabel,
                color = if (isSuggestedTurn) MintGlowInk else if (isDark) DarkOnSurface else LagoonTealInk,
                fontWeight = FontWeight.Black,
                fontSize = 7.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }
    }
}

/**
 * Tactile 3D Pearl Die Cube with real drawn pips (1..6) and lively tumble animation on every roll.
 */
@Composable
private fun Animated3DDieCube(
    lastRoll: Int,
    turnCount: Int,
    isDark: Boolean,
    reducedMotion: Boolean,
    enabled: Boolean,
    onTapDie: () -> Unit
) {
    var displayedFace by remember { mutableIntStateOf(if (lastRoll in 1..6) lastRoll else 6) }
    val spinAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(1f) }

    LaunchedEffect(turnCount, lastRoll) {
        if (lastRoll !in 1..6) return@LaunchedEffect
        if (reducedMotion || turnCount <= 0) {
            displayedFace = lastRoll
            return@LaunchedEffect
        }
        // Quick joyful 6-step dice tumble before landing on the rolled number
        val previewFaces = listOf(3, 6, 1, 5, 2, 4)
        scaleAnim.snapTo(1.14f)
        for (i in previewFaces.indices) {
            displayedFace = previewFaces[(i + turnCount) % previewFaces.size]
            spinAnim.animateTo(
                targetValue = if (i % 2 == 0) 14f else -14f,
                animationSpec = tween(durationMillis = 55, easing = LinearEasing)
            )
            delay(10)
        }
        displayedFace = lastRoll
        spinAnim.animateTo(0f, animationSpec = tween(90, easing = FastOutSlowInEasing))
        scaleAnim.animateTo(1f, animationSpec = tween(120, easing = FastOutSlowInEasing))
    }

    Box(
        modifier = Modifier
            .size(54.dp)
            .graphicsLayer {
                rotationZ = spinAnim.value
                scaleX = scaleAnim.value
                scaleY = scaleAnim.value
            }
            .clayPressScale(enabled = enabled, reducedMotion = reducedMotion)
            .pearlClay3D(
                cornerRadius = 16.dp,
                darkMode = isDark,
                surfaceColor = PearlClayLight,
                elevation = 9.dp,
                ledgeDepth = 3.5.dp
            )
            .border(
                width = 1.8.dp,
                color = if (lastRoll in 1..6) ButtercupGold else LagoonTealLight,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(enabled = enabled) { onTapDie() }
            .padding(8.dp)
            .testTag("treasure_dice_box"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val pipR = (w.coerceAtMost(h) * 0.115f).coerceAtLeast(2.5f)
            val pipColor = if (displayedFace == 1 || displayedFace == 4) ClayCoralDeep else LagoonTealInk

            val left = w * 0.23f
            val midX = w * 0.50f
            val right = w * 0.77f
            val top = h * 0.23f
            val midY = h * 0.50f
            val bot = h * 0.77f

            val pips: List<Offset> = when (displayedFace.coerceIn(1, 6)) {
                1 -> listOf(Offset(midX, midY))
                2 -> listOf(Offset(left, top), Offset(right, bot))
                3 -> listOf(Offset(left, top), Offset(midX, midY), Offset(right, bot))
                4 -> listOf(
                    Offset(left, top), Offset(right, top),
                    Offset(left, bot), Offset(right, bot)
                )
                5 -> listOf(
                    Offset(left, top), Offset(right, top),
                    Offset(midX, midY),
                    Offset(left, bot), Offset(right, bot)
                )
                else -> listOf(
                    Offset(left, top), Offset(right, top),
                    Offset(left, midY), Offset(right, midY),
                    Offset(left, bot), Offset(right, bot)
                )
            }

            pips.forEach { center ->
                drawCircle(
                    color = pipColor,
                    radius = pipR,
                    center = center
                )
            }
        }
    }
}

/**
 * Miniature live 4x6 numbered board preview embedded inside the Hero Card on FamilyPlayHubScreen.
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

    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(LagoonNightTop, LagoonNightMid, LagoonNightBottom)
                    } else {
                        listOf(Color(0xFFC9ECEF), Color(0xFFA9DDE2))
                    }
                )
            )
            .border(
                width = 1.4.dp,
                color = if (isDark) LagoonGlassRim.copy(alpha = 0.45f) else PearlClayLight,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(6.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val gap = 2.5.dp.toPx()
            val cellW = (w - gap * (BOARD_COLS - 1)) / BOARD_COLS
            val cellH = (h - gap * (BOARD_ROWS - 1)) / BOARD_ROWS

            TreasureTrailEngine.boardTiles.forEach { tile ->
                val (col, row) = tileGridCell(tile.index)
                val x = col * (cellW + gap)
                val y = row * (cellH + gap)
                val color = when (tile.type) {
                    TreasureTileType.START -> MintGlowCta
                    TreasureTileType.CASTLE -> ButtercupGold
                    TreasureTileType.CHEST -> ButtercupGoldLight
                    TreasureTileType.BOOST -> Color(0xFF7BF2DC)
                    TreasureTileType.SLIDE -> Color(0xFFFFB2B2)
                    TreasureTileType.JUDGE_CHALLENGE -> LagoonTealLight
                    TreasureTileType.NORMAL -> if (isDark) Color(0xFF194B55) else PearlClayLight
                }
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x, y),
                    size = Size(cellW, cellH),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }

            // Draw live player tokens on their squares
            val tokenR = (cellH.coerceAtMost(cellW) * 0.34f).coerceAtLeast(3f)
            playerKeys.forEachIndexed { idx, key ->
                val tileIdx = synced.positionOf(key).coerceIn(0, 23)
                val (col, row) = tileGridCell(tileIdx)
                val cx = col * (cellW + gap) + cellW * 0.5f + (idx - 1) * 2.dp.toPx()
                val cy = row * (cellH + gap) + cellH * 0.5f
                drawCircle(
                    color = tokenColorForKey(key),
                    radius = tokenR,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color.White,
                    radius = tokenR,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.1.dp.toPx())
                )
            }
        }

        // Tiny crisp corner markers "1" (bottom-left) and "👑 24" (top-left) so preview reads instantly as a board game
        Text(
            text = "👑24",
            fontSize = 8.sp,
            fontWeight = FontWeight.Black,
            color = if (isDark) PearlClayLight else LagoonTealInk,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 2.dp)
        )
        Text(
            text = "🏁1",
            fontSize = 8.sp,
            fontWeight = FontWeight.Black,
            color = if (isDark) PearlClayLight else LagoonTealInk,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 2.dp)
        )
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
            .border(
                width = 2.dp,
                color = ButtercupGold,
                shape = RoundedCornerShape(26.dp)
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
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(2.dp, ButtercupGold, CircleShape)
            )
            Column {
                Text(
                    text = "❓ Quiz Square • $playerName",
                    color = if (isDark) MintGlowCta else LagoonTealDeep,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.5.sp,
                    maxLines = 1
                )
                Text(
                    text = "Answer right for +${challenge.rewardSteps} squares & +${challenge.rewardStars} ★",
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
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            maxLines = 3,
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
