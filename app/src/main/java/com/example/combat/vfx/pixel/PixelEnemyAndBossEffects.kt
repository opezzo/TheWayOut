package com.example.combat.vfx.pixel

import androidx.compose.ui.geometry.Offset
import com.example.combat.vfx.VfxRenderPattern
import com.example.model.EnemyFaction
import com.example.model.EnemyVisualTier
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * VFX 10 — Enemy Faction Combat Effects (`ENEMY_DARK_STRIKE`, `ENEMY_FACTION_BEAM`)
 * rendered authoritatively through PixelVfxEngine.
 *
 * Differentiates each [EnemyFaction] silhouette & choreography (never simple color swaps)
 * and escalates visual complexity across [EnemyVisualTier].
 */
class PixelEnemyFactionEffectInstance(
    override val id: String,
    var origin: Offset,
    var targets: List<Offset>,
    val pattern: VfxRenderPattern,
    var primaryColor: Int,
    var secondaryColor: Int,
    val enemyFaction: EnemyFaction = EnemyFaction.RITAS_ARMADA,
    val enemyTier: EnemyVisualTier = EnemyVisualTier.STANDARD,
    var scale: Float = 1.0f,
    val totalDuration: Float = 0.68f,
    var motifStyle: String = "faction_ritas_armada",
    val enemyCodexKey: String? = null,
    val abilityName: String? = null,
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer =
        if (pattern == VfxRenderPattern.ENEMY_FACTION_BEAM) PixelVfxLayer.PROJECTILE_BEAM
        else PixelVfxLayer.ATTACK_PATTERN
    override val priority: Int = 14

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

        val tierMult = when (enemyTier) {
            EnemyVisualTier.BOSS -> 1.18f
            EnemyVisualTier.MAJOR_ELITE -> 1.10f
            EnemyVisualTier.LESSER_ELITE -> 1.04f
            EnemyVisualTier.STANDARD -> 1.0f
        }
        val s = (scale * tierMult).coerceIn(0.65f, 2.4f)
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB
        val resolvedTargets = targets.ifEmpty { listOf(origin) }

        resolvedTargets.forEachIndexed { idx, target ->
            val localP = ((progress - idx * 0.06f) / (1f - idx * 0.04f).coerceAtLeast(0.4f)).coerceIn(0f, 1f)
            if (localP <= 0.01f) return@forEachIndexed

            if (pattern == VfxRenderPattern.ENEMY_FACTION_BEAM) {
                renderFactionBeam(buffer, origin, target, localP, fade, s, ink, white)
            } else {
                renderFactionStrike(buffer, origin, target, localP, fade, s, ink, white)
            }

            if (enemyTier >= EnemyVisualTier.MAJOR_ELITE && localP in 0.35f..0.90f) {
                val ringP = ((localP - 0.35f) / 0.55f).coerceIn(0f, 1f)
                val ringR = (14f + ringP * 26f) * s
                PixelVfxDrawingPrimitives.drawRing(
                    buffer = buffer,
                    center = target,
                    radius = ringR,
                    color = secondaryColor,
                    alpha = fade * (1f - ringP * 0.7f) * 0.85f,
                    steps = 20,
                    thicknessPx = if (enemyTier == EnemyVisualTier.BOSS) 2 else 1,
                    outline = true,
                )
            }

            // Per-villain secondary geometric motif overlay when codexKey/abilityName is present
            if (!enemyCodexKey.isNullOrBlank() || !abilityName.isNullOrBlank()) {
                renderIndividualVillainOverlay(buffer, origin, target, localP, fade, s, ink, white)
            }
        }
    }

    private fun renderIndividualVillainOverlay(
        buffer: PixelVfxBuffer,
        strikeOrigin: Offset,
        target: Offset,
        p: Float,
        fade: Float,
        s: Float,
        ink: Int,
        white: Int,
    ) {
        val key = enemyCodexKey?.lowercase().orEmpty()
        val move = abilityName?.lowercase().orEmpty()
        when {
            "pirantis" in key || "sonic" in move || "flute" in move -> {
                // Cascading concentric cyan sonic soundwave rings from caster to target
                for (wave in 0 until 3) {
                    val wt = ((p * 1.4f) - wave * 0.18f).coerceIn(0f, 1f)
                    if (wt <= 0f) continue
                    val wx = strikeOrigin.x + (target.x - strikeOrigin.x) * wt
                    val wy = strikeOrigin.y + (target.y - strikeOrigin.y) * wt
                    PixelVfxDrawingPrimitives.drawRing(buffer, Offset(wx, wy), (7f + wt * 11f) * s, secondaryColor, fade * (1f - wt * 0.5f), steps = 16, thicknessPx = 2, outline = true)
                }
            }
            "eye_guy" in key || "optic" in move -> {
                // Floating orbital eye starburst around target
                PixelVfxDrawingPrimitives.drawRing(buffer, Offset(strikeOrigin.x, strikeOrigin.y - 6f * s), 8f * s, primaryColor, fade * 0.9f, steps = 14, thicknessPx = 2, outline = true)
                PixelVfxDrawingPrimitives.outlineBlock(buffer, strikeOrigin.x, strikeOrigin.y - 6f * s, 2, secondaryColor, ink, fade)
            }
            "scorpina" in key || "boomerang" in move -> {
                // Spinning crescent boomerang trail in flight
                val bt = (p / 0.72f).coerceIn(0f, 1f)
                val bx = strikeOrigin.x + (target.x - strikeOrigin.x) * bt
                val by = strikeOrigin.y + (target.y - strikeOrigin.y) * bt - sin(bt * PI).toFloat() * 18f * s
                PixelVfxDrawingPrimitives.drawPolygon(buffer, Offset(bx, by), 10f * s, 3, primaryColor, fade, rotationRad = bt * 14f, thicknessPx = 2, outline = true)
            }
            "archer" in key || "slayer" in key || "arrow" in move || "snipe" in move -> {
                // Piercing energy arrow flight
                val at = (p / 0.65f).coerceIn(0f, 1f)
                val ax = strikeOrigin.x + (target.x - strikeOrigin.x) * at
                val ay = strikeOrigin.y + (target.y - strikeOrigin.y) * at
                val tx = strikeOrigin.x + (target.x - strikeOrigin.x) * (at - 0.16f).coerceAtLeast(0f)
                val ty = strikeOrigin.y + (target.y - strikeOrigin.y) * (at - 0.16f).coerceAtLeast(0f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, tx, ty, ax, ay, (3f * s).roundToInt().coerceIn(2, 6), ink, fade * 0.85f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, tx, ty, ax, ay, 2, primaryColor, fade)
                PixelVfxDrawingPrimitives.outlineBlock(buffer, ax, ay, 2, white, ink, fade)
            }
            "saliguana" in key || "flame" in move || "breath" in move || "serpentera" in key -> {
                // Ember breath sparks cascading along stream
                for (i in 0 until 5) {
                    val t = (p * 0.95f - i * 0.08f).coerceIn(0f, 1f)
                    val ex = strikeOrigin.x + (target.x - strikeOrigin.x) * t
                    val ey = strikeOrigin.y + (target.y - strikeOrigin.y) * t + sin((t * 10f + i).toDouble()).toFloat() * 7f * s
                    PixelVfxDrawingPrimitives.outlineBlock(buffer, ex, ey, if (i % 2 == 0) 2 else 1, primaryColor, ink, fade * 0.9f)
                }
            }
            "mondo" in key || "machina" in key || "cog" in key || "gasket" in key || "sprocket" in key || "klank" in key -> {
                // Orbiting gear cogs around impact point
                PixelVfxDrawingPrimitives.drawPolygon(buffer, target, (10f + p * 12f) * s, 6, primaryColor, fade * 0.88f, rotationRad = -p * 4.2f, thicknessPx = 2, outline = true)
            }
        }
    }

    private fun renderFactionBeam(
        buffer: PixelVfxBuffer,
        beamOrigin: Offset,
        target: Offset,
        p: Float,
        fade: Float,
        s: Float,
        ink: Int,
        white: Int,
    ) {
        val dx = target.x - beamOrigin.x
        val dy = target.y - beamOrigin.y
        val len = hypot(dx, dy).coerceAtLeast(1f)
        val nx = -dy / len
        val ny = dx / len
        val reachP = (p / 0.52f).coerceIn(0.08f, 1f)
        val beamEnd = Offset(beamOrigin.x + dx * reachP, beamOrigin.y + dy * reachP)

        if (enemyFaction == EnemyFaction.GRID_ANOMALIES) {
            // Glitching fractal distortion beam with jagged rift segments
            val segments = 8
            var prev = beamOrigin
            for (seg in 1..segments) {
                val t = seg.toFloat() / segments
                val bx = beamOrigin.x + (beamEnd.x - beamOrigin.x) * t
                val by = beamOrigin.y + (beamEnd.y - beamOrigin.y) * t
                val jitter = if (seg == segments) 0f else sin((p * 24f + seg * 1.9f).toDouble()).toFloat() * 7f * s
                val pt = Offset(bx + nx * jitter, by + ny * jitter)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, prev.x, prev.y, pt.x, pt.y, (5f * s).roundToInt().coerceIn(3, 12), ink, fade * 0.78f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, prev.x, prev.y, pt.x, pt.y, (3f * s).roundToInt().coerceIn(2, 8), primaryColor, fade * 0.94f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, prev.x, prev.y, pt.x, pt.y, 1, secondaryColor, fade)
                if (seg % 2 == 1) {
                    // Horizontal digital scan tear around glitch beam
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, pt.x - 8f * s, pt.y, pt.x + 8f * s, pt.y, 1, white, fade * 0.65f)
                }
                prev = pt
            }
            PixelVfxDrawingPrimitives.drawPolygon(buffer, beamOrigin, (10f + p * 4f) * s, 4, secondaryColor, fade, rotationRad = p * 3.2f, thicknessPx = 2, outline = true)
            if (reachP >= 0.75f) {
                PixelVfxDrawingPrimitives.drawPolygon(buffer, target, (14f + p * 18f) * s, 6, primaryColor, fade * 0.9f, rotationRad = -p * 2.4f, thicknessPx = 2, outline = true)
                PixelVfxDrawingPrimitives.drawStarburst(buffer, target, (12f + p * 16f) * s, primaryColor, secondaryColor, fade * 0.92f, rays = 6, rotationRad = p * 2f)
            }
        } else {
            // Troobian Armada (and default beam): twin imperial laser rails + hex reticle muzzle
            PixelVfxDrawingPrimitives.drawPolygon(buffer, beamOrigin, 9f * s, 6, primaryColor, fade * 0.9f, rotationRad = p * 2f, thicknessPx = 2, outline = true)
            val widthOuter = (6f * s).roundToInt().coerceIn(4, 14)
            val widthCore = (3f * s).roundToInt().coerceIn(2, 8)
            PixelVfxDrawingPrimitives.blendThickLine(buffer, beamOrigin.x, beamOrigin.y, beamEnd.x, beamEnd.y, widthOuter + 2, ink, fade * 0.78f)
            PixelVfxDrawingPrimitives.blendThickLine(buffer, beamOrigin.x, beamOrigin.y, beamEnd.x, beamEnd.y, widthOuter, primaryColor, fade * 0.92f)
            PixelVfxDrawingPrimitives.blendThickLine(buffer, beamOrigin.x, beamOrigin.y, beamEnd.x, beamEnd.y, widthCore, secondaryColor, fade * 0.96f)
            PixelVfxDrawingPrimitives.blendThickLine(buffer, beamOrigin.x, beamOrigin.y, beamEnd.x, beamEnd.y, 1, white, fade)

            // Twin flanking targeting pulses along beam
            for (rail in -1..1 step 2) {
                val railOff = 5f * s * rail
                PixelVfxDrawingPrimitives.blendThickLine(
                    buffer,
                    beamOrigin.x + nx * railOff,
                    beamOrigin.y + ny * railOff,
                    beamEnd.x + nx * railOff,
                    beamEnd.y + ny * railOff,
                    1,
                    secondaryColor,
                    fade * 0.72f,
                )
            }
            if (reachP >= 0.72f) {
                PixelVfxDrawingPrimitives.drawStarburst(buffer, target, (14f + p * 18f) * s, primaryColor, secondaryColor, fade, rays = 8, rotationRad = p * 1.4f)
            }
        }
    }

    private fun renderFactionStrike(
        buffer: PixelVfxBuffer,
        strikeOrigin: Offset,
        target: Offset,
        p: Float,
        fade: Float,
        s: Float,
        ink: Int,
        white: Int,
    ) {
        val slashP = ((p - 0.08f) / 0.56f).coerceIn(0f, 1f)
        if (slashP <= 0f) {
            PixelVfxDrawingPrimitives.drawRing(buffer, strikeOrigin, (8f + p * 8f) * s, primaryColor, fade * 0.75f, steps = 16, thicknessPx = 2, outline = true)
            return
        }

        when (enemyFaction) {
            EnemyFaction.ZEDDS_EMPIRE -> {
                // Imperial Z-Staff lightning bolt cleave + crimson surge
                val top = Offset(target.x - 16f * s, target.y - 26f * s)
                val mid1 = Offset(target.x + 14f * s, target.y - 12f * s)
                val mid2 = Offset(target.x - 14f * s, target.y + 8f * s)
                val bot = Offset(target.x + 18f * s, target.y + 24f * s)
                val pts = listOf(top, mid1, mid2, bot)
                val totalSegs = 3
                val drawn = slashP * totalSegs
                for (i in 0 until totalSegs) {
                    val segT = (drawn - i).coerceIn(0f, 1f)
                    if (segT <= 0f) break
                    val a = pts[i]
                    val b = pts[i + 1]
                    val ex = a.x + (b.x - a.x) * segT
                    val ey = a.y + (b.y - a.y) * segT
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, a.x, a.y, ex, ey, (5f * s).roundToInt().coerceIn(3, 10), ink, fade * 0.82f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, a.x, a.y, ex, ey, (3f * s).roundToInt().coerceIn(2, 7), primaryColor, fade * 0.96f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, a.x, a.y, ex, ey, 1, white, fade)
                }
                PixelVfxDrawingPrimitives.drawStarburst(buffer, target, (13f + p * 14f) * s, primaryColor, secondaryColor, fade * 0.88f, rays = 6)
            }

            EnemyFaction.MESOGOG_LAB -> {
                // Bio-mutagenic twin fang slash + corrosive venom droplets
                for (fang in -1..1 step 2) {
                    val sx = target.x + (18f + fang * 8f) * s
                    val sy = target.y - 24f * s
                    val ex = sx - 38f * s * slashP
                    val ey = sy + 46f * s * slashP
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, ex, ey, (5f * s).roundToInt().coerceIn(3, 9), ink, fade * 0.82f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, ex, ey, (3f * s).roundToInt().coerceIn(2, 6), primaryColor, fade * 0.94f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, ex, ey, 1, secondaryColor, fade)
                }
                for (drop in 0 until 5) {
                    val a = drop * (2.0 * PI / 5.0) + p * 1.4
                    val r = (10f + slashP * 18f) * s
                    PixelVfxDrawingPrimitives.outlineBlock(
                        buffer,
                        target.x + (cos(a) * r).toFloat(),
                        target.y + (sin(a) * r).toFloat(),
                        1,
                        if (drop % 2 == 0) secondaryColor else primaryColor,
                        ink,
                        fade * 0.9f,
                    )
                }
            }

            EnemyFaction.DRAKKON_REGIME -> {
                // Shattered-Grid emerald/violet X-cleave + dimensional diamond fracture
                val d = 24f * s * slashP
                PixelVfxDrawingPrimitives.blendThickLine(buffer, target.x - d, target.y - d, target.x + d, target.y + d, (5f * s).roundToInt().coerceIn(3, 10), ink, fade * 0.82f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, target.x - d, target.y - d, target.x + d, target.y + d, (3f * s).roundToInt().coerceIn(2, 6), primaryColor, fade * 0.95f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, target.x - d, target.y - d, target.x + d, target.y + d, 1, white, fade)

                PixelVfxDrawingPrimitives.blendThickLine(buffer, target.x + d, target.y - d, target.x - d, target.y + d, (5f * s).roundToInt().coerceIn(3, 10), ink, fade * 0.82f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, target.x + d, target.y - d, target.x - d, target.y + d, (3f * s).roundToInt().coerceIn(2, 6), secondaryColor, fade * 0.95f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, target.x + d, target.y - d, target.x - d, target.y + d, 1, white, fade)

                PixelVfxDrawingPrimitives.drawPolygon(buffer, target, (10f + p * 16f) * s, 4, primaryColor, fade * 0.88f, rotationRad = p * 1.8f, thicknessPx = 2, outline = true)
            }

            EnemyFaction.MACHINE_EMPIRE -> {
                // Interlocking gear-tooth ring + kinetic piston cross-strike
                PixelVfxDrawingPrimitives.drawPolygon(buffer, target, (14f + slashP * 14f) * s, 8, primaryColor, fade * 0.9f, rotationRad = p * 3.0f, thicknessPx = 2, outline = true)
                val h = 24f * s * slashP
                PixelVfxDrawingPrimitives.blendThickLine(buffer, target.x - h, target.y, target.x + h, target.y, (4f * s).roundToInt().coerceIn(3, 9), ink, fade * 0.80f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, target.x - h, target.y, target.x + h, target.y, 2, secondaryColor, fade)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, target.x, target.y - h * 0.7f, target.x, target.y + h * 0.7f, 2, white, fade * 0.9f)
            }

            else -> {
                // Rita's Lunar Armada (default dark claw slash): 3 parallel dark-magic claws
                for (claw in -1..1) {
                    val sx = target.x + 22f * s
                    val sy = target.y - 22f * s + claw * 10f * s
                    val ex = sx - 44f * s * slashP
                    val ey = sy + 44f * s * slashP
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, ex, ey, (5f * s).roundToInt().coerceIn(3, 10), ink, fade * 0.85f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, ex, ey, (3f * s).roundToInt().coerceIn(2, 6), primaryColor, fade * 0.95f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, sx, sy, ex, ey, 1, secondaryColor, fade)
                }
                PixelVfxDrawingPrimitives.drawRing(buffer, target, (10f + slashP * 14f) * s, secondaryColor, fade * 0.72f, steps = 18, thicknessPx = 1, outline = true)
            }
        }
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

/**
 * VFX 10 — Boss Phase Escalation Surge (`BOSS_PHASE_AURA` — `vfx_enemy_boss_phase_shift`)
 * rendered through PixelVfxEngine with coordinated behind-unit rune pad and foreground escalation burst.
 */
class PixelBossPhaseEffectInstance(
    override val id: String,
    var origin: Offset,
    var targets: List<Offset>,
    var primaryColor: Int,
    var secondaryColor: Int,
    val enemyFaction: EnemyFaction = EnemyFaction.ZEDDS_EMPIRE,
    var scale: Float = 1.35f,
    val isBackgroundPass: Boolean = false,
    val totalDuration: Float = 1.04f,
    var motifStyle: String = "faction_zedds_empire_boss",
    val enemyCodexKey: String? = null,
    val abilityName: String? = null,
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer =
        if (isBackgroundPass) PixelVfxLayer.BEHIND_UNIT else PixelVfxLayer.ATTACK_PATTERN
    override val priority: Int = if (isBackgroundPass) 6 else 16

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
        val s = scale.coerceIn(0.75f, 2.5f)
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB
        val center = origin

        if (isBackgroundPass) {
            // Escalating ominous ground seal & vertical dark-energy aura pillar behind boss
            val padRx = (26f + progress * 24f) * s
            val padRy = (10f + progress * 8f) * s
            PixelVfxDrawingPrimitives.drawOvalRing(buffer, Offset(center.x, center.y + 18f * s), padRx, padRy, primaryColor, fade * 0.86f, steps = 30, thicknessPx = 2, outline = true)
            PixelVfxDrawingPrimitives.drawOvalRing(buffer, Offset(center.x, center.y + 18f * s), padRx * 0.62f, padRy * 0.62f, secondaryColor, fade * 0.78f, steps = 24, thicknessPx = 1, outline = false)

            val colW = (24f * s * (0.7f + sin(progress * PI).toFloat() * 0.45f)).coerceAtLeast(8f)
            val colH = 68f * s
            PixelVfxDrawingPrimitives.blendRect(buffer, center.x - colW * 0.5f, center.y - colH * 0.65f, colW, colH, secondaryColor, fade * 0.28f)
            PixelVfxDrawingPrimitives.blendRect(buffer, center.x - colW * 0.2f, center.y - colH * 0.65f, colW * 0.4f, colH, primaryColor, fade * 0.46f)
            return
        }

        // Foreground pass: contraction -> octagonal sigil eruption -> concentric shock rings
        val r = (24f + progress * 38f) * s
        PixelVfxDrawingPrimitives.drawPolygon(buffer, center, r, 8, primaryColor, fade * 0.94f, rotationRad = progress * 1.6f, thicknessPx = 2, outline = true)
        PixelVfxDrawingPrimitives.drawPolygon(buffer, center, r * 0.66f, 8, secondaryColor, fade * 0.90f, rotationRad = -progress * 2.1f, thicknessPx = 2, outline = true)

        if (progress in 0.22f..0.85f) {
            val burstP = ((progress - 0.22f) / 0.63f).coerceIn(0f, 1f)
            val sides = when (enemyFaction) {
                EnemyFaction.DRAKKON_REGIME, EnemyFaction.GRID_ANOMALIES -> 4
                EnemyFaction.TROOBIAN_ARMADA -> 6
                else -> 8
            }
            PixelVfxDrawingPrimitives.drawStarburst(buffer, center, (18f + burstP * 26f) * s, primaryColor, secondaryColor, fade * 0.92f, rays = sides, rotationRad = burstP * 1.2f)
            PixelVfxDrawingPrimitives.drawRing(buffer, center, (20f + burstP * 44f) * s, white, fade * (1f - burstP * 0.65f), steps = 28, thicknessPx = 1, outline = true)
        }
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

/**
 * Dedicated reusable PixelVfxEngine electrical ear-sparks reaction for King Mondo & Giant King Mondo.
 *
 * Visual Choreography (decoupled from sprite sheets — NEVER baked into sprite artwork):
 * - Symmetrical twin-ear electrical bursts shooting furiously outward from BOTH left and right
 *   ear/temple ports positioned just below King Mondo's golden castle crown.
 * - Combines short jagged pixel lightning arcs, bright white/silver-cyan spark streaks fanning
 *   outward in a furious spray, and fading golden-white ember pixels.
 * - Finite duration with smooth taper so King Mondo returns cleanly to idle with zero leaked state.
 * - Reusable for dialogue/taunts, boss phase escalations, interrupt frustration, and Giant King Mondo.
 */
class PixelKingMondoEarSparksEffectInstance(
    override val id: String,
    var headCenter: Offset,
    var scale: Float = 1.0f,
    val isGiant: Boolean = false,
    var primaryColor: Int = 0xFFF8FAFC.toInt(),
    var secondaryColor: Int = 0xFF7DD3FC.toInt(),
    var emberColor: Int = 0xFFFDE047.toInt(),
    val totalDuration: Float = 0.95f,
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.IMPACT_FLASH
    override val priority: Int = 22

    private var elapsed: Float = 0f
    var updateCount: Int = 0
        private set
    var lastFramePixelsDrawn: Int = 0
        private set

    override val isDone: Boolean
        get() = elapsed >= totalDuration

    val normalizedProgress: Float
        get() = if (totalDuration > 0f) (elapsed / totalDuration).coerceIn(0f, 1f) else 1f

    override fun update(dt: Float) {
        updateCount += 1
        elapsed += dt.coerceAtLeast(0f)
    }

    fun setProgress(progress: Float) {
        updateCount += 1
        elapsed = progress.coerceIn(0f, 1f) * totalDuration
    }

    fun updateAnchor(newHeadCenter: Offset, newScale: Float = scale) {
        headCenter = newHeadCenter
        scale = newScale
    }

    override fun render(buffer: PixelVfxBuffer) {
        val p = normalizedProgress
        // Quick explosive ramp-up (0..0.14), furious sustained spray (0.14..0.72), clean taper (0.72..1.0)
        val intensity = when {
            p < 0.14f -> (p / 0.14f).coerceIn(0.15f, 1f)
            p <= 0.72f -> 1.0f
            else -> ((1f - p) / 0.28f).coerceIn(0f, 1f)
        }
        if (intensity <= 0.02f) {
            lastFramePixelsDrawn = 0
            return
        }

        val giantMult = if (isGiant) 1.55f else 1.0f
        val s = (scale * giantMult).coerceIn(0.6f, 3.2f)
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB

        // Twin temple/ear ports just below King Mondo's golden castle crown
        val earOffsetX = 11f * s
        val earOffsetY = -4f * s
        val leftEar = Offset(headCenter.x - earOffsetX, headCenter.y + earOffsetY)
        val rightEar = Offset(headCenter.x + earOffsetX, headCenter.y + earOffsetY)

        var drawnMarkers = 0
        val sides = listOf(-1f to leftEar, 1f to rightEar)
        for ((dirX, earPos) in sides) {
            // 1. Bright temple discharge core at ear port
            val coreR = (3.5f + sin(p * 34.0).toFloat() * 1.4f) * s
            PixelVfxDrawingPrimitives.drawStarburst(
                buffer = buffer,
                center = earPos,
                radius = coreR.coerceAtLeast(3f),
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                alpha = intensity,
                rays = 4,
                rotationRad = p * 8f * dirX,
            )
            drawnMarkers++

            // 2. Three short jagged electrical arc tendrils shooting outward from each ear
            for (arcIdx in 0 until 3) {
                val baseAngleDeg = when (arcIdx) {
                    0 -> -22f
                    1 -> 2f
                    else -> 24f
                }
                val arcLen = (16f + (arcIdx % 2) * 8f + sin((p * 26f + arcIdx * 2.1f).toDouble()).toFloat() * 5f) * s * (0.65f + intensity * 0.35f)
                val rad = baseAngleDeg * PI / 180.0
                var prev = earPos
                val segments = 3
                for (seg in 1..segments) {
                    val t = seg.toFloat() / segments
                    val jitterY = sin((p * 42f + arcIdx * 3.7f + seg * 2.3f).toDouble()).toFloat() * 3.6f * s
                    val nx = earPos.x + dirX * (cos(rad).toFloat() * arcLen * t)
                    val ny = earPos.y + sin(rad).toFloat() * arcLen * t + jitterY
                    val next = Offset(nx, ny)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, prev.x, prev.y, next.x, next.y, (3f * s).roundToInt().coerceIn(2, 6), ink, intensity * 0.72f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, prev.x, prev.y, next.x, next.y, (2f * s).roundToInt().coerceIn(1, 4), secondaryColor, intensity * 0.92f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, prev.x, prev.y, next.x, next.y, 1, white, intensity)
                    prev = next
                    drawnMarkers++
                }
            }

            // 3. Furious fan-spray of flying bright pixel spark streaks & embers shooting outward
            val particleCount = if (isGiant) 14 else 10
            for (i in 0 until particleCount) {
                val phaseOffset = (i * 0.137f) % 1f
                val life = ((p * 2.4f + phaseOffset) % 1f)
                val spreadDeg = -34f + (i.toFloat() / (particleCount - 1).coerceAtLeast(1)) * 68f
                val rad = spreadDeg * PI / 180.0
                val speed = (22f + (i % 4) * 9f) * s
                val dist = (4f * s) + life * speed
                val gravityDrop = life * life * 8.5f * s

                val sx = earPos.x + dirX * cos(rad).toFloat() * dist
                val sy = earPos.y + sin(rad).toFloat() * dist + gravityDrop
                val tailDist = (dist - 5.5f * s).coerceAtLeast(0f)
                val tx = earPos.x + dirX * cos(rad).toFloat() * tailDist
                val ty = earPos.y + sin(rad).toFloat() * tailDist + (life * life * 6.5f * s)

                val pAlpha = intensity * (1f - life * 0.78f).coerceIn(0.1f, 1f)
                val sparkCol = when {
                    i % 4 == 0 -> emberColor
                    i % 2 == 0 -> primaryColor
                    else -> secondaryColor
                }
                // Crisp pixel spark streak with dark outline
                PixelVfxDrawingPrimitives.blendThickLine(buffer, tx, ty, sx, sy, (2f * s).roundToInt().coerceIn(2, 4), ink, pAlpha * 0.65f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, tx, ty, sx, sy, 1, sparkCol, pAlpha)
                PixelVfxDrawingPrimitives.outlineBlock(
                    buffer = buffer,
                    cx = sx,
                    cy = sy,
                    radiusPx = if (isGiant) 2 else 1,
                    coreColor = if (life < 0.45f) white else sparkCol,
                    outlineColor = ink,
                    alpha = pAlpha,
                )
                drawnMarkers++
            }
        }
        lastFramePixelsDrawn = drawnMarkers
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}

/**
 * Reusable Machine Moon Base encounter VFX cues executed directly through PixelVfxEngine.
 * Supports telegraph lock, bomb fuse ticks, conduit shield tethers, interrupt shatter,
 * Queen Machina's Monocle Orbital Beam, King Mondo's Damocles Lightning, steam vents, and capacitor arcs.
 */
class PixelMachineMoonBaseCueEffectInstance(
    override val id: String,
    val cueType: com.example.ui.hd2d.anim.HdVfxCueType,
    var origin: Offset,
    var target: Offset = origin,
    var primaryColor: Int = 0xFF38BDF8.toInt(),
    var secondaryColor: Int = 0xFFFACC15.toInt(),
    var scale: Float = 1.0f,
    val totalDuration: Float = 0.72f,
) : PixelVfxEffectInstance {
    override val layer: PixelVfxLayer = PixelVfxLayer.ATTACK_PATTERN
    override val priority: Int = 18

    private var elapsed: Float = 0f
    override val isDone: Boolean get() = elapsed >= totalDuration

    override fun update(dt: Float) {
        elapsed += dt.coerceAtLeast(0f)
    }

    fun setProgress(progress: Float) {
        elapsed = progress.coerceIn(0f, 1f) * totalDuration
    }

    override fun render(buffer: PixelVfxBuffer) {
        val p = if (totalDuration > 0f) (elapsed / totalDuration).coerceIn(0f, 1f) else 1f
        val fade = PixelVfxDrawingPrimitives.recoveryFade(p)
        if (fade <= 0.02f) return
        val s = scale.coerceIn(0.6f, 2.5f)
        val ink = PixelVfxDrawingPrimitives.INK_OUTLINE_ARGB
        val white = PixelVfxDrawingPrimitives.WHITE_CORE_ARGB

        when (cueType) {
            com.example.ui.hd2d.anim.HdVfxCueType.ENEMY_TELEGRAPH_LOCK -> {
                val r = (18f - p * 5f).coerceAtLeast(8f) * s
                PixelVfxDrawingPrimitives.drawRing(buffer, target, r, primaryColor, fade, steps = 20, thicknessPx = 2, outline = true)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, target.x - r * 1.3f, target.y, target.x + r * 1.3f, target.y, 1, secondaryColor, fade)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, target.x, target.y - r * 1.3f, target.x, target.y + r * 1.3f, 1, secondaryColor, fade)
            }
            com.example.ui.hd2d.anim.HdVfxCueType.ENEMY_BOMB_FUSE_TICK -> {
                val r = (10f + sin(p * PI * 4.0).toFloat() * 4f) * s
                PixelVfxDrawingPrimitives.drawStarburst(buffer, origin, r, secondaryColor, primaryColor, fade, rays = 6, rotationRad = p * 5f)
                PixelVfxDrawingPrimitives.drawRing(buffer, origin, (12f + p * 14f) * s, primaryColor, fade * 0.85f, steps = 16, thicknessPx = 1, outline = true)
            }
            com.example.ui.hd2d.anim.HdVfxCueType.ENEMY_SHIELD_TETHER -> {
                PixelVfxDrawingPrimitives.blendThickLine(buffer, origin.x, origin.y, target.x, target.y, (4f * s).roundToInt().coerceIn(2, 8), ink, fade * 0.72f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, origin.x, origin.y, target.x, target.y, (2f * s).roundToInt().coerceIn(1, 5), primaryColor, fade * 0.94f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, origin.x, origin.y, target.x, target.y, 1, white, fade)
                PixelVfxDrawingPrimitives.drawPolygon(buffer, target, (14f + p * 8f) * s, 6, primaryColor, fade * 0.9f, rotationRad = p * 1.6f, thicknessPx = 2, outline = true)
            }
            com.example.ui.hd2d.anim.HdVfxCueType.ENEMY_INTERRUPT_SHATTER -> {
                val spread = (8f + p * 26f) * s
                for (i in 0 until 8) {
                    val a = i * (2.0 * PI / 8.0) + p * 1.1
                    val px = origin.x + (cos(a) * spread).toFloat()
                    val py = origin.y + (sin(a) * spread).toFloat()
                    PixelVfxDrawingPrimitives.outlineBlock(buffer, px, py, 2, if (i % 2 == 0) secondaryColor else white, ink, fade)
                }
                PixelVfxDrawingPrimitives.drawStarburst(buffer, origin, (14f + p * 12f) * s, white, primaryColor, fade, rays = 8)
            }
            com.example.ui.hd2d.anim.HdVfxCueType.BOSS_MONOCLE_ORBITAL_BEAM -> {
                val top = Offset(target.x, (target.y - 96f * s).coerceAtLeast(4f))
                PixelVfxDrawingPrimitives.blendThickLine(buffer, top.x, top.y, target.x, target.y, (10f * s).roundToInt().coerceIn(4, 16), ink, fade * 0.72f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, top.x, top.y, target.x, target.y, (6f * s).roundToInt().coerceIn(3, 12), primaryColor, fade * 0.95f)
                PixelVfxDrawingPrimitives.blendThickLine(buffer, top.x, top.y, target.x, target.y, 2, white, fade)
                PixelVfxDrawingPrimitives.drawRing(buffer, target, (12f + p * 20f) * s, secondaryColor, fade, steps = 20, thicknessPx = 2, outline = true)
            }
            com.example.ui.hd2d.anim.HdVfxCueType.BOSS_DAMOCLES_LIGHTNING,
            com.example.ui.hd2d.anim.HdVfxCueType.ENV_CAPACITOR_ARC,
            -> {
                val segs = 5
                var prev = origin
                for (i in 1..segs) {
                    val t = i.toFloat() / segs
                    val bx = origin.x + (target.x - origin.x) * t
                    val by = origin.y + (target.y - origin.y) * t + if (i == segs) 0f else sin((p * 30f + i * 2.5f).toDouble()).toFloat() * 8f * s
                    val next = Offset(bx, by)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, prev.x, prev.y, next.x, next.y, (4f * s).roundToInt().coerceIn(2, 8), ink, fade * 0.75f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, prev.x, prev.y, next.x, next.y, 2, primaryColor, fade * 0.95f)
                    PixelVfxDrawingPrimitives.blendThickLine(buffer, prev.x, prev.y, next.x, next.y, 1, white, fade)
                    prev = next
                }
            }
            else -> {
                // ENV_STEAM_VENT / BOSS_PHASE_SURGE fallback
                PixelVfxDrawingPrimitives.drawRing(buffer, origin, (12f + p * 22f) * s, primaryColor, fade * 0.85f, steps = 18, thicknessPx = 2, outline = true)
                PixelVfxDrawingPrimitives.drawStarburst(buffer, origin, (10f + p * 12f) * s, secondaryColor, white, fade * 0.85f, rays = 6)
            }
        }
    }

    override fun cancel() {
        elapsed = totalDuration
    }
}
