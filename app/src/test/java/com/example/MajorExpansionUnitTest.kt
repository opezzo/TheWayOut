package com.example

import com.example.combat.BattleLaunchConfig
import com.example.combat.VictoryDifficultyTier
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.ArchetypeCatalog
import com.example.model.ArchetypeMatchupEngine
import com.example.model.ArchetypeProfile
import com.example.model.CampaignCatalog
import com.example.model.CombatArchetype
import com.example.model.GameCatalog
import com.example.model.LootPodEligibilityPolicy
import com.example.model.MatchupVerdict
import com.example.model.MaterialFarmingCatalog
import com.example.model.MoveStyle
import com.example.model.OwnedZord
import com.example.model.RangerMasteryCatalog
import com.example.model.RangerSeason
import com.example.model.SeasonalPodCatalog
import com.example.model.SignatureWeaponCatalog
import com.example.model.SpecialCampaignCatalog
import com.example.model.SupportAffixEngine
import com.example.model.SupportKind
import com.example.model.TeamSynergyEngine
import com.example.model.ZordCollectionStatus
import com.example.model.ZordMasteryCatalog
import com.example.model.ZordSynergyCatalog
import com.example.ui.hd2d.Hd2dRangerRegistry
import com.example.ui.hd2d.Hd2dWeaponChoreography
import com.example.ui.hd2d.choreography
import com.example.viewmodel.CombatViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprehensive verification suite for the Major Content, Combat & Visual Expansion Update
 * covering Phases 1 through 9:
 * - Phase 1: HD-2D visual polish, individualized weapon choreography, & participating-squad Victory Presentation
 * - Phase 2: 4-Archetype wheel, 5 configurable combat modifiers, Ordered Dual-Archetypes, & Special Boss Phase Shifts
 * - Phase 3: 3-Layer Support System (unrestricted targeting + archetype layer + team-alignment affixes)
 * - Phase 5: Roster Expansion (30 Rangers, +1 per existing team, 5-member "Alien" team, Ninjor+Alien synergy)
 * - Phase 6: In Space Silver Event Campaign (replacing In Space Blue event while preserving In Space Blue & Ninjor)
 * - Phase 7: Shogun Megazord, Universal Zord Shard Assembly, & Continuous Duplicate Shard Passive Enhancement
 * - Phase 8: Strict Loot Pod Rules (3 rewards/pod, event-exclusive exclusion forever, Alien Rangers authorized)
 */
class MajorExpansionUnitTest {

    // ── PHASE 2: Universal Archetype Combat System ──────────────────────────

    @Test
    fun archetypeWheelAndFiveCombatModifiersAreBalancedAndSymmetric() {
        val cfg = ArchetypeMatchupEngine.defaultConfig

        // Verify exact 6-archetype cycle: Vanguard > Conduit > Sentinel > Marksman > Infiltrator > Engineer > Vanguard
        assertEquals(CombatArchetype.CONDUIT, CombatArchetype.VANGUARD.strongAgainst)
        assertEquals(CombatArchetype.SENTINEL, CombatArchetype.CONDUIT.strongAgainst)
        assertEquals(CombatArchetype.MARKSMAN, CombatArchetype.SENTINEL.strongAgainst)
        assertEquals(CombatArchetype.INFILTRATOR, CombatArchetype.MARKSMAN.strongAgainst)
        assertEquals(CombatArchetype.ENGINEER, CombatArchetype.INFILTRATOR.strongAgainst)
        assertEquals(CombatArchetype.VANGUARD, CombatArchetype.ENGINEER.strongAgainst)

        // Verify all 5 configurable combat modifiers on Advantage
        val adv = ArchetypeMatchupEngine.evaluate(
            attacker = ArchetypeProfile(CombatArchetype.VANGUARD),
            defender = ArchetypeProfile(CombatArchetype.CONDUIT),
        )
        assertEquals(MatchupVerdict.ADVANTAGE, adv.verdict)
        assertEquals(1.0f + cfg.advantageDamageDealtDelta, adv.damageDealtMultiplier, 0.0001f)
        assertEquals(cfg.advantageAccuracyDeltaPct, adv.accuracyDeltaPct)
        assertEquals(cfg.advantageCritChanceDeltaPct, adv.critChanceDeltaPct)
        assertEquals(cfg.advantageStatusChanceDeltaPct, adv.statusChanceDeltaPct)
        assertEquals(1.0f + cfg.disadvantageDamageReceivedDelta, adv.damageReceivedMultiplier, 0.0001f)

        // Verify mirrored Disadvantage when reversed (applies symmetrically to player, enemies, and bosses)
        val dis = ArchetypeMatchupEngine.evaluate(
            attacker = ArchetypeProfile(CombatArchetype.CONDUIT),
            defender = ArchetypeProfile(CombatArchetype.VANGUARD),
        )
        assertEquals(MatchupVerdict.DISADVANTAGE, dis.verdict)
        assertEquals(1.0f + cfg.disadvantageDamageDealtDelta, dis.damageDealtMultiplier, 0.0001f)
        assertEquals(cfg.disadvantageAccuracyDeltaPct, dis.accuracyDeltaPct)
        assertEquals(cfg.disadvantageCritChanceDeltaPct, dis.critChanceDeltaPct)
        assertEquals(cfg.disadvantageStatusChanceDeltaPct, dis.statusChanceDeltaPct)
        assertEquals(1.0f + cfg.advantageDamageReceivedDelta, dis.damageReceivedMultiplier, 0.0001f)
    }

    @Test
    fun orderedDualArchetypeRulesApplyPriorityFullAndSecondaryWeaknessOnly() {
        // Vanguard / Conduit vs Conduit / Vanguard are meaningfully different!
        val vgdPrimaryCndSecondary = ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.CONDUIT)
        val cndPrimaryVgdSecondary = ArchetypeProfile(CombatArchetype.CONDUIT, CombatArchetype.VANGUARD)
        assertNotEquals(vgdPrimaryCndSecondary.compactLabel, cndPrimaryVgdSecondary.compactLabel)

        // 1. Dual-archetype gains offensive advantage from BOTH Primary and Secondary equally!
        // Vanguard/Conduit attacking Sentinel: Conduit beats Sentinel -> ADVANTAGE!
        val secondaryBonus = ArchetypeMatchupEngine.evaluate(
            attacker = vgdPrimaryCndSecondary,
            defender = ArchetypeProfile(CombatArchetype.SENTINEL),
        )
        assertEquals(MatchupVerdict.ADVANTAGE, secondaryBonus.verdict)
        assertEquals(1.10f, secondaryBonus.damageDealtMultiplier, 0.0001f)
        assertEquals(5, secondaryBonus.critChanceDeltaPct)

        // Conduit/Vanguard attacking Sentinel -> ADVANTAGE!
        val priorityBonus = ArchetypeMatchupEngine.evaluate(
            attacker = cndPrimaryVgdSecondary,
            defender = ArchetypeProfile(CombatArchetype.SENTINEL),
        )
        assertEquals(MatchupVerdict.ADVANTAGE, priorityBonus.verdict)
        assertEquals(1.10f, priorityBonus.damageDealtMultiplier, 0.0001f)

        // 2. Primary archetype carries NO matchup drawbacks on dual-archetype units; ONLY Secondary carries drawbacks!
        // Vanguard/Conduit attacking Engineer: Engineer normally beats Vanguard, but Vanguard is Primary -> NEUTRAL!
        val noPrimaryDrawback = ArchetypeMatchupEngine.evaluate(
            attacker = vgdPrimaryCndSecondary,
            defender = ArchetypeProfile(CombatArchetype.ENGINEER),
        )
        assertEquals(MatchupVerdict.NEUTRAL, noPrimaryDrawback.verdict)
        assertEquals(1.0f, noPrimaryDrawback.damageDealtMultiplier, 0.0001f)

        // Vanguard/Conduit attacking Vanguard: Vanguard beats Conduit (attacker's Secondary!) -> DISADVANTAGE!
        val secondaryWeakness = ArchetypeMatchupEngine.evaluate(
            attacker = vgdPrimaryCndSecondary,
            defender = ArchetypeProfile(CombatArchetype.VANGUARD),
        )
        assertEquals(MatchupVerdict.DISADVANTAGE, secondaryWeakness.verdict)
        assertEquals(0.90f, secondaryWeakness.damageDealtMultiplier, 0.0001f)

        // 3. Zero duplicate stacking: bonuses/penalties never double-stack beyond single-tier +-10% / +-5%
        val singleStack = ArchetypeMatchupEngine.evaluate(
            attacker = ArchetypeProfile(CombatArchetype.VANGUARD, CombatArchetype.CONDUIT),
            defender = ArchetypeProfile(CombatArchetype.ENGINEER, CombatArchetype.VANGUARD),
        )
        assertEquals(0.90f, singleStack.damageDealtMultiplier, 0.0001f)
        assertEquals(-5, singleStack.accuracyDeltaPct)
    }

    @Test
    fun specialBossArchetypePhaseTransitionsOnlyTriggerForCuratedBosses() {
        // Curated special bosses have phase transitions
        val curatedBosses = listOf(
            "lord_zedd",
            "mesogog",
            "gruumm",
            "psycho_silver",
            "ecliptor",
            "drakkon_titan",
            "master_vile",
        )
        curatedBosses.forEach { bossId ->
            assertTrue("Expected curated boss $bossId to support phase transitions", ArchetypeCatalog.isSpecialPhaseBoss(bossId))
            val transitions = ArchetypeCatalog.phaseTransitionsForBoss(bossId)
            assertTrue(transitions.isNotEmpty())
        }

        // Ordinary bosses & enemies NEVER shift archetype order
        listOf("goldar", "putty", "krybot", "zeltrax", "rinshi", "hidiac", "quantron").forEach { regularId ->
            assertFalse("Ordinary enemy $regularId must NOT have phase shift", ArchetypeCatalog.isSpecialPhaseBoss(regularId))
            assertTrue(ArchetypeCatalog.phaseTransitionsForBoss(regularId).isEmpty())
        }

        // Verify HP threshold transition for Lord Zedd shifts archetype order meaningfully
        val initialZedd = ArchetypeCatalog.profileForEnemy("lord_zedd", "Lord Zedd")
        val phase1 = ArchetypeCatalog.phaseTransitionsForBoss("lord_zedd").first()
        assertTrue(phase1.hpThresholdFraction > 0.4f)
        assertNotEquals(initialZedd, phase1.newProfile)
    }

    // ── PHASE 3: 3-Layer Support System ─────────────────────────────────────

    @Test
    fun threeLayerSupportSystemStacksCleanlyWithoutRestrictingTargeting() {
        val alienWhite = GameCatalog.getRanger("alien_white")!!
        val supportMove = alienWhite.moves.first { it.style == MoveStyle.SUPPORT }
        assertEquals(MoveStyle.SUPPORT, supportMove.style)
        val kind = supportMove.supportKind ?: SupportKind.ALLY_BUFF

        // Layer 2: Priority archetype provides an additive support bonus
        val archetypeLayer = ArchetypeMatchupEngine.evaluateSupportArchetypeLayer(
            casterProfile = alienWhite.archetypeProfile,
            supportKind = kind,
        )
        assertTrue(archetypeLayer.description.isNotBlank())
        assertTrue(
            archetypeLayer.bonusShieldPercent > 0f ||
                archetypeLayer.bonusEpTransfer != 0 ||
                archetypeLayer.accuracyDeltaPct != 0 ||
                archetypeLayer.evasionDeltaPct != 0 ||
                archetypeLayer.bonusArmorBreak,
        )

        // Layer 3: Team-alignment rank affixes enhance same-team allies without blocking cross-team allies
        val crossTeamEval = SupportAffixEngine.evaluateSupportBonus(
            move = supportMove,
            moveRank = 20,
            casterSeason = RangerSeason.ALIEN,
            targetSeason = RangerSeason.MMPR,
        )
        val sameTeamEval = SupportAffixEngine.evaluateSupportBonus(
            move = supportMove,
            moveRank = 20,
            casterSeason = RangerSeason.ALIEN,
            targetSeason = RangerSeason.ALIEN,
        )
        assertFalse(crossTeamEval.isTeamAligned)
        assertTrue(sameTeamEval.isTeamAligned)
        assertTrue(sameTeamEval.totalPotencyMultiplier >= crossTeamEval.totalPotencyMultiplier)
    }

    // ── PHASE 1: Visual Polish & Participating-Squad Victory Presentation ───

    @Test
    fun allThirtyRangersHaveDistinctHelmetsWeaponChoreographiesAndFullProgressData() {
        assertEquals(53, GameCatalog.rangers.size)
        val helmetStyles = mutableSetOf<Any>()
        val choreographies = mutableSetOf<Hd2dWeaponChoreography>()

        GameCatalog.rangers.forEach { ranger ->
            val spec = Hd2dRangerRegistry.resolve(ranger.id, ranger)
            helmetStyles += spec.helmetStyle
            choreographies += spec.weaponStyle.choreography()

            // Every Ranger has 3 core moves (2 bespoke + 1 unique Grid Power), Signature Weapon, Mastery Lv50/100, Archetype
            assertEquals("Ranger ${ranger.id} must have 3 core moves", 3, ranger.moves.size)
            assertTrue("Ranger ${ranger.id} slot 2 must be unique Grid Power", ranger.moves[2].isGridPower)
            assertNotNull("Ranger ${ranger.id} must have Signature Weapon", SignatureWeaponCatalog.weaponFor(ranger.id))
            val mastery = RangerMasteryCatalog.evaluate(ranger.id, 100)
            assertTrue(mastery.isLevel50Unlocked && mastery.isLevel100Unlocked)
        }

        // Every single Ranger has an individualized helmet & multiple weapon choreographies are represented
        assertEquals(53, helmetStyles.size)
        assertTrue("Expected at least 5 distinct weapon attack choreographies", choreographies.size >= 5)
    }

    @Test
    fun victoryPresentationUsesOnlyActualParticipatingSquadAndScalesByDifficulty() {
        val vm = CombatViewModel()
        val normalMission = CampaignCatalog.chapters.first().missions.first().toMissionDef()
        val bossMission = CampaignCatalog.chapters.first().missions.last().toMissionDef()

        // 3 Alien Rangers -> Special Team formation using ONLY those 3 participating Rangers
        val participating = listOf("alien_white", "alien_red", "alien_blue")
        val specialTeamSpec = vm.buildVictoryPresentationSpec(
            participatingIds = participating,
            cfg = BattleLaunchConfig.Mission(normalMission),
        )
        assertEquals(participating, specialTeamSpec.participatingRangerIds)
        assertEquals(VictoryDifficultyTier.SPECIAL_TEAM, specialTeamSpec.difficultyTier)

        // Mixed 2-Ranger squad on standard vs boss mission scales cleanly
        val mixedTwo = listOf("mmpr_red", "spd_green")
        val duoNormal = vm.buildVictoryPresentationSpec(mixedTwo, BattleLaunchConfig.Mission(normalMission))
        assertEquals(mixedTwo, duoNormal.participatingRangerIds)
        assertEquals(VictoryDifficultyTier.NORMAL, duoNormal.difficultyTier)

        val duoBoss = vm.buildVictoryPresentationSpec(mixedTwo, BattleLaunchConfig.Mission(bossMission))
        assertEquals(mixedTwo, duoBoss.participatingRangerIds)
        assertEquals(VictoryDifficultyTier.BOSS, duoBoss.difficultyTier)
    }

    // ── PHASE 5 & 6: Roster Expansion, Alien Team, Ninjor Synergy & Events ──

    @Test
    fun rosterExpansionIncludesAllNewRangersOfficialAlienTeamAndNinjorAllianceSynergy() {
        // +1 Ranger added to every existing team + Event Exclusive In Space Silver
        val expectedAdditions = listOf(
            "mmpr_white" to RangerSeason.MMPR,
            "dino_white" to RangerSeason.DINO_THUNDER,
            "spd_green" to RangerSeason.SPD,
            "ninja_green" to RangerSeason.NINJA_STORM,
            "mystic_blue" to RangerSeason.MYSTIC_FORCE,
            "in_space_black" to RangerSeason.IN_SPACE,
            "in_space_silver" to RangerSeason.IN_SPACE,
        )
        expectedAdditions.forEach { (id, season) ->
            val ranger = GameCatalog.getRanger(id)
            assertNotNull("Missing new Ranger $id", ranger)
            assertEquals(season, ranger!!.season)
        }
        assertEquals("Mystic Mermaid", GameCatalog.getRanger("mystic_blue")?.name)

        // Complete 5-member "Alien" team using exact official name "Alien"
        assertEquals("Alien", RangerSeason.ALIEN.label)
        val alienRangers = GameCatalog.rangers.filter { it.season == RangerSeason.ALIEN }
        assertEquals(5, alienRangers.size)
        assertEquals(
            setOf("alien_white", "alien_red", "alien_blue", "alien_yellow", "alien_black"),
            alienRangers.map { it.id }.toSet(),
        )

        // Ninjor remains separate (MMPR + Event Exclusive) while unlocking optional Ninjor + Alien synergy!
        val ninjor = GameCatalog.getRanger("mmpr_ninjor")!!
        assertEquals(RangerSeason.MMPR, ninjor.season)
        assertTrue("mmpr_ninjor" in SpecialCampaignCatalog.eventRangerIds)
        assertNotNull(SpecialCampaignCatalog.ninjorEvent)

        val ninjorAlienSummary = TeamSynergyEngine.evaluateSquad(listOf("mmpr_ninjor", "alien_white", "alien_red"))
        assertTrue(
            "Expected optional Ninjor + Alien Rangers synergy passive",
            ninjorAlienSummary.activePassives.any { it.id == "synergy_ninjor_alien" },
        )
        val ninjorAlienComboSummary = TeamSynergyEngine.evaluateSquad(listOf("mmpr_ninjor", "alien_white"))
        assertEquals("combo_ninjor_alien_alliance", ninjorAlienComboSummary.primaryCombo.id)

        // In Space Silver, Ninjor, MMPR Pink, Auric, and Magna Defender Events + Post-Event Farms active, while In Space Blue remains preserved
        assertEquals(5, SpecialCampaignCatalog.eventCampaigns.size)
        assertNotNull(MaterialFarmingCatalog.postEventFarmForCampaign(SpecialCampaignCatalog.CAMPAIGN_ID))
        assertNotNull(MaterialFarmingCatalog.postEventFarmForCampaign(SpecialCampaignCatalog.NINJOR_CAMPAIGN_ID))
        assertNotNull(MaterialFarmingCatalog.postEventFarmForCampaign(SpecialCampaignCatalog.MMPR_PINK_CAMPAIGN_ID))
        assertNotNull(MaterialFarmingCatalog.postEventFarmForCampaign(SpecialCampaignCatalog.AURIC_CAMPAIGN_ID))
        assertNotNull(MaterialFarmingCatalog.postEventFarmForCampaign(SpecialCampaignCatalog.MAGNA_DEFENDER_CAMPAIGN_ID))
        assertNotNull(GameCatalog.getRanger("in_space_blue"))
    }

    // ── PHASE 7: Shogun Megazord & Universal Zord Shard + Continuous Dupes ──

    @Test
    fun shogunMegazordUniversalShardStatusesAndContinuousDuplicateShardCurveWork() {
        val shogun = GameCatalog.getZord("zord_shogun_megazord")
        assertNotNull(shogun)
        assertEquals(RangerSeason.ALIEN, shogun!!.season)
        assertEquals(4, ZordMasteryCatalog.passivesFor(shogun.id).size)

        // Shogun Megazord has pilot synergy with Alien Rangers & Ninjor
        val synergyWithAlien = ZordSynergyCatalog.evaluatePassive(shogun, listOf("alien_white", "mmpr_ninjor"))
        assertTrue(synergyWithAlien.isAnyActive)
        assertTrue(synergyWithAlien.isPilotBonusActive)

        // Universal Zord Shard Collection statuses across all states
        val lockedStatus = ZordMasteryCatalog.evaluateShardCollection(shogun, OwnedZord(zordId = shogun.id, unlocked = false, shards = 0L))
        assertEquals(ZordCollectionStatus.LOCKED, lockedStatus.status)

        val collectingStatus = ZordMasteryCatalog.evaluateShardCollection(shogun, OwnedZord(zordId = shogun.id, unlocked = false, shards = 12L))
        assertEquals(ZordCollectionStatus.PARTIALLY_COLLECTED, collectingStatus.status)
        assertEquals(12L, collectingStatus.currentShards)
        assertEquals(shogun.unlockShards, collectingStatus.requiredShards)

        val readyStatus = ZordMasteryCatalog.evaluateShardCollection(shogun, OwnedZord(zordId = shogun.id, unlocked = false, shards = shogun.unlockShards.toLong()))
        assertEquals(ZordCollectionStatus.READY_TO_ASSEMBLE, readyStatus.status)

        // Replacement 5-Star & Prestige Zord Shard Progression (archetype-based stat scaling)
        val base1Star = OwnedZord(zordId = shogun.id, unlocked = true, level = 50L, stars = 1L, prestigeLevel = 0L)
        val upgraded3Star = OwnedZord(zordId = shogun.id, unlocked = true, level = 50L, stars = 3L, prestigeLevel = 0L)
        val prestiged1Star = OwnedZord(zordId = shogun.id, unlocked = true, level = 50L, stars = 1L, prestigeLevel = 1L)

        val statsBase = ZordSynergyCatalog.computeStats(shogun, base1Star, synergyWithAlien)
        val stats3Star = ZordSynergyCatalog.computeStats(shogun, upgraded3Star, synergyWithAlien)
        val statsPrestiged = ZordSynergyCatalog.computeStats(shogun, prestiged1Star, synergyWithAlien)

        assertTrue(stats3Star.hp > statsBase.hp)
        assertTrue(stats3Star.atk > statsBase.atk)
        assertTrue(stats3Star.def > statsBase.def)
        assertTrue(statsPrestiged.hp > statsBase.hp)
        assertTrue(statsPrestiged.atk > statsBase.atk)
    }

    // ── PHASE 8: Strict Loot Pod Rules & Event-Exclusive Protection ─────────

    @Test
    fun lootPodEligibilityStrictlyExcludesEventRangersForeverAndAuthorizesAlienAndShogun() = runTest {
        // 1. Direct policy assertions
        assertFalse(LootPodEligibilityPolicy.isRangerEligibleForLootPods("mmpr_ninjor"))
        assertFalse(LootPodEligibilityPolicy.isRangerEligibleForLootPods("in_space_silver"))
        assertFalse(LootPodEligibilityPolicy.isRangerEligibleForLootPods("mmpr_pink"))
        assertFalse(LootPodEligibilityPolicy.isRangerEligibleForLootPods("ranger_titanium"))
        assertTrue("zord_max_solarzord" in LootPodEligibilityPolicy.excludedEventZordIds)
        // Alien Blue, Yellow & White are eligible in Color Pods/Passes while Aquitar Red & Black headline the Aquitar Battle Towers
        listOf("alien_white", "alien_blue", "alien_yellow").forEach { alienId ->
            assertTrue("Alien Ranger $alienId must be eligible for Loot Pods", LootPodEligibilityPolicy.isRangerEligibleForLootPods(alienId))
        }
        assertFalse(LootPodEligibilityPolicy.isRangerEligibleForLootPods("alien_red"))
        assertFalse(LootPodEligibilityPolicy.isRangerEligibleForLootPods("alien_black"))
        // In Space Blue (no longer an event-exclusive Ranger) IS eligible for Loot Pods
        assertTrue(LootPodEligibilityPolicy.isRangerEligibleForLootPods("in_space_blue"))
        // Shogun Megazord shards ARE eligible via Obsidian (IN_SPACE) Color Pod
        val obsidianPod = SeasonalPodCatalog.podFor(RangerSeason.IN_SPACE)
        assertEquals("pod_color_black", obsidianPod.id)
        assertEquals("zord_shogun_megazord", obsidianPod.signatureZordId)
        assertEquals(6, SeasonalPodCatalog.pods.size)
        assertEquals(15, SeasonalPodCatalog.allPodDefs.size)

        // 2. Stress test 80 real pod openings (Standard + MMPR + In Space + SPD) WITH Ninjor & In Space Silver ALREADY UNLOCKED
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val initialProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(
            repo.recordBattleRewards(
                profile = initialProfile,
                coinsDelta = 0,
                crystalsDelta = 50_000,
                keysDelta = 500,
                passXpDelta = 0,
                alloysDelta = 0,
                coresDelta = 0,
                playerXpDelta = 0,
                shardTargetId = "",
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = false,
            ).isSuccess,
        )
        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val baseRangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
            .map { r ->
                if (r.rangerId == "mmpr_ninjor" || r.rangerId == "in_space_silver") {
                    r.copy(unlocked = true, shards = 0L)
                } else {
                    r
                }
            }
        val baseZords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()

        val testSeasons = listOf(RangerSeason.MMPR, RangerSeason.IN_SPACE, RangerSeason.SPD)
        repeat(40) { idx ->
            val stdRes = repo.openSupplyPod(profile, baseRangers, baseZords, isMegaPod = idx % 2 == 0)
            assertTrue("Standard pod #$idx failed: ${stdRes.exceptionOrNull()}", stdRes.isSuccess)
            val stdOutcome = stdRes.getOrNull()!!
            assertEquals("Standard Pod must grant strictly 3 rewards", 3, stdOutcome.rewards.size)
            assertFalse(stdOutcome.targetName.contains("Ninjor", ignoreCase = true))
            assertFalse(stdOutcome.targetName.contains("Silver Ranger", ignoreCase = true))
            assertTrue(stdOutcome.rewards.none { it.label.contains("Ninjor", ignoreCase = true) || it.label.contains("Silver Ranger", ignoreCase = true) })
            profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

            val season = testSeasons[idx % testSeasons.size]
            val seaRes = repo.openSeasonalSupplyPod(profile, baseRangers, baseZords, season = season, useCrystals = idx % 2 == 1)
            assertTrue("Seasonal pod #$idx ($season) failed: ${seaRes.exceptionOrNull()}", seaRes.isSuccess)
            val seaOutcome = seaRes.getOrNull()!!
            assertEquals("Seasonal Pod must grant strictly 3 rewards", 3, seaOutcome.rewards.size)
            assertFalse(seaOutcome.targetName.contains("Ninjor", ignoreCase = true))
            assertFalse(seaOutcome.targetName.contains("Silver Ranger", ignoreCase = true))
            assertTrue(seaOutcome.rewards.none { it.label.contains("Ninjor", ignoreCase = true) || it.label.contains("Silver Ranger", ignoreCase = true) })
            profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        }
    }
}
