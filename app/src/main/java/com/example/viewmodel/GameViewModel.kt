package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.combat.BattleLaunchConfig
import com.example.combat.BattleResultSummary
import com.example.data.GameDataRepository
import com.example.data.GameRepository
import com.example.data.OfflineGameRepository
import com.example.data.OfflineSaveCorruptionException
import com.example.data.OfflineSaveExportResult
import com.example.data.OfflineSaveImportDialogState
import com.example.data.OfflineSaveImportPreview
import com.example.data.OfflineSaveImportValidationException
import com.example.data.OfflineSaveRecoveryState
import com.example.data.OfflineSaveTransferUiState
import com.example.data.OfflineSaveUnsupportedVersionException
import com.example.data.OfflineSaveValidationErrorCode
import com.example.data.OfflineSaveWriteException
import com.example.model.AuricConquerorRules
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.Clan
import com.example.model.ClanMessage
import com.example.model.ColorCrystalTrialCatalog
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.ExpeditionCompletionReport
import com.example.model.ExpeditionDifficulty
import com.example.model.GameCatalog
import com.example.model.LeaderboardEntry
import com.example.model.LeaderboardValidator
import com.example.model.MaterialFarmingCatalog
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.ProfileCatalog
import com.example.model.PvpLog
import com.example.model.PvpProfile
import com.example.model.RangerMasteryCatalog
import com.example.model.RangerSeason
import com.example.model.SavedCarrierConfiguration
import com.example.model.CarrierValidationResult
import com.example.model.CarrierZordCatalog
import com.example.model.CarrierConflictValidator
import com.example.model.PyramidasAcquisitionPolicy
import com.example.model.PyramidasDropSource
import com.example.model.SavedFormationManager
import com.example.model.SeasonPassTrackId
import com.example.model.CodexRewardSection
import com.example.model.CodexSessionState
import com.example.model.SpecialCampaignCatalog
import com.example.model.SpecialOpsCatalog
import com.example.model.StoryDifficulty
import com.example.model.TacticalGridEngine
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordMasteryCatalog
import com.example.model.TutorialMessageDef
import com.example.model.TutorialSectionId
import com.example.model.Alpha5TutorialCatalog
import com.example.ui.state.ActivityDomain
import com.example.ui.state.BattlePassUiTempState
import com.example.ui.state.ColorCrystalTrialsUiTempState
import com.example.ui.state.CombatHubUiTempState
import com.example.ui.state.CredExchangeUiTempState
import com.example.ui.state.ExpeditionHubUiTempState
import com.example.ui.state.RosterUiTempState
import com.example.ui.state.TabSessionSnapshot
import com.example.ui.state.TabSessionStateStore
import com.example.ui.state.UiMenuScope
import com.example.ui.state.ZordsUiTempState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface StartupRecoveryUiState {
    val isBlockingError: Boolean get() = false
    val blockingErrorMessage: String? get() = null

    data object Initializing : StartupRecoveryUiState

    data class Ready(
        val reconciliationWarning: String? = null,
        val quarantineWarning: String? = null,
    ) : StartupRecoveryUiState

    data class RecoveredFromBackup(
        val noticeId: String,
        val recoveredSlotId: String,
        val recoveredGeneration: Long,
        val damagedSlotId: String,
        val quarantineFailed: Boolean = false,
        val quarantineFailureReason: String? = null,
        val reconciliationWarning: String? = null,
    ) : StartupRecoveryUiState

    data class CorruptedAllSlots(
        val reason: String,
        val quarantinedKeys: Set<String> = emptySet(),
        val quarantineFailed: Boolean = false,
        val quarantineFailureReason: String? = null,
    ) : StartupRecoveryUiState {
        override val isBlockingError: Boolean get() = true
        override val blockingErrorMessage: String
            get() = "Offline save data failed integrity checks. Your original save files were preserved without resetting progress."
    }

    data class UnsupportedVersion(
        val foundVersion: Int,
        val maxSupportedVersion: Int,
    ) : StartupRecoveryUiState {
        override val isBlockingError: Boolean get() = true
        override val blockingErrorMessage: String
            get() = "This offline save uses format v$foundVersion (this app supports up to v$maxSupportedVersion). Please update the app; your save was left untouched."
    }

    data class StartupWriteFailed(
        val message: String,
    ) : StartupRecoveryUiState {
        override val isBlockingError: Boolean get() = true
        override val blockingErrorMessage: String get() = message
    }

    data class RetryableFailure(
        val message: String,
    ) : StartupRecoveryUiState {
        override val isBlockingError: Boolean get() = true
        override val blockingErrorMessage: String get() = message
    }
}

data class GameDashboardData(
    val profile: PlayerProfile,
    val rangers: List<OwnedRanger>,
    val zords: List<OwnedZord>,
    val pvpOpponents: List<PvpProfile>,
    val pvpLogs: List<PvpLog>,
    val publicClans: List<Clan>,
    val activeClan: Clan?,
    val clanMessages: List<ClanMessage>,
    val leaderboardEntries: List<LeaderboardEntry> = emptyList(),
    val isOfflineMode: Boolean = false,
)

class GameViewModel(
    private val repository: GameDataRepository,
    private val currentUserId: String,
    pendingRewardStorage: com.example.data.PendingBattleRewardStorage = com.example.data.InMemoryPendingBattleRewardStorage(),
) : ViewModel() {

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val pendingBattleRewardStore = com.example.data.PendingBattleRewardStore(
        storage = pendingRewardStorage,
        scopeKey = com.example.data.PendingBattleRewardStore.scopeKeyFor(
            userId = currentUserId,
            isOfflineMode = repository.isOfflineMode,
        ),
    )

    val pendingBattleRewardCount: StateFlow<Int> = pendingBattleRewardStore.pendingCount

    private val _lastBattleRewardOutcome =
        MutableStateFlow<com.example.data.BattleRewardPersistenceOutcome?>(null)
    val lastBattleRewardOutcome: StateFlow<com.example.data.BattleRewardPersistenceOutcome?> =
        _lastBattleRewardOutcome.asStateFlow()

    private val pendingDrainInFlight = java.util.concurrent.atomic.AtomicBoolean(false)

    private val battleRewardCoordinator = com.example.data.BattleRewardPersistenceCoordinator(
        store = pendingBattleRewardStore,
        executePersist = { record, fallbackProfile ->
            repository.recordDurableBattleReward(record, fallbackProfile)
        },
        onFirstTimeRecordedSideEffects = { record, _, fallbackProfile ->
            applyFirstTimeBattleRewardSideEffects(record, fallbackProfile)
        },
    )

    private val _rewardNotification = MutableStateFlow<com.example.model.RewardNotificationEvent?>(null)
    val rewardNotification: StateFlow<com.example.model.RewardNotificationEvent?> = _rewardNotification.asStateFlow()

    /** Single centralized 4-Level Living Graphic Novel Presentation Director for Ranger Saga. */
    val presentationDirector: com.example.ui.presentation.LivingGraphicNovelDirector =
        com.example.ui.presentation.LivingGraphicNovelDirector()

    private val _isPurchasingCredExchange = MutableStateFlow(false)
    val isPurchasingCredExchange: StateFlow<Boolean> = _isPurchasingCredExchange.asStateFlow()

    private val _isGridDungeonCombatActive = MutableStateFlow(false)
    val isGridDungeonCombatActive: StateFlow<Boolean> = _isGridDungeonCombatActive.asStateFlow()

    fun setGridDungeonCombatActive(active: Boolean) {
        _isGridDungeonCombatActive.value = active
    }

    private val inFlightClaimKeys = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    private fun launchGuardedClaim(claimKey: String, block: suspend () -> Unit) {
        if (!inFlightClaimKeys.add(claimKey)) return
        viewModelScope.launch {
            try {
                block()
            } finally {
                inFlightClaimKeys.remove(claimKey)
            }
        }
    }

    private val _lootOutcome = MutableStateFlow<GameRepository.LootBoxOutcome?>(null)
    val lootOutcome: StateFlow<GameRepository.LootBoxOutcome?> = _lootOutcome.asStateFlow()

    private val _selectedTowerId = MutableStateFlow(BattleTowerId.STANDARD)
    val selectedTowerId: StateFlow<BattleTowerId> = _selectedTowerId.asStateFlow()

    private val _selectedTowerModifiers = MutableStateFlow<List<String>>(emptyList())
    val selectedTowerModifiers: StateFlow<List<String>> = _selectedTowerModifiers.asStateFlow()

    private val _isRecordingTowerOutcome = MutableStateFlow(false)
    val isRecordingTowerOutcome: StateFlow<Boolean> = _isRecordingTowerOutcome.asStateFlow()

    private val _towerOutcomeError = MutableStateFlow<String?>(null)
    val towerOutcomeError: StateFlow<String?> = _towerOutcomeError.asStateFlow()

    private val _lastExpeditionReport = MutableStateFlow<ExpeditionCompletionReport?>(null)
    val lastExpeditionReport: StateFlow<ExpeditionCompletionReport?> = _lastExpeditionReport.asStateFlow()

    private val _activeTutorial = MutableStateFlow<TutorialMessageDef?>(null)
    val activeTutorial: StateFlow<TutorialMessageDef?> = _activeTutorial.asStateFlow()

    fun showTutorial(tutorial: TutorialMessageDef) {
        _activeTutorial.value = tutorial
    }

    fun dismissTutorial() {
        _activeTutorial.value = null
    }

    fun completeTutorial(tutorialId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.completeTutorial(data.profile, tutorialId)
        }
    }

    fun checkAndTriggerTutorialForSection(sectionId: TutorialSectionId) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val tutorial = Alpha5TutorialCatalog.tutorialForSection(sectionId) ?: return
        val profile = data.profile
        val unlocked = profile.level >= tutorial.requiredCommandRank
        val alreadyCompleted = tutorial.id in profile.completedTutorialIds
        val alreadyVisited = sectionId.id in profile.visitedTutorialSections

        if (unlocked && !alreadyCompleted && !alreadyVisited) {
            viewModelScope.launch {
                repository.markTutorialSectionVisited(profile, sectionId.id)
            }
            _activeTutorial.value = tutorial
        }
    }

    fun updateUserSettings(
        brightness: Float,
        screenShake: Boolean,
        masterVolume: Float,
        musicVolume: Float,
        sfxVolume: Float,
        muted: Boolean,
        haptics: Boolean,
        reducedFlashes: Boolean,
        notifications: Boolean,
        fontSizeScale: Float,
        textFontFamily: String,
    ) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.updateUserSettings(
                profile = data.profile,
                brightness = brightness,
                screenShake = screenShake,
                masterVolume = masterVolume,
                musicVolume = musicVolume,
                sfxVolume = sfxVolume,
                muted = muted,
                haptics = haptics,
                reducedFlashes = reducedFlashes,
                notifications = notifications,
                fontSizeScale = fontSizeScale,
                textFontFamily = textFontFamily,
            ).onFailure { _statusBanner.value = it.localizedMessage ?: "Could not update settings" }
        }
    }

    private val tabSessionStore = TabSessionStateStore()
    private val _tabSessionState = MutableStateFlow(tabSessionStore.snapshot)
    val tabSessionState: StateFlow<TabSessionSnapshot> = _tabSessionState.asStateFlow()

    /** Single synchronized Combat Codex session state shared between Main Nav & Collection access points. */
    private val _codexSessionState = MutableStateFlow(tabSessionStore.snapshot.codex)
    val codexSessionState: StateFlow<CodexSessionState> = _codexSessionState.asStateFlow()

    private val recordedBattleInstanceIds = mutableSetOf<String>()

    private val initInFlight = java.util.concurrent.atomic.AtomicBoolean(false)
    private val shownRecoveryNoticeIds = mutableSetOf<String>()
    private val shownSaveWarningKeys = mutableSetOf<String>()

    private val _startupRecoveryState =
        MutableStateFlow<StartupRecoveryUiState>(StartupRecoveryUiState.Initializing)
    val startupRecoveryState: StateFlow<StartupRecoveryUiState> = _startupRecoveryState.asStateFlow()

    private val _activeBackupRecoveryNotice =
        MutableStateFlow<StartupRecoveryUiState.RecoveredFromBackup?>(null)
    val activeBackupRecoveryNotice: StateFlow<StartupRecoveryUiState.RecoveredFromBackup?> =
        _activeBackupRecoveryNotice.asStateFlow()

    private val _activeSaveWarning = MutableStateFlow<String?>(null)
    val activeSaveWarning: StateFlow<String?> = _activeSaveWarning.asStateFlow()

    init {
        viewModelScope.launch {
            runInitializationOnce()
        }
    }

    private suspend fun runInitializationOnce() {
        if (!initInFlight.compareAndSet(false, true)) return
        try {
            _startupRecoveryState.value = StartupRecoveryUiState.Initializing
            repository.ensurePlayerInitialized()
                .onSuccess {
                    syncRecoveryStateFromRepository()
                }
                .onFailure { error ->
                    _startupRecoveryState.value = mapInitFailureToRecoveryState(error)
                }
        } finally {
            initInFlight.set(false)
        }
    }

    private fun mapInitFailureToRecoveryState(error: Throwable): StartupRecoveryUiState {
        return when (error) {
            is OfflineSaveCorruptionException -> StartupRecoveryUiState.CorruptedAllSlots(
                reason = error.recoveryState.reason,
                quarantinedKeys = error.recoveryState.quarantinedKeys,
                quarantineFailed = error.recoveryState.quarantineFailed,
                quarantineFailureReason = error.recoveryState.quarantineFailureReason,
            )
            is OfflineSaveUnsupportedVersionException -> StartupRecoveryUiState.UnsupportedVersion(
                foundVersion = error.recoveryState.foundVersion,
                maxSupportedVersion = error.recoveryState.maxSupportedVersion,
            )
            is OfflineSaveWriteException -> StartupRecoveryUiState.StartupWriteFailed(
                message = error.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: error.recoveryState.reason,
            )
            else -> StartupRecoveryUiState.RetryableFailure(
                message = error.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Failed to initialize Ranger profile",
            )
        }
    }

    private fun syncRecoveryStateFromRepository() {
        when (val repoState = repository.saveRecoveryState?.value) {
            is OfflineSaveRecoveryState.RecoveredFromBackup -> {
                val noticeId = "backup:${repoState.recoveredSlot.id}:${repoState.recoveredGeneration}:${repoState.damagedSlot.id}"
                val uiNotice = StartupRecoveryUiState.RecoveredFromBackup(
                    noticeId = noticeId,
                    recoveredSlotId = repoState.recoveredSlot.id,
                    recoveredGeneration = repoState.recoveredGeneration,
                    damagedSlotId = repoState.damagedSlot.id,
                    quarantineFailed = repoState.quarantineFailed,
                    quarantineFailureReason = repoState.quarantineFailureReason,
                    reconciliationWarning = repoState.reconciliationWarning,
                )
                _startupRecoveryState.value = uiNotice
                if (shownRecoveryNoticeIds.add(noticeId)) {
                    _activeBackupRecoveryNotice.value = uiNotice
                }
            }
            is OfflineSaveRecoveryState.LoadedValidCurrent -> {
                val quarantineWarning = if (repoState.quarantineFailed) {
                    repoState.quarantineFailureReason
                        ?: "Damaged secondary save slot could not be archived to quarantine."
                } else {
                    null
                }
                _startupRecoveryState.value = StartupRecoveryUiState.Ready(
                    reconciliationWarning = repoState.reconciliationWarning,
                    quarantineWarning = quarantineWarning,
                )
                val combinedWarning = listOfNotNull(repoState.reconciliationWarning, quarantineWarning)
                    .joinToString("\n")
                    .takeIf { it.isNotBlank() }
                if (combinedWarning != null && shownSaveWarningKeys.add(combinedWarning)) {
                    _activeSaveWarning.value = combinedWarning
                }
            }
            is OfflineSaveRecoveryState.CorruptedAllSlots -> {
                _startupRecoveryState.value = StartupRecoveryUiState.CorruptedAllSlots(
                    reason = repoState.reason,
                    quarantinedKeys = repoState.quarantinedKeys,
                    quarantineFailed = repoState.quarantineFailed,
                    quarantineFailureReason = repoState.quarantineFailureReason,
                )
            }
            is OfflineSaveRecoveryState.UnsupportedVersion -> {
                _startupRecoveryState.value = StartupRecoveryUiState.UnsupportedVersion(
                    foundVersion = repoState.foundVersion,
                    maxSupportedVersion = repoState.maxSupportedVersion,
                )
            }
            is OfflineSaveRecoveryState.WriteFailed -> {
                _startupRecoveryState.value = StartupRecoveryUiState.StartupWriteFailed(
                    message = repoState.reason,
                )
            }
            else -> {
                _startupRecoveryState.value = StartupRecoveryUiState.Ready()
            }
        }
    }

    fun dismissBackupRecoveryNotice() {
        _activeBackupRecoveryNotice.value = null
    }

    fun dismissSaveWarning() {
        _activeSaveWarning.value = null
    }

    fun retryPendingReconciliation() {
        viewModelScope.launch {
            repository.retryPendingReconciliation()
                .onSuccess {
                    _activeSaveWarning.value = null
                    syncRecoveryStateFromRepository()
                }
                .onFailure { error ->
                    _activeSaveWarning.value = error.localizedMessage?.takeIf { it.isNotBlank() }
                        ?: "Pending catalog reconciliation could not be saved yet. Your original save remains safe."
                }
        }
    }

    private fun <T> unwrapFirestoreErrors(source: kotlinx.coroutines.flow.Flow<T>, label: String) =
        source.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing $label", root)
            throw root
        }

    private val profileFlow = unwrapFirestoreErrors(repository.observeProfile(currentUserId), "profile")
    private val rangersFlow = unwrapFirestoreErrors(repository.observeOwnedRangers(currentUserId), "rangers")
    private val zordsFlow = unwrapFirestoreErrors(repository.observeOwnedZords(currentUserId), "zords")
    private val pvpProfilesFlow = unwrapFirestoreErrors(repository.observePvpProfiles(), "pvp_profiles")
    private val pvpLogsFlow = unwrapFirestoreErrors(repository.observePvpLogs(currentUserId), "pvp_logs")
    private val publicClansFlow = unwrapFirestoreErrors(repository.observePublicClans(), "clans")
    private val leaderboardEntriesFlow = unwrapFirestoreErrors(repository.observeLeaderboardEntries(), "leaderboard_entries")

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val activeClanFlow = profileFlow.flatMapLatest { profile ->
        val clanId = profile?.clanId.orEmpty()
        if (clanId.isBlank()) flowOf(null)
        else unwrapFirestoreErrors(repository.observeClan(clanId), "active_clan")
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val clanMessagesFlow = profileFlow.flatMapLatest { profile ->
        val clanId = profile?.clanId.orEmpty()
        if (clanId.isBlank()) flowOf(emptyList())
        else unwrapFirestoreErrors(repository.observeClanMessages(clanId), "clan_messages")
    }

    private val retryTrigger = MutableStateFlow(0)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val dashboardState: StateFlow<UiState<GameDashboardData>> = retryTrigger
        .flatMapLatest {
            val dataFlow = combine(
                profileFlow,
                rangersFlow,
                zordsFlow,
                pvpProfilesFlow,
                pvpLogsFlow,
                publicClansFlow,
                activeClanFlow,
                clanMessagesFlow,
                leaderboardEntriesFlow,
            ) { values ->
                val profile = values[0] as PlayerProfile?
                @Suppress("UNCHECKED_CAST")
                val rangers = values[1] as List<OwnedRanger>
                @Suppress("UNCHECKED_CAST")
                val zords = values[2] as List<OwnedZord>
                @Suppress("UNCHECKED_CAST")
                val pvpOpponents = (values[3] as List<PvpProfile>).filter { it.userId != currentUserId }
                @Suppress("UNCHECKED_CAST")
                val pvpLogs = values[4] as List<PvpLog>
                @Suppress("UNCHECKED_CAST")
                val publicClans = values[5] as List<Clan>
                val activeClan = values[6] as Clan?
                @Suppress("UNCHECKED_CAST")
                val clanMessages = values[7] as List<ClanMessage>
                @Suppress("UNCHECKED_CAST")
                val rawLeaderboard = values[8] as List<LeaderboardEntry>

                if (profile == null) {
                    null
                } else {
                    val selfEntry = LeaderboardValidator.buildPlayerEntry(profile, rangers)
                    val mergedLeaderboard = (rawLeaderboard.filter { it.userId != profile.userId } + selfEntry)
                    GameDashboardData(
                        profile = profile,
                        rangers = rangers,
                        zords = zords,
                        pvpOpponents = pvpOpponents,
                        pvpLogs = pvpLogs,
                        publicClans = publicClans,
                        activeClan = activeClan,
                        clanMessages = clanMessages,
                        leaderboardEntries = mergedLeaderboard,
                        isOfflineMode = repository.isOfflineMode,
                    )
                }
            }
            combine(dataFlow, _startupRecoveryState) { data, recovery ->
                when {
                    data != null -> UiState.Success(data)
                    recovery.isBlockingError -> UiState.Error(
                        recovery.blockingErrorMessage ?: "Failed to initialize Ranger profile",
                    )
                    else -> UiState.Loading
                }
            }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val root = firestoreError ?: error
                    Log.w(TAG, "Dashboard stream error", root)
                    emit(UiState.Error(root.message ?: "Failed to sync Morphin Grid data"))
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading,
        )

    private val _eventRotationState = MutableStateFlow(
        com.example.model.EventRotationCatalog.activeRotationFor(),
    )
    val eventRotationState: StateFlow<com.example.model.WeeklyEventRotationState> =
        _eventRotationState.asStateFlow()

    fun refreshEventRotation() {
        _eventRotationState.value = com.example.model.EventRotationCatalog.activeRotationFor()
    }

    fun syncEventRotationClock() {
        viewModelScope.launch {
            repository.syncServerEventClock()
            refreshEventRotation()
        }
    }

    private var lastDashboardWasSuccess = false

    init {
        viewModelScope.launch {
            dashboardState.collect { state ->
                if (state is UiState.Success) {
                    val justBecameReady = !lastDashboardWasSuccess
                    lastDashboardWasSuccess = true
                    if (justBecameReady) {
                        drainPendingBattleRewardsInternal(state.data.profile)
                        syncEventRotationClock()
                    }
                } else {
                    lastDashboardWasSuccess = false
                }
            }
        }
    }

    fun retryPendingBattleRewards() {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            drainPendingBattleRewardsInternal(data.profile)
        }
    }

    private suspend fun drainPendingBattleRewardsInternal(profile: PlayerProfile) {
        if (!pendingDrainInFlight.compareAndSet(false, true)) return
        try {
            val outcomes = battleRewardCoordinator.drainPending(profile)
            if (outcomes.isNotEmpty()) {
                _lastBattleRewardOutcome.value = outcomes.last()
                val recovered = outcomes.count { it is com.example.data.BattleRewardPersistenceOutcome.Recorded }
                if (recovered > 0) {
                    _statusBanner.value = if (recovered == 1) {
                        "Recovered 1 pending battle reward!"
                    } else {
                        "Recovered $recovered pending battle rewards!"
                    }
                }
            }
        } finally {
            pendingDrainInFlight.set(false)
        }
    }

    private suspend fun applyFirstTimeBattleRewardSideEffects(
        record: com.example.data.PendingBattleRewardRecord,
        fallbackProfile: PlayerProfile,
    ) {
        val liveData = (dashboardState.value as? UiState.Success)?.data
        val effectiveProfile = liveData?.profile ?: fallbackProfile
        val effectiveRangers = liveData?.rangers.orEmpty()

        record.gridDungeonExploration?.let { exp ->
            if (exp.victory) {
                repository.saveGridDungeonExploration(
                    profile = effectiveProfile,
                    exploredRoomIds = exp.exploredRoomIds,
                    solvedPuzzleIds = emptyList(),
                    weeklyClearedRoomIds = exp.weeklyClearedRoomIds,
                    unlockedWeeklyItemIds = emptyList(),
                    checkpointFloorCoord = exp.checkpointFloorCoord,
                    completedTriumphIds = exp.completedTriumphIds,
                )
            } else if (exp.weeklyClearedRoomIds.isNotEmpty()) {
                repository.saveGridDungeonExploration(
                    profile = effectiveProfile,
                    exploredRoomIds = exp.exploredRoomIds,
                    solvedPuzzleIds = emptyList(),
                    weeklyClearedRoomIds = exp.weeklyClearedRoomIds,
                    unlockedWeeklyItemIds = emptyList(),
                    checkpointFloorCoord = null,
                    completedTriumphIds = emptyList(),
                )
            }
            if (exp.postBattleRangerHp.isNotEmpty()) {
                repository.persistGridDungeonRangerHp(
                    profile = effectiveProfile,
                    rangerHpById = exp.postBattleRangerHp,
                    rangerMaxHpById = exp.postBattleRangerMaxHp,
                )
            }
        }

        record.telemetry?.let { t ->
            repository.recordCombatTelemetry(
                profile = effectiveProfile,
                unitedAttacks = t.unitedAttacks,
                specialAttacks = t.specialAttacks,
                statusApplied = t.statusApplied,
                supportMoves = t.supportMoves,
                hadSynergyWin = t.hadSynergyWin,
                usedZordWin = t.usedZordWin,
                bossesDefeated = t.bossesDefeated,
            )
        }

        if (record.publishLeaderboard && effectiveProfile.leaderboardOptIn && effectiveRangers.isNotEmpty()) {
            repository.publishLeaderboardEntry(effectiveProfile, effectiveRangers)
        }

        if (record.codexObservations.isNotEmpty() || record.bossAdaptationUpdates.isNotEmpty()) {
            repository.recordCodexBattleObservations(
                profile = effectiveProfile,
                codexDelta = record.codexObservations,
                bossAdaptationUpdates = record.bossAdaptationUpdates,
            )
        }
    }

    fun dismissBanner() {
        _statusBanner.value = null
    }

    fun showBanner(message: String) {
        _statusBanner.value = message
    }

    fun dismissLootOutcome() {
        _lootOutcome.value = null
    }

    fun retryInitialization() {
        viewModelScope.launch {
            runInitializationOnce()
            retryTrigger.value += 1
        }
    }

    fun selectTower(towerId: BattleTowerId) {
        _selectedTowerId.value = towerId
        if (towerId != BattleTowerId.EXPERT_LORD_ZEDD) {
            _selectedTowerModifiers.value = emptyList()
        }
    }

    fun toggleTowerModifier(modifierId: String) {
        val current = _selectedTowerModifiers.value.toMutableList()
        if (modifierId in current) {
            current.remove(modifierId)
        } else {
            if (current.size >= BattleTowerCatalog.MAX_ACTIVE_MODIFIERS) {
                _statusBanner.value = "Up to ${BattleTowerCatalog.MAX_ACTIVE_MODIFIERS} Tower Modifiers can be active per Expert run."
                return
            }
            current.add(modifierId)
        }
        _selectedTowerModifiers.value = BattleTowerCatalog.clampModifiers(current)
    }

    fun buildCurrentTowerLaunchConfig(
        profile: PlayerProfile,
        towerId: BattleTowerId = _selectedTowerId.value,
        selectedModifiers: List<String> = _selectedTowerModifiers.value,
    ): BattleLaunchConfig.BattleTower {
        val snapshot = BattleTowerCatalog.snapshotFor(profile, towerId)
        return buildTowerFloorLaunchConfig(
            towerId = towerId,
            floor = snapshot.currentFloor,
            selectedModifiers = selectedModifiers,
        )
    }

    fun buildTowerFloorLaunchConfig(
        towerId: BattleTowerId,
        floor: Int,
        selectedModifiers: List<String> = _selectedTowerModifiers.value,
    ): BattleLaunchConfig.BattleTower {
        val clampedFloor = floor.coerceIn(1, towerId.maxFloor)
        val cleanMods = if (towerId == BattleTowerId.EXPERT_LORD_ZEDD) {
            BattleTowerCatalog.clampModifiers(selectedModifiers)
        } else {
            emptyList()
        }
        val mission = BattleTowerCatalog.buildFloorMission(
            towerId = towerId,
            floor = clampedFloor,
            activeModifierIds = cleanMods,
        )
        return BattleLaunchConfig.BattleTower(
            towerId = towerId,
            floor = clampedFloor,
            mission = mission,
            activeModifierIds = cleanMods,
            allThreeModifiersLocked = towerId == BattleTowerId.EXPERT_LORD_ZEDD &&
                BattleTowerCatalog.hasAllThreeModifiers(cleanMods),
        )
    }

    fun toggleSquadMember(rangerId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val owned = data.rangers.find { it.rangerId == rangerId }
        if (owned?.unlocked != true) {
            _statusBanner.value = "Collect shards from Supply Pods or Events to unlock this Ranger!"
            return
        }
        val current = data.profile.squadIds.toMutableList()
        if (rangerId in current) {
            if (current.size <= 1) {
                _statusBanner.value = "Squad must keep at least 1 active Ranger."
                return
            }
            current.remove(rangerId)
        } else {
            if (current.size >= TacticalGridEngine.MAX_SQUAD_SIZE) current.removeAt(0)
            current.add(rangerId)
        }
        val normalizedFormation = TacticalGridEngine.normalizeFormation(current, data.profile.squadFormation)
        val sanitizedZordId = AuricConquerorRules.sanitizeActiveZordForFormation(
            requestedZordId = data.profile.activeZordId,
            activeSquadIds = current,
            ownedZords = data.zords,
        )
        val giantFormUnequipped = AuricConquerorRules.isCharacterGiantForm(data.profile.activeZordId) &&
            sanitizedZordId != data.profile.activeZordId
        val unequippedGiantName = GameCatalog.getZord(data.profile.activeZordId)?.name ?: "Giant Form"
        val unequippedRangerName = AuricConquerorRules.requiredRangerForGiantForm(data.profile.activeZordId)
            ?.let { GameCatalog.getRanger(it)?.name } ?: "Paired Ranger"
        viewModelScope.launch {
            repository.updateSquadFormation(current, normalizedFormation, sanitizedZordId)
                .onSuccess {
                    val updatedProfile = data.profile.copy(
                        squadIds = current,
                        squadFormation = normalizedFormation,
                        activeZordId = sanitizedZordId,
                    )
                    repository.syncPvpProfile(updatedProfile, data.rangers, data.zords)
                    if (giantFormUnequipped) {
                        _statusBanner.value = "$unequippedRangerName removed from formation — $unequippedGiantName unequipped."
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not update squad" }
        }
    }

    fun saveSquadFormation(squadIds: List<String>, formation: Map<String, Int>) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val unlockedIds = data.rangers.filter { it.unlocked }.map { it.rangerId }.toSet()
        val cleanSquad = squadIds.distinct().filter { it in unlockedIds }.take(TacticalGridEngine.MAX_SQUAD_SIZE)
        if (cleanSquad.isEmpty()) {
            _statusBanner.value = "Formation must deploy at least 1 unlocked Ranger."
            return
        }
        val normalized = TacticalGridEngine.normalizeFormation(cleanSquad, formation)
        val sanitizedZordId = AuricConquerorRules.sanitizeActiveZordForFormation(
            requestedZordId = data.profile.activeZordId,
            activeSquadIds = cleanSquad,
            ownedZords = data.zords,
        )
        val giantFormUnequipped = AuricConquerorRules.isCharacterGiantForm(data.profile.activeZordId) &&
            sanitizedZordId != data.profile.activeZordId
        val unequippedGiantName = GameCatalog.getZord(data.profile.activeZordId)?.name ?: "Giant Form"
        val unequippedRangerName = AuricConquerorRules.requiredRangerForGiantForm(data.profile.activeZordId)
            ?.let { GameCatalog.getRanger(it)?.name } ?: "Paired Ranger"
        viewModelScope.launch {
            repository.updateSquadFormation(cleanSquad, normalized, sanitizedZordId)
                .onSuccess {
                    val updatedProfile = data.profile.copy(
                        squadIds = cleanSquad,
                        squadFormation = normalized,
                        activeZordId = sanitizedZordId,
                    )
                    repository.syncPvpProfile(updatedProfile, data.rangers, data.zords)
                    _statusBanner.value = if (giantFormUnequipped) {
                        "Formation saved — $unequippedGiantName unequipped because $unequippedRangerName is no longer in formation."
                    } else {
                        "6-Grid Battle Formation saved (${cleanSquad.size}/6 Rangers)!"
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not save formation" }
        }
    }

    fun setActiveZord(zordId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val combo = ZordCombinationCatalog.getCombination(zordId)
        if (combo != null) {
            if (!ZordCombinationCatalog.isCombinationEligible(combo, data.zords)) {
                _statusBanner.value = "All compatible Zords must reach Rank ${combo.requiredRank} to deploy ${combo.name}!"
                return
            }
        } else {
            val owned = data.zords.find { it.zordId == zordId }
            if (owned?.unlocked != true) {
                _statusBanner.value = "Collect Zord Shards first to deploy this Zord!"
                return
            }
        }
        val formationValidation = AuricConquerorRules.validateEquipAttempt(zordId, data.profile.squadIds)
        if (formationValidation.isFailure) {
            _statusBanner.value = formationValidation.exceptionOrNull()?.localizedMessage
                ?: "Requires paired Ranger in your active Ranger formation."
            return
        }
        // Immediate Carrier equipment conflict validation against active team lineup
        val carrierConfigs = CarrierZordCatalog.loadAllConfigurations(data.profile.carrierConfigurations)
        val proposedLineup = buildList {
            add(zordId)
            data.profile.multiZordIds.drop(1).filter { it.isNotBlank() && it != zordId }.forEach { add(it) }
        }
        val activeSlotIdx = data.profile.activeFormationSlot.toInt().coerceIn(0, SavedFormationManager.MAX_FORMATIONS - 1)
        val carrierCheck = CarrierConflictValidator.validateTeamZordLineup(
            teamName = SavedFormationManager.defaultSlotName(activeSlotIdx),
            slotIndex = activeSlotIdx,
            lineupZordIds = proposedLineup,
            carrierConfigs = carrierConfigs,
        )
        if (!carrierCheck.isValid) {
            _statusBanner.value = carrierCheck.primaryMessage
            return
        }
        viewModelScope.launch {
            repository.updateSquadAndZord(data.profile.squadIds, zordId)
                .onSuccess {
                    val updatedProfile = data.profile.copy(activeZordId = zordId)
                    repository.syncPvpProfile(updatedProfile, data.rangers, data.zords)
                    _statusBanner.value = if (combo != null) {
                        "${combo.name} set as Active Megazord!"
                    } else {
                        "Active Megazord Bay synced!"
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not switch Zord" }
        }
    }

    fun updateMultiZordLoadout(multiZordIds: List<String>) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val unlockedBaseIds = data.zords.filter { it.unlocked }.map { it.zordId }.toSet()
        val eligibleComboIds = ZordCombinationCatalog.eligibleCombinations(data.zords).map { it.id }.toSet()
        val cleaned = multiZordIds
            .filter { it.isNotBlank() && (it in unlockedBaseIds || it in eligibleComboIds) }
            .distinct()
            .take(3)
        if (cleaned.isEmpty()) {
            _statusBanner.value = "Select at least 1 unlocked Zord or Combined Form for your Multi-Zord Squadron!"
            return
        }
        val activeSlotIndex = data.profile.activeFormationSlot.toInt().coerceIn(0, SavedFormationManager.MAX_FORMATIONS - 1)
        val carrierConfigs = CarrierZordCatalog.loadAllConfigurations(data.profile.carrierConfigurations)
        val carrierCheck = CarrierConflictValidator.validateTeamZordLineup(
            teamName = SavedFormationManager.defaultSlotName(activeSlotIndex),
            slotIndex = activeSlotIndex,
            lineupZordIds = cleaned,
            carrierConfigs = carrierConfigs,
        )
        if (!carrierCheck.isValid) {
            _statusBanner.value = carrierCheck.primaryMessage
            return
        }
        val activeSlotNumber = activeSlotIndex + 1
        viewModelScope.launch {
            repository.updateMultiZordLoadout(cleaned)
                .onSuccess {
                    val updatedProfile = data.profile.copy(
                        multiZordIds = cleaned,
                        activeZordId = cleaned.firstOrNull()?.takeUnless { it.startsWith("combo_") } ?: data.profile.activeZordId,
                    )
                    repository.syncPvpProfile(updatedProfile, data.rangers, data.zords)
                    _statusBanner.value = "Formation $activeSlotNumber Multi-Zord Squadron synced (${cleaned.size}/3 Zords)!"
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not update Multi-Zord Squadron" }
        }
    }

    /**
     * Validates a proposed Carrier Zord configuration edit against ALL 3 saved team formations.
     * Blocks saving if any equipped team would have a conflict; never silently mutates any team lineup.
     */
    fun validateCarrierConfiguration(proposedConfig: SavedCarrierConfiguration): CarrierValidationResult {
        val data = (dashboardState.value as? UiState.Success)?.data
            ?: return CarrierValidationResult(isValid = false)
        val allSlots = SavedFormationManager.loadAllSlots(data.profile, data.rangers, data.zords)
        val existingConfigs = CarrierZordCatalog.loadAllConfigurations(data.profile.carrierConfigurations)
        return CarrierConflictValidator.validateCarrierConfigEditAcrossTeams(
            proposedConfig = proposedConfig,
            savedFormations = allSlots,
            existingConfigs = existingConfigs,
        )
    }

    fun saveCarrierConfiguration(proposedConfig: SavedCarrierConfiguration): CarrierValidationResult {
        val validation = validateCarrierConfiguration(proposedConfig)
        if (!validation.isValid) {
            _statusBanner.value = validation.primaryMessage
            return validation
        }
        val spec = CarrierZordCatalog.specFor(proposedConfig.carrierZordId)
        viewModelScope.launch {
            repository.saveCarrierConfiguration(proposedConfig)
                .onSuccess {
                    val count = proposedConfig.assignedZordIds.size
                    _statusBanner.value = "${spec?.displayName ?: "Carrier"} configuration saved ($count/${spec?.slots?.size ?: count} bays assigned)!"
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not save Carrier configuration" }
        }
        return validation
    }

    fun openSupplyPod(isMegaPod: Boolean) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.openSupplyPod(data.profile, data.rangers, data.zords, isMegaPod)
                .onSuccess { outcome -> _lootOutcome.value = outcome }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Supply Pod failed" }
        }
    }

    fun openSeasonalSupplyPod(season: RangerSeason, useCrystals: Boolean) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.openSeasonalSupplyPod(data.profile, data.rangers, data.zords, season, useCrystals)
                .onSuccess { outcome -> _lootOutcome.value = outcome }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Seasonal Supply Pod failed" }
        }
    }

    fun canLaunchMission(missionId: String): String? {
        val rotation = com.example.model.EventRotationCatalog.activeRotationFor()
        if (_eventRotationState.value.weekIndex != rotation.weekIndex ||
            _eventRotationState.value.isServerControlled != rotation.isServerControlled
        ) {
            _eventRotationState.value = rotation
        }
        if (com.example.model.EventRotationCatalog.isMissionBlockedByRotation(missionId, rotation)) {
            val title = com.example.model.EventRotationCatalog.blockedEventTitleForMission(missionId) ?: "This Event"
            return "$title is currently rotated out! Returns in a future Monday 00:00 UTC rotation (progress preserved)."
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return null
        val actMission = EarthPrimeCampaignCatalog.missionById(missionId)
        if (actMission != null && !EarthPrimeCampaignCatalog.isMissionUnlocked(data.profile, actMission)) {
            val actLabel = EarthPrimeCampaignCatalog.actById(actMission.actId)?.actNumeral ?: "Earth Prime"
            return "Mission ${actMission.missionCode} is locked! Complete the previous $actLabel mission first."
        }
        val gatedZordEvent = SpecialCampaignCatalog.zordEventCampaigns.find { evt ->
            evt.chapter.missions.any { it.id == missionId }
        }
        if (gatedZordEvent != null &&
            !SpecialCampaignCatalog.isZordEventUnlockedForProfile(gatedZordEvent, data.profile)
        ) {
            val reqActTitle = gatedZordEvent.requiresActCompletionId
                ?.let { EarthPrimeCampaignCatalog.actById(it)?.actNumeral }
                ?: "Earth Prime Act I"
            return "${gatedZordEvent.title} is locked! Complete $reqActTitle first to permanently unlock this event."
        }
        val zordShardFarmEvent = SpecialCampaignCatalog.findZordEventByShardFarmMissionId(missionId)
        if (zordShardFarmEvent != null &&
            !SpecialCampaignCatalog.isZordEventUnlockedForProfile(zordShardFarmEvent, data.profile)
        ) {
            val reqActTitle = zordShardFarmEvent.requiresActCompletionId
                ?.let { EarthPrimeCampaignCatalog.actById(it)?.actNumeral }
                ?: "Earth Prime Act I"
            return "${zordShardFarmEvent.title} is locked! Complete $reqActTitle first to permanently unlock this event."
        }
        if (zordShardFarmEvent != null &&
            !SpecialCampaignCatalog.isZordEventFinalBossCleared(zordShardFarmEvent, data.profile.missionStars)
        ) {
            return "${zordShardFarmEvent.shardFarmMission.title} is locked! Complete ${zordShardFarmEvent.title} Final Stage first to unlock repeatable ${zordShardFarmEvent.featuredZordName} shard farming."
        }
        val postFarm = MaterialFarmingCatalog.findPostEventFarm(missionId)
        if (postFarm != null && !MaterialFarmingCatalog.isPostEventFarmUnlocked(postFarm, data.profile.missionStars)) {
            return "${postFarm.title} is locked! Complete the character Event Campaign first to permanently unlock it."
        }
        if (MaterialFarmingCatalog.isDailyLimitedFarmingMission(missionId) &&
            !MaterialFarmingCatalog.canRunToday(data.profile, missionId)
        ) {
            val maxRuns = MaterialFarmingCatalog.maxDailyRunsFor(missionId)
            val label = ColorCrystalTrialCatalog.findByMissionId(missionId)?.title
                ?: MaterialFarmingCatalog.findMaterialEvent(missionId)?.title
                ?: postFarm?.title
                ?: zordShardFarmEvent?.shardFarmMission?.title
                ?: "Daily Event"
            return "$label: Daily limit ($maxRuns/day) reached! Resets at UTC midnight."
        }
        return null
    }

    fun unlockOrStarUpRanger(rangerId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val def = GameCatalog.getRanger(rangerId) ?: return
        val owned = data.rangers.find { it.rangerId == rangerId } ?: return
        viewModelScope.launch {
            repository.unlockOrStarUpRanger(data.profile, owned, def.unlockShards)
                .onSuccess {
                    if (!owned.unlocked) {
                        presentationDirector.enqueue(
                            com.example.ui.presentation.PresentationEventAdapters.forRangerUnlock(
                                rangerId = rangerId,
                            ),
                        )
                    } else {
                        _statusBanner.value = "${def.name} promoted to ${owned.stars + 1}★!"
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Action failed" }
        }
    }

    fun trainRangerLevel(rangerId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val owned = data.rangers.find { it.rangerId == rangerId } ?: return
        val rangerName = GameCatalog.getRanger(rangerId)?.name ?: "Ranger"
        viewModelScope.launch {
            repository.trainRangerLevel(data.profile, owned)
                .onSuccess {
                    repository.syncPvpProfile(data.profile, data.rangers, data.zords)
                    val nextLvl = (owned.level + 1L).toInt()
                    val (lv50, lv100) = RangerMasteryCatalog.uniqueAbilitiesFor(rangerId)
                    _statusBanner.value = when {
                        nextLvl == RangerMasteryCatalog.UNIQUE_ABILITY_1_LEVEL ->
                            "$rangerName Lv.50 Milestone! Unique Ability Unlocked: ${lv50.name}!"
                        nextLvl == RangerMasteryCatalog.UNIQUE_ABILITY_2_LEVEL ->
                            "$rangerName Lv.100 Apex Milestone! Unique Ability Unlocked: ${lv100.name}!"
                        nextLvl % 10 == 0 ->
                            "$rangerName Lv.$nextLvl Mastery Milestone! Permanent stat bonus unlocked!"
                        else -> "$rangerName trained to Lv.$nextLvl!"
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Training failed" }
        }
    }

    fun prestigeRanger(rangerId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val owned = data.rangers.find { it.rangerId == rangerId } ?: return
        viewModelScope.launch {
            repository.prestigeRanger(data.profile, owned)
                .onSuccess { msg ->
                    repository.syncPvpProfile(data.profile, data.rangers, data.zords)
                    _statusBanner.value = msg
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Ranger Prestige failed" }
        }
    }

    fun upgradeRangerMove(rangerId: String, moveSlot: Int) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val owned = data.rangers.find { it.rangerId == rangerId } ?: return
        viewModelScope.launch {
            repository.upgradeRangerMove(data.profile, owned, moveSlot)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Move upgrade failed" }
        }
    }

    fun upgradeRangerWeapon(rangerId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val owned = data.rangers.find { it.rangerId == rangerId } ?: return
        val nextRank = owned.weaponRank + 1L
        viewModelScope.launch {
            repository.upgradeRangerWeapon(data.profile, owned)
                .onSuccess { msg ->
                    repository.syncPvpProfile(data.profile, data.rangers, data.zords)
                    if (nextRank in setOf(5L, 20L, 50L)) {
                        presentationDirector.enqueue(
                            com.example.ui.presentation.PresentationEventAdapters.forWeaponUnlock(
                                rangerId = rangerId,
                                rankLabel = "RANK $nextRank",
                            ),
                        )
                    } else {
                        _statusBanner.value = msg
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Weapon forge failed" }
        }
    }

    fun toggleWeaponEnhancement(rangerId: String, enhancementId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val owned = data.rangers.find { it.rangerId == rangerId } ?: return
        viewModelScope.launch {
            repository.toggleWeaponEnhancement(owned, enhancementId)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not update enhancement" }
        }
    }

    fun selectMissionDifficulty(missionId: String, difficulty: StoryDifficulty) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.setMissionSelectedDifficulty(data.profile, missionId, difficulty)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Difficulty locked" }
        }
    }

    private fun publishTabSession(snapshot: TabSessionSnapshot) {
        _tabSessionState.value = snapshot
        _codexSessionState.value = snapshot.codex
    }

    fun onEnterMenuScope(scope: UiMenuScope) {
        publishTabSession(tabSessionStore.onEnterScope(scope))
    }

    fun onExitMenuScope(scope: UiMenuScope) {
        tabSessionStore.onExitScope(scope)
    }

    fun onEngageActivity(domain: ActivityDomain) {
        tabSessionStore.onEngageActivity(domain)
        publishTabSession(tabSessionStore.snapshot)
    }

    fun updateRosterTabSession(transform: (RosterUiTempState) -> RosterUiTempState) {
        publishTabSession(tabSessionStore.updateRoster(transform))
    }

    fun updateZordsTabSession(transform: (ZordsUiTempState) -> ZordsUiTempState) {
        publishTabSession(tabSessionStore.updateZords(transform))
    }

    fun updateCombatHubTabSession(transform: (CombatHubUiTempState) -> CombatHubUiTempState) {
        publishTabSession(tabSessionStore.updateCombatHub(transform))
    }

    fun updateBattlePassTabSession(transform: (BattlePassUiTempState) -> BattlePassUiTempState) {
        publishTabSession(tabSessionStore.updateBattlePass(transform))
    }

    fun updateExpeditionHubTabSession(transform: (ExpeditionHubUiTempState) -> ExpeditionHubUiTempState) {
        publishTabSession(tabSessionStore.updateExpeditionHub(transform))
    }

    fun updateCredExchangeTabSession(transform: (CredExchangeUiTempState) -> CredExchangeUiTempState) {
        publishTabSession(tabSessionStore.updateCredExchange(transform))
    }

    fun updateColorCrystalsTabSession(transform: (ColorCrystalTrialsUiTempState) -> ColorCrystalTrialsUiTempState) {
        publishTabSession(tabSessionStore.updateColorCrystals(transform))
    }

    fun updateCodexSession(transform: (CodexSessionState) -> CodexSessionState) {
        publishTabSession(tabSessionStore.updateCodex(transform))
    }

    fun claimCodexReward(rewardKey: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimCodexReward(data.profile, rewardKey)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not claim Codex reward" }
        }
    }

    fun claimAllCodexRewards(section: CodexRewardSection) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimAllCodexRewards(data.profile, section)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "No claimable ${section.label} rewards" }
        }
    }

    fun updateProfileCustomization(
        titleId: String,
        plateId: String,
        favoriteRangerId: String,
        insigniaId: String? = null,
    ) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val resolvedInsigniaId = insigniaId ?: data.profile.equippedInsigniaId
        viewModelScope.launch {
            repository.updateProfileCustomization(
                profile = data.profile,
                titleId = titleId,
                plateId = plateId,
                favoriteRangerId = favoriteRangerId,
                insigniaId = resolvedInsigniaId,
            )
                .onSuccess { _statusBanner.value = "Commander Profile updated!" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not update profile" }
        }
    }

    fun equipFavoriteRanger(rangerId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        updateProfileCustomization(
            titleId = data.profile.equippedTitleId,
            plateId = data.profile.equippedPlateId,
            favoriteRangerId = rangerId,
            insigniaId = data.profile.equippedInsigniaId,
        )
    }

    fun equipTitle(titleId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        updateProfileCustomization(
            titleId = titleId,
            plateId = data.profile.equippedPlateId,
            favoriteRangerId = data.profile.favoriteRangerId,
            insigniaId = data.profile.equippedInsigniaId,
        )
    }

    fun equipPlate(plateId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        updateProfileCustomization(
            titleId = data.profile.equippedTitleId,
            plateId = plateId,
            favoriteRangerId = data.profile.favoriteRangerId,
            insigniaId = data.profile.equippedInsigniaId,
        )
    }

    fun equipInsignia(insigniaId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        if (insigniaId.isNotBlank()) {
            val insignia = ProfileCatalog.getInsignia(insigniaId)
            val stats = ProfileCatalog.computeStats(data.profile, data.rangers, data.zords)
            if (insignia == null || !insignia.isUnlocked(stats)) {
                _statusBanner.value = insignia?.unlockHint ?: "Earn this Insignia before equipping!"
                return
            }
        }
        updateProfileCustomization(
            titleId = data.profile.equippedTitleId,
            plateId = data.profile.equippedPlateId,
            favoriteRangerId = data.profile.favoriteRangerId,
            insigniaId = insigniaId,
        )
    }

    fun commitMaster(masterId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        launchGuardedClaim("master_commit_$masterId") {
            repository.commitMaster(data.profile, masterId)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { _statusBanner.value = com.example.data.formatUserFriendlyFirestoreError(it, "Could not commit to Master") }
        }
    }

    fun completeMasterChallenge(masterId: String, challengeId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        launchGuardedClaim("master_ch_${masterId}_$challengeId") {
            repository.completeMasterChallenge(data.profile, masterId, challengeId)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { _statusBanner.value = com.example.data.formatUserFriendlyFirestoreError(it, "Could not complete challenge") }
        }
    }

    fun selectMasterFocusNode(masterId: String, nodeId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        launchGuardedClaim("master_focus_${masterId}_$nodeId") {
            repository.selectMasterFocusNode(data.profile, masterId, nodeId)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { _statusBanner.value = com.example.data.formatUserFriendlyFirestoreError(it, "Could not select focus node") }
        }
    }

    fun claimMasterReward(masterId: String, rewardId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val master = com.example.model.MasterId.fromId(masterId)
        val reward = com.example.model.TerraVentureCatalog.rewardsByMaster[master].orEmpty().find { it.id == rewardId }
        launchGuardedClaim("master_rw_${masterId}_$rewardId") {
            repository.claimMasterReward(data.profile, masterId, rewardId)
                .onSuccess { msg ->
                    _statusBanner.value = msg
                    if (reward != null) {
                        val toastItems = buildList {
                            when {
                                reward.isExclusiveRanger && GameCatalog.getRanger(reward.targetId) != null -> {
                                    add(
                                        com.example.model.RewardToastItem(
                                            kind = com.example.model.RewardCardVisualKind.RANGER,
                                            label = GameCatalog.getRanger(reward.targetId)?.name ?: reward.title,
                                            quantityText = "UNLOCKED +20",
                                            entityId = reward.targetId,
                                            accentColor = master.accentColor,
                                        ),
                                    )
                                }
                                reward.isExclusiveZord && GameCatalog.getZord(reward.targetId) != null -> {
                                    add(
                                        com.example.model.RewardToastItem(
                                            kind = com.example.model.RewardCardVisualKind.ZORD,
                                            label = GameCatalog.getZord(reward.targetId)?.name ?: reward.title,
                                            quantityText = "UNLOCKED +25",
                                            entityId = reward.targetId,
                                            accentColor = master.secondaryAccent,
                                        ),
                                    )
                                }
                                reward.category == com.example.model.MasterRewardCategory.WEAPON -> {
                                    add(
                                        com.example.model.RewardToastItem(
                                            kind = com.example.model.RewardCardVisualKind.WEAPON,
                                            label = reward.title,
                                            quantityText = "BLUEPRINT",
                                            entityId = master.proposedRangerId,
                                            accentColor = master.secondaryAccent,
                                        ),
                                    )
                                }
                                else -> {
                                    val fallbackKind = when (reward.category) {
                                        com.example.model.MasterRewardCategory.COSMETIC,
                                        com.example.model.MasterRewardCategory.INSIGNIA -> com.example.model.RewardCardVisualKind.COSMETIC
                                        else -> com.example.model.RewardCardVisualKind.INFO
                                    }
                                    add(
                                        com.example.model.RewardToastItem(
                                            kind = fallbackKind,
                                            label = reward.title,
                                            quantityText = "CLAIMED",
                                            accentColor = master.accentColor,
                                        ),
                                    )
                                }
                            }
                        }
                        _rewardNotification.value = com.example.model.RewardNotificationEvent(
                            id = System.nanoTime(),
                            title = "${master.masterName.uppercase()} REWARD CLAIMED",
                            subtitle = reward.title,
                            items = toastItems,
                        )
                    }
                }
                .onFailure { _statusBanner.value = com.example.data.formatUserFriendlyFirestoreError(it, "Could not claim reward") }
        }
    }

    fun equipCosmetics(zordCosmeticId: String, abilityVfxId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.updateCosmeticLoadout(data.profile, zordCosmeticId, abilityVfxId)
                .onSuccess { _statusBanner.value = "Visual Cosmetics Loadout updated!" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not equip cosmetics" }
        }
    }

    fun equipRangerVfx(targetRangerId: String?, abilityVfxId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val vfxName = com.example.model.ProfileCatalog.getCosmetic(abilityVfxId)?.name ?: "Standard Grid VFX"
        val targetName = if (targetRangerId.isNullOrBlank()) {
            "All Rangers (Global Default)"
        } else {
            GameCatalog.getRanger(targetRangerId)?.name ?: "Ranger"
        }
        viewModelScope.launch {
            repository.updateRangerVfxLoadout(data.profile, targetRangerId, abilityVfxId)
                .onSuccess {
                    _statusBanner.value = if (abilityVfxId.isBlank() || abilityVfxId == com.example.model.ProfileCatalog.DEFAULT_ABILITY_VFX_ID) {
                        "Reset Visual Effect for $targetName to Standard Morphin Grid Sparks!"
                    } else {
                        "Equipped $vfxName on $targetName!"
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not update Visual Effect" }
        }
    }

    fun equipZordAura(targetZordId: String, auraId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val auraDef = com.example.model.ProfileCatalog.getCosmetic(auraId)
        val auraName = auraDef?.name ?: "Standard (None)"
        val zordName = GameCatalog.getZord(targetZordId)?.name ?: "Zord"
        viewModelScope.launch {
            repository.updateZordAuraLoadout(data.profile, targetZordId, auraId)
                .onSuccess {
                    _statusBanner.value = if (com.example.model.ProfileCatalog.isDefaultOrEmptyAuraId(auraId)) {
                        "Restored Default Aura (Standard / None) for $zordName!"
                    } else {
                        "Equipped $auraName on $zordName!"
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not update Zord Aura" }
        }
    }

    fun upgradeOrUnlockZord(zordId: String, mode: String) {
        if (mode == "star") {
            upgradeZordStar(zordId)
            return
        }
        if (mode == "prestige") {
            prestigeZord(zordId)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val def = GameCatalog.getZord(zordId) ?: return
        val owned = data.zords.find { it.zordId == zordId } ?: return
        viewModelScope.launch {
            repository.unlockOrUpgradeZord(data.profile, owned, def.unlockShards, mode)
                .onSuccess {
                    repository.syncPvpProfile(data.profile, data.rangers, data.zords)
                    if (!owned.unlocked) {
                        presentationDirector.enqueue(
                            com.example.ui.presentation.PresentationEventAdapters.forZordUnlock(
                                zordId = zordId,
                            ),
                        )
                    } else if (mode == "level") {
                        val nextRank = (owned.level + 1L).toInt()
                        val unlockedPassive = ZordMasteryCatalog.passivesFor(zordId).find { it.unlockRank == nextRank }
                        _statusBanner.value = when {
                            nextRank == ZordMasteryCatalog.MAX_ZORD_RANK && unlockedPassive != null ->
                                "${def.name} MAX Rank 100! Passive '${unlockedPassive.name}' & Combination Eligibility unlocked!"
                            unlockedPassive != null ->
                                "${def.name} Rank $nextRank! Unique Passive Unlocked: ${unlockedPassive.name}!"
                            else -> "${def.name} upgraded to Rank $nextRank!"
                        }
                    } else {
                        _statusBanner.value = "${def.name} hangar upgrade complete!"
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Zord upgrade failed" }
        }
    }

    fun upgradeZordStar(zordId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val owned = data.zords.find { it.zordId == zordId } ?: return
        viewModelScope.launch {
            repository.upgradeZordStar(data.profile, owned)
                .onSuccess { msg ->
                    repository.syncPvpProfile(data.profile, data.rangers, data.zords)
                    _statusBanner.value = msg
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Zord Star upgrade failed" }
        }
    }

    fun prestigeZord(zordId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val owned = data.zords.find { it.zordId == zordId } ?: return
        viewModelScope.launch {
            repository.prestigeZord(data.profile, owned)
                .onSuccess { msg ->
                    repository.syncPvpProfile(data.profile, data.rangers, data.zords)
                    _statusBanner.value = msg
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Zord Prestige failed" }
        }
    }

    fun upgradeZordPassive(zordId: String, passiveSlot: Int) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val owned = data.zords.find { it.zordId == zordId } ?: return
        viewModelScope.launch {
            repository.upgradeZordPassive(data.profile, owned, passiveSlot)
                .onSuccess { msg ->
                    repository.syncPvpProfile(data.profile, data.rangers, data.zords)
                    _statusBanner.value = msg
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Zord passive enhancement failed" }
        }
    }

    fun upgradeZordComponent(zordId: String, componentId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val owned = data.zords.find { it.zordId == zordId } ?: return
        viewModelScope.launch {
            repository.upgradeZordComponent(data.profile, owned, componentId)
                .onSuccess { msg ->
                    repository.syncPvpProfile(data.profile, data.rangers, data.zords)
                    _statusBanner.value = msg
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Zord component upgrade failed" }
        }
    }

    fun setActiveCombinedZord(combinedZordId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.setActiveCombinedZord(combinedZordId, data.zords)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not activate Combined Zord" }
        }
    }

    fun setActiveSeasonPass(trackId: SeasonPassTrackId) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.setActiveSeasonPass(data.profile, trackId)
                .onSuccess {
                    _statusBanner.value = "${trackId.title} set as Active Pass — earned Standing now flows here!"
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not switch active Season Pass" }
        }
    }

    fun claimFreePassRank(
        rank: Int,
        trackId: SeasonPassTrackId = (dashboardState.value as? UiState.Success)?.data?.profile?.let {
            BattlePassCatalog.activeTrack(it)
        } ?: SeasonPassTrackId.GENERAL,
    ) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimFreePassRank(data.profile, rank, trackId)
                .onSuccess { title -> _statusBanner.value = "${trackId.shortLabel} Rank $rank Claimed: $title!" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Claim failed" }
        }
    }

    fun claimPrestigeRank(
        trackId: SeasonPassTrackId = (dashboardState.value as? UiState.Success)?.data?.profile?.let {
            BattlePassCatalog.activeTrack(it)
        } ?: SeasonPassTrackId.GENERAL,
    ) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimPrestigeCredRank(data.profile, trackId)
                .onSuccess { rankNum -> _statusBanner.value = "${trackId.shortLabel} Prestige Rank $rankNum Claimed: +25 Grid Creds!" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Prestige claim failed" }
        }
    }

    fun claimAllPassRewards(
        trackId: SeasonPassTrackId = (dashboardState.value as? UiState.Success)?.data?.profile?.let {
            BattlePassCatalog.activeSeasonPassTrack(it)
        } ?: SeasonPassTrackId.GENERAL,
    ) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimAllPassRewards(data.profile, trackId)
                .onSuccess { summary -> _statusBanner.value = summary }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Claim All failed" }
        }
    }

    fun claimSeasonPassBattlizerSelection(
        trackId: SeasonPassTrackId,
        battlizerId: String,
    ) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimSeasonPassBattlizerSelection(data.profile, trackId, battlizerId)
                .onSuccess { msg ->
                    val suit = BattlePassCatalog.getSuitForm(battlizerId)
                    if (suit != null) {
                        presentationDirector.enqueue(
                            com.example.ui.presentation.PresentationEventAdapters.forRangerUnlock(
                                rangerId = suit.rangerId,
                                suitFormId = suit.id,
                            ),
                        )
                    } else {
                        _statusBanner.value = msg
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Battlizer selection unavailable" }
        }
    }

    fun claimPassAct(actId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimPassAct(data.profile, actId, data.rangers, data.zords)
                .onSuccess { xp -> _statusBanner.value = "Challenge Completed! +$xp Season Standing earned." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Challenge claim failed" }
        }
    }

    fun claimAllPassActs() {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimAllPassActs(data.profile, data.rangers, data.zords)
                .onSuccess { xp -> _statusBanner.value = "Claimed All Pass Challenges! +$xp Season Standing routed to Active Pass." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "No claimable Pass Challenges" }
        }
    }

    fun purchaseCredOffering(offeringId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.purchaseCredOffering(data.profile, offeringId)
                .onSuccess { title ->
                    val offering = BattlePassCatalog.credOfferings.find { it.id == offeringId }
                    val unlockedSuit = offering?.suitFormId?.let { BattlePassCatalog.getSuitForm(it) }
                    if (unlockedSuit != null) {
                        presentationDirector.enqueue(
                            com.example.ui.presentation.PresentationEventAdapters.forRangerUnlock(
                                rangerId = unlockedSuit.rangerId,
                                suitFormId = unlockedSuit.id,
                            ),
                        )
                    } else if (offering != null) {
                        _rewardNotification.value = com.example.model.RewardNotificationParser.fromCredOffering(offering)
                    } else {
                        _statusBanner.value = "Cred Offering Acquired: $title!"
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Purchase failed" }
        }
    }

    fun purchaseCredResourceExchange(
        offerId: String,
        quantity: Int,
        paymentCurrency: com.example.model.CredExchangePaymentCurrency =
            com.example.model.CredExchangePaymentCurrency.GRID_CREDS,
    ) {
        if (_isPurchasingCredExchange.value) return
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        _isPurchasingCredExchange.value = true
        viewModelScope.launch {
            try {
                repository.purchaseCredResourceExchange(data.profile, offerId, quantity, paymentCurrency)
                    .onSuccess { receipt ->
                        _rewardNotification.value = receipt.toNotificationEvent()
                    }
                    .onFailure { err ->
                        _rewardNotification.value = com.example.model.RewardNotificationParser.fromBannerMessage(
                            err.localizedMessage ?: "Exchange failed",
                        )
                    }
            } finally {
                _isPurchasingCredExchange.value = false
            }
        }
    }

    fun dismissRewardNotification() {
        _rewardNotification.value = null
    }

    fun equipRangerSuit(rangerId: String, suitFormId: String?) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.equipRangerSuit(data.profile, rangerId, suitFormId)
                .onSuccess { label -> _statusBanner.value = "Suit Form Equipped: $label!" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not equip Suit Form" }
        }
    }

    fun publishLeaderboard() {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.publishLeaderboardEntry(data.profile, data.rangers)
                .onSuccess { _statusBanner.value = "Command Rankings synchronized!" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Leaderboard sync failed" }
        }
    }

    fun addFriendUid(candidateUid: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val validated = LeaderboardValidator.validateFriendAddition(
            currentUserId = data.profile.userId,
            existingFriends = data.profile.friendUids,
            candidateUid = candidateUid,
        )
        val friendUid = validated.getOrElse {
            _statusBanner.value = it.message ?: "Invalid Friend UID"
            return
        }
        val nextFriends = (data.profile.friendUids + friendUid).distinct()
        viewModelScope.launch {
            repository.updateLeaderboardSettings(data.profile, data.rangers, nextFriends, data.profile.leaderboardOptIn)
                .onSuccess { _statusBanner.value = "Friend Commander ($friendUid) added!" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not add friend" }
        }
    }

    fun removeFriendUid(friendUid: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val nextFriends = data.profile.friendUids.filterNot { it == friendUid }
        viewModelScope.launch {
            repository.updateLeaderboardSettings(data.profile, data.rangers, nextFriends, data.profile.leaderboardOptIn)
                .onSuccess { _statusBanner.value = "Removed Commander from Friends list." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not remove friend" }
        }
    }

    fun setLeaderboardOptIn(optIn: Boolean) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.updateLeaderboardSettings(data.profile, data.rangers, data.profile.friendUids, optIn)
                .onSuccess {
                    _statusBanner.value = if (optIn) {
                        "Public Leaderboard visibility enabled!"
                    } else {
                        "Hidden from Global Leaderboard (Friends view preserved)."
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not update Leaderboard privacy" }
        }
    }

    fun claimChapterStarChest(chestId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimChapterStarChest(data.profile, chestId)
                .onSuccess { message -> _statusBanner.value = message }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not claim Chapter Chest" }
        }
    }

    fun claimAllChapterStarChests(chapterId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimAllChapterStarChests(data.profile, chapterId)
                .onSuccess { message -> _statusBanner.value = message }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "No claimable Chapter Chests" }
        }
    }

    fun claimDailyMission(missionId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimDailyMission(data.profile, missionId)
                .onSuccess { message -> _statusBanner.value = message }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not claim Daily Mission" }
        }
    }

    fun claimDailyBonusCrate() {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimDailyBonusCrate(data.profile)
                .onSuccess { message -> _statusBanner.value = message }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not claim Daily Bonus Crate" }
        }
    }

    fun claimAllDailyRewards() {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimAllDailyRewards(data.profile)
                .onSuccess { message -> _statusBanner.value = message }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "No claimable Daily Rewards" }
        }
    }

    fun createClan(name: String, tag: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.createClan(data.profile, name, tag)
                .onSuccess { _statusBanner.value = "Clan created! Rally Rangers for Zord Raids." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Create clan failed" }
        }
    }

    fun joinClan(clan: Clan) {
        viewModelScope.launch {
            repository.joinClan(clan)
                .onSuccess { _statusBanner.value = "Joined [${clan.tag}] ${clan.name}!" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Join failed" }
        }
    }

    fun leaveClan(clan: Clan) {
        viewModelScope.launch {
            repository.leaveClan(clan)
                .onSuccess { _statusBanner.value = "Left clan." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Leave failed" }
        }
    }

    fun sendClanChat(text: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val clan = data.activeClan ?: return
        viewModelScope.launch {
            repository.sendClanMessage(clan, data.profile, text)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Message failed" }
        }
    }

    fun respawnRaidBoss() {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val clan = data.activeClan ?: return
        viewModelScope.launch {
            repository.respawnClanRaidBoss(clan)
                .onSuccess { _statusBanner.value = "New Lv.${clan.raidBossLevel + 1} Raid Colossus deployed!" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Respawn failed" }
        }
    }

    fun contributeToClanZord(useAlloy: Boolean) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val clan = data.activeClan ?: return
        viewModelScope.launch {
            repository.contributeToClanZord(clan, data.profile, useAlloy)
                .onSuccess { power ->
                    _statusBanner.value = "Clan Zord charged +$power Power! Morphin Pass XP earned."
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Contribution failed" }
        }
    }

    fun clearTowerOutcomeError() {
        _towerOutcomeError.value = null
    }

    fun dismissExpeditionReport() {
        _lastExpeditionReport.value = null
    }

    fun saveFormationSlot(
        slotIndex: Int,
        name: String,
        squadIds: List<String>,
        formation: Map<String, Int>,
        activeZordId: String,
        activeCombinedZordId: String = "",
        switchToSlot: Boolean = true,
    ) {
        saveFormationSlotWithMultiZord(
            slotIndex = slotIndex,
            name = name,
            squadIds = squadIds,
            formation = formation,
            activeZordId = activeZordId,
            activeCombinedZordId = activeCombinedZordId,
            switchToSlot = switchToSlot,
            multiZordIds = emptyList(),
        )
    }

    fun saveFormationSlotWithMultiZord(
        slotIndex: Int,
        name: String,
        squadIds: List<String>,
        formation: Map<String, Int>,
        activeZordId: String,
        activeCombinedZordId: String = "",
        switchToSlot: Boolean = true,
        multiZordIds: List<String> = emptyList(),
    ) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val proposedLineup = multiZordIds.filter { it.isNotBlank() }.ifEmpty {
            listOf(activeCombinedZordId.ifBlank { activeZordId }).filter { it.isNotBlank() }
        }
        val carrierConfigs = CarrierZordCatalog.loadAllConfigurations(data.profile.carrierConfigurations)
        val carrierCheck = CarrierConflictValidator.validateTeamZordLineup(
            teamName = name.ifBlank { SavedFormationManager.defaultSlotName(slotIndex) },
            slotIndex = slotIndex,
            lineupZordIds = proposedLineup,
            carrierConfigs = carrierConfigs,
        )
        if (!carrierCheck.isValid) {
            _statusBanner.value = carrierCheck.primaryMessage
            return
        }
        viewModelScope.launch {
            repository.saveFormationSlot(
                profile = data.profile,
                ownedRangers = data.rangers,
                ownedZords = data.zords,
                slotIndex = slotIndex,
                name = name,
                squadIds = squadIds,
                formation = formation,
                activeZordId = activeZordId,
                activeCombinedZordId = activeCombinedZordId,
                switchToSlot = switchToSlot,
                multiZordIds = multiZordIds,
            ).onSuccess {
                _statusBanner.value = "Formation Slot ${slotIndex + 1} ($name) & Zord Trio saved!"
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: "Failed to save formation"
            }
        }
    }

    fun switchFormationSlot(slotIndex: Int) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.switchFormationSlot(
                profile = data.profile,
                ownedRangers = data.rangers,
                ownedZords = data.zords,
                slotIndex = slotIndex,
            ).onSuccess {
                _statusBanner.value = "Activated Formation Slot ${slotIndex + 1}!"
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: "Could not switch formation slot"
            }
        }
    }

    fun deployExpedition(
        expeditionId: String,
        difficulty: ExpeditionDifficulty,
        rangerId: String,
        zordId: String?,
    ) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        launchGuardedClaim("exp_deploy_$expeditionId") {
            repository.deployExpedition(
                profile = data.profile,
                ownedRangers = data.rangers,
                ownedZords = data.zords,
                expeditionId = expeditionId,
                difficulty = difficulty,
                rangerId = rangerId,
                zordId = zordId,
            ).onSuccess {
                val rangerName = GameCatalog.getRanger(rangerId)?.name ?: rangerId
                _statusBanner.value = "$rangerName deployed on ${difficulty.label} Expedition!"
            }.onFailure {
                _statusBanner.value = com.example.data.formatUserFriendlyFirestoreError(it, "Deployment failed")
            }
        }
    }

    fun claimExpedition(expeditionId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        launchGuardedClaim("exp_claim_$expeditionId") {
            repository.claimExpedition(
                profile = data.profile,
                ownedRangers = data.rangers,
                ownedZords = data.zords,
                expeditionId = expeditionId,
            ).onSuccess { report ->
                _lastExpeditionReport.value = report
                _statusBanner.value = "${report.expeditionTitle} Complete • ${report.starsEarned}★ (+${report.expeditionGemsEarned} Exp Gems)"
            }.onFailure {
                _statusBanner.value = com.example.data.formatUserFriendlyFirestoreError(it, "Could not claim expedition")
            }
        }
    }

    fun claimAllCompletedExpeditions() {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        launchGuardedClaim("exp_claim_all") {
            repository.claimAllCompletedExpeditions(
                profile = data.profile,
                ownedRangers = data.rangers,
                ownedZords = data.zords,
            ).onSuccess { msg ->
                _statusBanner.value = msg
            }.onFailure {
                _statusBanner.value = com.example.data.formatUserFriendlyFirestoreError(it, "No completed Expeditions ready")
            }
        }
    }

    fun recallExpedition(expeditionId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        launchGuardedClaim("exp_recall_$expeditionId") {
            repository.recallExpedition(data.profile, expeditionId)
                .onSuccess { _statusBanner.value = "Expedition recalled. Ranger & Zord returned to base." }
                .onFailure { _statusBanner.value = com.example.data.formatUserFriendlyFirestoreError(it, "Recall failed") }
        }
    }

    fun claimExpeditionPassLevel(level: Int) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        launchGuardedClaim("exp_pass_lvl_$level") {
            repository.claimExpeditionPassLevel(data.profile, level)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { _statusBanner.value = com.example.data.formatUserFriendlyFirestoreError(it, "Could not claim Pass level") }
        }
    }

    fun claimExpeditionPassPrestige() {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        launchGuardedClaim("exp_pass_prestige") {
            repository.claimExpeditionPassPrestige(data.profile)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not claim Prestige cache" }
        }
    }

    fun claimAllExpeditionPassRewards() {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        launchGuardedClaim("exp_pass_claim_all") {
            repository.claimAllExpeditionPassRewards(data.profile)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "No rewards ready to claim" }
        }
    }

    fun purchaseExpeditionShopItem(listingId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.purchaseExpeditionShopItem(
                profile = data.profile,
                ownedRangers = data.rangers,
                ownedZords = data.zords,
                listingId = listingId,
            ).onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Purchase failed" }
        }
    }

    fun setZordForm(owned: OwnedZord, formId: String) {
        viewModelScope.launch {
            repository.setZordForm(owned, formId)
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Transformation failed" }
        }
    }

    fun claimSpecialOpsChallenge(challengeId: String, weekKey: String = SpecialOpsCatalog.currentWeekKey()) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimSpecialOpsChallenge(data.profile, challengeId, weekKey)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Could not claim challenge" }
        }
    }

    fun purchaseSpecialOpsShopItem(listingId: String, weekKey: String = SpecialOpsCatalog.currentWeekKey()) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.purchaseSpecialOpsShopItem(
                profile = data.profile,
                ownedRangers = data.rangers,
                ownedZords = data.zords,
                listingId = listingId,
                weekKey = weekKey,
            ).onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Purchase failed" }
        }
    }

    fun recordBattleOutcome(
        summary: BattleResultSummary,
        cfg: BattleLaunchConfig,
        raidDamageTotal: Long,
        battleInstanceId: String? = null,
        onClanBossDefeated: (Boolean) -> Unit = {},
        onDurablyAccepted: () -> Unit = {},
    ) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return

        // Preserve PvP and Clan Raid paths unchanged (eventual removal targets, out of Phase 1B scope)
        if (cfg is BattleLaunchConfig.Pvp || cfg is BattleLaunchConfig.ClanRaid) {
            if (!battleInstanceId.isNullOrBlank() && battleInstanceId in recordedBattleInstanceIds) {
                onDurablyAccepted()
                return
            }
            if (!battleInstanceId.isNullOrBlank()) {
                recordedBattleInstanceIds.add(battleInstanceId)
                if (recordedBattleInstanceIds.size > 60) {
                    recordedBattleInstanceIds.remove(recordedBattleInstanceIds.first())
                }
            }
            onDurablyAccepted()
            viewModelScope.launch {
                when (cfg) {
                    is BattleLaunchConfig.Pvp -> {
                        repository.recordPvpResult(
                            profile = data.profile,
                            opponentName = cfg.opponent.callsign,
                            opponentRating = cfg.opponent.pvpRating,
                            victory = summary.victory,
                            zordUsedId = data.profile.activeZordId,
                        )
                        repository.recordCombatTelemetry(
                            profile = data.profile,
                            unitedAttacks = summary.unitedAttacksUsed,
                            specialAttacks = summary.specialAttacksUsed,
                            statusApplied = summary.statusAppliedCount,
                            supportMoves = summary.supportMovesUsed,
                            hadSynergyWin = summary.victory && summary.hadActiveSynergy,
                            usedZordWin = summary.victory && summary.usedZordPhase,
                            bossesDefeated = 0,
                        )
                        if (summary.victory && data.profile.leaderboardOptIn) {
                            repository.publishLeaderboardEntry(data.profile, data.rangers)
                        }
                    }
                    is BattleLaunchConfig.ClanRaid -> {
                        val dmg = raidDamageTotal.coerceAtLeast(100L)
                        val combinedCombo = ZordCombinationCatalog.getCombination(
                            data.profile.activeCombinedZordId.ifBlank { data.profile.activeZordId },
                        )?.takeIf { ZordCombinationCatalog.isCombinationEligible(it, data.zords) }
                        val zordName = combinedCombo?.name
                            ?: GameCatalog.getZord(data.profile.activeZordId)?.name
                            ?: "Megazord"
                        var bossDefeated = false
                        repository.recordClanZordRaidStrike(
                            clanId = cfg.clanId,
                            profile = data.profile,
                            zordName = zordName,
                            damageDealt = dmg,
                        ).onSuccess { defeated -> bossDefeated = defeated }
                        onClanBossDefeated(bossDefeated)
                    }
                }
                if (summary.codexObservations.isNotEmpty() || summary.bossAdaptationUpdates.isNotEmpty()) {
                    repository.recordCodexBattleObservations(
                        profile = data.profile,
                        codexDelta = summary.codexObservations,
                        bossAdaptationUpdates = summary.bossAdaptationUpdates,
                    )
                }
            }
            return
        }

        val resolvedBattleId = battleInstanceId?.trim()?.takeIf { it.isNotEmpty() }
            ?: summary.battleInstanceId.trim().takeIf { it.isNotEmpty() }
            ?: "battle_${java.util.UUID.randomUUID()}"

        val pendingRecord = buildPendingPvERewardRecord(
            resolvedBattleId = resolvedBattleId,
            summary = summary,
            cfg = cfg,
            data = data,
        )

        viewModelScope.launch {
            val queued = pendingBattleRewardStore.enqueue(pendingRecord)
            if (!queued) {
                val errMsg = "Could not durably queue battle rewards — please retry."
                _lastBattleRewardOutcome.value = com.example.data.BattleRewardPersistenceOutcome.RetryRequired(
                    battleInstanceId = resolvedBattleId,
                    reason = errMsg,
                )
                if (cfg is BattleLaunchConfig.BattleTower) {
                    _towerOutcomeError.value = errMsg
                }
                _statusBanner.value = errMsg
                return@launch
            }

            // Durable queue write succeeded; completion event can now be safely consumed.
            onDurablyAccepted()

            if (cfg is BattleLaunchConfig.BattleTower) {
                _isRecordingTowerOutcome.value = true
                _towerOutcomeError.value = null
            }
            val outcome = try {
                battleRewardCoordinator.persistQueuedRecord(resolvedBattleId, data.profile)
            } finally {
                if (cfg is BattleLaunchConfig.BattleTower) {
                    _isRecordingTowerOutcome.value = false
                }
            }

            _lastBattleRewardOutcome.value = outcome
            when (outcome) {
                is com.example.data.BattleRewardPersistenceOutcome.Recorded -> {
                    if (cfg is BattleLaunchConfig.BattleTower) {
                        _towerOutcomeError.value = null
                    }
                    publishRecordedBattleBanner(cfg, summary, data.profile, outcome)
                }
                is com.example.data.BattleRewardPersistenceOutcome.AlreadyRecorded -> {
                    if (cfg is BattleLaunchConfig.BattleTower) {
                        _towerOutcomeError.value = null
                    }
                }
                is com.example.data.BattleRewardPersistenceOutcome.QueuedForRetry -> {
                    if (cfg is BattleLaunchConfig.BattleTower) {
                        _towerOutcomeError.value = outcome.reason
                    }
                    _statusBanner.value = "Battle rewards queued for retry: ${outcome.reason}"
                }
                is com.example.data.BattleRewardPersistenceOutcome.RetryRequired -> {
                    if (cfg is BattleLaunchConfig.BattleTower) {
                        _towerOutcomeError.value = outcome.reason
                    }
                    _statusBanner.value = "Battle rewards queued for retry: ${outcome.reason}"
                }
                is com.example.data.BattleRewardPersistenceOutcome.Rejected -> {
                    if (cfg is BattleLaunchConfig.BattleTower) {
                        _towerOutcomeError.value = outcome.reason
                    }
                    _statusBanner.value = outcome.reason
                }
            }
        }
    }

    private fun buildPendingPvERewardRecord(
        resolvedBattleId: String,
        summary: BattleResultSummary,
        cfg: BattleLaunchConfig,
        data: GameDashboardData,
    ): com.example.data.PendingBattleRewardRecord {
        var gridExploration: com.example.data.PendingGridDungeonExploration? = null
        var publishLeaderboard = false
        val telemetry: com.example.data.PendingCombatTelemetry
        val payload: com.example.data.PendingBattleRewardPayload = when (cfg) {
            is BattleLaunchConfig.Mission -> {
                val m = cfg.mission
                publishLeaderboard = summary.victory
                telemetry = com.example.data.PendingCombatTelemetry(
                    unitedAttacks = summary.unitedAttacksUsed,
                    specialAttacks = summary.specialAttacksUsed,
                    statusApplied = summary.statusAppliedCount,
                    supportMoves = summary.supportMovesUsed,
                    hadSynergyWin = summary.victory && summary.hadActiveSynergy,
                    usedZordWin = summary.victory && summary.usedZordPhase,
                    bossesDefeated = if (summary.victory) summary.bossesDefeatedCount else 0,
                )
                com.example.data.PendingBattleRewardPayload.MissionReward(
                    coinsDelta = summary.coinsEarned,
                    crystalsDelta = summary.crystalsEarned,
                    keysDelta = summary.keysEarned,
                    passXpDelta = summary.passXpEarned,
                    alloysDelta = summary.alloysEarned,
                    coresDelta = summary.coresEarned,
                    playerXpDelta = summary.playerXpEarned,
                    shardTargetId = if (summary.victory) m.rewardShardTargetId else null,
                    shardAmount = if (summary.victory) m.rewardShardAmount else 0,
                    isZordShard = m.isZordShardReward,
                    isMissionVictory = summary.victory && !m.isEvent,
                    isBattleVictory = summary.victory,
                    missionId = m.id,
                    starsEarned = summary.starsEarned,
                    gemColorName = if (summary.victory) m.rewardGemColor?.name else null,
                    gemTierName = if (summary.victory) m.rewardGemTier?.name else null,
                    gemAmount = if (summary.victory) m.rewardGemAmount else 0,
                    bonusLowerTierGemAmount = if (summary.victory) m.bonusLowerTierGemAmount else 0,
                    storyDifficultyName = cfg.difficulty.name,
                    gridCredsDelta = summary.gridCredsEarned,
                    materialXDelta = summary.materialXEarned,
                    materialYDelta = summary.materialYEarned,
                    materialZDelta = summary.materialZEarned,
                    performanceScore = summary.performanceBreakdown?.totalScore ?: 0,
                    protectedAllyHpPct = summary.protectedAllyHpPct,
                    usedModeChange = summary.usedModeChange,
                    secondaryShardTargetId = if (summary.victory) m.secondaryRewardShardTargetId else null,
                    secondaryShardAmount = if (summary.victory) m.secondaryRewardShardAmount else 0,
                    secondaryIsZordShard = m.secondaryIsZordShardReward,
                )
            }
            is BattleLaunchConfig.SpecialOps -> {
                publishLeaderboard = summary.victory
                telemetry = com.example.data.PendingCombatTelemetry(
                    unitedAttacks = summary.unitedAttacksUsed,
                    specialAttacks = summary.specialAttacksUsed,
                    statusApplied = summary.statusAppliedCount,
                    supportMoves = summary.supportMovesUsed,
                    hadSynergyWin = summary.victory && summary.hadActiveSynergy,
                    usedZordWin = summary.victory && summary.usedZordPhase,
                    bossesDefeated = if (summary.victory) summary.bossesDefeatedCount else 0,
                )
                com.example.data.PendingBattleRewardPayload.SpecialOpsReward(
                    operationId = cfg.operation.id,
                    difficultyName = cfg.difficulty.name,
                    weekKey = cfg.weekKey,
                    victory = summary.victory,
                    usedZordPhase = summary.usedZordPhase,
                    masterDropRoll = com.example.data.PvEBattleRewardTransactionEngine.deterministicMasterDropRoll(resolvedBattleId),
                )
            }
            is BattleLaunchConfig.BattleTower -> {
                publishLeaderboard = summary.victory
                telemetry = com.example.data.PendingCombatTelemetry(
                    unitedAttacks = summary.unitedAttacksUsed,
                    specialAttacks = summary.specialAttacksUsed,
                    statusApplied = summary.statusAppliedCount,
                    supportMoves = summary.supportMovesUsed,
                    hadSynergyWin = summary.victory && summary.hadActiveSynergy,
                    usedZordWin = summary.victory && summary.usedZordPhase,
                    bossesDefeated = if (summary.victory) summary.bossesDefeatedCount else 0,
                )
                com.example.data.PendingBattleRewardPayload.BattleTowerReward(
                    towerIdKey = cfg.towerId.key,
                    floor = cfg.floor,
                    victory = summary.victory,
                    usedModifierIds = cfg.activeModifierIds,
                    hiddenZordTriggered = summary.towerHiddenZordTriggered,
                    hiddenZordDefeated = summary.towerHiddenZordDefeated,
                )
            }
            is BattleLaunchConfig.GridDungeon -> {
                publishLeaderboard = summary.victory
                telemetry = com.example.data.PendingCombatTelemetry(
                    unitedAttacks = summary.unitedAttacksUsed,
                    specialAttacks = summary.specialAttacksUsed,
                    statusApplied = summary.statusAppliedCount,
                    supportMoves = summary.supportMovesUsed,
                    hadSynergyWin = summary.victory && summary.hadActiveSynergy,
                    usedZordWin = summary.victory && summary.usedZordPhase,
                    bossesDefeated = if (summary.victory && cfg.bossId != null) 1 else 0,
                )
                val floorRoom = com.example.model.MachineMoonBaseFloorCatalog
                    .getFloor(cfg.floorNumber)
                    .rooms.values
                    .find { it.id == cfg.roomId }
                val weekKey = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey()
                val checkpointString = if (summary.victory && floorRoom?.isCheckpoint == true) {
                    "${floorRoom.floorIndex}:${floorRoom.coordLabel}"
                } else null
                gridExploration = com.example.data.PendingGridDungeonExploration(
                    victory = summary.victory,
                    isChallengeMode = cfg.isChallengeMode,
                    bossId = cfg.bossId,
                    exploredRoomIds = listOf(cfg.roomId),
                    weeklyClearedRoomIds = if (summary.victory) {
                        (listOf(cfg.roomId) + summary.weeklySecurityPersistKeys).distinct()
                    } else {
                        summary.weeklySecurityPersistKeys.toList()
                    },
                    checkpointFloorCoord = checkpointString,
                    completedTriumphIds = if (summary.victory) summary.earnedMachineMoonBaseTriumphIds else emptyList(),
                    postBattleRangerHp = summary.postBattleRangerHp,
                    postBattleRangerMaxHp = summary.postBattleRangerMaxHp,
                )
                if (!summary.victory) {
                    com.example.data.PendingBattleRewardPayload.GridDungeonDefeatOnly(roomId = cfg.roomId)
                } else if (cfg.isChallengeMode) {
                    val bossDef = cfg.bossId?.let { com.example.model.GridDungeonCatalog.bossById(it) }
                    val baseBundle = cfg.guaranteedRewardBundle ?: if (bossDef != null) {
                        com.example.model.GridDungeonCatalog.rollBossRewards(
                            boss = bossDef,
                            isFirstClearOfWeek = cfg.isFirstWeeklyClear,
                            unlockedMachineWeaponIds = data.profile.unlockedMachineWeaponIds.toSet(),
                        )
                    } else if (floorRoom != null) {
                        val normalRoomReward = com.example.model.GridDungeonProgressionEngine.normalRoomRewardFor(floorRoom)
                        com.example.model.GridDungeonRewardBundle(
                            sourceTitle = "Challenge Sector ${cfg.floorNumber} (${floorRoom.id})",
                            gridDungeonCreditsEarned = normalRoomReward.gridCredits,
                            powerCoinsEarned = normalRoomReward.powerCoins,
                            zordCrystalsEarned = normalRoomReward.droppedZordShards,
                            bonusMaterialsEarned = normalRoomReward.bonusMaterials,
                            bonusSuperChargedCrystals = normalRoomReward.morphinCrystals,
                        )
                    } else {
                        null
                    }
                    if (baseBundle != null) {
                        val scaledBase = com.example.model.GridDungeonChallengeCatalog.scaleChallengeRewardBundle(
                            base = baseBundle,
                            isChallengeMode = true,
                            dungeonId = cfg.dungeonId,
                            selectedModifierIds = cfg.selectedChallengeModifierIds,
                        )
                        val pyramidasGemsRolled = PyramidasAcquisitionPolicy.rollPyramidasGems(
                            source = PyramidasDropSource.GRID_DUNGEON_BOSS,
                            bossId = cfg.bossId,
                            isChallengeMode = true,
                            dropRoll = kotlin.random.Random.nextFloat(),
                            quantityRoll = kotlin.random.Random.nextFloat(),
                        )
                        val scaledBundle = if (pyramidasGemsRolled > 0) {
                            val mergedCrystals = scaledBase.zordCrystalsEarned.toMutableMap()
                            mergedCrystals[PyramidasAcquisitionPolicy.PYRAMIDAS_ZORD_ID] =
                                (mergedCrystals[PyramidasAcquisitionPolicy.PYRAMIDAS_ZORD_ID] ?: 0) + pyramidasGemsRolled
                            scaledBase.copy(zordCrystalsEarned = mergedCrystals)
                        } else {
                            scaledBase
                        }
                        val droppedChallengeWeapon = com.example.model.GridDungeonChallengeCatalog.rollChallengeWeaponDrop(
                            dungeonId = cfg.dungeonId,
                            unlockedWeaponIds = data.profile.unlockedMachineWeaponIds.toSet(),
                            selectedModifierIds = cfg.selectedChallengeModifierIds,
                            isBoss = cfg.bossId != null,
                        )
                        com.example.data.PendingBattleRewardPayload.GridDungeonChallengeReward(
                            dungeonId = cfg.dungeonId,
                            bossId = cfg.bossId ?: cfg.roomId,
                            selectedModifierIds = cfg.selectedChallengeModifierIds,
                            rewards = com.example.data.PendingGridDungeonRewardBundleDto.fromDomain(scaledBundle),
                            droppedChallengeWeaponId = droppedChallengeWeapon,
                            weekKey = weekKey,
                        )
                    } else {
                        com.example.data.PendingBattleRewardPayload.GridDungeonDefeatOnly(roomId = cfg.roomId)
                    }
                } else if (cfg.bossId != null) {
                    val bossDef = com.example.model.GridDungeonCatalog.bossById(cfg.bossId)
                    val rewards = cfg.guaranteedRewardBundle ?: (if (bossDef != null) {
                        com.example.model.GridDungeonCatalog.rollBossRewards(
                            boss = bossDef,
                            isFirstClearOfWeek = cfg.isFirstWeeklyClear,
                            unlockedMachineWeaponIds = data.profile.unlockedMachineWeaponIds.toSet(),
                        )
                    } else {
                        com.example.model.GridDungeonCatalog.rollDungeonChestRewards(
                            unlockedMachineWeaponIds = data.profile.unlockedMachineWeaponIds.toSet(),
                        )
                    })
                    com.example.data.PendingBattleRewardPayload.GridDungeonBossReward(
                        bossId = cfg.bossId,
                        isFirstWeeklyClear = cfg.isFirstWeeklyClear,
                        rewards = com.example.data.PendingGridDungeonRewardBundleDto.fromDomain(rewards),
                    )
                } else if (floorRoom != null) {
                    val resolvedReward = com.example.model.GridDungeonProgressionEngine.normalRoomRewardFor(floorRoom)
                    com.example.data.PendingBattleRewardPayload.GridDungeonRoomReward(
                        roomId = floorRoom.id,
                        credits = resolvedReward.gridCredits,
                        powerCoins = resolvedReward.powerCoins,
                        morphinCrystals = resolvedReward.morphinCrystals,
                        zordShards = resolvedReward.droppedZordShards,
                        bonusMaterialsByKey = resolvedReward.bonusMaterials.mapKeys { it.key.key },
                        weeklyItemId = resolvedReward.weeklyItem?.id,
                        weekKey = weekKey,
                    )
                } else {
                    com.example.data.PendingBattleRewardPayload.GridDungeonDefeatOnly(roomId = cfg.roomId)
                }
            }
            is BattleLaunchConfig.EndlessArena -> {
                publishLeaderboard = summary.endlessWavesCleared > 0
                telemetry = com.example.data.PendingCombatTelemetry(
                    unitedAttacks = summary.unitedAttacksUsed,
                    specialAttacks = summary.specialAttacksUsed,
                    statusApplied = summary.statusAppliedCount,
                    supportMoves = summary.supportMovesUsed,
                    hadSynergyWin = summary.endlessWavesCleared > 0 && summary.hadActiveSynergy,
                    usedZordWin = summary.endlessWavesCleared > 0 && summary.usedZordPhase,
                    bossesDefeated = summary.bossesDefeatedCount,
                )
                val runId = cfg.runId.takeIf { it.isNotBlank() } ?: resolvedBattleId
                val arenaRewards = com.example.model.EndlessArenaCatalog.computeFinalRewards(
                    runId = runId,
                    kind = cfg.arenaKind,
                    wavesCleared = summary.endlessWavesCleared,
                    earnedWeaponIds = summary.droppedWeaponIds,
                )
                com.example.data.PendingBattleRewardPayload.EndlessArenaReward(
                    runId = arenaRewards.runId,
                    arenaKindKey = arenaRewards.arenaKind.key,
                    wavesCleared = arenaRewards.wavesCleared,
                    bossesDefeated = arenaRewards.bossesDefeated,
                    specOpsCrystals = arenaRewards.specOpsCrystals,
                    powerCoins = arenaRewards.powerCoins,
                    upgradeCores = arenaRewards.upgradeCores,
                    zordAlloys = arenaRewards.zordAlloys,
                    passXp = arenaRewards.passXp,
                    earnedWeaponIds = arenaRewards.earnedWeaponIds,
                )
            }
            else -> error("Unsupported PvE battle launch config: $cfg")
        }

        return com.example.data.PendingBattleRewardRecord(
            battleInstanceId = resolvedBattleId,
            userId = currentUserId,
            isOfflineScope = repository.isOfflineMode,
            createdAtMs = System.currentTimeMillis(),
            payload = payload,
            telemetry = telemetry,
            codexObservations = summary.codexObservations,
            bossAdaptationUpdates = summary.bossAdaptationUpdates,
            publishLeaderboard = publishLeaderboard,
            gridDungeonExploration = gridExploration,
        )
    }

    private fun publishRecordedBattleBanner(
        cfg: BattleLaunchConfig,
        summary: BattleResultSummary,
        profileSnapshot: PlayerProfile,
        outcome: com.example.data.BattleRewardPersistenceOutcome.Recorded,
    ) {
        when (cfg) {
            is BattleLaunchConfig.Mission -> {
                if (!outcome.message.isNullOrBlank()) {
                    _statusBanner.value = outcome.message
                }
            }
            is BattleLaunchConfig.SpecialOps -> {
                if (!outcome.message.isNullOrBlank()) {
                    _statusBanner.value = outcome.message
                }
            }
            is BattleLaunchConfig.BattleTower -> {
                if (!summary.victory) {
                    val checkpoint = if (cfg.towerId.checkpointInterval <= 0) {
                        1
                    } else {
                        val highest = BattleTowerCatalog.snapshotFor(profileSnapshot, cfg.towerId).highestFloor
                        BattleTowerCatalog.checkpointFloorFor(cfg.towerId, highest)
                    }
                    _statusBanner.value = if (cfg.towerId == BattleTowerId.STANDARD) {
                        "Defeated in Standard Battle Tower — run reset to Floor 1!"
                    } else {
                        "Defeated in ${cfg.towerId.title} — returned to Floor $checkpoint checkpoint."
                    }
                } else if (outcome.towerRewards != null && outcome.towerRewards.specialSummary.isNotBlank()) {
                    _statusBanner.value = outcome.towerRewards.specialSummary
                } else {
                    _statusBanner.value = "${cfg.towerId.title} Floor ${cfg.floor} Cleared!"
                }
            }
            is BattleLaunchConfig.GridDungeon -> {
                if (summary.victory) {
                    if (cfg.isChallengeMode) {
                        if (!outcome.message.isNullOrBlank()) {
                            _statusBanner.value = outcome.message
                        }
                    } else {
                        _statusBanner.value = if (com.example.model.GridDungeonProgressionEngine.isFinalBossMondoId(cfg.bossId)) {
                            "King Mondo Defeated! Machine Moon Base Infiltration Complete!"
                        } else if (cfg.bossId != null) {
                            "Sector Boss Neutralized!"
                        } else {
                            "Sector Room Secured!"
                        }
                    }
                }
            }
            is BattleLaunchConfig.EndlessArena -> {
                if (!outcome.message.isNullOrBlank()) {
                    _statusBanner.value = outcome.message
                }
            }
            else -> Unit
        }
    }

    fun claimActMilestone(actId: String, milestoneId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimActMilestone(data.profile, actId, milestoneId)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Milestone not yet unlocked" }
        }
    }

    fun claimActChallenge(actId: String, challengeId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimActChallenge(data.profile, actId, challengeId)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Challenge not yet completed" }
        }
    }

    fun claimActMastery(actId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimActMastery(data.profile, actId)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Act Mastery requirements not yet met" }
        }
    }

    // --- Grid Dungeons ---
    fun openGridDungeonChest(
        onComplete: (com.example.model.GridDungeonRewardBundle?) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Locked during active Grid Dungeon combat — resolve or retreat first."
            onComplete(null)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.openGridDungeonChest(data.profile)
                .onSuccess { bundle ->
                    _statusBanner.value = "Grid Dungeon Chest Opened! +${bundle.gridDungeonCreditsEarned} Credits • +${bundle.powerCoinsEarned} Coins"
                    onComplete(bundle)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Could not open Grid Dungeon Chest"
                    onComplete(null)
                }
        }
    }

    private val isOpeningDungeonSupplyChest = java.util.concurrent.atomic.AtomicBoolean(false)

    fun openDungeonSupplyChest(
        dungeonId: String = com.example.model.DungeonSupplyChestCatalog.MACHINE_MOON_BASE_DUNGEON_ID,
        chestId: String = com.example.model.DungeonSupplyChestCatalog.MACHINE_MOON_BASE_CHEST_ID,
        onComplete: (com.example.model.DungeonSupplyChestOpenResult?) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Locked during active Grid Dungeon combat — resolve or retreat first."
            onComplete(null)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: run {
            onComplete(null)
            return
        }
        if (!isOpeningDungeonSupplyChest.compareAndSet(false, true)) {
            onComplete(null)
            return
        }
        val redemptionId = java.util.UUID.randomUUID().toString()
        viewModelScope.launch {
            try {
                repository.openDungeonSupplyChest(
                    profile = data.profile,
                    dungeonId = dungeonId,
                    chestId = chestId,
                    redemptionId = redemptionId,
                )
                    .onSuccess { result ->
                        _statusBanner.value = "${result.chestDef.chestTitle} Opened! +${result.rewards.gridDungeonCreditsEarned} Credits • +${result.rewards.powerCoinsEarned} Coins • +${result.morphinCrystalsEarned} Crystals"
                        onComplete(result)
                    }
                    .onFailure { err ->
                        _statusBanner.value = err.localizedMessage ?: "Could not open Dungeon Supply Chest"
                        onComplete(null)
                    }
            } finally {
                isOpeningDungeonSupplyChest.set(false)
            }
        }
    }

    fun purchaseGridDungeonShopOffer(offer: com.example.model.GridDungeonShopOfferDef) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.purchaseGridDungeonShopOffer(data.profile, offer)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { err -> _statusBanner.value = err.localizedMessage ?: "Purchase failed" }
        }
    }

    fun claimMachineMoonBaseTriumph(triumphId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimMachineMoonBaseTriumph(data.profile, triumphId)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { err -> _statusBanner.value = err.localizedMessage ?: "Could not claim Triumph" }
        }
    }

    fun claimSecretHunterReward(choice: com.example.model.SecretHunterRewardChoice) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimSecretHunterReward(data.profile, choice)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { err -> _statusBanner.value = err.localizedMessage ?: "Could not claim Secret Hunter reward" }
        }
    }

    fun claimChallengeModifierMastery() {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimChallengeModifierMastery(data.profile)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { err -> _statusBanner.value = err.localizedMessage ?: "Could not claim Challenge Modifier Mastery" }
        }
    }

    fun saveGridDungeonExploration(
        exploredRoomIds: List<String>,
        solvedPuzzleIds: List<String>,
        weeklyClearedRoomIds: List<String> = emptyList(),
        unlockedWeeklyItemIds: List<String> = emptyList(),
        triggeredBossRoomIds: List<String> = emptyList(),
        checkpointFloorCoord: String? = null,
        clearCheckpoint: Boolean = false,
        puzzleEffectKeys: List<String> = emptyList(),
        unlockedSecretRoomIds: List<String> = emptyList(),
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Exploration updates are locked while Grid Dungeon combat is in progress."
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.saveGridDungeonExploration(
                profile = data.profile,
                exploredRoomIds = exploredRoomIds,
                solvedPuzzleIds = solvedPuzzleIds,
                weeklyClearedRoomIds = weeklyClearedRoomIds,
                unlockedWeeklyItemIds = unlockedWeeklyItemIds,
                triggeredBossRoomIds = triggeredBossRoomIds,
                checkpointFloorCoord = checkpointFloorCoord,
                clearCheckpoint = clearCheckpoint,
                puzzleEffectKeys = puzzleEffectKeys,
                unlockedSecretRoomIds = unlockedSecretRoomIds,
            )
        }
    }

    fun solveGridDungeonPuzzle(
        room: com.example.model.GridRoomDef,
        evalResult: com.example.model.GridDungeonPuzzleEngine.PuzzleEvaluationResult,
        onComplete: (String?) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Cannot interact with Grid Dungeon puzzle consoles during active combat."
            onComplete(null)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.solveGridDungeonPuzzle(
                profile = data.profile,
                room = room,
                evalResult = evalResult,
            )
                .onSuccess { msg ->
                    _statusBanner.value = msg
                    onComplete(msg)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Puzzle console synchronization failed"
                    onComplete(null)
                }
        }
    }

    fun claimGridDungeonRoomReward(
        roomId: String,
        credits: Long,
        powerCoins: Long,
        morphinCrystals: Int,
        zordShards: Map<String, Int> = emptyMap(),
        bonusMaterials: Map<com.example.model.ZordMaterialId, Int> = emptyMap(),
        weeklyItemId: String? = null,
        onComplete: (String?) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Cannot claim caches during active Grid Dungeon combat."
            onComplete(null)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimGridDungeonRoomReward(
                profile = data.profile,
                roomId = roomId,
                credits = credits,
                powerCoins = powerCoins,
                morphinCrystals = morphinCrystals,
                zordShards = zordShards,
                bonusMaterials = bonusMaterials,
                weeklyItemId = weeklyItemId,
            )
                .onSuccess { msg ->
                    _statusBanner.value = msg
                    onComplete(msg)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Room cache already claimed"
                    onComplete(null)
                }
        }
    }

    fun discoverGridDungeonSecret(
        secretRoomId: String,
        onComplete: (String?) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Secret investigation is locked during active Grid Dungeon combat."
            onComplete(null)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.discoverGridDungeonSecret(data.profile, secretRoomId)
                .onSuccess { msg ->
                    _statusBanner.value = msg
                    onComplete(msg)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Unable to investigate secret clue"
                    onComplete(null)
                }
        }
    }

    fun triggerGridScannerPing(
        floorIndex: Int,
        onComplete: (String?) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Grid Scanner Ping is locked during active Grid Dungeon combat."
            onComplete(null)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.triggerGridScannerPing(data.profile, floorIndex)
                .onSuccess { msg ->
                    _statusBanner.value = msg
                    onComplete(msg)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Grid Scanner unavailable"
                    onComplete(null)
                }
        }
    }

    fun rechargeGridScannerAtCheckpoint(
        floorIndex: Int,
        roomId: String,
        onComplete: (String?) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Grid Scanner recharge is locked during active Grid Dungeon combat."
            onComplete(null)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.rechargeGridScannerAtCheckpoint(data.profile, floorIndex, roomId)
                .onSuccess { msg ->
                    _statusBanner.value = msg
                    onComplete(msg)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Scanner recharge unavailable"
                    onComplete(null)
                }
        }
    }

    fun ascendGridDungeonFloor(
        fromFloor: Int,
        toFloor: Int,
        onComplete: (Boolean) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Sector lift is locked during active Grid Dungeon combat."
            onComplete(false)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.ascendGridDungeonFloor(data.profile, fromFloor, toFloor)
                .onSuccess {
                    onComplete(true)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Sector lift is sealed"
                    onComplete(false)
                }
        }
    }

    fun activateGridDungeonCheckpoint(
        roomId: String,
        onComplete: (Boolean) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Cannot activate checkpoints during active combat."
            onComplete(false)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.activateGridDungeonCheckpoint(data.profile, roomId)
                .onSuccess { msg ->
                    _statusBanner.value = msg
                    onComplete(true)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Could not activate checkpoint"
                    onComplete(false)
                }
        }
    }

    fun fastTravelGridDungeonCheckpoint(
        fromFloor: Int,
        targetRoomId: String,
        onResult: (com.example.model.GridRoomDef?) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Checkpoint fast travel is locked during active combat."
            onResult(null)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.fastTravelGridDungeonCheckpoint(data.profile, fromFloor, targetRoomId)
                .onSuccess { targetRoom ->
                    val cpTitle = targetRoom.checkpointDef?.title ?: targetRoom.name
                    _statusBanner.value = "Fast Traveled to $cpTitle (Floor ${targetRoom.floorIndex} • ${targetRoom.coordLabel})"
                    onResult(targetRoom)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Checkpoint fast travel unavailable"
                    onResult(null)
                }
        }
    }

    fun completeGridDungeonCheckpointRecovery(
        roomId: String,
        squadMaxHpByRangerId: Map<String, Int>,
        onComplete: (Boolean) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Checkpoint recovery is locked during active combat."
            onComplete(false)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.completeGridDungeonCheckpointRecovery(
                profile = data.profile,
                roomId = roomId,
                squadMaxHpByRangerId = squadMaxHpByRangerId,
            )
                .onSuccess {
                    _statusBanner.value = "Checkpoint Recovery Complete! Living Rangers +25% Max HP • Defeated Rangers Revived at 50% HP."
                    onComplete(true)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Checkpoint recovery unavailable"
                    onComplete(false)
                }
        }
    }

    fun recordGridDungeonRoomEnvironmentChange(
        roomId: String,
        kind: com.example.model.DungeonRoomStateChangeKind,
        objectId: String,
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) return
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.recordGridDungeonRoomEnvironmentChange(
                profile = data.profile,
                roomId = roomId,
                kind = kind,
                objectId = objectId,
            )
        }
    }

    fun discoverGridDungeonCrossFloorConnection(
        connectionId: String,
        onComplete: (Boolean) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Cannot inspect passages during active combat."
            onComplete(false)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.discoverGridDungeonCrossFloorConnection(data.profile, connectionId)
                .onSuccess { msg ->
                    _statusBanner.value = msg
                    onComplete(true)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Could not reveal cross-floor passage"
                    onComplete(false)
                }
        }
    }

    fun traverseGridDungeonCrossFloorConnection(
        fromFloor: Int,
        connectionId: String,
        onResult: (com.example.model.GridRoomDef?) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Cannot change floors during active combat."
            onResult(null)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.traverseGridDungeonCrossFloorConnection(data.profile, fromFloor, connectionId)
                .onSuccess { targetRoom ->
                    _statusBanner.value = "Traversed to Floor ${targetRoom.floorIndex}: ${targetRoom.name} [${targetRoom.coordLabel}]"
                    onResult(targetRoom)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Cross-floor passage is sealed"
                    onResult(null)
                }
        }
    }

    fun executeGridDungeonEnvInteraction(
        objectId: String,
        methodId: String,
        squadMaxHpByRangerId: Map<String, Int> = emptyMap(),
        onResult: (com.example.model.EnvObjectInteractionResult?) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Environmental interactions are unavailable during active combat."
            onResult(null)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        val ownedMap = data.rangers.associateBy { it.rangerId }
        viewModelScope.launch {
            repository.executeGridDungeonEnvInteraction(
                profile = data.profile,
                ownedRangers = ownedMap,
                objectId = objectId,
                methodId = methodId,
                squadMaxHpByRangerId = squadMaxHpByRangerId,
            )
                .onSuccess { res ->
                    _statusBanner.value = res.feedbackMessage
                    onResult(res)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Interaction unavailable"
                    onResult(null)
                }
        }
    }

    fun submitGridDungeonOptionalPuzzleStep(
        puzzleId: String,
        stepIndex: Int,
        squadMaxHpByRangerId: Map<String, Int> = emptyMap(),
        onResult: (com.example.model.OptionalPuzzleAttemptResult?) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Puzzles cannot be operated during active combat."
            onResult(null)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.submitGridDungeonOptionalPuzzleStep(
                profile = data.profile,
                puzzleId = puzzleId,
                stepIndex = stepIndex,
                squadMaxHpByRangerId = squadMaxHpByRangerId,
            )
                .onSuccess { res ->
                    _statusBanner.value = res.feedbackMessage
                    onResult(res)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Optional puzzle locked"
                    onResult(null)
                }
        }
    }

    fun submitGridDungeonCipherCode(
        consoleId: String,
        enteredDigits: List<Int>,
        squadMaxHpByRangerId: Map<String, Int> = emptyMap(),
        onResult: (com.example.model.CipherSubmitResult?) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Cipher consoles cannot be used during active combat."
            onResult(null)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.submitGridDungeonCipherCode(
                profile = data.profile,
                consoleId = consoleId,
                enteredDigits = enteredDigits,
                squadMaxHpByRangerId = squadMaxHpByRangerId,
            )
                .onSuccess { res ->
                    _statusBanner.value = res.feedbackMessage
                    onResult(res)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Cipher submission failed"
                    onResult(null)
                }
        }
    }

    fun placeGridDungeonWeaponPedestal(
        pedestalId: String,
        onResult: (com.example.model.PedestalPlacementResult?) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Pedestals cannot be used during active combat."
            onResult(null)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.placeGridDungeonWeaponPedestal(
                profile = data.profile,
                pedestalId = pedestalId,
            )
                .onSuccess { res ->
                    _statusBanner.value = res.feedbackMessage
                    onResult(res)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Weapon pedestal requirement not met"
                    onResult(null)
                }
        }
    }

    fun claimGridDungeonZeoCrystalAura(
        onResult: (com.example.model.ZeoSanctumClaimResult?) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Sanctum pedestal cannot be accessed during active combat."
            onResult(null)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimGridDungeonZeoCrystalAura(profile = data.profile)
                .onSuccess { res ->
                    _statusBanner.value = res.feedbackMessage
                    onResult(res)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Zeo Crystal Sanctum remains sealed"
                    onResult(null)
                }
        }
    }

    fun claimGridDungeonZeoSanctumChest(
        onResult: (com.example.model.ZeoSanctumClaimResult?) -> Unit = {},
        isCombatLocked: Boolean = _isGridDungeonCombatActive.value,
    ) {
        if (isCombatLocked) {
            _statusBanner.value = "Sanctum chest cannot be opened during active combat."
            onResult(null)
            return
        }
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.claimGridDungeonZeoSanctumChest(profile = data.profile)
                .onSuccess { res ->
                    _statusBanner.value = res.feedbackMessage
                    onResult(res)
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Sanctum chest unavailable"
                    onResult(null)
                }
        }
    }

    fun equipMachineWeapon(rangerId: String, weaponId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.equipMachineWeapon(data.profile, rangerId, weaponId)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { err -> _statusBanner.value = err.localizedMessage ?: "Failed to equip weapon" }
        }
    }

    fun selectMachineWeaponPassive(rangerId: String, weaponId: String, passiveId: String) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.selectMachineWeaponPassive(data.profile, rangerId, weaponId, passiveId)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { err -> _statusBanner.value = err.localizedMessage ?: "Failed to select passive" }
        }
    }

    fun claimTowerMilestone(towerId: BattleTowerId, floor: Int) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        launchGuardedClaim("tower_ms_${towerId.key}_$floor") {
            repository.claimTowerMilestone(data.profile, towerId, floor)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { err -> _statusBanner.value = err.localizedMessage ?: "Milestone not unlocked" }
        }
    }

    fun selectChallengeWeaponPerks(weaponId: String, perkIds: List<String>) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.selectChallengeWeaponPerks(data.profile, weaponId, perkIds)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { err -> _statusBanner.value = err.localizedMessage ?: "Failed to update perks" }
        }
    }

    fun recordGridDungeonChallengeClear(
        dungeonId: String,
        bossId: String,
        selectedModifierIds: List<String>,
        rewards: com.example.model.GridDungeonRewardBundle,
        droppedChallengeWeaponId: String? = null,
    ) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        launchGuardedClaim("gd_chal_${dungeonId}_${bossId}_${System.currentTimeMillis() / 1000L}") {
            repository.recordGridDungeonChallengeClear(
                profile = data.profile,
                dungeonId = dungeonId,
                bossId = bossId,
                selectedModifierIds = selectedModifierIds,
                rewards = rewards,
                droppedChallengeWeaponId = droppedChallengeWeaponId,
            )
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { err -> _statusBanner.value = err.localizedMessage ?: "Failed to save Challenge Mode clear" }
        }
    }

    fun recordEndlessArenaRunFinalization(rewards: com.example.model.EndlessArenaFinalRewards) {
        val data = (dashboardState.value as? UiState.Success)?.data ?: return
        launchGuardedClaim("arena_run_${rewards.runId}") {
            repository.recordEndlessArenaRunFinalization(data.profile, rewards)
                .onSuccess { msg -> _statusBanner.value = msg }
                .onFailure { err -> _statusBanner.value = err.localizedMessage ?: "Arena rewards already recorded" }
        }
    }

    // --- Batch 3: Portable Offline Save Export / Import (strictly isolated from Cloud accounts) ---

    private val _offlineSaveTransferState = MutableStateFlow(OfflineSaveTransferUiState())
    val offlineSaveTransferState: StateFlow<OfflineSaveTransferUiState> =
        _offlineSaveTransferState.asStateFlow()

    fun isOfflineSaveTransferAllowed(): Boolean =
        repository.isOfflineMode && currentUserId == OfflineGameRepository.OFFLINE_USER_ID

    suspend fun prepareOfflineSaveExport(): Result<OfflineSaveExportResult> {
        if (!isOfflineSaveTransferAllowed()) {
            val msg = "Offline save export is isolated from Cloud Mode and is unavailable here."
            _offlineSaveTransferState.value = _offlineSaveTransferState.value.copy(
                isBusy = false,
                statusMessage = msg,
                statusIsError = true,
            )
            return Result.failure(IllegalStateException(msg))
        }
        _offlineSaveTransferState.value = _offlineSaveTransferState.value.copy(
            isBusy = true,
            statusMessage = null,
            statusIsError = false,
        )
        val result = repository.exportOfflineSavePackage()
        result.onFailure { err ->
            _offlineSaveTransferState.value = _offlineSaveTransferState.value.copy(
                isBusy = false,
                statusMessage = err.localizedMessage ?: "Failed to prepare offline save export.",
                statusIsError = true,
            )
        }
        return result
    }

    fun reportOfflineSaveExportOutcome(
        verified: Boolean,
        fileName: String?,
        callsign: String?,
        errorMessage: String? = null,
        cancelled: Boolean = false,
    ) {
        if (cancelled) {
            _offlineSaveTransferState.value = _offlineSaveTransferState.value.copy(
                isBusy = false,
                statusMessage = "Export cancelled. Your active offline save was not changed.",
                statusIsError = false,
            )
            return
        }
        _offlineSaveTransferState.value = if (verified) {
            val label = fileName?.takeIf { it.isNotBlank() } ?: "selected file"
            val who = callsign?.takeIf { it.isNotBlank() } ?: "OfflineRanger"
            _offlineSaveTransferState.value.copy(
                isBusy = false,
                statusMessage = "Exported offline save for $who to $label (SHA-256 verified).",
                statusIsError = false,
            )
        } else {
            _offlineSaveTransferState.value.copy(
                isBusy = false,
                statusMessage = errorMessage ?: "Export write could not be verified. Active save unchanged.",
                statusIsError = true,
            )
        }
    }

    fun inspectIncomingOfflineSave(rawContent: String) {
        if (!isOfflineSaveTransferAllowed()) {
            _offlineSaveTransferState.value = _offlineSaveTransferState.value.copy(
                isBusy = false,
                dialogState = OfflineSaveImportDialogState.ValidationError(
                    code = OfflineSaveValidationErrorCode.NON_OFFLINE_PROFILE,
                    title = "Cloud Mode Protected",
                    message = "Offline save import cannot be used while signed into a Cloud account.",
                ),
            )
            return
        }
        viewModelScope.launch {
            _offlineSaveTransferState.value = _offlineSaveTransferState.value.copy(
                isBusy = true,
                statusMessage = null,
                statusIsError = false,
            )
            repository.inspectOfflineSaveImport(rawContent)
                .onSuccess { preview ->
                    _offlineSaveTransferState.value = _offlineSaveTransferState.value.copy(
                        isBusy = false,
                        dialogState = OfflineSaveImportDialogState.AwaitingConfirmation(preview = preview),
                    )
                }
                .onFailure { err ->
                    val dialog = if (err is OfflineSaveImportValidationException) {
                        OfflineSaveImportDialogState.ValidationError(
                            code = err.invalid.code,
                            title = err.invalid.title,
                            message = err.invalid.message,
                        )
                    } else {
                        OfflineSaveImportDialogState.ValidationError(
                            code = OfflineSaveValidationErrorCode.INVALID_JSON,
                            title = "Could Not Validate Save File",
                            message = err.localizedMessage ?: "Selected file failed offline save validation.",
                        )
                    }
                    _offlineSaveTransferState.value = _offlineSaveTransferState.value.copy(
                        isBusy = false,
                        dialogState = dialog,
                    )
                }
        }
    }

    fun reportOfflineSaveReadFailure(message: String) {
        _offlineSaveTransferState.value = _offlineSaveTransferState.value.copy(
            isBusy = false,
            dialogState = OfflineSaveImportDialogState.ValidationError(
                code = OfflineSaveValidationErrorCode.EMPTY_OR_OVERSIZED,
                title = "Unable to Open Save File",
                message = message,
            ),
        )
    }

    fun onOfflineSaveFilePickerCancelled() {
        _offlineSaveTransferState.value = _offlineSaveTransferState.value.copy(
            isBusy = false,
            statusMessage = "Import cancelled. Your existing offline save was left untouched.",
            statusIsError = false,
        )
    }

    suspend fun preparePreImportBackupExport(): Result<OfflineSaveExportResult> {
        if (!isOfflineSaveTransferAllowed()) {
            return Result.failure(IllegalStateException("Offline backup is unavailable in Cloud Mode."))
        }
        return repository.exportOfflineSavePackage()
    }

    fun onPreImportBackupResult(
        verified: Boolean,
        fileName: String? = null,
        sha256: String? = null,
        errorMessage: String? = null,
    ) {
        val currentDialog = _offlineSaveTransferState.value.dialogState
        if (currentDialog !is OfflineSaveImportDialogState.AwaitingConfirmation) return
        _offlineSaveTransferState.value = _offlineSaveTransferState.value.copy(
            dialogState = if (verified) {
                currentDialog.copy(
                    backupCreated = true,
                    backupFileName = fileName ?: "backup.json",
                    backupSha256 = sha256,
                    backupError = null,
                    isBusy = false,
                )
            } else {
                currentDialog.copy(
                    backupCreated = false,
                    backupFileName = null,
                    backupSha256 = null,
                    backupError = errorMessage ?: "Backup could not be verified. Your current save was not replaced.",
                    isBusy = false,
                )
            },
        )
    }

    fun confirmOfflineSaveImport() {
        if (!isOfflineSaveTransferAllowed()) {
            cancelOfflineSaveImport()
            return
        }
        val currentDialog = _offlineSaveTransferState.value.dialogState
        if (currentDialog !is OfflineSaveImportDialogState.AwaitingConfirmation || currentDialog.isBusy) {
            return
        }
        viewModelScope.launch {
            _offlineSaveTransferState.value = _offlineSaveTransferState.value.copy(
                isBusy = true,
                dialogState = currentDialog.copy(isBusy = true),
            )
            repository.commitOfflineSaveImport(currentDialog.preview)
                .onSuccess { importedSummary ->
                    syncRecoveryStateFromRepository()
                    _activeSaveWarning.value = null
                    _offlineSaveTransferState.value = _offlineSaveTransferState.value.copy(
                        isBusy = false,
                        dialogState = OfflineSaveImportDialogState.Idle,
                        statusMessage = "Imported offline save: ${importedSummary.callsign} (Lv ${importedSummary.level}, ${importedSummary.unlockedRangersCount} Rangers).",
                        statusIsError = false,
                    )
                }
                .onFailure { err ->
                    val dialog = if (err is OfflineSaveImportValidationException) {
                        OfflineSaveImportDialogState.ValidationError(
                            code = err.invalid.code,
                            title = err.invalid.title,
                            message = err.invalid.message,
                        )
                    } else {
                        OfflineSaveImportDialogState.ValidationError(
                            code = OfflineSaveValidationErrorCode.SEMANTIC_VALIDATION_FAILED,
                            title = "Import Failed — Original Save Preserved",
                            message = (err.localizedMessage ?: "Storage write failed.") +
                                " Your existing offline save remains intact.",
                        )
                    }
                    _offlineSaveTransferState.value = _offlineSaveTransferState.value.copy(
                        isBusy = false,
                        dialogState = dialog,
                    )
                }
        }
    }

    fun cancelOfflineSaveImport() {
        val wasAwaitingConfirm =
            _offlineSaveTransferState.value.dialogState is OfflineSaveImportDialogState.AwaitingConfirmation
        _offlineSaveTransferState.value = _offlineSaveTransferState.value.copy(
            isBusy = false,
            dialogState = OfflineSaveImportDialogState.Idle,
            statusMessage = if (wasAwaitingConfirm) {
                "Import cancelled. Your existing offline save was not changed."
            } else {
                _offlineSaveTransferState.value.statusMessage
            },
            statusIsError = false,
        )
    }

    fun dismissOfflineSaveTransferStatus() {
        _offlineSaveTransferState.value = _offlineSaveTransferState.value.copy(
            statusMessage = null,
            statusIsError = false,
        )
    }

    private companion object {
        const val TAG = "GameViewModel"
    }
}
