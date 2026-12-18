package com.example.combat.vfx

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.combat.CombatUnit
import com.example.ui.hd2d.drawApprovedPixelAsset
import kotlin.math.roundToInt

/**
 * Unified combat VFX renderer powered by [com.example.combat.vfx.pixel.PixelVfxOrchestrator]
 * and [com.example.combat.vfx.pixel.PixelVfxBuffer] (`PixelVfxEngine`).
 *
 * Architecture:
 * - All 42 [VfxRenderPattern]s across all 14 [VfxCategory] groups execute exclusively via
 *   [PixelVfxEngine] into cached reusable background, foreground, status, and aura pixel buffers
 *   with `FilterQuality.None` compositing.
 * - Controlled localized radial lighting/bloom (respecting [VfxQualityPreset.enableOuterGlowPass]).
 * - Bundled PNG sprite-sheet metadata & `spriteSheetLookup` contracts remain intact without
 *   drawing duplicate legacy PNG overlays over migrated `PixelVfxEngine` effects.
 * - Distinct 5-stage visual choreography: Preparation -> Execution -> Impact -> Aftereffect -> Recovery.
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
        val stageW = size.width.toInt().coerceAtLeast(64)
        val stageH = size.height.toInt().coerceAtLeast(64)
        backgroundPixelPassDrawsLastFrame = 0
        assetCompositeBackgroundDrawsLastFrame = 0

        if (instances.isEmpty()) {
            if (persistentBackgroundInstances.isNotEmpty() ||
                persistentAssetBackgroundInstances.isNotEmpty() ||
                (backgroundOrchestrator?.activeCount ?: 0) > 0
            ) {
                persistentBackgroundInstances.values.forEach { it.cancel() }
                persistentBackgroundInstances.clear()
                persistentAssetBackgroundInstances.values.forEach { it.cancel() }
                persistentAssetBackgroundInstances.clear()
                backgroundOrchestrator?.clearAll()
            }
            if (!bgBufferCleared) {
                backgroundBuffer?.clear(0)
                bgBufferCleared = true
            }
            backgroundFrameUpdatedKeys.clear()
            return
        }

        val ds = resolveVfxPixelDownsample(stageW, stageH)
        val invDs = 1f / ds
        val vStageW = (stageW / ds).coerceAtLeast(64)
        val vStageH = (stageH / ds).coerceAtLeast(64)
        val vSizeW = size.width * invDs
        val vSizeH = size.height * invDs
        activeVfxDownsample = ds
        val scaledStageCenter = if (ds == 1) stageCenter else stageCenter * invDs
        val scaledMetrics = if (ds == 1) {
            metrics
        } else {
            metrics.copy(
                baseUnitSpanPx = metrics.baseUnitSpanPx * invDs,
                safeTopPx = metrics.safeTopPx * invDs,
                safeBottomPx = metrics.safeBottomPx * invDs,
                safeHorizontalPx = metrics.safeHorizontalPx * invDs,
            )
        }
        val scaledResolveAnchor: (String) -> Offset? = if (ds == 1) {
            resolveAnchor
        } else {
            { id -> resolveAnchor(id)?.let { it * invDs } }
        }

        beginBackgroundPixelVfxFrame(vStageW, vStageH, instances)

        val baseUnitRatio = (scaledMetrics.baseUnitSpanPx / 116f).coerceIn(0.84f * invDs, 2.15f)
        instances.forEach { inst ->
            val p = inst.progress
            val fade = recoveryFade(p)
            val targets = resolveTargetOffsets(inst, scaledResolveAnchor, scaledStageCenter)
            val origin = scaledResolveAnchor(inst.attackerId) ?: scaledStageCenter
            val resolvedIdentity = com.example.combat.vfx.pixel.VfxVisualIdentityResolver.resolve(inst.identity)
            val useFormPalette = !inst.identity.suitFormId.isNullOrBlank() &&
                (resolvedIdentity.motifStyle.startsWith("battlizer_") ||
                    resolvedIdentity.motifStyle.startsWith("ancient_mystic_") ||
                    resolvedIdentity.motifStyle.startsWith("mode_mmpr_green_metallic"))
            val primary = if (useFormPalette) resolvedIdentity.primaryColor else inst.identity.primaryColor
            val secondary = if (useFormPalette) resolvedIdentity.secondaryColor else inst.identity.secondaryColor
            val casterScale = scaledMetrics.resolveUnitScale(inst.attackerId).coerceIn(0.75f, 2.0f)
            val targetUnitScale = inst.targetIds.firstOrNull()?.let { scaledMetrics.resolveUnitScale(it) }
                ?: casterScale
            val s = inst.scaleMultiplier * baseUnitRatio * targetUnitScale.coerceIn(0.75f, 1.8f)

            val primaryTargetX = targets.firstOrNull()?.x ?: scaledStageCenter.x
            val facingSign = if (primaryTargetX >= origin.x) 1f else -1f
            val weaponTip = resolveDynamicAnimationWeaponTip(
                inst = inst,
                origin = origin,
                facingSign = facingSign,
                casterScale = casterScale,
                progress = p,
                metrics = scaledMetrics,
                stageWidth = vSizeW,
                stageHeight = vSizeH,
            )
            val footOffsetY = scaledMetrics.baseUnitSpanPx * 0.24f * casterScale
            val casterFeet = Offset(
                x = origin.x,
                y = (origin.y + footOffsetY).coerceAtMost(vSizeH - scaledMetrics.safeBottomPx),
            )

            // Dual-pass original HD pixel-art asset composition (behind-unit casting circles,
            // Battlizer Phoenix auras, transformation ground rings, and rear hex shield domes).
            val assetRecipe = com.example.combat.vfx.pixel.PixelVfxAssetCompositionResolver.resolveRecipe(
                inst = inst,
                resolvedIdentity = resolvedIdentity,
            )
            if (assetRecipe.hasBackgroundLayers) {
                renderPersistentAssetCompositePass(
                    inst = inst,
                    pass = com.example.combat.vfx.pixel.CompositeLayerPass.BACKGROUND_BEHIND_UNIT,
                    recipe = assetRecipe,
                    resolvedIdentity = resolvedIdentity,
                    casterOrigin = origin,
                    casterWeaponTip = weaponTip,
                    casterFeet = casterFeet,
                    targets = targets,
                    stageCenter = scaledStageCenter,
                    primary = primary,
                    secondary = secondary,
                    progress = p,
                    scale = s * resolvedIdentity.scaleMultiplier.coerceIn(0.95f, 1.38f),
                    footOffsetY = footOffsetY,
                )
            }

            val hasBackgroundLayer = VfxRenderLayer.BATTLEFIELD_FLOOR in inst.spec.activeLayers ||
                VfxRenderLayer.BEHIND_UNIT in inst.spec.activeLayers ||
                inst.spec.primaryLayer == VfxRenderLayer.BATTLEFIELD_FLOOR ||
                inst.spec.primaryLayer == VfxRenderLayer.BEHIND_UNIT
            if (!hasBackgroundLayer) {
                return@forEach
            }

            when (inst.spec.pattern) {
                VfxRenderPattern.BATTLEFIELD_CRACK_RESIDUE -> {
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = "BG_${inst.spec.pattern.name}",
                        targetKey = "floor_${targets.size}",
                    )
                    renderPersistentBackgroundEffectOrFallback(
                        inst = inst,
                        origin = origin,
                        targets = targets,
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        compositeKey = compositeKey,
                        scale = s,
                        footOffsetY = scaledMetrics.baseUnitSpanPx * 0.24f * targetUnitScale,
                        safeBottomY = vSizeH - scaledMetrics.safeBottomPx,
                        topClampY = scaledMetrics.safeTopPx * 0.5f,
                    ) {}
                }
                VfxRenderPattern.GROUND_DUST_SLAM -> {
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = "BG_${inst.spec.pattern.name}",
                        targetKey = "floor_${targets.size}",
                    )
                    renderPersistentBackgroundEffectOrFallback(
                        inst = inst,
                        origin = origin,
                        targets = targets,
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        compositeKey = compositeKey,
                        scale = s,
                        footOffsetY = scaledMetrics.baseUnitSpanPx * 0.24f * targetUnitScale,
                        safeBottomY = vSizeH - scaledMetrics.safeBottomPx,
                        topClampY = scaledMetrics.safeTopPx * 0.5f,
                    ) {}
                }
                VfxRenderPattern.POWER_ACTIVATION_PILLAR -> {
                    val anchor = scaledResolveAnchor(inst.attackerId) ?: scaledStageCenter
                    val footY = (anchor.y + scaledMetrics.baseUnitSpanPx * 0.26f)
                        .coerceAtMost(vSizeH - scaledMetrics.safeBottomPx)
                    val topClampY = scaledMetrics.safeTopPx * 0.5f
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = "BG_${VfxRenderPattern.POWER_ACTIVATION_PILLAR.name}",
                        targetKey = "caster_${inst.attackerId}",
                    )
                    if (quality.enableOuterGlowPass) {
                        drawLocalizedBloom(Offset(anchor.x, footY), 32f * s * 1.45f, primary, 0.44f * fade)
                    }
                    renderPersistentBackgroundEffectOrFallback(
                        inst = inst,
                        origin = Offset(anchor.x, footY),
                        targets = listOf(anchor),
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        compositeKey = compositeKey,
                        scale = s,
                        footOffsetY = scaledMetrics.baseUnitSpanPx * 0.26f,
                        safeBottomY = vSizeH - scaledMetrics.safeBottomPx,
                        topClampY = topClampY,
                    ) {}
                }
                VfxRenderPattern.ZORD_SUMMON_BEACON -> {
                    val anchor = scaledResolveAnchor(inst.attackerId) ?: scaledStageCenter
                    val footY = (anchor.y + scaledMetrics.baseUnitSpanPx * 0.26f)
                        .coerceAtMost(vSizeH - scaledMetrics.safeBottomPx)
                    val topClampY = scaledMetrics.safeTopPx * 0.5f
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = "BG_${VfxRenderPattern.ZORD_SUMMON_BEACON.name}",
                        targetKey = "caster_${inst.attackerId}",
                    )
                    if (quality.enableOuterGlowPass) {
                        drawLocalizedBloom(Offset(anchor.x, footY), 54f * s * 1.35f, primary, 0.48f * fade)
                    }
                    renderPersistentBackgroundEffectOrFallback(
                        inst = inst,
                        origin = Offset(anchor.x, footY),
                        targets = listOf(anchor),
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        compositeKey = compositeKey,
                        scale = s,
                        footOffsetY = scaledMetrics.baseUnitSpanPx * 0.26f,
                        safeBottomY = vSizeH - scaledMetrics.safeBottomPx,
                        topClampY = topClampY,
                    ) {}
                }
                VfxRenderPattern.BOSS_PHASE_AURA -> {
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = "BG_${VfxRenderPattern.BOSS_PHASE_AURA.name}",
                        targetKey = "caster_${inst.attackerId}",
                    )
                    if (quality.enableOuterGlowPass) {
                        drawLocalizedBloom(origin, 48f * s * 1.35f, primary, 0.44f * fade)
                    }
                    renderPersistentBackgroundEffectOrFallback(
                        inst = inst,
                        origin = origin,
                        targets = targets.ifEmpty { listOf(origin) },
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        compositeKey = compositeKey,
                        scale = s,
                        footOffsetY = scaledMetrics.baseUnitSpanPx * 0.24f * targetUnitScale,
                        safeBottomY = vSizeH - scaledMetrics.safeBottomPx,
                        topClampY = scaledMetrics.safeTopPx * 0.5f,
                    ) {}
                }
                else -> Unit
            }
        }

        flushBackgroundPixelVfxPass(vStageW, vStageH, stageW, stageH)
        activeVfxDownsample = 1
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
        val stageW = size.width.toInt().coerceAtLeast(64)
        val stageH = size.height.toInt().coerceAtLeast(64)
        foregroundPixelPassDrawsLastFrame = 0
        assetCompositeForegroundDrawsLastFrame = 0
        spriteSheetDrawsLastFrame = 0
        localizedBloomDrawsLastFrame = 0

        if (instances.isEmpty()) {
            if (persistentPilotInstances.isNotEmpty() ||
                persistentAssetForegroundInstances.isNotEmpty() ||
                (pilotOrchestrator?.activeCount ?: 0) > 0
            ) {
                persistentPilotInstances.values.forEach { it.cancel() }
                persistentPilotInstances.clear()
                persistentAssetForegroundInstances.values.forEach { it.cancel() }
                persistentAssetForegroundInstances.clear()
                pilotOrchestrator?.clearAll()
            }
            if (!fgBufferCleared) {
                foregroundBuffer?.clear(0)
                fgBufferCleared = true
            }
            frameUpdatedKeys.clear()
            return
        }

        val ds = resolveVfxPixelDownsample(stageW, stageH)
        val invDs = 1f / ds
        val vStageW = (stageW / ds).coerceAtLeast(64)
        val vStageH = (stageH / ds).coerceAtLeast(64)
        val vSizeW = size.width * invDs
        val vSizeH = size.height * invDs
        activeVfxDownsample = ds
        val scaledStageCenter = if (ds == 1) stageCenter else stageCenter * invDs
        val scaledMetrics = if (ds == 1) {
            metrics
        } else {
            metrics.copy(
                baseUnitSpanPx = metrics.baseUnitSpanPx * invDs,
                safeTopPx = metrics.safeTopPx * invDs,
                safeBottomPx = metrics.safeBottomPx * invDs,
                safeHorizontalPx = metrics.safeHorizontalPx * invDs,
            )
        }
        val scaledResolveAnchor: (String) -> Offset? = if (ds == 1) {
            resolveAnchor
        } else {
            { id -> resolveAnchor(id)?.let { it * invDs } }
        }

        beginForegroundPixelVfxFrame(vStageW, vStageH, instances)

        val baseUnitRatio = (scaledMetrics.baseUnitSpanPx / 116f).coerceIn(0.84f * invDs, 2.15f)

        instances.forEach { inst ->
            // Skip pure floor-only entries already drawn in background pass
            if (inst.spec.primaryLayer == VfxRenderLayer.BATTLEFIELD_FLOOR &&
                inst.spec.pattern == VfxRenderPattern.BATTLEFIELD_CRACK_RESIDUE
            ) {
                return@forEach
            }

            val origin = scaledResolveAnchor(inst.attackerId) ?: Offset(vSizeW * 0.28f, vSizeH * 0.56f)
            val targets = resolveTargetOffsets(inst, scaledResolveAnchor, scaledStageCenter)
            val resolvedIdentity = com.example.combat.vfx.pixel.VfxVisualIdentityResolver.resolve(inst.identity)
            val useAltWeaponPalette = !inst.identity.equippedAlternateWeaponId.isNullOrBlank() &&
                inst.identity.preferResolvedWeaponPalette
            val useFormPalette = !inst.identity.suitFormId.isNullOrBlank() &&
                (resolvedIdentity.motifStyle.startsWith("battlizer_") ||
                    resolvedIdentity.motifStyle.startsWith("ancient_mystic_") ||
                    resolvedIdentity.motifStyle.startsWith("mode_mmpr_green_metallic"))
            val primary = when {
                useFormPalette -> resolvedIdentity.primaryColor
                useAltWeaponPalette && resolvedIdentity.primaryColor != com.example.ui.theme.MorphinGold -> resolvedIdentity.primaryColor
                inst.identity.primaryColor != com.example.ui.theme.MorphinGold || resolvedIdentity.primaryColor == com.example.ui.theme.MorphinGold -> inst.identity.primaryColor
                else -> resolvedIdentity.primaryColor
            }
            val secondary = when {
                useFormPalette -> resolvedIdentity.secondaryColor
                useAltWeaponPalette && resolvedIdentity.secondaryColor != com.example.ui.theme.CyberCyan -> resolvedIdentity.secondaryColor
                inst.identity.secondaryColor != com.example.ui.theme.CyberCyan || resolvedIdentity.secondaryColor == com.example.ui.theme.CyberCyan -> inst.identity.secondaryColor
                else -> resolvedIdentity.secondaryColor
            }
            val p = inst.progress
            val stage = inst.currentStage
            val localP = inst.stageLocalProgress
            val fade = recoveryFade(p) * inst.spec.alpha
            val particleCount = (inst.spec.particleConfig.count * quality.particleBudgetScale).roundToInt().coerceIn(3, 28)

            val casterScale = scaledMetrics.resolveUnitScale(inst.attackerId).coerceIn(0.75f, 2.0f)
            val targetScale = inst.targetIds.firstOrNull()?.let { scaledMetrics.resolveUnitScale(it) }?.coerceIn(0.75f, 2.0f)
                ?: casterScale
            val dynamicScale = inst.scaleMultiplier * baseUnitRatio * targetScale

            val primaryTargetX = targets.firstOrNull()?.x ?: scaledStageCenter.x
            val facingSign = if (primaryTargetX >= origin.x) 1f else -1f
            val weaponTip = resolveDynamicAnimationWeaponTip(
                inst = inst,
                origin = origin,
                facingSign = facingSign,
                casterScale = casterScale,
                progress = p,
                metrics = scaledMetrics,
                stageWidth = vSizeW,
                stageHeight = vSizeH,
            )

            // 1. Preserve optional sprite-sheet lookup contract without duplicate legacy PNG draws
            val sheetName = inst.spec.spriteSheet.drawableResName
            if (!sheetName.isNullOrBlank()) {
                spriteSheetLookup?.invoke(sheetName)
            }

            // 2. Stage 1: Preparation glint / charge ring at caster weapon tip or origin
            if (stage == VfxLifecycleStage.PREPARATION) {
                val enableChargeBloom = quality.enableOuterGlowPass && inst.spec.lightingConfig.enableLocalizedBloom
                renderPersistentChargingPass(
                    inst = inst,
                    weaponTip = weaponTip,
                    primary = primary,
                    secondary = secondary,
                    progress = localP,
                    scale = baseUnitRatio * casterScale,
                    enableBloom = enableChargeBloom,
                ) {}
            }

            // 3. Pattern-Specific Unified PixelVfxEngine Multi-Layer Render Pass
            when (inst.spec.pattern) {
                VfxRenderPattern.SWORD_ARC_SLASH,
                VfxRenderPattern.AXE_HEAVY_CLEAVE,
                VfxRenderPattern.DAGGER_CROSS_FLURRY,
                VfxRenderPattern.STAFF_SHOCK_SWING,
                -> {
                    targets.forEachIndexed { idx, target ->
                        val targetId = inst.targetIds.getOrElse(idx) { "t$idx" }
                        val compositeKey = buildPilotInstanceKey(
                            instanceId = inst.instanceId,
                            role = inst.spec.pattern.name,
                            targetKey = "target_${idx}_$targetId",
                        )
                        renderPersistentPilotEffectOrFallback(
                            inst = inst,
                            origin = weaponTip,
                            target = target,
                            primary = primary,
                            secondary = secondary,
                            progress = p,
                            compositeKey = compositeKey,
                            scale = dynamicScale * resolvedIdentity.scaleMultiplier,
                            resolvedIdentity = resolvedIdentity,
                        ) {}
                    }
                }

                VfxRenderPattern.WEAPON_ATTACHED_TRAIL -> {
                    val primaryTarget = targets.firstOrNull() ?: stageCenter
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = VfxRenderPattern.WEAPON_ATTACHED_TRAIL.name,
                        targetKey = "caster_${inst.attackerId}",
                    )
                    renderPersistentPilotEffectOrFallback(
                        inst = inst,
                        origin = weaponTip,
                        target = primaryTarget,
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        compositeKey = compositeKey,
                        scale = baseUnitRatio * casterScale * inst.scaleMultiplier * resolvedIdentity.scaleMultiplier,
                        resolvedIdentity = resolvedIdentity,
                    ) {}
                }

                VfxRenderPattern.SPEAR_PIERCE_THRUST -> {
                    targets.forEachIndexed { idx, target ->
                        val targetId = inst.targetIds.getOrElse(idx) { "t$idx" }
                        val compositeKey = buildPilotInstanceKey(
                            instanceId = inst.instanceId,
                            role = VfxRenderPattern.SPEAR_PIERCE_THRUST.name,
                            targetKey = "target_${idx}_$targetId",
                        )
                        renderPersistentPilotEffectOrFallback(
                            inst = inst,
                            origin = weaponTip,
                            target = target,
                            primary = primary,
                            secondary = secondary,
                            progress = p,
                            compositeKey = compositeKey,
                            scale = dynamicScale * resolvedIdentity.scaleMultiplier,
                            resolvedIdentity = resolvedIdentity,
                        ) {}
                    }
                }

                VfxRenderPattern.BOW_ENERGY_VOLLEY -> {
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = VfxRenderPattern.BOW_ENERGY_VOLLEY.name,
                        targetKey = "emitter_${inst.attackerId}",
                    )
                    renderPersistentPilotEffectOrFallback(
                        inst = inst,
                        origin = weaponTip,
                        target = targets.firstOrNull() ?: Offset.Zero,
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        targets = targets,
                        compositeKey = compositeKey,
                        scale = dynamicScale * resolvedIdentity.scaleMultiplier,
                        resolvedIdentity = resolvedIdentity,
                    ) {}
                }

                VfxRenderPattern.BLASTER_BARRAGE -> {
                    val effectiveScale = dynamicScale * resolvedIdentity.scaleMultiplier
                    val muzzleAimTarget = when {
                        targets.isEmpty() -> Offset(
                            x = (weaponTip.x + facingSign * 48f * invDs)
                                .coerceIn(scaledMetrics.safeHorizontalPx, (vSizeW - scaledMetrics.safeHorizontalPx).coerceAtLeast(scaledMetrics.safeHorizontalPx)),
                            y = weaponTip.y,
                        )
                        targets.size == 1 -> targets.first()
                        else -> Offset(
                            x = targets.map { it.x }.average().toFloat(),
                            y = targets.map { it.y }.average().toFloat(),
                        )
                    }
                    renderPersistentBlasterMuzzlePass(
                        inst = inst,
                        origin = weaponTip,
                        target = muzzleAimTarget,
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        scale = effectiveScale,
                        motifStyle = resolvedIdentity.motifStyle,
                    ) {}
                    targets.forEachIndexed { idx, target ->
                        val targetId = inst.targetIds.getOrElse(idx) { "t$idx" }
                        val compositeKey = buildPilotInstanceKey(
                            instanceId = inst.instanceId,
                            role = VfxRenderPattern.BLASTER_BARRAGE.name,
                            targetKey = "target_${idx}_$targetId",
                        )
                        renderPersistentPilotEffectOrFallback(
                            inst = inst,
                            origin = weaponTip,
                            target = target,
                            primary = primary,
                            secondary = secondary,
                            progress = p,
                            targets = listOf(target),
                            compositeKey = compositeKey,
                            scale = effectiveScale,
                            resolvedIdentity = resolvedIdentity,
                        ) {}
                    }
                }

                VfxRenderPattern.ENERGY_BLAST_BOLT -> {
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = VfxRenderPattern.ENERGY_BLAST_BOLT.name,
                        targetKey = "emitter_${inst.attackerId}",
                    )
                    renderPersistentPilotEffectOrFallback(
                        inst = inst,
                        origin = origin,
                        target = targets.firstOrNull() ?: Offset.Zero,
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        targets = targets,
                        compositeKey = compositeKey,
                        scale = dynamicScale * resolvedIdentity.scaleMultiplier,
                        resolvedIdentity = resolvedIdentity,
                    ) {}
                }

                VfxRenderPattern.ENERGY_BEAM_CANNON -> {
                    val effectiveScale = dynamicScale * resolvedIdentity.scaleMultiplier
                    val isPowerRubyBeam = inst.identity.gridPowerStyle == com.example.model.GridPowerVfxStyle.POWER_RUBY_BEAM ||
                        (inst.attackerId == "ranger_phantom" && inst.identity.abilityName?.contains("Power Ruby", ignoreCase = true) == true)
                    val beamOrigin = if (isPowerRubyBeam) {
                        Offset(
                            x = origin.x + facingSign * scaledMetrics.baseUnitSpanPx * 0.25f * casterScale,
                            y = origin.y - scaledMetrics.baseUnitSpanPx * 0.03f * casterScale,
                        )
                    } else {
                        weaponTip
                    }
                    val beamPrimary = if (isPowerRubyBeam) Color(0xFFDC2626) else primary
                    val beamSecondary = if (isPowerRubyBeam) Color(0xFFFCA5A5) else secondary
                    targets.forEachIndexed { idx, target ->
                        val targetId = inst.targetIds.getOrElse(idx) { "t$idx" }
                        val compositeKey = buildPilotInstanceKey(
                            instanceId = inst.instanceId,
                            role = VfxRenderPattern.ENERGY_BEAM_CANNON.name,
                            targetKey = "emitter_${inst.attackerId}_target_${idx}_$targetId",
                        )
                        renderPersistentPilotEffectOrFallback(
                            inst = inst,
                            origin = beamOrigin,
                            target = target,
                            primary = beamPrimary,
                            secondary = beamSecondary,
                            progress = p,
                            targets = listOf(target),
                            compositeKey = compositeKey,
                            scale = effectiveScale,
                            resolvedIdentity = resolvedIdentity,
                        ) {}
                    }
                }

                VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE -> {
                    val effectiveScale = dynamicScale * resolvedIdentity.scaleMultiplier
                    val primaryTarget = targets.firstOrNull() ?: scaledStageCenter
                    val emitterSpecs = resolveConvergenceEmitterSpecs(
                        inst = inst,
                        defaultOrigin = weaponTip,
                        primaryTarget = primaryTarget,
                        primary = primary,
                        secondary = secondary,
                        resolvedIdentity = resolvedIdentity,
                        baseUnitRatio = baseUnitRatio,
                        casterScale = casterScale,
                        stageSize = Size(vSizeW, vSizeH),
                        metrics = scaledMetrics,
                        resolveAnchor = scaledResolveAnchor,
                    )
                    val convergenceMode = com.example.combat.vfx.pixel.PixelCombatLiveIntegration.resolveBeamConvergenceMode(
                        comboStyle = inst.identity.comboStyle,
                        pattern = VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE,
                        emitterCount = emitterSpecs.size,
                    )
                    val avgOrigin = Offset(
                        x = emitterSpecs.map { it.origin.x }.average().toFloat(),
                        y = emitterSpecs.map { it.origin.y }.average().toFloat(),
                    )
                    targets.forEachIndexed { targetIdx, target ->
                        val targetId = inst.targetIds.getOrElse(targetIdx) { "t$targetIdx" }
                        val sharedNexus = Offset(
                            x = avgOrigin.x * 0.42f + target.x * 0.58f,
                            y = avgOrigin.y * 0.42f + target.y * 0.58f,
                        )
                        emitterSpecs.forEachIndexed { emitterIdx, emitterSpec ->
                            val compositeKey = buildPilotInstanceKey(
                                instanceId = inst.instanceId,
                                role = VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE.name,
                                targetKey = "emitter_${emitterIdx}_${emitterSpec.emitterKey}_target_${targetIdx}_$targetId",
                            )
                            renderPersistentConvergenceBeamOrFallback(
                                inst = inst,
                                emitterOrigin = emitterSpec.origin,
                                target = target,
                                primary = emitterSpec.primaryColor,
                                secondary = emitterSpec.secondaryColor,
                                progress = p,
                                compositeKey = compositeKey,
                                scale = effectiveScale,
                                emitterIndex = emitterIdx,
                                emitterCount = emitterSpecs.size,
                                convergenceMode = convergenceMode,
                                convergencePoint = sharedNexus,
                                particleShape = emitterSpec.particleShape,
                                motifStyle = emitterSpec.motifStyle,
                            ) {}
                        }
                    }
                }

                VfxRenderPattern.GRID_POWER_SURGE,
                VfxRenderPattern.ENERGY_WAVE_SWEEP,
                VfxRenderPattern.ENERGY_SPHERE_DETONATION,
                -> {
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = inst.spec.pattern.name,
                        targetKey = "targets_${targets.size}",
                    )
                    if (quality.enableOuterGlowPass && inst.spec.lightingConfig.enableLocalizedBloom) {
                        targets.firstOrNull()?.let { firstTarget ->
                            drawLocalizedBloom(firstTarget, 34f * dynamicScale, primary, 0.34f * fade)
                        }
                    }
                    renderPersistentPilotEffectOrFallback(
                        inst = inst,
                        origin = weaponTip,
                        target = targets.firstOrNull() ?: stageCenter,
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        targets = targets,
                        compositeKey = compositeKey,
                        scale = dynamicScale * resolvedIdentity.scaleMultiplier,
                        resolvedIdentity = resolvedIdentity,
                    ) {}
                }

                VfxRenderPattern.ELEMENTAL_SIGNATURE_BURST -> {
                    val elem = inst.spec.element.takeIf { it != VfxElementType.NONE } ?: inst.identity.element
                    targets.forEachIndexed { idx, target ->
                        val targetId = inst.targetIds.getOrElse(idx) { "t$idx" }
                        val compositeKey = buildPilotInstanceKey(
                            instanceId = inst.instanceId,
                            role = "${VfxRenderPattern.ELEMENTAL_SIGNATURE_BURST.name}_${elem.name}",
                            targetKey = "target_${idx}_$targetId",
                        )
                        if (quality.enableOuterGlowPass && inst.spec.lightingConfig.enableLocalizedBloom && p >= 0.14f) {
                            drawLocalizedBloom(target, 38f * dynamicScale, elem.glowColor, 0.38f * fade)
                        }
                        renderPersistentPilotEffectOrFallback(
                            inst = inst,
                            origin = origin,
                            target = target,
                            primary = elem.coreColor,
                            secondary = elem.rimColor,
                            progress = p,
                            targets = listOf(target),
                            compositeKey = compositeKey,
                            scale = dynamicScale * resolvedIdentity.scaleMultiplier,
                            resolvedIdentity = resolvedIdentity,
                        ) {}
                    }
                }

                VfxRenderPattern.HEAL_SINGLE_BEACON,
                VfxRenderPattern.HEAL_TEAM_SANCTUARY,
                VfxRenderPattern.ENERGY_RESTORE_RING,
                VfxRenderPattern.CLEANSE_PURIFICATION,
                -> {
                    val supportPrimary = inst.spec.defaultPrimaryColor
                    val supportSecondary = inst.spec.defaultSecondaryColor
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = inst.spec.pattern.name,
                        targetKey = "allies_${targets.size}",
                    )
                    if (quality.enableOuterGlowPass && inst.spec.lightingConfig.enableLocalizedBloom) {
                        targets.forEach { target ->
                            drawLocalizedBloom(target, 32f * dynamicScale, supportPrimary, 0.30f * fade)
                        }
                    }
                    renderPersistentPilotEffectOrFallback(
                        inst = inst,
                        origin = origin,
                        target = targets.firstOrNull() ?: stageCenter,
                        primary = supportPrimary,
                        secondary = supportSecondary,
                        progress = p,
                        targets = targets,
                        compositeKey = compositeKey,
                        scale = dynamicScale,
                        resolvedIdentity = resolvedIdentity,
                    ) {}
                }

                VfxRenderPattern.STATUS_GEOMETRIC_GLYPH -> {
                    val glyph = inst.spec.statusGlyph ?: VfxStatusGlyph.UPWARD_CHEVRONS
                    val glyphPrimary = inst.spec.defaultPrimaryColor
                    val glyphSecondary = inst.spec.defaultSecondaryColor
                    targets.forEachIndexed { idx, target ->
                        val targetId = inst.targetIds.getOrElse(idx) { "t$idx" }
                        val compositeKey = buildPilotInstanceKey(
                            instanceId = inst.instanceId,
                            role = "${VfxRenderPattern.STATUS_GEOMETRIC_GLYPH.name}_${glyph.name}",
                            targetKey = "target_${idx}_$targetId",
                        )
                        renderPersistentPilotEffectOrFallback(
                            inst = inst,
                            origin = origin,
                            target = target,
                            primary = glyphPrimary,
                            secondary = glyphSecondary,
                            progress = p,
                            targets = listOf(target),
                            compositeKey = compositeKey,
                            scale = dynamicScale,
                            resolvedIdentity = resolvedIdentity,
                        ) {}
                    }
                }

                VfxRenderPattern.DEFENSE_HEX_SHIELD,
                VfxRenderPattern.SHIELD_IMPACT_RIPPLE,
                VfxRenderPattern.SHIELD_SHATTER_BURST,
                -> {
                    val shieldPrimary = inst.spec.defaultPrimaryColor
                    val shieldSecondary = inst.spec.defaultSecondaryColor
                    targets.forEachIndexed { idx, target ->
                        val targetId = inst.targetIds.getOrElse(idx) { "t$idx" }
                        val compositeKey = buildPilotInstanceKey(
                            instanceId = inst.instanceId,
                            role = inst.spec.pattern.name,
                            targetKey = "target_${idx}_$targetId",
                        )
                        if (quality.enableOuterGlowPass && inst.spec.lightingConfig.enableLocalizedBloom) {
                            drawLocalizedBloom(target, 34f * dynamicScale, shieldPrimary, 0.30f * fade)
                        }
                        renderPersistentPilotEffectOrFallback(
                            inst = inst,
                            origin = origin,
                            target = target,
                            primary = shieldPrimary,
                            secondary = shieldSecondary,
                            progress = p,
                            targets = listOf(target),
                            compositeKey = compositeKey,
                            scale = dynamicScale,
                            resolvedIdentity = resolvedIdentity,
                        ) {}
                    }
                }

                VfxRenderPattern.ZORD_MECHANICAL_CANNON,
                VfxRenderPattern.ZORD_MISSILE_SALVO,
                VfxRenderPattern.ZORD_COMPONENT_BREAK_SPARKS,
                -> {
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = inst.spec.pattern.name,
                        targetKey = "zord_${inst.attackerId}_${targets.size}",
                    )
                    if (quality.enableOuterGlowPass && inst.spec.lightingConfig.enableLocalizedBloom) {
                        val bloomPt = if (inst.spec.pattern == VfxRenderPattern.ZORD_COMPONENT_BREAK_SPARKS) {
                            targets.firstOrNull() ?: origin
                        } else {
                            origin
                        }
                        drawLocalizedBloom(bloomPt, 52f * dynamicScale, primary, 0.42f * fade)
                    }
                    renderPersistentPilotEffectOrFallback(
                        inst = inst,
                        origin = origin,
                        target = targets.firstOrNull() ?: stageCenter,
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        targets = targets,
                        compositeKey = compositeKey,
                        scale = dynamicScale * resolvedIdentity.scaleMultiplier.coerceAtMost(1.35f),
                        resolvedIdentity = resolvedIdentity,
                    ) {}
                }

                VfxRenderPattern.MEGAZORD_COLOSSAL_SLASH,
                VfxRenderPattern.MEGAZORD_FINISHER_BEAM,
                -> {
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = inst.spec.pattern.name,
                        targetKey = "megazord_${inst.attackerId}_${targets.size}",
                    )
                    if (quality.enableOuterGlowPass && inst.spec.lightingConfig.enableLocalizedBloom) {
                        targets.firstOrNull()?.let { firstTarget ->
                            drawLocalizedBloom(firstTarget, 74f * dynamicScale, primary, 0.50f * fade)
                        }
                    }
                    renderPersistentPilotEffectOrFallback(
                        inst = inst,
                        origin = origin,
                        target = targets.firstOrNull() ?: stageCenter,
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        targets = targets,
                        compositeKey = compositeKey,
                        scale = dynamicScale * resolvedIdentity.scaleMultiplier.coerceAtMost(1.40f),
                        resolvedIdentity = resolvedIdentity,
                    ) {}
                }

                VfxRenderPattern.ULTIMATE_FINISHER_NOVA -> {
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = VfxRenderPattern.ULTIMATE_FINISHER_NOVA.name,
                        targetKey = "targets_${targets.size}",
                    )
                    if (quality.enableOuterGlowPass && inst.spec.lightingConfig.enableLocalizedBloom) {
                        targets.firstOrNull()?.let { firstTarget ->
                            drawLocalizedBloom(firstTarget, 68f * dynamicScale, primary, 0.44f * fade)
                        }
                    }
                    renderPersistentPilotEffectOrFallback(
                        inst = inst,
                        origin = weaponTip,
                        target = targets.firstOrNull() ?: stageCenter,
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        targets = targets,
                        compositeKey = compositeKey,
                        scale = dynamicScale * resolvedIdentity.scaleMultiplier,
                        resolvedIdentity = resolvedIdentity,
                    ) {}
                }

                VfxRenderPattern.ENEMY_DARK_STRIKE,
                VfxRenderPattern.ENEMY_FACTION_BEAM,
                VfxRenderPattern.BOSS_PHASE_AURA,
                -> {
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = inst.spec.pattern.name,
                        targetKey = "enemy_${inst.attackerId}_${targets.size}",
                    )
                    if (quality.enableOuterGlowPass && inst.spec.lightingConfig.enableLocalizedBloom) {
                        val bloomPt = if (inst.spec.pattern == VfxRenderPattern.BOSS_PHASE_AURA) {
                            origin
                        } else {
                            targets.firstOrNull() ?: origin
                        }
                        drawLocalizedBloom(bloomPt, 42f * dynamicScale, primary, 0.40f * fade)
                    }
                    renderPersistentPilotEffectOrFallback(
                        inst = inst,
                        origin = origin,
                        target = targets.firstOrNull() ?: stageCenter,
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        targets = targets,
                        compositeKey = compositeKey,
                        scale = dynamicScale * resolvedIdentity.scaleMultiplier,
                        resolvedIdentity = resolvedIdentity,
                    ) {}
                }

                VfxRenderPattern.TARGET_DEFEAT_DISSOLVE,
                VfxRenderPattern.VICTORY_CELEBRATION_BURST,
                -> {
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = inst.spec.pattern.name,
                        targetKey = "targets_${targets.size}",
                    )
                    renderPersistentPilotEffectOrFallback(
                        inst = inst,
                        origin = origin,
                        target = targets.firstOrNull() ?: stageCenter,
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        targets = targets,
                        compositeKey = compositeKey,
                        scale = dynamicScale,
                        resolvedIdentity = resolvedIdentity,
                    ) {}
                }

                VfxRenderPattern.MELEE_IMPACT_BURST -> {
                    targets.forEachIndexed { idx, target ->
                        val targetId = inst.targetIds.getOrElse(idx) { "t$idx" }
                        val compositeKey = buildPilotInstanceKey(
                            instanceId = inst.instanceId,
                            role = VfxRenderPattern.MELEE_IMPACT_BURST.name,
                            targetKey = "target_${idx}_$targetId",
                        )
                        renderPersistentPilotEffectOrFallback(
                            inst = inst,
                            origin = origin,
                            target = target,
                            primary = primary,
                            secondary = secondary,
                            progress = p,
                            compositeKey = compositeKey,
                            scale = dynamicScale * resolvedIdentity.scaleMultiplier,
                            resolvedIdentity = resolvedIdentity,
                        ) {}
                    }
                }

                VfxRenderPattern.WEAPON_SUMMON_FLASH -> {
                    val aimTarget = when {
                        targets.isEmpty() -> Offset(
                            x = (weaponTip.x + facingSign * 48f * invDs)
                                .coerceIn(scaledMetrics.safeHorizontalPx, (vSizeW - scaledMetrics.safeHorizontalPx).coerceAtLeast(scaledMetrics.safeHorizontalPx)),
                            y = weaponTip.y,
                        )
                        else -> targets.first()
                    }
                    val flashScale = baseUnitRatio * casterScale * inst.scaleMultiplier * resolvedIdentity.scaleMultiplier
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = VfxRenderPattern.WEAPON_SUMMON_FLASH.name,
                        targetKey = "caster_${inst.attackerId}",
                    )
                    if (quality.enableOuterGlowPass && inst.spec.lightingConfig.enableLocalizedBloom && resolvedIdentity.enableBloom && p < 0.72f) {
                        val bloomAlpha = (1f - (p / 0.72f)).coerceIn(0f, 1f) * 0.34f
                        drawLocalizedBloom(weaponTip, 24f * flashScale, primary, bloomAlpha)
                    }
                    renderPersistentPilotEffectOrFallback(
                        inst = inst,
                        origin = weaponTip,
                        target = aimTarget,
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        compositeKey = compositeKey,
                        scale = flashScale,
                        resolvedIdentity = resolvedIdentity,
                    ) {}
                }

                VfxRenderPattern.POWER_ACTIVATION_PILLAR -> {
                    val footY = (origin.y + scaledMetrics.baseUnitSpanPx * 0.26f)
                        .coerceAtMost(vSizeH - scaledMetrics.safeBottomPx)
                    val topClampY = scaledMetrics.safeTopPx * 0.5f
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = "FG_${VfxRenderPattern.POWER_ACTIVATION_PILLAR.name}",
                        targetKey = "caster_${inst.attackerId}",
                    )
                    renderPersistentPilotEffectOrFallback(
                        inst = inst,
                        origin = Offset(origin.x, footY),
                        target = Offset(origin.x, topClampY),
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        targets = listOf(origin),
                        compositeKey = compositeKey,
                        scale = baseUnitRatio * casterScale * inst.scaleMultiplier * resolvedIdentity.scaleMultiplier,
                        resolvedIdentity = resolvedIdentity,
                    ) {}
                }

                VfxRenderPattern.BLUNT_CRUSH_WAVE,
                VfxRenderPattern.BATTLEFIELD_SMOKE_EMBERS,
                VfxRenderPattern.BATTLEFIELD_CRACK_RESIDUE,
                -> {
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = inst.spec.pattern.name,
                        targetKey = "targets_${targets.size}",
                    )
                    renderPersistentPilotEffectOrFallback(
                        inst = inst,
                        origin = origin,
                        target = targets.firstOrNull() ?: scaledStageCenter,
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        targets = targets,
                        compositeKey = compositeKey,
                        scale = dynamicScale,
                        resolvedIdentity = resolvedIdentity,
                    ) {}
                }

                VfxRenderPattern.GROUND_DUST_SLAM -> {
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = inst.spec.pattern.name,
                        targetKey = "targets_${targets.size}",
                    )
                    renderPersistentPilotEffectOrFallback(
                        inst = inst,
                        origin = origin,
                        target = targets.firstOrNull() ?: scaledStageCenter,
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        targets = targets,
                        compositeKey = compositeKey,
                        scale = dynamicScale,
                        resolvedIdentity = resolvedIdentity,
                    ) {}
                }

                VfxRenderPattern.ZORD_SUMMON_BEACON -> {
                    val anchor = scaledResolveAnchor(inst.attackerId) ?: scaledStageCenter
                    val footY = (anchor.y + scaledMetrics.baseUnitSpanPx * 0.26f)
                        .coerceAtMost(vSizeH - scaledMetrics.safeBottomPx)
                    val topClampY = scaledMetrics.safeTopPx * 0.5f
                    val compositeKey = buildPilotInstanceKey(
                        instanceId = inst.instanceId,
                        role = "FG_${VfxRenderPattern.ZORD_SUMMON_BEACON.name}",
                        targetKey = "caster_${inst.attackerId}",
                    )
                    renderPersistentPilotEffectOrFallback(
                        inst = inst,
                        origin = Offset(anchor.x, footY),
                        target = Offset(anchor.x, topClampY),
                        primary = primary,
                        secondary = secondary,
                        progress = p,
                        targets = listOf(anchor),
                        compositeKey = compositeKey,
                        scale = baseUnitRatio * casterScale * inst.scaleMultiplier * resolvedIdentity.scaleMultiplier.coerceAtMost(1.30f),
                        resolvedIdentity = resolvedIdentity,
                    ) {}
                }
            }

            // 3B. Original HD Pixel-Art Asset Composition Pass (32 vfx_sheet_*_8f strips + Sprite Fusion modules)
            val fgAssetRecipe = com.example.combat.vfx.pixel.PixelVfxAssetCompositionResolver.resolveRecipe(
                inst = inst,
                resolvedIdentity = resolvedIdentity,
            )
            if (fgAssetRecipe.hasForegroundLayers) {
                val fgFootOffsetY = scaledMetrics.baseUnitSpanPx * 0.24f * casterScale
                val fgCasterFeet = Offset(
                    x = origin.x,
                    y = (origin.y + fgFootOffsetY).coerceAtMost(vSizeH - scaledMetrics.safeBottomPx),
                )
                renderPersistentAssetCompositePass(
                    inst = inst,
                    pass = com.example.combat.vfx.pixel.CompositeLayerPass.FOREGROUND_IN_FRONT,
                    recipe = fgAssetRecipe,
                    resolvedIdentity = resolvedIdentity,
                    casterOrigin = origin,
                    casterWeaponTip = weaponTip,
                    casterFeet = fgCasterFeet,
                    targets = targets,
                    stageCenter = scaledStageCenter,
                    primary = primary,
                    secondary = secondary,
                    progress = p,
                    scale = dynamicScale * resolvedIdentity.scaleMultiplier.coerceIn(0.95f, 1.38f),
                    footOffsetY = fgFootOffsetY,
                )
            }
            if (fgAssetRecipe.includeSpriteFlashCue && quality.enableOuterGlowPass && p in 0.14f..0.48f) {
                val flashAlpha = (1f - kotlin.math.abs((p - 0.30f) / 0.18f)).coerceIn(0f, 1f) * 0.34f
                drawLocalizedBloom(origin, 42f * dynamicScale, resolvedIdentity.glowColor, flashAlpha)
            }

            // 4. Layer 5 & 7: Pooled Pixel Particle Burst & Controlled Smoke Aftermath
            if (p >= inst.spec.timing.executionEnd * 0.7f) {
                val rawBurst = targets.firstOrNull() ?: origin
                val burstAnchor = Offset(
                    x = rawBurst.x.coerceIn(scaledMetrics.safeHorizontalPx, vSizeW - scaledMetrics.safeHorizontalPx),
                    y = rawBurst.y.coerceIn(scaledMetrics.safeTopPx, vSizeH - scaledMetrics.safeBottomPx),
                )
                val safeSpread = (inst.spec.particleConfig.spreadRadiusDp * baseUnitRatio * 0.72f * dynamicScale)
                    .coerceIn(18f * invDs, kotlin.math.min(vSizeW, vSizeH) * 0.24f)
                renderPersistentParticleBurstOrFallback(
                    inst = inst,
                    anchor = burstAnchor,
                    primary = primary,
                    secondary = secondary,
                    particleCount = particleCount,
                    spreadPx = safeSpread,
                    pxScale = inst.spec.particleConfig.pixelSizeScale,
                    progress = p,
                ) {}
            }
        }

        // Single composited foreground PixelVfxEngine pass per frame using cached reusable foregroundBuffer
        flushForegroundPixelVfxPass(vStageW, vStageH, stageW, stageH)
        activeVfxDownsample = 1

        // Crisp full-resolution pixel-art prop overlay: Phantom Ranger detaches his Power Ruby
        // in front of his chest/hand to charge and fire the Power Ruby Beam!
        instances.forEach { inst ->
            val isPowerRubyBeam = inst.identity.gridPowerStyle == com.example.model.GridPowerVfxStyle.POWER_RUBY_BEAM ||
                (inst.attackerId == "ranger_phantom" && inst.identity.abilityName?.contains("Power Ruby", ignoreCase = true) == true)
            if (isPowerRubyBeam) {
                val rubyBitmap = com.example.ui.hd2d.ApprovedRangerBitmapStore.loadDrawable(
                    R.drawable.img_prop_phantom_power_ruby_option_b,
                )
                if (rubyBitmap != null) {
                    val fullOrigin = resolveAnchor(inst.attackerId) ?: Offset(size.width * 0.28f, size.height * 0.56f)
                    val fullTargets = resolveTargetOffsets(inst, resolveAnchor, stageCenter)
                    val fullFacing = if ((fullTargets.firstOrNull()?.x ?: stageCenter.x) >= fullOrigin.x) 1f else -1f
                    val fullCasterScale = metrics.resolveUnitScale(inst.attackerId).coerceIn(0.75f, 2.0f)
                    val p = inst.progress.coerceIn(0f, 1f)
                    val extendFrac = when {
                        p < 0.20f -> (p / 0.20f).coerceIn(0f, 1f)
                        p > 0.84f -> (1f - (p - 0.84f) / 0.16f).coerceIn(0f, 1f)
                        else -> 1f
                    }
                    val rubyCenter = Offset(
                        x = fullOrigin.x + fullFacing * metrics.baseUnitSpanPx * (0.08f + 0.17f * extendFrac) * fullCasterScale,
                        y = fullOrigin.y - metrics.baseUnitSpanPx * 0.03f * fullCasterScale,
                    )
                    val pulse = 1f + 0.10f * kotlin.math.sin(p * 28f)
                    val propSizePx = (metrics.baseUnitSpanPx * 0.34f * fullCasterScale * (0.62f + 0.38f * extendFrac) * pulse)
                        .coerceIn(22f, 110f)
                    val propAlpha = extendFrac.coerceIn(0f, 1f)
                    if (propAlpha > 0.02f) {
                        drawCircle(
                            color = Color(0xFFDC2626).copy(alpha = 0.34f * propAlpha),
                            radius = propSizePx * 0.68f,
                            center = rubyCenter,
                        )
                        drawCircle(
                            color = Color(0xFFFCA5A5).copy(alpha = 0.42f * propAlpha),
                            radius = propSizePx * 0.42f,
                            center = rubyCenter,
                        )
                        drawApprovedPixelAsset(
                            bitmap = rubyBitmap,
                            centerX = rubyCenter.x,
                            centerY = rubyCenter.y,
                            drawWidthPx = propSizePx,
                            drawHeightPx = propSizePx,
                            alpha = propAlpha,
                        )
                    }
                }
            }
        }
    }

    fun DrawScope.drawSustainedStatusIndicatorsPass(
        allies: List<CombatUnit>,
        allyPositions: List<Offset>,
        allyScales: List<Float>,
        enemies: List<CombatUnit>,
        enemyPositions: List<Offset>,
        enemyScales: List<Float>,
        pulsePhase: Float,
        safeTopPx: Float = 36f,
    ) {
        statusPixelPassDrawsLastFrame = 0
        val hasAllyStatus = allies.any { it.isAlive && it.statuses.isNotEmpty() }
        val hasEnemyStatus = enemies.any { it.isAlive && it.statuses.isNotEmpty() }
        if (!hasAllyStatus && !hasEnemyStatus) {
            if (!statusBufferCleared) {
                statusBuffer?.clear(0)
                statusBufferCleared = true
            }
            return
        }
        try {
            val stageW = size.width.toInt().coerceAtLeast(64)
            val stageH = size.height.toInt().coerceAtLeast(64)
            val ds = resolveVfxPixelDownsample(stageW, stageH)
            val invDs = 1f / ds
            val vStageW = (stageW / ds).coerceAtLeast(64)
            val vStageH = (stageH / ds).coerceAtLeast(64)
            val scaledSafeTop = safeTopPx * invDs
            val buf = getStatusBuffer(vStageW, vStageH)
            buf.clear(0)
            allies.forEachIndexed { idx, unit ->
                if (unit.isAlive && unit.statuses.isNotEmpty()) {
                    val pos = allyPositions.getOrNull(idx) ?: return@forEachIndexed
                    val scale = allyScales.getOrNull(idx) ?: 1f
                    com.example.combat.vfx.pixel.PixelStatusRendererHelper.renderUnitSustainedStatusIntoBuffer(
                        buffer = buf,
                        unit = unit,
                        unitCenter = if (ds == 1) pos else pos * invDs,
                        unitScale = scale * invDs,
                        pulsePhase = pulsePhase,
                        safeTopPx = scaledSafeTop,
                    )
                }
            }
            enemies.forEachIndexed { idx, unit ->
                if (unit.isAlive && unit.statuses.isNotEmpty()) {
                    val pos = enemyPositions.getOrNull(idx) ?: return@forEachIndexed
                    val scale = enemyScales.getOrNull(idx) ?: 1f
                    com.example.combat.vfx.pixel.PixelStatusRendererHelper.renderUnitSustainedStatusIntoBuffer(
                        buffer = buf,
                        unit = unit,
                        unitCenter = if (ds == 1) pos else pos * invDs,
                        unitScale = scale * invDs,
                        pulsePhase = pulsePhase,
                        safeTopPx = scaledSafeTop,
                    )
                }
            }
            val img = buf.updateBitmap()
            statusBufferCleared = false
            drawImage(
                image = img,
                dstSize = IntSize(stageW, stageH),
                filterQuality = FilterQuality.None,
            )
            statusPixelPassDrawsLastFrame = 1
        } catch (e: Exception) {
            runCatching {
                android.util.Log.w(
                    "HdPixelVfxCanvasRenderer",
                    "Sustained status PixelVfxEngine batch pass failed",
                    e,
                )
            }
        }
    }

    /**
     * Draws clean, non-color-only persistent geometric status indicators AND character-attached
     * Option B pixel-art sustained status VFX (Burn embers/flames, Poison rising miasma bubbles,
     * Sleep floating Z-motes, Stun orbiting stars, Freeze/Lockdown crystalline lattice, Shock/Energy
     * Disruption arcs, Corruption dark tendrils, Blind/Accuracy Down optic static) for units
     * carrying active StatusEffectType buffs or debuffs via `PixelVfxEngine`.
     */
    fun DrawScope.drawSustainedStatusIndicators(
        unit: CombatUnit,
        unitCenter: Offset,
        unitScale: Float,
        pulsePhase: Float,
        safeTopPx: Float = 36f,
    ) {
        if (!unit.isAlive || unit.statuses.isEmpty()) return
        try {
            val stageW = size.width.toInt().coerceAtLeast(64)
            val stageH = size.height.toInt().coerceAtLeast(64)
            val ds = resolveVfxPixelDownsample(stageW, stageH)
            val invDs = 1f / ds
            val vStageW = (stageW / ds).coerceAtLeast(64)
            val vStageH = (stageH / ds).coerceAtLeast(64)
            val buf = getStatusBuffer(vStageW, vStageH)
            buf.clear(0)
            com.example.combat.vfx.pixel.PixelStatusRendererHelper.renderUnitSustainedStatusIntoBuffer(
                buffer = buf,
                unit = unit,
                unitCenter = if (ds == 1) unitCenter else unitCenter * invDs,
                unitScale = unitScale * invDs,
                pulsePhase = pulsePhase,
                safeTopPx = safeTopPx * invDs,
            )
            val img = buf.updateBitmap()
            statusBufferCleared = false
            drawImage(
                image = img,
                dstSize = IntSize(stageW, stageH),
                filterQuality = FilterQuality.None,
            )
            statusPixelPassDrawsLastFrame += 1
        } catch (e: Exception) {
            runCatching {
                android.util.Log.w(
                    "HdPixelVfxCanvasRenderer",
                    "Sustained status PixelVfxEngine pass failed for unit=${unit.id}",
                    e,
                )
            }
        }
    }

    // =========================================================================
    // INTERNAL PIXEL-ART LIGHTING & ORCHESTRATION HELPERS
    // =========================================================================

    private fun DrawScope.drawLocalizedBloom(center: Offset, radius: Float, color: Color, alpha: Float) {
        val dsScale = activeVfxDownsample.toFloat()
        val scaledRadius = radius * dsScale
        if (alpha <= 0.01f || scaledRadius <= 2f) return
        val scaledCenter = if (activeVfxDownsample == 1) center else center * dsScale
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.copy(alpha = alpha), color.copy(alpha = alpha * 0.30f), Color.Transparent),
                center = scaledCenter,
                radius = scaledRadius,
            ),
            radius = scaledRadius,
            center = scaledCenter,
            blendMode = BlendMode.Screen,
        )
        localizedBloomDrawsLastFrame += 1
    }

    /**
     * Returns true if [pattern] has an active [com.example.combat.vfx.pixel.PixelVfxEffectInstance]
     * migration that must execute in live combat regardless of whether a PNG sprite sheet is present.
     */
    fun isMigratedPixelVfxPattern(pattern: VfxRenderPattern): Boolean = when (pattern) {
        VfxRenderPattern.SWORD_ARC_SLASH,
        VfxRenderPattern.AXE_HEAVY_CLEAVE,
        VfxRenderPattern.DAGGER_CROSS_FLURRY,
        VfxRenderPattern.STAFF_SHOCK_SWING,
        VfxRenderPattern.WEAPON_ATTACHED_TRAIL,
        VfxRenderPattern.WEAPON_SUMMON_FLASH,
        VfxRenderPattern.SPEAR_PIERCE_THRUST,
        VfxRenderPattern.MELEE_IMPACT_BURST,
        VfxRenderPattern.BOW_ENERGY_VOLLEY,
        VfxRenderPattern.BLASTER_BARRAGE,
        VfxRenderPattern.ENERGY_BLAST_BOLT,
        VfxRenderPattern.ENERGY_BEAM_CANNON,
        VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE,
        VfxRenderPattern.GRID_POWER_SURGE,
        VfxRenderPattern.ENERGY_WAVE_SWEEP,
        VfxRenderPattern.ENERGY_SPHERE_DETONATION,
        VfxRenderPattern.ELEMENTAL_SIGNATURE_BURST,
        VfxRenderPattern.HEAL_SINGLE_BEACON,
        VfxRenderPattern.HEAL_TEAM_SANCTUARY,
        VfxRenderPattern.ENERGY_RESTORE_RING,
        VfxRenderPattern.CLEANSE_PURIFICATION,
        VfxRenderPattern.STATUS_GEOMETRIC_GLYPH,
        VfxRenderPattern.DEFENSE_HEX_SHIELD,
        VfxRenderPattern.SHIELD_IMPACT_RIPPLE,
        VfxRenderPattern.SHIELD_SHATTER_BURST,
        VfxRenderPattern.POWER_ACTIVATION_PILLAR,
        VfxRenderPattern.ULTIMATE_FINISHER_NOVA,
        VfxRenderPattern.TARGET_DEFEAT_DISSOLVE,
        VfxRenderPattern.VICTORY_CELEBRATION_BURST,
        VfxRenderPattern.BLUNT_CRUSH_WAVE,
        VfxRenderPattern.GROUND_DUST_SLAM,
        VfxRenderPattern.BATTLEFIELD_CRACK_RESIDUE,
        VfxRenderPattern.BATTLEFIELD_SMOKE_EMBERS,
        VfxRenderPattern.ENEMY_DARK_STRIKE,
        VfxRenderPattern.ENEMY_FACTION_BEAM,
        VfxRenderPattern.BOSS_PHASE_AURA,
        VfxRenderPattern.ZORD_MECHANICAL_CANNON,
        VfxRenderPattern.ZORD_MISSILE_SALVO,
        VfxRenderPattern.ZORD_COMPONENT_BREAK_SPARKS,
        VfxRenderPattern.ZORD_SUMMON_BEACON,
        VfxRenderPattern.MEGAZORD_COLOSSAL_SLASH,
        VfxRenderPattern.MEGAZORD_FINISHER_BEAM,
        -> true
    }

    /**
     * Instance-aware check confirming whether an active [ActiveVfxInstance] renders through
     * PixelVfxEngine cleanly without duplicate PNG sprite-sheet overlays.
     */
    fun isMigratedPixelVfxInstance(inst: ActiveVfxInstance): Boolean =
        isMigratedPixelVfxPattern(inst.spec.pattern)

    /**
     * Returns true if [pattern] is completely rendered by [com.example.combat.vfx.pixel.PixelVfxOrchestrator]
     * such that drawing a static PNG sprite sheet at the same target anchor would cause duplicate rendering.
     */
    fun isFullyMigratedPixelVfxPattern(pattern: VfxRenderPattern): Boolean =
        isMigratedPixelVfxPattern(pattern)

    fun isFullyMigratedPixelVfxInstance(inst: ActiveVfxInstance): Boolean =
        isMigratedPixelVfxInstance(inst)

    // Legacy Canvas procedural VFX methods removed cleanly in Phase 3F; PixelVfxEngine renders all patterns.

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

    private var pilotOrchestrator: com.example.combat.vfx.pixel.PixelVfxOrchestrator? = null
    private var foregroundBuffer: com.example.combat.vfx.pixel.PixelVfxBuffer? = null
    private val persistentPilotInstances = mutableMapOf<String, com.example.combat.vfx.pixel.PixelVfxEffectInstance>()
    private val persistentAssetForegroundInstances = mutableMapOf<String, com.example.combat.vfx.pixel.PixelVfxCompositeEffectInstance>()
    private val frameUpdatedKeys = mutableSetOf<String>()

    private var backgroundOrchestrator: com.example.combat.vfx.pixel.PixelVfxOrchestrator? = null
    private var backgroundBuffer: com.example.combat.vfx.pixel.PixelVfxBuffer? = null
    private val persistentBackgroundInstances = mutableMapOf<String, com.example.combat.vfx.pixel.PixelVfxEffectInstance>()
    private val persistentAssetBackgroundInstances = mutableMapOf<String, com.example.combat.vfx.pixel.PixelVfxCompositeEffectInstance>()
    private val backgroundFrameUpdatedKeys = mutableSetOf<String>()

    private var statusBuffer: com.example.combat.vfx.pixel.PixelVfxBuffer? = null
    private val retainIdsScratch = HashSet<String>(32)
    private var activeVfxDownsample: Int = 1
    private var bgBufferCleared: Boolean = true
    private var fgBufferCleared: Boolean = true
    private var statusBufferCleared: Boolean = true
    private var auraBufferCleared: Boolean = true
    private val auraIdentityCache = HashMap<String, com.example.combat.vfx.pixel.ResolvedVfxVisualIdentity>(16)

    /**
     * Density-aware virtual pixel scale for software PixelVfxEngine buffers.
     * High-DPI phones/emulators (density >= 1.75) render crisp 2x/3x pixel-art blocks
     * blitted with FilterQuality.None (4x–9x fewer software pixels per frame), while
     * Density(1f) headless test canvases preserve 1:1 native buffer coordinates.
     */
    private fun DrawScope.resolveVfxPixelDownsample(stageW: Int, stageH: Int): Int {
        if (density < 1.75f) return 1
        val maxDim = maxOf(stageW, stageH)
        return when {
            maxDim >= 960 && density >= 2.75f -> 3
            maxDim >= 600 -> 2
            else -> 1
        }
    }

    var foregroundPixelPassDrawsLastFrame: Int = 0
        private set
    var backgroundPixelPassDrawsLastFrame: Int = 0
        private set
    var statusPixelPassDrawsLastFrame: Int = 0
        private set
    var spriteSheetDrawsLastFrame: Int = 0
        private set
    var localizedBloomDrawsLastFrame: Int = 0
        private set
    var assetCompositeBackgroundDrawsLastFrame: Int = 0
        private set
    var assetCompositeForegroundDrawsLastFrame: Int = 0
        private set

    fun buildPilotInstanceKey(
        instanceId: Long,
        role: String,
        targetKey: String,
    ): String = "$instanceId:$role:$targetKey"

    internal fun getForegroundBufferForTest(w: Int, h: Int): com.example.combat.vfx.pixel.PixelVfxBuffer =
        foregroundBuffer ?: getForegroundBuffer(w, h)

    internal fun currentForegroundBufferInstanceForTest(): com.example.combat.vfx.pixel.PixelVfxBuffer? =
        foregroundBuffer

    internal fun getBackgroundBufferForTest(w: Int, h: Int): com.example.combat.vfx.pixel.PixelVfxBuffer =
        backgroundBuffer ?: getBackgroundBuffer(w, h)

    internal fun currentBackgroundBufferInstanceForTest(): com.example.combat.vfx.pixel.PixelVfxBuffer? =
        backgroundBuffer

    internal fun getStatusBufferForTest(w: Int, h: Int): com.example.combat.vfx.pixel.PixelVfxBuffer =
        statusBuffer ?: getStatusBuffer(w, h)

    internal fun currentStatusBufferInstanceForTest(): com.example.combat.vfx.pixel.PixelVfxBuffer? =
        statusBuffer

    internal fun activePersistentPilotKeysForTest(): Set<String> =
        persistentPilotInstances.keys.toSet()

    internal fun activePersistentBackgroundKeysForTest(): Set<String> =
        persistentBackgroundInstances.keys.toSet()

    internal fun activePersistentAssetForegroundKeysForTest(): Set<String> =
        persistentAssetForegroundInstances.keys.toSet()

    internal fun activePersistentAssetBackgroundKeysForTest(): Set<String> =
        persistentAssetBackgroundInstances.keys.toSet()

    internal fun activePersistentPilotInstanceForTest(key: String): com.example.combat.vfx.pixel.PixelVfxEffectInstance? =
        persistentPilotInstances[key]

    fun clearCombatPassState() {
        resetForegroundPixelEngineForTest()
    }

    internal fun resetForegroundPixelEngineForTest() {
        persistentPilotInstances.values.forEach { it.cancel() }
        persistentPilotInstances.clear()
        persistentAssetForegroundInstances.values.forEach { it.cancel() }
        persistentAssetForegroundInstances.clear()
        pilotOrchestrator?.clearAll()
        pilotOrchestrator = null
        foregroundBuffer?.clear(0)
        foregroundBuffer = null
        frameUpdatedKeys.clear()
        persistentBackgroundInstances.values.forEach { it.cancel() }
        persistentBackgroundInstances.clear()
        persistentAssetBackgroundInstances.values.forEach { it.cancel() }
        persistentAssetBackgroundInstances.clear()
        backgroundOrchestrator?.clearAll()
        backgroundOrchestrator = null
        backgroundBuffer?.clear(0)
        backgroundBuffer = null
        backgroundFrameUpdatedKeys.clear()
        statusBuffer?.clear(0)
        statusBuffer = null
        persistentUnitAuras.values.forEach { it.cancel() }
        persistentUnitAuras.clear()
        auraBuffer?.clear(0)
        auraBuffer = null
        retainIdsScratch.clear()
        auraIdentityCache.clear()
        activeVfxDownsample = 1
        bgBufferCleared = true
        fgBufferCleared = true
        statusBufferCleared = true
        auraBufferCleared = true
        foregroundPixelPassDrawsLastFrame = 0
        backgroundPixelPassDrawsLastFrame = 0
        statusPixelPassDrawsLastFrame = 0
        spriteSheetDrawsLastFrame = 0
        localizedBloomDrawsLastFrame = 0
        assetCompositeBackgroundDrawsLastFrame = 0
        assetCompositeForegroundDrawsLastFrame = 0
    }

    internal fun currentAuraBufferInstanceForTest(): com.example.combat.vfx.pixel.PixelVfxBuffer? =
        auraBuffer

    private fun getStatusBuffer(w: Int, h: Int): com.example.combat.vfx.pixel.PixelVfxBuffer {
        val width = w.coerceAtLeast(64)
        val height = h.coerceAtLeast(64)
        val existing = statusBuffer
        if (existing == null) {
            val created = com.example.combat.vfx.pixel.PixelVfxBuffer(width, height)
            statusBuffer = created
            return created
        }
        if (existing.width != width || existing.height != height) {
            existing.resize(width, height)
        }
        return existing
    }

    private fun getBackgroundBuffer(w: Int, h: Int): com.example.combat.vfx.pixel.PixelVfxBuffer {
        val width = w.coerceAtLeast(64)
        val height = h.coerceAtLeast(64)
        val existing = backgroundBuffer
        if (existing == null) {
            val created = com.example.combat.vfx.pixel.PixelVfxBuffer(width, height)
            backgroundBuffer = created
            return created
        }
        if (existing.width != width || existing.height != height) {
            existing.resize(width, height)
        }
        return existing
    }

    private fun getBackgroundOrchestrator(w: Int, h: Int): com.example.combat.vfx.pixel.PixelVfxOrchestrator {
        val width = w.coerceAtLeast(64)
        val height = h.coerceAtLeast(64)
        val orch = backgroundOrchestrator
        if (orch == null) {
            val newOrch = com.example.combat.vfx.pixel.PixelVfxOrchestrator(width, height)
            persistentBackgroundInstances.values.forEach { fx ->
                if (!fx.isDone) {
                    newOrch.addEffect(fx)
                }
            }
            persistentAssetBackgroundInstances.values.forEach { fx ->
                if (!fx.isDone) {
                    newOrch.addEffect(fx)
                }
            }
            backgroundOrchestrator = newOrch
            return newOrch
        }
        if (orch.width != width || orch.height != height) {
            orch.resize(width, height)
        }
        return orch
    }

    private fun beginBackgroundPixelVfxFrame(
        stageW: Int,
        stageH: Int,
        instances: List<ActiveVfxInstance>,
    ) {
        backgroundFrameUpdatedKeys.clear()
        val orch = getBackgroundOrchestrator(stageW, stageH)
        val activeInstanceById = instances.filter { !it.isComplete }.associateBy { it.instanceId }
        val iterator = persistentBackgroundInstances.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            val parentId = entry.key.substringBefore(':').toLongOrNull()
            val parentInst = if (parentId != null) activeInstanceById[parentId] else null
            if (parentInst == null || entry.value.isDone) {
                entry.value.cancel()
                orch.removeEffect(entry.value)
                iterator.remove()
            }
        }
        val assetIterator = persistentAssetBackgroundInstances.iterator()
        while (assetIterator.hasNext()) {
            val entry = assetIterator.next()
            val parentId = entry.key.substringBefore(':').toLongOrNull()
            val parentInst = if (parentId != null) activeInstanceById[parentId] else null
            if (parentInst == null || entry.value.isDone) {
                entry.value.cancel()
                orch.removeEffect(entry.value)
                assetIterator.remove()
            }
        }
        retainIdsScratch.clear()
        persistentBackgroundInstances.values.forEach { retainIdsScratch.add(it.id) }
        persistentAssetBackgroundInstances.values.forEach { retainIdsScratch.add(it.id) }
        orch.retainAll(retainIdsScratch)
    }

    private fun DrawScope.flushBackgroundPixelVfxPass(
        vStageW: Int,
        vStageH: Int,
        dstStageW: Int,
        dstStageH: Int,
    ) {
        val orch = backgroundOrchestrator ?: return
        if (backgroundFrameUpdatedKeys.isEmpty() || orch.activeCount == 0) {
            if (!bgBufferCleared) {
                backgroundBuffer?.clear(0)
                bgBufferCleared = true
            }
            return
        }
        orch.renderAll()
        assetCompositeBackgroundDrawsLastFrame = persistentAssetBackgroundInstances.values
            .sumOf { fx ->
                if (fx.lastFrameAssetLayersBlitted > 0) fx.lastFrameAssetLayersBlitted
                else if (fx.lastFramePixelsWritten > 0) 1
                else 0
            }
        val targetBuf = getBackgroundBuffer(vStageW, vStageH)
        orch.compositor.compositeTo(targetBuf)
        val img = targetBuf.updateBitmap()
        bgBufferCleared = false
        drawImage(
            image = img,
            dstSize = IntSize(dstStageW, dstStageH),
            filterQuality = FilterQuality.None,
        )
        backgroundPixelPassDrawsLastFrame += 1
    }

    private fun colorToArgbInt(color: Color): Int = android.graphics.Color.argb(
        (color.alpha * 255f).roundToInt().coerceIn(0, 255),
        (color.red * 255f).roundToInt().coerceIn(0, 255),
        (color.green * 255f).roundToInt().coerceIn(0, 255),
        (color.blue * 255f).roundToInt().coerceIn(0, 255),
    )

    private fun DrawScope.renderPersistentAssetCompositePass(
        inst: ActiveVfxInstance,
        pass: com.example.combat.vfx.pixel.CompositeLayerPass,
        recipe: com.example.combat.vfx.pixel.PixelVfxAssetCompositionRecipe,
        resolvedIdentity: com.example.combat.vfx.pixel.ResolvedVfxVisualIdentity,
        casterOrigin: Offset,
        casterWeaponTip: Offset,
        casterFeet: Offset,
        targets: List<Offset>,
        stageCenter: Offset,
        primary: Color,
        secondary: Color,
        progress: Float,
        scale: Float,
        footOffsetY: Float,
    ) {
        try {
            val w = (size.width.toInt() / activeVfxDownsample).coerceAtLeast(64)
            val h = (size.height.toInt() / activeVfxDownsample).coerceAtLeast(64)
            val isBg = pass == com.example.combat.vfx.pixel.CompositeLayerPass.BACKGROUND_BEHIND_UNIT
            val orch = if (isBg) getBackgroundOrchestrator(w, h) else getPilotOrchestrator(w, h)
            val store = if (isBg) persistentAssetBackgroundInstances else persistentAssetForegroundInstances
            val updatedKeys = if (isBg) backgroundFrameUpdatedKeys else frameUpdatedKeys
            val role = if (isBg) "ASSET_BG" else "ASSET_FG"
            val compositeKey = buildPilotInstanceKey(
                instanceId = inst.instanceId,
                role = role,
                targetKey = recipe.recipeId,
            )

            val elem = inst.spec.element.takeIf { it != VfxElementType.NONE } ?: inst.identity.element
            val primArg = colorToArgbInt(primary)
            val secArg = colorToArgbInt(secondary)
            val elemPrimArg = colorToArgbInt(if (elem != VfxElementType.NONE) elem.coreColor else primary)
            val elemSecArg = colorToArgbInt(if (elem != VfxElementType.NONE) elem.rimColor else secondary)
            val glowArg = colorToArgbInt(resolvedIdentity.glowColor)

            val fx = store.getOrPut(compositeKey) {
                val created = com.example.combat.vfx.pixel.PixelVfxCompositeEffectInstance(
                    id = "persist_${role.lowercase()}_$compositeKey",
                    pass = pass,
                    recipe = recipe,
                    casterOrigin = casterOrigin,
                    casterWeaponTip = casterWeaponTip,
                    casterFeet = casterFeet,
                    targets = targets,
                    stageCenter = stageCenter,
                    primaryArgb = primArg,
                    secondaryArgb = secArg,
                    elementPrimaryArgb = elemPrimArg,
                    elementSecondaryArgb = elemSecArg,
                    glowArgb = glowArg,
                    scale = scale,
                    totalDuration = (inst.durationMs / 1000f).coerceAtLeast(0.16f),
                    footOffsetY = footOffsetY,
                )
                orch.addEffect(created)
                created
            }
            orch.addEffect(fx)
            if (updatedKeys.add(compositeKey)) {
                fx.primaryArgb = primArg
                fx.secondaryArgb = secArg
                fx.elementPrimaryArgb = elemPrimArg
                fx.elementSecondaryArgb = elemSecArg
                fx.glowArgb = glowArg
                fx.footOffsetY = footOffsetY
                fx.syncState(
                    newProgress = progress,
                    newCasterOrigin = casterOrigin,
                    newCasterWeaponTip = casterWeaponTip,
                    newCasterFeet = casterFeet,
                    newTargets = targets,
                    newStageCenter = stageCenter,
                    newScale = scale,
                )
            }
        } catch (_: Exception) {
            // Safe presentation fallback: primary PixelVfxEngine pass continues uninterrupted
        }
    }

    private fun DrawScope.renderPersistentBackgroundEffectOrFallback(
        inst: ActiveVfxInstance,
        origin: Offset,
        targets: List<Offset>,
        primary: Color,
        secondary: Color,
        progress: Float,
        compositeKey: String,
        scale: Float,
        footOffsetY: Float,
        safeBottomY: Float,
        topClampY: Float,
        fallback: () -> Unit,
    ) {
        try {
            val w = (size.width.toInt() / activeVfxDownsample).coerceAtLeast(64)
            val h = (size.height.toInt() / activeVfxDownsample).coerceAtLeast(64)
            val orch = getBackgroundOrchestrator(w, h)
            val primArg = android.graphics.Color.argb((primary.alpha * 255).toInt(), (primary.red * 255).toInt(), (primary.green * 255).toInt(), (primary.blue * 255).toInt())
            val secArg = android.graphics.Color.argb((secondary.alpha * 255).toInt(), (secondary.red * 255).toInt(), (secondary.green * 255).toInt(), (secondary.blue * 255).toInt())
            val resolvedIdentity = com.example.combat.vfx.pixel.VfxVisualIdentityResolver.resolve(inst.identity)

            val fx = persistentBackgroundInstances.getOrPut(compositeKey) {
                val created: com.example.combat.vfx.pixel.PixelVfxEffectInstance = when (inst.spec.pattern) {
                    VfxRenderPattern.POWER_ACTIVATION_PILLAR -> {
                        com.example.combat.vfx.pixel.PixelTransformationPillarEffectInstance(
                            id = "persist_bg_pillar_$compositeKey",
                            footCenter = origin,
                            targetCenter = targets.firstOrNull() ?: origin,
                            topClampY = topClampY,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            scale = scale,
                            isBackgroundPass = true,
                            totalDuration = inst.durationMs / 1000f,
                            motifStyle = resolvedIdentity.motifStyle,
                        )
                    }
                    VfxRenderPattern.ZORD_SUMMON_BEACON -> {
                        com.example.combat.vfx.pixel.PixelZordSummonBeaconEffectInstance(
                            id = "persist_bg_zord_beacon_$compositeKey",
                            footCenter = origin,
                            targetCenter = targets.firstOrNull() ?: origin,
                            topClampY = topClampY,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            scale = scale,
                            isBackgroundPass = true,
                            totalDuration = inst.durationMs / 1000f,
                            motifStyle = resolvedIdentity.motifStyle,
                        )
                    }
                    VfxRenderPattern.BOSS_PHASE_AURA -> {
                        com.example.combat.vfx.pixel.PixelBossPhaseEffectInstance(
                            id = "persist_bg_boss_phase_$compositeKey",
                            origin = origin,
                            targets = targets,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            enemyFaction = inst.identity.enemyFaction ?: inst.spec.enemyFaction ?: com.example.model.EnemyFaction.ZEDDS_EMPIRE,
                            scale = scale,
                            isBackgroundPass = true,
                            totalDuration = inst.durationMs / 1000f,
                            motifStyle = resolvedIdentity.motifStyle,
                            enemyCodexKey = inst.identity.enemyCodexKey,
                            abilityName = inst.identity.abilityName,
                        )
                    }
                    VfxRenderPattern.GROUND_DUST_SLAM -> {
                        if (inst.spec.category == VfxCategory.VFX_11_ZORD_COMBAT) {
                            com.example.combat.vfx.pixel.PixelZordMechanicalEffectInstance(
                                id = "persist_bg_zord_slam_$compositeKey",
                                origin = origin,
                                targets = targets,
                                pattern = inst.spec.pattern,
                                primaryColor = primArg,
                                secondaryColor = secArg,
                                scale = scale,
                                footOffsetY = footOffsetY,
                                safeBottomY = safeBottomY,
                                isBackgroundPass = true,
                                totalDuration = inst.durationMs / 1000f,
                                particleShape = resolvedIdentity.particleShape,
                                motifStyle = resolvedIdentity.motifStyle,
                            )
                        } else {
                            com.example.combat.vfx.pixel.PixelBattlefieldResidueEffectInstance(
                                id = "persist_bg_residue_$compositeKey",
                                origin = origin,
                                targets = targets,
                                pattern = inst.spec.pattern,
                                primaryColor = primArg,
                                secondaryColor = secArg,
                                scale = scale,
                                footOffsetY = footOffsetY,
                                safeBottomY = safeBottomY,
                                isBackgroundPass = true,
                                totalDuration = inst.durationMs / 1000f,
                            )
                        }
                    }
                    else -> {
                        com.example.combat.vfx.pixel.PixelBattlefieldResidueEffectInstance(
                            id = "persist_bg_residue_$compositeKey",
                            origin = origin,
                            targets = targets,
                            pattern = inst.spec.pattern,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            scale = scale,
                            footOffsetY = footOffsetY,
                            safeBottomY = safeBottomY,
                            isBackgroundPass = true,
                            totalDuration = inst.durationMs / 1000f,
                        )
                    }
                }
                orch.addEffect(created)
                created
            }
            orch.addEffect(fx)
            if (backgroundFrameUpdatedKeys.add(compositeKey)) {
                when (fx) {
                    is com.example.combat.vfx.pixel.PixelTransformationPillarEffectInstance -> {
                        fx.primaryColor = primArg
                        fx.secondaryColor = secArg
                        fx.updateAnchors(origin, targets.firstOrNull() ?: origin, topClampY, scale)
                        fx.setProgress(progress)
                    }
                    is com.example.combat.vfx.pixel.PixelZordSummonBeaconEffectInstance -> {
                        fx.primaryColor = primArg
                        fx.secondaryColor = secArg
                        fx.updateAnchors(origin, targets.firstOrNull() ?: origin, topClampY, scale)
                        fx.setProgress(progress)
                    }
                    is com.example.combat.vfx.pixel.PixelBossPhaseEffectInstance -> {
                        fx.primaryColor = primArg
                        fx.secondaryColor = secArg
                        fx.updateAnchors(origin, targets, scale)
                        fx.setProgress(progress)
                    }
                    is com.example.combat.vfx.pixel.PixelZordMechanicalEffectInstance -> {
                        fx.primaryColor = primArg
                        fx.secondaryColor = secArg
                        fx.updateAnchors(origin, targets, scale, footOffsetY, safeBottomY)
                        fx.setProgress(progress)
                    }
                    is com.example.combat.vfx.pixel.PixelBattlefieldResidueEffectInstance -> {
                        fx.primaryColor = primArg
                        fx.secondaryColor = secArg
                        fx.updateAnchors(origin, targets, scale, footOffsetY, safeBottomY)
                        fx.setProgress(progress)
                    }
                }
            }
        } catch (_: Exception) {
            fallback()
        }
    }

    private fun getForegroundBuffer(w: Int, h: Int): com.example.combat.vfx.pixel.PixelVfxBuffer {
        val width = w.coerceAtLeast(64)
        val height = h.coerceAtLeast(64)
        val existing = foregroundBuffer
        if (existing == null) {
            val created = com.example.combat.vfx.pixel.PixelVfxBuffer(width, height)
            foregroundBuffer = created
            return created
        }
        if (existing.width != width || existing.height != height) {
            existing.resize(width, height)
        }
        return existing
    }

    private fun getPilotOrchestrator(w: Int, h: Int): com.example.combat.vfx.pixel.PixelVfxOrchestrator {
        val width = w.coerceAtLeast(64)
        val height = h.coerceAtLeast(64)
        val orch = pilotOrchestrator
        if (orch == null) {
            val newOrch = com.example.combat.vfx.pixel.PixelVfxOrchestrator(width, height)
            // Re-attach surviving active instances when initializing orchestrator
            persistentPilotInstances.values.forEach { fx ->
                if (!fx.isDone) {
                    newOrch.addEffect(fx)
                }
            }
            persistentAssetForegroundInstances.values.forEach { fx ->
                if (!fx.isDone) {
                    newOrch.addEffect(fx)
                }
            }
            pilotOrchestrator = newOrch
            return newOrch
        }
        if (orch.width != width || orch.height != height) {
            orch.resize(width, height)
        }
        return orch
    }

    private fun beginForegroundPixelVfxFrame(
        stageW: Int,
        stageH: Int,
        instances: List<ActiveVfxInstance>,
    ) {
        frameUpdatedKeys.clear()
        val orch = getPilotOrchestrator(stageW, stageH)
        val activeInstanceById = instances.filter { !it.isComplete }.associateBy { it.instanceId }

        val iterator = persistentPilotInstances.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            val parentId = entry.key.substringBefore(':').toLongOrNull()
            val parentInst = if (parentId != null) activeInstanceById[parentId] else null
            val isChargeRole = entry.key.contains(":PREPARATION_CHARGE:")
            val chargeStageExpired = isChargeRole && parentInst?.currentStage != VfxLifecycleStage.PREPARATION
            if (parentInst == null || chargeStageExpired || entry.value.isDone) {
                entry.value.cancel()
                orch.removeEffect(entry.value)
                iterator.remove()
            }
        }
        val assetIterator = persistentAssetForegroundInstances.iterator()
        while (assetIterator.hasNext()) {
            val entry = assetIterator.next()
            val parentId = entry.key.substringBefore(':').toLongOrNull()
            val parentInst = if (parentId != null) activeInstanceById[parentId] else null
            if (parentInst == null || entry.value.isDone) {
                entry.value.cancel()
                orch.removeEffect(entry.value)
                assetIterator.remove()
            }
        }
        retainIdsScratch.clear()
        persistentPilotInstances.values.forEach { retainIdsScratch.add(it.id) }
        persistentAssetForegroundInstances.values.forEach { retainIdsScratch.add(it.id) }
        orch.retainAll(retainIdsScratch)
    }

    private fun DrawScope.flushForegroundPixelVfxPass(
        vStageW: Int,
        vStageH: Int,
        dstStageW: Int,
        dstStageH: Int,
    ) {
        val orch = pilotOrchestrator ?: return
        if (frameUpdatedKeys.isEmpty() || orch.activeCount == 0) {
            if (!fgBufferCleared) {
                foregroundBuffer?.clear(0)
                fgBufferCleared = true
            }
            return
        }
        orch.renderAll()
        assetCompositeForegroundDrawsLastFrame = persistentAssetForegroundInstances.values
            .sumOf { fx ->
                if (fx.lastFrameAssetLayersBlitted > 0) fx.lastFrameAssetLayersBlitted
                else if (fx.lastFramePixelsWritten > 0) 1
                else 0
            }
        val targetBuf = getForegroundBuffer(vStageW, vStageH)
        orch.compositor.compositeTo(targetBuf)
        val img = targetBuf.updateBitmap()
        fgBufferCleared = false
        drawImage(
            image = img,
            dstSize = IntSize(dstStageW, dstStageH),
            filterQuality = androidx.compose.ui.graphics.FilterQuality.None,
        )
        foregroundPixelPassDrawsLastFrame += 1
    }

    private data class ConvergenceEmitterSpec(
        val emitterKey: String,
        val origin: Offset,
        val primaryColor: Color,
        val secondaryColor: Color,
        val particleShape: VfxParticleShape,
        val motifStyle: String,
    )

    private fun resolveConvergenceEmitterSpecs(
        inst: ActiveVfxInstance,
        defaultOrigin: Offset,
        primaryTarget: Offset,
        primary: Color,
        secondary: Color,
        resolvedIdentity: com.example.combat.vfx.pixel.ResolvedVfxVisualIdentity,
        baseUnitRatio: Float,
        casterScale: Float,
        stageSize: Size = Size(640f, 360f),
        metrics: VfxStageMetrics = VfxStageMetrics(),
        resolveAnchor: (String) -> Offset?,
    ): List<ConvergenceEmitterSpec> {
        val safeLeft = metrics.safeHorizontalPx.coerceIn(0f, stageSize.width * 0.45f)
        val safeRight = (stageSize.width - safeLeft).coerceAtLeast(safeLeft)
        val safeTop = metrics.safeTopPx.coerceIn(0f, stageSize.height * 0.45f)
        val safeBottom = (stageSize.height - metrics.safeBottomPx.coerceIn(0f, stageSize.height * 0.45f)).coerceAtLeast(safeTop)
        fun clampStageOrigin(raw: Offset): Offset = Offset(
            x = raw.x.coerceIn(safeLeft, safeRight),
            y = raw.y.coerceIn(safeTop, safeBottom),
        )

        val dirSign = if (primaryTarget.x >= defaultOrigin.x) 1f else -1f
        val weaponTipDelta = Offset(
            x = dirSign * 22f * baseUnitRatio * casterScale,
            y = -4f * baseUnitRatio * casterScale,
        )
        val hasExplicitColorOverride =
            inst.identity.primaryColor != inst.spec.defaultPrimaryColor ||
                inst.identity.secondaryColor != inst.spec.defaultSecondaryColor
        val fallbackPalette: List<Pair<Color, Color>> = listOf(
            Pair(primary, secondary),
            Pair(secondary, VfxPaletteTokens.MorphinCrestGold),
            Pair(VfxPaletteTokens.ShieldCyan, primary),
            Pair(VfxPaletteTokens.MorphinCrestGold, secondary),
            Pair(Color(0xFFF472B6), Color.White),
        )

        // 1. Explicit originAnchors on ActiveVfxInstance
        if (inst.originAnchors.isNotEmpty()) {
            return inst.originAnchors.mapIndexed { idx, anchor ->
                val unitId = inst.participatingUnitIds.getOrNull(idx)
                val ranger = unitId?.let { com.example.model.GameCatalog.getRanger(it) }
                val pair: Pair<Color, Color> = when {
                    hasExplicitColorOverride -> Pair(primary, secondary)
                    ranger != null -> Pair(ranger.color, ranger.visorColor)
                    else -> fallbackPalette[idx % fallbackPalette.size]
                }
                ConvergenceEmitterSpec(
                    emitterKey = unitId ?: "origin_$idx",
                    origin = clampStageOrigin(anchor),
                    primaryColor = pair.first,
                    secondaryColor = pair.second,
                    particleShape = resolvedIdentity.particleShape,
                    motifStyle = resolvedIdentity.motifStyle,
                )
            }
        }

        // 2. Participating unit IDs resolved through live combat stage anchors
        if (inst.participatingUnitIds.isNotEmpty()) {
            val resolvedFromUnits = inst.participatingUnitIds.mapIndexedNotNull { idx, unitId ->
                val rawAnchor = resolveAnchor(unitId) ?: return@mapIndexedNotNull null
                val ranger = com.example.model.GameCatalog.getRanger(unitId)
                val pair: Pair<Color, Color> = when {
                    hasExplicitColorOverride -> Pair(primary, secondary)
                    ranger != null -> Pair(ranger.color, ranger.visorColor)
                    else -> fallbackPalette[idx % fallbackPalette.size]
                }
                ConvergenceEmitterSpec(
                    emitterKey = unitId,
                    origin = clampStageOrigin(rawAnchor + weaponTipDelta),
                    primaryColor = pair.first,
                    secondaryColor = pair.second,
                    particleShape = resolvedIdentity.particleShape,
                    motifStyle = resolvedIdentity.motifStyle,
                )
            }
            if (resolvedFromUnits.isNotEmpty()) {
                return resolvedFromUnits
            }
        }

        // 3. Fallback when no explicit anchors or live unit anchors resolved:
        // Only synthesize a 3-emitter assembly when a combo or combined-weapon definition establishes multi-emitter behavior.
        // Ordinary single-origin events preserve a single clamped defaultOrigin emitter.
        val clampedDefaultOrigin = clampStageOrigin(defaultOrigin)
        val hasMultiEmitterAssemblyDefinition =
            inst.identity.comboStyle != null ||
                inst.spec.weaponFamily == VfxWeaponFamily.COMBINED_WEAPON ||
                inst.identity.weaponFamily == VfxWeaponFamily.COMBINED_WEAPON
        if (!hasMultiEmitterAssemblyDefinition || inst.participatingUnitIds.size == 1) {
            return listOf(
                ConvergenceEmitterSpec(
                    emitterKey = inst.participatingUnitIds.firstOrNull() ?: inst.attackerId.ifBlank { "default_origin" },
                    origin = clampedDefaultOrigin,
                    primaryColor = primary,
                    secondaryColor = secondary,
                    particleShape = resolvedIdentity.particleShape,
                    motifStyle = resolvedIdentity.motifStyle,
                ),
            )
        }

        val dx = primaryTarget.x - clampedDefaultOrigin.x
        val dy = primaryTarget.y - clampedDefaultOrigin.y
        val len = kotlin.math.hypot(dx, dy).coerceAtLeast(1f)
        val nx = -dy / len
        val ny = dx / len
        val spread = 18f * baseUnitRatio * casterScale
        val triadOffsets = listOf(-spread, 0f, spread)
        return triadOffsets.mapIndexed { idx, lateral ->
            val pair: Pair<Color, Color> = if (hasExplicitColorOverride) {
                Pair(primary, secondary)
            } else {
                fallbackPalette[idx % fallbackPalette.size]
            }
            ConvergenceEmitterSpec(
                emitterKey = "${inst.attackerId}_triad_$idx",
                origin = clampStageOrigin(Offset(clampedDefaultOrigin.x + nx * lateral, clampedDefaultOrigin.y + ny * lateral)),
                primaryColor = pair.first,
                secondaryColor = pair.second,
                particleShape = resolvedIdentity.particleShape,
                motifStyle = resolvedIdentity.motifStyle,
            )
        }
    }

    internal fun advancePersistentPilotKeyOnceForFrame(
        compositeKey: String,
        progress: Float,
        origin: Offset,
        target: Offset,
        scale: Float,
        origins: List<Offset> = listOf(origin),
        targets: List<Offset> = listOf(target),
        hitCount: Int? = null,
        convergencePoint: Offset? = null,
    ): Boolean {
        val fx = persistentPilotInstances[compositeKey] ?: return false
        if (!frameUpdatedKeys.add(compositeKey)) {
            return false
        }
        when (fx) {
            is com.example.combat.vfx.pixel.PixelWeaponSlashEffectInstance -> {
                fx.updateAnchors(origin, target, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelWeaponTrailEffectInstance -> {
                fx.updateAnchors(origin, target, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelSpearThrustEffectInstance -> {
                fx.updateAnchors(origin, target, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelPhysicalImpactEffectInstance -> {
                fx.center = target
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelEnergyBlastEffectInstance -> {
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelBlasterMuzzleFlashEffectInstance -> {
                fx.updateAnchors(origin, target, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelBlasterBarrageEffectInstance -> {
                if (hitCount != null) {
                    fx.hitCount = hitCount
                }
                if (origins.size > 1 || targets.size > 1) {
                    fx.updateMultiAnchors(origins, targets, scale)
                } else {
                    fx.updateAnchors(origin, target, scale)
                }
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelBowVolleyEffectInstance -> {
                if (hitCount != null) {
                    fx.boltCount = hitCount
                }
                fx.updateAnchors(
                    newOrigins = origins.ifEmpty { listOf(origin) },
                    newTargets = targets.ifEmpty { listOf(target) },
                    newScale = scale,
                )
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelEnergyBeamEffectInstance -> {
                if (origins.size > 1) {
                    fx.updateMultiOrigins(origins, target, scale, convergencePoint ?: fx.convergencePoint)
                } else {
                    fx.updateAnchors(origin, target, scale, convergencePoint ?: fx.convergencePoint)
                }
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelWeaponChargingEffectInstance -> {
                fx.updateAnchors(origin, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelWeaponSummonFlashEffectInstance -> {
                fx.updateAnchors(origin, target, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelElementalBurstEffectInstance -> {
                fx.updateAnchors(origin, target, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelEnergySurgeEffectInstance -> {
                fx.updateAnchors(origin, targets.ifEmpty { listOf(target) }, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelSupportEffectInstance -> {
                fx.updateTargets(targets.ifEmpty { listOf(target) }, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelStatusGlyphEffectInstance -> {
                fx.updateAnchor(target, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelDefensiveShieldEffectInstance -> {
                fx.updateAnchor(target, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelTransformationPillarEffectInstance -> {
                fx.updateAnchors(origin, targets.firstOrNull() ?: origin, target.y, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelUltimateFinisherEffectInstance -> {
                fx.updateAnchors(origin, targets.ifEmpty { listOf(target) }, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelBattlefieldResidueEffectInstance -> {
                fx.updateAnchors(origin, targets.ifEmpty { listOf(target) }, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelFinishingEffectInstance -> {
                fx.updateAnchors(origin, targets.ifEmpty { listOf(target) }, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelEnemyFactionEffectInstance -> {
                fx.updateAnchors(origin, targets.ifEmpty { listOf(target) }, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelBossPhaseEffectInstance -> {
                fx.updateAnchors(origin, targets.ifEmpty { listOf(target) }, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelKingMondoEarSparksEffectInstance -> {
                val headOffset = Offset(origin.x, origin.y - (if (fx.isGiant) 36f else 22f) * scale)
                fx.updateAnchor(headOffset, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelZordMechanicalEffectInstance -> {
                fx.updateAnchors(origin, targets.ifEmpty { listOf(target) }, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelZordSummonBeaconEffectInstance -> {
                fx.updateAnchors(origin, targets.firstOrNull() ?: origin, target.y, scale)
                fx.setProgress(progress)
            }
            is com.example.combat.vfx.pixel.PixelMegazordEffectInstance -> {
                fx.updateAnchors(origin, targets.ifEmpty { listOf(target) }, scale)
                fx.setProgress(progress)
            }
        }
        return true
    }

    internal fun DrawScope.renderPersistentBlasterMuzzlePass(
        inst: ActiveVfxInstance,
        origin: Offset,
        target: Offset,
        primary: Color,
        secondary: Color,
        progress: Float,
        scale: Float,
        motifStyle: String = "global_default",
        fallback: () -> Unit = {},
    ) {
        try {
            require(scale.isFinite() && scale > 0f && progress.isFinite()) {
                "Invalid muzzle transform parameters: scale=$scale, progress=$progress"
            }
            val w = (size.width.toInt() / activeVfxDownsample).coerceAtLeast(64)
            val h = (size.height.toInt() / activeVfxDownsample).coerceAtLeast(64)
            val orch = getPilotOrchestrator(w, h)
            val compositeKey = buildPilotInstanceKey(
                instanceId = inst.instanceId,
                role = "BLASTER_MUZZLE",
                targetKey = "emitter_${inst.attackerId}",
            )
            val primArg = android.graphics.Color.argb((primary.alpha * 255).toInt(), (primary.red * 255).toInt(), (primary.green * 255).toInt(), (primary.blue * 255).toInt())
            val secArg = android.graphics.Color.argb((secondary.alpha * 255).toInt(), (secondary.red * 255).toInt(), (secondary.green * 255).toInt(), (secondary.blue * 255).toInt())

            val fx = persistentPilotInstances.getOrPut(compositeKey) {
                val created = com.example.combat.vfx.pixel.PixelBlasterMuzzleFlashEffectInstance(
                    id = "persist_blaster_muzzle_$compositeKey",
                    origin = origin,
                    pattern = inst.spec.pattern,
                    primaryColor = primArg,
                    secondaryColor = secArg,
                    totalDuration = inst.durationMs / 1000f,
                    scale = scale,
                    weaponStyle = inst.identity.weaponStyle,
                    energyMotif = inst.identity.energyMotif,
                    gridPowerStyle = inst.identity.gridPowerStyle,
                    target = target,
                    motifStyle = motifStyle,
                )
                orch.addEffect(created)
                created
            }
            if (fx is com.example.combat.vfx.pixel.PixelBlasterMuzzleFlashEffectInstance) {
                fx.motifStyle = motifStyle
            }
            orch.addEffect(fx)
            advancePersistentPilotKeyOnceForFrame(
                compositeKey = compositeKey,
                progress = progress,
                origin = origin,
                target = target,
                scale = scale,
            )
        } catch (e: Exception) {
            runCatching {
                android.util.Log.w(
                    "HdPixelVfxCanvasRenderer",
                    "Blaster muzzle PixelVfxEngine pass failed for ${inst.spec.id}; invoking Canvas fallback",
                    e,
                )
            }
            fallback()
        }
    }

    private fun DrawScope.renderPersistentConvergenceBeamOrFallback(
        inst: ActiveVfxInstance,
        emitterOrigin: Offset,
        target: Offset,
        primary: Color,
        secondary: Color,
        progress: Float,
        compositeKey: String,
        scale: Float,
        emitterIndex: Int,
        emitterCount: Int,
        convergenceMode: com.example.combat.vfx.pixel.BeamConvergenceMode,
        convergencePoint: Offset,
        particleShape: VfxParticleShape,
        motifStyle: String,
        fallback: () -> Unit,
    ) {
        try {
            val w = (size.width.toInt() / activeVfxDownsample).coerceAtLeast(64)
            val h = (size.height.toInt() / activeVfxDownsample).coerceAtLeast(64)
            val orch = getPilotOrchestrator(w, h)
            val primArg = android.graphics.Color.argb((primary.alpha * 255).toInt(), (primary.red * 255).toInt(), (primary.green * 255).toInt(), (primary.blue * 255).toInt())
            val secArg = android.graphics.Color.argb((secondary.alpha * 255).toInt(), (secondary.red * 255).toInt(), (secondary.green * 255).toInt(), (secondary.blue * 255).toInt())

            val fx = persistentPilotInstances.getOrPut(compositeKey) {
                val created = com.example.combat.vfx.pixel.PixelEnergyBeamEffectInstance(
                    id = "persist_convergence_beam_$compositeKey",
                    origin = emitterOrigin,
                    target = target,
                    pattern = VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE,
                    primaryColor = primArg,
                    secondaryColor = secArg,
                    totalDuration = inst.durationMs / 1000f,
                    scale = scale,
                    emitterIndex = emitterIndex,
                    emitterCount = emitterCount,
                    convergenceMode = convergenceMode,
                    convergencePoint = convergencePoint,
                    particleShape = particleShape,
                    motifStyle = motifStyle,
                    comboStyle = inst.identity.comboStyle,
                )
                orch.addEffect(created)
                created
            }
            orch.addEffect(fx)
            advancePersistentPilotKeyOnceForFrame(
                compositeKey = compositeKey,
                progress = progress,
                origin = emitterOrigin,
                target = target,
                scale = scale,
                convergencePoint = convergencePoint,
            )
        } catch (e: Exception) {
            fallback()
        }
    }

    private fun DrawScope.renderPersistentPilotEffectOrFallback(
        inst: ActiveVfxInstance,
        origin: Offset,
        target: Offset,
        primary: Color,
        secondary: Color,
        progress: Float,
        targets: List<Offset> = listOf(target),
        compositeKey: String = buildPilotInstanceKey(inst.instanceId, inst.spec.pattern.name, "default"),
        scale: Float = 1.0f,
        resolvedIdentity: com.example.combat.vfx.pixel.ResolvedVfxVisualIdentity? = null,
        fallback: () -> Unit
    ) {
        try {
            val w = (size.width.toInt() / activeVfxDownsample).coerceAtLeast(64)
            val h = (size.height.toInt() / activeVfxDownsample).coerceAtLeast(64)
            val orch = getPilotOrchestrator(w, h)
            val identity = resolvedIdentity ?: com.example.combat.vfx.pixel.VfxVisualIdentityResolver.resolve(inst.identity)

            val fx = persistentPilotInstances.getOrPut(compositeKey) {
                val pattern = inst.spec.pattern
                val primArg = android.graphics.Color.argb((primary.alpha * 255).toInt(), (primary.red * 255).toInt(), (primary.green * 255).toInt(), (primary.blue * 255).toInt())
                val secArg = android.graphics.Color.argb((secondary.alpha * 255).toInt(), (secondary.red * 255).toInt(), (secondary.green * 255).toInt(), (secondary.blue * 255).toInt())

                val created: com.example.combat.vfx.pixel.PixelVfxEffectInstance = when (pattern) {
                    VfxRenderPattern.MELEE_IMPACT_BURST -> {
                        com.example.combat.vfx.pixel.PixelPhysicalImpactEffectInstance(
                            id = "persist_impact_$compositeKey",
                            center = target,
                            pattern = pattern,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            totalDuration = inst.durationMs / 1000f
                        )
                    }
                    VfxRenderPattern.ENERGY_BLAST_BOLT -> {
                        com.example.combat.vfx.pixel.PixelEnergyBlastEffectInstance(
                            id = "persist_energy_bolt_$compositeKey",
                            origins = listOf(origin),
                            targets = targets.ifEmpty { listOf(target) },
                            pattern = pattern,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            totalDuration = inst.durationMs / 1000f,
                            isSequential = targets.size > 1,
                            staggerDelay = 0.12f,
                            isCentralizedAoe = inst.isTeamScope || targets.size > 2
                        )
                    }
                    VfxRenderPattern.BLASTER_BARRAGE -> {
                        com.example.combat.vfx.pixel.PixelBlasterBarrageEffectInstance(
                            id = "persist_blaster_barrage_$compositeKey",
                            origin = origin,
                            target = target,
                            pattern = pattern,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            totalDuration = inst.durationMs / 1000f,
                            hitCount = inst.hitCount,
                            scale = scale,
                            weaponStyle = inst.identity.weaponStyle,
                            energyMotif = inst.identity.energyMotif,
                            gridPowerStyle = inst.identity.gridPowerStyle,
                            particleShape = identity.particleShape,
                            motifStyle = identity.motifStyle,
                            origins = listOf(origin),
                            targets = targets.ifEmpty { listOf(target) },
                        )
                    }
                    VfxRenderPattern.BOW_ENERGY_VOLLEY -> {
                        com.example.combat.vfx.pixel.PixelBowVolleyEffectInstance(
                            id = "persist_bow_volley_$compositeKey",
                            origins = listOf(origin),
                            targets = targets.ifEmpty { listOf(target) },
                            pattern = pattern,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            totalDuration = inst.durationMs / 1000f,
                            boltCount = inst.hitCount,
                            scale = scale,
                            particleShape = identity.particleShape,
                            motifStyle = identity.motifStyle,
                            weaponStyle = inst.identity.weaponStyle,
                        )
                    }
                    VfxRenderPattern.ENERGY_BEAM_CANNON,
                    VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE,
                    -> {
                        com.example.combat.vfx.pixel.PixelEnergyBeamEffectInstance(
                            id = "persist_energy_beam_$compositeKey",
                            origin = origin,
                            target = target,
                            pattern = pattern,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            totalDuration = inst.durationMs / 1000f,
                            scale = scale,
                            particleShape = identity.particleShape,
                            motifStyle = identity.motifStyle,
                            comboStyle = inst.identity.comboStyle,
                        )
                    }
                    VfxRenderPattern.WEAPON_ATTACHED_TRAIL -> {
                        com.example.combat.vfx.pixel.PixelWeaponTrailEffectInstance(
                            id = "persist_weapon_trail_$compositeKey",
                            weaponAnchor = origin,
                            targetAnchor = target,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            totalDuration = inst.durationMs / 1000f,
                            scale = scale,
                            weaponFamily = inst.identity.weaponFamily,
                            weaponStyle = inst.identity.weaponStyle,
                            particleShape = identity.particleShape,
                            motifStyle = identity.motifStyle,
                        )
                    }
                    VfxRenderPattern.SPEAR_PIERCE_THRUST -> {
                        com.example.combat.vfx.pixel.PixelSpearThrustEffectInstance(
                            id = "persist_spear_thrust_$compositeKey",
                            origin = origin,
                            target = target,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            totalDuration = inst.durationMs / 1000f,
                            scale = scale,
                            particleShape = identity.particleShape,
                            motifStyle = identity.motifStyle,
                            weaponStyle = inst.identity.weaponStyle,
                        )
                    }
                    VfxRenderPattern.WEAPON_SUMMON_FLASH -> {
                        com.example.combat.vfx.pixel.PixelWeaponSummonFlashEffectInstance(
                            id = "persist_weapon_summon_flash_$compositeKey",
                            weaponTip = origin,
                            facingTarget = target,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            totalDuration = inst.durationMs / 1000f,
                            scale = scale,
                            weaponStyle = inst.identity.weaponStyle,
                            weaponFamily = inst.identity.weaponFamily,
                            particleShape = identity.particleShape,
                            motifStyle = identity.motifStyle,
                            equippedAlternateWeaponId = inst.identity.equippedAlternateWeaponId,
                        )
                    }
                    VfxRenderPattern.ELEMENTAL_SIGNATURE_BURST -> {
                        val elem = inst.spec.element.takeIf { it != VfxElementType.NONE } ?: inst.identity.element
                        com.example.combat.vfx.pixel.PixelElementalBurstEffectInstance(
                            id = "persist_elemental_$compositeKey",
                            origin = origin,
                            target = target,
                            element = elem,
                            scale = scale,
                            totalDuration = inst.durationMs / 1000f,
                            motifStyle = identity.motifStyle,
                        )
                    }
                    VfxRenderPattern.GRID_POWER_SURGE,
                    VfxRenderPattern.ENERGY_WAVE_SWEEP,
                    VfxRenderPattern.ENERGY_SPHERE_DETONATION,
                    -> {
                        com.example.combat.vfx.pixel.PixelEnergySurgeEffectInstance(
                            id = "persist_energy_surge_$compositeKey",
                            origin = origin,
                            targets = targets.ifEmpty { listOf(target) },
                            pattern = pattern,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            scale = scale,
                            totalDuration = inst.durationMs / 1000f,
                        )
                    }
                    VfxRenderPattern.HEAL_SINGLE_BEACON,
                    VfxRenderPattern.HEAL_TEAM_SANCTUARY,
                    VfxRenderPattern.ENERGY_RESTORE_RING,
                    VfxRenderPattern.CLEANSE_PURIFICATION,
                    -> {
                        com.example.combat.vfx.pixel.PixelSupportEffectInstance(
                            id = "persist_support_$compositeKey",
                            targets = targets.ifEmpty { listOf(target) },
                            pattern = pattern,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            scale = scale,
                            totalDuration = inst.durationMs / 1000f,
                        )
                    }
                    VfxRenderPattern.STATUS_GEOMETRIC_GLYPH -> {
                        com.example.combat.vfx.pixel.PixelStatusGlyphEffectInstance(
                            id = "persist_status_glyph_$compositeKey",
                            center = target,
                            glyph = inst.spec.statusGlyph ?: VfxStatusGlyph.UPWARD_CHEVRONS,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            scale = scale,
                            totalDuration = inst.durationMs / 1000f,
                        )
                    }
                    VfxRenderPattern.DEFENSE_HEX_SHIELD,
                    VfxRenderPattern.SHIELD_IMPACT_RIPPLE,
                    VfxRenderPattern.SHIELD_SHATTER_BURST,
                    -> {
                        com.example.combat.vfx.pixel.PixelDefensiveShieldEffectInstance(
                            id = "persist_shield_$compositeKey",
                            target = target,
                            pattern = pattern,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            scale = scale,
                            totalDuration = inst.durationMs / 1000f,
                        )
                    }
                    VfxRenderPattern.POWER_ACTIVATION_PILLAR -> {
                        com.example.combat.vfx.pixel.PixelTransformationPillarEffectInstance(
                            id = "persist_fg_pillar_$compositeKey",
                            footCenter = origin,
                            targetCenter = targets.firstOrNull() ?: origin,
                            topClampY = target.y,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            scale = scale,
                            isBackgroundPass = false,
                            totalDuration = inst.durationMs / 1000f,
                            motifStyle = identity.motifStyle,
                        )
                    }
                    VfxRenderPattern.ULTIMATE_FINISHER_NOVA -> {
                        val ultStyle = inst.identity.ultimateStyle ?: resolveUltimateStyleFromSpecId(inst.spec.id)
                        com.example.combat.vfx.pixel.PixelUltimateFinisherEffectInstance(
                            id = "persist_ultimate_$compositeKey",
                            origin = origin,
                            targets = targets.ifEmpty { listOf(target) },
                            style = ultStyle,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            scale = scale,
                            totalDuration = inst.durationMs / 1000f,
                            motifStyle = identity.motifStyle,
                        )
                    }
                    VfxRenderPattern.TARGET_DEFEAT_DISSOLVE,
                    VfxRenderPattern.VICTORY_CELEBRATION_BURST,
                    -> {
                        com.example.combat.vfx.pixel.PixelFinishingEffectInstance(
                            id = "persist_finishing_$compositeKey",
                            origin = origin,
                            targets = targets.ifEmpty { listOf(target) },
                            isVictory = pattern == VfxRenderPattern.VICTORY_CELEBRATION_BURST,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            scale = scale,
                            totalDuration = inst.durationMs / 1000f,
                        )
                    }
                    VfxRenderPattern.BLUNT_CRUSH_WAVE,
                    VfxRenderPattern.BATTLEFIELD_SMOKE_EMBERS,
                    VfxRenderPattern.BATTLEFIELD_CRACK_RESIDUE,
                    -> {
                        com.example.combat.vfx.pixel.PixelBattlefieldResidueEffectInstance(
                            id = "persist_residue_$compositeKey",
                            origin = origin,
                            targets = targets.ifEmpty { listOf(target) },
                            pattern = pattern,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            scale = scale,
                            isBackgroundPass = false,
                            totalDuration = inst.durationMs / 1000f,
                        )
                    }
                    VfxRenderPattern.GROUND_DUST_SLAM -> {
                        if (inst.spec.category == VfxCategory.VFX_11_ZORD_COMBAT) {
                            com.example.combat.vfx.pixel.PixelZordMechanicalEffectInstance(
                                id = "persist_zord_slam_$compositeKey",
                                origin = origin,
                                targets = targets.ifEmpty { listOf(target) },
                                pattern = pattern,
                                primaryColor = primArg,
                                secondaryColor = secArg,
                                scale = scale,
                                isBackgroundPass = false,
                                totalDuration = inst.durationMs / 1000f,
                                particleShape = identity.particleShape,
                                motifStyle = identity.motifStyle,
                            )
                        } else {
                            com.example.combat.vfx.pixel.PixelBattlefieldResidueEffectInstance(
                                id = "persist_residue_$compositeKey",
                                origin = origin,
                                targets = targets.ifEmpty { listOf(target) },
                                pattern = pattern,
                                primaryColor = primArg,
                                secondaryColor = secArg,
                                scale = scale,
                                isBackgroundPass = false,
                                totalDuration = inst.durationMs / 1000f,
                            )
                        }
                    }
                    VfxRenderPattern.ZORD_MECHANICAL_CANNON,
                    VfxRenderPattern.ZORD_MISSILE_SALVO,
                    VfxRenderPattern.ZORD_COMPONENT_BREAK_SPARKS,
                    -> {
                        com.example.combat.vfx.pixel.PixelZordMechanicalEffectInstance(
                            id = "persist_zord_fx_$compositeKey",
                            origin = origin,
                            targets = targets.ifEmpty { listOf(target) },
                            pattern = pattern,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            scale = scale,
                            isBackgroundPass = false,
                            totalDuration = inst.durationMs / 1000f,
                            particleShape = identity.particleShape,
                            motifStyle = identity.motifStyle,
                        )
                    }
                    VfxRenderPattern.ZORD_SUMMON_BEACON -> {
                        com.example.combat.vfx.pixel.PixelZordSummonBeaconEffectInstance(
                            id = "persist_fg_zord_beacon_$compositeKey",
                            footCenter = origin,
                            targetCenter = targets.firstOrNull() ?: origin,
                            topClampY = target.y,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            scale = scale,
                            isBackgroundPass = false,
                            totalDuration = inst.durationMs / 1000f,
                            motifStyle = identity.motifStyle,
                        )
                    }
                    VfxRenderPattern.MEGAZORD_COLOSSAL_SLASH,
                    VfxRenderPattern.MEGAZORD_FINISHER_BEAM,
                    -> {
                        com.example.combat.vfx.pixel.PixelMegazordEffectInstance(
                            id = "persist_megazord_$compositeKey",
                            origin = origin,
                            targets = targets.ifEmpty { listOf(target) },
                            pattern = pattern,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            scale = scale,
                            totalDuration = inst.durationMs / 1000f,
                            zordOrMegazordId = inst.identity.zordOrMegazordId ?: inst.spec.zordOrMegazordId,
                            particleShape = identity.particleShape,
                            motifStyle = identity.motifStyle,
                        )
                    }
                    VfxRenderPattern.ENEMY_DARK_STRIKE,
                    VfxRenderPattern.ENEMY_FACTION_BEAM,
                    -> {
                        com.example.combat.vfx.pixel.PixelEnemyFactionEffectInstance(
                            id = "persist_enemy_$compositeKey",
                            origin = origin,
                            targets = targets.ifEmpty { listOf(target) },
                            pattern = pattern,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            enemyFaction = inst.identity.enemyFaction ?: inst.spec.enemyFaction ?: com.example.model.EnemyFaction.RITAS_ARMADA,
                            enemyTier = inst.identity.enemyTier ?: com.example.model.EnemyVisualTier.STANDARD,
                            scale = scale,
                            totalDuration = inst.durationMs / 1000f,
                            motifStyle = identity.motifStyle,
                            enemyCodexKey = inst.identity.enemyCodexKey,
                            abilityName = inst.identity.abilityName,
                        )
                    }
                    VfxRenderPattern.BOSS_PHASE_AURA -> {
                        if (inst.spec.id == "vfx_king_mondo_ear_sparks") {
                            val isGiantMondo = inst.attackerId.contains("giant", ignoreCase = true) || scale >= 1.45f
                            val headOffset = Offset(origin.x, origin.y - (if (isGiantMondo) 36f else 22f) * scale)
                            com.example.combat.vfx.pixel.PixelKingMondoEarSparksEffectInstance(
                                id = "persist_fg_mondo_sparks_$compositeKey",
                                headCenter = headOffset,
                                scale = scale,
                                isGiant = isGiantMondo,
                                primaryColor = primArg,
                                secondaryColor = secArg,
                                totalDuration = (inst.durationMs / 1000f).coerceAtLeast(0.45f),
                            )
                        } else {
                            com.example.combat.vfx.pixel.PixelBossPhaseEffectInstance(
                                id = "persist_fg_boss_phase_$compositeKey",
                                origin = origin,
                                targets = targets.ifEmpty { listOf(target) },
                                primaryColor = primArg,
                                secondaryColor = secArg,
                                enemyFaction = inst.identity.enemyFaction ?: inst.spec.enemyFaction ?: com.example.model.EnemyFaction.ZEDDS_EMPIRE,
                                scale = scale,
                                isBackgroundPass = false,
                                totalDuration = inst.durationMs / 1000f,
                                motifStyle = identity.motifStyle,
                                enemyCodexKey = inst.identity.enemyCodexKey,
                                abilityName = inst.identity.abilityName,
                            )
                        }
                    }
                    else -> {
                        com.example.combat.vfx.pixel.PixelWeaponSlashEffectInstance(
                            id = "persist_slash_$compositeKey",
                            origin = origin,
                            target = target,
                            pattern = pattern,
                            primaryColor = primArg,
                            secondaryColor = secArg,
                            totalDuration = inst.durationMs / 1000f,
                            scale = scale,
                            particleShape = identity.particleShape,
                            motifStyle = identity.motifStyle,
                            weaponStyle = inst.identity.weaponStyle,
                            hitCount = inst.hitCount,
                        )
                    }
                }
                orch.addEffect(created)
                created
            }
            orch.addEffect(fx)
            advancePersistentPilotKeyOnceForFrame(
                compositeKey = compositeKey,
                progress = progress,
                origin = origin,
                target = target,
                scale = scale,
                origins = listOf(origin),
                targets = targets.ifEmpty { listOf(target) },
                hitCount = inst.hitCount,
            )
        } catch (e: Exception) {
            fallback()
        }
    }

    private fun DrawScope.renderPersistentParticleBurstOrFallback(
        inst: ActiveVfxInstance,
        anchor: Offset,
        primary: Color,
        secondary: Color,
        particleCount: Int,
        spreadPx: Float,
        pxScale: Float,
        progress: Float,
        fallback: () -> Unit,
    ) {
        try {
            val w = (size.width.toInt() / activeVfxDownsample).coerceAtLeast(64)
            val h = (size.height.toInt() / activeVfxDownsample).coerceAtLeast(64)
            val orch = getPilotOrchestrator(w, h)
            val compositeKey = buildPilotInstanceKey(
                instanceId = inst.instanceId,
                role = "PARTICLE_POOL",
                targetKey = "burst_${inst.attackerId}",
            )
            val primArg = android.graphics.Color.argb((primary.alpha * 255).toInt(), (primary.red * 255).toInt(), (primary.green * 255).toInt(), (primary.blue * 255).toInt())
            val secArg = android.graphics.Color.argb((secondary.alpha * 255).toInt(), (secondary.red * 255).toInt(), (secondary.green * 255).toInt(), (secondary.blue * 255).toInt())

            val fx = persistentPilotInstances.getOrPut(compositeKey) {
                val created = com.example.combat.vfx.pixel.PixelVfxParticleEmitterEffectInstance(
                    id = "persist_particles_$compositeKey",
                    anchor = anchor,
                    primaryColor = primArg,
                    secondaryColor = secArg,
                    count = particleCount,
                    shape = inst.spec.particleConfig.shape,
                    spreadPx = spreadPx,
                    riseBias = inst.spec.particleConfig.riseBias,
                    pixelSizeScale = pxScale,
                    seed = inst.instanceId.toInt(),
                    activationStartFraction = inst.spec.timing.executionEnd * 0.7f,
                    totalDuration = inst.durationMs / 1000f,
                    includeSmokeAftermath = inst.spec.particleConfig.includeSmokeAftermath,
                )
                orch.addEffect(created)
                created
            }
            orch.addEffect(fx)
            if (frameUpdatedKeys.add(compositeKey) && fx is com.example.combat.vfx.pixel.PixelVfxParticleEmitterEffectInstance) {
                fx.updateState(
                    newAnchor = anchor,
                    newPrimary = primArg,
                    newSecondary = secArg,
                    newCount = particleCount,
                    newSpreadPx = spreadPx,
                    newPixelSizeScale = pxScale,
                    progress = progress,
                )
            }
        } catch (_: Exception) {
            fallback()
        }
    }

    private fun resolveUltimateStyleFromSpecId(specId: String): com.example.model.UltimateCinematicStyle {
        val prefix = "vfx_ult_"
        if (specId.startsWith(prefix)) {
            val raw = specId.removePrefix(prefix).uppercase()
            com.example.model.UltimateCinematicStyle.entries.firstOrNull { it.name == raw }?.let { return it }
        }
        return com.example.model.UltimateCinematicStyle.CRIMSON_SLASH_NOVA
    }

    private fun DrawScope.renderPersistentChargingPass(
        inst: ActiveVfxInstance,
        weaponTip: Offset,
        primary: Color,
        secondary: Color,
        progress: Float,
        scale: Float,
        enableBloom: Boolean = true,
        fallback: () -> Unit,
    ) {
        try {
            val w = (size.width.toInt() / activeVfxDownsample).coerceAtLeast(64)
            val h = (size.height.toInt() / activeVfxDownsample).coerceAtLeast(64)
            val orch = getPilotOrchestrator(w, h)
            val resolved = com.example.combat.vfx.pixel.VfxVisualIdentityResolver.resolve(inst.identity)
            val effectiveScale = scale * resolved.scaleMultiplier

            val chargeKey = buildPilotInstanceKey(
                instanceId = inst.instanceId,
                role = "PREPARATION_CHARGE",
                targetKey = "caster_${inst.attackerId}",
            )
            val primArg = android.graphics.Color.argb((primary.alpha * 255).toInt(), (primary.red * 255).toInt(), (primary.green * 255).toInt(), (primary.blue * 255).toInt())
            val secArg = android.graphics.Color.argb((secondary.alpha * 255).toInt(), (secondary.red * 255).toInt(), (secondary.green * 255).toInt(), (secondary.blue * 255).toInt())

            val fx = persistentPilotInstances.getOrPut(chargeKey) {
                val created = com.example.combat.vfx.pixel.PixelWeaponChargingEffectInstance(
                    id = "persist_charge_$chargeKey",
                    center = weaponTip,
                    primaryColor = primArg,
                    secondaryColor = secArg,
                    totalDuration = inst.durationMs / 1000f,
                    scale = effectiveScale
                )
                orch.addEffect(created)
                created
            }
            orch.addEffect(fx)
            advancePersistentPilotKeyOnceForFrame(
                compositeKey = chargeKey,
                progress = progress,
                origin = weaponTip,
                target = weaponTip,
                scale = effectiveScale,
            )
            if (enableBloom) {
                val radius = (22f * (1f - progress * 0.55f)) * effectiveScale
                val bloomAlpha = (0.35f + progress * 0.6f).coerceIn(0f, 0.95f) * 0.32f
                drawLocalizedBloom(weaponTip, radius * 1.5f, primary, bloomAlpha)
            }
        } catch (e: Exception) {
            runCatching {
                android.util.Log.w(
                    "HdPixelVfxCanvasRenderer",
                    "Preparation charging PixelVfxEngine pass failed for ${inst.spec.id}; invoking Canvas fallback",
                    e,
                )
            }
            fallback()
        }
    }

    private var auraBuffer: com.example.combat.vfx.pixel.PixelVfxBuffer? = null
    private val persistentUnitAuras = mutableMapOf<String, com.example.combat.vfx.pixel.PixelVfxEffectInstance>()

    private fun getAuraBuffer(w: Int, h: Int): com.example.combat.vfx.pixel.PixelVfxBuffer {
        val width = w.coerceAtLeast(64)
        val height = h.coerceAtLeast(64)
        val existing = auraBuffer
        if (existing == null) {
            val created = com.example.combat.vfx.pixel.PixelVfxBuffer(width, height)
            auraBuffer = created
            return created
        }
        if (existing.width != width || existing.height != height) {
            existing.resize(width, height)
        }
        existing.clear(0)
        return existing
    }

    /**
     * Dedicated persistent unit aura rendering pass (PixelVfxEngine).
     * Renders equipped visual auras for Rangers, Zords, and Megazords strictly behind unit sprites.
     * Supports multi-aura concurrency, 1x/2x/4x combat speed scaling, hit-stop pause, and zero-allocation frame caching.
     */
    /**
     * Builds the runtime [VfxIdentityContext] for a [com.example.combat.CombatUnit] and resolves
     * its layered persistent aura identity via [com.example.combat.vfx.pixel.VfxVisualIdentityResolver].
     */
    fun resolvePersistentUnitAuraIdentity(
        unit: com.example.combat.CombatUnit,
        auraId: String,
    ): com.example.combat.vfx.pixel.ResolvedVfxVisualIdentity {
        val isZordLike = unit.isZord || unit.isGiant
        val rangerDef = if (!isZordLike) com.example.model.GameCatalog.getRanger(unit.id) else null
        val animProfile = if (!isZordLike && rangerDef != null) {
            com.example.ui.hd2d.RangerAnimationCatalog.profileFor(unit.id)
        } else {
            null
        }
        val weaponStyle = if (!isZordLike && rangerDef != null) {
            com.example.ui.hd2d.Hd2dSignatureWeaponRegistry.styleForRanger(unit.id)
        } else {
            null
        }
        val identityCtx = VfxIdentityContext(
            unitId = unit.id,
            season = unit.season ?: rangerDef?.season,
            energyMotif = animProfile?.energyMotif,
            weaponStyle = weaponStyle,
            weaponFamily = VfxWeaponFamily.fromWeaponStyle(weaponStyle),
            primaryColor = unit.primaryColor,
            secondaryColor = unit.accentColor,
            isZord = isZordLike,
            isMegazord = unit.isMegazord,
            zordOrMegazordId = when {
                unit.isBlackTigerMegazord -> "zord_black_tiger_megazord"
                isZordLike || unit.isMegazord -> unit.id
                else -> null
            },
        )
        val cosmetic = com.example.model.ProfileCatalog.getCosmetic(auraId)
        return com.example.combat.vfx.pixel.VfxVisualIdentityResolver.resolveForPersistentAura(
            identity = identityCtx,
            auraId = auraId,
            cosmeticPrimary = cosmetic?.accentColor,
            cosmeticSecondary = cosmetic?.secondaryColor,
        )
    }

    /**
     * Dedicated persistent unit aura rendering pass (PixelVfxEngine).
     * Renders equipped visual auras for Rangers, Zords, and Megazords strictly behind unit sprites.
     * Supports multi-aura concurrency, 1x/2x/4x combat speed scaling, hit-stop pause, and zero-allocation frame caching.
     */
    fun DrawScope.drawPersistentUnitAurasPass(
        units: List<com.example.combat.CombatUnit>,
        unitPositions: List<Offset>,
        unitScales: List<Float>,
        speedMultiplier: Int = 1,
        isPaused: Boolean = false,
        dt: Float = 0.016f,
    ) {
        val livingUnitsWithAuras = units.mapIndexedNotNull { idx, unit ->
            if (unit.isAlive && !com.example.model.ProfileCatalog.isDefaultOrEmptyAuraId(unit.equippedAuraId)) {
                val pos = unitPositions.getOrNull(idx) ?: return@mapIndexedNotNull null
                val scale = unitScales.getOrNull(idx) ?: 1.0f
                Triple(unit, pos, scale)
            } else null
        }
        if (livingUnitsWithAuras.isEmpty()) {
            if (persistentUnitAuras.isNotEmpty()) {
                persistentUnitAuras.values.forEach { it.cancel() }
                persistentUnitAuras.clear()
            }
            if (!auraBufferCleared) {
                auraBuffer?.clear(0)
                auraBufferCleared = true
            }
            return
        }

        val stageW = size.width.toInt().coerceAtLeast(64)
        val stageH = size.height.toInt().coerceAtLeast(64)
        val ds = resolveVfxPixelDownsample(stageW, stageH)
        val invDs = 1f / ds
        val vStageW = (stageW / ds).coerceAtLeast(64)
        val vStageH = (stageH / ds).coerceAtLeast(64)
        val buf = getAuraBuffer(vStageW, vStageH)

        val activeEntityIds = livingUnitsWithAuras.map { it.first.id }.toSet()
        persistentUnitAuras.keys.retainAll { it in activeEntityIds }

        val effectiveDt = if (isPaused) 0f else dt * speedMultiplier.coerceIn(1, 4)

        livingUnitsWithAuras.forEach { (unit, pos, scale) ->
            val auraId = unit.equippedAuraId
            val cacheKey = "${unit.id}|${unit.suitFormId}|$auraId"
            val resolvedIdentity = auraIdentityCache.getOrPut(cacheKey) {
                resolvePersistentUnitAuraIdentity(unit, auraId)
            }
            val primColor = resolvedIdentity.primaryColor
            val secColor = resolvedIdentity.secondaryColor
            val effectiveScale = scale * invDs * resolvedIdentity.scaleMultiplier
            val scaledPos = if (ds == 1) pos else pos * invDs
            val primArgb = android.graphics.Color.argb(
                (primColor.alpha * 255).toInt(),
                (primColor.red * 255).toInt(),
                (primColor.green * 255).toInt(),
                (primColor.blue * 255).toInt()
            )
            val secArgb = android.graphics.Color.argb(
                (secColor.alpha * 255).toInt(),
                (secColor.red * 255).toInt(),
                (secColor.green * 255).toInt(),
                (secColor.blue * 255).toInt()
            )

            val isZordLike = unit.isZord || unit.isGiant
            val existing = persistentUnitAuras[unit.id]

            val fx = if (isZordLike) {
                if (existing is com.example.combat.vfx.pixel.PixelPersistentZordAuraEffectInstance && existing.auraId == auraId) {
                    existing.updateTransform(
                        newCenter = scaledPos,
                        newScale = effectiveScale,
                        newPrimary = primArgb,
                        newSecondary = secArgb,
                        newParticleShape = resolvedIdentity.particleShape,
                        newMotifStyle = resolvedIdentity.motifStyle,
                    )
                    existing
                } else {
                    val created = com.example.combat.vfx.pixel.PixelPersistentZordAuraEffectInstance(
                        id = "aura_${unit.id}",
                        entityId = unit.id,
                        center = scaledPos,
                        primaryColor = primArgb,
                        secondaryColor = secArgb,
                        scale = effectiveScale,
                        auraId = auraId,
                        isMegazord = unit.isMegazord,
                        particleShape = resolvedIdentity.particleShape,
                        motifStyle = resolvedIdentity.motifStyle,
                    )
                    persistentUnitAuras[unit.id] = created
                    created
                }
            } else {
                if (existing is com.example.combat.vfx.pixel.PixelPersistentRangerAuraEffectInstance && existing.auraId == auraId) {
                    existing.updateTransform(
                        newCenter = scaledPos,
                        newScale = effectiveScale,
                        newPrimary = primArgb,
                        newSecondary = secArgb,
                        newParticleShape = resolvedIdentity.particleShape,
                        newMotifStyle = resolvedIdentity.motifStyle,
                    )
                    existing
                } else {
                    val created = com.example.combat.vfx.pixel.PixelPersistentRangerAuraEffectInstance(
                        id = "aura_${unit.id}",
                        entityId = unit.id,
                        center = scaledPos,
                        primaryColor = primArgb,
                        secondaryColor = secArgb,
                        scale = effectiveScale,
                        auraId = auraId,
                        particleShape = resolvedIdentity.particleShape,
                        motifStyle = resolvedIdentity.motifStyle,
                    )
                    persistentUnitAuras[unit.id] = created
                    created
                }
            }

            fx.update(effectiveDt)
            fx.render(buf)
        }

        val img = buf.updateBitmap()
        auraBufferCleared = false
        drawImage(
            image = img,
            dstSize = IntSize(stageW, stageH),
            filterQuality = androidx.compose.ui.graphics.FilterQuality.None,
        )
    }

    /**
     * Resolves the canonical [com.example.ui.hd2d.anim.HdRangerAnimState] for a live VFX instance
     * by delegating to [com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerState] with
     * the caster's `rangerId`, `suitFormId`, `vfxKind`, and `abilityName` — ensuring VFX anchor
     * sampling always agrees with live sprite playback.
     */
    internal fun resolveCanonicalRangerAnimStateForVfx(
        inst: ActiveVfxInstance,
    ): com.example.ui.hd2d.anim.HdRangerAnimState {
        val id = inst.identity
        val pattern = inst.spec.pattern
        val abilityName = id.abilityName
            ?.takeIf { it.isNotBlank() }
            ?: inst.spec.associatedEventOrAbility.takeIf { it.isNotBlank() }
            ?: inst.spec.displayName.takeIf { it.isNotBlank() }

        if (pattern == VfxRenderPattern.VICTORY_CELEBRATION_BURST) {
            return com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerState(
                category = com.example.ui.hd2d.RangerAnimCategory.VICTORY,
                pose = com.example.ui.hd2d.Hd2dRangerAnimPose.VICTORY,
                isActing = false,
                isAttacking = false,
                isHit = false,
                inCombat = true,
                vfxKind = id.vfxKind,
                abilityName = abilityName,
                rangerId = id.unitId,
                suitFormId = id.suitFormId,
            )
        }
        if (pattern == VfxRenderPattern.DEFENSE_HEX_SHIELD ||
            pattern == VfxRenderPattern.SHIELD_IMPACT_RIPPLE
        ) {
            return com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerState(
                category = com.example.ui.hd2d.RangerAnimCategory.DEFENSIVE_REACTION,
                pose = com.example.ui.hd2d.Hd2dRangerAnimPose.ATTACK_SUPPORT,
                isActing = false,
                isAttacking = false,
                isHit = false,
                inCombat = true,
                vfxKind = id.vfxKind,
                abilityName = abilityName,
                isBlockingOrParrying = true,
                rangerId = id.unitId,
                suitFormId = id.suitFormId,
            )
        }
        val effectiveVfxKind = when {
            id.vfxKind == com.example.combat.VfxKind.MODE_CHANGE ||
                pattern == VfxRenderPattern.POWER_ACTIVATION_PILLAR -> com.example.combat.VfxKind.MODE_CHANGE
            id.vfxKind == com.example.combat.VfxKind.COMBO ||
                id.comboStyle != null -> com.example.combat.VfxKind.COMBO
            id.vfxKind == com.example.combat.VfxKind.ULTIMATE ||
                pattern == VfxRenderPattern.ULTIMATE_FINISHER_NOVA -> com.example.combat.VfxKind.ULTIMATE
            id.vfxKind != null -> id.vfxKind
            pattern == VfxRenderPattern.ELEMENTAL_SIGNATURE_BURST ||
                pattern == VfxRenderPattern.ENERGY_BLAST_BOLT ||
                pattern == VfxRenderPattern.ENERGY_BEAM_CANNON ||
                pattern == VfxRenderPattern.ENERGY_SPHERE_DETONATION ||
                pattern == VfxRenderPattern.ENERGY_WAVE_SWEEP ||
                pattern == VfxRenderPattern.GRID_POWER_SURGE -> com.example.combat.VfxKind.SPECIAL
            pattern == VfxRenderPattern.SWORD_ARC_SLASH ||
                pattern == VfxRenderPattern.AXE_HEAVY_CLEAVE ||
                pattern == VfxRenderPattern.STAFF_SHOCK_SWING ||
                pattern == VfxRenderPattern.WEAPON_ATTACHED_TRAIL -> com.example.combat.VfxKind.WEAPON_ABILITY
            else -> null
        }
        val category = when (effectiveVfxKind) {
            com.example.combat.VfxKind.WEAPON_ABILITY -> com.example.ui.hd2d.RangerAnimCategory.WEAPON_ATTACK
            com.example.combat.VfxKind.SPECIAL,
            com.example.combat.VfxKind.ULTIMATE,
            com.example.combat.VfxKind.COMBO,
            -> com.example.ui.hd2d.RangerAnimCategory.SIGNATURE_ATTACK
            else -> com.example.ui.hd2d.RangerAnimCategory.BASIC_ATTACK
        }
        val pose = when (effectiveVfxKind) {
            com.example.combat.VfxKind.SPECIAL,
            com.example.combat.VfxKind.GRID_POWER,
            com.example.combat.VfxKind.WEAPON_ABILITY,
            com.example.combat.VfxKind.ULTIMATE,
            com.example.combat.VfxKind.COMBO,
            -> com.example.ui.hd2d.Hd2dRangerAnimPose.ATTACK_SPECIAL
            com.example.combat.VfxKind.PHYSICAL -> com.example.ui.hd2d.Hd2dRangerAnimPose.ATTACK_RANGED
            else -> com.example.ui.hd2d.Hd2dRangerAnimPose.ATTACK_MELEE
        }
        return com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerState(
            category = category,
            pose = pose,
            isActing = true,
            isAttacking = true,
            isHit = false,
            inCombat = true,
            vfxKind = effectiveVfxKind,
            abilityName = abilityName,
            rangerId = id.unitId,
            suitFormId = id.suitFormId,
        )
    }

    /**
     * Resolves the live battlefield VFX emission point (weapon tip, casting hand, or shield guard)
     * directly from the caster's active HD sprite-sheet animation frame ([com.example.ui.hd2d.anim.HdAnimFrameMeta]),
     * using canonical [com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerState] routing and
     * authored `durationMs`-weighted frame sampling via [com.example.ui.hd2d.anim.HdSpriteAnimController.sampleNormalized].
     *
     * Gracefully falls back to the default directional weapon-tip offset for units without an HD package.
     */
    internal fun resolveDynamicAnimationWeaponTip(
        inst: ActiveVfxInstance,
        origin: Offset,
        facingSign: Float,
        casterScale: Float,
        progress: Float,
        metrics: VfxStageMetrics,
        stageWidth: Float,
        stageHeight: Float,
    ): Offset {
        val animState = resolveCanonicalRangerAnimStateForVfx(inst)
        val spritePhase = when (animState) {
            com.example.ui.hd2d.anim.HdRangerAnimState.MODE_TRANSFORM,
            com.example.ui.hd2d.anim.HdRangerAnimState.BLOCK_REACTION,
            com.example.ui.hd2d.anim.HdRangerAnimState.VICTORY,
            -> progress.coerceIn(0f, 0.9999f)
            else -> (progress / 0.78f).coerceIn(0f, 0.9999f)
        }
        val pkg = com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerPackage(
            rangerId = inst.identity.unitId,
            suitFormId = inst.identity.suitFormId,
            equippedAlternateWeaponId = inst.identity.equippedAlternateWeaponId,
        )
        if (pkg != null) {
            val seq = pkg.sequenceFor(animState)
            if (seq.frames.isNotEmpty()) {
                val frameMeta = com.example.ui.hd2d.anim.HdSpriteAnimController
                    .sampleNormalized(seq, spritePhase)
                    .frameMeta
                val cellSpanPx = metrics.baseUnitSpanPx * 0.72f * casterScale
                val dx = facingSign * (frameMeta.vfxAnchorX - pkg.pivot.normalizedX) * cellSpanPx
                val dy = (frameMeta.vfxAnchorY - 0.56f) * cellSpanPx
                return Offset(
                    x = (origin.x + dx).coerceIn(metrics.safeHorizontalPx, (stageWidth - metrics.safeHorizontalPx).coerceAtLeast(metrics.safeHorizontalPx)),
                    y = (origin.y + dy).coerceIn(metrics.safeTopPx, (stageHeight - metrics.safeBottomPx).coerceAtLeast(metrics.safeTopPx)),
                )
            }
        }
        if (!inst.identity.isZord && !inst.identity.isMegazord && inst.identity.enemyFaction == null) {
            val optionBProfile = com.example.ui.hd2d.OptionBChoreographyRenderer.resolveProfile(
                rangerId = inst.identity.unitId,
                suitFormId = inst.identity.suitFormId,
                equippedAlternateWeaponId = inst.identity.equippedAlternateWeaponId,
            )
            val anchorNorm = com.example.ui.hd2d.OptionBChoreographyRenderer.computeVfxAnchorNormalized(
                state = animState,
                phase = spritePhase,
                profile = optionBProfile,
            )
            val cellSpanPx = metrics.baseUnitSpanPx * 0.72f * casterScale
            val dx = facingSign * (anchorNorm.x - 0.50f) * cellSpanPx
            val dy = (anchorNorm.y - 0.56f) * cellSpanPx
            return Offset(
                x = (origin.x + dx).coerceIn(metrics.safeHorizontalPx, (stageWidth - metrics.safeHorizontalPx).coerceAtLeast(metrics.safeHorizontalPx)),
                y = (origin.y + dy).coerceIn(metrics.safeTopPx, (stageHeight - metrics.safeBottomPx).coerceAtLeast(metrics.safeTopPx)),
            )
        }

        val tipOffset = metrics.baseUnitSpanPx * 0.18f * casterScale
        return Offset(
            x = (origin.x + facingSign * tipOffset)
                .coerceIn(metrics.safeHorizontalPx, (stageWidth - metrics.safeHorizontalPx).coerceAtLeast(metrics.safeHorizontalPx)),
            y = (origin.y - metrics.baseUnitSpanPx * 0.06f * casterScale)
                .coerceIn(metrics.safeTopPx, (stageHeight - metrics.safeBottomPx).coerceAtLeast(metrics.safeTopPx)),
        )
    }
}


