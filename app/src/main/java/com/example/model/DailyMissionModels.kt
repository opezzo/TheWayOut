package com.example.model

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

enum class DailyMissionCategory(
    val progressKey: String,
    val badgeLabel: String,
) {
    CAMPAIGN_WIN("campaign_wins", "CAMPAIGN"),
    THREE_STAR_WIN("three_star_wins", "MASTERY"),
    BOSS_CLEAR("boss_clears", "BOSS OPS"),
    HANGAR_ACTION("hangar_actions", "ARMORY"),
    PVP_MATCH("pvp_matches", "ARENA"),
    CLAN_ACTION("clan_actions", "CLAN OPS"),
}

data class DailyMissionDef(
    val id: String,
    val title: String,
    val description: String,
    val category: DailyMissionCategory,
    val targetCount: Int,
    val passXpReward: Int,
    val upgradeCoresReward: Int,
    val zordAlloysReward: Int,
    val powerCoinsReward: Int,
    val supplyKeysReward: Int = 0,
)

data class DailyMissionStatus(
    val mission: DailyMissionDef,
    val currentCount: Int,
    val targetCount: Int,
    val progressFraction: Float,
    val isCompleted: Boolean,
    val isClaimed: Boolean,
    val isClaimable: Boolean,
)

data class DailyBonusCrateDef(
    val id: String = "daily_bonus_crate",
    val title: String = "Command Daily Bonus Crate",
    val requiredClaims: Int = 3,
    val passXpReward: Int = 250,
    val upgradeCoresReward: Int = 5,
    val zordAlloysReward: Int = 4,
    val powerCoinsReward: Int = 400,
    val supplyKeysReward: Int = 1,
)

data class DailyBonusCrateStatus(
    val crate: DailyBonusCrateDef,
    val claimedMissionsCount: Int,
    val requiredClaims: Int,
    val progressFraction: Float,
    val isUnlocked: Boolean,
    val isClaimed: Boolean,
    val isClaimable: Boolean,
)

object DailyMissionCatalog {

    val bonusCrate: DailyBonusCrateDef = DailyBonusCrateDef()

    // Slot 0: Campaign Combat Rotation
    private val combatPool: List<DailyMissionDef> = listOf(
        DailyMissionDef(
            id = "dm_angel_grove_patrol",
            title = "Angel Grove Patrol",
            description = "Win 2 Campaign missions on the Morphin Grid World Map.",
            category = DailyMissionCategory.CAMPAIGN_WIN,
            targetCount = 2,
            passXpReward = 120,
            upgradeCoresReward = 3,
            zordAlloysReward = 2,
            powerCoinsReward = 220,
        ),
        DailyMissionDef(
            id = "dm_sector_sweep",
            title = "Morphin Sector Sweep",
            description = "Clear 3 Campaign stages across any unlocked chapter.",
            category = DailyMissionCategory.CAMPAIGN_WIN,
            targetCount = 3,
            passXpReward = 150,
            upgradeCoresReward = 4,
            zordAlloysReward = 2,
            powerCoinsReward = 280,
        ),
        DailyMissionDef(
            id = "dm_grid_vanguard",
            title = "Grid Vanguard Strike",
            description = "Secure 1 Campaign victory to keep Rita's forces at bay.",
            category = DailyMissionCategory.CAMPAIGN_WIN,
            targetCount = 1,
            passXpReward = 95,
            upgradeCoresReward = 2,
            zordAlloysReward = 2,
            powerCoinsReward = 180,
        ),
    )

    // Slot 1: Mastery & Boss Rotation
    private val masteryPool: List<DailyMissionDef> = listOf(
        DailyMissionDef(
            id = "dm_flawless_form",
            title = "Flawless Morphin Form",
            description = "Achieve a 3-Star rating on any Campaign mission.",
            category = DailyMissionCategory.THREE_STAR_WIN,
            targetCount = 1,
            passXpReward = 140,
            upgradeCoresReward = 4,
            zordAlloysReward = 3,
            powerCoinsReward = 260,
        ),
        DailyMissionDef(
            id = "dm_titan_breaker",
            title = "Boss & Titan Breaker",
            description = "Defeat a Campaign Boss or Giant Titan stage.",
            category = DailyMissionCategory.BOSS_CLEAR,
            targetCount = 1,
            passXpReward = 165,
            upgradeCoresReward = 3,
            zordAlloysReward = 4,
            powerCoinsReward = 300,
        ),
        DailyMissionDef(
            id = "dm_precision_command",
            title = "Precision Command",
            description = "Earn 3-Star mastery on 2 Campaign stages today.",
            category = DailyMissionCategory.THREE_STAR_WIN,
            targetCount = 2,
            passXpReward = 180,
            upgradeCoresReward = 5,
            zordAlloysReward = 3,
            powerCoinsReward = 340,
        ),
    )

    // Slot 2: Hangar / Armory Upgrade Rotation
    private val hangarPool: List<DailyMissionDef> = listOf(
        DailyMissionDef(
            id = "dm_hangar_tuneup",
            title = "Hangar Tune-Up",
            description = "Train a Ranger, upgrade Morpher Gear/Zord, or open a Supply Pod.",
            category = DailyMissionCategory.HANGAR_ACTION,
            targetCount = 1,
            passXpReward = 100,
            upgradeCoresReward = 3,
            zordAlloysReward = 2,
            powerCoinsReward = 200,
        ),
        DailyMissionDef(
            id = "dm_armory_overclock",
            title = "Armory Overclock",
            description = "Perform 2 Ranger/Zord upgrades or Supply Pod deployments.",
            category = DailyMissionCategory.HANGAR_ACTION,
            targetCount = 2,
            passXpReward = 135,
            upgradeCoresReward = 4,
            zordAlloysReward = 3,
            powerCoinsReward = 250,
        ),
    )

    // Slot 3: Event / Clan Operations Rotation
    private val competitivePool: List<DailyMissionDef> = listOf(
        DailyMissionDef(
            id = "dm_event_sortie",
            title = "Event & Grid Sortie",
            description = "Win 1 Character Event, Special Ops, or Campaign battle.",
            category = DailyMissionCategory.CAMPAIGN_WIN,
            targetCount = 1,
            passXpReward = 130,
            upgradeCoresReward = 3,
            zordAlloysReward = 3,
            powerCoinsReward = 240,
            supplyKeysReward = 1,
        ),
        DailyMissionDef(
            id = "dm_clan_zord_relay",
            title = "Clan Zord Relay",
            description = "Contribute to your Clan Zord or strike the Clan Raid Boss.",
            category = DailyMissionCategory.CLAN_ACTION,
            targetCount = 1,
            passXpReward = 135,
            upgradeCoresReward = 3,
            zordAlloysReward = 4,
            powerCoinsReward = 240,
        ),
    )

    val allPossibleMissions: List<DailyMissionDef> =
        combatPool + masteryPool + hangarPool + competitivePool

    fun currentUtcDateKey(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.timeInMillis = nowMillis
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    fun formatTimeUntilUtcReset(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.timeInMillis = nowMillis
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.DAY_OF_MONTH, 1)
        val diffMs = (cal.timeInMillis - nowMillis).coerceAtLeast(0L)
        val totalMinutes = diffMs / 60_000L
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        return String.format(Locale.US, "%02dh %02dm", hours, minutes)
    }

    /**
     * Deterministically selects 4 diverse rotating daily challenges for [dateKey] (YYYY-MM-DD),
     * ensuring each day offers a fresh mix of Campaign, Mastery/Boss, Hangar, and Arena/Clan ops.
     */
    fun missionsForDate(dateKey: String): List<DailyMissionDef> {
        val dayOrdinal = dateOrdinal(dateKey)
        return listOf(
            combatPool[abs(dayOrdinal) % combatPool.size],
            masteryPool[abs(dayOrdinal + 1) % masteryPool.size],
            hangarPool[abs(dayOrdinal) % hangarPool.size],
            competitivePool[abs(dayOrdinal) % competitivePool.size],
        )
    }

    fun findMissionForDate(dateKey: String, missionId: String): DailyMissionDef? =
        missionsForDate(dateKey).find { it.id == missionId }

    fun evaluateDailyMissions(
        profile: PlayerProfile,
        dateKey: String = currentUtcDateKey(),
    ): List<DailyMissionStatus> {
        val activeProgress = if (profile.dailyResetKey == dateKey) profile.dailyProgress else emptyMap()
        val claimedIds = if (profile.dailyResetKey == dateKey) profile.claimedDailyMissionIds else emptyList()

        return missionsForDate(dateKey).map { def ->
            val rawCount = (activeProgress[def.category.progressKey] ?: 0L).toInt().coerceAtLeast(0)
            val clamped = rawCount.coerceAtMost(def.targetCount)
            val isCompleted = rawCount >= def.targetCount
            val isClaimed = def.id in claimedIds
            DailyMissionStatus(
                mission = def,
                currentCount = clamped,
                targetCount = def.targetCount,
                progressFraction = (clamped.toFloat() / def.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f),
                isCompleted = isCompleted,
                isClaimed = isClaimed,
                isClaimable = isCompleted && !isClaimed,
            )
        }
    }

    fun evaluateBonusCrate(
        profile: PlayerProfile,
        dateKey: String = currentUtcDateKey(),
    ): DailyBonusCrateStatus {
        val claimedIds = if (profile.dailyResetKey == dateKey) profile.claimedDailyMissionIds else emptyList()
        val todaysMissionIds = missionsForDate(dateKey).map { it.id }.toSet()
        val claimedMissionsCount = claimedIds.count { it in todaysMissionIds }
        val isUnlocked = claimedMissionsCount >= bonusCrate.requiredClaims
        val isClaimed = bonusCrate.id in claimedIds
        return DailyBonusCrateStatus(
            crate = bonusCrate,
            claimedMissionsCount = claimedMissionsCount.coerceAtMost(bonusCrate.requiredClaims),
            requiredClaims = bonusCrate.requiredClaims,
            progressFraction = (claimedMissionsCount.toFloat() / bonusCrate.requiredClaims).coerceIn(0f, 1f),
            isUnlocked = isUnlocked,
            isClaimed = isClaimed,
            isClaimable = isUnlocked && !isClaimed,
        )
    }

    private fun dateOrdinal(dateKey: String): Int {
        val parts = dateKey.split("-")
        if (parts.size == 3) {
            val y = parts[0].toIntOrNull()
            val m = parts[1].toIntOrNull()
            val d = parts[2].toIntOrNull()
            if (y != null && m != null && d != null) {
                return y * 372 + m * 31 + d
            }
        }
        return abs(dateKey.hashCode())
    }
}
