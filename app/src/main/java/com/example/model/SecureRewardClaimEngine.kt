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

    const val CURRENT_INTEGRITY_VERSION: Long = 3L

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
    fun battleRewardClaimId(battleInstanceId: String): String = "pve_battle:${battleInstanceId.trim()}"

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

    fun isBattleRewardRecorded(profile: PlayerProfile, battleInstanceId: String?): Boolean {
        val clean = battleInstanceId?.trim().orEmpty()
        if (clean.isEmpty()) return false
        return battleRewardClaimId(clean) in profile.claimedRewardLedger
    }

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
     * 1. Clamps negative XP / balances to 0, and detects the zero-play 500-level
     *    Expedition Pass exploit (where a profile claimed all 500 pass levels or
     *    accumulated impossible Expedition Pass XP without ever playing an expedition).
     * 2. Removes impossible claim flags in `claimedExpeditionPassLevels` AND strips
     *    corresponding un-earned `exp_pass:lvl:*` / `exp_pass:prestige:*` entries
     *    from `claimedRewardLedger` so future legitimate level-ups can be collected.
     * 3. Sanitizes `activeExpeditions` to drop unknown/orphaned expedition keys,
     *    unparseable payloads, duplicate Ranger/Zord locks, or future-skewed timestamps
     *    that would otherwise block deploying Rangers or collecting rewards.
     * 4. Deduplicates claim lists and backfills deterministic ledger IDs for all
     *    legitimately claimed rewards so they can never be re-claimed.
     */
    fun repairProfileIntegrity(
        profile: PlayerProfile,
        nowMs: Long = System.currentTimeMillis(),
    ): PlayerProfile {
        val countCompletions = profile.completedExpeditionCounts.values
            .filter { it > 0L }
            .sum()
        val statCompletions = (profile.expeditionStats[ExpeditionCatalog.STAT_TOTAL_COMPLETED] ?: 0L)
            .coerceAtLeast(0L)
        val totalCompletedExpeditions = maxOf(countCompletions, statCompletions)

        val rawExpXp = profile.expeditionPassXp.coerceAtLeast(0L)
        val rawClaimedLevels = profile.claimedExpeditionPassLevels
            .mapNotNull { it.removePrefix("EP_").toIntOrNull() }
        val ledgerClaimedLevels = profile.claimedRewardLedger
            .mapNotNull { id ->
                if (id.startsWith("exp_pass:lvl:")) id.removePrefix("exp_pass:lvl:").toIntOrNull() else null
            }
        val highestClaimedLevel = (rawClaimedLevels + ledgerClaimedLevels).maxOrNull() ?: 0

        // Detect if the profile was hit by the zero-play full-pass exploit (e.g. never completed
        // an expedition, yet has pass levels claimed and/or pass XP inflated to Lv. 500).
        val zeroPlayExploitDetected = totalCompletedExpeditions == 0L && (
            rawClaimedLevels.size >= 50 ||
                ledgerClaimedLevels.size >= 50 ||
                highestClaimedLevel >= ExpeditionPassCatalog.MAX_LEVEL ||
                rawExpXp >= ExpeditionPassCatalog.cumulativeXpForLevel(ExpeditionPassCatalog.MAX_LEVEL)
            )

        val safeExpXp = if (zeroPlayExploitDetected) {
            0L
        } else if (
            totalCompletedExpeditions > 0L &&
            rawExpXp > totalCompletedExpeditions * MAX_SINGLE_EXPEDITION_PASS_XP &&
            (highestClaimedLevel >= ExpeditionPassCatalog.MAX_LEVEL || rawClaimedLevels.size > totalCompletedExpeditions * 15)
        ) {
            // Clamps impossible exploit-inflated XP back to the legitimate ceiling for completed runs
            (totalCompletedExpeditions * MAX_SINGLE_EXPEDITION_PASS_XP).coerceAtLeast(0L)
        } else {
            rawExpXp
        }

        val snap = ExpeditionPassCatalog.computeSnapshot(
            profile.copy(
                expeditionPassXp = safeExpXp,
                claimedExpeditionPassLevels = emptyList(),
                claimedRewardLedger = emptyList(),
            ),
        )

        val validExpClaimKeys = profile.claimedExpeditionPassLevels
            .distinct()
            .filter { key ->
                val lvl = key.removePrefix("EP_").toIntOrNull()
                lvl != null && lvl in 1..snap.currentLevel
            }
        val validExpClaimLevelSet = validExpClaimKeys
            .mapNotNull { it.removePrefix("EP_").toIntOrNull() }
            .toSet()

        val safePrestigeClaimed = if (snap.isPrestigeUnlocked) {
            (profile.expeditionStats["prestige_claimed"] ?: 0L)
                .coerceIn(0L, snap.prestigeCompletedCycles.toLong())
        } else {
            0L
        }

        // Strip any un-earned exp_pass:lvl:* or exp_pass:prestige:* from claimedRewardLedger
        // so that when the player legitimately levels up their pass, they are NEVER blocked
        // from collecting rewards by leftover ledger entries from the previous bug.
        val cleanedExistingLedger = profile.claimedRewardLedger.filter { entry ->
            when {
                entry.startsWith("exp_pass:lvl:") -> {
                    val lvl = entry.removePrefix("exp_pass:lvl:").toIntOrNull()
                    lvl != null && lvl in 1..snap.currentLevel && lvl in validExpClaimLevelSet
                }
                entry.startsWith("exp_pass:prestige:") -> {
                    val cycle = entry.removePrefix("exp_pass:prestige:").toIntOrNull()
                    cycle != null && snap.isPrestigeUnlocked && cycle in 1..safePrestigeClaimed.toInt()
                }
                else -> true
            }
        }

        val backfillLedger = mutableListOf<String>()
        validExpClaimLevelSet.forEach { lvl ->
            backfillLedger += expeditionPassLevelClaimId(lvl)
        }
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

        val mergedLedger = appendToLedger(cleanedExistingLedger, backfillLedger)
        val sanitizedActive = sanitizeActiveExpeditions(
            rawActive = profile.activeExpeditions,
            isPrestigeUnlocked = snap.isPrestigeUnlocked,
            zeroPlayExploitDetected = zeroPlayExploitDetected,
            nowMs = nowMs,
        )
        val permanentSpecOpsAssignments = if (profile.specOpsMissionWeaponAssignments.isEmpty()) {
            SpecialOpsWeaponCatalog.defaultPermanentAssignments()
        } else {
            SpecialOpsWeaponCatalog.ensureCompleteAssignments(profile.specOpsMissionWeaponAssignments)
        }

        return profile.copy(
            powerCoins = profile.powerCoins.coerceAtLeast(0L),
            morphinCrystals = profile.morphinCrystals.coerceAtLeast(0L),
            supplyKeys = profile.supplyKeys.coerceAtLeast(0L),
            upgradeCores = profile.upgradeCores.coerceAtLeast(0L),
            zordAlloys = profile.zordAlloys.coerceAtLeast(0L),
            gridCreds = profile.gridCreds.coerceAtLeast(0L),
            expeditionGems = profile.expeditionGems.coerceAtLeast(0L),
            specOpsCrystals = profile.specOpsCrystals.coerceAtLeast(0L),
            gridDungeonCredits = profile.gridDungeonCredits.coerceAtLeast(0L),
            passXp = profile.passXp.coerceAtLeast(0L),
            multiZordIds = profile.multiZordIds.filter { it.isNotBlank() }.distinct().take(3),
            activeExpeditions = sanitizedActive,
            expeditionPassXp = safeExpXp,
            claimedExpeditionPassLevels = validExpClaimKeys,
            expeditionStats = nextStats,
            claimedRewardLedger = mergedLedger,
            specOpsMissionWeaponAssignments = permanentSpecOpsAssignments,
            rewardIntegrityRepairedVersion = CURRENT_INTEGRITY_VERSION,
        )
    }

    /**
     * Cleans `activeExpeditions` so corrupted, orphaned, legacy 5-part, duplicate-ranger,
     * or exploit-locked hidden-prestige deployments can never permanently trap a player's Rangers
     * as busy or prevent deploying/claiming expeditions.
     */
    fun sanitizeActiveExpeditions(
        rawActive: Map<String, String>,
        isPrestigeUnlocked: Boolean,
        zeroPlayExploitDetected: Boolean = false,
        nowMs: Long = System.currentTimeMillis(),
    ): Map<String, String> {
        if (rawActive.isEmpty()) return emptyMap()
        val seenRangers = mutableSetOf<String>()
        val seenZords = mutableSetOf<String>()
        val result = LinkedHashMap<String, String>()

        for ((expKey, rawPayload) in rawActive) {
            val def = ExpeditionCatalog.getExpedition(expKey) ?: continue
            val decoded = ExpeditionEngine.decodeDeployment(rawPayload, fallbackExpeditionId = def.id) ?: continue
            if (decoded.rangerId.isBlank() || GameCatalog.getRanger(decoded.rangerId) == null) continue
            val isFutureSkewed = decoded.startedAtMs <= 0L || decoded.startedAtMs > nowMs + 60_000L
            if (def.isHiddenPrestige && !isPrestigeUnlocked && (zeroPlayExploitDetected || isFutureSkewed)) {
                // Free the Ranger from an un-earned hidden prestige slot caused by the zero-play exploit
                continue
            }
            if (!seenRangers.add(decoded.rangerId)) continue

            val cleanZordId = decoded.zordId.trim().takeIf { zId ->
                zId.isNotBlank() && GameCatalog.getZord(zId) != null && seenZords.add(zId)
            }.orEmpty()

            val safeStartedAt = if (isFutureSkewed) {
                // Recover from zero or future-skewed clock timestamps so timers never freeze forever
                (nowMs - decoded.durationMs.coerceAtLeast(1_000L)).coerceAtLeast(1_000L)
            } else {
                decoded.startedAtMs
            }

            val normalized = ExpeditionEngine.normalizeDeployment(
                decoded.copy(
                    expeditionId = def.id,
                    zordId = cleanZordId,
                    startedAtMs = safeStartedAt,
                ),
                fallbackExpeditionId = def.id,
            )
            // Preserve the exact original string if already canonical, otherwise store normalized JSON
            result[def.id] = if (
                normalized.expeditionId == decoded.expeditionId &&
                normalized.zordId == decoded.zordId &&
                normalized.startedAtMs == decoded.startedAtMs &&
                normalized.difficultyKey == decoded.difficultyKey &&
                normalized.durationMs == decoded.durationMs &&
                rawPayload.trim().startsWith("{")
            ) {
                rawPayload
            } else {
                ExpeditionEngine.encodeDeployment(normalized)
            }
        }
        return result
    }
}
