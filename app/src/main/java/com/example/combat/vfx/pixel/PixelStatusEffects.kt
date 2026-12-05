package com.example.combat.vfx.pixel

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.combat.CombatUnit
import com.example.combat.vfx.CombatVfxRegistry
import com.example.combat.vfx.VfxParticleShape
import com.example.combat.vfx.VfxStatusGlyph
import com.example.model.StatusEffectType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * VFX 06 — Reactive Status Geometric Glyph Burst ([VfxStatusGlyph]).
 * Ensures every buff/debuff/control status renders a crisp, unmistakable non-color-only
 * geometric silhouette inside PixelVfxEngine across all 20 VfxStatusGlyph variants.
 */
class PixelStatusGlyphEffectInstance(
    override val id: String,
    var center: Offset,
    val glyph: VfxStatusGlyph,
    var primaryColor: Int,
    var secondaryColor: Int,
    var scale: Float = 1.0f,
    val totalDuration: Float = 0.62f,
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.CHARACTER_ATTACHED
    override val priority: Int = 10

    private var elapsed: Float = 0f
    var updateCount: Int = 0
        private set

    override val isDone: Boolean
        get() = elapsed >= totalDuration

    override fun update(dt: Float) {
        updateCount += 1
        elapsed += dt
    }

    fun setProgress(progress: Float) {
        updateCount += 1
        elapsed = progress.coerceIn(0f, 1f) * totalDuration
    }

    fun updateAnchor(newCenter: Offset, newScale: Float = scale) {
        center = newCenter
        scale = newScale
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = if (totalDuration > 0f) (elapsed / totalDuration).coerceIn(0f, 1f) else 1f
        val fade = PixelVfxDrawingPrimitives.recoveryFade(progress)
        if (fade <= 0.02f) return
        val s = scale.coerceIn(0.7f, 2.2f)
        val anchor = Offset(center.x, center.y - (12f + progress * 16f) * s)
        PixelStatusRendererHelper.drawCompactGlyph(
            buffer = buffer,
            center = anchor,
            glyph = glyph,
            px = 2.4f * s,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            phase = progress,
            alpha = fade,
        )
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

internal object PixelStatusRendererHelper {

    fun drawCompactGlyph(
        buffer: PixelVfxBuffer,
        center: Offset,
        glyph: VfxStatusGlyph,
        px: Float,
        primaryColor: Int,
        secondaryColor: Int,
        phase: Float,
        alpha: Float = 1f,
    ) {
        val s = px.coerceIn(1.5f, 5.5f)
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB

        when (glyph) {
            VfxStatusGlyph.UPWARD_CHEVRONS -> {
                // Double upward chevrons (^^)
                for (row in 0..1) {
                    val y = center.y - row * s * 1.8f
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x - s * 2.2f, y + s, center.x, y - s, 3, ink, alpha * 0.78f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x, y - s, center.x + s * 2.2f, y + s, 3, ink, alpha * 0.78f)
                    val c = if (row == 0) primaryColor else secondaryColor
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x - s * 2.2f, y + s, center.x, y - s, 2, c, alpha)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x, y - s, center.x + s * 2.2f, y + s, 2, c, alpha)
                }
            }

            VfxStatusGlyph.SPEED_WINGS -> {
                // Winged upward chevrons
                PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x - s * 3f, center.y - s, center.x - s, center.y + s, 2, secondaryColor, alpha)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x + s, center.y + s, center.x + s * 3f, center.y - s, 2, secondaryColor, alpha)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x - s * 1.6f, center.y, center.x, center.y - s * 1.8f, 2, primaryColor, alpha)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x, center.y - s * 1.8f, center.x + s * 1.6f, center.y, 2, primaryColor, alpha)
            }

            VfxStatusGlyph.BROKEN_ARROW_DOWN -> {
                // Broken downward arrow (WKN)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x, center.y - s * 2f, center.x, center.y + s * 1.6f, 2, primaryColor, alpha)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x - s * 2f, center.y + s * 0.2f, center.x, center.y + s * 2f, 2, secondaryColor, alpha)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x + s * 2f, center.y + s * 0.2f, center.x, center.y + s * 2f, 2, secondaryColor, alpha)
            }

            VfxStatusGlyph.IRON_DIAMOND -> {
                // Solid chamfered diamond armor plate
                PixelVfxDrawingPrimitives.drawPolygon(buffer, center, s * 2.6f, 4, primaryColor, alpha, thicknessPx = 2)
                PixelVfxDrawingPrimitives.outlineBlock(buffer, center.x, center.y, 1, secondaryColor, ink, alpha)
            }

            VfxStatusGlyph.HEX_BARRIER -> {
                PixelVfxDrawingPrimitives.drawPolygon(buffer, center, s * 2.8f, 6, primaryColor, alpha, thicknessPx = 2)
                PixelVfxDrawingPrimitives.outlineBlock(buffer, center.x, center.y, 1, secondaryColor, ink, alpha)
            }

            VfxStatusGlyph.CRACKED_SHIELD -> {
                PixelVfxDrawingPrimitives.drawPolygon(buffer, center, s * 2.8f, 6, primaryColor, alpha, thicknessPx = 2)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x - s * 1.8f, center.y - s * 1.8f, center.x + s * 1.8f, center.y + s * 1.8f, 2, secondaryColor, alpha)
            }

            VfxStatusGlyph.MOTION_ARCS -> {
                for (i in -1..1 step 2) {
                    val ax = center.x + i * s * 1.5f
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, ax, center.y - s * 1.8f, ax + i * s, center.y, 2, primaryColor, alpha)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, ax + i * s, center.y, ax, center.y + s * 1.8f, 2, secondaryColor, alpha)
                }
            }

            VfxStatusGlyph.CRIT_CROSSHAIR -> {
                PixelVfxDrawingPrimitives.drawRing(buffer, center, s * 2.4f, primaryColor, alpha, steps = 16, thicknessPx = 1, outline = true)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x - s * 3f, center.y, center.x + s * 3f, center.y, 1, secondaryColor, alpha)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x, center.y - s * 3f, center.x, center.y + s * 3f, 1, secondaryColor, alpha)
                PixelVfxDrawingPrimitives.blendDot(buffer, center.x, center.y, white, alpha)
            }

            VfxStatusGlyph.FLAME_LICKS -> {
                for (i in -1..1) {
                    val fx = center.x + i * s * 1.4f
                    val fh = s * (if (i == 0) 2.8f else 1.8f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, fx, center.y + s, fx, center.y - fh, 2, if (i == 0) secondaryColor else primaryColor, alpha)
                    PixelVfxDrawingPrimitives.blendDot(buffer, fx, center.y - fh - 1f, white, alpha)
                }
            }

            VfxStatusGlyph.ORBIT_STARS -> {
                for (i in 0..2) {
                    val a = phase * 6.283f + i * 2.094f
                    val sx = center.x + cos(a) * s * 2.8f
                    val sy = center.y + sin(a) * s * 1.2f
                    PixelVfxDrawingPrimitives.outlineBlock(buffer, sx, sy, 1, if (i == 0) white else primaryColor, ink, alpha)
                }
            }

            VfxStatusGlyph.SLEEP_Z_MOTES -> {
                val half = s * 1.4f
                PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x - half, center.y - half, center.x + half, center.y - half, 2, primaryColor, alpha)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x + half, center.y - half, center.x - half, center.y + half, 2, white, alpha)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x - half, center.y + half, center.x + half, center.y + half, 2, primaryColor, alpha)
            }

            VfxStatusGlyph.TOXIC_BUBBLES -> {
                PixelVfxDrawingPrimitives.drawRing(buffer, Offset(center.x - s, center.y + s * 0.4f), s * 1.3f, primaryColor, alpha, steps = 12, outline = true)
                PixelVfxDrawingPrimitives.drawRing(buffer, Offset(center.x + s * 1.4f, center.y - s * 0.8f), s * 0.95f, secondaryColor, alpha, steps = 10, outline = true)
            }

            VfxStatusGlyph.DISRUPTED_OPTIC -> {
                PixelVfxDrawingPrimitives.drawOvalRing(buffer, center, s * 2.6f, s * 1.4f, primaryColor, alpha, thicknessPx = 2, outline = true)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x - s * 2.2f, center.y + s * 1.6f, center.x + s * 2.2f, center.y - s * 1.6f, 2, secondaryColor, alpha)
            }

            VfxStatusGlyph.DRAIN_SPIRAL -> {
                PixelVfxDrawingPrimitives.drawRing(buffer, center, s * 2.3f, primaryColor, alpha, steps = 16, thicknessPx = 1, outline = true)
                PixelVfxDrawingPrimitives.drawRing(buffer, Offset(center.x + 1f, center.y), s * 1.1f, secondaryColor, alpha, steps = 12, thicknessPx = 1)
                PixelVfxDrawingPrimitives.blendDot(buffer, center.x, center.y, white, alpha)
            }

            VfxStatusGlyph.LOCK_CHAIN, VfxStatusGlyph.SUPPRESSED_GRID -> {
                PixelVfxDrawingPrimitives.blendRect(buffer, center.x - s * 2.1f, center.y - s * 1.6f, s * 4.2f, s * 3.2f, ink, alpha * 0.7f)
                PixelVfxDrawingPrimitives.drawPolygon(buffer, center, s * 2.2f, 4, primaryColor, alpha, rotationRad = PI.toFloat() * 0.25f, thicknessPx = 2)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x - s * 2f, center.y, center.x + s * 2f, center.y, 1, secondaryColor, alpha)
            }

            VfxStatusGlyph.SCRAMBLED_WAVE, VfxStatusGlyph.SHOCK_ZIGZAG -> {
                var px0 = center.x - s * 2.4f
                var py0 = center.y
                for (step in 1..4) {
                    val px1 = center.x - s * 2.4f + step * s * 1.2f
                    val py1 = center.y + (if (step % 2 == 0) s * 1.4f else -s * 1.4f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, px0, py0, px1, py1, 2, if (step % 2 == 0) primaryColor else secondaryColor, alpha)
                    px0 = px1
                    py0 = py1
                }
            }

            VfxStatusGlyph.CORRUPTION_SPIKES -> {
                for (sp in 0 until 4) {
                    val a = sp * (PI / 2.0) + PI / 4.0
                    PixelVfxDrawingPrimitives.blendThickLine(
                        buffer,
                        center.x,
                        center.y,
                        center.x + (cos(a) * s * 2.8f).toFloat(),
                        center.y + (sin(a) * s * 2.8f).toFloat(),
                        2,
                        if (sp % 2 == 0) primaryColor else secondaryColor,
                        alpha,
                    )
                }
            }

            VfxStatusGlyph.FROST_PRISM -> {
                PixelVfxDrawingPrimitives.drawPolygon(buffer, center, s * 2.6f, 6, primaryColor, alpha, thicknessPx = 2)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x - s * 2f, center.y, center.x + s * 2f, center.y, 1, white, alpha)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x, center.y - s * 2f, center.x, center.y + s * 2f, 1, white, alpha)
            }
        }
    }

    /**
     * Resolves the authoritative approved sprite-sheet asset key for a sustained [StatusEffectType].
     * Uses Group A sheets (`vfx_ga_*_16f`) and Group B sheets (`vfx_sheet_*_8f`) exclusively.
     */
    fun statusAssetKeyFor(statusType: StatusEffectType): String = when (statusType) {
        StatusEffectType.STUN -> PixelVfxAssetLibrary.GA_STUN_CONFUSION
        StatusEffectType.BURN -> PixelVfxAssetLibrary.GA_FIRE_SHIELD
        StatusEffectType.POISON -> PixelVfxAssetLibrary.POISON_MIASMA
        StatusEffectType.WEAKEN, StatusEffectType.ACCURACY_DOWN -> PixelVfxAssetLibrary.GA_ATTACK_DOWN
        StatusEffectType.ARMOR_BREAK -> PixelVfxAssetLibrary.GA_DEFENSE_DOWN
        StatusEffectType.SHIELD, StatusEffectType.DEF_UP -> PixelVfxAssetLibrary.GA_FORCE_FIELD_DOME
        StatusEffectType.ATK_UP, StatusEffectType.EVASION_UP -> PixelVfxAssetLibrary.BUFF_CHEVRON
        StatusEffectType.COMBAT_LOCKDOWN, StatusEffectType.GRID_SUPPRESSION -> PixelVfxAssetLibrary.SHIELD_DOME
        StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.MORPH_DISRUPTION, StatusEffectType.ENERGY_DRAIN ->
            PixelVfxAssetLibrary.LIGHTNING_ARC
        StatusEffectType.CORRUPTION -> PixelVfxAssetLibrary.DARK_VOID
        StatusEffectType.SLEEP -> PixelVfxAssetLibrary.LIGHT_PRISM
    }

    private fun blitStatusSheet(
        buffer: PixelVfxBuffer,
        assetKey: String,
        centerX: Float,
        centerY: Float,
        targetSpanPx: Float,
        pulsePhase: Float,
        alpha: Float = 0.96f,
        blend: PixelVfxSpriteBlend = PixelVfxSpriteBlend.ALPHA,
        colorGrade: PixelVfxColorGrade? = null,
    ): Boolean {
        val sheet = PixelVfxAssetLibrary.getSheet(assetKey) ?: return false
        val frameIdx = ((pulsePhase.coerceIn(0f, 0.9999f)) * sheet.totalFrames).toInt()
            .coerceIn(0, (sheet.totalFrames - 1).coerceAtLeast(0))
        val scale = (targetSpanPx / sheet.frameWidth.toFloat()).coerceIn(0.45f, 3.2f)
        val written = sheet.blitTransformedCentered(
            buffer = buffer,
            frameIndex = frameIdx,
            centerX = centerX,
            centerY = centerY,
            scaleX = scale,
            scaleY = scale,
            rotationRad = 0f,
            alpha = alpha,
            colorGrade = colorGrade,
            blend = blend,
        )
        return written > 0
    }

    fun renderCharacterAttachedStatus(
        buffer: PixelVfxBuffer,
        statusType: StatusEffectType,
        unitCenter: Offset,
        spriteSpanPx: Float,
        px: Float,
        pulsePhase: Float,
        safeTopPx: Float,
    ) {
        val bodyRadius = spriteSpanPx * 0.30f
        val torsoY = unitCenter.y.coerceAtLeast(safeTopPx + px * 6f)
        val headY = (unitCenter.y - spriteSpanPx * 0.40f).coerceAtLeast(safeTopPx + px * 4f)
        val feetY = (unitCenter.y + spriteSpanPx * 0.24f).coerceAtMost(buffer.height - px * 4f)
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB

        when (statusType) {
            // STUN — Approved animated Confusion VFX (orbiting dizzy stars halo) attached above the entity,
            // following its position & scale for the full duration of Stun and vanishing upon expiry/cleanse.
            StatusEffectType.STUN -> {
                val rendered = blitStatusSheet(
                    buffer = buffer,
                    assetKey = PixelVfxAssetLibrary.GA_STUN_CONFUSION,
                    centerX = unitCenter.x,
                    centerY = headY,
                    targetSpanPx = spriteSpanPx * 0.86f,
                    pulsePhase = pulsePhase,
                    alpha = 0.98f,
                    blend = PixelVfxSpriteBlend.ALPHA,
                    colorGrade = null,
                )
                if (!rendered) {
                    drawCompactGlyph(
                        buffer = buffer,
                        center = Offset(unitCenter.x, headY),
                        glyph = VfxStatusGlyph.ORBIT_STARS,
                        px = px * 1.15f,
                        primaryColor = PixelVfxBuffer.argb(255, 250, 204, 21),
                        secondaryColor = white,
                        phase = pulsePhase,
                        alpha = 0.95f,
                    )
                }
            }

            StatusEffectType.BURN -> {
                val rendered = blitStatusSheet(
                    buffer = buffer,
                    assetKey = PixelVfxAssetLibrary.GA_FIRE_SHIELD,
                    centerX = unitCenter.x,
                    centerY = torsoY + spriteSpanPx * 0.06f,
                    targetSpanPx = spriteSpanPx * 1.05f,
                    pulsePhase = pulsePhase,
                    alpha = 0.92f,
                    blend = PixelVfxSpriteBlend.ALPHA,
                    colorGrade = null,
                )
                if (!rendered) {
                    blitStatusSheet(
                        buffer = buffer,
                        assetKey = PixelVfxAssetLibrary.FIRE_BURST,
                        centerX = unitCenter.x,
                        centerY = torsoY,
                        targetSpanPx = spriteSpanPx * 0.88f,
                        pulsePhase = pulsePhase,
                        alpha = 0.88f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                    )
                }
            }

            StatusEffectType.POISON -> {
                blitStatusSheet(
                    buffer = buffer,
                    assetKey = PixelVfxAssetLibrary.POISON_MIASMA,
                    centerX = unitCenter.x,
                    centerY = torsoY,
                    targetSpanPx = spriteSpanPx * 0.92f,
                    pulsePhase = pulsePhase,
                    alpha = 0.84f,
                    blend = PixelVfxSpriteBlend.ALPHA,
                    colorGrade = null,
                )
            }

            StatusEffectType.SLEEP -> {
                val emeraldCore = PixelVfxBuffer.argb(255, 52, 211, 153)
                val emeraldBright = PixelVfxBuffer.argb(255, 167, 243, 208)
                val goldSpark = PixelVfxBuffer.argb(255, 253, 224, 71)
                val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
                // Mystical green particles drifting gently downward over the target before/as sleep settles
                for (d in 0 until 7) {
                    val drift = (pulsePhase + d * 0.143f) % 1f
                    val sway = sin((drift * 6.283f + d * 1.3f).toDouble()).toFloat() * px * 2.4f
                    val dx = unitCenter.x + ((d - 3) * bodyRadius * 0.34f) + sway
                    val startY = (headY - px * 4f).coerceAtLeast(safeTopPx + px)
                    val dy = startY + drift * (spriteSpanPx * 0.62f)
                    val pAlpha = (sin(drift * PI).toFloat() * 0.92f).coerceIn(0.18f, 0.94f)
                    val moteColor = when (d % 3) {
                        0 -> emeraldBright
                        1 -> emeraldCore
                        else -> goldSpark
                    }
                    PixelVfxDrawingPrimitives.outlineBlock(buffer, dx, dy, if (d % 2 == 0) 2 else 1, moteColor, ink, pAlpha)
                    PixelVfxDrawingPrimitives.blendDot(buffer, dx, dy, white, pAlpha * 0.85f)
                }
                for (i in 0..1) {
                    val cycle = (pulsePhase + i * 0.5f) % 1f
                    val zx = unitCenter.x + bodyRadius * 0.45f + cycle * px * 5f
                    val zy = (headY - cycle * px * 7f).coerceAtLeast(safeTopPx + px * 2f)
                    val alpha = (1f - abs(cycle - 0.5f) * 1.7f).coerceIn(0.35f, 0.96f)
                    drawCompactGlyph(buffer, Offset(zx, zy), VfxStatusGlyph.SLEEP_Z_MOTES, px * 0.95f, emeraldCore, emeraldBright, pulsePhase, alpha)
                }
            }

            StatusEffectType.COMBAT_LOCKDOWN, StatusEffectType.GRID_SUPPRESSION -> {
                val tint = if (statusType == StatusEffectType.COMBAT_LOCKDOWN) {
                    PixelVfxColorGrade(
                        primaryArgb = PixelVfxBuffer.argb(255, 125, 211, 252),
                        secondaryArgb = PixelVfxBuffer.argb(255, 30, 64, 175),
                        strength = 0.72f,
                    )
                } else {
                    PixelVfxColorGrade(
                        primaryArgb = PixelVfxBuffer.argb(255, 192, 132, 252),
                        secondaryArgb = PixelVfxBuffer.argb(255, 88, 28, 135),
                        strength = 0.78f,
                    )
                }
                blitStatusSheet(
                    buffer = buffer,
                    assetKey = PixelVfxAssetLibrary.SHIELD_DOME,
                    centerX = unitCenter.x,
                    centerY = torsoY,
                    targetSpanPx = spriteSpanPx * 0.95f,
                    pulsePhase = pulsePhase,
                    alpha = 0.84f,
                    blend = PixelVfxSpriteBlend.ADDITIVE,
                    colorGrade = tint,
                )
            }

            StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.MORPH_DISRUPTION, StatusEffectType.ENERGY_DRAIN -> {
                blitStatusSheet(
                    buffer = buffer,
                    assetKey = PixelVfxAssetLibrary.LIGHTNING_ARC,
                    centerX = unitCenter.x,
                    centerY = torsoY,
                    targetSpanPx = spriteSpanPx * 0.90f,
                    pulsePhase = pulsePhase,
                    alpha = 0.88f,
                    blend = PixelVfxSpriteBlend.ADDITIVE,
                    colorGrade = null,
                )
            }

            StatusEffectType.ARMOR_BREAK -> {
                blitStatusSheet(
                    buffer = buffer,
                    assetKey = PixelVfxAssetLibrary.GA_DEFENSE_DOWN,
                    centerX = unitCenter.x,
                    centerY = torsoY - spriteSpanPx * 0.04f,
                    targetSpanPx = spriteSpanPx * 0.90f,
                    pulsePhase = pulsePhase,
                    alpha = 0.90f,
                    blend = PixelVfxSpriteBlend.ALPHA,
                    colorGrade = null,
                )
            }

            StatusEffectType.WEAKEN, StatusEffectType.ACCURACY_DOWN -> {
                blitStatusSheet(
                    buffer = buffer,
                    assetKey = PixelVfxAssetLibrary.GA_ATTACK_DOWN,
                    centerX = unitCenter.x,
                    centerY = torsoY - spriteSpanPx * 0.04f,
                    targetSpanPx = spriteSpanPx * 0.88f,
                    pulsePhase = pulsePhase,
                    alpha = 0.90f,
                    blend = PixelVfxSpriteBlend.ALPHA,
                    colorGrade = null,
                )
            }

            StatusEffectType.CORRUPTION -> {
                blitStatusSheet(
                    buffer = buffer,
                    assetKey = PixelVfxAssetLibrary.DARK_VOID,
                    centerX = unitCenter.x,
                    centerY = torsoY,
                    targetSpanPx = spriteSpanPx * 0.94f,
                    pulsePhase = pulsePhase,
                    alpha = 0.82f,
                    blend = PixelVfxSpriteBlend.ALPHA,
                    colorGrade = null,
                )
            }

            StatusEffectType.SHIELD, StatusEffectType.DEF_UP -> {
                val rendered = blitStatusSheet(
                    buffer = buffer,
                    assetKey = PixelVfxAssetLibrary.GA_FORCE_FIELD_DOME,
                    centerX = unitCenter.x,
                    centerY = torsoY,
                    targetSpanPx = spriteSpanPx * 1.08f,
                    pulsePhase = pulsePhase,
                    alpha = if (statusType == StatusEffectType.SHIELD) 0.78f else 0.56f,
                    blend = PixelVfxSpriteBlend.ALPHA,
                    colorGrade = null,
                )
                if (!rendered) {
                    blitStatusSheet(
                        buffer = buffer,
                        assetKey = PixelVfxAssetLibrary.SHIELD_DOME,
                        centerX = unitCenter.x,
                        centerY = torsoY,
                        targetSpanPx = spriteSpanPx * 0.98f,
                        pulsePhase = pulsePhase,
                        alpha = 0.72f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                    )
                }
            }

            StatusEffectType.ATK_UP, StatusEffectType.EVASION_UP -> {
                val tint = if (statusType == StatusEffectType.ATK_UP) {
                    null
                } else {
                    PixelVfxColorGrade(
                        primaryArgb = PixelVfxBuffer.argb(255, 74, 222, 128),
                        secondaryArgb = PixelVfxBuffer.argb(255, 16, 185, 129),
                        strength = 0.75f,
                    )
                }
                blitStatusSheet(
                    buffer = buffer,
                    assetKey = PixelVfxAssetLibrary.BUFF_CHEVRON,
                    centerX = unitCenter.x,
                    centerY = feetY - spriteSpanPx * 0.16f,
                    targetSpanPx = spriteSpanPx * 0.78f,
                    pulsePhase = pulsePhase,
                    alpha = 0.78f,
                    blend = PixelVfxSpriteBlend.ADDITIVE,
                    colorGrade = tint,
                )
            }
        }
    }

    fun renderUnitSustainedStatusIntoBuffer(
        buffer: PixelVfxBuffer,
        unit: CombatUnit,
        unitCenter: Offset,
        unitScale: Float,
        pulsePhase: Float,
        safeTopPx: Float,
    ) {
        if (!unit.isAlive || unit.statuses.isEmpty()) return
        val spriteSpanPx = (94f * unitScale).coerceIn(72f, 260f)
        val px = (spriteSpanPx / 46f).coerceIn(2.0f, 4.2f)
        val haloY = (unitCenter.y - spriteSpanPx * 0.54f).coerceAtLeast(safeTopPx + px * 4f)
        val spacingPx = (spriteSpanPx * 0.16f).coerceIn(14f, 30f)

        // 1. Character-attached persistent on-body pixel status visuals
        unit.statuses.take(4).forEachIndexed { idx, active ->
            renderCharacterAttachedStatus(
                buffer = buffer,
                statusType = active.type,
                unitCenter = unitCenter,
                spriteSpanPx = spriteSpanPx,
                px = px,
                pulsePhase = (pulsePhase + idx * 0.23f) % 1f,
                safeTopPx = safeTopPx,
            )
        }

        // 2. Top helmet halo geometric status glyphs (NEVER color-only)
        unit.statuses.take(3).forEachIndexed { idx, active ->
            val xOffset = (idx - (minOf(unit.statuses.size, 3) - 1) / 2f) * spacingPx
            val anchor = Offset(
                x = (unitCenter.x + xOffset).coerceIn(px * 5f, (buffer.width - px * 5f).coerceAtLeast(px * 5f)),
                y = haloY + sin(pulsePhase * 6.283f + idx) * (px * 0.7f),
            )
            val glyph = CombatVfxRegistry.statusGlyphFor(active.type)
            val spec = CombatVfxRegistry.getById("vfx_status_${active.type.name.lowercase()}")
            val c1 = with(PixelVfxDrawingPrimitives) { (spec?.defaultPrimaryColor ?: Color(0xFFFFD700)).toArgbInt() }
            val c2 = with(PixelVfxDrawingPrimitives) { (spec?.defaultSecondaryColor ?: Color.White).toArgbInt() }
            drawCompactGlyph(
                buffer = buffer,
                center = anchor,
                glyph = glyph,
                px = px * 0.92f,
                primaryColor = c1,
                secondaryColor = c2,
                phase = pulsePhase,
                alpha = 0.96f,
            )
        }
    }
}
