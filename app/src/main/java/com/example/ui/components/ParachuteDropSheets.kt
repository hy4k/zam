package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.CaptainAdamMissionPresets
import com.example.data.model.DoodleStrokeData
import com.example.data.model.HolyMolyIslandState
import com.example.data.model.IslandSoundEffect
import com.example.data.model.IslandToyType
import com.example.data.model.ParachuteDropItem
import com.example.data.model.ParachuteDropKind
import com.example.ui.theme.ClayAqua
import com.example.ui.theme.ClayAquaDeep
import com.example.ui.theme.ClayCoral
import com.example.ui.theme.ClayDeepTealInk
import com.example.ui.theme.ClayHoney
import com.example.ui.theme.ClayHoneyDeep
import com.example.ui.theme.ClayMutedInk
import com.example.ui.theme.ClayPeach
import com.example.ui.theme.ClaySage
import com.example.ui.theme.ClaySageDeep
import com.example.ui.theme.ClayTextCream
import com.example.ui.theme.ClayVanillaLight
import com.example.ui.theme.claymorphic

private val NeonInkPalette: List<Long> = listOf(
    0xFF00F0FF, // Electric Cyan
    0xFF39FF14, // Fluorescent Lime
    0xFFFFBE0B, // Solar Amber
    0xFFFF007F, // Neon Magenta
    0xFFFFFFFF  // Starlight White
)

/**
 * Create & air-drop a Neon Doodle, Photo Peek, Captain Adam Mini-Mission, or Sound Surprise!
 */
@Composable
fun SendParachuteDropDialog(
    isSending: Boolean,
    onDismiss: () -> Unit,
    onPreviewSound: (IslandSoundEffect) -> Unit,
    onLaunchDrop: (
        kind: ParachuteDropKind,
        title: String,
        message: String,
        doodleStrokes: List<DoodleStrokeData>,
        localPhotoUri: String?,
        soundEffect: IslandSoundEffect
    ) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var selectedKind by remember { mutableStateOf(ParachuteDropKind.DOODLE) }
    var titleText by remember { mutableStateOf("") }
    var messageText by remember { mutableStateOf("") }
    var selectedSound by remember { mutableStateOf(IslandSoundEffect.ROCKET_BLAST) }
    var pickedPhotoUri by remember { mutableStateOf<String?>(null) }

    // Neon Doodle state
    var selectedInkHex by remember { mutableLongStateOf(NeonInkPalette.first()) }
    val strokes = remember { mutableStateListOf<DoodleStrokeData>() }
    var activeStrokePoints by remember { mutableStateOf<List<Float>>(emptyList()) }

    // Zero-permission Android Photo Picker (strictly Google Play compliant!)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedPhotoUri = uri.toString()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 650.dp)
                .claymorphic(
                    cornerRadius = 28.dp,
                    surfaceColor = ClayVanillaLight,
                    elevation = 16.dp,
                    ledgeDepth = 5.dp
                )
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
                .testTag("send_parachute_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FlightTakeoff,
                        contentDescription = null,
                        tint = ClayHoneyDeep,
                        modifier = Modifier.size(26.dp)
                    )
                    ClayTextOnLight(
                        text = "Air-Drop a Surprise!",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        textColor = ClayDeepTealInk
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(40.dp).testTag("close_send_parachute_dialog")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close air drop creator", tint = ClayDeepTealInk)
                }
            }

            // 4 Kind Selector Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ParachuteDropKind.entries.forEach { kind ->
                    val active = selectedKind == kind
                    val icon = when (kind) {
                        ParachuteDropKind.DOODLE -> Icons.Rounded.Brush
                        ParachuteDropKind.PHOTO_PEEK -> Icons.Rounded.PhotoCamera
                        ParachuteDropKind.MINI_MISSION -> Icons.Rounded.Flag
                        ParachuteDropKind.SOUND_SURPRISE -> Icons.Rounded.MusicNote
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .claymorphic(
                                cornerRadius = 16.dp,
                                surfaceColor = if (active) ClayAqua else ClayPeach,
                                elevation = if (active) 7.dp else 3.dp,
                                ledgeDepth = if (active) 3.dp else 1.5.dp
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedKind = kind
                            }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("drop_kind_${kind.name.lowercase()}")
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = kind.label,
                            tint = if (active) ClayTextCream else ClayDeepTealInk,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = kind.label.substringBefore(" "),
                            color = if (active) ClayTextCream else ClayDeepTealInk,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
            }

            // Tab-Specific Interactive Creator
            when (selectedKind) {
                ParachuteDropKind.DOODLE -> {
                    // Neon Ink Color Bar + Undo/Clear
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NeonInkPalette.forEach { hex ->
                                val chosen = selectedInkHex == hex
                                Box(
                                    modifier = Modifier
                                        .size(if (chosen) 32.dp else 26.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(
                                            width = if (chosen) 3.dp else 1.5.dp,
                                            color = if (chosen) ClayDeepTealInk else Color.White,
                                            shape = CircleShape
                                        )
                                        .clickable { selectedInkHex = hex }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Rounded.Undo, contentDescription = "Undo stroke", tint = ClayDeepTealInk)
                            }
                            IconButton(
                                onClick = { strokes.clear() },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear doodle", tint = ClayCoral)
                            }
                        }
                    }

                    // Midnight Glow-In-The-Dark Finger Drawing Pad
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MagicObsidian)
                            .border(2.dp, MagicLagoonBright.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                            .testTag("neon_doodle_pad")
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(selectedInkHex) {
                                    detectDragGestures(
                                        onDragStart = { start ->
                                            val nx = (start.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                            val ny = (start.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                            activeStrokePoints = listOf(nx, ny)
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            val nx = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                            val ny = (change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                            if (activeStrokePoints.size < 140) {
                                                activeStrokePoints = activeStrokePoints + listOf(nx, ny)
                                            }
                                        },
                                        onDragEnd = {
                                            if (activeStrokePoints.size >= 4) {
                                                strokes.add(DoodleStrokeData(selectedInkHex, activeStrokePoints))
                                            }
                                            activeStrokePoints = emptyList()
                                        },
                                        onDragCancel = { activeStrokePoints = emptyList() }
                                    )
                                }
                        ) {
                            drawNeonDoodleStrokes(strokes)
                            if (activeStrokePoints.size >= 4) {
                                drawNeonDoodleStrokes(listOf(DoodleStrokeData(selectedInkHex, activeStrokePoints)))
                            }
                        }
                        if (strokes.isEmpty() && activeStrokePoints.isEmpty()) {
                            Text(
                                text = "Draw glowing neon art with your finger!",
                                color = Color.White.copy(alpha = 0.55f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { if (it.length <= 70) messageText = it },
                        label = { Text("Secret note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ClayAquaDeep,
                            unfocusedBorderColor = ClayMutedInk.copy(alpha = 0.4f)
                        )
                    )
                }

                ParachuteDropKind.PHOTO_PEEK -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(195.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(ClayPeach)
                            .border(2.dp, ClayHoney, RoundedCornerShape(20.dp))
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("pick_island_photo_button")
                    ) {
                        if (pickedPhotoUri != null) {
                            AsyncImage(
                                model = pickedPhotoUri,
                                contentDescription = "Selected photo for parachute drop",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoCamera,
                                    contentDescription = "Choose photo",
                                    tint = ClayHoneyDeep,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = "Tap to pick a fun photo!",
                                    color = ClayDeepTealInk,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { if (it.length <= 80) messageText = it },
                        label = { Text("Photo caption for the family") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                ParachuteDropKind.MINI_MISSION -> {
                    Text(
                        text = "Pick a fun 1-tap Mission (+50 ⭐ reward!):",
                        color = ClayDeepTealInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(CaptainAdamMissionPresets) { (presetTitle, presetDesc) ->
                            val isSelected = titleText == presetTitle
                            Box(
                                modifier = Modifier
                                    .claymorphic(
                                        cornerRadius = 14.dp,
                                        surfaceColor = if (isSelected) ClayHoney else ClayPeach,
                                        elevation = 4.dp,
                                        ledgeDepth = 2.dp
                                    )
                                    .clickable {
                                        titleText = presetTitle
                                        messageText = presetDesc
                                    }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = presetTitle,
                                    color = if (isSelected) ClayTextCream else ClayDeepTealInk,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = titleText,
                        onValueChange = { if (it.length <= 42) titleText = it },
                        label = { Text("Mission name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { if (it.length <= 120) messageText = it },
                        label = { Text("What should they do?") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                ParachuteDropKind.SOUND_SURPRISE -> {
                    Text(
                        text = "Choose a playful sound chime:",
                        color = ClayDeepTealInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        IslandSoundEffect.entries.forEach { effect ->
                            val active = selectedSound == effect
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .claymorphic(
                                        cornerRadius = 15.dp,
                                        surfaceColor = if (active) ClaySage else ClayPeach,
                                        elevation = 4.dp,
                                        ledgeDepth = 2.dp
                                    )
                                    .clickable {
                                        selectedSound = effect
                                        onPreviewSound(effect)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VolumeUp,
                                        contentDescription = null,
                                        tint = if (active) ClayTextCream else ClayDeepTealInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = effect.label,
                                            color = if (active) ClayTextCream else ClayDeepTealInk,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = effect.tagline,
                                            color = if (active) ClayTextCream.copy(alpha = 0.85f) else ClayMutedInk,
                                            fontSize = 10.5.sp
                                        )
                                    }
                                }
                                Text(
                                    text = "PLAY",
                                    color = if (active) ClayTextCream else ClaySageDeep,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { if (it.length <= 90) messageText = it },
                        label = { Text("Secret message inside crate") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Primary Launch Button
            val canLaunch = when (selectedKind) {
                ParachuteDropKind.DOODLE -> strokes.isNotEmpty() || messageText.isNotBlank()
                ParachuteDropKind.PHOTO_PEEK -> pickedPhotoUri != null
                ParachuteDropKind.MINI_MISSION -> titleText.isNotBlank() || messageText.isNotBlank()
                ParachuteDropKind.SOUND_SURPRISE -> true
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .claymorphic(
                        cornerRadius = 20.dp,
                        surfaceColor = if (canLaunch && !isSending) ClayHoney else ClayPeach,
                        elevation = if (canLaunch) 9.dp else 3.dp,
                        ledgeDepth = if (canLaunch) 4.dp else 1.5.dp
                    )
                    .clickable(enabled = canLaunch && !isSending) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLaunchDrop(
                            selectedKind,
                            titleText,
                            messageText,
                            strokes.toList(),
                            pickedPhotoUri,
                            selectedSound
                        )
                    }
                    .testTag("launch_parachute_submit")
            ) {
                if (isSending) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = ClayTextCream, strokeWidth = 3.dp)
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FlightTakeoff,
                            contentDescription = null,
                            tint = if (canLaunch) ClayTextCream else ClayMutedInk,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "LAUNCH PARACHUTE DROP!",
                            color = if (canLaunch) ClayTextCream else ClayMutedInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * Celebratory reveal modal when a player opens a floating Parachute Crate!
 */
@Composable
fun ParachuteCrateRevealDialog(
    drop: ParachuteDropItem,
    onDismiss: () -> Unit,
    onPlaySound: (IslandSoundEffect) -> Unit,
    onCompleteMission: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .claymorphic(
                    cornerRadius = 28.dp,
                    surfaceColor = ClayVanillaLight,
                    elevation = 16.dp,
                    ledgeDepth = 5.dp
                )
                .padding(18.dp)
                .testTag("parachute_reveal_dialog")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ClayHoneyDeep, modifier = Modifier.size(22.dp))
                    Text(
                        text = "From ${drop.sender.displayName.substringBefore(" ")}!",
                        color = ClayHoneyDeep,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close crate", tint = ClayDeepTealInk)
                }
            }

            ClayTextOnLight(
                text = drop.title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                textColor = ClayDeepTealInk,
                textAlign = TextAlign.Center
            )

            // Main Surprise Content
            when (drop.kind) {
                ParachuteDropKind.DOODLE -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MagicObsidian)
                            .border(2.dp, Color(0xFF00F0FF).copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawNeonDoodleStrokes(drop.doodleStrokes)
                        }
                    }
                }
                ParachuteDropKind.PHOTO_PEEK -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(ClayPeach)
                            .border(2.dp, ClayHoney, RoundedCornerShape(20.dp))
                    ) {
                        if (!drop.photoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = drop.photoUrl,
                                contentDescription = "Surprise family photo drop",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoCamera,
                                    contentDescription = null,
                                    tint = ClayHoneyDeep,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "Photo is still syncing…",
                                    color = ClayDeepTealInk,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
                ParachuteDropKind.MINI_MISSION -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .claymorphic(
                                cornerRadius = 20.dp,
                                surfaceColor = ClayPeach,
                                elevation = 5.dp,
                                ledgeDepth = 2.dp
                            )
                            .padding(18.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Flag, contentDescription = null, tint = ClayHoneyDeep, modifier = Modifier.size(40.dp))
                            Text(
                                text = drop.message.ifBlank { drop.title },
                                color = ClayDeepTealInk,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                ParachuteDropKind.SOUND_SURPRISE -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .claymorphic(
                                cornerRadius = 20.dp,
                                surfaceColor = ClayAqua,
                                elevation = 8.dp,
                                ledgeDepth = 3.dp
                            )
                            .clickable { onPlaySound(drop.soundEffect) }
                            .padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = "Replay sound", tint = ClayTextCream, modifier = Modifier.size(34.dp))
                            Column {
                                Text(
                                    text = drop.soundEffect.label,
                                    color = ClayTextCream,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "Tap to play sound again!",
                                    color = ClayTextCream.copy(alpha = 0.88f),
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }
                }
            }

            if (drop.message.isNotBlank() && drop.kind != ParachuteDropKind.MINI_MISSION) {
                Text(
                    text = "\"${drop.message}\"",
                    color = ClayDeepTealInk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }

            // Mission Complete CTA or Awesome Close Button
            if (drop.kind == ParachuteDropKind.MINI_MISSION && !drop.isMissionCompleted) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .claymorphic(
                            cornerRadius = 20.dp,
                            surfaceColor = ClaySage,
                            elevation = 9.dp,
                            ledgeDepth = 4.dp
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCompleteMission(drop.id)
                            onDismiss()
                        }
                        .testTag("complete_mission_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ClayTextCream, modifier = Modifier.size(22.dp))
                        Text(
                            text = "MISSION DONE! CLAIM +${drop.starReward} ⭐",
                            color = ClayTextCream,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .claymorphic(
                            cornerRadius = 18.dp,
                            surfaceColor = ClayHoney,
                            elevation = 7.dp,
                            ledgeDepth = 3.dp
                        )
                        .clickable(onClick = onDismiss)
                ) {
                    Text(
                        text = if (drop.isMissionCompleted) "MISSION COMPLETED! ⭐" else "AWESOME!",
                        color = ClayTextCream,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

/**
 * Shared Island Toy Chest & Recent Parachute Drops Vault!
 */
@Composable
fun IslandToyChestDialog(
    islandState: HolyMolyIslandState,
    onDismiss: () -> Unit,
    onUnlockToy: (IslandToyType) -> Unit,
    onTriggerToy: (IslandToyType) -> Unit,
    onReopenDrop: (ParachuteDropItem) -> Unit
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
                        text = "Island Toy Chest",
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
                    IconButton(onClick = onDismiss, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close toy chest", tint = ClayDeepTealInk)
                    }
                }
            }

            Text(
                text = "Unlock interactive toys together — they appear live on everyone's island!",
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
                                .height(42.dp)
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

                // Recent Parachute Drops Vault so family can re-open doodles & photos anytime!
                if (islandState.drops.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Recent Island Drops (${islandState.drops.size})",
                            color = ClayDeepTealInk,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                    }
                    items(islandState.drops.take(6)) { drop ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .claymorphic(
                                    cornerRadius = 15.dp,
                                    surfaceColor = ClayPeach,
                                    elevation = 4.dp,
                                    ledgeDepth = 2.dp
                                )
                                .clickable {
                                    onDismiss()
                                    onReopenDrop(drop)
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = drop.title,
                                    color = ClayDeepTealInk,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${drop.kind.label} • from ${drop.sender.displayName.substringBefore(" ")}",
                                    color = ClayMutedInk,
                                    fontSize = 11.sp
                                )
                            }
                            Text(
                                text = if (!drop.isOpened) "NEW!" else "VIEW",
                                color = if (!drop.isOpened) ClayHoneyDeep else ClayAquaDeep,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawNeonDoodleStrokes(
    strokes: List<DoodleStrokeData>
) {
    strokes.forEach { stroke ->
        val pts = stroke.points
        if (pts.size < 4) return@forEach
        val path = Path().apply {
            moveTo(pts[0] * size.width, pts[1] * size.height)
            var i = 2
            while (i + 1 < pts.size) {
                lineTo(pts[i] * size.width, pts[i + 1] * size.height)
                i += 2
            }
        }
        val neonColor = Color(stroke.colorHex)
        // Outer neon bloom glow
        drawPath(
            path = path,
            color = neonColor.copy(alpha = 0.32f),
            style = Stroke(width = 18f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Crisp bright core line
        drawPath(
            path = path,
            color = neonColor,
            style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
