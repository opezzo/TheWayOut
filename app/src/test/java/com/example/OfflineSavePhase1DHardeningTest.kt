package com.example

import com.example.data.BattleRewardPersistenceCoordinator
import com.example.data.BattleRewardPersistenceOutcome
import com.example.data.InMemoryOfflineStorage
import com.example.data.InMemoryPendingBattleRewardStorage
import com.example.data.OfflineBattleRewardDomainRejectedException
import com.example.data.OfflineGameRepository
import com.example.data.OfflineSaveCorruptionException
import com.example.data.OfflineSaveEnvelope
import com.example.data.OfflineSaveIntegrity
import com.example.data.OfflineSaveKeys
import com.example.data.OfflineSaveQuarantineHistory
import com.example.data.OfflineSaveRecoveryState
import com.example.data.OfflineSaveSlot
import com.example.data.OfflineSaveUnsupportedVersionException
import com.example.data.OfflineSaveWriteException
import com.example.data.PendingBattleRewardPayload
import com.example.data.PendingBattleRewardRecord
import com.example.data.PendingBattleRewardStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/**
 * Phase 1D Hardening Regression Suite covering Priorities 2, 3, 4, and 5:
 * - Test 1: Step 3 metadata commit failure after verified Step 1+2 slot write.
 * - Test 2: Process restart between verified Step 1+2 slot write and Step 3 metadata update.
 * - Test 3: Legacy cleanup failure after verified legacy migration.
 * - Test 8: Non-destructive startup catalog/weekly reconciliation write failure + safe retry.
 * - Test 9: Quarantine write failure surfacing + protection against reusing unquarantined corrupt slot.
 * - Test 10: Existing quarantine record preservation + bounded deduplicated quarantine history.
 * - Test 11: Explicit Phase 1B exception classification (RetryRequired vs Rejected) + end-to-end queue preservation.
 * - Test 12: Real Dispatchers.IO concurrent ensurePlayerInitialized() + mutateSnapshot() stress test.
 */
class OfflineSavePhase1DHardeningTest {

    private val uid = OfflineGameRepository.OFFLINE_USER_ID
    private val json = Json { ignoreUnknownKeys = true }

    private class Phase1DFaultyStorage : InMemoryOfflineStorage() {
        var failKeyWritesMatching: ((String) -> Boolean)? = null
        var failBatchWritesMatching: ((Map<String, String?>) -> Boolean)? = null
        var failRemovalsMatching: ((String) -> Boolean)? = null
        var throwOnKeyWriteMatching: ((String) -> Throwable?)? = null

        override fun writeKeySync(key: String, value: String): Boolean {
            throwOnKeyWriteMatching?.invoke(key)?.let { throw it }
            if (failKeyWritesMatching?.invoke(key) == true) return false
            return super.writeKeySync(key, value)
        }

        override fun writeBatchSync(updates: Map<String, String?>): Boolean {
            if (failBatchWritesMatching?.invoke(updates) == true) return false
            return super.writeBatchSync(updates)
        }

        override fun removeKeySync(key: String): Boolean {
            if (failRemovalsMatching?.invoke(key) == true) return false
            return super.removeKeySync(key)
        }
    }

    private suspend fun grantCoins(
        repo: OfflineGameRepository,
        coins: Int,
        battleId: String,
    ) = repo.recordBattleRewards(
        profile = repo.observeProfile(uid).first()!!,
        coinsDelta = coins,
        crystalsDelta = 0,
        keysDelta = 0,
        passXpDelta = 0,
        alloysDelta = 0,
        coresDelta = 0,
        playerXpDelta = 0,
        shardTargetId = null,
        shardAmount = 0,
        isZordShard = false,
        isMissionVictory = false,
        isBattleVictory = true,
        battleInstanceId = battleId,
    )

    // Test 1: Step 3 metadata commit failure after verified Step 1+2 slot write does NOT split-brain or fail the write.
    @Test
    fun test01_step3MetadataCommitFailureStillSucceedsAndHealsOnReload() = runTest {
        val storage = Phase1DFaultyStorage()
        val repo1 = OfflineGameRepository(storage)
        assertTrue(repo1.ensurePlayerInitialized().isSuccess)
        val initialCoins = repo1.observeProfile(uid).first()!!.powerCoins

        // Fail ONLY the Step 3 metadata batch update (KEY_ACTIVE_SLOT / KEY_LAST_GENERATION).
        storage.failBatchWritesMatching = { updates ->
            updates.containsKey(OfflineSaveKeys.KEY_ACTIVE_SLOT)
        }

        val writeResult = grantCoins(repo1, coins = 500, battleId = "meta_fail_1")
        assertTrue(
            "Verified Step 1+2 slot write must succeed even if Step 3 metadata fails: ${writeResult.exceptionOrNull()}",
            writeResult.isSuccess,
        )
        assertEquals(initialCoins + 500, repo1.observeProfile(uid).first()!!.powerCoins)

        val recoveryState = repo1.currentSaveRecoveryState()
        assertTrue(recoveryState is OfflineSaveRecoveryState.LoadedValidCurrent)
        val loaded = recoveryState as OfflineSaveRecoveryState.LoadedValidCurrent
        assertEquals(OfflineSaveSlot.B, loaded.slot)
        assertEquals(2L, loaded.generation)
        assertTrue("metadataUpdateFailed should be flagged", loaded.metadataUpdateFailed)

        // Metadata pointer is still stale ("A" / "1"), while Slot B holds verified generation 2.
        assertEquals("A", storage.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT))
        assertEquals("1", storage.readKey(OfflineSaveKeys.KEY_LAST_GENERATION))

        // Restore metadata writes and reload in a fresh repository instance.
        storage.failBatchWritesMatching = null
        val repo2 = OfflineGameRepository(storage)
        assertTrue(repo2.ensurePlayerInitialized().isSuccess)
        assertEquals(initialCoins + 500, repo2.observeProfile(uid).first()!!.powerCoins)
        assertEquals("B", storage.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT))
        assertEquals("2", storage.readKey(OfflineSaveKeys.KEY_LAST_GENERATION))
    }

    // Test 2: Process restart immediately after Step 1+2 slot write before Step 3 metadata update.
    @Test
    fun test02_processRestartBetweenStep2AndStep3LoadsCommittedSlotAndHealsPointers() = runTest {
        val storage = Phase1DFaultyStorage()
        val repo1 = OfflineGameRepository(storage)
        assertTrue(repo1.ensurePlayerInitialized().isSuccess)
        val initialCoins = repo1.observeProfile(uid).first()!!.powerCoins

        // Write gen 2 to Slot B normally.
        assertTrue(grantCoins(repo1, coins = 350, battleId = "restart_gen2").isSuccess)
        // Simulate process death before Step 3 metadata update by reverting metadata pointers to gen 1 / Slot A.
        storage.writeBatchSync(
            mapOf(
                OfflineSaveKeys.KEY_ACTIVE_SLOT to "A",
                OfflineSaveKeys.KEY_LAST_GENERATION to "1",
            ),
        )

        val restartedRepo = OfflineGameRepository(storage)
        assertTrue(restartedRepo.ensurePlayerInitialized().isSuccess)
        assertEquals(
            "Restarted process must treat verified Slot B (gen 2) as authoritative",
            initialCoins + 350,
            restartedRepo.observeProfile(uid).first()!!.powerCoins,
        )
        assertEquals("B", storage.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT))
        assertEquals("2", storage.readKey(OfflineSaveKeys.KEY_LAST_GENERATION))

        // Next write must target Slot A with generation 3 (never overwrite Slot B gen 2).
        assertTrue(grantCoins(restartedRepo, coins = 150, battleId = "restart_gen3").isSuccess)
        val envA = OfflineSaveIntegrity.decodeEnvelopeOrNull(storage.readKey(OfflineSaveKeys.KEY_SLOT_A)!!)!!
        val envB = OfflineSaveIntegrity.decodeEnvelopeOrNull(storage.readKey(OfflineSaveKeys.KEY_SLOT_B)!!)!!
        assertEquals(3L, envA.generation)
        assertEquals(2L, envB.generation)
    }

    // Test 3: Legacy cleanup failure after verified migration succeeds and cleans up stale legacy key on reload.
    @Test
    fun test03_legacyCleanupFailureAfterVerifiedMigrationSucceedsAndHealsOnReload() = runTest {
        val seedStorage = InMemoryOfflineStorage()
        val seedRepo = OfflineGameRepository(seedStorage)
        assertTrue(seedRepo.ensurePlayerInitialized().isSuccess)
        assertTrue(grantCoins(seedRepo, coins = 900, battleId = "legacy_seed").isSuccess)
        val expectedCoins = seedRepo.observeProfile(uid).first()!!.powerCoins
        val legacyPayloadJson = OfflineSaveIntegrity.decodeEnvelopeOrNull(
            seedStorage.readKey(OfflineSaveKeys.KEY_SLOT_B)!!,
        )!!.payloadJson

        val storage = Phase1DFaultyStorage()
        storage.writeKeySync(OfflineSaveKeys.KEY_SAVE_JSON, legacyPayloadJson)
        storage.failRemovalsMatching = { key -> key == OfflineSaveKeys.KEY_SAVE_JSON }

        val migratedRepo = OfflineGameRepository(storage)
        assertTrue(
            "Migration must succeed once dual-slot payload is verified even if legacy cleanup fails",
            migratedRepo.ensurePlayerInitialized().isSuccess,
        )
        assertEquals(expectedCoins, migratedRepo.observeProfile(uid).first()!!.powerCoins)
        val recovery = migratedRepo.currentSaveRecoveryState()
        assertTrue(recovery is OfflineSaveRecoveryState.LoadedValidCurrent)
        val loaded = recovery as OfflineSaveRecoveryState.LoadedValidCurrent
        assertTrue(loaded.migratedFromLegacy)
        assertTrue(loaded.legacyCleanupFailed)
        assertNotNull("Stale legacy key remained when removal failed", storage.readKey(OfflineSaveKeys.KEY_SAVE_JSON))

        // On next launch with removals working, reload loads verified Slot A and cleans up stale KEY_SAVE_JSON.
        storage.failRemovalsMatching = null
        val reloadedRepo = OfflineGameRepository(storage)
        assertTrue(reloadedRepo.ensurePlayerInitialized().isSuccess)
        assertEquals(expectedCoins, reloadedRepo.observeProfile(uid).first()!!.powerCoins)
        assertNull("Stale legacy key must be cleaned up on reload", storage.readKey(OfflineSaveKeys.KEY_SAVE_JSON))
    }

    // Test 8: Startup catalog/weekly reconciliation write failure is non-destructive and safely retried later.
    @Test
    fun test08_startupReconciliationWriteFailureIsNonDestructiveAndRetriesSafely() = runTest {
        // 1. Seed a valid save with an outdated gridDungeonWeekKey so reconcileCatalogAdditions() will trigger.
        val seedStorage = InMemoryOfflineStorage()
        val seedRepo = OfflineGameRepository(seedStorage)
        assertTrue(seedRepo.ensurePlayerInitialized().isSuccess)
        assertTrue(grantCoins(seedRepo, coins = 777, battleId = "reconcile_seed").isSuccess)
        val expectedCoins = seedRepo.observeProfile(uid).first()!!.powerCoins
        val slotBEnv = OfflineSaveIntegrity.decodeEnvelopeOrNull(
            seedStorage.readKey(OfflineSaveKeys.KEY_SLOT_B)!!,
        )!!
        val outdatedPayload = slotBEnv.payloadJson.replace(
            Regex("\"gridDungeonWeekKey\"\\s*:\\s*\"[^\"]+\""),
            "\"gridDungeonWeekKey\":\"1999-W01\"",
        )
        assertTrue(outdatedPayload.contains("\"gridDungeonWeekKey\":\"1999-W01\""))

        val outdatedEnvelope = OfflineSaveIntegrity.encodeEnvelope(
            OfflineSaveEnvelope(
                generation = 5L,
                slot = OfflineSaveSlot.A.id,
                savedAtEpochMs = 1_700_000_000_000L,
                payloadSha256 = OfflineSaveIntegrity.sha256Hex(outdatedPayload),
                payloadJson = outdatedPayload,
            ),
        )

        val storage = Phase1DFaultyStorage()
        storage.writeKeySync(OfflineSaveKeys.KEY_SLOT_A, outdatedEnvelope)
        storage.writeBatchSync(
            mapOf(
                OfflineSaveKeys.KEY_ACTIVE_SLOT to "A",
                OfflineSaveKeys.KEY_LAST_GENERATION to "5",
            ),
        )

        // 2. Fail the reconciliation write to Slot B during startup.
        storage.failKeyWritesMatching = { key -> key == OfflineSaveKeys.KEY_SLOT_B }

        val repo = OfflineGameRepository(storage)
        val initResult = repo.ensurePlayerInitialized()
        assertTrue(
            "Startup must still succeed with valid original snapshot when optional reconciliation write fails",
            initResult.isSuccess,
        )
        val loadedProfile = repo.observeProfile(uid).first()!!
        assertEquals(expectedCoins, loadedProfile.powerCoins)
        assertEquals(
            "Must NOT falsely treat unpersisted reconciliation changes as durable",
            "1999-W01",
            loadedProfile.gridDungeonWeekKey,
        )
        assertTrue("Pending reconciliation retry flag must be set", repo.hasPendingReconciliationRetry())
        val state = repo.currentSaveRecoveryState() as OfflineSaveRecoveryState.LoadedValidCurrent
        assertNotNull("Reconciliation warning must be exposed", state.reconciliationWarning)

        // 3. Once storage becomes writable again, retryPendingReconciliation() persists the update cleanly.
        storage.failKeyWritesMatching = null
        val retryResult = repo.retryPendingReconciliation()
        assertTrue("Reconciliation retry should succeed: ${retryResult.exceptionOrNull()}", retryResult.isSuccess)
        assertFalse(repo.hasPendingReconciliationRetry())
        val updatedProfile = repo.observeProfile(uid).first()!!
        assertEquals(expectedCoins, updatedProfile.powerCoins)
        assertFalse("Week key should now be reconciled to current week", updatedProfile.gridDungeonWeekKey == "1999-W01")
        val updatedState = repo.currentSaveRecoveryState() as OfflineSaveRecoveryState.LoadedValidCurrent
        assertNull("Reconciliation warning should clear once persisted", updatedState.reconciliationWarning)
    }

    // Test 9: Quarantine write failure is surfaced AND prevents subsequent writes from overwriting the unquarantined corrupt slot.
    @Test
    fun test09_quarantineWriteFailureSurfacedAndProtectsUnquarantinedCorruptSlotUntilArchived() = runTest {
        val storage = Phase1DFaultyStorage()
        val repo1 = OfflineGameRepository(storage)
        assertTrue(repo1.ensurePlayerInitialized().isSuccess)
        assertTrue(grantCoins(repo1, coins = 250, battleId = "q_seed").isSuccess)

        // Corrupt newest slot (Slot B), leaving Slot A (gen 1) as valid backup.
        val damagedSlotB = "{corrupted_unquarantined_slot_b_payload"
        storage.writeKeySync(OfflineSaveKeys.KEY_SLOT_B, damagedSlotB)

        // Fail quarantine batch writes on startup.
        storage.failBatchWritesMatching = { updates ->
            updates.containsKey(OfflineSaveKeys.KEY_QUARANTINE_SLOT_B)
        }

        val repo2 = OfflineGameRepository(storage)
        assertTrue(repo2.ensurePlayerInitialized().isSuccess)
        val recovery = repo2.currentSaveRecoveryState()
        assertTrue(recovery is OfflineSaveRecoveryState.RecoveredFromBackup)
        val backupState = recovery as OfflineSaveRecoveryState.RecoveredFromBackup
        assertTrue("quarantineFailed must be surfaced", backupState.quarantineFailed)
        assertNotNull(backupState.quarantineFailureReason)
        assertNull("Quarantine key was not written during failure", storage.readKey(OfflineSaveKeys.KEY_QUARANTINE_SLOT_B))

        // Attempting a new mutation that would reuse Slot B MUST refuse while Slot B remains unquarantined!
        val blockedWrite = grantCoins(repo2, coins = 100, battleId = "blocked_until_quarantined")
        assertTrue("Write reusing unquarantined corrupt slot must fail closed", blockedWrite.isFailure)
        assertTrue(blockedWrite.exceptionOrNull() is OfflineSaveWriteException)
        assertEquals(
            "Corrupt Slot B payload must remain untouched until quarantine succeeds",
            damagedSlotB,
            storage.readKey(OfflineSaveKeys.KEY_SLOT_B),
        )

        // Once quarantine writes succeed, the next mutation archives damagedSlotB first and then writes cleanly.
        storage.failBatchWritesMatching = null
        val allowedWrite = grantCoins(repo2, coins = 100, battleId = "allowed_after_quarantine")
        assertTrue("Write must succeed once quarantine succeeds: ${allowedWrite.exceptionOrNull()}", allowedWrite.isSuccess)
        assertEquals(
            "Damaged Slot B payload must now be preserved in quarantine",
            damagedSlotB,
            storage.readKey(OfflineSaveKeys.KEY_QUARANTINE_SLOT_B),
        )
        assertNotNull(OfflineSaveIntegrity.decodeEnvelopeOrNull(storage.readKey(OfflineSaveKeys.KEY_SLOT_B)!!))
    }

    // Test 10: Existing primary quarantine record is preserved across repeated distinct corruptions with bounded deduplicated history.
    @Test
    fun test10_existingQuarantineRecordPreservedAndHistoryDeduplicatedAndBounded() = runTest {
        val storage = Phase1DFaultyStorage()
        val seedRepo = OfflineGameRepository(storage)
        assertTrue(seedRepo.ensurePlayerInitialized().isSuccess)
        assertTrue(grantCoins(seedRepo, coins = 100, battleId = "qh_gen2").isSuccess)

        // First distinct corruption of Slot A (older slot) -> becomes primary KEY_QUARANTINE_SLOT_A.
        val firstCorrupt = "{corrupt_slot_a_primary_v1"
        storage.writeKeySync(OfflineSaveKeys.KEY_SLOT_A, firstCorrupt)
        assertTrue(OfflineGameRepository(storage).ensurePlayerInitialized().isSuccess)
        assertEquals(firstCorrupt, storage.readKey(OfflineSaveKeys.KEY_QUARANTINE_SLOT_A))

        // Repeat identical payload -> must be deduplicated (no history entry added).
        storage.writeKeySync(OfflineSaveKeys.KEY_SLOT_A, firstCorrupt)
        assertTrue(OfflineGameRepository(storage).ensurePlayerInitialized().isSuccess)
        assertNull("Duplicate primary payload must not bloat quarantine history", storage.readKey(OfflineSaveKeys.KEY_QUARANTINE_HISTORY))

        // Corrupt Slot A with 6 distinct subsequent payloads -> primary stays firstCorrupt, history bounded at 4.
        for (i in 1..6) {
            storage.writeKeySync(OfflineSaveKeys.KEY_SLOT_A, "{corrupt_slot_a_distinct_$i")
            assertTrue(OfflineGameRepository(storage).ensurePlayerInitialized().isSuccess)
        }

        assertEquals(
            "Primary quarantine record must NEVER be overwritten",
            firstCorrupt,
            storage.readKey(OfflineSaveKeys.KEY_QUARANTINE_SLOT_A),
        )
        val historyJson = storage.readKey(OfflineSaveKeys.KEY_QUARANTINE_HISTORY)
        assertNotNull(historyJson)
        val history = json.decodeFromString<OfflineSaveQuarantineHistory>(historyJson!!)
        assertEquals(
            "Quarantine history must stay bounded at MAX_QUARANTINE_HISTORY_ENTRIES",
            OfflineSaveKeys.MAX_QUARANTINE_HISTORY_ENTRIES,
            history.entries.size,
        )
        assertEquals(
            listOf(
                "{corrupt_slot_a_distinct_3",
                "{corrupt_slot_a_distinct_4",
                "{corrupt_slot_a_distinct_5",
                "{corrupt_slot_a_distinct_6",
            ),
            history.entries.map { it.rawPayload },
        )
    }

    // Test 11: Explicit Phase 1B error classification maps storage/unknown exceptions to RetryRequired and domain rejections to Rejected.
    @Test
    fun test11_explicitPhase1BExceptionClassificationNeverDropsPendingRewardsOnStorageErrors() = runTest {
        val bid = "battle_classify_1"

        // Even if a storage/corruption/unexpected exception message contains "unknown" or "unlock",
        // explicit type classification MUST treat it as RetryRequired!
        val writeErr = OfflineSaveWriteException(
            recoveryState = OfflineSaveRecoveryState.WriteFailed(
                targetSlot = OfflineSaveSlot.B,
                attemptedGeneration = 2L,
                reason = "unknown unlock disk full error",
                lastKnownGoodSlot = OfflineSaveSlot.A,
                lastKnownGoodGeneration = 1L,
            ),
            message = "unknown unlock disk full error",
        )
        val corruptErr = OfflineSaveCorruptionException(
            recoveryState = OfflineSaveRecoveryState.CorruptedAllSlots(
                reason = "unknown unlock checksum failure",
                quarantinedKeys = emptySet(),
            ),
            message = "unknown unlock checksum failure",
        )
        val versionErr = OfflineSaveUnsupportedVersionException(
            recoveryState = OfflineSaveRecoveryState.UnsupportedVersion(
                foundVersion = 99,
                maxSupportedVersion = 2,
                affectedSlots = setOf(OfflineSaveSlot.A),
            ),
            message = "unknown unlock future version",
        )
        val ioErr = IOException("unknown unlock i/o timeout")
        val unexpectedErr = RuntimeException("unknown unlock transient glitch")

        assertTrue(
            OfflineGameRepository.classifyOfflineFailureToOutcome(bid, writeErr)
                is BattleRewardPersistenceOutcome.RetryRequired,
        )
        assertTrue(
            OfflineGameRepository.classifyOfflineFailureToOutcome(bid, corruptErr)
                is BattleRewardPersistenceOutcome.RetryRequired,
        )
        assertTrue(
            OfflineGameRepository.classifyOfflineFailureToOutcome(bid, versionErr)
                is BattleRewardPersistenceOutcome.RetryRequired,
        )
        assertTrue(
            OfflineGameRepository.classifyOfflineFailureToOutcome(bid, ioErr)
                is BattleRewardPersistenceOutcome.RetryRequired,
        )
        assertTrue(
            OfflineGameRepository.classifyOfflineFailureToOutcome(bid, unexpectedErr)
                is BattleRewardPersistenceOutcome.RetryRequired,
        )

        // Explicit domain rejections map to Rejected.
        assertTrue(
            OfflineGameRepository.classifyOfflineFailureToOutcome(
                bid,
                OfflineBattleRewardDomainRejectedException("Invalid mission stage"),
            ) is BattleRewardPersistenceOutcome.Rejected,
        )
        assertTrue(
            OfflineGameRepository.classifyOfflineFailureToOutcome(
                bid,
                IllegalArgumentException("Negative reward delta"),
            ) is BattleRewardPersistenceOutcome.Rejected,
        )

        // End-to-end check with BattleRewardPersistenceCoordinator: storage write failure preserves pending reward!
        val storage = Phase1DFaultyStorage()
        val repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val profile = repo.observeProfile(uid).first()!!

        val pendingStore = PendingBattleRewardStore(
            storage = InMemoryPendingBattleRewardStorage(),
            scopeKey = PendingBattleRewardStore.scopeKeyFor(uid, isOfflineMode = true),
        )
        val coordinator = BattleRewardPersistenceCoordinator(
            store = pendingStore,
            executePersist = { record, fallback ->
                repo.recordDurableBattleReward(record, fallback)
            },
        )

        storage.throwOnKeyWriteMatching = {
            IOException("unknown unlock simulated storage failure")
        }
        val record = PendingBattleRewardRecord(
            battleInstanceId = "e2e_retry_preserved_1",
            userId = uid,
            isOfflineScope = true,
            createdAtMs = 1_700_000_000_000L,
            payload = PendingBattleRewardPayload.MissionReward(
                coinsDelta = 420,
                crystalsDelta = 15,
                keysDelta = 0,
                passXpDelta = 50,
                alloysDelta = 0,
                coresDelta = 0,
                playerXpDelta = 100,
                shardTargetId = null,
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = false,
                isBattleVictory = true,
            ),
        )

        val failedOutcome = coordinator.submitAndPersist(record, profile)
        assertTrue(
            "Storage exception with 'unknown unlock' wording must return QueuedForRetry, got $failedOutcome",
            failedOutcome is BattleRewardPersistenceOutcome.QueuedForRetry,
        )
        assertEquals(
            "Pending reward MUST remain durably queued for retry",
            1,
            pendingStore.pendingCount.value,
        )

        // Once storage recovers, draining pending rewards records it cleanly and clears the queue.
        storage.throwOnKeyWriteMatching = null
        val drainOutcomes = coordinator.drainPending(profile)
        assertEquals(1, drainOutcomes.size)
        assertTrue(drainOutcomes.first() is BattleRewardPersistenceOutcome.Recorded)
        assertEquals(0, pendingStore.pendingCount.value)
        assertEquals(profile.powerCoins + 420, repo.observeProfile(uid).first()!!.powerCoins)
    }

    // Test 12: Concurrent ensurePlayerInitialized() and mutateSnapshot() on real Dispatchers.IO.
    @Test
    fun test12_concurrentInitAndMutationsOnRealDispatchersIoSerializeCleanly() = runBlocking {
        val storage = InMemoryOfflineStorage()
        val repo = OfflineGameRepository(storage = storage, ioDispatcher = Dispatchers.IO)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val initialCoins = repo.observeProfile(uid).first()!!.powerCoins

        val workers = (1..12).map { index ->
            async(Dispatchers.Default) {
                if (index % 3 == 0) {
                    assertTrue(repo.ensurePlayerInitialized().isSuccess)
                }
                val result = repo.recordBattleRewards(
                    profile = repo.observeProfile(uid).first()!!,
                    coinsDelta = 10,
                    crystalsDelta = 0,
                    keysDelta = 0,
                    passXpDelta = 0,
                    alloysDelta = 0,
                    coresDelta = 0,
                    playerXpDelta = 0,
                    shardTargetId = null,
                    shardAmount = 0,
                    isZordShard = false,
                    isMissionVictory = false,
                    isBattleVictory = true,
                    battleInstanceId = "io_stress_$index",
                )
                assertTrue("Worker $index failed: ${result.exceptionOrNull()}", result.isSuccess)
            }
        }
        workers.awaitAll()

        val finalCoins = repo.observeProfile(uid).first()!!.powerCoins
        assertEquals("All 12 concurrent IO mutations must accumulate without lost updates", initialCoins + 120, finalCoins)

        val envA = OfflineSaveIntegrity.decodeEnvelopeOrNull(storage.readKey(OfflineSaveKeys.KEY_SLOT_A)!!)
        val envB = OfflineSaveIntegrity.decodeEnvelopeOrNull(storage.readKey(OfflineSaveKeys.KEY_SLOT_B)!!)
        assertNotNull(envA)
        assertNotNull(envB)
        assertEquals(OfflineSaveIntegrity.sha256Hex(envA!!.payloadJson), envA.payloadSha256)
        assertEquals(OfflineSaveIntegrity.sha256Hex(envB!!.payloadJson), envB.payloadSha256)
        assertEquals(13L, maxOf(envA.generation, envB.generation))
        assertEquals(12L, minOf(envA.generation, envB.generation))
    }
}
