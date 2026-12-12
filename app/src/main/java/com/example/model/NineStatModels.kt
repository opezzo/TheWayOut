package com.example.model

import kotlin.math.roundToInt

/**
 * Nine-stat combat architecture applied consistently across all Rangers,
 * individual Zords, Megazords, standard enemies, elites, and bosses.
 */
enum class CombatStatType(
    val displayName: String,
    val shortLabel: String,
    val description: String,
) {
    HP("HP", "HP", "Total health pool before defeat."),
    SPEED("Speed", "SPD", "Turn-order initiative and evasion tempo."),
    ACCURACY("Accuracy", "ACC", "Influences attack hit probability (never scales damage directly)."),
    ATTACK("Attack", "ATK", "Melee physical damage output (contested by Defense)."),
    DEFENSE("Defense", "DEF", "Mitigation against Melee physical damage."),
    RANGED_ATTACK("Ranged Attack", "R.ATK", "Ranged blaster/bow/projectile damage output (contested by Ranged Defense)."),
    RANGED_DEFENSE("Ranged Defense", "R.DEF", "Mitigation against Ranged attacks."),
    SPECIAL_ATTACK("Special Attack", "S.ATK", "Special and Morphin Grid energy damage output (contested by Special Defense)."),
    SPECIAL_DEFENSE("Special Defense", "S.DEF", "Mitigation against Special and Morphin Grid damage."),
}

/**
 * Complete immutable nine-stat snapshot for any combat entity.
 */
data class CombatStats(
    val hp: Int,
    val speed: Int,
    val accuracy: Int,
    val attack: Int,
    val defense: Int,
    val rangedAttack: Int,
    val rangedDefense: Int,
    val specialAttack: Int,
    val specialDefense: Int,
) {
    fun valueOf(type: CombatStatType): Int = when (type) {
        CombatStatType.HP -> hp
        CombatStatType.SPEED -> speed
        CombatStatType.ACCURACY -> accuracy
        CombatStatType.ATTACK -> attack
        CombatStatType.DEFENSE -> defense
        CombatStatType.RANGED_ATTACK -> rangedAttack
        CombatStatType.RANGED_DEFENSE -> rangedDefense
        CombatStatType.SPECIAL_ATTACK -> specialAttack
        CombatStatType.SPECIAL_DEFENSE -> specialDefense
    }

    /** Highest offensive stat (used for display summaries, never overrides category math). */
    val peakOffense: Int get() = maxOf(attack, rangedAttack, specialAttack)

    /** Balanced 9-stat combat power rating used consistently across roster, hangar, and mission checks. */
    val combatPower: Int
        get() {
            val offenseWeighted = (peakOffense * 0.65f + (attack + rangedAttack + specialAttack) / 3f * 0.35f) * 1.35f
            val defenseWeighted = ((defense + rangedDefense + specialDefense) / 3f) * 1.15f
            val utilityWeighted = (speed * 0.45f) + (accuracy * 0.40f)
            return ((hp * 0.20f + offenseWeighted + defenseWeighted + utilityWeighted) * 0.82f).roundToInt().coerceAtLeast(1)
        }
}

/**
 * Three strictly independent damage categories.
 * Each category pairs ONLY its dedicated offensive stat against its dedicated defensive stat.
 */
enum class DamageCategory(
    val displayName: String,
    val offensiveStat: CombatStatType,
    val defensiveStat: CombatStatType,
) {
    MELEE("Melee", CombatStatType.ATTACK, CombatStatType.DEFENSE),
    RANGED("Ranged", CombatStatType.RANGED_ATTACK, CombatStatType.RANGED_DEFENSE),
    SPECIAL_GRID("Special / Grid", CombatStatType.SPECIAL_ATTACK, CombatStatType.SPECIAL_DEFENSE),
}

/**
 * Independently tunable formula coefficients for a single [DamageCategory].
 */
data class CategoryFormulaConfig(
    val basePowerScale: Float,
    val defenseMitigationConstant: Float,
    val critBonusPct: Float,
    val maxArmorPenetration: Float = 0.65f,
    val minDefenseMultiplier: Float = 0.20f,
    val minDamageFloor: Int = 8,
)

/**
 * Pure additive modifier container across all nine stats.
 * All percentage modifiers sum together (e.g., +0.10f + 0.15f - 0.08f = +0.17f),
 * and are applied to base stats EXACTLY ONCE in [AdditiveStatPipeline.apply].
 */
data class AdditiveStatModifiers(
    val hpPct: Float = 0f,
    val speedPct: Float = 0f,
    val accuracyPct: Float = 0f,
    val attackPct: Float = 0f,
    val defensePct: Float = 0f,
    val rangedAttackPct: Float = 0f,
    val rangedDefensePct: Float = 0f,
    val specialAttackPct: Float = 0f,
    val specialDefensePct: Float = 0f,
    val hpFlat: Int = 0,
    val speedFlat: Int = 0,
    val accuracyFlat: Int = 0,
    val attackFlat: Int = 0,
    val defenseFlat: Int = 0,
    val rangedAttackFlat: Int = 0,
    val rangedDefenseFlat: Int = 0,
    val specialAttackFlat: Int = 0,
    val specialDefenseFlat: Int = 0,
) {
    operator fun plus(other: AdditiveStatModifiers): AdditiveStatModifiers = AdditiveStatModifiers(
        hpPct = hpPct + other.hpPct,
        speedPct = speedPct + other.speedPct,
        accuracyPct = accuracyPct + other.accuracyPct,
        attackPct = attackPct + other.attackPct,
        defensePct = defensePct + other.defensePct,
        rangedAttackPct = rangedAttackPct + other.rangedAttackPct,
        rangedDefensePct = rangedDefensePct + other.rangedDefensePct,
        specialAttackPct = specialAttackPct + other.specialAttackPct,
        specialDefensePct = specialDefensePct + other.specialDefensePct,
        hpFlat = hpFlat + other.hpFlat,
        speedFlat = speedFlat + other.speedFlat,
        accuracyFlat = accuracyFlat + other.accuracyFlat,
        attackFlat = attackFlat + other.attackFlat,
        defenseFlat = defenseFlat + other.defenseFlat,
        rangedAttackFlat = rangedAttackFlat + other.rangedAttackFlat,
        rangedDefenseFlat = rangedDefenseFlat + other.rangedDefenseFlat,
        specialAttackFlat = specialAttackFlat + other.specialAttackFlat,
        specialDefenseFlat = specialDefenseFlat + other.specialDefenseFlat,
    )

    fun pctFor(stat: CombatStatType): Float = when (stat) {
        CombatStatType.HP -> hpPct
        CombatStatType.SPEED -> speedPct
        CombatStatType.ACCURACY -> accuracyPct
        CombatStatType.ATTACK -> attackPct
        CombatStatType.DEFENSE -> defensePct
        CombatStatType.RANGED_ATTACK -> rangedAttackPct
        CombatStatType.RANGED_DEFENSE -> rangedDefensePct
        CombatStatType.SPECIAL_ATTACK -> specialAttackPct
        CombatStatType.SPECIAL_DEFENSE -> specialDefensePct
    }

    companion object {
        val ZERO = AdditiveStatModifiers()

        fun uniformPct(
            allCorePct: Float,
            tempoPct: Float = 0f,
        ): AdditiveStatModifiers = AdditiveStatModifiers(
            hpPct = allCorePct,
            speedPct = tempoPct,
            accuracyPct = tempoPct,
            attackPct = allCorePct,
            defensePct = allCorePct,
            rangedAttackPct = allCorePct,
            rangedDefensePct = allCorePct,
            specialAttackPct = allCorePct,
            specialDefensePct = allCorePct,
        )

        fun singlePct(stat: CombatStatType, deltaPct: Float): AdditiveStatModifiers = when (stat) {
            CombatStatType.HP -> AdditiveStatModifiers(hpPct = deltaPct)
            CombatStatType.SPEED -> AdditiveStatModifiers(speedPct = deltaPct)
            CombatStatType.ACCURACY -> AdditiveStatModifiers(accuracyPct = deltaPct)
            CombatStatType.ATTACK -> AdditiveStatModifiers(attackPct = deltaPct)
            CombatStatType.DEFENSE -> AdditiveStatModifiers(defensePct = deltaPct)
            CombatStatType.RANGED_ATTACK -> AdditiveStatModifiers(rangedAttackPct = deltaPct)
            CombatStatType.RANGED_DEFENSE -> AdditiveStatModifiers(rangedDefensePct = deltaPct)
            CombatStatType.SPECIAL_ATTACK -> AdditiveStatModifiers(specialAttackPct = deltaPct)
            CombatStatType.SPECIAL_DEFENSE -> AdditiveStatModifiers(specialDefensePct = deltaPct)
        }

        fun allOffensePct(deltaPct: Float): AdditiveStatModifiers = AdditiveStatModifiers(
            attackPct = deltaPct,
            rangedAttackPct = deltaPct,
            specialAttackPct = deltaPct,
        )

        fun allDefensePct(deltaPct: Float): AdditiveStatModifiers = AdditiveStatModifiers(
            defensePct = deltaPct,
            rangedDefensePct = deltaPct,
            specialDefensePct = deltaPct,
        )
    }
}

/**
 * Independent damage & accuracy engine for all three damage categories.
 * - Melee: Attack vs Defense
 * - Ranged: Ranged Attack vs Ranged Defense
 * - Special / Grid: Special Attack vs Special Defense
 * - Accuracy: Influences hit probability ONLY (never scales damage).
 * - All combat bonuses/penalties are combined additively.
 */
object DamageFormulaEngine {

    val meleeConfig = CategoryFormulaConfig(
        basePowerScale = 0.94f,
        defenseMitigationConstant = 150f,
        critBonusPct = 0.35f,
    )

    val rangedConfig = CategoryFormulaConfig(
        basePowerScale = 0.90f,
        defenseMitigationConstant = 140f,
        critBonusPct = 0.38f,
    )

    val specialGridConfig = CategoryFormulaConfig(
        basePowerScale = 0.92f,
        defenseMitigationConstant = 160f,
        critBonusPct = 0.32f,
    )

    fun configFor(category: DamageCategory): CategoryFormulaConfig = when (category) {
        DamageCategory.MELEE -> meleeConfig
        DamageCategory.RANGED -> rangedConfig
        DamageCategory.SPECIAL_GRID -> specialGridConfig
    }

    /**
     * Resolves a Ranger core move's [DamageCategory]:
     * - Grid Powers (`isGridPower`) -> [DamageCategory.SPECIAL_GRID]
     * - Ranged moves (`MoveStyle.RANGED`) -> [DamageCategory.RANGED]
     * - Melee moves (`MoveStyle.MELEE`) -> [DamageCategory.MELEE]
     */
    fun categoryForRangerMove(move: RangerMoveDef): DamageCategory = when {
        move.isGridPower -> DamageCategory.SPECIAL_GRID
        move.style == MoveStyle.RANGED -> DamageCategory.RANGED
        else -> DamageCategory.MELEE
    }

    fun categoryForAttackCategory(category: AttackCategory): DamageCategory = when (category) {
        AttackCategory.SPECIAL -> DamageCategory.SPECIAL_GRID
        AttackCategory.MELEE -> DamageCategory.MELEE
        AttackCategory.PHYSICAL -> DamageCategory.MELEE
    }

    fun categoryForWeaponAbility(ability: WeaponActiveAbilityDef): DamageCategory = when {
        ability.style == MoveStyle.RANGED && ability.range == MoveRange.ALL_ENEMIES -> DamageCategory.SPECIAL_GRID
        ability.style == MoveStyle.RANGED -> DamageCategory.RANGED
        ability.style == MoveStyle.MELEE -> DamageCategory.MELEE
        else -> DamageCategory.SPECIAL_GRID
    }

    fun categoryForZordAction(actionKey: String): DamageCategory = when (actionKey.lowercase()) {
        "physical", "primary", "melee" -> DamageCategory.MELEE
        "secondary", "ranged", "volley", "cannon", "blaster" -> DamageCategory.RANGED
        "special", "beam", "signature", "finisher", "grid" -> DamageCategory.SPECIAL_GRID
        else -> DamageCategory.MELEE
    }

    /**
     * Computes hit probability from attacker Accuracy vs defender Speed + additive hit modifiers.
     * Accuracy affects hit chance ONLY and never enters damage calculations.
     */
    fun computeHitProbability(
        attackerAccuracy: Int,
        defenderSpeed: Int,
        additiveHitDeltaPct: Float = 0f,
        minHitChance: Float = 0.50f,
        maxHitChance: Float = 0.99f,
    ): Float {
        val accuracyAdvantage = (attackerAccuracy - defenderSpeed) * 0.0020f
        return (0.87f + accuracyAdvantage + additiveHitDeltaPct).coerceIn(minHitChance, maxHitChance)
    }

    /**
     * Pure additive damage formula for a single [DamageCategory].
     * Reads ONLY the category's offensive stat from [attackerStats] and defensive stat from [defenderStats].
     */
    fun calculateDamage(
        category: DamageCategory,
        attackerStats: CombatStats,
        defenderStats: CombatStats,
        skillMultiplier: Float,
        additiveOffenseDeltaPct: Float = 0f,
        additiveDefenseDeltaPct: Float = 0f,
        additiveDamageDeltaPct: Float = 0f,
        armorIgnorePct: Float = 0f,
        isCrit: Boolean = false,
        varianceRoll: Float = 1.0f,
        isDefending: Boolean = false,
    ): Int {
        val cfg = configFor(category)
        val rawOffense = attackerStats.valueOf(category.offensiveStat).toFloat().coerceAtLeast(1f)
        val rawDefense = defenderStats.valueOf(category.defensiveStat).toFloat().coerceAtLeast(0f)

        // Additive offense & defense adjustments
        val effectiveOffense = rawOffense * (1f + additiveOffenseDeltaPct).coerceAtLeast(0.35f)
        val guardBonus = if (isDefending) 0.30f else 0f
        val cappedPen = armorIgnorePct.coerceIn(0f, cfg.maxArmorPenetration)
        val effectiveDefense = rawDefense * (1f + additiveDefenseDeltaPct + guardBonus - cappedPen)
            .coerceAtLeast(cfg.minDefenseMultiplier)

        val mitigation = effectiveDefense / (effectiveDefense + cfg.defenseMitigationConstant)
        val postMitigation = effectiveOffense * (1f - mitigation) * cfg.basePowerScale * skillMultiplier.coerceAtLeast(0.1f)

        // All final combat damage modifiers (archetype, crit, combo, debuffs, hazards) combined additively
        val critDelta = if (isCrit) cfg.critBonusPct else 0f
        val totalDamageMod = (1f + additiveDamageDeltaPct + critDelta).coerceIn(0.30f, 2.85f)
        val clampedVariance = varianceRoll.coerceIn(0.94f, 1.06f)

        return (postMitigation * totalDamageMod * clampedVariance).roundToInt().coerceAtLeast(cfg.minDamageFloor)
    }
}

/**
 * Single authoritative additive stat pipeline shared identically by:
 * - Roster cards & Ranger detail inspection
 * - Zord Hangar & transformation previews
 * - CombatViewModel unit construction
 * - Recommended power / mission readiness checks
 *
 * Guarantees zero duplicate application and 1:1 parity between UI display and combat math.
 */
object AdditiveStatPipeline {

    const val MIN_STAT_MULTIPLIER: Float = 0.35f

    /** Applies an accumulated [AdditiveStatModifiers] to [base] exactly once. */
    fun apply(base: CombatStats, mods: AdditiveStatModifiers): CombatStats {
        fun calc(raw: Int, pct: Float, flat: Int, floor: Int): Int {
            val scaled = raw * (1f + pct).coerceAtLeast(MIN_STAT_MULTIPLIER)
            return (scaled + flat).roundToInt().coerceAtLeast(floor)
        }
        return CombatStats(
            hp = calc(base.hp, mods.hpPct, mods.hpFlat, 80),
            speed = calc(base.speed, mods.speedPct, mods.speedFlat, 35),
            accuracy = calc(base.accuracy, mods.accuracyPct, mods.accuracyFlat, 50),
            attack = calc(base.attack, mods.attackPct, mods.attackFlat, 20),
            defense = calc(base.defense, mods.defensePct, mods.defenseFlat, 15),
            rangedAttack = calc(base.rangedAttack, mods.rangedAttackPct, mods.rangedAttackFlat, 20),
            rangedDefense = calc(base.rangedDefense, mods.rangedDefensePct, mods.rangedDefenseFlat, 15),
            specialAttack = calc(base.specialAttack, mods.specialAttackPct, mods.specialAttackFlat, 20),
            specialDefense = calc(base.specialDefense, mods.specialDefensePct, mods.specialDefenseFlat, 15),
        )
    }

    /**
     * Computes a Ranger's complete 9-stat profile using strictly additive modifiers:
     * Base + Level + Stars/Prestige + Archetype Alignments + Signature Weapon + Mastery + Suit + Team Synergy + Extra.
     */
    fun computeRangerStats(
        rangerId: String,
        owned: OwnedRanger?,
        equippedSuitBonusPct: Float = 0f,
        teamSynergyModifiers: AdditiveStatModifiers = AdditiveStatModifiers.ZERO,
        extraModifiers: AdditiveStatModifiers = AdditiveStatModifiers.ZERO,
        preFlooredExtraModifiers: AdditiveStatModifiers = AdditiveStatModifiers.ZERO,
    ): CombatStats {
        val base = RangerNineStatCatalog.baseStatsFor(rangerId)
        val lvl = (owned?.level ?: 1L).toInt().coerceIn(1, RangerMasteryCatalog.MAX_RANGER_LEVEL)
        val weaponRank = (owned?.weaponRank ?: 1L).toInt().coerceIn(1, SignatureWeaponCatalog.MAX_WEAPON_RANK)

        // 1. Ranger level growth (additive, individually floored by 0.75 before combining)
        val levelCorePct = (lvl - 1) * 0.052f
        val levelTempoPct = (lvl - 1) * 0.012f
        val levelMods = StatRebalanceRules.floorAdditiveModifiers(
            AdditiveStatModifiers.uniformPct(levelCorePct, levelTempoPct),
        )

        // 2. Star & Prestige growth (additive, individually floored before combining)
        val starPrestige = RangerStarAndPrestigeCatalog.evaluateBonuses(owned)
        val starCorePct = (starPrestige.stars - 1) * 0.055f + starPrestige.prestigeLevel * 0.14f
        val starMods = StatRebalanceRules.floorAdditiveModifiers(
            AdditiveStatModifiers.uniformPct(starCorePct, tempoPct = starPrestige.prestigeLevel * 0.03f) +
                AdditiveStatModifiers(speedFlat = starPrestige.prestigeSpdBonus, accuracyFlat = starPrestige.prestigeLevel * 3),
        )

        // 3. Archetype stat alignment (additive, individually floored before combining)
        val archetypeMods = StatRebalanceRules.floorAdditiveModifiers(
            ArchetypeCatalog.profileForRanger(rangerId).statAlignmentModifiers(),
        )

        // 4. Ranger Mastery bonuses (additive, individually floored before combining)
        val mastery = RangerMasteryCatalog.evaluate(rangerId, lvl)
        val masteryMods = StatRebalanceRules.floorAdditiveModifiers(
            AdditiveStatModifiers(
                hpPct = mastery.totalHpBonusPct,
                attackPct = mastery.totalAtkBonusPct,
                rangedAttackPct = mastery.totalAtkBonusPct,
                specialAttackPct = mastery.totalAtkBonusPct,
                defensePct = mastery.totalDefBonusPct,
                rangedDefensePct = mastery.totalDefBonusPct,
                specialDefensePct = mastery.totalDefBonusPct,
                speedFlat = mastery.totalSpdBonus,
                accuracyFlat = (mastery.totalCritBonusPct / 2),
            ),
        )

        // 5. Signature / Alternate Weapon flat stats (individually floored before combining)
        val weapon = SignatureWeaponCatalog.weaponFor(
            rangerId = rangerId,
            equippedAlternateWeaponId = owned?.equippedAlternateWeaponId,
            selectedMachinePassiveId = owned?.selectedMachinePassiveId,
        )
        val weaponStats = SignatureWeaponCatalog.computeStats(weapon, weaponRank)
        val weaponMods = StatRebalanceRules.floorAdditiveModifiers(
            mapWeaponStatsToNineStats(rangerId, weaponStats),
        )

        // 6. Suit cosmetic bonus (individually floored before combining)
        val suitMods = if (equippedSuitBonusPct != 0f) {
            StatRebalanceRules.floorAdditiveModifiers(AdditiveStatModifiers.uniformPct(equippedSuitBonusPct))
        } else {
            AdditiveStatModifiers.ZERO
        }

        // 7 & 8. Team Synergy & Extra Modifiers (Mentors, Research, Perks, Temp Buffs) — each floored individually
        val rebalancedSynergy = StatRebalanceRules.floorAdditiveModifiers(teamSynergyModifiers)
        val rebalancedExtra = StatRebalanceRules.floorAdditiveModifiers(extraModifiers)

        val totalMods = levelMods + starMods + archetypeMods + masteryMods + weaponMods + suitMods + rebalancedSynergy + rebalancedExtra + preFlooredExtraModifiers
        return apply(base, totalMods)
    }

    /**
     * Convenience overload used by both [com.example.viewmodel.CombatViewModel] and
     * [com.example.ui.screens.RangerDetailScreen] for guaranteed 1:1 UI/combat stat parity.
     */
    fun computeRangerStats(
        rangerDef: RangerDef,
        owned: OwnedRanger?,
        synergy: SquadSynergySummary? = null,
        suitFormId: String? = null,
        extraModifiers: AdditiveStatModifiers = AdditiveStatModifiers.ZERO,
        preFlooredExtraModifiers: AdditiveStatModifiers = AdditiveStatModifiers.ZERO,
    ): CombatStats {
        val suitBonusPct = if (!suitFormId.isNullOrBlank()) 0.04f else 0f
        val synergyMods = if (synergy != null) {
            AdditiveStatModifiers(
                hpPct = synergy.totalHpBonusPct,
                attackPct = synergy.totalAtkBonusPct,
                rangedAttackPct = synergy.totalAtkBonusPct,
                specialAttackPct = synergy.totalAtkBonusPct,
                defensePct = synergy.totalDefBonusPct,
                rangedDefensePct = synergy.totalDefBonusPct,
                specialDefensePct = synergy.totalDefBonusPct,
                speedFlat = synergy.totalSpdBonus,
                accuracyFlat = synergy.totalCritBonusPct / 2,
            )
        } else {
            AdditiveStatModifiers.ZERO
        }
        return computeRangerStats(
            rangerId = rangerDef.id,
            owned = owned,
            equippedSuitBonusPct = suitBonusPct,
            teamSynergyModifiers = synergyMods,
            extraModifiers = extraModifiers,
            preFlooredExtraModifiers = preFlooredExtraModifiers,
        )
    }

    private fun mapWeaponStatsToNineStats(
        rangerId: String,
        ws: WeaponComputedStats,
    ): AdditiveStatModifiers {
        val base = RangerNineStatCatalog.baseStatsFor(rangerId)
        val totalOff = (base.attack + base.rangedAttack + base.specialAttack).coerceAtLeast(1).toFloat()
        // Weight weapon offensive flat bonus proportionally to the Ranger's own weapon/stat identity
        val meleeShare = (base.attack / totalOff * 1.45f).coerceIn(0.35f, 1.0f)
        val rangedShare = (base.rangedAttack / totalOff * 1.45f).coerceIn(0.35f, 1.0f)
        val specialShare = (base.specialAttack / totalOff * 1.45f).coerceIn(0.35f, 1.0f)
        return AdditiveStatModifiers(
            hpFlat = (ws.hpBonus * 0.85f).roundToInt(),
            attackFlat = (ws.atkBonus * meleeShare).roundToInt(),
            rangedAttackFlat = (ws.atkBonus * rangedShare).roundToInt(),
            specialAttackFlat = (ws.atkBonus * specialShare).roundToInt(),
            defenseFlat = (ws.defBonus * 0.85f).roundToInt(),
            rangedDefenseFlat = (ws.defBonus * 0.85f).roundToInt(),
            specialDefenseFlat = (ws.defBonus * 0.85f).roundToInt(),
            speedFlat = ws.spdBonus,
            accuracyFlat = (ws.critBonusPercent / 2).coerceAtLeast(0),
        )
    }

    /**
     * Computes a Zord or Megazord's complete 9-stat profile using strictly additive modifiers:
     * Base + Rank + Reactor/Chassis + Stars/Prestige + Archetype Alignments + Form + Components + Passives + Cockpit Sync.
     */
    fun computeZordStats(
        zordId: String,
        owned: OwnedZord?,
        passiveBonus: ZordPassiveBonus? = null,
        formIdOverride: String? = null,
        extraModifiers: AdditiveStatModifiers = AdditiveStatModifiers.ZERO,
    ): CombatStats {
        val base = ZordNineStatCatalog.baseStatsFor(zordId)
        val rank = (owned?.level ?: 1L).toInt().coerceIn(1, ZordMasteryCatalog.MAX_ZORD_RANK)
        val reactor = (owned?.reactorTier ?: 1L).toInt().coerceAtLeast(1)
        val chassis = (owned?.chassisTier ?: 1L).toInt().coerceAtLeast(1)

        // 1. Zord Rank (additive, individually floored via FLOOR(x * 0.75))
        val rankMods = StatRebalanceRules.floorAdditiveModifiers(
            AdditiveStatModifiers.uniformPct(
                allCorePct = (rank - 1) * 0.028f,
                tempoPct = (rank - 1) * 0.006f,
            ),
        )

        // 2. Reactor & Chassis tiers (additive, individually floored)
        val tierMods = StatRebalanceRules.floorAdditiveModifiers(
            AdditiveStatModifiers(
                hpPct = (chassis - 1) * 0.035f,
                defensePct = (chassis - 1) * 0.035f,
                rangedDefensePct = (chassis - 1) * 0.035f,
                specialDefensePct = (chassis - 1) * 0.035f,
                attackPct = (reactor - 1) * 0.035f,
                rangedAttackPct = (reactor - 1) * 0.035f,
                specialAttackPct = (reactor - 1) * 0.035f,
            ),
        )

        // 3. Stars & Prestige (additive, individually floored)
        val starPrestige = ZordStarAndPrestigeCatalog.evaluateBonuses(zordId, owned)
        val starMods = StatRebalanceRules.floorAdditiveModifiers(
            AdditiveStatModifiers(
                hpPct = starPrestige.hpBonusPct * 0.82f,
                attackPct = starPrestige.atkBonusPct * 0.82f,
                rangedAttackPct = starPrestige.atkBonusPct * 0.82f,
                specialAttackPct = starPrestige.atkBonusPct * 0.82f,
                defensePct = starPrestige.defBonusPct * 0.82f,
                rangedDefensePct = starPrestige.defBonusPct * 0.82f,
                specialDefensePct = starPrestige.defBonusPct * 0.82f,
                speedFlat = starPrestige.spdBonus,
                accuracyFlat = starPrestige.stars + starPrestige.prestigeLevel * 2,
            ),
        )

        // 4. Archetype alignment (additive, individually floored)
        val archetypeMods = StatRebalanceRules.floorAdditiveModifiers(
            ArchetypeCatalog.profileForZord(zordId).statAlignmentModifiers(),
        )

        // 5. Zord Cockpit Synergy & Zord Passives (each individually floored before combining)
        val zordPassives = ZordMasteryCatalog.evaluatePassives(zordId, owned)
        val cockpitMods = StatRebalanceRules.floorAdditiveModifiers(
            AdditiveStatModifiers(
                hpPct = passiveBonus?.hpBonusPct ?: 0f,
                attackPct = passiveBonus?.atkBonusPct ?: 0f,
                rangedAttackPct = passiveBonus?.atkBonusPct ?: 0f,
                specialAttackPct = passiveBonus?.atkBonusPct ?: 0f,
                defensePct = passiveBonus?.defBonusPct ?: 0f,
                rangedDefensePct = passiveBonus?.defBonusPct ?: 0f,
                specialDefensePct = passiveBonus?.defBonusPct ?: 0f,
                speedFlat = passiveBonus?.spdBonus ?: 0,
            ),
        )
        val masteryPassiveMods = StatRebalanceRules.floorAdditiveModifiers(
            AdditiveStatModifiers(
                hpPct = zordPassives.hpBonusPct,
                attackPct = zordPassives.atkBonusPct,
                rangedAttackPct = zordPassives.atkBonusPct,
                specialAttackPct = zordPassives.atkBonusPct,
                defensePct = zordPassives.defBonusPct,
                rangedDefensePct = zordPassives.defBonusPct,
                specialDefensePct = zordPassives.defBonusPct,
                speedFlat = zordPassives.spdBonus,
            ),
        )

        // 6. Components (additive flat bonuses, individually floored)
        val compBonus = ZordComponentCatalog.aggregateBonuses(zordId, owned)
        val componentMods = StatRebalanceRules.floorAdditiveModifiers(
            AdditiveStatModifiers(
                hpFlat = compBonus.hp,
                attackFlat = compBonus.atk,
                rangedAttackFlat = compBonus.atk,
                specialAttackFlat = compBonus.atk,
                defenseFlat = compBonus.def,
                rangedDefenseFlat = compBonus.def,
                specialDefenseFlat = compBonus.def,
                speedFlat = compBonus.spd,
            ),
        )

        // 7. Transformation Form modifiers (additive, individually floored; ZERO for non-transformable Zords)
        val resolvedFormId = formIdOverride ?: owned?.selectedFormId.orEmpty()
        val formMods = StatRebalanceRules.floorAdditiveModifiers(
            ZordTransformationCatalog.formModifiersFor(zordId, resolvedFormId),
        )
        val rebalancedExtra = StatRebalanceRules.floorAdditiveModifiers(extraModifiers)

        val totalMods = rankMods + tierMods + starMods + archetypeMods + cockpitMods + masteryPassiveMods + componentMods + formMods + rebalancedExtra
        return apply(base, totalMods)
    }

    /**
     * Computes an Enemy / Elite / Boss 9-stat profile using strictly additive static mission & difficulty modifiers.
     * NEVER takes player Ranger stats or levels as inputs.
     */
    fun computeEnemyStats(
        enemy: EnemyTemplate,
        difficultyMods: AdditiveStatModifiers = AdditiveStatModifiers.ZERO,
        extraModifiers: AdditiveStatModifiers = AdditiveStatModifiers.ZERO,
    ): CombatStats {
        val base = EnemyNineStatResolver.baseStatsFor(enemy)
        val archetypeMods = ArchetypeCatalog.profileForEnemy(enemy.id, enemy.name, enemy.tier).statAlignmentModifiers()
        return apply(base, archetypeMods + difficultyMods + extraModifiers)
    }
}

/**
 * Individually crafted nine-stat base profiles for all 41 playable Rangers.
 *
 * Design principles:
 * - Each Ranger's base stats reflect their canon fighting style, signature weapon, personality, and role.
 * - Base stats are strictly INDEPENDENT from archetypes (archetype alignments are applied later additively).
 * - Rebalanced so Rangers have meaningful strengths AND vulnerabilities across Melee, Ranged, and Special/Grid.
 */
object RangerNineStatCatalog {

    private val profiles: Map<String, CombatStats> = mapOf(
        // ==================== MIGHTY MORPHIN POWER RANGERS (6) ====================
        // Jason (Red Tyranno): Disciplined martial artist & Power Sword duelist — high Melee ATK/DEF/HP, modest Ranged.
        "mmpr_red" to CombatStats(hp = 1040, speed = 100, accuracy = 96, attack = 158, defense = 102, rangedAttack = 108, rangedDefense = 88, specialAttack = 122, specialDefense = 90),
        // Tommy (Green Dragon): Dragon Shield powerhouse + Dragon Dagger flute energy — high HP/ATK/S.ATK, strong DEF/S.DEF.
        "mmpr_green" to CombatStats(hp = 1060, speed = 108, accuracy = 98, attack = 160, defense = 104, rangedAttack = 114, rangedDefense = 92, specialAttack = 152, specialDefense = 100),
        // Billy (Blue Tricera): Tactical genius, inventor & Power Lance — strong HP/R.DEF/S.DEF/ACC, balanced Lance & Grid tech.
        "mmpr_blue" to CombatStats(hp = 990, speed = 96, accuracy = 108, attack = 118, defense = 96, rangedAttack = 132, rangedDefense = 110, specialAttack = 142, specialDefense = 108),
        // Kimberly (Pink Pterodactyl): Iconic Power Bow archer & gymnast — elite Ranged Attack, high Accuracy & Speed, lighter armor.
        "mmpr_pink" to CombatStats(hp = 885, speed = 116, accuracy = 118, attack = 96, defense = 78, rangedAttack = 166, rangedDefense = 92, specialAttack = 124, specialDefense = 94),
        // Tommy (White Tiger): Saba saber + White Light martial leadership — high Melee ATK & Special ATK, nimble speed.
        "mmpr_white" to CombatStats(hp = 1030, speed = 110, accuracy = 104, attack = 162, defense = 98, rangedAttack = 118, rangedDefense = 90, specialAttack = 150, specialDefense = 102),
        // Ninjor: Ancient Temple of Power ninja creator — rapid Speed, lethal Katana ATK & Battle Mode S.ATK.
        "mmpr_ninjor" to CombatStats(hp = 965, speed = 118, accuracy = 106, attack = 158, defense = 90, rangedAttack = 112, rangedDefense = 86, specialAttack = 148, specialDefense = 96),

        // ==================== DINO THUNDER (4) ====================
        // Conner (Dino Red): Tyranno Super Speed & Staff striker — fierce Melee ATK & Speed, lower Special DEF.
        "dino_red" to CombatStats(hp = 995, speed = 118, accuracy = 98, attack = 164, defense = 92, rangedAttack = 106, rangedDefense = 84, specialAttack = 126, specialDefense = 82),
        // Dr. Tommy Oliver (Dino Black): Veteran Brachio Staff elemental master — high DEF/S.DEF/HP & Special ATK.
        "dino_black" to CombatStats(hp = 1065, speed = 96, accuracy = 102, attack = 138, defense = 112, rangedAttack = 114, rangedDefense = 104, specialAttack = 152, specialDefense = 112),
        // Kira (Dino Yellow): Ptera Scream sonic wave & dual daggers — swift Speed, strong S.ATK & Ranged/Acoustic output.
        "dino_yellow" to CombatStats(hp = 910, speed = 118, accuracy = 106, attack = 124, defense = 82, rangedAttack = 136, rangedDefense = 90, specialAttack = 150, specialDefense = 94),
        // Trent (Dino White): Drago Sword laser arrows + camouflage speed — blistering Speed, high ATK & Ranged laser arrows.
        "dino_white" to CombatStats(hp = 940, speed = 122, accuracy = 112, attack = 162, defense = 84, rangedAttack = 150, rangedDefense = 86, specialAttack = 136, specialDefense = 84),

        // ==================== S.P.D. (4) ====================
        // Jack (SPD Red): Dual Delta Blasters & phasing street-fighter — top Ranged ATK, high Speed & Accuracy.
        "spd_red" to CombatStats(hp = 945, speed = 114, accuracy = 116, attack = 116, defense = 86, rangedAttack = 164, rangedDefense = 96, specialAttack = 128, specialDefense = 90),
        // Anubis "Doggie" Cruger (SPD Shadow): Master Shadow Saber swordsman — devastating Melee ATK, crisp Accuracy & Speed.
        "spd_shadow" to CombatStats(hp = 1020, speed = 116, accuracy = 114, attack = 172, defense = 96, rangedAttack = 104, rangedDefense = 88, specialAttack = 138, specialDefense = 94),
        // Sky (SPD Blue): Force-field barrier tactician — high DEF/R.DEF/S.DEF & HP, measured discipline.
        "spd_blue" to CombatStats(hp = 1050, speed = 94, accuracy = 104, attack = 132, defense = 114, rangedAttack = 128, rangedDefense = 112, specialAttack = 130, specialDefense = 108),
        // Bridge (SPD Green): Psychometric aura investigator — high Accuracy & Special ATK, resilient Special DEF.
        "spd_green" to CombatStats(hp = 965, speed = 104, accuracy = 114, attack = 118, defense = 92, rangedAttack = 126, rangedDefense = 96, specialAttack = 154, specialDefense = 106),

        // ==================== NINJA STORM (6) ====================
        // Shane (Red Wind Ranger): Hawk aerial ninja & Ninja Sword — fast Speed, strong Melee ATK & Wind Special ATK.
        "ninja_red" to CombatStats(hp = 955, speed = 120, accuracy = 106, attack = 156, defense = 86, rangedAttack = 128, rangedDefense = 86, specialAttack = 138, specialDefense = 88),
        // Tori (Blue Wind Ranger): Hydro-ninja & Sonic Fin — high Special ATK & Special DEF, smooth evasion & support flow.
        "ninja_blue" to CombatStats(hp = 960, speed = 108, accuracy = 106, attack = 112, defense = 88, rangedAttack = 130, rangedDefense = 98, specialAttack = 154, specialDefense = 110),
        // Dustin (Yellow Wind Ranger): Lion Hammer earth-shaker — high HP & Melee DEF/ATK, grounded speed.
        "ninja_yellow" to CombatStats(hp = 1060, speed = 92, accuracy = 94, attack = 154, defense = 112, rangedAttack = 102, rangedDefense = 98, specialAttack = 126, specialDefense = 96),
        // Hunter (Crimson Thunder Ranger): Crimson Blaster + Thunder Staff aggressive striker — heavy ATK & Ranged burst.
        "ninja_crimson" to CombatStats(hp = 990, speed = 114, accuracy = 104, attack = 166, defense = 92, rangedAttack = 144, rangedDefense = 88, specialAttack = 138, specialDefense = 86),
        // Blake (Navy Thunder Ranger): Navy Antler armored thunder bruiser — high DEF/HP & strong Melee/Ranged lightning.
        "ninja_navy" to CombatStats(hp = 1045, speed = 100, accuracy = 100, attack = 156, defense = 108, rangedAttack = 138, rangedDefense = 102, specialAttack = 136, specialDefense = 94),
        // Cam Watanabe (Green Samurai Ranger): Samurai Saber + technical/mystic mastery — high ATK, S.ATK, SPD, ACC!
        "ninja_green" to CombatStats(hp = 985, speed = 118, accuracy = 114, attack = 160, defense = 94, rangedAttack = 138, rangedDefense = 98, specialAttack = 158, specialDefense = 104),

        // ==================== MYSTIC FORCE (4) ====================
        // Nick (Mystic Red): Fire Heart Magi Staff pyromancer — top Special ATK & bold frontline spirit.
        "mystic_red" to CombatStats(hp = 985, speed = 104, accuracy = 102, attack = 134, defense = 88, rangedAttack = 122, rangedDefense = 90, specialAttack = 168, specialDefense = 104),
        // Daggeron (Solaris Knight): Ancient Mystic Master + Laser Lamp — elite Special ATK & Ranged Lamp precision, strong defenses.
        "mystic_gold" to CombatStats(hp = 1025, speed = 104, accuracy = 112, attack = 136, defense = 100, rangedAttack = 152, rangedDefense = 104, specialAttack = 166, specialDefense = 112),
        // Xander (Mystic Green): Briarwood Minotaur Axe & vines — heavy HP/DEF/ATK with nature magic.
        "mystic_green" to CombatStats(hp = 1075, speed = 92, accuracy = 96, attack = 152, defense = 110, rangedAttack = 100, rangedDefense = 98, specialAttack = 136, specialDefense = 102),
        // Madison (Mystic Blue): Tidal Mystic Mermaid — premier Special DEF & Special ATK, gentle restorative flow.
        "mystic_blue" to CombatStats(hp = 995, speed = 100, accuracy = 106, attack = 104, defense = 90, rangedAttack = 122, rangedDefense = 102, specialAttack = 158, specialDefense = 118),

        // ==================== POWER RANGERS IN SPACE (4) ====================
        // T.J. (Space Blue): Tactical Astro Axe & Astro Blaster commander — high R.ATK/ACC & steady defenses.
        "in_space_blue" to CombatStats(hp = 985, speed = 104, accuracy = 112, attack = 138, defense = 94, rangedAttack = 154, rangedDefense = 100, specialAttack = 126, specialDefense = 94),
        // Andros (Space Red): KO-35 Spiral Saber & telekinesis — lethal Melee ATK, crisp Speed & Special telekinetic edge.
        "in_space_red" to CombatStats(hp = 1005, speed = 112, accuracy = 106, attack = 166, defense = 94, rangedAttack = 124, rangedDefense = 90, specialAttack = 144, specialDefense = 96),
        // Carlos (Space Black): Lunar Lance heavy polearm guardian — strong HP/DEF/ATK & dependable reach.
        "in_space_black" to CombatStats(hp = 1045, speed = 98, accuracy = 100, attack = 154, defense = 106, rangedAttack = 110, rangedDefense = 98, specialAttack = 122, specialDefense = 94),
        // Zhane (Space Silver): Super Silverizer hybrid sword/blaster ace — blazing Speed, high ATK/R.ATK/S.ATK.
        "in_space_silver" to CombatStats(hp = 975, speed = 122, accuracy = 112, attack = 158, defense = 88, rangedAttack = 154, rangedDefense = 90, specialAttack = 148, specialDefense = 94),

        // ==================== ALIEN RANGERS OF AQUITAR (5) ====================
        // Delphine (Alien White): Aquitian team leader — poised Melee + Hydro-Special mastery, strong overall defenses.
        "alien_white" to CombatStats(hp = 1020, speed = 108, accuracy = 106, attack = 148, defense = 100, rangedAttack = 120, rangedDefense = 98, specialAttack = 152, specialDefense = 110),
        // Aurico (Alien Red): Aquitian frontline katana specialist — strong Melee ATK & agile Speed.
        "alien_red" to CombatStats(hp = 1005, speed = 110, accuracy = 102, attack = 160, defense = 94, rangedAttack = 118, rangedDefense = 90, specialAttack = 134, specialDefense = 92),
        // Cestro (Alien Blue): Aquitian tech-chemist & Hydro-Conduit — high Special ATK, R.DEF & Accuracy.
        "alien_blue" to CombatStats(hp = 970, speed = 102, accuracy = 112, attack = 110, defense = 90, rangedAttack = 136, rangedDefense = 108, specialAttack = 156, specialDefense = 112),
        // Tideus (Alien Yellow): Aquitian precision laser & desert-strike marksman — strong Ranged ATK & Accuracy.
        "alien_yellow" to CombatStats(hp = 950, speed = 108, accuracy = 116, attack = 118, defense = 86, rangedAttack = 160, rangedDefense = 96, specialAttack = 130, specialDefense = 92),
        // Corcus (Alien Black): Silent Aquitian shadow striker — fast Speed, high Melee ATK & Accuracy.
        "alien_black" to CombatStats(hp = 935, speed = 120, accuracy = 112, attack = 156, defense = 84, rangedAttack = 122, rangedDefense = 86, specialAttack = 132, specialDefense = 88),

        // ==================== BATTLE TOWER CHAMPIONS (2) ====================
        // RJ (Jungle Fury Wolf): Muay Thai Wolf Spirit master — rapid Speed, brutal Melee ATK & Animal Spirit S.ATK.
        "jungle_purple" to CombatStats(hp = 995, speed = 120, accuracy = 110, attack = 168, defense = 92, rangedAttack = 112, rangedDefense = 90, specialAttack = 152, specialDefense = 100),
        // Trey / Jason (Zeo Gold): Golden Power Staff cosmic energy titan — elite Special ATK, high HP/ATK/DEF.
        "zeo_gold" to CombatStats(hp = 1055, speed = 104, accuracy = 108, attack = 158, defense = 102, rangedAttack = 136, rangedDefense = 100, specialAttack = 170, specialDefense = 110),
        // Auric the Conqueror (Zeo): Ancient Tiki Guardian — fortress DEF/HP, commanding Sword of Auric melee ATK, measured ancient tempo.
        "zeo_auric" to CombatStats(hp = 1105, speed = 94, accuracy = 106, attack = 166, defense = 116, rangedAttack = 114, rangedDefense = 106, specialAttack = 148, specialDefense = 108),

        // ==================== POWER RANGERS TURBO (6) ====================
        // Tommy / T.J. (Turbo Red): Turbo Lightning Sword frontliner — punchy Melee ATK, swift Speed & balanced HP.
        "turbo_red" to CombatStats(hp = 1015, speed = 114, accuracy = 102, attack = 160, defense = 96, rangedAttack = 124, rangedDefense = 90, specialAttack = 132, specialDefense = 90),
        // Justin (Turbo Blue): Agile kid-prodigy with Turbo Hand Blasters — high Speed, strong Ranged & Accuracy, lower HP.
        "turbo_blue" to CombatStats(hp = 910, speed = 120, accuracy = 110, attack = 126, defense = 82, rangedAttack = 150, rangedDefense = 92, specialAttack = 128, specialDefense = 88),
        // Adam / Carlos (Turbo Green): Turbo Thunder Cannon siege powerhouse — high HP, Ranged ATK & heavy defenses.
        "turbo_green" to CombatStats(hp = 1060, speed = 94, accuracy = 100, attack = 136, defense = 106, rangedAttack = 154, rangedDefense = 108, specialAttack = 126, specialDefense = 98),
        // Tanya / Ashley (Turbo Yellow): Turbo Star Chargers speed brawler — high Speed, crisp Melee & Ranged bursts.
        "turbo_yellow" to CombatStats(hp = 945, speed = 118, accuracy = 108, attack = 152, defense = 86, rangedAttack = 138, rangedDefense = 90, specialAttack = 128, specialDefense = 90),
        // Kat / Cassie (Turbo Pink): Turbo Wind Fire bow — high Ranged ATK, Accuracy & nimble Speed.
        "turbo_pink" to CombatStats(hp = 915, speed = 114, accuracy = 116, attack = 104, defense = 82, rangedAttack = 162, rangedDefense = 96, specialAttack = 132, specialDefense = 96),
        // Blue Centurion (Turbo): Armored intergalactic law enforcer + Senturion Synergizer blaster/baton — fortress DEF/R.DEF/HP & strong Ranged ATK.
        "turbo_blue_centurion" to CombatStats(hp = 1080, speed = 96, accuracy = 112, attack = 144, defense = 114, rangedAttack = 158, rangedDefense = 114, specialAttack = 132, specialDefense = 104),
        // Original Turtle Ranger (Master Kaku Protege): Tectonic Vanguard wielding Hermes Shield — elite HP/DEF/S.DEF fortress with disciplined Qi martial strikes.
        "ranger_turtle" to CombatStats(hp = 1135, speed = 96, accuracy = 108, attack = 152, defense = 122, rangedAttack = 118, rangedDefense = 116, specialAttack = 146, specialDefense = 118),
        // Titanium Ranger (Captain Mitchell Protege — Ryan Mitchell): Lightspeed Rescue vanguard wielding Titanium Laser — high ATK/R.ATK/DEF/R.DEF & swift tactical speed.
        "ranger_titanium" to CombatStats(hp = 1120, speed = 108, accuracy = 114, attack = 158, defense = 114, rangedAttack = 160, rangedDefense = 116, specialAttack = 152, specialDefense = 112),
        // Phantom Ranger (Zordon Protege — Eltar Guardian): Turbo Navigator + Power Ruby stealth infiltrator — elite Speed, Accuracy, Ranged & Special ATK.
        "ranger_phantom" to CombatStats(hp = 1095, speed = 122, accuracy = 118, attack = 150, defense = 102, rangedAttack = 164, rangedDefense = 110, specialAttack = 166, specialDefense = 114),
        // Dairanger Red (RyuRanger): Heavenly Fire Star martial artist wielding Star Sword & Dairen Rod — high Melee ATK, Speed, and Special Qi output.
        "dairanger_red" to CombatStats(hp = 1090, speed = 114, accuracy = 112, attack = 162, defense = 96, rangedAttack = 128, rangedDefense = 96, specialAttack = 156, specialDefense = 102),

        // ==================== POWER RANGERS IN SPACE (CORE EXPANSION) ====================
        // Ashley Hammond (In Space Yellow): Star Slinger marksman — rapid Speed, high Ranged ATK & Accuracy.
        "in_space_yellow" to CombatStats(hp = 945, speed = 116, accuracy = 114, attack = 124, defense = 86, rangedAttack = 162, rangedDefense = 94, specialAttack = 136, specialDefense = 94),
        // Cassie Chan (In Space Pink): Satellite Stunner tactician — high Accuracy, Special ATK & Ranged Defense.
        "in_space_pink" to CombatStats(hp = 960, speed = 110, accuracy = 118, attack = 112, defense = 90, rangedAttack = 148, rangedDefense = 108, specialAttack = 152, specialDefense = 108),

        // ==================== ACT 2 STORY / TEMPLATE RANGER (HIDDEN) ====================
        // Damon Henderson (Lost Galaxy Green): Quasar Saber + Lights of Orion vanguard — crisp Melee ATK, Speed & balanced cosmic defenses.
        "lost_galaxy_green" to CombatStats(hp = 1055, speed = 116, accuracy = 112, attack = 162, defense = 98, rangedAttack = 126, rangedDefense = 94, specialAttack = 154, specialDefense = 100),
        // Kendrix Morgan (Lost Galaxy Phoenix): Phoenix Quasar Saber & Stratoforce conduit — soaring Speed, Special ATK & aerial agility.
        "lost_galaxy_phoenix" to CombatStats(hp = 1015, speed = 122, accuracy = 116, attack = 152, defense = 92, rangedAttack = 148, rangedDefense = 98, specialAttack = 168, specialDefense = 108),
        // Dax Lo (Blue Overdrive): Drive Defender + Hovertek Sonic Rotor tactician — high Speed, Ranged ATK & balanced tactical stats.
        "overdrive_blue" to CombatStats(hp = 1010, speed = 114, accuracy = 112, attack = 145, defense = 85, rangedAttack = 158, rangedDefense = 92, specialAttack = 150, specialDefense = 98),
        // Jen Scotts (Time Force Pink): Chrono Sabers / V5 Vector Weapon / Vector Cycle commander — elite Speed, Ranged ATK, Accuracy & dual-weapon lethality.
        "time_force_pink" to CombatStats(hp = 980, speed = 122, accuracy = 118, attack = 158, defense = 90, rangedAttack = 164, rangedDefense = 98, specialAttack = 156, specialDefense = 102),
        // Mike Corbett (Magna Defender): Armored obsidian knight wielding transforming Magna Blaster (Sword Mode / Blaster Mode) — formidable HP, Defense & versatile Melee/Ranged strike output.
        AuricConquerorRules.MAGNA_DEFENDER_RANGER_ID to CombatStats(hp = 1120, speed = 108, accuracy = 114, attack = 172, defense = 116, rangedAttack = 164, rangedDefense = 112, specialAttack = 166, specialDefense = 110),
    )

    /**
     * Tunable ranger base stats multiplier.
     * Set to 0.5f to reduce all rangers' base 9 stats by 50% as requested.
     * REVERSAL PATH: Set RANGER_BASE_STATS_MULTIPLIER = 1.0f here to instantly revert this change.
     */
    const val RANGER_BASE_STATS_MULTIPLIER = 0.5f

    fun baseStatsFor(rangerId: String): CombatStats {
        val raw = profiles[rangerId] ?: run {
            val def = GameCatalog.getRangerOrStoryTemplate(rangerId)
            if (def != null) {
                CombatStats(
                    hp = def.baseHp,
                    speed = def.baseSpd,
                    accuracy = 100,
                    attack = def.baseAtk,
                    defense = def.baseDef,
                    rangedAttack = (def.baseAtk * 0.85f).roundToInt(),
                    rangedDefense = def.baseDef,
                    specialAttack = (def.baseAtk * 0.90f).roundToInt(),
                    specialDefense = def.baseDef,
                )
            } else {
                CombatStats(980, 100, 100, 145, 92, 130, 92, 135, 92)
            }
        }
        return CombatStats(
            hp = (raw.hp * RANGER_BASE_STATS_MULTIPLIER).roundToInt().coerceAtLeast(1),
            speed = (raw.speed * RANGER_BASE_STATS_MULTIPLIER).roundToInt().coerceAtLeast(1),
            accuracy = (raw.accuracy * RANGER_BASE_STATS_MULTIPLIER).roundToInt().coerceAtLeast(1),
            attack = (raw.attack * RANGER_BASE_STATS_MULTIPLIER).roundToInt().coerceAtLeast(1),
            defense = (raw.defense * RANGER_BASE_STATS_MULTIPLIER).roundToInt().coerceAtLeast(1),
            rangedAttack = (raw.rangedAttack * RANGER_BASE_STATS_MULTIPLIER).roundToInt().coerceAtLeast(1),
            rangedDefense = (raw.rangedDefense * RANGER_BASE_STATS_MULTIPLIER).roundToInt().coerceAtLeast(1),
            specialAttack = (raw.specialAttack * RANGER_BASE_STATS_MULTIPLIER).roundToInt().coerceAtLeast(1),
            specialDefense = (raw.specialDefense * RANGER_BASE_STATS_MULTIPLIER).roundToInt().coerceAtLeast(1),
        )
    }

    val allConfiguredRangerIds: Set<String> get() = profiles.keys
}

/**
 * Individually crafted nine-stat base profiles for all Zords, Megazords, and established Rank-100 Combinations.
 */
object ZordNineStatCatalog {

    private val profiles: Map<String, CombatStats> = mapOf(
        // Individual & Megazord Roster (19)
        "zord_dino_megazord" to CombatStats(hp = 3300, speed = 92, accuracy = 102, attack = 320, defense = 175, rangedAttack = 240, rangedDefense = 160, specialAttack = 295, specialDefense = 165),
        "zord_dragonzord" to CombatStats(hp = 3080, speed = 94, accuracy = 108, attack = 295, defense = 158, rangedAttack = 345, rangedDefense = 162, specialAttack = 330, specialDefense = 168),
        "zord_dragonzord_battle_mode" to CombatStats(hp = 3480, speed = 98, accuracy = 108, attack = 356, defense = 184, rangedAttack = 310, rangedDefense = 176, specialAttack = 342, specialDefense = 178),
        "zord_thundersaurus" to CombatStats(hp = 3420, speed = 96, accuracy = 100, attack = 340, defense = 180, rangedAttack = 250, rangedDefense = 162, specialAttack = 305, specialDefense = 158),
        "zord_delta_squad" to CombatStats(hp = 3180, speed = 98, accuracy = 114, attack = 275, defense = 170, rangedAttack = 342, rangedDefense = 178, specialAttack = 305, specialDefense = 168),
        "zord_solaris_titan" to CombatStats(hp = 3520, speed = 88, accuracy = 106, attack = 285, defense = 186, rangedAttack = 270, rangedDefense = 182, specialAttack = 352, specialDefense = 196),
        "zord_shogun_megazord" to CombatStats(hp = 3560, speed = 90, accuracy = 104, attack = 348, defense = 196, rangedAttack = 265, rangedDefense = 182, specialAttack = 335, specialDefense = 184),
        "zord_white_falcon" to CombatStats(hp = 2980, speed = 118, accuracy = 114, attack = 280, defense = 148, rangedAttack = 348, rangedDefense = 158, specialAttack = 335, specialDefense = 164),
        "zord_turbo_red_lightning" to CombatStats(hp = 2950, speed = 118, accuracy = 108, attack = 328, defense = 154, rangedAttack = 295, rangedDefense = 152, specialAttack = 285, specialDefense = 148),
        "zord_turbo_mountain_blaster" to CombatStats(hp = 3240, speed = 96, accuracy = 102, attack = 322, defense = 178, rangedAttack = 295, rangedDefense = 172, specialAttack = 270, specialDefense = 160),
        "zord_turbo_desert_thunder" to CombatStats(hp = 3480, speed = 86, accuracy = 98, attack = 315, defense = 194, rangedAttack = 322, rangedDefense = 192, specialAttack = 280, specialDefense = 176),
        "zord_turbo_dune_star" to CombatStats(hp = 3040, speed = 114, accuracy = 108, attack = 324, defense = 158, rangedAttack = 305, rangedDefense = 158, specialAttack = 285, specialDefense = 154),
        "zord_turbo_wind_chaser" to CombatStats(hp = 2920, speed = 116, accuracy = 116, attack = 268, defense = 150, rangedAttack = 344, rangedDefense = 164, specialAttack = 295, specialDefense = 158),
        "zord_turbo_megazord" to CombatStats(hp = 3620, speed = 104, accuracy = 108, attack = 358, defense = 190, rangedAttack = 318, rangedDefense = 184, specialAttack = 338, specialDefense = 178),
        // Blue Centurion's transformable single-pilot Zord (Expedition exclusive)
        "zord_robo_racer" to CombatStats(hp = 3340, speed = 104, accuracy = 114, attack = 318, defense = 186, rangedAttack = 348, rangedDefense = 190, specialAttack = 304, specialDefense = 174),
        // Ninja Storm Thunder Beetle Zords
        "zord_crimson_beetle" to CombatStats(hp = 3260, speed = 106, accuracy = 106, attack = 358, defense = 172, rangedAttack = 328, rangedDefense = 168, specialAttack = 312, specialDefense = 162),
        "zord_navy_beetle" to CombatStats(hp = 3460, speed = 94, accuracy = 104, attack = 326, defense = 192, rangedAttack = 344, rangedDefense = 190, specialAttack = 318, specialDefense = 178),
        // NEW: Ninja Storm Green Samurai's Individual Transformable Zord (Samurai Star Chopper <-> Battle Mode)
        "zord_samurai_star" to CombatStats(hp = 3240, speed = 112, accuracy = 112, attack = 332, defense = 172, rangedAttack = 338, rangedDefense = 176, specialAttack = 340, specialDefense = 178),
        // Auric the Conqueror (Giant Megazord-Scale Form): Ancient Tiki Guardian at Megazord scale — balanced with peer Megazords (high DEF/HP/Special ATK, deliberate ancient speed).
        "zord_auric_giant" to CombatStats(hp = 3540, speed = 88, accuracy = 106, attack = 336, defense = 194, rangedAttack = 268, rangedDefense = 186, specialAttack = 344, specialDefense = 192),
        // Ninjor Battle Mode (Giant Megazord-Scale Samurai Form): High-tempo Temple samurai striker — strong ATK/SPD/Special ATK balanced with peer Megazords.
        "zord_ninjor_battle_mode" to CombatStats(hp = 3420, speed = 96, accuracy = 108, attack = 352, defense = 186, rangedAttack = 284, rangedDefense = 182, specialAttack = 348, specialDefense = 188),
        // Torozord (Magna Defender Giant Form): Armored Taurus colossus shifting between Mega Defender, Torozord Bull, and Mounted Modes.
        AuricConquerorRules.TOROZORD_ID to CombatStats(hp = 3640, speed = 96, accuracy = 110, attack = 362, defense = 202, rangedAttack = 310, rangedDefense = 194, specialAttack = 356, specialDefense = 196),
        // Tor the Shuttle Zord (Master Kaku Exclusive Carrier Zord): Colossal tortoise bastion — supreme HP/DEF/R.DEF fortress with twin shoulder cannons.
        "zord_tor_shuttle" to CombatStats(hp = 3720, speed = 84, accuracy = 104, attack = 312, defense = 212, rangedAttack = 334, rangedDefense = 208, specialAttack = 328, specialDefense = 204),
        // Artillatron (Turbo Carrier Zord): Heavy articulated Turbo hangar carrier — high HP/DEF/Ranged gatling firepower & artillery claw.
        "zord_artillatron" to CombatStats(hp = 3780, speed = 88, accuracy = 108, attack = 326, defense = 208, rangedAttack = 352, rangedDefense = 204, specialAttack = 334, specialDefense = 198),
        // Pyramidas (Zeo Carrier Zord — Challenge Mode King Mondo Exclusive): Colossal golden Zeo carrier — apex HP/DEF/Special ATK lightning core.
        "zord_pyramidas" to CombatStats(hp = 3960, speed = 90, accuracy = 112, attack = 348, defense = 220, rangedAttack = 358, rangedDefense = 216, specialAttack = 374, specialDefense = 218),
        // Max Solarzord (Captain Mitchell Exclusive Orbital Solar Zord): Dual-mode Space Shuttle <-> Warrior Megazord — elite Speed, Ranged/Special solar beams & armored hull.
        "zord_max_solarzord" to CombatStats(hp = 3620, speed = 108, accuracy = 114, attack = 344, defense = 194, rangedAttack = 360, rangedDefense = 196, specialAttack = 356, specialDefense = 192),
        // Red Dragon Thunder Zord (Transformable Dragon Form <-> Warrior Mode): Agile flame dragon & martial Power Staff mech.
        "zord_red_dragon_thunder" to CombatStats(hp = 3560, speed = 108, accuracy = 112, attack = 342, defense = 182, rangedAttack = 318, rangedDefense = 178, specialAttack = 348, specialDefense = 184),
        // Astro Megazord (NASADA Shuttle + Astro Megaship): Dual-mode orbital flagship Megazord — crisp Speed, Ranged/Special ordnance & Astro Saber strike.
        "zord_astro_megazord" to CombatStats(hp = 3540, speed = 106, accuracy = 112, attack = 346, defense = 188, rangedAttack = 338, rangedDefense = 184, specialAttack = 344, specialDefense = 184),
        "zord_astro_megaship" to CombatStats(hp = 3580, speed = 110, accuracy = 114, attack = 334, defense = 192, rangedAttack = 356, rangedDefense = 192, specialAttack = 350, specialDefense = 190),
        // Mega Winger (Silver Space Ranger Zhane): Transformable Winged Fighter Ship <-> Warrior Megazord — blistering Speed & Winger Cannon precision.
        "zord_mega_winger" to CombatStats(hp = 3460, speed = 114, accuracy = 116, attack = 342, defense = 180, rangedAttack = 362, rangedDefense = 184, specialAttack = 354, specialDefense = 186),
        // Condor Galactabeast (Lost Galaxy Green): Agile avian Zord <-> Galactabeast — high Speed, Ranged & Special razor feather volleys.
        "zord_condor_galactazord" to CombatStats(hp = 3280, speed = 114, accuracy = 112, attack = 336, defense = 168, rangedAttack = 352, rangedDefense = 172, specialAttack = 344, specialDefense = 170),
        // Stratoforce Megazord (Five-Jet GigaWing / Phoenix Galactabeast): Supersonic cobalt-gold titan — elite Speed, Attack, Ranged & Special output.
        "zord_stratoforce_megazord" to CombatStats(hp = 3680, speed = 112, accuracy = 114, attack = 362, defense = 192, rangedAttack = 354, rangedDefense = 188, specialAttack = 364, specialDefense = 190),

        // White Tiger Megazord (MMPR White Ranger Tigerzord Warrior Mode; auto-transforms into Black Tiger Megazord when Black Saba is equipped!)
        "zord_white_tiger_megazord" to CombatStats(hp = 3560, speed = 110, accuracy = 112, attack = 362, defense = 186, rangedAttack = 312, rangedDefense = 178, specialAttack = 352, specialDefense = 182),

        // Established Rank-100 Combinations (strictly preserved — NO new unapproved combos!)
        "combo_mega_dragonzord" to CombatStats(hp = 4350, speed = 102, accuracy = 114, attack = 425, defense = 228, rangedAttack = 435, rangedDefense = 222, specialAttack = 445, specialDefense = 226),
        "combo_shogun_megafalconzord" to CombatStats(hp = 4480, speed = 110, accuracy = 116, attack = 438, defense = 236, rangedAttack = 440, rangedDefense = 230, specialAttack = 452, specialDefense = 234),
        "combo_ninja_thunder_megazord" to CombatStats(hp = 4440, speed = 108, accuracy = 112, attack = 448, defense = 232, rangedAttack = 438, rangedDefense = 228, specialAttack = 442, specialDefense = 226),
        "combo_super_zeo_megazord" to CombatStats(hp = 4680, speed = 112, accuracy = 116, attack = 460, defense = 244, rangedAttack = 456, rangedDefense = 240, specialAttack = 472, specialDefense = 244),
    )

    /** Raw pre-rebalance Zord/Megazord base stats (exposed for deterministic balance verification). */
    fun rawUnscaledBaseStatsFor(zordId: String): CombatStats {
        profiles[zordId]?.let { return it }
        val def = GameCatalog.getZord(zordId)
        if (def != null) {
            return CombatStats(
                hp = def.baseHp,
                speed = 96,
                accuracy = 104,
                attack = def.baseAtk,
                defense = def.baseDef,
                rangedAttack = (def.baseAtk * 0.92f).roundToInt(),
                rangedDefense = def.baseDef,
                specialAttack = (def.baseAtk * 0.96f).roundToInt(),
                specialDefense = def.baseDef,
            )
        }
        return CombatStats(3200, 96, 102, 320, 170, 300, 165, 310, 165)
    }

    /**
     * Authoritative Zord & Megazord base stats with the Global Rebalance -40% reduction
     * (`* 0.60`) applied EXACTLY ONCE.
     */
    fun baseStatsFor(zordId: String): CombatStats =
        StatRebalanceRules.scaleZordBaseStats(rawUnscaledBaseStatsFor(zordId))
}

/**
 * Deterministic nine-stat resolver for standard enemies, elites, bosses, and giant Kaiju bosses.
 * Rebalanced upward relative to the old four-stat values so combat requires tactical targeting
 * across Melee, Ranged, and Special/Grid defenses rather than raw stat bulldozing.
 * Strictly NEVER reads player progression or Ranger levels.
 */
object EnemyNineStatResolver {

    fun baseStatsFor(enemy: EnemyTemplate): CombatStats {
        val key = "${enemy.id.lowercase()} ${enemy.name.lowercase()}"
        val role = ArchetypeCatalog.profileForEnemy(enemy.id, enemy.name, enemy.tier).primary

        // Global enemy durability & threat calibration by tier (non-player-scaled)
        val tierHpBoost = when (enemy.tier) {
            OpponentTier.MINOR -> 1.32f
            OpponentTier.MAJOR -> 1.40f
            OpponentTier.BOSS -> 1.48f
            OpponentTier.GIANT_BOSS -> 1.42f
        }
        val tierOffBoost = when (enemy.tier) {
            OpponentTier.MINOR -> 1.24f
            OpponentTier.MAJOR -> 1.32f
            OpponentTier.BOSS -> 1.38f
            OpponentTier.GIANT_BOSS -> 1.30f
        }
        val tierDefBoost = when (enemy.tier) {
            OpponentTier.MINOR -> 1.38f
            OpponentTier.MAJOR -> 1.46f
            OpponentTier.BOSS -> 1.54f
            OpponentTier.GIANT_BOSS -> 1.44f
        }

        val baseHp = (enemy.hp * tierHpBoost).roundToInt().coerceAtLeast(240)
        val baseOff = (enemy.atk * tierOffBoost).roundToInt().coerceAtLeast(48)
        val baseDef = (enemy.def * tierDefBoost).roundToInt().coerceAtLeast(28)
        val baseSpd = enemy.spd.coerceIn(62, 138)
        val baseAcc = when (enemy.tier) {
            OpponentTier.MINOR -> 92
            OpponentTier.MAJOR -> 100
            OpponentTier.BOSS -> 106
            OpponentTier.GIANT_BOSS -> 104
        }

        val rawResolved = when {
            "quantron" in key || "krybot" in key || "blaster" in key || "sniper" in key || "cannon" in key || "gruumm" in key -> CombatStats(
                hp = baseHp,
                speed = baseSpd + 4,
                accuracy = baseAcc + 8,
                attack = (baseOff * 0.86f).roundToInt(),
                defense = (baseDef * 0.90f).roundToInt(),
                rangedAttack = (baseOff * 1.16f).roundToInt(),
                rangedDefense = (baseDef * 1.12f).roundToInt(),
                specialAttack = (baseOff * 0.98f).roundToInt(),
                specialDefense = (baseDef * 0.94f).roundToInt(),
            )
            "zedd" in key || "rita" in key || "mesogog" in key || "koragg" in key || "morticon" in key || "vile" in key || "mystic" in key -> CombatStats(
                hp = (baseHp * 1.04f).roundToInt(),
                speed = baseSpd + 2,
                accuracy = baseAcc + 6,
                attack = (baseOff * 0.92f).roundToInt(),
                defense = (baseDef * 0.94f).roundToInt(),
                rangedAttack = (baseOff * 0.98f).roundToInt(),
                rangedDefense = (baseDef * 1.00f).roundToInt(),
                specialAttack = (baseOff * 1.18f).roundToInt(),
                specialDefense = (baseDef * 1.18f).roundToInt(),
            )
            "tengu" in key || "kelzak" in key || "zeltrax" in key || "psycho" in key || "shadow" in key || "ninja" in key -> CombatStats(
                hp = (baseHp * 0.96f).roundToInt(),
                speed = baseSpd + 10,
                accuracy = baseAcc + 8,
                attack = (baseOff * 1.12f).roundToInt(),
                defense = (baseDef * 0.88f).roundToInt(),
                rangedAttack = (baseOff * 1.06f).roundToInt(),
                rangedDefense = (baseDef * 0.92f).roundToInt(),
                specialAttack = (baseOff * 1.04f).roundToInt(),
                specialDefense = (baseDef * 0.86f).roundToInt(),
            )
            role == CombatArchetype.SENTINEL -> CombatStats(
                hp = (baseHp * 1.12f).roundToInt(),
                speed = (baseSpd - 6).coerceAtLeast(60),
                accuracy = baseAcc,
                attack = (baseOff * 0.96f).roundToInt(),
                defense = (baseDef * 1.20f).roundToInt(),
                rangedAttack = (baseOff * 0.88f).roundToInt(),
                rangedDefense = (baseDef * 1.08f).roundToInt(),
                specialAttack = (baseOff * 0.92f).roundToInt(),
                specialDefense = (baseDef * 1.18f).roundToInt(),
            )
            role == CombatArchetype.ENGINEER -> CombatStats(
                hp = (baseHp * 1.14f).roundToInt(),
                speed = baseSpd,
                accuracy = baseAcc + 4,
                attack = (baseOff * 0.84f).roundToInt(),
                defense = (baseDef * 1.02f).roundToInt(),
                rangedAttack = (baseOff * 1.08f).roundToInt(),
                rangedDefense = (baseDef * 1.22f).roundToInt(),
                specialAttack = (baseOff * 1.06f).roundToInt(),
                specialDefense = (baseDef * 1.06f).roundToInt(),
            )
            else -> CombatStats(
                hp = baseHp,
                speed = baseSpd,
                accuracy = baseAcc,
                attack = (baseOff * 1.10f).roundToInt(),
                defense = (baseDef * 1.10f).roundToInt(),
                rangedAttack = (baseOff * 0.90f).roundToInt(),
                rangedDefense = (baseDef * 0.92f).roundToInt(),
                specialAttack = (baseOff * 1.00f).roundToInt(),
                specialDefense = (baseDef * 0.96f).roundToInt(),
            )
        }
        // Global Combat Rebalance: +15% independent enemy stat increase applied EXACTLY ONCE.
        return StatRebalanceRules.scaleEnemyStats(rawResolved)
    }

    fun resolve(enemy: EnemyTemplate): CombatStats = baseStatsFor(enemy)

    /** Picks the most appropriate damage category for an enemy basic strike or ability. */
    fun attackCategoryForEnemy(
        enemyId: String,
        enemyName: String,
        ability: EnemyAbilityDef? = null,
    ): DamageCategory {
        val text = "${enemyId.lowercase()} ${enemyName.lowercase()} ${ability?.name?.lowercase().orEmpty()}"
        return when {
            "beam" in text || "spell" in text || "curse" in text || "grid" in text || "nova" in text || "storm" in text ||
                "siphon" in text || "dark" in text || "orb" in text || "magic" in text || "lightning" in text -> DamageCategory.SPECIAL_GRID
            "blaster" in text || "laser" in text || "cannon" in text || "missile" in text || "volley" in text ||
                "snipe" in text || "arrow" in text || "shot" in text || "barrage" in text || "krybot" in text || "quantron" in text -> DamageCategory.RANGED
            else -> DamageCategory.MELEE
        }
    }
}
