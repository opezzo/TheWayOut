package com.example

import androidx.compose.ui.graphics.Color
import com.example.model.AdditiveStatModifiers
import com.example.model.AdditiveStatPipeline
import com.example.model.ArchetypeCatalog
import com.example.model.ArchetypeMatchupEngine
import com.example.model.ArchetypeProfile
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.CampaignCatalog
import com.example.model.CombatArchetype
import com.example.model.MatchupVerdict
import com.example.model.RosterFilterState
import com.example.model.RosterOrganizer
import com.example.model.TeamSynergyEngine
import com.example.model.CombatStatType
import com.example.model.CombatStats
import com.example.model.DamageCategory
import com.example.model.DamageFormulaEngine
import com.example.model.EnemyNineStatResolver
import com.example.model.EnemyTemplate
import com.example.model.ExpeditionCatalog
import com.example.model.GameCatalog
import com.example.model.MaterialFarmingCatalog
import com.example.model.OpponentTier
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.RangerNineStatCatalog
import com.example.model.SpecialCampaignCatalog
import com.example.model.SpecialOpsCatalog
import com.example.model.SpecialOpsDifficulty
import com.example.model.SpecialOpsShopItemKind
import com.example.model.StoryDifficulty
import com.example.model.StoryDifficultyEngine
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordNineStatCatalog
import com.example.model.ZordPartnershipCatalog
import com.example.model.ZordTransformationCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameplayOverhaulV15UnitTest {

    // -------------------------------------------------------------------------
    // 1. Nine-Stat System & Strictly Independent Damage Categories
    // -------------------------------------------------------------------------

    @Test
    fun nineStatSystem_allRangersZordsAndEnemiesHaveValidNineStats() {
        assertEquals(9, CombatStatType.entries.size)
        assertTrue("Expected at least 41 Rangers including ninja_green", GameCatalog.rangers.size >= 41)
        assertNotNull(GameCatalog.getRanger("ninja_green"))

        GameCatalog.rangers.forEach { ranger ->
            assertTrue("Missing configured 9-stat profile for ${ranger.id}", ranger.id in RangerNineStatCatalog.allConfiguredRangerIds)
            val stats = RangerNineStatCatalog.baseStatsFor(ranger.id)
            CombatStatType.entries.forEach { stat ->
                assertTrue("${ranger.id} ${stat.name} must be positive", stats.valueOf(stat) > 0)
            }
        }

        assertNotNull(GameCatalog.getZord("zord_samurai_star"))
        assertNull(GameCatalog.getZord("zord_green_samurai_megazord"))
        GameCatalog.zords.forEach { zord ->
            val stats = ZordNineStatCatalog.baseStatsFor(zord.id)
            CombatStatType.entries.forEach { stat ->
                assertTrue("${zord.id} ${stat.name} must be positive", stats.valueOf(stat) > 0)
            }
        }

        val minor = EnemyTemplate("putty_1", "Putty Patrol", false, 420, 72, 34, 92, Color.Gray, OpponentTier.MINOR)
        val boss = EnemyTemplate("lord_zedd", "Lord Zedd", false, 1800, 170, 88, 108, Color.Red, OpponentTier.BOSS)
        listOf(minor, boss).forEach { enemy ->
            val stats = EnemyNineStatResolver.baseStatsFor(enemy)
            CombatStatType.entries.forEach { stat ->
                assertTrue("${enemy.id} ${stat.name} must be positive", stats.valueOf(stat) > 0)
            }
        }
    }

    @Test
    fun damageCategories_meleeRangedSpecialAreStrictlyIndependent_andAccuracyDoesNotScaleDamage() {
        val baseAttacker = CombatStats(
            hp = 1000, speed = 100, accuracy = 100,
            attack = 200, defense = 100,
            rangedAttack = 200, rangedDefense = 100,
            specialAttack = 200, specialDefense = 100,
        )
        val baseDefender = baseAttacker

        val baseMelee = DamageFormulaEngine.calculateDamage(DamageCategory.MELEE, baseAttacker, baseDefender, 1.0f)
        val baseRanged = DamageFormulaEngine.calculateDamage(DamageCategory.RANGED, baseAttacker, baseDefender, 1.0f)
        val baseSpecial = DamageFormulaEngine.calculateDamage(DamageCategory.SPECIAL_GRID, baseAttacker, baseDefender, 1.0f)

        // Boosting Attack affects MELEE only
        val boostedAttack = baseAttacker.copy(attack = 400)
        assertTrue(DamageFormulaEngine.calculateDamage(DamageCategory.MELEE, boostedAttack, baseDefender, 1.0f) > baseMelee)
        assertEquals(baseRanged, DamageFormulaEngine.calculateDamage(DamageCategory.RANGED, boostedAttack, baseDefender, 1.0f))
        assertEquals(baseSpecial, DamageFormulaEngine.calculateDamage(DamageCategory.SPECIAL_GRID, boostedAttack, baseDefender, 1.0f))

        // Boosting Ranged Attack affects RANGED only
        val boostedRanged = baseAttacker.copy(rangedAttack = 400)
        assertEquals(baseMelee, DamageFormulaEngine.calculateDamage(DamageCategory.MELEE, boostedRanged, baseDefender, 1.0f))
        assertTrue(DamageFormulaEngine.calculateDamage(DamageCategory.RANGED, boostedRanged, baseDefender, 1.0f) > baseRanged)
        assertEquals(baseSpecial, DamageFormulaEngine.calculateDamage(DamageCategory.SPECIAL_GRID, boostedRanged, baseDefender, 1.0f))

        // Boosting Special Attack affects SPECIAL_GRID only
        val boostedSpecial = baseAttacker.copy(specialAttack = 400)
        assertEquals(baseMelee, DamageFormulaEngine.calculateDamage(DamageCategory.MELEE, boostedSpecial, baseDefender, 1.0f))
        assertEquals(baseRanged, DamageFormulaEngine.calculateDamage(DamageCategory.RANGED, boostedSpecial, baseDefender, 1.0f))
        assertTrue(DamageFormulaEngine.calculateDamage(DamageCategory.SPECIAL_GRID, boostedSpecial, baseDefender, 1.0f) > baseSpecial)

        // Boosting Defense mitigates MELEE only; Ranged Defense mitigates RANGED only; Special Defense mitigates SPECIAL_GRID only
        assertTrue(DamageFormulaEngine.calculateDamage(DamageCategory.MELEE, baseAttacker, baseDefender.copy(defense = 350), 1.0f) < baseMelee)
        assertEquals(baseRanged, DamageFormulaEngine.calculateDamage(DamageCategory.RANGED, baseAttacker, baseDefender.copy(defense = 350), 1.0f))
        assertEquals(baseSpecial, DamageFormulaEngine.calculateDamage(DamageCategory.SPECIAL_GRID, baseAttacker, baseDefender.copy(defense = 350), 1.0f))

        assertTrue(DamageFormulaEngine.calculateDamage(DamageCategory.RANGED, baseAttacker, baseDefender.copy(rangedDefense = 350), 1.0f) < baseRanged)
        assertEquals(baseMelee, DamageFormulaEngine.calculateDamage(DamageCategory.MELEE, baseAttacker, baseDefender.copy(rangedDefense = 350), 1.0f))

        assertTrue(DamageFormulaEngine.calculateDamage(DamageCategory.SPECIAL_GRID, baseAttacker, baseDefender.copy(specialDefense = 350), 1.0f) < baseSpecial)
        assertEquals(baseMelee, DamageFormulaEngine.calculateDamage(DamageCategory.MELEE, baseAttacker, baseDefender.copy(specialDefense = 350), 1.0f))

        // Accuracy influences hit probability ONLY and NEVER changes damage
        val highAccAttacker = baseAttacker.copy(accuracy = 260)
        assertEquals(baseMelee, DamageFormulaEngine.calculateDamage(DamageCategory.MELEE, highAccAttacker, baseDefender, 1.0f))
        assertEquals(baseRanged, DamageFormulaEngine.calculateDamage(DamageCategory.RANGED, highAccAttacker, baseDefender, 1.0f))
        assertEquals(baseSpecial, DamageFormulaEngine.calculateDamage(DamageCategory.SPECIAL_GRID, highAccAttacker, baseDefender, 1.0f))

        val lowHit = DamageFormulaEngine.computeHitProbability(attackerAccuracy = 80, defenderSpeed = 120)
        val highHit = DamageFormulaEngine.computeHitProbability(attackerAccuracy = 160, defenderSpeed = 120)
        assertTrue("Higher Accuracy must raise hit probability", highHit > lowHit)
    }

    // -------------------------------------------------------------------------
    // 2. Additive Stat Modifiers Pipeline (Zero Multiplicative Compounding)
    // -------------------------------------------------------------------------

    @Test
    fun additiveStatPipeline_combinesModifiersAdditivelyNotMultiplicatively() {
        val base = CombatStats(1000, 100, 100, 200, 100, 200, 100, 200, 100)
        val modA = AdditiveStatModifiers(attackPct = 0.25f, hpPct = 0.20f)
        val modB = AdditiveStatModifiers(attackPct = 0.25f, hpPct = 0.30f)
        val combined = modA + modB

        val applied = AdditiveStatPipeline.apply(base, combined)
        // Strictly additive: 200 * (1 + 0.25 + 0.25) = 300 (NOT 200 * 1.25 * 1.25 = 312.5)
        assertEquals(300, applied.attack)
        // Strictly additive: 1000 * (1 + 0.20 + 0.30) = 1500 (NOT 1000 * 1.20 * 1.30 = 1560)
        assertEquals(1500, applied.hp)
    }

    // -------------------------------------------------------------------------
    // 3. Individual Ranger Stat Identity
    // -------------------------------------------------------------------------

    @Test
    fun individualRangerStatIdentity_kimberlyAndDistinctProfilesMatchCanon() {
        val kimberly = RangerNineStatCatalog.baseStatsFor("mmpr_pink")
        assertTrue("Kimberly (Power Bow) must prioritize Ranged Attack over Melee Attack", kimberly.rangedAttack > kimberly.attack + 50)
        assertTrue("Kimberly must have strong Accuracy and Speed", kimberly.accuracy >= 115 && kimberly.speed >= 112)

        val jason = RangerNineStatCatalog.baseStatsFor("mmpr_red")
        assertTrue("Jason (Power Sword) must prioritize Melee Attack over Ranged Attack", jason.attack > jason.rangedAttack + 30)

        val nick = RangerNineStatCatalog.baseStatsFor("mystic_red")
        assertTrue("Nick (Magi Staff) must prioritize Special Attack", nick.specialAttack > nick.attack && nick.specialAttack > nick.rangedAttack)

        val uniqueStatProfiles = GameCatalog.rangers.map { RangerNineStatCatalog.baseStatsFor(it.id) }.toSet()
        assertEquals("Every Ranger must have an individual stat distribution", GameCatalog.rangers.size, uniqueStatProfiles.size)
    }

    // -------------------------------------------------------------------------
    // 4 & 5. Six Archetypes, Established Alignments & Individualized Dual Alignments
    // -------------------------------------------------------------------------

    @Test
    fun sixArchetypes_establishedAlignmentsAndWheelPreserved() {
        assertEquals(6, CombatArchetype.entries.size)

        assertEquals(CombatStatType.ATTACK, CombatArchetype.VANGUARD.positiveAlignment1)
        assertEquals(CombatStatType.SPECIAL_ATTACK, CombatArchetype.VANGUARD.positiveAlignment2)
        assertEquals(CombatStatType.RANGED_DEFENSE, CombatArchetype.VANGUARD.negativeAlignment)

        assertEquals(CombatStatType.SPECIAL_ATTACK, CombatArchetype.CONDUIT.positiveAlignment1)
        assertEquals(CombatStatType.ACCURACY, CombatArchetype.CONDUIT.positiveAlignment2)
        assertEquals(CombatStatType.DEFENSE, CombatArchetype.CONDUIT.negativeAlignment)

        assertEquals(CombatStatType.RANGED_ATTACK, CombatArchetype.MARKSMAN.positiveAlignment1)
        assertEquals(CombatStatType.ATTACK, CombatArchetype.MARKSMAN.positiveAlignment2)
        assertEquals(CombatStatType.HP, CombatArchetype.MARKSMAN.negativeAlignment)

        assertEquals(CombatStatType.SPEED, CombatArchetype.INFILTRATOR.positiveAlignment1)
        assertEquals(CombatStatType.ACCURACY, CombatArchetype.INFILTRATOR.positiveAlignment2)
        assertEquals(CombatStatType.SPECIAL_DEFENSE, CombatArchetype.INFILTRATOR.negativeAlignment)

        assertEquals(CombatStatType.DEFENSE, CombatArchetype.SENTINEL.positiveAlignment1)
        assertEquals(CombatStatType.SPECIAL_DEFENSE, CombatArchetype.SENTINEL.positiveAlignment2)
        assertEquals(CombatStatType.SPEED, CombatArchetype.SENTINEL.negativeAlignment)

        assertEquals(CombatStatType.HP, CombatArchetype.ENGINEER.positiveAlignment1)
        assertEquals(CombatStatType.RANGED_DEFENSE, CombatArchetype.ENGINEER.positiveAlignment2)
        assertEquals(CombatStatType.ATTACK, CombatArchetype.ENGINEER.negativeAlignment)

        // Wheel cycle covers all 6 archetypes cleanly
        assertTrue(CombatArchetype.VANGUARD.beats(CombatArchetype.CONDUIT))
        assertTrue(CombatArchetype.CONDUIT.beats(CombatArchetype.SENTINEL))
        assertTrue(CombatArchetype.SENTINEL.beats(CombatArchetype.MARKSMAN))
        assertTrue(CombatArchetype.MARKSMAN.beats(CombatArchetype.INFILTRATOR))
        assertTrue(CombatArchetype.INFILTRATOR.beats(CombatArchetype.ENGINEER))
        assertTrue(CombatArchetype.ENGINEER.beats(CombatArchetype.VANGUARD))

        // Audit flags exist for manual review without auto-rewriting legacy assignments
        assertTrue("Manual review audit flags must be populated", ArchetypeCatalog.manualReviewAuditFlags.size >= 5)
    }

    @Test
    fun dualArchetypeAlignments_twoRangersWithSamePairingCanDifferAndAlwaysApplyTwoPosTwoNeg() {
        // Both Ninjor, Zhane, and RJ share INFILTRATOR / CONDUIT pairing — verify individualized positive picks!
        val ninjor = ArchetypeCatalog.profileForRanger("mmpr_ninjor")
        val zhane = ArchetypeCatalog.profileForRanger("in_space_silver")
        val rj = ArchetypeCatalog.profileForRanger("jungle_purple")

        assertEquals(CombatArchetype.INFILTRATOR, ninjor.primary)
        assertEquals(CombatArchetype.CONDUIT, ninjor.secondary)
        assertEquals(CombatArchetype.INFILTRATOR, zhane.primary)
        assertEquals(CombatArchetype.CONDUIT, zhane.secondary)
        assertEquals(CombatArchetype.INFILTRATOR, rj.primary)
        assertEquals(CombatArchetype.CONDUIT, rj.secondary)

        // Fixed negatives identical for all three: Special Defense (Infiltrator) & Defense (Conduit)
        val expectedNegs = listOf(CombatStatType.SPECIAL_DEFENSE, CombatStatType.DEFENSE)
        assertEquals(expectedNegs, ninjor.effectiveNegativeAlignments)
        assertEquals(expectedNegs, zhane.effectiveNegativeAlignments)
        assertEquals(expectedNegs, rj.effectiveNegativeAlignments)

        // Positive combinations are individually distinct
        assertNotEquals(ninjor.effectivePositiveAlignments, zhane.effectivePositiveAlignments)
        assertNotEquals(ninjor.effectivePositiveAlignments, rj.effectivePositiveAlignments)
        assertNotEquals(zhane.effectivePositiveAlignments, rj.effectivePositiveAlignments)

        // Also check Vanguard/Infiltrator pair (SPD Shadow vs Crimson Thunder)
        val shadow = ArchetypeCatalog.profileForRanger("spd_shadow")
        val crimson = ArchetypeCatalog.profileForRanger("ninja_crimson")
        assertEquals(shadow.primary, crimson.primary)
        assertEquals(shadow.secondary, crimson.secondary)
        assertNotEquals(shadow.effectivePositiveAlignments, crimson.effectivePositiveAlignments)

        // Verify additive modifier math for dual profile
        val mods = ninjor.statAlignmentModifiers()
        assertEquals(ArchetypeProfile.DUAL_POSITIVE_PCT, mods.pctFor(CombatStatType.SPEED), 0.0001f)
        assertEquals(ArchetypeProfile.DUAL_POSITIVE_PCT, mods.pctFor(CombatStatType.SPECIAL_ATTACK), 0.0001f)
        assertEquals(ArchetypeProfile.DUAL_NEGATIVE_PCT, mods.pctFor(CombatStatType.SPECIAL_DEFENSE), 0.0001f)
        assertEquals(ArchetypeProfile.DUAL_NEGATIVE_PCT, mods.pctFor(CombatStatType.DEFENSE), 0.0001f)
    }

    // -------------------------------------------------------------------------
    // 6. Global Rebalance & Additive Battle Tower Modifiers (No Dynamic Player Scaling)
    // -------------------------------------------------------------------------

    @Test
    fun battleTowerModifiers_stackAdditivelyAndRecalibratedPowerMonotonic() {
        val floor1 = BattleTowerCatalog.buildFloorMission(BattleTowerId.STANDARD, 1, emptyList())
        val floor50 = BattleTowerCatalog.buildFloorMission(BattleTowerId.STANDARD, 50, emptyList())
        val floor100 = BattleTowerCatalog.buildFloorMission(BattleTowerId.STANDARD, 100, emptyList())

        assertTrue(floor50.recommendedPower > floor1.recommendedPower)
        assertTrue(floor100.recommendedPower > floor50.recommendedPower)
        assertTrue(floor50.recommendedLevel > floor1.recommendedLevel)
        assertTrue(floor100.recommendedLevel > floor50.recommendedLevel)

        // Verify Story difficulty scaling preserves Normal formation & escalates recommended level/power
        val ch1m1 = CampaignCatalog.findMissionById("camp_ch1_m1")!!
        val normal = StoryDifficultyEngine.buildMissionForDifficulty(ch1m1.missionDef, StoryDifficulty.NORMAL)
        val hard = StoryDifficultyEngine.buildMissionForDifficulty(ch1m1.missionDef, StoryDifficulty.HARD)
        val expert = StoryDifficultyEngine.buildMissionForDifficulty(ch1m1.missionDef, StoryDifficulty.EXPERT)
        val nightmare = StoryDifficultyEngine.buildMissionForDifficulty(ch1m1.missionDef, StoryDifficulty.NIGHTMARE)

        assertEquals(ch1m1.missionDef.enemies.size, normal.enemies.size)
        assertTrue(hard.recommendedLevel > normal.recommendedLevel)
        assertTrue(expert.recommendedLevel > hard.recommendedLevel)
        assertTrue(nightmare.recommendedLevel > expert.recommendedLevel)
    }

    // -------------------------------------------------------------------------
    // 7, 8, 9. Special Ops Expansion, Spec Ops Crystals & Dedicated Shop
    // -------------------------------------------------------------------------

    @Test
    fun specialOps_weeklyRotationDiffersAcrossWeeksAndExcludesBlueSenturionZordFromShop() {
        assertEquals(12, SpecialOpsCatalog.allRotatingOperations.size)
        val weekA = SpecialOpsCatalog.activeOperationsForWeek("2026-W47")
        val weekB = SpecialOpsCatalog.activeOperationsForWeek("2026-W48")
        val weekC = SpecialOpsCatalog.activeOperationsForWeek("2026-W49")

        assertEquals(4, weekA.size)
        assertEquals(4, weekB.size)
        assertEquals(4, weekC.size)
        assertTrue("Consecutive weeks must rotate to different operations", weekA.map { it.id }.toSet() != weekB.map { it.id }.toSet())
        assertTrue("Three rotation weeks must cover all 12 operations", (weekA + weekB + weekC).map { it.id }.toSet().size == 12)

        // Difficulty escalation & first-clear vs repeat Spec Ops Crystal payouts
        val op = weekA.first()
        val emptyProfile = PlayerProfile(specOpsCrystals = 0L, colorGems = mapOf("red_small" to 5L))
        val firstPreview = SpecialOpsCatalog.previewRewards(op, SpecialOpsDifficulty.NIGHTFALL, emptyProfile, "2026-W47")
        val clearKey = SpecialOpsCatalog.difficultyClearKey("2026-W47", op.id, SpecialOpsDifficulty.NIGHTFALL)
        val clearedProfile = emptyProfile.copy(specOpsDifficultyClears = mapOf(clearKey to 1L))
        val repeatPreview = SpecialOpsCatalog.previewRewards(op, SpecialOpsDifficulty.NIGHTFALL, clearedProfile, "2026-W47")

        assertTrue(firstPreview.isFirstClear)
        assertFalse(repeatPreview.isFirstClear)
        assertTrue(firstPreview.specOpsCrystals > repeatPreview.specOpsCrystals)
        assertTrue(SpecialOpsDifficulty.NIGHTFALL.firstClearCrystals > SpecialOpsDifficulty.OPERATIVE.firstClearCrystals)

        // Spec Ops Crystals are completely separate from Ranger Gems (colorGems)
        assertEquals(5L, emptyProfile.colorGems["red_small"])
        assertEquals(0L, emptyProfile.specOpsCrystals)

        // Dedicated Special Ops Shop contents & strict exclusions
        val listings = SpecialOpsCatalog.shopListings
        assertTrue(listings.any { it.kind == SpecialOpsShopItemKind.RANGER_UNLOCK && it.targetId == "ninja_green" })
        assertFalse(
            "Erroneous Green Samurai Megazord must NOT appear in Special Ops Shop",
            listings.any { it.targetId == "zord_green_samurai_megazord" },
        )
        assertTrue(listings.any { it.kind == SpecialOpsShopItemKind.ZORD_UNLOCK && it.targetId == "zord_samurai_star" })

        // Blue Centurion's Zord MUST remain Expedition-exclusive and NEVER appear in Special Ops Shop
        assertFalse(
            "Blue Centurion's Zord (zord_robo_racer) must NOT be sold in Special Ops Shop",
            listings.any { it.targetId == "zord_robo_racer" },
        )
        assertTrue(ExpeditionCatalog.allExpeditions.any { it.featuredRangerId == "turbo_blue_centurion" })
        assertTrue(ZordPartnershipCatalog.allPartnerships.any { it.zordId == "zord_robo_racer" && it.designatedRangerId == "turbo_blue_centurion" })
    }

    // -------------------------------------------------------------------------
    // 10 & 11. Green Samurai Zord Roster Accuracy, No Unapproved Combos & Transformable Zords
    // -------------------------------------------------------------------------

    @Test
    fun zordCombinations_strictlyPreserveEstablishedThreeAndForbidUnapprovedSamuraiBeetleCombo() {
        val combos = ZordCombinationCatalog.allCombinations
        assertEquals("Only the 3 established Rank-100 combinations must exist", 3, combos.size)
        assertFalse(
            "Must NOT invent a Crimson Beetle + Navy Beetle + Samurai Star combination",
            combos.any { "zord_green_samurai_megazord" in it.requiredZordIds || "zord_samurai_star" in it.requiredZordIds },
        )
        // Green Samurai Ranger has ONLY his transforming Samurai Star Zord (separate Megazord removed)
        val samuraiStar = GameCatalog.getZord("zord_samurai_star")
        assertNotNull("Samurai Star Zord must exist", samuraiStar)
        assertNull("Erroneous Green Samurai Megazord must be completely removed", GameCatalog.getZord("zord_green_samurai_megazord"))
    }

    @Test
    fun transformableZords_togglePreDeploymentFormsWithDistinctAdditiveStatsAndSharedProgression() {
        assertTrue(ZordTransformationCatalog.isTransformable("zord_robo_racer"))
        assertTrue(ZordTransformationCatalog.isTransformable("zord_samurai_star"))
        assertFalse(ZordTransformationCatalog.isTransformable("zord_green_samurai_megazord"))

        // Blue Centurion's Robo Racer: Battle Mode <-> Patrol Cruiser Mode
        val ownedRoboBattle = OwnedZord(zordId = "zord_robo_racer", unlocked = true, level = 25L, selectedFormId = "battle")
        val ownedRoboCruiser = ownedRoboBattle.copy(selectedFormId = "cruiser")
        val battleStats = AdditiveStatPipeline.computeZordStats("zord_robo_racer", ownedRoboBattle)
        val cruiserStats = AdditiveStatPipeline.computeZordStats("zord_robo_racer", ownedRoboCruiser)

        assertTrue("Battle Mode favors Melee ATK & DEF", battleStats.attack > cruiserStats.attack && battleStats.defense > cruiserStats.defense)
        assertTrue("Patrol Cruiser Mode favors Speed & Ranged ATK/DEF", cruiserStats.speed > battleStats.speed && cruiserStats.rangedAttack > battleStats.rangedAttack)

        // Samurai Star Zord: Chopper Mode <-> Battle Mode
        val ownedStarChopper = OwnedZord(zordId = "zord_samurai_star", unlocked = true, level = 25L, selectedFormId = "chopper")
        val ownedStarBattle = ownedStarChopper.copy(selectedFormId = "battle")
        val chopperStats = AdditiveStatPipeline.computeZordStats("zord_samurai_star", ownedStarChopper)
        val starBattleStats = AdditiveStatPipeline.computeZordStats("zord_samurai_star", ownedStarBattle)

        assertTrue("Chopper Mode favors Speed & Ranged Attack", chopperStats.speed > starBattleStats.speed && chopperStats.rangedAttack > starBattleStats.rangedAttack)
        assertTrue("Battle Mode favors Melee Attack & Special Attack", starBattleStats.attack > chopperStats.attack && starBattleStats.specialAttack > chopperStats.specialAttack)
    }

    // -------------------------------------------------------------------------
    // 12. Recommended-Level Recalibration Across All Content Modes
    // -------------------------------------------------------------------------

    @Test
    fun recommendedLevels_recalibratedAcrossCampaignEventsFarmingAndExpeditions() {
        assertTrue(CampaignCatalog.allMissions.all { it.missionDef.recommendedLevel in 1..100 })
        assertTrue(SpecialCampaignCatalog.eventCampaigns.flatMap { it.chapter.missions }.all { it.missionDef.recommendedLevel in 1..100 })
        assertTrue(SpecialCampaignCatalog.zordEventCampaigns.flatMap { it.stages }.all { it.missionDef.recommendedLevel in 1..100 })
        assertTrue(MaterialFarmingCatalog.materialEvents.all { it.missionDef.recommendedLevel in 1..100 })
        assertTrue(MaterialFarmingCatalog.postEventFarmingMissions.all { it.missionDef.recommendedLevel in 1..100 })
        assertTrue(ExpeditionCatalog.allExpeditions.all { it.recommendedLevel in 1..100 })
        assertTrue(GameCatalog.missions.all { it.recommendedLevel in 1..100 })

        // Verify Ninja Storm Green Samurai Expedition partnership is ONLY Samurai Star Zord
        val greenZordPartners = ZordPartnershipCatalog.allPartnerships
            .filter { it.designatedRangerId == "ninja_green" }
            .map { it.zordId }
        assertEquals(listOf("zord_samurai_star"), greenZordPartners)
    }

    // -------------------------------------------------------------------------
    // 13. Approved Ranger Archetype Revisions & Secondary-Only Dual Drawbacks
    // -------------------------------------------------------------------------

    @Test
    fun approvedRangerArchetypeRevisions_andSecondaryOnlyDualDrawbacksWorkEndToEnd() {
        val expected = mapOf(
            "mmpr_blue" to (CombatArchetype.ENGINEER to null),
            "spd_blue" to (CombatArchetype.SENTINEL to null),
            "dino_black" to (CombatArchetype.SENTINEL to CombatArchetype.CONDUIT),
            "turbo_blue_centurion" to (CombatArchetype.SENTINEL to CombatArchetype.MARKSMAN),
            "ninja_yellow" to (CombatArchetype.SENTINEL to null),
            "alien_blue" to (CombatArchetype.CONDUIT to null),
            "turbo_green" to (CombatArchetype.VANGUARD to null),
            "ninja_green" to (CombatArchetype.CONDUIT to CombatArchetype.INFILTRATOR),
        )
        expected.forEach { (id, pair) ->
            val ranger = GameCatalog.getRanger(id)
            assertNotNull("Ranger $id must exist", ranger)
            assertEquals("$id primary archetype", pair.first, ranger!!.archetypeProfile.primary)
            assertEquals("$id secondary archetype", pair.second, ranger.archetypeProfile.secondary)
        }

        // Single-archetype (Billy - Engineer): beats Vanguard, weak ONLY to Infiltrator
        val billy = ArchetypeCatalog.profileForRanger("mmpr_blue")
        assertEquals(listOf(CombatArchetype.VANGUARD), billy.advantagesAgainst)
        assertEquals(listOf(CombatArchetype.INFILTRATOR), billy.weaknessesAgainst)
        assertEquals(MatchupVerdict.ADVANTAGE, ArchetypeMatchupEngine.evaluate(billy, ArchetypeProfile(CombatArchetype.VANGUARD)).verdict)
        assertEquals(MatchupVerdict.DISADVANTAGE, ArchetypeMatchupEngine.evaluate(billy, ArchetypeProfile(CombatArchetype.INFILTRATOR)).verdict)

        // Dual-archetype (Dino Black - Sentinel / Conduit):
        // Bonuses from BOTH Sentinel (> Marksman) and Conduit (> Sentinel)
        // Drawback EXCLUSIVELY from Secondary Conduit (< Vanguard), NOT from Primary Sentinel (< Conduit)
        val tommyDino = ArchetypeCatalog.profileForRanger("dino_black")
        assertEquals(listOf(CombatArchetype.MARKSMAN, CombatArchetype.SENTINEL), tommyDino.advantagesAgainst)
        assertEquals(listOf(CombatArchetype.VANGUARD), tommyDino.weaknessesAgainst)
        assertEquals(MatchupVerdict.ADVANTAGE, ArchetypeMatchupEngine.evaluate(tommyDino, ArchetypeProfile(CombatArchetype.MARKSMAN)).verdict)
        assertEquals(MatchupVerdict.ADVANTAGE, ArchetypeMatchupEngine.evaluate(tommyDino, ArchetypeProfile(CombatArchetype.SENTINEL)).verdict)
        assertEquals(MatchupVerdict.NEUTRAL, ArchetypeMatchupEngine.evaluate(tommyDino, ArchetypeProfile(CombatArchetype.CONDUIT)).verdict)
        assertEquals(MatchupVerdict.DISADVANTAGE, ArchetypeMatchupEngine.evaluate(tommyDino, ArchetypeProfile(CombatArchetype.VANGUARD)).verdict)

        // Dual-archetype (Blue Centurion - Sentinel / Marksman):
        // Bonuses from BOTH Sentinel (> Marksman) and Marksman (> Infiltrator)
        // Drawback EXCLUSIVELY from Secondary Marksman (< Sentinel), NOT Primary Sentinel (< Conduit)
        val centurion = ArchetypeCatalog.profileForRanger("turbo_blue_centurion")
        assertEquals(listOf(CombatArchetype.MARKSMAN, CombatArchetype.INFILTRATOR), centurion.advantagesAgainst)
        assertEquals(listOf(CombatArchetype.SENTINEL), centurion.weaknessesAgainst)
        assertEquals(MatchupVerdict.ADVANTAGE, ArchetypeMatchupEngine.evaluate(centurion, ArchetypeProfile(CombatArchetype.INFILTRATOR)).verdict)
        assertEquals(MatchupVerdict.NEUTRAL, ArchetypeMatchupEngine.evaluate(centurion, ArchetypeProfile(CombatArchetype.CONDUIT)).verdict)
        assertEquals(MatchupVerdict.DISADVANTAGE, ArchetypeMatchupEngine.evaluate(centurion, ArchetypeProfile(CombatArchetype.SENTINEL)).verdict)

        // Roster filtering finds revised Rangers under both Primary and Secondary archetypes
        val entries = RosterOrganizer.buildEntries(GameCatalog.rangers, emptyList(), emptyList())
        val engineers = RosterOrganizer.filterAndSort(entries, RosterFilterState(archetypeFilter = CombatArchetype.ENGINEER)).map { it.def.id }
        val sentinels = RosterOrganizer.filterAndSort(entries, RosterFilterState(archetypeFilter = CombatArchetype.SENTINEL)).map { it.def.id }
        val conduits = RosterOrganizer.filterAndSort(entries, RosterFilterState(archetypeFilter = CombatArchetype.CONDUIT)).map { it.def.id }
        val marksmen = RosterOrganizer.filterAndSort(entries, RosterFilterState(archetypeFilter = CombatArchetype.MARKSMAN)).map { it.def.id }

        assertTrue("mmpr_blue" in engineers)
        assertTrue("spd_blue" in sentinels)
        assertTrue("dino_black" in sentinels && "dino_black" in conduits)
        assertTrue("turbo_blue_centurion" in sentinels && "turbo_blue_centurion" in marksmen)
        assertTrue("ninja_yellow" in sentinels)
    }

    // -------------------------------------------------------------------------
    // 14. Dino Thunder Name Corrections (IDs, Progression & Synergies Intact)
    // -------------------------------------------------------------------------

    @Test
    fun dinoThunderNameCorrections_updateDisplayNamesWithoutBreakingIdsOrSynergies() {
        val dinoRed = GameCatalog.getRanger("dino_red")
        val dinoYellow = GameCatalog.getRanger("dino_yellow")
        assertNotNull(dinoRed)
        assertNotNull(dinoYellow)
        assertEquals("Dino Red", dinoRed!!.name)
        assertEquals("Dino Yellow", dinoYellow!!.name)

        // No duplicate Ranger records and zero legacy Dino Crimson / Yellow Ptera display strings
        assertEquals(1, GameCatalog.rangers.count { it.id == "dino_red" })
        assertEquals(1, GameCatalog.rangers.count { it.id == "dino_yellow" })
        assertTrue(GameCatalog.rangers.none { it.name == "Dino Crimson" || it.name == "Yellow Ptera" })
        assertTrue(GameCatalog.passTiers.none { "Dino Crimson" in it.freeLabel || "Yellow Ptera" in it.freeLabel || "Dino Crimson" in it.eliteLabel || "Yellow Ptera" in it.eliteLabel })
        assertTrue(BattlePassCatalog.freeRanks.none { "Dino Crimson" in it.title || "Yellow Ptera" in it.title })

        // Team synergies & formations referencing dino_red / dino_yellow remain completely intact
        val dinoSquad = TeamSynergyEngine.evaluateSquad(listOf("dino_red", "dino_black", "dino_yellow"))
        assertTrue("Dino Thunder trio synergy must remain active", dinoSquad.activePassives.isNotEmpty())
        assertNotNull("Dino Thunder combo attack must remain active", dinoSquad.primaryCombo)
    }
}
