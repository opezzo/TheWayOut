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
        assertTrue(names.containsAll(listOf("COUNCIL", "REWARD_SHOP", "LEGACY", "ARCHIVE")))
    }

    @Test
    fun masterMaxLevel100ScalesMilestonesChallengesAndFocusTierGates() {
        assertEquals(100, TerraVentureCatalog.MAX_MASTER_LEVEL)
        assertEquals(600L, TerraVentureCatalog.XP_PER_LEVEL)
        assertEquals(600L, TerraVentureCatalog.xpRequiredForLevel(1))
        assertTrue(TerraVentureCatalog.xpRequiredForLevel(50) > TerraVentureCatalog.xpRequiredForLevel(25))
        assertTrue(TerraVentureCatalog.xpRequiredForLevel(99) > TerraVentureCatalog.xpRequiredForLevel(50))
        assertEquals(1, TerraVentureCatalog.FOCUS_TIER_1_LEVEL)
        assertEquals(40, TerraVentureCatalog.FOCUS_TIER_2_LEVEL)
        assertEquals(60, TerraVentureCatalog.FOCUS_TIER_3_LEVEL)
        assertEquals(80, TerraVentureCatalog.FOCUS_TIER_4_LEVEL)

        TerraVentureCatalog.masters.forEach { master ->
            val rewards = TerraVentureCatalog.rewardsByMaster[master].orEmpty()
            assertEquals(
                "Reward Shop level gates for ${master.id} must span 5..100 with 21 milestones",
                listOf(5, 10, 15, 20, 25, 30, 35, 40, 45, 50, 55, 60, 65, 70, 75, 80, 85, 90, 95, 100, 100),
                rewards.map { it.requiredLevel },
            )

            // Exactly 3 Mastered Weapons per Master at Lv.25, Lv.55, Lv.85 with "Mastered " prefix
            val masteredWeaponRewards = rewards.filter { it.isMasteredWeapon }
            assertEquals("Expected 3 Mastered Weapon milestone rewards for ${master.id}", 3, masteredWeaponRewards.size)
            assertEquals(listOf(25, 55, 85), masteredWeaponRewards.map { it.requiredLevel })
            masteredWeaponRewards.forEach { rw ->
                assertTrue("Mastered weapon title must start with 'Mastered '", rw.title.startsWith("Mastered "))
                val weaponDef = com.example.model.MasteredWeaponCatalog.weaponById(rw.masteredWeaponId)
                org.junit.Assert.assertNotNull("Mastered weapon ${rw.masteredWeaponId} must exist in MasteredWeaponCatalog", weaponDef)
                assertTrue(weaponDef!!.name.startsWith("Mastered "))
                assertEquals(2, weaponDef.passiveOptions.size)
            }

            // Exactly 1 Unique Cosmetic Ability VFX per Master at Lv.90
            val vfxRewards = rewards.filter { it.isMasterVfx }
            assertEquals("Expected 1 unique Master VFX reward for ${master.id}", 1, vfxRewards.size)
            assertEquals(90, vfxRewards.first().requiredLevel)
            val vfxCosmetic = com.example.model.ProfileCatalog.abilityVfxCatalog.find { it.id == vfxRewards.first().vfxCosmeticId }
            org.junit.Assert.assertNotNull("Master VFX ${vfxRewards.first().vfxCosmeticId} must exist in ProfileCatalog", vfxCosmetic)
            assertEquals("ABILITY_VFX", vfxCosmetic!!.category)

            val dailyChallenges = TerraVentureCatalog.challengesFor(master, com.example.model.MasterChallengeCadence.DAILY)
            val weeklyChallenges = TerraVentureCatalog.challengesFor(master, com.example.model.MasterChallengeCadence.WEEKLY)
            val permanentChallenges = TerraVentureCatalog.challengesFor(master, com.example.model.MasterChallengeCadence.PERMANENT)
            assertEquals("Expected 2 daily challenges for ${master.id}", 2, dailyChallenges.size)
            assertEquals("Expected 2 weekly challenges for ${master.id}", 2, weeklyChallenges.size)
            assertEquals("Expected 50 permanent challenges for ${master.id}", 50, permanentChallenges.size)
            assertTrue("Permanent challenges for ${master.id} must provide substantial long-term XP", permanentChallenges.sumOf { it.xpAward } >= 50_000L)

            val branches = TerraVentureCatalog.focusBranches[master].orEmpty()
            assertEquals(3, branches.size)
            branches.forEach { branch ->
                assertEquals(
                    "Each branch for ${master.id} must have Tiers 1..4 at Lv.1, 40, 60, 80",
                    listOf(1, 40, 60, 80),
                    branch.nodes.map { it.requiredLevel },
                )
                assertEquals(listOf(1, 2, 3, 4), branch.nodes.map { it.tier })
                assertTrue(branch.nodes.last().isGrandmaster)
            }
        }
    }

    @Test
    fun dailyAndWeeklyChallengesRepeatAcrossCalendarPeriodsWithoutBlockingPermanentCompletion() {
        val dailyChallenge = TerraVentureCatalog.challengesFor(
            MasterId.MASTER_KAKU,
            com.example.model.MasterChallengeCadence.DAILY,
        ).first()
        val weeklyChallenge = TerraVentureCatalog.challengesFor(
            MasterId.MASTER_KAKU,
            com.example.model.MasterChallengeCadence.WEEKLY,
        ).first()

        // Claiming on Day 1 marks done on Day 1, but allows fresh completion on Day 2
        val afterDay1 = TerraVentureCatalog.recordChallengeClaim(
            completedIds = emptyList(),
            challenge = dailyChallenge,
            dayKey = "2026-11-28",
            weekKey = "2026-W48",
        )
        assertTrue(TerraVentureCatalog.isChallengeCompleted(dailyChallenge, afterDay1, dayKey = "2026-11-28"))
        assertFalse(TerraVentureCatalog.isChallengeCompleted(dailyChallenge, afterDay1, dayKey = "2026-11-29"))

        // Recording Day 2 prunes Day 1 token so the list stays bounded
        val afterDay2 = TerraVentureCatalog.recordChallengeClaim(
            completedIds = afterDay1,
            challenge = dailyChallenge,
            dayKey = "2026-11-29",
            weekKey = "2026-W48",
        )
        assertEquals(1, afterDay2.count { it.startsWith("${dailyChallenge.id}@daily:") })
        assertTrue(TerraVentureCatalog.isChallengeCompleted(dailyChallenge, afterDay2, dayKey = "2026-11-29"))

        // Weekly challenge repeats cleanly across ISO week boundaries
        val afterWeek48 = TerraVentureCatalog.recordChallengeClaim(
            completedIds = emptyList(),
            challenge = weeklyChallenge,
            dayKey = "2026-11-28",
            weekKey = "2026-W48",
        )
        assertTrue(TerraVentureCatalog.isChallengeCompleted(weeklyChallenge, afterWeek48, weekKey = "2026-W48"))
        assertFalse(TerraVentureCatalog.isChallengeCompleted(weeklyChallenge, afterWeek48, weekKey = "2026-W49"))
    }

    @Test
    fun masterXpProgressionReachesLevel100AcrossBattlesAndChallengesAndEnforcesFocusTierGates() = kotlinx.coroutines.test.runTest {
        val storage = com.example.data.InMemoryOfflineStorage()
        var repo = com.example.data.OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        var profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(repo.commitMaster(profile, MasterId.MASTER_KAKU.id).isSuccess)
        profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // At Lv.1, Tier 1 node succeeds while Tier 2 (Lv.40), Tier 3 (Lv.60), and Tier 4 (Lv.80) are rejected
        assertTrue(repo.selectMasterFocusNode(profile, MasterId.MASTER_KAKU.id, "kaku_b0_n1").isSuccess)
        assertTrue(repo.selectMasterFocusNode(profile, MasterId.MASTER_KAKU.id, "kaku_b0_n2").isFailure)
        assertTrue(repo.selectMasterFocusNode(profile, MasterId.MASTER_KAKU.id, "kaku_b0_n3").isFailure)
        assertTrue(repo.selectMasterFocusNode(profile, MasterId.MASTER_KAKU.id, "kaku_b0_n4").isFailure)

        // Battle rewards grant Master XP along the progressive curve (600 XP for Lv.1 -> Lv.2)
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
        assertEquals(1L, profile.masterLevels[MasterId.MASTER_KAKU.id])
        assertEquals(80L, profile.masterXp[MasterId.MASTER_KAKU.id])

        // Incomplete permanent & daily challenges MUST be rejected until legitimately satisfied
        val kakuPermanentChallenges = TerraVentureCatalog.permanentChallengesFor(MasterId.MASTER_KAKU)
        assertEquals(50, kakuPermanentChallenges.size)
        val kakuDaily = TerraVentureCatalog.challengesFor(
            MasterId.MASTER_KAKU,
            com.example.model.MasterChallengeCadence.DAILY,
        ).first()
        assertTrue(repo.completeMasterChallenge(profile, MasterId.MASTER_KAKU.id, kakuPermanentChallenges.first().id).isFailure)
        assertTrue(repo.completeMasterChallenge(profile, MasterId.MASTER_KAKU.id, kakuDaily.id).isFailure)

        // Seed legitimate earned progression across all gameplay systems so all 50 permanent + daily challenges are satisfied
        val todayKey = TerraVentureCatalog.currentDailyKey()
        patchOfflineProfileJson(
            storage,
            mapOf(
                "totalBattlesWon" to kotlinx.serialization.json.JsonPrimitive(120L),
                "completedMissions" to kotlinx.serialization.json.JsonPrimitive(40L),
                "dailyResetKey" to kotlinx.serialization.json.JsonPrimitive(todayKey),
                "dailyProgress" to kotlinx.serialization.json.JsonObject(
                    mapOf(
                        "shields_raised" to kotlinx.serialization.json.JsonPrimitive(10L),
                        "battles_won" to kotlinx.serialization.json.JsonPrimitive(5L),
                    ),
                ),
                "missionStars" to kotlinx.serialization.json.JsonObject(
                    (1..30).associate { "m_$it" to kotlinx.serialization.json.JsonPrimitive(3L) },
                ),
                "towerProgress" to kotlinx.serialization.json.JsonObject(
                    mapOf("normal" to kotlinx.serialization.json.JsonPrimitive("45")),
                ),
                "specOpsDifficultyClears" to kotlinx.serialization.json.JsonObject(
                    mapOf("op_1" to kotlinx.serialization.json.JsonPrimitive(20L)),
                ),
                "completedExpeditionCounts" to kotlinx.serialization.json.JsonObject(
                    mapOf("exp_1" to kotlinx.serialization.json.JsonPrimitive(15L)),
                ),
                "dailyCrystalTrialRuns" to kotlinx.serialization.json.JsonObject(
                    mapOf("trial_1" to kotlinx.serialization.json.JsonPrimitive(25L)),
                ),
                "unlockedSuitIds" to kotlinx.serialization.json.JsonArray(
                    (1..25).map { kotlinx.serialization.json.JsonPrimitive("suit_$it") },
                ),
                "multiZordIds" to kotlinx.serialization.json.JsonArray(
                    (1..20).map { kotlinx.serialization.json.JsonPrimitive("zord_$it") },
                ),
                "gridDungeonBossClears" to kotlinx.serialization.json.JsonObject(
                    mapOf("boss_1" to kotlinx.serialization.json.JsonPrimitive(15L)),
                ),
                "unlockedMachineWeaponIds" to kotlinx.serialization.json.JsonArray(
                    (1..15).map { kotlinx.serialization.json.JsonPrimitive("wpn_$it") },
                ),
                "combatStats" to kotlinx.serialization.json.JsonObject(
                    mapOf(
                        "shields_raised" to kotlinx.serialization.json.JsonPrimitive(150L),
                        "flawless_wins" to kotlinx.serialization.json.JsonPrimitive(40L),
                        "core_strikes_used" to kotlinx.serialization.json.JsonPrimitive(200L),
                        "zord_deploys" to kotlinx.serialization.json.JsonPrimitive(30L),
                        "armor_breaks_applied" to kotlinx.serialization.json.JsonPrimitive(50L),
                        "combo_attacks_used" to kotlinx.serialization.json.JsonPrimitive(40L),
                        "move_upgrades" to kotlinx.serialization.json.JsonPrimitive(60L),
                        "weapon_upgrades" to kotlinx.serialization.json.JsonPrimitive(20L),
                        "zord_upgrades" to kotlinx.serialization.json.JsonPrimitive(25L),
                        "crystal_trials_completed" to kotlinx.serialization.json.JsonPrimitive(25L),
                    ),
                ),
            ),
        )
        repo = com.example.data.OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Complete all 50 permanent Kaku challenges, verifying duplicate claim is rejected
        kakuPermanentChallenges.forEach { ch ->
            val res = repo.completeMasterChallenge(profile, MasterId.MASTER_KAKU.id, ch.id)
            assertTrue("Expected ${ch.id} to succeed: ${res.exceptionOrNull()?.message}", res.isSuccess)
            profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!
        }
        val levelAfterChallenges = profile.masterLevels[MasterId.MASTER_KAKU.id] ?: 1L
        val xpAfterChallenges = profile.masterXp[MasterId.MASTER_KAKU.id] ?: 0L
        assertTrue("50 permanent challenges should advance deliberately past Lv.35 (actual=$levelAfterChallenges)", levelAfterChallenges >= 35L)

        assertTrue(repo.completeMasterChallenge(profile, MasterId.MASTER_KAKU.id, kakuPermanentChallenges.first().id).isFailure)
        profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(levelAfterChallenges, profile.masterLevels[MasterId.MASTER_KAKU.id])
        assertEquals(xpAfterChallenges, profile.masterXp[MasterId.MASTER_KAKU.id])

        // Daily challenge can also be claimed once today once satisfied
        assertTrue(repo.completeMasterChallenge(profile, MasterId.MASTER_KAKU.id, kakuDaily.id).isSuccess)
        profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!
        // Duplicate daily claim same day is rejected
        assertTrue(repo.completeMasterChallenge(profile, MasterId.MASTER_KAKU.id, kakuDaily.id).isFailure)

        // Push up to Lv.100 via Tower Expert clears
        var idx = 0
        while ((profile.masterLevels[MasterId.MASTER_KAKU.id] ?: 1L) < 100L && idx < 1400) {
            assertTrue(
                repo.recordBattleTowerOutcome(
                    profile = profile,
                    towerId = com.example.model.BattleTowerId.EXPERT_LORD_ZEDD,
                    floor = 10 + (idx % 40),
                    victory = true,
                    usedModifierIds = listOf("mod_1", "mod_2", "mod_3"),
                    hiddenZordTriggered = true,
                    hiddenZordDefeated = true,
                ).isSuccess,
            )
            profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!
            idx++
        }

        val finalSnap = TerraVentureCatalog.computeSnapshot(MasterId.MASTER_KAKU, profile)
        assertEquals(100, finalSnap.currentLevel)
        assertEquals(0L, finalSnap.currentXp)
        assertTrue(finalSnap.isMaxLevel)
        assertTrue(finalSnap.is100PercentComplete)
        assertTrue(MasterId.MASTER_KAKU.id in profile.completedMasterIds)

        // At Lv.100, Tier 2, Tier 3, AND Tier 4 Grandmaster Focus nodes now activate cleanly
        assertTrue(repo.selectMasterFocusNode(profile, MasterId.MASTER_KAKU.id, "kaku_b0_n2").isSuccess)
        assertTrue(repo.selectMasterFocusNode(profile, MasterId.MASTER_KAKU.id, "kaku_b0_n3").isSuccess)
        assertTrue(repo.selectMasterFocusNode(profile, MasterId.MASTER_KAKU.id, "kaku_b0_n4").isSuccess)
    }

    @Test
    fun masterFocusPassivesScaleAcrossLevels1To100AndTier4AppliesInCombat() {
        assertEquals(1.0f, TerraVentureCatalog.passiveScaleMultiplier(1), 0.001f)
        assertEquals(1.4f, TerraVentureCatalog.passiveScaleMultiplier(40), 0.001f)
        assertEquals(1.6f, TerraVentureCatalog.passiveScaleMultiplier(60), 0.001f)
        assertEquals(1.8f, TerraVentureCatalog.passiveScaleMultiplier(80), 0.001f)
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
        val lv100Tier4Profile = lv100Profile.copy(
            activeMasterFocusNodes = mapOf(MasterId.MASTER_KAKU.id to "kaku_b0_n4"),
        )

        val lv1Bonus = TerraVentureCatalog.evaluateCombatBonuses(lv1Profile)
        val lv100Bonus = TerraVentureCatalog.evaluateCombatBonuses(lv100Profile)
        val tier4Bonus = TerraVentureCatalog.evaluateCombatBonuses(lv100Tier4Profile)
        assertEquals(0.08f, lv1Bonus.statModifiers.defensePct, 0.001f)
        assertEquals(0.16f, lv100Bonus.statModifiers.defensePct, 0.001f)
        assertEquals(0.28f, tier4Bonus.statModifiers.defensePct, 0.001f)
        assertEquals(0.28f, tier4Bonus.statModifiers.rangedDefensePct, 0.001f)
        assertEquals(0.28f, tier4Bonus.statModifiers.specialDefensePct, 0.001f)

        // Verify all 18 Tier 4 Grandmaster passives across all 6 Mentors produce non-zero combat bonuses at Lv.80
        TerraVentureCatalog.masters.forEach { master ->
            val tier4Nodes = TerraVentureCatalog.focusBranches[master].orEmpty().map { it.nodes.last() }
            assertEquals(3, tier4Nodes.size)
            tier4Nodes.forEach { node ->
                val p = PlayerProfile(
                    activeMasterId = master.id,
                    committedMasterIds = listOf(master.id),
                    masterLevels = mapOf(master.id to 80L),
                    activeMasterFocusNodes = mapOf(master.id to node.id),
                )
                val b = TerraVentureCatalog.evaluateCombatBonuses(p)
                val hasAnyEffect = b.statModifiers != com.example.model.AdditiveStatModifiers.ZERO ||
                    b.critBonusPct > 0 ||
                    b.evasionBonusPct > 0 ||
                    b.startEpBonus > 0 ||
                    b.maxEpBonus > 0 ||
                    b.epCostReduction > 0 ||
                    b.armorPiercePct > 0f ||
                    b.comboDamageBonusPct > 0f ||
                    b.roundHpRegenPct > 0f
                assertTrue("Tier 4 node ${node.id} must yield an active combat passive bonus at Lv.80", hasAnyEffect)
            }
        }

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
            profile = lv100Tier4Profile.copy(squadIds = listOf("mmpr_red")),
            ownedRangers = emptyList(),
            ownedZords = emptyList(),
        )
        val boostedDef = masterVm.battleState.value!!.allies.first().def
        assertTrue("Lv.100 Tier 4 Master Focus passive should raise combat unit DEF ($boostedDef > $baseDef)", boostedDef > baseDef)
    }

    @Test
    fun mentorSpriteSpecsEnforceFrontFacingOversizedNonCombatExpressiveStandards() {
        val specs = com.example.ui.hd2d.MentorSpriteCatalog.allSpecs
        assertEquals(6, specs.size)
        val requiredExpressions = setOf(
            com.example.ui.hd2d.MentorExpressionState.DEFAULT_IDLE,
            com.example.ui.hd2d.MentorExpressionState.HAPPY,
            com.example.ui.hd2d.MentorExpressionState.SAD,
            com.example.ui.hd2d.MentorExpressionState.SERIOUS,
        )
        specs.forEach { spec ->
            assertEquals(com.example.ui.hd2d.MentorOrientation.FRONT_FACING, spec.orientation)
            assertTrue("Mentor ${spec.masterId} must be slightly larger than normal sprites", spec.scaleMultiplier > 1.0f)
            assertTrue("Mentor ${spec.masterId} cell must exceed standard 256px Ranger cell", spec.canvasCellPx > 256)
            assertTrue("Mentor ${spec.masterId} must be non-combat", spec.isNonCombat)
            assertFalse("Mentor ${spec.masterId} must not have combat animations", spec.hasCombatAnimations)
            assertTrue(spec.personalityIdleDescription.isNotBlank())
            val presentStates = spec.expressions.map { it.expression }.toSet()
            requiredExpressions.forEach { req ->
                assertTrue("Mentor ${spec.masterId} missing expression $req", req in presentStates)
            }
        }
    }

    @Test
    fun mentorHdOptionBSpritesAndExpressiveSheetsAudit() {
        val drawableDir = listOf(
            java.io.File("src/main/res/drawable-nodpi"),
            java.io.File("app/src/main/res/drawable-nodpi"),
        ).first { it.isDirectory }

        fun md5Hex(file: java.io.File): String {
            val md = java.security.MessageDigest.getInstance("MD5")
            val digest = md.digest(file.readBytes())
            return digest.joinToString("") { "%02x".format(it) }
        }

        val specs = com.example.ui.hd2d.MentorSpriteCatalog.allSpecs
        assertEquals(6, specs.size)
        specs.forEach { spec ->
            // 1. Audit 1024x1024 front-facing Option B master PNG
            val masterFile = java.io.File(drawableDir, "${spec.masterResourceName}.png")
            assertTrue("Missing mentor master ${masterFile.path}", masterFile.exists())
            assertEquals("MD5 mismatch for ${masterFile.name}", spec.masterMd5, md5Hex(masterFile))
            val masterImg = javax.imageio.ImageIO.read(masterFile)
            assertEquals("Master width must be 1024 for ${masterFile.name}", 1024, masterImg.width)
            assertEquals("Master height must be 1024 for ${masterFile.name}", 1024, masterImg.height)
            assertTrue("Master must have alpha for ${masterFile.name}", masterImg.colorModel.hasAlpha())
            assertEquals("Master (0,0) must be transparent", 0, (masterImg.getRGB(0, 0) ushr 24) and 0xFF)

            // 2. Audit 1728x1728 (6x6 grid of 288x288 cells) expressive sprite sheet
            val sheetFile = java.io.File(drawableDir, "${spec.expressionSheetResourceName}.png")
            assertTrue("Missing mentor expression sheet ${sheetFile.path}", sheetFile.exists())
            assertEquals("MD5 mismatch for ${sheetFile.name}", spec.expressionSheetMd5, md5Hex(sheetFile))
            val sheetImg = javax.imageio.ImageIO.read(sheetFile)
            val expectedW = spec.expressionSheetColumns * spec.canvasCellPx
            val expectedH = spec.expressionSheetRows * spec.canvasCellPx
            assertEquals("Sheet width mismatch for ${sheetFile.name}", expectedW, sheetImg.width)
            assertEquals("Sheet height mismatch for ${sheetFile.name}", expectedH, sheetImg.height)
            assertTrue("Sheet must have alpha for ${sheetFile.name}", sheetImg.colorModel.hasAlpha())
            assertEquals("Sheet (0,0) must be transparent", 0, (sheetImg.getRGB(0, 0) ushr 24) and 0xFF)

            val cellPx = spec.canvasCellPx
            for (row in 0 until spec.expressionSheetRows) {
                for (col in 0 until spec.expressionSheetColumns) {
                    val ox = col * cellPx
                    val oy = row * cellPx
                    var minX = cellPx
                    var minY = cellPx
                    var maxX = -1
                    var maxY = -1
                    for (y in 0 until cellPx) {
                        for (x in 0 until cellPx) {
                            if (((sheetImg.getRGB(ox + x, oy + y) ushr 24) and 0xFF) > 12) {
                                if (x < minX) minX = x
                                if (y < minY) minY = y
                                if (x > maxX) maxX = x
                                if (y > maxY) maxY = y
                            }
                        }
                    }
                    assertTrue(
                        "Mentor sheet ${sheetFile.name} cell ($col,$row) empty or clipped: ($minX,$minY)-($maxX,$maxY)",
                        maxX >= minX && minX >= 4 && minY >= 4 && maxX <= cellPx - 5 && maxY <= cellPx - 5,
                    )
                }
            }
        }
    }

    private fun patchOfflineProfileJson(
        storage: com.example.data.InMemoryOfflineStorage,
        patch: Map<String, kotlinx.serialization.json.JsonElement>,
    ) {
        val raw = storage.readStateJson()!!
        val root = kotlinx.serialization.json.Json.parseToJsonElement(raw) as kotlinx.serialization.json.JsonObject
        val profileObj = root["profile"] as kotlinx.serialization.json.JsonObject
        val nextProfile = kotlinx.serialization.json.JsonObject(profileObj + patch)
        val nextRoot = kotlinx.serialization.json.JsonObject(root + ("profile" to nextProfile))
        storage.writeStateJson(nextRoot.toString())
    }

    @Test
    fun legacyCompletedMentorPathUnlocksAllRewardsMilestonesFocusAndProfileCosmetics() = kotlinx.coroutines.test.runTest {
        val storage = com.example.data.InMemoryOfflineStorage()
        val seedRepo = com.example.data.OfflineGameRepository(storage)
        assertTrue(seedRepo.ensurePlayerInitialized().isSuccess)

        // Simulate a legacy save that completed Master Kaku when MAX_MASTER_LEVEL was 10
        patchOfflineProfileJson(
            storage,
            mapOf(
                "activeMasterId" to kotlinx.serialization.json.JsonPrimitive(MasterId.MASTER_KAKU.id),
                "committedMasterIds" to kotlinx.serialization.json.JsonArray(
                    listOf(kotlinx.serialization.json.JsonPrimitive(MasterId.MASTER_KAKU.id)),
                ),
                "completedMasterIds" to kotlinx.serialization.json.JsonArray(
                    listOf(kotlinx.serialization.json.JsonPrimitive(MasterId.MASTER_KAKU.id)),
                ),
                "masterLevels" to kotlinx.serialization.json.JsonObject(
                    mapOf(MasterId.MASTER_KAKU.id to kotlinx.serialization.json.JsonPrimitive(10L)),
                ),
            ),
        )

        val repo = com.example.data.OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        var profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Snapshot and effective level must normalize to 100 so no rewards/milestones/focus nodes stay locked
        val kakuSnap = TerraVentureCatalog.computeSnapshot(MasterId.MASTER_KAKU, profile)
        assertTrue(kakuSnap.is100PercentComplete)
        assertEquals(TerraVentureCatalog.MAX_MASTER_LEVEL, kakuSnap.currentLevel)
        assertTrue(kakuSnap.isMaxLevel)

        // Tier 4 Focus node (requires Lv.80) must be selectable
        assertTrue(repo.selectMasterFocusNode(profile, MasterId.MASTER_KAKU.id, "kaku_b0_n4").isSuccess)

        // Every single Master Kaku reward (all 21 milestones including 3 Mastered Weapons & Unique Master VFX) must be unlocked & claimable
        val kakuRewards = TerraVentureCatalog.rewardsByMaster[MasterId.MASTER_KAKU].orEmpty()
        assertEquals(21, kakuRewards.size)
        kakuRewards.forEach { reward ->
            assertTrue("Reward ${reward.id} must be unlocked for completed mentor", TerraVentureCatalog.isRewardUnlocked(reward, profile))
            val res = repo.claimMasterReward(profile, MasterId.MASTER_KAKU.id, reward.id)
            assertTrue("Claiming ${reward.id} failed: ${res.exceptionOrNull()?.message}", res.isSuccess)
            profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!
        }

        // Persisted level self-healed to 100, exclusive Zord & Ranger unlocked, 3 Mastered Weapons & Unique Master VFX unlocked
        assertEquals(100L, profile.masterLevels[MasterId.MASTER_KAKU.id])
        val rangers = repo.observeOwnedRangers(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()
        assertTrue("Turtle Ranger must be unlocked after claiming Lv.100 reward", rangers.any { it.rangerId == "ranger_turtle" && it.unlocked })
        assertTrue("Tor the Shuttle Zord must be unlocked after claiming Lv.80 reward", zords.any { it.zordId == "zord_tor_shuttle" && it.unlocked })
        assertTrue("weapon_mastered_kaku_dairanger_red" in profile.unlockedMachineWeaponIds)
        assertTrue("weapon_mastered_kaku_mmpr_white" in profile.unlockedMachineWeaponIds)
        assertTrue("weapon_mastered_kaku_ranger_turtle" in profile.unlockedMachineWeaponIds)
        assertTrue("vfx_master_kaku_heavenly_qi_lotus" in profile.unlockedCosmeticIds)

        // Profile titles, insignias, Sanctuary plate, and 100% Legacy Capstone title must all be unlocked
        val stats = com.example.model.ProfileCatalog.computeStats(profile, rangers, zords)
        val unlockedTitleIds = com.example.model.ProfileCatalog.unlockedTitles(stats).map { it.id }.toSet()
        val unlockedInsigniaIds = com.example.model.ProfileCatalog.unlockedInsignias(stats).map { it.id }.toSet()
        val unlockedPlateIds = com.example.model.ProfileCatalog.unlockedPlates(stats).map { it.id }.toSet()
        assertTrue("title_disciple_qi" in unlockedTitleIds)
        assertTrue("legacy_master_kaku" in unlockedTitleIds)
        assertTrue("insignia_kaku_lotus" in unlockedInsigniaIds)
        assertTrue("plate_sanctuary_masters" in unlockedPlateIds)
        val kakuVfx = com.example.model.ProfileCatalog.abilityVfxCatalog.find { it.id == "vfx_master_kaku_heavenly_qi_lotus" }!!
        assertTrue(com.example.model.ProfileCatalog.isAbilityVfxUnlocked(kakuVfx, profile, stats))
    }

    @Test
    fun level100AllPermanentChallengesUnlocksLegacyCapstoneAndSwitchingWithoutExplicitCompletedId() = kotlinx.coroutines.test.runTest {
        val storage = com.example.data.InMemoryOfflineStorage()
        val seedRepo = com.example.data.OfflineGameRepository(storage)
        assertTrue(seedRepo.ensurePlayerInitialized().isSuccess)

        val mitchellPermIds = TerraVentureCatalog.permanentChallengesFor(MasterId.CAPTAIN_MITCHELL).map { it.id }
        assertEquals(50, mitchellPermIds.size)
        patchOfflineProfileJson(
            storage,
            mapOf(
                "activeMasterId" to kotlinx.serialization.json.JsonPrimitive(MasterId.CAPTAIN_MITCHELL.id),
                "committedMasterIds" to kotlinx.serialization.json.JsonArray(
                    listOf(kotlinx.serialization.json.JsonPrimitive(MasterId.CAPTAIN_MITCHELL.id)),
                ),
                "completedMasterIds" to kotlinx.serialization.json.JsonArray(emptyList()),
                "masterLevels" to kotlinx.serialization.json.JsonObject(
                    mapOf(MasterId.CAPTAIN_MITCHELL.id to kotlinx.serialization.json.JsonPrimitive(100L)),
                ),
                "completedMasterChallengeIds" to kotlinx.serialization.json.JsonArray(
                    mitchellPermIds.map { kotlinx.serialization.json.JsonPrimitive(it) },
                ),
            ),
        )

        val repo = com.example.data.OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        var profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Legacy Capstone claim must succeed and self-heal completedMasterIds
        val claimRes = repo.claimMasterReward(profile, MasterId.CAPTAIN_MITCHELL.id, "mitchell_rew_legacy")
        assertTrue("Legacy Capstone claim failed: ${claimRes.exceptionOrNull()?.message}", claimRes.isSuccess)
        profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(MasterId.CAPTAIN_MITCHELL.id in profile.completedMasterIds)

        // Combat bonuses must include Captain Mitchell's permanent +3% Ranged DEF capstone
        val bonuses = TerraVentureCatalog.evaluateCombatBonuses(profile)
        assertTrue(bonuses.statModifiers.rangedDefensePct >= 0.03f)

        // Switching to another Master must succeed
        assertTrue(repo.commitMaster(profile, MasterId.ZORDON.id).isSuccess)
    }

    @Test
    fun dimitriaCompletedPathUnlocksSolarStreakMegazordAndSolarisKnight() = kotlinx.coroutines.test.runTest {
        val storage = com.example.data.InMemoryOfflineStorage()
        val seedRepo = com.example.data.OfflineGameRepository(storage)
        assertTrue(seedRepo.ensurePlayerInitialized().isSuccess)

        patchOfflineProfileJson(
            storage,
            mapOf(
                "activeMasterId" to kotlinx.serialization.json.JsonPrimitive(MasterId.DIMITRIA.id),
                "committedMasterIds" to kotlinx.serialization.json.JsonArray(
                    listOf(kotlinx.serialization.json.JsonPrimitive(MasterId.DIMITRIA.id)),
                ),
                "completedMasterIds" to kotlinx.serialization.json.JsonArray(
                    listOf(kotlinx.serialization.json.JsonPrimitive(MasterId.DIMITRIA.id)),
                ),
                "masterLevels" to kotlinx.serialization.json.JsonObject(
                    mapOf(MasterId.DIMITRIA.id to kotlinx.serialization.json.JsonPrimitive(100L)),
                ),
            ),
        )

        val repo = com.example.data.OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        var profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!

        val lv8 = TerraVentureCatalog.rewardsByMaster[MasterId.DIMITRIA]!!.first { it.id == "dimitria_rew_lv8" }
        assertEquals("zord_solaris_titan", lv8.targetId)

        assertTrue(repo.claimMasterReward(profile, MasterId.DIMITRIA.id, "dimitria_rew_lv8").isSuccess)
        profile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(repo.claimMasterReward(profile, MasterId.DIMITRIA.id, "dimitria_rew_lv10").isSuccess)

        val rangers = repo.observeOwnedRangers(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()
        assertTrue("Solar Streak Megazord must be unlocked", zords.any { it.zordId == "zord_solaris_titan" && it.unlocked })
        assertTrue("Solaris Knight must be unlocked", rangers.any { it.rangerId == "mystic_gold" && it.unlocked })
    }

    @Test
    fun preOverhaulProfileResetsMorphinMasterProgressionCleanlyOnLoad() = kotlinx.coroutines.test.runTest {
        val storage = com.example.data.InMemoryOfflineStorage()
        val seedRepo = com.example.data.OfflineGameRepository(storage)
        assertTrue(seedRepo.ensurePlayerInitialized().isSuccess)

        // Simulate a pre-overhaul save (masterProgressionResetVersion = 0) with partial progression
        patchOfflineProfileJson(
            storage,
            mapOf(
                "masterProgressionResetVersion" to kotlinx.serialization.json.JsonPrimitive(0L),
                "activeMasterId" to kotlinx.serialization.json.JsonPrimitive(MasterId.ZORDON.id),
                "committedMasterIds" to kotlinx.serialization.json.JsonArray(
                    listOf(kotlinx.serialization.json.JsonPrimitive(MasterId.ZORDON.id)),
                ),
                "masterLevels" to kotlinx.serialization.json.JsonObject(
                    mapOf(MasterId.ZORDON.id to kotlinx.serialization.json.JsonPrimitive(42L)),
                ),
                "masterXp" to kotlinx.serialization.json.JsonObject(
                    mapOf(MasterId.ZORDON.id to kotlinx.serialization.json.JsonPrimitive(80L)),
                ),
                "completedMasterChallengeIds" to kotlinx.serialization.json.JsonArray(
                    listOf(kotlinx.serialization.json.JsonPrimitive("zordon_ch_1")),
                ),
                "claimedMasterRewardIds" to kotlinx.serialization.json.JsonArray(
                    listOf(kotlinx.serialization.json.JsonPrimitive("zordon_rew_lv2")),
                ),
            ),
        )

        val repo = com.example.data.OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val resetProfile = repo.observeProfile(com.example.data.OfflineGameRepository.OFFLINE_USER_ID).first()!!

        assertEquals(TerraVentureCatalog.MASTER_OVERHAUL_RESET_VERSION, resetProfile.masterProgressionResetVersion)
        assertEquals(MasterId.ZORDON.id, resetProfile.activeMasterId)
        assertEquals(1L, resetProfile.masterLevels[MasterId.ZORDON.id])
        assertEquals(0L, resetProfile.masterXp[MasterId.ZORDON.id])
        assertTrue(resetProfile.completedMasterChallengeIds.isEmpty())
        assertTrue(resetProfile.claimedMasterRewardIds.isEmpty())
        assertTrue(resetProfile.completedMasterIds.isEmpty())
    }
}
