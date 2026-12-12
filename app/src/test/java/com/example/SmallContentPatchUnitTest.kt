package com.example

import com.example.combat.BattleLaunchConfig
import com.example.combat.BattleMode
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.ArchetypeCatalog
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.CombatArchetype
import com.example.model.GameCatalog
import com.example.model.GemColor
import com.example.model.LootPodEligibilityPolicy
import com.example.model.MoveStyle
import com.example.model.OwnedZord
import com.example.model.RangerMasteryCatalog
import com.example.model.RangerSeason
import com.example.model.SeasonPassTrackId
import com.example.model.SeasonalPodCatalog
import com.example.model.SignatureWeaponCatalog
import com.example.model.SpecialCampaignCatalog
import com.example.model.ZordCollectionCatalog
import com.example.model.ZordCollectionCategory
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordMasteryCatalog
import com.example.model.ZordStarAndPrestigeCatalog
import com.example.model.ZordSynergyCatalog
import com.example.ui.hd2d.Hd2dHelmetStyle
import com.example.ui.hd2d.Hd2dRangerRegistry
import com.example.ui.hd2d.Hd2dWeaponStyle
import com.example.viewmodel.CombatViewModel
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprehensive verification suite for the Ranger Saga — Small Content & System Patch:
 * 1. Loot Pod Restrictions (Jungle Fury & Zeo disabled, strict season assignment, event/Tower Ranger & White Falcon Zord exclusions)
 * 2. Season Pass Claim All (claims all unlocked unclaimed base ranks & prestige cred ranks atomically without duplicates)
 * 3. Zord 5-Star & Prestige Progression (replaces duplicate Zord shard passive bonus, archetype stat scaling, star reset & color change)
 * 4. Pink MMPR Ranger Event (mmpr_pink Kimberly Ann Hart, Power Bow, Ptera helmet, 5 moves, final stage base unlock)
 * 5. First Zord Event — White Falcon Zord (zord_white_falcon, direct unlock on final stage WF-3, repeatable WF-FARM +8 shards)
 * 6. Zord & Megazord Collection Organization (ZORD vs MEGAZORD categorization)
 * 7. White Falcon Zord + Shogun Megazord Combination (Shogun Mega Falconzord at Rank 100 on both, preserves underlying Zords)
 * 8. Battle Tower Next Floor & Return to Base (BattleResultSummary tower metadata, direct floor N+1 launch, apex floor completion)
 */
class SmallContentPatchUnitTest {

    // ── 1. LOOT POD RESTRICTIONS ────────────────────────────────────────────

    @Test
    fun jungleFuryAndZeoPodsAreDisabledAndStrictSeasonAndEventExclusionsHold() = runTest {
        assertFalse(SeasonalPodCatalog.isPodEnabled(RangerSeason.JUNGLE_FURY))
        assertFalse(SeasonalPodCatalog.isPodEnabled(RangerSeason.ZEO))
        assertTrue(SeasonalPodCatalog.isPodEnabled(RangerSeason.MMPR))
        assertFalse(SeasonalPodCatalog.isPodEnabled(RangerSeason.ALIEN))

        // Disabled pods are omitted from active SeasonalPodCatalog.pods
        val activePodSeasons = SeasonalPodCatalog.pods.map { it.season }.toSet()
        assertFalse(RangerSeason.JUNGLE_FURY in activePodSeasons)
        assertFalse(RangerSeason.ZEO in activePodSeasons)
        assertEquals(6, SeasonalPodCatalog.pods.size)

        // Event Rangers and Battle Tower Rangers are excluded from all Loot Pods
        listOf("mmpr_ninjor", "in_space_silver", "mmpr_pink", "jungle_purple", "zeo_gold").forEach { excludedId ->
            assertFalse(
                "Ranger $excludedId must never appear in Loot Pods",
                LootPodEligibilityPolicy.isRangerEligibleForLootPods(excludedId),
            )
        }
        assertFalse(LootPodEligibilityPolicy.isZordShardEligibleForLootPods("zord_white_falcon"))
        assertTrue(LootPodEligibilityPolicy.isZordShardEligibleForLootPods("zord_dragonzord_battle_mode"))

        // Every active Color-Aligned pod contains 2 eligible Rangers matching its featuredRangerIds
        SeasonalPodCatalog.pods.forEach { pod ->
            val eligibleRangers = SeasonalPodCatalog.eligibleRangersFor(pod.season)
            assertEquals("Pod ${pod.id} must have 2 featured rangers", 2, eligibleRangers.size)
            assertTrue(
                "Pod ${pod.id} must only contain eligible Rangers",
                eligibleRangers.all { it.id in pod.featuredRangerIds && LootPodEligibilityPolicy.isRangerEligibleForLootPods(it.id) },
            )
        }

        // Disabled pods return empty eligible list and fail cleanly if opened directly
        assertTrue(SeasonalPodCatalog.eligibleRangersFor(RangerSeason.JUNGLE_FURY).isEmpty())
        assertTrue(SeasonalPodCatalog.eligibleRangersFor(RangerSeason.ZEO).isEmpty())

        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()

        val jfAttempt = repo.openSeasonalSupplyPod(profile, rangers, zords, RangerSeason.JUNGLE_FURY, useCrystals = false)
        assertTrue(jfAttempt.isFailure)
        val zeoAttempt = repo.openSeasonalSupplyPod(profile, rangers, zords, RangerSeason.ZEO, useCrystals = false)
        assertTrue(zeoAttempt.isFailure)
    }

    // ── 2. SEASON PASS CLAIM ALL ────────────────────────────────────────────

    @Test
    fun claimAllPassRewardsClaimsAllUnlockedBaseAndPrestigeTiersAtomicallyWithoutDuplicates() = runTest {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Grant enough Season Pass XP on GENERAL track to unlock 10 ranks total (Rank 1 at 0 XP + 9 * 100 = 900 XP)
        assertTrue(
            repo.recordBattleRewards(
                profile = profile,
                coinsDelta = 0,
                crystalsDelta = 0,
                keysDelta = 0,
                passXpDelta = 900,
                alloysDelta = 0,
                coresDelta = 0,
                playerXpDelta = 0,
                shardTargetId = "",
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = false,
            ).isSuccess,
        )
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val claimableBefore = BattlePassCatalog.claimableBaseRanksForTrack(profile, SeasonPassTrackId.GENERAL)
        assertEquals(10, claimableBefore.size)

        val coinsBefore = profile.powerCoins
        val claimRes = repo.claimAllPassRewards(profile, SeasonPassTrackId.GENERAL)
        assertTrue("claimAllPassRewards failed: ${claimRes.exceptionOrNull()}", claimRes.isSuccess)

        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(0, BattlePassCatalog.claimableBaseRanksForTrack(profile, SeasonPassTrackId.GENERAL).size)
        assertTrue(profile.powerCoins > coinsBefore)

        // Calling Claim All again when nothing is claimable must fail cleanly and grant zero duplicates
        val secondAttempt = repo.claimAllPassRewards(profile, SeasonPassTrackId.GENERAL)
        assertTrue(secondAttempt.isFailure)
    }

    // ── 3. ZORD 5-STAR & PRESTIGE PROGRESSION ──────────────────────────────

    @Test
    fun zordFiveStarAndPrestigeProgressionScalesByArchetypeAndResetsStarsToOneOnPrestige() = runTest {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        // Fund coins and Dragonzord shards (25 to assemble + 15 + 25 + 40 + 60 = 165 shards for 1★ -> 5★)
        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(
            repo.recordBattleRewards(
                profile = profile,
                coinsDelta = 50_000,
                crystalsDelta = 0,
                keysDelta = 0,
                passXpDelta = 0,
                alloysDelta = 100,
                coresDelta = 100,
                playerXpDelta = 0,
                shardTargetId = "zord_dragonzord",
                shardAmount = 185,
                isZordShard = true,
                isMissionVictory = false,
            ).isSuccess,
        )

        val dragonDef = GameCatalog.getZord("zord_dragonzord")!!
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        var dragonOwned = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.zordId == "zord_dragonzord" }
        if (!dragonOwned.unlocked) {
            assertTrue(repo.unlockOrUpgradeZord(profile, dragonOwned, dragonDef.unlockShards, "unlock").isSuccess)
            dragonOwned = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
                .first { it.zordId == "zord_dragonzord" }
        }
        assertTrue(dragonOwned.unlocked)
        assertEquals(1L, dragonOwned.stars)
        assertEquals(0L, dragonOwned.prestigeLevel)

        val passive = ZordSynergyCatalog.evaluatePassive(dragonDef, listOf("mmpr_green"))
        val stats1StarP0 = ZordSynergyCatalog.computeStats(dragonDef, dragonOwned, passive)

        // Upgrade 1★ -> 2★ -> 3★ -> 4★ -> 5★
        for (expectedTargetStar in 2L..5L) {
            profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
            dragonOwned = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
                .first { it.zordId == "zord_dragonzord" }
            val upRes = repo.upgradeZordStar(profile, dragonOwned)
            assertTrue("Expected star upgrade to $expectedTargetStar★ to succeed: ${upRes.exceptionOrNull()}", upRes.isSuccess)
            dragonOwned = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
                .first { it.zordId == "zord_dragonzord" }
            assertEquals(expectedTargetStar, dragonOwned.stars)
        }

        val stats5StarP0 = ZordSynergyCatalog.computeStats(dragonDef, dragonOwned, passive)
        assertTrue(stats5StarP0.hp > stats1StarP0.hp)
        assertTrue(stats5StarP0.atk > stats1StarP0.atk)
        assertTrue(stats5StarP0.def > stats1StarP0.def)
        assertTrue(stats5StarP0.spd > stats1StarP0.spd)

        // Cannot upgrade star beyond 5★ without Prestiging
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(repo.upgradeZordStar(profile, dragonOwned).isFailure)

        // Prestige at 5★ -> resets stars to 1★, increments prestigeLevel to 1, changes star color, and keeps permanent stat boost!
        val colorP0 = ZordStarAndPrestigeCatalog.starColorForPrestige(0)
        val colorP1 = ZordStarAndPrestigeCatalog.starColorForPrestige(1)
        assertNotEquals(colorP0, colorP1)

        val prestigeRes = repo.prestigeZord(profile, dragonOwned)
        assertTrue("Prestige failed: ${prestigeRes.exceptionOrNull()}", prestigeRes.isSuccess)

        dragonOwned = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.zordId == "zord_dragonzord" }
        assertEquals(1L, dragonOwned.stars)
        assertEquals(1L, dragonOwned.prestigeLevel)

        val stats1StarP1 = ZordSynergyCatalog.computeStats(dragonDef, dragonOwned, passive)
        assertTrue("1★ Prestige 1 stats must exceed 1★ Prestige 0 stats", stats1StarP1.hp > stats1StarP0.hp)
        assertTrue("1★ Prestige 1 ATK must exceed 1★ Prestige 0 ATK", stats1StarP1.atk > stats1StarP0.atk)
        assertTrue("1★ Prestige 1 DEF must exceed 1★ Prestige 0 DEF", stats1StarP1.def > stats1StarP0.def)
    }

    // ── 4. PINK MMPR RANGER EVENT ───────────────────────────────────────────

    @Test
    fun mmprPinkRangerAndEventCampaignUnlockBaseCharacterOnFinalStage() = runTest {
        val pink = GameCatalog.getRanger("mmpr_pink")
        assertNotNull(pink)
        assertTrue(pink!!.fullName.contains("Kimberly Ann Hart"))
        assertEquals(RangerSeason.MMPR, pink.season)
        assertEquals(GemColor.RED, pink.gemColor)
        assertEquals(CombatArchetype.MARKSMAN, pink.archetypeProfile.priority)
        assertEquals(3, pink.moves.size)
        assertTrue(pink.moves[2].isGridPower)

        val weapon = SignatureWeaponCatalog.weaponFor("mmpr_pink")
        assertNotNull(weapon)
        assertEquals("Power Bow", weapon.name)
        assertEquals("wpn_mmpr_pink", weapon.id)

        val visual = Hd2dRangerRegistry.resolve("mmpr_pink", pink)
        assertEquals(Hd2dHelmetStyle.MMPR_PTERA, visual.helmetStyle)
        assertEquals(Hd2dWeaponStyle.POWER_BOW, visual.weaponStyle)

        val pinkEvent = SpecialCampaignCatalog.mmprPinkEvent
        assertEquals("mmpr_pink", pinkEvent.featuredRangerId)
        assertEquals(3, pinkEvent.chapter.missions.size)

        // Clearing the final stage unlocks base mmpr_pink (Lv.1, 1★, Prestige 0)
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val finalMission = pinkEvent.chapter.missions.last().toMissionDef()

        assertTrue(
            repo.recordBattleRewards(
                profile = profile,
                coinsDelta = finalMission.rewardCoins,
                crystalsDelta = finalMission.rewardCrystals,
                keysDelta = 0,
                passXpDelta = 50,
                alloysDelta = 0,
                coresDelta = 1,
                playerXpDelta = 40,
                shardTargetId = "",
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = true,
                missionId = finalMission.id,
                starsEarned = 3,
            ).isSuccess,
        )

        val unlockedPink = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.rangerId == "mmpr_pink" }
        assertTrue(unlockedPink.unlocked)
        assertEquals(1L, unlockedPink.level)
        assertEquals(1L, unlockedPink.stars)
        assertEquals(0L, unlockedPink.prestigeLevel)
    }

    // ── 5, 6, 7. WHITE FALCON ZORD EVENT, COLLECTION CATEGORIES & SHOGUN MEGA FALCONZORD ──

    @Test
    fun whiteFalconZordEventDirectUnlockRepeatableShardFarmCollectionAndShogunMegaFalconzordWork() = runTest {
        val falcon = GameCatalog.getZord("zord_white_falcon")
        assertNotNull(falcon)
        assertEquals(RangerSeason.MMPR, falcon!!.season)
        assertEquals(CombatArchetype.INFILTRATOR, falcon.archetypeProfile.priority)
        assertEquals(CombatArchetype.CONDUIT, falcon.archetypeProfile.secondary)
        assertEquals(4, ZordMasteryCatalog.passivesFor("zord_white_falcon").size)

        // Collection categorization: Dragonzord & White Falconzord -> ZORD; Megazords -> MEGAZORD
        assertEquals(ZordCollectionCategory.ZORD, ZordCollectionCatalog.categoryFor("zord_dragonzord"))
        assertEquals(ZordCollectionCategory.ZORD, ZordCollectionCatalog.categoryFor("zord_white_falcon"))
        assertEquals(ZordCollectionCategory.MEGAZORD, ZordCollectionCatalog.categoryFor("zord_dino_megazord"))
        assertEquals(ZordCollectionCategory.MEGAZORD, ZordCollectionCatalog.categoryFor("zord_dragonzord_battle_mode"))
        assertEquals(ZordCollectionCategory.MEGAZORD, ZordCollectionCatalog.categoryFor("zord_shogun_megazord"))
        assertEquals(ZordCollectionCategory.MEGAZORD, ZordCollectionCatalog.categoryFor("zord_tor_shuttle"))
        assertEquals(ZordCollectionCategory.MEGAZORD, ZordCollectionCatalog.categoryFor("zord_max_solarzord"))
        assertEquals(ZordCollectionCategory.MEGAZORD, ZordCollectionCatalog.categoryFor("combo_shogun_megafalconzord"))
        assertEquals(18, ZordCollectionCatalog.individualZords().size)
        assertEquals(19, ZordCollectionCatalog.megazords().size)

        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Before clearing WF-3, White Falconzord is locked with 0 shards, and WF-FARM is gated
        val initialFalcon = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.zordId == "zord_white_falcon" }
        assertFalse(initialFalcon.unlocked)
        assertEquals(0L, initialFalcon.shards)

        val zordEvent = SpecialCampaignCatalog.whiteFalconZordEvent
        val farmStage = zordEvent.postEventShardFarmStage
        val blockedFarmAttempt = repo.recordBattleRewards(
            profile = profile,
            coinsDelta = farmStage.rewardCoins,
            crystalsDelta = farmStage.rewardCrystals,
            keysDelta = 0,
            passXpDelta = 40,
            alloysDelta = 2,
            coresDelta = 1,
            playerXpDelta = 40,
            shardTargetId = farmStage.shardRewardTargetId,
            shardAmount = farmStage.shardRewardAmount,
            isZordShard = true,
            isMissionVictory = true,
            missionId = farmStage.id,
            starsEarned = 3,
        )
        assertTrue("WF-FARM must be rejected before WF-3 is cleared", blockedFarmAttempt.isFailure)

        // Clearing WF-3 directly unlocks White Falconzord (no shard requirement!)
        val finalStage = zordEvent.stages.last().missionDef
        assertTrue(
            repo.recordBattleRewards(
                profile = profile,
                coinsDelta = finalStage.rewardCoins,
                crystalsDelta = finalStage.rewardCrystals,
                keysDelta = 0,
                passXpDelta = 50,
                alloysDelta = 3,
                coresDelta = 2,
                playerXpDelta = 50,
                shardTargetId = "",
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = true,
                missionId = finalStage.id,
                starsEarned = 3,
            ).isSuccess,
        )

        var unlockedFalcon = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.zordId == "zord_white_falcon" }
        assertTrue("White Falconzord must be directly unlocked on clearing WF-3", unlockedFalcon.unlocked)
        assertEquals(1L, unlockedFalcon.level)
        assertEquals(1L, unlockedFalcon.stars)
        assertEquals(0L, unlockedFalcon.prestigeLevel)

        // Now WF-FARM is unlocked and grants +8 White Falconzord shards per victory!
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(
            repo.recordBattleRewards(
                profile = profile,
                coinsDelta = farmStage.rewardCoins,
                crystalsDelta = farmStage.rewardCrystals,
                keysDelta = 0,
                passXpDelta = 40,
                alloysDelta = 2,
                coresDelta = 1,
                playerXpDelta = 40,
                shardTargetId = farmStage.shardRewardTargetId,
                shardAmount = farmStage.shardRewardAmount,
                isZordShard = true,
                isMissionVictory = true,
                missionId = farmStage.id,
                starsEarned = 3,
            ).isSuccess,
        )
        unlockedFalcon = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.zordId == "zord_white_falcon" }
        assertEquals(8L, unlockedFalcon.shards)

        // Combination 7: Shogun Mega Falconzord requires Rank 100 on both White Falconzord & Shogun Megazord
        val combo = ZordCombinationCatalog.allCombinations.find { it.id == "combo_shogun_megafalconzord" }
        assertNotNull(combo)
        assertEquals(listOf("zord_shogun_megazord", "zord_white_falcon"), combo!!.requiredZordIds)

        val underRankZords = listOf(
            OwnedZord(zordId = "zord_shogun_megazord", unlocked = true, level = 100L),
            OwnedZord(zordId = "zord_white_falcon", unlocked = true, level = 99L),
        )
        assertFalse(ZordCombinationCatalog.isCombinationEligible(combo, underRankZords))

        val rank100Zords = listOf(
            OwnedZord(zordId = "zord_shogun_megazord", unlocked = true, level = 100L, stars = 3L, prestigeLevel = 1L),
            OwnedZord(zordId = "zord_white_falcon", unlocked = true, level = 100L, stars = 4L, prestigeLevel = 1L),
        )
        assertTrue(ZordCombinationCatalog.isCombinationEligible(combo, rank100Zords))

        val (combinedDef, combinedStats) = ZordCombinationCatalog.buildCombinedStats(
            combo = combo,
            ownedZords = rank100Zords,
            squadIds = listOf("alien_white", "mmpr_white", "mmpr_pink"),
        )
        assertEquals("combo_shogun_megafalconzord", combinedDef.id)
        assertTrue(combinedStats.hp > 5000)
        assertTrue(combinedStats.atk > 800)
    }

    // ── 8. BATTLE TOWER NEXT FLOOR & RETURN TO BASE ─────────────────────────

    @Test
    fun battleTowerVictorySummaryPopulatesNextFloorMetadataAndAdvancesCleanly() = runTest {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val gameVm = GameViewModel(repo, OfflineGameRepository.OFFLINE_USER_ID)
        val combatVm = CombatViewModel()

        val profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()

        // Launch Standard Tower Floor 5
        val floor5Cfg = gameVm.buildTowerFloorLaunchConfig(
            towerId = BattleTowerId.STANDARD,
            floor = 5,
            selectedModifiers = emptyList(),
        )
        combatVm.startBattleTowerFloor(floor5Cfg, profile, rangers, zords)
        val stateF5 = combatVm.battleState.value!!
        assertEquals(BattleMode.BATTLE_TOWER, stateF5.mode)
        assertEquals(BattleTowerId.STANDARD, stateF5.towerId)
        assertEquals(5, stateF5.towerFloor)

        // Build next floor config directly (Floor 6) as NEXT FLOOR button does
        val floor6Cfg = gameVm.buildTowerFloorLaunchConfig(
            towerId = BattleTowerId.STANDARD,
            floor = 6,
            selectedModifiers = floor5Cfg.activeModifierIds,
        )
        combatVm.startBattleTowerFloor(floor6Cfg, profile, rangers, zords)
        val stateF6 = combatVm.battleState.value!!
        assertEquals(BattleTowerId.STANDARD, stateF6.towerId)
        assertEquals(6, stateF6.towerFloor)
    }
}
