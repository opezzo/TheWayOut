package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.GameCatalog
import com.example.ui.components.FormationGridEditor
import com.example.ui.screens.RosterScreen
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.GameDashboardData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class FormationCharacterSelectRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun buildTestDashboardData(): GameDashboardData = runBlocking {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        val profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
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
    fun formationScreen_rendersFightingGameLayout_zordBackdrop_shortStatReadout_andHoldForInfo() {
        val data = buildTestDashboardData()
        val unlocked = GameCatalog.rangers.mapNotNull { def ->
            val owned = data.rangers.find { it.rangerId == def.id }
            if (owned?.unlocked == true) def to owned else null
        }
        val firstPickId = unlocked.first().first.id

        composeRule.setContent {
            RangerSagaTheme {
                FormationGridEditor(
                    profile = data.profile,
                    unlockedRangers = unlocked,
                    ownedZords = data.zords,
                    onSaveFormation = { _, _ -> },
                )
            }
        }

        // Core scroll-free fighting game regions all rendered simultaneously without inline stat clutter
        composeRule.onNodeWithTag("formation_grid_editor").assertIsDisplayed()
        composeRule.onNodeWithTag("saved_formations_card").assertIsDisplayed()
        composeRule.onNodeWithTag("formation_preset_slot_0").assertIsDisplayed()
        composeRule.onNodeWithTag("formation_preset_slot_1").assertIsDisplayed()
        composeRule.onNodeWithTag("formation_preset_slot_2").assertIsDisplayed()
        composeRule.onNodeWithTag("formation_showcase_arena").assertIsDisplayed()
        composeRule.onNodeWithTag("equipped_zord_backdrop").assertIsDisplayed()
        composeRule.onNodeWithTag("formation_short_stat_readout").assertDoesNotExist()
        composeRule.onNodeWithTag("formation_character_select_tray").assertIsDisplayed()
        composeRule.onNodeWithTag("save_formation_button").assertIsDisplayed()

        // All 6 tactical tiles visible
        (0..5).forEach { slotIdx ->
            composeRule.onNodeWithTag("formation_slot_$slotIdx").assertIsDisplayed()
        }

        // Hold for more information on a Ranger card opens FighterQuickInfoDialog with ShortFormRangerStatReadout
        composeRule.onNodeWithTag("formation_pick_$firstPickId").performTouchInput { down(center) }
        composeRule.mainClock.advanceTimeBy(1000L)
        composeRule.onNodeWithTag("formation_pick_$firstPickId").performTouchInput { up() }
        composeRule.onNodeWithTag("fighter_quick_info_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("formation_short_stat_readout").assertIsDisplayed()
        composeRule.onNodeWithTag("fighter_quick_info_close").performClick()
        composeRule.onNodeWithTag("fighter_quick_info_dialog").assertDoesNotExist()

        // Hold for more information on an occupied Formation Slot also opens FighterQuickInfoDialog with stats
        composeRule.onNodeWithTag("formation_slot_0").performTouchInput { down(center) }
        composeRule.mainClock.advanceTimeBy(1000L)
        composeRule.onNodeWithTag("formation_slot_0").performTouchInput { up() }
        composeRule.onNodeWithTag("fighter_quick_info_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("formation_short_stat_readout").assertIsDisplayed()
        composeRule.onNodeWithTag("fighter_quick_info_close").performClick()
        composeRule.onNodeWithTag("fighter_quick_info_dialog").assertDoesNotExist()

        // Tapping the STATS badge on FighterSpotlightCompact also opens FighterQuickInfoDialog with stats
        composeRule.onNodeWithTag("formation_hold_info_button").performClick()
        composeRule.onNodeWithTag("fighter_quick_info_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("formation_short_stat_readout").assertIsDisplayed()
        composeRule.onNodeWithTag("fighter_quick_info_close").performClick()
        composeRule.onNodeWithTag("fighter_quick_info_dialog").assertDoesNotExist()

        // Menu modals: Synergy & Weapons Menu
        composeRule.onNodeWithTag("formation_synergy_panel").performClick()
        composeRule.onNodeWithTag("formation_synergy_modal").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Close Synergy menu").performClick()
        composeRule.onNodeWithTag("formation_synergy_modal").assertDoesNotExist()

        // Menu modals: Zord Menu
        composeRule.onNodeWithTag("formation_open_zord_menu").performClick()
        composeRule.onNodeWithTag("formation_zord_menu_dialog").assertIsDisplayed()
    }

    @Test
    fun rosterScreen_rendersEquippedZordBackdropOnRangerSelect_andSwitchesToFormation() {
        val data = buildTestDashboardData()

        composeRule.setContent {
            RangerSagaTheme {
                RosterScreen(
                    data = data,
                    lootOutcome = null,
                    onSelectRanger = {},
                    onToggleSquad = {},
                    onUnlockOrStarUpRanger = {},
                    onSetActiveZord = {},
                    onUpgradeZord = { _, _ -> },
                    onOpenSupplyPod = {},
                    onDismissLootOutcome = {},
                )
            }
        }

        // Tab 0 (Ranger Select screen) shows animated equipped Zord backdrop without redundant Codex banner
        composeRule.onNodeWithTag("rangers_vertical_grid").assertIsDisplayed()
        composeRule.onNodeWithTag("equipped_zord_backdrop").assertIsDisplayed()
        composeRule.onNodeWithTag("roster_open_combat_codex_button").assertDoesNotExist()

        // Switching to Zords and Pods tabs also does not show redundant Codex banner
        composeRule.onNodeWithTag("subtab_zords").performClick()
        composeRule.onNodeWithTag("roster_open_combat_codex_button").assertDoesNotExist()
        composeRule.onNodeWithTag("subtab_pods").performClick()
        composeRule.onNodeWithTag("roster_open_combat_codex_button").assertDoesNotExist()

        // Switching to Tab 1 (Formations) displays fighting game formation UI without Codex banner
        composeRule.onNodeWithTag("subtab_formation").performClick()
        composeRule.onNodeWithTag("formation_grid_editor").assertIsDisplayed()
        composeRule.onNodeWithTag("roster_open_combat_codex_button").assertDoesNotExist()
        composeRule.onNodeWithTag("formation_open_slot_menu").performClick()
        composeRule.onNodeWithTag("formation_slot_options_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("formation_slot_name_input").assertIsDisplayed()
    }
}
