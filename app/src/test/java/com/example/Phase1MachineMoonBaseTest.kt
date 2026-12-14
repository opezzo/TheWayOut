package com.example

import com.example.combat.BattleMode
import com.example.combat.BattleState
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.AdditiveStatModifiers
import com.example.model.AdditiveStatPipeline
import com.example.model.CombatStats
import com.example.model.DamageCategory
import com.example.model.EnemyNineStatResolver
import com.example.model.GameCatalog
import com.example.model.GridDungeonCatalog
import com.example.model.GridDungeonChallengeCatalog
import com.example.model.GridDungeonId
import com.example.model.GridDungeonProgressionEngine
import com.example.model.GridDungeonRewardBundle
import com.example.model.GridDungeonShopCatalog
import com.example.model.GridRoomCategory
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.model.MachineWeaponCatalog
import com.example.model.OpponentTier
import com.example.model.OwnedRanger
import com.example.model.PlayerProfile
import com.example.model.RangerNineStatCatalog
import com.example.model.RangerSeason
import com.example.model.StatRebalanceRules
import com.example.model.ZordMaterialId
import com.example.viewmodel.CombatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
class Phase1MachineMoonBaseTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun d4_catalogAudit_preserves74Rooms6Floors6BossesAnd13SecretRooms() {
        val audit = GridDungeonProgressionEngine.auditMachineMoonBaseCatalog()
        assertTrue("Catalog audit failed: ${audit.issues}", audit.isIntegrityValid)
        // Updated for Prompt 1 redesign: 93 rooms across 6 distinct floor architectures (base 74 + 19 optional branch rooms)
        assertEquals(93, audit.totalRooms)
        assertEquals(93, audit.uniqueRoomIds)
        assertEquals(listOf(18, 17, 15, 15, 15, 13), audit.floorRoomCounts)
        assertEquals(6, audit.bossRooms)
        assertEquals(13, audit.secretCategoryRooms)
        assertEquals(13, audit.concealedRooms)
        assertEquals(0, audit.emptyTreasureRooms)
        assertEquals(19, audit.optionalBranchRoomCount)
        assertEquals(6, audit.miniBossRoomCount)
        assertEquals(21, audit.checkpointCount)
        assertEquals(21, audit.uniqueCheckpointVisualIds)
        assertEquals(14, audit.crossFloorConnectionCount)
        assertEquals(6, audit.distinctFloorLayoutCount)
    }

    @Test
    fun d2_bossTiersAndGiantKingMondoChallengeScaling_areAccurateAndBounded() {
        val allBosses = GridDungeonCatalog.bosses
        assertEquals(6, allBosses.size)

        allBosses.forEach { boss ->
            val normalMission = GridDungeonCatalog.buildMissionForBoss(boss)
            val bossEnemies = normalMission.enemies.filter { !it.id.contains("cog") }
            assertTrue("Expected BOSS tier on ${boss.id}", bossEnemies.all { it.tier == OpponentTier.BOSS })
            val cogEnemies = normalMission.enemies.filter { it.id.contains("cog") }
            assertTrue("Expected MINOR tier on Cog guards in ${boss.id}", cogEnemies.all { it.tier == OpponentTier.MINOR })
        }

        val mondoBoss = GridDungeonCatalog.bossById("boss_machine_king_mondo")!!
        val mondoNormal = GridDungeonCatalog.buildMissionForBoss(mondoBoss)
        val giantMondoNormal = mondoNormal.giantBoss
        assertNotNull(giantMondoNormal)
        assertEquals(OpponentTier.GIANT_BOSS, giantMondoNormal!!.tier)
        assertTrue(giantMondoNormal.isGiant)
        assertEquals(4200, giantMondoNormal.hp)

        val mondoChallengeNoMods = GridDungeonChallengeCatalog.buildChallengeMission(
            baseMission = mondoNormal,
            floorNumber = 6,
            roomOrder = 10,
            isBoss = true,
            selectedModifierIds = emptyList(),
        )
        val giantMondoChallenge = mondoChallengeNoMods.giantBoss!!
        assertEquals(OpponentTier.GIANT_BOSS, giantMondoChallenge.tier)
        assertTrue(giantMondoChallenge.isGiant)
        // Base 9,500 * giantProgressScale (~2.006 -> ~19,057), nowhere near ~142k
        assertTrue("Expected giant King Mondo Challenge HP in 15k..35k range, was ${giantMondoChallenge.hp}", giantMondoChallenge.hp in 15_000..35_000)

        val mondoChallengeWithHpMods = GridDungeonChallengeCatalog.buildChallengeMission(
            baseMission = mondoNormal,
            floorNumber = 6,
            roomOrder = 10,
            isBoss = true,
            selectedModifierIds = listOf("mod_mmb_mondo_overdrive", "mod_mmb_orbital_lockdown"),
        )
        // +10% hpMod + 15% bossAllMod = +25% on Giant King Mondo
        val expectedBoostedHp = (giantMondoChallenge.hp * 1.25f).toInt()
        assertTrue(
            "Expected HP+Lockdown giant HP near $expectedBoostedHp, was ${mondoChallengeWithHpMods.giantBoss!!.hp}",
            kotlin.math.abs(mondoChallengeWithHpMods.giantBoss!!.hp - expectedBoostedHp) <= 5,
        )
    }

    @Test
    fun d1_challengeScalingIsIdempotentWith3ModCapAndUncompoundedBonus() = runTest(testDispatcher) {
        val floor1Room = MachineMoonBaseFloorCatalog.floor1.rooms.values.first { it.mission != null }
        val mods = listOf(
            "mod_mmb_orbital_overclock",
            "mod_mmb_cog_plating",
            "mod_mmb_mondo_overdrive",
            "mod_mmb_orbital_lockdown",
        )
        val scaledOnce = GridDungeonChallengeCatalog.buildChallengeMission(
            baseMission = floor1Room.mission!!,
            floorNumber = 1,
            roomOrder = 1,
            isBoss = false,
            selectedModifierIds = mods,
        )
        assertTrue(scaledOnce.title.endsWith("[CHALLENGE]"))
        assertFalse(scaledOnce.title.contains("[CHALLENGE] [CHALLENGE]"))
        val scaledTwice = GridDungeonChallengeCatalog.buildChallengeMission(
            baseMission = scaledOnce,
            floorNumber = 1,
            roomOrder = 1,
            isBoss = false,
            selectedModifierIds = mods,
        )
        assertEquals(scaledOnce, scaledTwice)

        // Check CombatViewModel single scaling & sanitized 3-mod cap
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        val profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        val combatVm = CombatViewModel()
        combatVm.startGridDungeonBattle(
            dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            floorNumber = 1,
            roomId = floor1Room.id,
            bossId = null,
            mission = floor1Room.mission!!,
            isFirstWeeklyClear = true,
            profile = profile,
            ownedRangers = rangers,
            ownedZords = zords,
            isChallengeMode = true,
            selectedChallengeModifierIds = mods,
        )
        val state = combatVm.battleState.value!!
        assertEquals(BattleMode.GRID_DUNGEON, state.mode)
        assertTrue(state.isGridDungeonChallengeMode)
        assertEquals(3, state.challengeModifierIds.size)
        assertFalse(state.title.contains("[CHALLENGE] [CHALLENGE]"))

        // Uncompounded +25% bonus + mod sum (15% + 15% + 25% = 55%) -> 1000 + 250 + 550 = 1800
        val sanitizedMods = GridDungeonChallengeCatalog.sanitizeSelectedModifiers(
            GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            mods,
        )
        val reward = GridDungeonChallengeCatalog.scaleChallengeRewardAmount(
            baseValue = 1000L,
            isChallengeMode = true,
            dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            selectedModifierIds = sanitizedMods,
        )
        assertEquals(1800L, reward)
    }

    @Test
    fun d6_normalRoomRewards_payCreditsCoinsMaterialsCrystalsOncePerWeekAndNeverOnDefeat() = runTest(testDispatcher) {
        val allRooms = MachineMoonBaseFloorCatalog.floors.flatMap { it.rooms.values }
        val stdRoom = allRooms.first { it.category == GridRoomCategory.STANDARD_COMBAT }
        val eliteRoom = allRooms.first { it.category == GridRoomCategory.ELITE_COMBAT }
        val puzzleRoom = allRooms.first { it.category == GridRoomCategory.PUZZLE && it.puzzle != null }

        val stdReward = GridDungeonProgressionEngine.normalRoomRewardFor(stdRoom)
        assertTrue(stdReward.gridCredits in 15L..24L)
        assertTrue(stdReward.powerCoins in 120L..190L)
        assertTrue(stdReward.bonusMaterials.values.sum() >= 1)

        val eliteReward = GridDungeonProgressionEngine.normalRoomRewardFor(eliteRoom)
        assertTrue(eliteReward.gridCredits in 25L..55L)
        assertTrue(eliteReward.powerCoins in 220L..420L)
        assertEquals(1, eliteReward.morphinCrystals)

        val puzzleReward = GridDungeonProgressionEngine.normalRoomRewardFor(puzzleRoom)
        assertEquals(puzzleRoom.puzzle!!.rewardCredits, puzzleReward.gridCredits)
        assertEquals(puzzleRoom.rewards.powerCoins, puzzleReward.powerCoins)
        assertEquals(puzzleRoom.rewards.morphinCrystals, puzzleReward.morphinCrystals)

        // Claim once succeeds; second claim same week fails & grants zero extra rewards
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        var p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val startCredits = p.gridDungeonCredits
        val startCoins = p.powerCoins
        val startCrystals = p.morphinCrystals

        val eliteRes1 = repo.claimGridDungeonRoomReward(
            profile = p,
            roomId = eliteRoom.id,
            credits = eliteReward.gridCredits,
            powerCoins = eliteReward.powerCoins,
            morphinCrystals = eliteReward.morphinCrystals,
            zordShards = eliteReward.droppedZordShards,
            bonusMaterials = eliteReward.bonusMaterials,
            weeklyItemId = eliteReward.weeklyItem?.id,
            weekKey = "2026-W49",
        )
        assertTrue(eliteRes1.isSuccess)
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(startCredits + eliteReward.gridCredits, p.gridDungeonCredits)
        assertEquals(startCoins + eliteReward.powerCoins, p.powerCoins)
        assertEquals(startCrystals + 1L, p.morphinCrystals)

        val eliteRes2 = repo.claimGridDungeonRoomReward(
            profile = p,
            roomId = eliteRoom.id,
            credits = eliteReward.gridCredits,
            powerCoins = eliteReward.powerCoins,
            morphinCrystals = eliteReward.morphinCrystals,
            zordShards = eliteReward.droppedZordShards,
            bonusMaterials = eliteReward.bonusMaterials,
            weeklyItemId = eliteReward.weeklyItem?.id,
            weekKey = "2026-W49",
        )
        assertTrue(eliteRes2.isFailure)

        // Defeat in Grid Dungeon grants 0 coins and 0 pass XP in BattleResultSummary (and no room clear/reward)
        val floor6BossRoom = MachineMoonBaseFloorCatalog.floor6.rooms.values.first { it.bossDef != null }
        val combatVm = CombatViewModel()
        val lv1Rangers = listOf(
            OwnedRanger(
                id = "mmpr_red",
                userId = p.userId,
                rangerId = "mmpr_red",
                unlocked = true,
                level = 1L,
                stars = 1L,
                weaponRank = 1L,
            ),
        )
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        combatVm.startGridDungeonBattle(
            dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
            floorNumber = 6,
            roomId = floor6BossRoom.id,
            bossId = floor6BossRoom.bossDef?.id,
            mission = floor6BossRoom.mission!!,
            isFirstWeeklyClear = true,
            profile = p.copy(squadIds = listOf("mmpr_red")),
            ownedRangers = lv1Rangers,
            ownedZords = zords,
        )
        var guard = 0
        while (combatVm.battleState.value?.result == null && guard < 15) {
            if (combatVm.battleState.value?.isPlayerTurn == true) {
                combatVm.performRangerMove(0)
            }
            advanceUntilIdle()
            guard++
        }
        val defeatResult = combatVm.battleState.value?.result
        assertNotNull(defeatResult)
        assertFalse(defeatResult!!.victory)
        assertEquals(0, defeatResult.coinsEarned)
        assertEquals(0, defeatResult.passXpEarned)
        assertEquals(0, defeatResult.bossesDefeatedCount)
    }

    @Test
    fun d5_challengePersistence_fixesDoubleCreditsPersistsZordShardsAndGatesClearsOnMondo() = runTest(testDispatcher) {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        var p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val zordsBefore = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        val targetZordId = zordsBefore.first().zordId
        val startShards = zordsBefore.first().shards
        val mmbId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID
        val mods = listOf("mod_mmb_orbital_overclock", "mod_mmb_cog_plating", "mod_mmb_mondo_overdrive")

        val nonMondoBundle = GridDungeonRewardBundle(
            sourceTitle = "Klank & Orbus Challenge",
            gridDungeonCreditsEarned = 180L,
            powerCoinsEarned = 400L,
            zordCrystalsEarned = mapOf(targetZordId to 5),
            droppedMachineWeaponId = "weapon_machine_mmpr_red",
            duplicateWeaponConvertedCredits = 90L, // MUST NOT be double-added on top of 180L
            bonusMaterialsEarned = mapOf(ZordMaterialId.Y to 3),
            bonusSuperChargedCrystals = 4,
        )
        val startCredits = p.gridDungeonCredits
        val nonMondoRes = repo.recordGridDungeonChallengeClear(
            profile = p,
            dungeonId = mmbId,
            bossId = "boss_machine_klank_orbus",
            selectedModifierIds = mods,
            rewards = nonMondoBundle,
            droppedChallengeWeaponId = "weapon_mmb_challenge_mmpr_red",
            weekKey = "2026-W49",
        )
        assertTrue(nonMondoRes.isSuccess)
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val zordsAfter = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()

        // No double duplicateWeaponConvertedCredits!
        assertEquals(startCredits + 180L, p.gridDungeonCredits)
        // Zord shards persisted!
        assertEquals(startShards + 5L, zordsAfter.first { it.zordId == targetZordId }.shards)
        // Both machine + challenge weapons persisted!
        assertTrue("weapon_machine_mmpr_red" in p.unlockedMachineWeaponIds)
        assertTrue("weapon_mmb_challenge_mmpr_red" in p.unlockedMachineWeaponIds)
        // Boss clear incremented, but NOT challenge clear and NOT Mondo cosmetics!
        assertEquals(1L, p.gridDungeonBossClears["boss_machine_klank_orbus"])
        assertEquals(0L, p.gridDungeonChallengeClears[mmbId] ?: 0L)
        assertFalse(GridDungeonChallengeCatalog.TITLE_LUNAR_BREAKER in p.unlockedCosmeticIds)
        assertEquals("", p.gridDungeonWeeklyMondoClearWeek)

        // Now defeat King Mondo in Challenge Mode -> clears + cosmetics + weekly Mondo week set
        val mondoRes = repo.recordGridDungeonChallengeClear(
            profile = p,
            dungeonId = mmbId,
            bossId = "boss_machine_king_mondo",
            selectedModifierIds = mods,
            rewards = nonMondoBundle.copy(zordCrystalsEarned = emptyMap(), bonusSuperChargedCrystals = 0),
            droppedChallengeWeaponId = null,
            weekKey = "2026-W49",
        )
        assertTrue(mondoRes.isSuccess)
        p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(1L, p.gridDungeonChallengeClears[mmbId])
        assertEquals(1L, p.gridDungeonChallengeClears["${mmbId}_mod_3"])
        assertEquals("2026-W49", p.gridDungeonWeeklyMondoClearWeek)
        assertTrue(GridDungeonChallengeCatalog.TITLE_LUNAR_BREAKER in p.unlockedCosmeticIds)
        assertTrue(GridDungeonChallengeCatalog.TITLE_MACHINE_SOVEREIGN in p.unlockedCosmeticIds)
    }

    @Test
    fun d8_weeklyReset_clearsEphemeralWeeklyStateAndPreservesPermanentUnlocks() {
        val weekAProfile = PlayerProfile(
            id = "u1",
            userId = "u1",
            gridDungeonWeekKey = "2026-W48",
            gridDungeonCredits = 750L,
            unlockedMachineWeaponIds = listOf("weapon_machine_mmpr_red", "weapon_mmb_challenge_spd_shadow"),
            unlockedCosmeticIds = listOf(GridDungeonChallengeCatalog.TITLE_LUNAR_BREAKER),
            gridDungeonBossClears = mapOf("boss_machine_king_mondo" to 2L),
            gridDungeonChallengeClears = mapOf(GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID to 1L),
            claimedRewardLedger = listOf("endless_run_1"),
            gridDungeonWeeklyItems = listOf("item_mondo_decree"),
            gridDungeonWeeklyMondoClearWeek = "2026-W48",
            gridDungeonWeeklyClearedRooms = mapOf(
                "room:M1_A1" to "2026-W48",
                "claimed:M1_C1" to "2026-W48",
                "_checkpoint" to "3:D1",
            ),
            gridDungeonShopPurchases = mapOf(
                "gshop_weapon_mmpr_red" to 1L,
                "gshop_mat_x_weekly" to 2L,
                "gshop_weekly_bundle" to 1L,
            ),
        )

        val sameWeek = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(weekAProfile, "2026-W48")
        assertEquals(weekAProfile, sameWeek)

        val rolledOver = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(weekAProfile, "2026-W49")
        assertEquals("2026-W49", rolledOver.gridDungeonWeekKey)
        // Weekly state cleared
        assertTrue(rolledOver.gridDungeonWeeklyItems.isEmpty())
        assertTrue(rolledOver.gridDungeonWeeklyClearedRooms.isEmpty())
        assertEquals("", rolledOver.gridDungeonWeeklyMondoClearWeek)
        assertFalse("gshop_mat_x_weekly" in rolledOver.gridDungeonShopPurchases)
        assertFalse("gshop_weekly_bundle" in rolledOver.gridDungeonShopPurchases)
        // Permanent state preserved
        assertEquals(750L, rolledOver.gridDungeonCredits)
        assertEquals(listOf("weapon_machine_mmpr_red", "weapon_mmb_challenge_spd_shadow"), rolledOver.unlockedMachineWeaponIds)
        assertEquals(mapOf("boss_machine_king_mondo" to 2L), rolledOver.gridDungeonBossClears)
        assertEquals(mapOf(GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID to 1L), rolledOver.gridDungeonChallengeClears)
        assertEquals(listOf("endless_run_1"), rolledOver.claimedRewardLedger)
        assertEquals(1L, rolledOver.gridDungeonShopPurchases["gshop_weapon_mmpr_red"])
    }

    @Test
    fun d7_weaponPassivesAndChallengePerks_applyAccuratelyWithMmbGatingAndNoDoubleFloor() = runTest(testDispatcher) {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        val baseProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val ownedShadow = OwnedRanger(
            id = "spd_shadow",
            userId = baseProfile.userId,
            rangerId = "spd_shadow",
            unlocked = true,
            level = 20L,
            stars = 3L,
            weaponRank = 10L,
            equippedAlternateWeaponId = "weapon_mmb_challenge_spd_shadow",
        )
        val shadowProfile = baseProfile.copy(
            squadIds = listOf("spd_shadow"),
            unlockedMachineWeaponIds = listOf("weapon_mmb_challenge_spd_shadow", "weapon_machine_mmpr_red"),
            equippedMachineWeapons = mapOf("spd_shadow" to "weapon_mmb_challenge_spd_shadow"),
            selectedChallengeWeaponPerks = mapOf(
                // Velocity (+40 ATK, +16 SPD), Precision (+10% Crit, +6% Pierce), Shadow Leech (+7% Lifesteal, +24 ATK)
                "weapon_mmb_challenge_spd_shadow" to listOf("mmb_perk_shd_vel", "mmb_perk_shd_crit", "mmb_perk_shd_siphon"),
            ),
        )
        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
            .filterNot { it.rangerId == "spd_shadow" } + ownedShadow
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        val stdRoom = MachineMoonBaseFloorCatalog.floor1.rooms.values.first { it.mission != null }

        // Inside MMB: Shadow Saber passive (+15% floored SPD, +14% floored Crit, +15% floored Pierce) activates
        val mmbVm = CombatViewModel()
        mmbVm.startGridDungeonBattle(
            dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
            floorNumber = 1,
            roomId = stdRoom.id,
            bossId = null,
            mission = stdRoom.mission!!,
            isFirstWeeklyClear = true,
            profile = shadowProfile,
            ownedRangers = rangers,
            ownedZords = zords,
        )
        val shadowInMmb = mmbVm.battleState.value!!.allies.first()

        // Outside MMB: Shadow Saber MMB-only passive MUST NOT activate
        val nonMmbVm = CombatViewModel()
        val earthMission = GameCatalog.missions.first()
        nonMmbVm.startMissionBattle(
            mission = earthMission,
            profile = shadowProfile,
            ownedRangers = rangers,
            ownedZords = zords,
        )
        val shadowOutsideMmb = nonMmbVm.battleState.value!!.allies.first()

        assertTrue("Shadow Saber MMB passive must increase SPD inside MMB", shadowInMmb.spd > shadowOutsideMmb.spd)
        assertTrue("Shadow Saber MMB passive must increase Crit inside MMB", shadowInMmb.critBonusPct > shadowOutsideMmb.critBonusPct)
        assertTrue("Shadow Saber MMB passive must increase Armor Pierce inside MMB", shadowInMmb.armorPiercePct > shadowOutsideMmb.armorPiercePct)
        // Lifesteal from perk applies in both
        assertEquals(StatRebalanceRules.floorAdditivePct(0.07f), shadowInMmb.lifestealPct, 0.0001f)
        assertEquals(StatRebalanceRules.floorAdditivePct(0.07f), shadowOutsideMmb.lifestealPct, 0.0001f)
        // Challenge perks apply exact effectiveStartEp on startEp, NOT turnEpRegen
        val deltaCritMmb = shadowInMmb.critBonusPct - shadowOutsideMmb.critBonusPct
        assertEquals(StatRebalanceRules.floorAdditiveInt(14), deltaCritMmb)

        // Now verify Standard Machine Weapon MMB-only passives (Machine Power Sword Option 2: DEF reduction + MMB extra EP)
        val redOwned = OwnedRanger(
            id = "mmpr_red",
            userId = baseProfile.userId,
            rangerId = "mmpr_red",
            unlocked = true,
            level = 20L,
            stars = 3L,
            weaponRank = 10L,
            equippedAlternateWeaponId = "weapon_machine_mmpr_red",
            selectedMachinePassiveId = "mpassive_mmpr_red_2",
        )
        val redProfile = baseProfile.copy(
            squadIds = listOf("mmpr_red"),
            unlockedMachineWeaponIds = listOf("weapon_machine_mmpr_red"),
            equippedMachineWeapons = mapOf("mmpr_red" to "weapon_machine_mmpr_red"),
            selectedMachineWeaponPassives = mapOf("weapon_machine_mmpr_red" to "mpassive_mmpr_red_2"),
        )
        val redRangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
            .filterNot { it.rangerId == "mmpr_red" } + redOwned

        val redMmbVm = CombatViewModel()
        redMmbVm.startGridDungeonBattle(
            dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
            floorNumber = 1,
            roomId = stdRoom.id,
            bossId = null,
            mission = stdRoom.mission!!,
            isFirstWeeklyClear = true,
            profile = redProfile,
            ownedRangers = redRangers,
            ownedZords = zords,
        )
        val redOutsideVm = CombatViewModel()
        redOutsideVm.startMissionBattle(
            mission = earthMission,
            profile = redProfile,
            ownedRangers = redRangers,
            ownedZords = zords,
        )
        val redInMmb = redMmbVm.battleState.value!!.allies.first()
        val redOutside = redOutsideVm.battleState.value!!.allies.first()
        assertTrue(redInMmb.incomingDamageReductionPct > 0f)
        assertEquals(0f, redOutside.incomingDamageReductionPct, 0.0001f)
        assertTrue(redInMmb.bonusDamagePct > redOutside.bonusDamagePct)
        assertTrue(redInMmb.turnEpRegen > redOutside.turnEpRegen)
    }

    @Test
    fun d7_challengeModifiers_applyOverdriveLockdownHealReductionAndNaniteRegenPersistence() = runTest(testDispatcher) {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        val baseProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val healerProfile = baseProfile.copy(squadIds = listOf("mystic_gold"))
        val solarisOwned = OwnedRanger(
            id = "mystic_gold",
            userId = baseProfile.userId,
            rangerId = "mystic_gold",
            unlocked = true,
            level = 25L,
            stars = 3L,
            weaponRank = 15L,
        )
        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
            .filterNot { it.rangerId == "mystic_gold" } + solarisOwned
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        val room = MachineMoonBaseFloorCatalog.floor1.rooms.values.first { it.mission != null }

        // 1. Overdrive (+18% Enemy Special ATK)
        val vmNoMod = CombatViewModel()
        vmNoMod.startGridDungeonBattle(
            dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            floorNumber = 1,
            roomId = room.id,
            bossId = null,
            mission = room.mission!!,
            isFirstWeeklyClear = true,
            profile = healerProfile,
            ownedRangers = rangers,
            ownedZords = zords,
            isChallengeMode = true,
            selectedChallengeModifierIds = emptyList(),
        )
        val baseSpecialAtk = vmNoMod.battleState.value!!.enemies.first().specialAtk

        val vmOverdrive = CombatViewModel()
        vmOverdrive.startGridDungeonBattle(
            dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            floorNumber = 1,
            roomId = room.id,
            bossId = null,
            mission = room.mission!!,
            isFirstWeeklyClear = true,
            profile = healerProfile,
            ownedRangers = rangers,
            ownedZords = zords,
            isChallengeMode = true,
            selectedChallengeModifierIds = listOf("mod_mmb_mondo_overdrive"),
        )
        val overdriveSpecialAtk = vmOverdrive.battleState.value!!.enemies.first().specialAtk
        assertEquals((baseSpecialAtk * 1.18f).toInt(), overdriveSpecialAtk)

        // 2. Orbital Lockdown Protocol (-35% Ranger HP healing; does not alter EP or enemy stats outside bosses)
        val toughRoom = MachineMoonBaseFloorCatalog.floor4.rooms.values.first { it.category == GridRoomCategory.STANDARD_COMBAT }
        val toughSolaris = OwnedRanger(
            id = "mystic_gold",
            userId = baseProfile.userId,
            rangerId = "mystic_gold",
            unlocked = true,
            level = 74L,
            stars = 5L,
            weaponRank = 28L,
        )
        val toughRangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
            .filterNot { it.rangerId == "mystic_gold" } + toughSolaris
        val vmHealBase = CombatViewModel()
        vmHealBase.startGridDungeonBattle(
            dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            floorNumber = 4,
            roomId = toughRoom.id,
            bossId = null,
            mission = toughRoom.mission!!,
            isFirstWeeklyClear = true,
            profile = healerProfile,
            ownedRangers = toughRangers,
            ownedZords = zords,
            isChallengeMode = true,
            selectedChallengeModifierIds = emptyList(),
        )
        val vmLockdown = CombatViewModel()
        vmLockdown.startGridDungeonBattle(
            dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            floorNumber = 4,
            roomId = toughRoom.id,
            bossId = null,
            mission = toughRoom.mission!!,
            isFirstWeeklyClear = true,
            profile = healerProfile,
            ownedRangers = toughRangers,
            ownedZords = zords,
            isChallengeMode = true,
            selectedChallengeModifierIds = listOf("mod_mmb_orbital_lockdown"),
        )
        // Use identical controlled wounded starting state on both VMs to eliminate RNG crit variance
        // before invoking the real Astral Dawn Sanctuary (move 2) healing pipeline.
        val battleStateField = CombatViewModel::class.java.getDeclaredField("_battleState").apply {
            isAccessible = true
        }
        @Suppress("UNCHECKED_CAST")
        fun mutateBattleState(vm: CombatViewModel, transform: (BattleState) -> BattleState) {
            val flow = battleStateField.get(vm) as MutableStateFlow<BattleState?>
            flow.value = transform(requireNotNull(flow.value))
        }
        listOf(vmHealBase, vmLockdown).forEach { vm ->
            mutateBattleState(vm) { state ->
                state.copy(
                    allies = state.allies.map { unit ->
                        unit.copy(
                            hp = (unit.maxHp * 0.50f).toInt(),
                            ep = 60,
                            statuses = emptyList(),
                        )
                    },
                )
            }
        }
        val basePreUnit = vmHealBase.battleState.value!!.allies.first()
        val lockdownPreUnit = vmLockdown.battleState.value!!.allies.first()
        assertNull(vmHealBase.battleState.value!!.result)
        assertNull(vmLockdown.battleState.value!!.result)
        assertEquals(basePreUnit.hp, lockdownPreUnit.hp)
        assertEquals(basePreUnit.maxHp, lockdownPreUnit.maxHp)
        assertTrue("Expected Solaris damaged in base battle (${basePreUnit.hp}/${basePreUnit.maxHp})", basePreUnit.hp < basePreUnit.maxHp)
        assertTrue("Expected Solaris damaged in lockdown battle (${lockdownPreUnit.hp}/${lockdownPreUnit.maxHp})", lockdownPreUnit.hp < lockdownPreUnit.maxHp)
        assertTrue(basePreUnit.ep >= 40)
        assertTrue(lockdownPreUnit.ep >= 40)
        val preHealNoModHp = basePreUnit.hp
        val preHealNoModEp = basePreUnit.ep
        val preHealLockdownHp = lockdownPreUnit.hp
        val preHealLockdownEp = lockdownPreUnit.ep
        vmHealBase.performRangerMove(2)
        testDispatcher.scheduler.runCurrent()
        val postHealNoModUnit = vmHealBase.battleState.value!!.allies.first()
        val postHealNoModHp = postHealNoModUnit.hp
        vmLockdown.performRangerMove(2)
        testDispatcher.scheduler.runCurrent()
        val postHealLockdownUnit = vmLockdown.battleState.value!!.allies.first()
        val postHealLockdownHp = postHealLockdownUnit.hp
        val noModDelta = postHealNoModHp - preHealNoModHp
        val lockdownDelta = postHealLockdownHp - preHealLockdownHp
        val expectedLockdownDelta = (noModDelta * 0.65f).roundToInt()
        assertTrue("Expected positive heal without Lockdown ($noModDelta) and reduced heal with Lockdown ($lockdownDelta)", lockdownDelta in 1 until noModDelta)
        assertTrue(
            "Expected Orbital Lockdown -35% heal reduction (~$expectedLockdownDelta vs actual $lockdownDelta from base $noModDelta)",
            abs(lockdownDelta - expectedLockdownDelta) <= 2,
        )
        // EP delta identical between base and Lockdown (no EP penalty from Orbital Lockdown)
        assertEquals(postHealNoModUnit.ep - preHealNoModEp, postHealLockdownUnit.ep - preHealLockdownEp)

        // 3. Nanite Servo Repair (5% enemy end-turn regen) persists past end of enemy turn!
        val vmNanite = CombatViewModel()
        vmNanite.startGridDungeonBattle(
            dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
            floorNumber = 4,
            roomId = toughRoom.id,
            bossId = null,
            mission = toughRoom.mission!!,
            isFirstWeeklyClear = true,
            profile = healerProfile,
            ownedRangers = toughRangers,
            ownedZords = zords,
            isChallengeMode = true,
            selectedChallengeModifierIds = listOf("mod_mmb_servo_regen"),
        )
        val naniteTargetIdx = vmNanite.battleState.value!!.enemies
            .indexOfFirst { it.barrierShieldHp == 0 }
            .takeIf { it >= 0 } ?: 0
        // Set controlled non-lethal enemy deficit and sturdy ally barrier so RNG misses/crits
        // cannot prematurely end the battle before end-of-turn Nanite Servo Repair resolves.
        mutateBattleState(vmNanite) { state ->
            state.copy(
                allies = state.allies.map { ally ->
                    ally.copy(barrierShieldHp = ally.maxHp * 3)
                },
                enemies = state.enemies.mapIndexed { idx, enemy ->
                    if (idx == naniteTargetIdx) {
                        enemy.copy(
                            hp = (enemy.maxHp * 0.80f).toInt(),
                            barrierShieldHp = 0,
                        )
                    } else {
                        enemy
                    }
                },
            )
        }
        vmNanite.selectEnemyTarget(naniteTargetIdx)
        val targetMaxHp = vmNanite.battleState.value!!.enemies[naniteTargetIdx].maxHp
        vmNanite.performRangerMove(0)
        testDispatcher.scheduler.runCurrent()
        val enemyHpRightAfterPlayerHit = vmNanite.battleState.value!!.enemies[naniteTargetIdx].hp
        assertTrue(
            "Expected Floor 4 Challenge enemy damaged and alive before end-of-turn regen ($enemyHpRightAfterPlayerHit / $targetMaxHp)",
            enemyHpRightAfterPlayerHit in 1 until targetMaxHp,
        )
        advanceUntilIdle()
        val afterNaniteTurn = vmNanite.battleState.value!!
        assertNull("Expected battle still active after Turn 1", afterNaniteTurn.result)
        val enemyAfterRegen = afterNaniteTurn.enemies[naniteTargetIdx]
        val expectedRegen = (enemyAfterRegen.maxHp * 0.05f).roundToInt().coerceAtLeast(1)
        assertEquals(2, afterNaniteTurn.turnNumber)
        assertEquals(
            "Expected exact 5% Nanite Servo Repair regen ($expectedRegen) to persist ($enemyHpRightAfterPlayerHit -> ${enemyAfterRegen.hp})",
            (enemyHpRightAfterPlayerHit + expectedRegen).coerceAtMost(enemyAfterRegen.maxHp),
            enemyAfterRegen.hp,
        )
    }

    @Test
    fun repositoryParity_offlineMatchesProgressionEngine() = runTest(testDispatcher) {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        val initial = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val weekKey = GridDungeonShopCatalog.currentIsoWeekKey()

        val room = MachineMoonBaseFloorCatalog.floor1.rooms.values.first { it.category == GridRoomCategory.STANDARD_COMBAT }
        val reward = GridDungeonProgressionEngine.normalRoomRewardFor(room)

        val engineResult = GridDungeonProgressionEngine.computeRoomRewardClaimMutation(
            profile = initial,
            roomId = room.id,
            credits = reward.gridCredits,
            powerCoins = reward.powerCoins,
            morphinCrystals = reward.morphinCrystals,
            bonusMaterials = reward.bonusMaterials,
            weeklyItemId = reward.weeklyItem?.id,
            weekKey = weekKey,
        ).getOrThrow().first

        repo.claimGridDungeonRoomReward(
            profile = initial,
            roomId = room.id,
            credits = reward.gridCredits,
            powerCoins = reward.powerCoins,
            morphinCrystals = reward.morphinCrystals,
            zordShards = reward.droppedZordShards,
            bonusMaterials = reward.bonusMaterials,
            weeklyItemId = reward.weeklyItem?.id,
            weekKey = weekKey,
        ).getOrThrow()
        val repoProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        assertEquals(engineResult.gridDungeonCredits, repoProfile.gridDungeonCredits)
        assertEquals(engineResult.powerCoins, repoProfile.powerCoins)
        assertEquals(engineResult.zordMaterials, repoProfile.zordMaterials)
        assertEquals(engineResult.gridDungeonWeeklyClearedRooms, repoProfile.gridDungeonWeeklyClearedRooms)
        assertEquals(engineResult.gridDungeonWeekKey, repoProfile.gridDungeonWeekKey)
    }

    @Test
    fun verification1_challengeWeaponPerks_allFiveFieldsAppliedOnceNoDoubleFloorAndShadowSaberSpd() = runTest(testDispatcher) {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        val baseProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val baseRangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        val earthMission = GameCatalog.missions.first()
        val stdRoom = MachineMoonBaseFloorCatalog.floor1.rooms.values.first { it.mission != null }

        fun launchUnit(
            rangerId: String,
            altWeaponId: String?,
            selectedPerks: Map<String, List<String>> = emptyMap(),
            inMmb: Boolean = false,
            profileOverrides: PlayerProfile = baseProfile,
        ): Pair<CombatViewModel, com.example.combat.CombatUnit> {
            val owned = OwnedRanger(
                id = rangerId,
                userId = baseProfile.userId,
                rangerId = rangerId,
                unlocked = true,
                level = 20L,
                stars = 3L,
                weaponRank = 10L,
                equippedAlternateWeaponId = altWeaponId.orEmpty(),
            )
            val rangers = baseRangers.filterNot { it.rangerId == rangerId } + owned
            val unlocked = if (!altWeaponId.isNullOrBlank()) listOf(altWeaponId) else emptyList()
            val equippedMap = if (!altWeaponId.isNullOrBlank()) mapOf(rangerId to altWeaponId) else emptyMap()
            val p = profileOverrides.copy(
                squadIds = listOf(rangerId),
                unlockedMachineWeaponIds = unlocked,
                equippedMachineWeapons = equippedMap,
                selectedChallengeWeaponPerks = selectedPerks,
            )
            val vm = CombatViewModel()
            if (inMmb) {
                vm.startGridDungeonBattle(
                    dungeonId = GridDungeonId.MACHINE_MOON_BASE.id,
                    floorNumber = 1,
                    roomId = stdRoom.id,
                    bossId = null,
                    mission = stdRoom.mission!!,
                    isFirstWeeklyClear = true,
                    profile = p,
                    ownedRangers = rangers,
                    ownedZords = zords,
                )
            } else {
                vm.startMissionBattle(
                    mission = earthMission,
                    profile = p,
                    ownedRangers = rangers,
                    ownedZords = zords,
                )
            }
            return vm to vm.battleState.value!!.allies.first()
        }

        // 1. Check Red Challenge Weapon: isolate each perk cleanly (no double-floor, no double-count)
        // Baseline with ONLY "mmb_perk_red_edge" (+52 ATK, +4% Pierce -> 39 ATK / 0.03f pierce; 0 HP / 0 Crit / 0 Lifesteal / 0 StartEP)
        val (_, redBase) = launchUnit(
            rangerId = "mmpr_red",
            altWeaponId = "weapon_mmb_challenge_mmpr_red",
            selectedPerks = mapOf("weapon_mmb_challenge_mmpr_red" to listOf("mmb_perk_red_edge")),
            inMmb = false,
        )

        // Add "mmb_perk_red_plate" (rawHpBonus=220 -> effectiveHpBonus=165; would be 123 if double-floored)
        val (_, redPlusHp) = launchUnit(
            rangerId = "mmpr_red",
            altWeaponId = "weapon_mmb_challenge_mmpr_red",
            selectedPerks = mapOf("weapon_mmb_challenge_mmpr_red" to listOf("mmb_perk_red_edge", "mmb_perk_red_plate")),
            inMmb = false,
        )
        assertEquals(StatRebalanceRules.floorAdditiveInt(220), redPlusHp.maxHp - redBase.maxHp)

        // Add "mmb_perk_red_crit" (rawCritPct=8 -> effectiveCritPct=6, rawStartEp=8 -> effectiveStartEp=6)
        val (_, redPlusCritEp) = launchUnit(
            rangerId = "mmpr_red",
            altWeaponId = "weapon_mmb_challenge_mmpr_red",
            selectedPerks = mapOf("weapon_mmb_challenge_mmpr_red" to listOf("mmb_perk_red_edge", "mmb_perk_red_crit")),
            inMmb = false,
        )
        assertEquals(StatRebalanceRules.floorAdditiveInt(8), redPlusCritEp.critBonusPct - redBase.critBonusPct)
        assertEquals(StatRebalanceRules.floorAdditiveInt(8), redPlusCritEp.ep - redBase.ep)

        // Add "mmb_perk_red_breaker" (rawArmorPiercePct=0.10f -> effectiveArmorPiercePct=0.07f; verify actual calculateDamage increase)
        val (vmPierce, redPlusPierce) = launchUnit(
            rangerId = "mmpr_red",
            altWeaponId = "weapon_mmb_challenge_mmpr_red",
            selectedPerks = mapOf("weapon_mmb_challenge_mmpr_red" to listOf("mmb_perk_red_edge", "mmb_perk_red_breaker")),
            inMmb = false,
        )
        assertEquals(StatRebalanceRules.floorAdditivePct(0.10f), redPlusPierce.armorPiercePct - redBase.armorPiercePct, 0.0001f)
        // Equalize ATK to redBase.atk so damage test isolates effectiveArmorPiercePct effect strictly
        val baseAttackCopy = redPlusPierce.copy(armorPiercePct = redBase.armorPiercePct)
        val highDefTarget = vmPierce.battleState.value!!.enemies.first().copy(def = 450, rangedDef = 450, specialDef = 450)
        val dmgBase = vmPierce.calculateDamage(
            attacker = baseAttackCopy,
            target = highDefTarget,
            skillMultiplier = 1.6f,
            isCrit = false,
            useArchetypeMatchup = false,
            damageCategory = DamageCategory.MELEE,
        )
        val dmgWithPierce = vmPierce.calculateDamage(
            attacker = redPlusPierce,
            target = highDefTarget,
            skillMultiplier = 1.6f,
            isCrit = false,
            useArchetypeMatchup = false,
            damageCategory = DamageCategory.MELEE,
        )
        assertTrue(
            "Expected effectiveArmorPiercePct to strictly increase damage against armored enemy ($dmgBase -> $dmgWithPierce)",
            dmgWithPierce > dmgBase,
        )

        // Add "mmb_perk_red_siphon" (rawLifestealPct=0.06f -> effectiveLifestealPct=0.04f)
        val (_, redPlusLifesteal) = launchUnit(
            rangerId = "mmpr_red",
            altWeaponId = "weapon_mmb_challenge_mmpr_red",
            selectedPerks = mapOf("weapon_mmb_challenge_mmpr_red" to listOf("mmb_perk_red_edge", "mmb_perk_red_siphon")),
            inMmb = false,
        )
        assertEquals(StatRebalanceRules.floorAdditivePct(0.06f), redPlusLifesteal.lifestealPct - redBase.lifestealPct, 0.0001f)

        // 2. Check perk1 (option1) NEVER duplicates SPD or Start EP even when perk1 is deselected
        val (_, goldWithDefaultNoAmp) = launchUnit(
            rangerId = "zeo_gold",
            altWeaponId = "weapon_mmb_challenge_zeo_gold",
            // Deselect mmb_perk_gold_amp (perk1: +8 Start EP); pick aegis (0 EP) only
            selectedPerks = mapOf("weapon_mmb_challenge_zeo_gold" to listOf("mmb_perk_gold_aegis")),
            inMmb = false,
        )
        val (_, goldWithAmp) = launchUnit(
            rangerId = "zeo_gold",
            altWeaponId = "weapon_mmb_challenge_zeo_gold",
            selectedPerks = mapOf("weapon_mmb_challenge_zeo_gold" to listOf("mmb_perk_gold_aegis", "mmb_perk_gold_amp")),
            inMmb = false,
        )
        // Selecting perk1 adds EXACT effectiveStartEp (6), never 12 or spurious base
        assertEquals(StatRebalanceRules.floorAdditiveInt(8), goldWithAmp.ep - goldWithDefaultNoAmp.ep)

        // 3. Check Shadow Saber +15% SPD independently (single floor -> +11% speedPct, NOT double-floored +8%)
        // And check mmb_perk_shd_vel (+16 raw SPD -> +12 effective SPD, NOT +24 and NOT +9)
        val shadowGuardOnly = mapOf("weapon_mmb_challenge_spd_shadow" to listOf("mmb_perk_shd_guard"))
        val (_, shadowOutNoVel) = launchUnit(
            rangerId = "spd_shadow",
            altWeaponId = "weapon_mmb_challenge_spd_shadow",
            selectedPerks = shadowGuardOnly,
            inMmb = false,
        )
        val (_, shadowOutPlusVel) = launchUnit(
            rangerId = "spd_shadow",
            altWeaponId = "weapon_mmb_challenge_spd_shadow",
            selectedPerks = mapOf("weapon_mmb_challenge_spd_shadow" to listOf("mmb_perk_shd_guard", "mmb_perk_shd_vel")),
            inMmb = false,
        )
        assertEquals(
            "Expected Velocity perk to add exact FLOOR(16 * 0.75) = 12 SPD once",
            StatRebalanceRules.floorAdditiveInt(16),
            shadowOutPlusVel.spd - shadowOutNoVel.spd,
        )

        val (_, shadowInMmbNoVel) = launchUnit(
            rangerId = "spd_shadow",
            altWeaponId = "weapon_mmb_challenge_spd_shadow",
            selectedPerks = shadowGuardOnly,
            inMmb = true,
        )
        val baseShadowSpd = RangerNineStatCatalog.baseStatsFor("spd_shadow").speed
        val expectedShadowMmbSpdDelta = kotlin.math.round(baseShadowSpd * StatRebalanceRules.floorAdditivePct(0.15f)).toInt()
        val actualShadowMmbSpdDelta = shadowInMmbNoVel.spd - shadowOutNoVel.spd
        assertTrue(
            "Expected Shadow Saber +15% SPD (floored once to +11%) inside MMB: diff=$actualShadowMmbSpdDelta (~$expectedShadowMmbSpdDelta) on baseSpeed=$baseShadowSpd",
            kotlin.math.abs(actualShadowMmbSpdDelta - expectedShadowMmbSpdDelta) <= 1,
        )

        // 4. Switching off Challenge Weapon cleanly removes all Challenge perks & MMB passive
        val (_, shadowSignature) = launchUnit(
            rangerId = "spd_shadow",
            altWeaponId = null,
            selectedPerks = shadowGuardOnly,
            inMmb = true,
        )
        val (_, shadowChallengeWithSiphon) = launchUnit(
            rangerId = "spd_shadow",
            altWeaponId = "weapon_mmb_challenge_spd_shadow",
            selectedPerks = mapOf("weapon_mmb_challenge_spd_shadow" to listOf("mmb_perk_shd_siphon")),
            inMmb = true,
        )
        assertTrue(shadowChallengeWithSiphon.lifestealPct > shadowSignature.lifestealPct)
        assertTrue(shadowChallengeWithSiphon.armorPiercePct > shadowSignature.armorPiercePct)
        assertEquals(0f, shadowSignature.lifestealPct, 0.0001f)
        assertEquals(0f, shadowSignature.armorPiercePct, 0.0001f)
    }

    @Test
    fun verification2_allMachineMoonBasePuzzleRewards_honorExactCatalogNoChallengeLeakageSingleWeeklyClaim() = runTest(testDispatcher) {
        val puzzleRooms = MachineMoonBaseFloorCatalog.floors
            .flatMap { it.rooms.values }
            .filter { it.category == GridRoomCategory.PUZZLE }
        assertEquals(5, puzzleRooms.size)

        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        val expectedCredits = mapOf(
            "M1_C1" to 25L,
            "M2_B2" to 30L,
            "M3_B2" to 35L,
            "M4_B2" to 35L,
            "M5_B2" to 40L,
        )

        puzzleRooms.forEach { room ->
            val puzzle = room.puzzle
            assertNotNull("Puzzle room ${room.id} missing GridPuzzleDef", puzzle)
            val resolved = GridDungeonProgressionEngine.normalRoomRewardFor(room)

            // Exact catalog values — NO 140L coin override and NO +25% Challenge bonus leakage
            assertEquals("Exact puzzle credits mismatch on ${room.id}", expectedCredits[room.id], resolved.gridCredits)
            assertEquals("Puzzle rewardCredits must match normalRoomRewardFor on ${room.id}", puzzle!!.rewardCredits, resolved.gridCredits)
            assertEquals("Room catalog powerCoins must remain intact on ${room.id}", room.rewards.powerCoins, resolved.powerCoins)
            assertEquals("Room catalog crystals must remain intact on ${room.id}", room.rewards.morphinCrystals, resolved.morphinCrystals)
            assertEquals("Room catalog materials must remain intact on ${room.id}", room.rewards.bonusMaterials, resolved.bonusMaterials)
            assertEquals("Puzzle temporary item mismatch on ${room.id}", puzzle.rewardTemporaryItem, resolved.temporaryItem)

            // Claiming once grants exact amounts; second claim in same week is rejected
            val beforeCredits = profile.gridDungeonCredits
            val beforeCoins = profile.powerCoins
            val beforeCrystals = profile.morphinCrystals

            val firstClaim = repo.claimGridDungeonRoomReward(
                profile = profile,
                roomId = room.id,
                credits = resolved.gridCredits,
                powerCoins = resolved.powerCoins,
                morphinCrystals = resolved.morphinCrystals,
                zordShards = resolved.droppedZordShards,
                bonusMaterials = resolved.bonusMaterials,
                weeklyItemId = resolved.weeklyItem?.id,
                weekKey = "2026-W49",
            )
            assertTrue("First puzzle claim failed on ${room.id}", firstClaim.isSuccess)
            profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
            assertEquals(beforeCredits + resolved.gridCredits, profile.gridDungeonCredits)
            assertEquals(beforeCoins + resolved.powerCoins, profile.powerCoins)
            assertEquals(beforeCrystals + resolved.morphinCrystals.toLong(), profile.morphinCrystals)

            val duplicateClaim = repo.claimGridDungeonRoomReward(
                profile = profile,
                roomId = room.id,
                credits = resolved.gridCredits,
                powerCoins = resolved.powerCoins,
                morphinCrystals = resolved.morphinCrystals,
                zordShards = resolved.droppedZordShards,
                bonusMaterials = resolved.bonusMaterials,
                weeklyItemId = resolved.weeklyItem?.id,
                weekKey = "2026-W49",
            )
            assertTrue("Duplicate same-week puzzle claim should be blocked on ${room.id}", duplicateClaim.isFailure)
        }
    }

    @Test
    fun verification3_weeklyRewardClaimEligibility_isoRolloverMultiWeekYearBoundaryAndLedgerIsolation() = runTest(testDispatcher) {
        val room = MachineMoonBaseFloorCatalog.floor1.rooms.values.first { it.category == GridRoomCategory.PUZZLE }
        val reward = GridDungeonProgressionEngine.normalRoomRewardFor(room)

        val week48Profile = PlayerProfile(
            id = "u1",
            userId = "u1",
            gridDungeonWeekKey = "2026-W48",
            gridDungeonCredits = 200L,
            powerCoins = 500L,
            morphinCrystals = 10L,
            // Permanent ledger + unrelated stale-looking keys must never block weekly claims
            claimedRewardLedger = listOf(
                "exp_pass:lvl:1",
                "tower:milestone:f10",
                "claimed:${room.id}",
                "room:${room.id}",
                "grid_dungeon:2026-W48:room:${room.id}",
            ),
            gridDungeonBossClears = mapOf("boss_machine_klank_orbus" to 1L),
            gridDungeonChallengeClears = mapOf(GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID to 1L),
            unlockedMachineWeaponIds = listOf("weapon_machine_mmpr_red"),
            unlockedCosmeticIds = listOf(GridDungeonChallengeCatalog.TITLE_LUNAR_BREAKER),
            gridDungeonShopPurchases = mapOf(
                "gshop_weapon_mmpr_red" to 1L,
                "gshop_mat_x_weekly" to 1L,
            ),
        )

        // Claim in week 2026-W48 succeeds once, blocks twice in same week
        val (claimedW48, _) = GridDungeonProgressionEngine.computeRoomRewardClaimMutation(
            profile = week48Profile,
            roomId = room.id,
            credits = reward.gridCredits,
            powerCoins = reward.powerCoins,
            morphinCrystals = reward.morphinCrystals,
            bonusMaterials = reward.bonusMaterials,
            weeklyItemId = null,
            weekKey = "2026-W48",
        ).getOrThrow()
        assertEquals("2026-W48", claimedW48.gridDungeonWeeklyClearedRooms["claimed:${room.id}"])
        assertTrue(
            GridDungeonProgressionEngine.computeRoomRewardClaimMutation(
                profile = claimedW48,
                roomId = room.id,
                credits = reward.gridCredits,
                powerCoins = reward.powerCoins,
                morphinCrystals = reward.morphinCrystals,
                bonusMaterials = reward.bonusMaterials,
                weeklyItemId = null,
                weekKey = "2026-W48",
            ).isFailure,
        )

        // Next week 2026-W49: room is eligible again! Permanent ledger & permanent unlocks intact!
        val (claimedW49, _) = GridDungeonProgressionEngine.computeRoomRewardClaimMutation(
            profile = claimedW48,
            roomId = room.id,
            credits = reward.gridCredits,
            powerCoins = reward.powerCoins,
            morphinCrystals = reward.morphinCrystals,
            bonusMaterials = reward.bonusMaterials,
            weeklyItemId = null,
            weekKey = "2026-W49",
        ).getOrThrow()
        assertEquals("2026-W49", claimedW49.gridDungeonWeekKey)
        assertEquals("2026-W49", claimedW49.gridDungeonWeeklyClearedRooms["claimed:${room.id}"])
        assertEquals(week48Profile.claimedRewardLedger, claimedW49.claimedRewardLedger)
        assertEquals(week48Profile.gridDungeonBossClears, claimedW49.gridDungeonBossClears)
        assertEquals(week48Profile.gridDungeonChallengeClears, claimedW49.gridDungeonChallengeClears)
        assertEquals(week48Profile.unlockedMachineWeaponIds, claimedW49.unlockedMachineWeaponIds)
        assertEquals(week48Profile.unlockedCosmeticIds, claimedW49.unlockedCosmeticIds)
        assertEquals(1L, claimedW49.gridDungeonShopPurchases["gshop_weapon_mmpr_red"])
        assertFalse("gshop_mat_x_weekly" in claimedW49.gridDungeonShopPurchases)

        // Year boundary & multiple missed weeks: 2026-W49 -> 2027-W03 resets cleanly and allows claim
        val (claimed2027, _) = GridDungeonProgressionEngine.computeRoomRewardClaimMutation(
            profile = claimedW49.copy(gridDungeonWeekKey = "2026-W52", gridDungeonWeeklyClearedRooms = mapOf("claimed:${room.id}" to "2026-W52")),
            roomId = room.id,
            credits = reward.gridCredits,
            powerCoins = reward.powerCoins,
            morphinCrystals = reward.morphinCrystals,
            bonusMaterials = reward.bonusMaterials,
            weeklyItemId = null,
            weekKey = "2027-W03",
        ).getOrThrow()
        assertEquals("2027-W03", claimed2027.gridDungeonWeekKey)
        assertEquals("2027-W03", claimed2027.gridDungeonWeeklyClearedRooms["claimed:${room.id}"])

        // OfflineGameRepository ISO-week rollover parity
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        val p0 = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(
            repo.claimGridDungeonRoomReward(
                profile = p0,
                roomId = room.id,
                credits = reward.gridCredits,
                powerCoins = reward.powerCoins,
                morphinCrystals = reward.morphinCrystals,
                zordShards = emptyMap(),
                bonusMaterials = reward.bonusMaterials,
                weeklyItemId = null,
                weekKey = "2026-W52",
            ).isSuccess,
        )
        val pW52 = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(
            repo.claimGridDungeonRoomReward(
                profile = pW52,
                roomId = room.id,
                credits = reward.gridCredits,
                powerCoins = reward.powerCoins,
                morphinCrystals = reward.morphinCrystals,
                zordShards = emptyMap(),
                bonusMaterials = reward.bonusMaterials,
                weeklyItemId = null,
                weekKey = "2027-W01",
            ).isSuccess,
        )
        val pW01 = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals("2027-W01", pW01.gridDungeonWeekKey)
        assertEquals("2027-W01", pW01.gridDungeonWeeklyClearedRooms["claimed:${room.id}"])
    }
}
