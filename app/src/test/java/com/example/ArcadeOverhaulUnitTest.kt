package com.example

import com.example.model.ArchetypeCatalog
import com.example.model.CodexSessionState
import com.example.model.CodexTab
import com.example.model.CombatArchetype
import com.example.model.CombatCodexCatalog
import com.example.model.GameCatalog
import com.example.model.OwnedRanger
import com.example.model.PlayerProfile
import com.example.model.RangerNineStatCatalog
import com.example.model.SignatureWeaponCatalog
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordNineStatCatalog
import com.example.model.ZordTransformationCatalog
import com.example.ui.hd2d.Hd2dRangerRegistry
import com.example.ui.hd2d.zordVisualFormFor
import com.example.ui.screens.computeHomeActivitySummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verification suite for the HD Pixel-Art Arcade Overhaul, No-Scroll Command Center telemetry,
 * HD pixel visual registries, and 100% live Codex synchronization.
 */
class ArcadeOverhaulUnitTest {

    @Test
    fun codexTabsIncludeLiveCatalogSectionsAndPreserveDossiersDefault() {
        val defaultSession = CodexSessionState()
        assertEquals(CodexTab.DOSSIERS, defaultSession.activeTab)

        val tabNames = CodexTab.entries.map { it.name }.toSet()
        assertTrue(tabNames.contains("DOSSIERS"))
        assertTrue(tabNames.contains("RANGERS"))
        assertTrue(tabNames.contains("ZORDS"))
        assertTrue(tabNames.contains("SYSTEMS"))
        assertTrue(tabNames.contains("FACTIONS"))
        assertTrue(tabNames.contains("MILESTONES"))
    }

    @Test
    fun liveCodexRangerCatalogReflectsUpdatedNamesAndEightArchetypeRevisions() {
        val rangersById = GameCatalog.rangers.associateBy { it.id }
        assertTrue("Expected full Ranger roster in live catalog", rangersById.size >= 41)

        // Official Dino Thunder name corrections
        assertEquals("Dino Red", rangersById["dino_red"]?.name)
        assertEquals("Dino Yellow", rangersById["dino_yellow"]?.name)
        assertFalse(GameCatalog.rangers.any { it.name.contains("Dino Crimson", ignoreCase = true) })
        assertFalse(GameCatalog.rangers.any { it.name.contains("Yellow Ptera", ignoreCase = true) })

        // Verify all 8 updated Ranger archetype assignments live in ArchetypeCatalog
        assertEquals(CombatArchetype.ENGINEER, ArchetypeCatalog.profileForRanger("mmpr_blue").primary)
        assertNull(ArchetypeCatalog.profileForRanger("mmpr_blue").secondary)

        assertEquals(CombatArchetype.SENTINEL, ArchetypeCatalog.profileForRanger("spd_blue").primary)
        assertNull(ArchetypeCatalog.profileForRanger("spd_blue").secondary)

        assertEquals(CombatArchetype.SENTINEL, ArchetypeCatalog.profileForRanger("dino_black").primary)
        assertEquals(CombatArchetype.CONDUIT, ArchetypeCatalog.profileForRanger("dino_black").secondary)

        assertEquals(CombatArchetype.SENTINEL, ArchetypeCatalog.profileForRanger("turbo_blue_centurion").primary)
        assertEquals(CombatArchetype.MARKSMAN, ArchetypeCatalog.profileForRanger("turbo_blue_centurion").secondary)

        assertEquals(CombatArchetype.SENTINEL, ArchetypeCatalog.profileForRanger("ninja_yellow").primary)
        assertNull(ArchetypeCatalog.profileForRanger("ninja_yellow").secondary)

        assertEquals(CombatArchetype.CONDUIT, ArchetypeCatalog.profileForRanger("alien_blue").primary)
        assertNull(ArchetypeCatalog.profileForRanger("alien_blue").secondary)

        assertEquals(CombatArchetype.VANGUARD, ArchetypeCatalog.profileForRanger("turbo_green").primary)
        assertNull(ArchetypeCatalog.profileForRanger("turbo_green").secondary)

        assertEquals(CombatArchetype.CONDUIT, ArchetypeCatalog.profileForRanger("ninja_green").primary)
        assertEquals(CombatArchetype.INFILTRATOR, ArchetypeCatalog.profileForRanger("ninja_green").secondary)

        // Every Ranger resolves valid 9-stat base stats, weapon, and HD pixel visual spec
        GameCatalog.rangers.forEach { ranger ->
            val stats = RangerNineStatCatalog.baseStatsFor(ranger.id)
            assertTrue("HP > 0 for ${ranger.id}", stats.hp > 0)
            assertTrue("Accuracy > 0 for ${ranger.id}", stats.accuracy > 0)
            assertNotNull("Weapon for ${ranger.id}", SignatureWeaponCatalog.weaponFor(ranger.id))
            val visual = Hd2dRangerRegistry.resolve(rangerId = ranger.id, fallbackDef = ranger)
            assertNotNull("HD pixel visual spec for ${ranger.id}", visual)
        }
    }

    @Test
    fun liveCodexZordCatalogPreservesEstablishedCombinationsAndTransformableForms() {
        assertEquals(34, GameCatalog.zords.size)
        assertEquals(4, ZordCombinationCatalog.allCombinations.size)

        // Strictly no invented Crimson Beetle + Navy Beetle + Green Samurai Megazord combination
        assertFalse(
            ZordCombinationCatalog.allCombinations.any { combo ->
                "zord_green_samurai_megazord" in combo.requiredZordIds
            },
        )

        // Transformable Zords preserve 2 distinct forms each
        val roboSpec = ZordTransformationCatalog.specFor("zord_robo_racer")
        assertNotNull(roboSpec)
        assertEquals(2, roboSpec!!.forms.size)

        val samuraiSpec = ZordTransformationCatalog.specFor("zord_samurai_star")
        assertNotNull(samuraiSpec)
        assertEquals(2, samuraiSpec!!.forms.size)

        val astroSpec = ZordTransformationCatalog.specFor("zord_astro_megazord")
        assertNotNull(astroSpec)
        assertEquals(2, astroSpec!!.forms.size)
        assertEquals(listOf("megazord", "megaship"), astroSpec.forms.map { it.formId })

        val maxSolarSpec = ZordTransformationCatalog.specFor("zord_max_solarzord")
        assertNotNull(maxSolarSpec)
        assertEquals(2, maxSolarSpec!!.forms.size)
        assertEquals(listOf("vehicle", "warrior"), maxSolarSpec.forms.map { it.formId })

        // Every Zord resolves valid 9-stat profile and HD pixel visual form
        GameCatalog.zords.forEach { zord ->
            val stats = ZordNineStatCatalog.baseStatsFor(zord.id)
            assertTrue("HP > 0 for ${zord.id}", stats.hp > 0)
            assertNotNull("Visual form for ${zord.id}", zordVisualFormFor(zord.id))
        }
    }

    @Test
    fun homeCommandCenterSummaryAggregatesLiveEventsTowersAndSeasonPass() {
        val profile = PlayerProfile(
            callsign = "ArcadeCommander",
        )
        val rangers = listOf(
            OwnedRanger(rangerId = "in_space_silver", unlocked = true),
        )
        val summary = computeHomeActivitySummary(
            profile = profile,
            rangers = rangers,
            passClaimableCount = 5,
        )
        assertTrue(summary.totalEventCampaigns > 0)
        assertEquals(1, summary.unlockedEventRangersCount)
        assertTrue(summary.crystalRunsDailyCap > 0)
        assertTrue(summary.standardHighestFloor >= 0)
        assertTrue(summary.advancedHighestFloor >= 0)
        assertTrue(summary.expertHighestFloor >= 0)
        assertEquals(5, summary.passClaimableCount)
        assertTrue(summary.utcResetFormatted.isNotBlank())
        assertTrue("Codex enemy catalog should remain populated", CombatCodexCatalog.profiles.isNotEmpty())
    }
}
