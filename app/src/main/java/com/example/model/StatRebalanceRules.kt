package com.example.model

import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Single authoritative source of truth for the Global Combat Stat Rebalance.
 *
 * Rules strictly enforced (applied EXACTLY ONCE per calculation path):
 * 1. Ranger base stats: Existing 50% reduction in [RangerNineStatCatalog] is PRESERVED.
 *    NEVER apply it a second time.
 * 2. Zord & Megazord base stats: Reduced by 40% (multiplier = 0.60f), applied once.
 * 3. Additive statistical bonuses (Rangers, Zords, Megazords): Every individual
 *    additive bonus reduced by 25% using `FLOOR(original * 0.75)` rounded down
 *    individually BEFORE combining bonuses.
 * 4. Enemy stats: Increased by 15% (multiplier = 1.15f) independently, applied once.
 */
object StatRebalanceRules {

    /** Preserved reference constant — ALREADY applied inside [RangerNineStatCatalog]. */
    const val RANGER_BASE_STATS_MULTIPLIER: Float = 0.50f

    /** -40% reduction on all Zord and Megazord base stats (applied once). */
    const val ZORD_BASE_STATS_MULTIPLIER: Float = 0.60f

    /** -25% reduction on every individual additive bonus (FLOOR(original * 0.75)). */
    const val ADDITIVE_BONUS_MULTIPLIER: Double = 0.75

    /** +15% independent increase on all enemy stats (applied once). */
    const val ENEMY_STAT_MULTIPLIER: Float = 1.15f

    /**
     * Reduces a single integer additive bonus by 25% via `FLOOR(original * 0.75)`.
     * Negative values (penalties/debuffs) are returned unchanged.
     */
    fun floorAdditiveInt(original: Int): Int {
        if (original <= 0) return original
        return floor(original.toDouble() * ADDITIVE_BONUS_MULTIPLIER).toInt()
    }

    /**
     * Reduces a single Long additive bonus by 25% via `FLOOR(original * 0.75)`.
     */
    fun floorAdditiveLong(original: Long): Long {
        if (original <= 0L) return original
        return floor(original.toDouble() * ADDITIVE_BONUS_MULTIPLIER).toLong()
    }

    /**
     * Reduces a single percentage additive bonus (represented as a decimal fraction,
     * e.g., `0.10f` for +10%) by 25% by flooring the whole percentage points:
     * `FLOOR((originalPct * 100) * 0.75) / 100`.
     * Example: `+10%` -> `FLOOR(7.5) = +7%` (`0.07f`); `+5%` -> `FLOOR(3.75) = +3%` (`0.03f`).
     * Negative values (debuffs) are returned unchanged.
     */
    fun floorAdditivePct(originalPct: Float): Float {
        if (originalPct <= 0f) return originalPct
        val rawPercentPoints = originalPct.toDouble() * 100.0
        val flooredPoints = floor(rawPercentPoints * ADDITIVE_BONUS_MULTIPLIER)
        return (flooredPoints / 100.0).toFloat()
    }

    /**
     * Reduces a single flat stat bonus block component-wise via `FLOOR(original * 0.75)`
     * before combining it with other additive sources.
     */
    fun floorAdditiveCombatStats(delta: CombatStats): CombatStats = CombatStats(
        hp = floorAdditiveInt(delta.hp),
        speed = floorAdditiveInt(delta.speed),
        accuracy = floorAdditiveInt(delta.accuracy),
        attack = floorAdditiveInt(delta.attack),
        defense = floorAdditiveInt(delta.defense),
        rangedAttack = floorAdditiveInt(delta.rangedAttack),
        rangedDefense = floorAdditiveInt(delta.rangedDefense),
        specialAttack = floorAdditiveInt(delta.specialAttack),
        specialDefense = floorAdditiveInt(delta.specialDefense),
    )

    /**
     * Reduces a single [AdditiveStatModifiers] block individually (each flat & pct bonus
     * floored separately before combining).
     */
    fun floorAdditiveModifiers(mod: AdditiveStatModifiers): AdditiveStatModifiers = AdditiveStatModifiers(
        hpPct = floorAdditivePct(mod.hpPct),
        speedPct = floorAdditivePct(mod.speedPct),
        accuracyPct = floorAdditivePct(mod.accuracyPct),
        attackPct = floorAdditivePct(mod.attackPct),
        defensePct = floorAdditivePct(mod.defensePct),
        rangedAttackPct = floorAdditivePct(mod.rangedAttackPct),
        rangedDefensePct = floorAdditivePct(mod.rangedDefensePct),
        specialAttackPct = floorAdditivePct(mod.specialAttackPct),
        specialDefensePct = floorAdditivePct(mod.specialDefensePct),
        hpFlat = floorAdditiveInt(mod.hpFlat),
        speedFlat = floorAdditiveInt(mod.speedFlat),
        accuracyFlat = floorAdditiveInt(mod.accuracyFlat),
        attackFlat = floorAdditiveInt(mod.attackFlat),
        defenseFlat = floorAdditiveInt(mod.defenseFlat),
        rangedAttackFlat = floorAdditiveInt(mod.rangedAttackFlat),
        rangedDefenseFlat = floorAdditiveInt(mod.rangedDefenseFlat),
        specialAttackFlat = floorAdditiveInt(mod.specialAttackFlat),
        specialDefenseFlat = floorAdditiveInt(mod.specialDefenseFlat),
    )

    /**
     * Applies the 40% reduction to a raw Zord or Megazord base stat (applied ONCE).
     */
    fun scaleZordBaseStat(rawBase: Int): Int =
        (rawBase * ZORD_BASE_STATS_MULTIPLIER).roundToInt().coerceAtLeast(1)

    fun scaleZordBaseStats(raw: CombatStats): CombatStats = CombatStats(
        hp = scaleZordBaseStat(raw.hp),
        speed = scaleZordBaseStat(raw.speed),
        accuracy = scaleZordBaseStat(raw.accuracy),
        attack = scaleZordBaseStat(raw.attack),
        defense = scaleZordBaseStat(raw.defense),
        rangedAttack = scaleZordBaseStat(raw.rangedAttack),
        rangedDefense = scaleZordBaseStat(raw.rangedDefense),
        specialAttack = scaleZordBaseStat(raw.specialAttack),
        specialDefense = scaleZordBaseStat(raw.specialDefense),
    )

    /**
     * Applies the independent +15% increase to a raw enemy stat (applied ONCE).
     */
    fun scaleEnemyStat(rawStat: Int): Int =
        (rawStat * ENEMY_STAT_MULTIPLIER).roundToInt().coerceAtLeast(1)

    fun scaleEnemyStats(raw: CombatStats): CombatStats = CombatStats(
        hp = scaleEnemyStat(raw.hp),
        speed = scaleEnemyStat(raw.speed),
        accuracy = scaleEnemyStat(raw.accuracy),
        attack = scaleEnemyStat(raw.attack),
        defense = scaleEnemyStat(raw.defense),
        rangedAttack = scaleEnemyStat(raw.rangedAttack),
        rangedDefense = scaleEnemyStat(raw.rangedDefense),
        specialAttack = scaleEnemyStat(raw.specialAttack),
        specialDefense = scaleEnemyStat(raw.specialDefense),
    )
}
