package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.combat.BattleResultSummary
import com.example.data.BattleRewardPersistenceCoordinator
import com.example.data.BattleRewardPersistenceOutcome
import com.example.data.InMemoryOfflineStorage
import com.example.data.InMemoryPendingBattleRewardStorage
import com.example.data.OfflineGameRepository
import com.example.data.PendingBattleRewardPayload
import com.example.data.PendingBattleRewardRecord
import com.example.data.PendingBattleRewardStore
import com.example.data.PendingCombatTelemetry
import com.example.data.PendingGridDungeonRewardBundleDto
import com.example.data.PvEBattleRewardTransactionEngine
import com.example.data.SharedPreferencesPendingBattleRewardStorage
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.CampaignCatalog
import com.example.model.EndlessArenaCatalog
import com.example.model.EndlessArenaKind
import com.example.model.GridDungeonRewardBundle
import com.example.model.MaterialFarmingCatalog
import com.example.model.OwnedRanger
import com.example.model.PlayerProfile
import com.example.model.SecureRewardClaimEngine
import com.example.model.SpecialOpsCatalog
import com.example.model.SpecialOpsDifficulty
import com.example.model.StoryDifficulty
import com.example.model.StoryDifficultyEngine
import com.example.ui.presentation.LivingGraphicNovelDirector
import com.example.ui.presentation.PresentationEventAdapters
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.atomic.AtomicInteger

/**
 * Phase 1B regression test suite verifying PvE battle reward durability,
 * transactional live-state safety, battle-instance-ID idempotency, retry recovery,
 * concurrency serialization, and Living Graphic Novel identity compatibility.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BattleRewardDurabilityAndIdempotencyTest {

    private fun missionRecord(
        battleInstanceId: String,
        coins: Int = 250,
        crystals: Int = 25,
        missionId: String? = "m1_1",
        stars: Int = 3,
        difficulty: StoryDifficulty = StoryDifficulty.NORMAL,
        isOffline: Boolean = true,
    ): PendingBattleRewardRecord = PendingBattleRewardRecord(
        battleInstanceId = battleInstanceId,
        userId = OfflineGameRepository.OFFLINE_USER_ID,
        isOfflineScope = isOffline,
        createdAtMs = 1_700_000_000_000L,
        payload = PendingBattleRewardPayload.MissionReward(
            coinsDelta = coins,
            crystalsDelta = crystals,
            keysDelta = 1,
            passXpDelta = 60,
            alloysDelta = 2,
            coresDelta = 3,
            playerXpDelta = 80,
            shardTargetId = "mmpr_red",
            shardAmount = 4,
            isZordShard = false,
            isMissionVictory = true,
            isBattleVictory = true,
            missionId = missionId,
            starsEarned = stars,
            storyDifficultyName = difficulty.name,
        ),
        telemetry = PendingCombatTelemetry(unitedAttacks = 1, specialAttacks = 2),
    )

    // -------------------------------------------------------------------------
    // 1. Normal successful PvE reward recording (Mission, Tower, SpecOps, Grid Dungeon, Endless)
    // -------------------------------------------------------------------------
    @Test
    fun normalSuccessfulPveRewardRecordingAcrossAllPveModes() = runBlocking {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized()
        val initial = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Mission
        val missionOut = repo.recordDurableBattleReward(
            missionRecord("battle_norm_mission_1", coins = 300, crystals = 15, missionId = "ch1_m1", stars = 2),
            initial,
        )
        assertTrue(missionOut is BattleRewardPersistenceOutcome.Recorded)
        val afterMission = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(initial.powerCoins + 300L, afterMission.powerCoins)
        assertEquals(initial.morphinCrystals + 15L, afterMission.morphinCrystals)
        assertTrue(SecureRewardClaimEngine.isBattleRewardRecorded(afterMission, "battle_norm_mission_1"))

        // Battle Tower
        val towerRecord = PendingBattleRewardRecord(
            battleInstanceId = "battle_norm_tower_1",
            userId = OfflineGameRepository.OFFLINE_USER_ID,
            isOfflineScope = true,
            createdAtMs = 1_700_000_001_000L,
            payload = PendingBattleRewardPayload.BattleTowerReward(
                towerIdKey = BattleTowerId.STANDARD.key,
                floor = 1,
                victory = true,
            ),
        )
        val towerOut = repo.recordDurableBattleReward(towerRecord, afterMission)
        assertTrue(towerOut is BattleRewardPersistenceOutcome.Recorded)
        val expectedTowerRewards = BattleTowerCatalog.previewFloorRewards(
            towerId = BattleTowerId.STANDARD,
            floor = 1,
            activeModifierIds = emptyList(),
            isFirstClearOfMilestone = false,
            hiddenZordCleared = false,
        )
        val afterTower = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(afterMission.powerCoins + expectedTowerRewards.coins, afterTower.powerCoins)
        assertTrue(SecureRewardClaimEngine.isBattleRewardRecorded(afterTower, "battle_norm_tower_1"))

        // Special Ops
        val op = SpecialOpsCatalog.allRotatingOperations.first()
        val specOpsRecord = PendingBattleRewardRecord(
            battleInstanceId = "battle_norm_specops_1",
            userId = OfflineGameRepository.OFFLINE_USER_ID,
            isOfflineScope = true,
            createdAtMs = 1_700_000_002_000L,
            payload = PendingBattleRewardPayload.SpecialOpsReward(
                operationId = op.id,
                difficultyName = SpecialOpsDifficulty.OPERATIVE.name,
                weekKey = "2026-W50",
                victory = true,
                usedZordPhase = false,
                masterDropRoll = 99,
            ),
        )
        val specOpsOut = repo.recordDurableBattleReward(specOpsRecord, afterTower)
        assertTrue(specOpsOut is BattleRewardPersistenceOutcome.Recorded)
        val afterSpecOps = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(afterSpecOps.specOpsCrystals > afterTower.specOpsCrystals)
        assertTrue(SecureRewardClaimEngine.isBattleRewardRecorded(afterSpecOps, "battle_norm_specops_1"))

        // Grid Dungeon Boss
        val bossBundle = GridDungeonRewardBundle(
            sourceTitle = "Klank & Orbus",
            gridDungeonCreditsEarned = 120L,
            powerCoinsEarned = 400L,
            zordCrystalsEarned = emptyMap(),
        )
        val gdRecord = PendingBattleRewardRecord(
            battleInstanceId = "battle_norm_gd_boss_1",
            userId = OfflineGameRepository.OFFLINE_USER_ID,
            isOfflineScope = true,
            createdAtMs = 1_700_000_003_000L,
            payload = PendingBattleRewardPayload.GridDungeonBossReward(
                bossId = "klank_orbus",
                isFirstWeeklyClear = true,
                rewards = PendingGridDungeonRewardBundleDto.fromDomain(bossBundle),
            ),
        )
        val gdOut = repo.recordDurableBattleReward(gdRecord, afterSpecOps)
        assertTrue(gdOut is BattleRewardPersistenceOutcome.Recorded)
        val afterGd = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(afterSpecOps.gridDungeonCredits + 120L, afterGd.gridDungeonCredits)
        assertEquals(afterSpecOps.powerCoins + 400L, afterGd.powerCoins)
        assertTrue(SecureRewardClaimEngine.isBattleRewardRecorded(afterGd, "battle_norm_gd_boss_1"))

        // Endless Arena
        val arenaRewards = EndlessArenaCatalog.computeFinalRewards(
            runId = "battle_norm_endless_1",
            kind = EndlessArenaKind.SOLO,
            wavesCleared = 5,
            earnedWeaponIds = emptyList(),
        )
        val arenaRecord = PendingBattleRewardRecord(
            battleInstanceId = "battle_norm_endless_1",
            userId = OfflineGameRepository.OFFLINE_USER_ID,
            isOfflineScope = true,
            createdAtMs = 1_700_000_004_000L,
            payload = PendingBattleRewardPayload.EndlessArenaReward(
                runId = arenaRewards.runId,
                arenaKindKey = arenaRewards.arenaKind.key,
                wavesCleared = arenaRewards.wavesCleared,
                bossesDefeated = arenaRewards.bossesDefeated,
                specOpsCrystals = arenaRewards.specOpsCrystals,
                powerCoins = arenaRewards.powerCoins,
                upgradeCores = arenaRewards.upgradeCores,
                zordAlloys = arenaRewards.zordAlloys,
                passXp = arenaRewards.passXp,
            ),
        )
        val arenaOut = repo.recordDurableBattleReward(arenaRecord, afterGd)
        assertTrue(arenaOut is BattleRewardPersistenceOutcome.Recorded)
        val afterArena = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(afterGd.specOpsCrystals + arenaRewards.specOpsCrystals, afterArena.specOpsCrystals)
    }

    // -------------------------------------------------------------------------
    // 2. Repeating the same battle ID (zero double grant, zero duplicate side effects)
    // -------------------------------------------------------------------------
    @Test
    fun repeatingSameBattleIdReturnsAlreadyRecordedWithoutDoubleGrant() = runBlocking {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized()
        val initial = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val sideEffectCount = AtomicInteger(0)

        val store = PendingBattleRewardStore(InMemoryPendingBattleRewardStorage(), "offline_test_dup")
        val coordinator = BattleRewardPersistenceCoordinator(
            store = store,
            executePersist = { rec, prof -> repo.recordDurableBattleReward(rec, prof) },
            onFirstTimeRecordedSideEffects = { _, _, _ -> sideEffectCount.incrementAndGet() },
        )

        val rec = missionRecord("battle_repeat_same_1", coins = 500, crystals = 40, missionId = null, stars = 0)
        val first = coordinator.submitAndPersist(rec, initial)
        assertTrue(first is BattleRewardPersistenceOutcome.Recorded)
        val afterFirst = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(initial.powerCoins + 500L, afterFirst.powerCoins)
        assertEquals(initial.morphinCrystals + 40L, afterFirst.morphinCrystals)
        assertEquals(1, sideEffectCount.get())

        // Repeat submission with the exact same battleInstanceId
        val second = coordinator.submitAndPersist(rec, initial)
        assertTrue(second is BattleRewardPersistenceOutcome.AlreadyRecorded)
        val afterSecond = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(afterFirst.powerCoins, afterSecond.powerCoins)
        assertEquals(afterFirst.morphinCrystals, afterSecond.morphinCrystals)
        assertEquals(afterFirst.totalBattlesWon, afterSecond.totalBattlesWon)
        assertEquals(1, sideEffectCount.get())
        assertEquals(0, store.listPending().size)
    }

    // -------------------------------------------------------------------------
    // 3. Two separate battle IDs with identical reward amounts
    // -------------------------------------------------------------------------
    @Test
    fun twoSeparateBattleIdsWithIdenticalRewardsBothGrantIndependently() = runBlocking {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized()
        val initial = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        val recA = missionRecord("battle_distinct_A", coins = 200, crystals = 10, missionId = null, stars = 0)
        val recB = missionRecord("battle_distinct_B", coins = 200, crystals = 10, missionId = null, stars = 0)

        val outA = repo.recordDurableBattleReward(recA, initial)
        val outB = repo.recordDurableBattleReward(recB, initial)

        assertTrue(outA is BattleRewardPersistenceOutcome.Recorded)
        assertTrue(outB is BattleRewardPersistenceOutcome.Recorded)

        val finalProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(initial.powerCoins + 400L, finalProfile.powerCoins)
        assertEquals(initial.morphinCrystals + 20L, finalProfile.morphinCrystals)
        assertTrue(SecureRewardClaimEngine.isBattleRewardRecorded(finalProfile, "battle_distinct_A"))
        assertTrue(SecureRewardClaimEngine.isBattleRewardRecorded(finalProfile, "battle_distinct_B"))
    }

    // -------------------------------------------------------------------------
    // 4. Firestore transaction retry simulation (optimistic concurrency contention)
    // -------------------------------------------------------------------------
    @Test
    fun firestoreTransactionRetryRecomputesAgainstUpdatedLiveStateAndAppliesOnce() {
        var liveProfile = PlayerProfile(
            userId = "cloud_u1",
            powerCoins = 1000L,
            morphinCrystals = 200L,
        )
        val request = PvEBattleRewardTransactionEngine.MissionRewardRequest(
            coinsDelta = 350,
            crystalsDelta = 30,
            keysDelta = 0,
            passXpDelta = 50,
            alloysDelta = 0,
            coresDelta = 0,
            playerXpDelta = 40,
            shardTargetId = null,
            shardAmount = 0,
            isZordShard = false,
            isMissionVictory = true,
            isBattleVictory = true,
            missionId = null,
            starsEarned = 3,
            gemColor = null,
            gemTier = null,
            gemAmount = 0,
            bonusLowerTierGemAmount = 0,
            storyDifficulty = StoryDifficulty.NORMAL,
            gridCredsDelta = 0,
            materialXDelta = 0,
            materialYDelta = 0,
            materialZDelta = 0,
            performanceScore = 0,
            protectedAllyHpPct = null,
            usedModeChange = false,
            secondaryShardTargetId = null,
            secondaryShardAmount = 0,
            secondaryIsZordShard = false,
            battleInstanceId = "battle_tx_retry_1",
        )

        // Attempt 1 reads liveProfile (1000 coins), but before commit another device adds +500 coins (contention abort)
        val attempt1Plan = PvEBattleRewardTransactionEngine.computeMissionBattleReward(
            uid = "cloud_u1",
            liveProfile = liveProfile,
            existingRangers = emptyMap(),
            existingZords = emptyMap(),
            req = request,
        )
        assertTrue(attempt1Plan is PvEBattleRewardTransactionEngine.TransactionalRewardPlan.Apply)
        // Simulate concurrent external mutation before attempt 1 commits -> Firestore aborts attempt 1 and retries
        liveProfile = liveProfile.copy(powerCoins = 1500L, unlockedCosmeticIds = listOf("title_alpha"))

        // Attempt 2 runs against the fresh liveProfile (1500 coins + title_alpha) and commits
        val attempt2Plan = PvEBattleRewardTransactionEngine.computeMissionBattleReward(
            uid = "cloud_u1",
            liveProfile = liveProfile,
            existingRangers = emptyMap(),
            existingZords = emptyMap(),
            req = request,
        )
        assertTrue(attempt2Plan is PvEBattleRewardTransactionEngine.TransactionalRewardPlan.Apply)
        liveProfile = (attempt2Plan as PvEBattleRewardTransactionEngine.TransactionalRewardPlan.Apply).nextProfile
        assertEquals(1850L, liveProfile.powerCoins)
        assertEquals(230L, liveProfile.morphinCrystals)
        assertEquals(listOf("title_alpha"), liveProfile.unlockedCosmeticIds)

        // Attempt 3 (spurious replay after commit) sees ledger entry and returns AlreadyRecorded
        val attempt3Plan = PvEBattleRewardTransactionEngine.computeMissionBattleReward(
            uid = "cloud_u1",
            liveProfile = liveProfile,
            existingRangers = emptyMap(),
            existingZords = emptyMap(),
            req = request,
        )
        assertTrue(attempt3Plan is PvEBattleRewardTransactionEngine.TransactionalRewardPlan.AlreadyRecorded)
        assertEquals(1850L, liveProfile.powerCoins)
    }

    // -------------------------------------------------------------------------
    // 5. Failure before transaction commit -> retained in queue, retry succeeds
    // -------------------------------------------------------------------------
    @Test
    fun failureBeforeCommitRetainsPendingRecordAndSucceedsOnRetry() = runBlocking {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized()
        val initial = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        val store = PendingBattleRewardStore(InMemoryPendingBattleRewardStorage(), "cloud_u1_pre_fail")
        var failNext = true
        val coordinator = BattleRewardPersistenceCoordinator(
            store = store,
            executePersist = { rec, prof ->
                if (failNext) {
                    failNext = false
                    BattleRewardPersistenceOutcome.RetryRequired(rec.battleInstanceId, "Network unavailable")
                } else {
                    repo.recordDurableBattleReward(rec, prof)
                }
            },
        )

        val rec = missionRecord("battle_fail_before_commit", coins = 450, crystals = 20, missionId = null, stars = 0)
        val firstOutcome = coordinator.submitAndPersist(rec, initial)
        assertTrue(firstOutcome is BattleRewardPersistenceOutcome.QueuedForRetry)

        // State unchanged, pending record retained with attemptCount == 1
        val midProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(initial.powerCoins, midProfile.powerCoins)
        val queued = store.get("battle_fail_before_commit")
        assertNotNull(queued)
        assertEquals(1, queued!!.attemptCount)

        // Retry drains and succeeds cleanly
        val drained = coordinator.drainPending(midProfile)
        assertEquals(1, drained.size)
        assertTrue(drained.first() is BattleRewardPersistenceOutcome.Recorded)
        val finalProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(initial.powerCoins + 450L, finalProfile.powerCoins)
        assertEquals(0, store.listPending().size)
    }

    // -------------------------------------------------------------------------
    // 6. Failure AFTER commit but BEFORE client acknowledgement -> retry observes AlreadyRecorded
    // -------------------------------------------------------------------------
    @Test
    fun failureAfterCommitBeforeAckResolvesCleanlyWithoutDoubleGrantOnRetry() = runBlocking {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized()
        val initial = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        val store = PendingBattleRewardStore(InMemoryPendingBattleRewardStorage(), "cloud_u1_ack_loss")
        var simulateAckDrop = true
        val sideEffects = AtomicInteger(0)

        val coordinator = BattleRewardPersistenceCoordinator(
            store = store,
            executePersist = { rec, prof ->
                val actual = repo.recordDurableBattleReward(rec, prof)
                if (simulateAckDrop) {
                    simulateAckDrop = false
                    // Backend committed, but transport timed out before ack reached client!
                    BattleRewardPersistenceOutcome.RetryRequired(rec.battleInstanceId, "DEADLINE_EXCEEDED after commit")
                } else {
                    actual
                }
            },
            onFirstTimeRecordedSideEffects = { _, _, _ -> sideEffects.incrementAndGet() },
        )

        val rec = missionRecord("battle_ack_dropped_1", coins = 600, crystals = 50, missionId = null, stars = 0)
        val firstOutcome = coordinator.submitAndPersist(rec, initial)
        assertTrue(firstOutcome is BattleRewardPersistenceOutcome.QueuedForRetry)
        assertTrue(store.hasPending("battle_ack_dropped_1"))

        // Backend ALREADY applied the reward
        val committedProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(initial.powerCoins + 600L, committedProfile.powerCoins)
        assertEquals(initial.morphinCrystals + 50L, committedProfile.morphinCrystals)

        // Client retries -> backend sees battleInstanceId in ledger -> AlreadyRecorded -> pending queue cleared with ZERO double grant
        val retryOutcomes = coordinator.drainPending(committedProfile)
        assertEquals(1, retryOutcomes.size)
        assertTrue(retryOutcomes.first() is BattleRewardPersistenceOutcome.AlreadyRecorded)
        assertFalse(store.hasPending("battle_ack_dropped_1"))

        val finalProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(initial.powerCoins + 600L, finalProfile.powerCoins)
        assertEquals(initial.morphinCrystals + 50L, finalProfile.morphinCrystals)
    }

    // -------------------------------------------------------------------------
    // 7. Process interruption with a pending reward (real SharedPreferences survives restart)
    // -------------------------------------------------------------------------
    @Test
    fun processInterruptionWithPendingRewardRecoversOnRestartViaSharedPreferences() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val scopeKey = "offline_restart_test_${System.nanoTime()}"
        val storageRun1 = SharedPreferencesPendingBattleRewardStorage(context)
        val storeRun1 = PendingBattleRewardStore(storageRun1, scopeKey)

        // Process 1 durably enqueues the reward, then crashes before repository commit!
        val rec = missionRecord("battle_crash_recovery_1", coins = 777, crystals = 33, missionId = null, stars = 0)
        assertTrue(storeRun1.enqueue(rec))
        assertEquals(1, storeRun1.pendingCount.value)

        // Simulate full process restart: brand new SharedPreferencesPendingBattleRewardStorage + Store + Coordinator + Repo
        val repoRun2 = OfflineGameRepository(InMemoryOfflineStorage())
        repoRun2.ensurePlayerInitialized()
        val startProfile = repoRun2.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        val storageRun2 = SharedPreferencesPendingBattleRewardStorage(context)
        val storeRun2 = PendingBattleRewardStore(storageRun2, scopeKey)
        val coordinatorRun2 = BattleRewardPersistenceCoordinator(
            store = storeRun2,
            executePersist = { r, p -> repoRun2.recordDurableBattleReward(r, p) },
        )

        val recovered = coordinatorRun2.drainPending(startProfile)
        assertEquals(1, recovered.size)
        assertTrue(recovered.first() is BattleRewardPersistenceOutcome.Recorded)

        val afterRecovery = repoRun2.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(startProfile.powerCoins + 777L, afterRecovery.powerCoins)
        assertEquals(startProfile.morphinCrystals + 33L, afterRecovery.morphinCrystals)
        assertEquals(0, storeRun2.listPending().size)

        // Third restart confirms pending queue stays empty and no replay occurs
        val storeRun3 = PendingBattleRewardStore(SharedPreferencesPendingBattleRewardStorage(context), scopeKey)
        assertTrue(storeRun3.listPending().isEmpty())
    }

    // -------------------------------------------------------------------------
    // 8 & 9. Offline reward persistence across reload + replaying an offline pending reward
    // -------------------------------------------------------------------------
    @Test
    fun offlineRewardPersistsAcrossReloadAndReplayDoesNotDoubleGrant() = runBlocking {
        val backingStorage = InMemoryOfflineStorage()
        val repo1 = OfflineGameRepository(backingStorage)
        repo1.ensurePlayerInitialized()
        val initial = repo1.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        val rec = missionRecord("battle_offline_persist_1", coins = 320, crystals = 18, missionId = null, stars = 0)
        val first = repo1.recordDurableBattleReward(rec, initial)
        assertTrue(first is BattleRewardPersistenceOutcome.Recorded)

        // Reload brand-new OfflineGameRepository from the same persisted OfflineStorage
        val repo2 = OfflineGameRepository(backingStorage)
        repo2.ensurePlayerInitialized()
        val reloaded = repo2.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(initial.powerCoins + 320L, reloaded.powerCoins)
        assertEquals(initial.morphinCrystals + 18L, reloaded.morphinCrystals)
        assertTrue(SecureRewardClaimEngine.isBattleRewardRecorded(reloaded, "battle_offline_persist_1"))

        // Replay the same offline pending reward on the reloaded repo -> AlreadyRecorded, zero double grant
        val replay = repo2.recordDurableBattleReward(rec, initial)
        assertTrue(replay is BattleRewardPersistenceOutcome.AlreadyRecorded)
        val afterReplay = repo2.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(reloaded.powerCoins, afterReplay.powerCoins)
        assertEquals(reloaded.morphinCrystals, afterReplay.morphinCrystals)
    }

    // -------------------------------------------------------------------------
    // 10. Preventing duplicate offline-to-cloud application
    // -------------------------------------------------------------------------
    @Test
    fun cloudTransactionRejectsDuplicateWhenBattleIdAlreadyRecordedInLedger() {
        val battleId = "battle_offline_synced_to_cloud_42"
        val claimId = SecureRewardClaimEngine.battleRewardClaimId(battleId)
        val cloudLiveProfile = PlayerProfile(
            userId = "cloud_player_9",
            powerCoins = 2500L,
            morphinCrystals = 400L,
            claimedRewardLedger = listOf(claimId),
        )
        val req = PvEBattleRewardTransactionEngine.MissionRewardRequest(
            coinsDelta = 500,
            crystalsDelta = 50,
            keysDelta = 1,
            passXpDelta = 100,
            alloysDelta = 0,
            coresDelta = 0,
            playerXpDelta = 60,
            shardTargetId = null,
            shardAmount = 0,
            isZordShard = false,
            isMissionVictory = true,
            isBattleVictory = true,
            missionId = null,
            starsEarned = 3,
            gemColor = null,
            gemTier = null,
            gemAmount = 0,
            bonusLowerTierGemAmount = 0,
            storyDifficulty = StoryDifficulty.NORMAL,
            gridCredsDelta = 0,
            materialXDelta = 0,
            materialYDelta = 0,
            materialZDelta = 0,
            performanceScore = 0,
            protectedAllyHpPct = null,
            usedModeChange = false,
            secondaryShardTargetId = null,
            secondaryShardAmount = 0,
            secondaryIsZordShard = false,
            battleInstanceId = battleId,
        )

        val plan = PvEBattleRewardTransactionEngine.computeMissionBattleReward(
            uid = "cloud_player_9",
            liveProfile = cloudLiveProfile,
            existingRangers = emptyMap(),
            existingZords = emptyMap(),
            req = req,
        )
        assertTrue(plan is PvEBattleRewardTransactionEngine.TransactionalRewardPlan.AlreadyRecorded)
    }

    // -------------------------------------------------------------------------
    // 11. Stale caller-supplied PlayerProfile values never overwrite newer live progression
    // -------------------------------------------------------------------------
    @Test
    fun staleCallerProfileCannotOverwriteNewerLiveProgressionInCloudOrOffline() = runBlocking {
        // Part A: Cloud transactional engine reads liveProfile, ignores stale snapshot
        val liveCloud = PlayerProfile(
            userId = "u_stale_check",
            powerCoins = 9_000L,
            morphinCrystals = 750L,
            passXp = 1_200L,
            missionStars = mapOf("ch1_m1" to 3L, "ch1_m2" to 2L),
            unlockedCosmeticIds = listOf("cosmetic_newer_from_other_device"),
        )
        val plan = PvEBattleRewardTransactionEngine.computeMissionBattleReward(
            uid = "u_stale_check",
            liveProfile = liveCloud,
            existingRangers = emptyMap(),
            existingZords = emptyMap(),
            req = PvEBattleRewardTransactionEngine.MissionRewardRequest(
                coinsDelta = 100,
                crystalsDelta = 10,
                keysDelta = 0,
                passXpDelta = 50,
                alloysDelta = 0,
                coresDelta = 0,
                playerXpDelta = 20,
                shardTargetId = null,
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = true,
                isBattleVictory = true,
                missionId = "ch1_m1",
                starsEarned = 1, // lower than live 3 stars -> must never downgrade!
                gemColor = null,
                gemTier = null,
                gemAmount = 0,
                bonusLowerTierGemAmount = 0,
                storyDifficulty = StoryDifficulty.NORMAL,
                gridCredsDelta = 0,
                materialXDelta = 0,
                materialYDelta = 0,
                materialZDelta = 0,
                performanceScore = 0,
                protectedAllyHpPct = null,
                usedModeChange = false,
                secondaryShardTargetId = null,
                secondaryShardAmount = 0,
                secondaryIsZordShard = false,
                battleInstanceId = "battle_stale_cloud_1",
            ),
        )
        assertTrue(plan is PvEBattleRewardTransactionEngine.TransactionalRewardPlan.Apply)
        val updatedCloud = (plan as PvEBattleRewardTransactionEngine.TransactionalRewardPlan.Apply).nextProfile
        assertEquals(9_100L, updatedCloud.powerCoins)
        assertEquals(760L, updatedCloud.morphinCrystals)
        assertEquals(1_250L, updatedCloud.passXp)
        assertEquals(3L, updatedCloud.missionStars["ch1_m1"])
        assertEquals(2L, updatedCloud.missionStars["ch1_m2"])
        assertEquals(listOf("cosmetic_newer_from_other_device"), updatedCloud.unlockedCosmeticIds)

        // Part B: OfflineGameRepository ignores stale caller profile parameter and mutates authoritative snapshot
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized()
        val staleCallerSnapshot = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Advance authoritative state by +1000 coins via another battle
        repo.recordDurableBattleReward(
            missionRecord("battle_newer_progress", coins = 1000, crystals = 0, missionId = null, stars = 0),
            staleCallerSnapshot,
        )
        // Submit next battle passing the OLD staleCallerSnapshot
        repo.recordDurableBattleReward(
            missionRecord("battle_with_stale_arg", coins = 250, crystals = 0, missionId = null, stars = 0),
            staleCallerSnapshot,
        )
        val finalOffline = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(staleCallerSnapshot.powerCoins + 1250L, finalOffline.powerCoins)
    }

    // -------------------------------------------------------------------------
    // 12. Concurrent reward submissions for the SAME battle ID
    // -------------------------------------------------------------------------
    @Test
    fun concurrentSubmissionsForSameBattleIdApplyExactlyOnce() = runBlocking {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized()
        val initial = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val sideEffectRuns = AtomicInteger(0)

        val store = PendingBattleRewardStore(InMemoryPendingBattleRewardStorage(), "offline_conc_same")
        val coordinator = BattleRewardPersistenceCoordinator(
            store = store,
            executePersist = { rec, prof ->
                delay(15L) // widen race window
                repo.recordDurableBattleReward(rec, prof)
            },
            onFirstTimeRecordedSideEffects = { _, _, _ -> sideEffectRuns.incrementAndGet() },
        )

        val rec = missionRecord("battle_race_same_id", coins = 500, crystals = 25, missionId = null, stars = 0)
        val outcomes = (1..8).map {
            async { coordinator.submitAndPersist(rec, initial) }
        }.awaitAll()

        assertEquals(1, outcomes.count { it is BattleRewardPersistenceOutcome.Recorded })
        assertEquals(7, outcomes.count { it is BattleRewardPersistenceOutcome.AlreadyRecorded })
        assertEquals(1, sideEffectRuns.get())

        val finalProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(initial.powerCoins + 500L, finalProfile.powerCoins)
        assertEquals(initial.morphinCrystals + 25L, finalProfile.morphinCrystals)
    }

    // -------------------------------------------------------------------------
    // 13. Concurrent reward submissions for DIFFERENT battle IDs
    // -------------------------------------------------------------------------
    @Test
    fun concurrentSubmissionsForDifferentBattleIdsApplyAllWithoutLostUpdates() = runBlocking {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized()
        val initial = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        val store = PendingBattleRewardStore(InMemoryPendingBattleRewardStorage(), "offline_conc_diff")
        val coordinator = BattleRewardPersistenceCoordinator(
            store = store,
            executePersist = { rec, prof ->
                delay(10L)
                repo.recordDurableBattleReward(rec, prof)
            },
        )

        val outcomes = (1..6).map { idx ->
            async {
                coordinator.submitAndPersist(
                    missionRecord("battle_race_diff_$idx", coins = 100, crystals = 5, missionId = null, stars = 0),
                    initial,
                )
            }
        }.awaitAll()

        assertEquals(6, outcomes.count { it is BattleRewardPersistenceOutcome.Recorded })
        val finalProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(initial.powerCoins + 600L, finalProfile.powerCoins)
        assertEquals(initial.morphinCrystals + 30L, finalProfile.morphinCrystals)
        assertEquals(0, store.listPending().size)
    }

    // -------------------------------------------------------------------------
    // 14. Existing reward eligibility & balance calculations preserved
    // -------------------------------------------------------------------------
    @Test
    fun existingRewardEligibilityAndBalanceFormulasPreserved() = runBlocking {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized()
        val initial = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // A. 3-star first-time mastery bonus + Hard first-clear bonus on a Campaign mission
        val campaignMission = CampaignCatalog.chapters.first().missions.first()
        val expectedHardPreview = StoryDifficultyEngine.previewRewards(
            baseMission = campaignMission.toMissionDef(),
            difficulty = StoryDifficulty.HARD,
            alreadyClearedDifficulty = false,
        )
        val firstHardOut = repo.recordDurableBattleReward(
            missionRecord(
                battleInstanceId = "battle_balance_3star_hard_1",
                coins = 100,
                crystals = 10,
                missionId = campaignMission.id,
                stars = 3,
                difficulty = StoryDifficulty.HARD,
            ),
            initial,
        )
        assertTrue(firstHardOut is BattleRewardPersistenceOutcome.Recorded)
        val afterFirstHard = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val expectedCoins = initial.powerCoins + 100L +
            campaignMission.firstThreeStarCoins +
            expectedHardPreview.firstClearBonusCoins
        val expectedCrystals = initial.morphinCrystals + 10L +
            campaignMission.firstThreeStarCrystals +
            expectedHardPreview.firstClearBonusCrystals
        assertEquals(expectedCoins, afterFirstHard.powerCoins)
        assertEquals(expectedCrystals, afterFirstHard.morphinCrystals)

        // Repeat clear on a NEW battle ID does NOT re-grant 3-star mastery or Hard first-clear bonus
        val repeatHardOut = repo.recordDurableBattleReward(
            missionRecord(
                battleInstanceId = "battle_balance_3star_hard_2",
                coins = 100,
                crystals = 10,
                missionId = campaignMission.id,
                stars = 3,
                difficulty = StoryDifficulty.HARD,
            ),
            afterFirstHard,
        )
        assertTrue(repeatHardOut is BattleRewardPersistenceOutcome.Recorded)
        val afterRepeatHard = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(afterFirstHard.powerCoins + 100L, afterRepeatHard.powerCoins)
        assertEquals(afterFirstHard.morphinCrystals + 10L, afterRepeatHard.morphinCrystals)

        // B. Special Ops first-clear vs repeat-clear crystal formula preserved
        val op = SpecialOpsCatalog.allRotatingOperations.first()
        val weekKey = "2026-W51"
        val specFirst = PvEBattleRewardTransactionEngine.computeSpecialOpsResult(
            uid = "u_bal",
            liveProfile = PlayerProfile(userId = "u_bal"),
            existingShardRanger = OwnedRanger(rangerId = op.rewardShardTargetId),
            existingShardZord = null,
            operationId = op.id,
            difficulty = SpecialOpsDifficulty.VETERAN,
            weekKey = weekKey,
            victory = true,
            usedZordPhase = false,
            battleInstanceId = "spec_bal_1",
            masterDropRoll = 99,
        ) as PvEBattleRewardTransactionEngine.TransactionalRewardPlan.Apply
        val specSecond = PvEBattleRewardTransactionEngine.computeSpecialOpsResult(
            uid = "u_bal",
            liveProfile = specFirst.nextProfile,
            existingShardRanger = OwnedRanger(rangerId = op.rewardShardTargetId),
            existingShardZord = null,
            operationId = op.id,
            difficulty = SpecialOpsDifficulty.VETERAN,
            weekKey = weekKey,
            victory = true,
            usedZordPhase = false,
            battleInstanceId = "spec_bal_2",
            masterDropRoll = 99,
        ) as PvEBattleRewardTransactionEngine.TransactionalRewardPlan.Apply
        val firstDelta = specFirst.nextProfile.specOpsCrystals
        val secondDelta = specSecond.nextProfile.specOpsCrystals - specFirst.nextProfile.specOpsCrystals
        assertTrue(firstDelta > secondDelta)

        // C. Endless Arena direct API preserves Failure on duplicate runId (GlobalUpdateVerificationTest contract)
        val arenaReward = EndlessArenaCatalog.computeFinalRewards(
            runId = "endless_contract_1",
            kind = EndlessArenaKind.SOLO,
            wavesCleared = 4,
            earnedWeaponIds = emptyList(),
        )
        assertTrue(repo.recordEndlessArenaRunFinalization(afterRepeatHard, arenaReward).isSuccess)
        assertTrue(repo.recordEndlessArenaRunFinalization(afterRepeatHard, arenaReward).isFailure)

        // D. Daily farming limit still enforced
        val dailyFarmMissionId = MaterialFarmingCatalog.materialEvents
            .firstOrNull { MaterialFarmingCatalog.isDailyLimitedFarmingMission(it.id) && MaterialFarmingCatalog.findPostEventFarm(it.id) == null }
            ?.id
        if (dailyFarmMissionId != null) {
            val maxRuns = MaterialFarmingCatalog.maxDailyRunsFor(dailyFarmMissionId)
            var farmProfile = PlayerProfile(userId = "u_farm")
            repeat(maxRuns) { idx ->
                val p = PvEBattleRewardTransactionEngine.computeMissionBattleReward(
                    uid = "u_farm",
                    liveProfile = farmProfile,
                    existingRangers = emptyMap(),
                    existingZords = emptyMap(),
                    req = PvEBattleRewardTransactionEngine.MissionRewardRequest(
                        coinsDelta = 100, crystalsDelta = 0, keysDelta = 0, passXpDelta = 0,
                        alloysDelta = 0, coresDelta = 0, playerXpDelta = 0,
                        shardTargetId = null, shardAmount = 0, isZordShard = false,
                        isMissionVictory = false, isBattleVictory = true,
                        missionId = dailyFarmMissionId, starsEarned = 3,
                        gemColor = null, gemTier = null, gemAmount = 0, bonusLowerTierGemAmount = 0,
                        storyDifficulty = StoryDifficulty.NORMAL,
                        gridCredsDelta = 0, materialXDelta = 0, materialYDelta = 0, materialZDelta = 0,
                        performanceScore = 0, protectedAllyHpPct = null, usedModeChange = false,
                        secondaryShardTargetId = null, secondaryShardAmount = 0, secondaryIsZordShard = false,
                        battleInstanceId = "farm_run_$idx",
                    ),
                ) as PvEBattleRewardTransactionEngine.TransactionalRewardPlan.Apply
                farmProfile = p.nextProfile
            }
            val coinsAtCap = farmProfile.powerCoins
            val overCap = PvEBattleRewardTransactionEngine.computeMissionBattleReward(
                uid = "u_farm",
                liveProfile = farmProfile,
                existingRangers = emptyMap(),
                existingZords = emptyMap(),
                req = PvEBattleRewardTransactionEngine.MissionRewardRequest(
                    coinsDelta = 100, crystalsDelta = 0, keysDelta = 0, passXpDelta = 0,
                    alloysDelta = 0, coresDelta = 0, playerXpDelta = 0,
                    shardTargetId = null, shardAmount = 0, isZordShard = false,
                    isMissionVictory = false, isBattleVictory = true,
                    missionId = dailyFarmMissionId, starsEarned = 3,
                    gemColor = null, gemTier = null, gemAmount = 0, bonusLowerTierGemAmount = 0,
                    storyDifficulty = StoryDifficulty.NORMAL,
                    gridCredsDelta = 0, materialXDelta = 0, materialYDelta = 0, materialZDelta = 0,
                    performanceScore = 0, protectedAllyHpPct = null, usedModeChange = false,
                    secondaryShardTargetId = null, secondaryShardAmount = 0, secondaryIsZordShard = false,
                    battleInstanceId = "farm_run_over_cap",
                ),
            ) as PvEBattleRewardTransactionEngine.TransactionalRewardPlan.Apply
            assertEquals(coinsAtCap, overCap.nextProfile.powerCoins)
        }
    }

    // -------------------------------------------------------------------------
    // 15. Living Graphic Novel event identity compatibility
    // -------------------------------------------------------------------------
    @Test
    fun livingGraphicNovelUsesSameStableBattleInstanceIdWithoutDuplication() {
        val stableBattleId = "battle_lgn_compat_uuid_1234"
        val summary = BattleResultSummary(
            victory = true,
            mode = com.example.combat.BattleMode.MISSION,
            title = "Angel Grove Outskirts",
            subtitle = "Mission Accomplished",
            coinsEarned = 250,
            crystalsEarned = 20,
            starsEarned = 3,
            battleInstanceId = stableBattleId,
        )

        val director = LivingGraphicNovelDirector()
        val event1 = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = summary,
            battleInstanceId = summary.battleInstanceId,
            leadRangerId = "mmpr_red",
            canAdvanceTowerFloor = false,
            isAdvancingTowerFloor = false,
            towerAdvanceError = null,
            onAdvanceTowerFloor = null,
            onContinue = {},
        )
        assertTrue(director.enqueue(event1))
        assertTrue(director.hasActiveOrCompletedBattleResult(stableBattleId))

        // Attempting to enqueue a duplicate mission result for the same battleInstanceId is deduplicated
        val event2 = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = summary,
            battleInstanceId = stableBattleId,
            leadRangerId = "mmpr_red",
            canAdvanceTowerFloor = false,
            isAdvancingTowerFloor = false,
            towerAdvanceError = null,
            onAdvanceTowerFloor = null,
            onContinue = {},
        )
        assertFalse(director.enqueue(event2))
        assertEquals("pve_battle:$stableBattleId", SecureRewardClaimEngine.battleRewardClaimId(stableBattleId))
    }
}
