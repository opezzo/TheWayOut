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
 * Independent Weapon Ability unlocked at Weapon Level 5 (scales at Lv.20 & Lv.40).
 * Operates as a separate combat action alongside the Ranger's 3 core moves with its own
 * cooldown/EP activation requirements and distinct tactical function.
 */
data class WeaponActiveAbilityDef(
    val id: String,
    val rangerId: String,
    val name: String,
    val unlockWeaponLevel: Int = 5,
    val cooldownTurns: Int = 3,
    val epCost: Int = 15,
    val style: MoveStyle,
    val range: MoveRange,
    val multiplier: Float,
    val hitCount: Int = 1,
    val statusEffect: StatusEffectType? = null,
    val statusDuration: Int = 0,
    val teamHealPercent: Float = 0f,
    val teamBarrierPercent: Float = 0f,
    val teamBuffStatus: StatusEffectType? = null,
    val teamBuffDuration: Int = 0,
    val teamEpBonus: Int = 0,
    val cleanseTeamDebuffs: Boolean = false,
    val armorIgnorePct: Float = 0f,
    val enemyEpDrain: Int = 0,
    val bonusUltEnergy: Int = 14,
    val description: String,
) {
    fun potencyScale(weaponLevel: Int): Float = when {
        weaponLevel >= 40 -> 1.28f
        weaponLevel >= 20 -> 1.14f
        else -> 1.00f
    }

    fun tierLabel(weaponLevel: Int): String = when {
        weaponLevel >= 40 -> "TIER III"
        weaponLevel >= 20 -> "TIER II"
        else -> "TIER I"
    }
}

/**
 * Selectable Core Move Enhancement unlocked across Signature Weapon Levels 10, 20, 30, and 40.
 * Players explicitly choose up to [WeaponOverhaulCatalog.MAX_EQUIPPED_ENHANCEMENTS] unlocked
 * enhancements to equip per Ranger (NEVER auto-applied!).
 */
data class WeaponMoveEnhancementDef(
    val id: String,
    val rangerId: String,
    val targetMoveSlot: Int, // 0, 1, or 2 (Grid Power)
    val unlockWeaponLevel: Int,
    val title: String,
    val summary: String,
    val multiplierBonus: Float = 0f,
    val extraHits: Int = 0,
    val epCostDelta: Int = 0,
    val epGainBonus: Int = 0,
    val extraStatus: StatusEffectType? = null,
    val extraStatusDuration: Int = 0,
    val extraTeamHealPct: Float = 0f,
    val extraTeamBarrierPct: Float = 0f,
    val extraArmorIgnorePct: Float = 0f,
    val extraCritPct: Int = 0,
    val extraTeamEpBonus: Int = 0,
    val addsCleanse: Boolean = false,
    val extraUltEnergy: Int = 0,
)

enum class UltimateRole(val label: String, val accent: Color) {
    FINISHER("Damage Finisher", RangerCrimson),
    STATUS_CATACLYSM("Damage + Status", ShadowViolet),
    TACTICAL_SURGE("Damage + Team Buff", MorphinGold),
    SANCTUARY("Shield / Heal / Energy", DragonEmerald),
    BATTLEFIELD_CONTROL("Battlefield Control", CyberCyan),
}

enum class UltimateCinematicStyle {
    CRIMSON_SLASH_NOVA,
    EMERALD_DRAGON_STORM,
    SOLAR_BEAM_ASCENSION,
    CYBER_JUDGMENT_LOCK,
    TEMPEST_CYCLONE_CLEAVE,
    ARCANE_PHOENIX_SIGIL,
    ORBITAL_STARLIGHT_STRIKE,
    TIDAL_SANCTUARY_WAVE,
    TURBO_REDLINE_BLITZ,
    SHADOW_PHANTOM_EXECUTION,
}

/**
 * Unique Level 50 Ranger Ultimate Attack unlocked when a Ranger's Signature Weapon reaches Lv. 50.
 * Activated in combat once the Ranger's Ultimate Energy reaches 100/100.
 */
data class RangerUltimateDef(
    val id: String,
    val rangerId: String,
    val name: String,
    val tagline: String,
    val role: UltimateRole,
    val cinematicStyle: UltimateCinematicStyle,
    val range: MoveRange,
    val multiplier: Float,
    val hitCount: Int = 1,
    val statusEffect: StatusEffectType? = null,
    val statusDuration: Int = 0,
    val teamHealPercent: Float = 0f,
    val teamBarrierPercent: Float = 0f,
    val teamBuffStatus: StatusEffectType? = null,
    val teamBuffDuration: Int = 0,
    val teamEpRestore: Int = 0,
    val cleanseTeamDebuffs: Boolean = false,
    val enemyEpDrain: Int = 0,
    val armorIgnorePct: Float = 0f,
    val critBonusPct: Int = 20,
    val primaryColor: Color,
    val secondaryColor: Color,
    val description: String,
)

/**
 * Contribution-weighted Ultimate Energy builder that rewards effective tactical play,
 * applies anti-farming decay against repeated 0-EP spam, caps damage-taken gain so
 * face-tanking is never optimal, and resets cleanly between battles.
 */
object UltimateEnergyEngine {
    const val MAX_ULT_ENERGY: Int = 100
    const val ULTIMATE_UNLOCK_WEAPON_LEVEL: Int = 50
    const val WEAPON_ABILITY_UNLOCK_LEVEL: Int = 5
    const val MAX_EQUIPPED_ENHANCEMENTS: Int = 2

    private val spamDecayTable = floatArrayOf(1.00f, 0.70f, 0.45f, 0.25f)

    fun antiFarmMultiplier(consecutiveSameBasicUses: Int): Float {
        val idx = consecutiveSameBasicUses.coerceIn(0, spamDecayTable.lastIndex)
        return spamDecayTable[idx]
    }

    fun gainFromCoreMove(
        move: RangerMoveDef,
        archetype: CombatArchetype,
        totalDamageDealt: Int,
        effectiveHealOrBarrierAmount: Int,
        statusAppliedCount: Int,
        exploitedWeakness: Boolean,
        consecutiveSameBasicUses: Int,
        isGridSuppressed: Boolean,
    ): Int {
        val baseGain = when {
            move.isGridPower -> 20
            move.isSupport -> if (effectiveHealOrBarrierAmount > 0 || move.cleanseTeamDebuffs || move.teamEpBonus > 0) 18 else 6
            move.epCost > 0 -> 16
            else -> 11
        }
        val dmgContribution = if (totalDamageDealt > 0) (totalDamageDealt / 120).coerceIn(1, 6) else 0
        val supportContribution = if (effectiveHealOrBarrierAmount > 0) (effectiveHealOrBarrierAmount / 180).coerceIn(1, 6) else 0
        val statusContribution = (statusAppliedCount * 3).coerceAtMost(8) + if (exploitedWeakness) 5 else 0
        val roleAdjustment = when (archetype) {
            CombatArchetype.CONDUIT -> if (move.isGridPower || move.isSupport) 3 else 1
            CombatArchetype.VANGUARD -> if (move.teamBarrierPercent > 0f || move.style == MoveStyle.MELEE) 2 else 1
            CombatArchetype.MARKSMAN -> if (move.style == MoveStyle.RANGED) 2 else 1
            CombatArchetype.INFILTRATOR -> if (move.hitCount >= 3 || statusAppliedCount > 0) 3 else 1
            CombatArchetype.SENTINEL -> if (move.teamBarrierPercent > 0f || move.isSupport) 3 else 1
            CombatArchetype.ENGINEER -> if (move.isSupport || move.teamEpBonus > 0 || move.cleanseTeamDebuffs) 3 else 1
        }
        val decay = if (move.epCost == 0 && !move.isGridPower && !move.isSupport) {
            antiFarmMultiplier(consecutiveSameBasicUses)
        } else {
            1.0f
        }
        val suppressMult = if (isGridSuppressed) 0.55f else 1.0f
        val raw = (baseGain + dmgContribution + supportContribution + statusContribution + roleAdjustment + move.bonusUltEnergy)
        return (raw * decay * suppressMult).roundToInt().coerceIn(2, 32)
    }

    fun gainFromWeaponAbility(
        ability: WeaponActiveAbilityDef,
        statusAppliedCount: Int,
        exploitedWeakness: Boolean,
        isGridSuppressed: Boolean,
    ): Int {
        val base = ability.bonusUltEnergy + (statusAppliedCount * 3).coerceAtMost(6) + if (exploitedWeakness) 5 else 0
        val suppressMult = if (isGridSuppressed) 0.55f else 1.0f
        return (base * suppressMult).roundToInt().coerceIn(4, 26)
    }

    fun gainFromDamageTaken(
        damageTaken: Int,
        maxHp: Int,
        archetype: CombatArchetype,
        alreadyGainedFromHitsThisRound: Int,
        isGridSuppressed: Boolean,
    ): Int {
        if (damageTaken <= 0 || maxHp <= 0) return 0
        // Hard per-round cap prevents face-tanking from ever out-earning tactical play
        val roundCap = if (archetype == CombatArchetype.VANGUARD || archetype == CombatArchetype.SENTINEL) 10 else 7
        val remaining = (roundCap - alreadyGainedFromHitsThisRound).coerceAtLeast(0)
        if (remaining <= 0) return 0
        val hpFrac = (damageTaken.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f)
        val raw = (hpFrac * 18f).roundToInt().coerceIn(1, remaining)
        val suppressMult = if (isGridSuppressed) 0.55f else 1.0f
        return (raw * suppressMult).roundToInt().coerceIn(0, remaining)
    }

    fun gainFromComboParticipation(isGridSuppressed: Boolean): Int {
        val base = 8 // Modest energy so combos complement—never overshadow or farm—Ultimates
        return if (isGridSuppressed) (base * 0.55f).roundToInt() else base
    }
}

/**
 * Complete Signature Weapon Hybrid Ability, Selectable Core Move Enhancement,
 * and Level 50 Ultimate Attack catalog covering all 39 Rangers.
 */
object WeaponOverhaulCatalog {

    const val MAX_EQUIPPED_ENHANCEMENTS: Int = UltimateEnergyEngine.MAX_EQUIPPED_ENHANCEMENTS

    fun weaponAbilityFor(
        rangerId: String,
        equippedAlternateWeaponId: String? = null,
        suitFormId: String? = null,
    ): WeaponActiveAbilityDef {
        if (suitFormId == "suit_time_force_pink_vector_cycle" && rangerId == "time_force_pink") {
            return vectorCycleWeaponAbility
        }
        if (!equippedAlternateWeaponId.isNullOrBlank()) {
            val machineDef = MachineWeaponCatalog.weaponById(equippedAlternateWeaponId)
                ?: InnateLoadoutWeaponCatalog.weaponById(equippedAlternateWeaponId)
            if (machineDef != null && machineDef.rangerId == rangerId) {
                return machineDef.replacementWeaponAbility
            }
        }
        return weaponAbilitiesByRanger[rangerId] ?: defaultWeaponAbility(rangerId)
    }

    private val vectorCycleWeaponAbility = WeaponActiveAbilityDef(
        id = "wa_time_force_pink_vector_cycle",
        rangerId = "time_force_pink",
        name = "Vector Cycle Hyper-Strafer",
        unlockWeaponLevel = 5,
        cooldownTurns = 3,
        epCost = 14,
        style = MoveStyle.RANGED,
        range = MoveRange.RANGED_ROW,
        multiplier = 1.82f,
        hitCount = 4,
        statusEffect = StatusEffectType.ARMOR_BREAK,
        statusDuration = 2,
        teamBuffStatus = StatusEffectType.EVASION_UP,
        teamBuffDuration = 2,
        armorIgnorePct = 0.25f,
        description = "4-hit high-speed Vector Cycle laser strafe across the lane shattering armor (2t) and boosting squad Evasion Up (2t).",
    )

    fun enhancementsFor(rangerId: String): List<WeaponMoveEnhancementDef> =
        enhancementsByRanger[rangerId] ?: buildEnhancementsFor(rangerId)

    fun unlockedEnhancementsFor(rangerId: String, weaponLevel: Int): List<WeaponMoveEnhancementDef> =
        enhancementsFor(rangerId).filter { weaponLevel >= it.unlockWeaponLevel }

    fun equippedEnhancementsFor(
        rangerId: String,
        weaponLevel: Int,
        equippedIds: List<String>,
    ): List<WeaponMoveEnhancementDef> {
        val unlocked = unlockedEnhancementsFor(rangerId, weaponLevel).associateBy { it.id }
        return equippedIds.distinct().mapNotNull { unlocked[it] }.take(MAX_EQUIPPED_ENHANCEMENTS)
    }

    /**
     * Applies ONLY the player's explicitly equipped weapon enhancements to a core move.
     */
    fun applyEnhancementsToMove(
        move: RangerMoveDef,
        equipped: List<WeaponMoveEnhancementDef>,
    ): RangerMoveDef {
        val matching = equipped.filter { it.targetMoveSlot == move.slotIndex }
        if (matching.isEmpty()) return move
        var result = move
        matching.forEach { enh ->
            result = result.copy(
                multiplier = (result.multiplier + enh.multiplierBonus).coerceAtLeast(0f),
                hitCount = (result.hitCount + enh.extraHits).coerceIn(1, 6),
                epCost = (result.epCost + enh.epCostDelta).coerceAtLeast(0),
                epGain = (result.epGain + enh.epGainBonus).coerceAtLeast(0),
                statusEffect = result.statusEffect ?: enh.extraStatus,
                statusDuration = if (result.statusEffect == null && enh.extraStatus != null) {
                    enh.extraStatusDuration
                } else {
                    result.statusDuration + if (enh.extraStatus == result.statusEffect) enh.extraStatusDuration else 0
                },
                healTeamPercent = result.healTeamPercent + enh.extraTeamHealPct,
                teamBarrierPercent = result.teamBarrierPercent + enh.extraTeamBarrierPct,
                armorIgnorePct = (result.armorIgnorePct + enh.extraArmorIgnorePct).coerceAtMost(0.65f),
                critBonusPct = result.critBonusPct + enh.extraCritPct,
                teamEpBonus = result.teamEpBonus + enh.extraTeamEpBonus,
                cleanseTeamDebuffs = result.cleanseTeamDebuffs || enh.addsCleanse,
                bonusUltEnergy = result.bonusUltEnergy + enh.extraUltEnergy,
            )
        }
        return result
    }

    fun ultimateFor(
        rangerId: String,
        equippedAlternateWeaponId: String? = null,
        suitFormId: String? = null,
    ): RangerUltimateDef {
        if (suitFormId == "suit_time_force_pink_vector_cycle" && rangerId == "time_force_pink") {
            return vectorCycleUltimate
        }
        if (!equippedAlternateWeaponId.isNullOrBlank()) {
            val machineDef = MachineWeaponCatalog.weaponById(equippedAlternateWeaponId)
                ?: InnateLoadoutWeaponCatalog.weaponById(equippedAlternateWeaponId)
            if (machineDef != null && machineDef.rangerId == rangerId) {
                return machineDef.replacementUltimate
            }
        }
        return ultimatesByRanger[rangerId] ?: defaultUltimate(rangerId)
    }

    private val vectorCycleUltimate = RangerUltimateDef(
        id = "ult_time_force_pink_vector_cycle",
        rangerId = "time_force_pink",
        name = "Vector Cycle: Hyper-Chrono Circuit!",
        tagline = "VECTOR CYCLE — TEMPORAL VELOCITY OVERDRIVE!",
        role = UltimateRole.FINISHER,
        cinematicStyle = UltimateCinematicStyle.TURBO_REDLINE_BLITZ,
        range = MoveRange.ALL_ENEMIES,
        multiplier = 3.42f,
        hitCount = 6,
        statusEffect = StatusEffectType.STUN,
        statusDuration = 1,
        teamBuffStatus = StatusEffectType.EVASION_UP,
        teamBuffDuration = 3,
        armorIgnorePct = 0.32f,
        critBonusPct = 28,
        primaryColor = Color(0xFFEC4899),
        secondaryColor = CyberCyan,
        description = "Carves a blazing pink Vector Cycle Chrono Circuit around all foes before detonating a temporal clock shockwave (Stun 1t) and lifting squad Evasion Up (3t).",
    )

    fun isUltimateUnlocked(weaponLevel: Int): Boolean =
        weaponLevel >= UltimateEnergyEngine.ULTIMATE_UNLOCK_WEAPON_LEVEL

    fun isWeaponAbilityUnlocked(weaponLevel: Int): Boolean =
        weaponLevel >= UltimateEnergyEngine.WEAPON_ABILITY_UNLOCK_LEVEL

    // ---------- 39 INDEPENDENT WEAPON ABILITIES ----------
    private val weaponAbilitiesByRanger: Map<String, WeaponActiveAbilityDef> = listOf(
        WeaponActiveAbilityDef("wa_mmpr_red", "mmpr_red", "Power Sword Ignition", 5, 3, 15, MoveStyle.MELEE, MoveRange.MELEE_FRONT, 1.55f, 2,
            statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2, teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 2,
            description = "Ignites the Power Sword for a 2-hit frontline cleave (Armor Break 2t) and squad ATK Up (2t)."),
        WeaponActiveAbilityDef("wa_mmpr_green", "mmpr_green", "Dragon Dagger Counter-Chord", 5, 3, 15, MoveStyle.RANGED, MoveRange.RANGED_ANY, 1.48f, 2,
            statusEffect = StatusEffectType.ENERGY_DISRUPTION, statusDuration = 2, teamBarrierPercent = 0.14f,
            description = "2-hit sonic dagger chord disrupting any enemy's EP (2t) while raising a 14% Dragon Barrier."),
        WeaponActiveAbilityDef("wa_mmpr_blue", "mmpr_blue", "Power Lance Capacitor", 5, 3, 10, MoveStyle.SUPPORT, MoveRange.ALLY_ALL, 0f, 1,
            teamEpBonus = 18, teamBarrierPercent = 0.12f, cleanseTeamDebuffs = true,
            description = "Discharges the Power Lance capacitor: cleanses squad debuffs, grants +18 EP & 12% Barrier."),
        WeaponActiveAbilityDef("wa_mmpr_ninjor", "mmpr_ninjor", "Sacred Katana Iaido", 5, 3, 15, MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 1.66f, 3,
            armorIgnorePct = 0.25f, statusEffect = StatusEffectType.POISON, statusDuration = 2,
            description = "3-hit sacred draw ignoring 25% DEF across a lane and inflicting Poison (2t)."),
        WeaponActiveAbilityDef("wa_mmpr_white", "mmpr_white", "Saba Tiger Roar", 5, 3, 15, MoveStyle.RANGED, MoveRange.RANGED_ROW, 1.52f, 2,
            statusEffect = StatusEffectType.WEAKEN, statusDuration = 2, cleanseTeamDebuffs = true,
            description = "Saba unleashes a golden roar weakening a lane (2t) and cleansing squad debuffs."),
        WeaponActiveAbilityDef("wa_mmpr_pink", "mmpr_pink", "Power Bow Trick Shot", 5, 3, 15, MoveStyle.RANGED, MoveRange.RANGED_ANY, 1.64f, 3,
            statusEffect = StatusEffectType.ACCURACY_DOWN, statusDuration = 2, armorIgnorePct = 0.20f,
            description = "3-hit ricochet laser arrow piercing 20% DEF and lowering target accuracy (2t)."),

        WeaponActiveAbilityDef("wa_dino_red", "dino_red", "Tyranno Staff Flare", 5, 3, 15, MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 1.68f, 2,
            statusEffect = StatusEffectType.BURN, statusDuration = 2, armorIgnorePct = 0.18f,
            description = "2-hit superheated staff charge igniting a full lane (Burn 2t, 18% Armor Ignore)."),
        WeaponActiveAbilityDef("wa_dino_black", "dino_black", "Brachio Elemental Aegis", 5, 3, 12, MoveStyle.SUPPORT, MoveRange.ALLY_ALL, 0f, 1,
            teamBarrierPercent = 0.18f, teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 2, teamHealPercent = 0.10f,
            description = "Channels ancient Brachio energy: 10% team Heal, 18% Barrier & DEF Up (2t)."),
        WeaponActiveAbilityDef("wa_dino_yellow", "dino_yellow", "Ptera Sonic Resonance", 5, 3, 15, MoveStyle.RANGED, MoveRange.RANGED_ROW, 1.54f, 3,
            statusEffect = StatusEffectType.ACCURACY_DOWN, statusDuration = 2, teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 2,
            description = "3-hit acoustic twin-blade pulse scrambling a lane's optics & boosting squad Evasion Up (2t)."),
        WeaponActiveAbilityDef("wa_dino_white", "dino_white", "Drago Laser Snare", 5, 3, 15, MoveStyle.RANGED, MoveRange.RANGED_ANY, 1.72f, 4,
            armorIgnorePct = 0.24f, statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
            description = "4-hit pinpoint Drago Sword quills shredding 24% DEF & inflicting Armor Break (2t)."),

        WeaponActiveAbilityDef("wa_spd_red", "spd_red", "Delta Dual Lock-On", 5, 3, 15, MoveStyle.RANGED, MoveRange.RANGED_COLUMN, 1.56f, 4,
            enemyEpDrain = 15, statusEffect = StatusEffectType.ACCURACY_DOWN, statusDuration = 2,
            description = "4-hit B-Squad suppressing volley draining 15 EP & lowering accuracy across a column."),
        WeaponActiveAbilityDef("wa_spd_shadow", "spd_shadow", "Shadow Saber Counter-Cut", 5, 3, 15, MoveStyle.MELEE, MoveRange.MELEE_FRONT, 1.76f, 4,
            armorIgnorePct = 0.30f, statusEffect = StatusEffectType.WEAKEN, statusDuration = 2,
            description = "4-hit cyber-katana execution ignoring 30% DEF and weakening the target (2t)."),
        WeaponActiveAbilityDef("wa_spd_blue", "spd_blue", "Delta Barrier Dome", 5, 3, 12, MoveStyle.SUPPORT, MoveRange.ALLY_ALL, 0f, 1,
            teamBarrierPercent = 0.20f, teamBuffStatus = StatusEffectType.SHIELD, teamBuffDuration = 2,
            description = "Deploys an S.P.D. containment dome giving all allies 20% Barrier & Grid Shield (2t)."),
        WeaponActiveAbilityDef("wa_spd_green", "spd_green", "Psychometric Overclock", 5, 3, 12, MoveStyle.RANGED, MoveRange.RANGED_ANY, 1.38f, 2,
            statusEffect = StatusEffectType.ENERGY_DISRUPTION, statusDuration = 2, teamEpBonus = 15,
            description = "Scans enemy frequencies to disrupt EP (2t) and route +15 EP to all Rangers."),

        WeaponActiveAbilityDef("wa_ninja_red", "ninja_red", "Wind Hawk Tempest", 5, 3, 15, MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 1.64f, 3,
            teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 2, statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
            description = "3-hit Hawk Blaster & Ninja Sword aerial blitz breaking a lane's armor (2t) and lifting squad Evasion Up (2t)."),
        WeaponActiveAbilityDef("wa_ninja_blue", "ninja_blue", "Sonic Fin Surge", 5, 3, 12, MoveStyle.SUPPORT, MoveRange.ALLY_ALL, 0f, 1,
            teamHealPercent = 0.18f, teamEpBonus = 14, cleanseTeamDebuffs = true, teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 2,
            description = "Hydro-sonic wave healing allies 18% HP, cleansing debuffs, granting DEF Up (2t) & +14 EP."),
        WeaponActiveAbilityDef("wa_ninja_crimson", "ninja_crimson", "Crimson Beetle Overcharge", 5, 3, 15, MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 1.72f, 3,
            armorIgnorePct = 0.22f, statusEffect = StatusEffectType.BURN, statusDuration = 2, teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 2,
            description = "3-hit crimson thunder blitz ignoring 22% DEF, searing a lane (Burn 2t), and raising squad ATK Up (2t)."),
        WeaponActiveAbilityDef("wa_ninja_navy", "ninja_navy", "Thunder Staff Overload", 5, 3, 15, MoveStyle.RANGED, MoveRange.RANGED_ROW, 1.58f, 2,
            statusEffect = StatusEffectType.STUN, statusDuration = 1, enemyEpDrain = 15,
            description = "2-hit stag-volt blast draining 15 EP and stunning a lane (1t)."),
        WeaponActiveAbilityDef("wa_ninja_yellow", "ninja_yellow", "Lion Hammer Tremor", 5, 3, 15, MoveStyle.MELEE, MoveRange.RANGED_COLUMN, 1.54f, 2,
            statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2, teamBarrierPercent = 0.14f,
            description = "2-hit seismic shock breaking a column's armor (2t) while fortifying a 14% Barrier."),
        WeaponActiveAbilityDef("wa_ninja_green", "ninja_green", "Samurai Riff Burst", 5, 3, 15, MoveStyle.RANGED, MoveRange.RANGED_COLUMN, 1.62f, 3,
            statusEffect = StatusEffectType.ENERGY_DISRUPTION, statusDuration = 2, teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 2,
            description = "3-hit electric cyclone riff disrupting column EP (2t) and buffing squad ATK Up (2t)."),

        WeaponActiveAbilityDef("wa_mystic_red", "mystic_red", "Magi Staff Incantation", 5, 3, 15, MoveStyle.RANGED, MoveRange.RANGED_ROW, 1.66f, 2,
            statusEffect = StatusEffectType.BURN, statusDuration = 3, armorIgnorePct = 0.18f,
            description = "2-hit Briarwood fire spell scorching a lane for 3 turns (18% Armor Ignore)."),
        WeaponActiveAbilityDef("wa_mystic_gold", "mystic_gold", "Solaris Lamp Blessing", 5, 3, 12, MoveStyle.SUPPORT, MoveRange.ALLY_ALL, 0f, 1,
            teamHealPercent = 0.18f, teamEpBonus = 14, cleanseTeamDebuffs = true,
            description = "Radiant lamp beam healing allies 18% HP, cleansing debuffs, and restoring +14 EP."),
        WeaponActiveAbilityDef("wa_mystic_green", "mystic_green", "Briarwood Root Snare", 5, 3, 15, MoveStyle.MELEE, MoveRange.RANGED_COLUMN, 1.52f, 2,
            statusEffect = StatusEffectType.POISON, statusDuration = 3, teamHealPercent = 0.12f,
            description = "2-hit enchanted vine sweep afflicting a column with Poison (3t) and healing allies 12% HP."),
        WeaponActiveAbilityDef("wa_mystic_blue", "mystic_blue", "Mermaid Sanctuary Flow", 5, 3, 12, MoveStyle.SUPPORT, MoveRange.ALLY_ALL, 0f, 1,
            teamHealPercent = 0.20f, teamBarrierPercent = 0.14f, cleanseTeamDebuffs = true,
            description = "Mystic Mermaid hydro aura healing 20% HP, cleansing debuffs, and adding 14% Barrier."),

        WeaponActiveAbilityDef("wa_in_space_blue", "in_space_blue", "Astro Axe Overclock", 5, 3, 15, MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 1.62f, 2,
            statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2, teamEpBonus = 12,
            description = "2-hit Astro Axe breach breaking a lane's armor (2t) and feeding +12 EP to allies."),
        WeaponActiveAbilityDef("wa_in_space_red", "in_space_red", "Spiral Booster Lance", 5, 3, 15, MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 1.72f, 3,
            armorIgnorePct = 0.22f, statusEffect = StatusEffectType.BURN, statusDuration = 2,
            description = "3-hit boosted Spiral Saber drill piercing 22% DEF & searing a lane (Burn 2t)."),
        WeaponActiveAbilityDef("wa_in_space_black", "in_space_black", "Lunar Lance Bulwark", 5, 3, 14, MoveStyle.MELEE, MoveRange.MELEE_FRONT, 1.48f, 2,
            statusEffect = StatusEffectType.WEAKEN, statusDuration = 2, teamBarrierPercent = 0.16f, teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 2,
            description = "2-hit orbital halberd slam weakening frontline foes (2t) and granting 16% Barrier & DEF Up."),
        WeaponActiveAbilityDef("wa_in_space_silver", "in_space_silver", "Silverizer Mode Switch", 5, 3, 15, MoveStyle.RANGED, MoveRange.RANGED_ANY, 1.74f, 4,
            armorIgnorePct = 0.25f, enemyEpDrain = 15,
            description = "4-hit hybrid blade-to-blaster barrage ignoring 25% DEF and draining 15 EP."),

        WeaponActiveAbilityDef("wa_alien_white", "alien_white", "Aquitian Pure-Water Aura", 5, 3, 12, MoveStyle.SUPPORT, MoveRange.ALLY_ALL, 0f, 1,
            teamHealPercent = 0.16f, teamBuffStatus = StatusEffectType.SHIELD, teamBuffDuration = 2, cleanseTeamDebuffs = true,
            description = "Cleanses squad debuffs, heals 16% HP, and grants Aquitian Grid Shield (2t)."),
        WeaponActiveAbilityDef("wa_alien_red", "alien_red", "Shogun Scalding Draw", 5, 3, 15, MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 1.66f, 3,
            statusEffect = StatusEffectType.BURN, statusDuration = 2, armorIgnorePct = 0.18f,
            description = "3-hit thermal blade surge scorching a lane (Burn 2t, 18% Armor Ignore)."),
        WeaponActiveAbilityDef("wa_alien_blue", "alien_blue", "Hydro Matrix Jammer", 5, 3, 14, MoveStyle.RANGED, MoveRange.RANGED_COLUMN, 1.44f, 2,
            statusEffect = StatusEffectType.ENERGY_DISRUPTION, statusDuration = 2, enemyEpDrain = 18, teamEpBonus = 10,
            description = "Drains 18 EP across a column (Energy Disruption 2t) and transfers +10 EP to allies."),
        WeaponActiveAbilityDef("wa_alien_yellow", "alien_yellow", "Aquitar Prism Snipe", 5, 3, 15, MoveStyle.RANGED, MoveRange.RANGED_ANY, 1.68f, 3,
            statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2, armorIgnorePct = 0.22f,
            description = "3-hit focused prism beam cracking target armor (2t) with 22% Armor Ignore."),
        WeaponActiveAbilityDef("wa_alien_black", "alien_black", "Abyssal Fang Feint", 5, 3, 15, MoveStyle.MELEE, MoveRange.MELEE_FRONT, 1.70f, 4,
            statusEffect = StatusEffectType.POISON, statusDuration = 2, teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 2,
            description = "4-hit Aquitian Fist strike inflicting Poison (2t) and raising squad Evasion Up (2t)."),

        WeaponActiveAbilityDef("wa_jungle_purple", "jungle_purple", "Wolf Morpher Spirit Burst", 5, 3, 15, MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 1.74f, 4,
            armorIgnorePct = 0.24f, statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2,
            description = "4-hit Wolf Morpher blaster-claw blitz tearing through 24% DEF & breaking lane armor (2t)."),
        WeaponActiveAbilityDef("wa_zeo_gold", "zeo_gold", "Triforian Pyramid Pulse", 5, 3, 15, MoveStyle.RANGED, MoveRange.ALL_ENEMIES, 1.56f, 2,
            enemyEpDrain = 15, teamEpBonus = 14, teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 2,
            description = "2-hit golden pyramid shockwave siphoning 15 enemy EP, granting +14 team EP & ATK Up (2t)."),
        WeaponActiveAbilityDef("wa_zeo_auric", AuricConquerorRules.RANGER_ID, "Majin Saber Radiant Cleave", 5, 3, 15, MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 1.72f, 3,
            statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2, teamBarrierPercent = 0.16f, teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 2,
            description = "3-hit Sword of Auric heavy lane cleave fracturing armor (2t) while fortifying allies with 16% Barrier & DEF Up (2t)."),

        WeaponActiveAbilityDef("wa_turbo_red", "turbo_red", "Lightning Sword Nitro", 5, 3, 15, MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 1.68f, 3,
            statusEffect = StatusEffectType.BURN, statusDuration = 2, teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 2,
            description = "3-hit nitro-charged blade dash igniting a lane (2t) and boosting squad ATK Up (2t)."),
        WeaponActiveAbilityDef("wa_turbo_blue", "turbo_blue", "Hydraulic Rapid Drift", 5, 3, 15, MoveStyle.RANGED, MoveRange.RANGED_ROW, 1.58f, 3,
            statusEffect = StatusEffectType.ACCURACY_DOWN, statusDuration = 2, teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 2,
            description = "3-hit drifting blaster sweep lowering lane accuracy (2t) and granting squad Evasion Up (2t)."),
        WeaponActiveAbilityDef("wa_turbo_green", "turbo_green", "Thunder Cannon Fortify", 5, 3, 14, MoveStyle.RANGED, MoveRange.RANGED_COLUMN, 1.48f, 2,
            statusEffect = StatusEffectType.WEAKEN, statusDuration = 2, teamBarrierPercent = 0.16f,
            description = "2-hit heavy shell volley weakening an enemy column (2t) and raising a 16% Barrier."),
        WeaponActiveAbilityDef("wa_turbo_yellow", "turbo_yellow", "Star Charger Surge", 5, 3, 15, MoveStyle.MELEE, MoveRange.MELEE_FRONT, 1.70f, 3,
            statusEffect = StatusEffectType.STUN, statusDuration = 1, armorIgnorePct = 0.20f,
            description = "3-hit high-torque gauntlet slam piercing 20% DEF and stunning the frontline (1t)."),
        WeaponActiveAbilityDef("wa_turbo_pink", "turbo_pink", "Wind Fire Pinpoint", 5, 3, 15, MoveStyle.RANGED, MoveRange.RANGED_ANY, 1.64f, 3,
            statusEffect = StatusEffectType.ENERGY_DISRUPTION, statusDuration = 2, cleanseTeamDebuffs = true,
            description = "3-hit slipstream arrow strike disrupting target EP (2t) and cleansing squad debuffs."),
        WeaponActiveAbilityDef("wa_turbo_blue_centurion", "turbo_blue_centurion", "Centurion Law Matrix", 5, 3, 14, MoveStyle.RANGED, MoveRange.RANGED_COLUMN, 1.54f, 2,
            enemyEpDrain = 20, teamBarrierPercent = 0.15f, teamBuffStatus = StatusEffectType.SHIELD, teamBuffDuration = 2,
            description = "2-hit enforcement wave draining 20 column EP and granting allies 15% Barrier & Grid Shield (2t)."),
        WeaponActiveAbilityDef("wa_turtle_hermes", "ranger_turtle", "Hermes Aegis Deflection", 5, 3, 12, MoveStyle.SUPPORT, MoveRange.ALLY_ALL, 0f, 1,
            teamBarrierPercent = 0.22f, teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 2, cleanseTeamDebuffs = true,
            description = "Raises the sacred Hermes shield: grants 22% Barrier, DEF Up (2t), and cleanses squad debuffs."),
        WeaponActiveAbilityDef("wa_dairanger_red", "dairanger_red", "Dairen Rod Star Thrust", 5, 3, 14, MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 1.72f, 3,
            statusEffect = StatusEffectType.BURN, statusDuration = 2, armorIgnorePct = 0.22f,
            description = "3-hit crimson Dairen Rod thrust piercing 22% DEF and igniting targets with Burn (2t)."),
        WeaponActiveAbilityDef("wa_in_space_yellow", "in_space_yellow", "Star Slinger Hyper Volley", 5, 3, 15, MoveStyle.RANGED, MoveRange.RANGED_ROW, 1.66f, 3,
            statusEffect = StatusEffectType.ACCURACY_DOWN, statusDuration = 2, armorIgnorePct = 0.18f,
            description = "3-hit solar slingshot barrage piercing 18% DEF and blinding an enemy row (2t)."),
        WeaponActiveAbilityDef("wa_in_space_pink", "in_space_pink", "Satellite Stunner Pulse", 5, 3, 14, MoveStyle.RANGED, MoveRange.RANGED_COLUMN, 1.56f, 3,
            statusEffect = StatusEffectType.ENERGY_DISRUPTION, statusDuration = 2, cleanseTeamDebuffs = true,
            description = "3-hit orbital radar shockwave disrupting enemy EP (2t) while cleansing squad debuffs."),
        WeaponActiveAbilityDef("wa_lost_galaxy_green", "lost_galaxy_green", "Quasar Saber Condor Cleave", 5, 3, 15, MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 1.74f, 3,
            statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2, teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 2,
            description = "3-hit Quasar Saber gale shattering lane armor (2t) and empowering allies with ATK Up (2t)."),
        WeaponActiveAbilityDef("wa_lost_galaxy_phoenix", "lost_galaxy_phoenix", "Phoenix Quasar Wingflare", 5, 3, 15, MoveStyle.RANGED, MoveRange.RANGED_ROW, 1.76f, 3,
            statusEffect = StatusEffectType.BURN, statusDuration = 2, teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 2,
            description = "3-hit Phoenix Quasar flare scorching an enemy row (Burn 2t) and surging squad Evasion Up (2t)."),
        WeaponActiveAbilityDef("wa_ranger_titanium", "ranger_titanium", "Titanium Laser Solar Blitz", 5, 3, 15, MoveStyle.RANGED, MoveRange.RANGED_ROW, 1.75f, 3,
            statusEffect = StatusEffectType.BURN, statusDuration = 2, armorIgnorePct = 0.22f,
            description = "3-hit Titanium Laser solar sweep piercing 22% DEF and scorching an enemy row with Burn (2t)."),
        WeaponActiveAbilityDef("wa_time_force_pink", "time_force_pink", "Chrono Sabers: Dual Clock Slash", 5, 3, 14, MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 1.74f, 3,
            statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2, teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 2, armorIgnorePct = 0.20f,
            description = "3-hit twin Chrono Saber cross-cut piercing 20% DEF, breaking lane armor (2t), and lifting squad Evasion Up (2t)."),
        WeaponActiveAbilityDef("wa_ranger_phantom", "ranger_phantom", "Turbo Navigator Lock-On", 5, 3, 15, MoveStyle.RANGED, MoveRange.RANGED_ROW, 1.78f, 3,
            statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2, armorIgnorePct = 0.24f,
            description = "Locks enemy signatures with the Turbo Navigator scanner and unleashes a 3-hit piercing burst fracturing row armor (2t)."),
        WeaponActiveAbilityDef("wa_lost_galaxy_magna_defender", AuricConquerorRules.MAGNA_DEFENDER_RANGER_ID, "Magna Blaster: Saber Rend", 5, 3, 15, MoveStyle.MELEE, MoveRange.MELEE_PIERCE, 1.78f, 3,
            statusEffect = StatusEffectType.ARMOR_BREAK, statusDuration = 2, armorIgnorePct = 0.24f,
            description = "3-hit transforming Magna Blaster Sword Mode cleave piercing 24% DEF and shattering lane armor (2t)."),
    ).associateBy { it.rangerId }

    private fun defaultWeaponAbility(rangerId: String): WeaponActiveAbilityDef =
        WeaponActiveAbilityDef(
            id = "wa_$rangerId",
            rangerId = rangerId,
            name = "Signature Weapon Surge",
            style = MoveStyle.RANGED,
            range = MoveRange.RANGED_ANY,
            multiplier = 1.55f,
            hitCount = 2,
            statusEffect = StatusEffectType.ARMOR_BREAK,
            statusDuration = 2,
            description = "2-hit signature armament surge fracturing enemy armor (2t).",
        )

    // ---------- 4 SELECTABLE CORE MOVE ENHANCEMENTS PER RANGER (Lv. 10, 20, 30, 40) ----------
    private val enhancementsByRanger: Map<String, List<WeaponMoveEnhancementDef>> by lazy {
        SignatureWeaponCatalog.allWeapons.associate { weapon ->
            weapon.rangerId to buildEnhancementsFor(weapon.rangerId)
        }
    }

    private fun buildEnhancementsFor(rangerId: String): List<WeaponMoveEnhancementDef> {
        val weapon = SignatureWeaponCatalog.weaponFor(rangerId)
        val moves = RangerMoveCatalog.movesFor(rangerId)
        val m0 = moves.getOrNull(0)
        val m1 = moves.getOrNull(1)
        val m2 = moves.getOrNull(2)
        val archetype = ArchetypeCatalog.profileForRanger(rangerId).primary

        val enh0 = WeaponMoveEnhancementDef(
            id = "enh_${rangerId}_10",
            rangerId = rangerId,
            targetMoveSlot = 0,
            unlockWeaponLevel = 10,
            title = "${weapon.name}: Kinetic Calibrator",
            summary = "Enhances ${m0?.name ?: "Core Move 1"}: +22% dmg, +6 EP gain & +8% Crit.",
            multiplierBonus = 0.22f,
            epGainBonus = 6,
            extraCritPct = 8,
            extraUltEnergy = 2,
        )
        val enh1 = if (m1?.isSupport == true) {
            WeaponMoveEnhancementDef(
                id = "enh_${rangerId}_20",
                rangerId = rangerId,
                targetMoveSlot = 1,
                unlockWeaponLevel = 20,
                title = "${weapon.name}: Sanctuary Amplifier",
                summary = "Enhances ${m1.name}: +8% Squad Heal, +8% Barrier & +8 Team EP.",
                extraTeamHealPct = 0.08f,
                extraTeamBarrierPct = 0.08f,
                extraTeamEpBonus = 8,
                addsCleanse = true,
                extraUltEnergy = 3,
            )
        } else {
            WeaponMoveEnhancementDef(
                id = "enh_${rangerId}_20",
                rangerId = rangerId,
                targetMoveSlot = 1,
                unlockWeaponLevel = 20,
                title = "${weapon.name}: Precision Overbore",
                summary = "Enhances ${m1?.name ?: "Core Move 2"}: +28% dmg, +1 Hit & +15% Armor Ignore.",
                multiplierBonus = 0.28f,
                extraHits = 1,
                extraArmorIgnorePct = 0.15f,
                extraUltEnergy = 3,
            )
        }
        val enh2 = WeaponMoveEnhancementDef(
            id = "enh_${rangerId}_30",
            rangerId = rangerId,
            targetMoveSlot = 2,
            unlockWeaponLevel = 30,
            title = "${weapon.name}: Grid Harmonic Efficiency",
            summary = "Enhances ${m2?.name ?: "Grid Power"}: -8 EP cost, +10% Crit & +4 Ult Energy.",
            epCostDelta = -8,
            extraCritPct = 10,
            extraUltEnergy = 4,
            extraTeamEpBonus = if (archetype == CombatArchetype.CONDUIT) 8 else 0,
        )
        val enh3 = when (archetype) {
            CombatArchetype.VANGUARD -> WeaponMoveEnhancementDef(
                id = "enh_${rangerId}_40",
                rangerId = rangerId,
                targetMoveSlot = 2,
                unlockWeaponLevel = 40,
                title = "${weapon.name}: Bastion Overdrive",
                summary = "Enhances ${m2?.name ?: "Grid Power"}: +35% dmg, +10% Squad Barrier & Cleanse.",
                multiplierBonus = 0.35f,
                extraTeamBarrierPct = 0.10f,
                addsCleanse = true,
                extraUltEnergy = 4,
            )
            CombatArchetype.CONDUIT -> WeaponMoveEnhancementDef(
                id = "enh_${rangerId}_40",
                rangerId = rangerId,
                targetMoveSlot = 2,
                unlockWeaponLevel = 40,
                title = "${weapon.name}: Morphin Conduit Apex",
                summary = "Enhances ${m2?.name ?: "Grid Power"}: +38% dmg, +10% Team Heal & +10 Team EP.",
                multiplierBonus = 0.38f,
                extraTeamHealPct = 0.10f,
                extraTeamEpBonus = 10,
                extraUltEnergy = 4,
            )
            CombatArchetype.MARKSMAN -> WeaponMoveEnhancementDef(
                id = "enh_${rangerId}_40",
                rangerId = rangerId,
                targetMoveSlot = 2,
                unlockWeaponLevel = 40,
                title = "${weapon.name}: Deadeye Rail Core",
                summary = "Enhances ${m2?.name ?: "Grid Power"}: +42% dmg, +20% Armor Ignore & +12% Crit.",
                multiplierBonus = 0.42f,
                extraArmorIgnorePct = 0.20f,
                extraCritPct = 12,
                extraUltEnergy = 4,
            )
            CombatArchetype.INFILTRATOR -> WeaponMoveEnhancementDef(
                id = "enh_${rangerId}_40",
                rangerId = rangerId,
                targetMoveSlot = 2,
                unlockWeaponLevel = 40,
                title = "${weapon.name}: Phantom Tempo Edge",
                summary = "Enhances ${m2?.name ?: "Grid Power"}: +36% dmg, +2 Hits & +15% Crit.",
                multiplierBonus = 0.36f,
                extraHits = 2,
                extraCritPct = 15,
                extraUltEnergy = 4,
            )
            CombatArchetype.SENTINEL -> WeaponMoveEnhancementDef(
                id = "enh_${rangerId}_40",
                rangerId = rangerId,
                targetMoveSlot = 2,
                unlockWeaponLevel = 40,
                title = "${weapon.name}: Aegis Fortress Core",
                summary = "Enhances ${m2?.name ?: "Grid Power"}: +30% dmg, +14% Squad Barrier & Cleanse.",
                multiplierBonus = 0.30f,
                extraTeamBarrierPct = 0.14f,
                addsCleanse = true,
                extraUltEnergy = 4,
            )
            CombatArchetype.ENGINEER -> WeaponMoveEnhancementDef(
                id = "enh_${rangerId}_40",
                rangerId = rangerId,
                targetMoveSlot = 2,
                unlockWeaponLevel = 40,
                title = "${weapon.name}: Grid Tech Overclock",
                summary = "Enhances ${m2?.name ?: "Grid Power"}: +32% dmg, +12 Team EP & +10% Squad Barrier.",
                multiplierBonus = 0.32f,
                extraTeamEpBonus = 12,
                extraTeamBarrierPct = 0.10f,
                extraUltEnergy = 4,
            )
        }
        return listOf(enh0, enh1, enh2, enh3)
    }

    // ---------- 39 UNIQUE LEVEL 50 RANGER ULTIMATE ATTACKS ----------
    private val ultimatesByRanger: Map<String, RangerUltimateDef> = listOf(
        // MMPR (6)
        RangerUltimateDef("ult_mmpr_red", "mmpr_red", "Tyranno Sovereign Execution",
            "BY THE POWER OF THE TYRANNOSAURUS!", UltimateRole.FINISHER, UltimateCinematicStyle.CRIMSON_SLASH_NOVA,
            MoveRange.ALL_ENEMIES, 3.25f, 5, StatusEffectType.ARMOR_BREAK, 3, teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 3,
            armorIgnorePct = 0.30f, primaryColor = RangerCrimson, secondaryColor = MorphinGold,
            description = "Unleashes a 5-hit Power Sword crimson supernova ignoring 30% DEF, shattering all armor (3t), and empowering the squad with ATK Up (3t)."),
        RangerUltimateDef("ult_mmpr_green", "mmpr_green", "Dragonzord Symphony Finale",
            "THE DRAGON SHIELD NEVER FALLS!", UltimateRole.STATUS_CATACLYSM, UltimateCinematicStyle.EMERALD_DRAGON_STORM,
            MoveRange.ALL_ENEMIES, 3.15f, 4, StatusEffectType.STUN, 1, teamBarrierPercent = 0.24f,
            armorIgnorePct = 0.25f, primaryColor = DragonEmerald, secondaryColor = MorphinGold,
            description = "Channels Dragon Dagger resonance into a 4-hit emerald dragon storm stunning all foes (1t) and fortifying the squad with a 24% Dragon Barrier."),
        RangerUltimateDef("ult_mmpr_blue", "mmpr_blue", "Tricera Morphin Aegis Protocol",
            "GRID SYNCHRONIZATION AT 100%!", UltimateRole.SANCTUARY, UltimateCinematicStyle.TIDAL_SANCTUARY_WAVE,
            MoveRange.ALL_ENEMIES, 2.35f, 3, StatusEffectType.ENERGY_DISRUPTION, 3, teamHealPercent = 0.26f, teamBarrierPercent = 0.26f,
            teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 3, teamEpRestore = 35, cleanseTeamDebuffs = true,
            primaryColor = RangerBlue, secondaryColor = CyberCyan,
            description = "Deploys Billy's master Morphin Grid shield: heals 26% HP, adds 26% Barrier, cleanses all debuffs, restores +35 EP, and disrupts all enemies."),
        RangerUltimateDef("ult_mmpr_ninjor", "mmpr_ninjor", "Temple of Power Cataclysm",
            "WITNESS THE ANCIENT NINJA COIN!", UltimateRole.FINISHER, UltimateCinematicStyle.TEMPEST_CYCLONE_CLEAVE,
            MoveRange.ALL_ENEMIES, 3.35f, 6, StatusEffectType.ARMOR_BREAK, 3, armorIgnorePct = 0.35f,
            primaryColor = CyberCyan, secondaryColor = MorphinGold,
            description = "6-hit Battle Mode katana hurricane ignoring 35% DEF and cleaving the entire enemy formation."),
        RangerUltimateDef("ult_mmpr_white", "mmpr_white", "White Tiger Sovereign Ascent",
            "WHITE LIGHT, PURIFY THE GRID!", UltimateRole.TACTICAL_SURGE, UltimateCinematicStyle.SOLAR_BEAM_ASCENSION,
            MoveRange.ALL_ENEMIES, 2.85f, 4, StatusEffectType.WEAKEN, 3, teamHealPercent = 0.18f, teamBarrierPercent = 0.20f,
            teamBuffStatus = StatusEffectType.SHIELD, teamBuffDuration = 3, cleanseTeamDebuffs = true,
            primaryColor = Color(0xFFF8FAFC), secondaryColor = MorphinGold,
            description = "4-hit Saba White Light ascension weakening all enemies (3t), cleansing squad debuffs, healing 18% HP, and raising Grid Shield + 20% Barrier."),
        RangerUltimateDef("ult_mmpr_pink", "mmpr_pink", "Ptera Horizon Starfall",
            "BULLSEYE FROM THE STRATOSPHERE!", UltimateRole.BATTLEFIELD_CONTROL, UltimateCinematicStyle.SOLAR_BEAM_ASCENSION,
            MoveRange.ALL_ENEMIES, 3.05f, 5, StatusEffectType.ACCURACY_DOWN, 3, teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 3,
            armorIgnorePct = 0.28f, critBonusPct = 30, primaryColor = Color(0xFFEC4899), secondaryColor = MorphinGold,
            description = "5-hit orbital Power Bow volley ignoring 28% DEF (+30% Crit), blinding all enemies (3t), and granting squad Evasion Up (3t)."),

        // DINO THUNDER (4)
        RangerUltimateDef("ult_dino_red", "dino_red", "Tyranno Sovereign Supernova",
            "DINO THUNDER, MAXIMUM OVERDRIVE!", UltimateRole.FINISHER, UltimateCinematicStyle.CRIMSON_SLASH_NOVA,
            MoveRange.ALL_ENEMIES, 3.30f, 5, StatusEffectType.BURN, 3, armorIgnorePct = 0.30f,
            primaryColor = Color(0xFFD90429), secondaryColor = MorphinGold,
            description = "5-hit Tyranno Staff magma eruption ignoring 30% DEF and igniting every foe with intense Burn (3t)."),
        RangerUltimateDef("ult_dino_black", "dino_black", "Brachio Prime Sanctuary",
            "THE ANCIENT GRID STANDS UNBROKEN!", UltimateRole.SANCTUARY, UltimateCinematicStyle.EMERALD_DRAGON_STORM,
            MoveRange.ALL_ENEMIES, 2.45f, 3, StatusEffectType.WEAKEN, 3, teamHealPercent = 0.28f, teamBarrierPercent = 0.25f,
            teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 3, cleanseTeamDebuffs = true,
            primaryColor = Color(0xFF1E293B), secondaryColor = MorphinGold,
            description = "Brachio Staff elemental convergence healing all allies 28% HP, adding 25% Barrier, cleansing debuffs, and weakening all enemies (3t)."),
        RangerUltimateDef("ult_dino_yellow", "dino_yellow", "Ptera Supersonic Resonance",
            "SHATTER THE SOUND BARRIER!", UltimateRole.BATTLEFIELD_CONTROL, UltimateCinematicStyle.TEMPEST_CYCLONE_CLEAVE,
            MoveRange.ALL_ENEMIES, 2.85f, 5, StatusEffectType.STUN, 1, enemyEpDrain = 35, teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 3,
            primaryColor = RangerYellow, secondaryColor = CyberCyan,
            description = "5-hit supersonic scream shattering enemy focus: Stuns (1t), drains 35 EP from all foes, and grants squad Evasion Up (3t)."),
        RangerUltimateDef("ult_dino_white", "dino_white", "Super Drago Phantom Barrage",
            "NO ESCAPE FROM THE DRAGO SWORD!", UltimateRole.FINISHER, UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION,
            MoveRange.ALL_ENEMIES, 3.35f, 6, StatusEffectType.ARMOR_BREAK, 3, armorIgnorePct = 0.35f, critBonusPct = 35,
            primaryColor = Color(0xFFF1F5F9), secondaryColor = RangerCrimson,
            description = "6-hit Super Dino Mode laser-quill storm ignoring 35% DEF (+35% Crit) and shattering all enemy armor (3t)."),

        // S.P.D. (4)
        RangerUltimateDef("ult_spd_red", "spd_red", "S.W.A.T. Delta Enforcer Judgment",
            "S.P.D. EMERGENCY — JUDGMENT DELIVERED!", UltimateRole.BATTLEFIELD_CONTROL, UltimateCinematicStyle.CYBER_JUDGMENT_LOCK,
            MoveRange.ALL_ENEMIES, 3.05f, 6, StatusEffectType.ARMOR_BREAK, 3, enemyEpDrain = 30,
            primaryColor = Color(0xFFEF233C), secondaryColor = CyberCyan,
            description = "6-hit S.W.A.T. Mode plasma lock-on draining 30 enemy EP and breaking armor across the entire enemy grid (3t)."),
        RangerUltimateDef("ult_spd_shadow", "spd_shadow", "Sirian Hundred-Blade Verdict",
            "GUILTY — CONTAINMENT INITIATED!", UltimateRole.FINISHER, UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION,
            MoveRange.ALL_ENEMIES, 3.40f, 6, StatusEffectType.STUN, 1, armorIgnorePct = 0.36f, critBonusPct = 30,
            primaryColor = CyberCyan, secondaryColor = ShadowViolet,
            description = "6-hit Shadow Saber judgment flash ignoring 36% DEF (+30% Crit) and stunning surviving enemies (1t)."),
        RangerUltimateDef("ult_spd_blue", "spd_blue", "Omega Hardlight Citadel",
            "BREACH DENIED — HOLD THE LINE!", UltimateRole.SANCTUARY, UltimateCinematicStyle.CYBER_JUDGMENT_LOCK,
            MoveRange.ALL_ENEMIES, 2.40f, 3, StatusEffectType.WEAKEN, 3, teamBarrierPercent = 0.32f,
            teamBuffStatus = StatusEffectType.SHIELD, teamBuffDuration = 3, enemyEpDrain = 25, cleanseTeamDebuffs = true,
            primaryColor = RangerBlue, secondaryColor = CyberCyan,
            description = "Raises an impenetrable hardlight citadel: 32% Squad Barrier, Grid Shield (3t), Cleanse, and drains 25 EP from all weakened foes."),
        RangerUltimateDef("ult_spd_green", "spd_green", "Psychometric Grid Singularity",
            "I SEE EVERY MOVE BEFORE YOU MAKE IT!", UltimateRole.TACTICAL_SURGE, UltimateCinematicStyle.CYBER_JUDGMENT_LOCK,
            MoveRange.ALL_ENEMIES, 2.65f, 4, StatusEffectType.ENERGY_DISRUPTION, 3, teamHealPercent = 0.22f,
            teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 3, teamEpRestore = 40, cleanseTeamDebuffs = true,
            primaryColor = DragonEmerald, secondaryColor = CyberCyan,
            description = "4-hit aura pulse disrupting all foes (3t), healing allies 22% HP, cleansing debuffs, granting ATK Up (3t) & +40 Team EP."),

        // NINJA STORM (6)
        RangerUltimateDef("ult_ninja_red", "ninja_red", "Wind Hawk Hurricane Finale",
            "POWER OF AIR — WIND RANGER FORM!", UltimateRole.FINISHER, UltimateCinematicStyle.TEMPEST_CYCLONE_CLEAVE,
            MoveRange.ALL_ENEMIES, 3.20f, 5, StatusEffectType.ARMOR_BREAK, 3, teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 3,
            armorIgnorePct = 0.25f, primaryColor = Color(0xFFE53935), secondaryColor = MorphinGold,
            description = "5-hit Wind Hawk aerial hurricane ignoring 25% DEF, shattering enemy armor (3t), and wrapping allies in Wind Evasion Up (3t)."),
        RangerUltimateDef("ult_ninja_blue", "ninja_blue", "Dolphin Tsunami Resonance",
            "POWER OF WATER — RIDE THE WAVE!", UltimateRole.SANCTUARY, UltimateCinematicStyle.TIDAL_SANCTUARY_WAVE,
            MoveRange.ALL_ENEMIES, 2.48f, 4, StatusEffectType.ACCURACY_DOWN, 3, teamHealPercent = 0.26f, teamBarrierPercent = 0.22f,
            teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 3, teamEpRestore = 30, cleanseTeamDebuffs = true,
            primaryColor = Color(0xFF0EA5E9), secondaryColor = CyberCyan,
            description = "4-hit Sonic Fin tidal wave blinding all enemies (3t) while healing allies 26% HP, cleansing debuffs, and granting +30 EP & 22% Barrier."),
        RangerUltimateDef("ult_ninja_crimson", "ninja_crimson", "Crimson Insectizord Cataclysm",
            "CRIMSON THUNDER — FULL VOLTAGE!", UltimateRole.FINISHER, UltimateCinematicStyle.CRIMSON_SLASH_NOVA,
            MoveRange.ALL_ENEMIES, 3.32f, 5, StatusEffectType.BURN, 3, teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 3,
            armorIgnorePct = 0.30f, critBonusPct = 24, primaryColor = Color(0xFF991B1B), secondaryColor = MorphinGold,
            description = "5-hit Crimson Thunder Beetle horn detonation ignoring 30% DEF (+24% Crit), scorching all foes (Burn 3t), and surging squad ATK Up (3t)."),
        RangerUltimateDef("ult_ninja_navy", "ninja_navy", "Navy Stag Megavolt Cataclysm",
            "FEEL THE WRATH OF THE THUNDER ACADEMY!", UltimateRole.STATUS_CATACLYSM, UltimateCinematicStyle.CYBER_JUDGMENT_LOCK,
            MoveRange.ALL_ENEMIES, 3.10f, 4, StatusEffectType.STUN, 1, enemyEpDrain = 30, armorIgnorePct = 0.22f,
            primaryColor = Color(0xFF2979FF), secondaryColor = MorphinGold,
            description = "4-hit megavolt stag lightning storm draining 30 EP, ignoring 22% DEF, and stunning all foes (1t)."),
        RangerUltimateDef("ult_ninja_yellow", "ninja_yellow", "Tectonic Lion Colossus",
            "SHAKE THE FOUNDATIONS OF EARTH!", UltimateRole.TACTICAL_SURGE, UltimateCinematicStyle.CRIMSON_SLASH_NOVA,
            MoveRange.ALL_ENEMIES, 2.90f, 3, StatusEffectType.ARMOR_BREAK, 3, teamBarrierPercent = 0.24f,
            teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 3,
            primaryColor = RangerYellow, secondaryColor = MorphinGold,
            description = "3-hit seismic Lion Hammer cataclysm breaking all enemy armor (3t) and granting 24% Barrier + DEF Up (3t)."),
        RangerUltimateDef("ult_ninja_green", "ninja_green", "Samurai Storm Tempest Finale",
            "SAMURAI STORM — MAXIMUM TEMPO!", UltimateRole.FINISHER, UltimateCinematicStyle.TEMPEST_CYCLONE_CLEAVE,
            MoveRange.ALL_ENEMIES, 3.25f, 6, StatusEffectType.ENERGY_DISRUPTION, 3, teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 3,
            critBonusPct = 28, primaryColor = DragonEmerald, secondaryColor = MorphinGold,
            description = "6-hit Green Samurai cyclone (+28% Crit) disrupting all enemy EP (3t) and buffing squad ATK Up (3t)."),

        // MYSTIC FORCE (4)
        RangerUltimateDef("ult_mystic_red", "mystic_red", "Red Dragon Fire Ranger Ascension",
            "BELIEVE IN MAGIC — BURN BRIGHT!", UltimateRole.FINISHER, UltimateCinematicStyle.ARCANE_PHOENIX_SIGIL,
            MoveRange.ALL_ENEMIES, 3.30f, 5, StatusEffectType.BURN, 3, teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 3,
            armorIgnorePct = 0.26f, primaryColor = Color(0xFFE5383B), secondaryColor = MorphinGold,
            description = "5-hit Red Dragon Fire magic eruption ignoring 26% DEF, scorching all foes (Burn 3t) and granting squad ATK Up (3t)."),
        RangerUltimateDef("ult_mystic_gold", "mystic_gold", "Solaris Astral Eclipse",
            "BY THE SUN OF BRIARWOOD, RISE!", UltimateRole.SANCTUARY, UltimateCinematicStyle.ARCANE_PHOENIX_SIGIL,
            MoveRange.ALL_ENEMIES, 2.55f, 3, StatusEffectType.SLEEP, 2, teamHealPercent = 0.30f, teamBarrierPercent = 0.22f,
            teamEpRestore = 30, cleanseTeamDebuffs = true, primaryColor = MorphinGold, secondaryColor = CyberCyan,
            description = "Radiant Solaris spell lulling foes to Sleep (2t), healing the squad 30% HP, adding 22% Barrier, cleansing debuffs & +30 EP."),
        RangerUltimateDef("ult_mystic_green", "mystic_green", "World-Tree Briarwood Awakening",
            "THE FOREST RECLAIMS THE BATTLEFIELD!", UltimateRole.STATUS_CATACLYSM, UltimateCinematicStyle.ARCANE_PHOENIX_SIGIL,
            MoveRange.ALL_ENEMIES, 2.85f, 4, StatusEffectType.POISON, 3, teamHealPercent = 0.24f, teamBarrierPercent = 0.18f,
            primaryColor = DragonEmerald, secondaryColor = MorphinGold,
            description = "4-hit ancient forest surge inflicting severe Poison (3t) on all enemies while healing allies 24% HP & raising 18% Barrier."),
        RangerUltimateDef("ult_mystic_blue", "mystic_blue", "Mystic Mermaid Ocean Sanctuary",
            "TIDES OF BRIARWOOD, RESTORE US!", UltimateRole.SANCTUARY, UltimateCinematicStyle.TIDAL_SANCTUARY_WAVE,
            MoveRange.ALL_ENEMIES, 2.40f, 4, StatusEffectType.ACCURACY_DOWN, 3, teamHealPercent = 0.34f, teamBarrierPercent = 0.22f,
            teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 3, teamEpRestore = 28, cleanseTeamDebuffs = true,
            primaryColor = RangerBlue, secondaryColor = CyberCyan,
            description = "4-hit Mystic Mermaid ocean sanctuary healing 34% HP, cleansing all debuffs, adding 22% Barrier, DEF Up (3t), +28 EP & blinding foes."),

        // IN SPACE (4)
        RangerUltimateDef("ult_in_space_blue", "in_space_blue", "Astro Megaship Orbital Cannon",
            "ORBITAL COORDINATES LOCKED — FIRE!", UltimateRole.BATTLEFIELD_CONTROL, UltimateCinematicStyle.ORBITAL_STARLIGHT_STRIKE,
            MoveRange.ALL_ENEMIES, 2.95f, 4, StatusEffectType.STUN, 1, teamEpRestore = 30, enemyEpDrain = 25,
            primaryColor = RangerBlue, secondaryColor = CyberCyan,
            description = "4-hit Astro Megaship beam bombardment stunning enemies (1t), draining 25 enemy EP, and restoring +30 EP to allies."),
        RangerUltimateDef("ult_in_space_red", "in_space_red", "Red Space Starlight Nova",
            "SPIRAL BOOSTER — ENGAGE!", UltimateRole.FINISHER, UltimateCinematicStyle.ORBITAL_STARLIGHT_STRIKE,
            MoveRange.ALL_ENEMIES, 3.35f, 5, StatusEffectType.BURN, 3, armorIgnorePct = 0.32f, critBonusPct = 28,
            primaryColor = RangerCrimson, secondaryColor = CyberCyan,
            description = "5-hit Spiral Saber orbital dive ignoring 32% DEF (+28% Crit) and igniting the entire battlefield (Burn 3t)."),
        RangerUltimateDef("ult_in_space_black", "in_space_black", "Lunar Eclipse Bastion",
            "NOT ONE STEP PAST THIS LINE!", UltimateRole.SANCTUARY, UltimateCinematicStyle.ORBITAL_STARLIGHT_STRIKE,
            MoveRange.ALL_ENEMIES, 2.60f, 3, StatusEffectType.WEAKEN, 3, teamBarrierPercent = 0.30f,
            teamBuffStatus = StatusEffectType.SHIELD, teamBuffDuration = 3, cleanseTeamDebuffs = true,
            primaryColor = Color(0xFF334155), secondaryColor = MorphinGold,
            description = "3-hit Lunar Lance eclipse weakening all foes (3t), cleansing squad debuffs, and granting 30% Barrier + Grid Shield (3t)."),
        RangerUltimateDef("ult_in_space_silver", "in_space_silver", "Super Silverizer Starburst",
            "KO-35 HYPER-DRIVE ENGAGED!", UltimateRole.FINISHER, UltimateCinematicStyle.ORBITAL_STARLIGHT_STRIKE,
            MoveRange.ALL_ENEMIES, 3.32f, 6, StatusEffectType.ENERGY_DISRUPTION, 3, armorIgnorePct = 0.30f, critBonusPct = 32,
            primaryColor = Color(0xFFE2E8F0), secondaryColor = CyberCyan,
            description = "6-hit Super Silverizer overdrive ignoring 30% DEF (+32% Crit) and disrupting all enemy EP conduits (3t)."),

        // ALIEN RANGERS OF AQUITAR (5)
        RangerUltimateDef("ult_alien_white", "alien_white", "Aquitar Sovereign Maelstrom",
            "PURE WATERS OF AQUITAR, UNITE!", UltimateRole.SANCTUARY, UltimateCinematicStyle.TIDAL_SANCTUARY_WAVE,
            MoveRange.ALL_ENEMIES, 2.55f, 4, StatusEffectType.WEAKEN, 3, teamHealPercent = 0.28f, teamBarrierPercent = 0.22f,
            teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 3, cleanseTeamDebuffs = true,
            primaryColor = Color(0xFFF8FAFC), secondaryColor = CyberCyan,
            description = "4-hit Aquitian sovereign wave healing 28% HP, cleansing debuffs, raising 22% Barrier + ATK Up (3t), and weakening all foes."),
        RangerUltimateDef("ult_alien_red", "alien_red", "Shogun Thermal Cataclysm",
            "IGNITE THE HYDRO-SHOGUN BLADE!", UltimateRole.FINISHER, UltimateCinematicStyle.CRIMSON_SLASH_NOVA,
            MoveRange.ALL_ENEMIES, 3.22f, 5, StatusEffectType.BURN, 3, armorIgnorePct = 0.28f,
            primaryColor = RangerCrimson, secondaryColor = CyberCyan,
            description = "5-hit superheated Shogun blade barrage ignoring 28% DEF and inflicting intense Burn (3t)."),
        RangerUltimateDef("ult_alien_blue", "alien_blue", "Aquitar Zero-Current Lockdown",
            "ALL HOSTILE FREQUENCIES NEUTRALIZED!", UltimateRole.BATTLEFIELD_CONTROL, UltimateCinematicStyle.TIDAL_SANCTUARY_WAVE,
            MoveRange.ALL_ENEMIES, 2.70f, 4, StatusEffectType.ENERGY_DISRUPTION, 3, enemyEpDrain = 35, teamEpRestore = 32,
            primaryColor = RangerBlue, secondaryColor = CyberCyan,
            description = "4-hit hydro-static lock draining 35 enemy EP, inflicting Energy Disruption (3t), and feeding +32 EP to allies."),
        RangerUltimateDef("ult_alien_yellow", "alien_yellow", "Aquitian Solar Refraction",
            "PRECISION LIGHT — ZERO MARGIN!", UltimateRole.FINISHER, UltimateCinematicStyle.SOLAR_BEAM_ASCENSION,
            MoveRange.ALL_ENEMIES, 3.18f, 5, StatusEffectType.ARMOR_BREAK, 3, armorIgnorePct = 0.32f, critBonusPct = 30,
            primaryColor = RangerYellow, secondaryColor = CyberCyan,
            description = "5-hit refracted prism beams ignoring 32% DEF (+30% Crit) and shattering all enemy armor (3t)."),
        RangerUltimateDef("ult_alien_black", "alien_black", "Abyssal Trench Execution",
            "STRIKE FROM THE SILENT DEPTHS!", UltimateRole.STATUS_CATACLYSM, UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION,
            MoveRange.ALL_ENEMIES, 3.16f, 6, StatusEffectType.POISON, 3, teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 3,
            critBonusPct = 28, primaryColor = Color(0xFF1E293B), secondaryColor = CyberCyan,
            description = "6-hit abyssal shinobi ambush (+28% Crit) afflicting all foes with Poison (3t) and cloaking allies in Evasion Up (3t)."),

        // BATTLE TOWER EXCLUSIVES (2)
        RangerUltimateDef("ult_jungle_purple", "jungle_purple", "Master Wolf Spirit Unleashed",
            "FEEL THE SPIRIT OF THE WOLF!", UltimateRole.FINISHER, UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION,
            MoveRange.ALL_ENEMIES, 3.38f, 6, StatusEffectType.ARMOR_BREAK, 3, teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 3,
            armorIgnorePct = 0.34f, critBonusPct = 32, primaryColor = ShadowViolet, secondaryColor = MorphinGold,
            description = "6-hit Pai Zhuq Master Wolf spirit frenzy ignoring 34% DEF (+32% Crit), breaking all armor (3t) & granting squad ATK Up (3t)."),
        RangerUltimateDef("ult_zeo_gold", "zeo_gold", "Zeo Golden Pyramid Ascension",
            "STRONGER THAN BEFORE — GOLD RUSH!", UltimateRole.TACTICAL_SURGE, UltimateCinematicStyle.SOLAR_BEAM_ASCENSION,
            MoveRange.ALL_ENEMIES, 3.24f, 5, StatusEffectType.ARMOR_BREAK, 3, teamBarrierPercent = 0.24f,
            teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 3, teamEpRestore = 28, enemyEpDrain = 25,
            primaryColor = MorphinGold, secondaryColor = Color(0xFF1E293B),
            description = "5-hit Triforian Golden Power Staff cataclysm draining 25 enemy EP, breaking armor (3t), granting 24% Barrier, ATK Up (3t) & +28 EP."),
        RangerUltimateDef("ult_zeo_auric", AuricConquerorRules.RANGER_ID, "Key of Auric: Conqueror's Judgment",
            "I AM AURIC THE CONQUEROR — FACE JUSTICE!", UltimateRole.FINISHER, UltimateCinematicStyle.SOLAR_BEAM_ASCENSION,
            MoveRange.ALL_ENEMIES, 3.30f, 5, StatusEffectType.ARMOR_BREAK, 3, teamBarrierPercent = 0.26f,
            teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 3, armorIgnorePct = 0.26f,
            primaryColor = Color(0xFF1D4ED8), secondaryColor = MorphinGold,
            description = "5-hit ancient Sword of Auric judgment ignoring 26% DEF, shattering all armor (3t), and fortifying allies with 26% Barrier & DEF Up (3t)."),

        // POWER RANGERS TURBO (6)
        RangerUltimateDef("ult_turbo_red", "turbo_red", "Shift Into Maximum Overdrive",
            "SHIFT INTO TURBO — FULL THROTTLE!", UltimateRole.FINISHER, UltimateCinematicStyle.TURBO_REDLINE_BLITZ,
            MoveRange.ALL_ENEMIES, 3.26f, 5, StatusEffectType.BURN, 3, teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 3,
            armorIgnorePct = 0.28f, primaryColor = Color(0xFFE11D48), secondaryColor = MorphinGold,
            description = "5-hit Turbo Lightning Sword blitz ignoring 28% DEF, igniting all foes (Burn 3t) and empowering squad ATK Up (3t)."),
        RangerUltimateDef("ult_turbo_blue", "turbo_blue", "Mountain Blaster Hyper-Drift",
            "TOO FAST TO CATCH!", UltimateRole.BATTLEFIELD_CONTROL, UltimateCinematicStyle.TURBO_REDLINE_BLITZ,
            MoveRange.ALL_ENEMIES, 2.98f, 5, StatusEffectType.STUN, 1, teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 3,
            primaryColor = Color(0xFF2563EB), secondaryColor = CyberCyan,
            description = "5-hit high-speed drift barrage stunning enemies (1t) and lifting the entire squad with Evasion Up (3t)."),
        RangerUltimateDef("ult_turbo_green", "turbo_green", "Desert Thunder Citadel Barrage",
            "LOCKED, LOADED, AND FORTIFIED!", UltimateRole.TACTICAL_SURGE, UltimateCinematicStyle.TURBO_REDLINE_BLITZ,
            MoveRange.ALL_ENEMIES, 2.86f, 4, StatusEffectType.WEAKEN, 3, teamBarrierPercent = 0.28f,
            teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 3,
            primaryColor = Color(0xFF16A34A), secondaryColor = MorphinGold,
            description = "4-hit Thunder Cannon saturation strike weakening all foes (3t) while raising 28% Barrier & DEF Up (3t)."),
        RangerUltimateDef("ult_turbo_yellow", "turbo_yellow", "Dune Star Super-Torque Impact",
            "FEEL THE FULL FORCE OF TURBO!", UltimateRole.FINISHER, UltimateCinematicStyle.TURBO_REDLINE_BLITZ,
            MoveRange.ALL_ENEMIES, 3.20f, 5, StatusEffectType.ARMOR_BREAK, 3, armorIgnorePct = 0.30f, critBonusPct = 26,
            primaryColor = Color(0xFFEAB308), secondaryColor = RangerCrimson,
            description = "5-hit kinetic Star Charger shockwave ignoring 30% DEF (+26% Crit) and shattering enemy armor (3t)."),
        RangerUltimateDef("ult_turbo_pink", "turbo_pink", "Slipstream Hurricane Volley",
            "RIDE THE WIND — CLEANSE THE FIELD!", UltimateRole.TACTICAL_SURGE, UltimateCinematicStyle.TURBO_REDLINE_BLITZ,
            MoveRange.ALL_ENEMIES, 2.94f, 5, StatusEffectType.ACCURACY_DOWN, 3, teamHealPercent = 0.20f,
            teamEpRestore = 26, cleanseTeamDebuffs = true,
            primaryColor = Color(0xFFF43F5E), secondaryColor = CyberCyan,
            description = "5-hit Wind Fire gale blinding all foes (3t), healing allies 20% HP, cleansing debuffs & restoring +26 Team EP."),
        RangerUltimateDef("ult_turbo_blue_centurion", "turbo_blue_centurion", "Intergalactic Sovereign Lockdown",
            "IN THE NAME OF INTERGALACTIC LAW!", UltimateRole.BATTLEFIELD_CONTROL, UltimateCinematicStyle.CYBER_JUDGMENT_LOCK,
            MoveRange.ALL_ENEMIES, 3.04f, 4, StatusEffectType.STUN, 1, teamBarrierPercent = 0.24f,
            teamBuffStatus = StatusEffectType.SHIELD, teamBuffDuration = 3, enemyEpDrain = 35,
            primaryColor = Color(0xFF0284C7), secondaryColor = MorphinGold,
            description = "4-hit Synergizer orbital decree draining 35 enemy EP, stunning foes (1t), and raising 24% Barrier + Grid Shield (3t)."),
        RangerUltimateDef("ult_ranger_turtle", "ranger_turtle", "Hermes Tectonic Sanctuary",
            "IMMOVABLE AS THE SACRED CARAPACE!", UltimateRole.SANCTUARY, UltimateCinematicStyle.EMERALD_DRAGON_STORM,
            MoveRange.ALL_ENEMIES, 2.75f, 4, StatusEffectType.ARMOR_BREAK, 3, teamHealPercent = 0.24f, teamBarrierPercent = 0.30f,
            teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 3, cleanseTeamDebuffs = true,
            primaryColor = Color(0xFF0F5A38), secondaryColor = Color(0xFFD4AF37),
            description = "Channels Master Kaku's Heavenly Qi through Hermes: shatters enemy armor (3t), heals squad 24% HP, cleanses debuffs, and raises a 30% Jade Carapace Barrier + DEF Up (3t)."),
        RangerUltimateDef("ult_dairanger_red", "dairanger_red", "Heavenly Fire Star: Dragon Qi Meteor",
            "BLAZING HEAVENLY FIRE STAR — RYURANGER!", UltimateRole.FINISHER, UltimateCinematicStyle.CRIMSON_SLASH_NOVA,
            MoveRange.ALL_ENEMIES, 3.22f, 5, StatusEffectType.BURN, 3,
            teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 3,
            primaryColor = RangerCrimson, secondaryColor = MorphinGold,
            description = "5-hit Star Sword & Heavenly Fire Qi eruption scorching all enemies with Burn (3t) and igniting squad ATK Up (3t)."),
        RangerUltimateDef("ult_in_space_yellow", "in_space_yellow", "Astro Star Slinger Meteor Rain",
            "LET'S ROCKET — SOLAR STARBURST!", UltimateRole.FINISHER, UltimateCinematicStyle.SOLAR_BEAM_ASCENSION,
            MoveRange.ALL_ENEMIES, 3.16f, 5, StatusEffectType.ARMOR_BREAK, 3, armorIgnorePct = 0.26f, critBonusPct = 24,
            primaryColor = RangerYellow, secondaryColor = CyberCyan,
            description = "5-hit orbital slingshot plasma rain ignoring 26% DEF (+24% Crit) and shattering armor (3t)."),
        RangerUltimateDef("ult_in_space_pink", "in_space_pink", "Satellite Stunner Nova Array",
            "ASTRO PINK — TELEMETRY LOCKDOWN!", UltimateRole.TACTICAL_SURGE, UltimateCinematicStyle.SOLAR_BEAM_ASCENSION,
            MoveRange.ALL_ENEMIES, 2.96f, 4, StatusEffectType.ENERGY_DISRUPTION, 3, teamHealPercent = 0.22f,
            teamEpRestore = 24, cleanseTeamDebuffs = true,
            primaryColor = Color(0xFFF43F5E), secondaryColor = CyberCyan,
            description = "4-hit orbital radar beam disrupting all foes (3t), healing squad 22% HP, cleansing debuffs & +24 Team EP."),
        RangerUltimateDef("ult_lost_galaxy_green", "lost_galaxy_green", "Lights of Orion: Emerald Quasar Storm",
            "QUASAR POWER — LIGHTS OF ORION!", UltimateRole.FINISHER, UltimateCinematicStyle.EMERALD_DRAGON_STORM,
            MoveRange.ALL_ENEMIES, 3.26f, 5, StatusEffectType.ARMOR_BREAK, 3,
            teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 3, critBonusPct = 20,
            primaryColor = DragonEmerald, secondaryColor = MorphinGold,
            description = "5-hit Orion-armored Quasar Saber hurricane shattering enemy armor (3t) and surging squad ATK Up (3t)."),
        RangerUltimateDef("ult_lost_galaxy_phoenix", "lost_galaxy_phoenix", "Stratoforce Phoenix Ascension",
            "PHOENIX GALACTABEAST — SOAR!", UltimateRole.FINISHER, UltimateCinematicStyle.ARCANE_PHOENIX_SIGIL,
            MoveRange.ALL_ENEMIES, 3.30f, 5, StatusEffectType.BURN, 3,
            teamHealPercent = 0.18f, teamBuffStatus = StatusEffectType.ATK_UP, teamBuffDuration = 3, critBonusPct = 22,
            primaryColor = Color(0xFF1D4ED8), secondaryColor = Color(0xFFFACC15),
            description = "5-hit supersonic azure-gold Phoenix flare scorching all enemies (Burn 3t), healing allies 18% HP & granting ATK Up (3t)."),
        RangerUltimateDef("ult_ranger_titanium", "ranger_titanium", "Max Solar Titanium Overdrive",
            "TITANIUM POWER — LIGHTSPEED RESCUE!", UltimateRole.FINISHER, UltimateCinematicStyle.SOLAR_BEAM_ASCENSION,
            MoveRange.ALL_ENEMIES, 3.32f, 5, StatusEffectType.BURN, 3,
            armorIgnorePct = 0.28f, critBonusPct = 22,
            primaryColor = Color(0xFF94A3B8), secondaryColor = MorphinGold,
            description = "5-hit orbital Max Solar beam barrage & Titanium Axe cleave ignoring 28% DEF (+22% Crit) and inflicting Burn (3t)."),
        RangerUltimateDef("ult_time_force_pink", "time_force_pink", "Time Strike: Millennium Paradox!",
            "TIME FORCE — TIME FOR TIME FORCE!", UltimateRole.FINISHER, UltimateCinematicStyle.CYBER_JUDGMENT_LOCK,
            MoveRange.ALL_ENEMIES, 3.34f, 5, StatusEffectType.STUN, 1,
            teamBuffStatus = StatusEffectType.EVASION_UP, teamBuffDuration = 3, armorIgnorePct = 0.28f, critBonusPct = 26,
            primaryColor = Color(0xFFEC4899), secondaryColor = CyberCyan,
            description = "Connects both Chrono Sabers hilt-to-hilt inside a colossal Time Force clock face, executing 5 temporal slashes that shatter all foes (Stun 1t) and grant Evasion Up (3t)."),
        RangerUltimateDef("ult_ranger_phantom", "ranger_phantom", "Power Ruby Overdrive Beam!",
            "POWER RUBY — FULL RESONANCE!", UltimateRole.FINISHER, UltimateCinematicStyle.SOLAR_BEAM_ASCENSION,
            MoveRange.ALL_ENEMIES, 3.38f, 5, StatusEffectType.BURN, 3,
            armorIgnorePct = 0.32f, critBonusPct = 26,
            primaryColor = RangerCrimson, secondaryColor = Color(0xFFE2E8F0),
            description = "Draws the brilliant-cut Power Ruby from his chest harness and channels a catastrophic 5-hit crimson energy beam across all foes, piercing 32% DEF (+26% Crit) and scorching with Burn (3t)."),
        RangerUltimateDef("ult_lost_galaxy_magna_defender", AuricConquerorRules.MAGNA_DEFENDER_RANGER_ID, "Magna Blaster: Nova Judgment!",
            "TOROZORD — MAGNA DEFENDER UNLEASHED!", UltimateRole.FINISHER, UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION,
            MoveRange.ALL_ENEMIES, 3.42f, 5, StatusEffectType.ARMOR_BREAK, 3,
            teamBuffStatus = StatusEffectType.DEF_UP, teamBuffDuration = 3, armorIgnorePct = 0.32f, critBonusPct = 24,
            primaryColor = DragonEmerald, secondaryColor = MorphinGold,
            description = "Transforms the Magna Blaster into Blaster Mode and fires a devastating 5-hit obsidian-emerald plasma annihilation wave across all foes (Armor Break 3t, 32% Armor Pierce, Squad DEF Up 3t)."),
    ).associateBy { it.rangerId }

    private fun defaultUltimate(rangerId: String): RangerUltimateDef =
        RangerUltimateDef(
            id = "ult_$rangerId",
            rangerId = rangerId,
            name = "Morphin Grid Ascendancy",
            tagline = "UNLEASH THE FULL POWER OF THE GRID!",
            role = UltimateRole.FINISHER,
            cinematicStyle = UltimateCinematicStyle.SOLAR_BEAM_ASCENSION,
            range = MoveRange.ALL_ENEMIES,
            multiplier = 3.10f,
            hitCount = 4,
            statusEffect = StatusEffectType.ARMOR_BREAK,
            statusDuration = 3,
            primaryColor = MorphinGold,
            secondaryColor = CyberCyan,
            description = "4-hit Morphin Grid ultimate strike shattering enemy armor (3t).",
        )
}
