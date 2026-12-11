package com.example

import androidx.compose.ui.graphics.Color
import com.example.combat.CombatUnit
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.GameCatalog
import com.example.model.MissionDef
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.RangerSeason
import com.example.model.SeasonPassTrackId
import com.example.model.ZordDeploymentPolicy
import com.example.model.ZordFusionCatalog
import com.example.model.ZordTeamBonusEngine
import com.example.ui.hd2d.ApprovedRangerArtworkRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ActTwoAndMultiZordTest {

    @Test
    fun actTwoCampaign_hasElevenChronologicalMissionsAndUnlocksDamonOnFinale() {
        val act1 = EarthPrimeCampaignCatalog.actById(EarthPrimeCampaignCatalog.ACT_1_ID)
        val act2 = EarthPrimeCampaignCatalog.actById(EarthPrimeCampaignCatalog.ACT_2_ID)
        assertNotNull("Act I must be registered in EarthPrimeCampaignCatalog", act1)
        assertNotNull("Act II must be registered in EarthPrimeCampaignCatalog", act2)
        requireNotNull(act1)
        requireNotNull(act2)

        assertEquals(R.drawable.img_campaign_act1_poster, act1.posterRes)
        assertEquals(R.drawable.img_campaign_act2_poster, act2.posterRes)
        assertTrue("Act II banner must be distinct from Act I banner", act1.posterRes != act2.posterRes)
        assertEquals(11, act2.missions.size)
        assertEquals(EarthPrimeCampaignCatalog.ACT_2_M1, act2.missions.first().id)
        assertEquals(EarthPrimeCampaignCatalog.ACT_2_M11, act2.missions.last().id)
        assertEquals("lost_galaxy_green", act2.completionPackage.permanentRangerId)

        // Verify strict chronological unlock chain across ACT_2_M1..ACT_2_M11
        var profile = PlayerProfile(userId = "u1")
        assertTrue(EarthPrimeCampaignCatalog.isMissionUnlocked(profile, act2.missions[0]))
        assertFalse(EarthPrimeCampaignCatalog.isMissionUnlocked(profile, act2.missions[1]))

        val bestStars = mutableMapOf<String, Long>()
        act2.missions.forEach { mission ->
            val currentProfile = profile.copy(activityBestStars = bestStars.toMap())
            assertTrue(
                "Mission ${mission.id} should be unlocked after prerequisite",
                EarthPrimeCampaignCatalog.isMissionUnlocked(currentProfile, mission),
            )
            bestStars[com.example.model.PerformanceRatingConfig.storyRecordKey(mission.id, com.example.model.StoryDifficulty.NORMAL)] = 3L
        }

        // Verify scripted multi-Ranger and multi-Zord missions in Act II
        val m7 = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_2_M7)
        assertNotNull(m7)
        assertEquals(EarthPrimeCampaignCatalog.LOST_GALAXY_PHOENIX_ID, m7!!.forcedTrialRangerId)

        val m10 = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_2_M10)
        assertNotNull(m10)
        assertEquals(
            listOf("zord_condor_galactazord", "zord_red_dragon_thunder", "zord_stratoforce_megazord"),
            m10!!.forcedStoryZordIds,
        )

        val m11 = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_2_M11)
        assertNotNull(m11)
        assertTrue(m11!!.forcedTrialRangerIds.contains(EarthPrimeCampaignCatalog.LOST_GALAXY_PHOENIX_ID))
    }

    @Test
    fun zordDeploymentPolicy_respectsSingleZordVsMultiZordEncounters() {
        val profile = PlayerProfile(
            userId = "u1",
            activeZordId = "zord_dragonzord",
            multiZordIds = listOf("zord_condor_galactazord", "zord_crimson_beetle", "zord_navy_beetle"),
        )
        val owned = listOf(
            OwnedZord("zord_dragonzord", level = 10, unlocked = true),
            OwnedZord("zord_condor_galactazord", level = 10, unlocked = true),
            OwnedZord("zord_crimson_beetle", level = 10, unlocked = true),
            OwnedZord("zord_navy_beetle", level = 10, unlocked = true),
        )

        val baseActMission = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_1_M8)!!.toMissionDef()
        val singleOnlyMission = baseActMission.copy(
            id = "STRICT_1V1",
            forcedStoryZordId = null,
            forcedStoryZordIds = emptyList(),
            allowMultiZordDeployment = false,
            strictSingleZordOnly = true,
        )
        assertFalse(ZordDeploymentPolicy.isMultiZordEncounter(singleOnlyMission))
        assertEquals(
            listOf("zord_dragonzord"),
            ZordDeploymentPolicy.resolveDeployedZordIds(singleOnlyMission, profile, owned, "zord_dragonzord"),
        )

        val openMultiMission = singleOnlyMission.copy(
            id = "OPEN_MULTI",
            allowMultiZordDeployment = true,
            strictSingleZordOnly = false,
        )
        assertTrue(ZordDeploymentPolicy.isMultiZordEncounter(openMultiMission))
        assertEquals(
            listOf("zord_condor_galactazord", "zord_crimson_beetle", "zord_navy_beetle"),
            ZordDeploymentPolicy.resolveDeployedZordIds(openMultiMission, profile, owned, "zord_dragonzord"),
        )
    }

    @Test
    fun zordTeamBonusAndFusionCatalog_enforcesThreeComponentCapAndRepresentativeSeparationDamage() {
        // 1. Season & Earth Prime Trinity team bonuses
        val trinityBonus = ZordTeamBonusEngine.evaluateTeam(
            listOf("zord_condor_galactazord", "zord_red_dragon_thunder", "zord_stratoforce_megazord"),
        )
        assertNotNull(trinityBonus.combinationAttack)
        assertTrue(trinityBonus.atkBonusPct >= 0.18f)

        val ninjaBonus = ZordTeamBonusEngine.evaluateTeam(
            listOf("zord_crimson_beetle", "zord_navy_beetle", "zord_samurai_star"),
        )
        assertEquals(RangerSeason.NINJA_STORM, ninjaBonus.matchedSeason)
        assertNotNull(ninjaBonus.combinationAttack)

        // 2. Only explicitly designated combinable Zords are eligible for in-combat Zord Fusion
        assertFalse(ZordFusionCatalog.isEligibleForFusion("zord_stratoforce_megazord"))
        assertFalse(ZordFusionCatalog.isEligibleForFusion("zord_turbo_megazord"))
        assertFalse(ZordFusionCatalog.isEligibleForFusion("zord_delta_squad"))
        assertFalse(ZordFusionCatalog.isEligibleForFusion("zord_condor_galactazord"))
        assertFalse(ZordFusionCatalog.isEligibleForFusion("zord_red_dragon_thunder"))
        assertTrue(ZordFusionCatalog.isEligibleForFusion("zord_dino_megazord"))
        assertTrue(ZordFusionCatalog.isEligibleForFusion("zord_dragonzord"))
        assertTrue(ZordFusionCatalog.isEligibleForFusion("zord_shogun_megazord"))
        assertTrue(ZordFusionCatalog.isEligibleForFusion("zord_white_falcon"))
        assertTrue(ZordFusionCatalog.isEligibleForFusion("zord_crimson_beetle"))
        assertTrue(ZordFusionCatalog.isEligibleForFusion("zord_navy_beetle"))

        // 3. Compatible <= 3 component Zords find valid fusion spec
        val crimsonUnit = CombatUnit(
            id = "zord_crimson_beetle",
            name = "Crimson Insectizord",
            isAlly = true,
            isZord = true,
            isGiant = true,
            hp = 1800,
            maxHp = 2000,
            ep = 40,
            maxEp = 100,
            atk = 300,
            def = 220,
            spd = 110,
            primaryColor = Color.Red,
            accentColor = Color.Yellow,
        )
        val navyUnit = CombatUnit(
            id = "zord_navy_beetle",
            name = "Navy Beetlezord",
            isAlly = true,
            isZord = true,
            isGiant = true,
            hp = 2000,
            maxHp = 2200,
            ep = 40,
            maxEp = 100,
            atk = 280,
            def = 260,
            spd = 105,
            primaryColor = Color.Blue,
            accentColor = Color.Cyan,
        )
        val fusionSpec = ZordFusionCatalog.findAvailableFusion(listOf(crimsonUnit, navyUnit))
        assertNotNull("Crimson + Navy Beetlezords must have an available 2-component fusion", fusionSpec)
        assertTrue(fusionSpec!!.componentZordIds.size <= ZordFusionCatalog.MAX_FUSION_COMPONENTS)

        // 4. Separation after defeat or damage never restores components at 100% HP
        val defeatedFused = crimsonUnit.copy(
            id = fusionSpec.visualUnitId,
            maxHp = 5200,
            hp = 0,
        )
        val separationOnDefeat = ZordFusionCatalog.separateWithRepresentativeDamage(
            fusedUnit = defeatedFused,
            preservedComponents = listOf(crimsonUnit, navyUnit),
            onDefeatSeparation = true,
        )
        assertEquals(2, separationOnDefeat.restoredComponents.size)
        separationOnDefeat.restoredComponents.forEach { restored ->
            assertTrue("Defeated fusion components must remain alive with >0 HP after auto-separation", restored.hp > 0)
            assertTrue(
                "Defeated fusion components must reflect representative damage (<50% Max HP)",
                restored.hp < restored.maxHp / 2,
            )
        }
    }

    @Test
    fun towerFourAndBattlePassTrackFour_requireActTwoCompletionAndGrantStratoforceAndPhoenix() {
        val beforeAct2Profile = PlayerProfile(
            userId = "u1",
            completedCampaignActs = listOf(EarthPrimeCampaignCatalog.ACT_1_ID),
        )
        assertFalse(
            "Tower 4 must remain locked before Act II completion",
            BattleTowerCatalog.isTowerUnlocked(BattleTowerId.GALAXY_STRATOFORCE, beforeAct2Profile),
        )

        val afterAct2Profile = beforeAct2Profile.copy(
            completedCampaignActs = listOf(
                EarthPrimeCampaignCatalog.ACT_1_ID,
                EarthPrimeCampaignCatalog.ACT_2_ID,
            ),
        )
        assertTrue(
            "Tower 4 must unlock upon completing Act II",
            BattleTowerCatalog.isTowerUnlocked(BattleTowerId.GALAXY_STRATOFORCE, afterAct2Profile),
        )

        // Track 4 rewards verification: Rank 150 Stratoforce Megazord, Rank 200 Lost Galaxy Phoenix Ranger
        val track4Ranks = BattlePassCatalog.ranksForTrack(SeasonPassTrackId.GALAXY_TOWER)
        val rank150 = track4Ranks.find { it.rank == 150 }
        assertNotNull(rank150)
        assertEquals("zord_stratoforce_megazord", rank150!!.unlockZordId)

        val rank200 = track4Ranks.find { it.rank == 200 }
        assertNotNull(rank200)
        assertEquals("lost_galaxy_phoenix", rank200!!.unlockRangerId)

        // Verify catalog entries exist and Lost Galaxy Phoenix is now user-approved and locked
        assertNotNull(GameCatalog.getZord("zord_condor_galactazord"))
        assertNotNull(GameCatalog.getZord("zord_stratoforce_megazord"))
        assertNotNull(GameCatalog.getRanger("lost_galaxy_phoenix"))
        assertTrue(
            "Lost Galaxy Phoenix Ranger must be locked approved after user approval",
            ApprovedRangerArtworkRegistry.isLockedApproved("lost_galaxy_phoenix"),
        )
    }

    @Test
    fun equippedZordUnlocksAfterMission1_8AndActTwoMissionFixes() {
        val freshProfile = PlayerProfile(
            userId = "u1",
            activeZordId = "zord_max_solarzord",
            multiZordIds = listOf("zord_max_solarzord", "zord_dragonzord", "zord_white_falcon"),
        )
        assertFalse(EarthPrimeCampaignCatalog.isEquippedZordUnlockedForCampaign(freshProfile))

        val postM8Profile = freshProfile.copy(
            activityBestStars = mapOf(
                com.example.model.PerformanceRatingConfig.storyRecordKey(
                    EarthPrimeCampaignCatalog.ACT_1_M8,
                    com.example.model.StoryDifficulty.NORMAL,
                ) to 1L,
            ),
        )
        assertTrue(
            "Equipped Zord option must unlock immediately after initial completion of Mission 1-8",
            EarthPrimeCampaignCatalog.isEquippedZordUnlockedForCampaign(postM8Profile),
        )

        val act1M8 = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_1_M8)!!
        val act2M10 = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_2_M10)!!
        assertFalse(EarthPrimeCampaignCatalog.requiresForcedStoryZord(postM8Profile, act1M8))
        // Uncompleted missions lock you into the story Zord until that mission is cleared:
        assertTrue(EarthPrimeCampaignCatalog.requiresForcedStoryZord(postM8Profile, act2M10))
        val postM10Profile = postM8Profile.copy(
            missionStars = postM8Profile.missionStars + (
                EarthPrimeCampaignCatalog.ACT_2_M10 to 1L
            ),
        )
        assertFalse(EarthPrimeCampaignCatalog.requiresForcedStoryZord(postM10Profile, act2M10))

        val ownedZords = listOf(
            OwnedZord("zord_max_solarzord", level = 20, unlocked = true),
            OwnedZord("zord_dragonzord", level = 20, unlocked = true),
            OwnedZord("zord_white_falcon", level = 20, unlocked = true),
        )
        val deployedForM8 = ZordDeploymentPolicy.resolveDeployedZordIds(
            mission = act1M8.toMissionDef(),
            profile = postM8Profile,
            ownedZords = ownedZords,
            fallbackActiveZordId = "zord_max_solarzord",
            enforceStoryZord = false,
        )
        assertEquals(listOf("zord_max_solarzord"), deployedForM8)

        val deployedForM10 = ZordDeploymentPolicy.resolveDeployedZordIds(
            mission = act2M10.toMissionDef(),
            profile = postM8Profile,
            ownedZords = ownedZords,
            fallbackActiveZordId = "zord_max_solarzord",
            enforceStoryZord = false,
        )
        assertEquals(
            listOf("zord_max_solarzord", "zord_dragonzord", "zord_white_falcon"),
            deployedForM10,
        )

        val act2M7 = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_2_M7)!!
        assertEquals(
            listOf(
                EarthPrimeCampaignCatalog.LOST_GALAXY_PHOENIX_ID,
                EarthPrimeCampaignCatalog.LOST_GALAXY_GREEN_ID,
                EarthPrimeCampaignCatalog.DAIRANGER_RED_ID,
            ),
            act2M7.forcedTrialRangerIds,
        )
    }

    @Test
    fun actTwoDamonAndKendrixContinuity_enforcesTimelineStrangerEncounter() {
        val act2 = EarthPrimeCampaignCatalog.actById(EarthPrimeCampaignCatalog.ACT_2_ID)!!
        assertFalse(
            "Act II synopsis must not describe Kendrix as an alternate-timeline visitor",
            act2.synopsis.contains("alternate-timeline Kendrix", ignoreCase = true),
        )
        assertTrue(
            "Act II synopsis must reflect that this version of Kendrix does not know Damon",
            act2.synopsis.contains("does not know him", ignoreCase = true),
        )

        val m5 = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_2_M5)!!
        val m5Intro = requireNotNull(m5.introScene)
        assertEquals("scene_act2_m5_intro", m5Intro.id)

        val damonM5Panels = m5Intro.panels.filter { it.speakerName == "Damon Henderson" }
        val kendrixM5Panels = m5Intro.panels.filter { it.speakerName == "Kendrix Morgan" }
        assertTrue("Mission 2-5 must include Damon's recognition and pause panels", damonM5Panels.size >= 2)
        assertTrue("Mission 2-5 must include Kendrix's observant stranger dialogue", kendrixM5Panels.size >= 2)

        assertTrue(
            "Damon must recognize Kendrix immediately from his original timeline",
            damonM5Panels.first().dialogue.contains("Kendrix"),
        )
        assertTrue(
            "Damon must pause and realize that to this Kendrix he is a stranger",
            damonM5Panels.any {
                (it.captionNarration ?: "").contains("stranger", ignoreCase = true)
            },
        )
        assertTrue(
            "Kendrix must not recognize Damon and should ask if they have met before",
            kendrixM5Panels.first().dialogue.contains("seen a ghost", ignoreCase = true) &&
                kendrixM5Panels.first().dialogue.contains("Have we met before?", ignoreCase = true),
        )

        val allAct2KendrixPanels = act2.missions
            .flatMap { listOfNotNull(it.introScene, it.outroScene) }
            .flatMap { it.panels }
            .filter { it.speakerName == "Kendrix Morgan" }
        allAct2KendrixPanels.forEach { panel ->
            assertFalse(
                "Kendrix must never recognize Damon from another timeline",
                panel.dialogue.contains("is that you, Damon", ignoreCase = true),
            )
            assertFalse(
                "Kendrix must not claim alternate-timeline Ranger history with Damon",
                panel.dialogue.contains("In my reality", ignoreCase = true) ||
                    panel.dialogue.contains("Morpher anymore", ignoreCase = true),
            )
        }

        val m8 = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_2_M8)!!
        val m8Intro = requireNotNull(m8.introScene)
        val damonM8 = m8Intro.panels.first { it.speakerName == "Damon Henderson" }
        assertFalse(
            "Damon must not imply Kendrix previously fought alongside him",
            damonM8.dialogue.contains("Welcome back", ignoreCase = true),
        )
        assertTrue(
            "Mission 2-8 must preserve Kendrix joining as a new ally in Phoenix armor",
            m8Intro.panels.any { it.speakerName == "Kendrix Morgan" && it.portraitKey == EarthPrimeCampaignCatalog.LOST_GALAXY_PHOENIX_ID },
        )

        val m6Outro = requireNotNull(EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_2_M6)!!.outroScene)
        assertTrue(
            "Mission 2-6 outro must preserve Kendrix defending civilians without Ranger powers",
            m6Outro.panels.any { it.speakerName == "Kendrix Morgan" && it.dialogue.contains("innocent people", ignoreCase = true) },
        )

        val m11Outro = requireNotNull(EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_2_M11)!!.outroScene)
        assertTrue(
            "Mission 2-11 finale must preserve the civilian rescue shuttle evacuation",
            m11Outro.panels.any { it.dialogue.contains("shuttle", ignoreCase = true) || (it.captionNarration ?: "").contains("SHUTTLE", ignoreCase = true) },
        )
    }
}


