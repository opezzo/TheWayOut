package com.example.combat.vfx.pixel

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.combat.vfx.VfxElementType
import com.example.combat.vfx.VfxParticleShape
import com.example.combat.vfx.VfxRenderPattern
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Shared HD Pixel-Art rasterization primitives for Phase 3D PixelVfxEngine effects.
 * Preserves crisp integer-snapped pixels, `#05070C` ink outlines, Bayer dithering fades,
 * and stepped highlight cores across Elemental, Energy, Support, Shield, Status,
 * Transformation, Ultimate, Finishing, and Battlefield VFX.
 */
internal object PixelVfxDrawingPrimitives {
    const val INK_OUTLINE_ARGB: Int = (255 shl 24) or (5 shl 16) or (7 shl 8) or 12
    const val WHITE_CORE_ARGB: Int = (255 shl 24) or (255 shl 16) or (255 shl 8) or 255

    fun Color.toArgbInt(): Int = PixelVfxBuffer.argb(
        (alpha.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255),
        (red.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255),
        (green.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255),
        (blue.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255),
    )

    fun withAlpha(argb: Int, alphaFrac: Float): Int {
        val baseA = (argb ushr 24) and 0xFF
        val scaledA = (baseA * alphaFrac.coerceIn(0f, 1f)).roundToInt().coerceIn(0, 255)
        return (scaledA shl 24) or (argb and 0x00FFFFFF)
    }

    fun blendDot(buffer: PixelVfxBuffer, x: Float, y: Float, color: Int, alpha: Float = 1f) {
        val px = x.roundToInt()
        val py = y.roundToInt()
        val finalColor = withAlpha(color, alpha)
        val sa = (finalColor ushr 24) and 0xFF
        if (sa <= 0) return
        if (px in 0 until buffer.width && py in 0 until buffer.height) {
            val dst = buffer.getPixel(px, py)
            buffer.setPixel(px, py, PixelVfxBlend.blendAlpha(dst, finalColor))
        }
    }

    fun blendBlock(buffer: PixelVfxBuffer, cx: Float, cy: Float, radiusPx: Int, color: Int, alpha: Float = 1f) {
        val ix = cx.roundToInt()
        val iy = cy.roundToInt()
        val r = radiusPx.coerceAtLeast(0)
        for (dy in -r..r) {
            for (dx in -r..r) {
                blendDot(buffer, (ix + dx).toFloat(), (iy + dy).toFloat(), color, alpha)
            }
        }
    }

    fun blendRect(buffer: PixelVfxBuffer, left: Float, top: Float, width: Float, height: Float, color: Int, alpha: Float = 1f) {
        val x0 = left.roundToInt().coerceIn(0, buffer.width)
        val y0 = top.roundToInt().coerceIn(0, buffer.height)
        val x1 = (left + width).roundToInt().coerceIn(0, buffer.width)
        val y1 = (top + height).roundToInt().coerceIn(0, buffer.height)
        val finalColor = withAlpha(color, alpha)
        if (((finalColor ushr 24) and 0xFF) <= 0) return
        for (py in y0 until y1) {
            for (px in x0 until x1) {
                val dst = buffer.getPixel(px, py)
                buffer.setPixel(px, py, PixelVfxBlend.blendAlpha(dst, finalColor))
            }
        }
    }

    fun outlineBlock(
        buffer: PixelVfxBuffer,
        cx: Float,
        cy: Float,
        radiusPx: Int,
        coreColor: Int,
        outlineColor: Int = INK_OUTLINE_ARGB,
        alpha: Float = 1f,
    ) {
        val r = radiusPx.coerceAtLeast(1)
        val ix = cx.roundToInt()
        val iy = cy.roundToInt()
        for (dy in -(r + 1)..(r + 1)) {
            for (dx in -(r + 1)..(r + 1)) {
                val isEdge = abs(dx) == r + 1 || abs(dy) == r + 1
                if (isEdge) {
                    if (abs(dx) == r + 1 && abs(dy) == r + 1) continue
                    blendDot(buffer, (ix + dx).toFloat(), (iy + dy).toFloat(), outlineColor, alpha * 0.85f)
                } else {
                    blendDot(buffer, (ix + dx).toFloat(), (iy + dy).toFloat(), coreColor, alpha)
                }
            }
        }
    }

    fun blendThickLine(
        buffer: PixelVfxBuffer,
        x0: Float,
        y0: Float,
        x1: Float,
        y1: Float,
        thicknessPx: Int,
        color: Int,
        alpha: Float = 1f,
    ) {
        val dx = x1 - x0
        val dy = y1 - y0
        val dist = hypot(dx, dy).coerceAtLeast(1f)
        val steps = dist.roundToInt().coerceIn(1, 2048)
        val r = (thicknessPx - 1).coerceAtLeast(0) / 2
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val px = x0 + dx * t
            val py = y0 + dy * t
            if (r == 0) {
                blendDot(buffer, px, py, color, alpha)
            } else {
                blendBlock(buffer, px, py, r, color, alpha)
            }
        }
    }

    fun drawRing(
        buffer: PixelVfxBuffer,
        center: Offset,
        radius: Float,
        color: Int,
        alpha: Float = 1f,
        steps: Int = 32,
        thicknessPx: Int = 1,
        outline: Boolean = false,
    ) {
        if (radius <= 1f || alpha <= 0.02f) return
        val safeSteps = steps.coerceIn(8, 96)
        for (i in 0 until safeSteps) {
            val a = i * (2.0 * PI / safeSteps)
            val rx = center.x + (cos(a) * radius).toFloat()
            val ry = center.y + (sin(a) * radius).toFloat()
            if (outline) {
                blendDot(buffer, rx - 1f, ry, INK_OUTLINE_ARGB, alpha * 0.72f)
                blendDot(buffer, rx + 1f, ry, INK_OUTLINE_ARGB, alpha * 0.72f)
                blendDot(buffer, rx, ry - 1f, INK_OUTLINE_ARGB, alpha * 0.72f)
                blendDot(buffer, rx, ry + 1f, INK_OUTLINE_ARGB, alpha * 0.72f)
            }
            if (thicknessPx <= 1) {
                blendDot(buffer, rx, ry, color, alpha)
            } else {
                blendBlock(buffer, rx, ry, (thicknessPx - 1) / 2, color, alpha)
            }
        }
    }

    fun drawOvalRing(
        buffer: PixelVfxBuffer,
        center: Offset,
        rx: Float,
        ry: Float,
        color: Int,
        alpha: Float = 1f,
        steps: Int = 28,
        thicknessPx: Int = 1,
        outline: Boolean = false,
    ) {
        if (rx <= 1f || ry <= 1f || alpha <= 0.02f) return
        val safeSteps = steps.coerceIn(8, 84)
        for (i in 0 until safeSteps) {
            val a = i * (2.0 * PI / safeSteps)
            val px = center.x + (cos(a) * rx).toFloat()
            val py = center.y + (sin(a) * ry).toFloat()
            if (outline) {
                blendDot(buffer, px, py - 1f, INK_OUTLINE_ARGB, alpha * 0.65f)
                blendDot(buffer, px, py + 1f, INK_OUTLINE_ARGB, alpha * 0.65f)
            }
            if (thicknessPx <= 1) {
                blendDot(buffer, px, py, color, alpha)
            } else {
                blendBlock(buffer, px, py, (thicknessPx - 1) / 2, color, alpha)
            }
        }
    }

    fun drawPolygon(
        buffer: PixelVfxBuffer,
        center: Offset,
        radius: Float,
        sides: Int,
        color: Int,
        alpha: Float = 1f,
        rotationRad: Float = 0f,
        thicknessPx: Int = 2,
        outline: Boolean = true,
    ) {
        if (sides < 3 || radius <= 1f || alpha <= 0.02f) return
        var prevX = 0f
        var prevY = 0f
        var firstX = 0f
        var firstY = 0f
        for (i in 0 until sides) {
            val a = (i.toFloat() / sides) * 2f * PI.toFloat() - (PI.toFloat() * 0.5f) + rotationRad
            val x = center.x + cos(a) * radius
            val y = center.y + sin(a) * radius
            if (i == 0) {
                firstX = x
                firstY = y
            } else {
                if (outline) {
                    blendThickLine(buffer, prevX, prevY, x, y, thicknessPx + 2, INK_OUTLINE_ARGB, alpha * 0.72f)
                }
                blendThickLine(buffer, prevX, prevY, x, y, thicknessPx, color, alpha)
            }
            prevX = x
            prevY = y
        }
        if (outline) {
            blendThickLine(buffer, prevX, prevY, firstX, firstY, thicknessPx + 2, INK_OUTLINE_ARGB, alpha * 0.72f)
        }
        blendThickLine(buffer, prevX, prevY, firstX, firstY, thicknessPx, color, alpha)
    }

    fun drawDisc(buffer: PixelVfxBuffer, center: Offset, radius: Float, color: Int, alpha: Float = 1f) {
        val r = radius.roundToInt().coerceIn(1, 140)
        val rSq = r * r
        val cx = center.x.roundToInt()
        val cy = center.y.roundToInt()
        for (dy in -r..r) {
            for (dx in -r..r) {
                if (dx * dx + dy * dy <= rSq) {
                    blendDot(buffer, (cx + dx).toFloat(), (cy + dy).toFloat(), color, alpha)
                }
            }
        }
    }

    fun drawStarburst(
        buffer: PixelVfxBuffer,
        center: Offset,
        radius: Float,
        primaryColor: Int,
        secondaryColor: Int,
        alpha: Float = 1f,
        rays: Int = 8,
        rotationRad: Float = 0f,
    ) {
        if (radius <= 2f || alpha <= 0.02f) return
        drawDisc(buffer, center, (radius * 0.24f).coerceAtLeast(2f), WHITE_CORE_ARGB, alpha * 0.92f)
        drawRing(buffer, center, radius * 0.62f, primaryColor, alpha * 0.85f, steps = 24, thicknessPx = 2, outline = true)
        for (i in 0 until rays) {
            val a = i * (2.0 * PI / rays) + rotationRad
            val inner = radius * 0.22f
            val outer = radius * (if (i % 2 == 0) 1.18f else 0.86f)
            val sx = center.x + (cos(a) * inner).toFloat()
            val sy = center.y + (sin(a) * inner).toFloat()
            val ex = center.x + (cos(a) * outer).toFloat()
            val ey = center.y + (sin(a) * outer).toFloat()
            blendThickLine(buffer, sx, sy, ex, ey, 3, INK_OUTLINE_ARGB, alpha * 0.75f)
            val armCol = if (i % 2 == 0) WHITE_CORE_ARGB else secondaryColor
            blendThickLine(buffer, sx, sy, ex, ey, 1, armCol, alpha)
        }
    }

    fun drawShapedParticle(
        buffer: PixelVfxBuffer,
        x: Float,
        y: Float,
        color: Int,
        secondaryColor: Int,
        shape: VfxParticleShape,
        phase: Float,
        alpha: Float,
        sizeScale: Float = 1f,
    ) {
        if (alpha <= 0.02f) return
        val s = sizeScale.coerceIn(0.65f, 2.2f)
        when (shape) {
            VfxParticleShape.HEAL_PLUS -> {
                val arm = (2.5f * s).roundToInt().coerceAtLeast(2)
                blendThickLine(buffer, x - arm, y, x + arm, y, 3, INK_OUTLINE_ARGB, alpha * 0.75f)
                blendThickLine(buffer, x, y - arm, x, y + arm, 3, INK_OUTLINE_ARGB, alpha * 0.75f)
                blendThickLine(buffer, x - arm, y, x + arm, y, 1, color, alpha)
                blendThickLine(buffer, x, y - arm, x, y + arm, 1, color, alpha)
                blendDot(buffer, x, y, WHITE_CORE_ARGB, alpha)
            }
            VfxParticleShape.TOXIC_BUBBLE -> {
                drawRing(buffer, Offset(x, y), 2.5f * s, color, alpha * 0.92f, steps = 12, thicknessPx = 1, outline = true)
                blendDot(buffer, x - s, y - s, secondaryColor, alpha * 0.85f)
            }
            VfxParticleShape.ACID_SPLAT -> {
                blendBlock(buffer, x, y, (1.2f * s).roundToInt(), color, alpha * 0.9f)
                blendDot(buffer, x - 2f * s, y + s, secondaryColor, alpha * 0.8f)
                blendDot(buffer, x + 2f * s, y - s, INK_OUTLINE_ARGB, alpha * 0.75f)
            }
            VfxParticleShape.SMOKE_PLUME, VfxParticleShape.DUST_PUFF -> {
                val r = (2.4f * s).coerceAtLeast(2f)
                drawDisc(buffer, Offset(x, y), r, INK_OUTLINE_ARGB, alpha * 0.42f)
                drawDisc(buffer, Offset(x, y - 0.5f), r * 0.78f, color, alpha * 0.62f)
            }
            VfxParticleShape.FROST_SHARD -> {
                val r = (3.0f * s).coerceAtLeast(2.2f)
                drawPolygon(buffer, Offset(x, y), r, 4, color, alpha, rotationRad = 0f, thicknessPx = 1, outline = true)
                blendDot(buffer, x, y, WHITE_CORE_ARGB, alpha)
            }
            VfxParticleShape.HYDRO_DROP -> {
                blendDot(buffer, x, y - 2f * s, INK_OUTLINE_ARGB, alpha * 0.8f)
                blendDot(buffer, x, y - 1f * s, secondaryColor, alpha)
                blendBlock(buffer, x, y + s * 0.5f, (1f * s).roundToInt(), color, alpha)
            }
            VfxParticleShape.ROCK_CHUNK -> {
                outlineBlock(buffer, x, y, (1.5f * s).roundToInt().coerceAtLeast(1), color, INK_OUTLINE_ARGB, alpha)
                blendDot(buffer, x - s * 0.5f, y - s * 0.5f, secondaryColor, alpha * 0.85f)
            }
            VfxParticleShape.CHEVRON_UP -> {
                blendThickLine(buffer, x - 2.5f * s, y + s, x, y - 1.5f * s, 2, color, alpha)
                blendThickLine(buffer, x, y - 1.5f * s, x + 2.5f * s, y + s, 2, color, alpha)
                blendDot(buffer, x, y - 2f * s, secondaryColor, alpha)
            }
            VfxParticleShape.CHEVRON_DOWN -> {
                blendThickLine(buffer, x - 2.5f * s, y - s, x, y + 1.5f * s, 2, color, alpha)
                blendThickLine(buffer, x, y + 1.5f * s, x + 2.5f * s, y - s, 2, color, alpha)
                blendDot(buffer, x, y + 2f * s, secondaryColor, alpha)
            }
            VfxParticleShape.SHADOW_WISP -> {
                val wob = sin(phase * 6.283f) * 1.5f * s
                blendThickLine(buffer, x - wob, y + 2f * s, x + wob, y - 2.5f * s, 2, color, alpha * 0.85f)
                blendDot(buffer, x, y, secondaryColor, alpha * 0.7f)
            }
            else -> {
                PixelCombatLiveIntegration.drawAuraMotifParticle(
                    buffer = buffer,
                    x = x,
                    y = y,
                    color = withAlpha(color, alpha),
                    outlineColor = withAlpha(INK_OUTLINE_ARGB, alpha * 0.85f),
                    shape = shape,
                    phase = phase,
                    alpha = alpha,
                )
            }
        }
    }

    fun recoveryFade(progress: Float): Float = when {
        progress < 0.06f -> (progress / 0.06f).coerceIn(0f, 1f)
        progress > 0.82f -> ((1f - progress) / 0.18f).coerceIn(0f, 1f)
        else -> 1f
    }
}

/**
 * Reusable pooled particle emitter backed by [PixelVfxParticlePool] rendering into
 * [PixelVfxLayer.FOREGROUND_PARTICLES]. Synchronizes cleanly with scrubbed [progress]
 * so both real-time play and timeline scrubbing remain deterministic with zero particle leaks.
 */
class PixelVfxParticleEmitterEffectInstance(
    override val id: String,
    var anchor: Offset,
    var primaryColor: Int,
    var secondaryColor: Int,
    var count: Int = 12,
    var shape: VfxParticleShape = VfxParticleShape.PIXEL_SPARK,
    var spreadPx: Float = 36f,
    var riseBias: Float = 0.25f,
    var pixelSizeScale: Float = 1.0f,
    var seed: Int = 1,
    val activationStartFraction: Float = 0.28f,
    val totalDuration: Float = 1.0f,
    var includeSmokeAftermath: Boolean = false,
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.FOREGROUND_PARTICLES
    override val priority: Int = 12

    private val pool = PixelVfxParticlePool(capacity = 96)
    private var elapsed: Float = 0f

    override val isDone: Boolean
        get() = elapsed >= totalDuration

    override fun update(dt: Float) {
        elapsed += dt
    }

    fun updateState(
        newAnchor: Offset,
        newPrimary: Int,
        newSecondary: Int,
        newCount: Int,
        newSpreadPx: Float,
        newPixelSizeScale: Float,
        progress: Float,
    ) {
        anchor = newAnchor
        primaryColor = newPrimary
        secondaryColor = newSecondary
        count = newCount.coerceIn(2, 48)
        spreadPx = newSpreadPx.coerceIn(12f, 160f)
        pixelSizeScale = newPixelSizeScale.coerceIn(0.65f, 2.2f)
        elapsed = progress.coerceIn(0f, 1f) * totalDuration
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = if (totalDuration > 0f) (elapsed / totalDuration).coerceIn(0f, 1f) else 1f
        if (progress < activationStartFraction) return
        val localT = ((progress - activationStartFraction) / (1f - activationStartFraction).coerceAtLeast(0.05f))
            .coerceIn(0f, 1f)
        val fade = PixelVfxDrawingPrimitives.recoveryFade(progress) * (1f - localT * 0.85f).coerceIn(0f, 1f)
        if (fade <= 0.02f) return

        pool.clear()
        val particleCount = count.coerceIn(2, 44)
        for (i in 0 until particleCount) {
            val angle = (i * 2.39996f) + seed * 0.71f
            val speedScale = 0.55f + ((i * 17) % 10) * 0.045f
            val vx = cos(angle) * spreadPx * speedScale
            val vy = sin(angle) * spreadPx * 0.78f * speedScale - riseBias * spreadPx * 0.9f
            val col = when {
                i % 3 == 0 -> PixelVfxDrawingPrimitives.WHITE_CORE_ARGB
                i % 2 == 0 -> primaryColor
                else -> secondaryColor
            }
            pool.obtain(
                x = anchor.x + cos(angle) * (spreadPx * 0.16f),
                y = anchor.y + sin(angle) * (spreadPx * 0.12f),
                vx = vx,
                vy = vy,
                life = 1.0f,
                color = col,
            )
        }
        if (includeSmokeAftermath && localT > 0.35f) {
            val smokeCount = (particleCount / 3).coerceIn(2, 10)
            for (s in 0 until smokeCount) {
                val sxOffset = ((s - smokeCount / 2f) * spreadPx * 0.22f)
                pool.obtain(
                    x = anchor.x + sxOffset,
                    y = anchor.y + 4f,
                    vx = sxOffset * 0.25f,
                    vy = -spreadPx * (0.55f + (s % 3) * 0.14f),
                    life = 1.0f,
                    color = PixelVfxBuffer.argb(180, 100, 116, 139),
                )
            }
        }

        val gravity = if (riseBias > 0.3f) -18f else 28f
        pool.stepPhysics(dt = localT * 0.88f, gravity = gravity)
        var idx = 0
        pool.forEachActive { particle ->
            val pAlpha = (particle.life / particle.maxLife).coerceIn(0f, 1f) * fade
            val activeShape = if (includeSmokeAftermath && idx >= particleCount) {
                VfxParticleShape.SMOKE_PLUME
            } else {
                shape
            }
            PixelVfxDrawingPrimitives.drawShapedParticle(
                buffer = buffer,
                x = particle.x,
                y = particle.y,
                color = particle.color,
                secondaryColor = secondaryColor,
                shape = activeShape,
                phase = localT,
                alpha = pAlpha,
                sizeScale = pixelSizeScale,
            )
            idx++
        }
    }

    override fun cancel() {
        elapsed = totalDuration
        pool.clear()
    }
}

/**
 * VFX 03 — Elemental Combat Burst ([VfxRenderPattern.ELEMENTAL_SIGNATURE_BURST]).
 * Renders distinct HD pixel-art elemental choreography across all 10 elemental families.
 */
class PixelElementalBurstEffectInstance(
    override val id: String,
    var origin: Offset,
    var target: Offset,
    val element: VfxElementType,
    var scale: Float = 1.0f,
    val totalDuration: Float = 1.04f,
    var motifStyle: String = "global_default",
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.ATTACK_PATTERN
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

    fun updateAnchors(newOrigin: Offset, newTarget: Offset, newScale: Float = scale) {
        origin = newOrigin
        target = newTarget
        scale = newScale
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = if (totalDuration > 0f) (elapsed / totalDuration).coerceIn(0f, 1f) else 1f
        val fade = PixelVfxDrawingPrimitives.recoveryFade(progress)
        val impactP = ((progress - 0.14f) / 0.72f).coerceIn(0f, 1f)
        if (impactP <= 0f || fade <= 0.02f) return

        val s = scale.coerceIn(0.6f, 2.2f)
        val r = (24f + impactP * 26f) * s
        val core = with(PixelVfxDrawingPrimitives) { element.coreColor.toArgbInt() }
        val rim = with(PixelVfxDrawingPrimitives) { element.rimColor.toArgbInt() }
        val glow = with(PixelVfxDrawingPrimitives) { element.glowColor.toArgbInt() }
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB

        when (element) {
            VfxElementType.FIRE -> {
                // Rising 3-column pixel flame pillar + scorch ground ring + dancing tongues
                PixelVfxDrawingPrimitives.drawOvalRing(buffer, Offset(target.x, target.y + 18f * s), r * 0.65f, 6f * s, glow, fade * 0.75f, outline = true)
                for (colIdx in -2..2) {
                    val colX = target.x + colIdx * 7f * s + sin(impactP * 10f + colIdx) * 3f * s
                    val height = (38f - abs(colIdx) * 7f) * sin(impactP * PI).toFloat().coerceAtLeast(0.25f) * s
                    val steps = (height / 2f).roundToInt().coerceIn(3, 24)
                    for (st in 0 until steps) {
                        val frac = st.toFloat() / steps
                        val py = target.y + 16f * s - frac * height
                        val flameCol = when {
                            frac < 0.25f -> white
                            frac < 0.58f -> rim
                            frac < 0.85f -> core
                            else -> glow
                        }
                        val widthR = if (frac > 0.7f) 0 else 1
                        PixelVfxDrawingPrimitives.blendDot(buffer, colX - (widthR + 1), py, ink, fade * 0.7f)
                        PixelVfxDrawingPrimitives.blendDot(buffer, colX + (widthR + 1), py, ink, fade * 0.7f)
                        PixelVfxDrawingPrimitives.blendBlock(buffer, colX, py, widthR, flameCol, fade * 0.95f)
                    }
                }
            }

            VfxElementType.LIGHTNING -> {
                // Jagged stepped sky-to-target lightning bolt + side fork + electric shock ring
                val segments = 7
                val startX = target.x + (origin.x - target.x) * 0.25f
                val startY = (target.y - 68f * s).coerceAtLeast(4f)
                var prev = Offset(startX, startY)
                for (i in 1..segments) {
                    val frac = i.toFloat() / segments
                    val jitter = if (i == segments) 0f else (if (i % 2 == 0) 11f else -11f) * s
                    val next = Offset(
                        startX + (target.x - startX) * frac + jitter,
                        startY + (target.y - startY) * frac,
                    )
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, prev.x, prev.y, next.x, next.y, 4, ink, fade * 0.75f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, prev.x, prev.y, next.x, next.y, 2, core, fade)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, prev.x, prev.y, next.x, next.y, 1, white, fade)
                    if (i == 3 || i == 5) {
                        val branchEnd = Offset(next.x + (if (i == 3) 14f else -14f) * s, next.y + 12f * s)
                        PixelVfxDrawingPrimitives.blendThickLine(buffer, next.x, next.y, branchEnd.x, branchEnd.y, 1, glow, fade * 0.88f)
                    }
                    prev = next
                }
                PixelVfxDrawingPrimitives.drawRing(buffer, target, r * 0.65f, core, fade * 0.85f, steps = 16, thicknessPx = 1, outline = true)
            }

            VfxElementType.ICE -> {
                // Hexagonal cryo crystal prism + 6 radiating frost crystal spikes + snowflake inner cross
                val rot = impactP * 0.35f
                PixelVfxDrawingPrimitives.drawPolygon(buffer, target, r * 0.84f, 6, glow, fade * 0.85f, rotationRad = rot, thicknessPx = 2)
                PixelVfxDrawingPrimitives.drawPolygon(buffer, target, r * 0.52f, 6, core, fade * 0.95f, rotationRad = -rot, thicknessPx = 2)
                PixelVfxDrawingPrimitives.drawPolygon(buffer, target, r * 0.24f, 6, white, fade, rotationRad = rot, thicknessPx = 1, outline = false)
                for (sp in 0 until 6) {
                    val a = sp * (PI / 3.0) + rot
                    val sx = target.x + (cos(a) * r * 0.38f).toFloat()
                    val sy = target.y + (sin(a) * r * 0.38f).toFloat()
                    val ex = target.x + (cos(a) * r * 1.15f).toFloat()
                    val ey = target.y + (sin(a) * r * 1.15f).toFloat()
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, ex, ey, 3, ink, fade * 0.72f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, ex, ey, 2, core, fade)
                    PixelVfxDrawingPrimitives.blendDot(buffer, ex, ey, white, fade)
                }
            }

            VfxElementType.WATER -> {
                // Pressurized hydro vortex + ascending wave crest droplets
                PixelVfxDrawingPrimitives.drawRing(buffer, target, r * 0.90f, glow, fade * 0.82f, steps = 28, thicknessPx = 2, outline = true)
                PixelVfxDrawingPrimitives.drawRing(buffer, target, r * 0.56f, core, fade * 0.94f, steps = 24, thicknessPx = 2)
                for (wIdx in 0 until 10) {
                    val a = wIdx * (2.0 * PI / 10.0) + impactP * 3.8
                    val rad = r * (0.28f + 0.55f * (wIdx / 10f))
                    val wx = target.x + (cos(a) * rad).toFloat()
                    val wy = target.y + (sin(a) * rad * 0.68f).toFloat() - impactP * 10f * s
                    PixelVfxDrawingPrimitives.outlineBlock(buffer, wx, wy, 1, if (wIdx % 2 == 0) rim else core, ink, fade * 0.9f)
                }
            }

            VfxElementType.WIND -> {
                // Helical cyclone tornado funnel (4 stacked swirling rings widening upward)
                for (tier in 0..3) {
                    val tierFrac = tier / 3f
                    val ry = target.y + (16f - tierFrac * 42f) * s
                    val rx = (12f + tierFrac * 18f) * s
                    val centerShift = sin(impactP * 9f + tier * 1.3f) * 4f * s
                    val tierCol = if (tier % 2 == 0) core else glow
                    PixelVfxDrawingPrimitives.drawOvalRing(
                        buffer = buffer,
                        center = Offset(target.x + centerShift, ry),
                        rx = rx,
                        ry = (rx * 0.28f).coerceAtLeast(3f),
                        color = tierCol,
                        alpha = fade * 0.9f,
                        thicknessPx = 2,
                        outline = true,
                    )
                    val tipA = impactP * 8f + tier * 1.5f
                    PixelVfxDrawingPrimitives.blendDot(
                        buffer,
                        target.x + centerShift + cos(tipA) * rx,
                        ry + sin(tipA) * rx * 0.28f,
                        white,
                        fade,
                    )
                }
            }

            VfxElementType.EARTH -> {
                // 3 stepped basalt/amber tectonic monolith spires + floor fissure
                PixelVfxDrawingPrimitives.drawOvalRing(buffer, Offset(target.x, target.y + 18f * s), r * 0.85f, 7f * s, ink, fade * 0.78f, thicknessPx = 2)
                for (pillar in -1..1) {
                    val pxCenter = target.x + pillar * 13f * s
                    val pWidth = (7f - abs(pillar) * 1.5f) * s
                    val pHeight = (20f + (1 - abs(pillar)) * 16f) * impactP.coerceAtLeast(0.2f) * s
                    val baseY = target.y + 18f * s
                    val topY = baseY - pHeight
                    PixelVfxDrawingPrimitives.blendRect(buffer, pxCenter - pWidth * 0.5f - 1f, topY - 1f, pWidth + 2f, pHeight + 2f, ink, fade * 0.85f)
                    PixelVfxDrawingPrimitives.blendRect(buffer, pxCenter - pWidth * 0.5f, topY, pWidth, pHeight, glow, fade)
                    PixelVfxDrawingPrimitives.blendRect(buffer, pxCenter - pWidth * 0.25f, topY + 2f, pWidth * 0.5f, (pHeight - 3f).coerceAtLeast(2f), core, fade)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, pxCenter - pWidth * 0.4f, topY, pxCenter + pWidth * 0.4f, topY, 1, rim, fade)
                }
            }

            VfxElementType.LIGHT -> {
                // Descending prism radiance pillar + dual rotated solar starburst crosses
                val beamW = (14f * (1f - impactP * 0.28f)) * s
                val topY = (target.y - 68f * s).coerceAtLeast(2f)
                PixelVfxDrawingPrimitives.blendRect(buffer, target.x - beamW * 0.5f, topY, beamW, (target.y + 14f * s - topY).coerceAtLeast(8f), core, fade * 0.55f)
                PixelVfxDrawingPrimitives.blendRect(buffer, target.x - beamW * 0.2f, topY, beamW * 0.4f, (target.y + 14f * s - topY).coerceAtLeast(8f), white, fade * 0.85f)
                PixelVfxDrawingPrimitives.drawStarburst(buffer, target, r * 0.92f, glow, rim, fade, rays = 8, rotationRad = impactP * 0.7f)
            }

            VfxElementType.DARKNESS -> {
                // Imploding obsidian void vortex + violet tendril spikes
                val vortexR = r * (0.85f - impactP * 0.25f).coerceAtLeast(0.35f)
                PixelVfxDrawingPrimitives.drawDisc(buffer, target, vortexR * 0.55f, ink, fade * 0.9f)
                PixelVfxDrawingPrimitives.drawRing(buffer, target, vortexR * 0.72f, core, fade * 0.9f, thicknessPx = 2, outline = true)
                PixelVfxDrawingPrimitives.drawRing(buffer, target, vortexR, rim, fade * 0.85f, steps = 20, thicknessPx = 1)
                for (t in 0 until 6) {
                    val a = t * (PI / 3.0) - impactP * 2.2
                    val sx = target.x + (cos(a) * vortexR * 0.4f).toFloat()
                    val sy = target.y + (sin(a) * vortexR * 0.4f).toFloat()
                    val ex = target.x + (cos(a) * vortexR * 1.28f).toFloat()
                    val ey = target.y + (sin(a) * vortexR * 1.28f).toFloat()
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, ex, ey, 2, core, fade * 0.88f)
                    PixelVfxDrawingPrimitives.blendDot(buffer, ex, ey, rim, fade)
                }
            }

            VfxElementType.POISON -> {
                // Toxic bubbling cauldron pool + rising ringed bubbles
                val poolY = target.y + 16f * s
                PixelVfxDrawingPrimitives.drawOvalRing(buffer, Offset(target.x, poolY), r * 0.82f, 7f * s, core, fade * 0.88f, thicknessPx = 2, outline = true)
                PixelVfxDrawingPrimitives.drawOvalRing(buffer, Offset(target.x, poolY), r * 0.48f, 4f * s, rim, fade * 0.9f, thicknessPx = 1)
                for (b in 0 until 6) {
                    val bx = target.x + ((b - 2.5f) * 8f * s) + sin(impactP * 6f + b) * 3f
                    val by = poolY - impactP * (22f + (b % 3) * 8f) * s
                    PixelVfxDrawingPrimitives.drawRing(buffer, Offset(bx, by), (2.5f + (b % 2) * 1.2f) * s, if (b % 2 == 0) rim else core, fade * 0.9f, steps = 12, outline = true)
                }
            }

            VfxElementType.CORROSIVE -> {
                // Sizzling acid splash rings & diagonal dissolve etchings
                PixelVfxDrawingPrimitives.drawRing(buffer, target, r * 0.78f, core, fade * 0.9f, steps = 20, thicknessPx = 2, outline = true)
                for (sp in 0 until 6) {
                    val a = sp * (PI / 3.0) + impactP * 0.9
                    val sx = target.x + (cos(a) * 6f * s).toFloat()
                    val sy = target.y + (sin(a) * 6f * s).toFloat()
                    val ex = target.x + (cos(a) * r * 0.95f).toFloat()
                    val ey = target.y + (sin(a) * r * 0.95f).toFloat()
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, ex, ey, 2, glow, fade * 0.85f)
                    PixelVfxDrawingPrimitives.outlineBlock(buffer, ex, ey, 1, rim, ink, fade)
                }
            }

            VfxElementType.NONE -> {
                PixelVfxDrawingPrimitives.drawStarburst(buffer, target, r * 0.85f, core, rim, fade, rays = 8)
            }
        }
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

/**
 * VFX 02 — Morphin Grid Power Surge, Energy Wave Sweep, and Energy Sphere Detonation.
 */
class PixelEnergySurgeEffectInstance(
    override val id: String,
    var origin: Offset,
    var targets: List<Offset>,
    val pattern: VfxRenderPattern,
    var primaryColor: Int,
    var secondaryColor: Int,
    var scale: Float = 1.0f,
    val totalDuration: Float = 1.04f,
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.PROJECTILE_BEAM
    override val priority: Int = 9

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

    fun updateAnchors(newOrigin: Offset, newTargets: List<Offset>, newScale: Float = scale) {
        origin = newOrigin
        if (newTargets.isNotEmpty()) targets = newTargets
        scale = newScale
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = if (totalDuration > 0f) (elapsed / totalDuration).coerceIn(0f, 1f) else 1f
        val fade = PixelVfxDrawingPrimitives.recoveryFade(progress)
        if (fade <= 0.02f) return

        val s = scale.coerceIn(0.65f, 2.2f)
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB
        val effectiveTargets = targets.ifEmpty { listOf(origin + Offset(120f, 0f)) }

        when (pattern) {
            VfxRenderPattern.GRID_POWER_SURGE -> {
                val beamP = ((progress - 0.12f) / 0.44f).coerceIn(0f, 1f)
                effectiveTargets.forEachIndexed { idx, tgt ->
                    if (beamP > 0f) {
                        // Digital Morphin Grid conduit stepped zigzag + beam core
                        val segments = 5
                        var prev = origin
                        for (seg in 1..segments) {
                            val frac = (seg.toFloat() / segments) * beamP
                            val orthoJitter = if (seg == segments) 0f else (if ((seg + idx) % 2 == 0) 9f else -9f) * s
                            val pt = Offset(
                                origin.x + (tgt.x - origin.x) * frac,
                                origin.y + (tgt.y - origin.y) * frac + orthoJitter,
                            )
                            PixelVfxDrawingPrimitives.blendThickLine(buffer, prev.x, prev.y, pt.x, pt.y, (5f * s).roundToInt(), ink, fade * 0.72f)
                            PixelVfxDrawingPrimitives.blendThickLine(buffer, prev.x, prev.y, pt.x, pt.y, (3f * s).roundToInt(), primaryColor, fade * 0.92f)
                            PixelVfxDrawingPrimitives.blendThickLine(buffer, prev.x, prev.y, pt.x, pt.y, 1, white, fade)
                            PixelVfxDrawingPrimitives.outlineBlock(buffer, pt.x, pt.y, 1, secondaryColor, ink, fade * 0.85f)
                            prev = pt
                        }
                    }
                    // Target rotating Morphin diamond lattice + starburst
                    val surgeP = ((progress - 0.36f) / 0.64f).coerceIn(0f, 1f)
                    if (surgeP > 0f) {
                        val r = (14f + surgeP * 26f) * s
                        PixelVfxDrawingPrimitives.drawPolygon(buffer, tgt, r, 4, primaryColor, fade * 0.92f, rotationRad = surgeP * 0.9f, thicknessPx = 2)
                        PixelVfxDrawingPrimitives.drawPolygon(buffer, tgt, r * 0.62f, 4, secondaryColor, fade, rotationRad = -surgeP * 0.9f, thicknessPx = 1)
                        PixelVfxDrawingPrimitives.drawStarburst(buffer, tgt, r * 0.72f, primaryColor, secondaryColor, fade)
                    }
                }
            }

            VfxRenderPattern.ENERGY_WAVE_SWEEP -> {
                val sweepP = ((progress - 0.10f) / 0.72f).coerceIn(0f, 1f)
                if (sweepP <= 0f) return
                val dirSign = if ((effectiveTargets.first().x - origin.x) >= 0f) 1f else -1f
                effectiveTargets.forEachIndexed { idx, tgt ->
                    val waveX = origin.x + (tgt.x - origin.x) * sweepP
                    val arcRadius = (24f + sweepP * 14f) * s
                    val steps = 14
                    for (i in 0 until steps) {
                        val frac = (i.toFloat() / (steps - 1)) - 0.5f
                        val theta = frac * 1.9f
                        val px = waveX + cos(theta) * arcRadius * 0.45f * dirSign
                        val py = (origin.y + (tgt.y - origin.y) * sweepP) + sin(theta) * arcRadius
                        PixelVfxDrawingPrimitives.blendDot(buffer, px - dirSign * 3f, py, secondaryColor, fade * 0.65f)
                        PixelVfxDrawingPrimitives.outlineBlock(buffer, px, py, 1, primaryColor, ink, fade * 0.94f)
                        if (abs(frac) < 0.25f) {
                            PixelVfxDrawingPrimitives.blendDot(buffer, px + dirSign, py, white, fade)
                        }
                    }
                    if (sweepP >= 0.72f) {
                        val hitP = ((sweepP - 0.72f) / 0.28f).coerceIn(0f, 1f)
                        PixelVfxDrawingPrimitives.drawStarburst(buffer, tgt, (12f + hitP * 18f) * s, primaryColor, secondaryColor, fade, rays = 6, rotationRad = idx * 0.4f)
                    }
                }
            }

            VfxRenderPattern.ENERGY_SPHERE_DETONATION -> {
                effectiveTargets.forEach { tgt ->
                    if (progress < 0.48f) {
                        val chargeP = (progress / 0.48f).coerceIn(0f, 1f)
                        val orbR = (18f - chargeP * 8f) * s
                        PixelVfxDrawingPrimitives.drawRing(buffer, tgt, orbR * 1.45f, secondaryColor, fade * 0.7f, steps = 20, outline = true)
                        PixelVfxDrawingPrimitives.drawDisc(buffer, tgt, orbR, primaryColor, fade * 0.92f)
                        PixelVfxDrawingPrimitives.drawDisc(buffer, tgt, (orbR * 0.45f).coerceAtLeast(2f), white, fade)
                    } else {
                        val detP = ((progress - 0.48f) / 0.52f).coerceIn(0f, 1f)
                        val blastR = (10f + detP * 38f) * s
                        PixelVfxDrawingPrimitives.drawRing(buffer, tgt, blastR, primaryColor, fade * (1f - detP * 0.55f), steps = 32, thicknessPx = 3, outline = true)
                        PixelVfxDrawingPrimitives.drawRing(buffer, tgt, blastR * 0.62f, secondaryColor, fade * (1f - detP * 0.45f), steps = 24, thicknessPx = 2)
                        PixelVfxDrawingPrimitives.drawStarburst(buffer, tgt, blastR * 0.8f, primaryColor, secondaryColor, fade * (1f - detP * 0.35f), rays = 8, rotationRad = detP * 1.2f)
                    }
                }
            }

            else -> Unit
        }
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

/**
 * VFX 05 — Healing, Energy Restore & Cleanse Purification.
 * Distinct single-target beacon vs. team-wide sanctuary wave across multiple ally anchors.
 */
class PixelSupportEffectInstance(
    override val id: String,
    var targets: List<Offset>,
    val pattern: VfxRenderPattern,
    var primaryColor: Int,
    var secondaryColor: Int,
    var scale: Float = 1.0f,
    val totalDuration: Float = 1.04f,
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.ATTACK_PATTERN
    override val priority: Int = 8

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

    fun updateTargets(newTargets: List<Offset>, newScale: Float = scale) {
        if (newTargets.isNotEmpty()) targets = newTargets
        scale = newScale
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = if (totalDuration > 0f) (elapsed / totalDuration).coerceIn(0f, 1f) else 1f
        val fade = PixelVfxDrawingPrimitives.recoveryFade(progress)
        if (fade <= 0.02f || targets.isEmpty()) return

        val s = scale.coerceIn(0.65f, 2.2f)
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB

        // Team sanctuary / cleanse link conduits between allies
        if ((pattern == VfxRenderPattern.HEAL_TEAM_SANCTUARY || pattern == VfxRenderPattern.CLEANSE_PURIFICATION) &&
            targets.size > 1
        ) {
            for (i in 0 until targets.lastIndex) {
                val a = targets[i]
                val b = targets[i + 1]
                PixelVfxDrawingPrimitives.blendThickLine(buffer, a.x, a.y, b.x, b.y, 4, ink, fade * 0.45f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, a.x, a.y, b.x, b.y, 2, secondaryColor, fade * 0.78f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, a.x, a.y, b.x, b.y, 1, white, fade * 0.72f)
            }
        }

        targets.forEachIndexed { idx, tgt ->
            when (pattern) {
                VfxRenderPattern.ENERGY_RESTORE_RING -> {
                    // Triple spinning EP conduit rings ascending along unit
                    for (rIdx in 0..2) {
                        val ringP = (progress + rIdx * 0.22f) % 1f
                        val ringY = tgt.y + 18f * s - ringP * 40f * s
                        val rx = (18f + sin(ringP * PI).toFloat() * 8f) * s
                        PixelVfxDrawingPrimitives.drawOvalRing(buffer, Offset(tgt.x, ringY), rx, 5.5f * s, if (rIdx % 2 == 0) primaryColor else secondaryColor, fade * 0.92f, thicknessPx = 2, outline = true)
                    }
                    val orbA = progress * 6.283f + idx
                    PixelVfxDrawingPrimitives.drawShapedParticle(buffer, tgt.x + cos(orbA) * 16f * s, tgt.y - 10f * s, secondaryColor, white, VfxParticleShape.STAR_CROSS, progress, fade, s)
                }

                VfxRenderPattern.CLEANSE_PURIFICATION -> {
                    // Horizontal purification scan curtain sweeping upward head-to-toe + starbursts
                    val sweepY = tgt.y + 24f * s - progress * 56f * s
                    val halfW = 24f * s
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, tgt.x - halfW, sweepY, tgt.x + halfW, sweepY, 4, ink, fade * 0.65f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, tgt.x - halfW, sweepY, tgt.x + halfW, sweepY, 2, primaryColor, fade * 0.92f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, tgt.x - halfW * 0.7f, sweepY, tgt.x + halfW * 0.7f, sweepY, 1, white, fade)
                    PixelVfxDrawingPrimitives.drawOvalRing(buffer, Offset(tgt.x, sweepY), halfW, 5f * s, secondaryColor, fade * 0.85f, thicknessPx = 1)
                    PixelVfxDrawingPrimitives.drawShapedParticle(buffer, tgt.x - 12f * s, sweepY - 8f * s, secondaryColor, white, VfxParticleShape.STAR_CROSS, progress, fade, s)
                    PixelVfxDrawingPrimitives.drawShapedParticle(buffer, tgt.x + 12f * s, sweepY - 6f * s, primaryColor, white, VfxParticleShape.STAR_CROSS, progress, fade, s)
                }

                else -> {
                    // HEAL_SINGLE_BEACON or HEAL_TEAM_SANCTUARY
                    val colW = (if (pattern == VfxRenderPattern.HEAL_TEAM_SANCTUARY) 22f else 18f) * s
                    val colTop = (tgt.y - 44f * s).coerceAtLeast(2f)
                    val colBottom = tgt.y + 20f * s
                    PixelVfxDrawingPrimitives.blendRect(buffer, tgt.x - colW * 0.5f, colTop, colW, (colBottom - colTop).coerceAtLeast(8f), primaryColor, fade * 0.24f)
                    PixelVfxDrawingPrimitives.blendRect(buffer, tgt.x - colW * 0.16f, colTop, colW * 0.32f, (colBottom - colTop).coerceAtLeast(8f), secondaryColor, fade * 0.38f)

                    val ringY = tgt.y + 20f * s - progress * 44f * s
                    val rx = (if (pattern == VfxRenderPattern.HEAL_TEAM_SANCTUARY) 28f else 22f) * s
                    PixelVfxDrawingPrimitives.drawOvalRing(buffer, Offset(tgt.x, ringY), rx, 6.5f * s, primaryColor, fade * 0.94f, thicknessPx = 2, outline = true)
                    PixelVfxDrawingPrimitives.drawOvalRing(buffer, Offset(tgt.x, ringY - 4f * s), rx * 0.7f, 4.5f * s, white, fade * 0.8f, thicknessPx = 1)

                    // Rising stepped pixel cross (+)
                    val crossY = tgt.y - 16f * s - progress * 20f * s
                    PixelVfxDrawingPrimitives.drawShapedParticle(buffer, tgt.x, crossY, primaryColor, white, VfxParticleShape.HEAL_PLUS, progress, fade, s * 1.45f)
                }
            }
        }
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

/**
 * VFX 07 — Defensive Shield Barrier, Absorption Ripple, and Barrier Destruction Shatter.
 */
class PixelDefensiveShieldEffectInstance(
    override val id: String,
    var target: Offset,
    val pattern: VfxRenderPattern,
    var primaryColor: Int,
    var secondaryColor: Int,
    var scale: Float = 1.0f,
    val totalDuration: Float = 0.85f,
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.CHARACTER_ATTACHED
    override val priority: Int = 11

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

    fun updateAnchor(newTarget: Offset, newScale: Float = scale) {
        target = newTarget
        scale = newScale
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = if (totalDuration > 0f) (elapsed / totalDuration).coerceIn(0f, 1f) else 1f
        val fade = PixelVfxDrawingPrimitives.recoveryFade(progress)
        if (fade <= 0.02f) return

        val s = scale.coerceIn(0.65f, 2.2f)
        val r = 30f * s
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB

        when (pattern) {
            VfxRenderPattern.SHIELD_SHATTER_BURST -> {
                // Outward flying fractured hexagonal shards + central break flash
                PixelVfxDrawingPrimitives.drawStarburst(buffer, target, r * 0.52f, secondaryColor, primaryColor, fade * (1f - progress * 0.65f), rays = 6)
                for (i in 0 until 6) {
                    val a = i * (PI / 3.0) + 0.35 + progress * 0.45
                    val dist = r * (0.35f + progress * 1.15f)
                    val pt = Offset(target.x + cos(a).toFloat() * dist, target.y + sin(a).toFloat() * dist)
                    PixelVfxDrawingPrimitives.drawPolygon(buffer, pt, 5.5f * s, 6, primaryColor, fade * (1f - progress * 0.5f), rotationRad = progress * 3f + i, thicknessPx = 2)
                    PixelVfxDrawingPrimitives.blendDot(buffer, pt.x, pt.y, secondaryColor, fade)
                }
            }

            VfxRenderPattern.SHIELD_IMPACT_RIPPLE -> {
                val expandR = r * (0.72f + progress * 0.42f)
                PixelVfxDrawingPrimitives.drawPolygon(buffer, target, expandR, 6, secondaryColor, fade * 0.92f, thicknessPx = 2)
                PixelVfxDrawingPrimitives.drawPolygon(buffer, target, r * 0.88f, 6, primaryColor, fade * 0.82f, thicknessPx = 1)
                val rimPt = Offset(target.x + expandR * 0.6f, target.y - expandR * 0.25f)
                PixelVfxDrawingPrimitives.drawStarburst(buffer, rimPt, 10f * s, white, primaryColor, fade * (1f - progress * 0.4f), rays = 4)
            }

            else -> {
                // DEFENSE_HEX_SHIELD: Layered honeycomb hex dome
                val pulseR = r * (0.86f + sin(progress * PI).toFloat() * 0.14f)
                PixelVfxDrawingPrimitives.drawPolygon(buffer, target, pulseR, 6, primaryColor, fade * 0.94f, thicknessPx = 2)
                PixelVfxDrawingPrimitives.drawPolygon(buffer, target, pulseR * 0.70f, 6, secondaryColor, fade * 0.78f, thicknessPx = 1)
                for (node in 0 until 6) {
                    val a = node * (PI / 3.0) - PI / 2.0
                    val nx = target.x + (cos(a) * pulseR * 0.65f).toFloat()
                    val ny = target.y + (sin(a) * pulseR * 0.65f).toFloat()
                    PixelVfxDrawingPrimitives.outlineBlock(buffer, nx, ny, 1, if (node % 2 == 0) white else secondaryColor, ink, fade * 0.88f)
                }
            }
        }
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}
