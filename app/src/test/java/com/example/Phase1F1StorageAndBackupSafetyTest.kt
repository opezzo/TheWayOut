package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.BattleRewardPersistenceCoordinator
import com.example.data.BattleRewardPersistenceOutcome
import com.example.data.InMemoryOfflineStorage
import com.example.data.InMemoryPendingBattleRewardStorage
import com.example.data.OfflineGameRepository
import com.example.data.OfflineSaveEnvelope
import com.example.data.OfflineSaveIntegrity
import com.example.data.OfflineSaveKeys
import com.example.data.OfflineSessionPreferences
import com.example.data.PendingBattleRewardPayload
import com.example.data.PendingBattleRewardQueueCorruptException
import com.example.data.PendingBattleRewardQueueHealth
import com.example.data.PendingBattleRewardRecord
import com.example.data.PendingBattleRewardStorage
import com.example.data.PendingBattleRewardStore
import com.example.data.SessionPrefsBackend
import com.example.data.SharedPreferencesOfflineStorage
import com.example.data.SharedPreferencesPendingBattleRewardStorage
import com.example.model.MasterId
import com.example.model.PlayerProfile
import com.example.model.SecureRewardClaimEngine
import com.example.model.StoryDifficulty
import com.example.model.TerraVentureCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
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
import java.util.concurrent.atomic.AtomicInteger
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Phase 1F-1 Storage & Backup Safety Regression and Compatibility Suite.
 *
 * Covers:
 * 1. Android Auto Backup & D2D exclusion rules (API 31+ data_extraction_rules.xml & API 24-30 backup_rules.xml).
 * 2. Offline session isolation & one-time read-only legacy compatibility migration (all scenarios).
 * 3. Pending battle reward offline/cloud storage split & legacy offline key migration.
 * 4. Pending battle reward corruption quarantine, conservative partial recovery, and overwrite prevention.
 * 5. Pending battle reward write failure, markAttemptFailed failure, and removeResolved rollback + idempotency.
 * 6. Offline claimedRewardLedger growth beyond 380 entries across Master Challenge & Master Reward claims.
 * 7. End-to-end compatibility with existing dual-slot v2 SHA-256 saves and Phase 1A/1D protections.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase1F1StorageAndBackupSafetyTest {

    private lateinit var context: Context
    private val uid = OfflineGameRepository.OFFLINE_USER_ID
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(OfflineSaveKeys.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences(OfflineSessionPreferences.SESSION_PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences(SharedPreferencesPendingBattleRewardStorage.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences(SharedPreferencesPendingBattleRewardStorage.OFFLINE_PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 1. Android Backup & D2D XML Policy Validation
    // ─────────────────────────────────────────────────────────────────────────

    private fun resolveMainFile(relativePath: String): File {
        val candidates = listOf(
            File("src/main/$relativePath"),
            File("app/src/main/$relativePath"),
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("Could not locate $relativePath from cwd=${File(".").absolutePath}")
    }

    private fun parseExcludeRules(xmlFile: File, sectionTag: String): Set<Pair<String, String>> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xmlFile)
        val sections = doc.getElementsByTagName(sectionTag)
        assertEquals("Expected exactly one <$sectionTag> in ${xmlFile.name}", 1, sections.length)
        val section = sections.item(0)
        val result = LinkedHashSet<Pair<String, String>>()
        val children = section.childNodes
        for (i in 0 until children.length) {
            val node = children.item(i)
            if (node.nodeName == "exclude") {
                val attrs = node.attributes
                val domain = attrs.getNamedItem("domain")?.nodeValue.orEmpty()
                val path = attrs.getNamedItem("path")?.nodeValue.orEmpty()
                assertFalse("Android backup XML paths must not contain wildcards (*): $path", path.contains("*"))
                result.add(domain to path)
            }
        }
        return result
    }

    @Test
    fun backupRules_and_dataExtractionRules_align_and_exclude_offline_storage_without_dropping_cloud_pending_rewards() {
        val manifestFile = resolveMainFile("AndroidManifest.xml")
        val manifestText = manifestFile.readText()
        assertTrue("allowBackup must remain true", manifestText.contains("""android:allowBackup="true""""))
        assertTrue(manifestText.contains("""android:dataExtractionRules="@xml/data_extraction_rules""""))
        assertTrue(manifestText.contains("""android:fullBackupContent="@xml/backup_rules""""))

        val expectedExclusions = setOf(
            "sharedpref" to "${OfflineSaveKeys.PREFS_NAME}.xml",
            "sharedpref" to "${OfflineSessionPreferences.SESSION_PREFS_NAME}.xml",
            "sharedpref" to "${SharedPreferencesPendingBattleRewardStorage.OFFLINE_PREFS_NAME}.xml",
            "file" to "ranger_saga_saves",
        )

        val dataExtractionFile = resolveMainFile("res/xml/data_extraction_rules.xml")
        val backupRulesFile = resolveMainFile("res/xml/backup_rules.xml")

        val cloudBackupExcludes = parseExcludeRules(dataExtractionFile, "cloud-backup")
        val deviceTransferExcludes = parseExcludeRules(dataExtractionFile, "device-transfer")
        val legacyFullBackupExcludes = parseExcludeRules(backupRulesFile, "full-backup-content")

        assertEquals(expectedExclusions, cloudBackupExcludes)
        assertEquals(expectedExclusions, deviceTransferExcludes)
        assertEquals(expectedExclusions, legacyFullBackupExcludes)

        // Cloud-scoped pending battle rewards MUST NOT be excluded from backup/D2D.
        val cloudPendingPref = "sharedpref" to "${SharedPreferencesPendingBattleRewardStorage.PREFS_NAME}.xml"
        assertFalse(cloudBackupExcludes.contains(cloudPendingPref))
        assertFalse(deviceTransferExcludes.contains(cloudPendingPref))
        assertFalse(legacyFullBackupExcludes.contains(cloudPendingPref))
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 2. Offline Session Isolation & Migration Compatibility
    // ─────────────────────────────────────────────────────────────────────────

    private class FakeSessionBackend(
        initial: Map<String, Boolean> = emptyMap(),
        var failCommits: Boolean = false,
    ) : SessionPrefsBackend {
        val data = LinkedHashMap<String, Boolean>(initial)
        var writeCalls: Int = 0
            private set

        override fun contains(key: String): Boolean = data.containsKey(key)

        override fun getBoolean(key: String, defaultValue: Boolean): Boolean = data[key] ?: defaultValue

        override fun putBooleansSync(values: Map<String, Boolean>): Boolean {
            writeCalls++
            if (failCommits) return false
            data.putAll(values)
            return true
        }
    }

    @Test
    fun sessionMigration_firstLaunchWithOnlyLegacyTrue_migratesOnceWithoutTouchingLegacy() {
        val sessionBackend = FakeSessionBackend()
        val legacyBackend = FakeSessionBackend(
            mapOf(OfflineSessionPreferences.KEY_OFFLINE_SESSION_ACTIVE to true),
        )
        val legacyAccessCount = AtomicInteger(0)
        val prefs = OfflineSessionPreferences(
            sessionBackend = sessionBackend,
            legacyBackendProvider = {
                legacyAccessCount.incrementAndGet()
                legacyBackend
            },
        )

        // First read migrates legacy true -> new store.
        assertTrue(prefs.isOfflineSessionActive())
        assertEquals(1, legacyAccessCount.get())
        assertEquals(0, legacyBackend.writeCalls) // Legacy file is NEVER written/mutated!
        assertEquals(true, sessionBackend.data[OfflineSessionPreferences.KEY_OFFLINE_SESSION_ACTIVE])
        assertEquals(true, sessionBackend.data[OfflineSessionPreferences.KEY_MIGRATION_COMPLETED])

        // Repeated startups NEVER open or read the legacy save prefs file again!
        assertTrue(prefs.isOfflineSessionActive())
        assertTrue(prefs.isOfflineSessionActive())
        assertEquals(1, legacyAccessCount.get())
    }

    @Test
    fun sessionMigration_firstLaunchWithOnlyLegacyFalse_preservesFalseAndStopsTouchingLegacy() {
        val sessionBackend = FakeSessionBackend()
        val legacyBackend = FakeSessionBackend(
            mapOf(OfflineSessionPreferences.KEY_OFFLINE_SESSION_ACTIVE to false),
        )
        val legacyAccessCount = AtomicInteger(0)
        val prefs = OfflineSessionPreferences(
            sessionBackend = sessionBackend,
            legacyBackendProvider = {
                legacyAccessCount.incrementAndGet()
                legacyBackend
            },
        )

        assertFalse(prefs.isOfflineSessionActive())
        assertEquals(1, legacyAccessCount.get())
        assertEquals(0, legacyBackend.writeCalls)
        assertEquals(false, sessionBackend.data[OfflineSessionPreferences.KEY_OFFLINE_SESSION_ACTIVE])

        assertFalse(prefs.isOfflineSessionActive())
        assertEquals(1, legacyAccessCount.get())
    }

    @Test
    fun sessionMigration_existingNewSessionPreferenceTakesPrecedenceOverLegacy() {
        val legacyAccessCount = AtomicInteger(0)
        val legacyBackend = FakeSessionBackend(
            mapOf(OfflineSessionPreferences.KEY_OFFLINE_SESSION_ACTIVE to true),
        )
        val sessionBackend = FakeSessionBackend(
            mapOf(OfflineSessionPreferences.KEY_OFFLINE_SESSION_ACTIVE to false),
        )
        val prefs = OfflineSessionPreferences(
            sessionBackend = sessionBackend,
            legacyBackendProvider = {
                legacyAccessCount.incrementAndGet()
                legacyBackend
            },
        )

        // New preference (false) wins over legacy (true), and legacy is NEVER even opened!
        assertFalse(prefs.isOfflineSessionActive())
        assertEquals(0, legacyAccessCount.get())
    }

    @Test
    fun sessionMigration_missingLegacyKey_defaultsToFalseAndDoesNotReopenLegacy() {
        val legacyAccessCount = AtomicInteger(0)
        val sessionBackend = FakeSessionBackend()
        val legacyBackend = FakeSessionBackend()
        val prefs = OfflineSessionPreferences(
            sessionBackend = sessionBackend,
            legacyBackendProvider = {
                legacyAccessCount.incrementAndGet()
                legacyBackend
            },
        )

        assertFalse(prefs.isOfflineSessionActive())
        assertEquals(1, legacyAccessCount.get())
        assertEquals(0, legacyBackend.writeCalls)

        assertFalse(prefs.isOfflineSessionActive())
        assertEquals(1, legacyAccessCount.get())
    }

    @Test
    fun sessionMigration_interruptedCommitFailure_returnsLegacyValueWithoutCorruptingAndRetriesLater() {
        val legacyAccessCount = AtomicInteger(0)
        val sessionBackend = FakeSessionBackend(failCommits = true)
        val legacyBackend = FakeSessionBackend(
            mapOf(OfflineSessionPreferences.KEY_OFFLINE_SESSION_ACTIVE to true),
        )
        val prefs = OfflineSessionPreferences(
            sessionBackend = sessionBackend,
            legacyBackendProvider = {
                legacyAccessCount.incrementAndGet()
                legacyBackend
            },
        )

        // Commit fails on startup -> still returns legacy true safely without mutating legacy!
        assertTrue(prefs.isOfflineSessionActive())
        assertEquals(1, legacyAccessCount.get())
        assertEquals(0, legacyBackend.writeCalls)
        assertFalse(sessionBackend.contains(OfflineSessionPreferences.KEY_OFFLINE_SESSION_ACTIVE))

        // Storage recovers -> next read completes migration cleanly and stops reading legacy.
        sessionBackend.failCommits = false
        assertTrue(prefs.isOfflineSessionActive())
        assertEquals(2, legacyAccessCount.get())
        assertEquals(true, sessionBackend.data[OfflineSessionPreferences.KEY_OFFLINE_SESSION_ACTIVE])

        assertTrue(prefs.isOfflineSessionActive())
        assertEquals(2, legacyAccessCount.get())
    }

    @Test
    fun sessionIsolation_realSharedPreferences_preservesSaveSlotsChecksumsAndGenerationsByteForByte() = runTest {
        // 1. Create a real dual-slot v2 offline save in ranger_saga_offline_save_v1.
        val storage = SharedPreferencesOfflineStorage(context)
        val repo = OfflineGameRepository(storage = storage, ioDispatcher = Dispatchers.Unconfined)
        repo.ensurePlayerInitialized().getOrThrow()
        val p0 = repo.observeProfile(uid).first()!!
        repo.recordBattleRewards(
            profile = p0,
            coinsDelta = 750,
            crystalsDelta = 25,
            keysDelta = 0,
            passXpDelta = 50,
            alloysDelta = 0,
            coresDelta = 0,
            playerXpDelta = 100,
            shardTargetId = null,
            shardAmount = 0,
            isZordShard = false,
            isMissionVictory = true,
            isBattleVictory = true,
            missionId = "m1",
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
            performanceScore = 95,
            protectedAllyHpPct = null,
            usedModeChange = false,
            secondaryShardTargetId = null,
            secondaryShardAmount = 0,
            secondaryIsZordShard = false,
            battleInstanceId = "session_compat_b1",
        ).getOrThrow()

        // Seed legacy offline_session_active = true directly in ranger_saga_offline_save_v1.
        val legacySavePrefs = context.getSharedPreferences(OfflineSaveKeys.PREFS_NAME, Context.MODE_PRIVATE)
        assertTrue(legacySavePrefs.edit().putBoolean(OfflineSaveKeys.KEY_OFFLINE_SESSION_ACTIVE, true).commit())

        // Capture exact pre-migration snapshot of ALL keys in ranger_saga_offline_save_v1.
        val beforeAllEntries = LinkedHashMap<String, Any?>(legacySavePrefs.all)
        assertNotNull(beforeAllEntries[OfflineSaveKeys.KEY_SLOT_A])
        assertNotNull(beforeAllEntries[OfflineSaveKeys.KEY_SLOT_B])

        // 2. Migrate & toggle offline session via both OfflineSessionPreferences and legacy facade.
        assertTrue(OfflineSessionPreferences.isOfflineSessionActive(context))
        assertTrue(SharedPreferencesOfflineStorage.isOfflineSessionActive(context))

        val dedicatedPrefs = context.getSharedPreferences(
            OfflineSessionPreferences.SESSION_PREFS_NAME,
            Context.MODE_PRIVATE,
        )
        assertTrue(dedicatedPrefs.getBoolean(OfflineSessionPreferences.KEY_OFFLINE_SESSION_ACTIVE, false))

        assertTrue(OfflineSessionPreferences.setOfflineSessionActive(context, false))
        assertFalse(OfflineSessionPreferences.isOfflineSessionActive(context))
        assertFalse(SharedPreferencesOfflineStorage.isOfflineSessionActive(context))

        SharedPreferencesOfflineStorage.setOfflineSessionActive(context, true)
        assertTrue(OfflineSessionPreferences.isOfflineSessionActive(context))

        // 3. Assert ranger_saga_offline_save_v1 was NOT modified in any way (Slot A, Slot B, generation, checksums, legacy key)!
        val afterAllEntries = LinkedHashMap<String, Any?>(legacySavePrefs.all)
        assertEquals(beforeAllEntries, afterAllEntries)

        // 4. Reload a brand-new OfflineGameRepository and confirm full progress intact with zero starter overwrite!
        val repoReloaded = OfflineGameRepository(
            storage = SharedPreferencesOfflineStorage(context),
            ioDispatcher = Dispatchers.Unconfined,
        )
        repoReloaded.ensurePlayerInitialized().getOrThrow()
        val reloadedProfile = repoReloaded.observeProfile(uid).first()!!
        assertEquals(p0.powerCoins + 750L, reloadedProfile.powerCoins)
        assertTrue(SecureRewardClaimEngine.isBattleRewardRecorded(reloadedProfile, "session_compat_b1"))
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 3. Pending Battle Reward Offline vs Cloud Split & Compatibility Migration
    // ─────────────────────────────────────────────────────────────────────────

    private fun samplePendingRecord(
        battleId: String,
        userId: String = uid,
        isOfflineScope: Boolean = true,
        coins: Int = 250,
    ): PendingBattleRewardRecord = PendingBattleRewardRecord(
        battleInstanceId = battleId,
        userId = userId,
        isOfflineScope = isOfflineScope,
        createdAtMs = 1_700_000_000_000L,
        payload = PendingBattleRewardPayload.MissionReward(
            coinsDelta = coins,
            crystalsDelta = 10,
            keysDelta = 0,
            passXpDelta = 20,
            alloysDelta = 0,
            coresDelta = 0,
            playerXpDelta = 50,
            isMissionVictory = true,
            isBattleVictory = true,
        ),
    )

    @Test
    fun pendingRewardStorage_splitsOfflineAndCloudScopes_andSafelyMigratesLegacyOfflineQueue() = runTest {
        val offlineScope = PendingBattleRewardStore.scopeKeyFor(uid, isOfflineMode = true)
        val cloudScope = PendingBattleRewardStore.scopeKeyFor("cloud_user_42", isOfflineMode = false)

        val cloudPrefs = context.getSharedPreferences(
            SharedPreferencesPendingBattleRewardStorage.PREFS_NAME,
            Context.MODE_PRIVATE,
        )
        val offlinePrefs = context.getSharedPreferences(
            SharedPreferencesPendingBattleRewardStorage.OFFLINE_PREFS_NAME,
            Context.MODE_PRIVATE,
        )

        // Seed pre-Phase-1F-1 legacy state: BOTH an offline queue and a cloud queue inside the old shared file.
        val legacyOfflineRec = samplePendingRecord("legacy_offline_b1", userId = uid, isOfflineScope = true)
        val legacyCloudRec = samplePendingRecord("legacy_cloud_b1", userId = "cloud_user_42", isOfflineScope = false)
        val offlineRaw = """{"version":1,"records":[${json.encodeToString(legacyOfflineRec)}]}"""
        val cloudRaw = """{"version":1,"records":[${json.encodeToString(legacyCloudRec)}]}"""

        assertTrue(
            cloudPrefs.edit()
                .putString(SharedPreferencesPendingBattleRewardStorage.keyForScope(offlineScope), offlineRaw)
                .putString(SharedPreferencesPendingBattleRewardStorage.keyForScope(cloudScope), cloudRaw)
                .commit(),
        )

        val storage = SharedPreferencesPendingBattleRewardStorage(context)

        // Reading offline scope migrates legacy offline key into ranger_saga_offline_pending_battle_rewards_v1
        // and removes ONLY the offline key from ranger_saga_pending_battle_rewards_v1.
        val offlineStore = PendingBattleRewardStore(storage, offlineScope, Dispatchers.Unconfined)
        val offlinePending = offlineStore.listPending()
        assertEquals(listOf("legacy_offline_b1"), offlinePending.map { it.battleInstanceId })

        assertNotNull(offlinePrefs.getString(SharedPreferencesPendingBattleRewardStorage.keyForScope(offlineScope), null))
        assertNull(cloudPrefs.getString(SharedPreferencesPendingBattleRewardStorage.keyForScope(offlineScope), null))

        // Cloud scope stays intact in ranger_saga_pending_battle_rewards_v1 (backup-eligible!).
        assertNotNull(cloudPrefs.getString(SharedPreferencesPendingBattleRewardStorage.keyForScope(cloudScope), null))
        val cloudStore = PendingBattleRewardStore(storage, cloudScope, Dispatchers.Unconfined)
        assertEquals(listOf("legacy_cloud_b1"), cloudStore.listPending().map { it.battleInstanceId })
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 4. Pending Battle Reward Queue Corruption, Quarantine & Overwrite Protection
    // ─────────────────────────────────────────────────────────────────────────

    private class FaultyPendingRewardStorage : InMemoryPendingBattleRewardStorage() {
        var failWrites: Boolean = false
        var failQuarantineWrites: Boolean = false
        var failWriteOnCallNumber: Int? = null
        private var writeAttempts = 0

        override fun writeQueueJson(scopeKey: String, json: String): Boolean {
            writeAttempts++
            if (failWrites || failWriteOnCallNumber == writeAttempts) return false
            return super.writeQueueJson(scopeKey, json)
        }

        override fun writeQuarantinedQueueJson(
            scopeKey: String,
            rawCorruptJson: String,
            reason: String,
        ): Boolean {
            if (failQuarantineWrites) return false
            return super.writeQuarantinedQueueJson(scopeKey, rawCorruptJson, reason)
        }
    }

    @Test
    fun corruptPendingQueue_isQuarantined_surfacesTypedError_andNeverSilentlyBecomesHealthyEmpty() = runTest {
        val storage = InMemoryPendingBattleRewardStorage()
        val scope = "offline_corrupt_test"
        val corruptRaw = """{"version":1,"records":[{"battleInstanceId":"b1", TRUNCATED"""
        storage.writeQueueJson(scope, corruptRaw)

        val store = PendingBattleRewardStore(storage, scope, Dispatchers.Unconfined)
        val coordinator = BattleRewardPersistenceCoordinator(
            store = store,
            executePersist = { _, _ -> error("Should not execute on unparseable queue") },
        )

        // drainPending surfaces RetryRequired instead of silent emptyList().
        val drainOutcomes = coordinator.drainPending(PlayerProfile())
        assertEquals(1, drainOutcomes.size)
        val outcome = drainOutcomes.first()
        assertTrue(outcome is BattleRewardPersistenceOutcome.RetryRequired)
        assertEquals(BattleRewardPersistenceCoordinator.CORRUPT_QUEUE_SENTINEL_ID, outcome.battleInstanceId)

        // Health is Corrupted and original raw payload is safely preserved in quarantine!
        val health = store.queueHealth.value
        assertTrue(health is PendingBattleRewardQueueHealth.Corrupted)
        assertTrue((health as PendingBattleRewardQueueHealth.Corrupted).quarantined)
        assertEquals(corruptRaw, storage.readQuarantinedQueueJson(scope))

        // listPendingOrThrow surfaces typed PendingBattleRewardQueueCorruptException.
        var threwTyped = false
        try {
            store.listPendingOrThrow()
        } catch (e: PendingBattleRewardQueueCorruptException) {
            threwTyped = true
            assertEquals(scope, e.scopeKey)
            assertTrue(e.quarantined)
        }
        assertTrue("Expected PendingBattleRewardQueueCorruptException", threwTyped)
    }

    @Test
    fun corruptPendingQueue_partialRecovery_recoversValidRecordAndQuarantinesOriginalPayload() = runTest {
        val storage = InMemoryPendingBattleRewardStorage()
        val scope = "offline_partial_recovery"
        val validRecord = samplePendingRecord("valid_battle_99", coins = 400)
        val validRecordJson = json.encodeToString(validRecord)
        val mixedRaw = """{"version":1,"records":[$validRecordJson,{"battleInstanceId":"","bad":true}]}"""
        storage.writeQueueJson(scope, mixedRaw)

        val store = PendingBattleRewardStore(storage, scope, Dispatchers.Unconfined)
        val recovered = store.listPending()

        assertEquals(1, recovered.size)
        assertEquals("valid_battle_99", recovered.first().battleInstanceId)
        assertEquals(mixedRaw, storage.readQuarantinedQueueJson(scope))

        val health = store.queueHealth.value
        assertTrue(health is PendingBattleRewardQueueHealth.PartiallyRecovered)
        val partial = health as PendingBattleRewardQueueHealth.PartiallyRecovered
        assertEquals(1, partial.recoveredCount)
        assertEquals(1, partial.droppedMalformedCount)
        assertTrue(partial.quarantined)

        // Draining delivers the recovered reward cleanly!
        var deliveredCoins = 0
        val coordinator = BattleRewardPersistenceCoordinator(
            store = store,
            executePersist = { rec, _ ->
                deliveredCoins += (rec.payload as PendingBattleRewardPayload.MissionReward).coinsDelta
                BattleRewardPersistenceOutcome.Recorded(rec.battleInstanceId)
            },
        )
        val outcomes = coordinator.drainPending(PlayerProfile())
        assertEquals(1, outcomes.size)
        assertTrue(outcomes.first() is BattleRewardPersistenceOutcome.Recorded)
        assertEquals(400, deliveredCoins)
        assertEquals(0, store.pendingCount.value)
    }

    @Test
    fun corruptPendingQueue_whenQuarantineFails_enqueueRefusesToOverwriteOnlyRecoverableCopy() = runTest {
        val storage = FaultyPendingRewardStorage()
        val scope = "offline_unquarantined_guard"
        val corruptRaw = """{not-valid-json-at-all"""
        storage.writeQueueJson(scope, corruptRaw)
        storage.failQuarantineWrites = true

        val store = PendingBattleRewardStore(storage, scope, Dispatchers.Unconfined)
        val coordinator = BattleRewardPersistenceCoordinator(
            store = store,
            executePersist = { rec, _ -> BattleRewardPersistenceOutcome.Recorded(rec.battleInstanceId) },
        )

        val newRecord = samplePendingRecord("new_battle_after_corrupt")
        val queued = store.enqueue(newRecord)
        assertFalse("enqueue() must fail closed rather than overwrite the only recoverable corrupt copy", queued)
        assertEquals(corruptRaw, storage.readQueueJson(scope))
        assertNull(storage.readQuarantinedQueueJson(scope))
        assertEquals(0, store.pendingCount.value)

        val submitOutcome = coordinator.submitAndPersist(newRecord, PlayerProfile())
        assertTrue(submitOutcome is BattleRewardPersistenceOutcome.RetryRequired)
        assertEquals(corruptRaw, storage.readQueueJson(scope))
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 5. Failed Write, Failed markAttemptFailed & Failed removeResolved Rollback
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    fun pendingRewardStore_failedEnqueue_failedMarkAttempt_andFailedRemoveResolved_rollBackCleanlyAndStayIdempotent() = runTest {
        val storage = FaultyPendingRewardStorage()
        val scope = "offline_mutation_rollback"
        val store = PendingBattleRewardStore(storage, scope, Dispatchers.Unconfined)

        // A. Enqueue failure rolls back in-memory queue.
        storage.failWrites = true
        val recA = samplePendingRecord("battle_rollback_a", coins = 300)
        assertFalse(store.enqueue(recA))
        assertFalse(store.hasPending("battle_rollback_a"))
        assertEquals(0, store.pendingCount.value)

        // B. Enqueue succeeds when storage recovers.
        storage.failWrites = false
        assertTrue(store.enqueue(recA))
        assertTrue(store.hasPending("battle_rollback_a"))
        assertEquals(1, store.pendingCount.value)

        // C. markAttemptFailed returns false and rolls back metadata without dropping the record.
        storage.failWrites = true
        assertFalse(store.markAttemptFailed("battle_rollback_a", "Transient I/O error"))
        val stillPresent = store.get("battle_rollback_a")
        assertNotNull(stillPresent)
        assertEquals(0, stillPresent!!.attemptCount)
        assertNull(stillPresent.lastError)
        assertEquals(1, store.pendingCount.value)

        // D. removeResolved returns false and rolls back in-memory removal so memory matches disk!
        assertFalse(store.removeResolved("battle_rollback_a"))
        assertTrue(store.hasPending("battle_rollback_a"))
        assertEquals(1, store.pendingCount.value)

        // E. Coordinator retry after failed removeResolved stays 100% idempotent (no double-grant!).
        val appliedBattleIds = LinkedHashSet<String>()
        var grantedCoins = 0
        val coordinator = BattleRewardPersistenceCoordinator(
            store = store,
            executePersist = { rec, _ ->
                if (appliedBattleIds.add(rec.battleInstanceId)) {
                    grantedCoins += (rec.payload as PendingBattleRewardPayload.MissionReward).coinsDelta
                    BattleRewardPersistenceOutcome.Recorded(rec.battleInstanceId)
                } else {
                    BattleRewardPersistenceOutcome.AlreadyRecorded(rec.battleInstanceId)
                }
            },
        )

        // First persist while storage writes are still failing: reward applies once, removeResolved fails & rolls back.
        val firstOutcome = coordinator.persistQueuedRecord("battle_rollback_a", PlayerProfile())
        assertTrue(firstOutcome is BattleRewardPersistenceOutcome.Recorded)
        assertEquals(300, grantedCoins)
        assertTrue("Record stays queued until removal persists", store.hasPending("battle_rollback_a"))

        // Storage recovers -> drainPending sees AlreadyRecorded (zero double grant!) and removes cleanly.
        storage.failWrites = false
        val secondOutcomes = coordinator.drainPending(PlayerProfile())
        assertEquals(1, secondOutcomes.size)
        assertTrue(secondOutcomes.first() is BattleRewardPersistenceOutcome.AlreadyRecorded)
        assertEquals(300, grantedCoins) // Strictly single grant!
        assertFalse(store.hasPending("battle_rollback_a"))
        assertEquals(0, store.pendingCount.value)
    }

    // ─────────────────────────────────────────────────────────────────────────
    // 6. Offline Claimed Reward Ledger Growth Beyond 380 Entries (No Truncation)
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    fun offlineLedger_growsPast380EntriesAcrossMasterChallengeAndMasterRewardClaims_andRejectsOldDuplicateBattle() = runTest {
        val storage = InMemoryOfflineStorage()
        val repo1 = OfflineGameRepository(storage = storage, ioDispatcher = Dispatchers.Unconfined)
        repo1.ensurePlayerInitialized().getOrThrow()

        val oldBattleId = "ancient_battle_001"
        val oldBattleClaimKey = SecureRewardClaimEngine.battleRewardClaimId(oldBattleId)

        // Record the old battle reward legitimately first, plus 11 more wins so weekly battles_won reaches 12/12.
        val initialProfile = repo1.observeProfile(uid).first()!!
        val coinsBeforeOldBattle = initialProfile.powerCoins
        for (i in 0 until 12) {
            val current = repo1.observeProfile(uid).first()!!
            val bid = if (i == 0) oldBattleId else "warmup_battle_$i"
            repo1.recordBattleRewards(
                profile = current,
                coinsDelta = if (i == 0) 500 else 10,
                crystalsDelta = 0,
                keysDelta = 0,
                passXpDelta = 0,
                alloysDelta = 0,
                coresDelta = 0,
                playerXpDelta = 0,
                shardTargetId = null,
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = true,
                isBattleVictory = true,
                missionId = "m1",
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
                performanceScore = 100,
                protectedAllyHpPct = null,
                usedModeChange = false,
                secondaryShardTargetId = null,
                secondaryShardAmount = 0,
                secondaryIsZordShard = false,
                battleInstanceId = bid,
            ).getOrThrow()
        }

        // Commit to Zordon so Terra Venture challenge & reward claims are active.
        val afterFirstBattle = repo1.observeProfile(uid).first()!!
        assertEquals(coinsBeforeOldBattle + 500L + 110L, afterFirstBattle.powerCoins)
        repo1.commitMaster(afterFirstBattle, MasterId.ZORDON.id).getOrThrow()

        // Mutate persisted active slot snapshot cleanly (keeping valid v2 SHA-256 envelope!) to seed
        // 410 ledger entries with oldBattleClaimKey at index 0, plus Master Level 5 and daily/weekly wins
        // so both completeMasterChallenge() and claimMasterReward() are immediately eligible.
        val activeSlotName = storage.readKey(OfflineSaveKeys.KEY_ACTIVE_SLOT)!!
        val activeSlotKey = if (activeSlotName == "A") OfflineSaveKeys.KEY_SLOT_A else OfflineSaveKeys.KEY_SLOT_B
        val existingEnv = OfflineSaveIntegrity.decodeEnvelopeOrNull(storage.readKey(activeSlotKey)!!)!!
        val rootObj = json.parseToJsonElement(existingEnv.payloadJson) as JsonObject
        val profileObj = rootObj["profile"] as JsonObject

        val seededLedger = buildList {
            add(oldBattleClaimKey)
            for (i in 1..409) {
                add("pve_battle:historical_battle_${i.toString().padStart(4, '0')}")
            }
        }
        val dayKey = TerraVentureCatalog.currentDailyKey()
        val weekKey = TerraVentureCatalog.currentWeeklyKey()
        val updatedProfileMap = profileObj.toMutableMap().apply {
            put("claimedRewardLedger", JsonArray(seededLedger.map { JsonPrimitive(it) }))
            put("dailyResetKey", JsonPrimitive(dayKey))
            put("weeklyResetKey", JsonPrimitive(weekKey))
            put("dailyProgressCounters", JsonObject(mapOf("battles_won" to JsonPrimitive(50L))))
            put("weeklyProgressCounters", JsonObject(mapOf("battles_won" to JsonPrimitive(50L))))
            put("masterLevels", JsonObject(mapOf(MasterId.ZORDON.id to JsonPrimitive(5L))))
        }
        val updatedRootMap = rootObj.toMutableMap().apply {
            put("profile", JsonObject(updatedProfileMap))
        }
        val updatedPayload = json.encodeToString(JsonObject(updatedRootMap))
        val updatedEnv = OfflineSaveEnvelope(
            formatVersion = OfflineSaveKeys.CURRENT_FORMAT_VERSION,
            generation = existingEnv.generation + 1L,
            slot = existingEnv.slot,
            savedAtEpochMs = existingEnv.savedAtEpochMs + 1000L,
            checksumAlgorithm = OfflineSaveKeys.CHECKSUM_ALGORITHM_SHA256,
            payloadSha256 = OfflineSaveIntegrity.sha256Hex(updatedPayload),
            payloadJson = updatedPayload,
        )
        storage.writeKeySync(activeSlotKey, OfflineSaveIntegrity.encodeEnvelope(updatedEnv))
        storage.writeKeySync(OfflineSaveKeys.KEY_LAST_GENERATION, updatedEnv.generation.toString())

        // Reload fresh repository from seeded v2 storage.
        val repo2 = OfflineGameRepository(storage = storage, ioDispatcher = Dispatchers.Unconfined)
        repo2.ensurePlayerInitialized().getOrThrow()
        val seededProfile = repo2.observeProfile(uid).first()!!
        assertEquals(410, seededProfile.claimedRewardLedger.size)
        assertTrue(oldBattleClaimKey in seededProfile.claimedRewardLedger)

        // 1. Trigger completeMasterChallenge() (previously truncated with .takeLast(380) at line 2386).
        val zordonChallenge = TerraVentureCatalog.challenges.first { it.id == "zordon_w1_eltar_campaign" }
        val challengeResult = repo2.completeMasterChallenge(seededProfile, MasterId.ZORDON.id, zordonChallenge.id)
        assertTrue("Expected challenge claim success, got: $challengeResult", challengeResult.isSuccess)

        val afterChallenge = repo2.observeProfile(uid).first()!!
        assertTrue(
            "Ledger must grow past 380 without truncating (was ${afterChallenge.claimedRewardLedger.size})",
            afterChallenge.claimedRewardLedger.size == 411,
        )
        assertTrue(
            "Old battle claim ID must still be present after completeMasterChallenge",
            oldBattleClaimKey in afterChallenge.claimedRewardLedger,
        )

        // 2. Trigger claimMasterReward() (previously truncated with .takeLast(380) at line 2514).
        val zordonReward = TerraVentureCatalog.rewardsByMaster[MasterId.ZORDON]!!
            .first { !it.isLegacy && it.requiredLevel <= 5 }
        val rewardResult = repo2.claimMasterReward(afterChallenge, MasterId.ZORDON.id, zordonReward.id)
        assertTrue("Expected master reward claim success, got: $rewardResult", rewardResult.isSuccess)

        val afterReward = repo2.observeProfile(uid).first()!!
        assertTrue(
            "Ledger must grow past 380 without truncating (was ${afterReward.claimedRewardLedger.size})",
            afterReward.claimedRewardLedger.size == 412,
        )
        assertTrue(
            "Old battle claim ID must still be present after claimMasterReward",
            oldBattleClaimKey in afterReward.claimedRewardLedger,
        )

        // 3. Replay old battle ID -> MUST still be rejected as duplicate with ZERO extra coins!
        val coinsBeforeReplay = afterReward.powerCoins
        val replayResult = repo2.recordBattleRewards(
            profile = afterReward,
            coinsDelta = 500,
            crystalsDelta = 0,
            keysDelta = 0,
            passXpDelta = 0,
            alloysDelta = 0,
            coresDelta = 0,
            playerXpDelta = 0,
            shardTargetId = null,
            shardAmount = 0,
            isZordShard = false,
            isMissionVictory = true,
            isBattleVictory = true,
            missionId = "m1",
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
            performanceScore = 100,
            protectedAllyHpPct = null,
            usedModeChange = false,
            secondaryShardTargetId = null,
            secondaryShardAmount = 0,
            secondaryIsZordShard = false,
            battleInstanceId = oldBattleId,
        )
        assertTrue(replayResult.isSuccess)
        val afterReplay = repo2.observeProfile(uid).first()!!
        assertEquals(
            "Replaying old battle ID beyond 380 ledger entries must award ZERO duplicate coins",
            coinsBeforeReplay,
            afterReplay.powerCoins,
        )
    }
}
