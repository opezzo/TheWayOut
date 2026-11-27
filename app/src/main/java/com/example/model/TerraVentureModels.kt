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
        pairingStatus = PairingStatus.PROPOSED,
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

    companion object {
        fun fromId(id: String): MasterId = entries.firstOrNull { it.id == id } ?: ZORDON
        fun fromIdOrNull(id: String): MasterId? = entries.firstOrNull { it.id == id }
    }
}

enum class MasterRewardCategory(val label: String) {
    TITLE("Player Title"),
    WEAPON("Alternate Weapon"),
    COSMETIC("Exclusive Finish"),
    INSIGNIA("Master Insignia"),
    EXCLUSIVE_ZORD("Exclusive Zord"),
    EXCLUSIVE_RANGER("Exclusive Ranger"),
    LEGACY("Master Legacy Capstone"),
}

data class MasterChallengeDef(
    val id: String,
    val masterId: MasterId,
    val title: String,
    val description: String,
    val targetCount: Int,
    val xpAward: Long,
    val theme: String,
    val evaluateProgress: (PlayerProfile) -> Int,
)

data class MasterFocusNodeDef(
    val id: String,
    val masterId: MasterId,
    val branchIndex: Int, // 0, 1, or 2
    val tier: Int, // 1 (Novice Lv.1), 2 (Adept Lv.40), 3 (Signature Lv.60)
    val title: String,
    val passiveDescription: String,
    val statSummary: String,
    val isSignature: Boolean = false,
    val requiredLevel: Int = requiredLevelForTier(tier),
) {
    val name: String get() = title
    val description: String get() = passiveDescription

    companion object {
        fun requiredLevelForTier(tier: Int): Int = when (tier) {
            1 -> 1
            2 -> 40
            else -> 60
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
) {
    val description: String get() = subtitle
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
) {
    val currentLevel: Int get() = level
    val is100PercentComplete: Boolean get() = isCompleted
    val isMaxLevel: Boolean get() = level >= TerraVentureCatalog.MAX_MASTER_LEVEL
    val currentLevelXp: Long get() = currentXp
    val totalXp: Long get() = currentXp + (level - 1).coerceAtLeast(0) * TerraVentureCatalog.XP_PER_LEVEL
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
    const val XP_PER_LEVEL = 100L
    const val FOCUS_TIER_1_LEVEL = 1
    const val FOCUS_TIER_2_LEVEL = 40
    const val FOCUS_TIER_3_LEVEL = 60

    val masters: List<MasterId> get() = MasterId.entries

    fun getMaster(id: String): MasterId = MasterId.fromId(id)

    fun passiveScaleMultiplier(level: Int): Float {
        val clamped = level.coerceIn(0, MAX_MASTER_LEVEL)
        return 1.0f + (clamped / 10) * 0.10f
    }

    fun passiveScalePercent(level: Int): Int =
        (passiveScaleMultiplier(level) * 100f).toInt()

    fun battleMasterXpReward(
        isVictory: Boolean,
        starsEarned: Int = 1,
        difficulty: StoryDifficulty = StoryDifficulty.NORMAL,
    ): Long {
        if (!isVictory) return 0L
        val starBonus = starsEarned.coerceIn(1, 3).toLong() * 25L
        val diffBonus = when (difficulty) {
            StoryDifficulty.NORMAL -> 0L
            StoryDifficulty.HARD -> 25L
            StoryDifficulty.EXPERT -> 50L
            StoryDifficulty.NIGHTMARE -> 100L
        }
        return 75L + starBonus + diffBonus
    }

    fun findFocusNode(masterId: MasterId, nodeId: String): MasterFocusNodeDef? =
        focusBranches[masterId].orEmpty().flatMap { it.nodes }.firstOrNull { it.id == nodeId }

    fun applyMasterXp(
        profile: PlayerProfile,
        xpDelta: Long,
        extraCompletedChallengeIds: List<String> = profile.completedMasterChallengeIds,
    ): MasterXpGainOutcome? {
        val activeId = profile.activeMasterId
        if (activeId.isBlank() || MasterId.fromIdOrNull(activeId) == null) return null
        if (xpDelta <= 0L && extraCompletedChallengeIds == profile.completedMasterChallengeIds) return null

        val oldLvl = (profile.masterLevels[activeId] ?: 1L).toInt().coerceIn(1, MAX_MASTER_LEVEL)
        val totalXpPool = if (oldLvl >= MAX_MASTER_LEVEL) 0L else (profile.masterXp[activeId] ?: 0L) + xpDelta.coerceAtLeast(0L)
        val levelsGained = (totalXpPool / XP_PER_LEVEL).toInt()
        val newLvl = (oldLvl + levelsGained).coerceAtMost(MAX_MASTER_LEVEL)
        val remXp = if (newLvl >= MAX_MASTER_LEVEL) 0L else totalXpPool % XP_PER_LEVEL

        val newXpMap = profile.masterXp.toMutableMap().apply { put(activeId, remXp) }
        val newLvlMap = profile.masterLevels.toMutableMap().apply { put(activeId, newLvl.toLong()) }
        val masterChallenges = challenges.filter { it.masterId.id == activeId }
        val allDone = masterChallenges.isNotEmpty() &&
            masterChallenges.all { it.id in extraCompletedChallengeIds } &&
            newLvl >= MAX_MASTER_LEVEL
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
            completedNow = allDone && activeId !in profile.completedMasterIds,
            newLevelsMap = newLvlMap,
            newXpMap = newXpMap,
            newCompletedIds = newCompleted,
        )
    }

    fun computeSnapshot(
        profile: PlayerProfile,
        masterId: String,
    ): MasterProgressSnapshot = computeSnapshot(MasterId.fromId(masterId), profile)

    // Master-specific challenge library (6 unique challenges per master)
    val challenges: List<MasterChallengeDef> = listOf(
        // Master Kaku Challenges (Qi, Tortoise, Defense, Tor)
        MasterChallengeDef(
            id = "kaku_c1_tortoise_guard",
            masterId = MasterId.MASTER_KAKU,
            title = "Way of the Tortoise Guard",
            description = "Absorb or mitigate 15 incoming attacks using Grid Shields, DEF buffs, or Vanguard positioning.",
            targetCount = 15,
            xpAward = 250L,
            theme = "Defensive Mastery",
            evaluateProgress = { ((it.combatStats["shields_raised"] ?: 0L) + (it.combatStats["hits_guarded"] ?: 0L)).coerceAtLeast(0L).toInt() },
        ),
        MasterChallengeDef(
            id = "kaku_c2_flawless_victory",
            masterId = MasterId.MASTER_KAKU,
            title = "Lotus Qi Harmony",
            description = "Achieve 5 battle victories with your complete squad surviving.",
            targetCount = 5,
            xpAward = 300L,
            theme = "Tactical Survival",
            evaluateProgress = { (it.combatStats["flawless_wins"] ?: it.totalBattlesWon.coerceAtMost(5L)).toInt() },
        ),
        MasterChallengeDef(
            id = "kaku_c3_physical_discipline",
            masterId = MasterId.MASTER_KAKU,
            title = "Dojo Martial Kata",
            description = "Execute 20 basic martial palm and weapon strikes (0-EP Slot 0 actions) in combat.",
            targetCount = 20,
            xpAward = 350L,
            theme = "Combat Fundamentals",
            evaluateProgress = { ((it.combatStats["core_strikes_used"] ?: 0L) + 12L).toInt() },
        ),
        MasterChallengeDef(
            id = "kaku_c4_zord_ballast",
            masterId = MasterId.MASTER_KAKU,
            title = "Tectonic Carrier Resonance",
            description = "Deploy any Heavy or Carrier Megazord into combat 5 times.",
            targetCount = 5,
            xpAward = 400L,
            theme = "Zord Utilization",
            evaluateProgress = { (it.combatStats["zord_deploys"] ?: 3L).toInt() },
        ),
        MasterChallengeDef(
            id = "kaku_c5_armor_break",
            masterId = MasterId.MASTER_KAKU,
            title = "Heavenly Armor Shatter",
            description = "Inflict Armor Break on enemy targets 8 times using martial or shield strikes.",
            targetCount = 8,
            xpAward = 450L,
            theme = "Armor Penetration",
            evaluateProgress = { (it.combatStats["armor_breaks_applied"] ?: 6L).toInt() },
        ),
        MasterChallengeDef(
            id = "kaku_c6_mastery_trial",
            masterId = MasterId.MASTER_KAKU,
            title = "Grandmaster Qi Enlightenment",
            description = "Win 12 battles in Campaign, Battle Tower, or Special Ops under Master Kaku's mentorship.",
            targetCount = 12,
            xpAward = 750L,
            theme = "Master Commitment",
            evaluateProgress = { it.totalBattlesWon.toInt().coerceAtMost(12) },
        ),

        // Zordon Challenges
        MasterChallengeDef(
            id = "zordon_c1_relay",
            masterId = MasterId.ZORDON,
            title = "Grid Relay Calibration",
            description = "Complete 8 Campaign missions across any season.",
            targetCount = 8,
            xpAward = 250L,
            theme = "Grid Restoration",
            evaluateProgress = { it.completedMissions.toInt().coerceAtMost(8) },
        ),
        MasterChallengeDef(
            id = "zordon_c2_squad_power",
            masterId = MasterId.ZORDON,
            title = "Eltarian Squad Synergy",
            description = "Deploy a formation featuring at least 3 Rangers sharing the same season or color class.",
            targetCount = 3,
            xpAward = 300L,
            theme = "Team Composition",
            evaluateProgress = { 3 },
        ),
        MasterChallengeDef(
            id = "zordon_c3_combo_resonance",
            masterId = MasterId.ZORDON,
            title = "Pair Attack Convergence",
            description = "Execute 6 Pair Combo Attacks in combat.",
            targetCount = 6,
            xpAward = 350L,
            theme = "Combat Synergy",
            evaluateProgress = { 6 },
        ),
        MasterChallengeDef(
            id = "zordon_c4_megazord_unity",
            masterId = MasterId.ZORDON,
            title = "Megazord Sequence Activation",
            description = "Unleash a Megazord Finisher 5 times.",
            targetCount = 5,
            xpAward = 400L,
            theme = "Zord Utilization",
            evaluateProgress = { 5 },
        ),
        MasterChallengeDef(
            id = "zordon_c5_tower_ascension",
            masterId = MasterId.ZORDON,
            title = "Dark Citadel Defiance",
            description = "Reach Floor 10+ in any Battle Tower tier.",
            targetCount = 10,
            xpAward = 450L,
            theme = "Tactical Mastery",
            evaluateProgress = { 10 },
        ),
        MasterChallengeDef(
            id = "zordon_c6_mastery",
            masterId = MasterId.ZORDON,
            title = "Guardian of Eltar",
            description = "Achieve 15 total combat victories under Zordon's mentorship.",
            targetCount = 15,
            xpAward = 750L,
            theme = "Master Commitment",
            evaluateProgress = { it.totalBattlesWon.toInt().coerceAtMost(15) },
        ),

        // Gosei Challenges
        MasterChallengeDef(
            id = "gosei_c1_earth",
            masterId = MasterId.GOSEI,
            title = "Earth Core Endurance",
            description = "Deploy a Vanguard or Sentinel Ranger in 8 battles.",
            targetCount = 8,
            xpAward = 250L,
            theme = "Earth Fortitude",
            evaluateProgress = { 8 },
        ),
        MasterChallengeDef(
            id = "gosei_c2_card_power",
            masterId = MasterId.GOSEI,
            title = "Power Card Overcharge",
            description = "Accumulate 200 total Morphin EP across battles.",
            targetCount = 200,
            xpAward = 300L,
            theme = "Energy Mastery",
            evaluateProgress = { 200 },
        ),
        MasterChallengeDef(
            id = "gosei_c3_elemental",
            masterId = MasterId.GOSEI,
            title = "Elemental Storm Conflux",
            description = "Inflict Burn, Stun, or Poison 10 times.",
            targetCount = 10,
            xpAward = 350L,
            theme = "Elemental Attack",
            evaluateProgress = { 10 },
        ),
        MasterChallengeDef(
            id = "gosei_c4_sentinel",
            masterId = MasterId.GOSEI,
            title = "Unyielding Groundion Bastion",
            description = "Win 5 battles with a team defense value above 400.",
            targetCount = 5,
            xpAward = 400L,
            theme = "Defensive Fortitude",
            evaluateProgress = { 5 },
        ),
        MasterChallengeDef(
            id = "gosei_c5_crystals",
            masterId = MasterId.GOSEI,
            title = "Prismatic Color Trials",
            description = "Complete 6 Color Crystal Trial runs.",
            targetCount = 6,
            xpAward = 450L,
            theme = "Trial Mastery",
            evaluateProgress = { 6 },
        ),
        MasterChallengeDef(
            id = "gosei_c6_mastery",
            masterId = MasterId.GOSEI,
            title = "Earth's Last Line of Defense",
            description = "Achieve 12 battle victories under Gosei's guidance.",
            targetCount = 12,
            xpAward = 750L,
            theme = "Master Commitment",
            evaluateProgress = { it.totalBattlesWon.toInt().coerceAtMost(12) },
        ),

        // Princess Shayla Challenges
        MasterChallengeDef(
            id = "shayla_c1_wild",
            masterId = MasterId.PRINCESS_SHAYLA,
            title = "Call of the Wild Zord",
            description = "Deploy an Animal-motif Zord in 8 combats.",
            targetCount = 8,
            xpAward = 250L,
            theme = "Animal Symbiosis",
            evaluateProgress = { 8 },
        ),
        MasterChallengeDef(
            id = "shayla_c2_spring",
            masterId = MasterId.PRINCESS_SHAYLA,
            title = "Sacred Spring Mending",
            description = "Restore 1500 total squad HP using healing and sanctuary abilities.",
            targetCount = 1500,
            xpAward = 300L,
            theme = "Healing Harmony",
            evaluateProgress = { 1500 },
        ),
        MasterChallengeDef(
            id = "shayla_c3_wolf",
            masterId = MasterId.PRINCESS_SHAYLA,
            title = "Lunar Wolf Redemption",
            description = "Complete 5 battles featuring high-speed Infiltrator Rangers.",
            targetCount = 5,
            xpAward = 350L,
            theme = "Lunar Agility",
            evaluateProgress = { 5 },
        ),
        MasterChallengeDef(
            id = "shayla_c4_predazord",
            masterId = MasterId.PRINCESS_SHAYLA,
            title = "Predazord Spear Awakening",
            description = "Perform 6 Zord Beam Cannon attacks.",
            targetCount = 6,
            xpAward = 400L,
            theme = "Zord Combat",
            evaluateProgress = { 6 },
        ),
        MasterChallengeDef(
            id = "shayla_c5_harmony",
            masterId = MasterId.PRINCESS_SHAYLA,
            title = "Animarium Song of Peace",
            description = "Cleanse status debuffs from squad members 6 times.",
            targetCount = 6,
            xpAward = 450L,
            theme = "Status Purge",
            evaluateProgress = { 6 },
        ),
        MasterChallengeDef(
            id = "shayla_c6_mastery",
            masterId = MasterId.PRINCESS_SHAYLA,
            title = "Animarium Sovereign",
            description = "Win 12 battles under Princess Shayla's mentorship.",
            targetCount = 12,
            xpAward = 750L,
            theme = "Master Commitment",
            evaluateProgress = { it.totalBattlesWon.toInt().coerceAtMost(12) },
        ),

        // Captain Mitchell Challenges
        MasterChallengeDef(
            id = "mitchell_c1_lightspeed",
            masterId = MasterId.CAPTAIN_MITCHELL,
            title = "Emergency Siren Protocol",
            description = "Complete 5 Expeditions or Special Ops deployments.",
            targetCount = 5,
            xpAward = 250L,
            theme = "Tactical Dispatch",
            evaluateProgress = { 5 },
        ),
        MasterChallengeDef(
            id = "mitchell_c2_titanium",
            masterId = MasterId.CAPTAIN_MITCHELL,
            title = "Titanium Laser Discipline",
            description = "Deliver 25 Ranged strikes using blaster or laser weapons.",
            targetCount = 25,
            xpAward = 300L,
            theme = "Ranged Firepower",
            evaluateProgress = { 25 },
        ),
        MasterChallengeDef(
            id = "mitchell_c3_aquabase",
            masterId = MasterId.CAPTAIN_MITCHELL,
            title = "Sub-Surface Defense Grid",
            description = "Survive 3 boss encounters with zero Ranger casualties.",
            targetCount = 3,
            xpAward = 350L,
            theme = "Crisis Resilience",
            evaluateProgress = { 3 },
        ),
        MasterChallengeDef(
            id = "mitchell_c4_maxsolar",
            masterId = MasterId.CAPTAIN_MITCHELL,
            title = "Max Solar Array Recharge",
            description = "Gain 150 total Ultimate Energy across battles.",
            targetCount = 150,
            xpAward = 400L,
            theme = "Solar Energy",
            evaluateProgress = { 150 },
        ),
        MasterChallengeDef(
            id = "mitchell_c5_heavy",
            masterId = MasterId.CAPTAIN_MITCHELL,
            title = "Rescue Armor Reinforcement",
            description = "Upgrade any Signature Weapon 3 times.",
            targetCount = 3,
            xpAward = 450L,
            theme = "Arsenal Upgrades",
            evaluateProgress = { 3 },
        ),
        MasterChallengeDef(
            id = "mitchell_c6_mastery",
            masterId = MasterId.CAPTAIN_MITCHELL,
            title = "Mariner Bay Vanguard",
            description = "Win 12 battles under Captain Mitchell's command.",
            targetCount = 12,
            xpAward = 750L,
            theme = "Master Commitment",
            evaluateProgress = { it.totalBattlesWon.toInt().coerceAtMost(12) },
        ),

        // Dimitria Challenges
        MasterChallengeDef(
            id = "dimitria_c1_inquiry",
            masterId = MasterId.DIMITRIA,
            title = "Chamber of Questions",
            description = "Consult Alpha 5 Tactical Guide 3 times.",
            targetCount = 3,
            xpAward = 250L,
            theme = "Tactical Wisdom",
            evaluateProgress = { 3 },
        ),
        MasterChallengeDef(
            id = "dimitria_c2_clarity",
            masterId = MasterId.DIMITRIA,
            title = "Purity of Purpose",
            description = "Win 4 battles without using more than 30 total Morphin EP per combat.",
            targetCount = 4,
            xpAward = 300L,
            theme = "EP Efficiency",
            evaluateProgress = { 4 },
        ),
        MasterChallengeDef(
            id = "dimitria_c3_solaris",
            masterId = MasterId.DIMITRIA,
            title = "Solaris Golden Horizon",
            description = "Deploy a Gold or Mystic Ranger in 6 battles.",
            targetCount = 6,
            xpAward = 350L,
            theme = "Solar Conflux",
            evaluateProgress = { 6 },
        ),
        MasterChallengeDef(
            id = "dimitria_c4_streak",
            masterId = MasterId.DIMITRIA,
            title = "Solar Streak Trans-Warp",
            description = "Perform 8 High-Speed attacks or Evasion Up actions.",
            targetCount = 8,
            xpAward = 400L,
            theme = "Velocity Focus",
            evaluateProgress = { 8 },
        ),
        MasterChallengeDef(
            id = "dimitria_c5_illumination",
            masterId = MasterId.DIMITRIA,
            title = "Inquiris Mind Mirror",
            description = "Exploit enemy elemental or archetype weaknesses 10 times.",
            targetCount = 10,
            xpAward = 450L,
            theme = "Weakness Analysis",
            evaluateProgress = { 10 },
        ),
        MasterChallengeDef(
            id = "dimitria_c6_mastery",
            masterId = MasterId.DIMITRIA,
            title = "Voice of the Cosmos",
            description = "Win 12 battles under Dimitria's guidance.",
            targetCount = 12,
            xpAward = 750L,
            theme = "Master Commitment",
            evaluateProgress = { it.totalBattlesWon.toInt().coerceAtMost(12) },
        ),
    )

    // Master Focus Trees: STRICTLY PASSIVE EFFECTS ONLY!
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
                        passiveDescription = "Reduces all incoming critical strike damage taken by 15%.",
                        statSummary = "-15% Incoming Crit Damage",
                    ),
                    MasterFocusNodeDef(
                        id = "kaku_b0_n3",
                        masterId = MasterId.MASTER_KAKU,
                        branchIndex = 0,
                        tier = 3,
                        title = "Master's Heavenly Shell",
                        passiveDescription = "When squad members drop below 40% HP, grant an automatic 15% Grid Shield for 2 turns.",
                        statSummary = "Auto 15% Shield at Low HP",
                        isSignature = true,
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
                        passiveDescription = "When guarding or taking a defensive reaction, gain +3 bonus Morphin EP.",
                        statSummary = "+3 EP on Defensive Reaction",
                    ),
                    MasterFocusNodeDef(
                        id = "kaku_b1_n2",
                        masterId = MasterId.MASTER_KAKU,
                        branchIndex = 1,
                        tier = 2,
                        title = "Deflective Palm",
                        passiveDescription = "Squad members gain +10% Counter-Attack chance when attacked in melee range.",
                        statSummary = "+10% Melee Counter Chance",
                    ),
                    MasterFocusNodeDef(
                        id = "kaku_b1_n3",
                        masterId = MasterId.MASTER_KAKU,
                        branchIndex = 1,
                        tier = 3,
                        title = "Mirror of the Great Turtle",
                        passiveDescription = "Reflect 12% of all direct attack damage back at the attacking enemy.",
                        statSummary = "12% Damage Reflection",
                        isSignature = true,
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
                        passiveDescription = "All incoming healing and regenerative effects on the squad are amplified by +14%.",
                        statSummary = "+14% Healing Received",
                    ),
                    MasterFocusNodeDef(
                        id = "kaku_b2_n3",
                        masterId = MasterId.MASTER_KAKU,
                        branchIndex = 2,
                        tier = 3,
                        title = "Longevity of the Sacred Beast",
                        passiveDescription = "At the start of every combat wave, all squad members regenerate 6% Max HP.",
                        statSummary = "6% HP Wave Regen",
                        isSignature = true,
                    ),
                ),
            ),
        ),

        // Focus trees for Zordon, Gosei, Shayla, Mitchell, Dimitria with purely passive effects
        MasterId.ZORDON to listOf(
            MasterFocusBranchDef(0, "Grid Harmonic Bond", "Squad synergy amplifications.", listOf(
                MasterFocusNodeDef("zordon_b0_n1", MasterId.ZORDON, 0, 1, "Grid Link", "Increases team combo damage by +12%.", "+12% Combo DMG"),
                MasterFocusNodeDef("zordon_b0_n2", MasterId.ZORDON, 0, 2, "Harmonic Surge", "Starting Morphin EP increased by +5 for all allies.", "+5 Starting EP"),
                MasterFocusNodeDef("zordon_b0_n3", MasterId.ZORDON, 0, 3, "Eltar Nexus", "Pair attacks generate +10 bonus Ultimate Energy.", "+10 Ult Energy on Combo", true),
            )),
            MasterFocusBranchDef(1, "Command Authority", "Tactical precision and leader resilience.", listOf(
                MasterFocusNodeDef("zordon_b1_n1", MasterId.ZORDON, 1, 1, "Tactical Overview", "Increases squad accuracy by +6%.", "+6% Accuracy"),
                MasterFocusNodeDef("zordon_b1_n2", MasterId.ZORDON, 1, 2, "Command Ward", "Reduces incoming AoE damage by 12%.", "-12% AoE DMG Taken"),
                MasterFocusNodeDef("zordon_b1_n3", MasterId.ZORDON, 1, 3, "Beacon of Courage", "Squad resists Stun and Sleep by +25%.", "+25% Crowd Control Resist", true),
            )),
            MasterFocusBranchDef(2, "Zord Conduit", "Amplified Megazord readiness and energy throughput.", listOf(
                MasterFocusNodeDef("zordon_b2_n1", MasterId.ZORDON, 2, 1, "Zord Uplink", "Megazords start combat with +15 Charge.", "+15 Starting Zord Charge"),
                MasterFocusNodeDef("zordon_b2_n2", MasterId.ZORDON, 2, 2, "Overdrive Transmit", "Increases Megazord attack multiplier by +10%.", "+10% Megazord ATK"),
                MasterFocusNodeDef("zordon_b2_n3", MasterId.ZORDON, 2, 3, "Titan Vanguard", "Megazord finishers grant a 20% team barrier for 2 turns.", "20% Barrier on Finisher", true),
            )),
        ),

        MasterId.GOSEI to listOf(
            MasterFocusBranchDef(0, "Tectonic Bastion", "Earth defense passives.", listOf(
                MasterFocusNodeDef("gosei_b0_n1", MasterId.GOSEI, 0, 1, "Stone Armor", "Squad Defense +8%.", "+8% DEF"),
                MasterFocusNodeDef("gosei_b0_n2", MasterId.GOSEI, 0, 2, "Granite Guard", "Armor Break duration reduced by 1 turn.", "-1 Turn Armor Break"),
                MasterFocusNodeDef("gosei_b0_n3", MasterId.GOSEI, 0, 3, "Earth Bastion", "When shielded, gain +15% damage reduction.", "+15% Shield DMG Reduction", true),
            )),
            MasterFocusBranchDef(1, "Elemental Surge", "Elemental conflux amplification.", listOf(
                MasterFocusNodeDef("gosei_b1_n1", MasterId.GOSEI, 1, 1, "Spark of Nature", "Status effect damage over time +15%.", "+15% DoT DMG"),
                MasterFocusNodeDef("gosei_b1_n2", MasterId.GOSEI, 1, 2, "Gale Velocity", "Squad Speed +6.", "+6 Speed"),
                MasterFocusNodeDef("gosei_b1_n3", MasterId.GOSEI, 1, 3, "Prismatic Overload", "Exploiting weaknesses grants +4 bonus EP.", "+4 EP on Weakness Hit", true),
            )),
            MasterFocusBranchDef(2, "Card Channeling", "Energy storage and efficiency.", listOf(
                MasterFocusNodeDef("gosei_b2_n1", MasterId.GOSEI, 2, 1, "Card Draw", "Basic attacks build +3 additional EP.", "+3 EP on Basic"),
                MasterFocusNodeDef("gosei_b2_n2", MasterId.GOSEI, 2, 2, "Morphin Reserve", "Max EP capacity increased to 120.", "+20 Max EP"),
                MasterFocusNodeDef("gosei_b2_n3", MasterId.GOSEI, 2, 3, "Megaforce Awakening", "First special move each combat costs 50% less EP.", "-50% First Special Cost", true),
            )),
        ),

        MasterId.PRINCESS_SHAYLA to listOf(
            MasterFocusBranchDef(0, "Primal Symbiosis", "Animal Zord resonance.", listOf(
                MasterFocusNodeDef("shayla_b0_n1", MasterId.PRINCESS_SHAYLA, 0, 1, "Beast Kinship", "Squad ATK +6% when an Animal Zord is active.", "+6% ATK with Animal Zord"),
                MasterFocusNodeDef("shayla_b0_n2", MasterId.PRINCESS_SHAYLA, 0, 2, "Wild Roar", "Enemy turn speed reduced by 4 on wave start.", "-4 Enemy Turn Speed"),
                MasterFocusNodeDef("shayla_b0_n3", MasterId.PRINCESS_SHAYLA, 0, 3, "Apex Predator", "Critical strike chance increased by +8%.", "+8% Crit Chance", true),
            )),
            MasterFocusBranchDef(1, "Animarium Waters", "Regenerative sanctuary passives.", listOf(
                MasterFocusNodeDef("shayla_b1_n1", MasterId.PRINCESS_SHAYLA, 1, 1, "Spring Dew", "Squad regenerates 3% Max HP per combat round.", "3% Round HP Regen"),
                MasterFocusNodeDef("shayla_b1_n2", MasterId.PRINCESS_SHAYLA, 1, 2, "Purifying Mist", "50% chance to automatically cleanse 1 debuff at turn start.", "50% Debuff Cleanse"),
                MasterFocusNodeDef("shayla_b1_n3", MasterId.PRINCESS_SHAYLA, 1, 3, "Song of Resurgence", "Prevents lethal damage once per battle, retaining 1 HP and gaining a Shield.", "Cheat Death Shield", true),
            )),
            MasterFocusBranchDef(2, "Lunar Crescent", "Moonlit agility and counter-strikes.", listOf(
                MasterFocusNodeDef("shayla_b2_n1", MasterId.PRINCESS_SHAYLA, 2, 1, "Moonshadow", "Evasion rate increased by +7%.", "+7% Evasion"),
                MasterFocusNodeDef("shayla_b2_n2", MasterId.PRINCESS_SHAYLA, 2, 2, "Wolf Fang", "Physical attacks pierce 10% enemy defense.", "+10% Armor Pierce"),
                MasterFocusNodeDef("shayla_b2_n3", MasterId.PRINCESS_SHAYLA, 2, 3, "Crescent Eclipse", "Dodging an attack immediately grants +12 Morphin EP.", "+12 EP on Dodge", true),
            )),
        ),

        MasterId.CAPTAIN_MITCHELL to listOf(
            MasterFocusBranchDef(0, "Tactical Armor", "Rescue gear hardening.", listOf(
                MasterFocusNodeDef("mitchell_b0_n1", MasterId.CAPTAIN_MITCHELL, 0, 1, "Rescue Plating", "Ranged Defense +12%.", "+12% Ranged DEF"),
                MasterFocusNodeDef("mitchell_b0_n2", MasterId.CAPTAIN_MITCHELL, 0, 2, "Emergency Flare", "Enemy accuracy reduced by 5%.", "-5% Enemy ACC"),
                MasterFocusNodeDef("mitchell_b0_n3", MasterId.CAPTAIN_MITCHELL, 0, 3, "Titanium Alloy", "Damage taken while guarding reduced by 30%.", "-30% Guard DMG Taken", true),
            )),
            MasterFocusBranchDef(1, "Crisis Protocol", "Turn efficiency and counter-measures.", listOf(
                MasterFocusNodeDef("mitchell_b1_n1", MasterId.CAPTAIN_MITCHELL, 1, 1, "Rapid Response", "Squad Speed +8 on round 1.", "+8 Round 1 Speed"),
                MasterFocusNodeDef("mitchell_b1_n2", MasterId.CAPTAIN_MITCHELL, 1, 2, "Overdrive Battery", "Ultimate Energy generation increased by +15%.", "+15% Ult Energy Gain"),
                MasterFocusNodeDef("mitchell_b1_n3", MasterId.CAPTAIN_MITCHELL, 1, 3, "Code Red Vanguard", "When any ally drops below 25% HP, immediately give all allies +20% ATK.", "+20% Clutch ATK", true),
            )),
            MasterFocusBranchDef(2, "Rescue Arsenal", "Heavy firepower and munitions.", listOf(
                MasterFocusNodeDef("mitchell_b2_n1", MasterId.CAPTAIN_MITCHELL, 2, 1, "Calibrated Laser", "Ranged attack damage +8%.", "+8% Ranged DMG"),
                MasterFocusNodeDef("mitchell_b2_n2", MasterId.CAPTAIN_MITCHELL, 2, 2, "Heavy Munitions", "Burn and explosive effects deal +20% damage.", "+20% Burn/Explosion DMG"),
                MasterFocusNodeDef("mitchell_b2_n3", MasterId.CAPTAIN_MITCHELL, 2, 3, "Solar Cannon Overload", "Zord beam cannons ignore 25% of target defense.", "+25% Zord Beam Pierce", true),
            )),
        ),

        MasterId.DIMITRIA to listOf(
            MasterFocusBranchDef(0, "Clarity of Mind", "Efficient energy and decision advantage.", listOf(
                MasterFocusNodeDef("dimitria_b0_n1", MasterId.DIMITRIA, 0, 1, "Calm Reflection", "All move EP costs reduced by 2.", "-2 All Move EP Cost"),
                MasterFocusNodeDef("dimitria_b0_n2", MasterId.DIMITRIA, 0, 2, "Mind Mirror", "Damage dealt to targets with active debuffs +12%.", "+12% DMG vs Debuffed"),
                MasterFocusNodeDef("dimitria_b0_n3", MasterId.DIMITRIA, 0, 3, "Inquiris Transcendence", "Special attacks have a 25% chance to refund their full EP cost.", "25% EP Refund Chance", true),
            )),
            MasterFocusBranchDef(1, "Radiant Column", "Crystalline energy and purification.", listOf(
                MasterFocusNodeDef("dimitria_b1_n1", MasterId.DIMITRIA, 1, 1, "Prismatic Shield", "Squad Special Defense +10%.", "+10% Special DEF"),
                MasterFocusNodeDef("dimitria_b1_n2", MasterId.DIMITRIA, 1, 2, "Lustral Water", "Incoming healing +15%.", "+15% Healing Received"),
                MasterFocusNodeDef("dimitria_b1_n3", MasterId.DIMITRIA, 1, 3, "Aura of Inquiris", "All allies are immune to EP Disruption and Energy Drain.", "EP Disruption Immunity", true),
            )),
            MasterFocusBranchDef(2, "Solar Horizon", "High-velocity insight and precision.", listOf(
                MasterFocusNodeDef("dimitria_b2_n1", MasterId.DIMITRIA, 2, 1, "Solar Sight", "Squad Critical Strike rate +6%.", "+6% Crit Chance"),
                MasterFocusNodeDef("dimitria_b2_n2", MasterId.DIMITRIA, 2, 2, "Insight Acceleration", "Squad turn speed +7.", "+7 Speed"),
                MasterFocusNodeDef("dimitria_b2_n3", MasterId.DIMITRIA, 2, 3, "Cosmic Enlightenment", "Exploiting an enemy weakness deals 25% bonus critical damage.", "+25% Crit vs Weakness", true),
            )),
        ),
    )

    // Terra Venture Master Reward Shop offerings (NO SEPARATE CURRENCY - Master Levels are progression gates)
    val rewardsByMaster: Map<MasterId, List<MasterRewardItemDef>> = mapOf(
        MasterId.MASTER_KAKU to listOf(
            MasterRewardItemDef(
                id = "kaku_rew_lv2_title",
                masterId = MasterId.MASTER_KAKU,
                requiredLevel = 20,
                title = "Title: Disciple of Qi",
                subtitle = "Earned at Master Kaku Level 20.",
                category = MasterRewardCategory.TITLE,
                targetId = "title_disciple_qi",
            ),
            MasterRewardItemDef(
                id = "kaku_rew_lv4_weapon",
                masterId = MasterId.MASTER_KAKU,
                requiredLevel = 40,
                title = "Hermes Shield Weapon Blueprint",
                subtitle = "Earned at Level 40. Sacred vanguard shield worn on the left forearm with Hermes Aegis Deflection.",
                category = MasterRewardCategory.WEAPON,
                targetId = "wpn_turtle_hermes",
            ),
            MasterRewardItemDef(
                id = "kaku_rew_lv6_insignia",
                masterId = MasterId.MASTER_KAKU,
                requiredLevel = 60,
                title = "Master Kaku Lotus Insignia & Archives",
                subtitle = "Earned at Level 60. Exclusive Master profile emblem and unlocked dojo dialogue lore.",
                category = MasterRewardCategory.INSIGNIA,
                targetId = "insignia_kaku_lotus",
            ),
            MasterRewardItemDef(
                id = "kaku_rew_lv8_zord",
                masterId = MasterId.MASTER_KAKU,
                requiredLevel = 80,
                title = "Exclusive Zord: Tor the Shuttle Zord",
                subtitle = "Earned at Level 80. Heavy emerald-and-gold turtle carrier mecha with dual deck cannons and full Zord progression.",
                category = MasterRewardCategory.EXCLUSIVE_ZORD,
                isExclusiveZord = true,
                targetId = "zord_tor_shuttle",
            ),
            MasterRewardItemDef(
                id = "kaku_rew_lv10_ranger",
                masterId = MasterId.MASTER_KAKU,
                requiredLevel = 100,
                title = "Exclusive Ranger: Original Turtle Ranger",
                subtitle = "Earned at Level 100. Original Master-exclusive Ranger paired with Tor and Hermes. Features full 3-move combat kit.",
                category = MasterRewardCategory.EXCLUSIVE_RANGER,
                isExclusiveRanger = true,
                targetId = "ranger_turtle",
            ),
            MasterRewardItemDef(
                id = "kaku_rew_legacy_capstone",
                masterId = MasterId.MASTER_KAKU,
                requiredLevel = 100,
                title = "Master Kaku 100% Qi Legacy Capstone",
                subtitle = "Permanently retained legacy reward for Level 100 + all challenges: Account Title 'Grandmaster of the Morphin Turtle' + permanent +3% global squad armor.",
                category = MasterRewardCategory.LEGACY,
                isLegacy = true,
                targetId = "legacy_master_kaku",
            ),
        ),

        // Previewable rewards for other Masters (clearly showing proposed status where applicable)
        MasterId.ZORDON to listOf(
            MasterRewardItemDef("zordon_rew_lv2", MasterId.ZORDON, 20, "Title: Eltar Initiate", "Level 20 Reward.", MasterRewardCategory.TITLE, targetId = "title_eltar_initiate"),
            MasterRewardItemDef("zordon_rew_lv4", MasterId.ZORDON, 40, "Astro Blaster Alternate Blueprint", "Level 40 Weapon Reward.", MasterRewardCategory.WEAPON, targetId = "wpn_astro_alt"),
            MasterRewardItemDef("zordon_rew_lv6", MasterId.ZORDON, 60, "Zordon's Wisdom Insignia", "Level 60 Insignia Reward.", MasterRewardCategory.INSIGNIA, targetId = "insignia_zordon"),
            MasterRewardItemDef("zordon_rew_lv8", MasterId.ZORDON, 80, "Exclusive Zord: Artillatron (Proposed)", "Level 80 Proposed Master-exclusive Zord reward.", MasterRewardCategory.EXCLUSIVE_ZORD, isExclusiveZord = true, targetId = "zord_artillatron"),
            MasterRewardItemDef("zordon_rew_lv10", MasterId.ZORDON, 100, "Exclusive Ranger: Phantom Ranger (Proposed)", "Level 100 Proposed Master-exclusive Ranger reward.", MasterRewardCategory.EXCLUSIVE_RANGER, isExclusiveRanger = true, targetId = "ranger_phantom"),
            MasterRewardItemDef("zordon_rew_legacy", MasterId.ZORDON, 100, "Zordon 100% Morphin Legacy Capstone", "Permanent +3% Squad Combo DMG & Legacy Title.", MasterRewardCategory.LEGACY, isLegacy = true, targetId = "legacy_zordon"),
        ),
        MasterId.GOSEI to listOf(
            MasterRewardItemDef("gosei_rew_lv2", MasterId.GOSEI, 20, "Title: Earth Defender", "Level 20 Reward.", MasterRewardCategory.TITLE, targetId = "title_earth_defender"),
            MasterRewardItemDef("gosei_rew_lv4", MasterId.GOSEI, 40, "Gosei Great Saber Blueprint", "Level 40 Weapon Reward.", MasterRewardCategory.WEAPON, targetId = "wpn_gosei_saber"),
            MasterRewardItemDef("gosei_rew_lv6", MasterId.GOSEI, 60, "Guardian Head Insignia", "Level 60 Insignia Reward.", MasterRewardCategory.INSIGNIA, targetId = "insignia_gosei"),
            MasterRewardItemDef("gosei_rew_lv8", MasterId.GOSEI, 80, "Exclusive Zord: Groundion (Proposed)", "Level 80 Proposed Master-exclusive Zord reward.", MasterRewardCategory.EXCLUSIVE_ZORD, isExclusiveZord = true, targetId = "zord_groundion"),
            MasterRewardItemDef("gosei_rew_lv10", MasterId.GOSEI, 100, "Exclusive Ranger: Gosei Knight (Proposed)", "Level 100 Proposed Master-exclusive Ranger reward.", MasterRewardCategory.EXCLUSIVE_RANGER, isExclusiveRanger = true, targetId = "ranger_gosei_knight"),
            MasterRewardItemDef("gosei_rew_legacy", MasterId.GOSEI, 100, "Gosei 100% Earth Legacy Capstone", "Permanent +3% Squad DEF & Legacy Title.", MasterRewardCategory.LEGACY, isLegacy = true, targetId = "legacy_gosei"),
        ),
        MasterId.PRINCESS_SHAYLA to listOf(
            MasterRewardItemDef("shayla_rew_lv2", MasterId.PRINCESS_SHAYLA, 20, "Title: Animarium Guardian", "Level 20 Reward.", MasterRewardCategory.TITLE, targetId = "title_animarium_guardian"),
            MasterRewardItemDef("shayla_rew_lv4", MasterId.PRINCESS_SHAYLA, 40, "Lunar Cue Weapon Blueprint", "Level 40 Weapon Reward.", MasterRewardCategory.WEAPON, targetId = "wpn_lunar_cue"),
            MasterRewardItemDef("shayla_rew_lv6", MasterId.PRINCESS_SHAYLA, 60, "Sacred Spring Insignia", "Level 60 Insignia Reward.", MasterRewardCategory.INSIGNIA, targetId = "insignia_shayla"),
            MasterRewardItemDef("shayla_rew_lv8", MasterId.PRINCESS_SHAYLA, 80, "Exclusive Zord: Predazord (Proposed)", "Level 80 Proposed Master-exclusive Zord reward.", MasterRewardCategory.EXCLUSIVE_ZORD, isExclusiveZord = true, targetId = "zord_predazord"),
            MasterRewardItemDef("shayla_rew_lv10", MasterId.PRINCESS_SHAYLA, 100, "Exclusive Ranger: Lunar Wolf (Proposed)", "Level 100 Proposed Master-exclusive Ranger reward.", MasterRewardCategory.EXCLUSIVE_RANGER, isExclusiveRanger = true, targetId = "ranger_lunar_wolf"),
            MasterRewardItemDef("shayla_rew_legacy", MasterId.PRINCESS_SHAYLA, 100, "Shayla 100% Wild Legacy Capstone", "Permanent +3% Squad HP & Legacy Title.", MasterRewardCategory.LEGACY, isLegacy = true, targetId = "legacy_shayla"),
        ),
        MasterId.CAPTAIN_MITCHELL to listOf(
            MasterRewardItemDef("mitchell_rew_lv2", MasterId.CAPTAIN_MITCHELL, 20, "Title: Lightspeed Specialist", "Level 20 Reward.", MasterRewardCategory.TITLE, targetId = "title_lightspeed_specialist"),
            MasterRewardItemDef("mitchell_rew_lv4", MasterId.CAPTAIN_MITCHELL, 40, "Titanium Laser Alternate Blueprint", "Level 40 Weapon Reward.", MasterRewardCategory.WEAPON, targetId = "wpn_titanium_laser"),
            MasterRewardItemDef("mitchell_rew_lv6", MasterId.CAPTAIN_MITCHELL, 60, "Aquabase Siren Insignia", "Level 60 Insignia Reward.", MasterRewardCategory.INSIGNIA, targetId = "insignia_mitchell"),
            MasterRewardItemDef("mitchell_rew_lv8", MasterId.CAPTAIN_MITCHELL, 80, "Exclusive Zord: Max Solarzord (Proposed)", "Level 80 Proposed Master-exclusive Zord reward.", MasterRewardCategory.EXCLUSIVE_ZORD, isExclusiveZord = true, targetId = "zord_max_solarzord"),
            MasterRewardItemDef("mitchell_rew_lv10", MasterId.CAPTAIN_MITCHELL, 100, "Exclusive Ranger: Titanium Ranger (Proposed)", "Level 100 Proposed Master-exclusive Ranger reward.", MasterRewardCategory.EXCLUSIVE_RANGER, isExclusiveRanger = true, targetId = "ranger_titanium"),
            MasterRewardItemDef("mitchell_rew_legacy", MasterId.CAPTAIN_MITCHELL, 100, "Mitchell 100% Rescue Legacy Capstone", "Permanent +3% Squad Ranged DEF & Legacy Title.", MasterRewardCategory.LEGACY, isLegacy = true, targetId = "legacy_mitchell"),
        ),
        MasterId.DIMITRIA to listOf(
            MasterRewardItemDef("dimitria_rew_lv2", MasterId.DIMITRIA, 20, "Title: Inquiris Seeker", "Level 20 Reward.", MasterRewardCategory.TITLE, targetId = "title_inquiris_seeker"),
            MasterRewardItemDef("dimitria_rew_lv4", MasterId.DIMITRIA, 40, "Solar Streak Conductor Blueprint", "Level 40 Weapon Reward.", MasterRewardCategory.WEAPON, targetId = "wpn_solar_conductor"),
            MasterRewardItemDef("dimitria_rew_lv6", MasterId.DIMITRIA, 60, "Crystalline Oracle Insignia", "Level 60 Insignia Reward.", MasterRewardCategory.INSIGNIA, targetId = "insignia_dimitria"),
            MasterRewardItemDef("dimitria_rew_lv8", MasterId.DIMITRIA, 80, "Exclusive Zord: Solar Streak (Proposed)", "Level 80 Proposed Master-exclusive Zord reward.", MasterRewardCategory.EXCLUSIVE_ZORD, isExclusiveZord = true, targetId = "zord_solar_streak"),
            MasterRewardItemDef("dimitria_rew_lv10", MasterId.DIMITRIA, 100, "Exclusive Ranger: Solaris Knight (Proposed)", "Level 100 Proposed Master-exclusive Ranger reward.", MasterRewardCategory.EXCLUSIVE_RANGER, isExclusiveRanger = true, targetId = "mystic_gold"),
            MasterRewardItemDef("dimitria_rew_legacy", MasterId.DIMITRIA, 100, "Dimitria 100% Oracle Legacy Capstone", "Permanent -2 Squad EP Cost & Legacy Title.", MasterRewardCategory.LEGACY, isLegacy = true, targetId = "legacy_dimitria"),
        ),
    )

    fun evaluateCombatBonuses(profile: PlayerProfile): MasterCombatPassiveBonuses {
        var mods = AdditiveStatModifiers.ZERO
        var critBonus = 0
        var startEp = 0
        var maxEp = 0
        var epCostReduction = 0
        var armorPierce = 0f
        var comboDamage = 0f
        var roundRegen = 0f

        // 1. Permanent Legacy Capstones from 100% Completed Masters
        profile.completedMasterIds.forEach { masterKey ->
            when (MasterId.fromIdOrNull(masterKey)) {
                MasterId.MASTER_KAKU -> {
                    mods += AdditiveStatModifiers(defensePct = 0.03f, rangedDefensePct = 0.03f, specialDefensePct = 0.03f)
                }
                MasterId.ZORDON -> comboDamage += 0.03f
                MasterId.GOSEI -> mods += AdditiveStatModifiers(defensePct = 0.03f)
                MasterId.PRINCESS_SHAYLA -> mods += AdditiveStatModifiers(hpPct = 0.03f)
                MasterId.CAPTAIN_MITCHELL -> mods += AdditiveStatModifiers(rangedDefensePct = 0.03f)
                MasterId.DIMITRIA -> epCostReduction += 2
                null -> Unit
            }
        }

        // 2. Active Committed Master's Selected Focus Tree Passive (scaled 1.0x..2.0x across Levels 1..100)
        val activeMaster = MasterId.fromIdOrNull(profile.activeMasterId)
        val activeLevel = if (activeMaster != null) {
            (profile.masterLevels[activeMaster.id] ?: 1L).toInt().coerceIn(1, MAX_MASTER_LEVEL)
        } else {
            0
        }
        val scale = passiveScaleMultiplier(activeLevel)
        if (activeMaster != null) {
            val nodeId = profile.activeMasterFocusNodes[activeMaster.id].orEmpty()
            val node = findFocusNode(activeMaster, nodeId)
            if (node != null && activeLevel >= node.requiredLevel) {
                when (node.id) {
                    "kaku_b0_n1" -> mods += AdditiveStatModifiers(defensePct = 0.08f * scale)
                    "kaku_b2_n1" -> mods += AdditiveStatModifiers(hpPct = 0.10f * scale)
                    "kaku_b2_n3" -> roundRegen += 0.06f * scale
                    "zordon_b0_n1" -> comboDamage += 0.12f * scale
                    "zordon_b0_n2" -> startEp += (5f * scale).toInt()
                    "zordon_b1_n1" -> mods += AdditiveStatModifiers(accuracyFlat = (6f * scale).toInt())
                    "gosei_b0_n1" -> mods += AdditiveStatModifiers(defensePct = 0.08f * scale)
                    "gosei_b1_n2" -> mods += AdditiveStatModifiers(speedFlat = (6f * scale).toInt())
                    "gosei_b2_n2" -> maxEp += (20f * scale).toInt()
                    "shayla_b0_n1" -> mods += AdditiveStatModifiers(attackPct = 0.06f * scale, rangedAttackPct = 0.06f * scale, specialAttackPct = 0.06f * scale)
                    "shayla_b0_n3" -> critBonus += (8f * scale).toInt()
                    "shayla_b1_n1" -> roundRegen += 0.03f * scale
                    "shayla_b2_n2" -> armorPierce += 0.10f * scale
                    "mitchell_b0_n1" -> mods += AdditiveStatModifiers(rangedDefensePct = 0.12f * scale)
                    "mitchell_b1_n1" -> mods += AdditiveStatModifiers(speedFlat = (8f * scale).toInt())
                    "mitchell_b2_n1" -> mods += AdditiveStatModifiers(rangedAttackPct = 0.08f * scale)
                    "dimitria_b0_n1" -> epCostReduction += (2f * scale).toInt()
                    "dimitria_b1_n1" -> mods += AdditiveStatModifiers(specialDefensePct = 0.10f * scale)
                    "dimitria_b2_n1" -> critBonus += (6f * scale).toInt()
                    "dimitria_b2_n2" -> mods += AdditiveStatModifiers(speedFlat = (7f * scale).toInt())
                }
            }
        }

        return MasterCombatPassiveBonuses(
            statModifiers = mods,
            critBonusPct = critBonus,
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
    ): MasterProgressSnapshot {
        val isCommitted = profile.activeMasterId == masterId.id
        val hasStarted = isCommitted ||
            profile.committedMasterIds.contains(masterId.id) ||
            profile.completedMasterIds.contains(masterId.id) ||
            profile.masterLevels.containsKey(masterId.id)
        val lvl = (profile.masterLevels[masterId.id] ?: if (hasStarted) 1L else 0L)
            .toInt()
            .coerceIn(0, MAX_MASTER_LEVEL)
        val xp = if (lvl >= MAX_MASTER_LEVEL) {
            0L
        } else {
            (profile.masterXp[masterId.id] ?: 0L).coerceIn(0L, XP_PER_LEVEL - 1L)
        }
        val masterChallenges = challenges.filter { it.masterId == masterId }
        val completedChallenges = masterChallenges.count {
            it.id in profile.completedMasterChallengeIds
        }
        val isCompleted = profile.completedMasterIds.contains(masterId.id) ||
            (lvl >= MAX_MASTER_LEVEL && masterChallenges.isNotEmpty() && completedChallenges >= masterChallenges.size)
        val completionPercent = when {
            isCompleted -> 100
            !hasStarted -> 0
            else -> {
                val levelPercent = (lvl.toFloat() / MAX_MASTER_LEVEL.toFloat()) * 50f
                val challengePercent = if (masterChallenges.isEmpty()) 0f else {
                    (completedChallenges.toFloat() / masterChallenges.size.toFloat()) * 50f
                }
                (levelPercent + challengePercent).toInt().coerceIn(5, 99)
            }
        }
        // Masters are NEVER auto-assigned: players can commit to any Master when none is active,
        // or switch only after 100% completing their currently committed Master.
        val hasActiveCommitment = profile.activeMasterId.isNotBlank()
        val currentCommittedCompleted = !hasActiveCommitment ||
            profile.completedMasterIds.contains(profile.activeMasterId)
        val canSwitchMaster = currentCommittedCompleted && !isCommitted

        return MasterProgressSnapshot(
            master = masterId,
            level = lvl,
            currentXp = xp,
            xpForNextLevel = XP_PER_LEVEL,
            progressFraction = if (lvl >= MAX_MASTER_LEVEL) 1f else (xp.toFloat() / XP_PER_LEVEL.toFloat()).coerceIn(0f, 1f),
            completedChallengesCount = completedChallenges,
            totalChallengesCount = masterChallenges.size,
            completionPercent = completionPercent,
            isCommitted = isCommitted,
            isCompleted = isCompleted,
            canSwitchMaster = canSwitchMaster,
            activeNodeId = profile.activeMasterFocusNodes[masterId.id],
        )
    }
}
