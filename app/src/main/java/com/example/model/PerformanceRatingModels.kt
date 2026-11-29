package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import kotlin.math.roundToInt

/**
 * Shared activity taxonomy for the game-wide Five-Star Performance Rating System.
 * All eligible modes share one 1..5 star framework while retaining activity-specific scoring profiles.
 */
enum class ActivityRatingType(
    val key: String,
    val displayLabel: String,
) {
    STORY_MISSION("story_mission", "Campaign Story Mission"),
    STORY_BOSS("story_boss", "Campaign Boss Encounter"),
    ZORD_BATTLE("zord_battle", "Zord / Megazord Battle"),
    PERMANENT_EVENT("permanent_event", "Permanent Event Stage"),
    LIMITED_EVENT("limited_event", "Limited Event Stage"),
    SPECIAL_OPS("special_ops", "Special Ops"),
    BATTLE_TOWER("battle_tower", "Battle Tower"),
    EXPEDITION("expedition", "Earth Prime Expedition"),
}

data class PerformanceCategoryScore(
    val key: String,
    val label: String,
    val earned: Int,
    val max: Int,
    val detail: String,
)

data class PerformanceBreakdown(
    val activityType: ActivityRatingType,
    val difficultyKey: String,
    val totalScore: Int,
    val maxScore: Int = 1000,
    val stars: Int,
    val categories: List<PerformanceCategoryScore>,
    val antiExploitNotes: List<String> = emptyList(),
    val nextStarThreshold: Int? = null,
    val pointsToNextStar: Int = 0,
    val summaryLabel: String = "",
) {
    val isVictoryRating: Boolean get() = stars > 0
}

/**
 * Configurable 1..5 star score thresholds per Story Difficulty (out of 1,000 points).
 * Kept cleanly configurable pending final economy/balance sign-off.
 */
data class StarThresholdTable(
    val oneStar: Int,
    val twoStar: Int,
    val threeStar: Int,
    val fourStar: Int,
    val fiveStar: Int,
) {
    fun evaluateStars(score: Int, victory: Boolean): Int {
        if (!victory) return 0
        val clamped = score.coerceIn(0, 1000)
        return when {
            clamped >= fiveStar -> 5
            clamped >= fourStar -> 4
            clamped >= threeStar -> 3
            clamped >= twoStar -> 2
            clamped >= oneStar -> 1
            else -> 1 // Any valid mission victory earns at least 1 star; defeat always awards 0.
        }
    }

    fun nextThresholdFor(stars: Int): Int? = when (stars) {
        0 -> oneStar
        1 -> twoStar
        2 -> threeStar
        3 -> fourStar
        4 -> fiveStar
        else -> null
    }
}

/**
 * Configurable inputs for Story / Boss / Zord / Event battle evaluation (1,000-point model).
 */
data class StoryScoringInput(
    val activityType: ActivityRatingType = ActivityRatingType.STORY_MISSION,
    val victory: Boolean,
    val difficulty: StoryDifficulty = StoryDifficulty.NORMAL,
    val turnsTaken: Int,
    val targetTurns: Int = 6,
    val survivingAllies: Int,
    val totalAllies: Int,
    val avgAllyHpPct: Float,
    val totalDamageDealt: Int,
    val totalEnemyMaxHp: Int,
    val tacticalActionsUsed: Int = 0,
    val totalPlayerActions: Int = 1,
    val statusOrAdvantageHits: Int = 0,
    val unitedOrZordUsed: Boolean = false,
    val modeChangeUsed: Boolean = false,
    val isProtectObjective: Boolean = false,
    val protectedAllyHpPct: Float? = null,
    val protectedAllyAlive: Boolean = true,
    val isRescueObjective: Boolean = false,
    val rescuedCiviliansRatio: Float? = null,
    val zeroDamageTurns: Int = 0,
    val consecutiveHealOrGuardTurns: Int = 0,
    val repetitiveBasicOnlyTurns: Int = 0,
)

/**
 * Configurable inputs for Expedition five-star evaluation (1,000-point Expedition profile).
 */
data class ExpeditionScoringInput(
    val difficulty: ExpeditionDifficulty,
    val performanceRatio: Float,
    val partnershipActive: Boolean,
    val zordDeployed: Boolean,
    val rangerLevel: Int,
    val recommendedLevel: Int,
)

/**
 * One-time per-mission performance star milestones (1★, 3★, 5★).
 * Reward quantities are clearly marked as configurable defaults pending final balance tuning.
 */
data class MissionStarMilestoneReward(
    val milestoneStars: Int,
    val label: String,
    val powerCoins: Int,
    val morphinCrystals: Int,
    val upgradeCores: Int,
    val accentColor: Color,
)

object PerformanceRatingConfig {
    const val MAX_SCORE: Int = 1000
    const val MAX_STARS: Int = 5

    // Story Mission category caps (total = 1,000)
    const val STORY_COMPLETION_MAX: Int = 200
    const val STORY_COMBAT_MAX: Int = 250
    const val STORY_SURVIVAL_MAX: Int = 200
    const val STORY_OBJECTIVE_MAX: Int = 150
    const val STORY_EFFICIENCY_MAX: Int = 100
    const val STORY_BONUS_MAX: Int = 100

    // Configurable Story Mission star thresholds by difficulty
    val storyThresholds: Map<StoryDifficulty, StarThresholdTable> = mapOf(
        StoryDifficulty.NORMAL to StarThresholdTable(
            oneStar = 500,
            twoStar = 650,
            threeStar = 780,
            fourStar = 900,
            fiveStar = 970,
        ),
        StoryDifficulty.HARD to StarThresholdTable(
            oneStar = 550,
            twoStar = 700,
            threeStar = 830,
            fourStar = 930,
            fiveStar = 985,
        ),
        StoryDifficulty.EXPERT to StarThresholdTable(
            oneStar = 600,
            twoStar = 740,
            threeStar = 860,
            fourStar = 950,
            fiveStar = 990,
        ),
        StoryDifficulty.NIGHTMARE to StarThresholdTable(
            oneStar = 650,
            twoStar = 780,
            threeStar = 890,
            fourStar = 965,
            fiveStar = 995,
        ),
    )

    // Expedition five-star thresholds (out of 1,000 points)
    val expeditionThresholds: StarThresholdTable = StarThresholdTable(
        oneStar = 300,
        twoStar = 500,
        threeStar = 680,
        fourStar = 830,
        fiveStar = 940,
    )

    // Configurable Expedition star reward & XP multipliers (replacing legacy S..D scalars)
    fun expeditionRewardMultiplierForStars(stars: Int): Float = when (stars.coerceIn(1, 5)) {
        5 -> 1.55f
        4 -> 1.32f
        3 -> 1.12f
        2 -> 0.92f
        else -> 0.75f
    }

    fun expeditionXpMultiplierForStars(stars: Int): Float = when (stars.coerceIn(1, 5)) {
        5 -> 1.45f
        4 -> 1.25f
        3 -> 1.10f
        2 -> 0.95f
        else -> 0.80f
    }

    // Configurable Story star multipliers for repeatable mission payouts
    fun storyRewardMultiplierForStars(stars: Int): Float = when (stars.coerceIn(0, 5)) {
        5 -> 1.40f
        4 -> 1.25f
        3 -> 1.12f
        2 -> 1.05f
        1 -> 1.00f
        else -> 0.25f
    }

    // Configurable one-time 1★ / 3★ / 5★ milestone rewards per mission-difficulty record
    val missionStarMilestones: List<MissionStarMilestoneReward> = listOf(
        MissionStarMilestoneReward(
            milestoneStars = 1,
            label = "1★ First Clear Milestone",
            powerCoins = 120,
            morphinCrystals = 12,
            upgradeCores = 1,
            accentColor = DragonEmerald,
        ),
        MissionStarMilestoneReward(
            milestoneStars = 3,
            label = "3★ Tactical Clear Milestone",
            powerCoins = 220,
            morphinCrystals = 24,
            upgradeCores = 2,
            accentColor = CyberCyan,
        ),
        MissionStarMilestoneReward(
            milestoneStars = 5,
            label = "5★ Master Performance Milestone",
            powerCoins = 400,
            morphinCrystals = 45,
            upgradeCores = 4,
            accentColor = MorphinGold,
        ),
    )

    fun storyRecordKey(missionId: String, difficulty: StoryDifficulty): String =
        "${missionId}__${difficulty.id.lowercase()}"

    fun expeditionRecordKey(expeditionId: String, difficulty: ExpeditionDifficulty): String =
        "${expeditionId}__${difficulty.key}"

    fun starMilestoneClaimKey(missionId: String, difficulty: StoryDifficulty, milestoneStars: Int): String =
        "star_ms__${missionId}__${difficulty.id.lowercase()}__${milestoneStars}"

    fun starAccentColor(stars: Int): Color = when (stars.coerceIn(0, 5)) {
        5 -> MorphinGold
        4 -> ShadowViolet
        3 -> CyberCyan
        2 -> DragonEmerald
        1 -> Color(0xFF94A3B8)
        else -> RangerCrimson
    }

    fun starLabel(stars: Int): String = when (stars.coerceIn(0, 5)) {
        5 -> "5★ MASTER"
        4 -> "4★ EXCELLENT"
        3 -> "3★ SOLID"
        2 -> "2★ CLEAR"
        1 -> "1★ SURVIVED"
        else -> "DEFEAT"
    }
}

/**
 * Shared game-wide Five-Star Performance Rating Engine.
 * Enforces anti-exploit caps, zero stars on defeat, independent difficulty records, and
 * transparent category breakdowns for Campaign, Events, Towers, Zord battles, and Expeditions.
 */
object PerformanceRatingEngine {

    fun thresholdsFor(difficulty: StoryDifficulty): StarThresholdTable =
        PerformanceRatingConfig.storyThresholds[difficulty]
            ?: PerformanceRatingConfig.storyThresholds.getValue(StoryDifficulty.NORMAL)

    fun evaluateStoryMission(input: StoryScoringInput): PerformanceBreakdown {
        val table = thresholdsFor(input.difficulty)
        if (!input.victory || (input.isProtectObjective && !input.protectedAllyAlive)) {
            val defeatCats = listOf(
                PerformanceCategoryScore("completion", "Completion", 0, PerformanceRatingConfig.STORY_COMPLETION_MAX, "Mission failed"),
                PerformanceCategoryScore("combat", "Combat Performance", 0, PerformanceRatingConfig.STORY_COMBAT_MAX, "Victory required"),
                PerformanceCategoryScore("survival", "Team Survival", 0, PerformanceRatingConfig.STORY_SURVIVAL_MAX, "Victory required"),
                PerformanceCategoryScore(
                    "objective",
                    "Objective Performance",
                    0,
                    PerformanceRatingConfig.STORY_OBJECTIVE_MAX,
                    if (input.isProtectObjective && !input.protectedAllyAlive) "Protected ally fell" else "Objective incomplete",
                ),
                PerformanceCategoryScore("efficiency", "Battle Efficiency", 0, PerformanceRatingConfig.STORY_EFFICIENCY_MAX, "Victory required"),
                PerformanceCategoryScore("bonus", "Bonus Performance", 0, PerformanceRatingConfig.STORY_BONUS_MAX, "Victory required"),
            )
            return PerformanceBreakdown(
                activityType = input.activityType,
                difficultyKey = input.difficulty.id.lowercase(),
                totalScore = 0,
                stars = 0,
                categories = defeatCats,
                nextStarThreshold = table.oneStar,
                pointsToNextStar = table.oneStar,
                summaryLabel = if (input.isProtectObjective && !input.protectedAllyAlive) {
                    "DEFEAT • Master Kaku fell in combat (0★)"
                } else {
                    "DEFEAT • 0★ Awarded"
                },
            )
        }

        val antiExploitNotes = mutableListOf<String>()

        // 1. Completion (200 pts)
        val completionPts = PerformanceRatingConfig.STORY_COMPLETION_MAX

        // 2. Combat Performance (250 pts) — damage effectiveness + tactical skill engagement
        // Anti-exploit: damage ratio is hard-capped at 1.0 (overkill farming yields zero extra points)
        // and repetitive stall/basic-only actions reduce tactical score.
        val safeEnemyHp = input.totalEnemyMaxHp.coerceAtLeast(1)
        val damageRatio = (input.totalDamageDealt.toFloat() / safeEnemyHp.toFloat()).coerceIn(0.40f, 1.0f)
        val baseDamagePts = (damageRatio * 155f).roundToInt()
        val actionRatio = (input.tacticalActionsUsed.toFloat() / input.totalPlayerActions.coerceAtLeast(1).toFloat())
            .coerceIn(0f, 1f)
        val tacticalPts = (actionRatio * 55f).roundToInt()
        val advantagePts = (input.statusOrAdvantageHits * 10).coerceAtMost(40)
        val repetitivePenalty = (input.repetitiveBasicOnlyTurns - 3).coerceAtLeast(0) * 12
        if (repetitivePenalty > 0) {
            antiExploitNotes += "Repetitive basic-action penalty (-$repetitivePenalty pts)"
        }
        val combatPts = (baseDamagePts + tacticalPts + advantagePts - repetitivePenalty)
            .coerceIn(0, PerformanceRatingConfig.STORY_COMBAT_MAX)

        // 3. Team Survival (200 pts) — surviving squad members + remaining HP%
        // Anti-exploit: excessive consecutive heal/guard loops cap survival bonus so stalling cannot pad HP%.
        val safeTotalAllies = input.totalAllies.coerceAtLeast(1)
        val surviveRatio = (input.survivingAllies.toFloat() / safeTotalAllies.toFloat()).coerceIn(0f, 1f)
        val hpRatio = input.avgAllyHpPct.coerceIn(0f, 1f)
        val healLoopPenalty = (input.consecutiveHealOrGuardTurns - 2).coerceAtLeast(0) * 15
        if (healLoopPenalty > 0) {
            antiExploitNotes += "Excessive healing/guard loop cap (-$healLoopPenalty pts)"
        }
        val survivalPts = ((surviveRatio * 120f + hpRatio * 80f).roundToInt() - healLoopPenalty)
            .coerceIn(0, PerformanceRatingConfig.STORY_SURVIVAL_MAX)

        // 4. Objective Performance (150 pts)
        val (objectivePts, objectiveDetail) = when {
            input.isProtectObjective -> {
                val allyHp = (input.protectedAllyHpPct ?: 0f).coerceIn(0f, 1f)
                val pts = when {
                    !input.protectedAllyAlive -> 0
                    allyHp >= 0.85f -> 150
                    allyHp >= 0.65f -> 130
                    allyHp >= 0.45f -> 105
                    allyHp >= 0.25f -> 80
                    else -> 55
                }
                pts to "Protected Ally HP: ${(allyHp * 100).roundToInt()}%"
            }
            input.isRescueObjective -> {
                val ratio = (input.rescuedCiviliansRatio ?: 1f).coerceIn(0f, 1f)
                val speedFactor = if (input.turnsTaken <= input.targetTurns + 1) 1.0f else 0.85f
                val pts = (150f * ratio * speedFactor).roundToInt().coerceIn(0, PerformanceRatingConfig.STORY_OBJECTIVE_MAX)
                pts to "Civilians Evacuated (${(ratio * 100).roundToInt()}%)"
            }
            else -> {
                val baseObj = if (input.survivingAllies == safeTotalAllies) 150 else 120
                baseObj.coerceIn(0, PerformanceRatingConfig.STORY_OBJECTIVE_MAX) to "Primary Mission Objective Secured"
            }
        }

        // 5. Battle Efficiency (100 pts) — turn count vs target turns + anti-stall penalty
        val safeTarget = input.targetTurns.coerceAtLeast(2)
        val overTurns = (input.turnsTaken - safeTarget).coerceAtLeast(0)
        val stallPenalty = (input.zeroDamageTurns - 1).coerceAtLeast(0) * 14
        if (stallPenalty > 0) {
            antiExploitNotes += "Stalling / idle-turn decay (-$stallPenalty pts)"
        }
        val efficiencyPts = (100 - overTurns * 14 - stallPenalty)
            .coerceIn(0, PerformanceRatingConfig.STORY_EFFICIENCY_MAX)

        // 6. Bonus Performance (100 pts) — clean execution bonuses, strictly capped at 100
        var rawBonus = 0
        val bonusParts = mutableListOf<String>()
        if (input.survivingAllies == safeTotalAllies) {
            rawBonus += 40
            bonusParts += "No KO"
        }
        if (input.avgAllyHpPct >= 0.75f && input.consecutiveHealOrGuardTurns <= 2) {
            rawBonus += 25
            bonusParts += "High Integrity"
        }
        if (input.unitedOrZordUsed) {
            rawBonus += 20
            bonusParts += "United/Zord Finish"
        }
        if (input.modeChangeUsed) {
            rawBonus += 20
            bonusParts += "Mode Change"
        }
        if (input.turnsTaken <= safeTarget) {
            rawBonus += 20
            bonusParts += "Fast Clear"
        }
        val bonusPts = rawBonus.coerceIn(0, PerformanceRatingConfig.STORY_BONUS_MAX)

        val totalScore = (completionPts + combatPts + survivalPts + objectivePts + efficiencyPts + bonusPts)
            .coerceIn(0, PerformanceRatingConfig.MAX_SCORE)
        val stars = table.evaluateStars(totalScore, victory = true)
        val nextThreshold = table.nextThresholdFor(stars)
        val ptsToNext = nextThreshold?.let { (it - totalScore).coerceAtLeast(0) } ?: 0

        val categories = listOf(
            PerformanceCategoryScore("completion", "Completion", completionPts, PerformanceRatingConfig.STORY_COMPLETION_MAX, "Victory secured"),
            PerformanceCategoryScore("combat", "Combat Performance", combatPts, PerformanceRatingConfig.STORY_COMBAT_MAX, "Damage & tactical execution"),
            PerformanceCategoryScore("survival", "Team Survival", survivalPts, PerformanceRatingConfig.STORY_SURVIVAL_MAX, "${input.survivingAllies}/$safeTotalAllies alive • ${(hpRatio * 100).roundToInt()}% HP"),
            PerformanceCategoryScore("objective", "Objective Performance", objectivePts, PerformanceRatingConfig.STORY_OBJECTIVE_MAX, objectiveDetail),
            PerformanceCategoryScore("efficiency", "Battle Efficiency", efficiencyPts, PerformanceRatingConfig.STORY_EFFICIENCY_MAX, "Cleared in ${input.turnsTaken} turns (Par $safeTarget)"),
            PerformanceCategoryScore("bonus", "Bonus Performance", bonusPts, PerformanceRatingConfig.STORY_BONUS_MAX, bonusParts.ifEmpty { listOf("Standard Clear") }.joinToString(" • ")),
        )

        return PerformanceBreakdown(
            activityType = input.activityType,
            difficultyKey = input.difficulty.id.lowercase(),
            totalScore = totalScore,
            stars = stars,
            categories = categories,
            antiExploitNotes = antiExploitNotes,
            nextStarThreshold = nextThreshold,
            pointsToNextStar = ptsToNext,
            summaryLabel = "${PerformanceRatingConfig.starLabel(stars)} • $totalScore / 1000",
        )
    }

    /**
     * Expedition-specific 5-Star Scoring Profile under the shared rating framework.
     * Replaces letter grades (S..D) as the primary completion rating while keeping timed deployment,
     * Ranger-Zord partnerships, and Expedition Gem scaling intact.
     */
    fun evaluateExpedition(input: ExpeditionScoringInput): PerformanceBreakdown {
        val ratio = input.performanceRatio.coerceAtLeast(0f)
        // 1. Deployment Power & Readiness (500 pts)
        val powerPts = when {
            ratio >= 1.35f -> 500
            ratio >= 1.10f -> (420 + ((ratio - 1.10f) / 0.25f) * 80f).roundToInt()
            ratio >= 0.85f -> (310 + ((ratio - 0.85f) / 0.25f) * 110f).roundToInt()
            ratio >= 0.55f -> (190 + ((ratio - 0.55f) / 0.30f) * 120f).roundToInt()
            else -> (ratio / 0.55f * 190f).roundToInt()
        }.coerceIn(0, 500)

        // 2. Zord Support & Partnership Synergy (220 pts)
        val partnershipPts = when {
            input.partnershipActive -> 220
            input.zordDeployed -> 130
            else -> 40
        }

        // 3. Squad Readiness vs Recommended Level (160 pts)
        val levelDelta = input.rangerLevel - input.recommendedLevel
        val readinessPts = when {
            levelDelta >= 5 -> 160
            levelDelta >= 0 -> 130 + levelDelta * 6
            levelDelta >= -5 -> 80 + (levelDelta + 5) * 10
            else -> 45
        }.coerceIn(0, 160)

        // 4. Tactical Bonus & Overclock Margin (120 pts)
        val marginPts = when {
            ratio >= 1.45f -> 120
            ratio >= 1.25f -> 95
            ratio >= 1.00f -> 70
            ratio >= 0.75f -> 40
            else -> 15
        }

        val totalScore = (powerPts + partnershipPts + readinessPts + marginPts).coerceIn(0, 1000)
        val table = PerformanceRatingConfig.expeditionThresholds
        val stars = table.evaluateStars(totalScore, victory = true)
        val nextThreshold = table.nextThresholdFor(stars)
        val ptsToNext = nextThreshold?.let { (it - totalScore).coerceAtLeast(0) } ?: 0

        val categories = listOf(
            PerformanceCategoryScore("power", "Squad Power vs Target", powerPts, 500, "${(ratio * 100).roundToInt()}% target power"),
            PerformanceCategoryScore(
                "synergy",
                "Zord & Partnership",
                partnershipPts,
                220,
                when {
                    input.partnershipActive -> "Canonical Partnership Active"
                    input.zordDeployed -> "Zord Deployed"
                    else -> "Ranger Solo Patrol"
                },
            ),
            PerformanceCategoryScore("readiness", "Ranger Readiness", readinessPts, 160, "Lv.${input.rangerLevel} vs Rec Lv.${input.recommendedLevel}"),
            PerformanceCategoryScore("margin", "Expedition Efficiency", marginPts, 120, "${input.difficulty.label} tier pacing"),
        )

        return PerformanceBreakdown(
            activityType = ActivityRatingType.EXPEDITION,
            difficultyKey = input.difficulty.key,
            totalScore = totalScore,
            stars = stars,
            categories = categories,
            nextStarThreshold = nextThreshold,
            pointsToNextStar = ptsToNext,
            summaryLabel = "${stars}★ EXPEDITION • $totalScore / 1000",
        )
    }

    /**
     * Merges a newly achieved score/star count into an existing record map without ever
     * reducing the player's best recorded stars or score.
     */
    fun mergeBestRecord(
        existingBestStars: Map<String, Long>,
        existingBestScores: Map<String, Long>,
        recordKey: String,
        earnedStars: Int,
        earnedScore: Int,
    ): Pair<Map<String, Long>, Map<String, Long>> {
        val prevStars = (existingBestStars[recordKey] ?: 0L).toInt()
        val prevScore = (existingBestScores[recordKey] ?: 0L).toInt()
        val nextStars = maxOf(prevStars, earnedStars.coerceIn(0, PerformanceRatingConfig.MAX_STARS)).toLong()
        val nextScore = maxOf(prevScore, earnedScore.coerceIn(0, PerformanceRatingConfig.MAX_SCORE)).toLong()
        return (existingBestStars + (recordKey to nextStars)) to (existingBestScores + (recordKey to nextScore))
    }
}
