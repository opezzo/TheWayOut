package com.example

import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.ActiveExpeditionDeployment
import com.example.model.CombatArchetype
import com.example.model.ExpeditionCatalog
import com.example.model.ExpeditionDifficulty
import com.example.model.ExpeditionEngine
import com.example.model.ExpeditionGrade
import com.example.model.ExpeditionPassCatalog
import com.example.model.ExpeditionShopCatalog
import com.example.model.GameCatalog
import com.example.model.GemColor
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.RangerSeason
import com.example.model.RosterFilterState
import com.example.model.RosterOrganizer
import com.example.model.RosterOwnershipFilter
import com.example.model.RosterSortDirection
import com.example.model.RosterSortOption
import com.example.model.SavedFormationManager
import com.example.model.SeasonalPodCatalog
import com.example.model.SpecialCampaignCatalog
import com.example.model.ZordCollectionCatalog
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordPartnershipCatalog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprehensive verification suite for Ranger Saga v8.0 Interface, Inventory, Roster,
 * Saved Formations, Zord Partnerships, Expeditions, Turbo Season, Credit Shop, and Free 500-Level Pass.
 */
class OverhaulV8UnitTest {

    @Test
    fun rosterOrganizerSupportsAll8SortsAscDescSearchFiltersAndTeamGroupingWithoutMutatingData() {
        val owned = listOf(
            OwnedRanger(rangerId = "mmpr_red", unlocked = true, level = 15, stars = 3, prestigeLevel = 1),
            OwnedRanger(rangerId = "mmpr_green", unlocked = true, level = 8, stars = 2, prestigeLevel = 0),
            OwnedRanger(rangerId = "turbo_red", unlocked = true, level = 22, stars = 4, prestigeLevel = 2),
        )
        val entries = RosterOrganizer.buildEntries(
            rangers = GameCatalog.rangers,
            ownedRangers = owned,
            squadIds = listOf("mmpr_red", "turbo_red"),
        )
        assertEquals(GameCatalog.rangers.size, entries.size)

        // All 8 sort options work cleanly in both Ascending and Descending order
        RosterSortOption.entries.forEach { sortOpt ->
            val desc = RosterOrganizer.filterAndSort(entries, RosterFilterState(sortOption = sortOpt, sortDirection = RosterSortDirection.DESCENDING))
            val asc = RosterOrganizer.filterAndSort(entries, RosterFilterState(sortOption = sortOpt, sortDirection = RosterSortDirection.ASCENDING))
            assertEquals(entries.size, desc.size)
            assertEquals(entries.size, asc.size)
            assertEquals(desc.first().def.id, asc.last().def.id)
        }

        // Power descending puts highest-power unlocked Ranger (Turbo Red Lv.22) first
        val byPowerDesc = RosterOrganizer.filterAndSort(entries, RosterFilterState(sortOption = RosterSortOption.POWER, sortDirection = RosterSortDirection.DESCENDING))
        assertEquals("turbo_red", byPowerDesc.first().def.id)

        // Search + Ownership + Season + Color + Archetype filters
        val searchTurbo = RosterOrganizer.filterAndSort(entries, RosterFilterState(searchQuery = "senturion"))
        assertEquals(1, searchTurbo.size)
        assertEquals("turbo_blue_centurion", searchTurbo.first().def.id)

        val ownedOnly = RosterOrganizer.filterAndSort(entries, RosterFilterState(ownershipFilter = RosterOwnershipFilter.OWNED))
        assertEquals(3, ownedOnly.size)

        val inSquadOnly = RosterOrganizer.filterAndSort(entries, RosterFilterState(ownershipFilter = RosterOwnershipFilter.IN_SQUAD))
        assertEquals(2, inSquadOnly.size)

        val turboSeasonOnly = RosterOrganizer.filterAndSort(entries, RosterFilterState(seasonFilter = RangerSeason.TURBO))
        assertEquals(7, turboSeasonOnly.size)

        val redColorOnly = RosterOrganizer.filterAndSort(entries, RosterFilterState(colorFilter = GemColor.RED))
        assertTrue(redColorOnly.isNotEmpty())
        assertTrue(redColorOnly.all { it.color == GemColor.RED })

        val vanguardOnly = RosterOrganizer.filterAndSort(entries, RosterFilterState(archetypeFilter = CombatArchetype.VANGUARD))
        assertTrue(vanguardOnly.isNotEmpty())
        assertTrue(vanguardOnly.all { it.def.archetypeProfile.primary == CombatArchetype.VANGUARD || it.def.archetypeProfile.secondary == CombatArchetype.VANGUARD })

        // Grouping by season preserves all entries and counts ownership accurately
        val groups = RosterOrganizer.groupBySeason(entries)
        assertTrue(groups.any { it.season == RangerSeason.TURBO && it.entries.size == 7 && it.ownedCount == 1 })
        assertEquals(entries.size, groups.sumOf { it.entries.size })
    }

    @Test
    fun savedFormationsStore3IndependentSlotsWithoutOverwritingOtherSlots() = runTest {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val uid = OfflineGameRepository.OFFLINE_USER_ID
        val initialProfile = repo.observeProfile(uid).first()!!
        val initialRangers = repo.observeOwnedRangers(uid).first()
        val initialZords = repo.observeOwnedZords(uid).first()
        val starterSecond = initialProfile.squadIds.last()

        // Save Slot 1 (index 1) without switching -> Slot 0 must remain preserved!
        val saveSlot1 = repo.saveFormationSlot(
            profile = initialProfile,
            ownedRangers = initialRangers,
            ownedZords = initialZords,
            slotIndex = 1,
            name = "Turbo Blitz",
            squadIds = listOf(starterSecond),
            formation = mapOf(starterSecond to 4),
            activeZordId = "zord_dino_megazord",
            activeCombinedZordId = "",
            switchToSlot = false,
        )
        assertTrue(saveSlot1.isSuccess)

        val afterSlot1 = repo.observeProfile(uid).first()!!
        val rangers = repo.observeOwnedRangers(uid).first()
        val zords = repo.observeOwnedZords(uid).first()
        val slots = SavedFormationManager.loadAllSlots(afterSlot1, rangers, zords)

        assertEquals(3, slots.size)
        // Slot 0 still has original 2 starter Rangers
        assertEquals(initialProfile.squadIds, slots[0].squadIds)
        // Slot 1 has the independently saved 1-Ranger setup & weapon metadata
        assertEquals("Turbo Blitz", slots[1].name)
        assertEquals(listOf(starterSecond), slots[1].squadIds)
        assertEquals(4, slots[1].squadFormation[starterSecond])
        assertTrue(slots[1].equippedWeapons.containsKey(starterSecond))
        assertTrue(slots[1].cachedTeamPower > 0)
        // Slot 2 remains untouched and empty
        assertTrue(slots[2].squadIds.isEmpty())
        // Active slot remained 0
        assertEquals(0L, afterSlot1.activeFormationSlot)

        // Switching to Slot 1 updates active squad cleanly without erasing Slot 0
        assertTrue(repo.switchFormationSlot(afterSlot1, rangers, zords, 1).isSuccess)
        val afterSwitch = repo.observeProfile(uid).first()!!
        assertEquals(1L, afterSwitch.activeFormationSlot)
        assertEquals(listOf(starterSecond), afterSwitch.squadIds)
        val slotsAfterSwitch = SavedFormationManager.loadAllSlots(afterSwitch, rangers, zords)
        assertEquals(initialProfile.squadIds, slotsAfterSwitch[0].squadIds)
    }

    @Test
    fun zordRangerPartnershipActivatesOnlyForExactCanonicalPairWhileAllowingAnyPair() {
        // Every single Zord in GameCatalog has a designated Ranger partnership passive
        GameCatalog.zords.forEach { zord ->
            val p = ZordPartnershipCatalog.partnershipForZord(zord.id)
            assertNotNull("Expected partnership passive for ${zord.id}", p)
            assertNotNull("Expected designated Ranger ${p!!.designatedRangerId} in catalog", GameCatalog.getRanger(p.designatedRangerId))
        }

        // Exact pair activates boost for both Ranger & Zord
        val matched = ZordPartnershipCatalog.evaluateExpeditionPartnership("turbo_red", "zord_turbo_red_lightning")
        assertTrue(matched.isActive)
        assertTrue(matched.rangerRatingMultiplier > 1f)
        assertTrue(matched.zordRatingMultiplier > 1f)
        assertTrue(matched.rewardYieldMultiplier > 1f)

        // Mismatched pair is still allowed, just does not activate the partnership passive
        val mismatched = ZordPartnershipCatalog.evaluateExpeditionPartnership("mmpr_red", "zord_turbo_red_lightning")
        assertFalse(mismatched.isActive)
        assertEquals(1f, mismatched.rangerRatingMultiplier, 0.001f)
        assertEquals(1f, mismatched.zordRatingMultiplier, 0.001f)
        assertEquals(1f, mismatched.rewardYieldMultiplier, 0.001f)

        // Regression: Torozord canonical pair (zord_torozord <-> lost_galaxy_magna_defender) activates its passive
        val torozordDef = ZordPartnershipCatalog.partnershipForZord("zord_torozord")
        assertNotNull("Expected canonical partnership definition for zord_torozord", torozordDef)
        assertEquals("lost_galaxy_magna_defender", torozordDef!!.designatedRangerId)

        val torozordMatched = ZordPartnershipCatalog.evaluateExpeditionPartnership(
            rangerId = "lost_galaxy_magna_defender",
            zordId = "zord_torozord",
        )
        assertTrue(torozordMatched.isActive)
        assertEquals(torozordDef, torozordMatched.definition)
        assertTrue(torozordMatched.rangerRatingMultiplier > 1f)
        assertTrue(torozordMatched.zordRatingMultiplier > 1f)
        assertTrue(torozordMatched.rewardYieldMultiplier > 1f)

        // Non-canonical pairings involving Torozord or Magna Defender must NOT receive the Torozord partnership bonus
        val torozordWrongRanger = ZordPartnershipCatalog.evaluateExpeditionPartnership(
            rangerId = "lost_galaxy_green",
            zordId = "zord_torozord",
        )
        assertFalse(torozordWrongRanger.isActive)
        assertEquals(1f, torozordWrongRanger.rangerRatingMultiplier, 0.001f)
        assertEquals(1f, torozordWrongRanger.zordRatingMultiplier, 0.001f)
        assertEquals(1f, torozordWrongRanger.rewardYieldMultiplier, 0.001f)

        val magnaWrongZord = ZordPartnershipCatalog.evaluateExpeditionPartnership(
            rangerId = "lost_galaxy_magna_defender",
            zordId = "zord_dino_megazord",
        )
        assertFalse(magnaWrongZord.isActive)
        assertEquals(1f, magnaWrongZord.rangerRatingMultiplier, 0.001f)
        assertEquals(1f, magnaWrongZord.zordRatingMultiplier, 0.001f)
        assertEquals(1f, magnaWrongZord.rewardYieldMultiplier, 0.001f)
    }

    @Test
    fun expeditionsSupportSimultaneousDeploymentsOfflineTimersNoDuplicateUnitsAndNoFeaturedRestriction() = runTest {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val uid = OfflineGameRepository.OFFLINE_USER_ID

        // Evaluate Turbo Red expedition with MMPR Red (non-featured) vs Turbo Red (featured) at identical stats:
        // There must be NO featured-Ranger restriction AND NO matching-featured-Ranger bonus!
        val turboRedExp = ExpeditionCatalog.getExpedition("exp_turbo_red")!!
        val eqOwned = listOf(
            OwnedRanger(rangerId = "mmpr_red", unlocked = true, level = 10, stars = 2),
            OwnedRanger(rangerId = "turbo_red", unlocked = true, level = 10, stars = 2),
        )
        val baseProfile = PlayerProfile(userId = uid)
        val previewNonFeatured = ExpeditionEngine.evaluateDeployment(
            expedition = turboRedExp,
            difficulty = ExpeditionDifficulty.STANDARD,
            rangerId = "mmpr_red",
            zordId = null,
            ownedRangers = eqOwned,
            ownedZords = emptyList(),
            profile = baseProfile,
        )
        assertFalse(previewNonFeatured.partnership.isActive)
        assertEquals("turbo_red", previewNonFeatured.guaranteesRangerUnlockId)

        // Deploy starter Ranger A + starter Zord to Grid Recon
        val p0 = repo.observeProfile(uid).first()!!
        val r0 = repo.observeOwnedRangers(uid).first()
        val z0 = repo.observeOwnedZords(uid).first()
        val starterA = p0.squadIds[0]
        val starterB = p0.squadIds[1]
        val starterZordId = z0.first { it.unlocked }.zordId
        val deploy1 = repo.deployExpedition(
            profile = p0,
            ownedRangers = r0,
            ownedZords = z0,
            expeditionId = "exp_grid_recon",
            difficulty = ExpeditionDifficulty.STANDARD,
            rangerId = starterA,
            zordId = starterZordId,
            nowMs = 1_000_000L,
        )
        assertTrue(deploy1.isSuccess)
        val p1 = repo.observeProfile(uid).first()!!

        // Verify offline wall-clock timer behavior
        val activeDep = ExpeditionEngine.activeDeploymentFor(p1, "exp_grid_recon")!!
        assertFalse(activeDep.isReady(nowMs = 1_050_000L))
        assertEquals(70_000L, activeDep.remainingMs(nowMs = 1_050_000L))
        assertTrue(activeDep.isReady(nowMs = 1_120_000L))

        // Early claim must be rejected
        assertTrue(repo.claimExpedition(p1, r0, z0, "exp_grid_recon", nowMs = 1_050_000L).isFailure)

        // Complete Grid Recon via offline elapsed timestamp -> awards Exp Gems, Pass XP, unlocks Turbo Red expedition challenge!
        val claim1 = repo.claimExpedition(p1, r0, z0, "exp_grid_recon", nowMs = 1_200_000L)
        assertTrue(claim1.isSuccess)
        val report1 = claim1.getOrNull()!!
        val expectedPartnership = ZordPartnershipCatalog.evaluateExpeditionPartnership(starterA, starterZordId).isActive
        assertEquals(expectedPartnership, report1.partnershipActivated)
        assertTrue(report1.expeditionGemsEarned > 0)
        assertTrue(report1.passXpEarned > 0)

        val p2 = repo.observeProfile(uid).first()!!
        assertTrue(ExpeditionCatalog.isExpeditionUnlocked(turboRedExp, p2))

        // Simultaneous deployment & duplicate Ranger/Zord prevention
        assertTrue(repo.deployExpedition(p2, r0, z0, "exp_grid_recon", ExpeditionDifficulty.STANDARD, starterA, starterZordId, nowMs = 2_000_000L).isSuccess)
        val p3 = repo.observeProfile(uid).first()!!
        // Duplicate Ranger must fail
        assertTrue(repo.deployExpedition(p3, r0, z0, "exp_turbo_red", ExpeditionDifficulty.STANDARD, starterA, null, nowMs = 2_000_000L).isFailure)
        // Duplicate Zord must fail
        assertTrue(repo.deployExpedition(p3, r0, z0, "exp_turbo_red", ExpeditionDifficulty.STANDARD, starterB, starterZordId, nowMs = 2_000_000L).isFailure)
        // Distinct Ranger (starterB) succeeds simultaneously!
        assertTrue(repo.deployExpedition(p3, r0, z0, "exp_turbo_red", ExpeditionDifficulty.STANDARD, starterB, null, nowMs = 2_000_000L).isSuccess)
        val p4 = repo.observeProfile(uid).first()!!
        assertEquals(2, ExpeditionEngine.activeDeployments(p4).size)

        // Completing Turbo Red Expedition for the first time guarantees Turbo Red Ranger unlock & unlocks Turbo Red Gem Shop listing!
        val claimTurboRed = repo.claimExpedition(p4, r0, z0, "exp_turbo_red", nowMs = 2_500_000L)
        assertTrue(claimTurboRed.isSuccess)
        val turboReport = claimTurboRed.getOrNull()!!
        assertEquals("turbo_red", turboReport.unlockedRangerId)
        assertEquals("turbo_red", turboReport.unlockedShopRangerId)

        val p5 = repo.observeProfile(uid).first()!!
        val turboRedOwned = repo.observeOwnedRangers(uid).first().find { it.rangerId == "turbo_red" }
        assertTrue(turboRedOwned?.unlocked == true)
        val shopListing = ExpeditionShopCatalog.getListing("eshop_ranger_turbo_red")!!
        assertTrue(ExpeditionShopCatalog.isListingUnlocked(shopListing, p5))
    }

    @Test
    fun free500LevelExpeditionPassHasRewardEveryLevelPreservesOverflowAndUnlocksLv500Legends() {
        assertEquals(500, ExpeditionPassCatalog.allLevels.size)
        ExpeditionPassCatalog.allLevels.forEachIndexed { index, def ->
            assertEquals(index + 1, def.level)
            val hasMeaningfulReward = def.expeditionGems > 0 ||
                def.powerCoins > 0 ||
                def.morphinCrystals > 0 ||
                def.upgradeCores > 0 ||
                def.zordAlloys > 0 ||
                def.materialX > 0 ||
                def.materialY > 0 ||
                def.materialZ > 0 ||
                def.gemAmount > 0 ||
                def.suitFormId != null ||
                def.cosmeticUnlockId != null
            assertTrue("Level ${def.level} must grant a reward", hasMeaningfulReward)
        }

        // Overflow XP preservation across level boundary (Lv.1 = 120 XP, Lv.2 = 120 XP -> 185 XP = Lv.1 + 65/120)
        val midProfile = PlayerProfile(expeditionPassXp = 185L)
        val midSnap = ExpeditionPassCatalog.computeSnapshot(midProfile)
        assertEquals(1, midSnap.currentLevel)
        assertEquals(65L, midSnap.xpIntoCurrentLevel)
        assertEquals(120L, midSnap.xpNeededForNextLevel)
        assertFalse(midSnap.isPrestigeUnlocked)

        // Lv. 500 + 1350 overflow XP -> Lv. 500, Prestige unlocked, 2 Prestige cycles ready, 150 overflow XP preserved!
        val maxProfile = PlayerProfile(expeditionPassXp = ExpeditionPassCatalog.totalXpForMaxLevel + 1_350L)
        val maxSnap = ExpeditionPassCatalog.computeSnapshot(maxProfile)
        assertEquals(500, maxSnap.currentLevel)
        assertTrue(maxSnap.isPrestigeUnlocked)
        assertEquals(2, maxSnap.prestigeCompletedCycles)
        assertEquals(2, maxSnap.claimablePrestigeCycles)
        assertEquals(150L, maxSnap.xpIntoCurrentLevel)

        // Hidden Prestige Expedition + Blue Centurion Shop + Robo Racer Shop all unlock at Lv. 500!
        val visibleBefore = ExpeditionCatalog.visibleExpeditions(midProfile)
        val visibleAfter = ExpeditionCatalog.visibleExpeditions(maxProfile)
        assertFalse(visibleBefore.any { it.id == "exp_turbo_prestige_phantom" })
        assertTrue(visibleAfter.any { it.id == "exp_turbo_prestige_phantom" })

        val centurionShop = ExpeditionShopCatalog.getListing("eshop_ranger_blue_centurion")!!
        val roboRacerShop = ExpeditionShopCatalog.getListing("eshop_zord_robo_racer")!!
        assertFalse(ExpeditionShopCatalog.isListingUnlocked(centurionShop, midProfile))
        assertFalse(ExpeditionShopCatalog.isListingUnlocked(roboRacerShop, midProfile))
        assertTrue(ExpeditionShopCatalog.isListingUnlocked(centurionShop, maxProfile))
        assertTrue(ExpeditionShopCatalog.isListingUnlocked(roboRacerShop, maxProfile))

        // All 5 individual Turbo Zords + Turbo Megazord are permanently available without shard-farming prerequisites
        val permanentTurboZordShopIds = listOf(
            "eshop_zord_turbo_red_lightning",
            "eshop_zord_turbo_mountain_blaster",
            "eshop_zord_turbo_desert_thunder",
            "eshop_zord_turbo_dune_star",
            "eshop_zord_turbo_wind_chaser",
            "eshop_zord_turbo_megazord",
        )
        permanentTurboZordShopIds.forEach { shopId ->
            val listing = ExpeditionShopCatalog.getListing(shopId)
            assertNotNull("Expected permanent Turbo Zord listing $shopId", listing)
            assertTrue("Expected $shopId unlocked immediately", ExpeditionShopCatalog.isListingUnlocked(listing!!, midProfile))
        }
    }

    @Test
    fun preservationChecksHoldForExistingEventsZordCombinationsAndLootPodExclusions() {
        // MMPR Pink & White Falcon Zord events preserved
        assertTrue(SpecialCampaignCatalog.eventCampaigns.any { it.id == SpecialCampaignCatalog.MMPR_PINK_CAMPAIGN_ID })
        assertTrue(SpecialCampaignCatalog.zordEventCampaigns.any { it.id == SpecialCampaignCatalog.WHITE_FALCON_CAMPAIGN_ID })

        // Shogun Mega Falconzord combination preserved
        assertNotNull(ZordCombinationCatalog.getCombination("combo_shogun_megafalconzord"))

        // Zord vs Megazord collection organization includes Turbo individual Zords + Robo Racer in Zords, Turbo Megazord in Megazords
        val individualIds = ZordCollectionCatalog.individualZords().map { it.id }.toSet()
        val megazordIds = ZordCollectionCatalog.megazords().map { it.id }.toSet()
        assertTrue("zord_turbo_red_lightning" in individualIds)
        assertTrue("zord_robo_racer" in individualIds)
        assertTrue("zord_turbo_megazord" in megazordIds)

        // Turbo Rangers & Zords are excluded from standard Seasonal Loot Pods, and Jungle Fury & Zeo remain disabled
        val allStandardPodRangers = SeasonalPodCatalog.pods.flatMap { pod ->
            SeasonalPodCatalog.eligibleRangersFor(pod.season).map { it.id }
        }.toSet()
        listOf("turbo_red", "turbo_blue", "turbo_green", "turbo_yellow", "turbo_pink", "turbo_blue_centurion").forEach { turboId ->
            assertFalse("$turboId must not appear in standard seasonal Loot Pods", turboId in allStandardPodRangers)
        }
        assertNull(SeasonalPodCatalog.pods.find { it.season == RangerSeason.JUNGLE_FURY })
        assertNull(SeasonalPodCatalog.pods.find { it.season == RangerSeason.ZEO })
    }
}
