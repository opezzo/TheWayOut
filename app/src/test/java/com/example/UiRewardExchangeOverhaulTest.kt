package com.example

import com.example.combat.BattleLaunchConfig
import com.example.combat.VICTORY_BURST_VFX_ID
import com.example.combat.VictoryDifficultyTier
import com.example.combat.VictoryFormationGeometry
import com.example.combat.VictoryFormationPattern
import com.example.combat.victoryBackdropRes
import com.example.combat.vfx.CombatVfxRegistry
import com.example.model.BattlePassCatalog
import com.example.model.CredExchangeCategory
import com.example.model.CredResourceExchangeCatalog
import com.example.model.GameCatalog
import com.example.model.GemColor
import com.example.model.GemTier
import com.example.model.MoveProgressionCatalog
import com.example.model.PlayerProfile
import com.example.model.RangerSeason
import com.example.model.RewardCardVisualKind
import com.example.model.RewardNotificationParser
import com.example.model.SeasonalPodCatalog
import com.example.model.SignatureWeaponCatalog
import com.example.model.ZordMaterialId
import com.example.ui.hd2d.Hd2dRangerRegistry
import com.example.ui.hd2d.Hd2dSignatureWeaponRegistry
import com.example.ui.hd2d.Hd2dWeaponStyle
import com.example.viewmodel.CombatViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UiRewardExchangeOverhaulTest {

    // =========================================================================
    // 1. Mission Complete & Victory Formation Tests
    // =========================================================================

    @Test
    fun victoryPresentationAssignsDistinctTeamSpecificFormations() {
        val vm = CombatViewModel()
        val sampleMission = BattleLaunchConfig.Mission(GameCatalog.missions.first())

        val mmpr = vm.buildVictoryPresentationSpec(listOf("mmpr_red", "mmpr_blue", "mmpr_pink"), sampleMission)
        assertEquals(VictoryFormationPattern.MMPR_DIAMOND, mmpr.formationPattern)
        assertEquals(listOf("mmpr_red", "mmpr_blue", "mmpr_pink"), mmpr.participatingRangerIds)

        val dino = vm.buildVictoryPresentationSpec(listOf("dino_red", "dino_black", "dino_yellow"), sampleMission)
        assertEquals(VictoryFormationPattern.DINO_CHEVRON, dino.formationPattern)

        val spd = vm.buildVictoryPresentationSpec(listOf("spd_red", "spd_blue", "spd_green"), sampleMission)
        assertEquals(VictoryFormationPattern.SPD_TACTICAL, spd.formationPattern)

        val ninja = vm.buildVictoryPresentationSpec(listOf("ninja_red", "ninja_blue", "ninja_yellow"), sampleMission)
        assertEquals(VictoryFormationPattern.NINJA_CYCLONE, ninja.formationPattern)

        val mystic = vm.buildVictoryPresentationSpec(listOf("mystic_red", "mystic_blue", "mystic_green"), sampleMission)
        assertEquals(VictoryFormationPattern.MYSTIC_ARC, mystic.formationPattern)

        val inSpace = vm.buildVictoryPresentationSpec(listOf("in_space_red", "in_space_blue", "in_space_black"), sampleMission)
        assertEquals(VictoryFormationPattern.IN_SPACE_WING, inSpace.formationPattern)

        val alien = vm.buildVictoryPresentationSpec(listOf("alien_white", "alien_red", "alien_blue"), sampleMission)
        assertEquals(VictoryFormationPattern.ALIEN_WAVE, alien.formationPattern)

        val turbo = vm.buildVictoryPresentationSpec(listOf("turbo_red", "turbo_blue", "turbo_green"), sampleMission)
        assertEquals(VictoryFormationPattern.TURBO_GRID, turbo.formationPattern)

        val ninjorAlliance = vm.buildVictoryPresentationSpec(listOf("mmpr_ninjor", "alien_white", "alien_red"), sampleMission)
        assertEquals(VictoryFormationPattern.NINJOR_AQUITAR_ALLIANCE, ninjorAlliance.formationPattern)
        assertEquals("NINJOR & AQUITAR ALLIANCE", ninjorAlliance.specialTeamTitle)

        val solo = vm.buildVictoryPresentationSpec(listOf("mmpr_red"), sampleMission)
        assertEquals(VictoryFormationPattern.SOLO_SPOTLIGHT, solo.formationPattern)

        val duo = vm.buildVictoryPresentationSpec(listOf("mmpr_red", "dino_black"), sampleMission)
        assertEquals(VictoryFormationPattern.DUO_CROSS, duo.formationPattern)

        val mixedTrio = vm.buildVictoryPresentationSpec(listOf("mmpr_red", "spd_blue", "turbo_green"), sampleMission)
        assertEquals(VictoryFormationPattern.TRIO_V, mixedTrio.formationPattern)

        val mixedQuad = vm.buildVictoryPresentationSpec(listOf("mmpr_red", "spd_blue", "turbo_green", "mystic_gold"), sampleMission)
        assertEquals(VictoryFormationPattern.FULL_SQUAD_WEDGE, mixedQuad.formationPattern)
    }

    @Test
    fun victoryFormationGeometryStaysWithinCompactRectangularBoundsWithVariedPoses() {
        val squad = listOf("mmpr_red", "dino_black", "spd_red", "ninja_blue", "mystic_gold")
        val slots = VictoryFormationGeometry.computeSlots(squad, VictoryFormationPattern.FULL_SQUAD_WEDGE)
        assertEquals(squad.size, slots.size)
        slots.forEach { slot ->
            assertTrue("X in compact bounds", slot.normalizedX in 0.10f..0.90f)
            assertTrue("Y in compact bounds", slot.normalizedY in 0.52f..0.74f)
            assertTrue("Scale readable", slot.depthScale in 0.55f..1.10f)
        }
        val uniquePoses = slots.map { it.poseVariant }.toSet()
        assertTrue("Squadmates should have varied stances rather than identical poses", uniquePoses.size >= 2)
    }

    @Test
    fun victoryBannerVfxIdAndThemedBackdropsResolveCleanly() {
        val victoryBurst = CombatVfxRegistry.getById(VICTORY_BURST_VFX_ID)
        assertNotNull("Victory banner burst VFX must resolve cleanly", victoryBurst)
        assertEquals("vfx_sheet_victory_burst", victoryBurst!!.spriteSheet.drawableResName)

        val bossBg = victoryBackdropRes(VictoryFormationPattern.MMPR_DIAMOND, VictoryDifficultyTier.BOSS)
        val specialBg = victoryBackdropRes(VictoryFormationPattern.IN_SPACE_WING, VictoryDifficultyTier.SPECIAL_TEAM)
        val turboBg = victoryBackdropRes(VictoryFormationPattern.TURBO_GRID, VictoryDifficultyTier.NORMAL)
        val inSpaceBg = victoryBackdropRes(VictoryFormationPattern.IN_SPACE_WING, VictoryDifficultyTier.ELITE)
        val mmprBg = victoryBackdropRes(VictoryFormationPattern.MMPR_DIAMOND, VictoryDifficultyTier.NORMAL)

        assertTrue(setOf(bossBg, specialBg, turboBg, inSpaceBg, mmprBg).size == 5)
    }

    @Test
    fun levelMilestoneBannerFormatsAsCelebratoryNotificationRatherThanError() {
        val lv10 = RewardNotificationParser.fromBannerMessage(
            "Red Tyranno Ranger trained to Lv.10! Milestone Unlocked: Unique Ability Unlocked!",
        )
        assertFalse("Milestone Lv.10 notification must not be treated as error", lv10.isError)
        assertEquals("MILESTONE UNLOCKED", lv10.title)
        assertTrue(lv10.items.any { it.kind == RewardCardVisualKind.RANGER && it.entityId == "mmpr_red" && it.quantityText == "LV.10" })

        val lv50 = RewardNotificationParser.fromBannerMessage(
            "Yellow Space Ranger trained to Lv.50! Milestone Unlocked: Level 50 Mastery Passive!",
        )
        assertFalse("Milestone Lv.50 notification must not be treated as error", lv50.isError)
        assertEquals("MILESTONE UNLOCKED", lv50.title)
        assertTrue(lv50.items.any { it.kind == RewardCardVisualKind.RANGER && it.entityId == "in_space_yellow" && it.quantityText == "LV.50" })

        val lv100 = RewardNotificationParser.fromBannerMessage(
            "Green Dragon trained to Lv.100! Milestone Unlocked: Level 100 Mastery Passive!",
        )
        assertFalse("Milestone Lv.100 notification must not be treated as error", lv100.isError)
        assertEquals("MILESTONE UNLOCKED", lv100.title)
        assertTrue(lv100.items.any { it.kind == RewardCardVisualKind.RANGER && it.entityId == "mmpr_green" && it.quantityText == "LV.100" })
    }

    // =========================================================================
    // 2. Global Dynamic Reward Collection Notification Tests
    // =========================================================================

    @Test
    fun rewardNotificationParserExtractsMultipleResourcesAndEntities() {
        val multi = RewardNotificationParser.fromBannerMessage(
            "Mission Claimed: +1500 Power Coins, +35 Grid Creds, +5 Upgrade Cores, +2 Supply Keys",
        )
        assertFalse(multi.isError)
        val kinds = multi.items.map { it.kind }.toSet()
        assertTrue(RewardCardVisualKind.POWER_COINS in kinds)
        assertTrue(RewardCardVisualKind.GRID_CREDS in kinds)
        assertTrue(RewardCardVisualKind.UPGRADE_CORES in kinds)
        assertTrue(RewardCardVisualKind.SUPPLY_KEYS in kinds)

        val weaponEvt = RewardNotificationParser.fromBannerMessage("Forged Power Sword to Lv.12!")
        assertFalse(weaponEvt.isError)
        assertTrue(weaponEvt.items.any { it.kind == RewardCardVisualKind.WEAPON && it.entityId == "mmpr_red" })

        val errorEvt = RewardNotificationParser.fromBannerMessage("Insufficient Creds! Need 90 Creds (have 20).")
        assertTrue(errorEvt.isError)
        assertTrue(errorEvt.items.any { it.kind == RewardCardVisualKind.ERROR })
    }

    @Test
    fun credOfferingNotificationDisplaysStructuredRewards() {
        val offering = BattlePassCatalog.credOfferings.first()
        val evt = RewardNotificationParser.fromCredOffering(offering)
        assertFalse(evt.isError)
        assertEquals("CRED SHOP ACQUIRED", evt.title)
        assertTrue("Cred offering event should include at least one visual reward card", evt.items.isNotEmpty())
    }

    // =========================================================================
    // 3. HD 2D Signature Weapon Sprite Coverage & Mechanics Preservation Tests
    // =========================================================================

    @Test
    fun all41RangersHaveExplicitUniqueSignatureWeaponSpritesAndPreservedMechanics() {
        val allRangers = GameCatalog.rangers
        assertEquals("Roster should have all 53 Rangers", 53, allRangers.size)
        assertEquals("All 53 Ranger IDs must be unique", 53, allRangers.map { it.id }.distinct().size)

        val assignedStyles = mutableSetOf<Hd2dWeaponStyle>()
        allRangers.forEach { ranger ->
            assertTrue(
                "Missing explicit HD 2D weapon sprite for ${ranger.id}",
                Hd2dSignatureWeaponRegistry.hasExplicitSprite(ranger.id),
            )
            val style = Hd2dSignatureWeaponRegistry.styleForRanger(ranger.id)
            assertTrue(
                "Duplicate generic weapon style $style reused for ${ranger.id}",
                assignedStyles.add(style),
            )
            val resolvedSpec = Hd2dRangerRegistry.resolve(ranger.id)
            assertEquals(
                "In-game battle sprite weapon style must match signature weapon sprite for ${ranger.id}",
                style,
                resolvedSpec.weaponStyle,
            )

            // Verify SignatureWeaponCatalog stats & progression remain untouched
            val weaponDef = SignatureWeaponCatalog.weaponFor(ranger.id)
            assertEquals(ranger.id, weaponDef.rangerId)
            val lv1 = SignatureWeaponCatalog.computeStats(weaponDef, 1)
            val lv50 = SignatureWeaponCatalog.computeStats(weaponDef, SignatureWeaponCatalog.MAX_WEAPON_RANK)
            assertTrue("Lv.50 weapon must scale above Lv.1 for ${ranger.id}", lv50.powerContribution > lv1.powerContribution)
        }
        assertEquals(Hd2dWeaponStyle.SONIC_FIN, Hd2dSignatureWeaponRegistry.styleForRanger("ninja_blue"))
        assertEquals(50, SignatureWeaponCatalog.MAX_WEAPON_RANK)
        assertNotNull(SignatureWeaponCatalog.costForNextRank(1))
    }

    // =========================================================================
    // 4. Credits Resource Exchange & Pods Preservation Tests
    // =========================================================================

    @Test
    fun creditsResourceExchangeDeductsCredsAndGrantsExactMaterialsAcrossAllCategories() {
        val baseProfile = PlayerProfile(
            userId = "test_commander",
            gridCreds = 500L,
            powerCoins = 1000L,
            upgradeCores = 10L,
            morphinCrystals = 25L,
            zordAlloys = 5L,
            supplyKeys = 1L,
            zordMaterials = mapOf("x" to 2L, "y" to 3L, "z" to 4L),
            colorGems = mapOf(GemColor.RED.crystalKey(GemTier.SMALL) to 5L),
        )

        // 1. Power Coins x3 (3 * 15 = 45 Creds -> +4500 Power Coins)
        val r1 = CredResourceExchangeCatalog.applyExchange(baseProfile, "cred_ex_power_coins", 3).getOrThrow()
        assertEquals(45L, r1.totalCredsSpent)
        assertEquals(4500L, r1.totalResourceGranted)
        assertEquals(455L, r1.updatedProfile.gridCreds)
        assertEquals(5500L, r1.updatedProfile.powerCoins)

        // 2. Zord Material X x2 (2 * 18 = 36 Creds -> +24 Mat X)
        val r2 = CredResourceExchangeCatalog.applyExchange(r1.updatedProfile, "cred_ex_zord_mat_x", 2).getOrThrow()
        assertEquals(419L, r2.updatedProfile.gridCreds)
        assertEquals(26L, r2.updatedProfile.zordMaterials[ZordMaterialId.X.key])

        // 3. Red Small Color Crystals x4 (4 * 12 = 48 Creds -> +24 Red Small Crystals)
        val r3 = CredResourceExchangeCatalog.applyExchange(r2.updatedProfile, "cred_ex_crystal_red_small", 4).getOrThrow()
        assertEquals(371L, r3.updatedProfile.gridCreds)
        assertEquals(29L, MoveProgressionCatalog.gemCount(r3.updatedProfile, GemColor.RED, GemTier.SMALL))

        // 4. Supply Vault Keys x2 (2 * 30 = 60 Creds -> +4 Keys)
        val r4 = CredResourceExchangeCatalog.applyExchange(r3.updatedProfile, "cred_ex_supply_keys", 2).getOrThrow()
        assertEquals(311L, r4.updatedProfile.gridCreds)
        assertEquals(5L, r4.updatedProfile.supplyKeys)

        // 5. Notification event generated from receipt
        val toast = r4.toNotificationEvent()
        assertFalse(toast.isError)
        assertEquals("EXCHANGE COMPLETE", toast.title)
        assertEquals(1, toast.items.size)
        assertEquals(RewardCardVisualKind.SUPPLY_KEYS, toast.items.first().kind)
        assertEquals("+4", toast.items.first().quantityText)
    }

    @Test
    fun creditsResourceExchangeRejectsInsufficientCredsAndInvalidQuantities() {
        val lowCredProfile = PlayerProfile(userId = "test_low", gridCreds = 10L, powerCoins = 500L)

        val insufficient = CredResourceExchangeCatalog.applyExchange(lowCredProfile, "cred_ex_power_coins", 1)
        assertTrue("Purchase must fail when Grid Creds < totalCost", insufficient.isFailure)

        val zeroQty = CredResourceExchangeCatalog.applyExchange(lowCredProfile.copy(gridCreds = 500L), "cred_ex_power_coins", 0)
        assertTrue("Zero quantity must be rejected", zeroQty.isFailure)

        val overMaxQty = CredResourceExchangeCatalog.applyExchange(lowCredProfile.copy(gridCreds = 5000L), "cred_ex_power_coins", 99)
        assertTrue("Quantity above max limit must be rejected", overMaxQty.isFailure)

        val unknownOffer = CredResourceExchangeCatalog.applyExchange(lowCredProfile.copy(gridCreds = 500L), "nonexistent_item", 1)
        assertTrue("Unknown offer must be rejected", unknownOffer.isFailure)
    }

    @Test
    fun existingSeasonalPodsRemainUnchangedAlongsideCreditsResourceExchange() {
        assertTrue("All exchange categories must be populated", CredExchangeCategory.entries.all { cat ->
            CredResourceExchangeCatalog.allOffers.any { it.category == cat }
        })
        assertTrue("Seasonal Pods must remain intact", SeasonalPodCatalog.pods.isNotEmpty())
        assertTrue("MMPR Seasonal Pod remains preserved", SeasonalPodCatalog.pods.any { it.season == RangerSeason.MMPR })
    }
}
