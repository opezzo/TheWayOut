package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.DungeonBoundItemCatalog
import com.example.model.DungeonBoundItemType
import com.example.model.DungeonEnvObjectKind
import com.example.model.GridDungeonId
import com.example.model.GridDungeonProgressionEngine
import com.example.model.GridDungeonPuzzleEngine
import com.example.model.GridDungeonRegistry
import com.example.model.GridDungeonShopCatalog
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.model.PlayerProfile
import com.example.model.StatusEffectType
import com.example.ui.screens.GridDungeonExplorationScreen
import com.example.ui.screens.InteractivePuzzleDialog
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.CombatViewModel
import com.example.viewmodel.GameDashboardData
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
class Phase3MachineMoonBaseTest {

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
                gridDungeonCredits = 200L,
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
    fun p3_1_allFiveInteractivePuzzleEngines_normalChallengeOptionalAndSolutionCodeValidation() {
        val m1c1 = MachineMoonBaseFloorCatalog.floor1.roomAt("C1")!!.puzzle!!
        val m2b2 = MachineMoonBaseFloorCatalog.floor2.roomAt("B2")!!.puzzle!!
        val m3b2 = MachineMoonBaseFloorCatalog.floor3.roomAt("B2")!!.puzzle!!
        val m4b2 = MachineMoonBaseFloorCatalog.floor4.roomAt("B2")!!.puzzle!!
        val m5b2 = MachineMoonBaseFloorCatalog.floor5.roomAt("B2")!!.puzzle!!

        // 1. Floor 1 Steam Valves (M1_C1)
        assertEquals("VALVES:OPEN,CLOSED,OPEN@60", m1c1.solutionCode)
        val f1Init = GridDungeonPuzzleEngine.initialSteamValvesState(isChallengeMode = false)
        assertFalse(GridDungeonPuzzleEngine.evaluateSteamValves(m1c1, f1Init).second.isPrimarySolved)

        // Toggle Left (0 -> OPEN), Center (1 -> CLOSED), Right (2 -> OPEN) => 35 + 25 = 60 PSI
        var f1Normal = GridDungeonPuzzleEngine.toggleSteamValve(f1Init, 0)
        f1Normal = GridDungeonPuzzleEngine.toggleSteamValve(f1Normal, 1)
        f1Normal = GridDungeonPuzzleEngine.toggleSteamValve(f1Normal, 2)
        val (_, f1NormalEval) = GridDungeonPuzzleEngine.evaluateSteamValves(m1c1, f1Normal)
        assertTrue(f1NormalEval.isPrimarySolved)
        assertTrue(GridDungeonPuzzleEngine.EFFECT_F1_HEAT_REDUCED in f1NormalEval.grantedEffectKeys)

        // Challenge Mode: gauge drift requires regulator trim
        var f1Chal = GridDungeonPuzzleEngine.initialSteamValvesState(isChallengeMode = true)
        f1Chal = GridDungeonPuzzleEngine.toggleSteamValve(f1Chal, 0)
        f1Chal = GridDungeonPuzzleEngine.toggleSteamValve(f1Chal, 1)
        f1Chal = GridDungeonPuzzleEngine.toggleSteamValve(f1Chal, 2) // toggleCount=3 -> challengeDriftPsi=10 -> 70 PSI
        val (_, f1ChalUntrimmed) = GridDungeonPuzzleEngine.evaluateSteamValves(m1c1, f1Chal)
        assertFalse("Challenge Mode with +10 PSI drift must fail before regulator trim", f1ChalUntrimmed.isPrimarySolved)
        assertEquals(10, f1ChalUntrimmed.challengeSteamDamagePct)

        f1Chal = GridDungeonPuzzleEngine.adjustSteamRegulator(f1Chal, -10)
        assertTrue(GridDungeonPuzzleEngine.evaluateSteamValves(m1c1, f1Chal).second.isPrimarySolved)

        // 2. Floor 2 Power Routing (M2_B2)
        assertEquals("POWER:SRC->GROUND|AUX", m2b2.solutionCode)
        val f2Init = GridDungeonPuzzleEngine.initialPowerRoutingState(isChallengeMode = false)
        // Initial state has tile 1 (1,0) TEE at 90° (N,E,S) which connects to tile 2 (2,0) OVERLOAD!
        val (_, f2Short) = GridDungeonPuzzleEngine.evaluatePowerRouting(m2b2, f2Init)
        assertFalse("Connecting into Overload node [2,0] must fail", f2Short.isPrimarySolved)

        // Rotate tile 1 (1,0) to 180° (E,S,W -> wait: 270° is N,S,W so it doesn't connect EAST to [2,0]),
        // rotate tile 3 (0,1) STRAIGHT to 0° (N,S) to feed AUX_RELAY (0,2),
        // rotate tile 4 (1,1) ELBOW to 0° (N,E), and tile 5 (2,1) ELBOW to 180° (S,W) to feed GROUND (2,2)
        var f2SolvedState = f2Init
        f2SolvedState = GridDungeonPuzzleEngine.rotatePowerTile(f2SolvedState, 1) // 90 -> 180
        f2SolvedState = GridDungeonPuzzleEngine.rotatePowerTile(f2SolvedState, 1) // 180 -> 270 (N,S,W)
        f2SolvedState = GridDungeonPuzzleEngine.rotatePowerTile(f2SolvedState, 3) // 90 -> 180 (N,S) -> energizes AUX_RELAY [0,2]
        f2SolvedState = GridDungeonPuzzleEngine.rotatePowerTile(f2SolvedState, 4) // 180 -> 270
        f2SolvedState = GridDungeonPuzzleEngine.rotatePowerTile(f2SolvedState, 4) // 270 -> 0 (N,E)
        f2SolvedState = GridDungeonPuzzleEngine.rotatePowerTile(f2SolvedState, 5) // 90 -> 180 (S,W) -> energizes GROUND [2,2]
        val (_, f2Eval) = GridDungeonPuzzleEngine.evaluatePowerRouting(m2b2, f2SolvedState)
        assertTrue(f2Eval.isPrimarySolved)
        assertTrue(f2Eval.isOptionalCompleted)
        assertTrue(GridDungeonPuzzleEngine.EFFECT_F2_AUX_RELAY in f2Eval.grantedEffectKeys)

        // 3. Floor 3 Targeting System (M3_B2)
        assertEquals("OPTIC:45E,90N|REFL", m3b2.solutionCode)
        var f3Chal = GridDungeonPuzzleEngine.initialTargetingSystemState(isChallengeMode = true)
        // In Challenge Mode, splitter (1,0) is locked at DEG_90 (+), sending beams EAST to (2,0) and SOUTH toward hazard (1,3)
        assertFalse(GridDungeonPuzzleEngine.evaluateTargetingSystem(m3b2, f3Chal).isPrimarySolved)

        // Set Mirror (2,0) from DEG_45 -> DEG_90 -> DEG_135; Mirror (2,2) from DEG_90 -> DEG_135; Mirror (1,2) from OFF -> DEG_45
        f3Chal = GridDungeonPuzzleEngine.cycleOpticalMirror(f3Chal, 2, 0) // DEG_90
        f3Chal = GridDungeonPuzzleEngine.cycleOpticalMirror(f3Chal, 2, 0) // DEG_135
        f3Chal = GridDungeonPuzzleEngine.cycleOpticalMirror(f3Chal, 2, 2) // DEG_135
        f3Chal = GridDungeonPuzzleEngine.cycleOpticalMirror(f3Chal, 1, 2) // DEG_45 (deflects south beam WEST into [0,2] OPTIONAL_SENSOR!)
        val f3Eval = GridDungeonPuzzleEngine.evaluateTargetingSystem(m3b2, f3Chal)
        assertTrue(f3Eval.isPrimarySolved)
        assertTrue(f3Eval.isOptionalCompleted)
        assertEquals("M3_E3", f3Eval.unlockedSecretRoomId)
        assertTrue(GridDungeonPuzzleEngine.EFFECT_F3_MARKED_DISABLED in f3Eval.grantedEffectKeys)

        // 4. Floor 4 Voltage Overload (M4_B2)
        assertEquals("VOLTS:40+60+GND=100", m4b2.solutionCode)
        var f4Chal = GridDungeonPuzzleEngine.initialVoltageOverloadState(isChallengeMode = true)
        f4Chal = GridDungeonPuzzleEngine.toggleCapacitor(f4Chal, 20) // remove 20V
        f4Chal = GridDungeonPuzzleEngine.toggleCapacitor(f4Chal, 40) // +40V
        f4Chal = GridDungeonPuzzleEngine.toggleCapacitor(f4Chal, 60) // +60V
        f4Chal = GridDungeonPuzzleEngine.toggleGroundRod(f4Chal)
        f4Chal = GridDungeonPuzzleEngine.toggleVoltageClueProbe(f4Chal)
        // Without stabilizer boost in Challenge Mode, effectiveVolts is 90V (due to 10V challenge decay)
        assertFalse(GridDungeonPuzzleEngine.evaluateVoltageOverload(m4b2, f4Chal).second.isPrimarySolved)
        f4Chal = GridDungeonPuzzleEngine.pulseVoltageStabilizer(f4Chal)
        val (_, f4Eval) = GridDungeonPuzzleEngine.evaluateVoltageOverload(m4b2, f4Chal)
        assertTrue(f4Eval.isPrimarySolved)
        assertTrue(f4Eval.isOptionalCompleted)
        assertTrue(GridDungeonPuzzleEngine.EFFECT_F4_HAZARD_WEAKENED in f4Eval.grantedEffectKeys)
        assertTrue(GridDungeonPuzzleEngine.EFFECT_F4_SECRET_CLUE in f4Eval.grantedEffectKeys)

        // 5. Floor 5 Optic Frequency Sync (M5_B2)
        assertEquals("SYNC:650-580|490", m5b2.solutionCode)
        var f5Chal = GridDungeonPuzzleEngine.initialOpticFrequencyState(isChallengeMode = true)
        f5Chal = GridDungeonPuzzleEngine.stepFrequency(f5Chal, 0, 30)  // 620 -> 650nm
        f5Chal = GridDungeonPuzzleEngine.stepFrequency(f5Chal, 1, -30) // 610 -> 580nm
        f5Chal = GridDungeonPuzzleEngine.stepFrequency(f5Chal, 2, -30) // 520 -> 490nm
        // In Challenge Mode, phase starts at 90° (requires 180°)
        assertFalse(GridDungeonPuzzleEngine.evaluateOpticFrequency(m5b2, f5Chal).isPrimarySolved)
        f5Chal = GridDungeonPuzzleEngine.stepOpticPhase(f5Chal, 90) // 90 -> 180°
        val f5Eval = GridDungeonPuzzleEngine.evaluateOpticFrequency(m5b2, f5Chal)
        assertTrue(f5Eval.isPrimarySolved)
        assertTrue(f5Eval.isOptionalCompleted)
        assertEquals("M5_F2", f5Eval.unlockedSecretRoomId)
    }

    @Test
    fun p3_2_weeklyPuzzleTools_imperialFrequencyKeyMigration_andWeeklyVsHistoricalDiscovery() = runTest(testDispatcher) {
        val weeklyTools = listOf(
            DungeonBoundItemCatalog.FOUNDRY_VALVE_WRENCH,
            DungeonBoundItemCatalog.CIRCUIT_RELAY_FUSE,
            DungeonBoundItemCatalog.TURRET_DECRYPTION_CHIP,
            DungeonBoundItemCatalog.ARENA_OVERLOAD_CELL,
            DungeonBoundItemCatalog.IMPERIAL_FREQUENCY_KEY,
        )
        weeklyTools.forEach { tool ->
            assertEquals("Expected ${tool.id} to be WEEKLY", DungeonBoundItemType.WEEKLY, tool.type)
        }
        assertEquals("ditem_imperial_frequency_key", DungeonBoundItemCatalog.IMPERIAL_FREQUENCY_KEY.id)
        assertEquals(
            DungeonBoundItemCatalog.IMPERIAL_FREQUENCY_KEY,
            DungeonBoundItemCatalog.byId(DungeonBoundItemCatalog.LEGACY_OPTIC_SYNC_PRISM_ID),
        )
        assertEquals(
            "ditem_imperial_frequency_key",
            GridDungeonProgressionEngine.normalizeLegacyItemId("ditem_optic_prism"),
        )

        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val initialCredits = profile.gridDungeonCredits
        val initialCoins = profile.powerCoins

        val puzzleRoomsAndExpectedCredits = listOf(
            MachineMoonBaseFloorCatalog.floor1.roomAt("C1")!! to 25L,
            MachineMoonBaseFloorCatalog.floor2.roomAt("B2")!! to 30L,
            MachineMoonBaseFloorCatalog.floor3.roomAt("B2")!! to 35L,
            MachineMoonBaseFloorCatalog.floor4.roomAt("B2")!! to 35L,
            MachineMoonBaseFloorCatalog.floor5.roomAt("B2")!! to 40L,
        )

        var expectedCredits = initialCredits
        for ((room, creditDelta) in puzzleRoomsAndExpectedCredits) {
            val puz = room.puzzle!!
            assertEquals(creditDelta, puz.rewardCredits)
            val unlockedSecret = if (room.id == "M5_B2") "M5_F2" else null
            val evalResult = GridDungeonPuzzleEngine.PuzzleEvaluationResult(
                isPrimarySolved = true,
                isOptionalCompleted = true,
                unlockedSecretRoomId = unlockedSecret,
                grantedEffectKeys = setOf("effect_${puz.id}"),
                feedbackMessage = "Solved ${puz.title}",
            )
            repo.solveGridDungeonPuzzle(
                profile = profile,
                room = room,
                evalResult = evalResult,
                weekKey = currentWeek,
            ).getOrThrow()
            profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
            expectedCredits += creditDelta
            assertEquals("Exact puzzle credit payout failed on ${room.id}", expectedCredits, profile.gridDungeonCredits)
            assertEquals("Puzzle must not grant Power Coins", initialCoins, profile.powerCoins)
            assertTrue(puz.id in profile.gridDungeonSolvedPuzzles)
            assertTrue(puz.id in profile.gridDungeonDiscoveredPuzzles)
            assertTrue(puz.rewardTemporaryItem!!.id in profile.gridDungeonWeeklyItems)

            // Re-solving in the same ISO week pays 0 additional credits
            repo.solveGridDungeonPuzzle(
                profile = profile,
                room = room,
                evalResult = evalResult,
                weekKey = currentWeek,
            ).getOrThrow()
            profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
            assertEquals("Re-solving puzzle in same week must not double-pay", expectedCredits, profile.gridDungeonCredits)
        }
        assertTrue("M5_F2" in profile.gridDungeonDiscoveredSecrets)

        // ISO-week rollover clears weekly solved puzzles and weekly tools, but preserves permanent historical discovery
        val nextWeek = "2099-W12"
        val afterReset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey = nextWeek)
        assertTrue(afterReset.gridDungeonSolvedPuzzles.isEmpty())
        assertTrue(afterReset.gridDungeonWeeklyItems.isEmpty())
        assertEquals(5, afterReset.gridDungeonDiscoveredPuzzles.size)
        assertTrue("M5_F2" in afterReset.gridDungeonDiscoveredSecrets)
    }

    @Test
    fun p3_3_allSixBossTriggers_weeklyToolVsRunOnlyBackupOverride_andM6B2KeycardGate() {
        val baseProfile = PlayerProfile(
            id = "u1",
            userId = "u1",
            gridDungeonWeekKey = currentWeek,
        )

        val bossRooms = listOf(
            MachineMoonBaseFloorCatalog.floor1.roomAt("C3")!! to DungeonBoundItemCatalog.FOUNDRY_VALVE_WRENCH.id,
            MachineMoonBaseFloorCatalog.floor2.roomAt("D2")!! to DungeonBoundItemCatalog.CIRCUIT_RELAY_FUSE.id,
            MachineMoonBaseFloorCatalog.floor3.roomAt("D2")!! to DungeonBoundItemCatalog.TURRET_DECRYPTION_CHIP.id,
            MachineMoonBaseFloorCatalog.floor4.roomAt("D2")!! to DungeonBoundItemCatalog.ARENA_OVERLOAD_CELL.id,
            MachineMoonBaseFloorCatalog.floor5.roomAt("D2")!! to DungeonBoundItemCatalog.IMPERIAL_FREQUENCY_KEY.id,
        )

        for ((room, toolId) in bossRooms) {
            val initial = GridDungeonProgressionEngine.validateBossTriggerActivation(
                profile = baseProfile,
                room = room,
                weekKey = currentWeek,
            )
            assertTrue(
                "Expected RequiresActivation on ${room.id}",
                initial is GridDungeonProgressionEngine.BossTriggerDecision.RequiresActivation,
            )

            // 2-step Backup Override in current run -> Ready(usedPuzzleTool = false, bossTriggerAdvantageActive = false)
            val viaBackupOverride = GridDungeonProgressionEngine.validateBossTriggerActivation(
                profile = baseProfile,
                room = room,
                runTriggeredBossIds = listOf(room.id),
                weekKey = currentWeek,
            )
            assertEquals(
                GridDungeonProgressionEngine.BossTriggerDecision.Ready(
                    usedPuzzleTool = false,
                    bossTriggerAdvantageActive = false,
                ),
                viaBackupOverride,
            )

            // Backup Override is NOT persisted in gridDungeonWeeklyClearedRooms across runs
            val afterExploreSave = GridDungeonProgressionEngine.computeExplorationMutation(
                profile = baseProfile,
                exploredRoomIds = listOf(room.id),
                solvedPuzzleIds = emptyList(),
                weeklyClearedRoomIds = emptyList(),
                unlockedWeeklyItemIds = emptyList(),
                triggeredBossRoomIds = listOf(room.id),
                checkpointFloorCoord = "${room.floorIndex}:${room.coordLabel}",
                clearCheckpoint = false,
                weekKey = currentWeek,
            )
            assertNull(
                "Backup Override must never persist trigger:${room.id} in weeklyClearedRooms",
                afterExploreSave.gridDungeonWeeklyClearedRooms["trigger:${room.id}"],
            )
            val nextRunDecision = GridDungeonProgressionEngine.validateBossTriggerActivation(
                profile = afterExploreSave,
                room = room,
                runTriggeredBossIds = emptyList(),
                weekKey = currentWeek,
            )
            assertTrue(
                "On a new run without weekly tool, ${room.id} must require activation again",
                nextRunDecision is GridDungeonProgressionEngine.BossTriggerDecision.RequiresActivation,
            )

            // Weekly Puzzle Tool -> Ready(usedPuzzleTool = true, bossTriggerAdvantageActive = true) across runs all week
            val withWeeklyTool = baseProfile.copy(gridDungeonWeeklyItems = listOf(toolId))
            val viaWeeklyTool = GridDungeonProgressionEngine.validateBossTriggerActivation(
                profile = withWeeklyTool,
                room = room,
                runTriggeredBossIds = emptyList(),
                weekKey = currentWeek,
            )
            assertEquals(
                GridDungeonProgressionEngine.BossTriggerDecision.Ready(
                    usedPuzzleTool = true,
                    bossTriggerAdvantageActive = true,
                ),
                viaWeeklyTool,
            )
        }

        // Sector 6 (M6_B2): Strict non-bypassable Imperial Royal Keycard check
        val m6b2 = MachineMoonBaseFloorCatalog.floor6.roomAt("B2")!!
        val blockedWithoutKeycard = GridDungeonProgressionEngine.validateBossTriggerActivation(
            profile = baseProfile,
            room = m6b2,
            runTriggeredBossIds = listOf("M6_B2"),
            weekKey = currentWeek,
        )
        assertTrue(blockedWithoutKeycard is GridDungeonProgressionEngine.BossTriggerDecision.Blocked)
        assertTrue((blockedWithoutKeycard as GridDungeonProgressionEngine.BossTriggerDecision.Blocked).requiresKeycard)

        val withKeycard = baseProfile.copy(
            gridDungeonPermanentItems = listOf(DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD.id),
        )
        val readyWithKeycard = GridDungeonProgressionEngine.validateBossTriggerActivation(
            profile = withKeycard,
            room = m6b2,
            weekKey = currentWeek,
        )
        assertEquals(
            GridDungeonProgressionEngine.BossTriggerDecision.Ready(
                usedPuzzleTool = true,
                bossTriggerAdvantageActive = true,
            ),
            readyWithKeycard,
        )
    }

    @Test
    fun p3_4_differentiatedEnvSwitches_andPuzzleCombatEffects_andBossTriggerAdvantage() {
        val (_, data) = buildDashboardData()

        val allSwitches = MachineMoonBaseFloorCatalog.floors
            .flatMap { it.rooms.values }
            .flatMap { it.environmentalObjects }
            .filter { it.kind == DungeonEnvObjectKind.ENV_SWITCH }
        val expectedActionIds = setOf(
            "VENT_PLASMA",
            "COOLANT_FLOOD",
            "CIRCUIT_BREAKER",
            "SPROCKET_BOMB_REDIRECT",
            "PRISM_REFRACT",
            "DEFENSE_DAMPENER",
            "DAMOCLES_CONDUIT",
        )
        assertEquals(expectedActionIds, allSwitches.map { it.actionId }.toSet())

        // 1. M1_C2 Heat stacks: 1 initial stack when unsolved, 0 initial stacks when puz_f1_valves solved
        val m1c2 = MachineMoonBaseFloorCatalog.floor1.roomAt("C2")!!
        val vmUnsolved = CombatViewModel()
        vmUnsolved.startGridDungeonBattle(
            dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
            floorNumber = 1,
            roomId = m1c2.id,
            bossId = null,
            mission = m1c2.mission!!,
            isFirstWeeklyClear = true,
            profile = data.profile,
            ownedRangers = data.rangers,
            ownedZords = data.zords,
            envObjects = m1c2.environmentalObjects,
            activePuzzleEffects = emptySet(),
        )
        assertEquals(1, vmUnsolved.battleState.value!!.m1c2HeatStacks)

        val vmSolvedF1 = CombatViewModel()
        vmSolvedF1.startGridDungeonBattle(
            dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
            floorNumber = 1,
            roomId = m1c2.id,
            bossId = null,
            mission = m1c2.mission!!,
            isFirstWeeklyClear = true,
            profile = data.profile,
            ownedRangers = data.rangers,
            ownedZords = data.zords,
            envObjects = m1c2.environmentalObjects,
            activePuzzleEffects = setOf(GridDungeonPuzzleEngine.PUZZLE_EFFECT_F1_M1C2_NO_INITIAL_HEAT),
        )
        assertEquals(0, vmSolvedF1.battleState.value!!.m1c2HeatStacks)

        // 2. Floor 3 ambush mark active vs. disabled when puz_f3_targeting solved
        val m3b1 = MachineMoonBaseFloorCatalog.floor3.roomAt("B1")!!
        val vmAmbushActive = CombatViewModel()
        vmAmbushActive.startGridDungeonBattle(
            dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
            floorNumber = 3,
            roomId = m3b1.id,
            bossId = null,
            mission = m3b1.mission!!,
            isFirstWeeklyClear = true,
            profile = data.profile,
            ownedRangers = data.rangers,
            ownedZords = data.zords,
            envObjects = m3b1.environmentalObjects,
            activePuzzleEffects = emptySet(),
        )
        assertTrue(vmAmbushActive.battleState.value!!.f3MarkedAmbushActive)
        assertNotNull(vmAmbushActive.battleState.value!!.f3MarkedAllyId)

        val vmAmbushDisabled = CombatViewModel()
        vmAmbushDisabled.startGridDungeonBattle(
            dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
            floorNumber = 3,
            roomId = m3b1.id,
            bossId = null,
            mission = m3b1.mission!!,
            isFirstWeeklyClear = true,
            profile = data.profile,
            ownedRangers = data.rangers,
            ownedZords = data.zords,
            envObjects = m3b1.environmentalObjects,
            activePuzzleEffects = setOf(GridDungeonPuzzleEngine.PUZZLE_EFFECT_F3_AMBUSH_DISABLED),
        )
        assertFalse(vmAmbushDisabled.battleState.value!!.f3MarkedAmbushActive)
        assertNull(vmAmbushDisabled.battleState.value!!.f3MarkedAllyId)

        // 3. Boss Trigger Advantage pre-unlocks panel-blocked ENV_SWITCH & DAMOCLES_CONDUIT grants ATK_UP + ARMOR_BREAK
        val m6b2 = MachineMoonBaseFloorCatalog.floor6.roomAt("B2")!!
        val vmMondoAdvantage = CombatViewModel()
        vmMondoAdvantage.startGridDungeonBattle(
            dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
            floorNumber = 6,
            roomId = m6b2.id,
            bossId = m6b2.bossDef?.id,
            mission = m6b2.mission!!,
            isFirstWeeklyClear = true,
            profile = data.profile,
            ownedRangers = data.rangers,
            ownedZords = data.zords,
            envObjects = m6b2.environmentalObjects,
            bossTriggerAdvantageActive = true,
        )
        val switchObj = vmMondoAdvantage.battleState.value!!.dungeonEnvObjects.first {
            it.kind == DungeonEnvObjectKind.ENV_SWITCH
        }
        assertTrue("bossTriggerAdvantageActive must pre-unlock the boss arena switch", switchObj.isUnlocked)
        assertEquals("DAMOCLES_CONDUIT", switchObj.actionId)

        vmMondoAdvantage.selectDungeonEnvObject(switchObj.id)
        vmMondoAdvantage.performRangerMove(0)
        val afterSwitch = vmMondoAdvantage.battleState.value!!
        assertTrue(afterSwitch.dungeonEnvObjects.first { it.id == switchObj.id }.isActivated)
        assertTrue(
            "DAMOCLES_CONDUIT must grant ATK_UP to allies",
            afterSwitch.allies.any { ally -> ally.statuses.any { it.type == StatusEffectType.ATK_UP } },
        )
        assertTrue(
            "DAMOCLES_CONDUIT must inflict ARMOR_BREAK on King Mondo",
            afterSwitch.enemies.any { enemy -> enemy.statuses.any { it.type == StatusEffectType.ARMOR_BREAK } },
        )
    }

    @Test
    fun p3_5_composeUi_interactivePuzzleBoards_noSolutionLeak() {
        val m1c1Puzzle = MachineMoonBaseFloorCatalog.floor1.roomAt("C1")!!.puzzle!!
        var solvedResult: GridDungeonPuzzleEngine.PuzzleEvaluationResult? = null

        composeRule.setContent {
            RangerSagaTheme {
                InteractivePuzzleDialog(
                    puzzle = m1c1Puzzle,
                    isSolvedThisWeek = false,
                    isHistoricallyDiscovered = false,
                    isChallengeMode = false,
                    onDismiss = {},
                    onEvalResult = { solvedResult = it },
                )
            }
        }
        composeRule.waitForIdle()

        // Interactive board is displayed and raw solutionCode string is NEVER shown in UI
        composeRule.onNodeWithTag("interactive_puzzle_dialog_${m1c1Puzzle.id}").assertIsDisplayed()
        composeRule.onNodeWithTag("board_steam_valves").assertIsDisplayed()
        composeRule.onNodeWithText(m1c1Puzzle.solutionCode, substring = true).assertDoesNotExist()

        // Open Valve 1 (+35 PSI), Close Valve 2 (-45 PSI), Open Valve 3 (+25 PSI) => 60 PSI
        composeRule.onNodeWithTag("btn_toggle_valve_1").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_toggle_valve_2").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_toggle_valve_3").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_execute_puzzle_override").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertNotNull("Expected Steam Valves interactive board to solve at 60 PSI", solvedResult)
        assertTrue(solvedResult!!.isPrimarySolved)
    }

    @Test
    fun p3_6_composeUi_m6B2KeycardLockUi() {
        // Verify M6_B2 BossTriggerConditionPanel blocks Backup Override when Imperial Royal Keycard is missing
        val (_, f6NoKeycardData) = buildDashboardData {
            it.copy(
                gridDungeonExploredRooms = listOf("M6_A1", "M6_B1", "M6_B2"),
                gridDungeonPermanentItems = emptyList(),
                gridDungeonWeeklyClearedRooms = mapOf("cp_floor:6" to currentWeek, "_checkpoint" to "6:A1"),
            )
        }
        val dungeon = GridDungeonRegistry.dungeonById(GridDungeonId.MACHINE_MOON_BASE)
        composeRule.setContent {
            RangerSagaTheme {
                GridDungeonExplorationScreen(
                    dungeon = dungeon,
                    data = f6NoKeycardData,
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
        composeRule.onNodeWithTag("boss_trigger_keycard_blocked_M6_B2").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_trigger_boss_condition").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithTag("btn_engage_combat").assertDoesNotExist()
    }
}
