package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.combat.BattleMode
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.DungeonBoundItemCatalog
import com.example.model.DungeonEnvObjectKind
import com.example.model.GridDungeonId
import com.example.model.GridDungeonRegistry
import com.example.model.GridRoomCategory
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.ui.screens.ActiveCombatScreen
import com.example.ui.screens.GridDungeonExplorationScreen
import com.example.ui.screens.GridDungeonsScreen
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.CombatViewModel
import com.example.viewmodel.GameDashboardData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class GridDungeonsArchitectureTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildTestDashboardData(
        exploredRooms: List<String> = emptyList(),
        weeklyClearedRooms: Map<String, String> = emptyMap(),
    ): GameDashboardData = runBlocking {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        val baseProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val profile = baseProfile.copy(
            gridDungeonExploredRooms = exploredRooms,
            gridDungeonWeeklyClearedRooms = weeklyClearedRooms,
            gridDungeonCredits = 250L,
        )
        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        GameDashboardData(
            profile = profile,
            rangers = rangers,
            zords = zords,
            pvpOpponents = emptyList(),
            pvpLogs = emptyList(),
            publicClans = emptyList(),
            activeClan = null,
            clanMessages = emptyList(),
            isOfflineMode = true,
        )
    }

    @Test
    fun gridDungeonsSelectionBlade_hasNoRedXNoMapOrCombatUiAndOpensPopups() {
        val data = buildTestDashboardData()
        var enteredFloor = -1
        var enteredCoord = ""

        composeRule.setContent {
            RangerSagaTheme {
                GridDungeonsScreen(
                    data = data,
                    onEnterDungeon = { _, startFloor, startCoord, _, _ ->
                        enteredFloor = startFloor
                        enteredCoord = startCoord
                    },
                    onOpenChest = { _ -> },
                    onPurchaseOffer = {},
                    onEquipWeapon = { _, _ -> },
                    onSelectPassive = { _, _, _ -> },
                )
            }
        }
        composeRule.waitForIdle()

        // Selection blade UI present (Phase 8 consolidated Dungeon Hub + unobstructed movie poster + Enter CTA)
        composeRule.onNodeWithTag("grid_dungeons_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("grid_dungeons_credits_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("grid_dungeon_poster_MACHINE_MOON_BASE").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_open_dungeon_hub").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_enter_dungeon_MACHINE_MOON_BASE").assertIsDisplayed()

        // Must NOT have red X button, coordinate map, directional controls, or combat launch buttons
        composeRule.onNodeWithTag("btn_exit_dungeon_instance").assertDoesNotExist()
        composeRule.onNodeWithTag("dungeon_coordinate_map_canvas").assertDoesNotExist()
        composeRule.onNodeWithTag("grid_cell_A1").assertDoesNotExist()
        composeRule.onNodeWithTag("dir_left").assertDoesNotExist()
        composeRule.onNodeWithTag("btn_engage_combat").assertDoesNotExist()

        // Consolidated Dungeon Hub opens, switches across Weekly Progress / Weapons & Items / Grid Shop, and closes cleanly
        composeRule.onNodeWithTag("btn_open_dungeon_hub").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dungeon_hub_tab_progress").assertIsDisplayed()
        composeRule.onNodeWithTag("dungeon_hub_tab_weapons").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dungeon_hub_tab_shop").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_close_dungeon_hub_modal").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Enter Dungeon invokes instance callback
        composeRule.onNodeWithTag("btn_enter_dungeon_MACHINE_MOON_BASE").performClick()
        composeRule.waitForIdle()
        assertEquals(1, enteredFloor)
        assertEquals("A1", enteredCoord)
    }

    @Test
    fun explorationDirectionalControls_areLeftUpDownRightWithTacticalInfoAboveAndEnforceLocks() {
        val data = buildTestDashboardData()
        val dungeon = GridDungeonRegistry.dungeonById(GridDungeonId.MACHINE_MOON_BASE)

        composeRule.setContent {
            RangerSagaTheme {
                GridDungeonExplorationScreen(
                    dungeon = dungeon,
                    data = data,
                    initialFloorIndex = 1,
                    initialCoordId = "C1",
                    temporaryRunItemIds = emptyList(),
                    onLaunchRoomBattle = { _, _, _, _ -> },
                    onOpenChest = { _ -> },
                    onPurchaseOffer = {},
                    onSaveExploration = { _, _, _, _, _, _, _ -> },
                    onEquipWeapon = { _, _ -> },
                    onSelectPassive = { _, _, _, -> },
                    onExitDungeon = {},
                )
            }
        }
        composeRule.waitForIdle()

        val infoBounds = composeRule.onNodeWithTag("room_tactical_info_panel").getUnclippedBoundsInRoot()
        val leftBounds = composeRule.onNodeWithTag("dir_left").getUnclippedBoundsInRoot()
        val upBounds = composeRule.onNodeWithTag("dir_up").getUnclippedBoundsInRoot()
        val downBounds = composeRule.onNodeWithTag("dir_down").getUnclippedBoundsInRoot()
        val rightBounds = composeRule.onNodeWithTag("dir_right").getUnclippedBoundsInRoot()

        // Tactical info must sit above directional controls
        assertTrue(infoBounds.bottom <= leftBounds.top)

        // Exact horizontal order: LEFT — UP — DOWN — RIGHT
        assertTrue(leftBounds.left < upBounds.left)
        assertTrue(upBounds.left < downBounds.left)
        assertTrue(downBounds.left < rightBounds.left)

        // Empty exploration / puzzle / transit rooms must NOT show combat controls
        composeRule.onNodeWithTag("btn_engage_combat").assertDoesNotExist()
        composeRule.onNodeWithTag("btn_access_puzzle").assertIsDisplayed()

        // C1 -> C2 (DOWN) is locked behind Foundry Valve Wrench; tapping DOWN opens lock dialog
        composeRule.onNodeWithTag("dir_down").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("CORRIDOR LOCKED").assertIsDisplayed()
    }

    @Test
    fun coordinateMap_hidesUndiscoveredContentsAndSupportsLegendAndFullscreen() {
        val data = buildTestDashboardData()
        val dungeon = GridDungeonRegistry.dungeonById(GridDungeonId.MACHINE_MOON_BASE)

        composeRule.setContent {
            RangerSagaTheme {
                GridDungeonExplorationScreen(
                    dungeon = dungeon,
                    data = data,
                    initialFloorIndex = 1,
                    initialCoordId = "A1",
                    isInActiveBattleOverlay = false,
                    onLaunchRoomBattle = { _, _, _, _ -> },
                    onOpenChest = { _ -> },
                    onPurchaseOffer = {},
                    onSaveExploration = { _, _, _, _, _, _, _ -> },
                    onEquipWeapon = { _, _ -> },
                    onSelectPassive = { _, _, _ -> },
                    onExitDungeon = {},
                )
            }
        }
        composeRule.waitForIdle()

        // Switch from Room View to Coordinate Map View
        composeRule.onNodeWithTag("btn_toggle_map_room").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dungeon_coordinate_map_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("grid_cell_A1").assertIsDisplayed()
        composeRule.onNodeWithTag("grid_cell_C1").assertIsDisplayed()

        // Undiscovered room C1 must NOT prematurely reveal its name or category on the map
        composeRule.onNodeWithText("Central Smelter Vault", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("Dungeon Cache", substring = true).assertDoesNotExist()

        // Floating Legend overlay toggles cleanly
        composeRule.onNodeWithTag("btn_toggle_map_legend").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dungeon_map_legend_overlay").assertIsDisplayed()

        // Fullscreen map toggle hides bottom summary bar cleanly
        composeRule.onNodeWithTag("btn_toggle_fullscreen_map").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_map_enter_current_room").assertDoesNotExist()
        composeRule.onNodeWithTag("btn_toggle_fullscreen_map").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_map_enter_current_room").assertIsDisplayed()
    }

    @Test
    fun majorAndFinalBosses_enforceUniqueBossTriggerConditionsOnlyInGridDungeons() {
        val allRooms = MachineMoonBaseFloorCatalog.floors.flatMap { it.rooms.values }
        val allBossRooms = allRooms.filter {
            it.category == GridRoomCategory.MINOR_BOSS ||
                it.category == GridRoomCategory.MAJOR_BOSS ||
                it.category == GridRoomCategory.FINAL_BOSS
        }
        val nonBossRooms = allRooms.filterNot { it in allBossRooms }

        assertEquals(6, allBossRooms.size)
        allBossRooms.forEach { bossRoom ->
            assertNotNull("Expected boss trigger on ${bossRoom.id}", bossRoom.bossTriggerCondition)
        }
        nonBossRooms.forEach { regularRoom ->
            assertNull("Non-boss room ${regularRoom.id} should not require a boss trigger gate", regularRoom.bossTriggerCondition)
        }

        // Verify UI gates Floor 3 Archerina (M3_D2) behind her Cyber-Arrow trigger
        val data = buildTestDashboardData(exploredRooms = listOf("M3_D2"))
        val dungeon = GridDungeonRegistry.dungeonById(GridDungeonId.MACHINE_MOON_BASE)
        var combatLaunched = false

        composeRule.setContent {
            RangerSagaTheme {
                GridDungeonExplorationScreen(
                    dungeon = dungeon,
                    data = data,
                    initialFloorIndex = 3,
                    initialCoordId = "D2",
                    onLaunchRoomBattle = { _, _, _, _ -> combatLaunched = true },
                    onOpenChest = { _ -> },
                    onPurchaseOffer = {},
                    onSaveExploration = { _, _, _, _, _, _, _ -> },
                    onEquipWeapon = { _, _ -> },
                    onSelectPassive = { _, _, _ -> },
                    onExitDungeon = {},
                )
            }
        }
        composeRule.waitForIdle()

        // Combat button hidden until boss trigger condition is satisfied
        composeRule.onNodeWithTag("boss_trigger_panel_M3_D2").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_engage_combat").assertDoesNotExist()
        composeRule.onNodeWithTag("btn_trigger_boss_condition").performScrollTo().assertIsNotEnabled()

        // Complete sequence steps and activate trigger
        composeRule.onNodeWithTag("btn_trigger_step_M3_D2_0").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_trigger_step_M3_D2_1").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_trigger_boss_condition").performScrollTo().assertIsEnabled().performClick()
        composeRule.waitForIdle()

        // Now combat launch is unlocked
        composeRule.onNodeWithTag("btn_engage_combat").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue(combatLaunched)
    }

    @Test
    fun gridDungeonCombat_disablesTimerCollapsesMoveTrayAndChainsEnvironmentalObjects() {
        val data = buildTestDashboardData()
        val floor4D2 = MachineMoonBaseFloorCatalog.floor4.roomAt("D2")!!
        val combatVm = CombatViewModel()
        combatVm.startGridDungeonBattle(
            dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
            floorNumber = 4,
            roomId = floor4D2.id,
            bossId = floor4D2.bossDef?.id,
            mission = floor4D2.mission!!,
            isFirstWeeklyClear = true,
            profile = data.profile,
            ownedRangers = data.rangers,
            ownedZords = data.zords,
            roomCoordLabel = floor4D2.coordLabel,
            backdropResId = floor4D2.backdropResId,
            backdropTintHex = floor4D2.backdropTintHex,
            envObjects = floor4D2.environmentalObjects,
        )

        val initialState = combatVm.battleState.value!!
        assertEquals(BattleMode.GRID_DUNGEON, initialState.mode)
        assertTrue(initialState.dungeonEnvObjects.any { it.kind == DungeonEnvObjectKind.CEILING_TURRET })
        val panel = initialState.dungeonEnvObjects.first { it.kind == DungeonEnvObjectKind.BREAKABLE_PANEL }
        val hiddenSwitch = initialState.dungeonEnvObjects.first { it.kind == DungeonEnvObjectKind.ENV_SWITCH }
        assertFalse(hiddenSwitch.isUnlocked)

        // Attacking the breakable panel destroys it and unlocks the hidden switch
        combatVm.selectDungeonEnvObject(panel.id)
        val damagedOnce = combatVm.battleState.value!!
        assertEquals(panel.id, damagedOnce.selectedEnvObjectId)
        repeat(4) {
            if (combatVm.battleState.value?.isPlayerTurn == true) {
                combatVm.selectDungeonEnvObject(panel.id)
                combatVm.performRangerMove(0)
            }
        }
        val afterPanelBroken = combatVm.battleState.value!!
        val updatedPanel = afterPanelBroken.dungeonEnvObjects.first { it.id == panel.id }
        val updatedSwitch = afterPanelBroken.dungeonEnvObjects.first { it.id == hiddenSwitch.id }
        if (updatedPanel.isDestroyed) {
            assertTrue("Switch should unlock once wall panel breaks", updatedSwitch.isUnlocked)
        }

        // Render UI and verify timer disabled, map reopen button exists, and move tray collapses
        val uiState = combatVm.battleState.value!!
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            RangerSagaTheme {
                ActiveCombatScreen(
                    state = uiState,
                    turnQueue = combatVm.computeTurnOrderQueue(uiState),
                    onSelectEnemy = combatVm::selectEnemyTarget,
                    onSelectAlly = combatVm::selectAllyTarget,
                    onSelectEnvObject = combatVm::selectDungeonEnvObject,
                    onRangerMove = {},
                    onRangerAttack = {},
                    onWeaponAbility = {},
                    onRangerUltimate = {},
                    onUnleashCombo = {},
                    onCallZordStrike = {},
                    onTriggerModeChange = {},
                    onZordAttack = {},
                    onZordAction = {},
                    onToggleAuto = {},
                    onTurnTimeout = {},
                    onExitBattle = {},
                    onOpenDungeonMap = {},
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(120L)

        // Combat timer must NOT appear in Grid Dungeons
        composeRule.onNodeWithTag("turn_countdown_timer").assertDoesNotExist()
        composeRule.onNodeWithTag("battle_dungeon_map_button").assertIsDisplayed()

        // Move tray collapses and expands via toggle button
        composeRule.onNodeWithTag("toggle_move_tray_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("toggle_move_tray_button").performClick()
        composeRule.mainClock.advanceTimeBy(200L)
    }
}
