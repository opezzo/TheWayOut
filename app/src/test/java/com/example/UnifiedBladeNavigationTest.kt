package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.core.app.ApplicationProvider
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.BattleTowerId
import com.example.model.CodexSessionState
import com.example.model.GameCatalog
import com.example.model.MasterId
import com.example.model.RangerBiographyCatalog
import com.example.model.RangerComboQueryEngine
import com.example.model.TerraVentureCatalog
import com.example.model.ZordTransformationCatalog
import com.example.ui.components.EquippedZordBackdropAnimation
import com.example.ui.hd2d.ApprovedRangerBitmapStore
import com.example.ui.hd2d.OverhaulAssetStage
import com.example.ui.hd2d.OverhaulPipelineCatalog
import com.example.ui.screens.BattlePassScreen
import com.example.ui.screens.BattleTowerScreen
import com.example.ui.screens.CombatCodexScreen
import com.example.ui.screens.ExpeditionHubScreen
import com.example.ui.screens.MasterSanctuaryRoomView
import com.example.ui.screens.RangerDetailScreen
import com.example.ui.screens.TerraVentureScreen
import com.example.ui.screens.ZordOverhaulScreen
import com.example.ui.state.ZordsUiTempState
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
class UnifiedBladeNavigationTest {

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
    fun lostGalaxyGreenAndPhoenixZords_areApprovedLockedAndResolveAcrossAllForms() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        ApprovedRangerBitmapStore.init(context)

        val requiredKeys = listOf(
            "zord_condor_galactazord" to "",
            "zord_condor_galactazord" to "zord",
            "zord_condor_galactazord" to "beast",
            "zord_stratoforce_megazord" to "",
            "zord_stratoforce_megazord" to "megazord",
            "zord_stratoforce_megazord" to "beast",
            "zord_stratoforce_megazord" to "aircraft",
        )

        requiredKeys.forEach { (zordId, formId) ->
            val spec = OverhaulPipelineCatalog.resolveForZord(zordId, formId)
            assertNotNull("Expected approved Zord artwork for $zordId ($formId)", spec)
            assertEquals(OverhaulAssetStage.APPROVED_LOCKED_PNG, spec!!.stage)
            val resId = spec.spriteDrawableRes
            assertNotNull("Expected drawable resource for $zordId ($formId)", resId)
            assertNotNull(
                "Drawable must decode for $zordId ($formId)",
                ApprovedRangerBitmapStore.loadDrawable(resId!!),
            )
            val png = context.resources.openRawResource(resId).use { ImageIO.read(it) }
            assertNotNull("PNG must be readable for $zordId ($formId)", png)
            assertEquals(1024, png.width)
            assertEquals(1024, png.height)
            assertTrue(png.colorModel.hasAlpha())
            assertEquals(0, (png.getRGB(0, 0) ushr 24) and 0xFF)
            assertEquals(0, (png.getRGB(1023, 1023) ushr 24) and 0xFF)
        }

        // Default resolution matches the primary Zord / Megazord form
        assertEquals(
            OverhaulPipelineCatalog.resolveForZord("zord_condor_galactazord", "zord")?.spriteDrawableRes,
            OverhaulPipelineCatalog.resolveForZord("zord_condor_galactazord")?.spriteDrawableRes,
        )
        assertEquals(
            OverhaulPipelineCatalog.resolveForZord("zord_stratoforce_megazord", "megazord")?.spriteDrawableRes,
            OverhaulPipelineCatalog.resolveForZord("zord_stratoforce_megazord")?.spriteDrawableRes,
        )
        assertEquals(47, OverhaulPipelineCatalog.buildReport().lockedZordPngs)

        // Verify in-game UI surfaces render Lost Galaxy Green & Phoenix Zords cleanly
        val baseData = buildTestDashboardData()
        val withGalaxyZords = baseData.copy(
            zords = baseData.zords.map { oz ->
                when (oz.zordId) {
                    "zord_condor_galactazord", "zord_stratoforce_megazord" -> oz.copy(unlocked = true, level = 15L)
                    else -> oz
                }
            },
            profile = baseData.profile.copy(activeZordId = "zord_condor_galactazord"),
        )
        assertNotNull(ZordTransformationCatalog.specFor("zord_condor_galactazord"))
        assertNotNull(ZordTransformationCatalog.specFor("zord_stratoforce_megazord"))

        composeRule.setContent {
            RangerSagaTheme {
                EquippedZordBackdropAnimation(
                    activeZordId = "zord_stratoforce_megazord",
                    ownedZords = withGalaxyZords.zords,
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("equipped_zord_backdrop").assertIsDisplayed()
    }

    @Test
    fun lostGalaxyZords_renderAndSwitchFormsInsideZordOverhaulHangar() {
        val baseData = buildTestDashboardData()
        val withGalaxyZords = baseData.copy(
            zords = baseData.zords.map { oz ->
                when (oz.zordId) {
                    "zord_condor_galactazord", "zord_stratoforce_megazord" -> oz.copy(unlocked = true, level = 10L)
                    else -> oz
                }
            },
        )
        var lastFormChange: Pair<String, String>? = null

        composeRule.setContent {
            RangerSagaTheme {
                ZordOverhaulScreen(
                    data = withGalaxyZords,
                    onSetActiveZord = {},
                    onSetActiveCombinedZord = {},
                    onUpgradeZord = { _, _ -> },
                    onSetZordForm = { owned, formId -> lastFormChange = owned.zordId to formId },
                    sessionState = ZordsUiTempState(selectedZordId = "zord_condor_galactazord"),
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("zord_hangar_card_zord_condor_galactazord").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("zord_transform_toggle_zord_condor_galactazord").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals("zord_condor_galactazord" to "beast", lastFormChange)
    }

    @Test
    fun zordOverhaul_perZordBladesWithBottomNavBarAndPopupMenusWork() {
        val baseData = buildTestDashboardData()

        composeRule.setContent {
            RangerSagaTheme {
                ZordOverhaulScreen(
                    data = baseData,
                    onSetActiveZord = {},
                    onSetActiveCombinedZord = {},
                    onUpgradeZord = { _, _ -> },
                )
            }
        }
        composeRule.waitForIdle()

        // Red-highlighted Zords/Megazords selector carousels are removed
        composeRule.onNodeWithTag("zord_collection_header_zords").assertDoesNotExist()
        composeRule.onNodeWithTag("zord_collection_header_megazords").assertDoesNotExist()

        // Sort dropdown is on top, active Zord blade right below, and blade nav banner rests underneath
        val sortNode = composeRule.onNodeWithTag("zord_sort_dropdown").fetchSemanticsNode()
        val bladesNode = composeRule.onNodeWithTag("zord_blades_root").fetchSemanticsNode()
        val activeBladeNode = composeRule
            .onNodeWithTag("zord_active_blade_${baseData.profile.activeZordId}")
            .fetchSemanticsNode()
        val navBarNode = composeRule.onNodeWithTag("zord_blade_nav_bar").fetchSemanticsNode()

        assertTrue(
            "Sort dropdown must sit above the Zord blades container",
            sortNode.positionInRoot.y < bladesNode.positionInRoot.y,
        )
        assertTrue(
            "Navigation banner must sit underneath the active Zord blade",
            navBarNode.positionInRoot.y > activeBladeNode.positionInRoot.y,
        )

        // Switching blades via bottom Next button changes directly to another Zord
        composeRule.onNodeWithTag("zord_blade_next").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("zord_active_blade_${baseData.profile.activeZordId}").assertDoesNotExist()

        // Condensed pop-up menus open and dismiss cleanly
        listOf(
            "zord_section_statistics" to "zord_statistics_panel",
            "zord_section_upgrades" to "zord_upgrades_panel",
            "zord_section_abilities" to "zord_section_abilities".let { "zord_abilities_panel" },
            "zord_section_combinations" to "zord_combinations_panel",
        ).forEach { (btnTag, panelTag) ->
            composeRule.onNodeWithTag(btnTag).performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag(panelTag).assertIsDisplayed()
            composeRule.onNodeWithTag("${panelTag}_close").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag(panelTag).assertDoesNotExist()
        }

        // Center bottom indicator opens Quick Jump dialog and switches back to Dino Megazord
        composeRule.onNodeWithTag("zord_blade_center_jump").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("zord_quick_jump_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("zord_jump_item_${baseData.profile.activeZordId}").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("zord_quick_jump_dialog").assertDoesNotExist()
        composeRule.onNodeWithTag("zord_active_blade_${baseData.profile.activeZordId}").assertIsDisplayed()
    }

    @Test
    fun rangerBiographyCatalog_coversAll49RangersWithAuthenticOrigins() {
        assertEquals(50, GameCatalog.rangers.size)
        GameCatalog.rangers.forEach { ranger ->
            val bio = RangerBiographyCatalog.biographyFor(ranger)
            assertEquals(ranger.id, bio.rangerId)
            assertTrue("${ranger.id} civilianName missing", bio.civilianName.isNotBlank())
            assertTrue("${ranger.id} rangerIdentity missing", bio.rangerIdentity.isNotBlank())
            assertTrue("${ranger.id} seasonOfOrigin missing", bio.seasonOfOrigin.isNotBlank())
            assertTrue("${ranger.id} originalDebut missing", bio.originalDebut.isNotBlank())
            assertTrue("${ranger.id} seriesOrigin missing", bio.seriesOrigin.isNotBlank())
            assertTrue("${ranger.id} synopsis missing", bio.synopsis.isNotBlank())
        }

        val titaniumBio = RangerBiographyCatalog.biographyFor(GameCatalog.getRanger("ranger_titanium")!!)
        assertTrue(titaniumBio.seriesOrigin.contains("American-exclusive", ignoreCase = true))

        val dairangerBio = RangerBiographyCatalog.biographyFor(GameCatalog.getRanger("dairanger_red")!!)
        assertTrue(dairangerBio.seriesOrigin.contains("Super Sentai", ignoreCase = true))
    }

    @Test
    fun rangerComboQueryEngine_returnsStrictlyDataSupportedCombinations() {
        val ninjaRedCombos = RangerComboQueryEngine.combosForRanger("ninja_red")
        assertTrue("Ninja Red should have partner/team combos", ninjaRedCombos.totalCount >= 3)
        val ninjaRedEntries =
            ninjaRedCombos.twoRangerCombos + ninjaRedCombos.threeRangerCombos + ninjaRedCombos.teamCombos
        assertTrue(ninjaRedEntries.any { it.requiredRangerIds.contains("ninja_blue") })

        val crimsonCombos = RangerComboQueryEngine.combosForRanger("ninja_crimson")
        val crimsonEntries =
            crimsonCombos.twoRangerCombos + crimsonCombos.threeRangerCombos + crimsonCombos.teamCombos
        assertTrue(crimsonEntries.any { it.title.contains("Thunder", ignoreCase = true) })

        val ninjorCombos = RangerComboQueryEngine.combosForRanger("mmpr_ninjor")
        assertTrue("Ninjor should have real combo pairings", ninjorCombos.totalCount >= 2)

        val titaniumCombos = RangerComboQueryEngine.combosForRanger("ranger_titanium")
        assertEquals(0, titaniumCombos.totalCount)

        val dairangerCombos = RangerComboQueryEngine.combosForRanger("dairanger_red")
        assertEquals(0, dairangerCombos.totalCount)
    }

    @Test
    fun rangerDetailScreen_fourBladesNavigationCombosMovesAndShowcaseWork() {
        val data = buildTestDashboardData()

        composeRule.setContent {
            RangerSagaTheme {
                RangerDetailScreen(
                    rangerId = "ninja_red",
                    data = data,
                    onBack = {},
                    onToggleSquad = {},
                    onTrainLevel = {},
                    onUnlockOrStarUp = {},
                )
            }
        }
        composeRule.waitForIdle()

        // Preserved hero banner + slim 4-blade nav pills
        composeRule.onNodeWithTag("ranger_detail_live_sprite_ninja_red").assertIsDisplayed()
        composeRule.onNodeWithTag("ranger_detail_combos_button").assertIsDisplayed()
        composeRule.onNodeWithTag("ranger_detail_nav_pill_stats").assertIsDisplayed()
        composeRule.onNodeWithTag("ranger_detail_nav_pill_weapon").assertIsDisplayed()
        composeRule.onNodeWithTag("ranger_detail_nav_pill_moves").assertIsDisplayed()
        composeRule.onNodeWithTag("ranger_detail_nav_pill_profile").assertIsDisplayed()

        // Blade 1: Stats & Progression
        composeRule.onNodeWithTag("ranger_detail_active_blade_stats").assertIsDisplayed()
        composeRule.onNodeWithTag("ranger_progression_card_ninja_red").assertIsDisplayed()

        // Switch to Blade 2 via next arrow -> Signature Weapon
        composeRule.onNodeWithTag("ranger_detail_blade_next").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ranger_detail_active_blade_weapon").assertIsDisplayed()
        composeRule.onNodeWithTag("signature_weapon_card_ninja_red").assertIsDisplayed()

        // Switch to Blade 3 via horizontal swipe -> Ranger Moves + Quick Filter + Ultimate
        composeRule.onNodeWithTag("ranger_detail_active_blade_weapon").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ranger_detail_active_blade_moves").assertIsDisplayed()
        composeRule.onNodeWithTag("ranger_move_upgrade_section").assertIsDisplayed()
        composeRule.onNodeWithTag("moves_filter_chip_0").assertIsDisplayed()
        composeRule.onNodeWithTag("moves_filter_chip_4").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("weapon_ultimate_panel_ninja_red").assertIsDisplayed()

        // Switch to Blade 4 via nav pill -> Profile & Showcase
        composeRule.onNodeWithTag("ranger_detail_nav_pill_profile").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ranger_detail_active_blade_profile").assertIsDisplayed()
        composeRule.onNodeWithTag("ranger_profile_showcase_card_ninja_red").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_anim_replay").assertTextContains("IDLE", substring = true)

        composeRule.onNodeWithTag("profile_anim_next").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_anim_replay").assertTextContains("MOVE", substring = true)

        // Open Clean Screenshot View and dismiss cleanly back to Blade 4
        composeRule.onNodeWithTag("profile_screenshot_mode_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_screenshot_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_screenshot_exit_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ranger_detail_active_blade_profile").assertIsDisplayed()

        // Open Combos pop-up modal and verify closing returns directly to Blade 4
        composeRule.onNodeWithTag("ranger_detail_combos_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ranger_combos_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Hurricane Storm Vortex").assertIsDisplayed()
        composeRule.onNodeWithTag("ranger_combos_close_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ranger_detail_active_blade_profile").assertIsDisplayed()

        // Swipe right back to Blade 3
        composeRule.onNodeWithTag("ranger_detail_active_blade_profile").performTouchInput { swipeRight() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ranger_detail_active_blade_moves").assertIsDisplayed()
    }

    @Test
    fun earthPrimeExpeditionsAndTowers_retainBladeNavigationWithSlimBar() {
        val data = buildTestDashboardData()

        composeRule.setContent {
            RangerSagaTheme {
                ExpeditionHubScreen(
                    data = data,
                    lastExpeditionReport = null,
                    onDismissExpeditionReport = {},
                    onDeployExpedition = { _, _, _, _ -> },
                    onClaimExpedition = {},
                    onRecallExpedition = {},
                    onClaimPassLevel = {},
                    onClaimPassPrestige = {},
                    onClaimAllPassRewards = {},
                    onPurchaseShopItem = {},
                    selectedTowerId = BattleTowerId.STANDARD,
                    selectedModifierIds = emptyList(),
                    onSelectTower = {},
                    onToggleModifier = {},
                    onLaunchTower = {},
                    onOpenLeaderboard = {},
                    onOpenAdvisor = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("expedition_blades_root").assertIsDisplayed()
        composeRule.onNodeWithTag("expedition_blade_next").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("expedition_blade_prev").assertIsDisplayed()
    }

    @Test
    fun battleTowerScreen_usesSlimBladesNavigation() {
        val data = buildTestDashboardData()
        var currentTower = BattleTowerId.STANDARD

        composeRule.setContent {
            RangerSagaTheme {
                BattleTowerScreen(
                    data = data,
                    selectedTowerId = currentTower,
                    selectedModifierIds = emptyList(),
                    onSelectTower = { currentTower = it },
                    onToggleModifier = {},
                    onLaunchTower = {},
                    onOpenLeaderboard = {},
                    onOpenAdvisor = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tower_blades_root").assertIsDisplayed()
        composeRule.onNodeWithTag("tower_blade_next").performClick()
        composeRule.waitForIdle()
        assertFalse(currentTower == BattleTowerId.STANDARD)
    }

    @Test
    fun terraVentureScreen_usesSlimBladesAndPreservesTabTags() {
        val data = buildTestDashboardData()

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
        composeRule.onNodeWithTag("tv_blades_root").assertIsDisplayed()
        composeRule.onNodeWithTag("tv_tab_council").assertIsDisplayed()
        composeRule.onNodeWithTag("tv_tab_reward_shop").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tv_active_blade_reward_shop").assertIsDisplayed()
    }

    @Test
    fun masterSanctuaryRoom_usesSlimBladesAndPreservesTabTags() {
        val data = buildTestDashboardData()
        val master = MasterId.ZORDON
        val snapshot = TerraVentureCatalog.computeSnapshot(master, data.profile)

        composeRule.setContent {
            RangerSagaTheme {
                MasterSanctuaryRoomView(
                    master = master,
                    profile = data.profile,
                    snapshot = snapshot,
                    activeCommittedMaster = null,
                    onBack = {},
                    onCommitMaster = {},
                    onCompleteChallenge = { _, _ -> },
                    onSelectFocusNode = { _, _ -> },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("master_room_blades_root").assertIsDisplayed()
        composeRule.onNodeWithTag("room_tab_focus_tree").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("master_room_active_blade_focus_tree").assertIsDisplayed()
    }

    @Test
    fun battlePassScreen_usesSlimBladesAndPreservesTabTags() {
        val data = buildTestDashboardData()

        composeRule.setContent {
            RangerSagaTheme {
                BattlePassScreen(
                    data = data,
                    onBack = {},
                    onClaimRank = { _, _ -> },
                    onClaimPrestige = {},
                    onClaimAct = {},
                    onPurchaseOffering = {},
                    onEquipSuit = { _, _ -> },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pass_blades_root").assertIsDisplayed()
        composeRule.onNodeWithTag("pass_tab_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pass_active_blade_challenges").assertIsDisplayed()
    }

    @Test
    fun combatCodexScreen_usesSlimBladesAndSwitchesToZords() {
        val data = buildTestDashboardData()

        composeRule.setContent {
            var codexSession by remember { mutableStateOf(CodexSessionState()) }
            RangerSagaTheme {
                CombatCodexScreen(
                    data = data,
                    session = codexSession,
                    onUpdateSession = { reducer -> codexSession = reducer(codexSession) },
                    onClaimReward = {},
                    onBack = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("codex_blades_root").assertIsDisplayed()
        composeRule.onNodeWithTag("codex_tab_zords").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("codex_zords_tab").assertIsDisplayed()
    }

    @Test
    fun lockedTitaniumRanger_showsCaptainMitchellUnlockNotice() {
        val baseData = buildTestDashboardData()

        composeRule.setContent {
            RangerSagaTheme {
                RangerDetailScreen(
                    rangerId = "ranger_titanium",
                    data = baseData,
                    onBack = {},
                    onToggleSquad = {},
                    onTrainLevel = {},
                    onUnlockOrStarUp = {},
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ranger_master_exclusive_notice_ranger_titanium")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun lockedMaxSolarzord_showsCaptainMitchellUnlockNotice() {
        val baseData = buildTestDashboardData()

        composeRule.setContent {
            RangerSagaTheme {
                ZordOverhaulScreen(
                    data = baseData,
                    onSetActiveZord = {},
                    onSetActiveCombinedZord = {},
                    onUpgradeZord = { _, _ -> },
                    onSetZordForm = { _, _ -> },
                    sessionState = ZordsUiTempState(selectedZordId = "zord_max_solarzord"),
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("zord_master_exclusive_notice_zord_max_solarzord")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun captainMitchellSanctuaryRoom_showsSignatureRewardsAndDispatchesClaims() {
        val baseData = buildTestDashboardData()
        val lv100Profile = baseData.profile.copy(
            masterLevels = baseData.profile.masterLevels + (MasterId.CAPTAIN_MITCHELL.id to 100L),
        )
        val mitchellSnapshot = TerraVentureCatalog.computeSnapshot(MasterId.CAPTAIN_MITCHELL, lv100Profile)
        val claimedIds = mutableListOf<String>()

        composeRule.setContent {
            RangerSagaTheme {
                MasterSanctuaryRoomView(
                    master = MasterId.CAPTAIN_MITCHELL,
                    profile = lv100Profile,
                    snapshot = mitchellSnapshot,
                    activeCommittedMaster = MasterId.CAPTAIN_MITCHELL,
                    onBack = {},
                    onCommitMaster = {},
                    onCompleteChallenge = { _, _ -> },
                    onSelectFocusNode = { _, _ -> },
                    onClaimReward = { rewId -> claimedIds += rewId },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("master_signature_rewards_master_mitchell")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("room_rew_item_mitchell_rew_lv4").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("room_rew_item_mitchell_rew_lv8").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("room_rew_item_mitchell_rew_lv10").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("room_claim_rew_mitchell_rew_lv8").performScrollTo().performClick()
        composeRule.onNodeWithTag("room_claim_rew_mitchell_rew_lv10").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(listOf("mitchell_rew_lv8", "mitchell_rew_lv10"), claimedIds)
    }
}

