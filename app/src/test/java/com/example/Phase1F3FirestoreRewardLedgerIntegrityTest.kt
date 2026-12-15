package com.example

import com.example.data.BattleRewardPersistenceOutcome
import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.data.PendingBattleRewardPayload
import com.example.data.PendingBattleRewardRecord
import com.example.model.MasterChallengeCadence
import com.example.model.MasterId
import com.example.model.PlayerProfile
import com.example.model.SecureRewardClaimEngine
import com.example.model.StoryDifficulty
import com.example.model.TerraVentureCatalog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Phase 1F-3 regression tests verifying non-truncating Firestore & shared reward ledger integrity
 * across Master Challenge and Master Reward claim paths.
 */
class Phase1F3FirestoreRewardLedgerIntegrityTest {

    private fun seedBattleLedger(count: Int): List<String> =
        (1..count).map { idx ->
            SecureRewardClaimEngine.battleRewardClaimId("battle_hist_${idx.toString().padStart(4, '0')}")
        }

    private fun patchOfflineProfileJson(
        storage: InMemoryOfflineStorage,
        patch: Map<String, JsonElement>,
    ) {
        val raw = storage.readStateJson()!!
        val root = Json.parseToJsonElement(raw) as JsonObject
        val profileObj = root["profile"] as JsonObject
        val nextProfile = JsonObject(profileObj + patch)
        val nextRoot = JsonObject(root + ("profile" to nextProfile))
        storage.writeStateJson(nextRoot.toString())
    }

    private fun locateGameRepositorySource(): File {
        val candidates = listOf(
            File("src/main/java/com/example/data/GameRepository.kt"),
            File("app/src/main/java/com/example/data/GameRepository.kt"),
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("Could not locate GameRepository.kt from working dir ${File(".").absolutePath}")
    }

    private fun extractMethodBlock(source: String, methodHeader: String): String {
        val start = source.indexOf(methodHeader)
        assertTrue("Expected method header '$methodHeader' in GameRepository.kt", start >= 0)
        val nextOverride = source.indexOf("\n    override suspend fun ", start + methodHeader.length)
        return if (nextOverride > start) source.substring(start, nextOverride) else source.substring(start)
    }

    // -------------------------------------------------------------------------
    // 1. Ledger with fewer than 380 entries retains every existing entry
    // -------------------------------------------------------------------------
    @Test
    fun ledgerUnder380EntriesRetainsEveryExistingEntryAfterMasterClaims() {
        val existing = seedBattleLedger(50)
        val challenge = TerraVentureCatalog.permanentChallengesFor(MasterId.MASTER_KAKU).first()
        val reward = TerraVentureCatalog.rewardsByMaster[MasterId.MASTER_KAKU]!!.first()

        val challengeKey = TerraVentureCatalog.challengeLedgerKey(challenge, dayKey = "2026-12-14", weekKey = "2026-W50")
        val rewardKey = TerraVentureCatalog.rewardLedgerKey(reward.id)

        val afterChallenge = SecureRewardClaimEngine.appendToLedger(existing, listOf(challengeKey))
        assertEquals(51, afterChallenge.size)
        assertEquals(existing, afterChallenge.subList(0, 50))
        assertEquals(challengeKey, afterChallenge.last())

        val afterReward = SecureRewardClaimEngine.appendToLedger(afterChallenge, listOf(rewardKey))
        assertEquals(52, afterReward.size)
        assertEquals(existing, afterReward.subList(0, 50))
        assertEquals(challengeKey, afterReward[50])
        assertEquals(rewardKey, afterReward[51])
    }

    // -------------------------------------------------------------------------
    // 2. Ledger with exact boundary 380 entries retains all 380 + new claim
    // -------------------------------------------------------------------------
    @Test
    fun ledgerWithExact380EntriesRetainsAll380EntriesAfterNewClaim() {
        val existing = seedBattleLedger(380)
        val challenge = TerraVentureCatalog.permanentChallengesFor(MasterId.MASTER_KAKU).first()
        val reward = TerraVentureCatalog.rewardsByMaster[MasterId.MASTER_KAKU]!!.first()

        val challengeKey = TerraVentureCatalog.challengeLedgerKey(challenge, dayKey = "2026-12-14", weekKey = "2026-W50")
        val rewardKey = TerraVentureCatalog.rewardLedgerKey(reward.id)

        val afterChallenge = SecureRewardClaimEngine.appendToLedger(existing, listOf(challengeKey))
        assertEquals("380 existing + 1 new challenge claim must equal 381 (no truncation)", 381, afterChallenge.size)
        assertEquals(existing.first(), afterChallenge.first())
        assertEquals(existing, afterChallenge.subList(0, 380))
        assertEquals(challengeKey, afterChallenge.last())

        val afterReward = SecureRewardClaimEngine.appendToLedger(afterChallenge, listOf(rewardKey))
        assertEquals("381 existing + 1 new reward claim must equal 382 (no truncation)", 382, afterReward.size)
        assertEquals(existing.first(), afterReward.first())
        assertTrue(challengeKey in afterReward)
        assertEquals(rewardKey, afterReward.last())
    }

    // -------------------------------------------------------------------------
    // 3. Ledger with more than 380 entries retains its oldest entries after claims
    // -------------------------------------------------------------------------
    @Test
    fun ledgerOver380EntriesRetainsOldestEntriesAfterChallengeAndRewardClaims() {
        val existing = seedBattleLedger(450)
        val challenge = TerraVentureCatalog.permanentChallengesFor(MasterId.ZORDON).first()
        val reward = TerraVentureCatalog.rewardsByMaster[MasterId.ZORDON]!!.first()

        val challengeKey = TerraVentureCatalog.challengeLedgerKey(challenge, dayKey = "2026-12-14", weekKey = "2026-W50")
        val rewardKey = TerraVentureCatalog.rewardLedgerKey(reward.id)

        val afterChallenge = SecureRewardClaimEngine.appendToLedger(existing, listOf(challengeKey))
        assertEquals(451, afterChallenge.size)
        for (i in 0 until 75) {
            assertEquals("Oldest entry #$i must never be evicted", existing[i], afterChallenge[i])
        }
        assertEquals(challengeKey, afterChallenge.last())

        val afterReward = SecureRewardClaimEngine.appendToLedger(afterChallenge, listOf(rewardKey))
        assertEquals(452, afterReward.size)
        for (i in 0 until 75) {
            assertEquals("Oldest entry #$i must survive Master Reward claim", existing[i], afterReward[i])
        }
        assertTrue(challengeKey in afterReward)
        assertEquals(rewardKey, afterReward.last())
    }

    // -------------------------------------------------------------------------
    // 4. Duplicate claim IDs are not appended twice
    // -------------------------------------------------------------------------
    @Test
    fun duplicateClaimIdsAreNeverAppendedTwice() {
        val existing = seedBattleLedger(390)
        val challenge = TerraVentureCatalog.permanentChallengesFor(MasterId.MASTER_KAKU).first()
        val reward = TerraVentureCatalog.rewardsByMaster[MasterId.MASTER_KAKU]!!.first()
        val challengeKey = TerraVentureCatalog.challengeLedgerKey(challenge, dayKey = "2026-12-14", weekKey = "2026-W50")
        val rewardKey = TerraVentureCatalog.rewardLedgerKey(reward.id)

        val once = SecureRewardClaimEngine.appendToLedger(existing, listOf(challengeKey, rewardKey))
        assertEquals(392, once.size)

        // Re-appending existing challenge key, reward key, oldest battle key, and blanks must be a no-op
        val twice = SecureRewardClaimEngine.appendToLedger(
            once,
            listOf(challengeKey, rewardKey, existing.first(), "", "   ", challengeKey),
        )
        assertEquals(392, twice.size)
        assertEquals(once, twice)
        assertEquals(1, twice.count { it == challengeKey })
        assertEquals(1, twice.count { it == rewardKey })
        assertEquals(1, twice.count { it == existing.first() })
    }

    // -------------------------------------------------------------------------
    // 5. GameRepository Firestore Master Challenge & Master Reward paths use
    //    SecureRewardClaimEngine.appendToLedger and contain zero .takeLast(...)
    // -------------------------------------------------------------------------
    @Test
    fun gameRepositoryMasterChallengeAndMasterRewardPathsUseNonTruncatingLedgerHelper() {
        val source = locateGameRepositorySource().readText()

        val completeMasterChallengeBlock = extractMethodBlock(
            source,
            "override suspend fun completeMasterChallenge(",
        )
        assertFalse(
            "GameRepository.completeMasterChallenge must not truncate claimedRewardLedger with takeLast",
            completeMasterChallengeBlock.contains("takeLast("),
        )
        assertTrue(
            "GameRepository.completeMasterChallenge must use SecureRewardClaimEngine.appendToLedger",
            completeMasterChallengeBlock.contains(
                "val nextLedger = SecureRewardClaimEngine.appendToLedger(live.claimedRewardLedger, listOf(ledgerKey))",
            ),
        )

        val claimMasterRewardBlock = extractMethodBlock(
            source,
            "override suspend fun claimMasterReward(",
        )
        assertFalse(
            "GameRepository.claimMasterReward must not truncate claimedRewardLedger with takeLast",
            claimMasterRewardBlock.contains("takeLast("),
        )
        assertTrue(
            "GameRepository.claimMasterReward must use SecureRewardClaimEngine.appendToLedger",
            claimMasterRewardBlock.contains(
                "val nextLedger = SecureRewardClaimEngine.appendToLedger(live.claimedRewardLedger, listOf(ledgerKey))",
            ),
        )

        // Entire GameRepository.kt must not truncate claimedRewardLedger anywhere
        val truncatingLedgerLines = source.lines().filter { line ->
            line.contains("claimedRewardLedger") && line.contains("takeLast(")
        }
        assertTrue(
            "No claimedRewardLedger truncation may remain in GameRepository.kt: $truncatingLedgerLines",
            truncatingLedgerLines.isEmpty(),
        )
    }

    // -------------------------------------------------------------------------
    // 6. Older PvE battle claim IDs remain present after Master Challenge &
    //    Master Reward claims, preserving battle-reward duplicate protection
    // -------------------------------------------------------------------------
    @Test
    fun olderPveBattleClaimIdsSurviveMasterChallengeAndRewardClaimsAndBlockReplays() = runTest {
        val storage = InMemoryOfflineStorage()
        val seedRepo = OfflineGameRepository(storage)
        assertTrue(seedRepo.ensurePlayerInitialized().isSuccess)

        val oldBattleIds = (1..420).map { "old_pve_battle_${it.toString().padStart(4, '0')}" }
        val seededLedger = oldBattleIds.map { SecureRewardClaimEngine.battleRewardClaimId(it) }
        val todayKey = TerraVentureCatalog.currentDailyKey()
        val kakuChallenge = TerraVentureCatalog.permanentChallengesFor(MasterId.MASTER_KAKU).first()
        val kakuReward = TerraVentureCatalog.rewardsByMaster[MasterId.MASTER_KAKU]!!.first { it.requiredLevel == 5 }

        // Seed 420 historical PvE battle claim IDs plus eligibility for Master Challenge & Lv.5 Master Reward
        patchOfflineProfileJson(
            storage,
            mapOf(
                "activeMasterId" to JsonPrimitive(MasterId.MASTER_KAKU.id),
                "committedMasterIds" to JsonArray(listOf(JsonPrimitive(MasterId.MASTER_KAKU.id))),
                "masterLevels" to JsonObject(mapOf(MasterId.MASTER_KAKU.id to JsonPrimitive(10L))),
                "totalBattlesWon" to JsonPrimitive(150L),
                "completedMissions" to JsonPrimitive(50L),
                "dailyResetKey" to JsonPrimitive(todayKey),
                "claimedRewardLedger" to JsonArray(seededLedger.map { JsonPrimitive(it) }),
                "combatStats" to JsonObject(
                    mapOf(
                        "shields_raised" to JsonPrimitive(150L),
                        "flawless_wins" to JsonPrimitive(40L),
                        "core_strikes_used" to JsonPrimitive(200L),
                        "zord_deploys" to JsonPrimitive(30L),
                        "armor_breaks_applied" to JsonPrimitive(50L),
                        "combo_attacks_used" to JsonPrimitive(40L),
                    ),
                ),
            ),
        )

        val repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(420, profile.claimedRewardLedger.size)

        // Claim a Master Challenge
        val challengeRes = repo.completeMasterChallenge(profile, MasterId.MASTER_KAKU.id, kakuChallenge.id)
        assertTrue(
            "Expected Master Challenge claim to succeed: ${challengeRes.exceptionOrNull()?.message}",
            challengeRes.isSuccess,
        )
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(421, profile.claimedRewardLedger.size)
        assertTrue(SecureRewardClaimEngine.isBattleRewardRecorded(profile, oldBattleIds.first()))
        assertTrue(SecureRewardClaimEngine.isBattleRewardRecorded(profile, oldBattleIds[40]))

        // Claim a Master Reward
        val rewardRes = repo.claimMasterReward(profile, MasterId.MASTER_KAKU.id, kakuReward.id)
        assertTrue(
            "Expected Master Reward claim to succeed: ${rewardRes.exceptionOrNull()?.message}",
            rewardRes.isSuccess,
        )
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(422, profile.claimedRewardLedger.size)

        // Every single historical PvE battle ID must remain intact in the ledger
        oldBattleIds.forEach { battleId ->
            assertTrue(
                "Historical battle ID '$battleId' must remain recorded after Master claims",
                SecureRewardClaimEngine.isBattleRewardRecorded(profile, battleId),
            )
        }

        // Replaying the very oldest PvE battle must still be rejected as AlreadyRecorded with zero coin grant
        val coinsBeforeReplay = profile.powerCoins
        val replayRecord = PendingBattleRewardRecord(
            battleInstanceId = oldBattleIds.first(),
            userId = OfflineGameRepository.OFFLINE_USER_ID,
            isOfflineScope = true,
            createdAtMs = 1_700_000_000_000L,
            payload = PendingBattleRewardPayload.MissionReward(
                coinsDelta = 500,
                crystalsDelta = 50,
                keysDelta = 1,
                passXpDelta = 50,
                alloysDelta = 1,
                coresDelta = 1,
                playerXpDelta = 50,
                shardTargetId = null,
                shardAmount = 0,
                isZordShard = false,
                isMissionVictory = true,
                isBattleVictory = true,
                missionId = null,
                starsEarned = 3,
                storyDifficultyName = StoryDifficulty.NORMAL.name,
            ),
        )
        val replayOutcome = repo.recordDurableBattleReward(replayRecord, profile)
        assertTrue(
            "Replay of oldest PvE battle must return AlreadyRecorded, got $replayOutcome",
            replayOutcome is BattleRewardPersistenceOutcome.AlreadyRecorded,
        )
        val afterReplay = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(coinsBeforeReplay, afterReplay.powerCoins)
        assertEquals(422, afterReplay.claimedRewardLedger.size)
    }

    // -------------------------------------------------------------------------
    // 7. Existing reward idempotency behavior remains intact
    // -------------------------------------------------------------------------
    @Test
    fun existingMasterChallengeAndRewardIdempotencyRemainsIntact() = runTest {
        val challenge = TerraVentureCatalog.challengesFor(
            MasterId.MASTER_KAKU,
            MasterChallengeCadence.PERMANENT,
        ).first()
        val dayKey = "2026-12-14"
        val weekKey = "2026-W50"
        val ledgerKey = TerraVentureCatalog.challengeLedgerKey(challenge, dayKey, weekKey)

        // Eligible before claim
        val eligibleProfile = PlayerProfile(
            activeMasterId = MasterId.MASTER_KAKU.id,
            committedMasterIds = listOf(MasterId.MASTER_KAKU.id),
            masterLevels = mapOf(MasterId.MASTER_KAKU.id to 10L),
            totalBattlesWon = 150L,
            completedMissions = 50L,
            dailyResetKey = dayKey,
            combatStats = mapOf(
                "shields_raised" to 150L,
                "flawless_wins" to 40L,
                "core_strikes_used" to 200L,
                "zord_deploys" to 30L,
                "armor_breaks_applied" to 50L,
                "combo_attacks_used" to 40L,
            ),
            claimedRewardLedger = seedBattleLedger(400),
        )
        assertNull(
            "Unclaimed satisfied challenge should pass validation",
            TerraVentureCatalog.validateChallengeClaim(challenge, eligibleProfile, dayKey, weekKey),
        )

        // Rejected once recorded in claimedRewardLedger (even if completedMasterChallengeIds were empty)
        val claimedViaLedgerOnly = eligibleProfile.copy(
            claimedRewardLedger = SecureRewardClaimEngine.appendToLedger(
                eligibleProfile.claimedRewardLedger,
                listOf(ledgerKey),
            ),
        )
        assertEquals(401, claimedViaLedgerOnly.claimedRewardLedger.size)
        val rejection = TerraVentureCatalog.validateChallengeClaim(challenge, claimedViaLedgerOnly, dayKey, weekKey)
        assertNotNull("Already-claimed challenge must be rejected via claimedRewardLedger", rejection)

        // Repository duplicate-claim enforcement for both Master Challenge and Master Reward
        val storage = InMemoryOfflineStorage()
        val repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        patchOfflineProfileJson(
            storage,
            mapOf(
                "activeMasterId" to JsonPrimitive(MasterId.MASTER_KAKU.id),
                "committedMasterIds" to JsonArray(listOf(JsonPrimitive(MasterId.MASTER_KAKU.id))),
                "masterLevels" to JsonObject(mapOf(MasterId.MASTER_KAKU.id to JsonPrimitive(10L))),
                "totalBattlesWon" to JsonPrimitive(150L),
                "completedMissions" to JsonPrimitive(50L),
                "dailyResetKey" to JsonPrimitive(TerraVentureCatalog.currentDailyKey()),
                "claimedRewardLedger" to JsonArray(seedBattleLedger(385).map { JsonPrimitive(it) }),
                "combatStats" to JsonObject(
                    mapOf(
                        "shields_raised" to JsonPrimitive(150L),
                        "flawless_wins" to JsonPrimitive(40L),
                        "core_strikes_used" to JsonPrimitive(200L),
                    ),
                ),
            ),
        )
        val reloaded = OfflineGameRepository(storage)
        assertTrue(reloaded.ensurePlayerInitialized().isSuccess)
        var live = reloaded.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        val rewardId = TerraVentureCatalog.rewardsByMaster[MasterId.MASTER_KAKU]!!.first { it.requiredLevel == 5 }.id
        assertTrue(reloaded.completeMasterChallenge(live, MasterId.MASTER_KAKU.id, challenge.id).isSuccess)
        live = reloaded.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val coinsAfterChallenge = live.powerCoins
        assertTrue(
            "Duplicate Master Challenge claim must fail",
            reloaded.completeMasterChallenge(live, MasterId.MASTER_KAKU.id, challenge.id).isFailure,
        )
        live = reloaded.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(coinsAfterChallenge, live.powerCoins)
        assertEquals(386, live.claimedRewardLedger.size)

        assertTrue(reloaded.claimMasterReward(live, MasterId.MASTER_KAKU.id, rewardId).isSuccess)
        live = reloaded.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(387, live.claimedRewardLedger.size)
        assertTrue(
            "Duplicate Master Reward claim must fail",
            reloaded.claimMasterReward(live, MasterId.MASTER_KAKU.id, rewardId).isFailure,
        )
        live = reloaded.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(387, live.claimedRewardLedger.size)
    }
}
