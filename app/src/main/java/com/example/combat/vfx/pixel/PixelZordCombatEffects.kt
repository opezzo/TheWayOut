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
 * VFX 11 — Individual Zord Combat Effects rendered authoritatively through PixelVfxEngine:
 * - `GROUND_DUST_SLAM` (`vfx_zord_mechanical_strike`, background seismic crater + foreground heavy smash)
 * - `ZORD_MECHANICAL_CANNON` (`vfx_zord_energy_cannon`, collimated mecha cannon beam)
 * - `ZORD_MISSILE_SALVO` (`vfx_zord_missile_salvo`, Dragonzord/mecha missile arcs & detonations)
 * - `ZORD_COMPONENT_BREAK_SPARKS` (`vfx_zord_component_break`, snapping arcs & armor plate shards)
 */
class PixelZordMechanicalEffectInstance(
    override val id: String,
    var origin: Offset,
    var targets: List<Offset>,
    val pattern: VfxRenderPattern,
    var primaryColor: Int,
    var secondaryColor: Int,
    var scale: Float = 1.32f,
    var footOffsetY: Float = 38f,
    var safeBottomY: Float = 360f,
    val isBackgroundPass: Boolean = false,
    val totalDuration: Float = 1.04f,
    var particleShape: VfxParticleShape = VfxParticleShape.MECHANICAL_SPARK,
    var motifStyle: String = "zord_generic",
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = when {
        isBackgroundPass -> PixelVfxLayer.BACKGROUND_FLOOR
        pattern == VfxRenderPattern.ZORD_MECHANICAL_CANNON ||
            pattern == VfxRenderPattern.ZORD_MISSILE_SALVO -> PixelVfxLayer.PROJECTILE_BEAM
        pattern == VfxRenderPattern.ZORD_COMPONENT_BREAK_SPARKS -> PixelVfxLayer.IMPACT_FLASH
        else -> PixelVfxLayer.ATTACK_PATTERN
    }
    override val priority: Int = if (isBackgroundPass) 4 else 15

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
        val s = scale.coerceIn(0.75f, 2.6f)
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB
        val resolvedTargets = targets.ifEmpty { listOf(origin) }

        if (isBackgroundPass) {
            // Heavy Zord ground crater, dual seismic ovals, and radial fault fissures
            val spread = 46f * s * (0.42f + progress * 0.58f)
            resolvedTargets.forEach { target ->
                val footY = (target.y + footOffsetY).coerceAtMost(safeBottomY)
                val center = Offset(target.x, footY)
                PixelVfxDrawingPrimitives.drawOvalRing(buffer, center, spread * 0.88f, spread * 0.28f, ink, fade * 0.62f, steps = 32, thicknessPx = 4)
                PixelVfxDrawingPrimitives.drawOvalRing(buffer, center, spread * 0.72f, spread * 0.23f, primaryColor, fade * 0.75f, steps = 28, thicknessPx = 2)
                PixelVfxDrawingPrimitives.drawOvalRing(buffer, center, spread * 0.44f, spread * 0.14f, secondaryColor, fade * 0.78f, steps = 22, thicknessPx = 1)
                for (i in 0 until 7) {
                    val a = i * (2.0 * PI / 7.0) + 0.25
                    val ex = center.x + (cos(a) * spread).toFloat()
                    val ey = center.y + (sin(a) * spread * 0.38f).toFloat()
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x, center.y, ex, ey, 4, ink, fade * 0.72f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, center.x, center.y, ex, ey, 2, secondaryColor, fade * 0.85f)
                }
            }
            return
        }

        when (pattern) {
            VfxRenderPattern.ZORD_MECHANICAL_CANNON -> renderMechanicalCannon(buffer, resolvedTargets, progress, fade, s, ink, white)
            VfxRenderPattern.ZORD_MISSILE_SALVO -> renderMissileSalvo(buffer, resolvedTargets, progress, fade, s, ink, white)
            VfxRenderPattern.ZORD_COMPONENT_BREAK_SPARKS -> renderComponentBreak(buffer, resolvedTargets, progress, fade, s, ink, white)
            else -> renderHeavyMechanicalSlam(buffer, resolvedTargets, progress, fade, s, ink, white)
        }
    }

    private fun renderHeavyMechanicalSlam(
        buffer: PixelVfxBuffer,
        resolvedTargets: List<Offset>,
        p: Float,
        fade: Float,
        s: Float,
        ink: Int,
        white: Int,
    ) {
        val strikeP = (p / 0.45f).coerceIn(0f, 1f)
        resolvedTargets.forEach { target ->
            // Heavy vertical mechanical pile-driver impact wedge above target
            if (strikeP > 0f && p < 0.78f) {
                val topY = target.y - 44f * s * (1f - strikeP * 0.35f)
                val slamAlpha = fade * (1f - ((p - 0.35f).coerceAtLeast(0f) / 0.43f)).coerceIn(0f, 1f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, target.x, topY, target.x, target.y, (10f * s).roundToInt().coerceIn(6, 20), ink, slamAlpha * 0.78f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, target.x, topY, target.x, target.y, (7f * s).roundToInt().coerceIn(4, 14), primaryColor, slamAlpha * 0.92f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, target.x, topY, target.x, target.y, (3f * s).roundToInt().coerceIn(2, 6), white, slamAlpha)
            }
            // Colossal horizontal shockwave & rising steel/concrete chunks
            val ringR = (22f + p * 44f) * s
            PixelVfxDrawingPrimitives.drawOvalRing(buffer, Offset(target.x, target.y + 12f * s), ringR, ringR * 0.36f, primaryColor, fade * 0.92f, steps = 32, thicknessPx = 3, outline = true)
            PixelVfxDrawingPrimitives.drawStarburst(buffer, target, (18f + p * 26f) * s, primaryColor, secondaryColor, fade * 0.90f, rays = 8, rotationRad = p * 0.8f)

            for (d in -3..3) {
                if (d == 0) continue
                val hop = sin(p * PI).toFloat() * (20f + kotlin.math.abs(d) * 4f) * s
                val rx = target.x + d * (9f + p * 16f) * s
                val ry = target.y + 10f * s - hop
                PixelVfxDrawingPrimitives.outlineBlock(buffer, rx, ry, (1.4f * s).roundToInt().coerceIn(1, 3), if (d % 2 == 0) secondaryColor else primaryColor, ink, fade * 0.94f)
            }
        }
    }

    private fun renderMechanicalCannon(
        buffer: PixelVfxBuffer,
        resolvedTargets: List<Offset>,
        p: Float,
        fade: Float,
        s: Float,
        ink: Int,
        white: Int,
    ) {
        // Muzzle weapon lock & barrel charge ring on Zord origin
        val dirX = if ((resolvedTargets.firstOrNull()?.x ?: origin.x) >= origin.x) 1f else -1f
        val muzzleOrigin = Offset(origin.x + dirX * 14f * s, origin.y - 4f * s)
        PixelVfxDrawingPrimitives.drawPolygon(buffer, muzzleOrigin, (10f + sin(p * PI).toFloat() * 5f) * s, 6, primaryColor, fade * 0.92f, rotationRad = p * 2.5f, thicknessPx = 2, outline = true)
        PixelVfxDrawingPrimitives.drawRing(buffer, muzzleOrigin, 6f * s, white, fade * 0.95f, steps = 16, thicknessPx = 2, outline = false)

        resolvedTargets.forEach { target ->
            val dx = target.x - muzzleOrigin.x
            val dy = target.y - muzzleOrigin.y
            val reachP = (p / 0.42f).coerceIn(0.08f, 1f)
            val beamEnd = Offset(muzzleOrigin.x + dx * reachP, muzzleOrigin.y + dy * reachP)
            val pulseW = 1f + sin((p * 18f).toDouble()).toFloat() * 0.14f
            val outerW = (11f * s * pulseW).roundToInt().coerceIn(6, 24)
            val midW = (7f * s * pulseW).roundToInt().coerceIn(4, 16)
            val coreW = (3f * s).roundToInt().coerceIn(2, 8)

            PixelVfxDrawingPrimitives.blendThickLine(buffer, muzzleOrigin.x, muzzleOrigin.y, beamEnd.x, beamEnd.y, outerW + 2, ink, fade * 0.80f)
            PixelVfxDrawingPrimitives.blendThickLine(buffer, muzzleOrigin.x, muzzleOrigin.y, beamEnd.x, beamEnd.y, outerW, primaryColor, fade * 0.92f)
            PixelVfxDrawingPrimitives.blendThickLine(buffer, muzzleOrigin.x, muzzleOrigin.y, beamEnd.x, beamEnd.y, midW, secondaryColor, fade * 0.95f)
            PixelVfxDrawingPrimitives.blendThickLine(buffer, muzzleOrigin.x, muzzleOrigin.y, beamEnd.x, beamEnd.y, coreW, white, fade)

            // Mechanical energy capacitor rings sliding down the barrel beam
            val len = hypot(dx, dy).coerceAtLeast(1f)
            val nx = -dy / len
            val ny = dx / len
            for (ring in 0 until 4) {
                val frac = ((p * 2.1f + ring * 0.25f) % 1f) * reachP
                val rx = muzzleOrigin.x + dx * frac
                val ry = muzzleOrigin.y + dy * frac
                val rSpan = 9f * s
                PixelVfxDrawingPrimitives.blendThickLine(buffer, rx - nx * rSpan, ry - ny * rSpan, rx + nx * rSpan, ry + ny * rSpan, 2, white, fade * 0.85f)
            }

            if (reachP >= 0.68f) {
                val impP = ((p - 0.28f) / 0.72f).coerceIn(0f, 1f)
                PixelVfxDrawingPrimitives.drawStarburst(buffer, target, (18f + impP * 24f) * s, primaryColor, secondaryColor, fade, rays = 8, rotationRad = p * 1.4f)
                PixelVfxDrawingPrimitives.drawRing(buffer, target, (16f + impP * 34f) * s, secondaryColor, fade * (1f - impP * 0.65f), steps = 28, thicknessPx = 2, outline = true)
            }
        }
    }

    private fun renderMissileSalvo(
        buffer: PixelVfxBuffer,
        resolvedTargets: List<Offset>,
        p: Float,
        fade: Float,
        s: Float,
        ink: Int,
        white: Int,
    ) {
        val missileCount = 6
        val bankOrigin = Offset(origin.x + 8f * s, origin.y - 14f * s)
        for (m in 0 until missileCount) {
            val target = resolvedTargets[m % resolvedTargets.size]
            val launchOffset = m * 0.085f
            val localP = ((p - launchOffset) / 0.56f).coerceIn(0f, 1f)
            if (p < launchOffset) continue

            val arcLift = (18f + (m % 3) * 14f) * s
            val lateralSpread = (m - (missileCount - 1) * 0.5f) * 8f * s
            val targetPt = Offset(target.x + lateralSpread * 0.7f, target.y + ((m % 2) * 2 - 1) * 6f * s)

            if (localP < 1f) {
                val mx = bankOrigin.x + (targetPt.x - bankOrigin.x) * localP
                val my = bankOrigin.y + (targetPt.y - bankOrigin.y) * localP - sin(localP * PI).toFloat() * arcLift
                val prevT = (localP - 0.14f).coerceAtLeast(0f)
                val tx = bankOrigin.x + (targetPt.x - bankOrigin.x) * prevT
                val ty = bankOrigin.y + (targetPt.y - bankOrigin.y) * prevT - sin(prevT * PI).toFloat() * arcLift

                // Exhaust smoke & flame trail
                PixelVfxDrawingPrimitives.blendThickLine(buffer, tx, ty, mx, my, (4f * s).roundToInt().coerceIn(3, 8), ink, fade * 0.70f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, tx, ty, mx, my, (2f * s).roundToInt().coerceIn(2, 5), secondaryColor, fade * 0.90f)
                // Warhead core
                PixelVfxDrawingPrimitives.outlineBlock(buffer, mx, my, (1.6f * s).roundToInt().coerceIn(1, 3), primaryColor, ink, fade)
                PixelVfxDrawingPrimitives.blendDot(buffer, mx, my, white, fade)
            } else {
                // Individual warhead detonation blast + shock ring
                val expP = ((p - launchOffset - 0.56f) / 0.38f).coerceIn(0f, 1f)
                val expAlpha = fade * (1f - expP * 0.72f)
                if (expAlpha > 0.04f) {
                    PixelVfxDrawingPrimitives.drawStarburst(buffer, targetPt, (12f + expP * 18f) * s, primaryColor, secondaryColor, expAlpha, rays = 6, rotationRad = m + expP * 1.4f)
                    PixelVfxDrawingPrimitives.drawRing(buffer, targetPt, (10f + expP * 24f) * s, white, expAlpha * 0.85f, steps = 18, thicknessPx = 2, outline = true)
                }
            }
        }
    }

    private fun renderComponentBreak(
        buffer: PixelVfxBuffer,
        resolvedTargets: List<Offset>,
        p: Float,
        fade: Float,
        s: Float,
        ink: Int,
        white: Int,
    ) {
        resolvedTargets.forEach { target ->
            // Snapping high-voltage arcs & flying armor plating shards anchored to broken component
            for (i in 0 until 8) {
                val a = i * (PI / 4.0) + 0.35 + sin((p * 14f + i).toDouble()) * 0.14
                val dist = (14f + p * 42f) * s
                val midDist = dist * 0.52f
                val midPt = Offset(
                    target.x + (cos(a + 0.18) * midDist).toFloat(),
                    target.y + (sin(a + 0.18) * midDist).toFloat(),
                )
                val endPt = Offset(
                    target.x + (cos(a) * dist).toFloat(),
                    target.y + (sin(a) * dist).toFloat(),
                )
                PixelVfxDrawingPrimitives.blendThickLine(buffer, target.x, target.y, midPt.x, midPt.y, 4, ink, fade * 0.78f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, midPt.x, midPt.y, endPt.x, endPt.y, 4, ink, fade * 0.78f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, target.x, target.y, midPt.x, midPt.y, 2, primaryColor, fade)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, midPt.x, midPt.y, endPt.x, endPt.y, 2, white, fade)

                // Armor plating shard spinning off joints
                if (i % 2 == 0) {
                    val shardX = endPt.x
                    val shardY = endPt.y + p * p * 18f * s
                    PixelVfxDrawingPrimitives.outlineBlock(buffer, shardX, shardY, (1.5f * s).roundToInt().coerceIn(1, 3), secondaryColor, ink, fade)
                }
            }
            PixelVfxDrawingPrimitives.drawPolygon(buffer, target, (14f + p * 18f) * s, 6, primaryColor, fade * 0.85f, rotationRad = p * 2.2f, thicknessPx = 2, outline = true)
        }
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

/**
 * VFX 08 — Zord Deployment Sky Beacon (`ZORD_SUMMON_BEACON` — `vfx_summon_zord_beacon`)
 * rendered through PixelVfxEngine with behind-unit deployment pad + sky beam and foreground lock-on flare.
 */
class PixelZordSummonBeaconEffectInstance(
    override val id: String,
    var footCenter: Offset,
    var targetCenter: Offset,
    var topClampY: Float,
    var primaryColor: Int,
    var secondaryColor: Int,
    var scale: Float = 1.35f,
    val isBackgroundPass: Boolean = false,
    val totalDuration: Float = 1.36f,
    var motifStyle: String = "zord_generic",
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer =
        if (isBackgroundPass) PixelVfxLayer.BEHIND_UNIT else PixelVfxLayer.ATTACK_PATTERN
    override val priority: Int = if (isBackgroundPass) 5 else 15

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
        val s = scale.coerceIn(0.75f, 2.6f)
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB

        if (isBackgroundPass) {
            val topY = topClampY.coerceIn(0f, (footCenter.y - 24f).coerceAtLeast(0f))
            val height = (footCenter.y - topY).coerceAtLeast(24f)
            val width = (54f * s * (1.06f - progress * 0.25f)).coerceAtLeast(14f)

            // Broad Morphin Zord deployment sky beam with crisp dark rails & core
            PixelVfxDrawingPrimitives.blendRect(buffer, footCenter.x - width * 0.5f - 2f, topY, 2f, height, ink, fade * 0.72f)
            PixelVfxDrawingPrimitives.blendRect(buffer, footCenter.x + width * 0.5f, topY, 2f, height, ink, fade * 0.72f)
            PixelVfxDrawingPrimitives.blendRect(buffer, footCenter.x - width * 0.5f, topY, width, height, primaryColor, fade * 0.34f)
            PixelVfxDrawingPrimitives.blendRect(buffer, footCenter.x - width * 0.26f, topY, width * 0.52f, height, secondaryColor, fade * 0.62f)
            PixelVfxDrawingPrimitives.blendRect(buffer, footCenter.x - 2f * s, topY, 4f * s, height, white, fade * 0.88f)

            // Descending chevron lock bars
            for (n in 0 until 6) {
                val frac = ((progress * 1.6f + n * 0.16f) % 1f)
                val barY = topY + height * frac
                val barW = width * 0.56f
                PixelVfxDrawingPrimitives.blendThickLine(buffer, footCenter.x - barW, barY, footCenter.x + barW, barY, 2, white, fade * (1f - frac * 0.35f) * 0.82f)
            }

            // Ground teleporter rings beneath Zord stance
            PixelVfxDrawingPrimitives.drawOvalRing(buffer, footCenter, (34f + progress * 24f) * s, (11f + progress * 7f) * s, primaryColor, fade * 0.90f, steps = 32, thicknessPx = 3, outline = true)
            PixelVfxDrawingPrimitives.drawOvalRing(buffer, footCenter, (20f + progress * 14f) * s, (6.5f + progress * 4.5f) * s, white, fade * 0.88f, steps = 24, thicknessPx = 2, outline = false)
            return
        }

        // Foreground pass: rising/locking deployment hex cage & landing touchdown starburst
        for (i in 0..2) {
            val cycle = ((progress * 1.25f + i * 0.24f) % 1f)
            val ry = footCenter.y - (1f - cycle) * 62f * s
            PixelVfxDrawingPrimitives.drawOvalRing(buffer, Offset(footCenter.x, ry), (26f + cycle * 16f) * s, 7.5f * s, if (i % 2 == 0) primaryColor else secondaryColor, fade * 0.88f, steps = 28, thicknessPx = 2, outline = true)
        }
        if (progress in 0.24f..0.92f) {
            val burstP = ((progress - 0.24f) / 0.68f).coerceIn(0f, 1f)
            PixelVfxDrawingPrimitives.drawStarburst(buffer, targetCenter, (20f + burstP * 30f) * s, primaryColor, secondaryColor, fade * 0.94f, rays = 8, rotationRad = burstP * 1.1f)
            PixelVfxDrawingPrimitives.drawRing(buffer, targetCenter, (18f + burstP * 40f) * s, white, fade * (1f - burstP * 0.6f), steps = 28, thicknessPx = 2, outline = true)
        }
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}
