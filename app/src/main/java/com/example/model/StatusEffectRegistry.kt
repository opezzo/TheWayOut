package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.combat.ActiveStatus
import com.example.combat.CombatUnit
import com.example.ui.theme.ArcadeNeonOrange
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerPink
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.WarningAmber
import kotlin.math.max
import kotlin.math.roundToInt

enum class StatusEffectCategory(
    val label: String,
    val accentColor: Color,
) {
    BUFF("Tactical Buff", DragonEmerald),
    DOT("Damage Over Time", ArcadeNeonOrange),
    CONTROL("Turn Control", MorphinGold),
    DEBUFF("Stat & Armor Debuff", DangerRed),
    SPECIAL("Faction & Grid Affliction", ShadowViolet),
}

enum class StatusStackingRule(
    val label: String,
    val summary: String,
) {
    STACK_INTENSITY_REFRESH(
        label = "Stack Intensity + Refresh",
        summary = "Multiple applications add stacks up to the cap and refresh duration to the longest timer.",
    ),
    KEEP_STRONGEST_REFRESH(
        label = "Strongest Potency + Refresh",
        summary = "Does not multiply stacks; retains the strongest potency and refreshes duration.",
    ),
    REFRESH_DURATION(
        label = "Refresh Duration",
        summary = "Single active instance; re-applying extends duration without duplicating icons.",
    ),
    GUARDED_CONTROL(
        label = "Guarded Control",
        summary = "Single active lock; Sleep breaks immediately upon taking direct attack damage.",
    ),
}

data class StatusEffectSpec(
    val type: StatusEffectType,
    val category: StatusEffectCategory,
    val stackingRule: StatusStackingRule,
    val maxStacks: Int,
    val potencySummary: String,
    val mechanicsSummary: String,
    val counterplaySummary: String,
    val accentColor: Color,
    val isZordApplicable: Boolean = true,
)

data class TurnStartStatusResolution(
    val updatedUnit: CombatUnit,
    val dotDamage: Int,
    val energyDrained: Int,
    val skipTurn: Boolean,
    val skipReason: String?,
    val logMessages: List<String>,
)

object StatusEffectRegistry {

    private val specs: Map<StatusEffectType, StatusEffectSpec> = mapOf(
        StatusEffectType.ATK_UP to StatusEffectSpec(
            type = StatusEffectType.ATK_UP,
            category = StatusEffectCategory.BUFF,
            stackingRule = StatusStackingRule.KEEP_STRONGEST_REFRESH,
            maxStacks = 1,
            potencySummary = "+28% Outgoing Offense",
            mechanicsSummary = "Boosts melee, ranged, special, and Zord attack power for the active duration.",
            counterplaySummary = "Offset with Weaken or focus defensive Grid Shields until it expires.",
            accentColor = MorphinGold,
        ),
        StatusEffectType.DEF_UP to StatusEffectSpec(
            type = StatusEffectType.DEF_UP,
            category = StatusEffectCategory.BUFF,
            stackingRule = StatusStackingRule.KEEP_STRONGEST_REFRESH,
            maxStacks = 1,
            potencySummary = "+30% Incoming Mitigation",
            mechanicsSummary = "Hardens armor defenses against all incoming Ranger, Enemy, and Kaiju strikes.",
            counterplaySummary = "Bypass with Armor Break or armor-piercing Grid Power finishers.",
            accentColor = RangerBlue,
        ),
        StatusEffectType.SHIELD to StatusEffectSpec(
            type = StatusEffectType.SHIELD,
            category = StatusEffectCategory.BUFF,
            stackingRule = StatusStackingRule.KEEP_STRONGEST_REFRESH,
            maxStacks = 1,
            potencySummary = "-30% Direct Hit Damage",
            mechanicsSummary = "Hardlight energy screen dampens direct attack damage each hit while active.",
            counterplaySummary = "Shatter with Guard Break, Armor Break, or multi-hit Grid attacks.",
            accentColor = CyberCyan,
        ),
        StatusEffectType.EVASION_UP to StatusEffectSpec(
            type = StatusEffectType.EVASION_UP,
            category = StatusEffectCategory.BUFF,
            stackingRule = StatusStackingRule.KEEP_STRONGEST_REFRESH,
            maxStacks = 1,
            potencySummary = "+22% Dodge Chance",
            mechanicsSummary = "Raises evasion roll reliability against incoming single-target enemy strikes.",
            counterplaySummary = "Counter with high-Accuracy Marksman strikes or guaranteed AoE hits.",
            accentColor = DragonEmerald,
            isZordApplicable = false,
        ),
        StatusEffectType.BURN to StatusEffectSpec(
            type = StatusEffectType.BURN,
            category = StatusEffectCategory.DOT,
            stackingRule = StatusStackingRule.STACK_INTENSITY_REFRESH,
            maxStacks = 3,
            potencySummary = "5% Max HP / Stack at Turn Start",
            mechanicsSummary = "Thermal plasma sears the unit at the start of its turn. Stacks up to 3x and scales by resistance.",
            counterplaySummary = "Cleanse with support abilities or mitigate burst pressure with Grid Shields.",
            accentColor = ArcadeNeonOrange,
        ),
        StatusEffectType.POISON to StatusEffectSpec(
            type = StatusEffectType.POISON,
            category = StatusEffectCategory.DOT,
            stackingRule = StatusStackingRule.STACK_INTENSITY_REFRESH,
            maxStacks = 3,
            potencySummary = "6% Max HP / Stack at Turn Start",
            mechanicsSummary = "Corrosive venom eats through armor at turn start. Stacks up to 3x and scales by resistance.",
            counterplaySummary = "Purge with Cleanse skills or outpace the damage with squad healing.",
            accentColor = DragonEmerald,
        ),
        StatusEffectType.CORRUPTION to StatusEffectSpec(
            type = StatusEffectType.CORRUPTION,
            category = StatusEffectCategory.DOT,
            stackingRule = StatusStackingRule.STACK_INTENSITY_REFRESH,
            maxStacks = 2,
            potencySummary = "4% Max HP / Stack + -45% Healing",
            mechanicsSummary = "Dark shadow affliction deals turn-start DoT (up to 2x stacks) and cuts incoming healing by 45%.",
            counterplaySummary = "Cleanse Corruption before casting squad heals so recovery is not wasted.",
            accentColor = ShadowViolet,
        ),
        StatusEffectType.STUN to StatusEffectSpec(
            type = StatusEffectType.STUN,
            category = StatusEffectCategory.CONTROL,
            stackingRule = StatusStackingRule.GUARDED_CONTROL,
            maxStacks = 1,
            potencySummary = "Skips 1 Action Turn",
            mechanicsSummary = "Overloads neural/servo circuits, forcing the affected Ranger, Enemy, or Zord to lose its turn.",
            counterplaySummary = "Remove with Cleanse or absorb pressure using resilient Vanguards.",
            accentColor = RangerYellow,
        ),
        StatusEffectType.SLEEP to StatusEffectSpec(
            type = StatusEffectType.SLEEP,
            category = StatusEffectCategory.CONTROL,
            stackingRule = StatusStackingRule.GUARDED_CONTROL,
            maxStacks = 1,
            potencySummary = "Skips Turns Until Hit",
            mechanicsSummary = "Suspends combat actions until the timer expires or direct attack damage wakes the unit.",
            counterplaySummary = "Cleanse priority allies early, or avoid waking sleeping foes before setup.",
            accentColor = CyberCyan,
            isZordApplicable = false,
        ),
        StatusEffectType.ARMOR_BREAK to StatusEffectSpec(
            type = StatusEffectType.ARMOR_BREAK,
            category = StatusEffectCategory.DEBUFF,
            stackingRule = StatusStackingRule.KEEP_STRONGEST_REFRESH,
            maxStacks = 1,
            potencySummary = "-32% Effective Defense",
            mechanicsSummary = "Fractures defensive plating so physical, ranged, special, and Zord strikes hit harder.",
            counterplaySummary = "Counter with DEF Up, Shield barriers, or Cleanse.",
            accentColor = RangerCrimson,
        ),
        StatusEffectType.WEAKEN to StatusEffectSpec(
            type = StatusEffectType.WEAKEN,
            category = StatusEffectCategory.DEBUFF,
            stackingRule = StatusStackingRule.KEEP_STRONGEST_REFRESH,
            maxStacks = 1,
            potencySummary = "-22% Outgoing Offense",
            mechanicsSummary = "Dampens weapon output, lowering outgoing attack damage for both Rangers and giant units.",
            counterplaySummary = "Cleanse or offset with ATK Up before unleashing Ultimates or Finishers.",
            accentColor = WarningAmber,
        ),
        StatusEffectType.ACCURACY_DOWN to StatusEffectSpec(
            type = StatusEffectType.ACCURACY_DOWN,
            category = StatusEffectCategory.DEBUFF,
            stackingRule = StatusStackingRule.REFRESH_DURATION,
            maxStacks = 1,
            potencySummary = "-18% Hit Reliability",
            mechanicsSummary = "Scrambles targeting optics, increasing miss chance on single-target strikes.",
            counterplaySummary = "Rely on Marksman accuracy boosts, AoE Grid attacks, or Cleanse.",
            accentColor = ArcadeNeonOrange,
        ),
        StatusEffectType.ENERGY_DISRUPTION to StatusEffectSpec(
            type = StatusEffectType.ENERGY_DISRUPTION,
            category = StatusEffectCategory.DEBUFF,
            stackingRule = StatusStackingRule.REFRESH_DURATION,
            maxStacks = 1,
            potencySummary = "-45% EP / Zord EN Gain",
            mechanicsSummary = "Interferes with Morphin conduits, halving EP generation, round regen, and Zord EN charging.",
            counterplaySummary = "Use 0-cost core moves, squad EP batteries, or Cleanse.",
            accentColor = CyberCyan,
        ),
        StatusEffectType.GRID_SUPPRESSION to StatusEffectSpec(
            type = StatusEffectType.GRID_SUPPRESSION,
            category = StatusEffectCategory.SPECIAL,
            stackingRule = StatusStackingRule.REFRESH_DURATION,
            maxStacks = 1,
            potencySummary = "-50% Ult & Grid Charge",
            mechanicsSummary = "Dark faction jammer slows Morphin Grid resonance, cutting Ultimate Energy buildup.",
            counterplaySummary = "Cleanse immediately or eliminate the suppressing Elite/Boss.",
            accentColor = RangerCrimson,
            isZordApplicable = false,
        ),
        StatusEffectType.MORPH_DISRUPTION to StatusEffectSpec(
            type = StatusEffectType.MORPH_DISRUPTION,
            category = StatusEffectCategory.SPECIAL,
            stackingRule = StatusStackingRule.KEEP_STRONGEST_REFRESH,
            maxStacks = 1,
            potencySummary = "-14% Offense & -10% Crit",
            mechanicsSummary = "Destabilizes suit/reactor harmonics, lowering both outgoing potency and critical hit chance.",
            counterplaySummary = "Cleanse or stack ATK Up / team passives to overcome the interference.",
            accentColor = RangerPink,
        ),
        StatusEffectType.ENERGY_DRAIN to StatusEffectSpec(
            type = StatusEffectType.ENERGY_DRAIN,
            category = StatusEffectCategory.SPECIAL,
            stackingRule = StatusStackingRule.STACK_INTENSITY_REFRESH,
            maxStacks = 2,
            potencySummary = "Drains 12 EP/EN / Stack",
            mechanicsSummary = "Siphons 12 EP (or Zord EN) per stack at the start of the affected unit's turn.",
            counterplaySummary = "Spend energy before turn end, cleanse, or use 0-cost primary moves.",
            accentColor = ShadowViolet,
        ),
        StatusEffectType.COMBAT_LOCKDOWN to StatusEffectSpec(
            type = StatusEffectType.COMBAT_LOCKDOWN,
            category = StatusEffectCategory.SPECIAL,
            stackingRule = StatusStackingRule.REFRESH_DURATION,
            maxStacks = 1,
            potencySummary = "Seals 40+ EP High-Cost Skills",
            mechanicsSummary = "Tactically locks high-EP Ranger skills while keeping core Slot-0 and Weapon Abilities usable.",
            counterplaySummary = "Cleanse or fight through with Slot-0 strikes and Signature Weapon Abilities.",
            accentColor = DangerRed,
            isZordApplicable = false,
        ),
    )

    fun specFor(type: StatusEffectType): StatusEffectSpec = specs.getValue(type)

    fun allSpecs(): List<StatusEffectSpec> = StatusEffectType.entries.map { specFor(it) }

    fun specsByCategory(category: StatusEffectCategory): List<StatusEffectSpec> =
        allSpecs().filter { it.category == category }
}

object StatusEffectEngine {

    fun applyStatus(
        existing: List<ActiveStatus>,
        type: StatusEffectType,
        duration: Int,
        effectiveness: Float = 1.0f,
        maxStacksOverride: Int? = null,
    ): List<ActiveStatus> {
        val cleanDuration = duration.coerceAtLeast(1)
        val cleanEff = effectiveness.coerceIn(0.35f, 1.5f)
        val spec = StatusEffectRegistry.specFor(type)
        val stackCap = (maxStacksOverride ?: spec.maxStacks).coerceAtLeast(1)

        val current = existing.find { it.type == type }
        val others = existing.filterNot { it.type == type }
        if (current == null) {
            return others + ActiveStatus(
                type = type,
                turnsRemaining = cleanDuration,
                effectiveness = cleanEff,
                stacks = 1,
            )
        }

        val merged = when (spec.stackingRule) {
            StatusStackingRule.STACK_INTENSITY_REFRESH -> current.copy(
                turnsRemaining = max(current.turnsRemaining, cleanDuration),
                effectiveness = max(current.effectiveness, cleanEff),
                stacks = (current.stacks + 1).coerceAtMost(stackCap),
            )
            StatusStackingRule.KEEP_STRONGEST_REFRESH -> current.copy(
                turnsRemaining = max(current.turnsRemaining, cleanDuration),
                effectiveness = max(current.effectiveness, cleanEff),
                stacks = 1,
            )
            StatusStackingRule.REFRESH_DURATION,
            StatusStackingRule.GUARDED_CONTROL -> current.copy(
                turnsRemaining = max(current.turnsRemaining, cleanDuration),
                effectiveness = max(current.effectiveness, cleanEff),
                stacks = 1,
            )
        }
        return others + merged
    }

    /**
     * Resolves start-of-turn DoTs (Burn, Poison, Corruption), Energy Drain siphon, and Control checks (Stun/Sleep)
     * symmetrically for BOTH allies (Rangers/Zords) and enemies.
     *
     * Note: Does not decrement status durations here; callers call [decrementAtTurnEnd] once the unit
     * completes or skips its turn so durations stay 100% consistent.
     */
    fun resolveTurnStart(unit: CombatUnit): TurnStartStatusResolution {
        if (!unit.isAlive) {
            return TurnStartStatusResolution(
                updatedUnit = unit,
                dotDamage = 0,
                energyDrained = 0,
                skipTurn = false,
                skipReason = null,
                logMessages = emptyList(),
            )
        }

        var working = unit
        var totalDot = 0
        var drainedEp = 0
        val logs = mutableListOf<String>()

        val isInvulnerableEnemy = !working.isAlly && working.isBossInvulnerable
        if (isInvulnerableEnemy) {
            val hadDot = working.statuses.any {
                it.type == StatusEffectType.BURN ||
                    it.type == StatusEffectType.POISON ||
                    it.type == StatusEffectType.CORRUPTION
            }
            if (hadDot) {
                logs += "INVULNERABLE! ${working.name} blocked all status DoT damage (0 DMG)!"
            }
        } else {
            working.statuses.find { it.type == StatusEffectType.BURN }?.let { burn ->
                val minFloor = if (working.isGiant || working.isZord) 35 else 24
                val scaled = (working.maxHp * 0.05f * burn.stacks.coerceAtLeast(1) * burn.effectiveness).roundToInt()
                val dmg = max(minFloor, scaled).coerceAtMost(working.hp)
                if (dmg > 0) {
                    working = working.copy(hp = max(0, working.hp - dmg))
                    totalDot += dmg
                    val stackTag = if (burn.stacks > 1) " x${burn.stacks}" else ""
                    logs += "${working.name} took $dmg Burn$stackTag DMG!"
                }
            }

            if (working.isAlive) {
                working.statuses.find { it.type == StatusEffectType.POISON }?.let { poison ->
                    val minFloor = if (working.isGiant || working.isZord) 40 else 28
                    val scaled = (working.maxHp * 0.06f * poison.stacks.coerceAtLeast(1) * poison.effectiveness).roundToInt()
                    val dmg = max(minFloor, scaled).coerceAtMost(working.hp)
                    if (dmg > 0) {
                        working = working.copy(hp = max(0, working.hp - dmg))
                        totalDot += dmg
                        val stackTag = if (poison.stacks > 1) " x${poison.stacks}" else ""
                        logs += "${working.name} took $dmg Poison$stackTag DMG!"
                    }
                }
            }

            if (working.isAlive) {
                working.statuses.find { it.type == StatusEffectType.CORRUPTION }?.let { corrupt ->
                    val minFloor = if (working.isGiant || working.isZord) 30 else 20
                    val scaled = (working.maxHp * 0.04f * corrupt.stacks.coerceAtLeast(1) * corrupt.effectiveness).roundToInt()
                    val dmg = max(minFloor, scaled).coerceAtMost(working.hp)
                    if (dmg > 0) {
                        working = working.copy(hp = max(0, working.hp - dmg))
                        totalDot += dmg
                        val stackTag = if (corrupt.stacks > 1) " x${corrupt.stacks}" else ""
                        logs += "${working.name} suffered $dmg Corruption$stackTag DMG!"
                    }
                }
            }
        }

        if (working.isAlive && working.isAlly && working.ep > 0) {
            working.statuses.find { it.type == StatusEffectType.ENERGY_DRAIN }?.let { drain ->
                val rawDrain = (12f * drain.stacks.coerceAtLeast(1) * drain.effectiveness).roundToInt().coerceAtLeast(4)
                val actualDrain = rawDrain.coerceAtMost(working.ep)
                if (actualDrain > 0) {
                    working = working.copy(ep = working.ep - actualDrain)
                    drainedEp += actualDrain
                    val epLabel = if (working.isZord) "EN" else "EP"
                    logs += "${working.name} lost $actualDrain $epLabel to Energy Drain!"
                }
            }
        }

        val isStunned = working.isAlive && working.statuses.any { it.type == StatusEffectType.STUN }
        val isAsleep = working.isAlive && working.statuses.any { it.type == StatusEffectType.SLEEP }
        val skipTurn = isStunned || isAsleep
        val skipReason = when {
            isAsleep -> "ASLEEP"
            isStunned -> "STUNNED"
            else -> null
        }

        return TurnStartStatusResolution(
            updatedUnit = working,
            dotDamage = totalDot,
            energyDrained = drainedEp,
            skipTurn = skipTurn,
            skipReason = skipReason,
            logMessages = logs,
        )
    }

    fun wakeFromDamage(statuses: List<ActiveStatus>): List<ActiveStatus> =
        statuses.filterNot { it.type == StatusEffectType.SLEEP }

    fun decrementAtTurnEnd(statuses: List<ActiveStatus>): List<ActiveStatus> =
        statuses.map { it.copy(turnsRemaining = it.turnsRemaining - 1) }
            .filter { it.turnsRemaining > 0 }
}
