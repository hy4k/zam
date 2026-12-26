package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.data.local.FamilyActivityEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.BadgeElement
import com.example.data.model.FamilyMemberDraft
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyUnit
import com.example.data.model.UserSessionState
import com.example.security.ParentalAuthManager
import com.example.ui.components.AddFamilyMemberDialog
import com.example.ui.components.FamilyMemberAvatar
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
import com.example.ui.theme.LocalKinNestAccessibility
import com.example.ui.theme.MintGlowCta
import com.example.ui.theme.MintGlowCtaDeep
import com.example.ui.theme.MintGlowInk
import com.example.ui.theme.PearlClayBevel
import com.example.ui.theme.PearlClayLight
import com.example.ui.theme.PearlClaySurface
import com.example.ui.theme.SeafoamBackdropBottom
import com.example.ui.theme.SeafoamBackdropMid
import com.example.ui.theme.SeafoamBackdropTop
import com.example.ui.theme.SeafoamShadowTint
import com.example.ui.theme.clayPressScale
import com.example.ui.theme.claymorphic
import com.example.ui.theme.pearlClay3D

@Composable
private fun pearlFieldColors(isDark: Boolean) = OutlinedTextFieldDefaults.colors(
    focusedTextColor = if (isDark) DarkOnSurface else LagoonTealInk,
    unfocusedTextColor = if (isDark) DarkOnSurface else LagoonTealInk,
    focusedBorderColor = if (isDark) MintGlowCta else LagoonTeal,
    unfocusedBorderColor = if (isDark) LagoonGlassRim.copy(alpha = 0.35f) else PearlClayBevel,
    focusedLabelColor = if (isDark) MintGlowCta else LagoonTealDeep,
    unfocusedLabelColor = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
    cursorColor = if (isDark) MintGlowCta else LagoonTeal,
    focusedContainerColor = if (isDark) LagoonNightTop else PearlClaySurface,
    unfocusedContainerColor = if (isDark) LagoonNightTop.copy(alpha = 0.7f) else PearlClaySurface.copy(alpha = 0.9f)
)

@Composable
private fun SettingsActionButton(
    text: String,
    surfaceColor: Color,
    contentColor: Color,
    reducedMotion: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(48.dp)
            .clayPressScale(reducedMotion = reducedMotion)
            .claymorphic(
                cornerRadius = 20.dp,
                surfaceColor = surfaceColor,
                elevation = 7.dp,
                shadowTint = SeafoamShadowTint,
                ledgeDepth = 3.dp
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp)
            .testTag(testTag)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(7.dp))
        }
        Text(
            text = text,
            color = contentColor,
            fontWeight = FontWeight.Black,
            fontSize = 13.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Family Profile & Parental Settings Screen restyled in unified 3D Seafoam-Pearl & Lagoon-Glass aesthetic.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentalSettingsScreen(
    session: UserSessionState,
    profiles: List<UserProfileEntity>,
    parentLogs: List<FamilyActivityEntity>,
    onCustomizeMyProfile: (BadgeElement, String?) -> Unit,
    onUnlockWithPin: (String) -> Boolean,
    onBiometricUnlocked: () -> Unit,
    onUpdatePin: (String) -> Unit,
    onToggleQuietHours: (Boolean) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onToggleDarkMode: (Boolean?) -> Unit,
    onReassignDeviceOwner: (FamilyMemberId) -> Unit,
    onAddParentLog: (title: String, note: String, cost: String) -> Unit,
    onLockAndBack: () -> Unit,
    onSignOut: () -> Unit,
    familyUnit: FamilyUnit = FamilyUnit.legacyDefault(),
    onRotateInviteCode: () -> Unit = {},
    onAddFamilyMember: (FamilyMemberDraft) -> Unit = {}
) {
    BackHandler { onLockAndBack() }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val a11y = LocalKinNestAccessibility.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.25f

    var showAddMemberDialog by remember { mutableStateOf(false) }
    var copiedCodeBanner by remember { mutableStateOf(false) }
    val selfMember = session.deviceOwner ?: session.activeMember ?: FamilyMemberId.MITHUN
    val selfProfile = profiles.firstOrNull { it.memberId == selfMember.name }
    val currentBadge = runCatching {
        BadgeElement.valueOf(selfProfile?.badgeElement ?: BadgeElement.ROCKET.name)
    }.getOrDefault(BadgeElement.ROCKET)

    var selectedBadge by remember(selfMember, currentBadge) { mutableStateOf(currentBadge) }
    var pickedPhotoUri by remember(selfMember, selfProfile?.customPhotoUri) {
        mutableStateOf(selfProfile?.customPhotoUri)
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let { pickedPhotoUri = it.toString() }
    }

    var pinInput by remember { mutableStateOf("") }
    var newPinInput by remember { mutableStateOf("") }
    var newLogTitle by remember { mutableStateOf("") }
    var newLogCost by remember { mutableStateOf("") }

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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Header
            item {
                Row(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clayPressScale(reducedMotion = a11y.reducedMotion)
                            .pearlClay3D(
                                cornerRadius = 14.dp,
                                darkMode = isDark,
                                surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                                elevation = 6.dp,
                                ledgeDepth = 2.6.dp
                            )
                            .clickable(onClick = onLockAndBack)
                            .testTag("subscreen_back_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = if (isDark) DarkOnSurface else LagoonTealInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Family Settings",
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 21.sp,
                            maxLines = 1
                        )
                        Text(
                            text = "${familyUnit.familyName} • ${familyUnit.displayNameFor(selfMember)}",
                            color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 1. Style Your Look Card
            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .pearlClay3D(
                            cornerRadius = 28.dp,
                            darkMode = isDark,
                            surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                            elevation = 10.dp,
                            ledgeDepth = 3.6.dp
                        )
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Your Profile (${familyUnit.shortNameFor(selfMember)})",
                        color = if (isDark) DarkOnSurface else LagoonTealInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )

                    FamilyMemberAvatar(
                        member = selfMember,
                        customPhotoUri = pickedPhotoUri,
                        badge = selectedBadge,
                        size = 86.dp,
                        isOnline = true
                    )

                    SettingsActionButton(
                        text = "Pick Profile Photo",
                        surfaceColor = ButtercupGold,
                        contentColor = LagoonTealInk,
                        reducedMotion = a11y.reducedMotion,
                        icon = Icons.Rounded.PhotoLibrary,
                        testTag = "pick_avatar_photo_button",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )

                    Text(
                        text = "Fun Badge",
                        color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BadgeElement.entries.forEach { badge ->
                            val isSelected = selectedBadge == badge
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSelected) MintGlowCta
                                        else if (isDark) LagoonNightTop else PearlClaySurface
                                    )
                                    .border(
                                        width = 1.2.dp,
                                        color = if (isSelected) MintGlowCtaDeep else if (isDark) LagoonGlassRim.copy(alpha = 0.25f) else PearlClayBevel,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { selectedBadge = badge }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "${badge.emoji} ${badge.label}",
                                    color = if (isSelected) MintGlowInk else if (isDark) DarkOnSurface else LagoonTealInk,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    SettingsActionButton(
                        text = "Save My Profile",
                        surfaceColor = MintGlowCta,
                        contentColor = MintGlowInk,
                        reducedMotion = a11y.reducedMotion,
                        icon = Icons.Rounded.Save,
                        testTag = "save_avatar_style_button",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onCustomizeMyProfile(selectedBadge, pickedPhotoUri) }
                    )
                }
            }

            // 2. Switch Family Member / Sign Out Card
            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .pearlClay3D(
                            cornerRadius = 26.dp,
                            darkMode = isDark,
                            surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                            elevation = 8.dp,
                            ledgeDepth = 3.dp
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Switch Family Member",
                        color = if (isDark) DarkOnSurface else LagoonTealInk,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        maxLines = 1
                    )
                    Text(
                        text = "${familyUnit.displayNameFor(selfMember)} • ${familyUnit.callSignFor(selfMember)}",
                        color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    SettingsActionButton(
                        text = "Sign Out / Switch Person",
                        surfaceColor = ClayCoral,
                        contentColor = Color.White,
                        reducedMotion = a11y.reducedMotion,
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        testTag = "settings_sign_out_button",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onSignOut
                    )
                }
            }

            // 3. PIN / Biometric-Gated Parents' Corner
            if (!session.isParentalUnlocked) {
                item {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth()
                            .pearlClay3D(
                                cornerRadius = 28.dp,
                                darkMode = isDark,
                                surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                                elevation = 10.dp,
                                ledgeDepth = 3.6.dp
                            )
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(ButtercupGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Parental Lock",
                                tint = LagoonTealInk,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                        Text(
                            text = if (familyUnit.isLegacyDefault()) "Vapi & Ummi's Parent Corner" else "Parents' Corner",
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                        Text(
                            text = "Unlock with Family PIN (default: 2468)",
                            color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { pinInput = it.filter(Char::isDigit).take(6) },
                            label = { Text("Family PIN") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            colors = pearlFieldColors(isDark),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("parent_pin_input")
                        )
                        SettingsActionButton(
                            text = "Unlock Parent Controls",
                            surfaceColor = LagoonTeal,
                            contentColor = PearlClayLight,
                            reducedMotion = a11y.reducedMotion,
                            testTag = "parent_unlock_pin_button",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onUnlockWithPin(pinInput) }
                        )
                        if (ParentalAuthManager.canUseBiometrics(context) && context is FragmentActivity) {
                            SettingsActionButton(
                                text = "Use Fingerprint / Face",
                                surfaceColor = MintGlowCta,
                                contentColor = MintGlowInk,
                                reducedMotion = a11y.reducedMotion,
                                icon = Icons.Rounded.Fingerprint,
                                testTag = "parent_biometric_button",
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    ParentalAuthManager.showBiometricPrompt(
                                        activity = context,
                                        onSuccess = onBiometricUnlocked,
                                        onFallbackToPin = {}
                                    )
                                }
                            )
                        }
                    }
                }
            } else {
                // Unlocked Comfort & Theme Toggles
                item {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth()
                            .pearlClay3D(
                                cornerRadius = 26.dp,
                                darkMode = isDark,
                                surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                                elevation = 9.dp,
                                ledgeDepth = 3.2.dp
                            )
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Comfort & Theme",
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            maxLines = 1
                        )
                        val switchColors = SwitchDefaults.colors(
                            checkedThumbColor = PearlClayLight,
                            checkedTrackColor = MintGlowCtaDeep,
                            uncheckedThumbColor = PearlClayLight,
                            uncheckedTrackColor = PearlClayBevel
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Quiet Hours (Gentle Chimes)",
                                color = if (isDark) DarkOnSurface else LagoonTealInk,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = session.quietHoursEnabled,
                                onCheckedChange = onToggleQuietHours,
                                colors = switchColors
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Reduced Motion",
                                color = if (isDark) DarkOnSurface else LagoonTealInk,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = session.reducedMotionEnabled,
                                onCheckedChange = onToggleReducedMotion,
                                colors = switchColors
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Cosmic Lagoon Dark Mode",
                                color = if (isDark) DarkOnSurface else LagoonTealInk,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = session.darkModeOverride == true,
                                onCheckedChange = { onToggleDarkMode(if (it) true else null) },
                                colors = switchColors
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newPinInput,
                                onValueChange = { newPinInput = it.filter(Char::isDigit).take(6) },
                                label = { Text("New PIN (4+ digits)") },
                                singleLine = true,
                                shape = RoundedCornerShape(18.dp),
                                colors = pearlFieldColors(isDark),
                                modifier = Modifier.weight(1f)
                            )
                            SettingsActionButton(
                                text = "Save",
                                surfaceColor = MintGlowCta,
                                contentColor = MintGlowInk,
                                reducedMotion = a11y.reducedMotion,
                                testTag = "save_new_pin_button",
                                onClick = {
                                    if (newPinInput.length >= 4) {
                                        onUpdatePin(newPinInput)
                                        newPinInput = ""
                                    }
                                }
                            )
                        }
                    }
                }

                // Family Invite Code & Members Card
                item {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth()
                            .pearlClay3D(
                                cornerRadius = 26.dp,
                                darkMode = isDark,
                                surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                                elevation = 9.dp,
                                ledgeDepth = 3.2.dp
                            )
                            .padding(18.dp)
                            .testTag("family_unit_settings_card"),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${familyUnit.familyName} (${familyUnit.members.size}/5 + Moly)",
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isDark) LagoonNightTop else PearlClaySurface)
                                    .border(
                                        1.dp,
                                        if (isDark) LagoonGlassRim.copy(alpha = 0.3f) else PearlClayBevel,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = if (copiedCodeBanner) "Copied: ${familyUnit.inviteCode}" else "Invite: ${familyUnit.inviteCode}",
                                    color = if (isDark) DarkOnSurface else LagoonTealInk,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(LagoonTeal)
                                    .clickable {
                                        clipboardManager.setText(AnnotatedString(familyUnit.inviteCode))
                                        copiedCodeBanner = true
                                    }
                                    .testTag("copy_invite_code_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Copy invite code",
                                    tint = PearlClayLight,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(ButtercupGold)
                                    .clickable {
                                        copiedCodeBanner = false
                                        onRotateInviteCode()
                                    }
                                    .testTag("rotate_invite_code_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Rotate invite code",
                                    tint = LagoonTealInk,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            familyUnit.members.forEach { m ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isDark) LagoonNightTop else PearlClaySurface)
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "${m.displayName} • ${m.role.label}",
                                        color = if (isDark) DarkOnSurface else LagoonTealInk,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (familyUnit.members.size < FamilyMemberId.MAX_FAMILY_HUMANS) {
                            SettingsActionButton(
                                text = "+ Add Family Member",
                                surfaceColor = MintGlowCta,
                                contentColor = MintGlowInk,
                                reducedMotion = a11y.reducedMotion,
                                icon = Icons.Rounded.PersonAdd,
                                testTag = "open_add_family_member_button",
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { showAddMemberDialog = true }
                            )
                        }
                    }
                }

                // Quick Phone Owner Switch
                item {
                    val currentOwner = session.deviceOwner ?: session.activeMember ?: FamilyMemberId.MITHUN
                    Column(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth()
                            .pearlClay3D(
                                cornerRadius = 26.dp,
                                darkMode = isDark,
                                surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                                elevation = 8.dp,
                                ledgeDepth = 3.dp
                            )
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Assign This Phone To",
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            maxLines = 1
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            familyUnit.activeSlots.forEach { member ->
                                val isAssigned = member == currentOwner
                                SettingsActionButton(
                                    text = familyUnit.shortNameFor(member),
                                    surfaceColor = if (isAssigned) MintGlowCta else LagoonTeal,
                                    contentColor = if (isAssigned) MintGlowInk else PearlClayLight,
                                    reducedMotion = a11y.reducedMotion,
                                    testTag = "reassign_device_${member.name.lowercase()}",
                                    onClick = { onReassignDeviceOwner(member) }
                                )
                            }
                        }
                    }
                }

                // Parents' Notes Log
                item {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth()
                            .pearlClay3D(
                                cornerRadius = 26.dp,
                                darkMode = isDark,
                                surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                                elevation = 8.dp,
                                ledgeDepth = 3.dp
                            )
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (familyUnit.isLegacyDefault()) "Vapi & Ummi's Notes" else "Parents' Notes",
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            maxLines = 1
                        )
                        OutlinedTextField(
                            value = newLogTitle,
                            onValueChange = { newLogTitle = it },
                            label = { Text("Task / Note") },
                            shape = RoundedCornerShape(18.dp),
                            colors = pearlFieldColors(isDark),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newLogCost,
                            onValueChange = { newLogCost = it },
                            label = { Text("Split / Details") },
                            shape = RoundedCornerShape(18.dp),
                            colors = pearlFieldColors(isDark),
                            modifier = Modifier.fillMaxWidth()
                        )
                        SettingsActionButton(
                            text = "Save Parent Note",
                            surfaceColor = LagoonTeal,
                            contentColor = PearlClayLight,
                            reducedMotion = a11y.reducedMotion,
                            testTag = "add_parent_ledger_button",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                if (newLogTitle.isNotBlank()) {
                                    onAddParentLog(
                                        newLogTitle.trim(),
                                        "Parent household note",
                                        newLogCost.ifBlank { "50/50 split" }
                                    )
                                    newLogTitle = ""
                                    newLogCost = ""
                                }
                            }
                        )
                    }
                }

                items(parentLogs, key = { it.id }) { log ->
                    Column(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth()
                            .pearlClay3D(
                                cornerRadius = 20.dp,
                                darkMode = isDark,
                                surfaceColor = if (isDark) LagoonGlassSurface else PearlClayLight,
                                elevation = 6.dp,
                                ledgeDepth = 2.4.dp
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = log.title,
                            color = if (isDark) DarkOnSurface else LagoonTealInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = log.subtitle,
                            color = if (isDark) DarkOnSurfaceMuted else LagoonMutedInk,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp
                        )
                        log.costEstimate?.let {
                            Text(
                                text = it,
                                color = if (isDark) ButtercupGold else ButtercupGoldDeep,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(18.dp)) }
        }
    }

    if (showAddMemberDialog) {
        AddFamilyMemberDialog(
            familyUnit = familyUnit,
            onDismiss = { showAddMemberDialog = false },
            onSaveMember = { draft ->
                showAddMemberDialog = false
                onAddFamilyMember(draft)
            }
        )
    }
}
