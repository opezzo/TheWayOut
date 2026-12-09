package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import kotlin.math.roundToInt

/**
 * Zord progression materials.
 * Note: [X_A] maps directly to the existing `PlayerProfile.zordAlloys` ("XAZord Crystals")
 * balance so existing player inventories stay intact without duplicate material systems.
 */
enum class ZordMaterialId(
    val key: String,
    val code: String,
    val label: String,
    val roleSummary: String,
    val accentColor: Color,
) {
    X(
        key = "x",
        code = "X",
        label = "Zord Material X",
        roleSummary = "Precision kinetic actuators that calibrate Reactor velocity & strike force.",
        accentColor = CyberCyan,
    ),
    Y(
        key = "y",
        code = "Y",
        label = "Zord Material Y",
        roleSummary = "Reinforced plasma conduits stabilizing Zord armor plating and charge flow.",
        accentColor = DragonEmerald,
    ),
    Z(
        key = "z",
        code = "Z",
        label = "Zord Material Z",
        roleSummary = "Apex hyper-alloy cores forged in high Battle Tower floors for endgame Zord tuning.",
        accentColor = ShadowViolet,
    ),
    X_A(
        key = "x_a",
        code = "Zord Alloy",
        label = "Zord Alloy",
        roleSummary = "Universal Zord Alloys used across primary rank, chassis, and component upgrades.",
        accentColor = MorphinGold,
    ),
}

enum class ZordUpgradeKind(
    val modeKey: String,
    val label: String,
    val subtitle: String,
) {
    RANK_UP("level", "Rank Ascension", "Advance Zord Rank (1–100) using Zord Alloys & Power Coins"),
    REACTOR_OVERCLOCK("reactor", "Reactor Overclock", "Boost ATK, Speed & Reactor Charge using Cores, Material X/Y & Coins"),
    CHASSIS_ARMOR("chassis", "Chassis Reinforcement", "Harden Hull HP & DEF using Zord Alloys, Material Y/Z & Coins"),
    INFUSE_X("infuse_x", "Kinetic Calibration (X)", "Channel Material X to permanently sharpen ATK & Speed"),
    INFUSE_Y("infuse_y", "Conduit Stabilization (Y)", "Channel Material Y to bolster Hull HP & Armor Plating"),
    INFUSE_Z("infuse_z", "Apex Hyper-Alloy Surge (Z)", "Channel Material Z to amplify all core combat systems"),
}

data class ZordDetailedStatMetric(
    val key: String,
    val label: String,
    val baseValue: Int,
    val currentValue: Int,
    val unitSuffix: String = "",
    val combatExplanation: String,
    val accentColor: Color,
) {
    val deltaValue: Int get() = (currentValue - baseValue).coerceAtLeast(0)
    val deltaPercent: Int
        get() = if (baseValue > 0) ((deltaValue.toFloat() / baseValue.toFloat()) * 100f).roundToInt() else 0
}

data class ZordDetailedBreakdown(
    val zordId: String,
    val rank: Int,
    val stars: Int,
    val prestigeLevel: Int,
    val metrics: List<ZordDetailedStatMetric>,
    val reactorChargePerTurn: Int,
)

data class ZordStatDiff(
    val label: String,
    val beforeValue: Int,
    val afterValue: Int,
    val unitSuffix: String = "",
) {
    val gain: Int get() = afterValue - beforeValue
}

data class ZordUpgradePreview(
    val kind: ZordUpgradeKind,
    val available: Boolean,
    val reasonIfUnavailable: String?,
    val requiredCoins: Long,
    val requiredCores: Long,
    val requiredMaterials: Map<ZordMaterialId, Long>,
    val ownedCoins: Long,
    val ownedCores: Long,
    val ownedMaterials: Map<ZordMaterialId, Long>,
    val statDiffs: List<ZordStatDiff>,
) {
    val canAfford: Boolean
        get() = available &&
            ownedCoins >= requiredCoins &&
            ownedCores >= requiredCores &&
            requiredMaterials.all { (mat, req) -> (ownedMaterials[mat] ?: 0L) >= req }
}

object ZordMaterialCatalog {

    const val MAX_INFUSION_LEVEL = 10

    fun starterZordMaterials(): Map<String, Long> = mapOf(
        ZordMaterialId.X.key to 12L,
        ZordMaterialId.Y.key to 8L,
        ZordMaterialId.Z.key to 5L,
    )

    fun materialBalance(profile: PlayerProfile, materialId: ZordMaterialId): Long = when (materialId) {
        ZordMaterialId.X_A -> profile.zordAlloys
        else -> profile.zordMaterials[materialId.key] ?: 0L
    }

    fun infusionCount(owned: OwnedZord?, materialId: ZordMaterialId): Int {
        if (owned == null) return 0
        val key = "inf_${materialId.key}"
        return (owned.passiveRanks[key]?.toInt() ?: 0).coerceIn(0, MAX_INFUSION_LEVEL)
    }

    fun infusionBonusStats(owned: OwnedZord?): Triple<Float, Float, Float> {
        val xLvl = infusionCount(owned, ZordMaterialId.X)
        val yLvl = infusionCount(owned, ZordMaterialId.Y)
        val zLvl = infusionCount(owned, ZordMaterialId.Z)
        val hpBonus = yLvl * 0.025f + zLvl * 0.03f
        val atkBonus = xLvl * 0.025f + zLvl * 0.03f
        val defBonus = yLvl * 0.025f + zLvl * 0.03f
        return Triple(hpBonus, atkBonus, defBonus)
    }

    fun infusionSpdBonus(owned: OwnedZord?): Int =
        infusionCount(owned, ZordMaterialId.X) + infusionCount(owned, ZordMaterialId.Z)

    /**
     * Builds the full Base vs Current (+delta / +%delta) breakdown across all 6 Zord combat statistics.
     */
    fun computeDetailedBreakdown(
        def: ZordDef,
        owned: OwnedZord?,
        squadIds: List<String>,
    ): ZordDetailedBreakdown {
        val passive = ZordSynergyCatalog.evaluatePassive(def, squadIds)
        val computed = ZordSynergyCatalog.computeStats(def, owned, passive)
        val (infHp, infAtk, infDef) = infusionBonusStats(owned)
        val infSpd = infusionSpdBonus(owned)

        val finalHp = (computed.hp * (1f + infHp)).roundToInt()
        val finalAtk = (computed.atk * (1f + infAtk)).roundToInt()
        val finalDef = (computed.def * (1f + infDef)).roundToInt()
        val finalSpd = computed.spd + infSpd
        val finalPower = (finalHp * 0.12f + finalAtk * 1.25f + finalDef * 1.0f + finalSpd * 0.8f).roundToInt()

        val baseNine = ZordNineStatCatalog.baseStatsFor(def.id)
        val baseSpd = baseNine.speed
        val baseChargePerTurn = def.physicalStrike.chargeGain
        val zordPassives = ZordMasteryCatalog.evaluatePassives(def.id, owned)
        val rankChargeBonus = ((owned?.level ?: 1L).toInt() / 25) * 2
        val currentChargePerTurn = baseChargePerTurn + passive.bonusChargePerTurn + zordPassives.chargePerTurn + rankChargeBonus
        val basePower = (baseNine.hp * 0.12f + baseNine.attack * 1.25f + baseNine.defense * 1.0f + baseSpd * 0.8f).roundToInt()

        val metrics = listOf(
            ZordDetailedStatMetric(
                key = "hp",
                label = "Hull HP",
                baseValue = baseNine.hp,
                currentValue = finalHp,
                combatExplanation = "Absorbs Kaiju and Titan boss attacks during Zord Combat Phases.",
                accentColor = DragonEmerald,
            ),
            ZordDetailedStatMetric(
                key = "atk",
                label = "Strike ATK",
                baseValue = baseNine.attack,
                currentValue = finalAtk,
                combatExplanation = "Scales Physical Strike, Beam Cannon, and Megazord Finisher multipliers.",
                accentColor = RangerCrimson,
            ),
            ZordDetailedStatMetric(
                key = "def",
                label = "Armor DEF",
                baseValue = baseNine.defense,
                currentValue = finalDef,
                combatExplanation = "Reduces incoming Kaiju damage after guard and elemental mitigation.",
                accentColor = RangerBlue,
            ),
            ZordDetailedStatMetric(
                key = "spd",
                label = "Agility SPD",
                baseValue = baseSpd,
                currentValue = finalSpd,
                combatExplanation = "Determines action turn initiative and dodge response in Colossus duels.",
                accentColor = CyberCyan,
            ),
            ZordDetailedStatMetric(
                key = "charge",
                label = "Reactor Charge",
                baseValue = baseChargePerTurn,
                currentValue = currentChargePerTurn,
                unitSuffix = " /turn",
                combatExplanation = "Energy generated per Physical Strike to fire 40 CHG Beams and 100 CHG Finishers.",
                accentColor = MorphinGold,
            ),
            ZordDetailedStatMetric(
                key = "power",
                label = "Combat Power",
                baseValue = basePower,
                currentValue = finalPower,
                combatExplanation = "Composite Zord rating combining HP, ATK, DEF, SPD, Passives, and Shard Scaling.",
                accentColor = ShadowViolet,
            ),
        )

        return ZordDetailedBreakdown(
            zordId = def.id,
            rank = (owned?.level ?: 1L).toInt().coerceIn(1, ZordMasteryCatalog.MAX_ZORD_RANK),
            stars = ZordStarAndPrestigeCatalog.effectiveStars(owned),
            prestigeLevel = ZordStarAndPrestigeCatalog.effectivePrestige(owned),
            metrics = metrics,
            reactorChargePerTurn = currentChargePerTurn,
        )
    }

    /**
     * Computes exact material requirements and Before/After stat projection for any Zord upgrade path.
     */
    fun buildUpgradePreview(
        def: ZordDef,
        owned: OwnedZord?,
        profile: PlayerProfile,
        squadIds: List<String>,
        kind: ZordUpgradeKind,
    ): ZordUpgradePreview {
        val currentOwned = owned ?: OwnedZord(zordId = def.id, unlocked = false)
        val unlocked = currentOwned.unlocked
        val before = computeDetailedBreakdown(def, currentOwned, squadIds)

        val ownedMaterials = ZordMaterialId.entries.associateWith { materialBalance(profile, it) }

        if (!unlocked) {
            return ZordUpgradePreview(
                kind = kind,
                available = false,
                reasonIfUnavailable = "Assemble ${def.name} (${currentOwned.shards}/${def.unlockShards} Shards) first.",
                requiredCoins = 0L,
                requiredCores = 0L,
                requiredMaterials = emptyMap(),
                ownedCoins = profile.powerCoins,
                ownedCores = profile.upgradeCores,
                ownedMaterials = ownedMaterials,
                statDiffs = emptyList(),
            )
        }

        val rank = currentOwned.level.toInt().coerceIn(1, ZordMasteryCatalog.MAX_ZORD_RANK)
        val reactor = currentOwned.reactorTier.toInt().coerceAtLeast(1)
        val chassis = currentOwned.chassisTier.toInt().coerceAtLeast(1)

        var reqCoins = 0L
        var reqCores = 0L
        val reqMats = mutableMapOf<ZordMaterialId, Long>()
        var simulatedOwned = currentOwned
        var available = true
        var reason: String? = null

        when (kind) {
            ZordUpgradeKind.RANK_UP -> {
                val nextCost = ZordMasteryCatalog.rankUpgradeCost(rank)
                if (nextCost == null) {
                    available = false
                    reason = "Zord Rank MAX (100/100) reached!"
                } else {
                    reqCoins = nextCost.powerCoins
                    reqMats[ZordMaterialId.X_A] = nextCost.xazordCrystals
                    simulatedOwned = currentOwned.copy(level = (rank + 1).toLong())
                }
            }
            ZordUpgradeKind.REACTOR_OVERCLOCK -> {
                if (reactor >= 15) {
                    available = false
                    reason = "Reactor Tier MAX (15/15) reached!"
                } else {
                    reqCoins = reactor * 220L
                    reqCores = (2 + reactor).toLong()
                    if (reactor >= 2) reqMats[ZordMaterialId.X] = (reactor - 1).toLong()
                    if (reactor >= 4) reqMats[ZordMaterialId.Y] = (reactor - 2).toLong()
                    simulatedOwned = currentOwned.copy(reactorTier = (reactor + 1).toLong())
                }
            }
            ZordUpgradeKind.CHASSIS_ARMOR -> {
                if (chassis >= 15) {
                    available = false
                    reason = "Chassis Tier MAX (15/15) reached!"
                } else {
                    reqCoins = chassis * 220L
                    reqMats[ZordMaterialId.X_A] = (3 + chassis).toLong()
                    if (chassis >= 2) reqMats[ZordMaterialId.Y] = (chassis - 1).toLong()
                    if (chassis >= 5) reqMats[ZordMaterialId.Z] = (chassis - 3).toLong()
                    simulatedOwned = currentOwned.copy(chassisTier = (chassis + 1).toLong())
                }
            }
            ZordUpgradeKind.INFUSE_X, ZordUpgradeKind.INFUSE_Y, ZordUpgradeKind.INFUSE_Z -> {
                val matId = when (kind) {
                    ZordUpgradeKind.INFUSE_X -> ZordMaterialId.X
                    ZordUpgradeKind.INFUSE_Y -> ZordMaterialId.Y
                    else -> ZordMaterialId.Z
                }
                val currentInf = infusionCount(currentOwned, matId)
                val reqRank = if (matId == ZordMaterialId.Z) 10 else 1
                if (rank < reqRank) {
                    available = false
                    reason = "Requires Zord Rank $reqRank+ for ${matId.label} infusion."
                } else if (currentInf >= MAX_INFUSION_LEVEL) {
                    available = false
                    reason = "${matId.label} Infusion MAX ($MAX_INFUSION_LEVEL/$MAX_INFUSION_LEVEL) reached!"
                } else {
                    reqCoins = 280L + currentInf * 180L
                    reqMats[matId] = 2L + currentInf
                    if (matId == ZordMaterialId.Z) {
                        reqMats[ZordMaterialId.X_A] = 2L + currentInf / 2L
                    }
                    val nextMap = currentOwned.passiveRanks.toMutableMap()
                    nextMap["inf_${matId.key}"] = (currentInf + 1).toLong()
                    simulatedOwned = currentOwned.copy(passiveRanks = nextMap)
                }
            }
        }

        val after = computeDetailedBreakdown(def, simulatedOwned, squadIds)
        val diffs = before.metrics.zip(after.metrics).map { (b, a) ->
            ZordStatDiff(
                label = b.label,
                beforeValue = b.currentValue,
                afterValue = a.currentValue,
                unitSuffix = b.unitSuffix,
            )
        }

        return ZordUpgradePreview(
            kind = kind,
            available = available,
            reasonIfUnavailable = reason,
            requiredCoins = reqCoins,
            requiredCores = reqCores,
            requiredMaterials = reqMats,
            ownedCoins = profile.powerCoins,
            ownedCores = profile.upgradeCores,
            ownedMaterials = ownedMaterials,
            statDiffs = diffs,
        )
    }
}
