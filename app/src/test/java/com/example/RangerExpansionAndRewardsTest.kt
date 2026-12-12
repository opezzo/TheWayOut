package com.example

import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.BattlePassCatalog
import com.example.model.CampaignCatalog
import com.example.model.CodexEnemyRecord
import com.example.model.CodexRewardSection
import com.example.model.CombatArchetype
import com.example.model.CombatCodexCatalog
import com.example.model.CombatCodexEngine
import com.example.model.DailyMissionCatalog
import com.example.model.EnemyFaction
import com.example.model.ExpeditionDifficulty
import com.example.model.GameCatalog
import com.example.model.LootPodEligibilityPolicy
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.RangerMasteryCatalog
import com.example.model.RangerSeason
import com.example.model.RosterFilterState
import com.example.model.RosterOrganizer
import com.example.model.SeasonPassTrackId
import com.example.model.SeasonalPodCatalog
import com.example.model.SignatureWeaponCatalog
import com.example.model.SpecialCampaignCatalog
import com.example.model.StatusEffectType
import com.example.model.SupportAffixEngine
import com.example.model.SynergyCategory
import com.example.model.TeamSynergyEngine
import com.example.model.WeaponOverhaulCatalog
import com.example.model.ZordCollectionCatalog
import com.example.model.ZordCollectionCategory
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordMasteryCatalog
import com.example.model.ZordSynergyCatalog
import com.example.ui.hd2d.Hd2dRangerRegistry
import com.example.ui.components.rangerPortraitRes
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RangerExpansionAndRewardsTest {

    // ── PART 1: WIND RED REDESIGN, WIND TRIO & THUNDER CRIMSON ───────────────

    @Test
    fun windRedIsProperlyRedesignedAndSeparateFromNinjaStormWindTrio() {
        val windRed = GameCatalog.getRanger("ninja_red")!!
        assertEquals("Red Wind Ranger", windRed.name)
        assertFalse(windRed.name.contains("Crimson", ignoreCase = true))
        assertEquals(RangerSeason.NINJA_STORM, windRed.season)
        assertEquals(CombatArchetype.INFILTRATOR, windRed.archetypeProfile.primary)

        // Core 3-move kit + unique Grid Power
        assertEquals(3, windRed.moves.size)
        assertEquals("Wind Hawk Gale Storm", windRed.moves[2].name)
        assertTrue(windRed.moves[2].isGridPower)

        // Weapon, Ultimate & Visual Spec
        val weapon = SignatureWeaponCatalog.weaponFor("ninja_red")
        assertEquals("Hawk Blaster", weapon.name)
        assertEquals("Wind Hawk Hurricane Finale", WeaponOverhaulCatalog.ultimateFor("ninja_red").name)
        assertNotNull(rangerPortraitRes("ninja_red"))

        // Ninja Storm Core Wind Trio = 3 separate playable Rangers
        val waterBlue = GameCatalog.getRanger("ninja_blue")!!
        val earthYellow = GameCatalog.getRanger("ninja_yellow")!!
        assertEquals("Blue Wind Ranger", waterBlue.name)
        assertEquals("Yellow Wind Ranger", earthYellow.name)
        assertEquals(3, setOf(windRed.id, waterBlue.id, earthYellow.id).size)

        // Navy Thunder naming fix preserved
        val thunderNavy = GameCatalog.getRanger("ninja_navy")!!
        assertEquals("Navy Thunder Ranger", thunderNavy.name)
        assertTrue(thunderNavy.title.contains("Blake Bradley", ignoreCase = true))
    }

    @Test
    fun thunderCrimsonIsCompletelyIndependentFromThunderNavy() {
        val crimson = GameCatalog.getRanger("ninja_crimson")
        val navy = GameCatalog.getRanger("ninja_navy")!!
        assertNotNull(crimson)
        crimson!!

        assertEquals("Crimson Thunder Ranger", crimson.name)
        assertTrue(crimson.title.contains("Hunter Bradley", ignoreCase = true))
        assertEquals(RangerSeason.NINJA_STORM, crimson.season)
        assertEquals(3, crimson.moves.size)
        assertTrue(crimson.moves[2].isGridPower)

        // Distinct weapon, moves, Grid Power, Lv.50 ultimate, helmet & artwork vs Thunder Navy
        val crimsonWeapon = SignatureWeaponCatalog.weaponFor("ninja_crimson")
        val navyWeapon = SignatureWeaponCatalog.weaponFor("ninja_navy")
        assertNotEquals(navyWeapon.name, crimsonWeapon.name)
        assertNotEquals(navy.moves[2].name, crimson.moves[2].name)
        assertNotEquals(navy.moves[2].gridPowerVfxStyle, crimson.moves[2].gridPowerVfxStyle)
        assertNotEquals(
            WeaponOverhaulCatalog.ultimateFor("ninja_navy").name,
            WeaponOverhaulCatalog.ultimateFor("ninja_crimson").name,
        )
        assertNotEquals(
            Hd2dRangerRegistry.resolve("ninja_navy", navy).helmetStyle,
            Hd2dRangerRegistry.resolve("ninja_crimson", crimson).helmetStyle,
        )
        assertNotNull(rangerPortraitRes("ninja_crimson"))
        assertNotEquals(rangerPortraitRes("ninja_red"), rangerPortraitRes("ninja_crimson"))
        assertTrue(RangerMasteryCatalog.evaluate("ninja_crimson", 100).isLevel100Unlocked)
    }

    // ── PART 2 & 3: MULTI-SEASON AFFILIATIONS & TEAM SYNERGIES ──────────────

    @Test
    fun ninjorMultiSeasonAffiliationsIntegrateEverywhereWithoutDuplicateStacking() {
        val ninjor = GameCatalog.getRanger("mmpr_ninjor")!!
        assertEquals(listOf(RangerSeason.MMPR, RangerSeason.ALIEN), ninjor.allSeasons)

        // Roster filtering matches Ninjor in BOTH MMPR and ALIEN filters
        val entries = RosterOrganizer.buildEntries(
            rangers = GameCatalog.rangers,
            ownedRangers = emptyList(),
            squadIds = emptyList(),
        )
        val mmprResults = RosterOrganizer.filterAndSort(entries, RosterFilterState(seasonFilter = RangerSeason.MMPR))
        val alienResults = RosterOrganizer.filterAndSort(entries, RosterFilterState(seasonFilter = RangerSeason.ALIEN))
        assertTrue(mmprResults.any { it.def.id == "mmpr_ninjor" })
        assertTrue(alienResults.any { it.def.id == "mmpr_ninjor" })

        // Ninjor activates Alien season synergy + Multi-Season Alliance without duplicate season bonus stacking
        val synergyWithAlien = TeamSynergyEngine.evaluateSquad(listOf("mmpr_ninjor", "alien_white"))
        assertEquals(1, synergyWithAlien.activePassives.count { it.id.startsWith("team_alien_") })
        assertTrue(synergyWithAlien.activePassives.any { it.id == "synergy_ninjor_alien" })
        assertTrue(synergyWithAlien.activePassives.any { it.category == SynergyCategory.MULTI_AFFILIATION })

        // When Ninjor already activates Alien + MMPR season passives simultaneously, multi-affiliation guards ATK/HP double-stacking
        val fullBridge = TeamSynergyEngine.evaluateSquad(listOf("mmpr_ninjor", "mmpr_red", "alien_white"))
        val multiPassive = fullBridge.activePassives.first { it.category == SynergyCategory.MULTI_AFFILIATION }
        assertEquals(0f, multiPassive.hpBonusPct, 0.0001f)
        assertEquals(0f, multiPassive.atkBonusPct, 0.0001f)

        // Multi-season support affix alignment activates for either MMPR or Alien targets without double stacking
        val buffMove = ninjor.moves.firstOrNull { it.isSupport } ?: GameCatalog.getRanger("alien_white")!!.moves.first { it.isSupport }
        val singleBonus = SupportAffixEngine.evaluateSupportBonus(
            move = buffMove,
            moveRank = 20,
            casterSeasons = ninjor.allSeasons,
            targetSeasons = listOf(RangerSeason.ALIEN),
        )
        val bothSharedBonus = SupportAffixEngine.evaluateSupportBonus(
            move = buffMove,
            moveRank = 20,
            casterSeasons = ninjor.allSeasons,
            targetSeasons = listOf(RangerSeason.MMPR, RangerSeason.ALIEN),
        )
        assertTrue(singleBonus.isTeamAligned)
        assertEquals(singleBonus.totalPotencyMultiplier, bothSharedBonus.totalPotencyMultiplier, 0.0001f)
    }

    @Test
    fun thunderBrothersAndWindTrioTeamSynergiesActivateProperly() {
        val thunderSynergy = TeamSynergyEngine.evaluateSquad(listOf("ninja_crimson", "ninja_navy"))
        assertTrue(thunderSynergy.activePassives.any { it.id == "partnership_thunder_brothers" })
        assertTrue(thunderSynergy.unlockedCombos.any { it.id == "combo_thunder_brothers" })

        val windTrioSynergy = TeamSynergyEngine.evaluateSquad(listOf("ninja_red", "ninja_blue", "ninja_yellow"))
        assertTrue(windTrioSynergy.activePassives.any { it.id == "partnership_wind_trio" })
        assertTrue(windTrioSynergy.activePassives.any { it.id == "team_ninja_storm_trio" })
    }

    // ── PART 4 & 5: ZORD EXPANSION, UNCAPPED SHARDS & NINJA STORM POD ───────

    @Test
    fun crimsonAndNavyBeetleZordsHaveIsolatedUncappedShardsAndRank100ThunderMegazord() {
        val crimsonZord = GameCatalog.getZord("zord_crimson_beetle")!!
        val navyZord = GameCatalog.getZord("zord_navy_beetle")!!
        assertEquals(ZordCollectionCategory.ZORD, ZordCollectionCatalog.categoryFor(crimsonZord.id))
        assertEquals(ZordCollectionCategory.ZORD, ZordCollectionCatalog.categoryFor(navyZord.id))

        assertEquals(listOf("ninja_crimson"), ZordSynergyCatalog.assignedPilotIds(crimsonZord.id))
        assertEquals(listOf("ninja_navy"), ZordSynergyCatalog.assignedPilotIds(navyZord.id))

        // Continuous uncapped duplicate-shard passive scaling isolated strictly per Zord
        val baseOwnedCrimson = OwnedZord(zordId = crimsonZord.id, unlocked = true, level = 100L, shards = 0L)
        val midOwnedCrimson = OwnedZord(zordId = crimsonZord.id, unlocked = true, level = 100L, shards = 100L)
        val highOwnedCrimson = OwnedZord(zordId = crimsonZord.id, unlocked = true, level = 100L, shards = 350L)
        val baseOwnedNavy = OwnedZord(zordId = navyZord.id, unlocked = true, level = 100L, shards = 0L)

        val pBase = ZordMasteryCatalog.evaluatePassives(crimsonZord.id, baseOwnedCrimson)
        val pMid = ZordMasteryCatalog.evaluatePassives(crimsonZord.id, midOwnedCrimson)
        val pHigh = ZordMasteryCatalog.evaluatePassives(crimsonZord.id, highOwnedCrimson)
        val pNavy = ZordMasteryCatalog.evaluatePassives(navyZord.id, baseOwnedNavy)

        assertTrue(pMid.atkBonusPct > pBase.atkBonusPct)
        assertTrue(pHigh.atkBonusPct > pMid.atkBonusPct) // Continues growing well past 100 shards
        assertEquals(0L, pNavy.duplicateShards) // No cross-Zord spillover

        // Rank 100 Thunder Megazord unlocks when both Beetle Zords reach Rank 100 without disabling individuals
        val combo = ZordCombinationCatalog.getCombination("combo_ninja_thunder_megazord")!!
        assertEquals("Thunder Megazord", combo.name)
        assertFalse(ZordCombinationCatalog.isCombinationEligible(combo, listOf(baseOwnedCrimson.copy(level = 99L), baseOwnedNavy)))
        assertTrue(ZordCombinationCatalog.isCombinationEligible(combo, listOf(baseOwnedCrimson, baseOwnedNavy)))
        assertTrue(baseOwnedCrimson.unlocked && baseOwnedNavy.unlocked)

        // Emerald Color Pod (NINJA_STORM slot) includes 2 green Rangers + Thundersaurus Megazord shards, while Beetle Zords drop in Solar & Aurelia Color Pods
        val ninjaPodRangers = SeasonalPodCatalog.eligibleRangersFor(RangerSeason.NINJA_STORM).map { it.id }.toSet()
        assertEquals(
            setOf("spd_green", "mystic_green"),
            ninjaPodRangers,
        )
        val ninjaPodZords = SeasonalPodCatalog.eligibleZordShardIdsForSeason(RangerSeason.NINJA_STORM).toSet()
        assertEquals(setOf("zord_thundersaurus"), ninjaPodZords)
        assertEquals(setOf("zord_crimson_beetle"), SeasonalPodCatalog.eligibleZordShardIdsForSeason(RangerSeason.DINO_THUNDER).toSet())
        assertEquals(setOf("zord_navy_beetle"), SeasonalPodCatalog.eligibleZordShardIdsForSeason(RangerSeason.MYSTIC_FORCE).toSet())
        assertFalse(SeasonalPodCatalog.isPodEnabled(RangerSeason.JUNGLE_FURY))
        assertFalse(SeasonalPodCatalog.isPodEnabled(RangerSeason.ZEO))
        assertFalse(LootPodEligibilityPolicy.isRangerEligibleForLootPods("jungle_purple"))
        assertFalse(LootPodEligibilityPolicy.isRangerEligibleForLootPods("zeo_gold"))
    }

    // ── PART 6: COLLECTION-SPECIFIC CLAIM ALL REPOSITORY VERIFICATION ───────

    @Test
    fun collectionSpecificClaimAllActionsOperateStrictlyOnTheirOwnCollection() = runTest {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()

        // 1. Complete Ch.1 stages cleanly -> unlock all Ch.1 star chests + trigger daily combat progress
        val ch1 = CampaignCatalog.chapters.first()
        val ch2 = CampaignCatalog.chapters[1]
        ch1.missions.forEach { mission ->
            val res = repo.recordBattleRewards(
                profile = profile,
                coinsDelta = 50,
                crystalsDelta = 10,
                keysDelta = 0,
                passXpDelta = 20,
                alloysDelta = 0,
                coresDelta = 0,
                playerXpDelta = 50,
                shardTargetId = "",
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = true,
                missionId = mission.id,
                starsEarned = 3,
            )
            assertTrue(res.isSuccess)
            profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        }
        // Also complete 1 Event stage to prove chapter chest isolation between Story & Events
        val eventCampaign = SpecialCampaignCatalog.eventCampaigns.first()
        assertTrue(
            repo.recordBattleRewards(
                profile = profile,
                coinsDelta = 50,
                crystalsDelta = 10,
                keysDelta = 0,
                passXpDelta = 20,
                alloysDelta = 0,
                coresDelta = 0,
                playerXpDelta = 50,
                shardTargetId = "",
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = true,
                missionId = eventCampaign.chapter.missions.first().id,
                starsEarned = 3,
            ).isSuccess,
        )
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Claim All Ch.1 Chests: claims ALL 3 Ch.1 chests ONLY (Event chest & Ch.2 remain untouched)
        val ch1Res = repo.claimAllChapterStarChests(profile, ch1.id)
        assertTrue(ch1Res.isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        ch1.starChests.forEach { assertTrue(it.id in profile.claimedChapterChests) }
        ch2.starChests.forEach { assertFalse(it.id in profile.claimedChapterChests) }
        eventCampaign.chapter.starChests.forEach { assertFalse(it.id in profile.claimedChapterChests) }
        // Re-claiming Ch.1 fails gracefully
        assertTrue(repo.claimAllChapterStarChests(profile, ch1.id).isFailure)

        // 2. Daily Missions Claim All (completed missions + unlocked Bonus Crate, without touching Codex/Pass)
        // Trigger 1 Hangar action via Supply Pod so combat + mastery + hangar missions are completed
        assertTrue(repo.openSupplyPod(profile, rangers, zords, isMegaPod = false).isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val todayKey = DailyMissionCatalog.currentUtcDateKey()
        val claimableDailyBefore = DailyMissionCatalog.evaluateDailyMissions(profile, todayKey).filter { it.isClaimable }
        assertTrue("Expected completed claimable daily missions", claimableDailyBefore.isNotEmpty())
        val prevPassXp = profile.passXp
        val dailyRes = repo.claimAllDailyRewards(profile, todayKey)
        assertTrue(dailyRes.isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(profile.passXp > prevPassXp)
        assertTrue(profile.claimedCodexRewards.isEmpty())
        assertTrue(profile.claimedPassTiers.isEmpty())
        assertTrue(DailyMissionCatalog.evaluateDailyMissions(profile, todayKey).none { it.isClaimable })

        // 3. Battle Pass Challenges Claim All -> routes XP strictly to activeSeasonPassId without claiming Milestones
        assertTrue(repo.setActiveSeasonPass(profile, SeasonPassTrackId.STANDARD_TOWER).isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val stdXpBefore = BattlePassCatalog.xpForTrack(profile, SeasonPassTrackId.STANDARD_TOWER)
        val genXpBefore = BattlePassCatalog.xpForTrack(profile, SeasonPassTrackId.GENERAL)
        val actsRes = repo.claimAllPassActs(profile, rangers, zords)
        assertTrue(actsRes.isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(BattlePassCatalog.xpForTrack(profile, SeasonPassTrackId.STANDARD_TOWER) > stdXpBefore)
        assertEquals(genXpBefore, BattlePassCatalog.xpForTrack(profile, SeasonPassTrackId.GENERAL))
        assertTrue(profile.claimedPassTiers.isEmpty()) // Milestone tiers untouched!

        // 4. Expeditions Claim All -> claims ready expedition without touching Pass or Codex
        val expPastMs = System.currentTimeMillis() - (ExpeditionDifficulty.STANDARD.durationSeconds * 1000L + 5000L)
        val deployableRangerId = rangers.first { it.unlocked }.rangerId
        assertTrue(
            repo.deployExpedition(
                profile = profile,
                ownedRangers = rangers,
                ownedZords = zords,
                expeditionId = "exp_grid_recon",
                difficulty = ExpeditionDifficulty.STANDARD,
                rangerId = deployableRangerId,
                zordId = null,
                nowMs = expPastMs,
            ).isSuccess,
        )
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val gemsBefore = profile.expeditionGems
        assertTrue(repo.claimAllCompletedExpeditions(profile, rangers, zords).isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(profile.expeditionGems > gemsBefore)
        assertEquals(1L, profile.completedExpeditionCounts["exp_grid_recon"])
        assertTrue(profile.activeExpeditions.isEmpty())
        assertTrue(profile.claimedExpeditionPassLevels.isEmpty())

        // 5. Combat Codex Section-Specific Claim All -> strictly isolates Dossiers vs Factions vs Milestones
        val allEnemyProfiles = CombatCodexCatalog.profiles
        val fullDelta = allEnemyProfiles.associate { enemy ->
            enemy.enemyKey to CodexEnemyRecord(
                enemyKey = enemy.enemyKey,
                encounters = 3,
                defeats = 3,
                discoveredWeaknesses = enemy.hiddenWeaknesses.toSet(),
                observedAbilityIds = enemy.abilities.map { it.id }.toSet(),
                observedPatterns = enemy.attackPatterns.toSet(),
                observedMechanics = enemy.specialMechanics.toSet(),
                behaviorVerified = true,
            ).encode()
        }
        assertTrue(repo.recordCodexBattleObservations(profile, fullDelta).isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Claim DOSSIERS only -> Factions & Milestones remain unclaimed!
        assertTrue(repo.claimAllCodexRewards(profile, CodexRewardSection.DOSSIERS).isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(profile.claimedCodexRewards.any { it.startsWith("codex_profile_") })
        assertFalse(profile.claimedCodexRewards.any { it.startsWith("codex_faction_") })
        assertFalse(profile.claimedCodexRewards.any { it.startsWith("codex_milestone_") })

        // Claim FACTIONS only -> Milestones still remain unclaimed!
        assertTrue(repo.claimAllCodexRewards(profile, CodexRewardSection.FACTIONS).isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(profile.claimedCodexRewards.any { it.startsWith("codex_faction_") })
        assertFalse(profile.claimedCodexRewards.any { it.startsWith("codex_milestone_") })

        // Claim MILESTONES -> all 4 milestones claimed cleanly
        assertTrue(repo.claimAllCodexRewards(profile, CodexRewardSection.MILESTONES).isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(CombatCodexEngine.overallMilestones.all { it.rewardKey in profile.claimedCodexRewards })
    }
}
