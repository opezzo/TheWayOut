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
        val headY = (unitCenter.y - spriteSpanPx * 0.36f).coerceAtLeast(safeTopPx + px * 3f)
        val feetY = (unitCenter.y + spriteSpanPx * 0.32f).coerceAtMost(buffer.height - px * 4f)
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB

        when (statusType) {
            StatusEffectType.BURN -> {
                val red = PixelVfxBuffer.argb(255, 229, 37, 33)
                val orange = PixelVfxBuffer.argb(255, 255, 109, 0)
                val yellow = PixelVfxBuffer.argb(255, 255, 245, 157)
                for (i in 0 until 4) {
                    val cycle = (pulsePhase + i * 0.25f) % 1f
                    val laneX = unitCenter.x + (i - 1.5f) * (bodyRadius * 0.55f) + sin((cycle + i) * 6.283f) * px * 1.4f
                    val flameY = feetY - cycle * (spriteSpanPx * 0.52f)
                    val fade = (1f - abs(cycle - 0.45f) * 1.6f).coerceIn(0.25f, 0.95f)
                    PixelVfxDrawingPrimitives.outlineBlock(buffer, laneX, flameY, (px * 0.55f).roundToInt().coerceAtLeast(1), red, ink, fade)
                    PixelVfxDrawingPrimitives.blendBlock(buffer, laneX, flameY - 1f, (px * 0.35f).roundToInt(), orange, fade)
                    PixelVfxDrawingPrimitives.blendDot(buffer, laneX, flameY - 1f, yellow, fade)
                }
            }

            StatusEffectType.POISON -> {
                val violet = PixelVfxBuffer.argb(255, 168, 85, 247)
                val toxicGreen = PixelVfxBuffer.argb(255, 74, 222, 128)
                for (i in 0 until 4) {
                    val cycle = (pulsePhase + i * 0.27f) % 1f
                    val bx = unitCenter.x + cos((i * 1.7f + cycle * 4f).toDouble()).toFloat() * (bodyRadius * 0.72f)
                    val by = feetY - cycle * (spriteSpanPx * 0.56f)
                    val r = px * (1.0f + (i % 2) * 0.4f)
                    val alpha = (1f - cycle * 0.85f).coerceIn(0.25f, 0.92f)
                    PixelVfxDrawingPrimitives.drawRing(buffer, Offset(bx, by), r, violet, alpha, steps = 12, thicknessPx = 1, outline = true)
                    PixelVfxDrawingPrimitives.blendDot(buffer, bx - px * 0.3f, by - px * 0.3f, toxicGreen, alpha)
                }
            }

            StatusEffectType.SLEEP -> {
                val sleepBlue = PixelVfxBuffer.argb(255, 147, 197, 253)
                for (i in 0..1) {
                    val cycle = (pulsePhase + i * 0.5f) % 1f
                    val zx = unitCenter.x + bodyRadius * 0.45f + cycle * px * 5f
                    val zy = (headY - cycle * px * 7f).coerceAtLeast(safeTopPx + px * 2f)
                    val alpha = (1f - abs(cycle - 0.5f) * 1.7f).coerceIn(0.3f, 0.95f)
                    drawCompactGlyph(buffer, Offset(zx, zy), VfxStatusGlyph.SLEEP_Z_MOTES, px * 0.9f, sleepBlue, white, pulsePhase, alpha)
                }
            }

            StatusEffectType.STUN -> {
                val dizzyYellow = PixelVfxBuffer.argb(255, 250, 204, 21)
                val dizzyPink = PixelVfxBuffer.argb(255, 244, 63, 94)
                for (i in 0..3) {
                    val angle = pulsePhase * 6.283f + i * 1.57f
                    val rx = bodyRadius * 0.75f
                    val ry = px * 1.6f
                    val sx = unitCenter.x + cos(angle.toDouble()).toFloat() * rx
                    val sy = headY - px * 1.5f + sin(angle.toDouble()).toFloat() * ry * 0.5f
                    val col = if (i % 2 == 0) dizzyYellow else dizzyPink
                    PixelVfxDrawingPrimitives.outlineBlock(buffer, sx, sy, 2, col, ink, 0.95f)
                    PixelVfxDrawingPrimitives.drawRing(buffer, Offset(sx, sy), px * 1.2f, col, 0.65f, steps = 8, outline = true)
                }
            }

            StatusEffectType.COMBAT_LOCKDOWN, StatusEffectType.GRID_SUPPRESSION -> {
                val w = bodyRadius * 0.85f
                val h = spriteSpanPx * 0.22f
                val c = if (statusType == StatusEffectType.COMBAT_LOCKDOWN) {
                    PixelVfxBuffer.argb(255, 165, 243, 252)
                } else {
                    PixelVfxBuffer.argb(255, 192, 132, 252)
                }
                PixelVfxDrawingPrimitives.blendThickLine(buffer, unitCenter.x - w, torsoY - h * 0.4f, unitCenter.x + w, torsoY + h * 0.4f, 3, ink, 0.75f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, unitCenter.x - w, torsoY - h * 0.4f, unitCenter.x + w, torsoY + h * 0.4f, 2, c, 0.9f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, unitCenter.x - w, torsoY + h * 0.4f, unitCenter.x + w, torsoY - h * 0.4f, 1, white, 0.84f)
            }

            StatusEffectType.ENERGY_DISRUPTION, StatusEffectType.MORPH_DISRUPTION, StatusEffectType.ENERGY_DRAIN -> {
                val arcX1 = unitCenter.x - bodyRadius * 0.65f
                val arcX2 = unitCenter.x + bodyRadius * 0.65f
                val midY = torsoY + sin(pulsePhase * 12.56f) * px * 2.5f
                val cyan = PixelVfxBuffer.argb(255, 56, 246, 255)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, arcX1, torsoY - px * 2f, unitCenter.x, midY, 3, ink, 0.75f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, arcX1, torsoY - px * 2f, unitCenter.x, midY, 2, cyan, 0.94f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, unitCenter.x, midY, arcX2, torsoY + px * 2f, 1, white, 0.92f)
            }

            StatusEffectType.CORRUPTION, StatusEffectType.ARMOR_BREAK, StatusEffectType.WEAKEN, StatusEffectType.ACCURACY_DOWN -> {
                val shardCol = if (statusType == StatusEffectType.CORRUPTION) {
                    PixelVfxBuffer.argb(255, 217, 70, 239)
                } else {
                    PixelVfxBuffer.argb(255, 244, 63, 94)
                }
                for (i in -1..1 step 2) {
                    val sx = unitCenter.x + i * bodyRadius * 0.68f
                    val sy = torsoY + sin(pulsePhase * 6.283f + i) * px * 1.8f
                    PixelVfxDrawingPrimitives.outlineBlock(buffer, sx, sy, 1, shardCol, ink, 0.9f)
                }
            }

            StatusEffectType.SHIELD, StatusEffectType.DEF_UP, StatusEffectType.ATK_UP, StatusEffectType.EVASION_UP -> {
                val buffCol = when (statusType) {
                    StatusEffectType.ATK_UP -> PixelVfxBuffer.argb(255, 255, 213, 79)
                    StatusEffectType.DEF_UP, StatusEffectType.SHIELD -> PixelVfxBuffer.argb(255, 56, 246, 255)
                    else -> PixelVfxBuffer.argb(255, 74, 222, 128)
                }
                for (i in -1..1 step 2) {
                    val cycle = (pulsePhase + if (i < 0) 0f else 0.5f) % 1f
                    val mx = unitCenter.x + i * bodyRadius * 0.76f
                    val my = feetY - cycle * (spriteSpanPx * 0.48f)
                    PixelVfxDrawingPrimitives.outlineBlock(buffer, mx, my, 1, buffCol, ink, 0.85f)
                }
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
