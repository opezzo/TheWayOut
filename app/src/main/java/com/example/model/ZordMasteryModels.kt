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
    val duplicateShards: Long = 0L,
    val shardBoostPct: Int = 0,
)

enum class ZordCollectionStatus(val label: String) {
    LOCKED("LOCKED"),
    PARTIALLY_COLLECTED("COLLECTING"),
    READY_TO_ASSEMBLE("READY TO ASSEMBLE"),
    ASSEMBLED("ASSEMBLED"),
}

enum class ZordCollectionCategory(val label: String, val subtitle: String) {
    ZORD("ZORDS", "Individual combat Zords & companion titans"),
    MEGAZORD("MEGAZORDS", "Multi-Zord Megazords & Rank-100 Combined Forms");

    val title: String get() = label
}

object ZordCollectionCatalog {
    private val zordCategoryIds: Set<String> = setOf(
        "zord_dragonzord",
        "zord_white_falcon",
        "zord_turbo_red_lightning",
        "zord_turbo_mountain_blaster",
        "zord_turbo_desert_thunder",
        "zord_turbo_dune_star",
        "zord_turbo_wind_chaser",
        "zord_robo_racer",
        "zord_crimson_beetle",
        "zord_navy_beetle",
        "zord_samurai_star",
        "zord_red_dragon_thunder",
        "zord_condor_galactazord",
        "zord_super_zeo_1",
        "zord_super_zeo_2",
        "zord_super_zeo_3",
        "zord_super_zeo_4",
        "zord_super_zeo_5",
    )

    fun categoryFor(zordId: String): ZordCollectionCategory =
        if (zordId in zordCategoryIds) ZordCollectionCategory.ZORD else ZordCollectionCategory.MEGAZORD

    fun individualZords(): List<ZordDef> =
        GameCatalog.zords.filter { categoryFor(it.id) == ZordCollectionCategory.ZORD }

    fun megazords(): List<ZordDef> =
        GameCatalog.zords.filter { categoryFor(it.id) == ZordCollectionCategory.MEGAZORD }
}

data class ZordShardCollectionStatus(
    val zordId: String,
    val status: ZordCollectionStatus,
    val currentShards: Long,
    val requiredShards: Int,
    val assemblyProgress: Float,
)

data class ZordStarTierCost(
    val fromStars: Int,
    val toStars: Int,
    val requiredShards: Long,
    val requiredCoins: Long,
) {
    val targetStar: Int get() = toStars
    val shardsRequired: Long get() = requiredShards
    val powerCoins: Long get() = requiredCoins
}

data class ZordStarPrestigeBonuses(
    val stars: Int,
    val prestigeLevel: Int,
    val hpBonusPct: Float,
    val atkBonusPct: Float,
    val defBonusPct: Float,
    val spdBonus: Int,
    val starColor: Color,
    val badgeColor: Color,
) {
    val hpMultiplier: Float get() = 1f + hpBonusPct
    val atkMultiplier: Float get() = 1f + atkBonusPct
    val defMultiplier: Float get() = 1f + defBonusPct
    val totalHpMultiplier: Float get() = hpMultiplier
    val totalAtkMultiplier: Float get() = atkMultiplier
    val totalDefMultiplier: Float get() = defMultiplier
    val totalFlatSpdBonus: Int get() = spdBonus
}

object ZordStarAndPrestigeCatalog {
    const val MIN_STARS: Int = 1
    const val MAX_STARS: Int = 5
    const val MAX_ZORD_STARS: Int = MAX_STARS
    const val PRESTIGE_COIN_COST_BASE: Long = 1500L

    private val tierCosts: List<ZordStarTierCost> = listOf(
        ZordStarTierCost(fromStars = 1, toStars = 2, requiredShards = 15L, requiredCoins = 450L),
        ZordStarTierCost(fromStars = 2, toStars = 3, requiredShards = 25L, requiredCoins = 850L),
        ZordStarTierCost(fromStars = 3, toStars = 4, requiredShards = 40L, requiredCoins = 1400L),
        ZordStarTierCost(fromStars = 4, toStars = 5, requiredShards = 60L, requiredCoins = 2200L),
    )

    fun effectiveStars(owned: OwnedZord?): Int =
        (owned?.stars ?: 1L).toInt().coerceIn(MIN_STARS, MAX_STARS)

    fun effectivePrestige(owned: OwnedZord?): Int =
        (owned?.prestigeLevel ?: 0L).toInt().coerceAtLeast(0)

    fun starUpgradeCost(currentStars: Int): ZordStarTierCost? =
        tierCosts.find { it.fromStars == currentStars.coerceIn(MIN_STARS, MAX_STARS) }

    fun nextStarUpgradeCost(owned: OwnedZord?): ZordStarTierCost? {
        if (owned == null || !owned.unlocked) return null
        val current = effectiveStars(owned)
        if (current >= MAX_STARS) return null
        return tierCosts.find { it.fromStars == current }
    }

    fun canUpgradeStar(owned: OwnedZord?, powerCoins: Long = Long.MAX_VALUE): Boolean {
        val cost = nextStarUpgradeCost(owned) ?: return false
        return (owned?.shards ?: 0L) >= cost.requiredShards && powerCoins >= cost.requiredCoins
    }

    fun prestigeCoinCost(prestigeLevel: Int): Long =
        PRESTIGE_COIN_COST_BASE + prestigeLevel.coerceAtLeast(0) * 750L

    fun prestigeCostCoins(owned: OwnedZord?): Long {
        val prestige = effectivePrestige(owned)
        return prestigeCoinCost(prestige)
    }

    fun canPrestige(owned: OwnedZord?, powerCoins: Long = Long.MAX_VALUE): Boolean {
        if (owned == null || !owned.unlocked) return false
        if (effectiveStars(owned) < MAX_STARS) return false
        return powerCoins >= prestigeCostCoins(owned)
    }

    fun starColorForPrestige(prestigeLevel: Int): Color = when {
        prestigeLevel <= 0 -> Color.White
        prestigeLevel == 1 -> CyberCyan
        prestigeLevel == 2 -> MorphinGold
        prestigeLevel == 3 -> ShadowViolet
        prestigeLevel == 4 -> RangerCrimson
        else -> DragonEmerald
    }

    fun badgeColorForPrestige(prestigeLevel: Int): Color = when {
        prestigeLevel <= 0 -> Color(0xFF94A3B8)
        prestigeLevel == 1 -> CyberCyan
        prestigeLevel == 2 -> MorphinGold
        prestigeLevel == 3 -> Color(0xFFC084FC)
        prestigeLevel == 4 -> Color(0xFFFF6B6B)
        else -> DragonEmerald
    }

    fun prestigeBadgeText(prestigeLevel: Int): String = when {
        prestigeLevel <= 0 -> "P0"
        else -> "P$prestigeLevel"
    }

    fun prestigeTierTitle(prestigeLevel: Int): String = when {
        prestigeLevel <= 0 -> "Base"
        else -> "P$prestigeLevel"
    }

    /**
     * Computes archetype-weighted 5-Star & Prestige combat bonuses for any Zord.
     * - Stars (1..5): +7% per star step (base scaling), weighted by [ArchetypeCatalog.profileForZord].
     * - Prestige (0..N): Permanent +18% base scaling per Prestige level, persisting cleanly across star resets.
     */
    fun evaluateBonuses(zordId: String, owned: OwnedZord?): ZordStarPrestigeBonuses {
        val stars = effectiveStars(owned)
        val prestige = effectivePrestige(owned)
        val profile = ArchetypeCatalog.profileForZord(zordId)
        val primary = profile.primary
        val secondary = profile.secondary

        fun weightFor(archetype: CombatArchetype): Triple<Float, Float, Float> = when (archetype) {
            CombatArchetype.VANGUARD -> Triple(1.10f, 1.22f, 1.05f)     // HP, ATK, DEF weights
            CombatArchetype.MARKSMAN -> Triple(0.90f, 1.28f, 0.90f)
            CombatArchetype.CONDUIT -> Triple(1.05f, 1.20f, 1.00f)
            CombatArchetype.INFILTRATOR -> Triple(0.92f, 1.20f, 0.92f)
            CombatArchetype.SENTINEL -> Triple(1.18f, 0.96f, 1.32f)
            CombatArchetype.ENGINEER -> Triple(1.28f, 0.95f, 1.20f)
        }

        val (pHp, pAtk, pDef) = weightFor(primary)
        val (sHp, sAtk, sDef) = if (secondary != null) weightFor(secondary) else Triple(pHp, pAtk, pDef)
        val wHp = pHp * 0.55f + sHp * 0.45f
        val wAtk = pAtk * 0.55f + sAtk * 0.45f
        val wDef = pDef * 0.55f + sDef * 0.45f

        val starStep = (stars - 1).coerceAtLeast(0)
        val baseStarPct = starStep * 0.07f
        val basePrestigePct = prestige * 0.18f
        val totalBasePct = baseStarPct + basePrestigePct

        val spdFromStars = when (primary) {
            CombatArchetype.INFILTRATOR -> starStep * 3 + prestige * 6
            CombatArchetype.MARKSMAN -> starStep * 2 + prestige * 5
            CombatArchetype.CONDUIT -> starStep * 2 + prestige * 4
            CombatArchetype.VANGUARD -> starStep * 1 + prestige * 3
            CombatArchetype.SENTINEL -> starStep * 1 + prestige * 2
            CombatArchetype.ENGINEER -> starStep * 1 + prestige * 3
        }

        return ZordStarPrestigeBonuses(
            stars = stars,
            prestigeLevel = prestige,
            hpBonusPct = totalBasePct * wHp,
            atkBonusPct = totalBasePct * wAtk,
            defBonusPct = totalBasePct * wDef,
            spdBonus = spdFromStars,
            starColor = starColorForPrestige(prestige),
            badgeColor = badgeColorForPrestige(prestige),
        )
    }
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

    /**
     * Evaluates Zord Shard Collection & Assembly state for any Zord.
     * Shards are strictly Zord-specific (non-substitutable) and are used to assemble or Star-Up Zords.
     */
    fun evaluateShardCollection(
        def: ZordDef,
        owned: OwnedZord?,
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
        return ZordShardCollectionStatus(
            zordId = def.id,
            status = status,
            currentShards = shards,
            requiredShards = req,
            assemblyProgress = progress,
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
        "zord_dragonzord_battle_mode" to listOf(
            ZordPassiveAbilityDef(
                id = "zp_dzbm_25",
                zordId = "zord_dragonzord_battle_mode",
                slotIndex = 0,
                unlockRank = 25,
                name = "Four-Zord Battle Formation",
                description = "Dragonzord locks with Mastodon, Triceratops & Sabertooth Tiger (+10% HP, +9% DEF).",
                accentColor = DragonEmerald,
                baseHpBonusPct = 0.10f,
                baseDefBonusPct = 0.09f,
            ),
            ZordPassiveAbilityDef(
                id = "zp_dzbm_50",
                zordId = "zord_dragonzord_battle_mode",
                slotIndex = 1,
                unlockRank = 50,
                name = "Emerald V-Crest Resonance",
                description = "Channels Green Power Coin energy through the sculpted chest plate (+6 SPD, +5 Charge/turn).",
                accentColor = MorphinGold,
                baseSpdBonus = 6,
                baseChargePerTurn = 5,
            ),
            ZordPassiveAbilityDef(
                id = "zp_dzbm_75",
                zordId = "zord_dragonzord_battle_mode",
                slotIndex = 2,
                unlockRank = 75,
                name = "Dragon Z-Plate Guard",
                description = "Reinforces thigh plates and Mastodon fists for +12% ATK and +10% Finisher damage.",
                accentColor = CyberCyan,
                baseAtkBonusPct = 0.12f,
                baseFinisherBonusPct = 0.10f,
            ),
            ZordPassiveAbilityDef(
                id = "zp_dzbm_100",
                zordId = "zord_dragonzord_battle_mode",
                slotIndex = 3,
                unlockRank = 100,
                name = "Apex Power Staff Overdrive",
                description = "Unleashes peak Battle Mode Megazord power: +15% ATK, +12% HP, +8% DEF, and +16% Finisher damage.",
                accentColor = DragonEmerald,
                baseHpBonusPct = 0.12f,
                baseAtkBonusPct = 0.15f,
                baseDefBonusPct = 0.08f,
                baseFinisherBonusPct = 0.16f,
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
                name = "Thundersaurus Apex Roar",
                description = "Ignites all Dino Zord cores simultaneously (+14% ATK, +12% HP, +6 Charge/turn, +14% Finisher).",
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
        "zord_white_falcon" to listOf(
            ZordPassiveAbilityDef(
                id = "zp_falcon_25",
                zordId = "zord_white_falcon",
                slotIndex = 0,
                unlockRank = 25,
                name = "Aerodynamic Wing Thrusters",
                description = "Swept wing jets amplify evasion and velocity (+8 SPD, +5 Charge/turn).",
                accentColor = CyberCyan,
                baseSpdBonus = 8,
                baseChargePerTurn = 5,
            ),
            ZordPassiveAbilityDef(
                id = "zp_falcon_50",
                zordId = "zord_white_falcon",
                slotIndex = 1,
                unlockRank = 50,
                name = "Ninjor White Light Feathers",
                description = "Channels ancient Ninja Coin radiance (+10% ATK, +6% HP).",
                accentColor = MorphinGold,
                baseHpBonusPct = 0.06f,
                baseAtkBonusPct = 0.10f,
            ),
            ZordPassiveAbilityDef(
                id = "zp_falcon_75",
                zordId = "zord_white_falcon",
                slotIndex = 2,
                unlockRank = 75,
                name = "Wingtip Dual-Missile Matrix",
                description = "Supercharges aerial missile bays (+12% ATK, +12% Finisher potency).",
                accentColor = RangerCrimson,
                baseAtkBonusPct = 0.12f,
                baseFinisherBonusPct = 0.12f,
            ),
            ZordPassiveAbilityDef(
                id = "zp_falcon_100",
                zordId = "zord_white_falcon",
                slotIndex = 3,
                unlockRank = 100,
                name = "Apex Falcon Flight Dominion",
                description = "Peak White Ninja Falcon supremacy (+12% HP, +15% ATK, +10 SPD, +15% Finisher).",
                accentColor = MorphinGold,
                baseHpBonusPct = 0.12f,
                baseAtkBonusPct = 0.15f,
                baseSpdBonus = 10,
                baseFinisherBonusPct = 0.15f,
            ),
        ),
        "zord_white_tiger_megazord" to listOf(
            ZordPassiveAbilityDef(
                id = "zp_wtiger_25",
                zordId = "zord_white_tiger_megazord",
                slotIndex = 0,
                unlockRank = 25,
                name = "Saba Cockpit Acoustic Link",
                description = "Channels Saba's talking-saber harmonics into White Tiger Warrior servos (+8 SPD, +5 Charge/turn, +8% HP).",
                accentColor = MorphinGold,
                baseHpBonusPct = 0.08f,
                baseSpdBonus = 8,
                baseChargePerTurn = 5,
            ),
            ZordPassiveAbilityDef(
                id = "zp_wtiger_50",
                zordId = "zord_white_tiger_megazord",
                slotIndex = 1,
                unlockRank = 50,
                name = "Ivory Tiger Crown Bulkhead",
                description = "Reinforces the white-and-gold tiger chest crest and shoulder armor (+12% DEF, +10% HP).",
                accentColor = CyberCyan,
                baseHpBonusPct = 0.10f,
                baseDefBonusPct = 0.12f,
            ),
            ZordPassiveAbilityDef(
                id = "zp_wtiger_75",
                zordId = "zord_white_tiger_megazord",
                slotIndex = 2,
                unlockRank = 75,
                name = "Golden Tiger Bolt Capacitor",
                description = "Supercharges the Tiger Crown sonic orb and tail-saber strikes (+14% ATK, +13% Finisher potency).",
                accentColor = RangerCrimson,
                baseAtkBonusPct = 0.14f,
                baseFinisherBonusPct = 0.13f,
            ),
            ZordPassiveAbilityDef(
                id = "zp_wtiger_100",
                zordId = "zord_white_tiger_megazord",
                slotIndex = 3,
                unlockRank = 100,
                name = "Sovereign White Tiger Warrior Apex",
                description = "Peak Tiger Mode & Warrior Mode mastery (+16% HP, +16% ATK, +14% DEF, +18% Finisher).",
                accentColor = MorphinGold,
                baseHpBonusPct = 0.16f,
                baseAtkBonusPct = 0.16f,
                baseDefBonusPct = 0.14f,
                baseFinisherBonusPct = 0.18f,
            ),
        ),
        "zord_turbo_red_lightning" to listOf(
            ZordPassiveAbilityDef("zp_tred_25", "zord_turbo_red_lightning", 0, 25, "Turbocharger Intake", "Supercharges ignition speed (+8 SPD, +4 Charge/turn).", RangerCrimson, baseSpdBonus = 8, baseChargePerTurn = 4),
            ZordPassiveAbilityDef("zp_tred_50", "zord_turbo_red_lightning", 1, 50, "Crimson Aero Frame", "Reinforces lightweight chassis (+8% HP, +8% ATK).", MorphinGold, baseHpBonusPct = 0.08f, baseAtkBonusPct = 0.08f),
            ZordPassiveAbilityDef("zp_tred_75", "zord_turbo_red_lightning", 2, 75, "Headlight Overdrive Optics", "Boosts beam output (+12% ATK, +10% Finisher).", CyberCyan, baseAtkBonusPct = 0.12f, baseFinisherBonusPct = 0.10f),
            ZordPassiveAbilityDef("zp_tred_100", "zord_turbo_red_lightning", 3, 100, "Red Lightning Apex Ignition", "Peak Turbo Redline (+14% ATK, +10% HP, +10 SPD, +15% Finisher).", RangerCrimson, baseHpBonusPct = 0.10f, baseAtkBonusPct = 0.14f, baseSpdBonus = 10, baseFinisherBonusPct = 0.15f),
        ),
        "zord_turbo_mountain_blaster" to listOf(
            ZordPassiveAbilityDef("zp_tblue_25", "zord_turbo_mountain_blaster", 0, 25, "4x4 All-Terrain Hull", "Thickened bumper plating (+9% DEF, +7% HP).", RangerBlue, baseHpBonusPct = 0.07f, baseDefBonusPct = 0.09f),
            ZordPassiveAbilityDef("zp_tblue_50", "zord_turbo_mountain_blaster", 1, 50, "Hydraulic Suspension Drive", "Boosts response tempo (+6 SPD, +5 Charge/turn).", CyberCyan, baseSpdBonus = 6, baseChargePerTurn = 5),
            ZordPassiveAbilityDef("zp_tblue_75", "zord_turbo_mountain_blaster", 2, 75, "Cobalt Siren Capacitors", "Enhances turret fire (+11% ATK, +10% Finisher).", MorphinGold, baseAtkBonusPct = 0.11f, baseFinisherBonusPct = 0.10f),
            ZordPassiveAbilityDef("zp_tblue_100", "zord_turbo_mountain_blaster", 3, 100, "Mountain Blaster Overload", "Peak 4x4 momentum (+13% HP, +13% ATK, +10% DEF, +14% Finisher).", RangerBlue, baseHpBonusPct = 0.13f, baseAtkBonusPct = 0.13f, baseDefBonusPct = 0.10f, baseFinisherBonusPct = 0.14f),
        ),
        "zord_turbo_desert_thunder" to listOf(
            ZordPassiveAbilityDef("zp_tgreen_25", "zord_turbo_desert_thunder", 0, 25, "Dune-Grade Bulkhead", "Heavy emerald hull armor (+10% DEF, +8% HP).", DragonEmerald, baseHpBonusPct = 0.08f, baseDefBonusPct = 0.10f),
            ZordPassiveAbilityDef("zp_tgreen_50", "zord_turbo_desert_thunder", 1, 50, "Diesel-Grid Generator", "Steady power flow (+5 Charge/turn, +6% ATK).", MorphinGold, baseAtkBonusPct = 0.06f, baseChargePerTurn = 5),
            ZordPassiveAbilityDef("zp_tgreen_75", "zord_turbo_desert_thunder", 2, 75, "Siege Rail Stabilizer", "Improves cannon impact (+11% ATK, +11% Finisher).", CyberCyan, baseAtkBonusPct = 0.11f, baseFinisherBonusPct = 0.11f),
            ZordPassiveAbilityDef("zp_tgreen_100", "zord_turbo_desert_thunder", 3, 100, "Desert Fortress Juggernaut", "Peak siege armor (+16% HP, +14% DEF, +12% ATK, +12% Finisher).", DragonEmerald, baseHpBonusPct = 0.16f, baseAtkBonusPct = 0.12f, baseDefBonusPct = 0.14f, baseFinisherBonusPct = 0.12f),
        ),
        "zord_turbo_dune_star" to listOf(
            ZordPassiveAbilityDef("zp_tyellow_25", "zord_turbo_dune_star", 0, 25, "Sandstorm Tread Traction", "Accelerates flank agility (+7 SPD, +4 Charge/turn).", MorphinGold, baseSpdBonus = 7, baseChargePerTurn = 4),
            ZordPassiveAbilityDef("zp_tyellow_50", "zord_turbo_dune_star", 1, 50, "Solar Frame Reinforcement", "Balances durability and offense (+8% HP, +9% ATK).", RangerCrimson, baseHpBonusPct = 0.08f, baseAtkBonusPct = 0.09f),
            ZordPassiveAbilityDef("zp_tyellow_75", "zord_turbo_dune_star", 2, 75, "Foglight Lens Overclock", "Amplifies beam heat (+11% ATK, +11% Finisher).", CyberCyan, baseAtkBonusPct = 0.11f, baseFinisherBonusPct = 0.11f),
            ZordPassiveAbilityDef("zp_tyellow_100", "zord_turbo_dune_star", 3, 100, "Dune Star Apex Drift", "Peak kinetic turbo surge (+14% ATK, +10% HP, +9 SPD, +14% Finisher).", MorphinGold, baseHpBonusPct = 0.10f, baseAtkBonusPct = 0.14f, baseSpdBonus = 9, baseFinisherBonusPct = 0.14f),
        ),
        "zord_turbo_wind_chaser" to listOf(
            ZordPassiveAbilityDef("zp_tpink_25", "zord_turbo_wind_chaser", 0, 25, "Spoiler Downforce Matrix", "Maximizes pursuit velocity (+9 SPD, +4 Charge/turn).", Color(0xFFF43F5E), baseSpdBonus = 9, baseChargePerTurn = 4),
            ZordPassiveAbilityDef("zp_tpink_50", "zord_turbo_wind_chaser", 1, 50, "Slipstream Targeting Array", "Sharpens ranged accuracy (+10% ATK, +6% DEF).", CyberCyan, baseAtkBonusPct = 0.10f, baseDefBonusPct = 0.06f),
            ZordPassiveAbilityDef("zp_tpink_75", "zord_turbo_wind_chaser", 2, 75, "Rose Sonic Thrusters", "Boosts burst output (+12% ATK, +12% Finisher).", MorphinGold, baseAtkBonusPct = 0.12f, baseFinisherBonusPct = 0.12f),
            ZordPassiveAbilityDef("zp_tpink_100", "zord_turbo_wind_chaser", 3, 100, "Wind Chaser Mach Apex", "Peak Mach-speed precision (+15% ATK, +10% HP, +10 SPD, +15% Finisher).", Color(0xFFF43F5E), baseHpBonusPct = 0.10f, baseAtkBonusPct = 0.15f, baseSpdBonus = 10, baseFinisherBonusPct = 0.15f),
        ),
        "zord_turbo_megazord" to listOf(
            ZordPassiveAbilityDef("zp_tmega_25", "zord_turbo_megazord", 0, 25, "Five-Turbo Key Ignition", "Synchronizes all 5 Turbo engines (+8% HP, +6 SPD, +5 Charge/turn).", RangerCrimson, baseHpBonusPct = 0.08f, baseSpdBonus = 6, baseChargePerTurn = 5),
            ZordPassiveAbilityDef("zp_tmega_50", "zord_turbo_megazord", 1, 50, "Turbo Shield Barrier Core", "Reinforces frontline defense (+12% DEF, +8% HP).", RangerBlue, baseHpBonusPct = 0.08f, baseDefBonusPct = 0.12f),
            ZordPassiveAbilityDef("zp_tmega_75", "zord_turbo_megazord", 2, 75, "Turbo Saber Gyroscope", "Accelerates blade rotation (+13% ATK, +12% Finisher).", MorphinGold, baseAtkBonusPct = 0.13f, baseFinisherBonusPct = 0.12f),
            ZordPassiveAbilityDef("zp_tmega_100", "zord_turbo_megazord", 3, 100, "Grand Turbo Spinout Overdrive", "Peak Turbo Megazord resonance (+15% HP, +15% ATK, +12% DEF, +16% Finisher).", CyberCyan, baseHpBonusPct = 0.15f, baseAtkBonusPct = 0.15f, baseDefBonusPct = 0.12f, baseFinisherBonusPct = 0.16f),
        ),
        "zord_robo_racer" to listOf(
            ZordPassiveAbilityDef("zp_roboracer_25", "zord_robo_racer", 0, 25, "Intergalactic Siren Pursuit", "Engages pursuit thrusters (+8 SPD, +5 Charge/turn).", CyberCyan, baseSpdBonus = 8, baseChargePerTurn = 5),
            ZordPassiveAbilityDef("zp_roboracer_50", "zord_robo_racer", 1, 50, "Centurion Riot Plating", "Armored law-enforcement hull (+12% DEF, +10% HP).", RangerBlue, baseHpBonusPct = 0.10f, baseDefBonusPct = 0.12f),
            ZordPassiveAbilityDef("zp_roboracer_75", "zord_robo_racer", 2, 75, "Robo Blaster Overcharge", "Supercharges sidearm cannon (+14% ATK, +13% Finisher).", MorphinGold, baseAtkBonusPct = 0.14f, baseFinisherBonusPct = 0.13f),
            ZordPassiveAbilityDef("zp_roboracer_100", "zord_robo_racer", 3, 100, "Millennium Battle Mode", "Full Galactic Law authority (+14% HP, +16% ATK, +12% DEF, +16% Finisher).", CyberCyan, baseHpBonusPct = 0.14f, baseAtkBonusPct = 0.16f, baseDefBonusPct = 0.12f, baseFinisherBonusPct = 0.16f),
        ),
        "zord_crimson_beetle" to listOf(
            ZordPassiveAbilityDef("zp_cbeetle_25", "zord_crimson_beetle", 0, 25, "Crimson Carapace Thrusters", "High-velocity horned beetle drive (+8 SPD, +5 Charge/turn).", Color(0xFF991B1B), baseSpdBonus = 8, baseChargePerTurn = 5),
            ZordPassiveAbilityDef("zp_cbeetle_50", "zord_crimson_beetle", 1, 50, "Thunder Horn Volt Capacitor", "Amplifies ramming voltage (+11% ATK, +8% HP).", MorphinGold, baseHpBonusPct = 0.08f, baseAtkBonusPct = 0.11f),
            ZordPassiveAbilityDef("zp_cbeetle_75", "zord_crimson_beetle", 2, 75, "Twin Laser Carapace Array", "Superheats dorsal thunder cannons (+13% ATK, +12% Finisher).", RangerCrimson, baseAtkBonusPct = 0.13f, baseFinisherBonusPct = 0.12f),
            ZordPassiveAbilityDef("zp_cbeetle_100", "zord_crimson_beetle", 3, 100, "Crimson Insectizord Apex", "Maximum Thunder Academy assault surge (+14% HP, +16% ATK, +10% DEF, +15% Finisher).", Color(0xFF991B1B), baseHpBonusPct = 0.14f, baseAtkBonusPct = 0.16f, baseDefBonusPct = 0.10f, baseFinisherBonusPct = 0.15f),
        ),
        "zord_navy_beetle" to listOf(
            ZordPassiveAbilityDef("zp_nbeetle_25", "zord_navy_beetle", 0, 25, "Stag Pincer Heavy Bulkhead", "Armored cobalt mandible plating (+10% DEF, +9% HP).", RangerBlue, baseHpBonusPct = 0.09f, baseDefBonusPct = 0.10f),
            ZordPassiveAbilityDef("zp_nbeetle_50", "zord_navy_beetle", 1, 50, "Megavolt Dorsal Conduit", "Feeds steady thunder charge (+6 SPD, +5 Charge/turn).", CyberCyan, baseSpdBonus = 6, baseChargePerTurn = 5),
            ZordPassiveAbilityDef("zp_nbeetle_75", "zord_navy_beetle", 2, 75, "Twin Turret Siege Targeting", "Lock-on artillery calibration (+12% ATK, +12% Finisher).", MorphinGold, baseAtkBonusPct = 0.12f, baseFinisherBonusPct = 0.12f),
            ZordPassiveAbilityDef("zp_nbeetle_100", "zord_navy_beetle", 3, 100, "Navy Beetlezord Sovereign", "Peak Thunder Academy heavy siege core (+15% HP, +14% ATK, +14% DEF, +15% Finisher).", RangerBlue, baseHpBonusPct = 0.15f, baseAtkBonusPct = 0.14f, baseDefBonusPct = 0.14f, baseFinisherBonusPct = 0.15f),
        ),
        "zord_samurai_star" to listOf(
            ZordPassiveAbilityDef("zp_samstar_25", "zord_samurai_star", 0, 25, "High-RPM Chopper Turbine", "Accelerates aerial pursuit & charge cycling (+8 SPD, +5 Charge/turn).", DragonEmerald, baseSpdBonus = 8, baseChargePerTurn = 5),
            ZordPassiveAbilityDef("zp_samstar_50", "zord_samurai_star", 1, 50, "Dual-Form Servo Lock", "Reinforces transformation actuators (+10% HP, +10% DEF).", CyberCyan, baseHpBonusPct = 0.10f, baseDefBonusPct = 0.10f),
            ZordPassiveAbilityDef("zp_samstar_75", "zord_samurai_star", 2, 75, "Shuriken Rotor Edge", "Sharpens rotor slashes & nose cannon output (+13% ATK, +12% Finisher).", MorphinGold, baseAtkBonusPct = 0.13f, baseFinisherBonusPct = 0.12f),
            ZordPassiveAbilityDef("zp_samstar_100", "zord_samurai_star", 3, 100, "Samurai Star Overdrive", "Peak single-pilot transforming mastery (+13% HP, +15% ATK, +11% DEF, +15% Finisher).", DragonEmerald, baseHpBonusPct = 0.13f, baseAtkBonusPct = 0.15f, baseDefBonusPct = 0.11f, baseFinisherBonusPct = 0.15f),
        ),
        "zord_auric_giant" to listOf(
            ZordPassiveAbilityDef("zp_auric_25", "zord_auric_giant", 0, 25, "Tiki Idol Stone Plating", "Ancient golden-blue guardian armor braces against titanic strikes (+10% HP, +11% DEF).", Color(0xFF1D4ED8), baseHpBonusPct = 0.10f, baseDefBonusPct = 0.11f),
            ZordPassiveAbilityDef("zp_auric_50", "zord_auric_giant", 1, 50, "Crimson Orb Reactor", "Central crimson chest orb channels steady cosmic charge (+6 SPD, +5 Charge/turn, +9% ATK).", RangerCrimson, baseAtkBonusPct = 0.09f, baseSpdBonus = 6, baseChargePerTurn = 5),
            ZordPassiveAbilityDef("zp_auric_75", "zord_auric_giant", 2, 75, "Key of Auric Resonance", "Unsealed conqueror power magnifies giant-scale saber output (+13% ATK, +13% Finisher).", MorphinGold, baseAtkBonusPct = 0.13f, baseFinisherBonusPct = 0.13f),
            ZordPassiveAbilityDef("zp_auric_100", "zord_auric_giant", 3, 100, "Ancient Conqueror Sovereignty", "Full Megazord-scale mastery of Auric the Conqueror (+15% HP, +15% ATK, +14% DEF, +16% Finisher).", MorphinGold, baseHpBonusPct = 0.15f, baseAtkBonusPct = 0.15f, baseDefBonusPct = 0.14f, baseFinisherBonusPct = 0.16f),
        ),
        "zord_ninjor_battle_mode" to listOf(
            ZordPassiveAbilityDef("zp_ninjor_bm_25", "zord_ninjor_battle_mode", 0, 25, "Crimson Kabuto Fury", "Battle Mode kabuto armor sharpens Ninjor's giant samurai offensive tempo (+9% HP, +10% ATK).", RangerCrimson, baseHpBonusPct = 0.09f, baseAtkBonusPct = 0.10f),
            ZordPassiveAbilityDef("zp_ninjor_bm_50", "zord_ninjor_battle_mode", 1, 50, "Flame-N Spirit Reactor", "Blazing golden Flame-N chest crest accelerates combat charge (+7 SPD, +5 Charge/turn, +9% ATK).", MorphinGold, baseAtkBonusPct = 0.09f, baseSpdBonus = 7, baseChargePerTurn = 5),
            ZordPassiveAbilityDef("zp_ninjor_bm_75", "zord_ninjor_battle_mode", 2, 75, "Samurai Armor Resonance", "Gilded pauldrons and silver limbs fortify counter-strikes (+12% DEF, +13% Finisher).", Color(0xFF394072), baseDefBonusPct = 0.12f, baseFinisherBonusPct = 0.13f),
            ZordPassiveAbilityDef("zp_ninjor_bm_100", "zord_ninjor_battle_mode", 3, 100, "Guardian of Power Battle Mode", "Peak Megazord-scale Temple samurai mastery (+14% HP, +16% ATK, +13% DEF, +16% Finisher).", RangerCrimson, baseHpBonusPct = 0.14f, baseAtkBonusPct = 0.16f, baseDefBonusPct = 0.13f, baseFinisherBonusPct = 0.16f),
        ),
        AuricConquerorRules.TOROZORD_ID to listOf(
            ZordPassiveAbilityDef("zp_torozord_25", AuricConquerorRules.TOROZORD_ID, 0, 25, "Obsidian Taurus Hide", "Heavy black-gold armor & shoulder chains absorb colossal impacts (+11% HP, +11% DEF).", MorphinGold, baseHpBonusPct = 0.11f, baseDefBonusPct = 0.11f),
            ZordPassiveAbilityDef("zp_torozord_50", AuricConquerorRules.TOROZORD_ID, 1, 50, "Quad-Form Taurus Reactor", "Emerald hexagon cores accelerate Mode Change across Mega Defender, Bull, Mounted, and Toro Megazord (+7 SPD, +6 Charge/turn, +9% ATK).", DragonEmerald, baseAtkBonusPct = 0.09f, baseSpdBonus = 7, baseChargePerTurn = 6),
            ZordPassiveAbilityDef("zp_torozord_75", AuricConquerorRules.TOROZORD_ID, 2, 75, "Twin Bull & Knight Axe Mastery", "Sharpens both summoned weapons during battle (+14% ATK, +14% Finisher).", RangerCrimson, baseAtkBonusPct = 0.14f, baseFinisherBonusPct = 0.14f),
            ZordPassiveAbilityDef("zp_torozord_100", AuricConquerorRules.TOROZORD_ID, 3, 100, "Defender Torozord Sovereignty", "Peak Mega Defender, Torozord Bull, Mounted, and Defender Torozord mastery (+16% HP, +17% ATK, +15% DEF, +18% Finisher).", MorphinGold, baseHpBonusPct = 0.16f, baseAtkBonusPct = 0.17f, baseDefBonusPct = 0.15f, baseFinisherBonusPct = 0.18f),
        ),
        "zord_tor_shuttle" to listOf(
            ZordPassiveAbilityDef("zp_tor_25", "zord_tor_shuttle", 0, 25, "Hexagonal Jade Carapace", "Fortified emerald-gold tortoise shell plating (+12% HP, +12% DEF).", Color(0xFF0F5A38), baseHpBonusPct = 0.12f, baseDefBonusPct = 0.12f),
            ZordPassiveAbilityDef("zp_tor_50", "zord_tor_shuttle", 1, 50, "Shuttle Bay Qi Repair Core", "Channels Master Kaku's restorative Qi through the carrier bay (+5 SPD, +6 Charge/turn, +8% HP).", Color(0xFFD4AF37), baseHpBonusPct = 0.08f, baseSpdBonus = 5, baseChargePerTurn = 6),
            ZordPassiveAbilityDef("zp_tor_75", "zord_tor_shuttle", 2, 75, "Twin Shoulder Volley Calibration", "Synchronizes armored shoulder cannons for heavy bombardment (+13% ATK, +13% Finisher).", CyberCyan, baseAtkBonusPct = 0.13f, baseFinisherBonusPct = 0.13f),
            ZordPassiveAbilityDef("zp_tor_100", "zord_tor_shuttle", 3, 100, "Unbreakable Shuttle Fortress", "Peak Warrior Mode tortoise bastion mastery (+18% HP, +14% ATK, +16% DEF, +16% Finisher).", Color(0xFF0F5A38), baseHpBonusPct = 0.18f, baseAtkBonusPct = 0.14f, baseDefBonusPct = 0.16f, baseFinisherBonusPct = 0.16f),
        ),
        "zord_artillatron" to listOf(
            ZordPassiveAbilityDef("zp_artillatron_25", "zord_artillatron", 0, 25, "Armored Convoy Axles", "Six-wheel armored carrier chassis absorbs heavy recoil (+11% HP, +11% DEF).", Color(0xFFEAB308), baseHpBonusPct = 0.11f, baseDefBonusPct = 0.11f),
            ZordPassiveAbilityDef("zp_artillatron_50", "zord_artillatron", 1, 50, "Turbo Hangar Power Bus", "Internal launch bays stabilize energy flow (+6 SPD, +6 Charge/turn, +9% ATK).", RangerCrimson, baseAtkBonusPct = 0.09f, baseSpdBonus = 6, baseChargePerTurn = 6),
            ZordPassiveAbilityDef("zp_artillatron_75", "zord_artillatron", 2, 75, "Six-Barrel Rotary Overclock", "Supercharges rotary gatling and missile pod output (+14% ATK, +14% Finisher).", Color(0xFFEAB308), baseAtkBonusPct = 0.14f, baseFinisherBonusPct = 0.14f),
            ZordPassiveAbilityDef("zp_artillatron_100", "zord_artillatron", 3, 100, "Supreme Turbo Carrier Command", "Peak Artillatron carrier mastery (+17% HP, +15% ATK, +15% DEF, +17% Finisher).", RangerCrimson, baseHpBonusPct = 0.17f, baseAtkBonusPct = 0.15f, baseDefBonusPct = 0.15f, baseFinisherBonusPct = 0.17f),
        ),
        "zord_pyramidas" to listOf(
            ZordPassiveAbilityDef("zp_pyramidas_25", "zord_pyramidas", 0, 25, "Golden Pyramid Monolith", "Ancient Trey of Triforia golden plating fortifies hull (+12% HP, +12% DEF).", MorphinGold, baseHpBonusPct = 0.12f, baseDefBonusPct = 0.12f),
            ZordPassiveAbilityDef("zp_pyramidas_50", "zord_pyramidas", 1, 50, "Gold Zeo Crystal Conduit", "Accelerates carrier energy and lightning tempo (+7 SPD, +6 Charge/turn, +10% ATK).", CyberCyan, baseAtkBonusPct = 0.10f, baseSpdBonus = 7, baseChargePerTurn = 6),
            ZordPassiveAbilityDef("zp_pyramidas_75", "zord_pyramidas", 2, 75, "Crimson Chest Prism Overdrive", "Amplifies Zeo lightning beams and finisher surges (+15% ATK, +15% Finisher).", RangerCrimson, baseAtkBonusPct = 0.15f, baseFinisherBonusPct = 0.15f),
            ZordPassiveAbilityDef("zp_pyramidas_100", "zord_pyramidas", 3, 100, "Sovereign Zeo Carrier Apex", "Peak Pyramidas carrier & warrior mastery (+18% HP, +16% ATK, +16% DEF, +18% Finisher).", MorphinGold, baseHpBonusPct = 0.18f, baseAtkBonusPct = 0.16f, baseDefBonusPct = 0.16f, baseFinisherBonusPct = 0.18f),
        ),
        "zord_max_solarzord" to listOf(
            ZordPassiveAbilityDef("zp_solarzord_25", "zord_max_solarzord", 0, 25, "Orbital Shuttle Booster Array", "Lightspeed rocket thrusters amplify shuttle speed and opening reactor charge (+9 SPD, +6 Charge/turn).", CyberCyan, baseSpdBonus = 9, baseChargePerTurn = 6),
            ZordPassiveAbilityDef("zp_solarzord_50", "zord_max_solarzord", 1, 50, "Gold Solar Collector Wings", "Absorbs ambient photonic energy across twin gold solar panels (+12% HP, +12% DEF).", MorphinGold, baseHpBonusPct = 0.12f, baseDefBonusPct = 0.12f),
            ZordPassiveAbilityDef("zp_solarzord_75", "zord_max_solarzord", 2, 75, "Titanium Reactor Overclock", "Amplifies Warrior Mode laser cannons and solar shield output (+14% ATK, +14% Finisher).", Color(0xFF1D4ED8), baseAtkBonusPct = 0.14f, baseFinisherBonusPct = 0.14f),
            ZordPassiveAbilityDef("zp_solarzord_100", "zord_max_solarzord", 3, 100, "Max Solar Lightspeed Sovereignty", "Peak Shuttle & Warrior Mode orbital mastery (+16% HP, +16% ATK, +14% DEF, +18% Finisher).", MorphinGold, baseHpBonusPct = 0.16f, baseAtkBonusPct = 0.16f, baseDefBonusPct = 0.14f, baseFinisherBonusPct = 0.18f),
        ),
        "zord_red_dragon_thunder" to listOf(
            ZordPassiveAbilityDef("zp_red_dragon_25", "zord_red_dragon_thunder", 0, 25, "Celestial Dragon Scales", "Tempered crimson thunder armor boosts vitality and strike power (+10% HP, +11% ATK).", RangerCrimson, baseHpBonusPct = 0.10f, baseAtkBonusPct = 0.11f),
            ZordPassiveAbilityDef("zp_red_dragon_50", "zord_red_dragon_thunder", 1, 50, "Heavenly Qi Furnace", "Accelerates Dragon-to-Warrior transformation tempo (+8 SPD, +6 Charge/turn, +9% ATK).", MorphinGold, baseAtkBonusPct = 0.09f, baseSpdBonus = 8, baseChargePerTurn = 6),
            ZordPassiveAbilityDef("zp_red_dragon_75", "zord_red_dragon_thunder", 2, 75, "Power Staff Thunder Resonance", "Empowers Warrior Mode staff cleaves and Dragon Fire (+12% DEF, +14% Finisher).", RangerCrimson, baseDefBonusPct = 0.12f, baseFinisherBonusPct = 0.14f),
            ZordPassiveAbilityDef("zp_red_dragon_100", "zord_red_dragon_thunder", 3, 100, "Sovereign Red Dragon Thunder", "Peak dual-form Dragon & Warrior Mode mastery (+16% HP, +16% ATK, +14% DEF, +18% Finisher).", MorphinGold, baseHpBonusPct = 0.16f, baseAtkBonusPct = 0.16f, baseDefBonusPct = 0.14f, baseFinisherBonusPct = 0.18f),
        ),
        "zord_astro_megazord" to listOf(
            ZordPassiveAbilityDef("zp_astro_25", "zord_astro_megazord", 0, 25, "Hyperspace Shuttle Dock", "Aligns the NASADA Shuttle and Astro Megaship thrusters (+8 SPD, +5 Charge/turn).", CyberCyan, baseSpdBonus = 8, baseChargePerTurn = 5),
            ZordPassiveAbilityDef("zp_astro_50", "zord_astro_megazord", 1, 50, "Winged Astro Hull Plating", "Reinforces starship bow shields and orbital hull armor (+11% HP, +11% DEF).", RangerBlue, baseHpBonusPct = 0.11f, baseDefBonusPct = 0.11f),
            ZordPassiveAbilityDef("zp_astro_75", "zord_astro_megazord", 2, 75, "Bridge Blaster Overclock", "Amplifies Astro Blaster plasma cannons and Saber cuts (+13% ATK, +13% Finisher).", MorphinGold, baseAtkBonusPct = 0.13f, baseFinisherBonusPct = 0.13f),
            ZordPassiveAbilityDef("zp_astro_100", "zord_astro_megazord", 3, 100, "Orbital Astro Sovereignty", "Peak dual-mode Megaship & Megazord command (+15% HP, +16% ATK, +13% DEF, +17% Finisher).", CyberCyan, baseHpBonusPct = 0.15f, baseAtkBonusPct = 0.16f, baseDefBonusPct = 0.13f, baseFinisherBonusPct = 0.17f),
        ),
        "zord_mega_winger" to listOf(
            ZordPassiveAbilityDef("zp_winger_25", "zord_mega_winger", 0, 25, "Silver Fighter Thrusters", "Supersonic Ship Mode stabilizers accelerate opening strikes (+10 SPD, +6 Charge/turn).", CyberCyan, baseSpdBonus = 10, baseChargePerTurn = 6),
            ZordPassiveAbilityDef("zp_winger_50", "zord_mega_winger", 1, 50, "Winger Wing-Pack Shields", "Reinforces silver-crimson aerial armor plating (+11% HP, +11% DEF).", Color(0xFFC0C8D8), baseHpBonusPct = 0.11f, baseDefBonusPct = 0.11f),
            ZordPassiveAbilityDef("zp_winger_75", "zord_mega_winger", 2, 75, "Winger Cannon Overcharge", "Supercharges twin silver-gold chest and wing lasers (+14% ATK, +14% Finisher).", MorphinGold, baseAtkBonusPct = 0.14f, baseFinisherBonusPct = 0.14f),
            ZordPassiveAbilityDef("zp_winger_100", "zord_mega_winger", 3, 100, "KO-35 Silver Wing Apex", "Peak Ship & Warrior Mode mastery (+15% HP, +17% ATK, +13% DEF, +18% Finisher).", CyberCyan, baseHpBonusPct = 0.15f, baseAtkBonusPct = 0.17f, baseDefBonusPct = 0.13f, baseFinisherBonusPct = 0.18f),
        ),
        "zord_condor_galactazord" to listOf(
            ZordPassiveAbilityDef("zp_condor_25", "zord_condor_galactazord", 0, 25, "Emerald Feather Blades", "Hardens metallic wing blades and golden talons (+10% ATK, +8 SPD).", DragonEmerald, baseAtkBonusPct = 0.10f, baseSpdBonus = 8),
            ZordPassiveAbilityDef("zp_condor_50", "zord_condor_galactazord", 1, 50, "Golden Wing Membrane Surge", "Amplifies Beast Form thermal updrafts (+10% HP, +6 Charge/turn, +9% ATK).", MorphinGold, baseHpBonusPct = 0.10f, baseAtkBonusPct = 0.09f, baseChargePerTurn = 6),
            ZordPassiveAbilityDef("zp_condor_75", "zord_condor_galactazord", 2, 75, "Mirinoi Galactabeast Heart", "Reinforces Condor armor & Hurricane finisher output (+12% DEF, +14% Finisher).", DragonEmerald, baseDefBonusPct = 0.12f, baseFinisherBonusPct = 0.14f),
            ZordPassiveAbilityDef("zp_condor_100", "zord_condor_galactazord", 3, 100, "Sovereign Sky Condor", "Peak Zord & Galactabeast synchronization (+15% HP, +16% ATK, +13% DEF, +17% Finisher).", MorphinGold, baseHpBonusPct = 0.15f, baseAtkBonusPct = 0.16f, baseDefBonusPct = 0.13f, baseFinisherBonusPct = 0.17f),
        ),
        "zord_stratoforce_megazord" to listOf(
            ZordPassiveAbilityDef("zp_strato_25", "zord_stratoforce_megazord", 0, 25, "GigaWing Five-Jet Lock", "Synchronizes GigaWing 1–5 avionics (+10 SPD, +6 Charge/turn).", CyberCyan, baseSpdBonus = 10, baseChargePerTurn = 6),
            ZordPassiveAbilityDef("zp_strato_50", "zord_stratoforce_megazord", 1, 50, "Boomerang Wing Reactor", "Channels crimson-gold chest boomerang energy (+12% HP, +12% DEF).", Color(0xFF1D4ED8), baseHpBonusPct = 0.12f, baseDefBonusPct = 0.12f),
            ZordPassiveAbilityDef("zp_strato_75", "zord_stratoforce_megazord", 2, 75, "Phoenix Galactabeast Furnace", "Superheats solar chest flames and missile bays (+14% ATK, +15% Finisher).", Color(0xFFF97316), baseAtkBonusPct = 0.14f, baseFinisherBonusPct = 0.15f),
            ZordPassiveAbilityDef("zp_strato_100", "zord_stratoforce_megazord", 3, 100, "Stratoforce Phoenix Apex", "Peak 5-jet, Megazord & Phoenix Galactabeast mastery (+16% HP, +17% ATK, +14% DEF, +18% Finisher).", Color(0xFFFACC15), baseHpBonusPct = 0.16f, baseAtkBonusPct = 0.17f, baseDefBonusPct = 0.14f, baseFinisherBonusPct = 0.18f),
        ),
        "zord_super_zeo_1" to listOf(
            ZordPassiveAbilityDef("zp_szeo1_25", "zord_super_zeo_1", 0, 25, "Pink Sub-Crystal Circle Core", "Stabilizes circular Zeo shield harmonics (+10% HP, +9% DEF).", Color(0xFFEC4899), baseHpBonusPct = 0.10f, baseDefBonusPct = 0.09f),
            ZordPassiveAbilityDef("zp_szeo1_50", "zord_super_zeo_1", 1, 50, "Silver Shoulder Pod Boosters", "Accelerates turn response and reactor charge (+7 SPD, +5 Charge/turn).", CyberCyan, baseSpdBonus = 7, baseChargePerTurn = 5),
            ZordPassiveAbilityDef("zp_szeo1_75", "zord_super_zeo_1", 2, 75, "Orbital Ring Beam Focus", "Concentrates magenta ring lasers (+13% ATK, +13% Finisher).", MorphinGold, baseAtkBonusPct = 0.13f, baseFinisherBonusPct = 0.13f),
            ZordPassiveAbilityDef("zp_szeo1_100", "zord_super_zeo_1", 3, 100, "Super Zeo Gem I Resonance", "Full Rank-100 Super Zeo I synchronization (+15% HP, +15% ATK, +13% DEF, +16% Finisher).", Color(0xFFEC4899), baseHpBonusPct = 0.15f, baseAtkBonusPct = 0.15f, baseDefBonusPct = 0.13f, baseFinisherBonusPct = 0.16f),
        ),
        "zord_super_zeo_2" to listOf(
            ZordPassiveAbilityDef("zp_szeo2_25", "zord_super_zeo_2", 0, 25, "Twin Capsule Capacitor", "Dual golden chest cylinders store extra Zeo charge (+9% HP, +5 Charge/turn).", MorphinGold, baseHpBonusPct = 0.09f, baseChargePerTurn = 5),
            ZordPassiveAbilityDef("zp_szeo2_50", "zord_super_zeo_2", 1, 50, "Double-Bar Visor Telemetry", "Enhances target lock and movement speed (+8 SPD, +10% ATK).", CyberCyan, baseAtkBonusPct = 0.10f, baseSpdBonus = 8),
            ZordPassiveAbilityDef("zp_szeo2_75", "zord_super_zeo_2", 2, 75, "Golden Shoulder Block Plating", "Reinforces upper chassis and finisher strike (+12% DEF, +13% Finisher).", MorphinGold, baseDefBonusPct = 0.12f, baseFinisherBonusPct = 0.13f),
            ZordPassiveAbilityDef("zp_szeo2_100", "zord_super_zeo_2", 3, 100, "Super Zeo Gem II Resonance", "Full Rank-100 Super Zeo II synchronization (+15% HP, +16% ATK, +13% DEF, +16% Finisher).", MorphinGold, baseHpBonusPct = 0.15f, baseAtkBonusPct = 0.16f, baseDefBonusPct = 0.13f, baseFinisherBonusPct = 0.16f),
        ),
        "zord_super_zeo_3" to listOf(
            ZordPassiveAbilityDef("zp_szeo3_25", "zord_super_zeo_3", 0, 25, "Cobalt Triangle Prism Hull", "Angled geometric chest armor deflects blasts (+10% DEF, +9% HP).", RangerBlue, baseHpBonusPct = 0.09f, baseDefBonusPct = 0.10f),
            ZordPassiveAbilityDef("zp_szeo3_50", "zord_super_zeo_3", 1, 50, "Tri-Point Thruster Array", "Sharpens aerial & ground dash speed (+8 SPD, +5 Charge/turn).", CyberCyan, baseSpdBonus = 8, baseChargePerTurn = 5),
            ZordPassiveAbilityDef("zp_szeo3_75", "zord_super_zeo_3", 2, 75, "Delta Refraction Amplifier", "Magnifies triangular prism beam output (+13% ATK, +14% Finisher).", MorphinGold, baseAtkBonusPct = 0.13f, baseFinisherBonusPct = 0.14f),
            ZordPassiveAbilityDef("zp_szeo3_100", "zord_super_zeo_3", 3, 100, "Super Zeo Gem III Resonance", "Full Rank-100 Super Zeo III synchronization (+15% HP, +16% ATK, +14% DEF, +16% Finisher).", RangerBlue, baseHpBonusPct = 0.15f, baseAtkBonusPct = 0.16f, baseDefBonusPct = 0.14f, baseFinisherBonusPct = 0.16f),
        ),
        "zord_super_zeo_4" to listOf(
            ZordPassiveAbilityDef("zp_szeo4_25", "zord_super_zeo_4", 0, 25, "Emerald Monolith Bulkhead", "Massive rectangular chest slab fortifies hull (+12% HP, +12% DEF).", DragonEmerald, baseHpBonusPct = 0.12f, baseDefBonusPct = 0.12f),
            ZordPassiveAbilityDef("zp_szeo4_50", "zord_super_zeo_4", 1, 50, "Four-Point Gravity Stabilizer", "Channels steady green Zeo power (+6 SPD, +6 Charge/turn).", MorphinGold, baseSpdBonus = 6, baseChargePerTurn = 6),
            ZordPassiveAbilityDef("zp_szeo4_75", "zord_super_zeo_4", 2, 75, "Monolith Siege Overdrive", "Increases heavy crush & finisher damage (+13% ATK, +13% Finisher).", DragonEmerald, baseAtkBonusPct = 0.13f, baseFinisherBonusPct = 0.13f),
            ZordPassiveAbilityDef("zp_szeo4_100", "zord_super_zeo_4", 3, 100, "Super Zeo Gem IV Resonance", "Full Rank-100 Super Zeo IV synchronization (+17% HP, +15% ATK, +15% DEF, +16% Finisher).", DragonEmerald, baseHpBonusPct = 0.17f, baseAtkBonusPct = 0.15f, baseDefBonusPct = 0.15f, baseFinisherBonusPct = 0.16f),
        ),
        "zord_super_zeo_5" to listOf(
            ZordPassiveAbilityDef("zp_szeo5_25", "zord_super_zeo_5", 0, 25, "Crimson Five-Point Star Core", "Ignites the Red Super Zeo Star reactor (+11% ATK, +8 SPD).", RangerCrimson, baseAtkBonusPct = 0.11f, baseSpdBonus = 8),
            ZordPassiveAbilityDef("zp_szeo5_50", "zord_super_zeo_5", 1, 50, "Apex Star Crown Conduit", "Accelerates Zeo energy flow (+10% HP, +6 Charge/turn).", MorphinGold, baseHpBonusPct = 0.10f, baseChargePerTurn = 6),
            ZordPassiveAbilityDef("zp_szeo5_75", "zord_super_zeo_5", 2, 75, "Supernova Star Finisher Matrix", "Supercharges star-point lasers (+14% ATK, +15% Finisher).", RangerCrimson, baseAtkBonusPct = 0.14f, baseFinisherBonusPct = 0.15f),
            ZordPassiveAbilityDef("zp_szeo5_100", "zord_super_zeo_5", 3, 100, "Super Zeo Gem V Resonance", "Full Rank-100 Super Zeo V synchronization (+15% HP, +17% ATK, +13% DEF, +18% Finisher).", MorphinGold, baseHpBonusPct = 0.15f, baseAtkBonusPct = 0.17f, baseDefBonusPct = 0.13f, baseFinisherBonusPct = 0.18f),
        ),
        "zord_super_zeo_megazord" to listOf(
            ZordPassiveAbilityDef("zp_szeomega_25", "zord_super_zeo_megazord", 0, 25, "Five Super Zeo Gem Convergence", "Unites Pink Circle, Yellow Double-Bar, Blue Triangle, Green Rectangle & Red Star (+12% HP, +10 SPD, +6 Charge/turn).", MorphinGold, baseHpBonusPct = 0.12f, baseSpdBonus = 10, baseChargePerTurn = 6),
            ZordPassiveAbilityDef("zp_szeomega_50", "zord_super_zeo_megazord", 1, 50, "Trey of Triforia Geometric Hull", "Ancient Triforian alloy plating fortifies the combined Megazord (+14% DEF, +12% HP).", CyberCyan, baseHpBonusPct = 0.12f, baseDefBonusPct = 0.14f),
            ZordPassiveAbilityDef("zp_szeomega_75", "zord_super_zeo_megazord", 2, 75, "Twin Super Zeo Saber Overclock", "Energizes dual Megazord sabers against Machine Empire armor (+16% ATK, +16% Finisher).", RangerCrimson, baseAtkBonusPct = 0.16f, baseFinisherBonusPct = 0.16f),
            ZordPassiveAbilityDef("zp_szeomega_100", "zord_super_zeo_megazord", 3, 100, "Supreme Super Zeo Megazord Apex", "Ultimate Five-Gem Triforian Titan mastery (+18% HP, +18% ATK, +16% DEF, +20% Finisher).", MorphinGold, baseHpBonusPct = 0.18f, baseAtkBonusPct = 0.18f, baseDefBonusPct = 0.16f, baseFinisherBonusPct = 0.20f),
        ),
    )

    fun passivesFor(zordId: String): List<ZordPassiveAbilityDef> =
        passivesByZord[zordId] ?: passivesByZord.getValue("zord_dino_megazord")

    /**
     * Continuous, uncapped duplicate-shard passive scaling strictly tied to THIS Zord's own shards.
     * Every duplicate shard held after unlocking continuously strengthens all unlocked Zord passives
     * (+1.5% passive potency per duplicate shard, with zero artificial tier cap and zero cross-Zord spillover).
     */
    fun duplicateShardPassiveScale(owned: OwnedZord?): Float {
        if (owned == null || !owned.unlocked || owned.shards <= 0L) return 1.0f
        return 1.0f + (owned.shards.toFloat() * 0.015f)
    }

    /**
     * Evaluates cumulative stat bonuses from all unlocked Zord Passives, their XAZord Crystal tier ranks
     * (Tier 1 = 1.00x .. Tier 5 = 2.00x), and continuous duplicate-shard strengthening from matching shards.
     */
    fun evaluatePassives(zordId: String, owned: OwnedZord?): ZordPassiveTotals {
        if (owned == null || !owned.unlocked) {
            return ZordPassiveTotals(0, 0, 0f, 0f, 0f, 0, 0, 0f, 0L, 0)
        }
        val passives = passivesFor(zordId)
        val shardScale = duplicateShardPassiveScale(owned)
        val shardBoostPct = ((shardScale - 1.0f) * 100f).roundToInt()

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
                val mult = (1.0f + (tier - 1) * 0.25f) * shardScale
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
            duplicateShards = owned.shards.coerceAtLeast(0L),
            shardBoostPct = shardBoostPct,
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
        ZordCombinationDef(
            id = "combo_shogun_megafalconzord",
            name = "Shogun Mega Falconzord",
            subtitle = "Shogun Megazord + White Falconzord • Rank 100 Winged Samurai",
            requiredZordIds = listOf("zord_shogun_megazord", "zord_white_falcon"),
            requiredRank = ZordMasteryCatalog.MAX_ZORD_RANK,
            season = RangerSeason.MMPR,
            primaryColor = Color(0xFFDC2626),
            accentColor = Color.White,
            role = "Winged Shogun Titan",
            combinedHpMultiplier = 1.30f,
            combinedAtkMultiplier = 1.38f,
            combinedDefMultiplier = 1.28f,
            bonusSpd = 16,
            bonusChargePerTurn = 8,
            physicalStrike = ZordSkill(
                name = "Falcon-Shogun Aerial Dive",
                type = ZordAttackType.PHYSICAL_STRIKE,
                chargeCost = 0,
                chargeGain = 28,
                multiplier = 1.30f,
                breaksGuard = true,
                description = "Supersonic winged samurai strike shattering Kaiju Guard (+28 Charge).",
            ),
            beamCannon = ZordSkill(
                name = "Wingtip Barrage & Fire Volley",
                type = ZordAttackType.BEAM_CANNON,
                chargeCost = 40,
                chargeGain = 0,
                multiplier = 2.00f,
                breaksGuard = true,
                inflictsBurn = true,
                description = "Synchronized White Falcon wingtip missiles and Five-Shogunzord plasma fire.",
            ),
            finisher = ZordSkill(
                name = "Blazing Falcon Fire Saber!",
                type = ZordAttackType.MEGAZORD_FINISHER,
                chargeCost = 100,
                chargeGain = 0,
                multiplier = 3.45f,
                breaksGuard = true,
                inflictsBurn = true,
                description = "Soars aloft on radiant white wings to cleave giant foes with the incandescent Fire Saber.",
            ),
            loreNote = "Canonical Ninja Zord combination: White Falconzord docks to Shogun Megazord's back once both Zords reach Rank 100.",
        ),
        ZordCombinationDef(
            id = "combo_ninja_thunder_megazord",
            name = "Thunder Megazord",
            subtitle = "Crimson Beetle Zord + Navy Beetle Zord • Rank 100 Combined Megazord",
            requiredZordIds = listOf("zord_crimson_beetle", "zord_navy_beetle"),
            requiredRank = ZordMasteryCatalog.MAX_ZORD_RANK,
            season = RangerSeason.NINJA_STORM,
            primaryColor = Color(0xFF991B1B),
            accentColor = Color(0xFF1D4ED8),
            role = "Thunder Academy Megazord",
            combinedHpMultiplier = 1.34f,
            combinedAtkMultiplier = 1.38f,
            combinedDefMultiplier = 1.32f,
            bonusSpd = 14,
            bonusChargePerTurn = 9,
            physicalStrike = ZordSkill(
                name = "Thunder Megazord Horn Crusher",
                type = ZordAttackType.PHYSICAL_STRIKE,
                chargeCost = 0,
                chargeGain = 28,
                multiplier = 1.32f,
                breaksGuard = true,
                description = "Armored beetle-crest ram shattering Kaiju Guard (+28 Charge).",
            ),
            beamCannon = ZordSkill(
                name = "Twin Beetle Megavolt Barrage",
                type = ZordAttackType.BEAM_CANNON,
                chargeCost = 40,
                chargeGain = 0,
                multiplier = 2.02f,
                breaksGuard = true,
                inflictsBurn = true,
                description = "Fires crimson and cobalt lightning beams from twin shoulder cannons.",
            ),
            finisher = ZordSkill(
                name = "Thunder Storm Beetle Cleave!",
                type = ZordAttackType.MEGAZORD_FINISHER,
                chargeCost = 100,
                chargeGain = 0,
                multiplier = 3.50f,
                breaksGuard = true,
                inflictsBurn = true,
                description = "Ignites the Thunder Power Sphere and delivers a colossal twin-beetle megavolt finisher!",
            ),
            loreNote = "Canonical Ninja Storm combination: Crimson Beetle Zord and Navy Beetle Zord combine into the Thunder Megazord at Rank 100 without ever consuming or disabling either individual Zord.",
        ),
        ZordCombinationDef(
            id = "combo_super_zeo_megazord",
            name = "Super Zeo Megazord",
            subtitle = "Super Zeo Zords I–V • Rank 100 Five-Zord Combined Form",
            requiredZordIds = listOf(
                "zord_super_zeo_1",
                "zord_super_zeo_2",
                "zord_super_zeo_3",
                "zord_super_zeo_4",
                "zord_super_zeo_5",
            ),
            requiredRank = ZordMasteryCatalog.MAX_ZORD_RANK,
            season = RangerSeason.ZEO,
            primaryColor = Color(0xFFDC2626),
            accentColor = MorphinGold,
            role = "Five-Gem Combined Super Zeo Titan",
            combinedHpMultiplier = 1.40f,
            combinedAtkMultiplier = 1.42f,
            combinedDefMultiplier = 1.38f,
            bonusSpd = 16,
            bonusChargePerTurn = 10,
            physicalStrike = ZordSkill(
                name = "Twin Super Zeo Saber Cleave",
                type = ZordAttackType.PHYSICAL_STRIKE,
                chargeCost = 0,
                chargeGain = 30,
                multiplier = 1.34f,
                breaksGuard = true,
                description = "Dual Super Zeo Sabers slash in a golden five-gem cross arc (+30 Charge).",
            ),
            beamCannon = ZordSkill(
                name = "Five-Gem Geometric Chest Surge",
                type = ZordAttackType.BEAM_CANNON,
                chargeCost = 40,
                chargeGain = 0,
                multiplier = 2.12f,
                breaksGuard = true,
                inflictsBurn = true,
                description = "Channels all five Super Zeo Gems into a prismatic Triforian beam barrage.",
            ),
            finisher = ZordSkill(
                name = "Super Zeo Megazord Saber Cross-Slash!",
                type = ZordAttackType.MEGAZORD_FINISHER,
                chargeCost = 100,
                chargeGain = 0,
                multiplier = 3.78f,
                breaksGuard = true,
                inflictsBurn = true,
                description = "Unites Super Zeo Zords I–V at Rank 100 for a cosmic twin-saber X-slash finisher!",
            ),
            loreNote = "Canonical Zeo 5-Zord combination: Reaching Level 100 across all 5 individual Super Zeo Zords (I–V) unlocks the Combined Super Zeo Megazord form!",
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
            owned != null &&
                owned.unlocked &&
                owned.level >= combo.requiredRank.toLong() &&
                ZordTransformationCatalog.isFormCompatibleForCombination(reqId, owned)
        }
    }

    fun eligibleCombinations(ownedZords: List<OwnedZord>): List<ZordCombinationDef> =
        allCombinations.filter { isCombinationEligible(it, ownedZords) }

    /**
     * Converts an eligible [ZordCombinationDef] into a deployable [ZordDef] and merged [ZordComputedStats]
     * using dynamic `(Lv_A + Lv_B + ...)/N` mapped onto [AdditiveStatPipeline] without creating any
     * duplicate [OwnedZord] rows in persistence or mutating component Zord progression.
     */
    fun buildCombinedStats(
        combo: ZordCombinationDef,
        ownedZords: List<OwnedZord>,
        squadIds: List<String>,
    ): Pair<ZordDef, ZordComputedStats> {
        val componentCount = combo.requiredZordIds.size.coerceAtLeast(1)
        val presentOwned = combo.requiredZordIds.mapNotNull { id -> ownedZords.find { it.zordId == id } }
        val dynamicLevel = combo.requiredZordIds.map { id ->
            (ownedZords.find { it.zordId == id }?.level ?: combo.requiredRank.toLong())
                .toInt()
                .coerceIn(1, ZordMasteryCatalog.MAX_ZORD_RANK)
        }.average().roundToInt().coerceIn(1, ZordMasteryCatalog.MAX_ZORD_RANK)

        val avgStars = if (presentOwned.isNotEmpty()) {
            presentOwned.map { it.stars.toInt() }.average().roundToInt().toLong().coerceIn(1L, 5L)
        } else 1L
        val maxPrestige = presentOwned.maxOfOrNull { it.prestigeLevel } ?: 0L
        val avgReactor = if (presentOwned.isNotEmpty()) {
            presentOwned.map { it.reactorTier.toInt() }.average().roundToInt().toLong().coerceAtLeast(1L)
        } else 1L
        val avgChassis = if (presentOwned.isNotEmpty()) {
            presentOwned.map { it.chassisTier.toInt() }.average().roundToInt().toLong().coerceAtLeast(1L)
        } else 1L

        // Ephemeral in-memory projection only — NEVER stored as a duplicate OwnedZord entry
        val syntheticOwned = OwnedZord(
            zordId = combo.id,
            unlocked = true,
            level = dynamicLevel.toLong(),
            stars = avgStars,
            prestigeLevel = maxPrestige,
            reactorTier = avgReactor,
            chassisTier = avgChassis,
        )

        var totalCompHp = 0
        var totalCompAtk = 0
        var totalCompDef = 0
        var totalCompSpd = 0
        combo.requiredZordIds.forEach { reqId ->
            val compBonus = ZordComponentCatalog.aggregateBonuses(reqId, ownedZords.find { it.zordId == reqId })
            totalCompHp += compBonus.hp
            totalCompAtk += compBonus.atk
            totalCompDef += compBonus.def
            totalCompSpd += compBonus.spd
        }
        val avgCompHp = (totalCompHp.toFloat() / componentCount.toFloat()).roundToInt()
        val avgCompAtk = (totalCompAtk.toFloat() / componentCount.toFloat()).roundToInt()
        val avgCompDef = (totalCompDef.toFloat() / componentCount.toFloat()).roundToInt()
        val avgCompSpd = (totalCompSpd.toFloat() / componentCount.toFloat()).roundToInt()

        val componentPassives = combo.requiredZordIds.mapNotNull { reqId ->
            GameCatalog.getZord(reqId)?.let { def -> ZordSynergyCatalog.evaluatePassive(def, squadIds) }
        }
        val mergedCockpitPassive = if (componentPassives.isNotEmpty()) {
            ZordPassiveBonus(
                zordId = combo.id,
                title = "${combo.name} Rank $dynamicLevel Sync",
                summary = combo.subtitle,
                assignedPilotsActive = componentPassives.flatMap { it.assignedPilotsActive }.distinct(),
                seasonTeamCount = componentPassives.maxOf { it.seasonTeamCount },
                isPilotBonusActive = componentPassives.any { it.isPilotBonusActive },
                isTeamBonusActive = componentPassives.any { it.isTeamBonusActive },
                hpBonusPct = componentPassives.maxOf { it.hpBonusPct },
                atkBonusPct = componentPassives.maxOf { it.atkBonusPct },
                defBonusPct = componentPassives.maxOf { it.defBonusPct },
                spdBonus = componentPassives.maxOf { it.spdBonus },
                bonusChargePerTurn = componentPassives.maxOf { it.bonusChargePerTurn },
            )
        } else {
            null
        }

        // Additive combination multipliers & averaged component upgrades routed through AdditiveStatPipeline
        val hpBonusPct = (combo.combinedHpMultiplier - 1f).coerceAtLeast(0f)
        val atkBonusPct = (combo.combinedAtkMultiplier - 1f).coerceAtLeast(0f)
        val defBonusPct = (combo.combinedDefMultiplier - 1f).coerceAtLeast(0f)
        val extraModifiers = AdditiveStatModifiers(
            hpPct = hpBonusPct,
            attackPct = atkBonusPct,
            rangedAttackPct = atkBonusPct,
            specialAttackPct = atkBonusPct + 0.04f,
            defensePct = defBonusPct,
            rangedDefensePct = defBonusPct,
            specialDefensePct = defBonusPct + 0.04f,
            speedFlat = combo.bonusSpd + avgCompSpd,
            accuracyFlat = 6,
            hpFlat = avgCompHp,
            attackFlat = avgCompAtk,
            rangedAttackFlat = avgCompAtk,
            specialAttackFlat = avgCompAtk,
            defenseFlat = avgCompDef,
            rangedDefenseFlat = avgCompDef,
            specialDefenseFlat = avgCompDef,
        )

        val finalStats = AdditiveStatPipeline.computeZordStats(
            zordId = combo.id,
            owned = syntheticOwned,
            passiveBonus = mergedCockpitPassive,
            extraModifiers = extraModifiers,
        )
        val finalPower = finalStats.combatPower

        val syntheticDef = ZordDef(
            id = combo.id,
            name = combo.name,
            season = combo.season,
            color = combo.primaryColor,
            accentColor = combo.accentColor,
            role = combo.role,
            baseHp = finalStats.hp,
            baseAtk = finalStats.attack,
            baseDef = finalStats.defense,
            unlockShards = 0,
            physicalStrike = combo.physicalStrike,
            beamCannon = combo.beamCannon,
            finisher = combo.finisher,
        )
        return syntheticDef to ZordComputedStats(
            hp = finalStats.hp,
            atk = finalStats.attack,
            def = finalStats.defense,
            spd = finalStats.speed,
            accuracy = finalStats.accuracy,
            rangedAtk = finalStats.rangedAttack,
            rangedDef = finalStats.rangedDefense,
            specialAtk = finalStats.specialAttack,
            specialDef = finalStats.specialDefense,
            power = finalPower,
        )
    }
}
