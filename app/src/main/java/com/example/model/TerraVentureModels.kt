package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet

enum class PairingStatus {
    CONFIRMED,
    PROPOSED,
}

enum class MasterId(
    val id: String,
    val masterName: String,
    val title: String,
    val environmentName: String,
    val seasonName: String,
    val themeAccent: Color,
    val secondaryAccent: Color,
    val philosophy: String,
    val specialization: String,
    val proposedRangerName: String,
    val proposedRangerId: String,
    val proposedZordName: String,
    val proposedZordId: String,
    val pairingStatus: PairingStatus,
) {
    ZORDON(
        id = "master_zordon",
        masterName = "Zordon",
        title = "Sage of Eltar",
        environmentName = "Command Center Eltar Spire",
        seasonName = "Mighty Morphin / In Space",
        themeAccent = CyberCyan,
        secondaryAccent = MorphinGold,
        philosophy = "The Grid connects all life. Unity and tactical synergy triumph over isolated strength.",
        specialization = "Squad Synergy & Grid Resonance",
        proposedRangerName = "Phantom Ranger",
        proposedRangerId = "ranger_phantom",
        proposedZordName = "Artillatron",
        proposedZordId = "zord_artillatron",
        pairingStatus = PairingStatus.PROPOSED,
    ),
    GOSEI(
        id = "master_gosei",
        masterName = "Gosei",
        title = "Guardian of the Earth",
        environmentName = "Temple of the Guardians",
        seasonName = "Megaforce",
        themeAccent = MorphinGold,
        secondaryAccent = DragonEmerald,
        philosophy = "The elements of Earth defend the righteous. Channel nature's enduring bastion.",
        specialization = "Elemental Power & Earth Fortitude",
        proposedRangerName = "Gosei Knight",
        proposedRangerId = "ranger_gosei_knight",
        proposedZordName = "Groundion",
        proposedZordId = "zord_groundion",
        pairingStatus = PairingStatus.PROPOSED,
    ),
    PRINCESS_SHAYLA(
        id = "master_shayla",
        masterName = "Princess Shayla",
        title = "Animarium High Priestess",
        environmentName = "Animarium Sacred Spring",
        seasonName = "Wild Force",
        themeAccent = DragonEmerald,
        secondaryAccent = CyberCyan,
        philosophy = "Listen to the primal heartbeat of the Wild Zords; nature's harmony guides the warrior.",
        specialization = "Wild Spirit & Zord Symbiosis",
        proposedRangerName = "Lunar Wolf Ranger (Merrick)",
        proposedRangerId = "ranger_lunar_wolf",
        proposedZordName = "Predazord",
        proposedZordId = "zord_predazord",
        pairingStatus = PairingStatus.PROPOSED,
    ),
    MASTER_KAKU(
        id = "master_kaku",
        masterName = "Master Kaku",
        title = "Grandmaster of Qi",
        environmentName = "Lotus Martial Dojo",
        seasonName = "Mighty Morphin S2 / Dairanger",
        themeAccent = Color(0xFF0D5C3A), // Tor Emerald Green
        secondaryAccent = Color(0xFFE5A93C), // Champagne Gold
        philosophy = "True strength flows like water, roots like stone, and shields the innocent with unbreakable Qi.",
        specialization = "Heavenly Qi, Turtle Defense & Deflection",
        proposedRangerName = "Original Turtle Ranger",
        proposedRangerId = "ranger_turtle",
        proposedZordName = "Tor the Shuttle Zord",
        proposedZordId = "zord_tor_shuttle",
        pairingStatus = PairingStatus.CONFIRMED,
    ),
    CAPTAIN_MITCHELL(
        id = "master_mitchell",
        masterName = "Captain Mitchell",
        title = "Lightspeed Rescue Commander",
        environmentName = "Mariner Bay Aquabase",
        seasonName = "Lightspeed Rescue",
        themeAccent = RangerCrimson,
        secondaryAccent = MorphinGold,
        philosophy = "Courage under pressure. Precision engineering, disciplined rescue, and unwavering duty.",
        specialization = "Tactical Resilience & Overdrive Systems",
        proposedRangerName = "Titanium Ranger (Ryan Mitchell)",
        proposedRangerId = "ranger_titanium",
        proposedZordName = "Max Solarzord",
        proposedZordId = "zord_max_solarzord",
        pairingStatus = PairingStatus.CONFIRMED,
    ),
    DIMITRIA(
        id = "master_dimitria",
        masterName = "Dimitria",
        title = "Oracle of Inquiris",
        environmentName = "Chamber of Questions",
        seasonName = "Turbo",
        themeAccent = ShadowViolet,
        secondaryAccent = CyberCyan,
        philosophy = "Ask the right question, and the path unfolds. Clarity of spirit elevates the mind.",
        specialization = "Clarity of Purpose & Energy Efficiency",
        proposedRangerName = "Solaris Knight (Daggeron)",
        proposedRangerId = "mystic_gold",
        proposedZordName = "Solar Streak Megazord",
        proposedZordId = "zord_solaris_titan",
        pairingStatus = PairingStatus.PROPOSED,
    );

    val environmentTheme: String get() = environmentName
    val accentColor: Color get() = themeAccent
    val roomTitle: String get() = environmentName
    val philosophyTitle: String get() = specialization
    val philosophyDescription: String get() = philosophy
    val pairingRangerTitle: String get() = proposedRangerName
    val pairingZordTitle: String get() = proposedZordName
    val roomGradientStart: Color get() = themeAccent.copy(alpha = 0.35f)
    val roomGradientEnd: Color get() = ObsidianVoid

    fun matchesId(candidate: String): Boolean {
        if (candidate.isBlank()) return false
        if (candidate == id) return true
        return when (this) {
            ZORDON -> candidate == "zordon"
            GOSEI -> candidate == "gosei"
            PRINCESS_SHAYLA -> candidate == "princess_shayla" || candidate == "shayla"
            MASTER_KAKU -> candidate == "kaku"
            CAPTAIN_MITCHELL -> candidate == "captain_mitchell" || candidate == "mitchell"
            DIMITRIA -> candidate == "dimitria"
        }
    }

    companion object {
        fun fromId(id: String): MasterId = entries.firstOrNull { it.matchesId(id) } ?: ZORDON
        fun fromIdOrNull(id: String): MasterId? = entries.firstOrNull { it.matchesId(id) }
    }
}

enum class MasterRewardCategory(val label: String) {
    TITLE("Player Title"),
    WEAPON("Alternate Weapon"),
    MASTERED_WEAPON("Mastered Weapon"),
    COSMETIC("Exclusive Finish"),
    MASTER_VFX("Master Cosmetic VFX"),
    INSIGNIA("Master Insignia"),
    EXCLUSIVE_ZORD("Exclusive Zord"),
    EXCLUSIVE_RANGER("Exclusive Ranger"),
    RESOURCE_CACHE("Milestone Resource Pack"),
    LEGACY("Master Legacy Capstone"),
}

enum class MasterChallengeCadence(
    val label: String,
    val badgeLabel: String,
    val resetHint: String,
) {
    DAILY("Daily", "DAILY", "Resets every day"),
    WEEKLY("Weekly", "WEEKLY", "Resets every week"),
    PERMANENT("Permanent", "PERMANENT", "One-time legacy trial"),
}

data class MasterChallengeDef(
    val id: String,
    val masterId: MasterId,
    val title: String,
    val description: String,
    val targetCount: Int,
    val xpAward: Long,
    val theme: String,
    val cadence: MasterChallengeCadence = MasterChallengeCadence.PERMANENT,
    val rewardCoins: Long = 350L,
    val rewardCrystals: Long = 20L,
    val rewardUpgradeCores: Long = 2L,
    val rewardColorCrystalAmount: Long = 6L,
    val evaluateProgress: (PlayerProfile) -> Int,
)

data class MasterFocusNodeDef(
    val id: String,
    val masterId: MasterId,
    val branchIndex: Int, // 0, 1, or 2
    val tier: Int, // 1 (Novice Lv.1), 2 (Adept Lv.40), 3 (Signature Lv.60), 4 (Grandmaster Lv.80)
    val title: String,
    val passiveDescription: String,
    val statSummary: String,
    val isSignature: Boolean = false,
    val isGrandmaster: Boolean = tier >= 4,
    val requiredLevel: Int = requiredLevelForTier(tier),
) {
    val name: String get() = title
    val description: String get() = passiveDescription

    companion object {
        fun requiredLevelForTier(tier: Int): Int = when (tier) {
            1 -> 1
            2 -> 40
            3 -> 60
            else -> 80
        }
    }
}

data class MasterFocusBranchDef(
    val branchIndex: Int,
    val title: String,
    val philosophy: String,
    val nodes: List<MasterFocusNodeDef>,
) {
    val id: String get() = "branch_$branchIndex"
    val branchName: String get() = title
    val description: String get() = philosophy
}

data class MasterRewardItemDef(
    val id: String,
    val masterId: MasterId,
    val requiredLevel: Int,
    val title: String,
    val subtitle: String,
    val category: MasterRewardCategory,
    val isExclusiveRanger: Boolean = false,
    val isExclusiveZord: Boolean = false,
    val isLegacy: Boolean = false,
    val targetId: String = "",
    val masteredWeaponId: String = "",
    val vfxCosmeticId: String = "",
    val powerCoins: Long = 0L,
    val morphinCrystals: Long = 0L,
    val gridCreds: Long = 0L,
    val crystalPackColor: GemColor? = null,
    val crystalPackTier: GemTier = GemTier.MEDIUM,
    val crystalPackAmount: Long = 0L,
    val upgradeCores: Long = 0L,
    val zordAlloys: Long = 0L,
    val supplyKeys: Long = 0L,
    val zordMaterials: Map<String, Long> = emptyMap(),
) {
    val description: String get() = subtitle
    val isMasteredWeapon: Boolean get() = category == MasterRewardCategory.MASTERED_WEAPON || masteredWeaponId.isNotBlank()
    val isMasterVfx: Boolean get() = category == MasterRewardCategory.MASTER_VFX || vfxCosmeticId.isNotBlank()
    val rewardCoins: Long get() = powerCoins
    val rewardCrystals: Long get() = morphinCrystals
    val rewardGridCreds: Long get() = gridCreds
    val rewardUpgradeCores: Long get() = upgradeCores
    val rewardZordAlloys: Long get() = zordAlloys
    val rewardSupplyKeys: Long get() = supplyKeys
    val rewardColorCrystalKey: String get() = crystalPackColor?.crystalKey(crystalPackTier).orEmpty()
    val rewardColorCrystalAmount: Long get() = crystalPackAmount
    val hasResourceBundle: Boolean
        get() = powerCoins > 0L || morphinCrystals > 0L || gridCreds > 0L ||
            crystalPackAmount > 0L || upgradeCores > 0L || zordAlloys > 0L ||
            supplyKeys > 0L || zordMaterials.isNotEmpty()
}

data class MasterProgressSnapshot(
    val master: MasterId,
    val level: Int,
    val currentXp: Long,
    val xpForNextLevel: Long,
    val progressFraction: Float,
    val completedChallengesCount: Int,
    val totalChallengesCount: Int,
    val completionPercent: Int,
    val isCommitted: Boolean,
    val isCompleted: Boolean,
    val canSwitchMaster: Boolean,
    val activeNodeId: String?,
    val completedDailyCount: Int = 0,
    val totalDailyCount: Int = 0,
    val completedWeeklyCount: Int = 0,
    val totalWeeklyCount: Int = 0,
) {
    val currentLevel: Int get() = level
    val is100PercentComplete: Boolean get() = isCompleted
    val isMaxLevel: Boolean get() = level >= TerraVentureCatalog.MAX_MASTER_LEVEL
    val currentLevelXp: Long get() = currentXp
    val totalXp: Long get() = currentXp + TerraVentureCatalog.cumulativeXpForLevel(level)
    val progressFractionToNextLevel: Float get() = progressFraction
    val passiveScaleMultiplier: Float get() = TerraVentureCatalog.passiveScaleMultiplier(level)
}

data class MasterXpGainOutcome(
    val masterId: String,
    val xpAdded: Long,
    val oldLevel: Int,
    val newLevel: Int,
    val remXp: Long,
    val leveledUp: Boolean,
    val completedNow: Boolean,
    val newLevelsMap: Map<String, Long>,
    val newXpMap: Map<String, Long>,
    val newCompletedIds: List<String>,
)

data class MasterCombatPassiveBonuses(
    val statModifiers: AdditiveStatModifiers = AdditiveStatModifiers.ZERO,
    val critBonusPct: Int = 0,
    val evasionBonusPct: Int = 0,
    val startEpBonus: Int = 0,
    val maxEpBonus: Int = 0,
    val epCostReduction: Int = 0,
    val armorPiercePct: Float = 0f,
    val comboDamageBonusPct: Float = 0f,
    val roundHpRegenPct: Float = 0f,
    val passiveScaleMultiplier: Float = 1.0f,
)

object TerraVentureCatalog {

    const val MAX_MASTER_LEVEL = 100
    const val XP_PER_LEVEL = 600L
    const val MASTER_OVERHAUL_RESET_VERSION = 2L
    const val FOCUS_TIER_1_LEVEL = 1
    const val FOCUS_TIER_2_LEVEL = 40
    const val FOCUS_TIER_3_LEVEL = 60
    const val FOCUS_TIER_4_LEVEL = 80

    val masters: List<MasterId> get() = MasterId.entries

    fun getMaster(id: String): MasterId = MasterId.fromId(id)

    /**
     * Progressive XP curve per level:
     * - Levels 1..20: 600 -> 980 XP (+20 XP per level)
     * - Levels 21..50: 1,005 -> 1,730 XP (+25 XP per level)
     * - Levels 51..80: 1,765 -> 2,780 XP (+35 XP per level)
     * - Levels 81..100: 2,830 -> 3,780 XP (+50 XP per level)
     */
    fun xpRequiredForLevel(level: Int): Long {
        val clamped = level.coerceIn(1, MAX_MASTER_LEVEL)
        return when {
            clamped <= 20 -> 600L + (clamped - 1).toLong() * 20L
            clamped <= 50 -> 980L + (clamped - 20).toLong() * 25L
            clamped <= 80 -> 1730L + (clamped - 50).toLong() * 35L
            else -> 2780L + (clamped - 80).toLong() * 50L
        }
    }

    fun cumulativeXpForLevel(level: Int): Long {
        val clamped = level.coerceIn(1, MAX_MASTER_LEVEL)
        var sum = 0L
        for (l in 1 until clamped) {
            sum += xpRequiredForLevel(l)
        }
        return sum
    }

    fun gemColorForMaster(master: MasterId): GemColor = when (master) {
        MasterId.MASTER_KAKU -> GemColor.GREEN
        MasterId.ZORDON -> GemColor.BLACK
        MasterId.GOSEI -> GemColor.YELLOW
        MasterId.PRINCESS_SHAYLA -> GemColor.GREEN
        MasterId.CAPTAIN_MITCHELL -> GemColor.RED
        MasterId.DIMITRIA -> GemColor.GOLD
    }

    fun uniqueVfxIdForMaster(master: MasterId): String = when (master) {
        MasterId.ZORDON -> "vfx_master_zordon_eltar_resonance"
        MasterId.GOSEI -> "vfx_master_gosei_tectonic_prism"
        MasterId.PRINCESS_SHAYLA -> "vfx_master_shayla_animarium_bloom"
        MasterId.MASTER_KAKU -> "vfx_master_kaku_heavenly_qi_lotus"
        MasterId.CAPTAIN_MITCHELL -> "vfx_master_mitchell_lightspeed_siren"
        MasterId.DIMITRIA -> "vfx_master_dimitria_inquiris_aurora"
    }

    val allMasterVfxIds: Set<String> by lazy {
        MasterId.entries.map { uniqueVfxIdForMaster(it) }.toSet()
    }

    fun applyProgressionResetIfNeeded(profile: PlayerProfile): PlayerProfile {
        if (profile.masterProgressionResetVersion >= MASTER_OVERHAUL_RESET_VERSION) return profile
        val masteredIds = MasteredWeaponCatalog.allWeapons.map { it.id }.toSet()
        val masterRewardCosmeticIds = rewardsByMaster.values.flatten()
            .mapNotNull { it.targetId.takeIf { id -> id.isNotBlank() && !it.isExclusiveRanger && !it.isExclusiveZord } }
            .toSet() + allMasterVfxIds
        val activeMaster = MasterId.fromIdOrNull(profile.activeMasterId)
        val preservedActiveId = activeMaster?.id ?: ""
        return profile.copy(
            activeMasterId = preservedActiveId,
            committedMasterIds = if (preservedActiveId.isNotBlank()) listOf(preservedActiveId) else emptyList(),
            completedMasterIds = emptyList(),
            masterLevels = if (preservedActiveId.isNotBlank()) mapOf(preservedActiveId to 1L) else emptyMap(),
            masterXp = if (preservedActiveId.isNotBlank()) mapOf(preservedActiveId to 0L) else emptyMap(),
            completedMasterChallengeIds = emptyList(),
            activeMasterFocusNodes = emptyMap(),
            claimedMasterRewardIds = emptyList(),
            unlockedMachineWeaponIds = profile.unlockedMachineWeaponIds.filterNot { it in masteredIds },
            equippedMachineWeapons = profile.equippedMachineWeapons.filterValues { it !in masteredIds },
            unlockedCosmeticIds = profile.unlockedCosmeticIds.filterNot { it in masteredIds || it in masterRewardCosmeticIds },
            masterProgressionResetVersion = MASTER_OVERHAUL_RESET_VERSION,
        )
    }

    fun currentDailyKey(nowMs: Long = System.currentTimeMillis()): String {
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = nowMs
        }
        val year = cal.get(java.util.Calendar.YEAR)
        val month = cal.get(java.util.Calendar.MONTH) + 1
        val day = cal.get(java.util.Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(year, month, day)
    }

    fun currentWeeklyKey(nowMs: Long = System.currentTimeMillis()): String {
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            firstDayOfWeek = java.util.Calendar.MONDAY
            minimalDaysInFirstWeek = 4
            timeInMillis = nowMs
        }
        val year = cal.get(java.util.Calendar.YEAR)
        val week = cal.get(java.util.Calendar.WEEK_OF_YEAR)
        return "%04d-W%02d".format(year, week)
    }

    fun challengeClaimKey(
        challenge: MasterChallengeDef,
        dayKey: String = currentDailyKey(),
        weekKey: String = currentWeeklyKey(),
    ): String = when (challenge.cadence) {
        MasterChallengeCadence.PERMANENT -> challenge.id
        MasterChallengeCadence.DAILY -> "${challenge.id}@daily:$dayKey"
        MasterChallengeCadence.WEEKLY -> "${challenge.id}@weekly:$weekKey"
    }

    fun isChallengeCompleted(
        challenge: MasterChallengeDef,
        completedIds: List<String>,
        dayKey: String = currentDailyKey(),
        weekKey: String = currentWeeklyKey(),
    ): Boolean = challengeClaimKey(challenge, dayKey, weekKey) in completedIds

    fun recordChallengeClaim(
        completedIds: List<String>,
        challenge: MasterChallengeDef,
        dayKey: String = currentDailyKey(),
        weekKey: String = currentWeeklyKey(),
    ): List<String> {
        val claimKey = challengeClaimKey(challenge, dayKey, weekKey)
        val pruned = when (challenge.cadence) {
            MasterChallengeCadence.PERMANENT -> completedIds
            MasterChallengeCadence.DAILY -> completedIds.filterNot { it.startsWith("${challenge.id}@daily:") }
            MasterChallengeCadence.WEEKLY -> completedIds.filterNot { it.startsWith("${challenge.id}@weekly:") }
        }
        return (pruned + claimKey).distinct()
    }

    fun dailyProgressCount(
        profile: PlayerProfile,
        key: String,
        dayKey: String = currentDailyKey(),
    ): Long {
        if (profile.dailyResetKey != dayKey) return 0L
        return (profile.dailyProgress[key] ?: 0L).coerceAtLeast(0L)
    }

    fun dailyBattleWins(
        profile: PlayerProfile,
        dayKey: String = currentDailyKey(),
    ): Long {
        if (profile.dailyResetKey != dayKey) return 0L
        return maxOf(
            profile.dailyProgress["battles_won"] ?: 0L,
            profile.dailyProgress["campaign_wins"] ?: 0L,
        ).coerceAtLeast(0L)
    }

    fun dailyCrystalTrialCount(
        profile: PlayerProfile,
        dayKey: String = currentDailyKey(),
    ): Long {
        if (profile.dailyResetKey != dayKey) return 0L
        return profile.dailyCrystalTrialRuns.values.sum().coerceAtLeast(0L)
    }

    fun weeklyStatKey(
        metric: String,
        weekKey: String = currentWeeklyKey(),
    ): String = "wk_${weekKey.replace('-', '_')}_$metric"

    fun weeklyProgressCount(
        profile: PlayerProfile,
        metric: String,
        weekKey: String = currentWeeklyKey(),
    ): Long = (profile.combatStats[weeklyStatKey(metric, weekKey)] ?: 0L).coerceAtLeast(0L)

    fun weeklySpecOpsClears(
        profile: PlayerProfile,
        weekKey: String = currentWeeklyKey(),
    ): Long {
        if (profile.specOpsWeekKey != weekKey) return 0L
        return profile.specOpsWeeklyClears.values.sum().coerceAtLeast(0L)
    }

    private fun evaluateCycleScopedProgress(
        challengeId: String,
        profile: PlayerProfile,
        dayKey: String,
        weekKey: String,
    ): Long? = when (challengeId) {
        // Master Kaku — Daily & Weekly
        "kaku_d1_daily_guard" ->
            dailyProgressCount(profile, "shields_raised", dayKey) +
                dailyProgressCount(profile, "hits_guarded", dayKey) +
                dailyProgressCount(profile, "support_moves", dayKey)
        "kaku_d2_daily_sparring" -> dailyBattleWins(profile, dayKey)
        "kaku_w1_iron_fortress" ->
            maxOf(
                weeklyProgressCount(profile, "flawless_wins", weekKey),
                weeklyProgressCount(profile, "battles_won", weekKey),
            )
        "kaku_w2_carrier_doctrine" ->
            weeklyProgressCount(profile, "zord_deploys", weekKey) +
                weeklyProgressCount(profile, "status_applied", weekKey)

        // Zordon — Daily & Weekly
        "zordon_d1_grid_patrol" -> dailyBattleWins(profile, dayKey)
        "zordon_d2_combo_sync" ->
            dailyProgressCount(profile, "combo_attacks", dayKey) +
                dailyProgressCount(profile, "united_attacks", dayKey)
        "zordon_w1_eltar_campaign" -> weeklyProgressCount(profile, "battles_won", weekKey)
        "zordon_w2_megazord_alliance" -> weeklyProgressCount(profile, "zord_deploys", weekKey)

        // Gosei — Daily & Weekly
        "gosei_d1_earth_watch" ->
            dailyCrystalTrialCount(profile, dayKey) +
                dailyProgressCount(profile, "support_moves", dayKey)
        "gosei_d2_power_cards" -> dailyBattleWins(profile, dayKey) * 30L
        "gosei_w1_prismatic_trials" ->
            weeklyProgressCount(profile, "crystal_trials", weekKey) +
                weeklyProgressCount(profile, "status_applied", weekKey)
        "gosei_w2_terra_endurance" -> weeklyProgressCount(profile, "battles_won", weekKey)

        // Princess Shayla — Daily & Weekly
        "shayla_d1_wild_call" -> dailyProgressCount(profile, "zord_deploys", dayKey)
        "shayla_d2_spring_blessing" -> dailyBattleWins(profile, dayKey)
        "shayla_w1_animarium_awakening" -> weeklyProgressCount(profile, "zord_deploys", weekKey)
        "shayla_w2_sanctuary_harmony" -> weeklyProgressCount(profile, "battles_won", weekKey)

        // Captain Mitchell — Daily & Weekly
        "mitchell_d1_rescue_sortie" ->
            dailyBattleWins(profile, dayKey) +
                dailyProgressCount(profile, "expeditions_completed", dayKey)
        "mitchell_d2_precision_fire" ->
            dailyProgressCount(profile, "core_strikes_used", dayKey) +
                dailyProgressCount(profile, "special_attacks", dayKey) +
                dailyBattleWins(profile, dayKey) * 4L
        "mitchell_w1_aquabase_ops" ->
            weeklySpecOpsClears(profile, weekKey) +
                weeklyProgressCount(profile, "expeditions", weekKey)
        "mitchell_w2_solar_overdrive" -> weeklyProgressCount(profile, "battles_won", weekKey)

        // Dimitria — Daily & Weekly
        "dimitria_d1_morning_inquiry" -> dailyBattleWins(profile, dayKey)
        "dimitria_d2_weakness_insight" ->
            dailyProgressCount(profile, "status_applied", dayKey) +
                dailyProgressCount(profile, "special_attacks", dayKey) +
                dailyBattleWins(profile, dayKey) * 2L
        "dimitria_w1_inquiris_trials" -> weeklyProgressCount(profile, "battles_won", weekKey)
        "dimitria_w2_cosmic_horizon" -> weeklyProgressCount(profile, "battles_won", weekKey)

        else -> null
    }

    /**
     * Authoritative challenge progress evaluation respecting UTC daily/weekly cycle resets.
     * Daily challenges ALWAYS return 0 if [PlayerProfile.dailyResetKey] != [dayKey].
     */
    fun evaluateChallengeProgress(
        challenge: MasterChallengeDef,
        profile: PlayerProfile,
        dayKey: String = currentDailyKey(),
        weekKey: String = currentWeeklyKey(),
    ): Int {
        if (challenge.cadence == MasterChallengeCadence.DAILY && profile.dailyResetKey != dayKey) {
            return 0
        }
        val raw = evaluateCycleScopedProgress(challenge.id, profile, dayKey, weekKey)
            ?.toInt()
            ?: challenge.evaluateProgress(profile)
        return raw.coerceIn(0, challenge.targetCount.coerceAtLeast(0))
    }

    fun challengeLedgerKey(
        challenge: MasterChallengeDef,
        dayKey: String = currentDailyKey(),
        weekKey: String = currentWeeklyKey(),
    ): String = "master_ch:${challengeClaimKey(challenge, dayKey, weekKey)}"

    fun rewardLedgerKey(rewardId: String): String = "master_rw:$rewardId"

    /**
     * Authoritative eligibility check shared by UI, ViewModel, and Online/Offline repositories.
     * Returns null when the challenge is legitimately eligible to claim, or a user-facing rejection reason.
     */
    fun validateChallengeClaim(
        challenge: MasterChallengeDef,
        profile: PlayerProfile,
        dayKey: String = currentDailyKey(),
        weekKey: String = currentWeeklyKey(),
    ): String? {
        if (!challenge.masterId.matchesId(profile.activeMasterId)) {
            return "Commit to ${challenge.masterId.masterName} to claim their challenges."
        }
        if (isChallengeCompleted(challenge, profile.completedMasterChallengeIds, dayKey, weekKey) ||
            challengeLedgerKey(challenge, dayKey, weekKey) in profile.claimedRewardLedger
        ) {
            return "${challenge.title} is already completed for this ${challenge.cadence.label.lowercase()} cycle."
        }
        val progress = evaluateChallengeProgress(challenge, profile, dayKey, weekKey)
        if (progress < challenge.targetCount) {
            return "Requirement not yet met for ${challenge.title} ($progress/${challenge.targetCount})."
        }
        return null
    }

    fun isChallengeEligibleToClaim(
        challenge: MasterChallengeDef,
        profile: PlayerProfile,
        dayKey: String = currentDailyKey(),
        weekKey: String = currentWeeklyKey(),
    ): Boolean = validateChallengeClaim(challenge, profile, dayKey, weekKey) == null

    fun challengesFor(
        masterId: MasterId,
        cadence: MasterChallengeCadence? = null,
    ): List<MasterChallengeDef> = challenges.filter { ch ->
        ch.masterId == masterId && (cadence == null || ch.cadence == cadence)
    }

    fun permanentChallengesFor(masterId: MasterId): List<MasterChallengeDef> =
        challengesFor(masterId, MasterChallengeCadence.PERMANENT)

    fun passiveScaleMultiplier(level: Int): Float {
        val clamped = level.coerceIn(0, MAX_MASTER_LEVEL)
        return 1.0f + (clamped / 10) * 0.10f
    }

    fun passiveScalePercent(level: Int): Int =
        (passiveScaleMultiplier(level) * 100f).toInt()

    const val PVP_VICTORY_MASTER_XP: Long = 35L

    fun battleMasterXpReward(
        isVictory: Boolean,
        starsEarned: Int = 1,
        difficulty: StoryDifficulty = StoryDifficulty.NORMAL,
    ): Long {
        if (!isVictory) return 0L
        val starBonus = starsEarned.coerceIn(1, 3).toLong() * 10L
        val diffBonus = when (difficulty) {
            StoryDifficulty.NORMAL -> 0L
            StoryDifficulty.HARD -> 15L
            StoryDifficulty.EXPERT -> 30L
            StoryDifficulty.NIGHTMARE -> 55L
        }
        return 35L + starBonus + diffBonus
    }

    fun towerMasterXpReward(
        modifierCount: Int,
        hiddenZordDefeated: Boolean,
    ): Long = 45L + (modifierCount.coerceAtLeast(0) * 12L) + if (hiddenZordDefeated) 70L else 0L

    fun specOpsMasterXpReward(difficultyOrdinal: Int): Long =
        55L + difficultyOrdinal.coerceAtLeast(0) * 20L

    fun findFocusNode(masterId: MasterId, nodeId: String): MasterFocusNodeDef? =
        focusBranches[masterId].orEmpty().flatMap { it.nodes }.firstOrNull { it.id == nodeId }

    fun applyMasterXp(
        profile: PlayerProfile,
        xpDelta: Long,
        extraCompletedChallengeIds: List<String> = profile.completedMasterChallengeIds,
    ): MasterXpGainOutcome? {
        val activeMaster = MasterId.fromIdOrNull(profile.activeMasterId) ?: return null
        val activeId = activeMaster.id
        if (xpDelta <= 0L && extraCompletedChallengeIds == profile.completedMasterChallengeIds) return null

        val wasCompleted = profile.completedMasterIds.any { activeMaster.matchesId(it) }
        val rawOldLvl = profile.masterLevels.entries
            .filter { (k, _) -> activeMaster.matchesId(k) }
            .maxOfOrNull { it.value }
            ?.toInt()
            ?: 1
        val oldLvl = if (wasCompleted) MAX_MASTER_LEVEL else rawOldLvl.coerceIn(1, MAX_MASTER_LEVEL)
        var currentLevel = oldLvl
        var remXp = if (oldLvl >= MAX_MASTER_LEVEL) 0L else (profile.masterXp[activeId] ?: 0L) + xpDelta.coerceAtLeast(0L)
        while (currentLevel < MAX_MASTER_LEVEL) {
            val needed = xpRequiredForLevel(currentLevel)
            if (remXp < needed) break
            remXp -= needed
            currentLevel += 1
        }
        val newLvl = currentLevel.coerceAtMost(MAX_MASTER_LEVEL)
        if (newLvl >= MAX_MASTER_LEVEL) {
            remXp = 0L
        }

        val newXpMap = profile.masterXp.toMutableMap().apply { put(activeId, remXp) }
        val newLvlMap = profile.masterLevels.toMutableMap().apply { put(activeId, newLvl.toLong()) }
        val permanentMasterChallenges = challenges.filter {
            it.masterId == activeMaster && it.cadence == MasterChallengeCadence.PERMANENT
        }
        val allDone = wasCompleted || (
            permanentMasterChallenges.isNotEmpty() &&
                permanentMasterChallenges.all { it.id in extraCompletedChallengeIds } &&
                newLvl >= MAX_MASTER_LEVEL
            )
        val newCompleted = if (allDone) {
            (profile.completedMasterIds + activeId).distinct()
        } else {
            profile.completedMasterIds
        }

        return MasterXpGainOutcome(
            masterId = activeId,
            xpAdded = xpDelta.coerceAtLeast(0L),
            oldLevel = oldLvl,
            newLevel = newLvl,
            remXp = remXp,
            leveledUp = newLvl > oldLvl,
            completedNow = allDone && !wasCompleted,
            newLevelsMap = newLvlMap,
            newXpMap = newXpMap,
            newCompletedIds = newCompleted,
        )
    }

    fun computeSnapshot(
        profile: PlayerProfile,
        masterId: String,
    ): MasterProgressSnapshot = computeSnapshot(MasterId.fromId(masterId), profile)

    // Master-specific challenge library: 2 Daily + 2 Weekly + 50 Permanent per master (324 total)
    val challenges: List<MasterChallengeDef> = listOf(
        // ============================================================
        // MASTER KAKU — Daily, Weekly & Permanent Challenges
        // ============================================================
        MasterChallengeDef(
            id = "kaku_d1_daily_guard",
            masterId = MasterId.MASTER_KAKU,
            title = "Daily Tortoise Guard Kata",
            description = "Raise Grid Shields or brace against 5 incoming hits in combat today.",
            targetCount = 5,
            xpAward = 65L,
            theme = "Daily Qi Defense",
            cadence = MasterChallengeCadence.DAILY,
            rewardCoins = 400L,
            rewardCrystals = 20L,
            rewardUpgradeCores = 1L,
            rewardColorCrystalAmount = 4L,
            evaluateProgress = { (evaluateCycleScopedProgress("kaku_d1_daily_guard", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 5) },
        ),
        MasterChallengeDef(
            id = "kaku_d2_daily_sparring",
            masterId = MasterId.MASTER_KAKU,
            title = "Daily Lotus Dojo Sparring",
            description = "Win 3 disciplined battles today while preserving your squad's Qi balance.",
            targetCount = 3,
            xpAward = 85L,
            theme = "Daily Martial Focus",
            cadence = MasterChallengeCadence.DAILY,
            rewardCoins = 500L,
            rewardCrystals = 25L,
            rewardUpgradeCores = 2L,
            rewardColorCrystalAmount = 5L,
            evaluateProgress = { (evaluateCycleScopedProgress("kaku_d2_daily_sparring", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 3) },
        ),
        MasterChallengeDef(
            id = "kaku_w1_iron_fortress",
            masterId = MasterId.MASTER_KAKU,
            title = "Weekly Lotus Fortress",
            description = "Achieve 10 flawless or high-defense victories under Master Kaku's Qi doctrine this week.",
            targetCount = 10,
            xpAward = 240L,
            theme = "Weekly Defensive Mastery",
            cadence = MasterChallengeCadence.WEEKLY,
            rewardCoins = 1400L,
            rewardCrystals = 75L,
            rewardUpgradeCores = 5L,
            rewardColorCrystalAmount = 14L,
            evaluateProgress = { (evaluateCycleScopedProgress("kaku_w1_iron_fortress", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 10) },
        ),
        MasterChallengeDef(
            id = "kaku_w2_carrier_doctrine",
            masterId = MasterId.MASTER_KAKU,
            title = "Weekly Tectonic Carrier Trial",
            description = "Deploy Heavy/Carrier Zords or shatter enemy armor 10 times across weekly sorties.",
            targetCount = 10,
            xpAward = 290L,
            theme = "Weekly Zord & Armor Break",
            cadence = MasterChallengeCadence.WEEKLY,
            rewardCoins = 1600L,
            rewardCrystals = 90L,
            rewardUpgradeCores = 6L,
            rewardColorCrystalAmount = 16L,
            evaluateProgress = { (evaluateCycleScopedProgress("kaku_w2_carrier_doctrine", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 10) },
        ),
        MasterChallengeDef(
            id = "kaku_c1_tortoise_guard",
            masterId = MasterId.MASTER_KAKU,
            title = "Way of the Tortoise Guard",
            description = "Absorb or mitigate 15 incoming attacks using Grid Shields, DEF buffs, or Vanguard positioning.",
            targetCount = 15,
            xpAward = 140L,
            theme = "Defensive Mastery",
            evaluateProgress = { ((it.combatStats["shields_raised"] ?: 0L) + (it.combatStats["hits_guarded"] ?: 0L) + (it.combatStats["support_moves_used"] ?: 0L)).coerceIn(0L, 15L).toInt() },
        ),
        MasterChallengeDef(
            id = "kaku_c2_flawless_victory",
            masterId = MasterId.MASTER_KAKU,
            title = "Lotus Qi Harmony",
            description = "Achieve 5 battle victories with your complete squad surviving.",
            targetCount = 5,
            xpAward = 165L,
            theme = "Tactical Survival",
            evaluateProgress = { (it.combatStats["flawless_wins"] ?: 0L).coerceIn(0L, 5L).toInt() },
        ),
        MasterChallengeDef(
            id = "kaku_c3_physical_discipline",
            masterId = MasterId.MASTER_KAKU,
            title = "Dojo Martial Kata",
            description = "Execute 20 basic martial palm and weapon strikes (0-EP Slot 0 actions) in combat.",
            targetCount = 20,
            xpAward = 195L,
            theme = "Combat Fundamentals",
            evaluateProgress = { ((it.combatStats["core_strikes_used"] ?: 0L) + (it.combatStats["special_attacks"] ?: 0L)).coerceIn(0L, 20L).toInt() },
        ),
        MasterChallengeDef(
            id = "kaku_c4_zord_ballast",
            masterId = MasterId.MASTER_KAKU,
            title = "Tectonic Carrier Resonance",
            description = "Deploy any Heavy or Carrier Megazord into combat 5 times.",
            targetCount = 5,
            xpAward = 225L,
            theme = "Zord Utilization",
            evaluateProgress = { ((it.combatStats["zord_deploys"] ?: 0L) + (it.combatStats["zord_battles_won"] ?: 0L)).coerceIn(0L, 5L).toInt() },
        ),
        MasterChallengeDef(
            id = "kaku_c5_armor_break",
            masterId = MasterId.MASTER_KAKU,
            title = "Heavenly Armor Shatter",
            description = "Inflict Armor Break on enemy targets 8 times using martial or shield strikes.",
            targetCount = 8,
            xpAward = 260L,
            theme = "Armor Penetration",
            evaluateProgress = { ((it.combatStats["armor_breaks_applied"] ?: 0L) + (it.combatStats["status_effects_applied"] ?: 0L)).coerceIn(0L, 8L).toInt() },
        ),
        MasterChallengeDef(
            id = "kaku_c6_mastery_trial",
            masterId = MasterId.MASTER_KAKU,
            title = "Grandmaster Qi Enlightenment",
            description = "Win 12 battles in Campaign, Battle Tower, or Special Ops under Master Kaku's mentorship.",
            targetCount = 12,
            xpAward = 420L,
            theme = "Master Commitment",
            evaluateProgress = { it.totalBattlesWon.coerceIn(0L, 12L).toInt() },
        ),

        // ============================================================
        // ZORDON — Daily, Weekly & Permanent Challenges
        // ============================================================
        MasterChallengeDef(
            id = "zordon_d1_grid_patrol",
            masterId = MasterId.ZORDON,
            title = "Daily Grid Relay Patrol",
            description = "Complete 3 Campaign or Battle Tower engagements to stabilize Eltar's Grid relays.",
            targetCount = 3,
            xpAward = 140L,
            theme = "Daily Grid Stability",
            cadence = MasterChallengeCadence.DAILY,
            rewardCoins = 400L,
            rewardCrystals = 20L,
            rewardUpgradeCores = 1L,
            rewardColorCrystalAmount = 4L,
            evaluateProgress = { (evaluateCycleScopedProgress("zordon_d1_grid_patrol", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 3) },
        ),
        MasterChallengeDef(
            id = "zordon_d2_combo_sync",
            masterId = MasterId.ZORDON,
            title = "Daily Squad Convergence",
            description = "Unleash 3 Pair Combo Attacks in combat to strengthen team Morphin resonance.",
            targetCount = 3,
            xpAward = 180L,
            theme = "Daily Squad Synergy",
            cadence = MasterChallengeCadence.DAILY,
            rewardCoins = 500L,
            rewardCrystals = 25L,
            rewardUpgradeCores = 2L,
            rewardColorCrystalAmount = 5L,
            evaluateProgress = { (evaluateCycleScopedProgress("zordon_d2_combo_sync", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 3) },
        ),
        MasterChallengeDef(
            id = "zordon_w1_eltar_campaign",
            masterId = MasterId.ZORDON,
            title = "Weekly Eltarian Command",
            description = "Win 12 Campaign missions or Battle Tower floors under Zordon's strategic oversight this week.",
            targetCount = 12,
            xpAward = 550L,
            theme = "Weekly Command Duty",
            cadence = MasterChallengeCadence.WEEKLY,
            rewardCoins = 1400L,
            rewardCrystals = 75L,
            rewardUpgradeCores = 5L,
            rewardColorCrystalAmount = 14L,
            evaluateProgress = { (evaluateCycleScopedProgress("zordon_w1_eltar_campaign", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 12) },
        ),
        MasterChallengeDef(
            id = "zordon_w2_megazord_alliance",
            masterId = MasterId.ZORDON,
            title = "Weekly Megazord Unity",
            description = "Activate 6 Megazord Finishers or deploy combined Zord squads across weekly battles.",
            targetCount = 6,
            xpAward = 650L,
            theme = "Weekly Megazord Conduit",
            cadence = MasterChallengeCadence.WEEKLY,
            rewardCoins = 1600L,
            rewardCrystals = 90L,
            rewardUpgradeCores = 6L,
            rewardColorCrystalAmount = 16L,
            evaluateProgress = { (evaluateCycleScopedProgress("zordon_w2_megazord_alliance", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 6) },
        ),
        MasterChallengeDef(
            id = "zordon_c1_relay",
            masterId = MasterId.ZORDON,
            title = "Grid Relay Calibration",
            description = "Complete 8 Campaign missions across any season.",
            targetCount = 8,
            xpAward = 250L,
            theme = "Grid Restoration",
            evaluateProgress = { it.completedMissions.coerceIn(0L, 8L).toInt() },
        ),
        MasterChallengeDef(
            id = "zordon_c2_squad_power",
            masterId = MasterId.ZORDON,
            title = "Eltarian Squad Synergy",
            description = "Deploy a formation featuring at least 3 Rangers sharing the same season or color class.",
            targetCount = 3,
            xpAward = 300L,
            theme = "Team Composition",
            evaluateProgress = { (it.combatStats["synergy_wins"] ?: 0L).coerceIn(0L, 3L).toInt() },
        ),
        MasterChallengeDef(
            id = "zordon_c3_combo_resonance",
            masterId = MasterId.ZORDON,
            title = "Pair Attack Convergence",
            description = "Execute 6 Pair Combo Attacks in combat.",
            targetCount = 6,
            xpAward = 350L,
            theme = "Combat Synergy",
            evaluateProgress = { ((it.combatStats["combo_attacks_used"] ?: 0L) + (it.combatStats["united_attacks"] ?: 0L)).coerceIn(0L, 6L).toInt() },
        ),
        MasterChallengeDef(
            id = "zordon_c4_megazord_unity",
            masterId = MasterId.ZORDON,
            title = "Megazord Sequence Activation",
            description = "Unleash a Megazord Finisher 5 times.",
            targetCount = 5,
            xpAward = 400L,
            theme = "Zord Utilization",
            evaluateProgress = { ((it.combatStats["zord_deploys"] ?: 0L) + (it.combatStats["zord_battles_won"] ?: 0L)).coerceIn(0L, 5L).toInt() },
        ),
        MasterChallengeDef(
            id = "zordon_c5_tower_ascension",
            masterId = MasterId.ZORDON,
            title = "Dark Citadel Defiance",
            description = "Reach Floor 10+ in any Battle Tower tier.",
            targetCount = 10,
            xpAward = 450L,
            theme = "Tactical Mastery",
            evaluateProgress = { (it.towerProgress.values.mapNotNull { v -> v.toLongOrNull() }.maxOrNull() ?: 0L).coerceIn(0L, 10L).toInt() },
        ),
        MasterChallengeDef(
            id = "zordon_c6_mastery",
            masterId = MasterId.ZORDON,
            title = "Guardian of Eltar",
            description = "Achieve 15 total combat victories under Zordon's mentorship.",
            targetCount = 15,
            xpAward = 750L,
            theme = "Master Commitment",
            evaluateProgress = { it.totalBattlesWon.coerceIn(0L, 15L).toInt() },
        ),

        // ============================================================
        // GOSEI — Daily, Weekly & Permanent Challenges
        // ============================================================
        MasterChallengeDef(
            id = "gosei_d1_earth_watch",
            masterId = MasterId.GOSEI,
            title = "Daily Earth Bastion Watch",
            description = "Complete 2 Color Crystal Trials or Vanguard battles defending Earth's core today.",
            targetCount = 2,
            xpAward = 140L,
            theme = "Daily Earth Fortitude",
            cadence = MasterChallengeCadence.DAILY,
            rewardCoins = 400L,
            rewardCrystals = 20L,
            rewardUpgradeCores = 1L,
            rewardColorCrystalAmount = 4L,
            evaluateProgress = { (evaluateCycleScopedProgress("gosei_d1_earth_watch", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 2) },
        ),
        MasterChallengeDef(
            id = "gosei_d2_power_cards",
            masterId = MasterId.GOSEI,
            title = "Daily Power Card Surge",
            description = "Build 90 Morphin EP through disciplined card channeling across today's battles.",
            targetCount = 90,
            xpAward = 180L,
            theme = "Daily Energy Channeling",
            cadence = MasterChallengeCadence.DAILY,
            rewardCoins = 500L,
            rewardCrystals = 25L,
            rewardUpgradeCores = 2L,
            rewardColorCrystalAmount = 5L,
            evaluateProgress = { (evaluateCycleScopedProgress("gosei_d2_power_cards", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 90) },
        ),
        MasterChallengeDef(
            id = "gosei_w1_prismatic_trials",
            masterId = MasterId.GOSEI,
            title = "Weekly Guardian Crystal Trials",
            description = "Complete 6 Color Crystal Trials or elemental combat victories this week.",
            targetCount = 6,
            xpAward = 550L,
            theme = "Weekly Elemental Conflux",
            cadence = MasterChallengeCadence.WEEKLY,
            rewardCoins = 1400L,
            rewardCrystals = 75L,
            rewardUpgradeCores = 5L,
            rewardColorCrystalAmount = 14L,
            evaluateProgress = { (evaluateCycleScopedProgress("gosei_w1_prismatic_trials", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 6) },
        ),
        MasterChallengeDef(
            id = "gosei_w2_terra_endurance",
            masterId = MasterId.GOSEI,
            title = "Weekly Earth Sentinel",
            description = "Achieve 12 victories protecting the Morphing Grid with elemental resilience this week.",
            targetCount = 12,
            xpAward = 650L,
            theme = "Weekly Tectonic Bastion",
            cadence = MasterChallengeCadence.WEEKLY,
            rewardCoins = 1600L,
            rewardCrystals = 90L,
            rewardUpgradeCores = 6L,
            rewardColorCrystalAmount = 16L,
            evaluateProgress = { (evaluateCycleScopedProgress("gosei_w2_terra_endurance", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 12) },
        ),
        MasterChallengeDef(
            id = "gosei_c1_earth",
            masterId = MasterId.GOSEI,
            title = "Earth Core Endurance",
            description = "Deploy a Vanguard or Sentinel Ranger in 8 battles.",
            targetCount = 8,
            xpAward = 250L,
            theme = "Earth Fortitude",
            evaluateProgress = { it.totalBattlesWon.coerceIn(0L, 8L).toInt() },
        ),
        MasterChallengeDef(
            id = "gosei_c2_card_power",
            masterId = MasterId.GOSEI,
            title = "Power Card Overcharge",
            description = "Accumulate 200 total Morphin EP across battles.",
            targetCount = 200,
            xpAward = 300L,
            theme = "Energy Mastery",
            evaluateProgress = { ((it.combatStats["special_attacks"] ?: 0L) * 20L + it.totalBattlesWon * 25L).coerceIn(0L, 200L).toInt() },
        ),
        MasterChallengeDef(
            id = "gosei_c3_elemental",
            masterId = MasterId.GOSEI,
            title = "Elemental Storm Conflux",
            description = "Inflict Burn, Stun, or Poison 10 times.",
            targetCount = 10,
            xpAward = 350L,
            theme = "Elemental Attack",
            evaluateProgress = { (it.combatStats["status_effects_applied"] ?: 0L).coerceIn(0L, 10L).toInt() },
        ),
        MasterChallengeDef(
            id = "gosei_c4_sentinel",
            masterId = MasterId.GOSEI,
            title = "Unyielding Groundion Bastion",
            description = "Win 5 battles with a team defense value above 400.",
            targetCount = 5,
            xpAward = 400L,
            theme = "Defensive Fortitude",
            evaluateProgress = { (it.combatStats["flawless_wins"] ?: 0L).coerceIn(0L, 5L).toInt() },
        ),
        MasterChallengeDef(
            id = "gosei_c5_crystals",
            masterId = MasterId.GOSEI,
            title = "Prismatic Color Trials",
            description = "Complete 6 Color Crystal Trial runs.",
            targetCount = 6,
            xpAward = 450L,
            theme = "Trial Mastery",
            evaluateProgress = { maxOf(it.combatStats["crystal_trials_completed"] ?: 0L, it.dailyCrystalTrialRuns.values.sum()).coerceIn(0L, 6L).toInt() },
        ),
        MasterChallengeDef(
            id = "gosei_c6_mastery",
            masterId = MasterId.GOSEI,
            title = "Earth's Last Line of Defense",
            description = "Achieve 12 battle victories under Gosei's guidance.",
            targetCount = 12,
            xpAward = 750L,
            theme = "Master Commitment",
            evaluateProgress = { it.totalBattlesWon.coerceIn(0L, 12L).toInt() },
        ),

        // ============================================================
        // PRINCESS SHAYLA — Daily, Weekly & Permanent Challenges
        // ============================================================
        MasterChallengeDef(
            id = "shayla_d1_wild_call",
            masterId = MasterId.PRINCESS_SHAYLA,
            title = "Daily Wild Zord Attunement",
            description = "Deploy a Zord in 3 battles today to commune with the Animarium Wild Spirits.",
            targetCount = 3,
            xpAward = 140L,
            theme = "Daily Wild Symbiosis",
            cadence = MasterChallengeCadence.DAILY,
            rewardCoins = 400L,
            rewardCrystals = 20L,
            rewardUpgradeCores = 1L,
            rewardColorCrystalAmount = 4L,
            evaluateProgress = { (evaluateCycleScopedProgress("shayla_d1_wild_call", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 3) },
        ),
        MasterChallengeDef(
            id = "shayla_d2_spring_blessing",
            masterId = MasterId.PRINCESS_SHAYLA,
            title = "Daily Sacred Spring Renewal",
            description = "Win 3 battles today while sustaining squad health through healing or sanctuary synergy.",
            targetCount = 3,
            xpAward = 180L,
            theme = "Daily Animarium Healing",
            cadence = MasterChallengeCadence.DAILY,
            rewardCoins = 500L,
            rewardCrystals = 25L,
            rewardUpgradeCores = 2L,
            rewardColorCrystalAmount = 5L,
            evaluateProgress = { (evaluateCycleScopedProgress("shayla_d2_spring_blessing", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 3) },
        ),
        MasterChallengeDef(
            id = "shayla_w1_animarium_awakening",
            masterId = MasterId.PRINCESS_SHAYLA,
            title = "Weekly Wild Spirit Awakening",
            description = "Deploy Animal or Wild Zords 9 times across Campaign, Tower, or Special Ops this week.",
            targetCount = 9,
            xpAward = 550L,
            theme = "Weekly Animal Kinship",
            cadence = MasterChallengeCadence.WEEKLY,
            rewardCoins = 1400L,
            rewardCrystals = 75L,
            rewardUpgradeCores = 5L,
            rewardColorCrystalAmount = 14L,
            evaluateProgress = { (evaluateCycleScopedProgress("shayla_w1_animarium_awakening", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 9) },
        ),
        MasterChallengeDef(
            id = "shayla_w2_sanctuary_harmony",
            masterId = MasterId.PRINCESS_SHAYLA,
            title = "Weekly Song of Harmony",
            description = "Achieve 11 victories restoring balance and purifying debuffs across your Ranger squad.",
            targetCount = 11,
            xpAward = 650L,
            theme = "Weekly Sanctuary Harmony",
            cadence = MasterChallengeCadence.WEEKLY,
            rewardCoins = 1600L,
            rewardCrystals = 90L,
            rewardUpgradeCores = 6L,
            rewardColorCrystalAmount = 16L,
            evaluateProgress = { (evaluateCycleScopedProgress("shayla_w2_sanctuary_harmony", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 11) },
        ),
        MasterChallengeDef(
            id = "shayla_c1_wild",
            masterId = MasterId.PRINCESS_SHAYLA,
            title = "Call of the Wild Zord",
            description = "Deploy an Animal-motif Zord in 8 combats.",
            targetCount = 8,
            xpAward = 250L,
            theme = "Animal Symbiosis",
            evaluateProgress = { ((it.combatStats["zord_deploys"] ?: 0L) + (it.combatStats["zord_battles_won"] ?: 0L)).coerceIn(0L, 8L).toInt() },
        ),
        MasterChallengeDef(
            id = "shayla_c2_spring",
            masterId = MasterId.PRINCESS_SHAYLA,
            title = "Sacred Spring Mending",
            description = "Restore 1500 total squad HP using healing and sanctuary abilities.",
            targetCount = 1500,
            xpAward = 300L,
            theme = "Healing Harmony",
            evaluateProgress = { ((it.combatStats["support_moves_used"] ?: 0L) * 150L).coerceIn(0L, 1500L).toInt() },
        ),
        MasterChallengeDef(
            id = "shayla_c3_wolf",
            masterId = MasterId.PRINCESS_SHAYLA,
            title = "Lunar Wolf Redemption",
            description = "Complete 5 battles featuring high-speed Infiltrator Rangers.",
            targetCount = 5,
            xpAward = 350L,
            theme = "Lunar Agility",
            evaluateProgress = { (it.combatStats["synergy_wins"] ?: 0L).coerceIn(0L, 5L).toInt() },
        ),
        MasterChallengeDef(
            id = "shayla_c4_predazord",
            masterId = MasterId.PRINCESS_SHAYLA,
            title = "Predazord Spear Awakening",
            description = "Perform 6 Zord Beam Cannon attacks.",
            targetCount = 6,
            xpAward = 400L,
            theme = "Zord Combat",
            evaluateProgress = { ((it.combatStats["zord_deploys"] ?: 0L) + (it.combatStats["zord_battles_won"] ?: 0L)).coerceIn(0L, 6L).toInt() },
        ),
        MasterChallengeDef(
            id = "shayla_c5_harmony",
            masterId = MasterId.PRINCESS_SHAYLA,
            title = "Animarium Song of Peace",
            description = "Cleanse status debuffs from squad members 6 times.",
            targetCount = 6,
            xpAward = 450L,
            theme = "Status Purge",
            evaluateProgress = { (it.combatStats["support_moves_used"] ?: 0L).coerceIn(0L, 6L).toInt() },
        ),
        MasterChallengeDef(
            id = "shayla_c6_mastery",
            masterId = MasterId.PRINCESS_SHAYLA,
            title = "Animarium Sovereign",
            description = "Win 12 battles under Princess Shayla's mentorship.",
            targetCount = 12,
            xpAward = 750L,
            theme = "Master Commitment",
            evaluateProgress = { it.totalBattlesWon.coerceIn(0L, 12L).toInt() },
        ),

        // ============================================================
        // CAPTAIN MITCHELL — Daily, Weekly & Permanent Challenges
        // ============================================================
        MasterChallengeDef(
            id = "mitchell_d1_rescue_sortie",
            masterId = MasterId.CAPTAIN_MITCHELL,
            title = "Daily Lightspeed Sortie",
            description = "Complete 3 rescue battles or Expeditions today with Mariner Bay readiness.",
            targetCount = 3,
            xpAward = 140L,
            theme = "Daily Crisis Dispatch",
            cadence = MasterChallengeCadence.DAILY,
            rewardCoins = 400L,
            rewardCrystals = 20L,
            rewardUpgradeCores = 1L,
            rewardColorCrystalAmount = 4L,
            evaluateProgress = { (evaluateCycleScopedProgress("mitchell_d1_rescue_sortie", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 3) },
        ),
        MasterChallengeDef(
            id = "mitchell_d2_precision_fire",
            masterId = MasterId.CAPTAIN_MITCHELL,
            title = "Daily Rescue Calibration",
            description = "Execute 12 disciplined weapon or ranged strikes in live combat today.",
            targetCount = 12,
            xpAward = 180L,
            theme = "Daily Tactical Firepower",
            cadence = MasterChallengeCadence.DAILY,
            rewardCoins = 500L,
            rewardCrystals = 25L,
            rewardUpgradeCores = 2L,
            rewardColorCrystalAmount = 5L,
            evaluateProgress = { (evaluateCycleScopedProgress("mitchell_d2_precision_fire", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 12) },
        ),
        MasterChallengeDef(
            id = "mitchell_w1_aquabase_ops",
            masterId = MasterId.CAPTAIN_MITCHELL,
            title = "Weekly Aquabase Operations",
            description = "Clear 6 Special Ops, Expeditions, or Rescue missions this week.",
            targetCount = 6,
            xpAward = 550L,
            theme = "Weekly Rescue Logistics",
            cadence = MasterChallengeCadence.WEEKLY,
            rewardCoins = 1400L,
            rewardCrystals = 75L,
            rewardUpgradeCores = 5L,
            rewardColorCrystalAmount = 14L,
            evaluateProgress = { (evaluateCycleScopedProgress("mitchell_w1_aquabase_ops", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 6) },
        ),
        MasterChallengeDef(
            id = "mitchell_w2_solar_overdrive",
            masterId = MasterId.CAPTAIN_MITCHELL,
            title = "Weekly Max Solar Protocol",
            description = "Win 10 battles charging Ultimate Energy and deploying heavy rescue firepower this week.",
            targetCount = 10,
            xpAward = 650L,
            theme = "Weekly Solar Overdrive",
            cadence = MasterChallengeCadence.WEEKLY,
            rewardCoins = 1600L,
            rewardCrystals = 90L,
            rewardUpgradeCores = 6L,
            rewardColorCrystalAmount = 16L,
            evaluateProgress = { (evaluateCycleScopedProgress("mitchell_w2_solar_overdrive", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 10) },
        ),
        MasterChallengeDef(
            id = "mitchell_c1_lightspeed",
            masterId = MasterId.CAPTAIN_MITCHELL,
            title = "Emergency Siren Protocol",
            description = "Complete 5 Expeditions or Special Ops deployments.",
            targetCount = 5,
            xpAward = 250L,
            theme = "Tactical Dispatch",
            evaluateProgress = { (it.completedExpeditionCounts.values.sum() + it.specOpsDifficultyClears.values.sum()).coerceIn(0L, 5L).toInt() },
        ),
        MasterChallengeDef(
            id = "mitchell_c2_titanium",
            masterId = MasterId.CAPTAIN_MITCHELL,
            title = "Titanium Laser Discipline",
            description = "Deliver 25 Ranged strikes using blaster or laser weapons.",
            targetCount = 25,
            xpAward = 300L,
            theme = "Ranged Firepower",
            evaluateProgress = { ((it.combatStats["special_attacks"] ?: 0L) + (it.combatStats["core_strikes_used"] ?: 0L)).coerceIn(0L, 25L).toInt() },
        ),
        MasterChallengeDef(
            id = "mitchell_c3_aquabase",
            masterId = MasterId.CAPTAIN_MITCHELL,
            title = "Sub-Surface Defense Grid",
            description = "Survive 3 boss encounters with zero Ranger casualties.",
            targetCount = 3,
            xpAward = 350L,
            theme = "Crisis Resilience",
            evaluateProgress = { (it.combatStats["bosses_defeated"] ?: 0L).coerceIn(0L, 3L).toInt() },
        ),
        MasterChallengeDef(
            id = "mitchell_c4_maxsolar",
            masterId = MasterId.CAPTAIN_MITCHELL,
            title = "Max Solar Array Recharge",
            description = "Gain 150 total Ultimate Energy across battles.",
            targetCount = 150,
            xpAward = 400L,
            theme = "Solar Energy",
            evaluateProgress = { ((it.combatStats["special_attacks"] ?: 0L) * 15L).coerceIn(0L, 150L).toInt() },
        ),
        MasterChallengeDef(
            id = "mitchell_c5_heavy",
            masterId = MasterId.CAPTAIN_MITCHELL,
            title = "Rescue Armor Reinforcement",
            description = "Upgrade any Signature Weapon 3 times.",
            targetCount = 3,
            xpAward = 450L,
            theme = "Arsenal Upgrades",
            evaluateProgress = { ((it.combatStats["weapon_upgrades"] ?: 0L) + it.unlockedMachineWeaponIds.size.toLong()).coerceIn(0L, 3L).toInt() },
        ),
        MasterChallengeDef(
            id = "mitchell_c6_mastery",
            masterId = MasterId.CAPTAIN_MITCHELL,
            title = "Mariner Bay Vanguard",
            description = "Win 12 battles under Captain Mitchell's command.",
            targetCount = 12,
            xpAward = 750L,
            theme = "Master Commitment",
            evaluateProgress = { it.totalBattlesWon.coerceIn(0L, 12L).toInt() },
        ),

        // ============================================================
        // DIMITRIA — Daily, Weekly & Permanent Challenges
        // ============================================================
        MasterChallengeDef(
            id = "dimitria_d1_morning_inquiry",
            masterId = MasterId.DIMITRIA,
            title = "Daily Question of Clarity",
            description = "Win 3 battles today with disciplined Morphin EP conservation and tactical poise.",
            targetCount = 3,
            xpAward = 140L,
            theme = "Daily EP Clarity",
            cadence = MasterChallengeCadence.DAILY,
            rewardCoins = 400L,
            rewardCrystals = 20L,
            rewardUpgradeCores = 1L,
            rewardColorCrystalAmount = 4L,
            evaluateProgress = { (evaluateCycleScopedProgress("dimitria_d1_morning_inquiry", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 3) },
        ),
        MasterChallengeDef(
            id = "dimitria_d2_weakness_insight",
            masterId = MasterId.DIMITRIA,
            title = "Daily Inquiris Insight",
            description = "Trigger 6 precision strikes, critical hits, or weakness exploits in combat today.",
            targetCount = 6,
            xpAward = 180L,
            theme = "Daily Tactical Insight",
            cadence = MasterChallengeCadence.DAILY,
            rewardCoins = 500L,
            rewardCrystals = 25L,
            rewardUpgradeCores = 2L,
            rewardColorCrystalAmount = 5L,
            evaluateProgress = { (evaluateCycleScopedProgress("dimitria_d2_weakness_insight", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 6) },
        ),
        MasterChallengeDef(
            id = "dimitria_w1_inquiris_trials",
            masterId = MasterId.DIMITRIA,
            title = "Weekly Trials of Inquiris",
            description = "Achieve 10 victories applying measured, energy-efficient tactics across any mode this week.",
            targetCount = 10,
            xpAward = 550L,
            theme = "Weekly Efficiency Mastery",
            cadence = MasterChallengeCadence.WEEKLY,
            rewardCoins = 1400L,
            rewardCrystals = 75L,
            rewardUpgradeCores = 5L,
            rewardColorCrystalAmount = 14L,
            evaluateProgress = { (evaluateCycleScopedProgress("dimitria_w1_inquiris_trials", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 10) },
        ),
        MasterChallengeDef(
            id = "dimitria_w2_cosmic_horizon",
            masterId = MasterId.DIMITRIA,
            title = "Weekly Solaris Precision",
            description = "Complete 12 battles exploiting high-speed openings and enemy vulnerabilities this week.",
            targetCount = 12,
            xpAward = 650L,
            theme = "Weekly Velocity & Insight",
            cadence = MasterChallengeCadence.WEEKLY,
            rewardCoins = 1600L,
            rewardCrystals = 90L,
            rewardUpgradeCores = 6L,
            rewardColorCrystalAmount = 16L,
            evaluateProgress = { (evaluateCycleScopedProgress("dimitria_w2_cosmic_horizon", it, currentDailyKey(), currentWeeklyKey()) ?: 0L).toInt().coerceIn(0, 12) },
        ),
        MasterChallengeDef(
            id = "dimitria_c1_inquiry",
            masterId = MasterId.DIMITRIA,
            title = "Chamber of Questions",
            description = "Consult Alpha 5 Tactical Guide 3 times.",
            targetCount = 3,
            xpAward = 250L,
            theme = "Tactical Wisdom",
            evaluateProgress = { it.visitedTutorialSections.size.coerceIn(0, 3) },
        ),
        MasterChallengeDef(
            id = "dimitria_c2_clarity",
            masterId = MasterId.DIMITRIA,
            title = "Purity of Purpose",
            description = "Win 4 battles without using more than 30 total Morphin EP per combat.",
            targetCount = 4,
            xpAward = 300L,
            theme = "EP Efficiency",
            evaluateProgress = { (it.combatStats["flawless_wins"] ?: 0L).coerceIn(0L, 4L).toInt() },
        ),
        MasterChallengeDef(
            id = "dimitria_c3_solaris",
            masterId = MasterId.DIMITRIA,
            title = "Solaris Golden Horizon",
            description = "Deploy a Gold or Mystic Ranger in 6 battles.",
            targetCount = 6,
            xpAward = 350L,
            theme = "Solar Conflux",
            evaluateProgress = { (it.combatStats["synergy_wins"] ?: 0L).coerceIn(0L, 6L).toInt() },
        ),
        MasterChallengeDef(
            id = "dimitria_c4_streak",
            masterId = MasterId.DIMITRIA,
            title = "Solar Streak Trans-Warp",
            description = "Perform 8 High-Speed attacks or Evasion Up actions.",
            targetCount = 8,
            xpAward = 400L,
            theme = "Velocity Focus",
            evaluateProgress = { (it.combatStats["special_attacks"] ?: 0L).coerceIn(0L, 8L).toInt() },
        ),
        MasterChallengeDef(
            id = "dimitria_c5_illumination",
            masterId = MasterId.DIMITRIA,
            title = "Inquiris Mind Mirror",
            description = "Exploit enemy elemental or archetype weaknesses 10 times.",
            targetCount = 10,
            xpAward = 450L,
            theme = "Weakness Analysis",
            evaluateProgress = { (it.combatStats["status_effects_applied"] ?: 0L).coerceIn(0L, 10L).toInt() },
        ),
        MasterChallengeDef(
            id = "dimitria_c6_mastery",
            masterId = MasterId.DIMITRIA,
            title = "Voice of the Cosmos",
            description = "Win 12 battles under Dimitria's guidance.",
            targetCount = 12,
            xpAward = 750L,
            theme = "Master Commitment",
            evaluateProgress = { it.totalBattlesWon.coerceIn(0L, 12L).toInt() },
        ),
    ) + MorphinMasterOverhaulCatalog.extendedPermanentChallenges

    // Master Focus Trees: STRICTLY PASSIVE EFFECTS ONLY! (Tiers 1..4 across all 3 branches for every Master)
    // No active moves, attacks, combat skills, or ultimate abilities.
    val focusBranches: Map<MasterId, List<MasterFocusBranchDef>> = mapOf(
        MasterId.MASTER_KAKU to listOf(
            MasterFocusBranchDef(
                branchIndex = 0,
                title = "Iron Carapace Stance",
                philosophy = "Dense physical defense and immovable stance against kinetic impact.",
                nodes = listOf(
                    MasterFocusNodeDef(
                        id = "kaku_b0_n1",
                        masterId = MasterId.MASTER_KAKU,
                        branchIndex = 0,
                        tier = 1,
                        title = "Hardened Carapace",
                        passiveDescription = "Increases all squad members' Physical Defense by +8%.",
                        statSummary = "+8% Squad DEF",
                    ),
                    MasterFocusNodeDef(
                        id = "kaku_b0_n2",
                        masterId = MasterId.MASTER_KAKU,
                        branchIndex = 0,
                        tier = 2,
                        title = "Tectonic Anchor",
                        passiveDescription = "Increases Physical Defense by +10% and reduces incoming critical strike damage taken by 15%.",
                        statSummary = "+10% DEF & -15% Crit Taken",
                    ),
                    MasterFocusNodeDef(
                        id = "kaku_b0_n3",
                        masterId = MasterId.MASTER_KAKU,
                        branchIndex = 0,
                        tier = 3,
                        title = "Master's Heavenly Shell",
                        passiveDescription = "Increases Physical & Special Defense by +11%; below 40% HP, grants an automatic 15% Grid Shield.",
                        statSummary = "+11% Phys/Spec DEF & Low-HP Shield",
                        isSignature = true,
                    ),
                    MasterFocusNodeDef(
                        id = "kaku_b0_n4",
                        masterId = MasterId.MASTER_KAKU,
                        branchIndex = 0,
                        tier = 4,
                        title = "Eternal Tor Bastion",
                        passiveDescription = "Increases all squad Physical, Ranged, and Special Defense by +14% and reduces incoming crit damage by 20%.",
                        statSummary = "+14% All DEF & -20% Crit Taken",
                        isSignature = true,
                        isGrandmaster = true,
                    ),
                ),
            ),
            MasterFocusBranchDef(
                branchIndex = 1,
                title = "Flowing Qi Deflection",
                philosophy = "Redirect incoming force with subtle redirection and counter-energy.",
                nodes = listOf(
                    MasterFocusNodeDef(
                        id = "kaku_b1_n1",
                        masterId = MasterId.MASTER_KAKU,
                        branchIndex = 1,
                        tier = 1,
                        title = "Qi Buffer",
                        passiveDescription = "Start combat with +4 Morphin EP and gain +3 bonus EP on defensive reactions.",
                        statSummary = "+4 Start EP & +3 Guard EP",
                    ),
                    MasterFocusNodeDef(
                        id = "kaku_b1_n2",
                        masterId = MasterId.MASTER_KAKU,
                        branchIndex = 1,
                        tier = 2,
                        title = "Deflective Palm",
                        passiveDescription = "Squad gains +10% melee counter chance and +8% Physical Attack.",
                        statSummary = "+10% Counter & +8% ATK",
                    ),
                    MasterFocusNodeDef(
                        id = "kaku_b1_n3",
                        masterId = MasterId.MASTER_KAKU,
                        branchIndex = 1,
                        tier = 3,
                        title = "Mirror of the Great Turtle",
                        passiveDescription = "Reflect 12% of direct attack damage back at attackers and increase Special Defense by +10%.",
                        statSummary = "12% Reflect & +10% Spec DEF",
                        isSignature = true,
                    ),
                    MasterFocusNodeDef(
                        id = "kaku_b1_n4",
                        masterId = MasterId.MASTER_KAKU,
                        branchIndex = 1,
                        tier = 4,
                        title = "Heavenly Qi Equilibrium",
                        passiveDescription = "Reflects 16% of direct damage, grants +8 starting Morphin EP, and increases Special & Physical Attack by +12%.",
                        statSummary = "16% Reflect, +8 EP & +12% ATK",
                        isSignature = true,
                        isGrandmaster = true,
                    ),
                ),
            ),
            MasterFocusBranchDef(
                branchIndex = 2,
                title = "Tectonic Vitality",
                philosophy = "Deep rooted vitality channeling the earth's regenerative pulse.",
                nodes = listOf(
                    MasterFocusNodeDef(
                        id = "kaku_b2_n1",
                        masterId = MasterId.MASTER_KAKU,
                        branchIndex = 2,
                        tier = 1,
                        title = "Root of Qi",
                        passiveDescription = "Increases all squad members' Maximum HP by +10%.",
                        statSummary = "+10% Squad Max HP",
                    ),
                    MasterFocusNodeDef(
                        id = "kaku_b2_n2",
                        masterId = MasterId.MASTER_KAKU,
                        branchIndex = 2,
                        tier = 2,
                        title = "Rejuvenating Spring",
                        passiveDescription = "Amplifies incoming healing by +14% and increases Squad Max HP by +12%.",
                        statSummary = "+14% Healing & +12% Max HP",
                    ),
                    MasterFocusNodeDef(
                        id = "kaku_b2_n3",
                        masterId = MasterId.MASTER_KAKU,
                        branchIndex = 2,
                        tier = 3,
                        title = "Longevity of the Sacred Beast",
                        passiveDescription = "At the start of every combat round, all squad members regenerate 6% Max HP.",
                        statSummary = "6% HP Round Regen",
                        isSignature = true,
                    ),
                    MasterFocusNodeDef(
                        id = "kaku_b2_n4",
                        masterId = MasterId.MASTER_KAKU,
                        branchIndex = 2,
                        tier = 4,
                        title = "Immortal Lotus Root",
                        passiveDescription = "Increases Squad Maximum HP by +18% and regenerates 8% Max HP each combat round.",
                        statSummary = "+18% Max HP & 8% Round Regen",
                        isSignature = true,
                        isGrandmaster = true,
                    ),
                ),
            ),
        ),

        // Focus trees for Zordon, Gosei, Shayla, Mitchell, Dimitria with strictly passive effects (Tiers 1..4)
        MasterId.ZORDON to listOf(
            MasterFocusBranchDef(0, "Grid Harmonic Bond", "Squad synergy amplifications.", listOf(
                MasterFocusNodeDef("zordon_b0_n1", MasterId.ZORDON, 0, 1, "Grid Link", "Increases team combo damage by +12%.", "+12% Combo DMG"),
                MasterFocusNodeDef("zordon_b0_n2", MasterId.ZORDON, 0, 2, "Harmonic Surge", "Starting Morphin EP increased by +5 for all allies.", "+5 Starting EP"),
                MasterFocusNodeDef("zordon_b0_n3", MasterId.ZORDON, 0, 3, "Eltar Nexus", "Pair attacks deal +16% bonus combo damage and generate +10 bonus Ultimate Energy.", "+16% Combo & +10 Ult", true),
                MasterFocusNodeDef("zordon_b0_n4", MasterId.ZORDON, 0, 4, "Morphin Grid Singularity", "Increases team Pair Combo damage by +22% and grants +12 starting Morphin EP to all allies.", "+22% Combo DMG & +12 Start EP", true, true),
            )),
            MasterFocusBranchDef(1, "Command Authority", "Tactical precision and leader resilience.", listOf(
                MasterFocusNodeDef("zordon_b1_n1", MasterId.ZORDON, 1, 1, "Tactical Overview", "Increases squad accuracy by +6%.", "+6% Accuracy"),
                MasterFocusNodeDef("zordon_b1_n2", MasterId.ZORDON, 1, 2, "Command Ward", "Reduces incoming AoE damage by 12% and increases all Defense stats by +6%.", "-12% AoE & +6% All DEF"),
                MasterFocusNodeDef("zordon_b1_n3", MasterId.ZORDON, 1, 3, "Beacon of Courage", "Squad resists Stun and Sleep by +25% and gains +9% Accuracy.", "+25% CC Resist & +9% ACC", true),
                MasterFocusNodeDef("zordon_b1_n4", MasterId.ZORDON, 1, 4, "Eltarian Supreme Vigil", "Increases squad Accuracy by +12%, all Defense stats by +10%, and Crowd Control resistance by +35%.", "+12% ACC, +10% All DEF, +35% CC Resist", true, true),
            )),
            MasterFocusBranchDef(2, "Zord Conduit", "Amplified Megazord readiness and energy throughput.", listOf(
                MasterFocusNodeDef("zordon_b2_n1", MasterId.ZORDON, 2, 1, "Zord Uplink", "Megazords start combat with +15 Charge and allies gain +4% ATK.", "+15 Zord Charge & +4% ATK"),
                MasterFocusNodeDef("zordon_b2_n2", MasterId.ZORDON, 2, 2, "Overdrive Transmit", "Increases Megazord and squad attack multiplier by +10%.", "+10% Squad/Zord ATK"),
                MasterFocusNodeDef("zordon_b2_n3", MasterId.ZORDON, 2, 3, "Titan Vanguard", "Megazord finishers grant a 20% team barrier and increase Max HP by +10%.", "20% Barrier & +10% HP", true),
                MasterFocusNodeDef("zordon_b2_n4", MasterId.ZORDON, 2, 4, "Zordon's Eternal Armada", "Increases Squad & Megazord Attack Power by +14%, Max HP by +10%, and grants +25 Starting Zord Charge.", "+14% ATK, +10% HP, +25 Zord Charge", true, true),
            )),
        ),

        MasterId.GOSEI to listOf(
            MasterFocusBranchDef(0, "Tectonic Bastion", "Earth defense passives.", listOf(
                MasterFocusNodeDef("gosei_b0_n1", MasterId.GOSEI, 0, 1, "Stone Armor", "Squad Physical Defense +8%.", "+8% DEF"),
                MasterFocusNodeDef("gosei_b0_n2", MasterId.GOSEI, 0, 2, "Granite Guard", "Armor Break duration reduced by 1 turn and Squad Defense +10%.", "-1 Armor Break & +10% DEF"),
                MasterFocusNodeDef("gosei_b0_n3", MasterId.GOSEI, 0, 3, "Earth Bastion", "When shielded, gain +15% damage reduction and +12% Special Defense.", "+15% Shield DR & +12% Spec DEF", true),
                MasterFocusNodeDef("gosei_b0_n4", MasterId.GOSEI, 0, 4, "Tectonic Sovereign Aegis", "Increases Squad Physical & Special Defense by +15% and Maximum HP by +10%.", "+15% Phys/Spec DEF & +10% HP", true, true),
            )),
            MasterFocusBranchDef(1, "Elemental Surge", "Elemental conflux amplification.", listOf(
                MasterFocusNodeDef("gosei_b1_n1", MasterId.GOSEI, 1, 1, "Spark of Nature", "Status effect damage over time +15% and Special Attack +6%.", "+15% DoT & +6% Spec ATK"),
                MasterFocusNodeDef("gosei_b1_n2", MasterId.GOSEI, 1, 2, "Gale Velocity", "Squad Speed +6.", "+6 Speed"),
                MasterFocusNodeDef("gosei_b1_n3", MasterId.GOSEI, 1, 3, "Prismatic Overload", "Exploiting weaknesses grants +4 bonus EP and increases Special Attack by +10%.", "+4 Weakness EP & +10% Spec ATK", true),
                MasterFocusNodeDef("gosei_b1_n4", MasterId.GOSEI, 1, 4, "Elemental Nexus Convergence", "Increases Squad Speed by +12, Special Attack by +14%, and elemental DoT potency by +25%.", "+12 SPD, +14% Spec ATK, +25% DoT", true, true),
            )),
            MasterFocusBranchDef(2, "Card Channeling", "Energy storage and efficiency.", listOf(
                MasterFocusNodeDef("gosei_b2_n1", MasterId.GOSEI, 2, 1, "Card Draw", "Basic attacks build +3 additional EP and allies start with +4 EP.", "+3 Basic EP & +4 Start EP"),
                MasterFocusNodeDef("gosei_b2_n2", MasterId.GOSEI, 2, 2, "Morphin Reserve", "Max EP capacity increased by +20.", "+20 Max EP"),
                MasterFocusNodeDef("gosei_b2_n3", MasterId.GOSEI, 2, 3, "Megaforce Awakening", "First special move costs 50% less EP and all move EP costs reduced by 1.", "-50% 1st Special & -1 EP Cost", true),
                MasterFocusNodeDef("gosei_b2_n4", MasterId.GOSEI, 2, 4, "Legendary Power Card Vault", "Increases Max EP capacity by +35, starting EP by +10, and reduces all move EP costs by 2.", "+35 Max EP, +10 Start EP, -2 EP Cost", true, true),
            )),
        ),

        MasterId.PRINCESS_SHAYLA to listOf(
            MasterFocusBranchDef(0, "Primal Symbiosis", "Animal Zord resonance.", listOf(
                MasterFocusNodeDef("shayla_b0_n1", MasterId.PRINCESS_SHAYLA, 0, 1, "Beast Kinship", "Squad ATK +6% when an Animal Zord is active.", "+6% ATK with Animal Zord"),
                MasterFocusNodeDef("shayla_b0_n2", MasterId.PRINCESS_SHAYLA, 0, 2, "Wild Roar", "Enemy turn speed reduced by 4 on wave start and Squad Speed +5.", "-4 Enemy SPD & +5 Squad SPD"),
                MasterFocusNodeDef("shayla_b0_n3", MasterId.PRINCESS_SHAYLA, 0, 3, "Apex Predator", "Critical strike chance increased by +8%.", "+8% Crit Chance", true),
                MasterFocusNodeDef("shayla_b0_n4", MasterId.PRINCESS_SHAYLA, 0, 4, "Sovereign of the Wild Zords", "Increases Squad Physical, Ranged, and Special ATK by +12% and Critical Strike Chance by +14%.", "+12% All ATK & +14% Crit", true, true),
            )),
            MasterFocusBranchDef(1, "Animarium Waters", "Regenerative sanctuary passives.", listOf(
                MasterFocusNodeDef("shayla_b1_n1", MasterId.PRINCESS_SHAYLA, 1, 1, "Spring Dew", "Squad regenerates 3% Max HP per combat round.", "3% Round HP Regen"),
                MasterFocusNodeDef("shayla_b1_n2", MasterId.PRINCESS_SHAYLA, 1, 2, "Purifying Mist", "50% chance to cleanse 1 debuff at turn start and Squad Max HP +8%.", "50% Cleanse & +8% HP"),
                MasterFocusNodeDef("shayla_b1_n3", MasterId.PRINCESS_SHAYLA, 1, 3, "Song of Resurgence", "Prevents lethal damage once per battle and regenerates 5% Max HP per round.", "Cheat Death & 5% Regen", true),
                MasterFocusNodeDef("shayla_b1_n4", MasterId.PRINCESS_SHAYLA, 1, 4, "Eternal Animarium Fountain", "Increases Squad Maximum HP by +14% and regenerates 7% Max HP every combat round.", "+14% Max HP & 7% Round Regen", true, true),
            )),
            MasterFocusBranchDef(2, "Lunar Crescent", "Moonlit agility and counter-strikes.", listOf(
                MasterFocusNodeDef("shayla_b2_n1", MasterId.PRINCESS_SHAYLA, 2, 1, "Moonshadow", "Evasion rate increased by +7%.", "+7% Evasion"),
                MasterFocusNodeDef("shayla_b2_n2", MasterId.PRINCESS_SHAYLA, 2, 2, "Wolf Fang", "Physical attacks pierce 10% enemy defense.", "+10% Armor Pierce"),
                MasterFocusNodeDef("shayla_b2_n3", MasterId.PRINCESS_SHAYLA, 2, 3, "Crescent Eclipse", "Dodging an attack grants +12 Morphin EP and increases Evasion by +9%.", "+12 Dodge EP & +9% Evasion", true),
                MasterFocusNodeDef("shayla_b2_n4", MasterId.PRINCESS_SHAYLA, 2, 4, "Full Moon Apex Instinct", "Increases Squad Evasion by +12%, Armor Pierce by +18%, and Squad Speed by +10.", "+12% EVA, +18% Pierce, +10 SPD", true, true),
            )),
        ),

        MasterId.CAPTAIN_MITCHELL to listOf(
            MasterFocusBranchDef(0, "Tactical Armor", "Rescue gear hardening.", listOf(
                MasterFocusNodeDef("mitchell_b0_n1", MasterId.CAPTAIN_MITCHELL, 0, 1, "Rescue Plating", "Ranged Defense +12%.", "+12% Ranged DEF"),
                MasterFocusNodeDef("mitchell_b0_n2", MasterId.CAPTAIN_MITCHELL, 0, 2, "Emergency Flare", "Enemy accuracy reduced by 5% and Squad Evasion +5%.", "-5% Enemy ACC & +5% EVA"),
                MasterFocusNodeDef("mitchell_b0_n3", MasterId.CAPTAIN_MITCHELL, 0, 3, "Titanium Alloy", "Damage taken while guarding reduced by 30% and Physical Defense +12%.", "-30% Guard DMG & +12% DEF", true),
                MasterFocusNodeDef("mitchell_b0_n4", MasterId.CAPTAIN_MITCHELL, 0, 4, "Aquabase Titanium Hull", "Increases Squad Ranged & Physical Defense by +18% and Maximum HP by +10%.", "+18% Ranged/Phys DEF & +10% HP", true, true),
            )),
            MasterFocusBranchDef(1, "Crisis Protocol", "Turn efficiency and counter-measures.", listOf(
                MasterFocusNodeDef("mitchell_b1_n1", MasterId.CAPTAIN_MITCHELL, 1, 1, "Rapid Response", "Squad Speed +8 on round 1.", "+8 Round 1 Speed"),
                MasterFocusNodeDef("mitchell_b1_n2", MasterId.CAPTAIN_MITCHELL, 1, 2, "Overdrive Battery", "Ultimate Energy generation increased by +15% and +6 starting EP.", "+15% Ult Gain & +6 EP"),
                MasterFocusNodeDef("mitchell_b1_n3", MasterId.CAPTAIN_MITCHELL, 1, 3, "Code Red Vanguard", "When any ally drops below 25% HP, all allies gain +20% ATK; passive +8% ATK.", "+20% Clutch ATK & +8% ATK", true),
                MasterFocusNodeDef("mitchell_b1_n4", MasterId.CAPTAIN_MITCHELL, 1, 4, "Lightspeed Command Overclock", "Increases Squad Speed by +14, Accuracy by +10%, and Ultimate Energy gain by +20%.", "+14 SPD, +10% ACC, +20% Ult Gain", true, true),
            )),
            MasterFocusBranchDef(2, "Rescue Arsenal", "Heavy firepower and munitions.", listOf(
                MasterFocusNodeDef("mitchell_b2_n1", MasterId.CAPTAIN_MITCHELL, 2, 1, "Calibrated Laser", "Ranged attack damage +8%.", "+8% Ranged DMG"),
                MasterFocusNodeDef("mitchell_b2_n2", MasterId.CAPTAIN_MITCHELL, 2, 2, "Heavy Munitions", "Burn and explosive effects deal +20% damage and Ranged ATK +10%.", "+20% Burn & +10% Ranged ATK"),
                MasterFocusNodeDef("mitchell_b2_n3", MasterId.CAPTAIN_MITCHELL, 2, 3, "Solar Cannon Overload", "Zord beam cannons and Ranger attacks ignore 15% of target defense.", "+15% Armor Pierce", true),
                MasterFocusNodeDef("mitchell_b2_n4", MasterId.CAPTAIN_MITCHELL, 2, 4, "Max Solar Array Overdrive", "Increases Squad Ranged Attack by +16% and pierces 20% of enemy Defense on all attacks.", "+16% Ranged ATK & +20% Armor Pierce", true, true),
            )),
        ),

        MasterId.DIMITRIA to listOf(
            MasterFocusBranchDef(0, "Clarity of Mind", "Efficient energy and decision advantage.", listOf(
                MasterFocusNodeDef("dimitria_b0_n1", MasterId.DIMITRIA, 0, 1, "Calm Reflection", "All move EP costs reduced by 2.", "-2 All Move EP Cost"),
                MasterFocusNodeDef("dimitria_b0_n2", MasterId.DIMITRIA, 0, 2, "Mind Mirror", "Damage dealt to targets with active debuffs +12% and Special ATK +8%.", "+12% vs Debuffed & +8% Spec ATK"),
                MasterFocusNodeDef("dimitria_b0_n3", MasterId.DIMITRIA, 0, 3, "Inquiris Transcendence", "Special attacks have a 25% EP refund chance and move EP costs reduced by 3.", "25% Refund & -3 EP Cost", true),
                MasterFocusNodeDef("dimitria_b0_n4", MasterId.DIMITRIA, 0, 4, "Oracle of Perfect Efficiency", "Reduces all move EP costs by 4 and grants +10 starting Morphin EP to all allies.", "-4 Move EP Cost & +10 Start EP", true, true),
            )),
            MasterFocusBranchDef(1, "Radiant Column", "Crystalline energy and purification.", listOf(
                MasterFocusNodeDef("dimitria_b1_n1", MasterId.DIMITRIA, 1, 1, "Prismatic Shield", "Squad Special Defense +10%.", "+10% Special DEF"),
                MasterFocusNodeDef("dimitria_b1_n2", MasterId.DIMITRIA, 1, 2, "Lustral Water", "Incoming healing +15% and 3% HP round regeneration.", "+15% Healing & 3% Regen"),
                MasterFocusNodeDef("dimitria_b1_n3", MasterId.DIMITRIA, 1, 3, "Aura of Inquiris", "All allies resist EP Disruption and gain +14% Special Defense.", "EP Immunity & +14% Spec DEF", true),
                MasterFocusNodeDef("dimitria_b1_n4", MasterId.DIMITRIA, 1, 4, "Crystalline Sanctum of Inquiris", "Increases Squad Special Defense by +18%, Max HP by +10%, and regenerates 5% HP each round.", "+18% Spec DEF, +10% HP, 5% Regen", true, true),
            )),
            MasterFocusBranchDef(2, "Solar Horizon", "High-velocity insight and precision.", listOf(
                MasterFocusNodeDef("dimitria_b2_n1", MasterId.DIMITRIA, 2, 1, "Solar Sight", "Squad Critical Strike rate +6%.", "+6% Crit Chance"),
                MasterFocusNodeDef("dimitria_b2_n2", MasterId.DIMITRIA, 2, 2, "Insight Acceleration", "Squad turn speed +7.", "+7 Speed"),
                MasterFocusNodeDef("dimitria_b2_n3", MasterId.DIMITRIA, 2, 3, "Cosmic Enlightenment", "Exploiting weaknesses deals +25% bonus crit damage and Critical Strike rate +9%.", "+25% Weakness Crit & +9% Crit", true),
                MasterFocusNodeDef("dimitria_b2_n4", MasterId.DIMITRIA, 2, 4, "Solaris Cosmic Apex", "Increases Squad Critical Strike rate by +12%, Speed by +12, and Special Attack by +12%.", "+12% Crit, +12 SPD, +12% Spec ATK", true, true),
            )),
        ),
    )

    // Terra Venture Master Reward Shop offerings (NO SEPARATE CURRENCY - Master Levels are progression gates)
    val rewardsByMaster: Map<MasterId, List<MasterRewardItemDef>> = mapOf(
        MasterId.MASTER_KAKU to MorphinMasterOverhaulCatalog.buildMilestoneRewardsForMaster(
            master = MasterId.MASTER_KAKU,
            prefix = "kaku",
            gemColor = GemColor.GREEN,
            lv20Reward = MasterRewardItemDef(
                id = "kaku_rew_lv2_title",
                masterId = MasterId.MASTER_KAKU,
                requiredLevel = 20,
                title = "Title: Disciple of Qi",
                subtitle = "Earned at Master Kaku Level 20. Includes +4,000 Coins, +30 Creds & +30 Green Crystals.",
                category = MasterRewardCategory.TITLE,
                targetId = "title_disciple_qi",
            ),
            lv40Reward = MasterRewardItemDef(
                id = "kaku_rew_lv4_weapon",
                masterId = MasterId.MASTER_KAKU,
                requiredLevel = 40,
                title = "Hermes Shield Weapon Blueprint",
                subtitle = "Earned at Level 40. Sacred vanguard shield worn on the left forearm with Hermes Aegis Deflection (+7,500 Coins, +16 Cores).",
                category = MasterRewardCategory.WEAPON,
                targetId = "wpn_turtle_hermes",
            ),
            lv60Reward = MasterRewardItemDef(
                id = "kaku_rew_lv6_insignia",
                masterId = MasterId.MASTER_KAKU,
                requiredLevel = 60,
                title = "Master Kaku Lotus Insignia & Archives",
                subtitle = "Earned at Level 60. Exclusive Master profile emblem and unlocked dojo dialogue lore (+12,000 Coins, +65 Creds).",
                category = MasterRewardCategory.INSIGNIA,
                targetId = "insignia_kaku_lotus",
            ),
            lv80Reward = MasterRewardItemDef(
                id = "kaku_rew_lv8_zord",
                masterId = MasterId.MASTER_KAKU,
                requiredLevel = 80,
                title = "Exclusive Zord: Tor the Shuttle Zord",
                subtitle = "Earned at Level 80. Heavy emerald-and-gold turtle carrier mecha with dual deck cannons and full Zord progression (+20,000 Coins, +35 Alloys).",
                category = MasterRewardCategory.EXCLUSIVE_ZORD,
                isExclusiveZord = true,
                targetId = "zord_tor_shuttle",
            ),
            lv100RangerReward = MasterRewardItemDef(
                id = "kaku_rew_lv10_ranger",
                masterId = MasterId.MASTER_KAKU,
                requiredLevel = 100,
                title = "Exclusive Ranger: Original Turtle Ranger",
                subtitle = "Earned at Level 100. Original Master-exclusive Ranger paired with Tor and Hermes. Features full 3-move combat kit (+35,000 Coins, +1,200 Crystals).",
                category = MasterRewardCategory.EXCLUSIVE_RANGER,
                isExclusiveRanger = true,
                targetId = "ranger_turtle",
            ),
            lv100LegacyReward = MasterRewardItemDef(
                id = "kaku_rew_legacy_capstone",
                masterId = MasterId.MASTER_KAKU,
                requiredLevel = 100,
                title = "Master Kaku 100% Qi Legacy Capstone",
                subtitle = "Permanently retained legacy reward for Level 100 + all 50 challenges: Account Title 'Grandmaster of the Morphin Turtle' + permanent +3% global squad armor.",
                category = MasterRewardCategory.LEGACY,
                isLegacy = true,
                targetId = "legacy_master_kaku",
            ),
            vfxId = "vfx_master_kaku_heavenly_qi_lotus",
            vfxTitle = "Master Kaku's Heavenly Qi Lotus",
            vfxSubtitle = "Transcendent Tor-emerald lotus mandalas and gilded Dairanger Qi shockrings on impact",
        ),
        MasterId.ZORDON to MorphinMasterOverhaulCatalog.buildMilestoneRewardsForMaster(
            master = MasterId.ZORDON,
            prefix = "zordon",
            gemColor = GemColor.BLACK,
            lv20Reward = MasterRewardItemDef("zordon_rew_lv2", MasterId.ZORDON, 20, "Title: Eltar Initiate", "Level 20 Reward (+4,000 Coins, +30 Creds & +30 Black Crystals).", MasterRewardCategory.TITLE, targetId = "title_eltar_initiate"),
            lv40Reward = MasterRewardItemDef("zordon_rew_lv4", MasterId.ZORDON, 40, "Astro Blaster Alternate Blueprint", "Level 40 Weapon Reward (+7,500 Coins, +16 Cores).", MasterRewardCategory.WEAPON, targetId = "wpn_astro_alt"),
            lv60Reward = MasterRewardItemDef("zordon_rew_lv6", MasterId.ZORDON, 60, "Zordon's Wisdom Insignia", "Level 60 Insignia Reward (+12,000 Coins, +65 Creds).", MasterRewardCategory.INSIGNIA, targetId = "insignia_zordon"),
            lv80Reward = MasterRewardItemDef("zordon_rew_lv8", MasterId.ZORDON, 80, "Exclusive Zord: Artillatron (Proposed)", "Level 80 Proposed Master-exclusive Zord reward (+20,000 Coins, +35 Alloys).", MasterRewardCategory.EXCLUSIVE_ZORD, isExclusiveZord = true, targetId = "zord_artillatron"),
            lv100RangerReward = MasterRewardItemDef("zordon_rew_lv10", MasterId.ZORDON, 100, "Exclusive Ranger: Phantom Ranger (Proposed)", "Level 100 Proposed Master-exclusive Ranger reward (+35,000 Coins, +1,200 Crystals).", MasterRewardCategory.EXCLUSIVE_RANGER, isExclusiveRanger = true, targetId = "ranger_phantom"),
            lv100LegacyReward = MasterRewardItemDef("zordon_rew_legacy", MasterId.ZORDON, 100, "Zordon 100% Morphin Legacy Capstone", "Permanent +3% Squad Combo DMG & Legacy Title for Level 100 + all 50 challenges.", MasterRewardCategory.LEGACY, isLegacy = true, targetId = "legacy_zordon"),
            vfxId = "vfx_master_zordon_eltar_resonance",
            vfxTitle = "Zordon's Eltarian Plasma Halo",
            vfxSubtitle = "Sacred Eltarian command-tube cyan plasma halos and golden warp vectors on every Ranger strike",
        ),
        MasterId.GOSEI to MorphinMasterOverhaulCatalog.buildMilestoneRewardsForMaster(
            master = MasterId.GOSEI,
            prefix = "gosei",
            gemColor = GemColor.YELLOW,
            lv20Reward = MasterRewardItemDef("gosei_rew_lv2", MasterId.GOSEI, 20, "Title: Earth Defender", "Level 20 Reward (+4,000 Coins, +30 Creds & +30 Solar Crystals).", MasterRewardCategory.TITLE, targetId = "title_earth_defender"),
            lv40Reward = MasterRewardItemDef("gosei_rew_lv4", MasterId.GOSEI, 40, "Gosei Great Saber Blueprint", "Level 40 Weapon Reward (+7,500 Coins, +16 Cores).", MasterRewardCategory.WEAPON, targetId = "wpn_gosei_saber"),
            lv60Reward = MasterRewardItemDef("gosei_rew_lv6", MasterId.GOSEI, 60, "Guardian Head Insignia", "Level 60 Insignia Reward (+12,000 Coins, +65 Creds).", MasterRewardCategory.INSIGNIA, targetId = "insignia_gosei"),
            lv80Reward = MasterRewardItemDef("gosei_rew_lv8", MasterId.GOSEI, 80, "Exclusive Zord: Groundion (Proposed)", "Level 80 Proposed Master-exclusive Zord reward (+20,000 Coins, +35 Alloys).", MasterRewardCategory.EXCLUSIVE_ZORD, isExclusiveZord = true, targetId = "zord_groundion"),
            lv100RangerReward = MasterRewardItemDef("gosei_rew_lv10", MasterId.GOSEI, 100, "Exclusive Ranger: Gosei Knight (Proposed)", "Level 100 Proposed Master-exclusive Ranger reward (+35,000 Coins, +1,200 Crystals).", MasterRewardCategory.EXCLUSIVE_RANGER, isExclusiveRanger = true, targetId = "ranger_gosei_knight"),
            lv100LegacyReward = MasterRewardItemDef("gosei_rew_legacy", MasterId.GOSEI, 100, "Gosei 100% Earth Legacy Capstone", "Permanent +3% Squad DEF & Legacy Title for Level 100 + all 50 challenges.", MasterRewardCategory.LEGACY, isLegacy = true, targetId = "legacy_gosei"),
            vfxId = "vfx_master_gosei_tectonic_prism",
            vfxTitle = "Gosei's Guardian Earth Prism",
            vfxSubtitle = "Crystalline Gosei Tensouder cards, golden stone runes, and emerald elemental shockwaves",
        ),
        MasterId.PRINCESS_SHAYLA to MorphinMasterOverhaulCatalog.buildMilestoneRewardsForMaster(
            master = MasterId.PRINCESS_SHAYLA,
            prefix = "shayla",
            gemColor = GemColor.GREEN,
            lv20Reward = MasterRewardItemDef("shayla_rew_lv2", MasterId.PRINCESS_SHAYLA, 20, "Title: Animarium Guardian", "Level 20 Reward (+4,000 Coins, +30 Creds & +30 Green Crystals).", MasterRewardCategory.TITLE, targetId = "title_animarium_guardian"),
            lv40Reward = MasterRewardItemDef("shayla_rew_lv4", MasterId.PRINCESS_SHAYLA, 40, "Lunar Cue Weapon Blueprint", "Level 40 Weapon Reward (+7,500 Coins, +16 Cores).", MasterRewardCategory.WEAPON, targetId = "wpn_lunar_cue"),
            lv60Reward = MasterRewardItemDef("shayla_rew_lv6", MasterId.PRINCESS_SHAYLA, 60, "Sacred Spring Insignia", "Level 60 Insignia Reward (+12,000 Coins, +65 Creds).", MasterRewardCategory.INSIGNIA, targetId = "insignia_shayla"),
            lv80Reward = MasterRewardItemDef("shayla_rew_lv8", MasterId.PRINCESS_SHAYLA, 80, "Exclusive Zord: Predazord (Proposed)", "Level 80 Proposed Master-exclusive Zord reward (+20,000 Coins, +35 Alloys).", MasterRewardCategory.EXCLUSIVE_ZORD, isExclusiveZord = true, targetId = "zord_predazord"),
            lv100RangerReward = MasterRewardItemDef("shayla_rew_lv10", MasterId.PRINCESS_SHAYLA, 100, "Exclusive Ranger: Lunar Wolf (Proposed)", "Level 100 Proposed Master-exclusive Ranger reward (+35,000 Coins, +1,200 Crystals).", MasterRewardCategory.EXCLUSIVE_RANGER, isExclusiveRanger = true, targetId = "ranger_lunar_wolf"),
            lv100LegacyReward = MasterRewardItemDef("shayla_rew_legacy", MasterId.PRINCESS_SHAYLA, 100, "Shayla 100% Wild Legacy Capstone", "Permanent +3% Squad HP & Legacy Title for Level 100 + all 50 challenges.", MasterRewardCategory.LEGACY, isLegacy = true, targetId = "legacy_shayla"),
            vfxId = "vfx_master_shayla_animarium_bloom",
            vfxTitle = "Princess Shayla's Animarium Wild Bloom",
            vfxSubtitle = "Sacred Spring emerald aura petals, floating golden deer motes, and crescent waterfall trails",
        ),
        MasterId.CAPTAIN_MITCHELL to MorphinMasterOverhaulCatalog.buildMilestoneRewardsForMaster(
            master = MasterId.CAPTAIN_MITCHELL,
            prefix = "mitchell",
            gemColor = GemColor.RED,
            lv20Reward = MasterRewardItemDef("mitchell_rew_lv2", MasterId.CAPTAIN_MITCHELL, 20, "Title: Lightspeed Specialist", "Level 20 Reward (+4,000 Coins, +30 Creds & +30 Red Crystals).", MasterRewardCategory.TITLE, targetId = "title_lightspeed_specialist"),
            lv40Reward = MasterRewardItemDef("mitchell_rew_lv4", MasterId.CAPTAIN_MITCHELL, 40, "Titanium Laser Blueprint", "Level 40 Signature Weapon Blueprint — empowers Titanium Ranger's Titanium Laser (+1 Weapon Rank, +7,500 Coins, +16 Cores).", MasterRewardCategory.WEAPON, targetId = "wpn_titanium_laser"),
            lv60Reward = MasterRewardItemDef("mitchell_rew_lv6", MasterId.CAPTAIN_MITCHELL, 60, "Aquabase Siren Insignia", "Level 60 Insignia Reward (+12,000 Coins, +65 Creds).", MasterRewardCategory.INSIGNIA, targetId = "insignia_mitchell"),
            lv80Reward = MasterRewardItemDef("mitchell_rew_lv8", MasterId.CAPTAIN_MITCHELL, 80, "Exclusive Zord: Max Solarzord", "Level 80 Master-exclusive Zord reward — unlocks Max Solarzord (Space Shuttle & Warrior Mode) + 25 Shards (+20,000 Coins, +35 Alloys).", MasterRewardCategory.EXCLUSIVE_ZORD, isExclusiveZord = true, targetId = "zord_max_solarzord"),
            lv100RangerReward = MasterRewardItemDef("mitchell_rew_lv10", MasterId.CAPTAIN_MITCHELL, 100, "Exclusive Ranger: Titanium Ranger", "Level 100 Master-exclusive Lightspeed Rescue Vanguard reward — unlocks Titanium Ranger + 20 Shards (+35,000 Coins, +1,200 Crystals).", MasterRewardCategory.EXCLUSIVE_RANGER, isExclusiveRanger = true, targetId = "ranger_titanium"),
            lv100LegacyReward = MasterRewardItemDef("mitchell_rew_legacy", MasterId.CAPTAIN_MITCHELL, 100, "Mitchell 100% Rescue Legacy Capstone", "Permanent +3% Squad Ranged DEF & Legacy Title for Level 100 + all 50 challenges.", MasterRewardCategory.LEGACY, isLegacy = true, targetId = "legacy_mitchell"),
            vfxId = "vfx_master_mitchell_lightspeed_siren",
            vfxTitle = "Captain Mitchell's Lightspeed Solar Siren",
            vfxSubtitle = "Aquabase crimson rescue strobes, titanium vector chevrons, and golden solar corona bursts",
        ),
        MasterId.DIMITRIA to MorphinMasterOverhaulCatalog.buildMilestoneRewardsForMaster(
            master = MasterId.DIMITRIA,
            prefix = "dimitria",
            gemColor = GemColor.GOLD,
            lv20Reward = MasterRewardItemDef("dimitria_rew_lv2", MasterId.DIMITRIA, 20, "Title: Inquiris Seeker", "Level 20 Reward (+4,000 Coins, +30 Creds & +30 Gold Crystals).", MasterRewardCategory.TITLE, targetId = "title_inquiris_seeker"),
            lv40Reward = MasterRewardItemDef("dimitria_rew_lv4", MasterId.DIMITRIA, 40, "Solar Streak Conductor Blueprint", "Level 40 Weapon Reward (+7,500 Coins, +16 Cores).", MasterRewardCategory.WEAPON, targetId = "wpn_solar_conductor"),
            lv60Reward = MasterRewardItemDef("dimitria_rew_lv6", MasterId.DIMITRIA, 60, "Crystalline Oracle Insignia", "Level 60 Insignia Reward (+12,000 Coins, +65 Creds).", MasterRewardCategory.INSIGNIA, targetId = "insignia_dimitria"),
            lv80Reward = MasterRewardItemDef("dimitria_rew_lv8", MasterId.DIMITRIA, 80, "Exclusive Zord: Solar Streak (Proposed)", "Level 80 Proposed Master-exclusive Zord reward (+20,000 Coins, +35 Alloys).", MasterRewardCategory.EXCLUSIVE_ZORD, isExclusiveZord = true, targetId = "zord_solaris_titan"),
            lv100RangerReward = MasterRewardItemDef("dimitria_rew_lv10", MasterId.DIMITRIA, 100, "Exclusive Ranger: Solaris Knight (Proposed)", "Level 100 Proposed Master-exclusive Ranger reward (+35,000 Coins, +1,200 Crystals).", MasterRewardCategory.EXCLUSIVE_RANGER, isExclusiveRanger = true, targetId = "mystic_gold"),
            lv100LegacyReward = MasterRewardItemDef("dimitria_rew_legacy", MasterId.DIMITRIA, 100, "Dimitria 100% Oracle Legacy Capstone", "Permanent -2 Squad EP Cost & Legacy Title for Level 100 + all 50 challenges.", MasterRewardCategory.LEGACY, isLegacy = true, targetId = "legacy_dimitria"),
            vfxId = "vfx_master_dimitria_inquiris_aurora",
            vfxTitle = "Dimitria's Inquiris Oracle Aurora",
            vfxSubtitle = "Iridescent Inquiris veil ripples, violet-cyan crystalline fractals, and solar harmonic arcs",
        ),
    )

    fun rawMasterLevel(masterId: MasterId, profile: PlayerProfile): Int {
        val isCommitted = masterId.matchesId(profile.activeMasterId)
        val hasStarted = isCommitted ||
            profile.committedMasterIds.any { masterId.matchesId(it) } ||
            profile.completedMasterIds.any { masterId.matchesId(it) } ||
            profile.masterLevels.keys.any { masterId.matchesId(it) }
        val storedLevel = profile.masterLevels.entries
            .filter { (k, _) -> masterId.matchesId(k) }
            .maxOfOrNull { it.value }
        return (storedLevel ?: if (hasStarted) 1L else 0L)
            .toInt()
            .coerceIn(0, MAX_MASTER_LEVEL)
    }

    fun isMasterCompleted(
        masterId: MasterId,
        profile: PlayerProfile,
        dayKey: String = currentDailyKey(),
        weekKey: String = currentWeeklyKey(),
    ): Boolean {
        if (profile.completedMasterIds.any { masterId.matchesId(it) }) return true
        val rawLvl = rawMasterLevel(masterId, profile)
        if (rawLvl < MAX_MASTER_LEVEL) return false
        val permanentChallenges = challengesFor(masterId, MasterChallengeCadence.PERMANENT)
        if (permanentChallenges.isEmpty()) return false
        return permanentChallenges.all {
            isChallengeCompleted(it, profile.completedMasterChallengeIds, dayKey, weekKey)
        }
    }

    fun effectiveMasterLevel(
        masterId: MasterId,
        profile: PlayerProfile,
        dayKey: String = currentDailyKey(),
        weekKey: String = currentWeeklyKey(),
    ): Int {
        if (isMasterCompleted(masterId, profile, dayKey, weekKey)) return MAX_MASTER_LEVEL
        return rawMasterLevel(masterId, profile)
    }

    fun isRewardUnlocked(
        reward: MasterRewardItemDef,
        profile: PlayerProfile,
        dayKey: String = currentDailyKey(),
        weekKey: String = currentWeeklyKey(),
    ): Boolean {
        val completed = isMasterCompleted(reward.masterId, profile, dayKey, weekKey)
        if (reward.isLegacy) return completed
        return completed || effectiveMasterLevel(reward.masterId, profile, dayKey, weekKey) >= reward.requiredLevel
    }

    fun evaluateCombatBonuses(profile: PlayerProfile): MasterCombatPassiveBonuses {
        var mods = AdditiveStatModifiers.ZERO
        var critBonus = 0
        var evasionBonus = 0
        var startEp = 0
        var maxEp = 0
        var epCostReduction = 0
        var armorPierce = 0f
        var comboDamage = 0f
        var roundRegen = 0f

        // 1. Permanent Legacy Capstones from 100% Completed Masters
        MasterId.entries.forEach { master ->
            if (isMasterCompleted(master, profile)) {
                when (master) {
                    MasterId.MASTER_KAKU -> {
                        mods += AdditiveStatModifiers(defensePct = 0.03f, rangedDefensePct = 0.03f, specialDefensePct = 0.03f)
                    }
                    MasterId.ZORDON -> comboDamage += 0.03f
                    MasterId.GOSEI -> mods += AdditiveStatModifiers(defensePct = 0.03f)
                    MasterId.PRINCESS_SHAYLA -> mods += AdditiveStatModifiers(hpPct = 0.03f)
                    MasterId.CAPTAIN_MITCHELL -> mods += AdditiveStatModifiers(rangedDefensePct = 0.03f)
                    MasterId.DIMITRIA -> epCostReduction += 2
                }
            }
        }

        // 2. Active Committed Master's Selected Focus Tree Passive (scaled 1.0x..2.0x across Levels 1..100)
        val activeMaster = MasterId.fromIdOrNull(profile.activeMasterId)
        val activeLevel = if (activeMaster != null) {
            effectiveMasterLevel(activeMaster, profile).coerceIn(1, MAX_MASTER_LEVEL)
        } else {
            0
        }
        val scale = passiveScaleMultiplier(activeLevel)
        if (activeMaster != null) {
            val nodeId = profile.activeMasterFocusNodes[activeMaster.id].orEmpty()
            val node = findFocusNode(activeMaster, nodeId)
            if (node != null && activeLevel >= node.requiredLevel) {
                when (node.id) {
                    // Master Kaku (Tiers 1..4)
                    "kaku_b0_n1" -> mods += AdditiveStatModifiers(defensePct = 0.08f * scale)
                    "kaku_b0_n2" -> mods += AdditiveStatModifiers(defensePct = 0.10f * scale)
                    "kaku_b0_n3" -> mods += AdditiveStatModifiers(defensePct = 0.11f * scale, specialDefensePct = 0.11f * scale)
                    "kaku_b0_n4" -> mods += AdditiveStatModifiers(defensePct = 0.14f * scale, rangedDefensePct = 0.14f * scale, specialDefensePct = 0.14f * scale)
                    "kaku_b1_n1" -> startEp += (4f * scale).toInt()
                    "kaku_b1_n2" -> mods += AdditiveStatModifiers(attackPct = 0.08f * scale)
                    "kaku_b1_n3" -> mods += AdditiveStatModifiers(specialDefensePct = 0.10f * scale)
                    "kaku_b1_n4" -> {
                        startEp += (8f * scale).toInt()
                        mods += AdditiveStatModifiers(attackPct = 0.12f * scale, specialAttackPct = 0.12f * scale)
                    }
                    "kaku_b2_n1" -> mods += AdditiveStatModifiers(hpPct = 0.10f * scale)
                    "kaku_b2_n2" -> mods += AdditiveStatModifiers(hpPct = 0.12f * scale)
                    "kaku_b2_n3" -> roundRegen += 0.06f * scale
                    "kaku_b2_n4" -> {
                        mods += AdditiveStatModifiers(hpPct = 0.18f * scale)
                        roundRegen += 0.08f * scale
                    }

                    // Zordon (Tiers 1..4)
                    "zordon_b0_n1" -> comboDamage += 0.12f * scale
                    "zordon_b0_n2" -> startEp += (5f * scale).toInt()
                    "zordon_b0_n3" -> comboDamage += 0.16f * scale
                    "zordon_b0_n4" -> {
                        comboDamage += 0.22f * scale
                        startEp += (12f * scale).toInt()
                    }
                    "zordon_b1_n1" -> mods += AdditiveStatModifiers(accuracyFlat = (6f * scale).toInt())
                    "zordon_b1_n2" -> mods += AdditiveStatModifiers(defensePct = 0.06f * scale, rangedDefensePct = 0.06f * scale, specialDefensePct = 0.06f * scale)
                    "zordon_b1_n3" -> mods += AdditiveStatModifiers(accuracyFlat = (9f * scale).toInt())
                    "zordon_b1_n4" -> mods += AdditiveStatModifiers(
                        accuracyFlat = (12f * scale).toInt(),
                        defensePct = 0.10f * scale,
                        rangedDefensePct = 0.10f * scale,
                        specialDefensePct = 0.10f * scale,
                    )
                    "zordon_b2_n1" -> mods += AdditiveStatModifiers(attackPct = 0.04f * scale)
                    "zordon_b2_n2" -> mods += AdditiveStatModifiers(attackPct = 0.10f * scale, rangedAttackPct = 0.10f * scale, specialAttackPct = 0.10f * scale)
                    "zordon_b2_n3" -> mods += AdditiveStatModifiers(hpPct = 0.10f * scale)
                    "zordon_b2_n4" -> mods += AdditiveStatModifiers(
                        attackPct = 0.14f * scale,
                        rangedAttackPct = 0.14f * scale,
                        specialAttackPct = 0.14f * scale,
                        hpPct = 0.10f * scale,
                    )

                    // Gosei (Tiers 1..4)
                    "gosei_b0_n1" -> mods += AdditiveStatModifiers(defensePct = 0.08f * scale)
                    "gosei_b0_n2" -> mods += AdditiveStatModifiers(defensePct = 0.10f * scale)
                    "gosei_b0_n3" -> mods += AdditiveStatModifiers(specialDefensePct = 0.12f * scale)
                    "gosei_b0_n4" -> mods += AdditiveStatModifiers(defensePct = 0.15f * scale, specialDefensePct = 0.15f * scale, hpPct = 0.10f * scale)
                    "gosei_b1_n1" -> mods += AdditiveStatModifiers(specialAttackPct = 0.06f * scale)
                    "gosei_b1_n2" -> mods += AdditiveStatModifiers(speedFlat = (6f * scale).toInt())
                    "gosei_b1_n3" -> mods += AdditiveStatModifiers(specialAttackPct = 0.10f * scale)
                    "gosei_b1_n4" -> mods += AdditiveStatModifiers(speedFlat = (12f * scale).toInt(), specialAttackPct = 0.14f * scale)
                    "gosei_b2_n1" -> startEp += (4f * scale).toInt()
                    "gosei_b2_n2" -> maxEp += (20f * scale).toInt()
                    "gosei_b2_n3" -> epCostReduction += (1f * scale).toInt().coerceAtLeast(1)
                    "gosei_b2_n4" -> {
                        maxEp += (35f * scale).toInt()
                        startEp += (10f * scale).toInt()
                        epCostReduction += (2f * scale).toInt()
                    }

                    // Princess Shayla (Tiers 1..4)
                    "shayla_b0_n1" -> mods += AdditiveStatModifiers(attackPct = 0.06f * scale, rangedAttackPct = 0.06f * scale, specialAttackPct = 0.06f * scale)
                    "shayla_b0_n2" -> mods += AdditiveStatModifiers(speedFlat = (5f * scale).toInt())
                    "shayla_b0_n3" -> critBonus += (8f * scale).toInt()
                    "shayla_b0_n4" -> {
                        mods += AdditiveStatModifiers(attackPct = 0.12f * scale, rangedAttackPct = 0.12f * scale, specialAttackPct = 0.12f * scale)
                        critBonus += (14f * scale).toInt()
                    }
                    "shayla_b1_n1" -> roundRegen += 0.03f * scale
                    "shayla_b1_n2" -> mods += AdditiveStatModifiers(hpPct = 0.08f * scale)
                    "shayla_b1_n3" -> roundRegen += 0.05f * scale
                    "shayla_b1_n4" -> {
                        mods += AdditiveStatModifiers(hpPct = 0.14f * scale)
                        roundRegen += 0.07f * scale
                    }
                    "shayla_b2_n1" -> evasionBonus += (7f * scale).toInt()
                    "shayla_b2_n2" -> armorPierce += 0.10f * scale
                    "shayla_b2_n3" -> evasionBonus += (9f * scale).toInt()
                    "shayla_b2_n4" -> {
                        evasionBonus += (12f * scale).toInt()
                        mods += AdditiveStatModifiers(speedFlat = (10f * scale).toInt())
                        armorPierce += 0.18f * scale
                    }

                    // Captain Mitchell (Tiers 1..4)
                    "mitchell_b0_n1" -> mods += AdditiveStatModifiers(rangedDefensePct = 0.12f * scale)
                    "mitchell_b0_n2" -> evasionBonus += (5f * scale).toInt()
                    "mitchell_b0_n3" -> mods += AdditiveStatModifiers(defensePct = 0.12f * scale)
                    "mitchell_b0_n4" -> mods += AdditiveStatModifiers(rangedDefensePct = 0.18f * scale, defensePct = 0.18f * scale, hpPct = 0.10f * scale)
                    "mitchell_b1_n1" -> mods += AdditiveStatModifiers(speedFlat = (8f * scale).toInt())
                    "mitchell_b1_n2" -> startEp += (6f * scale).toInt()
                    "mitchell_b1_n3" -> mods += AdditiveStatModifiers(attackPct = 0.08f * scale, rangedAttackPct = 0.08f * scale)
                    "mitchell_b1_n4" -> mods += AdditiveStatModifiers(speedFlat = (14f * scale).toInt(), accuracyFlat = (10f * scale).toInt())
                    "mitchell_b2_n1" -> mods += AdditiveStatModifiers(rangedAttackPct = 0.08f * scale)
                    "mitchell_b2_n2" -> mods += AdditiveStatModifiers(rangedAttackPct = 0.10f * scale)
                    "mitchell_b2_n3" -> armorPierce += 0.15f * scale
                    "mitchell_b2_n4" -> {
                        mods += AdditiveStatModifiers(rangedAttackPct = 0.16f * scale)
                        armorPierce += 0.20f * scale
                    }

                    // Dimitria (Tiers 1..4)
                    "dimitria_b0_n1" -> epCostReduction += (2f * scale).toInt()
                    "dimitria_b0_n2" -> mods += AdditiveStatModifiers(specialAttackPct = 0.08f * scale)
                    "dimitria_b0_n3" -> epCostReduction += (3f * scale).toInt()
                    "dimitria_b0_n4" -> {
                        epCostReduction += (4f * scale).toInt()
                        startEp += (10f * scale).toInt()
                    }
                    "dimitria_b1_n1" -> mods += AdditiveStatModifiers(specialDefensePct = 0.10f * scale)
                    "dimitria_b1_n2" -> roundRegen += 0.03f * scale
                    "dimitria_b1_n3" -> mods += AdditiveStatModifiers(specialDefensePct = 0.14f * scale)
                    "dimitria_b1_n4" -> {
                        mods += AdditiveStatModifiers(specialDefensePct = 0.18f * scale, hpPct = 0.10f * scale)
                        roundRegen += 0.05f * scale
                    }
                    "dimitria_b2_n1" -> critBonus += (6f * scale).toInt()
                    "dimitria_b2_n2" -> mods += AdditiveStatModifiers(speedFlat = (7f * scale).toInt())
                    "dimitria_b2_n3" -> critBonus += (9f * scale).toInt()
                    "dimitria_b2_n4" -> {
                        critBonus += (12f * scale).toInt()
                        mods += AdditiveStatModifiers(speedFlat = (12f * scale).toInt(), specialAttackPct = 0.12f * scale)
                    }
                }
            }
        }

        return MasterCombatPassiveBonuses(
            statModifiers = mods,
            critBonusPct = critBonus,
            evasionBonusPct = evasionBonus,
            startEpBonus = startEp,
            maxEpBonus = maxEp,
            epCostReduction = epCostReduction,
            armorPiercePct = armorPierce,
            comboDamageBonusPct = comboDamage,
            roundHpRegenPct = roundRegen,
            passiveScaleMultiplier = scale,
        )
    }

    fun computeSnapshot(
        masterId: MasterId,
        profile: PlayerProfile,
        dayKey: String = currentDailyKey(),
        weekKey: String = currentWeeklyKey(),
    ): MasterProgressSnapshot {
        val isCommitted = masterId.matchesId(profile.activeMasterId)
        val hasStarted = isCommitted ||
            profile.committedMasterIds.any { masterId.matchesId(it) } ||
            profile.completedMasterIds.any { masterId.matchesId(it) } ||
            profile.masterLevels.keys.any { masterId.matchesId(it) }
        val permanentChallenges = challengesFor(masterId, MasterChallengeCadence.PERMANENT)
        val dailyChallenges = challengesFor(masterId, MasterChallengeCadence.DAILY)
        val weeklyChallenges = challengesFor(masterId, MasterChallengeCadence.WEEKLY)
        val completedPermanent = permanentChallenges.count {
            isChallengeCompleted(it, profile.completedMasterChallengeIds, dayKey, weekKey)
        }
        val completedDaily = dailyChallenges.count {
            isChallengeCompleted(it, profile.completedMasterChallengeIds, dayKey, weekKey)
        }
        val completedWeekly = weeklyChallenges.count {
            isChallengeCompleted(it, profile.completedMasterChallengeIds, dayKey, weekKey)
        }
        val isCompleted = isMasterCompleted(masterId, profile, dayKey, weekKey)
        val lvl = if (isCompleted) MAX_MASTER_LEVEL else rawMasterLevel(masterId, profile)
        val levelXpReq = xpRequiredForLevel(lvl.coerceAtLeast(1))
        val xp = if (lvl >= MAX_MASTER_LEVEL) {
            0L
        } else {
            (profile.masterXp[masterId.id] ?: 0L).coerceIn(0L, levelXpReq - 1L)
        }
        val completionPercent = when {
            isCompleted -> 100
            !hasStarted -> 0
            else -> {
                val levelPercent = (lvl.toFloat() / MAX_MASTER_LEVEL.toFloat()) * 50f
                val challengePercent = if (permanentChallenges.isEmpty()) 0f else {
                    (completedPermanent.toFloat() / permanentChallenges.size.toFloat()) * 50f
                }
                (levelPercent + challengePercent).toInt().coerceIn(5, 99)
            }
        }
        // Masters are NEVER auto-assigned: players can commit to any Master when none is active,
        // or switch only after 100% completing their currently committed Master.
        val hasActiveCommitment = profile.activeMasterId.isNotBlank()
        val currentCommittedCompleted = !hasActiveCommitment || (
            MasterId.fromIdOrNull(profile.activeMasterId)?.let { active ->
                isMasterCompleted(active, profile, dayKey, weekKey)
            } ?: true
        )
        val canSwitchMaster = currentCommittedCompleted && !isCommitted

        return MasterProgressSnapshot(
            master = masterId,
            level = lvl,
            currentXp = xp,
            xpForNextLevel = levelXpReq,
            progressFraction = if (lvl >= MAX_MASTER_LEVEL) 1f else (xp.toFloat() / levelXpReq.toFloat()).coerceIn(0f, 1f),
            completedChallengesCount = if (isCompleted && completedPermanent < permanentChallenges.size) permanentChallenges.size else completedPermanent,
            totalChallengesCount = permanentChallenges.size,
            completionPercent = completionPercent,
            isCommitted = isCommitted,
            isCompleted = isCompleted,
            canSwitchMaster = canSwitchMaster,
            activeNodeId = profile.activeMasterFocusNodes[masterId.id],
            completedDailyCount = completedDaily,
            totalDailyCount = dailyChallenges.size,
            completedWeeklyCount = completedWeekly,
            totalWeeklyCount = weeklyChallenges.size,
        )
    }

    data class ExclusiveMasterUnlockSource(
        val master: MasterId,
        val reward: MasterRewardItemDef,
    )

    val confirmedExclusiveRangerIds: Set<String> by lazy {
        rewardsByMaster.entries
            .filter { (master, _) -> master.pairingStatus == PairingStatus.CONFIRMED }
            .flatMap { (_, list) -> list }
            .filter { it.isExclusiveRanger && it.targetId.isNotBlank() }
            .map { it.targetId }
            .toSet()
    }

    val confirmedExclusiveZordIds: Set<String> by lazy {
        rewardsByMaster.entries
            .filter { (master, _) -> master.pairingStatus == PairingStatus.CONFIRMED }
            .flatMap { (_, list) -> list }
            .filter { it.isExclusiveZord && it.targetId.isNotBlank() }
            .map { it.targetId }
            .toSet()
    }

    fun exclusiveMasterSourceForRanger(rangerId: String): ExclusiveMasterUnlockSource? {
        for ((master, list) in rewardsByMaster) {
            if (master.pairingStatus != PairingStatus.CONFIRMED) continue
            val reward = list.firstOrNull { it.isExclusiveRanger && it.targetId == rangerId }
            if (reward != null) return ExclusiveMasterUnlockSource(master, reward)
        }
        return null
    }

    fun exclusiveMasterSourceForZord(zordId: String): ExclusiveMasterUnlockSource? {
        for ((master, list) in rewardsByMaster) {
            if (master.pairingStatus != PairingStatus.CONFIRMED) continue
            val reward = list.firstOrNull { it.isExclusiveZord && it.targetId == zordId }
            if (reward != null) return ExclusiveMasterUnlockSource(master, reward)
        }
        return null
    }
}
