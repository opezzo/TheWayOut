package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.R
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
 * Complete Signature Weapon catalog for all 39 Rangers.
 * Expanded to Max Level 50 while preserving all existing player weaponRank investments (Lv.1..20+).
 * - Lv. 5: Unlocks Independent Weapon Ability (upgrades at Lv. 20 & Lv. 40)
 * - Lv. 10 / 20 / 30 / 40: Unlocks Selectable Core Move Enhancements (equip up to 2)
 * - Lv. 50: Unlocks Ranger's unique Level 50 Ultimate Attack & Full-Screen Cinematic
 */
object SignatureWeaponCatalog {
    const val MAX_WEAPON_RANK: Int = 50

    /**
     * Level 1 -> Level 50 Signature Weapon forging curve using Power Coins and color-aligned Crystals:
     * - Lv.  2..12: Small Crystals
     * - Lv. 13..25: Medium Crystals
     * - Lv. 26..38: Large Crystals
     * - Lv. 39..50: Super Charged Crystals
     */
    fun costForNextRank(currentRank: Int): WeaponUpgradeCost? {
        if (currentRank < 1 || currentRank >= MAX_WEAPON_RANK) return null
        val target = currentRank + 1
        return when (target) {
            in 2..12 -> WeaponUpgradeCost(
                targetRank = target,
                powerCoins = 180L + (target - 2) * 65L,
                gemTier = GemTier.SMALL,
                gemAmount = 1L + (target - 2) / 3L,
            )
            in 13..25 -> WeaponUpgradeCost(
                targetRank = target,
                powerCoins = 900L + (target - 13) * 110L,
                gemTier = GemTier.MEDIUM,
                gemAmount = 2L + (target - 13) / 4L,
            )
            in 26..38 -> WeaponUpgradeCost(
                targetRank = target,
                powerCoins = 2350L + (target - 26) * 165L,
                gemTier = GemTier.LARGE,
                gemAmount = 2L + (target - 26) / 4L,
            )
            else -> WeaponUpgradeCost(
                targetRank = target,
                powerCoins = 4500L + (target - 39) * 240L,
                gemTier = GemTier.SUPER_CHARGED,
                gemAmount = 2L + (target - 39) / 4L,
            )
        }
    }

    /**
     * Smooth progression curve across Levels 1..50 (Lv.1 = 1.00x, Lv.20 = 3.28x, Lv.50 = 6.88x).
     */
    fun rankScale(rank: Int): Float {
        val clamped = rank.coerceIn(1, MAX_WEAPON_RANK)
        return 1.00f + (clamped - 1) * 0.12f
    }

    fun computeStats(weapon: SignatureWeaponDef, rank: Int): WeaponComputedStats {
        val clamped = rank.coerceIn(1, MAX_WEAPON_RANK)
        val scale = rankScale(clamped)
        val atk = (weapon.baseAtkBonus * scale).roundToInt()
        val hp = (weapon.baseHpBonus * scale).roundToInt()
        val def = (weapon.baseDefBonus * scale).roundToInt()
        val spd = weapon.baseSpdBonus + ((clamped - 1) * 0.45f).roundToInt()
        val crit = weapon.critRateBonusPercent + ((clamped - 1) * 0.35f).roundToInt()
        val startEp = (weapon.startEpBonus + ((clamped - 1) * 0.85f).roundToInt()).coerceAtMost(60)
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

    fun weaponFor(
        rangerId: String,
        equippedAlternateWeaponId: String? = null,
        selectedMachinePassiveId: String? = null,
    ): SignatureWeaponDef {
        if (!equippedAlternateWeaponId.isNullOrBlank()) {
            val machineDef = MachineWeaponCatalog.weaponById(equippedAlternateWeaponId)
                ?: InnateLoadoutWeaponCatalog.weaponById(equippedAlternateWeaponId)
            if (machineDef != null && machineDef.rangerId == rangerId) {
                return machineDef.toSignatureWeaponDef(selectedMachinePassiveId)
            }
        }
        return weaponsByRangerId[rangerId] ?: storyTemplateWeaponsByRangerId[rangerId] ?: SignatureWeaponDef(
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
    }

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

        // Ninja Storm (6)
        SignatureWeaponDef(
            id = "wpn_ninja_red",
            rangerId = "ninja_red",
            name = "Hawk Blaster",
            archetype = "Wind Blaster & Katana",
            passiveTitle = "Power of Air",
            passiveDescription = "Accelerates turn initiative and sharpens Wind Ninja cyclone combos.",
            baseAtkBonus = 27,
            baseHpBonus = 78,
            baseDefBonus = 10,
            baseSpdBonus = 8,
            critRateBonusPercent = 6,
            startEpBonus = 7,
            accentColor = Color(0xFFE53935),
        ),
        SignatureWeaponDef(
            id = "wpn_ninja_blue",
            rangerId = "ninja_blue",
            name = "Sonic Fin",
            archetype = "Hydro Mega-Blaster",
            passiveTitle = "Power of Water",
            passiveDescription = "Channels fluid hydro-sonic waves that accelerate team EP flow and cleansing.",
            baseAtkBonus = 23,
            baseHpBonus = 106,
            baseDefBonus = 15,
            baseSpdBonus = 6,
            critRateBonusPercent = 5,
            startEpBonus = 10,
            accentColor = Color(0xFF0EA5E9),
        ),
        SignatureWeaponDef(
            id = "wpn_ninja_crimson",
            rangerId = "ninja_crimson",
            name = "Crimson Blaster",
            archetype = "Thunder Assault Cannon",
            passiveTitle = "Crimson Beetle Fury",
            passiveDescription = "Surges crimson lightning through armored horn charges and heavy plasma fire.",
            baseAtkBonus = 28,
            baseHpBonus = 96,
            baseDefBonus = 14,
            baseSpdBonus = 5,
            critRateBonusPercent = 7,
            startEpBonus = 7,
            accentColor = Color(0xFF991B1B),
        ),
        SignatureWeaponDef(
            id = "wpn_ninja_navy",
            rangerId = "ninja_navy",
            name = "Navy Antler",
            archetype = "Beetle Pincer & Staff Attachment",
            passiveTitle = "Stag Volt Conduit",
            passiveDescription = "Handheld stag-beetle pincer that mounts onto the Thunder Staff, pairing heavy armor plating with crackling lightning impact.",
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
            accentColor = Color(0xFFFF5722),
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
            passiveTitle = "Samurai Cyclone Focus",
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

        // Alien Rangers of Aquitar Weapons (5) — Shared Canonical Aquitian Team Equipment
        SignatureWeaponDef(
            id = "wpn_alien_white",
            rangerId = "alien_white",
            name = "Aquitian Saber",
            archetype = "Hydro Shinobi Katana",
            passiveTitle = "Pure-Water Leadership",
            passiveDescription = "Wields the shared Aquitian Saber with balanced defense, poise, and fluid EP gain.",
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
            name = "Aquitian Saber",
            archetype = "Crimson Shinobi Katana",
            passiveTitle = "Shogun Flame Edge",
            passiveDescription = "Channels the Aquitian Saber for frontline blade combos with searing hydro-thermal impact.",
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
            name = "Aquitian Ninja Star",
            archetype = "Hydro Shinobi Shuriken",
            passiveTitle = "Aquitar Matrix",
            passiveDescription = "Hurls razor-edged Aquitian Ninja Stars for tactical control and opening Morphin EP reserves.",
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
            name = "Aquitian Ninja Star",
            archetype = "Precision Shinobi Shuriken",
            passiveTitle = "Aquitar Lock-On",
            passiveDescription = "Unleashes spinning Aquitian Ninja Star volleys with elevated precision and crit impact.",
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
            name = "Aquitian Fist",
            archetype = "Close-Quarters Shinobi Gear",
            passiveTitle = "Abyssal Tempo",
            passiveDescription = "Maximizes Aquitian Fist ambush speed and lethal multi-hit critical accuracy.",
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
            name = "Wolf Morpher",
            archetype = "Wrist Morpher & Blaster",
            passiveTitle = "Wolf Spirit Harmonic",
            passiveDescription = "Channels RJ's violet wolf spirit into close-range claw strikes and Wolf Morpher blaster bursts.",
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
        SignatureWeaponDef(
            id = AuricConquerorRules.WEAPON_ID,
            rangerId = AuricConquerorRules.RANGER_ID,
            name = "Sword of Auric",
            archetype = "Ancient Majin Saber",
            passiveTitle = "Oath of the Tiki Key",
            passiveDescription = "Channels the Key of Auric through the silver-gold Majin Saber, reinforcing frontline armor, cleave potency, and opening Morphin EP.",
            baseAtkBonus = 30,
            baseHpBonus = 108,
            baseDefBonus = 20,
            baseSpdBonus = 5,
            critRateBonusPercent = 6,
            startEpBonus = 10,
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

        // Power Rangers Turbo Expedition Season Signature Weapons (6)
        SignatureWeaponDef(
            id = "wpn_turbo_red",
            rangerId = "turbo_red",
            name = "Turbo Lightning Sword",
            archetype = "Ignition Broadblade",
            passiveTitle = "Redline Surge",
            passiveDescription = "Accelerates ignition blade velocity and opens combat with boosted Morphin EP.",
            baseAtkBonus = 28,
            baseHpBonus = 90,
            baseDefBonus = 14,
            baseSpdBonus = 7,
            critRateBonusPercent = 7,
            startEpBonus = 9,
            accentColor = Color(0xFFE11D48),
        ),
        SignatureWeaponDef(
            id = "wpn_turbo_blue",
            rangerId = "turbo_blue",
            name = "Turbo Hand Blasters",
            archetype = "Dual Hydraulic Blasters",
            passiveTitle = "Mountain Velocity",
            passiveDescription = "Enhances acrobatic strike speed and rapid twin-shot precision.",
            baseAtkBonus = 26,
            baseHpBonus = 86,
            baseDefBonus = 13,
            baseSpdBonus = 8,
            critRateBonusPercent = 7,
            startEpBonus = 8,
            accentColor = Color(0xFF2563EB),
        ),
        SignatureWeaponDef(
            id = "wpn_turbo_green",
            rangerId = "turbo_green",
            name = "Turbo Thunder Cannon",
            archetype = "Heavy Ordnance Launcher",
            passiveTitle = "Desert Fortress Recoil",
            passiveDescription = "Fortifies armor plating while supercharging heavy siege barrages.",
            baseAtkBonus = 25,
            baseHpBonus = 114,
            baseDefBonus = 18,
            baseSpdBonus = 4,
            critRateBonusPercent = 5,
            startEpBonus = 9,
            accentColor = Color(0xFF16A34A),
        ),
        SignatureWeaponDef(
            id = "wpn_turbo_yellow",
            rangerId = "turbo_yellow",
            name = "Turbo Star Chargers",
            archetype = "Kinetic Power Gauntlets",
            passiveTitle = "Dune Star Torque",
            passiveDescription = "Delivers blistering kinetic uppercuts with elevated speed and crit tempo.",
            baseAtkBonus = 27,
            baseHpBonus = 88,
            baseDefBonus = 12,
            baseSpdBonus = 8,
            critRateBonusPercent = 7,
            startEpBonus = 8,
            accentColor = Color(0xFFEAB308),
        ),
        SignatureWeaponDef(
            id = "wpn_turbo_pink",
            rangerId = "turbo_pink",
            name = "Turbo Wind Fire",
            archetype = "Slipstream Plasma Bow",
            passiveTitle = "Aero Slipstream Sight",
            passiveDescription = "Maximizes long-range precision, speed, and wind-charged arrow penetration.",
            baseAtkBonus = 27,
            baseHpBonus = 84,
            baseDefBonus = 12,
            baseSpdBonus = 8,
            critRateBonusPercent = 8,
            startEpBonus = 8,
            accentColor = Color(0xFFF43F5E),
        ),
        SignatureWeaponDef(
            id = "wpn_turbo_blue_centurion",
            rangerId = "turbo_blue_centurion",
            name = "Senturion Synergizer",
            archetype = "Dual-Mode Law Blaster/Baton",
            passiveTitle = "Intergalactic Authority",
            passiveDescription = "Switches seamlessly between enforcement laser lock-on and armored baton containment.",
            baseAtkBonus = 31,
            baseHpBonus = 110,
            baseDefBonus = 19,
            baseSpdBonus = 6,
            critRateBonusPercent = 8,
            startEpBonus = 12,
            accentColor = Color(0xFF0284C7),
        ),
        SignatureWeaponDef(
            id = "wpn_turtle_hermes",
            rangerId = "ranger_turtle",
            name = "Hermes",
            archetype = "Sacred Carapace Shield",
            passiveTitle = "Aegis Resonator",
            passiveDescription = "Reinforces defensive stability, mitigates physical trauma, and converts kinetic shocks into counter Morphin EP.",
            baseAtkBonus = 22,
            baseHpBonus = 120,
            baseDefBonus = 25,
            baseSpdBonus = 2,
            critRateBonusPercent = 5,
            startEpBonus = 10,
            accentColor = Color(0xFF0F5A38),
        ),
        SignatureWeaponDef(
            id = "wpn_titanium_laser",
            rangerId = "ranger_titanium",
            name = "Titanium Laser",
            archetype = "Dual-Mode Laser & Battle Axe",
            passiveTitle = "Lightspeed Solar Overclock",
            passiveDescription = "Converts seamlessly between precision solar laser fire and heavy Battle Axe cleaves, boosting armor pierce and opening Morphin EP.",
            baseAtkBonus = 31,
            baseHpBonus = 95,
            baseDefBonus = 18,
            baseSpdBonus = 7,
            critRateBonusPercent = 11,
            startEpBonus = 12,
            accentColor = MorphinGold,
        ),
        SignatureWeaponDef(
            id = "wpn_phantom",
            rangerId = "ranger_phantom",
            name = "Turbo Navigator",
            archetype = "Tactical Scanner & Stealth Blaster",
            passiveTitle = "Eltarian Optical Lock-On",
            passiveDescription = "Scans enemy structural weak points before unfolding into Blaster Mode, boosting critical velocity, ranged precision, and opening Morphin EP.",
            baseAtkBonus = 32,
            baseHpBonus = 85,
            baseDefBonus = 14,
            baseSpdBonus = 10,
            critRateBonusPercent = 14,
            startEpBonus = 14,
            accentColor = RangerCrimson,
        ),
        SignatureWeaponDef(
            id = "wpn_dairanger_red",
            rangerId = "dairanger_red",
            name = "Star Sword & Dairen Rod",
            archetype = "Heavenly Fire Martial Blade",
            passiveTitle = "Heavenly Fire Qi Mastery",
            passiveDescription = "Channels blazing Dragon Qi through the tasseled Star Sword and Dairen Rod, elevating strike precision and Morphin EP momentum.",
            baseAtkBonus = 30,
            baseHpBonus = 85,
            baseDefBonus = 14,
            baseSpdBonus = 8,
            critRateBonusPercent = 12,
            startEpBonus = 12,
            accentColor = RangerCrimson,
        ),
        SignatureWeaponDef(
            id = "wpn_in_space_yellow",
            rangerId = "in_space_yellow",
            name = "Star Slinger",
            archetype = "Solar Orbital Slingshot",
            passiveTitle = "Hyper-Orbit Ricochet",
            passiveDescription = "Locks onto high-speed orbital arcs, boosting ranged precision, critical velocity, and opening Morphin EP.",
            baseAtkBonus = 28,
            baseHpBonus = 75,
            baseDefBonus = 10,
            baseSpdBonus = 8,
            critRateBonusPercent = 11,
            startEpBonus = 11,
            accentColor = RangerYellow,
        ),
        SignatureWeaponDef(
            id = "wpn_in_space_pink",
            rangerId = "in_space_pink",
            name = "Satellite Stunner",
            archetype = "Orbital Radar Emitter",
            passiveTitle = "Telemetry Pulse Array",
            passiveDescription = "Broadcasts tactical radar pulses that amplify Special resonance, accuracy, and squad Morphin EP sustain.",
            baseAtkBonus = 26,
            baseHpBonus = 82,
            baseDefBonus = 13,
            baseSpdBonus = 7,
            critRateBonusPercent = 9,
            startEpBonus = 12,
            accentColor = Color(0xFFF43F5E),
        ),
        SignatureWeaponDef(
            id = "wpn_lost_galaxy_green",
            rangerId = "lost_galaxy_green",
            name = "Quasar Saber",
            archetype = "Mirinoi Sacred Relic Blade",
            passiveTitle = "Lights of Orion Resonance",
            passiveDescription = "Channels emerald Mirinoi Quasar energy and golden Lights of Orion armor fury into every slash.",
            baseAtkBonus = 32,
            baseHpBonus = 92,
            baseDefBonus = 14,
            baseSpdBonus = 8,
            critRateBonusPercent = 12,
            startEpBonus = 12,
            accentColor = DragonEmerald,
        ),
        SignatureWeaponDef(
            id = "wpn_lost_galaxy_phoenix",
            rangerId = "lost_galaxy_phoenix",
            name = "Phoenix Quasar Saber",
            archetype = "Stratoforce Winged Relic Blade",
            passiveTitle = "Stratoforce Phoenix Ignition",
            passiveDescription = "Channels azure-crimson Phoenix Galactabeast flames and Orion resonance into blazing aerial slashes.",
            baseAtkBonus = 33,
            baseHpBonus = 96,
            baseDefBonus = 14,
            baseSpdBonus = 10,
            critRateBonusPercent = 13,
            startEpBonus = 14,
            accentColor = Color(0xFF1D4ED8),
        ),
        SignatureWeaponDef(
            id = "wpn_overdrive_blue",
            rangerId = "overdrive_blue",
            name = "Drive Defender & Hovertek Sonic Rotor",
            archetype = "Operation Overdrive Hydro-Blaster & Aerial Rotor",
            passiveTitle = "Corona Aurora Resonance",
            passiveDescription = "Channels high-velocity Hartford tactical energy and hovering aerial turbulence into devastating precision strikes.",
            baseAtkBonus = 34,
            baseHpBonus = 98,
            baseDefBonus = 15,
            baseSpdBonus = 11,
            critRateBonusPercent = 14,
            startEpBonus = 15,
            accentColor = RangerBlue,
        ),
        SignatureWeaponDef(
            id = "wpn_time_force_pink",
            rangerId = "time_force_pink",
            name = "Chrono Sabers",
            archetype = "Dual Temporal Clock-Hand Blades",
            passiveTitle = "Hilt-to-Hilt Time Strike",
            passiveDescription = "Twin right-hand clock-hand blade & left-hand spade dagger that lock hilt-to-hilt to carve pink-magenta temporal Shockwaves.",
            baseAtkBonus = 34,
            baseHpBonus = 94,
            baseDefBonus = 14,
            baseSpdBonus = 14,
            critRateBonusPercent = 15,
            startEpBonus = 15,
            accentColor = Color(0xFFEC4899),
        ),
        SignatureWeaponDef(
            id = AuricConquerorRules.MAGNA_DEFENDER_WEAPON_ID,
            rangerId = AuricConquerorRules.MAGNA_DEFENDER_RANGER_ID,
            name = "Magna Blaster",
            archetype = "Transforming Sword & Ion Blaster",
            passiveTitle = "Dual-Mode Defender Armament",
            passiveDescription = "Transforms seamlessly between close-range Saber Sword Mode during slashes and heavy emerald-gold Blaster Mode during ranged barrages and Ultimates.",
            baseAtkBonus = 36,
            baseHpBonus = 108,
            baseDefBonus = 18,
            baseSpdBonus = 9,
            critRateBonusPercent = 14,
            startEpBonus = 15,
            accentColor = Color(0xFF10B981),
        ),
    )

    val storyTemplateWeapons: List<SignatureWeaponDef> = emptyList()

    private val weaponsByRangerId: Map<String, SignatureWeaponDef> = allWeapons.associateBy { it.rangerId }
    private val storyTemplateWeaponsByRangerId: Map<String, SignatureWeaponDef> = storyTemplateWeapons.associateBy { it.rangerId }
}

/**
 * Single authoritative resolver for Ranger Signature & Alternate Weapon equipment state.
 * Reconciles legacy [PlayerProfile.equippedMachineWeapons] with [OwnedRanger.equippedAlternateWeaponId]
 * and validates ownership & Ranger eligibility consistently across UI, Combat, Cloud, and Offline saves.
 */
object WeaponEquipmentResolver {

    fun resolveEquippedAlternateWeaponId(
        rangerId: String,
        owned: OwnedRanger?,
        profile: PlayerProfile?,
    ): String {
        val unlockedSet = profile?.unlockedMachineWeaponIds?.toSet()
        val candidates = listOfNotNull(
            owned?.equippedAlternateWeaponId?.takeIf { it.isNotBlank() },
            profile?.equippedMachineWeapons?.get(rangerId)?.takeIf { it.isNotBlank() },
        ).distinct()
        for (candidate in candidates) {
            val isInnate = InnateLoadoutWeaponCatalog.isInnateWeaponForRanger(rangerId, candidate)
            val isUnlocked = isInnate || unlockedSet == null || candidate in unlockedSet
            if (isUnlocked && (isInnate || MachineWeaponCatalog.isMachineWeaponEquipped(rangerId, candidate))) {
                return candidate
            }
        }
        return ""
    }

    fun resolveSelectedPassiveId(
        alternateWeaponId: String,
        owned: OwnedRanger?,
        profile: PlayerProfile?,
    ): String {
        if (alternateWeaponId.isBlank()) return ""
        val def = MachineWeaponCatalog.weaponById(alternateWeaponId)
            ?: InnateLoadoutWeaponCatalog.weaponById(alternateWeaponId)
            ?: return ""
        val saved = profile?.selectedMachineWeaponPassives?.get(alternateWeaponId)?.takeIf { it.isNotBlank() }
            ?: owned?.selectedMachinePassiveId?.takeIf {
                it.isNotBlank() && (it == def.passiveOption1.id || it == def.passiveOption2.id)
            }
        return saved ?: def.passiveOption1.id
    }

    fun reconcileOwnedRanger(
        owned: OwnedRanger,
        profile: PlayerProfile?,
    ): OwnedRanger {
        if (profile == null) return owned
        val altId = resolveEquippedAlternateWeaponId(owned.rangerId, owned, profile)
        val passiveId = resolveSelectedPassiveId(altId, owned, profile)
        return if (owned.equippedAlternateWeaponId == altId && owned.selectedMachinePassiveId == passiveId) {
            owned
        } else {
            owned.copy(
                equippedAlternateWeaponId = altId,
                selectedMachinePassiveId = passiveId,
            )
        }
    }

    fun unlockedEligibleAlternateWeapons(
        rangerId: String,
        profile: PlayerProfile?,
    ): List<MachineAlternateWeaponDef> {
        val innate = InnateLoadoutWeaponCatalog.weaponsForRanger(rangerId)
        val unlockedIds = profile?.unlockedMachineWeaponIds?.toSet().orEmpty()
        val machineUnlocked = if (unlockedIds.isEmpty()) {
            emptyList()
        } else {
            MachineWeaponCatalog.allModifiedWeaponsForRanger(rangerId)
                .filter { it.id in unlockedIds }
        }
        return innate + machineUnlocked
    }

    fun validateEquipWeapon(
        profile: PlayerProfile,
        rangerId: String,
        weaponId: String,
    ): Result<Map<String, String>> {
        if (weaponId.isBlank()) {
            return Result.success(profile.equippedMachineWeapons - rangerId)
        }
        val innateDef = InnateLoadoutWeaponCatalog.weaponById(weaponId)
        if (innateDef != null) {
            if (innateDef.rangerId != rangerId) {
                return Result.failure(IllegalStateException("${innateDef.name} cannot be equipped by this Ranger."))
            }
            return Result.success(profile.equippedMachineWeapons + (rangerId to weaponId))
        }
        if (weaponId !in profile.unlockedMachineWeaponIds) {
            return Result.failure(IllegalStateException("Weapon not yet unlocked."))
        }
        val def = MachineWeaponCatalog.weaponById(weaponId)
            ?: return Result.failure(IllegalArgumentException("Unknown weapon ID: $weaponId"))
        if (def.rangerId != rangerId) {
            return Result.failure(IllegalStateException("${def.name} cannot be equipped by this Ranger."))
        }
        return Result.success(profile.equippedMachineWeapons + (rangerId to weaponId))
    }

    fun validateSelectPassive(
        profile: PlayerProfile,
        rangerId: String,
        weaponId: String,
        passiveId: String,
    ): Result<Map<String, String>> {
        val def = MachineWeaponCatalog.weaponById(weaponId)
            ?: InnateLoadoutWeaponCatalog.weaponById(weaponId)
            ?: return Result.failure(IllegalArgumentException("Unknown weapon ID: $weaponId"))
        if (def.rangerId != rangerId) {
            return Result.failure(IllegalStateException("Weapon does not belong to $rangerId."))
        }
        if (passiveId != def.passiveOption1.id && passiveId != def.passiveOption2.id) {
            return Result.failure(IllegalArgumentException("Invalid passive option for ${def.name}."))
        }
        return Result.success(profile.selectedMachineWeaponPassives + (weaponId to passiveId))
    }
}

/**
 * Innate, immediately-selectable alternate weapon configurations that belong to a Ranger's
 * core show loadout without requiring Machine Moon Base, Special Ops, or Mastered drops.
 * Kept strictly separate from [MachineWeaponCatalog.allModifiedWeapons] to preserve prefix-weapon partitioning.
 */
object InnateLoadoutWeaponCatalog {

    val allWeapons: List<MachineAlternateWeaponDef> = listOf(
        MachineAlternateWeaponDef(
            id = "wpn_time_force_pink_v5",
            baseWeaponId = "wpn_time_force_pink",
            rangerId = "time_force_pink",
            name = "V5 Vector Weapon",
            baseWeaponName = "Chrono Sabers",
            subtitle = "Heavy Time Force Energy Cannon (Two-Handed)",
            attachmentSummary = "Heavy pink-and-silver V5 Vector plasma cannon wielded two-handed for Time Force temporal suppression bursts and pinpoint target locks.",
            spriteResId = R.drawable.img_weapon_time_force_pink_v5_option_b,
            primaryColor = Color(0xFFEC4899),
            accentColor = Color(0xFFF472B6),
            baseAtkBonus = 36,
            baseHpBonus = 96,
            baseDefBonus = 14,
            baseSpdBonus = 11,
            critRateBonusPercent = 16,
            startEpBonus = 15,
            shopCreditCost = 0L,
            passiveOption1 = MachineWeaponPassiveOptionDef(
                id = "tf_v5_passive_chrono_lock",
                weaponId = "wpn_time_force_pink_v5",
                optionSlot = 1,
                name = "Temporal Target Lock",
                themeTag = "V5 Targeting Optics",
                baseDescription = "Calibrates V5 targeting optics for relentless ranged precision (+12% ATK, +5 SPD, +6 EP on hit).",
                moonBaseBonusDescription = "+20% damage to bosses & 22% armor shred.",
                baseAtkBonusPct = 0.12f,
                baseSpdBonus = 5,
                baseEpBonusOnHit = 6,
                baseArmorPiercePct = 0.14f,
                moonBaseExtraDamagePct = 0.20f,
                moonBaseBossShieldShredPct = 0.22f,
            ),
            passiveOption2 = MachineWeaponPassiveOptionDef(
                id = "tf_v5_passive_vortex_capacitor",
                weaponId = "wpn_time_force_pink_v5",
                optionSlot = 2,
                name = "Vector Containment Shield",
                themeTag = "V5 Temporal Capacitor",
                baseDescription = "Reinforces defensive containment shielding (+14% DEF, +6% ATK) during heavy cannon suppression.",
                moonBaseBonusDescription = "16% incoming damage reduction & +10 opening EP.",
                baseAtkBonusPct = 0.06f,
                baseDefBonusPct = 0.14f,
                baseEpBonusOnHit = 4,
                moonBaseDamageReductionPct = 0.16f,
                moonBaseExtraEpGain = 10,
            ),
            replacementWeaponAbility = WeaponActiveAbilityDef(
                id = "wa_time_force_pink_v5",
                rangerId = "time_force_pink",
                name = "V5 Vector Chrono Cannon",
                unlockWeaponLevel = 5,
                cooldownTurns = 3,
                epCost = 14,
                style = MoveStyle.RANGED,
                range = MoveRange.RANGED_ROW,
                multiplier = 1.78f,
                hitCount = 3,
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                armorIgnorePct = 0.24f,
                description = "Two-handed V5 Vector Cannon beam sweeping a full row, piercing 24% DEF and breaking armor (2t).",
            ),
            replacementUltimate = RangerUltimateDef(
                id = "ult_time_force_pink_v5",
                rangerId = "time_force_pink",
                name = "V5 Vector Temporal Annihilation!",
                tagline = "TIME FORCE — V5 CANNON FULL OUTPUT!",
                role = UltimateRole.BATTLEFIELD_CONTROL,
                cinematicStyle = UltimateCinematicStyle.CYBER_JUDGMENT_LOCK,
                range = MoveRange.ALL_ENEMIES,
                multiplier = 3.36f,
                hitCount = 5,
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                teamBuffStatus = StatusEffectType.EVASION_UP,
                teamBuffDuration = 3,
                armorIgnorePct = 0.30f,
                critBonusPct = 24,
                primaryColor = Color(0xFFEC4899),
                secondaryColor = CyberCyan,
                description = "Braces the V5 Vector Weapon with both hands and fires a massive pink-cyan hyper-beam across the entire enemy grid, stunning foes (1t) and lifting allies with Evasion Up (3t).",
            ),
        ),
    )

    private val byId: Map<String, MachineAlternateWeaponDef> = allWeapons.associateBy { it.id }

    fun weaponById(weaponId: String?): MachineAlternateWeaponDef? =
        weaponId?.let { byId[it] }

    fun weaponsForRanger(rangerId: String): List<MachineAlternateWeaponDef> =
        allWeapons.filter { it.rangerId == rangerId }

    fun isInnateWeaponForRanger(rangerId: String, weaponId: String?): Boolean =
        weaponById(weaponId)?.rangerId == rangerId
}

