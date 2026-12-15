package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.data.OfflineSaveCorruptionException
import com.example.data.OfflineSaveIntegrity
import com.example.data.OfflineSaveKeys
import com.example.data.OfflineSaveRecoveryState
import com.example.data.OfflineSaveSlot
import com.example.data.SharedPreferencesOfflineStorage
import kotlinx.coroutines.flow.first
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

/**
 * Robolectric verification of [SharedPreferencesOfflineStorage] against real Android
 * SharedPreferences ("ranger_saga_offline_save_v1"), verifying synchronous commit durability,
 * legacy key compatibility ("offline_save_payload" & "offline_session_active"), dual-slot
 * alternation, backup recovery, and corruption quarantine.
 */
@RunWith(RobolectricTestRunner::class)
class SharedPreferencesOfflineStorageRobolectricTest {

    private lateinit var context: Context
    private val uid = OfflineGameRepository.OFFLINE_USER_ID

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(SharedPreferencesOfflineStorage.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun sharedPreferencesStoragePreservesLegacyPrefsNameSessionFlagAndDualSlotDurability() = runTest {
        assertEquals("ranger_saga_offline_save_v1", SharedPreferencesOfflineStorage.PREFS_NAME)
        assertEquals("offline_save_payload", SharedPreferencesOfflineStorage.KEY_SAVE_JSON)
        assertEquals("offline_session_active", SharedPreferencesOfflineStorage.KEY_OFFLINE_SESSION_ACTIVE)

        assertFalse(SharedPreferencesOfflineStorage.isOfflineSessionActive(context))
        SharedPreferencesOfflineStorage.setOfflineSessionActive(context, true)
        assertTrue(SharedPreferencesOfflineStorage.isOfflineSessionActive(context))

        val repo1 = OfflineGameRepository(SharedPreferencesOfflineStorage(context))
        assertTrue(repo1.ensurePlayerInitialized().isSuccess)
        val initialCoins = repo1.observeProfile(uid).first()!!.powerCoins

        assertTrue(
            repo1.recordBattleRewards(
                profile = repo1.observeProfile(uid).first()!!,
                coinsDelta = 600,
                crystalsDelta = 25,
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
                battleInstanceId = "sp_dual_slot_1",
            ).isSuccess,
        )

        val prefs = context.getSharedPreferences(SharedPreferencesOfflineStorage.PREFS_NAME, Context.MODE_PRIVATE)
        val envA = OfflineSaveIntegrity.decodeEnvelopeOrNull(prefs.getString(OfflineSaveKeys.KEY_SLOT_A, null)!!)!!
        val envB = OfflineSaveIntegrity.decodeEnvelopeOrNull(prefs.getString(OfflineSaveKeys.KEY_SLOT_B, null)!!)!!
        assertEquals(1L, envA.generation)
        assertEquals(2L, envB.generation)
        assertEquals("B", prefs.getString(OfflineSaveKeys.KEY_ACTIVE_SLOT, null))
        assertTrue("Session flag must remain intact alongside dual slots", SharedPreferencesOfflineStorage.isOfflineSessionActive(context))

        // Corrupt newest slot (Slot B) in real SharedPreferences and verify recovery from Slot A.
        val damagedSlotB = "{corrupted_shared_prefs_slot_b"
        assertTrue(prefs.edit().putString(OfflineSaveKeys.KEY_SLOT_B, damagedSlotB).commit())

        val repo2 = OfflineGameRepository(SharedPreferencesOfflineStorage(context))
        assertTrue(repo2.ensurePlayerInitialized().isSuccess)
        assertEquals(initialCoins, repo2.observeProfile(uid).first()!!.powerCoins)
        val recovery = repo2.currentSaveRecoveryState()
        assertTrue(recovery is OfflineSaveRecoveryState.RecoveredFromBackup)
        assertEquals(OfflineSaveSlot.A, (recovery as OfflineSaveRecoveryState.RecoveredFromBackup).recoveredSlot)
        assertEquals(damagedSlotB, prefs.getString(OfflineSaveKeys.KEY_QUARANTINE_SLOT_B, null))
    }

    @Test
    fun sharedPreferencesMigratesLegacyOfflineSavePayloadAndFailsClosedOnCorruptAllSlots() = runTest {
        // Seed a legacy v1 snapshot JSON string directly into "offline_save_payload" in real SharedPreferences.
        val seedStorage = InMemoryOfflineStorage()
        val seedRepo = OfflineGameRepository(seedStorage)
        assertTrue(seedRepo.ensurePlayerInitialized().isSuccess)
        assertTrue(
            seedRepo.recordBattleRewards(
                profile = seedRepo.observeProfile(uid).first()!!,
                coinsDelta = 1234,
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
                battleInstanceId = "sp_legacy_seed",
            ).isSuccess,
        )
        val expectedCoins = seedRepo.observeProfile(uid).first()!!.powerCoins
        val legacyJson = requireNotNull(seedStorage.readStateJson())

        val prefs = context.getSharedPreferences(SharedPreferencesOfflineStorage.PREFS_NAME, Context.MODE_PRIVATE)
        assertTrue(prefs.edit().putString(SharedPreferencesOfflineStorage.KEY_SAVE_JSON, legacyJson).commit())

        val migratedRepo = OfflineGameRepository(SharedPreferencesOfflineStorage(context))
        assertTrue(migratedRepo.ensurePlayerInitialized().isSuccess)
        assertEquals(expectedCoins, migratedRepo.observeProfile(uid).first()!!.powerCoins)
        assertNull(prefs.getString(SharedPreferencesOfflineStorage.KEY_SAVE_JSON, null))
        assertNotNull(prefs.getString(OfflineSaveKeys.KEY_SLOT_A, null))

        // Corrupt both slots in real SharedPreferences -> must fail closed and quarantine both.
        assertTrue(
            prefs.edit()
                .putString(OfflineSaveKeys.KEY_SLOT_A, "broken_a")
                .putString(OfflineSaveKeys.KEY_SLOT_B, "broken_b")
                .commit(),
        )
        val corruptRepo = OfflineGameRepository(SharedPreferencesOfflineStorage(context))
        val failRes = corruptRepo.ensurePlayerInitialized()
        assertTrue(failRes.isFailure)
        assertTrue(failRes.exceptionOrNull() is OfflineSaveCorruptionException)
        assertEquals("broken_a", prefs.getString(OfflineSaveKeys.KEY_QUARANTINE_SLOT_A, null))
        assertEquals("broken_b", prefs.getString(OfflineSaveKeys.KEY_QUARANTINE_SLOT_B, null))
    }
}
