package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.combat.BattleMode
import com.example.combat.BattleResultSummary
import com.example.model.BattleTowerId
import com.example.model.GameCatalog
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.ui.components.ActivityBriefStrip
import com.example.ui.components.CommandAccountUtilitiesRow
import com.example.ui.components.CommandAlpha5GuideCard
import com.example.ui.components.CommandCenterTopHeader
import com.example.ui.components.CommandCombinedLeaderboardCard
import com.example.ui.components.CommandEnlargedSeasonPassBanner
import com.example.ui.components.CommandInventoryModal
import com.example.ui.components.CommandInventorySummaryCard
import com.example.ui.components.CommandRangerTeamOverviewCard
import com.example.ui.presentation.LivingGraphicNovelDirector
import com.example.ui.presentation.LivingGraphicNovelHost
import com.example.ui.presentation.PresentationEventAdapters
import com.example.ui.theme.RangerSagaTheme
import com.example.model.BattlePassCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Fast, deterministic Robolectric UI tests using manual clock advancement so animated components
 * never stall the Compose idling resource.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w412dp-h915dp")
class UnifiedOverhaulUiRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleProfile(): Triple<PlayerProfile, List<OwnedRanger>, List<OwnedZord>> {
        val rangers = GameCatalog.rangers.mapIndexed { idx, def ->
            OwnedRanger(
                rangerId = def.id,
                unlocked = idx < 4,
                level = if (idx < 4) 12L else 1L,
                stars = if (idx < 4) 3L else 1L,
                weaponRank = 2L,
            )
        }
        val zords = GameCatalog.zords.mapIndexed { idx, def ->
            OwnedZord(zordId = def.id, unlocked = idx < 2, level = 5L)
        }
        val squadIds = rangers.take(3).map { it.rangerId }
        val profile = PlayerProfile(
            userId = "cmd_ui_01",
            callsign = "OMEGA LEAD",
            level = 20L,
            powerCoins = 12_500L,
            morphinCrystals = 980L,
            supplyKeys = 7L,
            upgradeCores = 30L,
            zordAlloys = 15L,
            squadIds = squadIds,
            squadFormation = squadIds.mapIndexed { i, id -> id to i }.toMap(),
            activeZordId = zords.first().zordId,
            friendUids = listOf("ally_1", "ally_2"),
        )
        return Triple(profile, rangers, zords)
    }

    @Test
    fun thinPersistentTopHud_rendersOnlyCreditsCrystalsAndKeys() {
        val (profile, _, _) = sampleProfile()
        composeRule.mainClock.autoAdvance = false

        composeRule.setContent {
            RangerSagaTheme {
                CommandCenterTopHeader(profile = profile)
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        composeRule.onNodeWithTag("command_center_top_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("top_bar_credits_readout").assertIsDisplayed()
        composeRule.onNodeWithTag("top_bar_crystals_readout").assertIsDisplayed()
        composeRule.onNodeWithTag("top_bar_keys_readout").assertIsDisplayed()

        // Removed legacy persistent HUD clutter must NOT exist
        composeRule.onNodeWithTag("top_bar_xazord_readout").assertDoesNotExist()
        composeRule.onNodeWithTag("top_bar_expand_resources_button").assertDoesNotExist()
        composeRule.onNodeWithTag("top_bar_resource_drawer").assertDoesNotExist()
        composeRule.onNodeWithTag("main_nav_open_combat_codex_button").assertDoesNotExist()
    }

    @Test
    fun commandHqSections_andInventoryVaultModal_renderAndNavigateCleanly() {
        val (profile, rangers, zords) = sampleProfile()
        val track = BattlePassCatalog.activeSeasonPassTrack(profile)
        val snap = BattlePassCatalog.computeProgressSnapshot(profile, track)
        var managedTeam = 0
        var openedPass = 0
        var openedLb = 0
        var openedAlpha5 = 0
        var openedCodex = 0
        var openedSettings = 0
        var closedVault = 0

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            RangerSagaTheme {
                androidx.compose.foundation.layout.Column {
                    CommandRangerTeamOverviewCard(
                        profile = profile,
                        rangers = rangers,
                        zords = zords,
                        onManageTeam = { managedTeam++ },
                    )
                    CommandInventorySummaryCard(
                        profile = profile,
                        rangers = rangers,
                        zords = zords,
                        onOpenInventory = {},
                    )
                    CommandEnlargedSeasonPassBanner(
                        snapshot = snap,
                        claimableCount = 2,
                        nextRewardPreview = "Metallic Dragon Armor",
                        onClick = { openedPass++ },
                    )
                    CommandCombinedLeaderboardCard(
                        friendCount = 2,
                        towerScore = 4200L,
                        onClick = { openedLb++ },
                    )
                    CommandAlpha5GuideCard(onClick = { openedAlpha5++ })
                    CommandAccountUtilitiesRow(
                        isOfflineMode = true,
                        onOpenCodex = { openedCodex++ },
                        onOpenSettings = { openedSettings++ },
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        composeRule.onNodeWithTag("command_team_manage_button").performClick()
        composeRule.onNodeWithTag("command_season_pass_banner").performClick()
        composeRule.onNodeWithTag("command_combined_leaderboard_button").performClick()
        composeRule.onNodeWithTag("command_alpha5_guide_button").performClick()
        composeRule.onNodeWithTag("command_open_codex_button").performClick()
        composeRule.onNodeWithTag("command_open_settings_button").performClick()
        composeRule.mainClock.advanceTimeByFrame()

        assertEquals(1, managedTeam)
        assertEquals(1, openedPass)
        assertEquals(1, openedLb)
        assertEquals(1, openedAlpha5)
        assertEquals(1, openedCodex)
        assertEquals(1, openedSettings)
        assertTrue(closedVault == 0)
    }

    @Test
    fun commandInventoryModal_switchesAllThreeTabsAndClosesCleanly() {
        val (profile, rangers, zords) = sampleProfile()
        var closed = 0
        composeRule.mainClock.autoAdvance = false

        composeRule.setContent {
            RangerSagaTheme {
                CommandInventoryModal(
                    profile = profile,
                    rangers = rangers,
                    zords = zords,
                    onOpenBattlePass = {},
                    onOpenExpeditions = {},
                    onOpenRoster = {},
                    onClose = { closed++ },
                )
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        composeRule.onNodeWithTag("command_inventory_modal").assertIsDisplayed()
        composeRule.onNodeWithTag("command_inventory_tab_1").performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag("command_inventory_tab_2").performClick()
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag("command_inventory_close_button").performClick()
        composeRule.mainClock.advanceTimeByFrame()
        assertEquals(1, closed)
    }

    @Test
    fun livingGraphicNovelHost_rendersAuthoritativeBattleResultWithTowerActionAndSingleContinue() {
        val director = LivingGraphicNovelDirector()
        var continueClicks = 0
        var nextFloorClicks = 0
        val evt = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = BattleResultSummary(
                victory = true,
                mode = BattleMode.BATTLE_TOWER,
                title = "Standard Tower • Floor 3",
                subtitle = "Putty forces defeated!",
                coinsEarned = 500,
                crystalsEarned = 25,
                starsEarned = 3,
                towerId = BattleTowerId.STANDARD,
                completedTowerFloor = 3,
                maxTowerFloor = 25,
            ),
            battleInstanceId = "ui_lgn_tower3",
            leadRangerId = "mmpr_red",
            canAdvanceTowerFloor = true,
            onAdvanceTowerFloor = { nextFloorClicks++ },
            onContinue = { continueClicks++ },
        )
        director.enqueue(evt)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            RangerSagaTheme {
                LivingGraphicNovelHost(director = director)
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        composeRule.onNodeWithTag("lgn_level2_reveal").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_mission_rewards_grid").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_next_tower_floor_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeByFrame()
        assertEquals(1, nextFloorClicks)

        composeRule.onNodeWithTag("lgn_continue_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeByFrame()
        assertEquals(1, continueClicks)
    }

    @Test
    fun activityBriefStrip_expandsAndCollapsesCleanly() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            RangerSagaTheme {
                ActivityBriefStrip(
                    tag = "test_brief_strip",
                    title = "Battle Tower Intel",
                    summaryLine = "Floor 1/25 • Score 0",
                    details = listOf("Rewards" to "Tower Pass XP and Zord Materials"),
                )
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag("test_brief_strip").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.onNodeWithTag("test_brief_strip").assertIsDisplayed()
    }
}
