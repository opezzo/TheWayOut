package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.temporal.WeekFields
import kotlin.math.roundToInt

/**
 * Escalating difficulty tiers for the weekly rotating Nightfall-inspired Special Ops mode.
 * All enemy stat adjustments are strictly additive and NEVER scale with player progression.
 */
enum class SpecialOpsDifficulty(
    val key: String,
    val label: String,
    val badgeColor: Color,
    val levelOffset: Int,
    val enemyHpDeltaPct: Float,
    val enemyOffenseDeltaPct: Float,
    val enemyDefenseDeltaPct: Float,
    val enemySpeedDeltaPct: Float,
    val firstClearCrystals: Long,
    val repeatClearCrystals: Long,
    val bonusCoins: Int,
    val bonusAlloys: Int,
    val bonusCores: Int,
    val tacticalSummary: String,
) {
    OPERATIVE(
        key = "operative",
        label = "Operative",
        badgeColor = DragonEmerald,
        levelOffset = 0,
        enemyHpDeltaPct = 0.0f,
        enemyOffenseDeltaPct = 0.0f,
        enemyDefenseDeltaPct = 0.0f,
        enemySpeedDeltaPct = 0.0f,
        firstClearCrystals = 40L,
        repeatClearCrystals = 15L,
        bonusCoins = 280,
        bonusAlloys = 2,
        bonusCores = 2,
        tacticalSummary = "Baseline Strike Team formation with primary mission hazard active.",
    ),
    VETERAN(
        key = "veteran",
        label = "Veteran",
        badgeColor = CyberCyan,
        levelOffset = 6,
        enemyHpDeltaPct = 0.28f,
        enemyOffenseDeltaPct = 0.22f,
        enemyDefenseDeltaPct = 0.20f,
        enemySpeedDeltaPct = 0.06f,
        firstClearCrystals = 65L,
        repeatClearCrystals = 25L,
        bonusCoins = 420,
        bonusAlloys = 4,
        bonusCores = 3,
        tacticalSummary = "Adds an Elite Sentinel/Engineer escort and amplified encounter resistance.",
    ),
    HEROIC(
        key = "heroic",
        label = "Heroic",
        badgeColor = MorphinGold,
        levelOffset = 14,
        enemyHpDeltaPct = 0.58f,
        enemyOffenseDeltaPct = 0.44f,
        enemyDefenseDeltaPct = 0.40f,
        enemySpeedDeltaPct = 0.12f,
        firstClearCrystals = 95L,
        repeatClearCrystals = 40L,
        bonusCoins = 620,
        bonusAlloys = 6,
        bonusCores = 5,
        tacticalSummary = "Reinforced elite squad + dual-archetype Boss pressure & heavy defense plating.",
    ),
    NIGHTFALL(
        key = "nightfall",
        label = "Nightfall",
        badgeColor = RangerCrimson,
        levelOffset = 22,
        enemyHpDeltaPct = 0.92f,
        enemyOffenseDeltaPct = 0.68f,
        enemyDefenseDeltaPct = 0.62f,
        enemySpeedDeltaPct = 0.18f,
        firstClearCrystals = 140L,
        repeatClearCrystals = 60L,
        bonusCoins = 900,
        bonusAlloys = 9,
        bonusCores = 7,
        tacticalSummary = "Pinnacle Black-Ops strike: full elite vanguard, apex Boss & maximum Spec Ops Crystal payout.",
    ),
    MASTER(
        key = "master",
        label = "Master",
        badgeColor = Color(0xFFFF6B35),
        levelOffset = 34,
        enemyHpDeltaPct = 1.85f,
        enemyOffenseDeltaPct = 1.45f,
        enemyDefenseDeltaPct = 1.25f,
        enemySpeedDeltaPct = 0.28f,
        firstClearCrystals = 210L,
        repeatClearCrystals = 95L,
        bonusCoins = 1350,
        bonusAlloys = 14,
        bonusCores = 11,
        tacticalSummary = "15,000+ PR Master Difficulty with a rotating Weekly Master Debuff & percentage chance to drop this mission's permanent Black-Ops Exclusive Weapon.",
    );

    fun additiveEnemyModifiers(): AdditiveStatModifiers = AdditiveStatModifiers(
        hpPct = enemyHpDeltaPct,
        speedPct = enemySpeedDeltaPct,
        accuracyPct = enemySpeedDeltaPct * 0.5f,
        attackPct = enemyOffenseDeltaPct,
        rangedAttackPct = enemyOffenseDeltaPct,
        specialAttackPct = enemyOffenseDeltaPct,
        defensePct = enemyDefenseDeltaPct,
        rangedDefensePct = enemyDefenseDeltaPct,
        specialDefensePct = enemyDefenseDeltaPct,
    )

    companion object {
        fun fromKey(key: String?): SpecialOpsDifficulty =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: OPERATIVE
    }
}

/**
 * Distinguishes rotating Special Ops missions from the two dedicated Special Ops Arenas:
 * - [ROTATING_OPERATION]: 6 weekly rotating operations (Ranger-focused, Zord-focused, Multi-Zord, Boss).
 * - [STANDARD_ARENA]: 3-Ranger team Arena supporting Standard Ranger combat, Zord encounters,
 *   Multi-Zord battles, weekly modifiers, and separate Standard Arena progression & rewards.
 * - [APEX_ARENA]: 1-Ranger solo Arena with strictly NO Zord participation, solo combat progression,
 *   weekly modifiers, and separate Apex Arena progression & rewards.
 */
enum class SpecialOpsArenaMode(
    val key: String,
    val title: String,
    val subtitle: String,
    val maxDeployedRangers: Int,
    val allowZords: Boolean,
    val accentColor: Color,
) {
    ROTATING_OPERATION(
        key = "rotating_op",
        title = "Weekly Rotating Operations",
        subtitle = "6 Active High-Stakes Operations • Ranger, Zord, Multi-Zord & Boss Strikes",
        maxDeployedRangers = 5,
        allowZords = true,
        accentColor = CyberCyan,
    ),
    STANDARD_ARENA(
        key = "standard_arena",
        title = "Standard Arena (3-Ranger Triad)",
        subtitle = "3-Ranger Team Activity • Ranger Combat, Zord & Multi-Zord Battles • Weekly Arena Modifiers",
        maxDeployedRangers = 3,
        allowZords = true,
        accentColor = MorphinGold,
    ),
    APEX_ARENA(
        key = "apex_arena",
        title = "Apex Arena (Solo 1-Ranger Crucible)",
        subtitle = "1 Ranger Only • Strictly NO Zord Participation • Solo Combat Progression & Weekly Modifiers",
        maxDeployedRangers = 1,
        allowZords = false,
        accentColor = RangerCrimson,
    ),
}

data class SpecialOpsWeeklyModifierDef(
    val id: String,
    val title: String,
    val summary: String,
    val enemyHpBonusPct: Float,
    val enemyAtkBonusPct: Float,
    val crystalBonus: Long,
    val accentColor: Color,
)

/**
 * Special Ops ONLY Master Difficulty weekly debuff.
 * Each weekly rotating Special Ops mission receives one deterministically chosen debuff
 * for the entire weekly rotation, refreshing when the week changes.
 * STRICTLY NEVER applied to Expeditions.
 */
data class SpecOpsMasterDebuffDef(
    val id: String,
    val title: String,
    val summary: String,
    val allyAtkPenaltyPct: Float = 0f,
    val allyDefPenaltyPct: Float = 0f,
    val allyHealReductionPct: Float = 0f,
    val allyEpGainReduction: Int = 0,
    val startBattleEpDrain: Int = 0,
    val enemyCritBonusPct: Int = 0,
    val enemyDamageBonusPct: Float = 0f,
    val accentColor: Color = Color(0xFFFF6B35),
) {
    val name: String get() = title
    val description: String get() = summary
}

data class SpecialOpsMissionDef(
    val id: String,
    val codeName: String,
    val title: String,
    val sector: String,
    val hazardTitle: String,
    val hazardDescription: String,
    val primaryObjective: String,
    val isZordOperation: Boolean,
    val baseRecommendedLevel: Int,
    val baseRecommendedPower: Int,
    val accentColor: Color,
    val baseEnemies: List<EnemyTemplate>,
    val eliteReinforcement: EnemyTemplate?,
    val nightfallEscort: EnemyTemplate?,
    val giantBoss: EnemyTemplate?,
    val rewardShardTargetId: String,
    val rewardShardAmount: Int,
    val isZordShardReward: Boolean = false,
    val allowMultiZordDeployment: Boolean = false,
    val arenaMode: SpecialOpsArenaMode = SpecialOpsArenaMode.ROTATING_OPERATION,
    val arenaTier: Int = 0,
    val maxDeployedRangers: Int = 5,
    val allowZords: Boolean = true,
    @param:DrawableRes val customBackdropResId: Int? = null,
    val environmentCue: String? = null,
)

data class SpecialOpsWeeklyChallengeDef(
    val id: String,
    val title: String,
    val description: String,
    val targetCount: Long,
    val rewardCrystals: Long,
    val bonusCoins: Int = 250,
    val metricKey: String, // "ops_clears", "veteran_plus_clears", "nightfall_clears", "zord_ops_clears", "standard_arena_clears", "apex_arena_clears"
)

enum class SpecialOpsShopItemKind {
    RANGER_UNLOCK,
    RANGER_SHARDS,
    ZORD_UNLOCK,
    ZORD_SHARDS,
    SUPPLY_PACK,
}

data class SpecialOpsShopListing(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val kind: SpecialOpsShopItemKind,
    val crystalCost: Long,
    val targetId: String,
    val amount: Int,
    val weeklyLimit: Int, // 0 = unlimited; 1 = one-time unlock or 1/week
    val isOneTimeLifetimeUnlock: Boolean = false,
    val duplicateRefundShards: Int = 20,
    val accentColor: Color = DragonEmerald,
)

data class SpecialOpsRewardPreview(
    val missionId: String,
    val difficulty: SpecialOpsDifficulty,
    val isFirstClear: Boolean,
    val specOpsCrystals: Long,
    val coins: Int,
    val alloys: Int,
    val cores: Int,
    val shardTargetId: String,
    val shardAmount: Int,
    val isZordShard: Boolean,
    val recommendedLevel: Int,
    val recommendedPower: Int,
)

/**
 * Weekly rotating Nightfall-inspired Special Ops mode, Standard Arena (3-Ranger Triad),
 * Apex Arena (1-Ranger Solo, No Zords), Spec Ops Crystal economy, and expanded Special Ops Shop.
 *
 * Key guarantees:
 * - Rotates 6 active operations per ISO week out of an expanded 18-operation rotating pool
 *   (3 rotation sets x 6 varied missions: Ranger-focused, Boss vanguard, Zord-focused, and Multi-Zord).
 * - Implements Standard Arena (3-Ranger team activity with Ranger, Zord, and Multi-Zord encounters + separate progression/rewards).
 * - Implements Apex Arena (1-Ranger solo activity with strictly NO Zord participation + separate progression/rewards).
 * - Preserves Green Samurai Ranger (`ninja_green`), Samurai Star Zord (`zord_samurai_star`),
 *   and adds unassigned Megazords (`zord_dragonzord_battle_mode`, `zord_thundersaurus`,
 *   `zord_delta_squad`, `zord_shogun_megazord`) plus additional eligible recruitment options to the Special Ops Shop.
 */
object SpecialOpsCatalog {

    const val WEEKLY_ACTIVE_MISSION_COUNT: Int = 6
    const val STANDARD_ARENA_MAX_RANGERS: Int = 3
    const val APEX_ARENA_MAX_RANGERS: Int = 1
    const val MASTER_DIFFICULTY_BASE_POWER_RATING: Int = 15_000

    /** Dedicated Master Difficulty Weekly Debuff Pool — STRICTLY for Special Ops rotating missions. */
    val masterDifficultyDebuffPool: List<SpecOpsMasterDebuffDef> = listOf(
        SpecOpsMasterDebuffDef(
            id = "master_debuff_grid_siphon",
            title = "Grid Siphon Protocol",
            summary = "Rangers start with -18 EP and generate -6 EP per action during this Master Special Op.",
            allyEpGainReduction = 6,
            startBattleEpDrain = 18,
            accentColor = Color(0xFF8B5CF6),
        ),
        SpecOpsMasterDebuffDef(
            id = "master_debuff_armor_corrosion",
            title = "Corrosive Fallout",
            summary = "Squad Defense reduced by 16% and enemy strikes deal +12% additional damage.",
            allyDefPenaltyPct = 0.16f,
            enemyDamageBonusPct = 0.12f,
            accentColor = Color(0xFFEF4444),
        ),
        SpecOpsMasterDebuffDef(
            id = "master_debuff_suppressor_field",
            title = "Dampening Field",
            summary = "Ranger Attack output dampened by 14% while enemy critical chance rises by +15%.",
            allyAtkPenaltyPct = 0.14f,
            enemyCritBonusPct = 15,
            accentColor = Color(0xFFF59E0B),
        ),
        SpecOpsMasterDebuffDef(
            id = "master_debuff_medbay_jam",
            title = "Triage Jammer",
            summary = "Incoming squad healing & shields reduced by 35% throughout the operation.",
            allyHealReductionPct = 0.35f,
            accentColor = Color(0xFF06B6D4),
        ),
        SpecOpsMasterDebuffDef(
            id = "master_debuff_overclocked_hostiles",
            title = "Hostile Overclock",
            summary = "Enemies deal +18% amplified damage and gain +10% critical strike chance.",
            enemyDamageBonusPct = 0.18f,
            enemyCritBonusPct = 10,
            accentColor = RangerCrimson,
        ),
        SpecOpsMasterDebuffDef(
            id = "master_debuff_static_shear",
            title = "Morphin Static Shear",
            summary = "Rangers lose 10% Attack & 10% Defense and start with -12 EP under orbital jamming.",
            allyAtkPenaltyPct = 0.10f,
            allyDefPenaltyPct = 0.10f,
            startBattleEpDrain = 12,
            accentColor = Color(0xFFFF6B35),
        ),
    )

    /**
     * Deterministically selects one Master Difficulty debuff for a rotating Special Ops mission
     * for the given ISO week. Consistent throughout the week, refreshes when [weekKey] changes.
     */
    fun weeklyMasterDebuffFor(
        operationId: String,
        weekKey: String = currentWeekKey(),
    ): SpecOpsMasterDebuffDef {
        val seed = (weekRotationIndex(weekKey) * 131) xor operationId.hashCode()
        val idx = ((seed % masterDifficultyDebuffPool.size) + masterDifficultyDebuffPool.size) % masterDifficultyDebuffPool.size
        return masterDifficultyDebuffPool[idx]
    }

    /** Deterministic UTC ISO week key (e.g., "2026-W48"). */
    fun currentWeekKey(date: LocalDate = LocalDate.now(ZoneOffset.UTC)): String {
        val wf = WeekFields.ISO
        val week = date.get(wf.weekOfWeekBasedYear())
        val year = date.get(wf.weekBasedYear())
        return "%04d-W%02d".format(year, week)
    }

    /** Deterministic integer week index for rotation math. */
    fun weekRotationIndex(weekKey: String): Int {
        val parts = weekKey.split("-W")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: 2026
        val week = parts.getOrNull(1)?.toIntOrNull() ?: 1
        return ((year * 53) + week).coerceAtLeast(0)
    }

    val weeklyArenaModifiers: List<SpecialOpsWeeklyModifierDef> = listOf(
        SpecialOpsWeeklyModifierDef(
            id = "arena_mod_grid_surge",
            title = "Morphin Grid Overdrive",
            summary = "Enemies +18% HP & +12% Offense • +25 Bonus Spec Ops Crystals on Arena Clear",
            enemyHpBonusPct = 0.18f,
            enemyAtkBonusPct = 0.12f,
            crystalBonus = 25L,
            accentColor = CyberCyan,
        ),
        SpecialOpsWeeklyModifierDef(
            id = "arena_mod_iron_phalanx",
            title = "Troobian Iron Phalanx",
            summary = "Enemies +22% HP & hardened armor plating • +30 Bonus Spec Ops Crystals on Arena Clear",
            enemyHpBonusPct = 0.22f,
            enemyAtkBonusPct = 0.10f,
            crystalBonus = 30L,
            accentColor = MorphinGold,
        ),
        SpecialOpsWeeklyModifierDef(
            id = "arena_mod_blood_moon",
            title = "Crimson Eclipse Protocol",
            summary = "Enemies +15% HP & +18% Offense • +35 Bonus Spec Ops Crystals on Arena Clear",
            enemyHpBonusPct = 0.15f,
            enemyAtkBonusPct = 0.18f,
            crystalBonus = 35L,
            accentColor = RangerCrimson,
        ),
    )

    fun activeStandardArenaModifier(weekKey: String = currentWeekKey()): SpecialOpsWeeklyModifierDef =
        weeklyArenaModifiers[weekRotationIndex(weekKey) % weeklyArenaModifiers.size]

    fun activeApexArenaModifier(weekKey: String = currentWeekKey()): SpecialOpsWeeklyModifierDef =
        weeklyArenaModifiers[(weekRotationIndex(weekKey) + 1) % weeklyArenaModifiers.size]

    /**
     * Full 18-operation rotating pool (3 distinct weekly rotation sets x 6 operations each).
     * Every week includes:
     * - 2 Ranger-focused tactical/incursion operations
     * - 1 Ranger + Giant Boss operation
     * - 1 Elite Ranger Boss Gauntlet
     * - 1 Zord-focused Special Operation
     * - 1 Multi-Zord Squadron Special Operation
     */
    val allRotatingOperations: List<SpecialOpsMissionDef> = listOf(
        // === ROTATION GROUP A (6 Operations) ===
        SpecialOpsMissionDef(
            id = "specop_samurai_citadel",
            codeName = "OP-01 • EMERALD STORM",
            title = "Lothor's Cyber-Dojo Breach",
            sector = "Blue Bay Harbor — Orbital Spire",
            hazardTitle = "Lightning Disruption Field",
            hazardDescription = "Kelzak elites jam ranged telemetry while Zurgane reinforces frontline melee armor.",
            primaryObjective = "Eliminate Kelzak Strikers and defeat General Zurgane.",
            isZordOperation = false,
            baseRecommendedLevel = 12,
            baseRecommendedPower = 1180,
            accentColor = DragonEmerald,
            baseEnemies = listOf(
                EnemyTemplate("spec_kelzak_1", "Kelzak Shadow Blade", false, 920, 128, 56, 108, Color(0xFF059669), OpponentTier.MAJOR),
                EnemyTemplate("spec_zurgane", "General Zurgane", false, 1520, 156, 74, 102, MorphinGold, OpponentTier.BOSS),
            ),
            eliteReinforcement = EnemyTemplate("spec_aegis_droid", "Samurai Sentinel Drone", false, 1180, 134, 82, 90, Color(0xFF3B82F6), OpponentTier.MAJOR),
            nightfallEscort = EnemyTemplate("spec_motodrone", "Motodrone Overclock", false, 1340, 162, 72, 112, RangerCrimson, OpponentTier.MAJOR),
            giantBoss = null,
            rewardShardTargetId = "ninja_green",
            rewardShardAmount = 4,
            customBackdropResId = R.drawable.img_expedition_bg_coastal_wind_cliffs,
        ),
        SpecialOpsMissionDef(
            id = "specop_shattered_relay",
            codeName = "OP-02 • GRID BLACKOUT",
            title = "Shattered Relay Suppression",
            sector = "Morphin Grid Conduit 09",
            hazardTitle = "Grid Static Overcharge",
            hazardDescription = "Enemy Conduits build Special Attack pressure rapidly; bring Special Defense or precision control.",
            primaryObjective = "Neutralize Psycho Relay Operatives and shut down Master Vile's Conduit.",
            isZordOperation = false,
            baseRecommendedLevel = 16,
            baseRecommendedPower = 1420,
            accentColor = ShadowViolet,
            baseEnemies = listOf(
                EnemyTemplate("spec_quantron_sniper", "Quantron Rail Sniper", false, 960, 146, 58, 110, CyberCyan, OpponentTier.MAJOR),
                EnemyTemplate("spec_master_vile_echo", "Master Vile Conduit", false, 1680, 166, 78, 104, ShadowViolet, OpponentTier.BOSS),
            ),
            eliteReinforcement = EnemyTemplate("spec_engineer_turret", "Dark Specter Engineer", false, 1220, 136, 80, 96, MorphinGold, OpponentTier.MAJOR),
            nightfallEscort = EnemyTemplate("spec_psycho_shade", "Psycho Shadow Assassin", false, 1280, 170, 68, 122, ShadowViolet, OpponentTier.MAJOR),
            giantBoss = null,
            rewardShardTargetId = "ninja_crimson",
            rewardShardAmount = 4,
            customBackdropResId = R.drawable.img_tower_bg_advanced,
        ),
        SpecialOpsMissionDef(
            id = "specop_troobian_siege",
            codeName = "OP-03 • IRON VERDICT",
            title = "Troobian Dreadnought Lockdown",
            sector = "Newtech City — Perimeter 7",
            hazardTitle = "Ballistic Suppression",
            hazardDescription = "Krybot marksmen target exposed squads with high Ranged Attack volleys.",
            primaryObjective = "Breach the Krybot artillery line and defeat Emperor Gruumm.",
            isZordOperation = false,
            baseRecommendedLevel = 20,
            baseRecommendedPower = 1680,
            accentColor = CyberCyan,
            baseEnemies = listOf(
                EnemyTemplate("spec_krybot_gunner", "Blue-Head Krybot Sniper", false, 1040, 152, 62, 106, CyberCyan, OpponentTier.MAJOR),
                EnemyTemplate("spec_gruumm_ops", "Emperor Gruumm", false, 1840, 174, 84, 104, RangerCrimson, OpponentTier.BOSS),
            ),
            eliteReinforcement = EnemyTemplate("spec_troobian_sentinel", "Troobian Bulwark Sentinel", false, 1360, 140, 92, 88, Color(0xFF3B82F6), OpponentTier.MAJOR),
            nightfallEscort = EnemyTemplate("spec_krybot_engineer", "Krybot Siege Engineer", false, 1320, 148, 86, 98, MorphinGold, OpponentTier.MAJOR),
            giantBoss = null,
            rewardShardTargetId = "spd_blue",
            rewardShardAmount = 4,
            customBackdropResId = R.drawable.img_pixel_arena_cityscape,
        ),
        SpecialOpsMissionDef(
            id = "specop_samurai_titan_clash",
            codeName = "OP-04 • TITAN PROTOCOL",
            title = "Abyssal Mecha Siege",
            sector = "Blue Bay Harbor — Sea Wall",
            hazardTitle = "Heavy Armor Resonance",
            hazardDescription = "Pure Zord/Megazord Special Operation. Exploit RPS behavior counters and elemental Special/Grid breaks.",
            primaryObjective = "Deploy your Zord or Megazord to dismantle the Zurgane War Colossus.",
            isZordOperation = true,
            baseRecommendedLevel = 15,
            baseRecommendedPower = 2450,
            accentColor = MorphinGold,
            baseEnemies = emptyList(),
            eliteReinforcement = null,
            nightfallEscort = null,
            giantBoss = EnemyTemplate("spec_zurgane_colossus", "Zurgane War Colossus", true, 4150, 268, 128, 98, DragonEmerald, OpponentTier.GIANT_BOSS),
            rewardShardTargetId = "zord_samurai_star",
            rewardShardAmount = 4,
            isZordShardReward = true,
            customBackdropResId = R.drawable.img_expedition_bg_coastal_wind_cliffs,
        ),
        SpecialOpsMissionDef(
            id = "specop_thunder_triad_convoy",
            codeName = "OP-05 • MULTI-ZORD SQUADRON",
            title = "Thunder Triad Orbital Convoy",
            sector = "Orbital Drydock — Sector 12",
            hazardTitle = "Synchronized Dual-Core Volley",
            hazardDescription = "Multi-Zord Special Operation supporting up to 3 deployed Zords and in-battle Zord Fusion combinations.",
            primaryObjective = "Deploy a Multi-Zord squadron to destroy Lothor's Hyper-Destroyer.",
            isZordOperation = true,
            allowMultiZordDeployment = true,
            baseRecommendedLevel = 19,
            baseRecommendedPower = 2780,
            accentColor = RangerBlue,
            baseEnemies = emptyList(),
            eliteReinforcement = null,
            nightfallEscort = null,
            giantBoss = EnemyTemplate("spec_lothor_destroyer", "Lothor Hyper-Destroyer", true, 4880, 284, 136, 104, RangerBlue, OpponentTier.GIANT_BOSS),
            rewardShardTargetId = "zord_delta_squad",
            rewardShardAmount = 5,
            isZordShardReward = true,
            customBackdropResId = R.drawable.img_terra_venture_exterior,
        ),
        SpecialOpsMissionDef(
            id = "specop_crimson_thunder_ambush",
            codeName = "OP-06 • THUNDER ESCALATION",
            title = "Thunder Academy Siege & Titan Wake",
            sector = "Thunder Ninja Valley",
            hazardTitle = "Two-Phase Boss Escalation",
            hazardDescription = "Full Ranger strike followed by a Giant Boss escalation phase.",
            primaryObjective = "Defeat Choobo's strike team, then engage the Giant Super-Choobo Goliath.",
            isZordOperation = false,
            allowMultiZordDeployment = true,
            baseRecommendedLevel = 22,
            baseRecommendedPower = 1920,
            accentColor = RangerCrimson,
            baseEnemies = listOf(
                EnemyTemplate("spec_choobo_guard", "Kelzak Fury Captain", false, 1140, 154, 70, 110, RangerCrimson, OpponentTier.MAJOR),
                EnemyTemplate("spec_choobo_boss", "Lieutenant Choobo", false, 1890, 178, 86, 108, MorphinGold, OpponentTier.BOSS),
            ),
            eliteReinforcement = EnemyTemplate("spec_marah_kapri", "Marah & Kapri Tech Unit", false, 1350, 152, 84, 104, CyberCyan, OpponentTier.MAJOR),
            nightfallEscort = EnemyTemplate("spec_vexacus_hunter", "Vexacus Bounty Vanguard", false, 1460, 176, 80, 118, ShadowViolet, OpponentTier.MAJOR),
            giantBoss = EnemyTemplate("spec_choobo_goliath", "Super-Choobo Goliath", true, 4200, 265, 126, 98, RangerCrimson, OpponentTier.GIANT_BOSS),
            rewardShardTargetId = "ninja_navy",
            rewardShardAmount = 5,
            customBackdropResId = R.drawable.img_expedition_bg_mountain_canyon,
        ),

        // === ROTATION GROUP B (6 Operations) ===
        SpecialOpsMissionDef(
            id = "specop_dark_fortress_raid",
            codeName = "OP-07 • ECLIPSE BREACH",
            title = "Astronema Satellite Reactor Raid",
            sector = "KO-35 Orbital Wreckage",
            hazardTitle = "Gravity Armor Plating",
            hazardDescription = "Ecliptor and Quantron guards pair heavy Melee Defense with relentless counterattacks.",
            primaryObjective = "Disable the reactor guards and defeat Commander Ecliptor.",
            isZordOperation = false,
            baseRecommendedLevel = 13,
            baseRecommendedPower = 1240,
            accentColor = RangerCrimson,
            baseEnemies = listOf(
                EnemyTemplate("spec_quantron_guard", "Quantron Bulwark", false, 1020, 134, 72, 94, Color(0xFF3B82F6), OpponentTier.MAJOR),
                EnemyTemplate("spec_ecliptor_ops", "Commander Ecliptor", false, 1580, 162, 78, 108, DragonEmerald, OpponentTier.BOSS),
            ),
            eliteReinforcement = EnemyTemplate("spec_quantron_blaster", "Quantron Laser Officer", false, 1120, 148, 66, 106, CyberCyan, OpponentTier.MAJOR),
            nightfallEscort = EnemyTemplate("spec_darkonda_shade", "Darkonda Infiltrator", false, 1320, 168, 70, 118, ShadowViolet, OpponentTier.MAJOR),
            giantBoss = null,
            rewardShardTargetId = "ninja_green",
            rewardShardAmount = 4,
            customBackdropResId = R.drawable.img_bg_cutscene_megaship_bridge,
        ),
        SpecialOpsMissionDef(
            id = "specop_mesogog_lab",
            codeName = "OP-08 • BIO-MUTAGEN",
            title = "Island Fortress Bio-Lockdown",
            sector = "Mesogog's Island Spire",
            hazardTitle = "Bio-Acid Disruption",
            hazardDescription = "Tyrannodrone Engineers fortify Ranged Defense while Zeltrax rushes weak backline units.",
            primaryObjective = "Break Mesogog's Island Fortress defense grid.",
            isZordOperation = false,
            baseRecommendedLevel = 17,
            baseRecommendedPower = 1480,
            accentColor = DragonEmerald,
            baseEnemies = listOf(
                EnemyTemplate("spec_tyrannodrone_eng", "Tyrannodrone Tech", false, 1080, 142, 74, 98, MorphinGold, OpponentTier.MAJOR),
                EnemyTemplate("spec_mesogog_ops", "Apex Mesogog", false, 1740, 168, 82, 110, DragonEmerald, OpponentTier.BOSS),
            ),
            eliteReinforcement = EnemyTemplate("spec_zeltrax_ops", "Zeltrax Vanguard", false, 1280, 160, 74, 114, ShadowViolet, OpponentTier.MAJOR),
            nightfallEscort = EnemyTemplate("spec_bio_sentinel", "Mutagen Sentinel", false, 1420, 146, 94, 90, Color(0xFF3B82F6), OpponentTier.MAJOR),
            giantBoss = null,
            rewardShardTargetId = "dino_red",
            rewardShardAmount = 4,
            customBackdropResId = R.drawable.img_expedition_bg_subcraft_vault,
        ),
        SpecialOpsMissionDef(
            id = "specop_briarwood_rift",
            codeName = "OP-09 • UNDERWORLD RIFT",
            title = "Underworld Gate Containment",
            sector = "Briarwood Forest — Dark Seal",
            hazardTitle = "Arcane Ward Barrier",
            hazardDescription = "Underworld mages boast elevated Special Defense; mix Melee & Ranged strikes to break through.",
            primaryObjective = "Seal the Underworld Rift by defeating Koragg & Morticon's vanguard.",
            isZordOperation = false,
            baseRecommendedLevel = 21,
            baseRecommendedPower = 1740,
            accentColor = ShadowViolet,
            baseEnemies = listOf(
                EnemyTemplate("spec_hidiac_mage", "Styxoid Arcane Caster", false, 1040, 152, 68, 104, ShadowViolet, OpponentTier.MAJOR),
                EnemyTemplate("spec_koragg_ops", "Koragg the Knight Wolf", false, 1880, 176, 88, 108, ShadowViolet, OpponentTier.BOSS),
            ),
            eliteReinforcement = EnemyTemplate("spec_morticon_warden", "Underworld Warden", false, 1420, 150, 96, 86, Color(0xFF3B82F6), OpponentTier.MAJOR),
            nightfallEscort = EnemyTemplate("spec_necrolai_ops", "Necrolai Shadow Wing", false, 1280, 166, 70, 120, RangerCrimson, OpponentTier.MAJOR),
            giantBoss = null,
            rewardShardTargetId = "mystic_blue",
            rewardShardAmount = 4,
            customBackdropResId = R.drawable.img_tower_bg_expert_zedd,
        ),
        SpecialOpsMissionDef(
            id = "specop_samurai_sky_defense",
            codeName = "OP-10 • SKY INTERCEPT",
            title = "Stratosphere Zord Intercept",
            sector = "Upper Atmosphere — Sector 4",
            hazardTitle = "High-Altitude Crossfire",
            hazardDescription = "Pure Zord/Megazord Special Operation. Fast enemy Dreadnought tests Accuracy and Ranged Defense.",
            primaryObjective = "Intercept and destroy the Orbital Cyclopsis Mk-II.",
            isZordOperation = true,
            baseRecommendedLevel = 16,
            baseRecommendedPower = 2550,
            accentColor = CyberCyan,
            baseEnemies = emptyList(),
            eliteReinforcement = null,
            nightfallEscort = null,
            giantBoss = EnemyTemplate("spec_cyclopsis_mk2", "Orbital Cyclopsis Mk-II", true, 4320, 276, 132, 104, CyberCyan, OpponentTier.GIANT_BOSS),
            rewardShardTargetId = "zord_samurai_star",
            rewardShardAmount = 4,
            isZordShardReward = true,
            customBackdropResId = R.drawable.img_bg_act3_upper_atmosphere,
        ),
        SpecialOpsMissionDef(
            id = "specop_dino_thunder_colossus",
            codeName = "OP-11 • MULTI-ZORD BREACH",
            title = "Replicant Zord Squadron Clash",
            sector = "Reefside Crater — Faultline",
            hazardTitle = "Seismic Shockwave Field",
            hazardDescription = "Multi-Zord Special Operation supporting up to 3 Zords against Zeltrax's Aerial Assault Craft.",
            primaryObjective = "Deploy your Zord squadron to crush the Replicant Goliath.",
            isZordOperation = true,
            allowMultiZordDeployment = true,
            baseRecommendedLevel = 20,
            baseRecommendedPower = 2840,
            accentColor = MorphinGold,
            baseEnemies = emptyList(),
            eliteReinforcement = null,
            nightfallEscort = null,
            giantBoss = EnemyTemplate("spec_zeltrax_colossus", "Zeltrax Replicant Colossus", true, 4960, 288, 140, 106, MorphinGold, OpponentTier.GIANT_BOSS),
            rewardShardTargetId = "zord_thundersaurus",
            rewardShardAmount = 5,
            isZordShardReward = true,
            customBackdropResId = R.drawable.img_expedition_bg_desert_foundry,
        ),
        SpecialOpsMissionDef(
            id = "specop_astro_sector_purge",
            codeName = "OP-12 • ASTRO VANGUARD",
            title = "Dark Specter Fleet Purge",
            sector = "Cimmerian Perimeter",
            hazardTitle = "Plasma Barrage & Titan Drop",
            hazardDescription = "Two-stage Ranger & Giant Boss operation in deep space.",
            primaryObjective = "Repel Darkonda's boarding squad and destroy the Dark Fortress Dreadnought.",
            isZordOperation = false,
            allowMultiZordDeployment = true,
            baseRecommendedLevel = 23,
            baseRecommendedPower = 1980,
            accentColor = RangerBlue,
            baseEnemies = listOf(
                EnemyTemplate("spec_cimmerian_guard", "Quantron Assault Captain", false, 1180, 158, 72, 112, RangerBlue, OpponentTier.MAJOR),
                EnemyTemplate("spec_darkonda_boss", "Darkonda Prime", false, 1920, 180, 88, 114, ShadowViolet, OpponentTier.BOSS),
            ),
            eliteReinforcement = EnemyTemplate("spec_ecliptor_vanguard", "Cyber-Ecliptor Escort", false, 1420, 166, 86, 108, DragonEmerald, OpponentTier.MAJOR),
            nightfallEscort = EnemyTemplate("spec_psycho_blue_echo", "Psycho Blue Replicant", false, 1490, 178, 82, 120, CyberCyan, OpponentTier.MAJOR),
            giantBoss = EnemyTemplate("spec_dark_dreadnought", "Dark Specter Dreadnought", true, 4420, 272, 132, 102, RangerBlue, OpponentTier.GIANT_BOSS),
            rewardShardTargetId = "in_space_blue",
            rewardShardAmount = 5,
            customBackdropResId = R.drawable.img_bg_act3_deep_space_transit,
        ),

        // === ROTATION GROUP C (6 Operations) ===
        SpecialOpsMissionDef(
            id = "specop_moon_palace_strike",
            codeName = "OP-13 • LUNAR THRONE",
            title = "Moon Palace Vanguard Strike",
            sector = "Lunar Palace — Dark Balcony",
            hazardTitle = "Z-Staff Overload",
            hazardDescription = "Lord Zedd's throne guard shields his Special bursts until the Sentinel escort falls.",
            primaryObjective = "Defeat Goldar's guard and force Lord Zedd to retreat.",
            isZordOperation = false,
            baseRecommendedLevel = 14,
            baseRecommendedPower = 1300,
            accentColor = RangerCrimson,
            baseEnemies = listOf(
                EnemyTemplate("spec_tengu_elite", "Tengu Shadow Captain", false, 980, 140, 62, 114, ShadowViolet, OpponentTier.MAJOR),
                EnemyTemplate("spec_lord_zedd_ops", "Lord Zedd", false, 1660, 168, 82, 106, RangerCrimson, OpponentTier.BOSS),
            ),
            eliteReinforcement = EnemyTemplate("spec_goldar_sentinel", "Goldar Royal Sentinel", false, 1340, 148, 92, 92, MorphinGold, OpponentTier.MAJOR),
            nightfallEscort = EnemyTemplate("spec_finster_engineer", "Finster Clay Engineer", false, 1260, 142, 84, 96, CyberCyan, OpponentTier.MAJOR),
            giantBoss = null,
            rewardShardTargetId = "ninja_green",
            rewardShardAmount = 4,
            customBackdropResId = R.drawable.img_dungeon_moon_throne_sanctum,
        ),
        SpecialOpsMissionDef(
            id = "specop_aquitar_abyss",
            codeName = "OP-14 • DEEP CURRENT",
            title = "Hydro-Hog Trench Counterstrike",
            sector = "Aquitar Deep Relay",
            hazardTitle = "Pressure Drain",
            hazardDescription = "Hydro-Hog drains squad energy while heavy trench defenders soak melee blows.",
            primaryObjective = "Secure the Aquitar relay and defeat Hydro-Hog.",
            isZordOperation = false,
            baseRecommendedLevel = 18,
            baseRecommendedPower = 1540,
            accentColor = CyberCyan,
            baseEnemies = listOf(
                EnemyTemplate("spec_tengu_marksman", "Aquitar Sting Blaster", false, 1020, 148, 66, 108, CyberCyan, OpponentTier.MAJOR),
                EnemyTemplate("spec_hydro_hog_ops", "Hydro-Hog Apex", false, 1780, 170, 86, 102, Color(0xFF3B82F6), OpponentTier.BOSS),
            ),
            eliteReinforcement = EnemyTemplate("spec_trench_sentinel", "Abyssal Bulwark", false, 1380, 144, 96, 86, Color(0xFF3B82F6), OpponentTier.MAJOR),
            nightfallEscort = EnemyTemplate("spec_kelzak_assassin", "Abyssal Shadow Blade", false, 1300, 170, 72, 118, DragonEmerald, OpponentTier.MAJOR),
            giantBoss = null,
            rewardShardTargetId = "alien_white",
            rewardShardAmount = 4,
            customBackdropResId = R.drawable.img_expedition_bg_subcraft_vault,
        ),
        SpecialOpsMissionDef(
            id = "specop_psycho_gauntlet",
            codeName = "OP-15 • PSYCHO PROTOCOL",
            title = "Psycho Replicant Gauntlet",
            sector = "Dark Dimension Nexus",
            hazardTitle = "Adaptive Counter-Matrix",
            hazardDescription = "Psycho Replicants adapt rapidly across Melee, Ranged, and Special patterns.",
            primaryObjective = "Survive the gauntlet and purge Psycho Black Replicant.",
            isZordOperation = false,
            baseRecommendedLevel = 22,
            baseRecommendedPower = 1820,
            accentColor = MorphinGold,
            baseEnemies = listOf(
                EnemyTemplate("spec_psycho_marksman", "Psycho Crimson Striker", false, 1120, 158, 70, 114, RangerCrimson, OpponentTier.MAJOR),
                EnemyTemplate("spec_psycho_silver_ops", "Psycho Black Overlord", false, 1940, 180, 88, 116, MorphinGold, OpponentTier.BOSS),
            ),
            eliteReinforcement = EnemyTemplate("spec_psycho_sentinel", "Psycho Black Bastion", false, 1460, 152, 98, 92, Color(0xFF3B82F6), OpponentTier.MAJOR),
            nightfallEscort = EnemyTemplate("spec_psycho_conduit", "Psycho Pink Conduit", false, 1360, 168, 78, 112, ShadowViolet, OpponentTier.MAJOR),
            giantBoss = null,
            rewardShardTargetId = "in_space_black",
            rewardShardAmount = 4,
            customBackdropResId = R.drawable.img_tower_bg_advanced,
        ),
        SpecialOpsMissionDef(
            id = "specop_drakkon_titan_ops",
            codeName = "OP-16 • SHATTERED TITAN",
            title = "Grid Colossus Endgame",
            sector = "Shattered Grid Faultline",
            hazardTitle = "Overclocked Reactor Core",
            hazardDescription = "Pure Zord/Megazord Special Operation against an apex Grid Colossus with adaptive phase shifts.",
            primaryObjective = "Destroy Grid Colossus Mk-X before the Morphin Grid ruptures.",
            isZordOperation = true,
            baseRecommendedLevel = 18,
            baseRecommendedPower = 2680,
            accentColor = ShadowViolet,
            baseEnemies = emptyList(),
            eliteReinforcement = null,
            nightfallEscort = null,
            giantBoss = EnemyTemplate("spec_drakkon_titan", "Grid Colossus Mk-X", true, 4520, 286, 138, 102, ShadowViolet, OpponentTier.GIANT_BOSS),
            rewardShardTargetId = "zord_samurai_star",
            rewardShardAmount = 4,
            isZordShardReward = true,
            customBackdropResId = R.drawable.img_bg_cutscene_earth_prime_ruins,
        ),
        SpecialOpsMissionDef(
            id = "specop_shogun_fortress_siege",
            codeName = "OP-17 • SHOGUN SQUADRON",
            title = "Shogun Citadel Multi-Zord Clash",
            sector = "Aquitar Orbital Ring",
            hazardTitle = "Tidal Matrix Distortion",
            hazardDescription = "Multi-Zord Special Operation supporting up to 3 Zords against Master Vile's Globbor Titan.",
            primaryObjective = "Deploy your Zord squadron to shatter the Globbor Titan.",
            isZordOperation = true,
            allowMultiZordDeployment = true,
            baseRecommendedLevel = 21,
            baseRecommendedPower = 2900,
            accentColor = RangerCrimson,
            baseEnemies = emptyList(),
            eliteReinforcement = null,
            nightfallEscort = null,
            giantBoss = EnemyTemplate("spec_globbor_titan", "Globbor Energy Titan", true, 5080, 292, 142, 108, RangerCrimson, OpponentTier.GIANT_BOSS),
            rewardShardTargetId = "zord_shogun_megazord",
            rewardShardAmount = 5,
            isZordShardReward = true,
            customBackdropResId = R.drawable.img_expedition_bg_starlight_dunes,
        ),
        SpecialOpsMissionDef(
            id = "specop_dragon_battle_crucible",
            codeName = "OP-18 • DRAGON RECKONING",
            title = "Angel Grove Harbor Titan Assault",
            sector = "Angel Grove Bay — Sector 1",
            hazardTitle = "Emerald Dragon Resonance",
            hazardDescription = "Ranger strike team clash followed by a Giant Boss showdown in the harbor.",
            primaryObjective = "Defeat Goldar's harbor assault force and dismantle Cyclopsis Prime.",
            isZordOperation = false,
            allowMultiZordDeployment = true,
            baseRecommendedLevel = 24,
            baseRecommendedPower = 2040,
            accentColor = DragonEmerald,
            baseEnemies = listOf(
                EnemyTemplate("spec_harbor_putty", "Super Putty Goliath", false, 1220, 160, 74, 112, DragonEmerald, OpponentTier.MAJOR),
                EnemyTemplate("spec_harbor_goldar", "Warlord Goldar", false, 1980, 184, 90, 114, MorphinGold, OpponentTier.BOSS),
            ),
            eliteReinforcement = EnemyTemplate("spec_harbor_scorpina", "Scorpina Crimson Stinger", false, 1440, 170, 84, 116, RangerCrimson, OpponentTier.MAJOR),
            nightfallEscort = EnemyTemplate("spec_harbor_rito", "Rito Bone Commando", false, 1520, 176, 88, 108, ShadowViolet, OpponentTier.MAJOR),
            giantBoss = EnemyTemplate("spec_cyclopsis_prime", "War Machine Cyclopsis Prime", true, 4640, 278, 136, 104, MorphinGold, OpponentTier.GIANT_BOSS),
            rewardShardTargetId = "zord_dragonzord_battle_mode",
            rewardShardAmount = 5,
            isZordShardReward = true,
            customBackdropResId = R.drawable.img_expedition_bg_angel_grove_highway,
        ),
    )

    /**
     * Standard Arena — Three-Ranger Team Activity (`maxDeployedRangers = 3`, `allowZords = true`).
     * Supports Standard Ranger combat, Zord encounters, Multi-Zord battles, weekly modifiers,
     * and separate Standard Arena progression and rewards.
     */
    val standardArenaOperations: List<SpecialOpsMissionDef> = listOf(
        SpecialOpsMissionDef(
            id = "specop_std_arena_t1",
            codeName = "STD ARENA • TIER I",
            title = "Triad Vanguard Skirmish",
            sector = "Special Ops Combat Dome — Ring I",
            hazardTitle = "3-Ranger Triad Engagement",
            hazardDescription = "Standard Arena Tier I: Deploy up to 3 Rangers in synchronized formation with weekly Arena modifier active.",
            primaryObjective = "Defeat the Troobian & Quantron Triad Vanguard with a 3-Ranger team.",
            isZordOperation = false,
            baseRecommendedLevel = 14,
            baseRecommendedPower = 1320,
            accentColor = MorphinGold,
            baseEnemies = listOf(
                EnemyTemplate("arena_std_krybot", "Arena Krybot Captain", false, 1080, 144, 68, 106, CyberCyan, OpponentTier.MAJOR),
                EnemyTemplate("arena_std_quantron", "Arena Quantron Enforcer", false, 1120, 148, 70, 108, MorphinGold, OpponentTier.MAJOR),
                EnemyTemplate("arena_std_zurgane", "General Zurgane Vanguard", false, 1680, 166, 80, 110, DragonEmerald, OpponentTier.BOSS),
            ),
            eliteReinforcement = EnemyTemplate("arena_std_sentinel", "Arena Aegis Sentinel", false, 1320, 150, 88, 96, RangerBlue, OpponentTier.MAJOR),
            nightfallEscort = EnemyTemplate("arena_std_zeltrax", "Zeltrax Arena Champion", false, 1480, 174, 84, 118, ShadowViolet, OpponentTier.MAJOR),
            giantBoss = null,
            rewardShardTargetId = "ninja_red",
            rewardShardAmount = 5,
            arenaMode = SpecialOpsArenaMode.STANDARD_ARENA,
            arenaTier = 1,
            maxDeployedRangers = STANDARD_ARENA_MAX_RANGERS,
            allowZords = true,
            customBackdropResId = R.drawable.img_expedition_bg_turbo_speedway,
        ),
        SpecialOpsMissionDef(
            id = "specop_std_arena_t2",
            codeName = "STD ARENA • TIER II (ZORD CLASH)",
            title = "Triad Mecha Escalation",
            sector = "Special Ops Combat Dome — Titan Ring",
            hazardTitle = "3-Ranger Strike + Zord Arena Phase",
            hazardDescription = "Standard Arena Tier II: 3-Ranger team battle transitioning into a full Zord Arena encounter.",
            primaryObjective = "Clear the 3-Ranger combat wave, then defeat the Arena Mega-Cyclopsis with your Zord.",
            isZordOperation = false,
            baseRecommendedLevel = 18,
            baseRecommendedPower = 1680,
            accentColor = CyberCyan,
            baseEnemies = listOf(
                EnemyTemplate("arena_std_tengu", "Arena Tengu Striker", false, 1180, 156, 72, 114, ShadowViolet, OpponentTier.MAJOR),
                EnemyTemplate("arena_std_goldar", "Arena Warlord Goldar", false, 1820, 174, 86, 112, MorphinGold, OpponentTier.BOSS),
            ),
            eliteReinforcement = EnemyTemplate("arena_std_ecliptor", "Commander Ecliptor", false, 1440, 164, 84, 110, DragonEmerald, OpponentTier.MAJOR),
            nightfallEscort = EnemyTemplate("arena_std_koragg", "Koragg Arena Warden", false, 1560, 180, 90, 116, ShadowViolet, OpponentTier.MAJOR),
            giantBoss = EnemyTemplate("arena_std_cyclopsis", "Arena Mega-Cyclopsis", true, 4380, 274, 132, 102, MorphinGold, OpponentTier.GIANT_BOSS),
            rewardShardTargetId = "zord_thundersaurus",
            rewardShardAmount = 5,
            isZordShardReward = true,
            arenaMode = SpecialOpsArenaMode.STANDARD_ARENA,
            arenaTier = 2,
            maxDeployedRangers = STANDARD_ARENA_MAX_RANGERS,
            allowZords = true,
            customBackdropResId = R.drawable.img_tower_bg_standard,
        ),
        SpecialOpsMissionDef(
            id = "specop_std_arena_t3",
            codeName = "STD ARENA • TIER III (MULTI-ZORD)",
            title = "Grand Triad Multi-Zord Crucible",
            sector = "Special Ops Combat Dome — Apex Colosseum",
            hazardTitle = "Multi-Zord Fusion Arena",
            hazardDescription = "Standard Arena Tier III: Full Multi-Zord deployment (up to 3 Zords) against dual-core Arena Colossi.",
            primaryObjective = "Deploy your Multi-Zord squadron to conquer the Grand Arena Colossus.",
            isZordOperation = true,
            allowMultiZordDeployment = true,
            baseRecommendedLevel = 22,
            baseRecommendedPower = 2860,
            accentColor = DragonEmerald,
            baseEnemies = emptyList(),
            eliteReinforcement = null,
            nightfallEscort = null,
            giantBoss = EnemyTemplate("arena_std_colossus", "Grand Arena Omni-Colossus", true, 5120, 294, 144, 108, DragonEmerald, OpponentTier.GIANT_BOSS),
            rewardShardTargetId = "zord_delta_squad",
            rewardShardAmount = 6,
            isZordShardReward = true,
            arenaMode = SpecialOpsArenaMode.STANDARD_ARENA,
            arenaTier = 3,
            maxDeployedRangers = STANDARD_ARENA_MAX_RANGERS,
            allowZords = true,
            customBackdropResId = R.drawable.img_pixel_arena_cityscape,
        ),
    )

    /**
     * Apex Arena — Solo 1-Ranger Crucible (`maxDeployedRangers = 1`, `allowZords = false`).
     * Rules:
     * - One Ranger only (deploying uses your lead squad Ranger in solo spotlight combat).
     * - Strictly NO Zord participation.
     * - Solo combat progression, weekly modifiers, and separate progression & rewards from Standard Arena.
     */
    val apexArenaOperations: List<SpecialOpsMissionDef> = listOf(
        SpecialOpsMissionDef(
            id = "specop_apex_arena_t1",
            codeName = "APEX ARENA • SOLO BOUT I",
            title = "Lone Ranger Duel: Crimson Trial",
            sector = "Apex Solo Sanctum — Duel Ring I",
            hazardTitle = "1-Ranger Solo Rules • No Zords Permitted",
            hazardDescription = "Only your lead Ranger enters the ring. Zord summoning is locked. Master Mode Changes and EP timing to win.",
            primaryObjective = "Defeat Vexacus in a 1-on-1 Champion Duel without Zord support.",
            isZordOperation = false,
            baseRecommendedLevel = 15,
            baseRecommendedPower = 920,
            accentColor = RangerCrimson,
            baseEnemies = listOf(
                EnemyTemplate("apex_solo_vexacus", "Vexacus Solo Duelist", false, 1280, 148, 72, 112, RangerCrimson, OpponentTier.BOSS),
            ),
            eliteReinforcement = EnemyTemplate("apex_solo_kelzak", "Shadow Guard Escort", false, 680, 118, 54, 104, DragonEmerald, OpponentTier.MAJOR),
            nightfallEscort = EnemyTemplate("apex_solo_motodrone", "Motodrone Challenger", false, 760, 134, 62, 114, MorphinGold, OpponentTier.MAJOR),
            giantBoss = null,
            rewardShardTargetId = "in_space_red",
            rewardShardAmount = 5,
            arenaMode = SpecialOpsArenaMode.APEX_ARENA,
            arenaTier = 1,
            maxDeployedRangers = APEX_ARENA_MAX_RANGERS,
            allowZords = false,
        ),
        SpecialOpsMissionDef(
            id = "specop_apex_arena_t2",
            codeName = "APEX ARENA • SOLO BOUT II",
            title = "Lone Ranger Duel: Shadow Sovereign",
            sector = "Apex Solo Sanctum — Duel Ring II",
            hazardTitle = "1-Ranger Solo Rules • No Zords Permitted",
            hazardDescription = "Solo Ranger crucible against Koragg the Knight Wolf. Zero Zord intervention allowed.",
            primaryObjective = "Triumph over Koragg in single combat.",
            isZordOperation = false,
            baseRecommendedLevel = 20,
            baseRecommendedPower = 1180,
            accentColor = ShadowViolet,
            baseEnemies = listOf(
                EnemyTemplate("apex_solo_koragg", "Koragg the Knight Wolf", false, 1540, 164, 82, 116, ShadowViolet, OpponentTier.BOSS),
            ),
            eliteReinforcement = EnemyTemplate("apex_solo_necrolai", "Necrolai Duelist", false, 780, 132, 60, 118, RangerCrimson, OpponentTier.MAJOR),
            nightfallEscort = EnemyTemplate("apex_solo_morticon", "Morticon Champion", false, 880, 146, 72, 108, CyberCyan, OpponentTier.MAJOR),
            giantBoss = null,
            rewardShardTargetId = "mmpr_green",
            rewardShardAmount = 6,
            arenaMode = SpecialOpsArenaMode.APEX_ARENA,
            arenaTier = 2,
            maxDeployedRangers = APEX_ARENA_MAX_RANGERS,
            allowZords = false,
        ),
        SpecialOpsMissionDef(
            id = "specop_apex_arena_t3",
            codeName = "APEX ARENA • SOLO BOUT III",
            title = "Apex Champion Finale: Emperor's Reckoning",
            sector = "Apex Solo Sanctum — Sovereign Throne",
            hazardTitle = "1-Ranger Solo Rules • No Zords Permitted",
            hazardDescription = "Pinnacle solo Ranger trial against Emperor Gruumm & Psycho Red. Pure Ranger mastery with no Zords.",
            primaryObjective = "Defeat the Apex Sovereign Champions with a single Ranger.",
            isZordOperation = false,
            baseRecommendedLevel = 25,
            baseRecommendedPower = 1450,
            accentColor = MorphinGold,
            baseEnemies = listOf(
                EnemyTemplate("apex_solo_psycho_red", "Psycho Red Apex Champion", false, 1780, 178, 88, 122, RangerCrimson, OpponentTier.BOSS),
            ),
            eliteReinforcement = EnemyTemplate("apex_solo_gruumm", "Emperor Gruumm Duelist", false, 940, 152, 74, 114, MorphinGold, OpponentTier.MAJOR),
            nightfallEscort = EnemyTemplate("apex_solo_ecliptor", "Cyber-Ecliptor Apex", false, 980, 160, 78, 118, DragonEmerald, OpponentTier.MAJOR),
            giantBoss = null,
            rewardShardTargetId = "ninja_green",
            rewardShardAmount = 7,
            arenaMode = SpecialOpsArenaMode.APEX_ARENA,
            arenaTier = 3,
            maxDeployedRangers = APEX_ARENA_MAX_RANGERS,
            allowZords = false,
        ),
    )

    /** Returns the 6 active operations for the given ISO week key (rotates across 3 distinct sets of 6). */
    fun activeOperationsForWeek(weekKey: String = currentWeekKey()): List<SpecialOpsMissionDef> {
        val groupCount = (allRotatingOperations.size / WEEKLY_ACTIVE_MISSION_COUNT).coerceAtLeast(1)
        val groupIndex = weekRotationIndex(weekKey) % groupCount
        val start = groupIndex * WEEKLY_ACTIVE_MISSION_COUNT
        return allRotatingOperations.subList(start, (start + WEEKLY_ACTIVE_MISSION_COUNT).coerceAtMost(allRotatingOperations.size))
    }

    fun operationById(id: String): SpecialOpsMissionDef? =
        (allRotatingOperations + standardArenaOperations + apexArenaOperations).firstOrNull { it.id == id }

    /**
     * Builds the playable [MissionDef] for a weekly Special Op or Arena bout and chosen [SpecialOpsDifficulty].
     * Strictly uses additive static scaling & curated difficulty formations (zero player-level scaling).
     */
    fun buildPlayableMission(
        op: SpecialOpsMissionDef,
        difficulty: SpecialOpsDifficulty,
        weekKey: String = currentWeekKey(),
    ): MissionDef {
        val diffMods = difficulty.additiveEnemyModifiers()
        val arenaMod = when (op.arenaMode) {
            SpecialOpsArenaMode.STANDARD_ARENA -> activeStandardArenaModifier(weekKey)
            SpecialOpsArenaMode.APEX_ARENA -> activeApexArenaModifier(weekKey)
            SpecialOpsArenaMode.ROTATING_OPERATION -> null
        }
        val hpBonus = diffMods.hpPct + (arenaMod?.enemyHpBonusPct ?: 0f)
        val atkBonus = diffMods.attackPct + (arenaMod?.enemyAtkBonusPct ?: 0f)

        fun applyAdditivePreview(template: EnemyTemplate): EnemyTemplate {
            val scaledHp = (template.hp * (1f + hpBonus)).roundToInt().coerceAtLeast(template.hp)
            val scaledAtk = (template.atk * (1f + atkBonus)).roundToInt().coerceAtLeast(template.atk)
            val scaledDef = (template.def * (1f + diffMods.defensePct)).roundToInt().coerceAtLeast(template.def)
            val scaledSpd = (template.spd * (1f + diffMods.speedPct)).roundToInt().coerceAtLeast(template.spd)
            return template.copy(hp = scaledHp, atk = scaledAtk, def = scaledDef, spd = scaledSpd)
        }

        val enemies = if (op.isZordOperation) {
            emptyList()
        } else {
            buildList {
                op.baseEnemies.forEach { add(applyAdditivePreview(it)) }
                if (difficulty.ordinal >= SpecialOpsDifficulty.VETERAN.ordinal && op.eliteReinforcement != null) {
                    add(applyAdditivePreview(op.eliteReinforcement))
                }
                if (difficulty.ordinal >= SpecialOpsDifficulty.NIGHTFALL.ordinal && op.nightfallEscort != null) {
                    add(applyAdditivePreview(op.nightfallEscort))
                }
            }
        }
        // Apex Arena strictly forbids any Zord participation or Giant Boss phase
        val boss = if (!op.allowZords || op.arenaMode == SpecialOpsArenaMode.APEX_ARENA) {
            null
        } else {
            op.giantBoss?.let { applyAdditivePreview(it) }
        }
        val recPower = recommendedPowerFor(op, difficulty)
        val masterScaleBoost = if (difficulty == SpecialOpsDifficulty.MASTER) {
            val basePr = op.baseRecommendedPower.coerceAtLeast(1000).toFloat()
            (recPower.toFloat() / (basePr * 2.15f)).coerceIn(1.25f, 3.80f)
        } else {
            1.0f
        }
        val finalEnemies = if (difficulty == SpecialOpsDifficulty.MASTER) {
            enemies.map { e ->
                e.copy(
                    hp = (e.hp * masterScaleBoost).roundToInt(),
                    atk = (e.atk * (1f + (masterScaleBoost - 1f) * 0.65f)).roundToInt(),
                    def = (e.def * (1f + (masterScaleBoost - 1f) * 0.55f)).roundToInt(),
                    spd = (e.spd * 1.12f).roundToInt(),
                )
            }
        } else {
            enemies
        }
        val finalBoss = if (difficulty == SpecialOpsDifficulty.MASTER && boss != null) {
            boss.copy(
                hp = (boss.hp * masterScaleBoost).roundToInt(),
                atk = (boss.atk * (1f + (masterScaleBoost - 1f) * 0.65f)).roundToInt(),
                def = (boss.def * (1f + (masterScaleBoost - 1f) * 0.55f)).roundToInt(),
                spd = (boss.spd * 1.12f).roundToInt(),
            )
        } else {
            boss
        }
        val masterDebuffSubtitle = if (difficulty == SpecialOpsDifficulty.MASTER && op.arenaMode == SpecialOpsArenaMode.ROTATING_OPERATION) {
            val debuff = weeklyMasterDebuffFor(op.id, weekKey)
            "${op.codeName} • MASTER DEBUFF: ${debuff.title}"
        } else {
            "${op.codeName} • ${op.hazardTitle}"
        }

        return MissionDef(
            id = "specop_${weekKey}_${op.id}_${difficulty.key}",
            title = "${op.title} [${difficulty.label}]",
            subtitle = masterDebuffSubtitle,
            isEvent = false,
            isZordMission = op.isZordOperation && op.allowZords,
            recommendedPower = recPower,
            enemies = finalEnemies,
            giantBoss = finalBoss,
            rewardCoins = difficulty.bonusCoins,
            rewardCrystals = 0, // Special Ops grants Spec Ops Crystals instead of inflating Morphin Crystals
            rewardKeys = if (difficulty.ordinal >= SpecialOpsDifficulty.HEROIC.ordinal) 1 else 0,
            rewardPassXp = 45 + difficulty.ordinal * 18,
            rewardAlloys = difficulty.bonusAlloys,
            rewardShardTargetId = op.rewardShardTargetId,
            rewardShardAmount = op.rewardShardAmount + difficulty.ordinal,
            isZordShardReward = op.isZordShardReward,
            allowMultiZordDeployment = op.allowMultiZordDeployment && op.allowZords,
            customBackdropResId = op.customBackdropResId,
            environmentCue = op.environmentCue,
        )
    }

    fun recommendedLevelFor(op: SpecialOpsMissionDef, difficulty: SpecialOpsDifficulty): Int =
        (op.baseRecommendedLevel + difficulty.levelOffset).coerceIn(1, 100)

    fun recommendedPowerFor(op: SpecialOpsMissionDef, difficulty: SpecialOpsDifficulty): Int {
        if (difficulty == SpecialOpsDifficulty.MASTER) {
            // Master Difficulty starts at 15,000 PR and scales cleanly with mission progression.
            val progressionIndex = allRotatingOperations.indexOfFirst { it.id == op.id }
                .takeIf { it >= 0 }
                ?.rem(WEEKLY_ACTIVE_MISSION_COUNT)
                ?: op.arenaTier.coerceAtLeast(0)
            val powerOffset = ((op.baseRecommendedPower - 1180).coerceAtLeast(0) * 1.35f).roundToInt()
            return MASTER_DIFFICULTY_BASE_POWER_RATING + (progressionIndex * 750) + powerOffset
        }
        return (op.baseRecommendedPower * (1f + difficulty.enemyHpDeltaPct * 0.65f)).roundToInt()
    }

    fun difficultyClearKey(weekKey: String, opId: String, difficulty: SpecialOpsDifficulty): String =
        "${weekKey}_${opId}_${difficulty.key}"

    fun previewRewards(
        op: SpecialOpsMissionDef,
        difficulty: SpecialOpsDifficulty,
        profile: PlayerProfile,
        weekKey: String = currentWeekKey(),
    ): SpecialOpsRewardPreview {
        val clearKey = difficultyClearKey(weekKey, op.id, difficulty)
        val clearedThisWeek = (profile.specOpsDifficultyClears[clearKey] ?: 0L) > 0L
        val arenaBonus = when (op.arenaMode) {
            SpecialOpsArenaMode.STANDARD_ARENA -> if (!clearedThisWeek) activeStandardArenaModifier(weekKey).crystalBonus else 10L
            SpecialOpsArenaMode.APEX_ARENA -> if (!clearedThisWeek) activeApexArenaModifier(weekKey).crystalBonus else 15L
            SpecialOpsArenaMode.ROTATING_OPERATION -> 0L
        }
        val crystals = (if (!clearedThisWeek) difficulty.firstClearCrystals else difficulty.repeatClearCrystals) + arenaBonus
        return SpecialOpsRewardPreview(
            missionId = op.id,
            difficulty = difficulty,
            isFirstClear = !clearedThisWeek,
            specOpsCrystals = crystals,
            coins = difficulty.bonusCoins + op.arenaTier * 120,
            alloys = difficulty.bonusAlloys + (if (op.arenaMode != SpecialOpsArenaMode.ROTATING_OPERATION) 1 else 0),
            cores = difficulty.bonusCores + (if (op.arenaMode != SpecialOpsArenaMode.ROTATING_OPERATION) 1 else 0),
            shardTargetId = op.rewardShardTargetId,
            shardAmount = op.rewardShardAmount + difficulty.ordinal,
            isZordShard = op.isZordShardReward,
            recommendedLevel = recommendedLevelFor(op, difficulty),
            recommendedPower = recommendedPowerFor(op, difficulty),
        )
    }

    /** Six weekly Special Ops & Arena challenges granting bonus Spec Ops Crystals. */
    fun weeklyChallengesForWeek(weekKey: String = currentWeekKey()): List<SpecialOpsWeeklyChallengeDef> = listOf(
        SpecialOpsWeeklyChallengeDef(
            id = "spec_ch_${weekKey}_clears3",
            title = "Weekly Strike Rotation",
            description = "Complete 3 Special Ops deployments this week on any difficulty.",
            targetCount = 3L,
            rewardCrystals = 55L,
            bonusCoins = 300,
            metricKey = "ops_clears",
        ),
        SpecialOpsWeeklyChallengeDef(
            id = "spec_ch_${weekKey}_veteran2",
            title = "Veteran Tactical Discipline",
            description = "Clear 2 Special Ops on Veteran difficulty or higher.",
            targetCount = 2L,
            rewardCrystals = 75L,
            bonusCoins = 450,
            metricKey = "veteran_plus_clears",
        ),
        SpecialOpsWeeklyChallengeDef(
            id = "spec_ch_${weekKey}_zord1",
            title = "Titan Protocol Intercept",
            description = "Complete any Giant Zord or Multi-Zord Special Operation.",
            targetCount = 1L,
            rewardCrystals = 60L,
            bonusCoins = 350,
            metricKey = "zord_ops_clears",
        ),
        SpecialOpsWeeklyChallengeDef(
            id = "spec_ch_${weekKey}_nightfall1",
            title = "Nightfall Apex Clear",
            description = "Conquer any active Special Operation on Nightfall difficulty.",
            targetCount = 1L,
            rewardCrystals = 120L,
            bonusCoins = 750,
            metricKey = "nightfall_clears",
        ),
        SpecialOpsWeeklyChallengeDef(
            id = "spec_ch_${weekKey}_std_arena1",
            title = "Standard Arena Triad Triumph",
            description = "Win 1 bout in the 3-Ranger Standard Arena.",
            targetCount = 1L,
            rewardCrystals = 85L,
            bonusCoins = 500,
            metricKey = "standard_arena_clears",
        ),
        SpecialOpsWeeklyChallengeDef(
            id = "spec_ch_${weekKey}_apex_arena1",
            title = "Apex Arena Solo Champion",
            description = "Win 1 bout in the 1-Ranger Apex Arena (no Zord participation).",
            targetCount = 1L,
            rewardCrystals = 110L,
            bonusCoins = 650,
            metricKey = "apex_arena_clears",
        ),
    )

    /**
     * Dedicated Special Ops Shop powered exclusively by Spec Ops Crystals:
     * - Retains Green Samurai Ranger (`ninja_green`) and Samurai Star Zord (`zord_samurai_star`).
     * - Adds the remaining unassigned Megazords (`zord_dragonzord_battle_mode`, `zord_thundersaurus`,
     *   `zord_delta_squad`, `zord_shogun_megazord`) plus additional eligible Ranger/Zord shard packs.
     * - Blue Centurion's Zord (`zord_robo_racer`) remains strictly in Expeditions.
     */
    val shopListings: List<SpecialOpsShopListing> = listOf(
        SpecialOpsShopListing(
            id = "spec_shop_unlock_ninja_green",
            title = "Green Samurai Ranger",
            subtitle = "DIRECT RANGER UNLOCK • NINJA STORM",
            description = "Directly recruit Cam Watanabe (Green Samurai Ranger) into your roster. If already owned, converts into 25 Green Samurai Shards.",
            kind = SpecialOpsShopItemKind.RANGER_UNLOCK,
            crystalCost = 260L,
            targetId = "ninja_green",
            amount = 1,
            weeklyLimit = 1,
            isOneTimeLifetimeUnlock = true,
            duplicateRefundShards = 25,
            accentColor = DragonEmerald,
        ),
        SpecialOpsShopListing(
            id = "spec_shop_shards_ninja_green",
            title = "Green Samurai Shards x10",
            subtitle = "RANGER PROMOTION SHARDS • 3/WEEK",
            description = "10 Ninja Storm Green Samurai Ranger shards for Star-Ups and Prestige ascension.",
            kind = SpecialOpsShopItemKind.RANGER_SHARDS,
            crystalCost = 95L,
            targetId = "ninja_green",
            amount = 10,
            weeklyLimit = 3,
            accentColor = DragonEmerald,
        ),
        SpecialOpsShopListing(
            id = "spec_shop_unlock_time_force_pink",
            title = "Time Force Pink Ranger",
            subtitle = "DIRECT RANGER UNLOCK • TIME FORCE",
            description = "Directly recruit Jen Scotts (Time Force Pink Ranger) into your roster with her Chrono Sabers, innate V5 Vector Weapon, and Vector Cycle Mode Change. If already owned, converts into 25 Time Force Pink Shards.",
            kind = SpecialOpsShopItemKind.RANGER_UNLOCK,
            crystalCost = 260L,
            targetId = "time_force_pink",
            amount = 1,
            weeklyLimit = 1,
            isOneTimeLifetimeUnlock = true,
            duplicateRefundShards = 25,
            accentColor = Color(0xFFEC4899),
        ),
        SpecialOpsShopListing(
            id = "spec_shop_shards_time_force_pink",
            title = "Time Force Pink Shards x10",
            subtitle = "RANGER PROMOTION SHARDS • 3/WEEK",
            description = "10 Time Force Pink Ranger (Jen Scotts) shards for Star-Ups and Prestige ascension.",
            kind = SpecialOpsShopItemKind.RANGER_SHARDS,
            crystalCost = 95L,
            targetId = "time_force_pink",
            amount = 10,
            weeklyLimit = 3,
            accentColor = Color(0xFFEC4899),
        ),
        SpecialOpsShopListing(
            id = "spec_shop_unlock_samurai_star",
            title = "Samurai Star Zord",
            subtitle = "TRANSFORMABLE ZORD UNLOCK • NINJA STORM",
            description = "Unlock Green Samurai's transforming single-pilot Zord (Chopper Mode <-> Battle Mode). Converts into 20 shards if already owned.",
            kind = SpecialOpsShopItemKind.ZORD_UNLOCK,
            crystalCost = 280L,
            targetId = "zord_samurai_star",
            amount = 1,
            weeklyLimit = 1,
            isOneTimeLifetimeUnlock = true,
            duplicateRefundShards = 20,
            accentColor = CyberCyan,
        ),
        SpecialOpsShopListing(
            id = "spec_shop_shards_samurai_star",
            title = "Samurai Star Zord Shards x10",
            subtitle = "TRANSFORMABLE ZORD SHARDS • 3/WEEK",
            description = "10 Samurai Star Zord shards sharing progression across Chopper and Battle Modes.",
            kind = SpecialOpsShopItemKind.ZORD_SHARDS,
            crystalCost = 100L,
            targetId = "zord_samurai_star",
            amount = 10,
            weeklyLimit = 3,
            accentColor = CyberCyan,
        ),
        // Remaining Unassigned Megazords added to Special Ops Shop
        SpecialOpsShopListing(
            id = "spec_shop_unlock_dragonzord_bm",
            title = "Dragonzord Battle Mode",
            subtitle = "MEGAZORD UNLOCK • MIGHTY MORPHIN",
            description = "Commission Dragonzord Battle Mode (Dragonzord combined with Mastodon, Triceratops & Sabertooth Tiger) into your Zord Hangar. Converts into 25 shards if owned.",
            kind = SpecialOpsShopItemKind.ZORD_UNLOCK,
            crystalCost = 320L,
            targetId = "zord_dragonzord_battle_mode",
            amount = 1,
            weeklyLimit = 1,
            isOneTimeLifetimeUnlock = true,
            duplicateRefundShards = 25,
            accentColor = DragonEmerald,
        ),
        SpecialOpsShopListing(
            id = "spec_shop_shards_dragonzord_bm",
            title = "Dragonzord Battle Mode Shards x10",
            subtitle = "MEGAZORD SHARDS • 3/WEEK",
            description = "10 Dragonzord Battle Mode shards for Star-Ups and Rank 100 mastery.",
            kind = SpecialOpsShopItemKind.ZORD_SHARDS,
            crystalCost = 110L,
            targetId = "zord_dragonzord_battle_mode",
            amount = 10,
            weeklyLimit = 3,
            accentColor = DragonEmerald,
        ),
        SpecialOpsShopListing(
            id = "spec_shop_unlock_thundersaurus",
            title = "Thundersaurus Megazord",
            subtitle = "MEGAZORD UNLOCK • DINO THUNDER",
            description = "Commission the Dino Thunder Thundersaurus Megazord into your Zord Hangar. Converts into 25 shards if owned.",
            kind = SpecialOpsShopItemKind.ZORD_UNLOCK,
            crystalCost = 320L,
            targetId = "zord_thundersaurus",
            amount = 1,
            weeklyLimit = 1,
            isOneTimeLifetimeUnlock = true,
            duplicateRefundShards = 25,
            accentColor = MorphinGold,
        ),
        SpecialOpsShopListing(
            id = "spec_shop_shards_thundersaurus",
            title = "Thundersaurus Megazord Shards x10",
            subtitle = "MEGAZORD SHARDS • 3/WEEK",
            description = "10 Thundersaurus Megazord shards for Star-Ups and Rank 100 mastery.",
            kind = SpecialOpsShopItemKind.ZORD_SHARDS,
            crystalCost = 110L,
            targetId = "zord_thundersaurus",
            amount = 10,
            weeklyLimit = 3,
            accentColor = MorphinGold,
        ),
        SpecialOpsShopListing(
            id = "spec_shop_unlock_delta_squad",
            title = "Delta Squad Megazord",
            subtitle = "MEGAZORD UNLOCK • S.P.D.",
            description = "Commission the S.P.D. Delta Squad Megazord into your Zord Hangar. Converts into 25 shards if owned.",
            kind = SpecialOpsShopItemKind.ZORD_UNLOCK,
            crystalCost = 320L,
            targetId = "zord_delta_squad",
            amount = 1,
            weeklyLimit = 1,
            isOneTimeLifetimeUnlock = true,
            duplicateRefundShards = 25,
            accentColor = CyberCyan,
        ),
        SpecialOpsShopListing(
            id = "spec_shop_shards_delta_squad",
            title = "Delta Squad Megazord Shards x10",
            subtitle = "MEGAZORD SHARDS • 3/WEEK",
            description = "10 Delta Squad Megazord shards for Star-Ups and Rank 100 mastery.",
            kind = SpecialOpsShopItemKind.ZORD_SHARDS,
            crystalCost = 110L,
            targetId = "zord_delta_squad",
            amount = 10,
            weeklyLimit = 3,
            accentColor = CyberCyan,
        ),
        SpecialOpsShopListing(
            id = "spec_shop_unlock_shogun_megazord",
            title = "Shogun Megazord",
            subtitle = "MEGAZORD UNLOCK • ALIEN RANGERS",
            description = "Commission the five-Zord Shogun Megazord into your Zord Hangar (required for Shogun Mega Falconzord combination). Converts into 25 shards if owned.",
            kind = SpecialOpsShopItemKind.ZORD_UNLOCK,
            crystalCost = 340L,
            targetId = "zord_shogun_megazord",
            amount = 1,
            weeklyLimit = 1,
            isOneTimeLifetimeUnlock = true,
            duplicateRefundShards = 25,
            accentColor = RangerCrimson,
        ),
        SpecialOpsShopListing(
            id = "spec_shop_shards_shogun_megazord",
            title = "Shogun Megazord Shards x10",
            subtitle = "MEGAZORD SHARDS • 3/WEEK",
            description = "10 Shogun Megazord shards for Star-Ups and Rank 100 Shogun Mega Falconzord assembly.",
            kind = SpecialOpsShopItemKind.ZORD_SHARDS,
            crystalCost = 115L,
            targetId = "zord_shogun_megazord",
            amount = 10,
            weeklyLimit = 3,
            accentColor = RangerCrimson,
        ),
        // Additional eligible Zord & Ranger shard requisitions
        SpecialOpsShopListing(
            id = "spec_shop_shards_crimson_beetle",
            title = "Crimson Beetle Zord Shards x10",
            subtitle = "THUNDER ZORD SHARDS • 3/WEEK",
            description = "10 Crimson Beetle Zord shards for Thunder Megazord assembly and Star-Ups.",
            kind = SpecialOpsShopItemKind.ZORD_SHARDS,
            crystalCost = 100L,
            targetId = "zord_crimson_beetle",
            amount = 10,
            weeklyLimit = 3,
            accentColor = RangerCrimson,
        ),
        SpecialOpsShopListing(
            id = "spec_shop_shards_navy_beetle",
            title = "Navy Beetle Zord Shards x10",
            subtitle = "THUNDER ZORD SHARDS • 3/WEEK",
            description = "10 Navy Beetle Zord shards for Thunder Megazord assembly and Star-Ups.",
            kind = SpecialOpsShopItemKind.ZORD_SHARDS,
            crystalCost = 100L,
            targetId = "zord_navy_beetle",
            amount = 10,
            weeklyLimit = 3,
            accentColor = RangerBlue,
        ),
        SpecialOpsShopListing(
            id = "spec_shop_shards_dino_megazord",
            title = "Dino Megazord Shards x10",
            subtitle = "STARTER MEGAZORD PROMOTION • 3/WEEK",
            description = "10 Dino Megazord shards to promote your starter Megazord toward 5★ and Rank 100 Mega Dragonzord assembly.",
            kind = SpecialOpsShopItemKind.ZORD_SHARDS,
            crystalCost = 90L,
            targetId = "zord_dino_megazord",
            amount = 10,
            weeklyLimit = 3,
            accentColor = MorphinGold,
        ),
        SpecialOpsShopListing(
            id = "spec_shop_shards_ninja_crimson",
            title = "Crimson Thunder Ranger Shards x10",
            subtitle = "RANGER RECRUITMENT SHARDS • 3/WEEK",
            description = "10 Hunter Bradley (Crimson Thunder Ranger) shards.",
            kind = SpecialOpsShopItemKind.RANGER_SHARDS,
            crystalCost = 95L,
            targetId = "ninja_crimson",
            amount = 10,
            weeklyLimit = 3,
            accentColor = RangerCrimson,
        ),
        SpecialOpsShopListing(
            id = "spec_shop_shards_ninja_navy",
            title = "Navy Thunder Ranger Shards x10",
            subtitle = "RANGER RECRUITMENT SHARDS • 3/WEEK",
            description = "10 Blake Bradley (Navy Thunder Ranger) shards.",
            kind = SpecialOpsShopItemKind.RANGER_SHARDS,
            crystalCost = 95L,
            targetId = "ninja_navy",
            amount = 10,
            weeklyLimit = 3,
            accentColor = RangerBlue,
        ),
        SpecialOpsShopListing(
            id = "spec_shop_upgrade_cores",
            title = "Tactical Upgrade Cores x12",
            subtitle = "WEEKLY SUPPLY • 4/WEEK",
            description = "12 Ranger Upgrade Cores for advancing core combat levels and mastery tiers.",
            kind = SpecialOpsShopItemKind.SUPPLY_PACK,
            crystalCost = 65L,
            targetId = "upgrade_cores",
            amount = 12,
            weeklyLimit = 4,
            accentColor = ShadowViolet,
        ),
        SpecialOpsShopListing(
            id = "spec_shop_zord_alloys",
            title = "Spec Ops Zord Alloys x10",
            subtitle = "WEEKLY SUPPLY • 4/WEEK",
            description = "10 Zord Alloys for upgrading Reactor, Chassis, and Anatomy components.",
            kind = SpecialOpsShopItemKind.SUPPLY_PACK,
            crystalCost = 70L,
            targetId = "zord_alloys",
            amount = 10,
            weeklyLimit = 4,
            accentColor = MorphinGold,
        ),
    )

    fun shopListingById(listingId: String): SpecialOpsShopListing? =
        shopListings.firstOrNull { it.id == listingId }

    fun shopPurchaseCountKey(listing: SpecialOpsShopListing, weekKey: String): String =
        if (listing.isOneTimeLifetimeUnlock) "life_${listing.id}" else "${weekKey}_${listing.id}"
}
