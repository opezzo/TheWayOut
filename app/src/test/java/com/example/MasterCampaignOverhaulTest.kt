package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.combat.BattleState
import com.example.combat.CombatUnit
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.ActivityRatingType
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.ExpeditionCatalog
import com.example.model.ExpeditionDifficulty
import com.example.model.ExpeditionEngine
import com.example.model.ExpeditionScoringInput
import com.example.model.GameCatalog
import com.example.model.LootPodEligibilityPolicy
import com.example.model.MasterId
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PairingStatus
import com.example.model.PerformanceRatingConfig
import com.example.model.PerformanceRatingEngine
import com.example.model.PlayerProfile
import com.example.model.SpecialCampaignCatalog
import com.example.model.StoryDifficulty
import com.example.model.StoryScoringInput
import com.example.model.TerraVentureCatalog
import com.example.model.ZordCombatReworkCatalog
import com.example.model.ZordModeChangeCatalog
import com.example.model.ZordTransformationCatalog
import com.example.ui.hd2d.ApprovedRangerArtworkRegistry
import com.example.ui.hd2d.ApprovedRangerBitmapStore
import com.example.ui.hd2d.Hd2dRangerRegistry
import com.example.ui.hd2d.OverhaulAssetStage
import com.example.ui.hd2d.OverhaulPipelineCatalog
import com.example.viewmodel.CombatViewModel
import javax.imageio.ImageIO
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MasterCampaignOverhaulTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ---------------------------------------------------------------------
    // PART 1–3 & 6: EARTH PRIME ACT I STORYLINE, TRIALS & EXPANDABILITY
    // ---------------------------------------------------------------------

    @Test
    fun act1StructureDynamicStarsStoryBeatsAndChronologicalUnlocksWorkEndToEnd() {
        val act1 = EarthPrimeCampaignCatalog.act1
        assertEquals(9, act1.missions.size)
        // Dynamic max stars = 9 missions * 4 difficulties * 5 stars = 180
        assertEquals(180, act1.maxStars)

        // Milestones dynamically scale to 25/50/75/100% of 180
        assertEquals(
            listOf(45, 90, 135, 180),
            act1.milestones.map { it.requiredStarsFor(act1.maxStars) },
        )

        // Mission 1-1: Alpha 5 guide + forced Dairanger Red
        val m1 = act1.missions.first()
        assertEquals(EarthPrimeCampaignCatalog.ACT_1_M1, m1.id)
        assertTrue(m1.introScene.panels.any { it.isAlpha5Guide })
        assertEquals(EarthPrimeCampaignCatalog.DAIRANGER_RED_ID, m1.forcedTrialRangerId)

        // Mission 1-6: Protect Master Kaku with dedicated downed sprite
        val m6 = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_1_M6)!!
        assertNotNull(m6.protectedAlly)
        assertEquals(R.drawable.img_mentor_master_kaku_downed, m6.protectedAlly!!.downedSpriteRes)

        // Mission 1-8: Mid-Act Zord milestone with forced Red Dragon Thunder Zord (Dragon Form)
        val m8 = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_1_M8)!!
        assertTrue(m8.isStoryZordMission)
        assertEquals(EarthPrimeCampaignCatalog.RED_DRAGON_ZORD_ID, m8.forcedStoryZordId)
        assertEquals("dragon", m8.forcedStoryZordFormId)

        // Mission 1-9: Act Finale recovers Master Kaku, reveals Lost Galaxy Green, cuts to black on "What is Earth Prime?"
        val m9 = act1.missions.last()
        assertTrue(m9.isActFinale)
        val outro = m9.outroScene!!
        assertTrue(outro.panels.any { it.portraitKey == "lost_galaxy_green" && it.isTerraVentureComms })
        val lastPanel = outro.panels.last()
        assertTrue(lastPanel.isCutToBlack)
        assertTrue(lastPanel.dialogue.contains("What is Earth Prime?"))

        // Chronological unlock: fresh profile only has 1-1 Normal unlocked
        val freshProfile = PlayerProfile()
        assertTrue(EarthPrimeCampaignCatalog.isMissionUnlocked(freshProfile, m1))
        assertFalse(EarthPrimeCampaignCatalog.isMissionUnlocked(freshProfile, act1.missions[1]))
        assertFalse(EarthPrimeCampaignCatalog.isDifficultyUnlockedForMission(freshProfile, m1, StoryDifficulty.HARD))
        assertTrue(EarthPrimeCampaignCatalog.requiresForcedTrialRanger(freshProfile, m1))
        assertTrue(EarthPrimeCampaignCatalog.requiresForcedStoryZord(freshProfile, m8))

        // Clearing 1-1 Normal unlocks 1-2 Normal AND 1-1 Hard (never jumps to Expert)
        val afterM1Profile = freshProfile.copy(
            activityBestStars = mapOf(
                PerformanceRatingConfig.storyRecordKey(m1.id, StoryDifficulty.NORMAL) to 3L,
            ),
        )
        assertTrue(EarthPrimeCampaignCatalog.isMissionUnlocked(afterM1Profile, act1.missions[1]))
        assertFalse(EarthPrimeCampaignCatalog.isMissionUnlocked(afterM1Profile, act1.missions[2]))
        assertTrue(EarthPrimeCampaignCatalog.isDifficultyUnlockedForMission(afterM1Profile, m1, StoryDifficulty.HARD))
        assertFalse(EarthPrimeCampaignCatalog.isDifficultyUnlockedForMission(afterM1Profile, m1, StoryDifficulty.EXPERT))
    }

    // ---------------------------------------------------------------------
    // PART 7 & 8: ACT I COMPLETION -> DAIRANGER RED + RED DRAGON EVENT
    // ---------------------------------------------------------------------

    @Test
    fun dairangerRedAndRedDragonAreExcludedFromLootPodsAndUnlockStrictlyAtAct1Finale() = runTest {
        assertFalse(LootPodEligibilityPolicy.isRangerEligibleForLootPods(EarthPrimeCampaignCatalog.DAIRANGER_RED_ID))
        assertFalse(LootPodEligibilityPolicy.isZordShardEligibleForLootPods(EarthPrimeCampaignCatalog.RED_DRAGON_ZORD_ID))

        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized()
        val initialProfile = repo.observeProfile("local").first()!!
        val redDragonEvent = SpecialCampaignCatalog.findZordEventById(EarthPrimeCampaignCatalog.RED_DRAGON_EVENT_ID)!!

        // Before Act I completion: Dairanger Red locked & Red Dragon Event locked
        assertFalse(repo.observeOwnedRangers("local").first().any { it.rangerId == EarthPrimeCampaignCatalog.DAIRANGER_RED_ID && it.unlocked })
        assertFalse(SpecialCampaignCatalog.isZordEventUnlockedForProfile(redDragonEvent, initialProfile))

        // Clearing mid-act missions 1-1 and 1-8 MUST NOT grant permanent Dairanger Red or Red Dragon Event
        repo.recordBattleRewards(
            profile = repo.observeProfile("local").first()!!,
            coinsDelta = 150, crystalsDelta = 15, keysDelta = 1, passXpDelta = 60,
            alloysDelta = 2, coresDelta = 1, playerXpDelta = 50,
            shardTargetId = null, shardAmount = 0, isZordShard = false,
            isMissionVictory = true, isBattleVictory = true,
            missionId = EarthPrimeCampaignCatalog.ACT_1_M1, starsEarned = 5,
            performanceScore = 990,
        )
        repo.recordBattleRewards(
            profile = repo.observeProfile("local").first()!!,
            coinsDelta = 300, crystalsDelta = 30, keysDelta = 2, passXpDelta = 100,
            alloysDelta = 4, coresDelta = 2, playerXpDelta = 50,
            shardTargetId = null, shardAmount = 0, isZordShard = false,
            isMissionVictory = true, isBattleVictory = true,
            missionId = EarthPrimeCampaignCatalog.ACT_1_M8, starsEarned = 4,
            performanceScore = 920,
        )
        assertFalse(repo.observeOwnedRangers("local").first().any { it.rangerId == EarthPrimeCampaignCatalog.DAIRANGER_RED_ID && it.unlocked })
        assertFalse(SpecialCampaignCatalog.isZordEventUnlockedForProfile(redDragonEvent, repo.observeProfile("local").first()!!))

        // Clearing Act I Finale 1-9 permanently unlocks base Dairanger Red (Lv.1, 1★), Unrestricted Replay, & Red Dragon Event!
        repo.recordBattleRewards(
            profile = repo.observeProfile("local").first()!!,
            coinsDelta = 600, crystalsDelta = 75, keysDelta = 3, passXpDelta = 220,
            alloysDelta = 8, coresDelta = 6, playerXpDelta = 110,
            shardTargetId = null, shardAmount = 0, isZordShard = false,
            isMissionVictory = true, isBattleVictory = true,
            missionId = EarthPrimeCampaignCatalog.ACT_1_M9, starsEarned = 5,
            performanceScore = 995,
        )

        val postFinaleProfile = repo.observeProfile("local").first()!!
        val dairangerRed = repo.observeOwnedRangers("local").first().find { it.rangerId == EarthPrimeCampaignCatalog.DAIRANGER_RED_ID }
        assertNotNull("Dairanger Red must be permanently granted after Act I Finale", dairangerRed)
        assertTrue(dairangerRed!!.unlocked)
        assertEquals(1L, dairangerRed.level)
        assertEquals(1L, dairangerRed.stars)

        assertTrue(EarthPrimeCampaignCatalog.isActStoryCompleted(postFinaleProfile, EarthPrimeCampaignCatalog.ACT_1_ID))
        assertTrue(EarthPrimeCampaignCatalog.isUnrestrictedReplayUnlocked(postFinaleProfile, EarthPrimeCampaignCatalog.ACT_1_ID))
        assertTrue(SpecialCampaignCatalog.isZordEventUnlockedForProfile(redDragonEvent, postFinaleProfile))

        // Mastery remains optional and separate from Story Completion
        val snap = EarthPrimeCampaignCatalog.evaluateActProgress(postFinaleProfile, EarthPrimeCampaignCatalog.ACT_1_ID)
        assertTrue(snap.storyCompleted)
        assertFalse("Act I Mastery must remain optional until 75% stars & 4 challenges", snap.masteryUnlocked)
    }

    // ---------------------------------------------------------------------
    // PART 3 & 6: PROTECT MASTER KAKU (1-6) & CHALLENGE INDEPENDENCE
    // ---------------------------------------------------------------------

    @Test
    fun protectMasterKakuDeploysDownedAllyAwardsZeroStarsOnFallAndTracksHighHpChallenge() = runTest {
        val m6 = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_1_M6)!!.toMissionDef()
        val vm = CombatViewModel()
        vm.startMissionBattle(
            mission = m6,
            profile = PlayerProfile(),
            ownedRangers = emptyList(),
            ownedZords = emptyList(),
            difficulty = StoryDifficulty.NORMAL,
        )

        val state = vm.battleState.value!!
        assertNotNull("Mission 1-6 must spawn Master Kaku as a protected non-combat ally", state.protectedAlly)
        assertEquals(R.drawable.img_mentor_master_kaku_downed, state.protectedAlly!!.downedSpriteRes)
        assertEquals(1050, state.protectedAlly.maxHp)
        // Trial enforcement uses featured Dairanger Red on first playthrough
        assertEquals(1, state.allies.size)
        assertEquals(EarthPrimeCampaignCatalog.DAIRANGER_RED_ID, state.allies.first().id)
        assertTrue(state.allies.first().isTrialStoryUnit)

        // If Master Kaku dies, PerformanceRatingEngine strictly awards 0 stars
        val failedProtect = PerformanceRatingEngine.evaluateStoryMission(
            StoryScoringInput(
                victory = true,
                difficulty = StoryDifficulty.NORMAL,
                turnsTaken = 4,
                targetTurns = 6,
                survivingAllies = 1,
                totalAllies = 1,
                avgAllyHpPct = 0.9f,
                totalDamageDealt = 2000,
                totalEnemyMaxHp = 2000,
                isProtectObjective = true,
                protectedAllyHpPct = 0f,
                protectedAllyAlive = false,
            ),
        )
        assertEquals(0, failedProtect.stars)
        assertEquals(0, failedProtect.totalScore)

        // Protecting Master Kaku above 75% HP unlocks the dedicated Act Challenge; below 75% does NOT even if high stars
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized()
        repo.recordBattleRewards(
            profile = repo.observeProfile("local").first()!!,
            coinsDelta = 200, crystalsDelta = 20, keysDelta = 1, passXpDelta = 80,
            alloysDelta = 2, coresDelta = 2, playerXpDelta = 50,
            shardTargetId = null, shardAmount = 0, isZordShard = false,
            isMissionVictory = true, isBattleVictory = true,
            missionId = EarthPrimeCampaignCatalog.ACT_1_M6, starsEarned = 5,
            performanceScore = 980, protectedAllyHpPct = 0.60f,
        )
        val afterLowProtect = repo.observeProfile("local").first()!!
        assertFalse(EarthPrimeCampaignCatalog.CHALLENGE_ACT1_PROTECT_PERFECT in afterLowProtect.completedActChallenges)
        assertFalse(EarthPrimeCampaignCatalog.act1Challenges.first { it.id == EarthPrimeCampaignCatalog.CHALLENGE_ACT1_HARD_CLEAR }.isCompleted(afterLowProtect))

        repo.recordBattleRewards(
            profile = afterLowProtect,
            coinsDelta = 200, crystalsDelta = 20, keysDelta = 1, passXpDelta = 80,
            alloysDelta = 2, coresDelta = 2, playerXpDelta = 50,
            shardTargetId = null, shardAmount = 0, isZordShard = false,
            isMissionVictory = true, isBattleVictory = true,
            missionId = EarthPrimeCampaignCatalog.ACT_1_M6, starsEarned = 5,
            performanceScore = 995, protectedAllyHpPct = 0.85f,
        )
        assertTrue(EarthPrimeCampaignCatalog.CHALLENGE_ACT1_PROTECT_PERFECT in repo.observeProfile("local").first()!!.completedActChallenges)
    }

    // ---------------------------------------------------------------------
    // PART 4 & 5: FIVE-STAR RATING SYSTEM & EXPEDITION CONVERSION
    // ---------------------------------------------------------------------

    @Test
    fun fiveStarSystemAntiExploitMonotonicRecordsAndExpeditionConversionWorkCleanly() {
        val cleanInput = StoryScoringInput(
            activityType = ActivityRatingType.STORY_MISSION,
            victory = true,
            difficulty = StoryDifficulty.NORMAL,
            turnsTaken = 4,
            targetTurns = 6,
            survivingAllies = 3,
            totalAllies = 3,
            avgAllyHpPct = 0.92f,
            totalDamageDealt = 4000,
            totalEnemyMaxHp = 3500,
            tacticalActionsUsed = 6,
            totalPlayerActions = 6,
            statusOrAdvantageHits = 4,
            unitedOrZordUsed = true,
            modeChangeUsed = true,
        )
        val cleanNormal = PerformanceRatingEngine.evaluateStoryMission(cleanInput)
        assertEquals(5, cleanNormal.stars)
        assertTrue(cleanNormal.totalScore >= 970)

        // Same performance evaluated at Nightmare has stricter thresholds
        val nightmareEval = PerformanceRatingEngine.evaluateStoryMission(
            cleanInput.copy(
                difficulty = StoryDifficulty.NIGHTMARE,
                avgAllyHpPct = 0.80f,
                modeChangeUsed = false,
                tacticalActionsUsed = 3,
                totalPlayerActions = 6,
            ),
        )
        assertTrue("Nightmare threshold must require stricter execution than Normal", nightmareEval.stars < 5)

        // Defeat always gives 0 stars
        val defeat = PerformanceRatingEngine.evaluateStoryMission(cleanInput.copy(victory = false))
        assertEquals(0, defeat.stars)
        assertEquals(0, defeat.totalScore)

        // Anti-exploit stalling & repetitive basic spam penalizes efficiency/combat
        val stallExploit = PerformanceRatingEngine.evaluateStoryMission(
            cleanInput.copy(
                turnsTaken = 12,
                zeroDamageTurns = 6,
                consecutiveHealOrGuardTurns = 6,
                repetitiveBasicOnlyTurns = 8,
            ),
        )
        assertTrue(stallExploit.totalScore < cleanNormal.totalScore)
        assertTrue(stallExploit.antiExploitNotes.isNotEmpty())

        // Per-difficulty independence & monotonic best merge (never downgrades)
        val normalKey = PerformanceRatingConfig.storyRecordKey("act1_m1_arrival", StoryDifficulty.NORMAL)
        val hardKey = PerformanceRatingConfig.storyRecordKey("act1_m1_arrival", StoryDifficulty.HARD)
        val (s1, sc1) = PerformanceRatingEngine.mergeBestRecord(emptyMap(), emptyMap(), normalKey, 5, 990)
        val (s2, sc2) = PerformanceRatingEngine.mergeBestRecord(s1, sc1, normalKey, 2, 670)
        val (s3, sc3) = PerformanceRatingEngine.mergeBestRecord(s2, sc2, hardKey, 4, 940)
        assertEquals(5L, s3[normalKey])
        assertEquals(990L, sc3[normalKey])
        assertEquals(4L, s3[hardKey])
        assertEquals(940L, sc3[hardKey])

        // Expedition 5-star evaluation + backward-compatible legacy grade preservation
        val expedition = ExpeditionCatalog.allExpeditions.first()
        val expPreview = ExpeditionEngine.evaluateDeployment(
            expedition = expedition,
            difficulty = ExpeditionDifficulty.OVERDRIVE,
            rangerId = "mmpr_red",
            zordId = "zord_dino_megazord",
            ownedRangers = listOf(OwnedRanger("mmpr_red", unlocked = true, level = 80L, stars = 5L)),
            ownedZords = listOf(OwnedZord("zord_dino_megazord", unlocked = true, level = 80L, stars = 5L)),
            profile = PlayerProfile(expeditionLegacyGrades = mapOf("${expedition.id}__overdrive" to "S")),
        )
        assertTrue(expPreview.projectedStars in 1..5)
        assertTrue(expPreview.projectedScore in 0..1000)

        val lowBreakdown = PerformanceRatingEngine.evaluateExpedition(
            ExpeditionScoringInput(ExpeditionDifficulty.STANDARD, 0.35f, false, false, 1, 10),
        )
        assertTrue(lowBreakdown.stars in 1..2)
        // Legacy "S" grade in expeditionLegacyGrades never fabricates best stars in activityBestStars
        val legacyOnlyProfile = PlayerProfile(expeditionLegacyGrades = mapOf("${expedition.id}__standard" to "S"))
        assertNull(legacyOnlyProfile.activityBestStars[PerformanceRatingConfig.expeditionRecordKey(expedition.id, ExpeditionDifficulty.STANDARD)])
    }

    // ---------------------------------------------------------------------
    // PART 9 & 10: RED DRAGON THUNDER ZORD & IN-COMBAT ZORD MODE CHANGE
    // ---------------------------------------------------------------------

    @Test
    fun eligibleAlternateFormZordsTransformFreeTurnWhile19SingleFormZordsRemainUntransformable() = runTest {
        // 1. Red Dragon Thunder Zord exists with both Dragon and Warrior/Robot forms
        val redDragon = GameCatalog.getZord(EarthPrimeCampaignCatalog.RED_DRAGON_ZORD_ID)!!
        assertEquals("Red Dragon Thunder Zord", redDragon.name)
        val redDragonTx = ZordTransformationCatalog.specFor(redDragon.id)!!
        assertEquals(listOf("dragon", "robot"), redDragonTx.forms.map { it.formId })

        // 2. Exactly the 14 audited alternate-form Zords (including Torozord) support in-combat Mode Change
        assertEquals(
            setOf("zord_red_dragon_thunder", "zord_robo_racer", "zord_samurai_star", "zord_tor_shuttle", "zord_astro_megazord", "zord_condor_galactazord", "zord_stratoforce_megazord", "zord_max_solarzord", "zord_solaris_titan", "zord_mega_winger", "zord_white_tiger_megazord", "zord_artillatron", "zord_pyramidas", "zord_torozord"),
            ZordModeChangeCatalog.specsByZordId.keys,
        )

        // 3. Every one of the 17 single-form Zords remains strictly untransformable (no invented forms)
        assertEquals(17, ZordModeChangeCatalog.auditedSingleFormZordIds.size)
        ZordModeChangeCatalog.auditedSingleFormZordIds.forEach { zordId ->
            assertFalse("$zordId must NOT have Mode Change", ZordModeChangeCatalog.hasModeChange(zordId))
            assertNull("$zordId specFor must be null", ZordModeChangeCatalog.specFor(zordId))
        }

        // 4. Verify CombatViewModel.performModeChange() for eligible Zords at 100% charge
        val vm = CombatViewModel()
        val m8 = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_1_M8)!!.toMissionDef()
        listOf(
            Triple("zord_red_dragon_thunder", "dragon", "robot"),
            Triple("zord_robo_racer", "cruiser", "battle"),
            Triple("zord_samurai_star", "chopper", "battle"),
            Triple("zord_tor_shuttle", "carrier", "battle"),
            Triple("zord_max_solarzord", "vehicle", "warrior"),
        ).forEach { (zordId, baseForm, altForm) ->
            vm.startMissionBattle(
                mission = m8.copy(forcedStoryZordId = zordId, forcedStoryZordFormId = baseForm),
                profile = PlayerProfile(),
                ownedRangers = emptyList(),
                ownedZords = listOf(OwnedZord(zordId, unlocked = true, level = 20L, stars = 3L, selectedFormId = baseForm)),
                difficulty = StoryDifficulty.NORMAL,
            )
            // Inject 100% modeChangeCharge on active Zord unit and invoke performModeChange()
            val stateField = CombatViewModel::class.java.getDeclaredField("_battleState").apply { isAccessible = true }
            @Suppress("UNCHECKED_CAST")
            val flow = stateField.get(vm) as MutableStateFlow<BattleState?>
            val pre = flow.value!!
            val zordUnit: CombatUnit = pre.allies.first()
            if (zordId == "zord_tor_shuttle" || zordId == "zord_max_solarzord") {
                assertFalse("$zordId base mode must follow 3-move Zord rules", zordUnit.isMegazord)
                assertEquals(80, zordUnit.maxEp)
                assertEquals(3, zordUnit.zordMoves.size)
            }
            flow.value = pre.copy(allies = listOf(zordUnit.copy(modeChangeCharge = 100)))

            vm.performModeChange()
            advanceUntilIdle()

            val post = vm.battleState.value!!
            val transformed = post.allies.first()
            if (zordId == "zord_tor_shuttle" || zordId == "zord_max_solarzord") {
                assertTrue("$zordId transformed mode must switch to 4-move Megazord rules", transformed.isMegazord)
                assertEquals(120, transformed.maxEp)
                assertEquals(4, transformed.zordMoves.size)
                assertEquals(3, transformed.allowedClassifications.size)
            }
            assertEquals(altForm, transformed.zordFormId)
            assertTrue(transformed.isModeChanged)
            assertEquals(0, transformed.modeChangeCharge)
            assertTrue("Zord Mode Change must be free-turn and keep isPlayerTurn true", post.isPlayerTurn)
            assertNotEquals(
                ZordCombatReworkCatalog.profileFor(zordId).moves.map { it.name },
                transformed.zordMoves.map { it.name },
            )
        }
    }

    @Test
    fun allGalactabeastsBeginBattlesInBeastFormUniquely() = runTest {
        assertEquals(
            setOf("zord_condor_galactazord", "zord_stratoforce_megazord"),
            ZordTransformationCatalog.galactabeastZordIds,
        )
        assertEquals("beast", ZordTransformationCatalog.battleStartFormIdFor("zord_condor_galactazord", "zord"))
        assertEquals("beast", ZordTransformationCatalog.battleStartFormIdFor("zord_stratoforce_megazord", "megazord"))
        assertEquals("beast", ZordTransformationCatalog.battleStartFormIdFor("zord_stratoforce_megazord", "aircraft"))
        assertEquals("dragon", ZordTransformationCatalog.battleStartFormIdFor("zord_red_dragon_thunder", "dragon"))
        assertEquals("robot", ZordTransformationCatalog.battleStartFormIdFor("zord_red_dragon_thunder", "robot"))
        assertEquals("megaship", ZordTransformationCatalog.battleStartFormIdFor("zord_astro_megazord", "megaship"))

        val vm = CombatViewModel()
        val stateField = CombatViewModel::class.java.getDeclaredField("_battleState").apply { isAccessible = true }
        val m8 = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_1_M8)!!.toMissionDef()

        // 1. Condor Galactabeast starts in "beast" even when Hangar & mission selection specify "zord"
        vm.startMissionBattle(
            mission = m8.copy(forcedStoryZordId = "zord_condor_galactazord", forcedStoryZordFormId = "zord"),
            profile = PlayerProfile(activeZordId = "zord_condor_galactazord"),
            ownedRangers = emptyList(),
            ownedZords = listOf(OwnedZord("zord_condor_galactazord", unlocked = true, level = 20L, stars = 3L, selectedFormId = "zord")),
            difficulty = StoryDifficulty.NORMAL,
        )
        @Suppress("UNCHECKED_CAST")
        val stateFlow = stateField.get(vm) as MutableStateFlow<BattleState?>
        val condorStart = stateFlow.value!!.allies.first()
        assertEquals("beast", condorStart.zordFormId)
        assertFalse("Galactabeast must start battle with isModeChanged=false in Beast Form", condorStart.isModeChanged)
        assertEquals(
            listOf("Golden Wing Swoop", "Galactic Condor Talon Shred", "Emerald Sky Tempest"),
            condorStart.zordMoves.map { it.name },
        )

        stateFlow.value = stateFlow.value!!.copy(allies = listOf(condorStart.copy(modeChangeCharge = 100)))
        vm.performModeChange()
        advanceUntilIdle()
        val condorTransformed = vm.battleState.value!!.allies.first()
        assertEquals("zord", condorTransformed.zordFormId)
        assertTrue(condorTransformed.isModeChanged)

        // 2. Stratoforce (Phoenix Galactabeast) starts in "beast" even when selectedFormId is "megazord" or "aircraft"
        listOf("megazord", "aircraft").forEach { hangarForm ->
            vm.startMissionBattle(
                mission = m8.copy(forcedStoryZordId = "zord_stratoforce_megazord", forcedStoryZordFormId = hangarForm),
                profile = PlayerProfile(activeZordId = "zord_stratoforce_megazord"),
                ownedRangers = emptyList(),
                ownedZords = listOf(OwnedZord("zord_stratoforce_megazord", unlocked = true, level = 20L, stars = 3L, selectedFormId = hangarForm)),
                difficulty = StoryDifficulty.NORMAL,
            )
            val stratoStart = vm.battleState.value!!.allies.first()
            assertEquals("beast", stratoStart.zordFormId)
            assertFalse("Phoenix Galactabeast must start battle with isModeChanged=false", stratoStart.isModeChanged)
            assertFalse("Phoenix Galactabeast 3-move form is not a 4-move Megazord deck yet", stratoStart.isMegazord)
            assertEquals(80, stratoStart.maxEp)
            assertEquals(
                listOf("Sapphire Wing Gale", "Solar Chest Furnace Beam", "Phoenix Galactabeast Supernova!"),
                stratoStart.zordMoves.map { it.name },
            )

            stateFlow.value = vm.battleState.value!!.copy(allies = listOf(stratoStart.copy(modeChangeCharge = 100)))
            vm.performModeChange()
            advanceUntilIdle()
            val stratoMegazord = vm.battleState.value!!.allies.first()
            assertEquals("megazord", stratoMegazord.zordFormId)
            assertTrue(stratoMegazord.isModeChanged)
            assertTrue(stratoMegazord.isMegazord)
            assertEquals(120, stratoMegazord.maxEp)
            assertEquals(4, stratoMegazord.zordMoves.size)
        }

        // 3. Multi-Zord ACT_2_M10: Condor & Stratoforce start in "beast", while Red Dragon keeps non-beast "dragon"
        val m10 = EarthPrimeCampaignCatalog.missionById(EarthPrimeCampaignCatalog.ACT_2_M10)!!.toMissionDef()
        val multiProfile = PlayerProfile(
            activeZordId = "zord_condor_galactazord",
            multiZordIds = listOf("zord_condor_galactazord", "zord_red_dragon_thunder", "zord_stratoforce_megazord"),
        )
        val multiOwned = listOf(
            OwnedZord("zord_condor_galactazord", unlocked = true, level = 20L, stars = 3L, selectedFormId = "zord"),
            OwnedZord("zord_red_dragon_thunder", unlocked = true, level = 20L, stars = 3L, selectedFormId = "dragon"),
            OwnedZord("zord_stratoforce_megazord", unlocked = true, level = 20L, stars = 3L, selectedFormId = "megazord"),
        )
        vm.startMissionBattle(
            mission = m10,
            profile = multiProfile,
            ownedRangers = emptyList(),
            ownedZords = multiOwned,
            difficulty = StoryDifficulty.NORMAL,
        )
        val deployedById = vm.battleState.value!!.allies.associateBy { it.id }
        assertEquals("beast", deployedById.getValue("zord_condor_galactazord").zordFormId)
        assertEquals("dragon", deployedById.getValue("zord_red_dragon_thunder").zordFormId)
        assertEquals("beast", deployedById.getValue("zord_stratoforce_megazord").zordFormId)
    }

    @Test
    fun captainMitchellMasterSanctuaryUnlocksMaxSolarzordAndTitaniumRangerEndToEnd() = runTest {
        assertEquals(PairingStatus.CONFIRMED, MasterId.CAPTAIN_MITCHELL.pairingStatus)
        val mitchellRewards = TerraVentureCatalog.rewardsByMaster[MasterId.CAPTAIN_MITCHELL].orEmpty()
        assertEquals("wpn_titanium_laser", mitchellRewards.first { it.requiredLevel == 40 }.targetId)
        assertEquals("zord_max_solarzord", mitchellRewards.first { it.requiredLevel == 80 }.targetId)
        assertEquals("ranger_titanium", mitchellRewards.first { it.requiredLevel == 100 && !it.isLegacy }.targetId)

        // Master-exclusive: Titanium Ranger & Max Solarzord never appear in Loot Pods and map to Captain Mitchell
        assertFalse(LootPodEligibilityPolicy.isRangerEligibleForLootPods("ranger_titanium"))
        assertTrue("zord_max_solarzord" in LootPodEligibilityPolicy.excludedEventZordIds)
        val rangerSource = TerraVentureCatalog.exclusiveMasterSourceForRanger("ranger_titanium")
        val zordSource = TerraVentureCatalog.exclusiveMasterSourceForZord("zord_max_solarzord")
        assertNotNull(rangerSource)
        assertNotNull(zordSource)
        assertEquals(MasterId.CAPTAIN_MITCHELL, rangerSource!!.master)
        assertEquals(100, rangerSource.reward.requiredLevel)
        assertEquals(MasterId.CAPTAIN_MITCHELL, zordSource!!.master)
        assertEquals(80, zordSource.reward.requiredLevel)

        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Locked Master-exclusives cannot be unlocked early via shard unlock paths
        val lockedTitanium = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.rangerId == "ranger_titanium" }
        val lockedSolarzord = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.zordId == "zord_max_solarzord" }
        assertTrue(repo.unlockOrStarUpRanger(profile, lockedTitanium.copy(shards = 50L), unlockShardsCost = 20).isFailure)
        assertTrue(repo.unlockOrUpgradeZord(profile, lockedSolarzord.copy(shards = 50L), unlockShardsCost = 25, mode = "unlock").isFailure)

        // Claiming Lv.80 & Lv.100 without reaching level is rejected
        assertTrue(repo.claimMasterReward(profile, MasterId.CAPTAIN_MITCHELL.id, "mitchell_rew_lv8").isFailure)
        assertTrue(repo.claimMasterReward(profile, MasterId.CAPTAIN_MITCHELL.id, "mitchell_rew_lv10").isFailure)

        // Commit to Captain Mitchell and level to 100 via real Battle Tower XP progression
        assertTrue(repo.commitMaster(profile, MasterId.CAPTAIN_MITCHELL.id).isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        // Unmet challenges must be rejected before requirements are met
        val firstMitchellChallenge = TerraVentureCatalog.challenges.first { it.masterId == MasterId.CAPTAIN_MITCHELL }
        assertTrue(repo.completeMasterChallenge(profile, MasterId.CAPTAIN_MITCHELL.id, firstMitchellChallenge.id).isFailure)

        var safety = 0
        while (((profile.masterLevels[MasterId.CAPTAIN_MITCHELL.id] ?: 0L).toInt() < 100) && safety < 1250) {
            assertTrue(
                repo.recordBattleTowerOutcome(
                    profile = profile,
                    towerId = com.example.model.BattleTowerId.EXPERT_LORD_ZEDD,
                    floor = 10 + (safety % 40),
                    victory = true,
                    usedModifierIds = listOf("mod_1", "mod_2", "mod_3"),
                    hiddenZordTriggered = true,
                    hiddenZordDefeated = true,
                ).isSuccess,
            )
            profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
            safety++
        }
        assertTrue((profile.masterLevels[MasterId.CAPTAIN_MITCHELL.id] ?: 0L).toInt() >= 100)

        // Claim Lv.25, Lv.55, Lv.85 Mastered Weapons, Lv.40 Titanium Laser Blueprint, Lv.80 Max Solarzord, Lv.90 Unique VFX & Lv.100 Titanium Ranger rewards
        assertTrue(repo.claimMasterReward(profile, MasterId.CAPTAIN_MITCHELL.id, "mitchell_rew_lv25_mastered_1").isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(repo.claimMasterReward(profile, MasterId.CAPTAIN_MITCHELL.id, "mitchell_rew_lv4").isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue("wpn_titanium_laser" in profile.unlockedCosmeticIds)
        assertTrue(repo.claimMasterReward(profile, MasterId.CAPTAIN_MITCHELL.id, "mitchell_rew_lv55_mastered_2").isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(repo.claimMasterReward(profile, MasterId.CAPTAIN_MITCHELL.id, "mitchell_rew_lv8").isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(repo.claimMasterReward(profile, MasterId.CAPTAIN_MITCHELL.id, "mitchell_rew_lv85_mastered_3").isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(repo.claimMasterReward(profile, MasterId.CAPTAIN_MITCHELL.id, "mitchell_rew_lv90_vfx").isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(repo.claimMasterReward(profile, MasterId.CAPTAIN_MITCHELL.id, "mitchell_rew_lv10").isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        assertTrue("weapon_mastered_mitchell_spd_red" in profile.unlockedMachineWeaponIds)
        assertTrue("weapon_mastered_mitchell_turbo_blue_centurion" in profile.unlockedMachineWeaponIds)
        assertTrue("weapon_mastered_mitchell_ranger_titanium" in profile.unlockedMachineWeaponIds)
        assertTrue("vfx_master_mitchell_lightspeed_siren" in profile.unlockedCosmeticIds)

        val ownedSolarzord = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.zordId == "zord_max_solarzord" }
        assertTrue("Claiming Mitchell Lv.80 must unlock Max Solarzord", ownedSolarzord.unlocked)
        assertTrue("Claiming Mitchell Lv.80 must grant >= 25 shards", ownedSolarzord.shards >= 25L)

        val ownedTitanium = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.rangerId == "ranger_titanium" }
        assertTrue("Claiming Mitchell Lv.100 must unlock Titanium Ranger", ownedTitanium.unlocked)
        assertTrue("Claiming Mitchell Lv.100 must grant >= 20 shards", ownedTitanium.shards >= 20L)
        assertTrue("Claimed Titanium Laser Blueprint must empower weaponRank >= 2", ownedTitanium.weaponRank >= 2L)
    }

    // ---------------------------------------------------------------------
    // SUPER DINO MODE SPRITE LOCK & TRANSPARENCY AUDIT (ALL 4 DINO THUNDER)
    // ---------------------------------------------------------------------

    @Test
    fun allFourSuperDinoModeSpritesAreApprovedLockedTransparentOptionBPngs() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        ApprovedRangerBitmapStore.init(context)

        val superDinoSuits = listOf(
            "dino_red" to "suit_dino_red_super",
            "dino_black" to "suit_dino_black_super",
            "dino_yellow" to "suit_dino_yellow_super",
            "dino_white" to "suit_dino_white_super",
        )

        superDinoSuits.forEach { (rangerId, suitId) ->
            val suitSpec = OverhaulPipelineCatalog.resolveForSuitForm(suitId)
            assertNotNull("Missing locked Super Dino Mode spec for $suitId", suitSpec)
            assertEquals(rangerId, suitSpec!!.rangerId)
            assertEquals(OverhaulAssetStage.APPROVED_LOCKED_PNG, suitSpec.stage)

            val resolvedArtwork = ApprovedRangerArtworkRegistry.resolveForRanger(rangerId, suitId)
            assertNotNull(resolvedArtwork)
            assertNotNull(ApprovedRangerBitmapStore.loadDrawable(resolvedArtwork!!.spriteDrawableRes))

            val png = context.resources.openRawResource(resolvedArtwork.spriteDrawableRes).use {
                ImageIO.read(it)
            }
            assertNotNull(png)
            assertEquals(1024, png.width)
            assertEquals(1024, png.height)
            assertTrue(png.colorModel.hasAlpha())
            assertEquals(0, (png.getRGB(0, 0) ushr 24) and 0xFF)
            assertEquals(0, (png.getRGB(1023, 1023) ushr 24) and 0xFF)

            val visual = Hd2dRangerRegistry.resolve(rangerId, suitFormId = suitId)
            assertEquals(suitId, visual.suitFormId)
        }
    }
}
