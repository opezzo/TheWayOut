package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.CampaignCatalog
import com.example.model.ColorCrystalTrialCatalog
import com.example.model.GameCatalog
import com.example.model.GemColor
import com.example.model.MasterId
import com.example.model.MaterialFarmingCatalog
import com.example.model.ZordComponentCatalog
import com.example.model.ZordMaterialCatalog
import com.example.model.ZordMaterialId
import com.example.ui.hd2d.OverhaulPipelineCatalog
import com.example.ui.screens.CommandScreen
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.RangerDetailScreen
import com.example.ui.screens.RosterScreen
import com.example.ui.screens.SpecialOpsTabContent
import com.example.ui.screens.TerraVentureScreen
import com.example.ui.screens.ZordOverhaulScreen
import com.example.ui.screens.ZordOverhaulSection
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.GameDashboardData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import javax.imageio.ImageIO

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class UiCleanupAndOrientationRobolectricTest {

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
    fun rosterTab_usesSimpleSortDropdownAndRemovesZordInventoryBanner() {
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

        composeRule.waitForIdle()
        // Dropdown trigger is visible while sort & filter items are collapsed inside it until opened,
        // and redundant external filter/density bars do not exist
        composeRule.onNodeWithTag("roster_sort_dropdown").assertIsDisplayed()
        composeRule.onNodeWithTag("roster_sort_dropdown").assertTextContains("Sort: Power")
        composeRule.onNodeWithTag("roster_sort_name").assertDoesNotExist()
        composeRule.onNodeWithTag("roster_owner_owned").assertDoesNotExist()
        composeRule.onNodeWithTag("roster_filters_toggle").assertDoesNotExist()
        composeRule.onNodeWithTag("roster_density_standard").assertDoesNotExist()

        // Open dropdown, verify both Sort and Filter options live inside the dropdown menu, pick Name
        composeRule.onNodeWithTag("roster_sort_dropdown").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("roster_sort_power").assertIsDisplayed()
        composeRule.onNodeWithTag("roster_owner_owned").assertIsDisplayed()
        composeRule.onNodeWithTag("roster_filter_season_all").assertIsDisplayed()
        composeRule.onNodeWithTag("roster_filter_archetype_all").assertIsDisplayed()
        composeRule.onNodeWithTag("roster_filter_color_all").assertIsDisplayed()
        composeRule.onNodeWithTag("roster_sort_name").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("roster_sort_dropdown").assertTextContains("Sort: Name")
        composeRule.onNodeWithTag("roster_sort_power").assertDoesNotExist()

        // Switch to Zords tab and confirm the unified sort/filter dropdown is present, compact vertically, and pinned inventory banner is removed
        composeRule.onNodeWithTag("subtab_zords").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("zord_overhaul_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("zord_sort_dropdown").assertIsDisplayed()
        composeRule.onNodeWithTag("zord_sort_dropdown").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("zord_filter_megazords_only").performClick()
        composeRule.waitForIdle()
        val zordDropdownNode = composeRule.onNodeWithTag("zord_sort_dropdown").fetchSemanticsNode()
        val zordDropdownHeightDp = zordDropdownNode.size.height / composeRule.density.density
        assertTrue(
            "Zord sort/filter button should remain single-line compact (height=${zordDropdownHeightDp}dp)",
            zordDropdownHeightDp in 44f..56f,
        )
        composeRule.onNodeWithTag("zord_pinned_currency_bar").assertDoesNotExist()
        composeRule.onNodeWithTag("zord_inventory_toggle").assertDoesNotExist()
        composeRule.onNodeWithTag("zord_categorized_inventory_drawer").assertDoesNotExist()

        // Switch to Formation tab and confirm its character select tray also uses the unified sort/filter dropdown
        composeRule.onNodeWithTag("subtab_formation").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("formation_sort_dropdown").assertIsDisplayed()
    }

    @Test
    fun zordSection_removesMaterialsTabWhilePreservingTabOrderAndMaterialsInventory() {
        val data = buildTestDashboardData()

        // Verify enum order is strictly Overview, Statistics, Upgrades, Abilities, Combinations
        val sectionLabels = ZordOverhaulSection.entries.map { it.label }
        assertEquals(
            listOf("Overview", "Statistics", "Upgrades", "Abilities", "Combinations"),
            sectionLabels,
        )
        assertFalse(sectionLabels.contains("Materials"))

        // Verify materials catalog & player inventory remain intact
        assertEquals(4, ZordMaterialId.entries.size)
        assertTrue(ZordMaterialCatalog.materialBalance(data.profile, ZordMaterialId.X) >= 0L)
        assertTrue(ZordMaterialCatalog.materialBalance(data.profile, ZordMaterialId.X_A) >= 0L)

        composeRule.setContent {
            RangerSagaTheme {
                ZordOverhaulScreen(
                    data = data,
                    onSetActiveZord = {},
                    onSetActiveCombinedZord = {},
                    onUpgradeZord = { _, _ -> },
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("zord_blades_root").assertIsDisplayed()
        composeRule.onNodeWithTag("zord_collection_header_zords").assertDoesNotExist()
        composeRule.onNodeWithTag("zord_collection_header_megazords").assertDoesNotExist()
        composeRule.onNodeWithTag("zord_section_statistics").assertIsDisplayed()
        composeRule.onNodeWithTag("zord_section_upgrades").assertIsDisplayed()
        composeRule.onNodeWithTag("zord_section_abilities").assertIsDisplayed()
        composeRule.onNodeWithTag("zord_section_combinations").assertIsDisplayed()
        composeRule.onNodeWithTag("zord_section_materials").assertDoesNotExist()
        composeRule.onNodeWithTag("zord_materials_panel").assertDoesNotExist()
    }

    @Test
    fun universalMaterialBanners_arrangeHorizontallySideBySideAcrossRangerAndZordUpgrades() {
        val data = buildTestDashboardData()
        val firstComp = ZordComponentCatalog.componentsFor(data.profile.activeZordId).first()
        val primaryMatTag = "resource_cost_zord_${
            when (firstComp.primaryMaterial) {
                ZordMaterialId.X -> "mat_x"
                ZordMaterialId.Y -> "mat_y"
                ZordMaterialId.Z -> "mat_z"
                ZordMaterialId.X_A -> "alloy_xa"
            }
        }"

        composeRule.setContent {
            RangerSagaTheme {
                ZordOverhaulScreen(
                    data = data,
                    onSetActiveZord = {},
                    onSetActiveCombinedZord = {},
                    onUpgradeZord = { _, _ -> },
                )
            }
        }

        composeRule.waitForIdle()
        // Switch to Zord Upgrades tab and verify component upgrade material banners sit side-by-side horizontally
        composeRule.onNodeWithTag("zord_section_upgrades").performClick()
        composeRule.waitForIdle()

        val compBannerNode = composeRule
            .onNodeWithTag("zord_component_material_banners_${firstComp.id}", useUnmergedTree = true)
            .fetchSemanticsNode()
        val coinNode = composeRule
            .onAllNodesWithTag("resource_cost_power_coins", useUnmergedTree = true)[0]
            .fetchSemanticsNode()
        val matNode = composeRule
            .onAllNodesWithTag(primaryMatTag, useUnmergedTree = true)[0]
            .fetchSemanticsNode()

        assertTrue(
            "Zord component upgrade material banners must sit side-by-side horizontally on the same row",
            matNode.positionInRoot.x > coinNode.positionInRoot.x &&
                kotlin.math.abs(matNode.positionInRoot.y - coinNode.positionInRoot.y) < 10f &&
                compBannerNode.size.width >= coinNode.size.width + matNode.size.width,
        )
    }

    @Test
    fun rangerDetailUpgradeMaterialBanners_arrangeHorizontallySideBySide() {
        val data = buildTestDashboardData()
        val unlockedRangerId = data.rangers.first { it.unlocked }.rangerId

        composeRule.setContent {
            RangerSagaTheme {
                RangerDetailScreen(
                    rangerId = unlockedRangerId,
                    data = data,
                    onBack = {},
                    onToggleSquad = {},
                    onTrainLevel = {},
                    onUnlockOrStarUp = {},
                )
            }
        }

        composeRule.waitForIdle()

        val starNode = composeRule
            .onNodeWithTag("ranger_star_material_banners_$unlockedRangerId", useUnmergedTree = true)
            .fetchSemanticsNode()
        val shardBadge = composeRule
            .onAllNodesWithTag("resource_cost_ranger_shard", useUnmergedTree = true)[0]
            .fetchSemanticsNode()
        val coinBadges = composeRule
            .onAllNodesWithTag("resource_cost_power_coins", useUnmergedTree = true)
            .fetchSemanticsNodes()
        val starCoinBadge = coinBadges.first { node ->
            kotlin.math.abs(node.positionInRoot.y - shardBadge.positionInRoot.y) < 10f
        }
        assertTrue(
            "Ranger Star promotion material banners must sit side-by-side horizontally on the same row",
            starCoinBadge.positionInRoot.x > shardBadge.positionInRoot.x &&
                starNode.size.width >= shardBadge.size.width + starCoinBadge.size.width,
        )

        // Animation selector strip on the main Ranger ID banner is removed while live sprite stays visible
        composeRule.onNodeWithTag("ranger_detail_live_sprite_$unlockedRangerId").assertIsDisplayed()
        listOf("idle", "selection", "weapon_attack", "signature_attack", "victory").forEach { key ->
            composeRule.onNodeWithTag("ranger_anim_preview_$key").assertDoesNotExist()
        }
    }

    @Test
    fun specialOps_removesLegacyMissionOptionWhilePreservingMissionCatalogAndCampaignAccess() {
        val data = buildTestDashboardData()

        // Underlying Legacy Mission content and Campaign chapters remain 100% intact
        assertTrue("GameCatalog.missions must remain populated", GameCatalog.missions.isNotEmpty())
        assertTrue("CampaignCatalog chapters must remain populated", CampaignCatalog.chapters.isNotEmpty())

        composeRule.setContent {
            RangerSagaTheme {
                SpecialOpsTabContent(
                    data = data,
                    onLaunchSpecialOps = { _, _ -> },
                    onClaimSpecialOpsChallenge = {},
                    onPurchaseSpecialOpsShopItem = {},
                    onLaunchLegacyMission = { _, _ -> },
                )
            }
        }

        composeRule.waitForIdle()
        // Special Ops tabs remain unchanged
        composeRule.onNodeWithTag("specops_tab_weekly_ops").assertIsDisplayed()
        composeRule.onNodeWithTag("specops_tab_challenges").assertIsDisplayed()
        composeRule.onNodeWithTag("specops_tab_shop").assertIsDisplayed()

        // Legacy Mission archive option is removed from Special Ops
        composeRule.onNodeWithTag("specops_classic_archive_toggle").assertDoesNotExist()
    }

    @Test
    fun commandTab_usesUnifiedEightPartHqAndRetiresActivityBanners() {
        val data = buildTestDashboardData()

        composeRule.setContent {
            RangerSagaTheme {
                CommandScreen(
                    data = data,
                    onLaunchMission = {},
                    onNavigateTab = {},
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("command_home_no_scroll_root").assertIsDisplayed()
        composeRule.onNodeWithTag("command_hq_list").assertIsDisplayed()
        composeRule.onNodeWithTag("command_team_overview_card").assertExists()
        // Retired Command HQ banners (still accessible via Events & Earth Prime tabs)
        composeRule.onNodeWithTag("directive_character_events").assertDoesNotExist()
        composeRule.onNodeWithTag("command_center_live_console").assertDoesNotExist()
        composeRule.onNodeWithTag("home_edit_squad_button").assertDoesNotExist()
    }

    @Test
    fun favoriteRangerCenterpiece_removesBottomTitleAndPlatePillsLeavingOtherElementsFunctioning() {
        val data = buildTestDashboardData()
        var rangerClicks = 0
        var titleClicks = 0
        var plateClicks = 0

        composeRule.setContent {
            RangerSagaTheme {
                CommandScreen(
                    data = data,
                    onLaunchMission = {},
                    onNavigateTab = {},
                    onSelectFavoriteRanger = { rangerClicks++ },
                    onSelectPlayerTitle = { titleClicks++ },
                    onSelectPlayerPlate = { plateClicks++ },
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("command_identity_centerpiece").assertIsDisplayed()

        // Bottom-right redundant TITLE and PLATE options are removed
        composeRule.onNodeWithTag("centerpiece_title_pill_button").assertDoesNotExist()
        composeRule.onNodeWithTag("centerpiece_plate_pill_button").assertDoesNotExist()

        // Favorite Ranger click functions normally
        composeRule.onNodeWithTag("centerpiece_favorite_ranger_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(1, rangerClicks)

        // Player Title ribbon pulls up the modal pop-up menu dialog
        composeRule.onNodeWithTag("centerpiece_player_title_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(1, titleClicks)
        composeRule.onNodeWithTag("player_title_selection_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_close_title_dialog").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_title_selection_dialog").assertDoesNotExist()

        // Player Plate badge pulls up the modal pop-up menu dialog
        composeRule.onNodeWithTag("centerpiece_player_plate_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertEquals(1, plateClicks)
        composeRule.onNodeWithTag("player_plate_selection_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_close_plate_dialog").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_plate_selection_dialog").assertDoesNotExist()
    }

    @Test
    fun dinoMegazordSprite_facesRightWithPowerSwordOnRightSide() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val spec = OverhaulPipelineCatalog.resolveForZord("zord_dino_megazord")
        assertNotNull(spec)
        val resId = spec!!.spriteDrawableRes!!
        val png = context.resources.openRawResource(resId).use { ImageIO.read(it) }
        assertNotNull(png)
        assertEquals(1024, png.width)
        assertEquals(1024, png.height)
        assertTrue(png.colorModel.hasAlpha())

        // High sword tip sits above helmet crest height (y in 35..95); after flipping right-facing,
        // those opaque sword-tip pixels reside exclusively on the right half (x >= 512).
        var swordTipLeftCount = 0
        var swordTipRightCount = 0
        for (y in 35..95) {
            for (x in 0 until 1024) {
                val alpha = (png.getRGB(x, y) ushr 24) and 0xFF
                if (alpha > 128) {
                    if (x < 512) swordTipLeftCount++ else swordTipRightCount++
                }
            }
        }
        assertEquals("Left upper quadrant should have no sword-tip pixels", 0, swordTipLeftCount)
        assertTrue("Right upper quadrant must contain forward Power Sword tip", swordTipRightCount > 100)
    }

    @Test
    fun eventsTab_materialFarmsReflectCurrentMaterialsCurrenciesAndStandards() {
        val data = buildTestDashboardData()

        composeRule.setContent {
            RangerSagaTheme {
                EventsScreen(
                    data = data,
                    onLaunchMission = {},
                    onClaimChapterChest = {},
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("events_screen_list")
            .performScrollToNode(hasTestTag("color_crystal_trials_section"))
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("color_crystal_trials_section").assertIsDisplayed()
        composeRule.onNodeWithTag("color_crystal_vault_strip").assertIsDisplayed()
        ColorCrystalTrialCatalog.trialsForColor(GemColor.RED).forEach { trial ->
            composeRule.onNodeWithTag("crystal_trial_card_${trial.id}", useUnmergedTree = true).assertExists()
            composeRule.onNodeWithTag("crystal_trial_rewards_${trial.id}", useUnmergedTree = true).assertExists()
            composeRule.onNodeWithTag("deploy_crystal_trial_${trial.id}", useUnmergedTree = true).assertExists()
        }

        composeRule.onNodeWithTag("events_screen_list")
            .performScrollToNode(hasTestTag("material_farming_events_section"))
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("material_farming_events_section").assertIsDisplayed()
        composeRule.onNodeWithTag("material_farming_vault_strip").assertIsDisplayed()

        MaterialFarmingCatalog.materialEvents.forEach { event ->
            composeRule.onNodeWithTag("material_farm_card_${event.id}", useUnmergedTree = true).assertExists()
            composeRule.onNodeWithTag("material_farm_rewards_${event.id}", useUnmergedTree = true).assertExists()
            composeRule.onNodeWithTag("deploy_material_farm_${event.id}", useUnmergedTree = true).assertExists()
        }

        // Legacy XAZord string should not appear on the Events tab
        assertEquals(
            0,
            composeRule.onAllNodes(hasText("XAZord", substring = true, ignoreCase = true)).fetchSemanticsNodes().size,
        )
    }

    @Test
    fun terraVentureAndMasterRoom_reflectMaxLevel100MilestonesFocusTiersAndRewardGates() {
        val base = buildTestDashboardData()
        val data = base.copy(
            profile = base.profile.copy(
                activeMasterId = MasterId.MASTER_KAKU.id,
                committedMasterIds = listOf(MasterId.MASTER_KAKU.id),
                masterLevels = mapOf(MasterId.MASTER_KAKU.id to 45L),
                masterXp = mapOf(MasterId.MASTER_KAKU.id to 50L),
                activeMasterFocusNodes = mapOf(MasterId.MASTER_KAKU.id to "kaku_b0_n1"),
            ),
        )

        composeRule.setContent {
            RangerSagaTheme {
                TerraVentureScreen(
                    data = data,
                    onCommitMaster = {},
                    onCompleteChallenge = { _, _ -> },
                    onSelectFocusNode = { _, _ -> },
                    onClaimReward = { _, _ -> },
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("terra_venture_screen").assertIsDisplayed()
        assertTrue(
            composeRule.onAllNodes(hasText("/100", substring = true)).fetchSemanticsNodes().isNotEmpty(),
        )
        assertEquals(
            0,
            composeRule.onAllNodes(hasText("/10", substring = true))
                .fetchSemanticsNodes()
                .count { node ->
                    val texts = node.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }
                    texts.any { it.text.contains("/10") && !it.text.contains("/100") }
                },
        )

        // Check Reward Shop level gates (20/40 unlocked at Lv.45, 80 locked)
        composeRule.onNodeWithTag("tv_tab_reward_shop").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tv_reward_shop_list")
            .performScrollToNode(hasTestTag("rew_item_kaku_rew_lv2_title"))
        composeRule.onNodeWithTag("btn_claim_rew_kaku_rew_lv2_title").assertTextContains("CLAIM")
        composeRule.onNodeWithTag("tv_reward_shop_list")
            .performScrollToNode(hasTestTag("rew_item_kaku_rew_lv4_weapon"))
        composeRule.onNodeWithTag("btn_claim_rew_kaku_rew_lv4_weapon").assertTextContains("CLAIM")
        composeRule.onNodeWithTag("tv_reward_shop_list")
            .performScrollToNode(hasTestTag("rew_item_kaku_rew_lv8_zord"))
        composeRule.onNodeWithTag("btn_claim_rew_kaku_rew_lv8_zord").assertTextContains("LOCKED")

        // Return to Council and enter Master Kaku's Sanctuary Room
        composeRule.onNodeWithTag("tv_tab_council").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("station_master_pin_master_kaku").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("master_room_master_kaku").assertIsDisplayed()
        composeRule.onNodeWithTag("master_level_banner_master_kaku").assertTextContains("MASTER LEVEL 45/100", substring = true)

        // Open Milestones dialog and verify 10..100 milestones
        composeRule.onNodeWithTag("master_level_banner_master_kaku").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("master_milestones_dialog_master_kaku").assertIsDisplayed()
        listOf(10, 20, 40, 60, 80, 100).forEach { lvl ->
            composeRule.onNodeWithTag("master_milestones_list_master_kaku")
                .performScrollToNode(hasTestTag("milestone_item_master_kaku_lv$lvl"))
            composeRule.onNodeWithTag("milestone_item_master_kaku_lv$lvl", useUnmergedTree = true).assertExists()
        }
        composeRule.onNodeWithTag("btn_close_milestones_dialog").performClick()
        composeRule.waitForIdle()

        // Switch to Focus Tree and verify potency + tier badges
        composeRule.onNodeWithTag("room_tab_focus_tree").performClick()
        composeRule.waitForIdle()
        assertTrue(
            composeRule.onAllNodes(hasText("POTENCY 140%", substring = true)).fetchSemanticsNodes().isNotEmpty(),
        )
        composeRule.onNodeWithTag("focus_tree_list_master_kaku")
            .performScrollToNode(hasTestTag("focus_node_kaku_b0_n2"))
        composeRule.onNodeWithTag("focus_node_kaku_b0_n2").assertTextContains("LV.40+", substring = true)
        composeRule.onNodeWithTag("focus_tree_list_master_kaku")
            .performScrollToNode(hasTestTag("focus_node_kaku_b0_n3"))
        composeRule.onNodeWithTag("focus_node_kaku_b0_n3").assertTextContains("LV.60+", substring = true)
    }
}
