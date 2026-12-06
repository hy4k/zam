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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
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
import com.example.ui.theme.ClayCoral
import com.example.ui.theme.ClayDeepTealInk
import com.example.ui.theme.ClayHoney
import com.example.ui.theme.ClayHoneyDeep
import com.example.ui.theme.ClayMutedInk
import com.example.ui.theme.ClayPeach
import com.example.ui.theme.ClaySage
import com.example.ui.theme.ClayTealShadow
import com.example.ui.theme.ClayTextCream
import com.example.ui.theme.ClayVanilla
import com.example.ui.theme.ClayVanillaLight
import com.example.ui.theme.VibrantViolet
import com.example.ui.theme.VibrantVioletDeep
import com.example.ui.theme.claymorphic

/**
 * Simple, 6-year-old-friendly Rulebook for "SNAP ROPE! — Infinity Stones".
 * Explains the 4 Infinity Stone tiers, Power-Based Magnetic Attraction Hierarchy,
 * and Snap & Collect scoring clearly for both live multi-phone and tabletop play!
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
                        text = "Infinity Stones Edition — Place magnetic Infinity Stones inside the rope ring and snap clusters together to collect big points!",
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

        // 2. Meet the 4 Infinity Stones
        item {
            RulebookSectionCard(
                title = "Meet the 4 Infinity Stones",
                subtitle = "Stronger Infinity Stones have bigger magnetic power!",
                accentColor = ClayAqua,
                surfaceColor = ClayVanillaLight
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MagnetStoneType.entries.forEach { stone ->
                        val powerTip = when (stone) {
                            MagnetStoneType.NORMAL -> "Tiny pull — only snaps when placed right next to another stone."
                            MagnetStoneType.SILVER -> "Medium pull — pulls nearby Normal stones toward it!"
                            MagnetStoneType.GOLDEN -> "Strong pull — grabs Silver & Normal stones (and nudges other Golden stones)."
                            MagnetStoneType.DIAMOND -> "EXTREME pull & high risk — huge magnetic field that pulls Golden, Silver & Normal stones from far away!"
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
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0F172A))
                                    .border(1.8.dp, stone.primaryColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                colors = listOf(Color.White, stone.highlightColor, stone.primaryColor, stone.deepColor)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text3D(
                                        text = "${stone.points}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Black,
                                            fontSize = if (stone.points >= 100) 8.5.sp else 10.5.sp
                                        ),
                                        depthDp = 0.7.dp
                                    )
                                }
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
                                    text = powerTip,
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

        // 3. How Magnetic Power Works (Power-Based Attraction Hierarchy!)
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
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Magnetic Power Rules",
                            tint = ClayTextCream,
                            modifier = Modifier.size(22.dp)
                        )
                        Text3D(
                            text = "How Magnetic Power Works",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            depthDp = 1.2.dp
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text3D(
                            text = "• Stronger pulls weaker: Diamond pulls Gold, Silver & Normal stones from across the ring. Golden pulls Silver & Normal. Silver pulls nearby Normal stones.",
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            textColor = ClayTextCream,
                            depthDp = 0.4.dp
                        )
                        Text3D(
                            text = "• Rope Tightens Every Quiet Round: Whenever every player takes a turn with no snap, the braided rope shrinks inward and squeezes outer stones closer together!",
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            textColor = ClayTextCream,
                            depthDp = 0.4.dp
                        )
                        Text3D(
                            text = "• Magnetic Pulse (1 per player): Tap the glowing Pulse button on your turn to send a magnetic wave across the ring — pulling stones together for surprise chain snaps!",
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            textColor = ClayVanillaLight,
                            depthDp = 0.4.dp
                        )
                    }
                }
            }
        }

        // 4. Turn-by-Turn Steps (Tailored for a 6-Year-Old!)
        item {
            RulebookSectionCard(
                title = "How to Play (4 Easy Steps!)",
                subtitle = "Youngest player (Zayn Adam!) goes first!",
                accentColor = ClayHoney,
                surfaceColor = ClayPeach
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    RulebookStepRow(
                        number = "1",
                        badgeColor = ClayAqua,
                        title = "Start With 9 Infinity Stones",
                        body = "Each player starts with 4 Normal (1 pt), 2 Silver (5 pts), 2 Golden (10 pts), and 1 mighty Diamond (100 pts) Infinity Stone."
                    )
                    RulebookStepRow(
                        number = "2",
                        badgeColor = ClayHoney,
                        title = "Pick & Place Inside the Rope",
                        body = "On your turn, tap an Infinity Stone from your pouch, then tap or drag anywhere inside the big braided rope ring."
                    )
                    RulebookStepRow(
                        number = "3",
                        badgeColor = ClaySage,
                        title = "Safe Drop = Stays in the Ring",
                        body = "If no stones snap together, your Infinity Stone stays resting in the arena — setting up future traps or big treasure clusters!"
                    )
                    RulebookStepRow(
                        number = "4",
                        badgeColor = ClayCoral,
                        title = "SNAP! = Collect & Score!",
                        body = "If your stone causes 2 or more Infinity Stones to SNAP together, you collect every stone in that stuck cluster and win all their points combined!"
                    )
                }
            }
        }

        // 5. Scoring Example & How to Win
        item {
            RulebookSectionCard(
                title = "Scoring & Winning",
                subtitle = "Every single stone counts — big comebacks are always possible!",
                accentColor = ClayCoral,
                surfaceColor = ClayVanillaLight
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                            text = "Snap Points Example: If your Golden Stone (10) snaps with a Silver Stone (5) and a Normal Stone (1), all 3 fly to your score for +16 pts! Snap a Diamond (100) + Normal (1) for a huge +101 pts!",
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
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = ClayHoneyDeep,
                            modifier = Modifier.size(19.dp)
                        )
                        ClayTextOnLight(
                            text = "Who Wins: Once every player has placed all of their Infinity Stones, the match ends and the player with the highest total score wins the Snap Rope Trophy!",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, lineHeight = 18.sp),
                            textColor = ClayDeepTealInk,
                            depthDp = 0.dp
                        )
                    }
                }
            }
        }

        // 6. Jump Right Back Into Play CTA
        item {
            ClayActionButton(
                text = "Back to Arena",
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
