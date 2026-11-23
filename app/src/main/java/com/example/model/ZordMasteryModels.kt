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
 * Upgrade cost for advancing a Zord by 1 rank (Ranks 1..100) using XAZord Crystals (zordAlloys)
 * and Power Coins.
 */
data class ZordRankUpgradeCost(
    val targetRank: Int,
    val xazordCrystals: Long,
    val powerCoins: Long,
)

/**
 * One of the 4 unique passive abilities belonging to a specific Zord, unlocked at Ranks 25, 50, 75, and 100.
 * Excess XAZord Crystals can be invested to rank each unlocked passive from Tier 1 to Tier 5.
 */
data class ZordPassiveAbilityDef(
    val id: String,
    val zordId: String,
    val slotIndex: Int, // 0..3
    val unlockRank: Int, // 25, 50, 75, 100
    val name: String,
    val description: String,
    val accentColor: Color,
    val baseHpBonusPct: Float = 0f,
    val baseAtkBonusPct: Float = 0f,
    val baseDefBonusPct: Float = 0f,
    val baseSpdBonus: Int = 0,
    val baseChargePerTurn: Int = 0,
    val baseFinisherBonusPct: Float = 0f,
)

data class ZordPassiveTotals(
    val unlockedCount: Int,
    val totalPassiveTiers: Int,
    val hpBonusPct: Float,
    val atkBonusPct: Float,
    val defBonusPct: Float,
    val spdBonus: Int,
    val chargePerTurn: Int,
    val finisherBonusPct: Float,
    val duplicateShardBonusPct: Float = 0f,
)

enum class ZordCollectionStatus(val label: String) {
    LOCKED("LOCKED"),
    PARTIALLY_COLLECTED("COLLECTING"),
    READY_TO_ASSEMBLE("READY TO ASSEMBLE"),
    ASSEMBLED("ASSEMBLED"),
}

/**
 * Configurable continuous diminishing-returns parameters for Duplicate Zord Shard Passive Enhancement.
 * Formula: bonus = maxPassiveAmplificationPct * (duplicateShards / (duplicateShards + halfSaturationShards))
 * - Smooth, strictly increasing, diminishing marginal returns
 * - Zero discrete tiers/ranks/thresholds
 * - Never discards or converts shards into universal currency
 */
data class DuplicateShardEnhancementConfig(
    val maxPassiveAmplificationPct: Float = 0.50f,
    val halfSaturationShards: Float = 40f,
)

data class ZordShardCollectionStatus(
    val zordId: String,
    val status: ZordCollectionStatus,
    val currentShards: Long,
    val requiredShards: Int,
    val assemblyProgress: Float,
    val duplicateShards: Long,
    val duplicatePassiveBonusPct: Float,
) {
    val duplicatePassiveMultiplier: Float get() = 1f + duplicatePassiveBonusPct
}

/**
 * Compatible Rank 100 Zord Combination definition (kept strictly separate from Zord passives).
 * Only explicitly established compatible Zords can combine once all required Zords reach Rank 100.
 */
data class ZordCombinationDef(
    val id: String,
    val name: String,
    val subtitle: String,
    val requiredZordIds: List<String>,
    val requiredRank: Int = ZordMasteryCatalog.MAX_ZORD_RANK,
    val season: RangerSeason,
    val primaryColor: Color,
    val accentColor: Color,
    val role: String,
    val combinedHpMultiplier: Float,
    val combinedAtkMultiplier: Float,
    val combinedDefMultiplier: Float,
    val bonusSpd: Int,
    val bonusChargePerTurn: Int,
    val physicalStrike: ZordSkill,
    val beamCannon: ZordSkill,
    val finisher: ZordSkill,
    val loreNote: String,
)

object ZordMasteryCatalog {
    const val MAX_ZORD_RANK: Int = 100
    const val MAX_PASSIVE_TIER: Int = 5
    val PASSIVE_UNLOCK_RANKS: List<Int> = listOf(25, 50, 75, 100)
    val defaultDuplicateShardConfig = DuplicateShardEnhancementConfig()

    /**
     * Smooth continuous diminishing-returns passive amplification from duplicate matching Zord shards
     * collected after a Zord has been assembled.
     */
    fun duplicateShardPassiveBonusPct(
        duplicateShards: Long,
        config: DuplicateShardEnhancementConfig = defaultDuplicateShardConfig,
    ): Float {
        if (duplicateShards <= 0L) return 0f
        val s = duplicateShards.toFloat()
        return config.maxPassiveAmplificationPct * (s / (s + config.halfSaturationShards))
    }

    /**
     * Evaluates Universal Zord Shard Collection & Assembly state for any Zord.
     * Shards are strictly Zord-specific (non-substitutable).
     */
    fun evaluateShardCollection(
        def: ZordDef,
        owned: OwnedZord?,
        config: DuplicateShardEnhancementConfig = defaultDuplicateShardConfig,
    ): ZordShardCollectionStatus {
        val unlocked = owned?.unlocked == true
        val shards = (owned?.shards ?: 0L).coerceAtLeast(0L)
        val req = def.unlockShards.coerceAtLeast(1)
        val status = when {
            unlocked -> ZordCollectionStatus.ASSEMBLED
            shards >= req.toLong() -> ZordCollectionStatus.READY_TO_ASSEMBLE
            shards > 0L -> ZordCollectionStatus.PARTIALLY_COLLECTED
            else -> ZordCollectionStatus.LOCKED
        }
        val progress = if (unlocked) 1f else (shards.toFloat() / req.toFloat()).coerceIn(0f, 1f)
        val dupShards = if (unlocked) shards else 0L
        val dupBonus = if (unlocked) duplicateShardPassiveBonusPct(dupShards, config) else 0f
        return ZordShardCollectionStatus(
            zordId = def.id,
            status = status,
            currentShards = shards,
            requiredShards = req,
            assemblyProgress = progress,
            duplicateShards = dupShards,
            duplicatePassiveBonusPct = dupBonus,
        )
    }

    /**
     * Smooth XAZord Crystal + Power Coin upgrade curve across all 100 Zord Ranks.
     */
    fun rankUpgradeCost(currentRank: Int): ZordRankUpgradeCost? {
        if (currentRank >= MAX_ZORD_RANK) return null
        val clamped = currentRank.coerceAtLeast(1)
        val xazordCost = when {
            clamped < 25 -> 1L + (clamped / 8L)
            clamped < 50 -> 3L + ((clamped - 25) / 6L)
            clamped < 75 -> 6L + ((clamped - 50) / 5L)
            else -> 10L + ((clamped - 75) / 4L)
        }
        val coins = 110L + clamped * 45L + (clamped / 25) * 200L
        return ZordRankUpgradeCost(
            targetRank = clamped + 1,
            xazordCrystals = xazordCost,
            powerCoins = coins,
        )
    }

    /**
     * Excess XAZord Crystal cost to rank up an unlocked Zord passive ability from Tier 1..5.
     */
    fun passiveUpgradeXazordCost(currentTier: Int): Long? {
        if (currentTier >= MAX_PASSIVE_TIER) return null
        return when (currentTier.coerceAtLeast(1)) {
            1 -> 6L
            2 -> 12L
            3 -> 20L
            4 -> 32L
            else -> null
        }
    }

    fun passiveTier(owned: OwnedZord?, passiveSlot: Int): Int {
        val rank = (owned?.level ?: 1L).toInt()
        val unlockRank = PASSIVE_UNLOCK_RANKS.getOrElse(passiveSlot) { 100 }
        if (owned?.unlocked != true || rank < unlockRank) return 0
        return (owned.passiveRanks[passiveSlot.toString()]?.toInt() ?: 1).coerceIn(1, MAX_PASSIVE_TIER)
    }

    fun isPassiveUnlocked(owned: OwnedZord?, passiveSlot: Int): Boolean =
        passiveTier(owned, passiveSlot) >= 1

    /**
     * Stat progression multiplier distributed smoothly across Ranks 1..100
     * (Rank 1 = 1.00x, Rank 25 ~ 1.72x, Rank 50 ~ 2.50x, Rank 75 ~ 3.35x, Rank 100 = 4.30x).
     */
    fun rankStatScale(rank: Int): Float {
        val r = (rank.coerceIn(1, MAX_ZORD_RANK) - 1)
        return 1.0f + r * 0.028f + (r * r) * 0.000054f
    }

    /**
     * 4 unique passive abilities for each of the 5 Zords (20 distinct passives total),
     * reflecting each Zord's individual identity and unlocking at Ranks 25, 50, 75, and 100.
     */
    private val passivesByZord: Map<String, List<ZordPassiveAbilityDef>> = mapOf(
        "zord_dino_megazord" to listOf(
            ZordPassiveAbilityDef(
                id = "zp_dino_25",
                zordId = "zord_dino_megazord",
                slotIndex = 0,
                unlockRank = 25,
                name = "Mastodon Frost Plating",
                description = "Reinforces armor hull with cryogenic Mastodon shielding (+8% DEF, +6% HP per tier scaling).",
                accentColor = RangerBlue,
                baseHpBonusPct = 0.06f,
                baseDefBonusPct = 0.08f,
            ),
            ZordPassiveAbilityDef(
                id = "zp_dino_50",
                zordId = "zord_dino_megazord",
                slotIndex = 1,
                unlockRank = 50,
                name = "Tricera-Saber Twin Drive",
                description = "Synchronizes bipedal leg actuators for +5 SPD and +4 Zord Charge per turn.",
                accentColor = CyberCyan,
                baseSpdBonus = 5,
                baseChargePerTurn = 4,
            ),
            ZordPassiveAbilityDef(
                id = "zp_dino_75",
                zordId = "zord_dino_megazord",
                slotIndex = 2,
                unlockRank = 75,
                name = "Tyranno Reactor Ignition",
                description = "Channels core Morphin fire into Power Sword strikes (+10% ATK, +8% Finisher power).",
                accentColor = RangerCrimson,
                baseAtkBonusPct = 0.10f,
                baseFinisherBonusPct = 0.08f,
            ),
            ZordPassiveAbilityDef(
                id = "zp_dino_100",
                zordId = "zord_dino_megazord",
                slotIndex = 3,
                unlockRank = 100,
                name = "Ancient Five-Coin Resonance",
                description = "Peak MMPR synthesis granting +12% HP, +12% ATK, +10% DEF, and +12% Power Sword Finisher damage.",
                accentColor = MorphinGold,
                baseHpBonusPct = 0.12f,
                baseAtkBonusPct = 0.12f,
                baseDefBonusPct = 0.10f,
                baseFinisherBonusPct = 0.12f,
            ),
        ),
        "zord_dragonzord" to listOf(
            ZordPassiveAbilityDef(
                id = "zp_dragon_25",
                zordId = "zord_dragonzord",
                slotIndex = 0,
                unlockRank = 25,
                name = "Angel Grove Harbor Plating",
                description = "Sub-aquatic emerald scales absorb heavy impacts (+8% HP, +7% DEF).",
                accentColor = DragonEmerald,
                baseHpBonusPct = 0.08f,
                baseDefBonusPct = 0.07f,
            ),
            ZordPassiveAbilityDef(
                id = "zp_dragon_50",
                zordId = "zord_dragonzord",
                slotIndex = 1,
                unlockRank = 50,
                name = "Dragon Dagger Acoustic Link",
                description = "Remote flute harmonics accelerate combat response (+6 SPD, +5 Charge/turn).",
                accentColor = MorphinGold,
                baseSpdBonus = 6,
                baseChargePerTurn = 5,
            ),
            ZordPassiveAbilityDef(
                id = "zp_dragon_75",
                zordId = "zord_dragonzord",
                slotIndex = 2,
                unlockRank = 75,
                name = "Finger Missile Salvo Matrix",
                description = "Upgrades barrage telemetry for +12% ATK and +10% Finisher damage.",
                accentColor = CyberCyan,
                baseAtkBonusPct = 0.12f,
                baseFinisherBonusPct = 0.10f,
            ),
            ZordPassiveAbilityDef(
                id = "zp_dragon_100",
                zordId = "zord_dragonzord",
                slotIndex = 3,
                unlockRank = 100,
                name = "Apex Emerald Drill Overdrive",
                description = "Unlocks maximum Dragonzord fury: +15% ATK, +10% HP, +6 SPD, and +15% Finisher devastation.",
                accentColor = DragonEmerald,
                baseHpBonusPct = 0.10f,
                baseAtkBonusPct = 0.15f,
                baseSpdBonus = 6,
                baseFinisherBonusPct = 0.15f,
            ),
        ),
        "zord_thundersaurus" to listOf(
            ZordPassiveAbilityDef(
                id = "zp_thunder_25",
                zordId = "zord_thundersaurus",
                slotIndex = 0,
                unlockRank = 25,
                name = "Tricera Armored Crest",
                description = "Hardens frontal Dino Gem plating (+9% DEF, +6% HP).",
                accentColor = RangerBlue,
                baseHpBonusPct = 0.06f,
                baseDefBonusPct = 0.09f,
            ),
            ZordPassiveAbilityDef(
                id = "zp_thunder_50",
                zordId = "zord_thundersaurus",
                slotIndex = 1,
                unlockRank = 50,
                name = "Ptera Aerial Thrusters",
                description = "Boosts agility and turbine charge (+7 SPD, +4 Charge/turn).",
                accentColor = MorphinGold,
                baseSpdBonus = 7,
                baseChargePerTurn = 4,
            ),
            ZordPassiveAbilityDef(
                id = "zp_thunder_75",
                zordId = "zord_thundersaurus",
                slotIndex = 2,
                unlockRank = 75,
                name = "Dino Drill Turbo Torque",
                description = "Superheats the Tyranno Drill arm for +12% ATK and +10% Finisher output.",
                accentColor = RangerCrimson,
                baseAtkBonusPct = 0.12f,
                baseFinisherBonusPct = 0.10f,
            ),
            ZordPassiveAbilityDef(
                id = "zp_thunder_100",
                zordId = "zord_thundersaurus",
                slotIndex = 3,
                unlockRank = 100,
                name = "Triassic Apex Dino Roar",
                description = "Ignites all Dino Gems simultaneously (+14% ATK, +12% HP, +6 Charge/turn, +14% Finisher).",
                accentColor = Color(0xFFFF5400),
                baseHpBonusPct = 0.12f,
                baseAtkBonusPct = 0.14f,
                baseChargePerTurn = 6,
                baseFinisherBonusPct = 0.14f,
            ),
        ),
        "zord_delta_squad" to listOf(
            ZordPassiveAbilityDef(
                id = "zp_delta_25",
                zordId = "zord_delta_squad",
                slotIndex = 0,
                unlockRank = 25,
                name = "Delta Runner Tactical Grid",
                description = "Optimizes interceptor lock-on (+6 SPD, +7% ATK).",
                accentColor = CyberCyan,
                baseAtkBonusPct = 0.07f,
                baseSpdBonus = 6,
            ),
            ZordPassiveAbilityDef(
                id = "zp_delta_50",
                zordId = "zord_delta_squad",
                slotIndex = 1,
                unlockRank = 50,
                name = "S.P.D. Containment Shielding",
                description = "Hardlight barrier modules bolster hull durability (+10% DEF, +8% HP).",
                accentColor = RangerBlue,
                baseHpBonusPct = 0.08f,
                baseDefBonusPct = 0.10f,
            ),
            ZordPassiveAbilityDef(
                id = "zp_delta_75",
                zordId = "zord_delta_squad",
                slotIndex = 2,
                unlockRank = 75,
                name = "Rapid Judgment Capacitor",
                description = "Accelerates Judgment Blaster cycle (+6 Charge/turn, +10% ATK).",
                accentColor = MorphinGold,
                baseAtkBonusPct = 0.10f,
                baseChargePerTurn = 6,
            ),
            ZordPassiveAbilityDef(
                id = "zp_delta_100",
                zordId = "zord_delta_squad",
                slotIndex = 3,
                unlockRank = 100,
                name = "B-Squad Supreme Verdict",
                description = "Full S.P.D. authority mode (+14% ATK, +10% DEF, +8 SPD, +15% Finisher damage).",
                accentColor = CyberCyan,
                baseAtkBonusPct = 0.14f,
                baseDefBonusPct = 0.10f,
                baseSpdBonus = 8,
                baseFinisherBonusPct = 0.15f,
            ),
        ),
        "zord_solaris_titan" to listOf(
            ZordPassiveAbilityDef(
                id = "zp_solaris_25",
                zordId = "zord_solaris_titan",
                slotIndex = 0,
                unlockRank = 25,
                name = "Solar Steam Boiler Core",
                description = "Generates relentless arcane steam pressure (+10% HP, +4 Charge/turn).",
                accentColor = MorphinGold,
                baseHpBonusPct = 0.10f,
                baseChargePerTurn = 4,
            ),
            ZordPassiveAbilityDef(
                id = "zp_solaris_50",
                zordId = "zord_solaris_titan",
                slotIndex = 1,
                unlockRank = 50,
                name = "Briarwood Rune Wards",
                description = "Inscribes protective golden seals across the chassis (+12% DEF, +6% HP).",
                accentColor = ShadowViolet,
                baseHpBonusPct = 0.06f,
                baseDefBonusPct = 0.12f,
            ),
            ZordPassiveAbilityDef(
                id = "zp_solaris_75",
                zordId = "zord_solaris_titan",
                slotIndex = 2,
                unlockRank = 75,
                name = "Astral Furnace Overdrive",
                description = "Supercharges Furnace Blast output (+11% ATK, +12% Finisher potency).",
                accentColor = RangerCrimson,
                baseAtkBonusPct = 0.11f,
                baseFinisherBonusPct = 0.12f,
            ),
            ZordPassiveAbilityDef(
                id = "zp_solaris_100",
                zordId = "zord_solaris_titan",
                slotIndex = 3,
                unlockRank = 100,
                name = "Ancient Mystic Titan Ascension",
                description = "Unleashes supreme Briarwood radiance (+16% HP, +14% DEF, +12% ATK, +6 Charge/turn).",
                accentColor = MorphinGold,
                baseHpBonusPct = 0.16f,
                baseAtkBonusPct = 0.12f,
                baseDefBonusPct = 0.14f,
                baseChargePerTurn = 6,
            ),
        ),
        "zord_shogun_megazord" to listOf(
            ZordPassiveAbilityDef(
                id = "zp_shogun_25",
                zordId = "zord_shogun_megazord",
                slotIndex = 0,
                unlockRank = 25,
                name = "Aquitar Clan Fortress Armor",
                description = "Interlocking five-clan samurai plates fortify hull resilience (+9% DEF, +8% HP).",
                accentColor = CyberCyan,
                baseHpBonusPct = 0.08f,
                baseDefBonusPct = 0.09f,
            ),
            ZordPassiveAbilityDef(
                id = "zp_shogun_50",
                zordId = "zord_shogun_megazord",
                slotIndex = 1,
                unlockRank = 50,
                name = "Five-Shogunzord Synchronizer",
                description = "Harmonizes Aquitian piloting telemetry for +6 SPD and +5 Charge per turn.",
                accentColor = MorphinGold,
                baseSpdBonus = 6,
                baseChargePerTurn = 5,
            ),
            ZordPassiveAbilityDef(
                id = "zp_shogun_75",
                zordId = "zord_shogun_megazord",
                slotIndex = 2,
                unlockRank = 75,
                name = "Shogun Fire Saber Ignition",
                description = "Superheats the legendary Fire Saber blade (+12% ATK, +12% Finisher potency).",
                accentColor = RangerCrimson,
                baseAtkBonusPct = 0.12f,
                baseFinisherBonusPct = 0.12f,
            ),
            ZordPassiveAbilityDef(
                id = "zp_shogun_100",
                zordId = "zord_shogun_megazord",
                slotIndex = 3,
                unlockRank = 100,
                name = "Grand Shogun Celestial Dominion",
                description = "Peak ancient samurai power (+14% HP, +14% ATK, +12% DEF, +15% Fire Saber Finisher).",
                accentColor = MorphinGold,
                baseHpBonusPct = 0.14f,
                baseAtkBonusPct = 0.14f,
                baseDefBonusPct = 0.12f,
                baseFinisherBonusPct = 0.15f,
            ),
        ),
    )

    fun passivesFor(zordId: String): List<ZordPassiveAbilityDef> =
        passivesByZord[zordId] ?: passivesByZord.getValue("zord_dino_megazord")

    /**
     * Evaluates cumulative stat bonuses from all unlocked Zord Passives, their excess XAZord Crystal tier ranks
     * (Tier 1 = 1.00x .. Tier 5 = 2.00x), and continuous Duplicate Matching Zord Shard Passive Enhancement.
     */
    fun evaluatePassives(zordId: String, owned: OwnedZord?): ZordPassiveTotals {
        if (owned == null || !owned.unlocked) {
            return ZordPassiveTotals(0, 0, 0f, 0f, 0f, 0, 0, 0f, 0f)
        }
        val passives = passivesFor(zordId)
        val duplicateShardBonusPct = duplicateShardPassiveBonusPct(owned.shards)
        val duplicateShardMult = 1f + duplicateShardBonusPct

        var unlockedCount = 0
        var totalTiers = 0
        var hpPct = 0f
        var atkPct = 0f
        var defPct = 0f
        var spd = 0
        var charge = 0
        var finisherPct = 0f

        passives.forEach { def ->
            val tier = passiveTier(owned, def.slotIndex)
            if (tier >= 1) {
                unlockedCount += 1
                totalTiers += tier
                val mult = (1.0f + (tier - 1) * 0.25f) * duplicateShardMult
                hpPct += def.baseHpBonusPct * mult
                atkPct += def.baseAtkBonusPct * mult
                defPct += def.baseDefBonusPct * mult
                spd += (def.baseSpdBonus * mult).roundToInt()
                charge += (def.baseChargePerTurn * mult).roundToInt()
                finisherPct += def.baseFinisherBonusPct * mult
            }
        }
        return ZordPassiveTotals(
            unlockedCount = unlockedCount,
            totalPassiveTiers = totalTiers,
            hpBonusPct = hpPct,
            atkBonusPct = atkPct,
            defBonusPct = defPct,
            spdBonus = spd,
            chargePerTurn = charge,
            finisherBonusPct = finisherPct,
            duplicateShardBonusPct = duplicateShardBonusPct,
        )
    }
}

/**
 * Strictly curated Rank 100 Zord Combination Catalog.
 * Keeps individual Zord progression intact and enforces established Zord compatibility
 * (non-compatible Zords CANNOT combine).
 */
object ZordCombinationCatalog {

    val allCombinations: List<ZordCombinationDef> = listOf(
        ZordCombinationDef(
            id = "combo_mega_dragonzord",
            name = "Mega Dragonzord",
            subtitle = "Dino Megazord + Dragonzord • Rank 100 Combined Form",
            requiredZordIds = listOf("zord_dino_megazord", "zord_dragonzord"),
            requiredRank = ZordMasteryCatalog.MAX_ZORD_RANK,
            season = RangerSeason.MMPR,
            primaryColor = DragonEmerald,
            accentColor = MorphinGold,
            role = "Combined MMPR Titan",
            combinedHpMultiplier = 1.32f,
            combinedAtkMultiplier = 1.35f,
            combinedDefMultiplier = 1.30f,
            bonusSpd = 12,
            bonusChargePerTurn = 8,
            physicalStrike = ZordSkill(
                name = "Dragon-Tyranno Titan Cleave",
                type = ZordAttackType.PHYSICAL_STRIKE,
                chargeCost = 0,
                chargeGain = 26,
                multiplier = 1.28f,
                description = "Armored twin-titan fist and tail impact (+26 Charge).",
            ),
            beamCannon = ZordSkill(
                name = "Dragon Chest & Mastodon Surge",
                type = ZordAttackType.BEAM_CANNON,
                chargeCost = 40,
                chargeGain = 0,
                multiplier = 1.95f,
                breaksGuard = true,
                description = "Combined shoulder cannons shatter enemy armor and guard.",
            ),
            finisher = ZordSkill(
                name = "Mega Dragonzord Energy Sphere!",
                type = ZordAttackType.MEGAZORD_FINISHER,
                chargeCost = 100,
                chargeGain = 0,
                multiplier = 3.35f,
                breaksGuard = true,
                inflictsBurn = true,
                description = "Channels six Power Coins into a catastrophic emerald-gold plasma sphere.",
            ),
            loreNote = "Established MMPR combination: Dragonzord locks onto the Dino Megazord shoulders once both Zords achieve Rank 100.",
        ),
    )

    fun getCombination(id: String): ZordCombinationDef? = allCombinations.find { it.id == id }

    /**
     * Checks whether two Zord IDs form a canonically compatible combination pair.
     */
    fun isCompatiblePair(zordAId: String, zordBId: String): Boolean {
        if (zordAId == zordBId) return false
        return allCombinations.any { combo ->
            zordAId in combo.requiredZordIds && zordBId in combo.requiredZordIds
        }
    }

    /**
     * Returns combinations that involve [zordId], or empty if that Zord has no compatible partner.
     */
    fun combinationsInvolving(zordId: String): List<ZordCombinationDef> =
        allCombinations.filter { zordId in it.requiredZordIds }

    /**
     * True only when ALL participating compatible Zords are unlocked and have reached Rank 100.
     */
    fun isCombinationEligible(combo: ZordCombinationDef, ownedZords: List<OwnedZord>): Boolean {
        val byId = ownedZords.associateBy { it.zordId }
        return combo.requiredZordIds.all { reqId ->
            val owned = byId[reqId]
            owned != null && owned.unlocked && owned.level >= combo.requiredRank.toLong()
        }
    }

    fun eligibleCombinations(ownedZords: List<OwnedZord>): List<ZordCombinationDef> =
        allCombinations.filter { isCombinationEligible(it, ownedZords) }

    /**
     * Converts an eligible [ZordCombinationDef] into a deployable [ZordDef] and merged [ZordComputedStats]
     * without mutating or replacing either participating Zord's individual progression.
     */
    fun buildCombinedStats(
        combo: ZordCombinationDef,
        ownedZords: List<OwnedZord>,
        squadIds: List<String>,
    ): Pair<ZordDef, ZordComputedStats> {
        val componentStats = combo.requiredZordIds.mapNotNull { id ->
            val def = GameCatalog.getZord(id) ?: return@mapNotNull null
            val owned = ownedZords.find { it.zordId == id }
            val cockpit = ZordSynergyCatalog.evaluatePassive(def, squadIds)
            ZordSynergyCatalog.computeStats(def, owned, cockpit)
        }
        val avgHp = if (componentStats.isNotEmpty()) componentStats.map { it.hp }.average().roundToInt() else 5200
        val avgAtk = if (componentStats.isNotEmpty()) componentStats.map { it.atk }.average().roundToInt() else 700
        val avgDef = if (componentStats.isNotEmpty()) componentStats.map { it.def }.average().roundToInt() else 340
        val maxSpd = componentStats.maxOfOrNull { it.spd } ?: 95

        val finalHp = (avgHp * combo.combinedHpMultiplier).roundToInt()
        val finalAtk = (avgAtk * combo.combinedAtkMultiplier).roundToInt()
        val finalDef = (avgDef * combo.combinedDefMultiplier).roundToInt()
        val finalSpd = maxSpd + combo.bonusSpd
        val finalPower = (finalHp * 0.12f + finalAtk * 1.25f + finalDef * 1.0f + finalSpd * 0.8f).roundToInt()

        val syntheticDef = ZordDef(
            id = combo.id,
            name = combo.name,
            season = combo.season,
            color = combo.primaryColor,
            accentColor = combo.accentColor,
            role = combo.role,
            baseHp = finalHp,
            baseAtk = finalAtk,
            baseDef = finalDef,
            unlockShards = 0,
            physicalStrike = combo.physicalStrike,
            beamCannon = combo.beamCannon,
            finisher = combo.finisher,
        )
        return syntheticDef to ZordComputedStats(
            hp = finalHp,
            atk = finalAtk,
            def = finalDef,
            spd = finalSpd,
            power = finalPower,
        )
    }
}
