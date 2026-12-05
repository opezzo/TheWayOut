package com.example.combat.vfx.pixel

import androidx.compose.ui.geometry.Offset
import com.example.combat.vfx.UltimateCinematicStage
import com.example.combat.vfx.VfxParticleShape
import com.example.combat.vfx.VfxRenderPattern
import com.example.model.UltimateCinematicStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private const val GOLD_ARGB: Int = (255 shl 24) or (255 shl 16) or (213 shl 8) or 79
private const val CYAN_ARGB: Int = (255 shl 24) or (56 shl 16) or (246 shl 8) or 255

/**
 * VFX 08 — Transformation & Morphin Power Activation Pillar (`POWER_ACTIVATION_PILLAR`).
 * Renders a two-pass sky column:
 * - Background pass (`PixelVfxLayer.BEHIND_UNIT`): floor resonance pad + vertical Morphin sky column.
 * - Foreground pass (`PixelVfxLayer.ATTACK_PATTERN`): ascending helical grid rings + coin starburst.
 */
class PixelTransformationPillarEffectInstance(
    override val id: String,
    var footCenter: Offset,
    var targetCenter: Offset,
    var topClampY: Float,
    var primaryColor: Int,
    var secondaryColor: Int,
    var scale: Float = 1.0f,
    val isBackgroundPass: Boolean = false,
    val totalDuration: Float = 1.05f,
    var motifStyle: String = "global_default",
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer =
        if (isBackgroundPass) PixelVfxLayer.BEHIND_UNIT else PixelVfxLayer.ATTACK_PATTERN
    override val priority: Int = if (isBackgroundPass) 5 else 13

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
        newFootCenter: Offset,
        newTargetCenter: Offset,
        newTopClampY: Float,
        newScale: Float = scale,
    ) {
        footCenter = newFootCenter
        targetCenter = newTargetCenter
        topClampY = newTopClampY
        scale = newScale
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = if (totalDuration > 0f) (elapsed / totalDuration).coerceIn(0f, 1f) else 1f
        val fade = PixelVfxDrawingPrimitives.recoveryFade(progress)
        if (fade <= 0.02f) return
        val s = scale.coerceIn(0.65f, 2.4f)
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB

        if (isBackgroundPass) {
            val topY = topClampY.coerceIn(0f, (footCenter.y - 16f).coerceAtLeast(0f))
            val height = (footCenter.y - topY).coerceAtLeast(18f)
            val width = (34f * s * (1.05f - progress * 0.28f)).coerceAtLeast(10f)

            // Outer dark framing & primary energy column
            PixelVfxDrawingPrimitives.blendRect(
                buffer,
                footCenter.x - width * 0.5f - 2f,
                topY,
                2f,
                height,
                ink,
                fade * 0.65f,
            )
            PixelVfxDrawingPrimitives.blendRect(
                buffer,
                footCenter.x + width * 0.5f,
                topY,
                2f,
                height,
                ink,
                fade * 0.65f,
            )
            PixelVfxDrawingPrimitives.blendRect(
                buffer,
                footCenter.x - width * 0.5f,
                topY,
                width,
                height,
                primaryColor,
                fade * 0.36f,
            )
            PixelVfxDrawingPrimitives.blendRect(
                buffer,
                footCenter.x - width * 0.24f,
                topY,
                width * 0.48f,
                height,
                secondaryColor,
                fade * 0.66f,
            )
            PixelVfxDrawingPrimitives.blendRect(
                buffer,
                footCenter.x - 1.5f * s,
                topY,
                3f * s,
                height,
                white,
                fade * 0.88f,
            )

            // Ascending geometric Morphin notches along the column
            for (n in 0 until 5) {
                val frac = ((progress * 1.4f + n * 0.2f) % 1f)
                val ny = footCenter.y - height * frac
                val nw = width * 0.68f
                PixelVfxDrawingPrimitives.blendThickLine(
                    buffer,
                    footCenter.x - nw,
                    ny,
                    footCenter.x + nw,
                    ny,
                    2,
                    secondaryColor,
                    fade * (1f - frac * 0.45f),
                )
            }

            // Ground resonance halo at caster feet
            PixelVfxDrawingPrimitives.drawOvalRing(
                buffer = buffer,
                center = footCenter,
                rx = (24f + progress * 16f) * s,
                ry = (8f + progress * 5f) * s,
                color = primaryColor,
                alpha = fade * 0.85f,
                steps = 28,
                thicknessPx = 2,
                outline = true,
            )
            PixelVfxDrawingPrimitives.drawOvalRing(
                buffer = buffer,
                center = footCenter,
                rx = (13f + progress * 9f) * s,
                ry = (4.5f + progress * 3f) * s,
                color = white,
                alpha = fade * 0.90f,
                steps = 20,
                thicknessPx = 1,
                outline = false,
            )
        } else {
            // Foreground pass: climbing double helix rings & Morphin Coin burst
            val riseSpan = (footCenter.y - targetCenter.y).coerceAtLeast(24f) + 26f * s
            for (r in 0..2) {
                val cycle = ((progress * 1.3f + r * 0.24f) % 1f)
                val ry = footCenter.y - cycle * riseSpan
                val radiusX = (20f + (1f - cycle) * 14f) * s
                PixelVfxDrawingPrimitives.drawOvalRing(
                    buffer = buffer,
                    center = Offset(footCenter.x, ry),
                    rx = radiusX,
                    ry = 5.5f * s,
                    color = if (r % 2 == 0) primaryColor else secondaryColor,
                    alpha = fade * (1f - cycle * 0.35f),
                    steps = 24,
                    thicknessPx = 2,
                    outline = true,
                )
            }

            if (progress in 0.14f..0.88f) {
                val burstP = ((progress - 0.14f) / 0.74f).coerceIn(0f, 1f)
                val burstAlpha = fade * sin(burstP * PI).toFloat().coerceIn(0.2f, 1f)
                PixelVfxDrawingPrimitives.drawStarburst(
                    buffer = buffer,
                    center = targetCenter,
                    radius = (18f + burstP * 26f) * s,
                    primaryColor = primaryColor,
                    secondaryColor = secondaryColor,
                    alpha = burstAlpha,
                    rays = 8,
                    rotationRad = burstP * 1.4f,
                )
            }
        }
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

/**
 * VFX 09 — Lv.50 Ultimate Finisher Nova (`ULTIMATE_FINISHER_NOVA`) rendered through PixelVfxEngine.
 * Differentiates choreography across all 10 [UltimateCinematicStyle] variants using [UltimateCinematicStage].
 */
class PixelUltimateFinisherEffectInstance(
    override val id: String,
    var origin: Offset,
    var targets: List<Offset>,
    val style: UltimateCinematicStyle,
    var primaryColor: Int,
    var secondaryColor: Int,
    var scale: Float = 1.45f,
    val totalDuration: Float = 1.60f,
    var motifStyle: String = "global_default",
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.ATTACK_PATTERN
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

    fun updateAnchors(newOrigin: Offset, newTargets: List<Offset>, newScale: Float = scale) {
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

        val stage = UltimateCinematicStage.at(progress)
        val s = scale.coerceIn(0.8f, 2.6f)
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val resolvedTargets = targets.ifEmpty { listOf(origin) }

        // Caster ignition crest during early stages
        if (progress < 0.55f) {
            val chargeP = (progress / 0.55f).coerceIn(0f, 1f)
            PixelVfxDrawingPrimitives.drawPolygon(
                buffer = buffer,
                center = origin,
                radius = (26f - chargeP * 10f) * s,
                sides = 6,
                color = secondaryColor,
                alpha = fade * 0.78f,
                rotationRad = chargeP * 2.2f,
                thicknessPx = 2,
            )
            PixelVfxDrawingPrimitives.drawStarburst(
                buffer = buffer,
                center = origin,
                radius = (14f + chargeP * 14f) * s,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                alpha = fade * 0.85f,
                rays = 6,
            )
        }

        val execP = ((progress - 0.14f) / 0.54f).coerceIn(0f, 1f)
        if (execP > 0f) {
            resolvedTargets.forEachIndexed { idx, target ->
                val phaseShift = idx * 0.06f
                val localP = (execP - phaseShift).coerceIn(0f, 1f)
                if (localP <= 0f) return@forEachIndexed
                renderStyleAttackOnTarget(buffer, origin, target, s, localP, fade, stage)

                // Universal climactic shockwave rings
                if (progress >= 0.44f) {
                    val waveP = ((progress - 0.44f) / 0.56f).coerceIn(0f, 1f)
                    val waveAlpha = fade * (1f - waveP * 0.88f).coerceIn(0f, 1f)
                    PixelVfxDrawingPrimitives.drawRing(
                        buffer = buffer,
                        center = target,
                        radius = (18f + waveP * 64f) * s,
                        color = primaryColor,
                        alpha = waveAlpha * 0.92f,
                        steps = 36,
                        thicknessPx = 3,
                        outline = true,
                    )
                    PixelVfxDrawingPrimitives.drawRing(
                        buffer = buffer,
                        center = target,
                        radius = (11f + waveP * 44f) * s,
                        color = white,
                        alpha = waveAlpha * 0.85f,
                        steps = 28,
                        thicknessPx = 2,
                        outline = false,
                    )
                    if (stage == UltimateCinematicStage.CLIMACTIC_IMPACT) {
                        PixelVfxDrawingPrimitives.drawStarburst(
                            buffer = buffer,
                            center = target,
                            radius = (34f + waveP * 18f) * s,
                            primaryColor = primaryColor,
                            secondaryColor = secondaryColor,
                            alpha = waveAlpha,
                            rays = 8,
                            rotationRad = 0.25f,
                        )
                    }
                }
            }
        }
    }

    private fun renderStyleAttackOnTarget(
        buffer: PixelVfxBuffer,
        origin: Offset,
        target: Offset,
        s: Float,
        p: Float,
        fade: Float,
        stage: UltimateCinematicStage,
    ) {
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        when (style) {
            UltimateCinematicStyle.CRIMSON_SLASH_NOVA -> {
                val span = 44f * s
                for (arm in -1..1 step 2) {
                    val sx = target.x - span
                    val sy = target.y + arm * span * 0.85f
                    val ex = sx + span * 2f * p
                    val ey = sy - arm * span * 1.7f * p
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, ex, ey, 6, ink, fade * 0.82f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, ex, ey, 4, primaryColor, fade)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, ex, ey, 2, white, fade)
                }
                PixelVfxDrawingPrimitives.drawStarburst(buffer, target, 28f * s * p, primaryColor, GOLD_ARGB, fade, rays = 8)
            }

            UltimateCinematicStyle.EMERALD_DRAGON_STORM -> {
                for (turn in 0..3) {
                    val a0 = turn * 1.55f + p * 6.4f
                    val r0 = (42f * (1f - p * 0.55f)) * s
                    val r1 = r0 * 0.45f
                    val x0 = target.x + cos(a0) * r0
                    val y0 = target.y + sin(a0) * r0
                    val x1 = target.x + cos(a0 + 0.9f) * r1
                    val y1 = target.y + sin(a0 + 0.9f) * r1
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, x0, y0, x1, y1, 4, primaryColor, fade * 0.92f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, x0, y0, x1, y1, 2, white, fade * 0.85f)
                }
                PixelVfxDrawingPrimitives.drawPolygon(buffer, target, (22f + p * 18f) * s, 5, secondaryColor, fade, p * 2.5f, thicknessPx = 2)
            }

            UltimateCinematicStyle.SOLAR_BEAM_ASCENSION -> {
                val topY = (target.y - 120f * s).coerceAtLeast(4f)
                val endY = topY + (target.y - topY) * p
                val beamW = (18f * s).coerceAtLeast(6f)
                PixelVfxDrawingPrimitives.blendRect(buffer, target.x - beamW * 0.5f - 2f, topY, beamW + 4f, endY - topY, ink, fade * 0.7f)
                PixelVfxDrawingPrimitives.blendRect(buffer, target.x - beamW * 0.5f, topY, beamW, endY - topY, primaryColor, fade * 0.9f)
                PixelVfxDrawingPrimitives.blendRect(buffer, target.x - beamW * 0.22f, topY, beamW * 0.44f, endY - topY, white, fade)
                PixelVfxDrawingPrimitives.drawOvalRing(buffer, Offset(target.x, target.y + 8f * s), 30f * s * p, 9f * s * p, secondaryColor, fade, thicknessPx = 2)
            }

            UltimateCinematicStyle.CYBER_JUDGMENT_LOCK -> {
                val boxR = (30f - p * 10f).coerceAtLeast(14f) * s
                PixelVfxDrawingPrimitives.drawPolygon(buffer, target, boxR, 4, primaryColor, fade, rotationRad = PI.toFloat() * 0.25f, thicknessPx = 2)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, origin.x, origin.y, target.x, target.y, 5, primaryColor, fade * 0.9f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, origin.x, origin.y, target.x, target.y, 2, white, fade)
                PixelVfxDrawingPrimitives.drawStarburst(buffer, target, 24f * s * p, CYAN_ARGB, white, fade, rays = 4)
            }

            UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION -> {
                for (slash in 0 until 4) {
                    val localT = ((p * 1.6f) - slash * 0.16f).coerceIn(0f, 1f)
                    if (localT <= 0.05f) continue
                    val angle = -0.9f + slash * 0.62f
                    val dx = cos(angle) * 42f * s
                    val dy = sin(angle) * 42f * s
                    val sx = target.x - dx
                    val sy = target.y - dy
                    val ex = sx + dx * 2f * localT
                    val ey = sy + dy * 2f * localT
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, ex, ey, 4, ink, fade * 0.85f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, ex, ey, 2, if (slash % 2 == 0) primaryColor else secondaryColor, fade)
                }
            }

            UltimateCinematicStyle.ORBITAL_STARLIGHT_STRIKE -> {
                for (node in 0..2) {
                    val a = node * (2f * PI.toFloat() / 3f) + p * 1.1f
                    val sx = target.x + cos(a) * 44f * s
                    val sy = (target.y - 68f * s + sin(a) * 14f * s).coerceAtLeast(4f)
                    PixelVfxDrawingPrimitives.outlineBlock(buffer, sx, sy, 2, GOLD_ARGB, ink, fade)
                    val bx = sx + (target.x - sx) * p
                    val by = sy + (target.y - sy) * p
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, bx, by, 3, primaryColor, fade * 0.9f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, bx, by, 1, white, fade)
                }
            }

            UltimateCinematicStyle.TEMPEST_CYCLONE_CLEAVE -> {
                for (ring in 0..2) {
                    val ry = target.y + (16f - ring * 18f) * s
                    val rx = (22f + ring * 11f) * s * (0.65f + 0.35f * p)
                    PixelVfxDrawingPrimitives.drawOvalRing(
                        buffer = buffer,
                        center = Offset(target.x, ry),
                        rx = rx,
                        ry = rx * 0.28f,
                        color = if (ring % 2 == 0) primaryColor else white,
                        alpha = fade * 0.9f,
                        steps = 24,
                        thicknessPx = 2,
                        outline = true,
                    )
                }
            }

            UltimateCinematicStyle.TIDAL_SANCTUARY_WAVE -> {
                for (arc in 0..2) {
                    val r = (18f + arc * 12f + p * 22f) * s
                    val prev = FloatArray(2)
                    for (step in 0..10) {
                        val a = PI.toFloat() * 1.15f + (step / 10f) * PI.toFloat() * 0.9f
                        val ax = target.x + cos(a) * r
                        val ay = target.y + sin(a) * r * 0.68f
                        if (step > 0) {
                            PixelVfxDrawingPrimitives.blendThickLine(
                                buffer,
                                prev[0],
                                prev[1],
                                ax,
                                ay,
                                if (arc == 0) 4 else 2,
                                if (arc == 2) white else primaryColor,
                                fade * 0.9f,
                            )
                        }
                        prev[0] = ax
                        prev[1] = ay
                    }
                }
            }

            UltimateCinematicStyle.ARCANE_PHOENIX_SIGIL -> {
                // Outstretched twin phoenix wings + inner arcane rune octagon
                for (side in -1..1 step 2) {
                    for (feather in 0..2) {
                        val fy = target.y - (8f + feather * 11f) * s
                        val fx = target.x + side * (22f + feather * 14f) * s * p
                        PixelVfxDrawingPrimitives.blendThickLine(buffer, target.x, target.y, fx, fy, 4, ink, fade * 0.72f)
                        PixelVfxDrawingPrimitives.blendThickLine(
                            buffer,
                            target.x,
                            target.y,
                            fx,
                            fy,
                            2,
                            if (feather == 2) white else primaryColor,
                            fade,
                        )
                    }
                }
                PixelVfxDrawingPrimitives.drawPolygon(buffer, target, 24f * s, 8, secondaryColor, fade, p * 1.8f, thicknessPx = 2)
            }

            UltimateCinematicStyle.TURBO_REDLINE_BLITZ -> {
                val dx = target.x - origin.x
                val dy = target.y - origin.y
                val ex = origin.x + dx * p
                val ey = origin.y + dy * p
                PixelVfxDrawingPrimitives.blendThickLine(buffer, origin.x, origin.y, ex, ey, 5, ink, fade * 0.75f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, origin.x, origin.y, ex, ey, 3, primaryColor, fade * 0.92f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, origin.x, origin.y, ex, ey, 1, white, fade)
                // Mach shock rings along blitz path
                val len = hypot(dx, dy).coerceAtLeast(1f)
                val nx = -dy / len
                val ny = dx / len
                for (m in 1..3) {
                    val t = (p * m / 3f).coerceIn(0.15f, 0.95f)
                    val cx = origin.x + dx * t
                    val cy = origin.y + dy * t
                    val span = (12f + m * 4f) * s
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, cx - nx * span, cy - ny * span, cx + nx * span, cy + ny * span, 2, secondaryColor, fade * 0.85f)
                }
                if (stage == UltimateCinematicStage.CLIMACTIC_IMPACT || p >= 0.7f) {
                    PixelVfxDrawingPrimitives.drawStarburst(buffer, target, 28f * s, primaryColor, white, fade, rays = 6)
                }
            }
        }
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

/**
 * PixelVfxEngine backdrop renderer for [com.example.combat.UltimateCinematicOverlay].
 * Renders crisp pixel-snapped speed rays and style-specific accents into a reusable
 * [PixelVfxBuffer] clamped cleanly between HUD banners (`safeBandTop..safeBandBottom`).
 */
object PixelUltimateCinematicBackdropRenderer {

    private fun sheetsForStyle(
        style: UltimateCinematicStyle,
        rangerId: String?,
        suitFormId: String?,
    ): Pair<String, String> {
        if (rangerId == "time_force_pink" || suitFormId?.contains("time_force_pink") == true) {
            return PixelVfxAssetLibrary.TF_CLOCK_STRIKE to PixelVfxAssetLibrary.GD_LIGHTSTREAKS
        }
        if (rangerId == "mystic_red" || suitFormId?.contains("mystic_red") == true) {
            return PixelVfxAssetLibrary.AL_MAGIC_SIGIL to PixelVfxAssetLibrary.AL_FLAME_PLUME
        }
        return when (style) {
            UltimateCinematicStyle.CRIMSON_SLASH_NOVA ->
                PixelVfxAssetLibrary.AL_CIRCLE_RING to PixelVfxAssetLibrary.GA_BLAZING_COMBO
            UltimateCinematicStyle.EMERALD_DRAGON_STORM ->
                PixelVfxAssetLibrary.GD_VORTEX to PixelVfxAssetLibrary.AL_FLAME_PLUME
            UltimateCinematicStyle.CYBER_JUDGMENT_LOCK ->
                PixelVfxAssetLibrary.AL_CIRCLE_RING to PixelVfxAssetLibrary.GD_LIGHTSTREAKS
            UltimateCinematicStyle.TEMPEST_CYCLONE_CLEAVE ->
                PixelVfxAssetLibrary.AL_TWIRL_VORTEX to PixelVfxAssetLibrary.AL_SLASH_SCRATCH
            UltimateCinematicStyle.TIDAL_SANCTUARY_WAVE ->
                PixelVfxAssetLibrary.GD_WAVY_BLUE to PixelVfxAssetLibrary.AL_CIRCLE_RING
            UltimateCinematicStyle.ARCANE_PHOENIX_SIGIL ->
                PixelVfxAssetLibrary.AL_MAGIC_SIGIL to PixelVfxAssetLibrary.AL_FLAME_PLUME
            UltimateCinematicStyle.SOLAR_BEAM_ASCENSION ->
                PixelVfxAssetLibrary.AL_FLARE_LIGHT to PixelVfxAssetLibrary.AL_SPOTLIGHT_BEAM
            UltimateCinematicStyle.ORBITAL_STARLIGHT_STRIKE ->
                PixelVfxAssetLibrary.AL_STAR_GLINT to PixelVfxAssetLibrary.GD_STAR_EXPLOSION
            UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION ->
                PixelVfxAssetLibrary.GD_WAVY_PURPLE to PixelVfxAssetLibrary.AL_SLASH_SCRATCH
            UltimateCinematicStyle.TURBO_REDLINE_BLITZ ->
                PixelVfxAssetLibrary.GD_FIRE_RING to PixelVfxAssetLibrary.GD_LIGHTSTREAKS
        }
    }

    fun renderBackdrop(
        buffer: PixelVfxBuffer,
        style: UltimateCinematicStyle,
        primaryColor: Int,
        accentColor: Int,
        progress: Float,
        stage: UltimateCinematicStage,
        context: android.content.Context? = null,
        rangerId: String? = null,
        suitFormId: String? = null,
    ) {
        buffer.clear(0)
        val p = progress.coerceIn(0f, 1f)
        val w = buffer.width.toFloat()
        val h = buffer.height.toFloat()
        if (w <= 4f || h <= 4f) return

        val cx = w * 0.5f
        val cy = h * 0.48f
        val safeSpan = min(w, h)
        val maxR = safeSpan * 0.48f
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB
        val isMysticRed = rangerId == "mystic_red" || suitFormId?.contains("mystic_red") == true
        val effPrimary = if (isMysticRed) (0xFFFF4500.toInt()) else primaryColor
        val effAccent = if (isMysticRed) (0xFFFFC107.toInt()) else accentColor

        // 1. Stepped radial speed rays (strictly proportional to uniform safeSpan so rays never stretch)
        val rayCount = when (style) {
            UltimateCinematicStyle.ORBITAL_STARLIGHT_STRIKE,
            UltimateCinematicStyle.SOLAR_BEAM_ASCENSION,
            -> 20
            UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION,
            UltimateCinematicStyle.ARCANE_PHOENIX_SIGIL,
            -> 14
            else -> 16
        }
        val stageGain = if (stage == UltimateCinematicStage.CLIMACTIC_IMPACT || stage == UltimateCinematicStage.ATTACK_EXECUTION) 1.12f else 0.92f
        for (i in 0 until rayCount) {
            val angle = (i.toFloat() / rayCount) * 2f * PI.toFloat() + p * 1.15f
            val innerR = maxR * (0.24f + 0.06f * sin(p * 8f + i))
            val outerR = maxR * (0.72f + 0.26f * ((p * 2f + i * 0.11f) % 1f)) * stageGain.coerceAtMost(1.05f)
            val sx = cx + cos(angle) * innerR
            val sy = cy + sin(angle) * innerR
            val ex = cx + cos(angle) * outerR
            val ey = cy + sin(angle) * outerR
            val col = if (i % 2 == 0) effPrimary else effAccent
            PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, ex, ey, if (i % 3 == 0) 3 else 2, ink, 0.52f)
            PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, ex, ey, if (i % 3 == 0) 2 else 1, col, if (i % 2 == 0) 0.52f else 0.42f)
        }

        // 2. Composite 16-frame 96x96 HD VFX sprite sheets at exact 1:1 square aspect ratio with Ranger theme color grading
        if (context != null && p in 0.06f..0.94f) {
            val (backdropKey, burstKey) = sheetsForStyle(style, rangerId, suitFormId)
            val sigilGrade = PixelVfxColorGrade(
                primaryArgb = if (isMysticRed) effAccent else effPrimary,
                secondaryArgb = if (isMysticRed) effPrimary else effAccent,
                glowArgb = white,
                strength = 0.84f,
            )
            val burstGrade = PixelVfxColorGrade(
                primaryArgb = effPrimary,
                secondaryArgb = effAccent,
                glowArgb = white,
                strength = 0.84f,
            )

            val backdropSheet = PixelVfxAssetLibrary.getSheet(backdropKey, context)
            if (backdropSheet != null) {
                val sheetP = ((p - 0.06f) / 0.88f).coerceIn(0f, 1f)
                val frameIdx = (sheetP * backdropSheet.totalFrames).toInt().coerceIn(0, (backdropSheet.totalFrames - 1).coerceAtLeast(0))
                val targetRadiusPx = safeSpan * (0.34f + 0.08f * sin(sheetP * PI.toFloat()))
                val uniformScale = (targetRadiusPx * 2f) / backdropSheet.frameWidth.coerceAtLeast(1).toFloat()
                val alphaEnv = when {
                    p < 0.16f -> ((p - 0.06f) / 0.10f).coerceIn(0f, 1f) * 0.88f
                    p > 0.82f -> ((0.94f - p) / 0.12f).coerceIn(0f, 1f) * 0.88f
                    else -> 0.88f
                }
                backdropSheet.blitTransformedCentered(
                    buffer = buffer,
                    frameIndex = frameIdx,
                    centerX = cx,
                    centerY = cy,
                    scaleX = uniformScale,
                    scaleY = uniformScale,
                    rotationRad = if (backdropKey == PixelVfxAssetLibrary.AL_MAGIC_SIGIL || backdropKey == PixelVfxAssetLibrary.AL_TWIRL_VORTEX) p * 0.65f else 0f,
                    blend = PixelVfxSpriteBlend.ADDITIVE,
                    alpha = alphaEnv,
                    colorGrade = sigilGrade,
                )
            }

            if (p >= 0.18f) {
                val burstSheet = PixelVfxAssetLibrary.getSheet(burstKey, context)
                if (burstSheet != null) {
                    val burstP = ((p - 0.18f) / 0.72f).coerceIn(0f, 1f)
                    val frameIdx = (burstP * burstSheet.totalFrames).toInt().coerceIn(0, (burstSheet.totalFrames - 1).coerceAtLeast(0))
                    val targetRadiusPx = safeSpan * (0.38f + 0.10f * burstP)
                    val uniformScale = (targetRadiusPx * 2f) / burstSheet.frameWidth.coerceAtLeast(1).toFloat()
                    val alphaEnv = if (p > 0.80f) ((0.92f - p) / 0.12f).coerceIn(0f, 1f) * 0.92f else 0.92f
                    burstSheet.blitTransformedCentered(
                        buffer = buffer,
                        frameIndex = frameIdx,
                        centerX = cx,
                        centerY = cy,
                        scaleX = uniformScale,
                        scaleY = uniformScale,
                        rotationRad = 0f,
                        blend = PixelVfxSpriteBlend.ADDITIVE,
                        alpha = alphaEnv,
                        colorGrade = burstGrade,
                    )
                }
            }
        }

        // 3. Style-distinct foreground accent clusters strictly between top/bottom HUD banners
        val safeBandTop = h * 0.22f
        val safeBandBottom = h * 0.76f
        when (style) {
            UltimateCinematicStyle.CYBER_JUDGMENT_LOCK,
            UltimateCinematicStyle.ORBITAL_STARLIGHT_STRIKE,
            -> {
                val beamH = (safeSpan * (0.045f + 0.075f * p)).coerceIn(3f, safeSpan * 0.12f)
                val top = (cy - beamH * 0.5f).coerceIn(safeBandTop, safeBandBottom - beamH)
                PixelVfxDrawingPrimitives.blendRect(buffer, 0f, top - 1f, w, beamH + 2f, ink, 0.70f)
                PixelVfxDrawingPrimitives.blendRect(buffer, 0f, top, w, beamH, effPrimary, 0.54f)
                PixelVfxDrawingPrimitives.blendRect(buffer, 0f, top + beamH * 0.38f, w, (beamH * 0.24f).coerceAtLeast(1f), white, 0.80f)
            }

            UltimateCinematicStyle.SHADOW_PHANTOM_EXECUTION,
            UltimateCinematicStyle.TEMPEST_CYCLONE_CLEAVE,
            -> {
                for (sIdx in 0 until 5) {
                    val t = ((p * 2.0f) - sIdx * 0.14f).coerceIn(0f, 1f)
                    if (t in 0.05f..0.95f) {
                        val yStart = safeBandTop + (safeBandBottom - safeBandTop) * ((sIdx * 0.23f) % 1f)
                        val yEnd = safeBandBottom - (yStart - safeBandTop)
                        val xStart = cx - safeSpan * 0.38f
                        val xEnd = xStart + (safeSpan * 0.76f) * t
                        val yTip = yStart + (yEnd - yStart) * t
                        val alpha = (1f - t) * 0.88f
                        PixelVfxDrawingPrimitives.blendThickLine(buffer, xStart, yStart, xEnd, yTip, 3, ink, alpha * 0.80f)
                        PixelVfxDrawingPrimitives.blendThickLine(buffer, xStart, yStart, xEnd, yTip, 1, if (sIdx % 2 == 0) white else effPrimary, alpha)
                    }
                }
            }

            else -> {
                for (i in 0 until 12) {
                    val a = (i * 30.0 + p * 165.0) * PI / 180.0
                    val dist = maxR * (0.44f + (i % 3) * 0.13f + p * 0.14f)
                    val sx = cx + (cos(a) * dist).toFloat()
                    val sy = (cy + (sin(a) * dist).toFloat()).coerceIn(safeBandTop, safeBandBottom)
                    val col = when {
                        i % 3 == 0 -> white
                        i % 2 == 0 -> effAccent
                        else -> effPrimary
                    }
                    PixelVfxDrawingPrimitives.outlineBlock(buffer, sx, sy, 1, col, ink, 0.90f)
                }
                if (style == UltimateCinematicStyle.ARCANE_PHOENIX_SIGIL || style == UltimateCinematicStyle.SOLAR_BEAM_ASCENSION) {
                    PixelVfxDrawingPrimitives.drawPolygon(buffer, Offset(cx, cy), maxR * 0.36f, 6, effAccent, 0.55f, p * 1.4f, thicknessPx = 1, outline = true)
                }
            }
        }
    }
}

/**
 * PixelVfxEngine starburst cross-glint renderer for [com.example.combat.CombatHitStopFlashOverlay].
 */
object PixelHitStopFlashRenderer {
    fun renderCrossGlint(
        buffer: PixelVfxBuffer,
        cx: Float,
        cy: Float,
        safeSpan: Float,
        flashColorArgb: Int,
    ) {
        buffer.clear(0)
        val armHalf = (safeSpan * 0.16f).coerceIn(16f, 110f)
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB
        val stepPx = (safeSpan / 110f).coerceIn(1f, 4f)

        // Primary diagonal cross-glint
        val steps = 12
        for (s in -steps..steps) {
            val frac = s.toFloat() / steps
            val taperRadius = if (abs(s) <= 3) 2 else if (abs(s) <= 7) 1 else 0
            val hx = cx + frac * armHalf
            val hy = cy + frac * armHalf * 0.34f
            val col = if (abs(s) <= 3) white else GOLD_ARGB
            PixelVfxDrawingPrimitives.outlineBlock(buffer, hx, hy, taperRadius.coerceAtLeast(1), col, ink, if (abs(s) <= 3) 0.94f else 0.88f)
        }
        // Subtle vertical glint needle for crisp anime/SNES hit-stop punch
        val vertHalf = armHalf * 0.42f
        PixelVfxDrawingPrimitives.blendThickLine(buffer, cx, cy - vertHalf, cx, cy + vertHalf, 3, ink, 0.72f)
        PixelVfxDrawingPrimitives.blendThickLine(buffer, cx, cy - vertHalf, cx, cy + vertHalf, 1, flashColorArgb, 0.85f)
        PixelVfxDrawingPrimitives.drawRing(buffer, Offset(cx, cy), (stepPx * 5f).coerceAtLeast(6f), white, 0.72f, steps = 16, thicknessPx = 1, outline = false)
    }
}

/**
 * VFX 01/13 — Ground Fracture, Dust Slam, Blunt Crush & Aftermath Smoke/Embers
 * (`BATTLEFIELD_CRACK_RESIDUE`, non-Zord `GROUND_DUST_SLAM`, `BLUNT_CRUSH_WAVE`, `BATTLEFIELD_SMOKE_EMBERS`).
 * Keeps Zord `GROUND_DUST_SLAM` out of Phase 3D (deferred to Phase 3E).
 */
class PixelBattlefieldResidueEffectInstance(
    override val id: String,
    var origin: Offset,
    var targets: List<Offset>,
    val pattern: VfxRenderPattern,
    var primaryColor: Int,
    var secondaryColor: Int,
    var scale: Float = 1.0f,
    var footOffsetY: Float = 28f,
    var safeBottomY: Float = 360f,
    val isBackgroundPass: Boolean = false,
    val totalDuration: Float = 1.0f,
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = when {
        isBackgroundPass -> PixelVfxLayer.BACKGROUND_FLOOR
        pattern == VfxRenderPattern.BATTLEFIELD_SMOKE_EMBERS -> PixelVfxLayer.FOREGROUND_PARTICLES
        else -> PixelVfxLayer.ATTACK_PATTERN
    }
    override val priority: Int = if (isBackgroundPass) 3 else 11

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
        newFootOffsetY: Float = footOffsetY,
        newSafeBottomY: Float = safeBottomY,
    ) {
        origin = newOrigin
        if (newTargets.isNotEmpty()) {
            targets = newTargets
        }
        scale = newScale
        footOffsetY = newFootOffsetY
        safeBottomY = newSafeBottomY
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = if (totalDuration > 0f) (elapsed / totalDuration).coerceIn(0f, 1f) else 1f
        val fade = PixelVfxDrawingPrimitives.recoveryFade(progress)
        if (fade <= 0.02f) return
        val s = scale.coerceIn(0.65f, 2.3f)
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB
        val resolvedTargets = targets.ifEmpty { listOf(origin) }

        if (isBackgroundPass) {
            val spread = 34f * s * (0.45f + progress * 0.55f)
            resolvedTargets.forEach { target ->
                val footY = (target.y + footOffsetY).coerceAtMost(safeBottomY)
                val center = Offset(target.x, footY)
                // Crater floor ring
                PixelVfxDrawingPrimitives.drawOvalRing(buffer, center, spread * 0.72f, spread * 0.24f, ink, fade * 0.52f, thicknessPx = 3)
                PixelVfxDrawingPrimitives.drawOvalRing(buffer, center, spread * 0.46f, spread * 0.15f, secondaryColor, fade * 0.65f, thicknessPx = 1)
                // 5 branched seismic fissure lines
                for (i in 0 until 5) {
                    val a = i * (2.0 * PI / 5.0) + 0.4
                    val ex = center.x + (cos(a) * spread).toFloat()
                    val ey = center.y + (sin(a) * spread * 0.36f).toFloat()
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x, center.y, ex, ey, 3, ink, fade * 0.68f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x, center.y, ex, ey, 1, secondaryColor, fade * 0.82f)
                }
                // Warm ground dust clusters
                for (d in -1..1) {
                    PixelVfxDrawingPrimitives.outlineBlock(
                        buffer,
                        center.x + d * spread * 0.42f,
                        center.y - progress * 8f * s,
                        (1.4f * s).roundToInt().coerceAtLeast(1),
                        primaryColor,
                        ink,
                        fade * 0.70f,
                    )
                }
            }
            return
        }

        when (pattern) {
            VfxRenderPattern.BATTLEFIELD_SMOKE_EMBERS -> {
                resolvedTargets.forEach { target ->
                    for (puff in 0 until 6) {
                        val frac = ((progress + puff * 0.13f) % 1f)
                        val px = target.x + sin((puff * 1.9f + progress * 3f).toDouble()).toFloat() * 18f * s
                        val py = target.y + (8f - frac * 40f) * s
                        val pAlpha = fade * (1f - frac * 0.75f)
                        PixelVfxDrawingPrimitives.drawDisc(buffer, Offset(px, py), (3.5f + (puff % 2) * 1.5f) * s, ink, pAlpha * 0.38f)
                        PixelVfxDrawingPrimitives.drawDisc(buffer, Offset(px, py - 0.5f), (2.5f + (puff % 2) * 1.2f) * s, primaryColor, pAlpha * 0.68f)
                        // Glowing drifting ember paired with smoke plume
                        PixelVfxDrawingPrimitives.outlineBlock(buffer, px + (if (puff % 2 == 0) 6f else -6f) * s, py - 4f * s, 1, secondaryColor, ink, pAlpha * 0.92f)
                    }
                }
            }

            VfxRenderPattern.BLUNT_CRUSH_WAVE,
            VfxRenderPattern.GROUND_DUST_SLAM,
            -> {
                resolvedTargets.forEach { target ->
                    val shockR = (16f + progress * 32f) * s
                    PixelVfxDrawingPrimitives.drawOvalRing(buffer, Offset(target.x, target.y + 8f * s), shockR, shockR * 0.40f, primaryColor, fade * 0.88f, thicknessPx = 2, outline = true)
                    PixelVfxDrawingPrimitives.drawStarburst(buffer, target, (14f + progress * 22f) * s, primaryColor, secondaryColor, fade * 0.88f, rays = 6)
                    // Debris blocks hopping off impact point
                    for (d in -2..2) {
                        if (d == 0) continue
                        val arcY = -sin(progress * PI).toFloat() * 18f * s
                        val rx = target.x + d * (8f + progress * 16f) * s
                        val ry = target.y + 8f * s + arcY
                        PixelVfxDrawingPrimitives.outlineBlock(buffer, rx, ry, 1, if (d % 2 == 0) secondaryColor else white, ink, fade)
                    }
                }
            }

            else -> {
                resolvedTargets.forEach { target ->
                    PixelVfxDrawingPrimitives.drawStarburst(buffer, target, (14f + progress * 20f) * s, primaryColor, secondaryColor, fade * 0.8f, rays = 6)
                }
            }
        }
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

/**
 * VFX 14 — Finishing & Victory Presentations (`TARGET_DEFEAT_DISSOLVE`, `VICTORY_CELEBRATION_BURST`).
 */
class PixelFinishingEffectInstance(
    override val id: String,
    var origin: Offset,
    var targets: List<Offset>,
    val isVictory: Boolean,
    var primaryColor: Int,
    var secondaryColor: Int,
    var scale: Float = 1.0f,
    val totalDuration: Float = 1.2f,
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.ATTACK_PATTERN
    override val priority: Int = 12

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
        if (newTargets.isNotEmpty()) {
            targets = newTargets
        }
        scale = newScale
    }

    override fun render(buffer: PixelVfxBuffer) {
        val progress = if (totalDuration > 0f) (elapsed / totalDuration).coerceIn(0f, 1f) else 1f
        val fade = PixelVfxDrawingPrimitives.recoveryFade(progress)
        if (fade <= 0.02f) return
        val s = scale.coerceIn(0.7f, 2.2f)
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB
        val resolvedTargets = targets.ifEmpty { listOf(origin) }

        resolvedTargets.forEachIndexed { idx, center ->
            if (isVictory) {
                // Morphin victory firework starbursts & rising golden confetti cubes
                val localP = (progress - idx * 0.05f).coerceIn(0f, 1f)
                if (localP <= 0.02f) return@forEachIndexed
                PixelVfxDrawingPrimitives.drawStarburst(
                    buffer = buffer,
                    center = Offset(center.x, center.y - 18f * s * localP),
                    radius = (16f + localP * 32f) * s,
                    primaryColor = primaryColor,
                    secondaryColor = secondaryColor,
                    alpha = fade * 0.90f,
                    rays = 8,
                    rotationRad = localP * 1.2f,
                )
                for (i in 0 until 12) {
                    val a = i * (2.0 * PI / 12.0) + localP * 1.3
                    val dist = (10f + localP * 48f) * s
                    val px = center.x + (cos(a) * dist).toFloat()
                    val py = center.y + (sin(a) * dist).toFloat() - localP * 24f * s
                    val col = when {
                        i % 3 == 0 -> white
                        i % 2 == 0 -> primaryColor
                        else -> secondaryColor
                    }
                    PixelVfxDrawingPrimitives.outlineBlock(buffer, px, py, 1, col, ink, fade)
                }
            } else {
                // Target defeat pixel disintegration & upward dissolution stream
                if (progress < 0.45f) {
                    PixelVfxDrawingPrimitives.drawStarburst(buffer, center, (12f + progress * 24f) * s, secondaryColor, white, fade, rays = 6)
                }
                for (row in -2..2) {
                    for (colIdx in -1..1) {
                        val seedPhase = ((row + 3) * 0.19f + (colIdx + 2) * 0.13f) % 1f
                        val drift = ((progress + seedPhase * 0.25f) * 1.15f).coerceIn(0f, 1f)
                        val bx = center.x + colIdx * (10f + drift * 22f) * s
                        val by = center.y + row * 8f * s - drift * 28f * s
                        val bAlpha = fade * (1f - drift * 0.72f)
                        if (bAlpha > 0.08f) {
                            val blockCol = if ((row + colIdx) % 2 == 0) primaryColor else secondaryColor
                            PixelVfxDrawingPrimitives.outlineBlock(buffer, bx, by, 1, blockCol, ink, bAlpha)
                        }
                    }
                }
            }
        }
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}
