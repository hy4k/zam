package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyUnit
import com.example.data.model.HolyMolyMemoryState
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
import com.example.ui.theme.LagoonNightTop
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LagoonTealDeep
import com.example.ui.theme.LagoonTealInk
import com.example.ui.theme.LagoonTealLight
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.MintGlowCta
import com.example.ui.theme.MintGlowCtaDeep
import com.example.ui.theme.MintGlowInk
import com.example.ui.theme.PearlClayBevel
import com.example.ui.theme.PearlClayLight
import com.example.ui.theme.PearlClaySurface
import com.example.ui.theme.clayPressScale
import com.example.ui.theme.claymorphic
import com.example.ui.theme.magicalGlass
import com.example.ui.theme.pearlClay3D
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class JarMomentItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

/**
 * Tab 3 — Family Memory Jar:
 * A calm, glowing digital keepsake jar where every completed spark, game moment,
 * family video call, and Holy Moly memory settles as a floating firefly orb.
 */
@Composable
fun FamilyMemoryJarScreen(
    familyUnit: FamilyUnit,
    selfMember: FamilyMemberId,
    familyStars: Int,
    memoryState: HolyMolyMemoryState,
    quietHoursEnabled: Boolean,
    onAddManualMemory: (aboutMember: String, fact: String) -> Unit,
    onOpenHolyMoly: () -> Unit,
    onOpenPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val a11y = LocalKinNestAccessibility.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.25f

    var showAddDialog by remember { mutableStateOf(false) }
    var draftMemory by remember { mutableStateOf("") }

    val moments = remember(memoryState.activityLog, memoryState.facts, familyUnit) {
        val activityItems = memoryState.activityLog
            .asReversed()
            .take(12)
            .map { event ->
                val (icon, tint) = when (event.area.uppercase()) {
                    "VIDEO" -> Icons.Rounded.Videocam to ClayCoral
                    "PLAY", "XOXO", "WORDS", "SKY_CATCH", "SNAP_ROPE" -> Icons.Rounded.SportsEsports to LagoonTeal
                    else -> Icons.Rounded.AutoAwesome to ButtercupGold
                }
                JarMomentItem(
                    id = "act_${event.id}",
                    title = event.summary,
                    subtitle = familyUnit.shortNameFor(event.actor),
                    icon = icon,
                    accent = tint
                )
            }
        val factItems = memoryState.facts
            .asReversed()
            .take(15)
            .map { fact ->
                val who = runCatching { FamilyMemberId.valueOf(fact.aboutMember) }
                    .getOrNull()
                    ?.let { familyUnit.shortNameFor(it) }
                    ?: familyUnit.familyName
                JarMomentItem(
                    id = "fact_${fact.id}",
                    title = fact.fact,
                    subtitle = "Remembered • $who",
                    icon = Icons.Rounded.Favorite,
                    accent = MintGlowCtaDeep
                )
            }
        activityItems + factItems
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(top = 6.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Clean Header: Title + Family Stars + "+ Save" Pill
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Memory Jar",
                    color = if (isDark) DarkOnSurface else LagoonTealInk,
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                    maxLines = 1
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Shared Family Stars Pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .pearlClay3D(
                                cornerRadius = 18.dp,
                                darkMode = isDark,
                                surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                                elevation = 6.dp,
                                ledgeDepth = 2.5.dp
                            )
                            .padding(horizontal = 11.dp, vertical = 7.dp)
                            .testTag("jar_stars_badge")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = ButtercupGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "$familyStars",
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                    }

                    // Drop a Memory CTA
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clayPressScale(reducedMotion = a11y.reducedMotion)
                            .claymorphic(
                                cornerRadius = 18.dp,
                                surfaceColor = MintGlowCta,
                                elevation = 7.dp,
                                shadowTint = MintGlowCtaDeep,
                                ledgeDepth = 2.8.dp
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showAddDialog = true
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                            .testTag("jar_add_memory_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Save memory",
                            tint = MintGlowInk,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Save",
                            color = MintGlowInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.5.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 2. Sculpted 3D Firefly Memory Jar Hero Card
        item {
            GlowingFireflyJarCard(
                familyName = familyUnit.familyName,
                momentCount = moments.size,
                quietHoursEnabled = quietHoursEnabled,
                isDark = isDark,
                reducedMotion = a11y.reducedMotion,
                onTapJar = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenHolyMoly()
                },
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
            )
        }

        // 3. Moments Feed (or calm empty state)
        if (moments.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .pearlClay3D(
                            cornerRadius = 26.dp,
                            darkMode = isDark,
                            surfaceColor = if (isDark) LagoonGlassSurface else PearlClaySurface,
                            elevation = 8.dp
                        )
                        .clickable(onClick = onOpenPlay)
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Your Family Jar is ready!",
                        color = if (isDark) DarkOnSurface else LagoonTealInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        maxLines = 1
                    )
                    Text(
                        text = "Play a game or talk to Holy Moly to add glowing moments.",
                        color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else {
            items(moments, key = { it.id }) { item ->
                Row(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .pearlClay3D(
                            cornerRadius = 22.dp,
                            darkMode = isDark,
                            surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                            elevation = 6.dp,
                            ledgeDepth = 2.8.dp
                        )
                        .padding(horizontal = 13.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .claymorphic(
                                cornerRadius = 13.dp,
                                surfaceColor = item.accent,
                                elevation = 5.dp,
                                shadowTint = item.accent,
                                ledgeDepth = 2.4.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = PearlClayLight,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = item.title,
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.subtitle,
                            color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = if (isDark) LagoonGlassSurface else PearlClayLight,
            title = {
                Text(
                    text = "Drop a Family Moment",
                    color = if (isDark) DarkOnSurface else LagoonTealInk,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            },
            text = {
                OutlinedTextField(
                    value = draftMemory,
                    onValueChange = { if (it.length <= 120) draftMemory = it },
                    placeholder = { Text("e.g., Zayn built a giant LEGO rocket!") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("jar_memory_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cleaned = draftMemory.trim()
                        if (cleaned.isNotEmpty()) {
                            onAddManualMemory(selfMember.name, cleaned)
                            draftMemory = ""
                            showAddDialog = false
                        }
                    }
                ) {
                    Text(
                        text = "Save",
                        color = if (isDark) MintGlowCta else LagoonTealDeep,
                        fontWeight = FontWeight.Black
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk)
                }
            }
        )
    }
}

@Composable
private fun GlowingFireflyJarCard(
    familyName: String,
    momentCount: Int,
    quietHoursEnabled: Boolean,
    isDark: Boolean,
    reducedMotion: Boolean,
    onTapJar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "memory_jar_fireflies")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (reducedMotion) 0f else (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "firefly_phase"
    )
    val orbCount = momentCount.coerceIn(3, 14)

    Row(
        modifier = modifier
            .magicalGlass(
                cornerRadius = 28.dp,
                darkMode = isDark,
                tintColor = if (isDark) LagoonGlassSurface else PearlClaySurface,
                surfaceAlpha = if (isDark) 0.72f else 0.88f,
                elevation = 12.dp
            )
            .clickable(onClick = onTapJar)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("jar_hero_card"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Custom 3D Glass Jar Canvas with floating golden fireflies
        Canvas(modifier = Modifier.size(width = 86.dp, height = 104.dp)) {
            val w = size.width
            val h = size.height

            // Warm Ceramic/Cork Lid
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(ButtercupGoldLight, ButtercupGold, ButtercupGoldDeep)),
                topLeft = Offset(w * 0.22f, h * 0.04f),
                size = Size(w * 0.56f, h * 0.14f),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )

            // Frosted Glass Jar Body
            val jarTop = h * 0.19f
            val jarHeight = h * 0.77f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(LagoonTeal.copy(alpha = 0.34f), LagoonNightBottom.copy(alpha = 0.75f))
                    } else {
                        listOf(Color(0xD8E8F8F8), Color(0xC0BBE4E7))
                    }
                ),
                topLeft = Offset(w * 0.10f, jarTop),
                size = Size(w * 0.80f, jarHeight),
                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
            )

            // Glowing Firefly Orbs Inside the Jar
            for (i in 0 until orbCount) {
                val seed = i * 1.37f
                val fx = 0.25f + ((i * 37) % 50) / 100f
                val fy = 0.34f + ((i * 29) % 52) / 100f
                val dx = if (reducedMotion) 0f else cos(phase + seed) * 4.dp.toPx()
                val dy = if (reducedMotion) 0f else sin(phase * 1.1f + seed) * 5.dp.toPx()
                val pos = Offset(w * fx + dx, h * fy + dy)
                val orbColor = if (i % 3 == 0) MintGlowCta else ButtercupGoldLight
                drawCircle(
                    color = orbColor.copy(alpha = 0.36f),
                    radius = 7.dp.toPx(),
                    center = pos
                )
                drawCircle(
                    color = PearlClayLight,
                    radius = 2.6.dp.toPx(),
                    center = pos
                )
            }

            // Specular Glass Rim Outline
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.92f),
                        LagoonGlassRim.copy(alpha = 0.55f),
                        LagoonTeal.copy(alpha = 0.45f)
                    )
                ),
                topLeft = Offset(w * 0.10f, jarTop),
                size = Size(w * 0.80f, jarHeight),
                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                style = Stroke(width = 1.8.dp.toPx())
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = familyName,
                color = if (isDark) DarkOnSurface else LagoonTealInk,
                fontWeight = FontWeight.Black,
                fontSize = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$momentCount glowing memories saved",
                color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .background(
                        color = if (quietHoursEnabled) {
                            ButtercupGold.copy(alpha = 0.22f)
                        } else {
                            LagoonTeal.copy(alpha = 0.16f)
                        },
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = if (quietHoursEnabled) Icons.Rounded.Bedtime else Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = if (quietHoursEnabled) ButtercupGoldDeep else if (isDark) MintGlowCta else LagoonTealDeep,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = if (quietHoursEnabled) "Sleepy Lamp active" else "Tap to reminisce with Moly",
                    color = if (isDark) DarkOnSurface else LagoonTealInk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
