package com.example

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.EventClockTimeSource
import com.example.model.EventRotationCatalog
import com.example.model.ServerControlledEventClock
import com.example.model.SpecialCampaignCatalog
import com.example.ui.screens.EventsScreen
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.GameDashboardData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EventBannerIdentityTest {

    @get:Rule
    val composeRule = createComposeRule()

    @After
    fun tearDown() {
        ServerControlledEventClock.resetForTesting()
    }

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
    fun allTenEventBanners_areDistinctAndExcludeGenericOrMisassignedArt() {
        val charEvents = SpecialCampaignCatalog.eventCampaigns
        val zordEvents = SpecialCampaignCatalog.zordEventCampaigns

        assertEquals("Expected 5 character events", 5, charEvents.size)
        assertEquals("Expected 5 zord events", 5, zordEvents.size)

        val forbiddenGenericBanners = setOf(
            R.drawable.img_pixel_events_banner,
            R.drawable.img_pixel_command_backdrop,
            R.drawable.img_pixel_pass_banner,
            R.drawable.img_pixel_arena_cityscape,
            R.drawable.img_campaign_act1_poster,
        )

        val allBannerResIds = charEvents.map { it.bannerRes } + zordEvents.map { it.bannerRes }
        assertEquals("All 10 event banners must be distinct (no shared or duplicated art)", 10, allBannerResIds.toSet().size)

        charEvents.forEach { evt ->
            assertTrue("Banner ID for ${evt.id} must be non-zero", evt.bannerRes != 0)
            assertFalse(
                "Character event ${evt.id} must not use generic/shared banner",
                evt.bannerRes in forbiddenGenericBanners,
            )
        }

        zordEvents.forEach { evt ->
            assertTrue("Banner ID for ${evt.id} must be non-zero", evt.bannerRes != 0)
            assertFalse(
                "Zord event ${evt.id} must not use generic/shared/act-poster banner",
                evt.bannerRes in forbiddenGenericBanners,
            )
        }

        // Exact expected assignments
        assertEquals(R.drawable.img_event_banner_in_space_silver, SpecialCampaignCatalog.inSpaceSilverEvent.bannerRes)
        assertEquals(R.drawable.img_event_banner_ninjor, SpecialCampaignCatalog.ninjorEvent.bannerRes)
        assertEquals(R.drawable.img_event_banner_mmpr_pink, SpecialCampaignCatalog.mmprPinkEvent.bannerRes)
        assertEquals(R.drawable.img_event_banner_zeo_auric, SpecialCampaignCatalog.zeoAuricEvent.bannerRes)
        assertEquals(R.drawable.img_event_banner_magna_defender, SpecialCampaignCatalog.magnaDefenderEvent.bannerRes)

        assertEquals(R.drawable.img_event_banner_white_falconzord, SpecialCampaignCatalog.whiteFalconZordEvent.bannerRes)
        assertEquals(R.drawable.img_event_banner_red_dragon_zord, SpecialCampaignCatalog.redDragonThunderZordEvent.bannerRes)
        assertEquals(R.drawable.img_event_banner_condor_galactazord, SpecialCampaignCatalog.condorGalactazordEvent.bannerRes)
        assertEquals(R.drawable.img_event_banner_dragonzord, SpecialCampaignCatalog.dragonzordEvent.bannerRes)
        assertEquals(R.drawable.img_event_banner_mega_winger, SpecialCampaignCatalog.megaWingerEvent.bannerRes)

        // Specifically verify Condor Galactazord does not share Red Dragon's banner
        assertNotEquals(
            SpecialCampaignCatalog.redDragonThunderZordEvent.bannerRes,
            SpecialCampaignCatalog.condorGalactazordEvent.bannerRes,
        )
    }

    @Test
    fun allTenEventBannerDrawables_decodeToExactBannerAspectDimensions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val resources = context.resources

        val allBanners = SpecialCampaignCatalog.eventCampaigns.map { it.id to it.bannerRes } +
            SpecialCampaignCatalog.zordEventCampaigns.map { it.id to it.bannerRes }

        allBanners.forEach { (eventId, resId) ->
            val bitmap = BitmapFactory.decodeResource(resources, resId)
            assertNotNull("Banner drawable for $eventId must decode cleanly", bitmap)
            assertEquals("Banner width for $eventId must match 1376px hero layout", 1376, bitmap!!.width)
            assertEquals("Banner height for $eventId must match 580px (16:6.75) hero layout", 580, bitmap.height)
            bitmap.recycle()
        }
    }

    @Test
    fun weeklyEventRotation_preservesDistinctEventBannersAcrossFull15WeekCycle() {
        val baseMonday = EventRotationCatalog.EPOCH_MONDAY_ANCHOR_MS + 2900L * EventRotationCatalog.WEEK_DURATION_MS
        val observedCharBanners = mutableMapOf<String, Int>()
        val observedZordBanners = mutableMapOf<String, Int>()

        for (offset in 0 until 15) {
            val epoch = baseMonday + offset * EventRotationCatalog.WEEK_DURATION_MS + 3_600_000L
            val rotation = EventRotationCatalog.activeRotationFor(epochMs = epoch, isServerControlled = true)

            assertEquals(2, rotation.activeRotatingSlotCount)
            assertNotEquals(rotation.characterEvent.bannerRes, rotation.zordEvent.bannerRes)

            val prevCharBanner = observedCharBanners.putIfAbsent(rotation.characterEvent.id, rotation.characterEvent.bannerRes)
            if (prevCharBanner != null) {
                assertEquals(
                    "Returning event ${rotation.characterEvent.id} must retain identical bannerRes",
                    prevCharBanner,
                    rotation.characterEvent.bannerRes,
                )
            }

            val prevZordBanner = observedZordBanners.putIfAbsent(rotation.zordEvent.id, rotation.zordEvent.bannerRes)
            if (prevZordBanner != null) {
                assertEquals(
                    "Returning zord event ${rotation.zordEvent.id} must retain identical bannerRes",
                    prevZordBanner,
                    rotation.zordEvent.bannerRes,
                )
            }

            // Permanent Zord Events always present with their distinct banners
            assertEquals(2, rotation.permanentZordEvents.size)
            val permBanners = rotation.permanentZordEvents.map { it.bannerRes }.toSet()
            assertEquals(2, permBanners.size)
        }

        assertEquals(5, observedCharBanners.size)
        assertEquals(3, observedZordBanners.size)
        assertEquals(8, (observedCharBanners.values + observedZordBanners.values).toSet().size)
    }

    @Test
    fun eventsScreen_rendersActiveCharacterAndZordBannersAndPreservesOpenToggleAfterRotation() {
        val weekOffsetEpoch = EventRotationCatalog.EPOCH_MONDAY_ANCHOR_MS +
            2902L * EventRotationCatalog.WEEK_DURATION_MS +
            12_000_000L

        ServerControlledEventClock.installTimeSourceForTesting(
            object : EventClockTimeSource {
                override fun wallClockEpochMs(): Long = weekOffsetEpoch
                override fun monotonicElapsedMs(): Long = 100L
            },
        )
        ServerControlledEventClock.recordServerEpochMs(weekOffsetEpoch)

        val rotation = EventRotationCatalog.activeRotationFor()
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

        // Active Character Event card renders & expands cleanly
        val charCardTag = "character_event_card_${rotation.characterEvent.id}"
        val charToggleTag = "event_campaign_toggle_${rotation.characterEvent.id}"
        composeRule.onNodeWithTag("events_screen_list").performScrollToNode(hasTestTag(charCardTag))
        composeRule.onNodeWithTag(charCardTag).assertIsDisplayed()
        composeRule.onNodeWithText(rotation.characterEvent.chapter.title).assertIsDisplayed()
        composeRule.onNodeWithTag(charToggleTag).assertTextContains("OPEN")
        composeRule.onNodeWithTag(charToggleTag).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(charToggleTag).assertTextContains("HIDE")
        composeRule.onNodeWithTag(charToggleTag).performClick()
        composeRule.waitForIdle()

        // Active Rotating Zord Event card renders & expands cleanly
        val zordCardTag = "zord_event_campaign_card_${rotation.zordEvent.id}"
        val zordToggleTag = "zord_event_campaign_toggle_${rotation.zordEvent.id}"
        composeRule.onNodeWithTag("events_screen_list").performScrollToNode(hasTestTag(zordCardTag))
        composeRule.onNodeWithTag(zordCardTag).assertIsDisplayed()
        composeRule.onNodeWithText(rotation.zordEvent.title).assertIsDisplayed()
        composeRule.onNodeWithTag(zordToggleTag).assertTextContains("OPEN")
        composeRule.onNodeWithTag(zordToggleTag).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(zordToggleTag).assertTextContains("HIDE")
    }
}
