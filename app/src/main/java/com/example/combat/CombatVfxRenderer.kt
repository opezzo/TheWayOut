package com.example.combat

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.CombatArchetype
import com.example.model.ComboVfxStyle
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Upgraded HD-2D combat VFX renderer featuring layered energy slashes, plasma trails,
 * staggered multi-hit spark bursts, season-specific tiered team combos (including ASTRO_NOVA),
 * and dramatic Megazord physical, beam, and sword finisher cinematics.
 */
internal fun DrawScope.drawUpgradedCombatVfx(
    vfx: CombatVfxState,
    p: Float,
    origin: Offset,
    targets: List<Offset>,
    stageSize: Size,
) {
    if (targets.isEmpty()) return
    val fadeOut = (1f - ((p - 0.72f) / 0.28f).coerceIn(0f, 1f))

    when (vfx.kind) {
        VfxKind.COMBO -> drawSeasonComboVfx(vfx, p, fadeOut, origin, targets, stageSize)
        VfxKind.ZORD_PHYSICAL -> drawZordPhysicalVfx(vfx, p, fadeOut, origin, targets.first())
        VfxKind.ZORD_BEAM -> drawZordBeamVfx(vfx, p, fadeOut, origin, targets)
        VfxKind.ZORD_FINISHER -> drawZordFinisherVfx(vfx, p, fadeOut, origin, targets.first(), stageSize)
        VfxKind.SPECIAL -> drawRangerSpecialVfx(vfx, p, fadeOut, origin, targets)
        VfxKind.GRID_POWER -> drawGridPowerVfx(vfx, p, fadeOut, origin, targets, stageSize)
        VfxKind.WEAPON_ABILITY -> drawWeaponAbilityVfx(vfx, p, fadeOut, origin, targets)
        VfxKind.ULTIMATE -> drawUltimateImpactVfx(vfx, p, fadeOut, origin, targets, stageSize)
        VfxKind.MELEE -> drawRangerMeleeVfx(vfx, p, fadeOut, origin, targets)
        VfxKind.PHYSICAL -> drawRangerRangedVfx(vfx, p, fadeOut, origin, targets)
        VfxKind.ENEMY_STRIKE -> drawEnemyStrikeVfx(vfx, p, fadeOut, origin, targets.first())
        VfxKind.ENEMY_ABILITY -> drawEnemyAbilityVfx(vfx, p, fadeOut, origin, targets)
        VfxKind.BOSS_PHASE_SHIFT -> drawBossPhaseShiftVfx(vfx, p, fadeOut, origin, stageSize)
    }

    // Shared Archetype Visual Identity Layer (Phase 3) — layered cleanly alongside individual animations
    vfx.archetype?.let { arch ->
        if (vfx.kind != VfxKind.BOSS_PHASE_SHIFT) {
            drawArchetypeVfxLayer(
                archetype = arch,
                p = p,
                fadeOut = fadeOut,
                origin = origin,
                targets = targets,
            )
        }
    }
}

private fun DrawScope.drawBossPhaseShiftVfx(
    vfx: CombatVfxState,
    p: Float,
    fadeOut: Float,
    origin: Offset,
    stageSize: Size,
) {
    val maxR = stageSize.minDimension * 0.56f
    val r1 = 24f + p * maxR
    val r2 = 16f + ((p - 0.14f).coerceAtLeast(0f)) * maxR * 1.15f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.85f * fadeOut),
                vfx.primaryColor.copy(alpha = 0.58f * fadeOut),
                ShadowViolet.copy(alpha = 0.35f * fadeOut),
                Color.Transparent,
            ),
            center = origin,
            radius = r1,
        ),
        radius = r1,
        center = origin,
    )
    drawCircle(MorphinGold.copy(alpha = 0.92f * fadeOut), radius = r1 * 0.78f, center = origin, style = Stroke(width = 7f))
    drawCircle(vfx.secondaryColor.copy(alpha = 0.85f * fadeOut), radius = r2, center = origin, style = Stroke(width = 4.5f))
    drawEnergyStarBurst(
        center = origin,
        radius = 48f + p * 100f,
        primary = vfx.primaryColor,
        secondary = MorphinGold,
        alpha = fadeOut,
        rays = 12,
        angleOffset = p * 2.2f,
    )
}

private fun DrawScope.drawGridPowerVfx(
    vfx: CombatVfxState,
    p: Float,
    fadeOut: Float,
    origin: Offset,
    targets: List<Offset>,
    stageSize: Size,
) {
    // Unique Morphin Grid surge aura around caster + distinct style-seeded energy geometry
    val styleSeed = (vfx.gridPowerStyle?.ordinal ?: 0)
    val styleRays = 8 + (styleSeed % 6) * 2
    val originRing = 28f + p * 68f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.7f * fadeOut), vfx.primaryColor.copy(alpha = 0.55f * fadeOut), Color.Transparent),
            center = origin,
            radius = originRing,
        ),
        radius = originRing,
        center = origin,
    )
    drawCircle(MorphinGold.copy(alpha = 0.85f * fadeOut), radius = originRing * 0.7f, center = origin, style = Stroke(width = 4f))

    targets.forEachIndexed { idx, t ->
        val beamP = (p * 1.45f).coerceIn(0f, 1f)
        val curEnd = Offset(origin.x + (t.x - origin.x) * beamP, origin.y + (t.y - origin.y) * beamP)
        when (styleSeed % 4) {
            0 -> {
                // Prismatic Morphin Lance + Spiral Surge
                drawLine(vfx.primaryColor.copy(alpha = 0.55f * fadeOut), origin, curEnd, strokeWidth = 22f, cap = StrokeCap.Round)
                drawLine(MorphinGold.copy(alpha = 0.9f * fadeOut), origin, curEnd, strokeWidth = 8f, cap = StrokeCap.Round)
                drawLine(Color.White.copy(alpha = 0.95f * fadeOut), origin, curEnd, strokeWidth = 3f, cap = StrokeCap.Round)
            }
            1 -> {
                // Twin Helix Lightning Arcs
                val mid = Offset((origin.x + curEnd.x) * 0.5f, (origin.y + curEnd.y) * 0.5f)
                val wave = sin(p * PI * 4f + idx).toFloat() * 34f
                val pathA = Path().apply {
                    moveTo(origin.x, origin.y)
                    quadraticTo(mid.x, mid.y - wave, curEnd.x, curEnd.y)
                }
                val pathB = Path().apply {
                    moveTo(origin.x, origin.y)
                    quadraticTo(mid.x, mid.y + wave, curEnd.x, curEnd.y)
                }
                drawPath(pathA, vfx.primaryColor.copy(alpha = 0.85f * fadeOut), style = Stroke(width = 7f, cap = StrokeCap.Round))
                drawPath(pathB, MorphinGold.copy(alpha = 0.80f * fadeOut), style = Stroke(width = 5f, cap = StrokeCap.Round))
            }
            2 -> {
                // Vertical Morphin Pillar & Shockwave Ring
                val pillarW = 24f + sin(p * PI).toFloat() * 26f
                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, vfx.primaryColor.copy(alpha = 0.65f * fadeOut), Color.White.copy(alpha = 0.85f * fadeOut), vfx.primaryColor.copy(alpha = 0.65f * fadeOut), Color.Transparent),
                        startX = t.x - pillarW,
                        endX = t.x + pillarW,
                    ),
                    topLeft = Offset(t.x - pillarW, 0f),
                    size = Size(pillarW * 2f, stageSize.height),
                )
            }
            else -> {
                // Multi-Blade Grid Slash Fan
                val r = 42f + p * 46f
                for (s in -1..1) {
                    val dy = s * 18f
                    drawLine(
                        color = if (s == 0) Color.White.copy(alpha = 0.95f * fadeOut) else vfx.primaryColor.copy(alpha = 0.85f * fadeOut),
                        start = Offset(t.x - r, t.y - r * 0.45f + dy),
                        end = Offset(t.x + r, t.y + r * 0.45f + dy),
                        strokeWidth = if (s == 0) 7f else 11f,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
        if (p >= 0.35f) {
            val burst = ((p - 0.35f) / 0.65f).coerceIn(0f, 1f)
            drawEnergyStarBurst(
                center = t,
                radius = 34f + burst * 56f,
                primary = vfx.primaryColor,
                secondary = MorphinGold,
                alpha = (1f - burst * 0.7f) * fadeOut,
                rays = styleRays,
                angleOffset = p * 2.5f + styleSeed,
            )
        }
    }
}

private fun DrawScope.drawWeaponAbilityVfx(
    vfx: CombatVfxState,
    p: Float,
    fadeOut: Float,
    origin: Offset,
    targets: List<Offset>,
) {
    // Forged golden weapon crest surge at Ranger -> crisp gold/primary strike at targets
    val crestR = 30f + sin(p * PI).toFloat() * 24f
    drawCircle(MorphinGold.copy(alpha = 0.85f * fadeOut), radius = crestR, center = origin, style = Stroke(width = 5f))
    targets.forEach { t ->
        val r = 38f + p * 48f
        drawLine(MorphinGold.copy(alpha = 0.85f * fadeOut), origin, t, strokeWidth = 8f * (1f - p * 0.5f), cap = StrokeCap.Round)
        drawCircle(vfx.secondaryColor.copy(alpha = 0.65f * fadeOut), radius = r, center = t, style = Stroke(width = 6f))
        drawEnergyStarBurst(
            center = t,
            radius = 30f + p * 46f,
            primary = MorphinGold,
            secondary = vfx.secondaryColor,
            alpha = fadeOut,
            rays = 10,
            angleOffset = p * 3.1f,
        )
    }
}

private fun DrawScope.drawUltimateImpactVfx(
    vfx: CombatVfxState,
    p: Float,
    fadeOut: Float,
    origin: Offset,
    targets: List<Offset>,
    stageSize: Size,
) {
    // Grand Lv.50 Ultimate impact detonation after the full-screen cinematic
    val center = if (targets.size == 1) targets.first() else Offset(stageSize.width * 0.68f, stageSize.height * 0.52f)
    val shockR = 44f + p * stageSize.maxDimension * 0.58f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.9f * fadeOut), MorphinGold.copy(alpha = 0.75f * fadeOut), vfx.primaryColor.copy(alpha = 0.48f * fadeOut), Color.Transparent),
            center = center,
            radius = shockR,
        ),
        radius = shockR,
        center = center,
    )
    drawCircle(MorphinGold.copy(alpha = 0.92f * fadeOut), radius = shockR * 0.72f, center = center, style = Stroke(width = 9f))
    drawCircle(vfx.primaryColor.copy(alpha = 0.82f * fadeOut), radius = shockR * 0.96f, center = center, style = Stroke(width = 5f))
    targets.forEach { t ->
        drawEnergyStarBurst(
            center = t,
            radius = 48f + p * 78f,
            primary = vfx.primaryColor,
            secondary = MorphinGold,
            alpha = fadeOut,
            rays = 14,
            angleOffset = p * 3.6f,
        )
    }
}

private fun DrawScope.drawEnemyAbilityVfx(
    vfx: CombatVfxState,
    p: Float,
    fadeOut: Float,
    origin: Offset,
    targets: List<Offset>,
) {
    val pulseR = 26f + p * 54f
    drawCircle(ShadowViolet.copy(alpha = 0.70f * fadeOut), radius = pulseR, center = origin, style = Stroke(width = 5f))
    targets.forEach { t ->
        drawLine(RangerCrimson.copy(alpha = 0.78f * fadeOut), origin, t, strokeWidth = 10f * (1f - p * 0.4f), cap = StrokeCap.Round)
        drawLine(ShadowViolet.copy(alpha = 0.85f * fadeOut), origin, t, strokeWidth = 4f, cap = StrokeCap.Round)
        drawCircle(RangerCrimson.copy(alpha = 0.65f * fadeOut), radius = 24f + p * 44f, center = t, style = Stroke(width = 5f))
        drawEnergyStarBurst(
            center = t,
            radius = 26f + p * 40f,
            primary = RangerCrimson,
            secondary = ShadowViolet,
            alpha = fadeOut,
            rays = 8,
            angleOffset = -p * 2.4f,
        )
    }
}

private fun DrawScope.drawArchetypeVfxLayer(
    archetype: CombatArchetype,
    p: Float,
    fadeOut: Float,
    origin: Offset,
    targets: List<Offset>,
) {
    val archColor = archetype.color
    when (archetype) {
        CombatArchetype.VANGUARD -> {
            // Heavy armored hexagonal impact shockwave + bastion barrier ring
            val ringR = 26f + p * 44f
            drawCircle(
                color = archColor.copy(alpha = 0.55f * fadeOut),
                radius = ringR,
                center = origin,
                style = Stroke(width = 4.5f),
            )
            targets.forEach { t ->
                val slamR = 20f + p * 54f
                drawOval(
                    color = archColor.copy(alpha = 0.72f * fadeOut),
                    topLeft = Offset(t.x - slamR, t.y + 18f - slamR * 0.28f),
                    size = Size(slamR * 2f, slamR * 0.56f),
                    style = Stroke(width = 4f),
                )
            }
        }
        CombatArchetype.CONDUIT -> {
            // Crackling violet-cyan Morphin lightning arcs & pulsing rune halo
            val haloR = 28f + sin(p * PI).toFloat() * 16f
            drawCircle(
                color = archColor.copy(alpha = 0.65f * fadeOut),
                radius = haloR,
                center = origin,
                style = Stroke(width = 3.2f),
            )
            targets.forEach { t ->
                val midX = (origin.x + t.x) * 0.5f
                val midY = (origin.y + t.y) * 0.5f - 26f * sin(p * PI * 2).toFloat()
                val arc = Path().apply {
                    moveTo(origin.x, origin.y)
                    lineTo(midX - 10f, midY)
                    lineTo(midX + 12f, midY + 14f)
                    lineTo(t.x, t.y)
                }
                drawPath(arc, color = archColor.copy(alpha = 0.55f * fadeOut), style = Stroke(width = 4f, cap = StrokeCap.Round))
                drawPath(arc, color = Color.White.copy(alpha = 0.75f * fadeOut), style = Stroke(width = 1.6f, cap = StrokeCap.Round))
            }
        }
        CombatArchetype.MARKSMAN -> {
            // Precision cyan lock-on crosshair reticle + high-velocity tracer ticks
            targets.forEach { t ->
                val lockR = (44f - p * 16f).coerceAtLeast(20f)
                drawCircle(archColor.copy(alpha = 0.80f * fadeOut), radius = lockR, center = t, style = Stroke(width = 2.6f))
                drawLine(archColor.copy(alpha = 0.80f * fadeOut), Offset(t.x - lockR - 8f, t.y), Offset(t.x - lockR + 6f, t.y), strokeWidth = 2.6f)
                drawLine(archColor.copy(alpha = 0.80f * fadeOut), Offset(t.x + lockR - 6f, t.y), Offset(t.x + lockR + 8f, t.y), strokeWidth = 2.6f)
                drawLine(archColor.copy(alpha = 0.80f * fadeOut), Offset(t.x, t.y - lockR - 8f), Offset(t.x, t.y - lockR + 6f), strokeWidth = 2.6f)
                drawLine(archColor.copy(alpha = 0.80f * fadeOut), Offset(t.x, t.y + lockR - 6f), Offset(t.x, t.y + lockR + 8f), strokeWidth = 2.6f)
            }
        }
        CombatArchetype.INFILTRATOR -> {
            // Emerald-gold speed afterimage slash ribbons & precision crit glint
            targets.forEach { t ->
                val s = 34f + p * 18f
                drawLine(
                    color = archColor.copy(alpha = 0.72f * fadeOut),
                    start = Offset(t.x - s, t.y - s * 0.55f),
                    end = Offset(t.x + s, t.y + s * 0.55f),
                    strokeWidth = 4.5f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = MorphinGold.copy(alpha = 0.65f * fadeOut),
                    start = Offset(t.x + s * 0.85f, t.y - s * 0.6f),
                    end = Offset(t.x - s * 0.85f, t.y + s * 0.6f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round,
                )
            }
        }
        CombatArchetype.SENTINEL -> {
            // Fortified dual-layered cobalt Aegis barrier rings + impact shield pulse
            val shieldR = 30f + p * 36f
            drawCircle(
                color = archColor.copy(alpha = 0.72f * fadeOut),
                radius = shieldR,
                center = origin,
                style = Stroke(width = 5f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.45f * fadeOut),
                radius = shieldR * 0.76f,
                center = origin,
                style = Stroke(width = 2.4f),
            )
            targets.forEach { t ->
                val pulseR = 22f + p * 34f
                drawCircle(
                    color = archColor.copy(alpha = 0.68f * fadeOut),
                    radius = pulseR,
                    center = t,
                    style = Stroke(width = 3.8f),
                )
            }
        }
        CombatArchetype.ENGINEER -> {
            // Tactical gold calibration matrix & ballistic dampener diamond around caster & targets
            val hexR = 28f + p * 26f
            drawCircle(
                color = archColor.copy(alpha = 0.64f * fadeOut),
                radius = hexR,
                center = origin,
                style = Stroke(width = 3.2f),
            )
            targets.forEach { t ->
                val d = 28f + (1f - p) * 14f
                val diamond = Path().apply {
                    moveTo(t.x, t.y - d)
                    lineTo(t.x + d, t.y)
                    lineTo(t.x, t.y + d)
                    lineTo(t.x - d, t.y)
                    close()
                }
                drawPath(diamond, color = archColor.copy(alpha = 0.74f * fadeOut), style = Stroke(width = 3.4f))
            }
        }
    }
}

private fun DrawScope.drawRangerRangedVfx(
    vfx: CombatVfxState,
    p: Float,
    fadeOut: Float,
    origin: Offset,
    targets: List<Offset>,
) {
    val hits = vfx.hitCount.coerceIn(1, 5)
    targets.forEachIndexed { tIdx, t ->
        // Glowing muzzle burst at attacker hand
        if (p < 0.45f) {
            val muzzleAlpha = (1f - p / 0.45f) * 0.85f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = muzzleAlpha), vfx.primaryColor.copy(alpha = muzzleAlpha * 0.6f), Color.Transparent),
                    center = origin,
                    radius = 32f,
                ),
                radius = 32f,
                center = origin,
            )
        }

        // Staggered plasma bolts for multi-hit ranged volleys
        for (h in 0 until hits) {
            val startP = h * (0.32f / hits)
            val localP = ((p - startP) / 0.56f).coerceIn(0f, 1f)
            if (localP <= 0f) continue
            val yWave = (h - (hits - 1) / 2f) * 14f + sin(localP * PI).toFloat() * (if (h % 2 == 0) -14f else 14f)
            val head = Offset(
                x = origin.x + (t.x - origin.x) * localP,
                y = origin.y + (t.y - origin.y) * localP + yWave * (1f - localP * 0.6f),
            )
            val tailFrac = (localP - 0.28f).coerceAtLeast(0f)
            val tail = Offset(
                x = origin.x + (t.x - origin.x) * tailFrac,
                y = origin.y + (t.y - origin.y) * tailFrac + yWave * (1f - tailFrac * 0.6f),
            )

            if (localP < 0.96f) {
                drawLine(vfx.primaryColor.copy(alpha = 0.48f * fadeOut), tail, head, strokeWidth = 16f, cap = StrokeCap.Round)
                drawLine(vfx.secondaryColor.copy(alpha = 0.85f * fadeOut), tail, head, strokeWidth = 7f, cap = StrokeCap.Round)
                drawLine(Color.White.copy(alpha = 0.95f * fadeOut), tail, head, strokeWidth = 3f, cap = StrokeCap.Round)
                drawCircle(Color.White.copy(alpha = fadeOut), radius = 6.5f, center = head)
            }

            if (localP >= 0.72f) {
                val burstP = ((localP - 0.72f) / 0.28f).coerceIn(0f, 1f)
                drawEnergyStarBurst(
                    center = Offset(t.x + (h - hits / 2f) * 8f, t.y + (tIdx % 2) * 5f),
                    radius = 28f + burstP * 34f,
                    primary = vfx.primaryColor,
                    secondary = MorphinGold,
                    alpha = (1f - burstP) * fadeOut,
                    rays = 6,
                    angleOffset = h * 0.55f,
                )
            }
        }
    }
}

private fun DrawScope.drawRangerMeleeVfx(
    vfx: CombatVfxState,
    p: Float,
    fadeOut: Float,
    origin: Offset,
    targets: List<Offset>,
) {
    val hits = vfx.hitCount.coerceIn(1, 5)
    targets.forEach { t ->
        // Speed dash energy ribbon from attacker to target
        if (p < 0.45f) {
            val trailAlpha = (1f - p / 0.45f) * 0.45f
            drawLine(
                brush = Brush.linearGradient(listOf(Color.Transparent, vfx.primaryColor.copy(alpha = trailAlpha), Color.White.copy(alpha = trailAlpha))),
                start = origin,
                end = t,
                strokeWidth = 14f,
                cap = StrokeCap.Round,
            )
        }

        // Layered sweeping crescent slash arcs per hit
        for (h in 0 until hits) {
            val startP = 0.10f + h * (0.38f / hits)
            val localP = ((p - startP) / 0.48f).coerceIn(0f, 1f)
            if (localP <= 0f) continue
            val arcAlpha = (1f - localP * 0.65f) * fadeOut
            val flip = if (h % 2 == 0) 1f else -1f
            val r = 42f + localP * 26f + h * 5f
            val arcPath = Path().apply {
                moveTo(t.x - r * 0.85f * flip, t.y - r * 0.72f)
                quadraticTo(t.x + r * 0.55f * flip, t.y - r * 0.12f, t.x + r * 0.78f * flip, t.y + r * 0.78f)
            }
            // Outer colored energy bloom
            drawPath(arcPath, color = vfx.primaryColor.copy(alpha = 0.48f * arcAlpha), style = Stroke(width = 20f * (1f - localP * 0.35f), cap = StrokeCap.Round))
            // Mid metallic accent
            drawPath(arcPath, color = MorphinGold.copy(alpha = 0.85f * arcAlpha), style = Stroke(width = 10f * (1f - localP * 0.3f), cap = StrokeCap.Round))
            // Razor white core
            drawPath(arcPath, color = Color.White.copy(alpha = 0.96f * arcAlpha), style = Stroke(width = 4.2f, cap = StrokeCap.Round))

            // Impact shockwave ring & sparks
            if (localP > 0.25f) {
                val ringP = ((localP - 0.25f) / 0.75f).coerceIn(0f, 1f)
                drawCircle(
                    color = vfx.primaryColor.copy(alpha = (1f - ringP) * 0.72f),
                    radius = 18f + ringP * 44f,
                    center = t,
                    style = Stroke(width = 3.5f),
                )
                drawEnergyStarBurst(
                    center = Offset(t.x + flip * 6f, t.y - 4f),
                    radius = 24f + ringP * 32f,
                    primary = MorphinGold,
                    secondary = vfx.primaryColor,
                    alpha = (1f - ringP) * 0.9f,
                    rays = 8,
                    angleOffset = h * 0.6f,
                )
            }
        }
    }
}

private fun DrawScope.drawRangerSpecialVfx(
    vfx: CombatVfxState,
    p: Float,
    fadeOut: Float,
    origin: Offset,
    targets: List<Offset>,
) {
    // Attacker Morphin energy surge ring
    if (p < 0.5f) {
        val chargeP = p / 0.5f
        drawCircle(
            color = MorphinGold.copy(alpha = (1f - chargeP) * 0.75f),
            radius = 24f + chargeP * 42f,
            center = origin,
            style = Stroke(width = 4f),
        )
    }

    targets.forEachIndexed { idx, t ->
        // Converging plasma beam from attacker to each affected tile
        val beamP = (p / 0.65f).coerceIn(0f, 1f)
        val beamHead = Offset(
            x = origin.x + (t.x - origin.x) * beamP,
            y = origin.y + (t.y - origin.y) * beamP,
        )
        drawLine(vfx.primaryColor.copy(alpha = 0.45f * fadeOut), origin, beamHead, strokeWidth = 24f * (1f - p * 0.3f), cap = StrokeCap.Round)
        drawLine(MorphinGold.copy(alpha = 0.85f * fadeOut), origin, beamHead, strokeWidth = 10f * (1f - p * 0.3f), cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = fadeOut), origin, beamHead, strokeWidth = 4f, cap = StrokeCap.Round)

        // Multi-ring detonation + X-cross glare at target
        if (p > 0.25f) {
            val blastP = ((p - 0.25f) / 0.75f).coerceIn(0f, 1f)
            val blastRadius = 24f + blastP * 78f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = (1f - blastP) * 0.85f),
                        vfx.primaryColor.copy(alpha = (1f - blastP) * 0.55f),
                        Color.Transparent,
                    ),
                    center = t,
                    radius = blastRadius,
                ),
                radius = blastRadius,
                center = t,
            )
            drawCircle(MorphinGold.copy(alpha = (1f - blastP) * 0.9f), radius = blastRadius * 0.82f, center = t, style = Stroke(width = 5f))
            drawCircle(vfx.primaryColor.copy(alpha = (1f - blastP) * 0.7f), radius = blastRadius * 1.05f, center = t, style = Stroke(width = 3f))
            drawEnergyStarBurst(
                center = t,
                radius = 34f + blastP * 54f,
                primary = vfx.primaryColor,
                secondary = MorphinGold,
                alpha = (1f - blastP) * fadeOut,
                rays = 10,
                angleOffset = idx * 0.4f + blastP * 0.6f,
            )
        }
    }
}

private fun DrawScope.drawSeasonComboVfx(
    vfx: CombatVfxState,
    p: Float,
    fadeOut: Float,
    origin: Offset,
    targets: List<Offset>,
    stageSize: Size,
) {
    val primaryTarget = targets.first()
    when (vfx.comboStyle) {
        ComboVfxStyle.DRAGON_CANNON -> {
            val beamP = (p / 0.72f).coerceIn(0f, 1f)
            val beamEnd = Offset(
                origin.x + (primaryTarget.x - origin.x) * beamP,
                origin.y + (primaryTarget.y - origin.y) * beamP,
            )
            // Broad prismatic Morphin beam core
            drawLine(vfx.primaryColor.copy(alpha = 0.42f * fadeOut), origin, beamEnd, strokeWidth = 44f, cap = StrokeCap.Round)
            drawLine(MorphinGold.copy(alpha = 0.82f * fadeOut), origin, beamEnd, strokeWidth = 20f, cap = StrokeCap.Round)
            drawLine(Color.White.copy(alpha = fadeOut), origin, beamEnd, strokeWidth = 8f, cap = StrokeCap.Round)

            // Twin spiraling energy helices
            for (step in 0..18) {
                val f = step / 18f
                val sx = origin.x + (beamEnd.x - origin.x) * f
                val sy = origin.y + (beamEnd.y - origin.y) * f
                val wave = sin(f * 16f + p * 18f) * 30f
                drawCircle(vfx.primaryColor.copy(alpha = 0.9f * fadeOut), radius = 14f * (1f - f * 0.25f), center = Offset(sx, sy + wave))
                drawCircle(vfx.secondaryColor.copy(alpha = 0.9f * fadeOut), radius = 14f * (1f - f * 0.25f), center = Offset(sx, sy - wave))
            }
            if (p > 0.42f) {
                val r = ((p - 0.42f) / 0.58f) * 190f
                targets.forEach { t ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.85f * fadeOut), vfx.primaryColor.copy(alpha = 0.55f * fadeOut), Color.Transparent),
                            center = t,
                            radius = r.coerceAtLeast(10f),
                        ),
                        radius = r.coerceAtLeast(10f),
                        center = t,
                    )
                    drawCircle(MorphinGold.copy(alpha = fadeOut), radius = r * 0.72f, center = t, style = Stroke(7f))
                }
            }
        }
        ComboVfxStyle.METEOR_NOVA -> {
            targets.forEachIndexed { idx, t ->
                val delayFrac = (idx * 0.05f).coerceAtMost(0.25f)
                val fallP = ((p - delayFrac) / 0.55f).coerceIn(0f, 1f)
                val start = Offset(t.x - 130f, -50f + idx * 14f)
                val cur = Offset(start.x + (t.x - start.x) * fallP, start.y + (t.y - start.y) * fallP)
                drawLine(vfx.primaryColor.copy(alpha = 0.55f * fadeOut), start, cur, strokeWidth = 26f, cap = StrokeCap.Round)
                drawLine(MorphinGold.copy(alpha = 0.9f * fadeOut), start, cur, strokeWidth = 12f, cap = StrokeCap.Round)
                drawCircle(Color.White.copy(alpha = fadeOut), radius = 18f, center = cur)
                if (fallP > 0.75f) {
                    val blast = ((fallP - 0.75f) / 0.25f) * 125f
                    drawCircle(vfx.primaryColor.copy(alpha = 0.55f * fadeOut), radius = blast, center = t)
                    drawCircle(MorphinGold.copy(alpha = fadeOut), radius = blast * 0.78f, center = t, style = Stroke(6f))
                    drawEnergyStarBurst(t, blast * 0.9f, vfx.primaryColor, MorphinGold, fadeOut, rays = 8)
                }
            }
        }
        ComboVfxStyle.DELTA_JUDGMENT -> {
            targets.forEachIndexed { idx, t ->
                val lockScale = (1.35f - p * 0.45f).coerceAtLeast(0.85f)
                drawCircle(CyberCyan.copy(alpha = fadeOut), radius = 56f * lockScale, center = t, style = Stroke(4.5f))
                drawCircle(vfx.primaryColor.copy(alpha = 0.45f * fadeOut), radius = 40f * lockScale, center = t, style = Stroke(2.5f))
                drawLine(CyberCyan.copy(alpha = fadeOut), Offset(t.x - 74f, t.y), Offset(t.x + 74f, t.y), strokeWidth = 3f)
                drawLine(CyberCyan.copy(alpha = fadeOut), Offset(t.x, t.y - 74f), Offset(t.x, t.y + 74f), strokeWidth = 3f)
                if (p > 0.25f) {
                    val slashP = ((p - 0.25f) / 0.75f).coerceIn(0f, 1f)
                    drawLine(vfx.primaryColor.copy(alpha = 0.75f * fadeOut), Offset(t.x - 72f, t.y - 58f), Offset(t.x + 72f, t.y + 58f), strokeWidth = 16f, cap = StrokeCap.Round)
                    drawLine(Color.White.copy(alpha = fadeOut), Offset(t.x - 72f, t.y - 58f), Offset(t.x + 72f, t.y + 58f), strokeWidth = 6f, cap = StrokeCap.Round)
                    drawLine(CyberCyan.copy(alpha = 0.85f * fadeOut), Offset(t.x + 72f, t.y - 58f), Offset(t.x - 72f, t.y + 58f), strokeWidth = 12f, cap = StrokeCap.Round)
                    drawEnergyStarBurst(t, 36f + slashP * 48f, CyberCyan, MorphinGold, fadeOut, rays = 8, angleOffset = idx * 0.3f)
                }
            }
        }
        ComboVfxStyle.HURRICANE_VORTEX -> {
            val center = Offset(stageSize.width * 0.72f, stageSize.height * 0.52f)
            // Towering emerald/gold cyclone funnel
            for (ring in 1..8) {
                val yOffset = (ring - 4.5f) * 24f
                val radius = (22f + ring * 20f) + sin(p * 14f + ring) * 14f
                drawOval(
                    color = (if (ring % 2 == 0) vfx.primaryColor else vfx.secondaryColor).copy(alpha = 0.82f * fadeOut),
                    topLeft = Offset(center.x - radius, center.y + yOffset - radius * 0.34f),
                    size = Size(radius * 2f, radius * 0.68f),
                    style = Stroke(width = 7f),
                )
            }
            targets.forEach { t ->
                drawEnergyStarBurst(t, 28f + p * 46f, DragonEmerald, CyberCyan, fadeOut, rays = 6, angleOffset = p * 5f)
            }
        }
        ComboVfxStyle.ASTRO_NOVA -> {
            // In Space Orbital Starlight Barrage: deep-space crossbeams + orbital pillars + star flares
            val skyOrigin = Offset(stageSize.width * 0.30f, -20f)
            targets.forEachIndexed { idx, t ->
                val beamP = (p / 0.68f).coerceIn(0f, 1f)
                val tip = Offset(skyOrigin.x + (t.x - skyOrigin.x) * beamP, skyOrigin.y + (t.y - skyOrigin.y) * beamP)
                drawLine(vfx.primaryColor.copy(alpha = 0.45f * fadeOut), skyOrigin, tip, strokeWidth = 28f, cap = StrokeCap.Round)
                drawLine(CyberCyan.copy(alpha = 0.85f * fadeOut), skyOrigin, tip, strokeWidth = 12f, cap = StrokeCap.Round)
                drawLine(Color.White.copy(alpha = fadeOut), skyOrigin, tip, strokeWidth = 5f, cap = StrokeCap.Round)

                if (p > 0.32f) {
                    val novaP = ((p - 0.32f) / 0.68f).coerceIn(0f, 1f)
                    val novaR = 30f + novaP * 92f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.9f * fadeOut), CyberCyan.copy(alpha = 0.55f * fadeOut), vfx.primaryColor.copy(alpha = 0.25f * fadeOut), Color.Transparent),
                            center = t,
                            radius = novaR,
                        ),
                        radius = novaR,
                        center = t,
                    )
                    drawCircle(MorphinGold.copy(alpha = fadeOut), radius = novaR * 0.8f, center = t, style = Stroke(width = 4.5f))
                    drawEnergyStarBurst(t, novaR * 0.95f, CyberCyan, MorphinGold, fadeOut, rays = 12, angleOffset = idx * 0.4f + novaP)
                }
            }
        }
        ComboVfxStyle.SOLARIS_CATACLYSM, ComboVfxStyle.CROSS_STRIKE, null -> {
            val center = primaryTarget
            drawCircle(MorphinGold.copy(alpha = 0.85f * fadeOut), radius = 105f * p, center = center, style = Stroke(6f))
            drawCircle(vfx.secondaryColor.copy(alpha = 0.70f * fadeOut), radius = 74f * p, center = center, style = Stroke(4.5f))
            targets.forEach { t ->
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            MorphinGold.copy(alpha = 0.82f * fadeOut),
                            vfx.primaryColor.copy(alpha = 0.45f * fadeOut),
                            Color.Transparent,
                        ),
                    ),
                    topLeft = Offset(t.x - 32f, 0f),
                    size = Size(64f, t.y + 36f),
                )
                drawEnergyStarBurst(t, 36f + p * 54f, MorphinGold, ShadowViolet, fadeOut, rays = 8)
            }
        }
    }
}

private fun DrawScope.drawZordPhysicalVfx(
    vfx: CombatVfxState,
    p: Float,
    fadeOut: Float,
    origin: Offset,
    target: Offset,
) {
    // Seismic Megazord fist/blade charge impact
    if (p < 0.5f) {
        drawLine(
            brush = Brush.linearGradient(listOf(Color.Transparent, MorphinGold.copy(alpha = 0.75f), Color.White)),
            start = origin,
            end = target,
            strokeWidth = 28f * (1f - p),
            cap = StrokeCap.Round,
        )
    }
    // Dual heavy impact shockwave ovals on the ground + radial sparks
    val shockR = 32f + p * 125f
    drawOval(
        color = MorphinGold.copy(alpha = (1f - p) * 0.9f),
        topLeft = Offset(target.x - shockR, target.y + 24f - shockR * 0.30f),
        size = Size(shockR * 2f, shockR * 0.60f),
        style = Stroke(width = 7f),
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.85f * fadeOut), vfx.primaryColor.copy(alpha = 0.55f * fadeOut), Color.Transparent),
            center = target,
            radius = shockR * 0.9f,
        ),
        radius = shockR * 0.9f,
        center = target,
    )
    drawEnergyStarBurst(target, 42f + p * 68f, MorphinGold, vfx.primaryColor, fadeOut, rays = 10)
}

private fun DrawScope.drawZordBeamVfx(
    vfx: CombatVfxState,
    p: Float,
    fadeOut: Float,
    origin: Offset,
    targets: List<Offset>,
) {
    val muzzle = Offset(origin.x + 34f, origin.y - 16f)
    val t = targets.first()
    val beamWidth = (48f * (1f - p * 0.32f)).coerceAtLeast(16f)

    // Charging reactor flare at Zord chest/shoulders
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = fadeOut), MorphinGold.copy(alpha = 0.8f * fadeOut), Color.Transparent),
            center = muzzle,
            radius = 52f * (1f - p * 0.25f),
        ),
        radius = 52f * (1f - p * 0.25f),
        center = muzzle,
    )

    // Multi-core colossal plasma beam + twin arcing shoulder missile trails
    drawLine(vfx.primaryColor.copy(alpha = 0.55f * fadeOut), muzzle, t, strokeWidth = beamWidth * 1.45f, cap = StrokeCap.Round)
    drawLine(vfx.secondaryColor.copy(alpha = 0.88f * fadeOut), muzzle, t, strokeWidth = beamWidth * 0.72f, cap = StrokeCap.Round)
    drawLine(Color.White.copy(alpha = fadeOut), muzzle, t, strokeWidth = beamWidth * 0.30f, cap = StrokeCap.Round)

    // Arcing twin shoulder missiles converging on target
    for (m in listOf(-1f, 1f)) {
        val mP = (p / 0.75f).coerceIn(0f, 1f)
        val ctrl = Offset((muzzle.x + t.x) * 0.5f, muzzle.y + m * 95f)
        val oneMinus = 1f - mP
        val mx = oneMinus * oneMinus * muzzle.x + 2 * oneMinus * mP * ctrl.x + mP * mP * t.x
        val my = oneMinus * oneMinus * muzzle.y + 2 * oneMinus * mP * ctrl.y + mP * mP * t.y
        drawCircle(MorphinGold.copy(alpha = fadeOut), radius = 9f, center = Offset(mx, my))
        drawCircle(Color.White.copy(alpha = fadeOut), radius = 4.5f, center = Offset(mx, my))
    }

    // Detonation plasma dome on target
    val blastR = 38f + p * 115f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.9f * fadeOut), MorphinGold.copy(alpha = 0.65f * fadeOut), vfx.primaryColor.copy(alpha = 0.35f * fadeOut), Color.Transparent),
            center = t,
            radius = blastR,
        ),
        radius = blastR,
        center = t,
    )
    drawCircle(MorphinGold.copy(alpha = fadeOut), radius = blastR * 0.82f, center = t, style = Stroke(width = 5f))
}

private fun DrawScope.drawZordFinisherVfx(
    vfx: CombatVfxState,
    p: Float,
    fadeOut: Float,
    origin: Offset,
    target: Offset,
    stageSize: Size,
) {
    // 1. Sky-to-Earth Golden Lightning Pillars energizing the Megazord Power Sword
    if (p < 0.55f) {
        val boltAlpha = (1f - p / 0.55f) * 0.92f
        val lightningPath = Path().apply {
            moveTo(origin.x + 26f, 0f)
            lineTo(origin.x + 12f, origin.y * 0.35f)
            lineTo(origin.x + 42f, origin.y * 0.65f)
            lineTo(origin.x + 24f, origin.y - 18f)
        }
        drawPath(lightningPath, color = MorphinGold.copy(alpha = boltAlpha), style = Stroke(width = 16f, cap = StrokeCap.Round))
        drawPath(lightningPath, color = Color.White.copy(alpha = boltAlpha), style = Stroke(width = 6f, cap = StrokeCap.Round))
    }

    // 2. Colossal diagonal Megazord Sword Slash cleaving across the Kaiju
    val slashP = ((p - 0.14f) / 0.52f).coerceIn(0f, 1f)
    if (slashP > 0f) {
        val start = Offset(target.x - 115f, -15f)
        val end = Offset(
            start.x + 220f * slashP,
            start.y + (target.y + 95f) * slashP,
        )
        drawLine(vfx.primaryColor.copy(alpha = 0.60f * fadeOut), start, end, strokeWidth = 44f, cap = StrokeCap.Round)
        drawLine(MorphinGold.copy(alpha = 0.95f * fadeOut), start, end, strokeWidth = 22f, cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = fadeOut), start, end, strokeWidth = 9f, cap = StrokeCap.Round)
    }

    // 3. Secondary cross-slash + Supernova Explosion Ring
    if (p > 0.38f) {
        val boomP = ((p - 0.38f) / 0.62f).coerceIn(0f, 1f)
        val boomR = 45f + boomP * (stageSize.minDimension * 0.58f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = (1f - boomP) * 0.95f),
                    MorphinGold.copy(alpha = (1f - boomP) * 0.72f),
                    vfx.primaryColor.copy(alpha = (1f - boomP) * 0.40f),
                    Color.Transparent,
                ),
                center = target,
                radius = boomR,
            ),
            radius = boomR,
            center = target,
        )
        drawCircle(MorphinGold.copy(alpha = (1f - boomP) * 0.95f), radius = boomR * 0.85f, center = target, style = Stroke(width = 8f))
        drawCircle(Color.White.copy(alpha = (1f - boomP) * 0.85f), radius = boomR * 0.62f, center = target, style = Stroke(width = 4f))
        drawEnergyStarBurst(target, boomR * 0.95f, MorphinGold, vfx.primaryColor, 1f - boomP, rays = 14, angleOffset = boomP * 0.8f)
    }
}

private fun DrawScope.drawEnemyStrikeVfx(
    vfx: CombatVfxState,
    p: Float,
    fadeOut: Float,
    origin: Offset,
    target: Offset,
) {
    // Dark crimson/violet claw slash + shockwave
    val startA = Offset(target.x + 42f, target.y - 36f)
    val endA = Offset(target.x - 42f, target.y + 36f)
    val startB = Offset(target.x + 46f, target.y - 14f)
    val endB = Offset(target.x - 36f, target.y + 44f)
    val slashP = (p / 0.55f).coerceIn(0f, 1f)
    val curEndA = Offset(startA.x + (endA.x - startA.x) * slashP, startA.y + (endA.y - startA.y) * slashP)
    val curEndB = Offset(startB.x + (endB.x - startB.x) * slashP, startB.y + (endB.y - startB.y) * slashP)

    drawLine(RangerCrimson.copy(alpha = 0.65f * fadeOut), startA, curEndA, strokeWidth = 14f, cap = StrokeCap.Round)
    drawLine(Color.White.copy(alpha = fadeOut), startA, curEndA, strokeWidth = 4.5f, cap = StrokeCap.Round)
    drawLine(vfx.primaryColor.copy(alpha = 0.7f * fadeOut), startB, curEndB, strokeWidth = 10f, cap = StrokeCap.Round)
    drawCircle(RangerCrimson.copy(alpha = (1f - p) * 0.78f), radius = 22f + p * 46f, center = target, style = Stroke(width = 4f))
}

private fun DrawScope.drawEnergyStarBurst(
    center: Offset,
    radius: Float,
    primary: Color,
    secondary: Color,
    alpha: Float,
    rays: Int = 8,
    angleOffset: Float = 0f,
) {
    if (alpha <= 0.02f) return
    val clamped = alpha.coerceIn(0f, 1f)
    for (i in 0 until rays) {
        val angle = angleOffset + (i * 2.0 * PI / rays)
        val innerR = radius * 0.22f
        val outerR = radius * (if (i % 2 == 0) 1.0f else 0.68f)
        val start = Offset(center.x + cos(angle).toFloat() * innerR, center.y + sin(angle).toFloat() * innerR)
        val end = Offset(center.x + cos(angle).toFloat() * outerR, center.y + sin(angle).toFloat() * outerR)
        drawLine(
            color = (if (i % 2 == 0) primary else secondary).copy(alpha = clamped),
            start = start,
            end = end,
            strokeWidth = if (i % 2 == 0) 5.5f else 3.5f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = Color.White.copy(alpha = clamped * 0.85f),
            start = start,
            end = Offset(center.x + cos(angle).toFloat() * (outerR * 0.7f), center.y + sin(angle).toFloat() * (outerR * 0.7f)),
            strokeWidth = 2f,
            cap = StrokeCap.Round,
        )
    }
}
