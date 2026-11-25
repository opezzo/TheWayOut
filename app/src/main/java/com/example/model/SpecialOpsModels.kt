package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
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
)

data class SpecialOpsWeeklyChallengeDef(
    val id: String,
    val title: String,
    val description: String,
    val targetCount: Long,
    val rewardCrystals: Long,
    val bonusCoins: Int = 250,
    val metricKey: String, // "ops_clears", "veteran_plus_clears", "nightfall_clears", "zord_ops_clears", "unique_ops_clears"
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
 * Weekly rotating Nightfall-inspired Special Ops mode, Spec Ops Crystal economy,
 * and dedicated Special Ops Shop.
 *
 * Key guarantees:
 * - Rotates 4 active operations per ISO week out of a curated 12-operation rotating pool
 *   (NOT permanent static missions with featured tags).
 * - Preserves all previously earned Spec Ops Crystals, character/Zord unlocks, and lifetime milestones on weekly reset.
 * - Ninja Storm Green Samurai Ranger (`ninja_green`), Green Samurai Megazord (`zord_green_samurai_megazord`),
 *   and Samurai Star Zord (`zord_samurai_star`) are integrated into Special Ops rewards & Shop.
 * - Blue Senturion's Zord (`zord_robo_racer`) is strictly excluded from Special Ops Shop (remains in Expeditions).
 */
object SpecialOpsCatalog {

    const val WEEKLY_ACTIVE_MISSION_COUNT: Int = 4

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

    /**
     * Full 12-operation rotating pool (3 distinct weekly rotation sets x 4 operations each).
     * Every week includes: 1 tactical strike, 1 elite squad incursion, 1 Boss Nightfall operation,
     * and 1 Giant Zord/Megazord Special Operation.
     */
    val allRotatingOperations: List<SpecialOpsMissionDef> = listOf(
        // === ROTATION GROUP A ===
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
            rewardShardTargetId = "ninja_green",
            rewardShardAmount = 4,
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
            rewardShardTargetId = "spd_shadow",
            rewardShardAmount = 4,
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
            rewardShardTargetId = "zord_green_samurai_megazord",
            rewardShardAmount = 4,
            isZordShardReward = true,
        ),

        // === ROTATION GROUP B ===
        SpecialOpsMissionDef(
            id = "specop_dark_fortress_raid",
            codeName = "OP-05 • ECLIPSE BREACH",
            title = "Dark Fortress Reactor Raid",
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
        ),
        SpecialOpsMissionDef(
            id = "specop_mesogog_lab",
            codeName = "OP-06 • BIO-MUTAGEN",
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
            rewardShardTargetId = "dino_white",
            rewardShardAmount = 4,
        ),
        SpecialOpsMissionDef(
            id = "specop_briarwood_rift",
            codeName = "OP-07 • UNDERWORLD RIFT",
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
            rewardShardTargetId = "mystic_gold",
            rewardShardAmount = 4,
        ),
        SpecialOpsMissionDef(
            id = "specop_samurai_sky_defense",
            codeName = "OP-08 • SKY INTERCEPT",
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
        ),

        // === ROTATION GROUP C ===
        SpecialOpsMissionDef(
            id = "specop_moon_palace_strike",
            codeName = "OP-09 • LUNAR THRONE",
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
        ),
        SpecialOpsMissionDef(
            id = "specop_aquitar_abyss",
            codeName = "OP-10 • DEEP CURRENT",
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
        ),
        SpecialOpsMissionDef(
            id = "specop_psycho_gauntlet",
            codeName = "OP-11 • PSYCHO PROTOCOL",
            title = "Psycho Replicant Gauntlet",
            sector = "Dark Dimension Nexus",
            hazardTitle = "Adaptive Counter-Matrix",
            hazardDescription = "Psycho Silver Replicant adapts rapidly across Melee, Ranged, and Special patterns.",
            primaryObjective = "Survive the gauntlet and purge Psycho Silver Replicant.",
            isZordOperation = false,
            baseRecommendedLevel = 22,
            baseRecommendedPower = 1820,
            accentColor = MorphinGold,
            baseEnemies = listOf(
                EnemyTemplate("spec_psycho_marksman", "Psycho Crimson Striker", false, 1120, 158, 70, 114, RangerCrimson, OpponentTier.MAJOR),
                EnemyTemplate("spec_psycho_silver_ops", "Psycho Silver Replicant", false, 1940, 180, 88, 116, MorphinGold, OpponentTier.BOSS),
            ),
            eliteReinforcement = EnemyTemplate("spec_psycho_sentinel", "Psycho Black Bastion", false, 1460, 152, 98, 92, Color(0xFF3B82F6), OpponentTier.MAJOR),
            nightfallEscort = EnemyTemplate("spec_psycho_conduit", "Psycho Pink Conduit", false, 1360, 168, 78, 112, ShadowViolet, OpponentTier.MAJOR),
            giantBoss = null,
            rewardShardTargetId = "in_space_silver",
            rewardShardAmount = 4,
        ),
        SpecialOpsMissionDef(
            id = "specop_drakkon_titan_ops",
            codeName = "OP-12 • SHATTERED TITAN",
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
            rewardShardTargetId = "zord_green_samurai_megazord",
            rewardShardAmount = 4,
            isZordShardReward = true,
        ),
    )

    /** Returns the 4 active operations for the given ISO week key (rotates across 3 distinct sets). */
    fun activeOperationsForWeek(weekKey: String = currentWeekKey()): List<SpecialOpsMissionDef> {
        val groupCount = (allRotatingOperations.size / WEEKLY_ACTIVE_MISSION_COUNT).coerceAtLeast(1)
        val groupIndex = weekRotationIndex(weekKey) % groupCount
        val start = groupIndex * WEEKLY_ACTIVE_MISSION_COUNT
        return allRotatingOperations.subList(start, (start + WEEKLY_ACTIVE_MISSION_COUNT).coerceAtMost(allRotatingOperations.size))
    }

    fun operationById(id: String): SpecialOpsMissionDef? =
        allRotatingOperations.firstOrNull { it.id == id }

    /**
     * Builds the playable [MissionDef] for a weekly Special Op and chosen [SpecialOpsDifficulty].
     * Strictly uses additive static scaling & curated difficulty formations (zero player-level scaling).
     */
    fun buildPlayableMission(
        op: SpecialOpsMissionDef,
        difficulty: SpecialOpsDifficulty,
        weekKey: String = currentWeekKey(),
    ): MissionDef {
        val diffMods = difficulty.additiveEnemyModifiers()
        fun applyAdditivePreview(template: EnemyTemplate): EnemyTemplate {
            val scaledHp = (template.hp * (1f + diffMods.hpPct)).roundToInt().coerceAtLeast(template.hp)
            val scaledAtk = (template.atk * (1f + diffMods.attackPct)).roundToInt().coerceAtLeast(template.atk)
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
                if (difficulty == SpecialOpsDifficulty.NIGHTFALL && op.nightfallEscort != null) {
                    add(applyAdditivePreview(op.nightfallEscort))
                }
            }
        }
        val boss = op.giantBoss?.let { applyAdditivePreview(it) }
        val recPower = recommendedPowerFor(op, difficulty)

        return MissionDef(
            id = "specop_${weekKey}_${op.id}_${difficulty.key}",
            title = "${op.title} [${difficulty.label}]",
            subtitle = "${op.codeName} • ${op.hazardTitle}",
            isEvent = false,
            isZordMission = op.isZordOperation,
            recommendedPower = recPower,
            enemies = enemies,
            giantBoss = boss,
            rewardCoins = difficulty.bonusCoins,
            rewardCrystals = 0, // Special Ops grants Spec Ops Crystals instead of inflating Morphin Crystals
            rewardKeys = if (difficulty.ordinal >= SpecialOpsDifficulty.HEROIC.ordinal) 1 else 0,
            rewardPassXp = 110 + difficulty.ordinal * 45,
            rewardAlloys = difficulty.bonusAlloys,
            rewardShardTargetId = op.rewardShardTargetId,
            rewardShardAmount = op.rewardShardAmount + difficulty.ordinal,
            isZordShardReward = op.isZordShardReward,
        )
    }

    fun recommendedLevelFor(op: SpecialOpsMissionDef, difficulty: SpecialOpsDifficulty): Int =
        (op.baseRecommendedLevel + difficulty.levelOffset).coerceIn(1, 100)

    fun recommendedPowerFor(op: SpecialOpsMissionDef, difficulty: SpecialOpsDifficulty): Int =
        (op.baseRecommendedPower * (1f + difficulty.enemyHpDeltaPct * 0.65f)).roundToInt()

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
        val crystals = if (!clearedThisWeek) difficulty.firstClearCrystals else difficulty.repeatClearCrystals
        return SpecialOpsRewardPreview(
            missionId = op.id,
            difficulty = difficulty,
            isFirstClear = !clearedThisWeek,
            specOpsCrystals = crystals,
            coins = difficulty.bonusCoins,
            alloys = difficulty.bonusAlloys,
            cores = difficulty.bonusCores,
            shardTargetId = op.rewardShardTargetId,
            shardAmount = op.rewardShardAmount + difficulty.ordinal,
            isZordShard = op.isZordShardReward,
            recommendedLevel = recommendedLevelFor(op, difficulty),
            recommendedPower = recommendedPowerFor(op, difficulty),
        )
    }

    /** Four weekly Special Ops challenges granting bonus Spec Ops Crystals. */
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
            description = "Complete this week's Giant Zord Special Operation.",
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
    )

    /**
     * Dedicated Special Ops Shop powered exclusively by Spec Ops Crystals.
     * - Ninja Storm Green Samurai Ranger (`ninja_green`) is directly purchasable as a character unlock + repeatable shards.
     * - Green Samurai Megazord (`zord_green_samurai_megazord`) & Samurai Star Zord (`zord_samurai_star`) are integrated here.
     * - Blue Senturion's Zord (`zord_robo_racer`) is NOT listed here (kept strictly in Expeditions).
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
            id = "spec_shop_unlock_green_samurai_megazord",
            title = "Green Samurai Megazord",
            subtitle = "MEGAZORD UNLOCK • NINJA STORM",
            description = "Commission the Green Samurai Megazord into your Zord Hangar. If already assembled, converts into 25 Green Samurai Megazord Shards.",
            kind = SpecialOpsShopItemKind.ZORD_UNLOCK,
            crystalCost = 340L,
            targetId = "zord_green_samurai_megazord",
            amount = 1,
            weeklyLimit = 1,
            isOneTimeLifetimeUnlock = true,
            duplicateRefundShards = 25,
            accentColor = MorphinGold,
        ),
        SpecialOpsShopListing(
            id = "spec_shop_shards_green_samurai_megazord",
            title = "Green Samurai Megazord Shards x10",
            subtitle = "MEGAZORD SHARDS • 3/WEEK",
            description = "10 Green Samurai Megazord shards for assembly, Star-Ups, and Prestige.",
            kind = SpecialOpsShopItemKind.ZORD_SHARDS,
            crystalCost = 115L,
            targetId = "zord_green_samurai_megazord",
            amount = 10,
            weeklyLimit = 3,
            accentColor = MorphinGold,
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
