package com.example.combat.vfx.pixel

import androidx.compose.ui.geometry.Offset
import com.example.combat.vfx.VfxParticleShape
import com.example.combat.vfx.VfxRenderPattern
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * VFX 12 — Colossal Megazord & Combined Fusion Combat Effects (`MEGAZORD_COLOSSAL_SLASH`,
 * `MEGAZORD_FINISHER_BEAM`) rendered authoritatively through PixelVfxEngine.
 *
 * Designed specifically for combined-Mecha scale and weight (multi-node cockpit prism convergence,
 * heavy ink-framed plasma blade crescents, sliding reactor rings, and triple colossal shockwaves).
 */
class PixelMegazordEffectInstance(
    override val id: String,
    var origin: Offset,
    var targets: List<Offset>,
    val pattern: VfxRenderPattern,
    var primaryColor: Int,
    var secondaryColor: Int,
    var scale: Float = 1.50f,
    val totalDuration: Float = 1.36f,
    var zordOrMegazordId: String? = null,
    var particleShape: VfxParticleShape = VfxParticleShape.STAR_CROSS,
    var motifStyle: String = "megazord_dino",
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer =
        if (pattern == VfxRenderPattern.MEGAZORD_FINISHER_BEAM) PixelVfxLayer.PROJECTILE_BEAM
        else PixelVfxLayer.ATTACK_PATTERN
    override val priority: Int = 18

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

    fun updateAnchors(
        newOrigin: Offset,
        newTargets: List<Offset>,
        newScale: Float = scale,
    ) {
        origin = newOrigin
        if (newTargets.isNotEmpty()) {
            targets = newTargets
        }
        scale = newScale
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = if (totalDuration > 0f) (elapsed / totalDuration).coerceIn(0f, 1f) else 1f
        val fade = PixelVfxDrawingPrimitives.recoveryFade(progress)
        if (fade <= 0.02f) return
        val s = scale.coerceIn(0.95f, 2.8f)
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB
        val resolvedTargets = targets.ifEmpty { listOf(origin) }

        if (pattern == VfxRenderPattern.MEGAZORD_COLOSSAL_SLASH) {
            renderColossalSlash(buffer, resolvedTargets, progress, fade, s, ink, white)
        } else {
            renderFinisherBeam(buffer, resolvedTargets, progress, fade, s, ink, white)
        }
    }

    private fun renderColossalSlash(
        buffer: PixelVfxBuffer,
        resolvedTargets: List<Offset>,
        p: Float,
        fade: Float,
        s: Float,
        ink: Int,
        white: Int,
    ) {
        val isComboFusion = zordOrMegazordId?.startsWith("combo_") == true || motifStyle.startsWith("fusion_")

        // Stage 1: Pentagon Megazord reactor ignition at origin
        val prepAlpha = fade * (1f - ((p - 0.35f).coerceAtLeast(0f) / 0.35f)).coerceIn(0.18f, 1f)
        PixelVfxDrawingPrimitives.drawPolygon(buffer, origin, (14f + sin(p * PI).toFloat() * 8f) * s, 5, primaryColor, prepAlpha, rotationRad = p * 1.8f, thicknessPx = 2, outline = true)

        val cleaveP = ((p - 0.14f) / 0.44f).coerceIn(0f, 1f)
        resolvedTargets.forEach { target ->
            if (cleaveP > 0f) {
                // Colossal diagonal blade cleave with curved energy crescent
                val startPt = Offset(target.x - 46f * s, target.y - 54f * s)
                val endPt = Offset(
                    startPt.x + 92f * s * cleaveP,
                    startPt.y + 108f * s * cleaveP,
                )
                val midCtrl = Offset(
                    (startPt.x + endPt.x) * 0.5f + 16f * s * cleaveP,
                    (startPt.y + endPt.y) * 0.5f - 12f * s * cleaveP,
                )
                val outerW = (13f * s).roundToInt().coerceIn(7, 24)
                val midW = (9f * s).roundToInt().coerceIn(5, 16)
                val innerW = (4f * s).roundToInt().coerceIn(2, 8)

                // Segmented curved cleave ribbon
                PixelVfxDrawingPrimitives.blendThickLine(buffer, startPt.x, startPt.y, midCtrl.x, midCtrl.y, outerW + 3, ink, fade * 0.82f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, midCtrl.x, midCtrl.y, endPt.x, endPt.y, outerW + 3, ink, fade * 0.82f)

                PixelVfxDrawingPrimitives.blendThickLine(buffer, startPt.x, startPt.y, midCtrl.x, midCtrl.y, outerW, primaryColor, fade * 0.94f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, midCtrl.x, midCtrl.y, endPt.x, endPt.y, outerW, primaryColor, fade * 0.94f)

                PixelVfxDrawingPrimitives.blendThickLine(buffer, startPt.x, startPt.y, midCtrl.x, midCtrl.y, midW, secondaryColor, fade * 0.96f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, midCtrl.x, midCtrl.y, endPt.x, endPt.y, midW, secondaryColor, fade * 0.96f)

                PixelVfxDrawingPrimitives.blendThickLine(buffer, startPt.x, startPt.y, midCtrl.x, midCtrl.y, innerW, white, fade)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, midCtrl.x, midCtrl.y, endPt.x, endPt.y, innerW, white, fade)

                // Fusion Megazord or twin-sword counter-slash accent
                if (isComboFusion || motifStyle.contains("shogun") || motifStyle.contains("zeo")) {
                    val cStart = Offset(target.x + 42f * s, target.y - 44f * s)
                    val cEnd = Offset(cStart.x - 84f * s * cleaveP, cStart.y + 88f * s * cleaveP)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, cStart.x, cStart.y, cEnd.x, cEnd.y, midW + 2, ink, fade * 0.72f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, cStart.x, cStart.y, cEnd.x, cEnd.y, midW, secondaryColor, fade * 0.90f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, cStart.x, cStart.y, cEnd.x, cEnd.y, 2, white, fade)
                }
            }

            // Dual colossal concentric shockwave rings + impact diamond flare
            if (p >= 0.36f) {
                val waveP = ((p - 0.36f) / 0.64f).coerceIn(0f, 1f)
                val ringAlpha = fade * (1f - waveP * 0.68f)
                PixelVfxDrawingPrimitives.drawRing(buffer, target, (18f + waveP * 54f) * s, primaryColor, ringAlpha, steps = 36, thicknessPx = 3, outline = true)
                PixelVfxDrawingPrimitives.drawRing(buffer, target, (11f + waveP * 38f) * s, white, ringAlpha * 0.92f, steps = 28, thicknessPx = 2, outline = false)
                PixelVfxDrawingPrimitives.drawStarburst(buffer, target, (20f + waveP * 24f) * s, primaryColor, secondaryColor, fade * 0.92f, rays = 8, rotationRad = waveP * 0.9f)
            }
        }
    }

    private fun renderFinisherBeam(
        buffer: PixelVfxBuffer,
        resolvedTargets: List<Offset>,
        p: Float,
        fade: Float,
        s: Float,
        ink: Int,
        white: Int,
    ) {
        // Multi-node cockpit Zord assembly converging into the Megazord crest emitter
        val nodeCount = if (motifStyle.startsWith("fusion_")) 3 else 5
        val assembleP = (p / 0.28f).coerceIn(0f, 1f)
        val nodeRadius = (28f * (1f - assembleP * 0.80f) + 4f) * s
        val crestCenter = Offset(origin.x + 12f * s, origin.y - 6f * s)

        PixelVfxDrawingPrimitives.drawPolygon(buffer, crestCenter, (12f + assembleP * 8f) * s, nodeCount.coerceAtLeast(3), primaryColor, fade * 0.92f, rotationRad = p * 2.2f, thicknessPx = 2, outline = true)
        for (i in 0 until nodeCount) {
            val a = i * (2.0 * PI / nodeCount) + p * 3.0
            val nx = crestCenter.x + (cos(a) * nodeRadius).toFloat()
            val ny = crestCenter.y + (sin(a) * nodeRadius).toFloat()
            PixelVfxDrawingPrimitives.outlineBlock(buffer, nx, ny, (1.5f * s).roundToInt().coerceIn(1, 3), if (i % 2 == 0) primaryColor else secondaryColor, ink, fade)
            PixelVfxDrawingPrimitives.blendThickLine(buffer, nx, ny, crestCenter.x, crestCenter.y, 1, white, fade * 0.72f)
        }

        // Colossal Finisher Beam(s) firing from crestCenter to each target
        val fireP = ((p - 0.16f) / 0.42f).coerceIn(0f, 1f)
        if (fireP <= 0f) return

        resolvedTargets.forEach { target ->
            val dx = target.x - crestCenter.x
            val dy = target.y - crestCenter.y
            val len = hypot(dx, dy).coerceAtLeast(1f)
            val nx = -dy / len
            val ny = dx / len
            val endPt = Offset(crestCenter.x + dx * fireP, crestCenter.y + dy * fireP)

            val pulse = 1f + sin((p * 22f).toDouble()).toFloat() * 0.16f
            val outerW = (15f * s * pulse).roundToInt().coerceIn(8, 30)
            val midW = (10f * s * pulse).roundToInt().coerceIn(5, 20)
            val coreW = (4f * s).roundToInt().coerceIn(2, 10)

            PixelVfxDrawingPrimitives.blendThickLine(buffer, crestCenter.x, crestCenter.y, endPt.x, endPt.y, outerW + 3, ink, fade * 0.82f)
            PixelVfxDrawingPrimitives.blendThickLine(buffer, crestCenter.x, crestCenter.y, endPt.x, endPt.y, outerW, primaryColor, fade * 0.92f)
            PixelVfxDrawingPrimitives.blendThickLine(buffer, crestCenter.x, crestCenter.y, endPt.x, endPt.y, midW, secondaryColor, fade * 0.96f)
            PixelVfxDrawingPrimitives.blendThickLine(buffer, crestCenter.x, crestCenter.y, endPt.x, endPt.y, coreW, white, fade)

            // Twin flanking finisher plasma rails
            for (rail in -1..1 step 2) {
                val rOff = (9f * s) * rail
                PixelVfxDrawingPrimitives.blendThickLine(
                    buffer,
                    crestCenter.x + nx * rOff,
                    crestCenter.y + ny * rOff,
                    endPt.x + nx * rOff,
                    endPt.y + ny * rOff,
                    2,
                    secondaryColor,
                    fade * 0.78f,
                )
            }

            // Sliding colossal energy compression collars along beam
            for (collar in 0 until 5) {
                val frac = ((p * 2.4f + collar * 0.2f) % 1f) * fireP
                val cx = crestCenter.x + dx * frac
                val cy = crestCenter.y + dy * frac
                val span = 12f * s
                PixelVfxDrawingPrimitives.blendThickLine(buffer, cx - nx * span, cy - ny * span, cx + nx * span, cy + ny * span, 2, white, fade * 0.88f)
            }

            // Climactic triple concentric shockwaves + starburst crown on target impact
            if (p >= 0.44f) {
                val impP = ((p - 0.44f) / 0.56f).coerceIn(0f, 1f)
                val ringAlpha = fade * (1f - impP * 0.65f)
                PixelVfxDrawingPrimitives.drawStarburst(buffer, target, (24f + impP * 28f) * s, primaryColor, secondaryColor, fade * 0.95f, rays = 10, rotationRad = p * 1.4f)
                PixelVfxDrawingPrimitives.drawRing(buffer, target, (22f + impP * 58f) * s, primaryColor, ringAlpha, steps = 40, thicknessPx = 3, outline = true)
                PixelVfxDrawingPrimitives.drawRing(buffer, target, (14f + impP * 42f) * s, secondaryColor, ringAlpha * 0.92f, steps = 32, thicknessPx = 2, outline = false)
                PixelVfxDrawingPrimitives.drawRing(buffer, target, (8f + impP * 26f) * s, white, ringAlpha, steps = 24, thicknessPx = 2, outline = false)
            }
        }
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}
