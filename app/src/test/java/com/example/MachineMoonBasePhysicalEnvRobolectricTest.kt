package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.example.combat.BattleMode
import com.example.combat.BattleState
import com.example.combat.BattlefieldBombState
import com.example.combat.CombatStageCanvas
import com.example.combat.MachineMoonBaseBossSystem
import com.example.model.GameCatalog
import com.example.model.MachineMoonBaseEnvironmentEngine
import com.example.model.MachineMoonBaseEnvironmentalCatalog
import com.example.model.PlayerProfile
import com.example.model.ZeoSignatureMechanic
import com.example.ui.components.RoomEnvironmentSceneryOverlay
import com.example.ui.theme.RangerSagaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MachineMoonBasePhysicalEnvRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val weekKey = "2026-W20"

    @Test
    fun explorationStage_twoTapPhysicalObjectSelectsThenOpensInteraction_andGoldMonitorReflectsPedestalState() {
        val sampleObj = MachineMoonBaseEnvironmentalCatalog.interactiveObjects.first()
        val f1Pedestal = MachineMoonBaseEnvironmentalCatalog.weaponPedestals.first { it.floorIndex == 1 }
        var openedObjId: String? = null
        var profileState by mutableStateOf(PlayerProfile())

        composeRule.setContent {
            var selectedKey by remember { mutableStateOf<String?>(null) }
            RangerSagaTheme {
                Box(modifier = Modifier.size(width = 400.dp, height = 340.dp)) {
                    RoomEnvironmentSceneryOverlay(
                        roomId = sampleObj.roomId,
                        profile = profileState,
                        isCombatLocked = false,
                        selectedSceneryKey = selectedKey,
                        weekKey = weekKey,
                        onSelectScenery = { selectedKey = it },
                        onOpenEnvObjectInteraction = { openedObjId = it.id },
                        onInspectEnvObject = {},
                        onOpenPedestal = {},
                        onInspectPedestal = {},
                        onOpenCipherConsole = {},
                        onOpenOptionalPuzzle = {},
                        onOpenZeoSanctum = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // Physical machinery canvas is rendered; contextual bar hidden prior to selection
        composeRule.onNodeWithTag("mmb_physical_room_machinery_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("env_selected_contextual_bar").assertDoesNotExist()
        composeRule.onNodeWithTag("pedestal_room_gold_zeo_monitor").assertDoesNotExist()

        // First tap selects the physical object and shows compact contextual bar
        composeRule.onNodeWithTag("env_obj_${sampleObj.id}").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("env_selected_contextual_bar").assertIsDisplayed()
        assertEquals(null, openedObjId)

        // Second tap operates/opens the selected physical object
        composeRule.onNodeWithTag("env_obj_${sampleObj.id}").performClick()
        composeRule.waitForIdle()
        assertEquals(sampleObj.id, openedObjId)

        // Verify pedestal room monitor & golden lighting appear ONLY when pedestal activated
        val placedKey = "${MachineMoonBaseEnvironmentEngine.KEY_PREFIX_PEDESTAL_PLACED}${f1Pedestal.id}"
        composeRule.runOnIdle {
            profileState = profileState.copy(
                gridDungeonWeeklyClearedRooms = mapOf(placedKey to weekKey),
            )
        }
        composeRule.waitForIdle()
        if (sampleObj.roomId == f1Pedestal.roomId) {
            composeRule.onNodeWithTag("pedestal_room_golden_lighting").assertIsDisplayed()
            composeRule.onNodeWithTag("pedestal_room_gold_zeo_monitor").assertIsDisplayed()
        }
    }

    @Test
    fun combatStage_directTapOnPhysicalBossMechanismAndToyBombTriggersAuthoritativeCallbacks() {
        val mondoState = MachineMoonBaseBossSystem.initializeBossState(
            bossId = "king_mondo",
            roomId = "M6_B2",
            floorNumber = 6,
            allies = emptyList(),
        )!!
        val firstCond = mondoState.activePhase.requiredConditions.first()
        val bomb = BattlefieldBombState(
            id = "toy_bomb_stage_1",
            ownerEnemyId = "boss_sprocket",
            name = "Clockwork Toy Bomb",
            fuseTurnsRemaining = 2,
            supportsRedirect = true,
        )
        val state = BattleState(
            mode = BattleMode.GRID_DUNGEON,
            title = "King Mondo — Throne Citadel",
            inZordPhase = false,
            allies = emptyList(),
            enemies = emptyList(),
            activeCombo = GameCatalog.comboAttacks.first(),
            isPlayerTurn = true,
            isAnimating = false,
            dungeonFloorNumber = 6,
            dungeonRoomId = "M6_B2",
            machineBossState = mondoState,
            activeBombs = listOf(bomb),
        )

        var triggeredCondId: String? = null
        var triggeredMech: ZeoSignatureMechanic? = null
        var redirectedBomb: Boolean? = null

        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(width = 400.dp, height = 360.dp)) {
                    CombatStageCanvas(
                        state = state,
                        onSelectEnemy = {},
                        onTriggerBossMechanic = { cid, zm, _ ->
                            triggeredCondId = cid
                            triggeredMech = zm
                        },
                        onCounterBattleBomb = { redirect ->
                            redirectedBomb = redirect
                        },
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // First tap on physical boss arena mechanism selects it & shows contextual Engage bar
        composeRule.onNodeWithTag("stage_boss_mech_${firstCond.id}").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stage_boss_mech_context_bar").assertIsDisplayed()

        // Engaging triggers authoritative callback with exact conditionId & ZeoSignatureMechanic
        composeRule.onNodeWithTag("stage_boss_mech_engage_btn").performClick()
        composeRule.waitForIdle()
        assertEquals(firstCond.id, triggeredCondId)
        assertEquals(firstCond.zeoMechanic, triggeredMech)

        // Direct tap on physical Clockwork Toy Bomb reveals Defuse / Redirect popover
        composeRule.onNodeWithTag("stage_battle_bomb_${bomb.id}").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stage_bomb_context_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("stage_bomb_redirect_btn").performClick()
        composeRule.waitForIdle()
        assertTrue("Redirect button must invoke onCounterBattleBomb(true)", redirectedBomb == true)
    }

    @Test
    fun explorationStage_responsivePortraitHeightSupportsLongPressInspectAndSuppressesDuringCombat() {
        val sampleObj = MachineMoonBaseEnvironmentalCatalog.interactiveObjects.first()
        var inspectedObjId: String? = null
        var openedObjId: String? = null
        var combatLocked by mutableStateOf(false)

        composeRule.setContent {
            var selectedKey by remember { mutableStateOf<String?>(null) }
            RangerSagaTheme {
                Box(modifier = Modifier.size(width = 392.dp, height = 238.dp)) {
                    RoomEnvironmentSceneryOverlay(
                        roomId = sampleObj.roomId,
                        profile = PlayerProfile(),
                        isCombatLocked = combatLocked,
                        selectedSceneryKey = selectedKey,
                        weekKey = weekKey,
                        onSelectScenery = { selectedKey = it },
                        onOpenEnvObjectInteraction = { openedObjId = it.id },
                        onInspectEnvObject = { inspectedObjId = it.id },
                        onOpenPedestal = {},
                        onInspectPedestal = {},
                        onOpenCipherConsole = {},
                        onOpenOptionalPuzzle = {},
                        onOpenZeoSanctum = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // Press-and-hold triggers non-committal inspection without opening/operating the object
        composeRule.onNodeWithTag("env_obj_${sampleObj.id}").assertIsDisplayed()
        composeRule.onNodeWithTag("env_obj_${sampleObj.id}")
            .performTouchInput { longClick() }
        composeRule.waitForIdle()
        assertEquals(sampleObj.id, inspectedObjId)
        assertEquals(null, openedObjId)

        // During active combat lock, exploration hitboxes are suppressed while physical artwork stays rendered
        composeRule.runOnIdle { combatLocked = true }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mmb_physical_room_machinery_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("env_obj_${sampleObj.id}").assertDoesNotExist()
    }
}
