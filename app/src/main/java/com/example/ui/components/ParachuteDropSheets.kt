package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.HolyMolyIslandState
import com.example.data.model.IslandToyType
import com.example.ui.theme.ClayAqua
import com.example.ui.theme.ClayDeepTealInk
import com.example.ui.theme.ClayHoney
import com.example.ui.theme.ClayHoneyDeep
import com.example.ui.theme.ClayMutedInk
import com.example.ui.theme.ClayPeach
import com.example.ui.theme.ClayTextCream
import com.example.ui.theme.ClayVanillaLight
import com.example.ui.theme.claymorphic

/**
 * Shared Winter Wonderland Toy Chest!
 */
@Composable
fun IslandToyChestDialog(
    islandState: HolyMolyIslandState,
    onDismiss: () -> Unit,
    onUnlockToy: (IslandToyType) -> Unit,
    onTriggerToy: (IslandToyType) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 640.dp)
                .claymorphic(
                    cornerRadius = 28.dp,
                    surfaceColor = ClayVanillaLight,
                    elevation = 16.dp,
                    ledgeDepth = 5.dp
                )
                .padding(16.dp)
                .testTag("island_toy_chest_dialog"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.RocketLaunch, contentDescription = null, tint = ClayHoneyDeep, modifier = Modifier.size(24.dp))
                    ClayTextOnLight(
                        text = "Winter Toy Chest",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        textColor = ClayDeepTealInk
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(ClayHoney)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = ClayTextCream, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${islandState.familyStars}",
                            color = ClayTextCream,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close toy chest", tint = ClayDeepTealInk)
                    }
                }
            }

            Text(
                text = "Unlock magical interactive toys together — they appear live in everyone's Winter Wonderland!",
                color = ClayMutedInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )

            LazyColumn(
                modifier = Modifier.weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(IslandToyType.entries) { toy ->
                    val unlocked = toy in islandState.unlockedToys
                    val canAfford = islandState.familyStars >= toy.starCost
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .claymorphic(
                                cornerRadius = 18.dp,
                                surfaceColor = if (unlocked) Color(0xFFE6FAF5) else ClayPeach,
                                elevation = 5.dp,
                                ledgeDepth = 2.5.dp
                            )
                            .padding(12.dp)
                            .testTag("toy_shop_card_${toy.name.lowercase()}")
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = toy.displayName,
                                color = ClayDeepTealInk,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                            Text(
                                text = toy.description,
                                color = ClayMutedInk,
                                fontSize = 11.5.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .height(48.dp)
                                .claymorphic(
                                    cornerRadius = 14.dp,
                                    surfaceColor = when {
                                        unlocked -> ClayAqua
                                        canAfford -> ClayHoney
                                        else -> Color(0xFFD9CFC5)
                                    },
                                    elevation = if (unlocked || canAfford) 6.dp else 2.dp,
                                    ledgeDepth = if (unlocked || canAfford) 2.5.dp else 1.dp
                                )
                                .clickable(enabled = unlocked || canAfford) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (unlocked) {
                                        onTriggerToy(toy)
                                        onDismiss()
                                    } else {
                                        onUnlockToy(toy)
                                    }
                                }
                                .padding(horizontal = 12.dp)
                                .testTag("toy_action_${toy.name.lowercase()}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = when {
                                        unlocked -> Icons.Rounded.PlayArrow
                                        canAfford -> Icons.Rounded.Star
                                        else -> Icons.Rounded.Lock
                                    },
                                    contentDescription = null,
                                    tint = if (unlocked || canAfford) ClayTextCream else ClayMutedInk,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (unlocked) toy.shortAction else "${toy.starCost} ⭐",
                                    color = if (unlocked || canAfford) ClayTextCream else ClayMutedInk,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
