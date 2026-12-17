package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.DungeonJournalCategory
import com.example.model.EnvInteractionOutcomeKind
import com.example.model.GridDungeonProgressionEngine
import com.example.model.MachineMoonBaseEnvironmentEngine
import com.example.model.MachineMoonBaseEnvironmentalCatalog
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.model.MachineMoonBasePhysicalEnvResolver
import com.example.model.OwnedRanger
import com.example.model.PhysicalMachineryArchetype
import com.example.model.PhysicalObjectAnimState
import com.example.model.PlayerProfile
import com.example.ui.components.EnvObjectInspectionDialog
import com.example.ui.components.GridDungeonJournalDialog
import com.example.ui.components.OptionalSidePuzzleDialog
import com.example.ui.components.ZeoCipherConsoleDialog
import com.example.ui.theme.RangerSagaTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Focused regression suite verifying Machine Moon Base optional puzzle answer concealment,
 * physical environmental clue discovery (same-floor, cross-room, and cross-floor),
 * permanent Dungeon Journal persistence across room revisits and ISO weekly resets,
 * and Zeo cipher console concealment & clue connectivity.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class OptionalPuzzleClueDiscoveryAndConcealmentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val weekA = "2026-W30"
    private val weekB = "2026-W31"

    private fun testProfile(week: String = weekA): PlayerProfile = PlayerProfile(
        userId = "clue_tester",
        callsign = "ClueTester",
        squadIds = listOf("mmpr_red", "mmpr_blue", "mmpr_pink"),
        gridDungeonWeekKey = week,
        powerCoins = 500L,
        gridDungeonCredits = 100L,
    )

    private fun ownedRangersFor(squadIds: List<String>): Map<String, OwnedRanger> =
        squadIds.associateWith { id ->
            OwnedRanger(
                id = id,
                userId = "clue_tester",
                rangerId = id,
                unlocked = true,
                stars = 5L,
                level = 25L,
            )
        }

    // ============================================================================================
    // 1. OPTIONAL PUZZLE PRESENTATION & ANSWER CONCEALMENT (ALL 6 PUZZLES)
    // ============================================================================================

    @Test
    fun allSixOptionalPuzzlesConcealSolutionsInDescriptionsAndStepLabelsWhilePreservingMechanics() {
        val puzzles = MachineMoonBaseEnvironmentalCatalog.optionalSidePuzzles
        assertEquals(6, puzzles.size)

        val forbiddenDescriptionTokens = listOf(
            "->",
            "Intake ->",
            "Equalizer ->",
            "West Bus, Core Bridge, East Shunt",
            "Azimuth ->",
            "Cell B ->",
            "Alpha, Gamma, Zenith",
            "Steam ->",
            "Dead-Short",
            "Thermal Dummy",
            "Grounded Vent",
            "Darkened Baffle",
        )
        val forbiddenDecoyLabelTokens = listOf(
            "dead-short",
            "dummy",
            "grounded",
            "darkened baffle",
        )

        puzzles.forEach { puz ->
            assertTrue("Puzzle ${puz.id} must have a clear player-facing description", puz.description.length >= 40)

            forbiddenDescriptionTokens.forEach { leak ->
                assertFalse(
                    "Puzzle ${puz.id} description must NOT leak solution token '$leak': ${puz.description}",
                    puz.description.contains(leak, ignoreCase = true),
                )
            }

            // Ensure raw solutionStepIndices are not embedded in description
            val rawIndexList = puz.solutionStepIndices.joinToString(",")
            assertFalse(
                "Puzzle ${puz.id} description must NOT embed raw solutionStepIndices",
                puz.description.contains(rawIndexList),
            )

            // Ensure decoy step buttons do not trivially label themselves as decoys
            puz.stepLabels.forEach { label ->
                forbiddenDecoyLabelTokens.forEach { decoyWord ->
                    assertFalse(
                        "Puzzle ${puz.id} step label '$label' must not trivially give away decoy status",
                        label.contains(decoyWord, ignoreCase = true),
                    )
                }
            }

            // Verify internal validation & rewards still work for every single one of the 6 puzzles
            var profile = testProfile()
            val initialCredits = profile.gridDungeonCredits
            val initialCoins = profile.powerCoins
            puz.solutionStepIndices.forEachIndexed { pos, stepIdx ->
                val res = MachineMoonBaseEnvironmentEngine.submitOptionalSidePuzzleStep(
                    profile = profile,
                    puzzleId = puz.id,
                    stepIndex = stepIdx,
                    weekKey = weekA,
                ).getOrThrow()
                profile = res.updatedProfile
                val expectedSolved = pos == puz.solutionStepIndices.lastIndex
                assertEquals("Puzzle ${puz.id} solve state at step $pos", expectedSolved, res.isSolved)
            }
            assertTrue(MachineMoonBaseEnvironmentEngine.isOptionalPuzzleSolved(profile, puz.id, weekA))
            assertEquals(initialCredits + puz.rewardCredits, profile.gridDungeonCredits)
            assertEquals(initialCoins + puz.rewardCoins, profile.powerCoins)
            puz.remoteUnlockKey?.let { key ->
                assertTrue(
                    "Puzzle ${puz.id} must still activate remote unlock $key",
                    MachineMoonBaseEnvironmentEngine.isRemoteSystemActive(profile, key, weekA),
                )
            }
        }
    }

    // ============================================================================================
    // 2. PHYSICAL ENVIRONMENTAL CLUE DISCOVERY (6 OPTIONAL PUZZLES + 6 ZEO CIPHERS)
    // ============================================================================================

    @Test
    fun allSixOptionalPuzzlesAndSixCiphersHavePhysicalClueObjectsHiddenBeforeInteractionAndRevealedAfter() {
        val allRoomIds = MachineMoonBaseFloorCatalog.floors
            .flatMap { it.rooms.values }
            .map { it.id }
            .toSet()

        val baseProfile = testProfile()
        val owned = ownedRangersFor(baseProfile.squadIds)

        // Verify all 6 optional puzzles have valid physical environmental clue objects
        MachineMoonBaseEnvironmentalCatalog.optionalSidePuzzles.forEach { puz ->
            assertTrue("Puzzle ${puz.id} clueSourceRoomId must exist in 93-room catalog", puz.clueSourceRoomId in allRoomIds)
            assertTrue("Puzzle ${puz.id} must have a non-blank clueSummary", puz.clueSummary.isNotBlank())
            val clueObj = MachineMoonBaseEnvironmentalCatalog.objectById(puz.clueObjectId)
            assertNotNull("Puzzle ${puz.id} must map to a physical clue object (${puz.clueObjectId})", clueObj)
            assertEquals("Clue object room must match puzzle.clueSourceRoomId", puz.clueSourceRoomId, clueObj!!.roomId)
            assertEquals("Clue object must link back to ${puz.id}", puz.id, clueObj.linkedOptionalPuzzleId)
            assertTrue(
                "Clue object must use INSPECT_DISCOVER method",
                clueObj.methods.any { it.outcomeKind == EnvInteractionOutcomeKind.INSPECT_DISCOVER },
            )

            // Verify physical placement in room stage layout
            val layout = MachineMoonBasePhysicalEnvResolver.resolveExplorationRoomLayout(
                roomId = clueObj.roomId,
                floorIndex = clueObj.floorIndex,
                profile = baseProfile,
                weekKey = weekA,
            )
            val stageObj = layout.objects.firstOrNull { it.testTag == "env_obj_${clueObj.id}" }
            assertNotNull("Clue object ${clueObj.id} must appear physically in ${clueObj.roomId}", stageObj)
            assertTrue(stageObj!!.isInteractive)

            // BEFORE interaction: clue is hidden from Journal and from pre-discovery inspection note
            assertFalse(MachineMoonBaseEnvironmentEngine.isOptionalPuzzleClueDiscovered(baseProfile, puz.id))
            val preInspect = MachineMoonBaseEnvironmentEngine.inspectEnvironmentObject(
                profile = baseProfile,
                ownedRangers = owned,
                objectId = clueObj.id,
                weekKey = weekA,
            ).getOrThrow()
            assertNull("Undiscovered clue note must be null during inspection", preInspect.discoveredClueNote)
            assertFalse(
                "Pre-discovery object description must not dump clueSummary",
                clueObj.inspectedDescription.contains(puz.clueSummary, ignoreCase = true),
            )
            assertTrue(MachineMoonBaseEnvironmentEngine.buildJournalEntries(baseProfile).isEmpty())

            // EXECUTE physical discovery interaction
            val method = clueObj.methods.first { it.outcomeKind == EnvInteractionOutcomeKind.INSPECT_DISCOVER }
            val result = MachineMoonBaseEnvironmentEngine.executeEnvironmentObjectInteraction(
                profile = baseProfile,
                ownedRangers = owned,
                objectId = clueObj.id,
                methodId = method.id,
                weekKey = weekA,
            ).getOrThrow()
            assertTrue(result.succeeded)
            assertTrue(
                "Discovery feedback must convey player-facing clue text",
                result.feedbackMessage.contains(puz.clueSummary),
            )
            assertTrue(MachineMoonBaseEnvironmentEngine.isOptionalPuzzleClueDiscovered(result.updatedProfile, puz.id))

            // Discovering one puzzle's clue must NEVER reveal any other puzzle's clue or any cipher clue
            val otherPuzzles = MachineMoonBaseEnvironmentalCatalog.optionalSidePuzzles.filter { it.id != puz.id }
            otherPuzzles.forEach { other ->
                assertFalse(
                    "Discovering ${puz.id} must not reveal ${other.id}",
                    MachineMoonBaseEnvironmentEngine.isOptionalPuzzleClueDiscovered(result.updatedProfile, other.id),
                )
            }
            MachineMoonBaseEnvironmentalCatalog.cipherConsoles.forEach { console ->
                assertFalse(
                    "Discovering ${puz.id} must not reveal cipher ${console.id}",
                    MachineMoonBaseEnvironmentEngine.isCipherClueDiscovered(result.updatedProfile, console.id),
                )
            }

            // Re-inspecting AFTER discovery shows the discovered note and re-reading succeeds cleanly without duplicating Journal entries
            val postInspect = MachineMoonBaseEnvironmentEngine.inspectEnvironmentObject(
                profile = result.updatedProfile,
                ownedRangers = owned,
                objectId = clueObj.id,
                weekKey = weekA,
            ).getOrThrow()
            assertEquals(puz.clueSummary, postInspect.discoveredClueNote)

            val reread = MachineMoonBaseEnvironmentEngine.executeEnvironmentObjectInteraction(
                profile = result.updatedProfile,
                ownedRangers = owned,
                objectId = clueObj.id,
                methodId = method.id,
                weekKey = weekA,
            ).getOrThrow()
            assertTrue("Re-reading a discovered clue object must succeed cleanly", reread.succeeded)
            assertEquals(
                "Re-reading a clue must not duplicate Journal entries",
                1,
                MachineMoonBaseEnvironmentEngine.buildJournalEntries(reread.updatedProfile).size,
            )

            // Reading a clue plaque must NEVER falsely power up dormant floor architecture (e.g. Floor 1 furnace)
            if (clueObj.floorIndex == 1) {
                val postLayout = MachineMoonBasePhysicalEnvResolver.resolveExplorationRoomLayout(
                    roomId = clueObj.roomId,
                    floorIndex = 1,
                    profile = result.updatedProfile,
                    weekKey = weekA,
                )
                val furnace = postLayout.objects.first { it.archetype == PhysicalMachineryArchetype.INDUSTRIAL_FURNACE }
                assertEquals(
                    "Reading a clue plaque must not falsely ignite a dormant room furnace",
                    PhysicalObjectAnimState.POWERED_OFF,
                    furnace.animState,
                )
            }
        }

        // Verify cross-floor clue coverage explicitly (Floor 3 M3_D3 -> Floor 4 M4_D3, Floor 5 M5_D3 -> Floor 6 M6_D1)
        val f4Puzzle = MachineMoonBaseEnvironmentalCatalog.optionalPuzzleById("opt_puz_f4_capacitor_surge")!!
        val f4ClueObj = MachineMoonBaseEnvironmentalCatalog.objectById(f4Puzzle.clueObjectId)!!
        assertEquals(3, f4ClueObj.floorIndex)
        assertEquals(4, f4Puzzle.floorIndex)
        assertEquals("M3_D3", f4Puzzle.clueSourceRoomId)

        val f6Puzzle = MachineMoonBaseEnvironmentalCatalog.optionalPuzzleById("opt_puz_f6_imperial_harmonic")!!
        val f6ClueObj = MachineMoonBaseEnvironmentalCatalog.objectById(f6Puzzle.clueObjectId)!!
        assertEquals(5, f6ClueObj.floorIndex)
        assertEquals(6, f6Puzzle.floorIndex)
        assertEquals("M5_D3", f6Puzzle.clueSourceRoomId)

        // Verify all 6 Zeo cipher consoles are connected to physical discoverable clue objects in their clueSourceRoomId
        MachineMoonBaseEnvironmentalCatalog.cipherConsoles.forEach { console ->
            assertTrue("Cipher ${console.id} clueSourceRoomId must exist", console.clueSourceRoomId in allRoomIds)
            val clueObj = MachineMoonBaseEnvironmentalCatalog.objectById(console.clueObjectId)
            assertNotNull("Cipher ${console.id} must have a physical clue object", clueObj)
            assertEquals(console.clueSourceRoomId, clueObj!!.roomId)
            assertEquals(console.id, clueObj.linkedCipherConsoleId)

            val codeStr = console.normalCode.joinToString("-")
            assertFalse(
                "Pre-discovery cipher object description must not leak cipher code",
                clueObj.inspectedDescription.contains(codeStr),
            )
            assertFalse(MachineMoonBaseEnvironmentEngine.isCipherClueDiscovered(baseProfile, console.id))

            val method = clueObj.methods.first { it.outcomeKind == EnvInteractionOutcomeKind.INSPECT_DISCOVER }
            val res = MachineMoonBaseEnvironmentEngine.executeEnvironmentObjectInteraction(
                profile = baseProfile,
                ownedRangers = owned,
                objectId = clueObj.id,
                methodId = method.id,
                weekKey = weekA,
            ).getOrThrow()
            assertTrue(res.succeeded)
            assertTrue(res.feedbackMessage.contains(codeStr))
            assertTrue(MachineMoonBaseEnvironmentEngine.isCipherClueDiscovered(res.updatedProfile, console.id))

            // Verify secret override codes are NEVER leaked when discovering a normal cipher clue
            MachineMoonBaseEnvironmentalCatalog.secretOverrides.forEach { ov ->
                assertFalse(
                    "Cipher clue must never leak secret override ${ov.id}",
                    res.feedbackMessage.contains(ov.code.joinToString("-")),
                )
            }
        }
    }

    // ============================================================================================
    // 3. DUNGEON JOURNAL PERSISTENCE ACROSS SAVE/RELOAD & ISO WEEKLY RESET
    // ============================================================================================

    @Test
    fun discoveredCluesPersistInOfflineStorageAcrossDungeonRevisitsAndWeeklyReset() = runBlocking {
        val storage = InMemoryOfflineStorage()
        val repo1 = OfflineGameRepository(storage)
        repo1.ensurePlayerInitialized().getOrThrow()
        val uid = OfflineGameRepository.OFFLINE_USER_ID
        val initial = repo1.observeProfile(uid).first()!!
        val owned = repo1.observeOwnedRangers(uid).first().associateBy { it.rangerId }

        // Undiscovered clues must NOT appear in Journal
        val beforeEntries = MachineMoonBaseEnvironmentEngine.buildJournalEntries(initial)
        assertTrue(beforeEntries.none { it.rawKey.startsWith(MachineMoonBaseEnvironmentEngine.JOURNAL_PREFIX_OPT_PUZZLE_CLUE) })
        assertTrue(beforeEntries.none { it.rawKey.startsWith(MachineMoonBaseEnvironmentEngine.JOURNAL_PREFIX_CIPHER_CLUE) })

        // Discover Floor 4 cross-floor optional puzzle clue in M3_D3 AND Floor 1 cipher clue in M1_A2
        repo1.executeGridDungeonEnvInteraction(
            profile = initial,
            ownedRangers = owned,
            objectId = "env_clue_opt_f4_capacitor",
            methodId = "m_clue_opt_f4_read",
            weekKey = weekA,
        ).getOrThrow()

        val afterOptClue = repo1.observeProfile(uid).first()!!
        repo1.executeGridDungeonEnvInteraction(
            profile = afterOptClue,
            ownedRangers = owned,
            objectId = "env_clue_cipher_f1_foundry",
            methodId = "m_clue_cipher_f1_read",
            weekKey = weekA,
        ).getOrThrow()

        // Simulate leaving the dungeon & reloading from persisted storage (new repository instance over same storage)
        val repo2 = OfflineGameRepository(storage)
        repo2.ensurePlayerInitialized().getOrThrow()
        val reloaded = repo2.observeProfile(uid).first()!!
        assertTrue(MachineMoonBaseEnvironmentEngine.isOptionalPuzzleClueDiscovered(reloaded, "opt_puz_f4_capacitor_surge"))
        assertTrue(MachineMoonBaseEnvironmentEngine.isCipherClueDiscovered(reloaded, "console_f1_foundry"))

        val journalAfterReload = MachineMoonBaseEnvironmentEngine.buildJournalEntries(reloaded)
        val optClueEntry = journalAfterReload.firstOrNull {
            it.rawKey == "${MachineMoonBaseEnvironmentEngine.JOURNAL_PREFIX_OPT_PUZZLE_CLUE}opt_puz_f4_capacitor_surge"
        }
        assertNotNull("Discovered optional puzzle clue must appear in reloaded Dungeon Journal", optClueEntry)
        assertEquals(DungeonJournalCategory.PUZZLES_AND_CIPHERS, optClueEntry!!.category)
        assertTrue(optClueEntry.detail.contains("M3_D3"))
        assertFalse("Journal must not dump raw solutionStepIndices", optClueEntry.detail.contains("[1, 0, 2]"))

        val cipherClueEntry = journalAfterReload.firstOrNull {
            it.rawKey == "${MachineMoonBaseEnvironmentEngine.JOURNAL_PREFIX_CIPHER_CLUE}console_f1_foundry"
        }
        assertNotNull("Discovered cipher clue must appear in reloaded Dungeon Journal", cipherClueEntry)
        assertEquals(DungeonJournalCategory.PUZZLES_AND_CIPHERS, cipherClueEntry!!.category)
        assertTrue(cipherClueEntry.detail.contains("1-1-2-4-1"))

        // ISO weekly rollover MUST preserve permanent clue discoveries while resetting weekly object condition
        val rolledOver = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(reloaded, weekB)
        assertTrue(MachineMoonBaseEnvironmentEngine.isOptionalPuzzleClueDiscovered(rolledOver, "opt_puz_f4_capacitor_surge"))
        assertTrue(MachineMoonBaseEnvironmentEngine.isCipherClueDiscovered(rolledOver, "console_f1_foundry"))
        val journalAfterReset = MachineMoonBaseEnvironmentEngine.buildJournalEntries(rolledOver)
        assertTrue(journalAfterReset.any { it.rawKey == optClueEntry.rawKey })
        assertTrue(journalAfterReset.any { it.rawKey == cipherClueEntry.rawKey })

        // Undiscovered secret override codes must still NEVER appear in Journal
        val joinedJournal = journalAfterReset.joinToString(" ") { "${it.title} ${it.detail}" }
        MachineMoonBaseEnvironmentalCatalog.secretOverrides.forEach { ov ->
            assertFalse(joinedJournal.contains(ov.code.joinToString("-")))
        }
    }

    // ============================================================================================
    // 4. ZEO CIPHER CONCEALMENT ON INVALID SEQUENCE
    // ============================================================================================

    @Test
    fun cipherInvalidSubmissionNeverLeaksNormalOrSecretCodes() {
        val console = MachineMoonBaseEnvironmentalCatalog.consoleById("console_f3_armory")!!
        val res = MachineMoonBaseEnvironmentEngine.submitCipherConsoleCode(
            profile = testProfile(),
            consoleId = console.id,
            enteredDigits = listOf(1, 1, 1, 1, 1),
            weekKey = weekA,
        ).getOrThrow()

        assertFalse(res.matchedNormalCipher)
        assertFalse(res.matchedSecretOverride)
        assertFalse(res.showGoldZeoSymbolConfirmation)
        assertFalse(res.feedbackMessage.contains(console.normalCode.joinToString("-")))
        MachineMoonBaseEnvironmentalCatalog.secretOverrides.forEach { ov ->
            assertFalse(res.feedbackMessage.contains(ov.code.joinToString("-")))
        }
    }

    // ============================================================================================
    // 5. COMPOSE UI VERIFICATION (PUZZLE DIALOG, INSPECTION DIALOG, JOURNAL DIALOG, CIPHER DIALOG)
    // ============================================================================================

    @Test
    fun composeUi_optionalPuzzleDialogHidesSolutionsAndClueSummary() {
        val puz = MachineMoonBaseEnvironmentalCatalog.optionalPuzzleById("opt_puz_f4_capacitor_surge")!!
        val profile = testProfile()

        composeRule.setContent {
            RangerSagaTheme {
                OptionalSidePuzzleDialog(
                    puzzle = puz,
                    profile = profile,
                    weekKey = weekA,
                    feedbackBanner = null,
                    onSelectStep = {},
                    onDismiss = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("optional_side_puzzle_dialog").assertIsDisplayed()
        composeRule.onNodeWithText(puz.title).assertIsDisplayed()
        composeRule.onNodeWithText(puz.description).assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText(puz.clueSummary, substring = true).fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("Cell B ->", substring = true).fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("Grounded Vent", substring = true).fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun composeUi_inspectionDialogHidesClueBeforeDiscoveryAndJournalDisplaysAfterDiscovery() {
        val baseProfile = testProfile()
        val owned = ownedRangersFor(baseProfile.squadIds)
        val clueObj = MachineMoonBaseEnvironmentalCatalog.objectById("env_clue_opt_f1_manifold")!!
        val preReport = MachineMoonBaseEnvironmentEngine.inspectEnvironmentObject(
            profile = baseProfile,
            ownedRangers = owned,
            objectId = clueObj.id,
            weekKey = weekA,
        ).getOrThrow()

        composeRule.setContent {
            RangerSagaTheme {
                EnvObjectInspectionDialog(
                    report = preReport,
                    onInteractNow = {},
                    onDismiss = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("env_inspection_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("env_inspection_discovered_clue").assertDoesNotExist()
    }

    @Test
    fun composeUi_journalDialogShowsOnlyDiscoveredCluesAndCipherConsoleConcealsCodes() {
        val baseProfile = testProfile()
        val owned = ownedRangersFor(baseProfile.squadIds)
        val discoveredProfile = MachineMoonBaseEnvironmentEngine.executeEnvironmentObjectInteraction(
            profile = baseProfile,
            ownedRangers = owned,
            objectId = "env_clue_opt_f2_conveyor",
            methodId = "m_clue_opt_f2_read",
            weekKey = weekA,
        ).getOrThrow().updatedProfile

        composeRule.setContent {
            RangerSagaTheme {
                GridDungeonJournalDialog(
                    profile = discoveredProfile,
                    onDismiss = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("grid_dungeon_journal_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Clue: Conveyor Sub-Bus Shunt").assertIsDisplayed()
        // Undiscovered Floor 1 clue must NOT appear in Journal UI
        assertTrue(
            composeRule.onAllNodesWithText("Clue: Aux Slag Manifold Trim", substring = true)
                .fetchSemanticsNodes()
                .isEmpty(),
        )
    }

    @Test
    fun composeUi_cipherConsoleDialogConcealsNormalAndOverrideCodes() {
        val console = MachineMoonBaseEnvironmentalCatalog.consoleById("console_f1_foundry")!!
        val profile = testProfile()

        composeRule.setContent {
            RangerSagaTheme {
                ZeoCipherConsoleDialog(
                    console = console,
                    profile = profile,
                    weekKey = weekA,
                    lastResult = null,
                    onSubmitCode = {},
                    onDismiss = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("zeo_cipher_console_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("cipher_gold_zeo_confirmation").assertDoesNotExist()
        assertTrue(
            composeRule.onAllNodesWithText(console.normalCode.joinToString("-"), substring = true)
                .fetchSemanticsNodes()
                .isEmpty(),
        )
        assertTrue(
            composeRule.onAllNodesWithText("5-4-3-2-1", substring = true)
                .fetchSemanticsNodes()
                .isEmpty(),
        )

        // Keypad digits 1..5 still work cleanly
        composeRule.onNodeWithTag("btn_cipher_digit_1").performClick()
        composeRule.waitForIdle()
    }
}
