package com.example.data

import com.example.model.ActiveExpeditionDeployment
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerId
import com.example.model.CarrierZordCatalog
import com.example.model.Clan
import com.example.model.ClanMessage
import com.example.model.CodexRewardSection
import com.example.model.CredExchangePaymentCurrency
import com.example.model.CredExchangeReceipt
import com.example.model.DailyMissionCatalog
import com.example.model.ExpeditionCompletionReport
import com.example.model.ExpeditionDifficulty
import com.example.model.GameCatalog
import com.example.model.GemColor
import com.example.model.GemTier
import com.example.model.LeaderboardEntry
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.PvpLog
import com.example.model.PvpProfile
import com.example.model.PyramidasAcquisitionPolicy
import com.example.model.PyramidasDropSource
import com.example.model.RangerSeason
import com.example.model.SavedCarrierConfiguration
import com.example.model.SeasonPassTrackId
import com.example.model.SpecialOpsCatalog
import com.example.model.SpecialOpsDifficulty
import com.example.model.StoryDifficulty
import com.example.model.TowerFloorRewards
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Unified repository contract supporting both Cloud Firestore (Google Sign-In)
 * and fully local Offline / Guest Play without requiring sign-in or network connectivity.
 */
interface GameDataRepository {
    val isOfflineMode: Boolean

    /** Optional offline save integrity/recovery state stream (null for cloud repositories). */
    val saveRecoveryState: StateFlow<OfflineSaveRecoveryState>? get() = null

    fun observeProfile(userId: String): Flow<PlayerProfile?>
    fun observeOwnedRangers(userId: String): Flow<List<OwnedRanger>>
    fun observeOwnedZords(userId: String): Flow<List<OwnedZord>>
    fun observePvpProfiles(): Flow<List<PvpProfile>>
    fun observePvpLogs(userId: String): Flow<List<PvpLog>>
    fun observePublicClans(): Flow<List<Clan>>
    fun observeClan(clanId: String): Flow<Clan?>
    fun observeClanMessages(clanId: String): Flow<List<ClanMessage>>
    fun observeLeaderboardEntries(): Flow<List<LeaderboardEntry>>

    suspend fun ensurePlayerInitialized(): Result<Unit>

    /** Safely retries deferred optional startup reconciliation persistence if any is pending. */
    suspend fun retryPendingReconciliation(): Result<Unit> = Result.success(Unit)

    /** Syncs the authoritative weekly event clock from server timestamp when online. */
    suspend fun syncServerEventClock(): Result<Long> =
        Result.success(com.example.model.ServerControlledEventClock.currentAuthoritativeEpochMs())

    suspend fun syncPvpProfile(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
    ): Result<Unit>

    suspend fun updateSquadAndZord(squadIds: List<String>, activeZordId: String): Result<Unit>

    suspend fun updateSquadFormation(
        squadIds: List<String>,
        formation: Map<String, Int>,
        activeZordId: String,
    ): Result<Unit>

    suspend fun updateMultiZordLoadout(multiZordIds: List<String>): Result<Unit>

    suspend fun saveCarrierConfiguration(config: SavedCarrierConfiguration): Result<Unit>

    suspend fun recordBattleRewards(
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
        isBattleVictory: Boolean = isMissionVictory,
        missionId: String? = null,
        starsEarned: Int = 0,
        gemColor: GemColor? = null,
        gemTier: GemTier? = null,
        gemAmount: Int = 0,
        bonusLowerTierGemAmount: Int = 0,
        storyDifficulty: StoryDifficulty = StoryDifficulty.NORMAL,
        gridCredsDelta: Int = 0,
        materialXDelta: Int = 0,
        materialYDelta: Int = 0,
        materialZDelta: Int = 0,
        performanceScore: Int = 0,
        protectedAllyHpPct: Float? = null,
        usedModeChange: Boolean = false,
        secondaryShardTargetId: String? = null,
        secondaryShardAmount: Int = 0,
        secondaryIsZordShard: Boolean = false,
        battleInstanceId: String? = null,
    ): Result<String?>

    suspend fun claimChapterStarChest(profile: PlayerProfile, chestId: String): Result<String>
    suspend fun claimAllChapterStarChests(profile: PlayerProfile, chapterId: String): Result<String>

    suspend fun claimDailyMission(
        profile: PlayerProfile,
        missionId: String,
        todayKey: String = DailyMissionCatalog.currentUtcDateKey(),
    ): Result<String>

    suspend fun claimDailyBonusCrate(
        profile: PlayerProfile,
        todayKey: String = DailyMissionCatalog.currentUtcDateKey(),
    ): Result<String>

    suspend fun claimAllDailyRewards(
        profile: PlayerProfile,
        todayKey: String = DailyMissionCatalog.currentUtcDateKey(),
    ): Result<String>

    suspend fun recordPvpResult(
        profile: PlayerProfile,
        opponentName: String,
        opponentRating: Long,
        victory: Boolean,
        zordUsedId: String,
    ): Result<Unit>

    suspend fun openSupplyPod(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        isMegaPod: Boolean,
    ): Result<GameRepository.LootBoxOutcome>

    suspend fun openSeasonalSupplyPod(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        season: RangerSeason,
        useCrystals: Boolean,
    ): Result<GameRepository.LootBoxOutcome>

    suspend fun unlockOrStarUpRanger(
        profile: PlayerProfile,
        owned: OwnedRanger,
        unlockShardsCost: Int,
    ): Result<Unit>

    suspend fun trainRangerLevel(
        profile: PlayerProfile,
        owned: OwnedRanger,
    ): Result<Unit>

    suspend fun prestigeRanger(
        profile: PlayerProfile,
        owned: OwnedRanger,
    ): Result<String>

    suspend fun upgradeRangerMove(
        profile: PlayerProfile,
        owned: OwnedRanger,
        moveSlot: Int,
    ): Result<String>

    suspend fun upgradeRangerWeapon(
        profile: PlayerProfile,
        owned: OwnedRanger,
    ): Result<String>

    suspend fun toggleWeaponEnhancement(
        owned: OwnedRanger,
        enhancementId: String,
    ): Result<String>

    suspend fun setMissionSelectedDifficulty(
        profile: PlayerProfile,
        missionId: String,
        difficulty: StoryDifficulty,
    ): Result<Unit>

    suspend fun recordCodexBattleObservations(
        profile: PlayerProfile,
        codexDelta: Map<String, String>,
        bossAdaptationUpdates: Map<String, String> = emptyMap(),
    ): Result<Unit>

    suspend fun claimCodexReward(
        profile: PlayerProfile,
        rewardKey: String,
    ): Result<String>

    suspend fun claimAllCodexRewards(
        profile: PlayerProfile,
        section: CodexRewardSection,
    ): Result<String>

    suspend fun updateProfileCustomization(
        profile: PlayerProfile,
        titleId: String,
        plateId: String,
        favoriteRangerId: String,
        insigniaId: String = profile.equippedInsigniaId,
    ): Result<Unit>

    suspend fun commitMaster(
        profile: PlayerProfile,
        masterId: String,
    ): Result<String>

    suspend fun completeMasterChallenge(
        profile: PlayerProfile,
        masterId: String,
        challengeId: String,
    ): Result<String>

    suspend fun selectMasterFocusNode(
        profile: PlayerProfile,
        masterId: String,
        nodeId: String,
    ): Result<String>

    suspend fun claimMasterReward(
        profile: PlayerProfile,
        masterId: String,
        rewardId: String,
    ): Result<String>

    suspend fun completeTutorial(
        profile: PlayerProfile,
        tutorialId: String,
    ): Result<Unit>

    suspend fun markTutorialSectionVisited(
        profile: PlayerProfile,
        sectionId: String,
    ): Result<Unit>

    suspend fun updateUserSettings(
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
    ): Result<Unit>

    suspend fun unlockOrUpgradeZord(
        profile: PlayerProfile,
        owned: OwnedZord,
        unlockShardsCost: Int,
        mode: String,
    ): Result<Unit>

    suspend fun upgradeZordStar(
        profile: PlayerProfile,
        owned: OwnedZord,
    ): Result<String>

    suspend fun prestigeZord(
        profile: PlayerProfile,
        owned: OwnedZord,
    ): Result<String>

    suspend fun upgradeZordPassive(
        profile: PlayerProfile,
        owned: OwnedZord,
        passiveSlot: Int,
    ): Result<String>

    suspend fun upgradeZordComponent(
        profile: PlayerProfile,
        owned: OwnedZord,
        componentId: String,
    ): Result<String>

    suspend fun setActiveCombinedZord(
        combinedZordId: String,
        ownedZords: List<OwnedZord>,
    ): Result<String>

    suspend fun setActiveSeasonPass(profile: PlayerProfile, trackId: SeasonPassTrackId): Result<Unit>
    suspend fun claimFreePassRank(
        profile: PlayerProfile,
        rank: Int,
        trackId: SeasonPassTrackId = BattlePassCatalog.activeTrack(profile),
    ): Result<String>
    suspend fun claimPrestigeCredRank(
        profile: PlayerProfile,
        trackId: SeasonPassTrackId = BattlePassCatalog.activeTrack(profile),
    ): Result<Int>
    suspend fun claimAllPassRewards(
        profile: PlayerProfile,
        trackId: SeasonPassTrackId = BattlePassCatalog.activeSeasonPassTrack(profile),
    ): Result<String>
    suspend fun claimSeasonPassBattlizerSelection(
        profile: PlayerProfile,
        trackId: SeasonPassTrackId,
        battlizerId: String,
    ): Result<String>
    suspend fun claimPassAct(
        profile: PlayerProfile,
        actId: String,
        rangers: List<OwnedRanger>,
        zords: List<OwnedZord>,
    ): Result<Int>

    suspend fun claimAllPassActs(
        profile: PlayerProfile,
        rangers: List<OwnedRanger>,
        zords: List<OwnedZord>,
    ): Result<Int>

    suspend fun purchaseCredOffering(profile: PlayerProfile, offeringId: String): Result<String>
    suspend fun purchaseCredResourceExchange(
        profile: PlayerProfile,
        offerId: String,
        quantity: Int,
        paymentCurrency: CredExchangePaymentCurrency = CredExchangePaymentCurrency.GRID_CREDS,
    ): Result<CredExchangeReceipt>
    suspend fun equipRangerSuit(
        profile: PlayerProfile,
        rangerId: String,
        suitFormId: String?,
    ): Result<String>

    suspend fun recordBattleTowerOutcome(
        profile: PlayerProfile,
        towerId: BattleTowerId,
        floor: Int,
        victory: Boolean,
        usedModifierIds: List<String>,
        hiddenZordTriggered: Boolean,
        hiddenZordDefeated: Boolean,
        battleInstanceId: String? = null,
    ): Result<TowerFloorRewards?>

    suspend fun recordCombatTelemetry(
        profile: PlayerProfile,
        unitedAttacks: Int = 0,
        specialAttacks: Int = 0,
        statusApplied: Int = 0,
        supportMoves: Int = 0,
        hadSynergyWin: Boolean = false,
        usedZordWin: Boolean = false,
        bossesDefeated: Int = 0,
    ): Result<Unit>

    suspend fun publishLeaderboardEntry(
        profile: PlayerProfile,
        rangers: List<OwnedRanger>,
    ): Result<Unit>

    suspend fun updateLeaderboardSettings(
        profile: PlayerProfile,
        rangers: List<OwnedRanger>,
        friendUids: List<String>,
        leaderboardOptIn: Boolean,
    ): Result<Unit>

    suspend fun updateCosmeticLoadout(
        profile: PlayerProfile,
        zordCosmeticId: String,
        abilityVfxId: String,
    ): Result<Unit>

    suspend fun updateRangerVfxLoadout(
        profile: PlayerProfile,
        targetRangerId: String?,
        abilityVfxId: String,
    ): Result<Unit>

    suspend fun updateZordAuraLoadout(
        profile: PlayerProfile,
        targetZordId: String,
        auraId: String,
    ): Result<Unit>

    suspend fun createClan(profile: PlayerProfile, name: String, tag: String): Result<String>
    suspend fun joinClan(clan: Clan): Result<Unit>
    suspend fun leaveClan(clan: Clan): Result<Unit>
    suspend fun sendClanMessage(clan: Clan, profile: PlayerProfile, text: String): Result<Unit>
    suspend fun recordClanZordRaidStrike(
        clanId: String,
        profile: PlayerProfile,
        zordName: String,
        damageDealt: Long,
    ): Result<Boolean>

    suspend fun respawnClanRaidBoss(clan: Clan): Result<Unit>
    suspend fun contributeToClanZord(
        clan: Clan,
        profile: PlayerProfile,
        useAlloy: Boolean,
    ): Result<Long>

    // --- Saved Ranger Formations (Up to 3 independent slots) ---
    suspend fun saveFormationSlot(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        slotIndex: Int,
        name: String,
        squadIds: List<String>,
        formation: Map<String, Int>,
        activeZordId: String,
        activeCombinedZordId: String = "",
        switchToSlot: Boolean = true,
        multiZordIds: List<String> = emptyList(),
    ): Result<Unit>

    suspend fun switchFormationSlot(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        slotIndex: Int,
    ): Result<Unit>

    // --- Expedition Hub, Free 500-Level Expedition Pass & Permanent Expedition Shop ---
    suspend fun deployExpedition(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        expeditionId: String,
        difficulty: ExpeditionDifficulty,
        rangerId: String,
        zordId: String? = null,
        nowMs: Long = System.currentTimeMillis(),
    ): Result<ActiveExpeditionDeployment>

    suspend fun claimExpedition(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        expeditionId: String,
        nowMs: Long = System.currentTimeMillis(),
    ): Result<ExpeditionCompletionReport>

    suspend fun claimAllCompletedExpeditions(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        nowMs: Long = System.currentTimeMillis(),
    ): Result<String>

    suspend fun recallExpedition(
        profile: PlayerProfile,
        expeditionId: String,
    ): Result<Unit>

    suspend fun claimExpeditionPassLevel(
        profile: PlayerProfile,
        level: Int,
    ): Result<String>

    suspend fun claimExpeditionPassPrestige(
        profile: PlayerProfile,
    ): Result<String>

    suspend fun claimAllExpeditionPassRewards(
        profile: PlayerProfile,
    ): Result<String>

    suspend fun purchaseExpeditionShopItem(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        listingId: String,
    ): Result<String>

    // --- Transformable Zords & Weekly Special Ops Expansion ---
    suspend fun setZordForm(
        owned: OwnedZord,
        formId: String,
    ): Result<String>

    suspend fun recordSpecialOpsResult(
        profile: PlayerProfile,
        operationId: String,
        difficulty: SpecialOpsDifficulty,
        weekKey: String = SpecialOpsCatalog.currentWeekKey(),
        victory: Boolean,
        usedZordPhase: Boolean = false,
        battleInstanceId: String? = null,
        masterDropRoll: Int? = null,
    ): Result<String>

    suspend fun claimSpecialOpsChallenge(
        profile: PlayerProfile,
        challengeId: String,
        weekKey: String = SpecialOpsCatalog.currentWeekKey(),
    ): Result<String>

    suspend fun purchaseSpecialOpsShopItem(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        listingId: String,
        weekKey: String = SpecialOpsCatalog.currentWeekKey(),
    ): Result<String>

    // --- Earth Prime Campaign Overhaul (Act Milestones, Challenges & Mastery) ---
    suspend fun claimActMilestone(
        profile: PlayerProfile,
        actId: String,
        milestoneId: String,
    ): Result<String>

    suspend fun claimActChallenge(
        profile: PlayerProfile,
        actId: String,
        challengeId: String,
    ): Result<String>

    suspend fun claimActMastery(
        profile: PlayerProfile,
        actId: String,
    ): Result<String>

    // --- Grid Dungeons (Machine Moon Base, Weapons & Shop) ---
    suspend fun openGridDungeonChest(profile: PlayerProfile): Result<com.example.model.GridDungeonRewardBundle>
    suspend fun openDungeonSupplyChest(
        profile: PlayerProfile,
        dungeonId: String = com.example.model.DungeonSupplyChestCatalog.MACHINE_MOON_BASE_DUNGEON_ID,
        chestId: String = com.example.model.DungeonSupplyChestCatalog.MACHINE_MOON_BASE_CHEST_ID,
        redemptionId: String? = null,
    ): Result<com.example.model.DungeonSupplyChestOpenResult> =
        Result.failure(UnsupportedOperationException("Dungeon Supply Chest opening is not supported in this repository."))
    suspend fun purchaseGridDungeonShopOffer(profile: PlayerProfile, offer: com.example.model.GridDungeonShopOfferDef): Result<String>
    suspend fun saveGridDungeonExploration(
        profile: PlayerProfile,
        exploredRoomIds: List<String>,
        solvedPuzzleIds: List<String>,
        weeklyClearedRoomIds: List<String> = emptyList(),
        unlockedWeeklyItemIds: List<String> = emptyList(),
        triggeredBossRoomIds: List<String> = emptyList(),
        checkpointFloorCoord: String? = null,
        clearCheckpoint: Boolean = false,
        puzzleEffectKeys: List<String> = emptyList(),
        unlockedSecretRoomIds: List<String> = emptyList(),
        completedTriumphIds: List<String> = emptyList(),
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Unit>
    suspend fun solveGridDungeonPuzzle(
        profile: PlayerProfile,
        room: com.example.model.GridRoomDef,
        evalResult: com.example.model.GridDungeonPuzzleEngine.PuzzleEvaluationResult,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<String>
    suspend fun claimGridDungeonRoomReward(
        profile: PlayerProfile,
        roomId: String,
        credits: Long,
        powerCoins: Long,
        morphinCrystals: Int,
        zordShards: Map<String, Int> = emptyMap(),
        bonusMaterials: Map<com.example.model.ZordMaterialId, Int> = emptyMap(),
        weeklyItemId: String? = null,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
        battleInstanceId: String? = null,
    ): Result<String>
    suspend fun recordGridDungeonBossClear(
        profile: PlayerProfile,
        bossId: String,
        isFirstWeeklyClear: Boolean,
        rewards: com.example.model.GridDungeonRewardBundle,
        battleInstanceId: String? = null,
    ): Result<Unit>
    suspend fun discoverGridDungeonSecret(
        profile: PlayerProfile,
        secretRoomId: String,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<String>
    suspend fun triggerGridScannerPing(
        profile: PlayerProfile,
        floorIndex: Int,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<String>
    suspend fun rechargeGridScannerAtCheckpoint(
        profile: PlayerProfile,
        floorIndex: Int,
        roomId: String,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<String>
    suspend fun ascendGridDungeonFloor(
        profile: PlayerProfile,
        fromFloor: Int,
        toFloor: Int,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Unit>
    suspend fun activateGridDungeonCheckpoint(
        profile: PlayerProfile,
        roomId: String,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<String>
    suspend fun fastTravelGridDungeonCheckpoint(
        profile: PlayerProfile,
        fromFloor: Int,
        targetRoomId: String,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<com.example.model.GridRoomDef>
    suspend fun completeGridDungeonCheckpointRecovery(
        profile: PlayerProfile,
        roomId: String,
        squadMaxHpByRangerId: Map<String, Int>,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Map<String, Int>>
    suspend fun persistGridDungeonRangerHp(
        profile: PlayerProfile,
        rangerHpById: Map<String, Int>,
        rangerMaxHpById: Map<String, Int>,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Unit>
    suspend fun recordGridDungeonRoomEnvironmentChange(
        profile: PlayerProfile,
        roomId: String,
        kind: com.example.model.DungeonRoomStateChangeKind,
        objectId: String,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Unit>
    suspend fun discoverGridDungeonCrossFloorConnection(
        profile: PlayerProfile,
        connectionId: String,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<String>
    suspend fun traverseGridDungeonCrossFloorConnection(
        profile: PlayerProfile,
        fromFloor: Int,
        connectionId: String,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<com.example.model.GridRoomDef>
    suspend fun executeGridDungeonEnvInteraction(
        profile: PlayerProfile,
        ownedRangers: Map<String, OwnedRanger>,
        objectId: String,
        methodId: String,
        squadMaxHpByRangerId: Map<String, Int> = emptyMap(),
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<com.example.model.EnvObjectInteractionResult>
    suspend fun submitGridDungeonOptionalPuzzleStep(
        profile: PlayerProfile,
        puzzleId: String,
        stepIndex: Int,
        squadMaxHpByRangerId: Map<String, Int> = emptyMap(),
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<com.example.model.OptionalPuzzleAttemptResult>
    suspend fun submitGridDungeonCipherCode(
        profile: PlayerProfile,
        consoleId: String,
        enteredDigits: List<Int>,
        squadMaxHpByRangerId: Map<String, Int> = emptyMap(),
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<com.example.model.CipherSubmitResult>
    suspend fun placeGridDungeonWeaponPedestal(
        profile: PlayerProfile,
        pedestalId: String,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<com.example.model.PedestalPlacementResult>
    suspend fun claimGridDungeonZeoCrystalAura(
        profile: PlayerProfile,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<com.example.model.ZeoSanctumClaimResult>
    suspend fun claimGridDungeonZeoSanctumChest(
        profile: PlayerProfile,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<com.example.model.ZeoSanctumClaimResult>
    suspend fun claimMachineMoonBaseTriumph(
        profile: PlayerProfile,
        triumphId: String,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<String>
    suspend fun claimSecretHunterReward(
        profile: PlayerProfile,
        choice: com.example.model.SecretHunterRewardChoice,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<String>
    suspend fun claimChallengeModifierMastery(
        profile: PlayerProfile,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<String>
    suspend fun equipMachineWeapon(profile: PlayerProfile, rangerId: String, weaponId: String): Result<String>
    suspend fun selectMachineWeaponPassive(profile: PlayerProfile, rangerId: String, weaponId: String, passiveId: String): Result<String>

    // --- Global Update: Secure Tower Milestone Claim, Challenge Mode Perks/Clears & Endless Arena Finalization ---
    suspend fun claimTowerMilestone(
        profile: PlayerProfile,
        towerId: BattleTowerId,
        floor: Int,
    ): Result<String>

    suspend fun selectChallengeWeaponPerks(
        profile: PlayerProfile,
        weaponId: String,
        perkIds: List<String>,
    ): Result<String>

    suspend fun recordGridDungeonChallengeClear(
        profile: PlayerProfile,
        dungeonId: String,
        bossId: String,
        selectedModifierIds: List<String>,
        rewards: com.example.model.GridDungeonRewardBundle,
        droppedChallengeWeaponId: String? = null,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
        battleInstanceId: String? = null,
    ): Result<String>

    suspend fun recordEndlessArenaRunFinalization(
        profile: PlayerProfile,
        rewards: com.example.model.EndlessArenaFinalRewards,
    ): Result<String>

    /**
     * Authoritative durable PvE battle reward persistence entry point returning an explicit
     * [BattleRewardPersistenceOutcome] backed by atomic transactions (cloud) or mutex snapshots (offline).
     */
    suspend fun recordDurableBattleReward(
        record: PendingBattleRewardRecord,
        fallbackProfile: PlayerProfile,
    ): BattleRewardPersistenceOutcome

    suspend fun exportOfflineSavePackage(): Result<OfflineSaveExportResult> =
        Result.failure(
            UnsupportedOperationException(
                "Offline save export is only supported for local offline profiles and cannot access cloud accounts.",
            ),
        )

    suspend fun inspectOfflineSaveImport(rawContent: String): Result<OfflineSaveImportPreview> =
        Result.failure(
            UnsupportedOperationException(
                "Offline save import is only supported for local offline profiles and cannot overwrite cloud accounts.",
            ),
        )

    suspend fun commitOfflineSaveImport(preview: OfflineSaveImportPreview): Result<OfflineSaveSummary> =
        Result.failure(
            UnsupportedOperationException(
                "Offline save import cannot be committed into a cloud account.",
            ),
        )
}
