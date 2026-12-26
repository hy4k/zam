package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.UserProfileEntity
import com.example.data.model.FamilyMemberDraft
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyUnit
import com.example.ui.FamilyOnboardingUiState
import com.example.ui.LoginUiState
import com.example.ui.components.CreateFamilyUnitDialog
import com.example.ui.components.FamilyMemberAvatar
import com.example.ui.components.JoinFamilyByCodeDialog
import com.example.ui.game.ArcadeAudioEngine
import com.example.ui.theme.ButtercupGold
import com.example.ui.theme.ButtercupGoldDeep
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
import com.example.ui.theme.MintGlowInk
import com.example.ui.theme.PearlClayBevel
import com.example.ui.theme.PearlClayLight
import com.example.ui.theme.PearlClaySurface
import com.example.ui.theme.SeafoamBackdropBottom
import com.example.ui.theme.SeafoamBackdropMid
import com.example.ui.theme.SeafoamBackdropTop
import com.example.ui.theme.clayPressScale
import com.example.ui.theme.pearlClay3D
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class FamilyLoginAccount(
    val member: FamilyMemberId,
    val username: String,
    val displayLabel: String,
    val magicalTitle: String,
    val accentColor: Color
)

/**
 * Clean, welcoming 3D Seafoam-Pearl & Lagoon-Glass Family Welcome Portal for Holy Moly !
 * Preserves 100% of family accounts, 4-digit PIN verification, onboarding dialogs, and testTags.
 */
@Composable
fun AvatarLoginScreen(
    profiles: List<UserProfileEntity>,
    loginUiState: LoginUiState,
    onSubmitLogin: (username: String, password: String) -> Unit,
    onClearError: () -> Unit,
    familyUnit: FamilyUnit = FamilyUnit.legacyDefault(),
    onboardingState: FamilyOnboardingUiState = FamilyOnboardingUiState(),
    onSubmitFamilyPin: (slot: FamilyMemberId, pin: String) -> Unit = { _, _ -> },
    onCreateFamilyUnit: (familyName: String, drafts: List<FamilyMemberDraft>) -> Unit = { _, _ -> },
    onLookupInviteCode: (String) -> Unit = {},
    onJoinFamilyAsSlot: (FamilyUnit, FamilyMemberId, String, FamilyMemberDraft?) -> Unit = { _, _, _, _ -> },
    onClearOnboardingState: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val a11y = LocalKinNestAccessibility.current
    val scope = rememberCoroutineScope()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.25f

    var selectedAccountName by rememberSaveable { mutableStateOf<String?>(null) }
    var transitioningMemberName by remember { mutableStateOf<String?>(null) }
    var showCreateFamilyDialog by remember { mutableStateOf(false) }
    var showJoinCodeDialog by remember { mutableStateOf(false) }

    val accounts = remember(familyUnit) {
        familyUnit.members
            .sortedBy { if (it.role.isParent) 1 else 0 }
            .map { member ->
                val accent = when (member.slot) {
                    FamilyMemberId.ZAYN -> ButtercupGold
                    FamilyMemberId.MAFITHA -> ClayCoral
                    FamilyMemberId.MITHUN -> LagoonTeal
                    FamilyMemberId.KID_2 -> MeadowLeafBright
                    FamilyMemberId.KID_3 -> Color(0xFF7B6EF6)
                }
                FamilyLoginAccount(
                    member = member.slot,
                    username = member.slot.name.lowercase(),
                    displayLabel = member.displayName,
                    magicalTitle = member.callSign.ifBlank { member.role.label },
                    accentColor = accent
                )
            }
    }

    val selectedAccount = accounts.firstOrNull { it.member.name == selectedAccountName }

    val infinite = rememberInfiniteTransition(label = "login_moly_float")
    val floatOffset by infinite.animateFloat(
        initialValue = -3f,
        targetValue = if (a11y.reducedMotion) 0f else 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "moly_bob"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(LagoonNightTop, LagoonNightMid, LagoonNightBottom)
                    } else {
                        listOf(SeafoamBackdropTop, SeafoamBackdropMid, SeafoamBackdropBottom)
                    }
                )
            )
    ) {
        // Gentle luminous ambient seafoam bokeh circles
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = (if (isDark) MintGlowCta else PearlClayLight).copy(alpha = if (isDark) 0.08f else 0.45f),
                radius = size.minDimension * 0.42f,
                center = Offset(size.width * 0.5f, size.height * 0.16f)
            )
            drawCircle(
                color = ButtercupGold.copy(alpha = if (isDark) 0.07f else 0.16f),
                radius = size.minDimension * 0.28f,
                center = Offset(size.width * 0.85f, size.height * 0.08f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // 1. Sculpted 3D Holy Moly Welcome Hero Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .offset(y = floatOffset.dp)
                        .size(104.dp)
                        .shadow(14.dp, CircleShape)
                        .clip(CircleShape)
                        .background(PearlClayLight)
                        .border(
                            width = 3.5.dp,
                            brush = Brush.linearGradient(
                                listOf(MintGlowCta, ButtercupGold, LagoonTealLight)
                            ),
                            shape = CircleShape
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_avatar_holy_moly_1796646224637),
                        contentDescription = "Holy Moly",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = "Holy Moly !",
                    color = if (isDark) DarkOnSurface else LagoonTealInk,
                    fontWeight = FontWeight.Black,
                    fontSize = 28.sp,
                    maxLines = 1
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .pearlClay3D(
                            cornerRadius = 18.dp,
                            darkMode = isDark,
                            surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                            elevation = 5.dp,
                            ledgeDepth = 2.2.dp
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = if (isDark) MintGlowCta else LagoonTeal,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${familyUnit.familyName} • Tap your name",
                        color = if (isDark) DarkOnSurface else LagoonTealDeep,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 2. Sculpted 3D Pearl-Clay Family Boarding Card Container
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .pearlClay3D(
                        cornerRadius = 28.dp,
                        darkMode = isDark,
                        surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                        elevation = 12.dp,
                        ledgeDepth = 4.dp
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Who is playing?",
                        color = if (isDark) DarkOnSurface else LagoonTealInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        maxLines = 1
                    )
                    Text(
                        text = "${familyUnit.members.size} members + Moly",
                        color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        maxLines = 1
                    )
                }

                accounts.forEach { account ->
                    val isTransitioning = transitioningMemberName == account.member.name
                    val isAnyTransitioning = transitioningMemberName != null
                    val profile = profiles.firstOrNull { it.memberId == account.member.name }

                    PearlFamilyBoardingCard(
                        account = account,
                        customPhotoUri = profile?.customPhotoUri,
                        isSelected = isTransitioning || selectedAccountName == account.member.name,
                        dimmed = isAnyTransitioning && !isTransitioning,
                        isDark = isDark,
                        reducedMotion = a11y.reducedMotion,
                        testTag = "quick_pick_${account.member.name.lowercase()}",
                        onClick = {
                            if (isAnyTransitioning) return@PearlFamilyBoardingCard
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            ArcadeAudioEngine.playBoardTap(isPlayerX = account.member == FamilyMemberId.ZAYN)
                            onClearError()
                            if (a11y.reducedMotion) {
                                selectedAccountName = account.member.name
                            } else {
                                transitioningMemberName = account.member.name
                                scope.launch {
                                    delay(140L)
                                    selectedAccountName = account.member.name
                                    transitioningMemberName = null
                                }
                            }
                        }
                    )
                }

                // New Family / Join Code Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clayPressScale(reducedMotion = a11y.reducedMotion)
                            .pearlClay3D(
                                cornerRadius = 18.dp,
                                darkMode = isDark,
                                surfaceColor = if (isDark) LagoonNightTop else PearlClaySurface,
                                elevation = 5.dp,
                                ledgeDepth = 2.2.dp
                            )
                            .clickable {
                                onClearOnboardingState()
                                showCreateFamilyDialog = true
                            }
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                            .testTag("create_family_button"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.GroupAdd,
                            contentDescription = null,
                            tint = if (isDark) MintGlowCta else LagoonTealDeep,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "+ New Family",
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clayPressScale(reducedMotion = a11y.reducedMotion)
                            .pearlClay3D(
                                cornerRadius = 18.dp,
                                darkMode = isDark,
                                surfaceColor = if (isDark) LagoonNightTop else PearlClaySurface,
                                elevation = 5.dp,
                                ledgeDepth = 2.2.dp
                            )
                            .clickable {
                                onClearOnboardingState()
                                showJoinCodeDialog = true
                            }
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                            .testTag("join_family_code_button"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Key,
                            contentDescription = null,
                            tint = ButtercupGoldDeep,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Join Code",
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    if (selectedAccount != null) {
        val selectedProfile = profiles.firstOrNull { it.memberId == selectedAccount.member.name }
        PearlPinVerificationDialog(
            account = selectedAccount,
            customPhotoUri = selectedProfile?.customPhotoUri,
            isLoading = loginUiState.isLoading,
            errorMessage = loginUiState.errorMessage,
            isDark = isDark,
            reducedMotion = a11y.reducedMotion,
            onDismiss = {
                if (!loginUiState.isLoading) {
                    onClearError()
                    selectedAccountName = null
                }
            },
            onClearError = onClearError,
            onCompletePin = { fourDigitPin ->
                onSubmitFamilyPin(selectedAccount.member, fourDigitPin)
            }
        )
    }

    if (showCreateFamilyDialog) {
        CreateFamilyUnitDialog(
            onboardingState = onboardingState,
            onDismiss = {
                showCreateFamilyDialog = false
                onClearOnboardingState()
            },
            onCreateFamily = { name, drafts ->
                onCreateFamilyUnit(name, drafts)
            }
        )
    }

    if (showJoinCodeDialog) {
        JoinFamilyByCodeDialog(
            onboardingState = onboardingState,
            onDismiss = {
                showJoinCodeDialog = false
                onClearOnboardingState()
            },
            onLookupCode = onLookupInviteCode,
            onJoinSlot = { unit, slot, pin, draft ->
                onJoinFamilyAsSlot(unit, slot, pin, draft)
            }
        )
    }
}

@Composable
private fun PearlFamilyBoardingCard(
    account: FamilyLoginAccount,
    customPhotoUri: String?,
    isSelected: Boolean,
    dimmed: Boolean,
    isDark: Boolean,
    reducedMotion: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (dimmed) 0.45f else 1f)
            .clayPressScale(reducedMotion = reducedMotion)
            .pearlClay3D(
                cornerRadius = 22.dp,
                darkMode = isDark,
                surfaceColor = if (isSelected) {
                    if (isDark) Color(0xFF195863) else Color(0xFFE0F7F4)
                } else {
                    if (isDark) LagoonNightTop else PearlClaySurface
                },
                elevation = if (isSelected) 9.dp else 5.dp,
                ledgeDepth = 2.6.dp
            )
            .border(
                width = if (isSelected) 2.dp else 1.2.dp,
                color = if (isSelected) MintGlowCta else account.accentColor.copy(alpha = 0.55f),
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(onClick = onClick)
            .semantics {
                role = Role.Button
                contentDescription = "Enter Holy Moly as ${account.displayLabel}"
            }
            .heightIn(min = 64.dp)
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .border(2.2.dp, account.accentColor, CircleShape)
                .padding(2.dp),
            contentAlignment = Alignment.Center
        ) {
            FamilyMemberAvatar(
                member = account.member,
                customPhotoUri = customPhotoUri,
                size = 44.dp,
                showBadge = false
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = account.displayLabel,
                color = if (isDark) DarkOnSurface else LagoonTealInk,
                fontWeight = FontWeight.Black,
                fontSize = 16.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = account.magicalTitle,
                color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (isSelected) MintGlowCta else account.accentColor.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = if (isSelected) MintGlowInk else if (isDark) DarkOnSurface else LagoonTealInk,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun PearlPinVerificationDialog(
    account: FamilyLoginAccount,
    customPhotoUri: String?,
    isLoading: Boolean,
    errorMessage: String?,
    isDark: Boolean,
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
        ArcadeAudioEngine.playBoardTap(isPlayerX = true)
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
                .padding(horizontal = 20.dp)
                .widthIn(max = 368.dp)
                .fillMaxWidth()
                .pearlClay3D(
                    cornerRadius = 28.dp,
                    darkMode = isDark,
                    surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                    elevation = 20.dp,
                    ledgeDepth = 4.5.dp
                )
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .testTag("login_pin_dialog")
        ) {
            IconButton(
                onClick = onDismiss,
                enabled = !isLoading,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(42.dp)
                    .testTag("login_pin_close_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close",
                    tint = if (isDark) DarkOnSurface else LagoonTealInk,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .border(2.4.dp, account.accentColor, CircleShape)
                        .padding(3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FamilyMemberAvatar(
                        member = account.member,
                        customPhotoUri = customPhotoUri,
                        size = 56.dp,
                        showBadge = false
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = account.displayLabel,
                        color = if (isDark) DarkOnSurface else LagoonTealInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp,
                        maxLines = 1
                    )
                    Text(
                        text = "Enter your 4-digit PIN",
                        color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }

                // 4 Star PIN Boxes
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(vertical = 2.dp)
                        .testTag("login_password_input")
                ) {
                    for (index in 0 until 4) {
                        val isFilled = index < pin.length
                        val isCurrent = index == pin.length && !isLoading
                        val slotFill by animateColorAsState(
                            targetValue = when {
                                isFilled -> ButtercupGold
                                isDark -> LagoonNightTop
                                else -> PearlClaySurface
                            },
                            animationSpec = tween(if (reducedMotion) 0 else 130),
                            label = "pin_slot_$index"
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(slotFill)
                                .border(
                                    width = if (isCurrent || isFilled) 2.dp else 1.2.dp,
                                    color = when {
                                        isFilled -> ButtercupGoldDeep
                                        isCurrent -> MintGlowCta
                                        isDark -> LagoonGlassRim.copy(alpha = 0.25f)
                                        else -> PearlClayBevel
                                    },
                                    shape = RoundedCornerShape(14.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isFilled) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = LagoonTealInk,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                if (isLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = if (isDark) MintGlowCta else LagoonTeal,
                            strokeWidth = 2.2.dp
                        )
                        Text(
                            text = "Entering home…",
                            color = if (isDark) MintGlowCta else LagoonTealDeep,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    AnimatedVisibility(
                        visible = !errorMessage.isNullOrBlank(),
                        enter = fadeIn(tween(140)),
                        exit = fadeOut(tween(100))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ClayCoral.copy(alpha = if (isDark) 0.28f else 0.16f))
                                .border(1.dp, ClayCoral, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                color = if (isDark) Color(0xFFFFD6D6) else ClayCoralDeep,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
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
                                    "CLR" -> Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = !isLoading && pin.isNotEmpty()) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                pin = ""
                                                onClearError()
                                            }
                                            .testTag("pin_key_clear"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Clear",
                                            color = if (!isLoading && pin.isNotEmpty()) {
                                                if (isDark) MintGlowCta else LagoonTealDeep
                                            } else {
                                                (if (isDark) DarkOnSurfaceMuted else LagoonMutedInk).copy(alpha = 0.4f)
                                            },
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp
                                        )
                                    }

                                    "DEL" -> Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = !isLoading && pin.isNotEmpty()) {
                                                deleteDigit()
                                            }
                                            .testTag("pin_key_backspace"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                            contentDescription = "Delete digit",
                                            tint = if (!isLoading && pin.isNotEmpty()) {
                                                if (isDark) MintGlowCta else LagoonTealDeep
                                            } else {
                                                (if (isDark) DarkOnSurfaceMuted else LagoonMutedInk).copy(alpha = 0.4f)
                                            },
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    else -> Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                            .clayPressScale(
                                                enabled = !isLoading && pin.length < 4,
                                                reducedMotion = reducedMotion
                                            )
                                            .pearlClay3D(
                                                cornerRadius = 14.dp,
                                                darkMode = isDark,
                                                surfaceColor = if (isDark) LagoonNightTop else PearlClaySurface,
                                                elevation = 4.dp,
                                                ledgeDepth = 2.dp
                                            )
                                            .clickable(enabled = !isLoading && pin.length < 4) {
                                                appendDigit(key)
                                            }
                                            .testTag("pin_key_$key"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = key,
                                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 20.sp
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
}
