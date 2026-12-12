package com.example.ui.hd2d.anim

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Shared dynamic choreography archetypes & trajectory curves that bring every Tier B Ranger
 * sprite-sheet package up to Mystic Red's kinetic fluidity (16-24 FPS combat rhythm, fast impact
 * peak frames, moving per-frame `(vfxAnchorX, vfxAnchorY)` paths, elemental/weapon VFX cues, and
 * synthesized 12-state secondary combat sequences) without modifying locked PNG atlases or
 * mutating `pkg.sequences` map keys validated by tests.
 */
enum class HdRangerChoreoArchetype {
    SWORDSMAN_SLASH,
    HEAVY_AXE_HAMMER,
    LANCE_POLEARM,
    BLASTER_MARKSMAN,
    SONIC_FIN_PSIONIC,
    MARTIAL_STRIKER,
    VEHICLE_CYCLE,
}

data class HdRangerPackageChoreoSpec(
    val archetype: HdRangerChoreoArchetype,
    val basicCue: HdVfxCueType,
    val weaponCue: HdVfxCueType,
    val uniqueCue: HdVfxCueType,
    val ultimateCue: HdVfxCueType,
    val blockCue: HdVfxCueType = HdVfxCueType.RANGER_AEGIS_BARRIER,
    val victoryCue: HdVfxCueType = HdVfxCueType.RANGER_VICTORY_SHINE,
    val modeTransformCue: HdVfxCueType = HdVfxCueType.RANGER_MODE_TRANSFORM_FLASH,
    val attackDurationScale: Float = 0.72f,
    val idleSparkCue: HdVfxCueType = HdVfxCueType.RANGER_GRID_SPARK,
)

object HdRangerChoreoHelper {

    fun specForPackage(entityId: String): HdRangerPackageChoreoSpec? = specsByEntityId[entityId]

    private val specsByEntityId: Map<String, HdRangerPackageChoreoSpec> = mapOf(
        // MMPR Green
        "mmpr_green" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.MARTIAL_STRIKER,
            basicCue = HdVfxCueType.RANGER_GRID_SPARK,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_MELODY_WAVE,
            ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            attackDurationScale = 1.0f, // already high-fluidity 20-24 FPS
        ),
        "suit_mmpr_green_metallic" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.MARTIAL_STRIKER,
            basicCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_MELODY_WAVE,
            ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            attackDurationScale = 1.0f,
        ),
        "mmpr_red" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            basicCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_PYRO_FLARE,
            ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackDurationScale = 0.72f,
            idleSparkCue = HdVfxCueType.RANGER_PYRO_FLARE,
        ),
        "suit_mmpr_red_dragon_shield" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            basicCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            ultimateCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackDurationScale = 0.70f,
            idleSparkCue = HdVfxCueType.RANGER_SOLAR_SEAL,
        ),
        "mmpr_blue" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.LANCE_POLEARM,
            basicCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            weaponCue = HdVfxCueType.RANGER_THUNDER_ARC,
            uniqueCue = HdVfxCueType.RANGER_THUNDER_ARC,
            ultimateCue = HdVfxCueType.RANGER_THUNDER_ARC,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            modeTransformCue = HdVfxCueType.RANGER_THUNDER_ARC,
            attackDurationScale = 0.72f,
            idleSparkCue = HdVfxCueType.RANGER_HYDRO_WAVE,
        ),
        "suit_mmpr_blue_metallic" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.LANCE_POLEARM,
            basicCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            weaponCue = HdVfxCueType.RANGER_THUNDER_ARC,
            uniqueCue = HdVfxCueType.RANGER_THUNDER_ARC,
            ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            modeTransformCue = HdVfxCueType.RANGER_THUNDER_ARC,
            attackDurationScale = 0.70f,
            idleSparkCue = HdVfxCueType.RANGER_THUNDER_ARC,
        ),
        "mmpr_pink" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
            basicCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            ultimateCue = HdVfxCueType.RANGER_LASER_BOLT,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackDurationScale = 0.70f,
            idleSparkCue = HdVfxCueType.RANGER_WIND_CYCLONE,
        ),
        "suit_mmpr_pink_metallic" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
            basicCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_SONIC_RING,
            ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackDurationScale = 0.68f,
            idleSparkCue = HdVfxCueType.RANGER_SONIC_RING,
        ),
        "mmpr_white" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            basicCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_LASER_BOLT,
            ultimateCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackDurationScale = 0.70f,
            idleSparkCue = HdVfxCueType.RANGER_SOLAR_SEAL,
        ),
        "suit_mmpr_white_metallic" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            basicCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_LASER_BOLT,
            ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackDurationScale = 0.68f,
            idleSparkCue = HdVfxCueType.RANGER_SOLAR_SEAL,
        ),

        // Ninja Storm Thunder Academy
        "ninja_crimson" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
            basicCue = HdVfxCueType.RANGER_THUNDER_ARC,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_THUNDER_ARC,
            ultimateCue = HdVfxCueType.RANGER_PYRO_FLARE,
            blockCue = HdVfxCueType.RANGER_THUNDER_ARC,
            attackDurationScale = 0.74f,
            idleSparkCue = HdVfxCueType.RANGER_THUNDER_ARC,
        ),
        "ninja_navy" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.HEAVY_AXE_HAMMER,
            basicCue = HdVfxCueType.RANGER_THUNDER_ARC,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_THUNDER_ARC,
            ultimateCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            attackDurationScale = 0.76f,
            idleSparkCue = HdVfxCueType.RANGER_THUNDER_ARC,
        ),
        "suit_ninja_crimson_plate" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
            basicCue = HdVfxCueType.RANGER_THUNDER_ARC,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_THUNDER_ARC,
            ultimateCue = HdVfxCueType.RANGER_PYRO_FLARE,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            modeTransformCue = HdVfxCueType.RANGER_THUNDER_ARC,
            attackDurationScale = 0.68f,
            idleSparkCue = HdVfxCueType.RANGER_THUNDER_ARC,
        ),
        "suit_ninja_navy_plate" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
            basicCue = HdVfxCueType.RANGER_THUNDER_ARC,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_THUNDER_ARC,
            ultimateCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            modeTransformCue = HdVfxCueType.RANGER_THUNDER_ARC,
            attackDurationScale = 0.70f,
            idleSparkCue = HdVfxCueType.RANGER_THUNDER_ARC,
        ),

        // Ninja Storm Wind & Samurai
        "ninja_red" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
            basicCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_PYRO_FLARE,
            ultimateCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            blockCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            attackDurationScale = 0.70f,
            idleSparkCue = HdVfxCueType.RANGER_WIND_CYCLONE,
        ),
        "ninja_blue" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.SONIC_FIN_PSIONIC,
            basicCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            weaponCue = HdVfxCueType.RANGER_SONIC_RING,
            uniqueCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            ultimateCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            blockCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            attackDurationScale = 0.68f,
            idleSparkCue = HdVfxCueType.RANGER_HYDRO_WAVE,
        ),
        "ninja_yellow" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.HEAVY_AXE_HAMMER,
            basicCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            weaponCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            uniqueCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            attackDurationScale = 0.78f,
        ),
        "ninja_green" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            basicCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            ultimateCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackDurationScale = 0.68f,
            idleSparkCue = HdVfxCueType.RANGER_WIND_CYCLONE,
        ),
        "ninja_green_super" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            basicCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            ultimateCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackDurationScale = 0.64f,
            idleSparkCue = HdVfxCueType.RANGER_SOLAR_SEAL,
        ),

        // Turbo Squadron
        "turbo_red" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            basicCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_THUNDER_ARC,
            uniqueCue = HdVfxCueType.RANGER_PYRO_FLARE,
            ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
            attackDurationScale = 0.68f,
            idleSparkCue = HdVfxCueType.RANGER_PYRO_FLARE,
        ),
        "turbo_blue" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
            basicCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            ultimateCue = HdVfxCueType.RANGER_LASER_BOLT,
            attackDurationScale = 0.66f,
        ),
        "turbo_green" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.HEAVY_AXE_HAMMER,
            basicCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_THUNDER_ARC,
            ultimateCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            attackDurationScale = 0.74f,
        ),
        "turbo_yellow" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.MARTIAL_STRIKER,
            basicCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            weaponCue = HdVfxCueType.RANGER_IMPACT_FLASH,
            uniqueCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
            attackDurationScale = 0.66f,
        ),
        "turbo_pink" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
            basicCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            weaponCue = HdVfxCueType.RANGER_SONIC_RING,
            uniqueCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            ultimateCue = HdVfxCueType.RANGER_PYRO_FLARE,
            attackDurationScale = 0.66f,
        ),
        "turbo_blue_centurion" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
            basicCue = HdVfxCueType.RANGER_LASER_BOLT,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            ultimateCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            attackDurationScale = 0.74f,
        ),

        // In Space Squadron
        "in_space_red" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            basicCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_PYRO_FLARE,
            ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
            attackDurationScale = 0.68f,
            idleSparkCue = HdVfxCueType.RANGER_PYRO_FLARE,
        ),
        "in_space_black" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.LANCE_POLEARM,
            basicCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            weaponCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            uniqueCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            ultimateCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            attackDurationScale = 0.72f,
        ),
        "in_space_blue" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.HEAVY_AXE_HAMMER,
            basicCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            weaponCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            uniqueCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
            attackDurationScale = 0.72f,
        ),
        "in_space_yellow" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
            basicCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            ultimateCue = HdVfxCueType.RANGER_LASER_BOLT,
            attackDurationScale = 0.68f,
        ),
        "in_space_pink" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.SONIC_FIN_PSIONIC,
            basicCue = HdVfxCueType.RANGER_SONIC_RING,
            weaponCue = HdVfxCueType.RANGER_SONIC_RING,
            uniqueCue = HdVfxCueType.RANGER_LASER_BOLT,
            ultimateCue = HdVfxCueType.RANGER_SONIC_RING,
            attackDurationScale = 0.68f,
        ),
        "in_space_silver" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            basicCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_LASER_BOLT,
            ultimateCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackDurationScale = 0.65f,
            idleSparkCue = HdVfxCueType.RANGER_SOLAR_SEAL,
        ),

        // Lost Galaxy
        "lost_galaxy_green" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            basicCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackDurationScale = 0.68f,
            idleSparkCue = HdVfxCueType.RANGER_WIND_CYCLONE,
        ),
        "lost_galaxy_green_orion" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            basicCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_WIND_CYCLONE,
            ultimateCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackDurationScale = 0.64f,
            idleSparkCue = HdVfxCueType.RANGER_SOLAR_SEAL,
        ),
        "lost_galaxy_magna_defender" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            basicCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_LASER_BOLT,
            ultimateCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            attackDurationScale = 0.70f,
            idleSparkCue = HdVfxCueType.RANGER_GRID_SPARK,
        ),

        // Mystic Force
        "mystic_blue" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.LANCE_POLEARM,
            basicCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            weaponCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            uniqueCue = HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK,
            ultimateCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            blockCue = HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK,
            attackDurationScale = 0.70f,
            idleSparkCue = HdVfxCueType.RANGER_HYDRO_WAVE,
        ),
        "mystic_green" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.HEAVY_AXE_HAMMER,
            basicCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            ultimateCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            blockCue = HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK,
            attackDurationScale = 0.74f,
        ),
        "mystic_gold_ancient" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.LANCE_POLEARM,
            basicCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            weaponCue = HdVfxCueType.RANGER_PYRO_FLARE,
            uniqueCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            ultimateCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackDurationScale = 0.68f,
            idleSparkCue = HdVfxCueType.RANGER_SOLAR_SEAL,
        ),
        "suit_mystic_green_legend" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.LANCE_POLEARM,
            basicCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
            ultimateCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            blockCue = HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackDurationScale = 0.70f,
            idleSparkCue = HdVfxCueType.RANGER_SEISMIC_CRUSH,
        ),
        "suit_mystic_blue_legend" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.LANCE_POLEARM,
            basicCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            weaponCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            uniqueCue = HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK,
            ultimateCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            blockCue = HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackDurationScale = 0.68f,
            idleSparkCue = HdVfxCueType.RANGER_HYDRO_WAVE,
        ),
        "suit_mystic_red_legend" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.LANCE_POLEARM,
            basicCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            uniqueCue = HdVfxCueType.RANGER_PYRO_FLARE,
            ultimateCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            blockCue = HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK,
            modeTransformCue = HdVfxCueType.RANGER_SOLAR_SEAL,
            attackDurationScale = 0.68f,
            idleSparkCue = HdVfxCueType.RANGER_PYRO_FLARE,
        ),

        // S.P.D.
        "spd_red" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
            basicCue = HdVfxCueType.RANGER_PYRO_FLARE,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_LASER_BOLT,
            ultimateCue = HdVfxCueType.RANGER_PYRO_FLARE,
            attackDurationScale = 0.66f,
            idleSparkCue = HdVfxCueType.RANGER_LASER_BOLT,
        ),
        "spd_blue" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.SONIC_FIN_PSIONIC,
            basicCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            ultimateCue = HdVfxCueType.RANGER_HYDRO_WAVE,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            attackDurationScale = 0.70f,
            idleSparkCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
        ),
        "spd_green" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.SONIC_FIN_PSIONIC,
            basicCue = HdVfxCueType.RANGER_SONIC_RING,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_SONIC_RING,
            ultimateCue = HdVfxCueType.RANGER_CHRONO_DIAL,
            attackDurationScale = 0.68f,
            idleSparkCue = HdVfxCueType.RANGER_SONIC_RING,
        ),
        "spd_shadow" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            basicCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            weaponCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            uniqueCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            ultimateCue = HdVfxCueType.RANGER_SHADOW_SLASH,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            attackDurationScale = 0.64f,
            idleSparkCue = HdVfxCueType.RANGER_SHADOW_SLASH,
        ),

        // Time Force Pink
        "time_force_pink" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.SWORDSMAN_SLASH,
            basicCue = HdVfxCueType.RANGER_CHRONO_DIAL,
            weaponCue = HdVfxCueType.RANGER_WEAPON_SLASH,
            uniqueCue = HdVfxCueType.RANGER_CHRONO_DIAL,
            ultimateCue = HdVfxCueType.RANGER_CHRONO_DIAL,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            attackDurationScale = 0.94f,
            idleSparkCue = HdVfxCueType.RANGER_CHRONO_DIAL,
        ),
        "time_force_pink_v5" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.BLASTER_MARKSMAN,
            basicCue = HdVfxCueType.RANGER_LASER_BOLT,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_CHRONO_DIAL,
            ultimateCue = HdVfxCueType.RANGER_LASER_BOLT,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            attackDurationScale = 0.94f,
            idleSparkCue = HdVfxCueType.RANGER_CHRONO_DIAL,
        ),
        "suit_time_force_pink_vector_cycle" to HdRangerPackageChoreoSpec(
            archetype = HdRangerChoreoArchetype.VEHICLE_CYCLE,
            basicCue = HdVfxCueType.RANGER_LASER_BOLT,
            weaponCue = HdVfxCueType.RANGER_LASER_BOLT,
            uniqueCue = HdVfxCueType.RANGER_CHRONO_DIAL,
            ultimateCue = HdVfxCueType.RANGER_RESONANCE_SURGE,
            blockCue = HdVfxCueType.RANGER_AEGIS_BARRIER,
            attackDurationScale = 0.94f,
            idleSparkCue = HdVfxCueType.RANGER_CHRONO_DIAL,
        ),
    )

    /**
     * Upgrades every sequence of a Tier B Ranger package in place (preserving atlas, frame count,
     * and `pkg.sequences` map keys) and populates [HdCharacterAnimPackage.synthesizedSequences]
     * for any secondary states (`BLOCK_REACTION`, `COMBO_SEQUENCE`, `MODE_TRANSFORM`) absent from
     * the atlas manifest.
     */
    fun applyIndividualizedChoreography(
        pkg: HdCharacterAnimPackage,
        specOverride: HdRangerPackageChoreoSpec? = null,
    ): HdCharacterAnimPackage {
        if (pkg.entityClass != HdEntityClass.RANGER) return pkg
        val spec = specOverride ?: specsByEntityId[pkg.entityId] ?: return pkg
        val upgraded = LinkedHashMap<String, HdAnimSequenceMeta>(pkg.sequences.size)
        pkg.sequences.forEach { (stateKey, seq) ->
            upgraded[stateKey] = upgradeSequence(stateKey, seq, spec)
        }

        val synth = LinkedHashMap<String, HdAnimSequenceMeta>(3)
        if (!upgraded.containsKey(HdRangerAnimState.BLOCK_REACTION.stateKey)) {
            val base = upgraded[HdRangerAnimState.BATTLE_IDLE.stateKey]
                ?: upgraded.values.first()
            synth[HdRangerAnimState.BLOCK_REACTION.stateKey] = synthesizeBlockSequence(base, spec)
        }
        if (!upgraded.containsKey(HdRangerAnimState.COMBO_SEQUENCE.stateKey)) {
            val base = upgraded[HdRangerAnimState.UNIQUE_ABILITY.stateKey]
                ?: upgraded[HdRangerAnimState.WEAPON_ATTACK.stateKey]
                ?: upgraded[HdRangerAnimState.BASIC_GRID_ATTACK.stateKey]
                ?: upgraded.values.first()
            synth[HdRangerAnimState.COMBO_SEQUENCE.stateKey] = synthesizeComboSequence(base, spec)
        }
        if (!upgraded.containsKey(HdRangerAnimState.MODE_TRANSFORM.stateKey)) {
            val base = upgraded[HdRangerAnimState.ULTIMATE_ABILITY.stateKey]
                ?: upgraded[HdRangerAnimState.VICTORY.stateKey]
                ?: upgraded.values.first()
            synth[HdRangerAnimState.MODE_TRANSFORM.stateKey] = synthesizeModeTransformSequence(base, spec)
        }

        return pkg.copy(
            sequences = upgraded,
            synthesizedSequences = synth,
        )
    }

    private fun upgradeSequence(
        stateKey: String,
        seq: HdAnimSequenceMeta,
        spec: HdRangerPackageChoreoSpec,
    ): HdAnimSequenceMeta {
        if (seq.frames.isEmpty()) return seq
        val count = seq.frames.size
        val state = HdRangerAnimState.entries.firstOrNull { it.stateKey == stateKey }
            ?: return seq

        val enhancedFrames = seq.frames.mapIndexed { idx, old ->
            val p = if (count <= 1) 0.5f else idx.toFloat() / (count - 1).toFloat()
            val (anchorX, anchorY) = computeTrajectoryAnchor(state, spec.archetype, p, old)
            val newDuration = computeRhythmicDuration(state, p, old.durationMs, spec.attackDurationScale)
            val isImpact = when (state) {
                HdRangerAnimState.BASIC_GRID_ATTACK,
                HdRangerAnimState.WEAPON_ATTACK,
                HdRangerAnimState.UNIQUE_ABILITY,
                HdRangerAnimState.ULTIMATE_ABILITY,
                HdRangerAnimState.COMBO_SEQUENCE,
                -> old.isImpactFrame || p in 0.42f..0.60f
                HdRangerAnimState.HIT_REACTION -> idx == 0 || idx == 1
                else -> old.isImpactFrame
            }
            val cue = pickSequenceCue(state, spec, p, old.vfxCue)
            val intensity = when (cue) {
                HdVfxCueType.NONE -> 0f
                else -> computeCueIntensity(state, p, old.vfxIntensity)
            }
            old.copy(
                durationMs = newDuration,
                vfxCue = cue,
                vfxAnchorX = anchorX,
                vfxAnchorY = anchorY,
                vfxIntensity = intensity,
                isImpactFrame = isImpact,
            )
        }
        val totalSec = enhancedFrames.sumOf { it.durationMs }.coerceAtLeast(1) / 1000f
        val newFps = (enhancedFrames.size / totalSec).coerceIn(8f, 26f)
        return seq.copy(
            nominalFps = newFps,
            frames = enhancedFrames,
        )
    }

    private fun synthesizeBlockSequence(
        battleIdleBase: HdAnimSequenceMeta,
        spec: HdRangerPackageChoreoSpec,
    ): HdAnimSequenceMeta {
        val count = battleIdleBase.frames.size.coerceAtLeast(1)
        val frames = battleIdleBase.frames.mapIndexed { idx, frame ->
            val p = if (count <= 1) 0.5f else idx.toFloat() / (count - 1).toFloat()
            frame.copy(
                durationMs = if (p in 0.2f..0.75f) 56 else 64,
                vfxCue = if (p in 0.14f..0.86f) spec.blockCue else HdVfxCueType.NONE,
                vfxAnchorX = 0.62f + 0.04f * sin(p * PI).toFloat(),
                vfxAnchorY = 0.46f - 0.04f * cos(p * PI).toFloat(),
                vfxIntensity = if (p in 0.25f..0.72f) 0.94f else if (p in 0.14f..0.86f) 0.68f else 0f,
                isImpactFrame = p in 0.35f..0.60f,
            )
        }
        return battleIdleBase.copy(
            stateKey = HdRangerAnimState.BLOCK_REACTION.stateKey,
            displayName = "Aegis Guard Brace",
            nominalFps = 18f,
            looping = false,
            nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            frames = frames,
        )
    }

    private fun synthesizeComboSequence(
        attackBase: HdAnimSequenceMeta,
        spec: HdRangerPackageChoreoSpec,
    ): HdAnimSequenceMeta {
        val count = attackBase.frames.size.coerceAtLeast(1)
        val frames = attackBase.frames.mapIndexed { idx, frame ->
            val p = if (count <= 1) 0.5f else idx.toFloat() / (count - 1).toFloat()
            val beat1 = p in 0.18f..0.34f
            val beat2 = p in 0.44f..0.60f
            val beat3 = p in 0.68f..0.88f
            val activeCue = when {
                beat3 -> spec.ultimateCue
                beat2 -> spec.weaponCue
                beat1 -> spec.basicCue
                else -> HdVfxCueType.NONE
            }
            val (ax, ay) = computeTrajectoryAnchor(HdRangerAnimState.COMBO_SEQUENCE, spec.archetype, p, frame)
            frame.copy(
                durationMs = if (beat1 || beat2 || beat3) 44 else 58,
                vfxCue = activeCue,
                vfxAnchorX = ax,
                vfxAnchorY = ay,
                vfxIntensity = if (beat3) 1.0f else if (beat2 || beat1) 0.88f else 0f,
                isImpactFrame = beat1 || beat2 || beat3,
            )
        }
        return attackBase.copy(
            stateKey = HdRangerAnimState.COMBO_SEQUENCE.stateKey,
            displayName = "Grid Synergy Rush",
            nominalFps = 20f,
            looping = false,
            nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            frames = frames,
        )
    }

    private fun synthesizeModeTransformSequence(
        base: HdAnimSequenceMeta,
        spec: HdRangerPackageChoreoSpec,
    ): HdAnimSequenceMeta {
        val count = base.frames.size.coerceAtLeast(1)
        val frames = base.frames.mapIndexed { idx, frame ->
            val p = if (count <= 1) 0.5f else idx.toFloat() / (count - 1).toFloat()
            val cue = when {
                p < 0.25f -> spec.idleSparkCue
                p < 0.65f -> spec.modeTransformCue
                p < 0.88f -> spec.ultimateCue
                else -> spec.victoryCue
            }
            frame.copy(
                durationMs = if (p in 0.35f..0.70f) 46 else 60,
                vfxCue = cue,
                vfxAnchorX = 0.50f + 0.08f * sin(p * 2.0 * PI).toFloat(),
                vfxAnchorY = 0.54f - 0.14f * sin(p * PI).toFloat(),
                vfxIntensity = if (p in 0.35f..0.75f) 1.0f else 0.70f,
                isImpactFrame = p in 0.45f..0.68f,
            )
        }
        return base.copy(
            stateKey = HdRangerAnimState.MODE_TRANSFORM.stateKey,
            displayName = "Morphin Overdrive Ignition",
            nominalFps = 19f,
            looping = false,
            nextStateKey = HdRangerAnimState.BATTLE_IDLE.stateKey,
            frames = frames,
        )
    }

    private fun computeRhythmicDuration(
        state: HdRangerAnimState,
        p: Float,
        originalMs: Int,
        scale: Float,
    ): Int {
        val scaled = (originalMs * scale).roundToInt()
        return when (state) {
            HdRangerAnimState.STANDARD_IDLE -> scaled.coerceIn(58, 92)
            HdRangerAnimState.BATTLE_IDLE -> scaled.coerceIn(48, 82)
            HdRangerAnimState.HIT_REACTION -> if (p < 0.35f) 44 else 62
            HdRangerAnimState.BLOCK_REACTION -> if (p in 0.25f..0.70f) 48 else 64
            HdRangerAnimState.VICTORY -> if (p in 0.35f..0.65f) 56 else 74
            HdRangerAnimState.ENTRANCE -> if (p in 0.25f..0.55f) 52 else 68
            HdRangerAnimState.ROLL_CALL -> if (p in 0.38f..0.70f) 56 else 72
            HdRangerAnimState.DEFEAT -> (originalMs * 0.88f).roundToInt().coerceIn(68, 128)
            HdRangerAnimState.BASIC_GRID_ATTACK,
            HdRangerAnimState.WEAPON_ATTACK,
            HdRangerAnimState.UNIQUE_ABILITY,
            HdRangerAnimState.ULTIMATE_ABILITY,
            HdRangerAnimState.COMBO_SEQUENCE,
            HdRangerAnimState.MODE_TRANSFORM,
            -> {
                when {
                    p < 0.22f -> scaled.coerceIn(54, 72) // anticipation coil
                    p < 0.38f -> scaled.coerceIn(44, 58) // snap launch
                    p < 0.64f -> scaled.coerceIn(38, 52) // explosive impact window
                    p < 0.82f -> scaled.coerceIn(48, 66) // follow-through
                    else -> scaled.coerceIn(58, 78) // crisp settle
                }
            }
        }
    }

    private fun computeTrajectoryAnchor(
        state: HdRangerAnimState,
        archetype: HdRangerChoreoArchetype,
        p: Float,
        old: HdAnimFrameMeta,
    ): Pair<Float, Float> {
        return when (state) {
            HdRangerAnimState.STANDARD_IDLE,
            HdRangerAnimState.BATTLE_IDLE,
            -> {
                val bob = sin(p * 2.0 * PI).toFloat()
                (0.50f + 0.06f * bob).coerceIn(0.30f, 0.74f) to (0.48f - 0.04f * cos(p * 2.0 * PI).toFloat())
            }
            HdRangerAnimState.BLOCK_REACTION -> {
                val brace = sin(p * PI).toFloat()
                (0.58f + brace * 0.08f) to (0.48f - brace * 0.05f)
            }
            HdRangerAnimState.HIT_REACTION -> {
                (0.46f - 0.06f * sin(p * PI).toFloat()) to (0.48f + 0.04f * p)
            }
            HdRangerAnimState.VICTORY -> {
                val flourish = sin(p * PI).toFloat()
                when (archetype) {
                    HdRangerChoreoArchetype.BLASTER_MARKSMAN -> (0.58f + flourish * 0.14f) to (0.34f - flourish * 0.08f)
                    HdRangerChoreoArchetype.LANCE_POLEARM -> (0.52f + flourish * 0.10f) to (0.28f - flourish * 0.06f)
                    else -> (0.52f + flourish * 0.12f) to (0.32f - flourish * 0.08f)
                }
            }
            HdRangerAnimState.DEFEAT -> 0.50f to (0.52f + p * 0.14f)
            HdRangerAnimState.MODE_TRANSFORM -> {
                (0.50f + 0.08f * sin(p * 2.0 * PI).toFloat()) to (0.52f - 0.14f * sin(p * PI).toFloat())
            }
            HdRangerAnimState.ENTRANCE -> {
                val arrival = sin(p * PI).toFloat()
                (0.42f + p * 0.14f) to (0.38f + (1f - arrival) * 0.16f)
            }
            HdRangerAnimState.ROLL_CALL -> {
                val flourish = sin(p * PI).toFloat()
                (0.52f + flourish * 0.14f) to (0.34f - flourish * 0.08f)
            }
            HdRangerAnimState.BASIC_GRID_ATTACK,
            HdRangerAnimState.WEAPON_ATTACK,
            HdRangerAnimState.UNIQUE_ABILITY,
            HdRangerAnimState.ULTIMATE_ABILITY,
            HdRangerAnimState.COMBO_SEQUENCE,
            -> when (archetype) {
                HdRangerChoreoArchetype.SWORDSMAN_SLASH -> {
                    val swing = sin(p * PI).toFloat()
                    val x = (0.36f + p * 0.50f).coerceIn(0.32f, 0.88f)
                    val y = (0.26f + p * 0.36f - swing * 0.08f).coerceIn(0.24f, 0.66f)
                    x to y
                }
                HdRangerChoreoArchetype.HEAVY_AXE_HAMMER -> {
                    val x = (0.34f + p * 0.52f).coerceIn(0.30f, 0.88f)
                    val y = if (p < 0.36f) 0.24f + p * 0.18f else (0.28f + (p - 0.36f) * 0.62f).coerceIn(0.24f, 0.70f)
                    x to y
                }
                HdRangerChoreoArchetype.LANCE_POLEARM -> {
                    val thrust = sin(p * PI).toFloat()
                    (0.40f + thrust * 0.48f).coerceIn(0.36f, 0.90f) to (0.48f - thrust * 0.06f)
                }
                HdRangerChoreoArchetype.BLASTER_MARKSMAN -> {
                    val recoil = if (p in 0.38f..0.72f) sin((p - 0.38f) * 3.0 * PI).toFloat() * 0.04f else 0f
                    (0.68f + (p * 0.18f).coerceAtMost(0.18f) - recoil) to (0.42f - recoil * 0.5f)
                }
                HdRangerChoreoArchetype.SONIC_FIN_PSIONIC -> {
                    val wave = sin(p * 2.0 * PI).toFloat()
                    (0.48f + p * 0.34f).coerceIn(0.44f, 0.84f) to (0.42f + wave * 0.08f)
                }
                HdRangerChoreoArchetype.MARTIAL_STRIKER -> {
                    val snap = sin(p * PI).toFloat()
                    (0.42f + snap * 0.42f) to (0.50f - snap * 0.10f)
                }
                HdRangerChoreoArchetype.VEHICLE_CYCLE -> {
                    (0.62f + p * 0.26f).coerceIn(0.56f, 0.88f) to (0.54f - 0.05f * sin(p * PI).toFloat())
                }
            }
        }
    }

    private fun pickSequenceCue(
        state: HdRangerAnimState,
        spec: HdRangerPackageChoreoSpec,
        p: Float,
        existingCue: HdVfxCueType,
    ): HdVfxCueType {
        return when (state) {
            HdRangerAnimState.STANDARD_IDLE -> if (p in 0.48f..0.58f && existingCue != HdVfxCueType.NONE) spec.idleSparkCue else existingCue
            HdRangerAnimState.BATTLE_IDLE -> if (p in 0.32f..0.54f) spec.idleSparkCue else HdVfxCueType.NONE
            HdRangerAnimState.BASIC_GRID_ATTACK -> when {
                p < 0.22f -> HdVfxCueType.NONE
                p < 0.36f -> spec.idleSparkCue
                p in 0.36f..0.56f -> spec.basicCue
                p in 0.56f..0.74f -> HdVfxCueType.RANGER_IMPACT_FLASH
                else -> HdVfxCueType.NONE
            }
            HdRangerAnimState.WEAPON_ATTACK -> when {
                p < 0.18f -> HdVfxCueType.NONE
                p < 0.34f -> spec.idleSparkCue
                p in 0.34f..0.68f -> spec.weaponCue
                p in 0.68f..0.78f -> HdVfxCueType.RANGER_IMPACT_FLASH
                else -> HdVfxCueType.NONE
            }
            HdRangerAnimState.UNIQUE_ABILITY -> when {
                p < 0.15f -> HdVfxCueType.NONE
                p < 0.34f -> spec.idleSparkCue
                p in 0.34f..0.78f -> spec.uniqueCue
                p in 0.78f..0.86f -> HdVfxCueType.RANGER_IMPACT_FLASH
                else -> HdVfxCueType.NONE
            }
            HdRangerAnimState.ULTIMATE_ABILITY -> when {
                p < 0.10f -> HdVfxCueType.NONE
                p < 0.34f -> HdVfxCueType.RANGER_RESONANCE_SURGE
                p in 0.34f..0.76f -> spec.ultimateCue
                p in 0.76f..0.88f -> HdVfxCueType.RANGER_IMPACT_FLASH
                else -> HdVfxCueType.NONE
            }
            HdRangerAnimState.COMBO_SEQUENCE -> when {
                p in 0.20f..0.36f -> spec.basicCue
                p in 0.42f..0.60f -> spec.weaponCue
                p in 0.64f..0.86f -> spec.ultimateCue
                else -> HdVfxCueType.NONE
            }
            HdRangerAnimState.BLOCK_REACTION -> if (p in 0.12f..0.88f) spec.blockCue else HdVfxCueType.NONE
            HdRangerAnimState.HIT_REACTION -> if (p <= 0.32f) HdVfxCueType.RANGER_IMPACT_FLASH else HdVfxCueType.NONE
            HdRangerAnimState.VICTORY -> when {
                p in 0.22f..0.38f -> spec.weaponCue
                p in 0.38f..0.82f -> spec.victoryCue
                else -> HdVfxCueType.NONE
            }
            HdRangerAnimState.DEFEAT -> if (p <= 0.12f) HdVfxCueType.RANGER_IMPACT_FLASH else HdVfxCueType.NONE
            HdRangerAnimState.MODE_TRANSFORM -> when {
                p < 0.16f -> spec.idleSparkCue
                p in 0.16f..0.72f -> spec.modeTransformCue
                p in 0.72f..0.88f -> spec.victoryCue
                else -> HdVfxCueType.NONE
            }
            HdRangerAnimState.ENTRANCE -> when {
                p < 0.30f -> spec.idleSparkCue
                p in 0.30f..0.68f -> spec.basicCue
                p in 0.68f..0.88f -> spec.victoryCue
                else -> HdVfxCueType.NONE
            }
            HdRangerAnimState.ROLL_CALL -> when {
                p < 0.25f -> spec.idleSparkCue
                p in 0.25f..0.52f -> spec.weaponCue
                p in 0.52f..0.88f -> spec.victoryCue
                else -> HdVfxCueType.NONE
            }
        }
    }

    private fun computeCueIntensity(
        state: HdRangerAnimState,
        p: Float,
        oldIntensity: Float,
    ): Float {
        return when (state) {
            HdRangerAnimState.STANDARD_IDLE -> 0.34f
            HdRangerAnimState.BATTLE_IDLE -> 0.46f
            HdRangerAnimState.BASIC_GRID_ATTACK,
            HdRangerAnimState.WEAPON_ATTACK,
            HdRangerAnimState.UNIQUE_ABILITY,
            HdRangerAnimState.ULTIMATE_ABILITY,
            HdRangerAnimState.COMBO_SEQUENCE,
            -> if (p in 0.36f..0.72f) 1.0f else 0.68f
            HdRangerAnimState.BLOCK_REACTION -> if (p in 0.25f..0.75f) 0.94f else 0.62f
            HdRangerAnimState.VICTORY -> if (p in 0.38f..0.70f) 0.96f else 0.68f
            HdRangerAnimState.ENTRANCE -> if (p in 0.25f..0.65f) 0.90f else 0.64f
            HdRangerAnimState.ROLL_CALL -> if (p in 0.40f..0.76f) 0.98f else 0.70f
            HdRangerAnimState.MODE_TRANSFORM -> if (p in 0.30f..0.75f) 1.0f else 0.72f
            else -> oldIntensity.coerceIn(0.4f, 0.9f)
        }
    }
}
