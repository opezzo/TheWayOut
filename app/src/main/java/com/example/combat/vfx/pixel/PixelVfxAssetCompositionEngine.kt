package com.example.combat.vfx.pixel

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.combat.VfxKind
import com.example.combat.vfx.ActiveVfxInstance
import com.example.combat.vfx.VfxCategory
import com.example.combat.vfx.VfxElementType
import com.example.combat.vfx.VfxIdentityContext
import com.example.combat.vfx.VfxRenderPattern
import com.example.combat.vfx.VfxWeaponFamily
import com.example.model.RangerSeason
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Form escalation tier resolved from Ranger suit/form identity (`suitFormId`, Battlizer, Legend,
 * Ancient Mystic, Megazord Fusion) so transformed forms elevate VFX composition intensity while
 * preserving the base attack's recognizable identity.
 */
enum class VfxFormTier(
    val scaleBoost: Float,
    val layerIntensityBoost: Float,
    val tag: String,
) {
    BASE(1.00f, 1.00f, "base"),
    LEGEND_SUPER(1.12f, 1.18f, "legend_super"),
    ANCIENT_MYSTIC(1.18f, 1.25f, "ancient_mystic"),
    BATTLIZER(1.24f, 1.38f, "battlizer"),
    MEGAZORD_FUSION(1.28f, 1.42f, "megazord_fusion");

    companion object {
        fun resolve(
            suitFormId: String?,
            isMegazord: Boolean = false,
            zordOrMegazordId: String? = null,
        ): VfxFormTier {
            val form = suitFormId?.trim()?.lowercase().orEmpty()
            val zord = zordOrMegazordId?.trim()?.lowercase().orEmpty()
            return when {
                isMegazord && (zord.startsWith("combo_") || zord.contains("super_zeo") || zord.contains("mega_dragon")) ->
                    MEGAZORD_FUSION
                form.contains("battlizer") -> BATTLIZER
                form.contains("ancient_mystic") -> ANCIENT_MYSTIC
                form.contains("legend") || form.contains("super") || form.contains("swat") || form.contains("mega") ->
                    LEGEND_SUPER
                else -> BASE
            }
        }
    }
}

/**
 * Pass placement relative to combatant sprites so effects wrap authentically behind and in front
 * of Rangers, Zords, and Enemies.
 */
enum class CompositeLayerPass {
    BACKGROUND_BEHIND_UNIT,
    FOREGROUND_IN_FRONT,
}

enum class CompositeAnchorMode {
    CASTER_ORIGIN,
    CASTER_FEET,
    CASTER_WEAPON_TIP,
    PROJECTILE_TRAVEL,
    BEAM_SPAN,
    TARGET_CENTER,
    TARGET_FEET,
    STAGE_CENTER,
}

enum class CompositePaletteRole {
    PRIMARY,
    SECONDARY,
    ELEMENT,
    GOLD_ACCENT,
    ORIGINAL_UNGRADED,
}

/**
 * Declarative specification for one original HD pixel-art asset layer inside a composed combat effect.
 */
data class PixelVfxCompositeLayerSpec(
    val assetKey: String,
    val pass: CompositeLayerPass,
    val anchorMode: CompositeAnchorMode,
    val startProgress: Float = 0f,
    val endProgress: Float = 1f,
    val scaleX: Float = 1.0f,
    val scaleY: Float = 1.0f,
    val rotationDeg: Float = 0f,
    val spinSpeedDeg: Float = 0f,
    val autoAimToTarget: Boolean = false,
    val alpha: Float = 0.96f,
    val blend: PixelVfxSpriteBlend = PixelVfxSpriteBlend.ALPHA,
    val recolorStrength: Float = 0.80f,
    val paletteRole: CompositePaletteRole = CompositePaletteRole.PRIMARY,
    val loopCycles: Float = 1.0f,
    val verticalOffsetFraction: Float = 0f,
    val staggerPerTargetFraction: Float = 0f,
)

/**
 * Complete multi-layer combat VFX composition recipe combining verified original HD pixel-art
 * `vfx_sheet_*_8f.png` strips and adapted Sprite Fusion pixel-buffer layers (`power-up`,
 * `holy-light`, `shield`) tailored to Ranger, Season, Weapon, Ability, and Form identity.
 */
data class PixelVfxAssetCompositionRecipe(
    val recipeId: String,
    val formTier: VfxFormTier,
    val layers: List<PixelVfxCompositeLayerSpec>,
    val hasMysticCastingCircle: Boolean = false,
    val includeSpriteFusionPowerUp: Boolean = false,
    val includeSpriteFusionHolyLight: Boolean = false,
    val includeSpriteFusionShieldDome: Boolean = false,
    val includeSpriteFlashCue: Boolean = false,
) {
    val hasBackgroundLayers: Boolean
        get() = layers.any { it.pass == CompositeLayerPass.BACKGROUND_BEHIND_UNIT } ||
            includeSpriteFusionPowerUp ||
            includeSpriteFusionHolyLight ||
            includeSpriteFusionShieldDome

    val hasForegroundLayers: Boolean
        get() = layers.any { it.pass == CompositeLayerPass.FOREGROUND_IN_FRONT } ||
            includeSpriteFusionPowerUp ||
            includeSpriteFusionHolyLight ||
            includeSpriteFusionShieldDome
}

/**
 * Resolves distinctive, identity-driven HD pixel-art composition recipes for every combat event,
 * respecting Ranger, Season, Weapon, Ability, Element, Form (`suitFormId`), Enemy Faction, and
 * Zord/Megazord identity while avoiding one-size-fits-all generic substitutions.
 */
object PixelVfxAssetCompositionResolver {

    fun resolveRecipe(
        inst: ActiveVfxInstance,
        resolvedIdentity: ResolvedVfxVisualIdentity,
    ): PixelVfxAssetCompositionRecipe {
        val id = inst.identity
        val pattern = inst.spec.pattern
        val formTier = VfxFormTier.resolve(
            suitFormId = id.suitFormId,
            isMegazord = id.isMegazord,
            zordOrMegazordId = id.zordOrMegazordId ?: inst.spec.zordOrMegazordId,
        )
        val isMysticForce = id.season == RangerSeason.MYSTIC_FORCE ||
            id.unitId.startsWith("mystic_")
        val isMysticRedBattlizer = formTier == VfxFormTier.BATTLIZER &&
            (id.unitId == "mystic_red" || id.suitFormId?.contains("mystic_red") == true)
        val isModeChangeOrTransform = pattern == VfxRenderPattern.POWER_ACTIVATION_PILLAR ||
            id.vfxKind == VfxKind.MODE_CHANGE ||
            pattern == VfxRenderPattern.ZORD_SUMMON_BEACON
        val isRangedOrSpellPattern = pattern in setOf(
            VfxRenderPattern.ENERGY_BLAST_BOLT,
            VfxRenderPattern.ENERGY_BEAM_CANNON,
            VfxRenderPattern.ENERGY_SPHERE_DETONATION,
            VfxRenderPattern.ENERGY_WAVE_SWEEP,
            VfxRenderPattern.ELEMENTAL_SIGNATURE_BURST,
            VfxRenderPattern.BLASTER_BARRAGE,
            VfxRenderPattern.BOW_ENERGY_VOLLEY,
            VfxRenderPattern.GRID_POWER_SURGE,
            VfxRenderPattern.ULTIMATE_FINISHER_NOVA,
            VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE,
        )

        val layers = mutableListOf<PixelVfxCompositeLayerSpec>()
        var hasMysticCircle = false
        var usePowerUp = false
        var useHolyLight = false
        var useShieldDome = false
        var useFlashCue = false

        // 1. MYSTIC FORCE SIGNATURE: Bold arcane casting circle materializing behind & at caster weapon tip
        //    BEFORE projectile/spell launch (and elevated double-ring for Battlizer / Ancient Mystic!)
        if (isMysticForce && (isRangedOrSpellPattern || pattern == VfxRenderPattern.HEAL_SINGLE_BEACON ||
                pattern == VfxRenderPattern.HEAL_TEAM_SANCTUARY || pattern == VfxRenderPattern.CLEANSE_PURIFICATION)
        ) {
            hasMysticCircle = true
            layers.add(
                PixelVfxCompositeLayerSpec(
                    assetKey = PixelVfxAssetLibrary.AL_MAGIC_SIGIL,
                    pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                    anchorMode = CompositeAnchorMode.CASTER_FEET,
                    startProgress = 0.00f,
                    endProgress = 0.62f,
                    scaleX = 1.94f * formTier.scaleBoost,
                    scaleY = 0.72f * formTier.scaleBoost,
                    spinSpeedDeg = 125f,
                    alpha = 0.92f,
                    blend = PixelVfxSpriteBlend.ADDITIVE,
                    recolorStrength = 0.84f,
                    paletteRole = CompositePaletteRole.GOLD_ACCENT,
                ),
            )
            layers.add(
                PixelVfxCompositeLayerSpec(
                    assetKey = PixelVfxAssetLibrary.AL_CIRCLE_RING,
                    pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                    anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                    startProgress = 0.00f,
                    endProgress = 0.50f,
                    scaleX = 1.12f * formTier.scaleBoost,
                    scaleY = 1.48f * formTier.scaleBoost,
                    spinSpeedDeg = 190f,
                    alpha = 0.96f,
                    blend = PixelVfxSpriteBlend.ADDITIVE,
                    recolorStrength = 0.85f,
                    paletteRole = CompositePaletteRole.PRIMARY,
                ),
            )
            layers.add(
                PixelVfxCompositeLayerSpec(
                    assetKey = PixelVfxAssetLibrary.AL_MAGIC_SIGIL,
                    pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                    anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                    startProgress = 0.08f,
                    endProgress = 0.46f,
                    scaleX = 1.04f * formTier.scaleBoost,
                    scaleY = 1.04f * formTier.scaleBoost,
                    spinSpeedDeg = -140f,
                    alpha = 0.90f,
                    blend = PixelVfxSpriteBlend.ADDITIVE,
                    recolorStrength = 0.76f,
                    paletteRole = CompositePaletteRole.GOLD_ACCENT,
                ),
            )
        }

        // 0. MYSTIC RED & RED DRAGON FIRE BATTLIZER SYNCHRONIZED PILOT CHOREOGRAPHY (Requirement 13):
        //    Aligns magical buildup, weapon-tip origins, 3-hit combo bursts, Battlizer wing flames,
        //    and 24-frame mode transformation timing directly with the expanded 16-24 frame sprite sheets.
        val isMysticRed = id.unitId == "mystic_red" || id.suitFormId?.contains("mystic_red") == true
        if (isMysticRed) {
            resolveMysticRedSynchronizedRecipe(
                inst = inst,
                isBattlizer = isMysticRedBattlizer,
                formTier = formTier,
            )?.let { return it }
        }

        // 0b. TIME FORCE PINK (JEN SCOTTS) SYNCHRONIZED CHOREOGRAPHY:
        //     Chrono Sabers (hilt-to-hilt clock-face Time Strike), V5 Vector Weapon two-handed cannons,
        //     and mounted Vector Cycle mode change & combat trails.
        val isTimeForcePink = id.unitId == "time_force_pink" || id.suitFormId == "suit_time_force_pink_vector_cycle"
        if (isTimeForcePink) {
            resolveTimeForcePinkSynchronizedRecipe(
                inst = inst,
                isVectorCycle = id.suitFormId == "suit_time_force_pink_vector_cycle",
                isV5Equipped = id.equippedAlternateWeaponId == "wpn_time_force_pink_v5",
                formTier = formTier,
            )?.let { return it }
        }

        // 0c. MIGHTY MORPHIN GREEN RANGER (BASE & METALLIC MODE) SYNCHRONIZED CHOREOGRAPHY:
        //     Classic Dragon Power sharp green slashes + mystical emerald energy particles (no tech beams),
        //     Dragon Dagger musical sparkles + drifting green sleep particles, and Metallic Mode aura escalation.
        val isMmprGreen = !id.isZord && !id.isMegazord &&
            (id.unitId == "mmpr_green" || id.suitFormId == "suit_mmpr_green_metallic")
        if (isMmprGreen) {
            resolveMmprGreenSynchronizedRecipe(
                inst = inst,
                isMetallicMode = id.suitFormId == "suit_mmpr_green_metallic",
                formTier = formTier,
            )?.let { return it }
        }

        // 0d. DRAGONZORD SOLE ZORD PILOT SYNCHRONIZED CHOREOGRAPHY (`zord_dragonzord` ONLY):
        //     Physical finger missiles + distinct impact explosions, concentrated emerald orbs & short bursts
        //     (strictly no long laser beams), and heavy emerald tail/drill impacts. Other Zords remain untouched.
        val isDragonzordPilot = !id.isMegazord &&
            (id.zordOrMegazordId == "zord_dragonzord" || id.unitId == "zord_dragonzord")
        if (isDragonzordPilot) {
            resolveDragonzordSynchronizedRecipe(
                inst = inst,
                formTier = formTier,
            )?.let { return it }
        }

        // 0d2. BLACK TIGERZORD (SECRET VARIANT — TIGER & WARRIOR MODE) SYNCHRONIZED CHOREOGRAPHY:
        //      Obsidian-crimson shadow claws, Black Saba eclipse greatsword arcs, crimson rocket barrages,
        //      shadow-hole aegis counters, and devastating obsidian-gold eclipse finishers.
        val isBlackTigerZord = id.zordOrMegazordId == "zord_black_tiger_megazord" ||
            com.example.model.SpecialOpsWeaponCatalog.isBlackTigerFormId(id.suitFormId)
        if (isBlackTigerZord) {
            resolveBlackTigerSynchronizedRecipe(
                inst = inst,
                isWarriorMode = com.example.model.SpecialOpsWeaponCatalog.isBlackTigerWarriorFormId(id.suitFormId),
                formTier = formTier,
            )?.let { return it }
        }

        // 0d3. WHITE TIGERZORD (TIGER & WARRIOR MODE) SYNCHRONIZED CHOREOGRAPHY:
        //      White-gold feline pounces, Golden Tiger Sword slashes, roaring chest fireballs & sonic cannons,
        //      and radiant golden-white Saba finishers.
        val isWhiteTigerZord = !isBlackTigerZord &&
            (id.zordOrMegazordId == "zord_white_tiger_megazord" || id.unitId == "zord_white_tiger_megazord")
        if (isWhiteTigerZord) {
            resolveWhiteTigerSynchronizedRecipe(
                inst = inst,
                isWarriorMode = id.suitFormId.equals("warrior", ignoreCase = true),
                formTier = formTier,
            )?.let { return it }
        }

        // 0e. ALL-VILLAIN LORE-FAITHFUL REWORK (100% Exclusively New Villain VFX Assets):
        //     Never reuses Ranger, Group A/B/C/D, or Alpha Effect sheets — routes every villain attack,
        //     Zord assault, and Boss Phase Shift into tailored 16-frame villain assets matched to unit & move.
        if (pattern == VfxRenderPattern.ENEMY_DARK_STRIKE ||
            pattern == VfxRenderPattern.ENEMY_FACTION_BEAM ||
            (pattern == VfxRenderPattern.BOSS_PHASE_AURA && inst.spec.id != "vfx_king_mondo_ear_sparks")
        ) {
            return resolveVillainLoreRecipe(
                inst = inst,
                resolvedIdentity = resolvedIdentity,
                formTier = formTier,
            )
        }

        // 2. BATTLIZER / LEGEND / ANCIENT MYSTIC FORM ESCALATION:
        //    Adds a commanding behind-unit radiant aura & secondary form crest (especially Mystic Force Red Battlizer!)
        if (isMysticRedBattlizer) {
            usePowerUp = true
            useFlashCue = true
            layers.add(
                PixelVfxCompositeLayerSpec(
                    assetKey = PixelVfxAssetLibrary.GA_FIRE_SHIELD,
                    pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                    anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                    startProgress = 0.00f,
                    endProgress = 0.86f,
                    scaleX = 1.92f,
                    scaleY = 1.92f,
                    alpha = 0.94f,
                    blend = PixelVfxSpriteBlend.ALPHA,
                    recolorStrength = 0f,
                    paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                    loopCycles = 1.4f,
                ),
            )
            layers.add(
                PixelVfxCompositeLayerSpec(
                    assetKey = PixelVfxAssetLibrary.GA_BLAZING_COMBO,
                    pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                    anchorMode = CompositeAnchorMode.TARGET_CENTER,
                    startProgress = 0.24f,
                    endProgress = 0.92f,
                    scaleX = 1.66f,
                    scaleY = 1.66f,
                    alpha = 0.96f,
                    blend = PixelVfxSpriteBlend.ALPHA,
                    recolorStrength = 0f,
                    paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                    staggerPerTargetFraction = 0.05f,
                ),
            )
        } else if (formTier == VfxFormTier.BATTLIZER || formTier == VfxFormTier.ANCIENT_MYSTIC || formTier == VfxFormTier.LEGEND_SUPER) {
            layers.add(
                PixelVfxCompositeLayerSpec(
                    assetKey = if (formTier == VfxFormTier.ANCIENT_MYSTIC) {
                        PixelVfxAssetLibrary.MORPH_GRID
                    } else {
                        PixelVfxAssetLibrary.GRID_SURGE
                    },
                    pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                    anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                    startProgress = 0.00f,
                    endProgress = 0.68f,
                    scaleX = 1.28f * formTier.scaleBoost,
                    scaleY = 1.28f * formTier.scaleBoost,
                    spinSpeedDeg = 95f,
                    alpha = 0.76f,
                    blend = PixelVfxSpriteBlend.ADDITIVE,
                    recolorStrength = 0.84f,
                    paletteRole = CompositePaletteRole.PRIMARY,
                ),
            )
        }

        // 3. CORE PATTERN COMPOSITION FROM ORIGINAL 32 HD PIXEL-ART 8-FRAME STRIPS
        val elemAsset = elementAssetKeyFor(id.element, id.season, id.unitId)
        val scale = formTier.scaleBoost

        when (pattern) {
            // === PHYSICAL & WEAPON MELEE (Bold, wide sweeping arcs & directional follow-through) ===
            VfxRenderPattern.SWORD_ARC_SLASH -> {
                val isFireCombo = id.element == VfxElementType.FIRE
                val swordKey = when {
                    isFireCombo -> PixelVfxAssetLibrary.GA_BLAZING_COMBO
                    id.weaponFamily == VfxWeaponFamily.SWORD -> PixelVfxAssetLibrary.GA_GREATSWORD_SWEEP
                    else -> PixelVfxAssetLibrary.SWORD_SLASH
                }
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = swordKey,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.14f,
                        endProgress = 0.82f,
                        scaleX = 1.68f * scale,
                        scaleY = 1.54f * scale,
                        alpha = 0.98f,
                        recolorStrength = if (isFireCombo) 0f else 0.72f,
                        paletteRole = if (isFireCombo) CompositePaletteRole.ORIGINAL_UNGRADED else CompositePaletteRole.PRIMARY,
                        staggerPerTargetFraction = 0.05f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (inst.isCrit) PixelVfxAssetLibrary.GD_BIG_HIT else PixelVfxAssetLibrary.AL_SLASH_SCRATCH,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.36f,
                        endProgress = 0.90f,
                        scaleX = (if (inst.isCrit) 1.52f else 1.24f) * scale,
                        scaleY = (if (inst.isCrit) 1.52f else 1.24f) * scale,
                        alpha = 0.95f,
                        blend = if (inst.isCrit) PixelVfxSpriteBlend.ALPHA else PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = if (inst.isCrit) 0f else 0.75f,
                        paletteRole = if (inst.isCrit) CompositePaletteRole.ORIGINAL_UNGRADED else CompositePaletteRole.SECONDARY,
                        staggerPerTargetFraction = 0.05f,
                    ),
                )
            }

            VfxRenderPattern.AXE_HEAVY_CLEAVE,
            VfxRenderPattern.BLUNT_CRUSH_WAVE,
            -> {
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (id.element == VfxElementType.EARTH) PixelVfxAssetLibrary.GA_EARTH_SPIKES else PixelVfxAssetLibrary.EARTH_SEISMIC,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.TARGET_FEET,
                        startProgress = 0.28f,
                        endProgress = 0.92f,
                        scaleX = 1.72f * scale,
                        scaleY = if (id.element == VfxElementType.EARTH) 1.32f * scale else 0.76f * scale,
                        alpha = 0.92f,
                        recolorStrength = if (id.element == VfxElementType.EARTH) 0f else 0.70f,
                        paletteRole = if (id.element == VfxElementType.EARTH) CompositePaletteRole.ORIGINAL_UNGRADED else CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GA_GREATSWORD_SWEEP,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.16f,
                        endProgress = 0.86f,
                        scaleX = 1.82f * scale,
                        scaleY = 1.68f * scale,
                        alpha = 0.98f,
                        recolorStrength = 0.76f,
                        staggerPerTargetFraction = 0.05f,
                    ),
                )
            }

            VfxRenderPattern.SPEAR_PIERCE_THRUST -> {
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SPEAR_THRUST,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.PROJECTILE_TRAVEL,
                        startProgress = 0.12f,
                        endProgress = 0.68f,
                        scaleX = 1.36f * scale,
                        scaleY = 1.05f * scale,
                        autoAimToTarget = true,
                        alpha = 0.98f,
                        recolorStrength = 0.84f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.HIT_SPARKS,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.44f,
                        endProgress = 0.90f,
                        scaleX = 0.92f * scale,
                        scaleY = 0.92f * scale,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.80f,
                    ),
                )
            }

            VfxRenderPattern.DAGGER_CROSS_FLURRY -> {
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.DAGGER_FLURRY,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.12f,
                        endProgress = 0.84f,
                        scaleX = 1.24f * scale,
                        scaleY = 1.24f * scale,
                        alpha = 0.98f,
                        recolorStrength = 0.84f,
                        loopCycles = 1.4f,
                    ),
                )
            }

            VfxRenderPattern.STAFF_SHOCK_SWING -> {
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (isMysticForce) PixelVfxAssetLibrary.MORPH_GRID else PixelVfxAssetLibrary.HIT_SPARKS,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.16f,
                        endProgress = 0.82f,
                        scaleX = 1.25f * scale,
                        scaleY = 1.25f * scale,
                        alpha = 0.92f,
                        recolorStrength = 0.84f,
                    ),
                )
            }

            VfxRenderPattern.MELEE_IMPACT_BURST,
            VfxRenderPattern.WEAPON_ATTACHED_TRAIL,
            -> {
                val primaryMeleeAsset = when (id.weaponFamily) {
                    VfxWeaponFamily.AXE -> PixelVfxAssetLibrary.HEAVY_CLEAVE
                    VfxWeaponFamily.DAGGER -> PixelVfxAssetLibrary.DAGGER_FLURRY
                    VfxWeaponFamily.SPEAR -> PixelVfxAssetLibrary.SPEAR_THRUST
                    VfxWeaponFamily.SWORD -> PixelVfxAssetLibrary.SWORD_SLASH
                    else -> if (inst.isCrit) PixelVfxAssetLibrary.CRIT_BURST else PixelVfxAssetLibrary.HIT_SPARKS
                }
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = primaryMeleeAsset,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = if (pattern == VfxRenderPattern.WEAPON_ATTACHED_TRAIL) {
                            CompositeAnchorMode.CASTER_WEAPON_TIP
                        } else {
                            CompositeAnchorMode.TARGET_CENTER
                        },
                        startProgress = 0.14f,
                        endProgress = 0.82f,
                        scaleX = 1.18f * scale,
                        scaleY = 1.18f * scale,
                        alpha = 0.96f,
                        recolorStrength = 0.82f,
                    ),
                )
            }

            VfxRenderPattern.GROUND_DUST_SLAM,
            VfxRenderPattern.BATTLEFIELD_CRACK_RESIDUE,
            VfxRenderPattern.BATTLEFIELD_SMOKE_EMBERS,
            -> {
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (pattern == VfxRenderPattern.BATTLEFIELD_SMOKE_EMBERS) {
                            PixelVfxAssetLibrary.AL_SMOKE_CLOUD
                        } else {
                            PixelVfxAssetLibrary.GA_EARTH_SPIKES
                        },
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.TARGET_FEET,
                        startProgress = 0.10f,
                        endProgress = 0.94f,
                        scaleX = 1.56f * scale,
                        scaleY = 1.18f * scale,
                        alpha = 0.94f,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (pattern == VfxRenderPattern.GROUND_DUST_SLAM) {
                            PixelVfxAssetLibrary.AL_DIRT_SPLATTER
                        } else {
                            PixelVfxAssetLibrary.AL_SCORCH_MARK
                        },
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_FEET,
                        startProgress = 0.18f,
                        endProgress = 0.92f,
                        scaleX = 1.38f * scale,
                        scaleY = 0.88f * scale,
                        alpha = 0.90f,
                        recolorStrength = 0.45f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
            }

            // === RANGED WEAPONS, ENERGY BOLTS, BEAMS & COMBINED CONVERGENCE ===
            VfxRenderPattern.BLASTER_BARRAGE,
            VfxRenderPattern.BOW_ENERGY_VOLLEY,
            VfxRenderPattern.ENERGY_BLAST_BOLT,
            -> {
                val launchStart = if (hasMysticCircle) 0.28f else 0.10f
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_MUZZLE_BURST,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = launchStart,
                        endProgress = (launchStart + 0.30f).coerceAtMost(0.72f),
                        scaleX = 1.38f * scale,
                        scaleY = 1.38f * scale,
                        autoAimToTarget = true,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.84f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.ENERGY_BOLT,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.PROJECTILE_TRAVEL,
                        startProgress = launchStart + 0.06f,
                        endProgress = 0.74f,
                        scaleX = 1.66f * scale,
                        scaleY = 1.24f * scale,
                        autoAimToTarget = true,
                        alpha = 0.98f,
                        recolorStrength = 0.86f,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (id.element != VfxElementType.NONE) elemAsset else PixelVfxAssetLibrary.GD_STAR_EXPLOSION,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.56f,
                        endProgress = 0.98f,
                        scaleX = 1.48f * scale,
                        scaleY = 1.48f * scale,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.80f,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
            }

            VfxRenderPattern.ENERGY_BEAM_CANNON,
            VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE,
            -> {
                val launchStart = if (hasMysticCircle) 0.28f else 0.14f
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_CHARGE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = launchStart * 0.5f,
                        endProgress = 0.78f,
                        scaleX = 1.54f * scale,
                        scaleY = 1.54f * scale,
                        autoAimToTarget = true,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.86f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_TRACE_BEAM,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.BEAM_SPAN,
                        startProgress = launchStart,
                        endProgress = 0.86f,
                        scaleX = 1.04f,
                        scaleY = 1.52f * scale,
                        autoAimToTarget = true,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.88f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_IMPACT_WHITE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.42f,
                        endProgress = 0.98f,
                        scaleX = 1.58f * scale,
                        scaleY = 1.58f * scale,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.82f,
                    ),
                )
            }

            VfxRenderPattern.GRID_POWER_SURGE,
            VfxRenderPattern.ENERGY_SPHERE_DETONATION,
            VfxRenderPattern.ENERGY_WAVE_SWEEP,
            -> {
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.MORPH_GRID,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.00f,
                        endProgress = 0.62f,
                        scaleX = 1.38f * scale,
                        scaleY = 1.38f * scale,
                        spinSpeedDeg = 120f,
                        alpha = 0.84f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.85f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (id.element != VfxElementType.NONE) elemAsset else PixelVfxAssetLibrary.ZORD_EXPLOSION,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.28f,
                        endProgress = 0.94f,
                        scaleX = 1.36f * scale,
                        scaleY = 1.36f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.84f,
                        staggerPerTargetFraction = 0.05f,
                    ),
                )
            }

            // === ELEMENTAL SIGNATURE BURSTS ===
            VfxRenderPattern.ELEMENTAL_SIGNATURE_BURST -> {
                val launchStart = if (hasMysticCircle) 0.26f else 0.14f
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = elemAsset,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.TARGET_FEET,
                        startProgress = launchStart,
                        endProgress = 0.90f,
                        scaleX = 1.48f * scale,
                        scaleY = 0.68f * scale,
                        alpha = 0.78f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.68f,
                        paletteRole = CompositePaletteRole.ELEMENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = elemAsset,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = launchStart + 0.06f,
                        endProgress = 0.96f,
                        scaleX = 1.44f * scale,
                        scaleY = 1.44f * scale,
                        alpha = 0.98f,
                        recolorStrength = 0.62f,
                        paletteRole = CompositePaletteRole.ELEMENT,
                        staggerPerTargetFraction = 0.05f,
                    ),
                )
            }

            // === TRANSFORMATIONS, MODE CHANGES & SUMMONS (Sprite Fusion Power-Up + Holy-Light + Morph Grid!) ===
            VfxRenderPattern.POWER_ACTIVATION_PILLAR,
            VfxRenderPattern.WEAPON_SUMMON_FLASH,
            VfxRenderPattern.ZORD_SUMMON_BEACON,
            -> {
                usePowerUp = true
                useHolyLight = pattern == VfxRenderPattern.ZORD_SUMMON_BEACON || isModeChangeOrTransform
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.MORPH_GRID,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_FEET,
                        startProgress = 0.00f,
                        endProgress = 0.92f,
                        scaleX = 1.78f * scale,
                        scaleY = 0.62f * scale,
                        spinSpeedDeg = 140f,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.86f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.ENERGY_BEAM,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.14f,
                        endProgress = 0.84f,
                        scaleX = 1.65f * scale,
                        scaleY = 1.15f * scale,
                        rotationDeg = -90f,
                        alpha = 0.86f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.84f,
                        verticalOffsetFraction = -0.35f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.CRIT_BURST,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.24f,
                        endProgress = 0.72f,
                        scaleX = 1.38f * scale,
                        scaleY = 1.38f * scale,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.76f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.BUFF_CHEVRON,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.44f,
                        endProgress = 0.98f,
                        scaleX = 1.18f * scale,
                        scaleY = 1.18f * scale,
                        alpha = 0.88f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.80f,
                    ),
                )
            }

            // === HEALING & SUPPORT (Group A Emerald Healing Pillar + Cleanse Prism) ===
            VfxRenderPattern.HEAL_SINGLE_BEACON,
            VfxRenderPattern.HEAL_TEAM_SANCTUARY,
            VfxRenderPattern.ENERGY_RESTORE_RING,
            VfxRenderPattern.CLEANSE_PURIFICATION,
            -> {
                useHolyLight = pattern == VfxRenderPattern.HEAL_TEAM_SANCTUARY || pattern == VfxRenderPattern.CLEANSE_PURIFICATION
                val preserveGreenHeal = pattern == VfxRenderPattern.HEAL_SINGLE_BEACON || pattern == VfxRenderPattern.HEAL_TEAM_SANCTUARY
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (preserveGreenHeal) PixelVfxAssetLibrary.GA_GREEN_HEAL_BURST else PixelVfxAssetLibrary.HEAL_FOUNTAIN,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.TARGET_FEET,
                        startProgress = 0.04f,
                        endProgress = 0.94f,
                        scaleX = 1.48f * scale,
                        scaleY = if (preserveGreenHeal) 1.34f * scale else 0.58f * scale,
                        spinSpeedDeg = if (preserveGreenHeal) 0f else 90f,
                        alpha = 0.92f,
                        blend = if (preserveGreenHeal) PixelVfxSpriteBlend.ALPHA else PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = if (preserveGreenHeal) 0f else 0.80f,
                        paletteRole = if (preserveGreenHeal) CompositePaletteRole.ORIGINAL_UNGRADED else CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (pattern == VfxRenderPattern.CLEANSE_PURIFICATION) {
                            PixelVfxAssetLibrary.LIGHT_PRISM
                        } else {
                            PixelVfxAssetLibrary.GA_GREEN_HEAL_BURST
                        },
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.14f,
                        endProgress = 0.94f,
                        scaleX = 1.24f * scale,
                        scaleY = 1.24f * scale,
                        alpha = 0.94f,
                        blend = if (preserveGreenHeal) PixelVfxSpriteBlend.ALPHA else PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = if (preserveGreenHeal) 0f else 0.78f,
                        paletteRole = if (preserveGreenHeal) CompositePaletteRole.ORIGINAL_UNGRADED else CompositePaletteRole.PRIMARY,
                    ),
                )
            }

            // === DEFENSIVE SHIELDS (Group A Force Field Dome + Group B Shield Prism) ===
            VfxRenderPattern.DEFENSE_HEX_SHIELD,
            VfxRenderPattern.SHIELD_IMPACT_RIPPLE,
            VfxRenderPattern.SHIELD_SHATTER_BURST,
            -> {
                useShieldDome = pattern != VfxRenderPattern.SHIELD_SHATTER_BURST
                val shieldAsset = if (pattern == VfxRenderPattern.SHIELD_SHATTER_BURST) {
                    PixelVfxAssetLibrary.GA_DEFENSE_DOWN
                } else {
                    PixelVfxAssetLibrary.GA_FORCE_FIELD_DOME
                }
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = shieldAsset,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.08f,
                        endProgress = 0.90f,
                        scaleX = 1.38f * scale,
                        scaleY = 1.38f * scale,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                    ),
                )
            }

            // === STATUS EFFECTS (Approved Group A & B Status Sheets — Original Appearance Preserved) ===
            VfxRenderPattern.STATUS_GEOMETRIC_GLYPH -> {
                val statusAsset = when (inst.spec.statusGlyph) {
                    com.example.combat.vfx.VfxStatusGlyph.ORBIT_STARS -> PixelVfxAssetLibrary.GA_STUN_CONFUSION
                    com.example.combat.vfx.VfxStatusGlyph.BROKEN_ARROW_DOWN -> PixelVfxAssetLibrary.GA_ATTACK_DOWN
                    com.example.combat.vfx.VfxStatusGlyph.CRACKED_SHIELD -> PixelVfxAssetLibrary.GA_DEFENSE_DOWN
                    com.example.combat.vfx.VfxStatusGlyph.FLAME_LICKS -> PixelVfxAssetLibrary.GA_FIRE_SHIELD
                    com.example.combat.vfx.VfxStatusGlyph.HEX_BARRIER,
                    com.example.combat.vfx.VfxStatusGlyph.IRON_DIAMOND,
                    -> PixelVfxAssetLibrary.GA_FORCE_FIELD_DOME
                    else -> when (id.element) {
                        VfxElementType.POISON -> PixelVfxAssetLibrary.POISON_MIASMA
                        VfxElementType.CORROSIVE -> PixelVfxAssetLibrary.CORROSIVE_ACID
                        VfxElementType.FIRE -> PixelVfxAssetLibrary.GA_FIRE_SHIELD
                        VfxElementType.ICE -> PixelVfxAssetLibrary.ICE_SHATTER
                        VfxElementType.LIGHTNING -> PixelVfxAssetLibrary.LIGHTNING_ARC
                        VfxElementType.DARKNESS -> PixelVfxAssetLibrary.DEBUFF_HEX
                        else -> PixelVfxAssetLibrary.BUFF_CHEVRON
                    }
                }
                val isGroupA = statusAsset in PixelVfxAssetLibrary.GROUP_A_ASSET_KEYS
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = statusAsset,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.06f,
                        endProgress = 0.92f,
                        scaleX = 1.18f * scale,
                        scaleY = 1.18f * scale,
                        alpha = 0.96f,
                        blend = if (isGroupA) PixelVfxSpriteBlend.ALPHA else PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = if (isGroupA) 0f else 0.72f,
                        paletteRole = if (isGroupA) CompositePaletteRole.ORIGINAL_UNGRADED else CompositePaletteRole.PRIMARY,
                    ),
                )
            }

            // === ULTIMATES (Multi-Layer Cinematic Sequence) ===
            VfxRenderPattern.ULTIMATE_FINISHER_NOVA -> {
                usePowerUp = true
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.MORPH_GRID,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.00f,
                        endProgress = 0.56f,
                        scaleX = 1.68f * scale,
                        scaleY = 1.68f * scale,
                        spinSpeedDeg = 160f,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.86f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (id.element != VfxElementType.NONE) elemAsset else PixelVfxAssetLibrary.SWORD_SLASH,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.36f,
                        endProgress = 0.86f,
                        scaleX = 1.62f * scale,
                        scaleY = 1.62f * scale,
                        alpha = 0.98f,
                        recolorStrength = 0.80f,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.MEGAZORD_FINISHER,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.52f,
                        endProgress = 0.98f,
                        scaleX = 1.72f * scale,
                        scaleY = 1.72f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.84f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
            }

            // === ENEMIES & BOSSES ===
            VfxRenderPattern.ENEMY_DARK_STRIKE -> {
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GA_BEAST_CLAW,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.14f,
                        endProgress = 0.84f,
                        scaleX = 1.42f * scale,
                        scaleY = 1.42f * scale,
                        alpha = 0.98f,
                        recolorStrength = 0.65f,
                    ),
                )
            }

            VfxRenderPattern.ENEMY_FACTION_BEAM -> {
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.DARK_VOID,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.04f,
                        endProgress = 0.56f,
                        scaleX = 1.35f * scale,
                        scaleY = 1.35f * scale,
                        spinSpeedDeg = -140f,
                        alpha = 0.84f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.82f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.ENERGY_BEAM,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.BEAM_SPAN,
                        startProgress = 0.20f,
                        endProgress = 0.86f,
                        scaleX = 1.0f,
                        scaleY = 1.24f * scale,
                        autoAimToTarget = true,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.86f,
                    ),
                )
            }

            VfxRenderPattern.BOSS_PHASE_AURA -> {
                usePowerUp = true
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.DARK_VOID,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.00f,
                        endProgress = 0.96f,
                        scaleX = 1.88f * scale,
                        scaleY = 1.88f * scale,
                        spinSpeedDeg = -120f,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.84f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.ZORD_EXPLOSION,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.28f,
                        endProgress = 0.92f,
                        scaleX = 1.62f * scale,
                        scaleY = 1.62f * scale,
                        alpha = 0.88f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.82f,
                    ),
                )
            }

            // === ZORDS & MEGAZORDS ===
            VfxRenderPattern.ZORD_MECHANICAL_CANNON -> {
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.ZORD_CANNON,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.BEAM_SPAN,
                        startProgress = 0.16f,
                        endProgress = 0.82f,
                        scaleX = 1.0f,
                        scaleY = 1.38f * scale,
                        autoAimToTarget = true,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.80f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.ZORD_EXPLOSION,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.44f,
                        endProgress = 0.96f,
                        scaleX = 1.56f * scale,
                        scaleY = 1.56f * scale,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.72f,
                    ),
                )
            }

            VfxRenderPattern.ZORD_MISSILE_SALVO -> {
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.MISSILE_BARRAGE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.PROJECTILE_TRAVEL,
                        startProgress = 0.10f,
                        endProgress = 0.68f,
                        scaleX = 1.36f * scale,
                        scaleY = 1.24f * scale,
                        autoAimToTarget = true,
                        alpha = 0.96f,
                        recolorStrength = 0.74f,
                        staggerPerTargetFraction = 0.05f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.ZORD_EXPLOSION,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.48f,
                        endProgress = 0.96f,
                        scaleX = 1.48f * scale,
                        scaleY = 1.48f * scale,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.68f,
                        staggerPerTargetFraction = 0.05f,
                    ),
                )
            }

            VfxRenderPattern.ZORD_COMPONENT_BREAK_SPARKS -> {
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.CRIT_BURST,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.08f,
                        endProgress = 0.88f,
                        scaleX = 1.38f * scale,
                        scaleY = 1.38f * scale,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.76f,
                    ),
                )
            }

            VfxRenderPattern.MEGAZORD_COLOSSAL_SLASH -> {
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GA_GREATSWORD_SWEEP,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.14f,
                        endProgress = 0.84f,
                        scaleX = 2.05f * scale,
                        scaleY = 1.98f * scale,
                        alpha = 0.98f,
                        recolorStrength = 0.76f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GA_ANIME_IMPACT,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.42f,
                        endProgress = 0.96f,
                        scaleX = 1.92f * scale,
                        scaleY = 1.92f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                    ),
                )
            }

            VfxRenderPattern.MEGAZORD_FINISHER_BEAM -> {
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.MORPH_GRID,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.00f,
                        endProgress = 0.52f,
                        scaleX = 1.92f * scale,
                        scaleY = 1.92f * scale,
                        spinSpeedDeg = 96f,
                        alpha = 0.90f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.80f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.ZORD_CANNON,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.BEAM_SPAN,
                        startProgress = 0.20f,
                        endProgress = 0.84f,
                        scaleX = 1.0f,
                        scaleY = 1.65f * scale,
                        autoAimToTarget = true,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.82f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.MEGAZORD_FINISHER,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.46f,
                        endProgress = 0.98f,
                        scaleX = 2.05f * scale,
                        scaleY = 2.05f * scale,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.78f,
                    ),
                )
            }

            // === VICTORY & DEFEAT ===
            VfxRenderPattern.TARGET_DEFEAT_DISSOLVE -> {
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.DEFEAT_DISSOLVE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.04f,
                        endProgress = 0.96f,
                        scaleX = 1.38f * scale,
                        scaleY = 1.38f * scale,
                        alpha = 0.94f,
                        recolorStrength = 0.72f,
                    ),
                )
            }

            VfxRenderPattern.VICTORY_CELEBRATION_BURST -> {
                useHolyLight = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.VICTORY_BURST,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.06f,
                        endProgress = 0.94f,
                        scaleX = 1.42f * scale,
                        scaleY = 1.42f * scale,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.65f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
            }
        }

        val seasonTag = id.season?.name?.lowercase() ?: "neutral"
        val recipeId = buildString {
            append("recipe_")
            append(pattern.name.lowercase())
            append("_")
            append(seasonTag)
            append("_")
            append(formTier.tag)
            if (isMysticRedBattlizer) append("_phoenix_battlizer")
            if (hasMysticCircle) append("_mystic_circle")
        }

        return PixelVfxAssetCompositionRecipe(
            recipeId = recipeId,
            formTier = formTier,
            layers = layers,
            hasMysticCastingCircle = hasMysticCircle,
            includeSpriteFusionPowerUp = usePowerUp,
            includeSpriteFusionHolyLight = useHolyLight,
            includeSpriteFusionShieldDome = useShieldDome,
            includeSpriteFlashCue = useFlashCue,
        )
    }

    /**
     * Requirement 13 — Synchronized VFX Choreography for Mystic Red & Red Dragon Fire Battlizer.
     *
     * Aligns arcane rune casting circles, weapon-tip energy origins, 3-hit combo impacts,
     * Battlizer dragon-wing flames, defensive mystic barriers, and the 24-frame Mode Change
     * transformation directly to the expanded 12/16/20/24-frame sprite animation contact windows.
     */
    private fun resolveMysticRedSynchronizedRecipe(
        inst: ActiveVfxInstance,
        isBattlizer: Boolean,
        formTier: VfxFormTier,
    ): PixelVfxAssetCompositionRecipe? {
        val id = inst.identity
        val pattern = inst.spec.pattern
        val kind = id.vfxKind
        val scale = if (isBattlizer) 1.24f else formTier.scaleBoost
        val formTag = if (isBattlizer) "battlizer" else "base"

        // Let approved status glyphs, defeat dissolves, and emerald heals use the shared approved paths.
        if (pattern == VfxRenderPattern.STATUS_GEOMETRIC_GLYPH ||
            pattern == VfxRenderPattern.TARGET_DEFEAT_DISSOLVE ||
            pattern == VfxRenderPattern.HEAL_SINGLE_BEACON ||
            pattern == VfxRenderPattern.HEAL_TEAM_SANCTUARY ||
            pattern == VfxRenderPattern.ENERGY_RESTORE_RING ||
            pattern == VfxRenderPattern.CLEANSE_PURIFICATION
        ) {
            return null
        }

        val layers = mutableListOf<PixelVfxCompositeLayerSpec>()
        var hasMysticCircle = false
        var usePowerUp = false
        var useHolyLight = false
        var useShieldDome = false
        var useFlashCue = false
        val moveTag: String

        when {
            // 1. 24-FRAME MODE CHANGE TRANSFORMATION (Mystic Red -> Red Dragon Fire Battlizer)
            //    f0-f6: Golden arcane rune seal; f5-f14: Phoenix fire ring + Dragon-fire shield + rising embers;
            //    f11-f18: Roaring magical flame plume eruption; f14-f23: Battlizer Phoenix wing blaze.
            kind == VfxKind.MODE_CHANGE ||
                pattern == VfxRenderPattern.POWER_ACTIVATION_PILLAR ||
                pattern == VfxRenderPattern.WEAPON_SUMMON_FLASH -> {
                moveTag = "mode_transform"
                hasMysticCircle = true
                usePowerUp = true
                useHolyLight = true
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_MAGIC_SIGIL,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_FEET,
                        startProgress = 0.00f,
                        endProgress = 0.88f,
                        scaleX = 2.08f,
                        scaleY = 0.76f,
                        spinSpeedDeg = 160f,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.86f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_FIRE_RING,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.08f,
                        endProgress = 0.92f,
                        scaleX = 1.88f,
                        scaleY = 1.88f,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GA_FIRE_SHIELD,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.14f,
                        endProgress = 0.90f,
                        scaleX = 1.96f,
                        scaleY = 1.96f,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        loopCycles = 1.5f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SF_EMBERS,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.18f,
                        endProgress = 0.92f,
                        scaleX = 1.82f,
                        scaleY = 1.92f,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        loopCycles = 1.5f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_FLAME_PLUME,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.32f,
                        endProgress = 0.84f,
                        scaleX = 1.84f,
                        scaleY = 1.84f,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.84f,
                        paletteRole = CompositePaletteRole.ELEMENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GA_BLAZING_COMBO,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.50f,
                        endProgress = 1.00f,
                        scaleX = 1.90f,
                        scaleY = 1.90f,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                    ),
                )
            }

            // 2. 36-FRAME FULL-BODY 3-HIT COMBO SEQUENCE
            //    Hit 1 Forehand Flame Slash (f7-f9 -> p=0.14..0.40), Hit 2 High Kick + Blazing Staff Sweep (f16-f18 -> p=0.36..0.66),
            //    Hit 3 Phoenix Flame Eruption Finisher (f27-f30 -> p=0.58..0.98).
            kind == VfxKind.COMBO || id.comboStyle != null -> {
                moveTag = "combo_3hit"
                useFlashCue = true
                usePowerUp = isBattlizer
                if (isBattlizer) {
                    layers.add(
                        PixelVfxCompositeLayerSpec(
                            assetKey = PixelVfxAssetLibrary.GA_FIRE_SHIELD,
                            pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                            anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                            startProgress = 0.00f,
                            endProgress = 0.92f,
                            scaleX = 1.86f,
                            scaleY = 1.86f,
                            alpha = 0.94f,
                            blend = PixelVfxSpriteBlend.ALPHA,
                            recolorStrength = 0f,
                            paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                            loopCycles = 1.4f,
                        ),
                    )
                }
                // Hit 1 (frames 7-9 -> progress 0.14..0.40): Phoenix flame arc slash + pinpoint fire ignition
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_SLASH_SCRATCH,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.14f,
                        endProgress = 0.40f,
                        scaleX = 1.50f * scale,
                        scaleY = 1.50f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0.84f,
                        paletteRole = CompositePaletteRole.ELEMENT,
                        staggerPerTargetFraction = 0.03f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_FIRE_POINT,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.18f,
                        endProgress = 0.42f,
                        scaleX = 1.36f * scale,
                        scaleY = 1.36f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        staggerPerTargetFraction = 0.03f,
                    ),
                )
                // Hit 2 (frames 16-18 -> progress 0.36..0.66): high kick + fiery Magi Staff / Dragon Fire Blade cross-sweep & flame plume
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GA_GREATSWORD_SWEEP,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.36f,
                        endProgress = 0.66f,
                        scaleX = 1.64f * scale,
                        scaleY = 1.54f * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        staggerPerTargetFraction = 0.03f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_FLAME_PLUME,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.40f,
                        endProgress = 0.68f,
                        scaleX = 1.48f * scale,
                        scaleY = 1.48f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.84f,
                        paletteRole = CompositePaletteRole.ELEMENT,
                        staggerPerTargetFraction = 0.03f,
                    ),
                )
                // Hit 3 (frames 27-30 -> progress 0.58..0.98): blazing Phoenix fire combo + dithered fire pillar + ring of fire
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GA_BLAZING_COMBO,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.58f,
                        endProgress = 0.98f,
                        scaleX = 1.72f * scale,
                        scaleY = 1.72f * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_DITHERED_FIRE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.62f,
                        endProgress = 0.98f,
                        scaleX = 1.62f * scale,
                        scaleY = 1.62f * scale,
                        alpha = 0.95f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_FIRE_RING,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.64f,
                        endProgress = 0.96f,
                        scaleX = 1.66f * scale,
                        scaleY = 1.66f * scale,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
            }

            // 3. 24-FRAME ULTIMATE ABILITY (Phoenix Seal Ignition / Red Dragon Fire Inferno)
            //    f0-f8: Ground & weapon-tip arcane seal buildup; f8-f14: Dragon-fire shield + rising embers;
            //    f14-f23: Pure magical fire finisher (ring of fire + roaring flame plume + blazing Phoenix slash + dithered fire eruption).
            kind == VfxKind.ULTIMATE || pattern == VfxRenderPattern.ULTIMATE_FINISHER_NOVA -> {
                moveTag = "ultimate"
                hasMysticCircle = true
                usePowerUp = true
                useFlashCue = true
                useHolyLight = isBattlizer
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_MAGIC_SIGIL,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_FEET,
                        startProgress = 0.00f,
                        endProgress = 0.64f,
                        scaleX = 2.04f * scale,
                        scaleY = 0.76f * scale,
                        spinSpeedDeg = 165f,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.86f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_MAGIC_SIGIL,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = 0.04f,
                        endProgress = 0.48f,
                        scaleX = 1.24f * scale,
                        scaleY = 1.46f * scale,
                        spinSpeedDeg = 210f,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.85f,
                        paletteRole = CompositePaletteRole.ELEMENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GA_FIRE_SHIELD,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.12f,
                        endProgress = 0.86f,
                        scaleX = (if (isBattlizer) 2.02f else 1.68f),
                        scaleY = (if (isBattlizer) 2.02f else 1.68f),
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        loopCycles = 1.4f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SF_EMBERS,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.14f,
                        endProgress = 0.78f,
                        scaleX = 1.76f,
                        scaleY = 1.88f,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_FIRE_RING,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.42f,
                        endProgress = 0.94f,
                        scaleX = 1.86f * scale,
                        scaleY = 1.86f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_FLAME_PLUME,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.44f,
                        endProgress = 0.96f,
                        scaleX = 1.84f * scale,
                        scaleY = 1.84f * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.85f,
                        paletteRole = CompositePaletteRole.ELEMENT,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GA_BLAZING_COMBO,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.50f,
                        endProgress = 0.98f,
                        scaleX = 1.84f * scale,
                        scaleY = 1.84f * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_DITHERED_FIRE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.56f,
                        endProgress = 0.98f,
                        scaleX = 1.74f * scale,
                        scaleY = 1.74f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
            }

            // 4. 20-FRAME UNIQUE ABILITY / MYSTIC FIRE SPELL (f0-f6: Arcane rune seal + Magi Staff star glint; f7-f18: Spell launch & Phoenix fire eruption)
            kind == VfxKind.SPECIAL ||
                kind == VfxKind.GRID_POWER ||
                pattern == VfxRenderPattern.ELEMENTAL_SIGNATURE_BURST ||
                pattern == VfxRenderPattern.ENERGY_BLAST_BOLT ||
                pattern == VfxRenderPattern.ENERGY_BEAM_CANNON ||
                pattern == VfxRenderPattern.ENERGY_SPHERE_DETONATION ||
                pattern == VfxRenderPattern.ENERGY_WAVE_SWEEP ||
                pattern == VfxRenderPattern.GRID_POWER_SURGE -> {
                moveTag = "unique_spell"
                hasMysticCircle = true
                usePowerUp = isBattlizer
                useFlashCue = isBattlizer || inst.isCrit
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_MAGIC_SIGIL,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_FEET,
                        startProgress = 0.00f,
                        endProgress = 0.64f,
                        scaleX = 1.94f * scale,
                        scaleY = 0.72f * scale,
                        spinSpeedDeg = 135f,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.85f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_MAGIC_SIGIL,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = 0.04f,
                        endProgress = 0.46f,
                        scaleX = 1.16f * scale,
                        scaleY = 1.40f * scale,
                        spinSpeedDeg = 195f,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.85f,
                        paletteRole = CompositePaletteRole.ELEMENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_STAR_GLINT,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = 0.06f,
                        endProgress = 0.44f,
                        scaleX = 1.08f * scale,
                        scaleY = 1.08f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.82f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                if (isBattlizer) {
                    layers.add(
                        PixelVfxCompositeLayerSpec(
                            assetKey = PixelVfxAssetLibrary.GA_FIRE_SHIELD,
                            pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                            anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                            startProgress = 0.02f,
                            endProgress = 0.84f,
                            scaleX = 1.88f,
                            scaleY = 1.88f,
                            alpha = 0.94f,
                            blend = PixelVfxSpriteBlend.ALPHA,
                            recolorStrength = 0f,
                            paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        ),
                    )
                }
                val isProjectileOrBeam = pattern == VfxRenderPattern.ENERGY_BLAST_BOLT ||
                    pattern == VfxRenderPattern.ENERGY_BEAM_CANNON
                if (isProjectileOrBeam) {
                    val isBeam = pattern == VfxRenderPattern.ENERGY_BEAM_CANNON
                    layers.add(
                        PixelVfxCompositeLayerSpec(
                            assetKey = if (isBeam) {
                                PixelVfxAssetLibrary.AL_TRACE_BEAM
                            } else {
                                PixelVfxAssetLibrary.GD_FIRE_POINT
                            },
                            pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                            anchorMode = if (isBeam) {
                                CompositeAnchorMode.BEAM_SPAN
                            } else {
                                CompositeAnchorMode.PROJECTILE_TRAVEL
                            },
                            startProgress = 0.28f,
                            endProgress = 0.72f,
                            scaleX = if (isBeam) 1.08f else 1.54f * scale,
                            scaleY = 1.32f * scale,
                            autoAimToTarget = true,
                            alpha = 0.98f,
                            blend = PixelVfxSpriteBlend.ADDITIVE,
                            recolorStrength = if (isBeam) 0.84f else 0f,
                            paletteRole = if (isBeam) CompositePaletteRole.ELEMENT else CompositePaletteRole.ORIGINAL_UNGRADED,
                        ),
                    )
                } else {
                    layers.add(
                        PixelVfxCompositeLayerSpec(
                            assetKey = PixelVfxAssetLibrary.GD_FIRE_RING,
                            pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                            anchorMode = CompositeAnchorMode.TARGET_FEET,
                            startProgress = 0.28f,
                            endProgress = 0.90f,
                            scaleX = 1.56f * scale,
                            scaleY = 1.08f * scale,
                            alpha = 0.92f,
                            blend = PixelVfxSpriteBlend.ADDITIVE,
                            recolorStrength = 0f,
                            paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        ),
                    )
                }
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_FLAME_PLUME,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.36f,
                        endProgress = 0.96f,
                        scaleX = (if (isBattlizer) 1.68f else 1.58f) * scale,
                        scaleY = (if (isBattlizer) 1.68f else 1.58f) * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.84f,
                        paletteRole = CompositePaletteRole.ELEMENT,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (isBattlizer) PixelVfxAssetLibrary.GA_BLAZING_COMBO else PixelVfxAssetLibrary.GD_DITHERED_FIRE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.42f,
                        endProgress = 0.96f,
                        scaleX = 1.62f * scale,
                        scaleY = 1.62f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SF_FIRE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.48f,
                        endProgress = 0.94f,
                        scaleX = 1.52f * scale,
                        scaleY = 1.52f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
            }

            // 5. 28-FRAME FULL-BODY WEAPON ATTACK (Magi Staff Overhead Flame Cleave / Battlizer Dragon-Fire Cleave)
            //    f0-f10: Coiled overhead windup & arcane flame seal; f11-f16: Fiery blade sweep; f13-f17: Magical flame eruption.
            kind == VfxKind.WEAPON_ABILITY ||
                pattern == VfxRenderPattern.SWORD_ARC_SLASH ||
                pattern == VfxRenderPattern.AXE_HEAVY_CLEAVE ||
                pattern == VfxRenderPattern.STAFF_SHOCK_SWING ||
                pattern == VfxRenderPattern.WEAPON_ATTACHED_TRAIL -> {
                moveTag = "weapon_attack"
                useFlashCue = isBattlizer || inst.isCrit
                if (isBattlizer) {
                    layers.add(
                        PixelVfxCompositeLayerSpec(
                            assetKey = PixelVfxAssetLibrary.GA_FIRE_SHIELD,
                            pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                            anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                            startProgress = 0.00f,
                            endProgress = 0.80f,
                            scaleX = 1.82f,
                            scaleY = 1.82f,
                            alpha = 0.94f,
                            blend = PixelVfxSpriteBlend.ALPHA,
                            recolorStrength = 0f,
                            paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        ),
                    )
                }
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_MAGIC_SIGIL,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = 0.04f,
                        endProgress = 0.36f,
                        scaleX = 1.04f * scale,
                        scaleY = 1.04f * scale,
                        spinSpeedDeg = 180f,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.84f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_FIRE_POINT,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = 0.08f,
                        endProgress = 0.38f,
                        scaleX = 1.12f * scale,
                        scaleY = 1.12f * scale,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GA_GREATSWORD_SWEEP,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.28f,
                        endProgress = 0.78f,
                        scaleX = 1.70f * scale,
                        scaleY = 1.56f * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_FLAME_PLUME,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.36f,
                        endProgress = 0.88f,
                        scaleX = 1.54f * scale,
                        scaleY = 1.54f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.84f,
                        paletteRole = CompositePaletteRole.ELEMENT,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (isBattlizer || inst.isCrit) PixelVfxAssetLibrary.GA_BLAZING_COMBO else PixelVfxAssetLibrary.SF_FIRE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.42f,
                        endProgress = 0.90f,
                        scaleX = 1.52f * scale,
                        scaleY = 1.52f * scale,
                        alpha = 0.95f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
            }

            // 6. 16-FRAME BASIC GRID ATTACK (Arcane Ember Strike / Battlizer Wing-Driven Flame Slash)
            //    f0-f4: Flame ignition on hand/staff; f5-f10: Fiery strike connection; f7-f12: Magical fire burst.
            kind == VfxKind.PHYSICAL ||
                kind == VfxKind.MELEE ||
                pattern == VfxRenderPattern.MELEE_IMPACT_BURST -> {
                moveTag = "basic_attack"
                if (isBattlizer) {
                    layers.add(
                        PixelVfxCompositeLayerSpec(
                            assetKey = PixelVfxAssetLibrary.GA_FIRE_SHIELD,
                            pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                            anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                            startProgress = 0.00f,
                            endProgress = 0.76f,
                            scaleX = 1.72f,
                            scaleY = 1.72f,
                            alpha = 0.92f,
                            blend = PixelVfxSpriteBlend.ALPHA,
                            recolorStrength = 0f,
                            paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        ),
                    )
                }
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_FIRE_POINT,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = 0.06f,
                        endProgress = 0.34f,
                        scaleX = 1.02f * scale,
                        scaleY = 1.02f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (isBattlizer) PixelVfxAssetLibrary.GA_BLAZING_COMBO else PixelVfxAssetLibrary.AL_SLASH_SCRATCH,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.28f,
                        endProgress = 0.78f,
                        scaleX = 1.46f * scale,
                        scaleY = 1.46f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = if (isBattlizer) 0f else 0.84f,
                        paletteRole = if (isBattlizer) CompositePaletteRole.ORIGINAL_UNGRADED else CompositePaletteRole.ELEMENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (inst.isCrit) PixelVfxAssetLibrary.AL_FLAME_PLUME else PixelVfxAssetLibrary.GD_FIRE_POINT,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.38f,
                        endProgress = 0.86f,
                        scaleX = (if (inst.isCrit) 1.48f else 1.32f) * scale,
                        scaleY = (if (inst.isCrit) 1.48f else 1.32f) * scale,
                        alpha = 0.95f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = if (inst.isCrit) 0.84f else 0f,
                        paletteRole = if (inst.isCrit) CompositePaletteRole.ELEMENT else CompositePaletteRole.ORIGINAL_UNGRADED,
                    ),
                )
            }

            // 7. 16-FRAME FULL-BODY BLOCK / ARCANE FIRE GUARD REACTION
            //    Magical fire shield & golden rune sigil lock onto Mystic Red's braced guard/forearm anchor (`CASTER_WEAPON_TIP`).
            pattern == VfxRenderPattern.DEFENSE_HEX_SHIELD ||
                pattern == VfxRenderPattern.SHIELD_IMPACT_RIPPLE -> {
                moveTag = "arcane_block"
                hasMysticCircle = true
                useShieldDome = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_MAGIC_SIGIL,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.00f,
                        endProgress = 0.88f,
                        scaleX = 1.60f * scale,
                        scaleY = 1.60f * scale,
                        spinSpeedDeg = 120f,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.85f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GA_FIRE_SHIELD,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = 0.04f,
                        endProgress = 0.92f,
                        scaleX = 1.48f * scale,
                        scaleY = 1.48f * scale,
                        alpha = 0.95f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                    ),
                )
            }

            // 8. 16-FRAME VICTORY FLOURISH (Phoenix Rune Seal + Rising Magical Embers + Flame Plume)
            pattern == VfxRenderPattern.VICTORY_CELEBRATION_BURST -> {
                moveTag = "victory"
                hasMysticCircle = true
                useHolyLight = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_MAGIC_SIGIL,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_FEET,
                        startProgress = 0.00f,
                        endProgress = 0.94f,
                        scaleX = 1.76f * scale,
                        scaleY = 0.68f * scale,
                        spinSpeedDeg = 90f,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.85f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SF_EMBERS,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.06f,
                        endProgress = 0.96f,
                        scaleX = 1.68f * scale,
                        scaleY = 1.76f * scale,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                    ),
                )
                if (isBattlizer) {
                    layers.add(
                        PixelVfxCompositeLayerSpec(
                            assetKey = PixelVfxAssetLibrary.GA_FIRE_SHIELD,
                            pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                            anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                            startProgress = 0.10f,
                            endProgress = 0.94f,
                            scaleX = 1.82f,
                            scaleY = 1.82f,
                            alpha = 0.92f,
                            blend = PixelVfxSpriteBlend.ALPHA,
                            recolorStrength = 0f,
                            paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        ),
                    )
                }
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_FLAME_PLUME,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.12f,
                        endProgress = 0.92f,
                        scaleX = 1.52f * scale,
                        scaleY = 1.52f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.84f,
                        paletteRole = CompositePaletteRole.ELEMENT,
                    ),
                )
            }

            else -> return null
        }

        return PixelVfxAssetCompositionRecipe(
            recipeId = "recipe_mystic_red_${formTag}_${moveTag}_sync",
            formTier = formTier,
            layers = layers,
            hasMysticCastingCircle = hasMysticCircle,
            includeSpriteFusionPowerUp = usePowerUp,
            includeSpriteFusionHolyLight = useHolyLight,
            includeSpriteFusionShieldDome = useShieldDome,
            includeSpriteFlashCue = useFlashCue,
        )
    }

    /**
     * Authoritative Time Force Pink (Jen Scotts) VFX recipe resolver covering Chrono Sabers,
     * two-handed V5 Vector Weapon, and mounted Vector Cycle combat identities.
     */
    private fun resolveTimeForcePinkSynchronizedRecipe(
        inst: ActiveVfxInstance,
        isVectorCycle: Boolean,
        isV5Equipped: Boolean,
        formTier: VfxFormTier,
    ): PixelVfxAssetCompositionRecipe? {
        val id = inst.identity
        val pattern = inst.spec.pattern
        val kind = id.vfxKind
        val scale = if (isVectorCycle) 1.18f else formTier.scaleBoost
        val modeTag = when {
            isVectorCycle -> "vector_cycle"
            isV5Equipped -> "v5"
            else -> "chrono_sabers"
        }

        if (pattern == VfxRenderPattern.STATUS_GEOMETRIC_GLYPH ||
            pattern == VfxRenderPattern.TARGET_DEFEAT_DISSOLVE ||
            pattern == VfxRenderPattern.HEAL_SINGLE_BEACON ||
            pattern == VfxRenderPattern.HEAL_TEAM_SANCTUARY ||
            pattern == VfxRenderPattern.ENERGY_RESTORE_RING ||
            pattern == VfxRenderPattern.CLEANSE_PURIFICATION
        ) {
            return null
        }

        val layers = mutableListOf<PixelVfxCompositeLayerSpec>()
        var usePowerUp = false
        var useHolyLight = false
        var useShieldDome = false
        var useFlashCue = false
        val moveTag: String

        when {
            kind == VfxKind.MODE_CHANGE ||
                pattern == VfxRenderPattern.POWER_ACTIVATION_PILLAR ||
                pattern == VfxRenderPattern.WEAPON_SUMMON_FLASH -> {
                moveTag = "mode_transform"
                usePowerUp = true
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.TF_CHRONO_SCAN,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_FEET,
                        startProgress = 0.00f,
                        endProgress = 0.72f,
                        scaleX = 2.02f,
                        scaleY = 0.78f,
                        spinSpeedDeg = 140f,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.65f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_LIGHTSTREAKS,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.14f,
                        endProgress = 0.76f,
                        scaleX = 1.76f,
                        scaleY = 1.62f,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.84f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_CIRCLE_RING,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.24f,
                        endProgress = 0.82f,
                        scaleX = 1.68f,
                        scaleY = 1.68f,
                        alpha = 0.90f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.82f,
                        paletteRole = CompositePaletteRole.SECONDARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.TF_VECTOR_BLAST,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.42f,
                        endProgress = 0.92f,
                        scaleX = 1.76f,
                        scaleY = 1.76f,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0.68f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.TF_CLOCK_STRIKE,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.50f,
                        endProgress = 1.00f,
                        scaleX = 1.94f,
                        scaleY = 1.94f,
                        alpha = 0.95f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.68f,
                        paletteRole = CompositePaletteRole.SECONDARY,
                    ),
                )
            }

            kind == VfxKind.ULTIMATE ||
                kind == VfxKind.COMBO ||
                id.comboStyle != null ||
                pattern == VfxRenderPattern.ULTIMATE_FINISHER_NOVA -> {
                moveTag = if (kind == VfxKind.COMBO || id.comboStyle != null) "combo" else "ultimate"
                usePowerUp = true
                useFlashCue = true
                useHolyLight = isVectorCycle
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.TF_CHRONO_SCAN,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_FEET,
                        startProgress = 0.00f,
                        endProgress = 0.64f,
                        scaleX = 1.96f * scale,
                        scaleY = 0.74f * scale,
                        spinSpeedDeg = 155f,
                        alpha = 0.95f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.65f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                if (isVectorCycle || isV5Equipped) {
                    layers.add(
                        PixelVfxCompositeLayerSpec(
                            assetKey = PixelVfxAssetLibrary.GD_LIGHTSTREAKS,
                            pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                            anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                            startProgress = 0.10f,
                            endProgress = 0.68f,
                            scaleX = 1.76f * scale,
                            scaleY = 1.54f * scale,
                            alpha = 0.92f,
                            blend = PixelVfxSpriteBlend.ADDITIVE,
                            recolorStrength = 0.84f,
                            paletteRole = CompositePaletteRole.PRIMARY,
                        ),
                    )
                    layers.add(
                        PixelVfxCompositeLayerSpec(
                            assetKey = PixelVfxAssetLibrary.AL_MUZZLE_BURST,
                            pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                            anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                            startProgress = 0.14f,
                            endProgress = 0.48f,
                            scaleX = 1.34f * scale,
                            scaleY = 1.34f * scale,
                            autoAimToTarget = true,
                            alpha = 0.96f,
                            blend = PixelVfxSpriteBlend.ADDITIVE,
                            recolorStrength = 0.85f,
                            paletteRole = CompositePaletteRole.SECONDARY,
                        ),
                    )
                    layers.add(
                        PixelVfxCompositeLayerSpec(
                            assetKey = PixelVfxAssetLibrary.AL_TRACE_BEAM,
                            pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                            anchorMode = CompositeAnchorMode.BEAM_SPAN,
                            startProgress = 0.24f,
                            endProgress = 0.76f,
                            scaleX = 1.12f,
                            scaleY = 1.42f * scale,
                            autoAimToTarget = true,
                            alpha = 0.96f,
                            blend = PixelVfxSpriteBlend.ADDITIVE,
                            recolorStrength = 0.85f,
                            paletteRole = CompositePaletteRole.PRIMARY,
                        ),
                    )
                    layers.add(
                        PixelVfxCompositeLayerSpec(
                            assetKey = PixelVfxAssetLibrary.TF_VECTOR_BLAST,
                            pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                            anchorMode = CompositeAnchorMode.TARGET_CENTER,
                            startProgress = 0.34f,
                            endProgress = 0.90f,
                            scaleX = 1.86f * scale,
                            scaleY = 1.86f * scale,
                            autoAimToTarget = true,
                            alpha = 0.98f,
                            blend = PixelVfxSpriteBlend.ALPHA,
                            recolorStrength = 0.68f,
                            paletteRole = CompositePaletteRole.PRIMARY,
                            staggerPerTargetFraction = 0.04f,
                        ),
                    )
                } else {
                    // Signature Chrono Sabers (hilt-to-hilt) Time Strike crescent + pink clock-face strike!
                    layers.add(
                        PixelVfxCompositeLayerSpec(
                            assetKey = PixelVfxAssetLibrary.AL_STAR_GLINT,
                            pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                            anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                            startProgress = 0.06f,
                            endProgress = 0.36f,
                            scaleX = 1.12f * scale,
                            scaleY = 1.12f * scale,
                            alpha = 0.94f,
                            blend = PixelVfxSpriteBlend.ADDITIVE,
                            recolorStrength = 0.84f,
                            paletteRole = CompositePaletteRole.SECONDARY,
                        ),
                    )
                    layers.add(
                        PixelVfxCompositeLayerSpec(
                            assetKey = PixelVfxAssetLibrary.TF_SABER_SLASH,
                            pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                            anchorMode = CompositeAnchorMode.TARGET_CENTER,
                            startProgress = 0.20f,
                            endProgress = 0.72f,
                            scaleX = 1.78f * scale,
                            scaleY = 1.78f * scale,
                            autoAimToTarget = true,
                            alpha = 0.98f,
                            blend = PixelVfxSpriteBlend.ALPHA,
                            recolorStrength = 0.68f,
                            paletteRole = CompositePaletteRole.PRIMARY,
                            staggerPerTargetFraction = 0.03f,
                        ),
                    )
                    layers.add(
                        PixelVfxCompositeLayerSpec(
                            assetKey = PixelVfxAssetLibrary.AL_SLASH_SCRATCH,
                            pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                            anchorMode = CompositeAnchorMode.TARGET_CENTER,
                            startProgress = 0.32f,
                            endProgress = 0.80f,
                            scaleX = 1.66f * scale,
                            scaleY = 1.66f * scale,
                            alpha = 0.95f,
                            blend = PixelVfxSpriteBlend.ADDITIVE,
                            recolorStrength = 0.84f,
                            paletteRole = CompositePaletteRole.SECONDARY,
                            staggerPerTargetFraction = 0.03f,
                        ),
                    )
                }
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.TF_CLOCK_STRIKE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.42f,
                        endProgress = 0.98f,
                        scaleX = 1.92f * scale,
                        scaleY = 1.92f * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0.68f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_STAR_EXPLOSION,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.56f,
                        endProgress = 0.98f,
                        scaleX = 1.68f * scale,
                        scaleY = 1.68f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.84f,
                        paletteRole = CompositePaletteRole.SECONDARY,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
            }

            kind == VfxKind.SPECIAL ||
                kind == VfxKind.GRID_POWER ||
                pattern == VfxRenderPattern.ELEMENTAL_SIGNATURE_BURST ||
                pattern == VfxRenderPattern.ENERGY_BLAST_BOLT ||
                pattern == VfxRenderPattern.ENERGY_BEAM_CANNON ||
                pattern == VfxRenderPattern.ENERGY_SPHERE_DETONATION ||
                pattern == VfxRenderPattern.ENERGY_WAVE_SWEEP ||
                pattern == VfxRenderPattern.GRID_POWER_SURGE -> {
                moveTag = "chrono_special"
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.TF_CHRONO_SCAN,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.00f,
                        endProgress = 0.58f,
                        scaleX = 1.56f * scale,
                        scaleY = 1.56f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.65f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                val useVectorProjectile = isV5Equipped || isVectorCycle ||
                    pattern == VfxRenderPattern.ENERGY_BLAST_BOLT ||
                    pattern == VfxRenderPattern.ENERGY_BEAM_CANNON
                if (useVectorProjectile) {
                    layers.add(
                        PixelVfxCompositeLayerSpec(
                            assetKey = PixelVfxAssetLibrary.AL_MUZZLE_BURST,
                            pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                            anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                            startProgress = 0.10f,
                            endProgress = 0.44f,
                            scaleX = 1.24f * scale,
                            scaleY = 1.24f * scale,
                            autoAimToTarget = true,
                            alpha = 0.94f,
                            blend = PixelVfxSpriteBlend.ADDITIVE,
                            recolorStrength = 0.84f,
                            paletteRole = CompositePaletteRole.SECONDARY,
                        ),
                    )
                }
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (useVectorProjectile) {
                            PixelVfxAssetLibrary.TF_VECTOR_BLAST
                        } else {
                            PixelVfxAssetLibrary.TF_SABER_SLASH
                        },
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = if (pattern == VfxRenderPattern.ENERGY_BEAM_CANNON) {
                            CompositeAnchorMode.BEAM_SPAN
                        } else {
                            CompositeAnchorMode.TARGET_CENTER
                        },
                        startProgress = 0.24f,
                        endProgress = 0.86f,
                        scaleX = if (pattern == VfxRenderPattern.ENERGY_BEAM_CANNON) 1.06f else 1.66f * scale,
                        scaleY = 1.60f * scale,
                        autoAimToTarget = true,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0.68f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.TF_CLOCK_STRIKE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.42f,
                        endProgress = 0.98f,
                        scaleX = 1.52f * scale,
                        scaleY = 1.52f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.68f,
                        paletteRole = CompositePaletteRole.SECONDARY,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
            }

            kind == VfxKind.WEAPON_ABILITY ||
                pattern == VfxRenderPattern.SWORD_ARC_SLASH ||
                pattern == VfxRenderPattern.AXE_HEAVY_CLEAVE ||
                pattern == VfxRenderPattern.STAFF_SHOCK_SWING ||
                pattern == VfxRenderPattern.WEAPON_ATTACHED_TRAIL -> {
                moveTag = "weapon_attack"
                useFlashCue = isVectorCycle || inst.isCrit
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (isV5Equipped || isVectorCycle) {
                            PixelVfxAssetLibrary.AL_MUZZLE_BURST
                        } else {
                            PixelVfxAssetLibrary.AL_FLARE_LIGHT
                        },
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = 0.06f,
                        endProgress = 0.38f,
                        scaleX = 1.12f * scale,
                        scaleY = 1.12f * scale,
                        autoAimToTarget = true,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.84f,
                        paletteRole = CompositePaletteRole.SECONDARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (isV5Equipped || isVectorCycle) {
                            PixelVfxAssetLibrary.TF_VECTOR_BLAST
                        } else {
                            PixelVfxAssetLibrary.TF_SABER_SLASH
                        },
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.22f,
                        endProgress = 0.86f,
                        scaleX = 1.66f * scale,
                        scaleY = 1.60f * scale,
                        autoAimToTarget = true,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0.68f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (inst.isCrit) PixelVfxAssetLibrary.TF_CLOCK_STRIKE else PixelVfxAssetLibrary.GD_BIG_HIT,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.42f,
                        endProgress = 0.92f,
                        scaleX = (if (inst.isCrit) 1.48f else 1.36f) * scale,
                        scaleY = (if (inst.isCrit) 1.48f else 1.36f) * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.78f,
                        paletteRole = CompositePaletteRole.SECONDARY,
                    ),
                )
            }

            kind == VfxKind.PHYSICAL ||
                kind == VfxKind.MELEE ||
                pattern == VfxRenderPattern.MELEE_IMPACT_BURST -> {
                moveTag = "basic_attack"
                if (isVectorCycle) {
                    layers.add(
                        PixelVfxCompositeLayerSpec(
                            assetKey = PixelVfxAssetLibrary.GD_LIGHTSTREAKS,
                            pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                            anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                            startProgress = 0.06f,
                            endProgress = 0.66f,
                            scaleX = 1.60f,
                            scaleY = 1.42f,
                            alpha = 0.90f,
                            blend = PixelVfxSpriteBlend.ADDITIVE,
                            recolorStrength = 0.82f,
                            paletteRole = CompositePaletteRole.PRIMARY,
                        ),
                    )
                }
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (isV5Equipped || isVectorCycle) {
                            PixelVfxAssetLibrary.TF_VECTOR_BLAST
                        } else {
                            PixelVfxAssetLibrary.TF_SABER_SLASH
                        },
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.24f,
                        endProgress = 0.82f,
                        scaleX = 1.50f * scale,
                        scaleY = 1.46f * scale,
                        autoAimToTarget = true,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0.68f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (inst.isCrit) PixelVfxAssetLibrary.GD_BIG_HIT else PixelVfxAssetLibrary.GD_IMPACT_WHITE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.42f,
                        endProgress = 0.86f,
                        scaleX = 1.32f * scale,
                        scaleY = 1.32f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.82f,
                        paletteRole = CompositePaletteRole.SECONDARY,
                    ),
                )
            }

            pattern == VfxRenderPattern.DEFENSE_HEX_SHIELD ||
                pattern == VfxRenderPattern.SHIELD_IMPACT_RIPPLE -> {
                moveTag = "chrono_guard"
                useShieldDome = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.TF_CHRONO_SCAN,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.00f,
                        endProgress = 0.88f,
                        scaleX = 1.58f * scale,
                        scaleY = 1.58f * scale,
                        spinSpeedDeg = 120f,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.68f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GA_FORCE_FIELD_DOME,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = 0.06f,
                        endProgress = 0.92f,
                        scaleX = 1.46f * scale,
                        scaleY = 1.46f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0.85f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
            }

            pattern == VfxRenderPattern.VICTORY_CELEBRATION_BURST -> {
                moveTag = "victory"
                useHolyLight = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.TF_CLOCK_STRIKE,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.06f,
                        endProgress = 0.94f,
                        scaleX = 1.72f * scale,
                        scaleY = 1.72f * scale,
                        alpha = 0.88f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.68f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_STAR_EXPLOSION,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.12f,
                        endProgress = 0.96f,
                        scaleX = 1.54f * scale,
                        scaleY = 1.54f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.84f,
                        paletteRole = CompositePaletteRole.SECONDARY,
                    ),
                )
            }

            else -> return null
        }

        return PixelVfxAssetCompositionRecipe(
            recipeId = "recipe_time_force_pink_${modeTag}_${moveTag}_sync",
            formTier = formTier,
            layers = layers,
            hasMysticCastingCircle = false,
            includeSpriteFusionPowerUp = usePowerUp,
            includeSpriteFusionHolyLight = useHolyLight,
            includeSpriteFusionShieldDome = useShieldDome,
            includeSpriteFlashCue = useFlashCue,
        )
    }

    /**
     * Authoritative synchronized composition for Mighty Morphin Green Ranger (`mmpr_green` Base &
     * `suit_mmpr_green_metallic` Metallic Mode). Preserves classic Dragon Power identity with sharp
     * green slashes, mystical emerald energy particles, Dragon Dagger musical sparkles & downward-drifting
     * green sleep particles, and intensified emerald metallic aura — strictly zero tech beams.
     */
    private fun resolveMmprGreenSynchronizedRecipe(
        inst: ActiveVfxInstance,
        isMetallicMode: Boolean,
        formTier: VfxFormTier,
    ): PixelVfxAssetCompositionRecipe? {
        val id = inst.identity
        val pattern = inst.spec.pattern
        val kind = id.vfxKind
        val moveName = "${id.abilityName.orEmpty()} ${inst.spec.id} ${inst.spec.displayName} ${inst.spec.associatedEventOrAbility}".lowercase()
        val isClassicDragonKickFlurry =
            !isMetallicMode &&
                id.unitId == "mmpr_green" &&
                id.suitFormId.isNullOrBlank() &&
                (moveName.contains("dragon kick flurry") || moveName.contains("dragon_kick_flurry")) &&
                (kind == VfxKind.MELEE || kind == VfxKind.PHYSICAL || kind == null)
        val layers = mutableListOf<PixelVfxCompositeLayerSpec>()
        val scale = if (isMetallicMode) 1.16f else 1.0f
        val modeTag = if (isMetallicMode) "metallic" else "base"
        var usePowerUp = isMetallicMode
        var useHolyLight = false
        var useShieldDome = false
        var useFlashCue = false
        val moveTag: String

        // Metallic Mode: intensified behind-unit emerald aura + extra sparkle sheen on every combat action
        if (isMetallicMode) {
            layers.add(
                PixelVfxCompositeLayerSpec(
                    assetKey = PixelVfxAssetLibrary.SF_ENERGY,
                    pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                    anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                    startProgress = 0.00f,
                    endProgress = 0.90f,
                    scaleX = 1.66f,
                    scaleY = 1.66f,
                    alpha = 0.90f,
                    blend = PixelVfxSpriteBlend.ADDITIVE,
                    recolorStrength = 0.92f,
                    paletteRole = CompositePaletteRole.PRIMARY,
                    loopCycles = 1.3f,
                ),
            )
            layers.add(
                PixelVfxCompositeLayerSpec(
                    assetKey = PixelVfxAssetLibrary.SF_SPARKLE,
                    pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                    anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                    startProgress = 0.04f,
                    endProgress = 0.88f,
                    scaleX = 1.44f,
                    scaleY = 1.44f,
                    alpha = 0.86f,
                    blend = PixelVfxSpriteBlend.ADDITIVE,
                    recolorStrength = 0.86f,
                    paletteRole = CompositePaletteRole.PRIMARY,
                ),
            )
        }

        when {
            // 1. METALLIC MODE TRANSFORMATION (Surging Emerald Dragon Power Column)
            kind == VfxKind.MODE_CHANGE || pattern == VfxRenderPattern.POWER_ACTIVATION_PILLAR -> {
                moveTag = "mode_transform"
                usePowerUp = true
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_CIRCLE_RING,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_FEET,
                        startProgress = 0.00f,
                        endProgress = 0.92f,
                        scaleX = 1.88f,
                        scaleY = 0.72f,
                        spinSpeedDeg = 140f,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.90f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SF_POWER_UP,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.06f,
                        endProgress = 0.96f,
                        scaleX = 1.72f,
                        scaleY = 1.82f,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.90f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SF_SPARKLE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.16f,
                        endProgress = 0.98f,
                        scaleX = 1.64f,
                        scaleY = 1.64f,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.82f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
            }

            // 1B. MACHINE DRAGON DAGGER — MECHANIZED FLUTE SONIC SAW (Spinning Brass/Crimson Cog Waves, NO Sleep Leaves)
            (moveName.contains("mechanized flute sonic saw") ||
                (inst.identity.equippedAlternateWeaponId == "weapon_machine_mmpr_green" &&
                    kind == VfxKind.WEAPON_ABILITY)) -> {
                moveTag = "machine_sonic_saw"
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_MUZZLE_BURST,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = 0.04f,
                        endProgress = 0.42f,
                        scaleX = 1.26f * scale,
                        scaleY = 1.26f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.88f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_TWIRL_VORTEX,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.PROJECTILE_TRAVEL,
                        startProgress = 0.12f,
                        endProgress = 0.68f,
                        scaleX = 1.38f * scale,
                        scaleY = 1.38f * scale,
                        spinSpeedDeg = 420f,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.92f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_CIRCLE_RING,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.PROJECTILE_TRAVEL,
                        startProgress = 0.16f,
                        endProgress = 0.72f,
                        scaleX = 1.32f * scale,
                        scaleY = 1.32f * scale,
                        spinSpeedDeg = -320f,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.90f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_SLASH_SCRATCH,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.34f,
                        endProgress = 0.88f,
                        scaleX = 1.46f * scale,
                        scaleY = 1.46f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.90f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.HIT_SPARKS,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.38f,
                        endProgress = 0.92f,
                        scaleX = 1.42f * scale,
                        scaleY = 1.42f * scale,
                        alpha = 0.95f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.88f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
            }

            // 1C. MACHINE DRAGON DAGGER — MECHA-DRAGON ORBITAL BOMBARDMENT (Lock-On Flash + Aerial Missile Detonations)
            (moveName.contains("mecha-dragon orbital bombardment") ||
                moveName.contains("orbital bombardment")) -> {
                moveTag = "mecha_orbital_bombardment"
                usePowerUp = true
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_STAR_GLINT,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = 0.04f,
                        endProgress = 0.44f,
                        scaleX = 1.42f * scale,
                        scaleY = 1.42f * scale,
                        spinSpeedDeg = 210f,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.88f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_MUZZLE_BURST,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.24f,
                        endProgress = 0.72f,
                        scaleX = 1.62f * scale,
                        scaleY = 1.62f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.90f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                        staggerPerTargetFraction = 0.05f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_STAR_EXPLOSION,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.36f,
                        endProgress = 0.96f,
                        scaleX = 1.84f * scale,
                        scaleY = 1.84f * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.92f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                        staggerPerTargetFraction = 0.05f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.HIT_SPARKS,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.42f,
                        endProgress = 0.98f,
                        scaleX = 1.60f * scale,
                        scaleY = 1.60f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.88f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                        staggerPerTargetFraction = 0.05f,
                    ),
                )
            }

            // 2. DRAGON DAGGER MELODY (Musical Sparkles at Dagger + Green Particles Drifting Down Before Sleep Applies)
            (moveName.contains("melody") ||
                (moveName.contains("flute") && !(kind == VfxKind.WEAPON_ABILITY && moveName.contains("ambush"))) ||
                inst.spec.statusGlyph == com.example.combat.vfx.VfxStatusGlyph.SLEEP_Z_MOTES) -> {
                moveTag = "dragon_dagger_melody"
                useHolyLight = isMetallicMode
                // Bright musical sparkles right at the Dragon Dagger mouthpiece
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SF_SPARKLE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = 0.04f,
                        endProgress = 0.72f,
                        scaleX = 1.32f * scale,
                        scaleY = 1.32f * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.88f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                        loopCycles = 1.5f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_STAR_GLINT,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = 0.08f,
                        endProgress = 0.66f,
                        scaleX = 1.18f * scale,
                        scaleY = 1.18f * scale,
                        spinSpeedDeg = 95f,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.82f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                // Mystical harmonic emerald ripple traveling softly (NO tech beam)
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_CIRCLE_RING,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.PROJECTILE_TRAVEL,
                        startProgress = 0.16f,
                        endProgress = 0.68f,
                        scaleX = 1.24f * scale,
                        scaleY = 1.24f * scale,
                        spinSpeedDeg = 135f,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.92f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                // Green mystical particles drifting downward over target before Sleep status settles
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SF_FALLING_LEAVES,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.32f,
                        endProgress = 0.98f,
                        scaleX = 1.48f * scale,
                        scaleY = 1.58f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.94f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                        verticalOffsetFraction = -0.14f,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SF_FIREFLIES,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.36f,
                        endProgress = 0.98f,
                        scaleX = 1.38f * scale,
                        scaleY = 1.44f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.92f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
            }

            // 3. EMERALD DRAGON RESONANCE / ULTIMATE / GRID POWER (Mystical Dragon Surge + Sharp Slashes, NO Tech Beams)
            kind == VfxKind.ULTIMATE || kind == VfxKind.GRID_POWER ||
                pattern == VfxRenderPattern.ULTIMATE_FINISHER_NOVA ||
                pattern == VfxRenderPattern.GRID_POWER_SURGE ||
                pattern == VfxRenderPattern.ENERGY_BEAM_CANNON -> {
                moveTag = "emerald_dragon_resonance"
                usePowerUp = true
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_MAGIC_SIGIL,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_FEET,
                        startProgress = 0.00f,
                        endProgress = 0.62f,
                        scaleX = 1.92f * scale,
                        scaleY = 0.72f * scale,
                        spinSpeedDeg = 145f,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.88f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_TWIRL_VORTEX,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = 0.06f,
                        endProgress = 0.56f,
                        scaleX = 1.38f * scale,
                        scaleY = 1.38f * scale,
                        spinSpeedDeg = 220f,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.92f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SWORD_SLASH,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.34f,
                        endProgress = 0.86f,
                        scaleX = 1.78f * scale,
                        scaleY = 1.74f * scale,
                        alpha = 0.98f,
                        recolorStrength = 0.92f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_STAR_EXPLOSION,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.46f,
                        endProgress = 0.98f,
                        scaleX = 1.66f * scale,
                        scaleY = 1.66f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.90f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SF_SPARKLE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.48f,
                        endProgress = 0.98f,
                        scaleX = 1.54f * scale,
                        scaleY = 1.54f * scale,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.86f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
            }

            // 3B. CLASSIC MMPR GREEN — DRAGON KICK FLURRY (Dedicated Unarmed Martial-Impact Composition)
            // Strictly unarmed: foot-impact burst + ground shockwave + kinetic sparks + emerald/gold Dragon motes.
            // Zero sword/dagger slashes, zero weapon-tip sparkle, zero slash scratches, zero tech beams.
            isClassicDragonKickFlurry -> {
                moveTag = "dragon_kick_flurry"
                useFlashCue = true
                // Ground-directed shockwave ring at target feet synced to kick contact
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_CIRCLE_RING,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.TARGET_FEET,
                        startProgress = 0.24f,
                        endProgress = 0.78f,
                        scaleX = 1.46f,
                        scaleY = 0.56f,
                        alpha = 0.90f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.90f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                // Sharp unarmed martial foot-impact burst at target center
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GA_ANIME_IMPACT,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.28f,
                        endProgress = 0.74f,
                        scaleX = 1.44f,
                        scaleY = 1.44f,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.92f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                // Compact kinetic hit-sparks burst (gold Dragon Shield accent)
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.HIT_SPARKS,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.30f,
                        endProgress = 0.80f,
                        scaleX = 1.32f,
                        scaleY = 1.32f,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.86f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                // Subtle emerald Dragon energy motes dissipating after impact
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SF_FIREFLIES,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.34f,
                        endProgress = 0.90f,
                        scaleX = 1.26f,
                        scaleY = 1.26f,
                        alpha = 0.88f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.92f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
            }

            // 4. CLASSIC DRAGON SLASHES & MARTIAL COMBOS (Sharp Green Slashes + Mystical Energy Particles)
            pattern == VfxRenderPattern.SWORD_ARC_SLASH ||
                pattern == VfxRenderPattern.DAGGER_CROSS_FLURRY ||
                pattern == VfxRenderPattern.MELEE_IMPACT_BURST ||
                pattern == VfxRenderPattern.ENERGY_BLAST_BOLT ||
                pattern == VfxRenderPattern.ENERGY_WAVE_SWEEP ||
                kind == VfxKind.MELEE || kind == VfxKind.PHYSICAL || kind == VfxKind.WEAPON_ABILITY -> {
                moveTag = "dragon_slash"
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SF_SPARKLE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = 0.04f,
                        endProgress = 0.44f,
                        scaleX = 1.12f * scale,
                        scaleY = 1.12f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.90f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (pattern == VfxRenderPattern.DAGGER_CROSS_FLURRY || kind == VfxKind.WEAPON_ABILITY) {
                            PixelVfxAssetLibrary.DAGGER_FLURRY
                        } else {
                            PixelVfxAssetLibrary.SWORD_SLASH
                        },
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.16f,
                        endProgress = 0.82f,
                        scaleX = 1.58f * scale,
                        scaleY = 1.52f * scale,
                        alpha = 0.98f,
                        recolorStrength = 0.92f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_SLASH_SCRATCH,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.34f,
                        endProgress = 0.90f,
                        scaleX = 1.32f * scale,
                        scaleY = 1.32f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.88f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                        staggerPerTargetFraction = 0.04f,
                    ),
                )
            }

            // 5. DRAGON SHIELD GUARD BLOCK
            pattern == VfxRenderPattern.DEFENSE_HEX_SHIELD ||
                pattern == VfxRenderPattern.SHIELD_IMPACT_RIPPLE -> {
                moveTag = "dragon_shield_block"
                useShieldDome = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SHIELD_DOME,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.04f,
                        endProgress = 0.92f,
                        scaleX = 1.48f * scale,
                        scaleY = 1.48f * scale,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.90f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
            }

            // 6. VICTORY FLOURISH
            pattern == VfxRenderPattern.VICTORY_CELEBRATION_BURST -> {
                moveTag = "victory"
                useHolyLight = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SF_SPARKLE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.06f,
                        endProgress = 0.96f,
                        scaleX = 1.62f * scale,
                        scaleY = 1.68f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.88f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.VICTORY_BURST,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.14f,
                        endProgress = 0.96f,
                        scaleX = 1.48f * scale,
                        scaleY = 1.48f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.84f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
            }

            else -> return null
        }

        return PixelVfxAssetCompositionRecipe(
            recipeId = "recipe_mmpr_green_${modeTag}_${moveTag}_sync",
            formTier = formTier,
            layers = layers,
            hasMysticCastingCircle = false,
            includeSpriteFusionPowerUp = usePowerUp,
            includeSpriteFusionHolyLight = useHolyLight,
            includeSpriteFusionShieldDome = useShieldDome,
            includeSpriteFlashCue = useFlashCue,
        )
    }

    /**
     * Authoritative synchronized Pixel VFX composition strictly for Dragonzord (`zord_dragonzord` ONLY).
     * Features physical Finger Missile Barrage (fingertip muzzle flashes + missiles + distinct impact explosions),
     * concentrated emerald orbs & short powerful bursts (NO long laser beams), and heavy emerald tail/drill impacts.
     * All other Zords remain untouched.
     */
    private fun resolveDragonzordSynchronizedRecipe(
        inst: ActiveVfxInstance,
        formTier: VfxFormTier,
    ): PixelVfxAssetCompositionRecipe? {
        val pattern = inst.spec.pattern
        val moveName = "${inst.spec.id} ${inst.spec.displayName} ${inst.spec.associatedEventOrAbility}".lowercase()
        val layers = mutableListOf<PixelVfxCompositeLayerSpec>()
        val scale = 1.14f
        var useFlashCue = false
        val moveTag: String

        when {
            // 1. FINGER MISSILE BARRAGE (Firing Directly From Fingers + Physical Missiles + Distinct Impact Explosions)
            pattern == VfxRenderPattern.ZORD_MISSILE_SALVO || moveName.contains("missile") -> {
                moveTag = "finger_missiles"
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_MUZZLE_BURST,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = 0.04f,
                        endProgress = 0.44f,
                        scaleX = 1.32f * scale,
                        scaleY = 1.32f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.78f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.MISSILE_BARRAGE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.PROJECTILE_TRAVEL,
                        startProgress = 0.08f,
                        endProgress = 0.66f,
                        scaleX = 1.42f * scale,
                        scaleY = 1.28f * scale,
                        autoAimToTarget = true,
                        alpha = 0.98f,
                        recolorStrength = 0.62f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                        staggerPerTargetFraction = 0.05f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_EXPLOSION,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.46f,
                        endProgress = 0.96f,
                        scaleX = 1.62f * scale,
                        scaleY = 1.62f * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                        staggerPerTargetFraction = 0.06f,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.ZORD_EXPLOSION,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.54f,
                        endProgress = 0.98f,
                        scaleX = 1.54f * scale,
                        scaleY = 1.54f * scale,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.64f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                        staggerPerTargetFraction = 0.06f,
                    ),
                )
            }

            // 2. CONCENTRATED EMERALD ORB ENERGY BURST (Short Powerful Bursts, Strictly NO Long Laser Beams)
            pattern == VfxRenderPattern.ZORD_MECHANICAL_CANNON ||
                pattern == VfxRenderPattern.MEGAZORD_FINISHER_BEAM ||
                moveName.contains("overdrive") || moveName.contains("orb") || moveName.contains("roar") -> {
                moveTag = "emerald_orb_burst"
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_CHARGE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = 0.02f,
                        endProgress = 0.48f,
                        scaleX = 1.48f * scale,
                        scaleY = 1.48f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.92f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.AL_CIRCLE_RING,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_WEAPON_TIP,
                        startProgress = 0.08f,
                        endProgress = 0.52f,
                        scaleX = 1.36f * scale,
                        scaleY = 1.36f * scale,
                        spinSpeedDeg = 180f,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.86f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.ENERGY_BOLT,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.PROJECTILE_TRAVEL,
                        startProgress = 0.24f,
                        endProgress = 0.72f,
                        scaleX = 1.56f * scale,
                        scaleY = 1.44f * scale,
                        autoAimToTarget = true,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.92f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_STAR_EXPLOSION,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.46f,
                        endProgress = 0.98f,
                        scaleX = 1.82f * scale,
                        scaleY = 1.82f * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.90f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                        staggerPerTargetFraction = 0.05f,
                    ),
                )
            }

            // 3. HEAVY TAIL SWEEP & DRILL TAIL ATTACKS
            pattern == VfxRenderPattern.GROUND_DUST_SLAM ||
                pattern == VfxRenderPattern.BLUNT_CRUSH_WAVE ||
                pattern == VfxRenderPattern.MEGAZORD_COLOSSAL_SLASH -> {
                val isDrill = moveName.contains("drill")
                moveTag = if (isDrill) "drill_tail" else "tail_sweep"
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.EARTH_SEISMIC,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.TARGET_FEET,
                        startProgress = 0.28f,
                        endProgress = 0.94f,
                        scaleX = 1.86f * scale,
                        scaleY = 0.80f * scale,
                        alpha = 0.94f,
                        recolorStrength = 0.78f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (isDrill) PixelVfxAssetLibrary.AL_TWIRL_VORTEX else PixelVfxAssetLibrary.HEAVY_CLEAVE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.16f,
                        endProgress = 0.84f,
                        scaleX = 1.78f * scale,
                        scaleY = 1.66f * scale,
                        spinSpeedDeg = if (isDrill) 280f else 0f,
                        alpha = 0.98f,
                        blend = if (isDrill) PixelVfxSpriteBlend.ADDITIVE else PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0.88f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_BIG_HIT,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.40f,
                        endProgress = 0.94f,
                        scaleX = 1.62f * scale,
                        scaleY = 1.62f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0f,
                        paletteRole = CompositePaletteRole.ORIGINAL_UNGRADED,
                    ),
                )
            }

            else -> return null
        }

        return PixelVfxAssetCompositionRecipe(
            recipeId = "recipe_zord_dragonzord_${moveTag}_sync",
            formTier = formTier,
            layers = layers,
            hasMysticCastingCircle = false,
            includeSpriteFusionPowerUp = false,
            includeSpriteFusionHolyLight = false,
            includeSpriteFusionShieldDome = false,
            includeSpriteFlashCue = useFlashCue,
        )
    }

    private fun resolveBlackTigerSynchronizedRecipe(
        inst: ActiveVfxInstance,
        isWarriorMode: Boolean,
        formTier: VfxFormTier,
    ): PixelVfxAssetCompositionRecipe? {
        val pattern = inst.spec.pattern
        val moveName = "${inst.identity.abilityName.orEmpty()} ${inst.spec.id} ${inst.spec.displayName}".lowercase()
        val layers = mutableListOf<PixelVfxCompositeLayerSpec>()
        val scale = 1.24f
        var useFlashCue = false
        var useShieldDome = false
        val moveTag: String

        when {
            pattern == VfxRenderPattern.DEFENSE_HEX_SHIELD ||
                moveName.contains("aegis") || moveName.contains("ward") || moveName.contains("guard") -> {
                moveTag = if (isWarriorMode) "dark_saba_ward" else "nightstalker_aegis"
                useShieldDome = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SF_BLACK_HOLE,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.00f,
                        endProgress = 0.92f,
                        scaleX = 1.72f * scale,
                        scaleY = 1.72f * scale,
                        spinSpeedDeg = -140f,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0.55f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GA_FORCE_FIELD_DOME,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.08f,
                        endProgress = 0.96f,
                        scaleX = 1.68f * scale,
                        scaleY = 1.68f * scale,
                        alpha = 0.88f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.78f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
            }

            pattern == VfxRenderPattern.MEGAZORD_FINISHER_BEAM ||
                moveName.contains("cataclysm") || moveName.contains("oblivion") || moveName.contains("finisher") -> {
                moveTag = if (isWarriorMode) "shadow_cataclysm" else "oblivion_roar"
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SF_BLACK_HOLE,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.00f,
                        endProgress = 0.58f,
                        scaleX = 2.05f * scale,
                        scaleY = 2.05f * scale,
                        spinSpeedDeg = -180f,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ALPHA,
                        recolorStrength = 0.45f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (isWarriorMode) PixelVfxAssetLibrary.GA_GREATSWORD_SWEEP else PixelVfxAssetLibrary.SF_LIGHTNING,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.BEAM_SPAN,
                        startProgress = 0.16f,
                        endProgress = 0.80f,
                        scaleX = 2.15f * scale,
                        scaleY = 1.85f * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.86f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_VORTEX,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.30f,
                        endProgress = 0.94f,
                        scaleX = 1.92f * scale,
                        scaleY = 1.92f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.72f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_EXPLOSION,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.42f,
                        endProgress = 1.00f,
                        scaleX = 2.08f * scale,
                        scaleY = 2.08f * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.68f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
            }

            pattern == VfxRenderPattern.ENERGY_BEAM_CANNON ||
                pattern == VfxRenderPattern.BLASTER_BARRAGE ||
                moveName.contains("rocket") || moveName.contains("barrage") || moveName.contains("orb") || moveName.contains("salvo") -> {
                moveTag = if (isWarriorMode) "abyssal_orb_barrage" else "eclipse_rocket_salvo"
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_CHARGE,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.00f,
                        endProgress = 0.36f,
                        scaleX = 1.52f * scale,
                        scaleY = 1.52f * scale,
                        alpha = 0.92f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.84f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (isWarriorMode) PixelVfxAssetLibrary.GD_FIRE_RING else PixelVfxAssetLibrary.MISSILE_BARRAGE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.PROJECTILE_TRAVEL,
                        startProgress = 0.14f,
                        endProgress = 0.68f,
                        scaleX = 1.78f * scale,
                        scaleY = 1.58f * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.78f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_ELECTRIC_RING,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.44f,
                        endProgress = 0.96f,
                        scaleX = 1.72f * scale,
                        scaleY = 1.72f * scale,
                        alpha = 0.95f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.76f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
            }

            else -> {
                moveTag = if (isWarriorMode) "black_saba_cleave" else "obsidian_fang_ambush"
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (isWarriorMode) PixelVfxAssetLibrary.GA_GREATSWORD_SWEEP else PixelVfxAssetLibrary.GA_BEAST_CLAW,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.08f,
                        endProgress = 0.76f,
                        scaleX = 1.86f * scale,
                        scaleY = 1.74f * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.84f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_BLOOD_IMPACT,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.30f,
                        endProgress = 0.94f,
                        scaleX = 1.62f * scale,
                        scaleY = 1.62f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.65f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
            }
        }

        return PixelVfxAssetCompositionRecipe(
            recipeId = "recipe_zord_black_tiger_${moveTag}_sync",
            formTier = formTier,
            layers = layers,
            hasMysticCastingCircle = false,
            includeSpriteFusionPowerUp = false,
            includeSpriteFusionHolyLight = false,
            includeSpriteFusionShieldDome = useShieldDome,
            includeSpriteFlashCue = useFlashCue,
        )
    }

    private fun resolveWhiteTigerSynchronizedRecipe(
        inst: ActiveVfxInstance,
        isWarriorMode: Boolean,
        formTier: VfxFormTier,
    ): PixelVfxAssetCompositionRecipe? {
        val pattern = inst.spec.pattern
        val moveName = "${inst.identity.abilityName.orEmpty()} ${inst.spec.id} ${inst.spec.displayName}".lowercase()
        val layers = mutableListOf<PixelVfxCompositeLayerSpec>()
        val scale = 1.22f
        var useFlashCue = false
        var useHolyLight = false
        var useShieldDome = false
        val moveTag: String

        when {
            pattern == VfxRenderPattern.DEFENSE_HEX_SHIELD ||
                moveName.contains("guard") || moveName.contains("parry") -> {
                moveTag = if (isWarriorMode) "saba_crest_parry" else "white_light_guard"
                useShieldDome = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SF_HOLY_LIGHT,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.00f,
                        endProgress = 0.92f,
                        scaleX = 1.66f * scale,
                        scaleY = 1.66f * scale,
                        alpha = 0.94f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.72f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GA_FORCE_FIELD_DOME,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.08f,
                        endProgress = 0.96f,
                        scaleX = 1.62f * scale,
                        scaleY = 1.62f * scale,
                        alpha = 0.88f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.78f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
            }

            pattern == VfxRenderPattern.MEGAZORD_FINISHER_BEAM ||
                moveName.contains("nova") || moveName.contains("barrage") || moveName.contains("finisher") -> {
                moveTag = if (isWarriorMode) "phoenix_tiger_nova" else "white_thunder_roar"
                useFlashCue = true
                useHolyLight = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.SF_HOLY_LIGHT,
                        pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                        anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                        startProgress = 0.00f,
                        endProgress = 0.56f,
                        scaleX = 1.95f * scale,
                        scaleY = 1.95f * scale,
                        alpha = 0.95f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.65f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (isWarriorMode) PixelVfxAssetLibrary.GA_GREATSWORD_SWEEP else PixelVfxAssetLibrary.SF_LIGHTNING,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.BEAM_SPAN,
                        startProgress = 0.16f,
                        endProgress = 0.82f,
                        scaleX = 2.08f * scale,
                        scaleY = 1.80f * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.80f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_STAR_EXPLOSION,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.40f,
                        endProgress = 1.00f,
                        scaleX = 2.04f * scale,
                        scaleY = 2.04f * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.62f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
            }

            pattern == VfxRenderPattern.ENERGY_BEAM_CANNON ||
                pattern == VfxRenderPattern.BLASTER_BARRAGE ||
                moveName.contains("fireball") || moveName.contains("cannon") || moveName.contains("sonic") -> {
                moveTag = if (isWarriorMode) "chest_fireball_cannon" else "sonic_roar_cannon"
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (isWarriorMode) PixelVfxAssetLibrary.GD_FIRE_RING else PixelVfxAssetLibrary.ZORD_CANNON,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.PROJECTILE_TRAVEL,
                        startProgress = 0.12f,
                        endProgress = 0.72f,
                        scaleX = 1.76f * scale,
                        scaleY = 1.62f * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.70f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_EXPLOSION,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.44f,
                        endProgress = 0.96f,
                        scaleX = 1.74f * scale,
                        scaleY = 1.74f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.64f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
            }

            else -> {
                moveTag = if (isWarriorMode) "golden_tiger_sword" else "white_tiger_pounce"
                useFlashCue = true
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = if (isWarriorMode) PixelVfxAssetLibrary.GA_GREATSWORD_SWEEP else PixelVfxAssetLibrary.GA_BEAST_CLAW,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.08f,
                        endProgress = 0.78f,
                        scaleX = 1.82f * scale,
                        scaleY = 1.72f * scale,
                        alpha = 0.98f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.78f,
                        paletteRole = CompositePaletteRole.GOLD_ACCENT,
                    ),
                )
                layers.add(
                    PixelVfxCompositeLayerSpec(
                        assetKey = PixelVfxAssetLibrary.GD_IMPACT_WHITE,
                        pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                        anchorMode = CompositeAnchorMode.TARGET_CENTER,
                        startProgress = 0.30f,
                        endProgress = 0.92f,
                        scaleX = 1.60f * scale,
                        scaleY = 1.60f * scale,
                        alpha = 0.96f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        recolorStrength = 0.40f,
                        paletteRole = CompositePaletteRole.PRIMARY,
                    ),
                )
            }
        }

        return PixelVfxAssetCompositionRecipe(
            recipeId = "recipe_zord_white_tiger_${moveTag}_sync",
            formTier = formTier,
            layers = layers,
            hasMysticCastingCircle = false,
            includeSpriteFusionPowerUp = false,
            includeSpriteFusionHolyLight = useHolyLight,
            includeSpriteFusionShieldDome = useShieldDome,
            includeSpriteFlashCue = useFlashCue,
        )
    }

    /**
     * Strictly separates elemental affinity from Ranger suit color:
     * only returns an elemental VFX sheet when [element] explicitly carries that element.
     * Non-elemental moves (`VfxElementType.NONE`) resolve to neutral Morphin Grid energy (`GRID_SURGE`)
     * rather than inferring fire from red suits or water/ice from blue suits.
     */
    internal fun elementAssetKeyFor(
        element: VfxElementType,
        @Suppress("UNUSED_PARAMETER") season: RangerSeason?,
        @Suppress("UNUSED_PARAMETER") unitId: String,
    ): String = when (element) {
        VfxElementType.FIRE -> PixelVfxAssetLibrary.GD_FIRE_RING
        VfxElementType.LIGHTNING -> PixelVfxAssetLibrary.GD_ELECTRIC_RING
        VfxElementType.ICE -> PixelVfxAssetLibrary.ICE_SHATTER
        VfxElementType.WATER -> PixelVfxAssetLibrary.GD_WAVY_BLUE
        VfxElementType.WIND -> PixelVfxAssetLibrary.AL_TWIRL_VORTEX
        VfxElementType.EARTH -> PixelVfxAssetLibrary.GA_EARTH_SPIKES
        VfxElementType.LIGHT -> PixelVfxAssetLibrary.AL_FLARE_LIGHT
        VfxElementType.DARKNESS -> PixelVfxAssetLibrary.GD_WAVY_PURPLE
        VfxElementType.POISON -> PixelVfxAssetLibrary.POISON_MIASMA
        VfxElementType.CORROSIVE -> PixelVfxAssetLibrary.CORROSIVE_ACID
        VfxElementType.NONE -> PixelVfxAssetLibrary.AL_CIRCLE_RING
    }

    /**
     * Authoritative All-Villain VFX Choreography using EXCLUSIVELY the 22 new `vfx_villain_*_16f` sheets.
     * Matches both individual villain identity (`enemyCodexKey` + `unitId`) AND specific attack / Zord move
     * (`abilityName`) so every villain's strikes, beams, projectiles, and phase transitions express canon lore.
     */
    private fun resolveVillainLoreRecipe(
        inst: ActiveVfxInstance,
        resolvedIdentity: ResolvedVfxVisualIdentity,
        formTier: VfxFormTier,
    ): PixelVfxAssetCompositionRecipe {
        val id = inst.identity
        val pattern = inst.spec.pattern
        val keyLower = id.enemyCodexKey?.trim()?.lowercase().orEmpty()
        val unitLower = id.unitId.trim().lowercase()
        val combinedWho = "$keyLower $unitLower"
        val moveLower = id.abilityName?.trim()?.lowercase().orEmpty()
        val scaleBoost = (resolvedIdentity.scaleMultiplier * formTier.scaleBoost).coerceIn(0.88f, 1.56f)
        val layers = mutableListOf<PixelVfxCompositeLayerSpec>()

        fun addLayer(
            assetKey: String,
            pass: CompositeLayerPass = CompositeLayerPass.FOREGROUND_IN_FRONT,
            anchorMode: CompositeAnchorMode = CompositeAnchorMode.TARGET_CENTER,
            startProgress: Float = 0.14f,
            endProgress: Float = 0.88f,
            scaleX: Float = 1.48f,
            scaleY: Float = 1.48f,
            spinSpeedDeg: Float = 0f,
            autoAimToTarget: Boolean = false,
            alpha: Float = 0.96f,
            blend: PixelVfxSpriteBlend = PixelVfxSpriteBlend.ALPHA,
            recolorStrength: Float = 0.14f,
            paletteRole: CompositePaletteRole = CompositePaletteRole.PRIMARY,
        ) {
            layers.add(
                PixelVfxCompositeLayerSpec(
                    assetKey = assetKey,
                    pass = pass,
                    anchorMode = anchorMode,
                    startProgress = startProgress,
                    endProgress = endProgress,
                    scaleX = scaleX * scaleBoost,
                    scaleY = scaleY * scaleBoost,
                    spinSpeedDeg = spinSpeedDeg,
                    autoAimToTarget = autoAimToTarget,
                    alpha = alpha,
                    blend = blend,
                    recolorStrength = recolorStrength,
                    paletteRole = paletteRole,
                    staggerPerTargetFraction = 0.04f,
                ),
            )
        }

        // Helper mapping canonical primary signature villain sheet for aura / boss escalation
        fun primarySheetForVillain(): String = when {
            "putty_patroller" in combinedWho || ("putty" in combinedWho && "zputty" !in combinedWho && "z-putty" !in combinedWho) ->
                PixelVfxAssetLibrary.VILLAIN_PUTTY_CLAY
            "zputty" in combinedWho || "z-putty" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_ZEDD_ZSTAFF
            "tenga" in combinedWho || "tengu" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_TENGA_FEATHER
            "eye_guy" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_EYE_OPTIC
            "snizzard" in combinedWho || "tyrannodrone" in combinedWho || "mesogog" in combinedWho ||
                "darkonda" in combinedWho || "trakeena" in combinedWho || "stingwinger" in combinedWho || "villamax" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_SERPENT_VENOM
            "goldar" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_GOLDAR_SABER
            "serpentera" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_SERPENTERA_MAW
            "lord_zedd" in combinedWho || "zedd" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_ZEDD_ZSTAFF
            "pirantis" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_SONIC_FLUTE
            "saliguana" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_SALIGUANA_FLAME
            "scorpina" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_SCORPINA_BOOMERANG
            "morgana" in combinedWho || "astronema" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_MORGANA_RIBBON
            "gruumm" in combinedWho || "grumm" in combinedWho || "omni" in combinedWho || "cyclopsis" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_GRUUMM_SCEPTER
            "krybot" in combinedWho || "quantron" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_TROOBIAN_LASER
            "finster" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_ALCHEMICAL_VOID
            "psycho" in combinedWho || "sentry" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_PSYCHO_FRENZY
            "slayer" in combinedWho || "archerina" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_DARK_BOW
            "drakkon" in combinedWho || "zeltrax" in combinedWho || "ecliptor" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_SHATTERED_GRID
            "koragg" in combinedWho || "necrolai" in combinedWho || "morticon" in combinedWho || "styxoid" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_MYSTIC_UNDERWORLD
            "dai_shi" in combinedWho || "daishi" in combinedWho || "camille" in combinedWho || "rinshi" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_PHANTOM_SHOGUN
            "mondo" in combinedWho || "machina" in combinedWho || "gasket" in combinedWho || "sprocket" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_ROYAL_MACHINE
            "cog" in combinedWho || "klank" in combinedWho || "orbus" in combinedWho || "overseer" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_MACHINE_COGWORK
            "vile" in combinedWho || "rito" in combinedWho || "malakor" in combinedWho || "vexor" in combinedWho || "rift" in combinedWho ->
                PixelVfxAssetLibrary.VILLAIN_RIFT_SINGULARITY
            else -> when (id.enemyFaction) {
                com.example.model.EnemyFaction.RITAS_ARMADA -> PixelVfxAssetLibrary.VILLAIN_GOLDAR_SABER
                com.example.model.EnemyFaction.ZEDDS_EMPIRE -> PixelVfxAssetLibrary.VILLAIN_ZEDD_ZSTAFF
                com.example.model.EnemyFaction.MESOGOG_LAB -> PixelVfxAssetLibrary.VILLAIN_SERPENT_VENOM
                com.example.model.EnemyFaction.TROOBIAN_ARMADA -> PixelVfxAssetLibrary.VILLAIN_TROOBIAN_LASER
                com.example.model.EnemyFaction.DRAKKON_REGIME -> PixelVfxAssetLibrary.VILLAIN_SHATTERED_GRID
                com.example.model.EnemyFaction.MACHINE_EMPIRE -> PixelVfxAssetLibrary.VILLAIN_MACHINE_COGWORK
                com.example.model.EnemyFaction.GRID_ANOMALIES -> PixelVfxAssetLibrary.VILLAIN_RIFT_SINGULARITY
                null -> PixelVfxAssetLibrary.VILLAIN_RIFT_SINGULARITY
            }
        }

        val villainTag: String
        val moveTag: String

        if (pattern == VfxRenderPattern.BOSS_PHASE_AURA) {
            villainTag = primarySheetForVillain().removePrefix("vfx_villain_").removeSuffix("_16f")
            moveTag = "boss_phase_shift"
            val primarySheet = primarySheetForVillain()
            val accentSheet = when (id.enemyFaction) {
                com.example.model.EnemyFaction.MACHINE_EMPIRE -> PixelVfxAssetLibrary.VILLAIN_MACHINE_COGWORK
                com.example.model.EnemyFaction.TROOBIAN_ARMADA -> PixelVfxAssetLibrary.VILLAIN_TROOBIAN_LASER
                com.example.model.EnemyFaction.MESOGOG_LAB -> PixelVfxAssetLibrary.VILLAIN_ALCHEMICAL_VOID
                else -> PixelVfxAssetLibrary.VILLAIN_RIFT_SINGULARITY
            }
            addLayer(
                assetKey = accentSheet,
                pass = CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                startProgress = 0.00f,
                endProgress = 0.96f,
                scaleX = 1.92f,
                scaleY = 1.92f,
                spinSpeedDeg = -110f,
                alpha = 0.90f,
                blend = PixelVfxSpriteBlend.ADDITIVE,
                recolorStrength = 0.25f,
            )
            addLayer(
                assetKey = primarySheet,
                pass = CompositeLayerPass.FOREGROUND_IN_FRONT,
                anchorMode = CompositeAnchorMode.CASTER_ORIGIN,
                startProgress = 0.20f,
                endProgress = 0.96f,
                scaleX = 1.68f,
                scaleY = 1.68f,
                alpha = 0.96f,
                blend = PixelVfxSpriteBlend.ADDITIVE,
                recolorStrength = 0.10f,
            )
        } else {
            when {
                // === RITA'S LUNAR ARMADA ===
                "putty_patroller" in combinedWho || ("putty" in combinedWho && "zputty" !in combinedWho && "z-putty" !in combinedWho) -> {
                    villainTag = "putty_patroller"
                    if ("rush" in moveLower || "swarm" in moveLower) {
                        moveTag = "swarm_rush"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_PUTTY_CLAY, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.PROJECTILE_TRAVEL, 0.06f, 0.56f, 1.15f, 1.15f, autoAimToTarget = true, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_PUTTY_CLAY, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.44f, 0.94f, 1.54f, 1.54f, recolorStrength = 0f)
                    } else {
                        moveTag = "clay_flurry"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_PUTTY_CLAY, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.14f, 0.88f, 1.56f, 1.56f, recolorStrength = 0f)
                    }
                }

                "tenga" in combinedWho || "tengu" in combinedWho -> {
                    villainTag = "tenga_warrior"
                    if ("buffet" in moveLower || "disrupt" in moveLower) {
                        moveTag = "wing_buffet"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_TENGA_FEATHER, CompositeLayerPass.BACKGROUND_BEHIND_UNIT, CompositeAnchorMode.CASTER_ORIGIN, 0.04f, 0.48f, 1.45f, 1.45f, spinSpeedDeg = 120f, recolorStrength = 0.10f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_TENGA_FEATHER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.24f, 0.92f, 1.58f, 1.58f, recolorStrength = 0f)
                    } else {
                        moveTag = "diving_talon"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_TENGA_FEATHER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.PROJECTILE_TRAVEL, 0.06f, 0.52f, 1.18f, 1.18f, autoAimToTarget = true, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_TENGA_FEATHER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.42f, 0.92f, 1.56f, 1.56f, recolorStrength = 0f)
                    }
                }

                "eye_guy" in combinedWho -> {
                    villainTag = "eye_guy"
                    if ("siphon" in moveLower || "drain" in moveLower) {
                        moveTag = "pylon_siphon"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_EYE_OPTIC, CompositeLayerPass.BACKGROUND_BEHIND_UNIT, CompositeAnchorMode.TARGET_CENTER, 0.10f, 0.72f, 1.48f, 1.48f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_ALCHEMICAL_VOID, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.PROJECTILE_TRAVEL, 0.18f, 0.86f, 1.12f, 1.12f, recolorStrength = 0.28f, paletteRole = CompositePaletteRole.GOLD_ACCENT)
                    } else {
                        moveTag = "optic_beam"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_EYE_OPTIC, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.CASTER_ORIGIN, 0.02f, 0.42f, 1.32f, 1.32f, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_EYE_OPTIC, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.BEAM_SPAN, 0.20f, 0.88f, 1.0f, 1.34f, autoAimToTarget = true, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                    }
                }

                "snizzard" in combinedWho -> {
                    villainTag = "snizzard"
                    if ("arrow" in moveLower || "volley" in moveLower) {
                        moveTag = "serpent_arrow"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SERPENT_VENOM, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.PROJECTILE_TRAVEL, 0.06f, 0.56f, 1.24f, 1.24f, autoAimToTarget = true, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SERPENT_VENOM, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.46f, 0.94f, 1.56f, 1.56f, recolorStrength = 0f)
                    } else {
                        moveTag = "venomous_lash"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SERPENT_VENOM, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.16f, 0.90f, 1.62f, 1.62f, recolorStrength = 0f)
                    }
                }

                "goldar" in combinedWho -> {
                    villainTag = "goldar"
                    if ("spire" in moveLower || "tremor" in moveLower || "wing" in moveLower) {
                        moveTag = "wing_suppression"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_GOLDAR_SABER, CompositeLayerPass.BACKGROUND_BEHIND_UNIT, CompositeAnchorMode.CASTER_ORIGIN, 0.02f, 0.52f, 1.64f, 1.64f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_GOLDAR_SABER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.24f, 0.94f, 1.72f, 1.72f, recolorStrength = 0f)
                    } else {
                        moveTag = "golden_saber"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_GOLDAR_SABER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.14f, 0.90f, 1.68f, 1.68f, recolorStrength = 0f)
                    }
                }

                // === LORD ZEDD'S EMPIRE ===
                "zputty" in combinedWho || "z-putty" in combinedWho -> {
                    villainTag = "zputty"
                    moveTag = if ("phalanx" in moveLower) "z_phalanx" else "z_crest_charge"
                    addLayer(PixelVfxAssetLibrary.VILLAIN_ZEDD_ZSTAFF, CompositeLayerPass.BACKGROUND_BEHIND_UNIT, CompositeAnchorMode.CASTER_ORIGIN, 0.02f, 0.48f, 1.32f, 1.32f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                    addLayer(PixelVfxAssetLibrary.VILLAIN_PUTTY_CLAY, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.22f, 0.90f, 1.54f, 1.54f, recolorStrength = 0.28f, paletteRole = CompositePaletteRole.SECONDARY)
                }

                "pirantis" in combinedWho -> {
                    villainTag = "pirantishead"
                    if ("whip" in moveLower || "aquatic" in moveLower) {
                        moveTag = "aquatic_whip"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_MORGANA_RIBBON, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.16f, 0.86f, 1.52f, 1.52f, recolorStrength = 0.72f, paletteRole = CompositePaletteRole.PRIMARY)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SONIC_FLUTE, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.34f, 0.94f, 1.48f, 1.48f, recolorStrength = 0f)
                    } else {
                        moveTag = "sonic_flute_jam"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SONIC_FLUTE, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.CASTER_WEAPON_TIP, 0.04f, 0.48f, 1.32f, 1.32f, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SONIC_FLUTE, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.PROJECTILE_TRAVEL, 0.18f, 0.76f, 1.38f, 1.38f, autoAimToTarget = true, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SONIC_FLUTE, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.50f, 0.96f, 1.58f, 1.58f, recolorStrength = 0f)
                    }
                }

                "saliguana" in combinedWho -> {
                    villainTag = "saliguana"
                    if ("tail" in moveLower || "lash" in moveLower) {
                        moveTag = "incendiary_tail"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_GOLDAR_SABER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.12f, 0.72f, 1.48f, 1.48f, recolorStrength = 0.55f, paletteRole = CompositePaletteRole.PRIMARY)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SALIGUANA_FLAME, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.28f, 0.94f, 1.62f, 1.62f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                    } else {
                        moveTag = "flame_breath"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SALIGUANA_FLAME, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.BEAM_SPAN, 0.16f, 0.84f, 1.0f, 1.42f, autoAimToTarget = true, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SALIGUANA_FLAME, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.42f, 0.96f, 1.66f, 1.66f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                    }
                }

                "scorpina" in combinedWho -> {
                    villainTag = "scorpina"
                    if ("venom" in moveLower || "lockdown" in moveLower) {
                        moveTag = "venomous_lockdown"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SCORPINA_BOOMERANG, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.14f, 0.78f, 1.56f, 1.56f, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SERPENT_VENOM, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.36f, 0.94f, 1.42f, 1.42f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0.45f, paletteRole = CompositePaletteRole.SECONDARY)
                    } else {
                        moveTag = "boomerang_sabre"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SCORPINA_BOOMERANG, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.PROJECTILE_TRAVEL, 0.08f, 0.56f, 1.24f, 1.24f, spinSpeedDeg = 720f, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SCORPINA_BOOMERANG, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.42f, 0.94f, 1.62f, 1.62f, recolorStrength = 0f)
                    }
                }

                "serpentera" in combinedWho -> {
                    villainTag = "serpentera"
                    if ("tail" in moveLower || "claw" in moveLower || "scale" in moveLower) {
                        moveTag = "dragon_claw_sweep"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SERPENTERA_MAW, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.14f, 0.90f, 1.82f, 1.82f, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_GOLDAR_SABER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.28f, 0.88f, 1.74f, 1.74f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0.65f, paletteRole = CompositePaletteRole.PRIMARY)
                    } else {
                        moveTag = "dragon_maw_annihilator"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SERPENTERA_MAW, CompositeLayerPass.BACKGROUND_BEHIND_UNIT, CompositeAnchorMode.CASTER_ORIGIN, 0.02f, 0.48f, 1.68f, 1.68f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SERPENTERA_MAW, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.BEAM_SPAN, 0.18f, 0.88f, 1.0f, 1.62f, autoAimToTarget = true, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_ZEDD_ZSTAFF, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.48f, 0.96f, 1.72f, 1.72f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                    }
                }

                "lord_zedd" in combinedWho || "zedd" in combinedWho -> {
                    villainTag = "lord_zedd"
                    when {
                        "siphon" in moveLower || "drain" in moveLower -> {
                            moveTag = "grid_siphon"
                            addLayer(PixelVfxAssetLibrary.VILLAIN_ZEDD_ZSTAFF, CompositeLayerPass.BACKGROUND_BEHIND_UNIT, CompositeAnchorMode.TARGET_CENTER, 0.08f, 0.72f, 1.56f, 1.56f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                            addLayer(PixelVfxAssetLibrary.VILLAIN_RIFT_SINGULARITY, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.26f, 0.92f, 1.48f, 1.48f, recolorStrength = 0.72f, paletteRole = CompositePaletteRole.PRIMARY)
                        }
                        "eruption" in moveLower || "throne" in moveLower -> {
                            moveTag = "throne_eruption"
                            addLayer(PixelVfxAssetLibrary.VILLAIN_ZEDD_ZSTAFF, CompositeLayerPass.BACKGROUND_BEHIND_UNIT, CompositeAnchorMode.CASTER_ORIGIN, 0.00f, 0.56f, 1.64f, 1.64f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                            addLayer(PixelVfxAssetLibrary.VILLAIN_ZEDD_ZSTAFF, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.24f, 0.96f, 1.78f, 1.78f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                        }
                        else -> {
                            moveTag = "zstaff_crimson_bolt"
                            addLayer(PixelVfxAssetLibrary.VILLAIN_ZEDD_ZSTAFF, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.CASTER_WEAPON_TIP, 0.02f, 0.42f, 1.38f, 1.38f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                            addLayer(PixelVfxAssetLibrary.VILLAIN_ZEDD_ZSTAFF, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.BEAM_SPAN, 0.16f, 0.88f, 1.0f, 1.42f, autoAimToTarget = true, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                            addLayer(PixelVfxAssetLibrary.VILLAIN_ZEDD_ZSTAFF, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.44f, 0.94f, 1.56f, 1.56f, recolorStrength = 0f)
                        }
                    }
                }

                // === IN SPACE & LOST GALAXY ===
                "ecliptor" in combinedWho -> {
                    villainTag = "ecliptor"
                    moveTag = if ("beam" in moveLower || "optic" in moveLower) "cyber_beam" else "emerald_blade_sever"
                    if (pattern == VfxRenderPattern.ENEMY_FACTION_BEAM || "beam" in moveLower) {
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SHATTERED_GRID, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.BEAM_SPAN, 0.18f, 0.86f, 1.0f, 1.34f, autoAimToTarget = true, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0.30f, paletteRole = CompositePaletteRole.PRIMARY)
                    }
                    addLayer(PixelVfxAssetLibrary.VILLAIN_SHATTERED_GRID, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.16f, 0.90f, 1.62f, 1.62f, recolorStrength = 0.18f, paletteRole = CompositePaletteRole.PRIMARY)
                }

                "darkonda" in combinedWho -> {
                    villainTag = "darkonda"
                    moveTag = "treachery_ambush"
                    addLayer(PixelVfxAssetLibrary.VILLAIN_ALCHEMICAL_VOID, CompositeLayerPass.BACKGROUND_BEHIND_UNIT, CompositeAnchorMode.CASTER_ORIGIN, 0.02f, 0.50f, 1.42f, 1.42f, recolorStrength = 0.55f, paletteRole = CompositePaletteRole.PRIMARY)
                    addLayer(PixelVfxAssetLibrary.VILLAIN_SERPENT_VENOM, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.22f, 0.92f, 1.58f, 1.58f, recolorStrength = 0.65f, paletteRole = CompositePaletteRole.PRIMARY)
                }

                "astronema" in combinedWho -> {
                    villainTag = "astronema"
                    moveTag = "wrath_staff_decree"
                    addLayer(PixelVfxAssetLibrary.VILLAIN_MORGANA_RIBBON, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.BEAM_SPAN, 0.16f, 0.86f, 1.0f, 1.32f, autoAimToTarget = true, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0.40f, paletteRole = CompositePaletteRole.PRIMARY)
                    addLayer(PixelVfxAssetLibrary.VILLAIN_RIFT_SINGULARITY, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.36f, 0.94f, 1.54f, 1.54f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0.25f, paletteRole = CompositePaletteRole.SECONDARY)
                }

                "quantron" in combinedWho -> {
                    villainTag = "quantron"
                    moveTag = "curved_blade_volley"
                    addLayer(PixelVfxAssetLibrary.VILLAIN_TROOBIAN_LASER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.PROJECTILE_TRAVEL, 0.08f, 0.56f, 1.16f, 1.16f, autoAimToTarget = true, recolorStrength = 0.25f)
                    addLayer(PixelVfxAssetLibrary.VILLAIN_PSYCHO_FRENZY, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.32f, 0.90f, 1.48f, 1.48f, recolorStrength = 0.68f, paletteRole = CompositePaletteRole.PRIMARY)
                }

                "trakeena" in combinedWho || "stingwinger" in combinedWho || "villamax" in combinedWho || "scorpius" in combinedWho -> {
                    villainTag = if ("villamax" in combinedWho) "villamax" else "trakeena"
                    if ("stinger" in moveLower || "barrage" in moveLower || "swarm" in moveLower) {
                        moveTag = "stingwinger_barrage"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SERPENT_VENOM, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.PROJECTILE_TRAVEL, 0.08f, 0.58f, 1.24f, 1.24f, autoAimToTarget = true, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SCORPINA_BOOMERANG, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.38f, 0.94f, 1.58f, 1.58f, recolorStrength = 0.45f, paletteRole = CompositePaletteRole.PRIMARY)
                    } else {
                        moveTag = "vanguard_insect_slash"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SHATTERED_GRID, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.16f, 0.90f, 1.60f, 1.60f, recolorStrength = 0.20f)
                    }
                }

                // === MESOGOG'S DINO LAB ===
                "tyrannodrone" in combinedWho || "mesogog" in combinedWho -> {
                    villainTag = if ("mesogog" in combinedWho) "mesogog" else "tyrannodrone"
                    moveTag = if ("mesogog" in combinedWho) "telepathic_mutagen" else "feral_claw_rush"
                    if ("mesogog" in combinedWho) {
                        addLayer(PixelVfxAssetLibrary.VILLAIN_ALCHEMICAL_VOID, CompositeLayerPass.BACKGROUND_BEHIND_UNIT, CompositeAnchorMode.CASTER_ORIGIN, 0.04f, 0.56f, 1.48f, 1.48f, recolorStrength = 0f)
                    }
                    addLayer(PixelVfxAssetLibrary.VILLAIN_SERPENT_VENOM, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.16f, 0.90f, 1.54f, 1.54f, recolorStrength = 0.35f, paletteRole = CompositePaletteRole.PRIMARY)
                }

                "zeltrax" in combinedWho -> {
                    villainTag = "zeltrax"
                    if ("shot" in moveLower || "plasma" in moveLower || "lockdown" in moveLower) {
                        moveTag = "lockdown_plasma"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_TROOBIAN_LASER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.PROJECTILE_TRAVEL, 0.08f, 0.56f, 1.24f, 1.24f, autoAimToTarget = true, recolorStrength = 0.65f, paletteRole = CompositePaletteRole.PRIMARY)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SHATTERED_GRID, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.42f, 0.94f, 1.58f, 1.58f, recolorStrength = 0f)
                    } else {
                        moveTag = "cyborg_axe_cleave"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SHATTERED_GRID, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.16f, 0.90f, 1.64f, 1.64f, recolorStrength = 0f)
                    }
                }

                // === TROOBIAN ARMADA ===
                "krybot" in combinedWho -> {
                    villainTag = "krybot"
                    if ("bash" in moveLower || "siege" in moveLower || "orange" in combinedWho) {
                        moveTag = "siege_breacher"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_MACHINE_COGWORK, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.14f, 0.88f, 1.54f, 1.54f, recolorStrength = 0.55f, paletteRole = CompositePaletteRole.PRIMARY)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_TROOBIAN_LASER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.34f, 0.92f, 1.38f, 1.38f, recolorStrength = 0.45f, paletteRole = CompositePaletteRole.PRIMARY)
                    } else {
                        moveTag = "laser_carbine"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_TROOBIAN_LASER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.BEAM_SPAN, 0.16f, 0.84f, 1.0f, 1.26f, autoAimToTarget = true, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_TROOBIAN_LASER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.44f, 0.92f, 1.40f, 1.40f, recolorStrength = 0f)
                    }
                }

                "morgana" in combinedWho -> {
                    villainTag = "morgana"
                    if ("barrier" in moveLower || "command" in moveLower) {
                        moveTag = "troobian_barrier"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_MORGANA_RIBBON, CompositeLayerPass.BACKGROUND_BEHIND_UNIT, CompositeAnchorMode.CASTER_ORIGIN, 0.04f, 0.56f, 1.48f, 1.48f, spinSpeedDeg = 110f, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_TROOBIAN_LASER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.BEAM_SPAN, 0.22f, 0.88f, 1.0f, 1.30f, autoAimToTarget = true, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0.40f, paletteRole = CompositePaletteRole.PRIMARY)
                    } else {
                        moveTag = "arcane_ribbon_hex"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_MORGANA_RIBBON, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.PROJECTILE_TRAVEL, 0.08f, 0.56f, 1.22f, 1.22f, autoAimToTarget = true, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_MORGANA_RIBBON, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.36f, 0.94f, 1.60f, 1.60f, recolorStrength = 0f)
                    }
                }

                "gruumm" in combinedWho || "grumm" in combinedWho -> {
                    villainTag = "emperor_gruumm"
                    if ("lockdown" in moveLower || "decree" in moveLower || "orbital" in moveLower) {
                        moveTag = "orbital_decree"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_GRUUMM_SCEPTER, CompositeLayerPass.BACKGROUND_BEHIND_UNIT, CompositeAnchorMode.TARGET_CENTER, 0.08f, 0.56f, 1.54f, 1.54f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_GRUUMM_SCEPTER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.24f, 0.94f, 1.72f, 1.72f, recolorStrength = 0f)
                    } else {
                        moveTag = "scepter_lance"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_GRUUMM_SCEPTER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.BEAM_SPAN, 0.16f, 0.88f, 1.0f, 1.44f, autoAimToTarget = true, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_TROOBIAN_LASER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.46f, 0.94f, 1.56f, 1.56f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                    }
                }

                "omni" in combinedWho -> {
                    villainTag = "omni_titan"
                    if ("gravity" in moveLower || "crush" in moveLower) {
                        moveTag = "gravity_well"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_RIFT_SINGULARITY, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.14f, 0.92f, 1.76f, 1.76f, spinSpeedDeg = -140f, recolorStrength = 0.55f, paletteRole = CompositePaletteRole.PRIMARY)
                    } else {
                        moveTag = "magnificence_beam"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_GRUUMM_SCEPTER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.BEAM_SPAN, 0.16f, 0.88f, 1.0f, 1.56f, autoAimToTarget = true, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0.25f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_TROOBIAN_LASER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.44f, 0.96f, 1.72f, 1.72f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                    }
                }

                // === LORD DRAKKON'S REGIME ===
                "finster" in combinedWho -> {
                    villainTag = "finster_5"
                    moveTag = if ("ward" in moveLower) "alchemical_ward" else "corrupted_synthesis"
                    addLayer(PixelVfxAssetLibrary.VILLAIN_ALCHEMICAL_VOID, CompositeLayerPass.BACKGROUND_BEHIND_UNIT, CompositeAnchorMode.CASTER_ORIGIN, 0.04f, 0.52f, 1.46f, 1.46f, recolorStrength = 0f)
                    addLayer(PixelVfxAssetLibrary.VILLAIN_ALCHEMICAL_VOID, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.22f, 0.94f, 1.58f, 1.58f, recolorStrength = 0f)
                }

                "psycho" in combinedWho || "ranger_sentry" in combinedWho || "sentry" in combinedWho -> {
                    villainTag = if ("sentry" in combinedWho) "ranger_sentry" else "psycho_ranger"
                    moveTag = if ("sentry" in combinedWho) "sentry_breach" else "psycho_frenzy"
                    if ("sentry" in combinedWho) {
                        addLayer(PixelVfxAssetLibrary.VILLAIN_TROOBIAN_LASER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.PROJECTILE_TRAVEL, 0.08f, 0.52f, 1.15f, 1.15f, autoAimToTarget = true, recolorStrength = 0.65f, paletteRole = CompositePaletteRole.PRIMARY)
                    }
                    addLayer(PixelVfxAssetLibrary.VILLAIN_PSYCHO_FRENZY, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.18f, 0.92f, 1.58f, 1.58f, recolorStrength = 0.12f)
                }

                "slayer" in combinedWho -> {
                    villainTag = "ranger_slayer"
                    if ("grapple" in moveLower || "disrupt" in moveLower) {
                        moveTag = "shadow_grapple"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_RIFT_SINGULARITY, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.24f, 0.92f, 1.50f, 1.50f, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_DARK_BOW, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.PROJECTILE_TRAVEL, 0.06f, 0.52f, 1.24f, 1.24f, autoAimToTarget = true, recolorStrength = 0f)
                    } else {
                        moveTag = "bow_of_darkness"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_DARK_BOW, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.CASTER_WEAPON_TIP, 0.02f, 0.40f, 1.28f, 1.28f, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_DARK_BOW, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.PROJECTILE_TRAVEL, 0.16f, 0.62f, 1.32f, 1.32f, autoAimToTarget = true, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_DARK_BOW, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.50f, 0.96f, 1.58f, 1.58f, recolorStrength = 0f)
                    }
                }

                "grid_colossus" in combinedWho || "colossus" in combinedWho -> {
                    villainTag = "grid_colossus"
                    moveTag = if ("stomp" in moveLower) "aegis_stomp" else "nexus_beam"
                    addLayer(PixelVfxAssetLibrary.VILLAIN_SHATTERED_GRID, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.BEAM_SPAN, 0.16f, 0.88f, 1.0f, 1.54f, autoAimToTarget = true, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0.35f, paletteRole = CompositePaletteRole.PRIMARY)
                    addLayer(PixelVfxAssetLibrary.VILLAIN_MACHINE_COGWORK, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.44f, 0.96f, 1.72f, 1.72f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0.25f)
                }

                "drakkon" in combinedWho -> {
                    villainTag = "lord_drakkon"
                    if ("decree" in moveLower || "corruption" in moveLower || "shatter" in moveLower) {
                        moveTag = "shattered_grid_decree"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SHATTERED_GRID, CompositeLayerPass.BACKGROUND_BEHIND_UNIT, CompositeAnchorMode.CASTER_ORIGIN, 0.02f, 0.52f, 1.62f, 1.62f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_RIFT_SINGULARITY, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.20f, 0.86f, 1.58f, 1.58f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SHATTERED_GRID, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.34f, 0.96f, 1.74f, 1.74f, recolorStrength = 0f)
                    } else {
                        moveTag = "saba_dragon_sever"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SHATTERED_GRID, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.14f, 0.88f, 1.70f, 1.70f, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_PSYCHO_FRENZY, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.30f, 0.94f, 1.48f, 1.48f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0.55f, paletteRole = CompositePaletteRole.PRIMARY)
                    }
                }

                // === MACHINE EMPIRE ===
                "archerina" in combinedWho -> {
                    villainTag = "princess_archerina"
                    moveTag = "heart_seeker_arrow"
                    addLayer(PixelVfxAssetLibrary.VILLAIN_DARK_BOW, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.PROJECTILE_TRAVEL, 0.08f, 0.58f, 1.24f, 1.24f, autoAimToTarget = true, recolorStrength = 0.45f, paletteRole = CompositePaletteRole.PRIMARY)
                    addLayer(PixelVfxAssetLibrary.VILLAIN_ROYAL_MACHINE, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.42f, 0.94f, 1.56f, 1.56f, recolorStrength = 0.25f)
                }

                "machina" in combinedWho -> {
                    villainTag = "queen_machina"
                    moveTag = if ("decree" in moveLower) "lunar_decree" else "empress_fan_matrix"
                    addLayer(PixelVfxAssetLibrary.VILLAIN_ROYAL_MACHINE, CompositeLayerPass.BACKGROUND_BEHIND_UNIT, CompositeAnchorMode.CASTER_ORIGIN, 0.02f, 0.50f, 1.52f, 1.52f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0.30f, paletteRole = CompositePaletteRole.PRIMARY)
                    addLayer(PixelVfxAssetLibrary.VILLAIN_ROYAL_MACHINE, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.22f, 0.94f, 1.66f, 1.66f, recolorStrength = 0.22f)
                }

                "mondo" in combinedWho -> {
                    villainTag = "king_mondo"
                    if ("gearquake" in moveLower || "overload" in moveLower || "stomp" in moveLower) {
                        moveTag = "imperial_gearquake"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_MACHINE_COGWORK, CompositeLayerPass.BACKGROUND_BEHIND_UNIT, CompositeAnchorMode.TARGET_CENTER, 0.12f, 0.78f, 1.68f, 1.68f, spinSpeedDeg = 140f, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_ROYAL_MACHINE, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.26f, 0.96f, 1.76f, 1.76f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                    } else {
                        moveTag = "sword_of_damocles"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_ROYAL_MACHINE, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.14f, 0.90f, 1.74f, 1.74f, recolorStrength = 0f)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_GOLDAR_SABER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.30f, 0.92f, 1.56f, 1.56f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0.45f, paletteRole = CompositePaletteRole.GOLD_ACCENT)
                    }
                }

                "gasket" in combinedWho || "sprocket" in combinedWho -> {
                    villainTag = if ("gasket" in combinedWho) "prince_gasket" else "prince_sprocket"
                    moveTag = if ("gasket" in combinedWho) "arena_glaive" else "sabotage_trap"
                    addLayer(PixelVfxAssetLibrary.VILLAIN_ROYAL_MACHINE, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.16f, 0.90f, 1.58f, 1.58f, recolorStrength = 0.32f, paletteRole = CompositePaletteRole.PRIMARY)
                }

                "klank" in combinedWho || "orbus" in combinedWho -> {
                    villainTag = "klank_orbus"
                    moveTag = if ("wrench" in moveLower || "toss" in moveLower) "wrench_toss" else "orbus_volley"
                    addLayer(PixelVfxAssetLibrary.VILLAIN_MACHINE_COGWORK, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.PROJECTILE_TRAVEL, 0.08f, 0.56f, 1.24f, 1.24f, spinSpeedDeg = 540f, recolorStrength = 0f)
                    addLayer(PixelVfxAssetLibrary.VILLAIN_ROYAL_MACHINE, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.42f, 0.94f, 1.54f, 1.54f, recolorStrength = 0f)
                }

                "cog" in combinedWho || "overseer" in combinedWho -> {
                    villainTag = if ("overseer" in combinedWho) "shock_overseer" else "machine_cog"
                    moveTag = if ("pulse" in moveLower || "arc" in moveLower) "capacitor_arc" else "gear_blade"
                    if (pattern == VfxRenderPattern.ENEMY_FACTION_BEAM || "pulse" in moveLower || "optic" in moveLower) {
                        addLayer(PixelVfxAssetLibrary.VILLAIN_MACHINE_COGWORK, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.BEAM_SPAN, 0.14f, 0.84f, 1.0f, 1.28f, autoAimToTarget = true, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0f)
                    }
                    addLayer(PixelVfxAssetLibrary.VILLAIN_MACHINE_COGWORK, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.22f, 0.92f, 1.52f, 1.52f, spinSpeedDeg = 180f, recolorStrength = 0f)
                }

                // === MYSTIC UNDERWORLD & PHANTOM SHOGUN & GRID ANOMALIES ===
                "koragg" in combinedWho || "necrolai" in combinedWho || "morticon" in combinedWho || "styxoid" in combinedWho -> {
                    villainTag = "mystic_underworld"
                    moveTag = if ("koragg" in combinedWho) "wolf_knight_dark_magic" else "underworld_surge"
                    addLayer(PixelVfxAssetLibrary.VILLAIN_MYSTIC_UNDERWORLD, CompositeLayerPass.BACKGROUND_BEHIND_UNIT, CompositeAnchorMode.CASTER_ORIGIN, 0.04f, 0.54f, 1.50f, 1.50f, recolorStrength = 0f)
                    addLayer(PixelVfxAssetLibrary.VILLAIN_MYSTIC_UNDERWORLD, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.22f, 0.94f, 1.62f, 1.62f, recolorStrength = 0f)
                }

                "dai_shi" in combinedWho || "daishi" in combinedWho || "camille" in combinedWho || "rinshi" in combinedWho -> {
                    villainTag = "dai_shi_phantom"
                    moveTag = if ("camille" in combinedWho) "camille_venom" else "phantom_roar"
                    if ("camille" in combinedWho) {
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SERPENT_VENOM, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.16f, 0.90f, 1.58f, 1.58f, recolorStrength = 0f)
                    } else {
                        addLayer(PixelVfxAssetLibrary.VILLAIN_PHANTOM_SHOGUN, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.16f, 0.92f, 1.66f, 1.66f, recolorStrength = 0f)
                    }
                }

                "vile" in combinedWho || "rito" in combinedWho -> {
                    villainTag = "master_vile"
                    moveTag = "orb_of_doom"
                    addLayer(PixelVfxAssetLibrary.VILLAIN_MYSTIC_UNDERWORLD, CompositeLayerPass.BACKGROUND_BEHIND_UNIT, CompositeAnchorMode.CASTER_ORIGIN, 0.04f, 0.54f, 1.52f, 1.52f, recolorStrength = 0f)
                    addLayer(PixelVfxAssetLibrary.VILLAIN_RIFT_SINGULARITY, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.24f, 0.94f, 1.64f, 1.64f, recolorStrength = 0f)
                }

                "cyclopsis" in combinedWho -> {
                    villainTag = "cyclopsis"
                    if ("beam" in moveLower || "optic" in moveLower || "laser" in moveLower || "pulse" in moveLower) {
                        moveTag = "cyclops_optic_beam"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_GRUUMM_SCEPTER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.BEAM_SPAN, 0.16f, 0.88f, 1.0f, 1.48f, autoAimToTarget = true, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0.45f, paletteRole = CompositePaletteRole.PRIMARY)
                        addLayer(PixelVfxAssetLibrary.VILLAIN_SERPENTERA_MAW, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.44f, 0.96f, 1.66f, 1.66f, recolorStrength = 0.25f)
                    } else {
                        moveTag = "warzord_cleave"
                        addLayer(PixelVfxAssetLibrary.VILLAIN_GOLDAR_SABER, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.16f, 0.92f, 1.76f, 1.76f, recolorStrength = 0.45f, paletteRole = CompositePaletteRole.PRIMARY)
                    }
                }

                else -> {
                    val sheet = primarySheetForVillain()
                    villainTag = sheet.removePrefix("vfx_villain_").removeSuffix("_16f")
                    if (pattern == VfxRenderPattern.ENEMY_FACTION_BEAM) {
                        moveTag = "faction_beam"
                        addLayer(sheet, CompositeLayerPass.BACKGROUND_BEHIND_UNIT, CompositeAnchorMode.CASTER_ORIGIN, 0.02f, 0.50f, 1.42f, 1.42f, spinSpeedDeg = -110f, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0.20f)
                        addLayer(sheet, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.BEAM_SPAN, 0.18f, 0.88f, 1.0f, 1.32f, autoAimToTarget = true, blend = PixelVfxSpriteBlend.ADDITIVE, recolorStrength = 0.12f)
                    } else {
                        moveTag = "faction_strike"
                        addLayer(sheet, CompositeLayerPass.FOREGROUND_IN_FRONT, CompositeAnchorMode.TARGET_CENTER, 0.14f, 0.90f, 1.56f, 1.56f, recolorStrength = 0.12f)
                    }
                }
            }
        }

        return PixelVfxAssetCompositionRecipe(
            recipeId = "recipe_villain_${villainTag}_$moveTag",
            formTier = formTier,
            layers = layers,
            hasMysticCastingCircle = false,
            includeSpriteFusionPowerUp = false,
            includeSpriteFusionHolyLight = false,
            includeSpriteFusionShieldDome = false,
            includeSpriteFlashCue = false,
        )
    }
}

/**
 * Unified multi-layer HD pixel-art composite effect running directly inside [PixelVfxOrchestrator]
 * on either the background pass (`BEHIND_UNIT` / `BACKGROUND_FLOOR`, strictly behind sprites) or
 * the foreground pass (`ATTACK_PATTERN` / `PROJECTILE_BEAM` / `IMPACT_FLASH`, in front of sprites).
 *
 * Blits verified original `vfx_sheet_*_8f.png` pixel-art frames with non-destructive identity color
 * grading AND renders directly adapted Sprite Fusion pixel-buffer layers (`power-up`, `holy-light`,
 * `shield` from `public/assets/aistudio/`).
 */
class PixelVfxCompositeEffectInstance(
    override val id: String,
    val pass: CompositeLayerPass,
    val recipe: PixelVfxAssetCompositionRecipe,
    var casterOrigin: Offset,
    var casterWeaponTip: Offset,
    var casterFeet: Offset,
    var targets: List<Offset>,
    var stageCenter: Offset,
    var primaryArgb: Int,
    var secondaryArgb: Int,
    var elementPrimaryArgb: Int,
    var elementSecondaryArgb: Int,
    var glowArgb: Int,
    var scale: Float,
    var totalDuration: Float,
    var footOffsetY: Float = 28f,
) : PixelVfxEffectInstance {

    override val layer: PixelVfxLayer = when (pass) {
        CompositeLayerPass.BACKGROUND_BEHIND_UNIT -> PixelVfxLayer.BEHIND_UNIT
        CompositeLayerPass.FOREGROUND_IN_FRONT -> PixelVfxLayer.ATTACK_PATTERN
    }
    override val priority: Int = 55

    private var elapsed: Float = 0f
    private var progress: Float = 0f
    private var cancelled: Boolean = false
    override val isDone: Boolean
        get() = cancelled || progress >= 1f

    /** Telemetry counter verifying real original pixel-art frames blitted into [PixelVfxBuffer]. */
    var lastFrameAssetLayersBlitted: Int = 0
        private set
    var lastFramePixelsWritten: Int = 0
        private set

    fun syncState(
        newProgress: Float,
        newCasterOrigin: Offset,
        newCasterWeaponTip: Offset,
        newCasterFeet: Offset,
        newTargets: List<Offset>,
        newStageCenter: Offset,
        newScale: Float,
    ) {
        progress = newProgress.coerceIn(0f, 1f)
        elapsed = progress * totalDuration
        casterOrigin = newCasterOrigin
        casterWeaponTip = newCasterWeaponTip
        casterFeet = newCasterFeet
        if (newTargets.isNotEmpty()) targets = newTargets
        stageCenter = newStageCenter
        scale = newScale
    }

    override fun update(dt: Float) {
        if (cancelled) return
        elapsed += dt.coerceAtLeast(0f)
        if (totalDuration > 0.001f) {
            progress = (elapsed / totalDuration).coerceIn(0f, 1f)
        }
    }

    override fun render(buffer: PixelVfxBuffer) {
        if (cancelled) return
        lastFrameAssetLayersBlitted = 0
        lastFramePixelsWritten = 0

        // 1. Adapted Sprite Fusion pixel-buffer multi-layer foundation modules (MIT, Hugo Duprez)
        if (recipe.includeSpriteFusionPowerUp) {
            lastFramePixelsWritten += SpriteFusionAdaptedModules.drawPowerUpAura(
                buffer = buffer,
                feetX = casterFeet.x,
                feetY = casterFeet.y,
                progress = progress,
                scale = scale,
                primaryArgb = primaryArgb,
                secondaryArgb = secondaryArgb,
                glowArgb = glowArgb,
                isBackPass = pass == CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
            )
        }
        if (recipe.includeSpriteFusionHolyLight) {
            val anchor = if (targets.size > 1) stageCenter else casterFeet
            lastFramePixelsWritten += SpriteFusionAdaptedModules.drawHolyLightColumn(
                buffer = buffer,
                footX = anchor.x,
                footY = anchor.y,
                progress = progress,
                scale = scale,
                primaryArgb = primaryArgb,
                secondaryArgb = secondaryArgb,
                glowArgb = glowArgb,
                isBackPass = pass == CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
            )
        }
        if (recipe.includeSpriteFusionShieldDome) {
            val shieldTargets = targets.ifEmpty { listOf(casterOrigin) }
            shieldTargets.forEach { target ->
                lastFramePixelsWritten += SpriteFusionAdaptedModules.drawHexShieldDome(
                    buffer = buffer,
                    centerX = target.x,
                    footY = target.y + footOffsetY * 0.65f,
                    progress = progress,
                    radiusPx = (48f * scale).coerceIn(32f, 108f),
                    primaryArgb = primaryArgb,
                    secondaryArgb = secondaryArgb,
                    glowArgb = glowArgb,
                    isBackPass = pass == CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                )
            }
        }

        // 2. Original HD Pixel-Art 8-Frame Asset Strip Layers (res/drawable-nodpi/vfx_sheet_*_8f.png)
        val passLayers = recipe.layers.filter { it.pass == pass }
        if (passLayers.isEmpty()) return

        val effectiveTargets = targets.ifEmpty { listOf(stageCenter) }
        val baseSpritePxScale = (scale * 1.82f).coerceIn(1.15f, 5.2f)

        passLayers.forEach { layerSpec ->
            val sheet = PixelVfxAssetLibrary.getSheet(layerSpec.assetKey) ?: return@forEach
            val colorGrade = buildColorGrade(layerSpec)
            // Normalize 96x96 Group A sheets cleanly relative to 64x64 Group B sheets so entity scale stays proportional
            val sheetNorm = (64f / sheet.frameWidth.toFloat()).coerceIn(0.55f, 1.0f)
            val effectiveSpritePxScale = baseSpritePxScale * sheetNorm

            when (layerSpec.anchorMode) {
                CompositeAnchorMode.CASTER_ORIGIN,
                CompositeAnchorMode.CASTER_FEET,
                CompositeAnchorMode.CASTER_WEAPON_TIP,
                CompositeAnchorMode.STAGE_CENTER,
                -> {
                    val localT = normalizedWindow(progress, layerSpec.startProgress, layerSpec.endProgress)
                    if (localT < 0f) return@forEach
                    val basePos = when (layerSpec.anchorMode) {
                        CompositeAnchorMode.CASTER_ORIGIN -> casterOrigin
                        CompositeAnchorMode.CASTER_FEET -> casterFeet
                        CompositeAnchorMode.CASTER_WEAPON_TIP -> casterWeaponTip
                        CompositeAnchorMode.STAGE_CENTER -> stageCenter
                    }
                    val targetAim = effectiveTargets.first()
                    val rotRad = computeRotationRad(layerSpec, basePos, targetAim, localT)
                    val flipH = !layerSpec.autoAimToTarget && targetAim.x < casterOrigin.x
                    val frameIdx = computeFrameIndex(sheet.totalFrames, localT, layerSpec.loopCycles)
                    val envelope = edgeFade(localT)
                    val offsetY = layerSpec.verticalOffsetFraction * sheet.frameHeight * effectiveSpritePxScale
                    val px = sheet.blitTransformedCentered(
                        buffer = buffer,
                        frameIndex = frameIdx,
                        centerX = basePos.x,
                        centerY = basePos.y + offsetY,
                        scaleX = effectiveSpritePxScale * layerSpec.scaleX,
                        scaleY = effectiveSpritePxScale * layerSpec.scaleY,
                        rotationRad = rotRad,
                        flipH = flipH,
                        alpha = layerSpec.alpha * envelope,
                        colorGrade = colorGrade,
                        blend = layerSpec.blend,
                    )
                    if (px > 0) {
                        lastFrameAssetLayersBlitted++
                        lastFramePixelsWritten += px
                    }
                }

                CompositeAnchorMode.PROJECTILE_TRAVEL -> {
                    effectiveTargets.forEachIndexed { idx, tgt ->
                        val stagger = idx * layerSpec.staggerPerTargetFraction
                        val localT = normalizedWindow(progress, layerSpec.startProgress + stagger, layerSpec.endProgress + stagger)
                        if (localT < 0f) return@forEachIndexed
                        val x = casterWeaponTip.x + (tgt.x - casterWeaponTip.x) * localT
                        val y = casterWeaponTip.y + (tgt.y - casterWeaponTip.y) * localT
                        val rotRad = computeRotationRad(layerSpec, casterWeaponTip, tgt, localT)
                        val frameIdx = computeFrameIndex(sheet.totalFrames, localT, layerSpec.loopCycles)
                        val px = sheet.blitTransformedCentered(
                            buffer = buffer,
                            frameIndex = frameIdx,
                            centerX = x,
                            centerY = y,
                            scaleX = effectiveSpritePxScale * layerSpec.scaleX,
                            scaleY = effectiveSpritePxScale * layerSpec.scaleY,
                            rotationRad = rotRad,
                            alpha = layerSpec.alpha * edgeFade(localT),
                            colorGrade = colorGrade,
                            blend = layerSpec.blend,
                        )
                        if (px > 0) {
                            lastFrameAssetLayersBlitted++
                            lastFramePixelsWritten += px
                        }
                    }
                }

                CompositeAnchorMode.BEAM_SPAN -> {
                    effectiveTargets.forEachIndexed { idx, tgt ->
                        val stagger = idx * layerSpec.staggerPerTargetFraction
                        val localT = normalizedWindow(progress, layerSpec.startProgress + stagger, layerSpec.endProgress + stagger)
                        if (localT < 0f) return@forEachIndexed
                        val dx = tgt.x - casterWeaponTip.x
                        val dy = tgt.y - casterWeaponTip.y
                        val dist = hypot(dx, dy).coerceAtLeast(24f)
                        val midX = (casterWeaponTip.x + tgt.x) * 0.5f
                        val midY = (casterWeaponTip.y + tgt.y) * 0.5f
                        val spanScaleX = (dist / sheet.frameWidth.toFloat()).coerceIn(0.6f, 8.5f)
                        val rotRad = atan2(dy, dx)
                        val frameIdx = computeFrameIndex(sheet.totalFrames, localT, layerSpec.loopCycles)
                        val px = sheet.blitTransformedCentered(
                            buffer = buffer,
                            frameIndex = frameIdx,
                            centerX = midX,
                            centerY = midY,
                            scaleX = spanScaleX * layerSpec.scaleX,
                            scaleY = effectiveSpritePxScale * layerSpec.scaleY,
                            rotationRad = rotRad,
                            alpha = layerSpec.alpha * edgeFade(localT),
                            colorGrade = colorGrade,
                            blend = layerSpec.blend,
                        )
                        if (px > 0) {
                            lastFrameAssetLayersBlitted++
                            lastFramePixelsWritten += px
                        }
                    }
                }

                CompositeAnchorMode.TARGET_CENTER,
                CompositeAnchorMode.TARGET_FEET,
                -> {
                    effectiveTargets.forEachIndexed { idx, tgt ->
                        val stagger = idx * layerSpec.staggerPerTargetFraction
                        val localT = normalizedWindow(progress, layerSpec.startProgress + stagger, layerSpec.endProgress + stagger)
                        if (localT < 0f) return@forEachIndexed
                        val anchor = if (layerSpec.anchorMode == CompositeAnchorMode.TARGET_FEET) {
                            Offset(tgt.x, tgt.y + footOffsetY)
                        } else {
                            tgt
                        }
                        val rotRad = computeRotationRad(layerSpec, casterOrigin, anchor, localT)
                        val flipH = !layerSpec.autoAimToTarget && anchor.x < casterOrigin.x
                        val frameIdx = computeFrameIndex(sheet.totalFrames, localT, layerSpec.loopCycles)
                        val px = sheet.blitTransformedCentered(
                            buffer = buffer,
                            frameIndex = frameIdx,
                            centerX = anchor.x,
                            centerY = anchor.y,
                            scaleX = effectiveSpritePxScale * layerSpec.scaleX,
                            scaleY = effectiveSpritePxScale * layerSpec.scaleY,
                            rotationRad = rotRad,
                            flipH = flipH,
                            alpha = layerSpec.alpha * edgeFade(localT),
                            colorGrade = colorGrade,
                            blend = layerSpec.blend,
                        )
                        if (px > 0) {
                            lastFrameAssetLayersBlitted++
                            lastFramePixelsWritten += px
                        }
                    }
                }
            }
        }
    }

    private fun buildColorGrade(layerSpec: PixelVfxCompositeLayerSpec): PixelVfxColorGrade? {
        if (layerSpec.paletteRole == CompositePaletteRole.ORIGINAL_UNGRADED || layerSpec.recolorStrength <= 0.01f) {
            return null
        }
        return when (layerSpec.paletteRole) {
            CompositePaletteRole.PRIMARY -> PixelVfxColorGrade(
                primaryArgb = primaryArgb,
                secondaryArgb = secondaryArgb,
                glowArgb = glowArgb,
                strength = layerSpec.recolorStrength,
            )
            CompositePaletteRole.SECONDARY -> PixelVfxColorGrade(
                primaryArgb = secondaryArgb,
                secondaryArgb = primaryArgb,
                glowArgb = glowArgb,
                strength = layerSpec.recolorStrength,
            )
            CompositePaletteRole.ELEMENT -> PixelVfxColorGrade(
                primaryArgb = elementPrimaryArgb,
                secondaryArgb = elementSecondaryArgb,
                glowArgb = glowArgb,
                strength = layerSpec.recolorStrength,
            )
            CompositePaletteRole.GOLD_ACCENT -> PixelVfxColorGrade(
                primaryArgb = PixelVfxBuffer.argb(255, 255, 209, 64),
                secondaryArgb = primaryArgb,
                glowArgb = PixelVfxBuffer.argb(255, 255, 252, 224),
                strength = layerSpec.recolorStrength,
            )
            CompositePaletteRole.ORIGINAL_UNGRADED -> null
        }
    }

    private fun computeRotationRad(
        spec: PixelVfxCompositeLayerSpec,
        from: Offset,
        to: Offset,
        localT: Float,
    ): Float {
        val baseRad = if (spec.autoAimToTarget) {
            atan2(to.y - from.y, to.x - from.x)
        } else {
            spec.rotationDeg * (PI.toFloat() / 180f)
        }
        val spinRad = spec.spinSpeedDeg * localT * (PI.toFloat() / 180f)
        return baseRad + spinRad
    }

    private fun computeFrameIndex(totalFrames: Int, localT: Float, cycles: Float): Int {
        val wrapped = ((localT * cycles.coerceAtLeast(0.25f)) % 1.0f).coerceIn(0f, 0.9999f)
        return (wrapped * totalFrames).toInt().coerceIn(0, (totalFrames - 1).coerceAtLeast(0))
    }

    private fun normalizedWindow(p: Float, start: Float, end: Float): Float {
        if (p < start || p > end) return -1f
        val span = (end - start).coerceAtLeast(0.02f)
        return ((p - start) / span).coerceIn(0f, 1f)
    }

    private fun edgeFade(localT: Float): Float {
        val fadeIn = (localT / 0.14f).coerceIn(0f, 1f)
        val fadeOut = ((1f - localT) / 0.18f).coerceIn(0f, 1f)
        return min(fadeIn, fadeOut)
    }

    override fun cancel() {
        cancelled = true
    }
}

/**
 * Direct Kotlin adaptations of verified MIT-licensed Sprite Fusion pixel-art VFX modules from
 * `public/assets/aistudio/` (Copyright 2026 Hugo Duprez):
 * - `power-up_582b6510.txt` (rising aura flame silhouette, floor shock ring, vertical streaks & starlight motes)
 * - `holy-light_97606dab.txt` (Bayer-dithered vertical radiant pillar, ascending halo rings, ground rune pool)
 * - `shield_294fb3db.txt` (true 3D-projected split back/front hexagonal energy dome with sweep shimmer)
 */
object SpriteFusionAdaptedModules {

    private val BAYER_4X4 = intArrayOf(
        0, 8, 2, 10,
        12, 4, 14, 6,
        3, 11, 1, 9,
        15, 7, 13, 5,
    )

    private fun bayer(x: Int, y: Int): Float =
        BAYER_4X4[((y and 3) shl 2) or (x and 3)] / 16f

    /**
     * Adapted from `public/assets/aistudio/power-up_582b6510.txt`.
     * Back pass: grounded expansion aura + Bayer-dithered rising aura shell behind the Ranger.
     * Front pass: crisp expanding ground shock ring + ascending vertical energy streaks & star sparks.
     */
    fun drawPowerUpAura(
        buffer: PixelVfxBuffer,
        feetX: Float,
        feetY: Float,
        progress: Float,
        scale: Float,
        primaryArgb: Int,
        secondaryArgb: Int,
        glowArgb: Int,
        isBackPass: Boolean,
    ): Int {
        val p = progress.coerceIn(0f, 1f)
        val auraAlpha = sin(p * PI.toFloat()).coerceIn(0f, 1f)
        if (auraAlpha <= 0.02f) return 0
        var written = 0
        val rx = (42f * scale).coerceIn(26f, 96f)
        val h = (84f * scale).coerceIn(48f, 180f)

        if (isBackPass) {
            // Bayer-dithered rising transformation aura column behind the Ranger
            val minX = max(0, (feetX - rx).toInt())
            val maxX = min(buffer.width - 1, (feetX + rx).toInt())
            val minY = max(0, (feetY - h).toInt())
            val maxY = min(buffer.height - 1, feetY.toInt())
            for (y in minY..maxY step 2) {
                val up = ((feetY - y) / h).coerceIn(0f, 1f)
                val halfW = rx * (0.42f + 0.58f * (1f - up * 0.55f)) * (0.85f + 0.15f * sin(p * 18f + up * 7f))
                for (x in minX..maxX step 2) {
                    val q = kotlin.math.abs(x - feetX) / halfW.coerceAtLeast(1f)
                    if (q > 1f) continue
                    val density = (1f - q) * auraAlpha * (1f - up * 0.45f)
                    if (density <= bayer(x shr 1, y shr 1) * 0.72f) continue
                    val col = when {
                        q < 0.25f -> glowArgb
                        q < 0.60f -> primaryArgb
                        else -> secondaryArgb
                    }
                    val a = (density * 210f).toInt().coerceIn(30, 220)
                    val c = (a shl 24) or (col and 0x00FFFFFF)
                    blendBlock2x2(buffer, x, y, c)
                    written += 4
                }
            }
        } else {
            // Front pass: expanding floor shockwave + rising pixel streaks & starlight sparks
            val burstT = ((p - 0.16f) / 0.55f).coerceIn(0f, 1f)
            if (burstT in 0.01f..0.98f) {
                val ringRx = (10f + 44f * (1f - (1f - burstT) * (1f - burstT))) * scale
                val ringRy = ringRx * 0.26f
                val ringColor = if (burstT < 0.30f) glowArgb else primaryArgb
                val ringAlpha = ((1f - burstT) * 230f).toInt().coerceIn(0, 230)
                val c = (ringAlpha shl 24) or (ringColor and 0x00FFFFFF)
                val steps = 36
                for (i in 0 until steps) {
                    val ang = (i.toFloat() / steps) * 2f * PI.toFloat()
                    if (sin(ang) < -0.15f) continue // front arc wraps across Ranger boots
                    val px = (feetX + cos(ang) * ringRx).roundToInt()
                    val py = (feetY + sin(ang) * ringRy).roundToInt()
                    blendBlock2x2(buffer, px, py, c)
                    written += 4
                }
            }
            // Rising energy streaks & 4-point star sparks
            val streakCount = 10
            for (i in 0 until streakCount) {
                val seed = ((i * 0.37f) % 1f)
                val rise = (p * 1.8f + seed) % 1f
                val sx = (feetX + ((i - streakCount * 0.5f) / (streakCount * 0.5f)) * rx * 0.92f).roundToInt()
                val sy = (feetY - rise * h * 1.05f).roundToInt()
                val len = (7f * scale * (1f - rise * 0.4f)).roundToInt().coerceIn(3, 18)
                val a = (auraAlpha * (1f - rise * 0.6f) * 220f).toInt().coerceIn(0, 220)
                val tipCol = (a shl 24) or (glowArgb and 0x00FFFFFF)
                val bodyCol = ((a * 3 / 4) shl 24) or (primaryArgb and 0x00FFFFFF)
                for (dy in 0 until len step 2) {
                    blendBlock2x2(buffer, sx, sy + dy, if (dy < 3) tipCol else bodyCol)
                    written += 4
                }
            }
        }
        return written
    }

    /**
     * Adapted from `public/assets/aistudio/holy-light_97606dab.txt`.
     * Back pass: Bayer-dithered vertical luminous beam column with ascending halo rings + floor pool.
     * Front pass: expanding ground impact rings + rising starlight sparkles.
     */
    fun drawHolyLightColumn(
        buffer: PixelVfxBuffer,
        footX: Float,
        footY: Float,
        progress: Float,
        scale: Float,
        primaryArgb: Int,
        secondaryArgb: Int,
        glowArgb: Int,
        isBackPass: Boolean,
    ): Int {
        val p = progress.coerceIn(0f, 1f)
        val env = sin(p * PI.toFloat()).coerceIn(0f, 1f)
        if (env <= 0.02f) return 0
        var written = 0
        val colHalfW = (28f * scale * (0.65f + 0.55f * env)).coerceIn(14f, 68f)
        val topY = max(0, (footY - buffer.height * 0.68f).toInt())
        val botY = min(buffer.height - 1, footY.toInt())

        if (isBackPass) {
            val minX = max(0, (footX - colHalfW * 1.25f).toInt())
            val maxX = min(buffer.width - 1, (footX + colHalfW * 1.25f).toInt())
            for (y in topY..botY step 2) {
                val pulse = if ((((y - topY) * 0.03f - p * 4.5f) % 1f + 1f) % 1f < 0.14f) 1 else 0
                for (x in minX..maxX step 2) {
                    val q = kotlin.math.abs(x - footX) / colHalfW.coerceAtLeast(1f)
                    if (q > 1.25f) continue
                    val alphaF = (if (q < 0.85f) 1f else (1.25f - q) / 0.40f) * env
                    if (alphaF <= bayer(x shr 1, y shr 1) * (if (q < 0.6f) 0.25f else 0.9f)) continue
                    val col = when {
                        q < 0.24f || pulse == 1 -> glowArgb
                        q < 0.64f -> primaryArgb
                        else -> secondaryArgb
                    }
                    val a = (alphaF * 200f).toInt().coerceIn(28, 210)
                    blendBlock2x2(buffer, x, y, (a shl 24) or (col and 0x00FFFFFF))
                    written += 4
                }
            }
        } else {
            // Front ascending halo rings
            for (rIdx in 0..1) {
                val k = ((p * 1.4f - rIdx * 0.28f) % 1f).coerceIn(0f, 1f)
                if (p < rIdx * 0.18f) continue
                val ry = footY - k * (footY - topY) * 0.82f
                val ringW = colHalfW * (1.25f + k * 0.35f)
                val ringA = ((1f - k) * env * 220f).toInt().coerceIn(0, 220)
                val c = (ringA shl 24) or (if (k < 0.35f) (glowArgb and 0x00FFFFFF) else (primaryArgb and 0x00FFFFFF))
                for (s in 0 until 24) {
                    val ang = (s.toFloat() / 24f) * PI.toFloat() // front half
                    val px = (footX + cos(ang) * ringW).roundToInt()
                    val py = (ry + sin(ang) * 4.5f * scale).roundToInt()
                    blendBlock2x2(buffer, px, py, c)
                    written += 4
                }
            }
        }
        return written
    }

    /**
     * Adapted from `public/assets/aistudio/shield_294fb3db.txt`.
     * Projects a spherical hexagonal energy dome split cleanly into back-hemisphere (`isBackPass = true`)
     * behind the Ranger and front-hemisphere (`isBackPass = false`) wrapping across the Ranger!
     */
    fun drawHexShieldDome(
        buffer: PixelVfxBuffer,
        centerX: Float,
        footY: Float,
        progress: Float,
        radiusPx: Float,
        primaryArgb: Int,
        secondaryArgb: Int,
        glowArgb: Int,
        isBackPass: Boolean,
    ): Int {
        val p = progress.coerceIn(0f, 1f)
        val env = sin(p * PI.toFloat()).coerceIn(0f, 1f)
        if (env <= 0.02f) return 0
        val rad = radiusPx.coerceIn(28f, 112f)
        val minX = max(0, (centerX - rad - 1).toInt())
        val maxX = min(buffer.width - 1, (centerX + rad + 1).toInt())
        val minY = max(0, (footY - rad - 1).toInt())
        val maxY = min(buffer.height - 1, footY.toInt())
        var written = 0
        val sqrt3 = 1.7320508f
        val gridFreq = 5.4f

        for (y in minY..maxY step 2) {
            val v = (footY - y) / rad
            if (v < 0f || v > 1f) continue
            for (x in minX..maxX step 2) {
                val u = (x - centerX) / rad
                val q = u * u + v * v
                if (q > 1f) continue
                val z = sqrt((1f - q).coerceAtLeast(0f)) * (if (isBackPass) -1f else 1f)
                val lon = atan2(u, z)
                val lat = kotlin.math.asin(v.coerceIn(0f, 1f))

                // Hex cell distance adapted from shield_294fb3db.txt
                val gx = lon * gridFreq
                val gy = lat * gridFreq * 1.15f
                val fq = (sqrt3 / 3f) * gx - gy / 3f
                val fr = (2f / 3f) * gy
                val fs = -fq - fr
                var rq = fq.roundToInt()
                var rr = fr.roundToInt()
                val rs = fs.roundToInt()
                val dq = kotlin.math.abs(rq - fq)
                val dr = kotlin.math.abs(rr - fr)
                val ds = kotlin.math.abs(rs - fs)
                if (dq > dr && dq > ds) rq = -rr - rs else if (dr > ds) rr = -rq - rs
                val hx = sqrt3 * (rq + rr * 0.5f)
                val hy = 1.5f * rr
                val dx = kotlin.math.abs(gx - hx)
                val dy = gy - hy
                val edge = max(dx, max(kotlin.math.abs(dx * 0.5f + dy * sqrt3 * 0.5f), kotlin.math.abs(dx * 0.5f - dy * sqrt3 * 0.5f))) / (sqrt3 * 0.5f)

                val rim = 1f - kotlin.math.abs(z)
                val sweep = kotlin.math.abs((((lon * 0.35f + lat * 0.45f - p * 2.2f) % 1f + 1f) % 1f) - 0.5f) < 0.055f

                if (isBackPass) {
                    if (edge > 0.78f && bayer(x shr 1, y shr 1) < 0.55f * env) {
                        val c = ((145f * env).toInt().coerceIn(20, 160) shl 24) or (secondaryArgb and 0x00FFFFFF)
                        blendBlock2x2(buffer, x, y, c)
                        written += 4
                    }
                } else {
                    if (edge > 0.76f) {
                        val col = when {
                            sweep || rim > 0.78f -> glowArgb
                            rim > 0.42f -> primaryArgb
                            else -> secondaryArgb
                        }
                        val a = ((0.55f + 0.45f * rim) * env * 235f).toInt().coerceIn(30, 235)
                        blendBlock2x2(buffer, x, y, (a shl 24) or (col and 0x00FFFFFF))
                        written += 4
                    } else {
                        val fillA = (0.10f + 0.28f * rim * rim) * env
                        if (fillA > bayer(x shr 1, y shr 1)) {
                            val col = if (rim > 0.68f) primaryArgb else secondaryArgb
                            val a = (fillA * 200f).toInt().coerceIn(20, 160)
                            blendBlock2x2(buffer, x, y, (a shl 24) or (col and 0x00FFFFFF))
                            written += 4
                        }
                    }
                }
            }
        }
        return written
    }

    private fun blendBlock2x2(buffer: PixelVfxBuffer, x: Int, y: Int, argb: Int) {
        val w = buffer.width
        val h = buffer.height
        val pixels = buffer.pixels
        for (dy in 0..1) {
            val py = y + dy
            if (py < 0 || py >= h) continue
            val row = py * w
            for (dx in 0..1) {
                val px = x + dx
                if (px < 0 || px >= w) continue
                val idx = row + px
                pixels[idx] = PixelVfxBlend.blendAdditive(pixels[idx], argb)
            }
        }
    }
}
