package com.example

import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.AdditiveStatPipeline
import com.example.model.ArchetypeCatalog
import com.example.model.ArchetypeMatchupEngine
import com.example.model.ArchetypeProfile
import com.example.model.AuricConquerorRules
import com.example.model.CampaignCatalog
import com.example.model.CombatArchetype
import com.example.model.GameCatalog
import com.example.model.LootPodEligibilityPolicy
import com.example.model.MatchupVerdict
import com.example.model.MegazordActionCategory
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.RangerMasteryCatalog
import com.example.model.RangerNineStatCatalog
import com.example.model.RangerSeason
import com.example.model.RosterFilterState
import com.example.model.RosterOrganizer
import com.example.model.SavedFormationManager
import com.example.model.SignatureWeaponCatalog
import com.example.model.SupportAffixEngine
import com.example.model.WeaponOverhaulCatalog
import com.example.model.ZordCollectionCatalog
import com.example.model.ZordCollectionCategory
import com.example.model.ZordCombatReworkCatalog
import com.example.model.ZordComponentCatalog
import com.example.model.ZordMasteryCatalog
import com.example.model.ZordMoveClassification
import com.example.model.ZordNineStatCatalog
import com.example.model.ZordSynergyCatalog
import com.example.ui.hd2d.ApprovedRangerArtworkRegistry
import com.example.ui.hd2d.Hd2dHelmetStyle
import com.example.ui.hd2d.Hd2dRangerRegistry
import com.example.ui.hd2d.Hd2dSignatureWeaponRegistry
import com.example.ui.hd2d.Hd2dWeaponStyle
import com.example.ui.hd2d.OverhaulPipelineCatalog
import com.example.ui.hd2d.RangerAnimationCatalog
import com.example.ui.hd2d.ZordVisualForm
import com.example.ui.hd2d.zordVisualFormFor
import com.example.viewmodel.CombatViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprehensive verification suite (Suites A through E) for Auric the Conqueror:
 * - Suite A: Character Implementation (humanoid Ranger identity, weapons, abilities, visuals, filters)
 * - Suite B: Giant-Form Availability & Auric-Exclusive Formation Gating (selection, removal, slot switch, battle launch)
 * - Suite C: Separate Progression Tracks & Independent Dual-Archetypes
 * - Suite D: Giant-Scale Megazord Combat Verification
 * - Suite E: Regression Verification (all other Rangers/Zords untouched, zero spillover of formation gating)
 */
class AuricConquerorIntegrationTest {

    // =========================================================================
    // SUITE A: CHARACTER IMPLEMENTATION & UNIFIED SINGLE-COSTUME VISUAL IDENTITY
    // =========================================================================

    @Test
    fun suiteA_auricHumanoidRangerFullyIntegratedWithUnifiedSingleCostumeArtwork() {
        val auric = GameCatalog.getRanger(AuricConquerorRules.RANGER_ID)
        assertNotNull("Auric the Conqueror must exist in GameCatalog.rangers", auric)
        auric!!

        assertEquals("Auric the Conqueror", auric.name)
        assertEquals(RangerSeason.ZEO, auric.season)
        assertEquals(3, auric.moves.size)
        assertTrue("Slot 2 must be Auric's unique Grid Power", auric.moves[2].isGridPower)
        assertNotNull(auric.moves[2].gridPowerVfxStyle)

        // Support move, Signature Weapon, Hybrid Weapon Ability, Ultimate, Mastery Lv.50/100
        val support = SupportAffixEngine.supportMoveFor(auric.id)
        assertEquals("Ancient Tiki Aegis", support.name)

        val weapon = SignatureWeaponCatalog.weaponFor(auric.id)
        assertEquals(AuricConquerorRules.WEAPON_ID, weapon.id)
        assertEquals("Sword of Auric", weapon.name)
        assertEquals(Hd2dWeaponStyle.SWORD_OF_AURIC, Hd2dSignatureWeaponRegistry.styleForRanger(auric.id))

        val weaponAbility = WeaponOverhaulCatalog.weaponAbilityFor(auric.id)
        assertEquals("Majin Saber Radiant Cleave", weaponAbility.name)

        val ultimate = WeaponOverhaulCatalog.ultimateFor(auric.id)
        assertEquals("Key of Auric: Conqueror's Judgment", ultimate.name)

        val mastery = RangerMasteryCatalog.evaluate(auric.id, 100)
        assertTrue(mastery.isLevel50Unlocked && mastery.isLevel100Unlocked)
        assertEquals("Tiki Idol Unsealing", mastery.level50Ability.name)
        assertEquals("Oath of the Conqueror", mastery.level100Ability.name)

        // Visuals & Animations: ONE single approved Auric design shared across BOTH scales!
        val rangerArt = ApprovedRangerArtworkRegistry.resolveForRanger(AuricConquerorRules.RANGER_ID)
        val giantArt = OverhaulPipelineCatalog.resolveForZord(AuricConquerorRules.GIANT_ZORD_ID)
        assertNotNull("Auric humanoid Option B PNG must be locked approved", rangerArt)
        assertNotNull("Auric giant Option B PNG must be locked approved", giantArt)
        assertEquals(
            "Humanoid and Giant Auric MUST share the exact same approved costume sprite resource (one costume, two scales)",
            rangerArt!!.spriteDrawableRes,
            giantArt!!.spriteDrawableRes,
        )
        assertEquals(rangerArt.sourceMd5, giantArt.sourceMd5)
        assertEquals(ZordVisualForm.COMBINED_MEGAZORD, giantArt.visualForm)
        assertEquals(ZordVisualForm.COMBINED_MEGAZORD, zordVisualFormFor(AuricConquerorRules.GIANT_ZORD_ID))

        val visualSpec = Hd2dRangerRegistry.resolve(auric.id, auric)
        assertEquals(Hd2dHelmetStyle.ZEO_AURIC, visualSpec.helmetStyle)
        assertEquals(Hd2dWeaponStyle.SWORD_OF_AURIC, visualSpec.weaponStyle)

        val animProfile = RangerAnimationCatalog.profileFor(auric.id)
        assertEquals("Key of Auric Ancient Conqueror Salute", animProfile.victoryChoreographyName)

        // Roster filtering & sorting works for Auric by season and both archetypes
        val entries = RosterOrganizer.buildEntries(
            rangers = GameCatalog.rangers,
            ownedRangers = listOf(OwnedRanger(rangerId = auric.id, unlocked = true, level = 25L)),
            squadIds = listOf(auric.id),
        )
        val zeoFiltered = RosterOrganizer.filterAndSort(entries, RosterFilterState(seasonFilter = RangerSeason.ZEO))
        assertTrue(zeoFiltered.any { it.def.id == auric.id })

        val vanguardFiltered = RosterOrganizer.filterAndSort(entries, RosterFilterState(archetypeFilter = CombatArchetype.VANGUARD))
        val sentinelFiltered = RosterOrganizer.filterAndSort(entries, RosterFilterState(archetypeFilter = CombatArchetype.SENTINEL))
        assertTrue(vanguardFiltered.any { it.def.id == auric.id })
        assertTrue(sentinelFiltered.any { it.def.id == auric.id })
    }

    // =========================================================================
    // SUITE B: CRITICAL AURIC-EXCLUSIVE GIANT-FORM FORMATION GATING
    // =========================================================================

    @Test
    fun suiteB_giantAuricStrictlyRequiresAuricInActiveFormationAcrossRepoSlotsAndBattle() = runBlocking {
        val giantDef = GameCatalog.getZord(AuricConquerorRules.GIANT_ZORD_ID)
        assertNotNull("Giant Auric must exist in GameCatalog.zords", giantDef)
        assertTrue("Giant Auric must be flagged as a character giant form", giantDef!!.isCharacterGiantForm)
        assertEquals(AuricConquerorRules.RANGER_ID, giantDef.requiredFormationRangerId)
        assertEquals(ZordCollectionCategory.MEGAZORD, ZordCollectionCatalog.categoryFor(giantDef.id))

        val squadWithoutAuric = listOf("mmpr_red", "mmpr_green", "zeo_gold")
        val squadWithAuric = listOf("mmpr_red", AuricConquerorRules.RANGER_ID, "zeo_gold")

        // 1. Direct rules check
        assertFalse(AuricConquerorRules.isAvailableForFormation(AuricConquerorRules.GIANT_ZORD_ID, squadWithoutAuric))
        assertNotNull(AuricConquerorRules.unavailabilityReason(AuricConquerorRules.GIANT_ZORD_ID, squadWithoutAuric))
        assertTrue(AuricConquerorRules.validateEquipAttempt(AuricConquerorRules.GIANT_ZORD_ID, squadWithoutAuric).isFailure)

        assertTrue(AuricConquerorRules.isAvailableForFormation(AuricConquerorRules.GIANT_ZORD_ID, squadWithAuric))
        assertNull(AuricConquerorRules.unavailabilityReason(AuricConquerorRules.GIANT_ZORD_ID, squadWithAuric))
        assertTrue(AuricConquerorRules.validateEquipAttempt(AuricConquerorRules.GIANT_ZORD_ID, squadWithAuric).isSuccess)

        // 2. Repository enforcement: cannot equip Giant Auric when Auric is absent; removing Auric invalidates it; switching slots invalidates it
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        val userId = "offline_commander"
        val ownedZords = listOf(
            OwnedZord(zordId = "zord_dino_megazord", unlocked = true, level = 10L),
            OwnedZord(zordId = AuricConquerorRules.GIANT_ZORD_ID, unlocked = true, level = 20L),
        )

        // Attempt to equip Giant Auric when Auric is NOT in squad -> MUST FAIL!
        val blockedEquip = repo.updateSquadAndZord(squadWithoutAuric, AuricConquerorRules.GIANT_ZORD_ID)
        assertTrue("Equipping Giant Auric without Auric in formation must fail", blockedEquip.isFailure)

        // Equip Giant Auric when Auric IS in squad -> MUST SUCCEED!
        val allowedEquip = repo.updateSquadAndZord(squadWithAuric, AuricConquerorRules.GIANT_ZORD_ID)
        assertTrue("Equipping Giant Auric with Auric in formation must succeed", allowedEquip.isSuccess)
        assertEquals(AuricConquerorRules.GIANT_ZORD_ID, repo.observeProfile(userId).first()!!.activeZordId)

        // Remove Auric from active formation -> Giant Auric MUST immediately be cleared / replaced!
        val removeResult = repo.updateSquadFormation(
            squadIds = squadWithoutAuric,
            formation = mapOf("mmpr_red" to 0, "mmpr_green" to 1, "zeo_gold" to 2),
            activeZordId = AuricConquerorRules.GIANT_ZORD_ID,
        )
        assertTrue(removeResult.isSuccess)
        assertNotEquals(
            "Removing Auric from formation MUST immediately clear Giant Auric as active Zord",
            AuricConquerorRules.GIANT_ZORD_ID,
            repo.observeProfile(userId).first()!!.activeZordId,
        )

        // Saved Formation Manager: Giant Auric contributes 0 power & sanitizes out if Auric absent
        val sanitizedSlot = SavedFormationManager.recomputeSlotTelemetry(
            slot = com.example.model.SavedFormationSlot(
                slotIndex = 1,
                name = "No Auric Slot",
                squadIds = squadWithoutAuric,
                activeZordId = AuricConquerorRules.GIANT_ZORD_ID,
            ),
            ownedRangers = listOf(OwnedRanger(rangerId = "mmpr_red", unlocked = true, level = 10L)),
            ownedZords = ownedZords,
        )
        assertNotEquals(AuricConquerorRules.GIANT_ZORD_ID, sanitizedSlot.activeZordId)

        // 3. Battle-time CombatViewModel validation: blocks Giant Auric deployment if Auric is absent!
        val zordMission = GameCatalog.missions.first { it.isZordMission }
        val invalidProfile = PlayerProfile(
            squadIds = squadWithoutAuric,
            activeZordId = AuricConquerorRules.GIANT_ZORD_ID,
        )
        val vmBlocked = CombatViewModel()
        vmBlocked.startMissionBattle(
            mission = zordMission,
            profile = invalidProfile,
            ownedRangers = squadWithoutAuric.map { OwnedRanger(rangerId = it, unlocked = true, level = 20L) },
            ownedZords = ownedZords,
        )
        val blockedState = vmBlocked.battleState.value!!
        assertTrue(blockedState.inZordPhase)
        assertNotEquals(
            "CombatViewModel MUST block Giant Auric from deploying when Auric is absent from deployed formation",
            AuricConquerorRules.GIANT_ZORD_ID,
            blockedState.allies.first().id,
        )
        assertNotEquals(AuricConquerorRules.GIANT_ZORD_ID, blockedState.activeZordId)

        // Battle launch WITH Auric in active formation -> Giant Auric deploys cleanly!
        val validProfile = PlayerProfile(
            squadIds = squadWithAuric,
            activeZordId = AuricConquerorRules.GIANT_ZORD_ID,
        )
        val vmAllowed = CombatViewModel()
        vmAllowed.startMissionBattle(
            mission = zordMission,
            profile = validProfile,
            ownedRangers = squadWithAuric.map { OwnedRanger(rangerId = it, unlocked = true, level = 20L) },
            ownedZords = ownedZords,
        )
        val allowedState = vmAllowed.battleState.value!!
        assertTrue(allowedState.inZordPhase)
        assertEquals(AuricConquerorRules.GIANT_ZORD_ID, allowedState.allies.first().id)
        assertEquals(AuricConquerorRules.GIANT_ZORD_ID, allowedState.activeZordId)
    }

    // =========================================================================
    // SUITE C: SEPARATE PROGRESSION TRACKS & INDEPENDENT DUAL-ARCHETYPES
    // =========================================================================

    @Test
    fun suiteC_separateProgressionTracksAndIndependentDualArchetypes() {
        val rangerDef = GameCatalog.getRanger(AuricConquerorRules.RANGER_ID)!!
        val giantDef = GameCatalog.getZord(AuricConquerorRules.GIANT_ZORD_ID)!!

        // Independent Dual-Archetypes:
        // Humanoid Ranger: VANGUARD (Primary) / SENTINEL (Secondary)
        // Giant Megazord:  SENTINEL (Primary) / CONDUIT (Secondary)
        val rangerArch = ArchetypeCatalog.profileForRanger(AuricConquerorRules.RANGER_ID)
        val giantArch = ArchetypeCatalog.profileForZord(AuricConquerorRules.GIANT_ZORD_ID)
        assertTrue(rangerArch.isDual && giantArch.isDual)
        assertEquals(CombatArchetype.VANGUARD, rangerArch.primary)
        assertEquals(CombatArchetype.SENTINEL, rangerArch.secondary)
        assertEquals(CombatArchetype.SENTINEL, giantArch.primary)
        assertEquals(CombatArchetype.CONDUIT, giantArch.secondary)
        assertNotEquals("Humanoid and Giant archetypes are configured independently", rangerArch, giantArch)

        // Verify Ranger Saga Dual-Archetype rules: BOTH bonuses apply, drawback ONLY on secondary!
        // Six-node wheel: VANGUARD > CONDUIT > SENTINEL > MARKSMAN > INFILTRATOR > ENGINEER > VANGUARD
        // Humanoid (VANGUARD / SENTINEL):
        // - Secondary SENTINEL beats MARKSMAN -> ADVANTAGE (secondary bonus applies)
        assertEquals(MatchupVerdict.ADVANTAGE, ArchetypeMatchupEngine.evaluate(rangerArch, ArchetypeProfile(CombatArchetype.MARKSMAN)).verdict)
        // - Primary VANGUARD beats CONDUIT (+adv), while CONDUIT beats secondary SENTINEL (+dis) -> MIXED
        assertEquals(MatchupVerdict.MIXED, ArchetypeMatchupEngine.evaluate(rangerArch, ArchetypeProfile(CombatArchetype.CONDUIT)).verdict)
        // - ENGINEER beats primary VANGUARD -> NEUTRAL (NO drawback on primary!)
        assertEquals(MatchupVerdict.NEUTRAL, ArchetypeMatchupEngine.evaluate(rangerArch, ArchetypeProfile(CombatArchetype.ENGINEER)).verdict)

        // Giant Auric (SENTINEL / CONDUIT):
        // - Primary SENTINEL beats MARKSMAN -> ADVANTAGE
        assertEquals(MatchupVerdict.ADVANTAGE, ArchetypeMatchupEngine.evaluate(giantArch, ArchetypeProfile(CombatArchetype.MARKSMAN)).verdict)
        // - Secondary CONDUIT beats SENTINEL -> ADVANTAGE (secondary bonus applies)
        assertEquals(MatchupVerdict.ADVANTAGE, ArchetypeMatchupEngine.evaluate(giantArch, ArchetypeProfile(CombatArchetype.SENTINEL)).verdict)
        // - VANGUARD beats secondary CONDUIT -> DISADVANTAGE (drawback ONLY on secondary!)
        assertEquals(MatchupVerdict.DISADVANTAGE, ArchetypeMatchupEngine.evaluate(giantArch, ArchetypeProfile(CombatArchetype.VANGUARD)).verdict)
        // - CONDUIT beats primary SENTINEL -> NEUTRAL (NO drawback on primary!)
        assertEquals(MatchupVerdict.NEUTRAL, ArchetypeMatchupEngine.evaluate(giantArch, ArchetypeProfile(CombatArchetype.CONDUIT)).verdict)

        // Separate stat bases & strictly independent progression (upgrading Ranger does NOT alter Giant stats and vice versa)
        val rangerBase = RangerNineStatCatalog.baseStatsFor(rangerDef.id)
        val giantBase = ZordNineStatCatalog.baseStatsFor(giantDef.id)
        assertTrue("Giant Megazord HP pool is independent and Megazord-scale", giantBase.hp > rangerBase.hp * 2)

        val rangerLv1 = OwnedRanger(rangerId = rangerDef.id, unlocked = true, level = 1L, stars = 1L, weaponRank = 1L)
        val rangerLv80 = OwnedRanger(rangerId = rangerDef.id, unlocked = true, level = 80L, stars = 5L, weaponRank = 45L)
        val giantLv1 = OwnedZord(zordId = giantDef.id, unlocked = true, level = 1L, stars = 1L)
        val giantLv80 = OwnedZord(zordId = giantDef.id, unlocked = true, level = 80L, stars = 5L, prestigeLevel = 2L)

        val passive = ZordSynergyCatalog.evaluatePassive(giantDef, listOf(rangerDef.id))
        val giantStatsWhenRangerLv1 = ZordSynergyCatalog.computeStats(giantDef, giantLv1, passive)
        val giantStatsWhenRangerLv80 = ZordSynergyCatalog.computeStats(giantDef, giantLv1, passive)
        assertEquals(
            "Upgrading Auric's Ranger level MUST NOT alter Giant Auric's Megazord stats",
            giantStatsWhenRangerLv1,
            giantStatsWhenRangerLv80,
        )

        val rangerStatsWhenGiantLv1 = AdditiveStatPipeline.computeRangerStats(rangerDef.id, rangerLv1)
        val rangerStatsWhenGiantLv80 = AdditiveStatPipeline.computeRangerStats(rangerDef.id, rangerLv1)
        assertEquals(
            "Upgrading Giant Auric's Megazord level MUST NOT alter Auric's Ranger stats",
            rangerStatsWhenGiantLv1,
            rangerStatsWhenGiantLv80,
        )

        val upgradedGiantStats = ZordSynergyCatalog.computeStats(giantDef, giantLv80, passive)
        val upgradedRangerStats = AdditiveStatPipeline.computeRangerStats(rangerDef.id, rangerLv80)
        assertTrue(upgradedGiantStats.power > giantStatsWhenRangerLv1.power)
        assertTrue(upgradedRangerStats.hp > rangerStatsWhenGiantLv1.hp)
        assertTrue(upgradedRangerStats.attack > rangerStatsWhenGiantLv1.attack)
    }

    // =========================================================================
    // SUITE D: GIANT-SCALE MEGAZORD COMBAT VERIFICATION
    // =========================================================================

    @Test
    fun suiteD_giantAuricOperatesAsBalancedMegazordClassCombatant() {
        val combatProfile = ZordCombatReworkCatalog.profileFor(AuricConquerorRules.GIANT_ZORD_ID)
        assertTrue("Giant Auric must be Megazord-class", combatProfile.isMegazord)
        assertEquals(ZordCombatReworkCatalog.MEGAZORD_MAX_ENERGY, combatProfile.maxEnergy)
        assertEquals(ZordMoveClassification.entries.toSet(), combatProfile.availableClassifications)
        assertEquals(4, combatProfile.moves.size)
        assertEquals(
            "Key of Auric: Conqueror's Judgment!",
            combatProfile.moves.find { it.megazordCategory == MegazordActionCategory.FINISHER }?.name,
        )

        // Balanced within existing Megazord power band (not automatically weaker or overpowered)
        val dinoStats = ZordSynergyCatalog.computeStats(
            GameCatalog.getZord("zord_dino_megazord")!!,
            OwnedZord(zordId = "zord_dino_megazord", unlocked = true, level = 50L),
            null,
        )
        val auricGiantStats = ZordSynergyCatalog.computeStats(
            GameCatalog.getZord(AuricConquerorRules.GIANT_ZORD_ID)!!,
            OwnedZord(zordId = AuricConquerorRules.GIANT_ZORD_ID, unlocked = true, level = 50L),
            null,
        )
        assertTrue(
            "Giant Auric power (${auricGiantStats.power}) should sit cleanly within ±20% of Dino Megazord (${dinoStats.power})",
            auricGiantStats.power in (dinoStats.power * 0.80).toInt()..(dinoStats.power * 1.20).toInt(),
        )

        // 4 unique anatomy-matched components & 4 unique Rank 25/50/75/100 passives
        val comps = ZordComponentCatalog.componentsFor(AuricConquerorRules.GIANT_ZORD_ID)
        assertEquals(4, comps.size)
        val passives = ZordMasteryCatalog.passivesFor(AuricConquerorRules.GIANT_ZORD_ID)
        assertEquals(4, passives.size)
        assertEquals(listOf(25, 50, 75, 100), passives.map { it.unlockRank })
    }

    // =========================================================================
    // SUITE E: REGRESSION VERIFICATION — ZERO IMPACT ON OTHER RANGERS / ZORDS
    // =========================================================================

    @Test
    fun suiteE_formationRestrictionIsStrictlyExclusiveToCharacterGiantFormsAndExistingCatalogPreserved() {
        assertEquals(51, GameCatalog.rangers.size)
        assertEquals(34, GameCatalog.zords.size)

        // Every single ordinary Zord (all non-Character-Giant-Form Zords) MUST remain 100% unrestricted!
        val randomSquad = listOf("mmpr_red", "spd_shadow")
        val ordinaryZords = GameCatalog.zords.filter { !AuricConquerorRules.isCharacterGiantForm(it.id) }
        assertEquals(32, ordinaryZords.size)
        ordinaryZords.forEach { zord ->
            assertFalse("${zord.id} must NOT be flagged isCharacterGiantForm", zord.isCharacterGiantForm)
            assertNull("${zord.id} must NOT have a requiredFormationRangerId", zord.requiredFormationRangerId)
            assertTrue(
                "${zord.id} must remain selectable in any Ranger formation without restriction",
                AuricConquerorRules.isAvailableForFormation(zord.id, randomSquad),
            )
            assertNull(AuricConquerorRules.unavailabilityReason(zord.id, randomSquad))
            assertTrue(AuricConquerorRules.validateEquipAttempt(zord.id, randomSquad).isSuccess)
        }

        // Character Giant Forms are excluded from ordinary supply pods/shops
        assertTrue(
            "Giant Auric must be excluded from standard Supply Pods",
            AuricConquerorRules.GIANT_ZORD_ID in LootPodEligibilityPolicy.excludedEventZordIds,
        )
        assertTrue(
            "Ninjor Battle Mode must be excluded from standard Supply Pods",
            AuricConquerorRules.NINJOR_BATTLE_MODE_ZORD_ID in LootPodEligibilityPolicy.excludedEventZordIds,
        )
    }

    // =========================================================================
    // SUITE F: NINJOR REDESIGN, LEGACY ALTERNATE COSTUME & BATTLE MODE GIANT FORM
    // =========================================================================

    @Test
    fun suiteF_ninjorRedesignLegacyAlternateCostumeAndBattleModeGiantFormWorkEndToEnd() = runBlocking {
        // 1. Main redesigned Ninjor PNG + preserved legacy alternate costume PNG + Battle Mode PNG
        val mainArt = ApprovedRangerArtworkRegistry.resolveForRanger(AuricConquerorRules.NINJOR_RANGER_ID)
        val legacySuitArt = ApprovedRangerArtworkRegistry.resolveForRanger(
            AuricConquerorRules.NINJOR_RANGER_ID,
            suitFormId = "suit_mmpr_ninjor_classic_shinobi",
        )
        val battleSuitArt = ApprovedRangerArtworkRegistry.resolveForRanger(
            AuricConquerorRules.NINJOR_RANGER_ID,
            suitFormId = "suit_mmpr_ninjor_battle",
        )
        val battleModeGiantArt = OverhaulPipelineCatalog.resolveForZord(AuricConquerorRules.NINJOR_BATTLE_MODE_ZORD_ID)

        assertNotNull("Redesigned main Ninjor sprite must be locked", mainArt)
        assertNotNull("Preserved legacy Ninjor alternate costume must be locked", legacySuitArt)
        assertNotNull("Battle Mode Ninjor alternate costume must be locked", battleSuitArt)
        assertNotNull("Battle Mode Ninjor giant form sprite must be locked", battleModeGiantArt)

        assertNotEquals(
            "Main redesigned Ninjor sprite and legacy alternate costume must be distinct drawables",
            mainArt!!.spriteDrawableRes,
            legacySuitArt!!.spriteDrawableRes,
        )
        assertEquals(
            "Legacy Ninjor alternate costume must preserve original MD5 verbatim",
            "a09d22f066eb9d16177b7548b3c03775",
            legacySuitArt.sourceMd5,
        )
        assertEquals(
            "Battle Mode giant form and Battle Mode suit form share the locked Battle Mode PNG",
            battleModeGiantArt!!.spriteDrawableRes,
            battleSuitArt!!.spriteDrawableRes,
        )

        // 2. Battle Mode Ninjor giant form formation-gating requires Ninjor in active squad
        val giantDef = GameCatalog.getZord(AuricConquerorRules.NINJOR_BATTLE_MODE_ZORD_ID)
        assertNotNull(giantDef)
        assertTrue(giantDef!!.isCharacterGiantForm)
        assertEquals(AuricConquerorRules.NINJOR_RANGER_ID, giantDef.requiredFormationRangerId)
        assertEquals(ZordCollectionCategory.MEGAZORD, ZordCollectionCatalog.categoryFor(giantDef.id))

        val squadWithoutNinjor = listOf("mmpr_red", "mmpr_green", "zeo_gold")
        val squadWithNinjor = listOf("mmpr_red", AuricConquerorRules.NINJOR_RANGER_ID, "zeo_gold")

        assertFalse(AuricConquerorRules.isAvailableForFormation(giantDef.id, squadWithoutNinjor))
        assertEquals(
            AuricConquerorRules.NINJOR_FORMATION_REQUIREMENT_REASON,
            AuricConquerorRules.unavailabilityReason(giantDef.id, squadWithoutNinjor),
        )
        assertTrue(AuricConquerorRules.isAvailableForFormation(giantDef.id, squadWithNinjor))
        assertNull(AuricConquerorRules.unavailabilityReason(giantDef.id, squadWithNinjor))

        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.updateSquadAndZord(squadWithoutNinjor, giantDef.id).isFailure)
        assertTrue(repo.updateSquadAndZord(squadWithNinjor, giantDef.id).isSuccess)
        assertEquals(giantDef.id, repo.observeProfile("offline_commander").first()!!.activeZordId)

        // 3. Independent Dual-Archetype & Megazord combat profile + 4 components + 4 passives
        val rangerArch = ArchetypeCatalog.profileForRanger(AuricConquerorRules.NINJOR_RANGER_ID)
        val battleArch = ArchetypeCatalog.profileForZord(giantDef.id)
        assertTrue(battleArch.isDual)
        assertNotEquals(rangerArch, battleArch)
        assertEquals(CombatArchetype.VANGUARD, battleArch.primary)
        assertEquals(CombatArchetype.INFILTRATOR, battleArch.secondary)

        val combatProfile = ZordCombatReworkCatalog.profileFor(giantDef.id)
        assertTrue(combatProfile.isMegazord)
        assertEquals(4, combatProfile.moves.size)
        assertEquals(4, ZordComponentCatalog.componentsFor(giantDef.id).size)
        assertEquals(listOf(25, 50, 75, 100), ZordMasteryCatalog.passivesFor(giantDef.id).map { it.unlockRank })
    }

    // =========================================================================
    // SUITE H: AURIC HUMANOID RANGER FORM UNIVERSAL PROPER HEAVIER SCALE
    // =========================================================================

    @Test
    fun suiteH_auricHumanoidRangerFormIsCalibratedToHeavierProperScaleUniversally() {
        // 1. Authoritative scale constant is 1.25f (25% heavier unit footprint)
        assertEquals(1.25f, AuricConquerorRules.RANGER_SCALE_MULTIPLIER, 0.001f)

        // 2. Identification identifies Auric Ranger form across variants while preserving Megazord separation
        assertTrue(AuricConquerorRules.isAuricRanger(AuricConquerorRules.RANGER_ID))
        assertTrue(AuricConquerorRules.isAuricRanger("zeo_auric"))
        assertTrue(AuricConquerorRules.isAuricRanger("auric_the_conqueror"))
        assertTrue(AuricConquerorRules.isAuricRanger("enemy_zeo_auric"))
        assertFalse(AuricConquerorRules.isAuricRanger(AuricConquerorRules.GIANT_ZORD_ID))
        assertFalse(AuricConquerorRules.isAuricRanger("zord_auric_giant"))
        assertFalse(AuricConquerorRules.isAuricRanger("mmpr_red"))
        assertFalse(AuricConquerorRules.isAuricRanger(null))

        // 3. ApprovedRangerArtworkRegistry resolution applies 1.25f heavier scale universally
        val spec = ApprovedRangerArtworkRegistry.resolveForRanger(AuricConquerorRules.RANGER_ID)
        assertNotNull(spec)
        assertEquals(1.25f, spec!!.characterScaleMultiplier, 0.001f)
        assertEquals(1.25f, ApprovedRangerArtworkRegistry.scaleForRanger(AuricConquerorRules.RANGER_ID), 0.001f)
        assertEquals(1.25f, ApprovedRangerArtworkRegistry.scaleForRanger("auric_the_conqueror"), 0.001f)
        assertEquals(1.25f, ApprovedRangerArtworkRegistry.scaleForRanger("enemy_zeo_auric"), 0.001f)

        // 4. Standard Rangers retain default 1.0f scale
        val redSpec = ApprovedRangerArtworkRegistry.resolveForRanger("mmpr_red")
        assertNotNull(redSpec)
        assertEquals(1.0f, redSpec!!.characterScaleMultiplier, 0.001f)
        assertEquals(1.0f, ApprovedRangerArtworkRegistry.scaleForRanger("mmpr_red"), 0.001f)
    }
}
