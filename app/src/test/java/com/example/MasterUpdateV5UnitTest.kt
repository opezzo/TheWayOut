package com.example

import com.example.combat.BattleLaunchConfig
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.GameCatalog
import com.example.model.LeaderboardCategory
import com.example.model.LeaderboardEntry
import com.example.model.LeaderboardScope
import com.example.model.LeaderboardValidator
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.SeasonPassTrackId
import com.example.model.ZordMaterialCatalog
import com.example.model.ZordMaterialId
import com.example.model.ZordUpgradeKind
import com.example.viewmodel.CombatViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying Ranger Saga v5.0 Master Update systems:
 * 1. Multi-Tower Battle Tower Hub (Standard no-checkpoint reset, Advanced 10F, Expert 5F + 3-modifier Hidden Zord Boss)
 * 2. Global & Friends-Only Leaderboards (validation, privacy opt-in, deterministic sorting, zero fake entries)
 * 3. 3-Track 200-Rank Season Pass (single-active-pass XP routing, Rank 200 unlocks, zero "free" promo copy)
 * 4. Zord UI Overhaul (Materials X/Y/Z/X-A, 6-stat detailed breakdown, upgrade diff previews, continuous duplicate scaling)
 */
class MasterUpdateV5UnitTest {

    @Test
    fun battleTowerCheckpointsAndStandardResetRulesEnforcedOffline() = runTest {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        // 1. Standard Battle Tower: defeat resets currentFloor -> 1 while preserving highestFloor!
        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val stdClearF12 = repo.recordBattleTowerOutcome(
            profile = profile,
            towerId = BattleTowerId.STANDARD,
            floor = 12,
            victory = true,
            usedModifierIds = emptyList(),
            hiddenZordTriggered = false,
            hiddenZordDefeated = false,
        )
        assertTrue(stdClearF12.isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        var stdSnap = BattleTowerCatalog.snapshotFor(profile, BattleTowerId.STANDARD)
        assertEquals(13, stdSnap.currentFloor)
        assertEquals(12, stdSnap.highestFloor)
        assertEquals(1, stdSnap.checkpointFloor)

        assertTrue(
            repo.recordBattleTowerOutcome(
                profile = profile,
                towerId = BattleTowerId.STANDARD,
                floor = 13,
                victory = false,
                usedModifierIds = emptyList(),
                hiddenZordTriggered = false,
                hiddenZordDefeated = false,
            ).isSuccess,
        )
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        stdSnap = BattleTowerCatalog.snapshotFor(profile, BattleTowerId.STANDARD)
        assertEquals(1, stdSnap.currentFloor)
        assertEquals(12, stdSnap.highestFloor)

        // 2. Advanced Battle Tower: checkpoints saved every 10 floors (highest 24 -> checkpoint 20)
        assertTrue(
            repo.recordBattleTowerOutcome(
                profile = profile,
                towerId = BattleTowerId.ADVANCED,
                floor = 24,
                victory = true,
                usedModifierIds = emptyList(),
                hiddenZordTriggered = false,
                hiddenZordDefeated = false,
            ).isSuccess,
        )
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(
            repo.recordBattleTowerOutcome(
                profile = profile,
                towerId = BattleTowerId.ADVANCED,
                floor = 25,
                victory = false,
                usedModifierIds = emptyList(),
                hiddenZordTriggered = false,
                hiddenZordDefeated = false,
            ).isSuccess,
        )
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val advSnap = BattleTowerCatalog.snapshotFor(profile, BattleTowerId.ADVANCED)
        assertEquals(20, advSnap.currentFloor)
        assertEquals(20, advSnap.checkpointFloor)
        assertEquals(24, advSnap.highestFloor)

        // 3. Expert Battle Tower: checkpoints saved every 5 floors (highest 38 -> checkpoint 35)
        assertTrue(
            repo.recordBattleTowerOutcome(
                profile = profile,
                towerId = BattleTowerId.EXPERT_LORD_ZEDD,
                floor = 38,
                victory = true,
                usedModifierIds = emptyList(),
                hiddenZordTriggered = false,
                hiddenZordDefeated = false,
            ).isSuccess,
        )
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(
            repo.recordBattleTowerOutcome(
                profile = profile,
                towerId = BattleTowerId.EXPERT_LORD_ZEDD,
                floor = 39,
                victory = false,
                usedModifierIds = emptyList(),
                hiddenZordTriggered = false,
                hiddenZordDefeated = false,
            ).isSuccess,
        )
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val expSnap = BattleTowerCatalog.snapshotFor(profile, BattleTowerId.EXPERT_LORD_ZEDD)
        assertEquals(35, expSnap.currentFloor)
        assertEquals(35, expSnap.checkpointFloor)
        assertEquals(38, expSnap.highestFloor)
    }

    @Test
    fun expertFloor50HiddenZordRequiresAllThreeModifiersAndDeploysEquippedZord() = runTest {
        val threeMods = BattleTowerCatalog.modifiers.take(3).map { it.id }
        val twoMods = BattleTowerCatalog.modifiers.take(2).map { it.id }

        val eligibleCfg = BattleLaunchConfig.BattleTower(
            towerId = BattleTowerId.EXPERT_LORD_ZEDD,
            floor = 50,
            activeModifierIds = threeMods,
            allThreeModifiersLocked = BattleTowerCatalog.hasAllThreeModifiers(threeMods),
            mission = BattleTowerCatalog.buildFloorMission(BattleTowerId.EXPERT_LORD_ZEDD, 50, threeMods),
        )
        assertTrue(eligibleCfg.allThreeModifiersLocked)

        val partialCfg = BattleLaunchConfig.BattleTower(
            towerId = BattleTowerId.EXPERT_LORD_ZEDD,
            floor = 50,
            activeModifierIds = twoMods,
            allThreeModifiersLocked = BattleTowerCatalog.hasAllThreeModifiers(twoMods),
            mission = BattleTowerCatalog.buildFloorMission(BattleTowerId.EXPERT_LORD_ZEDD, 50, twoMods),
        )
        assertFalse(partialCfg.allThreeModifiersLocked)

        // Verify launching Expert F50 prepares player's equipped Zord without substitution
        val vm = CombatViewModel()
        val profile = PlayerProfile(
            userId = "u1",
            squadIds = listOf("mmpr_red", "mmpr_green"),
            activeZordId = "zord_dragonzord",
        )
        vm.startBattleTowerFloor(
            cfg = eligibleCfg,
            profile = profile,
            ownedRangers = emptyList(),
            ownedZords = listOf(OwnedZord(zordId = "zord_dragonzord", unlocked = true, level = 25L)),
        )
        val launched = vm.battleState.value!!
        assertEquals(BattleTowerId.EXPERT_LORD_ZEDD, launched.towerId)
        assertEquals(50, launched.towerFloor)
        assertEquals("zord_dragonzord", launched.activeZordId)
        assertEquals(3, launched.activeModifierIds.size)

        // Verify defeating Hidden Zord Boss grants Serpentera Eclipse plate & Zord Mat Z
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val initial = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val res = repo.recordBattleTowerOutcome(
            profile = initial,
            towerId = BattleTowerId.EXPERT_LORD_ZEDD,
            floor = 50,
            victory = true,
            usedModifierIds = threeMods,
            hiddenZordTriggered = true,
            hiddenZordDefeated = true,
        )
        assertTrue(res.isSuccess)
        val rewards = res.getOrNull()!!
        assertEquals(BattleTowerCatalog.EXPERT_HIDDEN_ZORD_REWARD_COSMETIC, rewards.unlockedCosmeticId)
        assertTrue(rewards.materialZ > 0)

        val updated = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(BattleTowerCatalog.EXPERT_HIDDEN_ZORD_REWARD_COSMETIC in updated.unlockedCosmeticIds)
        assertEquals(1L, updated.combatStats["tower_hidden_zord_clears"])
    }

    @Test
    fun multiTrackSeasonPassesRouteXpStrictlyToActivePassAndUnlockRank200Rangers() = runTest {
        // Verify all 3 tracks have 200 base ranks and zero "free" promotional wording
        SeasonPassTrackId.entries.forEach { track ->
            val ranks = BattlePassCatalog.ranksForTrack(track)
            assertEquals("Expected 200 ranks for $track", BattlePassCatalog.MAX_BASE_RANK, ranks.size)
            assertTrue(
                "Zero 'free' promotional copy allowed in ${track.id}",
                ranks.none { it.title.contains("free", ignoreCase = true) || it.subtitle.contains("free", ignoreCase = true) },
            )
            assertFalse(track.title.contains("free", ignoreCase = true))
            assertFalse(track.subtitle.contains("free", ignoreCase = true))
        }

        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Switch active pass to STANDARD_TOWER -> subsequent battle XP flows ONLY to STANDARD_TOWER
        assertTrue(repo.setActiveSeasonPass(profile, SeasonPassTrackId.STANDARD_TOWER).isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(SeasonPassTrackId.STANDARD_TOWER, BattlePassCatalog.activeTrack(profile))

        val generalBefore = BattlePassCatalog.xpForTrack(profile, SeasonPassTrackId.GENERAL)
        val advBefore = BattlePassCatalog.xpForTrack(profile, SeasonPassTrackId.ADVANCED_TOWER)
        val stdBefore = BattlePassCatalog.xpForTrack(profile, SeasonPassTrackId.STANDARD_TOWER)

        assertTrue(
            repo.recordBattleRewards(
                profile = profile,
                coinsDelta = 100,
                crystalsDelta = 10,
                keysDelta = 0,
                passXpDelta = 20_000,
                alloysDelta = 0,
                coresDelta = 0,
                playerXpDelta = 50,
                shardTargetId = "",
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = false,
            ).isSuccess,
        )
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(generalBefore, BattlePassCatalog.xpForTrack(profile, SeasonPassTrackId.GENERAL))
        assertEquals(advBefore, BattlePassCatalog.xpForTrack(profile, SeasonPassTrackId.ADVANCED_TOWER))
        assertEquals(stdBefore + 20_000L, BattlePassCatalog.xpForTrack(profile, SeasonPassTrackId.STANDARD_TOWER))

        // Claim Rank 200 on Standard Tower Pass -> unlocks Jungle Fury Wolf Ranger at Lv.1 / 1★ / T1
        assertTrue(repo.claimFreePassRank(profile, 200, SeasonPassTrackId.STANDARD_TOWER).isSuccess)
        val purpleWolf = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.rangerId == "jungle_purple" }
        assertTrue(purpleWolf.unlocked)
        assertEquals(1L, purpleWolf.level)
        assertEquals(1L, purpleWolf.stars)
        assertEquals(0L, purpleWolf.prestigeLevel)
    }

    @Test
    fun zordMaterialOverhaulCalculatesSixStatsAndUpgradePreviewsAccurately() = runTest {
        val dinoDef = GameCatalog.getZord("zord_dino_megazord")!!
        val owned = OwnedZord(zordId = dinoDef.id, unlocked = true, level = 15L, reactorTier = 2L, chassisTier = 2L)
        val profile = PlayerProfile(
            userId = "u1",
            powerCoins = 50_000L,
            upgradeCores = 20L,
            zordAlloys = 40L,
            zordMaterials = ZordMaterialCatalog.starterZordMaterials(),
        )

        val breakdown = ZordMaterialCatalog.computeDetailedBreakdown(dinoDef, owned, listOf("mmpr_red", "mmpr_green"))
        assertEquals(6, breakdown.metrics.size)
        assertTrue(breakdown.metrics.all { it.currentValue >= it.baseValue && it.combatExplanation.isNotBlank() })
        assertTrue(breakdown.reactorChargePerTurn > 0)

        val xPreview = ZordMaterialCatalog.buildUpgradePreview(
            def = dinoDef,
            owned = owned,
            profile = profile,
            squadIds = listOf("mmpr_red"),
            kind = ZordUpgradeKind.INFUSE_X,
        )
        assertTrue(xPreview.available)
        assertTrue(xPreview.canAfford)
        assertTrue(xPreview.requiredMaterials[ZordMaterialId.X]!! > 0L)
        assertTrue(xPreview.statDiffs.any { it.gain > 0 })

        // Verify real repository Reactor / Infusion Zord Material spending
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val repoProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val repoDino = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.zordId == "zord_dino_megazord" }
        val xBefore = ZordMaterialCatalog.materialBalance(repoProfile, ZordMaterialId.X)
        assertTrue(repo.unlockOrUpgradeZord(repoProfile, repoDino, unlockShardsCost = 10, mode = ZordUpgradeKind.INFUSE_X.modeKey).isSuccess)
        val repoProfileAfter = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val repoDinoAfter = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
            .first { it.zordId == "zord_dino_megazord" }
        assertEquals(1, ZordMaterialCatalog.infusionCount(repoDinoAfter, ZordMaterialId.X))
        assertTrue(ZordMaterialCatalog.materialBalance(repoProfileAfter, ZordMaterialId.X) < xBefore)
    }

    @Test
    fun leaderboardValidatorFiltersFriendsPrivacyAndContainsZeroFakeEntries() {
        val entries = listOf(
            LeaderboardEntry(userId = "u_me", callsign = "Jason", highestTowerFloor = 22L, battleTowerScore = 4400L, leaderboardVisible = true),
            LeaderboardEntry(userId = "u_friend", callsign = "Tommy", highestTowerFloor = 45L, battleTowerScore = 9100L, leaderboardVisible = true),
            LeaderboardEntry(userId = "u_stranger", callsign = "Kimberly", highestTowerFloor = 60L, battleTowerScore = 12000L, leaderboardVisible = true),
            LeaderboardEntry(userId = "u_private", callsign = "Billy", highestTowerFloor = 80L, battleTowerScore = 15000L, leaderboardVisible = false),
        )

        // Global hides opted-out stranger u_private, sorts remaining real players deterministically
        val global = LeaderboardValidator.rankEntries(
            rawEntries = entries,
            currentUserId = "u_me",
            friendUids = listOf("u_friend"),
            scope = LeaderboardScope.GLOBAL,
            category = LeaderboardCategory.BATTLE_TOWER_SCORE,
        )
        assertEquals(listOf("u_stranger", "u_friend", "u_me"), global.map { it.userId })

        // Friends-Only filters strictly to self + added friends
        val friends = LeaderboardValidator.rankEntries(
            rawEntries = entries,
            currentUserId = "u_me",
            friendUids = listOf("u_friend"),
            scope = LeaderboardScope.FRIENDS,
            category = LeaderboardCategory.HIGHEST_TOWER_FLOOR,
        )
        assertEquals(listOf("u_friend", "u_me"), friends.map { it.userId })

        // Empty list returns strictly empty (zero fake/placeholder players)
        val emptyGlobal = LeaderboardValidator.rankEntries(
            rawEntries = emptyList(),
            currentUserId = "u_me",
            friendUids = emptyList(),
            scope = LeaderboardScope.GLOBAL,
            category = LeaderboardCategory.RANGER_COMBAT,
        )
        assertTrue(emptyGlobal.isEmpty())

        // Friend UID validation blocks self, duplicates, and whitespace
        assertTrue(LeaderboardValidator.validateFriendAddition("u_me", emptyList(), "u_me").isFailure)
        assertTrue(LeaderboardValidator.validateFriendAddition("u_me", listOf("u_friend"), "u_friend").isFailure)
        assertTrue(LeaderboardValidator.validateFriendAddition("u_me", emptyList(), "ab").isFailure)
        assertTrue(LeaderboardValidator.validateFriendAddition("u_me", emptyList(), "u_trini_01").isSuccess)
    }
}
