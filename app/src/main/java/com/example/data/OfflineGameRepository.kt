package com.example.data

import android.content.Context
import com.example.model.ActiveExpeditionDeployment
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.CampaignCatalog
import com.example.model.CarrierZordCatalog
import com.example.model.Clan
import com.example.model.ClanMessage
import com.example.model.ColorCrystalTrialCatalog
import com.example.model.DailyMissionCatalog
import com.example.model.DailyMissionCategory
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.ExpeditionCatalog
import com.example.model.ExpeditionCompletionReport
import com.example.model.ExpeditionDifficulty
import com.example.model.ExpeditionEngine
import com.example.model.ExpeditionGrade
import com.example.model.PerformanceRatingConfig
import com.example.model.ExpeditionPassCatalog
import com.example.model.ExpeditionShopCatalog
import com.example.model.AuricConquerorRules
import com.example.model.GameCatalog
import com.example.model.GemColor
import com.example.model.GemTier
import com.example.model.LeaderboardEntry
import com.example.model.LeaderboardValidator
import com.example.model.LootPodEligibilityPolicy
import com.example.model.MaterialFarmingCatalog
import com.example.model.MoveProgressionCatalog
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.ProfileCatalog
import com.example.model.PvpLog
import com.example.model.PvpProfile
import com.example.model.PyramidasAcquisitionPolicy
import com.example.model.PyramidasDropSource
import com.example.model.RangerMasteryCatalog
import com.example.model.RangerSeason
import com.example.model.RangerStarAndPrestigeCatalog
import com.example.model.SavedCarrierConfiguration
import com.example.model.SavedFormationManager
import com.example.model.SavedFormationSlot
import com.example.model.SeasonPassTrackId
import com.example.model.SeasonalPodCatalog
import com.example.model.SecureRewardClaimEngine
import com.example.model.SignatureWeaponCatalog
import com.example.model.SpecialCampaignCatalog
import com.example.model.SpecialOpsCatalog
import com.example.model.SpecialOpsDifficulty
import com.example.model.SpecialOpsShopItemKind
import com.example.model.SpecialOpsWeaponCatalog
import com.example.model.StoryDifficulty
import com.example.model.StoryDifficultyEngine
import com.example.model.TacticalGridEngine
import com.example.model.TowerFloorRewards
import com.example.model.WeaponOverhaulCatalog
import com.example.model.CodexEnemyRecord
import com.example.model.CodexRewardSection
import com.example.model.CombatCodexEngine
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordComponentCatalog
import com.example.model.ZordDeploymentPolicy
import com.example.model.ZordMasteryCatalog
import com.example.model.ZordMaterialCatalog
import com.example.model.ZordMaterialId
import com.example.model.ZordStarAndPrestigeCatalog
import com.example.model.ZordTransformationCatalog
import com.example.model.ZordUpgradeKind
import com.google.firebase.Timestamp
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.max
import kotlin.math.min

@Serializable
internal data class OfflineProfileDto(
    val userId: String = OfflineGameRepository.OFFLINE_USER_ID,
    val callsign: String = "OfflineRanger",
    val level: Long = 1L,
    val xp: Long = 0L,
    val powerCoins: Long = 650L,
    val morphinCrystals: Long = 180L,
    val supplyKeys: Long = 4L,
    val upgradeCores: Long = 6L,
    val zordAlloys: Long = 5L,
    val zordMaterials: Map<String, Long> = emptyMap(),
    val pvpRating: Long = 1000L,
    val pvpWins: Long = 0L,
    val passXp: Long = 100L,
    val activeSeasonPassId: String = "general",
    val passXpByTrack: Map<String, Long> = emptyMap(),
    val claimedPassTiers: List<String> = emptyList(),
    val gridCreds: Long = 0L,
    val unlockedSuitIds: List<String> = emptyList(),
    val equippedSuits: Map<String, String> = emptyMap(),
    val completedPassActs: List<String> = emptyList(),
    val squadIds: List<String> = listOf("mmpr_red", "mmpr_green"),
    val squadFormation: Map<String, Int> = emptyMap(),
    val colorGems: Map<String, Long> = emptyMap(),
    val activeZordId: String = "zord_dino_megazord",
    val activeCombinedZordId: String = "",
    val multiZordIds: List<String> = emptyList(),
    val completedMissions: Long = 0L,
    val missionStars: Map<String, Long> = emptyMap(),
    val claimedChapterChests: List<String> = emptyList(),
    val dailyResetKey: String = "",
    val dailyProgress: Map<String, Long> = emptyMap(),
    val dailyCrystalTrialRuns: Map<String, Long> = emptyMap(),
    val claimedDailyMissionIds: List<String> = emptyList(),
    val equippedTitleId: String = "title_rookie",
    val equippedPlateId: String = "plate_command_steel",
    val equippedInsigniaId: String = "",
    val favoriteRangerId: String = "mmpr_red",
    val unlockedCosmeticIds: List<String> = emptyList(),
    val equippedZordCosmeticId: String = "",
    val equippedAbilityVfxId: String = "",
    val equippedRangerVfx: Map<String, String> = emptyMap(),
    val equippedZordAuras: Map<String, String> = emptyMap(),
    val towerProgress: Map<String, String> = emptyMap(),
    val claimedTowerMilestones: List<String> = emptyList(),
    val combatStats: Map<String, Long> = emptyMap(),
    val friendUids: List<String> = emptyList(),
    val leaderboardOptIn: Boolean = true,
    val totalBattlesWon: Long = 0L,
    val raidAttacksToday: Long = 0L,
    val activeFormationSlot: Long = 0L,
    val savedFormations: Map<String, String> = emptyMap(),
    val carrierConfigurations: Map<String, String> = emptyMap(),
    val expeditionGems: Long = 0L,
    val activeExpeditions: Map<String, String> = emptyMap(),
    val completedExpeditionCounts: Map<String, Long> = emptyMap(),
    val expeditionPassXp: Long = 0L,
    val claimedExpeditionPassLevels: List<String> = emptyList(),
    val expeditionStats: Map<String, Long> = emptyMap(),
    val missionSelectedDifficulties: Map<String, String> = emptyMap(),
    val missionDifficultyClears: List<String> = emptyList(),
    val codexDiscoveries: Map<String, String> = emptyMap(),
    val claimedCodexRewards: List<String> = emptyList(),
    val bossAdaptationMemory: Map<String, String> = emptyMap(),
    val specOpsCrystals: Long = 0L,
    val specOpsWeekKey: String = "",
    val specOpsWeeklyClears: Map<String, Long> = emptyMap(),
    val specOpsDifficultyClears: Map<String, Long> = emptyMap(),
    val specOpsChallengeProgress: Map<String, Long> = emptyMap(),
    val specOpsClaimedChallenges: List<String> = emptyList(),
    val specOpsShopPurchases: Map<String, Long> = emptyMap(),
    val activeMasterId: String = "",
    val committedMasterIds: List<String> = emptyList(),
    val completedMasterIds: List<String> = emptyList(),
    val masterLevels: Map<String, Long> = emptyMap(),
    val masterXp: Map<String, Long> = emptyMap(),
    val completedMasterChallengeIds: List<String> = emptyList(),
    val activeMasterFocusNodes: Map<String, String> = emptyMap(),
    val claimedMasterRewardIds: List<String> = emptyList(),
    val masterProgressionResetVersion: Long = 0L,
    val claimedBattlizerSelections: Map<String, String> = emptyMap(),
    val activityBestStars: Map<String, Long> = emptyMap(),
    val activityBestScores: Map<String, Long> = emptyMap(),
    val completedCampaignActs: List<String> = emptyList(),
    val claimedActCompletionRewards: List<String> = emptyList(),
    val claimedActMilestones: List<String> = emptyList(),
    val completedActChallenges: List<String> = emptyList(),
    val claimedActChallenges: List<String> = emptyList(),
    val claimedActMasteryRewards: List<String> = emptyList(),
    val claimedStarMilestones: List<String> = emptyList(),
    val expeditionBestStars: Map<String, Long> = emptyMap(),
    val expeditionBestScores: Map<String, Long> = emptyMap(),
    val expeditionLegacyGrades: Map<String, String> = emptyMap(),
    val gridDungeonCredits: Long = 0L,
    val unlockedMachineWeaponIds: List<String> = emptyList(),
    val equippedMachineWeapons: Map<String, String> = emptyMap(),
    val selectedMachineWeaponPassives: Map<String, String> = emptyMap(),
    val gridDungeonBossClears: Map<String, Long> = emptyMap(),
    val gridDungeonWeeklyMondoClearWeek: String = "",
    val gridDungeonChestsOpened: Long = 0L,
    val gridDungeonSupplyKeys: Map<String, Long> = emptyMap(),
    val gridDungeonSupplyChestsOpened: Map<String, Long> = emptyMap(),
    val gridDungeonShopPurchases: Map<String, Long> = emptyMap(),
    val gridDungeonExploredRooms: List<String> = emptyList(),
    val gridDungeonSolvedPuzzles: List<String> = emptyList(),
    val gridDungeonDiscoveredPuzzles: List<String> = emptyList(),
    val gridDungeonWeeklyItems: List<String> = emptyList(),
    val gridDungeonPermanentItems: List<String> = emptyList(),
    val gridDungeonDiscoveredSecrets: List<String> = emptyList(),
    val gridDungeonWeeklyClearedRooms: Map<String, String> = emptyMap(),
    val gridDungeonWeekKey: String = "",
    val gridDungeonJournalEntries: List<String> = emptyList(),
    val completedTutorialIds: List<String> = emptyList(),
    val visitedTutorialSections: List<String> = emptyList(),
    val settingsBrightness: Float = 1.0f,
    val settingsScreenShake: Boolean = true,
    val settingsMasterVolume: Float = 1.0f,
    val settingsMusicVolume: Float = 1.0f,
    val settingsSfxVolume: Float = 1.0f,
    val settingsMuted: Boolean = false,
    val settingsHaptics: Boolean = true,
    val settingsReducedFlashes: Boolean = false,
    val settingsNotifications: Boolean = true,
    val settingsFontSizeScale: Float = 1.0f,
    val settingsTextFontFamily: String = "arcade",
    val claimedRewardLedger: List<String> = emptyList(),
    val gridDungeonChallengeClears: Map<String, Long> = emptyMap(),
    val selectedChallengeWeaponPerks: Map<String, List<String>> = emptyMap(),
    val specOpsMissionWeaponAssignments: Map<String, String> = emptyMap(),
    val endlessArenaBestWave: Map<String, Long> = emptyMap(),
    val rewardIntegrityRepairedVersion: Long = 0L,
)

@Serializable
internal data class OfflineRangerDto(
    val rangerId: String,
    val unlocked: Boolean = false,
    val shards: Long = 0L,
    val level: Long = 1L,
    val stars: Long = 1L,
    val prestigeLevel: Long = 0L,
    val moveRanks: Map<String, Long> = emptyMap(),
    val weaponRank: Long = 1L,
    val equippedWeaponEnhancements: List<String> = emptyList(),
    val equippedAlternateWeaponId: String = "",
    val selectedMachinePassiveId: String = "",
)

@Serializable
internal data class OfflineZordDto(
    val zordId: String,
    val unlocked: Boolean = false,
    val shards: Long = 0L,
    val level: Long = 1L,
    val stars: Long = 1L,
    val prestigeLevel: Long = 0L,
    val reactorTier: Long = 1L,
    val chassisTier: Long = 1L,
    val passiveRanks: Map<String, Long> = emptyMap(),
    val componentLevels: Map<String, Long> = emptyMap(),
    val selectedFormId: String = "",
)

@Serializable
internal data class OfflinePvpLogDto(
    val id: String,
    val opponentName: String,
    val opponentRating: Long,
    val victory: Boolean,
    val ratingDelta: Long,
    val zordUsedId: String,
    val timestampSeconds: Long,
)

@Serializable
internal data class OfflineSaveSnapshot(
    val profile: OfflineProfileDto,
    val rangers: List<OfflineRangerDto>,
    val zords: List<OfflineZordDto>,
    val pvpLogs: List<OfflinePvpLogDto> = emptyList(),
)

/**
 * Full-featured local repository enabling complete offline and no-sign-in play.
 * Persists all single-player progression on-device without invoking Firebase Auth or Firestore.
 */
class OfflineGameRepository(
    private val storage: OfflineStorage,
    private val ioDispatcher: CoroutineDispatcher? =
        if (storage is DiskBackedOfflineStorage) Dispatchers.IO else null,
    private val legacyMigrationSourceProvider: (() -> KeyValueOfflineStorage)? = null,
) : GameDataRepository {

    constructor(context: Context) : this(
        storage = AtomicFileOfflineStorage(context.applicationContext),
        ioDispatcher = Dispatchers.IO,
        legacyMigrationSourceProvider = {
            SharedPreferencesOfflineStorage(context.applicationContext)
        },
    )

    override val isOfflineMode: Boolean = true

    private val mutex = Mutex()
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private suspend inline fun <R> runStorageIo(crossinline block: () -> R): R {
        val dispatcher = ioDispatcher
        return if (dispatcher != null) {
            withContext(dispatcher) { block() }
        } else {
            block()
        }
    }

    private val snapshotFlow = MutableStateFlow<OfflineSaveSnapshot?>(null)

    private val _saveRecoveryState =
        MutableStateFlow<OfflineSaveRecoveryState>(OfflineSaveRecoveryState.NoExistingSave)
    override val saveRecoveryState: StateFlow<OfflineSaveRecoveryState> = _saveRecoveryState.asStateFlow()

    private var pendingReconciliationRetry: Boolean = false

    fun currentSaveRecoveryState(): OfflineSaveRecoveryState = _saveRecoveryState.value
    fun hasPendingReconciliationRetry(): Boolean = pendingReconciliationRetry

    private val persistenceEngine = OfflineSavePersistenceEngine<OfflineSaveSnapshot>(
        storage = storage,
        encodeSnapshot = { snapshot -> json.encodeToString(snapshot) },
        decodeSnapshot = { payloadJson -> json.decodeFromString<OfflineSaveSnapshot>(payloadJson) },
        validateSnapshotSemantics = { snapshot ->
            snapshot.profile.userId.isNotBlank() &&
                snapshot.profile.level >= 1L
        },
    )

    private val legacyMigrator: OfflineSaveLegacyMigrator<OfflineSaveSnapshot>? =
        if (storage is AtomicFileOfflineStorage && legacyMigrationSourceProvider != null) {
            OfflineSaveLegacyMigrator(
                targetStorage = storage,
                legacyStorageProvider = legacyMigrationSourceProvider,
                decodeSnapshot = { payloadJson -> json.decodeFromString<OfflineSaveSnapshot>(payloadJson) },
                validateSnapshotSemantics = { snapshot ->
                    snapshot.profile.userId.isNotBlank() &&
                        snapshot.profile.level >= 1L
                },
            )
        } else {
            null
        }

    private val offlineHoloSimOpponents: List<PvpProfile> = listOf(
        PvpProfile(
            id = "holo_sim_tommy",
            userId = "holo_sim_tommy",
            callsign = "Holo-Sim: Tommy",
            level = 2L,
            pvpRating = 980L,
            pvpWins = 4L,
            squadIds = listOf("mmpr_red", "mmpr_green"),
            squadPower = 310L,
            activeZordId = "zord_dragonzord",
            activeZordPower = 380L,
            arenaOpen = true,
        ),
        PvpProfile(
            id = "holo_sim_cruger",
            userId = "holo_sim_cruger",
            callsign = "Holo-Sim: Cruger",
            level = 4L,
            pvpRating = 1120L,
            pvpWins = 9L,
            squadIds = listOf("spd_red", "spd_shadow"),
            squadPower = 410L,
            activeZordId = "zord_delta_squad",
            activeZordPower = 420L,
            arenaOpen = true,
        ),
        PvpProfile(
            id = "holo_sim_tj_astro",
            userId = "holo_sim_tj_astro",
            callsign = "Holo-Sim: Astro T.J.",
            level = 5L,
            pvpRating = 1240L,
            pvpWins = 14L,
            squadIds = listOf("in_space_blue", "ninja_red"),
            squadPower = 480L,
            activeZordId = "zord_thundersaurus",
            activeZordPower = 460L,
            arenaOpen = true,
        ),
        PvpProfile(
            id = "holo_sim_solaris",
            userId = "holo_sim_solaris",
            callsign = "Holo-Sim: Solaris",
            level = 7L,
            pvpRating = 1380L,
            pvpWins = 21L,
            squadIds = listOf("mystic_red", "mystic_gold"),
            squadPower = 560L,
            activeZordId = "zord_solaris_titan",
            activeZordPower = 520L,
            arenaOpen = true,
        ),
    )

    override fun observeProfile(userId: String): Flow<PlayerProfile?> =
        snapshotFlow.map { snap -> snap?.profile?.toDomain() }

    override fun observeOwnedRangers(userId: String): Flow<List<OwnedRanger>> =
        snapshotFlow.map { snap -> snap?.rangers?.map { it.toDomain() } ?: emptyList() }

    override fun observeOwnedZords(userId: String): Flow<List<OwnedZord>> =
        snapshotFlow.map { snap -> snap?.zords?.map { it.toDomain() } ?: emptyList() }

    override fun observePvpProfiles(): Flow<List<PvpProfile>> =
        flowOf(offlineHoloSimOpponents)

    override fun observePvpLogs(userId: String): Flow<List<PvpLog>> =
        snapshotFlow.map { snap -> snap?.pvpLogs?.map { it.toDomain() } ?: emptyList() }

    override fun observePublicClans(): Flow<List<Clan>> = flowOf(emptyList())
    override fun observeClan(clanId: String): Flow<Clan?> = flowOf(null)
    override fun observeClanMessages(clanId: String): Flow<List<ClanMessage>> = flowOf(emptyList())

    override fun observeLeaderboardEntries(): Flow<List<LeaderboardEntry>> =
        snapshotFlow.map { snap ->
            if (snap == null) emptyList()
            else {
                val p = snap.profile.toDomain()
                if (!p.leaderboardOptIn) emptyList()
                else listOf(LeaderboardValidator.buildPlayerEntry(p, snap.rangers.map { it.toDomain() }))
            }
        }

    override suspend fun ensurePlayerInitialized(): Result<Unit> = mutex.withLock {
        try {
            val loaded = loadOrCreateSnapshotLocked()
            snapshotFlow.value = loaded
            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun retryPendingReconciliation(): Result<Unit> = mutex.withLock {
        try {
            val current = snapshotFlow.value ?: return@withLock Result.success(Unit)
            if (!pendingReconciliationRetry) return@withLock Result.success(Unit)
            val reconciled = reconcileCatalogAdditions(current)
            if (reconciled == current) {
                pendingReconciliationRetry = false
                clearReconciliationWarningOnState()
                return@withLock Result.success(Unit)
            }
            val (synced, _) = persistSnapshotLocked(
                snapshot = reconciled,
                removeLegacyAfterVerified = false,
                updateStateOnSuccess = true,
            )
            snapshotFlow.value = synced
            pendingReconciliationRetry = false
            Result.success(Unit)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun attachReconciliationWarning(
        state: OfflineSaveRecoveryState,
        warning: String,
    ): OfflineSaveRecoveryState = when (state) {
        is OfflineSaveRecoveryState.LoadedValidCurrent -> state.copy(reconciliationWarning = warning)
        is OfflineSaveRecoveryState.RecoveredFromBackup -> state.copy(reconciliationWarning = warning)
        else -> state
    }

    private fun clearReconciliationWarningOnState() {
        _saveRecoveryState.value = when (val s = _saveRecoveryState.value) {
            is OfflineSaveRecoveryState.LoadedValidCurrent -> s.copy(reconciliationWarning = null)
            is OfflineSaveRecoveryState.RecoveredFromBackup -> s.copy(reconciliationWarning = null)
            else -> s
        }
    }

    private suspend fun loadOrCreateSnapshotLocked(): OfflineSaveSnapshot {
        val migrationOutcome = legacyMigrator?.let { migrator ->
            runStorageIo { migrator.migrateIfNeeded() }
        }
        when (migrationOutcome) {
            is OfflineSaveLegacyMigrator.Outcome.CorruptedLegacy -> {
                pendingReconciliationRetry = false
                _saveRecoveryState.value = migrationOutcome.state
                throw OfflineSaveCorruptionException(
                    recoveryState = migrationOutcome.state,
                    message = "Legacy offline save data is corrupted and has been preserved safely: ${migrationOutcome.state.reason}",
                )
            }
            is OfflineSaveLegacyMigrator.Outcome.UnsupportedLegacyVersion -> {
                pendingReconciliationRetry = false
                _saveRecoveryState.value = migrationOutcome.state
                throw OfflineSaveUnsupportedVersionException(
                    recoveryState = migrationOutcome.state,
                    message = "Legacy offline save format v${migrationOutcome.state.foundVersion} is newer than supported v${migrationOutcome.state.maxSupportedVersion}. Original save preserved untouched.",
                )
            }
            is OfflineSaveLegacyMigrator.Outcome.MissingMigratedFiles -> {
                pendingReconciliationRetry = false
                _saveRecoveryState.value = migrationOutcome.state
                throw OfflineSaveCorruptionException(
                    recoveryState = migrationOutcome.state,
                    message = migrationOutcome.state.reason,
                )
            }
            else -> Unit
        }
        val migratedThisLaunch = migrationOutcome is OfflineSaveLegacyMigrator.Outcome.Migrated

        val loadResult = runStorageIo { persistenceEngine.load() }
        return when (loadResult) {
            is OfflineSavePersistenceEngine.LoadResult.Loaded -> {
                val baseRecoveryState = if (migratedThisLaunch && loadResult.recoveryState is OfflineSaveRecoveryState.LoadedValidCurrent) {
                    loadResult.recoveryState.copy(migratedFromLegacy = true)
                } else {
                    loadResult.recoveryState
                }
                val reconciled = reconcileCatalogAdditions(loadResult.snapshot)
                if (reconciled != loadResult.snapshot) {
                    try {
                        val (synced, writeResult) = persistSnapshotLocked(
                            snapshot = reconciled,
                            removeLegacyAfterVerified = false,
                            updateStateOnSuccess = false,
                        )
                        pendingReconciliationRetry = false
                        val finalState = when (val rs = baseRecoveryState) {
                            is OfflineSaveRecoveryState.LoadedValidCurrent -> rs.copy(
                                slot = writeResult.slot,
                                generation = writeResult.generation,
                                metadataUpdateFailed = !writeResult.metadataUpdated,
                                legacyCleanupFailed = !writeResult.legacyCleanupSucceeded,
                                reconciliationWarning = null,
                            )
                            is OfflineSaveRecoveryState.RecoveredFromBackup -> rs.copy(
                                reconciliationWarning = null,
                            )
                            else -> rs
                        }
                        _saveRecoveryState.value = finalState
                        synced
                    } catch (e: OfflineSaveWriteException) {
                        // Non-destructive startup reconciliation: preserve and load the valid
                        // original snapshot without falsely marking unpersisted reconciliation
                        // changes as durable; safely retry reconciliation later.
                        pendingReconciliationRetry = true
                        val warning = "Your existing save loaded safely, but updating catalog/weekly data could not be saved yet (${e.recoveryState.reason})."
                        _saveRecoveryState.value = attachReconciliationWarning(baseRecoveryState, warning)
                        loadResult.snapshot
                    }
                } else {
                    pendingReconciliationRetry = false
                    _saveRecoveryState.value = baseRecoveryState
                    loadResult.snapshot
                }
            }
            is OfflineSavePersistenceEngine.LoadResult.LegacyMigrationNeeded -> {
                val reconciled = reconcileCatalogAdditions(loadResult.snapshot)
                val (synced, writeResult) = persistSnapshotLocked(
                    snapshot = reconciled,
                    removeLegacyAfterVerified = true,
                    updateStateOnSuccess = false,
                )
                pendingReconciliationRetry = false
                _saveRecoveryState.value = OfflineSaveRecoveryState.LoadedValidCurrent(
                    slot = writeResult.slot,
                    generation = writeResult.generation,
                    migratedFromLegacy = true,
                    olderSlotWasCorrupt = false,
                    metadataUpdateFailed = !writeResult.metadataUpdated,
                    legacyCleanupFailed = !writeResult.legacyCleanupSucceeded,
                )
                synced
            }
            is OfflineSavePersistenceEngine.LoadResult.NoExistingSave -> {
                val fresh = reconcileCatalogAdditions(createInitialSnapshot())
                val (synced, _) = persistSnapshotLocked(
                    snapshot = fresh,
                    removeLegacyAfterVerified = false,
                    updateStateOnSuccess = false,
                )
                pendingReconciliationRetry = false
                _saveRecoveryState.value = OfflineSaveRecoveryState.NoExistingSave
                synced
            }
            is OfflineSavePersistenceEngine.LoadResult.Corrupted -> {
                pendingReconciliationRetry = false
                _saveRecoveryState.value = loadResult.state
                throw OfflineSaveCorruptionException(
                    recoveryState = loadResult.state,
                    message = "Offline save data is corrupted and has been quarantined to prevent data loss: ${loadResult.state.reason}",
                )
            }
            is OfflineSavePersistenceEngine.LoadResult.UnsupportedVersion -> {
                pendingReconciliationRetry = false
                _saveRecoveryState.value = loadResult.state
                throw OfflineSaveUnsupportedVersionException(
                    recoveryState = loadResult.state,
                    message = "Offline save format v${loadResult.state.foundVersion} is newer than supported v${loadResult.state.maxSupportedVersion}. Original save preserved untouched.",
                )
            }
        }
    }

    private fun createInitialSnapshot(): OfflineSaveSnapshot {
        val excludedStarterIds = SpecialCampaignCatalog.eventRangerIds + LootPodEligibilityPolicy.excludedEventRangerIds
        val starterRangers = GameCatalog.rangers
            .filter { it.id !in excludedStarterIds }
            .shuffled()
            .take(2)
        val starterIds = starterRangers.map { it.id }
        val starterZord = GameCatalog.zords.first()

        val profile = OfflineProfileDto(
            userId = OFFLINE_USER_ID,
            callsign = "OfflineRanger",
            zordMaterials = ZordMaterialCatalog.starterZordMaterials(),
            activeSeasonPassId = SeasonPassTrackId.GENERAL.id,
            passXpByTrack = mapOf(SeasonPassTrackId.GENERAL.id to 100L),
            squadIds = starterIds,
            squadFormation = TacticalGridEngine.normalizeFormation(starterIds, emptyMap()),
            colorGems = MoveProgressionCatalog.starterColorGems(),
            activeZordId = starterZord.id,
            dailyResetKey = DailyMissionCatalog.currentUtcDateKey(),
            favoriteRangerId = starterIds.firstOrNull() ?: "mmpr_red",
            towerProgress = BattleTowerCatalog.initialProgressMap(),
            masterProgressionResetVersion = com.example.model.TerraVentureCatalog.MASTER_OVERHAUL_RESET_VERSION,
            gridDungeonWeekKey = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
        )
        val rangers = GameCatalog.rangers.map { ranger ->
            val unlocked = ranger.id in starterIds
            OfflineRangerDto(
                rangerId = ranger.id,
                unlocked = unlocked,
                shards = if (unlocked || ranger.id in excludedStarterIds) 0L else 5L,
            )
        }
        val zords = GameCatalog.zords.map { zord ->
            val unlocked = zord.id == starterZord.id
            val isEventZord = !LootPodEligibilityPolicy.isZordShardEligibleForLootPods(zord.id)
            OfflineZordDto(
                zordId = zord.id,
                unlocked = unlocked,
                shards = if (unlocked || isEventZord) 0L else 5L,
            )
        }
        return OfflineSaveSnapshot(profile = profile, rangers = rangers, zords = zords)
    }

    private fun reconcileCatalogAdditions(existing: OfflineSaveSnapshot): OfflineSaveSnapshot {
        val existingRangerIds = existing.rangers.map { it.rangerId }.toSet()
        val excludedShardIds = SpecialCampaignCatalog.eventRangerIds + LootPodEligibilityPolicy.excludedEventRangerIds
        val missingRangers = GameCatalog.rangers
            .filter { it.id !in existingRangerIds }
            .map { ranger ->
                OfflineRangerDto(
                    rangerId = ranger.id,
                    unlocked = false,
                    shards = if (ranger.id in excludedShardIds) 0L else 5L,
                )
            }
        val existingZordIds = existing.zords.map { it.zordId }.toSet()
        val missingZords = GameCatalog.zords
            .filter { it.id !in existingZordIds }
            .map { zord ->
                val isEventZord = !LootPodEligibilityPolicy.isZordShardEligibleForLootPods(zord.id)
                OfflineZordDto(
                    zordId = zord.id,
                    unlocked = false,
                    shards = if (isEventZord) 0L else 5L,
                )
            }
        val needsMasterOverhaulReset =
            existing.profile.masterProgressionResetVersion < com.example.model.TerraVentureCatalog.MASTER_OVERHAUL_RESET_VERSION
        val updatedProfile = if (needsMasterOverhaulReset) {
            val activeMaster = com.example.model.MasterId.fromIdOrNull(existing.profile.activeMasterId)
            val preservedActiveId = activeMaster?.id ?: ""
            val masteredIds = com.example.model.MasteredWeaponCatalog.allWeapons.map { it.id }.toSet()
            existing.profile.copy(
                activeMasterId = preservedActiveId,
                committedMasterIds = if (preservedActiveId.isNotBlank()) listOf(preservedActiveId) else emptyList(),
                completedMasterIds = emptyList(),
                masterLevels = if (preservedActiveId.isNotBlank()) mapOf(preservedActiveId to 1L) else emptyMap(),
                masterXp = if (preservedActiveId.isNotBlank()) mapOf(preservedActiveId to 0L) else emptyMap(),
                completedMasterChallengeIds = emptyList(),
                activeMasterFocusNodes = emptyMap(),
                claimedMasterRewardIds = emptyList(),
                unlockedMachineWeaponIds = existing.profile.unlockedMachineWeaponIds.filterNot { it in masteredIds },
                equippedMachineWeapons = existing.profile.equippedMachineWeapons.filterValues { it !in masteredIds },
                masterProgressionResetVersion = com.example.model.TerraVentureCatalog.MASTER_OVERHAUL_RESET_VERSION,
            )
        } else {
            existing.profile
        }
        val gridResetProfile = applyWeeklyGridDungeonResetIfNeeded(updatedProfile)
        val needsGridReset = gridResetProfile != updatedProfile
        val integrityProfile = applyIntegrityRepairIfNeeded(gridResetProfile)
        val needsIntegrityRepair = integrityProfile != gridResetProfile
        if (missingRangers.isEmpty() && missingZords.isEmpty() && !needsMasterOverhaulReset && !needsGridReset && !needsIntegrityRepair) return existing
        return existing.copy(
            profile = integrityProfile,
            rangers = existing.rangers + missingRangers,
            zords = existing.zords + missingZords,
        )
    }

    private fun applyIntegrityRepairIfNeeded(
        dto: OfflineProfileDto,
        nowMs: Long = System.currentTimeMillis(),
    ): OfflineProfileDto {
        val domain = dto.toDomain()
        val repaired = com.example.model.SecureRewardClaimEngine.repairProfileIntegrity(domain, nowMs)
        val needsRepair =
            dto.rewardIntegrityRepairedVersion < com.example.model.SecureRewardClaimEngine.CURRENT_INTEGRITY_VERSION ||
            repaired.expeditionPassXp != dto.expeditionPassXp ||
            repaired.claimedExpeditionPassLevels != dto.claimedExpeditionPassLevels ||
            repaired.claimedRewardLedger != dto.claimedRewardLedger ||
            repaired.activeExpeditions != dto.activeExpeditions ||
            repaired.expeditionStats != dto.expeditionStats ||
            repaired.specOpsMissionWeaponAssignments != dto.specOpsMissionWeaponAssignments ||
            repaired.multiZordIds != dto.multiZordIds
        if (!needsRepair) return dto
        return dto.copy(
            powerCoins = repaired.powerCoins,
            morphinCrystals = repaired.morphinCrystals,
            supplyKeys = repaired.supplyKeys,
            upgradeCores = repaired.upgradeCores,
            zordAlloys = repaired.zordAlloys,
            gridCreds = repaired.gridCreds,
            expeditionGems = repaired.expeditionGems,
            specOpsCrystals = repaired.specOpsCrystals,
            gridDungeonCredits = repaired.gridDungeonCredits,
            passXp = repaired.passXp,
            multiZordIds = repaired.multiZordIds,
            activeExpeditions = repaired.activeExpeditions,
            expeditionPassXp = repaired.expeditionPassXp,
            claimedExpeditionPassLevels = repaired.claimedExpeditionPassLevels,
            expeditionStats = repaired.expeditionStats,
            claimedRewardLedger = repaired.claimedRewardLedger,
            specOpsMissionWeaponAssignments = repaired.specOpsMissionWeaponAssignments,
            rewardIntegrityRepairedVersion = repaired.rewardIntegrityRepairedVersion,
        )
    }

    private fun OfflineProfileDto.applyGridDungeonDomainUpdate(updated: PlayerProfile): OfflineProfileDto = copy(
        gridDungeonCredits = updated.gridDungeonCredits,
        supplyKeys = updated.supplyKeys,
        powerCoins = updated.powerCoins,
        morphinCrystals = updated.morphinCrystals,
        unlockedMachineWeaponIds = updated.unlockedMachineWeaponIds,
        gridDungeonBossClears = updated.gridDungeonBossClears,
        gridDungeonWeeklyMondoClearWeek = updated.gridDungeonWeeklyMondoClearWeek,
        gridDungeonChestsOpened = updated.gridDungeonChestsOpened,
        gridDungeonSupplyKeys = updated.gridDungeonSupplyKeys,
        gridDungeonSupplyChestsOpened = updated.gridDungeonSupplyChestsOpened,
        gridDungeonShopPurchases = updated.gridDungeonShopPurchases,
        gridDungeonExploredRooms = updated.gridDungeonExploredRooms,
        gridDungeonSolvedPuzzles = updated.gridDungeonSolvedPuzzles,
        gridDungeonDiscoveredPuzzles = updated.gridDungeonDiscoveredPuzzles,
        gridDungeonWeeklyItems = updated.gridDungeonWeeklyItems,
        gridDungeonPermanentItems = updated.gridDungeonPermanentItems,
        gridDungeonDiscoveredSecrets = updated.gridDungeonDiscoveredSecrets,
        gridDungeonWeeklyClearedRooms = updated.gridDungeonWeeklyClearedRooms,
        gridDungeonWeekKey = updated.gridDungeonWeekKey,
        gridDungeonJournalEntries = updated.gridDungeonJournalEntries,
        gridDungeonChallengeClears = updated.gridDungeonChallengeClears,
        unlockedCosmeticIds = updated.unlockedCosmeticIds,
        zordMaterials = updated.zordMaterials,
        claimedRewardLedger = updated.claimedRewardLedger,
    )

    private fun applyWeeklyGridDungeonResetIfNeeded(
        dto: OfflineProfileDto,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): OfflineProfileDto {
        if (dto.gridDungeonWeekKey == weekKey) return dto
        val updated = com.example.model.GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(
            profile = dto.toDomain(),
            weekKey = weekKey,
        )
        return dto.applyGridDungeonDomainUpdate(updated)
    }

    private suspend fun persistSnapshotLocked(
        snapshot: OfflineSaveSnapshot,
        removeLegacyAfterVerified: Boolean = false,
        updateStateOnSuccess: Boolean = true,
    ): Pair<OfflineSaveSnapshot, OfflineSavePersistenceEngine.WriteResult> {
        val unlockedZordsCount = snapshot.zords.count { it.unlocked }.toLong()
        val recordedUnlocked = snapshot.profile.combatStats["zords_unlocked"] ?: 0L
        val synced = if (unlockedZordsCount > recordedUnlocked) {
            snapshot.copy(
                profile = snapshot.profile.copy(
                    combatStats = snapshot.profile.combatStats + ("zords_unlocked" to unlockedZordsCount),
                ),
            )
        } else {
            snapshot
        }
        val writeResult = try {
            runStorageIo {
                persistenceEngine.write(
                    snapshot = synced,
                    removeLegacyAfterVerified = removeLegacyAfterVerified,
                )
            }
        } catch (e: OfflineSaveWriteException) {
            _saveRecoveryState.value = e.recoveryState
            throw e
        }
        if (updateStateOnSuccess) {
            _saveRecoveryState.value = OfflineSaveRecoveryState.LoadedValidCurrent(
                slot = writeResult.slot,
                generation = writeResult.generation,
                migratedFromLegacy = false,
                olderSlotWasCorrupt = false,
                metadataUpdateFailed = !writeResult.metadataUpdated,
                legacyCleanupFailed = !writeResult.legacyCleanupSucceeded,
            )
        }
        return synced to writeResult
    }

    private fun battleClaimIdOrNull(battleInstanceId: String?): String? =
        battleInstanceId?.trim()?.takeIf { it.isNotEmpty() }?.let { SecureRewardClaimEngine.battleRewardClaimId(it) }

    private suspend fun <T> mutateSnapshot(block: (OfflineSaveSnapshot) -> Pair<OfflineSaveSnapshot, T>): Result<T> =
        mutex.withLock {
            try {
                val loaded = snapshotFlow.value ?: loadOrCreateSnapshotLocked()
                val base = if (pendingReconciliationRetry) reconcileCatalogAdditions(loaded) else loaded
                val (updated, result) = block(base)
                if (updated != loaded) {
                    val (synced, _) = persistSnapshotLocked(updated)
                    snapshotFlow.value = synced
                    pendingReconciliationRetry = false
                } else if (snapshotFlow.value == null) {
                    snapshotFlow.value = loaded
                }
                Result.success(result)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun applyDailyIncrements(
        profile: OfflineProfileDto,
        increments: Map<DailyMissionCategory, Long>,
        todayKey: String = DailyMissionCatalog.currentUtcDateKey(),
    ): OfflineProfileDto {
        val baseProgress = if (profile.dailyResetKey == todayKey) {
            profile.dailyProgress.toMutableMap()
        } else {
            mutableMapOf()
        }
        increments.forEach { (category, delta) ->
            if (delta > 0L) {
                baseProgress[category.progressKey] = (baseProgress[category.progressKey] ?: 0L) + delta
                if (category == DailyMissionCategory.CAMPAIGN_WIN) {
                    baseProgress["battles_won"] = (baseProgress["battles_won"] ?: 0L) + delta
                }
            }
        }
        val claimedIds = if (profile.dailyResetKey == todayKey) profile.claimedDailyMissionIds else emptyList()
        val trialRuns = if (profile.dailyResetKey == todayKey) profile.dailyCrystalTrialRuns else emptyMap()
        return profile.copy(
            dailyResetKey = todayKey,
            dailyProgress = baseProgress,
            dailyCrystalTrialRuns = trialRuns,
            claimedDailyMissionIds = claimedIds,
        )
    }

    private fun applyActivePassXp(profile: OfflineProfileDto, delta: Long): OfflineProfileDto {
        val domain = profile.toDomain()
        val active = BattlePassCatalog.activeTrack(domain)
        val nextMap = profile.passXpByTrack.toMutableMap()
        if (!nextMap.containsKey(SeasonPassTrackId.GENERAL.id)) {
            nextMap[SeasonPassTrackId.GENERAL.id] = profile.passXp.coerceAtLeast(0L)
        }
        val nextXp = (BattlePassCatalog.xpForTrack(domain, active) + delta).coerceAtLeast(0L)
        nextMap[active.id] = nextXp
        return profile.copy(
            passXpByTrack = nextMap,
            passXp = if (active == SeasonPassTrackId.GENERAL) nextXp else (nextMap[SeasonPassTrackId.GENERAL.id] ?: profile.passXp),
        )
    }

    override suspend fun syncPvpProfile(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
    ): Result<Unit> = Result.success(Unit)

    override suspend fun updateSquadAndZord(squadIds: List<String>, activeZordId: String): Result<Unit> {
        val cleanSquad = squadIds.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
        if (cleanSquad.isEmpty()) return Result.failure(IllegalArgumentException("Squad must have at least 1 Ranger"))
        return mutateSnapshot { snap ->
            val domainZords = snap.zords.map { it.toDomain() }
            val combo = ZordCombinationCatalog.getCombination(activeZordId)
            if (combo != null && !ZordCombinationCatalog.isCombinationEligible(combo, domainZords)) {
                throw IllegalStateException("All compatible Zords must reach Rank ${combo.requiredRank} to unlock ${combo.name}!")
            }
            if (!AuricConquerorRules.isAvailableForFormation(activeZordId, cleanSquad) &&
                activeZordId != snap.profile.activeZordId
            ) {
                throw IllegalStateException(
                    AuricConquerorRules.unavailabilityReason(activeZordId, cleanSquad)
                        ?: "Requires Auric the Conqueror in your active Ranger formation.",
                )
            }
            val safeZordId = AuricConquerorRules.sanitizeActiveZordForFormation(activeZordId, cleanSquad, domainZords)
            val normalizedFormation = TacticalGridEngine.normalizeFormation(cleanSquad, snap.profile.squadFormation)
            snap.copy(
                profile = snap.profile.copy(
                    squadIds = cleanSquad,
                    squadFormation = normalizedFormation,
                    activeZordId = safeZordId,
                    activeCombinedZordId = if (combo != null) "" else snap.profile.activeCombinedZordId,
                ),
            ) to Unit
        }
    }

    override suspend fun updateSquadFormation(
        squadIds: List<String>,
        formation: Map<String, Int>,
        activeZordId: String,
    ): Result<Unit> {
        val cleanSquad = squadIds.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
        if (cleanSquad.isEmpty()) return Result.failure(IllegalArgumentException("Squad must have at least 1 Ranger"))
        val normalizedFormation = TacticalGridEngine.normalizeFormation(cleanSquad, formation)
        return mutateSnapshot { snap ->
            val safeZordId = AuricConquerorRules.sanitizeActiveZordForFormation(
                requestedZordId = activeZordId,
                activeSquadIds = cleanSquad,
                ownedZords = snap.zords.map { it.toDomain() },
            )
            snap.copy(
                profile = snap.profile.copy(
                    squadIds = cleanSquad,
                    squadFormation = normalizedFormation,
                    activeZordId = safeZordId,
                ),
            ) to Unit
        }
    }

    override suspend fun updateMultiZordLoadout(multiZordIds: List<String>): Result<Unit> {
        val cleaned = multiZordIds.filter { it.isNotBlank() }.distinct().take(ZordDeploymentPolicy.MAX_MULTI_ZORD_SLOTS)
        return mutateSnapshot { snap ->
            val domainRangers = snap.rangers.map { it.toDomain() }
            val domainZords = snap.zords.map { it.toDomain() }
            val validOwnedIds = cleaned.filter { zId ->
                val isBaseUnlocked = domainZords.find { it.zordId == zId }?.unlocked == true
                val combo = ZordCombinationCatalog.getCombination(zId)
                val isComboUnlocked = combo != null && ZordCombinationCatalog.isCombinationEligible(combo, domainZords)
                isBaseUnlocked || isComboUnlocked
            }
            val p = snap.profile
            val domainProfile = p.toDomain()
            val activeSlot = p.activeFormationSlot.toInt().coerceIn(0, SavedFormationManager.MAX_FORMATIONS - 1)
            var baseMap = p.savedFormations
            if (activeSlot != 0 && "0" !in baseMap) {
                val slot0 = SavedFormationManager.buildFromActiveProfile(domainProfile, domainRangers, domainZords, slotIndex = 0)
                baseMap = SavedFormationManager.upsertSlot(baseMap, slot0)
            }
            val existingSlot = baseMap[activeSlot.toString()]?.let { SavedFormationManager.decode(it) }
                ?: SavedFormationManager.buildFromActiveProfile(domainProfile, domainRangers, domainZords, slotIndex = activeSlot)
            val firstSelected = validOwnedIds.firstOrNull()
            val nextPrimary = when {
                firstSelected == null -> p.activeZordId
                firstSelected.startsWith("combo_") -> existingSlot.activeZordId.ifBlank { p.activeZordId }
                else -> firstSelected
            }
            val nextCombined = when {
                firstSelected?.startsWith("combo_") == true -> firstSelected
                firstSelected != null -> ""
                else -> p.activeCombinedZordId
            }
            val updatedSlot = SavedFormationManager.recomputeSlotTelemetry(
                existingSlot.copy(
                    slotIndex = activeSlot,
                    activeZordId = nextPrimary,
                    activeCombinedZordId = nextCombined,
                    multiZordIds = validOwnedIds.ifEmpty { listOf(nextPrimary) },
                ),
                domainRangers,
                domainZords,
            )
            val nextSavedMap = SavedFormationManager.upsertSlot(baseMap, updatedSlot)
            snap.copy(
                profile = p.copy(
                    multiZordIds = updatedSlot.multiZordIds,
                    activeZordId = updatedSlot.activeZordId,
                    activeCombinedZordId = updatedSlot.activeCombinedZordId,
                    savedFormations = nextSavedMap,
                ),
            ) to Unit
        }
    }

    override suspend fun saveCarrierConfiguration(config: SavedCarrierConfiguration): Result<Unit> = mutateSnapshot { snap ->
        val nextConfigs = CarrierZordCatalog.upsertConfiguration(snap.profile.carrierConfigurations, config)
        snap.copy(profile = snap.profile.copy(carrierConfigurations = nextConfigs)) to Unit
    }

    override suspend fun recordBattleRewards(
        profile: PlayerProfile,
        coinsDelta: Int,
        crystalsDelta: Int,
        keysDelta: Int,
        passXpDelta: Int,
        alloysDelta: Int,
        coresDelta: Int,
        playerXpDelta: Int,
        shardTargetId: String?,
        shardAmount: Int,
        isZordShard: Boolean,
        isMissionVictory: Boolean,
        isBattleVictory: Boolean,
        missionId: String?,
        starsEarned: Int,
        gemColor: GemColor?,
        gemTier: GemTier?,
        gemAmount: Int,
        bonusLowerTierGemAmount: Int,
        storyDifficulty: StoryDifficulty,
        gridCredsDelta: Int,
        materialXDelta: Int,
        materialYDelta: Int,
        materialZDelta: Int,
        performanceScore: Int,
        protectedAllyHpPct: Float?,
        usedModeChange: Boolean,
        secondaryShardTargetId: String?,
        secondaryShardAmount: Int,
        secondaryIsZordShard: Boolean,
        battleInstanceId: String?,
    ): Result<String?> = recordBattleRewardsInternal(
        coinsDelta = coinsDelta,
        crystalsDelta = crystalsDelta,
        keysDelta = keysDelta,
        passXpDelta = passXpDelta,
        alloysDelta = alloysDelta,
        coresDelta = coresDelta,
        playerXpDelta = playerXpDelta,
        shardTargetId = shardTargetId,
        shardAmount = shardAmount,
        isZordShard = isZordShard,
        isMissionVictory = isMissionVictory,
        isBattleVictory = isBattleVictory,
        missionId = missionId,
        starsEarned = starsEarned,
        gemColor = gemColor,
        gemTier = gemTier,
        gemAmount = gemAmount,
        bonusLowerTierGemAmount = bonusLowerTierGemAmount,
        storyDifficulty = storyDifficulty,
        gridCredsDelta = gridCredsDelta,
        materialXDelta = materialXDelta,
        materialYDelta = materialYDelta,
        materialZDelta = materialZDelta,
        performanceScore = performanceScore,
        protectedAllyHpPct = protectedAllyHpPct,
        usedModeChange = usedModeChange,
        secondaryShardTargetId = secondaryShardTargetId,
        secondaryShardAmount = secondaryShardAmount,
        secondaryIsZordShard = secondaryIsZordShard,
        battleInstanceId = battleInstanceId,
    ).map { it.first }

    private suspend fun recordBattleRewardsInternal(
        coinsDelta: Int,
        crystalsDelta: Int,
        keysDelta: Int,
        passXpDelta: Int,
        alloysDelta: Int,
        coresDelta: Int,
        playerXpDelta: Int,
        shardTargetId: String?,
        shardAmount: Int,
        isZordShard: Boolean,
        isMissionVictory: Boolean,
        isBattleVictory: Boolean,
        missionId: String?,
        starsEarned: Int,
        gemColor: GemColor?,
        gemTier: GemTier?,
        gemAmount: Int,
        bonusLowerTierGemAmount: Int,
        storyDifficulty: StoryDifficulty,
        gridCredsDelta: Int,
        materialXDelta: Int,
        materialYDelta: Int,
        materialZDelta: Int,
        performanceScore: Int,
        protectedAllyHpPct: Float?,
        usedModeChange: Boolean,
        secondaryShardTargetId: String?,
        secondaryShardAmount: Int,
        secondaryIsZordShard: Boolean,
        battleInstanceId: String?,
    ): Result<Pair<String?, Boolean>> = mutateSnapshot { snap ->
        val p = snap.profile
        val battleClaimId = battleClaimIdOrNull(battleInstanceId)
        if (battleClaimId != null && battleClaimId in p.claimedRewardLedger) {
            return@mutateSnapshot snap to (null to true)
        }
        val todayKey = DailyMissionCatalog.currentUtcDateKey()
        val domainBefore = p.toDomain()
        val postEventFarm = if (!missionId.isNullOrBlank()) MaterialFarmingCatalog.findPostEventFarm(missionId) else null
        val postEventUnlocked = postEventFarm == null || MaterialFarmingCatalog.isPostEventFarmUnlocked(postEventFarm, p.missionStars)
        val zordShardFarmEvent = if (!missionId.isNullOrBlank()) SpecialCampaignCatalog.findZordEventByShardFarmMissionId(missionId) else null
        val zordShardFarmUnlocked = zordShardFarmEvent == null || SpecialCampaignCatalog.isZordEventFinalBossCleared(zordShardFarmEvent, p.missionStars)
        if (zordShardFarmEvent != null && !zordShardFarmUnlocked) {
            throw OfflineBattleRewardDomainRejectedException("Clear ${zordShardFarmEvent.title} Final Stage to unlock repeatable ${zordShardFarmEvent.featuredZordName} shard farming!")
        }
        val isDailyFarm = !missionId.isNullOrBlank() && MaterialFarmingCatalog.isDailyLimitedFarmingMission(missionId)
        val dailyFarmAllowed = (!isDailyFarm || MaterialFarmingCatalog.canRunToday(domainBefore, missionId, todayKey)) && postEventUnlocked && zordShardFarmUnlocked

        val effCoins = if (dailyFarmAllowed) coinsDelta else 0
        val effCrystals = if (dailyFarmAllowed) crystalsDelta else 0
        val effKeys = if (dailyFarmAllowed) keysDelta else 0
        val effPassXp = if (dailyFarmAllowed) passXpDelta else 0
        val effAlloys = if (dailyFarmAllowed) alloysDelta else 0
        val effCores = if (dailyFarmAllowed) coresDelta else 0
        val effPlayerXp = if (dailyFarmAllowed) playerXpDelta else 0
        val effShards = if (dailyFarmAllowed) shardAmount else 0
        val effSecondaryShards = if (dailyFarmAllowed) secondaryShardAmount else 0
        val effGridCreds = if (dailyFarmAllowed) gridCredsDelta else 0
        val effMatX = if (dailyFarmAllowed) materialXDelta else 0
        val effMatY = if (dailyFarmAllowed) materialYDelta else 0
        val effMatZ = if (dailyFarmAllowed) materialZDelta else 0

        val newXp = p.xp + effPlayerXp
        val levelGain = newXp / 200L
        val updatedLevel = min(200L, p.level + levelGain)
        val remainingXp = newXp % 200L

        var bonusCoins = 0
        var bonusCrystals = 0
        var bonusCores = 0
        var bonusKeys = 0
        var masteryMessage: String? = null
        var bonusShards = 0
        var updatedMissionStars = p.missionStars
        var updatedDifficultyClears = p.missionDifficultyClears
        var updatedActivityBestStars = p.activityBestStars
        var updatedActivityBestScores = p.activityBestScores
        var updatedClaimedStarMilestones = p.claimedStarMilestones
        var updatedCompletedActs = p.completedCampaignActs
        var updatedClaimedActRewards = p.claimedActCompletionRewards
        var updatedCompletedActChallenges = p.completedActChallenges
        var actUnlockRangerId: String? = null
        var actUnlockZordId: String? = null

        if (isBattleVictory && !missionId.isNullOrBlank() && starsEarned > 0 && !isDailyFarm) {
            val isEarthPrimeMission = EarthPrimeCampaignCatalog.isActMissionId(missionId)
            val maxMissionStars = CampaignCatalog.maxStarsForMission(missionId)
            val clampedLegacyStars = starsEarned.coerceIn(1, maxMissionStars).toLong()
            val prevStars = p.missionStars[missionId] ?: 0L
            val bestStars = max(prevStars, clampedLegacyStars)
            updatedMissionStars = p.missionStars + (missionId to bestStars)

            // Five-Star Performance Rating System (never lowers previous best stars or score)
            val fiveStarValue = starsEarned.coerceIn(1, PerformanceRatingConfig.MAX_STARS).toLong()
            val recordKey = PerformanceRatingConfig.storyRecordKey(missionId, storyDifficulty)
            val prevBestFiveStars = p.activityBestStars[recordKey] ?: 0L
            val nextBestFiveStars = max(prevBestFiveStars, fiveStarValue)
            updatedActivityBestStars = p.activityBestStars + (recordKey to nextBestFiveStars)

            if (performanceScore > 0) {
                val prevBestScore = p.activityBestScores[recordKey] ?: 0L
                val nextBestScore = max(prevBestScore, performanceScore.coerceIn(0, PerformanceRatingConfig.MAX_SCORE).toLong())
                updatedActivityBestScores = p.activityBestScores + (recordKey to nextBestScore)
            }

            if (isEarthPrimeMission) {
                val nextMilestones = updatedClaimedStarMilestones.toMutableList()
                PerformanceRatingConfig.missionStarMilestones.forEach { ms ->
                    val msKey = PerformanceRatingConfig.starMilestoneClaimKey(missionId, storyDifficulty, ms.milestoneStars)
                    if (nextBestFiveStars >= ms.milestoneStars.toLong() && msKey !in nextMilestones) {
                        nextMilestones += msKey
                        bonusCoins += ms.powerCoins
                        bonusCrystals += ms.morphinCrystals
                        bonusCores += ms.upgradeCores
                    }
                }
                updatedClaimedStarMilestones = nextMilestones.distinct()

                if (missionId == EarthPrimeCampaignCatalog.ACT_1_M6 && (protectedAllyHpPct ?: 0f) >= 0.75f) {
                    updatedCompletedActChallenges = (updatedCompletedActChallenges + EarthPrimeCampaignCatalog.CHALLENGE_ACT1_PROTECT_PERFECT).distinct()
                }
                val actForChallenges = EarthPrimeCampaignCatalog.missionById(missionId)?.let {
                    EarthPrimeCampaignCatalog.actById(it.actId)
                }
                if (actForChallenges != null) {
                    val simulatedProfile = p.copy(
                        missionStars = updatedMissionStars,
                        activityBestStars = updatedActivityBestStars,
                        completedActChallenges = updatedCompletedActChallenges,
                    ).toDomain()
                    val newlyDone = actForChallenges.challenges
                        .filter { it.isCompleted(simulatedProfile) }
                        .map { it.id }
                    if (newlyDone.isNotEmpty()) {
                        updatedCompletedActChallenges = (updatedCompletedActChallenges + newlyDone).distinct()
                    }
                }
            } else if (bestStars >= 3L && prevStars < 3L) {
                val campaignMission = CampaignCatalog.findMissionById(missionId)
                if (campaignMission != null) {
                    bonusCoins += campaignMission.firstThreeStarCoins
                    bonusCrystals += campaignMission.firstThreeStarCrystals
                    bonusShards += campaignMission.firstThreeStarShards
                    masteryMessage = "3★ Mastery Bonus! +$bonusCoins Coins, +$bonusCrystals Crystals & +$bonusShards Shards!"
                }
            }

            val clearKey = StoryDifficultyEngine.clearKey(missionId, storyDifficulty)
            if (clearKey !in updatedDifficultyClears) {
                updatedDifficultyClears = (updatedDifficultyClears + clearKey).distinct()
                if (storyDifficulty != StoryDifficulty.NORMAL) {
                    val campMission = CampaignCatalog.findMissionById(missionId)?.toMissionDef()
                        ?: GameCatalog.missions.firstOrNull { it.id == missionId }
                        ?: EarthPrimeCampaignCatalog.missionById(missionId)?.toMissionDef()
                    if (campMission != null) {
                        val preview = StoryDifficultyEngine.previewRewards(
                            baseMission = campMission,
                            difficulty = storyDifficulty,
                            alreadyClearedDifficulty = false,
                        )
                        bonusCoins += preview.firstClearBonusCoins
                        bonusCrystals += preview.firstClearBonusCrystals
                        bonusCores += preview.firstClearBonusCores
                        val diffMsg = "${storyDifficulty.label} First Clear! +${preview.firstClearBonusCoins} Coins, +${preview.firstClearBonusCrystals} Crystals & +${preview.firstClearBonusCores} Cores!"
                        masteryMessage = if (masteryMessage.isNullOrBlank()) diffMsg else "$masteryMessage • $diffMsg"
                    }
                }
            }

            // Earth Prime Act Completion: Permanent Ranger / Megazord Unlock + Unrestricted Replay + Permanent Post-Act Mode
            val actMission = EarthPrimeCampaignCatalog.missionById(missionId)
            if (actMission != null && actMission.isActFinale) {
                val actDef = EarthPrimeCampaignCatalog.actById(actMission.actId)
                if (actDef != null) {
                    val alreadyCompletedAct = actDef.id in updatedCompletedActs
                    updatedCompletedActs = (updatedCompletedActs + actDef.id).distinct()
                    if (!alreadyCompletedAct && actDef.id !in updatedClaimedActRewards) {
                        updatedClaimedActRewards = (updatedClaimedActRewards + actDef.id).distinct()
                        val pkg = actDef.completionPackage
                        bonusCoins += pkg.powerCoins
                        bonusCrystals += pkg.morphinCrystals
                        bonusKeys += pkg.supplyKeys
                        bonusCores += pkg.upgradeCores
                        actUnlockRangerId = pkg.permanentRangerId.takeIf { it.isNotBlank() }
                        actUnlockZordId = pkg.permanentZordId?.takeIf { it.isNotBlank() }
                        val unlockLabel = when {
                            !pkg.permanentZordId.isNullOrBlank() -> GameCatalog.getZord(pkg.permanentZordId)?.name ?: "Featured Megazord"
                            pkg.permanentRangerId.isNotBlank() -> GameCatalog.getRanger(pkg.permanentRangerId)?.name ?: "Featured Ranger"
                            else -> "Act Reward"
                        }
                        val actBanner = "${actDef.actNumeral} COMPLETE! Permanent $unlockLabel & Unrestricted Replay unlocked!"
                        masteryMessage = if (masteryMessage.isNullOrBlank()) actBanner else "$actBanner • $masteryMessage"
                    }
                }
            }
        }

        var updatedTrialRuns = if (p.dailyResetKey == todayKey) p.dailyCrystalTrialRuns else emptyMap()
        if (isBattleVictory && isDailyFarm && !missionId.isNullOrBlank()) {
            if (!postEventUnlocked) {
                masteryMessage = "Complete the Event Campaign first to unlock this permanent farming mission."
            } else if (dailyFarmAllowed) {
                updatedTrialRuns = updatedTrialRuns + (missionId to ((updatedTrialRuns[missionId] ?: 0L) + 1L))
            } else {
                val maxRuns = MaterialFarmingCatalog.maxDailyRunsFor(missionId)
                masteryMessage = "Daily farming limit ($maxRuns/day) reached — try again after UTC reset."
            }
        }

        var updatedColorGems = p.colorGems
        if (gemColor != null && gemTier != null && gemAmount > 0 && dailyFarmAllowed) {
            val nextGems = p.colorGems.toMutableMap()
            val primaryKey = gemColor.crystalKey(gemTier)
            nextGems[primaryKey] = (nextGems[primaryKey] ?: 0L) + gemAmount.toLong()
            val lowerTier = when (gemTier) {
                GemTier.SMALL -> null
                GemTier.MEDIUM -> GemTier.SMALL
                GemTier.LARGE -> GemTier.MEDIUM
                GemTier.SUPER_CHARGED -> GemTier.LARGE
            }
            var gemSummary = "+$gemAmount ${gemColor.label} ${gemTier.shortLabel} Crystals"
            if (lowerTier != null && bonusLowerTierGemAmount > 0) {
                val lowerKey = gemColor.crystalKey(lowerTier)
                nextGems[lowerKey] = (nextGems[lowerKey] ?: 0L) + bonusLowerTierGemAmount.toLong()
                gemSummary += " & +$bonusLowerTierGemAmount ${lowerTier.shortLabel}"
            }
            updatedColorGems = nextGems
            masteryMessage = if (masteryMessage.isNullOrBlank()) gemSummary else "$gemSummary • $masteryMessage"
        }

        val nextZordMaterials = p.zordMaterials.toMutableMap().apply {
            if (effMatX > 0) this[ZordMaterialId.X.key] = (this[ZordMaterialId.X.key] ?: 0L) + effMatX
            if (effMatY > 0) this[ZordMaterialId.Y.key] = (this[ZordMaterialId.Y.key] ?: 0L) + effMatY
            if (effMatZ > 0) this[ZordMaterialId.Z.key] = (this[ZordMaterialId.Z.key] ?: 0L) + effMatZ
        }

        val baseNextProfile = p.copy(
            level = updatedLevel,
            xp = remainingXp,
            powerCoins = max(0L, p.powerCoins + effCoins + bonusCoins),
            morphinCrystals = max(0L, p.morphinCrystals + effCrystals + bonusCrystals),
            supplyKeys = max(0L, p.supplyKeys + effKeys + bonusKeys),
            zordAlloys = max(0L, p.zordAlloys + effAlloys),
            upgradeCores = max(0L, p.upgradeCores + effCores + bonusCores),
            gridCreds = max(0L, p.gridCreds + effGridCreds),
            zordMaterials = nextZordMaterials,
            colorGems = updatedColorGems,
            completedMissions = if (isMissionVictory) p.completedMissions + 1L else p.completedMissions,
            totalBattlesWon = if (isBattleVictory) max(p.totalBattlesWon, p.completedMissions) + 1L else max(p.totalBattlesWon, p.completedMissions),
            missionStars = updatedMissionStars,
            missionDifficultyClears = updatedDifficultyClears,
            dailyResetKey = todayKey,
            dailyProgress = if (p.dailyResetKey == todayKey) p.dailyProgress else emptyMap(),
            claimedDailyMissionIds = if (p.dailyResetKey == todayKey) p.claimedDailyMissionIds else emptyList(),
            dailyCrystalTrialRuns = updatedTrialRuns,
            activityBestStars = updatedActivityBestStars,
            activityBestScores = updatedActivityBestScores,
            claimedStarMilestones = updatedClaimedStarMilestones,
            completedCampaignActs = updatedCompletedActs,
            claimedActCompletionRewards = updatedClaimedActRewards,
            completedActChallenges = updatedCompletedActChallenges,
        )
        var nextProfile = applyActivePassXp(baseNextProfile, effPassXp.toLong())
        val masterXpAward = if (dailyFarmAllowed) {
            com.example.model.TerraVentureCatalog.battleMasterXpReward(
                isVictory = isBattleVictory,
                starsEarned = starsEarned,
                difficulty = storyDifficulty,
            )
        } else {
            0L
        }
        com.example.model.TerraVentureCatalog.applyMasterXp(nextProfile.toDomain(), masterXpAward)?.let { mOut ->
            nextProfile = nextProfile.copy(
                masterLevels = mOut.newLevelsMap,
                masterXp = mOut.newXpMap,
                completedMasterIds = mOut.newCompletedIds,
            )
        }

        if (isBattleVictory) {
            val increments = mutableMapOf(DailyMissionCategory.CAMPAIGN_WIN to 1L)
            if (starsEarned >= 3) {
                increments[DailyMissionCategory.THREE_STAR_WIN] = 1L
            }
            val isBossMission = !missionId.isNullOrBlank() &&
                (CampaignCatalog.findMissionById(missionId)?.hasBoss == true ||
                    GameCatalog.missions.find { it.id == missionId }?.giantBoss != null)
            if (isBossMission) {
                increments[DailyMissionCategory.BOSS_CLEAR] = 1L
            }
            nextProfile = applyDailyIncrements(nextProfile, increments, todayKey)
            val weekKey = com.example.model.TerraVentureCatalog.currentWeeklyKey()
            val nextCombatStats = nextProfile.combatStats.toMutableMap()
            val wkBattlesKey = com.example.model.TerraVentureCatalog.weeklyStatKey("battles_won", weekKey)
            nextCombatStats[wkBattlesKey] = (nextCombatStats[wkBattlesKey] ?: 0L) + 1L
            if (starsEarned >= 3) {
                nextCombatStats["flawless_wins"] = (nextCombatStats["flawless_wins"] ?: 0L) + 1L
                val wkFlawlessKey = com.example.model.TerraVentureCatalog.weeklyStatKey("flawless_wins", weekKey)
                nextCombatStats[wkFlawlessKey] = (nextCombatStats[wkFlawlessKey] ?: 0L) + 1L
            }
            if (isDailyFarm && dailyFarmAllowed && postEventUnlocked) {
                nextCombatStats["crystal_trials_completed"] = (nextCombatStats["crystal_trials_completed"] ?: 0L) + 1L
                val wkTrialKey = com.example.model.TerraVentureCatalog.weeklyStatKey("crystal_trials", weekKey)
                nextCombatStats[wkTrialKey] = (nextCombatStats[wkTrialKey] ?: 0L) + 1L
            }
            nextProfile = nextProfile.copy(combatStats = nextCombatStats)
        }

        val totalShards = effShards + bonusShards
        val unlockedEvent = if (isBattleVictory && !missionId.isNullOrBlank()) {
            SpecialCampaignCatalog.findEventByFinalMissionId(missionId)
        } else {
            null
        }
        val unlockedZordEvent = if (isBattleVictory && !missionId.isNullOrBlank()) {
            SpecialCampaignCatalog.findZordEventByFinalMissionId(missionId)
        } else {
            null
        }
        var nextRangers = snap.rangers
        var nextZords = snap.zords

        if (!shardTargetId.isNullOrBlank() && totalShards > 0) {
            if (isZordShard) {
                if (unlockedZordEvent == null || shardTargetId != unlockedZordEvent.featuredZordId) {
                    nextZords = updateOrAddZord(nextZords, shardTargetId) { current ->
                        current.copy(shards = current.shards + totalShards)
                    }
                }
            } else if (unlockedEvent == null || shardTargetId != unlockedEvent.featuredRangerId) {
                nextRangers = updateOrAddRanger(nextRangers, shardTargetId) { current ->
                    current.copy(shards = current.shards + totalShards)
                }
            }
        }
        if (!secondaryShardTargetId.isNullOrBlank() && effSecondaryShards > 0) {
            if (secondaryIsZordShard) {
                nextZords = updateOrAddZord(nextZords, secondaryShardTargetId) { current ->
                    current.copy(shards = current.shards + effSecondaryShards)
                }
            } else {
                nextRangers = updateOrAddRanger(nextRangers, secondaryShardTargetId) { current ->
                    current.copy(shards = current.shards + effSecondaryShards)
                }
            }
        }

        // Character Event Campaigns end in a guaranteed Base Character Unlock (Lv. 1, 1★, Prestige 0 — no upgrades)
        if (unlockedEvent != null) {
            val spec = unlockedEvent.baseUnlockSpec
            val targetRangerId = unlockedEvent.featuredRangerId
            val wasUnlocked = nextRangers.find { it.rangerId == targetRangerId }?.unlocked == true
            if (!wasUnlocked) {
                nextRangers = updateOrAddRanger(nextRangers, targetRangerId) { current ->
                    current.copy(
                        unlocked = true,
                        shards = spec.startingShards,
                        level = spec.level,
                        stars = spec.stars,
                        prestigeLevel = 0L,
                    )
                }
                val pairedGiantZordId = AuricConquerorRules.giantFormForRanger(targetRangerId)
                if (pairedGiantZordId != null && nextZords.find { it.zordId == pairedGiantZordId }?.unlocked != true) {
                    nextZords = updateOrAddZord(nextZords, pairedGiantZordId) { current ->
                        current.copy(
                            unlocked = true,
                            level = maxOf(current.level, 1L),
                            stars = maxOf(current.stars, 1L),
                        )
                    }
                }
                val rangerLabel = GameCatalog.getRanger(targetRangerId)?.title ?: targetRangerId
                val giantNote = pairedGiantZordId?.let { gid ->
                    GameCatalog.getZord(gid)?.name?.let { " + $it Giant Form unlocked!" }
                }.orEmpty()
                val postFarm = MaterialFarmingCatalog.postEventFarmForCampaign(unlockedEvent.id)
                val farmNote = if (postFarm != null) " • Permanent ${postFarm.title} unlocked!" else ""
                val unlockBanner = "BASE RANGER UNLOCKED: $rangerLabel (Lv.${spec.level} • ${spec.stars}★) joined your Roster!$giantNote$farmNote"
                masteryMessage = if (masteryMessage.isNullOrBlank()) {
                    unlockBanner
                } else {
                    "$unlockBanner • $masteryMessage"
                }
            }
        }

        // Zord Event Campaigns end in a direct Base Zord Unlock (no shard assembly required) + unlock repeatable shard farming
        if (unlockedZordEvent != null) {
            val spec = unlockedZordEvent.baseUnlockSpec
            val targetZordId = unlockedZordEvent.featuredZordId
            val wasUnlocked = nextZords.find { it.zordId == targetZordId }?.unlocked == true
            if (!wasUnlocked) {
                nextZords = updateOrAddZord(nextZords, targetZordId) { current ->
                    current.copy(
                        unlocked = true,
                        shards = max(current.shards, spec.startingShards),
                        level = max(current.level, spec.level),
                        stars = max(current.stars, spec.stars),
                        prestigeLevel = max(current.prestigeLevel, spec.prestigeLevel),
                        reactorTier = max(current.reactorTier, spec.reactorTier),
                        chassisTier = max(current.chassisTier, spec.chassisTier),
                    )
                }
                val zordLabel = GameCatalog.getZord(targetZordId)?.name ?: unlockedZordEvent.featuredZordName
                val unlockBanner = "ZORD UNLOCKED: $zordLabel (Rank ${spec.level} • ${spec.stars}★) assembled in your Hangar! • Repeatable ${unlockedZordEvent.shardFarmMission.title} unlocked!"
                masteryMessage = if (masteryMessage.isNullOrBlank()) {
                    unlockBanner
                } else {
                    "$unlockBanner • $masteryMessage"
                }
            }
        }

        // Earth Prime Act Completion Permanent Ranger / Megazord Unlock (e.g., Dairanger Red, Damon, or Astro Megazord)
        if (!actUnlockRangerId.isNullOrBlank()) {
            val alreadyUnlocked = nextRangers.find { it.rangerId == actUnlockRangerId }?.unlocked == true
            if (!alreadyUnlocked) {
                nextRangers = updateOrAddRanger(nextRangers, actUnlockRangerId) { current ->
                    current.copy(
                        unlocked = true,
                        shards = max(current.shards, 0L),
                        level = max(current.level, 1L),
                        stars = max(current.stars, 1L),
                        prestigeLevel = current.prestigeLevel,
                    )
                }
            }
        }
        if (!actUnlockZordId.isNullOrBlank()) {
            val alreadyUnlocked = nextZords.find { it.zordId == actUnlockZordId }?.unlocked == true
            if (!alreadyUnlocked) {
                nextZords = updateOrAddZord(nextZords, actUnlockZordId) { current ->
                    current.copy(
                        unlocked = true,
                        shards = max(current.shards, 0L),
                        level = max(current.level, 1L),
                        stars = max(current.stars, 1L),
                        prestigeLevel = current.prestigeLevel,
                        reactorTier = max(current.reactorTier, 1L),
                        chassisTier = max(current.chassisTier, 1L),
                    )
                }
            }
        }

        val finalProfile = if (battleClaimId != null) {
            nextProfile.copy(
                claimedRewardLedger = SecureRewardClaimEngine.appendToLedger(
                    nextProfile.claimedRewardLedger,
                    listOf(battleClaimId),
                ),
            )
        } else {
            nextProfile
        }

        snap.copy(
            profile = finalProfile,
            rangers = nextRangers,
            zords = nextZords,
        ) to (masteryMessage to false)
    }

    override suspend fun claimChapterStarChest(profile: PlayerProfile, chestId: String): Result<String> {
        val chest = CampaignCatalog.findChestById(chestId)
            ?: return Result.failure(IllegalArgumentException("Unknown chapter reward chest"))
        val chapter = CampaignCatalog.findChapterById(chest.chapterId)
            ?: return Result.failure(IllegalArgumentException("Unknown campaign chapter"))
        return mutateSnapshot { snap ->
            val p = snap.profile
            if (chest.id in p.claimedChapterChests) {
                throw IllegalStateException("Chapter Star Chest already claimed!")
            }
            val earnedStars = CampaignCatalog.chapterEarnedStars(chapter, p.missionStars, p.activityBestStars)
            if (earnedStars < chest.requiredStars) {
                val scopeLabel = if (chapter.chapterNumber == 0) chapter.title else "Chapter ${chapter.chapterNumber}"
                throw IllegalStateException("Earn ${chest.requiredStars}★ in $scopeLabel to unlock this chest!")
            }
            val nextProfile = p.copy(
                claimedChapterChests = (p.claimedChapterChests + chest.id).distinct(),
                powerCoins = p.powerCoins + chest.powerCoins,
                morphinCrystals = p.morphinCrystals + chest.morphinCrystals,
                supplyKeys = p.supplyKeys + chest.supplyKeys,
                zordAlloys = p.zordAlloys + chest.zordAlloys,
            )
            var nextRangers = snap.rangers
            var nextZords = snap.zords
            if (chest.shardAmount > 0 && chest.shardTargetId.isNotBlank()) {
                if (chest.isZordShard) {
                    nextZords = updateOrAddZord(nextZords, chest.shardTargetId) {
                        it.copy(shards = it.shards + chest.shardAmount)
                    }
                } else {
                    nextRangers = updateOrAddRanger(nextRangers, chest.shardTargetId) {
                        it.copy(shards = it.shards + chest.shardAmount)
                    }
                }
            }
            val shardName = if (chest.isZordShard) {
                GameCatalog.getZord(chest.shardTargetId)?.name
            } else {
                GameCatalog.getRanger(chest.shardTargetId)?.name
            }
            val shardNote = if (chest.shardAmount > 0 && shardName != null) " & +${chest.shardAmount} $shardName Shards" else ""
            snap.copy(
                profile = nextProfile,
                rangers = nextRangers,
                zords = nextZords,
            ) to "${chest.title} Claimed! +${chest.powerCoins} Coins, +${chest.morphinCrystals} Crystals$shardNote"
        }
    }

    override suspend fun claimAllChapterStarChests(profile: PlayerProfile, chapterId: String): Result<String> {
        val chapter = CampaignCatalog.findChapterById(chapterId)
            ?: return Result.failure(IllegalArgumentException("Unknown campaign chapter"))
        return mutateSnapshot { snap ->
            val p = snap.profile
            val earnedStars = CampaignCatalog.chapterEarnedStars(chapter, p.missionStars, p.activityBestStars)
            val claimable = chapter.starChests.filter { chest ->
                chest.id !in p.claimedChapterChests && earnedStars >= chest.requiredStars
            }
            if (claimable.isEmpty()) {
                throw IllegalStateException("No unlocked unclaimed Star Chests in ${chapter.title}.")
            }
            var totalCoins = 0L
            var totalCrystals = 0L
            var totalKeys = 0L
            var totalAlloys = 0L
            var totalShards = 0
            var nextRangers = snap.rangers
            var nextZords = snap.zords
            val newlyClaimedIds = mutableListOf<String>()
            claimable.forEach { chest ->
                newlyClaimedIds += chest.id
                totalCoins += chest.powerCoins
                totalCrystals += chest.morphinCrystals
                totalKeys += chest.supplyKeys
                totalAlloys += chest.zordAlloys
                if (chest.shardAmount > 0 && chest.shardTargetId.isNotBlank()) {
                    totalShards += chest.shardAmount
                    if (chest.isZordShard) {
                        nextZords = updateOrAddZord(nextZords, chest.shardTargetId) {
                            it.copy(shards = it.shards + chest.shardAmount)
                        }
                    } else {
                        nextRangers = updateOrAddRanger(nextRangers, chest.shardTargetId) {
                            it.copy(shards = it.shards + chest.shardAmount)
                        }
                    }
                }
            }
            val nextProfile = p.copy(
                claimedChapterChests = (p.claimedChapterChests + newlyClaimedIds).distinct(),
                powerCoins = p.powerCoins + totalCoins,
                morphinCrystals = p.morphinCrystals + totalCrystals,
                supplyKeys = p.supplyKeys + totalKeys,
                zordAlloys = p.zordAlloys + totalAlloys,
            )
            val parts = buildList {
                if (totalCoins > 0L) add("+$totalCoins Coins")
                if (totalCrystals > 0L) add("+$totalCrystals Crystals")
                if (totalKeys > 0L) add("+$totalKeys Keys")
                if (totalAlloys > 0L) add("+$totalAlloys Zord Alloys")
                if (totalShards > 0) add("+$totalShards Shards")
            }
            snap.copy(
                profile = nextProfile,
                rangers = nextRangers,
                zords = nextZords,
            ) to "Claimed ${claimable.size} ${chapter.title} Chest(s): ${parts.joinToString(" • ")}"
        }
    }

    override suspend fun claimDailyMission(
        profile: PlayerProfile,
        missionId: String,
        todayKey: String,
    ): Result<String> = mutateSnapshot { snap ->
        val domainProfile = snap.profile.toDomain()
        val status = DailyMissionCatalog.evaluateDailyMissions(domainProfile, todayKey)
            .find { it.mission.id == missionId }
            ?: throw IllegalArgumentException("Daily mission is not active today.")
        if (status.isClaimed) throw IllegalStateException("Daily mission already claimed today!")
        if (!status.isCompleted) {
            throw IllegalStateException("Progress ${status.currentCount}/${status.targetCount} — complete the objective first!")
        }
        val def = status.mission
        val p = snap.profile
        val existingClaimed = if (p.dailyResetKey == todayKey) p.claimedDailyMissionIds else emptyList()
        val existingProgress = if (p.dailyResetKey == todayKey) p.dailyProgress else emptyMap()
        val nextProfile = applyActivePassXp(
            applyDailyIncrements(
                p.copy(
                    dailyResetKey = todayKey,
                    dailyProgress = existingProgress,
                    claimedDailyMissionIds = (existingClaimed + def.id).distinct(),
                    upgradeCores = p.upgradeCores + def.upgradeCoresReward,
                    zordAlloys = p.zordAlloys + def.zordAlloysReward,
                    powerCoins = p.powerCoins + def.powerCoinsReward,
                    supplyKeys = p.supplyKeys + def.supplyKeysReward,
                ),
                emptyMap(),
                todayKey,
            ),
            def.passXpReward.toLong(),
        )
        snap.copy(profile = nextProfile) to
            "Daily Cleared! +${def.passXpReward} Pass XP, +${def.upgradeCoresReward} Cores & +${def.zordAlloysReward} Alloys"
    }

    override suspend fun claimDailyBonusCrate(
        profile: PlayerProfile,
        todayKey: String,
    ): Result<String> = mutateSnapshot { snap ->
        val domainProfile = snap.profile.toDomain()
        val status = DailyMissionCatalog.evaluateBonusCrate(domainProfile, todayKey)
        if (status.isClaimed) throw IllegalStateException("Daily Bonus Crate already claimed today!")
        if (!status.isUnlocked) {
            throw IllegalStateException("Claim ${status.requiredClaims} Daily Missions today to unlock the Bonus Crate!")
        }
        val crate = status.crate
        val p = snap.profile
        val existingClaimed = if (p.dailyResetKey == todayKey) p.claimedDailyMissionIds else emptyList()
        val existingProgress = if (p.dailyResetKey == todayKey) p.dailyProgress else emptyMap()
        val nextProfile = applyActivePassXp(
            p.copy(
                dailyResetKey = todayKey,
                dailyProgress = existingProgress,
                claimedDailyMissionIds = (existingClaimed + crate.id).distinct(),
                upgradeCores = p.upgradeCores + crate.upgradeCoresReward,
                zordAlloys = p.zordAlloys + crate.zordAlloysReward,
                powerCoins = p.powerCoins + crate.powerCoinsReward,
                supplyKeys = p.supplyKeys + crate.supplyKeysReward,
            ),
            crate.passXpReward.toLong(),
        )
        snap.copy(profile = nextProfile) to
            "Daily Bonus Crate Claimed! +${crate.passXpReward} Pass XP, +${crate.upgradeCoresReward} Cores & +${crate.zordAlloysReward} Alloys!"
    }

    override suspend fun claimAllDailyRewards(
        profile: PlayerProfile,
        todayKey: String,
    ): Result<String> = mutateSnapshot { snap ->
        val p = snap.profile
        val domainProfile = p.toDomain()
        val missionStatuses = DailyMissionCatalog.evaluateDailyMissions(domainProfile, todayKey)
        val claimableMissions = missionStatuses.filter { it.isCompleted && !it.isClaimed }
        val existingClaimed = if (p.dailyResetKey == todayKey) p.claimedDailyMissionIds else emptyList()
        val existingProgress = if (p.dailyResetKey == todayKey) p.dailyProgress else emptyMap()
        val updatedClaimed = (existingClaimed + claimableMissions.map { it.mission.id }).distinct().toMutableList()

        val tempProfileForCrate = domainProfile.copy(
            dailyResetKey = todayKey,
            dailyProgress = existingProgress,
            claimedDailyMissionIds = updatedClaimed,
        )
        val bonusStatus = DailyMissionCatalog.evaluateBonusCrate(tempProfileForCrate, todayKey)
        val claimBonusCrate = bonusStatus.isUnlocked && !bonusStatus.isClaimed
        if (claimableMissions.isEmpty() && !claimBonusCrate) {
            throw IllegalStateException("No completed unclaimed Daily Rewards available.")
        }

        var totalPassXp = 0L
        var totalCores = 0L
        var totalAlloys = 0L
        var totalCoins = 0L
        var totalKeys = 0L
        claimableMissions.forEach { st ->
            totalPassXp += st.mission.passXpReward
            totalCores += st.mission.upgradeCoresReward
            totalAlloys += st.mission.zordAlloysReward
            totalCoins += st.mission.powerCoinsReward
            totalKeys += st.mission.supplyKeysReward
        }
        if (claimBonusCrate) {
            val crate = bonusStatus.crate
            updatedClaimed += crate.id
            totalPassXp += crate.passXpReward
            totalCores += crate.upgradeCoresReward
            totalAlloys += crate.zordAlloysReward
            totalCoins += crate.powerCoinsReward
            totalKeys += crate.supplyKeysReward
        }

        val nextProfile = applyActivePassXp(
            applyDailyIncrements(
                p.copy(
                    dailyResetKey = todayKey,
                    dailyProgress = existingProgress,
                    claimedDailyMissionIds = updatedClaimed.distinct(),
                    upgradeCores = p.upgradeCores + totalCores,
                    zordAlloys = p.zordAlloys + totalAlloys,
                    powerCoins = p.powerCoins + totalCoins,
                    supplyKeys = p.supplyKeys + totalKeys,
                ),
                emptyMap(),
                todayKey,
            ),
            totalPassXp,
        )
        val countLabel = buildList {
            if (claimableMissions.isNotEmpty()) add("${claimableMissions.size} Daily Mission(s)")
            if (claimBonusCrate) add("Bonus Crate")
        }.joinToString(" + ")
        snap.copy(profile = nextProfile) to
            "Claimed $countLabel! +$totalPassXp Pass XP, +$totalCores Cores, +$totalAlloys Alloys"
    }

    override suspend fun recordPvpResult(
        profile: PlayerProfile,
        opponentName: String,
        opponentRating: Long,
        victory: Boolean,
        zordUsedId: String,
    ): Result<Unit> = mutateSnapshot { snap ->
        val p = snap.profile
        val delta = if (victory) 28L else -12L
        val newRating = max(100L, p.pvpRating + delta)
        val newWins = if (victory) p.pvpWins + 1L else p.pvpWins
        val coinsReward = if (victory) 240L else 90L
        val crystalsReward = if (victory) 25L else 5L
        val passXpGain = if (victory) 35L else 15L
        val nowSec = System.currentTimeMillis() / 1000L

        var nextProfile = applyActivePassXp(
            applyDailyIncrements(
                p.copy(
                    pvpRating = newRating,
                    pvpWins = newWins,
                    powerCoins = p.powerCoins + coinsReward,
                    morphinCrystals = p.morphinCrystals + crystalsReward,
                ),
                mapOf(DailyMissionCategory.PVP_MATCH to 1L),
            ),
            passXpGain,
        )
        if (victory) {
            com.example.model.TerraVentureCatalog.applyMasterXp(
                nextProfile.toDomain(),
                com.example.model.TerraVentureCatalog.PVP_VICTORY_MASTER_XP,
            )?.let { mOut ->
                nextProfile = nextProfile.copy(
                    masterLevels = mOut.newLevelsMap,
                    masterXp = mOut.newXpMap,
                    completedMasterIds = mOut.newCompletedIds,
                )
            }
        }
        val newLog = OfflinePvpLogDto(
            id = "offline_pvp_${System.currentTimeMillis()}",
            opponentName = opponentName.take(40).ifBlank { "Holo-Sim Rival" },
            opponentRating = max(0L, opponentRating),
            victory = victory,
            ratingDelta = delta,
            zordUsedId = zordUsedId,
            timestampSeconds = nowSec,
        )
        val nextLogs = (listOf(newLog) + snap.pvpLogs).take(15)
        snap.copy(profile = nextProfile, pvpLogs = nextLogs) to Unit
    }

    private fun pickWeightedDistinctCategories(
        weightedPool: List<Pair<String, Int>>,
        count: Int,
    ): List<String> {
        val remaining = weightedPool.toMutableList()
        val chosen = mutableListOf<String>()
        repeat(count.coerceAtMost(remaining.size)) {
            val totalWeight = remaining.sumOf { it.second }.coerceAtLeast(1)
            var roll = (0 until totalWeight).random()
            var selectedIdx = 0
            for (i in remaining.indices) {
                roll -= remaining[i].second
                if (roll < 0) {
                    selectedIdx = i
                    break
                }
            }
            chosen += remaining.removeAt(selectedIdx).first
        }
        return chosen
    }

    override suspend fun openSupplyPod(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        isMegaPod: Boolean,
    ): Result<GameRepository.LootBoxOutcome> = mutateSnapshot { snap ->
        val p = snap.profile
        val keyCost = if (isMegaPod) 0L else 1L
        val crystalCost = if (isMegaPod) 60L else 0L
        if (!isMegaPod && p.supplyKeys < keyCost) {
            throw IllegalStateException("Not enough Supply Keys! Earn keys from Missions or Morphin Pass.")
        }
        if (isMegaPod && p.morphinCrystals < crystalCost) {
            throw IllegalStateException("Need 60 Morphin Crystals for a Mega-Grid Pod!")
        }

        // Strictly 3 rewards per Loot Pod opening while preserving the full existing pool.
        val rollZord = (0..99).random() < if (isMegaPod) 38 else 25
        val secondaryDraws = listOf("COINS", "CORES", "XAZORD", "GRID_CREDS").shuffled().take(2).toSet()
        val cores = if ("CORES" in secondaryDraws) {
            if (isMegaPod) (4..7).random() else (1..3).random()
        } else 0
        val alloys = if ("XAZORD" in secondaryDraws) {
            if (isMegaPod) (3..6).random() else (1..2).random()
        } else 0
        val coins = if ("COINS" in secondaryDraws) {
            if (isMegaPod) (180..320).random() else (80..150).random()
        } else 0
        val gridCreds = if ("GRID_CREDS" in secondaryDraws) {
            if (isMegaPod) (40..75).random() else (15..35).random()
        } else 0

        val nextProfile = applyActivePassXp(
            applyDailyIncrements(
                p.copy(
                    supplyKeys = max(0L, p.supplyKeys - keyCost),
                    morphinCrystals = max(0L, p.morphinCrystals - crystalCost),
                    upgradeCores = p.upgradeCores + cores,
                    zordAlloys = p.zordAlloys + alloys,
                    powerCoins = p.powerCoins + coins,
                    gridCreds = p.gridCreds + gridCreds,
                ),
                mapOf(DailyMissionCategory.HANGAR_ACTION to 1L),
            ),
            if (isMegaPod) 18L else 8L,
        )

        var nextRangers = snap.rangers
        var nextZords = snap.zords
        val rewardItems = mutableListOf<GameRepository.LootRewardItem>()
        val targetName: String
        val shardsGranted: Int
        if (rollZord) {
            val eligibleZords = GameCatalog.zords.filter { LootPodEligibilityPolicy.isZordShardEligibleForLootPods(it.id) }
            val zord = (eligibleZords.ifEmpty { listOf(GameCatalog.zords.first()) }).random()
            val shards = if (isMegaPod) (10..18).random() else (5..10).random()
            targetName = zord.name
            shardsGranted = shards
            nextZords = updateOrAddZord(nextZords, zord.id) { it.copy(shards = it.shards + shards) }
            rewardItems += GameRepository.LootRewardItem(
                category = "ZORD_SHARDS",
                label = "${zord.name} Shards",
                amountText = "+$shards Shards",
                rarity = if (isMegaPod) "EPIC" else "RARE",
            )
        } else {
            val eligibleRangers = LootPodEligibilityPolicy.allEligibleRangers()
            val ranger = eligibleRangers.random()
            val shards = if (isMegaPod) (10..16).random() else (5..9).random()
            targetName = ranger.name
            shardsGranted = shards
            nextRangers = updateOrAddRanger(nextRangers, ranger.id) { it.copy(shards = it.shards + shards) }
            rewardItems += GameRepository.LootRewardItem(
                category = "RANGER_SHARDS",
                label = "${ranger.name} Shards",
                amountText = "+$shards Shards",
                rarity = if (isMegaPod) "EPIC" else "RARE",
            )
        }
        if (coins > 0) {
            rewardItems += GameRepository.LootRewardItem("POWER_COINS", "Power Coins", "+$coins", "COMMON")
        }
        if (cores > 0) {
            rewardItems += GameRepository.LootRewardItem("UPGRADE_CORES", "Upgrade Cores", "+$cores", "UNCOMMON")
        }
        if (alloys > 0) {
            rewardItems += GameRepository.LootRewardItem("XAZORD_CRYSTALS", "Zord Alloys", "+$alloys", "UNCOMMON")
        }
        if (gridCreds > 0) {
            rewardItems += GameRepository.LootRewardItem("GRID_CREDS", "Grid Creds", "+$gridCreds", "RARE")
        }

        val outcome = GameRepository.LootBoxOutcome(
            podName = if (isMegaPod) "Mega-Grid Pod" else "Morphin Supply Pod",
            targetName = targetName,
            isZord = rollZord,
            shardsGranted = shardsGranted,
            bonusCores = cores,
            bonusAlloys = alloys,
            bonusCoins = coins,
            rewards = rewardItems.take(3),
            bonusGridCreds = gridCreds,
        )

        snap.copy(profile = nextProfile, rangers = nextRangers, zords = nextZords) to outcome
    }

    override suspend fun openSeasonalSupplyPod(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        season: RangerSeason,
        useCrystals: Boolean,
    ): Result<GameRepository.LootBoxOutcome> = mutateSnapshot { snap ->
        val p = snap.profile
        val pod = SeasonalPodCatalog.podDefinitionFor(season)
        if (!pod.enabled || !SeasonalPodCatalog.isPodEnabled(season)) {
            throw IllegalStateException("${pod.name} is currently unavailable.")
        }
        val keyCost = if (useCrystals) 0L else pod.keyCost
        val crystalCost = if (useCrystals) pod.crystalCost else 0L
        if (!useCrystals && p.supplyKeys < keyCost) {
            throw IllegalStateException("Need ${pod.keyCost} Supply Key for ${pod.name}!")
        }
        if (useCrystals && p.morphinCrystals < crystalCost) {
            throw IllegalStateException("Need ${pod.crystalCost} Morphin Crystals for ${pod.name}!")
        }

        val domainRangers = snap.rangers.map { it.toDomain() }
        val eligibleRangers = SeasonalPodCatalog.eligibleRangersFor(season, domainRangers)
        if (eligibleRangers.isEmpty()) {
            throw IllegalStateException("No eligible Rangers are available in ${pod.name}.")
        }
        val ranger = eligibleRangers.random()
        val seasonZordCandidates = SeasonalPodCatalog.eligibleZordShardIdsForSeason(season)
            .mapNotNull { GameCatalog.getZord(it) }
            .filter { LootPodEligibilityPolicy.isZordShardEligibleForLootPods(it.id) }
        val zord = seasonZordCandidates.randomOrNull()
            ?: GameCatalog.getZord(pod.signatureZordId)
                ?.takeIf { LootPodEligibilityPolicy.isZordShardEligibleForLootPods(it.id) }

        // Strictly 3 rewards per Seasonal Loot Pod opening sampled from the full existing seasonal pool.
        val primaryPool = buildList {
            add("RANGER_SHARDS" to 72)
            if (zord != null) add("ZORD_SHARDS" to 28)
        }
        val slot1 = pickWeightedDistinctCategories(primaryPool, 1).first()
        val secondaryPool = buildList {
            if (slot1 != "RANGER_SHARDS") add("RANGER_SHARDS" to 20)
            if (zord != null && slot1 != "ZORD_SHARDS") add("ZORD_SHARDS" to 22)
            add("COLOR_CRYSTALS" to 28)
            add("WEAPON_UPGRADE" to if (useCrystals) 24 else 16)
            add("POWER_COINS" to 26)
            add("UPGRADE_CORES" to 18)
            add("XAZORD_CRYSTALS" to 20)
            add("GRID_CREDS" to 22)
        }
        val selectedCategories = (listOf(slot1) + pickWeightedDistinctCategories(secondaryPool, 2)).toSet()

        var rangerShards = 0
        var zordShards = 0
        var coins = 0
        var cores = 0
        var alloys = 0
        var gridCreds = 0
        var crystalSummary = ""
        var weaponSummary = ""
        val nextGems = p.colorGems.toMutableMap()
        var nextRangers = snap.rangers
        var nextZords = snap.zords
        val rewardItems = mutableListOf<GameRepository.LootRewardItem>()

        if ("RANGER_SHARDS" in selectedCategories) {
            rangerShards = if (useCrystals) (9..14).random() else (5..9).random()
            nextRangers = updateOrAddRanger(nextRangers, ranger.id) { it.copy(shards = it.shards + rangerShards) }
            rewardItems += GameRepository.LootRewardItem(
                category = "RANGER_SHARDS",
                label = "${ranger.name} Shards",
                amountText = "+$rangerShards Shards",
                rarity = if (useCrystals) "EPIC" else "RARE",
            )
        }

        if ("ZORD_SHARDS" in selectedCategories && zord != null) {
            zordShards = if (useCrystals) (6..10).random() else (3..6).random()
            nextZords = updateOrAddZord(nextZords, zord.id) { it.copy(shards = it.shards + zordShards) }
            rewardItems += GameRepository.LootRewardItem(
                category = "ZORD_SHARDS",
                label = "${zord.name} Shards",
                amountText = "+$zordShards Shards",
                rarity = "RARE",
            )
        }

        if ("COLOR_CRYSTALS" in selectedCategories) {
            val crystalColor = pod.crystalColors.random()
            val crystalTier = if (useCrystals) GemTier.MEDIUM else GemTier.SMALL
            val crystalAmt = if (useCrystals) 3L else 2L
            val cKey = crystalColor.crystalKey(crystalTier)
            nextGems[cKey] = (nextGems[cKey] ?: 0L) + crystalAmt
            crystalSummary = "+$crystalAmt ${crystalColor.label} ${crystalTier.shortLabel} Crystals"
            rewardItems += GameRepository.LootRewardItem(
                category = "COLOR_CRYSTALS",
                label = "${crystalColor.label} ${crystalTier.label} Crystals",
                amountText = "+$crystalAmt",
                rarity = if (useCrystals) "RARE" else "UNCOMMON",
            )
        }

        if ("WEAPON_UPGRADE" in selectedCategories) {
            val upgradeableCandidate = eligibleRangers
                .mapNotNull { def ->
                    val dto = nextRangers.find { it.rangerId == def.id }
                    if (dto != null && dto.unlocked && dto.weaponRank < SignatureWeaponCatalog.MAX_WEAPON_RANK) {
                        def to dto
                    } else null
                }
                .shuffled()
                .firstOrNull()

            if (upgradeableCandidate != null) {
                val (wDef, wDto) = upgradeableCandidate
                val weaponDef = SignatureWeaponCatalog.weaponFor(wDef.id)
                val nextRank = (wDto.weaponRank + 1L).coerceAtMost(SignatureWeaponCatalog.MAX_WEAPON_RANK.toLong())
                nextRangers = updateOrAddRanger(nextRangers, wDef.id) { it.copy(weaponRank = nextRank) }
                weaponSummary = "${weaponDef.name} forged to Rank $nextRank!"
                rewardItems += GameRepository.LootRewardItem(
                    category = "WEAPON_UPGRADE",
                    label = weaponDef.name,
                    amountText = "Rank $nextRank",
                    rarity = "EPIC",
                )
            } else {
                val forgeColor = ranger.gemColor
                val forgeTier = if (useCrystals) GemTier.LARGE else GemTier.MEDIUM
                val forgeKey = forgeColor.crystalKey(forgeTier)
                nextGems[forgeKey] = (nextGems[forgeKey] ?: 0L) + 1L
                val weaponDef = SignatureWeaponCatalog.weaponFor(ranger.id)
                weaponSummary = "${weaponDef.name} Forge Cache (+1 ${forgeColor.label} ${forgeTier.shortLabel} Crystal)"
                rewardItems += GameRepository.LootRewardItem(
                    category = "WEAPON_UPGRADE",
                    label = "${weaponDef.name} Forge Cache",
                    amountText = "+1 ${forgeColor.label} ${forgeTier.shortLabel}",
                    rarity = "RARE",
                )
            }
        }

        if ("POWER_COINS" in selectedCategories) {
            coins = if (useCrystals) (200..340).random() else (110..185).random()
            rewardItems += GameRepository.LootRewardItem("POWER_COINS", "Power Coins", "+$coins", "COMMON")
        }

        if ("UPGRADE_CORES" in selectedCategories) {
            cores = if (useCrystals) (3..6).random() else (1..3).random()
            rewardItems += GameRepository.LootRewardItem("UPGRADE_CORES", "Upgrade Cores", "+$cores", "UNCOMMON")
        }

        if ("XAZORD_CRYSTALS" in selectedCategories) {
            alloys = if (useCrystals) (3..5).random() else (1..2).random()
            rewardItems += GameRepository.LootRewardItem("XAZORD_CRYSTALS", "Zord Alloys", "+$alloys", "UNCOMMON")
        }

        if ("GRID_CREDS" in selectedCategories) {
            gridCreds = if (useCrystals) (45..80).random() else (20..40).random()
            rewardItems += GameRepository.LootRewardItem("GRID_CREDS", "Grid Creds", "+$gridCreds", "RARE")
        }

        val nextProfile = applyActivePassXp(
            applyDailyIncrements(
                p.copy(
                    supplyKeys = max(0L, p.supplyKeys - keyCost),
                    morphinCrystals = max(0L, p.morphinCrystals - crystalCost),
                    upgradeCores = p.upgradeCores + cores,
                    zordAlloys = p.zordAlloys + alloys,
                    powerCoins = p.powerCoins + coins,
                    gridCreds = p.gridCreds + gridCreds,
                    colorGems = nextGems,
                ),
                mapOf(DailyMissionCategory.HANGAR_ACTION to 1L),
            ),
            if (useCrystals) 20L else 10L,
        )

        val primaryIsZord = rangerShards == 0 && zordShards > 0 && zord != null
        val outcome = GameRepository.LootBoxOutcome(
            podName = pod.name,
            targetName = if (primaryIsZord) zord.name else ranger.name,
            isZord = primaryIsZord,
            shardsGranted = if (primaryIsZord) zordShards else rangerShards,
            bonusCores = cores,
            bonusAlloys = alloys,
            bonusCoins = coins,
            seasonLabel = season.label,
            colorCrystalSummary = crystalSummary,
            zordTargetName = if (zordShards > 0 && zord != null) zord.name else null,
            zordShardsGranted = zordShards,
            weaponUpgradeSummary = weaponSummary,
            rewards = rewardItems.take(3),
            bonusGridCreds = gridCreds,
        )

        snap.copy(profile = nextProfile, rangers = nextRangers, zords = nextZords) to outcome
    }

    override suspend fun unlockOrStarUpRanger(
        profile: PlayerProfile,
        owned: OwnedRanger,
        unlockShardsCost: Int,
    ): Result<Unit> = mutateSnapshot { snap ->
        val p = snap.profile
        val current = snap.rangers.find { it.rangerId == owned.rangerId }
            ?: throw IllegalStateException("Ranger record not found.")
        if (!current.unlocked) {
            if (EarthPrimeCampaignCatalog.isAct3ReservedRanger(current.rangerId)) {
                throw IllegalStateException("Reserved for Campaign Act III — not earnable elsewhere.")
            }
            com.example.model.TerraVentureCatalog.exclusiveMasterSourceForRanger(current.rangerId)?.let { src ->
                throw IllegalStateException("Exclusive to ${src.master.masterName} in Terra Venture (unlocks at Master Level ${src.reward.requiredLevel}).")
            }
            if (current.shards < unlockShardsCost) {
                throw IllegalStateException("Need $unlockShardsCost shards to unlock!")
            }
            val nextRangers = updateOrAddRanger(snap.rangers, current.rangerId) {
                it.copy(unlocked = true, shards = it.shards - unlockShardsCost)
            }
            snap.copy(rangers = nextRangers) to Unit
        } else {
            val tierCost = RangerStarAndPrestigeCatalog.nextStarUpgradeCost(current.toDomain())
                ?: throw IllegalStateException("Max ${RangerStarAndPrestigeCatalog.MAX_STARS}-Star Rank reached!")
            if (current.shards < tierCost.requiredShards) {
                throw IllegalStateException("Need ${tierCost.requiredShards} shards to promote to ${tierCost.toStars}★!")
            }
            if (p.powerCoins < tierCost.requiredCoins) {
                throw IllegalStateException("Need ${tierCost.requiredCoins} Power Coins to promote!")
            }
            val nextRangers = updateOrAddRanger(snap.rangers, current.rangerId) {
                it.copy(stars = tierCost.toStars.toLong(), shards = it.shards - tierCost.requiredShards)
            }
            snap.copy(
                profile = p.copy(powerCoins = p.powerCoins - tierCost.requiredCoins),
                rangers = nextRangers,
            ) to Unit
        }
    }

    override suspend fun trainRangerLevel(
        profile: PlayerProfile,
        owned: OwnedRanger,
    ): Result<Unit> = mutateSnapshot { snap ->
        val p = snap.profile
        val current = snap.rangers.find { it.rangerId == owned.rangerId }
            ?: throw IllegalStateException("Ranger record not found.")
        if (!current.unlocked) throw IllegalStateException("Unlock Ranger first!")
        if (current.level >= RangerMasteryCatalog.MAX_RANGER_LEVEL.toLong()) {
            throw IllegalStateException("Max Level ${RangerMasteryCatalog.MAX_RANGER_LEVEL} reached!")
        }
        val coinCost = RangerMasteryCatalog.coinCostForNextLevel(current.level.toInt())
        if (p.powerCoins < coinCost) {
            throw IllegalStateException("Need $coinCost Power Coins to train!")
        }
        val nextRangers = updateOrAddRanger(snap.rangers, current.rangerId) {
            it.copy(level = it.level + 1L)
        }
        val nextProfile = applyDailyIncrements(
            p.copy(powerCoins = p.powerCoins - coinCost),
            mapOf(DailyMissionCategory.HANGAR_ACTION to 1L),
        )
        snap.copy(profile = nextProfile, rangers = nextRangers) to Unit
    }

    override suspend fun prestigeRanger(
        profile: PlayerProfile,
        owned: OwnedRanger,
    ): Result<String> = mutateSnapshot { snap ->
        val p = snap.profile
        val current = snap.rangers.find { it.rangerId == owned.rangerId }
            ?: throw IllegalStateException("Ranger record not found.")
        val currentDomain = current.toDomain()
        val rangerName = GameCatalog.getRanger(current.rangerId)?.name ?: "Ranger"
        if (!RangerStarAndPrestigeCatalog.canPrestige(currentDomain)) {
            throw IllegalStateException("Reach ${RangerStarAndPrestigeCatalog.MAX_STARS}★ on $rangerName before activating Prestige!")
        }
        val coinCost = RangerStarAndPrestigeCatalog.prestigeCostCoins(currentDomain)
        if (p.powerCoins < coinCost) {
            throw IllegalStateException("Need $coinCost Power Coins to Prestige $rangerName!")
        }
        val nextPrestige = RangerStarAndPrestigeCatalog.effectivePrestige(currentDomain) + 1
        val nextRangers = updateOrAddRanger(snap.rangers, current.rangerId) { r ->
            r.copy(
                stars = RangerStarAndPrestigeCatalog.MIN_STARS.toLong(),
                prestigeLevel = nextPrestige.toLong(),
            )
        }
        val nextProfile = applyDailyIncrements(
            p.copy(powerCoins = max(0L, p.powerCoins - coinCost)),
            mapOf(DailyMissionCategory.HANGAR_ACTION to 1L),
        )
        val badge = RangerStarAndPrestigeCatalog.prestigeBadgeText(nextPrestige)
        snap.copy(profile = nextProfile, rangers = nextRangers) to
            "$rangerName ascended to $badge! Stars reset to 1★ with permanent Prestige stat scaling!"
    }

    override suspend fun upgradeRangerMove(
        profile: PlayerProfile,
        owned: OwnedRanger,
        moveSlot: Int,
    ): Result<String> = mutateSnapshot { snap ->
        val p = snap.profile
        val current = snap.rangers.find { it.rangerId == owned.rangerId }
            ?: throw IllegalStateException("Ranger record not found.")
        if (!current.unlocked) throw IllegalStateException("Unlock Ranger first!")
        val rangerDef = GameCatalog.getRanger(current.rangerId)
            ?: throw IllegalArgumentException("Unknown Ranger.")
        val moveDef = rangerDef.moves.getOrNull(moveSlot)
            ?: throw IllegalArgumentException("Invalid move slot.")
        if (current.stars < moveDef.unlockStars) {
            throw IllegalStateException("Promote ${rangerDef.name} to ${moveDef.unlockStars}★ to unlock ${moveDef.name}!")
        }
        val currentRank = (current.moveRanks[moveSlot.toString()] ?: 1L).toInt().coerceIn(1, MoveProgressionCatalog.MAX_MOVE_RANK)
        val cost = MoveProgressionCatalog.costForNextRank(currentRank)
            ?: throw IllegalStateException("${moveDef.name} is already at MAX Rank ${MoveProgressionCatalog.MAX_MOVE_RANK}!")
        val gemKey = rangerDef.gemColor.crystalKey(cost.gemTier)
        val ownedGems = p.colorGems[gemKey] ?: 0L
        if (p.powerCoins < cost.powerCoins) {
            throw IllegalStateException("Need ${cost.powerCoins} Power Coins to rank up ${moveDef.name}!")
        }
        if (ownedGems < cost.gemAmount) {
            throw IllegalStateException(
                "Need ${cost.gemAmount} ${rangerDef.gemColor.label} ${cost.gemTier.label} Crystals (have $ownedGems). Farm them in Events!",
            )
        }
        val nextGems = p.colorGems.toMutableMap()
        nextGems[gemKey] = max(0L, ownedGems - cost.gemAmount)
        val nextRank = currentRank + 1
        val nextRangers = updateOrAddRanger(snap.rangers, current.rangerId) { r ->
            r.copy(moveRanks = r.moveRanks + (moveSlot.toString() to nextRank.toLong()))
        }
        val nextProfile = applyDailyIncrements(
            p.copy(
                powerCoins = p.powerCoins - cost.powerCoins,
                colorGems = nextGems,
            ),
            mapOf(DailyMissionCategory.HANGAR_ACTION to 1L),
        )
        snap.copy(profile = nextProfile, rangers = nextRangers) to
            "${moveDef.name} ranked up to Rank $nextRank!"
    }

    override suspend fun upgradeRangerWeapon(
        profile: PlayerProfile,
        owned: OwnedRanger,
    ): Result<String> = mutateSnapshot { snap ->
        val p = snap.profile
        val current = snap.rangers.find { it.rangerId == owned.rangerId }
            ?: throw IllegalStateException("Ranger record not found.")
        if (!current.unlocked) throw IllegalStateException("Unlock Ranger first!")
        val rangerDef = GameCatalog.getRanger(current.rangerId)
            ?: throw IllegalArgumentException("Unknown Ranger.")
        val weaponDef = SignatureWeaponCatalog.weaponFor(current.rangerId)
        val currentRank = current.weaponRank.toInt().coerceIn(1, SignatureWeaponCatalog.MAX_WEAPON_RANK)
        val cost = SignatureWeaponCatalog.costForNextRank(currentRank)
            ?: throw IllegalStateException("${weaponDef.name} is already at MAX Rank ${SignatureWeaponCatalog.MAX_WEAPON_RANK}!")
        val gemKey = rangerDef.gemColor.crystalKey(cost.gemTier)
        val ownedGems = p.colorGems[gemKey] ?: 0L
        if (p.powerCoins < cost.powerCoins) {
            throw IllegalStateException("Need ${cost.powerCoins} Power Coins to forge ${weaponDef.name}!")
        }
        if (ownedGems < cost.gemAmount) {
            throw IllegalStateException(
                "Need ${cost.gemAmount} ${rangerDef.gemColor.label} ${cost.gemTier.label} Crystals (have $ownedGems). Farm them in Events or Seasonal Pods!",
            )
        }
        val nextGems = p.colorGems.toMutableMap()
        nextGems[gemKey] = max(0L, ownedGems - cost.gemAmount)
        val nextRank = currentRank + 1
        val nextRangers = updateOrAddRanger(snap.rangers, current.rangerId) { r ->
            r.copy(weaponRank = nextRank.toLong())
        }
        val nextProfile = applyDailyIncrements(
            p.copy(
                powerCoins = p.powerCoins - cost.powerCoins,
                colorGems = nextGems,
            ),
            mapOf(DailyMissionCategory.HANGAR_ACTION to 1L),
        )
        snap.copy(profile = nextProfile, rangers = nextRangers) to
            "${weaponDef.name} forged to Rank $nextRank!"
    }

    override suspend fun updateProfileCustomization(
        profile: PlayerProfile,
        titleId: String,
        plateId: String,
        favoriteRangerId: String,
        insigniaId: String,
    ): Result<Unit> = mutateSnapshot { snap ->
        val cleanTitle = ProfileCatalog.getTitle(titleId).id
        val cleanPlate = ProfileCatalog.getPlate(plateId).id
        val cleanFav = GameCatalog.getRanger(favoriteRangerId)?.id ?: snap.profile.favoriteRangerId.ifBlank { "mmpr_red" }
        val cleanInsignia = if (insigniaId.isBlank()) {
            ""
        } else {
            ProfileCatalog.getInsignia(insigniaId)?.id ?: snap.profile.equippedInsigniaId
        }
        snap.copy(
            profile = snap.profile.copy(
                equippedTitleId = cleanTitle,
                equippedPlateId = cleanPlate,
                equippedInsigniaId = cleanInsignia,
                favoriteRangerId = cleanFav,
            ),
        ) to Unit
    }

    override suspend fun commitMaster(
        profile: PlayerProfile,
        masterId: String,
    ): Result<String> = mutateSnapshot { snap ->
        val domainProfile = snap.profile.toDomain()
        val currentMasterObj = com.example.model.MasterId.fromIdOrNull(snap.profile.activeMasterId)
        val completed = currentMasterObj == null ||
            com.example.model.TerraVentureCatalog.isMasterCompleted(currentMasterObj, domainProfile)
        val targetMaster = com.example.model.TerraVentureCatalog.getMaster(masterId)
        val targetMasterId = targetMaster.id
        if (currentMasterObj != null && currentMasterObj != targetMaster && !completed) {
            throw IllegalStateException("Complete 100% of your current Master's milestones before switching.")
        }
        val committed = (snap.profile.committedMasterIds + targetMasterId).distinct()
        val currentLevels = snap.profile.masterLevels.toMutableMap()
        val currentXp = snap.profile.masterXp.toMutableMap()
        var updatedCompletedIds = snap.profile.completedMasterIds
        if (currentMasterObj != null && completed) {
            updatedCompletedIds = (updatedCompletedIds + currentMasterObj.id).distinct()
            if ((currentLevels[currentMasterObj.id] ?: 0L) < com.example.model.TerraVentureCatalog.MAX_MASTER_LEVEL.toLong()) {
                currentLevels[currentMasterObj.id] = com.example.model.TerraVentureCatalog.MAX_MASTER_LEVEL.toLong()
                currentXp[currentMasterObj.id] = 0L
            }
        }
        if (!currentLevels.containsKey(targetMasterId)) {
            val targetEffective = com.example.model.TerraVentureCatalog.effectiveMasterLevel(targetMaster, domainProfile)
            currentLevels[targetMasterId] = targetEffective.coerceAtLeast(1).toLong()
        }
        snap.copy(
            profile = snap.profile.copy(
                activeMasterId = targetMasterId,
                committedMasterIds = committed,
                completedMasterIds = updatedCompletedIds,
                masterLevels = currentLevels,
                masterXp = currentXp,
            ),
        ) to "Committed to ${targetMaster.masterName}."
    }

    override suspend fun completeMasterChallenge(
        profile: PlayerProfile,
        masterId: String,
        challengeId: String,
    ): Result<String> = mutateSnapshot { snap ->
        val masterObj = com.example.model.MasterId.fromIdOrNull(masterId)
            ?: throw IllegalArgumentException("Unknown Master.")
        val challenge = com.example.model.TerraVentureCatalog.challenges.find { it.id == challengeId && it.masterId == masterObj }
            ?: throw IllegalArgumentException("Challenge not found.")
        val dayKey = com.example.model.TerraVentureCatalog.currentDailyKey()
        val weekKey = com.example.model.TerraVentureCatalog.currentWeeklyKey()
        val liveDomain = snap.profile.toDomain()
        val rejection = com.example.model.TerraVentureCatalog.validateChallengeClaim(
            challenge = challenge,
            profile = liveDomain,
            dayKey = dayKey,
            weekKey = weekKey,
        )
        if (rejection != null) {
            throw IllegalStateException(rejection)
        }
        val completedChallenges = com.example.model.TerraVentureCatalog.recordChallengeClaim(
            completedIds = snap.profile.completedMasterChallengeIds,
            challenge = challenge,
            dayKey = dayKey,
            weekKey = weekKey,
        )
        val ledgerKey = com.example.model.TerraVentureCatalog.challengeLedgerKey(challenge, dayKey, weekKey)
        val nextLedger = SecureRewardClaimEngine.appendToLedger(snap.profile.claimedRewardLedger, listOf(ledgerKey))
        val domainAfterChallenge = liveDomain.copy(
            completedMasterChallengeIds = completedChallenges,
            claimedRewardLedger = nextLedger,
        )
        val outcome = com.example.model.TerraVentureCatalog.applyMasterXp(
            profile = domainAfterChallenge,
            xpDelta = challenge.xpAward,
            extraCompletedChallengeIds = completedChallenges,
        )
        val gemColor = com.example.model.TerraVentureCatalog.gemColorForMaster(masterObj)
        val nextGems = snap.profile.colorGems.toMutableMap()
        if (challenge.rewardColorCrystalAmount > 0L) {
            val gKey = gemColor.crystalKey(com.example.model.GemTier.SMALL)
            nextGems[gKey] = (nextGems[gKey] ?: 0L) + challenge.rewardColorCrystalAmount
        }
        snap.copy(
            profile = snap.profile.copy(
                completedMasterChallengeIds = completedChallenges,
                claimedRewardLedger = nextLedger,
                masterXp = outcome?.newXpMap ?: snap.profile.masterXp,
                masterLevels = outcome?.newLevelsMap ?: snap.profile.masterLevels,
                completedMasterIds = outcome?.newCompletedIds ?: snap.profile.completedMasterIds,
                powerCoins = snap.profile.powerCoins + challenge.rewardCoins.coerceAtLeast(0L),
                morphinCrystals = snap.profile.morphinCrystals + challenge.rewardCrystals.coerceAtLeast(0L),
                upgradeCores = snap.profile.upgradeCores + challenge.rewardUpgradeCores.coerceAtLeast(0L),
                colorGems = nextGems,
            ),
        ) to "Completed ${challenge.title} (${challenge.cadence.badgeLabel})! +${challenge.xpAward} Master XP • +${challenge.rewardCoins} Coins"
    }

    override suspend fun completeTutorial(
        profile: PlayerProfile,
        tutorialId: String,
    ): Result<Unit> = mutateSnapshot { snap ->
        val updated = (snap.profile.completedTutorialIds + tutorialId).distinct()
        snap.copy(profile = snap.profile.copy(completedTutorialIds = updated)) to Unit
    }

    override suspend fun markTutorialSectionVisited(
        profile: PlayerProfile,
        sectionId: String,
    ): Result<Unit> = mutateSnapshot { snap ->
        val updated = (snap.profile.visitedTutorialSections + sectionId).distinct()
        snap.copy(profile = snap.profile.copy(visitedTutorialSections = updated)) to Unit
    }

    override suspend fun updateUserSettings(
        profile: PlayerProfile,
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
    ): Result<Unit> = mutateSnapshot { snap ->
        snap.copy(
            profile = snap.profile.copy(
                settingsBrightness = brightness,
                settingsScreenShake = screenShake,
                settingsMasterVolume = masterVolume,
                settingsMusicVolume = musicVolume,
                settingsSfxVolume = sfxVolume,
                settingsMuted = muted,
                settingsHaptics = haptics,
                settingsReducedFlashes = reducedFlashes,
                settingsNotifications = notifications,
                settingsFontSizeScale = fontSizeScale,
                settingsTextFontFamily = textFontFamily,
            ),
        ) to Unit
    }

    override suspend fun selectMasterFocusNode(
        profile: PlayerProfile,
        masterId: String,
        nodeId: String,
    ): Result<String> = mutateSnapshot { snap ->
        val master = com.example.model.MasterId.fromIdOrNull(masterId)
            ?: throw IllegalArgumentException("Unknown Master.")
        if (!master.matchesId(snap.profile.activeMasterId)) {
            throw IllegalStateException("Only your currently committed Master's Focus Tree can be active.")
        }
        val node = com.example.model.TerraVentureCatalog.findFocusNode(master, nodeId)
            ?: throw IllegalArgumentException("Focus node not found.")
        val currentLvl = com.example.model.TerraVentureCatalog.effectiveMasterLevel(master, snap.profile.toDomain())
        if (currentLvl < node.requiredLevel) {
            throw IllegalStateException("Reach ${master.masterName} Level ${node.requiredLevel} to unlock ${node.title}.")
        }
        val newNodes = snap.profile.activeMasterFocusNodes.toMutableMap().apply { put(master.id, nodeId) }
        snap.copy(
            profile = snap.profile.copy(activeMasterFocusNodes = newNodes),
        ) to "${node.title} Focus Passive active!"
    }

    override suspend fun claimMasterReward(
        profile: PlayerProfile,
        masterId: String,
        rewardId: String,
    ): Result<String> = mutateSnapshot { snap ->
        val domainProfile = snap.profile.toDomain()
        val masterObj = com.example.model.MasterId.fromIdOrNull(masterId)
            ?: throw IllegalArgumentException("Unknown Master.")
        val canonicalMasterId = masterObj.id
        val rewards = com.example.model.TerraVentureCatalog.rewardsByMaster[masterObj].orEmpty()
        val reward = rewards.find { it.id == rewardId }
            ?: throw IllegalArgumentException("Reward not found.")
        val dayKey = com.example.model.TerraVentureCatalog.currentDailyKey()
        val weekKey = com.example.model.TerraVentureCatalog.currentWeeklyKey()
        val isComplete = com.example.model.TerraVentureCatalog.isMasterCompleted(masterObj, domainProfile, dayKey, weekKey)
        val isUnlocked = com.example.model.TerraVentureCatalog.isRewardUnlocked(reward, domainProfile, dayKey, weekKey)
        if (!isUnlocked) {
            if (reward.isLegacy) {
                throw IllegalStateException("Achieve 100% Master Completion to claim Legacy Capstone.")
            } else {
                throw IllegalStateException("Reach Master Level ${reward.requiredLevel} to unlock this reward.")
            }
        }
        val ledgerKey = com.example.model.TerraVentureCatalog.rewardLedgerKey(rewardId)
        if (rewardId in snap.profile.claimedMasterRewardIds || ledgerKey in snap.profile.claimedRewardLedger) {
            throw IllegalStateException("${reward.title} has already been claimed.")
        }
        val newClaimed = (snap.profile.claimedMasterRewardIds + rewardId).distinct()
        val nextLedger = SecureRewardClaimEngine.appendToLedger(snap.profile.claimedRewardLedger, listOf(ledgerKey))

        var updatedRangers = snap.rangers
        var updatedZords = snap.zords
        var updatedCosmetics = snap.profile.unlockedCosmeticIds
        var updatedMachineWeapons = snap.profile.unlockedMachineWeaponIds
        val updatedLevels = snap.profile.masterLevels.toMutableMap()
        val updatedXp = snap.profile.masterXp.toMutableMap()
        var updatedCompletedIds = snap.profile.completedMasterIds
        if (isComplete) {
            updatedCompletedIds = (updatedCompletedIds + canonicalMasterId).distinct()
            if ((updatedLevels[canonicalMasterId] ?: 0L) < com.example.model.TerraVentureCatalog.MAX_MASTER_LEVEL.toLong()) {
                updatedLevels[canonicalMasterId] = com.example.model.TerraVentureCatalog.MAX_MASTER_LEVEL.toLong()
                updatedXp[canonicalMasterId] = 0L
            }
        }
        val weaponRewardIds = rewards.filter { it.category == com.example.model.MasterRewardCategory.WEAPON }.map { it.id }.toSet()
        val hasWeaponBlueprint = weaponRewardIds.any { it in newClaimed }

        if (reward.isExclusiveRanger && GameCatalog.getRanger(reward.targetId) != null) {
            val rangerId = reward.targetId
            val minWeaponRank = if (hasWeaponBlueprint) 2L else 1L
            updatedRangers = snap.rangers.map { r ->
                if (r.rangerId == rangerId) {
                    r.copy(
                        unlocked = true,
                        shards = r.shards + 20L,
                        weaponRank = maxOf(r.weaponRank, minWeaponRank),
                    )
                } else {
                    r
                }
            }
            if (updatedRangers.none { it.rangerId == rangerId }) {
                updatedRangers = updatedRangers + OfflineRangerDto(
                    rangerId = rangerId,
                    unlocked = true,
                    shards = 20L,
                    weaponRank = minWeaponRank,
                )
            }
        }
        if (reward.isExclusiveZord && GameCatalog.getZord(reward.targetId) != null) {
            val zordId = reward.targetId
            updatedZords = snap.zords.map { z ->
                if (z.zordId == zordId) z.copy(unlocked = true, shards = z.shards + 25L) else z
            }
            if (updatedZords.none { it.zordId == zordId }) {
                updatedZords = updatedZords + OfflineZordDto(zordId, unlocked = true, shards = 25L)
            }
        }
        if (reward.category == com.example.model.MasterRewardCategory.WEAPON) {
            if (reward.targetId.isNotBlank()) {
                updatedCosmetics = (updatedCosmetics + reward.targetId).distinct()
            }
            val pairedRangerId = masterObj.proposedRangerId
            if (GameCatalog.getRanger(pairedRangerId) != null) {
                updatedRangers = updatedRangers.map { r ->
                    if (r.rangerId == pairedRangerId && r.unlocked) {
                        r.copy(weaponRank = (r.weaponRank + 1L).coerceAtMost(10L))
                    } else {
                        r
                    }
                }
            }
        }
        if (reward.isMasteredWeapon) {
            val mwId = reward.masteredWeaponId.ifBlank { reward.targetId }
            if (mwId.isNotBlank()) {
                updatedMachineWeapons = (updatedMachineWeapons + mwId).distinct()
                updatedCosmetics = (updatedCosmetics + mwId).distinct()
            }
        }
        if (reward.isMasterVfx) {
            val vfxId = reward.vfxCosmeticId.ifBlank { reward.targetId }
            if (vfxId.isNotBlank()) {
                updatedCosmetics = (updatedCosmetics + vfxId).distinct()
            }
        }
        if (reward.category == com.example.model.MasterRewardCategory.TITLE ||
            reward.category == com.example.model.MasterRewardCategory.INSIGNIA ||
            reward.category == com.example.model.MasterRewardCategory.LEGACY ||
            reward.category == com.example.model.MasterRewardCategory.COSMETIC
        ) {
            if (reward.targetId.isNotBlank()) {
                updatedCosmetics = (updatedCosmetics + reward.targetId).distinct()
            }
        }

        val p = snap.profile
        val nextGems = p.colorGems.toMutableMap()
        val nextMaterials = p.zordMaterials.toMutableMap()
        val cColor = reward.crystalPackColor
        if (cColor != null && reward.crystalPackAmount > 0L) {
            val gKey = cColor.crystalKey(reward.crystalPackTier)
            nextGems[gKey] = (nextGems[gKey] ?: 0L) + reward.crystalPackAmount
        }
        reward.zordMaterials.forEach { (matKey, amt) ->
            if (amt > 0L) {
                nextMaterials[matKey] = (nextMaterials[matKey] ?: 0L) + amt
            }
        }

        snap.copy(
            profile = p.copy(
                claimedMasterRewardIds = newClaimed,
                claimedRewardLedger = nextLedger,
                unlockedCosmeticIds = updatedCosmetics,
                unlockedMachineWeaponIds = updatedMachineWeapons,
                completedMasterIds = updatedCompletedIds,
                masterLevels = updatedLevels,
                masterXp = updatedXp,
                powerCoins = p.powerCoins + reward.powerCoins,
                morphinCrystals = p.morphinCrystals + reward.morphinCrystals,
                gridCreds = p.gridCreds + reward.gridCreds,
                upgradeCores = p.upgradeCores + reward.upgradeCores,
                zordAlloys = p.zordAlloys + reward.zordAlloys,
                supplyKeys = p.supplyKeys + reward.supplyKeys,
                colorGems = nextGems,
                zordMaterials = nextMaterials,
            ),
            rangers = updatedRangers,
            zords = updatedZords,
        ) to "Claimed ${reward.title}!"
    }

    override suspend fun unlockOrUpgradeZord(
        profile: PlayerProfile,
        owned: OwnedZord,
        unlockShardsCost: Int,
        mode: String,
    ): Result<Unit> = mutateSnapshot { snap ->
        val p = snap.profile
        val current = snap.zords.find { it.zordId == owned.zordId }
            ?: throw IllegalStateException("Zord record not found.")
        when (mode) {
            "unlock" -> {
                if (EarthPrimeCampaignCatalog.isAct3ReservedZord(current.zordId)) {
                    throw IllegalStateException("Reserved for the Astro Megaship Event (unlocked by completing Campaign Act III).")
                }
                com.example.model.TerraVentureCatalog.exclusiveMasterSourceForZord(current.zordId)?.let { src ->
                    throw IllegalStateException("Exclusive to ${src.master.masterName} in Terra Venture (unlocks at Master Level ${src.reward.requiredLevel}).")
                }
                if (current.shards < unlockShardsCost) {
                    throw IllegalStateException("Need $unlockShardsCost Zord Shards to assemble!")
                }
                val nextZords = updateOrAddZord(snap.zords, current.zordId) {
                    it.copy(unlocked = true, shards = it.shards - unlockShardsCost)
                }
                snap.copy(zords = nextZords) to Unit
            }
            "level" -> {
                val cost = if (!current.unlocked) null else ZordMasteryCatalog.rankUpgradeCost(current.level.toInt())
                if (cost == null) {
                    throw IllegalStateException("Zord is locked or already at MAX Rank ${ZordMasteryCatalog.MAX_ZORD_RANK}!")
                }
                if (p.zordAlloys < cost.xazordCrystals || p.powerCoins < cost.powerCoins) {
                    throw IllegalStateException("Need ${cost.xazordCrystals} Zord Alloys & ${cost.powerCoins} Coins")
                }
                val nextZords = updateOrAddZord(snap.zords, current.zordId) { it.copy(level = it.level + 1L) }
                val nextProfile = applyDailyIncrements(
                    p.copy(zordAlloys = p.zordAlloys - cost.xazordCrystals, powerCoins = p.powerCoins - cost.powerCoins),
                    mapOf(DailyMissionCategory.HANGAR_ACTION to 1L),
                )
                snap.copy(profile = nextProfile, zords = nextZords) to Unit
            }
            else -> {
                val upgradeKind = ZordUpgradeKind.entries.find { it.modeKey == mode } ?: ZordUpgradeKind.CHASSIS_ARMOR
                val zordDef = GameCatalog.getZord(current.zordId)
                    ?: throw IllegalArgumentException("Unknown Zord")
                val domainProfile = p.toDomain()
                val domainOwned = current.toDomain()
                val preview = ZordMaterialCatalog.buildUpgradePreview(
                    def = zordDef,
                    owned = domainOwned,
                    profile = domainProfile,
                    squadIds = domainProfile.squadIds,
                    kind = upgradeKind,
                )
                if (!preview.available) {
                    throw IllegalStateException(preview.reasonIfUnavailable ?: "Upgrade unavailable")
                }
                if (!preview.canAfford) {
                    val missingParts = buildList {
                        if (p.powerCoins < preview.requiredCoins) add("${preview.requiredCoins} Coins")
                        if (p.upgradeCores < preview.requiredCores) add("${preview.requiredCores} Cores")
                        preview.requiredMaterials.forEach { (mat, req) ->
                            if ((preview.ownedMaterials[mat] ?: 0L) < req) add("$req ${mat.code}")
                        }
                    }
                    throw IllegalStateException("Need ${missingParts.joinToString(" + ")}")
                }
                val nextZords = updateOrAddZord(snap.zords, current.zordId) { z ->
                    when (upgradeKind) {
                        ZordUpgradeKind.REACTOR_OVERCLOCK -> z.copy(reactorTier = z.reactorTier + 1L)
                        ZordUpgradeKind.CHASSIS_ARMOR -> z.copy(chassisTier = z.chassisTier + 1L)
                        ZordUpgradeKind.INFUSE_X -> {
                            val cur = ZordMaterialCatalog.infusionCount(domainOwned, ZordMaterialId.X)
                            z.copy(passiveRanks = z.passiveRanks + ("inf_x" to (cur + 1L)))
                        }
                        ZordUpgradeKind.INFUSE_Y -> {
                            val cur = ZordMaterialCatalog.infusionCount(domainOwned, ZordMaterialId.Y)
                            z.copy(passiveRanks = z.passiveRanks + ("inf_y" to (cur + 1L)))
                        }
                        ZordUpgradeKind.INFUSE_Z -> {
                            val cur = ZordMaterialCatalog.infusionCount(domainOwned, ZordMaterialId.Z)
                            z.copy(passiveRanks = z.passiveRanks + ("inf_z" to (cur + 1L)))
                        }
                        ZordUpgradeKind.RANK_UP -> z
                    }
                }
                val nextMats = p.zordMaterials.toMutableMap()
                var nextAlloys = p.zordAlloys
                preview.requiredMaterials.forEach { (mat, req) ->
                    if (mat == ZordMaterialId.X_A) {
                        nextAlloys = max(0L, nextAlloys - req)
                    } else {
                        nextMats[mat.key] = max(0L, (nextMats[mat.key] ?: 0L) - req)
                    }
                }
                val nextProfile = applyDailyIncrements(
                    p.copy(
                        powerCoins = max(0L, p.powerCoins - preview.requiredCoins),
                        upgradeCores = max(0L, p.upgradeCores - preview.requiredCores),
                        zordAlloys = nextAlloys,
                        zordMaterials = nextMats,
                    ),
                    mapOf(DailyMissionCategory.HANGAR_ACTION to 1L),
                )
                snap.copy(profile = nextProfile, zords = nextZords) to Unit
            }
        }
    }

    override suspend fun upgradeZordStar(
        profile: PlayerProfile,
        owned: OwnedZord,
    ): Result<String> = mutateSnapshot { snap ->
        val p = snap.profile
        val current = snap.zords.find { it.zordId == owned.zordId }
            ?: throw IllegalStateException("Zord record not found.")
        if (!current.unlocked) throw IllegalStateException("Unlock or assemble this Zord first!")
        val currentDomain = current.toDomain()
        val cost = ZordStarAndPrestigeCatalog.nextStarUpgradeCost(currentDomain)
            ?: throw IllegalStateException("Max ${ZordStarAndPrestigeCatalog.MAX_STARS}★ reached! Ready for Prestige.")
        val zordName = GameCatalog.getZord(current.zordId)?.name ?: "Zord"
        if (current.shards < cost.requiredShards) {
            throw IllegalStateException("Need ${cost.requiredShards} $zordName Shards to promote to ${cost.toStars}★ (have ${current.shards}).")
        }
        if (p.powerCoins < cost.requiredCoins) {
            throw IllegalStateException("Need ${cost.requiredCoins} Power Coins to promote $zordName to ${cost.toStars}★!")
        }
        val nextZords = updateOrAddZord(snap.zords, current.zordId) { z ->
            z.copy(
                stars = cost.toStars.toLong(),
                shards = max(0L, z.shards - cost.requiredShards),
            )
        }
        val nextProfile = applyDailyIncrements(
            p.copy(powerCoins = max(0L, p.powerCoins - cost.requiredCoins)),
            mapOf(DailyMissionCategory.HANGAR_ACTION to 1L),
        )
        snap.copy(profile = nextProfile, zords = nextZords) to
            "$zordName promoted to ${cost.toStars}★!"
    }

    override suspend fun prestigeZord(
        profile: PlayerProfile,
        owned: OwnedZord,
    ): Result<String> = mutateSnapshot { snap ->
        val p = snap.profile
        val current = snap.zords.find { it.zordId == owned.zordId }
            ?: throw IllegalStateException("Zord record not found.")
        val currentDomain = current.toDomain()
        val zordName = GameCatalog.getZord(current.zordId)?.name ?: "Zord"
        if (!ZordStarAndPrestigeCatalog.canPrestige(currentDomain)) {
            throw IllegalStateException("Reach ${ZordStarAndPrestigeCatalog.MAX_STARS}★ on $zordName before activating Prestige!")
        }
        val coinCost = ZordStarAndPrestigeCatalog.prestigeCostCoins(currentDomain)
        if (p.powerCoins < coinCost) {
            throw IllegalStateException("Need $coinCost Power Coins to Prestige $zordName!")
        }
        val nextPrestige = ZordStarAndPrestigeCatalog.effectivePrestige(currentDomain) + 1
        val nextZords = updateOrAddZord(snap.zords, current.zordId) { z ->
            z.copy(
                stars = ZordStarAndPrestigeCatalog.MIN_STARS.toLong(),
                prestigeLevel = nextPrestige.toLong(),
            )
        }
        val nextProfile = applyDailyIncrements(
            p.copy(powerCoins = max(0L, p.powerCoins - coinCost)),
            mapOf(DailyMissionCategory.HANGAR_ACTION to 1L),
        )
        val badge = ZordStarAndPrestigeCatalog.prestigeBadgeText(nextPrestige)
        snap.copy(profile = nextProfile, zords = nextZords) to
            "$zordName ascended to $badge! Stars reset to 1★ with permanent Prestige stat scaling!"
    }

    override suspend fun upgradeZordPassive(
        profile: PlayerProfile,
        owned: OwnedZord,
        passiveSlot: Int,
    ): Result<String> = mutateSnapshot { snap ->
        val p = snap.profile
        val current = snap.zords.find { it.zordId == owned.zordId }
            ?: throw IllegalStateException("Zord record not found.")
        if (!current.unlocked) throw IllegalStateException("Assemble this Zord first!")
        val passiveDef = ZordMasteryCatalog.passivesFor(current.zordId).getOrNull(passiveSlot)
            ?: throw IllegalArgumentException("Invalid Zord passive slot.")
        if (current.level < passiveDef.unlockRank.toLong()) {
            throw IllegalStateException("Reach Zord Rank ${passiveDef.unlockRank} to unlock ${passiveDef.name}!")
        }
        val currentDomain = current.toDomain()
        val currentTier = ZordMasteryCatalog.passiveTier(currentDomain, passiveSlot)
        val cost = ZordMasteryCatalog.passiveUpgradeXazordCost(currentTier)
            ?: throw IllegalStateException("${passiveDef.name} is already at MAX Tier ${ZordMasteryCatalog.MAX_PASSIVE_TIER}!")
        if (p.zordAlloys < cost) {
            throw IllegalStateException("Need $cost Zord Alloys to enhance ${passiveDef.name} (have ${p.zordAlloys}).")
        }
        val nextTier = currentTier + 1
        val nextZords = updateOrAddZord(snap.zords, current.zordId) { z ->
            z.copy(passiveRanks = z.passiveRanks + (passiveSlot.toString() to nextTier.toLong()))
        }
        val nextProfile = applyDailyIncrements(
            p.copy(zordAlloys = max(0L, p.zordAlloys - cost)),
            mapOf(DailyMissionCategory.HANGAR_ACTION to 1L),
        )
        snap.copy(profile = nextProfile, zords = nextZords) to
            "${passiveDef.name} empowered to Tier $nextTier!"
    }

    override suspend fun upgradeZordComponent(
        profile: PlayerProfile,
        owned: OwnedZord,
        componentId: String,
    ): Result<String> = mutateSnapshot { snap ->
        val p = snap.profile
        val domainProfile = p.toDomain()
        val current = snap.zords.find { it.zordId == owned.zordId }
            ?: throw IllegalStateException("Zord record not found.")
        if (!current.unlocked) throw IllegalStateException("Assemble this Zord first!")
        val currentDomain = current.toDomain()
        val preview = ZordComponentCatalog.previewComponentUpgrade(current.zordId, componentId, currentDomain, domainProfile)
            ?: throw IllegalArgumentException("Unknown Zord component.")
        if (preview.isMaxed) {
            throw IllegalStateException("${preview.component.name} is already at MAX Level ${preview.component.maxLevel}!")
        }
        if (!preview.canAfford) {
            val missing = buildList {
                if (p.powerCoins < preview.requiredCoins) add("${preview.requiredCoins} Coins")
                if (p.upgradeCores < preview.requiredCores) add("${preview.requiredCores} Cores")
                preview.requiredMaterials.forEach { (mat, req) ->
                    if ((preview.ownedMaterials[mat] ?: 0L) < req) add("$req ${mat.code}")
                }
            }
            throw IllegalStateException("Need ${missing.joinToString(" + ")}")
        }
        val nextZords = updateOrAddZord(snap.zords, current.zordId) { z ->
            z.copy(componentLevels = z.componentLevels + (componentId to preview.nextLevel.toLong()))
        }
        val nextMats = p.zordMaterials.toMutableMap()
        var nextAlloys = p.zordAlloys
        preview.requiredMaterials.forEach { (mat, req) ->
            if (mat == ZordMaterialId.X_A) {
                nextAlloys = max(0L, nextAlloys - req)
            } else {
                nextMats[mat.key] = max(0L, (nextMats[mat.key] ?: 0L) - req)
            }
        }
        val nextProfile = applyDailyIncrements(
            p.copy(
                powerCoins = max(0L, p.powerCoins - preview.requiredCoins),
                upgradeCores = max(0L, p.upgradeCores - preview.requiredCores),
                zordAlloys = nextAlloys,
                zordMaterials = nextMats,
            ),
            mapOf(DailyMissionCategory.HANGAR_ACTION to 1L),
        )
        snap.copy(profile = nextProfile, zords = nextZords) to
            "${preview.component.name} upgraded to Lv.${preview.nextLevel}!"
    }

    override suspend fun setActiveCombinedZord(
        combinedZordId: String,
        ownedZords: List<OwnedZord>,
    ): Result<String> = mutateSnapshot { snap ->
        if (combinedZordId.isBlank()) {
            snap.copy(profile = snap.profile.copy(activeCombinedZordId = "")) to
                "Switched back to individual Active Zord."
        } else {
            val combo = ZordCombinationCatalog.getCombination(combinedZordId)
                ?: throw IllegalArgumentException("Unknown Zord Combination.")
            val domainZords = snap.zords.map { it.toDomain() }
            if (!ZordCombinationCatalog.isCombinationEligible(combo, domainZords)) {
                throw IllegalStateException("Both compatible Zords must reach Rank ${combo.requiredRank} to unlock ${combo.name}!")
            }
            snap.copy(profile = snap.profile.copy(activeCombinedZordId = combo.id)) to
                "${combo.name} Combined Form engaged for combat!"
        }
    }

    override suspend fun setActiveSeasonPass(profile: PlayerProfile, trackId: SeasonPassTrackId): Result<Unit> =
        mutateSnapshot { snap ->
            val p = snap.profile
            val nextXpMap = p.passXpByTrack.toMutableMap()
            if (!nextXpMap.containsKey(SeasonPassTrackId.GENERAL.id)) {
                nextXpMap[SeasonPassTrackId.GENERAL.id] = p.passXp.coerceAtLeast(0L)
            }
            snap.copy(
                profile = p.copy(
                    activeSeasonPassId = trackId.id,
                    passXpByTrack = nextXpMap,
                ),
            ) to Unit
        }

    override suspend fun claimFreePassRank(
        profile: PlayerProfile,
        rank: Int,
        trackId: SeasonPassTrackId,
    ): Result<String> {
        val rankDef = BattlePassCatalog.ranksForTrack(trackId).find { it.rank == rank }
            ?: return Result.failure(IllegalArgumentException("Invalid Season Pass rank"))
        return mutateSnapshot { snap ->
            val p = snap.profile
            val domain = p.toDomain()
            val validation = com.example.model.SecureRewardClaimEngine.validateSeasonPassRankClaim(domain, trackId, rank)
            val claimId = when (validation) {
                is com.example.model.SecureRewardClaimEngine.ClaimValidationResult.Eligible -> validation.claimId
                is com.example.model.SecureRewardClaimEngine.ClaimValidationResult.Rejected ->
                    throw IllegalStateException(validation.reason)
            }
            val key = trackId.rankClaimKey(rank)
            val updatedSuits = if (!rankDef.suitFormId.isNullOrBlank() && rankDef.suitFormId !in p.unlockedSuitIds) {
                (p.unlockedSuitIds + rankDef.suitFormId).distinct().take(150)
            } else {
                p.unlockedSuitIds
            }
            val updatedCosmetics = if (!rankDef.cosmeticId.isNullOrBlank() && rankDef.cosmeticId !in p.unlockedCosmeticIds) {
                (p.unlockedCosmeticIds + rankDef.cosmeticId).distinct().take(120)
            } else {
                p.unlockedCosmeticIds
            }
            val nextMats = p.zordMaterials.toMutableMap()
            if (rankDef.materialX > 0) nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + rankDef.materialX
            if (rankDef.materialY > 0) nextMats[ZordMaterialId.Y.key] = (nextMats[ZordMaterialId.Y.key] ?: 0L) + rankDef.materialY
            if (rankDef.materialZ > 0) nextMats[ZordMaterialId.Z.key] = (nextMats[ZordMaterialId.Z.key] ?: 0L) + rankDef.materialZ

            val nextGems = p.colorGems.toMutableMap()
            if (rankDef.gemColor != null && rankDef.gemTier != null && rankDef.gemAmount > 0) {
                val gKey = rankDef.gemColor.crystalKey(rankDef.gemTier)
                nextGems[gKey] = (nextGems[gKey] ?: 0L) + rankDef.gemAmount.toLong()
            }

            val nextProfile = p.copy(
                claimedPassTiers = (p.claimedPassTiers + key).distinct(),
                claimedRewardLedger = com.example.model.SecureRewardClaimEngine.appendToLedger(p.claimedRewardLedger, listOf(claimId)),
                powerCoins = p.powerCoins + rankDef.powerCoins,
                morphinCrystals = p.morphinCrystals + rankDef.morphinCrystals,
                supplyKeys = p.supplyKeys + rankDef.supplyKeys,
                upgradeCores = p.upgradeCores + rankDef.upgradeCores,
                zordAlloys = p.zordAlloys + rankDef.zordAlloys,
                zordMaterials = nextMats,
                colorGems = nextGems,
                gridCreds = p.gridCreds + rankDef.gridCreds,
                unlockedSuitIds = updatedSuits,
                unlockedCosmeticIds = updatedCosmetics,
            )
            var nextRangers = snap.rangers
            var nextZords = snap.zords
            if (!rankDef.shardTargetId.isNullOrBlank() && rankDef.shardAmount > 0) {
                if (rankDef.isZordShard) {
                    nextZords = updateOrAddZord(nextZords, rankDef.shardTargetId) {
                        it.copy(shards = it.shards + rankDef.shardAmount)
                    }
                } else {
                    nextRangers = updateOrAddRanger(nextRangers, rankDef.shardTargetId) {
                        it.copy(shards = it.shards + rankDef.shardAmount)
                    }
                }
            }
            if (!rankDef.unlockRangerId.isNullOrBlank()) {
                val alreadyUnlocked = nextRangers.find { it.rangerId == rankDef.unlockRangerId }?.unlocked == true
                if (!alreadyUnlocked) {
                    nextRangers = updateOrAddRanger(nextRangers, rankDef.unlockRangerId) {
                        it.copy(unlocked = true, level = 1L, stars = 1L, prestigeLevel = 0L)
                    }
                }
            }
            if (!rankDef.unlockZordId.isNullOrBlank()) {
                val alreadyUnlocked = nextZords.find { it.zordId == rankDef.unlockZordId }?.unlocked == true
                if (!alreadyUnlocked) {
                    nextZords = updateOrAddZord(nextZords, rankDef.unlockZordId) {
                        it.copy(
                            unlocked = true,
                            level = max(it.level, 1L),
                            stars = max(it.stars, 1L),
                        )
                    }
                }
            }
            snap.copy(profile = nextProfile, rangers = nextRangers, zords = nextZords) to rankDef.title
        }
    }

    override suspend fun claimPrestigeCredRank(
        profile: PlayerProfile,
        trackId: SeasonPassTrackId,
    ): Result<Int> = mutateSnapshot { snap ->
        val p = snap.profile
        val domain = p.toDomain()
        val trackXp = BattlePassCatalog.xpForTrack(domain, trackId)
        val status = BattlePassCatalog.prestigeStatus(trackXp, p.claimedPassTiers, trackId)
        val nextRank = status.nextClaimableRank
            ?: throw IllegalStateException("Earn more Standing beyond Rank ${BattlePassCatalog.MAX_BASE_RANK} to unlock Prestige Grid Creds!")
        if (p.claimedPassTiers.size >= 2500) {
            throw IllegalStateException("Max season Prestige ranks claimed!")
        }
        val key = trackId.prestigeClaimKey(nextRank)
        val nextProfile = p.copy(
            claimedPassTiers = (p.claimedPassTiers + key).take(2500),
            gridCreds = p.gridCreds + status.credRewardPerRank,
        )
        snap.copy(profile = nextProfile) to nextRank
    }

    override suspend fun claimAllPassRewards(
        profile: PlayerProfile,
        trackId: SeasonPassTrackId,
    ): Result<String> = mutateSnapshot { snap ->
        val p = snap.profile
        val domain = p.toDomain()
        val remainingCap = (2500 - p.claimedPassTiers.size).coerceAtLeast(0)
        if (remainingCap <= 0) {
            throw IllegalStateException("Max season pass claim entries reached!")
        }
        val claimableBase = BattlePassCatalog.claimableBaseRanksForTrack(domain, trackId).take(remainingCap)
        val remainingAfterBase = (remainingCap - claimableBase.size).coerceAtLeast(0)
        val claimablePrestige = BattlePassCatalog.claimablePrestigeRanksForTrack(domain, trackId).take(remainingAfterBase)
        if (claimableBase.isEmpty() && claimablePrestige.isEmpty()) {
            throw IllegalStateException("No unlocked rewards available to claim on ${trackId.shortLabel}!")
        }

        val addedKeys = mutableListOf<String>()
        var coinsDelta = 0L
        var crystalsDelta = 0L
        var keysDelta = 0L
        var coresDelta = 0L
        var alloysDelta = 0L
        var credsDelta = 0L
        val nextMats = p.zordMaterials.toMutableMap()
        val nextGems = p.colorGems.toMutableMap()
        val nextSuits = p.unlockedSuitIds.toMutableList()
        val nextCosmetics = p.unlockedCosmeticIds.toMutableList()
        var nextRangers = snap.rangers
        var nextZords = snap.zords
        var totalShardsGranted = 0
        var unlockedRangerTitle: String? = null

        for (rankDef in claimableBase) {
            addedKeys += trackId.rankClaimKey(rankDef.rank)
            coinsDelta += rankDef.powerCoins
            crystalsDelta += rankDef.morphinCrystals
            keysDelta += rankDef.supplyKeys
            coresDelta += rankDef.upgradeCores
            alloysDelta += rankDef.zordAlloys
            credsDelta += rankDef.gridCreds
            if (rankDef.materialX > 0) nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + rankDef.materialX
            if (rankDef.materialY > 0) nextMats[ZordMaterialId.Y.key] = (nextMats[ZordMaterialId.Y.key] ?: 0L) + rankDef.materialY
            if (rankDef.materialZ > 0) nextMats[ZordMaterialId.Z.key] = (nextMats[ZordMaterialId.Z.key] ?: 0L) + rankDef.materialZ
            if (rankDef.gemColor != null && rankDef.gemTier != null && rankDef.gemAmount > 0) {
                val gKey = rankDef.gemColor.crystalKey(rankDef.gemTier)
                nextGems[gKey] = (nextGems[gKey] ?: 0L) + rankDef.gemAmount.toLong()
            }
            if (!rankDef.suitFormId.isNullOrBlank() && rankDef.suitFormId !in nextSuits) {
                nextSuits += rankDef.suitFormId
            }
            if (!rankDef.cosmeticId.isNullOrBlank() && rankDef.cosmeticId !in nextCosmetics) {
                nextCosmetics += rankDef.cosmeticId
            }
            if (!rankDef.shardTargetId.isNullOrBlank() && rankDef.shardAmount > 0) {
                totalShardsGranted += rankDef.shardAmount
                if (rankDef.isZordShard) {
                    nextZords = updateOrAddZord(nextZords, rankDef.shardTargetId) {
                        it.copy(shards = it.shards + rankDef.shardAmount)
                    }
                } else {
                    nextRangers = updateOrAddRanger(nextRangers, rankDef.shardTargetId) {
                        it.copy(shards = it.shards + rankDef.shardAmount)
                    }
                }
            }
            if (!rankDef.unlockRangerId.isNullOrBlank()) {
                val alreadyUnlocked = nextRangers.find { it.rangerId == rankDef.unlockRangerId }?.unlocked == true
                if (!alreadyUnlocked) {
                    nextRangers = updateOrAddRanger(nextRangers, rankDef.unlockRangerId) {
                        it.copy(unlocked = true, level = 1L, stars = 1L, prestigeLevel = 0L)
                    }
                    unlockedRangerTitle = GameCatalog.getRanger(rankDef.unlockRangerId)?.title ?: rankDef.unlockRangerId
                }
            }
            if (!rankDef.unlockZordId.isNullOrBlank()) {
                val alreadyUnlocked = nextZords.find { it.zordId == rankDef.unlockZordId }?.unlocked == true
                if (!alreadyUnlocked) {
                    nextZords = updateOrAddZord(nextZords, rankDef.unlockZordId) {
                        it.copy(
                            unlocked = true,
                            level = max(it.level, 1L),
                            stars = max(it.stars, 1L),
                        )
                    }
                }
            }
        }

        val prestigeCredPerRank = BattlePassCatalog.PRESTIGE_CRED_REWARD
        for (pRank in claimablePrestige) {
            addedKeys += trackId.prestigeClaimKey(pRank)
            credsDelta += prestigeCredPerRank
        }

        val nextProfile = p.copy(
            claimedPassTiers = (p.claimedPassTiers + addedKeys).distinct().take(2500),
            powerCoins = p.powerCoins + coinsDelta,
            morphinCrystals = p.morphinCrystals + crystalsDelta,
            supplyKeys = p.supplyKeys + keysDelta,
            upgradeCores = p.upgradeCores + coresDelta,
            zordAlloys = p.zordAlloys + alloysDelta,
            zordMaterials = nextMats,
            colorGems = nextGems,
            gridCreds = p.gridCreds + credsDelta,
            unlockedSuitIds = nextSuits.distinct().take(150),
            unlockedCosmeticIds = nextCosmetics.distinct().take(120),
        )

        val parts = buildList {
            if (claimableBase.isNotEmpty()) add("${claimableBase.size} Rank${if (claimableBase.size == 1) "" else "s"}")
            if (claimablePrestige.isNotEmpty()) add("${claimablePrestige.size} Prestige Rank${if (claimablePrestige.size == 1) "" else "s"}")
            if (coinsDelta > 0) add("+$coinsDelta Coins")
            if (crystalsDelta > 0) add("+$crystalsDelta Crystals")
            if (credsDelta > 0) add("+$credsDelta Grid Creds")
            if (totalShardsGranted > 0) add("+$totalShardsGranted Shards")
            if (unlockedRangerTitle != null) add("Unlocked $unlockedRangerTitle!")
        }
        val summary = "Claimed All (${trackId.shortLabel}): ${parts.joinToString(" • ")}"
        snap.copy(profile = nextProfile, rangers = nextRangers, zords = nextZords) to summary
    }

    override suspend fun claimSeasonPassBattlizerSelection(
        profile: PlayerProfile,
        trackId: SeasonPassTrackId,
        battlizerId: String,
    ): Result<String> = mutateSnapshot { snap ->
        val p = snap.profile
        val domain = p.toDomain()
        val selectionDef = com.example.model.ColorSeasonPassCatalog.battlizerSelectionFor(trackId)
            ?: throw IllegalArgumentException("This pass does not have a Battlizer Selection reward.")
        if (!com.example.model.ColorSeasonPassCatalog.isSelectionUnlocked(domain, trackId)) {
            throw IllegalStateException("Reach Rank ${selectionDef.requiredRank} on ${trackId.title} to unlock the Battlizer Selection!")
        }
        if (p.claimedBattlizerSelections.containsKey(trackId.id)) {
            throw IllegalStateException("Battlizer Selection for ${trackId.title} has already been claimed.")
        }
        val chosenSlot = selectionDef.implementedSlots.find { it.battlizerId == battlizerId }
            ?: throw IllegalStateException("This Battlizer slot is reserved for a future release and cannot be claimed yet.")
        val nextSelections = p.claimedBattlizerSelections.toMutableMap().apply {
            put(trackId.id, chosenSlot.battlizerId)
        }
        val nextSuits = (p.unlockedSuitIds + chosenSlot.battlizerId).distinct().take(200)
        snap.copy(
            profile = p.copy(
                claimedBattlizerSelections = nextSelections,
                unlockedSuitIds = nextSuits,
            ),
        ) to "Unlocked ${chosenSlot.title} exclusively from ${trackId.title}!"
    }

    override suspend fun claimPassAct(
        profile: PlayerProfile,
        actId: String,
        rangers: List<OwnedRanger>,
        zords: List<OwnedZord>,
    ): Result<Int> {
        val act = BattlePassCatalog.acts.find { it.id == actId }
            ?: return Result.failure(IllegalArgumentException("Unknown Season Pass Challenge"))
        return mutateSnapshot { snap ->
            val domainProfile = snap.profile.toDomain()
            val domainRangers = snap.rangers.map { it.toDomain() }
            val domainZords = snap.zords.map { it.toDomain() }
            val progress = BattlePassCatalog.evaluateActProgress(act, domainProfile, domainRangers, domainZords)
            if (progress.isClaimed) throw IllegalStateException("Challenge already claimed!")
            if (!progress.isCompleted) {
                throw IllegalStateException("Complete objective (${progress.currentCount}/${progress.targetCount}) first!")
            }
            val nextProfile = applyActivePassXp(
                snap.profile.copy(
                    completedPassActs = (snap.profile.completedPassActs + act.id).distinct().take(150),
                ),
                act.rewardXp.toLong(),
            )
            snap.copy(profile = nextProfile) to act.rewardXp
        }
    }

    override suspend fun claimAllPassActs(
        profile: PlayerProfile,
        rangers: List<OwnedRanger>,
        zords: List<OwnedZord>,
    ): Result<Int> = mutateSnapshot { snap ->
        val domainProfile = snap.profile.toDomain()
        val domainRangers = snap.rangers.map { it.toDomain() }
        val domainZords = snap.zords.map { it.toDomain() }
        val claimableActs = BattlePassCatalog.acts.filter { act ->
            val progress = BattlePassCatalog.evaluateActProgress(act, domainProfile, domainRangers, domainZords)
            progress.isCompleted && !progress.isClaimed
        }
        if (claimableActs.isEmpty()) {
            throw IllegalStateException("No completed unclaimed Pass Challenges available.")
        }
        val totalXp = claimableActs.sumOf { it.rewardXp }
        val nextProfile = applyActivePassXp(
            snap.profile.copy(
                completedPassActs = (snap.profile.completedPassActs + claimableActs.map { it.id }).distinct().take(150),
            ),
            totalXp.toLong(),
        )
        snap.copy(profile = nextProfile) to totalXp
    }

    override suspend fun purchaseCredOffering(profile: PlayerProfile, offeringId: String): Result<String> {
        val offering = BattlePassCatalog.credOfferings.find { it.id == offeringId }
            ?: return Result.failure(IllegalArgumentException("Unknown Cred Offering"))
        return mutateSnapshot { snap ->
            val p = snap.profile
            if (!offering.suitFormId.isNullOrBlank() && offering.suitFormId in p.unlockedSuitIds) {
                throw IllegalStateException("Alternate Suit Form already unlocked!")
            }
            if (!offering.cosmeticId.isNullOrBlank() && offering.cosmeticId in p.unlockedCosmeticIds) {
                throw IllegalStateException("Cosmetic item already unlocked!")
            }
            if (p.gridCreds < offering.credCost) {
                throw IllegalStateException("Need ${offering.credCost} Grid Creds! Earn Creds from Season Pass Ranks.")
            }
            val updatedSuits = if (!offering.suitFormId.isNullOrBlank()) {
                (p.unlockedSuitIds + offering.suitFormId).distinct().take(150)
            } else {
                p.unlockedSuitIds
            }
            val updatedCosmetics = if (!offering.cosmeticId.isNullOrBlank()) {
                (p.unlockedCosmeticIds + offering.cosmeticId).distinct().take(120)
            } else {
                p.unlockedCosmeticIds
            }
            val nextMats = p.zordMaterials.toMutableMap()
            if (offering.materialX > 0) nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + offering.materialX
            if (offering.materialY > 0) nextMats[ZordMaterialId.Y.key] = (nextMats[ZordMaterialId.Y.key] ?: 0L) + offering.materialY
            if (offering.materialZ > 0) nextMats[ZordMaterialId.Z.key] = (nextMats[ZordMaterialId.Z.key] ?: 0L) + offering.materialZ

            val nextProfile = p.copy(
                gridCreds = max(0L, p.gridCreds - offering.credCost),
                powerCoins = p.powerCoins + offering.powerCoins,
                morphinCrystals = p.morphinCrystals + offering.morphinCrystals,
                supplyKeys = p.supplyKeys + offering.supplyKeys,
                upgradeCores = p.upgradeCores + offering.upgradeCores,
                zordAlloys = p.zordAlloys + offering.zordAlloys,
                zordMaterials = nextMats,
                unlockedSuitIds = updatedSuits,
                unlockedCosmeticIds = updatedCosmetics,
            )
            var nextRangers = snap.rangers
            var nextZords = snap.zords
            if (!offering.shardTargetId.isNullOrBlank() && offering.shardAmount > 0) {
                if (offering.isZordShard) {
                    nextZords = updateOrAddZord(nextZords, offering.shardTargetId) {
                        it.copy(shards = it.shards + offering.shardAmount)
                    }
                } else {
                    nextRangers = updateOrAddRanger(nextRangers, offering.shardTargetId) {
                        it.copy(shards = it.shards + offering.shardAmount)
                    }
                }
            }
            snap.copy(profile = nextProfile, rangers = nextRangers, zords = nextZords) to offering.title
        }
    }

    override suspend fun purchaseCredResourceExchange(
        profile: PlayerProfile,
        offerId: String,
        quantity: Int,
        paymentCurrency: com.example.model.CredExchangePaymentCurrency,
    ): Result<com.example.model.CredExchangeReceipt> = mutateSnapshot { snap ->
        val applied = com.example.model.CredResourceExchangeCatalog.applyExchange(
            profile = snap.profile.toDomain(),
            offerId = offerId,
            quantity = quantity,
            paymentCurrency = paymentCurrency,
        ).getOrThrow()
        val u = applied.updatedProfile
        val nextDto = snap.profile.copy(
            gridCreds = u.gridCreds,
            powerCoins = u.powerCoins,
            morphinCrystals = u.morphinCrystals,
            supplyKeys = u.supplyKeys,
            upgradeCores = u.upgradeCores,
            zordAlloys = u.zordAlloys,
            colorGems = u.colorGems,
            zordMaterials = u.zordMaterials,
        )
        snap.copy(profile = nextDto) to applied
    }

    override suspend fun equipRangerSuit(
        profile: PlayerProfile,
        rangerId: String,
        suitFormId: String?,
    ): Result<String> = mutateSnapshot { snap ->
        val p = snap.profile
        val updatedMap = p.equippedSuits.toMutableMap()
        val label: String
        if (suitFormId.isNullOrBlank()) {
            updatedMap.remove(rangerId)
            label = "Classic Ranger Suit"
        } else {
            val suitDef = BattlePassCatalog.getSuitForm(suitFormId)
                ?: throw IllegalArgumentException("Unknown Suit Form")
            if (suitDef.rangerId != rangerId) {
                throw IllegalArgumentException("Suit Form belongs to a different Ranger")
            }
            if (suitFormId !in p.unlockedSuitIds) {
                throw IllegalStateException("Unlock ${suitDef.name} in the Season Pass first!")
            }
            updatedMap[rangerId] = suitFormId
            label = suitDef.name
        }
        snap.copy(profile = p.copy(equippedSuits = updatedMap)) to label
    }

    override suspend fun recordBattleTowerOutcome(
        profile: PlayerProfile,
        towerId: BattleTowerId,
        floor: Int,
        victory: Boolean,
        usedModifierIds: List<String>,
        hiddenZordTriggered: Boolean,
        hiddenZordDefeated: Boolean,
        battleInstanceId: String?,
    ): Result<TowerFloorRewards?> = recordBattleTowerOutcomeInternal(
        towerId = towerId,
        floor = floor,
        victory = victory,
        usedModifierIds = usedModifierIds,
        hiddenZordTriggered = hiddenZordTriggered,
        hiddenZordDefeated = hiddenZordDefeated,
        battleInstanceId = battleInstanceId,
    ).map { it.first }

    private suspend fun recordBattleTowerOutcomeInternal(
        towerId: BattleTowerId,
        floor: Int,
        victory: Boolean,
        usedModifierIds: List<String>,
        hiddenZordTriggered: Boolean,
        hiddenZordDefeated: Boolean,
        battleInstanceId: String?,
    ): Result<Pair<TowerFloorRewards?, Boolean>> = mutateSnapshot { snap ->
        val p = snap.profile
        val battleClaimId = battleClaimIdOrNull(battleInstanceId)
        if (battleClaimId != null && battleClaimId in p.claimedRewardLedger) {
            return@mutateSnapshot snap to (null to true)
        }
        val domain = p.toDomain()
        val clampedFloor = floor.coerceIn(1, towerId.maxFloor)
        val snapshot = BattleTowerCatalog.snapshotFor(domain, towerId)
        val nextProgress = p.towerProgress.toMutableMap()
        nextProgress.remove("${towerId.key}_start_mods")

        if (!victory) {
            val resetFloor = if (towerId.checkpointInterval <= 0) {
                1
            } else {
                BattleTowerCatalog.checkpointFloorFor(towerId, snapshot.highestFloor)
            }
            nextProgress["${towerId.key}_current"] = resetFloor.toString()
            val nextLedger = if (battleClaimId != null) {
                SecureRewardClaimEngine.appendToLedger(p.claimedRewardLedger, listOf(battleClaimId))
            } else {
                p.claimedRewardLedger
            }
            return@mutateSnapshot snap.copy(
                profile = p.copy(towerProgress = nextProgress, claimedRewardLedger = nextLedger),
            ) to (null to false)
        }

        val rewards = BattleTowerCatalog.previewFloorRewards(
            towerId = towerId,
            floor = clampedFloor,
            activeModifierIds = usedModifierIds,
            isFirstClearOfMilestone = false,
            hiddenZordCleared = hiddenZordTriggered && hiddenZordDefeated,
        )

        val nextCurrent = if (clampedFloor >= towerId.maxFloor) towerId.maxFloor else clampedFloor + 1
        val nextHighest = maxOf(snapshot.highestFloor, clampedFloor)
        val nextClears = if (clampedFloor == towerId.maxFloor) snapshot.clearCount + 1 else snapshot.clearCount
        nextProgress["${towerId.key}_current"] = nextCurrent.toString()
        nextProgress["${towerId.key}_highest"] = nextHighest.toString()
        nextProgress["${towerId.key}_clears"] = nextClears.toString()

        val nextClaimedMilestones = p.claimedTowerMilestones

        val nextMats = p.zordMaterials.toMutableMap()
        if (rewards.materialX > 0) nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + rewards.materialX
        if (rewards.materialY > 0) nextMats[ZordMaterialId.Y.key] = (nextMats[ZordMaterialId.Y.key] ?: 0L) + rewards.materialY
        if (rewards.materialZ > 0) nextMats[ZordMaterialId.Z.key] = (nextMats[ZordMaterialId.Z.key] ?: 0L) + rewards.materialZ

        val nextGems = p.colorGems.toMutableMap()
        if (rewards.gemColor != null && rewards.gemTier != null && rewards.gemAmount > 0) {
            val gKey = rewards.gemColor.crystalKey(rewards.gemTier)
            nextGems[gKey] = (nextGems[gKey] ?: 0L) + rewards.gemAmount.toLong()
        }

        val nextCosmetics = if (!rewards.unlockedCosmeticId.isNullOrBlank() && rewards.unlockedCosmeticId !in p.unlockedCosmeticIds) {
            (p.unlockedCosmeticIds + rewards.unlockedCosmeticId).distinct().take(120)
        } else {
            p.unlockedCosmeticIds
        }

        val todayKey = DailyMissionCatalog.currentUtcDateKey()
        val weekKey = com.example.model.TerraVentureCatalog.currentWeeklyKey()
        val nextCombatStats = p.combatStats.toMutableMap()
        nextCombatStats["tower_floors_cleared"] = (nextCombatStats["tower_floors_cleared"] ?: 0L) + 1L
        val wkBattlesKey = com.example.model.TerraVentureCatalog.weeklyStatKey("battles_won", weekKey)
        nextCombatStats[wkBattlesKey] = (nextCombatStats[wkBattlesKey] ?: 0L) + 1L
        if (hiddenZordTriggered && hiddenZordDefeated) {
            nextCombatStats["tower_hidden_zord_clears"] = (nextCombatStats["tower_hidden_zord_clears"] ?: 0L) + 1L
        }
        val nextDailyProgress = if (p.dailyResetKey == todayKey) p.dailyProgress.toMutableMap() else mutableMapOf()
        nextDailyProgress["battles_won"] = (nextDailyProgress["battles_won"] ?: 0L) + 1L
        val nextClaimedDaily = if (p.dailyResetKey == todayKey) p.claimedDailyMissionIds else emptyList()
        val nextTrialRuns = if (p.dailyResetKey == todayKey) p.dailyCrystalTrialRuns else emptyMap()

        var nextProfile = applyActivePassXp(
            p.copy(
                towerProgress = nextProgress,
                claimedTowerMilestones = nextClaimedMilestones,
                powerCoins = p.powerCoins + rewards.coins,
                morphinCrystals = p.morphinCrystals + rewards.morphinCrystals,
                gridCreds = p.gridCreds + rewards.gridCreds,
                upgradeCores = p.upgradeCores + rewards.upgradeCores,
                zordAlloys = p.zordAlloys + rewards.xazordAlloys,
                zordMaterials = nextMats,
                colorGems = nextGems,
                unlockedCosmeticIds = nextCosmetics,
                combatStats = nextCombatStats,
                dailyResetKey = todayKey,
                dailyProgress = nextDailyProgress,
                claimedDailyMissionIds = nextClaimedDaily,
                dailyCrystalTrialRuns = nextTrialRuns,
                totalBattlesWon = p.totalBattlesWon + 1L,
            ),
            rewards.passXp.toLong(),
        )
        // Route Tower Battle Pass XP directly to this Tower's dedicated Battle Pass
        val towerPassTrack = BattlePassCatalog.battlePassForTower(towerId)
        if (towerPassTrack != null && BattlePassCatalog.activeTrack(domain) != towerPassTrack) {
            val updatedMap = nextProfile.passXpByTrack.toMutableMap()
            val prevTowerXp = BattlePassCatalog.xpForTrack(nextProfile.toDomain(), towerPassTrack)
            updatedMap[towerPassTrack.id] = (prevTowerXp + rewards.passXp.toLong()).coerceAtLeast(0L)
            nextProfile = nextProfile.copy(passXpByTrack = updatedMap)
        }
        val towerMasterXp = com.example.model.TerraVentureCatalog.towerMasterXpReward(
            modifierCount = usedModifierIds.size,
            hiddenZordDefeated = hiddenZordTriggered && hiddenZordDefeated,
        )
        com.example.model.TerraVentureCatalog.applyMasterXp(nextProfile.toDomain(), towerMasterXp)?.let { mOut ->
            nextProfile = nextProfile.copy(
                masterLevels = mOut.newLevelsMap,
                masterXp = mOut.newXpMap,
                completedMasterIds = mOut.newCompletedIds,
            )
        }
        var nextRangers = snap.rangers
        if (!rewards.featuredShardRangerId.isNullOrBlank() && rewards.featuredShardAmount > 0) {
            nextRangers = updateOrAddRanger(nextRangers, rewards.featuredShardRangerId) {
                it.copy(shards = it.shards + rewards.featuredShardAmount)
            }
        }
        val finalProfile = if (battleClaimId != null) {
            nextProfile.copy(
                claimedRewardLedger = SecureRewardClaimEngine.appendToLedger(
                    nextProfile.claimedRewardLedger,
                    listOf(battleClaimId),
                ),
            )
        } else {
            nextProfile
        }
        snap.copy(profile = finalProfile, rangers = nextRangers) to (rewards to false)
    }

    override suspend fun recordCombatTelemetry(
        profile: PlayerProfile,
        unitedAttacks: Int,
        specialAttacks: Int,
        statusApplied: Int,
        supportMoves: Int,
        hadSynergyWin: Boolean,
        usedZordWin: Boolean,
        bossesDefeated: Int,
    ): Result<Unit> = mutateSnapshot { snap ->
        val todayKey = DailyMissionCatalog.currentUtcDateKey()
        val weekKey = com.example.model.TerraVentureCatalog.currentWeeklyKey()
        val p = snap.profile
        val next = p.combatStats.toMutableMap()
        val nextDaily = if (p.dailyResetKey == todayKey) p.dailyProgress.toMutableMap() else mutableMapOf()
        if (unitedAttacks > 0) {
            next["united_attacks"] = (next["united_attacks"] ?: 0L) + unitedAttacks
            next["combo_attacks_used"] = (next["combo_attacks_used"] ?: 0L) + unitedAttacks
            nextDaily["combo_attacks"] = (nextDaily["combo_attacks"] ?: 0L) + unitedAttacks
            val wkKey = com.example.model.TerraVentureCatalog.weeklyStatKey("combo_attacks", weekKey)
            next[wkKey] = (next[wkKey] ?: 0L) + unitedAttacks
        }
        if (specialAttacks > 0) {
            next["special_attacks"] = (next["special_attacks"] ?: 0L) + specialAttacks
            nextDaily["special_attacks"] = (nextDaily["special_attacks"] ?: 0L) + specialAttacks
            val wkKey = com.example.model.TerraVentureCatalog.weeklyStatKey("special_attacks", weekKey)
            next[wkKey] = (next[wkKey] ?: 0L) + specialAttacks
        }
        if (statusApplied > 0) {
            next["status_effects_applied"] = (next["status_effects_applied"] ?: 0L) + statusApplied
            nextDaily["status_applied"] = (nextDaily["status_applied"] ?: 0L) + statusApplied
            val wkKey = com.example.model.TerraVentureCatalog.weeklyStatKey("status_applied", weekKey)
            next[wkKey] = (next[wkKey] ?: 0L) + statusApplied
        }
        if (supportMoves > 0) {
            next["support_moves_used"] = (next["support_moves_used"] ?: 0L) + supportMoves
            nextDaily["support_moves"] = (nextDaily["support_moves"] ?: 0L) + supportMoves
            val wkKey = com.example.model.TerraVentureCatalog.weeklyStatKey("support_moves", weekKey)
            next[wkKey] = (next[wkKey] ?: 0L) + supportMoves
        }
        if (hadSynergyWin) next["synergy_wins"] = (next["synergy_wins"] ?: 0L) + 1L
        if (usedZordWin) {
            next["zord_battles_won"] = (next["zord_battles_won"] ?: 0L) + 1L
            next["zord_deploys"] = (next["zord_deploys"] ?: 0L) + 1L
            nextDaily["zord_deploys"] = (nextDaily["zord_deploys"] ?: 0L) + 1L
            val wkKey = com.example.model.TerraVentureCatalog.weeklyStatKey("zord_deploys", weekKey)
            next[wkKey] = (next[wkKey] ?: 0L) + 1L
        }
        if (bossesDefeated > 0) next["bosses_defeated"] = (next["bosses_defeated"] ?: 0L) + bossesDefeated
        snap.copy(
            profile = p.copy(
                combatStats = next,
                dailyResetKey = todayKey,
                dailyProgress = nextDaily,
                claimedDailyMissionIds = if (p.dailyResetKey == todayKey) p.claimedDailyMissionIds else emptyList(),
                dailyCrystalTrialRuns = if (p.dailyResetKey == todayKey) p.dailyCrystalTrialRuns else emptyMap(),
            ),
        ) to Unit
    }

    override suspend fun publishLeaderboardEntry(
        profile: PlayerProfile,
        rangers: List<OwnedRanger>,
    ): Result<Unit> = Result.success(Unit)

    override suspend fun updateLeaderboardSettings(
        profile: PlayerProfile,
        rangers: List<OwnedRanger>,
        friendUids: List<String>,
        leaderboardOptIn: Boolean,
    ): Result<Unit> = mutateSnapshot { snap ->
        val cleanFriends = friendUids.distinct().filter { it.isNotBlank() && it != snap.profile.userId }.take(50)
        snap.copy(
            profile = snap.profile.copy(
                friendUids = cleanFriends,
                leaderboardOptIn = leaderboardOptIn,
            ),
        ) to Unit
    }

    override suspend fun updateCosmeticLoadout(
        profile: PlayerProfile,
        zordCosmeticId: String,
        abilityVfxId: String,
    ): Result<Unit> = mutateSnapshot { snap ->
        snap.copy(
            profile = snap.profile.copy(
                equippedZordCosmeticId = zordCosmeticId.take(64),
                equippedAbilityVfxId = abilityVfxId.take(64),
            ),
        ) to Unit
    }

    override suspend fun updateRangerVfxLoadout(
        profile: PlayerProfile,
        targetRangerId: String?,
        abilityVfxId: String,
    ): Result<Unit> = mutateSnapshot { snap ->
        val cleanVfx = abilityVfxId.trim().take(64)
        val p = snap.profile
        val nextProfile = if (targetRangerId.isNullOrBlank()) {
            p.copy(equippedAbilityVfxId = cleanVfx)
        } else {
            val nextMap = p.equippedRangerVfx.toMutableMap()
            if (cleanVfx.isBlank() || cleanVfx == com.example.model.ProfileCatalog.DEFAULT_ABILITY_VFX_ID) {
                nextMap.remove(targetRangerId)
            } else {
                nextMap[targetRangerId] = cleanVfx
            }
            p.copy(equippedRangerVfx = nextMap)
        }
        snap.copy(profile = nextProfile) to Unit
    }

    override suspend fun updateZordAuraLoadout(
        profile: PlayerProfile,
        targetZordId: String,
        auraId: String,
    ): Result<Unit> = mutateSnapshot { snap ->
        val cleanAura = auraId.trim().take(64)
        val p = snap.profile
        val nextMap = p.equippedZordAuras.toMutableMap()
        if (nextMap.isEmpty() &&
            p.equippedZordCosmeticId.isNotBlank() &&
            p.equippedZordCosmeticId != "none" &&
            p.equippedZordCosmeticId != com.example.model.ProfileCatalog.DEFAULT_ZORD_AURA_ID
        ) {
            nextMap[p.activeZordId] = p.equippedZordCosmeticId
        }
        if (com.example.model.ProfileCatalog.isDefaultOrEmptyAuraId(cleanAura)) {
            nextMap[targetZordId] = "none"
        } else {
            nextMap[targetZordId] = cleanAura
        }
        val nextProfile = p.copy(
            equippedZordAuras = nextMap,
        )
        snap.copy(profile = nextProfile) to Unit
    }

    // Multiplayer Clan features require Google Sign-In + cloud connectivity
    override suspend fun createClan(profile: PlayerProfile, name: String, tag: String): Result<String> =
        Result.failure(IllegalStateException(CLAN_REQUIRES_SIGN_IN))

    override suspend fun joinClan(clan: Clan): Result<Unit> =
        Result.failure(IllegalStateException(CLAN_REQUIRES_SIGN_IN))

    override suspend fun leaveClan(clan: Clan): Result<Unit> =
        Result.failure(IllegalStateException(CLAN_REQUIRES_SIGN_IN))

    override suspend fun sendClanMessage(clan: Clan, profile: PlayerProfile, text: String): Result<Unit> =
        Result.failure(IllegalStateException(CLAN_REQUIRES_SIGN_IN))

    override suspend fun recordClanZordRaidStrike(
        clanId: String,
        profile: PlayerProfile,
        zordName: String,
        damageDealt: Long,
    ): Result<Boolean> = Result.failure(IllegalStateException(CLAN_REQUIRES_SIGN_IN))

    override suspend fun respawnClanRaidBoss(clan: Clan): Result<Unit> =
        Result.failure(IllegalStateException(CLAN_REQUIRES_SIGN_IN))

    override suspend fun contributeToClanZord(
        clan: Clan,
        profile: PlayerProfile,
        useAlloy: Boolean,
    ): Result<Long> = Result.failure(IllegalStateException(CLAN_REQUIRES_SIGN_IN))

    override suspend fun saveFormationSlot(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        slotIndex: Int,
        name: String,
        squadIds: List<String>,
        formation: Map<String, Int>,
        activeZordId: String,
        activeCombinedZordId: String,
        switchToSlot: Boolean,
        multiZordIds: List<String>,
    ): Result<Unit> = mutateSnapshot { snap ->
        val clampedSlot = slotIndex.coerceIn(0, SavedFormationManager.MAX_FORMATIONS - 1)
        val cleanSquad = squadIds.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
        if (cleanSquad.isEmpty()) {
            throw IllegalArgumentException("Formation must contain at least 1 Ranger!")
        }
        val unlockedIds = snap.rangers.filter { it.unlocked }.map { it.rangerId }.toSet()
        if (cleanSquad.any { it !in unlockedIds }) {
            throw IllegalStateException("Only unlocked Rangers can be assigned to a Formation!")
        }
        val p = snap.profile
        val domainProfile = p.toDomain()
        val domainRangers = snap.rangers.map { it.toDomain() }
        val domainZords = snap.zords.map { it.toDomain() }
        val normalized = TacticalGridEngine.normalizeFormation(cleanSquad, formation)
        val currentActiveSlot = p.activeFormationSlot.toInt().coerceIn(0, SavedFormationManager.MAX_FORMATIONS - 1)

        // Preserve existing Slot 0 & current active slot before writing so editing one slot never overwrites another
        var baseMap = p.savedFormations
        if (clampedSlot != 0 && "0" !in baseMap) {
            val slot0 = SavedFormationManager.buildFromActiveProfile(domainProfile, domainRangers, domainZords, slotIndex = 0)
            baseMap = SavedFormationManager.upsertSlot(baseMap, slot0)
        }
        if (clampedSlot != currentActiveSlot && currentActiveSlot.toString() !in baseMap) {
            val activeSnapshot = SavedFormationManager.buildFromActiveProfile(domainProfile, domainRangers, domainZords, slotIndex = currentActiveSlot)
            baseMap = SavedFormationManager.upsertSlot(baseMap, activeSnapshot)
        }

        val existingSlot = baseMap[clampedSlot.toString()]?.let { SavedFormationManager.decode(it) }
        val resolvedPrimaryZord = activeZordId.ifBlank { p.activeZordId.ifBlank { "zord_dino_megazord" } }
        val resolvedMultiZords = multiZordIds
            .filter { it.isNotBlank() }
            .distinct()
            .take(ZordDeploymentPolicy.MAX_MULTI_ZORD_SLOTS)
            .ifEmpty {
                existingSlot?.multiZordIds?.filter { it.isNotBlank() }?.distinct()?.take(ZordDeploymentPolicy.MAX_MULTI_ZORD_SLOTS)
                    ?: if (clampedSlot == currentActiveSlot && p.multiZordIds.isNotEmpty()) {
                        p.multiZordIds.filter { it.isNotBlank() }.distinct().take(ZordDeploymentPolicy.MAX_MULTI_ZORD_SLOTS)
                    } else {
                        listOf(activeCombinedZordId.ifBlank { resolvedPrimaryZord })
                    }
            }

        val updatedSlot = SavedFormationManager.recomputeSlotTelemetry(
            SavedFormationSlot(
                slotIndex = clampedSlot,
                name = name.trim().ifBlank { SavedFormationManager.defaultSlotName(clampedSlot) }.take(24),
                squadIds = cleanSquad,
                squadFormation = normalized,
                activeZordId = resolvedPrimaryZord,
                activeCombinedZordId = activeCombinedZordId,
                multiZordIds = resolvedMultiZords,
                equippedWeapons = cleanSquad.associateWith { SignatureWeaponCatalog.weaponFor(it).id },
            ),
            domainRangers,
            domainZords,
        )
        val nextSavedMap = SavedFormationManager.upsertSlot(baseMap, updatedSlot)

        val nextProfile = if (switchToSlot) {
            p.copy(
                activeFormationSlot = clampedSlot.toLong(),
                savedFormations = nextSavedMap,
                squadIds = updatedSlot.squadIds,
                squadFormation = updatedSlot.squadFormation,
                activeZordId = updatedSlot.activeZordId,
                activeCombinedZordId = updatedSlot.activeCombinedZordId,
                multiZordIds = updatedSlot.multiZordIds,
            )
        } else {
            p.copy(savedFormations = nextSavedMap)
        }
        snap.copy(profile = nextProfile) to Unit
    }

    override suspend fun switchFormationSlot(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        slotIndex: Int,
    ): Result<Unit> = mutateSnapshot { snap ->
        val clampedSlot = slotIndex.coerceIn(0, SavedFormationManager.MAX_FORMATIONS - 1)
        val p = snap.profile
        val domainProfile = p.toDomain()
        val domainRangers = snap.rangers.map { it.toDomain() }
        val domainZords = snap.zords.map { it.toDomain() }
        val previousSlot = p.activeFormationSlot.toInt().coerceIn(0, SavedFormationManager.MAX_FORMATIONS - 1)
        var baseMap = p.savedFormations
        if ("0" !in baseMap) {
            val slot0 = SavedFormationManager.buildFromActiveProfile(domainProfile, domainRangers, domainZords, slotIndex = 0)
            baseMap = SavedFormationManager.upsertSlot(baseMap, slot0)
        }
        if (previousSlot != clampedSlot && previousSlot.toString() !in baseMap) {
            val prevSnapshot = SavedFormationManager.buildFromActiveProfile(domainProfile, domainRangers, domainZords, slotIndex = previousSlot)
            baseMap = SavedFormationManager.upsertSlot(baseMap, prevSnapshot)
        }
        val allSlots = SavedFormationManager.loadAllSlots(
            domainProfile.copy(savedFormations = baseMap),
            domainRangers,
            domainZords,
        )
        val target = allSlots[clampedSlot]
        val targetMultiZords = SavedFormationManager.resolveEffectiveMultiZordIds(target, domainZords)
        val nextProfile = if (target.squadIds.isNotEmpty()) {
            val safeZordId = AuricConquerorRules.sanitizeActiveZordForFormation(
                requestedZordId = target.activeZordId.ifBlank { p.activeZordId },
                activeSquadIds = target.squadIds,
                ownedZords = domainZords,
            )
            p.copy(
                activeFormationSlot = clampedSlot.toLong(),
                savedFormations = baseMap,
                squadIds = target.squadIds,
                squadFormation = target.squadFormation,
                activeZordId = safeZordId,
                activeCombinedZordId = target.activeCombinedZordId,
                multiZordIds = targetMultiZords,
            )
        } else {
            p.copy(
                activeFormationSlot = clampedSlot.toLong(),
                savedFormations = baseMap,
                activeZordId = target.activeZordId.ifBlank { p.activeZordId },
                activeCombinedZordId = target.activeCombinedZordId,
                multiZordIds = targetMultiZords,
            )
        }
        snap.copy(profile = nextProfile) to Unit
    }

    override suspend fun deployExpedition(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        expeditionId: String,
        difficulty: ExpeditionDifficulty,
        rangerId: String,
        zordId: String?,
        nowMs: Long,
    ): Result<ActiveExpeditionDeployment> = mutateSnapshot { snap ->
        val def = ExpeditionCatalog.getExpedition(expeditionId)
            ?: throw IllegalArgumentException("Unknown Expedition")
        val p = applyIntegrityRepairIfNeeded(snap.profile, nowMs)
        val domainProfile = p.toDomain()
        if (!ExpeditionCatalog.isExpeditionUnlocked(def, domainProfile)) {
            val challenge = ExpeditionCatalog.challengeFor(def.unlockChallengeId)
            val reason = if (def.isHiddenPrestige) {
                "Reach Expedition Pass Lv. 500 to unlock ${def.title}!"
            } else {
                "Locked: ${challenge?.description ?: "Complete prerequisite challenge"}"
            }
            throw IllegalStateException(reason)
        }
        if (expeditionId in p.activeExpeditions) {
            throw IllegalStateException("${def.title} already has an active deployment!")
        }
        val ranger = snap.rangers.find { it.rangerId == rangerId }
        if (ranger == null || !ranger.unlocked) {
            throw IllegalStateException("Select an unlocked Ranger to deploy!")
        }
        val busyRangers = ExpeditionEngine.busyRangerIds(domainProfile)
        if (rangerId in busyRangers) {
            val rName = GameCatalog.getRanger(rangerId)?.name ?: rangerId
            throw IllegalStateException("$rName is already deployed on another active Expedition!")
        }
        val cleanZordId = zordId?.trim().orEmpty()
        if (cleanZordId.isNotBlank()) {
            val zord = snap.zords.find { it.zordId == cleanZordId }
            if (zord == null || !zord.unlocked) {
                throw IllegalStateException("Selected Zord is not unlocked yet!")
            }
            val busyZords = ExpeditionEngine.busyZordIds(domainProfile)
            if (cleanZordId in busyZords) {
                val zName = GameCatalog.getZord(cleanZordId)?.name ?: cleanZordId
                throw IllegalStateException("$zName is already deployed on another active Expedition!")
            }
        }

        val deployment = ActiveExpeditionDeployment(
            expeditionId = def.id,
            rangerId = rangerId,
            zordId = cleanZordId,
            difficultyKey = difficulty.key,
            startedAtMs = nowMs,
            durationMs = difficulty.durationSeconds * 1000L,
        )
        val nextActive = p.activeExpeditions.toMutableMap()
        nextActive[def.id] = ExpeditionEngine.encodeDeployment(deployment)
        snap.copy(profile = p.copy(activeExpeditions = nextActive)) to deployment
    }

    override suspend fun claimExpedition(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        expeditionId: String,
        nowMs: Long,
    ): Result<ExpeditionCompletionReport> {
        var recoveredDuplicateReason: String? = null
        val txResult = mutateSnapshot { snap ->
            val def = ExpeditionCatalog.getExpedition(expeditionId)
                ?: throw IllegalArgumentException("Unknown Expedition")
            val p = applyIntegrityRepairIfNeeded(snap.profile, nowMs)
            val domainProfile = p.toDomain()
            val deployment = ExpeditionEngine.activeDeploymentFor(domainProfile, expeditionId)
                ?: throw IllegalStateException("No active deployment found for ${def.title}!")
            if (!deployment.isReady(nowMs)) {
                val left = ExpeditionEngine.formatCountdown(deployment.remainingMs(nowMs))
                throw IllegalStateException("Expedition still in progress ($left remaining)!")
            }

            val deployClaimKey = ExpeditionEngine.deploymentClaimKey(def.id, deployment.startedAtMs)
            if (deployClaimKey in p.claimedRewardLedger) {
                // Idempotent lockout recovery: clear stale active slot without duplicating rewards
                val cleanedActive = p.activeExpeditions.toMutableMap().apply { remove(def.id) }
                recoveredDuplicateReason = "Rewards for ${def.title} were already collected; cleared stale deployment slot."
                return@mutateSnapshot snap.copy(profile = p.copy(activeExpeditions = cleanedActive)) to null
            }

            val domainRangers = snap.rangers.map { it.toDomain() }
            val domainZords = snap.zords.map { it.toDomain() }
            val difficulty = ExpeditionDifficulty.fromKey(deployment.difficultyKey)
            val preview = ExpeditionEngine.evaluateDeployment(
                expedition = def,
                difficulty = difficulty,
                rangerId = deployment.rangerId,
                zordId = deployment.zordId.takeIf { it.isNotBlank() },
                ownedRangers = domainRangers,
                ownedZords = domainZords,
                profile = domainProfile,
            )

            val prevPassLevel = ExpeditionPassCatalog.computeSnapshot(domainProfile).currentLevel
            val clampedPassXp = preview.passXp.toLong().coerceIn(0L, SecureRewardClaimEngine.MAX_SINGLE_EXPEDITION_PASS_XP)
            val nextPassXp = p.expeditionPassXp + clampedPassXp
            val prevCount = p.completedExpeditionCounts[def.id] ?: 0L
            val nextCounts = p.completedExpeditionCounts.toMutableMap().apply {
                this[def.id] = prevCount + 1L
            }
            val nextActive = p.activeExpeditions.toMutableMap().apply {
                remove(def.id)
            }
            val nextStats = p.expeditionStats.toMutableMap().apply {
                this[ExpeditionCatalog.STAT_TOTAL_COMPLETED] = (this[ExpeditionCatalog.STAT_TOTAL_COMPLETED] ?: 0L) + 1L
                if (deployment.zordId.isNotBlank()) {
                    this[ExpeditionCatalog.STAT_ZORD_DEPLOYMENTS] = (this[ExpeditionCatalog.STAT_ZORD_DEPLOYMENTS] ?: 0L) + 1L
                }
                if (preview.projectedStars >= 3) {
                    this[ExpeditionCatalog.STAT_GRADE_B_PLUS] = (this[ExpeditionCatalog.STAT_GRADE_B_PLUS] ?: 0L) + 1L
                }
                if (preview.projectedStars >= 5) {
                    this[ExpeditionCatalog.STAT_GRADE_S] = (this[ExpeditionCatalog.STAT_GRADE_S] ?: 0L) + 1L
                }
                if (def.isFeaturedSeason) {
                    this[ExpeditionCatalog.STAT_TURBO_COMPLETED] = (this[ExpeditionCatalog.STAT_TURBO_COMPLETED] ?: 0L) + 1L
                }
            }
            val expRecordKey = PerformanceRatingConfig.expeditionRecordKey(def.id, difficulty)
            val prevBestStars = (p.expeditionBestStars[expRecordKey] ?: 0L).toInt()
            val nextBestStars = p.expeditionBestStars + (expRecordKey to max(prevBestStars.toLong(), preview.projectedStars.toLong()))
            val prevBestScore = p.expeditionBestScores[expRecordKey] ?: 0L
            val nextBestScores = p.expeditionBestScores + (expRecordKey to max(prevBestScore, preview.projectedScore.toLong()))

            val nextColorGems = p.colorGems.toMutableMap()
            val crystalKey = preview.colorCrystalColor.crystalKey(GemTier.SMALL)
            nextColorGems[crystalKey] = (nextColorGems[crystalKey] ?: 0L) + preview.colorCrystalAmount.toLong()

            val nextMats = p.zordMaterials.toMutableMap()
            if (preview.materialX > 0) {
                nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + preview.materialX.toLong()
            }

            // Track daily & weekly expedition completions cleanly for Terra Venture challenges
            val todayKey = DailyMissionCatalog.currentUtcDateKey(nowMs)
            val weekKey = com.example.model.TerraVentureCatalog.currentWeeklyKey(nowMs)
            val nextDailyProgress = if (p.dailyResetKey == todayKey) {
                p.dailyProgress.toMutableMap()
            } else {
                mutableMapOf()
            }
            nextDailyProgress["expeditions_completed"] = (nextDailyProgress["expeditions_completed"] ?: 0L) + 1L
            val nextClaimedDaily = if (p.dailyResetKey == todayKey) p.claimedDailyMissionIds else emptyList()
            val nextDailyTrials = if (p.dailyResetKey == todayKey) p.dailyCrystalTrialRuns else emptyMap()
            val nextCombatStats = p.combatStats.toMutableMap()
            val weeklyExpKey = "wk_${weekKey.replace('-', '_')}_expeditions"
            nextCombatStats[weeklyExpKey] = (nextCombatStats[weeklyExpKey] ?: 0L) + 1L

            var nextRangers = snap.rangers
            var unlockedRangerId: String? = null
            var unlockedShopRangerId: String? = null
            val firstClearRangerId = def.guaranteedFirstClearRangerId
            if (!firstClearRangerId.isNullOrBlank() && prevCount == 0L) {
                unlockedShopRangerId = firstClearRangerId
                val existingR = nextRangers.find { it.rangerId == firstClearRangerId }
                if (existingR == null || !existingR.unlocked) {
                    unlockedRangerId = firstClearRangerId
                    nextRangers = updateOrAddRanger(nextRangers, firstClearRangerId) {
                        it.copy(unlocked = true, level = max(1L, it.level), stars = max(1L, it.stars))
                    }
                } else {
                    nextRangers = updateOrAddRanger(nextRangers, firstClearRangerId) {
                        it.copy(shards = it.shards + 15L)
                    }
                }
            }

            val nextProfile = p.copy(
                expeditionGems = p.expeditionGems + preview.expeditionGems.toLong(),
                powerCoins = p.powerCoins + preview.powerCoins.toLong(),
                morphinCrystals = p.morphinCrystals + preview.morphinCrystals.toLong(),
                upgradeCores = p.upgradeCores + preview.upgradeCores.toLong(),
                colorGems = nextColorGems,
                zordMaterials = nextMats,
                activeExpeditions = nextActive,
                completedExpeditionCounts = nextCounts,
                expeditionPassXp = nextPassXp,
                expeditionStats = nextStats,
                expeditionBestStars = nextBestStars,
                expeditionBestScores = nextBestScores,
                claimedRewardLedger = SecureRewardClaimEngine.appendToLedger(p.claimedRewardLedger, listOf(deployClaimKey)),
                dailyResetKey = todayKey,
                dailyProgress = nextDailyProgress,
                claimedDailyMissionIds = nextClaimedDaily,
                dailyCrystalTrialRuns = nextDailyTrials,
                combatStats = nextCombatStats,
            )
            val newPassLevel = ExpeditionPassCatalog.computeSnapshot(nextProfile.toDomain()).currentLevel
            val report = ExpeditionCompletionReport(
                expeditionId = def.id,
                expeditionTitle = def.title,
                difficulty = difficulty,
                starsEarned = preview.projectedStars,
                performanceScore = preview.projectedScore,
                previousBestStars = prevBestStars,
                isNewStarRecord = preview.projectedStars > prevBestStars,
                performanceBreakdown = preview.performanceBreakdown,
                grade = preview.projectedGrade,
                partnershipActivated = preview.partnership.isActive,
                partnershipName = preview.partnership.definition?.passiveName?.takeIf { preview.partnership.isActive },
                expeditionGemsEarned = preview.expeditionGems,
                powerCoinsEarned = preview.powerCoins,
                morphinCrystalsEarned = preview.morphinCrystals,
                upgradeCoresEarned = preview.upgradeCores,
                colorCrystalColor = preview.colorCrystalColor,
                colorCrystalAmount = preview.colorCrystalAmount,
                materialXEarned = preview.materialX,
                passXpEarned = preview.passXp,
                previousPassLevel = prevPassLevel,
                newPassLevel = newPassLevel,
                unlockedRangerId = unlockedRangerId,
                unlockedShopRangerId = unlockedShopRangerId,
            )
            snap.copy(profile = nextProfile, rangers = nextRangers) to report
        }
        return txResult.fold(
            onSuccess = { report ->
                if (report != null) {
                    Result.success(report)
                } else {
                    Result.failure(IllegalStateException(recoveredDuplicateReason ?: "Expedition rewards were already collected."))
                }
            },
            onFailure = { Result.failure(it) },
        )
    }

    override suspend fun claimAllCompletedExpeditions(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        nowMs: Long,
    ): Result<String> = mutateSnapshot { snap ->
        val p = applyIntegrityRepairIfNeeded(snap.profile, nowMs)
        val domainProfile = p.toDomain()
        val readyEntries = p.activeExpeditions.entries.mapNotNull { (expKey, raw) ->
            val decoded = ExpeditionEngine.decodeDeployment(raw, fallbackExpeditionId = expKey)
            if (decoded == null) {
                Triple(expKey, null as ActiveExpeditionDeployment?, true)
            } else if (decoded.isReady(nowMs)) {
                Triple(expKey, decoded, false)
            } else {
                null
            }
        }
        if (readyEntries.isEmpty()) {
            throw IllegalStateException("No completed Expeditions are ready to claim.")
        }
        val domainRangers = snap.rangers.map { it.toDomain() }
        val domainZords = snap.zords.map { it.toDomain() }

        var totalGems = 0L
        var totalCoins = 0L
        var totalCrystals = 0L
        var totalCores = 0L
        var totalPassXp = 0L
        var totalMatX = 0L
        val nextColorGems = p.colorGems.toMutableMap()
        val nextMats = p.zordMaterials.toMutableMap()
        val nextActive = p.activeExpeditions.toMutableMap()
        val nextCounts = p.completedExpeditionCounts.toMutableMap()
        val nextStats = p.expeditionStats.toMutableMap()
        val nextBestStars = p.expeditionBestStars.toMutableMap()
        val nextBestScores = p.expeditionBestScores.toMutableMap()
        val existingLedger = p.claimedRewardLedger.toMutableSet()
        val newlyClaimedLedgerKeys = mutableListOf<String>()
        var nextRangers = snap.rangers
        var claimedCount = 0
        var cleanedStaleCount = 0

        readyEntries.forEach { (expKey, deployment, corrupted) ->
            if (corrupted || deployment == null) {
                nextActive.remove(expKey)
                cleanedStaleCount += 1
                return@forEach
            }
            val def = ExpeditionCatalog.getExpedition(deployment.expeditionId.ifBlank { expKey })
            if (def == null) {
                nextActive.remove(expKey)
                cleanedStaleCount += 1
                return@forEach
            }
            val deployClaimKey = ExpeditionEngine.deploymentClaimKey(def.id, deployment.startedAtMs)
            if (deployClaimKey in existingLedger) {
                nextActive.remove(expKey)
                nextActive.remove(def.id)
                cleanedStaleCount += 1
                return@forEach
            }
            existingLedger.add(deployClaimKey)
            newlyClaimedLedgerKeys.add(deployClaimKey)

            val difficulty = ExpeditionDifficulty.fromKey(deployment.difficultyKey)
            val preview = ExpeditionEngine.evaluateDeployment(
                expedition = def,
                difficulty = difficulty,
                rangerId = deployment.rangerId,
                zordId = deployment.zordId.takeIf { it.isNotBlank() },
                ownedRangers = domainRangers,
                ownedZords = domainZords,
                profile = domainProfile.copy(completedExpeditionCounts = nextCounts),
            )
            val clampedPassXp = preview.passXp.toLong().coerceIn(0L, SecureRewardClaimEngine.MAX_SINGLE_EXPEDITION_PASS_XP)
            claimedCount += 1
            totalGems += preview.expeditionGems.toLong()
            totalCoins += preview.powerCoins.toLong()
            totalCrystals += preview.morphinCrystals.toLong()
            totalCores += preview.upgradeCores.toLong()
            totalPassXp += clampedPassXp
            totalMatX += preview.materialX.toLong()

            val cKey = preview.colorCrystalColor.crystalKey(GemTier.SMALL)
            nextColorGems[cKey] = (nextColorGems[cKey] ?: 0L) + preview.colorCrystalAmount.toLong()
            if (preview.materialX > 0) {
                nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + preview.materialX.toLong()
            }

            val prevCount = nextCounts[def.id] ?: 0L
            nextCounts[def.id] = prevCount + 1L
            nextActive.remove(expKey)
            nextActive.remove(def.id)

            val expRecordKey = PerformanceRatingConfig.expeditionRecordKey(def.id, difficulty)
            nextBestStars[expRecordKey] = max(nextBestStars[expRecordKey] ?: 0L, preview.projectedStars.toLong())
            nextBestScores[expRecordKey] = max(nextBestScores[expRecordKey] ?: 0L, preview.projectedScore.toLong())

            nextStats[ExpeditionCatalog.STAT_TOTAL_COMPLETED] =
                (nextStats[ExpeditionCatalog.STAT_TOTAL_COMPLETED] ?: 0L) + 1L
            if (deployment.zordId.isNotBlank()) {
                nextStats[ExpeditionCatalog.STAT_ZORD_DEPLOYMENTS] =
                    (nextStats[ExpeditionCatalog.STAT_ZORD_DEPLOYMENTS] ?: 0L) + 1L
            }
            if (preview.projectedStars >= 3) {
                nextStats[ExpeditionCatalog.STAT_GRADE_B_PLUS] =
                    (nextStats[ExpeditionCatalog.STAT_GRADE_B_PLUS] ?: 0L) + 1L
            }
            if (preview.projectedStars >= 5) {
                nextStats[ExpeditionCatalog.STAT_GRADE_S] =
                    (nextStats[ExpeditionCatalog.STAT_GRADE_S] ?: 0L) + 1L
            }
            if (def.isFeaturedSeason) {
                nextStats[ExpeditionCatalog.STAT_TURBO_COMPLETED] =
                    (nextStats[ExpeditionCatalog.STAT_TURBO_COMPLETED] ?: 0L) + 1L
            }

            val firstClearRangerId = def.guaranteedFirstClearRangerId
            if (!firstClearRangerId.isNullOrBlank() && prevCount == 0L) {
                val existingR = nextRangers.find { it.rangerId == firstClearRangerId }
                if (existingR == null || !existingR.unlocked) {
                    nextRangers = updateOrAddRanger(nextRangers, firstClearRangerId) {
                        it.copy(unlocked = true, level = max(1L, it.level), stars = max(1L, it.stars))
                    }
                } else {
                    nextRangers = updateOrAddRanger(nextRangers, firstClearRangerId) {
                        it.copy(shards = it.shards + 15L)
                    }
                }
            }
        }
        if (claimedCount == 0 && cleanedStaleCount == 0) {
            throw IllegalStateException("No completed Expeditions are ready to claim.")
        }
        if (claimedCount == 0) {
            return@mutateSnapshot snap.copy(profile = p.copy(activeExpeditions = nextActive)) to
                "Cleared $cleanedStaleCount already-collected Expedition slot(s)."
        }

        val todayKey = DailyMissionCatalog.currentUtcDateKey(nowMs)
        val weekKey = com.example.model.TerraVentureCatalog.currentWeeklyKey(nowMs)
        val nextDailyProgress = if (p.dailyResetKey == todayKey) {
            p.dailyProgress.toMutableMap()
        } else {
            mutableMapOf()
        }
        nextDailyProgress["expeditions_completed"] =
            (nextDailyProgress["expeditions_completed"] ?: 0L) + claimedCount.toLong()
        val nextClaimedDaily = if (p.dailyResetKey == todayKey) p.claimedDailyMissionIds else emptyList()
        val nextDailyTrials = if (p.dailyResetKey == todayKey) p.dailyCrystalTrialRuns else emptyMap()
        val nextCombatStats = p.combatStats.toMutableMap()
        val weeklyExpKey = "wk_${weekKey.replace('-', '_')}_expeditions"
        nextCombatStats[weeklyExpKey] = (nextCombatStats[weeklyExpKey] ?: 0L) + claimedCount.toLong()

        val nextProfile = p.copy(
            expeditionGems = p.expeditionGems + totalGems,
            powerCoins = p.powerCoins + totalCoins,
            morphinCrystals = p.morphinCrystals + totalCrystals,
            upgradeCores = p.upgradeCores + totalCores,
            colorGems = nextColorGems,
            zordMaterials = nextMats,
            activeExpeditions = nextActive,
            completedExpeditionCounts = nextCounts,
            expeditionPassXp = p.expeditionPassXp + totalPassXp,
            expeditionStats = nextStats,
            expeditionBestStars = nextBestStars,
            expeditionBestScores = nextBestScores,
            claimedRewardLedger = SecureRewardClaimEngine.appendToLedger(p.claimedRewardLedger, newlyClaimedLedgerKeys),
            dailyResetKey = todayKey,
            dailyProgress = nextDailyProgress,
            claimedDailyMissionIds = nextClaimedDaily,
            dailyCrystalTrialRuns = nextDailyTrials,
            combatStats = nextCombatStats,
        )
        val parts = buildList {
            if (totalGems > 0L) add("+$totalGems Exp Gems")
            if (totalCoins > 0L) add("+$totalCoins Coins")
            if (totalCrystals > 0L) add("+$totalCrystals Crystals")
            if (totalCores > 0L) add("+$totalCores Cores")
            if (totalMatX > 0L) add("+$totalMatX Mat X")
            if (totalPassXp > 0L) add("+$totalPassXp Exp Pass XP")
        }
        snap.copy(profile = nextProfile, rangers = nextRangers) to
            "Claimed $claimedCount Expedition(s): ${parts.joinToString(" • ")}"
    }

    override suspend fun recallExpedition(
        profile: PlayerProfile,
        expeditionId: String,
    ): Result<Unit> = mutateSnapshot { snap ->
        val p = applyIntegrityRepairIfNeeded(snap.profile)
        if (expeditionId !in snap.profile.activeExpeditions && expeditionId !in p.activeExpeditions) {
            throw IllegalStateException("No active deployment to recall.")
        }
        val nextActive = p.activeExpeditions.toMutableMap().apply { remove(expeditionId) }
        snap.copy(profile = p.copy(activeExpeditions = nextActive)) to Unit
    }

    override suspend fun claimExpeditionPassLevel(
        profile: PlayerProfile,
        level: Int,
    ): Result<String> = mutateSnapshot { snap ->
        val levelDef = ExpeditionPassCatalog.getLevel(level)
            ?: throw IllegalArgumentException("Invalid Expedition Pass level $level")
        val p = applyIntegrityRepairIfNeeded(snap.profile)
        val domain = p.toDomain()
        val validation = com.example.model.SecureRewardClaimEngine.validateExpeditionPassLevelClaim(domain, level)
        val claimId = when (validation) {
            is com.example.model.SecureRewardClaimEngine.ClaimValidationResult.Eligible -> validation.claimId
            is com.example.model.SecureRewardClaimEngine.ClaimValidationResult.Rejected ->
                throw IllegalStateException(validation.reason)
        }
        val key = ExpeditionPassCatalog.levelClaimKey(level)
        val nextMats = p.zordMaterials.toMutableMap()
        if (levelDef.materialX > 0) nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + levelDef.materialX
        if (levelDef.materialY > 0) nextMats[ZordMaterialId.Y.key] = (nextMats[ZordMaterialId.Y.key] ?: 0L) + levelDef.materialY
        if (levelDef.materialZ > 0) nextMats[ZordMaterialId.Z.key] = (nextMats[ZordMaterialId.Z.key] ?: 0L) + levelDef.materialZ

        val nextGems = p.colorGems.toMutableMap()
        if (levelDef.gemColor != null && levelDef.gemTier != null && levelDef.gemAmount > 0) {
            val gKey = levelDef.gemColor.crystalKey(levelDef.gemTier)
            nextGems[gKey] = (nextGems[gKey] ?: 0L) + levelDef.gemAmount.toLong()
        }

        val nextSuits = if (!levelDef.suitFormId.isNullOrBlank()) {
            (p.unlockedSuitIds + levelDef.suitFormId).distinct()
        } else {
            p.unlockedSuitIds
        }
        val addedCosmetics = buildList {
            if (!levelDef.cosmeticUnlockId.isNullOrBlank()) add(levelDef.cosmeticUnlockId)
            if (level == ExpeditionPassCatalog.MAX_LEVEL) add("title_centurion_prime")
        }
        val nextCosmetics = if (addedCosmetics.isNotEmpty()) {
            (p.unlockedCosmeticIds + addedCosmetics).distinct()
        } else {
            p.unlockedCosmeticIds
        }

        val nextProfile = p.copy(
            claimedExpeditionPassLevels = (p.claimedExpeditionPassLevels + key).distinct(),
            claimedRewardLedger = com.example.model.SecureRewardClaimEngine.appendToLedger(p.claimedRewardLedger, listOf(claimId)),
            expeditionGems = p.expeditionGems + levelDef.expeditionGems.toLong(),
            powerCoins = p.powerCoins + levelDef.powerCoins.toLong(),
            morphinCrystals = p.morphinCrystals + levelDef.morphinCrystals.toLong(),
            upgradeCores = p.upgradeCores + levelDef.upgradeCores.toLong(),
            zordAlloys = p.zordAlloys + levelDef.zordAlloys.toLong(),
            zordMaterials = nextMats,
            colorGems = nextGems,
            unlockedSuitIds = nextSuits,
            unlockedCosmeticIds = nextCosmetics,
        )
        snap.copy(profile = nextProfile) to "Lv. $level Claimed: ${levelDef.title}"
    }

    override suspend fun claimExpeditionPassPrestige(
        profile: PlayerProfile,
    ): Result<String> = mutateSnapshot { snap ->
        val p = applyIntegrityRepairIfNeeded(snap.profile)
        val domain = p.toDomain()
        val validation = com.example.model.SecureRewardClaimEngine.validateExpeditionPassPrestigeClaim(domain)
        val claimId = when (validation) {
            is com.example.model.SecureRewardClaimEngine.ClaimValidationResult.Eligible -> validation.claimId
            is com.example.model.SecureRewardClaimEngine.ClaimValidationResult.Rejected ->
                throw IllegalStateException(validation.reason)
        }
        val passSnap = ExpeditionPassCatalog.computeSnapshot(domain)
        val nextClaimed = passSnap.prestigeClaimedCycles + 1
        val nextStats = p.expeditionStats.toMutableMap().apply {
            this["prestige_claimed"] = nextClaimed.toLong()
        }
        val nextMats = p.zordMaterials.toMutableMap().apply {
            this[ZordMaterialId.Z.key] = (this[ZordMaterialId.Z.key] ?: 0L) + ExpeditionPassCatalog.PRESTIGE_REWARD_MAT_Z.toLong()
        }
        val nextProfile = p.copy(
            claimedRewardLedger = com.example.model.SecureRewardClaimEngine.appendToLedger(p.claimedRewardLedger, listOf(claimId)),
            expeditionGems = p.expeditionGems + ExpeditionPassCatalog.PRESTIGE_REWARD_EXPEDITION_GEMS.toLong(),
            morphinCrystals = p.morphinCrystals + ExpeditionPassCatalog.PRESTIGE_REWARD_CRYSTALS.toLong(),
            powerCoins = p.powerCoins + ExpeditionPassCatalog.PRESTIGE_REWARD_COINS.toLong(),
            zordMaterials = nextMats,
            expeditionStats = nextStats,
        )
        snap.copy(profile = nextProfile) to
            "Prestige Cache #$nextClaimed: +${ExpeditionPassCatalog.PRESTIGE_REWARD_EXPEDITION_GEMS} Exp Gems • +${ExpeditionPassCatalog.PRESTIGE_REWARD_MAT_Z} Mat Z"
    }

    override suspend fun claimAllExpeditionPassRewards(
        profile: PlayerProfile,
    ): Result<String> = mutateSnapshot { snap ->
        val p = applyIntegrityRepairIfNeeded(snap.profile)
        val domain = p.toDomain()
        val passSnap = ExpeditionPassCatalog.computeSnapshot(domain)
        val addedClaimIds = mutableListOf<String>()
        val claimableLevels = (1..passSnap.currentLevel)
            .mapNotNull { lvl ->
                val check = com.example.model.SecureRewardClaimEngine.validateExpeditionPassLevelClaim(domain, lvl)
                if (check is com.example.model.SecureRewardClaimEngine.ClaimValidationResult.Eligible) {
                    addedClaimIds += check.claimId
                    ExpeditionPassCatalog.getLevel(lvl)
                } else null
            }
        val eligiblePrestigeCycles = mutableListOf<Int>()
        for (offset in 1..passSnap.claimablePrestigeCycles) {
            val cycleIdx = passSnap.prestigeClaimedCycles + offset
            val pid = com.example.model.SecureRewardClaimEngine.expeditionPassPrestigeClaimId(cycleIdx)
            if (pid !in p.claimedRewardLedger) {
                eligiblePrestigeCycles += cycleIdx
                addedClaimIds += pid
            }
        }
        val claimablePrestige = eligiblePrestigeCycles.size

        if (claimableLevels.isEmpty() && claimablePrestige <= 0) {
            throw IllegalStateException("No unlocked Expedition Pass rewards ready to claim!")
        }

        val addedKeys = mutableListOf<String>()
        var expGemsDelta = 0L
        var coinsDelta = 0L
        var crystalsDelta = 0L
        var coresDelta = 0L
        var alloysDelta = 0L
        val nextMats = p.zordMaterials.toMutableMap()
        val nextGems = p.colorGems.toMutableMap()
        val nextSuits = p.unlockedSuitIds.toMutableList()
        val nextCosmetics = p.unlockedCosmeticIds.toMutableList()

        for (lvl in claimableLevels) {
            addedKeys += ExpeditionPassCatalog.levelClaimKey(lvl.level)
            expGemsDelta += lvl.expeditionGems
            coinsDelta += lvl.powerCoins
            crystalsDelta += lvl.morphinCrystals
            coresDelta += lvl.upgradeCores
            alloysDelta += lvl.zordAlloys
            if (lvl.materialX > 0) nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + lvl.materialX
            if (lvl.materialY > 0) nextMats[ZordMaterialId.Y.key] = (nextMats[ZordMaterialId.Y.key] ?: 0L) + lvl.materialY
            if (lvl.materialZ > 0) nextMats[ZordMaterialId.Z.key] = (nextMats[ZordMaterialId.Z.key] ?: 0L) + lvl.materialZ
            if (lvl.gemColor != null && lvl.gemTier != null && lvl.gemAmount > 0) {
                val gKey = lvl.gemColor.crystalKey(lvl.gemTier)
                nextGems[gKey] = (nextGems[gKey] ?: 0L) + lvl.gemAmount.toLong()
            }
            if (!lvl.suitFormId.isNullOrBlank() && lvl.suitFormId !in nextSuits) {
                nextSuits += lvl.suitFormId
            }
            if (!lvl.cosmeticUnlockId.isNullOrBlank() && lvl.cosmeticUnlockId !in nextCosmetics) {
                nextCosmetics += lvl.cosmeticUnlockId
            }
            if (lvl.level == ExpeditionPassCatalog.MAX_LEVEL && "title_centurion_prime" !in nextCosmetics) {
                nextCosmetics += "title_centurion_prime"
            }
        }

        val nextStats = p.expeditionStats.toMutableMap()
        if (claimablePrestige > 0) {
            expGemsDelta += claimablePrestige.toLong() * ExpeditionPassCatalog.PRESTIGE_REWARD_EXPEDITION_GEMS
            crystalsDelta += claimablePrestige.toLong() * ExpeditionPassCatalog.PRESTIGE_REWARD_CRYSTALS
            coinsDelta += claimablePrestige.toLong() * ExpeditionPassCatalog.PRESTIGE_REWARD_COINS
            nextMats[ZordMaterialId.Z.key] = (nextMats[ZordMaterialId.Z.key] ?: 0L) +
                claimablePrestige.toLong() * ExpeditionPassCatalog.PRESTIGE_REWARD_MAT_Z
            nextStats["prestige_claimed"] = (passSnap.prestigeClaimedCycles + claimablePrestige).toLong()
        }

        val nextProfile = p.copy(
            claimedExpeditionPassLevels = (p.claimedExpeditionPassLevels + addedKeys).distinct(),
            claimedRewardLedger = com.example.model.SecureRewardClaimEngine.appendToLedger(p.claimedRewardLedger, addedClaimIds),
            expeditionGems = p.expeditionGems + expGemsDelta,
            powerCoins = p.powerCoins + coinsDelta,
            morphinCrystals = p.morphinCrystals + crystalsDelta,
            upgradeCores = p.upgradeCores + coresDelta,
            zordAlloys = p.zordAlloys + alloysDelta,
            zordMaterials = nextMats,
            colorGems = nextGems,
            unlockedSuitIds = nextSuits.distinct(),
            unlockedCosmeticIds = nextCosmetics.distinct(),
            expeditionStats = nextStats,
        )
        val parts = buildList {
            if (claimableLevels.isNotEmpty()) add("${claimableLevels.size} Pass Lv.")
            if (claimablePrestige > 0) add("$claimablePrestige Prestige")
            if (expGemsDelta > 0) add("+$expGemsDelta Exp Gems")
            if (coinsDelta > 0) add("+$coinsDelta Coins")
            if (crystalsDelta > 0) add("+$crystalsDelta Crystals")
        }
        snap.copy(profile = nextProfile) to "Claimed All: ${parts.joinToString(" • ")}"
    }

    override suspend fun purchaseExpeditionShopItem(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        listingId: String,
    ): Result<String> = mutateSnapshot { snap ->
        val listing = ExpeditionShopCatalog.getListing(listingId)
            ?: throw IllegalArgumentException("Unknown Expedition Shop item")
        val p = snap.profile
        val domainProfile = p.toDomain()
        if (!ExpeditionShopCatalog.isListingUnlocked(listing, domainProfile)) {
            throw IllegalStateException(ExpeditionShopCatalog.lockReason(listing))
        }
        if (p.expeditionGems < listing.expeditionGemPrice) {
            throw IllegalStateException("Need ${listing.expeditionGemPrice} Expedition Gems (have ${p.expeditionGems})!")
        }

        val nextProfile = p.copy(expeditionGems = max(0L, p.expeditionGems - listing.expeditionGemPrice))
        var nextRangers = snap.rangers
        var nextZords = snap.zords
        val summary: String

        if (listing.isZord) {
            val existing = nextZords.find { it.zordId == listing.targetId }
            if (listing.autoAssembleZordIfLocked && (existing == null || !existing.unlocked)) {
                nextZords = updateOrAddZord(nextZords, listing.targetId) {
                    it.copy(unlocked = true, level = max(1L, it.level), stars = max(1L, it.stars))
                }
                summary = "Assembled ${listing.title}!"
            } else {
                nextZords = updateOrAddZord(nextZords, listing.targetId) {
                    it.copy(shards = it.shards + listing.gemQuantity.toLong())
                }
                summary = "Acquired +${listing.gemQuantity} ${listing.title} Gems!"
            }
        } else {
            nextRangers = updateOrAddRanger(nextRangers, listing.targetId) {
                it.copy(shards = it.shards + listing.gemQuantity.toLong())
            }
            summary = "Acquired +${listing.gemQuantity} ${listing.title}!"
        }
        snap.copy(profile = nextProfile, rangers = nextRangers, zords = nextZords) to summary
    }

    private fun updateOrAddRanger(
        list: List<OfflineRangerDto>,
        rangerId: String,
        transform: (OfflineRangerDto) -> OfflineRangerDto,
    ): List<OfflineRangerDto> {
        val index = list.indexOfFirst { it.rangerId == rangerId }
        return if (index >= 0) {
            list.toMutableList().apply { this[index] = transform(this[index]) }
        } else {
            list + transform(OfflineRangerDto(rangerId = rangerId))
        }
    }

    private fun updateOrAddZord(
        list: List<OfflineZordDto>,
        zordId: String,
        transform: (OfflineZordDto) -> OfflineZordDto,
    ): List<OfflineZordDto> {
        val index = list.indexOfFirst { it.zordId == zordId }
        return if (index >= 0) {
            list.toMutableList().apply { this[index] = transform(this[index]) }
        } else {
            list + transform(OfflineZordDto(zordId = zordId))
        }
    }

    private fun OfflineProfileDto.toDomain(): PlayerProfile = PlayerProfile(
        id = userId,
        userId = userId,
        callsign = callsign,
        level = level,
        xp = xp,
        powerCoins = powerCoins,
        morphinCrystals = morphinCrystals,
        supplyKeys = supplyKeys,
        upgradeCores = upgradeCores,
        zordAlloys = zordAlloys,
        zordMaterials = zordMaterials,
        pvpRating = pvpRating,
        pvpWins = pvpWins,
        passXp = passXp,
        activeSeasonPassId = activeSeasonPassId,
        passXpByTrack = passXpByTrack,
        passPremiumUnlocked = false,
        claimedPassTiers = claimedPassTiers,
        gridCreds = gridCreds,
        unlockedSuitIds = unlockedSuitIds,
        equippedSuits = equippedSuits,
        completedPassActs = completedPassActs,
        squadIds = squadIds,
        squadFormation = squadFormation,
        colorGems = colorGems,
        activeZordId = activeZordId,
        activeCombinedZordId = activeCombinedZordId,
        multiZordIds = multiZordIds,
        clanId = "",
        completedMissions = completedMissions,
        missionStars = missionStars,
        claimedChapterChests = claimedChapterChests,
        dailyResetKey = dailyResetKey,
        dailyProgress = dailyProgress,
        dailyCrystalTrialRuns = dailyCrystalTrialRuns,
        claimedDailyMissionIds = claimedDailyMissionIds,
        equippedTitleId = equippedTitleId,
        equippedPlateId = equippedPlateId,
        equippedInsigniaId = equippedInsigniaId,
        favoriteRangerId = favoriteRangerId,
        unlockedCosmeticIds = unlockedCosmeticIds,
        equippedZordCosmeticId = equippedZordCosmeticId,
        equippedAbilityVfxId = equippedAbilityVfxId,
        equippedRangerVfx = equippedRangerVfx,
        equippedZordAuras = equippedZordAuras,
        towerProgress = towerProgress,
        claimedTowerMilestones = claimedTowerMilestones,
        combatStats = combatStats,
        friendUids = friendUids,
        leaderboardOptIn = leaderboardOptIn,
        totalBattlesWon = totalBattlesWon,
        raidAttacksToday = raidAttacksToday,
        activeFormationSlot = activeFormationSlot,
        savedFormations = savedFormations,
        carrierConfigurations = carrierConfigurations,
        expeditionGems = expeditionGems,
        activeExpeditions = activeExpeditions,
        completedExpeditionCounts = completedExpeditionCounts,
        expeditionPassXp = expeditionPassXp,
        claimedExpeditionPassLevels = claimedExpeditionPassLevels,
        expeditionStats = expeditionStats,
        missionSelectedDifficulties = missionSelectedDifficulties,
        missionDifficultyClears = missionDifficultyClears,
        codexDiscoveries = codexDiscoveries,
        claimedCodexRewards = claimedCodexRewards,
        bossAdaptationMemory = bossAdaptationMemory,
        specOpsCrystals = specOpsCrystals,
        specOpsWeekKey = specOpsWeekKey,
        specOpsWeeklyClears = specOpsWeeklyClears,
        specOpsDifficultyClears = specOpsDifficultyClears,
        specOpsChallengeProgress = specOpsChallengeProgress,
        specOpsClaimedChallenges = specOpsClaimedChallenges,
        specOpsShopPurchases = specOpsShopPurchases,
        activeMasterId = activeMasterId,
        committedMasterIds = committedMasterIds,
        completedMasterIds = completedMasterIds,
        masterLevels = masterLevels,
        masterXp = masterXp,
        completedMasterChallengeIds = completedMasterChallengeIds,
        activeMasterFocusNodes = activeMasterFocusNodes,
        claimedMasterRewardIds = claimedMasterRewardIds,
        masterProgressionResetVersion = masterProgressionResetVersion,
        claimedBattlizerSelections = claimedBattlizerSelections,
        activityBestStars = activityBestStars,
        activityBestScores = activityBestScores,
        completedCampaignActs = completedCampaignActs,
        claimedActCompletionRewards = claimedActCompletionRewards,
        claimedActMilestones = claimedActMilestones,
        completedActChallenges = completedActChallenges,
        claimedActChallenges = claimedActChallenges,
        claimedActMasteryRewards = claimedActMasteryRewards,
        claimedStarMilestones = claimedStarMilestones,
        expeditionBestStars = expeditionBestStars,
        expeditionBestScores = expeditionBestScores,
        expeditionLegacyGrades = expeditionLegacyGrades,
        gridDungeonCredits = gridDungeonCredits,
        unlockedMachineWeaponIds = unlockedMachineWeaponIds,
        equippedMachineWeapons = equippedMachineWeapons,
        selectedMachineWeaponPassives = selectedMachineWeaponPassives,
        gridDungeonBossClears = gridDungeonBossClears,
        gridDungeonWeeklyMondoClearWeek = gridDungeonWeeklyMondoClearWeek,
        gridDungeonChestsOpened = gridDungeonChestsOpened,
        gridDungeonSupplyKeys = gridDungeonSupplyKeys,
        gridDungeonSupplyChestsOpened = gridDungeonSupplyChestsOpened,
        gridDungeonShopPurchases = gridDungeonShopPurchases,
        gridDungeonExploredRooms = gridDungeonExploredRooms,
        gridDungeonSolvedPuzzles = gridDungeonSolvedPuzzles,
        gridDungeonDiscoveredPuzzles = gridDungeonDiscoveredPuzzles,
        gridDungeonWeeklyItems = gridDungeonWeeklyItems,
        gridDungeonPermanentItems = gridDungeonPermanentItems,
        gridDungeonDiscoveredSecrets = gridDungeonDiscoveredSecrets,
        gridDungeonWeeklyClearedRooms = gridDungeonWeeklyClearedRooms,
        gridDungeonWeekKey = gridDungeonWeekKey,
        gridDungeonJournalEntries = gridDungeonJournalEntries,
        completedTutorialIds = completedTutorialIds,
        visitedTutorialSections = visitedTutorialSections,
        settingsBrightness = settingsBrightness,
        settingsScreenShake = settingsScreenShake,
        settingsMasterVolume = settingsMasterVolume,
        settingsMusicVolume = settingsMusicVolume,
        settingsSfxVolume = settingsSfxVolume,
        settingsMuted = settingsMuted,
        settingsHaptics = settingsHaptics,
        settingsReducedFlashes = settingsReducedFlashes,
        settingsNotifications = settingsNotifications,
        settingsFontSizeScale = settingsFontSizeScale,
        settingsTextFontFamily = settingsTextFontFamily,
        claimedRewardLedger = claimedRewardLedger,
        gridDungeonChallengeClears = gridDungeonChallengeClears,
        selectedChallengeWeaponPerks = selectedChallengeWeaponPerks,
        specOpsMissionWeaponAssignments = com.example.model.SpecialOpsWeaponCatalog.ensureCompleteAssignments(specOpsMissionWeaponAssignments),
        endlessArenaBestWave = endlessArenaBestWave,
        rewardIntegrityRepairedVersion = rewardIntegrityRepairedVersion,
    )

    private fun OfflineRangerDto.toDomain(): OwnedRanger = OwnedRanger(
        id = rangerId,
        userId = OFFLINE_USER_ID,
        rangerId = rangerId,
        unlocked = unlocked,
        shards = shards,
        level = level,
        stars = stars,
        prestigeLevel = prestigeLevel,
        moveRanks = moveRanks,
        weaponRank = weaponRank,
        equippedWeaponEnhancements = equippedWeaponEnhancements,
        equippedAlternateWeaponId = equippedAlternateWeaponId,
        selectedMachinePassiveId = selectedMachinePassiveId,
    )

    override suspend fun toggleWeaponEnhancement(
        owned: OwnedRanger,
        enhancementId: String,
    ): Result<String> = mutateSnapshot { snap ->
        val current = snap.rangers.find { it.rangerId == owned.rangerId }
            ?: throw IllegalStateException("Ranger not found.")
        if (!current.unlocked) throw IllegalStateException("Unlock this Ranger first.")
        val enh = WeaponOverhaulCatalog.enhancementsFor(owned.rangerId)
            .firstOrNull { it.id == enhancementId }
            ?: throw IllegalArgumentException("Enhancement not found for this Ranger.")
        if (current.weaponRank.toInt() < enh.unlockWeaponLevel) {
            throw IllegalStateException("Requires Weapon Lv.${enh.unlockWeaponLevel} to unlock ${enh.title}.")
        }
        val list = current.equippedWeaponEnhancements.toMutableList()
        val msg = if (enhancementId in list) {
            list.remove(enhancementId)
            "Unequipped ${enh.title}."
        } else {
            if (list.size >= WeaponOverhaulCatalog.MAX_EQUIPPED_ENHANCEMENTS) {
                throw IllegalStateException("Maximum ${WeaponOverhaulCatalog.MAX_EQUIPPED_ENHANCEMENTS} weapon enhancements equipped. Unequip one first.")
            }
            list.add(enhancementId)
            "Equipped ${enh.title}!"
        }
        val nextRangers = updateOrAddRanger(snap.rangers, owned.rangerId) {
            it.copy(equippedWeaponEnhancements = list)
        }
        snap.copy(rangers = nextRangers) to msg
    }

    override suspend fun setMissionSelectedDifficulty(
        profile: PlayerProfile,
        missionId: String,
        difficulty: StoryDifficulty,
    ): Result<Unit> = mutateSnapshot { snap ->
        val p = snap.profile
        if (!StoryDifficultyEngine.isDifficultyUnlocked(
                missionId = missionId,
                difficulty = difficulty,
                missionStars = p.missionStars,
                difficultyClears = p.missionDifficultyClears,
            )
        ) {
            throw IllegalStateException("${difficulty.label} difficulty is still locked for this mission.")
        }
        val nextMap = p.missionSelectedDifficulties + (missionId to difficulty.id)
        snap.copy(profile = p.copy(missionSelectedDifficulties = nextMap)) to Unit
    }

    override suspend fun recordCodexBattleObservations(
        profile: PlayerProfile,
        codexDelta: Map<String, String>,
        bossAdaptationUpdates: Map<String, String>,
    ): Result<Unit> {
        if (codexDelta.isEmpty() && bossAdaptationUpdates.isEmpty()) return Result.success(Unit)
        return mutateSnapshot { snap ->
            val p = snap.profile
            val mergedCodex = p.codexDiscoveries.toMutableMap()
            codexDelta.forEach { (enemyKey, encodedDelta) ->
                val existing = CodexEnemyRecord.decode(enemyKey, mergedCodex[enemyKey])
                val incoming = CodexEnemyRecord.decode(enemyKey, encodedDelta)
                mergedCodex[enemyKey] = existing.merge(incoming).encode()
            }
            val mergedBoss = p.bossAdaptationMemory.toMutableMap()
            bossAdaptationUpdates.forEach { (bossKey, encoded) ->
                mergedBoss[bossKey] = encoded
            }
            snap.copy(
                profile = p.copy(
                    codexDiscoveries = mergedCodex,
                    bossAdaptationMemory = mergedBoss,
                ),
            ) to Unit
        }
    }

    override suspend fun claimCodexReward(
        profile: PlayerProfile,
        rewardKey: String,
    ): Result<String> = mutateSnapshot { snap ->
        val p = snap.profile
        if (rewardKey in p.claimedCodexRewards) {
            throw IllegalStateException("Codex reward already claimed.")
        }
        val reward = CombatCodexEngine.findRewardByKey(rewardKey)
            ?: throw IllegalArgumentException("Unknown Codex reward.")
        val summary = CombatCodexEngine.buildSummary(
            codexDiscoveries = p.codexDiscoveries,
            claimedCodexRewards = p.claimedCodexRewards,
        )
        if (!CombatCodexEngine.isRewardEligible(rewardKey, summary, p.claimedCodexRewards)) {
            throw IllegalStateException("Research target not yet reached.")
        }
        val nextGems = p.colorGems.toMutableMap()
        if (reward.gemColor != null && reward.gemTier != null && reward.gemAmount > 0) {
            val key = reward.gemColor.crystalKey(reward.gemTier)
            nextGems[key] = (nextGems[key] ?: 0L) + reward.gemAmount.toLong()
        }
        val nextSuits = if (!reward.suitFormId.isNullOrBlank()) {
            (p.unlockedSuitIds + reward.suitFormId).distinct().take(150)
        } else {
            p.unlockedSuitIds
        }
        val unlockedSuitName = reward.suitFormId?.let { BattlePassCatalog.getSuitForm(it)?.name }
        val nextProfile = p.copy(
            powerCoins = p.powerCoins + reward.coins.toLong(),
            morphinCrystals = p.morphinCrystals + reward.crystals.toLong(),
            upgradeCores = p.upgradeCores + reward.upgradeCores.toLong(),
            zordAlloys = p.zordAlloys + reward.zordAlloys.toLong(),
            supplyKeys = p.supplyKeys + reward.supplyKeys.toLong(),
            colorGems = nextGems,
            unlockedSuitIds = nextSuits,
            claimedCodexRewards = (p.claimedCodexRewards + rewardKey).distinct(),
        )
        val suitSuffix = if (unlockedSuitName != null) " • Unlocked Suit: $unlockedSuitName!" else ""
        snap.copy(profile = nextProfile) to "Claimed ${reward.title}!$suitSuffix"
    }

    override suspend fun claimAllCodexRewards(
        profile: PlayerProfile,
        section: CodexRewardSection,
    ): Result<String> = mutateSnapshot { snap ->
        val p = snap.profile
        val summary = CombatCodexEngine.buildSummary(
            codexDiscoveries = p.codexDiscoveries,
            claimedCodexRewards = p.claimedCodexRewards,
        )
        val claimableKeys = CombatCodexEngine.claimableRewardKeysForSection(
            summary = summary,
            claimedCodexRewards = p.claimedCodexRewards,
            section = section,
        )
        if (claimableKeys.isEmpty()) {
            throw IllegalStateException("No claimable Combat Codex ${section.label} rewards.")
        }
        var totalCoins = 0L
        var totalCrystals = 0L
        var totalCores = 0L
        var totalAlloys = 0L
        var totalKeys = 0L
        val nextGems = p.colorGems.toMutableMap()
        val nextSuits = p.unlockedSuitIds.toMutableList()
        val newlyUnlockedSuitNames = mutableListOf<String>()
        val claimedNow = mutableListOf<String>()
        claimableKeys.forEach { key ->
            val reward = CombatCodexEngine.findRewardByKey(key) ?: return@forEach
            claimedNow += key
            totalCoins += reward.coins.toLong()
            totalCrystals += reward.crystals.toLong()
            totalCores += reward.upgradeCores.toLong()
            totalAlloys += reward.zordAlloys.toLong()
            totalKeys += reward.supplyKeys.toLong()
            if (reward.gemColor != null && reward.gemTier != null && reward.gemAmount > 0) {
                val cKey = reward.gemColor.crystalKey(reward.gemTier)
                nextGems[cKey] = (nextGems[cKey] ?: 0L) + reward.gemAmount.toLong()
            }
            if (!reward.suitFormId.isNullOrBlank() && reward.suitFormId !in nextSuits) {
                nextSuits += reward.suitFormId
                BattlePassCatalog.getSuitForm(reward.suitFormId)?.name?.let { newlyUnlockedSuitNames += it }
            }
        }
        if (claimedNow.isEmpty()) {
            throw IllegalStateException("No claimable Combat Codex ${section.label} rewards.")
        }
        val nextProfile = p.copy(
            powerCoins = p.powerCoins + totalCoins,
            morphinCrystals = p.morphinCrystals + totalCrystals,
            upgradeCores = p.upgradeCores + totalCores,
            zordAlloys = p.zordAlloys + totalAlloys,
            supplyKeys = p.supplyKeys + totalKeys,
            colorGems = nextGems,
            unlockedSuitIds = nextSuits.distinct().take(150),
            claimedCodexRewards = (p.claimedCodexRewards + claimedNow).distinct(),
        )
        val parts = buildList {
            if (totalCoins > 0L) add("+$totalCoins Coins")
            if (totalCrystals > 0L) add("+$totalCrystals Crystals")
            if (totalCores > 0L) add("+$totalCores Cores")
            if (totalAlloys > 0L) add("+$totalAlloys Alloys")
            if (totalKeys > 0L) add("+$totalKeys Keys")
            if (newlyUnlockedSuitNames.isNotEmpty()) add("+${newlyUnlockedSuitNames.size} Alt Suit(s)")
        }
        snap.copy(profile = nextProfile) to
            "Claimed ${claimedNow.size} Codex ${section.label} Reward(s): ${parts.joinToString(" • ")}"
    }

    override suspend fun setZordForm(
        owned: OwnedZord,
        formId: String,
    ): Result<String> = mutateSnapshot { snap ->
        val existing = snap.zords.find { it.zordId == owned.zordId }
            ?: throw IllegalStateException("Zord not found.")
        if (!existing.unlocked) throw IllegalStateException("Unlock this Zord before transforming.")
        if (!ZordTransformationCatalog.isValidFormFor(owned.zordId, formId)) {
            throw IllegalArgumentException("Invalid transformation mode for ${owned.zordId}.")
        }
        val spec = ZordTransformationCatalog.specFor(owned.zordId)
            ?: throw IllegalArgumentException("This Zord does not have alternate transformation forms.")
        val formDef = spec.formById(formId)
        val nextZords = updateOrAddZord(snap.zords, owned.zordId) {
            it.copy(selectedFormId = formDef.formId)
        }
        snap.copy(zords = nextZords) to
            "${GameCatalog.getZord(owned.zordId)?.name ?: owned.zordId} transformed to ${formDef.displayName}!"
    }

    override suspend fun recordSpecialOpsResult(
        profile: PlayerProfile,
        operationId: String,
        difficulty: SpecialOpsDifficulty,
        weekKey: String,
        victory: Boolean,
        usedZordPhase: Boolean,
        battleInstanceId: String?,
        masterDropRoll: Int?,
    ): Result<String> = recordSpecialOpsResultInternal(
        operationId = operationId,
        difficulty = difficulty,
        weekKey = weekKey,
        victory = victory,
        usedZordPhase = usedZordPhase,
        battleInstanceId = battleInstanceId,
        masterDropRoll = masterDropRoll,
    ).map { it.first }

    private suspend fun recordSpecialOpsResultInternal(
        operationId: String,
        difficulty: SpecialOpsDifficulty,
        weekKey: String,
        victory: Boolean,
        usedZordPhase: Boolean,
        battleInstanceId: String?,
        masterDropRoll: Int?,
    ): Result<Pair<String, Boolean>> = mutateSnapshot { snap ->
        val op = SpecialOpsCatalog.operationById(operationId)
            ?: throw IllegalArgumentException("Unknown Special Operation: $operationId")
        val p = snap.profile
        val battleClaimId = battleClaimIdOrNull(battleInstanceId)
        if (battleClaimId != null && battleClaimId in p.claimedRewardLedger) {
            return@mutateSnapshot snap to ("Special Ops result already recorded." to true)
        }
        val sameWeek = p.specOpsWeekKey == weekKey
        val weeklyClears = if (sameWeek) p.specOpsWeeklyClears.toMutableMap() else mutableMapOf()
        val diffClears = if (sameWeek) p.specOpsDifficultyClears.toMutableMap() else mutableMapOf()
        val challengeProg = if (sameWeek) p.specOpsChallengeProgress.toMutableMap() else mutableMapOf()
        val claimedChallenges = if (sameWeek) p.specOpsClaimedChallenges else emptyList()
        val shopPurchases = if (sameWeek) {
            p.specOpsShopPurchases
        } else {
            p.specOpsShopPurchases.filterKeys { it.startsWith("life_") }
        }

        if (!victory) {
            val nextLedger = if (battleClaimId != null) {
                SecureRewardClaimEngine.appendToLedger(p.claimedRewardLedger, listOf(battleClaimId))
            } else {
                p.claimedRewardLedger
            }
            val nextP = p.copy(
                powerCoins = p.powerCoins + 55L,
                passXp = p.passXp + 25L,
                specOpsWeekKey = weekKey,
                specOpsWeeklyClears = weeklyClears,
                specOpsDifficultyClears = diffClears,
                specOpsChallengeProgress = challengeProg,
                specOpsClaimedChallenges = claimedChallenges,
                specOpsShopPurchases = shopPurchases,
                claimedRewardLedger = nextLedger,
            )
            return@mutateSnapshot snap.copy(profile = nextP) to ("Consolation supplies recovered (+55 Coins)." to false)
        }

        val clearKey = SpecialOpsCatalog.difficultyClearKey(weekKey, operationId, difficulty)
        val isFirstClear = (diffClears[clearKey] ?: 0L) == 0L
        val arenaBonus = when (op.arenaMode) {
            com.example.model.SpecialOpsArenaMode.STANDARD_ARENA ->
                if (isFirstClear) SpecialOpsCatalog.activeStandardArenaModifier(weekKey).crystalBonus else 10L
            com.example.model.SpecialOpsArenaMode.APEX_ARENA ->
                if (isFirstClear) SpecialOpsCatalog.activeApexArenaModifier(weekKey).crystalBonus else 15L
            com.example.model.SpecialOpsArenaMode.ROTATING_OPERATION -> 0L
        }
        val crystalsEarned = (if (isFirstClear) difficulty.firstClearCrystals else difficulty.repeatClearCrystals) + arenaBonus
        val coinsEarned = (difficulty.bonusCoins + op.arenaTier * 120).toLong()
        val alloysEarned = (difficulty.bonusAlloys + (if (op.arenaMode != com.example.model.SpecialOpsArenaMode.ROTATING_OPERATION) 1 else 0)).toLong()
        val coresEarned = (difficulty.bonusCores + (if (op.arenaMode != com.example.model.SpecialOpsArenaMode.ROTATING_OPERATION) 1 else 0)).toLong()
        val passXpEarned = (110 + difficulty.ordinal * 45).toLong()
        val shardQty = (op.rewardShardAmount + difficulty.ordinal).toLong()

        weeklyClears[operationId] = (weeklyClears[operationId] ?: 0L) + 1L
        diffClears[clearKey] = (diffClears[clearKey] ?: 0L) + 1L
        challengeProg["ops_clears"] = (challengeProg["ops_clears"] ?: 0L) + 1L
        if (op.arenaMode == com.example.model.SpecialOpsArenaMode.STANDARD_ARENA) {
            challengeProg["standard_arena_clears"] = (challengeProg["standard_arena_clears"] ?: 0L) + 1L
        }
        if (op.arenaMode == com.example.model.SpecialOpsArenaMode.APEX_ARENA) {
            challengeProg["apex_arena_clears"] = (challengeProg["apex_arena_clears"] ?: 0L) + 1L
        }
        if (difficulty.ordinal >= SpecialOpsDifficulty.VETERAN.ordinal) {
            challengeProg["veteran_plus_clears"] = (challengeProg["veteran_plus_clears"] ?: 0L) + 1L
        }
        if (difficulty.ordinal >= SpecialOpsDifficulty.NIGHTFALL.ordinal) {
            challengeProg["nightfall_clears"] = (challengeProg["nightfall_clears"] ?: 0L) + 1L
        }
        if (difficulty == SpecialOpsDifficulty.MASTER) {
            challengeProg["master_clears"] = (challengeProg["master_clears"] ?: 0L) + 1L
        }
        if ((op.isZordOperation || usedZordPhase) && op.allowZords) {
            challengeProg["zord_ops_clears"] = (challengeProg["zord_ops_clears"] ?: 0L) + 1L
        }

        // Persist permanent mission-to-weapon assignments and roll Master Difficulty percentage drop
        val permanentAssignments = SpecialOpsWeaponCatalog.ensureCompleteAssignments(p.specOpsMissionWeaponAssignments)
        var nextUnlockedWeapons = p.unlockedMachineWeaponIds
        var extraCrystalsFromDupWeapon = 0L
        var weaponDropBanner = ""
        if (difficulty == SpecialOpsDifficulty.MASTER && op.arenaMode == com.example.model.SpecialOpsArenaMode.ROTATING_OPERATION) {
            val assignedWeapon = SpecialOpsWeaponCatalog.assignedWeaponForMission(operationId, permanentAssignments)
            if (assignedWeapon != null && !assignedWeapon.isSoloArenaExclusive) {
                val roll = (masterDropRoll ?: PvEBattleRewardTransactionEngine.deterministicMasterDropRoll(battleInstanceId)).coerceIn(0, 99)
                if (roll < assignedWeapon.masterDropChancePct) {
                    if (assignedWeapon.id in nextUnlockedWeapons) {
                        extraCrystalsFromDupWeapon = 65L
                        weaponDropBanner = " • Duplicate ${assignedWeapon.name} (+65 Spec Ops Crystals)"
                    } else {
                        nextUnlockedWeapons = (nextUnlockedWeapons + assignedWeapon.id).distinct()
                        weaponDropBanner = " • EXCLUSIVE DROP: ${assignedWeapon.name}!"
                    }
                }
            }
        }

        val todayKey = DailyMissionCatalog.currentUtcDateKey()
        val terraWeekKey = com.example.model.TerraVentureCatalog.currentWeeklyKey()
        val nextDailyProgress = if (p.dailyResetKey == todayKey) p.dailyProgress.toMutableMap() else mutableMapOf()
        nextDailyProgress["battles_won"] = (nextDailyProgress["battles_won"] ?: 0L) + 1L
        val nextCombatStats = p.combatStats.toMutableMap()
        val wkBattlesKey = com.example.model.TerraVentureCatalog.weeklyStatKey("battles_won", terraWeekKey)
        nextCombatStats[wkBattlesKey] = (nextCombatStats[wkBattlesKey] ?: 0L) + 1L
        if ((op.isZordOperation || usedZordPhase) && op.allowZords) {
            nextDailyProgress["zord_deploys"] = (nextDailyProgress["zord_deploys"] ?: 0L) + 1L
            nextCombatStats["zord_deploys"] = (nextCombatStats["zord_deploys"] ?: 0L) + 1L
            val wkZordKey = com.example.model.TerraVentureCatalog.weeklyStatKey("zord_deploys", terraWeekKey)
            nextCombatStats[wkZordKey] = (nextCombatStats[wkZordKey] ?: 0L) + 1L
        }

        var nextP = p.copy(
            specOpsCrystals = p.specOpsCrystals + crystalsEarned + extraCrystalsFromDupWeapon,
            powerCoins = p.powerCoins + coinsEarned,
            zordAlloys = p.zordAlloys + alloysEarned,
            upgradeCores = p.upgradeCores + coresEarned,
            passXp = p.passXp + passXpEarned,
            totalBattlesWon = p.totalBattlesWon + 1L,
            dailyResetKey = todayKey,
            dailyProgress = nextDailyProgress,
            claimedDailyMissionIds = if (p.dailyResetKey == todayKey) p.claimedDailyMissionIds else emptyList(),
            dailyCrystalTrialRuns = if (p.dailyResetKey == todayKey) p.dailyCrystalTrialRuns else emptyMap(),
            combatStats = nextCombatStats,
            specOpsWeekKey = weekKey,
            specOpsWeeklyClears = weeklyClears,
            specOpsDifficultyClears = diffClears,
            specOpsChallengeProgress = challengeProg,
            specOpsClaimedChallenges = claimedChallenges,
            specOpsShopPurchases = shopPurchases,
            specOpsMissionWeaponAssignments = permanentAssignments,
            unlockedMachineWeaponIds = nextUnlockedWeapons,
        )
        val specOpsMasterXp = com.example.model.TerraVentureCatalog.specOpsMasterXpReward(difficulty.ordinal)
        com.example.model.TerraVentureCatalog.applyMasterXp(nextP.toDomain(), specOpsMasterXp)?.let { mOut ->
            nextP = nextP.copy(
                masterLevels = mOut.newLevelsMap,
                masterXp = mOut.newXpMap,
                completedMasterIds = mOut.newCompletedIds,
            )
        }
        var nextRangers = snap.rangers
        var nextZords = snap.zords
        if (shardQty > 0L && op.rewardShardTargetId.isNotBlank()) {
            if (op.isZordShardReward) {
                nextZords = updateOrAddZord(nextZords, op.rewardShardTargetId) { it.copy(shards = it.shards + shardQty) }
            } else {
                nextRangers = updateOrAddRanger(nextRangers, op.rewardShardTargetId) { it.copy(shards = it.shards + shardQty) }
            }
        }
        val finalP = if (battleClaimId != null) {
            nextP.copy(
                claimedRewardLedger = SecureRewardClaimEngine.appendToLedger(
                    nextP.claimedRewardLedger,
                    listOf(battleClaimId),
                ),
            )
        } else {
            nextP
        }
        val tag = if (isFirstClear) "First Clear" else "Repeat Clear"
        snap.copy(profile = finalP, rangers = nextRangers, zords = nextZords) to (
            "${op.title} [${difficulty.label}] ($tag): +${crystalsEarned + extraCrystalsFromDupWeapon} Spec Ops Crystals • +$coinsEarned Coins$weaponDropBanner" to false
            )
    }

    override suspend fun claimSpecialOpsChallenge(
        profile: PlayerProfile,
        challengeId: String,
        weekKey: String,
    ): Result<String> = mutateSnapshot { snap ->
        val challenge = SpecialOpsCatalog.weeklyChallengesForWeek(weekKey)
            .firstOrNull { it.id == challengeId }
            ?: throw IllegalArgumentException("Unknown Special Ops weekly challenge.")
        val p = snap.profile
        val sameWeek = p.specOpsWeekKey == weekKey
        val progressMap = if (sameWeek) p.specOpsChallengeProgress else emptyMap()
        val claimedList = if (sameWeek) p.specOpsClaimedChallenges else emptyList()
        if (challengeId in claimedList) {
            throw IllegalStateException("Weekly challenge already claimed.")
        }
        val progress = progressMap[challenge.metricKey] ?: 0L
        if (progress < challenge.targetCount) {
            throw IllegalStateException("Progress $progress/${challenge.targetCount} — complete more Special Ops first.")
        }
        val nextP = p.copy(
            specOpsCrystals = p.specOpsCrystals + challenge.rewardCrystals,
            powerCoins = p.powerCoins + challenge.bonusCoins.toLong(),
            specOpsWeekKey = weekKey,
            specOpsClaimedChallenges = (claimedList + challengeId).distinct(),
        )
        snap.copy(profile = nextP) to
            "Claimed ${challenge.title}: +${challenge.rewardCrystals} Spec Ops Crystals • +${challenge.bonusCoins} Coins!"
    }

    override suspend fun purchaseSpecialOpsShopItem(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        listingId: String,
        weekKey: String,
    ): Result<String> = mutateSnapshot { snap ->
        val listing = SpecialOpsCatalog.shopListingById(listingId)
            ?: throw IllegalArgumentException("Unknown Special Ops Shop item.")
        val p = snap.profile
        val sameWeek = p.specOpsWeekKey == weekKey
        val purchases = if (sameWeek) {
            p.specOpsShopPurchases.toMutableMap()
        } else {
            p.specOpsShopPurchases.filterKeys { it.startsWith("life_") }.toMutableMap()
        }
        val purchaseKey = SpecialOpsCatalog.shopPurchaseCountKey(listing, weekKey)
        val currentCount = (purchases[purchaseKey] ?: 0L).toInt()
        if (listing.weeklyLimit > 0 && currentCount >= listing.weeklyLimit) {
            throw IllegalStateException(
                if (listing.isOneTimeLifetimeUnlock) "Already purchased this one-time unlock." else "Weekly purchase limit reached (${listing.weeklyLimit}/${listing.weeklyLimit}).",
            )
        }
        if (p.specOpsCrystals < listing.crystalCost) {
            throw IllegalStateException("Need ${listing.crystalCost} Spec Ops Crystals (have ${p.specOpsCrystals}).")
        }
        purchases[purchaseKey] = (currentCount + 1).toLong()

        var nextP = p.copy(
            specOpsCrystals = max(0L, p.specOpsCrystals - listing.crystalCost),
            specOpsWeekKey = weekKey,
            specOpsShopPurchases = purchases,
        )
        var nextRangers = snap.rangers
        var nextZords = snap.zords
        val summary: String

        when (listing.kind) {
            SpecialOpsShopItemKind.RANGER_UNLOCK -> {
                val existing = nextRangers.find { it.rangerId == listing.targetId }
                if (existing != null && existing.unlocked) {
                    nextRangers = updateOrAddRanger(nextRangers, listing.targetId) {
                        it.copy(shards = it.shards + listing.duplicateRefundShards.toLong())
                    }
                    summary = "${listing.title} already owned — converted into +${listing.duplicateRefundShards} Shards!"
                } else {
                    nextRangers = updateOrAddRanger(nextRangers, listing.targetId) {
                        it.copy(unlocked = true, level = max(1L, it.level), stars = max(1L, it.stars))
                    }
                    summary = "Recruited ${listing.title} via Special Ops Shop!"
                }
            }
            SpecialOpsShopItemKind.RANGER_SHARDS -> {
                nextRangers = updateOrAddRanger(nextRangers, listing.targetId) {
                    it.copy(shards = it.shards + listing.amount.toLong())
                }
                summary = "Acquired +${listing.amount} ${listing.title}!"
            }
            SpecialOpsShopItemKind.ZORD_UNLOCK -> {
                val existing = nextZords.find { it.zordId == listing.targetId }
                if (existing != null && existing.unlocked) {
                    nextZords = updateOrAddZord(nextZords, listing.targetId) {
                        it.copy(shards = it.shards + listing.duplicateRefundShards.toLong())
                    }
                    summary = "${listing.title} already assembled — converted into +${listing.duplicateRefundShards} Shards!"
                } else {
                    nextZords = updateOrAddZord(nextZords, listing.targetId) {
                        it.copy(unlocked = true, level = max(1L, it.level), stars = max(1L, it.stars))
                    }
                    summary = "Commissioned ${listing.title} into your Zord Hangar!"
                }
            }
            SpecialOpsShopItemKind.ZORD_SHARDS -> {
                nextZords = updateOrAddZord(nextZords, listing.targetId) {
                    it.copy(shards = it.shards + listing.amount.toLong())
                }
                summary = "Acquired +${listing.amount} ${listing.title}!"
            }
            SpecialOpsShopItemKind.SUPPLY_PACK -> {
                when (listing.targetId) {
                    "upgrade_cores" -> {
                        nextP = nextP.copy(upgradeCores = nextP.upgradeCores + listing.amount.toLong())
                        summary = "Acquired +${listing.amount} Tactical Upgrade Cores!"
                    }
                    "zord_alloys" -> {
                        nextP = nextP.copy(zordAlloys = nextP.zordAlloys + listing.amount.toLong())
                        summary = "Acquired +${listing.amount} Spec Ops Zord Alloys!"
                    }
                    else -> {
                        nextP = nextP.copy(powerCoins = nextP.powerCoins + listing.amount * 50L)
                        summary = "Acquired ${listing.title}!"
                    }
                }
            }
        }
        snap.copy(profile = nextP, rangers = nextRangers, zords = nextZords) to summary
    }

    override suspend fun claimActMilestone(
        profile: PlayerProfile,
        actId: String,
        milestoneId: String,
    ): Result<String> = mutateSnapshot { snap ->
        val act = EarthPrimeCampaignCatalog.actById(actId)
            ?: throw IllegalArgumentException("Unknown Campaign Act: $actId")
        val milestone = act.milestones.find { it.id == milestoneId }
            ?: throw IllegalArgumentException("Unknown Act Milestone: $milestoneId")
        val p = snap.profile
        if (milestoneId in p.claimedActMilestones) {
            throw IllegalStateException("Milestone already claimed.")
        }
        val domain = p.toDomain()
        val earnedStars = EarthPrimeCampaignCatalog.earnedStarsForAct(domain, actId)
        val required = milestone.requiredStarsFor(act.maxStars)
        if (earnedStars < required) {
            throw IllegalStateException("Need $required★ in ${act.actNumeral} to claim ${milestone.title} (currently $earnedStars★).")
        }
        val nextP = p.copy(
            powerCoins = p.powerCoins + milestone.rewardCoins.toLong(),
            morphinCrystals = p.morphinCrystals + milestone.rewardCrystals.toLong(),
            supplyKeys = p.supplyKeys + milestone.rewardSupplyKeys.toLong(),
            zordAlloys = p.zordAlloys + milestone.rewardZordAlloys.toLong(),
            claimedActMilestones = (p.claimedActMilestones + milestoneId).distinct(),
        )
        snap.copy(profile = nextP) to
            "Claimed ${milestone.title}: +${milestone.rewardCoins} Coins • +${milestone.rewardCrystals} Crystals • +${milestone.rewardSupplyKeys} Keys • +${milestone.rewardZordAlloys} Alloys!"
    }

    override suspend fun claimActChallenge(
        profile: PlayerProfile,
        actId: String,
        challengeId: String,
    ): Result<String> = mutateSnapshot { snap ->
        val act = EarthPrimeCampaignCatalog.actById(actId)
            ?: throw IllegalArgumentException("Unknown Campaign Act: $actId")
        val challenge = act.challenges.find { it.id == challengeId }
            ?: throw IllegalArgumentException("Unknown Act Challenge: $challengeId")
        val p = snap.profile
        if (challengeId in p.claimedActChallenges) {
            throw IllegalStateException("Challenge reward already claimed.")
        }
        val domain = p.toDomain()
        if (!challenge.isCompleted(domain)) {
            throw IllegalStateException("Complete '${challenge.title}' before claiming its reward.")
        }
        val nextP = p.copy(
            powerCoins = p.powerCoins + challenge.rewardCoins.toLong(),
            morphinCrystals = p.morphinCrystals + challenge.rewardCrystals.toLong(),
            upgradeCores = p.upgradeCores + challenge.rewardCores.toLong(),
            completedActChallenges = (p.completedActChallenges + challengeId).distinct(),
            claimedActChallenges = (p.claimedActChallenges + challengeId).distinct(),
        )
        snap.copy(profile = nextP) to
            "Claimed ${challenge.title}: +${challenge.rewardCoins} Coins • +${challenge.rewardCrystals} Crystals • +${challenge.rewardCores} Cores!"
    }

    override suspend fun claimActMastery(
        profile: PlayerProfile,
        actId: String,
    ): Result<String> = mutateSnapshot { snap ->
        val act = EarthPrimeCampaignCatalog.actById(actId)
            ?: throw IllegalArgumentException("Unknown Campaign Act: $actId")
        val p = snap.profile
        if (actId in p.claimedActMasteryRewards) {
            throw IllegalStateException("${act.actNumeral} Mastery already claimed.")
        }
        val snapshot = EarthPrimeCampaignCatalog.evaluateActProgress(p.toDomain(), actId)
        if (!snapshot.masteryUnlocked) {
            throw IllegalStateException("Reach ${act.mastery.requiredStarPercent}% Stars and ${act.mastery.requiredCompletedChallenges} Challenges in ${act.actNumeral} first.")
        }
        val m = act.mastery
        val nextP = p.copy(
            powerCoins = p.powerCoins + m.rewardCoins.toLong(),
            morphinCrystals = p.morphinCrystals + m.rewardCrystals.toLong(),
            supplyKeys = p.supplyKeys + m.rewardSupplyKeys.toLong(),
            claimedActMasteryRewards = (p.claimedActMasteryRewards + actId).distinct(),
        )
        snap.copy(profile = nextP) to
            "Claimed ${m.title}: +${m.rewardCoins} Coins • +${m.rewardCrystals} Crystals • +${m.rewardSupplyKeys} Keys!"
    }

    private fun OfflineZordDto.toDomain(): OwnedZord = OwnedZord(
        id = zordId,
        userId = OFFLINE_USER_ID,
        zordId = zordId,
        unlocked = unlocked,
        shards = shards,
        level = level,
        stars = stars,
        prestigeLevel = prestigeLevel,
        reactorTier = reactorTier,
        chassisTier = chassisTier,
        passiveRanks = passiveRanks,
        componentLevels = componentLevels,
        selectedFormId = selectedFormId,
    )

    private fun OfflinePvpLogDto.toDomain(): PvpLog = PvpLog(
        id = id,
        userId = OFFLINE_USER_ID,
        opponentName = opponentName,
        opponentRating = opponentRating,
        victory = victory,
        ratingDelta = ratingDelta,
        zordUsedId = zordUsedId,
        createdAt = Timestamp(timestampSeconds, 0),
    )

    override suspend fun openGridDungeonChest(profile: PlayerProfile): Result<com.example.model.GridDungeonRewardBundle> = mutateSnapshot { snap ->
        val domain = com.example.model.GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(snap.profile.toDomain())
        val bundle = com.example.model.GridDungeonCatalog.rollDungeonChestRewards(
            unlockedMachineWeaponIds = domain.unlockedMachineWeaponIds.toSet(),
        )
        val nextDomain = com.example.model.GridDungeonProgressionEngine.computeChestOpenMutation(
            profile = domain,
            bundle = bundle,
        ).getOrThrow()
        val nextZords = snap.zords.map { z ->
            val added = bundle.zordCrystalsEarned[z.zordId] ?: 0
            if (added > 0) z.copy(shards = z.shards + added) else z
        }
        val nextP = snap.profile.applyGridDungeonDomainUpdate(nextDomain)
        snap.copy(profile = nextP, zords = nextZords) to bundle
    }

    override suspend fun openDungeonSupplyChest(
        profile: PlayerProfile,
        dungeonId: String,
        chestId: String,
        redemptionId: String?,
    ): Result<com.example.model.DungeonSupplyChestOpenResult> = mutateSnapshot { snap ->
        val chestDef = com.example.model.DungeonSupplyChestCatalog.chestById(chestId)
            ?: throw IllegalArgumentException("Unknown dungeon supply chest: $chestId")
        val domain = snap.profile.toDomain()
        val openResult = com.example.model.DungeonSupplyChestEngine.computeOpenDungeonSupplyChestMutation(
            profile = domain,
            chestDef = chestDef,
            presentingDungeonId = dungeonId,
            redemptionId = redemptionId,
        ).getOrThrow()
        val nextZords = snap.zords.map { z ->
            val added = openResult.rewards.zordCrystalsEarned[z.zordId] ?: 0
            if (added > 0) z.copy(shards = z.shards + added) else z
        }
        val nextP = snap.profile.applyGridDungeonDomainUpdate(openResult.updatedProfile)
        snap.copy(profile = nextP, zords = nextZords) to openResult
    }

    override suspend fun purchaseGridDungeonShopOffer(
        profile: PlayerProfile,
        offer: com.example.model.GridDungeonShopOfferDef,
    ): Result<String> = mutateSnapshot { snap ->
        val (nextDomain, msg) = com.example.model.GridDungeonProgressionEngine.computeShopPurchaseMutation(
            profile = snap.profile.toDomain(),
            offer = offer,
        ).getOrThrow()
        var nextRangers = snap.rangers
        var nextZords = snap.zords
        when (offer.rewardType) {
            com.example.model.GridDungeonShopRewardType.RANGER_CRYSTALS -> {
                nextRangers = snap.rangers.map { r ->
                    if (r.rangerId == offer.targetId) r.copy(shards = r.shards + offer.rewardAmount) else r
                }
            }
            com.example.model.GridDungeonShopRewardType.ZORD_CRYSTALS -> {
                nextZords = snap.zords.map { z ->
                    if (z.zordId == offer.targetId) z.copy(shards = z.shards + offer.rewardAmount) else z
                }
            }
            else -> Unit
        }
        val nextP = snap.profile.applyGridDungeonDomainUpdate(nextDomain)
        snap.copy(profile = nextP, rangers = nextRangers, zords = nextZords) to msg
    }

    override suspend fun saveGridDungeonExploration(
        profile: PlayerProfile,
        exploredRoomIds: List<String>,
        solvedPuzzleIds: List<String>,
        weeklyClearedRoomIds: List<String>,
        unlockedWeeklyItemIds: List<String>,
        triggeredBossRoomIds: List<String>,
        checkpointFloorCoord: String?,
        clearCheckpoint: Boolean,
        puzzleEffectKeys: List<String>,
        unlockedSecretRoomIds: List<String>,
        completedTriumphIds: List<String>,
        weekKey: String,
    ): Result<Unit> = mutateSnapshot { snap ->
        val nextDomain = com.example.model.GridDungeonProgressionEngine.computeExplorationMutation(
            profile = snap.profile.toDomain(),
            exploredRoomIds = exploredRoomIds,
            solvedPuzzleIds = solvedPuzzleIds,
            weeklyClearedRoomIds = weeklyClearedRoomIds,
            unlockedWeeklyItemIds = unlockedWeeklyItemIds,
            triggeredBossRoomIds = triggeredBossRoomIds,
            checkpointFloorCoord = checkpointFloorCoord,
            clearCheckpoint = clearCheckpoint,
            puzzleEffectKeys = puzzleEffectKeys,
            unlockedSecretRoomIds = unlockedSecretRoomIds,
            completedTriumphIds = completedTriumphIds,
            weekKey = weekKey,
        )
        val nextP = snap.profile.applyGridDungeonDomainUpdate(nextDomain)
        snap.copy(profile = nextP) to Unit
    }

    override suspend fun solveGridDungeonPuzzle(
        profile: PlayerProfile,
        room: com.example.model.GridRoomDef,
        evalResult: com.example.model.GridDungeonPuzzleEngine.PuzzleEvaluationResult,
        weekKey: String,
    ): Result<String> = mutateSnapshot { snap ->
        val (nextDomain, msg) = com.example.model.GridDungeonProgressionEngine.computePuzzleSolveMutation(
            profile = snap.profile.toDomain(),
            room = room,
            evalResult = evalResult,
            weekKey = weekKey,
        ).getOrThrow()
        val nextP = snap.profile.applyGridDungeonDomainUpdate(nextDomain)
        snap.copy(profile = nextP) to msg
    }

    override suspend fun claimGridDungeonRoomReward(
        profile: PlayerProfile,
        roomId: String,
        credits: Long,
        powerCoins: Long,
        morphinCrystals: Int,
        zordShards: Map<String, Int>,
        bonusMaterials: Map<com.example.model.ZordMaterialId, Int>,
        weeklyItemId: String?,
        weekKey: String,
        battleInstanceId: String?,
    ): Result<String> = mutateSnapshot { snap ->
        val battleClaimId = battleClaimIdOrNull(battleInstanceId)
        if (battleClaimId != null && battleClaimId in snap.profile.claimedRewardLedger) {
            return@mutateSnapshot snap to "Grid Dungeon room reward already recorded."
        }
        val (nextDomain, msg) = com.example.model.GridDungeonProgressionEngine.computeRoomRewardClaimMutation(
            profile = snap.profile.toDomain(),
            roomId = roomId,
            credits = credits,
            powerCoins = powerCoins,
            morphinCrystals = morphinCrystals,
            bonusMaterials = bonusMaterials,
            weeklyItemId = weeklyItemId,
            weekKey = weekKey,
        ).getOrThrow()
        val nextZords = snap.zords.map { z ->
            val added = zordShards[z.zordId] ?: 0
            if (added > 0) z.copy(shards = z.shards + added) else z
        }
        val baseNextP = snap.profile.applyGridDungeonDomainUpdate(nextDomain)
        val nextP = if (battleClaimId != null) {
            baseNextP.copy(
                claimedRewardLedger = SecureRewardClaimEngine.appendToLedger(
                    baseNextP.claimedRewardLedger,
                    listOf(battleClaimId),
                ),
            )
        } else {
            baseNextP
        }
        snap.copy(profile = nextP, zords = nextZords) to msg
    }

    override suspend fun recordGridDungeonBossClear(
        profile: PlayerProfile,
        bossId: String,
        isFirstWeeklyClear: Boolean,
        rewards: com.example.model.GridDungeonRewardBundle,
        battleInstanceId: String?,
    ): Result<Unit> = recordGridDungeonBossClearInternal(
        bossId = bossId,
        rewards = rewards,
        battleInstanceId = battleInstanceId,
    ).map { }

    private suspend fun recordGridDungeonBossClearInternal(
        bossId: String,
        rewards: com.example.model.GridDungeonRewardBundle,
        battleInstanceId: String?,
    ): Result<Boolean> = mutateSnapshot { snap ->
        val battleClaimId = battleClaimIdOrNull(battleInstanceId)
        if (battleClaimId != null && battleClaimId in snap.profile.claimedRewardLedger) {
            return@mutateSnapshot snap to true
        }
        val nextDomain = com.example.model.GridDungeonProgressionEngine.computeBossClearMutation(
            profile = snap.profile.toDomain(),
            bossId = bossId,
            rewards = rewards,
        )
        val nextZords = snap.zords.map { z ->
            val added = rewards.zordCrystalsEarned[z.zordId] ?: 0
            if (added > 0) z.copy(shards = z.shards + added) else z
        }
        val baseNextP = snap.profile.applyGridDungeonDomainUpdate(nextDomain)
        val nextP = if (battleClaimId != null) {
            baseNextP.copy(
                claimedRewardLedger = SecureRewardClaimEngine.appendToLedger(
                    baseNextP.claimedRewardLedger,
                    listOf(battleClaimId),
                ),
            )
        } else {
            baseNextP
        }
        snap.copy(profile = nextP, zords = nextZords) to false
    }

    override suspend fun discoverGridDungeonSecret(
        profile: PlayerProfile,
        secretRoomId: String,
        weekKey: String,
    ): Result<String> = mutateSnapshot { snap ->
        val (nextDomain, msg) = com.example.model.GridDungeonProgressionEngine.computeSecretDiscoveryMutation(
            profile = snap.profile.toDomain(),
            secretRoomId = secretRoomId,
            weekKey = weekKey,
        ).getOrThrow()
        val nextP = snap.profile.applyGridDungeonDomainUpdate(nextDomain)
        snap.copy(profile = nextP) to msg
    }

    override suspend fun triggerGridScannerPing(
        profile: PlayerProfile,
        floorIndex: Int,
        weekKey: String,
    ): Result<String> = mutateSnapshot { snap ->
        val (nextDomain, msg) = com.example.model.GridDungeonProgressionEngine.computeGridScannerPingMutation(
            profile = snap.profile.toDomain(),
            floorIndex = floorIndex,
            weekKey = weekKey,
        ).getOrThrow()
        val nextP = snap.profile.applyGridDungeonDomainUpdate(nextDomain)
        snap.copy(profile = nextP) to msg
    }

    override suspend fun rechargeGridScannerAtCheckpoint(
        profile: PlayerProfile,
        floorIndex: Int,
        roomId: String,
        weekKey: String,
    ): Result<String> = mutateSnapshot { snap ->
        val (nextDomain, msg) = com.example.model.GridDungeonProgressionEngine.computeGridScannerRechargeMutation(
            profile = snap.profile.toDomain(),
            floorIndex = floorIndex,
            roomId = roomId,
            weekKey = weekKey,
        ).getOrThrow()
        val nextP = snap.profile.applyGridDungeonDomainUpdate(nextDomain)
        snap.copy(profile = nextP) to msg
    }

    override suspend fun ascendGridDungeonFloor(
        profile: PlayerProfile,
        fromFloor: Int,
        toFloor: Int,
        weekKey: String,
    ): Result<Unit> = mutateSnapshot { snap ->
        val nextDomain = com.example.model.GridDungeonProgressionEngine.computeFloorTransitionMutation(
            profile = snap.profile.toDomain(),
            fromFloor = fromFloor,
            toFloor = toFloor,
            weekKey = weekKey,
        ).getOrThrow()
        val nextP = snap.profile.applyGridDungeonDomainUpdate(nextDomain)
        snap.copy(profile = nextP) to Unit
    }

    override suspend fun activateGridDungeonCheckpoint(
        profile: PlayerProfile,
        roomId: String,
        weekKey: String,
    ): Result<String> = mutateSnapshot { snap ->
        val (nextDomain, msg) = com.example.model.GridDungeonFoundationEngine.computeCheckpointActivationMutation(
            profile = snap.profile.toDomain(),
            roomId = roomId,
            weekKey = weekKey,
        ).getOrThrow()
        snap.copy(profile = snap.profile.applyGridDungeonDomainUpdate(nextDomain)) to msg
    }

    override suspend fun fastTravelGridDungeonCheckpoint(
        profile: PlayerProfile,
        fromFloor: Int,
        targetRoomId: String,
        weekKey: String,
    ): Result<com.example.model.GridRoomDef> = mutateSnapshot { snap ->
        val (nextDomain, targetRoom) = com.example.model.GridDungeonFoundationEngine.computeCheckpointFastTravelMutation(
            profile = snap.profile.toDomain(),
            fromFloor = fromFloor,
            targetRoomId = targetRoomId,
            weekKey = weekKey,
        ).getOrThrow()
        snap.copy(profile = snap.profile.applyGridDungeonDomainUpdate(nextDomain)) to targetRoom
    }

    override suspend fun completeGridDungeonCheckpointRecovery(
        profile: PlayerProfile,
        roomId: String,
        squadMaxHpByRangerId: Map<String, Int>,
        weekKey: String,
    ): Result<Map<String, Int>> = mutateSnapshot { snap ->
        val (nextDomain, resultingHp) = com.example.model.GridDungeonFoundationEngine.computeCheckpointRecoveryCompletionMutation(
            profile = snap.profile.toDomain(),
            roomId = roomId,
            squadMaxHpByRangerId = squadMaxHpByRangerId,
            weekKey = weekKey,
        ).getOrThrow()
        snap.copy(profile = snap.profile.applyGridDungeonDomainUpdate(nextDomain)) to resultingHp
    }

    override suspend fun persistGridDungeonRangerHp(
        profile: PlayerProfile,
        rangerHpById: Map<String, Int>,
        rangerMaxHpById: Map<String, Int>,
        weekKey: String,
    ): Result<Unit> = mutateSnapshot { snap ->
        val nextDomain = com.example.model.GridDungeonFoundationEngine.computePersistRangerHpMutation(
            profile = snap.profile.toDomain(),
            rangerHpById = rangerHpById,
            rangerMaxHpById = rangerMaxHpById,
            weekKey = weekKey,
        )
        snap.copy(profile = snap.profile.applyGridDungeonDomainUpdate(nextDomain)) to Unit
    }

    override suspend fun recordGridDungeonRoomEnvironmentChange(
        profile: PlayerProfile,
        roomId: String,
        kind: com.example.model.DungeonRoomStateChangeKind,
        objectId: String,
        weekKey: String,
    ): Result<Unit> = mutateSnapshot { snap ->
        val nextDomain = com.example.model.GridDungeonFoundationEngine.recordRoomEnvironmentStateMutation(
            profile = snap.profile.toDomain(),
            roomId = roomId,
            kind = kind,
            objectId = objectId,
            weekKey = weekKey,
        ).getOrThrow()
        snap.copy(profile = snap.profile.applyGridDungeonDomainUpdate(nextDomain)) to Unit
    }

    override suspend fun discoverGridDungeonCrossFloorConnection(
        profile: PlayerProfile,
        connectionId: String,
        weekKey: String,
    ): Result<String> = mutateSnapshot { snap ->
        val (nextDomain, msg) = com.example.model.GridDungeonFoundationEngine.computeCrossFloorDiscoveryMutation(
            profile = snap.profile.toDomain(),
            connectionId = connectionId,
            weekKey = weekKey,
        ).getOrThrow()
        snap.copy(profile = snap.profile.applyGridDungeonDomainUpdate(nextDomain)) to msg
    }

    override suspend fun traverseGridDungeonCrossFloorConnection(
        profile: PlayerProfile,
        fromFloor: Int,
        connectionId: String,
        weekKey: String,
    ): Result<com.example.model.GridRoomDef> = mutateSnapshot { snap ->
        val (nextDomain, targetRoom) = com.example.model.GridDungeonFoundationEngine.computeCrossFloorTraversalMutation(
            profile = snap.profile.toDomain(),
            fromFloor = fromFloor,
            connectionId = connectionId,
            weekKey = weekKey,
        ).getOrThrow()
        snap.copy(profile = snap.profile.applyGridDungeonDomainUpdate(nextDomain)) to targetRoom
    }

    override suspend fun executeGridDungeonEnvInteraction(
        profile: PlayerProfile,
        ownedRangers: Map<String, OwnedRanger>,
        objectId: String,
        methodId: String,
        squadMaxHpByRangerId: Map<String, Int>,
        weekKey: String,
    ): Result<com.example.model.EnvObjectInteractionResult> = mutateSnapshot { snap ->
        val liveRangers = snap.rangers.associate { it.rangerId to it.toDomain() }
        val result = com.example.model.MachineMoonBaseEnvironmentEngine.executeEnvironmentObjectInteraction(
            profile = snap.profile.toDomain(),
            ownedRangers = if (liveRangers.isNotEmpty()) liveRangers else ownedRangers,
            objectId = objectId,
            methodId = methodId,
            squadMaxHpByRangerId = squadMaxHpByRangerId,
            weekKey = weekKey,
        ).getOrThrow()
        snap.copy(profile = snap.profile.applyGridDungeonDomainUpdate(result.updatedProfile)) to result
    }

    override suspend fun submitGridDungeonOptionalPuzzleStep(
        profile: PlayerProfile,
        puzzleId: String,
        stepIndex: Int,
        squadMaxHpByRangerId: Map<String, Int>,
        weekKey: String,
    ): Result<com.example.model.OptionalPuzzleAttemptResult> = mutateSnapshot { snap ->
        val result = com.example.model.MachineMoonBaseEnvironmentEngine.submitOptionalSidePuzzleStep(
            profile = snap.profile.toDomain(),
            puzzleId = puzzleId,
            stepIndex = stepIndex,
            squadMaxHpByRangerId = squadMaxHpByRangerId,
            weekKey = weekKey,
        ).getOrThrow()
        snap.copy(profile = snap.profile.applyGridDungeonDomainUpdate(result.updatedProfile)) to result
    }

    override suspend fun submitGridDungeonCipherCode(
        profile: PlayerProfile,
        consoleId: String,
        enteredDigits: List<Int>,
        squadMaxHpByRangerId: Map<String, Int>,
        weekKey: String,
    ): Result<com.example.model.CipherSubmitResult> = mutateSnapshot { snap ->
        val result = com.example.model.MachineMoonBaseEnvironmentEngine.submitCipherConsoleCode(
            profile = snap.profile.toDomain(),
            consoleId = consoleId,
            enteredDigits = enteredDigits,
            squadMaxHpByRangerId = squadMaxHpByRangerId,
            weekKey = weekKey,
        ).getOrThrow()
        val nextRangers = if (result.zeoGoldShardsGranted > 0L) {
            updateOrAddRanger(
                snap.rangers,
                com.example.model.MachineMoonBaseEnvironmentalCatalog.ZEO_GOLD_RANGER_ID,
            ) { existing ->
                existing.copy(shards = existing.shards + result.zeoGoldShardsGranted)
            }
        } else {
            snap.rangers
        }
        snap.copy(
            profile = snap.profile.applyGridDungeonDomainUpdate(result.updatedProfile),
            rangers = nextRangers,
        ) to result
    }

    override suspend fun placeGridDungeonWeaponPedestal(
        profile: PlayerProfile,
        pedestalId: String,
        weekKey: String,
    ): Result<com.example.model.PedestalPlacementResult> = mutateSnapshot { snap ->
        val result = com.example.model.MachineMoonBaseEnvironmentEngine.placeWeaponOnPedestal(
            profile = snap.profile.toDomain(),
            pedestalId = pedestalId,
            weekKey = weekKey,
        ).getOrThrow()
        snap.copy(profile = snap.profile.applyGridDungeonDomainUpdate(result.updatedProfile)) to result
    }

    override suspend fun claimGridDungeonZeoCrystalAura(
        profile: PlayerProfile,
        weekKey: String,
    ): Result<com.example.model.ZeoSanctumClaimResult> = mutateSnapshot { snap ->
        val result = com.example.model.MachineMoonBaseEnvironmentEngine.claimZeoCrystalPedestalAura(
            profile = snap.profile.toDomain(),
            weekKey = weekKey,
        ).getOrThrow()
        snap.copy(profile = snap.profile.applyGridDungeonDomainUpdate(result.updatedProfile)) to result
    }

    override suspend fun claimGridDungeonZeoSanctumChest(
        profile: PlayerProfile,
        weekKey: String,
    ): Result<com.example.model.ZeoSanctumClaimResult> = mutateSnapshot { snap ->
        val result = com.example.model.MachineMoonBaseEnvironmentEngine.claimZeoCrystalSanctumChest(
            profile = snap.profile.toDomain(),
            weekKey = weekKey,
        ).getOrThrow()
        snap.copy(profile = snap.profile.applyGridDungeonDomainUpdate(result.updatedProfile)) to result
    }

    override suspend fun equipMachineWeapon(
        profile: PlayerProfile,
        rangerId: String,
        weaponId: String,
    ): Result<String> = mutateSnapshot { snap ->
        val p = snap.profile
        val domain = p.toDomain()
        val nextEquipped = com.example.model.WeaponEquipmentResolver
            .validateEquipWeapon(domain, rangerId, weaponId)
            .getOrThrow()
        val passiveId = if (weaponId.isBlank()) {
            ""
        } else {
            com.example.model.WeaponEquipmentResolver.resolveSelectedPassiveId(weaponId, null, domain)
        }
        val nextRangers = snap.rangers.map { r ->
            if (r.rangerId == rangerId) {
                r.copy(
                    equippedAlternateWeaponId = weaponId,
                    selectedMachinePassiveId = passiveId,
                )
            } else r
        }
        val nextP = p.copy(equippedMachineWeapons = nextEquipped)
        val weaponName = if (weaponId.isBlank()) {
            com.example.model.SignatureWeaponCatalog.weaponFor(rangerId).name
        } else {
            com.example.model.MachineWeaponCatalog.weaponById(weaponId)?.name
                ?: com.example.model.InnateLoadoutWeaponCatalog.weaponById(weaponId)?.name
                ?: weaponId
        }
        snap.copy(profile = nextP, rangers = nextRangers) to "Equipped $weaponName"
    }

    override suspend fun selectMachineWeaponPassive(
        profile: PlayerProfile,
        rangerId: String,
        weaponId: String,
        passiveId: String,
    ): Result<String> = mutateSnapshot { snap ->
        val p = snap.profile
        val domain = p.toDomain()
        val nextPassives = com.example.model.WeaponEquipmentResolver
            .validateSelectPassive(domain, rangerId, weaponId, passiveId)
            .getOrThrow()
        val nextRangers = snap.rangers.map { r ->
            if (r.rangerId == rangerId) r.copy(selectedMachinePassiveId = passiveId) else r
        }
        val nextP = p.copy(selectedMachineWeaponPassives = nextPassives)
        snap.copy(profile = nextP, rangers = nextRangers) to "Updated weapon passive configuration"
    }

    override suspend fun claimTowerMilestone(
        profile: PlayerProfile,
        towerId: BattleTowerId,
        floor: Int,
    ): Result<String> = mutateSnapshot { snap ->
        val p = snap.profile
        val domain = p.toDomain()
        val validation = com.example.model.SecureRewardClaimEngine.validateTowerMilestoneClaim(domain, towerId, floor)
        val claimId = when (validation) {
            is com.example.model.SecureRewardClaimEngine.ClaimValidationResult.Eligible -> validation.claimId
            is com.example.model.SecureRewardClaimEngine.ClaimValidationResult.Rejected ->
                throw IllegalStateException(validation.reason)
        }
        val milestone = BattleTowerCatalog.milestoneFor(towerId, floor)
            ?: throw IllegalArgumentException("No milestone found for Floor $floor")
        val nextMats = p.zordMaterials.toMutableMap()
        if (milestone.materialX > 0) nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + milestone.materialX
        if (milestone.materialY > 0) nextMats[ZordMaterialId.Y.key] = (nextMats[ZordMaterialId.Y.key] ?: 0L) + milestone.materialY
        if (milestone.materialZ > 0) nextMats[ZordMaterialId.Z.key] = (nextMats[ZordMaterialId.Z.key] ?: 0L) + milestone.materialZ
        val nextColorGems = p.colorGems.toMutableMap()
        if (milestone.gemColor != null && milestone.gemAmount > 0) {
            val gKey = milestone.gemColor.crystalKey(milestone.gemTier ?: GemTier.SMALL)
            nextColorGems[gKey] = (nextColorGems[gKey] ?: 0L) + milestone.gemAmount
        }
        var nextRangers = snap.rangers
        if (!milestone.shardRangerId.isNullOrBlank() && milestone.shardAmount > 0) {
            nextRangers = updateOrAddRanger(nextRangers, milestone.shardRangerId) {
                it.copy(shards = it.shards + milestone.shardAmount)
            }
        }
        val nextProfile = p.copy(
            claimedTowerMilestones = (p.claimedTowerMilestones + milestone.milestoneKey).distinct(),
            claimedRewardLedger = SecureRewardClaimEngine.appendToLedger(p.claimedRewardLedger, listOf(claimId)),
            powerCoins = p.powerCoins + milestone.coins,
            morphinCrystals = p.morphinCrystals + milestone.morphinCrystals,
            zordAlloys = p.zordAlloys + milestone.xazordAlloys,
            gridCreds = p.gridCreds + milestone.gridCreds,
            colorGems = nextColorGems,
            zordMaterials = nextMats,
        )
        snap.copy(profile = nextProfile, rangers = nextRangers) to
            "Claimed Floor $floor Milestone: ${milestone.title}"
    }

    override suspend fun selectChallengeWeaponPerks(
        profile: PlayerProfile,
        weaponId: String,
        perkIds: List<String>,
    ): Result<String> = mutateSnapshot { snap ->
        val weapon = com.example.model.GridDungeonChallengeCatalog.challengeWeaponById(weaponId)
            ?: throw IllegalArgumentException("Unknown Challenge Weapon: $weaponId")
        val validIds = weapon.selectablePerkPool.map { it.id }.toSet()
        val clean = perkIds.distinct().filter { it in validIds }.take(com.example.model.GridDungeonChallengeCatalog.SELECTABLE_PERK_SLOTS)
        val p = snap.profile
        val nextMap = p.selectedChallengeWeaponPerks + (weaponId to clean)
        snap.copy(profile = p.copy(selectedChallengeWeaponPerks = nextMap)) to
            "Updated ${clean.size}/3 perks for ${weapon.name}"
    }

    override suspend fun recordGridDungeonChallengeClear(
        profile: PlayerProfile,
        dungeonId: String,
        bossId: String,
        selectedModifierIds: List<String>,
        rewards: com.example.model.GridDungeonRewardBundle,
        droppedChallengeWeaponId: String?,
        weekKey: String,
        battleInstanceId: String?,
    ): Result<String> = mutateSnapshot { snap ->
        val battleClaimId = battleClaimIdOrNull(battleInstanceId)
        if (battleClaimId != null && battleClaimId in snap.profile.claimedRewardLedger) {
            return@mutateSnapshot snap to "Challenge Mode clear already recorded."
        }
        val (nextDomain, msg) = com.example.model.GridDungeonProgressionEngine.computeChallengeClearMutation(
            profile = snap.profile.toDomain(),
            dungeonId = dungeonId,
            bossId = bossId,
            selectedModifierIds = selectedModifierIds,
            rewards = rewards,
            droppedChallengeWeaponId = droppedChallengeWeaponId,
            weekKey = weekKey,
        ).getOrThrow()
        val validatedZordRewards = rewards.zordCrystalsEarned.filter { (zordId, shards) ->
            if (shards <= 0) return@filter false
            if (zordId == PyramidasAcquisitionPolicy.PYRAMIDAS_ZORD_ID) {
                PyramidasAcquisitionPolicy.isEligibleForPyramidasGemDrop(
                    source = PyramidasDropSource.GRID_DUNGEON_BOSS,
                    bossId = bossId,
                    isChallengeMode = true,
                )
            } else {
                true
            }
        }
        val existingIds = snap.zords.map { it.zordId }.toSet()
        val updatedExisting = snap.zords.map { z ->
            val added = validatedZordRewards[z.zordId] ?: 0
            if (added > 0) z.copy(shards = z.shards + added) else z
        }
        val pyramidasBonus = validatedZordRewards[PyramidasAcquisitionPolicy.PYRAMIDAS_ZORD_ID] ?: 0
        val nextZords = if (pyramidasBonus > 0 && PyramidasAcquisitionPolicy.PYRAMIDAS_ZORD_ID !in existingIds) {
            updatedExisting + OfflineZordDto(
                zordId = PyramidasAcquisitionPolicy.PYRAMIDAS_ZORD_ID,
                unlocked = false,
                shards = pyramidasBonus.toLong(),
                level = 1L,
                stars = 1L,
            )
        } else {
            updatedExisting
        }
        val baseNextP = snap.profile.applyGridDungeonDomainUpdate(nextDomain)
        val nextP = if (battleClaimId != null) {
            baseNextP.copy(
                claimedRewardLedger = SecureRewardClaimEngine.appendToLedger(
                    baseNextP.claimedRewardLedger,
                    listOf(battleClaimId),
                ),
            )
        } else {
            baseNextP
        }
        val finalMsg = if (pyramidasBonus > 0) {
            "$msg • +$pyramidasBonus ${PyramidasAcquisitionPolicy.PYRAMIDAS_GEM_NAME}s!"
        } else {
            msg
        }
        snap.copy(profile = nextP, zords = nextZords) to finalMsg
    }

    override suspend fun claimMachineMoonBaseTriumph(
        profile: PlayerProfile,
        triumphId: String,
        weekKey: String,
    ): Result<String> = mutateSnapshot { snap ->
        val (nextDomain, msg) = com.example.model.GridDungeonProgressionEngine.computeTriumphClaimMutation(
            profile = snap.profile.toDomain(),
            triumphId = triumphId,
            weekKey = weekKey,
        ).getOrThrow()
        snap.copy(profile = snap.profile.applyGridDungeonDomainUpdate(nextDomain)) to msg
    }

    override suspend fun claimSecretHunterReward(
        profile: PlayerProfile,
        choice: com.example.model.SecretHunterRewardChoice,
        weekKey: String,
    ): Result<String> = mutateSnapshot { snap ->
        val (nextDomain, msg) = com.example.model.GridDungeonProgressionEngine.computeSecretHunterClaimMutation(
            profile = snap.profile.toDomain(),
            choice = choice,
            weekKey = weekKey,
        ).getOrThrow()
        snap.copy(profile = snap.profile.applyGridDungeonDomainUpdate(nextDomain)) to msg
    }

    override suspend fun claimChallengeModifierMastery(
        profile: PlayerProfile,
        weekKey: String,
    ): Result<String> = mutateSnapshot { snap ->
        val (nextDomain, msg) = com.example.model.GridDungeonProgressionEngine.computeChallengeModifierMasteryClaimMutation(
            profile = snap.profile.toDomain(),
            weekKey = weekKey,
        ).getOrThrow()
        snap.copy(profile = snap.profile.applyGridDungeonDomainUpdate(nextDomain)) to msg
    }

    override suspend fun recordEndlessArenaRunFinalization(
        profile: PlayerProfile,
        rewards: com.example.model.EndlessArenaFinalRewards,
    ): Result<String> = mutateSnapshot { snap ->
        val p = snap.profile
        val claimId = com.example.model.SecureRewardClaimEngine.endlessArenaRunClaimId(rewards.runId)
        if (claimId in p.claimedRewardLedger) {
            throw IllegalStateException("Endless Arena run rewards already finalized.")
        }
        val nextBest = p.endlessArenaBestWave.toMutableMap()
        val prevBest = nextBest[rewards.arenaKind.key] ?: 0L
        if (rewards.wavesCleared.toLong() > prevBest) {
            nextBest[rewards.arenaKind.key] = rewards.wavesCleared.toLong()
        }
        // Enforce strict Solo-Arena-only exclusivity for Black Saba at the repository boundary
        val validWeaponDrops = rewards.earnedWeaponIds.filter { wId ->
            if (com.example.model.SpecialOpsWeaponCatalog.isBlackSaba(wId)) {
                rewards.arenaKind == com.example.model.EndlessArenaKind.SOLO
            } else {
                com.example.model.SpecialOpsWeaponCatalog.isSpecOpsWeapon(wId)
            }
        }
        val nextWeapons = (p.unlockedMachineWeaponIds + validWeaponDrops).distinct()
        val nextP = p.copy(
            claimedRewardLedger = com.example.model.SecureRewardClaimEngine.appendToLedger(p.claimedRewardLedger, listOf(claimId)),
            specOpsCrystals = p.specOpsCrystals + rewards.specOpsCrystals,
            powerCoins = p.powerCoins + rewards.powerCoins,
            upgradeCores = p.upgradeCores + rewards.upgradeCores,
            zordAlloys = p.zordAlloys + rewards.zordAlloys,
            passXp = p.passXp + rewards.passXp,
            endlessArenaBestWave = nextBest,
            unlockedMachineWeaponIds = nextWeapons,
        )
        val dropSuffix = if (validWeaponDrops.isNotEmpty()) {
            " • NEW WEAPON(S): " + validWeaponDrops.mapNotNull { com.example.model.SpecialOpsWeaponCatalog.weaponById(it)?.name }.joinToString(", ")
        } else ""
        snap.copy(profile = nextP) to
            "${rewards.arenaKind.title} Complete (Wave ${rewards.wavesCleared}): +${rewards.specOpsCrystals} Spec Ops Crystals$dropSuffix"
    }

    override suspend fun recordDurableBattleReward(
        record: PendingBattleRewardRecord,
        fallbackProfile: PlayerProfile,
    ): BattleRewardPersistenceOutcome {
        val bid = record.battleInstanceId.trim()
        if (bid.isEmpty()) {
            return BattleRewardPersistenceOutcome.Rejected(bid, "Missing battleInstanceId.")
        }
        return when (val payload = record.payload) {
            is PendingBattleRewardPayload.MissionReward -> {
                recordBattleRewardsInternal(
                    coinsDelta = payload.coinsDelta,
                    crystalsDelta = payload.crystalsDelta,
                    keysDelta = payload.keysDelta,
                    passXpDelta = payload.passXpDelta,
                    alloysDelta = payload.alloysDelta,
                    coresDelta = payload.coresDelta,
                    playerXpDelta = payload.playerXpDelta,
                    shardTargetId = payload.shardTargetId,
                    shardAmount = payload.shardAmount,
                    isZordShard = payload.isZordShard,
                    isMissionVictory = payload.isMissionVictory,
                    isBattleVictory = payload.isBattleVictory,
                    missionId = payload.missionId,
                    starsEarned = payload.starsEarned,
                    gemColor = payload.gemColorName?.let { name -> GemColor.entries.firstOrNull { it.name == name } },
                    gemTier = payload.gemTierName?.let { name -> GemTier.entries.firstOrNull { it.name == name } },
                    gemAmount = payload.gemAmount,
                    bonusLowerTierGemAmount = payload.bonusLowerTierGemAmount,
                    storyDifficulty = StoryDifficulty.entries.firstOrNull { it.name == payload.storyDifficultyName }
                        ?: StoryDifficulty.NORMAL,
                    gridCredsDelta = payload.gridCredsDelta,
                    materialXDelta = payload.materialXDelta,
                    materialYDelta = payload.materialYDelta,
                    materialZDelta = payload.materialZDelta,
                    performanceScore = payload.performanceScore,
                    protectedAllyHpPct = payload.protectedAllyHpPct,
                    usedModeChange = payload.usedModeChange,
                    secondaryShardTargetId = payload.secondaryShardTargetId,
                    secondaryShardAmount = payload.secondaryShardAmount,
                    secondaryIsZordShard = payload.secondaryIsZordShard,
                    battleInstanceId = bid,
                ).fold(
                    onSuccess = { (msg, already) ->
                        if (already) {
                            BattleRewardPersistenceOutcome.AlreadyRecorded(bid, "Battle reward already recorded.")
                        } else {
                            BattleRewardPersistenceOutcome.Recorded(bid, msg)
                        }
                    },
                    onFailure = { err -> offlineFailureToOutcome(bid, err) },
                )
            }
            is PendingBattleRewardPayload.BattleTowerReward -> {
                val towerId = BattleTowerId.entries.firstOrNull { it.key == payload.towerIdKey || it.name == payload.towerIdKey }
                    ?: return BattleRewardPersistenceOutcome.Rejected(bid, "Unknown Battle Tower: ${payload.towerIdKey}")
                recordBattleTowerOutcomeInternal(
                    towerId = towerId,
                    floor = payload.floor,
                    victory = payload.victory,
                    usedModifierIds = payload.usedModifierIds,
                    hiddenZordTriggered = payload.hiddenZordTriggered,
                    hiddenZordDefeated = payload.hiddenZordDefeated,
                    battleInstanceId = bid,
                ).fold(
                    onSuccess = { (rewards, already) ->
                        if (already) {
                            BattleRewardPersistenceOutcome.AlreadyRecorded(bid, "Battle Tower outcome already recorded.")
                        } else {
                            BattleRewardPersistenceOutcome.Recorded(
                                battleInstanceId = bid,
                                message = rewards?.specialSummary?.takeIf { it.isNotBlank() },
                                towerRewards = rewards,
                            )
                        }
                    },
                    onFailure = { err -> offlineFailureToOutcome(bid, err) },
                )
            }
            is PendingBattleRewardPayload.SpecialOpsReward -> {
                val difficulty = SpecialOpsDifficulty.entries.firstOrNull { it.name == payload.difficultyName }
                    ?: return BattleRewardPersistenceOutcome.Rejected(bid, "Unknown Special Ops difficulty: ${payload.difficultyName}")
                recordSpecialOpsResultInternal(
                    operationId = payload.operationId,
                    difficulty = difficulty,
                    weekKey = payload.weekKey,
                    victory = payload.victory,
                    usedZordPhase = payload.usedZordPhase,
                    battleInstanceId = bid,
                    masterDropRoll = payload.masterDropRoll,
                ).fold(
                    onSuccess = { (msg, already) ->
                        if (already) {
                            BattleRewardPersistenceOutcome.AlreadyRecorded(bid, msg)
                        } else {
                            BattleRewardPersistenceOutcome.Recorded(bid, msg)
                        }
                    },
                    onFailure = { err -> offlineFailureToOutcome(bid, err) },
                )
            }
            is PendingBattleRewardPayload.GridDungeonRoomReward -> {
                val mats = buildMap {
                    payload.bonusMaterialsByKey.forEach { (k, v) ->
                        val id = ZordMaterialId.entries.firstOrNull { it.key == k || it.name == k }
                        if (id != null && v > 0) put(id, v)
                    }
                }
                claimGridDungeonRoomReward(
                    profile = fallbackProfile,
                    roomId = payload.roomId,
                    credits = payload.credits,
                    powerCoins = payload.powerCoins,
                    morphinCrystals = payload.morphinCrystals,
                    zordShards = payload.zordShards,
                    bonusMaterials = mats,
                    weeklyItemId = payload.weeklyItemId,
                    weekKey = payload.weekKey,
                    battleInstanceId = bid,
                ).fold(
                    onSuccess = { msg ->
                        if (msg == "Grid Dungeon room reward already recorded.") {
                            BattleRewardPersistenceOutcome.AlreadyRecorded(bid, msg)
                        } else {
                            BattleRewardPersistenceOutcome.Recorded(bid, msg)
                        }
                    },
                    onFailure = { err ->
                        val msg = err.localizedMessage.orEmpty()
                        if (msg.contains("already", ignoreCase = true)) {
                            BattleRewardPersistenceOutcome.AlreadyRecorded(bid, msg)
                        } else {
                            offlineFailureToOutcome(bid, err)
                        }
                    },
                )
            }
            is PendingBattleRewardPayload.GridDungeonBossReward -> {
                recordGridDungeonBossClearInternal(
                    bossId = payload.bossId,
                    rewards = payload.rewards.toDomain(),
                    battleInstanceId = bid,
                ).fold(
                    onSuccess = { already ->
                        if (already) {
                            BattleRewardPersistenceOutcome.AlreadyRecorded(bid, "Boss clear already recorded.")
                        } else {
                            BattleRewardPersistenceOutcome.Recorded(bid)
                        }
                    },
                    onFailure = { err -> offlineFailureToOutcome(bid, err) },
                )
            }
            is PendingBattleRewardPayload.GridDungeonChallengeReward -> {
                recordGridDungeonChallengeClear(
                    profile = fallbackProfile,
                    dungeonId = payload.dungeonId,
                    bossId = payload.bossId,
                    selectedModifierIds = payload.selectedModifierIds,
                    rewards = payload.rewards.toDomain(),
                    droppedChallengeWeaponId = payload.droppedChallengeWeaponId,
                    weekKey = payload.weekKey,
                    battleInstanceId = bid,
                ).fold(
                    onSuccess = { msg ->
                        if (msg == "Challenge Mode clear already recorded.") {
                            BattleRewardPersistenceOutcome.AlreadyRecorded(bid, msg)
                        } else {
                            BattleRewardPersistenceOutcome.Recorded(bid, msg)
                        }
                    },
                    onFailure = { err -> offlineFailureToOutcome(bid, err) },
                )
            }
            is PendingBattleRewardPayload.GridDungeonDefeatOnly -> {
                BattleRewardPersistenceOutcome.Recorded(bid)
            }
            is PendingBattleRewardPayload.EndlessArenaReward -> {
                val kind = com.example.model.EndlessArenaKind.entries.firstOrNull {
                    it.key == payload.arenaKindKey || it.name == payload.arenaKindKey
                } ?: return BattleRewardPersistenceOutcome.Rejected(bid, "Unknown Endless Arena kind: ${payload.arenaKindKey}")
                val rewards = com.example.model.EndlessArenaFinalRewards(
                    runId = payload.runId,
                    arenaKind = kind,
                    wavesCleared = payload.wavesCleared,
                    bossesDefeated = payload.bossesDefeated,
                    specOpsCrystals = payload.specOpsCrystals,
                    powerCoins = payload.powerCoins,
                    upgradeCores = payload.upgradeCores,
                    zordAlloys = payload.zordAlloys,
                    passXp = payload.passXp,
                    earnedWeaponIds = payload.earnedWeaponIds,
                )
                recordEndlessArenaRunFinalization(fallbackProfile, rewards).fold(
                    onSuccess = { msg -> BattleRewardPersistenceOutcome.Recorded(bid, msg) },
                    onFailure = { err ->
                        val msg = err.localizedMessage.orEmpty()
                        if (msg.contains("already finalized", ignoreCase = true)) {
                            BattleRewardPersistenceOutcome.AlreadyRecorded(bid, msg)
                        } else {
                            offlineFailureToOutcome(bid, err)
                        }
                    },
                )
            }
        }
    }

    private fun offlineFailureToOutcome(
        battleInstanceId: String,
        error: Throwable,
    ): BattleRewardPersistenceOutcome = classifyOfflineFailureToOutcome(battleInstanceId, error)

    private sealed class ReadOnlySnapshotInspection {
        data class Found(val snapshot: OfflineSaveSnapshot) : ReadOnlySnapshotInspection()
        data object None : ReadOnlySnapshotInspection()
        data class Corrupted(val reason: String) : ReadOnlySnapshotInspection()
        data class Unsupported(val foundVersion: Int, val maxVersion: Int) : ReadOnlySnapshotInspection()
    }

    private suspend fun inspectExistingOfflineSnapshotReadOnlyLocked(): ReadOnlySnapshotInspection {
        snapshotFlow.value?.let { return ReadOnlySnapshotInspection.Found(it) }
        val storageCheck = runStorageIo { persistenceEngine.inspectSnapshotReadOnly() }
        return when (storageCheck) {
            is OfflineSavePersistenceEngine.LoadResult.Loaded -> ReadOnlySnapshotInspection.Found(storageCheck.snapshot)
            is OfflineSavePersistenceEngine.LoadResult.LegacyMigrationNeeded -> ReadOnlySnapshotInspection.Found(storageCheck.snapshot)
            is OfflineSavePersistenceEngine.LoadResult.UnsupportedVersion -> ReadOnlySnapshotInspection.Unsupported(
                storageCheck.state.foundVersion,
                storageCheck.state.maxSupportedVersion,
            )
            is OfflineSavePersistenceEngine.LoadResult.Corrupted -> ReadOnlySnapshotInspection.Corrupted(storageCheck.state.reason)
            OfflineSavePersistenceEngine.LoadResult.NoExistingSave -> {
                val legacySnap = runStorageIo { legacyMigrator?.peekLegacySnapshotReadOnly() }
                if (legacySnap != null) {
                    ReadOnlySnapshotInspection.Found(legacySnap)
                } else {
                    ReadOnlySnapshotInspection.None
                }
            }
        }
    }

    override suspend fun exportOfflineSavePackage(): Result<OfflineSaveExportResult> =
        exportOfflineSavePackageWithClock { System.currentTimeMillis() }

    suspend fun exportOfflineSavePackageWithClock(
        clockMs: () -> Long = { System.currentTimeMillis() },
    ): Result<OfflineSaveExportResult> = mutex.withLock {
        if (!isOfflineMode) {
            return@withLock Result.failure(
                IllegalStateException("Offline save export is isolated from cloud accounts."),
            )
        }
        return@withLock try {
            when (val inspected = inspectExistingOfflineSnapshotReadOnlyLocked()) {
                is ReadOnlySnapshotInspection.Found -> {
                    val snap = inspected.snapshot
                    if (snap.profile.userId != OFFLINE_USER_ID) {
                        return@withLock Result.failure(
                            IllegalStateException("Refusing to export a non-offline profile."),
                        )
                    }
                    val payloadJson = json.encodeToString(snap)
                    val exported = OfflineSaveTransferSerializer.buildExportResult(
                        snapshot = snap,
                        payloadJson = payloadJson,
                        exportedAtEpochMs = clockMs(),
                    )
                    Result.success(exported)
                }
                ReadOnlySnapshotInspection.None -> Result.failure(
                    IllegalStateException("No offline save exists to export yet. Enter Offline Mode first to create a save."),
                )
                is ReadOnlySnapshotInspection.Corrupted -> Result.failure(
                    IllegalStateException("Existing offline save failed integrity checks (${inspected.reason}) and cannot be exported."),
                )
                is ReadOnlySnapshotInspection.Unsupported -> Result.failure(
                    IllegalStateException("Existing offline save uses newer format v${inspected.foundVersion} (max supported v${inspected.maxVersion}) and cannot be exported."),
                )
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun inspectOfflineSaveImport(rawContent: String): Result<OfflineSaveImportPreview> =
        mutex.withLock {
            if (!isOfflineMode) {
                return@withLock Result.failure(
                    IllegalStateException("Offline save import is isolated from cloud accounts."),
                )
            }
            return@withLock try {
                val validation = OfflineSaveTransferSerializer.parseAndValidateImport(rawContent) { payload ->
                    json.decodeFromString<OfflineSaveSnapshot>(payload)
                }
                when (validation) {
                    is OfflineSaveValidationResult.Invalid -> {
                        Result.failure(OfflineSaveImportValidationException(validation))
                    }
                    is OfflineSaveValidationResult.Valid -> {
                        val currentSummary = when (val current = inspectExistingOfflineSnapshotReadOnlyLocked()) {
                            is ReadOnlySnapshotInspection.Found ->
                                OfflineSaveTransferSerializer.buildSummary(current.snapshot)
                            else -> null
                        }
                        Result.success(
                            OfflineSaveImportPreview(
                                rawFileContent = rawContent,
                                envelope = validation.envelope,
                                incomingSummary = validation.summary,
                                currentSaveSummary = currentSummary,
                                payloadSha256 = validation.envelope.payloadSha256,
                            ),
                        )
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun commitOfflineSaveImport(preview: OfflineSaveImportPreview): Result<OfflineSaveSummary> =
        mutex.withLock {
            if (!isOfflineMode) {
                return@withLock Result.failure(
                    IllegalStateException("Offline save import cannot overwrite cloud accounts."),
                )
            }
            return@withLock try {
                val revalidation = OfflineSaveTransferSerializer.parseAndValidateImport(preview.rawFileContent) { payload ->
                    json.decodeFromString<OfflineSaveSnapshot>(payload)
                }
                val valid = when (revalidation) {
                    is OfflineSaveValidationResult.Valid -> revalidation
                    is OfflineSaveValidationResult.Invalid -> {
                        return@withLock Result.failure(OfflineSaveImportValidationException(revalidation))
                    }
                }
                val decodedSnapshot = json.decodeFromString<OfflineSaveSnapshot>(valid.envelope.payloadJson)
                if (decodedSnapshot.profile.userId != OFFLINE_USER_ID) {
                    return@withLock Result.failure(
                        IllegalStateException("Imported save must belong to the offline local profile."),
                    )
                }

                val reconciled = reconcileCatalogAdditions(decodedSnapshot)
                val legacyFloor = runStorageIo { legacyMigrator?.peekLegacyGenerationFloor() ?: 0L }
                val writeResult = runStorageIo {
                    val res = persistenceEngine.importSnapshot(
                        snapshot = reconciled,
                        extraGenerationFloor = legacyFloor,
                    )
                    val importedSha = OfflineSaveIntegrity.sha256Hex(json.encodeToString(reconciled))
                    legacyMigrator?.markMigrationCompletedFromImport(
                        authoritativeSlot = res.slot,
                        authoritativeGeneration = res.generation,
                        authoritativePayloadSha256 = importedSha,
                    )
                    res
                }

                pendingReconciliationRetry = false
                _saveRecoveryState.value = OfflineSaveRecoveryState.LoadedValidCurrent(
                    slot = writeResult.slot,
                    generation = writeResult.generation,
                    migratedFromLegacy = false,
                    olderSlotWasCorrupt = false,
                    metadataUpdateFailed = !writeResult.metadataUpdated,
                    legacyCleanupFailed = !writeResult.legacyCleanupSucceeded,
                )
                snapshotFlow.value = reconciled
                Result.success(OfflineSaveTransferSerializer.buildSummary(reconciled))
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    companion object {
        const val OFFLINE_USER_ID = "offline_local_ranger"
        private const val CLAN_REQUIRES_SIGN_IN = "Sign in with Google to join Clans and Raid Bosses online."

        /**
         * Explicit exception-type classification for Phase 1B offline battle reward persistence.
         * Never relies on exception-message substring matching, ensuring corruption, unsupported
         * format versions, storage write failures, and unexpected runtime failures never drop
         * pending battle rewards.
         */
        internal fun classifyOfflineFailureToOutcome(
            battleInstanceId: String,
            error: Throwable,
        ): BattleRewardPersistenceOutcome = when (error) {
            is OfflineSaveWriteException,
            is OfflineSaveCorruptionException,
            is OfflineSaveUnsupportedVersionException,
            is java.io.IOException ->
                BattleRewardPersistenceOutcome.RetryRequired(
                    battleInstanceId,
                    error.localizedMessage ?: "Offline save storage error; reward queued for retry.",
                )
            is OfflineBattleRewardDomainRejectedException,
            is IllegalArgumentException ->
                BattleRewardPersistenceOutcome.Rejected(
                    battleInstanceId,
                    error.localizedMessage ?: "Battle reward rejected by domain validation.",
                )
            else ->
                BattleRewardPersistenceOutcome.RetryRequired(
                    battleInstanceId,
                    error.localizedMessage ?: "Unexpected offline persistence error; reward queued for retry.",
                )
        }
    }
}
