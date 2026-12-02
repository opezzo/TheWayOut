package com.example.model

/**
 * Authoritative, centralized reward-integrity engine enforcing zero auto-grants,
 * deterministic unique claim IDs, persistent non-truncating claim ledgers,
 * independent progression eligibility checks, and safe corrupted-state repair.
 *
 * All UI screens are strictly display-only; all reward mutations MUST pass
 * through this engine inside atomic repository transactions / mutexes.
 */
object SecureRewardClaimEngine {

    const val CURRENT_INTEGRITY_VERSION: Long = 2L

    /**
     * Hard safety ceiling for a single Expedition's Pass XP grant so corrupted
     * timers or malformed payloads cannot jump a player to Lv. 500 in one action.
     */
    const val MAX_SINGLE_EXPEDITION_PASS_XP: Long = 2_500L

    // --- Deterministic Unique Claim ID Generators ---

    fun expeditionPassLevelClaimId(level: Int): String = "exp_pass:lvl:$level"
    fun expeditionPassPrestigeClaimId(cycleIndex: Int): String = "exp_pass:prestige:$cycleIndex"
    fun seasonPassRankClaimId(trackKey: String, rank: Int): String = "season_pass:$trackKey:rank:$rank"
    fun seasonPassPrestigeClaimId(trackKey: String, cycleIndex: Int): String = "season_pass:$trackKey:prestige:$cycleIndex"
    fun seasonPassActClaimId(actId: String): String = "season_pass:act:$actId"
    fun towerMilestoneClaimId(milestoneKey: String): String = "tower:milestone:$milestoneKey"
    fun dailyMissionClaimId(todayKey: String, missionId: String): String = "daily:$todayKey:mission:$missionId"
    fun dailyBonusClaimId(todayKey: String): String = "daily:$todayKey:bonus"
    fun chapterChestClaimId(chestId: String): String = "chapter:chest:$chestId"
    fun codexRewardClaimId(rewardKey: String): String = "codex:$rewardKey"
    fun masterRewardClaimId(masterId: String, rewardId: String): String = "master:$masterId:$rewardId"
    fun specialOpsChallengeClaimId(weekKey: String, challengeId: String): String = "specops:$weekKey:chal:$challengeId"
    fun actMilestoneClaimId(actId: String, milestoneId: String): String = "campaign_act:$actId:ms:$milestoneId"
    fun actChallengeClaimId(actId: String, challengeId: String): String = "campaign_act:$actId:ch:$challengeId"
    fun actMasteryClaimId(actId: String): String = "campaign_act:$actId:mastery"
    fun gridDungeonRoomClaimId(weekKey: String, roomId: String): String = "grid_dungeon:$weekKey:room:$roomId"
    fun gridDungeonChallengeBossClaimId(weekKey: String, bossId: String, modifierCount: Int): String =
        "grid_dungeon:$weekKey:challenge_boss:$bossId:m$modifierCount"
    fun endlessArenaRunClaimId(runId: String): String = "endless_arena:run:$runId"

    sealed interface ClaimValidationResult {
        data class Eligible(val claimId: String) : ClaimValidationResult
        data class Rejected(val reason: String, val isDuplicate: Boolean = false) : ClaimValidationResult
    }

    /**
     * Appends newly granted deterministic claim IDs to the persistent ledger WITHOUT
     * destructive truncation (never drops historical claim IDs).
     */
    fun appendToLedger(existingLedger: List<String>, newClaimIds: Collection<String>): List<String> {
        if (newClaimIds.isEmpty()) return existingLedger.distinct()
        val merged = LinkedHashSet<String>(existingLedger.size + newClaimIds.size)
        existingLedger.forEach { if (it.isNotBlank()) merged.add(it) }
        newClaimIds.forEach { if (it.isNotBlank()) merged.add(it) }
        return merged.toList()
    }

    fun isClaimedInLedger(profile: PlayerProfile, claimId: String): Boolean =
        claimId in profile.claimedRewardLedger

    // --- Independent Eligibility Validators ---

    fun validateExpeditionPassLevelClaim(
        profile: PlayerProfile,
        level: Int,
    ): ClaimValidationResult {
        if (level !in 1..ExpeditionPassCatalog.MAX_LEVEL) {
            return ClaimValidationResult.Rejected("Invalid Expedition Pass level $level.")
        }
        val safeXp = profile.expeditionPassXp.coerceAtLeast(0L)
        val requiredXp = ExpeditionPassCatalog.cumulativeXpForLevel(level)
        if (safeXp < requiredXp) {
            return ClaimValidationResult.Rejected(
                "Expedition Pass Lv. $level is locked (need $requiredXp XP, currently $safeXp XP).",
            )
        }
        val legacyKey = ExpeditionPassCatalog.levelClaimKey(level)
        val claimId = expeditionPassLevelClaimId(level)
        if (legacyKey in profile.claimedExpeditionPassLevels || claimId in profile.claimedRewardLedger) {
            return ClaimValidationResult.Rejected(
                "Expedition Pass Lv. $level has already been claimed.",
                isDuplicate = true,
            )
        }
        return ClaimValidationResult.Eligible(claimId)
    }

    fun validateExpeditionPassPrestigeClaim(
        profile: PlayerProfile,
    ): ClaimValidationResult {
        val snap = ExpeditionPassCatalog.computeSnapshot(profile)
        if (!snap.isPrestigeUnlocked || snap.claimablePrestigeCycles <= 0) {
            return ClaimValidationResult.Rejected(
                "Earn ${ExpeditionPassCatalog.PRESTIGE_XP_STEP} XP past Lv. ${ExpeditionPassCatalog.MAX_LEVEL} for the next Prestige cache.",
            )
        }
        val nextCycleIndex = snap.prestigeClaimedCycles + 1
        val claimId = expeditionPassPrestigeClaimId(nextCycleIndex)
        if (claimId in profile.claimedRewardLedger) {
            return ClaimValidationResult.Rejected(
                "Expedition Prestige cache #$nextCycleIndex has already been claimed.",
                isDuplicate = true,
            )
        }
        return ClaimValidationResult.Eligible(claimId)
    }

    fun validateSeasonPassRankClaim(
        profile: PlayerProfile,
        trackId: SeasonPassTrackId,
        rank: Int,
    ): ClaimValidationResult {
        val rankDef = BattlePassCatalog.ranksForTrack(trackId).find { it.rank == rank }
            ?: return ClaimValidationResult.Rejected("Invalid Battle Pass rank $rank.")
        val trackXp = BattlePassCatalog.xpForTrack(profile, trackId).coerceAtLeast(0L)
        if (trackXp < rankDef.requiredXp) {
            return ClaimValidationResult.Rejected(
                "Earn ${rankDef.requiredXp - trackXp} more Standing on ${trackId.shortLabel} to reach Rank $rank!",
            )
        }
        val legacyKey = trackId.rankClaimKey(rank)
        val claimId = seasonPassRankClaimId(trackId.id, rank)
        if (legacyKey in profile.claimedPassTiers || claimId in profile.claimedRewardLedger) {
            return ClaimValidationResult.Rejected(
                "${trackId.shortLabel} Rank $rank already claimed.",
                isDuplicate = true,
            )
        }
        return ClaimValidationResult.Eligible(claimId)
    }

    fun validateTowerMilestoneClaim(
        profile: PlayerProfile,
        towerId: BattleTowerId,
        floor: Int,
    ): ClaimValidationResult {
        val milestone = BattleTowerCatalog.milestoneFor(towerId, floor)
            ?: return ClaimValidationResult.Rejected("No milestone exists on Floor $floor.")
        val highestCleared = BattleTowerCatalog.snapshotFor(profile, towerId).highestFloor
        if (highestCleared < floor) {
            return ClaimValidationResult.Rejected(
                "Clear ${towerId.title} Floor $floor before claiming this milestone (highest cleared: $highestCleared).",
            )
        }
        val claimId = towerMilestoneClaimId(milestone.milestoneKey)
        if (milestone.milestoneKey in profile.claimedTowerMilestones || claimId in profile.claimedRewardLedger) {
            return ClaimValidationResult.Rejected(
                "Floor $floor milestone has already been claimed.",
                isDuplicate = true,
            )
        }
        return ClaimValidationResult.Eligible(claimId)
    }

    fun validateUniqueLedgerClaim(
        profile: PlayerProfile,
        claimId: String,
        legacyClaimed: Boolean = false,
        alreadyClaimedMessage: String = "Reward already claimed.",
    ): ClaimValidationResult {
        if (legacyClaimed || claimId in profile.claimedRewardLedger) {
            return ClaimValidationResult.Rejected(alreadyClaimedMessage, isDuplicate = true)
        }
        return ClaimValidationResult.Eligible(claimId)
    }

    /**
     * Safely audits and repairs invalid/corrupted claim states on load without
     * wiping legitimate earned progression, currencies, Rangers, Zords, or unlocks.
     *
     * Specifically:
     * 1. Clamps negative XP / balances to 0.
     * 2. Deduplicates claim lists and backfills deterministic ledger IDs for all
     *    legitimately claimed rewards so they can never be re-claimed.
     * 3. Removes impossible claim flags for levels strictly above the player's
     *    authoritative earned level (e.g., from a previous client bug) without
     *    modifying earned balances or legitimate unlocked items.
     */
    fun repairProfileIntegrity(profile: PlayerProfile): PlayerProfile {
        val safeExpXp = profile.expeditionPassXp.coerceAtLeast(0L)
        val snap = ExpeditionPassCatalog.computeSnapshot(profile.copy(expeditionPassXp = safeExpXp))

        val validExpClaimKeys = profile.claimedExpeditionPassLevels
            .distinct()
            .filter { key ->
                val lvl = key.removePrefix("EP_").toIntOrNull()
                lvl != null && lvl in 1..snap.currentLevel
            }

        val backfillLedger = mutableListOf<String>()
        validExpClaimKeys.forEach { key ->
            val lvl = key.removePrefix("EP_").toIntOrNull()
            if (lvl != null) backfillLedger += expeditionPassLevelClaimId(lvl)
        }
        val safePrestigeClaimed = (profile.expeditionStats["prestige_claimed"] ?: 0L)
            .coerceIn(0L, snap.prestigeCompletedCycles.toLong())
        for (cycle in 1..safePrestigeClaimed.toInt()) {
            backfillLedger += expeditionPassPrestigeClaimId(cycle)
        }
        profile.claimedTowerMilestones.distinct().forEach { mk ->
            backfillLedger += towerMilestoneClaimId(mk)
        }
        profile.claimedChapterChests.distinct().forEach { ck ->
            backfillLedger += chapterChestClaimId(ck)
        }
        profile.claimedCodexRewards.distinct().forEach { rk ->
            backfillLedger += codexRewardClaimId(rk)
        }
        profile.claimedActMilestones.distinct().forEach { am ->
            backfillLedger += "campaign_act:legacy:$am"
        }

        val nextStats = profile.expeditionStats.toMutableMap()
        if (profile.expeditionStats.containsKey("prestige_claimed")) {
            nextStats["prestige_claimed"] = safePrestigeClaimed
        }

        val mergedLedger = appendToLedger(profile.claimedRewardLedger, backfillLedger)
        val permanentSpecOpsAssignments = if (profile.specOpsMissionWeaponAssignments.isEmpty()) {
            SpecialOpsWeaponCatalog.defaultPermanentAssignments()
        } else {
            SpecialOpsWeaponCatalog.ensureCompleteAssignments(profile.specOpsMissionWeaponAssignments)
        }

        return profile.copy(
            expeditionPassXp = safeExpXp,
            claimedExpeditionPassLevels = validExpClaimKeys,
            expeditionStats = nextStats,
            claimedRewardLedger = mergedLedger,
            specOpsMissionWeaponAssignments = permanentSpecOpsAssignments,
            rewardIntegrityRepairedVersion = CURRENT_INTEGRITY_VERSION,
        )
    }
}
