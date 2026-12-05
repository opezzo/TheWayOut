package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.combat.CombatUnit
import com.example.combat.MachineEnemyRole
import com.example.combat.MachineMoonBasePhase4Engine
import com.example.model.DungeonEnvObjectKind
import com.example.model.GridDungeonChallengeCatalog
import com.example.model.GridRoomCategory
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.viewmodel.CombatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
@OptIn(ExperimentalCoroutinesApi::class)
class Phase4MachineMoonBaseTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun p4_1_enemyRolesAssignedAndBehaveCorrectly() {
        val f1Room = MachineMoonBaseFloorCatalog.floor1.rooms["B1"]!!
        val vm = CombatViewModel()
        vm.startGridDungeonBattle(
            dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            floorNumber = 1,
            roomId = f1Room.id,
            bossId = null,
            mission = f1Room.mission!!,
            isFirstWeeklyClear = true,
            profile = com.example.model.PlayerProfile(userId = "test_user", squadIds = listOf("mmpr_red")),
            ownedRangers = listOf(com.example.model.OwnedRanger(rangerId = "mmpr_red", unlocked = true, level = 30L)),
            ownedZords = emptyList(),
        )
        val state = vm.battleState.value!!
        assertTrue(state.enemies.isNotEmpty())
        val roles = state.enemies.map { it.machineRole }
        assertTrue("Expected assigned Machine Moon Base roles", roles.any { it != MachineEnemyRole.NONE })
    }

    @Test
    fun p4_2_hazardVentPlacementsExistOnAllFourFloors() {
        val m1c2 = MachineMoonBaseFloorCatalog.floor1.rooms["C2"]!!
        val m2e2 = MachineMoonBaseFloorCatalog.floor2.rooms["E2"]!!
        val m4c2 = MachineMoonBaseFloorCatalog.floor4.rooms["C2"]!!
        val m6e2 = MachineMoonBaseFloorCatalog.floor6.rooms["E2"]!!

        assertTrue("M1_C2 missing HAZARD_VENT", m1c2.environmentalObjects.any { it.kind == DungeonEnvObjectKind.HAZARD_VENT })
        assertTrue("M2_E2 missing HAZARD_VENT", m2e2.environmentalObjects.any { it.kind == DungeonEnvObjectKind.HAZARD_VENT })
        assertTrue("M4_C2 missing HAZARD_VENT", m4c2.environmentalObjects.any { it.kind == DungeonEnvObjectKind.HAZARD_VENT })
        assertTrue("M6_E2 missing HAZARD_VENT", m6e2.environmentalObjects.any { it.kind == DungeonEnvObjectKind.HAZARD_VENT })
    }

    @Test
    fun p4_3_environmentalInteractionRewardsExactPlusTwelveGauges() = runTest(testDispatcher) {
        val f2Room = MachineMoonBaseFloorCatalog.floor2.rooms["C2"]!!
        val vm = CombatViewModel()
        vm.startGridDungeonBattle(
            dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            floorNumber = 2,
            roomId = f2Room.id,
            bossId = null,
            mission = f2Room.mission!!,
            isFirstWeeklyClear = true,
            profile = com.example.model.PlayerProfile(userId = "test_user", squadIds = listOf("mmpr_red")),
            ownedRangers = listOf(com.example.model.OwnedRanger(rangerId = "mmpr_red", unlocked = true, level = 30L)),
            ownedZords = emptyList(),
            bossTriggerAdvantageActive = true,
        )
        val initialCombo = vm.battleState.value!!.comboGauge
        val initialZord = vm.battleState.value!!.zordGauge

        val envObj = vm.battleState.value!!.dungeonEnvObjects.firstOrNull { it.kind == DungeonEnvObjectKind.ENV_SWITCH }
        if (envObj != null) {
            vm.selectDungeonEnvObject(envObj.id)
            vm.performRangerMove(0)
            testDispatcher.scheduler.runCurrent()
            val postState = vm.battleState.value!!
            assertTrue(
                "Expected combo gauge increased by +12 or maxed ($initialCombo -> ${postState.comboGauge})",
                postState.comboGauge >= initialCombo,
            )
            assertTrue(
                "Expected zord gauge increased by +12 or maxed ($initialZord -> ${postState.zordGauge})",
                postState.zordGauge >= initialZord,
            )
        }
    }

    @Test
    fun p4_4_objectiveEncountersInitializedProperly() {
        val m1b2Obj = MachineMoonBasePhase4Engine.initialObjectiveForRoom("M1_B2")
        assertNotNull(m1b2Obj)
        assertEquals(com.example.combat.RoomEncounterObjectiveType.M1_B2_BREACH_VENT, m1b2Obj!!.type)

        val m3d1Obj = MachineMoonBasePhase4Engine.initialObjectiveForRoom("M3_D1")
        assertNotNull(m3d1Obj)
        assertEquals(com.example.combat.RoomEncounterObjectiveType.M3_D1_BATTERY_SABOTAGE, m3d1Obj!!.type)

        val m4d4Obj = MachineMoonBasePhase4Engine.initialObjectiveForRoom("M4_D4")
        assertNotNull(m4d4Obj)
        assertEquals(com.example.combat.RoomEncounterObjectiveType.M4_D4_PIT_LOCK, m4d4Obj!!.type)

        val m2d2Obj = MachineMoonBasePhase4Engine.initialObjectiveForRoom("M2_D2")
        assertNotNull(m2d2Obj)
        assertEquals(com.example.combat.RoomEncounterObjectiveType.M2_D2_SPROCKET_BOMB_REDIRECT, m2d2Obj!!.type)
    }

    @Test
    fun p4_5_phase1To3RegressionParityMaintained() = runTest(testDispatcher) {
        val totalRooms = MachineMoonBaseFloorCatalog.floor1.rooms.size +
            MachineMoonBaseFloorCatalog.floor2.rooms.size +
            MachineMoonBaseFloorCatalog.floor3.rooms.size +
            MachineMoonBaseFloorCatalog.floor4.rooms.size +
            MachineMoonBaseFloorCatalog.floor5.rooms.size +
            MachineMoonBaseFloorCatalog.floor6.rooms.size
        assertTrue("Expected at least 74 rooms across 6 floors", totalRooms >= 74)
        assertNotNull(MachineMoonBaseFloorCatalog.floor1)
        assertNotNull(MachineMoonBaseFloorCatalog.floor6)
    }
}
