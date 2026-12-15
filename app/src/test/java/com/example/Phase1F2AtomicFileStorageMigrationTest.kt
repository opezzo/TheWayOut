package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AndroidAtomicFileIo
import com.example.data.AtomicFileIo
import com.example.data.AtomicFileOfflineStorage
import com.example.data.BattleRewardPersistenceCoordinator
import com.example.data.BattleRewardPersistenceOutcome
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.data.OfflineSaveCorruptionException
import com.example.data.OfflineSaveEnvelope
import com.example.data.OfflineSaveIntegrity
import com.example.data.OfflineSaveKeys
import com.example.data.OfflineSaveMigrationException
import com.example.data.OfflineSaveMigrationMarker
import com.example.data.OfflineSaveRecoveryState
import com.example.data.OfflineSaveSlot
import com.example.data.OfflineSaveUnsupportedVersionException
import com.example.data.OfflineSaveWriteException
import com.example.data.OfflineSessionPreferences
import com.example.data.PendingBattleRewardPayload
import com.example.data.PendingBattleRewardRecord
import com.example.data.PendingBattleRewardStore
import com.example.data.SharedPreferencesOfflineStorage
import com.example.data.SharedPreferencesPendingBattleRewardStorage
import com.example.model.SecureRewardClaimEngine
import com.example.model.StoryDifficulty
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger

/**
 * Phase 1F-2 Comprehensive Regression & Migration Safety Suite.
 *
 * Verifies:
 * - Independent AtomicFile Slot A / Slot B writes, alternating commits, and disk reload.
 * - SHA-256 checksum validation, authoritative generation selection, and missing metadata healing.
 * - Corrupt newest slot backup recovery + quarantine, and both-slots-corrupt fail-closed behavior.
 * - Mid-write interruption rollback and read-back failure protection.
 * - Non-destructive, idempotent legacy SharedPreferences -> AtomicFile migration (both slots,
 *   Slot A only, Slot B only, v1 legacy payload, inconsistent/missing metadata, corrupt legacy,
 *   unsupported future version).
 * - Interrupted migration before file commit AND after file commit / before completion marker.
 * - Complete legacy SharedPreferences retention across migration and post-migration saves.
 * - Concurrent Dispatchers.IO save stress testing against real AtomicFile storage.
 * - No-save fresh launch, offline session isolation, and Phase 1B pending reward durability.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase1F2AtomicFileStorageMigrationTest {

    private lateinit var context: Context
    private lateinit var savesDir: File
    private val uid = OfflineGameRepository.OFFLINE_USER_ID

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(OfflineSaveKeys.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences(OfflineSessionPreferences.SESSION_PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences(SharedPreferencesPendingBattleRewardStorage.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences(SharedPreferencesPendingBattleRewardStorage.OFFLINE_PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        savesDir = File(context.filesDir, AtomicFileOfflineStorage.DIRECTORY_NAME)
        if (savesDir.exists()) {
            savesDir.deleteRecursively()
        }
    }

    private suspend fun grantBattleCoins(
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
        missionId = null,
        starsEarned = 0,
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

    private class FaultyAtomicFileIo(
        private val delegate: AtomicFileIo = AndroidAtomicFileIo,
    ) : AtomicFileIo {
        var failWritePredicate: ((File) -> Boolean)? = null
        var failReadPredicate: ((File) -> Boolean)? = null
        var tamperReadBackPredicate: ((File) -> String?)? = null
        var writeAttempts: Int = 0
            private set

        override fun exists(file: File): Boolean = delegate.exists(file)

        override fun readTextStrict(file: File): String? {
            if (failReadPredicate?.invoke(file) == true) {
                throw IOException("Simulated disk read failure for ${file.name}")
            }
            tamperReadBackPredicate?.invoke(file)?.let { return it }
            return delegate.readTextStrict(file)
        }

        override fun writeTextAtomic(file: File, content: String) {
            writeAttempts++
            if (failWritePredicate?.invoke(file) == true) {
                throw IOException("Simulated interrupted atomic write for ${file.name}")
            }
            delegate.writeTextAtomic(file, content)
        }

        override fun delete(file: File): Boolean = delegate.delete(file)
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 1. Atomic Slot A/B Writes, Alternating Commits, Checksum & Generation
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    fun atomicSlotA_SlotB_alternatingCommits_independentFiles_andReloadOffDisk() = runTest {
        val storage = AtomicFileOfflineStorage(savesDir)
        val repo1 = OfflineGameRepository(storage = storage, ioDispatcher = Dispatchers.Unconfined)
        assertTrue(repo1.ensurePlayerInitialized().isSuccess)
        val baseCoins = repo1.observeProfile(uid).first()!!.powerCoins

        val slotAFile = File(savesDir, AtomicFileOfflineStorage.FILE_SLOT_A)
        val slotBFile = File(savesDir, AtomicFileOfflineStorage.FILE_SLOT_B)
        val metaFile = File(savesDir, AtomicFileOfflineStorage.FILE_METADATA)

        // Gen 1 committed to Slot A only.
        assertTrue(slotAFile.exists())
        assertFalse(slotBFile.exists())
        assertTrue(metaFile.exists())
        val gen1RawA = slotAFile.readText()
        assertEquals(1L, OfflineSaveIntegrity.decodeEnvelopeOrNull(gen1RawA)!!.generation)

        // Gen 2 commits to Slot B without modifying Slot A bytes!
        assertTrue(grantBattleCoins(repo1, 200, "atomic_alt_b2").isSuccess)
        assertTrue(slotBFile.exists())
        assertEquals("Writing Slot B must not touch Slot A", gen1RawA, slotAFile.readText())
        val gen2RawB = slotBFile.readText()
        assertEquals(2L, OfflineSaveIntegrity.decodeEnvelopeOrNull(gen2RawB)!!.generation)

        // Gen 3 commits to Slot A without modifying Slot B bytes!
        assertTrue(grantBattleCoins(repo1, 300, "atomic_alt_b3").isSuccess)
        assertEquals("Writing Slot A must not touch Slot B", gen2RawB, slotBFile.readText())
        assertEquals(3L, OfflineSaveIntegrity.decodeEnvelopeOrNull(slotAFile.readText())!!.generation)

        // Gen 4 commits to Slot B.
        assertTrue(grantBattleCoins(repo1, 400, "atomic_alt_b4").isSuccess)
        assertEquals(4L, OfflineSaveIntegrity.decodeEnvelopeOrNull(slotBFile.readText())!!.generation)

        // Brand-new repository instance reloads authoritative Slot B (gen 4) directly from disk.
        val repoReloaded = OfflineGameRepository(
            storage = AtomicFileOfflineStorage(savesDir),
            ioDispatcher = Dispatchers.Unconfined,
        )
        assertTrue(repoReloaded.ensurePlayerInitialized().isSuccess)
        assertEquals(baseCoins + 900L, repoReloaded.observeProfile(uid).first()!!.powerCoins)
        val state = repoReloaded.currentSaveRecoveryState() as OfflineSaveRecoveryState.LoadedValidCurrent
        assertEquals(OfflineSaveSlot.B, state.slot)
        assertEquals(4L, state.generation)
    }

    @Test
    fun missingOrStaleMetadata_authoritativeHighestGenerationWins_andHealsMetadata() = runTest {
        val repo1 = OfflineGameRepository(AtomicFileOfflineStorage(savesDir), Dispatchers.Unconfined)
        assertTrue(repo1.ensurePlayerInitialized().isSuccess)
        val baseCoins = repo1.observeProfile(uid).first()!!.powerCoins
        assertTrue(grantBattleCoins(repo1, 550, "meta_heal_b1").isSuccess) // gen 2 -> Slot B

        // Delete metadata.json completely -> highest generation (Slot B gen 2) must still win and heal metadata.json!
        val metaFile = File(savesDir, AtomicFileOfflineStorage.FILE_METADATA)
        assertTrue(metaFile.delete())
        assertFalse(metaFile.exists())

        val repo2 = OfflineGameRepository(AtomicFileOfflineStorage(savesDir), Dispatchers.Unconfined)
        assertTrue(repo2.ensurePlayerInitialized().isSuccess)
        assertEquals(baseCoins + 550L, repo2.observeProfile(uid).first()!!.powerCoins)
        assertTrue(metaFile.exists())
        assertEquals("B", AtomicFileOfflineStorage(savesDir).readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT))
        assertEquals("2", AtomicFileOfflineStorage(savesDir).readKey(OfflineSaveKeys.KEY_LAST_GENERATION))
    }

    @Test
    fun checksumTamperInNewestSlot_recoversFromOlderSlot_andQuarantinesToQuarantineDir() = runTest {
        val repo1 = OfflineGameRepository(AtomicFileOfflineStorage(savesDir), Dispatchers.Unconfined)
        assertTrue(repo1.ensurePlayerInitialized().isSuccess)
        val gen1Coins = repo1.observeProfile(uid).first()!!.powerCoins
        assertTrue(grantBattleCoins(repo1, 900, "tamper_b2").isSuccess) // gen 2 -> Slot B

        // Tamper 1 character inside Slot B's payloadJson so SHA-256 fails.
        val slotBFile = File(savesDir, AtomicFileOfflineStorage.FILE_SLOT_B)
        val originalB = slotBFile.readText()
        val tamperedB = originalB.replace("OfflineRanger", "TamperedXXXXX")
        assertTrue(tamperedB != originalB)
        slotBFile.writeText(tamperedB)

        val repo2 = OfflineGameRepository(AtomicFileOfflineStorage(savesDir), Dispatchers.Unconfined)
        assertTrue(repo2.ensurePlayerInitialized().isSuccess)
        assertEquals(gen1Coins, repo2.observeProfile(uid).first()!!.powerCoins)

        val recovery = repo2.currentSaveRecoveryState()
        assertTrue(recovery is OfflineSaveRecoveryState.RecoveredFromBackup)
        val backup = recovery as OfflineSaveRecoveryState.RecoveredFromBackup
        assertEquals(OfflineSaveSlot.A, backup.recoveredSlot)
        assertEquals(1L, backup.recoveredGeneration)
        assertEquals(OfflineSaveSlot.B, backup.damagedSlot)

        val quarantineSlotB = File(
            File(savesDir, AtomicFileOfflineStorage.QUARANTINE_DIRECTORY_NAME),
            AtomicFileOfflineStorage.FILE_QUARANTINE_SLOT_B,
        )
        assertTrue(quarantineSlotB.exists())
        assertEquals(tamperedB, quarantineSlotB.readText())
    }

    @Test
    fun bothSlotsCorrupt_failsClosed_quarantinesBoth_andNeverCreatesStarterProfile() = runTest {
        val repo1 = OfflineGameRepository(AtomicFileOfflineStorage(savesDir), Dispatchers.Unconfined)
        assertTrue(repo1.ensurePlayerInitialized().isSuccess)
        assertTrue(grantBattleCoins(repo1, 300, "both_corrupt_b2").isSuccess)

        File(savesDir, AtomicFileOfflineStorage.FILE_SLOT_A).writeText("{corrupt_a")
        File(savesDir, AtomicFileOfflineStorage.FILE_SLOT_B).writeText("{corrupt_b")

        val repo2 = OfflineGameRepository(AtomicFileOfflineStorage(savesDir), Dispatchers.Unconfined)
        val res = repo2.ensurePlayerInitialized()
        assertTrue(res.isFailure)
        assertTrue(res.exceptionOrNull() is OfflineSaveCorruptionException)
        assertNull(repo2.observeProfile(uid).first())

        val qDir = File(savesDir, AtomicFileOfflineStorage.QUARANTINE_DIRECTORY_NAME)
        assertEquals("{corrupt_a", File(qDir, AtomicFileOfflineStorage.FILE_QUARANTINE_SLOT_A).readText())
        assertEquals("{corrupt_b", File(qDir, AtomicFileOfflineStorage.FILE_QUARANTINE_SLOT_B).readText())
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 2. Interrupted Write Rollback & Read-Back Verification Failure
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    fun interruptedAtomicWrite_andReadBackFailure_preserveLastValidSlotIntact() = runTest {
        val faultyIo = FaultyAtomicFileIo()
        val storage = AtomicFileOfflineStorage(savesDir, faultyIo)
        val repo = OfflineGameRepository(storage = storage, ioDispatcher = Dispatchers.Unconfined)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val initialCoins = repo.observeProfile(uid).first()!!.powerCoins

        // 1. Simulate interrupted write to Slot B -> fails with OfflineSaveWriteException, Slot A untouched.
        faultyIo.failWritePredicate = { it.name == AtomicFileOfflineStorage.FILE_SLOT_B }
        val writeFail = grantBattleCoins(repo, 500, "interrupted_write_b2")
        assertTrue(writeFail.isFailure)
        assertTrue(writeFail.exceptionOrNull() is OfflineSaveWriteException)
        assertEquals(initialCoins, repo.observeProfile(uid).first()!!.powerCoins)
        assertFalse(File(savesDir, AtomicFileOfflineStorage.FILE_SLOT_B).exists())

        // 2. Simulate disk silently writing truncated bytes to Slot B -> mandatory read-back catches it and fails closed!
        faultyIo.failWritePredicate = null
        faultyIo.tamperReadBackPredicate = null
        val corruptingIo = object : AtomicFileIo by AndroidAtomicFileIo {
            override fun writeTextAtomic(file: File, content: String) {
                if (file.name == AtomicFileOfflineStorage.FILE_SLOT_B) {
                    AndroidAtomicFileIo.writeTextAtomic(file, "{truncated_disk_write_slot_b")
                } else {
                    AndroidAtomicFileIo.writeTextAtomic(file, content)
                }
            }
        }
        val repoWithCorruptDisk = OfflineGameRepository(
            storage = AtomicFileOfflineStorage(savesDir, corruptingIo),
            ioDispatcher = Dispatchers.Unconfined,
        )
        assertTrue(repoWithCorruptDisk.ensurePlayerInitialized().isSuccess)
        val readBackFail = grantBattleCoins(repoWithCorruptDisk, 500, "readback_fail_b2")
        assertTrue(readBackFail.isFailure)
        assertTrue(readBackFail.exceptionOrNull() is OfflineSaveWriteException)
        assertEquals(initialCoins, repoWithCorruptDisk.observeProfile(uid).first()!!.powerCoins)

        // 3. Clean reload preserves authoritative Slot A (650 coins) and quarantines the damaged Slot B!
        val reloaded = OfflineGameRepository(AtomicFileOfflineStorage(savesDir), Dispatchers.Unconfined)
        assertTrue(reloaded.ensurePlayerInitialized().isSuccess)
        assertEquals(initialCoins, reloaded.observeProfile(uid).first()!!.powerCoins)
        val reloadedState = reloaded.currentSaveRecoveryState() as OfflineSaveRecoveryState.LoadedValidCurrent
        assertEquals(OfflineSaveSlot.A, reloadedState.slot)
        assertTrue(reloadedState.olderSlotWasCorrupt)
        val quarantineB = File(
            File(savesDir, AtomicFileOfflineStorage.QUARANTINE_DIRECTORY_NAME),
            AtomicFileOfflineStorage.FILE_QUARANTINE_SLOT_B,
        )
        assertTrue(quarantineB.exists())
        assertEquals("{truncated_disk_write_slot_b", quarantineB.readText())
    }

    @Test
    fun unreadableExistingFile_failsClosedInsteadOfCreatingStarterProfile() = runTest {
        val repo1 = OfflineGameRepository(AtomicFileOfflineStorage(savesDir), Dispatchers.Unconfined)
        assertTrue(repo1.ensurePlayerInitialized().isSuccess)

        val faultyIo = FaultyAtomicFileIo().apply {
            failReadPredicate = { it.name == AtomicFileOfflineStorage.FILE_SLOT_A }
        }
        val repo2 = OfflineGameRepository(AtomicFileOfflineStorage(savesDir, faultyIo), Dispatchers.Unconfined)
        val res = repo2.ensurePlayerInitialized()
        assertTrue("Unreadable existing slot file must fail closed, never create starter profile", res.isFailure)
        assertTrue(res.exceptionOrNull() is IOException)
        assertNull(repo2.observeProfile(uid).first())
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 3. Safe Non-Destructive Legacy SharedPreferences -> AtomicFile Migration
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    fun legacyMigration_bothSlots_migratesVerifiesRetainsLegacyAndIsIdempotent() = runTest {
        // Seed existing pre-Phase-1F-2 player save in SharedPreferences ("ranger_saga_offline_save_v1").
        val legacyPrefsStorage = SharedPreferencesOfflineStorage(context)
        val legacyRepo = OfflineGameRepository(legacyPrefsStorage, Dispatchers.Unconfined)
        assertTrue(legacyRepo.ensurePlayerInitialized().isSuccess)
        assertTrue(grantBattleCoins(legacyRepo, 1250, "legacy_dual_b2").isSuccess) // gen 2 -> Slot B
        assertTrue(grantBattleCoins(legacyRepo, 750, "legacy_dual_b3").isSuccess) // gen 3 -> Slot A
        val expectedCoins = legacyRepo.observeProfile(uid).first()!!.powerCoins

        val legacyPrefs = context.getSharedPreferences(OfflineSaveKeys.PREFS_NAME, Context.MODE_PRIVATE)
        val legacyBefore = LinkedHashMap<String, Any?>(legacyPrefs.all)
        assertNotNull(legacyBefore[OfflineSaveKeys.KEY_SLOT_A])
        assertNotNull(legacyBefore[OfflineSaveKeys.KEY_SLOT_B])

        // First launch on Phase 1F-2 via production constructor OfflineGameRepository(context)!
        val legacyOpenCount = AtomicInteger(0)
        val migratedRepo = OfflineGameRepository(
            storage = AtomicFileOfflineStorage(context),
            ioDispatcher = Dispatchers.Unconfined,
            legacyMigrationSourceProvider = {
                legacyOpenCount.incrementAndGet()
                SharedPreferencesOfflineStorage(context)
            },
        )
        assertTrue(migratedRepo.ensurePlayerInitialized().isSuccess)
        assertEquals(1, legacyOpenCount.get())
        assertEquals(expectedCoins, migratedRepo.observeProfile(uid).first()!!.powerCoins)
        assertTrue(SecureRewardClaimEngine.isBattleRewardRecorded(migratedRepo.observeProfile(uid).first()!!, "legacy_dual_b2"))
        assertTrue(SecureRewardClaimEngine.isBattleRewardRecorded(migratedRepo.observeProfile(uid).first()!!, "legacy_dual_b3"))

        val recovery = migratedRepo.currentSaveRecoveryState() as OfflineSaveRecoveryState.LoadedValidCurrent
        assertTrue(recovery.migratedFromLegacy)
        assertEquals(OfflineSaveSlot.A, recovery.slot)
        assertEquals(3L, recovery.generation)

        // Verify completion marker & files exist on disk.
        val marker = AtomicFileOfflineStorage(context).readMigrationMarker()
        assertNotNull(marker)
        assertEquals(OfflineSaveMigrationMarker.STATUS_COMPLETED, marker!!.status)
        assertEquals("A", marker.authoritativeSlot)
        assertEquals(3L, marker.authoritativeGeneration)
        assertTrue(marker.legacyRetained)

        // Make a brand-new post-migration save (gen 4 -> Slot B).
        assertTrue(grantBattleCoins(migratedRepo, 500, "post_mig_b4").isSuccess)

        // Legacy SharedPreferences MUST remain 100% untouched byte-for-byte!
        assertEquals(legacyBefore, LinkedHashMap<String, Any?>(legacyPrefs.all))

        // Second launch (app restart): idempotent — NEVER opens legacy SharedPreferences again!
        val restartRepo = OfflineGameRepository(
            storage = AtomicFileOfflineStorage(context),
            ioDispatcher = Dispatchers.Unconfined,
            legacyMigrationSourceProvider = {
                legacyOpenCount.incrementAndGet()
                SharedPreferencesOfflineStorage(context)
            },
        )
        assertTrue(restartRepo.ensurePlayerInitialized().isSuccess)
        assertEquals("Post-migration restarts must never reopen legacy prefs", 1, legacyOpenCount.get())
        assertEquals(expectedCoins + 500L, restartRepo.observeProfile(uid).first()!!.powerCoins)
    }

    @Test
    fun legacyMigration_onlySlotA_onlySlotB_v1Payload_andMissingMetadata_allSucceedSafely() = runTest {
        val prefs = context.getSharedPreferences(OfflineSaveKeys.PREFS_NAME, Context.MODE_PRIVATE)

        // Sub-case A: Only Slot A exists + metadata missing.
        run {
            val seed = SharedPreferencesOfflineStorage(context)
            val seedRepo = OfflineGameRepository(seed, Dispatchers.Unconfined)
            assertTrue(seedRepo.ensurePlayerInitialized().isSuccess)
            val expectedCoins = seedRepo.observeProfile(uid).first()!!.powerCoins
            assertTrue(prefs.edit().remove(OfflineSaveKeys.KEY_ACTIVE_SLOT).remove(OfflineSaveKeys.KEY_LAST_GENERATION).commit())

            val repo = OfflineGameRepository(context)
            assertTrue(repo.ensurePlayerInitialized().isSuccess)
            assertEquals(expectedCoins, repo.observeProfile(uid).first()!!.powerCoins)
        }

        // Sub-case B: Only Slot B exists + stale metadata pointing to A.
        setUp()
        run {
            val seed = SharedPreferencesOfflineStorage(context)
            val seedRepo = OfflineGameRepository(seed, Dispatchers.Unconfined)
            assertTrue(seedRepo.ensurePlayerInitialized().isSuccess)
            assertTrue(grantBattleCoins(seedRepo, 444, "slot_b_only").isSuccess) // gen 2 -> Slot B
            val expectedCoins = seedRepo.observeProfile(uid).first()!!.powerCoins
            assertTrue(
                prefs.edit()
                    .remove(OfflineSaveKeys.KEY_SLOT_A)
                    .putString(OfflineSaveKeys.KEY_ACTIVE_SLOT, "A")
                    .putString(OfflineSaveKeys.KEY_LAST_GENERATION, "1")
                    .commit(),
            )

            val repo = OfflineGameRepository(context)
            assertTrue(repo.ensurePlayerInitialized().isSuccess)
            assertEquals(expectedCoins, repo.observeProfile(uid).first()!!.powerCoins)
            assertEquals("B", AtomicFileOfflineStorage(context).readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT))
        }

        // Sub-case C: Legacy v1 single-payload `offline_save_payload` only.
        setUp()
        run {
            val mem = InMemoryOfflineStorage()
            val seedRepo = OfflineGameRepository(mem)
            assertTrue(seedRepo.ensurePlayerInitialized().isSuccess)
            assertTrue(grantBattleCoins(seedRepo, 777, "v1_mig_b1").isSuccess)
            val expectedCoins = seedRepo.observeProfile(uid).first()!!.powerCoins
            val rawV1 = requireNotNull(mem.readStateJson())
            assertTrue(prefs.edit().putString(OfflineSaveKeys.KEY_SAVE_JSON, rawV1).commit())

            val repo = OfflineGameRepository(context)
            assertTrue(repo.ensurePlayerInitialized().isSuccess)
            assertEquals(expectedCoins, repo.observeProfile(uid).first()!!.powerCoins)
            assertEquals(rawV1, prefs.getString(OfflineSaveKeys.KEY_SAVE_JSON, null)) // Retained!
        }
    }

    @Test
    fun legacyMigration_interruptedBeforeFileCommit_andAfterFileCommitBeforeMarker_bothRecoverSafely() = runTest {
        // Seed legacy save (gen 2 in Slot B, gen 1 in Slot A).
        val legacyRepo = OfflineGameRepository(SharedPreferencesOfflineStorage(context), Dispatchers.Unconfined)
        assertTrue(legacyRepo.ensurePlayerInitialized().isSuccess)
        assertTrue(grantBattleCoins(legacyRepo, 888, "interrupt_mig_b2").isSuccess)
        val expectedCoins = legacyRepo.observeProfile(uid).first()!!.powerCoins
        val legacyPrefs = context.getSharedPreferences(OfflineSaveKeys.PREFS_NAME, Context.MODE_PRIVATE)
        val legacySnapshot = LinkedHashMap<String, Any?>(legacyPrefs.all)

        // 1. Interrupt BEFORE Slot A commits -> throws OfflineSaveMigrationException, legacy untouched.
        val faultyIo = FaultyAtomicFileIo().apply {
            failWritePredicate = { it.name == AtomicFileOfflineStorage.FILE_SLOT_A }
        }
        val attempt1 = OfflineGameRepository(
            storage = AtomicFileOfflineStorage(savesDir, faultyIo),
            ioDispatcher = Dispatchers.Unconfined,
            legacyMigrationSourceProvider = { SharedPreferencesOfflineStorage(context) },
        )
        val res1 = attempt1.ensurePlayerInitialized()
        assertTrue(res1.isFailure)
        assertTrue(res1.exceptionOrNull() is OfflineSaveMigrationException)
        assertNull(AtomicFileOfflineStorage(savesDir).readMigrationMarker())
        assertEquals(legacySnapshot, LinkedHashMap<String, Any?>(legacyPrefs.all))

        // 2. Interrupt AFTER Slot A, Slot B, and metadata commit, but BEFORE migration_state.json commits!
        faultyIo.failWritePredicate = { it.name == AtomicFileOfflineStorage.FILE_MIGRATION_STATE }
        val attempt2 = OfflineGameRepository(
            storage = AtomicFileOfflineStorage(savesDir, faultyIo),
            ioDispatcher = Dispatchers.Unconfined,
            legacyMigrationSourceProvider = { SharedPreferencesOfflineStorage(context) },
        )
        val res2 = attempt2.ensurePlayerInitialized()
        assertTrue(res2.isFailure)
        assertTrue(res2.exceptionOrNull() is OfflineSaveMigrationException)
        assertTrue(File(savesDir, AtomicFileOfflineStorage.FILE_SLOT_A).exists())
        assertTrue(File(savesDir, AtomicFileOfflineStorage.FILE_SLOT_B).exists())
        assertNull(AtomicFileOfflineStorage(savesDir).readMigrationMarker())
        assertEquals(legacySnapshot, LinkedHashMap<String, Any?>(legacyPrefs.all))

        // 3. Next launch with healthy disk resumes idempotently, verifies reopened files, writes marker, loads full progress!
        faultyIo.failWritePredicate = null
        val attempt3 = OfflineGameRepository(
            storage = AtomicFileOfflineStorage(savesDir, faultyIo),
            ioDispatcher = Dispatchers.Unconfined,
            legacyMigrationSourceProvider = { SharedPreferencesOfflineStorage(context) },
        )
        assertTrue(attempt3.ensurePlayerInitialized().isSuccess)
        assertEquals(expectedCoins, attempt3.observeProfile(uid).first()!!.powerCoins)
        assertEquals(
            OfflineSaveMigrationMarker.STATUS_COMPLETED,
            AtomicFileOfflineStorage(savesDir).readMigrationMarker()?.status,
        )
        assertEquals(legacySnapshot, LinkedHashMap<String, Any?>(legacyPrefs.all))
    }

    @Test
    fun legacyMigration_corruptLegacy_andUnsupportedFutureVersion_failClosedWithoutStarterProfile() = runTest {
        val prefs = context.getSharedPreferences(OfflineSaveKeys.PREFS_NAME, Context.MODE_PRIVATE)

        // Sub-case A: Corrupt legacy save.
        assertTrue(prefs.edit().putString(OfflineSaveKeys.KEY_SLOT_A, "{broken_legacy_slot_a").commit())
        val corruptRepo = OfflineGameRepository(context)
        val corruptRes = corruptRepo.ensurePlayerInitialized()
        assertTrue(corruptRes.isFailure)
        assertTrue(corruptRes.exceptionOrNull() is OfflineSaveCorruptionException)
        assertNull(corruptRepo.observeProfile(uid).first())
        assertNull(AtomicFileOfflineStorage(context).readMigrationMarker())
        assertEquals("{broken_legacy_slot_a", prefs.getString(OfflineSaveKeys.KEY_SLOT_A, null))

        // Sub-case B: Unsupported future format v99 in legacy save.
        setUp()
        val futureRaw = """{"formatVersion":99,"generation":10,"slot":"A","savedAtEpochMs":1000,"checksumAlgorithm":"SHA-256","payloadSha256":"abc","payloadJson":"{}"}"""
        assertTrue(prefs.edit().putString(OfflineSaveKeys.KEY_SLOT_A, futureRaw).commit())
        val futureRepo = OfflineGameRepository(context)
        val futureRes = futureRepo.ensurePlayerInitialized()
        assertTrue(futureRes.isFailure)
        assertTrue(futureRes.exceptionOrNull() is OfflineSaveUnsupportedVersionException)
        assertNull(futureRepo.observeProfile(uid).first())
        assertNull(AtomicFileOfflineStorage(context).readMigrationMarker())
        assertEquals(futureRaw, prefs.getString(OfflineSaveKeys.KEY_SLOT_A, null))

        // Sub-case C: Unsupported future format v99 directly in AtomicFileOfflineStorage.
        setUp()
        val targetStorage = AtomicFileOfflineStorage(context)
        assertTrue(targetStorage.writeKeySync(OfflineSaveKeys.KEY_SLOT_A, futureRaw))
        val targetFutureRepo = OfflineGameRepository(targetStorage, Dispatchers.Unconfined)
        val targetFutureRes = targetFutureRepo.ensurePlayerInitialized()
        assertTrue(targetFutureRes.isFailure)
        assertTrue(targetFutureRes.exceptionOrNull() is OfflineSaveUnsupportedVersionException)
        assertEquals(futureRaw, targetStorage.readKey(OfflineSaveKeys.KEY_SLOT_A))
    }

    @Test
    fun missingMigratedFilesAfterCompletedMarker_failsClosedInsteadOfCreatingStarterProfile() = runTest {
        val legacyRepo = OfflineGameRepository(SharedPreferencesOfflineStorage(context), Dispatchers.Unconfined)
        assertTrue(legacyRepo.ensurePlayerInitialized().isSuccess)

        // Complete migration cleanly.
        val migratedRepo = OfflineGameRepository(context)
        assertTrue(migratedRepo.ensurePlayerInitialized().isSuccess)
        assertEquals(
            OfflineSaveMigrationMarker.STATUS_COMPLETED,
            AtomicFileOfflineStorage(context).readMigrationMarker()?.status,
        )

        // Simulate external deletion of slot_a.json & slot_b.json while migration_state.json remains.
        File(savesDir, AtomicFileOfflineStorage.FILE_SLOT_A).delete()
        File(savesDir, AtomicFileOfflineStorage.FILE_SLOT_B).delete()

        val restartRepo = OfflineGameRepository(context)
        val res = restartRepo.ensurePlayerInitialized()
        assertTrue("Missing migrated save files must fail closed", res.isFailure)
        assertTrue(res.exceptionOrNull() is OfflineSaveCorruptionException)
        assertNull(restartRepo.observeProfile(uid).first())
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 4. First Launch, Concurrent Saves, Session Isolation & Phase 1B Durability
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    fun firstLaunchNoSave_concurrentDispatchersIoSaves_sessionIsolation_andPhase1BIdempotency() = runBlocking {
        // 1. Clean fresh install via production constructor OfflineGameRepository(context).
        val repo = OfflineGameRepository(context)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val initialCoins = repo.observeProfile(uid).first()!!.powerCoins

        val marker = AtomicFileOfflineStorage(context).readMigrationMarker()
        assertNotNull(marker)
        assertEquals(OfflineSaveMigrationMarker.STATUS_NO_LEGACY_DATA, marker!!.status)
        assertTrue(File(savesDir, AtomicFileOfflineStorage.FILE_SLOT_A).exists())

        // 2. Session isolation stays in ranger_saga_session_prefs_v1 and never writes ranger_saga_offline_save_v1.
        assertTrue(OfflineSessionPreferences.setOfflineSessionActive(context, true))
        assertTrue(OfflineSessionPreferences.isOfflineSessionActive(context))
        val legacyPrefs = context.getSharedPreferences(OfflineSaveKeys.PREFS_NAME, Context.MODE_PRIVATE)
        assertTrue(legacyPrefs.all.isEmpty())

        // 3. Concurrent saves on real Dispatchers.IO against AtomicFileOfflineStorage.
        val jobs = (1..10).map { idx ->
            async(Dispatchers.IO) {
                grantBattleCoins(repo, 100, "concurrent_atomic_b_$idx").getOrThrow()
            }
        }
        jobs.awaitAll()
        assertEquals(initialCoins + 1000L, repo.observeProfile(uid).first()!!.powerCoins)

        // 4. Phase 1B pending reward durability + idempotency end-to-end with AtomicFileOfflineStorage.
        val pendingStorage = SharedPreferencesPendingBattleRewardStorage(context)
        val pendingStore = PendingBattleRewardStore(
            storage = pendingStorage,
            scopeKey = PendingBattleRewardStore.scopeKeyFor(uid, isOfflineMode = true),
            ioDispatcher = Dispatchers.Unconfined,
        )
        val coordinator = BattleRewardPersistenceCoordinator(
            store = pendingStore,
            executePersist = { rec, _ ->
                val p = repo.observeProfile(uid).first()!!
                if (SecureRewardClaimEngine.isBattleRewardRecorded(p, rec.battleInstanceId)) {
                    BattleRewardPersistenceOutcome.AlreadyRecorded(rec.battleInstanceId)
                } else {
                    val m = rec.payload as PendingBattleRewardPayload.MissionReward
                    grantBattleCoins(repo, m.coinsDelta, rec.battleInstanceId).getOrThrow()
                    BattleRewardPersistenceOutcome.Recorded(rec.battleInstanceId)
                }
            },
        )
        val rewardRecord = PendingBattleRewardRecord(
            battleInstanceId = "phase1f2_p1b_battle_1",
            userId = uid,
            isOfflineScope = true,
            createdAtMs = 1_700_000_000_000L,
            payload = PendingBattleRewardPayload.MissionReward(
                coinsDelta = 350,
                crystalsDelta = 0,
                keysDelta = 0,
                passXpDelta = 0,
                alloysDelta = 0,
                coresDelta = 0,
                playerXpDelta = 0,
                isBattleVictory = true,
            ),
        )
        val firstOutcome = coordinator.submitAndPersist(rewardRecord, repo.observeProfile(uid).first()!!)
        assertTrue(firstOutcome is BattleRewardPersistenceOutcome.Recorded)
        val replayOutcome = coordinator.submitAndPersist(rewardRecord, repo.observeProfile(uid).first()!!)
        assertTrue(replayOutcome is BattleRewardPersistenceOutcome.AlreadyRecorded)

        // 5. Full process restart reloads exact final balance from AtomicFileOfflineStorage!
        val restartedRepo = OfflineGameRepository(context)
        assertTrue(restartedRepo.ensurePlayerInitialized().isSuccess)
        assertEquals(initialCoins + 1350L, restartedRepo.observeProfile(uid).first()!!.powerCoins)
    }
}
