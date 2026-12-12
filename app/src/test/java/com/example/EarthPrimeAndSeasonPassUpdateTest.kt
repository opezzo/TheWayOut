package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.OfflineGameRepository
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.BattlizerChoiceSlot
import com.example.model.ColorSeasonPassCatalog
import com.example.model.ExpeditionCatalog
import com.example.model.ExpeditionShopCatalog
import com.example.model.GemColor
import com.example.model.PassSystemKind
import com.example.model.PlayerProfile
import com.example.model.RangerMoveCatalog
import com.example.model.SeasonPassTrackId
import com.example.model.SeasonalPodCatalog
import com.example.model.SpecialOpsCatalog
import com.example.ui.components.CommandCenterBottomNavBar
import com.example.ui.components.CommandCenterNavRail
import com.example.ui.components.CommandNavItem
import com.example.ui.screens.BattlePassScreen
import com.example.ui.screens.BattleTowerScreen
import com.example.ui.screens.ExpeditionHubScreen
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.GameDashboardData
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
 * Comprehensive verification suite for:
 * RANGER SAGA — Season Pass Separation, Tower Rewards & Earth Prime UI Overhaul.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xhdpi")
class EarthPrimeAndSeasonPassUpdateTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleDashboard(profile: PlayerProfile = PlayerProfile(userId = "test_uid")): GameDashboardData {
        return GameDashboardData(
            profile = profile,
            rangers = emptyList(),
            zords = emptyList(),
            pvpOpponents = emptyList(),
            pvpLogs = emptyList(),
            publicClans = emptyList(),
            activeClan = null,
            clanMessages = emptyList(),
            leaderboardEntries = emptyList(),
            isOfflineMode = true,
        )
    }

    // 1 & 2. Audit separation + Season Pass 1 completely untouched
    @Test
    fun seasonPass1RemainsCompletelyUntouchedAndSeparatedFromTowerBattlePasses() {
        val sp1 = SeasonPassTrackId.GENERAL
        assertEquals(PassSystemKind.SEASON_PASS, sp1.systemKind)
        assertEquals(100, sp1.xpPerRank)
        assertEquals(20_000L, sp1.maxBaseXp)
        assertEquals("F_", sp1.claimPrefix)
        assertEquals("P_201", sp1.prestigeClaimKey(201))

        val sp1Ranks = BattlePassCatalog.ranksForTrack(sp1)
        assertEquals(200, sp1Ranks.size)
        assertEquals(100, sp1Ranks.first().requiredXp)
        assertEquals(20_000, sp1Ranks.last().requiredXp)
        // Verify original Season Pass 1 landmark rewards are intact
        assertEquals("suit_mmpr_red_dragon_shield", sp1Ranks[4].suitFormId)
        assertNull(sp1Ranks[14].suitFormId)
        assertEquals(150L, sp1Ranks[14].gridCreds)

        // Separation check: Season Passes vs Tower Battle Passes
        val seasonTracks = BattlePassCatalog.seasonPassTracks
        val towerTracks = BattlePassCatalog.towerBattlePassTracks
        assertEquals(7, seasonTracks.size) // SP1 + 6 color passes
        assertEquals(6, towerTracks.size) // Standard + Advanced + Galaxy + Aquitar Red + Aquitar Black + Astro Starlight Towers
        assertFalse(SeasonPassTrackId.STANDARD_TOWER in seasonTracks)
        assertFalse(SeasonPassTrackId.ADVANCED_TOWER in seasonTracks)
        assertFalse(SeasonPassTrackId.GALAXY_TOWER in seasonTracks)
        assertEquals(SeasonPassTrackId.STANDARD_TOWER, BattlePassCatalog.battlePassForTower(BattleTowerId.STANDARD))
        assertEquals(SeasonPassTrackId.ADVANCED_TOWER, BattlePassCatalog.battlePassForTower(BattleTowerId.ADVANCED))
        assertNull(BattlePassCatalog.battlePassForTower(BattleTowerId.EXPERT_LORD_ZEDD))
    }

    // 3, 4 & 6. All six color-themed Season Passes: unique identity, color-aligned Rangers/crystals, tuned 125 XP/rank
    @Test
    fun sixColorSeasonPassesHaveDistinctIdentitiesColorMatchedRewardsAndTunedProgression() {
        val colorTracks = BattlePassCatalog.colorSeasonPassTracks
        assertEquals(6, colorTracks.size)
        assertEquals(GemColor.entries.toSet(), colorTracks.mapNotNull { it.gemColor }.toSet())
        assertEquals(6, colorTracks.map { it.id }.toSet().size)
        assertEquals(6, colorTracks.map { it.claimPrefix }.toSet().size)

        colorTracks.forEach { track ->
            val expectedColor = requireNotNull(track.gemColor)
            val theme = ColorSeasonPassCatalog.themeSpec(track)
            assertNotNull("Missing theme spec for ${track.id}", theme)
            assertEquals(expectedColor, theme!!.gemColor)

            // Tuned progression: 125 XP/rank (25,000 max base XP), moderately slower than SP1's 100 XP/rank
            assertEquals(ColorSeasonPassCatalog.COLOR_PASS_XP_PER_RANK, track.xpPerRank)
            assertEquals(125, track.xpPerRank)
            assertEquals(25_000L, track.maxBaseXp)

            val ranks = BattlePassCatalog.ranksForTrack(track)
            assertEquals(200, ranks.size)
            assertEquals(125, ranks.first().requiredXp)
            assertEquals(25_000, ranks.last().requiredXp)

            var rangerRewardCountEarly = 0
            var rangerRewardCountMid = 0
            var rangerRewardCountLate = 0
            var crystalRewardCount = 0

            ranks.forEach { rank ->
                // Every crystal reward must match the pass's color
                if (rank.gemColor != null) {
                    assertEquals(
                        "Rank ${rank.rank} in ${track.id} has mismatched crystal color",
                        expectedColor,
                        rank.gemColor,
                    )
                    crystalRewardCount++
                }
                // Every Ranger shard or unlock must belong to a Ranger of this exact GemColor
                if (!rank.isZordShard && !rank.shardTargetId.isNullOrBlank()) {
                    val rangerColor = RangerMoveCatalog.gemColorFor(rank.shardTargetId)
                    assertEquals(
                        "Rank ${rank.rank} shard target ${rank.shardTargetId} in ${track.id} has wrong GemColor",
                        expectedColor,
                        rangerColor,
                    )
                    when {
                        rank.rank <= 60 -> rangerRewardCountEarly++
                        rank.rank <= 140 -> rangerRewardCountMid++
                        else -> rangerRewardCountLate++
                    }
                }
                rank.unlockRangerId?.let { unlockId ->
                    val rangerColor = RangerMoveCatalog.gemColorFor(unlockId)
                    assertEquals(
                        "Rank ${rank.rank} unlock $unlockId in ${track.id} has wrong GemColor",
                        expectedColor,
                        rangerColor,
                    )
                }
            }

            // Rewards must be well-distributed throughout the track (not concentrated at the end)
            assertTrue("Early ranger rewards missing in ${track.id}", rangerRewardCountEarly >= 5)
            assertTrue("Mid ranger rewards missing in ${track.id}", rangerRewardCountMid >= 5)
            assertTrue("Late ranger rewards missing in ${track.id}", rangerRewardCountLate >= 5)
            assertTrue("Color crystal rewards missing in ${track.id}", crystalRewardCount >= 30)
        }
    }

    // 5 & 6. Three-choice Battlizer finale structure & exclusive acquisition audit
    @Test
    fun colorPassesConcludeWithThreeChoiceBattlizerStructureAndZeroAlternateSources() {
        BattlePassCatalog.colorSeasonPassTracks.forEach { track ->
            val selection = ColorSeasonPassCatalog.battlizerSelectionFor(track)
            assertNotNull("Missing Battlizer selection for ${track.id}", selection)
            assertEquals(3, selection!!.slots.size)
            assertEquals(listOf(1, 2, 3), selection.slots.map { it.slotIndex })
            assertEquals(track.gemColor, selection.gemColor)

            // Reserved future slots must NOT be claimable as fake rewards
            val maxedProfile = PlayerProfile(
                userId = "max_tester",
                passXpByTrack = mapOf(track.id to track.maxBaseXp),
            )
            assertTrue(ColorSeasonPassCatalog.isSelectionUnlocked(maxedProfile, track))
            selection.slots.filterIsInstance<BattlizerChoiceSlot.ReservedFuture>().forEach { reserved ->
                assertFalse(
                    ColorSeasonPassCatalog.canClaimBattlizerChoice(maxedProfile, track, "slot_${reserved.slotIndex}"),
                )
            }
        }

        // Exclusive source audit: no Battlizer exists in Cred Shop, Expedition Shop, Special Ops Shop, Supply Pods, or Tower Milestones
        val battlizerToken = "battlizer"
        assertTrue(
            BattlePassCatalog.suitForms
                .filterNot { it.unlockSourceLabel.contains("Season Pass", ignoreCase = true) }
                .none { it.name.contains(battlizerToken, ignoreCase = true) },
        )
        assertTrue(BattlePassCatalog.credOfferings.none { it.title.contains(battlizerToken, ignoreCase = true) })
        assertTrue(ExpeditionShopCatalog.allListings.none { it.title.contains(battlizerToken, ignoreCase = true) })
        assertTrue(SpecialOpsCatalog.shopListings.none { it.title.contains(battlizerToken, ignoreCase = true) })
        assertTrue(SeasonalPodCatalog.pods.none { it.name.contains(battlizerToken, ignoreCase = true) })
        assertTrue(BattleTowerCatalog.milestones.none { it.rewardLabel.contains(battlizerToken, ignoreCase = true) })
    }

    // 7. Tower clears advance their associated Tower Battle Pass directly while preserving active Season Pass
    @Test
    fun clearingTowerAdvancesAssociatedTowerBattlePassDirectly() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val repo = OfflineGameRepository(ctx)
        repo.ensurePlayerInitialized()
        val initial = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        repo.setActiveSeasonPass(initial, SeasonPassTrackId.COLOR_RED)
        val armed = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        val result = repo.recordBattleTowerOutcome(
            profile = armed,
            towerId = BattleTowerId.STANDARD,
            floor = 1,
            victory = true,
            usedModifierIds = emptyList(),
            hiddenZordTriggered = false,
            hiddenZordDefeated = false,
        )
        assertTrue(result.isSuccess)
        val updated = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val stdPassXp = updated.passXpByTrack[SeasonPassTrackId.STANDARD_TOWER.id] ?: 0L
        val redPassXp = updated.passXpByTrack[SeasonPassTrackId.COLOR_RED.id] ?: 0L
        assertTrue("Standard Tower Battle Pass XP should increase on Standard Tower clear", stdPassXp > 0L)
        assertTrue("Active Crimson Season Pass XP should also advance", redPassXp > 0L)
    }

    // UI Test: BattlePassScreen shows SP1 + 6 Color Passes, omits Tower Battle Passes, opens 3-choice Battlizer dialog
    @Test
    fun seasonPassScreenSeparatesTowerPassesAndDisplaysColorPassBattlizerSelection() {
        val data = sampleDashboard()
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

        composeRule.onNodeWithTag("pass_track_chip_${SeasonPassTrackId.GENERAL.id}").assertExists()
        composeRule.onNodeWithTag("pass_track_chip_${SeasonPassTrackId.COLOR_RED.id}").assertExists()
        composeRule.onNodeWithTag("pass_track_chip_${SeasonPassTrackId.COLOR_GOLD.id}").assertExists()
        // Tower Battle Passes must NOT appear in Season Pass screen
        composeRule.onNodeWithTag("pass_track_chip_${SeasonPassTrackId.STANDARD_TOWER.id}").assertDoesNotExist()
        composeRule.onNodeWithTag("pass_track_chip_${SeasonPassTrackId.ADVANCED_TOWER.id}").assertDoesNotExist()

        // Switch to Crimson Color Season Pass and open 3-choice Battlizer Finale dialog
        composeRule.onNodeWithTag("pass_track_chip_${SeasonPassTrackId.COLOR_RED.id}").performClick()
        composeRule.onNodeWithTag("battlizer_finale_card_${SeasonPassTrackId.COLOR_RED.id}").assertIsDisplayed()
        composeRule.onNodeWithTag("open_battlizer_selection_${SeasonPassTrackId.COLOR_RED.id}").performClick()
        composeRule.onNodeWithTag("battlizer_selection_dialog_${SeasonPassTrackId.COLOR_RED.id}").assertIsDisplayed()
        composeRule.onNodeWithTag("battlizer_choice_slot_${SeasonPassTrackId.COLOR_RED.id}_1").assertIsDisplayed()
        composeRule.onNodeWithTag("battlizer_choice_slot_${SeasonPassTrackId.COLOR_RED.id}_2").assertIsDisplayed()
        composeRule.onNodeWithTag("battlizer_choice_slot_${SeasonPassTrackId.COLOR_RED.id}_3").assertIsDisplayed()
    }

    // UI Test: BattleTowerScreen Xbox 360 Blades horizontal cycling + embedded Tower Battle Pass banners/modal
    @Test
    fun battleTowerScreenUsesHorizontalBladesAndEmbedsTowerBattlePasses() {
        val data = sampleDashboard()
        var currentTower by mutableStateOf(BattleTowerId.STANDARD)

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

        // Standard Tower Blade active + single Battle Pass button (no duplicate banner) + Launch CTA visible without scrolling
        composeRule.onNodeWithTag("tower_blades_root").assertIsDisplayed()
        composeRule.onNodeWithTag("tower_active_blade_${BattleTowerId.STANDARD.key}").assertIsDisplayed()
        composeRule.onNodeWithTag("tower_battle_pass_banner_${SeasonPassTrackId.STANDARD_TOWER.id}").assertDoesNotExist()
        composeRule.onNodeWithTag("tower_battle_pass_button_${BattleTowerId.STANDARD.key}").assertIsDisplayed()
        composeRule.onNodeWithTag("launch_battle_tower_button").assertIsDisplayed()

        // Tap single Battle Pass button -> opens Tower Battle Pass Modal
        composeRule.onNodeWithTag("tower_battle_pass_button_${BattleTowerId.STANDARD.key}").performClick()
        composeRule.onNodeWithTag("tower_battle_pass_modal_${SeasonPassTrackId.STANDARD_TOWER.id}").assertIsDisplayed()
        composeRule.onNodeWithTag("close_tower_battle_pass_modal").performClick()

        // Horizontal Next Blade -> Advanced Tower + single Battle Pass button
        composeRule.onNodeWithTag("tower_blade_next").performClick()
        composeRule.onNodeWithTag("tower_active_blade_${BattleTowerId.ADVANCED.key}").assertIsDisplayed()
        composeRule.onNodeWithTag("tower_battle_pass_button_${BattleTowerId.ADVANCED.key}").assertIsDisplayed()
        composeRule.onNodeWithTag("launch_battle_tower_button").assertIsDisplayed()

        // Horizontal Next Blade -> Expert Lord Zedd Tower + Modifiers card
        composeRule.onNodeWithTag("tower_blade_next").performClick()
        composeRule.onNodeWithTag("tower_active_blade_${BattleTowerId.EXPERT_LORD_ZEDD.key}").assertIsDisplayed()
        composeRule.onNodeWithTag("expert_tower_modifiers_card").assertIsDisplayed()
        composeRule.onNodeWithTag("launch_battle_tower_button").assertIsDisplayed()

        // Horizontal Prev Blade -> returns to Advanced Tower
        composeRule.onNodeWithTag("tower_blade_prev").performClick()
        composeRule.onNodeWithTag("tower_active_blade_${BattleTowerId.ADVANCED.key}").assertIsDisplayed()
    }

    // UI Test: Earth Prime Hub keeps Expeditions & Towers separate and uses horizontal Blades in Expeditions
    @Test
    fun earthPrimeHubUsesBladesForExpeditionsAndKeepsTowersSeparate() {
        val data = sampleDashboard()
        val visible = ExpeditionCatalog.visibleExpeditions(data.profile)
        val firstExp = visible[0]
        val secondExp = visible[1]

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

        // Header shows EARTH PRIME and separate EXPEDITIONS / TOWERS tabs
        composeRule.onNodeWithTag("earth_prime_header_title").assertIsDisplayed()
        composeRule.onNodeWithText("EARTH PRIME").assertIsDisplayed()
        composeRule.onNodeWithTag("exp_tab_missions").assertIsDisplayed()
        composeRule.onNodeWithTag("exp_tab_towers").assertIsDisplayed()

        // Expeditions Blades active and cycling horizontally without scrolling
        composeRule.onNodeWithTag("expedition_blades_root").assertIsDisplayed()
        composeRule.onNodeWithTag("expedition_active_blade_${firstExp.id}").assertIsDisplayed()
        composeRule.onNodeWithTag("expedition_blade_next").performClick()
        composeRule.onNodeWithTag("expedition_active_blade_${secondExp.id}").assertIsDisplayed()

        // Switching to TOWERS tab displays separate Tower Blades
        composeRule.onNodeWithTag("exp_tab_towers").performClick()
        composeRule.onNodeWithTag("tower_blades_root").assertIsDisplayed()
    }

    // UI Test: Navigation bar uses Earth Prime on wide layout and Earth P. on compact layout
    @Test
    fun navChromeDisplaysEarthPrimeAndCompactEarthPAppropriately() {
        val items = listOf(
            CommandNavItem("command", "Command", Icons.Filled.Home, false, {}),
            CommandNavItem("clans", "Earth Prime", Icons.Filled.Explore, true, {}, compactLabel = "Earth P."),
        )

        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(width = 360.dp, height = 80.dp)) {
                    CommandCenterBottomNavBar(items = items)
                }
            }
        }
        composeRule.onNodeWithText("EARTH P.").assertIsDisplayed()
    }

    @Test
    fun navRailDisplaysFullEarthPrimeLabel() {
        val items = listOf(
            CommandNavItem("command", "Command", Icons.Filled.Home, false, {}),
            CommandNavItem("clans", "Earth Prime", Icons.Filled.Explore, true, {}, compactLabel = "Earth P."),
        )

        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(width = 120.dp, height = 300.dp)) {
                    CommandCenterNavRail(items = items)
                }
            }
        }
        composeRule.onNodeWithText("EARTH PRIME").assertIsDisplayed()
    }
}
