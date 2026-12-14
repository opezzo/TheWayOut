package com.example

import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.data.OfflineSaveCorruptionException
import com.example.data.OfflineSaveEnvelope
import com.example.data.OfflineSaveIntegrity
import com.example.data.OfflineSaveKeys
import com.example.data.OfflineSaveRecoveryState
import com.example.data.OfflineSaveSlot
import com.example.data.OfflineSaveUnsupportedVersionException
import com.example.data.OfflineSaveWriteException
import com.example.model.GemColor
import com.example.model.GemTier
import com.example.model.StoryDifficulty
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/**
 * Comprehensive regression suite for Phase 1A Offline Save Protection:
 * 1. New profile initialization on empty storage.
 * 2. First save writes a valid checksummed dual-slot envelope.
 * 3. Subsequent saves alternate slots (A -> B -> A) with strictly monotonic generations.
 * 4. Newest valid slot is always loaded even if active pointer metadata is stale/missing.
 * 5. Corrupt newest slot recovers cleanly from previous valid backup slot + quarantines damaged payload.
 * 6. Corrupt older slot does not prevent loading a valid newer slot.
 * 7. Both slots corrupt preserve all original damaged payloads in quarantine.
 * 8. Corruption fails closed and NEVER generates or persists a starter profile.
 * 9. Legacy save ("offline_save_payload") migrates cleanly into dual-slot format preserving progression.
 * 10. Legacy save remains completely intact if migration write fails.
 * 11. SHA-256 checksum mismatch is detected even on syntactically valid JSON tampering.
 * 12. Interrupted/failed writes (commit false, exception, or partial/corrupt write failing read-back)
 *     preserve the last known-good save and in-memory state.
 * 13. Concurrent mutations serialize cleanly without corrupting generation ordering or slot integrity.
 * 14. Unsupported future save format versions fail closed and are preserved untouched.
 * 15. Full progression, inventory, currencies, gems, settings, and ledger fields survive round-trip.
 */
class OfflineSaveProtectionTest {

    private val uid = OfflineGameRepository.OFFLINE_USER_ID

    private class FaultyKeyValueStorage : InMemoryOfflineStorage() {
        var failNextKeyWriteReturnFalse: Boolean = false
        var failNextKeyWriteWithException: Boolean = false
        var failNextBatchWriteReturnFalse: Boolean = false
        var corruptNextSlotWriteOnDisk: Boolean = false
        var failTargetKey: String? = null

        override fun writeKeySync(key: String, value: String): Boolean {
            if (failTargetKey == null || failTargetKey == key) {
                if (failNextKeyWriteWithException) {
                    failNextKeyWriteWithException = false
                    throw IOException("Simulated disk I/O failure on $key")
                }
                if (failNextKeyWriteReturnFalse) {
                    failNextKeyWriteReturnFalse = false
                    return false
                }
                if (corruptNextSlotWriteOnDisk) {
                    corruptNextSlotWriteOnDisk = false
                    // Simulate a truncated/partial write landing on disk before read-back check.
                    return super.writeKeySync(key, value.take(value.length / 3))
                }
            }
            return super.writeKeySync(key, value)
        }

        override fun writeBatchSync(updates: Map<String, String?>): Boolean {
            if (failNextBatchWriteReturnFalse) {
                failNextBatchWriteReturnFalse = false
                return false
            }
            return super.writeBatchSync(updates)
        }
    }

    private suspend fun grantCoins(
        repo: OfflineGameRepository,
        coins: Int,
        crystals: Int = 0,
        battleId: String? = null,
    ) = repo.recordBattleRewards(
        profile = repo.observeProfile(uid).first()!!,
        coinsDelta = coins,
        crystalsDelta = crystals,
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

    // 1. New profile initializes correctly when no save exists.
    @Test
    fun test01_newProfileInitializesCorrectlyWhenNoSaveExists() = runTest {
        val storage = InMemoryOfflineStorage()
        val repo = OfflineGameRepository(storage)

        val initResult = repo.ensurePlayerInitialized()
        assertTrue("Fresh init must succeed: ${initResult.exceptionOrNull()}", initResult.isSuccess)
        assertEquals(OfflineSaveRecoveryState.NoExistingSave, repo.currentSaveRecoveryState())

        val profile = repo.observeProfile(uid).first()
        assertNotNull(profile)
        assertEquals(uid, profile!!.userId)
        assertEquals(2, profile.squadIds.size)
        assertTrue(profile.powerCoins > 0L)
        assertNull("Legacy key should not be created on fresh dual-slot init", storage.readKey(OfflineSaveKeys.KEY_SAVE_JSON))
    }

    // 2. First save writes a valid checksummed slot.
    @Test
    fun test02_firstSaveWritesValidChecksummedSlotEnvelope() = runTest {
        val storage = InMemoryOfflineStorage()
        val repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        val rawSlotA = storage.readKey(OfflineSaveKeys.KEY_SLOT_A)
        assertNotNull("Slot A must be populated on first save", rawSlotA)
        assertNull("Slot B must remain empty after only one write", storage.readKey(OfflineSaveKeys.KEY_SLOT_B))
        assertEquals("A", storage.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT))
        assertEquals("1", storage.readKey(OfflineSaveKeys.KEY_LAST_GENERATION))

        val env = OfflineSaveIntegrity.decodeEnvelopeOrNull(rawSlotA!!)
        assertNotNull("Slot A must decode as OfflineSaveEnvelope", env)
        assertEquals(OfflineSaveKeys.CURRENT_FORMAT_VERSION, env!!.formatVersion)
        assertEquals(1L, env.generation)
        assertEquals("A", env.slot)
        assertEquals(OfflineSaveKeys.CHECKSUM_ALGORITHM_SHA256, env.checksumAlgorithm)
        assertEquals(OfflineSaveIntegrity.sha256Hex(env.payloadJson), env.payloadSha256)
    }

    // 3. Subsequent saves alternate slots (A -> B -> A -> B) with strictly monotonic generations.
    @Test
    fun test03_subsequentSavesAlternateSlotsWithMonotonicGenerations() = runTest {
        val storage = InMemoryOfflineStorage()
        val repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        val gen1 = OfflineSaveIntegrity.decodeEnvelopeOrNull(storage.readKey(OfflineSaveKeys.KEY_SLOT_A)!!)!!
        assertEquals(1L, gen1.generation)
        assertEquals("A", storage.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT))

        // Write #2 -> Slot B (gen 2), Slot A remains untouched at gen 1.
        assertTrue(grantCoins(repo, 100, battleId = "alt_1").isSuccess)
        val slotAAfter2 = OfflineSaveIntegrity.decodeEnvelopeOrNull(storage.readKey(OfflineSaveKeys.KEY_SLOT_A)!!)!!
        val slotBAfter2 = OfflineSaveIntegrity.decodeEnvelopeOrNull(storage.readKey(OfflineSaveKeys.KEY_SLOT_B)!!)!!
        assertEquals(1L, slotAAfter2.generation)
        assertEquals(2L, slotBAfter2.generation)
        assertEquals("B", storage.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT))
        assertEquals("2", storage.readKey(OfflineSaveKeys.KEY_LAST_GENERATION))

        // Write #3 -> Slot A (gen 3), Slot B remains untouched at gen 2.
        assertTrue(grantCoins(repo, 200, battleId = "alt_2").isSuccess)
        val slotAAfter3 = OfflineSaveIntegrity.decodeEnvelopeOrNull(storage.readKey(OfflineSaveKeys.KEY_SLOT_A)!!)!!
        val slotBAfter3 = OfflineSaveIntegrity.decodeEnvelopeOrNull(storage.readKey(OfflineSaveKeys.KEY_SLOT_B)!!)!!
        assertEquals(3L, slotAAfter3.generation)
        assertEquals(2L, slotBAfter3.generation)
        assertEquals("A", storage.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT))
        assertEquals("3", storage.readKey(OfflineSaveKeys.KEY_LAST_GENERATION))

        // Write #4 -> Slot B (gen 4), Slot A remains untouched at gen 3.
        assertTrue(grantCoins(repo, 300, battleId = "alt_3").isSuccess)
        val slotAAfter4 = OfflineSaveIntegrity.decodeEnvelopeOrNull(storage.readKey(OfflineSaveKeys.KEY_SLOT_A)!!)!!
        val slotBAfter4 = OfflineSaveIntegrity.decodeEnvelopeOrNull(storage.readKey(OfflineSaveKeys.KEY_SLOT_B)!!)!!
        assertEquals(3L, slotAAfter4.generation)
        assertEquals(4L, slotBAfter4.generation)
        assertEquals("B", storage.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT))
    }

    // 4. Newest valid slot is always loaded even if active pointer metadata is stale or missing.
    @Test
    fun test04_newestValidSlotIsLoadedRegardlessOfStaleActivePointer() = runTest {
        val storage = InMemoryOfflineStorage()
        val repo1 = OfflineGameRepository(storage)
        assertTrue(repo1.ensurePlayerInitialized().isSuccess)
        val initialCoins = repo1.observeProfile(uid).first()!!.powerCoins

        // Write gen 2 (Slot B) with +500 coins, then gen 3 (Slot A) with +1000 more coins.
        assertTrue(grantCoins(repo1, 500, battleId = "newest_1").isSuccess)
        assertTrue(grantCoins(repo1, 1000, battleId = "newest_2").isSuccess)

        // Deliberately point KEY_ACTIVE_SLOT to the older Slot B (gen 2) and test reload.
        storage.writeKeySync(OfflineSaveKeys.KEY_ACTIVE_SLOT, "B")

        val repo2 = OfflineGameRepository(storage)
        assertTrue(repo2.ensurePlayerInitialized().isSuccess)
        val loadedProfile = repo2.observeProfile(uid).first()!!
        assertEquals(initialCoins + 1500L, loadedProfile.powerCoins)

        val state = repo2.currentSaveRecoveryState()
        assertTrue("Expected LoadedValidCurrent, got $state", state is OfflineSaveRecoveryState.LoadedValidCurrent)
        val loaded = state as OfflineSaveRecoveryState.LoadedValidCurrent
        assertEquals(OfflineSaveSlot.A, loaded.slot)
        assertEquals(3L, loaded.generation)
    }

    // 5. Corrupt newest slot recovers cleanly from previous valid backup slot + quarantines damaged payload.
    @Test
    fun test05_corruptNewestSlotRecoversFromPreviousValidBackupSlot() = runTest {
        val storage = InMemoryOfflineStorage()
        val repo1 = OfflineGameRepository(storage)
        assertTrue(repo1.ensurePlayerInitialized().isSuccess)
        val initialCoins = repo1.observeProfile(uid).first()!!.powerCoins

        // Slot A has gen 1 (initialCoins), Slot B has gen 2 (initialCoins + 777).
        assertTrue(grantCoins(repo1, 777, battleId = "backup_1").isSuccess)
        // Slot A gets gen 3 (initialCoins + 1277), Slot B remains gen 2 (initialCoins + 777).
        assertTrue(grantCoins(repo1, 500, battleId = "backup_2").isSuccess)

        // Corrupt the newest slot (Slot A, gen 3).
        val corruptedNewestPayload = "{truncated_slot_a_corrupt_json"
        storage.writeKeySync(OfflineSaveKeys.KEY_SLOT_A, corruptedNewestPayload)

        val repo2 = OfflineGameRepository(storage)
        assertTrue("Load must recover from backup Slot B", repo2.ensurePlayerInitialized().isSuccess)

        val recoveredProfile = repo2.observeProfile(uid).first()!!
        assertEquals(initialCoins + 777L, recoveredProfile.powerCoins)

        val state = repo2.currentSaveRecoveryState()
        assertTrue("Expected RecoveredFromBackup, got $state", state is OfflineSaveRecoveryState.RecoveredFromBackup)
        val backupState = state as OfflineSaveRecoveryState.RecoveredFromBackup
        assertEquals(OfflineSaveSlot.B, backupState.recoveredSlot)
        assertEquals(2L, backupState.recoveredGeneration)
        assertEquals(OfflineSaveSlot.A, backupState.damagedSlot)

        // Damaged Slot A payload was preserved in quarantine before any future write overwrites Slot A.
        assertEquals(corruptedNewestPayload, storage.readKey(OfflineSaveKeys.KEY_QUARANTINE_SLOT_A))
        assertNotNull(storage.readKey(OfflineSaveKeys.KEY_QUARANTINE_META))

        // Next write must advance strictly past previous generation floor (gen >= 4) into Slot A without touching Slot B.
        assertTrue(grantCoins(repo2, 100, battleId = "post_recovery").isSuccess)
        val newSlotA = OfflineSaveIntegrity.decodeEnvelopeOrNull(storage.readKey(OfflineSaveKeys.KEY_SLOT_A)!!)!!
        assertTrue("Generation must remain strictly monotonic (> 3), was ${newSlotA.generation}", newSlotA.generation >= 4L)
        assertEquals(corruptedNewestPayload, storage.readKey(OfflineSaveKeys.KEY_QUARANTINE_SLOT_A))
    }

    // 6. Corrupt older slot does not prevent loading a valid newer slot.
    @Test
    fun test06_corruptOlderSlotDoesNotPreventLoadingValidNewerSlot() = runTest {
        val storage = InMemoryOfflineStorage()
        val repo1 = OfflineGameRepository(storage)
        assertTrue(repo1.ensurePlayerInitialized().isSuccess)
        val initialCoins = repo1.observeProfile(uid).first()!!.powerCoins

        // Slot A = gen 1, Slot B = gen 2 (+450 coins, active).
        assertTrue(grantCoins(repo1, 450, battleId = "older_corrupt_1").isSuccess)

        // Corrupt the OLDER slot (Slot A).
        val damagedOlderPayload = "<<<corrupted older slot A>>>"
        storage.writeKeySync(OfflineSaveKeys.KEY_SLOT_A, damagedOlderPayload)

        val repo2 = OfflineGameRepository(storage)
        assertTrue(repo2.ensurePlayerInitialized().isSuccess)
        val profile = repo2.observeProfile(uid).first()!!
        assertEquals(initialCoins + 450L, profile.powerCoins)

        val state = repo2.currentSaveRecoveryState()
        assertTrue("Expected LoadedValidCurrent, got $state", state is OfflineSaveRecoveryState.LoadedValidCurrent)
        val current = state as OfflineSaveRecoveryState.LoadedValidCurrent
        assertEquals(OfflineSaveSlot.B, current.slot)
        assertEquals(2L, current.generation)
        assertTrue("Should flag that older slot was corrupt", current.olderSlotWasCorrupt)
        assertEquals(damagedOlderPayload, storage.readKey(OfflineSaveKeys.KEY_QUARANTINE_SLOT_A))
    }

    // 7. Both slots corrupt preserve all original damaged payloads in quarantine.
    @Test
    fun test07_bothSlotsCorruptPreserveAllDamagedPayloadsInQuarantine() = runTest {
        val storage = InMemoryOfflineStorage()
        val damagedA = "{\"corrupt_slot_a\": [1, 2"
        val damagedB = "{\"corrupt_slot_b\": true, broken"
        storage.writeKeySync(OfflineSaveKeys.KEY_SLOT_A, damagedA)
        storage.writeKeySync(OfflineSaveKeys.KEY_SLOT_B, damagedB)
        storage.writeKeySync(OfflineSaveKeys.KEY_ACTIVE_SLOT, "B")

        val repo = OfflineGameRepository(storage)
        val result = repo.ensurePlayerInitialized()
        assertTrue("Both-corrupt load must fail closed", result.isFailure)
        assertTrue(result.exceptionOrNull() is OfflineSaveCorruptionException)

        val state = repo.currentSaveRecoveryState()
        assertTrue("Expected CorruptedAllSlots, got $state", state is OfflineSaveRecoveryState.CorruptedAllSlots)
        val corrupted = state as OfflineSaveRecoveryState.CorruptedAllSlots
        assertTrue(OfflineSaveKeys.KEY_QUARANTINE_SLOT_A in corrupted.quarantinedKeys)
        assertTrue(OfflineSaveKeys.KEY_QUARANTINE_SLOT_B in corrupted.quarantinedKeys)

        // Both original keys AND quarantine copies must contain the exact untouched damaged payloads.
        assertEquals(damagedA, storage.readKey(OfflineSaveKeys.KEY_SLOT_A))
        assertEquals(damagedB, storage.readKey(OfflineSaveKeys.KEY_SLOT_B))
        assertEquals(damagedA, storage.readKey(OfflineSaveKeys.KEY_QUARANTINE_SLOT_A))
        assertEquals(damagedB, storage.readKey(OfflineSaveKeys.KEY_QUARANTINE_SLOT_B))
        assertNotNull(storage.readKey(OfflineSaveKeys.KEY_QUARANTINE_META))
    }

    // 8. Corruption does not silently generate and persist a starter profile (even on retry or mutation).
    @Test
    fun test08_corruptionDoesNotSilentlyGenerateOrPersistStarterProfile() = runTest {
        val storage = InMemoryOfflineStorage()
        val damagedLegacy = "CORRUPT_LEGACY_SAVE_DATA_DO_NOT_OVERWRITE"
        storage.writeKeySync(OfflineSaveKeys.KEY_SAVE_JSON, damagedLegacy)

        val repo = OfflineGameRepository(storage)
        val firstInit = repo.ensurePlayerInitialized()
        assertTrue(firstInit.isFailure)
        assertTrue(firstInit.exceptionOrNull() is OfflineSaveCorruptionException)
        assertNull("Profile flow must remain null when save is corrupt", repo.observeProfile(uid).first())

        // Retry initialization and attempted mutation must still fail closed without creating any slot save.
        val retryInit = repo.ensurePlayerInitialized()
        assertTrue(retryInit.isFailure)
        assertNull(repo.observeProfile(uid).first())

        val mutationAttempt = repo.updateSquadAndZord(listOf("mmpr_red"), "zord_dino_megazord")
        assertTrue("Mutation on corrupt save must fail closed", mutationAttempt.isFailure)

        assertNull("Slot A must NOT be populated with a starter profile", storage.readKey(OfflineSaveKeys.KEY_SLOT_A))
        assertNull("Slot B must NOT be populated with a starter profile", storage.readKey(OfflineSaveKeys.KEY_SLOT_B))
        assertEquals(damagedLegacy, storage.readKey(OfflineSaveKeys.KEY_SAVE_JSON))
        assertEquals(damagedLegacy, storage.readKey(OfflineSaveKeys.KEY_QUARANTINE_LEGACY))
    }

    // 9. Legacy save ("offline_save_payload") migrates cleanly into dual-slot format preserving all progression.
    @Test
    fun test09_legacySaveMigratesSuccessfullyPreservingProgression() = runTest {
        // Produce a real OfflineSaveSnapshot JSON with rich progression, then plant it strictly as a legacy v1 save.
        val seedStorage = InMemoryOfflineStorage()
        val seedRepo = OfflineGameRepository(seedStorage)
        assertTrue(seedRepo.ensurePlayerInitialized().isSuccess)
        assertTrue(grantCoins(seedRepo, 4200, crystals = 150, battleId = "legacy_seed").isSuccess)
        val expectedCoins = seedRepo.observeProfile(uid).first()!!.powerCoins
        val expectedCrystals = seedRepo.observeProfile(uid).first()!!.morphinCrystals
        val legacyRawJson = requireNotNull(seedStorage.readStateJson())

        val legacyStorage = InMemoryOfflineStorage()
        legacyStorage.writeKeySync(OfflineSaveKeys.KEY_SAVE_JSON, legacyRawJson)
        assertNull(legacyStorage.readKey(OfflineSaveKeys.KEY_SLOT_A))
        assertNull(legacyStorage.readKey(OfflineSaveKeys.KEY_SLOT_B))

        val migratedRepo = OfflineGameRepository(legacyStorage)
        val initRes = migratedRepo.ensurePlayerInitialized()
        assertTrue("Legacy migration must succeed: ${initRes.exceptionOrNull()}", initRes.isSuccess)

        val migratedProfile = migratedRepo.observeProfile(uid).first()!!
        assertEquals(expectedCoins, migratedProfile.powerCoins)
        assertEquals(expectedCrystals, migratedProfile.morphinCrystals)

        val state = migratedRepo.currentSaveRecoveryState()
        assertTrue("Expected LoadedValidCurrent(migratedFromLegacy=true), got $state", state is OfflineSaveRecoveryState.LoadedValidCurrent)
        val loaded = state as OfflineSaveRecoveryState.LoadedValidCurrent
        assertTrue(loaded.migratedFromLegacy)
        assertEquals(OfflineSaveSlot.A, loaded.slot)
        assertEquals(1L, loaded.generation)

        // Slot A is now a verified v2 envelope and legacy key was cleaned up only after validation.
        assertNotNull(OfflineSaveIntegrity.decodeEnvelopeOrNull(legacyStorage.readKey(OfflineSaveKeys.KEY_SLOT_A)!!))
        assertNull("Legacy key should be removed after validated migration", legacyStorage.readKey(OfflineSaveKeys.KEY_SAVE_JSON))
    }

    // 10. Legacy save remains completely intact if migration fails.
    @Test
    fun test10_legacySaveRemainsIntactIfMigrationFails() = runTest {
        val seedStorage = InMemoryOfflineStorage()
        val seedRepo = OfflineGameRepository(seedStorage)
        assertTrue(seedRepo.ensurePlayerInitialized().isSuccess)
        assertTrue(grantCoins(seedRepo, 3333, battleId = "legacy_fail_seed").isSuccess)
        val expectedCoins = seedRepo.observeProfile(uid).first()!!.powerCoins
        val legacyRawJson = requireNotNull(seedStorage.readStateJson())

        val faultyStorage = FaultyKeyValueStorage()
        faultyStorage.writeKeySync(OfflineSaveKeys.KEY_SAVE_JSON, legacyRawJson)
        faultyStorage.failTargetKey = OfflineSaveKeys.KEY_SLOT_A
        faultyStorage.failNextKeyWriteReturnFalse = true

        val failingRepo = OfflineGameRepository(faultyStorage)
        val failedInit = failingRepo.ensurePlayerInitialized()
        assertTrue("Migration must fail when Slot A commit returns false", failedInit.isFailure)
        assertTrue(failedInit.exceptionOrNull() is OfflineSaveWriteException)
        assertTrue(failingRepo.currentSaveRecoveryState() is OfflineSaveRecoveryState.WriteFailed)

        // Legacy payload MUST remain 100% untouched!
        assertEquals(legacyRawJson, faultyStorage.readKey(OfflineSaveKeys.KEY_SAVE_JSON))
        assertNull(faultyStorage.readKey(OfflineSaveKeys.KEY_SLOT_A))

        // Subsequent boot once storage recovers migrates cleanly from the intact legacy payload!
        faultyStorage.failTargetKey = null
        val recoveredRepo = OfflineGameRepository(faultyStorage)
        assertTrue(recoveredRepo.ensurePlayerInitialized().isSuccess)
        assertEquals(expectedCoins, recoveredRepo.observeProfile(uid).first()!!.powerCoins)
    }

    // 11. SHA-256 checksum mismatch is detected even on syntactically valid JSON tampering.
    @Test
    fun test11_checksumMismatchIsDetectedOnTamperedValidJson() = runTest {
        val storage = InMemoryOfflineStorage()
        val repo1 = OfflineGameRepository(storage)
        assertTrue(repo1.ensurePlayerInitialized().isSuccess)
        val initialCoins = repo1.observeProfile(uid).first()!!.powerCoins
        assertTrue(grantCoins(repo1, 250, battleId = "tamper_1").isSuccess)

        // Tamper with Slot B's payloadJson (keeping valid JSON syntax!) without updating payloadSha256.
        val rawSlotB = storage.readKey(OfflineSaveKeys.KEY_SLOT_B)!!
        val envB = OfflineSaveIntegrity.decodeEnvelopeOrNull(rawSlotB)!!
        val tamperedPayload = envB.payloadJson.replace(
            "\"powerCoins\":${initialCoins + 250L}",
            "\"powerCoins\":99999999",
        )
        assertNotEquals("Tamper must change payloadJson", envB.payloadJson, tamperedPayload)
        val tamperedEnv = envB.copy(payloadJson = tamperedPayload)
        storage.writeKeySync(OfflineSaveKeys.KEY_SLOT_B, OfflineSaveIntegrity.encodeEnvelope(tamperedEnv))

        val repo2 = OfflineGameRepository(storage)
        assertTrue("Should detect checksum mismatch in Slot B and recover Slot A", repo2.ensurePlayerInitialized().isSuccess)
        assertEquals(initialCoins, repo2.observeProfile(uid).first()!!.powerCoins)

        val state = repo2.currentSaveRecoveryState()
        assertTrue("Expected RecoveredFromBackup, got $state", state is OfflineSaveRecoveryState.RecoveredFromBackup)
        val recovered = state as OfflineSaveRecoveryState.RecoveredFromBackup
        assertEquals(OfflineSaveSlot.A, recovered.recoveredSlot)
        assertEquals(OfflineSaveSlot.B, recovered.damagedSlot)
        assertTrue("Reason should report checksum mismatch: ${recovered.reason}", recovered.reason.contains("checksum", ignoreCase = true))
    }

    // 12. Interrupted or failed write (commit=false, IOException, or partial write failing read-back)
    //     preserves the last known-good save and in-memory state.
    @Test
    fun test12_interruptedOrFailedWritePreservesLastKnownGoodSave() = runTest {
        val storage = FaultyKeyValueStorage()
        val repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val coinsAfterInit = repo.observeProfile(uid).first()!!.powerCoins
        val goodSlotABefore = storage.readKey(OfflineSaveKeys.KEY_SLOT_A)!!

        // Case A: commit() returns false while writing Slot B.
        storage.failNextKeyWriteReturnFalse = true
        val failFalseRes = grantCoins(repo, 900, battleId = "fail_false")
        assertTrue(failFalseRes.isFailure)
        assertTrue(failFalseRes.exceptionOrNull() is OfflineSaveWriteException)
        assertTrue(repo.currentSaveRecoveryState() is OfflineSaveRecoveryState.WriteFailed)
        assertEquals(coinsAfterInit, repo.observeProfile(uid).first()!!.powerCoins)
        assertEquals(goodSlotABefore, storage.readKey(OfflineSaveKeys.KEY_SLOT_A))
        assertEquals("A", storage.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT))

        // Case B: IOException thrown while writing Slot B.
        storage.failNextKeyWriteWithException = true
        val failExRes = grantCoins(repo, 900, battleId = "fail_ex")
        assertTrue(failExRes.isFailure)
        assertEquals(coinsAfterInit, repo.observeProfile(uid).first()!!.powerCoins)
        assertEquals(goodSlotABefore, storage.readKey(OfflineSaveKeys.KEY_SLOT_A))

        // Case C: Partial/truncated write lands in Slot B -> caught by mandatory read-back check!
        storage.corruptNextSlotWriteOnDisk = true
        val failPartialRes = grantCoins(repo, 900, battleId = "fail_partial")
        assertTrue("Truncated write must be rejected by read-back validation", failPartialRes.isFailure)
        assertEquals(coinsAfterInit, repo.observeProfile(uid).first()!!.powerCoins)
        assertEquals(goodSlotABefore, storage.readKey(OfflineSaveKeys.KEY_SLOT_A))
        assertEquals("A", storage.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT))

        // Reloading into a fresh repository after all 3 failed writes recovers the untouched Slot A cleanly!
        val reloadRepo = OfflineGameRepository(storage)
        assertTrue(reloadRepo.ensurePlayerInitialized().isSuccess)
        assertEquals(coinsAfterInit, reloadRepo.observeProfile(uid).first()!!.powerCoins)
    }

    // 13. Concurrent writes do not corrupt generation ordering or slot integrity.
    @Test
    fun test13_concurrentWritesPreserveGenerationOrderingAndSlotIntegrity() = runTest {
        val storage = InMemoryOfflineStorage()
        val repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val initialCoins = repo.observeProfile(uid).first()!!.powerCoins

        val writeCount = 24
        val jobs = (1..writeCount).map { idx ->
            async {
                repo.recordBattleRewards(
                    profile = repo.observeProfile(uid).first()!!,
                    coinsDelta = 10,
                    crystalsDelta = 1,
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
                    battleInstanceId = "concurrent_$idx",
                )
            }
        }
        val results = jobs.awaitAll()
        assertTrue("All concurrent writes must succeed", results.all { it.isSuccess })

        val finalProfile = repo.observeProfile(uid).first()!!
        assertEquals(initialCoins + (writeCount * 10L), finalProfile.powerCoins)

        val envA = OfflineSaveIntegrity.decodeEnvelopeOrNull(storage.readKey(OfflineSaveKeys.KEY_SLOT_A)!!)!!
        val envB = OfflineSaveIntegrity.decodeEnvelopeOrNull(storage.readKey(OfflineSaveKeys.KEY_SLOT_B)!!)!!

        assertEquals(OfflineSaveIntegrity.sha256Hex(envA.payloadJson), envA.payloadSha256)
        assertEquals(OfflineSaveIntegrity.sha256Hex(envB.payloadJson), envB.payloadSha256)
        assertEquals(1L, kotlin.math.abs(envA.generation - envB.generation))
        assertEquals(1L + writeCount.toLong(), maxOf(envA.generation, envB.generation))

        // Fresh reload sees the exact final generation and coin total.
        val reloadRepo = OfflineGameRepository(storage)
        assertTrue(reloadRepo.ensurePlayerInitialized().isSuccess)
        assertEquals(finalProfile.powerCoins, reloadRepo.observeProfile(uid).first()!!.powerCoins)
    }

    // 14. Unsupported future save version is preserved rather than overwritten.
    @Test
    fun test14_unsupportedFutureSaveVersionIsPreservedRatherThanOverwritten() = runTest {
        val storage = InMemoryOfflineStorage()
        // Seed a valid v2 save in Slot A, then place a future v99 schema (with unknown/different fields) in Slot B.
        val seedRepo = OfflineGameRepository(storage)
        assertTrue(seedRepo.ensurePlayerInitialized().isSuccess)

        val futurePayload = """{"formatVersion":99,"generation":42,"futureBlob":"preserve_me_intact"}"""
        storage.writeKeySync(OfflineSaveKeys.KEY_SLOT_B, futurePayload)

        val repo = OfflineGameRepository(storage)
        val initRes = repo.ensurePlayerInitialized()
        assertTrue("Future format version must fail closed", initRes.isFailure)
        assertTrue(initRes.exceptionOrNull() is OfflineSaveUnsupportedVersionException)

        val state = repo.currentSaveRecoveryState()
        assertTrue("Expected UnsupportedVersion, got $state", state is OfflineSaveRecoveryState.UnsupportedVersion)
        val unsupported = state as OfflineSaveRecoveryState.UnsupportedVersion
        assertEquals(99, unsupported.foundVersion)
        assertEquals(OfflineSaveKeys.CURRENT_FORMAT_VERSION, unsupported.maxSupportedVersion)
        assertTrue(OfflineSaveSlot.B in unsupported.affectedSlots)

        // Future save must be preserved byte-for-byte untouched and no mutation may overwrite it.
        assertEquals(futurePayload, storage.readKey(OfflineSaveKeys.KEY_SLOT_B))
        val mutationRes = repo.updateSquadAndZord(listOf("mmpr_red"), "zord_dino_megazord")
        assertTrue("Mutation must fail closed on unsupported future save", mutationRes.isFailure)
        assertEquals(futurePayload, storage.readKey(OfflineSaveKeys.KEY_SLOT_B))
    }

    // 15. All existing player progression and inventory fields survive full round-trip save/load.
    @Test
    fun test15_allPlayerProgressionAndInventoryFieldsSurviveRoundTrip() = runTest {
        val storage = InMemoryOfflineStorage()
        val repo1 = OfflineGameRepository(storage)
        assertTrue(repo1.ensurePlayerInitialized().isSuccess)

        val initialProfile = repo1.observeProfile(uid).first()!!
        val starterRangerId = initialProfile.squadIds.first()
        val starterZordId = initialProfile.activeZordId

        // Mutate broad set of progression, currencies, materials, gems, campaign stars, ledger, settings, ranger/zord state.
        assertTrue(
            repo1.recordBattleRewards(
                profile = initialProfile,
                coinsDelta = 5_000,
                crystalsDelta = 320,
                keysDelta = 4,
                passXpDelta = 250,
                alloysDelta = 75,
                coresDelta = 60,
                playerXpDelta = 400,
                shardTargetId = starterRangerId,
                shardAmount = 15,
                isZordShard = false,
                isMissionVictory = true,
                isBattleVictory = true,
                missionId = "ch1_m1",
                starsEarned = 3,
                gemColor = GemColor.RED,
                gemTier = GemTier.MEDIUM,
                gemAmount = 7,
                storyDifficulty = StoryDifficulty.NORMAL,
                gridCredsDelta = 120,
                materialXDelta = 9,
                materialYDelta = 6,
                materialZDelta = 3,
                battleInstanceId = "roundtrip_battle_001",
            ).isSuccess,
        )

        var currentProfile = repo1.observeProfile(uid).first()!!
        val ownedStarter = repo1.observeOwnedRangers(uid).first().first { it.rangerId == starterRangerId }
        assertTrue(repo1.trainRangerLevel(currentProfile, ownedStarter).isSuccess)

        currentProfile = repo1.observeProfile(uid).first()!!
        assertTrue(
            repo1.updateUserSettings(
                profile = currentProfile,
                brightness = 0.85f,
                screenShake = false,
                masterVolume = 0.7f,
                musicVolume = 0.55f,
                sfxVolume = 0.9f,
                muted = false,
                haptics = false,
                reducedFlashes = true,
                notifications = false,
                fontSizeScale = 1.15f,
                textFontFamily = "Orbitron",
            ).isSuccess,
        )

        currentProfile = repo1.observeProfile(uid).first()!!
        assertTrue(repo1.completeTutorial(currentProfile, "intro_grid_basics").isSuccess)

        val expectedProfile = repo1.observeProfile(uid).first()!!
        val expectedRangers = repo1.observeOwnedRangers(uid).first()
        val expectedZords = repo1.observeOwnedZords(uid).first()

        // Reload from storage into a brand-new OfflineGameRepository instance.
        val repo2 = OfflineGameRepository(storage)
        assertTrue(repo2.ensurePlayerInitialized().isSuccess)
        assertTrue(repo2.currentSaveRecoveryState() is OfflineSaveRecoveryState.LoadedValidCurrent)

        val reloadedProfile = repo2.observeProfile(uid).first()!!
        val reloadedRangers = repo2.observeOwnedRangers(uid).first()
        val reloadedZords = repo2.observeOwnedZords(uid).first()

        assertEquals(expectedProfile.userId, reloadedProfile.userId)
        assertEquals(expectedProfile.callsign, reloadedProfile.callsign)
        assertEquals(expectedProfile.level, reloadedProfile.level)
        assertEquals(expectedProfile.xp, reloadedProfile.xp)
        assertEquals(expectedProfile.powerCoins, reloadedProfile.powerCoins)
        assertEquals(expectedProfile.morphinCrystals, reloadedProfile.morphinCrystals)
        assertEquals(expectedProfile.supplyKeys, reloadedProfile.supplyKeys)
        assertEquals(expectedProfile.zordAlloys, reloadedProfile.zordAlloys)
        assertEquals(expectedProfile.upgradeCores, reloadedProfile.upgradeCores)
        assertEquals(expectedProfile.gridCreds, reloadedProfile.gridCreds)
        assertEquals(expectedProfile.zordMaterials, reloadedProfile.zordMaterials)
        assertEquals(expectedProfile.colorGems, reloadedProfile.colorGems)
        assertEquals(expectedProfile.completedMissions, reloadedProfile.completedMissions)
        assertEquals(expectedProfile.missionStars, reloadedProfile.missionStars)
        assertEquals(expectedProfile.claimedRewardLedger, reloadedProfile.claimedRewardLedger)
        assertEquals(expectedProfile.completedTutorialIds, reloadedProfile.completedTutorialIds)
        assertEquals(expectedProfile.squadIds, reloadedProfile.squadIds)
        assertEquals(starterZordId, reloadedProfile.activeZordId)
        assertEquals(0.85f, reloadedProfile.settingsBrightness, 0.001f)
        assertEquals(false, reloadedProfile.settingsScreenShake)
        assertEquals(0.7f, reloadedProfile.settingsMasterVolume, 0.001f)
        assertEquals(true, reloadedProfile.settingsReducedFlashes)
        assertEquals(1.15f, reloadedProfile.settingsFontSizeScale, 0.001f)
        assertEquals("Orbitron", reloadedProfile.settingsTextFontFamily)

        assertEquals(expectedRangers.size, reloadedRangers.size)
        assertEquals(
            expectedRangers.first { it.rangerId == starterRangerId },
            reloadedRangers.first { it.rangerId == starterRangerId },
        )
        assertEquals(expectedZords.size, reloadedZords.size)
        assertEquals(
            expectedZords.first { it.zordId == starterZordId },
            reloadedZords.first { it.zordId == starterZordId },
        )
    }
}
