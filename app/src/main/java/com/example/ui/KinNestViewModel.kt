package com.example.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AdamEnglishCoachManager
import com.example.ai.AdamMagicUiState
import com.example.ai.HolyMolyLiveVoiceManager
import com.example.ai.MagicGiftReward
import com.example.data.local.EncryptedMessageEntity
import com.example.data.local.FamilyActivityEntity
import com.example.data.local.KinNestDatabase
import com.example.data.local.MemoryCapsuleEntity
import com.example.data.local.OfflineSyncQueueEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.ArDoodleStamp
import com.example.data.model.ArFilterType
import com.example.data.model.AudioRoute
import com.example.data.model.BadgeElement
import com.example.data.model.CallLogEntry
import com.example.data.model.CallParticipantState
import com.example.data.model.CallPhase
import com.example.data.model.CallState
import com.example.data.model.DeliveryStatus
import com.example.data.model.DoodleBrushStyle
import com.example.data.model.EmojiBurstEvent
import com.example.data.model.FamilyActivityEvent
import com.example.data.model.FamilyMemberDraft
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyMemberProfile
import com.example.data.model.FamilyRole
import com.example.data.model.FamilyUnit
import com.example.data.model.FamilyUnitValidationResult
import com.example.data.model.FamilyUnitValidator
import com.example.data.model.HolyMolyConversationTurn
import com.example.data.model.HolyMolyInCallVisionState
import com.example.data.model.HolyMolyIslandState
import com.example.data.model.HolyMolyLiveUiState
import com.example.data.model.HolyMolyMemoryFact
import com.example.data.model.HolyMolyMemoryState
import com.example.data.model.HolyMolyVoiceOption
import com.example.data.model.IslandFireworkEvent
import com.example.data.model.IslandToyType
import com.example.data.model.LivePlayHubState
import com.example.data.model.LiveStroke
import com.example.data.model.MemberPresenceStatus
import com.example.data.model.MessageType
import com.example.data.model.MomentCategory
import com.example.data.model.OfflineSyncState
import com.example.data.model.PlayTabGame
import com.example.data.model.PresenceAvailability
import com.example.data.model.SkyCatchLivePhase
import com.example.data.model.SkyCatchLiveState
import com.example.data.model.SkyCatchRocketUpdate
import com.example.data.model.SnapRopeAimUpdate
import com.example.data.model.FACE_MIMIC_CHALLENGES
import com.example.data.model.ShowAndDiscoverEngine
import com.example.data.model.ShowAndDiscoverState
import com.example.data.model.TreasureTrailEngine
import com.example.data.model.TreasureTrailState
import com.example.data.model.UserSessionState
import com.example.data.model.VideoArGameMode
import com.example.data.model.VideoArGameSyncState
import com.example.data.model.VoiceLanguage
import com.example.data.model.XoxoGameState
import com.example.data.model.XoxoMark
import com.example.data.model.XoxoPlayMode
import com.example.ui.game.MIN_ROPE_RADIUS_NORM
import com.example.ui.game.MagnetStoneType
import com.example.ui.game.PlacedMagnetStone
import com.example.ui.game.ROPE_RADIUS_NORM
import com.example.ui.game.SnapRewardEvent
import com.example.ui.game.SnapRopeGameState
import com.example.ui.game.SnapRopeTurnPhase
import com.example.ui.game.buildPlayersForMembers
import com.example.ui.game.clampInsideRope
import com.example.ui.game.firstAvailableStoneType
import com.example.ui.game.nextPlayerWithStonesIndex
import com.example.ui.game.shrinkRopeAndCompressStones
import com.example.ui.game.stepMagneticPhysics
import com.example.media.StopRecordingResult
import com.example.media.VoiceAndMediaCapture
import com.example.media.WebRtcCallEngine
import com.example.media.WebRtcDataPacket
import com.example.security.DeviceKeystoreManager
import com.example.security.ParentalAuthManager
import com.example.sync.FamilyLoginResult
import com.example.sync.FamilyUnitRpcResult
import com.example.sync.FamilyRealtimeSignal
import com.example.sync.KinNestSyncRepository
import com.example.sync.OfflineSyncWorker
import com.example.sync.SupabaseCallLogDto
import com.example.sync.SupabaseCapsuleDto
import com.example.sync.SupabaseFamilyMessageDto
import com.example.sync.SupabaseMessageDto
import com.example.sync.SupabaseParentLogDto
import com.example.sync.SupabaseProfileDto
import com.example.sync.SupabaseRealtimeSignaling
import com.example.telecom.CallForegroundService
import com.example.telecom.FamilyTelecomManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

data class HeartbeatBannerAlert(
    val sender: FamilyMemberId,
    val message: String,
    val isSafetyAlert: Boolean,
    val timestampMs: Long
)

data class LoginUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class FamilyOnboardingUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val lookedUpFamily: FamilyUnit? = null,
    val lastCreatedInviteCode: String? = null
)

class KinNestViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val db = KinNestDatabase.getInstance(appContext)
    private val dao = db.kinNestDao()
    private val keystore = DeviceKeystoreManager(appContext)
    private val syncRepo = KinNestSyncRepository(dao)
    val realtimeSignaling = SupabaseRealtimeSignaling()
    val webRtcEngine = WebRtcCallEngine(appContext, realtimeSignaling)
    val telecomManager = FamilyTelecomManager(appContext)
    val voiceCapture by lazy { VoiceAndMediaCapture(appContext) }
    private val json = Json { ignoreUnknownKeys = true }

    val webRtcEglBaseContext get() = webRtcEngine.eglBaseContext
    val isLiveStreamActive = webRtcEngine.isLiveStreamActive
    val videoTracksByMember = webRtcEngine.videoTracksByMember
    val connectedLiveMembers = webRtcEngine.connectedLiveMembers

    private val devicePrefs = appContext.getSharedPreferences(PREFS_DEVICE_BINDING, Context.MODE_PRIVATE)
    private val initialFamilyUnit: FamilyUnit = loadCachedFamilyUnit()
    private val _familyUnit = MutableStateFlow(initialFamilyUnit)
    val familyUnit: StateFlow<FamilyUnit> = _familyUnit.asStateFlow()

    private val _familyOnboardingState = MutableStateFlow(FamilyOnboardingUiState())
    val familyOnboardingState: StateFlow<FamilyOnboardingUiState> = _familyOnboardingState.asStateFlow()

    private val initialDeviceOwner: FamilyMemberId? = devicePrefs
        .getString(KEY_ASSIGNED_MEMBER, null)
        ?.let { stored -> runCatching { FamilyMemberId.valueOf(stored) }.getOrNull() }
        ?.takeIf { it in initialFamilyUnit.activeSlots }

    private val _session = MutableStateFlow(
        UserSessionState(
            familyId = initialFamilyUnit.familyId,
            familyName = initialFamilyUnit.familyName,
            deviceOwner = initialDeviceOwner,
            activeMember = initialDeviceOwner,
            isAuthenticated = initialDeviceOwner != null,
            isDeviceTrusted = true
        )
    )
    val session: StateFlow<UserSessionState> = _session.asStateFlow()

    private val _loginUiState = MutableStateFlow(LoginUiState())
    val loginUiState: StateFlow<LoginUiState> = _loginUiState.asStateFlow()

    private val _callState = MutableStateFlow(
        CallState(
            roomName = initialFamilyUnit.webRtcRoomName(),
            recentCallLogs = listOf(
                CallLogEntry("c1", "Mithun, Mafitha & Zayn", "3-Way Video", false, "Today • 8:05 AM", "14m 22s"),
                CallLogEntry("c2", "Mafitha (Ummi)", "1-on-1 Video", false, "Yesterday • 6:40 PM", "06m 10s"),
                CallLogEntry("c3", "Mithun (Vapi)", "Missed Call", true, "Yesterday • 1:15 PM", "Tap to call back")
            )
        )
    )
    val callState: StateFlow<CallState> = _callState.asStateFlow()

    private val _isOnline = MutableStateFlow(checkCurrentConnectivity())
    private val _isSyncingNow = MutableStateFlow(false)
    private val _lastSyncedLabel = MutableStateFlow("Up to date")

    val profiles: StateFlow<List<UserProfileEntity>> = dao.observeProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMessages: StateFlow<List<EncryptedMessageEntity>> = dao.observeAllMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memoryCapsules: StateFlow<List<MemoryCapsuleEntity>> = dao.observeMemoryCapsules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val syncQueue: StateFlow<List<OfflineSyncQueueEntity>> = dao.observeSyncQueue()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allActivities: StateFlow<List<FamilyActivityEntity>> = dao.observeAllActivities()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val offlineSyncState: StateFlow<OfflineSyncState> = combine(
        _isOnline,
        syncQueue,
        _isSyncingNow,
        _lastSyncedLabel
    ) { online, queue, syncing, lastLabel ->
        OfflineSyncState(
            isOnline = online,
            pendingQueueCount = queue.count { it.status == "PENDING" || it.status == "RETRYING" },
            failedQueueCount = queue.count { it.status == "FAILED" },
            isSyncingNow = syncing,
            lastSyncedLabel = lastLabel,
            supabaseConfigured = syncRepo.isSupabaseConfigured(),
            webRtcSignalingConfigured = webRtcEngine.isSignalingConfigured()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OfflineSyncState())

    private val _drawingStrokes = MutableStateFlow<List<LiveStroke>>(emptyList())
    val drawingStrokes: StateFlow<List<LiveStroke>> = _drawingStrokes.asStateFlow()

    private val _doodleStamps = MutableStateFlow<List<ArDoodleStamp>>(emptyList())
    val doodleStamps: StateFlow<List<ArDoodleStamp>> = _doodleStamps.asStateFlow()

    private val _videoArGameState = MutableStateFlow(VideoArGameSyncState())
    val videoArGameState: StateFlow<VideoArGameSyncState> = _videoArGameState.asStateFlow()

    private val _heartbeatBanner = MutableStateFlow<HeartbeatBannerAlert?>(null)
    val heartbeatBanner: StateFlow<HeartbeatBannerAlert?> = _heartbeatBanner.asStateFlow()

    private val _isWalkieRecording = MutableStateFlow(false)
    val isWalkieRecording: StateFlow<Boolean> = _isWalkieRecording.asStateFlow()

    private val _storyPageIndex = MutableStateFlow(0)
    val storyPageIndex: StateFlow<Int> = _storyPageIndex.asStateFlow()

    private val _manualPresenceChoice = MutableStateFlow(PresenceAvailability.ONLINE)
    val manualPresenceChoice: StateFlow<PresenceAvailability> = _manualPresenceChoice.asStateFlow()

    private val _memberPresence = MutableStateFlow(
        FamilyMemberId.entries.associateWith { member ->
            MemberPresenceStatus(
                memberId = member,
                availability = if (member == initialDeviceOwner && _isOnline.value) {
                    PresenceAvailability.ONLINE
                } else {
                    PresenceAvailability.OFFLINE
                },
                lastSeenMs = if (member == initialDeviceOwner) System.currentTimeMillis() else null
            )
        }
    )
    val memberPresence: StateFlow<Map<FamilyMemberId, MemberPresenceStatus>> = _memberPresence.asStateFlow()

    private val _playHubState = MutableStateFlow(LivePlayHubState())
    val playHubState: StateFlow<LivePlayHubState> = _playHubState.asStateFlow()

    private val _xoxoState = MutableStateFlow(defaultCanonicalXoxoState())
    val xoxoState: StateFlow<XoxoGameState> = _xoxoState.asStateFlow()

    private val _snapRopeState = MutableStateFlow(SnapRopeGameState())
    val snapRopeState: StateFlow<SnapRopeGameState> = _snapRopeState.asStateFlow()

    private val _remoteSnapRopeAim = MutableStateFlow<SnapRopeAimUpdate?>(null)
    val remoteSnapRopeAim: StateFlow<SnapRopeAimUpdate?> = _remoteSnapRopeAim.asStateFlow()

    private val _skyCatchState = MutableStateFlow(SkyCatchLiveState())
    val skyCatchState: StateFlow<SkyCatchLiveState> = _skyCatchState.asStateFlow()

    private val _islandState = MutableStateFlow(HolyMolyIslandState())
    val islandState: StateFlow<HolyMolyIslandState> = _islandState.asStateFlow()

    private val _treasureTrailState = MutableStateFlow(
        TreasureTrailEngine.createInitialState(_familyUnit.value)
    )
    val treasureTrailState: StateFlow<TreasureTrailState> = _treasureTrailState.asStateFlow()

    private val _showDiscoverState = MutableStateFlow(ShowAndDiscoverState())
    val showDiscoverState: StateFlow<ShowAndDiscoverState> = _showDiscoverState.asStateFlow()

    private val _holyMolyMemory = MutableStateFlow(
        HolyMolyMemoryState(facts = HolyMolyMemoryState.seedFactsForFamily(initialFamilyUnit))
    )
    val holyMolyMemory: StateFlow<HolyMolyMemoryState> = _holyMolyMemory.asStateFlow()

    private val holyMolyLiveManager = HolyMolyLiveVoiceManager(appContext, viewModelScope)
    val holyMolyLiveUiState: StateFlow<HolyMolyLiveUiState> = holyMolyLiveManager.uiState

    private val adamEnglishCoach = AdamEnglishCoachManager(
        appContext = appContext,
        scope = viewModelScope,
        onAwardFamilyStars = { stars ->
            awardIslandBonusStars(stars, "✨ +$stars stars from Word Match!")
        },
        onLevelCompleted = { level, pts ->
            val name = _familyUnit.value.shortNameFor(currentSelfMember())
            incrementDailyWonderMeter()
            recordFamilyActivityEvent(
                actor = currentSelfMember(),
                area = "WORDS",
                summary = "$name cleared Word Match: ${level.title}!",
                targetTabIndex = WorkspaceTab.PLAY.index
            )
            notifyHolyMolyGameEvent(
                eventSummary = "${_familyUnit.value.displayNameFor(currentSelfMember())} just beat Word Match ${level.title} for $pts points! Cheer them on!",
                highPriority = true
            )
        }
    )
    val adamEnglishState: StateFlow<AdamMagicUiState> = adamEnglishCoach.uiState

    private val _holyMolyInCallVision = MutableStateFlow(HolyMolyInCallVisionState())
    val holyMolyInCallVision: StateFlow<HolyMolyInCallVisionState> = _holyMolyInCallVision.asStateFlow()
    private var lastSyncedCallPeerCount: Int = 0

    private val _isHolyMolyInPlayGames = MutableStateFlow(true)
    val isHolyMolyInPlayGames: StateFlow<Boolean> = _isHolyMolyInPlayGames.asStateFlow()
    private var holyMolyXoxoTurnJob: Job? = null
    private var holyMolySnapRopeTurnJob: Job? = null

    private val _latestIslandFirework = MutableStateFlow<IslandFireworkEvent?>(null)
    val latestIslandFirework: StateFlow<IslandFireworkEvent?> = _latestIslandFirework.asStateFlow()

    private val _skyCatchRemoteRockets = MutableStateFlow<Map<FamilyMemberId, Float>>(emptyMap())
    val skyCatchRemoteRockets: StateFlow<Map<FamilyMemberId, Float>> = _skyCatchRemoteRockets.asStateFlow()

    private val _uiFeedback = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val uiFeedback = _uiFeedback.asSharedFlow()

    private var isAppInForeground = true
    private val lastUserInteractionMs = AtomicLong(System.currentTimeMillis())
    private var callTimerJob: Job? = null
    private var presenceLoopJob: Job? = null
    private var snapRopeSimJob: Job? = null
    private var lastSnapAimSentAtMs: Long = 0L
    private var lastSkyRocketSentAtMs: Long = 0L
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var lastEndedRoomName: String? = null
    private var lastEndedAtMs: Long = 0L

    init {
        syncRepo.setActiveFamilyId(_familyUnit.value.familyId)
        syncRepo.setActiveSessionToken(devicePrefs.getString(KEY_FAMILY_SESSION_TOKEN, null))
        realtimeSignaling.setActiveFamilyChannel(_familyUnit.value.realtimeChannelName())
        observeWebRtcDataChannel()
        observeWebRtcRoomState()
        observeRealtimePresence()
        observeRealtimeSignaling()
        viewModelScope.launch(Dispatchers.IO) {
            // Hydrate cached Island & Holy Moly state off the Main Thread so first frame never stalls
            runCatching {
                val cachedIsland = loadCachedIslandState()
                if (cachedIsland.lastUpdatedMs > _islandState.value.lastUpdatedMs) {
                    _islandState.value = cachedIsland
                }
                val cachedMemory = loadCachedHolyMolyMemory()
                if (cachedMemory.lastUpdatedMs > _holyMolyMemory.value.lastUpdatedMs ||
                    cachedMemory.recentTurns.isNotEmpty()
                ) {
                    _holyMolyMemory.value = mergeHolyMolyMemory(_holyMolyMemory.value, cachedMemory)
                }
                val cachedTrail = loadCachedTreasureTrailState()
                if (cachedTrail.lastUpdatedMs > _treasureTrailState.value.lastUpdatedMs) {
                    _treasureTrailState.value = TreasureTrailEngine.ensurePlayersSynced(cachedTrail, _familyUnit.value)
                }
                val cachedDiscover = loadCachedShowDiscoverState()
                if (cachedDiscover.lastUpdatedMs > _showDiscoverState.value.lastUpdatedMs) {
                    _showDiscoverState.value = cachedDiscover
                }
            }
            runCatching { registerConnectivityMonitor() }
            if (_isOnline.value) {
                if (!devicePrefs.getString(KEY_FAMILY_SESSION_TOKEN, null).isNullOrBlank()) {
                    when (val validation = syncRepo.validateFamilySession()) {
                        is FamilyUnitRpcResult.Success -> {
                            validation.data?.let { refreshed ->
                                applyActiveFamilyUnit(refreshed, resetMemoryAndIsland = false)
                            }
                        }
                        else -> Unit
                    }
                }
                val (avail, note) = computeEffectiveSelfPresence()
                realtimeSignaling.connectIfConfigured(
                    member = initialDeviceOwner,
                    availability = avail,
                    statusNote = note
                )
            }
            runCatching {
                // Ensure initial family profiles & starter activities exist on first launch
                if (dao.countProfiles() == 0) {
                    KinNestDatabase.ensureSeeded(appContext, dao)
                }
                if (checkCurrentConnectivity()) {
                    flushPendingOfflineMessages()
                    hydrateFromSupabase()
                }
            }
        }
        startPresenceLoop()
    }

    private suspend fun hydrateFromSupabase() {
        if (!syncRepo.isSupabaseConfigured() || !checkCurrentConnectivity()) return

        // 1. Hydrate Family Profiles (Profile Pics, Daily Badges, Halo Colors)
        val remoteProfiles = syncRepo.fetchAllProfiles()
        if (remoteProfiles.isNotEmpty()) {
            val localById = dao.getAllProfiles().associateBy { it.memberId }
            remoteProfiles.forEach { dto ->
                val member = runCatching { FamilyMemberId.valueOf(dto.member_id) }.getOrNull() ?: return@forEach
                val existing = localById[dto.member_id]
                val merged = if (existing != null) {
                    existing.copy(
                        displayName = dto.display_name.ifBlank { existing.displayName },
                        roleLabel = dto.role_label.ifBlank { existing.roleLabel },
                        customPhotoUri = dto.avatar_url?.takeIf { it.isNotBlank() } ?: existing.customPhotoUri,
                        badgeElement = dto.badge_element.ifBlank { existing.badgeElement },
                        haloColorHex = dto.halo_color_hex.takeIf { it != 0L } ?: existing.haloColorHex
                    )
                } else {
                    UserProfileEntity(
                        memberId = member.name,
                        displayName = dto.display_name.ifBlank { member.displayName },
                        roleLabel = dto.role_label.ifBlank { member.title },
                        customPhotoUri = dto.avatar_url?.takeIf { it.isNotBlank() },
                        badgeElement = dto.badge_element.ifBlank { BadgeElement.STARLIGHT.name },
                        haloColorHex = dto.halo_color_hex.takeIf { it != 0L } ?: 0xFF38BDF8,
                        deviceKeyAlias = "kinnest_device_${member.name.lowercase()}",
                        devicePublicFingerprint = "TRUSTED-DEVICE",
                        isDeviceTrusted = true,
                        biometricEnabled = member != FamilyMemberId.ZAYN
                    )
                }
                dao.upsertProfile(merged)
            }
        }

        // 2. Hydrate Family Chat Messages, Voice Clips, Shared Photos/Videos & Reactions
        val remoteMessages = syncRepo.fetchRecentMessages(limit = 150L)
        remoteMessages.forEach { dto ->
            val existing = dao.getMessageById(dto.id)
            val encrypted = if (existing != null) {
                existing.ciphertextPayload to existing.ivBase64
            } else {
                keystore.encryptMessageForLocalVault(dto.body)
            }
            dao.upsertMessage(
                EncryptedMessageEntity(
                    id = dto.id,
                    threadId = dto.thread_id.ifBlank { "family_group" },
                    senderId = dto.sender_id,
                    recipientIdsCsv = dto.recipient_ids_csv.ifBlank { activeSlotsCsv() },
                    ciphertextPayload = encrypted.first,
                    ivBase64 = encrypted.second,
                    decryptedPreview = dto.body,
                    messageType = dto.message_type.ifBlank { MessageType.TEXT.name },
                    mediaLocalPath = existing?.mediaLocalPath,
                    mediaRemoteUrl = dto.media_url?.takeIf { it.isNotBlank() } ?: existing?.mediaRemoteUrl,
                    reactionEmoji = dto.reaction_emoji ?: existing?.reactionEmoji,
                    deliveryStatus = DeliveryStatus.DELIVERED.name,
                    readByCsv = existing?.readByCsv ?: dto.sender_id,
                    timestampMs = dto.timestamp_ms
                )
            )
        }

        // 3. Hydrate Live Shared Games (XOXO, Play Hub Active Game, Snap Rope, Sky Catch)
        val remoteXoxo = syncRepo.fetchXoxoGame()
        if (remoteXoxo != null && remoteXoxo.lastUpdatedMs > _xoxoState.value.lastUpdatedMs) {
            _xoxoState.value = remoteXoxo
        }

        val liveSnapshots = syncRepo.fetchLiveGameSnapshots()
        liveSnapshots[KinNestSyncRepository.LIVE_KEY_PLAY_HUB]?.let { (payload, _) ->
            val decoded = runCatching { json.decodeFromString<LivePlayHubState>(payload) }.getOrNull()
            if (decoded != null && decoded.updatedAtMs > _playHubState.value.updatedAtMs) {
                _playHubState.value = decoded
            }
        }
        liveSnapshots[KinNestSyncRepository.LIVE_KEY_SNAP_ROPE]?.let { (payload, _) ->
            val decoded = runCatching { json.decodeFromString<SnapRopeGameState>(payload) }.getOrNull()
            if (decoded != null && decoded.lastUpdatedMs > _snapRopeState.value.lastUpdatedMs) {
                _snapRopeState.value = decoded.copy(liveMode = true)
            }
        }
        liveSnapshots[KinNestSyncRepository.LIVE_KEY_SKY_CATCH]?.let { (payload, _) ->
            val decoded = runCatching { json.decodeFromString<SkyCatchLiveState>(payload) }.getOrNull()
            if (decoded != null && decoded.lastUpdatedMs > _skyCatchState.value.lastUpdatedMs) {
                _skyCatchState.value = decoded
            }
        }
        liveSnapshots[KinNestSyncRepository.LIVE_KEY_ISLAND]?.let { (payload, _) ->
            val decoded = runCatching { json.decodeFromString<HolyMolyIslandState>(payload) }.getOrNull()
            if (decoded != null && decoded.lastUpdatedMs > _islandState.value.lastUpdatedMs) {
                _islandState.value = decoded
                cacheIslandState(decoded)
            }
        }
        liveSnapshots[KinNestSyncRepository.LIVE_KEY_HOLY_MOLY_MEMORY]?.let { (payload, _) ->
            val decoded = runCatching { json.decodeFromString<HolyMolyMemoryState>(payload) }.getOrNull()
            if (decoded != null) {
                val merged = mergeHolyMolyMemory(_holyMolyMemory.value, decoded)
                _holyMolyMemory.value = merged
                cacheHolyMolyMemory(merged)
            }
        }
        liveSnapshots[KinNestSyncRepository.LIVE_KEY_TREASURE_TRAIL]?.let { (payload, _) ->
            val decoded = runCatching { json.decodeFromString<TreasureTrailState>(payload) }.getOrNull()
            if (decoded != null && decoded.lastUpdatedMs > _treasureTrailState.value.lastUpdatedMs) {
                val synced = TreasureTrailEngine.ensurePlayersSynced(decoded, _familyUnit.value)
                _treasureTrailState.value = synced
                cacheTreasureTrailState(synced)
            }
        }
        liveSnapshots[KinNestSyncRepository.LIVE_KEY_SHOW_DISCOVER]?.let { (payload, _) ->
            val decoded = runCatching { json.decodeFromString<ShowAndDiscoverState>(payload) }.getOrNull()
            if (decoded != null && decoded.lastUpdatedMs > _showDiscoverState.value.lastUpdatedMs) {
                _showDiscoverState.value = decoded
                cacheShowDiscoverState(decoded)
            }
        }

        // 4. Hydrate Family Online / Last-Seen Presence (do not overwrite fresher Realtime Presence Away/Busy!)
        val remotePresence = syncRepo.fetchAllPresence()
        if (remotePresence.isNotEmpty()) {
            val now = System.currentTimeMillis()
            val owner = _session.value.deviceOwner
            val realtimeLive = realtimeSignaling.realtimePresenceMap.value
            _memberPresence.update { current ->
                val mutable = current.toMutableMap()
                remotePresence.forEach { dto ->
                    val member = runCatching { FamilyMemberId.valueOf(dto.member_id) }.getOrNull() ?: return@forEach
                    if (member != owner) {
                        val rtEntry = realtimeLive[member]
                        if (rtEntry != null) {
                            mutable[member] = MemberPresenceStatus(
                                memberId = member,
                                availability = rtEntry.availability,
                                statusNote = rtEntry.statusNote,
                                lastSeenMs = maxOf(rtEntry.updatedAtMs, dto.last_seen_ms)
                            )
                        } else {
                            val freshOnline = dto.is_online && dto.last_seen_ms > 0L && (now - dto.last_seen_ms) <= PRESENCE_TIMEOUT_MS
                            val existing = mutable[member]
                            val bestLastSeen = maxOf(dto.last_seen_ms, existing?.lastSeenMs ?: 0L).takeIf { it > 0L }
                            val keepExistingAvailability = existing != null && existing.isOnline &&
                                existing.lastSeenMs != null && (now - existing.lastSeenMs) <= PRESENCE_TIMEOUT_MS
                            val dtoAvailability = dto.availability?.let { raw ->
                                runCatching { PresenceAvailability.valueOf(raw) }.getOrNull()
                            }
                            val resolvedAvailability = when {
                                keepExistingAvailability -> existing.availability
                                freshOnline -> dtoAvailability?.takeIf { it != PresenceAvailability.OFFLINE }
                                    ?: PresenceAvailability.ONLINE
                                else -> PresenceAvailability.OFFLINE
                            }
                            mutable[member] = MemberPresenceStatus(
                                memberId = member,
                                availability = resolvedAvailability,
                                statusNote = if (keepExistingAvailability) existing.statusNote else dto.status_note,
                                lastSeenMs = bestLastSeen
                            )
                        }
                    }
                }
                mutable
            }
        }

        // 5. Hydrate Parent Settings Grown-Up Logs
        val remoteParentLogs = syncRepo.fetchParentLogs()
        remoteParentLogs.forEach { dto ->
            dao.upsertActivity(
                FamilyActivityEntity(
                    id = dto.id,
                    kind = "PARENT_LOG",
                    title = dto.title,
                    subtitle = dto.subtitle,
                    categoryOrTag = "PARENT",
                    authorId = dto.author_id,
                    votesCount = 1,
                    costEstimate = dto.cost_estimate,
                    targetDateLabel = dto.target_date_label ?: "Adults Only",
                    isCompleted = false,
                    timestampMs = dto.created_at_ms
                )
            )
        }

        // 6. Hydrate Recent Video Call Logs
        val remoteCalls = syncRepo.fetchRecentCallLogs(limit = 20L)
        if (remoteCalls.isNotEmpty()) {
            val fmt = SimpleDateFormat("MMM d • h:mm a", Locale.getDefault())
            val mapped = remoteCalls.map { dto ->
                val names = dto.participants_csv.split(",")
                    .mapNotNull { runCatching { FamilyMemberId.valueOf(it.trim()).displayName }.getOrNull() }
                    .joinToString(", ")
                    .ifBlank { dto.participants_csv }
                val mins = dto.duration_seconds / 60L
                val secs = dto.duration_seconds % 60L
                CallLogEntry(
                    id = dto.id,
                    participantsLabel = names,
                    callTypeLabel = if (dto.is_three_way) "3-Way Video" else "1-on-1 Video",
                    isMissed = false,
                    timestampLabel = fmt.format(Date(dto.started_at_ms)),
                    durationLabel = "%02d:%02d".format(mins, secs)
                )
            }
            _callState.update { it.copy(recentCallLogs = mapped) }
        }
    }

    private fun checkCurrentConnectivity(): Boolean = runCatching {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return@runCatching false
        val network = cm.activeNetwork ?: return@runCatching false
        val caps = cm.getNetworkCapabilities(network) ?: return@runCatching false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            (
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
                )
    }.getOrDefault(false)

    private fun registerConnectivityMonitor() {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        var lastNetworkId: String? = null
        var lastTransportKey: String? = null

        fun transportSignature(caps: NetworkCapabilities): String = buildList {
            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) add("WIFI")
            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) add("CELLULAR")
            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) add("ETHERNET")
            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) add("VPN")
        }.joinToString("+")

        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                val netId = network.toString()
                val switched = lastNetworkId != null && lastNetworkId != netId
                lastNetworkId = netId
                _isOnline.value = true
                if (isAppInForeground || isCallInProgress()) {
                    val owner = _session.value.deviceOwner
                    val (avail, note) = computeEffectiveSelfPresence()
                    if (owner != null) {
                        updateSelfPresence(avail, note)
                    }
                    realtimeSignaling.connectIfConfigured(
                        member = owner,
                        availability = avail,
                        statusNote = note,
                        sendHello = true
                    )
                }
                if (isCallInProgress() && switched) {
                    webRtcEngine.onNetworkChanged()
                }
                triggerSyncNow(expedited = false)
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                val hasInternet = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                val currentlyOnline = hasInternet || checkCurrentConnectivity()
                val currentTransport = transportSignature(networkCapabilities)
                val transportChanged = lastTransportKey != null &&
                    currentTransport.isNotBlank() &&
                    lastTransportKey != currentTransport
                if (currentTransport.isNotBlank()) {
                    lastTransportKey = currentTransport
                }

                if (_isOnline.value != currentlyOnline) {
                    _isOnline.value = currentlyOnline
                    if (currentlyOnline && (isAppInForeground || isCallInProgress())) {
                        val owner = _session.value.deviceOwner
                        val (avail, note) = computeEffectiveSelfPresence()
                        if (owner != null) {
                            updateSelfPresence(avail, note)
                        }
                        realtimeSignaling.connectIfConfigured(
                            member = owner,
                            availability = avail,
                            statusNote = note,
                            sendHello = true
                        )
                        if (isCallInProgress()) {
                            webRtcEngine.onNetworkChanged()
                        }
                        triggerSyncNow(expedited = false)
                    } else if (!currentlyOnline) {
                        updateSelfPresence(PresenceAvailability.OFFLINE, null)
                    }
                } else if (currentlyOnline && transportChanged && isCallInProgress()) {
                    webRtcEngine.onNetworkChanged()
                }
            }

            override fun onLost(network: Network) {
                // Re-verify active default network so switching Wi-Fi <-> Cellular never shows a false offline banner
                val stillConnected = checkCurrentConnectivity()
                _isOnline.value = stillConnected
                if (!stillConnected) {
                    updateSelfPresence(PresenceAvailability.OFFLINE, null)
                    realtimeSignaling.disconnect()
                } else if (isCallInProgress()) {
                    webRtcEngine.onNetworkChanged()
                }
            }
        }
        networkCallback = cb
        runCatching {
            cm.registerDefaultNetworkCallback(cb)
        }.onFailure {
            runCatching {
                val request = NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build()
                cm.registerNetworkCallback(request, cb)
            }
        }
    }

    private fun observeWebRtcDataChannel() {
        viewModelScope.launch {
            webRtcEngine.incomingDataPackets.collect { packet ->
                when (packet) {
                    is WebRtcDataPacket.EmojiBurstPacket -> {
                        val sender = runCatching { FamilyMemberId.valueOf(packet.senderId) }
                            .getOrDefault(FamilyMemberId.ZAYN)
                        spawnEmojiBurst(packet.emoji, sender, broadcast = false)
                    }
                    is WebRtcDataPacket.ArFilterPacket -> {
                        val sender = runCatching { FamilyMemberId.valueOf(packet.senderId) }
                            .getOrNull() ?: return@collect
                        val filter = runCatching { ArFilterType.valueOf(packet.filterName) }
                            .getOrDefault(ArFilterType.NONE)
                        _callState.update { state ->
                            state.copy(
                                participants = state.participants.map {
                                    if (it.memberId == sender) it.copy(activeFilter = filter) else it
                                }
                            )
                        }
                    }
                    is WebRtcDataPacket.ScreenTapPulsePacket -> {
                        val sender = runCatching { FamilyMemberId.valueOf(packet.senderId) }
                            .getOrNull() ?: return@collect
                        _callState.update { it.copy(screenTapPulseMember = sender) }
                        delay(1100)
                        _callState.update { it.copy(screenTapPulseMember = null) }
                    }
                    is WebRtcDataPacket.DrawingStrokePacket -> {
                        val sender = runCatching { FamilyMemberId.valueOf(packet.senderId) }
                            .getOrDefault(FamilyMemberId.ZAYN)
                        val style = runCatching { DoodleBrushStyle.valueOf(packet.brushStyleName) }
                            .getOrDefault(DoodleBrushStyle.NEON_GLOW)
                        _drawingStrokes.update { existing ->
                            (existing + LiveStroke(
                                id = packet.strokeId,
                                author = sender,
                                colorArgb = packet.colorArgb,
                                strokeWidthDp = packet.strokeWidthDp,
                                points = packet.points,
                                brushStyle = style
                            )).takeLast(60)
                        }
                    }
                    is WebRtcDataPacket.DoodleStampPacket -> {
                        val sender = runCatching { FamilyMemberId.valueOf(packet.senderId) }
                            .getOrDefault(FamilyMemberId.ZAYN)
                        _doodleStamps.update { existing ->
                            (existing + ArDoodleStamp(
                                id = packet.stampId,
                                author = sender,
                                emoji = packet.emoji,
                                xFraction = packet.xFraction,
                                yFraction = packet.yFraction,
                                scale = packet.scale,
                                rotationDeg = packet.rotationDeg
                            )).takeLast(32)
                        }
                    }
                    is WebRtcDataPacket.UndoDoodlePacket -> {
                        val sender = runCatching { FamilyMemberId.valueOf(packet.senderId) }.getOrNull()
                        undoLatestByAuthorInternal(sender)
                    }
                    is WebRtcDataPacket.ClearDoodlesPacket -> {
                        _drawingStrokes.value = emptyList()
                        _doodleStamps.value = emptyList()
                    }
                    is WebRtcDataPacket.VideoArGamePacket -> {
                        handleIncomingVideoArGamePacket(packet)
                    }
                    is WebRtcDataPacket.HolyMolyCallVisionPacket -> {
                        handleIncomingHolyMolyCallVisionPacket(packet)
                    }
                }
            }
        }
    }

    private fun observeWebRtcRoomState() {
        viewModelScope.launch {
            webRtcEngine.connectionStatusLabel.collect { statusLabel ->
                _callState.update { it.copy(networkQualityLabel = statusLabel) }
            }
        }
        viewModelScope.launch {
            webRtcEngine.isReconnecting.collect { reconnecting ->
                _callState.update { state ->
                    when {
                        reconnecting && state.phase is CallPhase.Active ->
                            state.copy(phase = CallPhase.Reconnecting("Reconnecting call…"))
                        !reconnecting && state.phase is CallPhase.Reconnecting ->
                            state.copy(phase = CallPhase.Active)
                        else -> state
                    }
                }
            }
        }
        viewModelScope.launch {
            combine(
                webRtcEngine.connectedLiveMembers,
                webRtcEngine.speakingMembers,
                webRtcEngine.videoTracksByMember,
                webRtcEngine.mutedMembers,
                webRtcEngine.isLiveStreamActive
            ) { connected, speaking, tracks, muted, liveActive ->
                WebRtcRoomSnapshot(connected, speaking, tracks, muted, liveActive)
            }.collect { snap ->
                if (!snap.liveActive) return@collect
                val self = _session.value.activeMember ?: FamilyMemberId.MITHUN
                _callState.update { state ->
                    if (state.phase !is CallPhase.Active &&
                        state.phase !is CallPhase.DialingOutgoing &&
                        state.phase !is CallPhase.Reconnecting
                    ) {
                        return@update state
                    }
                    val existingMap = state.participants.associateBy { it.memberId }.toMutableMap()
                    // Update any already-listed participants (including disconnects!)
                    existingMap.keys.toList().forEach { memberId ->
                        val prev = existingMap[memberId] ?: return@forEach
                        val isConn = memberId in snap.connected || memberId == self
                        val isSpk = memberId in snap.speaking
                        val isMutedNow = if (memberId == self) state.isLocalMicMuted else (memberId in snap.muted)
                        val hasCam = if (memberId == self) state.isLocalCameraOn else snap.tracks.containsKey(memberId)
                        existingMap[memberId] = prev.copy(
                            isConnected = isConn,
                            isSpeaking = isSpk && !isMutedNow,
                            audioLevel = if (isMutedNow || !isConn) 0f else if (isSpk) 0.85f else 0.14f,
                            isMuted = isMutedNow,
                            isCameraEnabled = hasCam
                        )
                    }
                    // Add any newly joined remote family members
                    snap.connected.forEach { memberId ->
                        if (!existingMap.containsKey(memberId)) {
                            val isSpk = memberId in snap.speaking
                            val isMutedNow = memberId in snap.muted
                            existingMap[memberId] = CallParticipantState(
                                memberId = memberId,
                                isConnected = true,
                                isSpeaking = isSpk && !isMutedNow,
                                audioLevel = if (isMutedNow) 0f else if (isSpk) 0.85f else 0.14f,
                                isMuted = isMutedNow,
                                isCameraEnabled = snap.tracks.containsKey(memberId)
                            )
                        }
                    }
                    val ordered = existingMap.values.sortedBy { p ->
                        when {
                            p.memberId == self -> 0
                            p.isConnected -> 1
                            else -> 2
                        }
                    }
                    state.copy(participants = ordered)
                }

                // If a new caller joins while WE hold Holy Moly's exclusive camera lock, sync state to them
                val remoteCount = snap.connected.count { it != self }
                if (remoteCount > lastSyncedCallPeerCount) {
                    val vision = _holyMolyInCallVision.value
                    if (vision.ownerMember == self) {
                        viewModelScope.launch {
                            delay(650L)
                            val latest = _holyMolyInCallVision.value
                            if (latest.ownerMember == self) {
                                webRtcEngine.broadcastHolyMolyCallVision(
                                    sender = self,
                                    action = "CLAIM",
                                    owner = self,
                                    claimedAtMs = latest.claimedAtMs,
                                    isConnecting = latest.isConnecting,
                                    isSpeaking = latest.isSpeaking,
                                    liveCaption = latest.liveCaption,
                                    framesSentCount = latest.framesSentCount
                                )
                            }
                        }
                    }
                }
                lastSyncedCallPeerCount = remoteCount
            }
        }
        viewModelScope.launch {
            webRtcEngine.peerDroppedEvents.collect { droppedMember ->
                val self = _session.value.activeMember ?: FamilyMemberId.MITHUN
                if (droppedMember == self) return@collect
                _callState.update { state ->
                    if (state.phase !is CallPhase.Active && state.phase !is CallPhase.Reconnecting) {
                        return@update state
                    }
                    val remaining = state.participants.filterNot { it.memberId == droppedMember }
                    state.copy(participants = remaining)
                }
                // Auto-unlock Holy Moly camera if the caller who owned it left the call
                if (_holyMolyInCallVision.value.ownerMember == droppedMember) {
                    _holyMolyInCallVision.value = HolyMolyInCallVisionState()
                    _uiFeedback.tryEmit("${droppedMember.displayName} left — Holy Moly's camera is unlocked now!")
                } else {
                    _uiFeedback.tryEmit("${droppedMember.displayName} left the call")
                }
            }
        }
        viewModelScope.launch {
            webRtcEngine.roomFullEvents.collect { message ->
                _uiFeedback.tryEmit(message)
                endCallInternal(reason = message, notifyRemote = false)
            }
        }
    }

    private fun observeRealtimePresence() {
        viewModelScope.launch {
            realtimeSignaling.realtimePresenceMap.collect { presenceMap ->
                val owner = _session.value.deviceOwner
                val now = System.currentTimeMillis()
                _memberPresence.update { current ->
                    FamilyMemberId.entries.associateWith { member ->
                        if (member == owner) {
                            current[member] ?: MemberPresenceStatus(member)
                        } else {
                            val rt = presenceMap[member]
                            if (rt != null) {
                                MemberPresenceStatus(
                                    memberId = member,
                                    availability = rt.availability,
                                    statusNote = rt.statusNote,
                                    lastSeenMs = maxOf(rt.updatedAtMs, now)
                                )
                            } else {
                                // Only mark offline if no fresh broadcast ping was heard very recently
                                val prev = current[member] ?: MemberPresenceStatus(member)
                                val heardRecently = prev.lastSeenMs != null && (now - prev.lastSeenMs) < PRESENCE_TIMEOUT_MS
                                if (heardRecently && prev.isOnline) {
                                    prev
                                } else {
                                    prev.copy(
                                        availability = PresenceAvailability.OFFLINE,
                                        statusNote = null
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun observeRealtimeSignaling() {
        viewModelScope.launch {
            realtimeSignaling.incomingSignals.collect { signal ->
                val self = _session.value.activeMember
                val sender = runCatching { FamilyMemberId.valueOf(signal.senderId) }.getOrNull()
                    ?: return@collect
                if (self != null && sender == self) return@collect

                val nowMs = System.currentTimeMillis()
                // Any live non-offline signal from another family member updates their live presence
                if (signal.kind != SupabaseRealtimeSignaling.KIND_PRESENCE_OFFLINE) {
                    val parsedAvail = signal.presenceStatus.takeIf { it.isNotBlank() }?.let {
                        runCatching { PresenceAvailability.valueOf(it) }.getOrNull()
                    }
                    val currentExisting = _memberPresence.value[sender]
                    val resolvedAvail = parsedAvail
                        ?: currentExisting?.availability?.takeIf { it != PresenceAvailability.OFFLINE }
                        ?: PresenceAvailability.ONLINE
                    val resolvedNote = signal.statusNote.takeIf { it.isNotBlank() }
                        ?: if (parsedAvail == null) currentExisting?.statusNote else null
                    updateRemoteMemberPresence(sender, resolvedAvail, resolvedNote, nowMs)
                }

                when (signal.kind) {
                    SupabaseRealtimeSignaling.KIND_PRESENCE_PING -> {
                        if (signal.text == "HELLO" && self != null && (isAppInForeground || isCallInProgress()) && _isOnline.value) {
                            val (avail, note) = computeEffectiveSelfPresence()
                            realtimeSignaling.broadcastPresenceReplyOnly(
                                member = self,
                                availability = avail,
                                statusNote = note
                            )
                        }
                    }
                    SupabaseRealtimeSignaling.KIND_PRESENCE_OFFLINE -> {
                        updateRemoteMemberPresence(
                            member = sender,
                            availability = PresenceAvailability.OFFLINE,
                            statusNote = null,
                            timestampMs = signal.timestampMs.takeIf { it > 0L } ?: nowMs
                        )
                    }
                    SupabaseRealtimeSignaling.KIND_CALL_INVITE -> {
                        val targets = signal.targetIdsCsv.split(",").map { it.trim() }
                        val isForMe = self == null || targets.contains(self.name)
                        val normalizedRoom = signal.roomName.ifBlank { activeWebRtcRoomName() }
                        val isStaleInvite = signal.timestampMs > 0L && (nowMs - signal.timestampMs) > 25_000L
                        val justEndedSameRoom = normalizedRoom == lastEndedRoomName && (nowMs - lastEndedAtMs) < 5_000L
                        if (isForMe && !isStaleInvite && !justEndedSameRoom && _callState.value.phase is CallPhase.Idle) {
                            telecomManager.postLockScreenIncomingCallNotification(
                                caller = sender,
                                isThreeWay = signal.isThreeWay,
                                videoEnabled = signal.videoEnabled,
                                quietHoursActive = _session.value.quietHoursEnabled
                            )
                            _callState.update {
                                it.copy(
                                    roomName = normalizedRoom,
                                    isVoiceCallMode = !signal.videoEnabled,
                                    isLocalCameraOn = signal.videoEnabled,
                                    phase = CallPhase.RingingIncoming(
                                        caller = sender,
                                        isThreeWay = signal.isThreeWay,
                                        roomName = normalizedRoom,
                                        videoEnabled = signal.videoEnabled
                                    )
                                )
                            }
                        }
                    }
                    SupabaseRealtimeSignaling.KIND_CALL_DECLINE -> {
                        val currentPhase = _callState.value.phase
                        val sameRoom = signal.roomName.isBlank() || signal.roomName == _callState.value.roomName
                        if (sameRoom && (currentPhase is CallPhase.DialingOutgoing || currentPhase is CallPhase.Active)) {
                            _uiFeedback.tryEmit("${sender.displayName} couldn't answer right now")
                            val otherRemoteConnected = webRtcEngine.connectedLiveMembers.value
                                .any { it != self && it != sender }
                            val isSoloCallToDecliner = _callState.value.participants.size <= 2
                            if (!otherRemoteConnected && isSoloCallToDecliner) {
                                endCallInternal("${sender.displayName} declined the call", notifyRemote = false)
                            }
                        }
                    }
                    SupabaseRealtimeSignaling.KIND_CALL_END -> {
                        val ringing = _callState.value.phase as? CallPhase.RingingIncoming
                        if (ringing != null && ringing.caller == sender) {
                            telecomManager.cancelIncomingCallNotification()
                            _callState.update { it.copy(phase = CallPhase.Idle) }
                            _uiFeedback.tryEmit("${sender.displayName} cancelled the call")
                        }
                    }
                    SupabaseRealtimeSignaling.KIND_HEARTBEAT -> {
                        _heartbeatBanner.value = HeartbeatBannerAlert(
                            sender = sender,
                            message = signal.text.ifBlank { "Thinking of you!" },
                            isSafetyAlert = signal.isSafetyAlert,
                            timestampMs = signal.timestampMs.takeIf { it > 0L } ?: System.currentTimeMillis()
                        )
                        speakHelper(
                            english = "${sender.displayName} sent a heartbeat: ${signal.text}",
                            malayalam = "${sender.displayName} സന്ദേശം അയച്ചു: ${signal.text}"
                        )
                    }
                    SupabaseRealtimeSignaling.KIND_CHAT_MESSAGE -> {
                        if (signal.messageId.isBlank() || (signal.text.isBlank() && signal.mediaUrl.isBlank())) return@collect
                        viewModelScope.launch(Dispatchers.IO) {
                            val existing = dao.getMessageById(signal.messageId)
                            val encrypted = keystore.encryptMessageForLocalVault(signal.text)
                            dao.upsertMessage(
                                EncryptedMessageEntity(
                                    id = signal.messageId,
                                    threadId = signal.threadId.ifBlank { "family_group" },
                                    senderId = sender.name,
                                    recipientIdsCsv = signal.targetIdsCsv.ifBlank { activeSlotsCsv() },
                                    ciphertextPayload = encrypted.first,
                                    ivBase64 = encrypted.second,
                                    decryptedPreview = signal.text,
                                    messageType = signal.messageType.ifBlank { MessageType.TEXT.name },
                                    mediaLocalPath = existing?.mediaLocalPath,
                                    mediaRemoteUrl = signal.mediaUrl.ifBlank { existing?.mediaRemoteUrl },
                                    reactionEmoji = existing?.reactionEmoji,
                                    deliveryStatus = DeliveryStatus.DELIVERED.name,
                                    readByCsv = sender.name,
                                    timestampMs = signal.timestampMs.takeIf { it > 0L } ?: System.currentTimeMillis()
                                )
                            )
                        }
                    }
                    SupabaseRealtimeSignaling.KIND_PROFILE_UPDATE -> {
                        viewModelScope.launch(Dispatchers.IO) {
                            val existing = dao.getAllProfiles().firstOrNull { it.memberId == sender.name }
                                ?: return@launch
                            dao.upsertProfile(
                                existing.copy(
                                    badgeElement = signal.comicStyle.ifBlank { existing.badgeElement },
                                    customPhotoUri = signal.mediaUrl.ifBlank { existing.customPhotoUri }
                                )
                            )
                        }
                    }
                    SupabaseRealtimeSignaling.KIND_MESSAGE_REACTION -> {
                        if (signal.messageId.isBlank()) return@collect
                        viewModelScope.launch(Dispatchers.IO) {
                            dao.updateMessageReaction(signal.messageId, signal.text.ifBlank { null })
                        }
                    }
                    SupabaseRealtimeSignaling.KIND_PARENT_LOG -> {
                        if (signal.messageId.isBlank() || signal.text.isBlank()) return@collect
                        viewModelScope.launch(Dispatchers.IO) {
                            dao.upsertActivity(
                                FamilyActivityEntity(
                                    id = signal.messageId,
                                    kind = "PARENT_LOG",
                                    title = signal.text,
                                    subtitle = signal.comicStyle,
                                    categoryOrTag = "PARENT",
                                    authorId = sender.name,
                                    votesCount = 1,
                                    costEstimate = signal.dateKey.ifBlank { null },
                                    targetDateLabel = "Adults Only",
                                    isCompleted = false,
                                    timestampMs = signal.timestampMs.takeIf { it > 0L } ?: System.currentTimeMillis()
                                )
                            )
                        }
                    }
                    SupabaseRealtimeSignaling.KIND_XOXO_STATE -> {
                        if (signal.text.isBlank()) return@collect
                        val incoming = runCatching {
                            json.decodeFromString<XoxoGameState>(signal.text)
                        }.getOrNull() ?: return@collect
                        val current = _xoxoState.value
                        if (incoming.lastUpdatedMs >= current.lastUpdatedMs) {
                            _xoxoState.value = incoming.copy(playMode = XoxoPlayMode.LIVE_TWO_PHONES)
                        }
                    }
                    SupabaseRealtimeSignaling.KIND_PLAY_HUB_STATE -> {
                        if (signal.text.isBlank()) return@collect
                        val incoming = runCatching {
                            json.decodeFromString<LivePlayHubState>(signal.text)
                        }.getOrNull() ?: return@collect
                        if (incoming.updatedAtMs >= _playHubState.value.updatedAtMs) {
                            _playHubState.value = incoming
                        }
                    }
                    SupabaseRealtimeSignaling.KIND_PLAY_HUB_SYNC_REQ -> {
                        val self = _session.value.deviceOwner ?: _session.value.activeMember ?: FamilyMemberId.MITHUN
                        if (sender == self) return@collect
                        respondToPlayHubSyncRequest(self)
                    }
                    SupabaseRealtimeSignaling.KIND_SNAP_ROPE_STATE -> {
                        if (signal.text.isBlank()) return@collect
                        val incoming = runCatching {
                            json.decodeFromString<SnapRopeGameState>(signal.text)
                        }.getOrNull() ?: return@collect
                        val current = _snapRopeState.value
                        if (incoming.lastUpdatedMs >= current.lastUpdatedMs) {
                            snapRopeSimJob?.cancel()
                            _snapRopeState.value = incoming.copy(liveMode = true)
                            if (incoming.phase != SnapRopeTurnPhase.AIMING) {
                                _remoteSnapRopeAim.value = null
                            }
                        }
                    }
                    SupabaseRealtimeSignaling.KIND_SNAP_ROPE_AIM -> {
                        if (signal.text.isBlank()) return@collect
                        val incoming = runCatching {
                            json.decodeFromString<SnapRopeAimUpdate>(signal.text)
                        }.getOrNull() ?: return@collect
                        val self = _session.value.deviceOwner ?: _session.value.activeMember
                        if (incoming.member != self) {
                            _remoteSnapRopeAim.value = if (incoming.x == null || incoming.y == null) null else incoming
                        }
                    }
                    SupabaseRealtimeSignaling.KIND_SKY_CATCH_STATE -> {
                        if (signal.text.isBlank()) return@collect
                        val incoming = runCatching {
                            json.decodeFromString<SkyCatchLiveState>(signal.text)
                        }.getOrNull() ?: return@collect
                        val current = _skyCatchState.value
                        if (incoming.matchId > current.matchId) {
                            _skyCatchRemoteRockets.value = emptyMap()
                            _skyCatchState.value = incoming
                        } else if (incoming.matchId == current.matchId) {
                            val mergedScores = (current.scoreByMember.keys + incoming.scoreByMember.keys)
                                .associateWith { key ->
                                    maxOf(current.scoreByMember[key] ?: 0, incoming.scoreByMember[key] ?: 0)
                                }
                            val total = mergedScores.values.sum()
                            val incomingNewer = incoming.lastUpdatedMs >= current.lastUpdatedMs
                            val anyGameOver = current.phase == SkyCatchLivePhase.GAME_OVER ||
                                incoming.phase == SkyCatchLivePhase.GAME_OVER
                            val resolvedLives = when {
                                anyGameOver -> 0
                                incomingNewer -> incoming.lives
                                else -> current.lives
                            }
                            val resolvedPhase = when {
                                anyGameOver -> SkyCatchLivePhase.GAME_OVER
                                incomingNewer -> incoming.phase
                                else -> current.phase
                            }
                            _skyCatchState.value = current.copy(
                                phase = resolvedPhase,
                                scoreByMember = mergedScores,
                                bestFamilyScore = maxOf(current.bestFamilyScore, incoming.bestFamilyScore, total),
                                lives = resolvedLives,
                                level = (1 + total / 140).coerceAtMost(10),
                                starsCaught = maxOf(current.starsCaught, incoming.starsCaught),
                                maxCombo = maxOf(current.maxCombo, incoming.maxCombo),
                                lastUpdatedMs = maxOf(current.lastUpdatedMs, incoming.lastUpdatedMs)
                            )
                        }
                    }
                    SupabaseRealtimeSignaling.KIND_SKY_CATCH_POS -> {
                        if (signal.text.isBlank()) return@collect
                        val incoming = runCatching {
                            json.decodeFromString<SkyCatchRocketUpdate>(signal.text)
                        }.getOrNull() ?: return@collect
                        val self = _session.value.deviceOwner ?: _session.value.activeMember
                        if (incoming.member != self && incoming.matchId == _skyCatchState.value.matchId) {
                            _skyCatchRemoteRockets.update { it + (incoming.member to incoming.rocketX.coerceIn(0.11f, 0.89f)) }
                            if (incoming.score > (_skyCatchState.value.scoreByMember[incoming.member.name] ?: 0)) {
                                _skyCatchState.update { prev ->
                                    val nextScores = prev.scoreByMember + (incoming.member.name to incoming.score)
                                    val total = nextScores.values.sum()
                                    prev.copy(
                                        scoreByMember = nextScores,
                                        bestFamilyScore = maxOf(prev.bestFamilyScore, total),
                                        level = (1 + total / 140).coerceAtMost(10)
                                    )
                                }
                            }
                        }
                    }
                    SupabaseRealtimeSignaling.KIND_ISLAND_STATE -> {
                        if (signal.text.isBlank()) return@collect
                        val incoming = runCatching {
                            json.decodeFromString<HolyMolyIslandState>(signal.text)
                        }.getOrNull() ?: return@collect
                        val current = _islandState.value
                        if (incoming.lastUpdatedMs >= current.lastUpdatedMs) {
                            _islandState.value = incoming
                            cacheIslandState(incoming)
                        }
                    }
                    SupabaseRealtimeSignaling.KIND_ISLAND_FIREWORK -> {
                        if (signal.text.isBlank()) return@collect
                        val incoming = runCatching {
                            json.decodeFromString<IslandFireworkEvent>(signal.text)
                        }.getOrNull() ?: return@collect
                        _latestIslandFirework.value = incoming
                    }
                    SupabaseRealtimeSignaling.KIND_HOLY_MOLY_MEMORY -> {
                        if (signal.text.isBlank()) return@collect
                        val incoming = runCatching {
                            json.decodeFromString<HolyMolyMemoryState>(signal.text)
                        }.getOrNull() ?: return@collect
                        val merged = mergeHolyMolyMemory(_holyMolyMemory.value, incoming)
                        _holyMolyMemory.value = merged
                        cacheHolyMolyMemory(merged)
                    }
                    SupabaseRealtimeSignaling.KIND_TREASURE_TRAIL -> {
                        if (signal.text.isBlank()) return@collect
                        val incoming = runCatching {
                            json.decodeFromString<TreasureTrailState>(signal.text)
                        }.getOrNull() ?: return@collect
                        if (incoming.lastUpdatedMs >= _treasureTrailState.value.lastUpdatedMs) {
                            val synced = TreasureTrailEngine.ensurePlayersSynced(incoming, _familyUnit.value)
                            _treasureTrailState.value = synced
                            cacheTreasureTrailState(synced)
                        }
                    }
                    SupabaseRealtimeSignaling.KIND_SHOW_DISCOVER -> {
                        if (signal.text.isBlank()) return@collect
                        val incoming = runCatching {
                            json.decodeFromString<ShowAndDiscoverState>(signal.text)
                        }.getOrNull() ?: return@collect
                        if (incoming.lastUpdatedMs >= _showDiscoverState.value.lastUpdatedMs) {
                            _showDiscoverState.value = incoming
                            cacheShowDiscoverState(incoming)
                        }
                    }
                }
            }
        }
    }

    private fun isCallInProgress(): Boolean {
        val p = _callState.value.phase
        return p !is CallPhase.Idle && p !is CallPhase.Ended
    }

    private fun computeEffectiveSelfPresence(): Pair<PresenceAvailability, String?> {
        if (!_isOnline.value) return PresenceAvailability.OFFLINE to null
        if (isCallInProgress()) {
            val label = if (_callState.value.isVoiceCallMode) "Voice call" else "Video call"
            return PresenceAvailability.BUSY to label
        }
        if (_isWalkieRecording.value) {
            return PresenceAvailability.BUSY to "On radio"
        }
        if (!isAppInForeground) {
            return PresenceAvailability.AWAY to "Away"
        }
        val manual = _manualPresenceChoice.value
        if (manual == PresenceAvailability.BUSY) return PresenceAvailability.BUSY to "Busy"
        if (manual == PresenceAvailability.AWAY) return PresenceAvailability.AWAY to "Away"
        val idleMs = System.currentTimeMillis() - lastUserInteractionMs.get()
        if (idleMs >= IDLE_AWAY_TIMEOUT_MS) {
            return PresenceAvailability.AWAY to "Away"
        }
        return PresenceAvailability.ONLINE to null
    }

    fun setMyPresenceAvailability(availability: PresenceAvailability) {
        if (availability == PresenceAvailability.OFFLINE) return
        lastUserInteractionMs.set(System.currentTimeMillis())
        _manualPresenceChoice.value = availability
        publishSelfPresenceNow(isHello = false)
        _uiFeedback.tryEmit("Status set to ${availability.label}")
    }

    fun cycleMyPresenceAvailability() {
        val next = when (_manualPresenceChoice.value) {
            PresenceAvailability.ONLINE -> PresenceAvailability.AWAY
            PresenceAvailability.AWAY -> PresenceAvailability.BUSY
            else -> PresenceAvailability.ONLINE
        }
        setMyPresenceAvailability(next)
    }

    fun recordUserInteraction() {
        val wasAutoAway = _manualPresenceChoice.value == PresenceAvailability.ONLINE &&
            (System.currentTimeMillis() - lastUserInteractionMs.get()) >= IDLE_AWAY_TIMEOUT_MS
        lastUserInteractionMs.set(System.currentTimeMillis())
        if (wasAutoAway) {
            publishSelfPresenceNow(isHello = false)
        }
    }

    private fun publishSelfPresenceNow(isHello: Boolean = false) {
        val owner = _session.value.deviceOwner ?: return
        val (avail, note) = computeEffectiveSelfPresence()
        updateSelfPresence(avail, note)
        if (_isOnline.value && (isAppInForeground || isCallInProgress())) {
            realtimeSignaling.trackPresence(
                member = owner,
                availability = avail,
                statusNote = note,
                isHello = isHello
            )
            val now = System.currentTimeMillis()
            viewModelScope.launch(Dispatchers.IO) {
                syncRepo.upsertPresence(
                    member = owner,
                    isOnline = avail != PresenceAvailability.OFFLINE,
                    nowMs = now,
                    availability = avail.name,
                    statusNote = note
                )
            }
        }
    }

    private fun startPresenceLoop() {
        presenceLoopJob?.cancel()
        presenceLoopJob = viewModelScope.launch {
            var lastLoopMember: FamilyMemberId? = null
            var lastLoopAvail: PresenceAvailability? = null
            var lastLoopNote: String? = null
            var lastDbUpsertMs = 0L
            while (true) {
                runCatching {
                    val onlineNow = checkCurrentConnectivity()
                    if (_isOnline.value != onlineNow) {
                        _isOnline.value = onlineNow
                    }
                    val owner = _session.value.deviceOwner
                    val now = System.currentTimeMillis()
                    val (selfAvail, selfNote) = computeEffectiveSelfPresence()
                    if (owner != null && (isAppInForeground || isCallInProgress()) && onlineNow) {
                        updateSelfPresence(selfAvail, selfNote)
                        val stateChanged = owner != lastLoopMember ||
                            selfAvail != lastLoopAvail ||
                            selfNote != lastLoopNote
                        val needsReconnect = !realtimeSignaling.isSubscribed.value
                        if (stateChanged || needsReconnect) {
                            realtimeSignaling.trackPresence(
                                member = owner,
                                availability = selfAvail,
                                statusNote = selfNote,
                                isHello = lastLoopMember == null
                            )
                            lastLoopMember = owner
                            lastLoopAvail = selfAvail
                            lastLoopNote = selfNote
                        }
                        if (stateChanged || (now - lastDbUpsertMs) >= 45_000L) {
                            lastDbUpsertMs = now
                            viewModelScope.launch(Dispatchers.IO) {
                                runCatching {
                                    syncRepo.upsertPresence(owner, isOnline = true, nowMs = now)
                                }
                            }
                        }
                    }
                    // Keep Realtime Presence authoritative; expire stale broadcast-only pings after 35s
                    val rtLive = realtimeSignaling.realtimePresenceMap.value
                    _memberPresence.update { current ->
                        current.mapValues { (member, status) ->
                            if (member == owner) {
                                status.copy(
                                    availability = if ((isAppInForeground || isCallInProgress()) && onlineNow) {
                                        selfAvail
                                    } else if (onlineNow) {
                                        PresenceAvailability.AWAY
                                    } else {
                                        PresenceAvailability.OFFLINE
                                    },
                                    statusNote = selfNote,
                                    lastSeenMs = if (onlineNow) now else status.lastSeenMs
                                )
                            } else if (rtLive.containsKey(member)) {
                                val entry = rtLive[member]!!
                                status.copy(
                                    availability = entry.availability,
                                    statusNote = entry.statusNote,
                                    lastSeenMs = now
                                )
                            } else if (status.isOnline && status.lastSeenMs != null && (now - status.lastSeenMs) > PRESENCE_TIMEOUT_MS) {
                                status.copy(availability = PresenceAvailability.OFFLINE, statusNote = null)
                            } else {
                                status
                            }
                        }
                    }
                }
                delay(15_000L)
            }
        }
    }

    private fun updateSelfPresence(availability: PresenceAvailability, note: String?) {
        val owner = _session.value.deviceOwner ?: return
        val now = System.currentTimeMillis()
        _memberPresence.update { current ->
            val prev = current[owner] ?: MemberPresenceStatus(owner)
            current + (owner to prev.copy(
                availability = availability,
                statusNote = note,
                lastSeenMs = if (availability != PresenceAvailability.OFFLINE) now else (prev.lastSeenMs ?: now)
            ))
        }
    }

    private fun updateRemoteMemberPresence(
        member: FamilyMemberId,
        availability: PresenceAvailability,
        statusNote: String?,
        timestampMs: Long
    ) {
        _memberPresence.update { current ->
            current + (member to MemberPresenceStatus(
                memberId = member,
                availability = availability,
                statusNote = statusNote,
                lastSeenMs = timestampMs
            ))
        }
    }

    fun onAppForegrounded() {
        isAppInForeground = true
        lastUserInteractionMs.set(System.currentTimeMillis())
        val onlineNow = checkCurrentConnectivity()
        _isOnline.value = onlineNow
        val owner = _session.value.deviceOwner
        val (avail, note) = computeEffectiveSelfPresence()
        if (owner != null) {
            updateSelfPresence(avail, note)
        }
        if (onlineNow) {
            realtimeSignaling.connectIfConfigured(
                member = owner,
                availability = avail,
                statusNote = note,
                sendHello = owner != null
            )
            if (owner != null) {
                realtimeSignaling.broadcastPlayHubSyncRequest(owner)
            }
            viewModelScope.launch(Dispatchers.IO) {
                runCatching {
                    if (owner != null) {
                        syncRepo.upsertPresence(
                            member = owner,
                            isOnline = true,
                            nowMs = System.currentTimeMillis(),
                            availability = avail.name,
                            statusNote = note
                        )
                    }
                    flushPendingOfflineMessages()
                    hydrateFromSupabase()
                }
            }
        }
    }

    fun onAppBackgrounded() {
        isAppInForeground = false
        val owner = _session.value.deviceOwner
        // Keep Realtime & Busy presence active if the family is currently in a live video/voice call
        if (isCallInProgress()) {
            publishSelfPresenceNow(isHello = false)
            return
        }
        if (owner != null) {
            updateSelfPresence(PresenceAvailability.AWAY, "Away")
            viewModelScope.launch(Dispatchers.IO) {
                runCatching {
                    syncRepo.upsertPresence(
                        member = owner,
                        isOnline = false,
                        nowMs = System.currentTimeMillis(),
                        availability = PresenceAvailability.AWAY.name,
                        statusNote = "Away"
                    )
                }
            }
        }
        // Cleanly broadcast Away and close Realtime WebSocket before Android suspends idle sockets
        realtimeSignaling.disconnectGracefully(
            offlineMember = owner,
            finalAvailability = PresenceAvailability.AWAY
        )
    }

    // --- Supabase Username & Password Authentication ---

    fun clearLoginError() {
        if (_loginUiState.value.errorMessage != null) {
            _loginUiState.update { it.copy(errorMessage = null) }
        }
    }

    private fun activeWebRtcRoomName(): String = _familyUnit.value.webRtcRoomName()

    private fun activeSlotsCsv(): String = _familyUnit.value.activeSlots.joinToString(",") { it.name }

    private fun islandCacheKey(familyId: String = _familyUnit.value.familyId): String =
        if (familyId == FamilyUnit.LEGACY_FAMILY_ID) KEY_ISLAND_STATE_CACHE else "${familyId}_$KEY_ISLAND_STATE_CACHE"

    private fun holyMolyMemoryCacheKey(familyId: String = _familyUnit.value.familyId): String =
        if (familyId == FamilyUnit.LEGACY_FAMILY_ID) KEY_HOLY_MOLY_MEMORY_CACHE else "${familyId}_$KEY_HOLY_MOLY_MEMORY_CACHE"

    private fun treasureTrailCacheKey(familyId: String = _familyUnit.value.familyId): String =
        if (familyId == FamilyUnit.LEGACY_FAMILY_ID) KEY_TREASURE_TRAIL_CACHE else "${familyId}_$KEY_TREASURE_TRAIL_CACHE"

    private fun showDiscoverCacheKey(familyId: String = _familyUnit.value.familyId): String =
        if (familyId == FamilyUnit.LEGACY_FAMILY_ID) KEY_SHOW_DISCOVER_CACHE else "${familyId}_$KEY_SHOW_DISCOVER_CACHE"

    private fun loadCachedFamilyUnit(): FamilyUnit {
        val raw = devicePrefs.getString(KEY_FAMILY_UNIT_JSON, null) ?: return FamilyUnit.legacyDefault()
        return runCatching { json.decodeFromString<FamilyUnit>(raw) }
            .getOrNull()
            ?.takeIf { it.members.isNotEmpty() }
            ?: FamilyUnit.legacyDefault()
    }

    private fun loadLocalPinHashes(): MutableMap<String, String> {
        val raw = devicePrefs.getString(KEY_LOCAL_PIN_HASHES, null) ?: return mutableMapOf()
        return runCatching { json.decodeFromString<Map<String, String>>(raw).toMutableMap() }
            .getOrDefault(mutableMapOf())
    }

    private fun saveLocalPinHash(familyId: String, slot: FamilyMemberId, pin: String) {
        val map = loadLocalPinHashes()
        map["$familyId:${slot.name}"] = FamilyUnitValidator.hashLocalPin(familyId, slot, pin)
        runCatching { json.encodeToString<Map<String, String>>(map) }.getOrNull()?.let { encoded ->
            devicePrefs.edit().putString(KEY_LOCAL_PIN_HASHES, encoded).apply()
        }
    }

    private fun verifyLocalPinHash(familyId: String, slot: FamilyMemberId, pin: String): Boolean {
        val stored = loadLocalPinHashes()["$familyId:${slot.name}"] ?: return false
        return stored == FamilyUnitValidator.hashLocalPin(familyId, slot, pin)
    }

    private fun saveActiveSessionToken(token: String?) {
        val clean = token?.trim()?.ifBlank { null }
        syncRepo.setActiveSessionToken(clean)
        devicePrefs.edit().apply {
            if (clean != null) putString(KEY_FAMILY_SESSION_TOKEN, clean)
            else remove(KEY_FAMILY_SESSION_TOKEN)
        }.apply()
    }

    private fun applyActiveFamilyUnit(unit: FamilyUnit, resetMemoryAndIsland: Boolean) {
        runCatching { json.encodeToString(unit) }.getOrNull()?.let { encoded ->
            devicePrefs.edit().putString(KEY_FAMILY_UNIT_JSON, encoded).apply()
        }
        _familyUnit.value = unit
        syncRepo.setActiveFamilyId(unit.familyId)
        realtimeSignaling.setActiveFamilyChannel(unit.realtimeChannelName())
        _session.update {
            it.copy(
                familyId = unit.familyId,
                familyName = unit.familyName
            )
        }
        _callState.update { it.copy(roomName = unit.webRtcRoomName()) }
        viewModelScope.launch(Dispatchers.IO) {
            val existingById = dao.getAllProfiles().associateBy { it.memberId }
            unit.members.forEach { member ->
                val existing = existingById[member.slot.name]
                dao.upsertProfile(
                    UserProfileEntity(
                        memberId = member.slot.name,
                        displayName = member.displayName,
                        roleLabel = member.callSign.ifBlank { member.role.label },
                        customPhotoUri = existing?.customPhotoUri,
                        badgeElement = existing?.badgeElement ?: BadgeElement.STARLIGHT.name,
                        haloColorHex = member.haloHex,
                        deviceKeyAlias = existing?.deviceKeyAlias ?: "kinnest_device_${member.slot.name.lowercase()}",
                        devicePublicFingerprint = existing?.devicePublicFingerprint ?: "",
                        isDeviceTrusted = existing?.isDeviceTrusted ?: true,
                        biometricEnabled = existing?.biometricEnabled ?: member.role.isParent
                    )
                )
            }
        }
        if (resetMemoryAndIsland) {
            val freshIsland = loadCachedIslandState(unit.familyId)
            _islandState.value = freshIsland
            val freshMemory = loadCachedHolyMolyMemory(unit.familyId, unit)
            _holyMolyMemory.value = freshMemory
            _treasureTrailState.value = loadCachedTreasureTrailState(unit.familyId, unit)
            _showDiscoverState.value = loadCachedShowDiscoverState(unit.familyId)
        } else {
            _treasureTrailState.value = TreasureTrailEngine.ensurePlayersSynced(_treasureTrailState.value, unit)
        }
    }

    private fun assignDeterministicSlots(drafts: List<FamilyMemberDraft>): List<FamilyMemberDraft> {
        val used = mutableSetOf<FamilyMemberId>()
        return drafts.map { draft ->
            val resolvedSlot = draft.slot?.takeIf { it !in used } ?: when (draft.role) {
                FamilyRole.FATHER -> listOf(FamilyMemberId.MITHUN, FamilyMemberId.MAFITHA).firstOrNull { it !in used }
                FamilyRole.MOTHER -> listOf(FamilyMemberId.MAFITHA, FamilyMemberId.MITHUN).firstOrNull { it !in used }
                FamilyRole.KID -> FamilyMemberId.KID_SLOTS.firstOrNull { it !in used }
            }
            if (resolvedSlot != null) used.add(resolvedSlot)
            draft.copy(slot = resolvedSlot)
        }
    }

    private fun legacyUsernameForSlot(slot: FamilyMemberId): String = when (slot) {
        FamilyMemberId.MITHUN -> "mithun"
        FamilyMemberId.MAFITHA -> "mafitha"
        FamilyMemberId.ZAYN -> "zayn"
        else -> slot.name.lowercase()
    }

    fun clearFamilyOnboardingState() {
        _familyOnboardingState.value = FamilyOnboardingUiState()
    }

    fun createNewFamilyUnit(
        familyName: String,
        drafts: List<FamilyMemberDraft>,
        signInSlot: FamilyMemberId? = null,
        onSuccess: () -> Unit = {}
    ) {
        val slottedDrafts = assignDeterministicSlots(drafts)
        when (val validation = FamilyUnitValidator.validateRoster(familyName, slottedDrafts)) {
            is FamilyUnitValidationResult.Invalid -> {
                _familyOnboardingState.update { it.copy(isLoading = false, errorMessage = validation.message) }
                return
            }
            FamilyUnitValidationResult.Valid -> Unit
        }
        if (_familyOnboardingState.value.isLoading) return
        _familyOnboardingState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            var issuedToken: String? = null
            val resolvedUnit = when (val rpc = syncRepo.createFamilyUnit(familyName.trim(), slottedDrafts)) {
                is FamilyUnitRpcResult.Success -> {
                    issuedToken = rpc.data.sessionToken
                    rpc.data.unit
                }
                is FamilyUnitRpcResult.RpcUnavailable -> {
                    val famId = "fam_${UUID.randomUUID().toString().replace("-", "").take(12)}"
                    val now = System.currentTimeMillis()
                    val members = slottedDrafts.mapNotNull { d ->
                        val slot = d.slot ?: return@mapNotNull null
                        FamilyMemberProfile(
                            slot = slot,
                            role = d.role,
                            displayName = d.displayName.trim(),
                            callSign = d.callSign.trim().ifBlank { d.role.label },
                            haloHex = FamilyUnit.defaultHaloHexFor(slot),
                            hasPin = true,
                            isChild = !d.role.isParent
                        )
                    }
                    FamilyUnit(
                        familyId = famId,
                        familyName = familyName.trim(),
                        inviteCode = FamilyUnitValidator.generateInviteCode(),
                        inviteExpiresAtMs = now + 7L * 24L * 60L * 60L * 1000L,
                        members = members,
                        createdAtMs = now,
                        isCloudSynced = false
                    )
                }
                is FamilyUnitRpcResult.Failure -> {
                    _familyOnboardingState.update { it.copy(isLoading = false, errorMessage = rpc.reason) }
                    return@launch
                }
            }
            saveActiveSessionToken(issuedToken)
            slottedDrafts.forEach { d ->
                val slot = d.slot ?: return@forEach
                saveLocalPinHash(resolvedUnit.familyId, slot, d.pin)
            }
            applyActiveFamilyUnit(resolvedUnit, resetMemoryAndIsland = true)
            val loginSlot = signInSlot?.takeIf { it in resolvedUnit.activeSlots }
                ?: resolvedUnit.parents.firstOrNull()?.slot
                ?: resolvedUnit.activeSlots.first()
            assignThisDeviceToMember(loginSlot)
            _familyOnboardingState.value = FamilyOnboardingUiState(
                isLoading = false,
                errorMessage = null,
                lastCreatedInviteCode = resolvedUnit.inviteCode
            )
            _uiFeedback.tryEmit("Welcome ${resolvedUnit.familyName}! Code: ${resolvedUnit.inviteCode}")
            withContext(Dispatchers.Main) { onSuccess() }
        }
    }

    fun lookupFamilyByInviteCode(code: String) {
        val clean = code.trim().uppercase()
        if (clean.length < 4) {
            _familyOnboardingState.update { it.copy(isLoading = false, errorMessage = "Enter a valid invite code") }
            return
        }
        val current = _familyUnit.value
        if (current.inviteCode.equals(clean, ignoreCase = true)) {
            _familyOnboardingState.update { it.copy(isLoading = false, errorMessage = null, lookedUpFamily = current) }
            return
        }
        _familyOnboardingState.update { it.copy(isLoading = true, errorMessage = null, lookedUpFamily = null) }
        viewModelScope.launch {
            when (val rpc = syncRepo.lookupFamilyByInviteCode(clean)) {
                is FamilyUnitRpcResult.Success -> {
                    if (rpc.data != null) {
                        _familyOnboardingState.update {
                            it.copy(isLoading = false, errorMessage = null, lookedUpFamily = rpc.data)
                        }
                    } else {
                        _familyOnboardingState.update {
                            it.copy(isLoading = false, errorMessage = "Invite code not found or expired")
                        }
                    }
                }
                is FamilyUnitRpcResult.RpcUnavailable -> {
                    if (clean == FamilyUnit.LEGACY_INVITE_CODE) {
                        _familyOnboardingState.update {
                            it.copy(isLoading = false, errorMessage = null, lookedUpFamily = FamilyUnit.legacyDefault())
                        }
                    } else {
                        _familyOnboardingState.update {
                            it.copy(isLoading = false, errorMessage = "Cloud sync offline — check invite code later")
                        }
                    }
                }
                is FamilyUnitRpcResult.Failure -> {
                    _familyOnboardingState.update { it.copy(isLoading = false, errorMessage = rpc.reason) }
                }
            }
        }
    }

    fun joinFamilyAsSlot(
        family: FamilyUnit,
        slot: FamilyMemberId,
        pin: String,
        newMemberDraft: FamilyMemberDraft? = null,
        onSuccess: () -> Unit = {}
    ) {
        val cleanPin = pin.trim()
        if (!FamilyUnitValidator.isValidPin(cleanPin)) {
            _familyOnboardingState.update { it.copy(isLoading = false, errorMessage = "PIN must be 4–6 digits") }
            return
        }
        _familyOnboardingState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            var issuedToken: String? = null
            val targetUnit: FamilyUnit = if (newMemberDraft == null) {
                var refreshedUnit: FamilyUnit = family
                val pinOk = when (val authRpc = syncRepo.authenticateFamilyMember(family.familyId, slot, cleanPin)) {
                    is FamilyUnitRpcResult.Success -> {
                        if (authRpc.data.ok) {
                            issuedToken = authRpc.data.sessionToken
                            authRpc.data.familyUnit?.let { refreshedUnit = it }
                            true
                        } else {
                            false
                        }
                    }
                    is FamilyUnitRpcResult.RpcUnavailable -> {
                        when (val rpc = syncRepo.verifyFamilyMemberPin(family.familyId, slot, cleanPin)) {
                            is FamilyUnitRpcResult.Success -> rpc.data
                            is FamilyUnitRpcResult.RpcUnavailable -> {
                                if (verifyLocalPinHash(family.familyId, slot, cleanPin)) {
                                    true
                                } else if (family.isLegacyDefault() && syncRepo.isSupabaseConfigured()) {
                                    val legacy = syncRepo.verifyFamilyLogin(legacyUsernameForSlot(slot), cleanPin)
                                    legacy is FamilyLoginResult.Success
                                } else {
                                    false
                                }
                            }
                            is FamilyUnitRpcResult.Failure -> {
                                _familyOnboardingState.update { it.copy(isLoading = false, errorMessage = rpc.reason) }
                                return@launch
                            }
                        }
                    }
                    is FamilyUnitRpcResult.Failure -> {
                        _familyOnboardingState.update { it.copy(isLoading = false, errorMessage = authRpc.reason) }
                        return@launch
                    }
                }
                if (!pinOk) {
                    _familyOnboardingState.update { it.copy(isLoading = false, errorMessage = "Incorrect PIN for slot") }
                    return@launch
                }
                saveLocalPinHash(refreshedUnit.familyId, slot, cleanPin)
                refreshedUnit
            } else {
                val slotted = newMemberDraft.copy(slot = slot, pin = cleanPin)
                val existingDrafts = family.members.map {
                    FamilyMemberDraft(it.slot, it.role, it.displayName, it.callSign, "0000")
                }
                val validation = FamilyUnitValidator.validateRoster(family.familyName, existingDrafts + slotted)
                if (validation is FamilyUnitValidationResult.Invalid) {
                    _familyOnboardingState.update { it.copy(isLoading = false, errorMessage = validation.message) }
                    return@launch
                }
                when (val rpc = syncRepo.upsertFamilyUnitMember(
                    familyId = family.familyId,
                    actorSlot = null,
                    actorPin = null,
                    draft = slotted,
                    inviteCode = family.inviteCode
                )) {
                    is FamilyUnitRpcResult.Success -> {
                        issuedToken = rpc.data.sessionToken
                        rpc.data.unit
                    }
                    is FamilyUnitRpcResult.RpcUnavailable -> {
                        val added = FamilyMemberProfile(
                            slot = slot,
                            role = slotted.role,
                            displayName = slotted.displayName.trim(),
                            callSign = slotted.callSign.trim().ifBlank { slotted.role.label },
                            haloHex = FamilyUnit.defaultHaloHexFor(slot),
                            hasPin = true,
                            isChild = !slotted.role.isParent
                        )
                        family.copy(members = family.members + added)
                    }
                    is FamilyUnitRpcResult.Failure -> {
                        _familyOnboardingState.update { it.copy(isLoading = false, errorMessage = rpc.reason) }
                        return@launch
                    }
                }.also {
                    saveLocalPinHash(it.familyId, slot, cleanPin)
                }
            }

            if (issuedToken != null || targetUnit.familyId != _familyUnit.value.familyId) {
                saveActiveSessionToken(issuedToken)
            }
            applyActiveFamilyUnit(targetUnit, resetMemoryAndIsland = targetUnit.familyId != _familyUnit.value.familyId)
            assignThisDeviceToMember(slot)
            _familyOnboardingState.value = FamilyOnboardingUiState()
            withContext(Dispatchers.Main) { onSuccess() }
        }
    }

    fun loginActiveFamilyMember(
        slot: FamilyMemberId,
        pin: String,
        onLoginSuccess: () -> Unit
    ) {
        val family = _familyUnit.value
        val cleanPin = pin.trim()
        if (!FamilyUnitValidator.isValidPin(cleanPin)) {
            _loginUiState.value = LoginUiState(isLoading = false, errorMessage = "Enter a valid 4-digit PIN.")
            return
        }
        if (_loginUiState.value.isLoading) return
        _loginUiState.value = LoginUiState(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            when (val authRpc = syncRepo.authenticateFamilyMember(family.familyId, slot, cleanPin)) {
                is FamilyUnitRpcResult.Success -> {
                    if (!authRpc.data.ok) {
                        _loginUiState.value = LoginUiState(isLoading = false, errorMessage = "Incorrect PIN. Try again.")
                        return@launch
                    }
                    saveActiveSessionToken(authRpc.data.sessionToken)
                    authRpc.data.familyUnit?.let { refreshed ->
                        applyActiveFamilyUnit(refreshed, resetMemoryAndIsland = false)
                    }
                    saveLocalPinHash(family.familyId, slot, cleanPin)
                    assignThisDeviceToMember(slot)
                    _loginUiState.value = LoginUiState(isLoading = false, errorMessage = null)
                    withContext(Dispatchers.Main) { onLoginSuccess() }
                    return@launch
                }
                is FamilyUnitRpcResult.Failure -> {
                    _loginUiState.value = LoginUiState(isLoading = false, errorMessage = authRpc.reason)
                    return@launch
                }
                is FamilyUnitRpcResult.RpcUnavailable -> Unit
            }

            if (family.isLegacyDefault() && slot in FamilyMemberId.LEGACY_SLOTS && syncRepo.isSupabaseConfigured()) {
                _loginUiState.value = LoginUiState(isLoading = false, errorMessage = null)
                loginWithCredentials(legacyUsernameForSlot(slot), cleanPin, onLoginSuccess)
                return@launch
            }

            val verified = when (val rpc = syncRepo.verifyFamilyMemberPin(family.familyId, slot, cleanPin)) {
                is FamilyUnitRpcResult.Success -> rpc.data
                is FamilyUnitRpcResult.RpcUnavailable -> verifyLocalPinHash(family.familyId, slot, cleanPin)
                is FamilyUnitRpcResult.Failure -> {
                    _loginUiState.value = LoginUiState(isLoading = false, errorMessage = rpc.reason)
                    return@launch
                }
            }
            if (!verified) {
                _loginUiState.value = LoginUiState(isLoading = false, errorMessage = "Incorrect PIN. Try again.")
                return@launch
            }
            assignThisDeviceToMember(slot)
            _loginUiState.value = LoginUiState(isLoading = false, errorMessage = null)
            withContext(Dispatchers.Main) { onLoginSuccess() }
        }
    }

    fun rotateActiveFamilyInviteCode(actorPin: String? = null) {
        val unit = _familyUnit.value
        val actor = (_session.value.activeMember ?: _session.value.deviceOwner)
            ?.takeIf { unit.memberOrNull(it)?.role?.isParent == true }
            ?: unit.parents.firstOrNull()?.slot
            ?: return
        viewModelScope.launch {
            val pair = when (val rpc = syncRepo.rotateFamilyInviteCode(unit.familyId, actor, actorPin)) {
                is FamilyUnitRpcResult.Success -> rpc.data
                is FamilyUnitRpcResult.RpcUnavailable ->
                    FamilyUnitValidator.generateInviteCode() to (System.currentTimeMillis() + 7L * 24L * 60L * 60L * 1000L)
                is FamilyUnitRpcResult.Failure -> {
                    _uiFeedback.tryEmit(rpc.reason)
                    return@launch
                }
            }
            val updated = unit.copy(inviteCode = pair.first, inviteExpiresAtMs = pair.second)
            applyActiveFamilyUnit(updated, resetMemoryAndIsland = false)
            _uiFeedback.tryEmit("New invite code: ${pair.first}")
        }
    }

    fun addOrUpdateFamilyMember(
        draft: FamilyMemberDraft,
        actorPin: String? = null,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val unit = _familyUnit.value
        val resolvedSlot = draft.slot ?: if (draft.role.isParent) {
            unit.nextAvailableParentSlot(draft.role)
        } else {
            unit.nextAvailableKidSlot()
        }
        if (resolvedSlot == null) {
            val msg = "No open slot for ${draft.role.label}"
            _uiFeedback.tryEmit(msg)
            onResult(false, msg)
            return
        }
        val slotted = draft.copy(slot = resolvedSlot)
        val mergedDrafts = unit.members
            .filterNot { it.slot == resolvedSlot }
            .map { FamilyMemberDraft(it.slot, it.role, it.displayName, it.callSign, "0000") } + slotted
        when (val validation = FamilyUnitValidator.validateRoster(unit.familyName, mergedDrafts)) {
            is FamilyUnitValidationResult.Invalid -> {
                _uiFeedback.tryEmit(validation.message)
                onResult(false, validation.message)
                return
            }
            FamilyUnitValidationResult.Valid -> Unit
        }
        val actor = (_session.value.activeMember ?: _session.value.deviceOwner)
            ?.takeIf { unit.memberOrNull(it)?.role?.isParent == true }
            ?: unit.parents.firstOrNull()?.slot
        viewModelScope.launch {
            val updatedUnit = when (val rpc = syncRepo.upsertFamilyUnitMember(
                familyId = unit.familyId,
                actorSlot = actor,
                actorPin = actorPin,
                draft = slotted,
                inviteCode = if (actorPin.isNullOrBlank()) unit.inviteCode else null
            )) {
                is FamilyUnitRpcResult.Success -> rpc.data.unit
                is FamilyUnitRpcResult.RpcUnavailable -> {
                    val memberProfile = FamilyMemberProfile(
                        slot = resolvedSlot,
                        role = slotted.role,
                        displayName = slotted.displayName.trim(),
                        callSign = slotted.callSign.trim().ifBlank { slotted.role.label },
                        haloHex = FamilyUnit.defaultHaloHexFor(resolvedSlot),
                        hasPin = true,
                        isChild = !slotted.role.isParent
                    )
                    val nextMembers = unit.members.filterNot { it.slot == resolvedSlot } + memberProfile
                    unit.copy(members = nextMembers)
                }
                is FamilyUnitRpcResult.Failure -> {
                    _uiFeedback.tryEmit(rpc.reason)
                    onResult(false, rpc.reason)
                    return@launch
                }
            }
            saveLocalPinHash(updatedUnit.familyId, resolvedSlot, slotted.pin)
            applyActiveFamilyUnit(updatedUnit, resetMemoryAndIsland = false)
            val msg = "Added ${slotted.displayName.trim()} (${slotted.role.label})"
            _uiFeedback.tryEmit(msg)
            onResult(true, msg)
        }
    }

    fun loginWithCredentials(
        username: String,
        password: String,
        onLoginSuccess: () -> Unit
    ) {
        val cleanUser = username.trim()
        if (cleanUser.isEmpty()) {
            _loginUiState.value = LoginUiState(isLoading = false, errorMessage = "Please enter your username.")
            return
        }
        if (password.isEmpty()) {
            _loginUiState.value = LoginUiState(isLoading = false, errorMessage = "Please enter your password.")
            return
        }
        if (!checkCurrentConnectivity()) {
            _loginUiState.value = LoginUiState(
                isLoading = false,
                errorMessage = "No internet connection. Connect to sign in."
            )
            return
        }
        if (_loginUiState.value.isLoading) return

        _loginUiState.value = LoginUiState(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            when (val result = syncRepo.verifyFamilyLogin(cleanUser, password)) {
                is FamilyLoginResult.Success -> {
                    assignThisDeviceToMember(result.member)
                    _loginUiState.value = LoginUiState(isLoading = false, errorMessage = null)
                    withContext(Dispatchers.Main) {
                        onLoginSuccess()
                    }
                }
                is FamilyLoginResult.Failure -> {
                    _loginUiState.value = LoginUiState(
                        isLoading = false,
                        errorMessage = result.reason
                    )
                }
            }
        }
    }

    fun signOut() {
        val previousOwner = _session.value.deviceOwner
        val now = System.currentTimeMillis()
        if (previousOwner != null) {
            realtimeSignaling.broadcastPresenceOffline(previousOwner)
        }
        val tokenToRevoke = devicePrefs.getString(KEY_FAMILY_SESSION_TOKEN, null)
        devicePrefs.edit()
            .remove(KEY_FAMILY_SESSION_TOKEN)
            .remove(KEY_ASSIGNED_MEMBER)
            .apply()
        if (tokenToRevoke.isNullOrBlank()) {
            syncRepo.setActiveSessionToken(null)
            if (previousOwner != null) {
                viewModelScope.launch(Dispatchers.IO) {
                    syncRepo.upsertPresence(previousOwner, isOnline = false, nowMs = now)
                }
            }
        } else {
            viewModelScope.launch(Dispatchers.IO) {
                if (previousOwner != null) {
                    syncRepo.upsertPresence(previousOwner, isOnline = false, nowMs = now)
                }
                syncRepo.revokeFamilySession()
                if (devicePrefs.getString(KEY_FAMILY_SESSION_TOKEN, null) == null) {
                    syncRepo.setActiveSessionToken(null)
                }
            }
        }
        _session.update {
            it.copy(
                deviceOwner = null,
                activeMember = null,
                isAuthenticated = false,
                isParentalUnlocked = false
            )
        }
        _memberPresence.update { current ->
            if (previousOwner != null) {
                current + (previousOwner to MemberPresenceStatus(
                    memberId = previousOwner,
                    availability = PresenceAvailability.OFFLINE,
                    lastSeenMs = now
                ))
            } else {
                current
            }
        }
        _manualPresenceChoice.value = PresenceAvailability.ONLINE
        _loginUiState.value = LoginUiState()
        _uiFeedback.tryEmit("Signed out of Holy Moly !")
    }

    fun assignThisDeviceToMember(member: FamilyMemberId) {
        val previousOwner = _session.value.deviceOwner
        if (previousOwner != null && previousOwner != member) {
            realtimeSignaling.broadcastPresenceOffline(previousOwner)
        }
        devicePrefs.edit().putString(KEY_ASSIGNED_MEMBER, member.name).apply()
        val alias = "kinnest_device_${member.name.lowercase()}"
        val fp = keystore.ensureDeviceIdentityKey(alias)
        _session.update {
            it.copy(
                deviceOwner = member,
                activeMember = member,
                isAuthenticated = true,
                isDeviceTrusted = true,
                hardwareKeyAlias = alias,
                hardwareKeyFingerprint = fp,
                isParentalUnlocked = false
            )
        }
        _manualPresenceChoice.value = PresenceAvailability.ONLINE
        lastUserInteractionMs.set(System.currentTimeMillis())
        val now = System.currentTimeMillis()
        _memberPresence.update { current ->
            current.mapValues { (id, status) ->
                when (id) {
                    member -> MemberPresenceStatus(
                        memberId = id,
                        availability = if (_isOnline.value) PresenceAvailability.ONLINE else PresenceAvailability.OFFLINE,
                        lastSeenMs = now
                    )
                    previousOwner -> status.copy(availability = PresenceAvailability.OFFLINE, statusNote = null)
                    else -> status
                }
            }
        }
        if (_isOnline.value) {
            realtimeSignaling.connectIfConfigured(
                member = member,
                availability = PresenceAvailability.ONLINE,
                statusNote = null,
                sendHello = true
            )
            viewModelScope.launch(Dispatchers.IO) {
                if (previousOwner != null && previousOwner != member) {
                    syncRepo.upsertPresence(previousOwner, isOnline = false, nowMs = now)
                }
                syncRepo.upsertPresence(member, isOnline = true, nowMs = now)
                hydrateFromSupabase()
            }
        }
        val memberName = _familyUnit.value.displayNameFor(member)
        val memberRole = _familyUnit.value.memberOrNull(member)?.role ?: member.role
        _uiFeedback.tryEmit("Welcome back, $memberName!")
        if (_familyUnit.value.isLegacyDefault() && member == FamilyMemberId.ZAYN) {
            speakHelper(
                english = "Hi Zayn Adam! Welcome to Holy Moly.",
                malayalam = "ഹായ് സെയ്ൻ ആദം! സ്വാഗതം."
            )
        } else if (!memberRole.isParent) {
            speakHelper(
                english = "Hi $memberName! Welcome to Holy Moly.",
                malayalam = "Hi $memberName! Welcome to Holy Moly."
            )
        }
    }

    fun reassignDeviceOwner(newOwner: FamilyMemberId) {
        assignThisDeviceToMember(newOwner)
    }

    fun signInWithDeviceBoundAvatar(member: FamilyMemberId): Boolean {
        val currentOwner = _session.value.deviceOwner
        if (currentOwner == null) {
            assignThisDeviceToMember(member)
            return true
        }
        if (currentOwner != member) {
            _uiFeedback.tryEmit("Signed in as ${currentOwner.displayName} (${currentOwner.title}).")
            return false
        }
        return true
    }

    fun toggleDeviceTrustSimulation(memberId: String, trusted: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val profile = profiles.value.firstOrNull { it.memberId == memberId } ?: return@launch
            dao.upsertProfile(profile.copy(isDeviceTrusted = trusted))
        }
    }

    fun updateMemberPersonalization(
        member: FamilyMemberId,
        badge: BadgeElement,
        photoUri: String?
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = dao.getAllProfiles().firstOrNull { it.memberId == member.name } ?: return@launch
            val localPhotoUri = photoUri ?: existing.customPhotoUri
            // 1. Save immediately to Room so UI updates without delay
            dao.upsertProfile(
                existing.copy(
                    badgeElement = badge.name,
                    customPhotoUri = localPhotoUri
                )
            )

            // 2. Upload avatar JPEG to Supabase Storage & upsert family_profiles so all 3 phones sync
            var finalAvatarUrl = localPhotoUri
            if (checkCurrentConnectivity() && syncRepo.isSupabaseConfigured()) {
                if (!localPhotoUri.isNullOrBlank() && !localPhotoUri.startsWith("https://")) {
                    val uploadedUrl = syncRepo.uploadAvatarPhoto(appContext, member, localPhotoUri)
                    if (!uploadedUrl.isNullOrBlank()) {
                        finalAvatarUrl = uploadedUrl
                        dao.upsertProfile(
                            existing.copy(
                                badgeElement = badge.name,
                                customPhotoUri = uploadedUrl
                            )
                        )
                    }
                }
                val remoteAvatar = finalAvatarUrl?.takeIf { it.startsWith("https://") }
                syncRepo.upsertProfile(
                    SupabaseProfileDto(
                        member_id = member.name,
                        display_name = existing.displayName,
                        role_label = existing.roleLabel,
                        avatar_url = remoteAvatar,
                        badge_element = badge.name,
                        halo_color_hex = existing.haloColorHex,
                        updated_at_ms = System.currentTimeMillis()
                    )
                )
                realtimeSignaling.broadcastProfileUpdate(
                    member = member,
                    badgeElement = badge.name,
                    avatarUrl = remoteAvatar
                )
            }
            _uiFeedback.emit("Updated ${member.displayName}'s photo & badge!")
        }
    }

    // --- Accessibility, Quiet Hours, Voice Over ---

    fun setVoiceLanguage(language: VoiceLanguage) {
        _session.update { it.copy(voiceLanguage = language) }
        speakHelper(
            english = "English voice helper ready!",
            malayalam = "മലയാളം വോയ്സ് സഹായി തയ്യാറാണ്!"
        )
    }

    fun toggleQuietHours(enabled: Boolean) {
        _session.update { it.copy(quietHoursEnabled = enabled) }
    }

    fun toggleReducedMotion(enabled: Boolean) {
        _session.update { it.copy(reducedMotionEnabled = enabled) }
    }

    fun setDarkModeOverride(override: Boolean?) {
        _session.update { it.copy(darkModeOverride = override) }
    }

    fun unlockParentControlsWithPin(pin: String): Boolean {
        val valid = ParentalAuthManager.verifyPin(appContext, pin)
        if (valid) {
            _session.update { it.copy(isParentalUnlocked = true) }
        } else {
            _uiFeedback.tryEmit("Incorrect Family PIN (default: 2468)")
        }
        return valid
    }

    fun markParentControlsBiometricUnlocked() {
        _session.update { it.copy(isParentalUnlocked = true) }
    }

    fun lockParentControls() {
        _session.update { it.copy(isParentalUnlocked = false) }
    }

    fun updateParentPin(newPin: String) {
        ParentalAuthManager.updatePin(appContext, newPin)
        _uiFeedback.tryEmit("Updated Family Parent PIN")
    }

    fun speakHelper(english: String, malayalam: String) {
        val s = _session.value
        voiceCapture.speakGuidance(
            englishText = english,
            malayalamText = malayalam,
            language = s.voiceLanguage,
            quietHoursActive = s.quietHoursEnabled
        )
    }

    // --- Real-Time 3-Way Video & Voice Engine (Native WebRTC PeerConnection Mesh + Supabase Signaling) ---

    fun startFamilyCall(targets: List<FamilyMemberId>, videoEnabled: Boolean = true) {
        recordUserInteraction()
        val self = _session.value.activeMember ?: FamilyMemberId.MITHUN
        val allInRoom = (listOf(self) + targets).distinct()
        val roomName = if (allInRoom.size >= 3) {
            activeWebRtcRoomName()
        } else {
            val pairKey = allInRoom.map { it.name.lowercase() }.sorted().joinToString("-")
            if (_familyUnit.value.isLegacyDefault()) "holymoly-1on1-$pairKey" else "${activeWebRtcRoomName()}-1on1-$pairKey"
        }
        val participantStates = allInRoom.map { member ->
            CallParticipantState(
                memberId = member,
                isConnected = member == self,
                isSpeaking = false,
                audioLevel = if (member == self) 0.25f else 0f,
                isMuted = false,
                isCameraEnabled = member == self && videoEnabled,
                activeFilter = if (member == self) _callState.value.activeFilter else ArFilterType.NONE
            )
        }

        _callState.update {
            it.copy(
                roomName = roomName,
                phase = CallPhase.DialingOutgoing(targets, videoEnabled = videoEnabled),
                participants = participantStates,
                isLocalMicMuted = false,
                isLocalCameraOn = videoEnabled,
                isVoiceCallMode = !videoEnabled,
                isFrontCamera = true,
                durationSeconds = 0L,
                showLiveDrawingOverlay = false,
                networkQualityLabel = if (videoEnabled) "Connecting video call…" else "Connecting voice call…"
            )
        }
        // Immediately show Busy ("Video call" / "Voice call") on Supabase Realtime Presence
        publishSelfPresenceNow(isHello = false)

        // Ring other family devices immediately over Supabase Realtime Broadcast
        realtimeSignaling.broadcastCallInvite(
            caller = self,
            targets = targets.filter { it != self },
            roomName = roomName,
            isThreeWay = allInRoom.size >= 3,
            videoEnabled = videoEnabled
        )

        // Start native WebRTC mesh capture & signaling immediately (no Telecom audio conflict)
        connectCallMedia(allInRoom, roomName, videoEnabled)
    }

    fun simulateIncomingCall(
        caller: FamilyMemberId,
        isThreeWay: Boolean,
        videoEnabled: Boolean = true
    ) {
        telecomManager.postLockScreenIncomingCallNotification(
            caller = caller,
            isThreeWay = isThreeWay,
            videoEnabled = videoEnabled,
            quietHoursActive = _session.value.quietHoursEnabled
        )
        _callState.update {
            it.copy(
                roomName = activeWebRtcRoomName(),
                isVoiceCallMode = !videoEnabled,
                isLocalCameraOn = videoEnabled,
                phase = CallPhase.RingingIncoming(
                    caller = caller,
                    isThreeWay = isThreeWay,
                    roomName = activeWebRtcRoomName(),
                    videoEnabled = videoEnabled
                )
            )
        }
    }

    fun acceptIncomingCall(joinWithVideo: Boolean? = null) {
        recordUserInteraction()
        val incoming = _callState.value.phase as? CallPhase.RingingIncoming ?: return
        val self = _session.value.activeMember ?: FamilyMemberId.MAFITHA
        val useVideo = joinWithVideo ?: incoming.videoEnabled
        val roomName = incoming.roomName.ifBlank { activeWebRtcRoomName() }
        val members = if (incoming.isThreeWay) {
            (listOf(self) + _familyUnit.value.activeSlots).distinct()
        } else {
            listOf(self, incoming.caller).distinct()
        }
        telecomManager.cancelIncomingCallNotification()
        _callState.update {
            it.copy(
                isLocalMicMuted = false,
                isLocalCameraOn = useVideo,
                isVoiceCallMode = !useVideo,
                isFrontCamera = true,
                durationSeconds = 0L,
                showLiveDrawingOverlay = false,
                networkQualityLabel = if (useVideo) "Joining video call…" else "Joining voice call…"
            )
        }
        connectCallMedia(members, roomName, useVideo)
    }

    fun declineIncomingCall() {
        val incoming = _callState.value.phase as? CallPhase.RingingIncoming
        val self = _session.value.activeMember ?: FamilyMemberId.MITHUN
        telecomManager.cancelIncomingCallNotification()
        if (incoming != null) {
            realtimeSignaling.broadcastCallDecline(
                sender = self,
                targets = listOf(incoming.caller),
                roomName = incoming.roomName
            )
            val kind = if (incoming.videoEnabled) "Video" else "Voice"
            val missedLog = CallLogEntry(
                id = UUID.randomUUID().toString(),
                participantsLabel = _familyUnit.value.displayNameFor(incoming.caller),
                callTypeLabel = if (incoming.isThreeWay) "3-Way $kind (Declined)" else "1-on-1 $kind (Declined)",
                isMissed = true,
                timestampLabel = "Just now",
                durationLabel = "Tap to call back"
            )
            _callState.update {
                it.copy(
                    phase = CallPhase.Idle,
                    recentCallLogs = listOf(missedLog) + it.recentCallLogs
                )
            }
        } else {
            _callState.update { it.copy(phase = CallPhase.Idle) }
        }
        publishSelfPresenceNow(isHello = false)
    }

    fun inviteThirdMemberMidCall(member: FamilyMemberId) {
        val self = _session.value.activeMember ?: FamilyMemberId.MITHUN
        val currentState = _callState.value
        realtimeSignaling.broadcastCallInvite(
            caller = self,
            targets = listOf(member),
            roomName = currentState.roomName.ifBlank { activeWebRtcRoomName() },
            isThreeWay = true,
            videoEnabled = currentState.isLocalCameraOn || !currentState.isVoiceCallMode
        )
        _callState.update { state ->
            if (state.participants.any { it.memberId == member }) return@update state
            state.copy(
                participants = state.participants + CallParticipantState(
                    memberId = member,
                    isConnected = false,
                    isSpeaking = false,
                    audioLevel = 0f,
                    isMuted = false,
                    isCameraEnabled = false
                )
            )
        }
        _uiFeedback.tryEmit("Ringing ${member.displayName} to join the family call!")
    }

    private fun connectCallMedia(
        members: List<FamilyMemberId>,
        roomName: String,
        videoEnabled: Boolean = _callState.value.isLocalCameraOn
    ) {
        if (_callState.value.phase is CallPhase.Active) return
        val self = _session.value.activeMember ?: FamilyMemberId.MITHUN
        val preferredRoute = _callState.value.audioRoute
        _callState.update { state ->
            state.copy(
                roomName = roomName,
                phase = CallPhase.Active,
                isLocalCameraOn = videoEnabled,
                isVoiceCallMode = !videoEnabled,
                participants = members.map { member ->
                    CallParticipantState(
                        memberId = member,
                        isConnected = member == self,
                        isSpeaking = false,
                        audioLevel = if (member == self) 0.25f else 0f,
                        isMuted = if (member == self) state.isLocalMicMuted else false,
                        isCameraEnabled = member == self && videoEnabled
                    )
                }
            )
        }
        publishSelfPresenceNow(isHello = false)

        viewModelScope.launch {
            CallForegroundService.start(
                appContext,
                members.joinToString(", ") { it.displayName }
            )
            startCallTimerAndWaveformLoop()

            val connectResult = webRtcEngine.connectToFamilyRoom(
                member = self,
                roomName = roomName,
                participants = members,
                enableMic = !_callState.value.isLocalMicMuted,
                enableCamera = _callState.value.isLocalCameraOn,
                audioRoute = preferredRoute
            )
            connectResult.onFailure {
                _uiFeedback.tryEmit("Couldn't connect the call right now — please check internet.")
            }
        }
    }

    fun onCallMediaPermissionsUpdated(cameraGranted: Boolean, audioGranted: Boolean) {
        val state = _callState.value
        if (state.phase !is CallPhase.Active && state.phase !is CallPhase.DialingOutgoing) return
        if (cameraGranted || audioGranted) {
            val label = state.participants.joinToString(", ") { it.memberId.displayName }
                .ifBlank { "Mithun, Mafitha & Zayn Adam" }
            CallForegroundService.start(appContext, label)
            viewModelScope.launch {
                if (audioGranted && !state.isLocalMicMuted) {
                    webRtcEngine.setMicrophoneEnabled(true)
                }
                if (cameraGranted && state.isLocalCameraOn) {
                    webRtcEngine.setCameraEnabled(true)
                }
            }
        }
    }

    private fun startCallTimerAndWaveformLoop() {
        callTimerJob?.cancel()
        callTimerJob = viewModelScope.launch {
            while (_callState.value.phase is CallPhase.Active || _callState.value.phase is CallPhase.Reconnecting) {
                delay(1000)
                val liveActive = webRtcEngine.isLiveStreamActive.value
                _callState.update { state ->
                    val nextSec = state.durationSeconds + 1
                    if (liveActive) {
                        state.copy(durationSeconds = nextSec)
                    } else {
                        val updatedParticipants = state.participants.mapIndexed { idx, p ->
                            val pulse = ((nextSec + idx) % 3L == 0L) && !p.isMuted && p.isConnected
                            p.copy(
                                isSpeaking = pulse,
                                audioLevel = if (p.isMuted || !p.isConnected) 0f else if (pulse) 0.72f else 0.18f
                            )
                        }
                        state.copy(durationSeconds = nextSec, participants = updatedParticipants)
                    }
                }
            }
        }
    }

    fun toggleMicMute() {
        val nextMuted = !_callState.value.isLocalMicMuted
        val self = _session.value.activeMember ?: FamilyMemberId.MITHUN
        viewModelScope.launch {
            webRtcEngine.setMicrophoneEnabled(!nextMuted)
        }
        _callState.update { state ->
            state.copy(
                isLocalMicMuted = nextMuted,
                participants = state.participants.map {
                    if (it.memberId == self) it.copy(isMuted = nextMuted, audioLevel = 0f, isSpeaking = false) else it
                }
            )
        }
    }

    fun toggleCameraEnabled() {
        val nextOn = !_callState.value.isLocalCameraOn
        val self = _session.value.activeMember ?: FamilyMemberId.MITHUN
        if (!nextOn && _holyMolyInCallVision.value.ownerMember == self) {
            releaseHolyMolyInCallCamera(broadcast = true)
        }
        viewModelScope.launch {
            webRtcEngine.setCameraEnabled(nextOn)
        }
        _callState.update { state ->
            state.copy(
                isLocalCameraOn = nextOn,
                isVoiceCallMode = if (nextOn) false else state.isVoiceCallMode,
                participants = state.participants.map {
                    if (it.memberId == self) it.copy(isCameraEnabled = nextOn) else it
                }
            )
        }
        publishSelfPresenceNow(isHello = false)
    }

    fun flipCamera() {
        if (!_callState.value.isLocalCameraOn) return
        val nextFront = !_callState.value.isFrontCamera
        viewModelScope.launch { webRtcEngine.switchCamera() }
        _callState.update { it.copy(isFrontCamera = nextFront) }
    }

    fun cycleAudioRoute() {
        val next = when (_callState.value.audioRoute) {
            AudioRoute.SPEAKER -> AudioRoute.BLUETOOTH
            AudioRoute.BLUETOOTH -> AudioRoute.EARPIECE
            AudioRoute.EARPIECE -> AudioRoute.SPEAKER
        }
        webRtcEngine.configureCommunicationAudio(next)
        _callState.update { it.copy(audioRoute = next) }
    }

    fun simulateNetworkHandoff() {
        viewModelScope.launch {
            _callState.update {
                it.copy(
                    phase = CallPhase.Reconnecting("Reconnecting call…"),
                    networkQualityLabel = "Reconnecting…"
                )
            }
            delay(1800)
            _callState.update {
                it.copy(
                    phase = CallPhase.Active,
                    networkQualityLabel = "Connected"
                )
            }
        }
    }

    fun setArFilter(filter: ArFilterType) {
        val self = _session.value.activeMember ?: FamilyMemberId.ZAYN
        _callState.update { state ->
            state.copy(
                activeFilter = filter,
                participants = state.participants.map {
                    if (it.memberId == self) it.copy(activeFilter = filter) else it
                }
            )
        }
        viewModelScope.launch { webRtcEngine.broadcastArFilter(self, filter) }
    }

    fun toggleInCallDrawingOverlay() {
        val nextShow = !_callState.value.showLiveDrawingOverlay
        _callState.update {
            it.copy(
                showLiveDrawingOverlay = nextShow,
                showVideoArGameOverlay = if (nextShow) false else it.showVideoArGameOverlay
            )
        }
    }

    fun startFamilyVideoCallWithArGame(targets: List<FamilyMemberId>, mode: VideoArGameMode) {
        startFamilyCall(targets = targets, videoEnabled = true)
        startVideoArGameRound(mode = mode, broadcast = true)
    }

    fun toggleVideoArGameOverlay() {
        val isOpen = _callState.value.showVideoArGameOverlay
        if (isOpen) {
            closeVideoArGameOverlay(broadcast = true)
        } else {
            val mode = _videoArGameState.value.mode
            startVideoArGameRound(mode = mode, broadcast = true)
        }
    }

    fun startVideoArGameRound(mode: VideoArGameMode, broadcast: Boolean = true) {
        recordUserInteraction()
        val self = _session.value.activeMember ?: FamilyMemberId.ZAYN
        val now = System.currentTimeMillis()
        val seed = now xor (mode.ordinal.toLong() * 31_337L)
        val challengeIdx = (0 until FACE_MIMIC_CHALLENGES.size).random()
        val activeMembers = (_callState.value.participants.map { it.memberId } + self).distinct()
        _videoArGameState.value = VideoArGameSyncState(
            isActive = true,
            mode = mode,
            roundId = now,
            roundSeed = seed,
            roundStartedAtMs = now,
            scores = activeMembers.associateWith { 0 },
            hitTargetIds = emptySet(),
            mimicChallengeIndex = challengeIdx,
            mimicRoundNumber = 1,
            mimicVotesByVoter = emptyMap()
        )
        _callState.update {
            it.copy(
                showVideoArGameOverlay = true,
                showLiveDrawingOverlay = false
            )
        }
        if (broadcast) {
            viewModelScope.launch {
                webRtcEngine.broadcastVideoArGameEvent(
                    sender = self,
                    action = "START",
                    modeName = mode.name,
                    roundId = now,
                    seed = seed,
                    challengeIndex = challengeIdx
                )
            }
        }
    }

    fun reportVideoArGameTargetHit(targetId: Int, pointsDelta: Int) {
        val self = _session.value.activeMember ?: FamilyMemberId.ZAYN
        val current = _videoArGameState.value
        val nextScore = (current.scores[self] ?: 0) + pointsDelta
        val nextHits = if (targetId >= 0) current.hitTargetIds + targetId else current.hitTargetIds
        _videoArGameState.value = current.copy(
            scores = current.scores + (self to nextScore),
            hitTargetIds = nextHits
        )
        viewModelScope.launch {
            webRtcEngine.broadcastVideoArGameEvent(
                sender = self,
                action = "HIT",
                modeName = current.mode.name,
                roundId = current.roundId,
                targetId = targetId,
                pointsDelta = pointsDelta
            )
        }
    }

    fun nextFaceMimicRound() {
        recordUserInteraction()
        val self = _session.value.activeMember ?: FamilyMemberId.ZAYN
        val current = _videoArGameState.value
        val nextIdx = (current.mimicChallengeIndex + 1 + (0..3).random()).mod(FACE_MIMIC_CHALLENGES.size)
        _videoArGameState.value = current.copy(
            mimicChallengeIndex = nextIdx,
            mimicRoundNumber = current.mimicRoundNumber + 1,
            mimicVotesByVoter = emptyMap()
        )
        viewModelScope.launch {
            webRtcEngine.broadcastVideoArGameEvent(
                sender = self,
                action = "MIMIC_NEXT",
                modeName = VideoArGameMode.FACE_MIMIC.name,
                roundId = current.roundId,
                challengeIndex = nextIdx
            )
        }
    }

    fun voteFaceMimicWinner(winner: FamilyMemberId) {
        recordUserInteraction()
        val self = _session.value.activeMember ?: FamilyMemberId.ZAYN
        val current = _videoArGameState.value
        if (self in current.mimicVotesByVoter) return
        val nextScore = (current.scores[winner] ?: 0) + 50
        _videoArGameState.value = current.copy(
            scores = current.scores + (winner to nextScore),
            mimicVotesByVoter = current.mimicVotesByVoter + (self to winner)
        )
        viewModelScope.launch {
            webRtcEngine.broadcastVideoArGameEvent(
                sender = self,
                action = "MIMIC_VOTE",
                modeName = VideoArGameMode.FACE_MIMIC.name,
                roundId = current.roundId,
                votedMemberId = winner.name
            )
        }
    }

    fun closeVideoArGameOverlay(broadcast: Boolean = true) {
        val self = _session.value.activeMember ?: FamilyMemberId.ZAYN
        _callState.update { it.copy(showVideoArGameOverlay = false) }
        _videoArGameState.update { it.copy(isActive = false) }
        if (broadcast) {
            viewModelScope.launch {
                webRtcEngine.broadcastVideoArGameEvent(
                    sender = self,
                    action = "STOP"
                )
            }
        }
    }

    private fun handleIncomingVideoArGamePacket(packet: WebRtcDataPacket.VideoArGamePacket) {
        val sender = runCatching { FamilyMemberId.valueOf(packet.senderId) }.getOrNull() ?: return
        when (packet.action) {
            "START" -> {
                val mode = runCatching { VideoArGameMode.valueOf(packet.modeName) }
                    .getOrDefault(VideoArGameMode.METEOR_BLITZ)
                val activeMembers = (_callState.value.participants.map { it.memberId } + sender).distinct()
                _videoArGameState.value = VideoArGameSyncState(
                    isActive = true,
                    mode = mode,
                    roundId = packet.roundId.takeIf { it > 0L } ?: System.currentTimeMillis(),
                    roundSeed = packet.seed.takeIf { it != 0L } ?: 1L,
                    roundStartedAtMs = System.currentTimeMillis(),
                    scores = activeMembers.associateWith { 0 },
                    hitTargetIds = emptySet(),
                    mimicChallengeIndex = packet.challengeIndex.mod(FACE_MIMIC_CHALLENGES.size),
                    mimicRoundNumber = 1,
                    mimicVotesByVoter = emptyMap()
                )
                _callState.update {
                    it.copy(
                        showVideoArGameOverlay = true,
                        showLiveDrawingOverlay = false
                    )
                }
            }
            "HIT" -> {
                _videoArGameState.update { cur ->
                    if (!cur.isActive) return@update cur
                    val nextScore = (cur.scores[sender] ?: 0) + packet.pointsDelta
                    val nextHits = if (packet.targetId >= 0) cur.hitTargetIds + packet.targetId else cur.hitTargetIds
                    cur.copy(
                        scores = cur.scores + (sender to nextScore),
                        hitTargetIds = nextHits
                    )
                }
            }
            "MIMIC_NEXT" -> {
                _videoArGameState.update { cur ->
                    cur.copy(
                        isActive = true,
                        mode = VideoArGameMode.FACE_MIMIC,
                        mimicChallengeIndex = packet.challengeIndex.mod(FACE_MIMIC_CHALLENGES.size),
                        mimicRoundNumber = cur.mimicRoundNumber + 1,
                        mimicVotesByVoter = emptyMap()
                    )
                }
            }
            "MIMIC_VOTE" -> {
                val winner = runCatching { FamilyMemberId.valueOf(packet.votedMemberId) }.getOrNull() ?: return
                _videoArGameState.update { cur ->
                    if (sender in cur.mimicVotesByVoter) return@update cur
                    val nextScore = (cur.scores[winner] ?: 0) + 50
                    cur.copy(
                        scores = cur.scores + (winner to nextScore),
                        mimicVotesByVoter = cur.mimicVotesByVoter + (sender to winner)
                    )
                }
            }
            "STOP" -> {
                _callState.update { it.copy(showVideoArGameOverlay = false) }
                _videoArGameState.update { it.copy(isActive = false) }
            }
        }
    }

    fun spawnEmojiBurst(emoji: String, senderOverride: FamilyMemberId? = null, broadcast: Boolean = true) {
        val sender = senderOverride ?: _session.value.activeMember ?: FamilyMemberId.ZAYN
        val xFrac = (15..85).random() / 100f
        val burst = EmojiBurstEvent(
            id = System.nanoTime(),
            emoji = emoji,
            sender = sender,
            startXFraction = xFrac
        )
        _callState.update { it.copy(activeEmojiBursts = (it.activeEmojiBursts + burst).takeLast(16)) }
        if (broadcast) {
            viewModelScope.launch { webRtcEngine.broadcastEmojiBurst(sender, emoji, xFrac) }
        }
        viewModelScope.launch {
            delay(1900)
            _callState.update { state ->
                state.copy(activeEmojiBursts = state.activeEmojiBursts.filterNot { it.id == burst.id })
            }
        }
    }

    fun triggerScreenTapRipple() {
        val self = _session.value.activeMember ?: FamilyMemberId.ZAYN
        viewModelScope.launch {
            webRtcEngine.broadcastTapPulse(self)
            _callState.update { it.copy(screenTapPulseMember = self) }
            delay(950)
            _callState.update { it.copy(screenTapPulseMember = null) }
        }
    }

    fun endActiveCall() {
        endCallInternal("Call finished", notifyRemote = true)
    }

    private fun endCallInternal(reason: String, notifyRemote: Boolean = true) {
        val snapshot = _callState.value
        val self = _session.value.activeMember ?: FamilyMemberId.MITHUN
        val remoteConnected = webRtcEngine.connectedLiveMembers.value.any { it != self }

        // If nobody answered yet, cancel ringing on the other family phones
        if (notifyRemote && !remoteConnected && snapshot.phase !is CallPhase.Idle) {
            val targets = snapshot.participants.map { it.memberId }.filter { it != self }
            if (targets.isNotEmpty()) {
                realtimeSignaling.broadcastCallEnded(
                    sender = self,
                    targets = targets,
                    roomName = snapshot.roomName
                )
            }
        }

        if (_holyMolyInCallVision.value.ownerMember == self) {
            releaseHolyMolyInCallCamera(broadcast = true)
        } else {
            webRtcEngine.stopHolyMolyFrameSampling()
            _holyMolyInCallVision.value = HolyMolyInCallVisionState()
        }
        lastSyncedCallPeerCount = 0

        callTimerJob?.cancel()
        lastEndedRoomName = snapshot.roomName.ifBlank { activeWebRtcRoomName() }
        lastEndedAtMs = System.currentTimeMillis()
        telecomManager.cancelIncomingCallNotification()
        telecomManager.endManagedCall()
        webRtcEngine.disconnect()
        CallForegroundService.stop(appContext)
        val mins = snapshot.durationSeconds / 60
        val secs = snapshot.durationSeconds % 60
        val callId = "call_${UUID.randomUUID()}"
        val participantsCsv = snapshot.participants.joinToString(",") { it.memberId.name }
            .ifBlank { self.name }
        val kindWord = if (snapshot.isVoiceCallMode && !snapshot.isLocalCameraOn) "Voice" else "Video"
        val log = CallLogEntry(
            id = callId,
            participantsLabel = snapshot.participants.joinToString(", ") { _familyUnit.value.displayNameFor(it.memberId) }
                .ifBlank { "Family Call" },
            callTypeLabel = if (snapshot.participants.size >= 3) "3-Way $kindWord" else "1-on-1 $kindWord",
            isMissed = false,
            timestampLabel = "Just now",
            durationLabel = "%02d:%02d".format(mins, secs)
        )
        _callState.update {
            it.copy(
                phase = CallPhase.Idle,
                durationSeconds = 0L,
                isLocalMicMuted = false,
                showLiveDrawingOverlay = false,
                showVideoArGameOverlay = false,
                activeFilter = ArFilterType.NONE,
                recentCallLogs = listOf(log) + it.recentCallLogs
            )
        }
        _drawingStrokes.value = emptyList()
        _doodleStamps.value = emptyList()
        _videoArGameState.value = VideoArGameSyncState()
        publishSelfPresenceNow(isHello = false)
        if (snapshot.durationSeconds >= 5L) {
            val callLabel = kindWord.lowercase()
            awardIslandBonusStars(8, "✨ +8 ★ from family $callLabel call!")
            recordFamilyActivityEvent(
                actor = self,
                area = "VIDEO",
                summary = "${_familyUnit.value.shortNameFor(self)} finished a $callLabel call (${mins}m ${secs}s)",
                targetTabIndex = WorkspaceTab.HOME.index
            )
        }
        if (snapshot.durationSeconds > 0L) {
            val caller = _session.value.deviceOwner ?: self
            val startedAtMs = (System.currentTimeMillis() - snapshot.durationSeconds * 1000L).coerceAtLeast(1L)
            viewModelScope.launch(Dispatchers.IO) {
                syncRepo.insertCallLog(
                    SupabaseCallLogDto(
                        id = callId,
                        caller_id = caller.name,
                        participants_csv = participantsCsv,
                        room_name = snapshot.roomName.ifBlank { activeWebRtcRoomName() },
                        is_three_way = snapshot.participants.size >= 3,
                        duration_seconds = snapshot.durationSeconds,
                        started_at_ms = startedAtMs
                    )
                )
            }
        }
        _uiFeedback.tryEmit(reason)
    }

    // --- Heartbeat, Walkie-Talkie & E2EE Messaging + Offline Sync ---

    fun sendHeartbeatTrigger(label: String, isSafetyAlert: Boolean) {
        val sender = _session.value.activeMember ?: FamilyMemberId.ZAYN
        _heartbeatBanner.value = HeartbeatBannerAlert(
            sender = sender,
            message = label,
            isSafetyAlert = isSafetyAlert,
            timestampMs = System.currentTimeMillis()
        )
        realtimeSignaling.broadcastHeartbeat(sender, label, isSafetyAlert)
        sendMessage(
            threadId = "family_group",
            plaintext = if (isSafetyAlert) "🚨 SAFETY ALERT: $label" else "💖 Heartbeat: $label",
            type = MessageType.HEARTBEAT_ALERT,
            expedited = true
        )
        speakHelper(
            english = "Sent $label to the whole family!",
            malayalam = "$label കുടുംബത്തിലേക്ക് അയച്ചു!"
        )
    }

    fun dismissHeartbeatBanner() {
        _heartbeatBanner.value = null
    }

    fun startWalkieTalkieHold() {
        recordUserInteraction()
        val started = voiceCapture.startAacRecording("walkie")
        _isWalkieRecording.value = started != null
        if (_isWalkieRecording.value) {
            publishSelfPresenceNow(isHello = false)
        }
    }

    fun releaseWalkieTalkieHold() {
        if (!_isWalkieRecording.value) return
        _isWalkieRecording.value = false
        publishSelfPresenceNow(isHello = false)
        when (val result = voiceCapture.stopRecording()) {
            is StopRecordingResult.Saved -> {
                val durationSec = (result.durationMs / 1000L).coerceIn(1L, 60L)
                sendMessage(
                    threadId = _session.value.selectedThreadId,
                    plaintext = "🎙️ Voice Note (${durationSec}s)",
                    type = MessageType.VOICE_AAC,
                    mediaLocalPath = result.file.absolutePath,
                    expedited = true
                )
                _uiFeedback.tryEmit("Sent ${durationSec}s voice note!")
            }
            is StopRecordingResult.TooShort -> {
                _uiFeedback.tryEmit("Hold the orange button while talking to send a voice clip!")
            }
            is StopRecordingResult.Failed -> {
                _uiFeedback.tryEmit("Microphone could not capture audio — check mic & try holding longer.")
            }
            is StopRecordingResult.Idle -> Unit
        }
    }

    fun playVoiceMessage(path: String?) {
        voiceCapture.playVoiceFile(path)
    }

    fun selectChatThread(threadId: String) {
        _session.update { it.copy(selectedThreadId = threadId) }
    }

    fun sendMessage(
        threadId: String,
        plaintext: String,
        type: MessageType = MessageType.TEXT,
        mediaLocalPath: String? = null,
        expedited: Boolean = false
    ) {
        if (plaintext.isBlank() && mediaLocalPath == null) return
        val sender = _session.value.activeMember ?: FamilyMemberId.MITHUN
        val recipients = when (threadId) {
            "mithun_mafitha" -> "MITHUN,MAFITHA"
            "mithun_zayn" -> "MITHUN,ZAYN"
            "mafitha_zayn" -> "MAFITHA,ZAYN"
            else -> activeSlotsCsv()
        }

        viewModelScope.launch(Dispatchers.IO) {
            val onlineNow = checkCurrentConnectivity()
            _isOnline.value = onlineNow
            val now = System.currentTimeMillis()
            val msgId = "msg_${UUID.randomUUID()}"
            val encrypted = keystore.encryptMessageForLocalVault(plaintext)
            val initialStatus = if (onlineNow) {
                DeliveryStatus.DELIVERED
            } else {
                DeliveryStatus.QUEUED_OFFLINE
            }

            val entity = EncryptedMessageEntity(
                id = msgId,
                threadId = threadId,
                senderId = sender.name,
                recipientIdsCsv = recipients,
                ciphertextPayload = encrypted.first,
                ivBase64 = encrypted.second,
                decryptedPreview = plaintext,
                messageType = type.name,
                mediaLocalPath = mediaLocalPath,
                mediaRemoteUrl = null,
                reactionEmoji = null,
                deliveryStatus = initialStatus.name,
                readByCsv = sender.name,
                timestampMs = now
            )
            dao.upsertMessage(entity)

            if (onlineNow) {
                val remoteMediaUrl = uploadMessageMediaIfNeeded(msgId, type, mediaLocalPath)
                if (!remoteMediaUrl.isNullOrBlank()) {
                    dao.upsertMessage(entity.copy(mediaRemoteUrl = remoteMediaUrl))
                }
                syncRepo.upsertFamilyMessage(
                    SupabaseFamilyMessageDto(
                        id = msgId,
                        thread_id = threadId,
                        sender_id = sender.name,
                        recipient_ids_csv = recipients,
                        body = plaintext,
                        message_type = type.name,
                        media_url = remoteMediaUrl,
                        reaction_emoji = null,
                        delivery_status = DeliveryStatus.DELIVERED.name,
                        timestamp_ms = now
                    )
                )
                realtimeSignaling.broadcastChatMessage(
                    messageId = msgId,
                    sender = sender,
                    threadId = threadId,
                    recipientsCsv = recipients,
                    text = plaintext,
                    messageType = type.name,
                    timestampMs = now,
                    mediaUrl = remoteMediaUrl.orEmpty()
                )
            } else {
                val dto = SupabaseMessageDto(
                    id = msgId,
                    thread_id = threadId,
                    sender_id = sender.name,
                    recipient_ids_csv = recipients,
                    ciphertext_payload = encrypted.first,
                    iv_base64 = encrypted.second,
                    message_type = type.name,
                    timestamp_ms = now
                )
                dao.enqueueSyncItem(
                    OfflineSyncQueueEntity(
                        id = "sync_${UUID.randomUUID()}",
                        entityType = "MESSAGE",
                        entityId = msgId,
                        payloadJson = json.encodeToString(dto),
                        priority = if (expedited) "EXPEDITED" else "NORMAL",
                        retryCount = 0,
                        status = "PENDING",
                        lastError = "Waiting for internet",
                        createdAtMs = now
                    )
                )
                OfflineSyncWorker.enqueueSync(appContext, expedited = expedited)
            }
        }
    }

    private suspend fun uploadMessageMediaIfNeeded(
        messageId: String,
        type: MessageType,
        mediaLocalPath: String?
    ): String? {
        if (mediaLocalPath.isNullOrBlank() || !syncRepo.isSupabaseConfigured()) return null
        return when (type) {
            MessageType.VOICE_AAC -> syncRepo.uploadVoiceClip(messageId, mediaLocalPath)
            MessageType.PHOTO -> syncRepo.uploadChatPhoto(appContext, messageId, mediaLocalPath)
            MessageType.VIDEO_MP4 -> syncRepo.uploadChatVideo(appContext, messageId, mediaLocalPath)
            else -> null
        }
    }

    fun reactToMessage(messageId: String, emoji: String) {
        val self = _session.value.deviceOwner ?: _session.value.activeMember ?: FamilyMemberId.MITHUN
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateMessageReaction(messageId, emoji)
            if (checkCurrentConnectivity()) {
                syncRepo.updateRemoteMessageReaction(messageId, emoji)
                realtimeSignaling.broadcastMessageReaction(self, messageId, emoji)
            }
        }
    }

    private suspend fun flushPendingOfflineMessages() {
        val pending = dao.getPendingSyncItems()
        if (pending.isEmpty()) {
            dao.markPendingMessagesDelivered()
            return
        }
        pending.forEach { item ->
            if (item.entityType == "MESSAGE") {
                val localMsg = dao.getMessageById(item.entityId)
                if (localMsg != null && localMsg.deliveryStatus == DeliveryStatus.QUEUED_OFFLINE.name) {
                    val msgSender = runCatching { FamilyMemberId.valueOf(localMsg.senderId) }
                        .getOrDefault(_session.value.deviceOwner ?: FamilyMemberId.MITHUN)
                    val msgType = runCatching { MessageType.valueOf(localMsg.messageType) }
                        .getOrDefault(MessageType.TEXT)
                    val remoteUrl = localMsg.mediaRemoteUrl
                        ?: uploadMessageMediaIfNeeded(localMsg.id, msgType, localMsg.mediaLocalPath)
                    if (!remoteUrl.isNullOrBlank() && remoteUrl != localMsg.mediaRemoteUrl) {
                        dao.upsertMessage(localMsg.copy(mediaRemoteUrl = remoteUrl))
                    }
                    syncRepo.upsertFamilyMessage(
                        SupabaseFamilyMessageDto(
                            id = localMsg.id,
                            thread_id = localMsg.threadId,
                            sender_id = localMsg.senderId,
                            recipient_ids_csv = localMsg.recipientIdsCsv,
                            body = localMsg.decryptedPreview,
                            message_type = localMsg.messageType,
                            media_url = remoteUrl,
                            reaction_emoji = localMsg.reactionEmoji,
                            delivery_status = DeliveryStatus.DELIVERED.name,
                            timestamp_ms = localMsg.timestampMs
                        )
                    )
                    realtimeSignaling.broadcastChatMessage(
                        messageId = localMsg.id,
                        sender = msgSender,
                        threadId = localMsg.threadId,
                        recipientsCsv = localMsg.recipientIdsCsv,
                        text = localMsg.decryptedPreview,
                        messageType = localMsg.messageType,
                        timestampMs = localMsg.timestampMs,
                        mediaUrl = remoteUrl.orEmpty()
                    )
                }
                dao.updateMessageStatus(item.entityId, DeliveryStatus.DELIVERED.name)
            }
            dao.updateSyncItemStatus(item.id, "SYNCED", item.retryCount, null)
        }
        dao.markPendingMessagesDelivered()
        dao.clearAllSyncItems()
        _lastSyncedLabel.value = "Up to date"
    }

    fun triggerSyncNow(expedited: Boolean = true) {
        viewModelScope.launch(Dispatchers.IO) {
            val onlineNow = checkCurrentConnectivity()
            _isOnline.value = onlineNow
            if (!onlineNow) return@launch

            _isSyncingNow.value = true
            realtimeSignaling.connectIfConfigured()
            flushPendingOfflineMessages()
            hydrateFromSupabase()
            _isSyncingNow.value = false
            _lastSyncedLabel.value = "Synced just now"
        }
    }

    fun toggleSimulatedOfflineMode(forceOffline: Boolean) {
        _isOnline.value = !forceOffline
        if (!forceOffline) {
            triggerSyncNow(expedited = true)
        }
    }

    // --- Memory Capsules & Collaborative Spaces ---

    fun addMemoryCapsule(title: String, caption: String, unlockDaysFromNow: Int?) {
        val author = _session.value.activeMember ?: FamilyMemberId.MAFITHA
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val unlockAt = unlockDaysFromNow?.let { now + it * 86_400_000L }
            val capsuleId = "cap_${UUID.randomUUID()}"
            dao.upsertCapsule(
                MemoryCapsuleEntity(
                    id = capsuleId,
                    authorId = author.name,
                    title = title,
                    caption = caption,
                    mediaType = if (unlockAt != null) "TIME_CAPSULE" else "NOTE",
                    mediaUri = null,
                    unlockAtMs = unlockAt,
                    isVaultOfflinePinned = true,
                    createdAtMs = now
                )
            )
            val dto = SupabaseCapsuleDto(
                id = capsuleId,
                author_id = author.name,
                title = title,
                caption = caption,
                media_type = if (unlockAt != null) "TIME_CAPSULE" else "NOTE",
                unlock_at_ms = unlockAt,
                created_at_ms = now
            )
            dao.enqueueSyncItem(
                OfflineSyncQueueEntity(
                    id = "sync_${UUID.randomUUID()}",
                    entityType = "CAPSULE",
                    entityId = capsuleId,
                    payloadJson = json.encodeToString(dto),
                    priority = "NORMAL",
                    retryCount = 0,
                    status = "PENDING",
                    lastError = null,
                    createdAtMs = now
                )
            )
            OfflineSyncWorker.enqueueSync(appContext)
        }
    }

    fun toggleCapsuleOfflinePin(capsuleId: String, pinned: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateCapsuleOfflinePin(capsuleId, pinned)
        }
    }

    fun rotateDailyMoment(category: MomentCategory) {
        val prompts = when (category) {
            MomentCategory.CONNECT -> listOf(
                "Tell each other one thing that made you smile today!",
                "Send a 3-second hug wave on video right now."
            )
            MomentCategory.PLAY -> listOf(
                "Everyone pull your funniest dinosaur face in 3, 2, 1!",
                "Make a goofy 5-second alien sound for Zayn!"
            )
            MomentCategory.REMEMBER -> listOf(
                "Record a funny quote Zayn Adam said this week into a Capsule!",
                "Pick your favorite photo from our last trip for the Vault."
            )
        }
        val author = _session.value.activeMember ?: FamilyMemberId.MAFITHA
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertActivity(
                FamilyActivityEntity(
                    id = "moment_today_1",
                    kind = "MOMENT",
                    title = prompts.random(),
                    subtitle = "Category: ${category.title} • ${category.subtitle}",
                    categoryOrTag = category.name,
                    authorId = author.name,
                    votesCount = 3,
                    costEstimate = null,
                    targetDateLabel = "Today",
                    isCompleted = false,
                    timestampMs = System.currentTimeMillis()
                )
            )
        }
    }

    fun addFamilyActivity(
        kind: String,
        title: String,
        subtitle: String,
        tag: String,
        costOrDuration: String? = null,
        dateLabel: String? = null
    ) {
        val author = _session.value.activeMember ?: FamilyMemberId.MITHUN
        viewModelScope.launch(Dispatchers.IO) {
            val id = "${kind.lowercase()}_${UUID.randomUUID()}"
            val now = System.currentTimeMillis()
            dao.upsertActivity(
                FamilyActivityEntity(
                    id = id,
                    kind = kind,
                    title = title,
                    subtitle = subtitle,
                    categoryOrTag = tag,
                    authorId = author.name,
                    votesCount = 1,
                    costEstimate = costOrDuration,
                    targetDateLabel = dateLabel,
                    isCompleted = false,
                    timestampMs = now
                )
            )
            if (kind == "PARENT_LOG" && checkCurrentConnectivity()) {
                syncRepo.upsertParentLog(
                    SupabaseParentLogDto(
                        id = id,
                        author_id = author.name,
                        title = title,
                        subtitle = subtitle,
                        cost_estimate = costOrDuration,
                        target_date_label = dateLabel ?: "Adults Only",
                        created_at_ms = now
                    )
                )
                realtimeSignaling.broadcastParentLog(
                    author = author,
                    logId = id,
                    title = title,
                    subtitle = subtitle,
                    costEstimate = costOrDuration,
                    timestampMs = now
                )
            }
        }
    }

    fun voteActivity(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.incrementActivityVote(id)
        }
    }

    fun toggleActivityCompleted(id: String, completed: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.setActivityCompleted(id, completed)
        }
    }

    // --- Live Drawing Board & Story Together ---

    fun addDrawingStroke(
        color: Color,
        strokeWidthDp: Float,
        points: List<Pair<Float, Float>>,
        brushStyle: DoodleBrushStyle = DoodleBrushStyle.NEON_GLOW
    ) {
        if (points.size < 2) return
        val author = _session.value.activeMember ?: FamilyMemberId.ZAYN
        val strokeId = System.nanoTime()
        val colorArgb = (color.alpha * 255).toLong() shl 24 or
            ((color.red * 255).toLong() shl 16) or
            ((color.green * 255).toLong() shl 8) or
            (color.blue * 255).toLong()
        val stroke = LiveStroke(
            id = strokeId,
            author = author,
            colorArgb = colorArgb,
            strokeWidthDp = strokeWidthDp,
            points = points,
            brushStyle = brushStyle
        )
        _drawingStrokes.update { (it + stroke).takeLast(60) }
        viewModelScope.launch {
            webRtcEngine.broadcastDrawingStroke(
                strokeId = strokeId,
                sender = author,
                colorArgb = colorArgb,
                strokeWidthDp = strokeWidthDp,
                points = points,
                brushStyleName = brushStyle.name
            )
        }
    }

    fun addDoodleStamp(
        emoji: String,
        xFraction: Float,
        yFraction: Float,
        scale: Float = 1f,
        rotationDeg: Float = (-12..12).random().toFloat()
    ) {
        val author = _session.value.activeMember ?: FamilyMemberId.ZAYN
        val stampId = System.nanoTime()
        val stamp = ArDoodleStamp(
            id = stampId,
            author = author,
            emoji = emoji,
            xFraction = xFraction.coerceIn(0.05f, 0.95f),
            yFraction = yFraction.coerceIn(0.05f, 0.95f),
            scale = scale,
            rotationDeg = rotationDeg
        )
        _doodleStamps.update { (it + stamp).takeLast(32) }
        viewModelScope.launch {
            webRtcEngine.broadcastDoodleStamp(
                stampId = stampId,
                sender = author,
                emoji = emoji,
                xFraction = stamp.xFraction,
                yFraction = stamp.yFraction,
                scale = stamp.scale,
                rotationDeg = stamp.rotationDeg
            )
        }
    }

    fun undoLastDoodle() {
        val author = _session.value.activeMember ?: FamilyMemberId.ZAYN
        undoLatestByAuthorInternal(author)
        viewModelScope.launch {
            webRtcEngine.broadcastUndoDoodle(author)
        }
    }

    private fun undoLatestByAuthorInternal(author: FamilyMemberId?) {
        val strokes = _drawingStrokes.value
        val stamps = _doodleStamps.value
        val lastStroke = if (author != null) strokes.lastOrNull { it.author == author } else strokes.lastOrNull()
        val lastStamp = if (author != null) stamps.lastOrNull { it.author == author } else stamps.lastOrNull()
        when {
            lastStroke == null && lastStamp == null -> return
            lastStroke != null && (lastStamp == null || lastStroke.createdAtMs >= lastStamp.createdAtMs) -> {
                _drawingStrokes.update { it.filterNot { s -> s.id == lastStroke.id } }
            }
            lastStamp != null -> {
                _doodleStamps.update { it.filterNot { st -> st.id == lastStamp.id } }
            }
        }
    }

    fun clearDrawingBoard(broadcast: Boolean = true) {
        _drawingStrokes.value = emptyList()
        _doodleStamps.value = emptyList()
        if (broadcast) {
            val author = _session.value.activeMember ?: FamilyMemberId.ZAYN
            viewModelScope.launch {
                webRtcEngine.broadcastClearDoodles(author)
            }
        }
    }

    fun setStoryPage(index: Int) {
        _storyPageIndex.value = index.coerceIn(0, 3)
    }

    // --- Unified Shared Live Play Hub (1 Common Game Across Every Family Phone!) ---

    private fun currentSelfMember(): FamilyMemberId =
        _session.value.deviceOwner ?: _session.value.activeMember ?: FamilyMemberId.MITHUN

    fun selectActivePlayGame(game: PlayTabGame, announce: Boolean = true) {
        val self = currentSelfMember()
        val now = System.currentTimeMillis()
        val updated = LivePlayHubState(
            activeGame = game,
            startedBy = self,
            updatedAtMs = now
        )
        _playHubState.value = updated
        // Ensure Holy Moly smoothly joins the newly opened game if Play Buddy mode is ON
        if (_isHolyMolyInPlayGames.value) {
            when (game) {
                PlayTabGame.XOXO -> {
                    val xoxo = _xoxoState.value
                    if (!xoxo.isHolyMolyPlaying && xoxo.board.all { it.isEmpty() }) {
                        setXoxoHolyMolyEnabled(true)
                    }
                }
                PlayTabGame.SNAP_ROPE -> {
                    val snap = _snapRopeState.value
                    if (!snap.includeHolyMoly && snap.boardStones.isEmpty()) {
                        setSnapRopePlayers(listOf(self), includeHolyMoly = true)
                    }
                }
                PlayTabGame.SKY_CATCH -> {
                    if (!_skyCatchState.value.isHolyMolyPlaying) {
                        _skyCatchState.value = _skyCatchState.value.copy(isHolyMolyPlaying = true)
                    }
                }
                PlayTabGame.WORD_MATCH -> Unit
            }
        }
        publishLiveGameSnapshot(
            key = KinNestSyncRepository.LIVE_KEY_PLAY_HUB,
            sender = self,
            encoded = runCatching { json.encodeToString(updated) }.getOrNull(),
            updatedAtMs = now
        ) { encoded ->
            realtimeSignaling.broadcastPlayHubState(sender = self, stateJson = encoded)
        }
        if (announce) {
            requestLiveGamesSync()
            notifyHolyMolyGameEvent(
                eventSummary = "${self.displayName} just switched the Play Area to ${game.displayName}!",
                highPriority = false
            )
        }
    }

    /**
     * Toggles Holy Moly participating as an active player across ALL 3 Play Area games
     * (Sky Catch starship co-pilot, XOXO opponent O, and Snap Rope magnetic player).
     */
    fun setHolyMolyInPlayGames(enabled: Boolean) {
        _isHolyMolyInPlayGames.value = enabled
        val self = currentSelfMember()

        // 1. Update Sky Catch buddy flag
        _skyCatchState.value = _skyCatchState.value.copy(
            isHolyMolyPlaying = enabled,
            lastUpdatedMs = System.currentTimeMillis()
        )

        // 2. Update XOXO mode
        setXoxoHolyMolyEnabled(enabled)

        // 3. Update Snap Rope players (when ON -> instant solo + Holy Moly so kid never waits!)
        if (enabled) {
            setSnapRopePlayers(listOf(self), includeHolyMoly = true)
        } else {
            setSnapRopePlayers(
                listOf(FamilyMemberId.ZAYN, FamilyMemberId.MAFITHA, FamilyMemberId.MITHUN),
                includeHolyMoly = false
            )
        }

        val activeGameName = _playHubState.value.activeGame.displayName
        notifyHolyMolyGameEvent(
            eventSummary = if (enabled) {
                "Holy Moly just joined $activeGameName to play with ${self.displayName}!"
            } else {
                "Holy Moly stepped back to cheer from the sidelines while the family plays $activeGameName."
            },
            highPriority = true
        )
    }

    fun setSnapRopeIncludeAllFamilyWithHolyMoly(includeAllFamily: Boolean) {
        val self = currentSelfMember()
        if (includeAllFamily) {
            setSnapRopePlayers(
                listOf(FamilyMemberId.ZAYN, FamilyMemberId.MAFITHA, FamilyMemberId.MITHUN),
                includeHolyMoly = true
            )
        } else {
            setSnapRopePlayers(listOf(self), includeHolyMoly = true)
        }
    }

    fun requestLiveGamesSync() {
        val self = currentSelfMember()
        realtimeSignaling.broadcastPlayHubSyncRequest(self)
        viewModelScope.launch(Dispatchers.IO) {
            if (!checkCurrentConnectivity()) return@launch
            runCatching {
                val remoteXoxo = syncRepo.fetchXoxoGame()
                if (remoteXoxo != null && remoteXoxo.lastUpdatedMs > _xoxoState.value.lastUpdatedMs) {
                    _xoxoState.value = remoteXoxo
                }
                val liveSnapshots = syncRepo.fetchLiveGameSnapshots()
                liveSnapshots[KinNestSyncRepository.LIVE_KEY_PLAY_HUB]?.let { (payload, _) ->
                    val decoded = runCatching { json.decodeFromString<LivePlayHubState>(payload) }.getOrNull()
                    if (decoded != null && decoded.updatedAtMs > _playHubState.value.updatedAtMs) {
                        _playHubState.value = decoded
                    }
                }
                liveSnapshots[KinNestSyncRepository.LIVE_KEY_SNAP_ROPE]?.let { (payload, _) ->
                    val decoded = runCatching { json.decodeFromString<SnapRopeGameState>(payload) }.getOrNull()
                    if (decoded != null && decoded.lastUpdatedMs > _snapRopeState.value.lastUpdatedMs) {
                        _snapRopeState.value = decoded.copy(liveMode = true)
                    }
                }
                liveSnapshots[KinNestSyncRepository.LIVE_KEY_SKY_CATCH]?.let { (payload, _) ->
                    val decoded = runCatching { json.decodeFromString<SkyCatchLiveState>(payload) }.getOrNull()
                    if (decoded != null && decoded.lastUpdatedMs > _skyCatchState.value.lastUpdatedMs) {
                        _skyCatchState.value = decoded
                    }
                }
                liveSnapshots[KinNestSyncRepository.LIVE_KEY_ISLAND]?.let { (payload, _) ->
                    val decoded = runCatching { json.decodeFromString<HolyMolyIslandState>(payload) }.getOrNull()
                    if (decoded != null && decoded.lastUpdatedMs > _islandState.value.lastUpdatedMs) {
                        _islandState.value = decoded
                        cacheIslandState(decoded)
                    }
                }
                liveSnapshots[KinNestSyncRepository.LIVE_KEY_HOLY_MOLY_MEMORY]?.let { (payload, _) ->
                    val decoded = runCatching { json.decodeFromString<HolyMolyMemoryState>(payload) }.getOrNull()
                    if (decoded != null) {
                        val merged = mergeHolyMolyMemory(_holyMolyMemory.value, decoded)
                        _holyMolyMemory.value = merged
                        cacheHolyMolyMemory(merged)
                    }
                }
                liveSnapshots[KinNestSyncRepository.LIVE_KEY_TREASURE_TRAIL]?.let { (payload, _) ->
                    val decoded = runCatching { json.decodeFromString<TreasureTrailState>(payload) }.getOrNull()
                    if (decoded != null && decoded.lastUpdatedMs > _treasureTrailState.value.lastUpdatedMs) {
                        val synced = TreasureTrailEngine.ensurePlayersSynced(decoded, _familyUnit.value)
                        _treasureTrailState.value = synced
                        cacheTreasureTrailState(synced)
                    }
                }
                liveSnapshots[KinNestSyncRepository.LIVE_KEY_SHOW_DISCOVER]?.let { (payload, _) ->
                    val decoded = runCatching { json.decodeFromString<ShowAndDiscoverState>(payload) }.getOrNull()
                    if (decoded != null && decoded.lastUpdatedMs > _showDiscoverState.value.lastUpdatedMs) {
                        _showDiscoverState.value = decoded
                        cacheShowDiscoverState(decoded)
                    }
                }
            }
        }
    }

    private fun respondToPlayHubSyncRequest(self: FamilyMemberId) {
        val hub = _playHubState.value
        if (hub.updatedAtMs > 0L) {
            runCatching { json.encodeToString(hub) }.getOrNull()?.let {
                realtimeSignaling.broadcastPlayHubState(self, it)
            }
        }
        val xoxo = _xoxoState.value
        if (xoxo.lastUpdatedMs > 0L) {
            runCatching { json.encodeToString(xoxo) }.getOrNull()?.let {
                realtimeSignaling.broadcastXoxoState(self, it)
            }
        }
        val snap = _snapRopeState.value
        if (snap.lastUpdatedMs > 0L) {
            runCatching { json.encodeToString(snap) }.getOrNull()?.let {
                realtimeSignaling.broadcastSnapRopeState(self, it)
            }
        }
        val sky = _skyCatchState.value
        if (sky.lastUpdatedMs > 0L) {
            runCatching { json.encodeToString(sky) }.getOrNull()?.let {
                realtimeSignaling.broadcastSkyCatchState(self, it)
            }
        }
        val island = _islandState.value
        if (island.lastUpdatedMs > 0L) {
            runCatching { json.encodeToString(island) }.getOrNull()?.let {
                realtimeSignaling.broadcastIslandState(self, it)
            }
        }
        val trail = _treasureTrailState.value
        if (trail.lastUpdatedMs > 0L) {
            runCatching { json.encodeToString(trail) }.getOrNull()?.let {
                realtimeSignaling.broadcastTreasureTrailState(self, it)
            }
        }
        val discover = _showDiscoverState.value
        if (discover.lastUpdatedMs > 0L) {
            runCatching { json.encodeToString(discover) }.getOrNull()?.let {
                realtimeSignaling.broadcastShowDiscoverState(self, it)
            }
        }
        val holyMolyMem = _holyMolyMemory.value
        if (holyMolyMem.lastUpdatedMs > 0L) {
            runCatching { json.encodeToString(holyMolyMem) }.getOrNull()?.let {
                realtimeSignaling.broadcastHolyMolyMemory(self, it)
            }
        }
    }

    private fun ensureActivePlayHubGame(game: PlayTabGame) {
        val current = _playHubState.value
        if (current.activeGame != game || current.updatedAtMs == 0L) {
            selectActivePlayGame(game, announce = false)
        }
    }

    private fun publishLiveGameSnapshot(
        key: String,
        sender: FamilyMemberId,
        encoded: String?,
        updatedAtMs: Long,
        persistToCloud: Boolean = true,
        broadcast: (String) -> Unit
    ) {
        if (encoded.isNullOrBlank()) return
        broadcast(encoded)
        if (persistToCloud) {
            viewModelScope.launch(Dispatchers.IO) {
                if (checkCurrentConnectivity()) {
                    syncRepo.upsertLiveGameSnapshot(
                        key = key,
                        sender = sender,
                        stateJson = encoded,
                        updatedAtMs = updatedAtMs
                    )
                }
            }
        }
    }

    // --- Live Shared Snap Rope! Infinity Stones Magnetic Tabletop Engine (2–3 Players) ---

    fun setSnapRopePlayers(
        members: List<FamilyMemberId>,
        includeHolyMoly: Boolean = _isHolyMolyInPlayGames.value
    ) {
        val freshPlayers = buildPlayersForMembers(members, includeHolyMoly = includeHolyMoly)
        snapRopeSimJob?.cancel()
        holyMolySnapRopeTurnJob?.cancel()
        _remoteSnapRopeAim.value = null
        val now = System.currentTimeMillis()
        val updated = SnapRopeGameState(
            players = freshPlayers,
            activePlayerIndex = 0,
            selectedStoneType = MagnetStoneType.NORMAL,
            boardStones = emptyList(),
            nextStoneId = 1,
            phase = SnapRopeTurnPhase.AIMING,
            lastEventBanner = "${if (freshPlayers.first().isHolyMoly) "Holy Moly" else _familyUnit.value.shortNameFor(freshPlayers.first().member)} starts! Place an Infinity Stone inside the rope.",
            lastEventPositive = true,
            snappedStoneIds = emptySet(),
            activeReward = null,
            ropeRadiusNorm = ROPE_RADIUS_NORM,
            safeTurnsSinceShrink = 0,
            ropeShrinkCount = 0,
            lastShrinkEventId = 0L,
            pulseWaveId = 0L,
            turnNumber = 1,
            winnerMember = null,
            winnerIsHolyMoly = false,
            includeHolyMoly = includeHolyMoly,
            isTieGame = false,
            liveMode = true,
            roundId = now,
            lastUpdatedMs = now
        )
        _snapRopeState.value = updated
        ensureActivePlayHubGame(PlayTabGame.SNAP_ROPE)
        broadcastSnapRopeState(updated, persist = true)
        scheduleHolyMolySnapRopeTurnIfNeeded(reducedMotion = false)
    }

    fun selectSnapRopeStone(stoneType: MagnetStoneType) {
        val state = _snapRopeState.value
        if (state.phase != SnapRopeTurnPhase.AIMING) return
        val self = currentSelfMember()
        // Strict multiplayer ownership: only the logged-in user whose turn it is can select their own stones
        if (state.currentPlayer.isHolyMoly || state.currentPlayer.member != self) return
        val remaining = state.currentPlayer.pouch[stoneType] ?: 0
        if (remaining <= 0) return
        val updated = state.copy(
            selectedStoneType = stoneType,
            lastUpdatedMs = System.currentTimeMillis()
        )
        _snapRopeState.value = updated
        broadcastSnapRopeState(updated, persist = false)
    }

    fun broadcastSnapRopeAimPoint(x: Float?, y: Float?) {
        val state = _snapRopeState.value
        if (state.phase != SnapRopeTurnPhase.AIMING) return
        val self = currentSelfMember()
        if (state.currentPlayer.isHolyMoly || state.currentPlayer.member != self) return
        val now = System.currentTimeMillis()
        if (x != null && y != null && now - lastSnapAimSentAtMs < 95L) return
        lastSnapAimSentAtMs = now
        val payload = SnapRopeAimUpdate(
            member = self,
            stoneTypeName = state.selectedStoneType.name,
            x = x,
            y = y,
            timestampMs = now
        )
        runCatching { json.encodeToString(payload) }.getOrNull()?.let {
            realtimeSignaling.broadcastSnapRopeAim(self, it)
        }
    }

    /**
     * One-per-player-per-match "Magnetic Pulse" power!
     * Sends a high-energy magnetic surge wave across the arena, pulling stones closer
     * and triggering chain snaps so gameplay never stalls.
     */
    fun triggerSnapRopeMagneticPulse(reducedMotion: Boolean = false) {
        val state = _snapRopeState.value
        if (state.phase != SnapRopeTurnPhase.AIMING) return
        val self = currentSelfMember()
        if (state.currentPlayer.isHolyMoly || state.currentPlayer.member != self) return
        val player = state.currentPlayer
        if (!player.hasMagneticPulse || state.boardStones.size < 2) return

        val pulseNow = System.currentTimeMillis()
        val updatedPlayers = state.players.mapIndexed { idx, p ->
            if (idx == state.activePlayerIndex) p.copy(hasMagneticPulse = false) else p
        }
        val pulseStartState = state.copy(
            players = updatedPlayers,
            phase = SnapRopeTurnPhase.SIMULATING,
            pulseWaveId = pulseNow,
            lastEventBanner = "${player.member.displayName} unleashed a Magnetic Pulse!",
            lastEventPositive = true,
            snappedStoneIds = emptySet(),
            activeReward = null,
            lastUpdatedMs = pulseNow
        )

        _remoteSnapRopeAim.value = null
        broadcastSnapRopeAimPoint(null, null)
        _snapRopeState.value = pulseStartState
        ensureActivePlayHubGame(PlayTabGame.SNAP_ROPE)
        broadcastSnapRopeState(pulseStartState, persist = false)

        snapRopeSimJob?.cancel()
        snapRopeSimJob = viewModelScope.launch {
            val (finalStones, snappedIds) = runSnapRopePhysicsLoop(
                initialStones = pulseStartState.boardStones,
                ropeRadiusNorm = pulseStartState.ropeRadiusNorm,
                reducedMotion = reducedMotion,
                surgeMode = true,
                maxDurationSec = 1.35f
            )

            if (snappedIds.isNotEmpty()) {
                handleSnapRopeClusterCollected(
                    finalStones = finalStones,
                    snappedIds = snappedIds,
                    reducedMotion = reducedMotion
                )
            } else {
                // Stones glided much closer! Keep the active player's turn so they can drop a stone next.
                val settledBoard = finalStones.map { it.copy(tugIntensity = 0f, vx = 0f, vy = 0f, isSnapped = false) }
                val latest = _snapRopeState.value
                val resumeState = latest.copy(
                    boardStones = settledBoard,
                    snappedStoneIds = emptySet(),
                    activeReward = null,
                    phase = SnapRopeTurnPhase.AIMING,
                    lastEventBanner = "Magnetic Pulse pulled stones closer! Now drop your Infinity Stone!",
                    lastEventPositive = true,
                    lastUpdatedMs = System.currentTimeMillis()
                )
                _snapRopeState.value = resumeState
                broadcastSnapRopeState(resumeState, persist = true)
            }
        }
    }

    fun dropSnapRopeStone(normX: Float, normY: Float, reducedMotion: Boolean = false) {
        val state = _snapRopeState.value
        if (state.phase != SnapRopeTurnPhase.AIMING) return
        val self = currentSelfMember()
        // Strict multiplayer permission: only the active logged-in player may drop their own stone
        if (state.currentPlayer.isHolyMoly || state.currentPlayer.member != self) return
        executeSnapRopeDrop(normX, normY, reducedMotion, isHolyMolyAction = false)
    }

    private fun executeSnapRopeDrop(
        normX: Float,
        normY: Float,
        reducedMotion: Boolean,
        isHolyMolyAction: Boolean
    ) {
        val state = _snapRopeState.value
        if (state.phase != SnapRopeTurnPhase.AIMING) return
        val player = state.currentPlayer
        if (isHolyMolyAction && !player.isHolyMoly) return
        if (!isHolyMolyAction && player.isHolyMoly) return

        val stoneType = state.selectedStoneType
        val count = player.pouch[stoneType] ?: 0
        if (count <= 0) return

        val (cx, cy) = clampInsideRope(normX, normY, stoneType.stoneRadiusNorm, state.ropeRadiusNorm)
        val newStone = PlacedMagnetStone(
            id = state.nextStoneId,
            type = stoneType,
            owner = player.member,
            x = cx,
            y = cy
        )

        val updatedPouch = player.pouch.toMutableMap().apply {
            put(stoneType, (count - 1).coerceAtLeast(0))
        }
        val updatedPlayers = state.players.mapIndexed { idx, p ->
            if (idx == state.activePlayerIndex) p.copy(pouch = updatedPouch) else p
        }

        val dropNow = System.currentTimeMillis()
        val dropState = state.copy(
            players = updatedPlayers,
            boardStones = state.boardStones + newStone,
            nextStoneId = state.nextStoneId + 1,
            phase = SnapRopeTurnPhase.SIMULATING,
            lastEventBanner = "${player.displayLabel} placed a ${stoneType.displayName}…",
            lastEventPositive = true,
            snappedStoneIds = emptySet(),
            activeReward = null,
            lastUpdatedMs = dropNow
        )

        _remoteSnapRopeAim.value = null
        broadcastSnapRopeAimPoint(null, null)
        _snapRopeState.value = dropState
        ensureActivePlayHubGame(PlayTabGame.SNAP_ROPE)
        broadcastSnapRopeState(dropState, persist = false)

        snapRopeSimJob?.cancel()
        snapRopeSimJob = viewModelScope.launch {
            val (afterDropStones, dropSnappedIds) = runSnapRopePhysicsLoop(
                initialStones = dropState.boardStones,
                ropeRadiusNorm = dropState.ropeRadiusNorm,
                reducedMotion = reducedMotion,
                surgeMode = false,
                maxDurationSec = 1.85f
            )

            if (dropSnappedIds.isNotEmpty()) {
                handleSnapRopeClusterCollected(
                    finalStones = afterDropStones,
                    snappedIds = dropSnappedIds,
                    reducedMotion = reducedMotion
                )
                return@launch
            }

            // SAFE DROP: Check if a full round completed with no snap -> tighten/shrink the braided rope loop!
            var workingBoard = afterDropStones.map { it.copy(tugIntensity = 0f, vx = 0f, vy = 0f, isSnapped = false) }
            val latestBeforeShrink = _snapRopeState.value
            val quietTurns = latestBeforeShrink.safeTurnsSinceShrink + 1
            val fullRoundThreshold = latestBeforeShrink.players.size.coerceAtLeast(2)
            var nextRopeRadius = latestBeforeShrink.ropeRadiusNorm
            var nextSafeTurns = quietTurns
            var didTightenRope = false

            if (quietTurns >= fullRoundThreshold &&
                latestBeforeShrink.ropeRadiusNorm > MIN_ROPE_RADIUS_NORM + 0.005f &&
                workingBoard.isNotEmpty()
            ) {
                val (shrunkRadius, compressedStones) = shrinkRopeAndCompressStones(
                    stones = workingBoard,
                    currentRopeRadius = latestBeforeShrink.ropeRadiusNorm
                )
                nextRopeRadius = shrunkRadius
                nextSafeTurns = 0
                didTightenRope = true

                val shrinkNow = System.currentTimeMillis()
                val tighteningState = latestBeforeShrink.copy(
                    boardStones = compressedStones,
                    ropeRadiusNorm = shrunkRadius,
                    safeTurnsSinceShrink = 0,
                    ropeShrinkCount = latestBeforeShrink.ropeShrinkCount + 1,
                    lastShrinkEventId = shrinkNow,
                    lastEventBanner = "Rope tightened! Outer Infinity Stones pulled closer!",
                    lastEventPositive = true,
                    lastUpdatedMs = shrinkNow
                )
                _snapRopeState.value = tighteningState
                broadcastSnapRopeState(tighteningState, persist = false)

                delay(if (reducedMotion) 120L else 280L)

                // Re-simulate magnetic pull right after the rope squeezes outer stones inward!
                val (afterShrinkStones, shrinkSnappedIds) = runSnapRopePhysicsLoop(
                    initialStones = compressedStones,
                    ropeRadiusNorm = shrunkRadius,
                    reducedMotion = reducedMotion,
                    surgeMode = false,
                    maxDurationSec = 1.45f
                )
                if (shrinkSnappedIds.isNotEmpty()) {
                    handleSnapRopeClusterCollected(
                        finalStones = afterShrinkStones,
                        snappedIds = shrinkSnappedIds,
                        reducedMotion = reducedMotion
                    )
                    return@launch
                }
                workingBoard = afterShrinkStones.map { it.copy(tugIntensity = 0f, vx = 0f, vy = 0f, isSnapped = false) }
            }

            // Advance turn or finish match if all Infinity Stones have been placed
            val latest = _snapRopeState.value
            val currentIdx = latest.activePlayerIndex
            val nextIdx = nextPlayerWithStonesIndex(latest.players, currentIdx)

            if (nextIdx == null) {
                val topScore = latest.players.maxOf { it.score }
                val topPlayers = latest.players.filter { it.score == topScore }
                val isTie = topPlayers.size > 1
                val topWinner = if (isTie) null else topPlayers.first()
                val finishBanner = if (isTie) {
                    "All Infinity Stones placed! Friendly tie at $topScore pts!"
                } else {
                    "All Infinity Stones placed! ${topWinner!!.displayLabel} wins with $topScore pts!"
                }
                val gameOverState = latest.copy(
                    boardStones = workingBoard,
                    ropeRadiusNorm = nextRopeRadius,
                    safeTurnsSinceShrink = nextSafeTurns,
                    snappedStoneIds = emptySet(),
                    activeReward = null,
                    phase = SnapRopeTurnPhase.GAME_OVER,
                    winnerMember = if (topWinner != null && !topWinner.isHolyMoly) topWinner.member else null,
                    winnerIsHolyMoly = topWinner?.isHolyMoly == true,
                    isTieGame = isTie,
                    lastEventBanner = finishBanner,
                    lastEventPositive = true,
                    lastUpdatedMs = System.currentTimeMillis()
                )
                _snapRopeState.value = gameOverState
                broadcastSnapRopeState(gameOverState, persist = true)
                awardIslandBonusStars(15, "🧲 Snap Rope complete! +15 ★")
                recordFamilyActivityEvent(
                    actor = gameOverState.winnerMember ?: currentSelfMember(),
                    area = "PLAY",
                    summary = if (isTie) "Snap Rope tie at $topScore pts!" else "${if (topWinner!!.isHolyMoly) "Holy Moly" else _familyUnit.value.shortNameFor(topWinner.member)} won Snap Rope ($topScore pts)!",
                    targetTabIndex = WorkspaceTab.PLAY.index
                )
                notifyHolyMolyGameEvent(
                    eventSummary = "Snap Rope match finished! $finishBanner",
                    highPriority = true
                )
            } else {
                val nextPlayer = latest.players[nextIdx]
                val nextBanner = if (didTightenRope) {
                    "Rope tightened inward! ${nextPlayer.displayLabel}'s turn!"
                } else {
                    "Safe drop! ${nextPlayer.displayLabel}'s turn!"
                }
                val nextTurnState = latest.copy(
                    activePlayerIndex = nextIdx,
                    selectedStoneType = firstAvailableStoneType(nextPlayer.pouch),
                    boardStones = workingBoard,
                    ropeRadiusNorm = nextRopeRadius,
                    safeTurnsSinceShrink = nextSafeTurns,
                    snappedStoneIds = emptySet(),
                    activeReward = null,
                    phase = SnapRopeTurnPhase.AIMING,
                    turnNumber = latest.turnNumber + 1,
                    lastEventBanner = nextBanner,
                    lastEventPositive = true,
                    lastUpdatedMs = System.currentTimeMillis()
                )
                _snapRopeState.value = nextTurnState
                broadcastSnapRopeState(nextTurnState, persist = true)
                if (didTightenRope) {
                    notifyHolyMolyGameEvent(
                        eventSummary = "Whoa, the golden Snap Rope just tightened inward! Stones are getting super close!",
                        highPriority = false
                    )
                } else if (isHolyMolyAction) {
                    notifyHolyMolyGameEvent(
                        eventSummary = "Holy Moly safely dropped a ${stoneType.shortName} magnet stone! Now it is ${nextPlayer.displayLabel}'s turn.",
                        highPriority = false
                    )
                }
                scheduleHolyMolySnapRopeTurnIfNeeded(reducedMotion = reducedMotion)
            }
        }
    }

    private suspend fun runSnapRopePhysicsLoop(
        initialStones: List<PlacedMagnetStone>,
        ropeRadiusNorm: Float,
        reducedMotion: Boolean,
        surgeMode: Boolean,
        maxDurationSec: Float
    ): Pair<List<PlacedMagnetStone>, Set<Int>> {
        var currentStones = initialStones
        var elapsedSec = 0f
        var snappedIds: Set<Int> = emptySet()
        var lastSyncMs = System.currentTimeMillis()

        while (elapsedSec < maxDurationSec) {
            delay(16L)
            val dt = 0.016f
            elapsedSec += dt
            val isWobbleWindow = !reducedMotion && !surgeMode && elapsedSec < 0.18f
            val result = stepMagneticPhysics(
                stones = currentStones,
                dt = dt,
                ropeRadiusNorm = ropeRadiusNorm,
                wobblePhase = isWobbleWindow,
                surgeMode = surgeMode
            )
            currentStones = result.stones
            val stepNow = System.currentTimeMillis()
            val stepState = _snapRopeState.value.copy(
                boardStones = currentStones,
                lastUpdatedMs = stepNow
            )
            _snapRopeState.value = stepState

            if (stepNow - lastSyncMs >= 90L) {
                lastSyncMs = stepNow
                broadcastSnapRopeState(stepState, persist = false)
            }

            if (result.snappedIds.isNotEmpty()) {
                snappedIds = result.snappedIds
                break
            }
            if (result.isSettled && elapsedSec > 0.34f) {
                break
            }
        }
        return currentStones to snappedIds
    }

    private suspend fun handleSnapRopeClusterCollected(
        finalStones: List<PlacedMagnetStone>,
        snappedIds: Set<Int>,
        reducedMotion: Boolean
    ) {
        val latest = _snapRopeState.value
        val currentIdx = latest.activePlayerIndex
        val activePlayer = latest.players[currentIdx]

        val snappedList = finalStones.filter { it.id in snappedIds }
        if (snappedList.isEmpty()) return
        val pointsEarned = snappedList.sumOf { it.type.points }
        val collisionX = snappedList.map { it.x }.average().toFloat().takeIf { !it.isNaN() } ?: 0f
        val collisionY = snappedList.map { it.y }.average().toFloat().takeIf { !it.isNaN() } ?: 0f
        val rewardNow = System.currentTimeMillis()

        val scoredPlayers = latest.players.mapIndexed { idx, p ->
            if (idx == currentIdx) {
                p.copy(
                    score = p.score + pointsEarned,
                    collectedCount = p.collectedCount + snappedList.size
                )
            } else p
        }
        val rewardEvent = SnapRewardEvent(
            eventId = rewardNow,
            collectorMember = activePlayer.member,
            collectorIsHolyMoly = activePlayer.isHolyMoly,
            pointsEarned = pointsEarned,
            collisionX = collisionX,
            collisionY = collisionY,
            collectedStones = snappedList
        )

        val snapFeedbackState = latest.copy(
            players = scoredPlayers,
            boardStones = finalStones,
            snappedStoneIds = snappedIds,
            activeReward = rewardEvent,
            safeTurnsSinceShrink = 0,
            phase = SnapRopeTurnPhase.SNAP_FEEDBACK,
            lastEventBanner = "SNAP! ${activePlayer.displayLabel} collected ${snappedList.size} Infinity Stones for +$pointsEarned pts!",
            lastEventPositive = true,
            lastUpdatedMs = rewardNow
        )
        _snapRopeState.value = snapFeedbackState
        broadcastSnapRopeState(snapFeedbackState, persist = false)
        notifyHolyMolyGameEvent(
            eventSummary = "MAGNET SNAP! ${activePlayer.displayLabel} snapped ${snappedList.size} glowing stones together for +$pointsEarned points!",
            highPriority = true
        )

        delay(if (reducedMotion) 480L else 1250L)

        val remainingBoard = finalStones
            .filterNot { it.id in snappedIds }
            .map { it.copy(tugIntensity = 0f, vx = 0f, vy = 0f, isSnapped = false) }
        val nextIdx = nextPlayerWithStonesIndex(scoredPlayers, currentIdx)

        if (nextIdx == null) {
            val topScore = scoredPlayers.maxOf { it.score }
            val topPlayers = scoredPlayers.filter { it.score == topScore }
            val isTie = topPlayers.size > 1
            val topWinner = if (isTie) null else topPlayers.first()
            val finishBanner = if (isTie) {
                "All Infinity Stones played! Friendly tie at $topScore pts!"
            } else {
                "All Infinity Stones played! ${topWinner!!.displayLabel} wins with $topScore pts!"
            }
            val gameOverState = latest.copy(
                players = scoredPlayers,
                boardStones = remainingBoard,
                snappedStoneIds = emptySet(),
                activeReward = null,
                safeTurnsSinceShrink = 0,
                phase = SnapRopeTurnPhase.GAME_OVER,
                winnerMember = if (topWinner != null && !topWinner.isHolyMoly) topWinner.member else null,
                winnerIsHolyMoly = topWinner?.isHolyMoly == true,
                isTieGame = isTie,
                lastEventBanner = finishBanner,
                lastEventPositive = true,
                lastUpdatedMs = System.currentTimeMillis()
            )
            _snapRopeState.value = gameOverState
            broadcastSnapRopeState(gameOverState, persist = true)
            awardIslandBonusStars(15, "🧲 Snap Rope complete! +15 ★")
            recordFamilyActivityEvent(
                actor = gameOverState.winnerMember ?: currentSelfMember(),
                area = "PLAY",
                summary = if (isTie) "Snap Rope tie at $topScore pts!" else "${if (topWinner!!.isHolyMoly) "Holy Moly" else _familyUnit.value.shortNameFor(topWinner.member)} won Snap Rope ($topScore pts)!",
                targetTabIndex = WorkspaceTab.PLAY.index
            )
            notifyHolyMolyGameEvent(
                eventSummary = "Snap Rope match is over! $finishBanner",
                highPriority = true
            )
        } else {
            val nextPlayer = scoredPlayers[nextIdx]
            val resolvedState = latest.copy(
                players = scoredPlayers,
                activePlayerIndex = nextIdx,
                selectedStoneType = firstAvailableStoneType(nextPlayer.pouch),
                boardStones = remainingBoard,
                snappedStoneIds = emptySet(),
                activeReward = null,
                safeTurnsSinceShrink = 0,
                phase = SnapRopeTurnPhase.AIMING,
                turnNumber = latest.turnNumber + 1,
                lastEventBanner = "${activePlayer.displayLabel} scored +$pointsEarned pts! Now ${nextPlayer.displayLabel}'s turn.",
                lastEventPositive = true,
                lastUpdatedMs = System.currentTimeMillis()
            )
            _snapRopeState.value = resolvedState
            broadcastSnapRopeState(resolvedState, persist = true)
            scheduleHolyMolySnapRopeTurnIfNeeded(reducedMotion = reducedMotion)
        }
    }

    private fun scheduleHolyMolySnapRopeTurnIfNeeded(reducedMotion: Boolean) {
        val state = _snapRopeState.value
        if (state.phase != SnapRopeTurnPhase.AIMING || !state.currentPlayer.isHolyMoly) return
        val roundSnapshot = state.roundId
        val turnSnapshot = state.turnNumber

        holyMolySnapRopeTurnJob?.cancel()
        holyMolySnapRopeTurnJob = viewModelScope.launch {
            delay(if (reducedMotion) 260L else 520L)
            val current = _snapRopeState.value
            if (current.roundId != roundSnapshot || current.turnNumber != turnSnapshot ||
                current.phase != SnapRopeTurnPhase.AIMING || !current.currentPlayer.isHolyMoly
            ) return@launch

            val hmPlayer = current.currentPlayer
            val chosenStone = pickHolyMolySnapRopeStone(hmPlayer.pouch, current.boardStones.size)
            val chosenState = current.copy(selectedStoneType = chosenStone, lastUpdatedMs = System.currentTimeMillis())
            _snapRopeState.value = chosenState

            val (targetX, targetY) = pickHolyMolySnapRopeTarget(
                stoneType = chosenStone,
                boardStones = current.boardStones,
                ropeRadiusNorm = current.ropeRadiusNorm
            )

            // Animate Holy Moly's glowing aim ghost smoothly inside the rope so the kid watches it aim!
            val steps = if (reducedMotion) 2 else 6
            val startX = 0f
            val startY = 0f
            for (step in 1..steps) {
                val t = step.toFloat() / steps.toFloat()
                val ax = startX + (targetX - startX) * t
                val ay = startY + (targetY - startY) * t
                _remoteSnapRopeAim.value = SnapRopeAimUpdate(
                    member = currentSelfMember(),
                    stoneTypeName = chosenStone.name,
                    x = ax,
                    y = ay,
                    timestampMs = System.currentTimeMillis(),
                    isHolyMoly = true
                )
                delay(if (reducedMotion) 90L else 125L)
            }

            _remoteSnapRopeAim.value = null
            executeSnapRopeDrop(
                normX = targetX,
                normY = targetY,
                reducedMotion = reducedMotion,
                isHolyMolyAction = true
            )
        }
    }

    private fun pickHolyMolySnapRopeStone(
        pouch: Map<MagnetStoneType, Int>,
        boardStoneCount: Int
    ): MagnetStoneType {
        val available = MagnetStoneType.entries.filter { (pouch[it] ?: 0) > 0 }
        if (available.isEmpty()) return MagnetStoneType.NORMAL
        // Use Diamond or Golden when stones are on the board for exciting snaps!
        if (boardStoneCount >= 2 && kotlin.random.Random.nextFloat() < 0.45f) {
            return available.maxByOrNull { it.powerTier } ?: available.first()
        }
        return available.random()
    }

    private fun pickHolyMolySnapRopeTarget(
        stoneType: MagnetStoneType,
        boardStones: List<PlacedMagnetStone>,
        ropeRadiusNorm: Float
    ): Pair<Float, Float> {
        val maxR = (ropeRadiusNorm - stoneType.stoneRadiusNorm - 0.05f).coerceAtLeast(0.14f)
        val rng = kotlin.random.Random
        if (boardStones.isEmpty()) {
            val angle = rng.nextFloat() * (2f * kotlin.math.PI.toFloat())
            val r = maxR * (0.35f + rng.nextFloat() * 0.35f)
            return clampInsideRope(kotlin.math.cos(angle) * r, kotlin.math.sin(angle) * r, stoneType.stoneRadiusNorm, ropeRadiusNorm)
        }
        // 35% of the time Holy Moly playfully goes for an exciting snap near an existing stone!
        if (rng.nextFloat() < 0.35f) {
            val targetStone = boardStones.maxByOrNull { it.type.points } ?: boardStones.random()
            val angle = rng.nextFloat() * (2f * kotlin.math.PI.toFloat())
            val offsetDist = stoneType.stoneRadiusNorm + targetStone.type.stoneRadiusNorm + 0.09f
            val tx = targetStone.x + kotlin.math.cos(angle) * offsetDist
            val ty = targetStone.y + kotlin.math.sin(angle) * offsetDist
            return clampInsideRope(tx, ty, stoneType.stoneRadiusNorm, ropeRadiusNorm)
        }
        // Otherwise sample 22 spots inside the rope and pick the safest spacious one
        var bestX = 0f
        var bestY = 0f
        var bestClearance = -1f
        repeat(22) {
            val angle = rng.nextFloat() * (2f * kotlin.math.PI.toFloat())
            val r = maxR * kotlin.math.sqrt(rng.nextFloat())
            val cx = kotlin.math.cos(angle) * r
            val cy = kotlin.math.sin(angle) * r
            val minDist = boardStones.minOf { other ->
                kotlin.math.hypot(other.x - cx, other.y - cy) - (other.type.stoneRadiusNorm + stoneType.stoneRadiusNorm)
            }
            if (minDist > bestClearance) {
                bestClearance = minDist
                bestX = cx
                bestY = cy
            }
        }
        return clampInsideRope(bestX, bestY, stoneType.stoneRadiusNorm, ropeRadiusNorm)
    }

    fun restartSnapRopeGame() {
        val current = _snapRopeState.value
        val includeHm = _isHolyMolyInPlayGames.value || current.includeHolyMoly
        val humanMembers = current.players.filterNot { it.isHolyMoly }.map { it.member }
            .ifEmpty { listOf(currentSelfMember()) }
        setSnapRopePlayers(humanMembers, includeHolyMoly = includeHm)
    }

    private fun broadcastSnapRopeState(state: SnapRopeGameState, persist: Boolean) {
        val sender = currentSelfMember()
        val encoded = runCatching { json.encodeToString(state.copy(liveMode = true)) }.getOrNull() ?: return
        publishLiveGameSnapshot(
            key = KinNestSyncRepository.LIVE_KEY_SNAP_ROPE,
            sender = sender,
            encoded = encoded,
            updatedAtMs = state.lastUpdatedMs,
            persistToCloud = persist
        ) { payload ->
            realtimeSignaling.broadcastSnapRopeState(sender = sender, stateJson = payload)
        }
    }

    // --- Live Shared Sky Catch! Family Co-Op Arcade Engine ---

    fun startSkyCatchMatch() {
        val self = currentSelfMember()
        val now = System.currentTimeMillis()
        val prevBest = _skyCatchState.value.bestFamilyScore
        val hmActive = _isHolyMolyInPlayGames.value
        val initialScores = buildMap {
            put(self.name, 0)
            if (hmActive) put("HOLY_MOLY", 0)
        }
        val fresh = SkyCatchLiveState(
            matchId = now,
            phase = SkyCatchLivePhase.PLAYING,
            seed = now,
            hostMember = self,
            scoreByMember = initialScores,
            bestFamilyScore = prevBest,
            lives = 3,
            level = 1,
            starsCaught = 0,
            maxCombo = 0,
            isHolyMolyPlaying = hmActive,
            startedAtMs = now,
            lastUpdatedMs = now
        )
        _skyCatchRemoteRockets.value = emptyMap()
        _skyCatchState.value = fresh
        ensureActivePlayHubGame(PlayTabGame.SKY_CATCH)
        broadcastSkyCatchState(fresh, persist = true)
        notifyHolyMolyGameEvent(
            eventSummary = "${self.displayName} just blasted off in Sky Catch! Rockets are flying to catch golden stars!",
            highPriority = true
        )
    }

    fun setSkyCatchPaused(paused: Boolean) {
        val current = _skyCatchState.value
        if (current.phase != SkyCatchLivePhase.PLAYING && current.phase != SkyCatchLivePhase.PAUSED) return
        val updated = current.copy(
            phase = if (paused) SkyCatchLivePhase.PAUSED else SkyCatchLivePhase.PLAYING,
            lastUpdatedMs = System.currentTimeMillis()
        )
        _skyCatchState.value = updated
        broadcastSkyCatchState(updated, persist = true)
    }

    fun reportSkyCatchCatch(pointsDelta: Int, combo: Int) {
        val current = _skyCatchState.value
        if (current.phase != SkyCatchLivePhase.PLAYING) return
        val self = currentSelfMember()
        val nextScores = current.scoreByMember.toMutableMap().apply {
            put(self.name, (this[self.name] ?: 0) + pointsDelta)
        }
        val total = nextScores.values.sum()
        val updated = current.copy(
            scoreByMember = nextScores,
            bestFamilyScore = maxOf(current.bestFamilyScore, total),
            starsCaught = current.starsCaught + 1,
            maxCombo = maxOf(current.maxCombo, combo),
            level = (1 + total / 140).coerceAtMost(10),
            lastUpdatedMs = System.currentTimeMillis()
        )
        _skyCatchState.value = updated
        broadcastSkyCatchState(updated, persist = true)
        if (pointsDelta >= 30) {
            notifyHolyMolyGameEvent(
                eventSummary = "${self.displayName} caught a glowing Super Rainbow Magnet Gem in Sky Catch for +$pointsDelta points!",
                highPriority = false
            )
        } else if (combo > 0 && combo % 6 == 0) {
            notifyHolyMolyGameEvent(
                eventSummary = "${self.displayName} is on an awesome $combo-star combo streak in Sky Catch (total $total points)!",
                highPriority = false
            )
        }
    }

    fun reportSkyCatchHolyMolyCatch(pointsDelta: Int, itemLabel: String) {
        val current = _skyCatchState.value
        if (current.phase != SkyCatchLivePhase.PLAYING) return
        val nextScores = current.scoreByMember.toMutableMap().apply {
            put("HOLY_MOLY", (this["HOLY_MOLY"] ?: 0) + pointsDelta)
        }
        val total = nextScores.values.sum()
        val updated = current.copy(
            scoreByMember = nextScores,
            bestFamilyScore = maxOf(current.bestFamilyScore, total),
            starsCaught = current.starsCaught + 1,
            level = (1 + total / 140).coerceAtMost(10),
            lastUpdatedMs = System.currentTimeMillis()
        )
        _skyCatchState.value = updated
        broadcastSkyCatchState(updated, persist = false)
        notifyHolyMolyGameEvent(
            eventSummary = "Holy Moly's starship just zoomed over and caught a $itemLabel (+$pointsDelta pts for our team)!",
            highPriority = false
        )
    }

    fun reportSkyCatchHeartPickup() {
        val current = _skyCatchState.value
        if (current.phase != SkyCatchLivePhase.PLAYING) return
        val updated = current.copy(
            lives = (current.lives + 1).coerceAtMost(3),
            lastUpdatedMs = System.currentTimeMillis()
        )
        _skyCatchState.value = updated
        broadcastSkyCatchState(updated, persist = true)
        notifyHolyMolyGameEvent(
            eventSummary = "Yay! Caught a glowing heart in Sky Catch for extra energy!",
            highPriority = false
        )
    }

    fun reportSkyCatchHazardHit() {
        val current = _skyCatchState.value
        if (current.phase != SkyCatchLivePhase.PLAYING) return
        val nextLives = (current.lives - 1).coerceAtLeast(0)
        val updated = current.copy(
            lives = nextLives,
            phase = if (nextLives <= 0) SkyCatchLivePhase.GAME_OVER else SkyCatchLivePhase.PLAYING,
            lastUpdatedMs = System.currentTimeMillis()
        )
        _skyCatchState.value = updated
        broadcastSkyCatchState(updated, persist = true)
        if (nextLives <= 0) {
            if (updated.totalFamilyScore > 0) {
                awardIslandBonusStars(10, "🚀 Sky Catch ${updated.totalFamilyScore} pts! +10 ★")
                recordFamilyActivityEvent(
                    actor = currentSelfMember(),
                    area = "PLAY",
                    summary = "Family scored ${updated.totalFamilyScore} in Sky Catch!",
                    targetTabIndex = WorkspaceTab.PLAY.index
                )
            }
            notifyHolyMolyGameEvent(
                eventSummary = "Sky Catch run ended with ${updated.totalFamilyScore} awesome team points! Cheer them on!",
                highPriority = true
            )
        } else {
            notifyHolyMolyGameEvent(
                eventSummary = "Oopsie! A grumpy storm cloud zapped the rocket in Sky Catch ($nextLives hearts left)!",
                highPriority = false
            )
        }
    }

    fun broadcastSkyCatchRocketPosition(rocketX: Float) {
        val current = _skyCatchState.value
        if (current.phase != SkyCatchLivePhase.PLAYING) return
        val now = System.currentTimeMillis()
        if (now - lastSkyRocketSentAtMs < 75L) return
        lastSkyRocketSentAtMs = now
        val self = currentSelfMember()
        val update = SkyCatchRocketUpdate(
            matchId = current.matchId,
            member = self,
            rocketX = rocketX.coerceIn(0.11f, 0.89f),
            score = current.scoreByMember[self.name] ?: 0,
            timestampMs = now
        )
        runCatching { json.encodeToString(update) }.getOrNull()?.let {
            realtimeSignaling.broadcastSkyCatchPosition(self, it)
        }
    }

    private fun broadcastSkyCatchState(state: SkyCatchLiveState, persist: Boolean) {
        val sender = currentSelfMember()
        val encoded = runCatching { json.encodeToString(state) }.getOrNull() ?: return
        publishLiveGameSnapshot(
            key = KinNestSyncRepository.LIVE_KEY_SKY_CATCH,
            sender = sender,
            encoded = encoded,
            updatedAtMs = state.lastUpdatedMs,
            persistToCloud = persist
        ) { payload ->
            realtimeSignaling.broadcastSkyCatchState(sender = sender, stateJson = payload)
        }
    }

    // --- Premium 2-of-3 Family XOXO Game Engine (Live 2-Phone + Pass & Play) ---

    private fun defaultCanonicalXoxoState(): XoxoGameState =
        XoxoGameState(
            playerX = FamilyMemberId.MITHUN,
            playerO = FamilyMemberId.ZAYN,
            playMode = XoxoPlayMode.LIVE_TWO_PHONES
        )

    fun selectXoxoPlayers(playerX: FamilyMemberId, playerO: FamilyMemberId) {
        if (playerX == playerO) return
        holyMolyXoxoTurnJob?.cancel()
        val prev = _xoxoState.value
        val samePair = !prev.isHolyMolyPlaying && setOf(prev.playerX, prev.playerO) == setOf(playerX, playerO)
        val updated = prev.copy(
            board = List(9) { "" },
            playerX = playerX,
            playerO = playerO,
            currentTurn = XoxoMark.X,
            startingMark = XoxoMark.X,
            winnerMark = null,
            winningLine = emptyList(),
            isDraw = false,
            xScore = if (samePair) prev.xScore else 0,
            oScore = if (samePair) prev.oScore else 0,
            drawScore = if (samePair) prev.drawScore else 0,
            roundNumber = if (samePair) prev.roundNumber else 1,
            isHolyMolyPlaying = false,
            lastUpdatedMs = System.currentTimeMillis()
        )
        _xoxoState.value = updated
        ensureActivePlayHubGame(PlayTabGame.XOXO)
        broadcastXoxoIfLive(updated)
    }

    fun setXoxoHolyMolyEnabled(enabled: Boolean) {
        holyMolyXoxoTurnJob?.cancel()
        val self = currentSelfMember()
        val prev = _xoxoState.value
        val fallbackO = _familyUnit.value.activeSlots.firstOrNull { it != self } ?: FamilyMemberId.entries.first { it != self }
        val updated = prev.copy(
            board = List(9) { "" },
            playerX = if (enabled) self else prev.playerX,
            playerO = if (enabled) fallbackO else prev.playerO,
            currentTurn = XoxoMark.X,
            startingMark = XoxoMark.X,
            winnerMark = null,
            winningLine = emptyList(),
            isDraw = false,
            xScore = if (prev.isHolyMolyPlaying == enabled) prev.xScore else 0,
            oScore = if (prev.isHolyMolyPlaying == enabled) prev.oScore else 0,
            drawScore = if (prev.isHolyMolyPlaying == enabled) prev.drawScore else 0,
            roundNumber = if (prev.isHolyMolyPlaying == enabled) prev.roundNumber else 1,
            isHolyMolyPlaying = enabled,
            lastUpdatedMs = System.currentTimeMillis()
        )
        _xoxoState.value = updated
        if (!enabled) {
            ensureActivePlayHubGame(PlayTabGame.XOXO)
            broadcastXoxoIfLive(updated)
        }
    }

    fun swapXoxoSides() {
        val prev = _xoxoState.value
        if (prev.isHolyMolyPlaying) {
            // In vs Holy Moly mode, swap who goes first (X or O)
            holyMolyXoxoTurnJob?.cancel()
            val nextStart = prev.startingMark.opposite()
            val updated = prev.copy(
                board = List(9) { "" },
                currentTurn = nextStart,
                startingMark = nextStart,
                winnerMark = null,
                winningLine = emptyList(),
                isDraw = false,
                lastUpdatedMs = System.currentTimeMillis()
            )
            _xoxoState.value = updated
            scheduleHolyMolyXoxoTurnIfNeeded()
            return
        }
        val updated = prev.copy(
            board = List(9) { "" },
            playerX = prev.playerO,
            playerO = prev.playerX,
            currentTurn = XoxoMark.X,
            startingMark = XoxoMark.X,
            winnerMark = null,
            winningLine = emptyList(),
            isDraw = false,
            xScore = prev.oScore,
            oScore = prev.xScore,
            lastUpdatedMs = System.currentTimeMillis()
        )
        _xoxoState.value = updated
        ensureActivePlayHubGame(PlayTabGame.XOXO)
        broadcastXoxoIfLive(updated)
    }

    fun setXoxoPlayMode(mode: XoxoPlayMode) {
        val updated = _xoxoState.value.copy(
            playMode = mode,
            lastUpdatedMs = System.currentTimeMillis()
        )
        _xoxoState.value = updated
        if (mode == XoxoPlayMode.LIVE_TWO_PHONES) {
            ensureActivePlayHubGame(PlayTabGame.XOXO)
            broadcastXoxoIfLive(updated)
        }
    }

    fun makeXoxoMove(cellIndex: Int) {
        if (cellIndex !in 0..8) return
        val state = _xoxoState.value
        if (state.isGameOver || state.board[cellIndex].isNotEmpty()) return
        if (state.isHolyMolyTurn) return

        val self = _session.value.deviceOwner ?: _session.value.activeMember ?: FamilyMemberId.MITHUN
        if (!state.isHolyMolyPlaying && state.playMode == XoxoPlayMode.LIVE_TWO_PHONES && state.currentTurnMember != self) {
            val isParticipant = self == state.playerX || self == state.playerO
            if (isParticipant) {
                _uiFeedback.tryEmit("Waiting for ${state.currentTurnMember.displayName}'s turn!")
            } else {
                _uiFeedback.tryEmit("You're watching live — tap your name above to jump in!")
            }
            return
        }

        applyXoxoMoveInternal(cellIndex = cellIndex, isHolyMolyAction = false)
    }

    private fun applyXoxoMoveInternal(cellIndex: Int, isHolyMolyAction: Boolean) {
        val state = _xoxoState.value
        if (state.isGameOver || cellIndex !in 0..8 || state.board[cellIndex].isNotEmpty()) return

        val nextBoard = state.board.toMutableList()
        nextBoard[cellIndex] = state.currentTurn.name

        val winLine = findWinningLine(nextBoard, state.currentTurn.name)
        val winner = if (winLine.isNotEmpty()) state.currentTurn else null
        val isDraw = winner == null && nextBoard.none { it.isEmpty() }

        val updated = state.copy(
            board = nextBoard,
            currentTurn = if (winner == null && !isDraw) state.currentTurn.opposite() else state.currentTurn,
            winnerMark = winner,
            winningLine = winLine,
            isDraw = isDraw,
            xScore = state.xScore + if (winner == XoxoMark.X) 1 else 0,
            oScore = state.oScore + if (winner == XoxoMark.O) 1 else 0,
            drawScore = state.drawScore + if (isDraw) 1 else 0,
            lastUpdatedMs = System.currentTimeMillis()
        )
        _xoxoState.value = updated
        if (!updated.isHolyMolyPlaying) {
            ensureActivePlayHubGame(PlayTabGame.XOXO)
            broadcastXoxoIfLive(updated)
        }

        val moverName = if (isHolyMolyAction) "Holy Moly" else updated.displayNameForMark(state.currentTurn)
        when {
            winner != null && updated.winnerIsHolyMoly -> {
                recordFamilyActivityEvent(
                    actor = currentSelfMember(),
                    area = "PLAY",
                    summary = "Holy Moly won XOXO R${updated.roundNumber}!",
                    targetTabIndex = WorkspaceTab.PLAY.index
                )
                notifyHolyMolyGameEvent(
                    eventSummary = "Holy Moly got three O's in a row and won XOXO Round ${updated.roundNumber}! Giggle playfully and challenge ${updated.playerX.displayName} to a rematch!",
                    highPriority = true
                )
            }
            winner != null -> {
                awardIslandBonusStars(10, "🏆 $moverName won XOXO! +10 ★")
                recordFamilyActivityEvent(
                    actor = updated.winnerMember ?: currentSelfMember(),
                    area = "PLAY",
                    summary = "$moverName won XOXO R${updated.roundNumber}!",
                    targetTabIndex = WorkspaceTab.PLAY.index
                )
                notifyHolyMolyGameEvent(
                    eventSummary = "WOOHOO! $moverName got three in a row and WON XOXO Round ${updated.roundNumber}! Give them a huge superhero cheer!",
                    highPriority = true
                )
            }
            isDraw -> {
                awardIslandBonusStars(5, "🤝 XOXO tie! +5 ★")
                recordFamilyActivityEvent(
                    actor = currentSelfMember(),
                    area = "PLAY",
                    summary = "XOXO R${updated.roundNumber} ended in a tie!",
                    targetTabIndex = WorkspaceTab.PLAY.index
                )
                notifyHolyMolyGameEvent(
                    eventSummary = "XOXO Round ${updated.roundNumber} ended in a super close tie! Celebrate both players!",
                    highPriority = true
                )
            }
            isHolyMolyAction -> {
                notifyHolyMolyGameEvent(
                    eventSummary = "Holy Moly placed an O on square ${cellIndex + 1} in XOXO! Tell ${updated.playerX.displayName} it's their turn!",
                    highPriority = false
                )
            }
        }

        if (updated.isHolyMolyTurn) {
            scheduleHolyMolyXoxoTurnIfNeeded()
        }
    }

    private fun scheduleHolyMolyXoxoTurnIfNeeded() {
        val state = _xoxoState.value
        if (!state.isHolyMolyTurn) return
        val roundSnap = state.roundNumber
        val filledSnap = state.board.count { it.isNotEmpty() }

        holyMolyXoxoTurnJob?.cancel()
        holyMolyXoxoTurnJob = viewModelScope.launch {
            delay(740L)
            val current = _xoxoState.value
            if (!current.isHolyMolyTurn || current.roundNumber != roundSnap || current.board.count { it.isNotEmpty() } != filledSnap) {
                return@launch
            }
            val moveIdx = pickKidFriendlyHolyMolyXoxoCell(current.board)
            if (moveIdx != null) {
                com.example.ui.game.ArcadeAudioEngine.playBoardTap(isPlayerX = false)
                applyXoxoMoveInternal(cellIndex = moveIdx, isHolyMolyAction = true)
            }
        }
    }

    /**
     * Playful, kid-friendly XOXO move picker for Holy Moly (plays as O):
     * Smart enough to feel real and exciting, playful enough so 4–7 year olds win often!
     */
    private fun pickKidFriendlyHolyMolyXoxoCell(board: List<String>): Int? {
        val empty = board.indices.filter { board[it].isEmpty() }
        if (empty.isEmpty()) return null
        val rng = kotlin.random.Random

        fun findImmediateWin(mark: String): Int? {
            for (idx in empty) {
                val copy = board.toMutableList()
                copy[idx] = mark
                if (findWinningLine(copy, mark).isNotEmpty()) return idx
            }
            return null
        }

        // Take winning move ~70% of the time
        findImmediateWin("O")?.let { winIdx ->
            if (rng.nextFloat() < 0.70f) return winIdx
        }
        // Block player's winning move ~62% of the time so kids get awesome winning moments!
        findImmediateWin("X")?.let { blockIdx ->
            if (rng.nextFloat() < 0.62f) return blockIdx
        }
        // Center is fun half the time
        if (4 in empty && rng.nextFloat() < 0.55f) return 4
        // Prefer corners sometimes, otherwise playful random spot
        val corners = listOf(0, 2, 6, 8).filter { it in empty }
        if (corners.isNotEmpty() && rng.nextFloat() < 0.65f) return corners.random()
        return empty.random()
    }

    fun startNextXoxoRound() {
        holyMolyXoxoTurnJob?.cancel()
        val state = _xoxoState.value
        val nextStarter = state.startingMark.opposite()
        val updated = state.copy(
            board = List(9) { "" },
            currentTurn = nextStarter,
            startingMark = nextStarter,
            winnerMark = null,
            winningLine = emptyList(),
            isDraw = false,
            roundNumber = state.roundNumber + 1,
            lastUpdatedMs = System.currentTimeMillis()
        )
        _xoxoState.value = updated
        if (!updated.isHolyMolyPlaying) {
            ensureActivePlayHubGame(PlayTabGame.XOXO)
            broadcastXoxoIfLive(updated)
        } else if (updated.isHolyMolyTurn) {
            scheduleHolyMolyXoxoTurnIfNeeded()
        }
    }

    fun resetXoxoMatchScores() {
        holyMolyXoxoTurnJob?.cancel()
        val state = _xoxoState.value
        val updated = state.copy(
            board = List(9) { "" },
            currentTurn = XoxoMark.X,
            startingMark = XoxoMark.X,
            winnerMark = null,
            winningLine = emptyList(),
            isDraw = false,
            xScore = 0,
            oScore = 0,
            drawScore = 0,
            roundNumber = 1,
            lastUpdatedMs = System.currentTimeMillis()
        )
        _xoxoState.value = updated
        if (!updated.isHolyMolyPlaying) {
            ensureActivePlayHubGame(PlayTabGame.XOXO)
            broadcastXoxoIfLive(updated)
        }
    }

    private fun findWinningLine(board: List<String>, mark: String): List<Int> {
        val lines = listOf(
            listOf(0, 1, 2),
            listOf(3, 4, 5),
            listOf(6, 7, 8),
            listOf(0, 3, 6),
            listOf(1, 4, 7),
            listOf(2, 5, 8),
            listOf(0, 4, 8),
            listOf(2, 4, 6)
        )
        return lines.firstOrNull { line -> line.all { board[it] == mark } } ?: emptyList()
    }

    private fun broadcastXoxoIfLive(state: XoxoGameState) {
        viewModelScope.launch(Dispatchers.IO) {
            if (checkCurrentConnectivity()) {
                syncRepo.upsertXoxoGame(state)
            }
        }
        if (state.playMode != XoxoPlayMode.LIVE_TWO_PHONES) return
        val sender = _session.value.deviceOwner ?: _session.value.activeMember ?: FamilyMemberId.MITHUN
        val encoded = runCatching { json.encodeToString(state) }.getOrNull() ?: return
        realtimeSignaling.broadcastXoxoState(sender = sender, stateJson = encoded)
    }

    // --- Holy Moly Island — Live Shared Family World, Parachute Drops & Island Toys ---

    fun launchIslandFirework(normX: Float, normY: Float) {
        recordUserInteraction()
        val self = currentSelfMember()
        val now = System.currentTimeMillis()
        val clampedX = normX.coerceIn(0.08f, 0.92f)
        val clampedY = normY.coerceIn(0.08f, 0.56f)
        val event = IslandFireworkEvent(
            eventId = "fw_${now}_${(0..999).random()}",
            sender = self,
            normX = clampedX,
            normY = clampedY,
            colorSeed = (now % 6L).toInt(),
            timestampMs = now
        )
        _latestIslandFirework.value = event
        runCatching { json.encodeToString(event) }.getOrNull()?.let { payload ->
            realtimeSignaling.broadcastIslandFirework(sender = self, fireworkJson = payload)
        }
        // Every 3rd firework launched earns +2 Family Stars and syncs lightly
        val prev = _islandState.value
        val nextCount = prev.totalFireworksLaunched + 1
        val earnedStars = if (nextCount % 3 == 0) 2 else 0
        if (earnedStars > 0) {
            val updated = prev.copy(
                familyStars = prev.familyStars + earnedStars,
                totalFireworksLaunched = nextCount,
                statusBanner = "${self.displayName.substringBefore(" ")} lit sky! +$earnedStars ★",
                lastUpdatedMs = now
            )
            _islandState.value = updated
            broadcastIslandState(updated, persist = false)
        } else {
            _islandState.value = prev.copy(totalFireworksLaunched = nextCount)
        }
        if (nextCount % 5 == 0) {
            recordFamilyActivityEvent(
                actor = self,
                area = "WORLD",
                summary = "${_familyUnit.value.shortNameFor(self)} lit $nextCount sky fireworks!",
                targetTabIndex = WorkspaceTab.HOME.index
            )
        }
    }

    fun unlockIslandToy(toy: IslandToyType) {
        recordUserInteraction()
        val self = currentSelfMember()
        val now = System.currentTimeMillis()
        val prev = _islandState.value
        if (toy in prev.unlockedToys) return
        if (prev.familyStars < toy.starCost) return

        val updated = prev.copy(
            familyStars = (prev.familyStars - toy.starCost).coerceAtLeast(0),
            unlockedToys = prev.unlockedToys + toy,
            lastToyTriggerId = now,
            lastToyTriggered = toy,
            lastToyTriggeredBy = self,
            statusBanner = "${_familyUnit.value.shortNameFor(self)} unlocked ${toy.displayName} on Holy Moly Island!",
            lastUpdatedMs = now
        )
        _islandState.value = updated
        cacheIslandState(updated)
        broadcastIslandState(updated, persist = true)
        recordFamilyActivityEvent(
            actor = self,
            area = "WORLD",
            summary = "${_familyUnit.value.shortNameFor(self)} unlocked ${toy.displayName}!",
            targetTabIndex = WorkspaceTab.HOME.index
        )
        launchIslandFirework(toy.normX, (toy.normY - 0.16f).coerceIn(0.14f, 0.45f))
    }

    fun triggerIslandToy(toy: IslandToyType) {
        recordUserInteraction()
        val self = currentSelfMember()
        val now = System.currentTimeMillis()
        val prev = _islandState.value
        if (toy !in prev.unlockedToys) return

        val updated = prev.copy(
            familyStars = prev.familyStars + 3,
            lastToyTriggerId = now,
            lastToyTriggered = toy,
            lastToyTriggeredBy = self,
            statusBanner = "${self.displayName.substringBefore(" ")} activated ${toy.displayName}! ${toy.shortAction} +3 ⭐",
            lastUpdatedMs = now
        )
        _islandState.value = updated
        cacheIslandState(updated)
        broadcastIslandState(updated, persist = true)
    }

    private fun awardIslandBonusStars(stars: Int, banner: String) {
        if (stars <= 0) return
        val now = System.currentTimeMillis()
        val prev = _islandState.value
        val updated = prev.copy(
            familyStars = prev.familyStars + stars,
            statusBanner = banner,
            lastUpdatedMs = now
        )
        _islandState.value = updated
        cacheIslandState(updated)
        broadcastIslandState(updated, persist = true)
    }

    private fun loadCachedIslandState(familyId: String = _familyUnit.value.familyId): HolyMolyIslandState {
        val raw = devicePrefs.getString(islandCacheKey(familyId), null) ?: return HolyMolyIslandState()
        return runCatching { json.decodeFromString<HolyMolyIslandState>(raw) }
            .getOrDefault(HolyMolyIslandState())
    }

    private fun cacheIslandState(state: HolyMolyIslandState) {
        runCatching { json.encodeToString(state) }.getOrNull()?.let { encoded ->
            devicePrefs.edit().putString(islandCacheKey(), encoded).apply()
        }
    }

    private fun broadcastIslandState(state: HolyMolyIslandState, persist: Boolean) {
        cacheIslandState(state)
        val sender = currentSelfMember()
        val encoded = runCatching { json.encodeToString(state) }.getOrNull() ?: return
        publishLiveGameSnapshot(
            key = KinNestSyncRepository.LIVE_KEY_ISLAND,
            sender = sender,
            encoded = encoded,
            updatedAtMs = state.lastUpdatedMs,
            persistToCloud = persist
        ) { payload ->
            realtimeSignaling.broadcastIslandState(sender = sender, stateJson = payload)
        }
    }

    // =========================================================================
    // TREASURE TRAIL — MULTI-DAY FAMILY BOARD GAME (LIVE OR DROP-IN + JUDGE MOLY)
    // =========================================================================

    fun rollTreasureTrailDice(forHolyMoly: Boolean = false) {
        recordUserInteraction()
        val unit = _familyUnit.value
        val self = currentSelfMember()
        val rollerKey = if (forHolyMoly) TreasureTrailState.HOLY_MOLY_TOKEN_KEY else self.name
        val roll = (1..6).random()
        val outcome = TreasureTrailEngine.applyRoll(
            current = _treasureTrailState.value,
            familyUnit = unit,
            rollerKey = rollerKey,
            diceRoll = roll
        )
        _treasureTrailState.value = outcome.state
        broadcastTreasureTrailState(outcome.state, persist = true)
        if (outcome.bonusFamilyStars > 0) {
            awardIslandBonusStars(outcome.bonusFamilyStars, outcome.state.judgeBanner)
        }
        if (outcome.state.winnerKey != null) {
            incrementDailyWonderMeter()
        }
        outcome.activitySummary?.let { summary ->
            recordFamilyActivityEvent(
                actor = self,
                area = "PLAY",
                summary = summary,
                targetTabIndex = WorkspaceTab.PLAY.index
            )
        }
    }

    fun answerTreasureTrailChallenge(optionIndex: Int) {
        recordUserInteraction()
        val unit = _familyUnit.value
        val self = currentSelfMember()
        val outcome = TreasureTrailEngine.resolveChallenge(
            current = _treasureTrailState.value,
            familyUnit = unit,
            selectedOptionIndex = optionIndex
        )
        _treasureTrailState.value = outcome.state
        broadcastTreasureTrailState(outcome.state, persist = true)
        incrementDailyWonderMeter()
        if (outcome.bonusFamilyStars > 0) {
            awardIslandBonusStars(outcome.bonusFamilyStars, outcome.state.judgeBanner)
        }
        outcome.activitySummary?.let { summary ->
            recordFamilyActivityEvent(
                actor = self,
                area = "PLAY",
                summary = summary,
                targetTabIndex = WorkspaceTab.PLAY.index
            )
        }
    }

    fun toggleTreasureTrailHolyMolyPlayer() {
        recordUserInteraction()
        val unit = _familyUnit.value
        val now = System.currentTimeMillis()
        val prev = TreasureTrailEngine.ensurePlayersSynced(_treasureTrailState.value, unit, now)
        val nextInclude = !prev.includeHolyMolyPlayer
        val nextKeys = unit.activeSlots.map { it.name } +
            if (nextInclude) listOf(TreasureTrailState.HOLY_MOLY_TOKEN_KEY) else emptyList()
        val updated = TreasureTrailEngine.ensurePlayersSynced(
            prev.copy(
                includeHolyMolyPlayer = nextInclude,
                suggestedTurnKey = if (prev.suggestedTurnKey in nextKeys) prev.suggestedTurnKey else nextKeys.first(),
                judgeBanner = if (nextInclude) {
                    "Holy Moly joined as Player & Judge!"
                } else {
                    "Holy Moly is judging from the sidelines!"
                },
                lastUpdatedMs = now
            ),
            unit,
            now
        )
        _treasureTrailState.value = updated
        broadcastTreasureTrailState(updated, persist = true)
    }

    fun startNextTreasureTrailChapter() {
        recordUserInteraction()
        val unit = _familyUnit.value
        val prev = _treasureTrailState.value
        val nextChapter = TreasureTrailEngine.createInitialState(
            familyUnit = unit,
            chapterNumber = prev.chapterNumber + 1,
            existingCrowns = prev.seasonCrowns,
            includeHolyMoly = prev.includeHolyMolyPlayer
        )
        _treasureTrailState.value = nextChapter
        broadcastTreasureTrailState(nextChapter, persist = true)
        recordFamilyActivityEvent(
            actor = currentSelfMember(),
            area = "PLAY",
            summary = "Started Treasure Trail Chapter ${nextChapter.chapterNumber}!",
            targetTabIndex = WorkspaceTab.PLAY.index
        )
    }

    private fun loadCachedTreasureTrailState(
        familyId: String = _familyUnit.value.familyId,
        unit: FamilyUnit = _familyUnit.value
    ): TreasureTrailState {
        val raw = devicePrefs.getString(treasureTrailCacheKey(familyId), null)
            ?: return TreasureTrailEngine.createInitialState(unit)
        val decoded = runCatching { json.decodeFromString<TreasureTrailState>(raw) }.getOrNull()
            ?: return TreasureTrailEngine.createInitialState(unit)
        return TreasureTrailEngine.ensurePlayersSynced(decoded, unit)
    }

    private fun cacheTreasureTrailState(state: TreasureTrailState) {
        runCatching { json.encodeToString(state) }.getOrNull()?.let { encoded ->
            devicePrefs.edit().putString(treasureTrailCacheKey(), encoded).apply()
        }
    }

    private fun broadcastTreasureTrailState(state: TreasureTrailState, persist: Boolean) {
        cacheTreasureTrailState(state)
        val sender = currentSelfMember()
        val encoded = runCatching { json.encodeToString(state) }.getOrNull() ?: return
        publishLiveGameSnapshot(
            key = KinNestSyncRepository.LIVE_KEY_TREASURE_TRAIL,
            sender = sender,
            encoded = encoded,
            updatedAtMs = state.lastUpdatedMs,
            persistToCloud = persist
        ) { payload ->
            realtimeSignaling.broadcastTreasureTrailState(sender = sender, stateJson = payload)
        }
    }

    // =========================================================================
    // SHOW & DISCOVER — 5-DAY REAL-WORLD MYSTERIES, STICKER ALBUM & SLEEPY LAMP
    // =========================================================================

    fun completeDiscoveryStep(stepId: String) {
        recordUserInteraction()
        val self = currentSelfMember()
        val actorName = _familyUnit.value.shortNameFor(self)
        val outcome = ShowAndDiscoverEngine.completeStep(
            current = _showDiscoverState.value,
            stepId = stepId,
            actorName = actorName
        )
        if (outcome.earnedStars <= 0) return
        _showDiscoverState.value = outcome.state
        broadcastShowDiscoverState(outcome.state, persist = true)
        awardIslandBonusStars(outcome.earnedStars, outcome.state.lastBanner)
        recordFamilyActivityEvent(
            actor = self,
            area = "PLAY",
            summary = outcome.activitySummary,
            targetTabIndex = WorkspaceTab.PLAY.index
        )
        outcome.unlockedSticker?.let { sticker ->
            addManualHolyMolyMemory(
                aboutMember = actorName,
                fact = "$actorName unlocked ${sticker.stickerEmoji} ${sticker.stickerName} in Show & Discover!"
            )
            notifyHolyMolyGameEvent(
                eventSummary = "$actorName just unlocked the ${sticker.stickerName} sticker (${sticker.title}) in Show & Discover! Celebrate with them!",
                highPriority = true
            )
        }
    }

    fun selectDiscoveryMystery(index: Int) {
        recordUserInteraction()
        val updated = ShowAndDiscoverEngine.selectMystery(_showDiscoverState.value, index)
        _showDiscoverState.value = updated
        broadcastShowDiscoverState(updated, persist = true)
    }

    fun dismissSleepyLampForOneMore() {
        recordUserInteraction()
        val updated = ShowAndDiscoverEngine.allowOneMoreToday(_showDiscoverState.value)
        _showDiscoverState.value = updated
        broadcastShowDiscoverState(updated, persist = true)
        _uiFeedback.tryEmit("🌙 Sleepy Lamp paused for 1 bonus round today!")
    }

    private fun incrementDailyWonderMeter() {
        val updated = ShowAndDiscoverEngine.recordWonderActivity(_showDiscoverState.value)
        _showDiscoverState.value = updated
        broadcastShowDiscoverState(updated, persist = true)
    }

    private fun loadCachedShowDiscoverState(
        familyId: String = _familyUnit.value.familyId
    ): ShowAndDiscoverState {
        val raw = devicePrefs.getString(showDiscoverCacheKey(familyId), null)
            ?: return ShowAndDiscoverState()
        return runCatching { json.decodeFromString<ShowAndDiscoverState>(raw) }.getOrNull()
            ?: ShowAndDiscoverState()
    }

    private fun cacheShowDiscoverState(state: ShowAndDiscoverState) {
        runCatching { json.encodeToString(state) }.getOrNull()?.let { encoded ->
            devicePrefs.edit().putString(showDiscoverCacheKey(), encoded).apply()
        }
    }

    private fun broadcastShowDiscoverState(state: ShowAndDiscoverState, persist: Boolean) {
        cacheShowDiscoverState(state)
        val sender = currentSelfMember()
        val encoded = runCatching { json.encodeToString(state) }.getOrNull() ?: return
        publishLiveGameSnapshot(
            key = KinNestSyncRepository.LIVE_KEY_SHOW_DISCOVER,
            sender = sender,
            encoded = encoded,
            updatedAtMs = state.lastUpdatedMs,
            persistToCloud = persist
        ) { payload ->
            realtimeSignaling.broadcastShowDiscoverState(sender = sender, stateJson = payload)
        }
    }

    // =========================================================================
    // HOLY MOLY — 4TH FAMILY MEMBER (GEMINI LIVE VOICE + SHARED FAMILY MEMORY)
    // =========================================================================

    fun startHolyMolyVoiceSession(withVideo: Boolean = false) {
        recordUserInteraction()
        val speaker = currentSelfMember()
        val island = _islandState.value
        holyMolyLiveManager.startVoiceConversation(
            speaker = speaker,
            memory = _holyMolyMemory.value,
            islandStars = island.familyStars,
            unlockedToys = island.unlockedToys.toSet(),
            isVideoCallMode = withVideo,
            manageSystemAudio = true,
            familyUnit = _familyUnit.value,
            onMemorySaved = { aboutMember, fact, learnedFrom ->
                saveHolyMolyMemoryFactInternal(aboutMember, fact, learnedFrom)
            },
            onTurnCompleted = { turn ->
                recordHolyMolyConversationTurn(turn)
            }
        )
    }

    fun startHolyMolyPlayAreaVoice() {
        recordUserInteraction()
        val speaker = currentSelfMember()
        val island = _islandState.value
        val activeGameLabel = _playHubState.value.activeGame.displayName
        holyMolyLiveManager.startVoiceConversation(
            speaker = speaker,
            memory = _holyMolyMemory.value,
            islandStars = island.familyStars,
            unlockedToys = island.unlockedToys.toSet(),
            isVideoCallMode = false,
            manageSystemAudio = true,
            playAreaGameName = activeGameLabel,
            familyUnit = _familyUnit.value,
            onMemorySaved = { aboutMember, fact, learnedFrom ->
                saveHolyMolyMemoryFactInternal(aboutMember, fact, learnedFrom)
            },
            onTurnCompleted = { turn ->
                recordHolyMolyConversationTurn(turn)
            }
        )
    }

    // =========================================================================
    // WORD MATCH MINI-GAME (INSIDE PLAY ARENA)
    // =========================================================================

    fun toggleMagicSound() {
        recordUserInteraction()
        adamEnglishCoach.toggleSoundEnabled()
    }

    fun clearMagicError() {
        adamEnglishCoach.clearError()
    }

    fun selectVocabLevel(levelId: String) {
        recordUserInteraction()
        adamEnglishCoach.selectVocabLevel(levelId)
    }

    fun generateBonusVocabLevel() {
        recordUserInteraction()
        adamEnglishCoach.generateBonusVocabLevel()
    }

    fun tapVocabClueTile(pairId: String) {
        recordUserInteraction()
        adamEnglishCoach.tapClueTile(pairId)
    }

    fun tapVocabWordTile(pairId: String) {
        recordUserInteraction()
        adamEnglishCoach.tapWordTile(pairId)
    }

    fun useVocabHintWand() {
        recordUserInteraction()
        adamEnglishCoach.useHintWand()
    }

    fun replayVocabLevel() {
        recordUserInteraction()
        adamEnglishCoach.replayActiveLevel()
    }

    fun unwrapPendingMagicGift() {
        recordUserInteraction()
        adamEnglishCoach.unwrapPendingGift()
    }

    fun dismissGiftAndAdvanceLevel() {
        recordUserInteraction()
        adamEnglishCoach.dismissGiftCelebrationAndAdvance()
    }

    fun celebrateUnlockedGift(gift: MagicGiftReward) {
        recordUserInteraction()
        adamEnglishCoach.speakText("${gift.name}! ${gift.funNote}", slow = false)
    }

    fun speakVocabWord(word: String) {
        recordUserInteraction()
        adamEnglishCoach.speakWord(word)
    }

    fun notifyHolyMolyGameEvent(eventSummary: String, highPriority: Boolean = false) {
        holyMolyLiveManager.sendGameEventCommentary(eventSummary, highPriority = highPriority)
    }

    fun sendHolyMolyCameraFrame(jpegBytes: ByteArray) {
        holyMolyLiveManager.sendLiveVideoFrame(jpegBytes)
    }

    fun setHolyMolyCameraStreaming(active: Boolean) {
        holyMolyLiveManager.setCameraStreamingActive(active)
    }

    fun stopHolyMolyVoiceSession() {
        val speaker = currentSelfMember()
        holyMolyLiveManager.stopVoiceConversation(
            onExtractedMemories = { extracted ->
                extracted.forEach { (about, fact) ->
                    saveHolyMolyMemoryFactInternal(about, fact, speaker)
                }
            }
        )
    }

    // =========================================================================
    // HOLY MOLY INSIDE 2- OR 3-CALLER FAMILY VIDEO CALL (EXCLUSIVE 1-CAMERA LOCK)
    // =========================================================================

    /**
     * Toggles Holy Moly's live camera access inside an active 2- or 3-person family video call.
     * Enforces the strict exclusive 1-camera rule:
     * - First caller who switches it ON becomes the sole [HolyMolyInCallVisionState.ownerMember].
     * - All other callers are locked out until the owner switches it OFF.
     * - When the owner switches it OFF, every caller's switch unlocks immediately.
     */
    fun toggleHolyMolyInCallCamera() {
        recordUserInteraction()
        val self = _session.value.activeMember ?: FamilyMemberId.MITHUN
        val current = _holyMolyInCallVision.value

        // 1. If WE currently own Holy Moly's camera -> turn it OFF and release the lock!
        if (current.ownerMember == self) {
            releaseHolyMolyInCallCamera(broadcast = true)
            _uiFeedback.tryEmit("Holy Moly camera off — anyone in the call can switch it on now!")
            return
        }

        // 2. If ANOTHER caller currently owns it -> strictly locked until they switch it off!
        val existingOwner = current.ownerMember
        if (existingOwner != null && existingOwner != self) {
            _uiFeedback.tryEmit(
                "🔒 ${existingOwner.displayName.substringBefore(" ")} is sharing their camera with Holy Moly right now. Wait until they switch it off!"
            )
            return
        }

        // 3. Unlocked! Claim exclusive ownership for this caller and start live camera vision!
        val claimedAt = System.currentTimeMillis()
        _holyMolyInCallVision.value = HolyMolyInCallVisionState(
            ownerMember = self,
            claimedAtMs = claimedAt,
            isConnecting = true,
            isSpeaking = false,
            liveCaption = "",
            framesSentCount = 0
        )

        val participantsLabel = _callState.value.participants
            .map { it.memberId.displayName }
            .distinct()
            .joinToString(", ")
            .ifBlank { self.displayName }

        viewModelScope.launch {
            // Ensure local WebRTC camera is ON so Holy Moly has a real live camera feed to see
            if (!_callState.value.isLocalCameraOn) {
                val camEnabled = webRtcEngine.setCameraEnabled(true)
                if (!camEnabled) {
                    _holyMolyInCallVision.value = HolyMolyInCallVisionState()
                    _uiFeedback.tryEmit("Turn on camera permission first so Holy Moly can see!")
                    return@launch
                }
                _callState.update { state ->
                    state.copy(
                        isLocalCameraOn = true,
                        isVoiceCallMode = false,
                        participants = state.participants.map {
                            if (it.memberId == self) it.copy(isCameraEnabled = true) else it
                        }
                    )
                }
                delay(220L)
            }

            // Broadcast CLAIM immediately across all WebRTC peers so their toggle locks
            webRtcEngine.broadcastHolyMolyCallVision(
                sender = self,
                action = "CLAIM",
                owner = self,
                claimedAtMs = claimedAt,
                isConnecting = true,
                isSpeaking = false,
                liveCaption = ""
            )

            // Attach zero-conflict WebRTC VideoSink directly to our active localVideoTrack
            var attached = webRtcEngine.startHolyMolyFrameSampling { jpegBytes ->
                holyMolyLiveManager.sendLiveVideoFrame(jpegBytes)
            }
            if (!attached) {
                delay(350L)
                attached = webRtcEngine.startHolyMolyFrameSampling { jpegBytes ->
                    holyMolyLiveManager.sendLiveVideoFrame(jpegBytes)
                }
            }

            val island = _islandState.value
            holyMolyLiveManager.startVoiceConversation(
                speaker = self,
                memory = _holyMolyMemory.value,
                islandStars = island.familyStars,
                unlockedToys = island.unlockedToys.toSet(),
                isVideoCallMode = true,
                manageSystemAudio = false, // WebRTC already owns MODE_IN_COMMUNICATION & speakerphone
                inCallParticipantsLabel = participantsLabel,
                familyUnit = _familyUnit.value,
                onLiveStatusUpdate = { isConnecting, isSpeaking, caption, framesSent ->
                    val latest = _holyMolyInCallVision.value
                    if (latest.ownerMember == self) {
                        val updated = latest.copy(
                            isConnecting = isConnecting,
                            isSpeaking = isSpeaking,
                            liveCaption = caption,
                            framesSentCount = framesSent
                        )
                        _holyMolyInCallVision.value = updated
                        viewModelScope.launch {
                            webRtcEngine.broadcastHolyMolyCallVision(
                                sender = self,
                                action = "STATUS",
                                owner = self,
                                claimedAtMs = updated.claimedAtMs,
                                isConnecting = isConnecting,
                                isSpeaking = isSpeaking,
                                liveCaption = caption,
                                framesSentCount = framesSent
                            )
                        }
                    }
                },
                onMemorySaved = { aboutMember, fact, learnedFrom ->
                    saveHolyMolyMemoryFactInternal(aboutMember, fact, learnedFrom)
                },
                onTurnCompleted = { turn ->
                    recordHolyMolyConversationTurn(turn)
                }
            )
        }
    }

    private fun releaseHolyMolyInCallCamera(broadcast: Boolean) {
        val self = _session.value.activeMember ?: FamilyMemberId.MITHUN
        val prevOwner = _holyMolyInCallVision.value.ownerMember
        webRtcEngine.stopHolyMolyFrameSampling()
        _holyMolyInCallVision.value = HolyMolyInCallVisionState()
        holyMolyLiveManager.stopVoiceConversation(
            onExtractedMemories = { extracted ->
                extracted.forEach { (about, fact) ->
                    saveHolyMolyMemoryFactInternal(about, fact, self)
                }
            }
        )
        if (broadcast && prevOwner == self) {
            viewModelScope.launch {
                webRtcEngine.broadcastHolyMolyCallVision(
                    sender = self,
                    action = "RELEASE",
                    owner = self
                )
            }
        }
    }

    private fun handleIncomingHolyMolyCallVisionPacket(packet: WebRtcDataPacket.HolyMolyCallVisionPacket) {
        val self = _session.value.activeMember ?: FamilyMemberId.MITHUN
        val sender = runCatching { FamilyMemberId.valueOf(packet.senderId) }.getOrNull() ?: return
        if (sender == self) return
        val remoteOwner = packet.ownerId.takeIf { it.isNotBlank() }?.let {
            runCatching { FamilyMemberId.valueOf(it) }.getOrNull()
        }

        when (packet.action.uppercase()) {
            "CLAIM" -> {
                val claimedOwner = remoteOwner ?: sender
                val current = _holyMolyInCallVision.value
                when {
                    current.ownerMember == null -> {
                        _holyMolyInCallVision.value = HolyMolyInCallVisionState(
                            ownerMember = claimedOwner,
                            claimedAtMs = packet.claimedAtMs,
                            isConnecting = packet.isConnecting,
                            isSpeaking = packet.isSpeaking,
                            liveCaption = packet.liveCaption,
                            framesSentCount = packet.framesSentCount
                        )
                        _uiFeedback.tryEmit(
                            "👀 ${claimedOwner.displayName.substringBefore(" ")} turned on Holy Moly's camera!"
                        )
                    }
                    current.ownerMember == self -> {
                        // Deterministic tie-breaker if two callers tapped simultaneously:
                        // earliest timestamp wins; exact ms tie breaks alphabetically by member name.
                        val remoteWins = (packet.claimedAtMs > 0L && packet.claimedAtMs < current.claimedAtMs) ||
                            (packet.claimedAtMs == current.claimedAtMs && claimedOwner.name < self.name)
                        if (remoteWins) {
                            // Yield cleanly without broadcasting RELEASE so winner keeps the lock
                            releaseHolyMolyInCallCamera(broadcast = false)
                            _holyMolyInCallVision.value = HolyMolyInCallVisionState(
                                ownerMember = claimedOwner,
                                claimedAtMs = packet.claimedAtMs,
                                isConnecting = packet.isConnecting,
                                isSpeaking = packet.isSpeaking,
                                liveCaption = packet.liveCaption,
                                framesSentCount = packet.framesSentCount
                            )
                            _uiFeedback.tryEmit(
                                "🔒 ${claimedOwner.displayName.substringBefore(" ")} switched on Holy Moly's camera first!"
                            )
                        } else {
                            // Re-assert our winning claim so remote yields to us
                            viewModelScope.launch {
                                webRtcEngine.broadcastHolyMolyCallVision(
                                    sender = self,
                                    action = "CLAIM",
                                    owner = self,
                                    claimedAtMs = current.claimedAtMs,
                                    isConnecting = current.isConnecting,
                                    isSpeaking = current.isSpeaking,
                                    liveCaption = current.liveCaption,
                                    framesSentCount = current.framesSentCount
                                )
                            }
                        }
                    }
                    current.ownerMember == claimedOwner -> {
                        _holyMolyInCallVision.value = current.copy(
                            isConnecting = packet.isConnecting,
                            isSpeaking = packet.isSpeaking,
                            liveCaption = packet.liveCaption.ifBlank { current.liveCaption },
                            framesSentCount = maxOf(current.framesSentCount, packet.framesSentCount)
                        )
                    }
                }
            }
            "RELEASE" -> {
                val current = _holyMolyInCallVision.value
                val releasedOwner = remoteOwner ?: sender
                if (current.ownerMember == releasedOwner) {
                    _holyMolyInCallVision.value = HolyMolyInCallVisionState()
                    _uiFeedback.tryEmit(
                        "✨ ${releasedOwner.displayName.substringBefore(" ")} switched off Holy Moly's camera — now unlocked!"
                    )
                }
            }
            "STATUS" -> {
                val statusOwner = remoteOwner ?: sender
                val current = _holyMolyInCallVision.value
                if (current.ownerMember == null || current.ownerMember == statusOwner) {
                    _holyMolyInCallVision.value = HolyMolyInCallVisionState(
                        ownerMember = statusOwner,
                        claimedAtMs = packet.claimedAtMs.takeIf { it > 0L } ?: current.claimedAtMs,
                        isConnecting = packet.isConnecting,
                        isSpeaking = packet.isSpeaking,
                        liveCaption = packet.liveCaption,
                        framesSentCount = packet.framesSentCount
                    )
                }
            }
            "SYNC_REQ" -> {
                val current = _holyMolyInCallVision.value
                if (current.ownerMember == self) {
                    viewModelScope.launch {
                        webRtcEngine.broadcastHolyMolyCallVision(
                            sender = self,
                            action = "CLAIM",
                            owner = self,
                            claimedAtMs = current.claimedAtMs,
                            isConnecting = current.isConnecting,
                            isSpeaking = current.isSpeaking,
                            liveCaption = current.liveCaption,
                            framesSentCount = current.framesSentCount
                        )
                    }
                }
            }
        }
    }

    fun toggleHolyMolyMicMute() {
        recordUserInteraction()
        holyMolyLiveManager.toggleMicMute()
    }

    fun toggleHolyMolySpeakerphone() {
        recordUserInteraction()
        holyMolyLiveManager.toggleSpeakerphone()
    }

    fun clearHolyMolyLiveError() {
        holyMolyLiveManager.clearError()
    }

    fun clearHolyMolySavedMemoryBanner() {
        holyMolyLiveManager.clearSavedMemoryBanner()
    }

    fun selectHolyMolyVoice(voice: HolyMolyVoiceOption) {
        recordUserInteraction()
        val now = System.currentTimeMillis()
        val updated = _holyMolyMemory.value.copy(
            selectedVoiceId = voice.voiceId,
            lastUpdatedMs = now
        )
        _holyMolyMemory.value = updated
        persistHolyMolyMemory(updated)
        _uiFeedback.tryEmit("Holy Moly's voice set to ${voice.label} ✨")
    }

    fun sendHolyMolyTextMessage(text: String) {
        recordUserInteraction()
        val speaker = currentSelfMember()
        val island = _islandState.value
        holyMolyLiveManager.sendTextMessage(
            text = text,
            speaker = speaker,
            memory = _holyMolyMemory.value,
            islandStars = island.familyStars,
            unlockedToys = island.unlockedToys.toSet(),
            familyUnit = _familyUnit.value,
            onTurnCompleted = { turn ->
                recordHolyMolyConversationTurn(turn)
            },
            onExtractedMemories = { extracted ->
                extracted.forEach { (about, fact) ->
                    saveHolyMolyMemoryFactInternal(about, fact, speaker)
                }
            }
        )
    }

    fun addManualHolyMolyMemory(aboutMember: String, fact: String) {
        val clean = fact.trim()
        if (clean.isEmpty()) return
        recordUserInteraction()
        saveHolyMolyMemoryFactInternal(
            aboutMember = aboutMember.uppercase().takeIf { it in setOf("ZAYN", "MITHUN", "MAFITHA", "FAMILY") } ?: "FAMILY",
            fact = clean,
            learnedFrom = currentSelfMember()
        )
        _uiFeedback.tryEmit("Holy Moly will remember that! ⭐")
    }

    fun deleteHolyMolyMemoryFact(factId: String) {
        if (factId.startsWith("seed_")) return
        recordUserInteraction()
        val now = System.currentTimeMillis()
        val current = _holyMolyMemory.value
        val updated = current.copy(
            facts = current.facts.filterNot { it.id == factId },
            lastUpdatedMs = now
        )
        _holyMolyMemory.value = updated
        persistHolyMolyMemory(updated)
    }

    private fun saveHolyMolyMemoryFactInternal(
        aboutMember: String,
        fact: String,
        learnedFrom: FamilyMemberId
    ) {
        val clean = fact.trim().take(220)
        if (clean.length < 4) return
        val current = _holyMolyMemory.value
        val normalized = clean.lowercase()
        val alreadyExists = current.facts.any {
            it.fact.trim().lowercase() == normalized ||
                (it.aboutMember == aboutMember && it.fact.lowercase().contains(normalized))
        }
        if (alreadyExists) return

        val now = System.currentTimeMillis()
        val newFact = HolyMolyMemoryFact(
            id = "mem_${now}_${clean.hashCode().toUInt().toString(16).take(6)}",
            aboutMember = aboutMember,
            fact = clean,
            learnedFrom = learnedFrom.name,
            timestampMs = now
        )
        val keptSeeds = current.facts.filter { it.id.startsWith("seed_") }
        val dynamicFacts = (current.facts.filterNot { it.id.startsWith("seed_") } + newFact).takeLast(36)
        val updated = current.copy(
            facts = keptSeeds + dynamicFacts,
            lastUpdatedMs = now
        )
        _holyMolyMemory.value = updated
        persistHolyMolyMemory(updated)
    }

    private fun recordHolyMolyConversationTurn(turn: HolyMolyConversationTurn) {
        val now = System.currentTimeMillis()
        val current = _holyMolyMemory.value
        if (current.recentTurns.any { it.id == turn.id }) return
        val updated = current.copy(
            recentTurns = (current.recentTurns + turn).takeLast(40),
            lastSpokenWith = turn.speakerMember,
            totalConversations = current.totalConversations + 1,
            lastUpdatedMs = now
        )
        _holyMolyMemory.value = updated
        persistHolyMolyMemory(updated)
    }

    fun recordFamilyActivityEvent(
        actor: FamilyMemberId = currentSelfMember(),
        area: String,
        summary: String,
        targetTabIndex: Int
    ) {
        val clean = summary.trim().take(80)
        if (clean.isEmpty()) return
        val now = System.currentTimeMillis()
        val event = FamilyActivityEvent(
            id = "act_${now}_${clean.hashCode().toUInt().toString(16).take(6)}",
            actor = actor,
            area = area,
            summary = clean,
            targetTabIndex = targetTabIndex,
            timestampMs = now
        )
        val current = _holyMolyMemory.value
        val updated = current.copy(
            activityLog = (current.activityLog + event).takeLast(30),
            lastUpdatedMs = now
        )
        _holyMolyMemory.value = updated
        persistHolyMolyMemory(updated)
    }

    private fun mergeHolyMolyMemory(
        local: HolyMolyMemoryState,
        remote: HolyMolyMemoryState
    ): HolyMolyMemoryState {
        val newest = if (remote.lastUpdatedMs >= local.lastUpdatedMs) remote else local
        val mergedFacts = (local.facts + remote.facts)
            .distinctBy { it.id }
            .sortedBy { it.timestampMs }
        val keptSeeds = mergedFacts.filter { it.id.startsWith("seed_") }
            .ifEmpty { HolyMolyMemoryState.defaultSeedFacts() }
        val dynamicFacts = mergedFacts.filterNot { it.id.startsWith("seed_") }.takeLast(36)
        val mergedTurns = (local.recentTurns + remote.recentTurns)
            .distinctBy { it.id }
            .sortedBy { it.timestampMs }
            .takeLast(40)
        val mergedActivity = (local.activityLog + remote.activityLog)
            .distinctBy { it.id }
            .sortedBy { it.timestampMs }
            .takeLast(30)
        return newest.copy(
            facts = keptSeeds + dynamicFacts,
            recentTurns = mergedTurns,
            activityLog = mergedActivity,
            totalConversations = maxOf(local.totalConversations, remote.totalConversations),
            lastUpdatedMs = maxOf(local.lastUpdatedMs, remote.lastUpdatedMs)
        )
    }

    private fun loadCachedHolyMolyMemory(
        familyId: String = _familyUnit.value.familyId,
        family: FamilyUnit = _familyUnit.value
    ): HolyMolyMemoryState {
        val seeds = HolyMolyMemoryState.seedFactsForFamily(family)
        val raw = devicePrefs.getString(holyMolyMemoryCacheKey(familyId), null)
            ?: return HolyMolyMemoryState(facts = seeds)
        val decoded = runCatching { json.decodeFromString<HolyMolyMemoryState>(raw) }.getOrNull()
            ?: return HolyMolyMemoryState(facts = seeds)
        val hasSeeds = decoded.facts.any { it.id.startsWith("seed_") }
        return if (hasSeeds) decoded else decoded.copy(facts = seeds + decoded.facts)
    }

    private fun cacheHolyMolyMemory(state: HolyMolyMemoryState) {
        runCatching { json.encodeToString(state) }.getOrNull()?.let { encoded ->
            devicePrefs.edit().putString(holyMolyMemoryCacheKey(), encoded).apply()
        }
    }

    private fun persistHolyMolyMemory(state: HolyMolyMemoryState) {
        cacheHolyMolyMemory(state)
        val sender = currentSelfMember()
        val encoded = runCatching { json.encodeToString(state) }.getOrNull() ?: return
        publishLiveGameSnapshot(
            key = KinNestSyncRepository.LIVE_KEY_HOLY_MOLY_MEMORY,
            sender = sender,
            encoded = encoded,
            updatedAtMs = state.lastUpdatedMs,
            persistToCloud = true
        ) { payload ->
            realtimeSignaling.broadcastHolyMolyMemory(sender = sender, memoryJson = payload)
        }
    }

    override fun onCleared() {
        super.onCleared()
        holyMolyLiveManager.release()
        adamEnglishCoach.release()
        snapRopeSimJob?.cancel()
        holyMolyXoxoTurnJob?.cancel()
        holyMolySnapRopeTurnJob?.cancel()
        presenceLoopJob?.cancel()
        realtimeSignaling.disconnectGracefully(offlineMember = _session.value.deviceOwner)
        webRtcEngine.disconnect()
        voiceCapture.release()
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        networkCallback?.let { runCatching { cm.unregisterNetworkCallback(it) } }
    }

    private data class WebRtcRoomSnapshot(
        val connected: Set<FamilyMemberId>,
        val speaking: Set<FamilyMemberId>,
        val tracks: Map<FamilyMemberId, org.webrtc.VideoTrack>,
        val muted: Set<FamilyMemberId>,
        val liveActive: Boolean
    )

    companion object {
        private const val PREFS_DEVICE_BINDING = "holymoly_device_binding"
        private const val KEY_ASSIGNED_MEMBER = "logged_in_member_v2"
        private const val KEY_FAMILY_UNIT_JSON = "active_family_unit_v1"
        private const val KEY_LOCAL_PIN_HASHES = "active_family_pin_hashes_v1"
        private const val KEY_FAMILY_SESSION_TOKEN = "active_family_session_token_v1"
        private const val KEY_ISLAND_STATE_CACHE = "holy_moly_island_state_v1"
        private const val KEY_HOLY_MOLY_MEMORY_CACHE = "holy_moly_memory_state_v1"
        private const val KEY_TREASURE_TRAIL_CACHE = "holy_moly_treasure_trail_v1"
        private const val KEY_SHOW_DISCOVER_CACHE = "holy_moly_show_discover_v1"
        private const val PRESENCE_TIMEOUT_MS = 35_000L
        private const val IDLE_AWAY_TIMEOUT_MS = 180_000L
    }
}
