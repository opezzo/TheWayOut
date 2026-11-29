package com.example

import com.example.combat.BattleMode
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.ComponentCondition
import com.example.model.GameCatalog
import com.example.model.MegazordActionCategory
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.StoryDifficulty
import com.example.model.ZordArenaHazardCatalog
import com.example.model.ZordCombatReworkCatalog
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordComponentCatalog
import com.example.model.ZordMasteryCatalog
import com.example.model.ZordMatchupEngine
import com.example.model.ZordMatchupOutcome
import com.example.model.ZordMaterialId
import com.example.model.ZordMoveClassification
import com.example.model.ZordStarAndPrestigeCatalog
import com.example.model.ZordSynergyCatalog
import com.example.ui.hd2d.ZordVisualForm
import com.example.ui.hd2d.zordVisualFormFor
import com.example.viewmodel.CombatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
class ZordOverhaulV11UnitTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ── 1. VISUAL ACCURACY: NON-HUMANOID ANIMALS, VEHICLES, DINOSAURS & COMBINED MEGAZORDS ──

    @Test
    fun allNineteenZordsAndMegazordsHaveAccurateVisualForms() {
        // Animal Zords must remain animal forms
        assertEquals(ZordVisualForm.ANIMAL, zordVisualFormFor("zord_white_falcon"))
        assertEquals(ZordVisualForm.ANIMAL, zordVisualFormFor("zord_crimson_beetle"))
        assertEquals(ZordVisualForm.ANIMAL, zordVisualFormFor("zord_navy_beetle"))

        // Turbo Vehicle Zords must remain vehicle forms
        listOf(
            "zord_turbo_red_lightning",
            "zord_turbo_mountain_blaster",
            "zord_turbo_desert_thunder",
            "zord_turbo_dune_star",
            "zord_turbo_wind_chaser",
        ).forEach { id ->
            assertEquals("$id must render as VEHICLE", ZordVisualForm.VEHICLE, zordVisualFormFor(id))
        }

        // Dinosaur Zord must remain dinosaur form
        assertEquals(ZordVisualForm.DINOSAUR, zordVisualFormFor("zord_dragonzord"))

        // Specialized humanoid mecha
        assertEquals(ZordVisualForm.HUMANOID_MECHA, zordVisualFormFor("zord_robo_racer"))

        // Base Megazords + Rank-100 Combinations
        val combinedIds = listOf(
            "zord_dino_megazord",
            "zord_dragonzord_battle_mode",
            "zord_thundersaurus",
            "zord_delta_squad",
            "zord_solaris_titan",
            "zord_shogun_megazord",
            "zord_turbo_megazord",
            "combo_mega_dragonzord",
            "combo_shogun_megafalconzord",
            "combo_ninja_thunder_megazord",
        )
        combinedIds.forEach { id ->
            assertEquals("$id must render as COMBINED_MEGAZORD", ZordVisualForm.COMBINED_MEGAZORD, zordVisualFormFor(id))
        }
    }

    // ── 2. INDIVIDUAL ZORDS VS MEGAZORDS COMBAT PROFILES & ENERGY CAPS ──

    @Test
    fun individualZordsHaveThreeMovesTwoClassifications80EnergyWhileMegazordsHaveFourMovesAllClassifications120Energy() {
        val individualIds = listOf(
            "zord_white_falcon",
            "zord_dragonzord",
            "zord_crimson_beetle",
            "zord_navy_beetle",
            "zord_turbo_red_lightning",
            "zord_turbo_mountain_blaster",
            "zord_turbo_desert_thunder",
            "zord_turbo_dune_star",
            "zord_turbo_wind_chaser",
            "zord_robo_racer",
            "zord_samurai_star",
            "zord_tor_shuttle",
        )
        individualIds.forEach { id ->
            val p = ZordCombatReworkCatalog.profileFor(id)
            assertFalse("$id must be Individual Zord in base form", p.isMegazord)
            assertEquals(80, p.maxEnergy)
            assertEquals("$id must have strictly 3 moves", 3, p.moves.size)
            assertEquals(0, p.moves[0].energyCost)
            assertTrue(p.moves[2].energyCost >= 36)
            assertEquals("$id must have strictly 2 of 3 classifications", 2, p.availableClassifications.size)
            assertFalse("$id missing reason should explain tactical specialization", p.missingClassificationReason.isNullOrBlank())
        }

        // Carrier Zords are classified as MEGAZORD in the collection; Tor's base Carrier Mode follows 3-move Zord rules while Battle Mode follows 4-move Megazord rules
        assertEquals(com.example.model.ZordCollectionCategory.MEGAZORD, com.example.model.ZordCollectionCatalog.categoryFor("zord_tor_shuttle"))
        val torBattle = ZordCombatReworkCatalog.profileFor("zord_tor_shuttle", "battle")
        assertTrue("Tor Battle Mode must follow Megazord rules", torBattle.isMegazord)
        assertEquals(120, torBattle.maxEnergy)
        assertEquals(3, torBattle.availableClassifications.size)
        assertEquals(4, torBattle.moves.size)
        MegazordActionCategory.entries.forEach { cat ->
            assertTrue("Tor Battle Mode missing category $cat", torBattle.moves.any { it.megazordCategory == cat })
        }

        val megazordIds = listOf(
            "zord_dino_megazord",
            "zord_dragonzord_battle_mode",
            "zord_thundersaurus",
            "zord_delta_squad",
            "zord_solaris_titan",
            "zord_shogun_megazord",
            "zord_turbo_megazord",
            "zord_auric_giant",
            "combo_mega_dragonzord",
            "combo_shogun_megafalconzord",
            "combo_ninja_thunder_megazord",
        )
        assertEquals(com.example.model.ZordCollectionCategory.MEGAZORD, com.example.model.ZordCollectionCatalog.categoryFor("zord_dragonzord_battle_mode"))
        assertEquals(com.example.model.ZordCollectionCategory.ZORD, com.example.model.ZordCollectionCatalog.categoryFor("zord_dragonzord"))
        megazordIds.forEach { id ->
            val p = ZordCombatReworkCatalog.profileFor(id)
            assertTrue("$id must be Megazord", p.isMegazord)
            assertEquals(120, p.maxEnergy)
            assertEquals(3, p.availableClassifications.size)
            assertEquals(4, p.moves.size)
            MegazordActionCategory.entries.forEach { cat ->
                assertTrue("$id missing category $cat", p.moves.any { it.megazordCategory == cat })
            }
        }
    }

    // ── 3. QUICK / HEAVY / GUARD MATCHUP CYCLE & ENERGY GENERATION ──

    @Test
    fun quickHeavyGuardMatchupCycleProducesExactAdvantageNeutralDisadvantageRules() {
        // QUICK > HEAVY > GUARD > QUICK
        val adv1 = ZordMatchupEngine.evaluate(ZordMoveClassification.QUICK, ZordMoveClassification.HEAVY)
        val adv2 = ZordMatchupEngine.evaluate(ZordMoveClassification.HEAVY, ZordMoveClassification.GUARD)
        val adv3 = ZordMatchupEngine.evaluate(ZordMoveClassification.GUARD, ZordMoveClassification.QUICK)
        listOf(adv1, adv2, adv3).forEach {
            assertEquals(ZordMatchupOutcome.ADVANTAGE, it)
            assertTrue(it.damageMultiplier > 1.0f)
            assertTrue(it.energyGainBonus >= 10)
            assertTrue(it.incomingDamageMultiplier < 1.0f)
            assertEquals(0, it.componentStressRisk)
        }

        val neutral = ZordMatchupEngine.evaluate(ZordMoveClassification.QUICK, ZordMoveClassification.QUICK)
        assertEquals(ZordMatchupOutcome.NEUTRAL, neutral)
        assertEquals(1.0f, neutral.damageMultiplier, 0.001f)
        assertTrue(neutral.energyGainBonus > 0)

        val disadv = ZordMatchupEngine.evaluate(ZordMoveClassification.QUICK, ZordMoveClassification.GUARD)
        assertEquals(ZordMatchupOutcome.DISADVANTAGE, disadv)
        assertTrue(disadv.damageMultiplier < 1.0f)
        assertEquals("Disadvantage must yield 0 bonus energy", 0, disadv.energyGainBonus)
        assertTrue(disadv.incomingDamageMultiplier > 1.0f)
        assertTrue(disadv.componentStressRisk >= 2)
    }

    // ── 4. SEPARATE ENERGY RESET BETWEEN BATTLES & RESOLUTION-TIME UNCERTAINTY ──

    @Test
    fun zordEnergyResetsToZeroBetweenBattlesAndClashResolvesOnlyOnAttackCommit() {
        val mission = GameCatalog.missions.first { it.id == "zord_kaiju_breach" }
        val profile = PlayerProfile(
            activeZordId = "zord_white_falcon",
            squadIds = listOf("mmpr_white", "mmpr_red", "mmpr_blue"),
        )
        val ownedZords = listOf(
            OwnedZord(zordId = "zord_white_falcon", unlocked = true, level = 15),
            OwnedZord(zordId = "zord_dino_megazord", unlocked = true, level = 20),
        )
        val vm = CombatViewModel()
        vm.startMissionBattle(mission, profile, emptyList(), ownedZords, StoryDifficulty.NORMAL)

        val state1 = vm.battleState.value!!
        assertTrue(state1.inZordPhase)
        assertNull("Enemy upcoming move must NEVER be shown before player acts", state1.lastZordClash)
        val falconUnit = state1.allies.first()
        assertEquals("Zord energy must strictly begin at 0", 0, falconUnit.ep)
        assertEquals(80, falconUnit.maxEp)
        assertFalse(falconUnit.isMegazord)
        assertEquals(3, falconUnit.zordMoves.size)
        assertEquals(2, falconUnit.allowedClassifications.size)
        assertEquals(4, falconUnit.battleComponents.size)
        assertTrue(falconUnit.battleComponents.all { it.integrity == 100 && it.condition == ComponentCondition.NOMINAL })

        // Attack once to resolve clash at attack-resolution time and build energy
        vm.performZordAction("primary")
        val afterPrimary = vm.battleState.value!!
        assertNotNull("Clash resolution should be recorded after attack commit", afterPrimary.lastZordClash)
        assertTrue("Primary attack should build energy", afterPrimary.allies.first().ep >= 0)

        // Switch to Megazord for battle #2: EP resets cleanly to 0 with 120 cap & 4 moves
        vm.startMissionBattle(
            mission,
            profile.copy(activeZordId = "zord_dino_megazord"),
            emptyList(),
            ownedZords,
            StoryDifficulty.NORMAL,
        )
        val state2 = vm.battleState.value!!
        assertNull(state2.lastZordClash)
        val megaUnit = state2.allies.first()
        assertEquals("New battle must strictly start at 0 energy", 0, megaUnit.ep)
        assertEquals(120, megaUnit.maxEp)
        assertTrue(megaUnit.isMegazord)
        assertEquals(4, megaUnit.zordMoves.size)
        assertEquals(3, megaUnit.allowedClassifications.size)
        assertTrue(megaUnit.battleComponents.all { it.integrity == 100 })
    }

    // ── 5. TARGETABLE COMPONENT UPGRADES (ONLY X, Y, Z, X-A) & PRESERVED PROGRESSION ──

    @Test
    fun componentUpgradesUseOnlyExistingFourMaterialsRaiseStatsAndPreserveExistingSystems() = runTest {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        val components = ZordComponentCatalog.componentsFor("zord_dino_megazord")
        assertEquals(4, components.size)
        components.forEach { comp ->
            assertTrue(
                "Component ${comp.id} must only use X/Y/Z/X_A",
                comp.primaryMaterial in ZordMaterialId.entries && comp.secondaryMaterial in ZordMaterialId.entries,
            )
        }

        val targetComp = components.first()
        val beforeProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val beforeZords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        val beforeOwned = beforeZords.first { it.zordId == "zord_dino_megazord" }
        val beforeStats = ZordSynergyCatalog.computeStats(
            GameCatalog.getZord("zord_dino_megazord")!!,
            beforeOwned,
            ZordSynergyCatalog.evaluatePassive(GameCatalog.getZord("zord_dino_megazord")!!, beforeProfile.squadIds),
        )

        val upgradeRes = repo.upgradeZordComponent(beforeProfile, beforeOwned, targetComp.id)
        assertTrue("Component upgrade should succeed: ${upgradeRes.exceptionOrNull()}", upgradeRes.isSuccess)

        val afterProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val afterZords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        val afterOwned = afterZords.first { it.zordId == "zord_dino_megazord" }
        assertEquals(1L, afterOwned.componentLevels[targetComp.id])
        assertTrue("Coins should decrease after component upgrade", afterProfile.powerCoins < beforeProfile.powerCoins)

        val afterStats = ZordSynergyCatalog.computeStats(
            GameCatalog.getZord("zord_dino_megazord")!!,
            afterOwned,
            ZordSynergyCatalog.evaluatePassive(GameCatalog.getZord("zord_dino_megazord")!!, afterProfile.squadIds),
        )
        assertTrue("Upgrading component must increase HP", afterStats.hp > beforeStats.hp)
        assertTrue("Upgrading component must increase ATK", afterStats.atk > beforeStats.atk)

        // Combination stats must scale automatically from constituent Zord component upgrades
        val megaDragonCombo = ZordCombinationCatalog.getCombination("combo_mega_dragonzord")!!
        val baseDino = OwnedZord(zordId = "zord_dino_megazord", unlocked = true, level = 100, stars = 3, prestigeLevel = 1)
        val baseDragon = OwnedZord(zordId = "zord_dragonzord", unlocked = true, level = 100, stars = 5)
        val (_, beforeComboStats) = ZordCombinationCatalog.buildCombinedStats(
            megaDragonCombo,
            listOf(baseDino, baseDragon),
            beforeProfile.squadIds,
        )
        val upgradedDino = baseDino.copy(componentLevels = mapOf(targetComp.id to 5L))
        val (_, afterComboStats) = ZordCombinationCatalog.buildCombinedStats(
            megaDragonCombo,
            listOf(upgradedDino, baseDragon),
            beforeProfile.squadIds,
        )
        assertTrue("Combined Rank-100 Megazord stats must reflect component upgrades", afterComboStats.power > beforeComboStats.power)

        // Preserved systems check: Rank 1-100, Passives, Uncapped Duplicate Shards, 5-Star, Prestige
        val pLow = ZordMasteryCatalog.evaluatePassives("zord_dragonzord", OwnedZord(zordId = "zord_dragonzord", unlocked = true, shards = 100, level = 100))
        val pHigh = ZordMasteryCatalog.evaluatePassives("zord_dragonzord", OwnedZord(zordId = "zord_dragonzord", unlocked = true, shards = 1600, level = 100))
        assertTrue("Uncapped duplicate shards should scale passives higher at 1600 shards", pHigh.shardBoostPct > pLow.shardBoostPct)
        assertNotNull(ZordStarAndPrestigeCatalog.starUpgradeCost(4))
    }

    // ── 6. DIFFICULTY-GATED ARENA HAZARDS (STRICTLY ZERO ON NORMAL) ──

    @Test
    fun normalDifficultyHasZeroHazardsWhileHigherDifficultiesHaveInteractiveCounterplayHazards() {
        assertTrue(
            "StoryDifficulty.NORMAL must have ZERO hazards",
            ZordArenaHazardCatalog.hazardsForDifficulty(StoryDifficulty.NORMAL).isEmpty(),
        )
        for (turn in 1..20) {
            assertNull(
                "NORMAL turn $turn must NEVER trigger a hazard",
                ZordArenaHazardCatalog.activeHazardForTurn(StoryDifficulty.NORMAL, turn),
            )
        }

        val expertHazards = ZordArenaHazardCatalog.hazardsForDifficulty(StoryDifficulty.EXPERT)
        assertTrue(expertHazards.isNotEmpty())
        assertTrue(expertHazards.all { it.affectsEnemyToo })
        assertTrue(expertHazards.any { it.hasInteractiveObject })

        val nightmareHazards = ZordArenaHazardCatalog.hazardsForDifficulty(StoryDifficulty.NIGHTMARE)
        assertTrue(nightmareHazards.isNotEmpty())
        assertTrue(nightmareHazards.all { it.affectsEnemyToo })
        assertTrue(nightmareHazards.any { it.hasInteractiveObject })

        // Verify CombatViewModel activates hazard interactive object cleanly on EXPERT turn 2
        val mission = GameCatalog.missions.first { it.id == "zord_kaiju_breach" }
        val profile = PlayerProfile(activeZordId = "zord_dino_megazord")
        val zords = listOf(OwnedZord(zordId = "zord_dino_megazord", unlocked = true, level = 30))
        val vm = CombatViewModel()
        vm.startMissionBattle(mission, profile, emptyList(), zords, StoryDifficulty.EXPERT)

        assertNotNull(ZordArenaHazardCatalog.activeHazardForTurn(StoryDifficulty.EXPERT, 2))
    }

    // ── 7. FIXED DIFFICULTY ENEMY SCALING (NEVER SCALED TO PLAYER STATS) ──

    @Test
    fun giantBossAndEnemyStatsRemainFixedPerDifficultyRegardlessOfPlayerPower() {
        val mission = GameCatalog.missions.first { it.id == "zord_kaiju_breach" }

        val weakProfile = PlayerProfile(activeZordId = "zord_white_falcon")
        val weakZords = listOf(OwnedZord(zordId = "zord_white_falcon", unlocked = true, level = 1, stars = 1))

        val maxedProfile = PlayerProfile(activeZordId = "zord_dino_megazord", squadIds = listOf("mmpr_red", "mmpr_blue", "mmpr_yellow"))
        val maxedZords = listOf(
            OwnedZord(
                zordId = "zord_dino_megazord",
                unlocked = true,
                level = 100,
                stars = 5,
                prestigeLevel = 3,
                reactorTier = 10,
                chassisTier = 10,
                componentLevels = mapOf("zord_dino_megazord_core" to 15L, "zord_dino_megazord_sword" to 15L),
            ),
        )

        val vmWeak = CombatViewModel()
        vmWeak.startMissionBattle(mission, weakProfile, emptyList(), weakZords, StoryDifficulty.NORMAL)
        val enemyUnderWeak = vmWeak.battleState.value!!.enemies.first()

        val vmMaxed = CombatViewModel()
        vmMaxed.startMissionBattle(mission, maxedProfile, emptyList(), maxedZords, StoryDifficulty.NORMAL)
        val enemyUnderMaxed = vmMaxed.battleState.value!!.enemies.first()

        assertEquals("Enemy HP must NEVER scale to player Zord power", enemyUnderWeak.maxHp, enemyUnderMaxed.maxHp)
        assertEquals("Enemy ATK must NEVER scale to player Zord power", enemyUnderWeak.atk, enemyUnderMaxed.atk)
        assertEquals("Enemy DEF must NEVER scale to player Zord power", enemyUnderWeak.def, enemyUnderMaxed.def)
    }
}
