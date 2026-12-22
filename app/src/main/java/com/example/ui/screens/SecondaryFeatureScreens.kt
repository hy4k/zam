package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.draw.clip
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
import com.example.ui.components.ClayActionButton
import com.example.ui.components.ClayCircleButton
import com.example.ui.components.ClayTextOnLight
import com.example.ui.components.FamilyMemberAvatar
import com.example.ui.components.Text3D
import com.example.ui.theme.ClayAqua
import com.example.ui.theme.ClayAquaDeep
import com.example.ui.theme.ClayCocoaInk
import com.example.ui.theme.ClayCoral
import com.example.ui.theme.ClayCoralDeep
import com.example.ui.theme.ClayDeepTealInk
import com.example.ui.theme.ClayHoney
import com.example.ui.theme.ClayMutedInk
import com.example.ui.theme.ClayPeach
import com.example.ui.theme.ClayPeachDeep
import com.example.ui.theme.ClaySage
import com.example.ui.theme.ClayTealShadow
import com.example.ui.theme.ClayTextCream
import com.example.ui.theme.ClayVanilla
import com.example.ui.theme.ClayVanillaLight
import com.example.ui.theme.clayDisc3D
import com.example.ui.theme.claymorphic

@Composable
private fun SubScreenTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ClayCircleButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back",
            clayColor = ClayPeach,
            iconTint = ClayDeepTealInk,
            size = 48.dp,
            testTag = "subscreen_back_button",
            onClick = onBack
        )
    }
}

@Composable
private fun clayLightFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = ClayDeepTealInk,
    unfocusedTextColor = ClayDeepTealInk,
    focusedBorderColor = ClayAqua,
    unfocusedBorderColor = ClayPeachDeep,
    focusedLabelColor = ClayAquaDeep,
    unfocusedLabelColor = ClayMutedInk,
    cursorColor = ClayCoral,
    focusedContainerColor = ClayVanillaLight,
    unfocusedContainerColor = ClayVanillaLight.copy(alpha = 0.9f)
)

/**
 * Gear Hub (Settings & Profile Edit):
 * Smooth Pixar-style 3D Matte Clay cards (Warm Peach-Cream & Vanilla-Cream)
 * with guaranteed-legible Deep-Teal / Cocoa 3D typography and sculpted Aqua / Coral / Honey / Sage buttons.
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Box(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
                SubScreenTopBar(onBack = onLockAndBack)
            }
        }

        // 1. Style Your Look — Warm Peach-Cream 3D Matte Clay Card
        item {
            Box(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .claymorphic(
                        cornerRadius = 30.dp,
                        surfaceColor = ClayPeach,
                        elevation = 16.dp,
                        shadowTint = ClayTealShadow,
                        ledgeDepth = 8.dp
                    )
                    .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 22.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ClayTextOnLight(
                        text = "Style Your Look (${familyUnit.displayNameFor(selfMember)})",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        textColor = ClayDeepTealInk,
                        depthDp = 1.5.dp,
                        textAlign = TextAlign.Center
                    )

                    FamilyMemberAvatar(
                        member = selfMember,
                        customPhotoUri = pickedPhotoUri,
                        badge = selectedBadge,
                        size = 88.dp,
                        isOnline = true
                    )

                    ClayActionButton(
                        text = "Pick My Profile Photo",
                        containerColor = ClayHoney,
                        icon = Icons.Rounded.PhotoLibrary,
                        testTag = "pick_avatar_photo_button",
                        modifier = Modifier.fillMaxWidth(),
                        minHeight = 50.dp,
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )

                    ClayTextOnLight(
                        text = "Choose Your Fun Badge",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        textColor = ClayCocoaInk,
                        depthDp = 1.dp,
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
                                    .claymorphic(
                                        cornerRadius = 18.dp,
                                        surfaceColor = if (isSelected) ClayCoral else ClayVanillaLight,
                                        elevation = if (isSelected) 8.dp else 4.dp,
                                        ledgeDepth = if (isSelected) 4.dp else 2.5.dp
                                    )
                                    .clickable { selectedBadge = badge }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                if (isSelected) {
                                    Text3D(
                                        text = "${badge.emoji} ${badge.label}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        depthDp = 1.1.dp
                                    )
                                } else {
                                    ClayTextOnLight(
                                        text = "${badge.emoji} ${badge.label}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        textColor = ClayDeepTealInk,
                                        depthDp = 0.8.dp
                                    )
                                }
                            }
                        }
                    }

                    ClayActionButton(
                        text = "Save My Look",
                        containerColor = ClaySage,
                        icon = Icons.Rounded.Save,
                        testTag = "save_avatar_style_button",
                        modifier = Modifier.fillMaxWidth(),
                        minHeight = 52.dp,
                        onClick = { onCustomizeMyProfile(selectedBadge, pickedPhotoUri) }
                    )
                }
            }
        }

        // 2. Account / Sign Out — Warm Vanilla-Cream 3D Matte Clay Card
        item {
            Box(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .claymorphic(
                        cornerRadius = 28.dp,
                        surfaceColor = ClayVanilla,
                        elevation = 14.dp,
                        shadowTint = ClayTealShadow,
                        ledgeDepth = 7.dp
                    )
                    .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 22.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ClayTextOnLight(
                        text = "Account & Switch User",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        textColor = ClayDeepTealInk,
                        depthDp = 1.4.dp
                    )
                    ClayTextOnLight(
                        text = "${familyUnit.displayNameFor(selfMember)} • ${familyUnit.callSignFor(selfMember)} (${familyUnit.familyName})",
                        style = MaterialTheme.typography.bodyMedium,
                        textColor = ClayCocoaInk,
                        depthDp = 0.8.dp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    ClayActionButton(
                        text = "Sign Out / Switch User",
                        containerColor = ClayCoral,
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        testTag = "settings_sign_out_button",
                        modifier = Modifier.fillMaxWidth(),
                        minHeight = 50.dp,
                        onClick = onSignOut
                    )
                }
            }
        }

        // 3. PIN / Biometric-Gated Vapi & Ummi's Grown-Up Corner
        if (!session.isParentalUnlocked) {
            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .claymorphic(
                            cornerRadius = 30.dp,
                            surfaceColor = ClayPeach,
                            elevation = 16.dp,
                            shadowTint = ClayTealShadow,
                            ledgeDepth = 8.dp
                        )
                        .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clayDisc3D(surfaceColor = ClayHoney, elevation = 8.dp, ledgeDepth = 3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Parental Lock",
                            tint = ClayTextCream,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    ClayTextOnLight(
                        text = if (familyUnit.isLegacyDefault()) "Vapi & Ummi's Grown-Up Corner" else "Parents' Grown-Up Corner",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        textColor = ClayDeepTealInk,
                        depthDp = 1.5.dp,
                        textAlign = TextAlign.Center
                    )
                    ClayTextOnLight(
                        text = "Unlock with Biometrics or Family PIN (default: 2468)",
                        style = MaterialTheme.typography.bodyMedium,
                        textColor = ClayCocoaInk,
                        depthDp = 0.8.dp,
                        textAlign = TextAlign.Center
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it.filter(Char::isDigit).take(6) },
                        label = { Text("Enter Family PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = clayLightFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("parent_pin_input")
                    )
                    ClayActionButton(
                        text = "Unlock Parent Controls",
                        containerColor = ClayAqua,
                        testTag = "parent_unlock_pin_button",
                        modifier = Modifier.fillMaxWidth(),
                        minHeight = 50.dp,
                        onClick = { onUnlockWithPin(pinInput) }
                    )
                    if (ParentalAuthManager.canUseBiometrics(context) && context is FragmentActivity) {
                        ClayActionButton(
                            text = "Use Fingerprint / Face",
                            containerColor = ClaySage,
                            icon = Icons.Rounded.Fingerprint,
                            testTag = "parent_biometric_button",
                            modifier = Modifier.fillMaxWidth(),
                            minHeight = 50.dp,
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
            // Comfort & Accessibility Controls
            item {
                Box(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .claymorphic(
                            cornerRadius = 28.dp,
                            surfaceColor = ClayPeach,
                            elevation = 16.dp,
                            shadowTint = ClayTealShadow,
                            ledgeDepth = 8.dp
                        )
                        .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 22.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ClayTextOnLight(
                            text = "Family Comfort & Controls",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            textColor = ClayDeepTealInk,
                            depthDp = 1.5.dp
                        )
                        val switchColors = SwitchDefaults.colors(
                            checkedThumbColor = ClayVanillaLight,
                            checkedTrackColor = ClaySage,
                            uncheckedThumbColor = ClayVanillaLight,
                            uncheckedTrackColor = ClayPeachDeep
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ClayTextOnLight(
                                text = "Quiet Hours (Gentle Chimes)",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                textColor = ClayCocoaInk,
                                modifier = Modifier.weight(1f),
                                depthDp = 0.9.dp
                            )
                            Switch(checked = session.quietHoursEnabled, onCheckedChange = onToggleQuietHours, colors = switchColors)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ClayTextOnLight(
                                text = "Reduced Motion",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                textColor = ClayCocoaInk,
                                modifier = Modifier.weight(1f),
                                depthDp = 0.9.dp
                            )
                            Switch(checked = session.reducedMotionEnabled, onCheckedChange = onToggleReducedMotion, colors = switchColors)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ClayTextOnLight(
                                text = "Twilight Clay Dark Mode",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                textColor = ClayCocoaInk,
                                modifier = Modifier.weight(1f),
                                depthDp = 0.9.dp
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
                                shape = RoundedCornerShape(20.dp),
                                colors = clayLightFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            ClayActionButton(
                                text = "Set",
                                containerColor = ClaySage,
                                testTag = "save_new_pin_button",
                                minHeight = 52.dp,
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
            }

            // Family Unit & Expiring Invite Code Management (Parent-only)
            item {
                Box(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .claymorphic(
                            cornerRadius = 28.dp,
                            surfaceColor = ClayVanilla,
                            elevation = 14.dp,
                            shadowTint = ClayTealShadow,
                            ledgeDepth = 7.dp
                        )
                        .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 20.dp)
                        .testTag("family_unit_settings_card")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ClayTextOnLight(
                            text = "${familyUnit.familyName} (${familyUnit.members.size}/5 + Moly)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            textColor = ClayDeepTealInk,
                            depthDp = 1.4.dp,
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
                                    .background(ClayPeach)
                                    .border(1.2.dp, ClayPeachDeep, RoundedCornerShape(16.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = if (copiedCodeBanner) "Copied: ${familyUnit.inviteCode}" else "Code: ${familyUnit.inviteCode}",
                                    color = ClayDeepTealInk,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            ClayCircleButton(
                                icon = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy invite code",
                                clayColor = ClayAqua,
                                iconTint = ClayTextCream,
                                size = 44.dp,
                                testTag = "copy_invite_code_button",
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(familyUnit.inviteCode))
                                    copiedCodeBanner = true
                                }
                            )
                            ClayCircleButton(
                                icon = Icons.Rounded.Refresh,
                                contentDescription = "Generate new invite code",
                                clayColor = ClayHoney,
                                iconTint = ClayTextCream,
                                size = 44.dp,
                                testTag = "rotate_invite_code_button",
                                onClick = {
                                    copiedCodeBanner = false
                                    onRotateInviteCode()
                                }
                            )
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
                                        .background(ClayVanillaLight)
                                        .border(1.dp, ClayPeachDeep, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "${m.displayName} • ${m.role.label}",
                                        color = ClayDeepTealInk,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (familyUnit.members.size < FamilyMemberId.MAX_FAMILY_HUMANS) {
                            ClayActionButton(
                                text = "+ Add Member",
                                containerColor = ClaySage,
                                icon = Icons.Rounded.PersonAdd,
                                testTag = "open_add_family_member_button",
                                modifier = Modifier.fillMaxWidth(),
                                minHeight = 46.dp,
                                onClick = { showAddMemberDialog = true }
                            )
                        }
                    }
                }
            }

            // Quick Phone Owner Switch (Parent-only)
            item {
                val currentOwner = session.deviceOwner ?: session.activeMember ?: FamilyMemberId.MITHUN
                Box(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .claymorphic(
                            cornerRadius = 28.dp,
                            surfaceColor = ClayVanilla,
                            elevation = 14.dp,
                            shadowTint = ClayTealShadow,
                            ledgeDepth = 7.dp
                        )
                        .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 22.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ClayTextOnLight(
                            text = "Quick Member Override",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            textColor = ClayDeepTealInk,
                            depthDp = 1.4.dp
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            familyUnit.activeSlots.forEach { member ->
                                val isAssigned = member == currentOwner
                                ClayActionButton(
                                    text = familyUnit.shortNameFor(member),
                                    containerColor = if (isAssigned) ClaySage else ClayAqua,
                                    testTag = "reassign_device_${member.name.lowercase()}",
                                    minHeight = 44.dp,
                                    onClick = { onReassignDeviceOwner(member) }
                                )
                            }
                        }
                    }
                }
            }

            // Parent-Only Classified Grown-Up Log
            item {
                Box(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .claymorphic(
                            cornerRadius = 28.dp,
                            surfaceColor = ClayPeach,
                            elevation = 14.dp,
                            shadowTint = ClayTealShadow,
                            ledgeDepth = 7.dp
                        )
                        .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 22.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ClayTextOnLight(
                            text = if (familyUnit.isLegacyDefault()) "Vapi & Ummi's Classified Log" else "Parents' Classified Log",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            textColor = ClayDeepTealInk,
                            depthDp = 1.5.dp
                        )
                        OutlinedTextField(
                            value = newLogTitle,
                            onValueChange = { newLogTitle = it },
                            label = { Text("Task / Note") },
                            shape = RoundedCornerShape(20.dp),
                            colors = clayLightFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newLogCost,
                            onValueChange = { newLogCost = it },
                            label = { Text("Expense Split / Verdict") },
                            shape = RoundedCornerShape(20.dp),
                            colors = clayLightFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        ClayActionButton(
                            text = "Add to Grown-Up Log",
                            containerColor = ClayAqua,
                            testTag = "add_parent_ledger_button",
                            modifier = Modifier.fillMaxWidth(),
                            minHeight = 50.dp,
                            onClick = {
                                if (newLogTitle.isNotBlank()) {
                                    onAddParentLog(
                                        newLogTitle.trim(),
                                        "Filed under Vapi & Ummi notes.",
                                        newLogCost.ifBlank { "50/50 split" }
                                    )
                                    newLogTitle = ""
                                    newLogCost = ""
                                }
                            }
                        )
                    }
                }
            }

            items(parentLogs, key = { it.id }) { log ->
                Box(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .claymorphic(
                            cornerRadius = 22.dp,
                            surfaceColor = ClayVanilla,
                            elevation = 8.dp,
                            shadowTint = ClayTealShadow,
                            ledgeDepth = 5.dp
                        )
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        ClayTextOnLight(
                            text = log.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            textColor = ClayDeepTealInk,
                            depthDp = 1.2.dp
                        )
                        ClayTextOnLight(
                            text = log.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            textColor = ClayCocoaInk,
                            depthDp = 0.8.dp
                        )
                        log.costEstimate?.let {
                            ClayTextOnLight(
                                text = it,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                textColor = ClayCoralDeep,
                                depthDp = 0.9.dp
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(18.dp)) }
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
