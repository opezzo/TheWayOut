package com.example.combat

import com.example.model.CarrierFormationBonusDef
import com.example.model.CarrierZordCatalog
import com.example.model.CarrierZordMode
import com.example.model.CarrierZordSpec
import kotlin.math.roundToInt

/**
 * Pure runtime battle engine helpers for the Carrier Zord system:
 * - Predefined temporary formation bonus application (strictly ONCE per unit, never double-stacked,
 *   never mutates saved base stats, persists for the rest of battle even after retreat).
 * - Separate Carrier Deployment Meter charging.
 * - Max Carrier deployment, retreat, defeat cleanup, and Carrier-Assisted Ultimate eligibility.
 */
object CarrierBattleEngine {

    const val MAX_CARRIER_EMPTY_FORM_ID = "max_carrier_empty"
    const val TOR_MAX_CARRIER_BLACK_TIGER_FORM_ID = "max_carrier_black_tiger"

    fun resolveLoadedMaxCarrierFormId(
        carrierZordId: String,
        blackTigerCarried: Boolean = false,
    ): String = when {
        carrierZordId == CarrierZordCatalog.TOR_ID && blackTigerCarried -> TOR_MAX_CARRIER_BLACK_TIGER_FORM_ID
        else -> CarrierZordMode.MAX_CARRIER.formId
    }

    /**
     * Applies a predefined [CarrierFormationBonusDef] as a temporary battle effect strictly ONCE.
     * Calling this again on a unit whose [CombatUnit.carrierFormationBonusApplied] is already true
     * returns the unit unchanged so switching or retreating can NEVER double-stack formation bonuses.
     */
    fun applyFormationBonusOnce(
        unit: CombatUnit,
        bonus: CarrierFormationBonusDef,
    ): CombatUnit {
        if (unit.carrierFormationBonusApplied) return unit
        val nextMaxHp = (unit.maxHp * (1f + bonus.hpBonusPct)).roundToInt().coerceAtLeast(unit.maxHp)
        val hpDelta = (nextMaxHp - unit.maxHp).coerceAtLeast(0)
        val nextHp = (unit.hp + hpDelta).coerceIn(1, nextMaxHp)
        val nextAtk = (unit.atk * (1f + bonus.atkBonusPct)).roundToInt().coerceAtLeast(unit.atk)
        val nextRangedAtk = (unit.rangedAtk * (1f + bonus.atkBonusPct)).roundToInt().coerceAtLeast(unit.rangedAtk)
        val nextSpecialAtk = (unit.specialAtk * (1f + bonus.atkBonusPct)).roundToInt().coerceAtLeast(unit.specialAtk)
        val nextDef = (unit.def * (1f + bonus.defBonusPct)).roundToInt().coerceAtLeast(unit.def)
        val nextRangedDef = (unit.rangedDef * (1f + bonus.defBonusPct)).roundToInt().coerceAtLeast(unit.rangedDef)
        val nextSpecialDef = (unit.specialDef * (1f + bonus.defBonusPct)).roundToInt().coerceAtLeast(unit.specialDef)
        val nextSpd = (unit.spd + bonus.spdBonus).coerceAtLeast(unit.spd)
        val nextDr = (unit.incomingDamageReductionPct + bonus.damageReductionPct).coerceIn(0f, 0.60f)
        return unit.copy(
            hp = nextHp,
            maxHp = nextMaxHp,
            atk = nextAtk,
            rangedAtk = nextRangedAtk,
            specialAtk = nextSpecialAtk,
            def = nextDef,
            rangedDef = nextRangedDef,
            specialDef = nextSpecialDef,
            spd = nextSpd,
            incomingDamageReductionPct = nextDr,
            carrierFormationBonusApplied = true,
            carrierFormationBonusTitle = bonus.title,
        )
    }

    /**
     * Charges a configured Carrier's separate Deployment Meter when it takes actions before deploying.
     */
    fun chargeCarrierMeter(
        unit: CombatUnit,
        isSignatureOrFinisher: Boolean,
    ): CombatUnit {
        if (!unit.isAlive || !unit.isCarrierZord || !unit.carrierHasCompleteFormation) return unit
        if (unit.carrierDeployedChildUnitId != null) return unit
        val spec = CarrierZordCatalog.specFor(unit.id) ?: return unit
        val gain = if (isSignatureOrFinisher) {
            spec.meterChargePerCarrierSignature
        } else {
            spec.meterChargePerCarrierAction
        }
        val nextMeter = (unit.carrierDeploymentMeter + gain).coerceIn(0, spec.maxCarrierMeter)
        return unit.copy(carrierDeploymentMeter = nextMeter)
    }

    fun canDeployFromCarrier(unit: CombatUnit): Boolean {
        if (!unit.isAlive || !unit.isCarrierZord || !unit.carrierHasCompleteFormation) return false
        if (unit.carrierDeployedChildUnitId != null) return false
        if (unit.carrierDeployableZordId.isNullOrBlank()) return false
        val spec = CarrierZordCatalog.specFor(unit.id) ?: return false
        return unit.carrierDeploymentMeter >= spec.maxCarrierMeter
    }

    fun canRetreatDeployedZord(
        allies: List<CombatUnit>,
        unit: CombatUnit,
    ): Boolean {
        if (!unit.isAlive || !unit.carrierRetreatAvailable) return false
        val parentId = unit.deployedFromCarrierId ?: return false
        return allies.any { it.id == parentId && it.isAlive }
    }

    /**
     * Returns the living (Carrier, DeployedChild, Spec) trio if the given [activeUnit] participates
     * in an active Carrier + Deployed Zord pairing on the battlefield.
     */
    fun activeCarrierUltContext(
        allies: List<CombatUnit>,
        activeUnit: CombatUnit?,
    ): Triple<CombatUnit, CombatUnit, CarrierZordSpec>? {
        if (activeUnit == null || !activeUnit.isAlive) return null
        val carrier = when {
            activeUnit.isCarrierZord && activeUnit.carrierDeployedChildUnitId != null -> activeUnit
            activeUnit.deployedFromCarrierId != null -> allies.firstOrNull {
                it.id == activeUnit.deployedFromCarrierId && it.isAlive
            }
            else -> null
        } ?: return null
        val childId = carrier.carrierDeployedChildUnitId ?: return null
        val child = allies.firstOrNull { it.id == childId && it.isAlive } ?: return null
        val spec = CarrierZordCatalog.specFor(carrier.id) ?: return null
        return Triple(carrier, child, spec)
    }

    fun canExecuteCarrierAssistedUltimate(
        allies: List<CombatUnit>,
        activeUnit: CombatUnit?,
    ): Boolean {
        val ctx = activeCarrierUltContext(allies, activeUnit) ?: return false
        val unit = activeUnit ?: return false
        return unit.ep >= ctx.third.carrierAssistedUltimate.energyCost
    }

    /**
     * Reconciles parent/child Carrier links after any unit in [allies] takes fatal damage:
     * - If a deployed child Zord falls, clears [CombatUnit.carrierDeployedChildUnitId] on its Carrier
     *   while leaving the Carrier alive with its predefined formation bonus intact.
     * - If a Carrier falls while its deployed child Zord is still alive, disables retreat cleanly on
     *   the surviving child Zord so combat continues without dead-end buttons or crashes.
     */
    fun reconcileAfterDefeat(allies: List<CombatUnit>): List<CombatUnit> {
        val deadChildParentIds = allies
            .filter { !it.isAlive && it.deployedFromCarrierId != null }
            .mapNotNull { it.deployedFromCarrierId }
            .toSet()
        val deadCarrierIds = allies
            .filter { !it.isAlive && it.isCarrierZord }
            .map { it.id }
            .toSet()

        if (deadChildParentIds.isEmpty() && deadCarrierIds.isEmpty()) return allies.toList()
        return allies.map { unit ->
            when {
                unit.isCarrierZord && unit.id in deadChildParentIds -> unit.copy(
                    carrierDeployedChildUnitId = null,
                    zordFormId = MAX_CARRIER_EMPTY_FORM_ID,
                )
                unit.deployedFromCarrierId != null && unit.deployedFromCarrierId in deadCarrierIds -> unit.copy(
                    carrierRetreatAvailable = false,
                )
                else -> unit
            }
        }
    }
}
