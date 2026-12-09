package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet

/**
 * Visual archetype for Black-Ops tactical weapon renditions so every weapon receives a
 * sleek black metallic, reinforced, larger tactical silhouette matching its original weapon type.
 */
enum class SpecOpsTacticalProfile(val label: String) {
    HEAVY_TACTICAL_SWORD("Reinforced Tactical Greatsword"),
    TACTICAL_SABER_LONG("Extended Black-Ops Saber"),
    TACTICAL_CARBINE_RIFLE("Heavy Tactical Rail-Carbine"),
    REINFORCED_POLEARM("Carbon-Reinforced Polearm"),
    STEALTH_DAGGER_CLAW("Black-Ops Tactical Blade"),
}

data class SpecOpsExclusiveWeaponDef(
    val id: String,
    val assignedOperationId: String?,
    val rangerId: String,
    val name: String,
    val originalWeaponName: String,
    val tacticalProfile: SpecOpsTacticalProfile,
    val visualSummary: String,
    val accentColor: Color,
    val secondaryAccentColor: Color,
    val isSoloArenaExclusive: Boolean = false,
    val masterDropChancePct: Int = 18,
    val attackBonus: Int = 42,
    val defenseBonus: Int = 22,
    val hpBonus: Int = 180,
    val critBonusPercent: Int = 9,
    val startEpBonus: Int = 10,
    val weaponAbility: WeaponActiveAbilityDef,
    val ultimate: RangerUltimateDef,
    val uniqueVfxId: String,
    val originalWeaponDrawableRes: Int = resolveOriginalWeaponRes(id, rangerId),
) {
    /**
     * Strict architectural guarantee: Spec Ops weapons & Black Saba NEVER receive
     * Machine Moon Base dungeon passives.
     */
    val hasMachineMoonBasePassive: Boolean get() = false

    fun toMachineAlternateWeaponDef(): MachineAlternateWeaponDef {
        val noMmbPassive1 = MachineWeaponPassiveOptionDef(
            id = "${id}_specops_p1",
            weaponId = id,
            optionSlot = 1,
            name = "Black-Ops Tactical Frame",
            themeTag = tacticalProfile.label,
            baseDescription = visualSummary,
            moonBaseBonusDescription = "No Machine Moon Base passive (Special Ops Black-Ops Weapon).",
            baseAtkBonusPct = 0f,
            baseDefBonusPct = 0f,
            baseSpdBonus = 0,
            baseEpBonusOnHit = 0,
            baseArmorPiercePct = 0f,
            moonBaseExtraDamagePct = 0f,
            moonBaseDamageReductionPct = 0f,
            moonBaseExtraEpGain = 0,
            moonBaseBossShieldShredPct = 0f,
        )
        val noMmbPassive2 = noMmbPassive1.copy(
            id = "${id}_specops_p2",
            optionSlot = 2,
        )
        return MachineAlternateWeaponDef(
            id = id,
            baseWeaponId = "wpn_$rangerId",
            rangerId = rangerId,
            name = name,
            baseWeaponName = originalWeaponName,
            subtitle = if (isSoloArenaExclusive) {
                "Solo Spec Ops Arena Exclusive • Black-Ops Tactical"
            } else {
                "Special Ops Master Exclusive • Black-Ops Tactical"
            },
            attachmentSummary = visualSummary,
            spriteResId = originalWeaponDrawableRes,
            primaryColor = Color(0xFF141821), // Sleek Black-Ops obsidian metallic body
            accentColor = accentColor,
            baseAtkBonus = attackBonus,
            baseHpBonus = hpBonus,
            baseDefBonus = defenseBonus,
            baseSpdBonus = 6,
            critRateBonusPercent = critBonusPercent,
            startEpBonus = startEpBonus,
            passiveOption1 = noMmbPassive1,
            passiveOption2 = noMmbPassive2,
            replacementWeaponAbility = weaponAbility,
            replacementUltimate = ultimate,
            shopCreditCost = 0L,
        )
    }

    companion object {
        fun resolveOriginalWeaponRes(weaponId: String, rangerId: String): Int {
            return if (weaponId == SpecialOpsWeaponCatalog.BLACK_SABA_ID || rangerId == "mmpr_white") {
                R.drawable.img_weapon_suit_white_tiger_saba_option_b
            } else {
                when (rangerId) {
                    "ninja_green" -> R.drawable.img_weapon_ninja_green_option_b
                    "mmpr_red" -> R.drawable.img_weapon_mmpr_red_option_b
                    "spd_red" -> R.drawable.img_weapon_spd_red_option_b
                    "ninja_red" -> R.drawable.img_weapon_ninja_red_option_b
                    "ninja_navy" -> R.drawable.img_weapon_ninja_navy_option_b
                    "ninja_crimson" -> R.drawable.img_weapon_ninja_crimson_option_b
                    "in_space_red" -> R.drawable.img_weapon_in_space_red_option_b
                    "dino_red" -> R.drawable.img_weapon_dino_red_option_b
                    "mystic_red" -> R.drawable.img_weapon_mystic_red_option_b
                    "mystic_gold" -> R.drawable.img_weapon_mystic_gold_option_b
                    "dino_black" -> R.drawable.img_weapon_dino_black_option_b
                    "in_space_silver" -> R.drawable.img_weapon_in_space_silver_option_b
                    "mmpr_green" -> R.drawable.img_weapon_mmpr_green_option_b
                    "alien_white" -> R.drawable.img_weapon_alien_white_option_b
                    "spd_shadow" -> R.drawable.img_weapon_spd_shadow_option_b
                    "zeo_gold" -> R.drawable.img_weapon_zeo_gold_option_b
                    "turbo_red" -> R.drawable.img_weapon_turbo_red_option_b
                    "lost_galaxy_green" -> R.drawable.img_weapon_lost_galaxy_green_option_b
                    else -> R.drawable.img_weapon_mmpr_red_option_b
                }
            }
        }
    }
}

/**
 * Authoritative Special Ops Exclusive Black-Ops Weapon Collection + Black Saba +
 * Automatic Black Tiger Megazord alternate form rules.
 *
 * - Every one of the 18 existing rotating Special Ops operations receives EXACTLY 1
 *   permanently assigned exclusive weapon based on 18 distinct existing Rangers' weapons.
 * - Permanent assignments are persisted in [PlayerProfile.specOpsMissionWeaponAssignments]
 *   and NEVER change when the weekly Special Ops rotation advances.
 * - Drops ONLY as a percentage-based (non-guaranteed) reward on Master Difficulty (or via
 *   Endless Arena qualifying milestones across the full non-exclusive collection).
 * - Black Saba (`weapon_specops_black_saba`) drops EXCLUSIVELY in Solo Spec Ops Arena
 *   (`SOLO`) via its own percentage chance and NEVER elsewhere.
 * - Equipping Black Saba on `mmpr_white` automatically transforms White Tiger Megazord
 *   into Black Tiger Megazord (shared progression/stats/abilities as an alternate form).
 */
object SpecialOpsWeaponCatalog {

    const val BLACK_SABA_ID: String = "weapon_specops_black_saba"
    const val WHITE_TIGER_RANGER_ID: String = "mmpr_white"
    const val WHITE_TIGER_MEGAZORD_ID: String = "zord_white_tiger_megazord"
    const val BLACK_TIGER_MEGAZORD_FORM_ID: String = "black_tiger_megazord"
    const val BLACK_TIGER_TIGER_FORM_ID: String = "black_tiger_tiger"
    const val BLACK_TIGER_WARRIOR_FORM_ID: String = "black_tiger_warrior"
    const val MASTER_MISSION_DROP_CHANCE: Float = 0.18f

    fun isBlackTigerFormId(formId: String?): Boolean =
        formId.equals(BLACK_TIGER_MEGAZORD_FORM_ID, ignoreCase = true) ||
            formId.equals(BLACK_TIGER_TIGER_FORM_ID, ignoreCase = true) ||
            formId.equals(BLACK_TIGER_WARRIOR_FORM_ID, ignoreCase = true)

    fun isBlackTigerWarriorFormId(formId: String?): Boolean =
        formId.equals(BLACK_TIGER_WARRIOR_FORM_ID, ignoreCase = true)

    fun resolveBlackTigerFormId(baseFormId: String?): String =
        if (baseFormId.equals("warrior", ignoreCase = true) || isBlackTigerWarriorFormId(baseFormId)) {
            BLACK_TIGER_WARRIOR_FORM_ID
        } else {
            BLACK_TIGER_MEGAZORD_FORM_ID
        }

    fun toggleBlackTigerFormId(currentFormId: String?): String =
        if (isBlackTigerWarriorFormId(currentFormId)) {
            BLACK_TIGER_MEGAZORD_FORM_ID
        } else {
            BLACK_TIGER_WARRIOR_FORM_ID
        }

    private fun specWeapon(
        id: String,
        operationId: String?,
        rangerId: String,
        name: String,
        originalWeapon: String,
        profile: SpecOpsTacticalProfile,
        visualSummary: String,
        accent: Color,
        secondary: Color,
        abilityName: String,
        abilityStyle: MoveStyle,
        abilityRange: MoveRange,
        abilityMult: Float,
        abilityHits: Int,
        abilityStatus: StatusEffectType?,
        abilityDesc: String,
        ultName: String,
        ultTagline: String,
        ultRole: UltimateRole,
        ultStyle: UltimateCinematicStyle,
        ultRange: MoveRange,
        ultMult: Float,
        ultHits: Int,
        ultStatus: StatusEffectType?,
        ultDesc: String,
        isSoloExclusive: Boolean = false,
        dropPct: Int = 18,
    ): SpecOpsExclusiveWeaponDef = SpecOpsExclusiveWeaponDef(
        id = id,
        assignedOperationId = operationId,
        rangerId = rangerId,
        name = name,
        originalWeaponName = originalWeapon,
        tacticalProfile = profile,
        visualSummary = visualSummary,
        accentColor = accent,
        secondaryAccentColor = secondary,
        isSoloArenaExclusive = isSoloExclusive,
        masterDropChancePct = dropPct,
        weaponAbility = WeaponActiveAbilityDef(
            id = "wpn_ab_$id",
            rangerId = rangerId,
            name = abilityName,
            style = abilityStyle,
            range = abilityRange,
            multiplier = abilityMult,
            hitCount = abilityHits,
            statusEffect = abilityStatus,
            statusDuration = 2,
            cooldownTurns = 3,
            armorIgnorePct = 0.22f,
            description = abilityDesc,
        ),
        ultimate = RangerUltimateDef(
            id = "ult_$id",
            rangerId = rangerId,
            name = ultName,
            tagline = ultTagline,
            role = ultRole,
            cinematicStyle = ultStyle,
            range = ultRange,
            multiplier = ultMult,
            hitCount = ultHits,
            statusEffect = ultStatus,
            statusDuration = 2,
            teamBarrierPercent = if (ultRole == UltimateRole.SANCTUARY || ultRole == UltimateRole.TACTICAL_SURGE) 0.18f else 0f,
            armorIgnorePct = 0.28f,
            critBonusPct = 26,
            primaryColor = Color(0xFF141821),
            secondaryColor = accent,
            description = ultDesc,
        ),
        uniqueVfxId = "vfx_$id",
    )

    /**
     * 18 Permanent Mission-Assigned Black-Ops Weapons (1 per rotating Special Ops mission,
     * 18 distinct existing Rangers — zero duplicates).
     */
    val missionExclusiveWeapons: List<SpecOpsExclusiveWeaponDef> = listOf(
        // Weekly Group A (6 operations)
        specWeapon(
            id = "weapon_specops_ninja_green",
            operationId = "specop_samurai_citadel",
            rangerId = "ninja_green",
            name = "Black-Ops Carbon Samurai Saber",
            originalWeapon = "Samurai Saber",
            profile = SpecOpsTacticalProfile.HEAVY_TACTICAL_SWORD,
            visualSummary = "Matte obsidian reinforced Samurai Saber with extended tactical spine and emerald optic rail.",
            accent = Color(0xFF10B981),
            secondary = CyberCyan,
            abilityName = "Black-Ops Cyclone Sever",
            abilityStyle = MoveStyle.MELEE,
            abilityRange = MoveRange.ALL_ENEMIES,
            abilityMult = 2.20f,
            abilityHits = 3,
            abilityStatus = StatusEffectType.ARMOR_BREAK,
            abilityDesc = "Sweeps an obsidian cyclone slash across all targets, fracturing enemy armor.",
            ultName = "STEALTH SHOGUN EXECUTION",
            ultTagline = "BLACK-OPS SAMURAI PROTOCOL!",
            ultRole = UltimateRole.FINISHER,
            ultStyle = UltimateCinematicStyle.TEMPEST_CYCLONE_CLEAVE,
            ultRange = MoveRange.ALL_ENEMIES,
            ultMult = 3.55f,
            ultHits = 6,
            ultStatus = StatusEffectType.ARMOR_BREAK,
            ultDesc = "Unleashes a dark emerald vacuum storm of six synchronized tactical slashes.",
        ),
        specWeapon(
            id = "weapon_specops_mmpr_red",
            operationId = "specop_shattered_relay",
            rangerId = "mmpr_red",
            name = "Black-Ops Tactical Power Sword",
            originalWeapon = "Power Sword",
            profile = SpecOpsTacticalProfile.HEAVY_TACTICAL_SWORD,
            visualSummary = "Larger matte-black titanium Power Sword with reinforced fuller, crimson laser edge, and heavy crossguard.",
            accent = RangerCrimson,
            secondary = MorphinGold,
            abilityName = "Obsidian Fang Cleave",
            abilityStyle = MoveStyle.MELEE,
            abilityRange = MoveRange.MELEE_PIERCE,
            abilityMult = 2.35f,
            abilityHits = 2,
            abilityStatus = StatusEffectType.BURN,
            abilityDesc = "Drives a superheated black-steel vertical cleave that ignites the target's chassis.",
            ultName = "CRIMSON BLACKOUT OVERDRIVE",
            ultTagline = "SPEC OPS VANGUARD — ENGAGE!",
            ultRole = UltimateRole.FINISHER,
            ultStyle = UltimateCinematicStyle.CRIMSON_SLASH_NOVA,
            ultRange = MoveRange.ALL_ENEMIES,
            ultMult = 3.60f,
            ultHits = 4,
            ultStatus = StatusEffectType.BURN,
            ultDesc = "Shatters the frontline with a twin crimson-black shockwave crescent across all foes.",
        ),
        specWeapon(
            id = "weapon_specops_spd_red",
            operationId = "specop_troobian_siege",
            rangerId = "spd_red",
            name = "Black-Ops Heavy Delta Carbine",
            originalWeapon = "Delta Blasters",
            profile = SpecOpsTacticalProfile.TACTICAL_CARBINE_RIFLE,
            visualSummary = "Extended suppressed black-metallic tactical Delta Carbine with underslung rail and red holographic optic.",
            accent = RangerCrimson,
            secondary = CyberCyan,
            abilityName = "Suppressor Burst Salvo",
            abilityStyle = MoveStyle.RANGED,
            abilityRange = MoveRange.ALL_ENEMIES,
            abilityMult = 2.15f,
            abilityHits = 4,
            abilityStatus = StatusEffectType.ENERGY_DISRUPTION,
            abilityDesc = "Fires armor-piercing black-ops plasma rounds across the enemy grid, inflicting Shock.",
            ultName = "JUDGMENT RAIL BARRAGE",
            ultTagline = "S.P.D. BLACK-OPS — TARGET LOCKED!",
            ultRole = UltimateRole.BATTLEFIELD_CONTROL,
            ultStyle = UltimateCinematicStyle.CYBER_JUDGMENT_LOCK,
            ultRange = MoveRange.ALL_ENEMIES,
            ultMult = 3.55f,
            ultHits = 5,
            ultStatus = StatusEffectType.STUN,
            ultDesc = "Locks onto all hostiles with high-velocity suppressed rail volleys that stagger formations.",
        ),
        specWeapon(
            id = "weapon_specops_ninja_red",
            operationId = "specop_samurai_titan_clash",
            rangerId = "ninja_red",
            name = "Black-Ops Tactical Hawk Rail-Blaster",
            originalWeapon = "Hawk Blaster",
            profile = SpecOpsTacticalProfile.TACTICAL_CARBINE_RIFLE,
            visualSummary = "Reinforced long-barrel matte black Hawk Blaster outfitted with thermal stabilizer fins.",
            accent = RangerCrimson,
            secondary = Color(0xFFF97316),
            abilityName = "Thermal Hawk Shot",
            abilityStyle = MoveStyle.RANGED,
            abilityRange = MoveRange.RANGED_ANY,
            abilityMult = 2.40f,
            abilityHits = 2,
            abilityStatus = StatusEffectType.BURN,
            abilityDesc = "Snipes a high-value hostile with an incendiary carbon-rail plasma bolt.",
            ultName = "NIGHTHAWK AIRSTRIKE",
            ultTagline = "WIND STEALTH — FIRE AT WILL!",
            ultRole = UltimateRole.FINISHER,
            ultStyle = UltimateCinematicStyle.TURBO_REDLINE_BLITZ,
            ultRange = MoveRange.RANGED_ROW,
            ultMult = 3.75f,
            ultHits = 4,
            ultStatus = StatusEffectType.BURN,
            ultDesc = "Concentrates a precision black-crimson rail beam for massive target elimination.",
        ),
        specWeapon(
            id = "weapon_specops_ninja_navy",
            operationId = "specop_thunder_triad_convoy",
            rangerId = "ninja_navy",
            name = "Black-Ops Carbon Thunder Staff",
            originalWeapon = "Navy Antler",
            profile = SpecOpsTacticalProfile.REINFORCED_POLEARM,
            visualSummary = "Heavy carbon-forged extended Thunder Staff with cobalt arc-capacitors and dual reinforced prongs.",
            accent = Color(0xFF3B82F6),
            secondary = CyberCyan,
            abilityName = "Blackout Volt Lance",
            abilityStyle = MoveStyle.MELEE,
            abilityRange = MoveRange.ALL_ENEMIES,
            abilityMult = 2.20f,
            abilityHits = 3,
            abilityStatus = StatusEffectType.ENERGY_DISRUPTION,
            abilityDesc = "Sweeps high-voltage cobalt lightning through enemy lines, inflicting Shock.",
            ultName = "DEEP STORM OVERLOAD",
            ultTagline = "THUNDER SPEC OPS — FULL CHARGE!",
            ultRole = UltimateRole.STATUS_CATACLYSM,
            ultStyle = UltimateCinematicStyle.TEMPEST_CYCLONE_CLEAVE,
            ultRange = MoveRange.ALL_ENEMIES,
            ultMult = 3.50f,
            ultHits = 5,
            ultStatus = StatusEffectType.ENERGY_DISRUPTION,
            ultDesc = "Detonates a dark-cobalt electromagnetic storm that disrupts every enemy unit.",
        ),
        specWeapon(
            id = "weapon_specops_ninja_crimson",
            operationId = "specop_crimson_thunder_ambush",
            rangerId = "ninja_crimson",
            name = "Black-Ops Heavy Crimson Rifle",
            originalWeapon = "Crimson Blaster",
            profile = SpecOpsTacticalProfile.TACTICAL_CARBINE_RIFLE,
            visualSummary = "Reinforced twin-rail matte-black Crimson Thunder Rifle with tactical bipod and crimson arc barrel.",
            accent = Color(0xFFDC2626),
            secondary = MorphinGold,
            abilityName = "Crimson Breacher Shot",
            abilityStyle = MoveStyle.RANGED,
            abilityRange = MoveRange.RANGED_ANY,
            abilityMult = 2.45f,
            abilityHits = 2,
            abilityStatus = StatusEffectType.ARMOR_BREAK,
            abilityDesc = "Fires a tungsten-core thunder slug that punches cleanly through heavy plating.",
            ultName = "CRIMSON NIGHTFALL VOLLEY",
            ultTagline = "AMBUSH CONFIRMED — ENGAGE!",
            ultRole = UltimateRole.FINISHER,
            ultStyle = UltimateCinematicStyle.ORBITAL_STARLIGHT_STRIKE,
            ultRange = MoveRange.RANGED_ROW,
            ultMult = 3.80f,
            ultHits = 3,
            ultStatus = StatusEffectType.ARMOR_BREAK,
            ultDesc = "Unloads a tri-beam crimson railgun salvo designed to eliminate armored bosses.",
        ),

        // Weekly Group B (6 operations)
        specWeapon(
            id = "weapon_specops_in_space_red",
            operationId = "specop_dark_fortress_raid",
            rangerId = "in_space_red",
            name = "Black-Ops Breacher Spiral Saber",
            originalWeapon = "Spiral Saber",
            profile = SpecOpsTacticalProfile.HEAVY_TACTICAL_SWORD,
            visualSummary = "Extended matte-black Spiral Saber with reinforced rotary drill-edge and red orbital telemetry core.",
            accent = RangerCrimson,
            secondary = CyberCyan,
            abilityName = "Orbital Drill Breach",
            abilityStyle = MoveStyle.MELEE,
            abilityRange = MoveRange.MELEE_PIERCE,
            abilityMult = 2.45f,
            abilityHits = 3,
            abilityStatus = StatusEffectType.ARMOR_BREAK,
            abilityDesc = "Drives the black-steel spiral blade straight through fortified shields.",
            ultName = "DARK SPACE SPIRAL BREAKER",
            ultTagline = "ASTRO BLACK-OPS — BREACH!",
            ultRole = UltimateRole.FINISHER,
            ultStyle = UltimateCinematicStyle.ORBITAL_STARLIGHT_STRIKE,
            ultRange = MoveRange.MELEE_PIERCE,
            ultMult = 3.80f,
            ultHits = 4,
            ultStatus = StatusEffectType.ARMOR_BREAK,
            ultDesc = "Accelerates to orbital velocity for a spiraling black-crimson drill execution.",
        ),
        specWeapon(
            id = "weapon_specops_dino_red",
            operationId = "specop_mesogog_lab",
            rangerId = "dino_red",
            name = "Black-Ops Heavy Tyranno Staff",
            originalWeapon = "Tyranno Staff",
            profile = SpecOpsTacticalProfile.REINFORCED_POLEARM,
            visualSummary = "Reinforced matte-black titanium Tyranno Staff with serrated crimson crest and shock counterweight.",
            accent = RangerCrimson,
            secondary = Color(0xFFF59E0B),
            abilityName = "Obsidian Fang Slam",
            abilityStyle = MoveStyle.MELEE,
            abilityRange = MoveRange.ALL_ENEMIES,
            abilityMult = 2.25f,
            abilityHits = 2,
            abilityStatus = StatusEffectType.STUN,
            abilityDesc = "Smashes the reinforced Tyranno polearm into the deck, rattling enemies with seismic force.",
            ultName = "APEX PREDATOR STRIKE",
            ultTagline = "DINO BLACK-OPS — HUNT!",
            ultRole = UltimateRole.FINISHER,
            ultStyle = UltimateCinematicStyle.CRIMSON_SLASH_NOVA,
            ultRange = MoveRange.ALL_ENEMIES,
            ultMult = 3.55f,
            ultHits = 4,
            ultStatus = StatusEffectType.BURN,
            ultDesc = "Erupts black-crimson tectonic shockwaves down the enemy column.",
        ),
        specWeapon(
            id = "weapon_specops_mystic_red",
            operationId = "specop_briarwood_rift",
            rangerId = "mystic_red",
            name = "Black-Ops Reinforced Magi Halberd",
            originalWeapon = "Magi Staff",
            profile = SpecOpsTacticalProfile.REINFORCED_POLEARM,
            visualSummary = "Sleek obsidian-forged Magi Staff extended into a tactical rune halberd with ember-red conduits.",
            accent = RangerCrimson,
            secondary = MorphinGold,
            abilityName = "Cinder Seal Strike",
            abilityStyle = MoveStyle.RANGED,
            abilityRange = MoveRange.ALL_ENEMIES,
            abilityMult = 2.25f,
            abilityHits = 3,
            abilityStatus = StatusEffectType.BURN,
            abilityDesc = "Detonates black-flame tactical runes across all hostile units.",
            ultName = "ASHEN PHOENIX PROTOCOL",
            ultTagline = "BLACK-OPS ARCANE — IGNITE!",
            ultRole = UltimateRole.STATUS_CATACLYSM,
            ultStyle = UltimateCinematicStyle.ARCANE_PHOENIX_SIGIL,
            ultRange = MoveRange.ALL_ENEMIES,
            ultMult = 3.60f,
            ultHits = 5,
            ultStatus = StatusEffectType.BURN,
            ultDesc = "Summons a dark crimson phoenix shockwave that scorches every hostile target.",
        ),
        specWeapon(
            id = "weapon_specops_mystic_gold",
            operationId = "specop_samurai_sky_defense",
            rangerId = "mystic_gold",
            name = "Black-Ops Tactical Solaris Sniper",
            originalWeapon = "Solaris Laser",
            profile = SpecOpsTacticalProfile.TACTICAL_CARBINE_RIFLE,
            visualSummary = "Extended black-metallic Solaris precision sniper rifle with gold laser collimator and heavy rail.",
            accent = MorphinGold,
            secondary = CyberCyan,
            abilityName = "Eclipse Lock-On Shot",
            abilityStyle = MoveStyle.RANGED,
            abilityRange = MoveRange.RANGED_ANY,
            abilityMult = 2.45f,
            abilityHits = 2,
            abilityStatus = StatusEffectType.ENERGY_DISRUPTION,
            abilityDesc = "Delivers a precision armor-piercing solar-black beam to the highest-priority target.",
            ultName = "ORBITAL SOLARIS BARRAGE",
            ultTagline = "SOLARIS SPEC OPS — TARGET ACQUIRED!",
            ultRole = UltimateRole.BATTLEFIELD_CONTROL,
            ultStyle = UltimateCinematicStyle.SOLAR_BEAM_ASCENSION,
            ultRange = MoveRange.ALL_ENEMIES,
            ultMult = 3.55f,
            ultHits = 4,
            ultStatus = StatusEffectType.ENERGY_DISRUPTION,
            ultDesc = "Paints the battlefield with gold-obsidian target beams before unleashing an orbital strike.",
        ),
        specWeapon(
            id = "weapon_specops_dino_black",
            operationId = "specop_dino_thunder_colossus",
            rangerId = "dino_black",
            name = "Black-Ops Siege Brachio Staff",
            originalWeapon = "Brachio Staff",
            profile = SpecOpsTacticalProfile.REINFORCED_POLEARM,
            visualSummary = "Oversized matte-black Brachio Staff reinforced with gold tactical collars and kinetic warhead.",
            accent = MorphinGold,
            secondary = CyberCyan,
            abilityName = "Tectonic Breaker Wave",
            abilityStyle = MoveStyle.MELEE,
            abilityRange = MoveRange.ALL_ENEMIES,
            abilityMult = 2.20f,
            abilityHits = 2,
            abilityStatus = StatusEffectType.ARMOR_BREAK,
            abilityDesc = "Splits the floor with a reinforced seismic shockwave that shreds enemy defenses.",
            ultName = "OBSIDIAN BRACHIO CATACLYSM",
            ultTagline = "BRACHIO BLACK-OPS — IMPACT!",
            ultRole = UltimateRole.TACTICAL_SURGE,
            ultStyle = UltimateCinematicStyle.CRIMSON_SLASH_NOVA,
            ultRange = MoveRange.ALL_ENEMIES,
            ultMult = 3.45f,
            ultHits = 3,
            ultStatus = StatusEffectType.ARMOR_BREAK,
            ultDesc = "Unleashes a black-gold kineticquake while reinforcing the squad with tactical barriers.",
        ),
        specWeapon(
            id = "weapon_specops_in_space_silver",
            operationId = "specop_astro_sector_purge",
            rangerId = "in_space_silver",
            name = "Black-Ops Heavy Silverizer Carbine",
            originalWeapon = "Super Silverizer",
            profile = SpecOpsTacticalProfile.TACTICAL_CARBINE_RIFLE,
            visualSummary = "Enlarged obsidian-titanium Silverizer converted into a dual-mode tactical carbine and bayonet.",
            accent = Color(0xFFE2E8F0),
            secondary = CyberCyan,
            abilityName = "Zero-G Suppressed Burst",
            abilityStyle = MoveStyle.RANGED,
            abilityRange = MoveRange.ALL_ENEMIES,
            abilityMult = 2.25f,
            abilityHits = 4,
            abilityStatus = StatusEffectType.ENERGY_DISRUPTION,
            abilityDesc = "Sweeps rapid black-silver kinetic bursts across the hostile formation.",
            ultName = "SILVER BLACKOUT PROTOCOL",
            ultTagline = "ZHANE SPEC OPS — FULL OUTPUT!",
            ultRole = UltimateRole.FINISHER,
            ultStyle = UltimateCinematicStyle.ORBITAL_STARLIGHT_STRIKE,
            ultRange = MoveRange.ALL_ENEMIES,
            ultMult = 3.60f,
            ultHits = 5,
            ultStatus = StatusEffectType.ARMOR_BREAK,
            ultDesc = "Switches from suppressed carbine volley into a blazing obsidian-silver blade finisher.",
        ),

        // Weekly Group C (6 operations)
        specWeapon(
            id = "weapon_specops_mmpr_green",
            operationId = "specop_moon_palace_strike",
            rangerId = "mmpr_green",
            name = "Black-Ops Recon Dragon Dagger",
            originalWeapon = "Dragon Dagger",
            profile = SpecOpsTacticalProfile.STEALTH_DAGGER_CLAW,
            visualSummary = "Extended black-steel Dragon Dagger with reinforced tactical fuller, emerald sensor edge, and stealth guard.",
            accent = Color(0xFF10B981),
            secondary = MorphinGold,
            abilityName = "Shadow Flute Ambush",
            abilityStyle = MoveStyle.MELEE,
            abilityRange = MoveRange.MELEE_PIERCE,
            abilityMult = 2.40f,
            abilityHits = 3,
            abilityStatus = StatusEffectType.ARMOR_BREAK,
            abilityDesc = "Strikes vital joints with black-emerald resonance, shattering armor.",
            ultName = "NIGHTMARE DRAGON RESONANCE",
            ultTagline = "DRAGON BLACK-OPS — SILENT STRIKE!",
            ultRole = UltimateRole.FINISHER,
            ultStyle = UltimateCinematicStyle.EMERALD_DRAGON_STORM,
            ultRange = MoveRange.ALL_ENEMIES,
            ultMult = 3.70f,
            ultHits = 5,
            ultStatus = StatusEffectType.ARMOR_BREAK,
            ultDesc = "Channels a piercing dark-emerald shockwave across enemy cores.",
        ),
        specWeapon(
            id = "weapon_specops_alien_white",
            operationId = "specop_aquitar_abyss",
            rangerId = "alien_white",
            name = "Black-Ops Spec-Grade Aquitian Saber",
            originalWeapon = "Aquitian Saber",
            profile = SpecOpsTacticalProfile.TACTICAL_SABER_LONG,
            visualSummary = "Reinforced elongated matte-black Aquitian Saber with hydro-cyan pressure edge.",
            accent = CyberCyan,
            secondary = Color(0xFFE2E8F0),
            abilityName = "Abyssal Hydro Cut",
            abilityStyle = MoveStyle.MELEE,
            abilityRange = MoveRange.ALL_ENEMIES,
            abilityMult = 2.20f,
            abilityHits = 3,
            abilityStatus = StatusEffectType.ENERGY_DISRUPTION,
            abilityDesc = "Slices a high-pressure dark water blade across all enemies.",
            ultName = "AQUITAR BLACK-TIDE SURGE",
            ultTagline = "DEEP RECON — ENGAGE!",
            ultRole = UltimateRole.SANCTUARY,
            ultStyle = UltimateCinematicStyle.TIDAL_SANCTUARY_WAVE,
            ultRange = MoveRange.ALL_ENEMIES,
            ultMult = 3.40f,
            ultHits = 4,
            ultStatus = StatusEffectType.ENERGY_DISRUPTION,
            ultDesc = "Crashes a dark-cyan pressure tsunami over enemies while shielding allies.",
        ),
        specWeapon(
            id = "weapon_specops_spd_shadow",
            operationId = "specop_psycho_gauntlet",
            rangerId = "spd_shadow",
            name = "Black-Ops Stealth Shadow Katana",
            originalWeapon = "Shadow Saber",
            profile = SpecOpsTacticalProfile.TACTICAL_SABER_LONG,
            visualSummary = "Extended carbon-matte Shadow Katana with reinforced spine and violet-cyan containment edge.",
            accent = ShadowViolet,
            secondary = CyberCyan,
            abilityName = "Zero-Trace Draw",
            abilityStyle = MoveStyle.MELEE,
            abilityRange = MoveRange.MELEE_PIERCE,
            abilityMult = 2.45f,
            abilityHits = 4,
            abilityStatus = StatusEffectType.ARMOR_BREAK,
            abilityDesc = "Executes an instantaneous black-steel iaijutsu draw that bypasses heavy armor.",
            ultName = "BLACK-OPS HUNDRED-SLASH",
            ultTagline = "SHADOW PROTOCOL — CLASSIFIED!",
            ultRole = UltimateRole.FINISHER,
            ultStyle = UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION,
            ultRange = MoveRange.ALL_ENEMIES,
            ultMult = 3.85f,
            ultHits = 6,
            ultStatus = StatusEffectType.STUN,
            ultDesc = "Vanishes into dark telemetry static before delivering an unstoppable shadow execution.",
        ),
        specWeapon(
            id = "weapon_specops_zeo_gold",
            operationId = "specop_drakkon_titan_ops",
            rangerId = "zeo_gold",
            name = "Black-Ops Carbon Golden Staff",
            originalWeapon = "Golden Power Staff",
            profile = SpecOpsTacticalProfile.REINFORCED_POLEARM,
            visualSummary = "Heavy matte-black carbon Golden Power Staff with reinforced gold capacitor fins.",
            accent = MorphinGold,
            secondary = CyberCyan,
            abilityName = "Black-Zeo Surge",
            abilityStyle = MoveStyle.RANGED,
            abilityRange = MoveRange.ALL_ENEMIES,
            abilityMult = 2.25f,
            abilityHits = 3,
            abilityStatus = StatusEffectType.ENERGY_DISRUPTION,
            abilityDesc = "Discharges compressed dark-gold Zeo lightning across all hostiles.",
            ultName = "OBSIDIAN PYRAMIDAS STRIKE",
            ultTagline = "ZEO BLACK-OPS — MAXIMUM OUTPUT!",
            ultRole = UltimateRole.FINISHER,
            ultStyle = UltimateCinematicStyle.SOLAR_BEAM_ASCENSION,
            ultRange = MoveRange.ALL_ENEMIES,
            ultMult = 3.60f,
            ultHits = 4,
            ultStatus = StatusEffectType.ENERGY_DISRUPTION,
            ultDesc = "Fires an obsidian-gold prism beam that overwhelms every hostile target.",
        ),
        specWeapon(
            id = "weapon_specops_turbo_red",
            operationId = "specop_shogun_fortress_siege",
            rangerId = "turbo_red",
            name = "Black-Ops Overbore Lightning Sword",
            originalWeapon = "Turbo Lightning Sword",
            profile = SpecOpsTacticalProfile.HEAVY_TACTICAL_SWORD,
            visualSummary = "Larger reinforced black-titanium Turbo Lightning Sword with twin vent cowls and crimson plasma core.",
            accent = RangerCrimson,
            secondary = MorphinGold,
            abilityName = "Redline Breacher Slash",
            abilityStyle = MoveStyle.MELEE,
            abilityRange = MoveRange.ALL_ENEMIES,
            abilityMult = 2.25f,
            abilityHits = 3,
            abilityStatus = StatusEffectType.BURN,
            abilityDesc = "Accelerates into a blistering crimson-black cleave across the frontline.",
            ultName = "OVERBORE TURBO EXECUTION",
            ultTagline = "SHIFT INTO BLACK-OPS!",
            ultRole = UltimateRole.FINISHER,
            ultStyle = UltimateCinematicStyle.TURBO_REDLINE_BLITZ,
            ultRange = MoveRange.ALL_ENEMIES,
            ultMult = 3.60f,
            ultHits = 5,
            ultStatus = StatusEffectType.BURN,
            ultDesc = "Blazes across the arena leaving twin obsidian-crimson ignition trails.",
        ),
        specWeapon(
            id = "weapon_specops_lost_galaxy_green",
            operationId = "specop_dragon_battle_crucible",
            rangerId = "lost_galaxy_green",
            name = "Black-Ops Reinforced Quasar Claymore",
            originalWeapon = "Quasar Saber",
            profile = SpecOpsTacticalProfile.HEAVY_TACTICAL_SWORD,
            visualSummary = "Larger black-forged Quasar Saber with heavy reinforced crossguard and emerald plasma channels.",
            accent = Color(0xFF10B981),
            secondary = MorphinGold,
            abilityName = "Galactic Breacher Arc",
            abilityStyle = MoveStyle.MELEE,
            abilityRange = MoveRange.ALL_ENEMIES,
            abilityMult = 2.25f,
            abilityHits = 3,
            abilityStatus = StatusEffectType.ARMOR_BREAK,
            abilityDesc = "Cleaves a dense emerald-obsidian shockwave that breaks hostile armor.",
            ultName = "BLACK QUASAR SUPERNOVA",
            ultTagline = "GALAXY BLACK-OPS — UNLEASH!",
            ultRole = UltimateRole.FINISHER,
            ultStyle = UltimateCinematicStyle.EMERALD_DRAGON_STORM,
            ultRange = MoveRange.ALL_ENEMIES,
            ultMult = 3.60f,
            ultHits = 5,
            ultStatus = StatusEffectType.ARMOR_BREAK,
            ultDesc = "Ignites an emerald-black stellar crescent that tears across every enemy.",
        ),
    )

    /**
     * BLACK SABA — Special Spec Ops Exclusive Weapon.
     * - Slightly longer, sleek black metallic tactical rendition of White Tiger MMPR Ranger's Saba.
     * - Drops EXCLUSIVELY in Solo Spec Ops Arena (`SOLO`) via its own percentage chance.
     * - NEVER drops in Three-Ranger Arena, Master Special Ops missions, or Grid Dungeons.
     * - NO Machine Moon Base passive.
     * - Automatically transforms White Tiger Megazord into Black Tiger Megazord when equipped!
     */
    val blackSaba: SpecOpsExclusiveWeaponDef = specWeapon(
        id = BLACK_SABA_ID,
        operationId = null, // Strictly NOT assigned to any weekly mission; Solo Arena ONLY!
        rangerId = WHITE_TIGER_RANGER_ID,
        name = "Black Saba",
        originalWeapon = "Saba",
        profile = SpecOpsTacticalProfile.TACTICAL_SABER_LONG,
        visualSummary = "Slightly longer, sleek black metallic tactical rendition of White Ranger's Saba with reinforced carbon fuller, crimson-gold tiger optics, and eclipse plasma edge.",
        accent = Color(0xFFF59E0B),
        secondary = Color(0xFFEF4444),
        abilityName = "Shadow Tiger Rend",
        abilityStyle = MoveStyle.MELEE,
        abilityRange = MoveRange.MELEE_PIERCE,
        abilityMult = 2.48f,
        abilityHits = 3,
        abilityStatus = StatusEffectType.ARMOR_BREAK,
        abilityDesc = "Unleashes an extended obsidian-gold saber arc from Black Saba, shredding armor and searing the target with tiger plasma.",
        ultName = "ECLIPSE SABA EXECUTION",
        ultTagline = "BLACK SABA — TIGER PROTOCOL!",
        ultRole = UltimateRole.FINISHER,
        ultStyle = UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION,
        ultRange = MoveRange.ALL_ENEMIES,
        ultMult = 3.85f,
        ultHits = 6,
        ultStatus = StatusEffectType.ARMOR_BREAK,
        ultDesc = "Projects a spectral black-gold tiger shockwave before slicing through every enemy in a blinding eclipse flash.",
        isSoloExclusive = true,
        dropPct = 0, // Never drops from weekly Master missions; Solo Arena uses EndlessArenaCatalog.blackSabaDropChancePct!
    )

    val allSpecOpsWeapons: List<SpecOpsExclusiveWeaponDef> = missionExclusiveWeapons + blackSaba

    val allExclusiveWeapons: List<SpecOpsExclusiveWeaponDef>
        get() = allSpecOpsWeapons

    val allSpecOpsWeaponsAsAlternates: List<MachineAlternateWeaponDef> =
        allSpecOpsWeapons.map { it.toMachineAlternateWeaponDef() }

    fun weaponById(weaponId: String?): SpecOpsExclusiveWeaponDef? =
        allSpecOpsWeapons.firstOrNull { it.id == weaponId }

    fun byId(weaponId: String?): SpecOpsExclusiveWeaponDef? = weaponById(weaponId)

    fun isSpecOpsWeapon(weaponId: String?): Boolean = weaponById(weaponId) != null

    fun isBlackSaba(weaponId: String?): Boolean = weaponId == BLACK_SABA_ID

    /**
     * Permanent deterministic mission -> exclusive weapon mapping across all 18 rotating ops.
     * Saved to [PlayerProfile.specOpsMissionWeaponAssignments] so assignments NEVER change
     * when the weekly Special Ops rotation changes.
     */
    fun defaultPermanentAssignments(): Map<String, String> =
        missionExclusiveWeapons
            .mapNotNull { w -> w.assignedOperationId?.let { opId -> opId to w.id } }
            .toMap()

    fun ensureCompleteAssignments(existing: Map<String, String>): Map<String, String> {
        val merged = existing.toMutableMap()
        val defaults = defaultPermanentAssignments()
        defaults.forEach { (opId, weaponId) ->
            if (merged[opId].isNullOrBlank() || weaponById(merged[opId]) == null) {
                merged[opId] = weaponId
            }
        }
        return merged
    }

    fun assignedWeaponForMission(
        operationId: String,
        savedAssignments: Map<String, String>,
    ): SpecOpsExclusiveWeaponDef? {
        val savedId = savedAssignments[operationId]
        if (!savedId.isNullOrBlank()) {
            weaponById(savedId)?.takeIf { !it.isSoloArenaExclusive }?.let { return it }
        }
        return missionExclusiveWeapons.firstOrNull { it.assignedOperationId == operationId }
    }

    fun assignedWeaponForMission(
        operationId: String,
        profile: PlayerProfile? = null,
    ): SpecOpsExclusiveWeaponDef? = assignedWeaponForMission(
        operationId = operationId,
        savedAssignments = profile?.specOpsMissionWeaponAssignments.orEmpty(),
    )

    /**
     * General Spec Ops collection eligible for Arena milestone drops (excludes Black Saba,
     * which has its own strictly Solo-Arena-only drop channel).
     */
    fun arenaGeneralWeaponPool(): List<SpecOpsExclusiveWeaponDef> = missionExclusiveWeapons

    /**
     * Automatic Black Tiger Megazord Transformation Check.
     *
     * Triggers AUTOMATICALLY (zero manual toggles/menus) when:
     * 1. The deployed Zord/Megazord is White Tiger Megazord (`zord_white_tiger_megazord`), AND
     * 2. White Tiger MMPR Ranger (`mmpr_white`) has Black Saba (`weapon_specops_black_saba`) equipped.
     *
     * Shares progression, level, stars, stats, and abilities with White Tiger Megazord
     * as an alternate form — NEVER created as a second independent Megazord.
     */
    fun shouldActivateBlackTigerMegazord(
        zordId: String,
        squadIds: List<String>,
        ownedRangers: List<OwnedRanger>,
        profile: PlayerProfile?,
    ): Boolean {
        if (zordId != WHITE_TIGER_MEGAZORD_ID) return false
        val whiteOwned = ownedRangers.find { it.rangerId == WHITE_TIGER_RANGER_ID }
        val equippedWeaponId = WeaponEquipmentResolver.resolveEquippedAlternateWeaponId(
            rangerId = WHITE_TIGER_RANGER_ID,
            owned = whiteOwned,
            profile = profile,
        )
        if (equippedWeaponId != BLACK_SABA_ID) return false
        val whiteInSquad = WHITE_TIGER_RANGER_ID in squadIds
        return whiteInSquad
    }
}
