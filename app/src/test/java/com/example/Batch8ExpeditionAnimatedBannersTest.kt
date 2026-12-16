package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.AuricConquerorRules
import com.example.model.BattleTowerId
import com.example.model.ExpeditionBiome
import com.example.model.ExpeditionCatalog
import com.example.model.GameCatalog
import com.example.ui.components.ExpeditionBannerComposition
import com.example.ui.components.ExpeditionBannerMotionClock
import com.example.ui.components.ExpeditionPixelSceneCanvas
import com.example.ui.components.biomeBackdropDrawable
import com.example.ui.hd2d.ApprovedRangerArtworkRegistry
import com.example.ui.hd2d.OverhaulPipelineCatalog
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.anim.HdZordAnimState
import com.example.ui.screens.ExpeditionHubScreen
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
import kotlin.math.abs

/**
 * Batch 8 — Expedition Animated Banners verification suite.
 *
 * Verifies:
 * 1. Correct Expedition banner backdrop, featured Ranger, and signature Turbo vehicle/Zord assignments.
 * 2. Prominent, non-clipped Turbo Ranger & vehicle visibility at normal mobile & Galaxy S25 densities.
 * 3. Consistent Ranger scale across all 7 Expedition banners (while preserving Auric's 1.25x ratio).
 * 4. Zord/vehicle proportions, grounded shadows, and zero-border-gap backdrop composition.
 * 5. Exact 60-second harmonic loop continuity, smooth C1 burst envelopes, and flicker-free alpha curves.
 * 6. Existing Expedition Hub blade navigation and deploy/banner regression safety.
 * 7. Responsive layout and 135% universal font scaling on compact (360x640) and Galaxy S25 (412x915) viewports.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Batch8ExpeditionAnimatedBannersTest {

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
    fun expeditionBannerAssets_allSevenBiomesAndExpeditionsMapToDistinctVerifiedArtworkAndVehicles() {
        val biomes = ExpeditionBiome.entries
        assertEquals("Expected 7 Expedition biomes", 7, biomes.size)

        val backdropIds = biomes.map { biomeBackdropDrawable(it) }
        assertEquals("Every biome must have a unique 16:9 backdrop drawable", biomes.size, backdropIds.toSet().size)
        backdropIds.forEach { resId ->
            assertTrue("Backdrop resource ID must be valid", resId != 0)
        }

        val expeditions = ExpeditionCatalog.allExpeditions
        assertEquals("Expected 7 Expedition definitions", 7, expeditions.size)

        val showcaseZordKeys = mutableSetOf<String>()
        expeditions.forEach { exp ->
            val rangerDef = GameCatalog.getRanger(exp.featuredRangerId)
            assertNotNull("Featured Ranger must exist for ${exp.id}", rangerDef)
            val rangerArt = ApprovedRangerArtworkRegistry.resolveForRanger(exp.featuredRangerId)
            val rangerHd = HdSpriteAnimationRegistry.resolveRangerPackage(exp.featuredRangerId)
            assertTrue(
                "Featured Ranger ${exp.featuredRangerId} must have approved artwork or HD sheet",
                rangerArt != null || rangerHd != null,
            )

            val showcaseZordId = ExpeditionBannerComposition.defaultShowcaseZordId(exp.id, exp.featuredRangerId)
            assertNotNull("Expedition ${exp.id} must resolve a showcase vehicle/Zord", showcaseZordId)
            val zordDef = GameCatalog.getZord(showcaseZordId!!)
            assertNotNull("Showcase Zord $showcaseZordId must exist in GameCatalog", zordDef)

            val defaultForm = ExpeditionBannerComposition.defaultShowcaseZordFormId(exp.id)
            val zordArt = OverhaulPipelineCatalog.resolveForZord(showcaseZordId, defaultForm)
            val zordHd = HdSpriteAnimationRegistry.resolveZordPackage(showcaseZordId, defaultForm)
            assertTrue(
                "Showcase Zord $showcaseZordId (form='$defaultForm') must have approved artwork or HD sheet",
                zordArt != null || zordHd != null,
            )
            showcaseZordKeys += "$showcaseZordId:$defaultForm"
        }

        assertEquals(
            "All 7 Expeditions must showcase distinct signature Zord/vehicle identities",
            expeditions.size,
            showcaseZordKeys.size,
        )
        assertEquals(
            "Divatox's Subcraft Vault must showcase Robo Racer in Patrol Cruiser form by default",
            "cruiser",
            ExpeditionBannerComposition.defaultShowcaseZordFormId("exp_turbo_prestige_phantom"),
        )
    }

    @Test
    fun turboRangersAndVehicles_areProminentCoherentAndUnclippedAtMobileAndGalaxyS25Densities() {
        // Test across compact mobile (300x132 dp @ 2.0x) and Samsung Galaxy S25 (340x180 dp @ 3.0x & 3.5x)
        val viewports = listOf(
            Triple("Compact 2x", 300f * 2.0f, 132f * 2.0f),
            Triple("Galaxy S25 3x", 340f * 3.0f, 180f * 3.0f),
            Triple("Galaxy S25 3.5x", 340f * 3.5f, 180f * 3.5f),
        )
        val turboExpeditions = ExpeditionCatalog.allExpeditions.filter { it.isFeaturedSeason }
        assertEquals("Expected 6 Turbo Season expeditions (5 featured + 1 prestige)", 6, turboExpeditions.size)

        viewports.forEach { (label, w, h) ->
            turboExpeditions.forEach { exp ->
                val zordId = ExpeditionBannerComposition.defaultShowcaseZordId(exp.id, exp.featuredRangerId)!!
                val formId = ExpeditionBannerComposition.defaultShowcaseZordFormId(exp.id)
                val layout = ExpeditionBannerComposition.computeLayout(
                    widthPx = w,
                    heightPx = h,
                    featuredRangerId = exp.featuredRangerId,
                    deployedRangerId = null,
                    zordId = zordId,
                    zordFormId = formId,
                )

                // 1. Ranger cell size scales proportionally with viewport height (never density-clamped to microscopic size!)
                val rangerHeightRatio = layout.featuredRangerDrawSizePx / h
                assertTrue(
                    "[$label/${exp.id}] Ranger cell height ratio ($rangerHeightRatio) must be >= 0.56 of banner height",
                    rangerHeightRatio >= 0.56f && rangerHeightRatio <= 0.66f,
                )

                // 2. Turbo Vehicle / Zord is prominently larger than the Ranger beside it
                val zordHeightRatio = layout.zordDrawSizePx / h
                assertTrue(
                    "[$label/${exp.id}] Turbo vehicle cell ratio ($zordHeightRatio) must be prominent (>= 0.72 of banner height)",
                    zordHeightRatio >= 0.72f,
                )
                assertTrue(
                    "[$label/${exp.id}] Vehicle/Zord draw span (${layout.zordDrawSizePx}) must exceed Ranger span (${layout.featuredRangerDrawSizePx})",
                    layout.zordDrawSizePx > layout.featuredRangerDrawSizePx * 1.25f,
                )

                // 3. Coherent horizontal separation & zero left/right clipping
                val zordCenter = requireNotNull(layout.zordCenter)
                assertTrue(
                    "[$label/${exp.id}] Featured Ranger must not clip left edge",
                    layout.featuredCenter.x - layout.featuredRangerDrawSizePx * 0.40f >= 0f,
                )
                assertTrue(
                    "[$label/${exp.id}] Turbo vehicle must not clip right edge",
                    zordCenter.x + layout.zordDrawSizePx * 0.44f <= w + 0.5f,
                )
                assertTrue(
                    "[$label/${exp.id}] Featured Ranger and Turbo vehicle must stay horizontally separated",
                    zordCenter.x - layout.featuredCenter.x >= w * 0.34f,
                )

                // 4. Zero top HUD chip overlap or bottom edge clipping
                assertTrue(
                    "[$label/${exp.id}] Ranger visible helmet (${layout.featuredVisibleTopY / h}) must stay clear of top HUD chips",
                    layout.featuredVisibleTopY >= h * 0.22f,
                )
                val zordTop = requireNotNull(layout.zordVisibleTopY)
                assertTrue(
                    "[$label/${exp.id}] Turbo vehicle visible roof (${zordTop / h}) must stay clear of top HUD chips",
                    zordTop >= h * 0.18f,
                )
                assertTrue(
                    "[$label/${exp.id}] Ground plane must stay cleanly inside lower road deck",
                    layout.featuredGroundY in (h * 0.85f)..(h * 0.94f) &&
                        layout.zordGroundY in (h * 0.85f)..(h * 0.94f),
                )
            }
        }
    }

    @Test
    fun consistentRangerScale_uniformAcrossAllSevenExpeditionBannersAndPreservesAuricRatio() {
        val w = 1020f
        val h = 540f
        val scales = ExpeditionCatalog.allExpeditions.map { exp ->
            val zordId = ExpeditionBannerComposition.defaultShowcaseZordId(exp.id, exp.featuredRangerId)
            val formId = ExpeditionBannerComposition.defaultShowcaseZordFormId(exp.id)
            ExpeditionBannerComposition.computeLayout(
                widthPx = w,
                heightPx = h,
                featuredRangerId = exp.featuredRangerId,
                zordId = zordId,
                zordFormId = formId,
            )
        }

        val referenceScale = scales.first().rangerScale
        val referenceDrawSize = scales.first().featuredRangerDrawSizePx
        scales.forEachIndexed { idx, metrics ->
            assertEquals(
                "Expedition #$idx must share identical baseline rangerScale",
                referenceScale,
                metrics.rangerScale,
                0.001f,
            )
            assertEquals(
                "Expedition #$idx featured Ranger draw size must be uniform",
                referenceDrawSize,
                metrics.featuredRangerDrawSizePx,
                0.01f,
            )
        }

        // Deployed standard Ranger matches featured Ranger scale; Auric retains exact 1.25x ratio
        val withStandardDeployed = ExpeditionBannerComposition.computeLayout(
            widthPx = w,
            heightPx = h,
            featuredRangerId = "turbo_red",
            deployedRangerId = "mmpr_green",
            zordId = "zord_turbo_red_lightning",
        )
        assertEquals(
            "Standard deployed Ranger must match featured Ranger scale",
            withStandardDeployed.featuredRangerDrawSizePx,
            withStandardDeployed.deployedRangerDrawSizePx,
            0.01f,
        )

        val withAuricDeployed = ExpeditionBannerComposition.computeLayout(
            widthPx = w,
            heightPx = h,
            featuredRangerId = "turbo_red",
            deployedRangerId = AuricConquerorRules.RANGER_ID,
            zordId = "zord_turbo_red_lightning",
        )
        assertEquals(
            "Auric the Conqueror must retain canonical 1.25x scale ratio",
            1.25f,
            withAuricDeployed.deployedRangerDrawSizePx / withAuricDeployed.featuredRangerDrawSizePx,
            0.005f,
        )
        assertTrue(
            "Auric must still stay inside top viewport bounds without clipping",
            requireNotNull(withAuricDeployed.deployedVisibleTopY) >= h * 0.14f,
        )
    }

    @Test
    fun zordProportionsAndBackdropComposition_neverExposeBordersAndAnchorShadowsProportionally() {
        // Backdrop scaleX over-crop margin must strictly exceed max horizontal parallax pan
        val horizontalMarginPerSide = (ExpeditionBannerComposition.BACKDROP_SCALE_X - 1f) / 2f
        assertTrue(
            "Backdrop scaleX over-crop ($horizontalMarginPerSide) must strictly exceed max active pan (${ExpeditionBannerComposition.MAX_ACTIVE_PAN_FRACTION})",
            horizontalMarginPerSide > ExpeditionBannerComposition.MAX_ACTIVE_PAN_FRACTION + 0.005f,
        )
        assertTrue(
            "Idle pan must be subtler than active pan",
            ExpeditionBannerComposition.MAX_IDLE_PAN_FRACTION < ExpeditionBannerComposition.MAX_ACTIVE_PAN_FRACTION,
        )

        // Compare Dino Megazord (giant static Option B) vs Red Lightning (low-profile HD vehicle) vs Mountain Blaster (tall 4x4)
        val w = 1020f
        val h = 540f
        val megazordLayout = ExpeditionBannerComposition.computeLayout(
            widthPx = w,
            heightPx = h,
            featuredRangerId = "mmpr_red",
            zordId = "zord_dino_megazord",
            zordHasHdAtlas = false,
        )
        val lowCarLayout = ExpeditionBannerComposition.computeLayout(
            widthPx = w,
            heightPx = h,
            featuredRangerId = "turbo_red",
            zordId = "zord_turbo_red_lightning",
            zordHasHdAtlas = true,
        )
        val tallTruckLayout = ExpeditionBannerComposition.computeLayout(
            widthPx = w,
            heightPx = h,
            featuredRangerId = "turbo_blue",
            zordId = "zord_turbo_mountain_blaster",
            zordHasHdAtlas = true,
        )

        assertTrue("Dino Megazord must tower prominently above MMPR Red", megazordLayout.zordDrawSizePx > megazordLayout.featuredRangerDrawSizePx * 1.20f)
        assertTrue("Low-profile Turbo sports car compensates cell padding to maintain visual presence", lowCarLayout.zordDrawSizePx >= tallTruckLayout.zordDrawSizePx)
        assertTrue("Megazord contact shadow scales proportionally to Zord draw width", megazordLayout.zordShadowRadiusX in (megazordLayout.zordDrawSizePx * 0.35f)..(megazordLayout.zordDrawSizePx * 0.45f))
        assertTrue("Ranger contact shadow scales proportionally to Ranger draw width", lowCarLayout.featuredShadowRadiusX in (lowCarLayout.featuredRangerDrawSizePx * 0.30f)..(lowCarLayout.featuredRangerDrawSizePx * 0.40f))

        // Biome ambient focal points match artwork landmarks
        val coastalFocal = ExpeditionBannerComposition.biomeAmbientFocalPoint(ExpeditionBiome.COASTAL_WIND_CLIFFS)
        assertEquals(0.36f, coastalFocal.x, 0.02f)
        val subcraftFocal = ExpeditionBannerComposition.biomeAmbientFocalPoint(ExpeditionBiome.SUBCRAFT_VAULT)
        assertEquals(0.50f, subcraftFocal.x, 0.02f)
    }

    @Test
    fun animationClock_isHarmonicAcrossMasterLoopWithSmoothEnvelopesAndZeroFlicker() {
        val master = ExpeditionBannerMotionClock.MASTER_LOOP_MS
        val periods = listOf(
            ExpeditionBannerMotionClock.ACTIVE_SCROLL_PERIOD_MS,
            ExpeditionBannerMotionClock.IDLE_SCROLL_PERIOD_MS,
            ExpeditionBannerMotionClock.ACTIVE_IDLE_PERIOD_MS,
            ExpeditionBannerMotionClock.IDLE_IDLE_PERIOD_MS,
            ExpeditionBannerMotionClock.ACTIVE_PAN_PERIOD_MS,
            ExpeditionBannerMotionClock.IDLE_PAN_PERIOD_MS,
            ExpeditionBannerMotionClock.DEPLOYED_BURST_CYCLE_MS,
            ExpeditionBannerMotionClock.FEATURED_BURST_CYCLE_MS,
            ExpeditionBannerMotionClock.ZORD_BURST_CYCLE_MS,
        )
        periods.forEach { period ->
            assertEquals("Cycle period $period must divide MASTER_LOOP_MS ($master) evenly", 0L, master % period)
        }

        // Exact continuity at t = 0 and t = MASTER_LOOP_MS for both idle and deployed states
        listOf(false to false, true to false, true to true).forEach { (deployed, ready) ->
            val f0 = ExpeditionBannerMotionClock.evaluate(0L, deployed, ready)
            val fEnd = ExpeditionBannerMotionClock.evaluate(master, deployed, ready)
            val fPrev = ExpeditionBannerMotionClock.evaluate(master - 16L, deployed, ready)

            assertEquals("scrollPhase must wrap identically at 60s", f0.scrollPhase, fEnd.scrollPhase, 0.0001f)
            assertEquals("idleWave must wrap identically at 60s", f0.idleWave, fEnd.idleWave, 0.0001f)
            assertEquals("backdropPanFraction must wrap identically at 60s", f0.backdropPanFraction, fEnd.backdropPanFraction, 0.0001f)
            assertEquals("deployedBurstEnvelope must wrap identically at 60s", f0.deployedBurstEnvelope, fEnd.deployedBurstEnvelope, 0.0001f)
            assertEquals("zordBurstEnvelope must wrap identically at 60s", f0.zordBurstEnvelope, fEnd.zordBurstEnvelope, 0.0001f)

            // 16ms before loop boundary must be smooth (no sudden jump into t = 0)
            assertTrue("idleWave transition across 60s wrap must be smooth", abs(fPrev.idleWave - f0.idleWave) < 0.05f)
            assertTrue("backdropPan transition across 60s wrap must be smooth", abs(fPrev.backdropPanFraction - f0.backdropPanFraction) < 0.01f)
        }

        // Burst envelope must start at 0, peak smoothly at 1, and exit cleanly at 0
        assertEquals(0f, ExpeditionBannerMotionClock.smoothBurstEnvelope(0f), 0.0001f)
        assertEquals(1f, ExpeditionBannerMotionClock.smoothBurstEnvelope(0.5f), 0.0001f)
        assertEquals(0f, ExpeditionBannerMotionClock.smoothBurstEnvelope(1f), 0.0001f)

        // Smooth pulse alpha stays bounded and continuous (no binary step jumps)
        var prevAlpha = ExpeditionBannerMotionClock.smoothPulse(0f, 0.22f, 0.56f)
        for (step in 1..60) {
            val a = ExpeditionBannerMotionClock.smoothPulse(step / 60f, 0.22f, 0.56f)
            assertTrue("Alpha must remain within [0.22, 0.56]", a in 0.219f..0.561f)
            assertTrue("Adjacent frame alpha delta must be smooth (< 0.03)", abs(a - prevAlpha) < 0.03f)
            prevAlpha = a
        }

        // Harmonic HD sprite-sheet loop phase wraps identically at t = 0 and t = MASTER_LOOP_MS
        val turboRedPkg = requireNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("turbo_red"))
        val turboCarPkg = requireNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_turbo_red_lightning"))
        val rangerDur = turboRedPkg.sequenceFor(HdRangerAnimState.STANDARD_IDLE).totalDurationMs
        val zordDur = turboCarPkg.sequenceFor(HdZordAnimState.IDLE_MECHANICAL).totalDurationMs
        assertEquals(
            "Turbo Ranger HD loop phase must match at 0ms and 60,000ms",
            ExpeditionBannerMotionClock.harmonicSequenceLoopPhase(0L, rangerDur, 0.08f, 0f),
            ExpeditionBannerMotionClock.harmonicSequenceLoopPhase(master, rangerDur, 0.08f, 0f),
            0.0001f,
        )
        assertEquals(
            "Turbo Zord HD loop phase must match at 0ms and 60,000ms",
            ExpeditionBannerMotionClock.harmonicSequenceLoopPhase(0L, zordDur, 0.19f, 0f),
            ExpeditionBannerMotionClock.harmonicSequenceLoopPhase(master, zordDur, 0.19f, 0f),
            0.0001f,
        )
    }

    @Test
    @Config(sdk = [34], qualifiers = "w412dp-h915dp-xxhdpi")
    fun expeditionPixelSceneCanvas_rendersAllStatesSmoothlyAndHandles135FontScaleOnGalaxyS25() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = baseDensity.density, fontScale = 1.35f),
            ) {
                RangerSagaTheme {
                    Box(modifier = Modifier.width(340.dp).height(180.dp)) {
                        ExpeditionPixelSceneCanvas(
                            expeditionId = "exp_turbo_red",
                            biome = ExpeditionBiome.TURBO_SPEEDWAY,
                            featuredRangerId = "turbo_red",
                            deployedRangerId = "turbo_blue",
                            deployedZordId = "zord_turbo_red_lightning",
                            partnershipActive = true,
                            isReadyToClaim = false,
                            modifier = Modifier.width(340.dp).height(180.dp),
                        )
                    }
                }
            }
        }

        repeat(6) { composeRule.mainClock.advanceTimeByFrame() }
        composeRule.mainClock.advanceTimeBy(1_250L)

        val sceneNode = composeRule.onNodeWithTag("expedition_pixel_scene_exp_turbo_red")
        sceneNode.assertIsDisplayed()
        val bounds = sceneNode.getUnclippedBoundsInRoot()
        assertTrue("Banner width must render cleanly at 340dp (was ${bounds.width})", bounds.width.value >= 338f)
        assertTrue("Banner height must render cleanly at 180dp (was ${bounds.height})", bounds.height.value >= 178f)
        composeRule.onNodeWithText("TURBO SPEEDWAY").assertIsDisplayed()
        composeRule.onNodeWithText("PARTNER SYNC ACTIVE").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [34], qualifiers = "w360dp-h640dp-xhdpi")
    fun expeditionHubScreen_regressionNavigationDeployButtonAnd135FontScaleStayUnclipped() {
        val data = buildTestDashboardData()

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = baseDensity.density, fontScale = 1.35f),
            ) {
                RangerSagaTheme {
                    Box(modifier = Modifier.size(width = 360.dp, height = 640.dp)) {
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
                            selectedTowerId = BattleTowerId.entries.first(),
                            selectedModifierIds = emptyList(),
                            onSelectTower = {},
                            onToggleModifier = {},
                            onLaunchTower = {},
                            onOpenLeaderboard = {},
                            onOpenAdvisor = {},
                        )
                    }
                }
            }
        }

        repeat(4) { composeRule.mainClock.advanceTimeByFrame() }

        // Starter Expedition banner & primary CTA render cleanly at 360x640 @ 135% font scale
        val starterBanner = composeRule.onNodeWithTag("expedition_pixel_scene_exp_grid_recon")
        starterBanner.assertIsDisplayed()
        assertTrue(
            "Starter expedition banner height must be >= 114dp on 360x640 @ 135% font scale",
            starterBanner.getUnclippedBoundsInRoot().height.value >= 114f,
        )
        val deployBtn = composeRule.onNodeWithTag("deploy_expedition_exp_grid_recon")
        deployBtn.assertIsDisplayed()
        assertTrue(
            "Primary deploy button must stay >= 48dp touch target",
            deployBtn.getUnclippedBoundsInRoot().height.value >= 48f,
        )

        // Existing blade tab navigation to Turbo Red Expedition still works cleanly
        composeRule.onNodeWithTag("expedition_blade_tab_exp_turbo_red").performClick()
        repeat(4) { composeRule.mainClock.advanceTimeByFrame() }

        composeRule.onNodeWithTag("expedition_pixel_scene_exp_turbo_red").assertIsDisplayed()
        composeRule.onNodeWithText("TURBO SPEEDWAY").assertIsDisplayed()
        assertFalse(
            "Unowned Turbo Zord showcase must NOT falsely show PARTNER SYNC ACTIVE",
            runCatching {
                composeRule.onNodeWithText("PARTNER SYNC ACTIVE").assertIsDisplayed()
                true
            }.getOrDefault(false),
        )
    }
}
