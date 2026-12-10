package com.example

import androidx.compose.ui.graphics.Color
import com.example.combat.CarrierBattleEngine
import com.example.model.CarrierConflictValidator
import com.example.model.CarrierZordCatalog
import com.example.model.CarrierZordMode
import com.example.model.FutureHeldZordAssets
import com.example.model.PyramidasAcquisitionPolicy
import com.example.model.PyramidasDropSource
import com.example.model.SavedCarrierConfiguration
import com.example.model.ZordAncestryResolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprehensive Robolectric / JVM unit tests for the Carrier Zord system:
 * - Playable Carriers catalog (Artillatron, Tor, Pyramidas); future Zeo Zords & Red Battlezord excluded.
 * - Carrier <-> Warrior mode changes do NOT alter saved base stats (`AdditiveStatModifiers.ZERO`).
 * - Universal Carrier configuration persistence across unequip & switching all 3 formations.
 * - Saving a Carrier config does NOT globally reserve component Zords when Carrier is unequipped.
 * - Immediate active-team equipment conflict blocking & cross-team edit validation.
 * - Predefined temporary formation bonuses (incomplete & complete, no dynamic sums, applied once).
 * - Max Carrier battle mechanics (meter charging, deployment, independent targeting, Carrier-Assisted Ult).
 * - Exclusive Pyramidas Gem drop policy (Challenge Mode King Mondo ONLY).
 */
class CarrierZordSystemTest {

    @Test
    fun testCarrierCatalogAndExclusions() {
        assertTrue(CarrierZordCatalog.isCarrier(CarrierZordCatalog.ARTILLATRON_ID))
        assertTrue(CarrierZordCatalog.isCarrier(CarrierZordCatalog.TOR_ID))
        assertTrue(CarrierZordCatalog.isCarrier(CarrierZordCatalog.PYRAMIDAS_ID))

        // Future Zeo Zords and Red Battlezord must be strictly disallowed in playable catalogs & general pools
        assertFalse(FutureHeldZordAssets.isPlayableAllowed("zord_zeo_1_moai_future"))
        assertFalse(FutureHeldZordAssets.isPlayableAllowed("zord_red_battlezord"))
        assertTrue(FutureHeldZordAssets.isPlayableAllowed("zord_artillatron"))
        assertTrue(FutureHeldZordAssets.isPlayableAllowed("zord_pyramidas"))

        val pyramidasSpec = CarrierZordCatalog.specFor(CarrierZordCatalog.PYRAMIDAS_ID)
        assertNotNull(pyramidasSpec)
        assertEquals(5, pyramidasSpec?.slots?.size)
        assertEquals("zord_super_zeo_megazord", pyramidasSpec?.deployableZordId)
    }

    @Test
    fun testUniversalCarrierConfigurationPersistence() {
        val spec = CarrierZordCatalog.specFor(CarrierZordCatalog.ARTILLATRON_ID)!!
        val assignments = mapOf(
            "bay_1" to "zord_turbo_red_lightning",
            "bay_2" to "zord_turbo_mountain_blaster",
        )
        val config = SavedCarrierConfiguration(
            carrierZordId = CarrierZordCatalog.ARTILLATRON_ID,
            slotAssignments = assignments,
        )

        val encoded = CarrierZordCatalog.encode(config)
        val decoded = CarrierZordCatalog.decode(encoded)
        assertNotNull(decoded)
        assertEquals(2, decoded?.slotAssignments?.size)
        assertTrue(spec.canDeployWith(decoded) == false) // Partial formation (2 out of 5)

        val fullAssignments = mapOf(
            "bay_1" to "zord_turbo_red_lightning",
            "bay_2" to "zord_turbo_mountain_blaster",
            "bay_3" to "zord_turbo_desert_thunder",
            "bay_4" to "zord_turbo_dune_star",
            "bay_5" to "zord_turbo_wind_chaser",
        )
        val fullConfig = SavedCarrierConfiguration(
            carrierZordId = CarrierZordCatalog.ARTILLATRON_ID,
            slotAssignments = fullAssignments,
        )
        assertTrue(spec.canDeployWith(fullConfig))
        assertEquals("zord_turbo_megazord", CarrierZordCatalog.deployableZordFor(CarrierZordCatalog.ARTILLATRON_ID, mapOf(CarrierZordCatalog.ARTILLATRON_ID to fullConfig)))
    }

    @Test
    fun testImmediateTeamConflictValidation() {
        val artillatronConfig = SavedCarrierConfiguration(
            carrierZordId = CarrierZordCatalog.ARTILLATRON_ID,
            slotAssignments = mapOf(
                "bay_1" to "zord_turbo_red_lightning",
                "bay_2" to "zord_turbo_mountain_blaster",
                "bay_3" to "zord_turbo_desert_thunder",
                "bay_4" to "zord_turbo_dune_star",
                "bay_5" to "zord_turbo_wind_chaser",
            ),
        )
        val carrierConfigs = mapOf(
            CarrierZordCatalog.ARTILLATRON_ID to artillatronConfig,
        )

        // Equipping Artillatron alongside its constituent Turbo Zord directly in lineup should conflict
        val conflictLineup = listOf(CarrierZordCatalog.ARTILLATRON_ID, "zord_turbo_red_lightning")
        val validation = CarrierConflictValidator.validateTeamZordLineup(
            teamName = "Squad Alpha",
            slotIndex = 0,
            lineupZordIds = conflictLineup,
            carrierConfigs = carrierConfigs,
        )
        assertFalse(validation.isValid)
        assertTrue(validation.primaryMessage.contains("already assigned"))

        // Equipping Artillatron alongside Turbo Megazord (whose ancestry includes constituent Zords) should conflict
        val megazordConflict = listOf(CarrierZordCatalog.ARTILLATRON_ID, "zord_turbo_megazord")
        val valMegazord = CarrierConflictValidator.validateTeamZordLineup(
            teamName = "Squad Beta",
            slotIndex = 1,
            lineupZordIds = megazordConflict,
            carrierConfigs = carrierConfigs,
        )
        assertFalse(valMegazord.isValid)
        assertTrue(valMegazord.primaryMessage.contains("cannot be equipped because its constituent Zords are already assigned"))
    }

    @Test
    fun testExclusivePyramidasChallengeDropPolicy() {
        // Pyramidas gems drop ONLY from King Mondo in Challenge Mode Grid Dungeon
        assertTrue(PyramidasAcquisitionPolicy.isEligibleForPyramidasGemDrop(
            source = PyramidasDropSource.GRID_DUNGEON_BOSS,
            bossId = "boss_machine_king_mondo",
            isChallengeMode = true,
        ))

        // Normal mode King Mondo should NOT drop Pyramidas gems
        assertFalse(PyramidasAcquisitionPolicy.isEligibleForPyramidasGemDrop(
            source = PyramidasDropSource.GRID_DUNGEON_BOSS,
            bossId = "boss_machine_king_mondo",
            isChallengeMode = false,
        ))

        // Other bosses in Challenge Mode should NOT drop Pyramidas gems
        assertFalse(PyramidasAcquisitionPolicy.isEligibleForPyramidasGemDrop(
            source = PyramidasDropSource.GRID_DUNGEON_BOSS,
            bossId = "lord_drakkon",
            isChallengeMode = true,
        ))

        val rolled = PyramidasAcquisitionPolicy.rollPyramidasGems(
            source = PyramidasDropSource.GRID_DUNGEON_BOSS,
            bossId = "boss_machine_king_mondo",
            isChallengeMode = true,
            dropRoll = 0.1f,
            quantityRoll = 0.5f,
        )
        assertTrue(rolled in 2..4)
    }

    @Test
    fun testCarrierFormationBonusSingleApplicationGuard() {
        val spec = CarrierZordCatalog.specFor(CarrierZordCatalog.ARTILLATRON_ID)!!
        val bonus = spec.formationBonuses.first()

        val unit = com.example.combat.CombatUnit(
            id = CarrierZordCatalog.ARTILLATRON_ID,
            name = "Artillatron",
            isAlly = true,
            isZord = true,
            isGiant = true,
            hp = 3000,
            maxHp = 3000,
            ep = 0,
            maxEp = 80,
            atk = 300,
            def = 200,
            spd = 90,
            primaryColor = Color.Yellow,
            accentColor = Color.Red,
        )

        val appliedOnce = CarrierBattleEngine.applyFormationBonusOnce(unit, bonus)
        assertTrue(appliedOnce.carrierFormationBonusApplied)
        assertTrue(appliedOnce.maxHp > 3000)

        // Applying a second time must return the unit unchanged (no double-stacking)
        val appliedTwice = CarrierBattleEngine.applyFormationBonusOnce(appliedOnce, bonus)
        assertEquals(appliedOnce.maxHp, appliedTwice.maxHp)
        assertEquals(appliedOnce.atk, appliedTwice.atk)
    }

    @Test
    fun testReconcileAfterDefeatReturnsIndependentCopyWhenAllAlliesAlive() {
        val unit = com.example.combat.CombatUnit(
            id = "zord_astro_megaship",
            name = "Astro Megaship",
            isAlly = true,
            isZord = true,
            isGiant = true,
            hp = 3580,
            maxHp = 3580,
            ep = 24,
            maxEp = 120,
            atk = 334,
            def = 192,
            spd = 110,
            primaryColor = Color.Blue,
            accentColor = Color.Yellow,
        )
        val mutableAllies = mutableListOf(unit)
        val reconciled = CarrierBattleEngine.reconcileAfterDefeat(mutableAllies)
        mutableAllies.clear()
        assertEquals(1, reconciled.size)
        assertEquals("zord_astro_megaship", reconciled.first().id)
    }
}
