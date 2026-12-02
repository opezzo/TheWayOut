package com.example.combat.vfx

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.combat.CombatUnit
import com.example.model.StatusEffectType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Multi-layer HD Pixel Art with Cinematic Lighting renderer for [ActiveVfxInstance]s.
 *
 * Visual Standards (Art Bible Sections 3, 5, 6, 8):
 * - Crisp pixel-snapped clusters with `#05070C` dark ink accents and stepped highlight cores.
 * - Controlled localized radial lighting/bloom (respecting [VfxQualityPreset.enableOuterGlowPass]).
 * - Optional transparent PNG sprite-sheet frame playback with `FilterQuality.None` and
 *   automatic safe fallback to multi-layer HD pixel-art Canvas rendering if a PNG is absent.
 * - Distinct 5-stage visual choreography: Preparation -> Execution -> Impact -> Aftereffect -> Recovery.
 * - Never obscures important character silhouettes or battle UI menus.
 */
/**
 * Live battlefield geometry & UI safe-playfield metrics supplied to [HdPixelVfxCanvasRenderer]
 * so all HD pixel-art VFX sprite sheets, beams, blooms, particles, and status glyphs scale
 * dynamically with unit sizes, grid density, screen aspect ratios, and surrounding HUD bars.
 */
data class VfxStageMetrics(
    val baseUnitSpanPx: Float = 136f,
    val resolveUnitScale: (String) -> Float = { 1f },
    val safeTopPx: Float = 36f,
    val safeBottomPx: Float = 24f,
    val safeHorizontalPx: Float = 12f,
)

/**
 * Aspect-ratio-preserving, UI-safe placement computed dynamically for a bundled VFX sprite sheet.
 */
data class VfxDynamicSheetPlacement(
    val dstLeft: Int,
    val dstTop: Int,
    val dstWidth: Int,
    val dstHeight: Int,
    val clampedCenter: Offset,
    val bloomRadiusPx: Float,
)

object HdPixelVfxCanvasRenderer {

    /**
     * Computes dynamic, aspect-ratio-locked, UI-safe screen bounds for a bundled VFX sprite sheet
     * based on the target/caster's live rendered sprite height and the available safe playfield.
     */
    fun computeDynamicSheetPlacement(
        ref: VfxSpriteSheetRef,
        spec: VfxEffectSpec,
        anchor: Offset,
        stageSize: Size,
        unitScaleRatio: Float = 1f,
        instanceScaleMultiplier: Float = 1f,
        metrics: VfxStageMetrics = VfxStageMetrics(),
        targetCount: Int = 1,
    ): VfxDynamicSheetPlacement {
        val safeLeft = metrics.safeHorizontalPx.coerceIn(0f, stageSize.width * 0.20f)
        val safeRight = (stageSize.width - safeLeft).coerceAtLeast(safeLeft + 48f)
        val safeTop = metrics.safeTopPx.coerceIn(0f, stageSize.height * 0.34f)
        val safeBottom = (stageSize.height - metrics.safeBottomPx.coerceIn(0f, stageSize.height * 0.24f))
            .coerceAtLeast(safeTop + 48f)
        val safeW = (safeRight - safeLeft).coerceAtLeast(48f)
        val safeH = (safeBottom - safeTop).coerceAtLeast(48f)

        val unitSpan = (metrics.baseUnitSpanPx * unitScaleRatio.coerceIn(0.68f, 2.25f)).coerceAtLeast(56f)
        val isMultiTeam = spec.attachment == VfxAttachmentPoint.TEAM_AURA && targetCount > 1
        val isColossalOrFull = spec.attachment == VfxAttachmentPoint.FULL_SCREEN ||
            spec.category == VfxCategory.VFX_12_MEGAZORD_COMBAT ||
            spec.category == VfxCategory.VFX_09_ULTIMATE_ATTACKS

        val footprintFactor = when {
            spec.attachment == VfxAttachmentPoint.FULL_SCREEN -> 1.75f
            isMultiTeam -> 1.58f
            spec.category == VfxCategory.VFX_12_MEGAZORD_COMBAT ||
                spec.category == VfxCategory.VFX_09_ULTIMATE_ATTACKS -> 1.62f
            spec.category == VfxCategory.VFX_11_ZORD_COMBAT -> 1.44f
            spec.category == VfxCategory.VFX_03_ELEMENTAL_COMBAT ||
                spec.category == VfxCategory.VFX_02_ENERGY_COMBAT -> 1.28f
            spec.category == VfxCategory.VFX_04_WEAPON_EFFECTS ||
                spec.category == VfxCategory.VFX_05_HEALING_SUPPORT ||
                spec.category == VfxCategory.VFX_07_DEFENSIVE ||
                spec.category == VfxCategory.VFX_08_TRANSFORMATIONS_SUMMONS -> 1.22f
            spec.category == VfxCategory.VFX_10_ENEMY_COMBAT ||
                spec.category == VfxCategory.VFX_14_VICTORY_FINISHING -> 1.24f
            else -> 1.08f
        }

        val maxWFrac = if (isColossalOrFull || isMultiTeam) 0.62f else 0.46f
        val maxHFrac = if (isColossalOrFull || isMultiTeam) 0.68f else 0.54f
        val maxMajorPx = kotlin.math.min(safeW * maxWFrac, safeH * maxHFrac).coerceAtLeast(64f)
        val minMajorPx = (metrics.baseUnitSpanPx * 0.68f).coerceIn(48f, maxMajorPx)

        val scaleFactor = instanceScaleMultiplier.coerceIn(0.75f, 1.55f)
        val desiredMajor = (unitSpan * footprintFactor * (0.72f + scaleFactor * 0.28f))
            .coerceIn(minMajorPx, maxMajorPx)

        val aspect = (ref.frameWidthPx.coerceAtLeast(1).toFloat() / ref.frameHeightPx.coerceAtLeast(1).toFloat())
            .coerceIn(0.45f, 2.4f)
        var dstWf = if (aspect >= 1f) desiredMajor else desiredMajor * aspect
        var dstHf = if (aspect >= 1f) desiredMajor / aspect else desiredMajor

        // Uniform aspect-preserving fit inside safe playfield bounds
        val maxAllowedW = safeW * 0.90f
        val maxAllowedH = safeH * 0.90f
        val fitRatio = kotlin.math.min(
            if (dstWf > maxAllowedW) maxAllowedW / dstWf else 1f,
            if (dstHf > maxAllowedH) maxAllowedH / dstHf else 1f,
        )
        dstWf *= fitRatio
        dstHf *= fitRatio

        val dstW = dstWf.roundToInt().coerceAtLeast(24)
        val dstH = dstHf.roundToInt().coerceAtLeast(24)

        val rawLeft = anchor.x - dstW * ref.originNormalized.x
        val rawTop = anchor.y - dstH * ref.originNormalized.y
        val clampedLeft = rawLeft.coerceIn(safeLeft, (safeRight - dstW).coerceAtLeast(safeLeft))
        val clampedTop = rawTop.coerceIn(safeTop, (safeBottom - dstH).coerceAtLeast(safeTop))
        val clampedCenter = Offset(
            x = clampedLeft + dstW * ref.originNormalized.x,
            y = clampedTop + dstH * ref.originNormalized.y,
        )
        val bloomRadius = (kotlin.math.max(dstW, dstH) * 0.34f).coerceIn(18f, safeH * 0.42f)

        return VfxDynamicSheetPlacement(
            dstLeft = clampedLeft.roundToInt(),
            dstTop = clampedTop.roundToInt(),
            dstWidth = dstW,
            dstHeight = dstH,
            clampedCenter = clampedCenter,
            bloomRadiusPx = bloomRadius,
        )
    }

    /**
     * Renders Layer 0/1 VFX ([VfxRenderLayer.BATTLEFIELD_FLOOR] and [VfxRenderLayer.BEHIND_UNIT])
     * strictly underneath unit sprites so ground cracks, dust clouds, and summon pillars sit
     * naturally behind fighters without covering silhouettes or HUD bars.
     */
    fun DrawScope.drawBackgroundVfxPass(
        instances: List<ActiveVfxInstance>,
        quality: VfxQualityPreset,
        resolveAnchor: (String) -> Offset?,
        stageCenter: Offset,
        metrics: VfxStageMetrics = VfxStageMetrics(
            baseUnitSpanPx = (size.minDimension * 0.32f).coerceIn(88f, 220f),
        ),
    ) {
        if (instances.isEmpty()) return
        val px = (metrics.baseUnitSpanPx / 36f).coerceIn(2.0f, 5.2f)
        val baseUnitRatio = (metrics.baseUnitSpanPx / 136f).coerceIn(0.68f, 1.85f)
        instances.forEach { inst ->
            if (VfxRenderLayer.BATTLEFIELD_FLOOR !in inst.spec.activeLayers &&
                VfxRenderLayer.BEHIND_UNIT !in inst.spec.activeLayers
            ) {
                return@forEach
            }
            val p = inst.progress
            val fade = recoveryFade(p)
            val targets = resolveTargetOffsets(inst, resolveAnchor, stageCenter)
            val primary = inst.identity.primaryColor
            val secondary = inst.identity.secondaryColor
            val targetUnitScale = inst.targetIds.firstOrNull()?.let { metrics.resolveUnitScale(it) }
                ?: metrics.resolveUnitScale(inst.attackerId)
            val s = inst.scaleMultiplier * baseUnitRatio * targetUnitScale.coerceIn(0.75f, 1.8f)

            when (inst.spec.pattern) {
                VfxRenderPattern.BATTLEFIELD_CRACK_RESIDUE,
                VfxRenderPattern.GROUND_DUST_SLAM,
                -> {
                    targets.forEach { target ->
                        val footY = (target.y + metrics.baseUnitSpanPx * 0.24f * targetUnitScale)
                            .coerceAtMost(size.height - metrics.safeBottomPx)
                        drawPixelGroundFracture(
                            center = Offset(target.x, footY),
                            px = px,
                            radius = 34f * s,
                            primary = primary,
                            secondary = secondary,
                            progress = p,
                            alpha = fade * inst.spec.alpha,
                        )
                    }
                }
                VfxRenderPattern.ZORD_SUMMON_BEACON,
                VfxRenderPattern.POWER_ACTIVATION_PILLAR,
                -> {
                    val anchor = resolveAnchor(inst.attackerId) ?: stageCenter
                    val footY = (anchor.y + metrics.baseUnitSpanPx * 0.26f)
                        .coerceAtMost(size.height - metrics.safeBottomPx)
                    drawPixelSkyPillar(
                        footCenter = Offset(anchor.x, footY),
                        topClampY = metrics.safeTopPx * 0.5f,
                        px = px,
                        widthPx = (if (inst.spec.pattern == VfxRenderPattern.ZORD_SUMMON_BEACON) 56f else 32f) * s,
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        enableBloom = quality.enableOuterGlowPass,
                    )
                }
                else -> Unit
            }
        }
    }

    /**
     * Renders Layer 3 active combat VFX passes (Base Effect, Energy Core, Outer Glow, Particles,
     * Impact Flash, Smoke Aftermath) for all active [CombatVfxManager] instances.
     * Dynamically scales to unit dimensions and respects all UI safe margins.
     */
    fun DrawScope.drawForegroundVfxPass(
        instances: List<ActiveVfxInstance>,
        quality: VfxQualityPreset,
        resolveAnchor: (String) -> Offset?,
        stageCenter: Offset,
        spriteSheetLookup: ((String) -> ImageBitmap?)? = null,
        metrics: VfxStageMetrics = VfxStageMetrics(
            baseUnitSpanPx = (size.minDimension * 0.32f).coerceIn(88f, 220f),
        ),
    ) {
        if (instances.isEmpty()) return
        val px = (metrics.baseUnitSpanPx / 36f).coerceIn(2.0f, 5.2f)
        val baseUnitRatio = (metrics.baseUnitSpanPx / 136f).coerceIn(0.68f, 1.85f)

        instances.forEach { inst ->
            // Skip pure floor-only entries already drawn in background pass
            if (inst.spec.primaryLayer == VfxRenderLayer.BATTLEFIELD_FLOOR &&
                inst.spec.pattern == VfxRenderPattern.BATTLEFIELD_CRACK_RESIDUE
            ) {
                return@forEach
            }

            val origin = resolveAnchor(inst.attackerId) ?: Offset(size.width * 0.28f, size.height * 0.56f)
            val targets = resolveTargetOffsets(inst, resolveAnchor, stageCenter)
            val primary = inst.identity.primaryColor
            val secondary = inst.identity.secondaryColor
            val p = inst.progress
            val stage = inst.currentStage
            val localP = inst.stageLocalProgress
            val fade = recoveryFade(p) * inst.spec.alpha
            val particleCount = (inst.spec.particleConfig.count * quality.particleBudgetScale).roundToInt().coerceIn(3, 28)

            val casterScale = metrics.resolveUnitScale(inst.attackerId).coerceIn(0.75f, 2.0f)
            val targetScale = inst.targetIds.firstOrNull()?.let { metrics.resolveUnitScale(it) }?.coerceIn(0.75f, 2.0f)
                ?: casterScale
            val dynamicScale = inst.scaleMultiplier * baseUnitRatio * targetScale

            // 1. Bundled Transparent PNG Sprite-Sheet Frame Playback with Dynamic UI-Safe Scaling
            val sheetName = inst.spec.spriteSheet.drawableResName
            val sheetBitmap = if (!sheetName.isNullOrBlank()) spriteSheetLookup?.invoke(sheetName) else null
            if (sheetBitmap != null) {
                val sheetAnchors = resolveSpriteSheetAnchors(inst, origin, targets, stageCenter)
                val anchorScaleRatio = if (inst.spec.attachment == VfxAttachmentPoint.CASTER_ORIGIN ||
                    inst.spec.attachment == VfxAttachmentPoint.CASTER_FEET
                ) {
                    casterScale
                } else {
                    targetScale
                }
                sheetAnchors.forEach { anchor ->
                    val placement = computeDynamicSheetPlacement(
                        ref = inst.spec.spriteSheet,
                        spec = inst.spec,
                        anchor = anchor,
                        stageSize = size,
                        unitScaleRatio = anchorScaleRatio,
                        instanceScaleMultiplier = inst.scaleMultiplier,
                        metrics = metrics,
                        targetCount = targets.size,
                    )
                    if (quality.enableOuterGlowPass && inst.spec.lightingConfig.enableLocalizedBloom) {
                        drawLocalizedBloom(
                            center = placement.clampedCenter,
                            radius = placement.bloomRadiusPx * inst.spec.lightingConfig.bloomRadiusMultiplier.coerceAtMost(1.42f),
                            color = primary,
                            alpha = inst.spec.lightingConfig.bloomAlpha * 0.68f * fade,
                        )
                    }
                    drawSpriteSheetFrame(
                        bitmap = sheetBitmap,
                        ref = inst.spec.spriteSheet,
                        frameIndex = inst.activeSpriteFrameIndex(),
                        placement = placement,
                        alpha = fade,
                        flipHorizontal = shouldFlipSpriteSheet(inst.spec.pattern, origin, placement.clampedCenter, stageCenter),
                    )
                }
            }

            // 2. Stage 1: Preparation glint / charge ring at caster weapon tip or origin
            if (stage == VfxLifecycleStage.PREPARATION) {
                val tipOffset = metrics.baseUnitSpanPx * 0.18f * casterScale
                val weaponTip = Offset(
                    x = (origin.x + (if (origin.x < size.width * 0.5f) tipOffset else -tipOffset))
                        .coerceIn(metrics.safeHorizontalPx, size.width - metrics.safeHorizontalPx),
                    y = (origin.y - metrics.baseUnitSpanPx * 0.06f * casterScale)
                        .coerceIn(metrics.safeTopPx, size.height - metrics.safeBottomPx),
                )
                drawPreparationChargeRing(
                    center = weaponTip,
                    px = px,
                    primary = primary,
                    secondary = secondary,
                    localProgress = localP,
                    scale = baseUnitRatio * casterScale,
                    enableBloom = quality.enableOuterGlowPass && inst.spec.lightingConfig.enableLocalizedBloom,
                )
            }

            // 3. Pattern-Specific HD Pixel Art Multi-Layer Render Pass
            // When a transparent PNG sprite sheet is active, keep connecting beam/projectile trajectories
            // for ranged patterns while skipping redundant full-frame procedural overlays.
            val drawFullProcedural = sheetBitmap == null || isTrajectoryPattern(inst.spec.pattern)
            if (drawFullProcedural) when (inst.spec.pattern) {
                VfxRenderPattern.SWORD_ARC_SLASH,
                VfxRenderPattern.AXE_HEAVY_CLEAVE,
                VfxRenderPattern.DAGGER_CROSS_FLURRY,
                VfxRenderPattern.STAFF_SHOCK_SWING,
                VfxRenderPattern.WEAPON_ATTACHED_TRAIL,
                -> {
                    targets.forEach { target ->
                        drawWeaponSlashCluster(
                            origin = origin,
                            target = target,
                            pattern = inst.spec.pattern,
                            px = px,
                            primary = primary,
                            secondary = secondary,
                            progress = p,
                            scale = dynamicScale,
                            enableBloom = quality.enableOuterGlowPass,
                        )
                    }
                }

                VfxRenderPattern.SPEAR_PIERCE_THRUST,
                VfxRenderPattern.BOW_ENERGY_VOLLEY,
                VfxRenderPattern.BLASTER_BARRAGE,
                VfxRenderPattern.ENERGY_BLAST_BOLT,
                -> {
                    targets.forEachIndexed { idx, target ->
                        drawPixelProjectileVolley(
                            origin = origin,
                            target = target,
                            px = px,
                            primary = primary,
                            secondary = secondary,
                            progress = p,
                            boltCount = if (inst.spec.pattern == VfxRenderPattern.BLASTER_BARRAGE) 3 else if (inst.spec.pattern == VfxRenderPattern.BOW_ENERGY_VOLLEY) 2 else 1,
                            seed = idx,
                            scale = dynamicScale,
                            enableBloom = quality.enableOuterGlowPass,
                        )
                    }
                }

                VfxRenderPattern.GRID_POWER_SURGE,
                VfxRenderPattern.ENERGY_BEAM_CANNON,
                VfxRenderPattern.ENERGY_WAVE_SWEEP,
                VfxRenderPattern.ENERGY_SPHERE_DETONATION,
                VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE,
                -> {
                    targets.forEach { target ->
                        drawEnergyBeamOrWave(
                            origin = origin,
                            target = target,
                            pattern = inst.spec.pattern,
                            px = px,
                            primary = primary,
                            secondary = secondary,
                            progress = p,
                            scale = dynamicScale,
                            enableBloom = quality.enableOuterGlowPass,
                        )
                    }
                }

                VfxRenderPattern.ELEMENTAL_SIGNATURE_BURST -> {
                    val elem = inst.spec.element.takeIf { it != VfxElementType.NONE } ?: inst.identity.element
                    targets.forEach { target ->
                        drawElementalBurst(
                            origin = origin,
                            target = target,
                            element = elem,
                            px = px,
                            progress = p,
                            scale = dynamicScale,
                            enableBloom = quality.enableOuterGlowPass,
                        )
                    }
                }

                VfxRenderPattern.HEAL_SINGLE_BEACON,
                VfxRenderPattern.HEAL_TEAM_SANCTUARY,
                VfxRenderPattern.ENERGY_RESTORE_RING,
                VfxRenderPattern.CLEANSE_PURIFICATION,
                -> {
                    drawHealingAndSupportVfx(
                        targets = targets,
                        pattern = inst.spec.pattern,
                        px = px,
                        primary = inst.spec.defaultPrimaryColor,
                        secondary = inst.spec.defaultSecondaryColor,
                        progress = p,
                        scale = dynamicScale,
                        enableBloom = quality.enableOuterGlowPass,
                    )
                }

                VfxRenderPattern.STATUS_GEOMETRIC_GLYPH -> {
                    val glyph = inst.spec.statusGlyph ?: VfxStatusGlyph.UPWARD_CHEVRONS
                    targets.forEach { target ->
                        drawGeometricStatusBurst(
                            center = target,
                            glyph = glyph,
                            px = px,
                            primary = inst.spec.defaultPrimaryColor,
                            secondary = inst.spec.defaultSecondaryColor,
                            progress = p,
                            scale = dynamicScale,
                        )
                    }
                }

                VfxRenderPattern.DEFENSE_HEX_SHIELD,
                VfxRenderPattern.SHIELD_IMPACT_RIPPLE,
                VfxRenderPattern.SHIELD_SHATTER_BURST,
                -> {
                    targets.forEach { target ->
                        drawDefensiveShieldEffect(
                            center = target,
                            pattern = inst.spec.pattern,
                            px = px,
                            primary = inst.spec.defaultPrimaryColor,
                            secondary = inst.spec.defaultSecondaryColor,
                            progress = p,
                            scale = dynamicScale,
                            enableBloom = quality.enableOuterGlowPass,
                        )
                    }
                }

                VfxRenderPattern.ZORD_MECHANICAL_CANNON,
                VfxRenderPattern.ZORD_MISSILE_SALVO,
                VfxRenderPattern.ZORD_COMPONENT_BREAK_SPARKS,
                -> {
                    targets.forEach { target ->
                        drawZordMechanicalVfx(
                            origin = origin,
                            target = target,
                            pattern = inst.spec.pattern,
                            px = px,
                            primary = primary,
                            secondary = secondary,
                            progress = p,
                            scale = dynamicScale,
                            enableBloom = quality.enableOuterGlowPass,
                        )
                    }
                }

                VfxRenderPattern.MEGAZORD_COLOSSAL_SLASH,
                VfxRenderPattern.MEGAZORD_FINISHER_BEAM,
                VfxRenderPattern.ULTIMATE_FINISHER_NOVA,
                -> {
                    targets.forEach { target ->
                        drawColossalMegazordOrUltimateVfx(
                            origin = origin,
                            target = target,
                            pattern = inst.spec.pattern,
                            px = px,
                            primary = primary,
                            secondary = secondary,
                            progress = p,
                            scale = dynamicScale,
                            enableBloom = quality.enableOuterGlowPass,
                        )
                    }
                }

                VfxRenderPattern.ENEMY_DARK_STRIKE,
                VfxRenderPattern.ENEMY_FACTION_BEAM,
                VfxRenderPattern.BOSS_PHASE_AURA,
                -> {
                    targets.forEach { target ->
                        drawEnemyFactionVfx(
                            origin = origin,
                            target = target,
                            pattern = inst.spec.pattern,
                            px = px,
                            primary = primary,
                            secondary = secondary,
                            progress = p,
                            scale = dynamicScale,
                            enableBloom = quality.enableOuterGlowPass,
                        )
                    }
                }

                VfxRenderPattern.TARGET_DEFEAT_DISSOLVE,
                VfxRenderPattern.VICTORY_CELEBRATION_BURST,
                -> {
                    targets.forEach { target ->
                        drawVictoryOrDefeatVfx(
                            center = target,
                            isVictory = inst.spec.pattern == VfxRenderPattern.VICTORY_CELEBRATION_BURST,
                            px = px,
                            primary = primary,
                            secondary = secondary,
                            progress = p,
                            scale = dynamicScale,
                        )
                    }
                }

                VfxRenderPattern.POWER_ACTIVATION_PILLAR,
                VfxRenderPattern.WEAPON_SUMMON_FLASH,
                VfxRenderPattern.ZORD_SUMMON_BEACON,
                VfxRenderPattern.MELEE_IMPACT_BURST,
                VfxRenderPattern.BLUNT_CRUSH_WAVE,
                VfxRenderPattern.GROUND_DUST_SLAM,
                VfxRenderPattern.BATTLEFIELD_CRACK_RESIDUE,
                VfxRenderPattern.BATTLEFIELD_SMOKE_EMBERS,
                -> {
                    targets.forEach { target ->
                        drawPixelStarburstImpact(
                            center = target,
                            px = px,
                            primary = primary,
                            secondary = secondary,
                            progress = p,
                            scale = dynamicScale,
                            enableBloom = quality.enableOuterGlowPass,
                        )
                    }
                }
            }

            // 4. Layer 5 & 7: Deterministic Crisp Pixel Particle Burst & Controlled Smoke Aftermath
            if (p >= inst.spec.timing.executionEnd * 0.7f) {
                val particleT = ((p - inst.spec.timing.executionEnd * 0.7f) / (1f - inst.spec.timing.executionEnd * 0.7f)).coerceIn(0f, 1f)
                val rawBurst = targets.firstOrNull() ?: origin
                val burstAnchor = Offset(
                    x = rawBurst.x.coerceIn(metrics.safeHorizontalPx, size.width - metrics.safeHorizontalPx),
                    y = rawBurst.y.coerceIn(metrics.safeTopPx, size.height - metrics.safeBottomPx),
                )
                val safeSpread = (inst.spec.particleConfig.spreadRadiusDp * baseUnitRatio * 0.72f * dynamicScale)
                    .coerceIn(18f, kotlin.math.min(size.width, size.height) * 0.24f)
                drawDeterministicPixelParticles(
                    center = burstAnchor,
                    px = px * inst.spec.particleConfig.pixelSizeScale,
                    count = particleCount,
                    shape = inst.spec.particleConfig.shape,
                    primary = primary,
                    secondary = secondary,
                    spreadPx = safeSpread,
                    riseBias = inst.spec.particleConfig.riseBias,
                    t = particleT,
                    alpha = fade,
                    seed = inst.instanceId.toInt(),
                )
            }
        }
    }

    /**
     * Draws clean, non-color-only persistent geometric status indicators AND character-attached
     * Option B pixel-art sustained status VFX (Burn embers/flames, Poison rising miasma bubbles,
     * Sleep floating Z-motes, Stun orbiting stars, Freeze/Lockdown crystalline lattice, Shock/Energy
     * Disruption arcs, Corruption dark tendrils, Blind/Accuracy Down optic static) for units
     * carrying active [StatusEffectType] buffs or debuffs, dynamically positioned on the unit
     * and clamped cleanly below top HUD bars so indicators never cover silhouettes or telemetry.
     */
    fun DrawScope.drawSustainedStatusIndicators(
        unit: CombatUnit,
        unitCenter: Offset,
        unitScale: Float,
        pulsePhase: Float,
        safeTopPx: Float = 36f,
    ) {
        if (!unit.isAlive || unit.statuses.isEmpty()) return
        val spriteSpanPx = (94f * unitScale).coerceIn(72f, 260f)
        val px = (spriteSpanPx / 46f).coerceIn(2.0f, 4.2f)
        val haloY = (unitCenter.y - spriteSpanPx * 0.54f).coerceAtLeast(safeTopPx + px * 4f)
        val spacingPx = (spriteSpanPx * 0.16f).coerceIn(14f, 30f)

        // 1. Character-attached persistent on-body Option B pixel-art status effects
        unit.statuses.take(4).forEachIndexed { idx, active ->
            drawPersistentCharacterAttachedStatusEffect(
                statusType = active.type,
                unitCenter = unitCenter,
                spriteSpanPx = spriteSpanPx,
                px = px,
                pulsePhase = (pulsePhase + idx * 0.23f) % 1f,
                safeTopPx = safeTopPx,
            )
        }

        // 2. Top helmet halo geometric status glyphs
        unit.statuses.take(3).forEachIndexed { idx, active ->
            val xOffset = (idx - (minOf(unit.statuses.size, 3) - 1) / 2f) * spacingPx
            val anchor = Offset(
                x = (unitCenter.x + xOffset).coerceIn(px * 5f, size.width - px * 5f),
                y = haloY + sin(pulsePhase * 6.283f + idx) * (px * 0.7f),
            )
            val glyph = CombatVfxRegistry.statusGlyphFor(active.type)
            val spec = CombatVfxRegistry.getById("vfx_status_${active.type.name.lowercase()}")
            val c1 = spec?.defaultPrimaryColor ?: VfxPaletteTokens.MorphinCrestGold
            val c2 = spec?.defaultSecondaryColor ?: Color.White
            drawCompactStatusGlyph(anchor, glyph, px * 0.88f, c1, c2, pulsePhase)
        }
    }

    private fun DrawScope.drawPersistentCharacterAttachedStatusEffect(
        statusType: StatusEffectType,
        unitCenter: Offset,
        spriteSpanPx: Float,
        px: Float,
        pulsePhase: Float,
        safeTopPx: Float,
    ) {
        val bodyRadius = spriteSpanPx * 0.30f
        val torsoY = unitCenter.y.coerceAtLeast(safeTopPx + px * 6f)
        val headY = (unitCenter.y - spriteSpanPx * 0.36f).coerceAtLeast(safeTopPx + px * 3f)
        val feetY = (unitCenter.y + spriteSpanPx * 0.32f).coerceAtMost(size.height - px * 4f)

        when (statusType) {
            StatusEffectType.BURN -> {
                // Flickering 5-tone pixel flame tongues & rising embers along character torso/shoulders
                for (i in 0 until 4) {
                    val cycle = (pulsePhase + i * 0.25f) % 1f
                    val laneX = unitCenter.x + (i - 1.5f) * (bodyRadius * 0.55f) + sin((cycle + i) * 6.283f) * px * 1.4f
                    val flameY = feetY - cycle * (spriteSpanPx * 0.52f)
                    val fade = (1f - kotlin.math.abs(cycle - 0.45f) * 1.6f).coerceIn(0.25f, 0.95f)
                    snapPixel(laneX - px * 1.1f, flameY - px * 1.1f, 2.4f, 2.8f, px, VfxPaletteTokens.InkOutline.copy(alpha = fade * 0.75f))
                    snapPixel(laneX - px * 0.6f, flameY - px * 0.6f, 1.6f, 2.0f, px, Color(0xFFE52521).copy(alpha = fade * 0.90f))
                    snapPixel(laneX - px * 0.3f, flameY - px * 0.3f, 1.1f, 1.4f, px, Color(0xFFFF6D00).copy(alpha = fade * 0.95f))
                    snapPixel(laneX, flameY, 0.7f, 0.8f, px, Color(0xFFFFF59D).copy(alpha = fade))
                }
            }
            StatusEffectType.POISON -> {
                // Rising toxic violet-emerald bubbles around waist & chest
                for (i in 0 until 4) {
                    val cycle = (pulsePhase + i * 0.27f) % 1f
                    val bx = unitCenter.x + cos((i * 1.7f + cycle * 4f).toDouble()).toFloat() * (bodyRadius * 0.72f)
                    val by = feetY - cycle * (spriteSpanPx * 0.56f)
                    val r = px * (1.1f + (i % 2) * 0.45f)
                    val alpha = (1f - cycle * 0.85f).coerceIn(0.25f, 0.92f)
                    drawCircle(color = VfxPaletteTokens.InkOutline.copy(alpha = alpha * 0.8f), radius = r + px * 0.45f, center = Offset(bx, by))
                    drawCircle(color = Color(0xFFA855F7).copy(alpha = alpha * 0.88f), radius = r, center = Offset(bx, by))
                    snapPixel(bx - px * 0.35f, by - px * 0.35f, 0.7f, 0.7f, px, Color(0xFF4ADE80).copy(alpha = alpha))
                }
            }
            StatusEffectType.SLEEP -> {
                // Crisp stepped pixel "Z" sleep motes & dream sparkles drifting above head/shoulder
                for (i in 0..1) {
                    val cycle = (pulsePhase + i * 0.5f) % 1f
                    val zx = unitCenter.x + bodyRadius * 0.45f + cycle * px * 5f
                    val zy = (headY - cycle * px * 7f).coerceAtLeast(safeTopPx + px * 2f)
                    val alpha = (1f - kotlin.math.abs(cycle - 0.5f) * 1.7f).coerceIn(0.3f, 0.95f)
                    val s = px * (0.85f + i * 0.25f)
                    snapPixel(zx - s * 1.4f, zy - s * 1.4f, 3.2f, 3.2f, s, VfxPaletteTokens.InkOutline.copy(alpha = alpha * 0.7f))
                    snapPixel(zx - s, zy - s, 2.4f, 0.75f, s, Color(0xFF93C5FD).copy(alpha = alpha))
                    snapPixel(zx - s * 0.2f, zy - s * 0.2f, 0.9f, 0.75f, s, Color.White.copy(alpha = alpha))
                    snapPixel(zx - s, zy + s * 0.55f, 2.4f, 0.75f, s, Color(0xFF93C5FD).copy(alpha = alpha))
                }
            }
            StatusEffectType.STUN -> {
                // Orbiting golden-white pixel stars around helmet
                for (i in 0..2) {
                    val angle = pulsePhase * 6.283f + i * 2.094f
                    val sx = unitCenter.x + cos(angle) * (bodyRadius * 0.82f)
                    val sy = headY + sin(angle) * (px * 2.2f)
                    drawOutlinedPixel(sx, sy, px * 0.95f, if (i == 0) Color.White else Color(0xFFFFEA00), 0.92f)
                }
            }
            StatusEffectType.COMBAT_LOCKDOWN, StatusEffectType.GRID_SUPPRESSION -> {
                // Crystalline containment / lockdown frame brackets around torso
                val w = bodyRadius * 0.85f
                val h = spriteSpanPx * 0.22f
                val c = if (statusType == StatusEffectType.COMBAT_LOCKDOWN) Color(0xFFA5F3FC) else Color(0xFFC084FC)
                drawLine(color = VfxPaletteTokens.InkOutline.copy(alpha = 0.75f), start = Offset(unitCenter.x - w, torsoY - h * 0.4f), end = Offset(unitCenter.x + w, torsoY + h * 0.4f), strokeWidth = px * 1.8f)
                drawLine(color = c.copy(alpha = 0.88f), start = Offset(unitCenter.x - w, torsoY - h * 0.4f), end = Offset(unitCenter.x + w, torsoY + h * 0.4f), strokeWidth = px * 1.0f)
                drawLine(color = Color.White.copy(alpha = 0.82f), start = Offset(unitCenter.x - w, torsoY + h * 0.4f), end = Offset(unitCenter.x + w, torsoY - h * 0.4f), strokeWidth = px * 0.8f)
            }
            StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.MORPH_DISRUPTION, StatusEffectType.ENERGY_DRAIN -> {
                // Snapping voltaic/disruption lightning arcs across torso
                val arcX1 = unitCenter.x - bodyRadius * 0.65f
                val arcX2 = unitCenter.x + bodyRadius * 0.65f
                val midY = torsoY + sin(pulsePhase * 12.56f) * px * 2.5f
                drawLine(color = VfxPaletteTokens.InkOutline.copy(alpha = 0.75f), start = Offset(arcX1, torsoY - px * 2f), end = Offset(unitCenter.x, midY), strokeWidth = px * 1.7f)
                drawLine(color = Color(0xFF38F6FF).copy(alpha = 0.92f), start = Offset(arcX1, torsoY - px * 2f), end = Offset(unitCenter.x, midY), strokeWidth = px * 0.95f)
                drawLine(color = Color.White.copy(alpha = 0.92f), start = Offset(unitCenter.x, midY), end = Offset(arcX2, torsoY + px * 2f), strokeWidth = px * 0.85f)
            }
            StatusEffectType.CORRUPTION, StatusEffectType.ARMOR_BREAK, StatusEffectType.WEAKEN, StatusEffectType.ACCURACY_DOWN -> {
                // Jagged crimson/violet corruption or fracture shards around torso
                val shardCol = if (statusType == StatusEffectType.CORRUPTION) Color(0xFFD946EF) else Color(0xFFF43F5E)
                for (i in -1..1 step 2) {
                    val sx = unitCenter.x + i * bodyRadius * 0.68f
                    val sy = torsoY + sin(pulsePhase * 6.283f + i) * px * 1.8f
                    drawOutlinedPixel(sx, sy, px * 0.95f, shardCol, 0.88f)
                }
            }
            StatusEffectType.SHIELD, StatusEffectType.DEF_UP, StatusEffectType.ATK_UP, StatusEffectType.EVASION_UP -> {
                // Subtle ascending buff motes along character flanks
                val buffCol = when (statusType) {
                    StatusEffectType.ATK_UP -> Color(0xFFFFD54F)
                    StatusEffectType.DEF_UP, StatusEffectType.SHIELD -> Color(0xFF38F6FF)
                    else -> Color(0xFF4ADE80)
                }
                for (i in -1..1 step 2) {
                    val cycle = (pulsePhase + if (i < 0) 0f else 0.5f) % 1f
                    val mx = unitCenter.x + i * bodyRadius * 0.76f
                    val my = feetY - cycle * (spriteSpanPx * 0.48f)
                    drawOutlinedPixel(mx, my, px * 0.85f, buffCol, 0.82f)
                }
            }
        }
    }

    // =========================================================================
    // INTERNAL PIXEL-ART PRIMITIVES & LAYER HELPERS
    // =========================================================================

    private fun DrawScope.snapPixel(x: Float, y: Float, wUnits: Float, hUnits: Float, px: Float, color: Color) {
        val sx = floor(x / px) * px
        val sy = floor(y / px) * px
        drawRect(
            color = color,
            topLeft = Offset(sx, sy),
            size = Size(wUnits * px + 0.35f, hUnits * px + 0.35f),
        )
    }

    private fun DrawScope.drawOutlinedPixel(x: Float, y: Float, px: Float, core: Color, alpha: Float) {
        snapPixel(x - px * 0.4f, y - px * 0.4f, 1.8f, 1.8f, px, VfxPaletteTokens.InkOutline.copy(alpha = alpha * 0.85f))
        snapPixel(x, y, 1.1f, 1.1f, px, core.copy(alpha = alpha))
    }

    private fun DrawScope.drawLocalizedBloom(center: Offset, radius: Float, color: Color, alpha: Float) {
        if (alpha <= 0.01f || radius <= 2f) return
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.copy(alpha = alpha), color.copy(alpha = alpha * 0.30f), Color.Transparent),
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
            blendMode = BlendMode.Screen,
        )
    }

    private fun DrawScope.drawSpriteSheetFrame(
        bitmap: ImageBitmap,
        ref: VfxSpriteSheetRef,
        frameIndex: Int,
        placement: VfxDynamicSheetPlacement,
        alpha: Float,
        flipHorizontal: Boolean = false,
    ) {
        val cols = ref.columns.coerceAtLeast(1)
        val rows = ref.rows.coerceAtLeast(1)
        val col = frameIndex % cols
        val row = (frameIndex / cols).coerceAtMost(rows - 1)
        val srcW = (bitmap.width / cols).coerceAtLeast(1)
        val srcH = (bitmap.height / rows).coerceAtLeast(1)
        if (flipHorizontal) {
            scale(scaleX = -1f, scaleY = 1f, pivot = placement.clampedCenter) {
                drawImage(
                    image = bitmap,
                    srcOffset = IntOffset(col * srcW, row * srcH),
                    srcSize = IntSize(srcW, srcH),
                    dstOffset = IntOffset(placement.dstLeft, placement.dstTop),
                    dstSize = IntSize(placement.dstWidth, placement.dstHeight),
                    alpha = alpha.coerceIn(0f, 1f),
                    filterQuality = FilterQuality.None,
                )
            }
        } else {
            drawImage(
                image = bitmap,
                srcOffset = IntOffset(col * srcW, row * srcH),
                srcSize = IntSize(srcW, srcH),
                dstOffset = IntOffset(placement.dstLeft, placement.dstTop),
                dstSize = IntSize(placement.dstWidth, placement.dstHeight),
                alpha = alpha.coerceIn(0f, 1f),
                filterQuality = FilterQuality.None,
            )
        }
    }

    private fun resolveSpriteSheetAnchors(
        inst: ActiveVfxInstance,
        origin: Offset,
        targets: List<Offset>,
        stageCenter: Offset,
    ): List<Offset> {
        if (inst.spec.attachment == VfxAttachmentPoint.FULL_SCREEN ||
            (inst.spec.attachment == VfxAttachmentPoint.TEAM_AURA && targets.size > 1)
        ) {
            val avg = if (targets.isEmpty()) {
                stageCenter
            } else {
                Offset(
                    targets.map { it.x }.average().toFloat(),
                    targets.map { it.y }.average().toFloat(),
                )
            }
            return listOf(avg)
        }
        if (inst.spec.attachment == VfxAttachmentPoint.CASTER_ORIGIN ||
            inst.spec.attachment == VfxAttachmentPoint.CASTER_FEET
        ) {
            return listOf(origin)
        }
        return targets.take(4).ifEmpty { listOf(origin) }
    }

    private fun shouldFlipSpriteSheet(
        pattern: VfxRenderPattern,
        origin: Offset,
        anchor: Offset,
        stageCenter: Offset,
    ): Boolean = when (pattern) {
        VfxRenderPattern.DEFENSE_HEX_SHIELD,
        VfxRenderPattern.SHIELD_IMPACT_RIPPLE,
        -> anchor.x > stageCenter.x

        VfxRenderPattern.SWORD_ARC_SLASH,
        VfxRenderPattern.AXE_HEAVY_CLEAVE,
        VfxRenderPattern.SPEAR_PIERCE_THRUST,
        VfxRenderPattern.DAGGER_CROSS_FLURRY,
        VfxRenderPattern.STAFF_SHOCK_SWING,
        VfxRenderPattern.WEAPON_ATTACHED_TRAIL,
        VfxRenderPattern.BOW_ENERGY_VOLLEY,
        VfxRenderPattern.BLASTER_BARRAGE,
        VfxRenderPattern.ENERGY_BLAST_BOLT,
        VfxRenderPattern.ENERGY_BEAM_CANNON,
        VfxRenderPattern.ZORD_MECHANICAL_CANNON,
        VfxRenderPattern.ENEMY_FACTION_BEAM,
        VfxRenderPattern.ENEMY_DARK_STRIKE,
        -> origin.x > anchor.x

        else -> false
    }

    private fun isTrajectoryPattern(pattern: VfxRenderPattern): Boolean = when (pattern) {
        VfxRenderPattern.SPEAR_PIERCE_THRUST,
        VfxRenderPattern.BOW_ENERGY_VOLLEY,
        VfxRenderPattern.BLASTER_BARRAGE,
        VfxRenderPattern.ENERGY_BLAST_BOLT,
        VfxRenderPattern.GRID_POWER_SURGE,
        VfxRenderPattern.ENERGY_BEAM_CANNON,
        VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE,
        VfxRenderPattern.ZORD_MECHANICAL_CANNON,
        VfxRenderPattern.ZORD_MISSILE_SALVO,
        VfxRenderPattern.MEGAZORD_FINISHER_BEAM,
        VfxRenderPattern.ENEMY_FACTION_BEAM,
        -> true

        else -> false
    }

    private fun DrawScope.drawPreparationChargeRing(
        center: Offset,
        px: Float,
        primary: Color,
        secondary: Color,
        localProgress: Float,
        scale: Float,
        enableBloom: Boolean,
    ) {
        val radius = (22f * (1f - localProgress * 0.55f)) * scale
        val alpha = (0.35f + localProgress * 0.6f).coerceIn(0f, 0.95f)
        if (enableBloom) {
            drawLocalizedBloom(center, radius * 1.5f, primary, alpha * 0.32f)
        }
        drawCircle(
            color = primary.copy(alpha = alpha),
            radius = radius,
            center = center,
            style = Stroke(width = px * 0.9f),
        )
        // 4 inward-converging pixel spark nodes
        for (i in 0 until 4) {
            val a = i * (PI / 2.0) + localProgress * 1.4
            val dist = radius * 1.15f
            drawOutlinedPixel(
                x = center.x + cos(a).toFloat() * dist,
                y = center.y + sin(a).toFloat() * dist,
                px = px,
                core = if (i % 2 == 0) Color.White else secondary,
                alpha = alpha,
            )
        }
    }

    private fun DrawScope.drawWeaponSlashCluster(
        origin: Offset,
        target: Offset,
        pattern: VfxRenderPattern,
        px: Float,
        primary: Color,
        secondary: Color,
        progress: Float,
        scale: Float,
        enableBloom: Boolean,
    ) {
        val fade = recoveryFade(progress)
        val sweepP = ((progress - 0.12f) / 0.56f).coerceIn(0f, 1f)
        if (sweepP <= 0f) return
        val r = (34f * scale) * (if (pattern == VfxRenderPattern.AXE_HEAVY_CLEAVE) 1.25f else 1.0f)
        if (enableBloom) {
            drawLocalizedBloom(target, r * 1.45f, primary, 0.36f * fade)
        }
        val slashCount = if (pattern == VfxRenderPattern.DAGGER_CROSS_FLURRY) 2 else 1
        for (sIdx in 0 until slashCount) {
            val angleOffset = if (sIdx == 0) -0.9f else 0.7f
            val steps = 11
            val visibleSteps = (steps * sweepP).roundToInt().coerceIn(1, steps)
            for (i in 0 until visibleSteps) {
                val frac = i.toFloat() / (steps - 1).coerceAtLeast(1)
                val theta = angleOffset + (frac - 0.5f) * 2.2f
                val sx = target.x + cos(theta) * r * (if (sIdx == 0) 1f else -0.9f)
                val sy = target.y + sin(theta) * r * 0.85f
                val thick = (1f - kotlin.math.abs(frac - 0.5f) * 1.5f).coerceIn(0.45f, 1.35f)
                snapPixel(sx - px, sy - px, 2.2f * thick, 2.2f * thick, px, VfxPaletteTokens.InkOutline.copy(alpha = fade * 0.7f))
                snapPixel(sx, sy, 1.6f * thick, 1.6f * thick, px, primary.copy(alpha = fade * 0.92f))
                snapPixel(sx, sy, 0.9f * thick, 0.9f * thick, px, Color.White.copy(alpha = fade * 0.95f))
            }
        }
        // Subtle trail bridge from weapon origin to impact
        val mid = Offset((origin.x + target.x) * 0.5f, (origin.y + target.y) * 0.5f - 8f)
        drawLine(
            color = secondary.copy(alpha = fade * 0.38f),
            start = origin,
            end = mid,
            strokeWidth = px * 1.2f,
            cap = StrokeCap.Square,
        )
    }

    private fun DrawScope.drawPixelProjectileVolley(
        origin: Offset,
        target: Offset,
        px: Float,
        primary: Color,
        secondary: Color,
        progress: Float,
        boltCount: Int,
        seed: Int,
        scale: Float,
        enableBloom: Boolean,
    ) {
        val fade = recoveryFade(progress)
        for (b in 0 until boltCount) {
            val delayOffset = b * 0.09f
            val flight = ((progress - 0.10f - delayOffset) / 0.38f).coerceIn(0f, 1f)
            if (flight in 0.01f..0.99f) {
                val yArc = (b - (boltCount - 1) / 2f) * 12f + sin(flight * PI).toFloat() * -10f
                val head = Offset(
                    origin.x + (target.x - origin.x) * flight,
                    origin.y + (target.y - origin.y) * flight + yArc,
                )
                val tailFrac = (flight - 0.22f).coerceAtLeast(0f)
                val tail = Offset(
                    origin.x + (target.x - origin.x) * tailFrac,
                    origin.y + (target.y - origin.y) * tailFrac + yArc * 0.6f,
                )
                if (enableBloom) drawLocalizedBloom(head, 16f * scale, primary, 0.42f * fade)
                drawLine(color = primary.copy(alpha = 0.85f * fade), start = tail, end = head, strokeWidth = px * 2.1f, cap = StrokeCap.Square)
                drawLine(color = Color.White.copy(alpha = 0.95f * fade), start = tail, end = head, strokeWidth = px * 0.9f, cap = StrokeCap.Square)
                drawOutlinedPixel(head.x, head.y, px * 1.2f, secondary, fade)
            }
        }
        if (progress >= 0.44f) {
            drawPixelStarburstImpact(target, px, primary, secondary, ((progress - 0.44f) / 0.56f).coerceIn(0f, 1f), scale, enableBloom)
        }
    }

    private fun DrawScope.drawEnergyBeamOrWave(
        origin: Offset,
        target: Offset,
        pattern: VfxRenderPattern,
        px: Float,
        primary: Color,
        secondary: Color,
        progress: Float,
        scale: Float,
        enableBloom: Boolean,
    ) {
        val fade = recoveryFade(progress)
        val beamP = ((progress - 0.14f) / 0.42f).coerceIn(0f, 1f)
        if (beamP <= 0f) return
        val endPt = Offset(origin.x + (target.x - origin.x) * beamP, origin.y + (target.y - origin.y) * beamP)
        val width = (if (pattern == VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE) 6.2f else 4.2f) * px * scale
        if (enableBloom) {
            drawLocalizedBloom(endPt, width * 2.6f, primary, 0.46f * fade)
        }
        drawLine(color = VfxPaletteTokens.InkOutline.copy(alpha = 0.65f * fade), start = origin, end = endPt, strokeWidth = width + px * 1.2f, cap = StrokeCap.Square)
        drawLine(color = primary.copy(alpha = 0.88f * fade), start = origin, end = endPt, strokeWidth = width, cap = StrokeCap.Square)
        drawLine(color = secondary.copy(alpha = 0.92f * fade), start = origin, end = endPt, strokeWidth = width * 0.58f, cap = StrokeCap.Square)
        drawLine(color = Color.White.copy(alpha = 0.96f * fade), start = origin, end = endPt, strokeWidth = width * 0.28f, cap = StrokeCap.Square)
        if (beamP >= 0.85f) {
            drawPixelStarburstImpact(target, px, primary, secondary, ((progress - 0.45f) / 0.55f).coerceIn(0f, 1f), scale * 1.15f, enableBloom)
        }
    }

    private fun DrawScope.drawElementalBurst(
        origin: Offset,
        target: Offset,
        element: VfxElementType,
        px: Float,
        progress: Float,
        scale: Float,
        enableBloom: Boolean,
    ) {
        val fade = recoveryFade(progress)
        val impactP = ((progress - 0.18f) / 0.65f).coerceIn(0f, 1f)
        if (impactP <= 0f) return
        val r = (24f + impactP * 28f) * scale
        if (enableBloom) {
            drawLocalizedBloom(target, r * 1.6f, element.glowColor, 0.45f * fade)
        }
        when (element) {
            VfxElementType.LIGHTNING -> {
                // Crisp jagged pixel lightning bolt from sky/origin into target
                val segments = 6
                var prev = Offset(target.x + (origin.x - target.x) * 0.35f, target.y - 78f * scale)
                for (i in 1..segments) {
                    val frac = i.toFloat() / segments
                    val jitter = if (i == segments) 0f else (if (i % 2 == 0) 14f else -14f) * scale
                    val next = Offset(prev.x + (target.x - prev.x) * frac + jitter, prev.y + (target.y - prev.y) * frac)
                    drawLine(color = element.coreColor.copy(alpha = fade), start = prev, end = next, strokeWidth = px * 2.0f)
                    drawLine(color = Color.White.copy(alpha = fade), start = prev, end = next, strokeWidth = px * 0.9f)
                    prev = next
                }
            }
            VfxElementType.ICE -> {
                // Crisp hexagonal frost crystal ring
                drawPolygonOutline(target, r * 0.8f, 6, px * 1.3f, element.coreColor.copy(alpha = fade))
                drawPolygonOutline(target, r * 0.5f, 6, px * 0.8f, Color.White.copy(alpha = fade))
            }
            VfxElementType.WIND -> {
                // Layered cyclone spiral ribbons
                for (ring in 0..2) {
                    val ry = target.y + (16f - ring * 16f) * scale
                    val rx = (18f + ring * 10f) * scale
                    drawOval(
                        color = element.coreColor.copy(alpha = fade * 0.85f),
                        topLeft = Offset(target.x - rx, ry - rx * 0.25f),
                        size = Size(rx * 2f, rx * 0.5f),
                        style = Stroke(width = px * 1.1f),
                    )
                }
            }
            VfxElementType.EARTH -> {
                // Rising seismic rock pillars
                for (i in -1..1) {
                    val bx = target.x + i * 16f * scale
                    val hRock = (14f + (1 - kotlin.math.abs(i)) * 14f) * impactP * scale
                    snapPixel(bx - px * 2f, target.y + 18f - hRock, 4f, hRock / px, px, element.glowColor.copy(alpha = fade))
                    snapPixel(bx - px, target.y + 18f - hRock, 2f, hRock / px, px, element.rimColor.copy(alpha = fade))
                }
            }
            VfxElementType.WATER -> {
                // Expanding pressurized concentric hydro rings
                drawCircle(color = element.coreColor.copy(alpha = fade * 0.88f), radius = r * 0.9f, center = target, style = Stroke(width = px * 1.6f))
                drawCircle(color = element.rimColor.copy(alpha = fade * 0.9f), radius = r * 0.55f, center = target, style = Stroke(width = px * 0.9f))
            }
            VfxElementType.DARKNESS -> {
                // Imploding violet-obsidian vortex shards
                drawCircle(color = element.glowColor.copy(alpha = fade * 0.72f), radius = r * 0.65f, center = target)
                drawCircle(color = element.rimColor.copy(alpha = fade * 0.9f), radius = r * 0.85f, center = target, style = Stroke(width = px * 1.4f))
            }
            VfxElementType.FIRE,
            VfxElementType.LIGHT,
            VfxElementType.POISON,
            VfxElementType.CORROSIVE,
            VfxElementType.NONE,
            -> {
                drawPixelStarburstImpact(target, px, element.coreColor, element.rimColor, impactP, scale, enableBloom)
            }
        }
    }

    private fun DrawScope.drawHealingAndSupportVfx(
        targets: List<Offset>,
        pattern: VfxRenderPattern,
        px: Float,
        primary: Color,
        secondary: Color,
        progress: Float,
        scale: Float,
        enableBloom: Boolean,
    ) {
        val fade = recoveryFade(progress)
        // Team-wide link wave when targeting multiple allies
        if (pattern == VfxRenderPattern.HEAL_TEAM_SANCTUARY || pattern == VfxRenderPattern.CLEANSE_PURIFICATION) {
            if (targets.size > 1) {
                for (i in 0 until targets.lastIndex) {
                    drawLine(
                        color = secondary.copy(alpha = fade * 0.55f),
                        start = targets[i],
                        end = targets[i + 1],
                        strokeWidth = px * 1.4f,
                    )
                }
            }
        }
        targets.forEach { target ->
            if (enableBloom) drawLocalizedBloom(target, 34f * scale, primary, 0.38f * fade)
            // Rising golden/emerald beacon ring around feet & torso
            val ringY = target.y + 20f - progress * 46f
            val ringW = 28f * scale
            drawOval(
                color = primary.copy(alpha = fade * 0.9f),
                topLeft = Offset(target.x - ringW, ringY - 6f),
                size = Size(ringW * 2f, 12f),
                style = Stroke(width = px * 1.3f),
            )
            // Crisp pixel cross (+) restoration emblem rising above target
            val crossY = target.y - 16f - progress * 22f
            snapPixel(target.x - px * 2f, crossY, 5f, 1.5f, px, primary.copy(alpha = fade))
            snapPixel(target.x - px * 0.5f, crossY - px * 1.75f, 1.5f, 5f, px, primary.copy(alpha = fade))
            snapPixel(target.x - px * 0.4f, crossY, 1.2f, 1.2f, px, Color.White.copy(alpha = fade))
        }
    }

    private fun DrawScope.drawGeometricStatusBurst(
        center: Offset,
        glyph: VfxStatusGlyph,
        px: Float,
        primary: Color,
        secondary: Color,
        progress: Float,
        scale: Float,
    ) {
        val fade = recoveryFade(progress)
        val anchor = Offset(center.x, center.y - 14f - progress * 16f)
        drawCompactStatusGlyph(anchor, glyph, px * 1.25f * scale, primary.copy(alpha = fade), secondary.copy(alpha = fade), progress)
    }

    private fun DrawScope.drawCompactStatusGlyph(
        center: Offset,
        glyph: VfxStatusGlyph,
        px: Float,
        primary: Color,
        secondary: Color,
        phase: Float,
    ) {
        when (glyph) {
            VfxStatusGlyph.UPWARD_CHEVRONS, VfxStatusGlyph.SPEED_WINGS -> {
                // Distinct upward double-chevron (^)
                snapPixel(center.x, center.y - px * 2f, 1.4f, 1.4f, px, secondary)
                snapPixel(center.x - px * 1.4f, center.y - px, 1.4f, 1.4f, px, primary)
                snapPixel(center.x + px * 1.4f, center.y - px, 1.4f, 1.4f, px, primary)
            }
            VfxStatusGlyph.BROKEN_ARROW_DOWN -> {
                // Distinct downward chevron (v)
                snapPixel(center.x, center.y + px * 1.5f, 1.4f, 1.4f, px, primary)
                snapPixel(center.x - px * 1.4f, center.y, 1.4f, 1.4f, px, secondary)
                snapPixel(center.x + px * 1.4f, center.y, 1.4f, 1.4f, px, secondary)
            }
            VfxStatusGlyph.HEX_BARRIER, VfxStatusGlyph.IRON_DIAMOND -> {
                drawPolygonOutline(center, px * 3.2f, 6, px * 0.9f, primary)
                snapPixel(center.x - px * 0.5f, center.y - px * 0.5f, 1.1f, 1.1f, px, secondary)
            }
            VfxStatusGlyph.CRACKED_SHIELD -> {
                drawPolygonOutline(center, px * 3.0f, 6, px * 0.85f, primary)
                drawLine(color = secondary, start = Offset(center.x - px * 2f, center.y - px * 2f), end = Offset(center.x + px * 2f, center.y + px * 2f), strokeWidth = px * 0.9f)
            }
            VfxStatusGlyph.ORBIT_STARS -> {
                for (i in 0..2) {
                    val a = phase * 6.283f + i * 2.094f
                    snapPixel(center.x + cos(a) * px * 3.4f, center.y + sin(a) * px * 1.4f, 1.3f, 1.3f, px, if (i == 0) Color.White else primary)
                }
            }
            VfxStatusGlyph.TOXIC_BUBBLES -> {
                drawCircle(color = primary, radius = px * 1.6f, center = Offset(center.x - px, center.y), style = Stroke(width = px * 0.7f))
                drawCircle(color = secondary, radius = px * 1.1f, center = Offset(center.x + px * 1.6f, center.y - px), style = Stroke(width = px * 0.7f))
            }
            VfxStatusGlyph.LOCK_CHAIN, VfxStatusGlyph.SUPPRESSED_GRID -> {
                drawRect(color = primary, topLeft = Offset(center.x - px * 2f, center.y - px * 1.5f), size = Size(px * 4f, px * 3f), style = Stroke(width = px * 0.85f))
                drawLine(color = secondary, start = Offset(center.x - px * 2f, center.y), end = Offset(center.x + px * 2f, center.y), strokeWidth = px * 0.8f)
            }
            else -> {
                // Diamond star glyph for Burn/Sleep/Disruption/Corruption/Evasion/Crit
                drawPolygonOutline(center, px * 2.6f, 4, px * 0.9f, primary)
                snapPixel(center.x - px * 0.4f, center.y - px * 0.4f, 1f, 1f, px, secondary)
            }
        }
    }

    private fun DrawScope.drawDefensiveShieldEffect(
        center: Offset,
        pattern: VfxRenderPattern,
        px: Float,
        primary: Color,
        secondary: Color,
        progress: Float,
        scale: Float,
        enableBloom: Boolean,
    ) {
        val fade = recoveryFade(progress)
        val r = 34f * scale
        if (enableBloom) drawLocalizedBloom(center, r * 1.4f, primary, 0.34f * fade)
        when (pattern) {
            VfxRenderPattern.SHIELD_SHATTER_BURST -> {
                // Outward-flying hexagonal barrier fragments
                for (i in 0 until 6) {
                    val a = i * (PI / 3.0) + 0.3
                    val dist = r * (0.4f + progress * 1.1f)
                    val pt = Offset(center.x + cos(a).toFloat() * dist, center.y + sin(a).toFloat() * dist)
                    drawPolygonOutline(pt, px * 2.2f, 6, px * 0.9f, primary.copy(alpha = fade))
                    drawOutlinedPixel(pt.x, pt.y, px, secondary, fade)
                }
            }
            VfxRenderPattern.SHIELD_IMPACT_RIPPLE -> {
                drawPolygonOutline(center, r * (0.75f + progress * 0.35f), 6, px * 1.6f, secondary.copy(alpha = fade))
                drawPolygonOutline(center, r * 0.92f, 6, px * 1.0f, primary.copy(alpha = fade * 0.8f))
            }
            else -> {
                drawPolygonOutline(center, r * (0.85f + sin(progress * PI).toFloat() * 0.15f), 6, px * 1.5f, primary.copy(alpha = fade * 0.92f))
                drawPolygonOutline(center, r * 0.68f, 6, px * 0.8f, secondary.copy(alpha = fade * 0.72f))
            }
        }
    }

    private fun DrawScope.drawZordMechanicalVfx(
        origin: Offset,
        target: Offset,
        pattern: VfxRenderPattern,
        px: Float,
        primary: Color,
        secondary: Color,
        progress: Float,
        scale: Float,
        enableBloom: Boolean,
    ) {
        val fade = recoveryFade(progress)
        when (pattern) {
            VfxRenderPattern.ZORD_COMPONENT_BREAK_SPARKS -> {
                // Intense metallic electrical arcing & armor plate shatter
                if (enableBloom) drawLocalizedBloom(target, 52f * scale, primary, 0.48f * fade)
                for (i in 0 until 8) {
                    val a = i * (PI / 4.0) + progress * 0.6
                    val dist = (14f + progress * 44f) * scale
                    val pEnd = Offset(target.x + cos(a).toFloat() * dist, target.y + sin(a).toFloat() * dist)
                    drawLine(color = primary.copy(alpha = fade), start = target, end = pEnd, strokeWidth = px * 1.3f)
                    drawOutlinedPixel(pEnd.x, pEnd.y, px * 1.2f, secondary, fade)
                }
            }
            VfxRenderPattern.ZORD_MISSILE_SALVO -> {
                drawPixelProjectileVolley(origin, target, px * 1.25f, primary, secondary, progress, boltCount = 4, seed = 7, scale = scale, enableBloom = enableBloom)
            }
            else -> {
                drawEnergyBeamOrWave(origin, target, VfxRenderPattern.ENERGY_BEAM_CANNON, px * 1.25f, primary, secondary, progress, scale * 1.15f, enableBloom)
            }
        }
    }

    private fun DrawScope.drawColossalMegazordOrUltimateVfx(
        origin: Offset,
        target: Offset,
        pattern: VfxRenderPattern,
        px: Float,
        primary: Color,
        secondary: Color,
        progress: Float,
        scale: Float,
        enableBloom: Boolean,
    ) {
        val fade = recoveryFade(progress)
        if (enableBloom) {
            drawLocalizedBloom(target, 74f * scale, primary, 0.52f * fade)
        }
        if (pattern == VfxRenderPattern.MEGAZORD_COLOSSAL_SLASH) {
            // Massive diagonal colossal blade wave cleaving across the giant target
            val cleaveP = ((progress - 0.16f) / 0.44f).coerceIn(0f, 1f)
            if (cleaveP > 0f) {
                val startPt = Offset(target.x - 58f * scale, target.y - 68f * scale)
                val endPt = Offset(
                    startPt.x + 116f * scale * cleaveP,
                    startPt.y + 136f * scale * cleaveP,
                )
                drawLine(color = VfxPaletteTokens.InkOutline.copy(alpha = fade * 0.8f), start = startPt, end = endPt, strokeWidth = px * 7.5f, cap = StrokeCap.Square)
                drawLine(color = primary.copy(alpha = fade * 0.95f), start = startPt, end = endPt, strokeWidth = px * 5.6f, cap = StrokeCap.Square)
                drawLine(color = secondary.copy(alpha = fade), start = startPt, end = endPt, strokeWidth = px * 3.0f, cap = StrokeCap.Square)
                drawLine(color = Color.White.copy(alpha = fade), start = startPt, end = endPt, strokeWidth = px * 1.4f, cap = StrokeCap.Square)
            }
        } else {
            drawEnergyBeamOrWave(origin, target, VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE, px * 1.35f, primary, secondary, progress, scale * 1.25f, enableBloom)
        }
        // Dual concentric shockwave rings for Megazord/Ultimate scale weight
        if (progress > 0.42f) {
            val waveP = ((progress - 0.42f) / 0.58f).coerceIn(0f, 1f)
            drawCircle(color = primary.copy(alpha = (1f - waveP) * 0.9f), radius = (22f + waveP * 68f) * scale, center = target, style = Stroke(width = px * 2.2f))
            drawCircle(color = Color.White.copy(alpha = (1f - waveP) * 0.85f), radius = (14f + waveP * 48f) * scale, center = target, style = Stroke(width = px * 1.1f))
        }
    }

    private fun DrawScope.drawEnemyFactionVfx(
        origin: Offset,
        target: Offset,
        pattern: VfxRenderPattern,
        px: Float,
        primary: Color,
        secondary: Color,
        progress: Float,
        scale: Float,
        enableBloom: Boolean,
    ) {
        val fade = recoveryFade(progress)
        when (pattern) {
            VfxRenderPattern.BOSS_PHASE_AURA -> {
                val r = (36f + progress * 48f) * scale
                if (enableBloom) drawLocalizedBloom(origin, r * 1.4f, primary, 0.48f * fade)
                drawPolygonOutline(origin, r, 8, px * 1.8f, primary.copy(alpha = fade))
                drawPolygonOutline(origin, r * 0.65f, 8, px * 1.1f, secondary.copy(alpha = fade))
            }
            VfxRenderPattern.ENEMY_FACTION_BEAM -> {
                drawEnergyBeamOrWave(origin, target, VfxRenderPattern.ENERGY_BEAM_CANNON, px, primary, secondary, progress, scale, enableBloom)
            }
            else -> {
                // Dark jagged claw slash on targeted Ranger
                val slashP = ((progress - 0.14f) / 0.46f).coerceIn(0f, 1f)
                if (slashP > 0f) {
                    if (enableBloom) drawLocalizedBloom(target, 34f * scale, secondary, 0.38f * fade)
                    for (claw in -1..1) {
                        val sPt = Offset(target.x + 22f * scale, target.y - 22f * scale + claw * 10f)
                        val ePt = Offset(sPt.x - 44f * scale * slashP, sPt.y + 44f * scale * slashP)
                        drawLine(color = VfxPaletteTokens.InkOutline.copy(alpha = fade * 0.85f), start = sPt, end = ePt, strokeWidth = px * 2.6f)
                        drawLine(color = primary.copy(alpha = fade * 0.95f), start = sPt, end = ePt, strokeWidth = px * 1.6f)
                        drawLine(color = secondary.copy(alpha = fade), start = sPt, end = ePt, strokeWidth = px * 0.7f)
                    }
                }
            }
        }
    }

    private fun DrawScope.drawVictoryOrDefeatVfx(
        center: Offset,
        isVictory: Boolean,
        px: Float,
        primary: Color,
        secondary: Color,
        progress: Float,
        scale: Float,
    ) {
        val fade = recoveryFade(progress)
        val count = if (isVictory) 12 else 10
        for (i in 0 until count) {
            val a = i * (2.0 * PI / count) + progress * (if (isVictory) 1.2 else -0.8)
            val dist = (12f + progress * (if (isVictory) 54f else 38f)) * scale
            val pt = Offset(
                center.x + cos(a).toFloat() * dist,
                center.y + sin(a).toFloat() * dist - (if (isVictory) progress * 24f else progress * 12f),
            )
            drawOutlinedPixel(pt.x, pt.y, px * (if (isVictory) 1.3f else 1.1f), if (i % 2 == 0) primary else secondary, fade)
        }
    }

    private fun DrawScope.drawPixelStarburstImpact(
        center: Offset,
        px: Float,
        primary: Color,
        secondary: Color,
        progress: Float,
        scale: Float,
        enableBloom: Boolean,
    ) {
        val fade = recoveryFade(progress)
        val r = (14f + progress * 34f) * scale
        if (enableBloom) drawLocalizedBloom(center, r * 1.5f, primary, 0.42f * fade)
        drawCircle(color = primary.copy(alpha = fade * 0.88f), radius = r, center = center, style = Stroke(width = px * 1.5f))
        for (ray in 0 until 8) {
            val a = ray * (PI / 4.0)
            val inner = r * 0.35f
            val outer = r * (if (ray % 2 == 0) 1.25f else 0.9f)
            drawLine(
                color = (if (ray % 2 == 0) Color.White else secondary).copy(alpha = fade),
                start = Offset(center.x + cos(a).toFloat() * inner, center.y + sin(a).toFloat() * inner),
                end = Offset(center.x + cos(a).toFloat() * outer, center.y + sin(a).toFloat() * outer),
                strokeWidth = px * 1.1f,
            )
        }
    }

    private fun DrawScope.drawPixelGroundFracture(
        center: Offset,
        px: Float,
        radius: Float,
        primary: Color,
        secondary: Color,
        progress: Float,
        alpha: Float,
    ) {
        val spread = radius * (0.45f + progress * 0.55f)
        drawOval(
            color = VfxPaletteTokens.InkOutline.copy(alpha = alpha * 0.45f),
            topLeft = Offset(center.x - spread * 0.7f, center.y - spread * 0.22f),
            size = Size(spread * 1.4f, spread * 0.44f),
        )
        for (i in 0 until 5) {
            val a = i * (2.0 * PI / 5.0) + 0.4
            drawLine(
                color = secondary.copy(alpha = alpha * 0.75f),
                start = center,
                end = Offset(center.x + cos(a).toFloat() * spread, center.y + sin(a).toFloat() * spread * 0.35f),
                strokeWidth = px * 0.9f,
            )
        }
        // Subtle pixel dust puffs hugging floor edge
        for (d in -1..1) {
            snapPixel(center.x + d * spread * 0.45f, center.y - progress * 10f, 2.2f, 1.4f, px, primary.copy(alpha = alpha * 0.65f))
        }
    }

    private fun DrawScope.drawPixelSkyPillar(
        footCenter: Offset,
        topClampY: Float,
        px: Float,
        widthPx: Float,
        primary: Color,
        secondary: Color,
        progress: Float,
        enableBloom: Boolean,
    ) {
        val fade = recoveryFade(progress)
        val pillarW = widthPx * (1f - progress * 0.35f)
        val pillarTop = topClampY.coerceIn(0f, (footCenter.y - 16f).coerceAtLeast(0f))
        val pillarH = (footCenter.y - pillarTop).coerceAtLeast(16f)
        if (enableBloom) drawLocalizedBloom(footCenter, pillarW * 1.45f, primary, 0.44f * fade)
        drawRect(
            color = primary.copy(alpha = fade * 0.34f),
            topLeft = Offset(footCenter.x - pillarW * 0.5f, pillarTop),
            size = Size(pillarW, pillarH),
        )
        drawRect(
            color = secondary.copy(alpha = fade * 0.62f),
            topLeft = Offset(footCenter.x - pillarW * 0.22f, pillarTop),
            size = Size(pillarW * 0.44f, pillarH),
        )
        drawRect(
            color = Color.White.copy(alpha = fade * 0.85f),
            topLeft = Offset(footCenter.x - px, pillarTop),
            size = Size(px * 2f, pillarH),
        )
    }

    private fun DrawScope.drawDeterministicPixelParticles(
        center: Offset,
        px: Float,
        count: Int,
        shape: VfxParticleShape,
        primary: Color,
        secondary: Color,
        spreadPx: Float,
        riseBias: Float,
        t: Float,
        alpha: Float,
        seed: Int,
    ) {
        val particleAlpha = ((1f - t) * alpha).coerceIn(0f, 1f)
        if (particleAlpha <= 0.02f) return
        for (i in 0 until count) {
            val angle = ((i * 2.39996f) + seed * 0.71f)
            val radius = spreadPx * (0.25f + 0.75f * t) * (0.55f + ((i * 17) % 10) * 0.045f)
            val x = center.x + cos(angle) * radius
            val y = center.y + sin(angle) * radius * 0.78f - riseBias * spreadPx * t
            val col = if (i % 3 == 0) Color.White else if (i % 2 == 0) primary else secondary

            when (shape) {
                VfxParticleShape.HEAL_PLUS -> {
                    snapPixel(x - px, y, 3f, 1f, px * 0.8f, col.copy(alpha = particleAlpha))
                    snapPixel(x, y - px, 1f, 3f, px * 0.8f, col.copy(alpha = particleAlpha))
                }
                VfxParticleShape.TOXIC_BUBBLE -> {
                    drawCircle(color = col.copy(alpha = particleAlpha), radius = px * 1.1f, center = Offset(x, y), style = Stroke(width = px * 0.55f))
                }
                VfxParticleShape.SMOKE_PLUME, VfxParticleShape.DUST_PUFF -> {
                    snapPixel(x - px, y - px, 2.2f, 1.8f, px, col.copy(alpha = particleAlpha * 0.55f))
                }
                else -> {
                    drawOutlinedPixel(x, y, px * 0.95f, col, particleAlpha)
                }
            }
        }
    }

    private fun DrawScope.drawPolygonOutline(
        center: Offset,
        radius: Float,
        sides: Int,
        strokeWidth: Float,
        color: Color,
    ) {
        val path = Path()
        for (i in 0 until sides) {
            val a = (i.toFloat() / sides) * 2f * PI.toFloat() - (PI / 2.0).toFloat()
            val x = center.x + cos(a) * radius
            val y = center.y + sin(a) * radius
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path = path, color = color, style = Stroke(width = strokeWidth))
    }

    private fun resolveTargetOffsets(
        inst: ActiveVfxInstance,
        resolveAnchor: (String) -> Offset?,
        fallbackCenter: Offset,
    ): List<Offset> {
        val resolved = inst.targetIds.mapNotNull { resolveAnchor(it) }
        return if (resolved.isNotEmpty()) resolved else listOf(resolveAnchor(inst.attackerId) ?: fallbackCenter)
    }

    private fun recoveryFade(progress: Float): Float = when {
        progress < 0.06f -> (progress / 0.06f).coerceIn(0f, 1f)
        progress > 0.82f -> ((1f - progress) / 0.18f).coerceIn(0f, 1f)
        else -> 1f
    }
}
