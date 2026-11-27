package com.example

import com.example.model.MasterId
import com.example.model.PlayerProfile
import com.example.model.TerraVentureCatalog
import com.example.ui.screens.TerraVentureSection
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TerraVentureRulesUnitTest {

    @Test
    fun newProfileNeverAutoAssignsAnyMaster() {
        val profile = PlayerProfile()
        assertEquals("", profile.activeMasterId)
        assertTrue(profile.committedMasterIds.isEmpty())
        assertTrue(profile.masterLevels.isEmpty())
        assertNull(MasterId.fromIdOrNull(profile.activeMasterId))

        // Every single Master is uncommitted and selectable when no Master has been chosen yet
        TerraVentureCatalog.masters.forEach { master ->
            val snap = TerraVentureCatalog.computeSnapshot(master, profile)
            assertFalse("Master ${master.id} must not be auto-committed", snap.isCommitted)
            assertTrue("Master ${master.id} must be selectable when none is committed", snap.canSwitchMaster)
            assertEquals("Uncommitted Master ${master.id} starts at level 0", 0, snap.currentLevel)
            assertEquals("Uncommitted Master ${master.id} starts at 0% completion", 0, snap.completionPercent)
        }
    }

    @Test
    fun commitmentLocksSwitchingUntil100PercentComplete() {
        val committedProfile = PlayerProfile(
            activeMasterId = MasterId.ZORDON.id,
            committedMasterIds = listOf(MasterId.ZORDON.id),
            masterLevels = mapOf(MasterId.ZORDON.id to 3L),
        )

        val zordonSnap = TerraVentureCatalog.computeSnapshot(MasterId.ZORDON, committedProfile)
        assertTrue(zordonSnap.isCommitted)
        assertFalse(zordonSnap.is100PercentComplete)
        assertEquals(3, zordonSnap.currentLevel)

        // All other 5 Masters can still be visited, but cannot be committed to until Zordon hits 100%
        TerraVentureCatalog.masters
            .filter { it != MasterId.ZORDON }
            .forEach { other ->
                val snap = TerraVentureCatalog.computeSnapshot(other, committedProfile)
                assertFalse(snap.isCommitted)
                assertFalse("Should not allow switching to ${other.id} before 100%", snap.canSwitchMaster)
            }
    }

    @Test
    fun completingCommittedMasterUnlocksSwitchingToAnyOtherMaster() {
        val midLevelProfile = PlayerProfile(
            activeMasterId = MasterId.ZORDON.id,
            committedMasterIds = listOf(MasterId.ZORDON.id),
            masterLevels = mapOf(MasterId.ZORDON.id to 50L),
        )
        val midSnap = TerraVentureCatalog.computeSnapshot(MasterId.ZORDON, midLevelProfile)
        assertFalse(midSnap.is100PercentComplete)
        assertEquals(25, midSnap.completionPercent)
        assertFalse(TerraVentureCatalog.computeSnapshot(MasterId.MASTER_KAKU, midLevelProfile).canSwitchMaster)

        val masteredProfile = PlayerProfile(
            activeMasterId = MasterId.ZORDON.id,
            committedMasterIds = listOf(MasterId.ZORDON.id),
            completedMasterIds = listOf(MasterId.ZORDON.id),
            masterLevels = mapOf(MasterId.ZORDON.id to TerraVentureCatalog.MAX_MASTER_LEVEL.toLong()),
        )

        val zordonSnap = TerraVentureCatalog.computeSnapshot(MasterId.ZORDON, masteredProfile)
        assertTrue(zordonSnap.is100PercentComplete)
        assertTrue(zordonSnap.isMaxLevel)
        assertEquals(100, zordonSnap.currentLevel)
        assertEquals(100, zordonSnap.completionPercent)

        TerraVentureCatalog.masters
            .filter { it != MasterId.ZORDON }
            .forEach { other ->
                val snap = TerraVentureCatalog.computeSnapshot(other, masteredProfile)
                assertTrue("Should allow switching to ${other.id} after 100% completion", snap.canSwitchMaster)
            }
    }

    @Test
    fun terraVentureTopLevelTabsExcludeRoomScopedSections() {
        val names = TerraVentureSection.entries.map { it.name }
        assertEquals(listOf("COUNCIL", "REWARD_SHOP", "LEGACY", "ARCHIVE"), names)
    }

    @Test
    fun masterMaxLevel100ScalesMilestonesChallengesAndFocusTierGates() {
        assertEquals(100, TerraVentureCatalog.MAX_MASTER_LEVEL)
        assertEquals(100L, TerraVentureCatalog.XP_PER_LEVEL)
        assertEquals(1, TerraVentureCatalog.FOCUS_TIER_1_LEVEL)
        assertEquals(40, TerraVentureCatalog.FOCUS_TIER_2_LEVEL)
        assertEquals(60, TerraVentureCatalog.FOCUS_TIER_3_LEVEL)

        TerraVentureCatalog.masters.forEach { master ->
            val rewards = TerraVentureCatalog.rewardsByMaster[master].orEmpty()
            assertEquals(
                "Reward Shop level gates for ${master.id} must span 20..100",
                listOf(20, 40, 60, 80, 100, 100),
                rewards.map { it.requiredLevel },
            )

            val masterChallenges = TerraVentureCatalog.challenges.filter { it.masterId == master }
            assertEquals(6, masterChallenges.size)
            assertEquals(2500L, masterChallenges.sumOf { it.xpAward })

            val branches = TerraVentureCatalog.focusBranches[master].orEmpty()
            assertEquals(3, branches.size)
            branches.forEach { branch ->
                assertEquals(listOf(1, 40, 60), branch.nodes.map { it.requiredLevel })
            }
        }
    }

    @Test
    fun masterXpProgressionReachesLevel100AcrossBattlesAndChallengesAndEnforcesFocusTierGates() = kotlinx.coroutines.test.runTest {
        val repo = com.example.data.OfflineGameRepository(com.example.data.InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        var profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(repo.commitMaster(profile, MasterId.MASTER_KAKU.id).isSuccess)
        profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // At Lv.1, Tier 1 node succeeds while Tier 2 (Lv.40) and Tier 3 (Lv.60) are rejected
        assertTrue(repo.selectMasterFocusNode(profile, MasterId.MASTER_KAKU.id, "kaku_b0_n1").isSuccess)
        assertTrue(repo.selectMasterFocusNode(profile, MasterId.MASTER_KAKU.id, "kaku_b0_n2").isFailure)
        assertTrue(repo.selectMasterFocusNode(profile, MasterId.MASTER_KAKU.id, "kaku_b0_n3").isFailure)

        // Battle rewards, Tower, Special Ops, and PvP victories grant Master XP
        assertTrue(
            repo.recordBattleRewards(
                profile = profile,
                coinsDelta = 100,
                crystalsDelta = 10,
                keysDelta = 0,
                passXpDelta = 50,
                alloysDelta = 0,
                coresDelta = 0,
                playerXpDelta = 50,
                shardTargetId = null,
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = true,
                starsEarned = 3,
                storyDifficulty = com.example.model.StoryDifficulty.HARD,
            ).isSuccess,
        )
        profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(2L, profile.masterLevels[MasterId.MASTER_KAKU.id])
        assertEquals(75L, profile.masterXp[MasterId.MASTER_KAKU.id])

        // Complete all 6 Kaku challenges (+2,500 XP = +25 levels), verifying duplicate claim is a safe no-op
        val kakuChallenges = TerraVentureCatalog.challenges.filter { it.masterId == MasterId.MASTER_KAKU }
        kakuChallenges.forEach { ch ->
            assertTrue(repo.completeMasterChallenge(profile, MasterId.MASTER_KAKU.id, ch.id).isSuccess)
            profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!
        }
        val levelAfterChallenges = profile.masterLevels[MasterId.MASTER_KAKU.id] ?: 1L
        val xpAfterChallenges = profile.masterXp[MasterId.MASTER_KAKU.id] ?: 0L
        assertEquals(27L, levelAfterChallenges)
        assertEquals(75L, xpAfterChallenges)

        assertTrue(repo.completeMasterChallenge(profile, MasterId.MASTER_KAKU.id, kakuChallenges.first().id).isFailure)
        profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(levelAfterChallenges, profile.masterLevels[MasterId.MASTER_KAKU.id])
        assertEquals(xpAfterChallenges, profile.masterXp[MasterId.MASTER_KAKU.id])

        // Push up to Lv.100 via Tower Expert clears + Special Ops + PvP
        repeat(41) { idx ->
            assertTrue(
                repo.recordBattleTowerOutcome(
                    profile = profile,
                    towerId = com.example.model.BattleTowerId.EXPERT_LORD_ZEDD,
                    floor = 10 + idx,
                    victory = true,
                    usedModifierIds = listOf("mod_1", "mod_2", "mod_3"),
                    hiddenZordTriggered = idx == 40,
                    hiddenZordDefeated = idx == 40,
                ).isSuccess,
            )
            profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!
        }
        assertTrue(
            repo.recordSpecialOpsResult(
                profile = profile,
                operationId = "specop_samurai_citadel",
                difficulty = com.example.model.SpecialOpsDifficulty.VETERAN,
                weekKey = "2026-W48",
                victory = true,
            ).isSuccess,
        )
        profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(
            repo.recordPvpResult(
                profile = profile,
                opponentName = "Goldar",
                opponentRating = 1200L,
                victory = true,
                zordUsedId = "zord_dino_megazord",
            ).isSuccess,
        )
        profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!

        val finalSnap = TerraVentureCatalog.computeSnapshot(MasterId.MASTER_KAKU, profile)
        assertEquals(100, finalSnap.currentLevel)
        assertEquals(0L, finalSnap.currentXp)
        assertTrue(finalSnap.isMaxLevel)
        assertTrue(finalSnap.is100PercentComplete)
        assertTrue(MasterId.MASTER_KAKU.id in profile.completedMasterIds)

        // At Lv.100, Tier 2 & Tier 3 Focus nodes now activate cleanly
        assertTrue(repo.selectMasterFocusNode(profile, MasterId.MASTER_KAKU.id, "kaku_b0_n2").isSuccess)
        assertTrue(repo.selectMasterFocusNode(profile, MasterId.MASTER_KAKU.id, "kaku_b0_n3").isSuccess)
    }

    @Test
    fun masterFocusPassivesScaleAcrossLevels1To100AndApplyInCombat() {
        assertEquals(1.0f, TerraVentureCatalog.passiveScaleMultiplier(1), 0.001f)
        assertEquals(1.4f, TerraVentureCatalog.passiveScaleMultiplier(40), 0.001f)
        assertEquals(1.6f, TerraVentureCatalog.passiveScaleMultiplier(60), 0.001f)
        assertEquals(2.0f, TerraVentureCatalog.passiveScaleMultiplier(100), 0.001f)

        val lv1Profile = PlayerProfile(
            activeMasterId = MasterId.MASTER_KAKU.id,
            committedMasterIds = listOf(MasterId.MASTER_KAKU.id),
            masterLevels = mapOf(MasterId.MASTER_KAKU.id to 1L),
            activeMasterFocusNodes = mapOf(MasterId.MASTER_KAKU.id to "kaku_b0_n1"),
        )
        val lv100Profile = lv1Profile.copy(
            masterLevels = mapOf(MasterId.MASTER_KAKU.id to 100L),
        )

        val lv1Bonus = TerraVentureCatalog.evaluateCombatBonuses(lv1Profile)
        val lv100Bonus = TerraVentureCatalog.evaluateCombatBonuses(lv100Profile)
        assertEquals(0.08f, lv1Bonus.statModifiers.defensePct, 0.001f)
        assertEquals(0.16f, lv100Bonus.statModifiers.defensePct, 0.001f)

        // CombatViewModel applies scaled Master DEF passive to launched player Ranger units
        val baseVm = com.example.viewmodel.CombatViewModel()
        val mission = com.example.model.GameCatalog.missions.first()
        baseVm.startMissionBattle(
            mission = mission,
            profile = PlayerProfile(squadIds = listOf("mmpr_red")),
            ownedRangers = emptyList(),
            ownedZords = emptyList(),
        )
        val baseDef = baseVm.battleState.value!!.allies.first().def

        val masterVm = com.example.viewmodel.CombatViewModel()
        masterVm.startMissionBattle(
            mission = mission,
            profile = lv100Profile.copy(squadIds = listOf("mmpr_red")),
            ownedRangers = emptyList(),
            ownedZords = emptyList(),
        )
        val boostedDef = masterVm.battleState.value!!.allies.first().def
        assertTrue("Lv.100 Master Focus passive should raise combat unit DEF ($boostedDef > $baseDef)", boostedDef > baseDef)
    }
}
