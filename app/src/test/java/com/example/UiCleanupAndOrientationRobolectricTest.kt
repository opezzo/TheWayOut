package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.CampaignCatalog
import com.example.model.GameCatalog
import com.example.model.ZordComponentCatalog
import com.example.model.ZordMaterialCatalog
import com.example.model.ZordMaterialId
import com.example.ui.hd2d.OverhaulPipelineCatalog
import com.example.ui.screens.CommandScreen
import com.example.ui.screens.RangerDetailScreen
import com.example.ui.screens.RosterScreen
import com.example.ui.screens.SpecialOpsTabContent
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

        // Switch to Zords tab and confirm the unified sort/filter dropdown is present and pinned inventory banner is removed
        composeRule.onNodeWithTag("subtab_zords").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("zord_overhaul_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("zord_sort_dropdown").assertIsDisplayed()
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
        composeRule.onNodeWithTag("zord_section_overview").assertIsDisplayed()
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
    fun commandTab_removesRangerTeamBanner() {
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
        composeRule.onNodeWithTag("directive_character_events").assertIsDisplayed()
        composeRule.onNodeWithTag("command_center_live_console").assertDoesNotExist()
        composeRule.onNodeWithTag("home_edit_squad_button").assertDoesNotExist()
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
}
