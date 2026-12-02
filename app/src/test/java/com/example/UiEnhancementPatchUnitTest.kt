package com.example

import com.example.combat.BattleLaunchConfig
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerId
import com.example.model.ColorCrystalTrialCatalog
import com.example.model.DailyMissionCatalog
import com.example.model.GameCatalog
import com.example.model.RangerSeason
import com.example.model.SpecialCampaignCatalog
import com.example.ui.hd2d.Hd2dChestStyle
import com.example.ui.hd2d.Hd2dHelmetStyle
import com.example.ui.hd2d.Hd2dRangerRegistry
import com.example.ui.hd2d.Hd2dWeaponStyle
import com.example.ui.screens.computeHomeActivitySummary
import com.example.viewmodel.CombatViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verification suite for the UI Enhancement Patch:
 * - Loot Pod Grid Creds drops + strict 3-reward preservation
 * - Home Command Center Activity Summary telemetry (Events, Crystal Trial runs, Battle Towers, Pass)
 * - Alternate Ranger Costume visual specs (all 8 SuitFormDefs visually distinct from Classic)
 * - Equipped Suit propagation into CombatUnit, TurnQueueEntry, and VictoryPresentationSpec
 */
class UiEnhancementPatchUnitTest {

    @Test
    fun lootPodsGrantThreeRewardsAndSupportGridCredsDrops() = runTest {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val initialProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Fund keys & crystals so we can open both standard and seasonal pods repeatedly.
        assertTrue(
            repo.recordBattleRewards(
                profile = initialProfile,
                coinsDelta = 0,
                crystalsDelta = 30_000,
                keysDelta = 200,
                passXpDelta = 0,
                alloysDelta = 0,
                coresDelta = 0,
                playerXpDelta = 0,
                shardTargetId = "",
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = false,
            ).isSuccess,
        )

        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()

        var stdCredDrops = 0
        var seasonalCredDrops = 0

        repeat(30) { idx ->
            val credBeforeStd = profile.gridCreds
            val stdOutcome = repo.openSupplyPod(profile, rangers, zords, isMegaPod = idx % 2 == 0).getOrThrow()
            assertEquals("Standard pod must always return 3 rewards", 3, stdOutcome.rewards.size)
            assertFalse(stdOutcome.targetName.contains("Ninjor", ignoreCase = true))
            assertFalse(stdOutcome.targetName.contains("Silver Ranger", ignoreCase = true))

            profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
            if (stdOutcome.bonusGridCreds > 0) {
                stdCredDrops += 1
                assertEquals(credBeforeStd + stdOutcome.bonusGridCreds, profile.gridCreds)
                assertTrue(stdOutcome.rewards.any { it.category == "GRID_CREDS" })
            } else {
                assertEquals(credBeforeStd, profile.gridCreds)
            }

            val credBeforeSeasonal = profile.gridCreds
            val enabledSeasons = com.example.model.SeasonalPodCatalog.pods.map { it.season }
            val season = enabledSeasons[idx % enabledSeasons.size]
            val seasonalOutcome = repo.openSeasonalSupplyPod(
                profile = profile,
                ownedRangers = rangers,
                ownedZords = zords,
                season = season,
                useCrystals = idx % 2 == 1,
            ).getOrThrow()
            assertEquals("Seasonal pod must always return 3 rewards", 3, seasonalOutcome.rewards.size)
            assertFalse(seasonalOutcome.targetName.contains("Ninjor", ignoreCase = true))
            assertFalse(seasonalOutcome.targetName.contains("Silver Ranger", ignoreCase = true))

            profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
            if (seasonalOutcome.bonusGridCreds > 0) {
                seasonalCredDrops += 1
                assertEquals(credBeforeSeasonal + seasonalOutcome.bonusGridCreds, profile.gridCreds)
                assertTrue(seasonalOutcome.rewards.any { it.category == "GRID_CREDS" })
            } else {
                assertEquals(credBeforeSeasonal, profile.gridCreds)
            }
        }

        assertTrue("Expected Grid Creds to drop across standard Loot Pods", stdCredDrops > 0)
        assertTrue("Expected Grid Creds to drop across seasonal Loot Pods", seasonalCredDrops > 0)
    }

    @Test
    fun homeActivitySummaryComputesLiveEventsCrystalRunsTowerAndPass() = runTest {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val baseProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val baseRangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()

        val fixedMillis = 1_750_000_000_000L
        val todayKey = DailyMissionCatalog.currentUtcDateKey(fixedMillis)
        val firstTrialId = ColorCrystalTrialCatalog.allTrials.first().missionDef.id
        val maxTotalRuns = ColorCrystalTrialCatalog.allTrials.size * ColorCrystalTrialCatalog.MAX_DAILY_RUNS_PER_TRIAL

        val updatedProfile = baseProfile.copy(
            dailyResetKey = todayKey,
            dailyCrystalTrialRuns = mapOf(firstTrialId to 2L),
            towerProgress = baseProfile.towerProgress + mapOf(
                "${BattleTowerId.STANDARD.key}_highest" to "18",
                "${BattleTowerId.ADVANCED.key}_highest" to "7",
                "${BattleTowerId.EXPERT_LORD_ZEDD.key}_highest" to "3",
            ),
        )
        val unlockedEventId = SpecialCampaignCatalog.eventCampaigns.first().featuredRangerId
        val updatedRangers = baseRangers.map { r ->
            if (r.rangerId == unlockedEventId) r.copy(unlocked = true) else r
        }

        val summary = computeHomeActivitySummary(
            profile = updatedProfile,
            rangers = updatedRangers,
            passClaimableCount = 4,
            nowMillis = fixedMillis,
        )

        assertEquals(SpecialCampaignCatalog.eventCampaigns.size, summary.totalEventCampaigns)
        assertEquals(1, summary.unlockedEventRangersCount)
        assertEquals(maxTotalRuns, summary.crystalRunsDailyCap)
        assertEquals(maxTotalRuns - 2, summary.crystalRunsRemaining)
        assertEquals(18, summary.standardHighestFloor)
        assertEquals(7, summary.advancedHighestFloor)
        assertEquals(3, summary.expertHighestFloor)
        assertEquals(4, summary.passClaimableCount)
        assertTrue(summary.towerScore > 0L)
        assertTrue(summary.utcResetFormatted.isNotBlank())
    }

    @Test
    fun allAlternateSuitFormsProduceDistinctVisualSpecsFromClassic() {
        assertEquals(36, BattlePassCatalog.suitForms.size)

        BattlePassCatalog.suitForms.forEach { suit ->
            val classic = Hd2dRangerRegistry.resolve(suit.rangerId, suitFormId = null)
            val alt = Hd2dRangerRegistry.resolve(suit.rangerId, suitFormId = suit.id)

            assertNull(classic.suitFormId)
            assertEquals(suit.id, alt.suitFormId)
            assertNotEquals(
                "Alternate suit ${suit.id} must produce a distinct visual spec from Classic",
                classic,
                alt,
            )

            when (suit.id) {
                "suit_mmpr_red_dragon_shield" -> {
                    assertEquals(Hd2dChestStyle.DRAGON_SHIELD, alt.chestStyle)
                    assertTrue(alt.hasDragonArmorCuffs)
                }
                "suit_mmpr_green_metallic", "suit_mmpr_red_metallic" -> {
                    assertTrue(alt.isMetallic)
                }
                "suit_dino_black_super" -> {
                    assertTrue(alt.hasShoulderSpikes)
                }
                "suit_mmpr_green_white_tiger" -> {
                    assertEquals(Hd2dHelmetStyle.WHITE_TIGER, alt.helmetStyle)
                    assertEquals(Hd2dChestStyle.WHITE_TIGER_SHIELD, alt.chestStyle)
                    assertEquals(Hd2dWeaponStyle.SABA_SABER, alt.weaponStyle)
                    assertTrue(alt.hasWhiteTigerTrim)
                }
                "suit_spd_shadow_swat" -> {
                    assertTrue(alt.hasSwatTacticalVest)
                }
                "suit_jungle_purple_master" -> {
                    assertTrue(alt.hasWolfSpiritAura)
                }
                "suit_zeo_gold_sovereign" -> {
                    assertTrue(alt.hasSovereignAura)
                }
            }
        }
    }

    @Test
    fun combatAndVictoryPresentationPropagateEquippedSuitForms() = runTest {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val baseProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()

        val equippedSuits = mapOf(
            "mmpr_red" to "suit_mmpr_red_dragon_shield",
            "mmpr_green" to "suit_mmpr_green_white_tiger",
        )
        val profile = baseProfile.copy(
            squadIds = listOf("mmpr_red", "mmpr_green"),
            equippedSuits = equippedSuits,
        )
        val mission = GameCatalog.missions.first { !it.isZordMission }

        val combatViewModel = CombatViewModel()
        combatViewModel.startMissionBattle(
            mission = mission,
            profile = profile,
            ownedRangers = rangers,
            ownedZords = zords,
        )

        val state = combatViewModel.battleState.value!!
        assertEquals(
            "suit_mmpr_red_dragon_shield",
            state.allies.first { it.id == "mmpr_red" }.suitFormId,
        )
        assertEquals(
            "suit_mmpr_green_white_tiger",
            state.allies.first { it.id == "mmpr_green" }.suitFormId,
        )

        val queue = combatViewModel.computeTurnOrderQueue(state)
        assertEquals(
            "suit_mmpr_red_dragon_shield",
            queue.first { it.unitId == "mmpr_red" }.suitFormId,
        )

        val victorySpec = combatViewModel.buildVictoryPresentationSpec(
            participatingIds = listOf("mmpr_red", "mmpr_green"),
            cfg = BattleLaunchConfig.Mission(mission),
            equippedSuits = equippedSuits,
        )
        assertEquals(equippedSuits, victorySpec.equippedSuits)
    }

    @Test
    fun combatCodexRewardsUnlockDinoThunderAndLeftoverSuitsWithoutBattlizers() = runTest {
        // Verify Dino Thunder Super Dino Mode Codex rewards + preserved Morphin Wave Pass Dino Black Super
        assertEquals(
            "suit_dino_red_super",
            com.example.model.CombatCodexEngine.profileCompletionReward(
                com.example.model.CombatCodexCatalog.profiles.first { it.enemyKey == "zeltrax" },
            ).suitFormId,
        )
        assertEquals(
            "suit_dino_yellow_super",
            com.example.model.CombatCodexEngine.profileCompletionReward(
                com.example.model.CombatCodexCatalog.profiles.first { it.enemyKey == "tyrannodrone" },
            ).suitFormId,
        )
        assertEquals(
            "suit_dino_white_super",
            com.example.model.CombatCodexEngine.factionCompletionReward(
                com.example.model.EnemyFaction.MESOGOG_LAB,
            ).suitFormId,
        )
        assertTrue(
            "Dino Black Super Dino Mode must remain on Morphin Wave Pass Rank 12",
            BattlePassCatalog.getSuitForm("suit_dino_black_super")?.unlockSourceLabel?.contains("Morphin Wave Pass") == true,
        )

        // Collect all suitFormIds awarded across Codex Milestones, Factions, and Dossiers
        val allCodexSuitIds = buildList {
            com.example.model.CombatCodexEngine.overallMilestones.mapNotNullTo(this) { it.suitFormId }
            com.example.model.EnemyFaction.entries.mapNotNullTo(this) {
                com.example.model.CombatCodexEngine.factionCompletionReward(it).suitFormId
            }
            com.example.model.CombatCodexCatalog.profiles.mapNotNullTo(this) {
                com.example.model.CombatCodexEngine.profileCompletionReward(it).suitFormId
            }
        }
        assertEquals(18, allCodexSuitIds.size)
        assertEquals(18, allCodexSuitIds.distinct().size)
        allCodexSuitIds.forEach { suitId ->
            val suit = BattlePassCatalog.getSuitForm(suitId)
            assertNotNull("Codex reward suit $suitId must exist in BattlePassCatalog.suitForms", suit)
            assertFalse("No Battlizers allowed in Codex rewards", suitId.contains("battlizer", ignoreCase = true))
            assertFalse("No Triassic forms allowed in Codex rewards", suitId.contains("triassic", ignoreCase = true))
        }
        assertTrue("Super Samurai Mode should be included in Codex rewards", "suit_ninja_green_super_samurai" in allCodexSuitIds)

        // End-to-end offline repository test: claiming Zeltrax dossier + Mesogog faction unlocks Dino Red & White Super suits
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        val mesogogDelta = com.example.model.CombatCodexCatalog.profiles
            .filter { it.faction == com.example.model.EnemyFaction.MESOGOG_LAB }
            .associate { enemy ->
                enemy.enemyKey to com.example.model.CodexEnemyRecord(
                    enemyKey = enemy.enemyKey,
                    encounters = 3,
                    defeats = 3,
                    discoveredWeaknesses = enemy.hiddenWeaknesses.toSet(),
                    observedAbilityIds = enemy.abilities.map { it.id }.toSet(),
                    observedPatterns = enemy.attackPatterns.toSet(),
                    observedMechanics = enemy.specialMechanics.toSet(),
                    behaviorVerified = true,
                ).encode()
            }
        assertTrue(repo.recordCodexBattleObservations(profile, mesogogDelta).isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        val zeltraxClaim = repo.claimCodexReward(profile, "codex_profile_zeltrax")
        assertTrue("Expected Zeltrax dossier claim to succeed: ${zeltraxClaim.exceptionOrNull()}", zeltraxClaim.isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue("Super Dino Tyranno should unlock", "suit_dino_red_super" in profile.unlockedSuitIds)

        val factionClaim = repo.claimAllCodexRewards(profile, com.example.model.CodexRewardSection.FACTIONS)
        assertTrue("Expected Mesogog Faction Claim All to succeed: ${factionClaim.exceptionOrNull()}", factionClaim.isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue("Super Dino Drago should unlock", "suit_dino_white_super" in profile.unlockedSuitIds)
    }
}
