package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.EventRotationCatalog
import com.example.model.SpecialCampaignCatalog
import com.example.ui.screens.BannerOpenToggleButton
import com.example.ui.screens.EarthPrimeActDropdownCard
import com.example.ui.screens.EventsScreen
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.GameDashboardData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BannerDimensionsAndOpenButtonTest {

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
    fun bannerOpenToggleButton_hasConsistentSizeAndTogglesBetweenOpenAndHide() {
        composeRule.setContent {
            RangerSagaTheme {
                var isExpanded by remember { mutableStateOf(false) }
                BannerOpenToggleButton(
                    expanded = isExpanded,
                    onToggle = { isExpanded = !isExpanded },
                    testTag = "test_banner_toggle",
                )
            }
        }

        val buttonNode = composeRule.onNodeWithTag("test_banner_toggle")
        buttonNode.assertIsDisplayed()
        buttonNode.assertTextContains("OPEN")

        val bounds = buttonNode.getUnclippedBoundsInRoot()
        assertEquals(74.dp.value, bounds.width.value, 1.5f)
        assertEquals(34.dp.value, bounds.height.value, 1.5f)

        // Click to expand
        buttonNode.performClick()
        composeRule.waitForIdle()

        buttonNode.assertTextContains("HIDE")
        val expandedBounds = buttonNode.getUnclippedBoundsInRoot()
        // Width and height remain rock-solid without layout shift
        assertEquals(bounds.width.value, expandedBounds.width.value, 1.5f)
        assertEquals(bounds.height.value, expandedBounds.height.value, 1.5f)

        // Click to collapse
        buttonNode.performClick()
        composeRule.waitForIdle()
        buttonNode.assertTextContains("OPEN")
    }

    @Test
    fun mainBannerAndEventBanners_renderAuditedConsistentOpenButtons() {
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

        // 1. Main banner is present with its updated header texts
        composeRule.onNodeWithTag("events_hub_banner_card").assertIsDisplayed()
        composeRule.onNodeWithText("COMMAND CENTER EVENTS CONSOLE").assertIsDisplayed()
        composeRule.onNodeWithText("CHARACTER UNLOCK EVENTS").assertIsDisplayed()

        // 2. Character Event Banner toggle button (active rotating Character Event slot)
        val firstCharEvent = EventRotationCatalog.activeRotationFor().characterEvent
        val charToggleNode = composeRule.onNodeWithTag("event_campaign_toggle_${firstCharEvent.id}")
        charToggleNode.assertIsDisplayed()
        charToggleNode.assertTextContains("OPEN")

        val charBounds = charToggleNode.getUnclippedBoundsInRoot()
        assertEquals("Character event open button width must be consistent 74dp", 74.dp.value, charBounds.width.value, 1.5f)
        assertEquals("Character event open button height must be consistent 34dp", 34.dp.value, charBounds.height.value, 1.5f)

        // Toggle character event
        charToggleNode.performClick()
        composeRule.waitForIdle()
        charToggleNode.assertTextContains("HIDE")
        charToggleNode.performClick()
        composeRule.waitForIdle()
        charToggleNode.assertTextContains("OPEN")
    }

    @Test
    fun earthPrimeActBanner_sharesIdenticalOpenButtonSizeWithEventBanners() {
        val data = buildTestDashboardData()
        val act1 = EarthPrimeCampaignCatalog.acts.first()

        composeRule.setContent {
            RangerSagaTheme {
                EarthPrimeActDropdownCard(
                    act = act1,
                    profile = data.profile,
                    onLaunchActMission = { _, _ -> },
                    onSelectDifficulty = { _, _ -> },
                    onClaimActMilestone = { _, _ -> },
                    onClaimActChallenge = { _, _ -> },
                    onClaimActMastery = {},
                    onReplayCutscene = {},
                )
            }
        }

        composeRule.waitForIdle()

        val actToggleNode = composeRule.onNodeWithTag("earth_prime_act_toggle_${act1.id}")
        actToggleNode.assertIsDisplayed()
        actToggleNode.assertTextContains("OPEN")

        val actBounds = actToggleNode.getUnclippedBoundsInRoot()
        assertEquals("Act banner open button width must match 74dp standard", 74.dp.value, actBounds.width.value, 1.5f)
        assertEquals("Act banner open button height must match 34dp standard", 34.dp.value, actBounds.height.value, 1.5f)

        actToggleNode.performClick()
        composeRule.waitForIdle()
        actToggleNode.assertTextContains("HIDE")
    }
}
