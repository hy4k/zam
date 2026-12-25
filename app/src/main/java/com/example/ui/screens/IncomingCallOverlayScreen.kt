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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserProfileEntity
import com.example.data.model.BadgeElement
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyUnit
import com.example.ui.components.FamilyMemberAvatar
import com.example.ui.components.drawCallArSparkleStar
import com.example.ui.theme.ButtercupGold
import com.example.ui.theme.ClayCoral
import com.example.ui.theme.ClayCoralDeep
import com.example.ui.theme.DarkOnSurface
import com.example.ui.theme.DarkOnSurfaceMuted
import com.example.ui.theme.LagoonGlassSurface
import com.example.ui.theme.LagoonNightBottom
import com.example.ui.theme.LagoonNightMid
import com.example.ui.theme.LagoonNightTop
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.MintGlowCta
import com.example.ui.theme.MintGlowCtaDeep
import com.example.ui.theme.MintGlowInk
import com.example.ui.theme.PearlClayLight
import com.example.ui.theme.clayDisc3D
import com.example.ui.theme.clayPressScale
import com.example.ui.theme.claymorphic
import com.example.ui.theme.magicalGlass
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IncomingCallOverlayScreen(
    caller: FamilyMemberId,
    isThreeWay: Boolean,
    videoEnabled: Boolean,
    profiles: List<UserProfileEntity>,
    onAccept: () -> Unit,
    onAcceptVoiceOnly: () -> Unit,
    onDecline: () -> Unit,
    familyUnit: FamilyUnit = FamilyUnit.legacyDefault()
) {
    val haptic = LocalHapticFeedback.current
    val a11y = LocalKinNestAccessibility.current
    val profile = profiles.firstOrNull { it.memberId == caller.name }
    val badge = runCatching {
        BadgeElement.valueOf(profile?.badgeElement ?: BadgeElement.STARLIGHT.name)
    }.getOrDefault(BadgeElement.STARLIGHT)
    val callerName = familyUnit.displayNameFor(caller)

    val infiniteTransition = rememberInfiniteTransition(label = "ring_pulse")
    val ringScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = if (a11y.reducedMotion) 1f else 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_pulse_scale"
    )
    val sonarProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "incoming_sonar_progress"
    )

    val callTypePillText = when {
        isThreeWay && videoEnabled -> "Family Video Call"
        isThreeWay -> "Family Voice Call"
        videoEnabled -> "Incoming Video Call"
        else -> "Incoming Voice Call"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(LagoonNightTop, LagoonNightMid, LagoonNightBottom)
                )
            )
            .safeDrawingPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Frosted Call Type Pill
            Row(
                modifier = Modifier
                    .magicalGlass(
                        cornerRadius = 22.dp,
                        darkMode = true,
                        tintColor = LagoonGlassSurface,
                        surfaceAlpha = 0.72f,
                        elevation = 10.dp
                    )
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (videoEnabled) Icons.Rounded.Videocam else Icons.Rounded.Call,
                    contentDescription = null,
                    tint = MintGlowCta,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = callTypePillText,
                    color = DarkOnSurface,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    maxLines = 1
                )
            }

            // Center Pulsing Caller Avatar
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier.size(246.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val minR = 82.dp.toPx()
                        val maxR = size.minDimension * 0.49f
                        listOf(0f, 0.33f, 0.66f).forEach { offset ->
                            val t = if (a11y.reducedMotion) 0.4f else (sonarProgress + offset) % 1f
                            val r = minR + (maxR - minR) * t
                            val alpha = (1f - t).coerceIn(0f, 1f) * 0.48f
                            drawCircle(
                                color = MintGlowCta.copy(alpha = alpha),
                                radius = r,
                                center = center,
                                style = Stroke(width = (3.2f - t * 1.8f).dp.toPx())
                            )
                        }
                        if (!a11y.reducedMotion) {
                            for (i in 0 until 4) {
                                val a = sonarProgress * 2f * PI.toFloat() + i * (PI.toFloat() / 2f)
                                val sx = center.x + cos(a) * (minR + 22.dp.toPx())
                                val sy = center.y + sin(a) * (minR + 22.dp.toPx())
                                drawCallArSparkleStar(
                                    center = Offset(sx, sy),
                                    radius = 6.5.dp.toPx(),
                                    color = if (i % 2 == 0) ButtercupGold else MintGlowCta
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(176.dp)
                            .graphicsLayer {
                                scaleX = ringScale
                                scaleY = ringScale
                            }
                            .clayDisc3D(
                                surfaceColor = PearlClayLight,
                                elevation = 16.dp,
                                shadowTint = LagoonNightTop,
                                ledgeDepth = 6.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        FamilyMemberAvatar(
                            member = caller,
                            customPhotoUri = profile?.customPhotoUri,
                            badge = badge,
                            size = 140.dp
                        )
                    }
                }

                Text(
                    text = callerName,
                    color = DarkOnSurface,
                    fontWeight = FontWeight.Black,
                    fontSize = 28.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (videoEnabled) {
                        "Judge Moly & live games ready"
                    } else {
                        "Tap Accept to talk"
                    },
                    color = DarkOnSurfaceMuted,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }

            // Bottom Action Buttons: Optional Voice Only + Decline / Glowing Mint Accept
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (videoEnabled) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(48.dp)
                            .clayPressScale(reducedMotion = a11y.reducedMotion)
                            .magicalGlass(
                                cornerRadius = 24.dp,
                                darkMode = true,
                                tintColor = LagoonGlassSurface,
                                surfaceAlpha = 0.72f,
                                elevation = 8.dp
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAcceptVoiceOnly()
                            }
                            .testTag("incoming_accept_voice_only_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = null,
                            tint = MintGlowCta,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Answer Voice Only",
                            color = DarkOnSurface,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .clayPressScale(reducedMotion = a11y.reducedMotion)
                            .claymorphic(
                                cornerRadius = 30.dp,
                                surfaceColor = ClayCoral,
                                elevation = 10.dp,
                                shadowTint = ClayCoralDeep,
                                ledgeDepth = 3.5.dp
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onDecline()
                            }
                            .testTag("incoming_decline_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CallEnd,
                            contentDescription = "Decline",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Decline",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            maxLines = 1
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1.25f)
                            .height(60.dp)
                            .clayPressScale(reducedMotion = a11y.reducedMotion)
                            .claymorphic(
                                cornerRadius = 30.dp,
                                surfaceColor = MintGlowCta,
                                elevation = 12.dp,
                                shadowTint = MintGlowCtaDeep,
                                ledgeDepth = 3.5.dp
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onAccept()
                            }
                            .testTag("incoming_accept_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (videoEnabled) Icons.Rounded.Videocam else Icons.Rounded.Call,
                            contentDescription = "Accept",
                            tint = MintGlowInk,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (videoEnabled) "Accept Video" else "Accept",
                            color = MintGlowInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
