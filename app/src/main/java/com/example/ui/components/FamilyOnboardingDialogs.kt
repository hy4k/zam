package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.FamilyMemberDraft
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyRole
import com.example.data.model.FamilyUnit
import com.example.data.model.FamilyUnitValidationResult
import com.example.data.model.FamilyUnitValidator
import com.example.ui.FamilyOnboardingUiState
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
import com.example.ui.theme.ClayVanillaLight
import com.example.ui.theme.claymorphic

@Composable
private fun onboardingFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = ClayDeepTealInk,
    unfocusedTextColor = ClayDeepTealInk,
    focusedBorderColor = ClayAqua,
    unfocusedBorderColor = ClayPeachDeep,
    focusedLabelColor = ClayAquaDeep,
    unfocusedLabelColor = ClayMutedInk,
    cursorColor = ClayCoral,
    focusedContainerColor = ClayVanillaLight,
    unfocusedContainerColor = ClayVanillaLight.copy(alpha = 0.92f)
)

@Composable
private fun RoleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) ClayAqua else ClayVanillaLight)
            .border(1.dp, if (selected) ClayAquaDeep else ClayPeachDeep, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (selected) ClayTextCream else ClayDeepTealInk,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private data class EditableMemberState(
    val key: Int,
    var role: FamilyRole,
    var name: String,
    var callSign: String,
    var pin: String
)

/**
 * Dialog for creating a brand-new public Family Unit (1–2 parents: max 1 Father, 1 Mother; 0–3 kids; max 5 total + Holy Moly).
 */
@Composable
fun CreateFamilyUnitDialog(
    onboardingState: FamilyOnboardingUiState,
    onDismiss: () -> Unit,
    onCreateFamily: (familyName: String, drafts: List<FamilyMemberDraft>) -> Unit
) {
    var familyName by remember { mutableStateOf("") }
    var parent1Role by remember { mutableStateOf(FamilyRole.FATHER) }
    var parent1Name by remember { mutableStateOf("") }
    var parent1CallSign by remember { mutableStateOf("Dad") }
    var parent1Pin by remember { mutableStateOf("") }

    var includeParent2 by remember { mutableStateOf(false) }
    var parent2Name by remember { mutableStateOf("") }
    var parent2CallSign by remember { mutableStateOf("Mom") }
    var parent2Pin by remember { mutableStateOf("") }

    val parent2Role = if (parent1Role == FamilyRole.FATHER) FamilyRole.MOTHER else FamilyRole.FATHER
    val kids = remember { mutableStateListOf<EditableMemberState>() }
    var nextKidKey by remember { mutableStateOf(1) }
    var localError by remember { mutableStateOf<String?>(null) }

    val totalHumans = 1 + (if (includeParent2) 1 else 0) + kids.size
    val displayError = localError ?: onboardingState.errorMessage

    Dialog(
        onDismissRequest = { if (!onboardingState.isLoading) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .heightIn(max = 660.dp)
                .claymorphic(
                    cornerRadius = 28.dp,
                    surfaceColor = ClayPeach,
                    elevation = 20.dp,
                    shadowTint = ClayTealShadow,
                    ledgeDepth = 6.dp
                )
                .padding(16.dp)
                .testTag("create_family_unit_dialog"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = ClayAquaDeep, modifier = Modifier.size(22.dp))
                    ClayTextOnLight(
                        text = "New Family Unit",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        textColor = ClayDeepTealInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ClayVanillaLight)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$totalHumans/5 + Moly",
                        color = ClayAquaDeep,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
                IconButton(onClick = onDismiss, enabled = !onboardingState.isLoading, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ClayDeepTealInk)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = familyName,
                    onValueChange = { familyName = it.take(32); localError = null },
                    label = { Text("Family Name", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = onboardingFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("create_family_name_input")
                )

                // Parent 1 (Required)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(ClayVanillaLight.copy(alpha = 0.7f))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Parent 1", fontWeight = FontWeight.Black, color = ClayDeepTealInk, fontSize = 12.5.sp, maxLines = 1)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            RoleChip("Father", parent1Role == FamilyRole.FATHER) {
                                parent1Role = FamilyRole.FATHER
                                if (parent1CallSign == "Mom") parent1CallSign = "Dad"
                                if (parent2CallSign == "Dad") parent2CallSign = "Mom"
                            }
                            RoleChip("Mother", parent1Role == FamilyRole.MOTHER) {
                                parent1Role = FamilyRole.MOTHER
                                if (parent1CallSign == "Dad") parent1CallSign = "Mom"
                                if (parent2CallSign == "Mom") parent2CallSign = "Dad"
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = parent1Name,
                            onValueChange = { parent1Name = it.take(24); localError = null },
                            label = { Text("Name", maxLines = 1) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = onboardingFieldColors(),
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = parent1CallSign,
                            onValueChange = { parent1CallSign = it.take(16) },
                            label = { Text("Call Sign", maxLines = 1) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = onboardingFieldColors(),
                            modifier = Modifier.weight(0.9f)
                        )
                        OutlinedTextField(
                            value = parent1Pin,
                            onValueChange = { parent1Pin = it.filter(Char::isDigit).take(4); localError = null },
                            label = { Text("PIN", maxLines = 1) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            shape = RoundedCornerShape(14.dp),
                            colors = onboardingFieldColors(),
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                }

                // Parent 2 (Optional)
                if (includeParent2) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(ClayVanillaLight.copy(alpha = 0.7f))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Parent 2 • ${parent2Role.label}", fontWeight = FontWeight.Black, color = ClayDeepTealInk, fontSize = 12.5.sp, maxLines = 1)
                            IconButton(onClick = { includeParent2 = false }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove parent 2", tint = ClayCoralDeep, modifier = Modifier.size(18.dp))
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = parent2Name,
                                onValueChange = { parent2Name = it.take(24); localError = null },
                                label = { Text("Name", maxLines = 1) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = onboardingFieldColors(),
                                modifier = Modifier.weight(1.2f)
                            )
                            OutlinedTextField(
                                value = parent2CallSign,
                                onValueChange = { parent2CallSign = it.take(16) },
                                label = { Text("Call Sign", maxLines = 1) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = onboardingFieldColors(),
                                modifier = Modifier.weight(0.9f)
                            )
                            OutlinedTextField(
                                value = parent2Pin,
                                onValueChange = { parent2Pin = it.filter(Char::isDigit).take(4); localError = null },
                                label = { Text("PIN", maxLines = 1) },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                shape = RoundedCornerShape(14.dp),
                                colors = onboardingFieldColors(),
                                modifier = Modifier.weight(0.8f)
                            )
                        }
                    }
                }

                // Dynamic Kids (0–3)
                kids.forEachIndexed { idx, kid ->
                    var kName by remember(kid.key) { mutableStateOf(kid.name) }
                    var kCall by remember(kid.key) { mutableStateOf(kid.callSign) }
                    var kPin by remember(kid.key) { mutableStateOf(kid.pin) }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(ClayVanillaLight.copy(alpha = 0.7f))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Kid ${idx + 1}", fontWeight = FontWeight.Black, color = ClayDeepTealInk, fontSize = 12.5.sp, maxLines = 1)
                            IconButton(
                                onClick = { kids.removeAll { it.key == kid.key } },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove kid", tint = ClayCoralDeep, modifier = Modifier.size(18.dp))
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = kName,
                                onValueChange = { kName = it.take(24); kid.name = kName; localError = null },
                                label = { Text("Name", maxLines = 1) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = onboardingFieldColors(),
                                modifier = Modifier.weight(1.2f)
                            )
                            OutlinedTextField(
                                value = kCall,
                                onValueChange = { kCall = it.take(16); kid.callSign = kCall },
                                label = { Text("Nickname", maxLines = 1) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = onboardingFieldColors(),
                                modifier = Modifier.weight(0.9f)
                            )
                            OutlinedTextField(
                                value = kPin,
                                onValueChange = { kPin = it.filter(Char::isDigit).take(4); kid.pin = kPin; localError = null },
                                label = { Text("PIN", maxLines = 1) },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                shape = RoundedCornerShape(14.dp),
                                colors = onboardingFieldColors(),
                                modifier = Modifier.weight(0.8f)
                            )
                        }
                    }
                }

                // Add buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!includeParent2 && totalHumans < FamilyMemberId.MAX_FAMILY_HUMANS) {
                        ClayActionButton(
                            text = "+ ${parent2Role.label}",
                            containerColor = ClayHoney,
                            testTag = "add_second_parent_button",
                            modifier = Modifier.weight(1f),
                            minHeight = 42.dp,
                            onClick = { includeParent2 = true }
                        )
                    }
                    if (kids.size < FamilyMemberId.MAX_KIDS && totalHumans < FamilyMemberId.MAX_FAMILY_HUMANS) {
                        ClayActionButton(
                            text = "+ Add Kid",
                            containerColor = ClayAqua,
                            testTag = "add_kid_draft_button",
                            modifier = Modifier.weight(1f),
                            minHeight = 42.dp,
                            onClick = {
                                kids.add(
                                    EditableMemberState(
                                        key = nextKidKey++,
                                        role = FamilyRole.KID,
                                        name = "",
                                        callSign = "Kid ${kids.size + 1}",
                                        pin = ""
                                    )
                                )
                            }
                        )
                    }
                }
            }

            if (!displayError.isNullOrBlank()) {
                Text(
                    text = displayError,
                    color = ClayCoralDeep,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (onboardingState.isLoading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(26.dp), color = ClayAquaDeep)
                }
            } else {
                ClayActionButton(
                    text = "Create Family",
                    containerColor = ClaySage,
                    icon = Icons.Rounded.Add,
                    testTag = "confirm_create_family_button",
                    modifier = Modifier.fillMaxWidth(),
                    minHeight = 50.dp,
                    onClick = {
                        val drafts = buildList {
                            add(FamilyMemberDraft(role = parent1Role, displayName = parent1Name, callSign = parent1CallSign, pin = parent1Pin))
                            if (includeParent2) {
                                add(FamilyMemberDraft(role = parent2Role, displayName = parent2Name, callSign = parent2CallSign, pin = parent2Pin))
                            }
                            kids.forEach { k ->
                                add(FamilyMemberDraft(role = FamilyRole.KID, displayName = k.name, callSign = k.callSign, pin = k.pin))
                            }
                        }
                        when (val res = FamilyUnitValidator.validateRoster(familyName, drafts)) {
                            is FamilyUnitValidationResult.Invalid -> localError = res.message
                            FamilyUnitValidationResult.Valid -> {
                                localError = null
                                onCreateFamily(familyName.trim(), drafts)
                            }
                        }
                    }
                )
            }
        }
    }
}

/**
 * Dialog for joining an existing Family Unit via its 6-char invite code (either as an existing member with PIN or claiming an open slot).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JoinFamilyByCodeDialog(
    onboardingState: FamilyOnboardingUiState,
    onDismiss: () -> Unit,
    onLookupCode: (String) -> Unit,
    onJoinSlot: (FamilyUnit, FamilyMemberId, String, FamilyMemberDraft?) -> Unit
) {
    var codeInput by remember { mutableStateOf("") }
    var selectedExistingSlot by remember { mutableStateOf<FamilyMemberId?>(null) }
    var claimingOpenSlot by remember { mutableStateOf(false) }
    var claimRole by remember { mutableStateOf(FamilyRole.KID) }
    var claimName by remember { mutableStateOf("") }
    var claimCallSign by remember { mutableStateOf("") }
    var pinInput by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val lookedUp = onboardingState.lookedUpFamily
    val displayError = localError ?: onboardingState.errorMessage

    Dialog(
        onDismissRequest = { if (!onboardingState.isLoading) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .claymorphic(
                    cornerRadius = 28.dp,
                    surfaceColor = ClayPeach,
                    elevation = 20.dp,
                    shadowTint = ClayTealShadow,
                    ledgeDepth = 6.dp
                )
                .padding(16.dp)
                .testTag("join_family_code_dialog"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Key, contentDescription = null, tint = ClayAquaDeep, modifier = Modifier.size(20.dp))
                    ClayTextOnLight(
                        text = "Join With Code",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        textColor = ClayDeepTealInk,
                        maxLines = 1
                    )
                }
                IconButton(onClick = onDismiss, enabled = !onboardingState.isLoading, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ClayDeepTealInk)
                }
            }

            if (lookedUp == null) {
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { codeInput = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(8); localError = null },
                    label = { Text("6-Char Invite Code", maxLines = 1) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    shape = RoundedCornerShape(16.dp),
                    colors = onboardingFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("join_family_code_input")
                )
                if (onboardingState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = ClayAquaDeep)
                    }
                } else {
                    ClayActionButton(
                        text = "Find Family",
                        containerColor = ClayAqua,
                        testTag = "lookup_invite_code_button",
                        modifier = Modifier.fillMaxWidth(),
                        minHeight = 48.dp,
                        onClick = { onLookupCode(codeInput) }
                    )
                }
            } else {
                Text(
                    text = "${lookedUp.familyName} • ${lookedUp.members.size}/5 + Moly",
                    fontWeight = FontWeight.Black,
                    color = ClayDeepTealInk,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    lookedUp.members.forEach { m ->
                        RoleChip(
                            label = "${m.displayName} • ${m.role.label}",
                            selected = !claimingOpenSlot && selectedExistingSlot == m.slot,
                            onClick = {
                                claimingOpenSlot = false
                                selectedExistingSlot = m.slot
                                localError = null
                            }
                        )
                    }
                    if (lookedUp.members.size < FamilyMemberId.MAX_FAMILY_HUMANS) {
                        RoleChip(
                            label = "+ Claim Slot",
                            selected = claimingOpenSlot,
                            onClick = {
                                claimingOpenSlot = true
                                selectedExistingSlot = null
                                claimRole = when {
                                    lookedUp.canAddKid -> FamilyRole.KID
                                    lookedUp.nextAvailableParentSlot(FamilyRole.FATHER) != null -> FamilyRole.FATHER
                                    else -> FamilyRole.MOTHER
                                }
                                localError = null
                            }
                        )
                    }
                }

                if (claimingOpenSlot) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (lookedUp.nextAvailableParentSlot(FamilyRole.FATHER) != null) {
                            RoleChip("Father", claimRole == FamilyRole.FATHER) { claimRole = FamilyRole.FATHER }
                        }
                        if (lookedUp.nextAvailableParentSlot(FamilyRole.MOTHER) != null) {
                            RoleChip("Mother", claimRole == FamilyRole.MOTHER) { claimRole = FamilyRole.MOTHER }
                        }
                        if (lookedUp.canAddKid) {
                            RoleChip("Kid", claimRole == FamilyRole.KID) { claimRole = FamilyRole.KID }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = claimName,
                            onValueChange = { claimName = it.take(24); localError = null },
                            label = { Text("Name", maxLines = 1) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = onboardingFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = claimCallSign,
                            onValueChange = { claimCallSign = it.take(16) },
                            label = { Text("Call Sign", maxLines = 1) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = onboardingFieldColors(),
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                }

                if (claimingOpenSlot || selectedExistingSlot != null) {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it.filter(Char::isDigit).take(4); localError = null },
                        label = { Text("4-Digit PIN", maxLines = 1) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(14.dp),
                        colors = onboardingFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    ClayActionButton(
                        text = if (claimingOpenSlot) "Join Family" else "Sign In",
                        containerColor = ClaySage,
                        testTag = "confirm_join_family_button",
                        modifier = Modifier.fillMaxWidth(),
                        minHeight = 48.dp,
                        onClick = {
                            if (pinInput.length != 4) {
                                localError = "Enter a 4-digit PIN"
                                return@ClayActionButton
                            }
                            if (claimingOpenSlot) {
                                val targetSlot = if (claimRole.isParent) {
                                    lookedUp.nextAvailableParentSlot(claimRole)
                                } else {
                                    lookedUp.nextAvailableKidSlot()
                                }
                                if (targetSlot == null) {
                                    localError = "No open slot for ${claimRole.label}"
                                    return@ClayActionButton
                                }
                                if (claimName.isBlank()) {
                                    localError = "Enter your name"
                                    return@ClayActionButton
                                }
                                onJoinSlot(
                                    lookedUp,
                                    targetSlot,
                                    pinInput,
                                    FamilyMemberDraft(
                                        slot = targetSlot,
                                        role = claimRole,
                                        displayName = claimName.trim(),
                                        callSign = claimCallSign.trim(),
                                        pin = pinInput
                                    )
                                )
                            } else {
                                onJoinSlot(lookedUp, selectedExistingSlot!!, pinInput, null)
                            }
                        }
                    )
                }
            }

            if (!displayError.isNullOrBlank()) {
                Text(
                    text = displayError,
                    color = ClayCoralDeep,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Dialog for parents inside Settings to add an open Parent or Kid slot up to the 5-human cap.
 */
@Composable
fun AddFamilyMemberDialog(
    familyUnit: FamilyUnit,
    onDismiss: () -> Unit,
    onSaveMember: (FamilyMemberDraft) -> Unit
) {
    val availableRoles = remember(familyUnit) {
        buildList {
            if (familyUnit.nextAvailableParentSlot(FamilyRole.FATHER) != null) add(FamilyRole.FATHER)
            if (familyUnit.nextAvailableParentSlot(FamilyRole.MOTHER) != null) add(FamilyRole.MOTHER)
            if (familyUnit.canAddKid) add(FamilyRole.KID)
        }
    }
    var selectedRole by remember(availableRoles) { mutableStateOf(availableRoles.firstOrNull() ?: FamilyRole.KID) }
    var name by remember { mutableStateOf("") }
    var callSign by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .claymorphic(
                    cornerRadius = 28.dp,
                    surfaceColor = ClayPeach,
                    elevation = 20.dp,
                    shadowTint = ClayTealShadow,
                    ledgeDepth = 6.dp
                )
                .padding(16.dp)
                .testTag("add_family_member_dialog"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ClayTextOnLight(
                    text = "Add Member (${familyUnit.members.size}/5)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    textColor = ClayDeepTealInk,
                    maxLines = 1
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ClayDeepTealInk)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                availableRoles.forEach { role ->
                    RoleChip(role.label, selectedRole == role) { selectedRole = role }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(24); error = null },
                label = { Text("Name", maxLines = 1) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = onboardingFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = callSign,
                    onValueChange = { callSign = it.take(16) },
                    label = { Text("Call Sign", maxLines = 1) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = onboardingFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { pin = it.filter(Char::isDigit).take(4); error = null },
                    label = { Text("4-Digit PIN", maxLines = 1) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(14.dp),
                    colors = onboardingFieldColors(),
                    modifier = Modifier.weight(1f)
                )
            }

            if (!error.isNullOrBlank()) {
                Text(error!!, color = ClayCoralDeep, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            }

            Spacer(modifier = Modifier.height(2.dp))
            ClayActionButton(
                text = "Add Member",
                containerColor = ClaySage,
                icon = Icons.Rounded.Add,
                testTag = "confirm_add_member_button",
                modifier = Modifier.fillMaxWidth(),
                minHeight = 48.dp,
                onClick = {
                    val slot = if (selectedRole.isParent) {
                        familyUnit.nextAvailableParentSlot(selectedRole)
                    } else {
                        familyUnit.nextAvailableKidSlot()
                    }
                    when {
                        slot == null -> error = "No open slot left"
                        name.isBlank() -> error = "Enter a name"
                        pin.length != 4 -> error = "Enter a 4-digit PIN"
                        else -> onSaveMember(
                            FamilyMemberDraft(
                                slot = slot,
                                role = selectedRole,
                                displayName = name.trim(),
                                callSign = callSign.trim().ifBlank { selectedRole.label },
                                pin = pin
                            )
                        )
                    }
                }
            )
        }
    }
}
