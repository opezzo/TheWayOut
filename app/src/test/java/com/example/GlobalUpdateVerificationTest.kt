package com.example

import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.CombatStats
import com.example.model.EndlessArenaCatalog
import com.example.model.EndlessArenaKind
import com.example.model.EnemyNineStatResolver
import com.example.model.EnemyTemplate
import com.example.model.ExpeditionCatalog
import com.example.model.ExpeditionDifficulty
import com.example.model.ExpeditionEngine
import com.example.model.ExpeditionPassCatalog
import com.example.model.GameCatalog
import com.example.model.GemColor
import com.example.model.GridDungeonChallengeCatalog
import com.example.model.GridDungeonMode
import com.example.model.GridDungeonRewardBundle
import com.example.model.OpponentTier
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.RangerNineStatCatalog
import com.example.model.RewardCardVisualKind
import com.example.model.SecureRewardClaimEngine
import com.example.model.SpecialOpsCatalog
import com.example.model.SpecialOpsDifficulty
import com.example.model.SpecialOpsWeaponCatalog
import com.example.model.StatRebalanceRules
import com.example.model.ZordMaterialId
import com.example.model.ZordNineStatCatalog
import com.example.ui.components.CanonicalResourceCatalog
import com.example.ui.components.CanonicalResourceKind
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * End-to-end verification test suite covering all 10 coordinated systems of the
 * Ranger Saga Global Update.
 */
class GlobalUpdateVerificationTest {

    // =========================================================================
    // 1. GLOBAL COMBAT STAT REBALANCE
    // =========================================================================

    @Test
    fun statRebalance_preservesRanger50Pct_reducesZord40Pct_floorsAdditiveBeforeSum_boostsEnemy15PctOnce() {
        // 1a. Ranger base stats preserve existing 50% reduction (never applied twice)
        val rawRangerBase = CombatStats(1400, 110, 100, 150, 90, 130, 88, 140, 92)
        val mmprRedBase = RangerNineStatCatalog.baseStatsFor("mmpr_red")
        assertTrue(mmprRedBase.hp in 450..1200) // ~50% band, never crashed to 25% (~200)

        // 1b. Zord & Megazord base stats reduced by 40% (* 0.60) applied EXACTLY ONCE
        val rawDino = ZordNineStatCatalog.rawUnscaledBaseStatsFor("zord_dino_megazord")
        val scaledDino = ZordNineStatCatalog.baseStatsFor("zord_dino_megazord")
        assertEquals((rawDino.hp * 0.60f).roundToInt(), scaledDino.hp)
        assertEquals((rawDino.attack * 0.60f).roundToInt(), scaledDino.attack)
        assertEquals((rawDino.defense * 0.60f).roundToInt(), scaledDino.defense)
        assertEquals((rawDino.specialAttack * 0.60f).roundToInt(), scaledDino.specialAttack)
        assertNotEquals((rawDino.hp * 0.36f).roundToInt(), scaledDino.hp) // Prove NOT applied twice

        // 1c. Individual additive bonuses reduced by 25% via FLOOR(original * 0.75) BEFORE combining
        // Critical edge check: +10 + +10 individually -> FLOOR(7.5) + FLOOR(7.5) = 7 + 7 = 14 (NOT FLOOR(15) = 15)
        val bonusA = StatRebalanceRules.floorAdditiveInt(10)
        val bonusB = StatRebalanceRules.floorAdditiveInt(10)
        assertEquals(7, bonusA)
        assertEquals(14, bonusA + bonusB)
        assertEquals(0.07f, StatRebalanceRules.floorAdditivePct(0.10f), 0.0001f)
        assertEquals(0.03f, StatRebalanceRules.floorAdditivePct(0.05f), 0.0001f)

        // Verify Challenge Weapon Perks & Arena Perks expose FLOOR(original * 0.75) effective bonuses
        val mmbWeapon = GridDungeonChallengeCatalog.challengeWeaponById("weapon_mmb_challenge_mmpr_red")!!
        val lunarEdge = mmbWeapon.selectablePerkPool.first { it.id == "mmb_perk_red_edge" } // rawAtk=52 -> 39
        assertEquals(39, lunarEdge.effectiveAtkBonus)

        // 1d. Enemy stats increased by +15% independently and applied ONCE
        val testEnemy = EnemyTemplate("test_putty", "Putty Patrol", false, 1000, 100, 50, 100, androidx.compose.ui.graphics.Color.Gray, OpponentTier.MINOR)
        val rawEnemy = CombatStats(1000, 100, 100, 100, 50, 90, 50, 95, 50)
        val onceEnemy = StatRebalanceRules.scaleEnemyStats(rawEnemy)
        assertEquals(1150, onceEnemy.hp)
        assertEquals(115, onceEnemy.attack)
        val resolvedEnemy = EnemyNineStatResolver.baseStatsFor(testEnemy)
        val resolvedSecondCall = EnemyNineStatResolver.baseStatsFor(testEnemy)
        assertEquals(resolvedEnemy, resolvedSecondCall) // Deterministic / never compounds
    }

    // =========================================================================
    // 2. MASTER DIFFICULTY (SPECIAL OPS & EXPEDITIONS)
    // =========================================================================

    @Test
    fun masterDifficulty_specialOpsStartsAt15kWithWeeklyDebuffs_expeditionsStartsAt15kWith25PctBonusAndNoDebuffs() {
        val activeOps = SpecialOpsCatalog.activeOperationsForWeek("2026-W48")
        assertEquals(6, activeOps.size)
        val firstOp = activeOps.first()
        val masterPr = SpecialOpsCatalog.recommendedPowerFor(firstOp, SpecialOpsDifficulty.MASTER)
        assertTrue("Expected >= 15,000 PR, got $masterPr", masterPr >= 15_000)

        // Weekly deterministic debuff for Special Ops Master Difficulty
        val debuffWeekA1 = SpecialOpsCatalog.weeklyMasterDebuffFor(firstOp.id, "2026-W48")
        val debuffWeekA2 = SpecialOpsCatalog.weeklyMasterDebuffFor(firstOp.id, "2026-W48")
        assertEquals(debuffWeekA1.id, debuffWeekA2.id) // Consistent throughout the week

        // Verify refresh across weekly rotations (check across week range so at least one rotation shifts debuff)
        val weekDebuffs = (1..20).map { w ->
            SpecialOpsCatalog.weeklyMasterDebuffFor(firstOp.id, "2026-W${10 + w}").id
        }.toSet()
        assertTrue("Weekly debuff pool must refresh across weeks", weekDebuffs.size > 1)

        val playableMaster = SpecialOpsCatalog.buildPlayableMission(firstOp, SpecialOpsDifficulty.MASTER, "2026-W48")
        assertTrue(playableMaster.subtitle.contains("MASTER DEBUFF: ${debuffWeekA1.title}"))

        // Expeditions Master Difficulty was removed from Expeditions ONLY; Special Ops Master remains above.
        assertEquals(
            listOf(
                ExpeditionDifficulty.STANDARD,
                ExpeditionDifficulty.VETERAN,
                ExpeditionDifficulty.ELITE,
                ExpeditionDifficulty.OVERDRIVE,
            ),
            ExpeditionDifficulty.entries,
        )
        assertEquals(ExpeditionDifficulty.OVERDRIVE, ExpeditionDifficulty.fromKey("master"))
        assertTrue(ExpeditionDifficulty.isLegacyMasterKey("MASTER"))

        val baseExp = ExpeditionCatalog.allExpeditions.first()
        val overdrivePr = ExpeditionEngine.targetPowerFor(baseExp, ExpeditionDifficulty.OVERDRIVE)
        assertTrue(overdrivePr > ExpeditionEngine.targetPowerFor(baseExp, ExpeditionDifficulty.ELITE))
        val ownedR = OwnedRanger(rangerId = "mmpr_red", unlocked = true, level = 80L, stars = 5L)
        val ownedZ = OwnedZord(zordId = "zord_dino_megazord", unlocked = true, level = 80L, stars = 5L)
        val overdrivePreview = ExpeditionEngine.evaluateDeployment(
            expedition = baseExp,
            difficulty = ExpeditionDifficulty.OVERDRIVE,
            rangerId = "mmpr_red",
            zordId = "zord_dino_megazord",
            ownedRangers = listOf(ownedR),
            ownedZords = listOf(ownedZ),
            profile = PlayerProfile(),
        )
        assertEquals(overdrivePr, overdrivePreview.targetPower)
        assertTrue(overdrivePreview.powerCoins >= 80)
    }

    // =========================================================================
    // 3 & 4. GRID DUNGEON CHALLENGE MODE & 3 MMB CHALLENGE WEAPONS
    // =========================================================================

    @Test
    fun gridDungeonChallengeMode_scalesFrom15kWith3ModifiersAnd3MmbOnlyChallengeWeapons() = runTest {
        val mmbId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID
        val pool = GridDungeonChallengeCatalog.modifiersForDungeon(mmbId)
        assertTrue(pool.size >= 5)

        // Combination capped at 3 modifiers
        val chosenIds = listOf(
            "mod_mmb_orbital_overclock",
            "mod_mmb_lunar_emp",
            "mod_mmb_orbital_lockdown",
            "mod_mmb_cog_plating", // 4th should be dropped
        )
        val sanitized = GridDungeonChallengeCatalog.sanitizeSelectedModifiers(mmbId, chosenIds)
        assertEquals(3, sanitized.size)

        // 15,000 PR baseline + scaling
        val prF1R0 = GridDungeonChallengeCatalog.targetChallengePowerRating(floorNumber = 1, roomOrder = 0, isBoss = false)
        val prF3R4Boss = GridDungeonChallengeCatalog.targetChallengePowerRating(floorNumber = 3, roomOrder = 4, isBoss = true)
        assertEquals(15_000, prF1R0)
        assertTrue(prF3R4Boss > prF1R0)

        // Independent +25% reward pool bonus + separate modifier scaling (NOT compounded!)
        // Selected mod bonuses: 0.15 + 0.22 + 0.35 = 0.72 -> on base 1000: 1000 + 250 + 720 = 1970 (compounded would be 1000*1.25*1.72 = 2150!)
        val scaledCredits = GridDungeonChallengeCatalog.scaleChallengeRewardAmount(
            baseValue = 1000L,
            isChallengeMode = true,
            dungeonId = mmbId,
            selectedModifierIds = sanitized,
        )
        assertEquals(1970L, scaledCredits)
        assertEquals(1000L, GridDungeonChallengeCatalog.scaleChallengeRewardAmount(1000L, false, mmbId, sanitized))

        // Exactly 3 Challenge Weapons from MMB drop pool
        val challengeWeapons = GridDungeonChallengeCatalog.allChallengeWeapons
        assertEquals(3, challengeWeapons.size)
        challengeWeapons.forEach { w ->
            assertEquals(mmbId, w.dungeonId)
            assertTrue(w.selectablePerkPool.size >= 3)
            assertEquals(3, w.defaultSelectedPerkIds.size)
            // MMB-only passive MUST activate inside MMB and MUST return null anywhere else
            assertNotNull(GridDungeonChallengeCatalog.activeMmbPassiveFor(w.id, isInMachineMoonBase = true))
            assertNull(GridDungeonChallengeCatalog.activeMmbPassiveFor(w.id, isInMachineMoonBase = false))
        }

        // Persist Challenge Clear & Perk selection via repository
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized()
        var p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val bundle = GridDungeonRewardBundle(
            sourceTitle = "Machine Moon Base Challenge Clear",
            gridDungeonCreditsEarned = 400,
            powerCoinsEarned = 1000,
            zordCrystalsEarned = emptyMap(),
            droppedMachineWeaponId = null,
            duplicateWeaponConvertedCredits = 0,
            bonusMaterialsEarned = mapOf(ZordMaterialId.X to 2),
            bonusSuperChargedCrystals = 20,
        )
        val scaledBundle = GridDungeonChallengeCatalog.scaleChallengeRewardBundle(bundle, true, mmbId, sanitized)
        val droppedId = challengeWeapons.first().id
        val clearRes = repo.recordGridDungeonChallengeClear(p, mmbId, "boss_machine_king_mondo", sanitized, scaledBundle, droppedId, "2026-W48")
        assertTrue(clearRes.isSuccess)
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(1L, p.gridDungeonChallengeClears[mmbId])
        assertTrue(droppedId in p.unlockedMachineWeaponIds)
        assertTrue(GridDungeonChallengeCatalog.TITLE_LUNAR_BREAKER in p.unlockedCosmeticIds)
        assertTrue(GridDungeonChallengeCatalog.TITLE_MACHINE_SOVEREIGN in p.unlockedCosmeticIds)
        assertTrue(GridDungeonChallengeCatalog.INSIGNIA_LUNAR_APEX_SIGIL in p.unlockedCosmeticIds)
    }

    // =========================================================================
    // 5. SPECIAL OPS 18 PERMANENT EXCLUSIVE BLACK-OPS WEAPONS
    // =========================================================================

    @Test
    fun specialOpsExclusiveWeapons_all18MissionsAssignedUniquelyPermanentlyWithNoMmbPassive() {
        val rotatingOps = SpecialOpsCatalog.allRotatingOperations
        assertEquals(18, rotatingOps.size)
        val defaultMap = SpecialOpsWeaponCatalog.defaultPermanentAssignments()
        assertEquals(18, defaultMap.size)
        assertEquals(18, defaultMap.values.toSet().size) // Zero duplicate weapon assignments across 18 missions

        rotatingOps.forEach { op ->
            val assigned = SpecialOpsWeaponCatalog.assignedWeaponForMission(op.id, defaultMap)
            assertNotNull("Mission ${op.id} missing assigned Spec Ops weapon", assigned)
            assertFalse(assigned!!.isSoloArenaExclusive)
            assertTrue(assigned.masterDropChancePct in 1..50) // Percentage-based, never guaranteed
            assertFalse(assigned.hasMachineMoonBasePassive)
            assertNull(GridDungeonChallengeCatalog.activeMmbPassiveFor(assigned.id, isInMachineMoonBase = true))
        }

        // Changing weeks does NOT alter permanent mission-to-weapon assignments
        val weekAOps = SpecialOpsCatalog.activeOperationsForWeek("2026-W48")
        val weekBOps = SpecialOpsCatalog.activeOperationsForWeek("2026-W49")
        assertNotEquals(weekAOps.map { it.id }, weekBOps.map { it.id })
        val persistedAssignments = SpecialOpsWeaponCatalog.ensureCompleteAssignments(defaultMap)
        assertEquals(defaultMap, persistedAssignments)
    }

    // =========================================================================
    // 6 & 7. ENDLESS ARENA REDESIGN + BLACK SABA SOLO EXCLUSIVITY + BLACK TIGER MEGAZORD
    // =========================================================================

    @Test
    fun endlessArenaAndBlackSaba_enforceSoloVsTrioPools_soloOnlyBlackSabaDrop_andAutoBlackTigerMegazord() = runTest {
        // Distinct continuous survival configurations
        assertEquals(1, EndlessArenaKind.SOLO.maxRangers)
        assertFalse(EndlessArenaKind.SOLO.allowZords)
        assertEquals(3, EndlessArenaKind.THREE_RANGER.maxRangers)
        assertTrue(EndlessArenaKind.THREE_RANGER.allowZords)

        // Progressive waves: Elite every 3 waves, Boss every 5 waves, progressive PR
        val soloW1 = EndlessArenaCatalog.generateWave(EndlessArenaKind.SOLO, 1, "2026-W48")
        val soloW3 = EndlessArenaCatalog.generateWave(EndlessArenaKind.SOLO, 3, "2026-W48")
        val soloW5 = EndlessArenaCatalog.generateWave(EndlessArenaKind.SOLO, 5, "2026-W48")
        assertTrue(soloW3.isEliteWave)
        assertTrue(soloW5.isBossMilestone)
        assertTrue(soloW5.targetPowerRating > soloW3.targetPowerRating)
        assertTrue(soloW3.targetPowerRating > soloW1.targetPowerRating)

        // Distinct Solo vs Three-Ranger roguelite perk pools
        val soloIds = EndlessArenaCatalog.soloPerkPool.map { it.id }.toSet()
        val trioIds = EndlessArenaCatalog.threeRangerPerkPool.map { it.id }.toSet()
        assertTrue(soloIds.intersect(trioIds).isEmpty())
        assertEquals(3, EndlessArenaCatalog.rollThreePerkChoices(EndlessArenaKind.SOLO, 2, 123L).size)
        assertEquals(3, EndlessArenaCatalog.rollThreePerkChoices(EndlessArenaKind.THREE_RANGER, 2, 123L).size)

        // Black Saba drop channel strictly 0.0% in Three-Ranger Arena, > 0% at Solo Arena milestones (Wave 4+)
        assertEquals(0.0, EndlessArenaCatalog.blackSabaDropChancePct(EndlessArenaKind.THREE_RANGER, 6), 0.0001)
        assertEquals(0.0, EndlessArenaCatalog.blackSabaDropChancePct(EndlessArenaKind.SOLO, 2), 0.0001)
        assertTrue(EndlessArenaCatalog.blackSabaDropChancePct(EndlessArenaKind.SOLO, 4) > 0.0)
        for (seed in 1..250) {
            val trioDrops = EndlessArenaCatalog.rollMilestoneWeaponDrops(
                kind = EndlessArenaKind.THREE_RANGER,
                clearedWave = 8,
                alreadyOwnedOrDroppedIds = emptySet(),
                rng = Random(seed),
            )
            assertFalse(SpecialOpsWeaponCatalog.BLACK_SABA_ID in trioDrops)
        }

        // Black Saba has NO Machine Moon Base passive
        val blackSaba = SpecialOpsWeaponCatalog.weaponById(SpecialOpsWeaponCatalog.BLACK_SABA_ID)!!
        assertTrue(blackSaba.isSoloArenaExclusive)
        assertFalse(blackSaba.hasMachineMoonBasePassive)
        assertNull(GridDungeonChallengeCatalog.activeMmbPassiveFor(blackSaba.id, isInMachineMoonBase = true))

        // Automatic Black Tiger Megazord activation check (shared alternate form, NOT a separate Megazord)
        assertEquals(1, GameCatalog.zords.count { it.id == SpecialOpsWeaponCatalog.WHITE_TIGER_MEGAZORD_ID })
        assertNull(GameCatalog.zords.firstOrNull { it.id == "zord_black_tiger_megazord" })
        val whiteWithoutSaba = OwnedRanger(rangerId = "mmpr_white", unlocked = true, equippedAlternateWeaponId = "")
        val whiteWithSaba = OwnedRanger(rangerId = "mmpr_white", unlocked = true, equippedAlternateWeaponId = SpecialOpsWeaponCatalog.BLACK_SABA_ID)
        assertFalse(
            SpecialOpsWeaponCatalog.shouldActivateBlackTigerMegazord(
                zordId = SpecialOpsWeaponCatalog.WHITE_TIGER_MEGAZORD_ID,
                squadIds = listOf("mmpr_white"),
                ownedRangers = listOf(whiteWithoutSaba),
                profile = null,
            ),
        )
        assertTrue(
            SpecialOpsWeaponCatalog.shouldActivateBlackTigerMegazord(
                zordId = SpecialOpsWeaponCatalog.WHITE_TIGER_MEGAZORD_ID,
                squadIds = listOf("mmpr_white"),
                ownedRangers = listOf(whiteWithSaba),
                profile = null,
            ),
        )

        // Repository boundary rejects Black Saba if tampered into Three-Ranger run, grants once in Solo run
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized()
        var p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val tamperedTrioReward = EndlessArenaCatalog.computeFinalRewards(
            kind = EndlessArenaKind.THREE_RANGER,
            wavesCleared = 6,
            earnedWeaponIds = listOf(SpecialOpsWeaponCatalog.BLACK_SABA_ID),
            runId = "trio_run_tamper_1",
        )
        assertTrue(repo.recordEndlessArenaRunFinalization(p, tamperedTrioReward).isSuccess)
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertFalse(SpecialOpsWeaponCatalog.BLACK_SABA_ID in p.unlockedMachineWeaponIds)

        // Duplicate finalization with same runId is rejected
        assertTrue(repo.recordEndlessArenaRunFinalization(p, tamperedTrioReward).isFailure)

        // Valid Solo Arena run finalizes Black Saba
        val soloSabaReward = EndlessArenaCatalog.computeFinalRewards(
            kind = EndlessArenaKind.SOLO,
            wavesCleared = 8,
            earnedWeaponIds = listOf(SpecialOpsWeaponCatalog.BLACK_SABA_ID),
            runId = "solo_run_valid_1",
        )
        assertTrue(repo.recordEndlessArenaRunFinalization(p, soloSabaReward).isSuccess)
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(SpecialOpsWeaponCatalog.BLACK_SABA_ID in p.unlockedMachineWeaponIds)
        assertEquals(8L, p.endlessArenaBestWave[EndlessArenaKind.SOLO.key])
    }

    // =========================================================================
    // 8. TOWER BATTLE PASS INTERFACE & INDIVIDUAL MILESTONE SECURITY
    // =========================================================================

    @Test
    fun towerBattlePass_mapsAssociatedPassesCorrectlyAndEnforcesIndividualMilestoneClaims() = runTest {
        assertNotNull(BattlePassCatalog.battlePassForTower(BattleTowerId.STANDARD))
        assertNotNull(BattlePassCatalog.battlePassForTower(BattleTowerId.ADVANCED))
        assertNotNull(BattlePassCatalog.battlePassForTower(BattleTowerId.GALAXY_STRATOFORCE))
        assertNotNull(BattlePassCatalog.battlePassForTower(BattleTowerId.AQUITAR_RED_SPIRE))
        assertNotNull(BattlePassCatalog.battlePassForTower(BattleTowerId.AQUITAR_BLACK_ABYSS))
        assertNull(BattlePassCatalog.battlePassForTower(BattleTowerId.EXPERT_LORD_ZEDD))

        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized()
        var p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val milestoneFloor = 50
        val coinsBefore = p.powerCoins
        // Cannot claim Floor 50 milestone when Floor 50 hasn't been cleared (zero auto-grant)
        val preClearClaim = repo.claimTowerMilestone(p, BattleTowerId.STANDARD, milestoneFloor)
        assertTrue(preClearClaim.isFailure)
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(coinsBefore, p.powerCoins)

        // Clear Floor 50 cleanly via tower outcome recording — verify ZERO auto-grant on clear, then claim once
        assertTrue(repo.recordBattleTowerOutcome(p, BattleTowerId.STANDARD, milestoneFloor, true, emptyList(), false, false).isSuccess)
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertFalse("Milestone must NOT be auto-claimed on floor clear", "tower_standard_f50" in p.claimedTowerMilestones)
        assertTrue(repo.claimTowerMilestone(p, BattleTowerId.STANDARD, milestoneFloor).isSuccess)
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val coinsAfterClaim = p.powerCoins
        assertTrue(coinsAfterClaim > coinsBefore)

        // Duplicate claim of Floor 50 is strictly rejected
        assertTrue(repo.claimTowerMilestone(p, BattleTowerId.STANDARD, milestoneFloor).isFailure)
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(coinsAfterClaim, p.powerCoins)
    }

    // =========================================================================
    // 9. GLOBAL REWARD INTEGRITY & EXACT 7-STEP EXPEDITION PASS 500-LEVEL EXPLOIT TEST
    // =========================================================================

    @Test
    fun expeditionBattlePassExploitRepro_zeroXpGrantsNothingAcross500LevelsAndEnforcesLedgerIntegrity() = runTest {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized()

        // Step 1: Start player profile with 0 Expedition Pass XP
        var p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val baselineCoins = p.powerCoins
        val baselineCrystals = p.morphinCrystals
        val baselineGems = p.expeditionGems
        assertEquals(0L, p.expeditionPassXp)
        assertTrue(p.claimedExpeditionPassLevels.isEmpty())

        // Step 2: Open Expedition Battle Pass state snapshot (must yield Level 0, 0 rewards granted)
        val openSnap = ExpeditionPassCatalog.computeSnapshot(p)
        assertEquals(0, openSnap.currentLevel)
        assertEquals(0, openSnap.totalClaimableCount)

        // Step 3: Attempt to claim ALL levels 1..500 at 0 XP — EVERY ONE MUST BE REJECTED
        for (lvl in 1..ExpeditionPassCatalog.MAX_LEVEL) {
            val res = repo.claimExpeditionPassLevel(p, lvl)
            assertTrue("Level $lvl unexpectedly succeeded at 0 XP!", res.isFailure)
        }

        // Step 4: Attempt bulk Claim All — MUST FAIL with zero auto-grants
        val claimAllAtZero = repo.claimAllExpeditionPassRewards(p)
        assertTrue(claimAllAtZero.isFailure)

        // Step 5: Verify currencies and claims remained 100% untouched
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(baselineCoins, p.powerCoins)
        assertEquals(baselineCrystals, p.morphinCrystals)
        assertEquals(baselineGems, p.expeditionGems)
        assertTrue(p.claimedExpeditionPassLevels.isEmpty())

        // Step 6: Earn legitimate XP -> claimed ONCE, unreached rejected, duplicate rejected via persistent ledger
        val xpForLv3 = ExpeditionPassCatalog.cumulativeXpForLevel(3)
        val expDef = ExpeditionCatalog.allExpeditions.first()
        val myRangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val myZords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        val starterRangerId = p.squadIds.first()
        var safetyIterations = 0
        while (p.expeditionPassXp < xpForLv3 && safetyIterations < 25) {
            assertTrue(repo.deployExpedition(p, myRangers, myZords, expDef.id, ExpeditionDifficulty.STANDARD, starterRangerId, "zord_dino_megazord", nowMs = 1_000L + safetyIterations * 1000L).isSuccess)
            p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
            assertTrue(repo.claimExpedition(p, myRangers, myZords, expDef.id, nowMs = 5_000_000L + safetyIterations * 1000L).isSuccess)
            p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
            safetyIterations++
        }
        val currentEarnedLvl = ExpeditionPassCatalog.computeSnapshot(p).currentLevel
        assertTrue("Expected earned level >= 1, got $currentEarnedLvl", currentEarnedLvl >= 1)

        // Claim Lv. 1 legitimately -> succeeds
        assertTrue(repo.claimExpeditionPassLevel(p, 1).isSuccess)
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val coinsAfterLv1 = p.powerCoins
        assertTrue(SecureRewardClaimEngine.expeditionPassLevelClaimId(1) in p.claimedRewardLedger)

        // Re-claiming Lv. 1 -> strictly rejected via persistent ledger
        assertTrue(repo.claimExpeditionPassLevel(p, 1).isFailure)
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(coinsAfterLv1, p.powerCoins)

        // Unreached high level (e.g. Lv 500) -> strictly rejected
        assertTrue(repo.claimExpeditionPassLevel(p, 500).isFailure)

        // Step 7: Safe profile repair fixes corrupted state (negative XP & impossible claims)
        // WITHOUT wiping legitimate currencies or weapon unlocks!
        val corrupted = PlayerProfile(
            expeditionPassXp = -50L,
            powerCoins = 9999L,
            unlockedMachineWeaponIds = listOf("weapon_specops_mmpr_red"),
            claimedExpeditionPassLevels = listOf("EP_1", "EP_500"),
        )
        val repaired = SecureRewardClaimEngine.repairProfileIntegrity(corrupted)
        assertEquals(0L, repaired.expeditionPassXp)
        assertTrue(repaired.claimedExpeditionPassLevels.isEmpty())
        assertEquals(9999L, repaired.powerCoins)
        assertTrue("weapon_specops_mmpr_red" in repaired.unlockedMachineWeaponIds)
    }

    // =========================================================================
    // 10. CANONICAL RESOURCE CONSISTENCY
    // =========================================================================

    @Test
    fun canonicalResourceRegistry_mapsEveryCurrencyAndMaterialDistinctly() {
        val kinds = listOf(
            CanonicalResourceKind.POWER_COINS,
            CanonicalResourceKind.MORPHIN_CRYSTALS,
            CanonicalResourceKind.GRID_CREDS,
            CanonicalResourceKind.SPEC_OPS_CRYSTALS,
            CanonicalResourceKind.EXPEDITION_GEMS,
            CanonicalResourceKind.SUPPLY_KEYS,
            CanonicalResourceKind.UPGRADE_CORES,
            CanonicalResourceKind.ZORD_ALLOY_XA,
            CanonicalResourceKind.ZORD_MAT_X,
            CanonicalResourceKind.ZORD_MAT_Y,
            CanonicalResourceKind.ZORD_MAT_Z,
            CanonicalResourceKind.PASS_XP,
        )
        assertEquals(kinds.size, kinds.map { it.displayName }.toSet().size)
        assertEquals(CanonicalResourceKind.ZORD_MAT_X, CanonicalResourceCatalog.fromZordMaterial(ZordMaterialId.X))
        assertEquals(CanonicalResourceKind.ZORD_MAT_Y, CanonicalResourceCatalog.fromZordMaterial(ZordMaterialId.Y))
        assertEquals(CanonicalResourceKind.ZORD_MAT_Z, CanonicalResourceCatalog.fromZordMaterial(ZordMaterialId.Z))
        assertEquals(CanonicalResourceKind.ZORD_ALLOY_XA, CanonicalResourceCatalog.fromZordMaterial(ZordMaterialId.X_A))
        assertEquals("Zord Alloy", ZordMaterialId.X_A.label)
        assertEquals("Zord Alloy", ZordMaterialId.X_A.code)
        assertEquals("Zord Alloy", CanonicalResourceKind.ZORD_ALLOY_XA.displayName)
        assertEquals("Zord Alloy", CanonicalResourceKind.ZORD_ALLOY_XA.shortName)
        assertTrue(com.example.model.MaterialFarmingCatalog.materialEvents.none {
            it.title.contains("X-A", ignoreCase = true) ||
                it.subtitle.contains("X-A", ignoreCase = true) ||
                it.rewardSummary.contains("X-A", ignoreCase = true)
        })
        assertEquals("Zord Alloy Quarry", com.example.model.MaterialFarmingCatalog.materialEvents.first { it.id == "mat_farm_xazord_crystals" }.title)
        assertEquals("Zord Alloys", com.example.model.CredResourceExchangeCatalog.allOffers.first { it.id == "cred_ex_zord_alloys" }.title)
        assertEquals(CanonicalResourceKind.GRID_CREDS, CanonicalResourceCatalog.fromRewardVisualKind(RewardCardVisualKind.GRID_CREDS))
        assertEquals(CanonicalResourceKind.COLOR_CRYSTAL, CanonicalResourceCatalog.fromRewardVisualKind(RewardCardVisualKind.COLOR_CRYSTAL))
        assertEquals(GemColor.RED.accent, CanonicalResourceCatalog.accentFor(RewardCardVisualKind.COLOR_CRYSTAL, GemColor.RED))
    }
}
