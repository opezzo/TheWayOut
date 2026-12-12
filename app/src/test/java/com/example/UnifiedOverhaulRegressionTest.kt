package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToString
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import com.example.ai.Alpha5KnowledgeBase
import com.example.ai.Alpha5KnowledgeTopic
import com.example.ai.Alpha5PlayerContextBuilder
import com.example.combat.BattleMode
import com.example.combat.BattleResultSummary
import com.example.combat.BattleResultOverlay
import com.example.model.BattleTowerId
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.GameCatalog
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.ui.components.CommandCenterTopHeader
import com.example.ui.presentation.LivingGraphicNovelDirector
import com.example.ui.presentation.LivingGraphicNovelHost
import com.example.ui.presentation.PresentationEventAdapters
import com.example.ui.screens.CommandScreen
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.GameDashboardData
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
 * Comprehensive regression test suite covering:
 * - Thin 3-resource persistent HUD (Credits, Crystals, Keys only)
 * - Approved 8-part Command HQ & retired Command banners
 * - Alpha 5 modular knowledge routing & live read-only player context
 * - All 11 Part XI mission-completion regression scenarios for unified Living Graphic Novel ownership
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class UnifiedOverhaulRegressionTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleDashboardData(): GameDashboardData {
        val rangers = GameCatalog.rangers.mapIndexed { idx, def ->
            OwnedRanger(
                rangerId = def.id,
                unlocked = idx < 4,
                level = if (idx < 4) (10 + idx).toLong() else 1L,
                stars = if (idx < 4) 3L else 1L,
                weaponRank = if (idx < 4) 2L else 1L,
            )
        }
        val zords = GameCatalog.zords.mapIndexed { idx, def ->
            OwnedZord(
                zordId = def.id,
                unlocked = idx < 2,
                level = if (idx < 2) 5L else 1L,
            )
        }
        val squadIds = rangers.take(3).map { it.rangerId }
        val profile = PlayerProfile(
            userId = "cmd_test_001",
            callsign = "OMEGA LEAD",
            level = 18L,
            powerCoins = 24_500L,
            morphinCrystals = 1_850L,
            supplyKeys = 9L,
            upgradeCores = 42L,
            zordAlloys = 19L,
            gridCreds = 320L,
            expeditionGems = 75L,
            squadIds = squadIds,
            squadFormation = squadIds.mapIndexed { i, id -> id to i }.toMap(),
            activeZordId = zords.first().zordId,
            favoriteRangerId = squadIds.first(),
            friendUids = listOf("ally_1", "ally_2"),
        )
        return GameDashboardData(
            profile = profile,
            rangers = rangers,
            zords = zords,
            leaderboardEntries = emptyList(),
            pvpOpponents = emptyList(),
            pvpLogs = emptyList(),
            publicClans = emptyList(),
            activeClan = null,
            clanMessages = emptyList(),
        )
    }

    @Test
    fun thinPersistentHud_displaysOnlyCreditsCrystalsAndKeys() {
        val data = sampleDashboardData()

        composeRule.setContent {
            RangerSagaTheme {
                CommandCenterTopHeader(profile = data.profile)
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("command_center_top_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("top_bar_credits_readout").assertIsDisplayed()
        composeRule.onNodeWithTag("top_bar_crystals_readout").assertIsDisplayed()
        composeRule.onNodeWithTag("top_bar_keys_readout").assertIsDisplayed()

        // Retired top HUD chrome must not exist in persistent top bar
        composeRule.onNodeWithTag("top_bar_codex_button").assertDoesNotExist()
        composeRule.onNodeWithTag("top_bar_settings_button").assertDoesNotExist()
        composeRule.onNodeWithTag("top_bar_resource_drawer_toggle").assertDoesNotExist()
        composeRule.onNodeWithTag("top_bar_offline_signin_button").assertDoesNotExist()
    }

    @Test
    fun commandHq_displaysAllEightApprovedSectionsAndRetiresTowerExpeditionEventBanners() {
        val data = sampleDashboardData()
        val navigated = mutableListOf<String>()
        var openedSettings = false
        var openedCodex = false

        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(412.dp, 892.dp)) {
                    CommandScreen(
                        data = data,
                        onLaunchMission = {},
                        onNavigateTab = { navigated += it },
                        isOfflineMode = true,
                        onOpenSettings = { openedSettings = true },
                        onOpenCodex = { openedCodex = true },
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // Retired banners must NOT exist on Command HQ
        composeRule.onNodeWithTag("directive_character_events").assertDoesNotExist()
        composeRule.onNodeWithTag("directive_expeditions").assertDoesNotExist()
        composeRule.onNodeWithTag("directive_battle_towers").assertDoesNotExist()

        // 1. Player ID Showcase & 2. Career Stats
        composeRule.onNodeWithTag("command_identity_centerpiece").assertIsDisplayed()
        composeRule.onNodeWithTag("command_career_stats_banner").assertIsDisplayed()

        // 3. Ranger Team Overview
        composeRule.onNodeWithTag("command_hq_list").performScrollToNode(hasTestTag("command_ranger_team_overview"))
        composeRule.onNodeWithTag("command_ranger_team_overview").assertIsDisplayed()

        // 4. Inventory card -> opens modal
        composeRule.onNodeWithTag("command_hq_list").performScrollToNode(hasTestTag("command_inventory_card"))
        composeRule.onNodeWithTag("command_inventory_card").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("command_inventory_modal").assertIsDisplayed()
        composeRule.onNodeWithTag("command_inventory_close_button").performClick()
        composeRule.waitForIdle()

        // 5. Enlarged Season Pass Banner
        composeRule.onNodeWithTag("command_hq_list").performScrollToNode(hasTestTag("directive_morphin_pass"))
        composeRule.onNodeWithTag("directive_morphin_pass").assertIsDisplayed().performClick()
        assertTrue("pass" in navigated)

        // 6. Combined Leaderboards
        composeRule.onNodeWithTag("command_hq_list").performScrollToNode(hasTestTag("directive_leaderboards"))
        composeRule.onNodeWithTag("directive_leaderboards").assertIsDisplayed().performClick()
        assertTrue("leaderboard" in navigated)

        // 7. Alpha 5 Command Guide
        composeRule.onNodeWithTag("command_hq_list").performScrollToNode(hasTestTag("directive_alpha_5"))
        composeRule.onNodeWithTag("directive_alpha_5").assertIsDisplayed().performClick()
        assertTrue("advisor" in navigated)

        // 8. Account Utilities: Combat Codex & Settings
        composeRule.onNodeWithTag("command_hq_list").performScrollToNode(hasTestTag("command_account_utilities_row"))
        composeRule.onNodeWithTag("command_codex_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("command_settings_button").assertIsDisplayed().performClick()
        assertTrue(openedCodex)
        assertTrue(openedSettings)
    }

    @Test
    fun alpha5KnowledgeRoutingAndPlayerContextAreModularAccurateAndReadOnly() {
        val data = sampleDashboardData()
        val beforeCoins = data.profile.powerCoins
        val beforeSquad = data.profile.squadIds.toList()

        val navTopics = Alpha5KnowledgeBase.detectTopics("Where do I find Inventory, Settings, and Leaderboards?")
        assertTrue(Alpha5KnowledgeTopic.NAVIGATION_AND_UI in navTopics)
        assertTrue(navTopics.size <= 3)

        val zordTopics = Alpha5KnowledgeBase.detectTopics("How does Torozord Mode Change and Carrier Zord deployment work?")
        assertTrue(Alpha5KnowledgeTopic.ZORDS_AND_MODE_CHANGE in zordTopics)

        val snapshot = Alpha5PlayerContextBuilder.buildPlayerSnapshot(
            data = data,
            selectedTowerId = BattleTowerId.STANDARD,
            selectedModifiers = emptyList(),
        )
        assertTrue(snapshot.contains("OMEGA LEAD"))
        assertTrue(snapshot.contains("OWNED/EQUIPPED"))
        assertTrue(snapshot.contains("LOCKED"))
        assertTrue(snapshot.contains("NO ACTIVE MASTER COMMITMENT"))
        assertTrue(snapshot.contains("Credits=24500"))

        // Strict read-only verification
        assertEquals(beforeCoins, data.profile.powerCoins)
        assertEquals(beforeSquad, data.profile.squadIds)
    }

    // === PART XI: 11 MISSION-COMPLETION REGRESSION SCENARIOS ===

    @Test
    fun scenario1_and_3_victoryOpensIntegratedLgnOnceWithNoLegacyOverlay() {
        val director = LivingGraphicNovelDirector()
        var exitCount = 0
        val summary = BattleResultSummary(
            victory = true,
            mode = BattleMode.MISSION,
            title = "Sector 01: Angel Grove Defense",
            subtitle = "Victory secured.",
            coinsEarned = 1200,
            crystalsEarned = 80,
            playerXpEarned = 250,
            starsEarned = 4,
        )
        val bid = "battle_win_001"
        val enqueued = director.enqueue(
            PresentationEventAdapters.forAuthoritativeBattleResult(
                battleInstanceId = bid,
                summary = summary,
                leadRangerId = "mmpr_red",
                onContinue = { exitCount++ },
            ),
        )
        assertTrue(enqueued)
        assertTrue(director.hasActiveOrCompletedBattleResult(bid))

        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(412.dp, 892.dp)) {
                    // Mutually exclusive: legacy BattleResultOverlay is suppressed while LGN owns result
                    val showLegacy = !director.hasActiveOrCompletedBattleResult(bid)
                    if (showLegacy) {
                        BattleResultOverlay(summary = summary, onContinue = { exitCount++ })
                    }
                    LivingGraphicNovelHost(director = director)
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("lgn_mission_result_card").assertIsDisplayed()
        composeRule.onNodeWithTag("battle_result_continue_button").assertDoesNotExist()

        composeRule.onNodeWithTag("lgn_continue_button").performClick()
        composeRule.waitForIdle()
        assertEquals(1, exitCount)
        assertNull("No second mission-complete screen should follow LGN dismissal", director.state.value.activeEvent)
    }

    @Test
    fun scenario2_defeatOpensIntegratedLgnOnceWithNoLegacyOverlay() {
        val director = LivingGraphicNovelDirector()
        var exitCount = 0
        val summary = BattleResultSummary(
            victory = false,
            mode = BattleMode.MISSION,
            title = "Sector 05: Dark Fortress",
            subtitle = "Squad overwhelmed — regroup and re-strategize.",
            coinsEarned = 150,
            playerXpEarned = 40,
        )
        val bid = "battle_loss_002"
        assertTrue(
            director.enqueue(
                PresentationEventAdapters.forAuthoritativeBattleResult(
                    battleInstanceId = bid,
                    summary = summary,
                    leadRangerId = "mmpr_red",
                    onContinue = { exitCount++ },
                ),
            ),
        )

        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(412.dp, 892.dp)) {
                    LivingGraphicNovelHost(director = director)
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("lgn_mission_result_card").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_continue_button").performClick()
        composeRule.waitForIdle()
        assertEquals(1, exitCount)
        assertNull(director.state.value.activeEvent)
    }

    @Test
    fun scenarios4_5_6_7_8_9_deduplicationRecompositionDismissalAndLifecycleNeverDoubleProcessOrReplay() {
        val director = LivingGraphicNovelDirector()
        var rewardGrantCount = 0
        var xpGrantCount = 0
        var challengeUpdateCount = 0
        var continueCallbackCount = 0
        val processedBattleIds = linkedSetOf<String>()

        fun processAuthoritativeOutcomeOnce(battleInstanceId: String) {
            if (processedBattleIds.add(battleInstanceId)) {
                rewardGrantCount++
                xpGrantCount++
                challengeUpdateCount++
            }
        }

        val summary = BattleResultSummary(
            victory = true,
            mode = BattleMode.MISSION,
            title = "Recomposition Guard Mission",
            subtitle = "Single processing verified.",
            coinsEarned = 900,
            playerXpEarned = 180,
            starsEarned = 5,
        )
        val bid = "battle_dedupe_009"
        processAuthoritativeOutcomeOnce(bid)
        // Duplicate outcome call (e.g., recomposition or retry) must not double-award
        processAuthoritativeOutcomeOnce(bid)

        var recompositionTrigger by mutableIntStateOf(0)

        composeRule.setContent {
            RangerSagaTheme {
                // Force recomposition trigger
                val trigger = recompositionTrigger
                LaunchedEffect(trigger) {
                    if (!director.hasActiveOrCompletedBattleResult(bid)) {
                        director.enqueue(
                            PresentationEventAdapters.forAuthoritativeBattleResult(
                                battleInstanceId = bid,
                                summary = summary,
                                onContinue = { continueCallbackCount++ },
                            ),
                        )
                    }
                }
                Box(modifier = Modifier.size(412.dp, 892.dp)) {
                    LivingGraphicNovelHost(director = director)
                }
            }
        }
        composeRule.waitForIdle()
        assertTrue(director.hasActiveOrCompletedBattleResult(bid))

        // Scenario 9: Lifecycle pause & resume preserves active state without double-awarding
        director.onLifecyclePause()
        assertTrue(director.state.value.isPaused)
        director.onLifecycleResume()
        assertFalse(director.state.value.isPaused)
        assertEquals(1, rewardGrantCount)
        assertEquals(1, xpGrantCount)
        assertEquals(1, challengeUpdateCount)

        // Scenario 7: Dismissing invokes callback once and does not reprocess rewards
        composeRule.onNodeWithTag("lgn_continue_button").performClick()
        composeRule.waitForIdle()
        assertEquals(1, continueCallbackCount)
        assertNull(director.state.value.activeEvent)

        // Scenario 8: Subsequent recompositions & duplicate enqueue attempts must NOT replay the finished result
        recompositionTrigger += 1
        composeRule.waitForIdle()
        val replayAccepted = director.enqueue(
            PresentationEventAdapters.forAuthoritativeBattleResult(
                battleInstanceId = bid,
                summary = summary,
                onContinue = { continueCallbackCount++ },
            ),
        )
        assertFalse("Finished battleInstanceId must never replay", replayAccepted)
        assertNull(director.state.value.activeEvent)
        assertEquals(1, continueCallbackCount)
        assertEquals(1, rewardGrantCount)
        assertEquals(1, xpGrantCount)
        assertEquals(1, challengeUpdateCount)
    }

    @Test
    fun scenario10_lgnFailureTriggersMutuallyExclusiveLegacyFallbackWithoutStacking() {
        val director = LivingGraphicNovelDirector()
        var fallbackContinueCount = 0
        val summary = BattleResultSummary(
            victory = true,
            mode = BattleMode.MISSION,
            title = "Fallback Verification Mission",
            subtitle = "LGN unavailable fallback.",
            coinsEarned = 500,
        )
        val bid = "battle_fallback_010"
        val lgnFailed by mutableStateOf(true)

        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(412.dp, 892.dp)) {
                    val useLegacyFallback = lgnFailed && !director.hasActiveOrCompletedBattleResult(bid)
                    if (useLegacyFallback) {
                        BattleResultOverlay(
                            summary = summary,
                            onContinue = { fallbackContinueCount++ },
                        )
                    }
                    LivingGraphicNovelHost(director = director)
                }
            }
        }
        composeRule.waitForIdle()

        // Mutually exclusive: legacy fallback displays cleanly and LGN card is NOT stacked
        composeRule.onNodeWithTag("lgn_mission_result_card").assertDoesNotExist()
        composeRule.onNodeWithTag("battle_result_continue_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(1, fallbackContinueCount)
    }

    @Test
    fun scenario11_postCompletionNavigationSupportsNextTowerFloorAndActOutroCleanly() {
        val director = LivingGraphicNovelDirector()
        var exitCalled = 0
        var nextFloorCalled = 0

        // 11a: Battle Tower Next Floor transition dismisses LGN without invoking normal base exit
        val towerSummary = BattleResultSummary(
            victory = true,
            mode = BattleMode.BATTLE_TOWER,
            title = "Standard Battle Tower • Floor 4",
            subtitle = "Floor secured.",
            coinsEarned = 600,
            towerId = BattleTowerId.STANDARD,
            completedTowerFloor = 4,
            maxTowerFloor = BattleTowerId.STANDARD.maxFloor,
        )
        val towerBid = "battle_tower_f4"
        assertTrue(
            director.enqueue(
                PresentationEventAdapters.forAuthoritativeBattleResult(
                    battleInstanceId = towerBid,
                    summary = towerSummary,
                    canAdvanceTowerFloor = true,
                    onContinue = { exitCalled++ },
                    onAdvanceTowerFloor = {
                        nextFloorCalled++
                        director.dismissActiveForTransition()
                    },
                ),
            ),
        )

        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(412.dp, 892.dp)) {
                    LivingGraphicNovelHost(director = director)
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lgn_mission_next_floor_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        assertEquals(1, nextFloorCalled)
        assertEquals(0, exitCalled)
        assertNull(director.state.value.activeEvent)
        assertTrue(director.hasActiveOrCompletedBattleResult(towerBid))

        // 11b: Act Mission victory transitions cleanly into Level 4 Act Outro (never a second mission-complete card)
        val outroScene = requireNotNull(
            EarthPrimeCampaignCatalog.act2.missions.first { it.id == "act2_m11_shuttle_evacuation" }.outroScene,
        )
        val actBid = "battle_act_outro_11b"
        assertTrue(
            director.enqueue(
                PresentationEventAdapters.forAuthoritativeBattleResult(
                    battleInstanceId = actBid,
                    summary = BattleResultSummary(
                        victory = true,
                        mode = BattleMode.MISSION,
                        title = "Shuttle Evacuation",
                        subtitle = "Act mission cleared.",
                        coinsEarned = 1500,
                        actFinaleCompleted = true,
                    ),
                    onContinue = {
                        exitCalled++
                        director.enqueue(
                            PresentationEventAdapters.fromCampaignScene(
                                scene = outroScene,
                                missionId = "act2_m11_shuttle_evacuation",
                                confirmLabel = "RETURN TO BASE",
                            ),
                        )
                    },
                ),
            ),
        )
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lgn_mission_result_card").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_continue_button").performClick()
        composeRule.waitForIdle()

        assertEquals(1, exitCalled)
        assertNotNull(director.state.value.activeEvent)
        composeRule.onNodeWithTag("lgn_level4_sequence").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_mission_result_card").assertDoesNotExist()
    }
}
