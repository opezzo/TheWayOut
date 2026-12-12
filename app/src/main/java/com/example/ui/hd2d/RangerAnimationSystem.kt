package com.example.ui.hd2d

import com.example.model.AuricConquerorRules
import com.example.model.BattlePassCatalog
import com.example.model.GameCatalog
import com.example.model.SignatureWeaponCatalog
import com.example.model.StatusEffectType
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Approved Option B (Classic 90s Arcade Chibi) 11-category sprite sheet animation taxonomy.
 * Every Ranger in [GameCatalog.rangers] is guaranteed a complete, documented sequence for all
 * 11 categories so characters feel alive across Roster, Detail, Battle, Victory, Profile, and Expeditions.
 */
enum class RangerAnimCategory(
    val displayLabel: String,
    val shortBadge: String,
    val defaultLoop: Boolean,
) {
    IDLE(displayLabel = "Idle & Ready", shortBadge = "IDLE", defaultLoop = true),
    SELECTION(displayLabel = "Selection Flourish", shortBadge = "SELECT", defaultLoop = false),
    MOVEMENT(displayLabel = "Movement", shortBadge = "MOVE", defaultLoop = true),
    BASIC_ATTACK(displayLabel = "Basic Attack", shortBadge = "BASIC", defaultLoop = false),
    SIGNATURE_ATTACK(displayLabel = "Signature Attack", shortBadge = "SIGN.", defaultLoop = false),
    WEAPON_ATTACK(displayLabel = "Weapon Attack", shortBadge = "WEAPON", defaultLoop = false),
    DEFENSIVE_REACTION(displayLabel = "Guard & Dodge", shortBadge = "GUARD", defaultLoop = true),
    DAMAGE_REACTION(displayLabel = "Damage & Status", shortBadge = "HIT", defaultLoop = false),
    VICTORY(displayLabel = "Victory Pose", shortBadge = "VICTORY", defaultLoop = true),
    DEFEAT(displayLabel = "Defeat", shortBadge = "DEFEAT", defaultLoop = false),
    SPECIAL_EFFECT(displayLabel = "Energy VFX", shortBadge = "VFX", defaultLoop = true),
}

/** Distinct combat-ready idle stances so Rangers never share identical standing posture. */
enum class RangerIdleStance {
    HEROIC_GUARD,
    LOW_MARTIAL,
    SHINOBI_CROUCH,
    TACTICAL_AIM,
    POWER_BRACE,
    MYSTIC_HOVER,
    TURBO_SPRING,
    REGAL_POISE,
}

/** Subtle periodic character-specific flourishes embedded inside idle loops. */
enum class RangerIdleFlourish {
    BLADE_GLINT,
    DAGGER_TWIRL,
    VISOR_SCAN,
    KNUCKLE_CRACK,
    STAFF_SPARK,
    SCARF_FLICK,
    BLASTER_CHECK,
    MORPHER_PULSE,
    CLAW_SWIPE,
    CAPE_BILLOW,
}

/** Short interactive animations triggered when selecting/tapping a Ranger in Roster or Detail. */
enum class RangerSelectionFlourish {
    SWORD_SALUTE,
    WEAPON_SPIN,
    QUICK_DRAW,
    MARTIAL_KATA,
    ENERGY_BURST,
    SHINOBI_SEAL,
    TACTICAL_LOCK,
    TURBO_REV,
    MYSTIC_CONJURE,
    ROYAL_CREST,
}

/** Character-specific movement rhythms for battle lunges, dodges, and expedition travel. */
enum class RangerMovementStyle {
    HEROIC_DASH,
    ACROBATIC_LEAP,
    SHINOBI_BLINK,
    HEAVY_STOMP,
    TACTICAL_GLIDE,
    TURBO_BOOST,
    MYSTIC_DRIFT,
    BEAST_POUNCE,
}

/** Distinct physical posture during attack wind-up and strike frames. */
enum class RangerAttackPosture {
    OVERHEAD_CLEAVE,
    RISING_SLASH,
    PIERCING_LUNGE,
    SNAP_SHOT,
    HEAVY_SLAM,
    ARCANE_CAST,
    CYCLONE_SPIN,
    DUAL_BARRAGE,
}

/** Reusable Ranger-color pixel VFX motif separated from the base character sprite. */
enum class RangerEnergyMotif {
    TYRANNO_FLAME,
    DRAGON_EMERALD,
    LIGHTNING_ARC,
    CYBER_GRID,
    CYCLONE_WIND,
    HYDRO_WAVE,
    EARTH_QUAKE,
    ARCANE_RUNES,
    SOLAR_FLARE,
    STARLIGHT_STREAK,
    WOLF_SPIRIT,
    TURBO_EXHAUST,
    SONIC_PULSE,
}

/** Clean, non-obstructive visual status reactions overlaid during combat. */
enum class RangerStatusVisualReaction {
    NONE,
    GUARD_SHIELD,
    POWER_SURGE,
    BURN_SCORCH,
    STUN_DAZE,
    SLEEP_DOZE,
    POISON_TOXIN,
    ARMOR_CRACK,
}

/**
 * Single documented frame inside a Ranger's structured 28×30 Option B sprite sheet sequence.
 * Coordinates are in virtual chibi pixels so all poses stay strictly inside safe bounds.
 */
data class AnimFrameSpec(
    val frameIndex: Int,
    val durationMs: Int,
    val bodyOffsetX: Float = 0f,
    val bodyOffsetY: Float = 0f,
    val headTiltPx: Int = 0,
    val torsoLeanPx: Int = 0,
    val frontArmDx: Int = 0,
    val frontArmDy: Int = 0,
    val backArmDx: Int = 0,
    val backArmDy: Int = 0,
    val legStridePx: Int = 0,
    val weaponSwingStep: Int = 0, // -1 windup, 0 ready, 1 thrust/strike, 2 raised/flourish
    val vfxIntensity: Float = 0f,
    val triggerFlourishGlint: Boolean = false,
)

/** Structured animation sequence metadata for one [RangerAnimCategory]. */
data class AnimSequenceSpec(
    val category: RangerAnimCategory,
    val frames: List<AnimFrameSpec>,
    val loop: Boolean = category.defaultLoop,
    val weaponAligned: Boolean = true,
) {
    val totalDurationMs: Int
        get() = frames.sumOf { it.durationMs }.coerceAtLeast(1)
}

/** Individualized personality profile making every Ranger visually distinct across all screens. */
data class RangerPersonalityAnimProfile(
    val rangerId: String,
    val idleStance: RangerIdleStance,
    val idleFlourish: RangerIdleFlourish,
    val selectionFlourish: RangerSelectionFlourish,
    val movementStyle: RangerMovementStyle,
    val attackPosture: RangerAttackPosture,
    val victoryPoseVariant: Hd2dVictoryPoseVariant,
    val victoryChoreographyName: String,
    val energyMotif: RangerEnergyMotif,
    val rhythmScale: Float = 1.0f, // 0.85f (snappy/agile) to 1.18f (heavy/deliberate)
)

/** Complete sprite sheet contract for one Ranger under the approved Option B art bible. */
data class RangerSpriteSheetSpec(
    val rangerId: String,
    val frameWidthPx: Int = 28,
    val frameHeightPx: Int = 30,
    val weaponAnchorX: Int = 18,
    val weaponAnchorY: Int = 18,
    val profile: RangerPersonalityAnimProfile,
    val sequences: Map<RangerAnimCategory, AnimSequenceSpec>,
    val signatureWeaponId: String?,
    val supportedSuitFormIds: List<String>,
)

/** Automated asset tracking audit report confirming full roster coverage. */
data class RangerAnimationAuditReport(
    val totalRangersAudited: Int,
    val categoriesPerRanger: Int,
    val totalSequencesBuilt: Int,
    val missingCategoryByRanger: Map<String, List<RangerAnimCategory>>,
    val missingWeaponAlignmentIds: List<String>,
    val uniqueVictoryChoreographies: Int,
    val uniquePersonalitySignatures: Int,
    val totalSuitFormsVerified: Int,
) {
    val isComplete: Boolean
        get() = missingCategoryByRanger.isEmpty() &&
            missingWeaponAlignmentIds.isEmpty() &&
            totalRangersAudited >= 41
}

/**
 * Central catalog providing Option B Classic 90s Arcade Chibi sprite sheets & individualized
 * 11-category animation libraries for ALL 41 Rangers (plus deterministic fallback for any future Ranger).
 */
object RangerAnimationCatalog {

    const val OPTION_B_FRAME_WIDTH_PX = 28
    const val OPTION_B_FRAME_HEIGHT_PX = 30

    private val profiles: Map<String, RangerPersonalityAnimProfile> = mapOf(
        "time_force_pink" to RangerPersonalityAnimProfile(
            rangerId = "time_force_pink",
            idleStance = RangerIdleStance.HEROIC_GUARD,
            idleFlourish = RangerIdleFlourish.VISOR_SCAN,
            selectionFlourish = RangerSelectionFlourish.SWORD_SALUTE,
            movementStyle = RangerMovementStyle.HEROIC_DASH,
            attackPosture = RangerAttackPosture.PIERCING_LUNGE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.DUAL_STRIKE,
            victoryChoreographyName = "Chrono Sabers Time Strike Salute",
            energyMotif = RangerEnergyMotif.CYBER_GRID,
            rhythmScale = 0.96f,
        ),
        "overdrive_blue" to RangerPersonalityAnimProfile(
            rangerId = "overdrive_blue",
            idleStance = RangerIdleStance.TACTICAL_AIM,
            idleFlourish = RangerIdleFlourish.VISOR_SCAN,
            selectionFlourish = RangerSelectionFlourish.TACTICAL_LOCK,
            movementStyle = RangerMovementStyle.TACTICAL_GLIDE,
            attackPosture = RangerAttackPosture.PIERCING_LUNGE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.POLEARM_PLANT,
            victoryChoreographyName = "Hartford Gyro-Spire Sonic Rotor Salute",
            energyMotif = RangerEnergyMotif.LIGHTNING_ARC,
            rhythmScale = 1.00f,
        ),
        // --- MIGHTY MORPHIN POWER RANGERS ---
        "mmpr_red" to RangerPersonalityAnimProfile(
            rangerId = "mmpr_red",
            idleStance = RangerIdleStance.HEROIC_GUARD,
            idleFlourish = RangerIdleFlourish.BLADE_GLINT,
            selectionFlourish = RangerSelectionFlourish.SWORD_SALUTE,
            movementStyle = RangerMovementStyle.HEROIC_DASH,
            attackPosture = RangerAttackPosture.OVERHEAD_CLEAVE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.LEADER_SALUTE,
            victoryChoreographyName = "Tyranno Power Sword Sky Salute",
            energyMotif = RangerEnergyMotif.TYRANNO_FLAME,
            rhythmScale = 0.98f,
        ),
        "mmpr_green" to RangerPersonalityAnimProfile(
            rangerId = "mmpr_green",
            idleStance = RangerIdleStance.LOW_MARTIAL,
            idleFlourish = RangerIdleFlourish.DAGGER_TWIRL,
            selectionFlourish = RangerSelectionFlourish.WEAPON_SPIN,
            movementStyle = RangerMovementStyle.ACROBATIC_LEAP,
            attackPosture = RangerAttackPosture.RISING_SLASH,
            victoryPoseVariant = Hd2dVictoryPoseVariant.DUAL_STRIKE,
            victoryChoreographyName = "Dragon Flute Summon Flourish",
            energyMotif = RangerEnergyMotif.DRAGON_EMERALD,
            rhythmScale = 1.00f,
        ),
        "mmpr_blue" to RangerPersonalityAnimProfile(
            rangerId = "mmpr_blue",
            idleStance = RangerIdleStance.TACTICAL_AIM,
            idleFlourish = RangerIdleFlourish.VISOR_SCAN,
            selectionFlourish = RangerSelectionFlourish.TACTICAL_LOCK,
            movementStyle = RangerMovementStyle.TACTICAL_GLIDE,
            attackPosture = RangerAttackPosture.PIERCING_LUNGE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.POLEARM_PLANT,
            victoryChoreographyName = "Tricera Power Lance Telemetry Lock",
            energyMotif = RangerEnergyMotif.LIGHTNING_ARC,
            rhythmScale = 1.02f,
        ),
        "mmpr_white" to RangerPersonalityAnimProfile(
            rangerId = "mmpr_white",
            idleStance = RangerIdleStance.REGAL_POISE,
            idleFlourish = RangerIdleFlourish.BLADE_GLINT,
            selectionFlourish = RangerSelectionFlourish.MARTIAL_KATA,
            movementStyle = RangerMovementStyle.ACROBATIC_LEAP,
            attackPosture = RangerAttackPosture.RISING_SLASH,
            victoryPoseVariant = Hd2dVictoryPoseVariant.LEADER_SALUTE,
            victoryChoreographyName = "Saba White Tiger Crest Flourish",
            energyMotif = RangerEnergyMotif.SOLAR_FLARE,
            rhythmScale = 0.92f,
        ),
        "mmpr_pink" to RangerPersonalityAnimProfile(
            rangerId = "mmpr_pink",
            idleStance = RangerIdleStance.TACTICAL_AIM,
            idleFlourish = RangerIdleFlourish.BLASTER_CHECK,
            selectionFlourish = RangerSelectionFlourish.QUICK_DRAW,
            movementStyle = RangerMovementStyle.ACROBATIC_LEAP,
            attackPosture = RangerAttackPosture.SNAP_SHOT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            victoryChoreographyName = "Ptera Power Bow Gymnastic Aim",
            energyMotif = RangerEnergyMotif.STARLIGHT_STREAK,
            rhythmScale = 0.88f,
        ),
        "mmpr_ninjor" to RangerPersonalityAnimProfile(
            rangerId = "mmpr_ninjor",
            idleStance = RangerIdleStance.SHINOBI_CROUCH,
            idleFlourish = RangerIdleFlourish.SCARF_FLICK,
            selectionFlourish = RangerSelectionFlourish.SHINOBI_SEAL,
            movementStyle = RangerMovementStyle.SHINOBI_BLINK,
            attackPosture = RangerAttackPosture.CYCLONE_SPIN,
            victoryPoseVariant = Hd2dVictoryPoseVariant.MARTIAL_CREST,
            victoryChoreographyName = "Temple of Power Shinobi Bow",
            energyMotif = RangerEnergyMotif.CYCLONE_WIND,
            rhythmScale = 0.94f,
        ),

        // --- DINO THUNDER ---
        "dino_red" to RangerPersonalityAnimProfile(
            rangerId = "dino_red",
            idleStance = RangerIdleStance.TURBO_SPRING,
            idleFlourish = RangerIdleFlourish.STAFF_SPARK,
            selectionFlourish = RangerSelectionFlourish.ENERGY_BURST,
            movementStyle = RangerMovementStyle.TURBO_BOOST,
            attackPosture = RangerAttackPosture.PIERCING_LUNGE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.POLEARM_PLANT,
            victoryChoreographyName = "Super-Speed Tyranno Staff Plant",
            energyMotif = RangerEnergyMotif.TYRANNO_FLAME,
            rhythmScale = 0.87f,
        ),
        "dino_black" to RangerPersonalityAnimProfile(
            rangerId = "dino_black",
            idleStance = RangerIdleStance.REGAL_POISE,
            idleFlourish = RangerIdleFlourish.STAFF_SPARK,
            selectionFlourish = RangerSelectionFlourish.ROYAL_CREST,
            movementStyle = RangerMovementStyle.HEAVY_STOMP,
            attackPosture = RangerAttackPosture.HEAVY_SLAM,
            victoryPoseVariant = Hd2dVictoryPoseVariant.GUARD_STANCE,
            victoryChoreographyName = "Brachio Staff Veteran Ground Slam",
            energyMotif = RangerEnergyMotif.EARTH_QUAKE,
            rhythmScale = 1.08f,
        ),
        "dino_yellow" to RangerPersonalityAnimProfile(
            rangerId = "dino_yellow",
            idleStance = RangerIdleStance.LOW_MARTIAL,
            idleFlourish = RangerIdleFlourish.DAGGER_TWIRL,
            selectionFlourish = RangerSelectionFlourish.WEAPON_SPIN,
            movementStyle = RangerMovementStyle.ACROBATIC_LEAP,
            attackPosture = RangerAttackPosture.DUAL_BARRAGE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.DUAL_STRIKE,
            victoryChoreographyName = "Ptera Scream Twin-Grip Strike",
            energyMotif = RangerEnergyMotif.SONIC_PULSE,
            rhythmScale = 0.89f,
        ),
        "dino_white" to RangerPersonalityAnimProfile(
            rangerId = "dino_white",
            idleStance = RangerIdleStance.SHINOBI_CROUCH,
            idleFlourish = RangerIdleFlourish.BLADE_GLINT,
            selectionFlourish = RangerSelectionFlourish.QUICK_DRAW,
            movementStyle = RangerMovementStyle.SHINOBI_BLINK,
            attackPosture = RangerAttackPosture.RISING_SLASH,
            victoryPoseVariant = Hd2dVictoryPoseVariant.DUAL_STRIKE,
            victoryChoreographyName = "Drago Sword Laser Feather Slash",
            energyMotif = RangerEnergyMotif.LIGHTNING_ARC,
            rhythmScale = 0.86f,
        ),

        // --- S.P.D. ---
        "spd_red" to RangerPersonalityAnimProfile(
            rangerId = "spd_red",
            idleStance = RangerIdleStance.TACTICAL_AIM,
            idleFlourish = RangerIdleFlourish.BLASTER_CHECK,
            selectionFlourish = RangerSelectionFlourish.QUICK_DRAW,
            movementStyle = RangerMovementStyle.HEROIC_DASH,
            attackPosture = RangerAttackPosture.DUAL_BARRAGE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            victoryChoreographyName = "Delta Blasters Dual Judgment Aim",
            energyMotif = RangerEnergyMotif.CYBER_GRID,
            rhythmScale = 0.91f,
        ),
        "spd_shadow" to RangerPersonalityAnimProfile(
            rangerId = "spd_shadow",
            idleStance = RangerIdleStance.REGAL_POISE,
            idleFlourish = RangerIdleFlourish.BLADE_GLINT,
            selectionFlourish = RangerSelectionFlourish.SWORD_SALUTE,
            movementStyle = RangerMovementStyle.SHINOBI_BLINK,
            attackPosture = RangerAttackPosture.OVERHEAD_CLEAVE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.LEADER_SALUTE,
            victoryChoreographyName = "Shadow Saber Hundred-Slice Sheathe",
            energyMotif = RangerEnergyMotif.CYBER_GRID,
            rhythmScale = 0.93f,
        ),
        "spd_blue" to RangerPersonalityAnimProfile(
            rangerId = "spd_blue",
            idleStance = RangerIdleStance.HEROIC_GUARD,
            idleFlourish = RangerIdleFlourish.VISOR_SCAN,
            selectionFlourish = RangerSelectionFlourish.TACTICAL_LOCK,
            movementStyle = RangerMovementStyle.TACTICAL_GLIDE,
            attackPosture = RangerAttackPosture.OVERHEAD_CLEAVE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.GUARD_STANCE,
            victoryChoreographyName = "Delta Baton Perimeter Shield Lock",
            energyMotif = RangerEnergyMotif.CYBER_GRID,
            rhythmScale = 1.04f,
        ),
        "spd_green" to RangerPersonalityAnimProfile(
            rangerId = "spd_green",
            idleStance = RangerIdleStance.TACTICAL_AIM,
            idleFlourish = RangerIdleFlourish.MORPHER_PULSE,
            selectionFlourish = RangerSelectionFlourish.TACTICAL_LOCK,
            movementStyle = RangerMovementStyle.TACTICAL_GLIDE,
            attackPosture = RangerAttackPosture.SNAP_SHOT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            victoryChoreographyName = "Buttery Aura Scanner Lock-On",
            energyMotif = RangerEnergyMotif.DRAGON_EMERALD,
            rhythmScale = 0.96f,
        ),

        // --- NINJA STORM ---
        "ninja_red" to RangerPersonalityAnimProfile(
            rangerId = "ninja_red",
            idleStance = RangerIdleStance.SHINOBI_CROUCH,
            idleFlourish = RangerIdleFlourish.SCARF_FLICK,
            selectionFlourish = RangerSelectionFlourish.SHINOBI_SEAL,
            movementStyle = RangerMovementStyle.ACROBATIC_LEAP,
            attackPosture = RangerAttackPosture.SNAP_SHOT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            victoryChoreographyName = "Air Ninja Hawk Blaster Sky Hover",
            energyMotif = RangerEnergyMotif.CYCLONE_WIND,
            rhythmScale = 0.88f,
        ),
        "ninja_blue" to RangerPersonalityAnimProfile(
            rangerId = "ninja_blue",
            idleStance = RangerIdleStance.LOW_MARTIAL,
            idleFlourish = RangerIdleFlourish.SCARF_FLICK,
            selectionFlourish = RangerSelectionFlourish.ENERGY_BURST,
            movementStyle = RangerMovementStyle.TACTICAL_GLIDE,
            attackPosture = RangerAttackPosture.SNAP_SHOT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.MARTIAL_CREST,
            victoryChoreographyName = "Water Ninja Sonic Fin Tidal Crest",
            energyMotif = RangerEnergyMotif.HYDRO_WAVE,
            rhythmScale = 0.92f,
        ),
        "ninja_yellow" to RangerPersonalityAnimProfile(
            rangerId = "ninja_yellow",
            idleStance = RangerIdleStance.POWER_BRACE,
            idleFlourish = RangerIdleFlourish.KNUCKLE_CRACK,
            selectionFlourish = RangerSelectionFlourish.ENERGY_BURST,
            movementStyle = RangerMovementStyle.HEAVY_STOMP,
            attackPosture = RangerAttackPosture.HEAVY_SLAM,
            victoryPoseVariant = Hd2dVictoryPoseVariant.GUARD_STANCE,
            victoryChoreographyName = "Earth Ninja Lion Hammer Quake Brace",
            energyMotif = RangerEnergyMotif.EARTH_QUAKE,
            rhythmScale = 1.12f,
        ),
        "ninja_crimson" to RangerPersonalityAnimProfile(
            rangerId = "ninja_crimson",
            idleStance = RangerIdleStance.POWER_BRACE,
            idleFlourish = RangerIdleFlourish.BLASTER_CHECK,
            selectionFlourish = RangerSelectionFlourish.QUICK_DRAW,
            movementStyle = RangerMovementStyle.HEROIC_DASH,
            attackPosture = RangerAttackPosture.SNAP_SHOT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            victoryChoreographyName = "Crimson Thunder Blaster Storm Lock",
            energyMotif = RangerEnergyMotif.LIGHTNING_ARC,
            rhythmScale = 0.95f,
        ),
        "ninja_navy" to RangerPersonalityAnimProfile(
            rangerId = "ninja_navy",
            idleStance = RangerIdleStance.LOW_MARTIAL,
            idleFlourish = RangerIdleFlourish.STAFF_SPARK,
            selectionFlourish = RangerSelectionFlourish.WEAPON_SPIN,
            movementStyle = RangerMovementStyle.SHINOBI_BLINK,
            attackPosture = RangerAttackPosture.PIERCING_LUNGE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.POLEARM_PLANT,
            victoryChoreographyName = "Navy Antler Thunder Staff Arc",
            energyMotif = RangerEnergyMotif.LIGHTNING_ARC,
            rhythmScale = 0.91f,
        ),
        "ninja_green" to RangerPersonalityAnimProfile(
            rangerId = "ninja_green",
            idleStance = RangerIdleStance.REGAL_POISE,
            idleFlourish = RangerIdleFlourish.BLADE_GLINT,
            selectionFlourish = RangerSelectionFlourish.SWORD_SALUTE,
            movementStyle = RangerMovementStyle.SHINOBI_BLINK,
            attackPosture = RangerAttackPosture.CYCLONE_SPIN,
            victoryPoseVariant = Hd2dVictoryPoseVariant.LEADER_SALUTE,
            victoryChoreographyName = "Samurai Storm Cyclone Saber Flourish",
            energyMotif = RangerEnergyMotif.CYCLONE_WIND,
            rhythmScale = 0.90f,
        ),

        // --- MYSTIC FORCE ---
        "mystic_red" to RangerPersonalityAnimProfile(
            rangerId = "mystic_red",
            idleStance = RangerIdleStance.MYSTIC_HOVER,
            idleFlourish = RangerIdleFlourish.CAPE_BILLOW,
            selectionFlourish = RangerSelectionFlourish.MYSTIC_CONJURE,
            movementStyle = RangerMovementStyle.MYSTIC_DRIFT,
            attackPosture = RangerAttackPosture.ARCANE_CAST,
            victoryPoseVariant = Hd2dVictoryPoseVariant.LEADER_SALUTE,
            victoryChoreographyName = "Phoenix Magi Staff Flame Sigil",
            energyMotif = RangerEnergyMotif.TYRANNO_FLAME,
            rhythmScale = 0.97f,
        ),
        "mystic_gold" to RangerPersonalityAnimProfile(
            rangerId = "mystic_gold",
            idleStance = RangerIdleStance.REGAL_POISE,
            idleFlourish = RangerIdleFlourish.CAPE_BILLOW,
            selectionFlourish = RangerSelectionFlourish.ROYAL_CREST,
            movementStyle = RangerMovementStyle.MYSTIC_DRIFT,
            attackPosture = RangerAttackPosture.SNAP_SHOT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            victoryChoreographyName = "Solaris Laser Sun-Knight Decree",
            energyMotif = RangerEnergyMotif.SOLAR_FLARE,
            rhythmScale = 1.05f,
        ),
        "mystic_green" to RangerPersonalityAnimProfile(
            rangerId = "mystic_green",
            idleStance = RangerIdleStance.POWER_BRACE,
            idleFlourish = RangerIdleFlourish.CAPE_BILLOW,
            selectionFlourish = RangerSelectionFlourish.MYSTIC_CONJURE,
            movementStyle = RangerMovementStyle.HEAVY_STOMP,
            attackPosture = RangerAttackPosture.HEAVY_SLAM,
            victoryPoseVariant = Hd2dVictoryPoseVariant.GUARD_STANCE,
            victoryChoreographyName = "Minotaur Magi Axe Forest Bastion",
            energyMotif = RangerEnergyMotif.DRAGON_EMERALD,
            rhythmScale = 1.10f,
        ),
        "mystic_blue" to RangerPersonalityAnimProfile(
            rangerId = "mystic_blue",
            idleStance = RangerIdleStance.MYSTIC_HOVER,
            idleFlourish = RangerIdleFlourish.STAFF_SPARK,
            selectionFlourish = RangerSelectionFlourish.MYSTIC_CONJURE,
            movementStyle = RangerMovementStyle.MYSTIC_DRIFT,
            attackPosture = RangerAttackPosture.ARCANE_CAST,
            victoryPoseVariant = Hd2dVictoryPoseVariant.POLEARM_PLANT,
            victoryChoreographyName = "Mermaid Hydro Staff Tidal Blessing",
            energyMotif = RangerEnergyMotif.HYDRO_WAVE,
            rhythmScale = 1.00f,
        ),

        // --- POWER RANGERS IN SPACE ---
        "in_space_red" to RangerPersonalityAnimProfile(
            rangerId = "in_space_red",
            idleStance = RangerIdleStance.HEROIC_GUARD,
            idleFlourish = RangerIdleFlourish.BLADE_GLINT,
            selectionFlourish = RangerSelectionFlourish.SWORD_SALUTE,
            movementStyle = RangerMovementStyle.HEROIC_DASH,
            attackPosture = RangerAttackPosture.PIERCING_LUNGE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.LEADER_SALUTE,
            victoryChoreographyName = "Spiral Saber Astro-Vortex Salute",
            energyMotif = RangerEnergyMotif.STARLIGHT_STREAK,
            rhythmScale = 0.93f,
        ),
        "in_space_blue" to RangerPersonalityAnimProfile(
            rangerId = "in_space_blue",
            idleStance = RangerIdleStance.POWER_BRACE,
            idleFlourish = RangerIdleFlourish.KNUCKLE_CRACK,
            selectionFlourish = RangerSelectionFlourish.ENERGY_BURST,
            movementStyle = RangerMovementStyle.HEAVY_STOMP,
            attackPosture = RangerAttackPosture.HEAVY_SLAM,
            victoryPoseVariant = Hd2dVictoryPoseVariant.GUARD_STANCE,
            victoryChoreographyName = "Astro Axe Tactical Anchor Stance",
            energyMotif = RangerEnergyMotif.CYBER_GRID,
            rhythmScale = 1.06f,
        ),
        "in_space_black" to RangerPersonalityAnimProfile(
            rangerId = "in_space_black",
            idleStance = RangerIdleStance.LOW_MARTIAL,
            idleFlourish = RangerIdleFlourish.STAFF_SPARK,
            selectionFlourish = RangerSelectionFlourish.WEAPON_SPIN,
            movementStyle = RangerMovementStyle.HEROIC_DASH,
            attackPosture = RangerAttackPosture.PIERCING_LUNGE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.POLEARM_PLANT,
            victoryChoreographyName = "Lunar Lance Crescent Spin Plant",
            energyMotif = RangerEnergyMotif.STARLIGHT_STREAK,
            rhythmScale = 0.96f,
        ),
        "in_space_silver" to RangerPersonalityAnimProfile(
            rangerId = "in_space_silver",
            idleStance = RangerIdleStance.TURBO_SPRING,
            idleFlourish = RangerIdleFlourish.BLASTER_CHECK,
            selectionFlourish = RangerSelectionFlourish.QUICK_DRAW,
            movementStyle = RangerMovementStyle.TURBO_BOOST,
            attackPosture = RangerAttackPosture.RISING_SLASH,
            victoryPoseVariant = Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            victoryChoreographyName = "Super Silverizer Flash Mode Salute",
            energyMotif = RangerEnergyMotif.STARLIGHT_STREAK,
            rhythmScale = 0.87f,
        ),
        "in_space_yellow" to RangerPersonalityAnimProfile(
            rangerId = "in_space_yellow",
            idleStance = RangerIdleStance.TACTICAL_AIM,
            idleFlourish = RangerIdleFlourish.BLASTER_CHECK,
            selectionFlourish = RangerSelectionFlourish.QUICK_DRAW,
            movementStyle = RangerMovementStyle.TURBO_BOOST,
            attackPosture = RangerAttackPosture.SNAP_SHOT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            victoryChoreographyName = "Star Slinger Hyper-Bolt Salvo",
            energyMotif = RangerEnergyMotif.STARLIGHT_STREAK,
            rhythmScale = 0.90f,
        ),
        "in_space_pink" to RangerPersonalityAnimProfile(
            rangerId = "in_space_pink",
            idleStance = RangerIdleStance.TACTICAL_AIM,
            idleFlourish = RangerIdleFlourish.VISOR_SCAN,
            selectionFlourish = RangerSelectionFlourish.TACTICAL_LOCK,
            movementStyle = RangerMovementStyle.TACTICAL_GLIDE,
            attackPosture = RangerAttackPosture.SNAP_SHOT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            victoryChoreographyName = "Satellite Stunner Orbital Resonance Aim",
            energyMotif = RangerEnergyMotif.CYBER_GRID,
            rhythmScale = 0.92f,
        ),

        // --- ALIEN RANGERS OF AQUITAR ---
        "alien_white" to RangerPersonalityAnimProfile(
            rangerId = "alien_white",
            idleStance = RangerIdleStance.SHINOBI_CROUCH,
            idleFlourish = RangerIdleFlourish.SCARF_FLICK,
            selectionFlourish = RangerSelectionFlourish.SHINOBI_SEAL,
            movementStyle = RangerMovementStyle.SHINOBI_BLINK,
            attackPosture = RangerAttackPosture.RISING_SLASH,
            victoryPoseVariant = Hd2dVictoryPoseVariant.LEADER_SALUTE,
            victoryChoreographyName = "White Crane Aquitian Blade Grace",
            energyMotif = RangerEnergyMotif.HYDRO_WAVE,
            rhythmScale = 0.91f,
        ),
        "alien_red" to RangerPersonalityAnimProfile(
            rangerId = "alien_red",
            idleStance = RangerIdleStance.LOW_MARTIAL,
            idleFlourish = RangerIdleFlourish.BLADE_GLINT,
            selectionFlourish = RangerSelectionFlourish.MARTIAL_KATA,
            movementStyle = RangerMovementStyle.BEAST_POUNCE,
            attackPosture = RangerAttackPosture.OVERHEAD_CLEAVE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.MARTIAL_CREST,
            victoryChoreographyName = "Red Ape Katana Flame Kata",
            energyMotif = RangerEnergyMotif.TYRANNO_FLAME,
            rhythmScale = 0.92f,
        ),
        "alien_blue" to RangerPersonalityAnimProfile(
            rangerId = "alien_blue",
            idleStance = RangerIdleStance.TACTICAL_AIM,
            idleFlourish = RangerIdleFlourish.VISOR_SCAN,
            selectionFlourish = RangerSelectionFlourish.TACTICAL_LOCK,
            movementStyle = RangerMovementStyle.TACTICAL_GLIDE,
            attackPosture = RangerAttackPosture.SNAP_SHOT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            victoryChoreographyName = "Blue Wolf Aquitian Hydro-Pulse Aim",
            energyMotif = RangerEnergyMotif.HYDRO_WAVE,
            rhythmScale = 0.98f,
        ),
        "alien_yellow" to RangerPersonalityAnimProfile(
            rangerId = "alien_yellow",
            idleStance = RangerIdleStance.POWER_BRACE,
            idleFlourish = RangerIdleFlourish.KNUCKLE_CRACK,
            selectionFlourish = RangerSelectionFlourish.ENERGY_BURST,
            movementStyle = RangerMovementStyle.HEAVY_STOMP,
            attackPosture = RangerAttackPosture.HEAVY_SLAM,
            victoryPoseVariant = Hd2dVictoryPoseVariant.GUARD_STANCE,
            victoryChoreographyName = "Yellow Bear Quake Gauntlet Crush",
            energyMotif = RangerEnergyMotif.EARTH_QUAKE,
            rhythmScale = 1.11f,
        ),
        "alien_black" to RangerPersonalityAnimProfile(
            rangerId = "alien_black",
            idleStance = RangerIdleStance.SHINOBI_CROUCH,
            idleFlourish = RangerIdleFlourish.DAGGER_TWIRL,
            selectionFlourish = RangerSelectionFlourish.SHINOBI_SEAL,
            movementStyle = RangerMovementStyle.SHINOBI_BLINK,
            attackPosture = RangerAttackPosture.CYCLONE_SPIN,
            victoryPoseVariant = Hd2dVictoryPoseVariant.DUAL_STRIKE,
            victoryChoreographyName = "Black Frog Twin Kunai Mist Vanish",
            energyMotif = RangerEnergyMotif.DRAGON_EMERALD,
            rhythmScale = 0.85f,
        ),

        // --- JUNGLE FURY ---
        "jungle_purple" to RangerPersonalityAnimProfile(
            rangerId = "jungle_purple",
            idleStance = RangerIdleStance.LOW_MARTIAL,
            idleFlourish = RangerIdleFlourish.CLAW_SWIPE,
            selectionFlourish = RangerSelectionFlourish.MARTIAL_KATA,
            movementStyle = RangerMovementStyle.BEAST_POUNCE,
            attackPosture = RangerAttackPosture.CYCLONE_SPIN,
            victoryPoseVariant = Hd2dVictoryPoseVariant.MARTIAL_CREST,
            victoryChoreographyName = "Pai Zhuq Wolf Spirit Muay Thai Crest",
            energyMotif = RangerEnergyMotif.WOLF_SPIRIT,
            rhythmScale = 0.89f,
        ),

        // --- POWER RANGERS ZEO ---
        "zeo_gold" to RangerPersonalityAnimProfile(
            rangerId = "zeo_gold",
            idleStance = RangerIdleStance.REGAL_POISE,
            idleFlourish = RangerIdleFlourish.STAFF_SPARK,
            selectionFlourish = RangerSelectionFlourish.ROYAL_CREST,
            movementStyle = RangerMovementStyle.MYSTIC_DRIFT,
            attackPosture = RangerAttackPosture.ARCANE_CAST,
            victoryPoseVariant = Hd2dVictoryPoseVariant.POLEARM_PLANT,
            victoryChoreographyName = "Triforian Golden Power Staff Sovereign",
            energyMotif = RangerEnergyMotif.SOLAR_FLARE,
            rhythmScale = 1.07f,
        ),
        "zeo_auric" to RangerPersonalityAnimProfile(
            rangerId = "zeo_auric",
            idleStance = RangerIdleStance.REGAL_POISE,
            idleFlourish = RangerIdleFlourish.BLADE_GLINT,
            selectionFlourish = RangerSelectionFlourish.ROYAL_CREST,
            movementStyle = RangerMovementStyle.HEAVY_STOMP,
            attackPosture = RangerAttackPosture.OVERHEAD_CLEAVE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.GUARD_STANCE,
            victoryChoreographyName = "Key of Auric Ancient Conqueror Salute",
            energyMotif = RangerEnergyMotif.SOLAR_FLARE,
            rhythmScale = 1.04f,
        ),

        // --- POWER RANGERS TURBO ---
        "turbo_red" to RangerPersonalityAnimProfile(
            rangerId = "turbo_red",
            idleStance = RangerIdleStance.TURBO_SPRING,
            idleFlourish = RangerIdleFlourish.BLADE_GLINT,
            selectionFlourish = RangerSelectionFlourish.TURBO_REV,
            movementStyle = RangerMovementStyle.TURBO_BOOST,
            attackPosture = RangerAttackPosture.OVERHEAD_CLEAVE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.LEADER_SALUTE,
            victoryChoreographyName = "Turbo Lightning Sword Redline Salute",
            energyMotif = RangerEnergyMotif.TURBO_EXHAUST,
            rhythmScale = 0.88f,
        ),
        "turbo_blue" to RangerPersonalityAnimProfile(
            rangerId = "turbo_blue",
            idleStance = RangerIdleStance.TURBO_SPRING,
            idleFlourish = RangerIdleFlourish.BLASTER_CHECK,
            selectionFlourish = RangerSelectionFlourish.TURBO_REV,
            movementStyle = RangerMovementStyle.ACROBATIC_LEAP,
            attackPosture = RangerAttackPosture.DUAL_BARRAGE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.DUAL_STRIKE,
            victoryChoreographyName = "Turbo Hand Blasters Hyper-Hop Spin",
            energyMotif = RangerEnergyMotif.LIGHTNING_ARC,
            rhythmScale = 0.85f,
        ),
        "turbo_green" to RangerPersonalityAnimProfile(
            rangerId = "turbo_green",
            idleStance = RangerIdleStance.POWER_BRACE,
            idleFlourish = RangerIdleFlourish.MORPHER_PULSE,
            selectionFlourish = RangerSelectionFlourish.TURBO_REV,
            movementStyle = RangerMovementStyle.HEAVY_STOMP,
            attackPosture = RangerAttackPosture.HEAVY_SLAM,
            victoryPoseVariant = Hd2dVictoryPoseVariant.GUARD_STANCE,
            victoryChoreographyName = "Turbo Thunder Cannon Heavy Lock",
            energyMotif = RangerEnergyMotif.TURBO_EXHAUST,
            rhythmScale = 1.09f,
        ),
        "turbo_yellow" to RangerPersonalityAnimProfile(
            rangerId = "turbo_yellow",
            idleStance = RangerIdleStance.LOW_MARTIAL,
            idleFlourish = RangerIdleFlourish.KNUCKLE_CRACK,
            selectionFlourish = RangerSelectionFlourish.ENERGY_BURST,
            movementStyle = RangerMovementStyle.TURBO_BOOST,
            attackPosture = RangerAttackPosture.DUAL_BARRAGE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.DUAL_STRIKE,
            victoryChoreographyName = "Turbo Star Chargers Golden Cross-Punch",
            energyMotif = RangerEnergyMotif.SOLAR_FLARE,
            rhythmScale = 0.91f,
        ),
        "turbo_pink" to RangerPersonalityAnimProfile(
            rangerId = "turbo_pink",
            idleStance = RangerIdleStance.TACTICAL_AIM,
            idleFlourish = RangerIdleFlourish.BLASTER_CHECK,
            selectionFlourish = RangerSelectionFlourish.QUICK_DRAW,
            movementStyle = RangerMovementStyle.TACTICAL_GLIDE,
            attackPosture = RangerAttackPosture.SNAP_SHOT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            victoryChoreographyName = "Turbo Wind Fire Slipstream Snap-Aim",
            energyMotif = RangerEnergyMotif.CYCLONE_WIND,
            rhythmScale = 0.90f,
        ),
        "turbo_blue_centurion" to RangerPersonalityAnimProfile(
            rangerId = "turbo_blue_centurion",
            idleStance = RangerIdleStance.HEROIC_GUARD,
            idleFlourish = RangerIdleFlourish.VISOR_SCAN,
            selectionFlourish = RangerSelectionFlourish.TACTICAL_LOCK,
            movementStyle = RangerMovementStyle.HEAVY_STOMP,
            attackPosture = RangerAttackPosture.SNAP_SHOT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.GUARD_STANCE,
            victoryChoreographyName = "Intergalactic Law Synergizer Salute",
            energyMotif = RangerEnergyMotif.CYBER_GRID,
            rhythmScale = 1.10f,
        ),

        // --- TERRA VENTURE MASTER KAKU CHOSEN ---
        "ranger_turtle" to RangerPersonalityAnimProfile(
            rangerId = "ranger_turtle",
            idleStance = RangerIdleStance.POWER_BRACE,
            idleFlourish = RangerIdleFlourish.MORPHER_PULSE,
            selectionFlourish = RangerSelectionFlourish.MARTIAL_KATA,
            movementStyle = RangerMovementStyle.HEAVY_STOMP,
            attackPosture = RangerAttackPosture.HEAVY_SLAM,
            victoryPoseVariant = Hd2dVictoryPoseVariant.GUARD_STANCE,
            victoryChoreographyName = "Hermes Carapace Bastion Salute",
            energyMotif = RangerEnergyMotif.DRAGON_EMERALD,
            rhythmScale = 1.06f,
        ),

        // --- TERRA VENTURE CAPTAIN MITCHELL CHOSEN ---
        "ranger_titanium" to RangerPersonalityAnimProfile(
            rangerId = "ranger_titanium",
            idleStance = RangerIdleStance.HEROIC_GUARD,
            idleFlourish = RangerIdleFlourish.BLASTER_CHECK,
            selectionFlourish = RangerSelectionFlourish.TACTICAL_LOCK,
            movementStyle = RangerMovementStyle.HEROIC_DASH,
            attackPosture = RangerAttackPosture.SNAP_SHOT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            victoryChoreographyName = "Titanium Laser Lightspeed Salute",
            energyMotif = RangerEnergyMotif.SOLAR_FLARE,
            rhythmScale = 0.96f,
        ),

        // --- TERRA VENTURE ZORDON CHOSEN ---
        "ranger_phantom" to RangerPersonalityAnimProfile(
            rangerId = "ranger_phantom",
            idleStance = RangerIdleStance.HEROIC_GUARD,
            idleFlourish = RangerIdleFlourish.BLASTER_CHECK,
            selectionFlourish = RangerSelectionFlourish.TACTICAL_LOCK,
            movementStyle = RangerMovementStyle.SHINOBI_BLINK,
            attackPosture = RangerAttackPosture.SNAP_SHOT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            victoryChoreographyName = "Eltarian Phantom Ruby Salute",
            energyMotif = RangerEnergyMotif.CYBER_GRID,
            rhythmScale = 0.92f,
        ),

        // --- EARTH PRIME CAMPAIGN ACT I — DAIRANGER RED ---
        "dairanger_red" to RangerPersonalityAnimProfile(
            rangerId = "dairanger_red",
            idleStance = RangerIdleStance.HEROIC_GUARD,
            idleFlourish = RangerIdleFlourish.BLADE_GLINT,
            selectionFlourish = RangerSelectionFlourish.MARTIAL_KATA,
            movementStyle = RangerMovementStyle.HEROIC_DASH,
            attackPosture = RangerAttackPosture.OVERHEAD_CLEAVE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.MARTIAL_CREST,
            victoryChoreographyName = "Heavenly Fire Star Dragon Qi Kata",
            energyMotif = RangerEnergyMotif.SOLAR_FLARE,
            rhythmScale = 0.96f,
        ),

        // --- LOST GALAXY (EARTH PRIME ACT II STORY TEMPLATE) ---
        "lost_galaxy_green" to RangerPersonalityAnimProfile(
            rangerId = "lost_galaxy_green",
            idleStance = RangerIdleStance.HEROIC_GUARD,
            idleFlourish = RangerIdleFlourish.BLADE_GLINT,
            selectionFlourish = RangerSelectionFlourish.SWORD_SALUTE,
            movementStyle = RangerMovementStyle.HEROIC_DASH,
            attackPosture = RangerAttackPosture.RISING_SLASH,
            victoryPoseVariant = Hd2dVictoryPoseVariant.LEADER_SALUTE,
            victoryChoreographyName = "Quasar Saber Orion Condor Gale",
            energyMotif = RangerEnergyMotif.DRAGON_EMERALD,
            rhythmScale = 0.93f,
        ),
        AuricConquerorRules.MAGNA_DEFENDER_RANGER_ID to RangerPersonalityAnimProfile(
            rangerId = AuricConquerorRules.MAGNA_DEFENDER_RANGER_ID,
            idleStance = RangerIdleStance.HEROIC_GUARD,
            idleFlourish = RangerIdleFlourish.CAPE_BILLOW,
            selectionFlourish = RangerSelectionFlourish.SWORD_SALUTE,
            movementStyle = RangerMovementStyle.HEAVY_STOMP,
            attackPosture = RangerAttackPosture.OVERHEAD_CLEAVE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.GUARD_STANCE,
            victoryChoreographyName = "Magna Blaster Cape Flourish",
            energyMotif = RangerEnergyMotif.DRAGON_EMERALD,
            rhythmScale = 1.04f,
        ),
    )

    private val cachedSheets: MutableMap<String, RangerSpriteSheetSpec> = mutableMapOf()

    fun profileFor(rangerId: String): RangerPersonalityAnimProfile {
        return profiles[rangerId] ?: RangerPersonalityAnimProfile(
            rangerId = rangerId,
            idleStance = RangerIdleStance.HEROIC_GUARD,
            idleFlourish = RangerIdleFlourish.BLADE_GLINT,
            selectionFlourish = RangerSelectionFlourish.SWORD_SALUTE,
            movementStyle = RangerMovementStyle.HEROIC_DASH,
            attackPosture = RangerAttackPosture.OVERHEAD_CLEAVE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.LEADER_SALUTE,
            victoryChoreographyName = "Morphin Grid Heroic Salute",
            energyMotif = RangerEnergyMotif.LIGHTNING_ARC,
            rhythmScale = 1.0f,
        )
    }

    /**
     * Builds (and caches) a lightweight structured 11-category sprite sheet specification
     * for [rangerId], modulating shared kinematic frame curves with each Ranger's personality.
     */
    fun spriteSheetFor(rangerId: String): RangerSpriteSheetSpec {
        return cachedSheets.getOrPut(rangerId) {
            val profile = profileFor(rangerId)
            val weaponId = SignatureWeaponCatalog.weaponFor(rangerId).id
            val suitIds = BattlePassCatalog.suitsForRanger(rangerId).map { it.id }
            val sequences = RangerAnimCategory.entries.associateWith { category ->
                buildSequence(category = category, profile = profile)
            }
            RangerSpriteSheetSpec(
                rangerId = rangerId,
                frameWidthPx = OPTION_B_FRAME_WIDTH_PX,
                frameHeightPx = OPTION_B_FRAME_HEIGHT_PX,
                weaponAnchorX = 18,
                weaponAnchorY = 18,
                profile = profile,
                sequences = sequences,
                signatureWeaponId = weaponId,
                supportedSuitFormIds = suitIds,
            )
        }
    }

    /** Resolves the discrete sprite-sheet frame at a normalized [0f..1f] animation phase. */
    fun resolveFrame(
        sheet: RangerSpriteSheetSpec,
        category: RangerAnimCategory,
        normalizedPhase: Float,
    ): AnimFrameSpec {
        val seq = sheet.sequences[category] ?: return AnimFrameSpec(frameIndex = 0, durationMs = 150)
        if (seq.frames.isEmpty()) return AnimFrameSpec(frameIndex = 0, durationMs = 150)
        val clamped = if (seq.loop) {
            ((normalizedPhase % 1f) + 1f) % 1f
        } else {
            normalizedPhase.coerceIn(0f, 0.9999f)
        }
        val targetMs = clamped * seq.totalDurationMs
        var accum = 0f
        for (frame in seq.frames) {
            accum += frame.durationMs
            if (targetMs <= accum) return frame
        }
        return seq.frames.last()
    }

    /** Maps legacy [Hd2dRangerAnimPose] to the expanded 11-category system cleanly. */
    fun categoryFromPose(
        pose: Hd2dRangerAnimPose,
        preferWeaponAttack: Boolean = false,
    ): RangerAnimCategory = when (pose) {
        Hd2dRangerAnimPose.IDLE -> RangerAnimCategory.IDLE
        Hd2dRangerAnimPose.SELECTED -> RangerAnimCategory.SELECTION
        Hd2dRangerAnimPose.ATTACK_MELEE -> if (preferWeaponAttack) RangerAnimCategory.WEAPON_ATTACK else RangerAnimCategory.BASIC_ATTACK
        Hd2dRangerAnimPose.ATTACK_RANGED -> RangerAnimCategory.WEAPON_ATTACK
        Hd2dRangerAnimPose.ATTACK_SPECIAL -> RangerAnimCategory.SIGNATURE_ATTACK
        Hd2dRangerAnimPose.ATTACK_SUPPORT -> RangerAnimCategory.DEFENSIVE_REACTION
        Hd2dRangerAnimPose.HIT -> RangerAnimCategory.DAMAGE_REACTION
        Hd2dRangerAnimPose.VICTORY -> RangerAnimCategory.VICTORY
        Hd2dRangerAnimPose.DEFEAT -> RangerAnimCategory.DEFEAT
    }

    /** Maps active combat [StatusEffectType] lists to a non-obstructive visual reaction. */
    fun statusVisualReactionFrom(activeStatuses: Collection<StatusEffectType>): RangerStatusVisualReaction {
        return when {
            StatusEffectType.STUN in activeStatuses -> RangerStatusVisualReaction.STUN_DAZE
            StatusEffectType.SLEEP in activeStatuses -> RangerStatusVisualReaction.SLEEP_DOZE
            StatusEffectType.BURN in activeStatuses -> RangerStatusVisualReaction.BURN_SCORCH
            StatusEffectType.POISON in activeStatuses -> RangerStatusVisualReaction.POISON_TOXIN
            StatusEffectType.ARMOR_BREAK in activeStatuses -> RangerStatusVisualReaction.ARMOR_CRACK
            StatusEffectType.SHIELD in activeStatuses -> RangerStatusVisualReaction.GUARD_SHIELD
            StatusEffectType.ATK_UP in activeStatuses -> RangerStatusVisualReaction.POWER_SURGE
            else -> RangerStatusVisualReaction.NONE
        }
    }

    /** Runs the full automated asset-tracking completeness audit across all 41 Rangers. */
    fun auditAllRangers(): RangerAnimationAuditReport {
        val rangers = GameCatalog.rangers
        val missingCategories = mutableMapOf<String, List<RangerAnimCategory>>()
        val missingWeapons = mutableListOf<String>()
        val victoryNames = mutableSetOf<String>()
        val personalityKeys = mutableSetOf<String>()
        var totalSequences = 0
        var totalSuitForms = 0

        rangers.forEach { ranger ->
            val sheet = spriteSheetFor(ranger.id)
            val missing = RangerAnimCategory.entries.filter { cat ->
                val seq = sheet.sequences[cat]
                seq == null || seq.frames.isEmpty() || seq.frames.any { it.durationMs <= 0 }
            }
            if (missing.isNotEmpty()) {
                missingCategories[ranger.id] = missing
            }
            if (sheet.signatureWeaponId.isNullOrBlank() ||
                Hd2dSignatureWeaponRegistry.styleForRanger(ranger.id) != Hd2dRangerRegistry.resolve(ranger.id).weaponStyle
            ) {
                missingWeapons.add(ranger.id)
            }
            totalSequences += sheet.sequences.size
            totalSuitForms += sheet.supportedSuitFormIds.size
            victoryNames.add(sheet.profile.victoryChoreographyName)
            personalityKeys.add(
                "${sheet.profile.idleStance}|${sheet.profile.idleFlourish}|" +
                    "${sheet.profile.selectionFlourish}|${sheet.profile.movementStyle}|" +
                    "${sheet.profile.attackPosture}|${sheet.profile.energyMotif}",
            )
        }

        return RangerAnimationAuditReport(
            totalRangersAudited = rangers.size,
            categoriesPerRanger = RangerAnimCategory.entries.size,
            totalSequencesBuilt = totalSequences,
            missingCategoryByRanger = missingCategories,
            missingWeaponAlignmentIds = missingWeapons,
            uniqueVictoryChoreographies = victoryNames.size,
            uniquePersonalitySignatures = personalityKeys.size,
            totalSuitFormsVerified = totalSuitForms,
        )
    }

    private fun buildSequence(
        category: RangerAnimCategory,
        profile: RangerPersonalityAnimProfile,
    ): AnimSequenceSpec {
        fun ms(base: Int): Int = (base * profile.rhythmScale).roundToInt().coerceIn(65, 280)

        val stanceOffsetY = when (profile.idleStance) {
            RangerIdleStance.SHINOBI_CROUCH, RangerIdleStance.LOW_MARTIAL -> 0.8f
            RangerIdleStance.MYSTIC_HOVER -> -1.0f
            RangerIdleStance.POWER_BRACE -> 0.5f
            RangerIdleStance.TURBO_SPRING -> -0.4f
            else -> 0f
        }
        val stanceLean = when (profile.idleStance) {
            RangerIdleStance.SHINOBI_CROUCH -> 1
            RangerIdleStance.REGAL_POISE -> 0
            RangerIdleStance.TACTICAL_AIM -> 1
            else -> 0
        }
        val stanceArmDy = when (profile.idleStance) {
            RangerIdleStance.TACTICAL_AIM -> -1
            RangerIdleStance.LOW_MARTIAL -> 1
            RangerIdleStance.MYSTIC_HOVER -> -1
            else -> 0
        }

        return when (category) {
            RangerAnimCategory.IDLE -> AnimSequenceSpec(
                category = category,
                loop = true,
                frames = listOf(
                    AnimFrameSpec(0, ms(170), 0f, stanceOffsetY, 0, stanceLean, 0, stanceArmDy, 0, 0, 0, 0, 0.10f),
                    AnimFrameSpec(1, ms(170), 0f, stanceOffsetY + 0.7f, 0, stanceLean, 0, stanceArmDy + 1, 0, 0, 0, 0, 0.14f),
                    AnimFrameSpec(2, ms(165), 0.3f, stanceOffsetY + 0.9f, 0, stanceLean, 1, stanceArmDy + 1, 0, 0, 0, 0, 0.18f),
                    AnimFrameSpec(3, ms(170), 0f, stanceOffsetY + 0.3f, 0, stanceLean, 0, stanceArmDy, 0, 0, 0, 0, 0.14f),
                    // Periodic character-specific idle flourish frames (4..5)
                    AnimFrameSpec(
                        frameIndex = 4,
                        durationMs = ms(150),
                        bodyOffsetX = if (profile.idleFlourish == RangerIdleFlourish.SCARF_FLICK) -0.4f else 0.4f,
                        bodyOffsetY = stanceOffsetY - 0.5f,
                        headTiltPx = if (profile.idleFlourish == RangerIdleFlourish.VISOR_SCAN) 1 else 0,
                        torsoLeanPx = stanceLean,
                        frontArmDx = if (profile.idleFlourish == RangerIdleFlourish.BLASTER_CHECK) 1 else 0,
                        frontArmDy = stanceArmDy - 1,
                        backArmDx = if (profile.idleFlourish == RangerIdleFlourish.KNUCKLE_CRACK) 1 else 0,
                        backArmDy = -1,
                        legStridePx = 0,
                        weaponSwingStep = if (profile.idleFlourish == RangerIdleFlourish.DAGGER_TWIRL) 2 else 0,
                        vfxIntensity = 0.42f,
                        triggerFlourishGlint = true,
                    ),
                    AnimFrameSpec(
                        frameIndex = 5,
                        durationMs = ms(165),
                        bodyOffsetX = 0f,
                        bodyOffsetY = stanceOffsetY,
                        headTiltPx = 0,
                        torsoLeanPx = stanceLean,
                        frontArmDx = 0,
                        frontArmDy = stanceArmDy,
                        backArmDx = 0,
                        backArmDy = 0,
                        legStridePx = 0,
                        weaponSwingStep = 0,
                        vfxIntensity = 0.22f,
                        triggerFlourishGlint = false,
                    ),
                ),
            )

            RangerAnimCategory.SELECTION -> {
                val liftY = when (profile.selectionFlourish) {
                    RangerSelectionFlourish.TURBO_REV, RangerSelectionFlourish.ENERGY_BURST -> -1.8f
                    RangerSelectionFlourish.MYSTIC_CONJURE, RangerSelectionFlourish.ROYAL_CREST -> -1.4f
                    else -> -1.0f
                }
                val flourishArmY = when (profile.selectionFlourish) {
                    RangerSelectionFlourish.SWORD_SALUTE, RangerSelectionFlourish.ROYAL_CREST -> -3
                    RangerSelectionFlourish.WEAPON_SPIN, RangerSelectionFlourish.QUICK_DRAW -> -2
                    else -> -2
                }
                AnimSequenceSpec(
                    category = category,
                    loop = false,
                    frames = listOf(
                        AnimFrameSpec(0, ms(95), -0.6f, 0.5f, 0, 0, -1, 1, -1, 0, 0, -1, 0.35f),
                        AnimFrameSpec(1, ms(105), 0.5f, liftY, 0, 1, 1, flourishArmY, -1, -2, 1, 2, 0.85f, true),
                        AnimFrameSpec(2, ms(120), 0.9f, liftY - 0.3f, 1, 1, 2, flourishArmY - 1, -1, -2, 1, 2, 1.00f, true),
                        AnimFrameSpec(3, ms(110), 0.4f, liftY * 0.4f, 0, 1, 1, flourishArmY + 1, 0, -1, 1, 0, 0.65f, true),
                        AnimFrameSpec(4, ms(100), 0f, stanceOffsetY, 0, stanceLean, 0, stanceArmDy, 0, 0, 0, 0, 0.25f),
                    ),
                )
            }

            RangerAnimCategory.MOVEMENT -> {
                val arcAmp = when (profile.movementStyle) {
                    RangerMovementStyle.ACROBATIC_LEAP, RangerMovementStyle.BEAST_POUNCE -> 2.4f
                    RangerMovementStyle.MYSTIC_DRIFT, RangerMovementStyle.TACTICAL_GLIDE -> 0.8f
                    RangerMovementStyle.HEAVY_STOMP -> 1.1f
                    else -> 1.6f
                }
                AnimSequenceSpec(
                    category = category,
                    loop = true,
                    frames = listOf(
                        AnimFrameSpec(0, ms(100), 0.6f, 0.4f, 1, 1, -1, 0, 1, -1, 2, 0, 0.30f),
                        AnimFrameSpec(1, ms(95), 1.4f, -arcAmp, 1, 2, 1, -1, -1, 0, 1, 0, 0.55f),
                        AnimFrameSpec(2, ms(100), 0.8f, 0.5f, 1, 1, 1, 0, -1, -1, -1, 0, 0.35f),
                        AnimFrameSpec(3, ms(95), 1.2f, -arcAmp * 0.7f, 1, 2, 0, -1, 1, 0, 2, 0, 0.50f),
                    ),
                )
            }

            RangerAnimCategory.BASIC_ATTACK -> AnimSequenceSpec(
                category = category,
                loop = false,
                frames = listOf(
                    AnimFrameSpec(0, ms(85), -1.4f, 0.6f, 0, -1, -1, -1, -1, 0, -1, -1, 0.25f),
                    AnimFrameSpec(1, ms(95), 2.2f, -0.5f, 1, 2, 2, 0, -1, 1, 2, 1, 0.80f, true),
                    AnimFrameSpec(2, ms(105), 2.6f, 0.2f, 1, 2, 3, 0, -1, 1, 2, 1, 0.65f),
                    AnimFrameSpec(3, ms(95), 0.6f, 0.2f, 0, 1, 1, 0, 0, 0, 1, 0, 0.20f),
                ),
            )

            RangerAnimCategory.WEAPON_ATTACK -> {
                val (strikeX, strikeY, lean) = when (profile.attackPosture) {
                    RangerAttackPosture.SNAP_SHOT -> Triple(2, -1, 1)
                    RangerAttackPosture.PIERCING_LUNGE -> Triple(3, 0, 2)
                    RangerAttackPosture.HEAVY_SLAM -> Triple(2, 1, 2)
                    RangerAttackPosture.ARCANE_CAST -> Triple(2, -2, 1)
                    else -> Triple(2, 0, 2)
                }
                AnimSequenceSpec(
                    category = category,
                    loop = false,
                    weaponAligned = true,
                    frames = listOf(
                        AnimFrameSpec(0, ms(85), -1.5f, 0.5f, 0, -1, -1, -2, -1, 0, -1, -1, 0.45f, true),
                        AnimFrameSpec(1, ms(90), 1.8f, -0.8f, 1, lean, strikeX, strikeY - 1, -1, 0, 2, 1, 0.95f, true),
                        AnimFrameSpec(2, ms(110), 2.8f, 0.1f, 1, lean, strikeX + 1, strikeY, -1, 1, 2, 1, 1.00f, true),
                        AnimFrameSpec(3, ms(95), 1.6f, 0.4f, 0, 1, strikeX, strikeY + 1, 0, 0, 1, 0, 0.55f),
                        AnimFrameSpec(4, ms(90), 0.2f, stanceOffsetY, 0, stanceLean, 0, stanceArmDy, 0, 0, 0, 0, 0.20f),
                    ),
                )
            }

            RangerAnimCategory.SIGNATURE_ATTACK -> AnimSequenceSpec(
                category = category,
                loop = false,
                weaponAligned = true,
                frames = listOf(
                    AnimFrameSpec(0, ms(95), -1.2f, 0.9f, 0, -1, -1, -2, -1, -1, -1, -1, 0.70f, true),
                    AnimFrameSpec(1, ms(100), -0.4f, -1.6f, 0, 0, 1, -3, -1, -2, 0, 2, 0.95f, true),
                    AnimFrameSpec(2, ms(95), 2.8f, -1.0f, 1, 2, 3, -1, -2, 0, 2, 1, 1.00f, true),
                    AnimFrameSpec(3, ms(120), 3.2f, 0.2f, 1, 2, 3, 0, -2, 1, 2, 1, 1.00f, true),
                    AnimFrameSpec(4, ms(100), 1.4f, 0.4f, 0, 1, 1, 0, -1, 0, 1, 0, 0.60f),
                    AnimFrameSpec(5, ms(95), 0f, stanceOffsetY, 0, stanceLean, 0, stanceArmDy, 0, 0, 0, 0, 0.25f),
                ),
            )

            RangerAnimCategory.DEFENSIVE_REACTION -> AnimSequenceSpec(
                category = category,
                loop = true,
                frames = listOf(
                    AnimFrameSpec(0, ms(130), -1.0f, 0.5f, 0, -1, 0, -2, 1, -1, -1, 2, 0.65f, true),
                    AnimFrameSpec(1, ms(130), -1.3f, 0.9f, 0, -1, 0, -2, 1, -1, -1, 2, 0.85f, true),
                    AnimFrameSpec(2, ms(130), -1.0f, 0.6f, 0, -1, 0, -2, 1, -1, -1, 2, 0.70f),
                    AnimFrameSpec(3, ms(130), -0.8f, 0.4f, 0, -1, 0, -1, 1, 0, 0, 0, 0.55f),
                ),
            )

            RangerAnimCategory.DAMAGE_REACTION -> AnimSequenceSpec(
                category = category,
                loop = false,
                frames = listOf(
                    AnimFrameSpec(0, ms(85), -2.4f, -0.5f, -1, -2, -1, 1, -1, -1, -1, -1, 0.95f),
                    AnimFrameSpec(1, ms(95), -2.8f, 0.6f, -1, -2, -2, 1, -1, 0, -1, -1, 0.75f),
                    AnimFrameSpec(2, ms(105), -1.5f, 0.9f, 0, -1, -1, 1, 0, 0, -1, 0, 0.40f),
                    AnimFrameSpec(3, ms(95), -0.4f, 0.3f, 0, 0, 0, 0, 0, 0, 0, 0, 0.15f),
                ),
            )

            RangerAnimCategory.VICTORY -> {
                val (vArmX, vArmY, vBackY) = when (profile.victoryPoseVariant) {
                    Hd2dVictoryPoseVariant.LEADER_SALUTE -> Triple(1, -3, -3)
                    Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH -> Triple(2, -2, -1)
                    Hd2dVictoryPoseVariant.POLEARM_PLANT -> Triple(1, -1, 0)
                    Hd2dVictoryPoseVariant.GUARD_STANCE -> Triple(0, -1, 1)
                    Hd2dVictoryPoseVariant.DUAL_STRIKE -> Triple(2, -2, -2)
                    Hd2dVictoryPoseVariant.MARTIAL_CREST -> Triple(1, -2, -2)
                }
                AnimSequenceSpec(
                    category = category,
                    loop = true,
                    weaponAligned = true,
                    frames = listOf(
                        AnimFrameSpec(0, ms(145), 0f, 0.2f, 0, 0, 0, -1, 0, -1, 1, 2, 0.45f),
                        AnimFrameSpec(1, ms(145), 0.3f, -1.2f, 0, 0, vArmX, vArmY, -1, vBackY, 1, 2, 0.85f, true),
                        AnimFrameSpec(2, ms(165), 0.4f, -1.5f, 0, 0, vArmX, vArmY - 1, -1, vBackY, 1, 2, 1.00f, true),
                        AnimFrameSpec(3, ms(160), 0.3f, -1.1f, 0, 0, vArmX, vArmY, -1, vBackY, 1, 2, 0.80f),
                        AnimFrameSpec(4, ms(150), 0.2f, -1.3f, 0, 0, vArmX, vArmY, -1, vBackY, 1, 2, 0.90f, true),
                        AnimFrameSpec(5, ms(150), 0f, -0.7f, 0, 0, vArmX, vArmY, -1, vBackY, 1, 2, 0.65f),
                    ),
                )
            }

            RangerAnimCategory.DEFEAT -> AnimSequenceSpec(
                category = category,
                loop = false,
                frames = listOf(
                    AnimFrameSpec(0, ms(165), -1.0f, 1.2f, -1, -1, -1, 2, 0, 1, -1, -1, 0.10f),
                    AnimFrameSpec(1, ms(180), -1.2f, 2.2f, -1, -1, -1, 3, 0, 2, -1, -1, 0.05f),
                    AnimFrameSpec(2, ms(200), -1.2f, 2.6f, -1, -1, -1, 3, 0, 2, -1, -1, 0.0f),
                ),
            )

            RangerAnimCategory.SPECIAL_EFFECT -> AnimSequenceSpec(
                category = category,
                loop = true,
                frames = listOf(
                    AnimFrameSpec(0, ms(100), 0f, 0f, 0, 0, 0, 0, 0, 0, 0, 0, 0.40f, true),
                    AnimFrameSpec(1, ms(100), 0f, -0.4f, 0, 0, 0, -1, 0, 0, 0, 2, 0.85f, true),
                    AnimFrameSpec(2, ms(100), 0f, -0.6f, 0, 0, 1, -1, 0, 0, 0, 2, 1.00f, true),
                    AnimFrameSpec(3, ms(100), 0f, -0.2f, 0, 0, 0, 0, 0, 0, 0, 0, 0.60f, true),
                ),
            )
        }
    }

    /** Smooth continuous phase helper for non-discrete subtle sparkle pulses. */
    fun smoothWave(phase: Float): Float = (sin(phase * 2.0 * PI).toFloat() + 1f) * 0.5f
}
