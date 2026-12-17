package com.example

import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.data.OfflineSaveKeys
import com.example.model.DungeonSupplyChestCatalog
import com.example.model.DungeonSupplyChestDef
import com.example.model.DungeonSupplyChestEngine
import com.example.model.GridDungeonCatalog
import com.example.model.GridDungeonId
import com.example.model.GridDungeonProgressionEngine
import com.example.model.GridDungeonShopCatalog
import com.example.model.PlayerProfile
import com.example.model.RangerSeason
import com.example.model.SecretHunterRewardChoice
import com.example.model.ZordMaterialId
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Focused regression suite for the Dungeon-Specific Supply Chest Key System.
 *
 * Covers every permanent gameplay rule:
 * 1. Secret Hunter grants +1 Machine Moon Base-specific key.
 * 2. Secret Hunter claim does NOT change global `supplyKeys`.
 * 3. Opening Machine Moon Base Supply Chest with 1 matching key succeeds.
 * 4. Successful opening consumes exactly 1 matching key.
 * 5. Opening without a matching key fails cleanly (even when global `supplyKeys > 0`).
 * 6. A key assigned to another dungeon is rejected for Machine Moon Base's chest.
 * 7. A failed opening does NOT consume any key (matching, other-dungeon, or global).
 * 8. Duplicate, repeated, or concurrent redemption cannot grant duplicate rewards.
 * 9. Multiple matching keys are consumed one at a time across sequential openings.
 * 10. Key balances persist across Offline save/reload and survive ISO weekly resets.
 * 11. Cloud/Firestore persistence payload & model serialization contract.
 * 12. Legacy profiles lacking `gridDungeonSupplyKeys` load cleanly without unsafe migration.
 * 13. Existing 120-credit dungeon crate remains unchanged and separate from dungeon keys.
 * 14. Existing global Supply Vault Key flows (Supply Pod & Seasonal Supply Pod) remain unchanged.
 * 15. Future dungeons define their own isolated keys and chests without sharing balances.
 */
class DungeonSupplyChestKeySystemTest {

    private val mmbDungeonId = DungeonSupplyChestCatalog.MACHINE_MOON_BASE_DUNGEON_ID
    private val mmbChest = DungeonSupplyChestCatalog.MACHINE_MOON_BASE_CHEST

    private suspend fun freshOfflineRepo(
        storage: InMemoryOfflineStorage = InMemoryOfflineStorage(),
    ): Pair<OfflineGameRepository, InMemoryOfflineStorage> {
        val repo = OfflineGameRepository(storage)
        repo.ensurePlayerInitialized().getOrThrow()
        return repo to storage
    }

    private suspend fun discoverAll13Secrets(
        repo: OfflineGameRepository,
        weekKey: String,
    ): PlayerProfile {
        val all13 = GridDungeonProgressionEngine.allConcealedSecretRoomIds().toList()
        assertEquals(13, all13.size)
        val start = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        repo.saveGridDungeonExploration(
            profile = start,
            exploredRoomIds = all13,
            solvedPuzzleIds = emptyList(),
            unlockedSecretRoomIds = all13,
            weekKey = weekKey,
        ).getOrThrow()
        return repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
    }

    @Test
    fun t01_secretHunterGrantsExactlyOneMachineMoonBaseSpecificKey() = runBlocking {
        val week = "2026-W50"
        val (repo, _) = freshOfflineRepo()
        val ready = discoverAll13Secrets(repo, week)

        assertEquals(0L, DungeonSupplyChestEngine.keyBalanceForDungeon(ready, mmbDungeonId))
        val msg = repo.claimSecretHunterReward(ready, SecretHunterRewardChoice.SUPPLY_CHEST_KEY, week).getOrThrow()
        val after = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        assertEquals(1L, DungeonSupplyChestEngine.keyBalanceForDungeon(after, mmbDungeonId))
        assertEquals(1L, after.gridDungeonSupplyKeys[mmbDungeonId])
        assertTrue(
            "Reward confirmation should name Machine Moon Base Supply Chest Key, got: $msg",
            msg.contains("Machine Moon Base Supply Chest Key", ignoreCase = true),
        )
    }

    @Test
    fun t02_secretHunterClaimDoesNotChangeGlobalSupplyKeys() = runBlocking {
        val week = "2026-W50"
        val (repo, _) = freshOfflineRepo()
        val ready = discoverAll13Secrets(repo, week)
        val globalBefore = ready.supplyKeys

        repo.claimSecretHunterReward(ready, SecretHunterRewardChoice.SUPPLY_CHEST_KEY, week).getOrThrow()
        val after = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        assertEquals(globalBefore, after.supplyKeys)
        assertEquals(1L, DungeonSupplyChestEngine.keyBalanceForDungeon(after, mmbDungeonId))
    }

    @Test
    fun t03_and_t04_openMachineMoonBaseSupplyChestWithMatchingKeySucceedsAndConsumesOneKey() = runBlocking {
        val week = "2026-W50"
        val (repo, _) = freshOfflineRepo()
        val ready = discoverAll13Secrets(repo, week)
        val globalBefore = ready.supplyKeys

        repo.claimSecretHunterReward(ready, SecretHunterRewardChoice.SUPPLY_CHEST_KEY, week).getOrThrow()
        val withKey = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val creditsBefore = withKey.gridDungeonCredits
        val coinsBefore = withKey.powerCoins
        val crystalsBefore = withKey.morphinCrystals
        val creditCratesOpenedBefore = withKey.gridDungeonChestsOpened

        val openResult = repo.openDungeonSupplyChest(
            profile = withKey,
            dungeonId = mmbDungeonId,
            chestId = mmbChest.chestId,
            redemptionId = "redeem_mmb_001",
        ).getOrThrow()
        val afterOpen = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        assertEquals(1L, openResult.keysConsumed)
        assertEquals(0L, openResult.remainingKeysForDungeon)
        assertEquals(1L, openResult.totalOpenedForDungeon)
        assertEquals(0L, DungeonSupplyChestEngine.keyBalanceForDungeon(afterOpen, mmbDungeonId))
        assertEquals(1L, DungeonSupplyChestEngine.chestsOpenedForDungeon(afterOpen, mmbDungeonId))
        assertEquals(globalBefore, afterOpen.supplyKeys)
        assertEquals(creditCratesOpenedBefore, afterOpen.gridDungeonChestsOpened)
        assertTrue(afterOpen.gridDungeonCredits >= creditsBefore + mmbChest.guaranteedGridCredits)
        assertEquals(coinsBefore + mmbChest.guaranteedPowerCoins, afterOpen.powerCoins)
        assertEquals(crystalsBefore + mmbChest.guaranteedMorphinCrystals, afterOpen.morphinCrystals)
    }

    @Test
    fun t05_openWithoutMatchingKeyFailsCleanlyEvenWithGlobalSupplyKeys() = runBlocking {
        val (repo, _) = freshOfflineRepo()
        val start = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue("Fresh profile should hold global supplyKeys for this isolation test", start.supplyKeys > 0L)
        assertEquals(0L, DungeonSupplyChestEngine.keyBalanceForDungeon(start, mmbDungeonId))

        val attempt = repo.openDungeonSupplyChest(
            profile = start,
            dungeonId = mmbDungeonId,
            chestId = mmbChest.chestId,
            redemptionId = "redeem_no_key",
        )
        assertTrue("Opening without Machine Moon Base key must fail", attempt.isFailure)

        val after = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(start.supplyKeys, after.supplyKeys)
        assertEquals(0L, DungeonSupplyChestEngine.keyBalanceForDungeon(after, mmbDungeonId))
        assertEquals(0L, DungeonSupplyChestEngine.chestsOpenedForDungeon(after, mmbDungeonId))
        assertEquals(start.gridDungeonCredits, after.gridDungeonCredits)
        assertEquals(start.powerCoins, after.powerCoins)
    }

    @Test
    fun t06_and_t07_wrongDungeonKeyIsRejectedAndFailedOpenConsumesNoKeys() {
        val otherDungeonId = GridDungeonId.DARK_FORTRESS.id
        val profile = PlayerProfile(
            userId = "test_user",
            supplyKeys = 7L,
            gridDungeonSupplyKeys = mapOf(
                otherDungeonId to 3L,
            ),
            gridDungeonWeekKey = "2026-W50",
        )

        // Attempt 1: Present Dark Fortress dungeon context against Machine Moon Base chest
        val mismatchDungeon = DungeonSupplyChestEngine.computeOpenDungeonSupplyChestMutation(
            profile = profile,
            chestDef = mmbChest,
            presentingDungeonId = otherDungeonId,
            redemptionId = "wrong_dungeon_1",
            weekKey = "2026-W50",
        )
        assertTrue("Wrong presenting dungeon must be rejected", mismatchDungeon.isFailure)

        // Attempt 2: Present Machine Moon Base dungeon context while only holding Dark Fortress keys
        val noMmbKey = DungeonSupplyChestEngine.computeOpenDungeonSupplyChestMutation(
            profile = profile,
            chestDef = mmbChest,
            presentingDungeonId = mmbDungeonId,
            redemptionId = "wrong_dungeon_2",
            weekKey = "2026-W50",
        )
        assertTrue("Having only Dark Fortress keys must not open Machine Moon Base chest", noMmbKey.isFailure)

        // Verify zero mutation of any balance
        assertEquals(7L, profile.supplyKeys)
        assertEquals(3L, DungeonSupplyChestEngine.keyBalanceForDungeon(profile, otherDungeonId))
        assertEquals(0L, DungeonSupplyChestEngine.keyBalanceForDungeon(profile, mmbDungeonId))
        assertEquals(0L, DungeonSupplyChestEngine.chestsOpenedForDungeon(profile, mmbDungeonId))
    }

    @Test
    fun t08_duplicateAndConcurrentRedemptionCannotGrantDuplicateRewards() = runBlocking {
        val (repo, _) = freshOfflineRepo()
        val week1 = "2026-W50"
        val week2 = "2026-W51"
        val ready = discoverAll13Secrets(repo, week1)
        // Earn 2 Machine Moon Base keys across two weeks
        repo.claimSecretHunterReward(ready, SecretHunterRewardChoice.SUPPLY_CHEST_KEY, week1).getOrThrow()
        val afterW1 = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        repo.claimSecretHunterReward(afterW1, SecretHunterRewardChoice.SUPPLY_CHEST_KEY, week2).getOrThrow()
        val withTwoKeys = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(2L, DungeonSupplyChestEngine.keyBalanceForDungeon(withTwoKeys, mmbDungeonId))

        // Part A: Same redemptionId submitted concurrently must succeed at most once
        val sharedRedemptionId = "concurrent_tx_abc"
        val concurrentResults = listOf(
            async {
                repo.openDungeonSupplyChest(withTwoKeys, mmbDungeonId, mmbChest.chestId, sharedRedemptionId)
            },
            async {
                repo.openDungeonSupplyChest(withTwoKeys, mmbDungeonId, mmbChest.chestId, sharedRedemptionId)
            },
            async {
                repo.openDungeonSupplyChest(withTwoKeys, mmbDungeonId, mmbChest.chestId, sharedRedemptionId)
            },
        ).awaitAll()
        assertEquals(1, concurrentResults.count { it.isSuccess })
        assertEquals(2, concurrentResults.count { it.isFailure })

        val afterConcurrent = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(1L, DungeonSupplyChestEngine.keyBalanceForDungeon(afterConcurrent, mmbDungeonId))
        assertEquals(1L, DungeonSupplyChestEngine.chestsOpenedForDungeon(afterConcurrent, mmbDungeonId))

        // Part B: Two concurrent opens with distinct IDs when only 1 key remains must succeed only once
        val raceWithOneKey = listOf(
            async { repo.openDungeonSupplyChest(afterConcurrent, mmbDungeonId, mmbChest.chestId, "distinct_1") },
            async { repo.openDungeonSupplyChest(afterConcurrent, mmbDungeonId, mmbChest.chestId, "distinct_2") },
        ).awaitAll()
        assertEquals(1, raceWithOneKey.count { it.isSuccess })
        assertEquals(1, raceWithOneKey.count { it.isFailure })

        val afterRace = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(0L, DungeonSupplyChestEngine.keyBalanceForDungeon(afterRace, mmbDungeonId))
        assertEquals(2L, DungeonSupplyChestEngine.chestsOpenedForDungeon(afterRace, mmbDungeonId))
    }

    @Test
    fun t09_multipleMatchingKeysAreConsumedOneAtATime() {
        var profile = PlayerProfile(
            userId = "multi_key_tester",
            supplyKeys = 5L,
            gridDungeonWeekKey = "2026-W50",
        )
        profile = DungeonSupplyChestEngine.grantDungeonSupplyKey(profile, mmbDungeonId, 3L).getOrThrow()
        assertEquals(3L, DungeonSupplyChestEngine.keyBalanceForDungeon(profile, mmbDungeonId))

        val rng = Random(42)
        for (expectedRemaining in listOf(2L, 1L, 0L)) {
            val res = DungeonSupplyChestEngine.computeOpenDungeonSupplyChestMutation(
                profile = profile,
                chestDef = mmbChest,
                presentingDungeonId = mmbDungeonId,
                redemptionId = "seq_$expectedRemaining",
                weekKey = "2026-W50",
                random = rng,
            ).getOrThrow()
            profile = res.updatedProfile
            assertEquals(expectedRemaining, res.remainingKeysForDungeon)
            assertEquals(expectedRemaining, DungeonSupplyChestEngine.keyBalanceForDungeon(profile, mmbDungeonId))
            assertEquals(5L, profile.supplyKeys)
        }
        assertEquals(3L, DungeonSupplyChestEngine.chestsOpenedForDungeon(profile, mmbDungeonId))

        // 4th attempt must fail
        val fourth = DungeonSupplyChestEngine.computeOpenDungeonSupplyChestMutation(
            profile = profile,
            chestDef = mmbChest,
            presentingDungeonId = mmbDungeonId,
            redemptionId = "seq_fail",
            weekKey = "2026-W50",
            random = rng,
        )
        assertTrue("4th open after spending 3 keys must fail", fourth.isFailure)
        assertEquals(0L, DungeonSupplyChestEngine.keyBalanceForDungeon(profile, mmbDungeonId))
    }

    @Test
    fun t10_offlinePersistenceSaveReloadAndWeeklyResetPreservation() = runBlocking {
        val storage = InMemoryOfflineStorage()
        val (repo1, _) = freshOfflineRepo(storage)
        val week1 = "2026-W50"
        val week2 = "2026-W51"

        val ready = discoverAll13Secrets(repo1, week1)
        val globalBefore = ready.supplyKeys
        repo1.claimSecretHunterReward(ready, SecretHunterRewardChoice.SUPPLY_CHEST_KEY, week1).getOrThrow()

        // Reload fresh repository instance from the same storage (simulating app restart)
        val repo2 = OfflineGameRepository(storage)
        repo2.ensurePlayerInitialized().getOrThrow()
        val reloaded = repo2.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(1L, DungeonSupplyChestEngine.keyBalanceForDungeon(reloaded, mmbDungeonId))
        assertEquals(globalBefore, reloaded.supplyKeys)

        // ISO weekly reset MUST preserve earned dungeon-specific keys
        val afterWeeklyReset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(reloaded, week2)
        assertEquals(1L, DungeonSupplyChestEngine.keyBalanceForDungeon(afterWeeklyReset, mmbDungeonId))
        assertEquals(globalBefore, afterWeeklyReset.supplyKeys)

        // Spend the persisted key after reload, then reload a third time to verify deduction persisted
        repo2.openDungeonSupplyChest(reloaded, mmbDungeonId, mmbChest.chestId, "persist_open_1").getOrThrow()
        val repo3 = OfflineGameRepository(storage)
        repo3.ensurePlayerInitialized().getOrThrow()
        val afterReloadSpend = repo3.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(0L, DungeonSupplyChestEngine.keyBalanceForDungeon(afterReloadSpend, mmbDungeonId))
        assertEquals(1L, DungeonSupplyChestEngine.chestsOpenedForDungeon(afterReloadSpend, mmbDungeonId))
        assertEquals(globalBefore, afterReloadSpend.supplyKeys)
    }

    @Test
    fun t11_cloudFirestorePersistenceModelAndUpdatePayloadContract() {
        val base = PlayerProfile(
            userId = "cloud_uid",
            supplyKeys = 9L,
            gridDungeonSupplyKeys = mapOf(
                mmbDungeonId to 2L,
                GridDungeonId.SUBCRAFT.id to 4L,
            ),
            gridDungeonChestsOpened = 6L,
            gridDungeonWeekKey = "2026-W50",
        )
        val openResult = DungeonSupplyChestEngine.computeOpenDungeonSupplyChestMutation(
            profile = base,
            chestDef = mmbChest,
            presentingDungeonId = mmbDungeonId,
            redemptionId = "cloud_tx_1",
            weekKey = "2026-W50",
            random = Random(99),
        ).getOrThrow()

        val payload = DungeonSupplyChestEngine.buildFirestoreOpenUpdateFields(openResult.updatedProfile)
        @Suppress("UNCHECKED_CAST")
        val persistedKeys = payload["gridDungeonSupplyKeys"] as Map<String, Long>
        @Suppress("UNCHECKED_CAST")
        val persistedOpened = payload["gridDungeonSupplyChestsOpened"] as Map<String, Long>

        assertEquals(1L, persistedKeys[mmbDungeonId])
        assertEquals(4L, persistedKeys[GridDungeonId.SUBCRAFT.id])
        assertEquals(1L, persistedOpened[mmbDungeonId])
        assertFalse("Cloud open payload must NEVER overwrite global supplyKeys", payload.containsKey("supplyKeys"))
        assertFalse(
            "Cloud open payload must NEVER overwrite 120-credit crate counter gridDungeonChestsOpened",
            payload.containsKey("gridDungeonChestsOpened"),
        )
        assertTrue(payload.containsKey("claimedRewardLedger"))
        // Verify Firestore no-arg default construction stays intact
        val defaultProfile = PlayerProfile()
        assertTrue(defaultProfile.gridDungeonSupplyKeys.isEmpty())
        assertTrue(defaultProfile.gridDungeonSupplyChestsOpened.isEmpty())
    }

    @Test
    fun t12_legacyProfileMissingDungeonSupplyKeysLoadsCleanlyWithoutMigratingGlobalSupplyKeys() = runBlocking {
        val storage = InMemoryOfflineStorage()
        // Minimal legacy save JSON predating gridDungeonSupplyKeys & gridDungeonSupplyChestsOpened
        val legacyJson = """
            {
              "profile": {
                "userId": "offline_local_ranger",
                "callsign": "LegacyRanger",
                "supplyKeys": 11,
                "gridDungeonCredits": 240,
                "gridDungeonChestsOpened": 3,
                "gridDungeonWeekKey": "2026-W50",
                "gridDungeonWeeklyClearedRooms": {
                  "milestone_claimed:secret_hunter": "2026-W50",
                  "milestone_choice:secret_hunter": "supply_chest_key"
                }
              },
              "rangers": [],
              "zords": [],
              "pvpLogs": []
            }
        """.trimIndent()
        storage.writeKeySync(OfflineSaveKeys.KEY_SAVE_JSON, legacyJson)

        val repo = OfflineGameRepository(storage)
        repo.ensurePlayerInitialized().getOrThrow()
        val loaded = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        assertNotNull(loaded)
        assertEquals("LegacyRanger", loaded.callsign)
        // Global supplyKeys MUST remain completely untouched (never migrated into dungeon keys)
        assertEquals(11L, loaded.supplyKeys)
        assertEquals(0L, DungeonSupplyChestEngine.keyBalanceForDungeon(loaded, mmbDungeonId))
        assertTrue(loaded.gridDungeonSupplyKeys.isEmpty())
        assertTrue(loaded.gridDungeonSupplyChestsOpened.isEmpty())
        assertEquals(3L, loaded.gridDungeonChestsOpened)
    }

    @Test
    fun t13_existing120CreditDungeonCrateRemainsUnchangedAndSeparate() = runBlocking {
        val (repo, _) = freshOfflineRepo()
        val week = GridDungeonShopCatalog.currentIsoWeekKey()
        val ready = discoverAll13Secrets(repo, week)
        // Earn 1 Machine Moon Base key AND 200 Grid Credits via room claim
        repo.claimSecretHunterReward(ready, SecretHunterRewardChoice.SUPPLY_CHEST_KEY, week).getOrThrow()
        val withKey = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        repo.claimGridDungeonRoomReward(
            profile = withKey,
            roomId = "M1_B1",
            credits = 200L,
            powerCoins = 100L,
            morphinCrystals = 0,
            zordShards = emptyMap(),
            bonusMaterials = emptyMap(),
            weeklyItemId = null,
            weekKey = week,
        ).getOrThrow()

        val beforeCrate = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(beforeCrate.gridDungeonCredits >= GridDungeonCatalog.DUNGEON_CHEST_CREDIT_COST)
        val globalKeysBefore = beforeCrate.supplyKeys
        val mmbKeysBefore = DungeonSupplyChestEngine.keyBalanceForDungeon(beforeCrate, mmbDungeonId)
        val creditsBefore = beforeCrate.gridDungeonCredits

        val crateBundle = repo.openGridDungeonChest(beforeCrate).getOrThrow()
        val afterCrate = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // 120-credit crate consumed 120 credits + credited its bundle, incremented gridDungeonChestsOpened,
        // and did NOT touch Machine Moon Base keys or global supplyKeys
        assertEquals(
            creditsBefore - GridDungeonCatalog.DUNGEON_CHEST_CREDIT_COST + crateBundle.gridDungeonCreditsEarned,
            afterCrate.gridDungeonCredits,
        )
        assertEquals(1L, afterCrate.gridDungeonChestsOpened)
        assertEquals(0L, DungeonSupplyChestEngine.chestsOpenedForDungeon(afterCrate, mmbDungeonId))
        assertEquals(mmbKeysBefore, DungeonSupplyChestEngine.keyBalanceForDungeon(afterCrate, mmbDungeonId))
        assertEquals(globalKeysBefore, afterCrate.supplyKeys)
    }

    @Test
    fun t14_globalSupplyPodAndSeasonalPodBehaviorUnchangedAndIsolatedFromDungeonKeys() = runBlocking {
        val (repo, _) = freshOfflineRepo()
        val week = GridDungeonShopCatalog.currentIsoWeekKey()
        val ready = discoverAll13Secrets(repo, week)
        repo.claimSecretHunterReward(ready, SecretHunterRewardChoice.SUPPLY_CHEST_KEY, week).getOrThrow()

        val profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        val globalBefore = profile.supplyKeys
        val mmbBefore = DungeonSupplyChestEngine.keyBalanceForDungeon(profile, mmbDungeonId)
        assertTrue("Profile should have >= 2 global supplyKeys for pod tests", globalBefore >= 2L)
        assertEquals(1L, mmbBefore)

        // Open standard Supply Pod using global supplyKeys
        repo.openSupplyPod(
            profile = profile,
            ownedRangers = rangers,
            ownedZords = zords,
            isMegaPod = false,
        ).getOrThrow()
        val afterStandardPod = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(globalBefore - 1L, afterStandardPod.supplyKeys)
        assertEquals(mmbBefore, DungeonSupplyChestEngine.keyBalanceForDungeon(afterStandardPod, mmbDungeonId))

        // Open Seasonal Supply Pod using global supplyKeys
        repo.openSeasonalSupplyPod(
            profile = afterStandardPod,
            ownedRangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first(),
            ownedZords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first(),
            season = RangerSeason.MMPR,
            useCrystals = false,
        ).getOrThrow()
        val afterSeasonalPod = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(globalBefore - 2L, afterSeasonalPod.supplyKeys)
        assertEquals(mmbBefore, DungeonSupplyChestEngine.keyBalanceForDungeon(afterSeasonalPod, mmbDungeonId))
    }

    @Test
    fun t15_futureDungeonDefinesOwnIsolatedKeyAndChestWithoutSharingMachineMoonBaseBalance() {
        val subcraftDungeonId = GridDungeonId.SUBCRAFT.id
        val subcraftChest = DungeonSupplyChestDef(
            chestId = "supply_chest_subcraft",
            owningDungeonId = subcraftDungeonId,
            dungeonDisplayName = "The Subcraft",
            chestTitle = "Subcraft Supply Chest",
            keyDisplayName = "Subcraft Supply Chest Key",
            description = "Exclusive special Supply Chest owned by The Subcraft.",
            keyCost = 1L,
            guaranteedGridCredits = 110L,
            guaranteedPowerCoins = 900L,
            guaranteedMorphinCrystals = 30,
            guaranteedMaterials = mapOf(ZordMaterialId.X to 4),
        )

        // Start with 2 Machine Moon Base keys and 0 Subcraft keys
        var profile = PlayerProfile(
            userId = "future_dungeon_tester",
            supplyKeys = 8L,
            gridDungeonWeekKey = "2026-W50",
        )
        profile = DungeonSupplyChestEngine.grantDungeonSupplyKey(profile, mmbDungeonId, 2L).getOrThrow()

        // Machine Moon Base keys MUST NOT open Subcraft's chest
        val crossOpenAttempt1 = DungeonSupplyChestEngine.computeOpenDungeonSupplyChestMutation(
            profile = profile,
            chestDef = subcraftChest,
            presentingDungeonId = subcraftDungeonId,
            redemptionId = "future_fail_1",
            weekKey = "2026-W50",
        )
        assertTrue(crossOpenAttempt1.isFailure)
        assertEquals(2L, DungeonSupplyChestEngine.keyBalanceForDungeon(profile, mmbDungeonId))

        // Grant 1 Subcraft key — does NOT change Machine Moon Base keys or global supplyKeys
        profile = DungeonSupplyChestEngine.grantDungeonSupplyKey(profile, subcraftDungeonId, 1L).getOrThrow()
        assertEquals(2L, DungeonSupplyChestEngine.keyBalanceForDungeon(profile, mmbDungeonId))
        assertEquals(1L, DungeonSupplyChestEngine.keyBalanceForDungeon(profile, subcraftDungeonId))
        assertEquals(8L, profile.supplyKeys)

        // Open Subcraft chest — consumes ONLY 1 Subcraft key; Machine Moon Base still has 2 keys!
        val subcraftOpen = DungeonSupplyChestEngine.computeOpenDungeonSupplyChestMutation(
            profile = profile,
            chestDef = subcraftChest,
            presentingDungeonId = subcraftDungeonId,
            redemptionId = "future_ok_1",
            weekKey = "2026-W50",
            random = Random(7),
        ).getOrThrow()
        profile = subcraftOpen.updatedProfile

        assertEquals(0L, DungeonSupplyChestEngine.keyBalanceForDungeon(profile, subcraftDungeonId))
        assertEquals(1L, DungeonSupplyChestEngine.chestsOpenedForDungeon(profile, subcraftDungeonId))
        assertEquals(2L, DungeonSupplyChestEngine.keyBalanceForDungeon(profile, mmbDungeonId))
        assertEquals(0L, DungeonSupplyChestEngine.chestsOpenedForDungeon(profile, mmbDungeonId))
        assertEquals(8L, profile.supplyKeys)
        assertEquals(110L, subcraftOpen.rewards.gridDungeonCreditsEarned)
    }
}
