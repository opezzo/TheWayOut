package com.example.ui.hd2d

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdRangerChoreoArchetype
import com.example.ui.hd2d.anim.HdVfxCueType
import com.example.ui.hd2d.anim.drawRangerChoreographyVfxCue
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MorphinGold
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class OptionBWeaponVisualRole {
    BLADE_SLASH,
    HEAVY_AXE_HAMMER,
    STAFF_POLEARM,
    BLASTER_BOW,
    MARTIAL_CLAW_FIST,
    SHIELD_BASTION,
}

data class OptionBRangerChoreoProfile(
    val rangerId: String,
    val archetype: HdRangerChoreoArchetype,
    val weaponRole: OptionBWeaponVisualRole,
    val basicCue: HdVfxCueType,
    val weaponCue: HdVfxCueType,
    val uniqueCue: HdVfxCueType,
    val ultimateCue: HdVfxCueType,
    val blockCue: HdVfxCueType = HdVfxCueType.RANGER_AEGIS_BARRIER,
    val victoryCue: HdVfxCueType = HdVfxCueType.RANGER_VICTORY_SHINE,
    val modeTransformCue: HdVfxCueType = HdVfxCueType.RANGER_MODE_TRANSFORM_FLASH,
    val idleSparkCue: HdVfxCueType = HdVfxCueType.RANGER_GRID_SPARK,
    val attackPosture: RangerAttackPosture,
    val movementStyle: RangerMovementStyle,
    val idleFlourish: RangerIdleFlourish,
    val victoryPoseVariant: Hd2dVictoryPoseVariant,
    val durationScale: Float = 1.0f,
)

data class OptionBMotionFrame(
    val state: HdRangerAnimState,
    val offsetX: Float,
    val offsetY: Float,
    val tiltDeg: Float,
    val scaleX: Float,
    val scaleY: Float,
    val weaponSwingDeg: Float,
    val weaponOffsetNormX: Float,
    val weaponOffsetNormY: Float,
    val weaponAlpha: Float,
    val showAfterimage: Boolean,
    val afterimageOffsetX: Float,
    val afterimageOffsetY: Float,
    val afterimageAlpha: Float,
    val activeCue: HdVfxCueType,
    val cueIntensity: Float,
)

/**
 * High-fluidity 12-state choreography, dynamic weapon-tip VFX anchors, afterimages, and bespoke
 * weapon-swing/victory kinetics for all Tier C Rangers (locked Option B PNGs + un-sheeted suit
 * forms + procedural fallback), matching Mystic Red's responsiveness while keeping every Ranger's
 * silhouette, weapon, moveset, and Roll-Call victory distinct.
 */
object OptionBChoreographyRenderer {

    private val baseProfiles: Map<String, OptionBRangerChoreoProfile> = mapOf(
        "mmpr_red" to OptionBRangerChoreoProfile(
            rangerId = "mmpr_red",
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            weaponRole = OptionBWeaponVisualRole.BLADE_SLASH,
            basicCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_PYRO_FLARE,
            ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
            idleSparkCue = HdVfxCueType.RANGER_PYRO_FLARE,
            attackPosture = RangerAttackPosture.OVERHEAD_CLEAVE,
            movementStyle = RangerMovementStyle.HEROIC_DASH,
            idleFlourish = RangerIdleFlourish.BLADE_GLINT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.LEADER_SALUTE,
            durationScale = 0.94f,
        ),
        "mmpr_blue" to OptionBRangerChoreoProfile(
            rangerId = "mmpr_blue",
            archetype = HdRangerChoreoArchetype.LANCE_POLEARM,
            weaponRole = OptionBWeaponVisualRole.STAFF_POLEARM,
            basicCue = HdVfxCueType.RANGER_THUNDER_ARC,
            weaponCue = HdVfxCueType.RANGER_THUNDER_ARC,
            uniqueCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            ultimateCue = HdVfxCueType.RANGER_THUNDER_ARC,
            idleSparkCue = HdVfxCueType.RANGER_THUNDER_ARC,
            attackPosture = RangerAttackPosture.PIERCING_LUNGE,
            movementStyle = RangerMovementStyle.TACTICAL_GLIDE,
            idleFlourish = RangerIdleFlourish.VISOR_SCAN,
            victoryPoseVariant = Hd2dVictoryPoseVariant.POLEARM_PLANT,
            durationScale = 0.98f,
        ),
        "mmpr_pink" to OptionBRangerChoreoProfile(
            rangerId = "mmpr_pink",
            archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
            weaponRole = OptionBWeaponVisualRole.BLASTER_BOW,
            basicCue = HdVfxCueType.RANGER_SONIC_RING,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            ultimateCue = HdVfxCueType.RANGER_LASER_BOLT,
            idleSparkCue = HdVfxCueType.RANGER_SONIC_RING,
            attackPosture = RangerAttackPosture.SNAP_SHOT,
            movementStyle = RangerMovementStyle.ACROBATIC_LEAP,
            idleFlourish = RangerIdleFlourish.BLASTER_CHECK,
            victoryPoseVariant = Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            durationScale = 0.88f,
        ),
        "mmpr_white" to OptionBRangerChoreoProfile(
            rangerId = "mmpr_white",
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            weaponRole = OptionBWeaponVisualRole.BLADE_SLASH,
            basicCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            ultimateCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            idleSparkCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackPosture = RangerAttackPosture.RISING_SLASH,
            movementStyle = RangerMovementStyle.ACROBATIC_LEAP,
            idleFlourish = RangerIdleFlourish.BLADE_GLINT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.LEADER_SALUTE,
            durationScale = 0.90f,
        ),
        "mmpr_ninjor" to OptionBRangerChoreoProfile(
            rangerId = "mmpr_ninjor",
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            weaponRole = OptionBWeaponVisualRole.BLADE_SLASH,
            basicCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            idleSparkCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            attackPosture = RangerAttackPosture.CYCLONE_SPIN,
            movementStyle = RangerMovementStyle.SHINOBI_BLINK,
            idleFlourish = RangerIdleFlourish.SCARF_FLICK,
            victoryPoseVariant = Hd2dVictoryPoseVariant.MARTIAL_CREST,
            durationScale = 0.92f,
        ),
        "dino_red" to OptionBRangerChoreoProfile(
            rangerId = "dino_red",
            archetype = HdRangerChoreoArchetype.LANCE_POLEARM,
            weaponRole = OptionBWeaponVisualRole.STAFF_POLEARM,
            basicCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_PYRO_FLARE,
            ultimateCue = HdVfxCueType.RANGER_PYRO_FLARE,
            modeTransformCue = HdVfxCueType.RANGER_PYRO_FLARE,
            idleSparkCue = HdVfxCueType.RANGER_PYRO_FLARE,
            attackPosture = RangerAttackPosture.PIERCING_LUNGE,
            movementStyle = RangerMovementStyle.TURBO_BOOST,
            idleFlourish = RangerIdleFlourish.STAFF_SPARK,
            victoryPoseVariant = Hd2dVictoryPoseVariant.POLEARM_PLANT,
            durationScale = 0.86f,
        ),
        "dino_black" to OptionBRangerChoreoProfile(
            rangerId = "dino_black",
            archetype = HdRangerChoreoArchetype.HEAVY_AXE_HAMMER,
            weaponRole = OptionBWeaponVisualRole.STAFF_POLEARM,
            basicCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            weaponCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            uniqueCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            ultimateCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            idleSparkCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackPosture = RangerAttackPosture.HEAVY_SLAM,
            movementStyle = RangerMovementStyle.HEAVY_STOMP,
            idleFlourish = RangerIdleFlourish.STAFF_SPARK,
            victoryPoseVariant = Hd2dVictoryPoseVariant.GUARD_STANCE,
            durationScale = 1.04f,
        ),
        "dino_yellow" to OptionBRangerChoreoProfile(
            rangerId = "dino_yellow",
            archetype = HdRangerChoreoArchetype.MARTIAL_STRIKER,
            weaponRole = OptionBWeaponVisualRole.MARTIAL_CLAW_FIST,
            basicCue = HdVfxCueType.RANGER_SONIC_RING,
            weaponCue = HdVfxCueType.RANGER_SONIC_RING,
            uniqueCue = HdVfxCueType.RANGER_SONIC_RING,
            ultimateCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            idleSparkCue = HdVfxCueType.RANGER_SONIC_RING,
            attackPosture = RangerAttackPosture.DUAL_BARRAGE,
            movementStyle = RangerMovementStyle.ACROBATIC_LEAP,
            idleFlourish = RangerIdleFlourish.DAGGER_TWIRL,
            victoryPoseVariant = Hd2dVictoryPoseVariant.DUAL_STRIKE,
            durationScale = 0.88f,
        ),
        "dino_white" to OptionBRangerChoreoProfile(
            rangerId = "dino_white",
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            weaponRole = OptionBWeaponVisualRole.BLADE_SLASH,
            basicCue = HdVfxCueType.RANGER_THUNDER_ARC,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_LASER_BOLT,
            ultimateCue = HdVfxCueType.RANGER_THUNDER_ARC,
            modeTransformCue = HdVfxCueType.RANGER_THUNDER_ARC,
            idleSparkCue = HdVfxCueType.RANGER_THUNDER_ARC,
            attackPosture = RangerAttackPosture.RISING_SLASH,
            movementStyle = RangerMovementStyle.SHINOBI_BLINK,
            idleFlourish = RangerIdleFlourish.BLADE_GLINT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.DUAL_STRIKE,
            durationScale = 0.86f,
        ),
        "mystic_gold" to OptionBRangerChoreoProfile(
            rangerId = "mystic_gold",
            archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
            weaponRole = OptionBWeaponVisualRole.BLASTER_BOW,
            basicCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            ultimateCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            blockCue = HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            idleSparkCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackPosture = RangerAttackPosture.SNAP_SHOT,
            movementStyle = RangerMovementStyle.MYSTIC_DRIFT,
            idleFlourish = RangerIdleFlourish.CAPE_BILLOW,
            victoryPoseVariant = Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            durationScale = 1.00f,
        ),
        "ranger_turtle" to OptionBRangerChoreoProfile(
            rangerId = "ranger_turtle",
            archetype = HdRangerChoreoArchetype.HEAVY_AXE_HAMMER,
            weaponRole = OptionBWeaponVisualRole.SHIELD_BASTION,
            basicCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            weaponCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            uniqueCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            ultimateCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            idleSparkCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            attackPosture = RangerAttackPosture.HEAVY_SLAM,
            movementStyle = RangerMovementStyle.HEAVY_STOMP,
            idleFlourish = RangerIdleFlourish.MORPHER_PULSE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.GUARD_STANCE,
            durationScale = 1.04f,
        ),
        "ranger_titanium" to OptionBRangerChoreoProfile(
            rangerId = "ranger_titanium",
            archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
            weaponRole = OptionBWeaponVisualRole.BLASTER_BOW,
            basicCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            ultimateCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            idleSparkCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackPosture = RangerAttackPosture.SNAP_SHOT,
            movementStyle = RangerMovementStyle.HEROIC_DASH,
            idleFlourish = RangerIdleFlourish.BLASTER_CHECK,
            victoryPoseVariant = Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            durationScale = 0.94f,
        ),
        "ranger_phantom" to OptionBRangerChoreoProfile(
            rangerId = "ranger_phantom",
            archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
            weaponRole = OptionBWeaponVisualRole.BLASTER_BOW,
            basicCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            ultimateCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            modeTransformCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            idleSparkCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            attackPosture = RangerAttackPosture.SNAP_SHOT,
            movementStyle = RangerMovementStyle.SHINOBI_BLINK,
            idleFlourish = RangerIdleFlourish.BLASTER_CHECK,
            victoryPoseVariant = Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            durationScale = 0.90f,
        ),
        "dairanger_red" to OptionBRangerChoreoProfile(
            rangerId = "dairanger_red",
            archetype = HdRangerChoreoArchetype.LANCE_POLEARM,
            weaponRole = OptionBWeaponVisualRole.BLADE_SLASH,
            basicCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            ultimateCue = HdVfxCueType.RANGER_PYRO_FLARE,
            idleSparkCue = HdVfxCueType.RANGER_PYRO_FLARE,
            attackPosture = RangerAttackPosture.OVERHEAD_CLEAVE,
            movementStyle = RangerMovementStyle.HEROIC_DASH,
            idleFlourish = RangerIdleFlourish.BLADE_GLINT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.MARTIAL_CREST,
            durationScale = 0.92f,
        ),
        "alien_white" to OptionBRangerChoreoProfile(
            rangerId = "alien_white",
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            weaponRole = OptionBWeaponVisualRole.BLADE_SLASH,
            basicCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            ultimateCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            idleSparkCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            attackPosture = RangerAttackPosture.RISING_SLASH,
            movementStyle = RangerMovementStyle.SHINOBI_BLINK,
            idleFlourish = RangerIdleFlourish.SCARF_FLICK,
            victoryPoseVariant = Hd2dVictoryPoseVariant.LEADER_SALUTE,
            durationScale = 0.90f,
        ),
        "alien_red" to OptionBRangerChoreoProfile(
            rangerId = "alien_red",
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            weaponRole = OptionBWeaponVisualRole.BLADE_SLASH,
            basicCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_PYRO_FLARE,
            ultimateCue = HdVfxCueType.RANGER_PYRO_FLARE,
            idleSparkCue = HdVfxCueType.RANGER_PYRO_FLARE,
            attackPosture = RangerAttackPosture.OVERHEAD_CLEAVE,
            movementStyle = RangerMovementStyle.BEAST_POUNCE,
            idleFlourish = RangerIdleFlourish.BLADE_GLINT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.MARTIAL_CREST,
            durationScale = 0.90f,
        ),
        "alien_blue" to OptionBRangerChoreoProfile(
            rangerId = "alien_blue",
            archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
            weaponRole = OptionBWeaponVisualRole.BLASTER_BOW,
            basicCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            ultimateCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            idleSparkCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            attackPosture = RangerAttackPosture.SNAP_SHOT,
            movementStyle = RangerMovementStyle.TACTICAL_GLIDE,
            idleFlourish = RangerIdleFlourish.VISOR_SCAN,
            victoryPoseVariant = Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            durationScale = 0.95f,
        ),
        "alien_yellow" to OptionBRangerChoreoProfile(
            rangerId = "alien_yellow",
            archetype = HdRangerChoreoArchetype.HEAVY_AXE_HAMMER,
            weaponRole = OptionBWeaponVisualRole.MARTIAL_CLAW_FIST,
            basicCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            weaponCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            uniqueCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
            idleSparkCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            attackPosture = RangerAttackPosture.HEAVY_SLAM,
            movementStyle = RangerMovementStyle.HEAVY_STOMP,
            idleFlourish = RangerIdleFlourish.KNUCKLE_CRACK,
            victoryPoseVariant = Hd2dVictoryPoseVariant.GUARD_STANCE,
            durationScale = 1.04f,
        ),
        "alien_black" to OptionBRangerChoreoProfile(
            rangerId = "alien_black",
            archetype = HdRangerChoreoArchetype.SONIC_FIN_PSIONIC,
            weaponRole = OptionBWeaponVisualRole.MARTIAL_CLAW_FIST,
            basicCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            ultimateCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            idleSparkCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            attackPosture = RangerAttackPosture.CYCLONE_SPIN,
            movementStyle = RangerMovementStyle.SHINOBI_BLINK,
            idleFlourish = RangerIdleFlourish.DAGGER_TWIRL,
            victoryPoseVariant = Hd2dVictoryPoseVariant.DUAL_STRIKE,
            durationScale = 0.85f,
        ),
        "jungle_purple" to OptionBRangerChoreoProfile(
            rangerId = "jungle_purple",
            archetype = HdRangerChoreoArchetype.MARTIAL_STRIKER,
            weaponRole = OptionBWeaponVisualRole.MARTIAL_CLAW_FIST,
            basicCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            weaponCue = HdVfxCueType.RANGER_IMPACT_FLASH,
            uniqueCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
            idleSparkCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            attackPosture = RangerAttackPosture.CYCLONE_SPIN,
            movementStyle = RangerMovementStyle.BEAST_POUNCE,
            idleFlourish = RangerIdleFlourish.CLAW_SWIPE,
            victoryPoseVariant = Hd2dVictoryPoseVariant.MARTIAL_CREST,
            durationScale = 0.88f,
        ),
        "overdrive_blue" to OptionBRangerChoreoProfile(
            rangerId = "overdrive_blue",
            archetype = HdRangerChoreoArchetype.LANCE_POLEARM,
            weaponRole = OptionBWeaponVisualRole.STAFF_POLEARM,
            basicCue = HdVfxCueType.RANGER_SONIC_RING,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            ultimateCue = HdVfxCueType.RANGER_THUNDER_ARC,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            idleSparkCue = HdVfxCueType.RANGER_SONIC_RING,
            attackPosture = RangerAttackPosture.PIERCING_LUNGE,
            movementStyle = RangerMovementStyle.TACTICAL_GLIDE,
            idleFlourish = RangerIdleFlourish.VISOR_SCAN,
            victoryPoseVariant = Hd2dVictoryPoseVariant.POLEARM_PLANT,
            durationScale = 0.94f,
        ),
        "lost_galaxy_phoenix" to OptionBRangerChoreoProfile(
            rangerId = "lost_galaxy_phoenix",
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            weaponRole = OptionBWeaponVisualRole.BLADE_SLASH,
            basicCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_PYRO_FLARE,
            ultimateCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            idleSparkCue = HdVfxCueType.RANGER_PYRO_FLARE,
            attackPosture = RangerAttackPosture.RISING_SLASH,
            movementStyle = RangerMovementStyle.ACROBATIC_LEAP,
            idleFlourish = RangerIdleFlourish.BLADE_GLINT,
            victoryPoseVariant = Hd2dVictoryPoseVariant.LEADER_SALUTE,
            durationScale = 0.90f,
        ),
        "lost_galaxy_magna_defender" to OptionBRangerChoreoProfile(
            rangerId = "lost_galaxy_magna_defender",
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            weaponRole = OptionBWeaponVisualRole.BLADE_SLASH,
            basicCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_LASER_BOLT,
            ultimateCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            idleSparkCue = HdVfxCueType.RANGER_GRID_SPARK,
            attackPosture = RangerAttackPosture.OVERHEAD_CLEAVE,
            movementStyle = RangerMovementStyle.HEAVY_STOMP,
            idleFlourish = RangerIdleFlourish.CAPE_BILLOW,
            victoryPoseVariant = Hd2dVictoryPoseVariant.GUARD_STANCE,
            durationScale = 0.96f,
        ),
    )

    fun resolveProfile(
        rangerId: String,
        suitFormId: String? = null,
        equippedAlternateWeaponId: String? = null,
    ): OptionBRangerChoreoProfile {
        val base = baseProfiles[rangerId] ?: run {
            val animProfile = RangerAnimationCatalog.profileFor(rangerId)
            val archetype = when (animProfile.attackPosture) {
                RangerAttackPosture.HEAVY_SLAM -> HdRangerChoreoArchetype.HEAVY_AXE_HAMMER
                RangerAttackPosture.PIERCING_LUNGE, RangerAttackPosture.ARCANE_CAST -> HdRangerChoreoArchetype.LANCE_POLEARM
                RangerAttackPosture.SNAP_SHOT -> HdRangerChoreoArchetype.BLASTER_MARKSMAN
                RangerAttackPosture.DUAL_BARRAGE -> HdRangerChoreoArchetype.MARTIAL_STRIKER
                RangerAttackPosture.CYCLONE_SPIN -> HdRangerChoreoArchetype.SONIC_FIN_PSIONIC
                else -> HdRangerChoreoArchetype.SWORDSMAN_SLASH
            }
            val cue = when (animProfile.energyMotif) {
                RangerEnergyMotif.TYRANNO_FLAME -> HdVfxCueType.RANGER_PYRO_FLARE
                RangerEnergyMotif.LIGHTNING_ARC -> HdVfxCueType.RANGER_THUNDER_ARC
                RangerEnergyMotif.CYCLONE_WIND -> HdVfxCueType.RANGER_WIND_CYCLONE
                RangerEnergyMotif.HYDRO_WAVE -> HdVfxCueType.RANGER_HYDRO_WAVE
                RangerEnergyMotif.EARTH_QUAKE -> HdVfxCueType.RANGER_SEISMIC_CRUSH
                RangerEnergyMotif.SOLAR_FLARE -> HdVfxCueType.RANGER_SOLAR_SEAL
                RangerEnergyMotif.SONIC_PULSE -> HdVfxCueType.RANGER_SONIC_RING
                RangerEnergyMotif.WOLF_SPIRIT -> HdVfxCueType.RANGER_SHADOW_SLASH
                RangerEnergyMotif.CYBER_GRID -> HdVfxCueType.RANGER_CHRONO_DIAL
                else -> HdVfxCueType.RANGER_WEAPON_SLASH
            }
            OptionBRangerChoreoProfile(
                rangerId = rangerId,
                archetype = archetype,
                weaponRole = OptionBWeaponVisualRole.BLADE_SLASH,
                basicCue = cue,
                weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
                uniqueCue = cue,
                ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
                idleSparkCue = cue,
                attackPosture = animProfile.attackPosture,
                movementStyle = animProfile.movementStyle,
                idleFlourish = animProfile.idleFlourish,
                victoryPoseVariant = animProfile.victoryPoseVariant,
                durationScale = animProfile.rhythmScale,
            )
        }

        // Suit-form & alternate weapon overrides preserve distinct combat flavor
        return when {
            suitFormId == "suit_mmpr_red_dragon_shield" -> base.copy(
                blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
                ultimateCue = HdVfxCueType.RANGER_SOLAR_SEAL,
                idleSparkCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            )
            suitFormId == "suit_mmpr_blue_metallic" -> base.copy(
                weaponCue = HdVfxCueType.RANGER_THUNDER_ARC,
                ultimateCue = HdVfxCueType.RANGER_THUNDER_ARC,
                idleSparkCue = HdVfxCueType.RANGER_THUNDER_ARC,
            )
            suitFormId == "suit_mmpr_pink_metallic" -> base.copy(
                weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
                uniqueCue = HdVfxCueType.RANGER_SONIC_RING,
                idleSparkCue = HdVfxCueType.RANGER_SONIC_RING,
            )
            suitFormId == "suit_mmpr_white_metallic" -> base.copy(
                uniqueCue = HdVfxCueType.RANGER_SOLAR_SEAL,
                ultimateCue = HdVfxCueType.RANGER_SOLAR_SEAL,
                idleSparkCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            )
            suitFormId == "suit_overdrive_blue_battlizer" -> base.copy(
                basicCue = HdVfxCueType.RANGER_SONIC_RING,
                uniqueCue = HdVfxCueType.RANGER_SOLAR_SEAL,
                ultimateCue = HdVfxCueType.RANGER_WIND_CYCLONE,
                idleSparkCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            )
            suitFormId == "suit_phantom_invisible" -> base.copy(
                basicCue = HdVfxCueType.RANGER_SHADOW_SLASH,
                uniqueCue = HdVfxCueType.RANGER_SHADOW_SLASH,
                blockCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            )
            suitFormId == "suit_ninja_crimson_plate" -> base.copy(
                archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
                basicCue = HdVfxCueType.RANGER_THUNDER_ARC,
                weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
                uniqueCue = HdVfxCueType.RANGER_THUNDER_ARC,
                ultimateCue = HdVfxCueType.RANGER_PYRO_FLARE,
                idleSparkCue = HdVfxCueType.RANGER_THUNDER_ARC,
            )
            suitFormId == "suit_ninja_navy_plate" -> base.copy(
                archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
                basicCue = HdVfxCueType.RANGER_THUNDER_ARC,
                weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
                uniqueCue = HdVfxCueType.RANGER_THUNDER_ARC,
                ultimateCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
                idleSparkCue = HdVfxCueType.RANGER_THUNDER_ARC,
            )
            suitFormId == "suit_mystic_green_legend" -> base.copy(
                archetype = HdRangerChoreoArchetype.LANCE_POLEARM,
                basicCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
                weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
                uniqueCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
                ultimateCue = HdVfxCueType.RANGER_SOLAR_SEAL,
                blockCue = HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK,
                modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
                idleSparkCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            )
            suitFormId == "suit_mystic_blue_legend" -> base.copy(
                archetype = HdRangerChoreoArchetype.LANCE_POLEARM,
                basicCue = HdVfxCueType.RANGER_HYDRO_WAVE,
                weaponCue = HdVfxCueType.RANGER_HYDRO_WAVE,
                uniqueCue = HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK,
                ultimateCue = HdVfxCueType.RANGER_HYDRO_WAVE,
                blockCue = HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK,
                modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
                idleSparkCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            )
            suitFormId == "suit_mystic_red_legend" -> base.copy(
                archetype = HdRangerChoreoArchetype.LANCE_POLEARM,
                basicCue = HdVfxCueType.RANGER_PYRO_FLARE,
                weaponCue = HdVfxCueType.RANGER_SOLAR_SEAL,
                uniqueCue = HdVfxCueType.RANGER_PYRO_FLARE,
                ultimateCue = HdVfxCueType.RANGER_SOLAR_SEAL,
                blockCue = HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK,
                modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
                idleSparkCue = HdVfxCueType.RANGER_PYRO_FLARE,
            )
            suitFormId?.endsWith("_super") == true -> base.copy(
                ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
                idleSparkCue = base.modeTransformCue,
            )
            equippedAlternateWeaponId != null && equippedAlternateWeaponId.contains("blaster") -> base.copy(
                weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            )
            else -> base
        }
    }

    /**
     * Normalized VFX emission anchor `(x, y)` within a 0..1 square sprite footprint centered at
     * `(0.5, 0.5)` so both local sprite cues and [com.example.combat.vfx.HdPixelVfxCanvasRenderer]
     * track windup, forward slash/shot extension, and recovery identically.
     */
    fun computeVfxAnchorNormalized(
        state: HdRangerAnimState,
        phase: Float,
        profile: OptionBRangerChoreoProfile,
    ): Offset {
        val p = phase.coerceIn(0f, 1f)
        return when (state) {
            HdRangerAnimState.STANDARD_IDLE,
            HdRangerAnimState.BATTLE_IDLE,
            -> {
                val bob = sin(p * 2.0 * PI).toFloat()
                Offset(0.52f + 0.05f * bob, 0.48f - 0.04f * cos(p * 2.0 * PI).toFloat())
            }
            HdRangerAnimState.BLOCK_REACTION -> {
                val brace = sin(p * PI).toFloat()
                Offset(0.60f + brace * 0.08f, 0.48f - brace * 0.06f)
            }
            HdRangerAnimState.HIT_REACTION -> {
                val recoil = sin(p * PI).toFloat()
                Offset(0.45f - 0.06f * recoil, 0.48f + 0.04f * p)
            }
            HdRangerAnimState.VICTORY -> {
                val flourish = sin(p * PI).toFloat()
                when (profile.victoryPoseVariant) {
                    Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH -> Offset(0.62f + 0.14f * flourish, 0.30f - 0.06f * flourish)
                    Hd2dVictoryPoseVariant.POLEARM_PLANT -> Offset(0.58f + 0.08f * flourish, 0.28f - 0.05f * flourish)
                    else -> Offset(0.54f + 0.12f * flourish, 0.28f - 0.08f * flourish)
                }
            }
            HdRangerAnimState.DEFEAT -> Offset(0.48f, 0.56f + p * 0.10f)
            HdRangerAnimState.MODE_TRANSFORM -> Offset(
                0.50f + 0.10f * sin(p * 2.0 * PI).toFloat(),
                0.54f - 0.16f * sin(p * PI).toFloat(),
            )
            HdRangerAnimState.ENTRANCE -> {
                val arrival = sin(p * PI).toFloat()
                Offset(0.42f + p * 0.14f, 0.36f + (1f - arrival) * 0.16f)
            }
            HdRangerAnimState.ROLL_CALL -> {
                val flourish = sin(p * PI).toFloat()
                Offset(0.54f + 0.14f * flourish, 0.30f - 0.08f * flourish)
            }
            HdRangerAnimState.BASIC_GRID_ATTACK,
            HdRangerAnimState.WEAPON_ATTACK,
            HdRangerAnimState.UNIQUE_ABILITY,
            HdRangerAnimState.ULTIMATE_ABILITY,
            HdRangerAnimState.COMBO_SEQUENCE,
            -> when (profile.archetype) {
                HdRangerChoreoArchetype.SWORDSMAN_SLASH -> {
                    val swing = sin(p * PI).toFloat()
                    Offset((0.38f + p * 0.48f).coerceIn(0.32f, 0.88f), (0.26f + p * 0.34f - swing * 0.08f).coerceIn(0.24f, 0.68f))
                }
                HdRangerChoreoArchetype.HEAVY_AXE_HAMMER -> {
                    val x = (0.36f + p * 0.50f).coerceIn(0.30f, 0.88f)
                    val y = if (p < 0.36f) 0.24f + p * 0.20f else (0.28f + (p - 0.36f) * 0.62f).coerceIn(0.24f, 0.72f)
                    Offset(x, y)
                }
                HdRangerChoreoArchetype.LANCE_POLEARM -> {
                    val thrust = sin(p * PI).toFloat()
                    Offset((0.40f + thrust * 0.48f).coerceIn(0.36f, 0.90f), 0.48f - thrust * 0.06f)
                }
                HdRangerChoreoArchetype.BLASTER_MARKSMAN -> {
                    val kick = if (p in 0.36f..0.72f) sin((p - 0.36f) * 3.0 * PI).toFloat() * 0.04f else 0f
                    Offset(0.68f + (p * 0.18f).coerceAtMost(0.18f) - kick, 0.42f - kick * 0.5f)
                }
                HdRangerChoreoArchetype.SONIC_FIN_PSIONIC -> {
                    Offset((0.48f + p * 0.36f).coerceIn(0.44f, 0.86f), 0.42f + 0.08f * sin(p * 2.0 * PI).toFloat())
                }
                HdRangerChoreoArchetype.MARTIAL_STRIKER,
                HdRangerChoreoArchetype.VEHICLE_CYCLE,
                -> {
                    val snap = sin(p * PI).toFloat()
                    Offset(0.44f + snap * 0.42f, 0.50f - snap * 0.10f)
                }
            }
        }
    }

    fun computeMotionFrame(
        state: HdRangerAnimState,
        phase: Float,
        profile: OptionBRangerChoreoProfile,
        victoryVariant: Hd2dVictoryPoseVariant = profile.victoryPoseVariant,
    ): OptionBMotionFrame {
        val p = ((phase % 1f) + 1f) % 1f
        val clamped = phase.coerceIn(0f, 1f)
        val wave = sin(p * 2.0 * PI).toFloat()
        val cosW = cos(p * 2.0 * PI).toFloat()

        return when (state) {
            HdRangerAnimState.STANDARD_IDLE -> {
                val flourishBump = if (p in 0.62f..0.82f) sin(((p - 0.62f) / 0.20f) * PI).toFloat() else 0f
                OptionBMotionFrame(
                    state = state,
                    offsetX = cosW * 0.8f,
                    offsetY = -wave * 1.4f - flourishBump * 1.2f,
                    tiltDeg = wave * 1.1f + flourishBump * 1.8f,
                    scaleX = 1f - wave * 0.008f,
                    scaleY = 1f + wave * 0.012f,
                    weaponSwingDeg = 0f,
                    weaponOffsetNormX = 0.18f,
                    weaponOffsetNormY = 0.04f,
                    weaponAlpha = 0f,
                    showAfterimage = false,
                    afterimageOffsetX = 0f,
                    afterimageOffsetY = 0f,
                    afterimageAlpha = 0f,
                    activeCue = if (flourishBump > 0.35f) profile.idleSparkCue else HdVfxCueType.NONE,
                    cueIntensity = flourishBump * 0.42f,
                )
            }
            HdRangerAnimState.BATTLE_IDLE -> {
                val bounceAmp = when (profile.movementStyle) {
                    RangerMovementStyle.ACROBATIC_LEAP, RangerMovementStyle.BEAST_POUNCE -> 2.4f
                    RangerMovementStyle.MYSTIC_DRIFT -> 2.8f
                    RangerMovementStyle.HEAVY_STOMP -> 1.2f
                    else -> 1.9f
                }
                val baseCrouchY = if (profile.movementStyle == RangerMovementStyle.SHINOBI_BLINK) 2.2f else 0f
                OptionBMotionFrame(
                    state = state,
                    offsetX = 1.4f + cosW * 1.8f,
                    offsetY = baseCrouchY - abs(wave) * bounceAmp,
                    tiltDeg = 2.4f + wave * 2.0f,
                    scaleX = 1f + abs(wave) * 0.015f,
                    scaleY = 1f - abs(wave) * 0.018f,
                    weaponSwingDeg = wave * 4f,
                    weaponOffsetNormX = 0.20f,
                    weaponOffsetNormY = -0.04f,
                    weaponAlpha = 0f,
                    showAfterimage = false,
                    afterimageOffsetX = 0f,
                    afterimageOffsetY = 0f,
                    afterimageAlpha = 0f,
                    activeCue = if (p in 0.32f..0.54f) profile.idleSparkCue else HdVfxCueType.NONE,
                    cueIntensity = 0.44f,
                )
            }
            HdRangerAnimState.BASIC_GRID_ATTACK,
            HdRangerAnimState.WEAPON_ATTACK,
            HdRangerAnimState.UNIQUE_ABILITY,
            HdRangerAnimState.ULTIMATE_ABILITY,
            -> {
                val isUlt = state == HdRangerAnimState.ULTIMATE_ABILITY
                val isUnique = state == HdRangerAnimState.UNIQUE_ABILITY
                val isWeapon = state == HdRangerAnimState.WEAPON_ATTACK
                val lungeGain = when {
                    isUlt -> 24f
                    isUnique -> 20f
                    isWeapon -> 17f
                    else -> 15f
                }
                val (ox, oy, tilt, sx, sy) = when {
                    clamped < 0.20f -> {
                        val t = clamped / 0.20f
                        val e = sin(t * PI * 0.5).toFloat()
                        listOf(-9f * e, 2.8f * e, -8.5f * e, 1f + 0.05f * e, 1f - 0.05f * e)
                    }
                    clamped < 0.56f -> {
                        val t = (clamped - 0.20f) / 0.36f
                        val drive = sin(t * PI * 0.5).toFloat()
                        val airLift = if (isUlt || isUnique) -7.5f * sin(t * PI).toFloat() else -2.5f * sin(t * PI).toFloat()
                        listOf(-9f + (9f + lungeGain) * drive, airLift, -8.5f + 19.5f * drive, 1.05f + 0.04f * sin(t * PI).toFloat(), 0.96f + 0.05f * drive)
                    }
                    clamped < 0.80f -> {
                        val t = (clamped - 0.56f) / 0.24f
                        listOf(lungeGain * (1f - 0.45f * t), 1.4f * t, 11f - 5f * t, 1.02f - 0.01f * t, 0.99f)
                    }
                    else -> {
                        val t = (clamped - 0.80f) / 0.20f
                        val rem = 1f - sin(t * PI * 0.5).toFloat()
                        listOf(lungeGain * 0.55f * rem, 1.4f * rem, 2.4f + 3.6f * rem, 1f + 0.01f * rem, 1f - 0.01f * rem)
                    }
                }
                val wFade = sin(clamped * PI).toFloat().coerceIn(0f, 1f)
                val showWeapon = isWeapon || isUnique || isUlt
                val (wDeg, wx, wy) = computeWeaponMotion(profile.attackPosture, clamped)
                val activeCue = when {
                    clamped < 0.16f -> HdVfxCueType.NONE
                    clamped < 0.34f -> profile.idleSparkCue
                    clamped < 0.72f -> when {
                        isUlt -> profile.ultimateCue
                        isUnique -> profile.uniqueCue
                        isWeapon -> profile.weaponCue
                        else -> profile.basicCue
                    }
                    clamped < 0.86f -> HdVfxCueType.RANGER_IMPACT_FLASH
                    else -> HdVfxCueType.NONE
                }
                OptionBMotionFrame(
                    state = state,
                    offsetX = ox,
                    offsetY = oy,
                    tiltDeg = tilt,
                    scaleX = sx,
                    scaleY = sy,
                    weaponSwingDeg = wDeg,
                    weaponOffsetNormX = wx,
                    weaponOffsetNormY = wy,
                    weaponAlpha = if (showWeapon) (wFade * 0.94f) else 0f,
                    showAfterimage = clamped in 0.20f..0.68f,
                    afterimageOffsetX = ox - 12f,
                    afterimageOffsetY = oy + 1.5f,
                    afterimageAlpha = if (isUlt) 0.42f else 0.30f,
                    activeCue = activeCue,
                    cueIntensity = if (clamped in 0.34f..0.72f) 1.0f else 0.68f,
                )
            }
            HdRangerAnimState.COMBO_SEQUENCE -> {
                val b1 = if (clamped in 0.12f..0.38f) sin(((clamped - 0.12f) / 0.26f) * PI).toFloat() else 0f
                val b2 = if (clamped in 0.38f..0.64f) sin(((clamped - 0.38f) / 0.26f) * PI).toFloat() else 0f
                val b3 = if (clamped in 0.64f..0.92f) sin(((clamped - 0.64f) / 0.28f) * PI).toFloat() else 0f
                val strike = maxOf(b1, b2, b3)
                val (wDeg, wx, wy) = computeWeaponMotion(profile.attackPosture, (clamped * 3f) % 1f)
                val cue = when {
                    b3 > 0.25f -> profile.ultimateCue
                    b2 > 0.25f -> profile.weaponCue
                    b1 > 0.25f -> profile.basicCue
                    else -> HdVfxCueType.NONE
                }
                OptionBMotionFrame(
                    state = state,
                    offsetX = 4f + b1 * 12f + b2 * 16f + b3 * 22f,
                    offsetY = -strike * 4.5f,
                    tiltDeg = 4f + strike * 10f - b2 * 4f,
                    scaleX = 1f + strike * 0.06f,
                    scaleY = 1f - strike * 0.03f,
                    weaponSwingDeg = wDeg,
                    weaponOffsetNormX = wx,
                    weaponOffsetNormY = wy,
                    weaponAlpha = strike * 0.90f,
                    showAfterimage = strike > 0.35f,
                    afterimageOffsetX = -10f * strike,
                    afterimageOffsetY = 0f,
                    afterimageAlpha = 0.36f * strike,
                    activeCue = cue,
                    cueIntensity = if (b3 > 0.3f) 1.0f else 0.88f,
                )
            }
            HdRangerAnimState.BLOCK_REACTION -> {
                val brace = sin(clamped * PI).toFloat()
                OptionBMotionFrame(
                    state = state,
                    offsetX = -5f * brace,
                    offsetY = 2.6f * brace,
                    tiltDeg = -4.5f * brace,
                    scaleX = 1f + 0.05f * brace,
                    scaleY = 1f - 0.05f * brace,
                    weaponSwingDeg = -28f * brace,
                    weaponOffsetNormX = 0.20f,
                    weaponOffsetNormY = -0.06f,
                    weaponAlpha = brace * 0.85f,
                    showAfterimage = false,
                    afterimageOffsetX = 0f,
                    afterimageOffsetY = 0f,
                    afterimageAlpha = 0f,
                    activeCue = if (clamped in 0.10f..0.90f) profile.blockCue else HdVfxCueType.NONE,
                    cueIntensity = 0.92f,
                )
            }
            HdRangerAnimState.HIT_REACTION -> {
                val recoil = sin(clamped * PI).toFloat()
                OptionBMotionFrame(
                    state = state,
                    offsetX = -12f * recoil,
                    offsetY = -2.2f * recoil,
                    tiltDeg = -10.5f * recoil,
                    scaleX = 1f + 0.06f * recoil,
                    scaleY = 1f - 0.06f * recoil,
                    weaponSwingDeg = 0f,
                    weaponOffsetNormX = 0.16f,
                    weaponOffsetNormY = 0f,
                    weaponAlpha = 0f,
                    showAfterimage = false,
                    afterimageOffsetX = 0f,
                    afterimageOffsetY = 0f,
                    afterimageAlpha = 0f,
                    activeCue = if (clamped < 0.38f) HdVfxCueType.RANGER_IMPACT_FLASH else HdVfxCueType.NONE,
                    cueIntensity = recoil * 0.90f,
                )
            }
            HdRangerAnimState.VICTORY -> {
                val crest = sin(clamped * PI).toFloat()
                val baseTilt = when (victoryVariant) {
                    Hd2dVictoryPoseVariant.LEADER_SALUTE -> -4.5f
                    Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH -> -2.5f
                    Hd2dVictoryPoseVariant.POLEARM_PLANT -> 2.0f
                    Hd2dVictoryPoseVariant.DUAL_STRIKE -> 4.0f
                    Hd2dVictoryPoseVariant.GUARD_STANCE -> -1.5f
                    Hd2dVictoryPoseVariant.MARTIAL_CREST -> -3.5f
                }
                val cue = when {
                    clamped in 0.18f..0.38f -> profile.weaponCue
                    clamped in 0.38f..0.90f -> profile.victoryCue
                    else -> HdVfxCueType.NONE
                }
                OptionBMotionFrame(
                    state = state,
                    offsetX = 1.5f * crest,
                    offsetY = -3.8f * crest,
                    tiltDeg = baseTilt * crest + wave * 1.2f,
                    scaleX = 1.04f,
                    scaleY = 1.04f + crest * 0.02f,
                    weaponSwingDeg = when (victoryVariant) {
                        Hd2dVictoryPoseVariant.LEADER_SALUTE -> -36f * crest
                        Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH -> -52f * crest
                        Hd2dVictoryPoseVariant.POLEARM_PLANT -> 14f * crest
                        else -> -24f * crest
                    },
                    weaponOffsetNormX = 0.24f,
                    weaponOffsetNormY = -0.18f,
                    weaponAlpha = if (profile.weaponRole != OptionBWeaponVisualRole.MARTIAL_CLAW_FIST) crest * 0.92f else 0f,
                    showAfterimage = false,
                    afterimageOffsetX = 0f,
                    afterimageOffsetY = 0f,
                    afterimageAlpha = 0f,
                    activeCue = cue,
                    cueIntensity = if (clamped in 0.38f..0.75f) 0.96f else 0.72f,
                )
            }
            HdRangerAnimState.DEFEAT -> {
                val slump = sin(clamped * PI * 0.5).toFloat()
                OptionBMotionFrame(
                    state = state,
                    offsetX = -6f * slump,
                    offsetY = 5.5f * slump,
                    tiltDeg = -13f * slump,
                    scaleX = 1f - 0.06f * slump,
                    scaleY = 1f - 0.12f * slump,
                    weaponSwingDeg = 0f,
                    weaponOffsetNormX = 0.16f,
                    weaponOffsetNormY = 0.10f,
                    weaponAlpha = 0f,
                    showAfterimage = false,
                    afterimageOffsetX = 0f,
                    afterimageOffsetY = 0f,
                    afterimageAlpha = 0f,
                    activeCue = if (clamped <= 0.15f) HdVfxCueType.RANGER_IMPACT_FLASH else HdVfxCueType.NONE,
                    cueIntensity = 0.65f,
                )
            }
            HdRangerAnimState.MODE_TRANSFORM -> {
                val surge = sin(clamped * PI).toFloat()
                val cue = when {
                    clamped < 0.22f -> profile.idleSparkCue
                    clamped < 0.68f -> profile.modeTransformCue
                    else -> profile.ultimateCue
                }
                OptionBMotionFrame(
                    state = state,
                    offsetX = 0f,
                    offsetY = -8.5f * surge,
                    tiltDeg = wave * 4f,
                    scaleX = 1f + 0.05f * surge,
                    scaleY = 1f + 0.06f * surge,
                    weaponSwingDeg = -45f * surge,
                    weaponOffsetNormX = 0.22f,
                    weaponOffsetNormY = -0.18f,
                    weaponAlpha = surge * 0.88f,
                    showAfterimage = surge > 0.3f,
                    afterimageOffsetX = 0f,
                    afterimageOffsetY = -12f * surge,
                    afterimageAlpha = 0.40f * surge,
                    activeCue = cue,
                    cueIntensity = 0.75f + 0.25f * surge,
                )
            }
            HdRangerAnimState.ENTRANCE -> {
                val drop = (1f - clamped).coerceIn(0f, 1f)
                val landBounce = if (clamped in 0.38f..0.68f) sin(((clamped - 0.38f) / 0.30f) * PI).toFloat() else 0f
                val cue = when {
                    clamped < 0.32f -> profile.idleSparkCue
                    clamped < 0.68f -> profile.basicCue
                    else -> profile.victoryCue
                }
                OptionBMotionFrame(
                    state = state,
                    offsetX = -18f * drop,
                    offsetY = -22f * drop * drop + 3.2f * landBounce,
                    tiltDeg = -6f * drop + 2.5f * landBounce,
                    scaleX = 1f + 0.06f * landBounce,
                    scaleY = 1f - 0.06f * landBounce + 0.05f * drop,
                    weaponSwingDeg = -20f * drop,
                    weaponOffsetNormX = 0.20f,
                    weaponOffsetNormY = -0.06f,
                    weaponAlpha = 0f,
                    showAfterimage = clamped < 0.45f,
                    afterimageOffsetX = -26f * drop,
                    afterimageOffsetY = -28f * drop * drop,
                    afterimageAlpha = 0.38f * drop,
                    activeCue = cue,
                    cueIntensity = 0.68f + 0.28f * landBounce,
                )
            }
            HdRangerAnimState.ROLL_CALL -> {
                val crest = sin(clamped * PI).toFloat()
                val cue = when {
                    clamped < 0.28f -> profile.idleSparkCue
                    clamped < 0.56f -> profile.weaponCue
                    else -> profile.victoryCue
                }
                OptionBMotionFrame(
                    state = state,
                    offsetX = 2.5f * crest,
                    offsetY = -4.2f * crest,
                    tiltDeg = -4.0f * crest + wave * 1.4f,
                    scaleX = 1.03f + 0.02f * crest,
                    scaleY = 1.03f + 0.03f * crest,
                    weaponSwingDeg = -32f * crest,
                    weaponOffsetNormX = 0.22f,
                    weaponOffsetNormY = -0.14f,
                    weaponAlpha = 0f,
                    showAfterimage = crest > 0.55f,
                    afterimageOffsetX = -5f * crest,
                    afterimageOffsetY = -4f * crest,
                    afterimageAlpha = 0.26f * crest,
                    activeCue = cue,
                    cueIntensity = 0.72f + 0.26f * crest,
                )
            }
        }
    }

    private fun computeWeaponMotion(
        posture: RangerAttackPosture,
        p: Float,
    ): Triple<Float, Float, Float> {
        val swing = sin(p * PI).toFloat()
        return when (posture) {
            RangerAttackPosture.OVERHEAD_CLEAVE -> Triple(-72f + p * 145f, 0.18f + p * 0.16f, -0.22f + p * 0.28f)
            RangerAttackPosture.RISING_SLASH -> Triple(45f - p * 125f, 0.20f + swing * 0.14f, 0.14f - p * 0.34f)
            RangerAttackPosture.PIERCING_LUNGE -> Triple(-8f + swing * 10f, 0.14f + swing * 0.24f, -0.04f)
            RangerAttackPosture.SNAP_SHOT -> Triple(-12f * swing, 0.24f + swing * 0.10f, -0.06f)
            RangerAttackPosture.HEAVY_SLAM -> Triple(-60f + p * 155f, 0.20f + p * 0.14f, -0.24f + p * 0.36f)
            RangerAttackPosture.ARCANE_CAST -> Triple(-35f * sin(p * 2.0 * PI).toFloat(), 0.22f, -0.14f - 0.08f * swing)
            RangerAttackPosture.CYCLONE_SPIN -> Triple(-180f + p * 360f, 0.22f * cos(p * 2.0 * PI).toFloat() + 0.14f, -0.08f)
            RangerAttackPosture.DUAL_BARRAGE -> Triple(-24f + 48f * sin(p * 3.0 * PI).toFloat(), 0.22f + swing * 0.12f, -0.06f)
        }
    }

    /**
     * Renders Option B speed-afterimages, dynamic isolated signature weapon arc/thrust overlays,
     * and `#05070C`-outlined pixel-snapped VFX cues anchored along the Ranger's live pose trajectory.
     */
    fun DrawScope.drawChoreographyOverlaysAndAfterimages(
        bitmap: ImageBitmap?,
        weaponBitmap: ImageBitmap?,
        motion: OptionBMotionFrame,
        profile: OptionBRangerChoreoProfile,
        drawCenterX: Float,
        drawCenterY: Float,
        drawWidthPx: Float,
        drawHeightPx: Float = drawWidthPx,
        footPivot: Offset,
        spriteBoundsCenterOffsetY: Float,
        primaryColor: Color,
        accentColor: Color,
        phase: Float,
        alpha: Float,
        flipHorizontal: Boolean,
        drawAfterimagesOnly: Boolean,
    ) {
        if (drawAfterimagesOnly) {
            if (bitmap != null && motion.showAfterimage && motion.afterimageAlpha > 0.02f) {
                val echoCenterX = drawCenterX + motion.afterimageOffsetX * (drawWidthPx / 94f)
                val echoCenterY = drawCenterY + motion.afterimageOffsetY * (drawHeightPx / 94f)
                withTransform({
                    if (flipHorizontal) scale(scaleX = -1f, scaleY = 1f, pivot = footPivot)
                }) {
                    drawApprovedPixelAsset(
                        bitmap = bitmap,
                        centerX = echoCenterX,
                        centerY = echoCenterY,
                        drawWidthPx = drawWidthPx,
                        drawHeightPx = drawHeightPx,
                        alpha = motion.afterimageAlpha * alpha,
                        colorFilter = ColorFilter.tint(primaryColor.copy(alpha = 0.62f), BlendMode.SrcAtop),
                    )
                }
            }
            return
        }

        // Dynamic isolated signature weapon energy projection during weapon attacks, ultimates, combos & victory
        if (weaponBitmap != null && motion.weaponAlpha > 0.05f && alpha > 0.02f) {
            val weaponDrawSize = minOf(drawWidthPx, drawHeightPx) * 0.36f
            val wx = drawCenterX + motion.weaponOffsetNormX * drawWidthPx
            val wy = drawCenterY + spriteBoundsCenterOffsetY + motion.weaponOffsetNormY * drawHeightPx
            withTransform({
                if (flipHorizontal) scale(scaleX = -1f, scaleY = 1f, pivot = footPivot)
                rotate(degrees = motion.weaponSwingDeg, pivot = Offset(wx, wy))
            }) {
                drawApprovedPixelAsset(
                    bitmap = weaponBitmap,
                    centerX = wx,
                    centerY = wy,
                    drawWidthPx = weaponDrawSize,
                    drawHeightPx = weaponDrawSize,
                    alpha = (motion.weaponAlpha * 0.88f) * alpha,
                    colorFilter = ColorFilter.tint(primaryColor.copy(alpha = 0.32f), BlendMode.SrcAtop),
                )
            }
        }

        // Local pixel-snapped VFX cue anchored to live windup/impact/follow-through coordinates
        if (motion.activeCue != HdVfxCueType.NONE && motion.cueIntensity > 0.04f && alpha > 0.05f) {
            val norm = computeVfxAnchorNormalized(motion.state, phase, profile)
            val cellLeft = drawCenterX - drawWidthPx * 0.5f
            val cellTop = drawCenterY - drawHeightPx * 0.5f
            val cueAnchor = Offset(
                x = cellLeft + drawWidthPx * norm.x,
                y = cellTop + drawHeightPx * norm.y,
            )
            drawRangerChoreographyVfxCue(
                cue = motion.activeCue,
                anchor = cueAnchor,
                drawWidthPx = drawWidthPx,
                primaryColor = primaryColor,
                accentColor = if (motion.state == HdRangerAnimState.BLOCK_REACTION) CyberCyan else accentColor,
                intensity = (motion.cueIntensity * alpha).coerceIn(0f, 1f),
                phase = phase,
                flipHorizontal = flipHorizontal,
                flipPivot = footPivot,
            )
        }
    }
}
