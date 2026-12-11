package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.MachineMoonBaseStoryPresentationCatalog
import com.example.model.RewardCardVisualKind
import com.example.model.RewardToastItem
import com.example.ui.components.ComicCutsceneOverlay
import com.example.ui.components.LivingGraphicNovelOverlay
import com.example.ui.presentation.LivingGraphicNovelDirector
import com.example.ui.presentation.LivingGraphicNovelHost
import com.example.ui.presentation.PresentationCategory
import com.example.ui.presentation.PresentationEvent
import com.example.ui.presentation.PresentationEventAdapters
import com.example.ui.presentation.PresentationLevel
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerSagaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Robolectric + Compose UI verification suite for Ranger Saga's unified 4-Level
 * Living Graphic Novel System and upgraded Campaign / Machine Moon Base overlays.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LivingGraphicNovelRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun hostRendersAllFourPresentationLevelsWithInteractiveSkipAndContinue() {
        val director = LivingGraphicNovelDirector()
        var l4Completed = false

        // Enqueue L1 compact, L2 mission reveal, L3 Ranger signature unlock, and L4 campaign sequence
        director.enqueue(
            PresentationEvent(
                id = "ui_l1",
                eventKey = "ui_l1",
                level = PresentationLevel.LEVEL_1_COMPACT,
                category = PresentationCategory.NOTIFICATION,
                kicker = "GRID NOTICE",
                title = "Sector Ping",
                body = "Routine relay check complete.",
                autoDismissMs = null,
            ),
        )
        director.enqueue(
            PresentationEventAdapters.forMissionCompletion(
                missionId = "act1_m1_grid_arrival",
                missionTitle = "Grid Arrival",
                starsEarned = 3,
                rewardItems = listOf(
                    RewardToastItem(RewardCardVisualKind.POWER_COINS, "Power Coins", "+1200", accentColor = MorphinGold),
                    RewardToastItem(RewardCardVisualKind.MORPHIN_CRYSTALS, "Crystals", "+150", accentColor = CyberCyan),
                ),
                leadRangerId = "dairanger_red",
            ),
        )
        director.enqueue(
            PresentationEventAdapters.forRangerUnlock(
                rangerId = "mmpr_green",
            ),
        )
        director.enqueue(
            PresentationEventAdapters.fromCampaignScene(
                scene = requireNotNull(EarthPrimeCampaignCatalog.act2.missions.first { it.id == "act2_m11_shuttle_evacuation" }.outroScene),
                missionId = "act2_m11_shuttle_evacuation",
                onComplete = { l4Completed = true },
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

        // Priority preemption: L2 preempted L1; L4 & L3 queued ahead of re-queued L1!
        // First active is L2 Animated Reveal
        composeRule.onNodeWithTag("lgn_level2_reveal").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_scene_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_reward_card_power_coins").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_continue_button").performClick()
        composeRule.waitForIdle()

        // Next in priority order: L4 Full Graphic Novel Sequence (Act II Shuttle Finale)
        composeRule.onNodeWithTag("lgn_level4_sequence").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_scene_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_skip_button").performClick()
        composeRule.waitForIdle()
        assertTrue("L4 skip must trigger completion callback cleanly", l4Completed)

        // Next in priority order: L3 Signature Cinematic Reveal (MMPR Green)
        composeRule.onNodeWithTag("lgn_level3_cinematic").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_scene_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_skip_button").performClick()
        composeRule.waitForIdle()

        // Finally, re-queued L1 Compact Presentation arrives without being lost!
        composeRule.onNodeWithTag("lgn_level1_compact").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_continue_button").performClick()
        composeRule.waitForIdle()

        assertNull("All four presentations should be cleanly dismissed", director.state.value.activeEvent)
    }

    @Test
    fun upgradedMachineMoonBaseOverlayRendersLiveStageAndPreservesTestTags() {
        var dismissed = false
        val floor6Intro = MachineMoonBaseStoryPresentationCatalog.bossConfrontationSequence(6)

        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(412.dp, 892.dp)) {
                    LivingGraphicNovelOverlay(
                        presentation = floor6Intro,
                        onDismiss = { dismissed = true },
                        floorIndex = 6,
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("living_graphic_novel_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_scene_canvas").assertIsDisplayed()
        // Advance through 2-beat boss intro to dismiss
        composeRule.onNodeWithTag("living_graphic_novel_continue_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("living_graphic_novel_continue_button").performClick()
        composeRule.waitForIdle()
        assertTrue(dismissed)
    }

    @Test
    fun upgradedComicCutsceneOverlayEmbedsLiveStageAndPreservesControls() {
        var finishCalls = 0
        val scene = EarthPrimeCampaignCatalog.act1.missions.first().introScene

        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(412.dp, 892.dp)) {
                    ComicCutsceneOverlay(
                        scene = scene,
                        confirmLabel = "DEPLOY",
                        onFinish = { finishCalls += 1 },
                        onSkip = { finishCalls += 1 },
                        missionId = EarthPrimeCampaignCatalog.act1.missions.first().id,
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("comic_cutscene_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("lgn_scene_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("cutscene_skip_button").performClick()
        composeRule.waitForIdle()
        assertEquals(1, finishCalls)
    }
}
