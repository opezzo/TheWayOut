package com.example.combat.vfx

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.combat.VfxKind
import com.example.model.AbilityEffectType
import com.example.model.CombatCodexCatalog
import com.example.model.EnemyFaction
import com.example.model.GameCatalog
import com.example.model.GridPowerVfxStyle
import com.example.model.StatusEffectType
import com.example.model.UltimateCinematicStyle
import com.example.ui.hd2d.Hd2dSignatureWeaponRegistry
import com.example.ui.hd2d.Hd2dWeaponStyle
import com.example.ui.hd2d.RangerAnimationCatalog
import com.example.ui.hd2d.RangerEnergyMotif
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet
import java.util.concurrent.ConcurrentHashMap

data class VfxRegistryAuditSummary(
    val totalRegisteredEffects: Int,
    val duplicateIdCount: Int,
    val coveredCategories: Set<VfxCategory>,
    val missingCategories: Set<VfxCategory>,
    val coveredElements: Set<VfxElementType>,
    val coveredWeaponFamilies: Set<VfxWeaponFamily>,
    val coveredStatuses: Set<StatusEffectType>,
    val reusableFoundationCount: Int,
    val uniqueSignatureCount: Int,
) {
    val isHealthy: Boolean
        get() = duplicateIdCount == 0 &&
            missingCategories.isEmpty() &&
            coveredElements.size == VfxElementType.entries.count { it != VfxElementType.NONE } &&
            coveredStatuses.size == StatusEffectType.entries.size
}

/**
 * Centralized Combat VFX Registry (Art Bible Section 4A & 4B).
 *
 * Hybrid Architecture:
 * - Reusable foundational effects (impact flash, sparks, dust, smoke, bursts, trails, shields, heals, elements)
 * - Unique effects for Ranger signatures, weapons, ultimates, enemy factions, individual Zords, and Megazords.
 * - Zero duplicate IDs, safe fallback chaining, and extensible registration for future seasons/Rangers/enemies.
 */
object CombatVfxRegistry {

    private val customEntries = ConcurrentHashMap<String, VfxEffectSpec>()
    private val duplicateRegistrationAttempts = mutableListOf<String>()

    /**
     * Verified transparent RGBA8888 pixel-art PNG sprite sheets bundled in `res/drawable-nodpi/`.
     * Grid dimensions and visual centers match the exported `vfx_sheet_*.png` assets exactly.
     */
    private object VfxSheetRefs {
        val HIT_SPARK = VfxSpriteSheetRef("vfx_sheet_hit_spark", 136, 80, 3, 3, 8, 65, Offset(0.57f, 0.46f))
        val GROUND_SLAM = VfxSpriteSheetRef("vfx_sheet_ground_slam", 288, 208, 3, 4, 10, 75, Offset(0.50f, 0.56f))
        val SWORD_SLASH = VfxSpriteSheetRef("vfx_sheet_sword_slash", 136, 104, 3, 3, 8, 70, Offset(0.47f, 0.50f))
        val DAGGER_FLURRY = VfxSpriteSheetRef("vfx_sheet_dagger_flurry", 164, 108, 3, 4, 10, 65, Offset(0.63f, 0.49f))
        val HEAVY_CLEAVE = VfxSpriteSheetRef("vfx_sheet_heavy_cleave", 208, 116, 3, 4, 10, 75, Offset(0.46f, 0.52f))
        val SPEAR_THRUST = VfxSpriteSheetRef("vfx_sheet_spear_thrust", 196, 76, 2, 4, 8, 70, Offset(0.50f, 0.57f))
        val ENERGY_BOLT = VfxSpriteSheetRef("vfx_sheet_energy_bolt", 144, 60, 2, 4, 8, 70, Offset(0.52f, 0.57f))
        val ENERGY_SPHERE = VfxSpriteSheetRef("vfx_sheet_energy_sphere", 224, 200, 3, 4, 10, 85, Offset(0.48f, 0.49f))
        val ENERGY_BEAM = VfxSpriteSheetRef("vfx_sheet_energy_beam", 264, 100, 2, 4, 8, 85, Offset(0.49f, 0.46f))
        val ELEM_FIRE = VfxSpriteSheetRef("vfx_sheet_elem_fire", 184, 256, 4, 2, 8, 95, Offset(0.50f, 0.53f))
        val ELEM_LIGHTNING = VfxSpriteSheetRef("vfx_sheet_elem_lightning", 136, 104, 3, 3, 8, 85, Offset(0.46f, 0.56f))
        val ELEM_ICE = VfxSpriteSheetRef("vfx_sheet_elem_ice", 288, 192, 3, 4, 10, 90, Offset(0.50f, 0.59f))
        val ELEM_WATER = VfxSpriteSheetRef("vfx_sheet_elem_water", 176, 100, 3, 4, 10, 85, Offset(0.48f, 0.58f))
        val ELEM_WIND = VfxSpriteSheetRef("vfx_sheet_elem_wind", 196, 168, 3, 3, 8, 95, Offset(0.46f, 0.52f))
        val ELEM_EARTH = VfxSpriteSheetRef("vfx_sheet_elem_earth", 272, 150, 3, 4, 10, 90, Offset(0.52f, 0.55f))
        val ELEM_LIGHT = VfxSpriteSheetRef("vfx_sheet_elem_light", 192, 232, 4, 3, 10, 90, Offset(0.51f, 0.45f))
        val ELEM_DARKNESS = VfxSpriteSheetRef("vfx_sheet_elem_darkness", 280, 248, 3, 4, 10, 90, Offset(0.50f, 0.49f))
        val ELEM_CORROSIVE = VfxSpriteSheetRef("vfx_sheet_elem_corrosive", 184, 116, 3, 4, 10, 85, Offset(0.50f, 0.77f))
        val HEAL_SINGLE = VfxSpriteSheetRef("vfx_sheet_heal_single", 128, 120, 4, 2, 8, 95, Offset(0.50f, 0.52f))
        val HEAL_TEAM = VfxSpriteSheetRef("vfx_sheet_heal_team", 256, 136, 3, 4, 10, 90, Offset(0.50f, 0.54f))
        val SHIELD_HEX = VfxSpriteSheetRef("vfx_sheet_shield_hex", 148, 104, 3, 3, 8, 85, Offset(0.32f, 0.54f))
        val SHIELD_SHATTER = VfxSpriteSheetRef("vfx_sheet_shield_shatter", 152, 116, 3, 4, 10, 65, Offset(0.50f, 0.51f))
        val ZORD_SUMMON = VfxSpriteSheetRef("vfx_sheet_zord_summon", 96, 104, 3, 3, 8, 110, Offset(0.49f, 0.53f))
        val ZORD_EXPLOSION = VfxSpriteSheetRef("vfx_sheet_zord_explosion", 300, 240, 3, 4, 10, 95, Offset(0.51f, 0.57f))
        val MEGAZORD_FINISHER = VfxSpriteSheetRef("vfx_sheet_megazord_finisher", 360, 300, 3, 4, 10, 110, Offset(0.48f, 0.55f))
        val DEFEAT_DISSOLVE = VfxSpriteSheetRef("vfx_sheet_defeat_dissolve", 208, 150, 3, 4, 10, 85, Offset(0.46f, 0.54f))
        val VICTORY_BURST = VfxSpriteSheetRef("vfx_sheet_victory_burst", 240, 248, 4, 3, 10, 100, Offset(0.49f, 0.56f))

        fun forElement(element: VfxElementType): VfxSpriteSheetRef = when (element) {
            VfxElementType.FIRE -> ELEM_FIRE
            VfxElementType.LIGHTNING -> ELEM_LIGHTNING
            VfxElementType.ICE -> ELEM_ICE
            VfxElementType.WATER -> ELEM_WATER
            VfxElementType.WIND -> ELEM_WIND
            VfxElementType.EARTH -> ELEM_EARTH
            VfxElementType.LIGHT -> ELEM_LIGHT
            VfxElementType.DARKNESS -> ELEM_DARKNESS
            VfxElementType.POISON, VfxElementType.CORROSIVE -> ELEM_CORROSIVE
            VfxElementType.NONE -> ENERGY_SPHERE
        }
    }

    /** Built-in immutable master catalog covering all 14 VFX categories with zero duplicate IDs. */
    val builtInSpecs: List<VfxEffectSpec> = buildList {
        // =====================================================================
        // REUSABLE FOUNDATIONAL CORE & VFX 01 — PHYSICAL COMBAT
        // =====================================================================
        add(
            VfxEffectSpec(
                id = "vfx_core_impact_flash",
                displayName = "Core Impact Flash",
                category = VfxCategory.VFX_01_PHYSICAL_COMBAT,
                associatedEventOrAbility = "generic_impact_flash",
                pattern = VfxRenderPattern.MELEE_IMPACT_BURST,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.HIT_SPARK,
                timing = VfxStageTiming.REACTIVE_BURST,
                attachment = VfxAttachmentPoint.TARGET_CENTER,
                primaryLayer = VfxRenderLayer.IMPACT_FLASH,
                particleConfig = VfxParticleConfig(count = 10, shape = VfxParticleShape.PIXEL_SPARK, includeDustGroundPuff = true),
                lightingConfig = VfxLightingConfig(bloomAlpha = 0.36f, screenFlashCapAlpha = 0.12f),
                performancePriority = VfxPerformancePriority.HIGH,
                sfxReference = "sfx_impact_physical",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_core_crit_impact",
                displayName = "Critical Hit Starburst",
                category = VfxCategory.VFX_01_PHYSICAL_COMBAT,
                associatedEventOrAbility = "critical_hit_flash",
                pattern = VfxRenderPattern.MELEE_IMPACT_BURST,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.HIT_SPARK,
                timing = VfxStageTiming.REACTIVE_BURST,
                attachment = VfxAttachmentPoint.TARGET_CENTER,
                primaryLayer = VfxRenderLayer.IMPACT_FLASH,
                scale = 1.15f,
                particleConfig = VfxParticleConfig(count = 14, shape = VfxParticleShape.STAR_CROSS, includeDustGroundPuff = true),
                lightingConfig = VfxLightingConfig(bloomAlpha = 0.46f, screenFlashCapAlpha = 0.18f),
                performancePriority = VfxPerformancePriority.HIGH,
                sfxReference = "sfx_impact_critical",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_phys_punch_kick",
                displayName = "Martial Strike Impact",
                category = VfxCategory.VFX_01_PHYSICAL_COMBAT,
                associatedEventOrAbility = "physical_punch_kick_collision",
                pattern = VfxRenderPattern.MELEE_IMPACT_BURST,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.HIT_SPARK,
                timing = VfxStageTiming.FAST_BASIC,
                attachment = VfxAttachmentPoint.TARGET_CENTER,
                particleConfig = VfxParticleConfig(count = 12, shape = VfxParticleShape.PIXEL_SPARK, includeDustGroundPuff = true),
                sfxReference = "sfx_martial_hit",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_phys_sword_slash",
                displayName = "Kinetic Blade Slash",
                category = VfxCategory.VFX_01_PHYSICAL_COMBAT,
                associatedEventOrAbility = "sword_slash_arc",
                pattern = VfxRenderPattern.SWORD_ARC_SLASH,
                isReusableFoundation = true,
                weaponFamily = VfxWeaponFamily.SWORD,
                spriteSheet = VfxSheetRefs.SWORD_SLASH,
                timing = VfxStageTiming.FAST_BASIC,
                attachment = VfxAttachmentPoint.CASTER_WEAPON_TIP,
                particleConfig = VfxParticleConfig(count = 12, shape = VfxParticleShape.PIXEL_SPARK),
                sfxReference = "sfx_blade_slash",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_phys_axe_cleave",
                displayName = "Heavy Axe Cleave",
                category = VfxCategory.VFX_01_PHYSICAL_COMBAT,
                associatedEventOrAbility = "axe_heavy_cleave",
                pattern = VfxRenderPattern.AXE_HEAVY_CLEAVE,
                isReusableFoundation = true,
                weaponFamily = VfxWeaponFamily.AXE,
                spriteSheet = VfxSheetRefs.HEAVY_CLEAVE,
                timing = VfxStageTiming.FAST_BASIC,
                attachment = VfxAttachmentPoint.TARGET_CENTER,
                scale = 1.12f,
                particleConfig = VfxParticleConfig(count = 14, shape = VfxParticleShape.ROCK_CHUNK, includeDustGroundPuff = true),
                sfxReference = "sfx_heavy_cleave",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_phys_spear_thrust",
                displayName = "Piercing Lance Thrust",
                category = VfxCategory.VFX_01_PHYSICAL_COMBAT,
                associatedEventOrAbility = "spear_pierce_thrust",
                pattern = VfxRenderPattern.SPEAR_PIERCE_THRUST,
                isReusableFoundation = true,
                weaponFamily = VfxWeaponFamily.SPEAR,
                spriteSheet = VfxSheetRefs.SPEAR_THRUST,
                timing = VfxStageTiming.FAST_BASIC,
                attachment = VfxAttachmentPoint.PROJECTILE_PATH,
                particleConfig = VfxParticleConfig(count = 10, shape = VfxParticleShape.PIXEL_SPARK),
                sfxReference = "sfx_lance_thrust",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_phys_dagger_flurry",
                displayName = "Twin Dagger Cross-Slash",
                category = VfxCategory.VFX_01_PHYSICAL_COMBAT,
                associatedEventOrAbility = "dagger_cross_flurry",
                pattern = VfxRenderPattern.DAGGER_CROSS_FLURRY,
                isReusableFoundation = true,
                weaponFamily = VfxWeaponFamily.DAGGER,
                spriteSheet = VfxSheetRefs.DAGGER_FLURRY,
                timing = VfxStageTiming.FAST_BASIC,
                attachment = VfxAttachmentPoint.TARGET_CENTER,
                particleConfig = VfxParticleConfig(count = 12, shape = VfxParticleShape.PIXEL_SPARK),
                sfxReference = "sfx_dagger_slash",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_phys_staff_swing",
                displayName = "Battle Staff Arc",
                category = VfxCategory.VFX_01_PHYSICAL_COMBAT,
                associatedEventOrAbility = "staff_swing_impact",
                pattern = VfxRenderPattern.STAFF_SHOCK_SWING,
                isReusableFoundation = true,
                weaponFamily = VfxWeaponFamily.STAFF,
                spriteSheet = VfxSheetRefs.SWORD_SLASH,
                timing = VfxStageTiming.FAST_BASIC,
                attachment = VfxAttachmentPoint.CASTER_WEAPON_TIP,
                particleConfig = VfxParticleConfig(count = 11, shape = VfxParticleShape.PIXEL_SPARK, includeDustGroundPuff = true),
                sfxReference = "sfx_staff_strike",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_phys_blunt_crush",
                displayName = "Blunt Crush Shockwave",
                category = VfxCategory.VFX_01_PHYSICAL_COMBAT,
                associatedEventOrAbility = "blunt_crush_impact_wave",
                pattern = VfxRenderPattern.BLUNT_CRUSH_WAVE,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.GROUND_SLAM,
                timing = VfxStageTiming.FAST_BASIC,
                attachment = VfxAttachmentPoint.TARGET_CENTER,
                scale = 1.08f,
                particleConfig = VfxParticleConfig(count = 12, shape = VfxParticleShape.ROCK_CHUNK, includeDustGroundPuff = true),
                sfxReference = "sfx_ground_slam",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_phys_ground_impact",
                displayName = "Ground Slam & Dust Cloud",
                category = VfxCategory.VFX_01_PHYSICAL_COMBAT,
                associatedEventOrAbility = "blunt_ground_impact_dust",
                pattern = VfxRenderPattern.GROUND_DUST_SLAM,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.GROUND_SLAM,
                timing = VfxStageTiming.FAST_BASIC,
                attachment = VfxAttachmentPoint.TARGET_FEET,
                primaryLayer = VfxRenderLayer.BATTLEFIELD_FLOOR,
                activeLayers = listOf(
                    VfxRenderLayer.BATTLEFIELD_FLOOR,
                    VfxRenderLayer.BASE_EFFECT,
                    VfxRenderLayer.OUTER_GLOW,
                    VfxRenderLayer.PARTICLES,
                ),
                particleConfig = VfxParticleConfig(count = 14, shape = VfxParticleShape.DUST_PUFF, includeDustGroundPuff = true),
                sfxReference = "sfx_ground_slam",
            ),
        )

        // =====================================================================
        // VFX 02 — ENERGY COMBAT
        // =====================================================================
        add(
            VfxEffectSpec(
                id = "vfx_energy_grid_power",
                displayName = "Morphin Grid Power Surge",
                category = VfxCategory.VFX_02_ENERGY_COMBAT,
                associatedEventOrAbility = "grid_power_attack",
                pattern = VfxRenderPattern.GRID_POWER_SURGE,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.ENERGY_SPHERE,
                timing = VfxStageTiming.SIGNATURE_SPECIAL,
                attachment = VfxAttachmentPoint.PROJECTILE_PATH,
                defaultPrimaryColor = MorphinGold,
                defaultSecondaryColor = CyberCyan,
                scale = 1.15f,
                particleConfig = VfxParticleConfig(count = 18, shape = VfxParticleShape.STAR_CROSS, includeSmokeAftermath = true),
                lightingConfig = VfxLightingConfig(bloomRadiusMultiplier = 1.55f, bloomAlpha = 0.52f, screenFlashCapAlpha = 0.22f),
                performancePriority = VfxPerformancePriority.HIGH,
                sfxReference = "sfx_grid_power",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_energy_blast_bolt",
                displayName = "Charged Energy Blast",
                category = VfxCategory.VFX_02_ENERGY_COMBAT,
                associatedEventOrAbility = "energy_blast_projectile",
                pattern = VfxRenderPattern.ENERGY_BLAST_BOLT,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.ENERGY_BOLT,
                timing = VfxStageTiming.FAST_BASIC,
                attachment = VfxAttachmentPoint.PROJECTILE_PATH,
                particleConfig = VfxParticleConfig(count = 12, shape = VfxParticleShape.PIXEL_SPARK),
                sfxReference = "sfx_energy_blast",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_energy_sphere_burst",
                displayName = "Focused Energy Sphere",
                category = VfxCategory.VFX_02_ENERGY_COMBAT,
                associatedEventOrAbility = "energy_sphere_explosion",
                pattern = VfxRenderPattern.ENERGY_SPHERE_DETONATION,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.ENERGY_SPHERE,
                timing = VfxStageTiming.SIGNATURE_SPECIAL,
                attachment = VfxAttachmentPoint.TARGET_CENTER,
                particleConfig = VfxParticleConfig(count = 16, shape = VfxParticleShape.STAR_CROSS, includeSmokeAftermath = true),
                sfxReference = "sfx_energy_sphere",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_energy_beam_laser",
                displayName = "Focused Morphin Beam",
                category = VfxCategory.VFX_02_ENERGY_COMBAT,
                associatedEventOrAbility = "energy_beam_laser",
                pattern = VfxRenderPattern.ENERGY_BEAM_CANNON,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.ENERGY_BEAM,
                timing = VfxStageTiming.SIGNATURE_SPECIAL,
                attachment = VfxAttachmentPoint.PROJECTILE_PATH,
                particleConfig = VfxParticleConfig(count = 16, shape = VfxParticleShape.PIXEL_SPARK),
                lightingConfig = VfxLightingConfig(bloomRadiusMultiplier = 1.50f, bloomAlpha = 0.48f),
                sfxReference = "sfx_energy_beam",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_energy_wave_sweep",
                displayName = "Morphin Energy Wave",
                category = VfxCategory.VFX_02_ENERGY_COMBAT,
                associatedEventOrAbility = "energy_wave_aoe",
                pattern = VfxRenderPattern.ENERGY_WAVE_SWEEP,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.ENERGY_SPHERE,
                timing = VfxStageTiming.SIGNATURE_SPECIAL,
                attachment = VfxAttachmentPoint.PROJECTILE_PATH,
                particleConfig = VfxParticleConfig(count = 16, shape = VfxParticleShape.STAR_CROSS),
                sfxReference = "sfx_energy_wave",
            ),
        )

        // =====================================================================
        // VFX 03 — ELEMENTAL COMBAT (ALL 10 DISTINCT ELEMENTS)
        // =====================================================================
        VfxElementType.entries.filter { it != VfxElementType.NONE }.forEach { elem ->
            add(
                VfxEffectSpec(
                    id = "vfx_elem_${elem.name.lowercase()}",
                    displayName = "${elem.displayName} Elemental Surge",
                    category = VfxCategory.VFX_03_ELEMENTAL_COMBAT,
                    associatedEventOrAbility = "elemental_${elem.name.lowercase()}",
                    pattern = VfxRenderPattern.ELEMENTAL_SIGNATURE_BURST,
                    isReusableFoundation = true,
                    element = elem,
                    spriteSheet = VfxSheetRefs.forElement(elem),
                    timing = VfxStageTiming.SIGNATURE_SPECIAL,
                    attachment = VfxAttachmentPoint.TARGET_CENTER,
                    defaultPrimaryColor = elem.coreColor,
                    defaultSecondaryColor = elem.rimColor,
                    particleConfig = VfxParticleConfig(
                        count = 16,
                        shape = elem.particleSilhouette,
                        spreadRadiusDp = 48f,
                        riseBias = if (elem == VfxElementType.FIRE || elem == VfxElementType.POISON) 0.55f else 0.2f,
                        includeSmokeAftermath = elem == VfxElementType.FIRE || elem == VfxElementType.EARTH,
                    ),
                    lightingConfig = VfxLightingConfig(
                        bloomRadiusMultiplier = 1.48f,
                        bloomAlpha = 0.46f,
                        screenFlashCapAlpha = 0.16f,
                    ),
                    performancePriority = VfxPerformancePriority.HIGH,
                    sfxReference = "sfx_elem_${elem.name.lowercase()}",
                ),
            )
        }

        // =====================================================================
        // VFX 04 — WEAPON EFFECTS (ALL 10 WEAPON FAMILIES)
        // =====================================================================
        VfxWeaponFamily.entries.forEach { family ->
            val pattern = when (family) {
                VfxWeaponFamily.BOW -> VfxRenderPattern.BOW_ENERGY_VOLLEY
                VfxWeaponFamily.BLASTER -> VfxRenderPattern.BLASTER_BARRAGE
                VfxWeaponFamily.COMBINED_WEAPON -> VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE
                VfxWeaponFamily.SWORD -> VfxRenderPattern.SWORD_ARC_SLASH
                VfxWeaponFamily.AXE -> VfxRenderPattern.AXE_HEAVY_CLEAVE
                VfxWeaponFamily.SPEAR -> VfxRenderPattern.SPEAR_PIERCE_THRUST
                VfxWeaponFamily.DAGGER -> VfxRenderPattern.DAGGER_CROSS_FLURRY
                VfxWeaponFamily.STAFF -> VfxRenderPattern.STAFF_SHOCK_SWING
                VfxWeaponFamily.SIGNATURE_UNIQUE, VfxWeaponFamily.SPECIAL_FORM -> VfxRenderPattern.WEAPON_ATTACHED_TRAIL
            }
            val weaponSheet = when (family) {
                VfxWeaponFamily.SWORD, VfxWeaponFamily.SPECIAL_FORM -> VfxSheetRefs.SWORD_SLASH
                VfxWeaponFamily.DAGGER -> VfxSheetRefs.DAGGER_FLURRY
                VfxWeaponFamily.AXE -> VfxSheetRefs.HEAVY_CLEAVE
                VfxWeaponFamily.SPEAR, VfxWeaponFamily.BOW -> VfxSheetRefs.SPEAR_THRUST
                VfxWeaponFamily.BLASTER -> VfxSheetRefs.ENERGY_BOLT
                VfxWeaponFamily.STAFF -> VfxSheetRefs.ENERGY_SPHERE
                VfxWeaponFamily.COMBINED_WEAPON -> VfxSheetRefs.ENERGY_BEAM
                VfxWeaponFamily.SIGNATURE_UNIQUE -> VfxSheetRefs.HIT_SPARK
            }
            add(
                VfxEffectSpec(
                    id = "vfx_weapon_${family.name.lowercase()}",
                    displayName = "${family.displayName} Signature Technique",
                    category = VfxCategory.VFX_04_WEAPON_EFFECTS,
                    associatedEventOrAbility = "weapon_family_${family.name.lowercase()}",
                    pattern = pattern,
                    isReusableFoundation = family != VfxWeaponFamily.COMBINED_WEAPON,
                    weaponFamily = family,
                    spriteSheet = weaponSheet,
                    timing = if (family == VfxWeaponFamily.COMBINED_WEAPON) VfxStageTiming.COLOSSAL_FINISHER else VfxStageTiming.SIGNATURE_SPECIAL,
                    attachment = if (family == VfxWeaponFamily.BOW || family == VfxWeaponFamily.BLASTER) {
                        VfxAttachmentPoint.PROJECTILE_PATH
                    } else {
                        VfxAttachmentPoint.CASTER_WEAPON_TIP
                    },
                    scale = if (family == VfxWeaponFamily.COMBINED_WEAPON) 1.28f else 1.08f,
                    particleConfig = VfxParticleConfig(count = 14, shape = VfxParticleShape.PIXEL_SPARK),
                    performancePriority = VfxPerformancePriority.HIGH,
                    sfxReference = "sfx_weapon_${family.name.lowercase()}",
                ),
            )
        }

        // =====================================================================
        // VFX 05 — HEALING AND SUPPORT (SINGLE VS. MULTI/TEAM SCOPE)
        // =====================================================================
        add(
            VfxEffectSpec(
                id = "vfx_support_heal_single",
                displayName = "Single-Target Restoration Beacon",
                category = VfxCategory.VFX_05_HEALING_SUPPORT,
                associatedEventOrAbility = "heal_single_ally",
                pattern = VfxRenderPattern.HEAL_SINGLE_BEACON,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.HEAL_SINGLE,
                timing = VfxStageTiming.SIGNATURE_SPECIAL,
                attachment = VfxAttachmentPoint.TARGET_CENTER,
                defaultPrimaryColor = DragonEmerald,
                defaultSecondaryColor = VfxPaletteTokens.HealMint,
                particleConfig = VfxParticleConfig(count = 12, shape = VfxParticleShape.HEAL_PLUS, riseBias = 0.72f),
                lightingConfig = VfxLightingConfig(bloomAlpha = 0.40f, screenFlashCapAlpha = 0.08f),
                performancePriority = VfxPerformancePriority.HIGH,
                sfxReference = "sfx_heal_single",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_support_heal_team",
                displayName = "Squad Sanctuary Wave",
                category = VfxCategory.VFX_05_HEALING_SUPPORT,
                associatedEventOrAbility = "heal_team_allies",
                pattern = VfxRenderPattern.HEAL_TEAM_SANCTUARY,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.HEAL_TEAM,
                timing = VfxStageTiming.SIGNATURE_SPECIAL,
                attachment = VfxAttachmentPoint.TEAM_AURA,
                defaultPrimaryColor = DragonEmerald,
                defaultSecondaryColor = MorphinGold,
                scale = 1.22f,
                particleConfig = VfxParticleConfig(count = 18, shape = VfxParticleShape.HEAL_PLUS, riseBias = 0.65f),
                lightingConfig = VfxLightingConfig(bloomAlpha = 0.45f, screenFlashCapAlpha = 0.12f),
                performancePriority = VfxPerformancePriority.HIGH,
                sfxReference = "sfx_heal_team",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_support_ep_restore",
                displayName = "Morphin Energy Conduit",
                category = VfxCategory.VFX_05_HEALING_SUPPORT,
                associatedEventOrAbility = "energy_restoration_support",
                pattern = VfxRenderPattern.ENERGY_RESTORE_RING,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.HEAL_SINGLE,
                timing = VfxStageTiming.REACTIVE_BURST,
                attachment = VfxAttachmentPoint.TARGET_CENTER,
                defaultPrimaryColor = CyberCyan,
                defaultSecondaryColor = MorphinGold,
                particleConfig = VfxParticleConfig(count = 12, shape = VfxParticleShape.STAR_CROSS, riseBias = 0.50f),
                sfxReference = "sfx_ep_restore",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_support_cleanse",
                displayName = "Grid Purification Cleanse",
                category = VfxCategory.VFX_05_HEALING_SUPPORT,
                associatedEventOrAbility = "cleanse_debuffs",
                pattern = VfxRenderPattern.CLEANSE_PURIFICATION,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.HEAL_TEAM,
                timing = VfxStageTiming.SIGNATURE_SPECIAL,
                attachment = VfxAttachmentPoint.TEAM_AURA,
                defaultPrimaryColor = Color(0xFFE0F7FA),
                defaultSecondaryColor = MorphinGold,
                particleConfig = VfxParticleConfig(count = 14, shape = VfxParticleShape.STAR_CROSS, riseBias = 0.60f),
                sfxReference = "sfx_cleanse",
            ),
        )

        // =====================================================================
        // VFX 06 — BUFFS & DEBUFFS (ALL 17 EXISTING + 6 FUTURE — DISTINCT GEOMETRY)
        // =====================================================================
        StatusEffectType.entries.forEach { status ->
            val glyph = statusGlyphFor(status)
            val (c1, c2, shape) = statusVisualTokens(status)
            add(
                VfxEffectSpec(
                    id = "vfx_status_${status.name.lowercase()}",
                    displayName = "${status.label} Status Aura",
                    category = VfxCategory.VFX_06_BUFFS_DEBUFFS,
                    associatedEventOrAbility = "status_${status.name.lowercase()}",
                    pattern = VfxRenderPattern.STATUS_GEOMETRIC_GLYPH,
                    isReusableFoundation = true,
                    element = elementForStatus(status),
                    statusGlyph = glyph,
                    timing = VfxStageTiming.REACTIVE_BURST,
                    playbackBehavior = VfxPlaybackBehavior.ONE_SHOT,
                    attachment = if (status == StatusEffectType.STUN || status == StatusEffectType.SLEEP) {
                        VfxAttachmentPoint.TARGET_HEAD
                    } else {
                        VfxAttachmentPoint.TARGET_CENTER
                    },
                    defaultPrimaryColor = c1,
                    defaultSecondaryColor = c2,
                    particleConfig = VfxParticleConfig(
                        count = 10,
                        shape = shape,
                        riseBias = if (status.isBeneficial) 0.55f else -0.10f,
                    ),
                    lightingConfig = VfxLightingConfig(bloomAlpha = 0.30f, screenFlashCapAlpha = 0.04f),
                    performancePriority = VfxPerformancePriority.STANDARD,
                    sfxReference = if (status.isBeneficial) "sfx_buff_apply" else "sfx_debuff_apply",
                ),
            )
        }
        // Future-ready extensible Buff/Debuff specs (Speed+, Crit+, Damage Reduction, Freeze, Shock, Paralysis)
        listOf(
            Triple("vfx_status_speed_up", "Speed Enhancement", VfxStatusGlyph.SPEED_WINGS),
            Triple("vfx_status_crit_up", "Critical Enhancement", VfxStatusGlyph.CRIT_CROSSHAIR),
            Triple("vfx_status_damage_reduction", "Damage Reduction Ward", VfxStatusGlyph.IRON_DIAMOND),
            Triple("vfx_status_freezing", "Cryo Freeze Lock", VfxStatusGlyph.FROST_PRISM),
            Triple("vfx_status_shock", "Voltaic Shock", VfxStatusGlyph.SHOCK_ZIGZAG),
            Triple("vfx_status_paralysis", "Neural Paralysis", VfxStatusGlyph.SHOCK_ZIGZAG),
        ).forEach { (id, name, glyph) ->
            add(
                VfxEffectSpec(
                    id = id,
                    displayName = name,
                    category = VfxCategory.VFX_06_BUFFS_DEBUFFS,
                    associatedEventOrAbility = id,
                    pattern = VfxRenderPattern.STATUS_GEOMETRIC_GLYPH,
                    isReusableFoundation = true,
                    statusGlyph = glyph,
                    timing = VfxStageTiming.REACTIVE_BURST,
                    attachment = VfxAttachmentPoint.TARGET_CENTER,
                    defaultPrimaryColor = if (id.contains("freezing")) VfxElementType.ICE.coreColor else CyberCyan,
                    defaultSecondaryColor = MorphinGold,
                    particleConfig = VfxParticleConfig(count = 9, shape = VfxParticleShape.HEX_SHARD),
                ),
            )
        }

        // =====================================================================
        // VFX 07 — DEFENSIVE EFFECTS
        // =====================================================================
        add(
            VfxEffectSpec(
                id = "vfx_def_energy_shield",
                displayName = "Hexagonal Grid Barrier",
                category = VfxCategory.VFX_07_DEFENSIVE,
                associatedEventOrAbility = "shield_barrier_activation",
                pattern = VfxRenderPattern.DEFENSE_HEX_SHIELD,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.SHIELD_HEX,
                timing = VfxStageTiming.SIGNATURE_SPECIAL,
                attachment = VfxAttachmentPoint.TARGET_CENTER,
                defaultPrimaryColor = CyberCyan,
                defaultSecondaryColor = Color(0xFFE0F7FA),
                particleConfig = VfxParticleConfig(count = 10, shape = VfxParticleShape.HEX_SHARD),
                lightingConfig = VfxLightingConfig(bloomAlpha = 0.42f, screenFlashCapAlpha = 0.08f),
                performancePriority = VfxPerformancePriority.HIGH,
                sfxReference = "sfx_shield_up",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_def_shield_impact",
                displayName = "Barrier Absorption Ripple",
                category = VfxCategory.VFX_07_DEFENSIVE,
                associatedEventOrAbility = "shield_impact_block",
                pattern = VfxRenderPattern.SHIELD_IMPACT_RIPPLE,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.SHIELD_HEX,
                timing = VfxStageTiming.REACTIVE_BURST,
                attachment = VfxAttachmentPoint.TARGET_CENTER,
                defaultPrimaryColor = CyberCyan,
                defaultSecondaryColor = Color.White,
                particleConfig = VfxParticleConfig(count = 8, shape = VfxParticleShape.HEX_SHARD),
                sfxReference = "sfx_shield_hit",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_def_shield_shatter",
                displayName = "Barrier Destruction Shatter",
                category = VfxCategory.VFX_07_DEFENSIVE,
                associatedEventOrAbility = "shield_broken_shatter",
                pattern = VfxRenderPattern.SHIELD_SHATTER_BURST,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.SHIELD_SHATTER,
                timing = VfxStageTiming.REACTIVE_BURST,
                attachment = VfxAttachmentPoint.TARGET_CENTER,
                defaultPrimaryColor = CyberCyan,
                defaultSecondaryColor = RangerCrimson,
                particleConfig = VfxParticleConfig(count = 16, shape = VfxParticleShape.HEX_SHARD),
                performancePriority = VfxPerformancePriority.HIGH,
                sfxReference = "sfx_shield_break",
            ),
        )

        // =====================================================================
        // VFX 08 — TRANSFORMATIONS AND SUMMONS (NO NEW FORMS ADDED)
        // =====================================================================
        add(
            VfxEffectSpec(
                id = "vfx_summon_power_activation",
                displayName = "Morphin Power Activation Pillar",
                category = VfxCategory.VFX_08_TRANSFORMATIONS_SUMMONS,
                associatedEventOrAbility = "ranger_power_activation",
                pattern = VfxRenderPattern.POWER_ACTIVATION_PILLAR,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.ELEM_LIGHT,
                timing = VfxStageTiming.SIGNATURE_SPECIAL,
                attachment = VfxAttachmentPoint.CASTER_FEET,
                activeLayers = listOf(
                    VfxRenderLayer.BATTLEFIELD_FLOOR,
                    VfxRenderLayer.BEHIND_UNIT,
                    VfxRenderLayer.BASE_EFFECT,
                    VfxRenderLayer.ENERGY_CORE,
                    VfxRenderLayer.OUTER_GLOW,
                    VfxRenderLayer.PARTICLES,
                    VfxRenderLayer.IMPACT_FLASH,
                ),
                defaultPrimaryColor = MorphinGold,
                defaultSecondaryColor = Color.White,
                particleConfig = VfxParticleConfig(count = 16, shape = VfxParticleShape.STAR_CROSS, riseBias = 0.8f),
                sfxReference = "sfx_morph_power",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_summon_weapon_flash",
                displayName = "Signature Weapon Summon Flash",
                category = VfxCategory.VFX_08_TRANSFORMATIONS_SUMMONS,
                associatedEventOrAbility = "weapon_summoning_flash",
                pattern = VfxRenderPattern.WEAPON_SUMMON_FLASH,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.HIT_SPARK,
                timing = VfxStageTiming.REACTIVE_BURST,
                attachment = VfxAttachmentPoint.CASTER_WEAPON_TIP,
                defaultPrimaryColor = MorphinGold,
                defaultSecondaryColor = CyberCyan,
                particleConfig = VfxParticleConfig(count = 10, shape = VfxParticleShape.PIXEL_SPARK),
                sfxReference = "sfx_weapon_summon",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_summon_zord_beacon",
                displayName = "Zord Deployment Sky Beacon",
                category = VfxCategory.VFX_08_TRANSFORMATIONS_SUMMONS,
                associatedEventOrAbility = "zord_summoning_transition",
                pattern = VfxRenderPattern.ZORD_SUMMON_BEACON,
                isReusableFoundation = false,
                spriteSheet = VfxSheetRefs.ZORD_SUMMON,
                timing = VfxStageTiming.COLOSSAL_FINISHER,
                attachment = VfxAttachmentPoint.BATTLEFIELD_CENTER,
                primaryLayer = VfxRenderLayer.BEHIND_UNIT,
                activeLayers = listOf(
                    VfxRenderLayer.BATTLEFIELD_FLOOR,
                    VfxRenderLayer.BEHIND_UNIT,
                    VfxRenderLayer.BASE_EFFECT,
                    VfxRenderLayer.ENERGY_CORE,
                    VfxRenderLayer.OUTER_GLOW,
                    VfxRenderLayer.PARTICLES,
                    VfxRenderLayer.IMPACT_FLASH,
                ),
                defaultPrimaryColor = MorphinGold,
                defaultSecondaryColor = RangerCrimson,
                scale = 1.35f,
                particleConfig = VfxParticleConfig(count = 22, shape = VfxParticleShape.MECHANICAL_SPARK, includeDustGroundPuff = true),
                lightingConfig = VfxLightingConfig(bloomRadiusMultiplier = 1.70f, bloomAlpha = 0.56f, screenFlashCapAlpha = 0.28f),
                performancePriority = VfxPerformancePriority.CRITICAL,
                sfxReference = "sfx_zord_summon",
            ),
        )

        // =====================================================================
        // VFX 09 — ULTIMATE ATTACKS (ALL 10 CINEMATIC STYLES — 8-STAGE CADENCE)
        // =====================================================================
        UltimateCinematicStyle.entries.forEach { style ->
            val elem = elementForUltimateStyle(style)
            val ultSheetResName = when (style) {
                UltimateCinematicStyle.CRIMSON_SLASH_NOVA -> "vfx_ga_blazing_combo_16f"
                UltimateCinematicStyle.EMERALD_DRAGON_STORM -> "vfx_gd_vortex_16f"
                UltimateCinematicStyle.CYBER_JUDGMENT_LOCK -> "vfx_gd_lightstreaks_16f"
                UltimateCinematicStyle.TEMPEST_CYCLONE_CLEAVE -> "vfx_al_twirl_vortex_16f"
                UltimateCinematicStyle.TIDAL_SANCTUARY_WAVE -> "vfx_gd_wavy_blue_16f"
                UltimateCinematicStyle.ARCANE_PHOENIX_SIGIL -> "vfx_al_magic_sigil_16f"
                UltimateCinematicStyle.SOLAR_BEAM_ASCENSION -> "vfx_al_flare_light_16f"
                UltimateCinematicStyle.ORBITAL_STARLIGHT_STRIKE -> "vfx_gd_star_explosion_16f"
                UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION -> "vfx_gd_wavy_purple_16f"
                UltimateCinematicStyle.TURBO_REDLINE_BLITZ -> "vfx_gd_fire_ring_16f"
            }
            val ultSheet = VfxSpriteSheetRef(
                drawableResName = ultSheetResName,
                frameWidthPx = 96,
                frameHeightPx = 96,
                columns = 4,
                rows = 4,
                frameCount = 16,
                frameDurationMs = 70,
                originNormalized = Offset(0.50f, 0.50f),
            )
            add(
                VfxEffectSpec(
                    id = "vfx_ult_${style.name.lowercase()}",
                    displayName = "Ultimate: ${style.name.replace('_', ' ')}",
                    category = VfxCategory.VFX_09_ULTIMATE_ATTACKS,
                    associatedEventOrAbility = "ultimate_${style.name.lowercase()}",
                    pattern = VfxRenderPattern.ULTIMATE_FINISHER_NOVA,
                    isReusableFoundation = false,
                    element = elem,
                    spriteSheet = ultSheet,
                    timing = VfxStageTiming.ULTIMATE_CINEMATIC,
                    playbackBehavior = VfxPlaybackBehavior.CINEMATIC_SEQUENCE,
                    attachment = VfxAttachmentPoint.FULL_SCREEN,
                    primaryLayer = VfxRenderLayer.SCREEN_CINEMATIC,
                    activeLayers = VfxRenderLayer.entries.toList(),
                    defaultPrimaryColor = elem.coreColor,
                    defaultSecondaryColor = MorphinGold,
                    scale = 1.45f,
                    particleConfig = VfxParticleConfig(
                        count = 26,
                        shape = elem.particleSilhouette,
                        spreadRadiusDp = 76f,
                        includeSmokeAftermath = true,
                        includeDustGroundPuff = true,
                    ),
                    lightingConfig = VfxLightingConfig(
                        bloomRadiusMultiplier = 1.85f,
                        bloomAlpha = 0.65f,
                        screenFlashCapAlpha = 0.48f,
                        allowFullScreenTakeover = true,
                    ),
                    performancePriority = VfxPerformancePriority.CRITICAL,
                    sfxReference = "sfx_ultimate_finisher",
                ),
            )
        }

        // =====================================================================
        // VFX 10 — ENEMY COMBAT EFFECTS (ALL 6 FACTIONS + BOSS PHASE SHIFT)
        // =====================================================================
        EnemyFaction.entries.forEach { faction ->
            val factionElem = elementForFaction(faction)
            val factionSheet = when (faction) {
                EnemyFaction.TROOBIAN_ARMADA -> VfxSheetRefs.ENERGY_BEAM
                else -> VfxSheetRefs.forElement(factionElem)
            }
            add(
                VfxEffectSpec(
                    id = "vfx_enemy_${faction.id}",
                    displayName = "${faction.shortLabel} Combat Assault",
                    category = VfxCategory.VFX_10_ENEMY_COMBAT,
                    associatedEventOrAbility = "enemy_faction_${faction.id}",
                    pattern = if (faction == EnemyFaction.TROOBIAN_ARMADA || faction == EnemyFaction.GRID_ANOMALIES) {
                        VfxRenderPattern.ENEMY_FACTION_BEAM
                    } else {
                        VfxRenderPattern.ENEMY_DARK_STRIKE
                    },
                    isReusableFoundation = false,
                    enemyFaction = faction,
                    element = factionElem,
                    spriteSheet = factionSheet,
                    timing = VfxStageTiming.FAST_BASIC,
                    attachment = VfxAttachmentPoint.PROJECTILE_PATH,
                    defaultPrimaryColor = faction.accentColor,
                    defaultSecondaryColor = ShadowViolet,
                    particleConfig = VfxParticleConfig(count = 14, shape = VfxParticleShape.SHADOW_WISP),
                    lightingConfig = VfxLightingConfig(bloomAlpha = 0.44f, screenFlashCapAlpha = 0.14f),
                    performancePriority = VfxPerformancePriority.HIGH,
                    sfxReference = "sfx_enemy_attack",
                ),
            )
        }
        add(
            VfxEffectSpec(
                id = "vfx_enemy_boss_phase_shift",
                displayName = "Boss Phase Escalation Surge",
                category = VfxCategory.VFX_10_ENEMY_COMBAT,
                associatedEventOrAbility = "boss_phase_shift",
                pattern = VfxRenderPattern.BOSS_PHASE_AURA,
                isReusableFoundation = false,
                element = VfxElementType.DARKNESS,
                spriteSheet = VfxSheetRefs.ELEM_DARKNESS,
                timing = VfxStageTiming.SIGNATURE_SPECIAL,
                attachment = VfxAttachmentPoint.CASTER_ORIGIN,
                primaryLayer = VfxRenderLayer.BASE_EFFECT,
                activeLayers = listOf(
                    VfxRenderLayer.BEHIND_UNIT,
                    VfxRenderLayer.BASE_EFFECT,
                    VfxRenderLayer.ENERGY_CORE,
                    VfxRenderLayer.OUTER_GLOW,
                    VfxRenderLayer.PARTICLES,
                    VfxRenderLayer.IMPACT_FLASH,
                ),
                defaultPrimaryColor = RangerCrimson,
                defaultSecondaryColor = ShadowViolet,
                scale = 1.35f,
                particleConfig = VfxParticleConfig(count = 20, shape = VfxParticleShape.SHADOW_WISP, includeDustGroundPuff = true),
                lightingConfig = VfxLightingConfig(bloomRadiusMultiplier = 1.65f, bloomAlpha = 0.54f, screenFlashCapAlpha = 0.24f),
                performancePriority = VfxPerformancePriority.CRITICAL,
                sfxReference = "sfx_boss_phase",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_king_mondo_ear_sparks",
                displayName = "King Mondo Angry Ear-Sparks",
                category = VfxCategory.VFX_10_ENEMY_COMBAT,
                associatedEventOrAbility = "king_mondo_ear_sparks",
                pattern = VfxRenderPattern.BOSS_PHASE_AURA,
                isReusableFoundation = true,
                enemyFaction = EnemyFaction.MACHINE_EMPIRE,
                element = VfxElementType.LIGHTNING,
                spriteSheet = VfxSheetRefs.ELEM_LIGHTNING,
                timing = VfxStageTiming.SIGNATURE_SPECIAL,
                attachment = VfxAttachmentPoint.CASTER_ORIGIN,
                primaryLayer = VfxRenderLayer.IMPACT_FLASH,
                activeLayers = listOf(
                    VfxRenderLayer.ENERGY_CORE,
                    VfxRenderLayer.PARTICLES,
                    VfxRenderLayer.IMPACT_FLASH,
                ),
                defaultPrimaryColor = Color(0xFFF8FAFC),
                defaultSecondaryColor = Color(0xFF7DD3FC),
                scale = 1.15f,
                particleConfig = VfxParticleConfig(count = 24, shape = VfxParticleShape.MECHANICAL_SPARK, includeDustGroundPuff = false),
                lightingConfig = VfxLightingConfig(bloomRadiusMultiplier = 1.25f, bloomAlpha = 0.38f, screenFlashCapAlpha = 0.08f),
                performancePriority = VfxPerformancePriority.HIGH,
                sfxReference = "sfx_electric_sparks",
            ),
        )

        // =====================================================================
        // VFX 11 — ZORD COMBAT (HEAVY MECHANICAL WEIGHT & COMPONENT BREAKS)
        // =====================================================================
        add(
            VfxEffectSpec(
                id = "vfx_zord_mechanical_strike",
                displayName = "Zord Heavy Chassis Impact",
                category = VfxCategory.VFX_11_ZORD_COMBAT,
                associatedEventOrAbility = "zord_physical_strike",
                pattern = VfxRenderPattern.GROUND_DUST_SLAM,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.GROUND_SLAM,
                timing = VfxStageTiming.SIGNATURE_SPECIAL,
                attachment = VfxAttachmentPoint.TARGET_CENTER,
                primaryLayer = VfxRenderLayer.BASE_EFFECT,
                activeLayers = listOf(
                    VfxRenderLayer.BATTLEFIELD_FLOOR,
                    VfxRenderLayer.BASE_EFFECT,
                    VfxRenderLayer.OUTER_GLOW,
                    VfxRenderLayer.PARTICLES,
                    VfxRenderLayer.IMPACT_FLASH,
                ),
                defaultPrimaryColor = MorphinGold,
                defaultSecondaryColor = RangerCrimson,
                scale = 1.30f,
                particleConfig = VfxParticleConfig(
                    count = 18,
                    shape = VfxParticleShape.MECHANICAL_SPARK,
                    spreadRadiusDp = 62f,
                    includeDustGroundPuff = true,
                    includeSmokeAftermath = true,
                ),
                lightingConfig = VfxLightingConfig(bloomRadiusMultiplier = 1.55f, bloomAlpha = 0.48f, screenFlashCapAlpha = 0.20f),
                performancePriority = VfxPerformancePriority.HIGH,
                sfxReference = "sfx_zord_slam",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_zord_energy_cannon",
                displayName = "Zord Heavy Energy Cannon",
                category = VfxCategory.VFX_11_ZORD_COMBAT,
                associatedEventOrAbility = "zord_beam_cannon",
                pattern = VfxRenderPattern.ZORD_MECHANICAL_CANNON,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.ENERGY_BEAM,
                timing = VfxStageTiming.SIGNATURE_SPECIAL,
                attachment = VfxAttachmentPoint.PROJECTILE_PATH,
                defaultPrimaryColor = CyberCyan,
                defaultSecondaryColor = MorphinGold,
                scale = 1.32f,
                particleConfig = VfxParticleConfig(
                    count = 20,
                    shape = VfxParticleShape.MECHANICAL_SPARK,
                    spreadRadiusDp = 64f,
                    includeSmokeAftermath = true,
                ),
                lightingConfig = VfxLightingConfig(bloomRadiusMultiplier = 1.65f, bloomAlpha = 0.54f, screenFlashCapAlpha = 0.22f),
                performancePriority = VfxPerformancePriority.HIGH,
                sfxReference = "sfx_zord_cannon",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_zord_missile_salvo",
                displayName = "Zord Tactical Missile Volley",
                category = VfxCategory.VFX_11_ZORD_COMBAT,
                associatedEventOrAbility = "zord_missile_barrage",
                pattern = VfxRenderPattern.ZORD_MISSILE_SALVO,
                isReusableFoundation = false,
                zordOrMegazordId = "zord_dragonzord",
                spriteSheet = VfxSheetRefs.ZORD_EXPLOSION,
                timing = VfxStageTiming.SIGNATURE_SPECIAL,
                attachment = VfxAttachmentPoint.PROJECTILE_PATH,
                defaultPrimaryColor = DragonEmerald,
                defaultSecondaryColor = MorphinGold,
                scale = 1.32f,
                particleConfig = VfxParticleConfig(count = 20, shape = VfxParticleShape.FLAME_TONGUE, includeSmokeAftermath = true),
                performancePriority = VfxPerformancePriority.HIGH,
                sfxReference = "sfx_zord_missiles",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_zord_component_break",
                displayName = "Zord Armor Component Breach",
                category = VfxCategory.VFX_11_ZORD_COMBAT,
                associatedEventOrAbility = "zord_component_break",
                pattern = VfxRenderPattern.ZORD_COMPONENT_BREAK_SPARKS,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.ZORD_EXPLOSION,
                timing = VfxStageTiming.REACTIVE_BURST,
                attachment = VfxAttachmentPoint.TARGET_CENTER,
                defaultPrimaryColor = MorphinGold,
                defaultSecondaryColor = Color(0xFFFF6D00),
                scale = 1.24f,
                particleConfig = VfxParticleConfig(
                    count = 18,
                    shape = VfxParticleShape.MECHANICAL_SPARK,
                    includeSmokeAftermath = true,
                ),
                lightingConfig = VfxLightingConfig(bloomAlpha = 0.52f, screenFlashCapAlpha = 0.18f),
                performancePriority = VfxPerformancePriority.CRITICAL,
                sfxReference = "sfx_component_break",
            ),
        )

        // =====================================================================
        // VFX 12 — MEGAZORD COMBAT (COLOSSAL COMBINED SCALE — NOT ENLARGED RANGER VFX)
        // =====================================================================
        add(
            VfxEffectSpec(
                id = "vfx_megazord_colossal_slash",
                displayName = "Megazord Power Sword Execution",
                category = VfxCategory.VFX_12_MEGAZORD_COMBAT,
                associatedEventOrAbility = "megazord_heavy_sword_attack",
                pattern = VfxRenderPattern.MEGAZORD_COLOSSAL_SLASH,
                isReusableFoundation = false,
                zordOrMegazordId = "zord_dino_megazord",
                spriteSheet = VfxSheetRefs.HEAVY_CLEAVE,
                timing = VfxStageTiming.COLOSSAL_FINISHER,
                attachment = VfxAttachmentPoint.PROJECTILE_PATH,
                defaultPrimaryColor = MorphinGold,
                defaultSecondaryColor = RangerCrimson,
                scale = 1.50f,
                particleConfig = VfxParticleConfig(
                    count = 24,
                    shape = VfxParticleShape.JAGGED_BOLT,
                    spreadRadiusDp = 78f,
                    includeDustGroundPuff = true,
                    includeSmokeAftermath = true,
                ),
                lightingConfig = VfxLightingConfig(
                    bloomRadiusMultiplier = 1.80f,
                    bloomAlpha = 0.62f,
                    screenFlashCapAlpha = 0.36f,
                    allowFullScreenTakeover = true,
                ),
                performancePriority = VfxPerformancePriority.CRITICAL,
                sfxReference = "sfx_megazord_slash",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_megazord_finisher_beam",
                displayName = "Megazord Combined Energy Finisher",
                category = VfxCategory.VFX_12_MEGAZORD_COMBAT,
                associatedEventOrAbility = "megazord_combination_finisher",
                pattern = VfxRenderPattern.MEGAZORD_FINISHER_BEAM,
                isReusableFoundation = false,
                zordOrMegazordId = "combo_mega_dragonzord",
                spriteSheet = VfxSheetRefs.MEGAZORD_FINISHER,
                timing = VfxStageTiming.COLOSSAL_FINISHER,
                playbackBehavior = VfxPlaybackBehavior.CINEMATIC_SEQUENCE,
                attachment = VfxAttachmentPoint.PROJECTILE_PATH,
                defaultPrimaryColor = MorphinGold,
                defaultSecondaryColor = DragonEmerald,
                scale = 1.55f,
                particleConfig = VfxParticleConfig(
                    count = 28,
                    shape = VfxParticleShape.STAR_CROSS,
                    spreadRadiusDp = 82f,
                    includeDustGroundPuff = true,
                    includeSmokeAftermath = true,
                ),
                lightingConfig = VfxLightingConfig(
                    bloomRadiusMultiplier = 1.90f,
                    bloomAlpha = 0.66f,
                    screenFlashCapAlpha = 0.42f,
                    allowFullScreenTakeover = true,
                ),
                performancePriority = VfxPerformancePriority.CRITICAL,
                sfxReference = "sfx_megazord_finisher",
            ),
        )

        // =====================================================================
        // VFX 13 — BATTLEFIELD & ENVIRONMENTAL EFFECTS (CONTROLLED, NON-OBSTRUCTIVE)
        // =====================================================================
        add(
            VfxEffectSpec(
                id = "vfx_env_ground_fracture",
                displayName = "Localized Ground Impact Fracture",
                category = VfxCategory.VFX_13_BATTLEFIELD_EFFECTS,
                associatedEventOrAbility = "battlefield_ground_cracks",
                pattern = VfxRenderPattern.BATTLEFIELD_CRACK_RESIDUE,
                isReusableFoundation = true,
                timing = VfxStageTiming.SIGNATURE_SPECIAL,
                attachment = VfxAttachmentPoint.TARGET_FEET,
                primaryLayer = VfxRenderLayer.BATTLEFIELD_FLOOR,
                activeLayers = listOf(VfxRenderLayer.BATTLEFIELD_FLOOR, VfxRenderLayer.PARTICLES),
                defaultPrimaryColor = VfxPaletteTokens.DustWarm,
                defaultSecondaryColor = MorphinGold,
                alpha = 0.78f,
                particleConfig = VfxParticleConfig(count = 8, shape = VfxParticleShape.DUST_PUFF, includeDustGroundPuff = true),
                lightingConfig = VfxLightingConfig(enableLocalizedBloom = false, screenFlashCapAlpha = 0f),
                performancePriority = VfxPerformancePriority.AMBIENT,
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_env_aftermath_smoke",
                displayName = "Explosion Aftermath Smoke & Embers",
                category = VfxCategory.VFX_13_BATTLEFIELD_EFFECTS,
                associatedEventOrAbility = "battlefield_smoke_embers",
                pattern = VfxRenderPattern.BATTLEFIELD_SMOKE_EMBERS,
                isReusableFoundation = true,
                timing = VfxStageTiming.SIGNATURE_SPECIAL,
                attachment = VfxAttachmentPoint.TARGET_CENTER,
                primaryLayer = VfxRenderLayer.SMOKE_AFTERMATH,
                activeLayers = listOf(VfxRenderLayer.SMOKE_AFTERMATH, VfxRenderLayer.PARTICLES),
                defaultPrimaryColor = VfxPaletteTokens.SmokeSlate,
                defaultSecondaryColor = MorphinGold,
                alpha = 0.72f,
                particleConfig = VfxParticleConfig(count = 10, shape = VfxParticleShape.SMOKE_PLUME, riseBias = 0.7f),
                lightingConfig = VfxLightingConfig(enableLocalizedBloom = false, screenFlashCapAlpha = 0f),
                performancePriority = VfxPerformancePriority.AMBIENT,
            ),
        )

        // =====================================================================
        // VFX 14 — VICTORY AND FINISHING EFFECTS
        // =====================================================================
        add(
            VfxEffectSpec(
                id = "vfx_finish_target_defeat",
                displayName = "Enemy Defeat Pixel Dissolve",
                category = VfxCategory.VFX_14_VICTORY_FINISHING,
                associatedEventOrAbility = "target_defeated_dissolve",
                pattern = VfxRenderPattern.TARGET_DEFEAT_DISSOLVE,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.DEFEAT_DISSOLVE,
                timing = VfxStageTiming.SIGNATURE_SPECIAL,
                attachment = VfxAttachmentPoint.TARGET_CENTER,
                defaultPrimaryColor = MorphinGold,
                defaultSecondaryColor = RangerCrimson,
                particleConfig = VfxParticleConfig(count = 18, shape = VfxParticleShape.PIXEL_SPARK, includeSmokeAftermath = true),
                lightingConfig = VfxLightingConfig(bloomAlpha = 0.48f, screenFlashCapAlpha = 0.16f),
                performancePriority = VfxPerformancePriority.HIGH,
                sfxReference = "sfx_enemy_defeat",
            ),
        )
        add(
            VfxEffectSpec(
                id = "vfx_finish_victory_burst",
                displayName = "Squad Victory Starburst",
                category = VfxCategory.VFX_14_VICTORY_FINISHING,
                associatedEventOrAbility = "battle_victory_celebration",
                pattern = VfxRenderPattern.VICTORY_CELEBRATION_BURST,
                isReusableFoundation = true,
                spriteSheet = VfxSheetRefs.VICTORY_BURST,
                timing = VfxStageTiming.COLOSSAL_FINISHER,
                attachment = VfxAttachmentPoint.TEAM_AURA,
                defaultPrimaryColor = MorphinGold,
                defaultSecondaryColor = CyberCyan,
                particleConfig = VfxParticleConfig(count = 22, shape = VfxParticleShape.STAR_CROSS, riseBias = 0.85f),
                lightingConfig = VfxLightingConfig(bloomAlpha = 0.50f, screenFlashCapAlpha = 0.18f),
                performancePriority = VfxPerformancePriority.HIGH,
                sfxReference = "sfx_victory_fanfare",
            ),
        )
    }

    private val builtInMap: Map<String, VfxEffectSpec> = builtInSpecs.associateBy { it.id }

    /**
     * Registers a new unique VFX specification at runtime (extensible for future Rangers/seasons/enemies).
     * Rejects duplicate IDs rather than creating duplicates (Art Bible Section 4A).
     */
    fun register(spec: VfxEffectSpec): Boolean {
        if (builtInMap.containsKey(spec.id) || customEntries.containsKey(spec.id)) {
            synchronized(duplicateRegistrationAttempts) {
                duplicateRegistrationAttempts.add(spec.id)
            }
            return false
        }
        customEntries[spec.id] = spec
        return true
    }

    fun unregisterCustom(id: String): Boolean = customEntries.remove(id) != null

    fun allSpecs(): List<VfxEffectSpec> = builtInSpecs + customEntries.values

    private val effectIdAliases: Map<String, String> = mapOf(
        "vfx_weapon_blaster_fire" to "vfx_weapon_blaster",
        "vfx_weapon_combined_fire" to "vfx_weapon_combined_weapon",
        "vfx_weapon_bow_volley" to "vfx_weapon_bow",
    )

    fun getById(id: String?): VfxEffectSpec? {
        if (id.isNullOrBlank()) return null
        val canonicalId = effectIdAliases[id] ?: id
        return builtInMap[canonicalId] ?: customEntries[canonicalId] ?: customEntries[id]
    }

    fun entriesByCategory(category: VfxCategory): List<VfxEffectSpec> =
        allSpecs().filter { it.category == category }

    fun resolveOrFallback(id: String?): Pair<VfxEffectSpec, Boolean> {
        val exact = getById(id)
        if (exact != null) return exact to false
        val coreFallback = builtInMap["vfx_core_impact_flash"] ?: builtInSpecs.first()
        return coreFallback to true
    }

    fun auditSummary(): VfxRegistryAuditSummary {
        val specs = allSpecs()
        val uniqueIds = specs.map { it.id }.toSet()
        val categories = specs.map { it.category }.toSet()
        val elements = specs.map { it.element }.filter { it != VfxElementType.NONE }.toSet()
        val weapons = specs.mapNotNull { it.weaponFamily }.toSet()
        val coveredStatuses = StatusEffectType.entries.filter { getById("vfx_status_${it.name.lowercase()}") != null }.toSet()
        return VfxRegistryAuditSummary(
            totalRegisteredEffects = specs.size,
            duplicateIdCount = specs.size - uniqueIds.size,
            coveredCategories = categories,
            missingCategories = VfxCategory.entries.toSet() - categories,
            coveredElements = elements,
            coveredWeaponFamilies = weapons,
            coveredStatuses = coveredStatuses,
            reusableFoundationCount = specs.count { it.isReusableFoundation },
            uniqueSignatureCount = specs.count { !it.isReusableFoundation },
        )
    }

    /**
     * Resolves the 3-Layer Visual Identity (Ranger/Unit + Weapon + Ability) for any combat event.
     * Critically respects actual character lore, motif, and move semantics — NEVER blindly maps
     * suit color to element (e.g., SPD Red uses Energy/Blaster, not Fire; MMPR Blue uses Lightning, not Water).
     */
    fun resolveIdentityContext(event: CombatVfxEvent): VfxIdentityContext {
        val rangerDef = GameCatalog.getRanger(event.attackerId)
        val animProfile = if (rangerDef != null) RangerAnimationCatalog.profileFor(event.attackerId) else null
        val weaponStyle = event.weaponStyle ?: if (rangerDef != null) {
            Hd2dSignatureWeaponRegistry.styleForRanger(event.attackerId)
        } else {
            null
        }
        val weaponFamily = VfxWeaponFamily.fromWeaponStyle(weaponStyle)
        val motif = event.energyMotif ?: animProfile?.energyMotif
        val faction = event.enemyFaction ?: resolveFactionFromUnitId(event.attackerId)
        val resolvedElement = resolveElementFromAbilityContext(event, motif, faction)

        val requestedAltId = event.equippedAlternateWeaponId?.trim()?.takeIf { it.isNotBlank() }
        val validAltWeaponDef = if (!event.isZord && !event.isMegazord && requestedAltId != null) {
            (com.example.model.MachineWeaponCatalog.weaponById(requestedAltId)
                ?: com.example.model.InnateLoadoutWeaponCatalog.weaponById(requestedAltId))?.takeIf { def ->
                event.attackerId.isBlank() || def.rangerId.equals(event.attackerId, ignoreCase = true)
            }
        } else {
            null
        }
        val validAltWeaponId = validAltWeaponDef?.id

        val resolvedZordId = event.zordOrMegazordId?.takeIf { it.isNotBlank() }
            ?: if (event.isZord || event.isMegazord) event.attackerId.takeIf { it.isNotBlank() } else null

        val resolvedFaction = faction ?: if (
            event.vfxKind == VfxKind.ENEMY_STRIKE ||
            event.vfxKind == VfxKind.ENEMY_ABILITY ||
            event.vfxKind == VfxKind.BOSS_PHASE_SHIFT
        ) {
            event.enemyCodexKey?.takeIf { it.isNotBlank() }?.let { key ->
                CombatCodexCatalog.profiles.firstOrNull { it.enemyKey == key }?.faction
            }
        } else {
            null
        }

        return VfxIdentityContext(
            unitId = event.attackerId,
            season = event.season ?: rangerDef?.season,
            energyMotif = motif,
            weaponStyle = weaponStyle,
            weaponFamily = weaponFamily,
            element = resolvedElement,
            primaryColor = event.primaryColor,
            secondaryColor = event.secondaryColor,
            isZord = event.isZord,
            isMegazord = event.isMegazord,
            zordOrMegazordId = resolvedZordId,
            enemyFaction = resolvedFaction,
            enemyTier = event.enemyTier,
            gridPowerStyle = event.gridPowerStyle,
            comboStyle = event.comboStyle,
            ultimateStyle = event.ultimateStyle,
            equippedAlternateWeaponId = validAltWeaponId,
            preferResolvedWeaponPalette = event.preferResolvedWeaponPalette && validAltWeaponId != null,
            suitFormId = event.suitFormId?.trim()?.takeIf { it.isNotBlank() },
            vfxKind = event.vfxKind,
            enemyCodexKey = event.enemyCodexKey?.trim()?.takeIf { it.isNotBlank() },
            abilityName = event.abilityName?.trim()?.takeIf { it.isNotBlank() },
        )
    }

    /**
     * Resolves the primary [VfxEffectSpec] for a live [CombatVfxEvent] without duplicating logic.
     */
    fun resolveSpecForEvent(event: CombatVfxEvent, identity: VfxIdentityContext): Pair<VfxEffectSpec, Boolean> {
        // Explicit override takes precedence if valid
        if (!event.explicitEffectId.isNullOrBlank()) {
            val found = getById(event.explicitEffectId)
            if (found != null) return found to false
        }

        val targetId = when (event.eventType) {
            CombatVfxEventType.ULTIMATE_ACTIVATED -> {
                val style = event.ultimateStyle ?: UltimateCinematicStyle.CRIMSON_SLASH_NOVA
                "vfx_ult_${style.name.lowercase()}"
            }
            CombatVfxEventType.ZORD_SUMMONED -> "vfx_summon_zord_beacon"
            CombatVfxEventType.ZORD_COMPONENT_BROKEN -> "vfx_zord_component_break"
            CombatVfxEventType.BOSS_PHASE_SHIFT -> "vfx_enemy_boss_phase_shift"
            CombatVfxEventType.TARGET_DEFEATED -> "vfx_finish_target_defeat"
            CombatVfxEventType.BATTLE_COMPLETED_VICTORY -> "vfx_finish_victory_burst"
            CombatVfxEventType.SHIELD_ACTIVATED -> "vfx_def_energy_shield"
            CombatVfxEventType.SHIELD_IMPACTED -> "vfx_def_shield_impact"
            CombatVfxEventType.SHIELD_BROKEN -> "vfx_def_shield_shatter"
            CombatVfxEventType.HEALING_APPLIED -> when {
                event.isCleanse -> "vfx_support_cleanse"
                event.isTeamScope || event.targetIds.size > 1 -> "vfx_support_heal_team"
                else -> "vfx_support_heal_single"
            }
            CombatVfxEventType.BUFF_APPLIED, CombatVfxEventType.DEBUFF_APPLIED -> {
                val st = event.statusEffect
                when {
                    event.vfxKind == VfxKind.MODE_CHANGE -> "vfx_summon_power_activation"
                    st != null -> "vfx_status_${st.name.lowercase()}"
                    else -> "vfx_support_ep_restore"
                }
            }
            CombatVfxEventType.MEGAZORD_ATTACK_EXECUTED -> {
                if (event.vfxKind == VfxKind.ZORD_BEAM || event.vfxKind == VfxKind.ZORD_FINISHER) {
                    "vfx_megazord_finisher_beam"
                } else {
                    "vfx_megazord_colossal_slash"
                }
            }
            CombatVfxEventType.ZORD_ATTACK_EXECUTED -> when {
                event.zordOrMegazordId == "zord_dragonzord" && event.vfxKind != VfxKind.ZORD_PHYSICAL -> "vfx_zord_missile_salvo"
                event.vfxKind == VfxKind.ZORD_BEAM || event.vfxKind == VfxKind.ZORD_FINISHER -> "vfx_zord_energy_cannon"
                else -> "vfx_zord_mechanical_strike"
            }
            CombatVfxEventType.WEAPON_ABILITY_ACTIVATED -> "vfx_weapon_${identity.weaponFamily.name.lowercase()}"
            CombatVfxEventType.CRITICAL_HIT -> "vfx_core_crit_impact"
            CombatVfxEventType.ATTACK_STARTED,
            CombatVfxEventType.PROJECTILE_LAUNCHED,
            CombatVfxEventType.ATTACK_CONNECTED,
            CombatVfxEventType.DAMAGE_APPLIED,
            -> resolveOffensiveEffectId(event, identity)
        }

        return resolveOrFallback(targetId)
    }

    private fun resolveOffensiveEffectId(event: CombatVfxEvent, identity: VfxIdentityContext): String {
        // Enemy attacks always use faction/enemy combat effects, never generic Ranger effects
        if (event.vfxKind == VfxKind.ENEMY_STRIKE || event.vfxKind == VfxKind.ENEMY_ABILITY) {
            val faction = identity.enemyFaction ?: EnemyFaction.RITAS_ARMADA
            return "vfx_enemy_${faction.id}"
        }
        if (event.vfxKind == VfxKind.COMBO) {
            return "vfx_weapon_${VfxWeaponFamily.COMBINED_WEAPON.name.lowercase()}"
        }
        if (event.vfxKind == VfxKind.ULTIMATE) {
            val style = event.ultimateStyle ?: UltimateCinematicStyle.CRIMSON_SLASH_NOVA
            return "vfx_ult_${style.name.lowercase()}"
        }
        if (event.isMegazord || event.vfxKind == VfxKind.ZORD_FINISHER) {
            return if (event.vfxKind == VfxKind.ZORD_PHYSICAL) "vfx_megazord_colossal_slash" else "vfx_megazord_finisher_beam"
        }
        if (event.isZord || event.vfxKind == VfxKind.ZORD_BEAM || event.vfxKind == VfxKind.ZORD_PHYSICAL) {
            return if (event.vfxKind == VfxKind.ZORD_PHYSICAL) "vfx_zord_mechanical_strike" else "vfx_zord_energy_cannon"
        }
        if (event.abilityEffectType == AbilityEffectType.HEAL) {
            return if (event.isTeamScope || event.targetIds.size > 1) "vfx_support_heal_team" else "vfx_support_heal_single"
        }
        if (event.abilityEffectType == AbilityEffectType.SHIELD) {
            return "vfx_def_energy_shield"
        }
        if (event.vfxKind == VfxKind.WEAPON_ABILITY) {
            return "vfx_weapon_${identity.weaponFamily.name.lowercase()}"
        }
        if (event.gridPowerStyle == GridPowerVfxStyle.POWER_RUBY_BEAM ||
            (event.attackerId == "ranger_phantom" && event.abilityName?.contains("Power Ruby", ignoreCase = true) == true)
        ) {
            return "vfx_energy_beam_laser"
        }
        if (event.vfxKind == VfxKind.GRID_POWER) {
            return if (identity.element != VfxElementType.NONE) {
                "vfx_elem_${identity.element.name.lowercase()}"
            } else {
                "vfx_energy_grid_power"
            }
        }
        if (event.vfxKind == VfxKind.SPECIAL) {
            return if (identity.element != VfxElementType.NONE) {
                "vfx_elem_${identity.element.name.lowercase()}"
            } else if (event.targetIds.size > 1) {
                "vfx_energy_wave_sweep"
            } else {
                "vfx_energy_beam_laser"
            }
        }
        if (event.vfxKind == VfxKind.PHYSICAL) {
            return when (identity.weaponFamily) {
                VfxWeaponFamily.BOW -> "vfx_weapon_bow"
                VfxWeaponFamily.BLASTER -> "vfx_weapon_blaster"
                else -> "vfx_energy_blast_bolt"
            }
        }
        // Melee attacks map to the Ranger's authentic weapon silhouette
        return when (identity.weaponFamily) {
            VfxWeaponFamily.SWORD -> "vfx_phys_sword_slash"
            VfxWeaponFamily.AXE -> "vfx_phys_axe_cleave"
            VfxWeaponFamily.SPEAR -> "vfx_phys_spear_thrust"
            VfxWeaponFamily.DAGGER -> "vfx_phys_dagger_flurry"
            VfxWeaponFamily.STAFF -> "vfx_phys_staff_swing"
            else -> "vfx_phys_punch_kick"
        }
    }

    /**
     * Resolves an authentic elemental classification from established ability/status/motif semantics
     * — strictly NEVER by suit color!
     */
    fun resolveElementFromAbilityContext(
        event: CombatVfxEvent,
        motif: RangerEnergyMotif?,
        faction: EnemyFaction?,
    ): VfxElementType {
        // 1. Explicit status-derived element
        event.statusEffect?.let { st ->
            val fromStatus = elementForStatus(st)
            if (fromStatus != VfxElementType.NONE) return fromStatus
        }
        // 2. Explicit Grid Power signature style
        event.gridPowerStyle?.let { style ->
            return elementForGridPowerStyle(style)
        }
        // 3. Ability name cues (canon elemental attacks only)
        val nameLower = event.abilityName?.lowercase().orEmpty()
        if (nameLower.isNotBlank()) {
            when {
                nameLower.contains("inferno") || nameLower.contains("blaze") || nameLower.contains("flame") || nameLower.contains("flare") || nameLower.contains("eruption") || nameLower.contains("phoenix") -> return VfxElementType.FIRE
                nameLower.contains("lightning") || nameLower.contains("volt") || nameLower.contains("thunder") || nameLower.contains("ion") || nameLower.contains("static") -> return VfxElementType.LIGHTNING
                nameLower.contains("frost") || nameLower.contains("cryo") || nameLower.contains("ice") -> return VfxElementType.ICE
                nameLower.contains("tidal") || nameLower.contains("hydro") || nameLower.contains("deluge") || nameLower.contains("aquitar") || nameLower.contains("wave") || nameLower.contains("mermaid") -> return VfxElementType.WATER
                nameLower.contains("cyclone") || nameLower.contains("gale") || nameLower.contains("wind") || nameLower.contains("slipstream") || nameLower.contains("tempest") -> return VfxElementType.WIND
                nameLower.contains("quake") || nameLower.contains("fissure") || nameLower.contains("mountain") || nameLower.contains("seismic") || nameLower.contains("dune") || nameLower.contains("briar") || nameLower.contains("verdant") || nameLower.contains("minotaur") -> return VfxElementType.EARTH
                nameLower.contains("solar") || nameLower.contains("prism") || nameLower.contains("starlight") || nameLower.contains("sanctuary") -> return VfxElementType.LIGHT
                nameLower.contains("shadow") || nameLower.contains("corrupt") || nameLower.contains("dark") || nameLower.contains("abyss") -> return VfxElementType.DARKNESS
                nameLower.contains("venom") || nameLower.contains("poison") || nameLower.contains("toxin") -> return VfxElementType.POISON
                nameLower.contains("acid") || nameLower.contains("corros") -> return VfxElementType.CORROSIVE
            }
        }
        // 4. Enemy faction signature energy
        if (event.vfxKind == VfxKind.ENEMY_ABILITY || event.vfxKind == VfxKind.BOSS_PHASE_SHIFT) {
            return elementForFaction(faction)
        }
        // 5. Canon Ranger motif (only for explicitly elemental motifs; Cyber/Dragon/Sonic stay NONE/Energy)
        return when (motif) {
            RangerEnergyMotif.TYRANNO_FLAME -> if (event.vfxKind == VfxKind.GRID_POWER || event.vfxKind == VfxKind.SPECIAL) VfxElementType.FIRE else VfxElementType.NONE
            RangerEnergyMotif.LIGHTNING_ARC -> VfxElementType.LIGHTNING
            RangerEnergyMotif.HYDRO_WAVE -> VfxElementType.WATER
            RangerEnergyMotif.CYCLONE_WIND -> VfxElementType.WIND
            RangerEnergyMotif.EARTH_QUAKE -> VfxElementType.EARTH
            RangerEnergyMotif.SOLAR_FLARE, RangerEnergyMotif.STARLIGHT_STREAK -> VfxElementType.LIGHT
            else -> VfxElementType.NONE
        }
    }

    fun elementForGridPowerStyle(style: GridPowerVfxStyle): VfxElementType = when (style) {
        GridPowerVfxStyle.TYRANNO_FLARE,
        GridPowerVfxStyle.TRIASSIC_ERUPTION,
        GridPowerVfxStyle.PHOENIX_INFERNO,
        GridPowerVfxStyle.SHOGUN_BLAZE,
        GridPowerVfxStyle.TURBO_IGNITION,
        GridPowerVfxStyle.HEAVENLY_FIRE_DRAGON,
        -> VfxElementType.FIRE

        GridPowerVfxStyle.TRICERA_ARC,
        GridPowerVfxStyle.MEGAVOLT_SURGE,
        GridPowerVfxStyle.CRIMSON_BEETLE_HORN,
        -> VfxElementType.LIGHTNING

        GridPowerVfxStyle.DOLPHIN_TIDAL_VORTEX,
        GridPowerVfxStyle.TIDAL_DELUGE,
        GridPowerVfxStyle.AQUITAR_TIDE,
        GridPowerVfxStyle.HYDRO_MATRIX,
        -> VfxElementType.WATER

        GridPowerVfxStyle.TEMPLE_GALE,
        GridPowerVfxStyle.PTERA_VOLLEY,
        GridPowerVfxStyle.FIRESTORM_CYCLONE,
        GridPowerVfxStyle.SAMURAI_SHREDDER,
        GridPowerVfxStyle.SLIPSTREAM_GALE,
        GridPowerVfxStyle.ORION_CONDOR_GALE,
        -> VfxElementType.WIND

        GridPowerVfxStyle.BRACHIO_QUAKE,
        GridPowerVfxStyle.LION_FISSURE,
        GridPowerVfxStyle.VERDANT_WRATH,
        GridPowerVfxStyle.MOUNTAIN_DRIFT,
        GridPowerVfxStyle.DESERT_SIEGE,
        GridPowerVfxStyle.DUNE_OVERDRIVE,
        -> VfxElementType.EARTH

        GridPowerVfxStyle.WHITE_TIGER_BEAM,
        GridPowerVfxStyle.SOLARIS_SANCTUARY,
        GridPowerVfxStyle.SUPER_SILVER_NOVA,
        GridPowerVfxStyle.PRISM_LANCE,
        GridPowerVfxStyle.ZEO_SOVEREIGN,
        GridPowerVfxStyle.AURIC_CONQUEROR_SLASH,
        GridPowerVfxStyle.STAR_SLINGER_ORBIT,
        GridPowerVfxStyle.TITANIUM_SOLAR_LASER,
        -> VfxElementType.LIGHT

        GridPowerVfxStyle.ABYSSAL_MIRAGE,
        GridPowerVfxStyle.WOLF_SPIRIT_HOWL,
        GridPowerVfxStyle.JUDGMENT_EXECUTION,
        GridPowerVfxStyle.MAGNA_BLASTER_CANNON,
        -> VfxElementType.DARKNESS

        // Pure Grid Power / Cyber / Sonic / Cosmic Energy (explicitly NOT elemental)
        GridPowerVfxStyle.DRAGON_RESONANCE,
        GridPowerVfxStyle.SONIC_SCREAM,
        GridPowerVfxStyle.DRAGO_QUILLS,
        GridPowerVfxStyle.DELTA_ENFORCER,
        GridPowerVfxStyle.AEGIS_CONTAINMENT,
        GridPowerVfxStyle.PSYCHOMETRIC_PULSE,
        GridPowerVfxStyle.ASTRO_OVERDRIVE,
        GridPowerVfxStyle.SPIRAL_VORTEX,
        GridPowerVfxStyle.LUNAR_PHALANX,
        GridPowerVfxStyle.CENTURION_DECREE,
        GridPowerVfxStyle.TURTLE_JADE_FORTRESS,
        GridPowerVfxStyle.SATELLITE_TELEMETRY_NOVA,
        GridPowerVfxStyle.TIME_STRIKE,
        GridPowerVfxStyle.POWER_RUBY_BEAM,
        -> VfxElementType.NONE
    }

    fun elementForUltimateStyle(style: UltimateCinematicStyle): VfxElementType = when (style) {
        UltimateCinematicStyle.ARCANE_PHOENIX_SIGIL,
        UltimateCinematicStyle.TURBO_REDLINE_BLITZ,
        -> VfxElementType.FIRE
        UltimateCinematicStyle.SOLAR_BEAM_ASCENSION,
        UltimateCinematicStyle.ORBITAL_STARLIGHT_STRIKE,
        -> VfxElementType.LIGHT
        UltimateCinematicStyle.TEMPEST_CYCLONE_CLEAVE -> VfxElementType.WIND
        UltimateCinematicStyle.TIDAL_SANCTUARY_WAVE -> VfxElementType.WATER
        UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION -> VfxElementType.DARKNESS
        UltimateCinematicStyle.CRIMSON_SLASH_NOVA,
        UltimateCinematicStyle.EMERALD_DRAGON_STORM,
        UltimateCinematicStyle.CYBER_JUDGMENT_LOCK,
        -> VfxElementType.NONE
    }

    fun elementForStatus(status: StatusEffectType): VfxElementType = when (status) {
        StatusEffectType.BURN -> VfxElementType.FIRE
        StatusEffectType.POISON -> VfxElementType.POISON
        StatusEffectType.STUN, StatusEffectType.ENERGY_DISRUPTION -> VfxElementType.LIGHTNING
        StatusEffectType.CORRUPTION, StatusEffectType.GRID_SUPPRESSION, StatusEffectType.MORPH_DISRUPTION -> VfxElementType.DARKNESS
        StatusEffectType.ARMOR_BREAK -> VfxElementType.CORROSIVE
        else -> VfxElementType.NONE
    }

    fun elementForFaction(faction: EnemyFaction?): VfxElementType = when (faction) {
        EnemyFaction.RITAS_ARMADA -> VfxElementType.DARKNESS
        EnemyFaction.ZEDDS_EMPIRE -> VfxElementType.LIGHTNING
        EnemyFaction.MESOGOG_LAB -> VfxElementType.CORROSIVE
        EnemyFaction.TROOBIAN_ARMADA -> VfxElementType.NONE
        EnemyFaction.DRAKKON_REGIME -> VfxElementType.DARKNESS
        EnemyFaction.MACHINE_EMPIRE -> VfxElementType.LIGHTNING
        EnemyFaction.GRID_ANOMALIES -> VfxElementType.DARKNESS
        null -> VfxElementType.DARKNESS
    }

    fun statusGlyphFor(status: StatusEffectType): VfxStatusGlyph = when (status) {
        StatusEffectType.ATK_UP -> VfxStatusGlyph.UPWARD_CHEVRONS
        StatusEffectType.DEF_UP -> VfxStatusGlyph.IRON_DIAMOND
        StatusEffectType.SHIELD -> VfxStatusGlyph.HEX_BARRIER
        StatusEffectType.EVASION_UP -> VfxStatusGlyph.MOTION_ARCS
        StatusEffectType.BURN -> VfxStatusGlyph.FLAME_LICKS
        StatusEffectType.STUN -> VfxStatusGlyph.ORBIT_STARS
        StatusEffectType.SLEEP -> VfxStatusGlyph.SLEEP_Z_MOTES
        StatusEffectType.POISON -> VfxStatusGlyph.TOXIC_BUBBLES
        StatusEffectType.ARMOR_BREAK -> VfxStatusGlyph.CRACKED_SHIELD
        StatusEffectType.WEAKEN -> VfxStatusGlyph.BROKEN_ARROW_DOWN
        StatusEffectType.ACCURACY_DOWN -> VfxStatusGlyph.DISRUPTED_OPTIC
        StatusEffectType.ENERGY_DISRUPTION -> VfxStatusGlyph.DRAIN_SPIRAL
        StatusEffectType.GRID_SUPPRESSION -> VfxStatusGlyph.SUPPRESSED_GRID
        StatusEffectType.MORPH_DISRUPTION -> VfxStatusGlyph.SCRAMBLED_WAVE
        StatusEffectType.ENERGY_DRAIN -> VfxStatusGlyph.DRAIN_SPIRAL
        StatusEffectType.COMBAT_LOCKDOWN -> VfxStatusGlyph.LOCK_CHAIN
        StatusEffectType.CORRUPTION -> VfxStatusGlyph.CORRUPTION_SPIKES
    }

    private fun statusVisualTokens(status: StatusEffectType): Triple<Color, Color, VfxParticleShape> = when (status) {
        StatusEffectType.ATK_UP -> Triple(MorphinGold, Color(0xFFFFF59D), VfxParticleShape.CHEVRON_UP)
        StatusEffectType.DEF_UP -> Triple(RangerBlue, CyberCyan, VfxParticleShape.HEX_SHARD)
        StatusEffectType.SHIELD -> Triple(CyberCyan, Color.White, VfxParticleShape.HEX_SHARD)
        StatusEffectType.EVASION_UP -> Triple(DragonEmerald, Color(0xFFA7F3D0), VfxParticleShape.CYCLONE_RIBBON)
        StatusEffectType.BURN -> Triple(Color(0xFFFF6D00), Color(0xFFFFEA00), VfxParticleShape.FLAME_TONGUE)
        StatusEffectType.STUN -> Triple(RangerYellow, Color.White, VfxParticleShape.STAR_CROSS)
        StatusEffectType.SLEEP -> Triple(Color(0xFF93C5FD), Color.White, VfxParticleShape.PIXEL_SPARK)
        StatusEffectType.POISON -> Triple(Color(0xFFA855F7), Color(0xFF4ADE80), VfxParticleShape.TOXIC_BUBBLE)
        StatusEffectType.ARMOR_BREAK -> Triple(RangerCrimson, MorphinGold, VfxParticleShape.HEX_SHARD)
        StatusEffectType.WEAKEN -> Triple(Color(0xFFF97316), Color(0xFF94A3B8), VfxParticleShape.CHEVRON_DOWN)
        StatusEffectType.ACCURACY_DOWN -> Triple(Color(0xFFF59E0B), ShadowViolet, VfxParticleShape.PIXEL_SPARK)
        StatusEffectType.ENERGY_DISRUPTION -> Triple(CyberCyan, ShadowViolet, VfxParticleShape.JAGGED_BOLT)
        StatusEffectType.GRID_SUPPRESSION -> Triple(ShadowViolet, RangerCrimson, VfxParticleShape.SHADOW_WISP)
        StatusEffectType.MORPH_DISRUPTION -> Triple(Color(0xFFEC4899), ShadowViolet, VfxParticleShape.JAGGED_BOLT)
        StatusEffectType.ENERGY_DRAIN -> Triple(Color(0xFF9333EA), CyberCyan, VfxParticleShape.SHADOW_WISP)
        StatusEffectType.COMBAT_LOCKDOWN -> Triple(RangerCrimson, Color(0xFFE2E8F0), VfxParticleShape.HEX_SHARD)
        StatusEffectType.CORRUPTION -> Triple(Color(0xFF581C87), Color(0xFFEC4899), VfxParticleShape.SHADOW_WISP)
    }

    private fun resolveFactionFromUnitId(unitId: String): EnemyFaction? {
        val lower = unitId.lowercase()
        val matchedProfile = CombatCodexCatalog.profiles.firstOrNull {
            lower.contains(it.enemyKey) || (lower.isNotBlank() && it.enemyKey.contains(lower))
        }
        if (matchedProfile != null) return matchedProfile.faction
        return when {
            lower.contains("zedd") || lower.contains("zputty") || lower.contains("serpentera") ||
                lower.contains("scorpina") || lower.contains("pirantis") || lower.contains("saliguana") ||
                lower.contains("ecliptor") || lower.contains("darkonda") || lower.contains("astronema") ||
                lower.contains("quantron") -> EnemyFaction.ZEDDS_EMPIRE
            lower.contains("zeltrax") || lower.contains("tyranno") || lower.contains("mesogog") ||
                lower.contains("trakeena") || lower.contains("stingwinger") || lower.contains("villamax") -> EnemyFaction.MESOGOG_LAB
            lower.contains("krybot") || lower.contains("troobian") || lower.contains("grumm") ||
                lower.contains("gruumm") || lower.contains("morgana") || lower.contains("omni") -> EnemyFaction.TROOBIAN_ARMADA
            lower.contains("drakkon") || lower.contains("sentry") || lower.contains("psycho") ||
                lower.contains("finster") || lower.contains("slayer") || lower.contains("colossus") -> EnemyFaction.DRAKKON_REGIME
            lower.contains("cog") || lower.contains("mondo") || lower.contains("machina") ||
                lower.contains("klank") || lower.contains("orbus") || lower.contains("sprocket") ||
                lower.contains("gasket") || lower.contains("archerina") || lower.contains("machine") ||
                lower.contains("overseer") -> EnemyFaction.MACHINE_EMPIRE
            lower.contains("koragg") || lower.contains("necrolai") || lower.contains("morticon") ||
                lower.contains("styxoid") || lower.contains("dai_shi") || lower.contains("daishi") ||
                lower.contains("camille") || lower.contains("rinshi") || lower.contains("vile") ||
                lower.contains("rito") || lower.contains("cyclopsis") || lower.contains("vexor") ||
                lower.contains("malakor") || lower.contains("anomaly") || lower.contains("rift") -> EnemyFaction.GRID_ANOMALIES
            lower.contains("putty") || lower.contains("goldar") || lower.contains("tenga") ||
                lower.contains("tengu") || lower.contains("eye_guy") || lower.contains("snizzard") ||
                lower.contains("rita") -> EnemyFaction.RITAS_ARMADA
            else -> null
        }
    }
}
