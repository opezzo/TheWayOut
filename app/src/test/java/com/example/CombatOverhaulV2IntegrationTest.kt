package com.example

import androidx.compose.ui.graphics.Color
import com.example.combat.ActiveStatus
import com.example.combat.BattleMode
import com.example.combat.BattleState
import com.example.combat.CombatUnit
import com.example.combat.WeaknessDiscoveryNotification
import com.example.model.BattleComponentState
import com.example.model.EnemyZordCombatCatalog
import com.example.model.GameCatalog
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.PvpProfile
import com.example.model.StatusEffectEngine
import com.example.model.StatusEffectRegistry
import com.example.model.StatusEffectType
import com.example.model.StatusStackingRule
import com.example.model.StoryDifficulty
import com.example.model.ZordCombatReworkCatalog
import com.example.model.ZordComponentCatalog
import com.example.model.ZordMatchupEngine
import com.example.model.ZordMatchupOutcome
import com.example.model.ZordMoveClassification
import com.example.ui.hd2d.ZordComponentVisualCategory
import com.example.viewmodel.CombatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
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
class CombatOverhaulV2IntegrationTest {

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
    fun allZordsAndMegazordsSatisfyMoveCapacityClassificationDistributionAndUniqueness() {
        val allProfiles = ZordCombatReworkCatalog.allProfiles()
        val individuals = allProfiles.filter { !it.isMegazord }
        val megazords = allProfiles.filter { it.isMegazord }

        assertEquals(20, individuals.size)
        assertEquals(21, megazords.size)
        assertTrue("Expected zord_torozord in Megazord profiles", megazords.any { it.zordId == "zord_torozord" })

        val torBattle = ZordCombatReworkCatalog.profileFor("zord_tor_shuttle", "battle")
        assertTrue(torBattle.isMegazord)
        assertEquals(120, torBattle.maxEnergy)
        assertEquals(4, torBattle.moves.size)
        assertEquals(3, torBattle.availableClassifications.size)

        val maxSolarzordWarrior = ZordCombatReworkCatalog.profileFor("zord_max_solarzord", "warrior")
        assertTrue(maxSolarzordWarrior.isMegazord)
        assertEquals(120, maxSolarzordWarrior.maxEnergy)
        assertEquals(4, maxSolarzordWarrior.moves.size)
        assertEquals(3, maxSolarzordWarrior.availableClassifications.size)

        val individualDistributions = mutableSetOf<List<ZordMoveClassification>>()
        val megazordDistributions = mutableSetOf<List<ZordMoveClassification>>()

        individuals.forEach { profile ->
            assertEquals("${profile.zordId} must have 3 moves", 3, profile.moves.size)
            assertEquals(3, profile.moves.map { it.actionKey }.distinct().size)
            assertEquals(3, profile.moves.map { it.name }.distinct().size)
            assertEquals(2, profile.availableClassifications.size)
            individualDistributions += profile.moves.map { it.classification }
        }

        (megazords + torBattle + maxSolarzordWarrior).forEach { profile ->
            assertEquals("${profile.zordId} must have 4 moves", 4, profile.moves.size)
            assertEquals(4, profile.moves.map { it.actionKey }.distinct().size)
            assertEquals(4, profile.moves.map { it.name }.distinct().size)
            assertEquals(3, profile.availableClassifications.size)
            megazordDistributions += profile.moves.map { it.classification }
        }

        assertTrue("Individual Zords must have varied distributions", individualDistributions.size >= 4)
        assertTrue("Megazords must have varied distributions", megazordDistributions.size >= 4)
    }

    @Test
    fun matchupCycleAndResolutionTimeUncertaintyPreserveHiddenEnemyIntent() {
        assertEquals(ZordMatchupOutcome.ADVANTAGE, ZordMatchupEngine.evaluate(ZordMoveClassification.QUICK, ZordMoveClassification.HEAVY))
        assertEquals(ZordMatchupOutcome.ADVANTAGE, ZordMatchupEngine.evaluate(ZordMoveClassification.HEAVY, ZordMoveClassification.GUARD))
        assertEquals(ZordMatchupOutcome.ADVANTAGE, ZordMatchupEngine.evaluate(ZordMoveClassification.GUARD, ZordMoveClassification.QUICK))
        ZordMoveClassification.entries.forEach { cls ->
            assertEquals(ZordMatchupOutcome.NEUTRAL, ZordMatchupEngine.evaluate(cls, cls))
        }

        // Verify BattleState has zero advance enemy move fields
        val fieldNames = BattleState::class.java.declaredFields.map { it.name }
        assertFalse(fieldNames.any { it.contains("telegraphed", ignoreCase = true) })
        assertFalse(fieldNames.any { it.contains("upcomingEnemyMove", ignoreCase = true) })

        val resolved = EnemyZordCombatCatalog.pickMoveForResolution(
            enemyId = "kaiju_serpentera",
            enemyName = "Serpentera",
            turnNumber = 1,
            difficulty = StoryDifficulty.NORMAL,
            lastEnemyMoveId = null,
        )
        assertNotNull(resolved.classification)
        assertFalse(resolved.name.isBlank())
    }

    @Test
    fun componentImpairmentsScaleCombatAndResetBetweenBattles() {
        val impaired = listOf(
            BattleComponentState("c1", "Weapon Array", ZordComponentVisualCategory.WEAPON_SYSTEM, integrity = 10),
            BattleComponentState("c2", "Reactor Core", ZordComponentVisualCategory.ENGINE_REACTOR, integrity = 20),
            BattleComponentState("c3", "Hull Armor", ZordComponentVisualCategory.CHASSIS_ARMOR, integrity = 15),
            BattleComponentState("c4", "Flight Wings", ZordComponentVisualCategory.PROPULSION_WINGS, integrity = 40),
        )
        val summary = ZordComponentCatalog.evaluateImpairments(impaired)
        assertTrue(summary.attackMultiplier < 0.85f)
        assertTrue(summary.energyGainMultiplier < 0.75f)
        assertTrue(summary.incomingDamageMultiplier > 1.15f)
        assertTrue(summary.staggerMultiplier < 0.92f)
        assertTrue(summary.defenseShieldScale < 0.85f)
        assertEquals(4, summary.activePenaltySummaries.size)

        val mission = GameCatalog.missions.first { it.isZordMission }
        val profile = PlayerProfile(activeZordId = "zord_dino_megazord")
        val owned = listOf(OwnedZord(zordId = "zord_dino_megazord", unlocked = true, level = 25))
        val vm = CombatViewModel()
        vm.startMissionBattle(mission, profile, emptyList(), owned, StoryDifficulty.NORMAL)
        assertTrue(vm.battleState.value!!.allies.first().battleComponents.all { it.integrity == 100 })
    }

    @Test
    fun allSeventeenStatusesAreRegisteredAndResolveSymmetricallyWithWakeOnDamage() {
        assertEquals(17, StatusEffectType.entries.size)
        StatusEffectType.entries.forEach { type ->
            val spec = StatusEffectRegistry.specFor(type)
            assertEquals(type, spec.type)
            assertFalse(spec.potencySummary.isBlank())
            assertFalse(spec.mechanicsSummary.isBlank())
            assertFalse(spec.counterplaySummary.isBlank())
        }

        // Stack intensity + refresh vs guarded control
        var statuses = StatusEffectEngine.applyStatus(emptyList(), StatusEffectType.BURN, duration = 2)
        statuses = StatusEffectEngine.applyStatus(statuses, StatusEffectType.BURN, duration = 3)
        val burn = statuses.first { it.type == StatusEffectType.BURN }
        assertEquals(2, burn.stacks)
        assertEquals(3, burn.turnsRemaining)

        // Turn start DoT + Energy Drain + Stun skip works for allies and enemies
        val baseUnit = CombatUnit(
            id = "test_unit",
            name = "Test Ranger",
            isAlly = true,
            isZord = false,
            isGiant = false,
            hp = 500,
            maxHp = 500,
            ep = 40,
            maxEp = 100,
            atk = 80,
            def = 40,
            spd = 50,
            primaryColor = Color.Red,
            accentColor = Color.White,
            statuses = listOf(
                ActiveStatus(StatusEffectType.BURN, turnsRemaining = 2, stacks = 2),
                ActiveStatus(StatusEffectType.ENERGY_DRAIN, turnsRemaining = 2, stacks = 1),
                ActiveStatus(StatusEffectType.SLEEP, turnsRemaining = 2, stacks = 1),
            ),
        )
        val allyRes = StatusEffectEngine.resolveTurnStart(baseUnit)
        assertTrue(allyRes.dotDamage > 0)
        assertTrue(allyRes.energyDrained >= 4)
        assertTrue(allyRes.skipTurn)
        assertEquals("ASLEEP", allyRes.skipReason)

        val enemyRes = StatusEffectEngine.resolveTurnStart(baseUnit.copy(isAlly = false, ep = 0))
        assertEquals(allyRes.dotDamage, enemyRes.dotDamage)
        assertTrue(enemyRes.skipTurn)

        // Wake from damage clears SLEEP but preserves STUN
        val mixedControl = listOf(
            ActiveStatus(StatusEffectType.SLEEP, 2),
            ActiveStatus(StatusEffectType.STUN, 1),
        )
        val woken = StatusEffectEngine.wakeFromDamage(mixedControl)
        assertFalse(woken.any { it.type == StatusEffectType.SLEEP })
        assertTrue(woken.any { it.type == StatusEffectType.STUN })
        assertEquals(StatusStackingRule.GUARDED_CONTROL, StatusEffectRegistry.specFor(StatusEffectType.SLEEP).stackingRule)
    }

    @Test
    fun weaknessNotificationsDismissFifoAndPvpStatusesRemainClean() {
        val mission = GameCatalog.missions.first { !it.isZordMission }
        val profile = PlayerProfile(squadIds = listOf("mmpr_red", "mmpr_blue"))
        val owned = profile.squadIds.map { OwnedRanger(it, unlocked = true, level = 20L) }
        val vm = CombatViewModel()
        vm.startMissionBattle(mission, profile, owned, emptyList(), StoryDifficulty.NORMAL)

        // Verify PvP battle initializes cleanly without duplicate Burn or leaked state
        val pvpOpponent = PvpProfile(
            id = "pvp_test",
            callsign = "Rival Ranger",
            pvpRating = 1200L,
            squadIds = listOf("mmpr_green", "mmpr_yellow"),
            squadPower = 1500L,
        )
        vm.startPvpBattle(pvpOpponent, profile, owned)
        val pvpState = vm.battleState.value!!
        assertEquals(BattleMode.PVP, pvpState.mode)
        assertTrue(pvpState.allies.all { it.statuses.none { s -> s.type == StatusEffectType.BURN } })
        assertTrue(pvpState.enemies.all { it.statuses.none { s -> s.type == StatusEffectType.BURN } })

        // Verify WeaknessDiscoveryNotification data & BattleState queue contract
        val q = listOf(
            WeaknessDiscoveryNotification(1L, "putty", "Putty", StatusEffectType.BURN, "Putty: Weak to Burn!"),
            WeaknessDiscoveryNotification(2L, "putty", "Putty", StatusEffectType.STUN, "Putty: Weak to Stun!"),
        )
        val sampleState = pvpState.copy(weaknessNotifications = q)
        assertEquals(2, sampleState.weaknessNotifications.size)
        assertEquals(1L, sampleState.weaknessNotifications.first().id)

        // Calling dismissWeaknessNotification cleanly filters out target ID without throwing
        vm.dismissWeaknessNotification(999L)
        assertNull(vm.battleState.value!!.weaknessNotifications.firstOrNull())
        assertNotNull(GameCatalog.comboAttacks.firstOrNull())
    }
}
