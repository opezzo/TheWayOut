package com.example

import com.example.combat.CombatUnit
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.AdditiveStatPipeline
import com.example.model.CampaignZordDeployOption
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PerformanceRatingConfig
import com.example.model.PlayerProfile
import com.example.model.SpecialOpsWeaponCatalog
import com.example.model.StoryDifficulty
import com.example.model.WeaponEquipmentResolver
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordDeploymentPolicy
import com.example.model.ZordFusionCatalog
import com.example.model.ZordNineStatCatalog
import com.example.model.ZordTeamBonusEngine
import com.example.viewmodel.CombatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuditAndOverhaulIntegrationTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // -------------------------------------------------------------------------
    // PART III: WEAPON EQUIPMENT RESOLVER PARITY
    // -------------------------------------------------------------------------

    @Test
    fun weaponEquipmentResolver_reconcilesLegacyAndPerRangerEquipWithoutConflicts() = runTest {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        // Pre-seed Black Saba unlocked in profile (and legacy equippedMachineWeapons map)
        val initialProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val blackSabaId = SpecialOpsWeaponCatalog.BLACK_SABA_ID
        val profileWithSaba = initialProfile.copy(
            unlockedMachineWeaponIds = initialProfile.unlockedMachineWeaponIds + blackSabaId,
            equippedMachineWeapons = mapOf("mmpr_white" to blackSabaId),
        )
        val rawOwned = OwnedRanger(rangerId = "mmpr_white", unlocked = true, level = 30L)

        // Legacy profile fallback reconciles cleanly onto domain ranger
        val resolvedId = WeaponEquipmentResolver.resolveEquippedAlternateWeaponId(
            rangerId = "mmpr_white",
            owned = rawOwned,
            profile = profileWithSaba,
        )
        assertEquals(blackSabaId, resolvedId)

        val passiveId = WeaponEquipmentResolver.resolveSelectedPassiveId(
            alternateWeaponId = resolvedId,
            owned = rawOwned,
            profile = profileWithSaba,
        )
        assertTrue(passiveId.isNotBlank())

        val reconciled = WeaponEquipmentResolver.reconcileOwnedRanger(rawOwned, profileWithSaba)
        assertEquals(blackSabaId, reconciled.equippedAlternateWeaponId)
        assertEquals(passiveId, reconciled.selectedMachinePassiveId)

        // Locked weapon must never resolve for an unauthorized ranger or locked inventory
        val unauthorized = WeaponEquipmentResolver.resolveEquippedAlternateWeaponId(
            rangerId = "mmpr_red",
            owned = OwnedRanger(rangerId = "mmpr_red", unlocked = true, equippedAlternateWeaponId = blackSabaId),
            profile = profileWithSaba,
        )
        assertEquals("", unauthorized)

        // Verify CombatViewModel honors resolved legacy profile weapon inside buildRangerUnit
        val mission = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_1_M1)!!.toMissionDef()
            .copy(forcedTrialRangerId = null, forcedTrialRangerIds = emptyList())
        val combatVm = CombatViewModel()
        combatVm.startMissionBattle(
            mission = mission,
            profile = profileWithSaba.copy(squadIds = listOf("mmpr_white")),
            ownedRangers = listOf(rawOwned),
            ownedZords = emptyList(),
            difficulty = StoryDifficulty.NORMAL,
        )
        val battleAlly = combatVm.battleState.value!!.allies.first()
        assertEquals(blackSabaId, battleAlly.equippedAlternateWeaponId)
    }

    // -------------------------------------------------------------------------
    // PART IV: MULTI-ZORD 3v3 EXPANSION & 1v1 PRESERVATION
    // -------------------------------------------------------------------------

    @Test
    fun multiZordCombat_spawnsThreeVsThreeAndPreservesOneVsOneEncounters() {
        val multiMission = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_2_M10)!!.toMissionDef()
        val singleMission = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_1_M8)!!.toMissionDef()

        val ownedZords = listOf(
            OwnedZord(zordId = "zord_crimson_beetle", unlocked = true, level = 30L),
            OwnedZord(zordId = "zord_navy_beetle", unlocked = true, level = 30L),
            OwnedZord(zordId = "zord_samurai_star", unlocked = true, level = 30L),
            OwnedZord(zordId = "zord_dino_megazord", unlocked = true, level = 30L),
        )
        val profile = PlayerProfile(
            userId = "u_mz",
            activeZordId = "zord_dino_megazord",
            multiZordIds = listOf("zord_crimson_beetle", "zord_navy_beetle", "zord_samurai_star"),
            squadIds = listOf("ninja_crimson", "ninja_navy", "ninja_green"),
            activityBestStars = mapOf(
                PerformanceRatingConfig.storyRecordKey(
                    EarthPrimeCampaignCatalog.ACT_1_M8,
                    StoryDifficulty.NORMAL,
                ) to 1L,
                PerformanceRatingConfig.storyRecordKey(
                    EarthPrimeCampaignCatalog.ACT_2_M10,
                    StoryDifficulty.NORMAL,
                ) to 1L,
            ),
        )

        // Multi-Zord encounter spawns 3 allies on unique gridSlots vs 3 Giant opponents
        val multiVm = CombatViewModel()
        multiVm.startMissionBattle(
            mission = multiMission,
            profile = profile,
            ownedRangers = emptyList(),
            ownedZords = ownedZords,
            difficulty = StoryDifficulty.NORMAL,
            zordOptionOverride = CampaignZordDeployOption.EQUIPPED_ZORD,
        )
        val mzState = multiVm.battleState.value!!
        assertTrue(mzState.inZordPhase)
        assertTrue(mzState.isMultiZordBattle)
        assertEquals(3, mzState.allies.size)
        assertEquals(3, mzState.enemies.size)
        assertEquals(listOf(0, 1, 2), mzState.allies.map { it.gridSlot })
        assertTrue(mzState.enemies.all { it.isGiant && it.isAlive })

        // Single-Zord mission strictly preserves 1v1
        val singleVm = CombatViewModel()
        singleVm.startMissionBattle(
            mission = singleMission,
            profile = profile,
            ownedRangers = emptyList(),
            ownedZords = ownedZords,
            difficulty = StoryDifficulty.NORMAL,
            zordOptionOverride = CampaignZordDeployOption.EQUIPPED_ZORD,
        )
        val singleState = singleVm.battleState.value!!
        assertTrue(singleState.inZordPhase)
        assertFalse(singleState.isMultiZordBattle)
        assertEquals(1, singleState.allies.size)
        assertEquals(1, singleState.enemies.size)
    }

    // -------------------------------------------------------------------------
    // PART V: UNIVERSAL COMBO SELECTION ENGINE
    // -------------------------------------------------------------------------

    @Test
    fun universalComboSystem_populatesMultipleUsableCombosForRangersAndZordSquadrons() = runTest {
        val mmprMission = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_1_M1)!!.toMissionDef()
            .copy(forcedTrialRangerId = null, forcedTrialRangerIds = emptyList())
        val vm = CombatViewModel()
        // Mixed MMPR Duo + Ninja Storm Trio + Thunder Brothers Partnership unlocks 3 usable combos simultaneously
        vm.startMissionBattle(
            mission = mmprMission,
            profile = PlayerProfile(
                userId = "u_combo",
                squadIds = listOf("mmpr_red", "mmpr_green", "ninja_crimson", "ninja_navy", "ninja_red"),
            ),
            ownedRangers = listOf(
                OwnedRanger(rangerId = "mmpr_red", unlocked = true, level = 20L),
                OwnedRanger(rangerId = "mmpr_green", unlocked = true, level = 20L),
                OwnedRanger(rangerId = "ninja_crimson", unlocked = true, level = 20L),
                OwnedRanger(rangerId = "ninja_navy", unlocked = true, level = 20L),
                OwnedRanger(rangerId = "ninja_red", unlocked = true, level = 20L),
            ),
            ownedZords = emptyList(),
            difficulty = StoryDifficulty.NORMAL,
        )
        val state = vm.battleState.value!!
        assertTrue(
            "Multi-synergy Ranger party should have >= 3 usable Ranger combos (got ${state.availableCombos.map { it.id }})",
            state.availableCombos.size >= 3,
        )
        assertTrue(state.availableCombos.any { it.id == "combo_thunder_brothers" })
        assertTrue(state.availableCombos.any { it.id == "combo_mmpr_duo" })

        // Multi-Zord with Ninja Storm squadron + Crimson/Navy Thunder combo yields >= 2 Zord combos
        val mzCombos = ZordTeamBonusEngine.availableCombosForTeam(
            listOf("zord_crimson_beetle", "zord_navy_beetle", "zord_samurai_star"),
        )
        assertTrue(
            "Ninja Storm squadron + Crimson/Navy Thunder combo should yield >= 2 Zord combos (got ${mzCombos.map { it.id }})",
            mzCombos.size >= 2,
        )

        // Verify Multi-Zord battle initializes availableZordCombos in battleState
        val multiMission = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_2_M10)!!.toMissionDef()
        val zordVm = CombatViewModel()
        zordVm.startMissionBattle(
            mission = multiMission,
            profile = PlayerProfile(
                userId = "u_mz_combo",
                multiZordIds = listOf("zord_crimson_beetle", "zord_navy_beetle", "zord_samurai_star"),
                squadIds = listOf("ninja_crimson", "ninja_navy", "ninja_green"),
                activityBestStars = mapOf(
                    PerformanceRatingConfig.storyRecordKey(
                        EarthPrimeCampaignCatalog.ACT_1_M8,
                        StoryDifficulty.NORMAL,
                    ) to 1L,
                    PerformanceRatingConfig.storyRecordKey(
                        EarthPrimeCampaignCatalog.ACT_2_M10,
                        StoryDifficulty.NORMAL,
                    ) to 1L,
                ),
            ),
            ownedRangers = emptyList(),
            ownedZords = listOf(
                OwnedZord(zordId = "zord_crimson_beetle", unlocked = true, level = 15L),
                OwnedZord(zordId = "zord_navy_beetle", unlocked = true, level = 15L),
                OwnedZord(zordId = "zord_samurai_star", unlocked = true, level = 15L),
            ),
            difficulty = StoryDifficulty.HARD,
            zordOptionOverride = CampaignZordDeployOption.EQUIPPED_ZORD,
        )
        val zordState = zordVm.battleState.value!!
        assertTrue(zordState.availableZordCombos.size >= 2)
        // Build at least 25 EN via standard actions, then dispatch the second combo by ID
        repeat(12) {
            val cur = zordVm.battleState.value ?: return@repeat
            if (cur.result != null) return@repeat
            val curAlly = cur.allies.getOrNull(cur.activeAllyIndex) ?: return@repeat
            if (curAlly.ep >= 25) return@repeat
            if (cur.isPlayerTurn) {
                zordVm.performZordAction(curAlly.zordMoves.first().actionKey)
                advanceUntilIdle()
            }
        }
        val readyState = zordVm.battleState.value!!
        val secondCombo = readyState.availableZordCombos[1]
        assertTrue(
            "Active Zord should have >= 25 EN (had ${readyState.allies[readyState.activeAllyIndex].ep}, result=${readyState.result})",
            readyState.allies[readyState.activeAllyIndex].ep >= 25,
        )
        zordVm.performMultiZordComboById(secondCombo.id)
        advanceUntilIdle()
        val afterCombo = zordVm.battleState.value!!
        assertTrue(afterCombo.combatLog.any { secondCombo.name in it })
    }

    // -------------------------------------------------------------------------
    // PART VI & VII: ZORD FUSION RESTRICTIONS, PROPORTIONAL SEPARATION & METHOD A/B
    // -------------------------------------------------------------------------

    @Test
    fun zordFusion_enforcesDesignatedPairsAndPreservesGridSlotsWithoutModeChangeFlag() = runTest {
        // Strictly canonical specs only: Mega Dragonzord, Shogun Mega Falconzord, Thunder Megazord
        assertEquals(
            setOf("combo_mega_dragonzord", "combo_shogun_megafalconzord", "combo_ninja_thunder_megazord"),
            ZordFusionCatalog.allFusionSpecs.map { it.fusionId }.toSet(),
        )
        assertNull(
            ZordFusionCatalog.findAvailableFusion(
                listOf(
                    CombatUnit(id = "zord_condor_galactazord", name = "Condor", isAlly = true, isZord = true, isGiant = true, hp = 1000, maxHp = 1000, ep = 0, maxEp = 100, atk = 200, def = 150, spd = 100, primaryColor = androidx.compose.ui.graphics.Color.Green, accentColor = androidx.compose.ui.graphics.Color.Yellow),
                    CombatUnit(id = "zord_white_falcon", name = "Falcon", isAlly = true, isZord = true, isGiant = true, hp = 1000, maxHp = 1000, ep = 0, maxEp = 100, atk = 200, def = 150, spd = 100, primaryColor = androidx.compose.ui.graphics.Color.White, accentColor = androidx.compose.ui.graphics.Color.Red),
                ),
            ),
        )

        // Mega Dragonzord pair fuses and separates cleanly while preserving non-overlapping gridSlots
        val dino = CombatUnit(id = "zord_dino_megazord", name = "Dino Megazord", isAlly = true, isZord = true, isGiant = true, hp = 1800, maxHp = 2000, ep = 50, maxEp = 120, atk = 300, def = 200, spd = 95, gridSlot = 0, primaryColor = androidx.compose.ui.graphics.Color.Red, accentColor = androidx.compose.ui.graphics.Color.Yellow)
        val dragon = CombatUnit(id = "zord_dragonzord", name = "Dragonzord", isAlly = true, isZord = true, isGiant = true, hp = 1600, maxHp = 1800, ep = 50, maxEp = 100, atk = 290, def = 190, spd = 98, gridSlot = 1, primaryColor = androidx.compose.ui.graphics.Color.Green, accentColor = androidx.compose.ui.graphics.Color.Yellow)
        val spec = ZordFusionCatalog.findAvailableFusion(listOf(dino, dragon))
        assertNotNull(spec)
        assertEquals("combo_mega_dragonzord", spec!!.fusionId)

        val fusedHalfHp = dino.copy(id = spec.visualUnitId, hp = 2400, maxHp = 4800, ep = 65)
        val sep = ZordFusionCatalog.separateWithRepresentativeDamage(
            fusedUnit = fusedHalfHp,
            preservedComponents = listOf(dino, dragon),
            onDefeatSeparation = false,
        )
        assertEquals(2, sep.restoredComponents.size)
        sep.restoredComponents.forEach { comp ->
            assertTrue(comp.hp in 1 until comp.maxHp)
        }

        // End-to-end live Multi-Zord fusion -> separation preserves remaining ally & unique gridSlots
        val multiMission = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_2_M10)!!.toMissionDef()
        val vm = CombatViewModel()
        vm.startMissionBattle(
            mission = multiMission,
            profile = PlayerProfile(
                userId = "u_fusion_e2e",
                multiZordIds = listOf("zord_dino_megazord", "zord_dragonzord", "zord_samurai_star"),
                squadIds = listOf("mmpr_red", "mmpr_green", "ninja_green"),
                activityBestStars = mapOf(
                    PerformanceRatingConfig.storyRecordKey(
                        EarthPrimeCampaignCatalog.ACT_1_M8,
                        StoryDifficulty.NORMAL,
                    ) to 1L,
                    PerformanceRatingConfig.storyRecordKey(
                        EarthPrimeCampaignCatalog.ACT_2_M10,
                        StoryDifficulty.NORMAL,
                    ) to 1L,
                ),
            ),
            ownedRangers = emptyList(),
            ownedZords = listOf(
                OwnedZord(zordId = "zord_dino_megazord", unlocked = true, level = 50L),
                OwnedZord(zordId = "zord_dragonzord", unlocked = true, level = 50L),
                OwnedZord(zordId = "zord_samurai_star", unlocked = true, level = 50L),
            ),
            difficulty = StoryDifficulty.NORMAL,
            zordOptionOverride = CampaignZordDeployOption.EQUIPPED_ZORD,
        )
        // Build Fusion meter to 100% by attacking twice cleanly (unit test uses UnconfinedTestDispatcher)
        val stateReady = vm.battleState.value!!
        assertEquals(3, stateReady.allies.size)
        // Trigger fusion when meter fills via normal Zord attack turns
        repeat(6) {
            val cur = vm.battleState.value ?: return@repeat
            if (cur.result != null) return@repeat
            if (cur.fusedCombinationId != null) return@repeat
            if (cur.zordFusionMeter >= ZordFusionCatalog.MAX_FUSION_METER && cur.isPlayerTurn) {
                vm.triggerZordFusion()
                advanceUntilIdle()
            } else if (cur.isPlayerTurn) {
                vm.performZordAction(cur.allies[cur.activeAllyIndex].zordMoves.first().actionKey)
                advanceUntilIdle()
            }
        }
        val afterFusion = vm.battleState.value!!
        assertEquals("combo_mega_dragonzord", afterFusion.fusedCombinationId)
        assertEquals(2, afterFusion.allies.size)
        assertEquals(listOf(0, 1), afterFusion.allies.map { it.gridSlot })

        // Manual separation restores all 3 Zords cleanly onto unique slots 0, 1, 2
        vm.separateFusedZord(onDefeatSeparation = false)
        val afterSep = vm.battleState.value!!
        assertNull(afterSep.fusedCombinationId)
        assertEquals(3, afterSep.allies.size)
        assertEquals(listOf(0, 1, 2), afterSep.allies.map { it.gridSlot })
    }

    @Test
    fun combinedZords_methodBDirectDeploymentScalesDynamicallyOnAdditivePipelineWithoutDuplicates() = runTest {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        val rank100Zords = listOf(
            OwnedZord(zordId = "zord_dino_megazord", unlocked = true, level = 100L, stars = 3L, reactorTier = 3L, chassisTier = 3L),
            OwnedZord(zordId = "zord_dragonzord", unlocked = true, level = 100L, stars = 5L, reactorTier = 4L, chassisTier = 4L),
            OwnedZord(zordId = "zord_samurai_star", unlocked = true, level = 50L),
        )
        val megaCombo = ZordCombinationCatalog.getCombination("combo_mega_dragonzord")!!

        // Dynamic level formula (Lv_A + Lv_B)/N mapped onto AdditiveStatPipeline scales cleanly with component levels
        val lowLevelComboStats = ZordCombinationCatalog.buildCombinedStats(
            combo = megaCombo,
            ownedZords = listOf(
                OwnedZord(zordId = "zord_dino_megazord", unlocked = true, level = 40L),
                OwnedZord(zordId = "zord_dragonzord", unlocked = true, level = 60L),
            ),
            squadIds = listOf("mmpr_red", "mmpr_green"),
        ).second
        val rank100ComboStats = ZordCombinationCatalog.buildCombinedStats(
            combo = megaCombo,
            ownedZords = rank100Zords,
            squadIds = listOf("mmpr_red", "mmpr_green"),
        ).second
        assertTrue(
            "Rank-100 dynamic level (${rank100ComboStats.power}) should scale strictly above Lv.50 avg (${lowLevelComboStats.power})",
            rank100ComboStats.power > lowLevelComboStats.power,
        )
        assertTrue(ZordNineStatCatalog.baseStatsFor("combo_super_zeo_megazord").hp > 0)
        assertNotNull(AdditiveStatPipeline.computeZordStats("combo_super_zeo_megazord", OwnedZord(zordId = "combo_super_zeo_megazord", unlocked = true, level = 100L)))

        // Method B: Deploy unlocked Combined Zord directly in Multi-Zord Loadout WITHOUT component Zords
        val profileWithComboLoadout = PlayerProfile(
            userId = OfflineGameRepository.OFFLINE_USER_ID,
            activeZordId = "combo_mega_dragonzord",
            multiZordIds = listOf("combo_mega_dragonzord", "zord_samurai_star"),
            squadIds = listOf("mmpr_red", "mmpr_green", "ninja_green"),
            activityBestStars = mapOf(
                PerformanceRatingConfig.storyRecordKey(
                    EarthPrimeCampaignCatalog.ACT_1_M8,
                    StoryDifficulty.NORMAL,
                ) to 1L,
                PerformanceRatingConfig.storyRecordKey(
                    EarthPrimeCampaignCatalog.ACT_2_M10,
                    StoryDifficulty.NORMAL,
                ) to 1L,
            ),
        )
        val multiMission = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_2_M10)!!.toMissionDef()
        val resolvedIds = ZordDeploymentPolicy.resolveDeployedZordIds(
            mission = multiMission,
            profile = profileWithComboLoadout,
            ownedZords = rank100Zords,
            fallbackActiveZordId = "combo_mega_dragonzord",
            enforceStoryZord = false,
        )
        assertEquals(listOf("combo_mega_dragonzord", "zord_samurai_star"), resolvedIds)

        val combatVm = CombatViewModel()
        combatVm.startMissionBattle(
            mission = multiMission,
            profile = profileWithComboLoadout,
            ownedRangers = emptyList(),
            ownedZords = rank100Zords,
            difficulty = StoryDifficulty.NORMAL,
            zordOptionOverride = CampaignZordDeployOption.EQUIPPED_ZORD,
        )
        val battleState = combatVm.battleState.value!!
        assertEquals(2, battleState.allies.size)
        assertEquals("combo_mega_dragonzord", battleState.allies[0].id)
        assertEquals(0, battleState.allies[0].gridSlot)
        assertEquals("zord_samurai_star", battleState.allies[1].id)
        assertEquals(1, battleState.allies[1].gridSlot)
        assertTrue(battleState.allies[0].isMegazord)

        // Persistence guard: unlock & Rank-100 Dino + Dragonzord, update MultiZordLoadout with combo ID -> persists loadout & creates NO duplicate OwnedZord rows
        val uid = OfflineGameRepository.OFFLINE_USER_ID
        val curProfile = repo.observeProfile(uid).first()!!
        assertTrue(
            repo.recordBattleRewards(
                profile = curProfile,
                coinsDelta = 500_000,
                crystalsDelta = 0,
                keysDelta = 0,
                passXpDelta = 0,
                alloysDelta = 5_000,
                coresDelta = 0,
                playerXpDelta = 0,
                shardTargetId = "zord_dragonzord",
                shardAmount = 100,
                isZordShard = true,
                isMissionVictory = false,
            ).isSuccess,
        )
        assertTrue(
            repo.recordBattleRewards(
                profile = repo.observeProfile(uid).first()!!,
                coinsDelta = 500_000,
                crystalsDelta = 0,
                keysDelta = 0,
                passXpDelta = 0,
                alloysDelta = 5_000,
                coresDelta = 0,
                playerXpDelta = 0,
                shardTargetId = "zord_samurai_star",
                shardAmount = 100,
                isZordShard = true,
                isMissionVictory = false,
            ).isSuccess,
        )
        listOf("zord_dino_megazord", "zord_dragonzord", "zord_samurai_star").forEach { zId ->
            val currentZ = repo.observeOwnedZords(uid).first().first { it.zordId == zId }
            val unlockCost = com.example.model.GameCatalog.getZord(zId)!!.unlockShards
            if (!currentZ.unlocked) {
                assertTrue(repo.unlockOrUpgradeZord(repo.observeProfile(uid).first()!!, currentZ, unlockCost, "unlock").isSuccess)
            }
        }
        listOf("zord_dino_megazord", "zord_dragonzord").forEach { zId ->
            repeat(99) {
                val p = repo.observeProfile(uid).first()!!
                val z = repo.observeOwnedZords(uid).first().first { it.zordId == zId }
                if (z.level < 100L) {
                    assertTrue(repo.unlockOrUpgradeZord(p, z, 0, "level").isSuccess)
                }
            }
        }
        assertTrue(
            repo.updateMultiZordLoadout(
                listOf("combo_mega_dragonzord", "zord_samurai_star"),
            ).isSuccess,
        )
        val savedProfile = repo.observeProfile(uid).first()!!
        assertEquals(listOf("combo_mega_dragonzord", "zord_samurai_star"), savedProfile.multiZordIds)
        assertTrue(repo.observeOwnedZords(uid).first().none { it.zordId == "combo_mega_dragonzord" })
    }
}
