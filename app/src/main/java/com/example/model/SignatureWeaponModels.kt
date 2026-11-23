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

data class SignatureWeaponDef(
    val id: String,
    val rangerId: String,
    val name: String,
    val archetype: String,
    val passiveTitle: String,
    val passiveDescription: String,
    val baseAtkBonus: Int,
    val baseHpBonus: Int,
    val baseDefBonus: Int,
    val baseSpdBonus: Int,
    val critRateBonusPercent: Int,
    val startEpBonus: Int,
    val accentColor: Color,
)

data class WeaponUpgradeCost(
    val targetRank: Int,
    val powerCoins: Long,
    val gemTier: GemTier,
    val gemAmount: Long,
)

data class WeaponComputedStats(
    val rank: Int,
    val atkBonus: Int,
    val hpBonus: Int,
    val defBonus: Int,
    val spdBonus: Int,
    val critBonusPercent: Int,
    val startEpBonus: Int,
    val powerContribution: Int,
)

/**
 * Complete Signature Weapon catalog for all 18 Rangers.
 * Weapons upgrade from Rank 1 to Rank 5 using Power Coins and the Ranger's same-color
 * Crystals (Small -> Medium -> Large -> Super Charged) farmed in Events or Seasonal Pods.
 */
object SignatureWeaponCatalog {
    const val MAX_WEAPON_RANK: Int = 20

    /**
     * Rank 1 -> Rank 20 weapon forging curve using Power Coins and the Ranger's same-color Crystals:
     * Ranks 2..5: Small Crystals
     * Ranks 6..10: Medium Crystals
     * Ranks 11..15: Large Crystals
     * Ranks 16..20: Super Charged Crystals
     */
    fun costForNextRank(currentRank: Int): WeaponUpgradeCost? {
        if (currentRank < 1 || currentRank >= MAX_WEAPON_RANK) return null
        val target = currentRank + 1
        return when (target) {
            in 2..5 -> WeaponUpgradeCost(
                targetRank = target,
                powerCoins = 200L + (target - 2) * 100L,
                gemTier = GemTier.SMALL,
                gemAmount = 2L + (target - 2) / 2L,
            )
            in 6..10 -> WeaponUpgradeCost(
                targetRank = target,
                powerCoins = 560L + (target - 6) * 150L,
                gemTier = GemTier.MEDIUM,
                gemAmount = 2L + (target - 6) / 2L,
            )
            in 11..15 -> WeaponUpgradeCost(
                targetRank = target,
                powerCoins = 1350L + (target - 11) * 230L,
                gemTier = GemTier.LARGE,
                gemAmount = 2L + (target - 11) / 2L,
            )
            else -> WeaponUpgradeCost(
                targetRank = target,
                powerCoins = 2550L + (target - 16) * 340L,
                gemTier = GemTier.SUPER_CHARGED,
                gemAmount = 2L + (target - 16) / 2L,
            )
        }
    }

    /**
     * Smooth progression curve across Ranks 1..20 (Rank 1 = 1.00x up to Rank 20 = 4.80x).
     */
    fun rankScale(rank: Int): Float {
        val clamped = rank.coerceIn(1, MAX_WEAPON_RANK)
        return 1.00f + (clamped - 1) * 0.20f
    }

    fun computeStats(weapon: SignatureWeaponDef, rank: Int): WeaponComputedStats {
        val clamped = rank.coerceIn(1, MAX_WEAPON_RANK)
        val scale = rankScale(clamped)
        val atk = (weapon.baseAtkBonus * scale).roundToInt()
        val hp = (weapon.baseHpBonus * scale).roundToInt()
        val def = (weapon.baseDefBonus * scale).roundToInt()
        val spd = weapon.baseSpdBonus + ((clamped - 1) * 0.85f).roundToInt()
        val crit = weapon.critRateBonusPercent + ((clamped - 1) * 0.75f).roundToInt()
        val startEp = weapon.startEpBonus + (clamped - 1) * 2
        val power = (hp * 0.22f + atk * 1.45f + def * 1.05f + spd * 1.2f).roundToInt()
        return WeaponComputedStats(
            rank = clamped,
            atkBonus = atk,
            hpBonus = hp,
            defBonus = def,
            spdBonus = spd,
            critBonusPercent = crit,
            startEpBonus = startEp,
            powerContribution = power,
        )
    }

    fun weaponFor(rangerId: String): SignatureWeaponDef =
        weaponsByRangerId[rangerId] ?: SignatureWeaponDef(
            id = "wpn_$rangerId",
            rangerId = rangerId,
            name = "Morphin Sidearm",
            archetype = "Grid Armament",
            passiveTitle = "Grid Resonance",
            passiveDescription = "Steady attack and energy calibration from the Morphin Grid.",
            baseAtkBonus = 20,
            baseHpBonus = 80,
            baseDefBonus = 10,
            baseSpdBonus = 3,
            critRateBonusPercent = 4,
            startEpBonus = 5,
            accentColor = MorphinGold,
        )

    val allWeapons: List<SignatureWeaponDef> = listOf(
        // MMPR (4)
        SignatureWeaponDef(
            id = "wpn_mmpr_red",
            rangerId = "mmpr_red",
            name = "Power Sword",
            archetype = "Broadblade",
            passiveTitle = "Tyranno Valor",
            passiveDescription = "Increases blade precision and starts combat with charged Morphin EP.",
            baseAtkBonus = 24,
            baseHpBonus = 85,
            baseDefBonus = 12,
            baseSpdBonus = 3,
            critRateBonusPercent = 5,
            startEpBonus = 8,
            accentColor = RangerCrimson,
        ),
        SignatureWeaponDef(
            id = "wpn_mmpr_green",
            rangerId = "mmpr_green",
            name = "Dragon Dagger",
            archetype = "Flute Blade",
            passiveTitle = "Emerald Melody",
            passiveDescription = "Amplifies critical strike edge and resonates with Dragon Shield energy.",
            baseAtkBonus = 27,
            baseHpBonus = 72,
            baseDefBonus = 10,
            baseSpdBonus = 4,
            critRateBonusPercent = 7,
            startEpBonus = 6,
            accentColor = DragonEmerald,
        ),
        SignatureWeaponDef(
            id = "wpn_mmpr_blue",
            rangerId = "mmpr_blue",
            name = "Power Lance",
            archetype = "Twin Trident",
            passiveTitle = "Tricera Matrix",
            passiveDescription = "Stabilizes squad defense and accelerates tactical Morphin EP flow.",
            baseAtkBonus = 20,
            baseHpBonus = 112,
            baseDefBonus = 18,
            baseSpdBonus = 4,
            critRateBonusPercent = 4,
            startEpBonus = 10,
            accentColor = RangerBlue,
        ),
        SignatureWeaponDef(
            id = "wpn_mmpr_ninjor",
            rangerId = "mmpr_ninjor",
            name = "Temple Ninja Katana",
            archetype = "Sacred Katana",
            passiveTitle = "Temple Battle Edge",
            passiveDescription = "Hones Ninjor's 4-melee combos with razor critical focus and swift draw.",
            baseAtkBonus = 28,
            baseHpBonus = 82,
            baseDefBonus = 12,
            baseSpdBonus = 5,
            critRateBonusPercent = 6,
            startEpBonus = 6,
            accentColor = CyberCyan,
        ),

        // Dino Thunder (3)
        SignatureWeaponDef(
            id = "wpn_dino_red",
            rangerId = "dino_red",
            name = "Tyranno Staff",
            archetype = "Pyro Polearm",
            passiveTitle = "Super Dino Heat",
            passiveDescription = "Channels volcanic Dino Gem heat into fierce melee and supernova bursts.",
            baseAtkBonus = 26,
            baseHpBonus = 84,
            baseDefBonus = 10,
            baseSpdBonus = 4,
            critRateBonusPercent = 5,
            startEpBonus = 6,
            accentColor = Color(0xFFD90429),
        ),
        SignatureWeaponDef(
            id = "wpn_dino_black",
            rangerId = "dino_black",
            name = "Brachio Staff",
            archetype = "Elemental Staff",
            passiveTitle = "Ancient Bulwark",
            passiveDescription = "Reinforces frontline vitality and steadies seismic counterstrikes.",
            baseAtkBonus = 19,
            baseHpBonus = 128,
            baseDefBonus = 20,
            baseSpdBonus = 2,
            critRateBonusPercent = 3,
            startEpBonus = 8,
            accentColor = MorphinGold,
        ),
        SignatureWeaponDef(
            id = "wpn_dino_yellow",
            rangerId = "dino_yellow",
            name = "Ptera Grips",
            archetype = "Twin Sonic Blades",
            passiveTitle = "Ptera Sonic Resonance",
            passiveDescription = "Boosts aerial strike speed and rapid combo generation.",
            baseAtkBonus = 24,
            baseHpBonus = 78,
            baseDefBonus = 10,
            baseSpdBonus = 7,
            critRateBonusPercent = 6,
            startEpBonus = 8,
            accentColor = RangerYellow,
        ),

        // S.P.D. (3)
        SignatureWeaponDef(
            id = "wpn_spd_red",
            rangerId = "spd_red",
            name = "Delta Blasters",
            archetype = "Dual Sidearms",
            passiveTitle = "B-Squad Lock-On",
            passiveDescription = "Calibrates multi-hit plasma volleys with elevated targeting speed.",
            baseAtkBonus = 25,
            baseHpBonus = 78,
            baseDefBonus = 10,
            baseSpdBonus = 6,
            critRateBonusPercent = 6,
            startEpBonus = 6,
            accentColor = Color(0xFFEF233C),
        ),
        SignatureWeaponDef(
            id = "wpn_spd_shadow",
            rangerId = "spd_shadow",
            name = "Shadow Saber",
            archetype = "Cyber Katana",
            passiveTitle = "Judgment Edge",
            passiveDescription = "Maximizes high-speed precision strikes and critical execution.",
            baseAtkBonus = 29,
            baseHpBonus = 76,
            baseDefBonus = 12,
            baseSpdBonus = 6,
            critRateBonusPercent = 8,
            startEpBonus = 5,
            accentColor = CyberCyan,
        ),
        SignatureWeaponDef(
            id = "wpn_spd_blue",
            rangerId = "spd_blue",
            name = "Delta Barrier Baton",
            archetype = "Tactical Baton",
            passiveTitle = "Forcefield Discipline",
            passiveDescription = "Projects hardened S.P.D. forcefields for superior durability.",
            baseAtkBonus = 21,
            baseHpBonus = 118,
            baseDefBonus = 19,
            baseSpdBonus = 4,
            critRateBonusPercent = 4,
            startEpBonus = 8,
            accentColor = RangerBlue,
        ),

        // Ninja Storm (3)
        SignatureWeaponDef(
            id = "wpn_ninja_red",
            rangerId = "ninja_red",
            name = "Hawk Ninja Sword",
            archetype = "Wind Katana",
            passiveTitle = "Gale Velocity",
            passiveDescription = "Accelerates turn initiative and sharpens cyclone slash chains.",
            baseAtkBonus = 26,
            baseHpBonus = 74,
            baseDefBonus = 9,
            baseSpdBonus = 8,
            critRateBonusPercent = 6,
            startEpBonus = 6,
            accentColor = Color(0xFFFF3B30),
        ),
        SignatureWeaponDef(
            id = "wpn_ninja_navy",
            rangerId = "ninja_navy",
            name = "Navy Thunder Staff",
            archetype = "Voltaic Polearm",
            passiveTitle = "Stag Volt Conduit",
            passiveDescription = "Balances heavy armor plating with crackling lightning impact.",
            baseAtkBonus = 24,
            baseHpBonus = 104,
            baseDefBonus = 16,
            baseSpdBonus = 3,
            critRateBonusPercent = 4,
            startEpBonus = 6,
            accentColor = Color(0xFF2979FF),
        ),
        SignatureWeaponDef(
            id = "wpn_ninja_yellow",
            rangerId = "ninja_yellow",
            name = "Lion Hammer",
            archetype = "Seismic Hammer",
            passiveTitle = "Earth Ninja Might",
            passiveDescription = "Delivers crushing frontline armor breaks backed by stout defenses.",
            baseAtkBonus = 22,
            baseHpBonus = 122,
            baseDefBonus = 18,
            baseSpdBonus = 2,
            critRateBonusPercent = 4,
            startEpBonus = 7,
            accentColor = RangerYellow,
        ),

        // Mystic Force (3)
        SignatureWeaponDef(
            id = "wpn_mystic_red",
            rangerId = "mystic_red",
            name = "Magi Staff",
            archetype = "Arcane Wand-Blade",
            passiveTitle = "Phoenix Rune Flame",
            passiveDescription = "Channels Briarwood fire magic into scorching spell-blade finishes.",
            baseAtkBonus = 27,
            baseHpBonus = 78,
            baseDefBonus = 10,
            baseSpdBonus = 4,
            critRateBonusPercent = 5,
            startEpBonus = 8,
            accentColor = Color(0xFFE5383B),
        ),
        SignatureWeaponDef(
            id = "wpn_mystic_gold",
            rangerId = "mystic_gold",
            name = "Solaris Laser Lamp",
            archetype = "Sun Conduit",
            passiveTitle = "Aurelia Sanctuary",
            passiveDescription = "Fortifies Solaris Knight with radiant shields and rapid EP flow.",
            baseAtkBonus = 21,
            baseHpBonus = 118,
            baseDefBonus = 18,
            baseSpdBonus = 3,
            critRateBonusPercent = 4,
            startEpBonus = 10,
            accentColor = MorphinGold,
        ),
        SignatureWeaponDef(
            id = "wpn_mystic_green",
            rangerId = "mystic_green",
            name = "Magi Vine Axe",
            archetype = "Verdant Greataxe",
            passiveTitle = "Minotaur Roots",
            passiveDescription = "Anchors the squad with high resilience and sweeping nature cleaves.",
            baseAtkBonus = 23,
            baseHpBonus = 114,
            baseDefBonus = 17,
            baseSpdBonus = 3,
            critRateBonusPercent = 4,
            startEpBonus = 7,
            accentColor = DragonEmerald,
        ),

        // In Space (2)
        SignatureWeaponDef(
            id = "wpn_in_space_blue",
            rangerId = "in_space_blue",
            name = "Astro Axe",
            archetype = "Orbital Cleaver",
            passiveTitle = "Megaship Overclock",
            passiveDescription = "Boosts tactical armor shred and starts combat with bonus Astro EP.",
            baseAtkBonus = 26,
            baseHpBonus = 92,
            baseDefBonus = 14,
            baseSpdBonus = 5,
            critRateBonusPercent = 5,
            startEpBonus = 9,
            accentColor = RangerBlue,
        ),
        SignatureWeaponDef(
            id = "wpn_in_space_red",
            rangerId = "in_space_red",
            name = "Spiral Saber",
            archetype = "Drill Saber",
            passiveTitle = "KO-35 Telekinetic Edge",
            passiveDescription = "Supercharges spinning saber thrusts with lethal precision and speed.",
            baseAtkBonus = 28,
            baseHpBonus = 84,
            baseDefBonus = 11,
            baseSpdBonus = 6,
            critRateBonusPercent = 6,
            startEpBonus = 7,
            accentColor = RangerCrimson,
        ),

        // Roster Expansion Weapons (+7)
        SignatureWeaponDef(
            id = "wpn_mmpr_white",
            rangerId = "mmpr_white",
            name = "Saba",
            archetype = "Talking Tiger Saber",
            passiveTitle = "White Light Sovereignty",
            passiveDescription = "Channels pure White Light for balanced frontline offense, defense, and eye-laser precision.",
            baseAtkBonus = 27,
            baseHpBonus = 96,
            baseDefBonus = 15,
            baseSpdBonus = 5,
            critRateBonusPercent = 6,
            startEpBonus = 8,
            accentColor = MorphinGold,
        ),
        SignatureWeaponDef(
            id = "wpn_dino_white",
            rangerId = "dino_white",
            name = "Drago Sword",
            archetype = "Quill Blade",
            passiveTitle = "Drago Laser Edge",
            passiveDescription = "Fires razor energy quills and heightens critical ambush tempo.",
            baseAtkBonus = 28,
            baseHpBonus = 76,
            baseDefBonus = 10,
            baseSpdBonus = 7,
            critRateBonusPercent = 8,
            startEpBonus = 6,
            accentColor = RangerCrimson,
        ),
        SignatureWeaponDef(
            id = "wpn_spd_green",
            rangerId = "spd_green",
            name = "Delta Psychometric Baton",
            archetype = "Aura Scanner",
            passiveTitle = "Emerald Insight",
            passiveDescription = "Amplifies tactical energy flow and reinforces squad containment defenses.",
            baseAtkBonus = 22,
            baseHpBonus = 102,
            baseDefBonus = 15,
            baseSpdBonus = 5,
            critRateBonusPercent = 5,
            startEpBonus = 10,
            accentColor = DragonEmerald,
        ),
        SignatureWeaponDef(
            id = "wpn_ninja_green",
            rangerId = "ninja_green",
            name = "Samurai Saber",
            archetype = "Cyclone Katana",
            passiveTitle = "Super Samurai Focus",
            passiveDescription = "Accelerates Iaido strike speed and feeds high-voltage guitar waves.",
            baseAtkBonus = 27,
            baseHpBonus = 86,
            baseDefBonus = 13,
            baseSpdBonus = 6,
            critRateBonusPercent = 7,
            startEpBonus = 8,
            accentColor = DragonEmerald,
        ),
        SignatureWeaponDef(
            id = "wpn_mystic_blue",
            rangerId = "mystic_blue",
            name = "Magi Water Staff",
            archetype = "Tidal Conduit",
            passiveTitle = "Mermaid Current",
            passiveDescription = "Bolsters vitality and channels steady hydro-arcane EP regeneration.",
            baseAtkBonus = 21,
            baseHpBonus = 114,
            baseDefBonus = 16,
            baseSpdBonus = 4,
            critRateBonusPercent = 4,
            startEpBonus = 10,
            accentColor = RangerBlue,
        ),
        SignatureWeaponDef(
            id = "wpn_in_space_black",
            rangerId = "in_space_black",
            name = "Lunar Lance",
            archetype = "Star Polearm",
            passiveTitle = "Orbital Phalanx",
            passiveDescription = "Hardens frontline armor while empowering sweeping crescent thrusts.",
            baseAtkBonus = 24,
            baseHpBonus = 112,
            baseDefBonus = 18,
            baseSpdBonus = 3,
            critRateBonusPercent = 4,
            startEpBonus = 7,
            accentColor = MorphinGold,
        ),
        SignatureWeaponDef(
            id = "wpn_in_space_silver",
            rangerId = "in_space_silver",
            name = "Super Silverizer",
            archetype = "Dual-Mode Blade/Blaster",
            passiveTitle = "KO-35 Overclock",
            passiveDescription = "Switches seamlessly between rapid plasma fire and high-crit saber blitzes.",
            baseAtkBonus = 29,
            baseHpBonus = 84,
            baseDefBonus = 12,
            baseSpdBonus = 8,
            critRateBonusPercent = 8,
            startEpBonus = 9,
            accentColor = CyberCyan,
        ),

        // Alien Rangers of Aquitar Weapons (5)
        SignatureWeaponDef(
            id = "wpn_alien_white",
            rangerId = "alien_white",
            name = "Aquitian Sovereign Saber",
            archetype = "Hydro Shinobi Blade",
            passiveTitle = "Pure-Water Leadership",
            passiveDescription = "Anchors Aquitian tactics with balanced defense, poise, and fluid EP gain.",
            baseAtkBonus = 25,
            baseHpBonus = 104,
            baseDefBonus = 16,
            baseSpdBonus = 5,
            critRateBonusPercent = 5,
            startEpBonus = 9,
            accentColor = CyberCyan,
        ),
        SignatureWeaponDef(
            id = "wpn_alien_red",
            rangerId = "alien_red",
            name = "Aquitian Battle Sword",
            archetype = "Crimson Shinobi Katana",
            passiveTitle = "Shogun Flame Edge",
            passiveDescription = "Sharpens frontline blade combos with searing hydro-thermal impact.",
            baseAtkBonus = 27,
            baseHpBonus = 92,
            baseDefBonus = 13,
            baseSpdBonus = 5,
            critRateBonusPercent = 6,
            startEpBonus = 7,
            accentColor = RangerCrimson,
        ),
        SignatureWeaponDef(
            id = "wpn_alien_blue",
            rangerId = "alien_blue",
            name = "Aquitian Hydro Blaster",
            archetype = "Pressurized Wave Sidearm",
            passiveTitle = "Aquitar Matrix",
            passiveDescription = "Enhances tactical control and boosts opening Morphin EP reserves.",
            baseAtkBonus = 23,
            baseHpBonus = 94,
            baseDefBonus = 14,
            baseSpdBonus = 5,
            critRateBonusPercent = 5,
            startEpBonus = 10,
            accentColor = RangerBlue,
        ),
        SignatureWeaponDef(
            id = "wpn_alien_yellow",
            rangerId = "alien_yellow",
            name = "Aquitian Laser Pistol",
            archetype = "Precision Prism Blaster",
            passiveTitle = "Aquitar Lock-On",
            passiveDescription = "Calibrates long-range beam volleys for elevated precision and crit impact.",
            baseAtkBonus = 26,
            baseHpBonus = 88,
            baseDefBonus = 12,
            baseSpdBonus = 6,
            critRateBonusPercent = 7,
            startEpBonus = 8,
            accentColor = RangerYellow,
        ),
        SignatureWeaponDef(
            id = "wpn_alien_black",
            rangerId = "alien_black",
            name = "Aquitian Twin Knuckles",
            archetype = "Shadow Shinobi Daggers",
            passiveTitle = "Abyssal Tempo",
            passiveDescription = "Maximizes ambush speed and lethal multi-hit critical accuracy.",
            baseAtkBonus = 28,
            baseHpBonus = 78,
            baseDefBonus = 10,
            baseSpdBonus = 8,
            critRateBonusPercent = 8,
            startEpBonus = 6,
            accentColor = CyberCyan,
        ),

        // Battle Tower Exclusive Signature Weapons (2)
        SignatureWeaponDef(
            id = "wpn_jungle_purple",
            rangerId = "jungle_purple",
            name = "Wolf Morpher Gauntlets",
            archetype = "Animal Spirit Claws",
            passiveTitle = "Wolf Spirit Harmonic",
            passiveDescription = "Channels RJ's violet wolf spirit into blistering critical melee combos and rapid EP generation.",
            baseAtkBonus = 30,
            baseHpBonus = 88,
            baseDefBonus = 14,
            baseSpdBonus = 7,
            critRateBonusPercent = 8,
            startEpBonus = 8,
            accentColor = ShadowViolet,
        ),
        SignatureWeaponDef(
            id = "wpn_zeo_gold",
            rangerId = "zeo_gold",
            name = "Golden Power Staff",
            archetype = "Triforian Relic Scepter",
            passiveTitle = "King of Gold Sovereign",
            passiveDescription = "Amplifies Zeo Crystal radiance, bolstering team-leading offense, armor, and opening Morphin EP.",
            baseAtkBonus = 32,
            baseHpBonus = 106,
            baseDefBonus = 18,
            baseSpdBonus = 6,
            critRateBonusPercent = 7,
            startEpBonus = 12,
            accentColor = MorphinGold,
        ),

        // MMPR Event Signature Weapon
        SignatureWeaponDef(
            id = "wpn_mmpr_pink",
            rangerId = "mmpr_pink",
            name = "Power Bow",
            archetype = "Aero-Laser Recurve Bow",
            passiveTitle = "Ptera Bullseye",
            passiveDescription = "Increases ranged precision, critical arrow damage, and opening Morphin EP.",
            baseAtkBonus = 28,
            baseHpBonus = 84,
            baseDefBonus = 12,
            baseSpdBonus = 8,
            critRateBonusPercent = 8,
            startEpBonus = 8,
            accentColor = Color(0xFFEC4899),
        ),
    )

    private val weaponsByRangerId: Map<String, SignatureWeaponDef> = allWeapons.associateBy { it.rangerId }
}
