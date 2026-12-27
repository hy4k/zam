package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.Coil
import coil.ImageLoader
import com.example.data.model.FamilyMemberId
import com.example.data.model.VoiceLanguage
import com.example.security.configureAppCheck
import com.example.ui.KinNestViewModel
import com.example.ui.screens.HolyMolyBuddyScreen
import com.example.ui.theme.KinNestAccessibilityConfig
import com.example.ui.theme.KinNestTheme

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check before UI, ViewModels, or Firebase AI calls
        configureAppCheck(this, intent)
        Coil.setImageLoader {
            ImageLoader.Builder(applicationContext)
                .allowHardware(false)
                .build()
        }
        enableEdgeToEdge()

        setContent {
            val viewModel: KinNestViewModel = viewModel()
            HolyMolyAppRoot(viewModel = viewModel)
        }
    }
}

@Composable
private fun HolyMolyAppRoot(
    viewModel: KinNestViewModel
) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val holyMolyMemory by viewModel.holyMolyMemory.collectAsStateWithLifecycle()
    val holyMolyLiveUiState by viewModel.holyMolyLiveUiState.collectAsStateWithLifecycle()

    val darkTheme = session.darkModeOverride ?: isSystemInDarkTheme()
    val a11yConfig = KinNestAccessibilityConfig(
        reducedMotion = session.reducedMotionEnabled,
        quietHoursActive = session.quietHoursEnabled,
        malayalamVoiceEnabled = session.voiceLanguage == VoiceLanguage.MALAYALAM
    )
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiFeedback.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    KinNestTheme(
        darkTheme = darkTheme,
        accessibilityConfig = a11yConfig
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { _ ->
            HolyMolyBuddyScreen(
                selfMember = session.deviceOwner ?: session.activeMember ?: FamilyMemberId.ZAYN,
                memoryState = holyMolyMemory,
                liveUiState = holyMolyLiveUiState,
                isDarkTheme = darkTheme,
                onToggleTheme = { viewModel.setDarkModeOverride(!darkTheme) },
                onStartVoice = { withVideo -> viewModel.startHolyMolyVoiceSession(withVideo = withVideo) },
                onStopVoice = viewModel::stopHolyMolyVoiceSession,
                onSendCameraFrame = viewModel::sendHolyMolyCameraFrame,
                onSetCameraStreaming = viewModel::setHolyMolyCameraStreaming,
                onToggleMicMute = viewModel::toggleHolyMolyMicMute,
                onToggleSpeakerphone = viewModel::toggleHolyMolySpeakerphone,
                onSelectVoice = viewModel::selectHolyMolyVoice,
                onSendText = viewModel::sendHolyMolyTextMessage,
                onAddManualMemory = { fact -> viewModel.addManualHolyMolyMemory("FAMILY", fact) },
                onDeleteMemoryFact = viewModel::deleteHolyMolyMemoryFact,
                onClearError = viewModel::clearHolyMolyLiveError,
                onClearMemoryBanner = viewModel::clearHolyMolySavedMemoryBanner
            )
        }
    }
}
