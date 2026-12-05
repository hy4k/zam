package com.example.ui.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ClayActionButton
import com.example.ui.components.ClayTextOnLight
import com.example.ui.components.Text3D
import com.example.ui.theme.ClayAqua
import com.example.ui.theme.ClayAquaDeep
import com.example.ui.theme.ClayCoral
import com.example.ui.theme.ClayCoralDeep
import com.example.ui.theme.ClayDeepTealInk
import com.example.ui.theme.ClayHoney
import com.example.ui.theme.ClayHoneyDeep
import com.example.ui.theme.ClayMutedInk
import com.example.ui.theme.ClayPeach
import com.example.ui.theme.ClaySage
import com.example.ui.theme.ClaySageDeep
import com.example.ui.theme.ClayTealShadow
import com.example.ui.theme.ClayTextCream
import com.example.ui.theme.ClayVanilla
import com.example.ui.theme.ClayVanillaLight
import com.example.ui.theme.VibrantViolet
import com.example.ui.theme.VibrantVioletDeep
import com.example.ui.theme.claymorphic

/**
 * Comprehensive, 6-year-old-friendly Rulebook for "SNAP ROPE! — The Magnetic Treasure Ring".
 * Works seamlessly both for playing digitally on the phone AND physically on the family table
 * with real magnetic stones and a rope loop!
 */
@Composable
fun SnapRopeRulebookView(
    onStartPlaying: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("snap_rope_rulebook"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Hero Title Card
        item {
            Box(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .claymorphic(
                        cornerRadius = 28.dp,
                        surfaceColor = VibrantViolet,
                        elevation = 14.dp,
                        shadowTint = ClayTealShadow,
                        ledgeDepth = 6.dp
                    )
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ClayVanillaLight.copy(alpha = 0.24f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Groups,
                                    contentDescription = null,
                                    tint = ClayTextCream,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text3D(
                                    text = "2–3 PLAYERS • AGES 6+",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp
                                    ),
                                    depthDp = 0.8.dp
                                )
                            }
                        }
                    }

                    Text3D(
                        text = "SNAP ROPE!",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 26.sp
                        ),
                        depthDp = 1.6.dp
                    )
                    Text3D(
                        text = "The Magnetic Treasure Ring — Sneak shiny magnetic stones inside the rope without letting them CLICK together!",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 20.sp
                        ),
                        textColor = ClayVanillaLight,
                        depthDp = 0.6.dp
                    )
                }
            }
        }

        // 2. Meet the 4 Magnetic Stones
        item {
            RulebookSectionCard(
                title = "Meet the 4 Magnetic Stones",
                subtitle = "Bigger treasure = stronger secret pull!",
                accentColor = ClayAqua,
                surfaceColor = ClayVanillaLight
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MagnetStoneType.entries.forEach { stone ->
                        val riskTip = when (stone) {
                            MagnetStoneType.NORMAL -> "Calm & easy — great safe starter stone."
                            MagnetStoneType.SILVER -> "Medium tug — leave a finger's space!"
                            MagnetStoneType.GOLDEN -> "Strong pull — watch out for nearby stones!"
                            MagnetStoneType.DIAMOND -> "HUGE pull & high risk — 100 pts if it stays still!"
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(ClayVanilla)
                                .border(1.dp, stone.primaryColor.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(stone.highlightColor, stone.primaryColor, stone.deepColor)
                                        )
                                    )
                                    .border(1.5.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text3D(
                                    text = "${stone.points}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = if (stone.points >= 100) 9.sp else 11.sp
                                    ),
                                    depthDp = 0.7.dp
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ClayTextOnLight(
                                        text = stone.displayName,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        textColor = ClayDeepTealInk,
                                        depthDp = 0.4.dp
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = stone.primaryColor.copy(alpha = 0.16f)
                                    ) {
                                        ClayTextOnLight(
                                            text = "${stone.points} ${if (stone.points == 1) "pt" else "pts"} • ${stone.pullLabel}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 10.sp
                                            ),
                                            textColor = stone.deepColor,
                                            depthDp = 0.dp,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                ClayTextOnLight(
                                    text = riskTip,
                                    style = MaterialTheme.typography.bodySmall,
                                    textColor = ClayMutedInk,
                                    depthDp = 0.dp
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Turn-by-Turn Steps (Tailored for a 6-Year-Old!)
        item {
            RulebookSectionCard(
                title = "How to Play (4 Easy Steps!)",
                subtitle = "Youngest player (Adam!) goes first!",
                accentColor = ClayHoney,
                surfaceColor = ClayPeach
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    RulebookStepRow(
                        number = "1",
                        badgeColor = ClayAqua,
                        title = "Make the Rope Ring",
                        body = "Lay the rope in a big circle on the table (or play right here on screen!). Each player gets 4 Normal, 2 Silver, 2 Golden, and 1 Diamond stone."
                    )
                    RulebookStepRow(
                        number = "2",
                        badgeColor = ClayHoney,
                        title = "Pick Your Treasure",
                        body = "On your turn, choose 1 stone from your hand. Want safe points (1 or 5) or a brave jump (10 or 100)?"
                    )
                    RulebookStepRow(
                        number = "3",
                        badgeColor = ClaySage,
                        title = "Place It & Freeze!",
                        body = "Gently set your stone inside the rope loop, lift your hand, and count \"1… 2… 3… NO SNAP!\""
                    )
                    RulebookStepRow(
                        number = "4",
                        badgeColor = ClayCoral,
                        title = "Score or Scoop!",
                        body = "If no stones click together, you score that stone's points! If ANY magnets SNAP together, scoop the stuck clump back into your pouch and score 0 this turn."
                    )
                }
            }
        }

        // 4. Catch-Up Mechanic ("Lucky Magnet Shield!")
        item {
            Box(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .claymorphic(
                        cornerRadius = 26.dp,
                        surfaceColor = ClaySage,
                        elevation = 12.dp,
                        shadowTint = ClayTealShadow,
                        ledgeDepth = 5.dp
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Catch-up mechanic",
                            tint = ClayTextCream,
                            modifier = Modifier.size(22.dp)
                        )
                        Text3D(
                            text = "Catch-Up Power: Lucky Magnet Shield!",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            depthDp = 1.2.dp
                        )
                    }
                    Text3D(
                        text = "Caused an early SNAP? Don't worry — a collapse actually gives you a Hero Comeback!",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        textColor = ClayVanillaLight,
                        depthDp = 0.5.dp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text3D(
                            text = "• Half-Pull Shield (In-App): You automatically earn a Lucky Magnet Shield! Tap it on your next turn to shrink your stone's magnetic pull in half — making a 10-pt Gold or 100-pt Diamond way easier to land!",
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            textColor = ClayTextCream,
                            depthDp = 0.4.dp
                        )
                        Text3D(
                            text = "• Wiggle Rope Rescue (Physical Tabletop): When playing with real rope, a snapped player earns a Rescue Token — on their next turn they may gently stretch the rope outward by 2 fingers to open up a safe hiding spot!",
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            textColor = ClayTextCream,
                            depthDp = 0.4.dp
                        )
                        Text3D(
                            text = "• Treasure Scoop Bonus: Any Silver, Golden, or Diamond stones you scooped go back into your pouch on a much emptier ring — ready for a giant comeback!",
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            textColor = ClayTextCream,
                            depthDp = 0.4.dp
                        )
                    }
                }
            }
        }

        // 5. Win, Loss & Scoring Conditions
        item {
            RulebookSectionCard(
                title = "Winning, Scoring & Fair Play",
                subtitle = "Nobody gets eliminated — everyone plays to the finish!",
                accentColor = ClayCoral,
                surfaceColor = ClayVanillaLight
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = ClayHoneyDeep,
                            modifier = Modifier.size(19.dp)
                        )
                        ClayTextOnLight(
                            text = "How the Game Ends: As soon as any player places their very last stone safely inside the rope, they earn a +20 Empty-Pouch Bonus and the game finishes!",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp),
                            textColor = ClayDeepTealInk,
                            depthDp = 0.dp
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = VibrantVioletDeep,
                            modifier = Modifier.size(19.dp)
                        )
                        ClayTextOnLight(
                            text = "Who Wins: Count up every point you scored (Normal 1, Silver 5, Golden 10, Diamond 100 + any Empty-Pouch Bonus). Highest total score wins the Snap Rope Trophy! Even if someone finishes fast with small stones, a brave 100-pt Diamond landing can steal the victory!",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp),
                            textColor = ClayDeepTealInk,
                            depthDp = 0.dp
                        )
                    }
                    ClayTextOnLight(
                        text = "Penalty Rule (Kid-Friendly): Causing a magnetic SNAP never knocks you out. You only lose points for that turn (0 pts), scoop the stuck stones back, and receive your Lucky Magnet Shield for next turn!",
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        textColor = ClayMutedInk,
                        depthDp = 0.dp
                    )
                }
            }
        }

        // 6. Jump Right Back Into Play CTA
        item {
            ClayActionButton(
                text = "Play Snap Rope Now!",
                containerColor = ClayCoral,
                icon = Icons.Rounded.PlayArrow,
                testTag = "snap_rope_start_from_rules",
                minHeight = 52.dp,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
                onClick = onStartPlaying
            )
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun RulebookSectionCard(
    title: String,
    subtitle: String,
    accentColor: Color,
    surfaceColor: Color,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .claymorphic(
                cornerRadius = 26.dp,
                surfaceColor = surfaceColor,
                elevation = 10.dp,
                shadowTint = ClayTealShadow,
                ledgeDepth = 4.5.dp
            )
            .padding(horizontal = 15.dp, vertical = 14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 6.dp, height = 24.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Column {
                    ClayTextOnLight(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        textColor = ClayDeepTealInk,
                        depthDp = 0.6.dp
                    )
                    ClayTextOnLight(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        textColor = ClayMutedInk,
                        depthDp = 0.dp
                    )
                }
            }
            content()
        }
    }
}

@Composable
private fun RulebookStepRow(
    number: String,
    badgeColor: Color,
    title: String,
    body: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ClayVanillaLight.copy(alpha = 0.88f))
            .padding(horizontal = 11.dp, vertical = 9.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(badgeColor),
            contentAlignment = Alignment.Center
        ) {
            Text3D(
                text = number,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                depthDp = 0.8.dp
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            ClayTextOnLight(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                textColor = ClayDeepTealInk,
                depthDp = 0.3.dp
            )
            ClayTextOnLight(
                text = body,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                textColor = ClayMutedInk,
                depthDp = 0.dp
            )
        }
    }
}
