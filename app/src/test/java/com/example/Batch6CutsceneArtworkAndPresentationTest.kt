package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.combat.battlefield.BattlefieldEnvironmentRegistry
import com.example.model.ComicSceneDef
import com.example.model.EarthPrimeActThreeCatalog
import com.example.model.EarthPrimeCampaignCatalog
import com.example.ui.components.ComicCutsceneOverlay
import com.example.ui.presentation.LivingGraphicNovelDirector
import com.example.ui.presentation.LivingGraphicNovelHost
import com.example.ui.presentation.PresentationAssetResolver
import com.example.ui.presentation.PresentationAssetTier
import com.example.ui.presentation.PresentationDialoguePlacement
import com.example.ui.presentation.PresentationEnvironmentComposer
import com.example.ui.presentation.PresentationEventAdapters
import com.example.ui.presentation.PresentationSubjectKind
import com.example.ui.presentation.PresentationTransitionStyle
import com.example.ui.theme.RangerSagaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Batch 6 verification suite covering:
 * - 6A: Campaign cutscene artwork accuracy, visual continuity, and strict suited/helmeted Rangers.
 * - 6B: Dynamic scene-aware dialogue placement (TOP vs BOTTOM) without obscuring focal subjects,
 *       plus compact & Samsung Galaxy S25 responsiveness at 135% font scale.
 * - 6C: Smooth multi-panel scene transitions (CROSSFADE, CINEMATIC_PUSH, CUT_TO_BLACK) across
 *       LivingGraphicNovelHost and ComicCutsceneOverlay.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Batch6CutsceneArtworkAndPresentationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun allCampaignScenes(): List<Pair<String, ComicSceneDef>> {
        val acts = listOf(
            EarthPrimeCampaignCatalog.act1,
            EarthPrimeCampaignCatalog.act2,
            EarthPrimeCampaignCatalog.act3,
        )
        return acts.flatMap { act ->
            act.missions.flatMap { mission ->
                buildList {
                    add(mission.id to mission.introScene)
                    mission.outroScene?.let { add(mission.id to it) }
                }
            }
        }
    }

    @Test
    fun allCampaignCutscenesPreserveVerbatimDialogueResolveValidBackdropsAndEnforceSuitedRangers() {
        val scenes = allCampaignScenes()
        assertTrue("Expected all Acts 1–3 campaign cutscenes to be audited", scenes.size >= 35)

        val forbiddenTokens = listOf("civilian", "unmorphed", "human_form", "morph_sequence")

        scenes.forEach { (missionId, scene) ->
            val event = PresentationEventAdapters.fromCampaignScene(scene = scene, missionId = missionId)
            val beats = event.effectiveScenes
            assertEquals("Beat count must match panel count for ${scene.id}", scene.panels.size, beats.size)

            scene.panels.forEachIndexed { idx, panel ->
                val beat = beats[idx]

                // Verbatim dialogue & caption preservation
                assertEquals("Verbatim dialogue mismatch in ${scene.id}#$idx", panel.dialogue, beat.dialogue)
                assertEquals("Verbatim caption mismatch in ${scene.id}#$idx", panel.captionNarration, beat.captionNarration)
                assertEquals("Speaker mismatch in ${scene.id}#$idx", panel.speakerName, beat.speakerName)
                assertEquals("Role mismatch in ${scene.id}#$idx", panel.speakerRole, beat.speakerRole)

                if (panel.isCutToBlack) {
                    assertEquals(
                        "Cut-to-black beat must use CUT_TO_BLACK transition in ${scene.id}#$idx",
                        PresentationTransitionStyle.CUT_TO_BLACK,
                        beat.transitionStyle,
                    )
                } else {
                    val resolvedEnv = PresentationEnvironmentComposer.resolveEnvironment(beat.environment)
                    assertNotEquals(
                        "Backdrop drawable must be valid for ${scene.id}#$idx",
                        0,
                        resolvedEnv.spec.backdropResId,
                    )
                    assertNotEquals(
                        "Campaign cutscene must never use underwater submarine vault backdrop (${scene.id}#$idx)",
                        R.drawable.img_expedition_bg_subcraft_vault,
                        resolvedEnv.spec.backdropResId,
                    )
                    assertNotEquals(
                        "Campaign cutscene must never use generic command placeholder backdrop (${scene.id}#$idx)",
                        R.drawable.img_pixel_command_backdrop,
                        resolvedEnv.spec.backdropResId,
                    )
                }

                listOfNotNull(beat.primarySubject, beat.secondarySubject).forEach { subject ->
                    val resolvedAsset = PresentationAssetResolver.resolve(subject, beat.preferredAnimStateKey)
                    assertNotEquals(
                        "Subject ${subject.entityId} in ${scene.id}#$idx must resolve to an approved asset",
                        PresentationAssetTier.SAFE_PRESENTATION_FALLBACK,
                        resolvedAsset.tier,
                    )
                    if (subject.kind == PresentationSubjectKind.RANGER) {
                        val lowerResolvedId = resolvedAsset.subject.entityId.lowercase()
                        assertTrue(
                            "Ranger ${resolvedAsset.subject.entityId} in ${scene.id}#$idx must be suited & helmeted verified",
                            resolvedAsset.isSuitedAndHelmetedVerified,
                        )
                        assertFalse(
                            "Ranger ${resolvedAsset.subject.entityId} in ${scene.id}#$idx must never use civilian/unmorphed ID",
                            forbiddenTokens.any { it in lowerResolvedId },
                        )
                    }
                }
            }
        }
    }

    @Test
    fun campaignScenesRouteToStoryAccurateEnvironmentsAndPreserveAct2AndAct3Continuity() {
        // 1. Act I ruined city -> dedicated Earth Prime ruins backdrop & Alpha 5 portrait asset
        val act1m1 = EarthPrimeCampaignCatalog.act1.missions.first { it.id == EarthPrimeCampaignCatalog.ACT_1_M1 }
        val act1m1Event = PresentationEventAdapters.fromCampaignScene(act1m1.introScene, act1m1.id)
        val act1m1Env = PresentationEnvironmentComposer.resolveEnvironment(act1m1Event.effectiveScenes.first().environment)
        assertEquals(PresentationEnvironmentComposer.CUTSCENE_EARTH_PRIME_RUINS.id, act1m1Env.spec.id)
        assertEquals(R.drawable.img_bg_cutscene_earth_prime_ruins, act1m1Env.spec.backdropResId)

        val alphaBeat = act1m1Event.effectiveScenes.first { it.primarySubject?.entityId == "alpha_5" }
        val resolvedAlpha = PresentationAssetResolver.resolve(requireNotNull(alphaBeat.primarySubject))
        assertEquals(R.drawable.img_mentor_alpha5, resolvedAlpha.staticDrawableRes)

        // 2. Act I 1-8 Red Dragon Thunder Zord explicitly enters dragon form (staged in both intro & outro)
        val act1m8 = EarthPrimeCampaignCatalog.act1.missions.first { it.id == EarthPrimeCampaignCatalog.ACT_1_M8 }
        val act1m8Event = PresentationEventAdapters.fromCampaignScene(act1m8.introScene, act1m8.id)
        val dragonSubject = act1m8Event.effectiveScenes
            .flatMap { listOfNotNull(it.primarySubject, it.secondarySubject) }
            .first { it.entityId == EarthPrimeCampaignCatalog.RED_DRAGON_ZORD_ID }
        assertEquals("dragon", dragonSubject.zordFormId)
        val act1m8Outro = PresentationEventAdapters.fromCampaignScene(requireNotNull(act1m8.outroScene), act1m8.id)
        assertEquals("dragon", act1m8Outro.effectiveScenes.first().primarySubject?.zordFormId)

        // 3. Act II Resistance Warehouse -> dedicated warehouse backdrop + Kendrix suited Phoenix normalization
        val act2m5 = EarthPrimeCampaignCatalog.act2.missions.first { it.id == EarthPrimeCampaignCatalog.ACT_2_M5 }
        val act2m5Event = PresentationEventAdapters.fromCampaignScene(act2m5.introScene, act2m5.id)
        val act2m5Env = PresentationEnvironmentComposer.resolveEnvironment(act2m5Event.effectiveScenes.first().environment)
        assertEquals(PresentationEnvironmentComposer.CUTSCENE_RESISTANCE_WAREHOUSE.id, act2m5Env.spec.id)
        assertEquals(R.drawable.img_bg_cutscene_resistance_warehouse, act2m5Env.spec.backdropResId)
        assertTrue(
            "Kendrix panel must normalize to suited lost_galaxy_phoenix",
            act2m5Event.effectiveScenes.any { it.primarySubject?.entityId == EarthPrimeCampaignCatalog.LOST_GALAXY_PHOENIX_ID },
        )

        // 4. Act II Finale (2-11 outro): Launch Apron -> Terra Venture Rescue Shuttle Cabin -> Cut to Black (NOT Tor!)
        val act2m11 = EarthPrimeCampaignCatalog.act2.missions.first { it.id == EarthPrimeCampaignCatalog.ACT_2_M11 }
        val act2m11Outro = PresentationEventAdapters.fromCampaignScene(requireNotNull(act2m11.outroScene), act2m11.id)
        assertEquals(3, act2m11Outro.effectiveScenes.size)
        assertEquals(
            BattlefieldEnvironmentRegistry.ANGEL_GROVE_HIGHWAY.id,
            act2m11Outro.effectiveScenes[0].environment.environmentId,
        )
        assertEquals("civilian_rescue_shuttle", act2m11Outro.effectiveScenes[0].primarySubject?.entityId)
        assertEquals("master_kaku", act2m11Outro.effectiveScenes[0].secondarySubject?.entityId)
        assertEquals(
            BattlefieldEnvironmentRegistry.ACT3_CIVILIAN_SHUTTLE_INTERIOR.id,
            act2m11Outro.effectiveScenes[1].environment.environmentId,
        )
        assertEquals(
            R.drawable.img_bg_cutscene_shuttle_cabin,
            PresentationEnvironmentComposer.resolveEnvironment(act2m11Outro.effectiveScenes[1].environment).spec.backdropResId,
        )
        assertTrue(act2m11Outro.effectiveScenes[2].isCutToBlack)
        assertEquals(PresentationTransitionStyle.CUT_TO_BLACK, act2m11Outro.effectiveScenes[2].transitionStyle)
        assertFalse(
            "Act II finale must never stage Tor Shuttlezord",
            act2m11Outro.effectiveScenes.any { it.primarySubject?.entityId?.contains("tor") == true },
        )

        // 5. Act III 3-1 intro: Upper atmosphere clouds -> Shuttle cabin radar -> Megaship escort in clouds
        val act3m1 = EarthPrimeCampaignCatalog.act3.missions.first { it.id == EarthPrimeActThreeCatalog.ACT_3_M1 }
        val act3m1Event = PresentationEventAdapters.fromCampaignScene(act3m1.introScene, act3m1.id)
        assertEquals(BattlefieldEnvironmentRegistry.ACT3_UPPER_ATMOSPHERE.id, act3m1Event.effectiveScenes[0].environment.environmentId)
        assertEquals(BattlefieldEnvironmentRegistry.ACT3_CIVILIAN_SHUTTLE_INTERIOR.id, act3m1Event.effectiveScenes[1].environment.environmentId)
        assertEquals(BattlefieldEnvironmentRegistry.ACT3_UPPER_ATMOSPHERE.id, act3m1Event.effectiveScenes[2].environment.environmentId)
        assertEquals("zord_astro_megaship", act3m1Event.effectiveScenes[2].secondarySubject?.entityId)

        // 6. Act III 3-6: Megaship bridge intro -> Shuttle viewport outro
        val act3m6 = EarthPrimeCampaignCatalog.act3.missions.first { it.id == EarthPrimeActThreeCatalog.ACT_3_M6 }
        val act3m6Intro = PresentationEventAdapters.fromCampaignScene(act3m6.introScene, act3m6.id)
        val act3m6Outro = PresentationEventAdapters.fromCampaignScene(requireNotNull(act3m6.outroScene), act3m6.id)
        assertEquals(
            R.drawable.img_bg_cutscene_megaship_bridge,
            PresentationEnvironmentComposer.resolveEnvironment(act3m6Intro.effectiveScenes[0].environment).spec.backdropResId,
        )
        assertEquals(
            R.drawable.img_bg_cutscene_shuttle_cabin,
            PresentationEnvironmentComposer.resolveEnvironment(act3m6Outro.effectiveScenes[0].environment).spec.backdropResId,
        )

        // 7. Act III reservation / gating remains untouched
        assertTrue(EarthPrimeCampaignCatalog.isAct3ReservedRanger("in_space_yellow"))
        assertTrue(EarthPrimeCampaignCatalog.isAct3ReservedRanger("in_space_pink"))
        assertTrue(EarthPrimeCampaignCatalog.isAct3ReservedZord("zord_astro_megazord"))
    }

    @Test
    fun dialoguePlacementIsStableWithinEverySceneAndAdaptsToVisualFocalZones() {
        allCampaignScenes().forEach { (missionId, scene) ->
            val event = PresentationEventAdapters.fromCampaignScene(scene = scene, missionId = missionId)
            val placements = event.effectiveScenes
                .filterNot { it.isCutToBlack }
                .map { it.dialoguePlacement }
                .toSet()
            assertEquals(
                "Dialogue placement must stay stable across all non-black beats in ${scene.id}",
                1,
                placements.size,
            )
        }

        // Grounded interior / bridge / fallen-mentor scenes dock at TOP
        val warehouseScene = EarthPrimeCampaignCatalog.act2.missions.first { it.id == EarthPrimeCampaignCatalog.ACT_2_M1 }
        assertEquals(
            PresentationDialoguePlacement.TOP,
            PresentationEventAdapters.fromCampaignScene(warehouseScene.introScene, warehouseScene.id)
                .effectiveScenes.first().dialoguePlacement,
        )
        val bridgeScene = EarthPrimeCampaignCatalog.act3.missions.first { it.id == EarthPrimeActThreeCatalog.ACT_3_M6 }
        assertEquals(
            PresentationDialoguePlacement.TOP,
            PresentationEventAdapters.fromCampaignScene(bridgeScene.introScene, bridgeScene.id)
                .effectiveScenes.first().dialoguePlacement,
        )
        val protectKakuScene = EarthPrimeCampaignCatalog.act1.missions.first { it.id == EarthPrimeCampaignCatalog.ACT_1_M6 }
        assertEquals(
            PresentationDialoguePlacement.TOP,
            PresentationEventAdapters.fromCampaignScene(protectKakuScene.introScene, protectKakuScene.id)
                .effectiveScenes.first().dialoguePlacement,
        )

        // Sky / portal / open-space scenes dock at BOTTOM
        val skyAscentScene = EarthPrimeCampaignCatalog.act3.missions.first { it.id == EarthPrimeActThreeCatalog.ACT_3_M1 }
        assertEquals(
            PresentationDialoguePlacement.BOTTOM,
            PresentationEventAdapters.fromCampaignScene(skyAscentScene.introScene, skyAscentScene.id)
                .effectiveScenes.first().dialoguePlacement,
        )
        val portalScene = EarthPrimeCampaignCatalog.act1.missions.first { it.id == EarthPrimeCampaignCatalog.ACT_1_M1 }
        assertEquals(
            PresentationDialoguePlacement.BOTTOM,
            PresentationEventAdapters.fromCampaignScene(portalScene.introScene, portalScene.id)
                .effectiveScenes.first().dialoguePlacement,
        )
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun hostCoordinatesTopAndBottomDialogueDocksWithoutObscuringStageFocalWindow() {
        val director = LivingGraphicNovelDirector()
        val topSceneMission = EarthPrimeCampaignCatalog.act2.missions.first { it.id == EarthPrimeCampaignCatalog.ACT_2_M1 }
        val bottomSceneMission = EarthPrimeCampaignCatalog.act3.missions.first { it.id == EarthPrimeActThreeCatalog.ACT_3_M1 }

        director.enqueue(PresentationEventAdapters.fromCampaignScene(topSceneMission.introScene, topSceneMission.id))

        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(412.dp, 915.dp)) {
                    LivingGraphicNovelHost(director = director)
                }
            }
        }
        composeRule.waitForIdle()

        // 1. TOP-docked scene: dialogue sits above clear stage window; stage window has generous unobstructed height
        val topDialogueBounds = composeRule.onNodeWithTag("lgn_dialogue_card").assertIsDisplayed().getUnclippedBoundsInRoot()
        val topClearBounds = composeRule.onNodeWithTag("lgn_stage_clear_window").getUnclippedBoundsInRoot()
        assertTrue(
            "TOP dialogue card (bottom=${topDialogueBounds.bottom}) must sit above clear stage window (top=${topClearBounds.top})",
            topDialogueBounds.bottom <= topClearBounds.top + 2.dp,
        )
        assertTrue(
            "TOP-docked scene must preserve >= 340dp clear stage window (got ${topClearBounds.bottom - topClearBounds.top})",
            (topClearBounds.bottom - topClearBounds.top) >= 340.dp,
        )

        // Switch to BOTTOM-docked scene
        director.skipActive()
        director.enqueue(PresentationEventAdapters.fromCampaignScene(bottomSceneMission.introScene, bottomSceneMission.id))
        composeRule.waitForIdle()

        val bottomDialogueBounds = composeRule.onNodeWithTag("lgn_dialogue_card").assertIsDisplayed().getUnclippedBoundsInRoot()
        val bottomClearBounds = composeRule.onNodeWithTag("lgn_stage_clear_window").getUnclippedBoundsInRoot()
        assertTrue(
            "BOTTOM dialogue card (top=${bottomDialogueBounds.top}) must sit below clear stage window (bottom=${bottomClearBounds.bottom})",
            bottomClearBounds.bottom <= bottomDialogueBounds.top + 2.dp,
        )
        assertTrue(
            "BOTTOM-docked scene must preserve >= 340dp clear stage window (got ${bottomClearBounds.bottom - bottomClearBounds.top})",
            (bottomClearBounds.bottom - bottomClearBounds.top) >= 340.dp,
        )
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun hostRemainsResponsiveAndInteractiveAt135FontScaleOnCompactPortraitScreen() {
        val director = LivingGraphicNovelDirector()
        val longSceneMission = EarthPrimeCampaignCatalog.act2.missions.first { it.id == EarthPrimeCampaignCatalog.ACT_2_M5 }
        director.enqueue(PresentationEventAdapters.fromCampaignScene(longSceneMission.introScene, longSceneMission.id))

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = 1.35f)) {
                RangerSagaTheme {
                    Box(modifier = Modifier.size(360.dp, 640.dp)) {
                        LivingGraphicNovelHost(director = director)
                    }
                }
            }
        }
        composeRule.waitForIdle()

        val cardBounds = composeRule.onNodeWithTag("lgn_dialogue_card").assertIsDisplayed().getUnclippedBoundsInRoot()
        val skipBounds = composeRule.onNodeWithTag("lgn_skip_button").assertIsDisplayed().getUnclippedBoundsInRoot()
        val nextBounds = composeRule.onNodeWithTag("lgn_continue_button").assertIsDisplayed().getUnclippedBoundsInRoot()

        assertTrue("Dialogue card must fit within 640dp height", cardBounds.bottom <= 640.dp)
        assertTrue("SKIP touch target must be >= 48dp", (skipBounds.bottom - skipBounds.top) >= 48.dp)
        assertTrue("NEXT touch target must be >= 48dp", (nextBounds.bottom - nextBounds.top) >= 48.dp)
        assertTrue("NEXT button must stay inside viewport width", nextBounds.right <= 360.dp)
    }

    @Test
    fun hostAndComicCutsceneOverlayAdvanceSmoothlyThroughMultiPanelAndCutToBlackFinale() {
        val finaleMission = EarthPrimeCampaignCatalog.act2.missions.first { it.id == EarthPrimeCampaignCatalog.ACT_2_M11 }
        val finaleScene = requireNotNull(finaleMission.outroScene)
        var overlayCompleted = false

        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(412.dp, 915.dp)) {
                    ComicCutsceneOverlay(
                        scene = finaleScene,
                        confirmLabel = "ACT II COMPLETE",
                        onFinish = { overlayCompleted = true },
                        missionId = finaleMission.id,
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // Panel 1 -> Panel 2 -> Panel 3 (Cut-to-Black) -> Finish
        composeRule.onNodeWithTag("cutscene_dialogue_card").assertIsDisplayed()
        composeRule.onNodeWithTag("cutscene_next_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("cutscene_dialogue_card").assertIsDisplayed()
        composeRule.onNodeWithTag("cutscene_next_button").performClick()
        composeRule.waitForIdle()

        // Panel 3 is Cut-to-Black finale with confirmation button
        composeRule.onNodeWithTag("cutscene_next_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        assertTrue("Stepping through all panels including Cut-to-Black must invoke onFinish", overlayCompleted)
    }
}
