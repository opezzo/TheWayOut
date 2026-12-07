package com.example

import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.data.OfflineStorage
import com.example.data.formatUserFriendlyFirestoreError
import com.example.model.ActiveExpeditionDeployment
import com.example.model.ExpeditionCatalog
import com.example.model.ExpeditionDifficulty
import com.example.model.ExpeditionEngine
import com.example.model.ExpeditionPassCatalog
import com.example.model.MasterChallengeCadence
import com.example.model.MasterId
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.SecureRewardClaimEngine
import com.example.model.SpecialOpsDifficulty
import com.example.model.TerraVentureCatalog
import com.google.firebase.firestore.FirebaseFirestoreException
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

/**
 * Comprehensive verification suite for:
 * 1. Expeditions reward claim recovery, idempotency, lockout elimination, and Master removal (with legacy normalization).
 * 2. Global Firestore error diagnostics (permission denied vs network vs auth vs domain validation, PII-free).
 * 3. Terra Venture authoritative eligibility enforcement across Daily, Weekly, Permanent, and Milestone/Capstone rewards.
 */
class ExpeditionsAndTerraVentureRepairTest {

    private class FaultInjectableStorage(
        private val delegate: InMemoryOfflineStorage = InMemoryOfflineStorage(),
    ) : OfflineStorage {
        var failNextSave: Boolean = false

        override fun readStateJson(): String? = delegate.readStateJson()

        override fun writeStateJson(json: String) {
            if (failNextSave) {
                failNextSave = false
                throw java.io.IOException("Simulated transient storage failure")
            }
            delegate.writeStateJson(json)
        }
    }

    private fun patchProfile(storage: InMemoryOfflineStorage, patch: Map<String, JsonElement>) {
        val raw = requireNotNull(storage.readStateJson()) { "Snapshot must exist before patching" }
        val root = Json.parseToJsonElement(raw) as JsonObject
        val profileObj = root["profile"] as JsonObject
        val nextProfile = JsonObject(profileObj + patch)
        val nextRoot = JsonObject(root + ("profile" to nextProfile))
        storage.writeStateJson(nextRoot.toString())
    }

    // =========================================================================
    // 1. EXPEDITIONS — LIFECYCLE, ATOMICITY, LOCKOUT RECOVERY & MASTER REMOVAL
    // =========================================================================

    @Test
    fun expedition_legitimateCompletionClaimsOnceAndFreesTeamAndSlot() = runTest {
        val storage = InMemoryOfflineStorage()
        val repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        val unlockedRanger = rangers.first { it.unlocked }
        val unlockedZord = zords.firstOrNull { it.unlocked }
        val exp = ExpeditionCatalog.allExpeditions.first()

        val startMs = 1_700_000_000_000L
        val deployRes = repo.deployExpedition(
            profile = profile,
            ownedRangers = rangers,
            ownedZords = zords,
            expeditionId = exp.id,
            difficulty = ExpeditionDifficulty.STANDARD,
            rangerId = unlockedRanger.rangerId,
            zordId = unlockedZord?.zordId ?: "",
            nowMs = startMs,
        )
        assertTrue("Deploy must succeed: ${deployRes.exceptionOrNull()?.message}", deployRes.isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Busy Ranger cannot be reused in another expedition while active
        val secondExp = ExpeditionCatalog.allExpeditions[1]
        val reuseRes = repo.deployExpedition(
            profile = profile,
            ownedRangers = rangers,
            ownedZords = zords,
            expeditionId = secondExp.id,
            difficulty = ExpeditionDifficulty.STANDARD,
            rangerId = unlockedRanger.rangerId,
            zordId = "",
            nowMs = startMs + 5_000L,
        )
        assertTrue("Busy Ranger must be blocked while deployed", reuseRes.isFailure)

        // Claim before completion fails with zero mutation
        val prematureRes = repo.claimExpedition(
            profile = profile,
            ownedRangers = rangers,
            ownedZords = zords,
            expeditionId = exp.id,
            nowMs = startMs + 10_000L,
        )
        assertTrue("Premature claim must fail", prematureRes.isFailure)
        val afterPremature = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(profile.powerCoins, afterPremature.powerCoins)
        assertTrue(afterPremature.activeExpeditions.containsKey(exp.id))

        // Offline elapsed time completion succeeds
        val durationMs = ExpeditionDifficulty.STANDARD.durationSeconds * 1000L
        val finishMs = startMs + durationMs + 1_000L
        val coinsBefore = profile.powerCoins
        val gemsBefore = profile.expeditionGems
        val claimRes = repo.claimExpedition(
            profile = profile,
            ownedRangers = rangers,
            ownedZords = zords,
            expeditionId = exp.id,
            nowMs = finishMs,
        )
        assertTrue("Completed expedition claim must succeed: ${claimRes.exceptionOrNull()?.message}", claimRes.isSuccess)
        val report = claimRes.getOrThrow()
        assertTrue("Rewards must be positive", report.powerCoinsEarned > 0 && report.expeditionGemsEarned > 0)

        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(coinsBefore + report.powerCoinsEarned, profile.powerCoins)
        assertEquals(gemsBefore + report.expeditionGemsEarned, profile.expeditionGems)
        assertFalse("Active slot must be cleared after claim", profile.activeExpeditions.containsKey(exp.id))
        assertEquals(1L, profile.completedExpeditionCounts[exp.id])
        val ledgerKey = ExpeditionEngine.deploymentClaimKey(exp.id, startMs)
        assertTrue("Claim ledger must record deployment key", ledgerKey in profile.claimedRewardLedger)

        // Duplicate claim attempt rejected with zero double-grant
        val dupRes = repo.claimExpedition(
            profile = profile,
            ownedRangers = rangers,
            ownedZords = zords,
            expeditionId = exp.id,
            nowMs = finishMs + 1_000L,
        )
        assertTrue("Duplicate claim must fail", dupRes.isFailure)
        val afterDup = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(profile.powerCoins, afterDup.powerCoins)
        assertEquals(profile.expeditionGems, afterDup.expeditionGems)

        // Ranger is freed and can be redeployed cleanly
        val redeployRes = repo.deployExpedition(
            profile = afterDup,
            ownedRangers = rangers,
            ownedZords = zords,
            expeditionId = secondExp.id,
            difficulty = ExpeditionDifficulty.STANDARD,
            rangerId = unlockedRanger.rangerId,
            zordId = "",
            nowMs = finishMs + 2_000L,
        )
        assertTrue("Freed Ranger must be redeployable: ${redeployRes.exceptionOrNull()?.message}", redeployRes.isSuccess)
    }

    @Test
    fun expedition_failedSaveDoesNotConsumeRewardAndRetrySucceedsWithoutLockout() = runTest {
        val backing = InMemoryOfflineStorage()
        val storage = FaultInjectableStorage(backing)
        var repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        // Satisfy unlock prerequisite for exp2
        patchProfile(
            backing,
            mapOf<String, JsonElement>("expeditionStats" to JsonObject(mapOf<String, JsonElement>(ExpeditionCatalog.STAT_TOTAL_COMPLETED to JsonPrimitive(5L)))),
        )
        repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        val unlockedRangers = rangers.filter { it.unlocked }
        assertTrue("Need at least 2 unlocked rangers", unlockedRangers.size >= 2)

        val exp1 = ExpeditionCatalog.allExpeditions[0]
        val exp2 = ExpeditionCatalog.allExpeditions[1]
        val startMs = 1_700_000_000_000L

        assertTrue(
            repo.deployExpedition(profile, rangers, zords, exp1.id, ExpeditionDifficulty.STANDARD, unlockedRangers[0].rangerId, "", startMs).isSuccess,
        )
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val deploy2Res = repo.deployExpedition(profile, rangers, zords, exp2.id, ExpeditionDifficulty.VETERAN, unlockedRangers[1].rangerId, "", startMs + 60_000L)
        assertTrue("Second simultaneous expedition deployment must succeed: ${deploy2Res.exceptionOrNull()?.message}", deploy2Res.isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(2, profile.activeExpeditions.size)

        val duration1Ms = ExpeditionDifficulty.STANDARD.durationSeconds * 1000L
        val finishExp1Ms = startMs + duration1Ms + 1_000L
        val coinsBefore = profile.powerCoins

        // Simulate transient storage failure during exp1 claim
        storage.failNextSave = true
        val failedClaim = repo.claimExpedition(profile, rangers, zords, exp1.id, finishExp1Ms)
        assertTrue("Failed save must surface failure", failedClaim.isFailure)

        // State must be completely unmutated and reward NOT consumed
        val afterFail = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(coinsBefore, afterFail.powerCoins)
        assertTrue("exp1 must remain active for retry", afterFail.activeExpeditions.containsKey(exp1.id))
        assertTrue("exp2 must remain unaffected", afterFail.activeExpeditions.containsKey(exp2.id))
        assertFalse(ExpeditionEngine.deploymentClaimKey(exp1.id, startMs) in afterFail.claimedRewardLedger)

        // Retry succeeds cleanly and awards rewards once
        val retryClaim = repo.claimExpedition(afterFail, rangers, zords, exp1.id, finishExp1Ms + 1_000L)
        assertTrue("Retry claim must succeed: ${retryClaim.exceptionOrNull()?.message}", retryClaim.isSuccess)
        val afterRetry = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertFalse(afterRetry.activeExpeditions.containsKey(exp1.id))
        assertTrue("Independent exp2 timer must stay intact", afterRetry.activeExpeditions.containsKey(exp2.id))
        assertEquals(coinsBefore + retryClaim.getOrThrow().powerCoinsEarned, afterRetry.powerCoins)

        // exp2 still completes and claims independently at its own finish time
        val duration2Ms = ExpeditionDifficulty.VETERAN.durationSeconds * 1000L
        val finishExp2Ms = startMs + 60_000L + duration2Ms + 1_000L
        val claim2 = repo.claimExpedition(afterRetry, rangers, zords, exp2.id, finishExp2Ms)
        assertTrue("Second simultaneous expedition must claim cleanly", claim2.isSuccess)
    }

    @Test
    fun expedition_staleDuplicateSlotInLedgerAutoRecoversWithoutDoubleGrantOrLockout() = runTest {
        val storage = InMemoryOfflineStorage()
        var repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        val ranger = rangers.first { it.unlocked }
        val exp = ExpeditionCatalog.allExpeditions.first()
        val startMs = 1_700_000_000_000L
        val durationMs = ExpeditionDifficulty.STANDARD.durationSeconds * 1000L
        val encoded = ExpeditionEngine.encodeDeployment(
            ActiveExpeditionDeployment(
                expeditionId = exp.id,
                difficultyKey = ExpeditionDifficulty.STANDARD.key,
                rangerId = ranger.rangerId,
                zordId = "",
                startedAtMs = startMs,
                durationMs = durationMs,
            ),
        )
        val ledgerKey = ExpeditionEngine.deploymentClaimKey(exp.id, startMs)

        // Simulate a stale/interrupted state where ledger already recorded claim, yet slot remained stuck
        patchProfile(
            storage,
            mapOf(
                "activeExpeditions" to JsonObject(mapOf(exp.id to JsonPrimitive(encoded))),
                "claimedRewardLedger" to JsonArray(listOf(JsonPrimitive(ledgerKey))),
            ),
        )
        repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val stuckProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val coinsBefore = stuckProfile.powerCoins

        val res = repo.claimExpedition(stuckProfile, rangers, zords, exp.id, startMs + durationMs + 5_000L)
        assertTrue("Duplicate ledger claim must not re-grant rewards", res.isFailure)

        val recovered = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals("Coins must not be double-granted", coinsBefore, recovered.powerCoins)
        assertFalse("Stale slot must be automatically cleared to eliminate lockout", recovered.activeExpeditions.containsKey(exp.id))
        // Redeploying the previously stuck Ranger now succeeds!
        val redeploy = repo.deployExpedition(recovered, rangers, zords, exp.id, ExpeditionDifficulty.STANDARD, ranger.rangerId, "", startMs + 99_999_999L)
        assertTrue("Previously stuck Ranger must be deployable again", redeploy.isSuccess)
    }

    @Test
    fun expedition_lowerGradeValidRewardsAndMasterRemovedWithLegacyMasterNormalization() = runTest {
        // 1. Master removed from Expeditions ONLY (4 tiers); Special Ops Master intact
        assertEquals(4, ExpeditionDifficulty.entries.size)
        assertFalse(ExpeditionDifficulty.entries.any { it.key.equals("master", ignoreCase = true) })
        assertTrue(SpecialOpsDifficulty.entries.contains(SpecialOpsDifficulty.MASTER))

        // 2. Lower-grade (1-star) deployment yields valid positive rewards
        val exp = ExpeditionCatalog.allExpeditions.maxBy { it.baseTargetPower }
        val weakRanger = OwnedRanger(rangerId = "mmpr_red", unlocked = true, level = 1L, stars = 1L)
        val lowGradePreview = ExpeditionEngine.evaluateDeployment(
            expedition = exp,
            difficulty = ExpeditionDifficulty.OVERDRIVE,
            rangerId = weakRanger.rangerId,
            zordId = "",
            ownedRangers = listOf(weakRanger),
            ownedZords = emptyList(),
            profile = PlayerProfile(),
        )
        assertTrue("Low power squad should project lower star grade (1..2)", lowGradePreview.projectedStars <= 2)
        assertTrue("Lower grade must still yield positive rewards", lowGradePreview.powerCoins > 0 && lowGradePreview.expeditionGems > 0)

        // 3. Legacy saved "master" deployment normalizes safely to OVERDRIVE preserving timer & team and is collectible
        val storage = InMemoryOfflineStorage()
        var repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val rangers = repo.observeOwnedRangers(OfflineGameRepository.OFFLINE_USER_ID).first()
        val zords = repo.observeOwnedZords(OfflineGameRepository.OFFLINE_USER_ID).first()
        val unlockedRanger = rangers.first { it.unlocked }
        val startMs = 1_700_000_000_000L
        val durationMs = ExpeditionDifficulty.OVERDRIVE.durationSeconds * 1000L
        val legacyEncoded = "master|${unlockedRanger.rangerId}||$startMs|$durationMs"

        val decoded = ExpeditionEngine.decodeDeployment(legacyEncoded)
        assertNotNull(decoded)
        assertEquals(ExpeditionDifficulty.OVERDRIVE, ExpeditionDifficulty.fromKey(decoded!!.difficultyKey))
        assertEquals(ExpeditionDifficulty.OVERDRIVE.key, decoded.difficultyKey)
        assertEquals(startMs, decoded.startedAtMs)
        assertEquals(durationMs, decoded.durationMs)
        assertEquals(unlockedRanger.rangerId, decoded.rangerId)

        patchProfile(
            storage,
            mapOf("activeExpeditions" to JsonObject(mapOf(exp.id to JsonPrimitive(legacyEncoded)))),
        )
        repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        val legacyProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        val claimRes = repo.claimExpedition(
            profile = legacyProfile,
            ownedRangers = rangers,
            ownedZords = zords,
            expeditionId = exp.id,
            nowMs = startMs + durationMs + 5_000L,
        )
        assertTrue("Legacy master expedition must remain collectible: ${claimRes.exceptionOrNull()?.message}", claimRes.isSuccess)
        assertEquals(ExpeditionDifficulty.OVERDRIVE, claimRes.getOrThrow().difficulty)
        val afterClaim = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertFalse(afterClaim.activeExpeditions.containsKey(exp.id))
    }

    // =========================================================================
    // 2. DIAGNOSTIC ERROR FORMATTING (PERMISSION DENIED VS NETWORK VS DOMAIN)
    // =========================================================================

    @Test
    fun firestoreErrorFormatter_distinguishesPermissionAuthNetworkAndDomainWithoutLeakingPii() {
        val permEx = RuntimeException("PERMISSION_DENIED: Cloud permission denied on users/uid/profile")
        val permMsg = formatUserFriendlyFirestoreError(permEx, "Action failed")
        assertTrue("Permission error must remain visible and clear", permMsg.contains("Permission denied", ignoreCase = true))

        val authEx = RuntimeException("UNAUTHENTICATED: user must be signed in")
        val authMsg = formatUserFriendlyFirestoreError(authEx, "Action failed")
        assertTrue(authMsg.contains("sign in", ignoreCase = true))

        val netEx = RuntimeException("Connection interrupted. Please try again.")
        val netMsg = formatUserFriendlyFirestoreError(netEx, "Action failed")
        assertTrue(netMsg.contains("Connection interrupted", ignoreCase = true))

        val domainEx = IllegalStateException("Requirement not yet met for Daily Lotus Dojo Sparring (1/3).")
        assertEquals(domainEx.message, formatUserFriendlyFirestoreError(domainEx, "Fallback"))
    }

    // =========================================================================
    // 3. TERRA VENTURE — AUTHORITATIVE ELIGIBILITY, RESET & NO BYPASSES
    // =========================================================================

    @Test
    fun terraVenture_brandNewProfileHasZeroAutoSatisfiedChallengesAcrossAllSixMasters() {
        val todayKey = TerraVentureCatalog.currentDailyKey()
        val weekKey = TerraVentureCatalog.currentWeeklyKey()
        val freshProfile = PlayerProfile(
            activeMasterId = MasterId.MASTER_KAKU.id,
            dailyResetKey = todayKey,
        )

        TerraVentureCatalog.challenges.forEach { ch ->
            val progress = TerraVentureCatalog.evaluateChallengeProgress(ch, freshProfile, todayKey, weekKey)
            assertTrue(
                "Challenge ${ch.id} (${ch.cadence}) must NOT be pre-satisfied on fresh profile (progress=$progress/${ch.targetCount})",
                progress < ch.targetCount,
            )
            assertFalse(
                "Challenge ${ch.id} must NOT be eligible on fresh profile",
                TerraVentureCatalog.isChallengeEligibleToClaim(ch, freshProfile, todayKey, weekKey),
            )
        }
    }

    @Test
    fun terraVenture_utcDayAndWeekRolloverResetsProgressToZeroAndBlocksStaleClaims() {
        val day1 = "2026-12-05"
        val day2 = "2026-12-06"
        val week1 = "2026-W49"
        val week2 = "2026-W50"

        // Player completed 100 lifetime battles AND 5 battles on day1 / 12 battles in week1
        val profileDay1 = PlayerProfile(
            activeMasterId = MasterId.MASTER_KAKU.id,
            totalBattlesWon = 100L,
            completedMissions = 50L,
            dailyResetKey = day1,
            dailyProgress = mapOf("battles_won" to 5L, "shields_raised" to 10L),
            combatStats = mapOf(
                TerraVentureCatalog.weeklyStatKey("battles_won", week1) to 12L,
                TerraVentureCatalog.weeklyStatKey("zord_deploys", week1) to 12L,
                "flawless_wins" to 50L,
                "zord_deploys" to 50L,
            ),
        )

        val kakuDaily = TerraVentureCatalog.challenges.first { it.id == "kaku_d2_daily_sparring" }
        val kakuWeekly = TerraVentureCatalog.challenges.first { it.id == "kaku_w1_iron_fortress" }

        // On day1 / week1, both are legitimately satisfied
        assertEquals(3, TerraVentureCatalog.evaluateChallengeProgress(kakuDaily, profileDay1, day1, week1))
        assertNull(TerraVentureCatalog.validateChallengeClaim(kakuDaily, profileDay1, day1, week1))
        assertEquals(10, TerraVentureCatalog.evaluateChallengeProgress(kakuWeekly, profileDay1, day1, week1))
        assertNull(TerraVentureCatalog.validateChallengeClaim(kakuWeekly, profileDay1, day1, week1))

        // After UTC daily reset (day2), daily progress MUST drop to 0 despite 100 lifetime wins & day1 dailyProgress
        assertEquals(0, TerraVentureCatalog.evaluateChallengeProgress(kakuDaily, profileDay1, day2, week1))
        assertNotNull(TerraVentureCatalog.validateChallengeClaim(kakuDaily, profileDay1, day2, week1))

        // After UTC weekly reset (week2), weekly progress MUST drop to 0 despite lifetime stats & week1 stats
        assertEquals(0, TerraVentureCatalog.evaluateChallengeProgress(kakuWeekly, profileDay1, day2, week2))
        assertNotNull(TerraVentureCatalog.validateChallengeClaim(kakuWeekly, profileDay1, day2, week2))
    }

    @Test
    fun terraVenture_incompleteChallengeClaimRejectedWithZeroMutationThenClaimableOnceEarned() = runTest {
        val storage = InMemoryOfflineStorage()
        val repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(repo.commitMaster(profile, MasterId.MASTER_KAKU.id).isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        val dailyChallenge = TerraVentureCatalog.challenges.first { it.id == "kaku_d2_daily_sparring" }
        val coinsBefore = profile.powerCoins
        val crystalsBefore = profile.morphinCrystals
        val xpBefore = profile.masterXp[MasterId.MASTER_KAKU.id] ?: 0L

        // Attempt to claim with tampered client profile claiming 99 wins today — authoritative persisted state has 0 wins!
        val tamperedProfile = profile.copy(
            dailyResetKey = TerraVentureCatalog.currentDailyKey(),
            dailyProgress = mapOf("battles_won" to 99L),
        )
        val rejected = repo.completeMasterChallenge(tamperedProfile, MasterId.MASTER_KAKU.id, dailyChallenge.id)
        assertTrue("Authoritative repo must reject tampered/incomplete daily claim", rejected.isFailure)

        // Verify ZERO mutation on rejected claim
        val afterReject = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(coinsBefore, afterReject.powerCoins)
        assertEquals(crystalsBefore, afterReject.morphinCrystals)
        assertEquals(xpBefore, afterReject.masterXp[MasterId.MASTER_KAKU.id] ?: 0L)
        assertFalse(TerraVentureCatalog.isChallengeCompleted(dailyChallenge, afterReject.completedMasterChallengeIds))

        // Legitimately win 3 battles today via real repository calls
        repeat(3) {
            val p = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
            assertTrue(
                repo.recordBattleRewards(
                    profile = p,
                    coinsDelta = 50,
                    crystalsDelta = 5,
                    keysDelta = 0,
                    passXpDelta = 20,
                    alloysDelta = 0,
                    coresDelta = 0,
                    playerXpDelta = 20,
                    shardTargetId = null,
                    shardAmount = 0,
                    isZordShard = false,
                    isMissionVictory = true,
                    starsEarned = 3,
                ).isSuccess,
            )
        }

        // Now claim MUST succeed cleanly!
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        val coinsBeforeClaim = profile.powerCoins
        val claimSuccess = repo.completeMasterChallenge(profile, MasterId.MASTER_KAKU.id, dailyChallenge.id)
        assertTrue("Legitimately completed daily challenge must be claimable: ${claimSuccess.exceptionOrNull()?.message}", claimSuccess.isSuccess)

        val afterClaim = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(coinsBeforeClaim + dailyChallenge.rewardCoins, afterClaim.powerCoins)
        assertTrue(TerraVentureCatalog.isChallengeCompleted(dailyChallenge, afterClaim.completedMasterChallengeIds))
        assertTrue(TerraVentureCatalog.challengeLedgerKey(dailyChallenge) in afterClaim.claimedRewardLedger)

        // Second claim attempt same day must be rejected with zero mutation
        val dupClaim = repo.completeMasterChallenge(afterClaim, MasterId.MASTER_KAKU.id, dailyChallenge.id)
        assertTrue("Duplicate daily claim must be rejected", dupClaim.isFailure)
        val afterDup = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(afterClaim.powerCoins, afterDup.powerCoins)
    }

    @Test
    fun terraVenture_milestoneAndLegacyRewardsEnforceEligibilityAndRejectDuplicateClaims() = runTest {
        val storage = InMemoryOfflineStorage()
        var repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        var profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(repo.commitMaster(profile, MasterId.ZORDON.id).isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        val zordonRewards = TerraVentureCatalog.rewardsByMaster[MasterId.ZORDON].orEmpty()
        val milestoneReward = zordonRewards.first { !it.isLegacy && it.requiredLevel >= 5 }
        val legacyReward = zordonRewards.first { it.isLegacy }

        // Tampered client profile claiming Lv.100 must still be rejected by authoritative repo
        val tamperedLv100 = profile.copy(
            masterLevels = mapOf(MasterId.ZORDON.id to 100L),
            completedMasterIds = listOf(MasterId.ZORDON.id),
        )
        assertTrue(repo.claimMasterReward(tamperedLv100, MasterId.ZORDON.id, milestoneReward.id).isFailure)
        assertTrue(repo.claimMasterReward(tamperedLv100, MasterId.ZORDON.id, legacyReward.id).isFailure)
        val unchanged = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(unchanged.claimedMasterRewardIds.isEmpty())

        // Seed legitimate persisted Lv.requiredLevel on storage
        patchProfile(
            storage,
            mapOf(
                "masterLevels" to JsonObject(
                    mapOf(MasterId.ZORDON.id to JsonPrimitive(milestoneReward.requiredLevel.toLong())),
                ),
            ),
        )
        repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)
        profile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // Milestone reward now claims once
        val firstClaim = repo.claimMasterReward(profile, MasterId.ZORDON.id, milestoneReward.id)
        assertTrue("Eligible milestone reward must succeed: ${firstClaim.exceptionOrNull()?.message}", firstClaim.isSuccess)
        val afterFirst = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertTrue(milestoneReward.id in afterFirst.claimedMasterRewardIds)
        assertTrue(TerraVentureCatalog.rewardLedgerKey(milestoneReward.id) in afterFirst.claimedRewardLedger)

        // Duplicate milestone reward claim MUST fail with zero mutation
        val coinsAfterFirst = afterFirst.powerCoins
        val dupMilestone = repo.claimMasterReward(afterFirst, MasterId.ZORDON.id, milestoneReward.id)
        assertTrue("Duplicate milestone reward claim must be rejected", dupMilestone.isFailure)
        val afterDup = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!
        assertEquals(coinsAfterFirst, afterDup.powerCoins)

        // Legacy capstone still rejected because Zordon is not 100% completed
        assertTrue(repo.claimMasterReward(afterDup, MasterId.ZORDON.id, legacyReward.id).isFailure)
    }

    @Test
    fun expedition_zeroPlayFullPassExploitAutoRepairsAndRestoresDeployAndPassClaim() = runTest {
        val storage = InMemoryOfflineStorage()
        var repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        val uid = OfflineGameRepository.OFFLINE_USER_ID
        val rangers = repo.observeOwnedRangers(uid).first()
        val zords = repo.observeOwnedZords(uid).first()
        val unlockedRangers = rangers.filter { it.unlocked }
        assertTrue("Expected at least 2 unlocked starter rangers", unlockedRangers.size >= 2)
        val rangerA = unlockedRangers[0]
        val rangerB = unlockedRangers[1]

        // Simulate a profile corrupted by the zero-play full-pass exploit:
        // - 0 completed expeditions
        // - expeditionPassXp inflated to Lv. 500 (151,800 XP)
        // - EP_1..EP_500 in claimedExpeditionPassLevels
        // - exp_pass:lvl:1..500 and exp_pass:prestige:1..3 in claimedRewardLedger
        // - starter Rangers trapped in orphaned ("exp_removed_legacy") and un-earned hidden prestige ("exp_turbo_prestige_phantom") activeExpeditions slots
        val all500ClaimKeys = (1..ExpeditionPassCatalog.MAX_LEVEL).map { JsonPrimitive("EP_$it") }
        val pollutedLedger = buildList {
            add(JsonPrimitive("tower:milestone:ZEOTOWER_F1"))
            for (lvl in 1..ExpeditionPassCatalog.MAX_LEVEL) {
                add(JsonPrimitive(SecureRewardClaimEngine.expeditionPassLevelClaimId(lvl)))
            }
            for (c in 1..3) {
                add(JsonPrimitive(SecureRewardClaimEngine.expeditionPassPrestigeClaimId(c)))
            }
        }
        val futureStartMs = 9_999_999_999_999L
        patchProfile(
            storage,
            mapOf(
                "completedExpeditionCounts" to JsonObject(emptyMap()),
                "expeditionStats" to JsonObject(mapOf("prestige_claimed" to JsonPrimitive(3L))),
                "expeditionPassXp" to JsonPrimitive(ExpeditionPassCatalog.totalXpForMaxLevel + 6_000L),
                "claimedExpeditionPassLevels" to kotlinx.serialization.json.JsonArray(all500ClaimKeys),
                "claimedRewardLedger" to kotlinx.serialization.json.JsonArray(pollutedLedger),
                "activeExpeditions" to JsonObject(
                    mapOf(
                        "exp_removed_legacy" to JsonPrimitive("standard|${rangerA.rangerId}||1000|900000"),
                        "exp_turbo_prestige_phantom" to JsonPrimitive("overdrive|${rangerB.rangerId}||$futureStartMs|28800000"),
                    ),
                ),
                "rewardIntegrityRepairedVersion" to JsonPrimitive(2L),
            ),
        )

        // Reload repository: reconcileCatalogAdditions + repairProfileIntegrity must auto-heal the profile
        repo = OfflineGameRepository(storage)
        assertTrue(repo.ensurePlayerInitialized().isSuccess)

        var repairedProfile = repo.observeProfile(uid).first()!!
        assertEquals("Zero-play exploit pass XP must be reset to 0", 0L, repairedProfile.expeditionPassXp)
        assertTrue("Zero-play exploit claimed levels must be cleared", repairedProfile.claimedExpeditionPassLevels.isEmpty())
        assertTrue(
            "Un-earned exp_pass:lvl:* ledger keys must be stripped so future level-ups remain claimable",
            repairedProfile.claimedRewardLedger.none { it.startsWith("exp_pass:lvl:") || it.startsWith("exp_pass:prestige:") },
        )
        assertTrue(
            "Non-expedition ledger keys must be preserved",
            "tower:milestone:ZEOTOWER_F1" in repairedProfile.claimedRewardLedger,
        )
        assertTrue("Orphaned and un-earned hidden prestige slots must be cleared", repairedProfile.activeExpeditions.isEmpty())
        assertTrue("Rangers must no longer be locked as busy", ExpeditionEngine.busyRangerIds(repairedProfile).isEmpty())

        // Player can now deploy Rangers normally
        val t0 = 5_000_000L
        val deployRes = repo.deployExpedition(
            profile = repairedProfile,
            ownedRangers = rangers,
            ownedZords = zords,
            expeditionId = "exp_grid_recon",
            difficulty = ExpeditionDifficulty.OVERDRIVE,
            rangerId = rangerA.rangerId,
            zordId = null,
            nowMs = t0,
        )
        assertTrue("Player must be able to deploy Ranger after repair: ${deployRes.exceptionOrNull()?.message}", deployRes.isSuccess)

        // Advance past timer and claim expedition rewards
        repairedProfile = repo.observeProfile(uid).first()!!
        val readyAt = t0 + ExpeditionDifficulty.OVERDRIVE.durationSeconds * 1000L + 1_000L
        val claimExpRes = repo.claimExpedition(
            profile = repairedProfile,
            ownedRangers = rangers,
            ownedZords = zords,
            expeditionId = "exp_grid_recon",
            nowMs = readyAt,
        )
        assertTrue("Player must be able to collect Expedition rewards: ${claimExpRes.exceptionOrNull()?.message}", claimExpRes.isSuccess)

        // Verify Pass XP increased and Level 1 is now claimable AND succeeds when claimed
        repairedProfile = repo.observeProfile(uid).first()!!
        val passSnap = ExpeditionPassCatalog.computeSnapshot(repairedProfile)
        assertTrue("Pass level must advance to at least 1 after completing expedition (xp=${repairedProfile.expeditionPassXp})", passSnap.currentLevel >= 1)
        assertTrue("Claimable base level count must be >= 1", passSnap.claimableBaseLevelCount >= 1)

        val claimPassLv1 = repo.claimExpeditionPassLevel(repairedProfile, 1)
        assertTrue("Player must be able to collect Pass Lv. 1 reward: ${claimPassLv1.exceptionOrNull()?.message}", claimPassLv1.isSuccess)
    }
}
