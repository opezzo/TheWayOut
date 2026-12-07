package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.combat.BattleMode
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.DungeonBoundItemCatalog
import com.example.model.DungeonBoundItemType
import com.example.model.GameCatalog
import com.example.model.GridDungeonChallengeCatalog
import com.example.model.GridDungeonId
import com.example.model.GridDungeonProgressionEngine
import com.example.model.GridDungeonRegistry
import com.example.model.GridDungeonRewardBundle
import com.example.model.GridDungeonShopCatalog
import com.example.model.GridRoomCategory
import com.example.model.GridRoomState
import com.example.model.GridSecretClueCatalog
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.model.OpponentTier
import com.example.model.OwnedRanger
import com.example.model.PlayerProfile
import com.example.ui.screens.GridDungeonExplorationScreen
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.CombatViewModel
import com.example.viewmodel.GameDashboardData
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class Phase2MachineMoonBaseTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val testDispatcher = UnconfinedTestDispatcher()
    private val currentWeek = GridDungeonShopCatalog.currentIsoWeekKey()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildDashboardData(
        profileTransform: (PlayerProfile) -> PlayerProfile = { it },
    ): Pair<OfflineGameRepository, GameDashboardData> = runBlocking {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        val base = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
            .copy(
                gridDungeonWeekKey = currentWeek,
                gridDungeonCredits = 300L,
            )
        val profile = profileTransform(base)
        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        repo to GameDashboardData(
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
    fun p2_1_catalogIntegrity_andBossTriggers_andSecretClueCoverage() {
        val audit = GridDungeonProgressionEngine.auditMachineMoonBaseCatalog()
        assertTrue("Catalog audit failed: ${audit.issues}", audit.isIntegrityValid)
        // Updated for Prompt 1 redesign: 93 rooms across 6 distinct floor architectures (base 74 + 19 optional branch rooms)
        assertEquals(93, audit.totalRooms)
        assertEquals(93, audit.uniqueRoomIds)
        assertEquals(listOf(18, 17, 15, 15, 15, 13), audit.floorRoomCounts)
        assertEquals(6, audit.bossRooms)
        assertEquals(13, audit.secretCategoryRooms)
        assertEquals(13, audit.concealedRooms)
        assertEquals(0, audit.emptyTreasureRooms)
        assertEquals(19, audit.optionalBranchRoomCount)
        assertEquals(6, audit.miniBossRoomCount)
        assertEquals(21, audit.checkpointCount)
        assertEquals(21, audit.uniqueCheckpointVisualIds)
        assertEquals(14, audit.crossFloorConnectionCount)
        assertEquals(6, audit.distinctFloorLayoutCount)

        // All 13 concealed rooms must have a valid clue mapping from an adjacent non-concealed room on same floor
        val allRooms = MachineMoonBaseFloorCatalog.floors.flatMap { it.rooms.values }
        val concealedIds = allRooms.filter { it.isConcealed }.map { it.id }.toSet()
        assertEquals(13, concealedIds.size)
        assertEquals(concealedIds, GridSecretClueCatalog.allClues.map { it.secretRoomId }.toSet())
        GridSecretClueCatalog.allClues.forEach { clue ->
            val floor = MachineMoonBaseFloorCatalog.getFloor(clue.floorIndex)
            val source = floor.rooms.values.find { it.id == clue.sourceRoomId }
            val secret = floor.rooms.values.find { it.id == clue.secretRoomId }
            assertNotNull("Missing source ${clue.sourceRoomId}", source)
            assertNotNull("Missing secret ${clue.secretRoomId}", secret)
            assertFalse("Clue source cannot itself be concealed: ${clue.sourceRoomId}", source!!.isConcealed)
            assertTrue("Target must be concealed: ${clue.secretRoomId}", secret!!.isConcealed)
        }

        // Permanent credentials types
        assertEquals(DungeonBoundItemType.PERMANENT, DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD.type)
        assertEquals(DungeonBoundItemType.PERMANENT, DungeonBoundItemCatalog.MONDO_VAULT_DECREE.type)

        // M5_B2 puzzle still pays exact 40 credits + awards IMPERIAL_FREQUENCY_KEY; all 6 boss rooms have 2-step override + preferredTool
        val m5b2 = MachineMoonBaseFloorCatalog.floor5.roomAt("B2")!!
        assertEquals(40L, m5b2.puzzle?.rewardCredits)
        assertEquals(DungeonBoundItemCatalog.IMPERIAL_FREQUENCY_KEY, m5b2.puzzle?.rewardTemporaryItem)

        listOf("M1_C3", "M2_D2", "M3_D2", "M4_D2", "M5_D2", "M6_B2").forEach { roomId ->
            val room = allRooms.first { it.id == roomId }
            val trig = room.bossTriggerCondition
            assertNotNull("Expected bossTriggerCondition on $roomId", trig)
            assertEquals("Expected 2-step Backup Override on $roomId", 2, trig!!.sequenceSteps.size)
            assertFalse("Expected preferredToolItemId on $roomId", trig.preferredToolItemId.isNullOrBlank())
        }
        val m6b2Trig = MachineMoonBaseFloorCatalog.floor6.roomAt("B2")!!.bossTriggerCondition!!
        assertEquals(DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD.id, m6b2Trig.preferredToolItemId)

        val m6c1 = MachineMoonBaseFloorCatalog.floor6.roomAt("C1")!!
        assertEquals(DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD.id, m6c1.lock?.keyItemId)
        assertFalse(m6c1.lock!!.requiresWeeklyItem)
    }

    @Test
    fun p2_2_sectorFastTravel_andWeeklyReset_andOfflineRestartPersistence() = runTest(testDispatcher) {
        val storage = InMemoryOfflineStorage()
        val repo1 = OfflineGameRepository(storage)
        repo1.ensurePlayerInitialized().getOrThrow()
        var p = repo1.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Fresh profile reaches only Sector 1
        assertEquals(setOf(1), GridDungeonProgressionEngine.reachedFastTravelFloors(p, currentWeek))
        assertTrue(GridDungeonProgressionEngine.canFastTravelToFloor(p, 1, weekKey = currentWeek) is GridDungeonProgressionEngine.FloorTransitionDecision.Allowed)
        for (f in 2..6) {
            val dec = GridDungeonProgressionEngine.canFastTravelToFloor(p, f, weekKey = currentWeek)
            assertTrue("Expected floor $f fast-travel blocked initially", dec is GridDungeonProgressionEngine.FloorTransitionDecision.Blocked)
        }

        // Cannot ascend Floor 1 -> 2 before Klank & Orbus defeated
        assertTrue(repo1.ascendGridDungeonFloor(p, 1, 2, currentWeek).isFailure)

        // Clear Klank & Orbus + ascend 1 -> 2
        repo1.recordGridDungeonBossClear(
            profile = p,
            bossId = "boss_machine_klank_orbus",
            isFirstWeeklyClear = true,
            rewards = GridDungeonRewardBundle(
                sourceTitle = "Klank",
                gridDungeonCreditsEarned = 40L,
                powerCoinsEarned = 200L,
                zordCrystalsEarned = emptyMap(),
            ),
        ).getOrThrow()
        p = repo1.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(repo1.ascendGridDungeonFloor(p, 1, 2, currentWeek).isSuccess)
        p = repo1.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Solve F1 puzzle & discover a secret before "app restart"
        repo1.saveGridDungeonExploration(
            profile = p,
            exploredRoomIds = listOf("M1_A1", "M2_A1"),
            solvedPuzzleIds = listOf("puz_f1_valves"),
        ).getOrThrow()
        p = repo1.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        repo1.discoverGridDungeonSecret(p, "M1_B3", currentWeek).getOrThrow()

        // Simulate app restart via fresh OfflineGameRepository backed by same storage
        val repoRestarted = OfflineGameRepository(storage)
        repoRestarted.ensurePlayerInitialized().getOrThrow()
        val pRestarted = repoRestarted.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(setOf(1, 2), GridDungeonProgressionEngine.reachedFastTravelFloors(pRestarted, currentWeek))
        assertTrue("puz_f1_valves" in pRestarted.gridDungeonSolvedPuzzles)
        assertTrue("M1_B3" in pRestarted.gridDungeonDiscoveredSecrets)
        assertTrue(
            GridDungeonProgressionEngine.canFastTravelToFloor(pRestarted, 2, weekKey = currentWeek)
                is GridDungeonProgressionEngine.FloorTransitionDecision.Allowed,
        )
        assertTrue(
            GridDungeonProgressionEngine.canFastTravelToFloor(pRestarted, 3, weekKey = currentWeek)
                is GridDungeonProgressionEngine.FloorTransitionDecision.Blocked,
        )

        // ISO weekly rollover wipes Sector 2..6 fast-travel checkpoints and all 5 puzzles, but keeps permanent items & secrets
        val nextWeek = "2099-W05"
        val afterRollover = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(
            pRestarted.copy(
                gridDungeonSolvedPuzzles = listOf("puz_f1_valves", "puz_f2_power", "puz_f3_targeting", "puz_f4_voltage", "puz_f5_optic"),
                gridDungeonPermanentItems = listOf(DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD.id),
            ),
            weekKey = nextWeek,
        )
        assertEquals(setOf(1), GridDungeonProgressionEngine.reachedFastTravelFloors(afterRollover, nextWeek))
        assertTrue("All 5 puzzles must reset weekly", afterRollover.gridDungeonSolvedPuzzles.isEmpty())
        assertTrue(DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD.id in afterRollover.gridDungeonPermanentItems)
        assertTrue("M1_B3" in afterRollover.gridDungeonDiscoveredSecrets)

        // UI Verification: unreached Sector 2 chip keeps player on Sector 1 & shows notice
        val (_, freshData) = buildDashboardData()
        val dungeon = GridDungeonRegistry.dungeonById(GridDungeonId.MACHINE_MOON_BASE)
        var lastFloor = 1
        composeRule.setContent {
            RangerSagaTheme {
                GridDungeonExplorationScreen(
                    dungeon = dungeon,
                    data = freshData,
                    initialFloorIndex = 1,
                    initialCoordId = "A1",
                    onUpdateLocation = { f, _ -> lastFloor = f },
                    onLaunchRoomBattle = { _, _, _, _ -> },
                    onOpenChest = {},
                    onPurchaseOffer = {},
                    onSaveExploration = { _, _, _, _, _, _, _ -> },
                    onEquipWeapon = { _, _ -> },
                    onSelectPassive = { _, _, _ -> },
                    onExitDungeon = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("floor_selector_2").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dungeon_navigation_notice").assertIsDisplayed()
        assertEquals(1, lastFloor)
    }

    @Test
    fun p2_3_floorTransitions_andM5D3KeycardGate_andExitLiftUI() {
        // Without Queen Machina clear or without Keycard, M5 -> M6 is blocked
        val baseProfile = PlayerProfile(id = "u1", userId = "u1", gridDungeonWeekKey = currentWeek)
        assertTrue(
            GridDungeonProgressionEngine.validateFloorTransition(baseProfile, 1, 2, weekKey = currentWeek)
                is GridDungeonProgressionEngine.FloorTransitionDecision.Blocked,
        )

        val machinaKilledNoKeycard = baseProfile.copy(
            gridDungeonWeeklyClearedRooms = mapOf(
                "room:M5_D2" to currentWeek,
                "boss:boss_machine_machina" to currentWeek,
            ),
        )
        val missingKeycard = GridDungeonProgressionEngine.validateFloorTransition(machinaKilledNoKeycard, 5, 6, weekKey = currentWeek)
        assertTrue(missingKeycard is GridDungeonProgressionEngine.FloorTransitionDecision.Blocked)
        assertTrue((missingKeycard as GridDungeonProgressionEngine.FloorTransitionDecision.Blocked).title.contains("KEYCARD"))

        val withKeycard = machinaKilledNoKeycard.copy(
            gridDungeonPermanentItems = listOf(DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD.id),
        )
        val allowed = GridDungeonProgressionEngine.computeFloorTransitionMutation(withKeycard, 5, 6, weekKey = currentWeek)
        assertTrue(allowed.isSuccess)
        val afterAscend = allowed.getOrThrow()
        assertEquals(currentWeek, afterAscend.gridDungeonWeeklyClearedRooms["cp_floor:6"])
        assertEquals("6:A1", afterAscend.gridDungeonWeeklyClearedRooms["_checkpoint"])
        assertTrue(6 in GridDungeonProgressionEngine.reachedFastTravelFloors(afterAscend, currentWeek))

        // Stale checkpoint reconciliation: Klank cleared on Floor 1 enables Floor 1 exit lift (D3) button in UI
        val (_, f1ClearedData) = buildDashboardData {
            it.copy(
                gridDungeonExploredRooms = listOf("M1_C3", "M1_D3"),
                gridDungeonWeeklyClearedRooms = mapOf("room:M1_C3" to currentWeek),
            )
        }
        val dungeon = GridDungeonRegistry.dungeonById(GridDungeonId.MACHINE_MOON_BASE)
        var ascendedFloor = -1
        composeRule.setContent {
            RangerSagaTheme {
                GridDungeonExplorationScreen(
                    dungeon = dungeon,
                    data = f1ClearedData,
                    initialFloorIndex = 1,
                    initialCoordId = "D3",
                    onAscendGridFloor = { _, toFloor, cb ->
                        ascendedFloor = toFloor
                        cb(true)
                    },
                    onLaunchRoomBattle = { _, _, _, _ -> },
                    onOpenChest = {},
                    onPurchaseOffer = {},
                    onSaveExploration = { _, _, _, _, _, _, _ -> },
                    onEquipWeapon = { _, _ -> },
                    onSelectPassive = { _, _, _ -> },
                    onExitDungeon = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_ascend_sector").performScrollTo().assertIsDisplayed().assertIsEnabled().performClick()
        composeRule.waitForIdle()
        assertEquals(2, ascendedFloor)
    }

    @Test
    fun p2_4_repeatClearPuzzles_M5C2StrictGate_andBackupOverrideBossDoorsUI() {
        val base = PlayerProfile(
            id = "u1",
            userId = "u1",
            gridDungeonWeekKey = currentWeek,
            gridDungeonPermanentItems = listOf(
                DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD.id,
                DungeonBoundItemCatalog.MONDO_VAULT_DECREE.id,
            ),
            gridDungeonDiscoveredSecrets = GridDungeonProgressionEngine.allConcealedSecretRoomIds().toList(),
        )
        val m5c2 = MachineMoonBaseFloorCatalog.floor5.roomAt("C2")!!

        // M5_C2 strictly requires puz_f5_optic solved this week (permanent Keycard/Decree or secrets cannot bypass it)
        val blockedM5C2 = GridDungeonProgressionEngine.validateRoomEntry(base, MachineMoonBaseFloorCatalog.floor5, m5c2, weekKey = currentWeek)
        assertTrue(blockedM5C2 is GridDungeonProgressionEngine.RoomEntryDecision.Blocked)

        val solvedOptic = base.copy(gridDungeonSolvedPuzzles = listOf(GridDungeonProgressionEngine.FLOOR_5_OPTIC_PUZZLE_ID))
        val allowedM5C2 = GridDungeonProgressionEngine.validateRoomEntry(solvedOptic, MachineMoonBaseFloorCatalog.floor5, m5c2, weekKey = currentWeek)
        assertTrue(allowedM5C2 is GridDungeonProgressionEngine.RoomEntryDecision.Allowed)

        // Next week, M5_C2 is strictly locked again because puz_f5_optic resets weekly
        val nextWeekM5C2 = GridDungeonProgressionEngine.validateRoomEntry(solvedOptic, MachineMoonBaseFloorCatalog.floor5, m5c2, weekKey = "2099-W09")
        assertTrue(nextWeekM5C2 is GridDungeonProgressionEngine.RoomEntryDecision.Blocked)

        // Compose UI: M5_D2 Backup Override (2 steps -> btn_trigger_boss_condition -> btn_engage_combat) without IMPERIAL_FREQUENCY_KEY
        val (_, f5Data) = buildDashboardData {
            it.copy(
                gridDungeonExploredRooms = listOf("M5_A1", "M5_B2", "M5_C2", "M5_D2"),
                gridDungeonSolvedPuzzles = listOf(GridDungeonProgressionEngine.FLOOR_5_OPTIC_PUZZLE_ID),
                gridDungeonWeeklyClearedRooms = mapOf("cp_floor:5" to currentWeek, "_checkpoint" to "5:A1"),
            )
        }
        val dungeon = GridDungeonRegistry.dungeonById(GridDungeonId.MACHINE_MOON_BASE)
        composeRule.setContent {
            RangerSagaTheme {
                GridDungeonExplorationScreen(
                    dungeon = dungeon,
                    data = f5Data,
                    initialFloorIndex = 5,
                    initialCoordId = "D2",
                    onLaunchRoomBattle = { _, _, _, _ -> },
                    onOpenChest = {},
                    onPurchaseOffer = {},
                    onSaveExploration = { _, _, _, _, _, _, _ -> },
                    onEquipWeapon = { _, _ -> },
                    onSelectPassive = { _, _, _ -> },
                    onExitDungeon = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_engage_combat").assertDoesNotExist()
        composeRule.onNodeWithTag("btn_trigger_boss_condition").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithTag("btn_trigger_step_M5_D2_0").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_trigger_step_M5_D2_1").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_trigger_boss_condition").performScrollTo().assertIsEnabled().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_engage_combat").performScrollTo().assertIsEnabled()
    }

    @Test
    fun p2_5_activeCombatLock_blocksNavigationPuzzlesCachesCrateAndRestoresOnRetreat() = runTest(testDispatcher) {
        val (repo, data) = buildDashboardData {
            it.copy(
                gridDungeonCredits = 500L,
                gridDungeonExploredRooms = listOf("M1_A1", "M1_B1", "M1_C1"),
                gridDungeonWeeklyClearedRooms = mapOf("cp_floor:2" to currentWeek),
            )
        }
        val vm = GameViewModel(repo, OfflineGameRepository.OFFLINE_USER_ID)
        // Wait for dashboardState Success
        vm.dashboardState.first { it is UiState.Success }

        val combatVm = CombatViewModel()
        val f1Room = MachineMoonBaseFloorCatalog.floor1.roomAt("B1")!!
        combatVm.startGridDungeonBattle(
            dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
            floorNumber = 1,
            roomId = f1Room.id,
            bossId = null,
            mission = f1Room.mission!!,
            isFirstWeeklyClear = true,
            profile = data.profile,
            ownedRangers = data.rangers,
            ownedZords = data.zords,
        )
        assertTrue(GridDungeonProgressionEngine.isGridDungeonCombatActive(combatVm.battleState.value))

        // Non-Grid-Dungeon battle does NOT activate Grid Dungeon lock
        val otherCombatVm = CombatViewModel()
        val sampleMission = GameCatalog.missions.first()
        otherCombatVm.startMissionBattle(
            mission = sampleMission,
            profile = data.profile,
            ownedRangers = data.rangers,
            ownedZords = data.zords,
        )
        assertFalse(GridDungeonProgressionEngine.isGridDungeonCombatActive(otherCombatVm.battleState.value))

        // ViewModel combat-lock blocks chest, cache claim, secret discovery, scanner ping, and floor ascend
        vm.setGridDungeonCombatActive(true)
        var chestResult: GridDungeonRewardBundle? = GridDungeonRewardBundle(
            sourceTitle = "sentinel",
            gridDungeonCreditsEarned = 0L,
            powerCoinsEarned = 0L,
            zordCrystalsEarned = emptyMap(),
        )
        vm.openGridDungeonChest(onComplete = { chestResult = it })
        assertNull("openGridDungeonChest must fail during active combat", chestResult)

        var cacheResult: String? = "sentinel"
        vm.claimGridDungeonRoomReward(
            roomId = "M1_B1",
            credits = 20L,
            powerCoins = 120L,
            morphinCrystals = 0,
            onComplete = { cacheResult = it },
        )
        assertNull("claimGridDungeonRoomReward must fail during active combat", cacheResult)

        var scanResult: String? = "sentinel"
        vm.triggerGridScannerPing(1, onComplete = { scanResult = it })
        assertNull(scanResult)

        var ascendResult = true
        vm.ascendGridDungeonFloor(1, 2, onComplete = { ascendResult = it })
        assertFalse(ascendResult)

        // Retreat via exitBattle() emits NO completionEvent and clears lock
        combatVm.exitBattle()
        assertNull(combatVm.battleState.value)
        assertNull(combatVm.completionEvent.value)
        assertFalse(GridDungeonProgressionEngine.isGridDungeonCombatActive(combatVm.battleState.value))

        // Compose UI Verification with isGridDungeonCombatActive = true, then restored on combat exit/return to exploration
        val dungeon = GridDungeonRegistry.dungeonById(GridDungeonId.MACHINE_MOON_BASE)
        var currentFloor = 1
        var currentCoord = "A1"
        var chestOpened = false
        var combatActiveState by mutableStateOf(true)
        composeRule.setContent {
            RangerSagaTheme {
                GridDungeonExplorationScreen(
                    dungeon = dungeon,
                    data = data,
                    initialFloorIndex = 1,
                    initialCoordId = "A1",
                    isGridDungeonCombatActive = combatActiveState,
                    onUpdateLocation = { f, c ->
                        currentFloor = f
                        currentCoord = c
                    },
                    onLaunchRoomBattle = { _, _, _, _ -> },
                    onOpenChest = { cb ->
                        chestOpened = true
                        cb(null)
                    },
                    onPurchaseOffer = {},
                    onSaveExploration = { _, _, _, _, _, _, _ -> },
                    onEquipWeapon = { _, _ -> },
                    onSelectPassive = { _, _, _ -> },
                    onExitDungeon = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("combat_lock_notice_banner").assertIsDisplayed()

        // Approved Prompt 1 behavior: directional room navigation and environmental exploration interactions are hidden during active combat
        composeRule.onNodeWithTag("room_directional_controls_row").assertDoesNotExist()
        composeRule.onNodeWithTag("dir_left").assertDoesNotExist()
        composeRule.onNodeWithTag("dir_up").assertDoesNotExist()
        composeRule.onNodeWithTag("dir_down").assertDoesNotExist()
        composeRule.onNodeWithTag("dir_right").assertDoesNotExist()
        composeRule.onNodeWithTag("checkpoint_station_card_M1_A1").assertDoesNotExist()
        composeRule.onNodeWithTag("room_exits_environmental_strip").assertDoesNotExist()
        assertEquals("A1", currentCoord)

        // Existing combat restrictions remain enforced for sector switching, scanner, map travel, and Grid Shop crate
        composeRule.onNodeWithTag("floor_selector_2").performClick()
        composeRule.waitForIdle()
        assertEquals(1, currentFloor)

        composeRule.onNodeWithTag("btn_grid_scanner_ping").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dungeon_navigation_notice").assertIsDisplayed()

        // Map click blocked
        composeRule.onNodeWithTag("btn_toggle_map_room").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("grid_cell_B1").performClick()
        composeRule.waitForIdle()
        assertEquals("A1", currentCoord)

        // Grid Shop crate blocked during active combat
        composeRule.onNodeWithTag("btn_explore_grid_shop").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("crate_combat_locked_notice").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_open_dungeon_chest").assertIsNotEnabled()
        assertFalse(chestOpened)

        // Return to exploration after combat exit/victory flow -> directional nav & environmental interactions reappear
        composeRule.onNodeWithTag("btn_close_grid_shop_modal").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_toggle_map_room").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            combatActiveState = false
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("combat_lock_notice_banner").assertDoesNotExist()
        composeRule.onNodeWithTag("room_directional_controls_row").assertIsDisplayed()
        composeRule.onNodeWithTag("checkpoint_station_card_M1_A1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("dir_right").assertIsEnabled().performClick()
        composeRule.waitForIdle()
        assertEquals("B1", currentCoord)
    }

    @Test
    fun p2_6_concealedSecretRooms_andGridScannerPing_andCheckpointRecharge() = runTest(testDispatcher) {
        val storage = InMemoryOfflineStorage()
        val repo = OfflineGameRepository(storage)
        repo.ensurePlayerInitialized().getOrThrow()
        var p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Concealed secrets start hidden (INACCESSIBLE) & cannot be entered directly
        val m1b3 = MachineMoonBaseFloorCatalog.floor1.roomAt("B3")!!
        assertTrue(m1b3.isConcealed)
        assertTrue(
            GridDungeonProgressionEngine.validateRoomEntry(p, MachineMoonBaseFloorCatalog.floor1, m1b3, weekKey = currentWeek)
                is GridDungeonProgressionEngine.RoomEntryDecision.Blocked,
        )

        // Clue investigation reveals ONLY the targeted secret, does NOT explore or clear or grant rewards
        val creditsBefore = p.gridDungeonCredits
        val clueMsg = repo.discoverGridDungeonSecret(p, "M1_B3", currentWeek).getOrThrow()
        assertTrue(clueMsg.isNotBlank())
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue("M1_B3" in p.gridDungeonDiscoveredSecrets)
        assertFalse("M1_B3" in p.gridDungeonExploredRooms)
        assertNull(p.gridDungeonWeeklyClearedRooms["room:M1_B3"])
        assertNull(p.gridDungeonWeeklyClearedRooms["claimed:M1_B3"])
        assertEquals(creditsBefore, p.gridDungeonCredits)

        // Scanner has 1 charge on reached Floor 1, reveals remaining Floor 1 concealed rooms only (M1_C4, M1_E3)
        assertEquals(1, GridDungeonProgressionEngine.scannerChargesRemainingForFloor(p, 1, currentWeek))
        val pingMsg = repo.triggerGridScannerPing(p, 1, currentWeek).getOrThrow()
        assertTrue(pingMsg.contains("C4") && pingMsg.contains("E3"))
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(0, GridDungeonProgressionEngine.scannerChargesRemainingForFloor(p, 1, currentWeek))
        assertTrue("M1_C4" in p.gridDungeonDiscoveredSecrets)
        assertTrue("M1_E3" in p.gridDungeonDiscoveredSecrets)
        assertFalse("M2_A2" in p.gridDungeonDiscoveredSecrets) // Current floor only!
        assertFalse("M1_C4" in p.gridDungeonExploredRooms) // Discovery does not auto-explore!

        // Second scanner ping without recharge fails
        assertTrue(repo.triggerGridScannerPing(p, 1, currentWeek).isFailure)

        // Recharge fails at non-checkpoint room M1_B2, succeeds once at checkpoint M1_A1, fails a 2nd time (prevents farming)
        assertTrue(repo.rechargeGridScannerAtCheckpoint(p, 1, "M1_B2", currentWeek).isFailure)
        assertTrue(repo.rechargeGridScannerAtCheckpoint(p, 1, "M1_A1", currentWeek).isSuccess)
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(1, GridDungeonProgressionEngine.scannerChargesRemainingForFloor(p, 1, currentWeek))

        // After using recharge once, cannot recharge again on same floor same week
        assertTrue(repo.rechargeGridScannerAtCheckpoint(p, 1, "M1_A1", currentWeek).isFailure)

        // Scanner ping cannot bypass locks: even if M6_C1 is discovered, entry still requires Imperial Royal Keycard
        val f6Profile = p.copy(
            gridDungeonWeeklyClearedRooms = mapOf("cp_floor:6" to currentWeek),
            gridDungeonDiscoveredSecrets = p.gridDungeonDiscoveredSecrets + "M6_C1",
        )
        val m6c1 = MachineMoonBaseFloorCatalog.floor6.roomAt("C1")!!
        val vaultEntry = GridDungeonProgressionEngine.validateRoomEntry(f6Profile, MachineMoonBaseFloorCatalog.floor6, m6c1, weekKey = currentWeek)
        assertTrue(vaultEntry is GridDungeonProgressionEngine.RoomEntryDecision.Blocked)

        // Compose UI: M1_B2 hides M1_B3 dir_down until clue investigated, then Scanner Ping + M1_A1 Checkpoint Recharge work cleanly
        val (_, freshUiData) = buildDashboardData {
            it.copy(gridDungeonExploredRooms = listOf("M1_A1", "M1_A2", "M1_B2"))
        }
        val dungeon = GridDungeonRegistry.dungeonById(GridDungeonId.MACHINE_MOON_BASE)
        var discoveredViaUi: String? = null
        var pingedFloor = -1
        var rechargedRoom: String? = null
        composeRule.setContent {
            RangerSagaTheme {
                GridDungeonExplorationScreen(
                    dungeon = dungeon,
                    data = freshUiData,
                    initialFloorIndex = 1,
                    initialCoordId = "B2",
                    onDiscoverSecretRoom = { secretId, cb ->
                        discoveredViaUi = secretId
                        cb("Found $secretId")
                    },
                    onTriggerScannerPing = { fIdx, cb ->
                        pingedFloor = fIdx
                        cb("Scanned floor $fIdx")
                    },
                    onRechargeScanner = { _, roomId, cb ->
                        rechargedRoom = roomId
                        cb("Recharged at $roomId")
                    },
                    onLaunchRoomBattle = { _, _, _, _ -> },
                    onOpenChest = {},
                    onPurchaseOffer = {},
                    onSaveExploration = { _, _, _, _, _, _, _ -> },
                    onEquipWeapon = { _, _ -> },
                    onSelectPassive = { _, _, _ -> },
                    onExitDungeon = {},
                )
            }
        }
        composeRule.waitForIdle()
        // Before clue discovery: dir_down (toward concealed M1_B3) is disabled
        composeRule.onNodeWithTag("dir_down").assertIsNotEnabled()
        composeRule.onNodeWithTag("btn_investigate_clue_M1_B3").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals("M1_B3", discoveredViaUi)
        composeRule.onNodeWithTag("dir_down").assertIsEnabled()

        // Scanner ping consumes 1/1 -> 0/1 and reveals remaining F1 secrets
        composeRule.onNodeWithText("SCAN 1/1").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_grid_scanner_ping").performClick()
        composeRule.waitForIdle()
        assertEquals(1, pingedFloor)
        composeRule.onNodeWithText("SCAN 0/1").assertIsDisplayed()

        // Navigate B2 -> A2 -> A1 (checkpoint) -> recharge scanner back to 1/1
        composeRule.onNodeWithTag("dir_left").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dir_up").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_recharge_scanner").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals("M1_A1", rechargedRoom)
        composeRule.onNodeWithText("SCAN 1/1").assertIsDisplayed()
    }

    @Test
    fun p2_7_imperialKeycard_andMondoDecree_atomicBossGrants_strictEastWingIsolation_andLegacyMigration() = runTest(testDispatcher) {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        var p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Non-boss / exploration / room cache attempts MUST NOT grant Keycard or Decree
        val exploitedExplore = GridDungeonProgressionEngine.computeExplorationMutation(
            profile = p,
            exploredRoomIds = listOf("M5_D2"),
            solvedPuzzleIds = emptyList(),
            weeklyClearedRoomIds = emptyList(),
            unlockedWeeklyItemIds = listOf(
                DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD.id,
                DungeonBoundItemCatalog.MONDO_VAULT_DECREE.id,
            ),
            triggeredBossRoomIds = emptyList(),
            checkpointFloorCoord = null,
            clearCheckpoint = false,
            weekKey = currentWeek,
        )
        assertFalse(GridDungeonProgressionEngine.hasImperialRoyalKeycard(exploitedExplore))
        assertFalse(GridDungeonProgressionEngine.hasMondoVaultDecree(exploitedExplore))

        // Queen Machina victory grants Keycard ONLY (not Decree), deduplicated on repeat kill
        repo.recordGridDungeonBossClear(
            profile = p,
            bossId = "boss_machine_machina",
            isFirstWeeklyClear = true,
            rewards = GridDungeonRewardBundle(
                sourceTitle = "Machina",
                gridDungeonCreditsEarned = 120L,
                powerCoinsEarned = 500L,
                zordCrystalsEarned = emptyMap(),
            ),
        ).getOrThrow()
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(GridDungeonProgressionEngine.hasImperialRoyalKeycard(p))
        assertFalse(GridDungeonProgressionEngine.hasMondoVaultDecree(p))

        repo.recordGridDungeonBossClear(
            profile = p,
            bossId = "boss_machine_machina",
            isFirstWeeklyClear = false,
            rewards = GridDungeonRewardBundle(
                sourceTitle = "Machina 2",
                gridDungeonCreditsEarned = 50L,
                powerCoinsEarned = 100L,
                zordCrystalsEarned = emptyMap(),
            ),
        ).getOrThrow()
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(1, p.gridDungeonPermanentItems.count { it == DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD.id })

        // Keycard unlocks M6_C1 (if discovered) but MUST NOT unlock M6_C2 or East Citadel Wing
        val withSecretsAndF6 = p.copy(
            gridDungeonDiscoveredSecrets = listOf("M6_C1", "M6_D3"),
            gridDungeonWeeklyClearedRooms = p.gridDungeonWeeklyClearedRooms + ("cp_floor:6" to currentWeek),
        )
        val m6c1 = MachineMoonBaseFloorCatalog.floor6.roomAt("C1")!!
        assertTrue(
            GridDungeonProgressionEngine.validateRoomEntry(withSecretsAndF6, MachineMoonBaseFloorCatalog.floor6, m6c1, weekKey = currentWeek)
                is GridDungeonProgressionEngine.RoomEntryDecision.Allowed,
        )
        GridDungeonProgressionEngine.EAST_CITADEL_AND_ALTAR_ROOM_IDS.forEach { eastId ->
            val room = MachineMoonBaseFloorCatalog.floor6.rooms.values.first { it.id == eastId }
            val dec = GridDungeonProgressionEngine.validateRoomEntry(withSecretsAndF6, MachineMoonBaseFloorCatalog.floor6, room, weekKey = currentWeek)
            assertTrue("Expected $eastId locked without Mondo Decree + clear", dec is GridDungeonProgressionEngine.RoomEntryDecision.Blocked)
        }

        // Defeat King Mondo -> atomically grants Decree -> unlocks M6_C2 & East Citadel Wing
        repo.recordGridDungeonBossClear(
            profile = withSecretsAndF6,
            bossId = "boss_machine_king_mondo",
            isFirstWeeklyClear = true,
            rewards = GridDungeonRewardBundle(
                sourceTitle = "King Mondo",
                gridDungeonCreditsEarned = 200L,
                powerCoinsEarned = 800L,
                zordCrystalsEarned = emptyMap(),
            ),
        ).getOrThrow()
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(GridDungeonProgressionEngine.hasImperialRoyalKeycard(p))
        assertTrue(GridDungeonProgressionEngine.hasMondoVaultDecree(p))
        val pPostMondoWithSecrets = p.copy(gridDungeonDiscoveredSecrets = listOf("M6_C1", "M6_D3"))
        GridDungeonProgressionEngine.EAST_CITADEL_AND_ALTAR_ROOM_IDS.forEach { eastId ->
            val room = MachineMoonBaseFloorCatalog.floor6.rooms.values.first { it.id == eastId }
            val dec = GridDungeonProgressionEngine.validateRoomEntry(pPostMondoWithSecrets, MachineMoonBaseFloorCatalog.floor6, room, weekKey = currentWeek)
            assertTrue("Expected $eastId unlocked after King Mondo clear", dec is GridDungeonProgressionEngine.RoomEntryDecision.Allowed)
        }

        // Legacy weekly items promotion across weekly rollover
        val legacyProfile = PlayerProfile(
            id = "legacy",
            userId = "legacy",
            gridDungeonWeekKey = "2026-W01",
            gridDungeonWeeklyItems = listOf(
                DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD.id,
                DungeonBoundItemCatalog.MONDO_VAULT_DECREE.id,
            ),
        )
        val rolled = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(legacyProfile, weekKey = "2099-W10")
        assertTrue(DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD.id in rolled.gridDungeonPermanentItems)
        assertTrue(DungeonBoundItemCatalog.MONDO_VAULT_DECREE.id in rolled.gridDungeonPermanentItems)
        assertTrue(rolled.gridDungeonWeeklyItems.isEmpty())

        // UI Verification on Sector 6: M6_B2 -> EAST (C2) blocked with Mondo Decree dialog when only Keycard is held
        val (_, f6KeycardOnly) = buildDashboardData {
            it.copy(
                gridDungeonExploredRooms = listOf("M6_A1", "M6_B1", "M6_B2", "M6_C2"),
                gridDungeonPermanentItems = listOf(DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD.id),
                gridDungeonWeeklyClearedRooms = mapOf("cp_floor:6" to currentWeek, "_checkpoint" to "6:A1"),
            )
        }
        val dungeon = GridDungeonRegistry.dungeonById(GridDungeonId.MACHINE_MOON_BASE)
        composeRule.setContent {
            RangerSagaTheme {
                GridDungeonExplorationScreen(
                    dungeon = dungeon,
                    data = f6KeycardOnly,
                    initialFloorIndex = 6,
                    initialCoordId = "B2",
                    onLaunchRoomBattle = { _, _, _, _ -> },
                    onOpenChest = {},
                    onPurchaseOffer = {},
                    onSaveExploration = { _, _, _, _, _, _, _ -> },
                    onEquipWeapon = { _, _ -> },
                    onSelectPassive = { _, _, _ -> },
                    onExitDungeon = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dir_right").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("CORRIDOR LOCKED").assertIsDisplayed()
        composeRule.onNodeWithText("Required Key: Damocles Seal of Authority").assertIsDisplayed()
    }
}
