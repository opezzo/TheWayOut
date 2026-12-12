package com.example

import com.example.ai.Alpha5KnowledgeBase
import com.example.ai.Alpha5KnowledgeTopic
import com.example.ai.Alpha5PlayerContextBuilder
import com.example.combat.BattleMode
import com.example.combat.BattleResultSummary
import com.example.model.BattleTowerId
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.GameCatalog
import com.example.model.MasterId
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.ui.presentation.LivingGraphicNovelDirector
import com.example.ui.presentation.PresentationCategory
import com.example.ui.presentation.PresentationEvent
import com.example.ui.presentation.PresentationEventAdapters
import com.example.ui.presentation.PresentationLevel
import com.example.viewmodel.GameDashboardData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Fast JVM unit regression test suite covering:
 * - Alpha 5 modular topic routing & read-only player context grounding
 * - All 11 Part XI Living Graphic Novel authoritative mission-completion regression scenarios
 */
class UnifiedOverhaulUnitTest {

    private fun sampleDashboardData(): GameDashboardData {
        val rangers = GameCatalog.rangers.mapIndexed { idx, def ->
            OwnedRanger(
                rangerId = def.id,
                unlocked = idx < 4,
                level = if (idx < 4) (10 + idx).toLong() else 1L,
                stars = if (idx < 4) 3L else 1L,
                weaponRank = if (idx < 4) 2L else 1L,
            )
        }
        val zords = GameCatalog.zords.mapIndexed { idx, def ->
            OwnedZord(
                zordId = def.id,
                unlocked = idx < 2,
                level = if (idx < 2) 5L else 1L,
            )
        }
        val squadIds = rangers.take(3).map { it.rangerId }
        val profile = PlayerProfile(
            userId = "cmd_unit_001",
            callsign = "OMEGA LEAD",
            level = 18L,
            powerCoins = 24_500L,
            morphinCrystals = 1_850L,
            supplyKeys = 9L,
            upgradeCores = 42L,
            zordAlloys = 19L,
            gridCreds = 320L,
            specOpsCrystals = 110L,
            expeditionGems = 75L,
            squadIds = squadIds,
            squadFormation = squadIds.mapIndexed { i, id -> id to i }.toMap(),
            activeZordId = zords.first().zordId,
            favoriteRangerId = squadIds.first(),
            activeMasterId = MasterId.MASTER_KAKU.id,
            friendUids = listOf("ally_1", "ally_2"),
        )
        return GameDashboardData(
            profile = profile,
            rangers = rangers,
            zords = zords,
            leaderboardEntries = emptyList(),
            pvpOpponents = emptyList(),
            pvpLogs = emptyList(),
            publicClans = emptyList(),
            activeClan = null,
            clanMessages = emptyList(),
        )
    }

    // --- Alpha 5 Knowledge & Context Grounding Tests ---

    @Test
    fun alpha5KnowledgeBase_routesTopicsAccuratelyAndCapsAtThreeModules() {
        val navTopics = Alpha5KnowledgeBase.detectTopics("Where do I find Inventory Vault, Codex, and Settings?")
        assertTrue(Alpha5KnowledgeTopic.NAVIGATION_AND_UI in navTopics)

        val zordTopics = Alpha5KnowledgeBase.detectTopics("How does Torozord Mode Change work with Zord Materials?")
        assertTrue(Alpha5KnowledgeTopic.ZORDS_AND_MODE_CHANGE in zordTopics)

        val broadModules = Alpha5KnowledgeBase.buildModulesForQuestion(
            "Tell me about settings, rangers, combat weakness, zords, battle tower, and terra venture master kaku",
        )
        assertTrue("Module count must be capped at 3", broadModules.size <= 3)
        assertTrue(Alpha5KnowledgeBase.SYSTEM_INSTRUCTION.contains("NO PvP"))
        assertTrue(Alpha5KnowledgeBase.SYSTEM_INSTRUCTION.contains("READ-ONLY"))
    }

    @Test
    fun alpha5PlayerContextBuilder_buildsAccurateReadOnlySnapshot() {
        val data = sampleDashboardData()
        val snapshot = Alpha5PlayerContextBuilder.buildPlayerSnapshot(
            data = data,
            selectedTowerId = BattleTowerId.EXPERT_LORD_ZEDD,
            selectedModifiers = emptyList(),
        )

        assertTrue(snapshot.contains("[LIVE PLAYER STATE — READ ONLY]"))
        assertTrue(snapshot.contains("OMEGA LEAD"))
        assertTrue(snapshot.contains("Credits=24500"))
        assertTrue(snapshot.contains("Crystals=1850"))
        assertTrue(snapshot.contains("Keys=9"))
        assertTrue(snapshot.contains("SpecOpsCrystals=110"))
        assertTrue(snapshot.contains("4 OWNED"))
        assertTrue(snapshot.contains("OWNED/EQUIPPED"))
        assertTrue(snapshot.contains("COMMITTED to ${MasterId.MASTER_KAKU.masterName}"))
        assertTrue(snapshot.contains(BattleTowerId.EXPERT_LORD_ZEDD.title))
    }

    // --- Part XI: All 11 Living Graphic Novel Mission-Completion Regression Scenarios ---

    @Test
    fun scenario01_normalVictory_singleAuthoritativePresentationWithExactRewards() {
        val director = LivingGraphicNovelDirector()
        var exitCount = 0
        val summary = BattleResultSummary(
            victory = true,
            mode = BattleMode.MISSION,
            title = "Angel Grove Park",
            subtitle = "Putty Patrol neutralized.",
            coinsEarned = 850,
            crystalsEarned = 40,
            keysEarned = 1,
            playerXpEarned = 120,
            passXpEarned = 50,
            starsEarned = 3,
        )

        val evt = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = summary,
            battleInstanceId = "battle_s01",
            leadRangerId = "mmpr_red",
            onContinue = { exitCount++ },
        )

        assertTrue(director.enqueue(evt))
        assertEquals(PresentationLevel.LEVEL_2_ANIMATED_REVEAL, director.state.value.activeEvent?.level)
        assertEquals(5, director.state.value.activeEvent?.rewardItems?.size)
        assertTrue(director.state.value.activeEvent?.kicker?.contains("★★★") == true)

        director.dismissActive()
        assertEquals(1, exitCount)
        assertNull(director.state.value.activeEvent)
    }

    @Test
    fun scenario02_firstClearActVictory_chainsOutroCutsceneCleanlyAfterResultDismiss() {
        val director = LivingGraphicNovelDirector()
        val actMission = EarthPrimeCampaignCatalog.act1Missions.first { it.outroScene != null }
        val outro = actMission.outroScene!!
        var exitInvoked = false

        val resultEvt = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = BattleResultSummary(
                victory = true,
                mode = BattleMode.MISSION,
                title = actMission.title,
                subtitle = "Act mission cleared.",
                coinsEarned = 1200,
                starsEarned = 3,
                isEarthPrimeActMission = true,
            ),
            battleInstanceId = "battle_s02_act",
            onContinue = {
                exitInvoked = true
                director.enqueue(
                    PresentationEventAdapters.fromCampaignScene(
                        scene = outro,
                        missionId = actMission.id,
                        confirmLabel = "RETURN TO BASE",
                    ),
                )
            },
        )

        assertTrue(director.enqueue(resultEvt))
        assertEquals(PresentationCategory.MISSION_COMPLETION, director.state.value.activeEvent?.category)
        director.dismissActive()
        assertTrue(exitInvoked)
        assertEquals(PresentationLevel.LEVEL_4_GRAPHIC_NOVEL_SEQUENCE, director.state.value.activeEvent?.level)
    }

    @Test
    fun scenario03_defeatOutcome_usesDefeatPresentationAndReturnToBase() {
        val director = LivingGraphicNovelDirector()
        var exitCount = 0
        val evt = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = BattleResultSummary(
                victory = false,
                mode = BattleMode.MISSION,
                title = "Moon Palace Assault",
                subtitle = "Squad overwhelmed by Goldar.",
            ),
            battleInstanceId = "battle_s03_defeat",
            onContinue = { exitCount++ },
        )

        assertTrue(director.enqueue(evt))
        val active = director.state.value.activeEvent!!
        assertEquals("RETURN TO BASE", active.buttonLabel)
        assertTrue(active.kicker.contains("DEFEAT"))
        assertFalse(active.missionResult!!.victory)
        director.dismissActive()
        assertEquals(1, exitCount)
    }

    @Test
    fun scenario04_battleTowerNextFloorTransition_doesNotInvokeExitCallback() {
        val director = LivingGraphicNovelDirector()
        var exitCount = 0
        var nextFloorCount = 0

        val evt = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = BattleResultSummary(
                victory = true,
                mode = BattleMode.BATTLE_TOWER,
                title = "Standard Tower • Floor 5",
                subtitle = "Floor cleared!",
                towerId = BattleTowerId.STANDARD,
                completedTowerFloor = 5,
                maxTowerFloor = 25,
                coinsEarned = 600,
            ),
            battleInstanceId = "battle_s04_tower5",
            canAdvanceTowerFloor = true,
            onAdvanceTowerFloor = {
                director.dismissActiveForTransition()
                nextFloorCount++
            },
            onContinue = { exitCount++ },
        )

        assertTrue(director.enqueue(evt))
        assertTrue(director.state.value.activeEvent?.missionResult?.canAdvanceTowerFloor == true)

        director.state.value.activeEvent?.missionResult?.onAdvanceTowerFloor?.invoke()
        assertEquals(1, nextFloorCount)
        assertEquals("Exit callback must NOT fire on Next Floor transition", 0, exitCount)
        assertNull(director.state.value.activeEvent)
        assertTrue(director.hasActiveOrCompletedBattleResult("battle_s04_tower5"))
    }

    @Test
    fun scenario05_battleTowerSaveStateAndRetryError_updatesInPlaceWithoutDuplicating() {
        val director = LivingGraphicNovelDirector()
        val evt = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = BattleResultSummary(
                victory = true,
                mode = BattleMode.BATTLE_TOWER,
                title = "Expert Tower • Floor 10",
                subtitle = "Lord Zedd's vanguard defeated.",
                towerId = BattleTowerId.EXPERT_LORD_ZEDD,
                completedTowerFloor = 10,
                maxTowerFloor = 50,
            ),
            battleInstanceId = "battle_s05_tower10",
            canAdvanceTowerFloor = true,
            isAdvancingTowerFloor = true,
            onContinue = {},
        )

        assertTrue(director.enqueue(evt))
        assertTrue(director.state.value.activeEvent?.missionResult?.isAdvancingTowerFloor == true)

        director.updateActiveMissionResultTowerState(
            battleInstanceId = "battle_s05_tower10",
            isAdvancing = false,
            errorMessage = "Network timeout saving floor",
        )
        val updated = director.state.value.activeEvent?.missionResult
        assertNotNull(updated)
        assertFalse(updated!!.isAdvancingTowerFloor)
        assertEquals("Network timeout saving floor", updated.towerAdvanceError)
        assertEquals("Queue must stay empty (in-place update only)", 0, director.pendingEventIds().size)
    }

    @Test
    fun scenario06_duplicateBattleInstanceId_isStrictlyRejectedBothActiveAndAfterCompletion() {
        val director = LivingGraphicNovelDirector()
        val summary = BattleResultSummary(
            victory = true,
            mode = BattleMode.SPECIAL_OPS,
            title = "Weekly Ops Alpha",
            subtitle = "Cleared",
            specOpsCrystalsEarned = 25L,
        )

        val first = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = summary,
            battleInstanceId = "battle_s06_dup",
            onContinue = {},
        )
        val second = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = summary,
            battleInstanceId = "battle_s06_dup",
            onContinue = {},
        )

        assertTrue(director.enqueue(first))
        assertFalse("Duplicate while active must be rejected", director.enqueue(second))
        director.dismissActive()
        assertFalse("Duplicate after completion must be rejected", director.enqueue(second))
    }

    @Test
    fun scenario07_rapidDoubleTapContinue_invokesCallbackStrictlyOnce() {
        val director = LivingGraphicNovelDirector()
        var callbackCount = 0
        val evt = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = BattleResultSummary(
                victory = true,
                mode = BattleMode.MISSION,
                title = "Double Tap Check",
                subtitle = "Cleared",
            ),
            battleInstanceId = "battle_s07_doubletap",
            onContinue = { callbackCount++ },
        )

        assertTrue(director.enqueue(evt))
        director.dismissActive()
        director.dismissActive()
        director.skipActive()
        assertEquals("Callback must execute strictly once", 1, callbackCount)
    }

    @Test
    fun scenario08_lifecyclePauseAndResume_preservesActiveMissionResultWithoutDuplicate() {
        val director = LivingGraphicNovelDirector()
        val evt = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = BattleResultSummary(
                victory = true,
                mode = BattleMode.MISSION,
                title = "Pause Resume Test",
                subtitle = "Cleared",
            ),
            battleInstanceId = "battle_s08_lifecycle",
            onContinue = {},
        )

        assertTrue(director.enqueue(evt))
        director.stepTimeline(500L)
        director.onLifecyclePause()
        assertTrue(director.state.value.isPaused)
        director.stepTimeline(1000L)
        assertEquals("Paused timeline must not advance", 500L, director.state.value.sceneElapsedMs)

        director.onLifecycleResume()
        assertFalse(director.state.value.isPaused)
        director.stepTimeline(250L)
        assertEquals(750L, director.state.value.sceneElapsedMs)
        assertEquals("battle_s08_lifecycle", director.state.value.activeEvent?.missionResult?.battleInstanceId)
    }

    @Test
    fun scenario09_level1Banner_preemptedCleanlyAndRequeuedBehindMissionResult() {
        val director = LivingGraphicNovelDirector()
        val l1Banner = PresentationEvent(
            id = "l1_toast_1",
            level = PresentationLevel.LEVEL_1_COMPACT,
            category = PresentationCategory.MILESTONE,
            kicker = "MILESTONE",
            title = "Daily Quest Ready",
        )
        assertTrue(director.enqueue(l1Banner))
        assertEquals("l1_toast_1", director.state.value.activeEvent?.id)

        val resultEvt = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = BattleResultSummary(
                victory = true,
                mode = BattleMode.MISSION,
                title = "Priority Takeover",
                subtitle = "Victory",
            ),
            battleInstanceId = "battle_s09_priority",
            onContinue = {},
        )
        assertTrue(director.enqueue(resultEvt))
        assertEquals("l2_battle_result_battle_s09_priority", director.state.value.activeEvent?.id)
        assertTrue("L1 banner must be preserved in queue", "l1_toast_1" in director.pendingEventIds())

        director.dismissActive()
        assertEquals("L1 banner resumes cleanly after mission result", "l1_toast_1", director.state.value.activeEvent?.id)
    }

    @Test
    fun scenario10_allModesAndSpecialDrops_gridDungeonWeaponsMaterialsCosmeticsAndEndless() {
        val summary = BattleResultSummary(
            victory = true,
            mode = BattleMode.GRID_DUNGEON,
            title = "Machine Moon Base • King Mondo",
            subtitle = "Boss defeated!",
            coinsEarned = 2000,
            crystalsEarned = 100,
            alloysEarned = 10,
            materialXEarned = 4,
            materialYEarned = 3,
            materialZEarned = 2,
            gridCredsEarned = 50,
            gemRewardText = "Red LG x2",
            droppedWeaponIds = listOf("mmb_royal_cog_blade"),
            unlockedCosmeticLabel = "Moon Breaker Title",
            endlessWavesCleared = 12,
            newlyDiscoveredWeaknesses = listOf("electric"),
            isNewRecord = true,
        )

        val evt = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = summary,
            battleInstanceId = "battle_s10_mmb",
            onContinue = {},
        )
        assertTrue(evt.rewardItems.size >= 10)
        assertTrue(evt.missionResult!!.extraLines.any { it.contains("12 Waves") })
        assertTrue(evt.missionResult!!.extraLines.any { it.contains("Codex Updated") })
        assertTrue(evt.missionResult!!.extraLines.any { it.contains("NEW PERSONAL BEST") })
    }

    @Test
    fun scenario11_combatSpeedIndependence_presentationTimingRemainsRealTime() {
        val director = LivingGraphicNovelDirector()
        val evt = PresentationEventAdapters.forAuthoritativeBattleResult(
            summary = BattleResultSummary(
                victory = true,
                mode = BattleMode.MISSION,
                title = "Real-Time Timing Check",
                subtitle = "Cleared at 3x combat speed",
            ),
            battleInstanceId = "battle_s11_timing",
            onContinue = {},
        )
        assertTrue(evt.combatSpeedIndependent)
        assertTrue(director.enqueue(evt))
        director.stepTimeline(400L)
        assertEquals(400L, director.state.value.totalElapsedMs)
    }
}
