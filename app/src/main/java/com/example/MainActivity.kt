package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import coil.Coil
import coil.ImageLoader
import com.example.data.model.CallPhase
import com.example.data.model.FamilyMemberId
import com.example.data.model.HolyMolyVoiceStatus
import com.example.data.model.PlayTabGame
import com.example.data.model.SkyCatchLivePhase
import com.example.data.model.VideoArGameMode
import com.example.data.model.VoiceLanguage
import com.example.security.configureAppCheck
import com.example.telecom.FamilyTelecomManager
import com.example.ui.KinNestRoute
import com.example.ui.KinNestViewModel
import com.example.ui.WorkspaceTab
import com.example.ui.game.SnapRopeTurnPhase
import com.example.ui.components.HolyMolyCompanionRibbon
import com.example.ui.components.KinNestAmbientCanvas
import com.example.ui.components.KinNestNavigationRail
import com.example.ui.components.KinNestToyBottomDock
import com.example.ui.components.OfflineAndQuietStatusBanners
import com.example.ui.screens.ActiveVideoCallScreen
import com.example.ui.screens.AvatarLoginScreen
import com.example.ui.screens.FamilyMemoryJarScreen
import com.example.ui.screens.FamilyPlayHubScreen
import com.example.ui.screens.HolyMolyBuddyScreen
import com.example.ui.screens.HomeTreehouseScreen
import com.example.ui.screens.IncomingCallOverlayScreen
import com.example.ui.screens.ParentalSettingsScreen
import com.example.ui.screens.PlayChestScreen
import com.example.ui.screens.ShowAndDiscoverScreen
import com.example.ui.screens.TreasureTrailScreen
import com.example.ui.screens.VideoArSoloArenaScreen
import com.example.ui.theme.KinNestAccessibilityConfig
import com.example.ui.theme.KinNestTheme

class MainActivity : FragmentActivity() {

    private var pendingWidgetAction by mutableStateOf<String?>(null)
    private var pendingIncomingCaller by mutableStateOf<String?>(null)
    private var pendingIncomingThreeWay by mutableStateOf(false)
    private var pendingIncomingVideoEnabled by mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // STEP 1: Configure Firebase App Check with launch intent before UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)
        // Lazily initialize software-compatible Coil ImageLoader off the onCreate critical path
        Coil.setImageLoader {
            ImageLoader.Builder(applicationContext)
                .allowHardware(false)
                .build()
        }
        enableEdgeToEdge()
        captureIntentExtras(intent)

        setContent {
            val viewModel: KinNestViewModel = viewModel()
            KinNestAppRoot(
                viewModel = viewModel,
                initialAction = pendingWidgetAction,
                initialCaller = pendingIncomingCaller,
                initialThreeWay = pendingIncomingThreeWay,
                initialVideoEnabled = pendingIncomingVideoEnabled,
                onConsumeLaunchIntent = {
                    pendingWidgetAction = null
                    pendingIncomingCaller = null
                    intent?.removeExtra(FamilyTelecomManager.EXTRA_ACTION)
                    intent?.removeExtra(FamilyTelecomManager.EXTRA_CALLER_ID)
                    intent?.removeExtra(FamilyTelecomManager.EXTRA_THREE_WAY)
                    intent?.removeExtra(FamilyTelecomManager.EXTRA_VIDEO_ENABLED)
                }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureIntentExtras(intent)
    }

    private fun captureIntentExtras(intent: Intent?) {
        val action = intent?.getStringExtra(FamilyTelecomManager.EXTRA_ACTION) ?: return
        pendingWidgetAction = action
        pendingIncomingCaller = intent.getStringExtra(FamilyTelecomManager.EXTRA_CALLER_ID)
        pendingIncomingThreeWay = intent.getBooleanExtra(FamilyTelecomManager.EXTRA_THREE_WAY, false)
        pendingIncomingVideoEnabled = intent.getBooleanExtra(FamilyTelecomManager.EXTRA_VIDEO_ENABLED, true)
    }
}

@Composable
private fun KinNestAppRoot(
    viewModel: KinNestViewModel,
    initialAction: String?,
    initialCaller: String?,
    initialThreeWay: Boolean,
    initialVideoEnabled: Boolean,
    onConsumeLaunchIntent: () -> Unit
) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val familyUnit by viewModel.familyUnit.collectAsStateWithLifecycle()
    val familyOnboardingState by viewModel.familyOnboardingState.collectAsStateWithLifecycle()
    val loginUiState by viewModel.loginUiState.collectAsStateWithLifecycle()
    val callState by viewModel.callState.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val allMessages by viewModel.allMessages.collectAsStateWithLifecycle()
    val allActivities by viewModel.allActivities.collectAsStateWithLifecycle()
    val syncState by viewModel.offlineSyncState.collectAsStateWithLifecycle()
    val strokes by viewModel.drawingStrokes.collectAsStateWithLifecycle()
    val doodleStamps by viewModel.doodleStamps.collectAsStateWithLifecycle()
    val videoArGameState by viewModel.videoArGameState.collectAsStateWithLifecycle()
    val isWalkieRecording by viewModel.isWalkieRecording.collectAsStateWithLifecycle()
    val memberPresence by viewModel.memberPresence.collectAsStateWithLifecycle()
    val playHubState by viewModel.playHubState.collectAsStateWithLifecycle()
    val xoxoState by viewModel.xoxoState.collectAsStateWithLifecycle()
    val snapRopeState by viewModel.snapRopeState.collectAsStateWithLifecycle()
    val remoteSnapRopeAim by viewModel.remoteSnapRopeAim.collectAsStateWithLifecycle()
    val skyCatchState by viewModel.skyCatchState.collectAsStateWithLifecycle()
    val skyCatchRemoteRockets by viewModel.skyCatchRemoteRockets.collectAsStateWithLifecycle()
    val islandState by viewModel.islandState.collectAsStateWithLifecycle()
    val treasureTrailState by viewModel.treasureTrailState.collectAsStateWithLifecycle()
    val showDiscoverState by viewModel.showDiscoverState.collectAsStateWithLifecycle()
    val holyMolyMemory by viewModel.holyMolyMemory.collectAsStateWithLifecycle()
    val holyMolyLiveUiState by viewModel.holyMolyLiveUiState.collectAsStateWithLifecycle()
    val adamEnglishState by viewModel.adamEnglishState.collectAsStateWithLifecycle()
    val holyMolyInCallVision by viewModel.holyMolyInCallVision.collectAsStateWithLifecycle()
    val isHolyMolyInPlayGames by viewModel.isHolyMolyInPlayGames.collectAsStateWithLifecycle()
    val latestIslandFirework by viewModel.latestIslandFirework.collectAsStateWithLifecycle()
    val isLiveStreamActive by viewModel.isLiveStreamActive.collectAsStateWithLifecycle()
    val videoTracksByMember by viewModel.videoTracksByMember.collectAsStateWithLifecycle()
    val connectedLiveMembers by viewModel.connectedLiveMembers.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.onAppForegrounded()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        viewModel.onAppBackgrounded()
    }

    val darkTheme = session.darkModeOverride ?: isSystemInDarkTheme()
    val a11yConfig = KinNestAccessibilityConfig(
        reducedMotion = session.reducedMotionEnabled,
        quietHoursActive = session.quietHoursEnabled,
        malayalamVoiceEnabled = session.voiceLanguage == VoiceLanguage.MALAYALAM
    )

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiFeedback.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Handle Glance Widget or Full-Screen Incoming Call Intent launches
    LaunchedEffect(initialAction) {
        when (initialAction) {
            FamilyTelecomManager.ACTION_INCOMING_CALL -> {
                val caller = initialCaller?.let { raw ->
                    runCatching { FamilyMemberId.valueOf(raw) }.getOrNull()
                }
                if (caller != null && callState.phase is CallPhase.Idle) {
                    viewModel.simulateIncomingCall(caller, initialThreeWay, initialVideoEnabled)
                }
                onConsumeLaunchIntent()
            }
            FamilyTelecomManager.ACTION_QUICK_CALL -> {
                if (!session.isAuthenticated) viewModel.signInWithDeviceBoundAvatar(FamilyMemberId.ZAYN)
                viewModel.startFamilyCall(familyUnit.activeSlots)
                onConsumeLaunchIntent()
            }
            FamilyTelecomManager.ACTION_QUICK_HEARTBEAT -> {
                if (!session.isAuthenticated) viewModel.signInWithDeviceBoundAvatar(FamilyMemberId.ZAYN)
                viewModel.sendHeartbeatTrigger("I miss you!", false)
                onConsumeLaunchIntent()
            }
        }
    }

    // Keep Active Call & Incoming Call overlay synchronized with CallPhase priority
    LaunchedEffect(callState.phase) {
        val currentRoute = navController.currentDestination?.route ?: return@LaunchedEffect
        when (callState.phase) {
            is CallPhase.RingingIncoming -> {
                if (!currentRoute.contains("IncomingCall")) {
                    navController.navigate(KinNestRoute.IncomingCall) { launchSingleTop = true }
                }
            }
            is CallPhase.DialingOutgoing,
            is CallPhase.Active,
            is CallPhase.Reconnecting -> {
                if (!currentRoute.contains("ActiveCall")) {
                    // Pop any IncomingCall overlay cleanly before pushing ActiveCall
                    // without invoking typed popUpTo on a potentially absent destination.
                    while (navController.currentDestination?.route?.contains("IncomingCall") == true) {
                        if (!navController.popBackStack()) break
                    }
                    navController.navigate(KinNestRoute.ActiveCall) {
                        launchSingleTop = true
                    }
                }
            }
            is CallPhase.Idle,
            is CallPhase.Ended -> {
                // Pop all active call overlays cleanly without passing hashed route IDs
                // to popBackStack<T>() when that destination is not on the backstack.
                while (
                    navController.currentDestination?.route?.let {
                        it.contains("ActiveCall") || it.contains("IncomingCall")
                    } == true
                ) {
                    if (!navController.popBackStack()) break
                }
            }
        }
    }

    KinNestTheme(
        darkTheme = darkTheme,
        accessibilityConfig = a11yConfig
    ) {
        KinNestAmbientCanvas(darkTheme = darkTheme) {
            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
            ) { _ ->
                val initialStartDestination: KinNestRoute = remember {
                    if (session.deviceOwner != null) {
                        KinNestRoute.Workspace(0)
                    } else {
                        KinNestRoute.LoginPortal
                    }
                }
                val iosEase = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
                NavHost(
                    navController = navController,
                    startDestination = initialStartDestination,
                    enterTransition = {
                        if (a11yConfig.reducedMotion) {
                            fadeIn(tween(120))
                        } else {
                            slideInHorizontally(
                                initialOffsetX = { (it * 0.14f).toInt() },
                                animationSpec = tween(300, easing = iosEase)
                            ) + fadeIn(tween(240, easing = iosEase)) + scaleIn(
                                initialScale = 0.985f,
                                animationSpec = tween(300, easing = iosEase)
                            )
                        }
                    },
                    exitTransition = {
                        if (a11yConfig.reducedMotion) {
                            fadeOut(tween(100))
                        } else {
                            slideOutHorizontally(
                                targetOffsetX = { -(it * 0.08f).toInt() },
                                animationSpec = tween(260, easing = iosEase)
                            ) + fadeOut(tween(180, easing = iosEase))
                        }
                    },
                    popEnterTransition = {
                        if (a11yConfig.reducedMotion) {
                            fadeIn(tween(120))
                        } else {
                            slideInHorizontally(
                                initialOffsetX = { -(it * 0.10f).toInt() },
                                animationSpec = tween(280, easing = iosEase)
                            ) + fadeIn(tween(220, easing = iosEase))
                        }
                    },
                    popExitTransition = {
                        if (a11yConfig.reducedMotion) {
                            fadeOut(tween(100))
                        } else {
                            slideOutHorizontally(
                                targetOffsetX = { (it * 0.14f).toInt() },
                                animationSpec = tween(260, easing = iosEase)
                            ) + fadeOut(tween(180, easing = iosEase))
                        }
                    }
                ) {
                    composable<KinNestRoute.LoginPortal> {
                        val goToWorkspace: () -> Unit = {
                            if (navController.currentDestination?.route?.contains("LoginPortal") == true) {
                                navController.navigate(KinNestRoute.Workspace(0)) {
                                    popUpTo(navController.graph.id) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        }
                        AvatarLoginScreen(
                            profiles = profiles,
                            loginUiState = loginUiState,
                            onSubmitLogin = { username, password ->
                                viewModel.loginWithCredentials(
                                    username = username,
                                    password = password,
                                    onLoginSuccess = goToWorkspace
                                )
                            },
                            onClearError = viewModel::clearLoginError,
                            familyUnit = familyUnit,
                            onboardingState = familyOnboardingState,
                            onSubmitFamilyPin = { slot, pin ->
                                viewModel.loginActiveFamilyMember(slot = slot, pin = pin, onLoginSuccess = goToWorkspace)
                            },
                            onCreateFamilyUnit = { name, drafts ->
                                viewModel.createNewFamilyUnit(familyName = name, drafts = drafts, onSuccess = goToWorkspace)
                            },
                            onLookupInviteCode = viewModel::lookupFamilyByInviteCode,
                            onJoinFamilyAsSlot = { unit, slot, pin, draft ->
                                viewModel.joinFamilyAsSlot(family = unit, slot = slot, pin = pin, newMemberDraft = draft, onSuccess = goToWorkspace)
                            },
                            onClearOnboardingState = viewModel::clearFamilyOnboardingState
                        )
                    }

                    composable<KinNestRoute.Workspace> { backStackEntry ->
                        val workspaceArgs = backStackEntry.toRoute<KinNestRoute.Workspace>()
                        var selectedTabOrdinal by rememberSaveable(workspaceArgs.initialTab) {
                            mutableStateOf(workspaceArgs.initialTab.coerceIn(0, WorkspaceTab.entries.lastIndex))
                        }
                        val selectedTab = WorkspaceTab.entries.getOrElse(selectedTabOrdinal) {
                            WorkspaceTab.HOME
                        }
                        var userExitedImmersivePlay by rememberSaveable { mutableStateOf(false) }
                        var showSnapRopeRulebook by rememberSaveable { mutableStateOf(false) }
                        // 0 = 3-card Family Play Hub, 1 = Treasure Trail Board, 2 = Legacy Duels / Word Match Arena
                        var playSubView by rememberSaveable { mutableStateOf(0) }

                        LaunchedEffect(selectedTab) {
                            if (selectedTab != WorkspaceTab.PLAY) {
                                userExitedImmersivePlay = false
                                showSnapRopeRulebook = false
                                playSubView = 0
                            }
                        }

                        val isActivePlayMatch = playSubView == 2 && when (playHubState.activeGame) {
                            PlayTabGame.SNAP_ROPE -> snapRopeState.phase != SnapRopeTurnPhase.GAME_OVER && !showSnapRopeRulebook
                            PlayTabGame.SKY_CATCH -> skyCatchState.phase == SkyCatchLivePhase.PLAYING
                            PlayTabGame.XOXO -> !xoxoState.isGameOver && xoxoState.board.any { it.isNotEmpty() }
                            PlayTabGame.WORD_MATCH -> false
                        }
                        val isImmersiveGameActive = selectedTab == WorkspaceTab.PLAY &&
                            isActivePlayMatch &&
                            !userExitedImmersivePlay

                        BackHandler(enabled = showSnapRopeRulebook) {
                            showSnapRopeRulebook = false
                        }
                        BackHandler(enabled = isImmersiveGameActive) {
                            userExitedImmersivePlay = true
                        }
                        BackHandler(enabled = selectedTab == WorkspaceTab.PLAY && playSubView != 0 && !isImmersiveGameActive && !showSnapRopeRulebook) {
                            playSubView = 0
                        }

                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val isWideScreen = maxWidth >= 840.dp

                            Row(modifier = Modifier.fillMaxSize()) {
                                if (isWideScreen && !isImmersiveGameActive) {
                                    KinNestNavigationRail(
                                        selectedTab = selectedTab,
                                        onSelectTab = {
                                            viewModel.recordUserInteraction()
                                            selectedTabOrdinal = it.index
                                        }
                                    )
                                }

                                Scaffold(
                                    modifier = Modifier.weight(1f).fillMaxSize(),
                                    containerColor = Color.Transparent,
                                    bottomBar = {
                                        AnimatedVisibility(
                                            visible = !isWideScreen && !isImmersiveGameActive,
                                            enter = slideInVertically(
                                                initialOffsetY = { it },
                                                animationSpec = tween(220)
                                            ) + fadeIn(tween(180)),
                                            exit = slideOutVertically(
                                                targetOffsetY = { it },
                                                animationSpec = tween(200)
                                            ) + fadeOut(tween(150))
                                        ) {
                                            KinNestToyBottomDock(
                                                selectedTab = selectedTab,
                                                unreadCount = allMessages.count { it.deliveryStatus == "QUEUED_OFFLINE" },
                                                onSelectTab = {
                                                    viewModel.recordUserInteraction()
                                                    selectedTabOrdinal = it.index
                                                }
                                            )
                                        }
                                    }
                                ) { workspacePadding ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .statusBarsPadding()
                                            .padding(bottom = workspacePadding.calculateBottomPadding())
                                    ) {
                                        OfflineAndQuietStatusBanners(
                                            syncState = syncState,
                                            quietHoursActive = session.quietHoursEnabled,
                                            onRetrySync = { viewModel.triggerSyncNow(expedited = true) }
                                        )

                                        val showCompanionRibbon = !isImmersiveGameActive && (
                                            selectedTab == WorkspaceTab.JAR &&
                                                (holyMolyLiveUiState.status == HolyMolyVoiceStatus.LISTENING ||
                                                    holyMolyLiveUiState.status == HolyMolyVoiceStatus.SPEAKING ||
                                                    holyMolyLiveUiState.status == HolyMolyVoiceStatus.CONNECTING)
                                            )
                                        AnimatedVisibility(
                                            visible = showCompanionRibbon,
                                            enter = fadeIn(tween(180)),
                                            exit = fadeOut(tween(140))
                                        ) {
                                            HolyMolyCompanionRibbon(
                                                selectedTab = selectedTab,
                                                familyStars = islandState.familyStars,
                                                memoryState = holyMolyMemory,
                                                liveUiState = holyMolyLiveUiState,
                                                reducedMotion = a11yConfig.reducedMotion,
                                                onOpenHolyMoly = {
                                                    viewModel.recordUserInteraction()
                                                    navController.navigate(KinNestRoute.HolyMolyBuddy(startWithVideo = false)) {
                                                        launchSingleTop = true
                                                    }
                                                },
                                                onJumpToTab = { targetTab ->
                                                    viewModel.recordUserInteraction()
                                                    selectedTabOrdinal = targetTab.index
                                                }
                                            )
                                        }

                                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                            AnimatedContent(
                                                targetState = selectedTab,
                                                transitionSpec = {
                                                    if (a11yConfig.reducedMotion) {
                                                        fadeIn(tween(120)) togetherWith fadeOut(tween(100))
                                                    } else {
                                                        val goingForward = targetState.index >= initialState.index
                                                        val slideIn = slideInHorizontally(
                                                            initialOffsetX = { full ->
                                                                val dist = (full * 0.08f).toInt()
                                                                if (goingForward) dist else -dist
                                                            },
                                                            animationSpec = tween(240, easing = iosEase)
                                                        ) + fadeIn(tween(220, easing = iosEase))
                                                        val slideOut = slideOutHorizontally(
                                                            targetOffsetX = { full ->
                                                                val dist = (full * 0.06f).toInt()
                                                                if (goingForward) -dist else dist
                                                            },
                                                            animationSpec = tween(200, easing = iosEase)
                                                        ) + fadeOut(tween(160, easing = iosEase))
                                                        slideIn togetherWith slideOut
                                                    }
                                                },
                                                label = "ios_workspace_tab_switch"
                                            ) { activeTab ->
                                                when (activeTab) {
                                                    WorkspaceTab.HOME -> {
                                                        HomeTreehouseScreen(
                                                            session = session,
                                                            profiles = profiles,
                                                            memberPresence = memberPresence,
                                                            islandState = islandState,
                                                            latestIslandFirework = latestIslandFirework,
                                                            onSelectPresenceStatus = viewModel::setMyPresenceAvailability,
                                                            onRequestIslandSync = viewModel::requestLiveGamesSync,
                                                            onLaunchIslandFirework = viewModel::launchIslandFirework,
                                                            onUnlockIslandToy = viewModel::unlockIslandToy,
                                                            onTriggerIslandToy = viewModel::triggerIslandToy,
                                                            onStartIndividualVoiceCall = { target ->
                                                                viewModel.startFamilyCall(
                                                                    targets = listOf(target),
                                                                    videoEnabled = false
                                                                )
                                                            },
                                                            onStartGroupVoiceCall = {
                                                                viewModel.startFamilyCall(
                                                                    targets = familyUnit.activeSlots,
                                                                    videoEnabled = false
                                                                )
                                                            },
                                                            onStartIndividualVideoCall = { target ->
                                                                viewModel.startFamilyCall(
                                                                    targets = listOf(target),
                                                                    videoEnabled = true
                                                                )
                                                            },
                                                            onStartGroupVideoCall = {
                                                                viewModel.startFamilyCall(
                                                                    targets = familyUnit.activeSlots,
                                                                    videoEnabled = true
                                                                )
                                                            },
                                                            onOpenHolyMolyBuddy = {
                                                                viewModel.recordUserInteraction()
                                                                navController.navigate(KinNestRoute.HolyMolyBuddy(startWithVideo = false)) {
                                                                    launchSingleTop = true
                                                                }
                                                            },
                                                            onOpenHolyMolyVideo = {
                                                                viewModel.recordUserInteraction()
                                                                navController.navigate(KinNestRoute.HolyMolyBuddy(startWithVideo = true)) {
                                                                    launchSingleTop = true
                                                                }
                                                            },
                                                            onOpenSettings = {
                                                                viewModel.recordUserInteraction()
                                                                navController.navigate(KinNestRoute.ParentalSettings)
                                                            },
                                                            onOpenPlay = {
                                                                viewModel.recordUserInteraction()
                                                                selectedTabOrdinal = WorkspaceTab.PLAY.index
                                                            },
                                                            onOpenJar = {
                                                                viewModel.recordUserInteraction()
                                                                selectedTabOrdinal = WorkspaceTab.JAR.index
                                                            },
                                                            familyUnit = familyUnit,
                                                            memoryState = holyMolyMemory,
                                                            liveUiState = holyMolyLiveUiState,
                                                            isSleepyLampActive = showDiscoverState.isSleepyLampActive()
                                                        )
                                                    }

                                                    WorkspaceTab.JAR -> {
                                                        FamilyMemoryJarScreen(
                                                            familyUnit = familyUnit,
                                                            selfMember = session.deviceOwner ?: session.activeMember ?: FamilyMemberId.MITHUN,
                                                            familyStars = islandState.familyStars,
                                                            memoryState = holyMolyMemory,
                                                            quietHoursEnabled = session.quietHoursEnabled || showDiscoverState.isSleepyLampActive(),
                                                            onAddManualMemory = { about, fact ->
                                                                viewModel.addManualHolyMolyMemory(about, fact)
                                                            },
                                                            onOpenHolyMoly = {
                                                                viewModel.recordUserInteraction()
                                                                navController.navigate(KinNestRoute.HolyMolyBuddy(startWithVideo = false)) {
                                                                    launchSingleTop = true
                                                                }
                                                            },
                                                            onOpenPlay = {
                                                                viewModel.recordUserInteraction()
                                                                selectedTabOrdinal = WorkspaceTab.PLAY.index
                                                            }
                                                        )
                                                    }

                                                    WorkspaceTab.PLAY -> {
                                                        when (playSubView) {
                                                            0 -> {
                                                                FamilyPlayHubScreen(
                                                                    treasureTrailState = treasureTrailState,
                                                                    showDiscoverState = showDiscoverState,
                                                                    familyUnit = familyUnit,
                                                                    xoxoRoundNumber = xoxoState.roundNumber,
                                                                    onRequestLiveSync = viewModel::requestLiveGamesSync,
                                                                    onOpenTreasureTrail = {
                                                                        viewModel.recordUserInteraction()
                                                                        playSubView = 1
                                                                    },
                                                                    onOpenShowAndDiscover = {
                                                                        viewModel.recordUserInteraction()
                                                                        playSubView = 3
                                                                    },
                                                                    onOpenWordMatch = {
                                                                        viewModel.recordUserInteraction()
                                                                        viewModel.selectActivePlayGame(PlayTabGame.WORD_MATCH)
                                                                        playSubView = 2
                                                                    },
                                                                    onOpenSmartDuel = { game ->
                                                                        viewModel.recordUserInteraction()
                                                                        viewModel.selectActivePlayGame(game)
                                                                        playSubView = 2
                                                                    },
                                                                    onOpenHolyMoly = {
                                                                        viewModel.recordUserInteraction()
                                                                        navController.navigate(KinNestRoute.HolyMolyBuddy(startWithVideo = false)) {
                                                                            launchSingleTop = true
                                                                        }
                                                                    }
                                                                )
                                                            }

                                                            1 -> {
                                                                TreasureTrailScreen(
                                                                    state = treasureTrailState,
                                                                    familyUnit = familyUnit,
                                                                    selfMember = session.deviceOwner ?: session.activeMember ?: FamilyMemberId.MITHUN,
                                                                    onRollForSelf = { viewModel.rollTreasureTrailDice(forHolyMoly = false) },
                                                                    onRollForHolyMoly = { viewModel.rollTreasureTrailDice(forHolyMoly = true) },
                                                                    onAnswerChallenge = viewModel::answerTreasureTrailChallenge,
                                                                    onToggleHolyMolyPlayer = viewModel::toggleTreasureTrailHolyMolyPlayer,
                                                                    onStartNextChapter = viewModel::startNextTreasureTrailChapter,
                                                                    onBack = { playSubView = 0 }
                                                                )
                                                            }

                                                            3 -> {
                                                                ShowAndDiscoverScreen(
                                                                    state = showDiscoverState,
                                                                    onBack = { playSubView = 0 },
                                                                    onSelectMystery = viewModel::selectDiscoveryMystery,
                                                                    onCompleteStep = viewModel::completeDiscoveryStep,
                                                                    onOpenHolyMolyVideo = {
                                                                        viewModel.recordUserInteraction()
                                                                        navController.navigate(KinNestRoute.HolyMolyBuddy(startWithVideo = true)) {
                                                                            launchSingleTop = true
                                                                        }
                                                                    },
                                                                    onOpenWordMatch = {
                                                                        viewModel.recordUserInteraction()
                                                                        viewModel.selectActivePlayGame(PlayTabGame.WORD_MATCH)
                                                                        playSubView = 2
                                                                    },
                                                                    onDismissSleepyLamp = viewModel::dismissSleepyLampForOneMore
                                                                )
                                                            }

                                                            else -> {
                                                                PlayChestScreen(
                                                                    playHubState = playHubState,
                                                                    xoxoState = xoxoState,
                                                                    snapRopeState = snapRopeState,
                                                                    remoteSnapRopeAim = remoteSnapRopeAim,
                                                                    skyCatchState = skyCatchState,
                                                                    skyCatchRemoteRockets = skyCatchRemoteRockets,
                                                                    holyMolyLiveUiState = holyMolyLiveUiState,
                                                                    isHolyMolyInPlayGames = isHolyMolyInPlayGames,
                                                                    selfMember = session.deviceOwner ?: session.activeMember ?: FamilyMemberId.MITHUN,
                                                                    profiles = profiles,
                                                                    memberPresence = memberPresence,
                                                                    isImmersiveMode = isImmersiveGameActive,
                                                                    showSnapRopeRulebook = showSnapRopeRulebook,
                                                                    onExitImmersiveMode = {
                                                                        userExitedImmersivePlay = false
                                                                        showSnapRopeRulebook = false
                                                                        playSubView = 0
                                                                    },
                                                                    onToggleSnapRopeRulebook = { showSnapRopeRulebook = !showSnapRopeRulebook },
                                                                    onSelectPlayGame = { game ->
                                                                        showSnapRopeRulebook = false
                                                                        userExitedImmersivePlay = false
                                                                        viewModel.selectActivePlayGame(game)
                                                                    },
                                                                    onRequestLiveSync = viewModel::requestLiveGamesSync,
                                                                    onToggleHolyMolyInPlayGames = viewModel::setHolyMolyInPlayGames,
                                                                    onStartHolyMolyPlayVoice = viewModel::startHolyMolyPlayAreaVoice,
                                                                    onStopHolyMolyPlayVoice = viewModel::stopHolyMolyVoiceSession,
                                                                    onToggleHolyMolyMicMute = viewModel::toggleHolyMolyMicMute,
                                                                    onToggleSnapRopeAllFamilyWithHolyMoly = viewModel::setSnapRopeIncludeAllFamilyWithHolyMoly,
                                                                    onSelectPlayers = viewModel::selectXoxoPlayers,
                                                                    onToggleXoxoVsHolyMoly = viewModel::setXoxoHolyMolyEnabled,
                                                                    onSwapSides = viewModel::swapXoxoSides,
                                                                    onChangePlayMode = viewModel::setXoxoPlayMode,
                                                                    onMakeMove = { idx ->
                                                                        userExitedImmersivePlay = false
                                                                        viewModel.makeXoxoMove(idx)
                                                                    },
                                                                    onNextRound = {
                                                                        userExitedImmersivePlay = false
                                                                        viewModel.startNextXoxoRound()
                                                                    },
                                                                    onResetScores = viewModel::resetXoxoMatchScores,
                                                                    onSelectSnapRopeStone = { stone ->
                                                                        userExitedImmersivePlay = false
                                                                        viewModel.selectSnapRopeStone(stone)
                                                                    },
                                                                    onSnapRopeAimChange = viewModel::broadcastSnapRopeAimPoint,
                                                                    onDropSnapRopeStone = { x, y, rm ->
                                                                        userExitedImmersivePlay = false
                                                                        viewModel.dropSnapRopeStone(x, y, rm)
                                                                    },
                                                                    onTriggerSnapRopeMagneticPulse = { rm ->
                                                                        userExitedImmersivePlay = false
                                                                        viewModel.triggerSnapRopeMagneticPulse(rm)
                                                                    },
                                                                    onRestartSnapRope = {
                                                                        userExitedImmersivePlay = false
                                                                        viewModel.restartSnapRopeGame()
                                                                    },
                                                                    onStartSkyCatchMatch = {
                                                                        userExitedImmersivePlay = false
                                                                        viewModel.startSkyCatchMatch()
                                                                    },
                                                                    onSetSkyCatchPaused = viewModel::setSkyCatchPaused,
                                                                    onReportSkyCatchCatch = viewModel::reportSkyCatchCatch,
                                                                    onReportSkyCatchHolyMolyCatch = viewModel::reportSkyCatchHolyMolyCatch,
                                                                    onReportSkyCatchHeartPickup = viewModel::reportSkyCatchHeartPickup,
                                                                    onReportSkyCatchHazardHit = viewModel::reportSkyCatchHazardHit,
                                                                    onBroadcastSkyCatchRocket = viewModel::broadcastSkyCatchRocketPosition,
                                                                    wordMatchState = adamEnglishState,
                                                                    onSelectVocabLevel = viewModel::selectVocabLevel,
                                                                    onGenerateBonusVocabLevel = viewModel::generateBonusVocabLevel,
                                                                    onTapVocabClue = viewModel::tapVocabClueTile,
                                                                    onTapVocabWord = viewModel::tapVocabWordTile,
                                                                    onSpeakVocabWord = viewModel::speakVocabWord,
                                                                    onUseVocabHint = viewModel::useVocabHintWand,
                                                                    onReplayVocabLevel = viewModel::replayVocabLevel,
                                                                    onUnwrapMagicGift = viewModel::unwrapPendingMagicGift,
                                                                    onDismissMagicGiftAndAdvance = viewModel::dismissGiftAndAdvanceLevel,
                                                                    onTapUnlockedGift = viewModel::celebrateUnlockedGift,
                                                                    onToggleVocabSound = viewModel::toggleMagicSound,
                                                                    onClearVocabError = viewModel::clearMagicError,
                                                                    onStartFamilyVideoCall = {
                                                                        viewModel.startFamilyCall(
                                                                            targets = familyUnit.activeSlots,
                                                                            videoEnabled = true
                                                                        )
                                                                    },
                                                                    familyUnit = familyUnit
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
                    }

                    composable<KinNestRoute.ActiveCall> {
                        val webRtcEglBaseContext = remember {
                            runCatching { viewModel.webRtcEglBaseContext }.getOrNull()
                        }
                        ActiveVideoCallScreen(
                            selfMember = session.activeMember ?: FamilyMemberId.MITHUN,
                            callState = callState,
                            profiles = profiles,
                            eglBaseContext = webRtcEglBaseContext,
                            isLiveStreamActive = isLiveStreamActive,
                            videoTracksByMember = videoTracksByMember,
                            connectedLiveMembers = connectedLiveMembers,
                            liveStrokes = strokes,
                            doodleStamps = doodleStamps,
                            videoArGameState = videoArGameState,
                            holyMolyVisionState = holyMolyInCallVision,
                            onToggleMic = viewModel::toggleMicMute,
                            onToggleCamera = viewModel::toggleCameraEnabled,
                            onFlipCamera = viewModel::flipCamera,
                            onCycleAudioRoute = viewModel::cycleAudioRoute,
                            onInviteMember = viewModel::inviteThirdMemberMidCall,
                            onToggleHolyMolyCamera = viewModel::toggleHolyMolyInCallCamera,
                            onSelectArFilter = viewModel::setArFilter,
                            onTriggerEmojiBurst = { viewModel.spawnEmojiBurst(it) },
                            onTriggerScreenTap = viewModel::triggerScreenTapRipple,
                            onToggleDrawingOverlay = viewModel::toggleInCallDrawingOverlay,
                            onToggleVideoArGame = viewModel::toggleVideoArGameOverlay,
                            onSelectVideoArGameMode = { mode -> viewModel.startVideoArGameRound(mode) },
                            onRestartVideoArGame = { mode -> viewModel.startVideoArGameRound(mode) },
                            onReportVideoArGameHit = viewModel::reportVideoArGameTargetHit,
                            onNextFaceMimicRound = viewModel::nextFaceMimicRound,
                            onVoteFaceMimicWinner = viewModel::voteFaceMimicWinner,
                            onCloseVideoArGame = { viewModel.closeVideoArGameOverlay(broadcast = true) },
                            onCommitDrawingStroke = { color, width, pts, style ->
                                viewModel.addDrawingStroke(color, width, pts, style)
                            },
                            onPlaceDoodleStamp = { emoji, xf, yf ->
                                viewModel.addDoodleStamp(emoji, xf, yf)
                            },
                            onUndoDoodle = viewModel::undoLastDoodle,
                            onClearDoodles = { viewModel.clearDrawingBoard(broadcast = true) },
                            onMediaPermissionsChanged = viewModel::onCallMediaPermissionsUpdated,
                            onEndCall = viewModel::endActiveCall,
                            familyUnit = familyUnit
                        )
                    }

                    composable<KinNestRoute.IncomingCall> {
                        val ringing = callState.phase as? CallPhase.RingingIncoming
                        if (ringing == null) {
                            LaunchedEffect(Unit) {
                                if (navController.currentDestination?.route?.contains("IncomingCall") == true) {
                                    navController.popBackStack()
                                }
                            }
                            Box(modifier = Modifier.fillMaxSize())
                        } else {
                            IncomingCallOverlayScreen(
                                caller = ringing.caller,
                                isThreeWay = ringing.isThreeWay,
                                videoEnabled = ringing.videoEnabled,
                                profiles = profiles,
                                familyUnit = familyUnit,
                                onAccept = { viewModel.acceptIncomingCall() },
                                onAcceptVoiceOnly = { viewModel.acceptIncomingCall(joinWithVideo = false) },
                                onDecline = {
                                    viewModel.declineIncomingCall()
                                    if (navController.currentDestination?.route?.contains("IncomingCall") == true) {
                                        navController.popBackStack()
                                    }
                                }
                            )
                        }
                    }

                    composable<KinNestRoute.ParentalSettings> {
                        ParentalSettingsScreen(
                            session = session,
                            profiles = profiles,
                            parentLogs = allActivities.filter { it.kind == "PARENT_LOG" },
                            onCustomizeMyProfile = { badge, uri ->
                                val self = session.deviceOwner ?: session.activeMember ?: FamilyMemberId.MITHUN
                                viewModel.updateMemberPersonalization(self, badge, uri)
                            },
                            onUnlockWithPin = viewModel::unlockParentControlsWithPin,
                            onBiometricUnlocked = viewModel::markParentControlsBiometricUnlocked,
                            onUpdatePin = viewModel::updateParentPin,
                            onToggleQuietHours = viewModel::toggleQuietHours,
                            onToggleReducedMotion = viewModel::toggleReducedMotion,
                            onToggleDarkMode = viewModel::setDarkModeOverride,
                            onReassignDeviceOwner = viewModel::reassignDeviceOwner,
                            onAddParentLog = { title, note, cost ->
                                viewModel.addFamilyActivity(
                                    kind = "PARENT_LOG",
                                    title = title,
                                    subtitle = note,
                                    tag = "HOUSEHOLD_SATIRE",
                                    costOrDuration = cost,
                                    dateLabel = "Adults Only"
                                )
                            },
                            onLockAndBack = {
                                viewModel.lockParentControls()
                                navController.popBackStack()
                            },
                            onSignOut = {
                                viewModel.signOut()
                                navController.navigate(KinNestRoute.LoginPortal) {
                                    popUpTo(navController.graph.id) { inclusive = true }
                                    launchSingleTop = true
                                }
                            },
                            familyUnit = familyUnit,
                            onRotateInviteCode = { viewModel.rotateActiveFamilyInviteCode() },
                            onAddFamilyMember = { draft -> viewModel.addOrUpdateFamilyMember(draft) }
                        )
                    }

                    composable<KinNestRoute.HolyMolyBuddy> { backStackEntry ->
                        val route = backStackEntry.toRoute<KinNestRoute.HolyMolyBuddy>()
                        HolyMolyBuddyScreen(
                            selfMember = session.deviceOwner ?: session.activeMember ?: FamilyMemberId.ZAYN,
                            memoryState = holyMolyMemory,
                            liveUiState = holyMolyLiveUiState,
                            startWithVideo = route.startWithVideo,
                            onStartVoice = { withVideo -> viewModel.startHolyMolyVoiceSession(withVideo = withVideo) },
                            onStopVoice = viewModel::stopHolyMolyVoiceSession,
                            onSendCameraFrame = viewModel::sendHolyMolyCameraFrame,
                            onSetCameraStreaming = viewModel::setHolyMolyCameraStreaming,
                            onToggleMicMute = viewModel::toggleHolyMolyMicMute,
                            onToggleSpeakerphone = viewModel::toggleHolyMolySpeakerphone,
                            onSelectVoice = viewModel::selectHolyMolyVoice,
                            onSendText = viewModel::sendHolyMolyTextMessage,
                            onAddManualMemory = viewModel::addManualHolyMolyMemory,
                            onDeleteMemoryFact = viewModel::deleteHolyMolyMemoryFact,
                            onClearError = viewModel::clearHolyMolyLiveError,
                            onClearMemoryBanner = viewModel::clearHolyMolySavedMemoryBanner,
                            onBack = {
                                viewModel.stopHolyMolyVoiceSession()
                                navController.popBackStack()
                            },
                            familyUnit = familyUnit
                        )
                    }

                    composable<KinNestRoute.VideoArSoloArena> { backStackEntry ->
                        val route = backStackEntry.toRoute<KinNestRoute.VideoArSoloArena>()
                        val initialMode = runCatching {
                            VideoArGameMode.valueOf(route.initialModeName)
                        }.getOrDefault(VideoArGameMode.METEOR_BLITZ)
                        VideoArSoloArenaScreen(
                            selfMember = session.deviceOwner ?: session.activeMember ?: FamilyMemberId.ZAYN,
                            initialMode = initialMode,
                            onInviteFamilyToVideoGame = { mode ->
                                navController.popBackStack()
                                viewModel.startFamilyVideoCallWithArGame(
                                    targets = familyUnit.activeSlots,
                                    mode = mode
                                )
                            },
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
