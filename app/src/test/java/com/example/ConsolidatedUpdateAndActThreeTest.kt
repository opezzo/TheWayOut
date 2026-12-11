package com.example

import com.example.combat.BattleMode
import com.example.combat.BattleState
import com.example.combat.battlefield.BattlefieldEnvironmentRegistry
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.ColorSeasonPassCatalog
import com.example.model.DailyMissionCatalog
import com.example.model.EarthPrimeActThreeCatalog
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.GameCatalog
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.SavedFormationManager
import com.example.model.SavedFormationSlot
import com.example.model.SeasonPassTrackId
import com.example.model.TerraVentureCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * End-to-end verification tests for:
 *  1. Per-Formation Multi-Zord trio persistence & synchronization across Formations 1, 2, 3.
 *  2. Season Pass XP progression balancing (slower accumulation, preserved rank thresholds & rewards).
 *  3. Master System XP progression balancing (slower accumulation, preserved 100-level curve & milestones).
 *  4. Act III Campaign storyboard, Act II 2-11 shuttle continuity, environments, encounters, & Astro Megazord unlock.
 *  5. Unified In Space Pink & Yellow Ranger Tower (ASTRO_SPACE_SPIRE + ASTRO_SPACE_TOWER).
 */
class ConsolidatedUpdateAndActThreeTest {

    // -------------------------------------------------------------------------
    // 1. Per-Formation Multi-Zord Trio Persistence & Sync
    // -------------------------------------------------------------------------
    @Test
    fun eachFormationSlotStoresAndResolvesItsOwnMultiZordTrioIndependently() {
        val ownedZords = listOf(
            OwnedZord(zordId = "zord_dino_megazord", unlocked = true, level = 15L),
            OwnedZord(zordId = "zord_dragonzord", unlocked = true, level = 15L),
            OwnedZord(zordId = "zord_thunder_megazord", unlocked = true, level = 15L),
            OwnedZord(zordId = "zord_tigerzord", unlocked = true, level = 15L),
            OwnedZord(zordId = "zord_astro_megazord", unlocked = true, level = 15L),
            OwnedZord(zordId = "zord_mega_winger", unlocked = true, level = 15L),
            OwnedZord(zordId = "zord_stratoforce_megazord", unlocked = true, level = 15L),
        )
        val ownedRangers = listOf(
            OwnedRanger(rangerId = "mmpr_red", unlocked = true, level = 20L),
            OwnedRanger(rangerId = "mmpr_green", unlocked = true, level = 20L),
            OwnedRanger(rangerId = "zeo_red", unlocked = true, level = 20L),
            OwnedRanger(rangerId = "in_space_yellow", unlocked = true, level = 20L),
        )

        val f1Trio = listOf("zord_dino_megazord", "zord_dragonzord", "zord_thunder_megazord")
        val f2Trio = listOf("zord_tigerzord", "zord_stratoforce_megazord")
        val f3Trio = listOf("zord_astro_megazord", "zord_mega_winger", "zord_stratoforce_megazord")

        val slot0 = SavedFormationSlot(
            slotIndex = 0,
            name = "Formation 1",
            squadIds = listOf("mmpr_red", "mmpr_green"),
            activeZordId = f1Trio.first(),
            multiZordIds = f1Trio,
        )
        val slot1 = SavedFormationSlot(
            slotIndex = 1,
            name = "Formation 2",
            squadIds = listOf("zeo_red"),
            activeZordId = f2Trio.first(),
            multiZordIds = f2Trio,
        )
        val slot2 = SavedFormationSlot(
            slotIndex = 2,
            name = "Formation 3",
            squadIds = listOf("in_space_yellow"),
            activeZordId = f3Trio.first(),
            multiZordIds = f3Trio,
        )

        val profile = PlayerProfile(
            activeFormationSlot = 2,
            squadIds = slot2.squadIds,
            activeZordId = slot2.activeZordId,
            multiZordIds = f3Trio,
            savedFormations = mapOf(
                "0" to SavedFormationManager.encode(slot0),
                "1" to SavedFormationManager.encode(slot1),
                "2" to SavedFormationManager.encode(slot2),
            ),
        )

        val loaded = SavedFormationManager.loadAllSlots(profile, ownedRangers, ownedZords)
        assertEquals(3, loaded.size)
        assertEquals(f1Trio, SavedFormationManager.resolveEffectiveMultiZordIds(loaded[0], ownedZords))
        assertEquals(f2Trio, SavedFormationManager.resolveEffectiveMultiZordIds(loaded[1], ownedZords))
        assertEquals(f3Trio, SavedFormationManager.resolveEffectiveMultiZordIds(loaded[2], ownedZords))

        // Mutating Formation 3's trio must never alter Formations 1 or 2
        val updatedF3 = listOf("zord_mega_winger", "zord_astro_megazord", "zord_dragonzord")
        val updatedSlot2 = loaded[2].copy(activeZordId = updatedF3.first(), multiZordIds = updatedF3)
        val updatedProfile = profile.copy(
            activeZordId = updatedF3.first(),
            multiZordIds = updatedF3,
            savedFormations = profile.savedFormations + ("2" to SavedFormationManager.encode(updatedSlot2)),
        )
        val reloaded = SavedFormationManager.loadAllSlots(updatedProfile, ownedRangers, ownedZords)
        assertEquals(f1Trio, SavedFormationManager.resolveEffectiveMultiZordIds(reloaded[0], ownedZords))
        assertEquals(f2Trio, SavedFormationManager.resolveEffectiveMultiZordIds(reloaded[1], ownedZords))
        assertEquals(updatedF3, SavedFormationManager.resolveEffectiveMultiZordIds(reloaded[2], ownedZords))
    }

    // -------------------------------------------------------------------------
    // 2. Season Pass XP Progression Balancing
    // -------------------------------------------------------------------------
    @Test
    fun seasonPassXpRatesAreReducedWhilePreservingThresholdsAndRewards() {
        // Tier thresholds untouched
        assertEquals(100, BattlePassCatalog.XP_PER_RANK)
        assertEquals(125, ColorSeasonPassCatalog.COLOR_PASS_XP_PER_RANK)
        assertEquals(200, BattlePassCatalog.MAX_BASE_RANK)

        // Daily missions reduced from 80..120 -> 40..75
        val sampleDailies = DailyMissionCatalog.missionsForDate("2026-12-07")
        assertTrue(sampleDailies.isNotEmpty())
        sampleDailies.forEach { daily ->
            assertTrue("Daily ${daily.id} pass XP should be reduced (${daily.passXpReward})", daily.passXpReward in 25..75)
        }
        assertTrue("Daily bonus crate pass XP should be paced", DailyMissionCatalog.bonusCrate.passXpReward <= 110)

        // Battle Pass acts reduced cleanly
        BattlePassCatalog.acts.forEach { act ->
            assertTrue("Pass act ${act.id} rewardXp (${act.rewardXp}) should be paced", act.rewardXp <= 240)
        }

        // Battle Tower floor pass XP reduced (Floor 1 = 20, Floor 10 boss = 38)
        val floor1 = BattleTowerCatalog.previewFloorRewards(BattleTowerId.STANDARD, 1, emptyList(), false, false)
        val floor10 = BattleTowerCatalog.previewFloorRewards(BattleTowerId.STANDARD, 10, emptyList(), false, false)
        assertTrue("Tower Floor 1 pass XP should be <= 25 (was ${floor1.passXp})", floor1.passXp <= 25)
        assertTrue("Tower Floor 10 pass XP should be <= 45 (was ${floor10.passXp})", floor10.passXp <= 45)

        // Base & Campaign Missions reduced (Act finales <= 112 Pass XP, down from 220)
        GameCatalog.missions.forEach { m ->
            assertTrue("Mission ${m.id} pass XP (${m.rewardPassXp}) should be paced", m.rewardPassXp <= 115)
        }
    }

    // -------------------------------------------------------------------------
    // 3. Master System XP Progression Balancing
    // -------------------------------------------------------------------------
    @Test
    fun masterSystemXpRatesAreReducedWhilePreservingLevelCurveAndMilestones() {
        // Level curve & milestone structure untouched
        assertEquals(100, TerraVentureCatalog.MAX_MASTER_LEVEL)
        val masterId = com.example.model.MasterId.MASTER_KAKU
        assertEquals(21, TerraVentureCatalog.rewardsByMaster[masterId]?.size ?: 0)
        assertTrue(TerraVentureCatalog.xpRequiredForLevel(100) > TerraVentureCatalog.xpRequiredForLevel(50))

        // Master challenges reduced cleanly across all Masters (55% scaling applied to all seeds, max 3080L down from 5600L)
        val challenges = TerraVentureCatalog.challengesFor(masterId)
        assertTrue(challenges.isNotEmpty())
        challenges.forEach { ch ->
            assertTrue("Master challenge ${ch.id} xp (${ch.xpAward}) should be paced", ch.xpAward in 40L..3100L)
        }
    }

    // -------------------------------------------------------------------------
    // 4. Act III Campaign Storyboard, Continuity, Environments & Unlocks
    // -------------------------------------------------------------------------
    @Test
    fun actThreeCoversAllTenStoryBeatsEnvironmentsAndUnlocksAstroMegazord() {
        val sampleCombo = GameCatalog.comboAttacks.first()

        // Act II 2-11 outro continuity: Civilian Rescue Shuttle, NOT Tor the Shuttle Zord
        val act2Finale = EarthPrimeCampaignCatalog.act2.missions.last()
        val act2OutroText = act2Finale.outroScene?.panels.orEmpty().joinToString(" ") {
            "${it.speakerRole} ${it.captionNarration.orEmpty()} ${it.dialogue}"
        }
        assertTrue("Act II 2-11 outro should reference the Terra Venture civilian rescue shuttle", act2OutroText.contains("shuttle", ignoreCase = true))
        assertFalse("Act II 2-11 outro must not use Tor the Shuttle Zord", act2OutroText.contains("Tor the Shuttle", ignoreCase = true))

        // Act III is registered in EarthPrimeCampaignCatalog.acts with 9 missions (3-9 concludes Beat 9 & Beat 10)
        val act3 = EarthPrimeCampaignCatalog.actById(EarthPrimeCampaignCatalog.ACT_3_ID)
        assertNotNull(act3)
        assertEquals(3, act3!!.actNumber)
        assertEquals(9, act3.missions.size)
        assertEquals("3-1", act3.missions.first().missionCode)
        assertEquals("3-9", act3.missions.last().missionCode)
        assertTrue(act3.missions.last().isActFinale)

        // Completion unlocks Astro Megazord permanently + Astro Starlight Spire Tower
        assertEquals(EarthPrimeActThreeCatalog.ASTRO_MEGAZORD_ID, act3.completionPackage.permanentZordId)
        assertEquals(EarthPrimeActThreeCatalog.ASTRO_SPACE_TOWER_EVENT_ID, act3.completionPackage.unlocksPermanentEventId)
        assertTrue(act3.completionPackage.permanentRangerId.isBlank())

        // Distinct Act III environments route cleanly in BattlefieldEnvironmentRegistry
        val envUpper = BattlefieldEnvironmentRegistry.resolveForBattleState(
            BattleState(
                mode = BattleMode.MISSION,
                title = "Act III Upper Atmo",
                inZordPhase = false,
                allies = emptyList(),
                enemies = emptyList(),
                activeCombo = sampleCombo,
                environmentCue = "ACT3_UPPER_ATMOSPHERE",
            ),
        )
        val envSpace = BattlefieldEnvironmentRegistry.resolveForBattleState(
            BattleState(
                mode = BattleMode.MISSION,
                title = "Act III Deep Space",
                inZordPhase = true,
                allies = emptyList(),
                enemies = emptyList(),
                activeCombo = sampleCombo,
                environmentCue = "ACT3_OPEN_SPACE",
            ),
        )
        val envAstroInterior = BattlefieldEnvironmentRegistry.resolveForBattleState(
            BattleState(
                mode = BattleMode.MISSION,
                title = "Act III Astro Interior",
                inZordPhase = false,
                allies = emptyList(),
                enemies = emptyList(),
                activeCombo = sampleCombo,
                environmentCue = "ACT3_ASTRO_INTERIOR",
            ),
        )
        val envShuttleInterior = BattlefieldEnvironmentRegistry.resolveForBattleState(
            BattleState(
                mode = BattleMode.MISSION,
                title = "Act III Shuttle Interior",
                inZordPhase = false,
                allies = emptyList(),
                enemies = emptyList(),
                activeCombo = sampleCombo,
                environmentCue = "ACT3_SHUTTLE_INTERIOR",
            ),
        )
        assertEquals(BattlefieldEnvironmentRegistry.ACT3_UPPER_ATMOSPHERE.id, envUpper.id)
        assertEquals(BattlefieldEnvironmentRegistry.ACT3_DEEP_SPACE_TRANSIT.id, envSpace.id)
        assertEquals(BattlefieldEnvironmentRegistry.ACT3_ASTRO_MEGASHIP_INTERIOR.id, envAstroInterior.id)
        assertEquals(BattlefieldEnvironmentRegistry.ACT3_CIVILIAN_SHUTTLE_INTERIOR.id, envShuttleInterior.id)

        // Civilian shuttle protection mission exists, Multi-Zord space battles exist, boarding interior & anomaly cues exist
        assertTrue(act3.missions.any { it.protectedAlly?.id == EarthPrimeActThreeCatalog.act3ProtectedCivilianShuttle.id })
        assertTrue(act3.missions.any { it.environmentCue == "ACT3_UPPER_ATMOSPHERE" })
        assertTrue(act3.missions.any { it.environmentCue == "ACT3_OPEN_SPACE" })
        assertTrue(act3.missions.any { it.environmentCue == "ACT3_ASTRO_INTERIOR" })
        assertTrue(act3.missions.any { it.environmentCue == "ACT3_EMP_DISABLE" })
        assertTrue(act3.missions.any { it.environmentCue == "ACT3_GRID_MUTATION" })
        assertTrue(
            act3.missions.last().forcedStoryZordIds.containsAll(
                listOf(EarthPrimeActThreeCatalog.ASTRO_MEGASHIP_ZORD_ID, EarthPrimeActThreeCatalog.MEGA_WINGER_ZORD_ID),
            ),
        )

        // Zero-gravity space & upper-atmosphere battlefields do not render a flat floor
        assertTrue( envUpper.isZeroGravitySpaceOrSky)
        assertTrue(envSpace.isZeroGravitySpaceOrSky)

        // Astro Megaship resolves from GameCatalog.getZord (never falls back to Dino Megazord)
        val astroMegaship = GameCatalog.getZord(EarthPrimeActThreeCatalog.ASTRO_MEGASHIP_ZORD_ID)
        assertNotNull("Astro Megaship must resolve in GameCatalog.getZord", astroMegaship)
        assertEquals("Astro Megaship", astroMegaship!!.name)

        // Both upper-atmosphere missions (3-1 and 3-2) escort the Civilian Rescue Shuttle with In Space Yellow & Pink piloting the Astro Megaship
        val m31 = act3.missions[0]
        val m32 = act3.missions[1]
        assertEquals(listOf("in_space_yellow", "in_space_pink"), m31.forcedTrialRangerIds)
        assertEquals(listOf("in_space_yellow", "in_space_pink"), m32.forcedTrialRangerIds)
        assertEquals(EarthPrimeActThreeCatalog.ASTRO_MEGASHIP_ZORD_ID, m31.forcedStoryZordId)
        assertEquals(EarthPrimeActThreeCatalog.ASTRO_MEGASHIP_ZORD_ID, m32.forcedStoryZordId)
        assertEquals(EarthPrimeActThreeCatalog.act3ProtectedCivilianShuttle.id, m31.protectedAlly?.id)
        assertEquals(EarthPrimeActThreeCatalog.act3ProtectedCivilianShuttle.id, m32.protectedAlly?.id)

        // Campaign Zord selection across all acts has strictly 2 options (STORY ZORD and MY ZORD)
        assertEquals(
            listOf(
                com.example.model.CampaignZordDeployOption.STORY_OR_STANDARD,
                com.example.model.CampaignZordDeployOption.EQUIPPED_ZORD,
            ),
            com.example.model.CampaignZordDeployOption.entries.toList(),
        )

        // First-clear lock: Even when a player has beaten Act 1 & Act 2, uncompleted Act 3 missions
        // MUST lock the player into the story characters and story Zord until that mission is completed!
        val playerEnteringAct3 = PlayerProfile(
            completedCampaignActs = listOf(EarthPrimeCampaignCatalog.ACT_1_ID, EarthPrimeCampaignCatalog.ACT_2_ID),
            activeZordId = "zord_dino_megazord",
            missionStars = mapOf(
                com.example.model.PerformanceRatingConfig.storyRecordKey(
                    EarthPrimeCampaignCatalog.ACT_1_M8,
                    com.example.model.StoryDifficulty.NORMAL,
                ) to 3L,
            ),
        )
        assertTrue(EarthPrimeCampaignCatalog.requiresForcedTrialRanger(playerEnteringAct3, m31))
        assertTrue(EarthPrimeCampaignCatalog.requiresForcedStoryZord(playerEnteringAct3, m31))
        assertFalse(EarthPrimeCampaignCatalog.canChooseZordOptionForMission(playerEnteringAct3, m31))

        val deployedFirstClear = com.example.model.ZordDeploymentPolicy.resolveDeployedZordIds(
            mission = m31.toMissionDef(),
            profile = playerEnteringAct3,
            ownedZords = listOf(com.example.model.OwnedZord("zord_dino_megazord", level = 20, unlocked = true)),
            fallbackActiveZordId = "zord_dino_megazord",
            enforceStoryZord = EarthPrimeCampaignCatalog.requiresForcedStoryZord(playerEnteringAct3, m31),
        )
        assertEquals(listOf(EarthPrimeActThreeCatalog.ASTRO_MEGASHIP_ZORD_ID), deployedFirstClear)

        // Once Mission 3-1 has a completion, the player unlocks using their own equipped team & Zord on 3-1
        val playerClearedM31 = playerEnteringAct3.copy(
            missionStars = playerEnteringAct3.missionStars + (
                m31.id to 1L
            ),
        )
        assertFalse(EarthPrimeCampaignCatalog.requiresForcedTrialRanger(playerClearedM31, m31))
        assertTrue(EarthPrimeCampaignCatalog.canChooseZordOptionForMission(playerClearedM31, m31))
        assertFalse(
            EarthPrimeCampaignCatalog.requiresForcedStoryZord(
                playerClearedM31,
                m31,
                com.example.model.CampaignZordDeployOption.EQUIPPED_ZORD,
            ),
        )
        assertTrue(
            EarthPrimeCampaignCatalog.requiresForcedStoryZord(
                playerClearedM31,
                m31,
                com.example.model.CampaignZordDeployOption.STORY_OR_STANDARD,
            ),
        )
    }

    // -------------------------------------------------------------------------
    // 5. Unified In Space Pink & Yellow Ranger Tower
    // -------------------------------------------------------------------------
    @Test
    fun unifiedAstroStarlightSpireUnlocksAfterActThreeAndGrantsYellowAndPinkTogether() {
        val sampleCombo = GameCatalog.comboAttacks.first()
        val tower = BattleTowerId.ASTRO_SPACE_SPIRE
        assertEquals(EarthPrimeCampaignCatalog.ACT_3_ID, tower.requiredCompletedActId)

        // Locked before Act III completion, unlocked after Act III completion
        val freshProfile = PlayerProfile()
        assertFalse(BattleTowerCatalog.isTowerUnlocked(tower, freshProfile))

        val clearedAct3Profile = PlayerProfile(
            completedCampaignActs = listOf(EarthPrimeCampaignCatalog.ACT_3_ID),
        )
        assertTrue(BattleTowerCatalog.isTowerUnlocked(tower, clearedAct3Profile))

        // Single unified Tower Battle Pass featuring BOTH In Space Yellow (Rank 150) & In Space Pink (Rank 200)
        val passTrack = BattlePassCatalog.battlePassForTower(tower)
        assertEquals(SeasonPassTrackId.ASTRO_SPACE_TOWER, passTrack)
        val ranks = BattlePassCatalog.ranksForTrack(SeasonPassTrackId.ASTRO_SPACE_TOWER)
        assertEquals(200, ranks.size)
        assertEquals("in_space_yellow", ranks[149].unlockRangerId)
        assertEquals("in_space_pink", ranks[199].unlockRangerId)

        // Floor milestones award shards for both Yellow and Pink
        val astroMilestones = BattleTowerCatalog.milestones.filter { it.towerId == tower }
        assertTrue(astroMilestones.any { it.shardRangerId == "in_space_yellow" })
        assertTrue(astroMilestones.any { it.shardRangerId == "in_space_pink" })

        // Battlefield routing uses Act III deep-space environment
        val towerEnv = BattlefieldEnvironmentRegistry.resolveForBattleState(
            BattleState(
                mode = BattleMode.BATTLE_TOWER,
                towerId = tower,
                title = "Astro Spire F1",
                inZordPhase = false,
                allies = emptyList(),
                enemies = emptyList(),
                activeCombo = sampleCombo,
            ),
        )
        assertEquals(BattlefieldEnvironmentRegistry.ACT3_DEEP_SPACE_TRANSIT.id, towerEnv.id)
    }
}
