package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.data.PvEBattleRewardTransactionEngine
import com.example.model.ActivityRatingType
import com.example.model.CampaignCatalog
import com.example.model.ColorCrystalTrialCatalog
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.EventClockTimeSource
import com.example.model.EventRotationCatalog
import com.example.model.GemColor
import com.example.model.GemTier
import com.example.model.MaterialFarmingCatalog
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PerformanceRatingConfig
import com.example.model.PerformanceRatingEngine
import com.example.model.PlayerProfile
import com.example.model.ServerControlledEventClock
import com.example.model.SpecialCampaignCatalog
import com.example.model.StoryDifficulty
import com.example.ui.screens.CharacterEventCampaignCard
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.ZordEventCampaignCard
import com.example.ui.screens.computeHomeActivitySummary
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.CombatViewModel
import com.example.viewmodel.GameDashboardData
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EventFiveStarAndWeeklyRotationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class FakeClockSource(
        var wallMs: Long,
        var monoMs: Long,
    ) : EventClockTimeSource {
        override fun wallClockEpochMs(): Long = wallMs
        override fun monotonicElapsedMs(): Long = monoMs
    }

    @Before
    fun setUp() {
        ServerControlledEventClock.resetForTesting()
    }

    @After
    fun tearDown() {
        ServerControlledEventClock.resetForTesting()
    }

    private fun buildDashboardData(
        profile: PlayerProfile = PlayerProfile(
            userId = OfflineGameRepository.OFFLINE_USER_ID,
            callsign = "TestRanger",
            powerCoins = 5000L,
            morphinCrystals = 200L,
            completedCampaignActs = listOf(
                EarthPrimeCampaignCatalog.ACT_1_ID,
                EarthPrimeCampaignCatalog.ACT_2_ID,
            ),
        ),
        rangers: List<OwnedRanger> = emptyList(),
        zords: List<OwnedZord> = emptyList(),
    ): GameDashboardData = GameDashboardData(
        profile = profile,
        rangers = rangers,
        zords = zords,
        pvpOpponents = emptyList(),
        pvpLogs = emptyList(),
        publicClans = emptyList(),
        activeClan = null,
        clanMessages = emptyList(),
        leaderboardEntries = emptyList(),
        isOfflineMode = true,
    )

    @Test
    fun allEventChaptersUseFiveStarsPerStageWhileClassicStoryRemainsThreeStarsPerStage() {
        CampaignCatalog.chapters.forEach { chapter ->
            assertEquals("Classic story ${chapter.id} stays 3★ per stage", 3, chapter.starsPerStage)
            assertEquals(chapter.missions.size * 3, chapter.maxStars)
            chapter.missions.forEach { mission ->
                assertEquals(3, CampaignCatalog.maxStarsForMission(mission.id))
            }
        }

        SpecialCampaignCatalog.eventCampaigns.forEach { event ->
            assertEquals("Event ${event.id} must use 5★ per stage", 5, event.chapter.starsPerStage)
            assertEquals(event.chapter.missions.size * 5, event.chapter.maxStars)
            event.chapter.missions.forEach { mission ->
                assertEquals(5, CampaignCatalog.maxStarsForMission(mission.id))
            }
        }
        assertEquals(30, SpecialCampaignCatalog.magnaDefenderEvent.chapter.maxStars)

        SpecialCampaignCatalog.zordEventCampaigns.forEach { zEvent ->
            assertEquals("Zord event ${zEvent.id} must use 5★ per stage", 5, zEvent.chapter.starsPerStage)
            assertEquals(zEvent.chapter.missions.size * 5, zEvent.chapter.maxStars)
            zEvent.chapter.missions.forEach { mission ->
                assertEquals(5, CampaignCatalog.maxStarsForMission(mission.id))
            }
        }
    }

    @Test
    fun offlineRepoAndTransactionalEnginePersistFiveStarsOnEventClearsWithoutDuplicatingFirstThreeStarBonus() = runTest {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val eventMission = SpecialCampaignCatalog.inSpaceSilverEvent.chapter.missions.first()

        // 1. OfflineGameRepository: First victory with 4★ grants base + first 3★+ mastery bonus once
        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val initialCoins = profile.powerCoins
        val res4 = repo.recordBattleRewards(
            profile = profile,
            coinsDelta = eventMission.rewardCoins,
            crystalsDelta = eventMission.rewardCrystals,
            keysDelta = eventMission.rewardKeys,
            passXpDelta = eventMission.rewardPassXp,
            alloysDelta = eventMission.rewardAlloys,
            coresDelta = 0,
            playerXpDelta = 110,
            shardTargetId = null,
            shardAmount = 0,
            isZordShard = false,
            isMissionVictory = true,
            isBattleVictory = true,
            missionId = eventMission.id,
            starsEarned = 4,
            performanceScore = 925,
            battleInstanceId = "evt_4star_1",
        )
        assertTrue(res4.isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(4L, profile.missionStars[eventMission.id])
        assertEquals(4L, profile.activityBestStars[PerformanceRatingConfig.storyRecordKey(eventMission.id, StoryDifficulty.NORMAL)])
        assertEquals(925L, profile.activityBestScores[PerformanceRatingConfig.storyRecordKey(eventMission.id, StoryDifficulty.NORMAL)])
        assertEquals(
            initialCoins + eventMission.rewardCoins + eventMission.firstThreeStarCoins,
            profile.powerCoins,
        )

        // Replay improving to 5★ must NOT duplicate first 3★+ bonus
        val coinsBefore5 = profile.powerCoins
        val res5 = repo.recordBattleRewards(
            profile = profile,
            coinsDelta = eventMission.rewardCoins,
            crystalsDelta = eventMission.rewardCrystals,
            keysDelta = eventMission.rewardKeys,
            passXpDelta = eventMission.rewardPassXp,
            alloysDelta = eventMission.rewardAlloys,
            coresDelta = 0,
            playerXpDelta = 110,
            shardTargetId = null,
            shardAmount = 0,
            isZordShard = false,
            isMissionVictory = true,
            isBattleVictory = true,
            missionId = eventMission.id,
            starsEarned = 5,
            performanceScore = 985,
            battleInstanceId = "evt_5star_2",
        )
        assertTrue(res5.isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(5L, profile.missionStars[eventMission.id])
        assertEquals(5L, profile.activityBestStars[PerformanceRatingConfig.storyRecordKey(eventMission.id, StoryDifficulty.NORMAL)])
        assertEquals(coinsBefore5 + eventMission.rewardCoins, profile.powerCoins)

        // 2. PvEBattleRewardTransactionEngine parity: 5★ for Event mission, 3★ cap for Classic Story, 0 missionStars for Daily Farm
        val emptyProfile = PlayerProfile(userId = "u_cloud")
        val planEvent = PvEBattleRewardTransactionEngine.computeMissionBattleReward(
            uid = "u_cloud",
            liveProfile = emptyProfile,
            existingRangers = emptyMap(),
            existingZords = emptyMap(),
            req = PvEBattleRewardTransactionEngine.MissionRewardRequest(
                battleInstanceId = "cloud_evt_1",
                missionId = eventMission.id,
                starsEarned = 5,
                performanceScore = 980,
                coinsDelta = 100,
                crystalsDelta = 10,
                keysDelta = 1,
                passXpDelta = 50,
                alloysDelta = 1,
                coresDelta = 0,
                playerXpDelta = 100,
                shardTargetId = null,
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = true,
                isBattleVictory = true,
                gemColor = null,
                gemTier = null,
                gemAmount = 0,
                bonusLowerTierGemAmount = 0,
                storyDifficulty = StoryDifficulty.NORMAL,
                gridCredsDelta = 0,
                materialXDelta = 0,
                materialYDelta = 0,
                materialZDelta = 0,
                protectedAllyHpPct = null,
                usedModeChange = false,
                secondaryShardTargetId = null,
                secondaryShardAmount = 0,
                secondaryIsZordShard = false,
            ),
        )
        assertTrue(planEvent is PvEBattleRewardTransactionEngine.TransactionalRewardPlan.Apply<*>)
        val appliedEvent = planEvent as PvEBattleRewardTransactionEngine.TransactionalRewardPlan.Apply<*>
        assertEquals(5L, appliedEvent.nextProfile.missionStars[eventMission.id])
        assertEquals(
            emptyProfile.powerCoins + 100L + eventMission.firstThreeStarCoins,
            appliedEvent.nextProfile.powerCoins,
        )

        val classicMissionId = CampaignCatalog.chapters.first().missions.first().id
        val planClassic = PvEBattleRewardTransactionEngine.computeMissionBattleReward(
            uid = "u_cloud",
            liveProfile = emptyProfile,
            existingRangers = emptyMap(),
            existingZords = emptyMap(),
            req = PvEBattleRewardTransactionEngine.MissionRewardRequest(
                battleInstanceId = "cloud_story_1",
                missionId = classicMissionId,
                starsEarned = 5,
                performanceScore = 980,
                coinsDelta = 50,
                crystalsDelta = 5,
                keysDelta = 0,
                passXpDelta = 20,
                alloysDelta = 0,
                coresDelta = 0,
                playerXpDelta = 50,
                shardTargetId = null,
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = true,
                isBattleVictory = true,
                gemColor = null,
                gemTier = null,
                gemAmount = 0,
                bonusLowerTierGemAmount = 0,
                storyDifficulty = StoryDifficulty.NORMAL,
                gridCredsDelta = 0,
                materialXDelta = 0,
                materialYDelta = 0,
                materialZDelta = 0,
                protectedAllyHpPct = null,
                usedModeChange = false,
                secondaryShardTargetId = null,
                secondaryShardAmount = 0,
                secondaryIsZordShard = false,
            ),
        ) as PvEBattleRewardTransactionEngine.TransactionalRewardPlan.Apply<*>
        assertEquals(3L, planClassic.nextProfile.missionStars[classicMissionId])

        val dailyTrialId = ColorCrystalTrialCatalog.allTrials.first().missionDef.id
        val planDaily = PvEBattleRewardTransactionEngine.computeMissionBattleReward(
            uid = "u_cloud",
            liveProfile = emptyProfile,
            existingRangers = emptyMap(),
            existingZords = emptyMap(),
            req = PvEBattleRewardTransactionEngine.MissionRewardRequest(
                battleInstanceId = "cloud_daily_1",
                missionId = dailyTrialId,
                starsEarned = 5,
                performanceScore = 990,
                coinsDelta = 100,
                crystalsDelta = 0,
                keysDelta = 0,
                passXpDelta = 20,
                alloysDelta = 0,
                coresDelta = 0,
                playerXpDelta = 40,
                shardTargetId = null,
                shardAmount = 0,
                isZordShard = false,
                gemColor = GemColor.RED,
                gemTier = GemTier.SMALL,
                gemAmount = 2,
                bonusLowerTierGemAmount = 0,
                storyDifficulty = StoryDifficulty.NORMAL,
                gridCredsDelta = 0,
                materialXDelta = 0,
                materialYDelta = 0,
                materialZDelta = 0,
                protectedAllyHpPct = null,
                usedModeChange = false,
                secondaryShardTargetId = null,
                secondaryShardAmount = 0,
                secondaryIsZordShard = false,
                isMissionVictory = true,
                isBattleVictory = true,
            ),
        ) as PvEBattleRewardTransactionEngine.TransactionalRewardPlan.Apply<*>
        assertFalse(planDaily.nextProfile.missionStars.containsKey(dailyTrialId))
        assertEquals(1L, planDaily.nextProfile.dailyCrystalTrialRuns[dailyTrialId])
    }

    @Test
    fun combatViewModelEvaluatesEventsAsEventRatingTypesWithFiveStarOutput() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val finishBattleMethod = CombatViewModel::class.java
                .getDeclaredMethod("finishBattle", Boolean::class.javaPrimitiveType)
                .apply { isAccessible = true }
            val stateField = CombatViewModel::class.java
                .getDeclaredField("_battleState")
                .apply { isAccessible = true }

            val vmLimited = CombatViewModel()
            val limitedMission = SpecialCampaignCatalog.inSpaceSilverEvent.chapter.missions.first().toMissionDef()
            vmLimited.startMissionBattle(
                mission = limitedMission,
                profile = PlayerProfile(),
                ownedRangers = emptyList(),
                ownedZords = emptyList(),
                difficulty = StoryDifficulty.NORMAL,
            )
            @Suppress("UNCHECKED_CAST")
            val limitedFlow = stateField.get(vmLimited) as MutableStateFlow<com.example.combat.BattleState?>
            val s0 = vmLimited.battleState.value!!
            limitedFlow.value = s0.copy(
                enemies = s0.enemies.map { it.copy(hp = 0) },
                turnNumber = 4,
            )
            finishBattleMethod.invoke(vmLimited, true)
            advanceUntilIdle()

            val result = vmLimited.battleState.value?.result
            assertNotNull("Battle victory must produce result summary", result)
            assertTrue(result!!.victory)
            assertEquals(ActivityRatingType.LIMITED_EVENT, result.performanceBreakdown?.activityType)
            assertTrue("Event stars earned must be 1..5", result.starsEarned in 1..5)

            // Permanent Post-Act Zord event assigns PERMANENT_EVENT
            val vmPerm = CombatViewModel()
            val permMission = SpecialCampaignCatalog.redDragonThunderZordEvent.chapter.missions.first().toMissionDef()
            vmPerm.startMissionBattle(
                mission = permMission,
                profile = PlayerProfile(),
                ownedRangers = emptyList(),
                ownedZords = emptyList(),
                difficulty = StoryDifficulty.NORMAL,
            )
            @Suppress("UNCHECKED_CAST")
            val permFlow = stateField.get(vmPerm) as MutableStateFlow<com.example.combat.BattleState?>
            val sPerm = vmPerm.battleState.value!!
            permFlow.value = sPerm.copy(
                enemies = sPerm.enemies.map { it.copy(hp = 0) },
                turnNumber = 4,
            )
            finishBattleMethod.invoke(vmPerm, true)
            advanceUntilIdle()
            val permResult = vmPerm.battleState.value?.result
            assertNotNull("Permanent event victory must produce result summary", permResult)
            assertEquals(ActivityRatingType.PERMANENT_EVENT, permResult!!.performanceBreakdown?.activityType)
            assertTrue("Permanent event stars earned must be 1..5", permResult.starsEarned in 1..5)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun homeActivitySummaryReflectsActualFiveStarEventTotals() {
        val silverM1 = SpecialCampaignCatalog.inSpaceSilverEvent.chapter.missions[0]
        val falconM1 = SpecialCampaignCatalog.whiteFalconZordEvent.chapter.missions[0]
        val profile = PlayerProfile(
            missionStars = mapOf(
                silverM1.id to 5L,
                falconM1.id to 4L,
            ),
        )
        val summary = computeHomeActivitySummary(
            profile = profile,
            rangers = emptyList(),
            passClaimableCount = 0,
        )
        assertEquals(9, summary.eventStarsTotal)
    }

    @Test
    fun weeklyRotationHasTwoValidActiveSlotsCyclesDeterministicAndNeverIncludesPermanentEvents() {
        val mondayEpoch = EventRotationCatalog.EPOCH_MONDAY_ANCHOR_MS + 100L * EventRotationCatalog.WEEK_DURATION_MS
        val seenCharIds = mutableSetOf<String>()
        val seenZordIds = mutableSetOf<String>()

        var prevWeek = EventRotationCatalog.activeRotationFor(epochMs = mondayEpoch, isServerControlled = true)
        assertEquals(2, prevWeek.activeRotatingSlotCount)
        assertEquals(2, prevWeek.permanentZordEvents.size)
        seenCharIds += prevWeek.characterEvent.id
        seenZordIds += prevWeek.zordEvent.id

        for (w in 1..15) {
            val nextEpoch = mondayEpoch + w * EventRotationCatalog.WEEK_DURATION_MS + 1_000L
            val current = EventRotationCatalog.activeRotationFor(epochMs = nextEpoch, isServerControlled = true)
            assertEquals(2, current.activeRotatingSlotCount)
            assertFalse(current.characterEvent.id.isBlank())
            assertFalse(current.zordEvent.id.isBlank())
            assertFalse(
                "Permanent Post-Act Red Dragon must never occupy rotating Zord slot",
                current.zordEvent.id == SpecialCampaignCatalog.RED_DRAGON_CAMPAIGN_ID,
            )
            assertFalse(
                "Permanent Post-Act Condor Galactabeast must never occupy rotating Zord slot",
                current.zordEvent.id == SpecialCampaignCatalog.CONDOR_GALACTAZORD_CAMPAIGN_ID,
            )
            assertNotEquals("Both Character slot must rotate on Monday UTC reset", prevWeek.characterEvent.id, current.characterEvent.id)
            assertNotEquals("Both Zord slot must rotate on Monday UTC reset", prevWeek.zordEvent.id, current.zordEvent.id)
            seenCharIds += current.characterEvent.id
            seenZordIds += current.zordEvent.id
            prevWeek = current
        }

        assertEquals(SpecialCampaignCatalog.eventCampaigns.map { it.id }.toSet(), seenCharIds)
        assertEquals(EventRotationCatalog.rotatingZordEvents.map { it.id }.toSet(), seenZordIds)
    }

    @Test
    fun serverControlledEventClockIsImmuneToDeviceWallClockSpoofing() {
        val baseServerEpoch = EventRotationCatalog.EPOCH_MONDAY_ANCHOR_MS + 500L * EventRotationCatalog.WEEK_DURATION_MS + 3_600_000L
        val clock = FakeClockSource(wallMs = baseServerEpoch, monoMs = 1_000L)
        ServerControlledEventClock.installTimeSourceForTesting(clock)

        ServerControlledEventClock.recordServerEpochMs(baseServerEpoch)
        val initialRotation = EventRotationCatalog.activeRotationFor()
        assertTrue(initialRotation.isServerControlled)

        // Tamper device wall clock +4 weeks into the future AND -10 weeks into the past: active rotation MUST NOT move
        clock.wallMs = baseServerEpoch + 4L * EventRotationCatalog.WEEK_DURATION_MS
        clock.monoMs = 60_000L
        val afterForwardSpoof = EventRotationCatalog.activeRotationFor()
        assertEquals(initialRotation.weekIndex, afterForwardSpoof.weekIndex)
        assertEquals(initialRotation.characterEvent.id, afterForwardSpoof.characterEvent.id)
        assertEquals(initialRotation.zordEvent.id, afterForwardSpoof.zordEvent.id)

        clock.wallMs = baseServerEpoch - 10L * EventRotationCatalog.WEEK_DURATION_MS
        val afterRewindSpoof = EventRotationCatalog.activeRotationFor()
        assertEquals(initialRotation.weekIndex, afterRewindSpoof.weekIndex)

        // Attempted older server timestamp regression must also be ignored
        ServerControlledEventClock.recordServerEpochMs(baseServerEpoch - 2L * EventRotationCatalog.WEEK_DURATION_MS)
        assertEquals(initialRotation.weekIndex, EventRotationCatalog.activeRotationFor().weekIndex)

        // Advancing real monotonic time (or authoritative server timestamp) across Monday 00:00 UTC DOES rotate both slots
        val nextServerWeekEpoch = baseServerEpoch + EventRotationCatalog.WEEK_DURATION_MS
        ServerControlledEventClock.recordServerEpochMs(nextServerWeekEpoch)
        val rotated = EventRotationCatalog.activeRotationFor()
        assertEquals(initialRotation.weekIndex + 1L, rotated.weekIndex)
        assertNotEquals(initialRotation.characterEvent.id, rotated.characterEvent.id)
        assertNotEquals(initialRotation.zordEvent.id, rotated.zordEvent.id)
    }

    @Test
    fun gameViewModelBlocksOnlyRotatedOutCampaignStagesWhilePreservingFarmsPermanentEventsAndStory() = runBlocking {
        val serverEpoch = EventRotationCatalog.EPOCH_MONDAY_ANCHOR_MS + 20L * EventRotationCatalog.WEEK_DURATION_MS
        val clock = FakeClockSource(wallMs = serverEpoch, monoMs = 100L)
        ServerControlledEventClock.installTimeSourceForTesting(clock)
        ServerControlledEventClock.recordServerEpochMs(serverEpoch)

        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        val vm = GameViewModel(repo, OfflineGameRepository.OFFLINE_USER_ID)
        val activeRotation = EventRotationCatalog.activeRotationFor()
        val rotatedOutCharEvent = activeRotation.rotatedOutCharacterEvents.first()
        val rotatedOutZordEvent = activeRotation.rotatedOutZordEvents.first()

        // Active rotating stages allowed
        assertNull(vm.canLaunchMission(activeRotation.characterEvent.chapter.missions.first().id))
        assertNull(vm.canLaunchMission(activeRotation.zordEvent.chapter.missions.first().id))

        // Rotated-out campaign stages blocked
        val blockedCharMsg = vm.canLaunchMission(rotatedOutCharEvent.chapter.missions.first().id)
        val blockedZordMsg = vm.canLaunchMission(rotatedOutZordEvent.chapter.missions.first().id)
        assertNotNull(blockedCharMsg)
        assertNotNull(blockedZordMsg)
        assertTrue(blockedCharMsg!!.contains("rotated out", ignoreCase = true))

        // Story / Earth Prime Act I M1 / Permanent Post-Act / Unlocked post-event farms are never blocked by rotation
        assertNull(vm.canLaunchMission(CampaignCatalog.chapters.first().missions.first().id))
        assertNull(vm.canLaunchMission(EarthPrimeCampaignCatalog.ACT_1_M1))
        assertFalse(
            EventRotationCatalog.isMissionBlockedByRotation(
                SpecialCampaignCatalog.redDragonThunderZordEvent.chapter.missions.first().id,
                activeRotation,
            ),
        )
        val rotatedOutPostFarm = MaterialFarmingCatalog.postEventFarmForCampaign(rotatedOutCharEvent.id)!!
        assertFalse(EventRotationCatalog.isMissionBlockedByRotation(rotatedOutPostFarm.missionDef.id, activeRotation))
        assertFalse(EventRotationCatalog.isMissionBlockedByRotation(rotatedOutZordEvent.shardFarmMission.id, activeRotation))
    }

    @Test
    fun uiDisplaysFiveStarsCriteriaAndTwoRotatingSlotsWithContinuityForRotatedChestsAndFarms() {
        val baseEpoch = EventRotationCatalog.EPOCH_MONDAY_ANCHOR_MS + 10L * EventRotationCatalog.WEEK_DURATION_MS
        val clock = FakeClockSource(wallMs = baseEpoch, monoMs = 100L)
        ServerControlledEventClock.installTimeSourceForTesting(clock)
        ServerControlledEventClock.recordServerEpochMs(baseEpoch)
        val rotation = EventRotationCatalog.activeRotationFor()

        val activeCharEvent = rotation.characterEvent
        val rotatedOutChar = rotation.rotatedOutCharacterEvents.first()
        val rotatedOutZord = rotation.rotatedOutZordEvents.first()
        val activeCharM1 = activeCharEvent.chapter.missions.first()
        val rotatedCharM1 = rotatedOutChar.chapter.missions.first()
        val rotatedCharFinal = rotatedOutChar.finalUnlockMissionId
        val rotatedZordFinal = rotatedOutZord.finalUnlockMissionId
        val rotatedChest = rotatedOutChar.chapter.starChests.first()

        val profile = PlayerProfile(
            userId = OfflineGameRepository.OFFLINE_USER_ID,
            callsign = "FiveStarTester",
            completedCampaignActs = listOf(EarthPrimeCampaignCatalog.ACT_1_ID, EarthPrimeCampaignCatalog.ACT_2_ID),
            missionStars = mapOf(
                activeCharM1.id to 4L,
                rotatedCharM1.id to 5L,
                rotatedCharFinal to 3L,
                rotatedZordFinal to 4L,
            ),
            activityBestStars = mapOf(
                PerformanceRatingConfig.storyRecordKey(activeCharM1.id, StoryDifficulty.NORMAL) to 4L,
                PerformanceRatingConfig.storyRecordKey(rotatedCharM1.id, StoryDifficulty.NORMAL) to 5L,
            ),
            activityBestScores = mapOf(
                PerformanceRatingConfig.storyRecordKey(activeCharM1.id, StoryDifficulty.NORMAL) to 925L,
            ),
        )
        val data = buildDashboardData(profile = profile)

        val claimedChests = mutableListOf<String>()
        val launchedMissions = mutableListOf<String>()

        composeRule.setContent {
            RangerSagaTheme {
                EventsScreen(
                    data = data,
                    onLaunchMission = { launchedMissions += it.id },
                    onClaimChapterChest = { claimedChests += it },
                    rotationState = rotation,
                )
            }
        }
        composeRule.waitForIdle()

        // Exactly 2 rotating slot wrappers + rotation banner
        composeRule.onNodeWithTag("weekly_event_rotation_banner").assertIsDisplayed()
        composeRule.onNodeWithText("SERVER SYNCED").assertIsDisplayed()
        composeRule.onAllNodesWithTag("weekly_rotation_slot_character").assertCountEquals(1)

        // Expand active rotating Character Event, select Stage 1, and verify 5-star progress & criteria
        composeRule.onNodeWithTag("event_campaign_toggle_${activeCharEvent.id}").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("events_screen_list")
            .performScrollToNode(hasTestTag("special_stage_node_${activeCharM1.missionCode.lowercase()}"))
        composeRule.onNodeWithTag("special_stage_node_${activeCharM1.missionCode.lowercase()}").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("events_screen_list")
            .performScrollToNode(hasTestTag("event_stage_5star_criteria_${activeCharM1.id}"))
        val thresholds = PerformanceRatingEngine.thresholdsFor(StoryDifficulty.NORMAL)
        val charCriteriaTag = hasTestTag("event_stage_5star_criteria_${activeCharM1.id}")
        composeRule.onNode(hasAnyAncestor(charCriteriaTag) and hasText("4/5 ★", substring = true)).assertExists()
        composeRule.onNode(hasAnyAncestor(charCriteriaTag) and hasText("Best 925/1000", substring = true)).assertExists()
        composeRule.onNode(hasAnyAncestor(charCriteriaTag) and hasText("5★ ≥${thresholds.fiveStar}", substring = true)).assertExists()

        // Scroll to Slot 2 (Active Rotating Zord Event) and verify exactly 1 Zord rotating slot
        composeRule.onNodeWithTag("events_screen_list")
            .performScrollToNode(hasTestTag("weekly_rotation_slot_zord"))
        composeRule.onAllNodesWithTag("weekly_rotation_slot_zord").assertCountEquals(1)
        composeRule.onNodeWithTag("zord_event_campaign_card_${rotation.zordEvent.id}").assertIsDisplayed()

        // Rotated-out event's unclaimed chest remains visible and claimable
        composeRule.onNodeWithTag("events_screen_list")
            .performScrollToNode(hasTestTag("claim_rotated_event_chest_${rotatedChest.id}"))
        composeRule.onNodeWithTag("claim_rotated_event_chest_${rotatedChest.id}").performClick()
        composeRule.waitForIdle()
        assertTrue(rotatedChest.id in claimedChests)

        // Rotated-out completed events' Post-Event Crystal & Zord Shard Farms remain launchable
        val rotatedPostFarm = MaterialFarmingCatalog.postEventFarmForCampaign(rotatedOutChar.id)!!
        composeRule.onNodeWithTag("events_screen_list")
            .performScrollToNode(hasTestTag("rotated_post_farm_deploy_${rotatedPostFarm.id}"))
        composeRule.onNodeWithTag("rotated_post_farm_deploy_${rotatedPostFarm.id}").performClick()
        composeRule.onNodeWithTag("events_screen_list")
            .performScrollToNode(hasTestTag("rotated_zord_farm_deploy_${rotatedOutZord.shardFarmMission.id}"))
        composeRule.onNodeWithTag("rotated_zord_farm_deploy_${rotatedOutZord.shardFarmMission.id}").performClick()
        composeRule.waitForIdle()
        assertTrue(rotatedPostFarm.missionDef.id in launchedMissions)
        assertTrue(rotatedOutZord.shardFarmMission.id in launchedMissions)

        // Permanent Post-Act Zord Events section & rotated-out events remain outside rotation slots
        composeRule.onNodeWithTag("events_screen_list")
            .performScrollToNode(hasTestTag("permanent_post_act_events_section"))
        composeRule.onNodeWithTag("events_screen_list")
            .performScrollToNode(hasTestTag("zord_event_campaign_card_${SpecialCampaignCatalog.RED_DRAGON_CAMPAIGN_ID}"))
        composeRule.onNodeWithTag("zord_event_campaign_card_${SpecialCampaignCatalog.RED_DRAGON_CAMPAIGN_ID}")
            .assertExists()
    }

    @Test
    fun zordEventCardDisplaysFiveStarCriteriaAndFifteenMaxStars() {
        val zEvent = SpecialCampaignCatalog.whiteFalconZordEvent
        val zM1 = zEvent.chapter.missions.first()
        val data = buildDashboardData(
            profile = PlayerProfile(
                missionStars = mapOf(zM1.id to 5L),
                activityBestStars = mapOf(PerformanceRatingConfig.storyRecordKey(zM1.id, StoryDifficulty.NORMAL) to 5L),
                activityBestScores = mapOf(PerformanceRatingConfig.storyRecordKey(zM1.id, StoryDifficulty.NORMAL) to 990L),
            ),
        )
        composeRule.setContent {
            RangerSagaTheme {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                ) {
                    ZordEventCampaignCard(
                        event = zEvent,
                        data = data,
                        onLaunchMission = {},
                        onClaimChapterChest = {},
                        defaultExpanded = true,
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("5/15★ • 1/3", substring = true).assertExists()
        composeRule.onNodeWithTag("zord_special_stage_node_${zM1.missionCode.lowercase()}")
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("zord_stage_5star_criteria_${zM1.id}")
            .performScrollTo()
            .assertExists()
        val zordCriteriaTag = hasTestTag("zord_stage_5star_criteria_${zM1.id}")
        composeRule.onNode(hasAnyAncestor(zordCriteriaTag) and hasText("5/5 ★", substring = true)).assertExists()
        composeRule.onNode(hasAnyAncestor(zordCriteriaTag) and hasText("Best 990/1000", substring = true)).assertExists()
    }
}
