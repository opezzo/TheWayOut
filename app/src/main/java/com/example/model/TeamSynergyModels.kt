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

enum class ComboTier(
    val minMembers: Int,
    val badgeLabel: String,
    val shortLabel: String,
) {
    DUO(2, "DUO TEAM COMBO", "DUO"),
    TRIO(3, "TRIO TEAM COMBO", "TRIO"),
    QUAD(4, "QUAD TEAM COMBO", "QUAD"),
    FULL_TEAM(5, "FULL TEAM FINISHER", "FULL"),
}

enum class SynergyCategory(val badgeLabel: String) {
    PARTNERSHIP("PARTNERSHIP"),
    SEASON("SEASON"),
    MULTI_AFFILIATION("MULTI-SEASON"),
    COLOR("COLOR"),
}

data class ActiveTeamPassive(
    val id: String,
    val title: String,
    val subtitle: String,
    val isColorSynergy: Boolean,
    val accentColor: Color,
    val hpBonusPct: Float = 0f,
    val atkBonusPct: Float = 0f,
    val defBonusPct: Float = 0f,
    val spdBonus: Int = 0,
    val critBonusPct: Int = 0,
    val startEpBonus: Int = 0,
    val category: SynergyCategory = if (isColorSynergy) SynergyCategory.COLOR else SynergyCategory.SEASON,
    val qualifyingNotes: List<String> = emptyList(),
)

data class SquadSynergySummary(
    val activePassives: List<ActiveTeamPassive>,
    val totalHpBonusPct: Float,
    val totalAtkBonusPct: Float,
    val totalDefBonusPct: Float,
    val totalSpdBonus: Int,
    val totalCritBonusPct: Int,
    val totalStartEpBonus: Int,
    val primaryCombo: ComboAttackDef,
    val primaryComboTier: ComboTier?,
    val unlockedCombos: List<ComboAttackDef>,
)

data class ZordComputedStats(
    val hp: Int,
    val atk: Int,
    val def: Int,
    val spd: Int,
    val power: Int,
    val accuracy: Int = 104,
    val rangedAtk: Int = atk,
    val rangedDef: Int = def,
    val specialAtk: Int = atk,
    val specialDef: Int = def,
) {
    val nineStats: CombatStats
        get() = CombatStats(
            hp = hp,
            speed = spd,
            accuracy = accuracy,
            attack = atk,
            defense = def,
            rangedAttack = rangedAtk,
            rangedDefense = rangedDef,
            specialAttack = specialAtk,
            specialDefense = specialDef,
        )
}

data class ZordPassiveBonus(
    val zordId: String,
    val title: String,
    val summary: String,
    val assignedPilotsActive: List<String>,
    val seasonTeamCount: Int,
    val isPilotBonusActive: Boolean,
    val isTeamBonusActive: Boolean,
    val hpBonusPct: Float,
    val atkBonusPct: Float,
    val defBonusPct: Float,
    val spdBonus: Int,
    val bonusChargePerTurn: Int,
) {
    val isAnyActive: Boolean get() = isPilotBonusActive || isTeamBonusActive
}

/**
 * Tiered Duo, Trio, Quad, and Full-Team Combo Attacks unique to every Ranger Season & Team,
 * plus Team-Season and Same-Color Alignment passive bonus evaluation.
 */
object TeamSynergyEngine {

    /**
     * Returns the full tiered combo lineup (DUO, TRIO, QUAD, FULL_TEAM) for a given [RangerSeason].
     */
    fun seasonComboFor(season: RangerSeason, tier: ComboTier): ComboAttackDef = when (season) {
        RangerSeason.MMPR -> when (tier) {
            ComboTier.DUO -> ComboAttackDef(
                id = "combo_mmpr_duo",
                name = "Dino Coin Twin Strike",
                rangerAId = "mmpr_red",
                rangerBId = "mmpr_green",
                multiplier = 2.45f,
                isAoe = false,
                effectSummary = "DUO • 245% 3-Hit Lane Burst + Armor Break (2t)",
                visualDescription = "Two Mighty Morphin Rangers channel their Power Coins into twin spiraling energy dragons.",
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                vfxStyle = ComboVfxStyle.DRAGON_CANNON,
                primaryColor = RangerCrimson,
                secondaryColor = DragonEmerald,
                hitCount = 3,
                range = MoveRange.RANGED_ROW,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.DUO,
                season = RangerSeason.MMPR,
            )
            ComboTier.TRIO -> ComboAttackDef(
                id = "combo_mmpr_trio",
                name = "Power Weapons Triad Volley",
                rangerAId = "mmpr_red",
                rangerBId = "mmpr_blue",
                multiplier = 2.85f,
                isAoe = true,
                effectSummary = "TRIO • 285% 4-Hit Column Sweep + Armor Break (2t)",
                visualDescription = "Power Sword, Power Lance, and Dragon Dagger interlock for a tri-beam Morphin surge.",
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                vfxStyle = ComboVfxStyle.DRAGON_CANNON,
                primaryColor = RangerCrimson,
                secondaryColor = RangerBlue,
                hitCount = 4,
                range = MoveRange.RANGED_COLUMN,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.TRIO,
                season = RangerSeason.MMPR,
            )
            ComboTier.QUAD -> ComboAttackDef(
                id = "combo_mmpr_quad",
                name = "Power Blaster Convergence",
                rangerAId = "mmpr_red",
                rangerBId = "mmpr_ninjor",
                multiplier = 3.25f,
                isAoe = true,
                effectSummary = "QUAD • 325% 5-Hit Full Grid Blast + Burn & Shield",
                visualDescription = "Four Mighty Morphin heroes unite the Power Blaster with Temple Energy in a blinding golden discharge.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 2,
                grantShield = true,
                vfxStyle = ComboVfxStyle.DRAGON_CANNON,
                primaryColor = MorphinGold,
                secondaryColor = RangerCrimson,
                hitCount = 5,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.QUAD,
                season = RangerSeason.MMPR,
            )
            ComboTier.FULL_TEAM -> ComboAttackDef(
                id = "combo_mmpr_full",
                name = "Mighty Morphin Power Cannon!",
                rangerAId = "mmpr_red",
                rangerBId = "mmpr_green",
                multiplier = 3.65f,
                isAoe = true,
                effectSummary = "FULL TEAM • 365% 6-Hit All-Grid Obliteration + Stun & 20% Heal",
                visualDescription = "All Mighty Morphin warriors assemble the Ultimate Power Cannon, unleashing a prismatic lightning beam across the entire arena.",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                healTeamPercent = 0.20f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.DRAGON_CANNON,
                primaryColor = RangerCrimson,
                secondaryColor = MorphinGold,
                hitCount = 6,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.FULL_TEAM,
                season = RangerSeason.MMPR,
            )
        }

        RangerSeason.DINO_THUNDER -> when (tier) {
            ComboTier.DUO -> ComboAttackDef(
                id = "combo_dino_duo",
                name = "Dino Gem Meteor Nova",
                rangerAId = "dino_red",
                rangerBId = "dino_black",
                multiplier = 2.40f,
                isAoe = true,
                effectSummary = "DUO • 240% 3-Hit AoE Meteor Cleave + Burn (2t)",
                visualDescription = "Twin Dino Gems ignite volcanic fissures and rain twin blazing meteors across the battlefield.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 2,
                vfxStyle = ComboVfxStyle.METEOR_NOVA,
                primaryColor = Color(0xFFFF5400),
                secondaryColor = MorphinGold,
                hitCount = 3,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.DUO,
                season = RangerSeason.DINO_THUNDER,
            )
            ComboTier.TRIO -> ComboAttackDef(
                id = "combo_dino_trio",
                name = "Z-Rex Blaster Tri-Barrage",
                rangerAId = "dino_red",
                rangerBId = "dino_yellow",
                multiplier = 2.90f,
                isAoe = true,
                effectSummary = "TRIO • 290% 4-Hit All-Grid Firestorm + Burn & Armor Break",
                visualDescription = "Tyranno Staff, Ptera Grips, and Brachio Staff combine into the Z-Rex Blaster for a scorching prehistoric volley.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 2,
                vfxStyle = ComboVfxStyle.METEOR_NOVA,
                primaryColor = Color(0xFFD90429),
                secondaryColor = RangerYellow,
                hitCount = 4,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.TRIO,
                season = RangerSeason.DINO_THUNDER,
            )
            ComboTier.QUAD -> ComboAttackDef(
                id = "combo_dino_quad",
                name = "Super Dino Cataclysm",
                rangerAId = "dino_red",
                rangerBId = "dino_black",
                multiplier = 3.30f,
                isAoe = true,
                effectSummary = "QUAD • 330% 5-Hit All-Grid Quake + Burn & 15% Heal",
                visualDescription = "Four Dino Gems roar in unison, shattering the ground with seismic magma shockwaves.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 2,
                healTeamPercent = 0.15f,
                vfxStyle = ComboVfxStyle.METEOR_NOVA,
                primaryColor = MorphinGold,
                secondaryColor = Color(0xFFFF5400),
                hitCount = 5,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.QUAD,
                season = RangerSeason.DINO_THUNDER,
            )
            ComboTier.FULL_TEAM -> ComboAttackDef(
                id = "combo_dino_full",
                name = "Dino Thunder Extinction Finisher!",
                rangerAId = "dino_red",
                rangerBId = "dino_yellow",
                multiplier = 3.70f,
                isAoe = true,
                effectSummary = "FULL TEAM • 370% 6-Hit Meteor Shower + Burn & Team Shield",
                visualDescription = "Full Dino Thunder resonance summons an orbital asteroid impact fueled by all Dino Gems.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 3,
                grantShield = true,
                vfxStyle = ComboVfxStyle.METEOR_NOVA,
                primaryColor = Color(0xFFFF5400),
                secondaryColor = RangerYellow,
                hitCount = 6,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.FULL_TEAM,
                season = RangerSeason.DINO_THUNDER,
            )
        }

        RangerSeason.SPD -> when (tier) {
            ComboTier.DUO -> ComboAttackDef(
                id = "combo_spd_duo",
                name = "Delta Judgment Strike",
                rangerAId = "spd_red",
                rangerBId = "spd_shadow",
                multiplier = 2.65f,
                isAoe = false,
                effectSummary = "DUO • 265% 4-Hit Precision Lane Lock + Stun (1t)",
                visualDescription = "Neon cyan Judgment scanners lock on before synchronized cyber-saber and plasma strikes connect.",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                vfxStyle = ComboVfxStyle.DELTA_JUDGMENT,
                primaryColor = CyberCyan,
                secondaryColor = RangerBlue,
                hitCount = 4,
                range = MoveRange.RANGED_ROW,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.DUO,
                season = RangerSeason.SPD,
            )
            ComboTier.TRIO -> ComboAttackDef(
                id = "combo_spd_trio",
                name = "B-Squad Canine Cannon",
                rangerAId = "spd_red",
                rangerBId = "spd_blue",
                multiplier = 2.95f,
                isAoe = true,
                effectSummary = "TRIO • 295% 5-Hit Column Containment + Stun & Shield",
                visualDescription = "S.P.D. officers lock containment shields and fire the R.I.C. Canine Cannon down the enemy line.",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                grantShield = true,
                vfxStyle = ComboVfxStyle.DELTA_JUDGMENT,
                primaryColor = RangerBlue,
                secondaryColor = CyberCyan,
                hitCount = 5,
                range = MoveRange.RANGED_COLUMN,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.TRIO,
                season = RangerSeason.SPD,
            )
            ComboTier.QUAD -> ComboAttackDef(
                id = "combo_spd_quad",
                name = "SWAT Mode Delta Enforcer",
                rangerAId = "spd_red",
                rangerBId = "spd_shadow",
                multiplier = 3.30f,
                isAoe = true,
                effectSummary = "QUAD • 330% 5-Hit All-Grid Tactical Barrage + Stun",
                visualDescription = "SWAT Armor deploys across the squad for a synchronized hyper-laser sweep of every enemy tile.",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                vfxStyle = ComboVfxStyle.DELTA_JUDGMENT,
                primaryColor = CyberCyan,
                secondaryColor = RangerCrimson,
                hitCount = 5,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.QUAD,
                season = RangerSeason.SPD,
            )
            ComboTier.FULL_TEAM -> ComboAttackDef(
                id = "combo_spd_full",
                name = "S.P.D. Ultimate Containment Verdict!",
                rangerAId = "spd_red",
                rangerBId = "spd_blue",
                multiplier = 3.65f,
                isAoe = true,
                effectSummary = "FULL TEAM • 365% 6-Hit All-Grid Verdict + Stun & Team Shield",
                visualDescription = "Full S.P.D. squad declares GUILTY, enveloping the entire enemy formation in orbital containment beams.",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                grantShield = true,
                vfxStyle = ComboVfxStyle.DELTA_JUDGMENT,
                primaryColor = CyberCyan,
                secondaryColor = MorphinGold,
                hitCount = 6,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.FULL_TEAM,
                season = RangerSeason.SPD,
            )
        }

        RangerSeason.NINJA_STORM -> when (tier) {
            ComboTier.DUO -> ComboAttackDef(
                id = "combo_ninja_duo",
                name = "Hurricane Storm Vortex",
                rangerAId = "ninja_red",
                rangerBId = "ninja_navy",
                multiplier = 2.40f,
                isAoe = true,
                effectSummary = "DUO • 240% 3-Hit Cyclone Sweep + Stun (1t)",
                visualDescription = "Wind and Thunder shinobi fuse fire gales and forked lightning into a swirling vortex.",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                vfxStyle = ComboVfxStyle.HURRICANE_VORTEX,
                primaryColor = RangerCrimson,
                secondaryColor = CyberCyan,
                hitCount = 3,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.DUO,
                season = RangerSeason.NINJA_STORM,
            )
            ComboTier.TRIO -> ComboAttackDef(
                id = "combo_ninja_trio",
                name = "Storm Striker Tri-Elemental",
                rangerAId = "ninja_red",
                rangerBId = "ninja_yellow",
                multiplier = 2.90f,
                isAoe = true,
                effectSummary = "TRIO • 290% 4-Hit All-Grid Storm + Armor Break (2t)",
                visualDescription = "Wind, Earth, and Thunder unite inside the Storm Striker cannon for a shattering elemental blast.",
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                vfxStyle = ComboVfxStyle.HURRICANE_VORTEX,
                primaryColor = RangerYellow,
                secondaryColor = DragonEmerald,
                hitCount = 4,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.TRIO,
                season = RangerSeason.NINJA_STORM,
            )
            ComboTier.QUAD -> ComboAttackDef(
                id = "combo_ninja_quad",
                name = "Thunderstorm Ninja Tempest",
                rangerAId = "ninja_red",
                rangerBId = "ninja_navy",
                multiplier = 3.25f,
                isAoe = true,
                effectSummary = "QUAD • 325% 5-Hit All-Grid Tempest + Poison & Stun",
                visualDescription = "Four Ninja Academy masters strike from shadow clones in a blazing whirlwind of steel and lightning.",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                vfxStyle = ComboVfxStyle.HURRICANE_VORTEX,
                primaryColor = DragonEmerald,
                secondaryColor = CyberCyan,
                hitCount = 5,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.QUAD,
                season = RangerSeason.NINJA_STORM,
            )
            ComboTier.FULL_TEAM -> ComboAttackDef(
                id = "combo_ninja_full",
                name = "Grand Ninja Storm Cataclysm!",
                rangerAId = "ninja_red",
                rangerBId = "ninja_yellow",
                multiplier = 3.65f,
                isAoe = true,
                effectSummary = "FULL TEAM • 365% 6-Hit Grand Cyclone + Stun & 18% Heal",
                visualDescription = "Wind, Thunder, and Samurai energies merge into a towering golden-emerald hurricane over the entire grid.",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                healTeamPercent = 0.18f,
                vfxStyle = ComboVfxStyle.HURRICANE_VORTEX,
                primaryColor = DragonEmerald,
                secondaryColor = MorphinGold,
                hitCount = 6,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.FULL_TEAM,
                season = RangerSeason.NINJA_STORM,
            )
        }

        RangerSeason.MYSTIC_FORCE -> when (tier) {
            ComboTier.DUO -> ComboAttackDef(
                id = "combo_mystic_duo",
                name = "Solaris Rune Cataclysm",
                rangerAId = "mystic_red",
                rangerBId = "mystic_gold",
                multiplier = 2.35f,
                isAoe = true,
                effectSummary = "DUO • 235% 3-Hit Radiant Blast + 20% Team Heal & Shield",
                visualDescription = "Golden arcane circles expand across the stage as phoenix fire and solar light surge outward.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 2,
                healTeamPercent = 0.20f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = MorphinGold,
                secondaryColor = RangerCrimson,
                hitCount = 3,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.DUO,
                season = RangerSeason.MYSTIC_FORCE,
            )
            ComboTier.TRIO -> ComboAttackDef(
                id = "combo_mystic_trio",
                name = "Briarwood Spell-Seal Triad",
                rangerAId = "mystic_red",
                rangerBId = "mystic_green",
                multiplier = 2.85f,
                isAoe = true,
                effectSummary = "TRIO • 285% 4-Hit Arcane Storm + Sleep (1t) & 24% Heal",
                visualDescription = "Phoenix flame, Minotaur earth vines, and Solaris runes weave an unstoppable Briarwood spell seal.",
                statusEffect = StatusEffectType.SLEEP,
                statusDuration = 1,
                healTeamPercent = 0.24f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = DragonEmerald,
                secondaryColor = MorphinGold,
                hitCount = 4,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.TRIO,
                season = RangerSeason.MYSTIC_FORCE,
            )
            ComboTier.QUAD -> ComboAttackDef(
                id = "combo_mystic_quad",
                name = "Legend Mode Mystic Convergence",
                rangerAId = "mystic_red",
                rangerBId = "mystic_gold",
                multiplier = 3.25f,
                isAoe = true,
                effectSummary = "QUAD • 325% 5-Hit Legend Spell + Burn & 26% Heal",
                visualDescription = "Four Mystic Force mages invoke Legend Mode, saturating every enemy slot with astral fire.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 2,
                healTeamPercent = 0.26f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = ShadowViolet,
                secondaryColor = MorphinGold,
                hitCount = 5,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.QUAD,
                season = RangerSeason.MYSTIC_FORCE,
            )
            ComboTier.FULL_TEAM -> ComboAttackDef(
                id = "combo_mystic_full",
                name = "Ancient Titan Grand Spell!",
                rangerAId = "mystic_red",
                rangerBId = "mystic_green",
                multiplier = 3.60f,
                isAoe = true,
                effectSummary = "FULL TEAM • 360% 6-Hit Astral Supernova + 30% Team Heal & Shield",
                visualDescription = "The full Mystic Force coven summons the Ancient Magic Seal to purge darkness and restore the squad.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 2,
                healTeamPercent = 0.30f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = MorphinGold,
                secondaryColor = ShadowViolet,
                hitCount = 6,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.FULL_TEAM,
                season = RangerSeason.MYSTIC_FORCE,
            )
        }

        RangerSeason.IN_SPACE -> when (tier) {
            ComboTier.DUO -> ComboAttackDef(
                id = "combo_space_duo",
                name = "Spiral-Astro Orbital Cross",
                rangerAId = "in_space_red",
                rangerBId = "in_space_blue",
                multiplier = 2.60f,
                isAoe = true,
                effectSummary = "DUO • 260% 4-Hit Cosmic Lane Surge + Stun (1t)",
                visualDescription = "Spiral Saber and Astro Axe lock energy beams for a twin starlight blitz across the enemy lane.",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                vfxStyle = ComboVfxStyle.ASTRO_NOVA,
                primaryColor = RangerCrimson,
                secondaryColor = CyberCyan,
                hitCount = 4,
                range = MoveRange.RANGED_ROW,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.DUO,
                season = RangerSeason.IN_SPACE,
            )
            ComboTier.TRIO -> ComboAttackDef(
                id = "combo_space_trio",
                name = "Quadroblaster Orbital Salvo",
                rangerAId = "in_space_red",
                rangerBId = "in_space_blue",
                multiplier = 2.95f,
                isAoe = true,
                effectSummary = "TRIO • 295% 4-Hit Column Barrage + Armor Break (2t)",
                visualDescription = "Astro Megaship locks orbital telemetry as Space Rangers unleash a piercing star-plasma salvo.",
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                vfxStyle = ComboVfxStyle.ASTRO_NOVA,
                primaryColor = RangerBlue,
                secondaryColor = MorphinGold,
                hitCount = 4,
                range = MoveRange.RANGED_COLUMN,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.TRIO,
                season = RangerSeason.IN_SPACE,
            )
            ComboTier.QUAD -> ComboAttackDef(
                id = "combo_space_quad",
                name = "Quadroblaster Starlight Breaker",
                rangerAId = "in_space_red",
                rangerBId = "in_space_blue",
                multiplier = 3.35f,
                isAoe = true,
                effectSummary = "QUAD • 335% 5-Hit All-Grid Starburst + Stun & Shield",
                visualDescription = "Four Space weapons assemble the Quadroblaster, raining star-forged plasma across all six tiles.",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                grantShield = true,
                vfxStyle = ComboVfxStyle.ASTRO_NOVA,
                primaryColor = CyberCyan,
                secondaryColor = RangerCrimson,
                hitCount = 5,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.QUAD,
                season = RangerSeason.IN_SPACE,
            )
            ComboTier.FULL_TEAM -> ComboAttackDef(
                id = "combo_space_full",
                name = "Astro Megaship Hyper-Nova!",
                rangerAId = "in_space_red",
                rangerBId = "in_space_blue",
                multiplier = 3.70f,
                isAoe = true,
                effectSummary = "FULL TEAM • 370% 6-Hit Orbital Hyper-Nova + Stun & 20% Heal",
                visualDescription = "All Space Rangers surf Galaxy Gliders into a full orbital cannon discharge from the Astro Megaship.",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                healTeamPercent = 0.20f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.ASTRO_NOVA,
                primaryColor = RangerBlue,
                secondaryColor = MorphinGold,
                hitCount = 6,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.FULL_TEAM,
                season = RangerSeason.IN_SPACE,
            )
        }

        RangerSeason.ALIEN -> when (tier) {
            ComboTier.DUO -> ComboAttackDef(
                id = "combo_alien_duo",
                name = "Aquitar Hydro-Blade Surge",
                rangerAId = "alien_white",
                rangerBId = "alien_red",
                multiplier = 2.55f,
                isAoe = true,
                effectSummary = "DUO • 255% 3-Hit Hydro Cleave + Armor Break (2t)",
                visualDescription = "Two Aquitian Rangers weave twin tidal sword arcs across the enemy lane.",
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                vfxStyle = ComboVfxStyle.ASTRO_NOVA,
                primaryColor = CyberCyan,
                secondaryColor = RangerCrimson,
                hitCount = 3,
                range = MoveRange.RANGED_ROW,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.DUO,
                season = RangerSeason.ALIEN,
            )
            ComboTier.TRIO -> ComboAttackDef(
                id = "combo_alien_trio",
                name = "Aquitian Shinobi Tri-Wave",
                rangerAId = "alien_white",
                rangerBId = "alien_blue",
                multiplier = 2.95f,
                isAoe = true,
                effectSummary = "TRIO • 295% 4-Hit Column Torrent + Weaken & Shield",
                visualDescription = "Three Alien Rangers converge from mist clones to unleash a pressurized hydro-blade wave.",
                statusEffect = StatusEffectType.WEAKEN,
                statusDuration = 2,
                grantShield = true,
                vfxStyle = ComboVfxStyle.ASTRO_NOVA,
                primaryColor = CyberCyan,
                secondaryColor = RangerBlue,
                hitCount = 4,
                range = MoveRange.RANGED_COLUMN,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.TRIO,
                season = RangerSeason.ALIEN,
            )
            ComboTier.QUAD -> ComboAttackDef(
                id = "combo_alien_quad",
                name = "Aquitar Shogun Convergence",
                rangerAId = "alien_white",
                rangerBId = "alien_yellow",
                multiplier = 3.35f,
                isAoe = true,
                effectSummary = "QUAD • 335% 5-Hit All-Grid Tidal Storm + Stun & 18% Heal",
                visualDescription = "Four Aquitian warriors focus their pure-water power coins into a sweeping planetary vortex.",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                healTeamPercent = 0.18f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.ASTRO_NOVA,
                primaryColor = CyberCyan,
                secondaryColor = MorphinGold,
                hitCount = 5,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.QUAD,
                season = RangerSeason.ALIEN,
            )
            ComboTier.FULL_TEAM -> ComboAttackDef(
                id = "combo_alien_full",
                name = "Five-Warrior Aquitar Shogun Storm!",
                rangerAId = "alien_white",
                rangerBId = "alien_red",
                multiplier = 3.75f,
                isAoe = true,
                effectSummary = "FULL TEAM • 375% 6-Hit Grand Aquitar Finisher + Stun & 24% Heal",
                visualDescription = "All five Alien Rangers of Aquitar summon the Five-Clan Shogun Seal to obliterate every enemy tile.",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                healTeamPercent = 0.24f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.ASTRO_NOVA,
                primaryColor = CyberCyan,
                secondaryColor = MorphinGold,
                hitCount = 6,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.FULL_TEAM,
                season = RangerSeason.ALIEN,
            )
        }

        RangerSeason.JUNGLE_FURY -> when (tier) {
            ComboTier.DUO -> ComboAttackDef(
                id = "combo_jungle_duo",
                name = "Pai Zhuq Twin Fang Rush",
                rangerAId = "jungle_purple",
                rangerBId = "jungle_purple",
                multiplier = 2.50f,
                isAoe = false,
                effectSummary = "DUO • 250% 4-Hit Wolf Rush + Armor Break (2t)",
                visualDescription = "Channeling wild Animal Spirits into rapid twin violet wolf fang strikes.",
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                vfxStyle = ComboVfxStyle.HURRICANE_VORTEX,
                primaryColor = ShadowViolet,
                secondaryColor = MorphinGold,
                hitCount = 4,
                range = MoveRange.RANGED_ROW,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.DUO,
                season = RangerSeason.JUNGLE_FURY,
            )
            ComboTier.TRIO -> ComboAttackDef(
                id = "combo_jungle_trio",
                name = "Jungle Master Spirit Convergence",
                rangerAId = "jungle_purple",
                rangerBId = "jungle_purple",
                multiplier = 2.95f,
                isAoe = true,
                effectSummary = "TRIO • 295% 5-Hit All-Grid Spirit Surge + Armor Break",
                visualDescription = "Violet Animal Spirit shockwaves tear across every enemy tile.",
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                vfxStyle = ComboVfxStyle.HURRICANE_VORTEX,
                primaryColor = ShadowViolet,
                secondaryColor = CyberCyan,
                hitCount = 5,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.TRIO,
                season = RangerSeason.JUNGLE_FURY,
            )
            ComboTier.QUAD -> ComboAttackDef(
                id = "combo_jungle_quad",
                name = "Jungle Master Wolf Vortex",
                rangerAId = "jungle_purple",
                rangerBId = "jungle_purple",
                multiplier = 3.25f,
                isAoe = true,
                effectSummary = "QUAD • 325% 5-Hit All-Grid Spirit Cyclone + Armor Break & Shield",
                visualDescription = "Four Pai Zhuq spirit totems ignite a roaring violet cyclone across all tiles.",
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                grantShield = true,
                vfxStyle = ComboVfxStyle.HURRICANE_VORTEX,
                primaryColor = ShadowViolet,
                secondaryColor = MorphinGold,
                hitCount = 5,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.QUAD,
                season = RangerSeason.JUNGLE_FURY,
            )
            ComboTier.FULL_TEAM -> ComboAttackDef(
                id = "combo_jungle_full",
                name = "Jungle Pride Claw Cannon!",
                rangerAId = "jungle_purple",
                rangerBId = "jungle_purple",
                multiplier = 3.55f,
                isAoe = true,
                effectSummary = "TEAM • 355% 6-Hit All-Grid Wolf Howl + Stun & 18% Heal",
                visualDescription = "Peak Jungle Master chi explodes into an overwhelming violet Claw Cannon beam.",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                healTeamPercent = 0.18f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.HURRICANE_VORTEX,
                primaryColor = ShadowViolet,
                secondaryColor = MorphinGold,
                hitCount = 6,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.FULL_TEAM,
                season = RangerSeason.JUNGLE_FURY,
            )
        }

        RangerSeason.ZEO -> when (tier) {
            ComboTier.DUO -> ComboAttackDef(
                id = "combo_zeo_duo",
                name = "Zeo Crystal Pyramid Surge",
                rangerAId = "zeo_gold",
                rangerBId = "zeo_gold",
                multiplier = 2.55f,
                isAoe = true,
                effectSummary = "DUO • 255% 3-Hit Triforian Nova + Burn (2t)",
                visualDescription = "Golden Zeo Crystals refract twin pyramid beams across enemy lines.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 2,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = MorphinGold,
                secondaryColor = RangerYellow,
                hitCount = 3,
                range = MoveRange.RANGED_ROW,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.DUO,
                season = RangerSeason.ZEO,
            )
            ComboTier.TRIO -> ComboAttackDef(
                id = "combo_zeo_trio",
                name = "Triforia Golden Triad Strike",
                rangerAId = "zeo_gold",
                rangerBId = "zeo_gold",
                multiplier = 3.00f,
                isAoe = true,
                effectSummary = "TRIO • 300% 4-Hit All-Grid Zeo Burst + Armor Break",
                visualDescription = "Three Triforian warriors synchronize golden Power Staff beams across the grid.",
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = MorphinGold,
                secondaryColor = Color.White,
                hitCount = 4,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.TRIO,
                season = RangerSeason.ZEO,
            )
            ComboTier.QUAD -> ComboAttackDef(
                id = "combo_zeo_quad",
                name = "Zeo Ultra Crystal Matrix",
                rangerAId = "zeo_gold",
                rangerBId = "zeo_gold",
                multiplier = 3.35f,
                isAoe = true,
                effectSummary = "QUAD • 335% 5-Hit All-Grid Zeo Matrix + Burn & Shield",
                visualDescription = "Sub-harmonics from the Zeo Crystal converge in a blazing golden prism barrage.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 2,
                grantShield = true,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = MorphinGold,
                secondaryColor = RangerYellow,
                hitCount = 5,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.QUAD,
                season = RangerSeason.ZEO,
            )
            ComboTier.FULL_TEAM -> ComboAttackDef(
                id = "combo_zeo_full",
                name = "Pyramidis Gold Rush Finisher!",
                rangerAId = "zeo_gold",
                rangerBId = "zeo_gold",
                multiplier = 3.70f,
                isAoe = true,
                effectSummary = "TEAM • 370% 6-Hit All-Grid Pyramid Barrage + Burn & Shield",
                visualDescription = "Pyramidis descends in blinding Triforian light to annihilate all enemies and shield the squad.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 3,
                healTeamPercent = 0.20f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = MorphinGold,
                secondaryColor = CyberCyan,
                hitCount = 6,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.FULL_TEAM,
                season = RangerSeason.ZEO,
            )
        }

        RangerSeason.TURBO -> when (tier) {
            ComboTier.DUO -> ComboAttackDef(
                id = "combo_turbo_duo",
                name = "Turbo Key Twin Ignition",
                rangerAId = "turbo_red",
                rangerBId = "turbo_blue",
                multiplier = 2.55f,
                isAoe = true,
                effectSummary = "DUO • 255% 3-Hit Lane Surge + Armor Break (2t)",
                visualDescription = "Two Turbo Keys lock in, unleashing twin blazing tire-tracks across the enemy lane.",
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                vfxStyle = ComboVfxStyle.DELTA_JUDGMENT,
                primaryColor = RangerCrimson,
                secondaryColor = RangerBlue,
                hitCount = 3,
                range = MoveRange.RANGED_ROW,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.DUO,
                season = RangerSeason.TURBO,
            )
            ComboTier.TRIO -> ComboAttackDef(
                id = "combo_turbo_trio",
                name = "Turbo Weapons Slipstream",
                rangerAId = "turbo_red",
                rangerBId = "turbo_green",
                multiplier = 2.95f,
                isAoe = true,
                effectSummary = "TRIO • 295% 4-Hit Column Barrage + Burn & Shield",
                visualDescription = "Lightning Sword, Thunder Cannon, and Star Chargers align in a scorching slipstream surge.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 2,
                grantShield = true,
                vfxStyle = ComboVfxStyle.DELTA_JUDGMENT,
                primaryColor = RangerCrimson,
                secondaryColor = DragonEmerald,
                hitCount = 4,
                range = MoveRange.RANGED_COLUMN,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.TRIO,
                season = RangerSeason.TURBO,
            )
            ComboTier.QUAD -> ComboAttackDef(
                id = "combo_turbo_quad",
                name = "Turbo R.A.M. Cannon Mode",
                rangerAId = "turbo_red",
                rangerBId = "turbo_yellow",
                multiplier = 3.35f,
                isAoe = true,
                effectSummary = "QUAD • 335% 5-Hit All-Grid Cannon + Armor Break & Shield",
                visualDescription = "Four Turbo arms assemble the Turbo R.A.M. into Cannon Mode, blasting every tile.",
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                grantShield = true,
                vfxStyle = ComboVfxStyle.DELTA_JUDGMENT,
                primaryColor = MorphinGold,
                secondaryColor = RangerCrimson,
                hitCount = 5,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.QUAD,
                season = RangerSeason.TURBO,
            )
            ComboTier.FULL_TEAM -> ComboAttackDef(
                id = "combo_turbo_full",
                name = "Shift Into Turbo: Full R.A.M. Overdrive!",
                rangerAId = "turbo_red",
                rangerBId = "turbo_blue_centurion",
                multiplier = 3.75f,
                isAoe = true,
                effectSummary = "FULL TEAM • 375% 6-Hit All-Grid Overdrive + Stun & 20% Heal",
                visualDescription = "All Turbo Rangers and Blue Centurion fire a supersonic prismatic cannon across the entire grid.",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                healTeamPercent = 0.20f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.DELTA_JUDGMENT,
                primaryColor = RangerCrimson,
                secondaryColor = CyberCyan,
                hitCount = 6,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.FULL_TEAM,
                season = RangerSeason.TURBO,
            )
        }
        RangerSeason.DAIRANGER -> when (tier) {
            ComboTier.DUO -> ComboAttackDef(
                id = "combo_dairanger_duo",
                name = "Heavenly Fire Twin Qi Strike",
                rangerAId = "dairanger_red",
                rangerBId = "mmpr_white",
                multiplier = 2.55f,
                isAoe = false,
                effectSummary = "DUO • 255% 3-Hit Dragon Qi Slash + Burn (2t)",
                visualDescription = "Channeling ancient Earth Prime Qi, allied warriors strike together in blazing crimson arcs.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 2,
                vfxStyle = ComboVfxStyle.DRAGON_CANNON,
                primaryColor = RangerCrimson,
                secondaryColor = MorphinGold,
                hitCount = 3,
                range = MoveRange.MELEE_FRONT,
                style = MoveStyle.MELEE,
                comboTier = ComboTier.DUO,
                season = RangerSeason.DAIRANGER,
            )
            ComboTier.TRIO -> ComboAttackDef(
                id = "combo_dairanger_trio",
                name = "Mythical Qi Triad Burst",
                rangerAId = "dairanger_red",
                rangerBId = "mmpr_white",
                multiplier = 2.95f,
                isAoe = true,
                effectSummary = "TRIO • 295% 4-Hit Column Barrage + Armor Break & Shield",
                visualDescription = "Heavenly Fire Star Qi erupts in sweeping flame vortices across enemy lines.",
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                grantShield = true,
                vfxStyle = ComboVfxStyle.DRAGON_CANNON,
                primaryColor = RangerCrimson,
                secondaryColor = MorphinGold,
                hitCount = 4,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.MELEE,
                comboTier = ComboTier.TRIO,
                season = RangerSeason.DAIRANGER,
            )
            ComboTier.QUAD -> ComboAttackDef(
                id = "combo_dairanger_quad",
                name = "Star Sword Quad Formation",
                rangerAId = "dairanger_red",
                rangerBId = "mmpr_white",
                multiplier = 3.35f,
                isAoe = true,
                effectSummary = "QUAD • 335% 5-Hit All-Grid Qi Tempest + Burn & Team Shield",
                visualDescription = "Four Qi-linked Guardians summon radiant Heavenly Dragons across the Morphin battlefield.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 3,
                grantShield = true,
                vfxStyle = ComboVfxStyle.DRAGON_CANNON,
                primaryColor = RangerCrimson,
                secondaryColor = MorphinGold,
                hitCount = 5,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.QUAD,
                season = RangerSeason.DAIRANGER,
            )
            ComboTier.FULL_TEAM -> ComboAttackDef(
                id = "combo_dairanger_full",
                name = "Heavenly Star Sovereign Volley",
                rangerAId = "dairanger_red",
                rangerBId = "mmpr_white",
                multiplier = 3.80f,
                isAoe = true,
                effectSummary = "FULL TEAM • 380% 6-Hit Dragon Qi Cataclysm + Stun & 20% Heal",
                visualDescription = "Full Heavenly Fire Star unison channels the Red Dragon's primal flame across every foe.",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                healTeamPercent = 0.20f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.DRAGON_CANNON,
                primaryColor = RangerCrimson,
                secondaryColor = MorphinGold,
                hitCount = 6,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.FULL_TEAM,
                season = RangerSeason.DAIRANGER,
            )
        }
        RangerSeason.LOST_GALAXY -> when (tier) {
            ComboTier.DUO -> ComboAttackDef(
                id = "combo_lost_galaxy_duo",
                name = "Quasar Twin Wing Strike",
                rangerAId = "lost_galaxy_green",
                rangerBId = "lost_galaxy_phoenix",
                multiplier = 2.60f,
                isAoe = true,
                effectSummary = "DUO • 260% 3-Hit Condor & Phoenix Cross-Slash + Burn (2t)",
                visualDescription = "Lost Galaxy Green and Phoenix cross their Quasar Sabers in a blazing emerald-cobalt crescent.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 2,
                vfxStyle = ComboVfxStyle.DRAGON_CANNON,
                primaryColor = DragonEmerald,
                secondaryColor = Color(0xFF1D4ED8),
                hitCount = 3,
                range = MoveRange.RANGED_ROW,
                style = MoveStyle.MELEE,
                comboTier = ComboTier.DUO,
                season = RangerSeason.LOST_GALAXY,
            )
            ComboTier.TRIO -> ComboAttackDef(
                id = "combo_lost_galaxy_trio",
                name = "Mirinoi Orion Triad Surge",
                rangerAId = "lost_galaxy_green",
                rangerBId = "lost_galaxy_phoenix",
                multiplier = 3.00f,
                isAoe = true,
                effectSummary = "TRIO • 300% 4-Hit All-Grid Quasar Storm + Armor Break & Shield",
                visualDescription = "Emerald Condor gales and sapphire Phoenix flames spiral together in golden Lights of Orion radiance.",
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                grantShield = true,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = MorphinGold,
                secondaryColor = DragonEmerald,
                hitCount = 4,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.TRIO,
                season = RangerSeason.LOST_GALAXY,
            )
            ComboTier.QUAD -> ComboAttackDef(
                id = "combo_lost_galaxy_quad",
                name = "Galactabeast Orion Resonance",
                rangerAId = "lost_galaxy_green",
                rangerBId = "lost_galaxy_phoenix",
                multiplier = 3.40f,
                isAoe = true,
                effectSummary = "QUAD • 340% 5-Hit Celestial Quasar Barrage + Burn & 15% Heal",
                visualDescription = "Four Quasar Sabers unleash golden Lights of Orion shockwaves across the battlefield.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 2,
                healTeamPercent = 0.15f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = Color(0xFF1D4ED8),
                secondaryColor = MorphinGold,
                hitCount = 5,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.QUAD,
                season = RangerSeason.LOST_GALAXY,
            )
            ComboTier.FULL_TEAM -> ComboAttackDef(
                id = "combo_lost_galaxy_full",
                name = "Quasar Sabers: Lights of Orion Eclipse!",
                rangerAId = "lost_galaxy_green",
                rangerBId = "lost_galaxy_phoenix",
                multiplier = 3.85f,
                isAoe = true,
                effectSummary = "FULL TEAM • 385% 6-Hit All-Grid Quasar Nova + Stun & 20% Heal",
                visualDescription = "Every Galaxy Ranger unleashes the Lights of Orion and Galactabeast fury in one transcendent burst!",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                healTeamPercent = 0.20f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = DragonEmerald,
                secondaryColor = MorphinGold,
                hitCount = 6,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.FULL_TEAM,
                season = RangerSeason.LOST_GALAXY,
            )
        }
        RangerSeason.LIGHTSPEED_RESCUE -> when (tier) {
            ComboTier.DUO -> ComboAttackDef(
                id = "combo_lightspeed_duo",
                name = "Lightspeed Rescue Crossfire",
                rangerAId = "ranger_titanium",
                rangerBId = "ranger_titanium",
                multiplier = 2.60f,
                isAoe = true,
                effectSummary = "DUO • 260% 3-Hit Solar Laser & Rescue Barrage + Burn (2t)",
                visualDescription = "Lightspeed Rescue operatives synchronize Titanium Laser beams in a blinding golden sweep.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 2,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = MorphinGold,
                secondaryColor = CyberCyan,
                hitCount = 3,
                range = MoveRange.RANGED_ROW,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.DUO,
                season = RangerSeason.LIGHTSPEED_RESCUE,
            )
            ComboTier.TRIO -> ComboAttackDef(
                id = "combo_lightspeed_trio",
                name = "Aquabase Solar Array Volley",
                rangerAId = "ranger_titanium",
                rangerBId = "ranger_titanium",
                multiplier = 3.00f,
                isAoe = true,
                effectSummary = "TRIO • 300% 4-Hit All-Grid Solar Cannon + Armor Break & Shield",
                visualDescription = "Mariner Bay orbital telemetry locks onto every threat with piercing golden solar beams.",
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                grantShield = true,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = MorphinGold,
                secondaryColor = Color(0xFF1D4ED8),
                hitCount = 4,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.TRIO,
                season = RangerSeason.LIGHTSPEED_RESCUE,
            )
            ComboTier.QUAD -> ComboAttackDef(
                id = "combo_lightspeed_quad",
                name = "Titanium Rescue Triage Overdrive",
                rangerAId = "ranger_titanium",
                rangerBId = "ranger_titanium",
                multiplier = 3.40f,
                isAoe = true,
                effectSummary = "QUAD • 340% 5-Hit Solar Annihilation + Burn & 15% Heal",
                visualDescription = "Combined Lightspeed Rescue firepower sears enemy ranks while restoring squad vitality.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 2,
                healTeamPercent = 0.15f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = CyberCyan,
                secondaryColor = MorphinGold,
                hitCount = 5,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.QUAD,
                season = RangerSeason.LIGHTSPEED_RESCUE,
            )
            ComboTier.FULL_TEAM -> ComboAttackDef(
                id = "combo_lightspeed_full",
                name = "Lightspeed Rescue: Max Solar Finisher!",
                rangerAId = "ranger_titanium",
                rangerBId = "ranger_titanium",
                multiplier = 3.85f,
                isAoe = true,
                effectSummary = "FULL TEAM • 385% 6-Hit Orbital Solar Barrage + Stun & 20% Heal",
                visualDescription = "Full Lightspeed Rescue unison channels Max Solar orbital power to overwhelm every adversary!",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                healTeamPercent = 0.20f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = MorphinGold,
                secondaryColor = Color(0xFF1D4ED8),
                hitCount = 6,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.FULL_TEAM,
                season = RangerSeason.LIGHTSPEED_RESCUE,
            )
        }
        RangerSeason.OPERATION_OVERDRIVE -> when (tier) {
            ComboTier.DUO -> ComboAttackDef(
                id = "combo_overdrive_duo",
                name = "Drive Defender Twin Surge",
                rangerAId = "overdrive_blue",
                rangerBId = "overdrive_blue",
                multiplier = 2.50f,
                isAoe = false,
                effectSummary = "DUO • 250% 3-Hit Drive Defender Burst + Armor Break",
                visualDescription = "Two Overdrive operatives fire synchronized Drive Defender blasts charged with corona energy.",
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = RangerBlue,
                secondaryColor = MorphinGold,
                hitCount = 3,
                range = MoveRange.RANGED_ROW,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.DUO,
                season = RangerSeason.OPERATION_OVERDRIVE,
            )
            ComboTier.TRIO -> ComboAttackDef(
                id = "combo_overdrive_trio",
                name = "Hovertek Sonic Rotor Volley",
                rangerAId = "overdrive_blue",
                rangerBId = "overdrive_blue",
                multiplier = 2.95f,
                isAoe = true,
                effectSummary = "TRIO • 295% 4-Hit Sonic Rotor Barrage + Burn",
                visualDescription = "Sonic Rotors deploy to sweep enemy formations with high-frequency turbulence.",
                statusEffect = StatusEffectType.BURN,
                statusDuration = 2,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = RangerBlue,
                secondaryColor = CyberCyan,
                hitCount = 4,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.TRIO,
                season = RangerSeason.OPERATION_OVERDRIVE,
            )
            ComboTier.QUAD -> ComboAttackDef(
                id = "combo_overdrive_quad",
                name = "Hartford Gyro-Spire Overdrive",
                rangerAId = "overdrive_blue",
                rangerBId = "overdrive_blue",
                multiplier = 3.45f,
                isAoe = true,
                effectSummary = "QUAD • 345% 5-Hit Gyro-Spire Overdrive + Shield & Heal",
                visualDescription = "Hartford technology channels relentless momentum across the grid.",
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                healTeamPercent = 0.15f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = MorphinGold,
                secondaryColor = RangerBlue,
                hitCount = 5,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.QUAD,
                season = RangerSeason.OPERATION_OVERDRIVE,
            )
            ComboTier.FULL_TEAM -> ComboAttackDef(
                id = "combo_overdrive_full",
                name = "Operation Overdrive: Supreme Crown Arch Finisher!",
                rangerAId = "overdrive_blue",
                rangerBId = "overdrive_blue",
                multiplier = 3.90f,
                isAoe = true,
                effectSummary = "FULL TEAM • 390% 6-Hit Corona Aurora Finisher + Stun & Heal",
                visualDescription = "Full Operation Overdrive unison unleashes the ultimate Hartford Gyro-Spire Crown Arch!",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                healTeamPercent = 0.20f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.SOLARIS_CATACLYSM,
                primaryColor = RangerBlue,
                secondaryColor = MorphinGold,
                hitCount = 6,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.FULL_TEAM,
                season = RangerSeason.OPERATION_OVERDRIVE,
            )
        }
        RangerSeason.TIME_FORCE -> when (tier) {
            ComboTier.DUO -> ComboAttackDef(
                id = "combo_time_force_duo",
                name = "Chrono Dual Time Strike",
                rangerAId = "time_force_pink",
                rangerBId = "time_force_pink",
                multiplier = 2.60f,
                isAoe = true,
                effectSummary = "DUO • 260% 3-Hit Chronos Clock Cross-Cut + Stun (1t)",
                visualDescription = "Time Force operatives summon a holographic clock dial and execute synchronized hilt-to-hilt Time Strikes.",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                vfxStyle = ComboVfxStyle.CROSS_STRIKE,
                primaryColor = Color(0xFFEC4899),
                secondaryColor = CyberCyan,
                hitCount = 3,
                range = MoveRange.RANGED_ROW,
                style = MoveStyle.MELEE,
                comboTier = ComboTier.DUO,
                season = RangerSeason.TIME_FORCE,
            )
            ComboTier.TRIO -> ComboAttackDef(
                id = "combo_time_force_trio",
                name = "Vortex Blaster Tri-Discharge",
                rangerAId = "time_force_pink",
                rangerBId = "time_force_pink",
                multiplier = 3.00f,
                isAoe = true,
                effectSummary = "TRIO • 300% 4-Hit All-Grid Temporal Beam + Armor Break & Shield",
                visualDescription = "Vector Weapons interlock across three vectors, unleashing a sweeping pink-cyan temporal containment salvo.",
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                grantShield = true,
                vfxStyle = ComboVfxStyle.DELTA_JUDGMENT,
                primaryColor = Color(0xFFEC4899),
                secondaryColor = Color.White,
                hitCount = 4,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.TRIO,
                season = RangerSeason.TIME_FORCE,
            )
            ComboTier.QUAD -> ComboAttackDef(
                id = "combo_time_force_quad",
                name = "Vector Cycle Chrono Surge",
                rangerAId = "time_force_pink",
                rangerBId = "time_force_pink",
                multiplier = 3.45f,
                isAoe = true,
                effectSummary = "QUAD • 345% 5-Hit Vector Cycle Overdrive + Stun & 15% Heal",
                visualDescription = "High-speed Vector Cycles carve radiant pink afterimages across the grid before locking all targets inside a Chrono Field.",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                healTeamPercent = 0.15f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.DELTA_JUDGMENT,
                primaryColor = Color(0xFFEC4899),
                secondaryColor = MorphinGold,
                hitCount = 5,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.QUAD,
                season = RangerSeason.TIME_FORCE,
            )
            ComboTier.FULL_TEAM -> ComboAttackDef(
                id = "combo_time_force_full",
                name = "Time Force: Millennium Chrono Judgment!",
                rangerAId = "time_force_pink",
                rangerBId = "time_force_pink",
                multiplier = 3.90f,
                isAoe = true,
                effectSummary = "FULL TEAM • 390% 6-Hit All-Grid Chronos Execution + Stun & 20% Heal",
                visualDescription = "All Time Force defenders unite inside a titanic year-3000 Chrono Clock dial to freeze and shatter the entire enemy formation!",
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                healTeamPercent = 0.20f,
                grantShield = true,
                vfxStyle = ComboVfxStyle.DELTA_JUDGMENT,
                primaryColor = Color(0xFFEC4899),
                secondaryColor = CyberCyan,
                hitCount = 6,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = ComboTier.FULL_TEAM,
                season = RangerSeason.TIME_FORCE,
            )
        }
    }

    /**
     * Evaluates a squad's Same-Season Team Passives, Same-Color Alignment Passives,
     * and Tiered Combo Attacks (Duo / Trio / Quad / Full Team).
     */
    fun evaluateSquad(squadIds: List<String>): SquadSynergySummary {
        val defs = squadIds.distinct().mapNotNull { GameCatalog.getRanger(it) }
        val passives = mutableListOf<ActiveTeamPassive>()
        val unlockedCombos = mutableListOf<ComboAttackDef>()

        // 1. Multi-Season Aware Ranger Team / Season Passives & Tiered Combos
        // Each Ranger can qualify for any season in def.allSeasons, but each Ranger contributes to AT MOST ONE
        // active season bonus in a squad (preventing unintended duplicate bonus stacking).
        val assignedSeasonByRanger = mutableMapOf<String, RangerSeason>()
        // Single-affiliation Rangers bind directly to their primary season first
        val baseCounts = mutableMapOf<RangerSeason, Int>()
        defs.filter { it.additionalSeasons.isEmpty() }.forEach { def ->
            assignedSeasonByRanger[def.id] = def.season
            baseCounts[def.season] = (baseCounts[def.season] ?: 0) + 1
        }
        // Multi-affiliation Rangers choose the single affiliation that best activates or upgrades a season synergy
        // (preferring primary season on tie), guaranteeing zero double-counting across two season passives.
        defs.filter { it.additionalSeasons.isNotEmpty() }.forEach { def ->
            val bestSeason = def.allSeasons.maxWithOrNull(
                compareBy<RangerSeason>(
                    { (baseCounts[it] ?: 0) >= 1 }, // prefers activating/extending an active season
                    { baseCounts[it] ?: 0 },
                    { it == def.season },            // tie-break to canonical primary season
                ),
            ) ?: def.season
            assignedSeasonByRanger[def.id] = bestSeason
            baseCounts[bestSeason] = (baseCounts[bestSeason] ?: 0) + 1
        }

        val bySeason = defs.groupBy { assignedSeasonByRanger[it.id] ?: it.season }
        var bestTierCombo: Pair<ComboTier, ComboAttackDef>? = null

        bySeason.entries
            .sortedByDescending { it.value.size }
            .forEach { (season, members) ->
                val count = members.size
                if (count >= 2) {
                    val seasonAvailableCount = GameCatalog.rangers.count { season in it.allSeasons }
                    // Reach FULL_TEAM if 5+ same-season Rangers OR player deployed every available Ranger from a 3+ season alongside a full 5+ squad
                    val effectiveTier = when {
                        count >= 5 || (count >= 4 && count == seasonAvailableCount && defs.size >= 5) -> ComboTier.FULL_TEAM
                        count == 4 -> ComboTier.QUAD
                        count == 3 -> ComboTier.TRIO
                        else -> ComboTier.DUO
                    }
                    val combo = seasonComboFor(season, effectiveTier)
                    unlockedCombos.add(combo)
                    if (bestTierCombo == null || effectiveTier.minMembers > bestTierCombo.first.minMembers) {
                        bestTierCombo = effectiveTier to combo
                    }

                    val multiNotes = members.mapNotNull { m ->
                        if (m.season != season) "${m.name} (via ${season.label})" else null
                    }
                    val category = if (multiNotes.isNotEmpty()) SynergyCategory.MULTI_AFFILIATION else SynergyCategory.SEASON

                    val passive = when (effectiveTier) {
                        ComboTier.FULL_TEAM -> ActiveTeamPassive(
                            id = "team_${season.name.lowercase()}_full",
                            title = "${season.label} Full Team ($count)",
                            subtitle = "+26% ATK • +20% HP • +14% DEF • +10 SPD • +12 EP",
                            isColorSynergy = false,
                            accentColor = season.accent,
                            hpBonusPct = 0.20f,
                            atkBonusPct = 0.26f,
                            defBonusPct = 0.14f,
                            spdBonus = 10,
                            critBonusPct = 8,
                            startEpBonus = 12,
                            category = category,
                            qualifyingNotes = multiNotes,
                        )
                        ComboTier.QUAD -> ActiveTeamPassive(
                            id = "team_${season.name.lowercase()}_quad",
                            title = "${season.label} Quad Team ($count)",
                            subtitle = "+18% ATK • +15% HP • +10% DEF • +7 SPD",
                            isColorSynergy = false,
                            accentColor = season.accent,
                            hpBonusPct = 0.15f,
                            atkBonusPct = 0.18f,
                            defBonusPct = 0.10f,
                            spdBonus = 7,
                            critBonusPct = 5,
                            startEpBonus = 8,
                            category = category,
                            qualifyingNotes = multiNotes,
                        )
                        ComboTier.TRIO -> ActiveTeamPassive(
                            id = "team_${season.name.lowercase()}_trio",
                            title = "${season.label} Trio Team ($count)",
                            subtitle = "+13% ATK • +10% HP • +5 SPD",
                            isColorSynergy = false,
                            accentColor = season.accent,
                            hpBonusPct = 0.10f,
                            atkBonusPct = 0.13f,
                            defBonusPct = 0.05f,
                            spdBonus = 5,
                            critBonusPct = 3,
                            startEpBonus = 5,
                            category = category,
                            qualifyingNotes = multiNotes,
                        )
                        ComboTier.DUO -> ActiveTeamPassive(
                            id = "team_${season.name.lowercase()}_duo",
                            title = "${season.label} Duo Sync ($count)",
                            subtitle = "+8% ATK • +6% HP",
                            isColorSynergy = false,
                            accentColor = season.accent,
                            hpBonusPct = 0.06f,
                            atkBonusPct = 0.08f,
                            category = category,
                            qualifyingNotes = multiNotes,
                        )
                    }
                    passives.add(passive)
                }
            }

        val squadSet = defs.map { it.id }.toSet()

        // 1a. Dedicated Two-Ranger Partnerships (clearly distinguished from Season Bonuses — zero duplicate stacking)
        if ("ninja_crimson" in squadSet && "ninja_navy" in squadSet) {
            passives.add(
                ActiveTeamPassive(
                    id = "partnership_thunder_brothers",
                    title = "Thunder Ranger Partnership",
                    subtitle = "+10% ATK • +8% DEF • +6% CRIT • +8 Start EP (Crimson + Navy)",
                    isColorSynergy = false,
                    accentColor = Color(0xFF991B1B),
                    atkBonusPct = 0.10f,
                    defBonusPct = 0.08f,
                    critBonusPct = 6,
                    startEpBonus = 8,
                    category = SynergyCategory.PARTNERSHIP,
                    qualifyingNotes = listOf("Crimson Thunder Ranger + Navy Thunder Ranger Duo"),
                ),
            )
            GameCatalog.comboAttacks.find { it.id == "combo_thunder_brothers" }?.let { thunderCombo ->
                if (unlockedCombos.none { it.id == thunderCombo.id }) {
                    unlockedCombos.add(thunderCombo)
                }
            }
        }

        if ("ninja_red" in squadSet && "ninja_blue" in squadSet && "ninja_yellow" in squadSet) {
            passives.add(
                ActiveTeamPassive(
                    id = "partnership_wind_trio",
                    title = "Wind Academy Core Trio",
                    subtitle = "+8% HP • +7 SPD • +6 Start EP (Red Wind • Blue Wind • Yellow Wind)",
                    isColorSynergy = false,
                    accentColor = Color(0xFF0EA5E9),
                    hpBonusPct = 0.08f,
                    spdBonus = 7,
                    startEpBonus = 6,
                    category = SynergyCategory.PARTNERSHIP,
                    qualifyingNotes = listOf("Air, Water & Earth Wind Rangers"),
                ),
            )
        }

        // Also include any cross-season classic pair combos not already covered by a tiered season combo
        GameCatalog.comboAttacks.forEach { classic ->
            if (classic.rangerAId in squadSet && classic.rangerBId in squadSet) {
                val seasonA = GameCatalog.getRanger(classic.rangerAId)?.season
                val seasonB = GameCatalog.getRanger(classic.rangerBId)?.season
                val coveredBySeasonCombo = seasonA != null && seasonA == seasonB &&
                    unlockedCombos.any { it.season == seasonA }
                if (!coveredBySeasonCombo && unlockedCombos.none { it.id == classic.id }) {
                    unlockedCombos.add(classic)
                }
            }
        }

        // 1b. Special Multi-Season Cross-Team Synergy: Ninjor (MMPR + Alien) + Alien Rangers
        // Avoids duplicate raw Alien HP/ATK stacking if Ninjor already contributed to the Alien season passive.
        val hasNinjor = "mmpr_ninjor" in squadSet
        val pureAlienCount = defs.count { it.season == RangerSeason.ALIEN }
        val ninjorAssignedSeason = assignedSeasonByRanger["mmpr_ninjor"]
        if (hasNinjor && pureAlienCount >= 1) {
            val amplified = pureAlienCount >= 2
            val statDupGuarded = ninjorAssignedSeason != null && (bySeason[ninjorAssignedSeason]?.size ?: 0) >= 2
            passives.add(
                ActiveTeamPassive(
                    id = "synergy_ninjor_alien",
                    title = if (amplified) "Temple & Aquitar Alliance (Ninjor + $pureAlienCount Alien)" else "Temple & Aquitar Bond (Ninjor + Alien)",
                    subtitle = if (statDupGuarded) {
                        "+${if (amplified) 7 else 5} SPD • +${if (amplified) 5 else 3}% CRIT • +${if (amplified) 10 else 6} EP (Multi-Season Unstacked)"
                    } else if (amplified) {
                        "+12% ATK • +10% HP • +8 SPD • +10 Start EP"
                    } else {
                        "+8% ATK • +6% HP • +5 SPD • +6 Start EP"
                    },
                    isColorSynergy = false,
                    accentColor = CyberCyan,
                    hpBonusPct = if (statDupGuarded) 0f else if (amplified) 0.10f else 0.06f,
                    atkBonusPct = if (statDupGuarded) 0f else if (amplified) 0.12f else 0.08f,
                    spdBonus = if (amplified) 7 else 5,
                    critBonusPct = if (amplified) 5 else 3,
                    startEpBonus = if (amplified) 10 else 6,
                    category = SynergyCategory.MULTI_AFFILIATION,
                    qualifyingNotes = listOf("Ninjor (MMPR + Alien Affiliation)"),
                ),
            )
            val ninjorAlienCombo = ComboAttackDef(
                id = "combo_ninjor_alien_alliance",
                name = "Temple-Aquitar Shogun Convergence",
                rangerAId = "mmpr_ninjor",
                rangerBId = defs.firstOrNull { it.season == RangerSeason.ALIEN }?.id ?: "alien_white",
                multiplier = if (amplified) 3.05f else 2.65f,
                isAoe = true,
                effectSummary = if (amplified) {
                    "ALLIANCE • 305% 5-Hit Temple-Hydro Storm + Armor Break & Shield"
                } else {
                    "ALLIANCE • 265% 4-Hit Temple-Hydro Slash + Armor Break"
                },
                visualDescription = "Ninjor channels ancient Power Coin energy into the Alien Rangers' blades for a sacred Aquitian cyclone.",
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                grantShield = amplified,
                vfxStyle = ComboVfxStyle.HURRICANE_VORTEX,
                primaryColor = CyberCyan,
                secondaryColor = MorphinGold,
                hitCount = if (amplified) 5 else 4,
                range = MoveRange.ALL_ENEMIES,
                style = MoveStyle.RANGED,
                comboTier = if (amplified) ComboTier.TRIO else ComboTier.DUO,
            )
            if (unlockedCombos.none { it.id == ninjorAlienCombo.id }) {
                unlockedCombos.add(ninjorAlienCombo)
            }
            if (bestTierCombo == null ||
                (pureAlienCount == 1 && bestTierCombo.first == ComboTier.DUO && bestTierCombo.second.season == RangerSeason.ALIEN)
            ) {
                bestTierCombo = (ninjorAlienCombo.comboTier ?: ComboTier.DUO) to ninjorAlienCombo
            }
        }

        // 2. Same-Color Alignment Passives (2+ Rangers sharing a GemColor)
        val byColor = defs.groupBy { it.gemColor }
        byColor.entries
            .sortedByDescending { it.value.size }
            .forEach { (gemColor, members) ->
                val count = members.size
                if (count >= 2) {
                    val isMajor = count >= 3
                    val scale = if (isMajor) 1.65f else 1.0f
                    val tierTag = if (isMajor) "Chromatic Surge ($count)" else "Color Link ($count)"
                    val colorPassive = when (gemColor) {
                        GemColor.RED -> ActiveTeamPassive(
                            id = "color_red_$count",
                            title = "Crimson $tierTag",
                            subtitle = "+${(10 * scale).roundToInt()}% ATK • +${(4 * scale).roundToInt()}% CRIT",
                            isColorSynergy = true,
                            accentColor = gemColor.accent,
                            atkBonusPct = 0.10f * scale,
                            critBonusPct = (4 * scale).roundToInt(),
                        )
                        GemColor.BLUE -> ActiveTeamPassive(
                            id = "color_blue_$count",
                            title = "Cobalt $tierTag",
                            subtitle = "+${(12 * scale).roundToInt()}% DEF • +${(6 * scale).roundToInt()} Start EP",
                            isColorSynergy = true,
                            accentColor = gemColor.accent,
                            defBonusPct = 0.12f * scale,
                            startEpBonus = (6 * scale).roundToInt(),
                        )
                        GemColor.GREEN -> ActiveTeamPassive(
                            id = "color_green_$count",
                            title = "Emerald $tierTag",
                            subtitle = "+${(8 * scale).roundToInt()}% HP • +${(6 * scale).roundToInt()} SPD • +${(5 * scale).roundToInt()}% CRIT",
                            isColorSynergy = true,
                            accentColor = gemColor.accent,
                            hpBonusPct = 0.08f * scale,
                            spdBonus = (6 * scale).roundToInt(),
                            critBonusPct = (5 * scale).roundToInt(),
                        )
                        GemColor.YELLOW -> ActiveTeamPassive(
                            id = "color_yellow_$count",
                            title = "Solar $tierTag",
                            subtitle = "+${(9 * scale).roundToInt()} SPD • +${(8 * scale).roundToInt()}% ATK",
                            isColorSynergy = true,
                            accentColor = gemColor.accent,
                            atkBonusPct = 0.08f * scale,
                            spdBonus = (9 * scale).roundToInt(),
                        )
                        GemColor.BLACK -> ActiveTeamPassive(
                            id = "color_black_$count",
                            title = "Obsidian $tierTag",
                            subtitle = "+${(9 * scale).roundToInt()}% ATK • +${(9 * scale).roundToInt()}% DEF",
                            isColorSynergy = true,
                            accentColor = gemColor.accent,
                            atkBonusPct = 0.09f * scale,
                            defBonusPct = 0.09f * scale,
                        )
                        GemColor.GOLD -> ActiveTeamPassive(
                            id = "color_gold_$count",
                            title = "Aurelia $tierTag",
                            subtitle = "+${(12 * scale).roundToInt()}% HP • +${(8 * scale).roundToInt()}% DEF • +${(6 * scale).roundToInt()} EP",
                            isColorSynergy = true,
                            accentColor = gemColor.accent,
                            hpBonusPct = 0.12f * scale,
                            defBonusPct = 0.08f * scale,
                            startEpBonus = (6 * scale).roundToInt(),
                        )
                    }
                    passives.add(colorPassive)
                }
            }

        val primaryCombo = bestTierCombo?.second
            ?: unlockedCombos.firstOrNull()
            ?: GameCatalog.fallbackCombo

        return SquadSynergySummary(
            activePassives = passives,
            totalHpBonusPct = passives.sumOf { it.hpBonusPct.toDouble() }.toFloat().coerceAtMost(0.60f),
            totalAtkBonusPct = passives.sumOf { it.atkBonusPct.toDouble() }.toFloat().coerceAtMost(0.60f),
            totalDefBonusPct = passives.sumOf { it.defBonusPct.toDouble() }.toFloat().coerceAtMost(0.55f),
            totalSpdBonus = passives.sumOf { it.spdBonus }.coerceAtMost(28),
            totalCritBonusPct = passives.sumOf { it.critBonusPct }.coerceAtMost(25),
            totalStartEpBonus = passives.sumOf { it.startEpBonus }.coerceAtMost(35),
            primaryCombo = primaryCombo,
            primaryComboTier = bestTierCombo?.first ?: primaryCombo.comboTier,
            unlockedCombos = unlockedCombos,
        )
    }
}

enum class RangerComboGroup(val title: String) {
    TWO_RANGER("2-Ranger Combos"),
    THREE_RANGER("3-Ranger Combos"),
    TEAM("Team Combos"),
}

data class RangerComboEntry(
    val id: String,
    val title: String,
    val group: RangerComboGroup,
    val badgeLabel: String,
    val requirementText: String,
    val requiredRangerIds: List<String>,
    val effectSummary: String,
    val description: String,
    val accentColor: Color,
)

data class RangerCombosSummary(
    val rangerId: String,
    val twoRangerCombos: List<RangerComboEntry>,
    val threeRangerCombos: List<RangerComboEntry>,
    val teamCombos: List<RangerComboEntry>,
) {
    val totalCount: Int
        get() = twoRangerCombos.size + threeRangerCombos.size + teamCombos.size
}

/**
 * Authoritative query helper returning ONLY real, data-supported Ranger combinations
 * defined across [GameCatalog.comboAttacks] and [TeamSynergyEngine].
 */
object RangerComboQueryEngine {

    fun combosForRanger(rangerId: String): RangerCombosSummary {
        val def = GameCatalog.getRanger(rangerId)
            ?: return RangerCombosSummary(rangerId, emptyList(), emptyList(), emptyList())

        val twoRanger = mutableListOf<RangerComboEntry>()
        val threeRanger = mutableListOf<RangerComboEntry>()
        val teamCombos = mutableListOf<RangerComboEntry>()
        val seenIds = mutableSetOf<String>()

        // 1. Canonical 2-Ranger Pair Combos from GameCatalog.comboAttacks
        GameCatalog.comboAttacks
            .filter { it.rangerAId == def.id || it.rangerBId == def.id }
            .forEach { combo ->
                val partnerId = if (combo.rangerAId == def.id) combo.rangerBId else combo.rangerAId
                val partner = GameCatalog.getRanger(partnerId)
                if (partner != null && seenIds.add("pair_${combo.id}")) {
                    val partnerNote = if (combo.id == "combo_thunder_brothers") {
                        "Deploy ${def.name} + ${partner.name} (Also activates Thunder Ranger Partnership: +10% ATK, +8% DEF, +6% CRIT, +8 Start EP)"
                    } else {
                        "Deploy ${def.name} + ${partner.name}"
                    }
                    twoRanger.add(
                        RangerComboEntry(
                            id = "pair_${combo.id}",
                            title = combo.name,
                            group = RangerComboGroup.TWO_RANGER,
                            badgeLabel = "PAIR COMBO",
                            requirementText = partnerNote,
                            requiredRangerIds = listOf(def.id, partner.id),
                            effectSummary = combo.effectSummary,
                            description = combo.visualDescription,
                            accentColor = combo.primaryColor,
                        ),
                    )
                }
            }

        // 2. Wind Academy Core Trio Partnership (3 specific Ninja Storm Rangers)
        if (def.id in setOf("ninja_red", "ninja_blue", "ninja_yellow")) {
            val windIds = listOf("ninja_red", "ninja_blue", "ninja_yellow")
            val names = windIds.mapNotNull { GameCatalog.getRanger(it)?.name }.joinToString(" + ")
            if (seenIds.add("partnership_wind_trio")) {
                threeRanger.add(
                    RangerComboEntry(
                        id = "partnership_wind_trio",
                        title = "Wind Academy Core Trio",
                        group = RangerComboGroup.THREE_RANGER,
                        badgeLabel = "TRIO SYNERGY",
                        requirementText = "Deploy all 3: $names",
                        requiredRangerIds = windIds,
                        effectSummary = "+8% HP • +7 SPD • +6 Start EP (Stacks cleanly with Ninja Storm Trio)",
                        description = "Unites the Air, Water, and Earth disciples of the Wind Ninja Academy in synchronized combat.",
                        accentColor = Color(0xFF0EA5E9),
                    ),
                )
            }
        }

        // 3. Multi-Season Cross-Team Bond: Ninjor (MMPR + Alien) + Alien Rangers
        if (def.id == "mmpr_ninjor" || def.season == RangerSeason.ALIEN) {
            val alienTeamIds = GameCatalog.rangers.filter { it.season == RangerSeason.ALIEN }.map { it.id }
            val partnerSample = if (def.id == "mmpr_ninjor") {
                listOf("mmpr_ninjor", "alien_white")
            } else {
                listOf(def.id, "mmpr_ninjor")
            }
            if (seenIds.add("ninjor_alien_bond_duo")) {
                twoRanger.add(
                    RangerComboEntry(
                        id = "ninjor_alien_bond_duo",
                        title = "Temple-Aquitar Shogun Convergence (Bond)",
                        group = RangerComboGroup.TWO_RANGER,
                        badgeLabel = "ALLIANCE DUO",
                        requirementText = if (def.id == "mmpr_ninjor") {
                            "Deploy Ninjor + any 1 Alien Ranger of Aquitar"
                        } else {
                            "Deploy ${def.name} + Ninjor"
                        },
                        requiredRangerIds = partnerSample,
                        effectSummary = "265% 4-Hit AoE + Armor Break (2t) • Bond: +8% ATK, +6% HP, +5 SPD, +6 Start EP",
                        description = "Ninjor channels ancient Power Coin energy into the Aquitian blade for a Temple-Hydro cyclone.",
                        accentColor = CyberCyan,
                    ),
                )
            }
            if (alienTeamIds.size >= 2 && seenIds.add("ninjor_alien_alliance_trio")) {
                val trioIds = if (def.id == "mmpr_ninjor") {
                    listOf("mmpr_ninjor") + alienTeamIds.take(2)
                } else {
                    val secondAlien = alienTeamIds.firstOrNull { it != def.id }
                    listOfNotNull(def.id, "mmpr_ninjor", secondAlien)
                }
                threeRanger.add(
                    RangerComboEntry(
                        id = "ninjor_alien_alliance_trio",
                        title = "Temple-Aquitar Shogun Convergence (Alliance)",
                        group = RangerComboGroup.THREE_RANGER,
                        badgeLabel = "ALLIANCE 3+",
                        requirementText = if (def.id == "mmpr_ninjor") {
                            "Deploy Ninjor + any 2+ Alien Rangers"
                        } else {
                            "Deploy ${def.name} + Ninjor + 1+ other Alien Ranger"
                        },
                        requiredRangerIds = trioIds,
                        effectSummary = "305% 5-Hit AoE + Armor Break & Team Shield • Alliance: +7 SPD, +5% CRIT, +10 EP",
                        description = "Ninjor and multiple Aquitar Rangers unleash an amplified Shogun-Hydro hurricane across the battlefield.",
                        accentColor = MorphinGold,
                    ),
                )
            }
        }

        // 4. Reachable Tiered Season Team Combos (Duo / Trio / Quad / Full Team) per Ranger affiliation
        def.allSeasons.forEach { season ->
            val seasonMembers = GameCatalog.rangers.filter { season in it.allSeasons }
            val availableCount = seasonMembers.size
            val partnerPreviews = seasonMembers.filter { it.id != def.id }.map { it.id }

            if (availableCount >= 2) {
                val duo = TeamSynergyEngine.seasonComboFor(season, ComboTier.DUO)
                if (seenIds.add("season_${season.name}_duo")) {
                    twoRanger.add(
                        RangerComboEntry(
                            id = duo.id,
                            title = duo.name,
                            group = RangerComboGroup.TWO_RANGER,
                            badgeLabel = "${season.badgeCode} DUO",
                            requirementText = "Deploy ${def.name} + any 1 other ${season.label} Ranger ($availableCount eligible)",
                            requiredRangerIds = (listOf(def.id) + partnerPreviews.take(1)),
                            effectSummary = "${duo.effectSummary} • Passive: +8% ATK, +6% HP",
                            description = duo.visualDescription,
                            accentColor = season.accent,
                        ),
                    )
                }
            }

            if (availableCount >= 3) {
                val trio = TeamSynergyEngine.seasonComboFor(season, ComboTier.TRIO)
                if (seenIds.add("season_${season.name}_trio")) {
                    threeRanger.add(
                        RangerComboEntry(
                            id = trio.id,
                            title = trio.name,
                            group = RangerComboGroup.THREE_RANGER,
                            badgeLabel = "${season.badgeCode} TRIO",
                            requirementText = "Deploy ${def.name} + any 2 other ${season.label} Rangers",
                            requiredRangerIds = (listOf(def.id) + partnerPreviews.take(2)),
                            effectSummary = "${trio.effectSummary} • Passive: +13% ATK, +10% HP, +5 SPD, +3% CRIT",
                            description = trio.visualDescription,
                            accentColor = season.accent,
                        ),
                    )
                }
            }

            if (availableCount >= 4) {
                val quad = TeamSynergyEngine.seasonComboFor(season, ComboTier.QUAD)
                if (seenIds.add("season_${season.name}_quad")) {
                    teamCombos.add(
                        RangerComboEntry(
                            id = quad.id,
                            title = quad.name,
                            group = RangerComboGroup.TEAM,
                            badgeLabel = "${season.badgeCode} QUAD",
                            requirementText = "Deploy ${def.name} + any 3 other ${season.label} Rangers",
                            requiredRangerIds = (listOf(def.id) + partnerPreviews.take(3)),
                            effectSummary = "${quad.effectSummary} • Passive: +18% ATK, +15% HP, +10% DEF, +7 SPD",
                            description = quad.visualDescription,
                            accentColor = season.accent,
                        ),
                    )
                }

                val fullTeam = TeamSynergyEngine.seasonComboFor(season, ComboTier.FULL_TEAM)
                val reqDesc = if (availableCount >= 5) {
                    "Deploy ${def.name} + any 4 other ${season.label} Rangers (5+ squad)"
                } else {
                    "Deploy all $availableCount ${season.label} Rangers together in a 5-Ranger squad"
                }
                if (seenIds.add("season_${season.name}_full")) {
                    teamCombos.add(
                        RangerComboEntry(
                            id = fullTeam.id,
                            title = fullTeam.name,
                            group = RangerComboGroup.TEAM,
                            badgeLabel = "${season.badgeCode} FULL TEAM",
                            requirementText = reqDesc,
                            requiredRangerIds = (listOf(def.id) + partnerPreviews.take(4)),
                            effectSummary = "${fullTeam.effectSummary} • Passive: +26% ATK, +20% HP, +14% DEF, +10 SPD, +12 EP",
                            description = fullTeam.visualDescription,
                            accentColor = season.accent,
                        ),
                    )
                }
            }
        }

        return RangerCombosSummary(
            rangerId = def.id,
            twoRangerCombos = twoRanger,
            threeRangerCombos = threeRanger,
            teamCombos = teamCombos,
        )
    }
}

/**
 * Zord Stat Breakdown calculator and Assigned Pilot / Ranger Team Passive engine.
 */
object ZordSynergyCatalog {

    private val assignedPilotsByZord: Map<String, List<String>> = mapOf(
        "zord_dino_megazord" to listOf("mmpr_red", "mmpr_blue", "mmpr_pink", "mmpr_white"),
        "zord_dragonzord" to listOf("mmpr_green", "mmpr_white"),
        "zord_dragonzord_battle_mode" to listOf("mmpr_green", "mmpr_blue", "mmpr_white", "mmpr_red"),
        "zord_thundersaurus" to listOf("dino_red", "dino_yellow", "dino_black", "dino_white"),
        "zord_delta_squad" to listOf("spd_red", "spd_blue", "spd_shadow", "spd_green"),
        "zord_solaris_titan" to listOf("mystic_gold", "mystic_red", "mystic_green", "mystic_blue"),
        "zord_shogun_megazord" to listOf("alien_white", "alien_red", "alien_blue", "alien_yellow", "alien_black", "mmpr_ninjor"),
        "zord_white_falcon" to listOf("mmpr_white", "mmpr_ninjor", "mmpr_pink"),
        "zord_white_tiger_megazord" to listOf("mmpr_white", "mmpr_red"),
        "zord_turbo_red_lightning" to listOf("turbo_red"),
        "zord_turbo_mountain_blaster" to listOf("turbo_blue"),
        "zord_turbo_desert_thunder" to listOf("turbo_green"),
        "zord_turbo_dune_star" to listOf("turbo_yellow"),
        "zord_turbo_wind_chaser" to listOf("turbo_pink"),
        "zord_turbo_megazord" to listOf("turbo_red", "turbo_blue", "turbo_green", "turbo_yellow", "turbo_pink"),
        "zord_robo_racer" to listOf("turbo_blue_centurion"),
        "zord_crimson_beetle" to listOf("ninja_crimson"),
        "zord_navy_beetle" to listOf("ninja_navy"),
        "zord_samurai_star" to listOf("ninja_green"),
        AuricConquerorRules.GIANT_ZORD_ID to listOf(AuricConquerorRules.RANGER_ID),
        AuricConquerorRules.NINJOR_BATTLE_MODE_ZORD_ID to listOf(AuricConquerorRules.NINJOR_RANGER_ID),
        AuricConquerorRules.TOROZORD_ID to listOf(AuricConquerorRules.MAGNA_DEFENDER_RANGER_ID),
        "zord_tor_shuttle" to listOf("ranger_turtle"),
        "zord_max_solarzord" to listOf("ranger_titanium"),
        "zord_red_dragon_thunder" to listOf("dairanger_red"),
        "zord_astro_megazord" to listOf("in_space_red", "in_space_black", "in_space_blue", "in_space_yellow", "in_space_pink"),
        "zord_astro_megaship" to listOf("in_space_yellow", "in_space_pink", "in_space_red", "in_space_black", "in_space_blue"),
        "zord_mega_winger" to listOf("in_space_silver"),
        "zord_condor_galactazord" to listOf("lost_galaxy_green"),
        "zord_stratoforce_megazord" to listOf("lost_galaxy_phoenix"),
        "zord_artillatron" to listOf("ranger_phantom"),
    )

    fun assignedPilotIds(zordId: String): List<String> = assignedPilotsByZord[zordId].orEmpty()

    fun baseSpeed(zordId: String): Int = when (zordId) {
        "zord_tor_shuttle" -> 84
        "zord_max_solarzord" -> 108
        "zord_red_dragon_thunder" -> 106
        "zord_astro_megazord", "zord_astro_megaship" -> 106
        "zord_mega_winger" -> 112
        "zord_condor_galactazord" -> 112
        "zord_stratoforce_megazord" -> 110
        "zord_white_falcon" -> 104
        "zord_white_tiger_megazord" -> 98
        "zord_samurai_star" -> 104
        "zord_turbo_wind_chaser" -> 102
        "zord_turbo_red_lightning" -> 100
        "zord_turbo_dune_star" -> 98
        "zord_delta_squad" -> 96
        "zord_robo_racer" -> 96
        "zord_crimson_beetle" -> 95
        "zord_turbo_megazord" -> 94
        "zord_turbo_mountain_blaster" -> 93
        "zord_dragonzord" -> 92
        "zord_dragonzord_battle_mode" -> 92
        "zord_navy_beetle" -> 91
        "zord_shogun_megazord" -> 90
        "zord_thundersaurus" -> 88
        AuricConquerorRules.GIANT_ZORD_ID -> 88
        AuricConquerorRules.NINJOR_BATTLE_MODE_ZORD_ID -> 96
        AuricConquerorRules.TOROZORD_ID -> 96
        "zord_turbo_desert_thunder" -> 87
        "zord_dino_megazord" -> 86
        "zord_solaris_titan" -> 82
        else -> 85
    }

    fun evaluatePassive(zord: ZordDef, squadIds: List<String>): ZordPassiveBonus {
        val squadSet = squadIds.toSet()
        val assignedIds = assignedPilotIds(zord.id)
        val matchedPilots = assignedIds.filter { it in squadSet }
        val seasonTeamCount = squadSet.count { id ->
            val ranger = GameCatalog.getRanger(id)
            ranger != null && zord.season in ranger.allSeasons
        }

        val isPilotActive = matchedPilots.isNotEmpty()
        val isTeamActive = seasonTeamCount >= 2

        val pilotAtk = when (matchedPilots.size) {
            0 -> 0f
            1 -> 0.14f
            else -> 0.22f
        }
        val pilotHp = when (matchedPilots.size) {
            0 -> 0f
            1 -> 0.12f
            else -> 0.18f
        }
        val pilotDef = if (matchedPilots.isNotEmpty()) 0.10f else 0f
        val pilotCharge = if (matchedPilots.isNotEmpty()) 6 else 0

        val teamAtk = if (isTeamActive) 0.10f else 0f
        val teamDef = if (isTeamActive) 0.10f else 0f
        val teamSpd = if (isTeamActive) 8 else 0
        val teamCharge = if (isTeamActive) 4 else 0

        val pilotNames = matchedPilots.mapNotNull { GameCatalog.getRanger(it)?.name }
        val requiredPilotNames = assignedIds.mapNotNull { GameCatalog.getRanger(it)?.name }

        val title = when {
            isPilotActive && isTeamActive -> "FULL COCKPIT SYNC"
            isPilotActive -> "ASSIGNED PILOT LINK"
            isTeamActive -> "${zord.season.badgeCode} TEAM LINK"
            else -> "PILOT SYNC INACTIVE"
        }

        val summary = when {
            isPilotActive && isTeamActive ->
                "Pilots (${pilotNames.joinToString()}) + $seasonTeamCount ${zord.season.badgeCode} Rangers: +${((pilotAtk + teamAtk) * 100).roundToInt()}% ATK, +${(pilotHp * 100).roundToInt()}% HP, +${((pilotDef + teamDef) * 100).roundToInt()}% DEF, +${pilotCharge + teamCharge} CHG/turn"
            isPilotActive ->
                "Pilot ${pilotNames.joinToString()} linked: +${(pilotAtk * 100).roundToInt()}% ATK, +${(pilotHp * 100).roundToInt()}% HP, +$pilotCharge CHG/turn"
            isTeamActive ->
                "$seasonTeamCount ${zord.season.badgeCode} Rangers linked: +10% ATK, +10% DEF, +8 SPD, +4 CHG/turn"
            else ->
                "Deploy ${requiredPilotNames.joinToString(" / ")} or 2+ ${zord.season.label} Rangers to activate Zord Cockpit Passives."
        }

        return ZordPassiveBonus(
            zordId = zord.id,
            title = title,
            summary = summary,
            assignedPilotsActive = matchedPilots,
            seasonTeamCount = seasonTeamCount,
            isPilotBonusActive = isPilotActive,
            isTeamBonusActive = isTeamActive,
            hpBonusPct = pilotHp,
            atkBonusPct = pilotAtk + teamAtk,
            defBonusPct = pilotDef + teamDef,
            spdBonus = teamSpd,
            bonusChargePerTurn = pilotCharge + teamCharge,
        )
    }

    fun computeStats(
        def: ZordDef,
        owned: OwnedZord?,
        passive: ZordPassiveBonus? = null,
    ): ZordComputedStats {
        val nine = AdditiveStatPipeline.computeZordStats(
            zordId = def.id,
            owned = owned,
            passiveBonus = passive,
        )
        return ZordComputedStats(
            hp = nine.hp,
            atk = nine.attack,
            def = nine.defense,
            spd = nine.speed,
            power = nine.combatPower,
            accuracy = nine.accuracy,
            rangedAtk = nine.rangedAttack,
            rangedDef = nine.rangedDefense,
            specialAtk = nine.specialAttack,
            specialDef = nine.specialDefense,
        )
    }
}
