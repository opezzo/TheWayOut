package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import java.time.LocalDate
import java.time.temporal.IsoFields
import kotlin.math.abs
import kotlin.random.Random

/**
 * Selectable passive option on a Machine Empire Alternate Weapon.
 * Every Machine weapon offers 2 thematic Machine Empire passives, each granting
 * an extra bonus effect when deployed inside the Machine Moon Base Grid Dungeon.
 */
data class MachineWeaponPassiveOptionDef(
    val id: String,
    val weaponId: String,
    val optionSlot: Int, // 1 or 2
    val name: String,
    val themeTag: String,
    val baseDescription: String,
    val moonBaseBonusDescription: String,
    val baseAtkBonusPct: Float = 0f,
    val baseDefBonusPct: Float = 0f,
    val baseSpdBonus: Int = 0,
    val baseEpBonusOnHit: Int = 0,
    val baseArmorPiercePct: Float = 0f,
    val moonBaseExtraDamagePct: Float = 0.18f,
    val moonBaseDamageReductionPct: Float = 0.12f,
    val moonBaseExtraEpGain: Int = 8,
    val moonBaseBossShieldShredPct: Float = 0.20f,
)

/**
 * Machine Empire Alternate Weapon definition.
 * Created from 6 existing signature weapons by adding the "Machine " prefix title,
 * Machine Empire visual attachments (brass cog-wheels, riveted gunmetal clamp, crimson Mondo core),
 * 2 selectable Machine Empire passive options (with Machine Moon Base dungeon bonuses),
 * and a unique Weapon Attack + Ultimate Attack that replace the original weapon's attacks when equipped.
 */
data class MachineAlternateWeaponDef(
    val id: String,
    val baseWeaponId: String,
    val rangerId: String,
    val name: String, // Always starts with "Machine "
    val baseWeaponName: String,
    val subtitle: String,
    val attachmentSummary: String,
    @DrawableRes val spriteResId: Int,
    val primaryColor: Color,
    val accentColor: Color,
    val baseAtkBonus: Int,
    val baseHpBonus: Int,
    val baseDefBonus: Int,
    val baseSpdBonus: Int,
    val critRateBonusPercent: Int,
    val startEpBonus: Int,
    val passiveOption1: MachineWeaponPassiveOptionDef,
    val passiveOption2: MachineWeaponPassiveOptionDef,
    val replacementWeaponAbility: WeaponActiveAbilityDef,
    val replacementUltimate: RangerUltimateDef,
    val shopCreditCost: Long = 450L,
) {
    val passiveOptions: List<MachineWeaponPassiveOptionDef>
        get() = listOf(passiveOption1, passiveOption2)

    fun passiveForId(passiveId: String?): MachineWeaponPassiveOptionDef =
        passiveOptions.find { it.id == passiveId } ?: passiveOption1

    fun toSignatureWeaponDef(selectedPassiveId: String? = null): SignatureWeaponDef {
        val activePassive = passiveForId(selectedPassiveId)
        return SignatureWeaponDef(
            id = id,
            rangerId = rangerId,
            name = name,
            archetype = subtitle,
            passiveTitle = "${activePassive.name} (${activePassive.themeTag})",
            passiveDescription = "${activePassive.baseDescription} • Moon Base Bonus: ${activePassive.moonBaseBonusDescription}",
            baseAtkBonus = baseAtkBonus,
            baseHpBonus = baseHpBonus,
            baseDefBonus = baseDefBonus,
            baseSpdBonus = baseSpdBonus + activePassive.baseSpdBonus,
            critRateBonusPercent = critRateBonusPercent,
            startEpBonus = startEpBonus + activePassive.baseEpBonusOnHit,
            accentColor = primaryColor,
        )
    }
}

object MachineWeaponCatalog {
    const val MACHINE_MOON_BASE_DUNGEON_ID = "grid_dungeon_machine_moon_base"
    const val MACHINE_MOON_BASE_MISSION_PREFIX = "grid_dungeon_moon_base_"

    fun isMachineMoonBaseMission(missionId: String?): Boolean {
        if (missionId.isNullOrBlank()) return false
        return missionId.startsWith(MACHINE_MOON_BASE_MISSION_PREFIX) ||
            missionId.contains("machine_moon_base", ignoreCase = true) ||
            missionId.contains("grid_dungeon", ignoreCase = true)
    }

    val allWeapons: List<MachineAlternateWeaponDef> = listOf(
        // 1. Machine Power Sword (MMPR Red)
        MachineAlternateWeaponDef(
            id = "weapon_machine_mmpr_red",
            baseWeaponId = "wpn_mmpr_red",
            rangerId = "mmpr_red",
            name = "Machine Power Sword",
            baseWeaponName = "Power Sword",
            subtitle = "Cogs of Mondo • Cyber-Tyranno Greatsword",
            attachmentSummary = "Retrofitted with twin antique-brass Machine Empire cog-wheels, a riveted gunmetal crossguard housing, exhaust vents, and a glowing crimson Mondo optical core.",
            spriteResId = R.drawable.img_weapon_machine_mmpr_red_option_b,
            primaryColor = Color(0xFFD8A63A),
            accentColor = RangerCrimson,
            baseAtkBonus = 34,
            baseHpBonus = 115,
            baseDefBonus = 18,
            baseSpdBonus = 5,
            critRateBonusPercent = 10,
            startEpBonus = 12,
            passiveOption1 = MachineWeaponPassiveOptionDef(
                id = "mpassive_mmpr_red_1",
                weaponId = "weapon_machine_mmpr_red",
                optionSlot = 1,
                name = "Cog-Drive Torque Overclock",
                themeTag = "Machine Gear Drive",
                baseDescription = "Motorized crossguard gears increase Melee ATK by +14% and grant +8 EP on critical slashes.",
                moonBaseBonusDescription = "In Machine Moon Base: +22% bonus damage to Machine Empire bosses & ignores 25% of Cogs/Royal Armor.",
                baseAtkBonusPct = 0.14f,
                baseEpBonusOnHit = 8,
                baseArmorPiercePct = 0.12f,
                moonBaseExtraDamagePct = 0.22f,
                moonBaseBossShieldShredPct = 0.25f,
            ),
            passiveOption2 = MachineWeaponPassiveOptionDef(
                id = "mpassive_mmpr_red_2",
                weaponId = "weapon_machine_mmpr_red",
                optionSlot = 2,
                name = "Mondo Furnace Exhaust Barrier",
                themeTag = "Imperial Steam Plating",
                baseDescription = "Vents superheated steam on attack, raising DEF by +15% and scorching adjacent foes.",
                moonBaseBonusDescription = "In Machine Moon Base: Reduces incoming Machine Empire boss damage by 18% and grants +12 opening EP.",
                baseDefBonusPct = 0.15f,
                baseAtkBonusPct = 0.08f,
                moonBaseExtraDamagePct = 0.15f,
                moonBaseDamageReductionPct = 0.18f,
                moonBaseExtraEpGain = 12,
            ),
            replacementWeaponAbility = WeaponActiveAbilityDef(
                id = "wa_machine_mmpr_red",
                rangerId = "mmpr_red",
                name = "Machine Cog-Blade Guillotine",
                unlockWeaponLevel = 5,
                cooldownTurns = 3,
                epCost = 15,
                style = MoveStyle.MELEE,
                range = MoveRange.MELEE_FRONT,
                multiplier = 1.88f,
                hitCount = 3,
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                teamBuffStatus = StatusEffectType.ATK_UP,
                teamBuffDuration = 2,
                armorIgnorePct = 0.24f,
                bonusUltEnergy = 18,
                description = "Spins the twin brass crossguard cogs at maximum RPM and slams a 3-hit crimson-superheated guillotine cleave (Armor Break 2t, 24% DEF ignore, Squad ATK Up).",
            ),
            replacementUltimate = RangerUltimateDef(
                id = "ult_machine_mmpr_red",
                rangerId = "mmpr_red",
                name = "Imperial Gear-Storm Megacrush!",
                tagline = "MACHINE POWER SWORD — FULL COG OVERDRIVE!",
                role = UltimateRole.FINISHER,
                cinematicStyle = UltimateCinematicStyle.CRIMSON_SLASH_NOVA,
                range = MoveRange.ALL_ENEMIES,
                multiplier = 3.38f,
                hitCount = 5,
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 3,
                teamBarrierPercent = 0.20f,
                teamBuffStatus = StatusEffectType.ATK_UP,
                teamBuffDuration = 3,
                armorIgnorePct = 0.30f,
                critBonusPct = 26,
                primaryColor = Color(0xFFD8A63A),
                secondaryColor = RangerCrimson,
                description = "Unleashes the Mondo Optical Core inside the Machine Power Sword, summoning grinding Machine Empire gears across the enemy grid before detonating a 5-hit crimson-gold plasma fissure!",
            ),
            shopCreditCost = 450L,
        ),

        // 2. Machine Dragon Dagger (MMPR Green)
        MachineAlternateWeaponDef(
            id = "weapon_machine_mmpr_green",
            baseWeaponId = "wpn_mmpr_green",
            rangerId = "mmpr_green",
            name = "Machine Dragon Dagger",
            baseWeaponName = "Dragon Dagger",
            subtitle = "Cyber-Flute Valve • Mechanized Zyusouken",
            attachmentSummary = "Augmented with pressurized brass piston valves, spinning cog resonators along the mouthpiece, gunmetal housing clamps, and a crimson Machine Empire acoustic core.",
            spriteResId = R.drawable.img_weapon_machine_mmpr_green_option_b,
            primaryColor = DragonEmerald,
            accentColor = Color(0xFFD8A63A),
            baseAtkBonus = 33,
            baseHpBonus = 112,
            baseDefBonus = 18,
            baseSpdBonus = 6,
            critRateBonusPercent = 11,
            startEpBonus = 12,
            passiveOption1 = MachineWeaponPassiveOptionDef(
                id = "mpassive_mmpr_green_1",
                weaponId = "weapon_machine_mmpr_green",
                optionSlot = 1,
                name = "Klank Acoustic Gear-Resonator",
                themeTag = "Sonic Piston Valve",
                baseDescription = "Mechanized flute valves amplify Special & Melee ATK by +14% and disrupt enemy turn tempo.",
                moonBaseBonusDescription = "In Machine Moon Base: +24% bonus damage against Machine Empire bosses and drains 10 boss energy per skill.",
                baseAtkBonusPct = 0.14f,
                baseSpdBonus = 6,
                moonBaseExtraDamagePct = 0.24f,
                moonBaseExtraEpGain = 10,
            ),
            passiveOption2 = MachineWeaponPassiveOptionDef(
                id = "mpassive_mmpr_green_2",
                weaponId = "weapon_machine_mmpr_green",
                optionSlot = 2,
                name = "Orbus Cyber-Shield Oscillator",
                themeTag = "Orbital Servo Aegis",
                baseDescription = "Generates a rotary cog-shield granting +14% DEF and +8 EP whenever Dragon Shield absorbs a hit.",
                moonBaseBonusDescription = "In Machine Moon Base: Grants +20% damage reduction against Machine Moon Base AoE barrages & +18% counter damage.",
                baseDefBonusPct = 0.14f,
                baseEpBonusOnHit = 8,
                moonBaseExtraDamagePct = 0.18f,
                moonBaseDamageReductionPct = 0.20f,
            ),
            replacementWeaponAbility = WeaponActiveAbilityDef(
                id = "wa_machine_mmpr_green",
                rangerId = "mmpr_green",
                name = "Mechanized Flute Sonic Saw",
                unlockWeaponLevel = 5,
                cooldownTurns = 3,
                epCost = 15,
                style = MoveStyle.RANGED,
                range = MoveRange.RANGED_ROW,
                multiplier = 1.82f,
                hitCount = 3,
                statusEffect = StatusEffectType.ENERGY_DISRUPTION,
                statusDuration = 2,
                teamBarrierPercent = 0.18f,
                armorIgnorePct = 0.22f,
                enemyEpDrain = 15,
                bonusUltEnergy = 18,
                description = "Plays a metallic Machine Empire chord through the pressurized brass valves, launching spinning emerald-gold cog waves down the lane (drains 15 EP, 18% Dragon-Cog Barrier).",
            ),
            replacementUltimate = RangerUltimateDef(
                id = "ult_machine_mmpr_green",
                rangerId = "mmpr_green",
                name = "Mecha-Dragon Orbital Bombardment!",
                tagline = "CYBER-DRAGON RESONANCE — LUNAR SALVO FIRE!",
                role = UltimateRole.TACTICAL_SURGE,
                cinematicStyle = UltimateCinematicStyle.EMERALD_DRAGON_STORM,
                range = MoveRange.ALL_ENEMIES,
                multiplier = 3.32f,
                hitCount = 5,
                statusEffect = StatusEffectType.ENERGY_DISRUPTION,
                statusDuration = 3,
                teamBarrierPercent = 0.26f,
                teamBuffStatus = StatusEffectType.SHIELD,
                teamBuffDuration = 3,
                enemyEpDrain = 25,
                armorIgnorePct = 0.28f,
                critBonusPct = 24,
                primaryColor = DragonEmerald,
                secondaryColor = Color(0xFFD8A63A),
                description = "Sounds the Machine Dragon Dagger's crimson resonator to hijack lunar orbital satellites and unleash a 5-hit cyber-emerald Dragonzord missile storm across all enemies!",
            ),
            shopCreditCost = 450L,
        ),

        // 3. Machine Golden Power Staff (Zeo Gold)
        MachineAlternateWeaponDef(
            id = "weapon_machine_zeo_gold",
            baseWeaponId = "wpn_zeo_gold",
            rangerId = "zeo_gold",
            name = "Machine Golden Power Staff",
            baseWeaponName = "Golden Power Staff",
            subtitle = "Triforian-Machine Hybrid • Turbine Scepter",
            attachmentSummary = "Fuses Trey's Golden Power Staff with interlocking Machine Empire brass turbine cogs, riveted gunmetal barrel stabilizers, and a crimson-gold Mondo reactor lens.",
            spriteResId = R.drawable.img_weapon_machine_zeo_gold_option_b,
            primaryColor = MorphinGold,
            accentColor = RangerCrimson,
            baseAtkBonus = 36,
            baseHpBonus = 118,
            baseDefBonus = 20,
            baseSpdBonus = 7,
            critRateBonusPercent = 12,
            startEpBonus = 14,
            passiveOption1 = MachineWeaponPassiveOptionDef(
                id = "mpassive_zeo_gold_1",
                weaponId = "weapon_machine_zeo_gold",
                optionSlot = 1,
                name = "Royal Moon-Turbine Dynamo",
                themeTag = "Golden Cog Dynamo",
                baseDescription = "Spinning golden turbine cogs boost Special & Melee ATK by +15% and speed by +7.",
                moonBaseBonusDescription = "In Machine Moon Base: +25% bonus damage to Royal House of Gadgetry bosses and +10 EP per turn.",
                baseAtkBonusPct = 0.15f,
                baseSpdBonus = 7,
                moonBaseExtraDamagePct = 0.25f,
                moonBaseExtraEpGain = 10,
            ),
            passiveOption2 = MachineWeaponPassiveOptionDef(
                id = "mpassive_zeo_gold_2",
                weaponId = "weapon_machine_zeo_gold",
                optionSlot = 2,
                name = "Pyramidas Gear-Lock Aegis",
                themeTag = "Triforian Alloy Shield",
                baseDescription = "Reinforces the squad with gunmetal-gold shielding (+14% DEF) and 15% Armor Pierce.",
                moonBaseBonusDescription = "In Machine Moon Base: Shreds 25% of King Mondo & Queen Machina armor and cuts team damage taken by 16%.",
                baseDefBonusPct = 0.14f,
                baseArmorPiercePct = 0.15f,
                moonBaseExtraDamagePct = 0.18f,
                moonBaseDamageReductionPct = 0.16f,
                moonBaseBossShieldShredPct = 0.25f,
            ),
            replacementWeaponAbility = WeaponActiveAbilityDef(
                id = "wa_machine_zeo_gold",
                rangerId = "zeo_gold",
                name = "Machine Golden Turbine Rush",
                unlockWeaponLevel = 5,
                cooldownTurns = 3,
                epCost = 15,
                style = MoveStyle.RANGED,
                range = MoveRange.ALL_ENEMIES,
                multiplier = 1.86f,
                hitCount = 4,
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                teamEpBonus = 16,
                armorIgnorePct = 0.24f,
                bonusUltEnergy = 18,
                description = "Locks the staff's brass turbine gears into overdrive, sweeping all enemies with 4 rapid golden-crimson cog lightning bolts (+16 Team EP, Armor Break 2t).",
            ),
            replacementUltimate = RangerUltimateDef(
                id = "ult_machine_zeo_gold",
                rangerId = "zeo_gold",
                name = "Moon Base Pyramid Gear-Cataclysm!",
                tagline = "MACHINE GOLDEN STAFF — PYRAMID GEAR VERDICT!",
                role = UltimateRole.TACTICAL_SURGE,
                cinematicStyle = UltimateCinematicStyle.SOLAR_BEAM_ASCENSION,
                range = MoveRange.ALL_ENEMIES,
                multiplier = 3.42f,
                hitCount = 5,
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                teamHealPercent = 0.18f,
                teamBarrierPercent = 0.26f,
                teamBuffStatus = StatusEffectType.ATK_UP,
                teamBuffDuration = 3,
                teamEpRestore = 30,
                enemyEpDrain = 30,
                armorIgnorePct = 0.30f,
                critBonusPct = 26,
                primaryColor = MorphinGold,
                secondaryColor = RangerCrimson,
                description = "Channels Triforian gold lightning through captured Machine Empire reactor cogs, crashing a mechanized golden pyramid matrix onto all foes while shielding and energizing the squad!",
            ),
            shopCreditCost = 475L,
        ),

        // 4. Machine Sword of Auric (Auric the Conqueror)
        MachineAlternateWeaponDef(
            id = "weapon_machine_zeo_auric",
            baseWeaponId = "wpn_zeo_auric",
            rangerId = "zeo_auric",
            name = "Machine Sword of Auric",
            baseWeaponName = "Sword of Auric",
            subtitle = "Clockwork Conqueror • Gear-Key Majin Saber",
            attachmentSummary = "Outfits the Sword of Auric with a clockwork brass key-cog mechanism, heavy gunmetal guard clamps, twin steam exhaust ports, and a glowing crimson Mondo core jewel.",
            spriteResId = R.drawable.img_weapon_machine_zeo_auric_option_b,
            primaryColor = MorphinGold,
            accentColor = RangerBlue,
            baseAtkBonus = 35,
            baseHpBonus = 135,
            baseDefBonus = 24,
            baseSpdBonus = 5,
            critRateBonusPercent = 10,
            startEpBonus = 13,
            passiveOption1 = MachineWeaponPassiveOptionDef(
                id = "mpassive_zeo_auric_1",
                weaponId = "weapon_machine_zeo_auric",
                optionSlot = 1,
                name = "Clockwork Key of Auric",
                themeTag = "Conqueror Gear-Lock",
                baseDescription = "Winds the golden clockwork key each turn for +14% ATK, +12% DEF, and +15% Armor Pierce.",
                moonBaseBonusDescription = "In Machine Moon Base: +24% bonus damage against Machine Empire bosses and ignores 25% boss defense.",
                baseAtkBonusPct = 0.14f,
                baseDefBonusPct = 0.12f,
                baseArmorPiercePct = 0.15f,
                moonBaseExtraDamagePct = 0.24f,
                moonBaseBossShieldShredPct = 0.25f,
            ),
            passiveOption2 = MachineWeaponPassiveOptionDef(
                id = "mpassive_zeo_auric_2",
                weaponId = "weapon_machine_zeo_auric",
                optionSlot = 2,
                name = "Gasket Arena Bulwark Engine",
                themeTag = "Gladiator Cog Bastion",
                baseDescription = "Hardens Tiki-Machine armor plating (+18% DEF) and restores +8 EP when guarding allies.",
                moonBaseBonusDescription = "In Machine Moon Base: Reduces all incoming boss damage by 20% and reflects gear shrapnel.",
                baseDefBonusPct = 0.18f,
                baseEpBonusOnHit = 8,
                moonBaseExtraDamagePct = 0.16f,
                moonBaseDamageReductionPct = 0.20f,
                moonBaseExtraEpGain = 10,
            ),
            replacementWeaponAbility = WeaponActiveAbilityDef(
                id = "wa_machine_zeo_auric",
                rangerId = "zeo_auric",
                name = "Clockwork Conqueror Cleave",
                unlockWeaponLevel = 5,
                cooldownTurns = 3,
                epCost = 15,
                style = MoveStyle.MELEE,
                range = MoveRange.MELEE_FRONT,
                multiplier = 1.88f,
                hitCount = 3,
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                teamBarrierPercent = 0.20f,
                teamBuffStatus = StatusEffectType.DEF_UP,
                teamBuffDuration = 2,
                armorIgnorePct = 0.26f,
                bonusUltEnergy = 18,
                description = "Engages the clockwork brass cog-guard on the Machine Sword of Auric for a thunderous 3-hit mechanical conqueror slash (Armor Break 2t, 20% Squad Barrier, DEF Up).",
            ),
            replacementUltimate = RangerUltimateDef(
                id = "ult_machine_zeo_auric",
                rangerId = "zeo_auric",
                name = "Colossal Clockwork Tiki Judgment!",
                tagline = "I AM AURIC — CLOCKWORK CONQUEROR UNSEALED!",
                role = UltimateRole.FINISHER,
                cinematicStyle = UltimateCinematicStyle.SOLAR_BEAM_ASCENSION,
                range = MoveRange.ALL_ENEMIES,
                multiplier = 3.40f,
                hitCount = 5,
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 3,
                teamHealPercent = 0.16f,
                teamBarrierPercent = 0.28f,
                teamBuffStatus = StatusEffectType.DEF_UP,
                teamBuffDuration = 3,
                cleanseTeamDebuffs = true,
                armorIgnorePct = 0.30f,
                critBonusPct = 24,
                primaryColor = MorphinGold,
                secondaryColor = RangerBlue,
                description = "Turns the giant Clockwork Key of Auric to expand into colossal gear-armored stature, cleaving all enemies with a 5-hit crimson-gold saber wave while fortifying the entire squad!",
            ),
            shopCreditCost = 475L,
        ),

        // 5. Machine Spiral Saber (In Space Red)
        MachineAlternateWeaponDef(
            id = "weapon_machine_in_space_red",
            baseWeaponId = "wpn_in_space_red",
            rangerId = "in_space_red",
            name = "Machine Spiral Saber",
            baseWeaponName = "Spiral Saber",
            subtitle = "Lunar Drill-Turbine • Cyber-Astro Lance",
            attachmentSummary = "Equips the Spiral Saber drill cone with counter-rotating brass Machine Empire cog-rings, a riveted gunmetal booster collar, exhaust thrusters, and a crimson Mondo laser core.",
            spriteResId = R.drawable.img_weapon_machine_in_space_red_option_b,
            primaryColor = RangerCrimson,
            accentColor = CyberCyan,
            baseAtkBonus = 36,
            baseHpBonus = 108,
            baseDefBonus = 16,
            baseSpdBonus = 8,
            critRateBonusPercent = 13,
            startEpBonus = 12,
            passiveOption1 = MachineWeaponPassiveOptionDef(
                id = "mpassive_in_space_red_1",
                weaponId = "weapon_machine_in_space_red",
                optionSlot = 1,
                name = "Lunar Drill-Cog Accelerator",
                themeTag = "Counter-Rotary Drill",
                baseDescription = "Counter-rotating brass cogs increase Armor Pierce by +20% and ATK by +14%.",
                moonBaseBonusDescription = "In Machine Moon Base: +25% bonus damage to Machine Empire bosses and pierces 30% of lunar fortress plating.",
                baseAtkBonusPct = 0.14f,
                baseArmorPiercePct = 0.20f,
                moonBaseExtraDamagePct = 0.25f,
                moonBaseBossShieldShredPct = 0.30f,
            ),
            passiveOption2 = MachineWeaponPassiveOptionDef(
                id = "mpassive_in_space_red_2",
                weaponId = "weapon_machine_in_space_red",
                optionSlot = 2,
                name = "Astro-Machine Booster Thrusters",
                themeTag = "Orbital Exhaust Drive",
                baseDescription = "Twin gunmetal exhaust ports grant +9 SPD, +8 EP on attack, and +10% DEF.",
                moonBaseBonusDescription = "In Machine Moon Base: Grants +12 opening EP and reduces incoming Machine Empire ranged damage by 18%.",
                baseDefBonusPct = 0.10f,
                baseSpdBonus = 9,
                baseEpBonusOnHit = 8,
                moonBaseExtraDamagePct = 0.18f,
                moonBaseDamageReductionPct = 0.18f,
                moonBaseExtraEpGain = 12,
            ),
            replacementWeaponAbility = WeaponActiveAbilityDef(
                id = "wa_machine_in_space_red",
                rangerId = "in_space_red",
                name = "Machine Cog-Drill Impale",
                unlockWeaponLevel = 5,
                cooldownTurns = 3,
                epCost = 15,
                style = MoveStyle.MELEE,
                range = MoveRange.MELEE_PIERCE,
                multiplier = 1.92f,
                hitCount = 4,
                statusEffect = StatusEffectType.BURN,
                statusDuration = 2,
                armorIgnorePct = 0.30f,
                bonusUltEnergy = 18,
                description = "Ignites the gunmetal exhaust thrusters and counter-rotating brass cog-rings on the Machine Spiral Saber, boring straight through an entire enemy lane (30% DEF ignore, Burn 2t).",
            ),
            replacementUltimate = RangerUltimateDef(
                id = "ult_machine_in_space_red",
                rangerId = "in_space_red",
                name = "Lunar Fortress Drill Cataclysm!",
                tagline = "MACHINE SPIRAL SABER — LUNAR DRILL BREAKTHROUGH!",
                role = UltimateRole.FINISHER,
                cinematicStyle = UltimateCinematicStyle.ORBITAL_STARLIGHT_STRIKE,
                range = MoveRange.ALL_ENEMIES,
                multiplier = 3.45f,
                hitCount = 5,
                statusEffect = StatusEffectType.BURN,
                statusDuration = 3,
                teamBuffStatus = StatusEffectType.ATK_UP,
                teamBuffDuration = 3,
                armorIgnorePct = 0.35f,
                critBonusPct = 30,
                primaryColor = RangerCrimson,
                secondaryColor = Color(0xFFD8A63A),
                description = "Combines the Machine Spiral Saber with the Astro Blaster in Booster Mode, launching a colossal 5-hit crimson-gold mechanized drill vortex across all enemies!",
            ),
            shopCreditCost = 450L,
        ),

        // 6. Machine Shadow Saber (S.P.D. Shadow Ranger)
        MachineAlternateWeaponDef(
            id = "weapon_machine_spd_shadow",
            baseWeaponId = "wpn_spd_shadow",
            rangerId = "spd_shadow",
            name = "Machine Shadow Saber",
            baseWeaponName = "Shadow Saber",
            subtitle = "Chrono-Cog Executioner • Cyber-Sirius Katana",
            attachmentSummary = "Enhances Doggie Cruger's Shadow Saber with precision brass bevel gears on the tsuba, a riveted gunmetal scabbard lock, exhaust vents, and a crimson Mondo tactical optic core.",
            spriteResId = R.drawable.img_weapon_machine_spd_shadow_option_b,
            primaryColor = CyberCyan,
            accentColor = Color(0xFFD8A63A),
            baseAtkBonus = 37,
            baseHpBonus = 110,
            baseDefBonus = 18,
            baseSpdBonus = 10,
            critRateBonusPercent = 14,
            startEpBonus = 13,
            passiveOption1 = MachineWeaponPassiveOptionDef(
                id = "mpassive_spd_shadow_1",
                weaponId = "weapon_machine_spd_shadow",
                optionSlot = 1,
                name = "Chrono-Cog Iaido Calibrator",
                themeTag = "Precision Gear-Draw",
                baseDescription = "Motorized tsuba bevel gears grant +16% ATK, +8 SPD, and +18% Armor Pierce on single-target strikes.",
                moonBaseBonusDescription = "In Machine Moon Base: +26% bonus execution damage against Machine Empire bosses & ignores 30% boss armor.",
                baseAtkBonusPct = 0.16f,
                baseSpdBonus = 8,
                baseArmorPiercePct = 0.18f,
                moonBaseExtraDamagePct = 0.26f,
                moonBaseBossShieldShredPct = 0.30f,
            ),
            passiveOption2 = MachineWeaponPassiveOptionDef(
                id = "mpassive_spd_shadow_2",
                weaponId = "weapon_machine_spd_shadow",
                optionSlot = 2,
                name = "Sirius Cyber-Containment Matrix",
                themeTag = "Gunmetal Guard Lock",
                baseDescription = "Redirects kinetic recoil into +14% DEF and +10 EP restored on every critical or lethal slash.",
                moonBaseBonusDescription = "In Machine Moon Base: Reduces incoming Machine Empire boss damage by 18% and grants +12 opening EP.",
                baseDefBonusPct = 0.14f,
                baseEpBonusOnHit = 10,
                moonBaseExtraDamagePct = 0.18f,
                moonBaseDamageReductionPct = 0.18f,
                moonBaseExtraEpGain = 12,
            ),
            replacementWeaponAbility = WeaponActiveAbilityDef(
                id = "wa_machine_spd_shadow",
                rangerId = "spd_shadow",
                name = "Machine Cog-Flash Execution",
                unlockWeaponLevel = 5,
                cooldownTurns = 3,
                epCost = 15,
                style = MoveStyle.MELEE,
                range = MoveRange.MELEE_PIERCE,
                multiplier = 1.96f,
                hitCount = 4,
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusDuration = 2,
                armorIgnorePct = 0.32f,
                bonusUltEnergy = 18,
                description = "Triggers the motorized tsuba cogs for a supersonic 4-slash cyber-iaido draw that bypasses 32% armor and inflicts Armor Break (2t).",
            ),
            replacementUltimate = RangerUltimateDef(
                id = "ult_machine_spd_shadow",
                rangerId = "spd_shadow",
                name = "100-Cog Containment Verdict!",
                tagline = "MACHINE SHADOW SABER — GEAR CONTAINMENT: GUILTY!",
                role = UltimateRole.FINISHER,
                cinematicStyle = UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION,
                range = MoveRange.ALL_ENEMIES,
                multiplier = 3.48f,
                hitCount = 6,
                statusEffect = StatusEffectType.STUN,
                statusDuration = 1,
                teamBuffStatus = StatusEffectType.EVASION_UP,
                teamBuffDuration = 3,
                armorIgnorePct = 0.36f,
                critBonusPct = 34,
                primaryColor = CyberCyan,
                secondaryColor = Color(0xFFD8A63A),
                description = "Locks the battlefield inside a holographic Machine-S.P.D. gear cage and executes a 6-hit crimson-cyan Iaido countdown ignoring 36% DEF and stunning enemies!",
            ),
            shopCreditCost = 475L,
        ),
    )

    private val byWeaponId: Map<String, MachineAlternateWeaponDef> = allWeapons.associateBy { it.id }
    private val byRangerId: Map<String, MachineAlternateWeaponDef> = allWeapons.associateBy { it.rangerId }

    /**
     * Strictly Grid Dungeon obtainable prefix weapons ONLY:
     * - 10 Machine Moon Base Modified Weapons ([allWeapons])
     * - 3 Machine Moon Base Challenge Mode Weapons ([GridDungeonChallengeCatalog.allChallengeWeaponsAsAlternates])
     * Excludes all Special Ops Black-Ops weapons and Terra Venture Morphin Master Mastered weapons.
     */
    val gridDungeonWeapons: List<MachineAlternateWeaponDef>
        get() = allWeapons + GridDungeonChallengeCatalog.allChallengeWeaponsAsAlternates

    val allModifiedWeapons: List<MachineAlternateWeaponDef>
        get() = allWeapons +
            MasteredWeaponCatalog.allWeapons +
            GridDungeonChallengeCatalog.allChallengeWeaponsAsAlternates +
            SpecialOpsWeaponCatalog.allSpecOpsWeaponsAsAlternates

    fun weaponById(weaponId: String?): MachineAlternateWeaponDef? {
        if (weaponId.isNullOrBlank()) return null
        return byWeaponId[weaponId]
            ?: MasteredWeaponCatalog.weaponById(weaponId)
            ?: GridDungeonChallengeCatalog.challengeWeaponById(weaponId)?.toMachineAlternateWeaponDef()
            ?: SpecialOpsWeaponCatalog.weaponById(weaponId)?.toMachineAlternateWeaponDef()
    }

    fun weaponForRanger(rangerId: String): MachineAlternateWeaponDef? =
        byRangerId[rangerId]
            ?: GridDungeonChallengeCatalog.challengeWeaponForRanger(rangerId)?.toMachineAlternateWeaponDef()
            ?: SpecialOpsWeaponCatalog.allExclusiveWeapons.firstOrNull { it.rangerId == rangerId }?.toMachineAlternateWeaponDef()
            ?: MasteredWeaponCatalog.masteredWeaponsForRanger(rangerId).firstOrNull()

    fun allModifiedWeaponsForRanger(rangerId: String): List<MachineAlternateWeaponDef> =
        listOfNotNull(byRangerId[rangerId]) +
            GridDungeonChallengeCatalog.allChallengeWeapons
                .filter { it.rangerId == rangerId }
                .map { it.toMachineAlternateWeaponDef() } +
            SpecialOpsWeaponCatalog.allExclusiveWeapons
                .filter { it.rangerId == rangerId }
                .map { it.toMachineAlternateWeaponDef() } +
            MasteredWeaponCatalog.masteredWeaponsForRanger(rangerId)

    fun isMachineWeaponEquipped(rangerId: String, equippedWeaponId: String?): Boolean {
        val def = weaponById(equippedWeaponId) ?: return false
        return def.rangerId == rangerId
    }
}

/**
 * Authoritative acquisition system classification for all prefix/alternate weapons.
 *
 * Permanent Policy:
 * Every existing and future prefix weapon must be bound to its primary acquisition system
 * ([GRID_DUNGEON], [SPECIAL_OPS], or [TERRA_VENTURE_MASTERED]) and displayed ONLY inside
 * that system's dedicated weapon-viewing interface. Prefix weapon viewing interfaces are
 * strictly inspection/loadout surfaces and never introduce purchasing functionality.
 */
enum class PrefixWeaponSource(
    val id: String,
    val displayTitle: String,
    val systemLocationName: String,
) {
    GRID_DUNGEON(
        id = "grid_dungeon",
        displayTitle = "Grid Dungeons • Machine Moon Base",
        systemLocationName = "Grid Dungeons Weapon Armory",
    ),
    SPECIAL_OPS(
        id = "special_ops",
        displayTitle = "Special Ops • Black-Ops & Endless Arena",
        systemLocationName = "Special Ops Black-Ops Weapon Collection",
    ),
    TERRA_VENTURE_MASTERED(
        id = "terra_venture_mastered",
        displayTitle = "Terra Venture • Morphin Master Sanctuary",
        systemLocationName = "Terra Venture Mastered Weapons Armory",
    ),
}

data class PrefixWeaponSourceRegistration(
    val weaponId: String,
    val rangerId: String,
    val displayName: String,
    val prefixLabel: String,
    val source: PrefixWeaponSource,
    val acquisitionSummary: String,
    val allowsPurchaseInSourceView: Boolean = false,
)

object PrefixWeaponPolicyRegistry {

    /**
     * Prefix weapons obtainable exclusively through Grid Dungeon encounters, crates,
     * and Grid Dungeon Challenge Mode rewards. Never contains Special Ops or Mastered weapons.
     */
    fun gridDungeonWeapons(): List<MachineAlternateWeaponDef> =
        MachineWeaponCatalog.gridDungeonWeapons

    /**
     * Prefix weapons obtainable exclusively through Special Ops Master Difficulty operations
     * and Endless Arena milestones (including Solo Arena exclusive Black Saba).
     */
    fun specialOpsWeapons(): List<SpecOpsExclusiveWeaponDef> =
        SpecialOpsWeaponCatalog.allExclusiveWeapons

    /**
     * Prefix weapons obtainable exclusively through Terra Venture Morphin Master Sanctuary
     * milestone progression (Lv.25, Lv.55, Lv.85 across all 6 Morphin Masters).
     */
    fun terraVentureMasteredWeapons(): List<MachineAlternateWeaponDef> =
        MasteredWeaponCatalog.allWeapons

    fun terraVentureMasteredMetas(): List<MasteredWeaponMeta> =
        MasteredWeaponCatalog.allMasteredWeaponMetas

    fun sourceForWeaponId(weaponId: String?): PrefixWeaponSource? {
        if (weaponId.isNullOrBlank()) return null
        return when {
            MachineWeaponCatalog.allWeapons.any { it.id == weaponId } ||
                GridDungeonChallengeCatalog.isChallengeWeapon(weaponId) ->
                PrefixWeaponSource.GRID_DUNGEON
            SpecialOpsWeaponCatalog.isSpecOpsWeapon(weaponId) ->
                PrefixWeaponSource.SPECIAL_OPS
            MasteredWeaponCatalog.isMasteredWeaponId(weaponId) ->
                PrefixWeaponSource.TERRA_VENTURE_MASTERED
            else -> null
        }
    }

    fun isAllowedInSourceView(weaponId: String?, source: PrefixWeaponSource): Boolean =
        sourceForWeaponId(weaponId) == source

    fun registrationForWeaponId(weaponId: String?): PrefixWeaponSourceRegistration? {
        if (weaponId.isNullOrBlank()) return null
        MachineWeaponCatalog.allWeapons.firstOrNull { it.id == weaponId }?.let { w ->
            return PrefixWeaponSourceRegistration(
                weaponId = w.id,
                rangerId = w.rangerId,
                displayName = w.name,
                prefixLabel = "Machine",
                source = PrefixWeaponSource.GRID_DUNGEON,
                acquisitionSummary = "Machine Moon Base Grid Dungeon Boss Drops & Dungeon Supply Crate",
                allowsPurchaseInSourceView = false,
            )
        }
        GridDungeonChallengeCatalog.challengeWeaponById(weaponId)?.let { cw ->
            return PrefixWeaponSourceRegistration(
                weaponId = cw.id,
                rangerId = cw.rangerId,
                displayName = cw.name,
                prefixLabel = "Lunar Forge",
                source = PrefixWeaponSource.GRID_DUNGEON,
                acquisitionSummary = "Machine Moon Base Grid Dungeon Challenge Mode Encounter & Boss Drop",
                allowsPurchaseInSourceView = false,
            )
        }
        SpecialOpsWeaponCatalog.weaponById(weaponId)?.let { sw ->
            val opTitle = sw.assignedOperationId?.let { opId ->
                SpecialOpsCatalog.allRotatingOperations.firstOrNull { it.id == opId }?.title ?: opId
            }
            val acq = if (sw.isSoloArenaExclusive) {
                "Endless Solo Spec Ops Arena Qualifying Milestone Drop Exclusive"
            } else {
                "Assigned Master Mission (${opTitle ?: "Special Ops"}) & Endless Arena Milestone Drop"
            }
            return PrefixWeaponSourceRegistration(
                weaponId = sw.id,
                rangerId = sw.rangerId,
                displayName = sw.name,
                prefixLabel = if (sw.isSoloArenaExclusive) "Black" else "Black-Ops",
                source = PrefixWeaponSource.SPECIAL_OPS,
                acquisitionSummary = acq,
                allowsPurchaseInSourceView = false,
            )
        }
        MasteredWeaponCatalog.metaByWeaponId(weaponId)?.let { meta ->
            return PrefixWeaponSourceRegistration(
                weaponId = meta.weapon.id,
                rangerId = meta.weapon.rangerId,
                displayName = meta.weapon.name,
                prefixLabel = "Mastered",
                source = PrefixWeaponSource.TERRA_VENTURE_MASTERED,
                acquisitionSummary = "Terra Venture • ${meta.masterId.masterName} Sanctuary Milestone Lv.${meta.requiredMasterLevel}",
                allowsPurchaseInSourceView = false,
            )
        }
        return null
    }

    fun allRegistrations(): List<PrefixWeaponSourceRegistration> =
        MachineWeaponCatalog.allModifiedWeapons.mapNotNull { registrationForWeaponId(it.id) }
}


// ============================================================================================
// MACHINE MOON BASE GRID DUNGEON — BOSSES, SUPER ZEO ZORD DROP RULES & DUNGEON CHEST
// ============================================================================================

data class GridDungeonBossDef(
    val id: String,
    val missionId: String,
    val orderIndex: Int,
    val name: String,
    val title: String,
    val loreSummary: String,
    val recommendedPower: Int,
    val isFinalBoss: Boolean,
    val primarySuperZeoZordId: String,
    val primaryZordDropChancePct: Int,
    val primaryZordShardRange: IntRange,
    val canDropSuperZeoMegazord: Boolean = false,
    val secondarySuperZeoZordPool: List<String> = emptyList(),
    val firstWeeklyClearMegazordDropChancePct: Int = 0,
    val firstWeeklyClearBonusIndividualZordCount: Int = 0,
    val machineWeaponDropChancePct: Int = 25,
    val rewardGridDungeonCredits: Long,
    val rewardCoins: Long,
    val accentColor: Color,
)

data class GridDungeonRewardBundle(
    val sourceTitle: String,
    val isWeeklyFirstMondoClear: Boolean = false,
    val gridDungeonCreditsEarned: Long,
    val powerCoinsEarned: Long,
    val zordCrystalsEarned: Map<String, Int>,
    val droppedMachineWeaponId: String? = null,
    val duplicateWeaponConvertedCredits: Long = 0L,
    val bonusMaterialsEarned: Map<ZordMaterialId, Int> = emptyMap(),
    val bonusSuperChargedCrystals: Int = 0,
)

object GridDungeonCatalog {
    const val SUPER_ZEO_MEGAZORD_ID = "zord_super_zeo_megazord"
    val INDIVIDUAL_SUPER_ZEO_ZORD_IDS: List<String> = listOf(
        "zord_super_zeo_1",
        "zord_super_zeo_2",
        "zord_super_zeo_3",
        "zord_super_zeo_4",
        "zord_super_zeo_5",
    )

    const val DUNGEON_CHEST_CREDIT_COST: Long = 120L

    fun getDungeon(id: GridDungeonId = GridDungeonId.MACHINE_MOON_BASE): GridDungeonDef =
        GridDungeonRegistry.dungeonById(id)

    fun getFloor(dungeonId: GridDungeonId = GridDungeonId.MACHINE_MOON_BASE, floorIndex: Int = 1): GridFloorDef =
        when (dungeonId) {
            GridDungeonId.MACHINE_MOON_BASE -> MachineMoonBaseFloorCatalog.getFloor(floorIndex)
            else -> MachineMoonBaseFloorCatalog.getFloor(floorIndex)
        }

    val bosses: List<GridDungeonBossDef> = listOf(
        GridDungeonBossDef(
            id = "boss_machine_klank_orbus",
            missionId = "grid_dungeon_moon_base_klank_orbus",
            orderIndex = 1,
            name = "Klank & Orbus",
            title = "Sector 1 • Lunar Foundry Gatekeepers",
            loreSummary = "Twin-servant vanguard of the Machine Empire. Guard the Moon Base foundry and hold Super Zeo Zord I (Pink Circle) sub-crystal shards.",
            recommendedPower = 1350,
            isFinalBoss = false,
            primarySuperZeoZordId = "zord_super_zeo_1",
            primaryZordDropChancePct = 65,
            primaryZordShardRange = 3..5,
            canDropSuperZeoMegazord = false,
            machineWeaponDropChancePct = 22,
            rewardGridDungeonCredits = 85L,
            rewardCoins = 420L,
            accentColor = Color(0xFFEC4899),
        ),
        GridDungeonBossDef(
            id = "boss_machine_sprocket",
            missionId = "grid_dungeon_moon_base_sprocket",
            orderIndex = 2,
            name = "Prince Sprocket",
            title = "Sector 2 • Royal Gearworks Saboteur",
            loreSummary = "Youngest prince of the Royal House of Gadgetry. Commands explosive cog-traps and guards Super Zeo Zord II (Yellow Double-Bar) crystals.",
            recommendedPower = 1520,
            isFinalBoss = false,
            primarySuperZeoZordId = "zord_super_zeo_2",
            primaryZordDropChancePct = 65,
            primaryZordShardRange = 3..5,
            canDropSuperZeoMegazord = false,
            machineWeaponDropChancePct = 24,
            rewardGridDungeonCredits = 95L,
            rewardCoins = 460L,
            accentColor = Color(0xFFFACC15),
        ),
        GridDungeonBossDef(
            id = "boss_machine_archerina",
            missionId = "grid_dungeon_moon_base_archerina",
            orderIndex = 3,
            name = "Princess Archerina",
            title = "Sector 3 • Cyber-Arrow Courtyard",
            loreSummary = "Lethal robotic markswoman whose chrome bow fires armor-piercing energy arrows. Guards Super Zeo Zord III (Blue Triangle) crystals.",
            recommendedPower = 1680,
            isFinalBoss = false,
            primarySuperZeoZordId = "zord_super_zeo_3",
            primaryZordDropChancePct = 68,
            primaryZordShardRange = 3..6,
            canDropSuperZeoMegazord = false,
            machineWeaponDropChancePct = 26,
            rewardGridDungeonCredits = 105L,
            rewardCoins = 500L,
            accentColor = Color(0xFF2563EB),
        ),
        GridDungeonBossDef(
            id = "boss_machine_gasket",
            missionId = "grid_dungeon_moon_base_gasket",
            orderIndex = 4,
            name = "Prince Gasket",
            title = "Sector 4 • Machine Arena Colossus",
            loreSummary = "Crown prince and commander of the Machine Arena. Wields a high-voltage chrome broadsword and guards Super Zeo Zord IV (Green Rectangle) crystals.",
            recommendedPower = 1840,
            isFinalBoss = false,
            primarySuperZeoZordId = "zord_super_zeo_4",
            primaryZordDropChancePct = 70,
            primaryZordShardRange = 4..6,
            canDropSuperZeoMegazord = false,
            machineWeaponDropChancePct = 28,
            rewardGridDungeonCredits = 115L,
            rewardCoins = 540L,
            accentColor = Color(0xFF16A34A),
        ),
        GridDungeonBossDef(
            id = "boss_machine_machina",
            missionId = "grid_dungeon_moon_base_machina",
            orderIndex = 5,
            name = "Queen Machina",
            title = "Sector 5 • Imperial Throne Antechamber",
            loreSummary = "Matriarch of the Machine Empire. Channels lunar orbital defense batteries and guards Super Zeo Zord V (Red Star) crystals.",
            recommendedPower = 2020,
            isFinalBoss = false,
            primarySuperZeoZordId = "zord_super_zeo_5",
            primaryZordDropChancePct = 72,
            primaryZordShardRange = 4..6,
            canDropSuperZeoMegazord = false,
            machineWeaponDropChancePct = 32,
            rewardGridDungeonCredits = 130L,
            rewardCoins = 600L,
            accentColor = Color(0xFFDC2626),
        ),
        GridDungeonBossDef(
            id = "boss_machine_king_mondo",
            missionId = "grid_dungeon_moon_base_king_mondo",
            orderIndex = 6,
            name = "King Mondo",
            title = "Final Boss • Emperor of the Machine Moon Base",
            loreSummary = "Supreme ruler of the Machine Empire wielding the Sword of Damocles. EXCLUSIVE drop source of Super Zeo Megazord crystals, plus crystals for all 5 Super Zeo Zords (I–V) and Machine Empire Alternate Weapons! First clear each week grants a massive drop boost for BOTH Super Zeo Megazord shards and multiple individual Super Zeo Zord shards!",
            recommendedPower = 2250,
            isFinalBoss = true,
            primarySuperZeoZordId = SUPER_ZEO_MEGAZORD_ID,
            primaryZordDropChancePct = 45,
            primaryZordShardRange = 3..5,
            canDropSuperZeoMegazord = true,
            secondarySuperZeoZordPool = INDIVIDUAL_SUPER_ZEO_ZORD_IDS,
            firstWeeklyClearMegazordDropChancePct = 95,
            firstWeeklyClearBonusIndividualZordCount = 3,
            machineWeaponDropChancePct = 45,
            rewardGridDungeonCredits = 185L,
            rewardCoins = 850L,
            accentColor = MorphinGold,
        ),
    )

    fun bossById(bossId: String): GridDungeonBossDef? = bosses.find { it.id == bossId }

    fun bossByMissionId(missionId: String): GridDungeonBossDef? = bosses.find { it.missionId == missionId }

    private fun assistingMobsForBoss(boss: GridDungeonBossDef): List<EnemyTemplate> = when (boss.orderIndex) {
        1 -> listOf(
            EnemyTemplate(
                id = "mmb_f1_guard_cog",
                name = "Machine Empire Cog",
                tier = OpponentTier.MINOR,
                isGiant = false,
                hp = 920,
                atk = 122,
                def = 58,
                spd = 98,
                color = Color(0xFF9BA6B5),
            ),
            EnemyTemplate(
                id = "mmb_f1_technician_cog",
                name = "Foundry Technician Cog",
                tier = OpponentTier.MINOR,
                isGiant = false,
                hp = 880,
                atk = 112,
                def = 60,
                spd = 100,
                color = Color(0xFFF472B6),
            ),
        )
        2 -> listOf(
            EnemyTemplate(
                id = "mmb_f2_saboteur_cog",
                name = "Saboteur Bomb Cog",
                tier = OpponentTier.MINOR,
                isGiant = false,
                hp = 1040,
                atk = 136,
                def = 64,
                spd = 102,
                color = Color(0xFFFACC15),
            ),
            EnemyTemplate(
                id = "mmb_f2_operator_cog",
                name = "Power-System Operator Cog",
                tier = OpponentTier.MINOR,
                isGiant = false,
                hp = 1020,
                atk = 128,
                def = 66,
                spd = 104,
                color = Color(0xFF9BA6B5),
            ),
        )
        3 -> listOf(
            EnemyTemplate(
                id = "mmb_f3_targeting_cog",
                name = "Targeting Specialist Cog",
                tier = OpponentTier.MINOR,
                isGiant = false,
                hp = 1160,
                atk = 148,
                def = 70,
                spd = 106,
                color = Color(0xFF3B82F6),
            ),
            EnemyTemplate(
                id = "mmb_f3_vanguard_cog",
                name = "Machine Empire Cog",
                tier = OpponentTier.MINOR,
                isGiant = false,
                hp = 1220,
                atk = 140,
                def = 74,
                spd = 103,
                color = Color(0xFF9BA6B5),
            ),
        )
        4 -> listOf(
            EnemyTemplate(
                id = "mmb_f4_volt_cog",
                name = "Volt-Striker Cog",
                tier = OpponentTier.MINOR,
                isGiant = false,
                hp = 1280,
                atk = 160,
                def = 76,
                spd = 110,
                color = Color(0xFF22C55E),
            ),
            EnemyTemplate(
                id = "mmb_f4_conduit_drone_cog",
                name = "Conduit Support Drone",
                tier = OpponentTier.MINOR,
                isGiant = false,
                hp = 1180,
                atk = 138,
                def = 78,
                spd = 108,
                color = Color(0xFF10B981),
            ),
        )
        5 -> listOf(
            EnemyTemplate(
                id = "mmb_f5_optic_operator_cog",
                name = "Optic Sensor Operator Cog",
                tier = OpponentTier.MINOR,
                isGiant = false,
                hp = 1360,
                atk = 164,
                def = 82,
                spd = 112,
                color = Color(0xFFEF4444),
            ),
            EnemyTemplate(
                id = "mmb_f5_conduit_drone_cog",
                name = "Conduit Support Drone",
                tier = OpponentTier.MINOR,
                isGiant = false,
                hp = 1320,
                atk = 152,
                def = 84,
                spd = 110,
                color = Color(0xFFF97316),
            ),
        )
        else -> listOf(
            EnemyTemplate(
                id = "mmb_f6_royal_guard_cog",
                name = "Royal Machine Guard",
                tier = OpponentTier.MINOR,
                isGiant = false,
                hp = 1540,
                atk = 178,
                def = 92,
                spd = 114,
                color = Color(0xFFF59E0B),
            ),
            EnemyTemplate(
                id = "mmb_f6_citadel_technician_cog",
                name = "Royal Citadel Technician",
                tier = OpponentTier.MINOR,
                isGiant = false,
                hp = 1380,
                atk = 156,
                def = 86,
                spd = 110,
                color = Color(0xFFEAB308),
            ),
        )
    }

    fun buildMissionForBoss(boss: GridDungeonBossDef): MissionDef = MissionDef(
        id = boss.missionId,
        title = "Moon Base: ${boss.name}",
        subtitle = "Grid Dungeon • ${boss.title}",
        isEvent = true,
        isZordMission = false,
        recommendedPower = boss.recommendedPower,
        recommendedLevel = 20 + boss.orderIndex * 4,
        enemies = assistingMobsForBoss(boss) + listOf(
            EnemyTemplate(
                id = boss.id,
                name = boss.name,
                tier = OpponentTier.BOSS,
                isGiant = false,
                hp = 1650 + boss.orderIndex * 280,
                atk = 145 + boss.orderIndex * 18,
                def = 72 + boss.orderIndex * 10,
                spd = 104 + boss.orderIndex * 4,
                color = boss.accentColor,
            ),
        ),
        giantBoss = if (boss.isFinalBoss) {
            EnemyTemplate(
                id = "giant_king_mondo",
                name = "Giant King Mondo (Sword of Damocles)",
                tier = OpponentTier.GIANT_BOSS,
                isGiant = true,
                hp = 4200,
                atk = 245,
                def = 118,
                spd = 96,
                color = MorphinGold,
            )
        } else {
            null
        },
        rewardCoins = boss.rewardCoins.toInt(),
        rewardCrystals = 35 + boss.orderIndex * 5,
        rewardKeys = 1,
        rewardPassXp = 120 + boss.orderIndex * 15,
        rewardAlloys = 3 + boss.orderIndex,
        rewardShardTargetId = boss.primarySuperZeoZordId,
        rewardShardAmount = boss.primaryZordShardRange.first,
        isZordShardReward = true,
    )

    fun rollBossRewards(
        boss: GridDungeonBossDef,
        isFirstClearOfWeek: Boolean,
        unlockedMachineWeaponIds: Set<String>,
        random: Random = Random.Default,
        guaranteeWeeklyFirstClearDrops: Boolean = true,
    ): GridDungeonRewardBundle {
        val zordDrops = linkedMapOf<String, Int>()

        if (boss.isFinalBoss && boss.canDropSuperZeoMegazord) {
            val megazordChance = if (isFirstClearOfWeek) {
                boss.firstWeeklyClearMegazordDropChancePct
            } else {
                boss.primaryZordDropChancePct
            }
            val megazordHits = (isFirstClearOfWeek && guaranteeWeeklyFirstClearDrops) ||
                random.nextInt(100) < megazordChance
            if (megazordHits) {
                val amount = if (isFirstClearOfWeek) {
                    random.nextInt(5, 8)
                } else {
                    random.nextInt(boss.primaryZordShardRange.first, boss.primaryZordShardRange.last + 1)
                }
                zordDrops[SUPER_ZEO_MEGAZORD_ID] = amount
            }

            val individualCount = if (isFirstClearOfWeek) {
                boss.firstWeeklyClearBonusIndividualZordCount.coerceAtLeast(3)
            } else {
                if (random.nextInt(100) < 65) 2 else 1
            }
            val pickedIndividuals = INDIVIDUAL_SUPER_ZEO_ZORD_IDS.shuffled(random).take(individualCount)
            pickedIndividuals.forEach { zordId ->
                val shards = if (isFirstClearOfWeek) random.nextInt(3, 6) else random.nextInt(2, 5)
                zordDrops[zordId] = (zordDrops[zordId] ?: 0) + shards
            }
        } else {
            val hits = random.nextInt(100) < boss.primaryZordDropChancePct
            val amount = if (hits) {
                random.nextInt(boss.primaryZordShardRange.first, boss.primaryZordShardRange.last + 1)
            } else {
                2
            }
            zordDrops[boss.primarySuperZeoZordId] = amount
        }

        val weaponChance = if (boss.isFinalBoss && isFirstClearOfWeek) 65 else boss.machineWeaponDropChancePct
        var droppedWeaponId: String? = null
        var duplicateCredits = 0L
        if (random.nextInt(100) < weaponChance) {
            val allWeapons = MachineWeaponCatalog.allWeapons
            val unowned = allWeapons.filterNot { it.id in unlockedMachineWeaponIds }
            val chosen = if (unowned.isNotEmpty()) {
                unowned[random.nextInt(unowned.size)]
            } else {
                allWeapons[random.nextInt(allWeapons.size)]
            }
            if (chosen.id in unlockedMachineWeaponIds) {
                duplicateCredits = 90L
            } else {
                droppedWeaponId = chosen.id
            }
        }

        val baseCredits = boss.rewardGridDungeonCredits +
            (if (boss.isFinalBoss && isFirstClearOfWeek) 115L else 0L) +
            duplicateCredits

        return GridDungeonRewardBundle(
            sourceTitle = if (boss.isFinalBoss && isFirstClearOfWeek) {
                "${boss.name} (Weekly First Clear Bonus!)"
            } else {
                boss.name
            },
            isWeeklyFirstMondoClear = boss.isFinalBoss && isFirstClearOfWeek,
            gridDungeonCreditsEarned = baseCredits,
            powerCoinsEarned = boss.rewardCoins,
            zordCrystalsEarned = zordDrops,
            droppedMachineWeaponId = droppedWeaponId,
            duplicateWeaponConvertedCredits = duplicateCredits,
            bonusMaterialsEarned = mapOf(
                ZordMaterialId.X_A to (if (boss.isFinalBoss) 3 else 1),
                ZordMaterialId.entries[boss.orderIndex % 3] to 2,
            ),
            bonusSuperChargedCrystals = if (boss.isFinalBoss) 3 else 1,
        )
    }

    fun rollDungeonChestRewards(
        unlockedMachineWeaponIds: Set<String>,
        random: Random = Random.Default,
    ): GridDungeonRewardBundle {
        val zordDrops = linkedMapOf<String, Int>()
        val pickedZords = INDIVIDUAL_SUPER_ZEO_ZORD_IDS.shuffled(random).take(2)
        pickedZords.forEach { zId ->
            zordDrops[zId] = random.nextInt(3, 6)
        }

        var droppedWeaponId: String? = null
        var duplicateCredits = 0L
        if (random.nextInt(100) < 35) {
            val allWeapons = MachineWeaponCatalog.allWeapons
            val unowned = allWeapons.filterNot { it.id in unlockedMachineWeaponIds }
            val chosen = if (unowned.isNotEmpty()) {
                unowned[random.nextInt(unowned.size)]
            } else {
                allWeapons[random.nextInt(allWeapons.size)]
            }
            if (chosen.id in unlockedMachineWeaponIds) {
                duplicateCredits = 75L
            } else {
                droppedWeaponId = chosen.id
            }
        }

        return GridDungeonRewardBundle(
            sourceTitle = "Machine Moon Base Dungeon Chest",
            isWeeklyFirstMondoClear = false,
            gridDungeonCreditsEarned = 40L + duplicateCredits,
            powerCoinsEarned = 350L,
            zordCrystalsEarned = zordDrops,
            droppedMachineWeaponId = droppedWeaponId,
            duplicateWeaponConvertedCredits = duplicateCredits,
            bonusMaterialsEarned = mapOf(
                ZordMaterialId.X to 2,
                ZordMaterialId.Y to 2,
                ZordMaterialId.Z to 2,
                ZordMaterialId.X_A to 2,
            ),
            bonusSuperChargedCrystals = 2,
        )
    }

    fun isSuperZeoMegazordLevel100CombinationUnlocked(ownedZords: List<OwnedZord>): Boolean {
        val byId = ownedZords.associateBy { it.zordId }
        return INDIVIDUAL_SUPER_ZEO_ZORD_IDS.all { id ->
            val z = byId[id]
            z != null && z.unlocked && z.level >= ZordMasteryCatalog.MAX_ZORD_RANK.toLong()
        }
    }
}

// ============================================================================================
// GRID DUNGEON SHOP — MACHINE WEAPONS, HIGH-END MATERIALS & WEEKLY ROTATING RANGER/ZORD CRYSTALS
// ============================================================================================

enum class GridDungeonShopCategory(val label: String) {
    MACHINE_WEAPONS("Machine Weapons"),
    WEEKLY_ROTATION("Weekly Crystals"),
    HIGH_END_MATERIALS("High-End Materials"),
}

enum class GridDungeonShopRewardType {
    MACHINE_WEAPON,
    RANGER_CRYSTALS,
    ZORD_CRYSTALS,
    SUPER_CHARGED_CRYSTALS,
    ZORD_MATERIAL_X,
    ZORD_MATERIAL_Y,
    ZORD_MATERIAL_Z,
    ZORD_MATERIAL_XA,
    UPGRADE_CORES,
    XAZORD_CRYSTALS,
}

data class GridDungeonShopOfferDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: GridDungeonShopCategory,
    val rewardType: GridDungeonShopRewardType,
    val targetId: String = "",
    val rewardAmount: Int = 1,
    val creditCost: Long,
    val weeklyPurchaseLimit: Int = 1,
    val accentColor: Color,
)

object GridDungeonShopCatalog {

    fun currentIsoWeekKey(date: LocalDate = LocalDate.now()): String {
        val year = date.get(IsoFields.WEEK_BASED_YEAR)
        val week = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
        return "%04d-W%02d".format(year, week)
    }

    private val rotatingRangerPool: List<String> = listOf(
        "mmpr_red",
        "mmpr_green",
        "zeo_gold",
        "zeo_auric",
        "in_space_red",
        "spd_shadow",
        "dino_black",
        "ninja_green",
        "lost_galaxy_green",
        "ranger_titanium",
        "turbo_blue_centurion",
        "mmpr_ninjor",
    )

    private val rotatingZordPool: List<String> = listOf(
        "zord_super_zeo_1",
        "zord_super_zeo_2",
        "zord_super_zeo_3",
        "zord_super_zeo_4",
        "zord_super_zeo_5",
        "zord_dragonzord",
        "zord_white_falcon",
        "zord_astro_megazord",
        "zord_mega_winger",
        "zord_stratoforce_megazord",
        "zord_max_solarzord",
        "zord_tor_shuttle",
        "zord_red_dragon_thunder",
    )

    fun weeklyFeaturedRangerOffer(weekKey: String = currentIsoWeekKey()): GridDungeonShopOfferDef {
        val hash = abs(weekKey.fold(17) { acc, c -> acc * 31 + c.code })
        val rangerId = rotatingRangerPool[hash % rotatingRangerPool.size]
        val rangerDef = GameCatalog.rangers.find { it.id == rangerId }
        val rangerName = rangerDef?.name ?: rangerId
        return GridDungeonShopOfferDef(
            id = "gshop_weekly_ranger_${weekKey}_$rangerId",
            title = "$rangerName Crystals ×8",
            subtitle = "Weekly Rotating Ranger Crystal Bundle ($weekKey)",
            category = GridDungeonShopCategory.WEEKLY_ROTATION,
            rewardType = GridDungeonShopRewardType.RANGER_CRYSTALS,
            targetId = rangerId,
            rewardAmount = 8,
            creditCost = 180L,
            weeklyPurchaseLimit = 3,
            accentColor = rangerDef?.color ?: RangerCrimson,
        )
    }

    fun weeklyFeaturedZordOffer(weekKey: String = currentIsoWeekKey()): GridDungeonShopOfferDef {
        val hash = abs(weekKey.reversed().fold(29) { acc, c -> acc * 37 + c.code })
        val zordId = rotatingZordPool[hash % rotatingZordPool.size]
        val zordDef = GameCatalog.zords.find { it.id == zordId }
        val zordName = zordDef?.name ?: zordId
        return GridDungeonShopOfferDef(
            id = "gshop_weekly_zord_${weekKey}_$zordId",
            title = "$zordName Crystals ×8",
            subtitle = "Weekly Rotating Zord Crystal Bundle ($weekKey)",
            category = GridDungeonShopCategory.WEEKLY_ROTATION,
            rewardType = GridDungeonShopRewardType.ZORD_CRYSTALS,
            targetId = zordId,
            rewardAmount = 8,
            creditCost = 200L,
            weeklyPurchaseLimit = 3,
            accentColor = zordDef?.color ?: MorphinGold,
        )
    }

    val machineWeaponOffers: List<GridDungeonShopOfferDef> = MachineWeaponCatalog.allWeapons.map { weapon ->
        GridDungeonShopOfferDef(
            id = "gshop_weapon_${weapon.id}",
            title = weapon.name,
            subtitle = "${weapon.subtitle} • Replaces Attack & Ultimate + 2 Moon Base Passives",
            category = GridDungeonShopCategory.MACHINE_WEAPONS,
            rewardType = GridDungeonShopRewardType.MACHINE_WEAPON,
            targetId = weapon.id,
            rewardAmount = 1,
            creditCost = weapon.shopCreditCost,
            weeklyPurchaseLimit = 1,
            accentColor = weapon.primaryColor,
        )
    }

    val highEndMaterialOffers: List<GridDungeonShopOfferDef> = listOf(
        GridDungeonShopOfferDef(
            id = "gshop_mat_super_charged_crystals",
            title = "Super Charged Crystals ×5",
            subtitle = "High-End Level 51–100 Ranger Overclock & Mastery Catalyst",
            category = GridDungeonShopCategory.HIGH_END_MATERIALS,
            rewardType = GridDungeonShopRewardType.SUPER_CHARGED_CRYSTALS,
            rewardAmount = 5,
            creditCost = 140L,
            weeklyPurchaseLimit = 5,
            accentColor = ShadowViolet,
        ),
        GridDungeonShopOfferDef(
            id = "gshop_mat_xazord_crystals",
            title = "Zord Alloys ×12",
            subtitle = "High-Purity Zord Rank 1–100 & Passive Tier Catalyst",
            category = GridDungeonShopCategory.HIGH_END_MATERIALS,
            rewardType = GridDungeonShopRewardType.XAZORD_CRYSTALS,
            rewardAmount = 12,
            creditCost = 130L,
            weeklyPurchaseLimit = 5,
            accentColor = MorphinGold,
        ),
        GridDungeonShopOfferDef(
            id = "gshop_mat_zord_xa_alloy",
            title = "Apex Zord Alloy ×8",
            subtitle = "Lunar-Forged High-End Zord Component & Reactor Alloy",
            category = GridDungeonShopCategory.HIGH_END_MATERIALS,
            rewardType = GridDungeonShopRewardType.ZORD_MATERIAL_XA,
            rewardAmount = 8,
            creditCost = 125L,
            weeklyPurchaseLimit = 5,
            accentColor = RangerCrimson,
        ),
        GridDungeonShopOfferDef(
            id = "gshop_mat_zord_x",
            title = "Material X (Kinetic Servo Core) ×10",
            subtitle = "High-End Zord Mobility & Propulsion Component Material",
            category = GridDungeonShopCategory.HIGH_END_MATERIALS,
            rewardType = GridDungeonShopRewardType.ZORD_MATERIAL_X,
            rewardAmount = 10,
            creditCost = 110L,
            weeklyPurchaseLimit = 5,
            accentColor = CyberCyan,
        ),
        GridDungeonShopOfferDef(
            id = "gshop_mat_zord_y",
            title = "Material Y (Titanium Hull Plate) ×10",
            subtitle = "High-End Zord Chassis & Armor Component Material",
            category = GridDungeonShopCategory.HIGH_END_MATERIALS,
            rewardType = GridDungeonShopRewardType.ZORD_MATERIAL_Y,
            rewardAmount = 10,
            creditCost = 110L,
            weeklyPurchaseLimit = 5,
            accentColor = DragonEmerald,
        ),
        GridDungeonShopOfferDef(
            id = "gshop_mat_zord_z",
            title = "Material Z (Plasma Weapon Cell) ×10",
            subtitle = "High-End Zord Weapon & Optics Component Material",
            category = GridDungeonShopCategory.HIGH_END_MATERIALS,
            rewardType = GridDungeonShopRewardType.ZORD_MATERIAL_Z,
            rewardAmount = 10,
            creditCost = 110L,
            weeklyPurchaseLimit = 5,
            accentColor = MorphinGold,
        ),
        GridDungeonShopOfferDef(
            id = "gshop_mat_upgrade_cores",
            title = "Tactical Upgrade Cores ×15",
            subtitle = "Master-Grade Signature Weapon & Zord Component Cores",
            category = GridDungeonShopCategory.HIGH_END_MATERIALS,
            rewardType = GridDungeonShopRewardType.UPGRADE_CORES,
            rewardAmount = 15,
            creditCost = 100L,
            weeklyPurchaseLimit = 5,
            accentColor = CyberCyan,
        ),
    )

    fun allOffersForWeek(weekKey: String = currentIsoWeekKey()): List<GridDungeonShopOfferDef> =
        listOf(
            weeklyFeaturedRangerOffer(weekKey),
            weeklyFeaturedZordOffer(weekKey),
        ) + machineWeaponOffers + highEndMaterialOffers
}
