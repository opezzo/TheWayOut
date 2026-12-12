package com.example

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.model.CampaignZordDeployOption
import com.example.model.EarthPrimeActThreeCatalog
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.StoryDifficulty
import com.example.ui.screens.ActiveCombatScreen
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.CombatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import android.os.Looper

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class Act3Mission1CrashReproRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val testDispatcher = kotlinx.coroutines.test.StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun pumpFramesAndCoroutines(steps: Int = 180, stepMs: Long = 32L) {
        repeat(steps) {
            testDispatcher.scheduler.advanceTimeBy(stepMs)
            testDispatcher.scheduler.runCurrent()
            composeRule.mainClock.advanceTimeBy(stepMs)
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun act3Mission1_storyZordEquipped_performFirstAttackAndEnemyTurn_doesNotCrash() {
        runAct3Mission1Scenario(
            zordOption = CampaignZordDeployOption.STORY_OR_STANDARD,
            activeZordId = EarthPrimeActThreeCatalog.ASTRO_MEGASHIP_ZORD_ID,
            playToFinish = true,
        )
    }

    @Test
    fun act3Mission1_equippedAstroMegaship_performAttackAndEnemyTurn_doesNotCrash() {
        runAct3Mission1Scenario(
            zordOption = CampaignZordDeployOption.EQUIPPED_ZORD,
            activeZordId = EarthPrimeActThreeCatalog.ASTRO_MEGASHIP_ZORD_ID,
            playToFinish = true,
        )
    }

    @Test
    fun act3Mission1_equippedAstroMegashipStarshipForm_performAttackAndEnemyTurn_doesNotCrash() {
        runAct3Mission1Scenario(
            zordOption = CampaignZordDeployOption.EQUIPPED_ZORD,
            activeZordId = EarthPrimeActThreeCatalog.ASTRO_MEGASHIP_ZORD_ID,
            selectedFormId = "megaship",
            playToFinish = true,
        )
    }

    @Test
    fun act3Mission1_storyZordUnownedOtherEquipped_performAttackAndEnemyTurn_doesNotCrash() {
        runAct3Mission1Scenario(
            zordOption = CampaignZordDeployOption.STORY_OR_STANDARD,
            activeZordId = "zord_dino_megazord",
            playToFinish = true,
        )
    }

    private fun runAct3Mission1Scenario(
        zordOption: CampaignZordDeployOption,
        activeZordId: String,
        selectedFormId: String = "megazord",
        playToFinish: Boolean = false,
    ) {
        val act3M1 = EarthPrimeCampaignCatalog.missionById(EarthPrimeActThreeCatalog.ACT_3_M1)
        assertNotNull(act3M1)

        val vm = CombatViewModel()
        val profile = PlayerProfile(
            activeZordId = activeZordId,
            squadIds = listOf("mmpr_red", "mmpr_white", "mmpr_blue"),
        )
        val ownedZords = listOf(
            OwnedZord(
                zordId = EarthPrimeActThreeCatalog.ASTRO_MEGASHIP_ZORD_ID,
                unlocked = true,
                level = 28L,
                stars = 3L,
                selectedFormId = selectedFormId,
            ),
        )
        EarthPrimeCampaignCatalog.setZordOptionForMission(
            EarthPrimeActThreeCatalog.ACT_3_M1,
            zordOption,
        )
        vm.startMissionBattle(
            mission = act3M1!!.toMissionDef(),
            profile = profile,
            ownedRangers = emptyList(),
            ownedZords = ownedZords,
            difficulty = StoryDifficulty.NORMAL,
            zordOptionOverride = zordOption,
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            val state by vm.battleState.collectAsState()
            val activeBattle = state
            if (activeBattle != null) {
                RangerSagaTheme {
                    ActiveCombatScreen(
                        state = activeBattle,
                        turnQueue = vm.computeTurnOrderQueue(activeBattle),
                        onSelectEnemy = vm::selectEnemyTarget,
                        onSelectAlly = vm::selectAllyTarget,
                        onRangerMove = vm::performRangerMove,
                        onRangerAttack = vm::performRangerAttack,
                        onWeaponAbility = vm::performWeaponAbility,
                        onRangerUltimate = vm::performRangerUltimate,
                        onUnleashCombo = vm::unleashComboAttack,
                        onUnleashComboById = vm::unleashComboById,
                        onCallZordStrike = vm::callPvpZordStrike,
                        onTriggerModeChange = vm::performModeChange,
                        onZordAttack = vm::performZordAttack,
                        onZordAction = vm::performZordAction,
                        onActivateZordArenaObject = vm::activateZordArenaObject,
                        onSelectActiveZordAlly = vm::selectActiveZordAlly,
                        onTriggerZordFusion = vm::triggerZordFusion,
                        onSeparateFusedZord = { vm.separateFusedZord(false) },
                        onPerformMultiZordCombo = vm::performMultiZordCombo,
                        onPerformMultiZordComboById = vm::performMultiZordComboById,
                        onDeployCarrierZord = vm::deployCarrierZord,
                        onRetreatCarrierDeployedZord = vm::retreatCarrierDeployedZord,
                        onPerformCarrierAssistedUltimate = vm::performCarrierAssistedUltimate,
                        onDismissWeaknessNotification = vm::dismissWeaknessNotification,
                        onToggleAuto = vm::toggleAutoBattle,
                        onCycleCombatSpeed = vm::cycleCombatSpeed,
                        onTurnTimeout = vm::performTimeoutDefaultAction,
                        onExitBattle = {},
                    )
                }
            }
        }

        // Render initial frames
        pumpFramesAndCoroutines(steps = 12, stepMs = 16L)
        composeRule.onNodeWithTag("zord_cockpit_hud").assertIsDisplayed()
        val hasPhysical = composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("zord_physical_button")).fetchSemanticsNodes().isNotEmpty()
        val attackTag = if (hasPhysical) "zord_physical_button" else "zord_primary_button"
        composeRule.onNodeWithTag(attackTag).assertIsDisplayed()

        // Perform 1st attack!
        composeRule.onNodeWithTag(attackTag).performClick()

        // Pump compose frames + coroutine scheduler + main looper across player attack, VFX window, enemy turn, and return to player turn
        pumpFramesAndCoroutines(steps = 220, stepMs = 32L)

        val postTurn = vm.battleState.value
        assertNotNull(postTurn)
        assertTrue("Battle log should record first attack and enemy response: ${postTurn!!.combatLog}", postTurn.combatLog.size >= 2)
        assertTrue("Should advance to turn >= 2 or complete battle cleanly; turn=${postTurn.turnNumber}, result=${postTurn.result}", postTurn.turnNumber >= 2 || postTurn.result != null)

        if (playToFinish) {
            var guard = 0
            while (vm.battleState.value?.result == null && guard < 24) {
                guard++
                val cur = vm.battleState.value ?: break
                if (cur.isPlayerTurn && !cur.isAnimating) {
                    val isMega = cur.allies.firstOrNull()?.zordMoves?.any { it.actionKey == "physical" } == true
                    val finisherReady = composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("zord_finisher_button")).fetchSemanticsNodes().isNotEmpty() &&
                        (cur.allies.firstOrNull()?.ep ?: 0) >= 80
                    val sigReady = composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("zord_signature_button")).fetchSemanticsNodes().isNotEmpty() &&
                        (cur.allies.firstOrNull()?.ep ?: 0) >= 40
                    val nextTag = when {
                        isMega && finisherReady -> "zord_finisher_button"
                        !isMega && sigReady -> "zord_signature_button"
                        isMega && (cur.allies.firstOrNull()?.ep ?: 0) >= 40 && guard % 2 == 0 -> "zord_beam_button"
                        !isMega && (cur.allies.firstOrNull()?.ep ?: 0) >= 18 && guard % 2 == 0 -> "zord_secondary_button"
                        isMega -> "zord_physical_button"
                        else -> "zord_primary_button"
                    }
                    composeRule.onNodeWithTag(nextTag).performClick()
                }
                pumpFramesAndCoroutines(steps = 220, stepMs = 32L)
            }
            val finalState = vm.battleState.value
            assertNotNull(finalState)
            assertNotNull("Expected Act 3 Mission 1 battle to reach result cleanly", finalState!!.result)
        }
    }
}
