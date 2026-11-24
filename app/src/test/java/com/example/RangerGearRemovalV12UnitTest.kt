package com.example

import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.CampaignCatalog
import com.example.model.GameCatalog
import com.example.model.OwnedRanger
import com.example.model.PlayerProfile
import com.example.model.RangerMasteryCatalog
import com.example.model.RangerStarAndPrestigeCatalog
import com.example.model.RosterOrganizer
import com.example.model.RosterSortDirection
import com.example.model.RosterSortOption
import com.example.model.ZordUpgradeKind
import com.example.viewmodel.CombatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprehensive verification suite for Ranger Gear Removal & Progression Streamlining:
 * 1. Legacy save compatibility (`gearTier` ignored safely on deserialization with zero stat leakage)
 * 2. Streamlined 3-pillar Ranger Progression:
 *    - Standard Leveling (Lv.1..100) + Level 50/100 milestones & unique abilities preserved
 *    - 5-Star Advancement using excess Ranger-specific shards (independent per Ranger, no Zord/Ranger shard crossover)
 *    - Uncapped Prestige Progression post-5★ (resets stars to 1★, increments prestigeLevel without cap, permanent HP/ATK/DEF/SPD scaling)
 * 3. Preservation of Zord upgrades & shared resources (upgradeCores, zordAlloys)
 * 4. CombatViewModel & RosterOrganizer integration with Star/Prestige bonuses
 * 5. Complete independence of Level-Up, Star-Up, and Prestige across all state combinations
 */
class RangerGearRemovalV12UnitTest {

    @Test
    fun legacySaveContainingRemovedGearTierDeserializesCleanlyWithoutGearLeakage() = runTest {
        val storage = InMemoryOfflineStorage()
        val seedRepo = OfflineGameRepository(storage)
        assertTrue(seedRepo.ensurePlayerInitialized().isSuccess)

        val starterId = seedRepo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!.squadIds.first()

        // Inject a legacy JSON snapshot containing removed `"gearTier": 5` into storage
        val currentJson = storage.readStateJson()!!
        val legacyJson = currentJson.replace(
            """"prestigeLevel":0""",
            """"gearTier":5,"prestigeLevel":0""",
        )
        assertTrue(legacyJson.contains(""""gearTier":5"""))
        storage.writeStateJson(legacyJson)

        val restoredRepo = OfflineGameRepository(storage)
        assertTrue(restoredRepo.ensurePlayerInitialized().isSuccess)
        val restoredRangers = restoredRepo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val starterOwned = restoredRangers.first { it.rangerId == starterId }
        assertTrue(starterOwned.unlocked)
        assertEquals(0L, starterOwned.prestigeLevel)

        // Power equals clean base formula without any phantom gear multiplier
        val starterDef = GameCatalog.getRanger(starterId)!!
        val cleanOwned = OwnedRanger(rangerId = starterId, unlocked = true, level = starterOwned.level, stars = starterOwned.stars, prestigeLevel = 0L)
        assertEquals(
            GameCatalog.computeRangerPower(starterDef, cleanOwned),
            GameCatalog.computeRangerPower(starterDef, starterOwned),
        )
    }

    @Test
    fun standardLevelingFiveStarShardAdvancementAndUncappedPrestigeWorkEndToEnd() = runTest {
        val storage = InMemoryOfflineStorage()
        val repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val uid = OfflineGameRepository.OFFLINE_USER_ID

        // Grant abundant Power Coins and Ranger-specific shards for the first unlocked starter via battle rewards
        var profile = repo.observeProfile(uid).first()!!
        val targetId = profile.squadIds.first()
        val otherId = profile.squadIds.last()
        assertTrue(
            repo.recordBattleRewards(
                profile = profile,
                coinsDelta = 50_000,
                crystalsDelta = 0,
                keysDelta = 0,
                passXpDelta = 0,
                alloysDelta = 0,
                coresDelta = 0,
                playerXpDelta = 0,
                shardTargetId = targetId,
                shardAmount = 320,
                isZordShard = false,
                isMissionVictory = false,
            ).isSuccess,
        )

        profile = repo.observeProfile(uid).first()!!
        var targetOwned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
        val otherBefore = repo.observeOwnedRangers(uid).first().first { it.rangerId == otherId }
        val targetDef = GameCatalog.getRanger(targetId)!!
        val powerBeforeTrain = GameCatalog.computeRangerPower(targetDef, targetOwned)

        // 1. Standard Ranger Leveling
        assertTrue(repo.trainRangerLevel(profile, targetOwned).isSuccess)
        profile = repo.observeProfile(uid).first()!!
        targetOwned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
        assertEquals(2L, targetOwned.level)
        assertTrue(GameCatalog.computeRangerPower(targetDef, targetOwned) > powerBeforeTrain)

        // Cannot Prestige before reaching 5★
        val pre5StarPrestige = repo.prestigeRanger(profile, targetOwned)
        assertTrue(pre5StarPrestige.isFailure)

        // 2. Five-Star Advancement (1★ -> 2★ -> 3★ -> 4★ -> 5★) strictly using targetId shards
        for (expectedStar in 2L..5L) {
            profile = repo.observeProfile(uid).first()!!
            targetOwned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
            assertTrue(repo.unlockOrStarUpRanger(profile, targetOwned, unlockShardsCost = 10).isSuccess)
            targetOwned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
            assertEquals(expectedStar, targetOwned.stars)
        }
        // Star progression stayed strictly independent per Ranger (other squad Ranger untouched)
        val otherAfter = repo.observeOwnedRangers(uid).first().first { it.rangerId == otherId }
        assertEquals(otherBefore.stars, otherAfter.stars)
        assertEquals(otherBefore.prestigeLevel, otherAfter.prestigeLevel)

        // 3. First Prestige at 5★ -> resets stars to 1★, increments prestigeLevel to 1
        profile = repo.observeProfile(uid).first()!!
        targetOwned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
        val prestige1Res = repo.prestigeRanger(profile, targetOwned)
        assertTrue(prestige1Res.isSuccess)
        assertTrue(prestige1Res.getOrNull()?.contains("P1") == true)

        targetOwned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
        assertEquals(1L, targetOwned.stars)
        assertEquals(1L, targetOwned.prestigeLevel)

        // Advance back to 5★ and Prestige a second time (P2) to prove multi-cycle progression
        for (expectedStar in 2L..5L) {
            profile = repo.observeProfile(uid).first()!!
            targetOwned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
            assertTrue(repo.unlockOrStarUpRanger(profile, targetOwned, unlockShardsCost = 10).isSuccess)
        }
        profile = repo.observeProfile(uid).first()!!
        targetOwned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
        assertEquals(5L, targetOwned.stars)
        assertTrue(repo.prestigeRanger(profile, targetOwned).isSuccess)
        targetOwned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
        assertEquals(1L, targetOwned.stars)
        assertEquals(2L, targetOwned.prestigeLevel)
    }

    @Test
    fun prestigeHasNoArbitraryCapAndScalesNumericalStatsAndCombatStatsCleanly() {
        val redDef = GameCatalog.getRanger("mmpr_red")!!
        val p0 = OwnedRanger(rangerId = "mmpr_red", unlocked = true, level = 50L, stars = 5L, prestigeLevel = 0L)
        val p1 = OwnedRanger(rangerId = "mmpr_red", unlocked = true, level = 50L, stars = 1L, prestigeLevel = 1L)
        val p5 = OwnedRanger(rangerId = "mmpr_red", unlocked = true, level = 50L, stars = 1L, prestigeLevel = 5L)
        val p12 = OwnedRanger(rangerId = "mmpr_red", unlocked = true, level = 50L, stars = 1L, prestigeLevel = 12L)
        val p12FiveStar = p12.copy(stars = 5L)

        // Uncapped Prestige catalog acceptance across high tiers (P5, P12)
        assertTrue(RangerStarAndPrestigeCatalog.canPrestige(p12FiveStar, Long.MAX_VALUE))
        assertEquals(12, RangerStarAndPrestigeCatalog.effectivePrestige(p12FiveStar))

        val b0 = RangerStarAndPrestigeCatalog.evaluateBonuses(p0)
        val b5 = RangerStarAndPrestigeCatalog.evaluateBonuses(p5)
        val b12 = RangerStarAndPrestigeCatalog.evaluateBonuses(p12)

        assertEquals(0.64f, b0.starStatBonusPct, 0.001f)
        assertEquals(0f, b0.prestigeStatBonusPct, 0.001f)
        assertEquals(0, b0.prestigeSpdBonus)

        assertEquals(5 * 0.32f, b5.prestigeStatBonusPct, 0.001f)
        assertEquals(5 * 4, b5.prestigeSpdBonus)

        assertEquals(12 * 0.32f, b12.prestigeStatBonusPct, 0.001f)
        assertEquals(12 * 4, b12.prestigeSpdBonus)
        assertTrue(GameCatalog.computeRangerPower(redDef, p12) > GameCatalog.computeRangerPower(redDef, p5))
        assertTrue(GameCatalog.computeRangerPower(redDef, p5) > GameCatalog.computeRangerPower(redDef, p1))
    }

    @Test
    fun rangerAndZordShardsRemainStrictlyIsolatedAndSharedCoresStillUpgradeZords() = runTest {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val uid = OfflineGameRepository.OFFLINE_USER_ID

        // Award Zord shards to Dino Megazord, check mmpr_pink Ranger shards stayed 0
        var profile = repo.observeProfile(uid).first()!!
        val pinkBefore = repo.observeOwnedRangers(uid).first().first { it.rangerId == "mmpr_pink" }
        assertTrue(
            repo.recordBattleRewards(
                profile = profile,
                coinsDelta = 5_000,
                crystalsDelta = 0,
                keysDelta = 0,
                passXpDelta = 0,
                alloysDelta = 10,
                coresDelta = 10,
                playerXpDelta = 0,
                shardTargetId = "zord_dino_megazord",
                shardAmount = 30,
                isZordShard = true,
                isMissionVictory = false,
            ).isSuccess,
        )
        val pinkAfterZordShards = repo.observeOwnedRangers(uid).first().first { it.rangerId == "mmpr_pink" }
        assertEquals(pinkBefore.shards, pinkAfterZordShards.shards)
        assertFalse(pinkAfterZordShards.unlocked)

        // Zord Reactor Overclock upgrade still consumes shared upgradeCores cleanly
        profile = repo.observeProfile(uid).first()!!
        val coresBefore = profile.upgradeCores
        val dinoZord = repo.observeOwnedZords(uid).first().first { it.zordId == "zord_dino_megazord" }
        assertTrue(
            repo.unlockOrUpgradeZord(
                profile = profile,
                owned = dinoZord,
                unlockShardsCost = 10,
                mode = ZordUpgradeKind.REACTOR_OVERCLOCK.modeKey,
            ).isSuccess,
        )
        val profileAfter = repo.observeProfile(uid).first()!!
        val dinoAfter = repo.observeOwnedZords(uid).first().first { it.zordId == "zord_dino_megazord" }
        assertTrue(profileAfter.upgradeCores < coresBefore)
        assertEquals(dinoZord.reactorTier + 1L, dinoAfter.reactorTier)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun combatViewModelAndRosterOrganizerApplyStarAndPrestigeBonuses() {
        val dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        try {
            val mission = CampaignCatalog.chapters.first().missions.first().toMissionDef()
            val baseOwned = OwnedRanger(rangerId = "mmpr_red", unlocked = true, level = 10L, stars = 1L, prestigeLevel = 0L)
            val prestigedOwned = OwnedRanger(rangerId = "mmpr_red", unlocked = true, level = 10L, stars = 1L, prestigeLevel = 3L)
            val profile = PlayerProfile(userId = "u1", squadIds = listOf("mmpr_red"))

            val vmBase = CombatViewModel()
            vmBase.startMissionBattle(mission, profile, listOf(baseOwned), emptyList())
            val unitBase = vmBase.battleState.value!!.allies.first()

            val vmPrestiged = CombatViewModel()
            vmPrestiged.startMissionBattle(mission, profile, listOf(prestigedOwned), emptyList())
            val unitPrestiged = vmPrestiged.battleState.value!!.allies.first()

            assertTrue(unitPrestiged.maxHp > unitBase.maxHp)
            assertTrue(unitPrestiged.atk > unitBase.atk)
            assertTrue(unitPrestiged.def > unitBase.def)
            assertEquals(unitBase.spd + 3 * RangerStarAndPrestigeCatalog.PRESTIGE_SPD_PER_LEVEL, unitPrestiged.spd)

            // Roster rank sort places Prestiged Ranger ahead of non-prestiged same-star Ranger
            val entries = RosterOrganizer.buildEntries(
                rangers = GameCatalog.rangers,
                ownedRangers = listOf(
                    OwnedRanger(rangerId = "mmpr_green", unlocked = true, level = 10L, stars = 5L, prestigeLevel = 0L),
                    OwnedRanger(rangerId = "mmpr_red", unlocked = true, level = 10L, stars = 1L, prestigeLevel = 2L),
                ),
                squadIds = listOf("mmpr_red", "mmpr_green"),
            )
            val ranked = RosterOrganizer.filterAndSort(
                entries,
                com.example.model.RosterFilterState(
                    sortOption = RosterSortOption.RANK,
                    sortDirection = RosterSortDirection.DESCENDING,
                ),
            )
            assertEquals("mmpr_red", ranked.first().def.id)
            assertEquals(2, ranked.first().prestigeLevel)
            assertNotNull(ranked.first().owned)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun levelUpStarUpAndPrestigeOperateIndependentlyWithoutCrossDependencies() = runTest {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val uid = OfflineGameRepository.OFFLINE_USER_ID

        var profile = repo.observeProfile(uid).first()!!
        val targetId = profile.squadIds.first()

        val targetColor = GameCatalog.getRanger(targetId)!!.gemColor

        // Grant abundant Power Coins, shards (350 total; 1->5 stars consumes 150), and Small crystals for move/weapon baseline
        assertTrue(
            repo.recordBattleRewards(
                profile = profile,
                coinsDelta = 500_000,
                crystalsDelta = 0,
                keysDelta = 0,
                passXpDelta = 0,
                alloysDelta = 0,
                coresDelta = 0,
                playerXpDelta = 0,
                shardTargetId = targetId,
                shardAmount = 350,
                isZordShard = false,
                isMissionVictory = false,
                gemColor = targetColor,
                gemTier = com.example.model.GemTier.SMALL,
                gemAmount = 10,
            ).isSuccess,
        )

        // Upgrade a move & weapon first to verify level/star/prestige never reset or alter weapon/move ranks
        profile = repo.observeProfile(uid).first()!!
        var owned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
        assertTrue(repo.upgradeRangerMove(profile, owned, moveSlot = 0).isSuccess)
        profile = repo.observeProfile(uid).first()!!
        owned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
        assertTrue(repo.upgradeRangerWeapon(profile, owned).isSuccess)
        owned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
        val baselineWeaponRank = owned.weaponRank
        val baselineMoveRanks = owned.moveRanks
        assertEquals(2L, baselineWeaponRank)
        assertEquals(2L, baselineMoveRanks["0"])

        // 1. Star-up 1★ -> 5★ works strictly at Lv.1 (without leveling up first)
        for (expectedStar in 2L..5L) {
            profile = repo.observeProfile(uid).first()!!
            owned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
            assertTrue(repo.unlockOrStarUpRanger(profile, owned, unlockShardsCost = 10).isSuccess)
            owned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
            assertEquals(expectedStar, owned.stars)
            assertEquals(1L, owned.level)
            assertEquals(0L, owned.prestigeLevel)
        }
        assertEquals(200L, owned.shards)

        // Attempting 5★ -> 6★ star-up fails cleanly without mutating state
        profile = repo.observeProfile(uid).first()!!
        assertTrue(repo.unlockOrStarUpRanger(profile, owned, unlockShardsCost = 10).isFailure)

        // 2. Level-up works independently at 5★ P0 without touching stars, prestige, or shards
        assertTrue(repo.trainRangerLevel(profile, owned).isSuccess)
        owned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
        assertEquals(2L, owned.level)
        assertEquals(5L, owned.stars)
        assertEquals(0L, owned.prestigeLevel)
        assertEquals(200L, owned.shards)

        // 3. Prestige succeeds at 5★ regardless of level (Lv.2 < Lv.100), preserves level, shards, weaponRank & moveRanks
        profile = repo.observeProfile(uid).first()!!
        assertTrue(repo.prestigeRanger(profile, owned).isSuccess)
        owned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
        assertEquals(1L, owned.stars)
        assertEquals(1L, owned.prestigeLevel)
        assertEquals(2L, owned.level)
        assertEquals(200L, owned.shards)
        assertEquals(baselineWeaponRank, owned.weaponRank)
        assertEquals(baselineMoveRanks, owned.moveRanks)

        // 4. Both Level-Up and Star-Up continue operating independently post-Prestige (1★ P1)
        profile = repo.observeProfile(uid).first()!!
        assertTrue(repo.trainRangerLevel(profile, owned).isSuccess)
        owned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
        assertEquals(3L, owned.level)
        assertEquals(1L, owned.stars)
        assertEquals(1L, owned.prestigeLevel)

        profile = repo.observeProfile(uid).first()!!
        assertTrue(repo.unlockOrStarUpRanger(profile, owned, unlockShardsCost = 10).isSuccess)
        owned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
        assertEquals(2L, owned.stars)
        assertEquals(3L, owned.level)
        assertEquals(1L, owned.prestigeLevel)
        assertEquals(185L, owned.shards)

        // 5. Level all the way to Lv.100 at 2★ P1, verify star-up still works at max level Lv.100
        while (owned.level < RangerMasteryCatalog.MAX_RANGER_LEVEL.toLong()) {
            profile = repo.observeProfile(uid).first()!!
            assertTrue(repo.trainRangerLevel(profile, owned).isSuccess)
            owned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
        }
        assertEquals(RangerMasteryCatalog.MAX_RANGER_LEVEL.toLong(), owned.level)
        assertEquals(2L, owned.stars)
        assertEquals(1L, owned.prestigeLevel)

        // Level 101 is rejected cleanly
        profile = repo.observeProfile(uid).first()!!
        assertTrue(repo.trainRangerLevel(profile, owned).isFailure)

        // Star-up 2★ -> 3★ still works cleanly at Lv.100 P1
        assertTrue(repo.unlockOrStarUpRanger(profile, owned, unlockShardsCost = 10).isSuccess)
        owned = repo.observeOwnedRangers(uid).first().first { it.rangerId == targetId }
        assertEquals(3L, owned.stars)
        assertEquals(RangerMasteryCatalog.MAX_RANGER_LEVEL.toLong(), owned.level)
        assertEquals(1L, owned.prestigeLevel)
        assertEquals(baselineWeaponRank, owned.weaponRank)
        assertEquals(baselineMoveRanks, owned.moveRanks)
    }

    @Test
    fun shardProgressTargetHandlesLockedMidStarFiveStarAndPostPrestigeStates() {
        val redDef = GameCatalog.getRanger("mmpr_red")!!

        val locked = OwnedRanger(rangerId = "mmpr_red", unlocked = false, shards = 8L, stars = 1L)
        assertEquals(redDef.unlockShards.toLong(), RangerStarAndPrestigeCatalog.shardProgressTarget(redDef, locked))

        assertEquals(15L, RangerStarAndPrestigeCatalog.shardProgressTarget(redDef, OwnedRanger(rangerId = "mmpr_red", unlocked = true, stars = 1L)))
        assertEquals(30L, RangerStarAndPrestigeCatalog.shardProgressTarget(redDef, OwnedRanger(rangerId = "mmpr_red", unlocked = true, stars = 2L)))
        assertEquals(45L, RangerStarAndPrestigeCatalog.shardProgressTarget(redDef, OwnedRanger(rangerId = "mmpr_red", unlocked = true, stars = 3L)))
        assertEquals(60L, RangerStarAndPrestigeCatalog.shardProgressTarget(redDef, OwnedRanger(rangerId = "mmpr_red", unlocked = true, stars = 4L)))

        // 5★ Ranger has no further star target (must Prestige first) even with 100+ shards
        val fiveStarWithExcess = OwnedRanger(rangerId = "mmpr_red", unlocked = true, stars = 5L, shards = 120L, prestigeLevel = 0L)
        assertNull(RangerStarAndPrestigeCatalog.shardProgressTarget(redDef, fiveStarWithExcess))

        // After Prestige resets to 1★ P1, star progression shard target resumes at 15L
        val prestigedOneStar = fiveStarWithExcess.copy(stars = 1L, prestigeLevel = 1L)
        assertEquals(15L, RangerStarAndPrestigeCatalog.shardProgressTarget(redDef, prestigedOneStar))
    }
}
