package com.example.data

import com.example.model.AuricConquerorRules
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.CampaignCatalog
import com.example.model.DailyMissionCatalog
import com.example.model.DailyMissionCategory
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.EndlessArenaFinalRewards
import com.example.model.EndlessArenaKind
import com.example.model.GameCatalog
import com.example.model.GemColor
import com.example.model.GemTier
import com.example.model.GridDungeonProgressionEngine
import com.example.model.GridDungeonRewardBundle
import com.example.model.MaterialFarmingCatalog
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PerformanceRatingConfig
import com.example.model.PlayerProfile
import com.example.model.PyramidasAcquisitionPolicy
import com.example.model.PyramidasDropSource
import com.example.model.SeasonPassTrackId
import com.example.model.SecureRewardClaimEngine
import com.example.model.SpecialCampaignCatalog
import com.example.model.SpecialOpsArenaMode
import com.example.model.SpecialOpsCatalog
import com.example.model.SpecialOpsDifficulty
import com.example.model.SpecialOpsWeaponCatalog
import com.example.model.StoryDifficulty
import com.example.model.StoryDifficultyEngine
import com.example.model.TerraVentureCatalog
import com.example.model.TowerFloorRewards
import com.example.model.ZordMaterialId
import kotlin.math.max
import kotlin.math.min

/**
 * Pure, live-profile-based, idempotent transactional mutation engine for all PvE battle rewards.
 *
 * Guarantees:
 * - Always reads authoritative live [PlayerProfile] (never stale caller-supplied snapshots).
 * - Checks & appends deterministic [SecureRewardClaimEngine.battleRewardClaimId] in `claimedRewardLedger`.
 * - Preserves all unrelated newer progression on live profiles.
 * - Produces identical reward math and Firestore field update maps for both real Firestore
 *   transactions and deterministic JVM/Robolectric transaction harness tests.
 */
object PvEBattleRewardTransactionEngine {

    class BattleRewardRejectedException(message: String) : IllegalStateException(message)

    sealed interface SubcollectionDocMutation {
        val docId: String

        data class IncrementShards(
            override val docId: String,
            val delta: Long,
        ) : SubcollectionDocMutation

        data class CreateShardDoc(
            override val docId: String,
            val fields: Map<String, Any>,
        ) : SubcollectionDocMutation

        data class UpdateFields(
            override val docId: String,
            val fields: Map<String, Any>,
        ) : SubcollectionDocMutation

        data class CreateFullDoc(
            override val docId: String,
            val fields: Map<String, Any>,
        ) : SubcollectionDocMutation
    }

    sealed interface TransactionalRewardPlan<out T> {
        data class Apply<T>(
            val nextProfile: PlayerProfile,
            val userUpdateFields: Map<String, Any>,
            val rangerMutations: List<SubcollectionDocMutation> = emptyList(),
            val zordMutations: List<SubcollectionDocMutation> = emptyList(),
            val result: T,
            val bannerMessage: String? = null,
            val towerRewards: TowerFloorRewards? = null,
        ) : TransactionalRewardPlan<T>

        data class AlreadyRecorded<T>(
            val battleInstanceId: String,
            val result: T,
            val message: String,
        ) : TransactionalRewardPlan<T>

        data class Rejected(
            val reason: String,
        ) : TransactionalRewardPlan<Nothing>
    }

    data class MissionRewardRequest(
        val coinsDelta: Int,
        val crystalsDelta: Int,
        val keysDelta: Int,
        val passXpDelta: Int,
        val alloysDelta: Int,
        val coresDelta: Int,
        val playerXpDelta: Int,
        val shardTargetId: String?,
        val shardAmount: Int,
        val isZordShard: Boolean,
        val isMissionVictory: Boolean,
        val isBattleVictory: Boolean,
        val missionId: String?,
        val starsEarned: Int,
        val gemColor: GemColor?,
        val gemTier: GemTier?,
        val gemAmount: Int,
        val bonusLowerTierGemAmount: Int,
        val storyDifficulty: StoryDifficulty,
        val gridCredsDelta: Int,
        val materialXDelta: Int,
        val materialYDelta: Int,
        val materialZDelta: Int,
        val performanceScore: Int,
        val protectedAllyHpPct: Float?,
        val usedModeChange: Boolean,
        val secondaryShardTargetId: String?,
        val secondaryShardAmount: Int,
        val secondaryIsZordShard: Boolean,
        val battleInstanceId: String? = null,
    )

    /**
     * Collects every ranger/zord subcollection doc ID that might be touched by a mission reward,
     * so Firestore transactions can read all required docs BEFORE executing any writes.
     */
    fun candidateSubcollectionDocIds(request: MissionRewardRequest): Pair<Set<String>, Set<String>> {
        val rangerIds = linkedSetOf<String>()
        val zordIds = linkedSetOf<String>()
        if (!request.shardTargetId.isNullOrBlank()) {
            if (request.isZordShard) zordIds += request.shardTargetId else rangerIds += request.shardTargetId
        }
        if (!request.secondaryShardTargetId.isNullOrBlank()) {
            if (request.secondaryIsZordShard) zordIds += request.secondaryShardTargetId else rangerIds += request.secondaryShardTargetId
        }
        if (request.isBattleVictory && !request.missionId.isNullOrBlank()) {
            SpecialCampaignCatalog.findEventByFinalMissionId(request.missionId)?.let { ev ->
                rangerIds += ev.featuredRangerId
                AuricConquerorRules.giantFormForRanger(ev.featuredRangerId)?.let { zordIds += it }
            }
            SpecialCampaignCatalog.findZordEventByFinalMissionId(request.missionId)?.let { zev ->
                zordIds += zev.featuredZordId
            }
            val actMission = EarthPrimeCampaignCatalog.missionById(request.missionId)
            if (actMission != null && actMission.isActFinale) {
                EarthPrimeCampaignCatalog.actById(actMission.actId)?.completionPackage?.let { pkg ->
                    if (pkg.permanentRangerId.isNotBlank()) rangerIds += pkg.permanentRangerId
                    if (!pkg.permanentZordId.isNullOrBlank()) zordIds += pkg.permanentZordId
                }
            }
        }
        return rangerIds to zordIds
    }

    fun deterministicMasterDropRoll(battleInstanceId: String?): Int {
        val key = battleInstanceId?.trim().orEmpty()
        if (key.isEmpty()) return kotlin.random.Random.nextInt(100)
        return ((key.hashCode() and Int.MAX_VALUE) % 100)
    }

    fun computeMissionBattleReward(
        uid: String,
        liveProfile: PlayerProfile,
        existingRangers: Map<String, OwnedRanger?>,
        existingZords: Map<String, OwnedZord?>,
        req: MissionRewardRequest,
        todayKey: String = DailyMissionCatalog.currentUtcDateKey(),
        weekKey: String = TerraVentureCatalog.currentWeeklyKey(),
    ): TransactionalRewardPlan<String?> {
        val cleanBattleId = req.battleInstanceId?.trim().orEmpty()
        val battleClaimId = cleanBattleId.takeIf { it.isNotEmpty() }?.let {
            SecureRewardClaimEngine.battleRewardClaimId(it)
        }
        if (battleClaimId != null && battleClaimId in liveProfile.claimedRewardLedger) {
            return TransactionalRewardPlan.AlreadyRecorded(
                battleInstanceId = cleanBattleId,
                result = null,
                message = "Battle rewards already recorded.",
            )
        }

        val missionId = req.missionId
        val postEventFarm = if (!missionId.isNullOrBlank()) MaterialFarmingCatalog.findPostEventFarm(missionId) else null
        val postEventUnlocked = postEventFarm == null || MaterialFarmingCatalog.isPostEventFarmUnlocked(postEventFarm, liveProfile.missionStars)
        val zordShardFarmEvent = if (!missionId.isNullOrBlank()) SpecialCampaignCatalog.findZordEventByShardFarmMissionId(missionId) else null
        val zordShardFarmUnlocked = zordShardFarmEvent == null || SpecialCampaignCatalog.isZordEventFinalBossCleared(zordShardFarmEvent, liveProfile.missionStars)
        if (zordShardFarmEvent != null && !zordShardFarmUnlocked) {
            return TransactionalRewardPlan.Rejected(
                "Clear ${zordShardFarmEvent.title} Final Stage to unlock repeatable ${zordShardFarmEvent.featuredZordName} shard farming!",
            )
        }
        val isDailyFarm = !missionId.isNullOrBlank() && MaterialFarmingCatalog.isDailyLimitedFarmingMission(missionId)
        val dailyFarmAllowed = (!isDailyFarm || MaterialFarmingCatalog.canRunToday(liveProfile, missionId!!, todayKey)) &&
            postEventUnlocked && zordShardFarmUnlocked

        val effCoins = if (dailyFarmAllowed) req.coinsDelta else 0
        val effCrystals = if (dailyFarmAllowed) req.crystalsDelta else 0
        val effKeys = if (dailyFarmAllowed) req.keysDelta else 0
        val effPassXp = if (dailyFarmAllowed) req.passXpDelta else 0
        val effAlloys = if (dailyFarmAllowed) req.alloysDelta else 0
        val effCores = if (dailyFarmAllowed) req.coresDelta else 0
        val effPlayerXp = if (dailyFarmAllowed) req.playerXpDelta else 0
        val effShards = if (dailyFarmAllowed) req.shardAmount else 0
        val effSecondaryShards = if (dailyFarmAllowed) req.secondaryShardAmount else 0
        val effGridCreds = if (dailyFarmAllowed) req.gridCredsDelta else 0
        val effMatX = if (dailyFarmAllowed) req.materialXDelta else 0
        val effMatY = if (dailyFarmAllowed) req.materialYDelta else 0
        val effMatZ = if (dailyFarmAllowed) req.materialZDelta else 0

        val newXp = liveProfile.xp + effPlayerXp
        val levelGain = newXp / 200L
        val updatedLevel = min(200L, liveProfile.level + levelGain)
        val remainingXp = newXp % 200L

        var bonusCoins = 0
        var bonusCrystals = 0
        var bonusCores = 0
        var bonusKeys = 0
        var bonusShards = 0
        var masteryMessage: String? = null
        var updatedMissionStars: Map<String, Long>? = null
        var updatedDifficultyClears: List<String>? = null
        var updatedActivityBestStars: Map<String, Long>? = null
        var updatedActivityBestScores: Map<String, Long>? = null
        var updatedClaimedStarMilestones: List<String>? = null
        var updatedCompletedActs: List<String>? = null
        var updatedClaimedActRewards: List<String>? = null
        var updatedCompletedActChallenges: List<String>? = null
        var actUnlockRangerId: String? = null
        var actUnlockZordId: String? = null

        if (req.isBattleVictory && !missionId.isNullOrBlank() && req.starsEarned > 0 && !isDailyFarm) {
            val isEarthPrimeMission = EarthPrimeCampaignCatalog.isActMissionId(missionId)
            val maxMissionStars = CampaignCatalog.maxStarsForMission(missionId)
            val clampedStars = req.starsEarned.coerceIn(1, maxMissionStars).toLong()
            val prevStars = liveProfile.missionStars[missionId] ?: 0L
            val bestStars = max(prevStars, clampedStars)
            val nextMap = liveProfile.missionStars.toMutableMap()
            nextMap[missionId] = bestStars
            updatedMissionStars = nextMap

            val fiveStarValue = req.starsEarned.coerceIn(1, PerformanceRatingConfig.MAX_STARS).toLong()
            val recordKey = PerformanceRatingConfig.storyRecordKey(missionId, req.storyDifficulty)
            val prevBestFiveStars = liveProfile.activityBestStars[recordKey] ?: 0L
            val nextBestFiveStars = max(prevBestFiveStars, fiveStarValue)
            updatedActivityBestStars = liveProfile.activityBestStars + (recordKey to nextBestFiveStars)

            if (req.performanceScore > 0) {
                val prevBestScore = liveProfile.activityBestScores[recordKey] ?: 0L
                val nextBestScore = max(prevBestScore, req.performanceScore.coerceIn(0, PerformanceRatingConfig.MAX_SCORE).toLong())
                updatedActivityBestScores = liveProfile.activityBestScores + (recordKey to nextBestScore)
            }

            if (isEarthPrimeMission) {
                val nextMilestones = liveProfile.claimedStarMilestones.toMutableList()
                PerformanceRatingConfig.missionStarMilestones.forEach { ms ->
                    val msKey = PerformanceRatingConfig.starMilestoneClaimKey(missionId, req.storyDifficulty, ms.milestoneStars)
                    if (nextBestFiveStars >= ms.milestoneStars.toLong() && msKey !in nextMilestones) {
                        nextMilestones += msKey
                        bonusCoins += ms.powerCoins
                        bonusCrystals += ms.morphinCrystals
                        bonusCores += ms.upgradeCores
                    }
                }
                updatedClaimedStarMilestones = nextMilestones.distinct()
                if (missionId == EarthPrimeCampaignCatalog.ACT_1_M6 && (req.protectedAllyHpPct ?: 0f) >= 0.75f) {
                    updatedCompletedActChallenges = (liveProfile.completedActChallenges + EarthPrimeCampaignCatalog.CHALLENGE_ACT1_PROTECT_PERFECT).distinct()
                }
                val actForChallenges = EarthPrimeCampaignCatalog.missionById(missionId)?.let {
                    EarthPrimeCampaignCatalog.actById(it.actId)
                }
                if (actForChallenges != null) {
                    val simulatedProfile = liveProfile.copy(
                        missionStars = updatedMissionStars ?: liveProfile.missionStars,
                        activityBestStars = updatedActivityBestStars ?: liveProfile.activityBestStars,
                        completedActChallenges = updatedCompletedActChallenges ?: liveProfile.completedActChallenges,
                    )
                    val newlyDone = actForChallenges.challenges
                        .filter { it.isCompleted(simulatedProfile) }
                        .map { it.id }
                    if (newlyDone.isNotEmpty()) {
                        val base = updatedCompletedActChallenges ?: liveProfile.completedActChallenges
                        updatedCompletedActChallenges = (base + newlyDone).distinct()
                    }
                }
            } else if (bestStars >= 3L && prevStars < 3L) {
                val campaignMission = CampaignCatalog.findMissionById(missionId)
                if (campaignMission != null) {
                    bonusCoins += campaignMission.firstThreeStarCoins
                    bonusCrystals += campaignMission.firstThreeStarCrystals
                    bonusShards += campaignMission.firstThreeStarShards
                    masteryMessage = "3★ Mastery Bonus! +$bonusCoins Coins, +$bonusCrystals Crystals & +$bonusShards Shards!"
                }
            }

            val clearKey = StoryDifficultyEngine.clearKey(missionId, req.storyDifficulty)
            if (clearKey !in liveProfile.missionDifficultyClears) {
                updatedDifficultyClears = (liveProfile.missionDifficultyClears + clearKey).distinct()
                if (req.storyDifficulty != StoryDifficulty.NORMAL) {
                    val campMission = CampaignCatalog.findMissionById(missionId)?.toMissionDef()
                        ?: GameCatalog.missions.firstOrNull { it.id == missionId }
                        ?: EarthPrimeCampaignCatalog.missionById(missionId)?.toMissionDef()
                    if (campMission != null) {
                        val preview = StoryDifficultyEngine.previewRewards(
                            baseMission = campMission,
                            difficulty = req.storyDifficulty,
                            alreadyClearedDifficulty = false,
                        )
                        bonusCoins += preview.firstClearBonusCoins
                        bonusCrystals += preview.firstClearBonusCrystals
                        bonusCores += preview.firstClearBonusCores
                        val diffMsg = "${req.storyDifficulty.label} First Clear! +${preview.firstClearBonusCoins} Coins, +${preview.firstClearBonusCrystals} Crystals & +${preview.firstClearBonusCores} Cores!"
                        masteryMessage = if (masteryMessage.isNullOrBlank()) diffMsg else "$masteryMessage • $diffMsg"
                    }
                }
            }

            val actMission = EarthPrimeCampaignCatalog.missionById(missionId)
            if (actMission != null && actMission.isActFinale) {
                val actDef = EarthPrimeCampaignCatalog.actById(actMission.actId)
                if (actDef != null) {
                    val alreadyCompletedAct = actDef.id in liveProfile.completedCampaignActs
                    updatedCompletedActs = (liveProfile.completedCampaignActs + actDef.id).distinct()
                    if (!alreadyCompletedAct && actDef.id !in liveProfile.claimedActCompletionRewards) {
                        updatedClaimedActRewards = (liveProfile.claimedActCompletionRewards + actDef.id).distinct()
                        val pkg = actDef.completionPackage
                        bonusCoins += pkg.powerCoins
                        bonusCrystals += pkg.morphinCrystals
                        bonusKeys += pkg.supplyKeys
                        bonusCores += pkg.upgradeCores
                        actUnlockRangerId = pkg.permanentRangerId.takeIf { it.isNotBlank() }
                        actUnlockZordId = pkg.permanentZordId?.takeIf { it.isNotBlank() }
                        val unlockLabel = when {
                            !pkg.permanentZordId.isNullOrBlank() -> GameCatalog.getZord(pkg.permanentZordId)?.name ?: "Featured Megazord"
                            pkg.permanentRangerId.isNotBlank() -> GameCatalog.getRanger(pkg.permanentRangerId)?.name ?: "Featured Ranger"
                            else -> "Act Reward"
                        }
                        val actBanner = "${actDef.actNumeral} COMPLETE! Permanent $unlockLabel & Unrestricted Replay unlocked!"
                        masteryMessage = if (masteryMessage.isNullOrBlank()) actBanner else "$actBanner • $masteryMessage"
                    }
                }
            }
        }

        val totalShards = effShards + bonusShards
        val nextPowerCoins = max(0L, liveProfile.powerCoins + effCoins + bonusCoins)
        val nextMorphinCrystals = max(0L, liveProfile.morphinCrystals + effCrystals + bonusCrystals)
        val nextSupplyKeys = max(0L, liveProfile.supplyKeys + effKeys + bonusKeys)
        val nextZordAlloys = max(0L, liveProfile.zordAlloys + effAlloys)
        val nextUpgradeCores = max(0L, liveProfile.upgradeCores + effCores + bonusCores)
        val nextGridCreds = max(0L, liveProfile.gridCreds + effGridCreds)
        val nextCompletedMissions = if (req.isMissionVictory) liveProfile.completedMissions + 1L else liveProfile.completedMissions
        val nextTotalBattlesWon = if (req.isBattleVictory) {
            max(liveProfile.totalBattlesWon, liveProfile.completedMissions) + 1L
        } else {
            max(liveProfile.totalBattlesWon, liveProfile.completedMissions)
        }

        val nextLedger = if (battleClaimId != null) {
            SecureRewardClaimEngine.appendToLedger(liveProfile.claimedRewardLedger, listOf(battleClaimId))
        } else {
            liveProfile.claimedRewardLedger
        }

        val userUpdates = mutableMapOf<String, Any>(
            "level" to updatedLevel,
            "xp" to remainingXp,
            "powerCoins" to nextPowerCoins,
            "morphinCrystals" to nextMorphinCrystals,
            "supplyKeys" to nextSupplyKeys,
            "zordAlloys" to nextZordAlloys,
            "upgradeCores" to nextUpgradeCores,
            "gridCreds" to nextGridCreds,
            "completedMissions" to nextCompletedMissions,
            "totalBattlesWon" to nextTotalBattlesWon,
        )
        if (battleClaimId != null) {
            userUpdates["claimedRewardLedger"] = nextLedger
        }

        var nextZordMaterials = liveProfile.zordMaterials
        if (effMatX > 0 || effMatY > 0 || effMatZ > 0) {
            val m = liveProfile.zordMaterials.toMutableMap()
            if (effMatX > 0) m[ZordMaterialId.X.key] = (m[ZordMaterialId.X.key] ?: 0L) + effMatX
            if (effMatY > 0) m[ZordMaterialId.Y.key] = (m[ZordMaterialId.Y.key] ?: 0L) + effMatY
            if (effMatZ > 0) m[ZordMaterialId.Z.key] = (m[ZordMaterialId.Z.key] ?: 0L) + effMatZ
            nextZordMaterials = m
            userUpdates["zordMaterials"] = m
        }

        val passXpUpdates = buildActivePassXpUpdates(liveProfile, effPassXp)
        userUpdates.putAll(passXpUpdates)
        @Suppress("UNCHECKED_CAST")
        val nextPassXpByTrack = (passXpUpdates["passXpByTrack"] as? Map<String, Long>) ?: liveProfile.passXpByTrack
        val nextPassXp = (passXpUpdates["passXp"] as? Long) ?: liveProfile.passXp

        val masterXpAward = if (dailyFarmAllowed) {
            TerraVentureCatalog.battleMasterXpReward(
                isVictory = req.isBattleVictory,
                starsEarned = req.starsEarned,
                difficulty = req.storyDifficulty,
            )
        } else {
            0L
        }
        var nextMasterLevels = liveProfile.masterLevels
        var nextMasterXp = liveProfile.masterXp
        var nextCompletedMasterIds = liveProfile.completedMasterIds
        TerraVentureCatalog.applyMasterXp(liveProfile, masterXpAward)?.let { mOut ->
            nextMasterLevels = mOut.newLevelsMap
            nextMasterXp = mOut.newXpMap
            nextCompletedMasterIds = mOut.newCompletedIds
            userUpdates["masterLevels"] = mOut.newLevelsMap
            userUpdates["masterXp"] = mOut.newXpMap
            userUpdates["completedMasterIds"] = mOut.newCompletedIds
        }

        updatedMissionStars?.let { userUpdates["missionStars"] = it }
        updatedDifficultyClears?.let { userUpdates["missionDifficultyClears"] = it }
        updatedActivityBestStars?.let { userUpdates["activityBestStars"] = it }
        updatedActivityBestScores?.let { userUpdates["activityBestScores"] = it }
        updatedClaimedStarMilestones?.let { userUpdates["claimedStarMilestones"] = it }
        updatedCompletedActs?.let { userUpdates["completedCampaignActs"] = it }
        updatedClaimedActRewards?.let { userUpdates["claimedActCompletionRewards"] = it }
        updatedCompletedActChallenges?.let { userUpdates["completedActChallenges"] = it }

        var nextDailyResetKey = liveProfile.dailyResetKey
        var nextDailyProgress = liveProfile.dailyProgress
        var nextClaimedDailyMissionIds = liveProfile.claimedDailyMissionIds
        var nextDailyCrystalTrialRuns = liveProfile.dailyCrystalTrialRuns

        if (req.isBattleVictory && isDailyFarm && !missionId.isNullOrBlank()) {
            val baseRuns = if (liveProfile.dailyResetKey == todayKey) {
                liveProfile.dailyCrystalTrialRuns.toMutableMap()
            } else {
                mutableMapOf()
            }
            if (!postEventUnlocked) {
                masteryMessage = "Complete the Event Campaign first to unlock this permanent farming mission."
            } else if (dailyFarmAllowed) {
                baseRuns[missionId] = (baseRuns[missionId] ?: 0L) + 1L
                nextDailyResetKey = todayKey
                nextDailyCrystalTrialRuns = baseRuns
                userUpdates["dailyResetKey"] = todayKey
                userUpdates["dailyCrystalTrialRuns"] = baseRuns
                if (liveProfile.dailyResetKey != todayKey) {
                    nextDailyProgress = emptyMap()
                    nextClaimedDailyMissionIds = emptyList()
                    userUpdates["dailyProgress"] = emptyMap<String, Long>()
                    userUpdates["claimedDailyMissionIds"] = emptyList<String>()
                }
            } else {
                val maxRuns = MaterialFarmingCatalog.maxDailyRunsFor(missionId)
                masteryMessage = "Daily farming limit ($maxRuns/day) reached — try again after UTC reset."
            }
        }

        var nextColorGems = liveProfile.colorGems
        if (req.gemColor != null && req.gemTier != null && req.gemAmount > 0 && dailyFarmAllowed) {
            val gems = liveProfile.colorGems.toMutableMap()
            val primaryKey = req.gemColor.crystalKey(req.gemTier)
            gems[primaryKey] = (gems[primaryKey] ?: 0L) + req.gemAmount.toLong()
            val lowerTier = when (req.gemTier) {
                GemTier.SMALL -> null
                GemTier.MEDIUM -> GemTier.SMALL
                GemTier.LARGE -> GemTier.MEDIUM
                GemTier.SUPER_CHARGED -> GemTier.LARGE
            }
            var gemSummary = "+${req.gemAmount} ${req.gemColor.label} ${req.gemTier.shortLabel} Crystals"
            if (lowerTier != null && req.bonusLowerTierGemAmount > 0) {
                val lowerKey = req.gemColor.crystalKey(lowerTier)
                gems[lowerKey] = (gems[lowerKey] ?: 0L) + req.bonusLowerTierGemAmount.toLong()
                gemSummary += " & +${req.bonusLowerTierGemAmount} ${lowerTier.shortLabel}"
            }
            nextColorGems = gems
            userUpdates["colorGems"] = gems
            masteryMessage = if (masteryMessage.isNullOrBlank()) gemSummary else "$gemSummary • $masteryMessage"
        }

        var nextCombatStats = liveProfile.combatStats
        if (req.isBattleVictory) {
            val increments = mutableMapOf(DailyMissionCategory.CAMPAIGN_WIN to 1L)
            if (req.starsEarned >= 3) {
                increments[DailyMissionCategory.THREE_STAR_WIN] = 1L
            }
            val isBossMission = !missionId.isNullOrBlank() &&
                (CampaignCatalog.findMissionById(missionId)?.hasBoss == true ||
                    GameCatalog.missions.find { it.id == missionId }?.giantBoss != null)
            if (isBossMission) {
                increments[DailyMissionCategory.BOSS_CLEAR] = 1L
            }
            val dailyUpdates = buildDailyProgressUpdate(liveProfile, increments, todayKey).toMutableMap()
            if (userUpdates.containsKey("dailyCrystalTrialRuns")) {
                dailyUpdates.remove("dailyCrystalTrialRuns")
            }
            userUpdates.putAll(dailyUpdates)
            nextDailyResetKey = todayKey
            @Suppress("UNCHECKED_CAST")
            nextDailyProgress = (dailyUpdates["dailyProgress"] as? Map<String, Long>) ?: nextDailyProgress
            if (liveProfile.dailyResetKey != todayKey) {
                nextClaimedDailyMissionIds = emptyList()
                if (!userUpdates.containsKey("dailyCrystalTrialRuns")) {
                    nextDailyCrystalTrialRuns = emptyMap()
                }
            }

            val stats = liveProfile.combatStats.toMutableMap()
            val wkBattlesKey = TerraVentureCatalog.weeklyStatKey("battles_won", weekKey)
            stats[wkBattlesKey] = (stats[wkBattlesKey] ?: 0L) + 1L
            if (req.starsEarned >= 3) {
                stats["flawless_wins"] = (stats["flawless_wins"] ?: 0L) + 1L
                val wkFlawlessKey = TerraVentureCatalog.weeklyStatKey("flawless_wins", weekKey)
                stats[wkFlawlessKey] = (stats[wkFlawlessKey] ?: 0L) + 1L
            }
            if (isDailyFarm && dailyFarmAllowed && postEventUnlocked) {
                stats["crystal_trials_completed"] = (stats["crystal_trials_completed"] ?: 0L) + 1L
                val wkTrialKey = TerraVentureCatalog.weeklyStatKey("crystal_trials", weekKey)
                stats[wkTrialKey] = (stats[wkTrialKey] ?: 0L) + 1L
            }
            nextCombatStats = stats
            userUpdates["combatStats"] = stats
        }

        val unlockedEvent = if (req.isBattleVictory && !missionId.isNullOrBlank()) {
            SpecialCampaignCatalog.findEventByFinalMissionId(missionId)
        } else null
        val unlockedZordEvent = if (req.isBattleVictory && !missionId.isNullOrBlank()) {
            SpecialCampaignCatalog.findZordEventByFinalMissionId(missionId)
        } else null

        val rangerMutations = mutableListOf<SubcollectionDocMutation>()
        val zordMutations = mutableListOf<SubcollectionDocMutation>()

        if (!req.shardTargetId.isNullOrBlank() && totalShards > 0) {
            if (req.isZordShard) {
                if (unlockedZordEvent == null || req.shardTargetId != unlockedZordEvent.featuredZordId) {
                    val existing = existingZords[req.shardTargetId]
                    if (existing != null) {
                        zordMutations += SubcollectionDocMutation.IncrementShards(req.shardTargetId, totalShards.toLong())
                    } else {
                        zordMutations += SubcollectionDocMutation.CreateShardDoc(
                            req.shardTargetId,
                            newLockedZordFields(uid, req.shardTargetId, totalShards.toLong()),
                        )
                    }
                }
            } else if (unlockedEvent == null || req.shardTargetId != unlockedEvent.featuredRangerId) {
                val existing = existingRangers[req.shardTargetId]
                if (existing != null) {
                    rangerMutations += SubcollectionDocMutation.IncrementShards(req.shardTargetId, totalShards.toLong())
                } else {
                    rangerMutations += SubcollectionDocMutation.CreateShardDoc(
                        req.shardTargetId,
                        newLockedRangerFields(uid, req.shardTargetId, totalShards.toLong()),
                    )
                }
            }
        }

        if (!req.secondaryShardTargetId.isNullOrBlank() && effSecondaryShards > 0) {
            if (req.secondaryIsZordShard) {
                val existing = existingZords[req.secondaryShardTargetId]
                if (existing != null) {
                    zordMutations += SubcollectionDocMutation.IncrementShards(req.secondaryShardTargetId, effSecondaryShards.toLong())
                } else {
                    zordMutations += SubcollectionDocMutation.CreateShardDoc(
                        req.secondaryShardTargetId,
                        newLockedZordFields(uid, req.secondaryShardTargetId, effSecondaryShards.toLong()),
                    )
                }
            } else {
                val existing = existingRangers[req.secondaryShardTargetId]
                if (existing != null) {
                    rangerMutations += SubcollectionDocMutation.IncrementShards(req.secondaryShardTargetId, effSecondaryShards.toLong())
                } else {
                    rangerMutations += SubcollectionDocMutation.CreateShardDoc(
                        req.secondaryShardTargetId,
                        newLockedRangerFields(uid, req.secondaryShardTargetId, effSecondaryShards.toLong()),
                    )
                }
            }
        }

        if (unlockedEvent != null) {
            val spec = unlockedEvent.baseUnlockSpec
            val targetRangerId = unlockedEvent.featuredRangerId
            val existing = existingRangers[targetRangerId]
            if (existing?.unlocked != true) {
                if (existing != null) {
                    rangerMutations += SubcollectionDocMutation.UpdateFields(
                        targetRangerId,
                        mapOf(
                            "unlocked" to true,
                            "shards" to spec.startingShards,
                            "level" to spec.level,
                            "stars" to spec.stars,
                            "prestigeLevel" to 0L,
                        ),
                    )
                } else {
                    rangerMutations += SubcollectionDocMutation.CreateFullDoc(
                        targetRangerId,
                        mapOf(
                            "userId" to uid,
                            "rangerId" to targetRangerId,
                            "unlocked" to true,
                            "shards" to spec.startingShards,
                            "level" to spec.level,
                            "stars" to spec.stars,
                            "prestigeLevel" to 0L,
                        ),
                    )
                }
                val pairedGiantZordId = AuricConquerorRules.giantFormForRanger(targetRangerId)
                if (pairedGiantZordId != null) {
                    val existingGiant = existingZords[pairedGiantZordId]
                    if (existingGiant?.unlocked != true) {
                        if (existingGiant != null) {
                            zordMutations += SubcollectionDocMutation.UpdateFields(
                                pairedGiantZordId,
                                mapOf("unlocked" to true),
                            )
                        } else {
                            zordMutations += SubcollectionDocMutation.CreateFullDoc(
                                pairedGiantZordId,
                                newUnlockedZordFields(uid, pairedGiantZordId),
                            )
                        }
                    }
                }
                val rangerLabel = GameCatalog.getRanger(targetRangerId)?.title ?: targetRangerId
                val giantNote = pairedGiantZordId?.let { gid ->
                    GameCatalog.getZord(gid)?.name?.let { " + $it Giant Form unlocked!" }
                }.orEmpty()
                val postFarm = MaterialFarmingCatalog.postEventFarmForCampaign(unlockedEvent.id)
                val farmNote = if (postFarm != null) " • Permanent ${postFarm.title} unlocked!" else ""
                val unlockBanner = "BASE RANGER UNLOCKED: $rangerLabel (Lv.${spec.level} • ${spec.stars}★) joined your Roster!$giantNote$farmNote"
                masteryMessage = if (masteryMessage.isNullOrBlank()) unlockBanner else "$unlockBanner • $masteryMessage"
            }
        }

        if (unlockedZordEvent != null) {
            val spec = unlockedZordEvent.baseUnlockSpec
            val targetZordId = unlockedZordEvent.featuredZordId
            val existing = existingZords[targetZordId]
            if (existing?.unlocked != true) {
                if (existing != null) {
                    zordMutations += SubcollectionDocMutation.UpdateFields(
                        targetZordId,
                        mapOf(
                            "unlocked" to true,
                            "shards" to max(existing.shards, spec.startingShards),
                            "level" to max(existing.level, spec.level),
                            "stars" to max(existing.stars, spec.stars),
                            "prestigeLevel" to max(existing.prestigeLevel, spec.prestigeLevel),
                            "reactorTier" to max(existing.reactorTier, spec.reactorTier),
                            "chassisTier" to max(existing.chassisTier, spec.chassisTier),
                        ),
                    )
                } else {
                    zordMutations += SubcollectionDocMutation.CreateFullDoc(
                        targetZordId,
                        mapOf(
                            "userId" to uid,
                            "zordId" to targetZordId,
                            "unlocked" to true,
                            "shards" to spec.startingShards,
                            "level" to spec.level,
                            "stars" to spec.stars,
                            "prestigeLevel" to spec.prestigeLevel,
                            "reactorTier" to spec.reactorTier,
                            "chassisTier" to spec.chassisTier,
                            "passiveRanks" to emptyMap<String, Long>(),
                        ),
                    )
                }
                val zordLabel = GameCatalog.getZord(targetZordId)?.name ?: unlockedZordEvent.featuredZordName
                val unlockBanner = "ZORD UNLOCKED: $zordLabel (Rank ${spec.level} • ${spec.stars}★) assembled in your Hangar! • Repeatable ${unlockedZordEvent.shardFarmMission.title} unlocked!"
                masteryMessage = if (masteryMessage.isNullOrBlank()) unlockBanner else "$unlockBanner • $masteryMessage"
            }
        }

        if (!actUnlockRangerId.isNullOrBlank()) {
            val existing = existingRangers[actUnlockRangerId]
            if (existing?.unlocked != true) {
                if (existing != null) {
                    rangerMutations += SubcollectionDocMutation.UpdateFields(
                        actUnlockRangerId,
                        mapOf(
                            "unlocked" to true,
                            "level" to max(existing.level, 1L),
                            "stars" to max(existing.stars, 1L),
                        ),
                    )
                } else {
                    rangerMutations += SubcollectionDocMutation.CreateFullDoc(
                        actUnlockRangerId,
                        mapOf(
                            "userId" to uid,
                            "rangerId" to actUnlockRangerId,
                            "unlocked" to true,
                            "shards" to 0L,
                            "level" to 1L,
                            "stars" to 1L,
                            "prestigeLevel" to 0L,
                            "weaponRank" to 1L,
                        ),
                    )
                }
            }
        }

        if (!actUnlockZordId.isNullOrBlank()) {
            val existing = existingZords[actUnlockZordId]
            if (existing?.unlocked != true) {
                if (existing != null) {
                    zordMutations += SubcollectionDocMutation.UpdateFields(
                        actUnlockZordId,
                        mapOf(
                            "unlocked" to true,
                            "level" to max(existing.level, 1L),
                            "stars" to max(existing.stars, 1L),
                        ),
                    )
                } else {
                    zordMutations += SubcollectionDocMutation.CreateFullDoc(
                        actUnlockZordId,
                        newUnlockedZordFields(uid, actUnlockZordId),
                    )
                }
            }
        }

        val nextProfile = liveProfile.copy(
            level = updatedLevel,
            xp = remainingXp,
            powerCoins = nextPowerCoins,
            morphinCrystals = nextMorphinCrystals,
            supplyKeys = nextSupplyKeys,
            zordAlloys = nextZordAlloys,
            upgradeCores = nextUpgradeCores,
            gridCreds = nextGridCreds,
            zordMaterials = nextZordMaterials,
            colorGems = nextColorGems,
            passXp = nextPassXp,
            passXpByTrack = nextPassXpByTrack,
            completedMissions = nextCompletedMissions,
            totalBattlesWon = nextTotalBattlesWon,
            missionStars = updatedMissionStars ?: liveProfile.missionStars,
            missionDifficultyClears = updatedDifficultyClears ?: liveProfile.missionDifficultyClears,
            activityBestStars = updatedActivityBestStars ?: liveProfile.activityBestStars,
            activityBestScores = updatedActivityBestScores ?: liveProfile.activityBestScores,
            claimedStarMilestones = updatedClaimedStarMilestones ?: liveProfile.claimedStarMilestones,
            completedCampaignActs = updatedCompletedActs ?: liveProfile.completedCampaignActs,
            claimedActCompletionRewards = updatedClaimedActRewards ?: liveProfile.claimedActCompletionRewards,
            completedActChallenges = updatedCompletedActChallenges ?: liveProfile.completedActChallenges,
            dailyResetKey = nextDailyResetKey,
            dailyProgress = nextDailyProgress,
            claimedDailyMissionIds = nextClaimedDailyMissionIds,
            dailyCrystalTrialRuns = nextDailyCrystalTrialRuns,
            combatStats = nextCombatStats,
            masterLevels = nextMasterLevels,
            masterXp = nextMasterXp,
            completedMasterIds = nextCompletedMasterIds,
            claimedRewardLedger = nextLedger,
        )

        return TransactionalRewardPlan.Apply(
            nextProfile = nextProfile,
            userUpdateFields = userUpdates,
            rangerMutations = rangerMutations,
            zordMutations = zordMutations,
            result = masteryMessage,
            bannerMessage = masteryMessage,
        )
    }

    fun computeBattleTowerOutcome(
        uid: String,
        liveProfile: PlayerProfile,
        existingFeaturedRanger: OwnedRanger?,
        towerId: BattleTowerId,
        floor: Int,
        victory: Boolean,
        usedModifierIds: List<String>,
        hiddenZordTriggered: Boolean,
        hiddenZordDefeated: Boolean,
        battleInstanceId: String? = null,
        todayKey: String = DailyMissionCatalog.currentUtcDateKey(),
        weekKey: String = TerraVentureCatalog.currentWeeklyKey(),
    ): TransactionalRewardPlan<TowerFloorRewards?> {
        val cleanBattleId = battleInstanceId?.trim().orEmpty()
        val battleClaimId = cleanBattleId.takeIf { it.isNotEmpty() }?.let {
            SecureRewardClaimEngine.battleRewardClaimId(it)
        }
        if (battleClaimId != null && battleClaimId in liveProfile.claimedRewardLedger) {
            return TransactionalRewardPlan.AlreadyRecorded(
                battleInstanceId = cleanBattleId,
                result = null,
                message = "Battle Tower outcome already recorded.",
            )
        }

        val clampedFloor = floor.coerceIn(1, towerId.maxFloor)
        val snapshot = BattleTowerCatalog.snapshotFor(liveProfile, towerId)
        val nextProgress = liveProfile.towerProgress.toMutableMap()
        nextProgress.remove("${towerId.key}_start_mods")
        val nextLedger = if (battleClaimId != null) {
            SecureRewardClaimEngine.appendToLedger(liveProfile.claimedRewardLedger, listOf(battleClaimId))
        } else {
            liveProfile.claimedRewardLedger
        }

        if (!victory) {
            val resetFloor = if (towerId.checkpointInterval <= 0) {
                1
            } else {
                BattleTowerCatalog.checkpointFloorFor(towerId, snapshot.highestFloor)
            }
            nextProgress["${towerId.key}_current"] = resetFloor.toString()
            val updates = mutableMapOf<String, Any>("towerProgress" to nextProgress)
            if (battleClaimId != null) updates["claimedRewardLedger"] = nextLedger
            return TransactionalRewardPlan.Apply(
                nextProfile = liveProfile.copy(
                    towerProgress = nextProgress,
                    claimedRewardLedger = nextLedger,
                ),
                userUpdateFields = updates,
                result = null,
                towerRewards = null,
            )
        }

        val rewards = BattleTowerCatalog.previewFloorRewards(
            towerId = towerId,
            floor = clampedFloor,
            activeModifierIds = usedModifierIds,
            isFirstClearOfMilestone = false,
            hiddenZordCleared = hiddenZordTriggered && hiddenZordDefeated,
        )

        val nextCurrent = if (clampedFloor >= towerId.maxFloor) towerId.maxFloor else clampedFloor + 1
        val nextHighest = maxOf(snapshot.highestFloor, clampedFloor)
        val nextClears = if (clampedFloor == towerId.maxFloor) snapshot.clearCount + 1 else snapshot.clearCount
        nextProgress["${towerId.key}_current"] = nextCurrent.toString()
        nextProgress["${towerId.key}_highest"] = nextHighest.toString()
        nextProgress["${towerId.key}_clears"] = nextClears.toString()

        val nextMats = liveProfile.zordMaterials.toMutableMap()
        if (rewards.materialX > 0) nextMats[ZordMaterialId.X.key] = (nextMats[ZordMaterialId.X.key] ?: 0L) + rewards.materialX
        if (rewards.materialY > 0) nextMats[ZordMaterialId.Y.key] = (nextMats[ZordMaterialId.Y.key] ?: 0L) + rewards.materialY
        if (rewards.materialZ > 0) nextMats[ZordMaterialId.Z.key] = (nextMats[ZordMaterialId.Z.key] ?: 0L) + rewards.materialZ

        val nextGems = liveProfile.colorGems.toMutableMap()
        if (rewards.gemColor != null && rewards.gemTier != null && rewards.gemAmount > 0) {
            val gKey = rewards.gemColor.crystalKey(rewards.gemTier)
            nextGems[gKey] = (nextGems[gKey] ?: 0L) + rewards.gemAmount.toLong()
        }

        val nextCosmetics = if (!rewards.unlockedCosmeticId.isNullOrBlank() && rewards.unlockedCosmeticId !in liveProfile.unlockedCosmeticIds) {
            (liveProfile.unlockedCosmeticIds + rewards.unlockedCosmeticId).distinct().take(120)
        } else {
            liveProfile.unlockedCosmeticIds
        }

        val nextCombatStats = liveProfile.combatStats.toMutableMap()
        nextCombatStats["tower_floors_cleared"] = (nextCombatStats["tower_floors_cleared"] ?: 0L) + 1L
        val wkBattlesKey = TerraVentureCatalog.weeklyStatKey("battles_won", weekKey)
        nextCombatStats[wkBattlesKey] = (nextCombatStats[wkBattlesKey] ?: 0L) + 1L
        if (hiddenZordTriggered && hiddenZordDefeated) {
            nextCombatStats["tower_hidden_zord_clears"] = (nextCombatStats["tower_hidden_zord_clears"] ?: 0L) + 1L
        }
        val nextDailyProgress = if (liveProfile.dailyResetKey == todayKey) {
            liveProfile.dailyProgress.toMutableMap()
        } else {
            mutableMapOf()
        }
        nextDailyProgress["battles_won"] = (nextDailyProgress["battles_won"] ?: 0L) + 1L

        val userUpdates = mutableMapOf<String, Any>(
            "towerProgress" to nextProgress,
            "claimedTowerMilestones" to liveProfile.claimedTowerMilestones,
            "powerCoins" to liveProfile.powerCoins + rewards.coins,
            "morphinCrystals" to liveProfile.morphinCrystals + rewards.morphinCrystals,
            "gridCreds" to liveProfile.gridCreds + rewards.gridCreds,
            "upgradeCores" to liveProfile.upgradeCores + rewards.upgradeCores,
            "zordAlloys" to liveProfile.zordAlloys + rewards.xazordAlloys,
            "zordMaterials" to nextMats,
            "colorGems" to nextGems,
            "unlockedCosmeticIds" to nextCosmetics,
            "combatStats" to nextCombatStats,
            "dailyResetKey" to todayKey,
            "dailyProgress" to nextDailyProgress,
            "totalBattlesWon" to liveProfile.totalBattlesWon + 1L,
        )
        if (battleClaimId != null) {
            userUpdates["claimedRewardLedger"] = nextLedger
        }
        if (liveProfile.dailyResetKey != todayKey) {
            userUpdates["claimedDailyMissionIds"] = emptyList<String>()
            userUpdates["dailyCrystalTrialRuns"] = emptyMap<String, Long>()
        }

        val activePassUpdates = buildActivePassXpUpdates(liveProfile, rewards.passXp).toMutableMap()
        val towerPassTrack = BattlePassCatalog.battlePassForTower(towerId)
        if (towerPassTrack != null && BattlePassCatalog.activeTrack(liveProfile) != towerPassTrack) {
            @Suppress("UNCHECKED_CAST")
            val existingMap = (activePassUpdates["passXpByTrack"] as? Map<String, Long>)
                ?.toMutableMap() ?: liveProfile.passXpByTrack.toMutableMap()
            val prevTowerXp = BattlePassCatalog.xpForTrack(liveProfile, towerPassTrack)
            existingMap[towerPassTrack.id] = (prevTowerXp + rewards.passXp.toLong()).coerceAtLeast(0L)
            activePassUpdates["passXpByTrack"] = existingMap
        }
        userUpdates.putAll(activePassUpdates)
        @Suppress("UNCHECKED_CAST")
        val nextPassXpByTrack = (activePassUpdates["passXpByTrack"] as? Map<String, Long>) ?: liveProfile.passXpByTrack
        val nextPassXp = (activePassUpdates["passXp"] as? Long) ?: liveProfile.passXp

        var nextMasterLevels = liveProfile.masterLevels
        var nextMasterXp = liveProfile.masterXp
        var nextCompletedMasterIds = liveProfile.completedMasterIds
        val towerMasterXp = TerraVentureCatalog.towerMasterXpReward(
            modifierCount = usedModifierIds.size,
            hiddenZordDefeated = hiddenZordTriggered && hiddenZordDefeated,
        )
        TerraVentureCatalog.applyMasterXp(liveProfile, towerMasterXp)?.let { mOut ->
            nextMasterLevels = mOut.newLevelsMap
            nextMasterXp = mOut.newXpMap
            nextCompletedMasterIds = mOut.newCompletedIds
            userUpdates["masterLevels"] = mOut.newLevelsMap
            userUpdates["masterXp"] = mOut.newXpMap
            userUpdates["completedMasterIds"] = mOut.newCompletedIds
        }

        val rangerMutations = mutableListOf<SubcollectionDocMutation>()
        if (!rewards.featuredShardRangerId.isNullOrBlank() && rewards.featuredShardAmount > 0) {
            val rId = rewards.featuredShardRangerId
            if (existingFeaturedRanger != null) {
                rangerMutations += SubcollectionDocMutation.IncrementShards(rId, rewards.featuredShardAmount.toLong())
            } else {
                rangerMutations += SubcollectionDocMutation.CreateShardDoc(
                    rId,
                    mapOf(
                        "userId" to uid,
                        "rangerId" to rId,
                        "unlocked" to false,
                        "shards" to rewards.featuredShardAmount.toLong(),
                        "level" to 1L,
                        "stars" to 1L,
                        "prestigeLevel" to 0L,
                        "moveRanks" to emptyMap<String, Long>(),
                        "weaponRank" to 1L,
                    ),
                )
            }
        }

        val nextProfile = liveProfile.copy(
            towerProgress = nextProgress,
            powerCoins = liveProfile.powerCoins + rewards.coins,
            morphinCrystals = liveProfile.morphinCrystals + rewards.morphinCrystals,
            gridCreds = liveProfile.gridCreds + rewards.gridCreds,
            upgradeCores = liveProfile.upgradeCores + rewards.upgradeCores,
            zordAlloys = liveProfile.zordAlloys + rewards.xazordAlloys,
            zordMaterials = nextMats,
            colorGems = nextGems,
            unlockedCosmeticIds = nextCosmetics,
            combatStats = nextCombatStats,
            dailyResetKey = todayKey,
            dailyProgress = nextDailyProgress,
            claimedDailyMissionIds = if (liveProfile.dailyResetKey == todayKey) liveProfile.claimedDailyMissionIds else emptyList(),
            dailyCrystalTrialRuns = if (liveProfile.dailyResetKey == todayKey) liveProfile.dailyCrystalTrialRuns else emptyMap(),
            totalBattlesWon = liveProfile.totalBattlesWon + 1L,
            passXp = nextPassXp,
            passXpByTrack = nextPassXpByTrack,
            masterLevels = nextMasterLevels,
            masterXp = nextMasterXp,
            completedMasterIds = nextCompletedMasterIds,
            claimedRewardLedger = nextLedger,
        )

        return TransactionalRewardPlan.Apply(
            nextProfile = nextProfile,
            userUpdateFields = userUpdates,
            rangerMutations = rangerMutations,
            result = rewards,
            bannerMessage = rewards.specialSummary.ifBlank { "${towerId.title} Floor $clampedFloor Cleared!" },
            towerRewards = rewards,
        )
    }

    fun computeSpecialOpsResult(
        uid: String,
        liveProfile: PlayerProfile,
        existingShardRanger: OwnedRanger?,
        existingShardZord: OwnedZord?,
        operationId: String,
        difficulty: SpecialOpsDifficulty,
        weekKey: String,
        victory: Boolean,
        usedZordPhase: Boolean,
        battleInstanceId: String? = null,
        masterDropRoll: Int? = null,
        todayKey: String = DailyMissionCatalog.currentUtcDateKey(),
        terraWeekKey: String = TerraVentureCatalog.currentWeeklyKey(),
    ): TransactionalRewardPlan<String> {
        val cleanBattleId = battleInstanceId?.trim().orEmpty()
        val battleClaimId = cleanBattleId.takeIf { it.isNotEmpty() }?.let {
            SecureRewardClaimEngine.battleRewardClaimId(it)
        }
        if (battleClaimId != null && battleClaimId in liveProfile.claimedRewardLedger) {
            return TransactionalRewardPlan.AlreadyRecorded(
                battleInstanceId = cleanBattleId,
                result = "Special Ops result already recorded.",
                message = "Special Ops result already recorded.",
            )
        }

        val op = SpecialOpsCatalog.operationById(operationId)
            ?: return TransactionalRewardPlan.Rejected("Unknown Special Operation: $operationId")

        val sameWeek = liveProfile.specOpsWeekKey == weekKey
        val baseWeeklyClears = if (sameWeek) liveProfile.specOpsWeeklyClears.toMutableMap() else mutableMapOf()
        val baseDiffClears = if (sameWeek) liveProfile.specOpsDifficultyClears.toMutableMap() else mutableMapOf()
        val baseChallengeProg = if (sameWeek) liveProfile.specOpsChallengeProgress.toMutableMap() else mutableMapOf()
        val baseClaimedChallenges = if (sameWeek) liveProfile.specOpsClaimedChallenges else emptyList()
        val baseShopPurchases = if (sameWeek) {
            liveProfile.specOpsShopPurchases
        } else {
            liveProfile.specOpsShopPurchases.filterKeys { it.startsWith("life_") }
        }
        val nextLedger = if (battleClaimId != null) {
            SecureRewardClaimEngine.appendToLedger(liveProfile.claimedRewardLedger, listOf(battleClaimId))
        } else {
            liveProfile.claimedRewardLedger
        }

        if (!victory) {
            val updates = mutableMapOf<String, Any>(
                "powerCoins" to (liveProfile.powerCoins + 55L),
                "passXp" to (liveProfile.passXp + 25L),
                "specOpsWeekKey" to weekKey,
                "specOpsWeeklyClears" to baseWeeklyClears,
                "specOpsDifficultyClears" to baseDiffClears,
                "specOpsChallengeProgress" to baseChallengeProg,
                "specOpsClaimedChallenges" to baseClaimedChallenges,
                "specOpsShopPurchases" to baseShopPurchases,
            )
            if (battleClaimId != null) updates["claimedRewardLedger"] = nextLedger
            val msg = "Consolation supplies recovered (+55 Coins)."
            return TransactionalRewardPlan.Apply(
                nextProfile = liveProfile.copy(
                    powerCoins = liveProfile.powerCoins + 55L,
                    passXp = liveProfile.passXp + 25L,
                    specOpsWeekKey = weekKey,
                    specOpsWeeklyClears = baseWeeklyClears,
                    specOpsDifficultyClears = baseDiffClears,
                    specOpsChallengeProgress = baseChallengeProg,
                    specOpsClaimedChallenges = baseClaimedChallenges,
                    specOpsShopPurchases = baseShopPurchases,
                    claimedRewardLedger = nextLedger,
                ),
                userUpdateFields = updates,
                result = msg,
                bannerMessage = msg,
            )
        }

        val clearKey = SpecialOpsCatalog.difficultyClearKey(weekKey, operationId, difficulty)
        val isFirstClear = (baseDiffClears[clearKey] ?: 0L) == 0L
        val arenaBonus = when (op.arenaMode) {
            SpecialOpsArenaMode.STANDARD_ARENA ->
                if (isFirstClear) SpecialOpsCatalog.activeStandardArenaModifier(weekKey).crystalBonus else 10L
            SpecialOpsArenaMode.APEX_ARENA ->
                if (isFirstClear) SpecialOpsCatalog.activeApexArenaModifier(weekKey).crystalBonus else 15L
            SpecialOpsArenaMode.ROTATING_OPERATION -> 0L
        }
        val crystalsEarned = (if (isFirstClear) difficulty.firstClearCrystals else difficulty.repeatClearCrystals) + arenaBonus
        val coinsEarned = (difficulty.bonusCoins + op.arenaTier * 120).toLong()
        val alloysEarned = (difficulty.bonusAlloys + (if (op.arenaMode != SpecialOpsArenaMode.ROTATING_OPERATION) 1 else 0)).toLong()
        val coresEarned = (difficulty.bonusCores + (if (op.arenaMode != SpecialOpsArenaMode.ROTATING_OPERATION) 1 else 0)).toLong()
        val passXpEarned = (110 + difficulty.ordinal * 45).toLong()
        val shardQty = (op.rewardShardAmount + difficulty.ordinal).toLong()

        baseWeeklyClears[operationId] = (baseWeeklyClears[operationId] ?: 0L) + 1L
        baseDiffClears[clearKey] = (baseDiffClears[clearKey] ?: 0L) + 1L
        baseChallengeProg["ops_clears"] = (baseChallengeProg["ops_clears"] ?: 0L) + 1L
        if (op.arenaMode == SpecialOpsArenaMode.STANDARD_ARENA) {
            baseChallengeProg["standard_arena_clears"] = (baseChallengeProg["standard_arena_clears"] ?: 0L) + 1L
        }
        if (op.arenaMode == SpecialOpsArenaMode.APEX_ARENA) {
            baseChallengeProg["apex_arena_clears"] = (baseChallengeProg["apex_arena_clears"] ?: 0L) + 1L
        }
        if (difficulty.ordinal >= SpecialOpsDifficulty.VETERAN.ordinal) {
            baseChallengeProg["veteran_plus_clears"] = (baseChallengeProg["veteran_plus_clears"] ?: 0L) + 1L
        }
        if (difficulty.ordinal >= SpecialOpsDifficulty.NIGHTFALL.ordinal) {
            baseChallengeProg["nightfall_clears"] = (baseChallengeProg["nightfall_clears"] ?: 0L) + 1L
        }
        if (difficulty == SpecialOpsDifficulty.MASTER) {
            baseChallengeProg["master_clears"] = (baseChallengeProg["master_clears"] ?: 0L) + 1L
        }
        if ((op.isZordOperation || usedZordPhase) && op.allowZords) {
            baseChallengeProg["zord_ops_clears"] = (baseChallengeProg["zord_ops_clears"] ?: 0L) + 1L
        }

        val permanentAssignments = SpecialOpsWeaponCatalog.ensureCompleteAssignments(liveProfile.specOpsMissionWeaponAssignments)
        var nextUnlockedWeapons = liveProfile.unlockedMachineWeaponIds
        var extraCrystalsFromDupWeapon = 0L
        var weaponDropBanner = ""
        if (difficulty == SpecialOpsDifficulty.MASTER && op.arenaMode == SpecialOpsArenaMode.ROTATING_OPERATION) {
            val assignedWeapon = SpecialOpsWeaponCatalog.assignedWeaponForMission(operationId, permanentAssignments)
            if (assignedWeapon != null && !assignedWeapon.isSoloArenaExclusive) {
                val roll = (masterDropRoll ?: deterministicMasterDropRoll(battleInstanceId)).coerceIn(0, 99)
                if (roll < assignedWeapon.masterDropChancePct) {
                    if (assignedWeapon.id in nextUnlockedWeapons) {
                        extraCrystalsFromDupWeapon = 65L
                        weaponDropBanner = " • Duplicate ${assignedWeapon.name} (+65 Spec Ops Crystals)"
                    } else {
                        nextUnlockedWeapons = (nextUnlockedWeapons + assignedWeapon.id).distinct()
                        weaponDropBanner = " • EXCLUSIVE DROP: ${assignedWeapon.name}!"
                    }
                }
            }
        }

        val nextDailyProgress = if (liveProfile.dailyResetKey == todayKey) {
            liveProfile.dailyProgress.toMutableMap()
        } else {
            mutableMapOf()
        }
        nextDailyProgress["battles_won"] = (nextDailyProgress["battles_won"] ?: 0L) + 1L
        val nextCombatStats = liveProfile.combatStats.toMutableMap()
        val wkBattlesKey = TerraVentureCatalog.weeklyStatKey("battles_won", terraWeekKey)
        nextCombatStats[wkBattlesKey] = (nextCombatStats[wkBattlesKey] ?: 0L) + 1L
        if ((op.isZordOperation || usedZordPhase) && op.allowZords) {
            nextDailyProgress["zord_deploys"] = (nextDailyProgress["zord_deploys"] ?: 0L) + 1L
            nextCombatStats["zord_deploys"] = (nextCombatStats["zord_deploys"] ?: 0L) + 1L
            val wkZordKey = TerraVentureCatalog.weeklyStatKey("zord_deploys", terraWeekKey)
            nextCombatStats[wkZordKey] = (nextCombatStats[wkZordKey] ?: 0L) + 1L
        }

        val specOpsUpdates = mutableMapOf<String, Any>(
            "specOpsCrystals" to (liveProfile.specOpsCrystals + crystalsEarned + extraCrystalsFromDupWeapon),
            "powerCoins" to (liveProfile.powerCoins + coinsEarned),
            "zordAlloys" to (liveProfile.zordAlloys + alloysEarned),
            "upgradeCores" to (liveProfile.upgradeCores + coresEarned),
            "passXp" to (liveProfile.passXp + passXpEarned),
            "totalBattlesWon" to (liveProfile.totalBattlesWon + 1L),
            "dailyResetKey" to todayKey,
            "dailyProgress" to nextDailyProgress,
            "combatStats" to nextCombatStats,
            "specOpsWeekKey" to weekKey,
            "specOpsWeeklyClears" to baseWeeklyClears,
            "specOpsDifficultyClears" to baseDiffClears,
            "specOpsChallengeProgress" to baseChallengeProg,
            "specOpsClaimedChallenges" to baseClaimedChallenges,
            "specOpsShopPurchases" to baseShopPurchases,
            "specOpsMissionWeaponAssignments" to permanentAssignments,
            "unlockedMachineWeaponIds" to nextUnlockedWeapons,
        )
        if (battleClaimId != null) {
            specOpsUpdates["claimedRewardLedger"] = nextLedger
        }
        if (liveProfile.dailyResetKey != todayKey) {
            specOpsUpdates["claimedDailyMissionIds"] = emptyList<String>()
            specOpsUpdates["dailyCrystalTrialRuns"] = emptyMap<String, Long>()
        }

        var nextMasterLevels = liveProfile.masterLevels
        var nextMasterXp = liveProfile.masterXp
        var nextCompletedMasterIds = liveProfile.completedMasterIds
        val specOpsMasterXp = TerraVentureCatalog.specOpsMasterXpReward(difficulty.ordinal)
        TerraVentureCatalog.applyMasterXp(liveProfile, specOpsMasterXp)?.let { mOut ->
            nextMasterLevels = mOut.newLevelsMap
            nextMasterXp = mOut.newXpMap
            nextCompletedMasterIds = mOut.newCompletedIds
            specOpsUpdates["masterLevels"] = mOut.newLevelsMap
            specOpsUpdates["masterXp"] = mOut.newXpMap
            specOpsUpdates["completedMasterIds"] = mOut.newCompletedIds
        }

        val rangerMutations = mutableListOf<SubcollectionDocMutation>()
        val zordMutations = mutableListOf<SubcollectionDocMutation>()
        if (shardQty > 0L && op.rewardShardTargetId.isNotBlank()) {
            if (op.isZordShardReward) {
                if (existingShardZord != null) {
                    zordMutations += SubcollectionDocMutation.IncrementShards(op.rewardShardTargetId, shardQty)
                } else {
                    zordMutations += SubcollectionDocMutation.CreateShardDoc(
                        op.rewardShardTargetId,
                        mapOf(
                            "userId" to uid,
                            "zordId" to op.rewardShardTargetId,
                            "unlocked" to false,
                            "shards" to shardQty,
                            "level" to 1L,
                            "stars" to 1L,
                            "prestigeLevel" to 0L,
                            "reactorTier" to 1L,
                            "chassisTier" to 1L,
                            "passiveRanks" to emptyMap<String, Long>(),
                            "componentLevels" to emptyMap<String, Long>(),
                            "selectedFormId" to "",
                        ),
                    )
                }
            } else {
                if (existingShardRanger != null) {
                    rangerMutations += SubcollectionDocMutation.IncrementShards(op.rewardShardTargetId, shardQty)
                } else {
                    rangerMutations += SubcollectionDocMutation.CreateShardDoc(
                        op.rewardShardTargetId,
                        mapOf(
                            "userId" to uid,
                            "rangerId" to op.rewardShardTargetId,
                            "unlocked" to false,
                            "shards" to shardQty,
                            "level" to 1L,
                            "stars" to 1L,
                            "prestigeLevel" to 0L,
                            "moveRanks" to emptyMap<String, Long>(),
                            "weaponRank" to 1L,
                        ),
                    )
                }
            }
        }

        val tag = if (isFirstClear) "First Clear" else "Repeat Clear"
        val banner = "${op.title} [${difficulty.label}] ($tag): +${crystalsEarned + extraCrystalsFromDupWeapon} Spec Ops Crystals • +$coinsEarned Coins$weaponDropBanner"

        val nextProfile = liveProfile.copy(
            specOpsCrystals = liveProfile.specOpsCrystals + crystalsEarned + extraCrystalsFromDupWeapon,
            powerCoins = liveProfile.powerCoins + coinsEarned,
            zordAlloys = liveProfile.zordAlloys + alloysEarned,
            upgradeCores = liveProfile.upgradeCores + coresEarned,
            passXp = liveProfile.passXp + passXpEarned,
            totalBattlesWon = liveProfile.totalBattlesWon + 1L,
            dailyResetKey = todayKey,
            dailyProgress = nextDailyProgress,
            claimedDailyMissionIds = if (liveProfile.dailyResetKey == todayKey) liveProfile.claimedDailyMissionIds else emptyList(),
            dailyCrystalTrialRuns = if (liveProfile.dailyResetKey == todayKey) liveProfile.dailyCrystalTrialRuns else emptyMap(),
            combatStats = nextCombatStats,
            specOpsWeekKey = weekKey,
            specOpsWeeklyClears = baseWeeklyClears,
            specOpsDifficultyClears = baseDiffClears,
            specOpsChallengeProgress = baseChallengeProg,
            specOpsClaimedChallenges = baseClaimedChallenges,
            specOpsShopPurchases = baseShopPurchases,
            specOpsMissionWeaponAssignments = permanentAssignments,
            unlockedMachineWeaponIds = nextUnlockedWeapons,
            masterLevels = nextMasterLevels,
            masterXp = nextMasterXp,
            completedMasterIds = nextCompletedMasterIds,
            claimedRewardLedger = nextLedger,
        )

        return TransactionalRewardPlan.Apply(
            nextProfile = nextProfile,
            userUpdateFields = specOpsUpdates,
            rangerMutations = rangerMutations,
            zordMutations = zordMutations,
            result = banner,
            bannerMessage = banner,
        )
    }

    fun computeEndlessArenaFinalization(
        liveProfile: PlayerProfile,
        rewards: EndlessArenaFinalRewards,
    ): TransactionalRewardPlan<String> {
        val claimId = SecureRewardClaimEngine.endlessArenaRunClaimId(rewards.runId)
        if (claimId in liveProfile.claimedRewardLedger) {
            return TransactionalRewardPlan.AlreadyRecorded(
                battleInstanceId = rewards.runId,
                result = "Endless Arena run rewards already finalized.",
                message = "Endless Arena run rewards already finalized.",
            )
        }
        val nextBest = liveProfile.endlessArenaBestWave.toMutableMap()
        val prevBest = nextBest[rewards.arenaKind.key] ?: 0L
        if (rewards.wavesCleared.toLong() > prevBest) {
            nextBest[rewards.arenaKind.key] = rewards.wavesCleared.toLong()
        }
        val validWeaponDrops = rewards.earnedWeaponIds.filter { wId ->
            if (SpecialOpsWeaponCatalog.isBlackSaba(wId)) {
                rewards.arenaKind == EndlessArenaKind.SOLO
            } else {
                SpecialOpsWeaponCatalog.isSpecOpsWeapon(wId)
            }
        }
        val nextWeapons = (liveProfile.unlockedMachineWeaponIds + validWeaponDrops).distinct()
        val nextLedger = SecureRewardClaimEngine.appendToLedger(liveProfile.claimedRewardLedger, listOf(claimId))
        val updates = mapOf<String, Any>(
            "claimedRewardLedger" to nextLedger,
            "specOpsCrystals" to liveProfile.specOpsCrystals + rewards.specOpsCrystals,
            "powerCoins" to liveProfile.powerCoins + rewards.powerCoins,
            "upgradeCores" to liveProfile.upgradeCores + rewards.upgradeCores,
            "zordAlloys" to liveProfile.zordAlloys + rewards.zordAlloys,
            "passXp" to liveProfile.passXp + rewards.passXp,
            "endlessArenaBestWave" to nextBest,
            "unlockedMachineWeaponIds" to nextWeapons,
        )
        val dropSuffix = if (validWeaponDrops.isNotEmpty()) {
            " • NEW WEAPON(S): " + validWeaponDrops.mapNotNull { SpecialOpsWeaponCatalog.weaponById(it)?.name }.joinToString(", ")
        } else ""
        val msg = "${rewards.arenaKind.title} Complete (Wave ${rewards.wavesCleared}): +${rewards.specOpsCrystals} Spec Ops Crystals$dropSuffix"
        return TransactionalRewardPlan.Apply(
            nextProfile = liveProfile.copy(
                claimedRewardLedger = nextLedger,
                specOpsCrystals = liveProfile.specOpsCrystals + rewards.specOpsCrystals,
                powerCoins = liveProfile.powerCoins + rewards.powerCoins,
                upgradeCores = liveProfile.upgradeCores + rewards.upgradeCores,
                zordAlloys = liveProfile.zordAlloys + rewards.zordAlloys,
                passXp = liveProfile.passXp + rewards.passXp,
                endlessArenaBestWave = nextBest,
                unlockedMachineWeaponIds = nextWeapons,
            ),
            userUpdateFields = updates,
            result = msg,
            bannerMessage = msg,
        )
    }

    private fun buildDailyProgressUpdate(
        profile: PlayerProfile,
        increments: Map<DailyMissionCategory, Long>,
        todayKey: String,
    ): Map<String, Any> {
        val baseProgress = if (profile.dailyResetKey == todayKey) {
            profile.dailyProgress.toMutableMap()
        } else {
            mutableMapOf()
        }
        increments.forEach { (category, delta) ->
            if (delta > 0L) {
                baseProgress[category.progressKey] = (baseProgress[category.progressKey] ?: 0L) + delta
                if (category == DailyMissionCategory.CAMPAIGN_WIN) {
                    baseProgress["battles_won"] = (baseProgress["battles_won"] ?: 0L) + delta
                }
            }
        }
        val updates = mutableMapOf<String, Any>(
            "dailyResetKey" to todayKey,
            "dailyProgress" to baseProgress,
        )
        if (profile.dailyResetKey != todayKey) {
            updates["claimedDailyMissionIds"] = emptyList<String>()
            updates["dailyCrystalTrialRuns"] = emptyMap<String, Long>()
        }
        return updates
    }

    private fun buildActivePassXpUpdates(profile: PlayerProfile, delta: Int): Map<String, Any> {
        val active = BattlePassCatalog.activeTrack(profile)
        val nextMap = profile.passXpByTrack.toMutableMap()
        if (!nextMap.containsKey(SeasonPassTrackId.GENERAL.id)) {
            nextMap[SeasonPassTrackId.GENERAL.id] = profile.passXp.coerceAtLeast(0L)
        }
        val nextTrackXp = (BattlePassCatalog.xpForTrack(profile, active) + delta).coerceAtLeast(0L)
        nextMap[active.id] = nextTrackXp
        val updates = mutableMapOf<String, Any>("passXpByTrack" to nextMap)
        if (active == SeasonPassTrackId.GENERAL) {
            updates["passXp"] = nextTrackXp
        }
        return updates
    }

    private fun newLockedRangerFields(uid: String, rangerId: String, shards: Long): Map<String, Any> = mapOf(
        "userId" to uid,
        "rangerId" to rangerId,
        "unlocked" to false,
        "shards" to shards,
        "level" to 1L,
        "stars" to 1L,
        "prestigeLevel" to 0L,
    )

    private fun newLockedZordFields(uid: String, zordId: String, shards: Long): Map<String, Any> = mapOf(
        "userId" to uid,
        "zordId" to zordId,
        "unlocked" to false,
        "shards" to shards,
        "level" to 1L,
        "stars" to 1L,
        "prestigeLevel" to 0L,
        "reactorTier" to 1L,
        "chassisTier" to 1L,
    )

    private fun newUnlockedZordFields(uid: String, zordId: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "zordId" to zordId,
        "unlocked" to true,
        "shards" to 0L,
        "level" to 1L,
        "stars" to 1L,
        "prestigeLevel" to 0L,
        "reactorTier" to 1L,
        "chassisTier" to 1L,
        "passiveRanks" to emptyMap<String, Long>(),
    )
}
