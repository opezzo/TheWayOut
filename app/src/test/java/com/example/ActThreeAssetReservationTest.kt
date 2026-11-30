package com.example

import com.example.model.ColorSeasonPassCatalog
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.GameCatalog
import com.example.model.LootPodEligibilityPolicy
import com.example.model.RangerSeason
import com.example.model.SeasonalPodCatalog
import com.example.model.SpecialCampaignCatalog
import com.example.ui.hd2d.ApprovedRangerArtworkRegistry
import com.example.ui.hd2d.OverhaulAssetStage
import com.example.ui.hd2d.OverhaulPipelineCatalog
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies that In Space Yellow, In Space Pink, and the Astro Megaship / Astro Megazord
 * remain saved as approved Campaign Act III assets and are strictly not earnable elsewhere,
 * while the Astro Megaship Event itself is deferred until Act III is generated.
 */
class ActThreeAssetReservationTest {

    @Test
    fun act3ReservedAssetsAreSavedInCatalogAndArtworkRegistries() {
        assertTrue(EarthPrimeCampaignCatalog.isAct3ReservedRanger("in_space_yellow"))
        assertTrue(EarthPrimeCampaignCatalog.isAct3ReservedRanger("in_space_pink"))
        assertTrue(EarthPrimeCampaignCatalog.isAct3ReservedZord("zord_astro_megazord"))

        // Saved catalog & animation assets remain 100% intact for Act III
        assertNotNull(GameCatalog.getRanger("in_space_yellow"))
        assertNotNull(GameCatalog.getRanger("in_space_pink"))
        assertNotNull(GameCatalog.getZord("zord_astro_megazord"))

        assertTrue(ApprovedRangerArtworkRegistry.isLockedApproved("in_space_yellow"))
        assertTrue(ApprovedRangerArtworkRegistry.isLockedApproved("in_space_pink"))
        assertEquals(
            OverhaulAssetStage.APPROVED_LOCKED_PNG,
            OverhaulPipelineCatalog.resolveForZord("zord_astro_megazord", "megazord")?.stage,
        )
        assertEquals(
            OverhaulAssetStage.APPROVED_LOCKED_PNG,
            OverhaulPipelineCatalog.resolveForZord("zord_astro_megazord", "megaship")?.stage,
        )

        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("in_space_yellow", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("in_space_pink", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_astro_megazord", "megazord"))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_astro_megazord", "megaship"))
    }

    @Test
    fun act3ReservedAssetsAreNotEarnableInLootPodsOrSeasonalPods() {
        assertFalse(LootPodEligibilityPolicy.isRangerEligibleForLootPods("in_space_yellow"))
        assertFalse(LootPodEligibilityPolicy.isRangerEligibleForLootPods("in_space_pink"))
        assertFalse(LootPodEligibilityPolicy.isZordShardEligibleForLootPods("zord_astro_megazord"))

        val eligibleAllIds = LootPodEligibilityPolicy.allEligibleRangers().map { it.id }.toSet()
        assertFalse("in_space_yellow" in eligibleAllIds)
        assertFalse("in_space_pink" in eligibleAllIds)

        val inSpacePodRangerIds = SeasonalPodCatalog.eligibleRangersFor(RangerSeason.IN_SPACE).map { it.id }.toSet()
        assertEquals(setOf("in_space_red", "in_space_black", "in_space_blue"), inSpacePodRangerIds)

        val inSpacePodZordIds = SeasonalPodCatalog.eligibleZordShardIdsForSeason(RangerSeason.IN_SPACE)
        assertTrue("Astro Megazord must not drop in pod_in_space", inSpacePodZordIds.isEmpty())
    }

    @Test
    fun act3ReservedAssetsAreNotEarnableInColorSeasonPassesOrPrematureEvents() {
        ColorSeasonPassCatalog.themeSpecs.values.forEach { spec ->
            assertFalse(
                "in_space_yellow must not appear in ${spec.trackId.id}",
                "in_space_yellow" in spec.featuredRangerIds || "in_space_yellow" in spec.milestoneUnlockRangerIds,
            )
            assertFalse(
                "in_space_pink must not appear in ${spec.trackId.id}",
                "in_space_pink" in spec.featuredRangerIds || "in_space_pink" in spec.milestoneUnlockRangerIds,
            )
        }

        assertFalse(
            "Astro Megaship Event must not be prematurely generated before Act III",
            SpecialCampaignCatalog.zordEventCampaigns.any { it.featuredZordId == "zord_astro_megazord" },
        )
    }
}
