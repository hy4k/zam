package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import coil.compose.AsyncImage
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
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
import com.example.ui.components.JoinFamilyByCodeDialog
import com.example.ui.components.FamilyMemberAvatar
import com.example.ui.components.InteractiveGoldenAirplaneSky
import com.example.ui.components.LiquidOceanWaveOverlay
import com.example.ui.components.MagicGoldDeep
import com.example.ui.components.MagicGoldLight
import com.example.ui.components.MagicGoldPrimary
import com.example.ui.components.MagicLagoonAbyss
import com.example.ui.components.MagicLagoonBright
import com.example.ui.components.MagicLagoonDeep
import com.example.ui.components.MagicLagoonMid
import com.example.ui.components.MagicObsidian
import com.example.ui.components.MagicPaperCream
import com.example.ui.components.MagicSunsetAmber
import com.example.ui.components.ObsidianPeeledDayHeader
import com.example.ui.components.SculptedRecessedAnalogClock
import com.example.ui.game.ArcadeAudioEngine
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val MagicEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val MagicErrorBg = Color(0xFF4D1A28)
private val MagicErrorText = Color(0xFFFFC4D2)

private data class FamilyLoginAccount(
    val member: FamilyMemberId,
    val username: String,
    val displayLabel: String,
    val magicalTitle: String,
    val accentColor: Color
)

/**
 * Magical Adventure Front Page & Family Boarding Portal for Holy Moly!
 *
 * Deeply fuses all 3 visual worlds to amaze 6-year-old Zayn Adam:
 * 1. Living translucent turquoise ocean waves with tap splash ripples & rising bubbles
 * 2. Matte obsidian day header with an interactive 3D curled page peel + carved-in sunset-amber live analog clock
 * 3. Dreamy 3D Pixar-clay island diorama + interactive golden toy airliner (tap for a sky barrel-roll & starburst!)
 *
 * Preserves 100% of existing family identities, 4-digit PIN verification flow, testTags, and navigation.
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

    var selectedAccountName by rememberSaveable { mutableStateOf<String?>(null) }
    var transitioningMemberName by remember { mutableStateOf<String?>(null) }
    var showCreateFamilyDialog by remember { mutableStateOf(false) }
    var showJoinCodeDialog by remember { mutableStateOf(false) }
    var appeared by remember { mutableStateOf(a11y.reducedMotion) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Live 1-second clock heartbeat for the carved analog clock & peeled header
    LaunchedEffect(Unit) {
        appeared = true
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val accounts = remember(familyUnit) {
        familyUnit.members
            .sortedBy { if (it.role.isParent) 1 else 0 }
            .map { member ->
                val accent = when (member.slot) {
                    FamilyMemberId.ZAYN -> MagicGoldPrimary
                    FamilyMemberId.MAFITHA -> MagicSunsetAmber
                    FamilyMemberId.MITHUN -> MagicLagoonBright
                    FamilyMemberId.KID_2 -> Color(0xFF4FB286)
                    FamilyMemberId.KID_3 -> Color(0xFFB39DDB)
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

    // Subtle dreamy breathing parallax on the 3D clay island diorama
    val bgInfinite = rememberInfiniteTransition(label = "magic_diorama_breath")
    val bgScale by bgInfinite.animateFloat(
        initialValue = 1.01f,
        targetValue = if (a11y.reducedMotion) 1.01f else 1.055f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_breath_scale"
    )

    val contentAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (a11y.reducedMotion) 0 else 480,
            easing = MagicEase
        ),
        label = "entry_fade"
    )
    val contentRise by animateDpAsState(
        targetValue = if (appeared || a11y.reducedMotion) 0.dp else 14.dp,
        animationSpec = tween(
            durationMillis = if (a11y.reducedMotion) 0 else 520,
            easing = MagicEase
        ),
        label = "entry_rise"
    )

    // Ocean tide swells upward gently whenever someone taps their boarding card!
    val targetTide = if (transitioningMemberName != null || selectedAccount != null) 0.50f else 0.56f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MagicLagoonAbyss)
    ) {
        // 1. Bespoke 3D Clay Diorama Island World Backdrop (decoded asynchronously off the Main Thread)
        AsyncImage(
            model = R.drawable.img_login_magic_world_1796595746111,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = bgScale
                    scaleY = bgScale
                }
        )

        // Soft vertical scrim in bottom abyss so ocean glass cards pop with high contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to Color(0x220B1324),
                            0.46f to Color.Transparent,
                            0.62f to Color(0x38033844),
                            1.00f to Color(0xC4031F2A)
                        )
                    )
                )
        )

        // 2. Reference 1 Video: Living Translucent Turquoise Ocean Waves + Tap Splash Ripples!
        LiquidOceanWaveOverlay(
            tideFraction = targetTide,
            reducedMotion = a11y.reducedMotion,
            modifier = Modifier.fillMaxSize()
        )

        // 3. Foreground Interactive Adventure Stage & Ocean-Glass Family Boarding Dock
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWide = maxWidth >= 600.dp
            val horizontalPad = if (isWide) 32.dp else 16.dp

            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(horizontal = horizontalPad, vertical = 12.dp)
                    .alpha(contentAlpha)
                    .offset(y = contentRise),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // -----------------------------------------------------------------
                // TOP: Reference 2 — Obsidian Matte Header with Interactive Curled Peel!
                // -----------------------------------------------------------------
                ObsidianPeeledDayHeader(
                    nowMillis = nowMillis,
                    reducedMotion = a11y.reducedMotion
                )

                // -----------------------------------------------------------------
                // MIDDLE: Reference 3 Golden Airplane Sky + Reference 2 Carved Clock!
                // -----------------------------------------------------------------
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Tap-to-barrel-roll 3D Golden Airliner soaring above the clay island!
                    InteractiveGoldenAirplaneSky(
                        reducedMotion = a11y.reducedMotion
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Carved-in Sunset-Amber Live Analog Clock + Floating Sea-Glass Island Status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Reference 2: Recessed Debossed 3D Sunset-Orange Analog Clock Bowl
                        SculptedRecessedAnalogClock(
                            nowMillis = nowMillis,
                            reducedMotion = a11y.reducedMotion,
                            size = if (isWide) 128.dp else 112.dp
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        // Reference 1: Floating Translucent Sea-Glass Island Telemetry Card
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .shadow(
                                    elevation = 10.dp,
                                    shape = RoundedCornerShape(22.dp),
                                    ambientColor = Color(0x66022C36),
                                    spotColor = Color(0x88022C36)
                                )
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xD80A4B56),
                                            Color(0xC4073642)
                                        )
                                    )
                                )
                                .border(
                                    width = 1.2.dp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.55f),
                                            MagicLagoonBright.copy(alpha = 0.35f),
                                            Color.Transparent
                                        )
                                    ),
                                    shape = RoundedCornerShape(22.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FlightTakeoff,
                                        contentDescription = null,
                                        tint = MagicGoldLight,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "MAGIC PORTAL",
                                        style = TextStyle(
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.5.sp,
                                            letterSpacing = 1.2.sp
                                        ),
                                        color = MagicGoldLight
                                    )
                                }
                                Text(
                                    text = "Ready to fly home!",
                                    style = TextStyle(
                                        fontFamily = PlayfairDisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        lineHeight = 20.sp
                                    ),
                                    color = Color.White
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Waves,
                                        contentDescription = null,
                                        tint = MagicLagoonBright,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Tap waves or plane ✨",
                                        style = TextStyle(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.sp
                                        ),
                                        color = Color(0xFFCFFAF5),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // -----------------------------------------------------------------
                // BOTTOM: Floating Turquoise Sea-Glass "Who's Boarding?" Family Portal
                // -----------------------------------------------------------------
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp)
                        .shadow(
                            elevation = 18.dp,
                            shape = RoundedCornerShape(28.dp),
                            ambientColor = Color(0x88011820),
                            spotColor = Color(0xAA011820)
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xD80A4B57),
                                    Color(0xE806313E)
                                )
                            )
                        )
                        .border(
                            width = 1.3.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.55f),
                                    MagicLagoonBright.copy(alpha = 0.45f),
                                    MagicGoldLight.copy(alpha = 0.28f)
                                )
                            ),
                            shape = RoundedCornerShape(28.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MagicGoldLight,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = familyUnit.familyName,
                                    style = TextStyle(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        letterSpacing = 0.2.sp
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${familyUnit.members.size}/5 + Moly",
                                style = TextStyle(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                ),
                                color = Color(0xFFA7EAE4),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        accounts.forEach { account ->
                            val isTransitioning = transitioningMemberName == account.member.name
                            val isAnyTransitioning = transitioningMemberName != null
                            val profile = profiles.firstOrNull { it.memberId == account.member.name }

                            MagicalFamilyBoardingCard(
                                account = account,
                                customPhotoUri = profile?.customPhotoUri,
                                isSelected = isTransitioning || selectedAccountName == account.member.name,
                                dimmed = isAnyTransitioning && !isTransitioning,
                                reducedMotion = a11y.reducedMotion,
                                testTag = "quick_pick_${account.member.name.lowercase()}",
                                onClick = {
                                    if (isAnyTransitioning) return@MagicalFamilyBoardingCard
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    ArcadeAudioEngine.playBoardTap(isPlayerX = account.member == FamilyMemberId.ZAYN)
                                    onClearError()
                                    if (a11y.reducedMotion) {
                                        selectedAccountName = account.member.name
                                    } else {
                                        transitioningMemberName = account.member.name
                                        scope.launch {
                                            delay(170L)
                                            selectedAccountName = account.member.name
                                            transitioningMemberName = null
                                        }
                                    }
                                }
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0x660B5662))
                                    .border(1.dp, MagicGoldLight.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                    .clickable {
                                        onClearOnboardingState()
                                        showCreateFamilyDialog = true
                                    }
                                    .padding(horizontal = 10.dp, vertical = 9.dp)
                                    .testTag("create_family_button"),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.GroupAdd, contentDescription = null, tint = MagicGoldLight, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "+ New Family",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0x660B5662))
                                    .border(1.dp, MagicLagoonBright.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                    .clickable {
                                        onClearOnboardingState()
                                        showJoinCodeDialog = true
                                    }
                                    .padding(horizontal = 10.dp, vertical = 9.dp)
                                    .testTag("join_family_code_button"),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Key, contentDescription = null, tint = MagicLagoonBright, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Join Code",
                                    color = Color.White,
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
        }
    }

    // Preserved 4-Digit PIN Verification Dialog (styled in matching Ocean-Glass & Golden-Star aesthetic!)
    if (selectedAccount != null) {
        val selectedProfile = profiles.firstOrNull { it.memberId == selectedAccount.member.name }
        MagicalPinVerificationDialog(
            account = selectedAccount,
            customPhotoUri = selectedProfile?.customPhotoUri,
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
private fun MagicalFamilyBoardingCard(
    account: FamilyLoginAccount,
    customPhotoUri: String?,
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
    val animMs = if (reducedMotion) 0 else 180

    val cardScale by animateFloatAsState(
        targetValue = when {
            isPressed && !reducedMotion -> 0.975f
            isSelected && !reducedMotion -> 1.02f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "card_scale_${account.member.name}"
    )

    val cardBg by animateColorAsState(
        targetValue = when {
            isSelected -> Color(0xFF126873)
            isPressed -> Color(0xFF0E5A66)
            isHovered || isFocused -> Color(0xCC0F5D68)
            else -> Color(0x9E0B4A57)
        },
        animationSpec = tween(animMs, easing = MagicEase),
        label = "card_bg_${account.member.name}"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected || isFocused -> account.accentColor
            isHovered || isPressed -> account.accentColor.copy(alpha = 0.72f)
            else -> Color.White.copy(alpha = 0.24f)
        },
        animationSpec = tween(animMs, easing = MagicEase),
        label = "card_border_${account.member.name}"
    )

    val arrowShift by animateDpAsState(
        targetValue = if ((isSelected || isHovered || isFocused) && !reducedMotion) 4.dp else 0.dp,
        animationSpec = tween(animMs, easing = MagicEase),
        label = "arrow_shift_${account.member.name}"
    )

    val rowAlpha by animateFloatAsState(
        targetValue = if (dimmed) 0.42f else 1f,
        animationSpec = tween(animMs, easing = MagicEase),
        label = "row_alpha_${account.member.name}"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(rowAlpha)
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .clip(RoundedCornerShape(20.dp))
            .background(cardBg)
            .border(
                width = if (isActive) 1.6.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(20.dp)
            )
            .hoverable(interactionSource = interactionSource)
            .focusable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .semantics {
                role = Role.Button
                contentDescription = "Board Holy Moly as ${account.displayLabel}"
            }
            .heightIn(min = 62.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Real circular family portrait inside a luminous halo ring
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .border(2.dp, account.accentColor.copy(alpha = 0.85f), CircleShape)
                .padding(2.dp),
            contentAlignment = Alignment.Center
        ) {
            FamilyMemberAvatar(
                member = account.member,
                customPhotoUri = customPhotoUri,
                size = 42.dp,
                showBadge = false
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = account.displayLabel,
                style = TextStyle(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.5.sp,
                    lineHeight = 20.sp
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = account.magicalTitle,
                style = TextStyle(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp
                ),
                color = account.accentColor.copy(alpha = 0.95f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Tactile warm golden boarding arrow pill (echoing Reference 3's golden CTA button!)
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    brush = if (isActive) {
                        Brush.linearGradient(listOf(MagicGoldLight, MagicGoldPrimary, MagicSunsetAmber))
                    } else {
                        Brush.linearGradient(listOf(Color(0x45FFFFFF), Color(0x28FFFFFF)))
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = if (isActive) MagicObsidian else Color.White,
                modifier = Modifier
                    .offset(x = arrowShift)
                    .size(18.dp)
            )
        }
    }
}

/**
 * Magical Ocean-Glass & Golden-Star 4-Digit PIN Dialog.
 * Preserves the exact existing PIN authentication contract, usernames, and Compose testTags.
 */
@Composable
private fun MagicalPinVerificationDialog(
    account: FamilyLoginAccount,
    customPhotoUri: String?,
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
                .padding(horizontal = 22.dp)
                .widthIn(max = 368.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 24.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = Color(0xAA02101A),
                    spotColor = Color(0xCC02101A)
                )
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xF50E2433), MagicObsidian)
                    )
                )
                .border(
                    width = 1.4.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            MagicLagoonBright.copy(alpha = 0.65f),
                            MagicGoldLight.copy(alpha = 0.55f),
                            MagicSunsetAmber.copy(alpha = 0.45f)
                        )
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(horizontal = 22.dp, vertical = 20.dp)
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
                    tint = Color(0xFFB5D6DD),
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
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
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = account.displayLabel,
                        style = TextStyle(
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        ),
                        color = MagicPaperCream
                    )
                    Text(
                        text = "Enter your 4-digit secret code",
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        ),
                        color = Color(0xFFA7D8DE)
                    )
                }

                // 4 Glowing Star PIN Slots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .testTag("login_password_input")
                ) {
                    for (index in 0 until 4) {
                        val isFilled = index < pin.length
                        val isCurrent = index == pin.length && !isLoading
                        val slotFill by animateColorAsState(
                            targetValue = if (isFilled) MagicSunsetAmber else Color(0xFF152A3A),
                            animationSpec = tween(if (reducedMotion) 0 else 140),
                            label = "pin_slot_$index"
                        )
                        val slotBorder by animateColorAsState(
                            targetValue = when {
                                isFilled -> MagicGoldLight
                                isCurrent -> MagicLagoonBright
                                else -> Color.White.copy(alpha = 0.22f)
                            },
                            animationSpec = tween(if (reducedMotion) 0 else 140),
                            label = "pin_border_$index"
                        )

                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(slotFill)
                                .border(
                                    width = if (isCurrent || isFilled) 1.8.dp else 1.dp,
                                    color = slotBorder,
                                    shape = RoundedCornerShape(14.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isFilled) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = MagicObsidian,
                                    modifier = Modifier.size(20.dp)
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
                            modifier = Modifier.size(18.dp),
                            color = MagicGoldLight,
                            strokeWidth = 2.2.dp
                        )
                        Text(
                            text = "Opening the portal…",
                            style = TextStyle(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            ),
                            color = MagicGoldLight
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
                                .clip(RoundedCornerShape(12.dp))
                                .background(MagicErrorBg)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                style = TextStyle(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp
                                ),
                                color = MagicErrorText,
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
                                    "CLR" -> MagicKeypadAction(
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
                                    "DEL" -> MagicKeypadBackspace(
                                        enabled = !isLoading && pin.isNotEmpty(),
                                        reducedMotion = reducedMotion,
                                        testTag = "pin_key_backspace",
                                        modifier = Modifier.weight(1f),
                                        onClick = { deleteDigit() }
                                    )
                                    else -> MagicKeypadDigit(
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
private fun MagicKeypadDigit(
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
            pressed -> MagicLagoonMid.copy(alpha = 0.65f)
            hovered || focused -> Color(0xFF1A3A4E)
            else -> Color(0xFF142A3B)
        },
        animationSpec = tween(if (reducedMotion) 0 else 120),
        label = "key_bg_$digit"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) 0.94f else 1f,
        animationSpec = tween(if (reducedMotion) 0 else 100),
        label = "key_scale_$digit"
    )

    Box(
        modifier = modifier
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(
                width = if (focused || pressed) 1.5.dp else 1.dp,
                color = if (focused || pressed) MagicLagoonBright else Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp)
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
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp
            ),
            color = Color.White
        )
    }
}

@Composable
private fun MagicKeypadAction(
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
            pressed -> Color(0xFF1E3E52)
            hovered || focused -> Color(0xFF163042)
            else -> Color.Transparent
        },
        animationSpec = tween(if (reducedMotion) 0 else 120),
        label = "action_bg_$label"
    )

    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .then(
                if (focused) {
                    Modifier.border(1.5.dp, MagicLagoonBright, RoundedCornerShape(14.dp))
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
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp
            ),
            color = if (enabled) MagicGoldLight else Color.White.copy(alpha = 0.28f)
        )
    }
}

@Composable
private fun MagicKeypadBackspace(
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
            pressed -> Color(0xFF1E3E52)
            hovered || focused -> Color(0xFF163042)
            else -> Color.Transparent
        },
        animationSpec = tween(if (reducedMotion) 0 else 120),
        label = "backspace_bg"
    )

    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .then(
                if (focused) {
                    Modifier.border(1.5.dp, MagicLagoonBright, RoundedCornerShape(14.dp))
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
            tint = if (enabled) MagicGoldLight else Color.White.copy(alpha = 0.28f),
            modifier = Modifier.size(20.dp)
        )
    }
}
