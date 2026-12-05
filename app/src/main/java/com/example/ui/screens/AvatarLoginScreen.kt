package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.UserProfileEntity
import com.example.data.model.FamilyMemberId
import com.example.ui.LoginUiState
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// =============================================================================
// Holy Moly Entry Palette — Warm Alabaster Paper, Charcoal Ink & Forest Green
// =============================================================================
private val BoutiquePaper = Color(0xFFF7F5F0)
private val BoutiqueSurfaceHover = Color(0xFFEEEAE1)
private val BoutiqueSurfacePressed = Color(0xFFE6E1D6)
private val BoutiqueDialogPaper = Color(0xFFFAF9F5)
private val BoutiqueHairline = Color(0xFFE5E1D8)
private val BoutiqueBorderSubtle = Color(0xFFD5CFC2)

private val BoutiqueInkPrimary = Color(0xFF171715)
private val BoutiqueInkSecondary = Color(0xFF595751)
private val BoutiqueInkMuted = Color(0xFF6F6C65)

private val BoutiqueForest = Color(0xFF1B4332)
private val BoutiqueForestTint = Color(0xFFE7EFEA)
private val BoutiqueForestOnAccent = Color(0xFFF7F5F0)

private val BoutiqueErrorSurface = Color(0xFFF6ECEE)
private val BoutiqueErrorInk = Color(0xFF7D2430)

private val EditorialEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

private data class FamilyLoginAccount(
    val member: FamilyMemberId,
    val username: String,
    val displayLabel: String,
    val monogram: String
)

/**
 * Bespoke Editorial Entry & Profile-Selection Screen for Holy Moly.
 *
 * Quietly contemporary, typography-led composition on warm off-white paper with near-black ink
 * and restrained deep forest green accents. Preserves exact family identities, 4-digit PIN
 * verification flow, session state, and navigation callbacks.
 */
@Composable
fun AvatarLoginScreen(
    profiles: List<UserProfileEntity>,
    loginUiState: LoginUiState,
    onSubmitLogin: (username: String, password: String) -> Unit,
    onClearError: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val a11y = LocalKinNestAccessibility.current
    val scope = rememberCoroutineScope()

    var selectedAccountName by rememberSaveable { mutableStateOf<String?>(null) }
    var transitioningMemberName by remember { mutableStateOf<String?>(null) }
    var appeared by remember { mutableStateOf(a11y.reducedMotion) }

    LaunchedEffect(a11y.reducedMotion) {
        appeared = true
    }

    val accounts = remember {
        listOf(
            FamilyLoginAccount(
                member = FamilyMemberId.MITHUN,
                username = "mithun",
                displayLabel = "Mithun",
                monogram = "MI"
            ),
            FamilyLoginAccount(
                member = FamilyMemberId.MAFITHA,
                username = "mafitha",
                displayLabel = "Mafitha",
                monogram = "MA"
            ),
            FamilyLoginAccount(
                member = FamilyMemberId.ZAYN,
                username = "Zzayn",
                displayLabel = "Zayn Adam",
                monogram = "ZA"
            )
        )
    }

    val selectedAccount = accounts.firstOrNull { it.member.name == selectedAccountName }

    val contentAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (a11y.reducedMotion) 0 else 420,
            easing = EditorialEase
        ),
        label = "entry_fade"
    )
    val contentRise by animateDpAsState(
        targetValue = if (appeared || a11y.reducedMotion) 0.dp else 10.dp,
        animationSpec = tween(
            durationMillis = if (a11y.reducedMotion) 0 else 460,
            easing = EditorialEase
        ),
        label = "entry_rise"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BoutiquePaper)
            .safeDrawingPadding()
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWide = maxWidth >= 600.dp
            val horizontalPad = if (isWide) 40.dp else 28.dp
            val verticalPad = if (isWide) 44.dp else 26.dp

            Column(
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(horizontal = horizontalPad, vertical = verticalPad)
                    .alpha(contentAlpha)
                    .offset(y = contentRise),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // -----------------------------------------------------------------
                // 1. TOP: Discreet Original Brand Mark + Editorial Wordmark
                // -----------------------------------------------------------------
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    Spacer(modifier = Modifier.height(if (isWide) 24.dp else 12.dp))

                    HolyMolyBrandMark(
                        size = 34.dp,
                        tint = BoutiqueForest
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = "Holy Moly",
                        style = TextStyle(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = if (isWide) 44.sp else 40.sp,
                            lineHeight = if (isWide) 50.sp else 46.sp,
                            letterSpacing = (-0.8).sp
                        ),
                        color = BoutiqueInkPrimary,
                        modifier = Modifier.testTag("login_brand_title")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Your people. Your place.",
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            letterSpacing = 0.15.sp
                        ),
                        color = BoutiqueInkSecondary
                    )
                }

                // -----------------------------------------------------------------
                // 2. MIDDLE: "Who’s here?" Profile Selection Rows
                // -----------------------------------------------------------------
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp)
                ) {
                    Text(
                        text = "Who\u2019s here?",
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            letterSpacing = 0.6.sp
                        ),
                        color = BoutiqueInkSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    HorizontalDivider(
                        thickness = 1.dp,
                        color = BoutiqueHairline
                    )

                    accounts.forEachIndexed { index, account ->
                        val isTransitioning = transitioningMemberName == account.member.name
                        val isAnyTransitioning = transitioningMemberName != null

                        BoutiqueProfileRow(
                            account = account,
                            isSelected = isTransitioning || selectedAccountName == account.member.name,
                            dimmed = isAnyTransitioning && !isTransitioning,
                            reducedMotion = a11y.reducedMotion,
                            testTag = "quick_pick_${account.member.name.lowercase()}",
                            onClick = {
                                if (isAnyTransitioning) return@BoutiqueProfileRow
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onClearError()
                                if (a11y.reducedMotion) {
                                    selectedAccountName = account.member.name
                                } else {
                                    transitioningMemberName = account.member.name
                                    scope.launch {
                                        delay(160L)
                                        selectedAccountName = account.member.name
                                        transitioningMemberName = null
                                    }
                                }
                            }
                        )

                        HorizontalDivider(
                            thickness = 1.dp,
                            color = BoutiqueHairline,
                            modifier = Modifier.padding(
                                start = if (index < accounts.lastIndex) 66.dp else 0.dp
                            )
                        )
                    }
                }

                // -----------------------------------------------------------------
                // 3. BOTTOM: Quiet Closing Line
                // -----------------------------------------------------------------
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "A little closer, wherever you are.",
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            letterSpacing = 0.2.sp
                        ),
                        color = BoutiqueInkMuted
                    )
                }
            }
        }
    }

    // Preserved 4-Digit PIN Verification Dialog (styled in the exact same boutique aesthetic)
    if (selectedAccount != null) {
        BoutiquePinVerificationDialog(
            account = selectedAccount,
            profileDisplayName = selectedAccount.displayLabel,
            isLoading = loginUiState.isLoading,
            errorMessage = loginUiState.errorMessage,
            reducedMotion = a11y.reducedMotion,
            onDismiss = {
                if (!loginUiState.isLoading) {
                    onClearError()
                    selectedAccountName = null
                }
            },
            onClearError = onClearError,
            onCompletePin = { fourDigitPin ->
                onSubmitLogin(selectedAccount.username, fourDigitPin)
            }
        )
    }
}

/**
 * Original abstract geometric brand mark:
 * Three quiet, precision-drawn interlocking arcs converging around a single hearth point,
 * evoking three lives meeting in one calm shared place without literal imagery.
 */
@Composable
private fun HolyMolyBrandMark(
    size: Dp,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Holy Moly emblem" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val strokePx = 1.55.dp.toPx()

        // Outer architectural quiet ring (open on the lower-right for warmth and breath)
        drawArc(
            color = tint.copy(alpha = 0.26f),
            startAngle = 128f,
            sweepAngle = 290f,
            useCenter = false,
            topLeft = Offset(strokePx, strokePx),
            size = Size(w - strokePx * 2, h - strokePx * 2),
            style = Stroke(width = strokePx * 0.85f, cap = StrokeCap.Round)
        )

        // Three delicate converging arcs — representing three family members
        val innerInset = w * 0.20f
        val innerSpan = w - innerInset * 2f
        val arcAngles = listOf(-88f, 32f, 152f)
        arcAngles.forEach { startDeg ->
            drawArc(
                color = tint,
                startAngle = startDeg,
                sweepAngle = 74f,
                useCenter = false,
                topLeft = Offset(innerInset, innerInset),
                size = Size(innerSpan, innerSpan),
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }

        // Single intimate center point
        drawCircle(
            color = tint,
            radius = 2.1.dp.toPx(),
            center = Offset(w / 2f, h / 2f)
        )
    }
}

@Composable
private fun BoutiqueProfileRow(
    account: FamilyLoginAccount,
    isSelected: Boolean,
    dimmed: Boolean,
    reducedMotion: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val isActive = isSelected || isPressed || isHovered || isFocused
    val animDuration = if (reducedMotion) 0 else 180

    val rowBackground by animateColorAsState(
        targetValue = when {
            isSelected -> BoutiqueForestTint
            isPressed -> BoutiqueSurfacePressed
            isHovered || isFocused -> BoutiqueSurfaceHover
            else -> Color.Transparent
        },
        animationSpec = tween(durationMillis = animDuration, easing = EditorialEase),
        label = "row_bg_${account.member.name}"
    )

    val avatarFill by animateColorAsState(
        targetValue = when {
            isSelected -> BoutiqueForest
            isActive -> BoutiqueForestTint
            else -> Color(0xFFF1EEE7)
        },
        animationSpec = tween(durationMillis = animDuration, easing = EditorialEase),
        label = "avatar_fill_${account.member.name}"
    )

    val avatarBorder by animateColorAsState(
        targetValue = when {
            isSelected || isFocused -> BoutiqueForest
            isHovered || isPressed -> BoutiqueForest.copy(alpha = 0.55f)
            else -> BoutiqueBorderSubtle
        },
        animationSpec = tween(durationMillis = animDuration, easing = EditorialEase),
        label = "avatar_border_${account.member.name}"
    )

    val monogramInk by animateColorAsState(
        targetValue = when {
            isSelected -> BoutiqueForestOnAccent
            isActive -> BoutiqueForest
            else -> BoutiqueInkPrimary
        },
        animationSpec = tween(durationMillis = animDuration, easing = EditorialEase),
        label = "monogram_ink_${account.member.name}"
    )

    val arrowTint by animateColorAsState(
        targetValue = if (isActive) BoutiqueForest else BoutiqueInkMuted,
        animationSpec = tween(durationMillis = animDuration, easing = EditorialEase),
        label = "arrow_tint_${account.member.name}"
    )

    val arrowShift by animateDpAsState(
        targetValue = if ((isSelected || isHovered || isFocused) && !reducedMotion) 4.dp else 0.dp,
        animationSpec = tween(durationMillis = animDuration, easing = EditorialEase),
        label = "arrow_shift_${account.member.name}"
    )

    val rowAlpha by animateFloatAsState(
        targetValue = if (dimmed) 0.42f else 1f,
        animationSpec = tween(durationMillis = animDuration, easing = EditorialEase),
        label = "row_alpha_${account.member.name}"
    )

    val focusRingModifier = if (isFocused) {
        Modifier.border(
            width = 1.5.dp,
            color = BoutiqueForest,
            shape = RoundedCornerShape(14.dp)
        )
    } else {
        Modifier
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(rowAlpha)
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(rowBackground)
            .then(focusRingModifier)
            .hoverable(interactionSource = interactionSource)
            .focusable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .semantics {
                role = Role.Button
                contentDescription = "Continue as ${account.displayLabel}"
            }
            .heightIn(min = 66.dp)
            .padding(horizontal = 8.dp, vertical = 11.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Minimal editorial monogram medallion
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(avatarFill)
                .border(
                    width = 1.dp,
                    color = avatarBorder,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = account.monogram,
                style = TextStyle(
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.5.sp,
                    letterSpacing = 0.8.sp
                ),
                color = monogramInk,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = account.displayLabel,
            style = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 17.sp,
                lineHeight = 23.sp,
                letterSpacing = (-0.15).sp
            ),
            color = BoutiqueInkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = arrowTint,
            modifier = Modifier
                .offset(x = arrowShift)
                .size(18.dp)
        )
    }
}

/**
 * Quiet, editorial 4-digit PIN dialog matching the redesigned boutique entry aesthetic.
 * Preserves the exact existing PIN verification flow and testTags without adding new auth systems.
 */
@Composable
private fun BoutiquePinVerificationDialog(
    account: FamilyLoginAccount,
    profileDisplayName: String,
    isLoading: Boolean,
    errorMessage: String?,
    reducedMotion: Boolean,
    onDismiss: () -> Unit,
    onClearError: () -> Unit,
    onCompletePin: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var pin by remember(account.member) { mutableStateOf("") }

    LaunchedEffect(errorMessage) {
        if (!errorMessage.isNullOrBlank()) {
            pin = ""
        }
    }

    fun appendDigit(digit: String) {
        if (isLoading || pin.length >= 4) return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onClearError()
        val next = pin + digit
        pin = next
        if (next.length == 4) {
            onCompletePin(next)
        }
    }

    fun deleteDigit() {
        if (isLoading || pin.isEmpty()) return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onClearError()
        pin = pin.dropLast(1)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = !isLoading,
            dismissOnClickOutside = !isLoading,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(BoutiqueDialogPaper)
                .border(
                    width = 1.dp,
                    color = BoutiqueBorderSubtle,
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 24.dp, vertical = 22.dp)
                .testTag("login_pin_dialog")
        ) {
            IconButton(
                onClick = onDismiss,
                enabled = !isLoading,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
                    .testTag("login_pin_close_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close",
                    tint = BoutiqueInkSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(BoutiqueForestTint)
                        .border(1.dp, BoutiqueForest.copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = account.monogram,
                        style = TextStyle(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            letterSpacing = 0.8.sp
                        ),
                        color = BoutiqueForest
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = profileDisplayName,
                        style = TextStyle(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 24.sp,
                            letterSpacing = (-0.3).sp
                        ),
                        color = BoutiqueInkPrimary
                    )
                    Text(
                        text = "Enter your 4-digit code",
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.5.sp
                        ),
                        color = BoutiqueInkSecondary
                    )
                }

                // 4 Minimal PIN Indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .testTag("login_password_input")
                ) {
                    for (index in 0 until 4) {
                        val isFilled = index < pin.length
                        val isCurrent = index == pin.length && !isLoading
                        val slotFill by animateColorAsState(
                            targetValue = if (isFilled) BoutiqueForest else Color.Transparent,
                            animationSpec = tween(if (reducedMotion) 0 else 140),
                            label = "pin_slot_$index"
                        )
                        val slotBorder by animateColorAsState(
                            targetValue = when {
                                isFilled || isCurrent -> BoutiqueForest
                                else -> BoutiqueBorderSubtle
                            },
                            animationSpec = tween(if (reducedMotion) 0 else 140),
                            label = "pin_border_$index"
                        )

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(slotFill)
                                .border(
                                    width = if (isCurrent) 1.5.dp else 1.dp,
                                    color = slotBorder,
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isFilled) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(BoutiqueForestOnAccent)
                                )
                            }
                        }
                    }
                }

                if (isLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = BoutiqueForest,
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Signing in…",
                            style = TextStyle(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            ),
                            color = BoutiqueInkSecondary
                        )
                    }
                } else {
                    AnimatedVisibility(
                        visible = !errorMessage.isNullOrBlank(),
                        enter = fadeIn(tween(if (reducedMotion) 0 else 160)),
                        exit = fadeOut(tween(if (reducedMotion) 0 else 120))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(BoutiqueErrorSurface)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                style = TextStyle(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.5.sp
                                ),
                                color = BoutiqueErrorInk,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("login_error_text")
                            )
                        }
                    }
                }

                val keypadRows = remember {
                    listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("CLR", "0", "DEL")
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    keypadRows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { key ->
                                when (key) {
                                    "CLR" -> BoutiqueKeypadAction(
                                        label = "Clear",
                                        enabled = !isLoading && pin.isNotEmpty(),
                                        reducedMotion = reducedMotion,
                                        testTag = "pin_key_clear",
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            pin = ""
                                            onClearError()
                                        }
                                    )
                                    "DEL" -> BoutiqueKeypadBackspace(
                                        enabled = !isLoading && pin.isNotEmpty(),
                                        reducedMotion = reducedMotion,
                                        testTag = "pin_key_backspace",
                                        modifier = Modifier.weight(1f),
                                        onClick = { deleteDigit() }
                                    )
                                    else -> BoutiqueKeypadDigit(
                                        digit = key,
                                        enabled = !isLoading && pin.length < 4,
                                        reducedMotion = reducedMotion,
                                        testTag = "pin_key_$key",
                                        modifier = Modifier.weight(1f),
                                        onClick = { appendDigit(key) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoutiqueKeypadDigit(
    digit: String,
    enabled: Boolean,
    reducedMotion: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()

    val bg by animateColorAsState(
        targetValue = when {
            pressed -> BoutiqueSurfacePressed
            hovered || focused -> BoutiqueSurfaceHover
            else -> BoutiquePaper
        },
        animationSpec = tween(if (reducedMotion) 0 else 120),
        label = "key_bg_$digit"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) 0.96f else 1f,
        animationSpec = tween(if (reducedMotion) 0 else 110),
        label = "key_scale_$digit"
    )

    Box(
        modifier = modifier
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(
                width = if (focused) 1.5.dp else 1.dp,
                color = if (focused) BoutiqueForest else BoutiqueHairline,
                shape = RoundedCornerShape(12.dp)
            )
            .hoverable(interactionSource = interactionSource)
            .focusable(interactionSource = interactionSource)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digit,
            style = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp
            ),
            color = BoutiqueInkPrimary
        )
    }
}

@Composable
private fun BoutiqueKeypadAction(
    label: String,
    enabled: Boolean,
    reducedMotion: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()

    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> Color.Transparent
            pressed -> BoutiqueSurfacePressed
            hovered || focused -> BoutiqueSurfaceHover
            else -> Color.Transparent
        },
        animationSpec = tween(if (reducedMotion) 0 else 120),
        label = "action_bg_$label"
    )

    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .then(
                if (focused) {
                    Modifier.border(1.5.dp, BoutiqueForest, RoundedCornerShape(12.dp))
                } else {
                    Modifier
                }
            )
            .hoverable(interactionSource = interactionSource)
            .focusable(interactionSource = interactionSource)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.5.sp
            ),
            color = if (enabled) BoutiqueInkSecondary else BoutiqueInkMuted.copy(alpha = 0.42f)
        )
    }
}

@Composable
private fun BoutiqueKeypadBackspace(
    enabled: Boolean,
    reducedMotion: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()

    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> Color.Transparent
            pressed -> BoutiqueSurfacePressed
            hovered || focused -> BoutiqueSurfaceHover
            else -> Color.Transparent
        },
        animationSpec = tween(if (reducedMotion) 0 else 120),
        label = "backspace_bg"
    )

    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .then(
                if (focused) {
                    Modifier.border(1.5.dp, BoutiqueForest, RoundedCornerShape(12.dp))
                } else {
                    Modifier
                }
            )
            .hoverable(interactionSource = interactionSource)
            .focusable(interactionSource = interactionSource)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.Backspace,
            contentDescription = "Delete digit",
            tint = if (enabled) BoutiqueInkSecondary else BoutiqueInkMuted.copy(alpha = 0.42f),
            modifier = Modifier.size(20.dp)
        )
    }
}
