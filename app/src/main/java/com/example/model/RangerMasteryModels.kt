package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet
import kotlin.math.roundToInt

/**
 * Passive statistical milestone unlocked at every 10 Ranger levels (Lv 10..100).
 */
data class RangerLevelMilestoneDef(
    val levelRequired: Int,
    val title: String,
    val hpBonusPct: Float = 0f,
    val atkBonusPct: Float = 0f,
    val defBonusPct: Float = 0f,
    val spdBonus: Int = 0,
    val critBonusPct: Int = 0,
    val startEpBonus: Int = 0,
    val summary: String,
)

/**
 * Distinct combat trigger archetype for Level 50 & Level 100 unique Ranger abilities.
 */
enum class UniqueAbilityMechanic {
    OPENING_SHIELD,
    TURN_EP_SURGE,
    CRIT_LIFESTEAL,
    ARMOR_PIERCE,
    STATUS_AMPLIFY,
    SPEED_EXECUTION,
    TEAM_AURA_ATK,
    TEAM_AURA_DEF,
    BURN_DETONATE,
    LOW_HP_RESOLVE,
    MULTI_HIT_ECHO,
    COUNTER_BARRIER,
}

/**
 * Unique Ranger identity ability unlocked at Level 50 or Level 100.
 */
data class RangerUniqueAbilityDef(
    val id: String,
    val rangerId: String,
    val unlockLevel: Int,
    val name: String,
    val tagline: String,
    val description: String,
    val mechanic: UniqueAbilityMechanic,
    val accentColor: Color,
    val hpBonusPct: Float = 0f,
    val atkBonusPct: Float = 0f,
    val defBonusPct: Float = 0f,
    val spdBonus: Int = 0,
    val critBonusPct: Int = 0,
    val startEpBonus: Int = 0,
    val armorPiercePct: Float = 0f,
    val lifestealPct: Float = 0f,
    val turnEpRegen: Int = 0,
    val bonusDamagePct: Float = 0f,
    val grantOpeningShield: Boolean = false,
)

/**
 * Aggregated stat & combat modifiers earned from Ranger character level milestones (10..100)
 * plus unlocked Level 50 and Level 100 unique Ranger abilities.
 * Kept strictly separate from Signature Weapon, Move Rank, and Zord progression.
 */
data class RangerMasteryBonuses(
    val level: Int,
    val unlockedMilestones: List<RangerLevelMilestoneDef>,
    val level50Ability: RangerUniqueAbilityDef,
    val level100Ability: RangerUniqueAbilityDef,
    val isLevel50Unlocked: Boolean,
    val isLevel100Unlocked: Boolean,
    val totalHpBonusPct: Float,
    val totalAtkBonusPct: Float,
    val totalDefBonusPct: Float,
    val totalSpdBonus: Int,
    val totalCritBonusPct: Int,
    val totalStartEpBonus: Int,
    val armorPiercePct: Float,
    val lifestealPct: Float,
    val turnEpRegen: Int,
    val bonusDamagePct: Float,
    val grantOpeningShield: Boolean,
)

object RangerMasteryCatalog {
    const val MAX_RANGER_LEVEL: Int = 100
    const val UNIQUE_ABILITY_1_LEVEL: Int = 50
    const val UNIQUE_ABILITY_2_LEVEL: Int = 100

    /**
     * Passive statistical milestones unlocked every 10 levels up to Level 100.
     */
    val levelMilestones: List<RangerLevelMilestoneDef> = listOf(
        RangerLevelMilestoneDef(
            levelRequired = 10,
            title = "Morphin Calibration",
            hpBonusPct = 0.04f,
            atkBonusPct = 0.03f,
            summary = "+4% HP • +3% ATK",
        ),
        RangerLevelMilestoneDef(
            levelRequired = 20,
            title = "Grid Fortification",
            defBonusPct = 0.05f,
            spdBonus = 3,
            summary = "+5% DEF • +3 SPD",
        ),
        RangerLevelMilestoneDef(
            levelRequired = 30,
            title = "Tactical Precision",
            atkBonusPct = 0.05f,
            critBonusPct = 3,
            summary = "+5% ATK • +3% CRIT",
        ),
        RangerLevelMilestoneDef(
            levelRequired = 40,
            title = "Command Overcharge",
            hpBonusPct = 0.06f,
            startEpBonus = 6,
            summary = "+6% HP • +6 Start EP",
        ),
        RangerLevelMilestoneDef(
            levelRequired = 50,
            title = "Ranger Awakening",
            atkBonusPct = 0.06f,
            defBonusPct = 0.05f,
            spdBonus = 4,
            summary = "+6% ATK • +5% DEF • +4 SPD • Lv.50 Ability",
        ),
        RangerLevelMilestoneDef(
            levelRequired = 60,
            title = "Morphin Resilience",
            hpBonusPct = 0.07f,
            defBonusPct = 0.06f,
            summary = "+7% HP • +6% DEF",
        ),
        RangerLevelMilestoneDef(
            levelRequired = 70,
            title = "Hyper-Strike Edge",
            atkBonusPct = 0.07f,
            critBonusPct = 4,
            summary = "+7% ATK • +4% CRIT",
        ),
        RangerLevelMilestoneDef(
            levelRequired = 80,
            title = "Grid Velocity Surge",
            spdBonus = 6,
            startEpBonus = 8,
            summary = "+6 SPD • +8 Start EP",
        ),
        RangerLevelMilestoneDef(
            levelRequired = 90,
            title = "Veteran Mastery",
            hpBonusPct = 0.08f,
            atkBonusPct = 0.08f,
            defBonusPct = 0.07f,
            summary = "+8% HP • +8% ATK • +7% DEF",
        ),
        RangerLevelMilestoneDef(
            levelRequired = 100,
            title = "Grid Legend Ascension",
            hpBonusPct = 0.10f,
            atkBonusPct = 0.10f,
            defBonusPct = 0.08f,
            spdBonus = 6,
            critBonusPct = 5,
            startEpBonus = 10,
            summary = "+10% HP/ATK • +8% DEF • +6 SPD • +5% CRIT • Lv.100 Apex Ability",
        ),
    )

    /**
     * Smooth Level 1..100 coin training cost so players can steadily climb to 100 without walls.
     */
    fun coinCostForNextLevel(currentLevel: Int): Long {
        val clamped = currentLevel.coerceIn(1, MAX_RANGER_LEVEL - 1)
        val tierPremium = (clamped / 10) * 65L
        return 90L + clamped * 42L + tierPremium
    }

    /**
     * Unique Level 50 and Level 100 abilities tailored individually to all 18 Rangers' lore,
     * color identity, and team role.
     */
    private val uniqueAbilitiesByRanger: Map<String, Pair<RangerUniqueAbilityDef, RangerUniqueAbilityDef>> = mapOf(
        "mmpr_red" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_mmpr_red_50",
                rangerId = "mmpr_red",
                unlockLevel = 50,
                name = "Tyranno Vanguard Command",
                tagline = "MMPR Leader Presence",
                description = "Starts battle with +12 EP and gains +10% ATK & +8% armor penetration on Power Sword strikes.",
                mechanic = UniqueAbilityMechanic.ARMOR_PIERCE,
                accentColor = RangerCrimson,
                atkBonusPct = 0.10f,
                startEpBonus = 12,
                armorPiercePct = 0.08f,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_mmpr_red_100",
                rangerId = "mmpr_red",
                unlockLevel = 100,
                name = "Crimson Power Coin Sovereignty",
                tagline = "Mighty Morphin Apex",
                description = "Generates +8 EP every turn, pierces 16% enemy DEF, and deals +18% bonus damage against bosses & frontline guards.",
                mechanic = UniqueAbilityMechanic.TEAM_AURA_ATK,
                accentColor = MorphinGold,
                atkBonusPct = 0.15f,
                hpBonusPct = 0.10f,
                turnEpRegen = 8,
                armorPiercePct = 0.16f,
                bonusDamagePct = 0.18f,
            ),
        ),
        "mmpr_green" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_mmpr_green_50",
                rangerId = "mmpr_green",
                unlockLevel = 50,
                name = "Dragon Shield Resonance",
                tagline = "Golden Armor Ward",
                description = "Enters combat wrapped in Dragon Shield, boosting CRIT by +8% and DEF by +12%.",
                mechanic = UniqueAbilityMechanic.OPENING_SHIELD,
                accentColor = DragonEmerald,
                defBonusPct = 0.12f,
                critBonusPct = 8,
                grantOpeningShield = true,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_mmpr_green_100",
                rangerId = "mmpr_green",
                unlockLevel = 100,
                name = "Emerald Legend Dragon Fury",
                tagline = "Sixth Ranger Apex",
                description = "Critical strikes drain 14% HP as combat vitality while adding +20% bonus strike damage and +10% CRIT.",
                mechanic = UniqueAbilityMechanic.CRIT_LIFESTEAL,
                accentColor = MorphinGold,
                atkBonusPct = 0.16f,
                critBonusPct = 10,
                lifestealPct = 0.14f,
                bonusDamagePct = 0.20f,
            ),
        ),
        "mmpr_blue" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_mmpr_blue_50",
                rangerId = "mmpr_blue",
                unlockLevel = 50,
                name = "Tricera Logic Matrix",
                tagline = "Tactical Genius",
                description = "Restores +10 EP at the start of each turn and boosts DEF by +12%.",
                mechanic = UniqueAbilityMechanic.TURN_EP_SURGE,
                accentColor = RangerBlue,
                defBonusPct = 0.12f,
                turnEpRegen = 10,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_mmpr_blue_100",
                rangerId = "mmpr_blue",
                unlockLevel = 100,
                name = "Morphin Grid Architect",
                tagline = "Blue Tricera Apex",
                description = "Starts combat with Grid Shield, +15 Start EP, +15% HP/DEF, and amplifies tactical team skills by +14%.",
                mechanic = UniqueAbilityMechanic.TEAM_AURA_DEF,
                accentColor = CyberCyan,
                hpBonusPct = 0.15f,
                defBonusPct = 0.15f,
                startEpBonus = 15,
                bonusDamagePct = 0.14f,
                grantOpeningShield = true,
            ),
        ),
        "mmpr_ninjor" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_mmpr_ninjor_50",
                rangerId = "mmpr_ninjor",
                unlockLevel = 50,
                name = "Temple Battle Mode Shift",
                tagline = "Sacred Blade Tempo",
                description = "Boosts SPD by +10 and adds +14% multi-hit echo damage to all melee flurries.",
                mechanic = UniqueAbilityMechanic.MULTI_HIT_ECHO,
                accentColor = CyberCyan,
                spdBonus = 10,
                atkBonusPct = 0.08f,
                bonusDamagePct = 0.14f,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_mmpr_ninjor_100",
                rangerId = "mmpr_ninjor",
                unlockLevel = 100,
                name = "Creator of the Power Coins",
                tagline = "Desert Temple Apex",
                description = "Pierces 18% enemy DEF, recovers +10 EP/turn, and siphons 12% of katana damage back as HP.",
                mechanic = UniqueAbilityMechanic.ARMOR_PIERCE,
                accentColor = MorphinGold,
                atkBonusPct = 0.16f,
                spdBonus = 8,
                turnEpRegen = 10,
                armorPiercePct = 0.18f,
                lifestealPct = 0.12f,
            ),
        ),
        "dino_red" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_dino_red_50",
                rangerId = "dino_red",
                unlockLevel = 50,
                name = "Tyranno Flame Ignition",
                tagline = "Red Dino Gem",
                description = "Ignites attacks for +14% bonus damage against burning targets and +8% ATK.",
                mechanic = UniqueAbilityMechanic.BURN_DETONATE,
                accentColor = Color(0xFFD90429),
                atkBonusPct = 0.08f,
                bonusDamagePct = 0.14f,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_dino_red_100",
                rangerId = "dino_red",
                unlockLevel = 100,
                name = "Red Dino Gem Apex",
                tagline = "Tyranno Armor Apex",
                description = "Unleashes +22% bonus combat damage, +14% ATK, +10% CRIT, and enters battle with Dino Gem Guard.",
                mechanic = UniqueAbilityMechanic.BURN_DETONATE,
                accentColor = MorphinGold,
                atkBonusPct = 0.14f,
                critBonusPct = 10,
                bonusDamagePct = 0.22f,
                grantOpeningShield = true,
            ),
        ),
        "dino_black" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_dino_black_50",
                rangerId = "dino_black",
                unlockLevel = 50,
                name = "Brachio Mentor Bastion",
                tagline = "Black Dino Gem",
                description = "Begins battle with Grid Shield and bolsters max HP by +14% and DEF by +12%.",
                mechanic = UniqueAbilityMechanic.OPENING_SHIELD,
                accentColor = MorphinGold,
                hpBonusPct = 0.14f,
                defBonusPct = 0.12f,
                grantOpeningShield = true,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_dino_black_100",
                rangerId = "dino_black",
                unlockLevel = 100,
                name = "Dr. Oliver's Eternal Resolve",
                tagline = "Legendary Mentor Apex",
                description = "Restores 10% damage dealt as vitality, grants +18% HP/DEF, and generates +8 EP per turn.",
                mechanic = UniqueAbilityMechanic.LOW_HP_RESOLVE,
                accentColor = DragonEmerald,
                hpBonusPct = 0.18f,
                defBonusPct = 0.18f,
                turnEpRegen = 8,
                lifestealPct = 0.10f,
            ),
        ),
        "dino_yellow" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_dino_yellow_50",
                rangerId = "dino_yellow",
                unlockLevel = 50,
                name = "Ptera Screaming Tempo",
                tagline = "Yellow Dino Gem",
                description = "Accelerates SPD by +12 and boosts CRIT by +8% for relentless aerial turns.",
                mechanic = UniqueAbilityMechanic.SPEED_EXECUTION,
                accentColor = RangerYellow,
                spdBonus = 12,
                critBonusPct = 8,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_dino_yellow_100",
                rangerId = "dino_yellow",
                unlockLevel = 100,
                name = "Supersonic Ptera Crescendo",
                tagline = "Sonic Wave Apex",
                description = "Grants +15 Start EP, +12 SPD, +12% ATK, and +18% bonus sonic damage on multi-hit skills.",
                mechanic = UniqueAbilityMechanic.MULTI_HIT_ECHO,
                accentColor = MorphinGold,
                atkBonusPct = 0.12f,
                spdBonus = 12,
                startEpBonus = 15,
                bonusDamagePct = 0.18f,
            ),
        ),
        "spd_red" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_spd_red_50",
                rangerId = "spd_red",
                unlockLevel = 50,
                name = "B-Squad Phase Reflex",
                tagline = "Genetic Phasing",
                description = "Phases past enemy cover to pierce 12% DEF and adds +8 SPD.",
                mechanic = UniqueAbilityMechanic.ARMOR_PIERCE,
                accentColor = Color(0xFFEF233C),
                spdBonus = 8,
                armorPiercePct = 0.12f,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_spd_red_100",
                rangerId = "spd_red",
                unlockLevel = 100,
                name = "S.P.D. SWAT Enforcer Mode",
                tagline = "Delta Enforcer Apex",
                description = "Starts battle with +14 EP, +16% ATK, +18% armor pierce, and +18% multi-hit plasma output.",
                mechanic = UniqueAbilityMechanic.MULTI_HIT_ECHO,
                accentColor = CyberCyan,
                atkBonusPct = 0.16f,
                startEpBonus = 14,
                armorPiercePct = 0.18f,
                bonusDamagePct = 0.18f,
            ),
        ),
        "spd_shadow" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_spd_shadow_50",
                rangerId = "spd_shadow",
                unlockLevel = 50,
                name = "Sirian Commander's Edge",
                tagline = "Shadow Saber Mastery",
                description = "Sharpens lethal execution with +10% CRIT and +12% armor penetration.",
                mechanic = UniqueAbilityMechanic.SPEED_EXECUTION,
                accentColor = CyberCyan,
                critBonusPct = 10,
                armorPiercePct = 0.12f,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_spd_shadow_100",
                rangerId = "spd_shadow",
                unlockLevel = 100,
                name = "Final Judgment: 100-Blade Verdict",
                tagline = "Anubis Cruger Apex",
                description = "Deals +24% bonus slash damage, pierces 20% DEF, adds +12% CRIT, and drains 10% HP on strikes.",
                mechanic = UniqueAbilityMechanic.CRIT_LIFESTEAL,
                accentColor = MorphinGold,
                atkBonusPct = 0.18f,
                critBonusPct = 12,
                armorPiercePct = 0.20f,
                lifestealPct = 0.10f,
                bonusDamagePct = 0.24f,
            ),
        ),
        "spd_blue" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_spd_blue_50",
                rangerId = "spd_blue",
                unlockLevel = 50,
                name = "Hardlight Forcefield Projection",
                tagline = "Tactical Containment",
                description = "Deploys opening Forcefield Shield and raises DEF by +16% and HP by +10%.",
                mechanic = UniqueAbilityMechanic.COUNTER_BARRIER,
                accentColor = RangerBlue,
                hpBonusPct = 0.10f,
                defBonusPct = 0.16f,
                grantOpeningShield = true,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_spd_blue_100",
                rangerId = "spd_blue",
                unlockLevel = 100,
                name = "S.P.D. Commander Aegis Protocol",
                tagline = "Delta Blue Apex",
                description = "Regenerates +10 EP/turn, reinforces HP & DEF by +18%, and deals +14% counter-force damage.",
                mechanic = UniqueAbilityMechanic.TEAM_AURA_DEF,
                accentColor = CyberCyan,
                hpBonusPct = 0.18f,
                defBonusPct = 0.18f,
                turnEpRegen = 10,
                bonusDamagePct = 0.14f,
            ),
        ),
        "ninja_red" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_ninja_red_50",
                rangerId = "ninja_red",
                unlockLevel = 50,
                name = "Wind Hawk Air Walk",
                tagline = "Wind Academy Prodigy",
                description = "Accelerates SPD by +14 and increases Hawk Blaster & Ninja Sword damage by +13%.",
                mechanic = UniqueAbilityMechanic.SPEED_EXECUTION,
                accentColor = Color(0xFFE53935),
                spdBonus = 14,
                bonusDamagePct = 0.13f,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_ninja_red_100",
                rangerId = "ninja_red",
                unlockLevel = 100,
                name = "Wind Hawk Hurricane Sovereign",
                tagline = "Element of Air Apex",
                description = "Generates +10 EP every turn, adds +12 SPD, +16% ATK, and +20% bonus gale damage.",
                mechanic = UniqueAbilityMechanic.MULTI_HIT_ECHO,
                accentColor = MorphinGold,
                atkBonusPct = 0.16f,
                spdBonus = 12,
                turnEpRegen = 10,
                bonusDamagePct = 0.20f,
            ),
        ),
        "ninja_blue" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_ninja_blue_50",
                rangerId = "ninja_blue",
                unlockLevel = 50,
                name = "Liquid Motion Mastery",
                tagline = "Element of Water",
                description = "Starts combat with +12 EP, +12% DEF, and +10 SPD through fluid Wind Academy footwork.",
                mechanic = UniqueAbilityMechanic.TURN_EP_SURGE,
                accentColor = Color(0xFF0EA5E9),
                defBonusPct = 0.12f,
                spdBonus = 10,
                startEpBonus = 12,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_ninja_blue_100",
                rangerId = "ninja_blue",
                unlockLevel = 100,
                name = "Oceanic Dolphin Sovereign",
                tagline = "Blue Wind Apex",
                description = "Restores +12 EP/turn, bolsters HP & DEF by +16%, and channels +16% tidal damage with 12% drain.",
                mechanic = UniqueAbilityMechanic.TEAM_AURA_DEF,
                accentColor = CyberCyan,
                hpBonusPct = 0.16f,
                defBonusPct = 0.16f,
                turnEpRegen = 12,
                lifestealPct = 0.12f,
                bonusDamagePct = 0.16f,
            ),
        ),
        "ninja_crimson" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_ninja_crimson_50",
                rangerId = "ninja_crimson",
                unlockLevel = 50,
                name = "Crimson Beetle Vanguard",
                tagline = "Thunder Academy Leader",
                description = "Channels scarlet voltage for +14% ATK, +8% CRIT, and +12% armor penetration on horn strikes.",
                mechanic = UniqueAbilityMechanic.ARMOR_PIERCE,
                accentColor = Color(0xFF991B1B),
                atkBonusPct = 0.14f,
                critBonusPct = 8,
                armorPiercePct = 0.12f,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_ninja_crimson_100",
                rangerId = "ninja_crimson",
                unlockLevel = 100,
                name = "Crimson Thunder Sovereign",
                tagline = "Horned Beetle Apex",
                description = "Enters battle with Crimson Shield, boosts ATK by +18%, pierces 20% DEF, and deals +20% thunder damage.",
                mechanic = UniqueAbilityMechanic.CRIT_LIFESTEAL,
                accentColor = MorphinGold,
                atkBonusPct = 0.18f,
                defBonusPct = 0.12f,
                armorPiercePct = 0.20f,
                lifestealPct = 0.10f,
                bonusDamagePct = 0.20f,
                grantOpeningShield = true,
            ),
        ),
        "ninja_navy" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_ninja_navy_50",
                rangerId = "ninja_navy",
                unlockLevel = 50,
                name = "Thunder Academy Overcharge",
                tagline = "Stag Beetle Volt",
                description = "Stores voltaic charge for +10 Start EP, +10% DEF, and +10% armor pierce.",
                mechanic = UniqueAbilityMechanic.ARMOR_PIERCE,
                accentColor = Color(0xFF2979FF),
                defBonusPct = 0.10f,
                startEpBonus = 10,
                armorPiercePct = 0.10f,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_ninja_navy_100",
                rangerId = "ninja_navy",
                unlockLevel = 100,
                name = "Megavolt Stag Sovereign",
                tagline = "Thunder Shinobi Apex",
                description = "Starts combat with Shield, boosts ATK & DEF by +16%, and deals +18% high-voltage bonus damage.",
                mechanic = UniqueAbilityMechanic.COUNTER_BARRIER,
                accentColor = CyberCyan,
                atkBonusPct = 0.16f,
                defBonusPct = 0.16f,
                bonusDamagePct = 0.18f,
                grantOpeningShield = true,
            ),
        ),
        "ninja_yellow" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_ninja_yellow_50",
                rangerId = "ninja_yellow",
                unlockLevel = 50,
                name = "Earth Ninja Bedrock Stance",
                tagline = "Element of Earth",
                description = "Fortifies max HP by +16%, DEF by +14%, and begins battle with Earth Shield.",
                mechanic = UniqueAbilityMechanic.OPENING_SHIELD,
                accentColor = RangerYellow,
                hpBonusPct = 0.16f,
                defBonusPct = 0.14f,
                grantOpeningShield = true,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_ninja_yellow_100",
                rangerId = "ninja_yellow",
                unlockLevel = 100,
                name = "Tectonic Lion Juggernaut",
                tagline = "Yellow Wind Apex",
                description = "Crushes 18% enemy DEF, absorbs 12% damage dealt as HP, and bolsters HP & ATK by +15%.",
                mechanic = UniqueAbilityMechanic.LOW_HP_RESOLVE,
                accentColor = MorphinGold,
                hpBonusPct = 0.15f,
                atkBonusPct = 0.15f,
                armorPiercePct = 0.18f,
                lifestealPct = 0.12f,
            ),
        ),
        "mystic_red" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_mystic_red_50",
                rangerId = "mystic_red",
                unlockLevel = 50,
                name = "Briarwood Flame Conduit",
                tagline = "The Light's Heir",
                description = "Generates +10 EP/turn and amplifies fiery spell-blade attacks by +14%.",
                mechanic = UniqueAbilityMechanic.BURN_DETONATE,
                accentColor = Color(0xFFE5383B),
                turnEpRegen = 10,
                bonusDamagePct = 0.14f,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_mystic_red_100",
                rangerId = "mystic_red",
                unlockLevel = 100,
                name = "Red Dragon Fire Ranger",
                tagline = "Mystic Legend Apex",
                description = "Unleashes +22% arcane fire damage, +16% ATK, +12 Start EP, and siphons 10% flame vitality.",
                mechanic = UniqueAbilityMechanic.BURN_DETONATE,
                accentColor = MorphinGold,
                atkBonusPct = 0.16f,
                startEpBonus = 12,
                lifestealPct = 0.10f,
                bonusDamagePct = 0.22f,
            ),
        ),
        "mystic_gold" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_mystic_gold_50",
                rangerId = "mystic_gold",
                unlockLevel = 50,
                name = "Solaris Astral Sanctuary",
                tagline = "Ancient Mystic Knight",
                description = "Enters battle with Golden Shield, +12 Start EP, and +14% DEF.",
                mechanic = UniqueAbilityMechanic.OPENING_SHIELD,
                accentColor = MorphinGold,
                defBonusPct = 0.14f,
                startEpBonus = 12,
                grantOpeningShield = true,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_mystic_gold_100",
                rangerId = "mystic_gold",
                unlockLevel = 100,
                name = "Sun-Forged Grand Sorcerer",
                tagline = "Solaris Knight Apex",
                description = "Restores +12 EP every turn, grants +18% HP & DEF, and empowers radiant spells with +16% damage & 12% drain.",
                mechanic = UniqueAbilityMechanic.TURN_EP_SURGE,
                accentColor = ShadowViolet,
                hpBonusPct = 0.18f,
                defBonusPct = 0.18f,
                turnEpRegen = 12,
                lifestealPct = 0.12f,
                bonusDamagePct = 0.16f,
            ),
        ),
        "mystic_green" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_mystic_green_50",
                rangerId = "mystic_green",
                unlockLevel = 50,
                name = "Minotaur Verdant Roots",
                tagline = "Briarwood Guardian",
                description = "Enhances HP by +14% and recovers 10% of combat damage as regenerative vitality.",
                mechanic = UniqueAbilityMechanic.CRIT_LIFESTEAL,
                accentColor = DragonEmerald,
                hpBonusPct = 0.14f,
                lifestealPct = 0.10f,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_mystic_green_100",
                rangerId = "mystic_green",
                unlockLevel = 100,
                name = "Legend Mode Forest Titan",
                tagline = "Mystic Green Apex",
                description = "Starts battle with Shield, +18% HP, +14% ATK, +14% DEF, and +16% amplified venom & forest strikes.",
                mechanic = UniqueAbilityMechanic.STATUS_AMPLIFY,
                accentColor = MorphinGold,
                hpBonusPct = 0.18f,
                atkBonusPct = 0.14f,
                defBonusPct = 0.14f,
                bonusDamagePct = 0.16f,
                grantOpeningShield = true,
            ),
        ),
        "in_space_blue" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_in_space_blue_50",
                rangerId = "in_space_blue",
                unlockLevel = 50,
                name = "Astro Megaship Telemetry",
                tagline = "Orbital Tactician",
                description = "Calibrates orbital targeting for +12 Start EP, +10% armor pierce, and +8 SPD.",
                mechanic = UniqueAbilityMechanic.TURN_EP_SURGE,
                accentColor = RangerBlue,
                spdBonus = 8,
                startEpBonus = 12,
                armorPiercePct = 0.10f,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_in_space_blue_100",
                rangerId = "in_space_blue",
                unlockLevel = 100,
                name = "Starlight Command Overclock",
                tagline = "In Space Blue Apex",
                description = "Generates +10 EP/turn, pierces 18% enemy DEF, and amplifies tactical & Astro Axe strikes by +20%.",
                mechanic = UniqueAbilityMechanic.TEAM_AURA_ATK,
                accentColor = CyberCyan,
                atkBonusPct = 0.15f,
                defBonusPct = 0.12f,
                turnEpRegen = 10,
                armorPiercePct = 0.18f,
                bonusDamagePct = 0.20f,
            ),
        ),
        "in_space_red" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_in_space_red_50",
                rangerId = "in_space_red",
                unlockLevel = 50,
                name = "KO-35 Telekinetic Edge",
                tagline = "Andros's Focus",
                description = "Boosts CRIT by +9%, SPD by +8, and Spiral Saber attack power by +10%.",
                mechanic = UniqueAbilityMechanic.SPEED_EXECUTION,
                accentColor = RangerCrimson,
                atkBonusPct = 0.10f,
                spdBonus = 8,
                critBonusPct = 9,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_in_space_red_100",
                rangerId = "in_space_red",
                unlockLevel = 100,
                name = "Spiral Booster: KO-35 Overdrive",
                tagline = "In Space Red Apex",
                description = "Unleashes +24% combat damage, +18% ATK, +12% CRIT, +15% armor pierce, and opening Grid Shield.",
                mechanic = UniqueAbilityMechanic.ARMOR_PIERCE,
                accentColor = MorphinGold,
                atkBonusPct = 0.18f,
                critBonusPct = 12,
                armorPiercePct = 0.15f,
                bonusDamagePct = 0.24f,
                grantOpeningShield = true,
            ),
        ),
        "mmpr_white" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_mmpr_white_50",
                rangerId = "mmpr_white",
                unlockLevel = 50,
                name = "White Light Shield Resonance",
                tagline = "Saba Guardian Bond",
                description = "Starts battle with White Light Shield, +12% DEF, and +10 Start EP.",
                mechanic = UniqueAbilityMechanic.OPENING_SHIELD,
                accentColor = MorphinGold,
                defBonusPct = 0.12f,
                startEpBonus = 10,
                grantOpeningShield = true,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_mmpr_white_100",
                rangerId = "mmpr_white",
                unlockLevel = 100,
                name = "White Tiger Apex Sovereignty",
                tagline = "Pure Light Leader",
                description = "Unleashes +20% combat damage, +16% ATK, +12% HP, +8 EP/turn, and 16% armor pierce.",
                mechanic = UniqueAbilityMechanic.TEAM_AURA_ATK,
                accentColor = Color(0xFFEFF6FF),
                hpBonusPct = 0.12f,
                atkBonusPct = 0.16f,
                turnEpRegen = 8,
                armorPiercePct = 0.16f,
                bonusDamagePct = 0.20f,
            ),
        ),
        "dino_white" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_dino_white_50",
                rangerId = "dino_white",
                unlockLevel = 50,
                name = "White Dino Gem Camouflage",
                tagline = "Drago Ambush Edge",
                description = "Accelerates SPD by +12 and boosts CRIT by +10% for sudden Drago Sword strikes.",
                mechanic = UniqueAbilityMechanic.SPEED_EXECUTION,
                accentColor = RangerCrimson,
                spdBonus = 12,
                critBonusPct = 10,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_dino_white_100",
                rangerId = "dino_white",
                unlockLevel = 100,
                name = "Super Dino Drago Overdrive",
                tagline = "Drago Apex Predator",
                description = "Pierces 18% enemy DEF, drains 12% strike damage as HP, and boosts ATK by +18% & CRIT by +10%.",
                mechanic = UniqueAbilityMechanic.CRIT_LIFESTEAL,
                accentColor = MorphinGold,
                atkBonusPct = 0.18f,
                critBonusPct = 10,
                armorPiercePct = 0.18f,
                lifestealPct = 0.12f,
                bonusDamagePct = 0.18f,
            ),
        ),
        "spd_green" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_spd_green_50",
                rangerId = "spd_green",
                unlockLevel = 50,
                name = "Psychometric Aura Reading",
                tagline = "B-Squad Intuition",
                description = "Generates +10 EP every turn and bolsters DEF by +12%.",
                mechanic = UniqueAbilityMechanic.TURN_EP_SURGE,
                accentColor = DragonEmerald,
                defBonusPct = 0.12f,
                turnEpRegen = 10,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_spd_green_100",
                rangerId = "spd_green",
                unlockLevel = 100,
                name = "SWAT Psychometric Overclock",
                tagline = "Emerald Enforcer Apex",
                description = "Enters battle with Grid Shield, +14% HP/DEF, +14% ATK, and +16% amplified containment output.",
                mechanic = UniqueAbilityMechanic.STATUS_AMPLIFY,
                accentColor = CyberCyan,
                hpBonusPct = 0.14f,
                atkBonusPct = 0.14f,
                defBonusPct = 0.14f,
                bonusDamagePct = 0.16f,
                grantOpeningShield = true,
            ),
        ),
        "ninja_green" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_ninja_green_50",
                rangerId = "ninja_green",
                unlockLevel = 50,
                name = "Samurai Cyclone Agility",
                tagline = "Dual-Stance Speed",
                description = "Boosts SPD by +11, CRIT by +8%, and adds +12% multi-hit blade damage.",
                mechanic = UniqueAbilityMechanic.MULTI_HIT_ECHO,
                accentColor = DragonEmerald,
                spdBonus = 11,
                critBonusPct = 8,
                bonusDamagePct = 0.12f,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_ninja_green_100",
                rangerId = "ninja_green",
                unlockLevel = 100,
                name = "Samurai Storm Cyclone Apex",
                tagline = "Green Samurai Legend",
                description = "Generates +10 EP/turn, pierces 16% DEF, boosts ATK by +16%, and adds +20% storm damage.",
                mechanic = UniqueAbilityMechanic.ARMOR_PIERCE,
                accentColor = MorphinGold,
                atkBonusPct = 0.16f,
                spdBonus = 8,
                turnEpRegen = 10,
                armorPiercePct = 0.16f,
                bonusDamagePct = 0.20f,
            ),
        ),
        "mystic_blue" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_mystic_blue_50",
                rangerId = "mystic_blue",
                unlockLevel = 50,
                name = "Briarwood Tidal Sanctuary",
                tagline = "Element of Water",
                description = "Restores +10 EP/turn and reinforces max HP by +14%.",
                mechanic = UniqueAbilityMechanic.TURN_EP_SURGE,
                accentColor = RangerBlue,
                hpBonusPct = 0.14f,
                turnEpRegen = 10,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_mystic_blue_100",
                rangerId = "mystic_blue",
                unlockLevel = 100,
                name = "Legend Mode Mystic Mermaid",
                tagline = "Abyssal Tide Apex",
                description = "Starts combat with Hydro Shield, +16% HP & DEF, +12% lifesteal, and +16% spell damage.",
                mechanic = UniqueAbilityMechanic.TEAM_AURA_DEF,
                accentColor = CyberCyan,
                hpBonusPct = 0.16f,
                defBonusPct = 0.16f,
                lifestealPct = 0.12f,
                bonusDamagePct = 0.16f,
                grantOpeningShield = true,
            ),
        ),
        "in_space_black" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_in_space_black_50",
                rangerId = "in_space_black",
                unlockLevel = 50,
                name = "Lunar Lance Fortification",
                tagline = "Astro Frontline Anchor",
                description = "Enters battle with Grid Shield and strengthens HP by +14% and DEF by +14%.",
                mechanic = UniqueAbilityMechanic.OPENING_SHIELD,
                accentColor = MorphinGold,
                hpBonusPct = 0.14f,
                defBonusPct = 0.14f,
                grantOpeningShield = true,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_in_space_black_100",
                rangerId = "in_space_black",
                unlockLevel = 100,
                name = "Dark Star Vanguard Breaker",
                tagline = "Space Black Apex",
                description = "Pierces 18% DEF, boosts ATK by +15% & DEF by +16%, and adds +18% counter damage.",
                mechanic = UniqueAbilityMechanic.COUNTER_BARRIER,
                accentColor = CyberCyan,
                atkBonusPct = 0.15f,
                defBonusPct = 0.16f,
                armorPiercePct = 0.18f,
                bonusDamagePct = 0.18f,
            ),
        ),
        "in_space_silver" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_in_space_silver_50",
                rangerId = "in_space_silver",
                unlockLevel = 50,
                name = "KO-35 Chrono Awakening",
                tagline = "Silverizer Tempo",
                description = "Surges with +14 SPD, +12 Start EP, and +9% CRIT for immediate strike dominance.",
                mechanic = UniqueAbilityMechanic.SPEED_EXECUTION,
                accentColor = CyberCyan,
                spdBonus = 14,
                critBonusPct = 9,
                startEpBonus = 12,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_in_space_silver_100",
                rangerId = "in_space_silver",
                unlockLevel = 100,
                name = "Galactic Super Silverizer Apex",
                tagline = "Legend of KO-35",
                description = "Deals +24% bonus damage, +18% ATK, +12% CRIT, +10 EP/turn, and pierces 18% DEF.",
                mechanic = UniqueAbilityMechanic.MULTI_HIT_ECHO,
                accentColor = MorphinGold,
                atkBonusPct = 0.18f,
                critBonusPct = 12,
                turnEpRegen = 10,
                armorPiercePct = 0.18f,
                bonusDamagePct = 0.24f,
            ),
        ),
        "alien_white" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_alien_white_50",
                rangerId = "alien_white",
                unlockLevel = 50,
                name = "Aquitar Pure-Water Discipline",
                tagline = "White Alien Leader",
                description = "Starts combat with Hydro Shield, +12% HP & DEF, and +10 Start EP.",
                mechanic = UniqueAbilityMechanic.OPENING_SHIELD,
                accentColor = CyberCyan,
                hpBonusPct = 0.12f,
                defBonusPct = 0.12f,
                startEpBonus = 10,
                grantOpeningShield = true,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_alien_white_100",
                rangerId = "alien_white",
                unlockLevel = 100,
                name = "Delphine's Sovereign Tide",
                tagline = "Aquitar Command Apex",
                description = "Generates +10 EP/turn, boosts HP/ATK/DEF by +15%, and amplifies team-blade strikes by +18%.",
                mechanic = UniqueAbilityMechanic.TEAM_AURA_DEF,
                accentColor = MorphinGold,
                hpBonusPct = 0.15f,
                atkBonusPct = 0.15f,
                defBonusPct = 0.15f,
                turnEpRegen = 10,
                bonusDamagePct = 0.18f,
            ),
        ),
        "alien_red" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_alien_red_50",
                rangerId = "alien_red",
                unlockLevel = 50,
                name = "Aquitian Flame-Current Blade",
                tagline = "Aurico's Strike",
                description = "Boosts ATK by +10% and ignites enemies for +14% bonus burning strike damage.",
                mechanic = UniqueAbilityMechanic.BURN_DETONATE,
                accentColor = RangerCrimson,
                atkBonusPct = 0.10f,
                bonusDamagePct = 0.14f,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_alien_red_100",
                rangerId = "alien_red",
                unlockLevel = 100,
                name = "Red Shogun Vanguard Ascension",
                tagline = "Aquitar Red Apex",
                description = "Pierces 18% enemy DEF, adds +18% ATK, +10% CRIT, and +20% bonus katana damage.",
                mechanic = UniqueAbilityMechanic.ARMOR_PIERCE,
                accentColor = MorphinGold,
                atkBonusPct = 0.18f,
                critBonusPct = 10,
                armorPiercePct = 0.18f,
                bonusDamagePct = 0.20f,
            ),
        ),
        "alien_blue" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_alien_blue_50",
                rangerId = "alien_blue",
                unlockLevel = 50,
                name = "Aquitar Rehydration Matrix",
                tagline = "Cestro's Ingenuity",
                description = "Generates +12 EP every turn and strengthens DEF by +12%.",
                mechanic = UniqueAbilityMechanic.TURN_EP_SURGE,
                accentColor = CyberCyan,
                defBonusPct = 0.12f,
                turnEpRegen = 12,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_alien_blue_100",
                rangerId = "alien_blue",
                unlockLevel = 100,
                name = "Grand Hydro-Tech Singularity",
                tagline = "Aquitar Blue Apex",
                description = "Adds +16% HP & ATK, +12 Start EP, and amplifies debuff & hydro-storm power by +18%.",
                mechanic = UniqueAbilityMechanic.STATUS_AMPLIFY,
                accentColor = RangerBlue,
                hpBonusPct = 0.16f,
                atkBonusPct = 0.16f,
                startEpBonus = 12,
                bonusDamagePct = 0.18f,
            ),
        ),
        "alien_yellow" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_alien_yellow_50",
                rangerId = "alien_yellow",
                unlockLevel = 50,
                name = "Aquitar Prism Calibration",
                tagline = "Tideus's Precision",
                description = "Pierces 12% enemy DEF and elevates CRIT by +8% & SPD by +8.",
                mechanic = UniqueAbilityMechanic.ARMOR_PIERCE,
                accentColor = RangerYellow,
                spdBonus = 8,
                critBonusPct = 8,
                armorPiercePct = 0.12f,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_alien_yellow_100",
                rangerId = "alien_yellow",
                unlockLevel = 100,
                name = "Solar Hydro-Beam Barrage",
                tagline = "Aquitar Yellow Apex",
                description = "Unleashes +20% multi-hit laser damage, +16% ATK, +16% armor pierce, and +12 Start EP.",
                mechanic = UniqueAbilityMechanic.MULTI_HIT_ECHO,
                accentColor = MorphinGold,
                atkBonusPct = 0.16f,
                startEpBonus = 12,
                armorPiercePct = 0.16f,
                bonusDamagePct = 0.20f,
            ),
        ),
        "alien_black" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_alien_black_50",
                rangerId = "alien_black",
                unlockLevel = 50,
                name = "Abyssal Hydro-Step",
                tagline = "Corcus's Shadow",
                description = "Surges SPD by +14 and raises CRIT by +10% for relentless ambush execution.",
                mechanic = UniqueAbilityMechanic.SPEED_EXECUTION,
                accentColor = CyberCyan,
                spdBonus = 14,
                critBonusPct = 10,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_alien_black_100",
                rangerId = "alien_black",
                unlockLevel = 100,
                name = "Phantom Tide 100-Cut",
                tagline = "Aquitar Black Apex",
                description = "Drains 12% strike damage as vitality, boosts ATK by +18% & CRIT by +12%, and deals +22% bonus damage.",
                mechanic = UniqueAbilityMechanic.CRIT_LIFESTEAL,
                accentColor = MorphinGold,
                atkBonusPct = 0.18f,
                critBonusPct = 12,
                lifestealPct = 0.12f,
                bonusDamagePct = 0.22f,
            ),
        ),
        "jungle_purple" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_jungle_purple_50",
                rangerId = "jungle_purple",
                unlockLevel = 50,
                name = "Pai Zhuq Master Stance",
                tagline = "RJ's Wolf Discipline",
                description = "Boosts SPD by +14, CRIT by +9%, and sharpens Animal Spirit strikes.",
                mechanic = UniqueAbilityMechanic.SPEED_EXECUTION,
                accentColor = ShadowViolet,
                atkBonusPct = 0.10f,
                spdBonus = 14,
                critBonusPct = 9,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_jungle_purple_100",
                rangerId = "jungle_purple",
                unlockLevel = 100,
                name = "Jungle Master Wolf Ascension",
                tagline = "Violet Wolf Apex",
                description = "Critical hits heal 14% of damage while boosting ATK by +18%, CRIT by +12%, and bonus strike damage by +22%.",
                mechanic = UniqueAbilityMechanic.CRIT_LIFESTEAL,
                accentColor = MorphinGold,
                atkBonusPct = 0.18f,
                critBonusPct = 12,
                lifestealPct = 0.14f,
                bonusDamagePct = 0.22f,
            ),
        ),
        "zeo_gold" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_zeo_gold_50",
                rangerId = "zeo_gold",
                unlockLevel = 50,
                name = "Triforian Triad Resonance",
                tagline = "Gold Power Staff Aura",
                description = "Enters battle with +14 Start EP, +12% ATK, and +12% DEF.",
                mechanic = UniqueAbilityMechanic.TURN_EP_SURGE,
                accentColor = MorphinGold,
                atkBonusPct = 0.12f,
                defBonusPct = 0.12f,
                startEpBonus = 14,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_zeo_gold_100",
                rangerId = "zeo_gold",
                unlockLevel = 100,
                name = "Stronger Than Before Sovereignty",
                tagline = "Gold Zeo Apex",
                description = "Regenerates +10 EP every turn, pierces 18% enemy DEF, and unleashes +24% bonus Zeo Crystal damage.",
                mechanic = UniqueAbilityMechanic.TEAM_AURA_ATK,
                accentColor = MorphinGold,
                hpBonusPct = 0.14f,
                atkBonusPct = 0.18f,
                turnEpRegen = 10,
                armorPiercePct = 0.18f,
                bonusDamagePct = 0.24f,
            ),
        ),
        "zeo_auric" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_zeo_auric_50",
                rangerId = "zeo_auric",
                unlockLevel = 50,
                name = "Tiki Idol Unsealing",
                tagline = "Ancient Conqueror Awakening",
                description = "Enters battle with +12 Start EP, +14% DEF, and +10% HP from ancient carved stone armor.",
                mechanic = UniqueAbilityMechanic.OPENING_SHIELD,
                accentColor = Color(0xFF1D4ED8),
                hpBonusPct = 0.10f,
                defBonusPct = 0.14f,
                startEpBonus = 12,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_zeo_auric_100",
                rangerId = "zeo_auric",
                unlockLevel = 100,
                name = "Oath of the Conqueror",
                tagline = "Majin Saber Sovereignty",
                description = "Pierces 18% enemy DEF, gains +16% ATK, +14% DEF, +12% HP, and deals +22% bonus righteous blade damage.",
                mechanic = UniqueAbilityMechanic.ARMOR_PIERCE,
                accentColor = MorphinGold,
                hpBonusPct = 0.12f,
                atkBonusPct = 0.16f,
                defBonusPct = 0.14f,
                armorPiercePct = 0.18f,
                bonusDamagePct = 0.22f,
            ),
        ),
        "mmpr_pink" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_mmpr_pink_50",
                rangerId = "mmpr_pink",
                unlockLevel = 50,
                name = "Pterodactyl Soaring Aim",
                tagline = "Power Bow Telemetry",
                description = "Grants +14 SPD, +9% CRIT, and +10 Start EP at battle start.",
                mechanic = UniqueAbilityMechanic.SPEED_EXECUTION,
                accentColor = Color(0xFFEC4899),
                spdBonus = 14,
                critBonusPct = 9,
                startEpBonus = 10,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_mmpr_pink_100",
                rangerId = "mmpr_pink",
                unlockLevel = 100,
                name = "Crimson-Pink Morphin Volley",
                tagline = "Pink Light Apex",
                description = "Pierces 18% enemy DEF while increasing ATK by +18%, CRIT by +10%, and ranged strike potency by +22%.",
                mechanic = UniqueAbilityMechanic.ARMOR_PIERCE,
                accentColor = MorphinGold,
                atkBonusPct = 0.18f,
                critBonusPct = 10,
                armorPiercePct = 0.18f,
                bonusDamagePct = 0.22f,
            ),
        ),
        "turbo_red" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_turbo_red_50",
                rangerId = "turbo_red",
                unlockLevel = 50,
                name = "Red Lightning Ignition",
                tagline = "Turbo Key Overclock",
                description = "Starts combat with +12 Start EP, +10 SPD, and +10% ATK.",
                mechanic = UniqueAbilityMechanic.SPEED_EXECUTION,
                accentColor = Color(0xFFE11D48),
                atkBonusPct = 0.10f,
                spdBonus = 10,
                startEpBonus = 12,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_turbo_red_100",
                rangerId = "turbo_red",
                unlockLevel = 100,
                name = "Shift Into Turbo Apex",
                tagline = "Red Turbo Legend",
                description = "Pierces 18% enemy DEF, regenerates +8 EP/turn, and adds +22% bonus combat damage.",
                mechanic = UniqueAbilityMechanic.TEAM_AURA_ATK,
                accentColor = MorphinGold,
                atkBonusPct = 0.18f,
                spdBonus = 10,
                turnEpRegen = 8,
                armorPiercePct = 0.18f,
                bonusDamagePct = 0.22f,
            ),
        ),
        "turbo_blue" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_turbo_blue_50",
                rangerId = "turbo_blue",
                unlockLevel = 50,
                name = "Mountain Hydraulic Reflex",
                tagline = "Turbo Agility",
                description = "Boosts SPD by +14, CRIT by +9%, and starts with +10 EP.",
                mechanic = UniqueAbilityMechanic.SPEED_EXECUTION,
                accentColor = Color(0xFF2563EB),
                spdBonus = 14,
                critBonusPct = 9,
                startEpBonus = 10,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_turbo_blue_100",
                rangerId = "turbo_blue",
                unlockLevel = 100,
                name = "Blue Turbo Hyper-Velocity",
                tagline = "Mountain Blaster Apex",
                description = "Unleashes +20% multi-hit damage, +16% ATK, +10% CRIT, and 12% strike lifesteal.",
                mechanic = UniqueAbilityMechanic.MULTI_HIT_ECHO,
                accentColor = CyberCyan,
                atkBonusPct = 0.16f,
                critBonusPct = 10,
                lifestealPct = 0.12f,
                bonusDamagePct = 0.20f,
            ),
        ),
        "turbo_green" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_turbo_green_50",
                rangerId = "turbo_green",
                unlockLevel = 50,
                name = "Desert Thunder Chassis",
                tagline = "Armored Siege Wall",
                description = "Starts battle with Grid Shield and strengthens HP & DEF by +14%.",
                mechanic = UniqueAbilityMechanic.OPENING_SHIELD,
                accentColor = Color(0xFF16A34A),
                hpBonusPct = 0.14f,
                defBonusPct = 0.14f,
                grantOpeningShield = true,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_turbo_green_100",
                rangerId = "turbo_green",
                unlockLevel = 100,
                name = "Thunder Cannon Juggernaut",
                tagline = "Green Turbo Apex",
                description = "Restores +10 EP/turn, pierces 16% DEF, and boosts HP/ATK/DEF by +15%.",
                mechanic = UniqueAbilityMechanic.TEAM_AURA_DEF,
                accentColor = MorphinGold,
                hpBonusPct = 0.15f,
                atkBonusPct = 0.15f,
                defBonusPct = 0.15f,
                turnEpRegen = 10,
                armorPiercePct = 0.16f,
            ),
        ),
        "turbo_yellow" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_turbo_yellow_50",
                rangerId = "turbo_yellow",
                unlockLevel = 50,
                name = "Star Charger Momentum",
                tagline = "Kinetic Tempo",
                description = "Increases SPD by +12, CRIT by +8%, and ATK by +10%.",
                mechanic = UniqueAbilityMechanic.SPEED_EXECUTION,
                accentColor = Color(0xFFEAB308),
                atkBonusPct = 0.10f,
                spdBonus = 12,
                critBonusPct = 8,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_turbo_yellow_100",
                rangerId = "turbo_yellow",
                unlockLevel = 100,
                name = "Dune Star Supernova",
                tagline = "Yellow Turbo Apex",
                description = "Deals +22% burning kinetic damage, +16% ATK, +10% CRIT, and pierces 16% DEF.",
                mechanic = UniqueAbilityMechanic.BURN_DETONATE,
                accentColor = MorphinGold,
                atkBonusPct = 0.16f,
                critBonusPct = 10,
                armorPiercePct = 0.16f,
                bonusDamagePct = 0.22f,
            ),
        ),
        "turbo_pink" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_turbo_pink_50",
                rangerId = "turbo_pink",
                unlockLevel = 50,
                name = "Slipstream Aero Lock",
                tagline = "Wind Fire Precision",
                description = "Boosts SPD by +12, CRIT by +10%, and Start EP by +10.",
                mechanic = UniqueAbilityMechanic.ARMOR_PIERCE,
                accentColor = Color(0xFFF43F5E),
                spdBonus = 12,
                critBonusPct = 10,
                startEpBonus = 10,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_turbo_pink_100",
                rangerId = "turbo_pink",
                unlockLevel = 100,
                name = "Wind Chaser Tempest Apex",
                tagline = "Pink Turbo Legend",
                description = "Pierces 18% enemy DEF, adds +18% ATK & +22% bonus volley damage.",
                mechanic = UniqueAbilityMechanic.MULTI_HIT_ECHO,
                accentColor = MorphinGold,
                atkBonusPct = 0.18f,
                armorPiercePct = 0.18f,
                bonusDamagePct = 0.22f,
            ),
        ),
        "turbo_blue_centurion" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_turbo_blue_centurion_50",
                rangerId = "turbo_blue_centurion",
                unlockLevel = 50,
                name = "Intergalactic Siren Protocol",
                tagline = "Millennium Lawman",
                description = "Enters battle with Enforcement Shield, +14 Start EP, and +14% DEF.",
                mechanic = UniqueAbilityMechanic.OPENING_SHIELD,
                accentColor = Color(0xFF0284C7),
                defBonusPct = 0.14f,
                startEpBonus = 14,
                grantOpeningShield = true,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_turbo_blue_centurion_100",
                rangerId = "turbo_blue_centurion",
                unlockLevel = 100,
                name = "Millennium Justice Sovereign",
                tagline = "Blue Centurion Apex",
                description = "Generates +12 EP/turn, pierces 20% DEF, boosts ATK & HP by +18%, and deals +24% verdict damage.",
                mechanic = UniqueAbilityMechanic.TEAM_AURA_ATK,
                accentColor = CyberCyan,
                hpBonusPct = 0.18f,
                atkBonusPct = 0.18f,
                turnEpRegen = 12,
                armorPiercePct = 0.20f,
                bonusDamagePct = 0.24f,
            ),
        ),
        "ranger_turtle" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_ranger_turtle_50",
                rangerId = "ranger_turtle",
                unlockLevel = 50,
                name = "Hermes Jade Carapace Ward",
                tagline = "Master Kaku Disciple",
                description = "Enters combat protected by Hermes Aegis Shield, +16% DEF, and +12 Start EP.",
                mechanic = UniqueAbilityMechanic.OPENING_SHIELD,
                accentColor = Color(0xFF0F5A38),
                defBonusPct = 0.16f,
                startEpBonus = 12,
                grantOpeningShield = true,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_ranger_turtle_100",
                rangerId = "ranger_turtle",
                unlockLevel = 100,
                name = "Grandmaster Qi Tortoise Bastion",
                tagline = "Tectonic Vanguard Apex",
                description = "Regenerates +10 EP/turn, fortifies HP by +20% and DEF by +18%, and empowers counter-strikes with +22% damage.",
                mechanic = UniqueAbilityMechanic.TEAM_AURA_ATK,
                accentColor = Color(0xFFD4AF37),
                hpBonusPct = 0.20f,
                defBonusPct = 0.18f,
                atkBonusPct = 0.14f,
                turnEpRegen = 10,
                bonusDamagePct = 0.22f,
            ),
        ),
        "dairanger_red" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_dairanger_red_50",
                rangerId = "dairanger_red",
                unlockLevel = 50,
                name = "Heavenly Fire Qi Surge",
                tagline = "RyuRanger Discipline",
                description = "Channels blazing Dragon Qi for +16% ATK, +12% CRIT, and +14 Start EP at battle start.",
                mechanic = UniqueAbilityMechanic.TURN_EP_SURGE,
                accentColor = RangerCrimson,
                atkBonusPct = 0.16f,
                critBonusPct = 12,
                startEpBonus = 14,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_dairanger_red_100",
                rangerId = "dairanger_red",
                unlockLevel = 100,
                name = "Red Dragon Sovereign Flame",
                tagline = "Earth Prime Vanguard",
                description = "Ignites supreme Dragon Qi: +22% ATK, +14% SPD, +18% Armor Pierce, and +24% Special damage.",
                mechanic = UniqueAbilityMechanic.ARMOR_PIERCE,
                accentColor = MorphinGold,
                atkBonusPct = 0.22f,
                spdBonus = 14,
                armorPiercePct = 0.18f,
                bonusDamagePct = 0.24f,
            ),
        ),
        "in_space_yellow" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_in_space_yellow_50",
                rangerId = "in_space_yellow",
                unlockLevel = 50,
                name = "Solar Trajectory Lock",
                tagline = "Astro Marksman Precision",
                description = "Calibrates orbital Star Slinger trajectories for +15% Ranged ATK, +10% CRIT, and +12 Start EP.",
                mechanic = UniqueAbilityMechanic.TURN_EP_SURGE,
                accentColor = RangerYellow,
                atkBonusPct = 0.15f,
                critBonusPct = 10,
                startEpBonus = 12,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_in_space_yellow_100",
                rangerId = "in_space_yellow",
                unlockLevel = 100,
                name = "Hyperspace Starburst Ricochet",
                tagline = "Space Yellow Apex",
                description = "Unleashes blinding orbital speed: +20% ATK, +12 SPD, +16% Armor Pierce, and +22% Ranged damage.",
                mechanic = UniqueAbilityMechanic.ARMOR_PIERCE,
                accentColor = CyberCyan,
                atkBonusPct = 0.20f,
                spdBonus = 12,
                armorPiercePct = 0.16f,
                bonusDamagePct = 0.22f,
            ),
        ),
        "in_space_pink" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_in_space_pink_50",
                rangerId = "in_space_pink",
                unlockLevel = 50,
                name = "Satellite Telemetry Matrix",
                tagline = "Astro Support Grid",
                description = "Relays orbital sensor feeds for +14% Special ATK, +10% DEF, and +14 Start EP.",
                mechanic = UniqueAbilityMechanic.OPENING_SHIELD,
                accentColor = Color(0xFFF43F5E),
                atkBonusPct = 0.14f,
                defBonusPct = 0.10f,
                startEpBonus = 14,
                grantOpeningShield = true,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_in_space_pink_100",
                rangerId = "in_space_pink",
                unlockLevel = 100,
                name = "Megaship Command Uplink",
                tagline = "Space Pink Sovereign",
                description = "Broadcasts full Megaship harmonic telemetry: +18% HP, +16% ATK, +10 EP/turn, and +20% team resonance.",
                mechanic = UniqueAbilityMechanic.TEAM_AURA_ATK,
                accentColor = CyberCyan,
                hpBonusPct = 0.18f,
                atkBonusPct = 0.16f,
                turnEpRegen = 10,
                bonusDamagePct = 0.20f,
            ),
        ),
        "lost_galaxy_green" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_lost_galaxy_green_50",
                rangerId = "lost_galaxy_green",
                unlockLevel = 50,
                name = "Quasar Condor Swiftness",
                tagline = "Mirinoi Vanguard",
                description = "Channels emerald Quasar winds for +16% ATK, +10 SPD, and +14 Start EP.",
                mechanic = UniqueAbilityMechanic.TURN_EP_SURGE,
                accentColor = DragonEmerald,
                atkBonusPct = 0.16f,
                spdBonus = 10,
                startEpBonus = 14,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_lost_galaxy_green_100",
                rangerId = "lost_galaxy_green",
                unlockLevel = 100,
                name = "Lights of Orion Ascension",
                tagline = "Golden Armor Unleashed",
                description = "Manifests golden Orion armor plates: +22% ATK, +16% DEF, +18% Armor Pierce, and +24% Ultimate fury.",
                mechanic = UniqueAbilityMechanic.ARMOR_PIERCE,
                accentColor = MorphinGold,
                atkBonusPct = 0.22f,
                defBonusPct = 0.16f,
                armorPiercePct = 0.18f,
                bonusDamagePct = 0.24f,
            ),
        ),
        "lost_galaxy_phoenix" to Pair(
            RangerUniqueAbilityDef(
                id = "uniq_lost_galaxy_phoenix_50",
                rangerId = "lost_galaxy_phoenix",
                unlockLevel = 50,
                name = "Stratoforce Thermal Slipstream",
                tagline = "Phoenix Galactabeast Bond",
                description = "Channels sapphire Phoenix flames for +15% Special ATK, +12 SPD, and +14 Start EP.",
                mechanic = UniqueAbilityMechanic.TURN_EP_SURGE,
                accentColor = Color(0xFF1D4ED8),
                atkBonusPct = 0.15f,
                spdBonus = 12,
                startEpBonus = 14,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_lost_galaxy_phoenix_100",
                rangerId = "lost_galaxy_phoenix",
                unlockLevel = 100,
                name = "GigaWing Phoenix Rebirth",
                tagline = "Sovereign of Terra Skies",
                description = "Unleashes supreme Phoenix resonance: +20% HP, +20% ATK, +12 EP/turn, and +24% Special & Ultimate fury.",
                mechanic = UniqueAbilityMechanic.TEAM_AURA_ATK,
                accentColor = Color(0xFFFACC15),
                hpBonusPct = 0.20f,
                atkBonusPct = 0.20f,
                turnEpRegen = 12,
                bonusDamagePct = 0.24f,
            ),
        ),
    )

    fun uniqueAbilitiesFor(rangerId: String): Pair<RangerUniqueAbilityDef, RangerUniqueAbilityDef> {
        return uniqueAbilitiesByRanger[rangerId] ?: Pair(
            RangerUniqueAbilityDef(
                id = "uniq_${rangerId}_50",
                rangerId = rangerId,
                unlockLevel = 50,
                name = "Morphin Surge Mastery",
                tagline = "Level 50 Awakening",
                description = "Enhances combat readiness with +10% ATK and +10 Start EP.",
                mechanic = UniqueAbilityMechanic.TURN_EP_SURGE,
                accentColor = MorphinGold,
                atkBonusPct = 0.10f,
                startEpBonus = 10,
            ),
            RangerUniqueAbilityDef(
                id = "uniq_${rangerId}_100",
                rangerId = rangerId,
                unlockLevel = 100,
                name = "Grid Legend Ascension",
                tagline = "Level 100 Apex",
                description = "Unlocks full Grid mastery with +15% ATK, +12% HP, and +16% bonus combat damage.",
                mechanic = UniqueAbilityMechanic.TEAM_AURA_ATK,
                accentColor = CyberCyan,
                hpBonusPct = 0.12f,
                atkBonusPct = 0.15f,
                bonusDamagePct = 0.16f,
            ),
        )
    }

    fun evaluate(rangerId: String, level: Int): RangerMasteryBonuses {
        val clamped = level.coerceIn(1, MAX_RANGER_LEVEL)
        val unlockedMilestones = levelMilestones.filter { clamped >= it.levelRequired }
        val (lv50, lv100) = uniqueAbilitiesFor(rangerId)
        val has50 = clamped >= UNIQUE_ABILITY_1_LEVEL
        val has100 = clamped >= UNIQUE_ABILITY_2_LEVEL

        val activeUniques = buildList {
            if (has50) add(lv50)
            if (has100) add(lv100)
        }

        return RangerMasteryBonuses(
            level = clamped,
            unlockedMilestones = unlockedMilestones,
            level50Ability = lv50,
            level100Ability = lv100,
            isLevel50Unlocked = has50,
            isLevel100Unlocked = has100,
            totalHpBonusPct = unlockedMilestones.sumOf { it.hpBonusPct.toDouble() }.toFloat() +
                activeUniques.sumOf { it.hpBonusPct.toDouble() }.toFloat(),
            totalAtkBonusPct = unlockedMilestones.sumOf { it.atkBonusPct.toDouble() }.toFloat() +
                activeUniques.sumOf { it.atkBonusPct.toDouble() }.toFloat(),
            totalDefBonusPct = unlockedMilestones.sumOf { it.defBonusPct.toDouble() }.toFloat() +
                activeUniques.sumOf { it.defBonusPct.toDouble() }.toFloat(),
            totalSpdBonus = unlockedMilestones.sumOf { it.spdBonus } + activeUniques.sumOf { it.spdBonus },
            totalCritBonusPct = unlockedMilestones.sumOf { it.critBonusPct } + activeUniques.sumOf { it.critBonusPct },
            totalStartEpBonus = unlockedMilestones.sumOf { it.startEpBonus } + activeUniques.sumOf { it.startEpBonus },
            armorPiercePct = activeUniques.sumOf { it.armorPiercePct.toDouble() }.toFloat().coerceAtMost(0.45f),
            lifestealPct = activeUniques.sumOf { it.lifestealPct.toDouble() }.toFloat().coerceAtMost(0.30f),
            turnEpRegen = activeUniques.sumOf { it.turnEpRegen },
            bonusDamagePct = activeUniques.sumOf { it.bonusDamagePct.toDouble() }.toFloat(),
            grantOpeningShield = activeUniques.any { it.grantOpeningShield },
        )
    }

    fun powerContribution(def: RangerDef, bonuses: RangerMasteryBonuses): Int {
        val statBoost = (
            def.baseHp * bonuses.totalHpBonusPct * 0.24f +
                def.baseAtk * bonuses.totalAtkBonusPct * 1.55f +
                def.baseDef * bonuses.totalDefBonusPct * 1.10f +
                bonuses.totalSpdBonus * 1.15f +
                bonuses.totalCritBonusPct * 3.5f +
                bonuses.totalStartEpBonus * 1.5f
            ).roundToInt()
        val abilityBonus = (if (bonuses.isLevel50Unlocked) 95 else 0) + (if (bonuses.isLevel100Unlocked) 220 else 0)
        return statBoost + abilityBonus
    }
}

data class RangerStarTierCost(
    val fromStars: Int,
    val toStars: Int,
    val requiredShards: Long,
    val requiredCoins: Long,
) {
    val targetStar: Int get() = toStars
    val shardsRequired: Long get() = requiredShards
    val powerCoins: Long get() = requiredCoins
}

data class RangerStarPrestigeBonuses(
    val stars: Int,
    val prestigeLevel: Int,
    val starStatBonusPct: Float,
    val prestigeStatBonusPct: Float,
    val totalStatBonusPct: Float,
    val prestigeSpdBonus: Int,
    val starColor: Color,
    val badgeColor: Color,
)

/**
 * Unified 5-Star Shard Advancement & uncapped Prestige Progression catalog for Rangers.
 * - Stars (1★..5★) advance exclusively using shards belonging to that specific Ranger.
 * - Prestige activates after reaching 5★, resets stars to 1★, increments prestigeLevel without any cap,
 *   and grants permanent accumulating numerical HP/ATK/DEF/SPD bonuses.
 */
object RangerStarAndPrestigeCatalog {
    const val MIN_STARS: Int = 1
    const val MAX_STARS: Int = 5
    const val STAR_STEP_STAT_PCT: Float = 0.16f
    const val PRESTIGE_STAT_PCT_PER_LEVEL: Float = 0.32f
    const val PRESTIGE_SPD_PER_LEVEL: Int = 4
    const val PRESTIGE_COIN_COST_BASE: Long = 1000L
    const val PRESTIGE_COIN_COST_STEP: Long = 500L

    private val tierCosts: List<RangerStarTierCost> = listOf(
        RangerStarTierCost(fromStars = 1, toStars = 2, requiredShards = 15L, requiredCoins = 150L),
        RangerStarTierCost(fromStars = 2, toStars = 3, requiredShards = 30L, requiredCoins = 300L),
        RangerStarTierCost(fromStars = 3, toStars = 4, requiredShards = 45L, requiredCoins = 450L),
        RangerStarTierCost(fromStars = 4, toStars = 5, requiredShards = 60L, requiredCoins = 600L),
    )

    fun effectiveStars(owned: OwnedRanger?): Int =
        (owned?.stars ?: 1L).toInt().coerceIn(MIN_STARS, MAX_STARS)

    fun effectivePrestige(owned: OwnedRanger?): Int =
        (owned?.prestigeLevel ?: 0L).toInt().coerceAtLeast(0)

    fun starUpgradeCost(currentStars: Int): RangerStarTierCost? =
        tierCosts.find { it.fromStars == currentStars.coerceIn(MIN_STARS, MAX_STARS) }

    fun nextStarUpgradeCost(owned: OwnedRanger?): RangerStarTierCost? {
        if (owned == null || !owned.unlocked) return null
        val current = effectiveStars(owned)
        if (current >= MAX_STARS) return null
        return tierCosts.find { it.fromStars == current }
    }

    /**
     * Returns the shard requirement for the Ranger's next unlock or star promotion, or `null`
     * when the Ranger is already unlocked at the 5★ maximum (awaiting Prestige).
     */
    fun shardProgressTarget(def: RangerDef, owned: OwnedRanger?): Long? {
        return if (owned?.unlocked == true) {
            nextStarUpgradeCost(owned)?.requiredShards
        } else {
            def.unlockShards.toLong()
        }
    }

    fun canUpgradeStar(owned: OwnedRanger?, powerCoins: Long = Long.MAX_VALUE): Boolean {
        val cost = nextStarUpgradeCost(owned) ?: return false
        return (owned?.shards ?: 0L) >= cost.requiredShards && powerCoins >= cost.requiredCoins
    }

    fun prestigeCoinCost(prestigeLevel: Int): Long =
        PRESTIGE_COIN_COST_BASE + prestigeLevel.coerceAtLeast(0) * PRESTIGE_COIN_COST_STEP

    fun prestigeCostCoins(owned: OwnedRanger?): Long =
        prestigeCoinCost(effectivePrestige(owned))

    fun canPrestige(owned: OwnedRanger?, powerCoins: Long = Long.MAX_VALUE): Boolean {
        if (owned == null || !owned.unlocked) return false
        if (effectiveStars(owned) < MAX_STARS) return false
        return powerCoins >= prestigeCostCoins(owned)
    }

    fun starColorForPrestige(prestigeLevel: Int): Color = when {
        prestigeLevel <= 0 -> MorphinGold
        prestigeLevel == 1 -> CyberCyan
        prestigeLevel == 2 -> ShadowViolet
        prestigeLevel == 3 -> RangerCrimson
        prestigeLevel == 4 -> DragonEmerald
        else -> Color(0xFFF43F5E)
    }

    fun badgeColorForPrestige(prestigeLevel: Int): Color = when {
        prestigeLevel <= 0 -> Color(0xFF94A3B8)
        prestigeLevel == 1 -> CyberCyan
        prestigeLevel == 2 -> Color(0xFFC084FC)
        prestigeLevel == 3 -> Color(0xFFFF6B6B)
        prestigeLevel == 4 -> DragonEmerald
        else -> MorphinGold
    }

    fun prestigeBadgeText(prestigeLevel: Int): String =
        if (prestigeLevel <= 0) "P0" else "P$prestigeLevel"

    fun prestigeTierTitle(prestigeLevel: Int): String =
        if (prestigeLevel <= 0) "Base" else "P$prestigeLevel"

    fun evaluateBonuses(owned: OwnedRanger?): RangerStarPrestigeBonuses {
        val stars = effectiveStars(owned)
        val prestige = effectivePrestige(owned)
        val starPct = (stars - 1).coerceAtLeast(0) * STAR_STEP_STAT_PCT
        val prestigePct = prestige * PRESTIGE_STAT_PCT_PER_LEVEL
        return RangerStarPrestigeBonuses(
            stars = stars,
            prestigeLevel = prestige,
            starStatBonusPct = starPct,
            prestigeStatBonusPct = prestigePct,
            totalStatBonusPct = starPct + prestigePct,
            prestigeSpdBonus = prestige * PRESTIGE_SPD_PER_LEVEL,
            starColor = starColorForPrestige(prestige),
            badgeColor = badgeColorForPrestige(prestige),
        )
    }
}

