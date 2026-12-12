package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import com.example.combat.ActiveStatus
import com.example.combat.WeaknessDiscoveryNotification
import com.example.combat.ZordCommandDeck
import com.example.model.GameCatalog
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.StatusEffectRegistry
import com.example.model.StatusEffectType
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
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class CombatOverhaulRobolectricUiTest {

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

    private fun buildZordBattleState(zordId: String) = CombatViewModel().apply {
        val mission = GameCatalog.missions.first { it.isZordMission }
        startMissionBattle(
            mission = mission,
            profile = PlayerProfile(activeZordId = zordId, squadIds = listOf("mmpr_red", "mmpr_white", "mmpr_blue")),
            ownedRangers = emptyList(),
            ownedZords = listOf(OwnedZord(zordId = zordId, unlocked = true, level = 20L)),
            difficulty = StoryDifficulty.NORMAL,
        )
    }.battleState.value!!

    @Test
    fun individualZordCockpitShowsThreeMovesAndZeroAdvanceTelegraphOrStanceSwitcher() {
        val state = buildZordBattleState("zord_white_falcon")

        composeRule.setContent {
            RangerSagaTheme {
                ZordCommandDeck(state = state)
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("zord_cockpit_hud").assertIsDisplayed()
        composeRule.onNodeWithTag("zord_primary_button").assertIsDisplayed()
        composeRule.onNodeWithTag("zord_secondary_button").assertIsDisplayed()
        composeRule.onNodeWithTag("zord_signature_button").assertIsDisplayed()

        // No 4th move button, no separate behavior stance switcher, no advance enemy intent reveal
        composeRule.onNodeWithTag("zord_finisher_button").assertDoesNotExist()
        composeRule.onNodeWithTag("zord_behavior_assault").assertDoesNotExist()
        composeRule.onNodeWithTag("zord_behavior_guard").assertDoesNotExist()
        composeRule.onNodeWithText("NEXT:", substring = true).assertDoesNotExist()
    }

    @Test
    fun megazordCockpitShowsFourMovesAndOpensComponentTelemetryDialog() {
        val state = buildZordBattleState("zord_dino_megazord")

        composeRule.setContent {
            RangerSagaTheme {
                ZordCommandDeck(state = state)
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("zord_physical_button").assertIsDisplayed()
        composeRule.onNodeWithTag("zord_beam_button").assertIsDisplayed()
        composeRule.onNodeWithTag("zord_defense_button").assertIsDisplayed()
        composeRule.onNodeWithTag("zord_finisher_button").assertIsDisplayed()

        composeRule.onNodeWithTag("zord_component_status_strip").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("component_impairment_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("component_impairment_close_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("component_impairment_dialog").assertDoesNotExist()
    }

    @Test
    fun statusBadgeOpensStatusInspectorDialogAndWeaknessBannerDismissesCleanly() {
        val base = buildZordBattleState("zord_dino_megazord")
        val allyWithBurn = base.allies.first().copy(
            statuses = listOf(ActiveStatus(StatusEffectType.BURN, turnsRemaining = 2, stacks = 2)),
        )
        val bannerNotif = WeaknessDiscoveryNotification(
            id = 42L,
            enemyKey = "goldar",
            enemyName = "Goldar",
            weakness = StatusEffectType.BURN,
            message = "Goldar: Weak to Burn!",
        )
        val richState = base.copy(
            allies = listOf(allyWithBurn),
            weaknessNotifications = listOf(bannerNotif),
        )

        var dismissedId: Long? = null
        composeRule.setContent {
            RangerSagaTheme {
                ActiveCombatScreen(
                    state = richState,
                    turnQueue = emptyList(),
                    onSelectEnemy = {},
                    onRangerAttack = {},
                    onUnleashCombo = {},
                    onCallZordStrike = {},
                    onZordAttack = {},
                    onDismissWeaknessNotification = { dismissedId = it },
                    onToggleAuto = {},
                    onTurnTimeout = {},
                    onExitBattle = {},
                )
            }
        }
        composeRule.waitForIdle()

        // 1. Weakness notification banner displays and dispatches dismiss ID
        composeRule.onNodeWithTag("weakness_discovery_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("weakness_banner_dismiss_button").performClick()
        composeRule.waitForIdle()
        assertEquals(42L, dismissedId)

        // 2. Tapping status chip opens StatusInspectorDialog with StatusEffectRegistry mechanics
        composeRule.onNodeWithTag("zord_status_chip_burn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("status_inspector_dialog").assertIsDisplayed()
        val burnSpec = StatusEffectRegistry.specFor(StatusEffectType.BURN)
        composeRule.onNodeWithText(burnSpec.potencySummary).assertIsDisplayed()
        composeRule.onNodeWithTag("status_inspector_close_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("status_inspector_dialog").assertDoesNotExist()
    }

    @Test
    fun battleTimerPausesWhileViewingMoveInformationAndResumesWhenClosed() {
        val state = buildZordBattleState("zord_dino_megazord")
        var timeoutCount = 0

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            RangerSagaTheme {
                ActiveCombatScreen(
                    state = state,
                    turnQueue = emptyList(),
                    onSelectEnemy = {},
                    onRangerAttack = {},
                    onUnleashCombo = {},
                    onCallZordStrike = {},
                    onZordAttack = {},
                    onToggleAuto = {},
                    onTurnTimeout = { timeoutCount++ },
                    onExitBattle = {},
                    turnDurationSeconds = 3,
                )
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        // Let 1 second elapse (2 seconds left on the 3s turn timer)
        composeRule.mainClock.advanceTimeBy(1000L)
        assertEquals(0, timeoutCount)

        // Long-press a move button to view move information
        composeRule.onNodeWithTag("zord_physical_button").performSemanticsAction(
            androidx.compose.ui.semantics.SemanticsActions.OnLongClick,
        )
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag("combat_move_inspect_dialog").assertIsDisplayed()

        // Advance 5 full seconds while move info menu is open -> timer is paused, so timeout must NOT fire
        composeRule.mainClock.advanceTimeBy(5000L)
        assertEquals(0, timeoutCount)

        // Close move info menu -> timer resumes from ~2 seconds remaining
        composeRule.onNodeWithTag("move_inspect_dismiss_button").performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag("combat_move_inspect_dialog").assertDoesNotExist()

        // Advance 1 second (1 second still left) -> still not timed out
        composeRule.mainClock.advanceTimeBy(1000L)
        assertEquals(0, timeoutCount)

        // Advance remaining 1.2 seconds -> timer finishes and triggers timeout
        composeRule.mainClock.advanceTimeBy(1200L)
        assertEquals(1, timeoutCount)
    }

    @Test
    fun battleTimerPausesWhileEnemyIntelMenuIsOpenAndResumesWhenClosed() {
        val vm = CombatViewModel()
        val mission = GameCatalog.missions.first { !it.isZordMission }
        vm.startMissionBattle(
            mission = mission,
            profile = PlayerProfile(squadIds = listOf("mmpr_red", "mmpr_white", "mmpr_blue")),
            ownedRangers = emptyList(),
            ownedZords = emptyList(),
            difficulty = StoryDifficulty.NORMAL,
        )
        val state = vm.battleState.value!!
        var timeoutCount = 0

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            RangerSagaTheme {
                ActiveCombatScreen(
                    state = state,
                    turnQueue = emptyList(),
                    onSelectEnemy = {},
                    onRangerAttack = {},
                    onUnleashCombo = {},
                    onCallZordStrike = {},
                    onZordAttack = {},
                    onToggleAuto = {},
                    onTurnTimeout = { timeoutCount++ },
                    onExitBattle = {},
                    turnDurationSeconds = 3,
                )
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        // Let 1 second elapse (2 seconds left on the 3s turn timer)
        composeRule.mainClock.advanceTimeBy(1000L)
        assertEquals(0, timeoutCount)

        // Open Enemy Tactical Intel menu -> timer pauses
        composeRule.onNodeWithTag("battle_enemy_intel_button").performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag("enemy_tactical_intel_dialog").assertIsDisplayed()

        // Advance 5 full seconds while intel menu is open -> timer is paused, timeout must NOT fire
        composeRule.mainClock.advanceTimeBy(5000L)
        assertEquals(0, timeoutCount)

        // Close Enemy Tactical Intel menu -> timer resumes from ~2 seconds remaining
        composeRule.onNodeWithTag("enemy_intel_close_button").performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag("enemy_tactical_intel_dialog").assertDoesNotExist()

        // Advance 1 second (1 second still left) -> still not timed out
        composeRule.mainClock.advanceTimeBy(1000L)
        assertEquals(0, timeoutCount)

        // Advance remaining 1.2 seconds -> timer finishes and triggers timeout
        composeRule.mainClock.advanceTimeBy(1200L)
        assertEquals(1, timeoutCount)
    }

    @Test
    fun compactTurnOrderRailDisplaysNowBeforeNextRightToLeftAndClearsPopupsBeneath() {
        val vm = CombatViewModel()
        val mission = GameCatalog.missions.first { !it.isZordMission }
        vm.startMissionBattle(
            mission = mission,
            profile = PlayerProfile(squadIds = listOf("mmpr_red", "mmpr_white", "mmpr_blue")),
            ownedRangers = emptyList(),
            ownedZords = emptyList(),
            difficulty = StoryDifficulty.NORMAL,
        )
        val base = vm.battleState.value!!
        val richState = base.copy(
            weaknessNotifications = listOf(
                WeaknessDiscoveryNotification(
                    id = 99L,
                    enemyKey = base.enemies.first().id,
                    enemyName = base.enemies.first().name,
                    weakness = StatusEffectType.BURN,
                    message = "${base.enemies.first().name}: Weak to Burn!",
                ),
            ),
        )
        val queue = vm.computeTurnOrderQueue(richState)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            RangerSagaTheme {
                ActiveCombatScreen(
                    state = richState,
                    turnQueue = queue,
                    onSelectEnemy = {},
                    onRangerAttack = {},
                    onUnleashCombo = {},
                    onCallZordStrike = {},
                    onZordAttack = {},
                    onToggleAuto = {},
                    onTurnTimeout = {},
                    onExitBattle = {},
                )
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.mainClock.advanceTimeBy(100L)

        composeRule.onNodeWithTag("turn_indicator_system").assertIsDisplayed()
        composeRule.onNodeWithTag("turn_queue_rail").assertIsDisplayed()
        composeRule.onNodeWithTag("turn_slot_now").assertIsDisplayed()
        composeRule.onNodeWithTag("turn_slot_next").assertIsDisplayed()
        composeRule.onNodeWithTag("weakness_discovery_banner").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("${queue[0].name} acting now").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("${queue[1].name} next turn").assertIsDisplayed()

        val turnBarBounds = composeRule.onNodeWithTag("turn_indicator_system").getUnclippedBoundsInRoot()
        val nowBounds = composeRule.onNodeWithTag("turn_slot_now").getUnclippedBoundsInRoot()
        val nextBounds = composeRule.onNodeWithTag("turn_slot_next").getUnclippedBoundsInRoot()
        val bannerBounds = composeRule.onNodeWithTag("weakness_discovery_banner").getUnclippedBoundsInRoot()

        val railBounds = composeRule.onNodeWithTag("turn_queue_rail").getUnclippedBoundsInRoot()
        val turnBarHeight = turnBarBounds.bottom - turnBarBounds.top
        val railHeight = railBounds.bottom - railBounds.top
        assert(turnBarHeight <= 42.dp) {
            "Expected compact single-line turn bar <= 42dp, was $turnBarHeight (rail=$railHeight, turnBar=$turnBarBounds, now=$nowBounds, banner=$bannerBounds)"
        }
        assert(nowBounds.left < nextBounds.left) { "NOW slot must lead to the left of NEXT slot for right-to-left slide" }
        assert(turnBarBounds.bottom <= bannerBounds.top) { "Turn order bar must clear weakness popup beneath it" }
    }
}
