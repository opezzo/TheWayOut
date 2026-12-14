package com.example

import com.example.combat.BattleLaunchConfig
import com.example.combat.BattleState
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerId
import com.example.model.ColorCrystalTrialCatalog
import com.example.model.DailyMissionCatalog
import com.example.model.GameCatalog
import com.example.model.OwnedRanger
import com.example.model.RangerModeChangeCatalog
import com.example.model.RangerSeason
import com.example.model.SpecialCampaignCatalog
import com.example.ui.hd2d.Hd2dChestStyle
import com.example.ui.hd2d.Hd2dHelmetStyle
import com.example.ui.hd2d.Hd2dRangerRegistry
import com.example.ui.hd2d.Hd2dWeaponStyle
import com.example.ui.screens.computeHomeActivitySummary
import com.example.viewmodel.CombatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Verification suite for the UI Enhancement Patch:
 * - Loot Pod Grid Creds drops + strict 3-reward preservation
 * - Home Command Center Activity Summary telemetry (Events, Crystal Trial runs, Battle Towers, Pass)
 * - Alternate Ranger Costume visual specs (all 36 SuitFormDefs visually distinct from Classic)
 * - Equipped Suit propagation into CombatUnit, TurnQueueEntry, and VictoryPresentationSpec,
 *   plus Mode Change suit activation through RangerModeChangeCatalog / CombatViewModel.performModeChange()
 */
@OptIn(ExperimentalCoroutinesApi::class)
class UiEnhancementPatchUnitTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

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
                    assertTrue(alt.isMetallic)
                }
                "suit_mmpr_green_metallic", "suit_mmpr_blue_metallic", "suit_mmpr_pink_metallic", "suit_mmpr_white_metallic" -> {
                    assertTrue(alt.isMetallic)
                }
                "suit_dino_black_super" -> {
                    assertTrue(alt.hasShoulderSpikes)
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
    fun combatAndVictoryPresentationPropagateEquippedSuitForms() = runTest(testDispatcher) {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val baseProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val baseRangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()

        // 1. Standard equipped alternate suits (non-Mode-Change) propagate immediately at battle start
        assertFalse(RangerModeChangeCatalog.isModeChangeSuitForm("suit_jungle_purple_master"))
        assertFalse(RangerModeChangeCatalog.isModeChangeSuitForm("suit_zeo_gold_sovereign"))
        val normalEquippedSuits = mapOf(
            "jungle_purple" to "suit_jungle_purple_master",
            "zeo_gold" to "suit_zeo_gold_sovereign",
        )
        val unlockedRangers = baseRangers.map { r ->
            if (r.rangerId in normalEquippedSuits.keys || r.rangerId == "mmpr_red") {
                r.copy(unlocked = true, level = 20L, stars = 3L)
            } else {
                r
            }
        } + listOf("jungle_purple", "zeo_gold")
            .filter { id -> baseRangers.none { it.rangerId == id } }
            .map { id ->
                OwnedRanger(
                    id = id,
                    userId = baseProfile.userId,
                    rangerId = id,
                    unlocked = true,
                    level = 20L,
                    stars = 3L,
                )
            }
        val normalProfile = baseProfile.copy(
            squadIds = listOf("jungle_purple", "zeo_gold"),
            equippedSuits = normalEquippedSuits,
        )
        val mission = GameCatalog.missions.first { !it.isZordMission }

        val combatViewModel = CombatViewModel()
        combatViewModel.startMissionBattle(
            mission = mission,
            profile = normalProfile,
            ownedRangers = unlockedRangers,
            ownedZords = zords,
        )

        val state = combatViewModel.battleState.value!!
        assertEquals(
            "suit_jungle_purple_master",
            state.allies.first { it.id == "jungle_purple" }.suitFormId,
        )
        assertEquals(
            "suit_zeo_gold_sovereign",
            state.allies.first { it.id == "zeo_gold" }.suitFormId,
        )

        val queue = combatViewModel.computeTurnOrderQueue(state)
        assertEquals(
            "suit_jungle_purple_master",
            queue.first { it.unitId == "jungle_purple" }.suitFormId,
        )

        val victorySpec = combatViewModel.buildVictoryPresentationSpec(
            participatingIds = listOf("jungle_purple", "zeo_gold"),
            cfg = BattleLaunchConfig.Mission(mission),
            equippedSuits = normalEquippedSuits,
        )
        assertEquals(normalEquippedSuits, victorySpec.equippedSuits)

        // 2. Mode Change suits begin in base form at battle start and activate via Mode Change
        assertTrue(RangerModeChangeCatalog.isModeChangeSuitForm("suit_mmpr_red_dragon_shield"))
        val modeChangeProfile = baseProfile.copy(
            squadIds = listOf("mmpr_red"),
            equippedSuits = mapOf("mmpr_red" to "suit_mmpr_red_dragon_shield"),
            unlockedSuitIds = (baseProfile.unlockedSuitIds + "suit_mmpr_red_dragon_shield").distinct(),
        )
        val modeVm = CombatViewModel()
        modeVm.startMissionBattle(
            mission = mission,
            profile = modeChangeProfile,
            ownedRangers = unlockedRangers,
            ownedZords = zords,
        )
        val preModeState = modeVm.battleState.value!!
        val preRed = preModeState.allies.first { it.id == "mmpr_red" }
        assertNull("Mode Change suit must start in base Ranger form", preRed.suitFormId)
        assertFalse(preRed.isModeChanged)
        assertTrue(preRed.modeChangeUnlocked)

        // Charge Mode Change meter to 100% and trigger in-battle Mode Change
        val stateField = CombatViewModel::class.java.getDeclaredField("_battleState").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        val flow = stateField.get(modeVm) as MutableStateFlow<BattleState?>
        flow.value = preModeState.copy(
            allies = preModeState.allies.map { u ->
                if (u.id == "mmpr_red") u.copy(modeChangeCharge = 100) else u
            },
        )
        modeVm.performModeChange()
        advanceUntilIdle()

        val postModeState = modeVm.battleState.value!!
        val postRed = postModeState.allies.first { it.id == "mmpr_red" }
        assertTrue(postRed.isModeChanged)
        assertEquals("suit_mmpr_red_dragon_shield", postRed.suitFormId)
        assertEquals(
            "suit_mmpr_red_dragon_shield",
            modeVm.computeTurnOrderQueue(postModeState).first { it.unitId == "mmpr_red" }.suitFormId,
        )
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
