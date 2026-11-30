package com.example.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

enum class LeaderboardScope(val label: String) {
    GLOBAL("Global"),
    FRIENDS("Friends Only"),
}

enum class LeaderboardCategory(
    val key: String,
    val label: String,
    val shortLabel: String,
    val metricUnit: String,
    val accentColor: Color,
) {
    HIGHEST_TOWER_FLOOR(
        key = "highestTowerFloor",
        label = "Highest Tower Floor",
        shortLabel = "Tower Floor",
        metricUnit = "FL",
        accentColor = ShadowViolet,
    ),
    BATTLE_TOWER_SCORE(
        key = "battleTowerScore",
        label = "Battle Tower Score",
        shortLabel = "Tower Score",
        metricUnit = "PTS",
        accentColor = MorphinGold,
    ),
    BOSS_CHALLENGE(
        key = "bossChallengeScore",
        label = "Boss Challenges",
        shortLabel = "Bosses",
        metricUnit = "PTS",
        accentColor = RangerCrimson,
    ),
    RANGER_COMBAT(
        key = "rangerCombatPower",
        label = "Ranger Combat Power",
        shortLabel = "Combat",
        metricUnit = "PWR",
        accentColor = DragonEmerald,
    ),
    SEASONAL_RANKINGS(
        key = "seasonalRankScore",
        label = "Seasonal Rankings",
        shortLabel = "Season",
        metricUnit = "XP",
        accentColor = CyberCyan,
    ),
}

/**
 * Authoritative Firestore & Offline leaderboard projection document (`/leaderboard_entries/{userId}`).
 * Deliberately contains ZERO PII (only game callsign, cosmetics, and gameplay metrics).
 */
@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val callsign: String = "Ranger",
    val equippedTitleId: String = "title_rookie",
    val equippedPlateId: String = "plate_command_steel",
    val equippedInsigniaId: String = "",
    val favoriteRangerId: String = "mmpr_red",
    val highestTowerFloor: Long = 0L,
    val battleTowerScore: Long = 0L,
    val bossChallengeScore: Long = 0L,
    val rangerCombatPower: Long = 0L,
    val seasonalRankScore: Long = 0L,
    val leaderboardVisible: Boolean = true,
    val updatedAtMs: Long = 0L,
) {
    fun scoreFor(category: LeaderboardCategory): Long = when (category) {
        LeaderboardCategory.HIGHEST_TOWER_FLOOR -> highestTowerFloor
        LeaderboardCategory.BATTLE_TOWER_SCORE -> battleTowerScore
        LeaderboardCategory.BOSS_CHALLENGE -> bossChallengeScore
        LeaderboardCategory.RANGER_COMBAT -> rangerCombatPower
        LeaderboardCategory.SEASONAL_RANKINGS -> seasonalRankScore
    }

    fun sanitized(): LeaderboardEntry = copy(
        callsign = callsign.trim().ifBlank { "Ranger" }.take(28),
        highestTowerFloor = highestTowerFloor.coerceIn(0L, 250L),
        battleTowerScore = battleTowerScore.coerceAtLeast(0L),
        bossChallengeScore = bossChallengeScore.coerceAtLeast(0L),
        rangerCombatPower = rangerCombatPower.coerceAtLeast(0L),
        seasonalRankScore = seasonalRankScore.coerceAtLeast(0L),
    )

    fun toWriteMap(): Map<String, Any> {
        val clean = sanitized()
        return mapOf(
            "userId" to clean.userId,
            "callsign" to clean.callsign,
            "equippedTitleId" to clean.equippedTitleId,
            "equippedPlateId" to clean.equippedPlateId,
            "equippedInsigniaId" to clean.equippedInsigniaId,
            "favoriteRangerId" to clean.favoriteRangerId,
            "highestTowerFloor" to clean.highestTowerFloor,
            "battleTowerScore" to clean.battleTowerScore,
            "bossChallengeScore" to clean.bossChallengeScore,
            "rangerCombatPower" to clean.rangerCombatPower,
            "seasonalRankScore" to clean.seasonalRankScore,
            "leaderboardVisible" to clean.leaderboardVisible,
            "updatedAtMs" to clean.updatedAtMs,
            "updatedAt" to FieldValue.serverTimestamp(),
        )
    }
}

data class LeaderboardRewardTier(
    val minRank: Int,
    val maxRank: Int,
    val badgeTitle: String,
    val rewardDescription: String,
    val cosmeticUnlockId: String,
)

object LeaderboardValidator {

    val cosmeticRewards: List<LeaderboardRewardTier> = listOf(
        LeaderboardRewardTier(
            minRank = 1,
            maxRank = 3,
            badgeTitle = "Grid Apex Champion",
            rewardDescription = "Grand Command Crown Title + Apex Holographic Border",
            cosmeticUnlockId = "plate_grid_apex_champion",
        ),
        LeaderboardRewardTier(
            minRank = 4,
            maxRank = 20,
            badgeTitle = "Command Vanguard",
            rewardDescription = "Vanguard Emerald Title + Veteran Plate Trim",
            cosmeticUnlockId = "title_grid_vanguard",
        ),
        LeaderboardRewardTier(
            minRank = 21,
            maxRank = 100,
            badgeTitle = "Morphin Contender",
            rewardDescription = "Ranked Contender Badge",
            cosmeticUnlockId = "title_morphin_contender",
        ),
    )

    /**
     * Validates a candidate friend UID/callsign code before adding it to `profile.friendUids`.
     */
    fun validateFriendAddition(
        currentUserId: String,
        existingFriends: List<String>,
        candidateUid: String,
    ): Result<String> {
        val cleaned = candidateUid.trim()
        if (cleaned.length < 4 || cleaned.length > 64 || cleaned.contains(" ")) {
            return Result.failure(IllegalArgumentException("Enter a valid Commander UID (4–64 characters, no spaces)."))
        }
        if (cleaned == currentUserId) {
            return Result.failure(IllegalArgumentException("You cannot add your own Commander UID as a friend."))
        }
        if (cleaned in existingFriends) {
            return Result.failure(IllegalArgumentException("Commander $cleaned is already on your Friends list."))
        }
        if (existingFriends.size >= 50) {
            return Result.failure(IllegalArgumentException("Friends list capacity (50) reached."))
        }
        return Result.success(cleaned)
    }

    /**
     * Computes authentic [LeaderboardEntry] metrics purely from the player's actual saved state.
     */
    fun buildPlayerEntry(
        profile: PlayerProfile,
        rangers: List<OwnedRanger>,
    ): LeaderboardEntry {
        val stdHighest = BattleTowerCatalog.snapshotFor(profile, BattleTowerId.STANDARD).highestFloor
        val advHighest = BattleTowerCatalog.snapshotFor(profile, BattleTowerId.ADVANCED).highestFloor
        val expHighest = BattleTowerCatalog.snapshotFor(profile, BattleTowerId.EXPERT_LORD_ZEDD).highestFloor
        val bestFloor = maxOf(stdHighest, advHighest, expHighest).toLong()

        val towerScore = BattleTowerCatalog.computeBattleTowerScore(profile)
        val bossScore = profile.totalBattlesWon * 120L +
            (profile.combatStats["bosses_defeated"] ?: 0L) * 450L +
            (profile.combatStats["zord_battles_won"] ?: 0L) * 320L

        val squadPower = profile.squadIds.sumOf { id ->
            val def = GameCatalog.getRanger(id) ?: return@sumOf 0
            val owned = rangers.find { it.rangerId == id }
            GameCatalog.computeRangerPower(def, owned)
        }.toLong()

        val seasonXpScore = BattlePassCatalog.totalSeasonalXpAcrossAllPasses(profile)

        return LeaderboardEntry(
            id = profile.userId,
            userId = profile.userId,
            callsign = profile.callsign.ifBlank { "Ranger" },
            equippedTitleId = profile.equippedTitleId,
            equippedPlateId = profile.equippedPlateId,
            equippedInsigniaId = profile.equippedInsigniaId,
            favoriteRangerId = profile.favoriteRangerId.ifBlank { "mmpr_red" },
            highestTowerFloor = bestFloor,
            battleTowerScore = towerScore,
            bossChallengeScore = bossScore,
            rangerCombatPower = squadPower,
            seasonalRankScore = seasonXpScore,
            leaderboardVisible = profile.leaderboardOptIn,
            updatedAtMs = System.currentTimeMillis(),
        ).sanitized()
    }

    /**
     * Filters and deterministically sorts real entries (no fake/generated entries ever inserted).
     */
    fun rankEntries(
        rawEntries: List<LeaderboardEntry>,
        currentUserId: String,
        friendUids: List<String>,
        scope: LeaderboardScope,
        category: LeaderboardCategory,
    ): List<LeaderboardEntry> {
        val friendSet = friendUids.toSet()
        return rawEntries
            .distinctBy { it.userId }
            .filter { entry ->
                entry.userId.isNotBlank() &&
                    (entry.leaderboardVisible || entry.userId == currentUserId) &&
                    when (scope) {
                        LeaderboardScope.GLOBAL -> true
                        LeaderboardScope.FRIENDS -> entry.userId == currentUserId || entry.userId in friendSet
                    }
            }
            .map { it.sanitized() }
            .sortedWith(
                compareByDescending<LeaderboardEntry> { it.scoreFor(category) }
                    .thenBy { it.callsign.lowercase() }
                    .thenBy { it.userId },
            )
    }
}
