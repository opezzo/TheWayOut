package com.example.combat.battlefield

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.combat.BattleState
import com.example.combat.VfxKind
import com.example.model.TacticalGridEngine
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders the 5-layer dimensional battlefield environment in crisp 90s Arcade HD Pixel Art
 * with Cinematic Lighting:
 * 1. Far Background Atmosphere & Sky Integration (paired with parallax backdrop Image)
 * 2. Midground Architecture, Landmarks & Restrained Animated World Elements
 * 3. Near Environment Framing Props & Combat-Reactive Perimeter Lighting
 * 4. True Perspective Ground Plane, Tactical Pads, & Grounded Unit Contact Shadows
 * 5. Foreground Atmospheric Depth Particles, Light Shafts & Subtle Impact Feedback
 *
 * Strictly zero per-frame allocations for particle arrays — all ambient animation uses
 * deterministic trigonometric progression from [animPhase] and [stageClockSec].
 */
object DimensionalBattlefieldCanvas {

    /**
     * Draws Layers 1–4 underneath combatant sprites and behind PixelVfxEngine background passes.
     */
    fun DrawScope.drawBackdropMidgroundAndGroundLayers(
        environment: BattlefieldEnvironmentSpec,
        camera: BattlefieldCameraState,
        state: BattleState,
        allyPlacements: List<ProjectedCombatantPlacement>,
        enemyPlacements: List<ProjectedCombatantPlacement>,
        baseSpriteScale: Float,
        animPhase: Float,
        stageClockSec: Float,
        vfxProgress: Float,
    ) {
        val w = size.width
        val h = size.height
        val horizonY = camera.horizonYPx
        val vpX = camera.vanishingPointX
        val vfx = state.activeVfx
        val combatFlash = if (vfx != null) {
            val strength = when (vfx.kind) {
                VfxKind.ULTIMATE, VfxKind.COMBO, VfxKind.ZORD_FINISHER -> 0.24f
                VfxKind.GRID_POWER, VfxKind.SPECIAL, VfxKind.ZORD_BEAM, VfxKind.BOSS_PHASE_SHIFT -> 0.16f
                else -> 0.08f
            }
            sin(vfxProgress.coerceIn(0f, 1f) * PI.toFloat()).coerceIn(0f, 1f) * strength
        } else {
            0f
        }
        val activeGlowColor = vfx?.primaryColor ?: environment.horizonGlowColor

        // === LAYER 1: FAR BACKGROUND ATMOSPHERE & HORIZON LIGHTING ===
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.00f to environment.skyZenithColor.copy(alpha = 0.72f),
                    (camera.horizonYFraction * 0.72f).coerceIn(0.05f, 0.30f) to environment.ambientFogColor.copy(alpha = 0.28f),
                    camera.horizonYFraction to environment.horizonGlowColor.copy(alpha = 0.24f + combatFlash * 0.45f),
                    (camera.horizonYFraction + 0.08f).coerceAtMost(0.65f) to Color.Transparent,
                ),
            ),
            topLeft = Offset.Zero,
            size = Size(w, horizonY + h * 0.10f),
        )

        // Subtle atmospheric horizon bloom behind midground landmarks
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    activeGlowColor.copy(alpha = 0.22f + combatFlash * 0.40f),
                    environment.horizonGlowColor.copy(alpha = 0.10f),
                    Color.Transparent,
                ),
                center = Offset(vpX, horizonY),
                radius = w * 0.56f,
            ),
            topLeft = Offset(vpX - w * 0.56f, horizonY - h * 0.16f),
            size = Size(w * 1.12f, h * 0.32f),
        )

        // === LAYER 2: MIDGROUND ENVIRONMENT LANDMARKS & ANIMATED STRUCTURES ===
        drawMidgroundLandmarks(
            environment = environment,
            camera = camera,
            stageClockSec = stageClockSec,
            animPhase = animPhase,
            combatFlash = combatFlash,
        )

        // === LAYER 4 (BASE): PERSPECTIVE GROUND PLANE ===
        drawPerspectiveGroundPlane(
            environment = environment,
            camera = camera,
            state = state,
            stageClockSec = stageClockSec,
            combatFlash = combatFlash,
            activeGlowColor = activeGlowColor,
        )

        // === LAYER 3: NEAR ENVIRONMENT SIDE FRAMING & DESTRUCTION DEBRIS ===
        drawNearEnvironmentFraming(
            environment = environment,
            camera = camera,
            state = state,
            animPhase = animPhase,
            combatFlash = combatFlash,
        )

        // === LAYER 4 (TACTICAL): FORESHORTENED 6v6 FLOOR PADS & UNIT CONTACT SHADOWS ===
        if (!state.inZordPhase) {
            drawPerspectiveTacticalPads(
                camera = camera,
                state = state,
                baseSpriteScale = baseSpriteScale,
                environment = environment,
                animPhase = animPhase,
            )
        } else {
            drawColossalArenaBattleRing(
                camera = camera,
                environment = environment,
                animPhase = animPhase,
                destructionLevel = state.arenaDestructionLevel,
            )
        }

        // Grounded multi-layered contact shadows & rim reflections under every living combatant
        state.allies.forEachIndexed { idx, unit ->
            if (unit.isAlive && idx in allyPlacements.indices) {
                drawUnitGroundedShadow(
                    placement = allyPlacements[idx],
                    rimColor = environment.rimLightColor,
                    unitAccent = unit.primaryColor,
                    isColossal = state.inZordPhase || unit.isZord || unit.isMegazord,
                )
            }
        }
        state.enemies.forEachIndexed { idx, unit ->
            if (unit.isAlive && idx in enemyPlacements.indices) {
                drawUnitGroundedShadow(
                    placement = enemyPlacements[idx],
                    rimColor = environment.rimLightColor,
                    unitAccent = unit.primaryColor,
                    isColossal = state.inZordPhase || unit.isGiant,
                )
            }
        }
    }

    /**
     * Draws Layer 5 (Foreground atmospheric particles, restrained light shafts, edge framing,
     * and subtle combat-reactive lighting) AFTER sprites and VFX so depth feels rich
     * without ever obscuring silhouettes or HUD elements.
     */
    fun DrawScope.drawForegroundAtmosphereLayer(
        environment: BattlefieldEnvironmentSpec,
        camera: BattlefieldCameraState,
        state: BattleState,
        stageClockSec: Float,
        animPhase: Float,
        vfxProgress: Float,
    ) {
        val w = size.width
        val h = size.height
        val vfx = state.activeVfx
        val heavyImpact = vfx != null && when (vfx.kind) {
            VfxKind.ULTIMATE, VfxKind.COMBO, VfxKind.ZORD_FINISHER, VfxKind.GRID_POWER, VfxKind.BOSS_PHASE_SHIFT -> true
            else -> false
        }
        val impactAlpha = if (heavyImpact) {
            sin(vfxProgress.coerceIn(0f, 1f) * PI.toFloat()).coerceIn(0f, 1f) * 0.14f
        } else {
            0f
        }

        // Subtle volumetric diagonal light shafts (kept low-alpha so silhouettes stay razor crisp)
        val shaftDrift = sin(stageClockSec * 0.45f) * w * 0.03f
        val shaftAlpha = (environment.lightShaftAlpha + impactAlpha * 0.4f).coerceAtMost(0.22f)
        for (i in 0..1) {
            val topX = w * (0.20f + i * 0.56f) + shaftDrift * (if (i == 0) 1f else -0.8f)
            val beamW = w * 0.14f
            val skew = if (i == 0) w * 0.09f else -w * 0.09f
            val beamPath = Path().apply {
                moveTo(topX, 0f)
                lineTo(topX + beamW, 0f)
                lineTo(topX + beamW + skew, h * 0.72f)
                lineTo(topX + skew, h * 0.72f)
                close()
            }
            drawPath(
                path = beamPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        environment.lightShaftColor.copy(alpha = shaftAlpha),
                        environment.lightShaftColor.copy(alpha = shaftAlpha * 0.35f),
                        Color.Transparent,
                    ),
                    startY = 0f,
                    endY = h * 0.72f,
                ),
            )
        }

        // Restrained foreground atmospheric particles (12 deterministic motes — zero allocations)
        drawAtmosphereParticles(
            kind = environment.atmosphereKind,
            rimColor = environment.rimLightColor,
            glowColor = environment.horizonGlowColor,
            stageClockSec = stageClockSec,
            parallaxX = camera.parallaxOffsetXPx * 1.35f,
        )

        // Subtle CRT arcade scanline texture (very light, preserves crisp HD pixel art)
        var sy = 0f
        while (sy < h) {
            drawLine(
                color = Color.Black.copy(alpha = 0.042f),
                start = Offset(0f, sy),
                end = Offset(w, sy),
                strokeWidth = 1f,
            )
            sy += 7f
        }

        // Distinct Kaiju / Zord Clash top hazard framing strip
        if (state.inZordPhase) {
            val stripeW = 20f
            var sx = 0f
            var toggle = true
            while (sx < w) {
                drawRect(
                    color = if (toggle) MorphinGold.copy(alpha = 0.42f) else RangerCrimson.copy(alpha = 0.42f),
                    topLeft = Offset(sx, 0f),
                    size = Size(stripeW, 4.5f),
                )
                sx += stripeW
                toggle = !toggle
            }
        }

        // Restrained peripheral turn / impact rim highlight
        if (impactAlpha > 0.01f && vfx != null) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Transparent,
                        vfx.primaryColor.copy(alpha = impactAlpha),
                    ),
                    center = Offset(w * 0.5f, h * 0.52f),
                    radius = w * 0.75f,
                ),
                topLeft = Offset.Zero,
                size = Size(w, h),
            )
        } else if (!state.isPlayerTurn && state.result == null) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Transparent,
                        RangerCrimson.copy(alpha = 0.16f + animPhase * 0.08f),
                    ),
                ),
                topLeft = Offset.Zero,
                size = Size(w, h),
            )
        }
    }

    private fun DrawScope.drawMidgroundLandmarks(
        environment: BattlefieldEnvironmentSpec,
        camera: BattlefieldCameraState,
        stageClockSec: Float,
        animPhase: Float,
        combatFlash: Float,
    ) {
        val w = size.width
        val h = size.height
        val horizonY = camera.horizonYPx
        val px = camera.parallaxOffsetXPx * 0.65f
        val pulse = 0.55f + 0.45f * sin(stageClockSec * 2.1f)

        when (environment.landmarkKind) {
            MidgroundLandmarkKind.CITY_SKYLINE_BEACONS -> {
                // Distant animated searchlights & pulsing skyline roof beacons
                for (i in 0..3) {
                    val bx = w * (0.14f + i * 0.24f) + px
                    val topY = horizonY - h * (0.08f + (i % 2) * 0.05f)
                    val sweep = sin(stageClockSec * (0.7f + i * 0.15f) + i) * w * 0.06f
                    drawLine(
                        color = environment.rimLightColor.copy(alpha = 0.12f + combatFlash * 0.2f),
                        start = Offset(bx, topY),
                        end = Offset(bx + sweep, 0f),
                        strokeWidth = 6f,
                        cap = StrokeCap.Round,
                    )
                    drawCircle(
                        color = (if (i % 2 == 0) CyberCyan else MorphinGold).copy(alpha = 0.45f + pulse * 0.35f),
                        radius = 2.6f,
                        center = Offset(bx, topY),
                    )
                }
            }

            MidgroundLandmarkKind.TOWER_PYLONS, MidgroundLandmarkKind.REACTOR_CONDUITS -> {
                // Twin armored energy conduits flanking the midground horizon
                val pylonXs = listOf(w * 0.12f + px, w * 0.88f + px)
                pylonXs.forEachIndexed { idx, xPos ->
                    val pylonW = w * 0.048f
                    val pylonH = h * 0.26f
                    val topY = horizonY - pylonH * 0.68f
                    drawRect(
                        color = environment.skyZenithColor.copy(alpha = 0.72f),
                        topLeft = Offset(xPos - pylonW / 2f, topY),
                        size = Size(pylonW, pylonH),
                    )
                    val nodeColor = if (environment.landmarkKind == MidgroundLandmarkKind.REACTOR_CONDUITS) {
                        environment.horizonGlowColor
                    } else {
                        environment.rimLightColor
                    }
                    // Animated upward energy charge rings inside each conduit
                    for (seg in 0..3) {
                        val phase = ((stageClockSec * 0.85f + seg * 0.25f + idx * 0.3f) % 1f)
                        val ry = topY + pylonH * (1f - phase)
                        drawRect(
                            color = nodeColor.copy(alpha = (0.35f + 0.45f * sin(phase * PI.toFloat())).coerceIn(0.1f, 0.85f)),
                            topLeft = Offset(xPos - pylonW * 0.32f, ry),
                            size = Size(pylonW * 0.64f, 3.2f),
                        )
                    }
                }
            }

            MidgroundLandmarkKind.ZEDD_LIGHTNING_SPIRES -> {
                // Pulsing crimson spires & crackling dark lightning arcs along the upper horizon
                val spireXs = listOf(w * 0.15f + px, w * 0.85f + px)
                spireXs.forEachIndexed { idx, sx ->
                    val spireH = h * 0.22f
                    val path = Path().apply {
                        moveTo(sx - w * 0.03f, horizonY + 8f)
                        lineTo(sx, horizonY - spireH)
                        lineTo(sx + w * 0.03f, horizonY + 8f)
                        close()
                    }
                    drawPath(path, color = Color(0xFF1A070F).copy(alpha = 0.78f))
                    val arcAlpha = (0.30f + 0.45f * sin(stageClockSec * 4.5f + idx * 2.1f).coerceAtLeast(0f)) + combatFlash * 0.3f
                    drawCircle(
                        color = RangerCrimson.copy(alpha = arcAlpha.coerceIn(0f, 0.85f)),
                        radius = 4.5f + animPhase * 2f,
                        center = Offset(sx, horizonY - spireH),
                    )
                    // Jagged subtle arc between spire tip and upper sky
                    val midX = sx + (if (idx == 0) 1f else -1f) * w * 0.04f * sin(stageClockSec * 3.2f)
                    drawLine(
                        color = MorphinGold.copy(alpha = (arcAlpha * 0.55f).coerceIn(0f, 0.55f)),
                        start = Offset(sx, horizonY - spireH),
                        end = Offset(midX, horizonY - spireH - h * 0.07f),
                        strokeWidth = 1.6f,
                    )
                }
            }

            MidgroundLandmarkKind.FOUNDRY_SMELTERS -> {
                // Glowing molten furnace vents & rising heat shimmer pulses
                for (i in 0..2) {
                    val fx = w * (0.18f + i * 0.32f) + px
                    val ventW = w * 0.10f
                    val ventH = h * 0.045f
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                environment.horizonGlowColor.copy(alpha = 0.34f + pulse * 0.22f),
                                Color.Transparent,
                            ),
                            startY = horizonY - ventH,
                            endY = horizonY + 4f,
                        ),
                        topLeft = Offset(fx - ventW / 2f, horizonY - ventH),
                        size = Size(ventW, ventH + 4f),
                    )
                }
            }

            MidgroundLandmarkKind.THRONE_MONOLITHS -> {
                // Imperial gilded monolith pillars flanking the throne chamber
                val xs = listOf(w * 0.18f + px, w * 0.50f + px * 0.5f, w * 0.82f + px)
                xs.forEachIndexed { idx, mx ->
                    val mw = if (idx == 1) w * 0.065f else w * 0.042f
                    val mh = if (idx == 1) h * 0.20f else h * 0.24f
                    drawRect(
                        color = Color(0xFF1A0D24).copy(alpha = 0.65f),
                        topLeft = Offset(mx - mw / 2f, horizonY - mh * 0.72f),
                        size = Size(mw, mh * 0.78f),
                    )
                    drawLine(
                        color = MorphinGold.copy(alpha = 0.38f + pulse * 0.25f),
                        start = Offset(mx, horizonY - mh * 0.68f),
                        end = Offset(mx, horizonY),
                        strokeWidth = 2f,
                    )
                }
            }

            MidgroundLandmarkKind.HIGHWAY_GANTRIES, MidgroundLandmarkKind.SPEEDWAY_NEON_ARCHES -> {
                // Overhead highway gantry / neon speedway light arch framing the far road
                val archY = horizonY - h * 0.08f
                drawLine(
                    color = environment.groundGridAccent.copy(alpha = 0.42f + pulse * 0.22f),
                    start = Offset(w * 0.10f + px, archY),
                    end = Offset(w * 0.90f + px, archY),
                    strokeWidth = 2.4f,
                )
                for (i in 0..4) {
                    val lx = w * (0.18f + i * 0.16f) + px
                    val blink = 0.35f + 0.50f * sin(stageClockSec * 3.0f - i * 0.7f).coerceAtLeast(0f)
                    drawCircle(
                        color = environment.rimLightColor.copy(alpha = blink),
                        radius = 3f,
                        center = Offset(lx, archY),
                    )
                }
            }

            MidgroundLandmarkKind.CANYON_MESAS -> {
                // Layered rocky mesa silhouette band grounding the canyon horizon
                val ridgePath = Path().apply {
                    moveTo(0f, horizonY + 4f)
                    lineTo(w * 0.12f + px, horizonY - h * 0.07f)
                    lineTo(w * 0.28f + px, horizonY - h * 0.06f)
                    lineTo(w * 0.38f + px, horizonY - h * 0.02f)
                    lineTo(w * 0.64f + px, horizonY - h * 0.03f)
                    lineTo(w * 0.76f + px, horizonY - h * 0.08f)
                    lineTo(w * 0.90f + px, horizonY - h * 0.06f)
                    lineTo(w, horizonY + 4f)
                    close()
                }
                drawPath(ridgePath, color = Color(0xFF241612).copy(alpha = 0.56f))
            }

            MidgroundLandmarkKind.COSMIC_STARS_RINGS -> {
                // Distant rotating orbital ring arc & twinkling star nodes
                drawArc(
                    color = environment.rimLightColor.copy(alpha = 0.24f + pulse * 0.14f),
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(w * 0.12f + px, horizonY - h * 0.18f),
                    size = Size(w * 0.76f, h * 0.32f),
                    style = Stroke(width = 1.8f),
                )
                for (i in 0..6) {
                    val sx = w * (0.09f + i * 0.135f) + px * 0.4f
                    val sy = horizonY * (0.28f + (i % 3) * 0.22f)
                    val twinkle = 0.25f + 0.60f * sin(stageClockSec * 2.4f + i * 1.3f).coerceAtLeast(0f)
                    drawCircle(
                        color = Color.White.copy(alpha = twinkle),
                        radius = 1.8f,
                        center = Offset(sx, sy),
                    )
                }
            }

            MidgroundLandmarkKind.COASTAL_LIGHTHOUSE -> {
                // Distant cliff beacon sweeping gently across the marine mist
                val origin = Offset(w * 0.84f + px, horizonY - h * 0.08f)
                val sweepAngle = (-0.35f + sin(stageClockSec * 0.8f) * 0.25f)
                val beamLen = w * 0.55f
                val endPt = Offset(
                    origin.x - cos(sweepAngle) * beamLen,
                    origin.y + sin(sweepAngle) * beamLen * 0.22f,
                )
                drawLine(
                    color = environment.rimLightColor.copy(alpha = 0.18f + pulse * 0.08f),
                    start = origin,
                    end = endPt,
                    strokeWidth = 10f,
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.72f),
                    radius = 3.2f,
                    center = origin,
                )
            }

            MidgroundLandmarkKind.SUBCRAFT_BULKHEADS -> {
                // Reinforced underwater bulkhead ribs & subtle sonar pulse
                val sonarPhase = (stageClockSec * 0.42f) % 1f
                drawCircle(
                    color = environment.rimLightColor.copy(alpha = (1f - sonarPhase) * 0.26f),
                    radius = w * 0.06f + sonarPhase * w * 0.22f,
                    center = Offset(w * 0.50f + px, horizonY - h * 0.04f),
                    style = Stroke(width = 1.6f),
                )
            }
        }
    }

    private fun DrawScope.drawPerspectiveGroundPlane(
        environment: BattlefieldEnvironmentSpec,
        camera: BattlefieldCameraState,
        state: BattleState,
        stageClockSec: Float,
        combatFlash: Float,
        activeGlowColor: Color,
    ) {
        val w = size.width
        val h = size.height
        val horizonY = camera.horizonYPx
        val vpX = camera.vanishingPointX
        val groundH = (h - horizonY).coerceAtLeast(1f)

        // Rich dimensional floor plane gradient separating ground cleanly from background sky
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.00f to environment.groundFarColor.copy(alpha = 0.74f),
                    0.26f to environment.groundFarColor.copy(alpha = 0.82f),
                    0.72f to environment.groundNearColor.copy(alpha = 0.90f),
                    1.00f to Color(0xFF04060D).copy(alpha = 0.96f),
                ),
                startY = horizonY,
                endY = h,
            ),
            topLeft = Offset(0f, horizonY),
            size = Size(w, groundH),
        )

        // Crisp illuminated horizon rim separating environment sky and floor plane
        val horizonLineColor = when {
            state.inZordPhase -> MorphinGold
            !state.isPlayerTurn -> RangerCrimson
            else -> environment.horizonGlowColor
        }
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    horizonLineColor.copy(alpha = 0.18f),
                    horizonLineColor.copy(alpha = 0.68f + combatFlash * 0.25f),
                    horizonLineColor.copy(alpha = 0.18f),
                ),
            ),
            start = Offset(0f, horizonY),
            end = Offset(w, horizonY),
            strokeWidth = 2.4f,
        )

        // True perspective receding horizontal depth bands (quadratic spacing for foreshortening!)
        val bandCount = 6
        val gridAlphaBase = when (environment.surfaceMaterial) {
            GroundSurfaceMaterial.ASPHALT_GRID, GroundSurfaceMaterial.METAL_DECK, GroundSurfaceMaterial.VAULT_CONDUIT -> 0.20f
            GroundSurfaceMaterial.FOUNDRY_GRATE, GroundSurfaceMaterial.CITADEL_OBSIDIAN -> 0.17f
            GroundSurfaceMaterial.CANYON_ROCK, GroundSurfaceMaterial.COSMIC_SAND, GroundSurfaceMaterial.COASTAL_STONE -> 0.12f
        }
        for (b in 1..bandCount) {
            val t = b.toFloat() / bandCount.toFloat()
            val easedT = t * t // foreshortened spacing: denser near horizon, wider near camera
            val y = horizonY + groundH * easedT
            drawLine(
                color = environment.groundGridAccent.copy(alpha = (gridAlphaBase * (0.40f + 0.60f * t)).coerceAtMost(0.32f)),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1f + t * 0.9f,
            )
        }

        // Converging perspective depth lines radiating from the camera vanishing point
        val rayCount = 8
        for (i in 0..rayCount) {
            val bottomFrac = -0.20f + (i.toFloat() / rayCount.toFloat()) * 1.40f
            val bottomX = w * bottomFrac
            val topX = vpX + (bottomX - vpX) * 0.22f
            drawLine(
                color = environment.groundGridAccent.copy(alpha = gridAlphaBase * 0.88f),
                start = Offset(topX, horizonY),
                end = Offset(bottomX, h),
                strokeWidth = 1.25f,
            )
        }

        // Subtle animated Morphin Grid / environmental energy pulse travelling along center tactical meridian
        val pulseT = (stageClockSec * 0.35f) % 1f
        val pulseY = horizonY + groundH * (pulseT * pulseT)
        drawLine(
            color = activeGlowColor.copy(alpha = (1f - pulseT) * 0.18f),
            start = Offset(w * 0.12f, pulseY),
            end = Offset(w * 0.88f, pulseY),
            strokeWidth = 1.8f,
        )

        // Subtle center battlefield spotlight pool to frame combatant silhouettes
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    activeGlowColor.copy(alpha = 0.10f + combatFlash * 0.28f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.50f, horizonY + groundH * 0.46f),
                radius = w * 0.46f,
            ),
            topLeft = Offset(w * 0.04f, horizonY + groundH * 0.14f),
            size = Size(w * 0.92f, groundH * 0.64f),
        )
    }

    private fun DrawScope.drawNearEnvironmentFraming(
        environment: BattlefieldEnvironmentSpec,
        camera: BattlefieldCameraState,
        state: BattleState,
        animPhase: Float,
        combatFlash: Float,
    ) {
        val w = size.width
        val h = size.height
        val horizonY = camera.horizonYPx
        val px = camera.parallaxOffsetXPx * 1.15f

        // Crisp left/right perspective shoulder rails framing the combat zone without covering units
        val railColor = environment.rimLightColor.copy(alpha = 0.22f + animPhase * 0.08f + combatFlash * 0.22f)
        drawLine(
            color = railColor,
            start = Offset(w * 0.06f + px * 0.25f, horizonY + h * 0.02f),
            end = Offset(0f, h * 0.92f),
            strokeWidth = 2.6f,
        )
        drawLine(
            color = railColor,
            start = Offset(w * 0.94f + px * 0.25f, horizonY + h * 0.02f),
            end = Offset(w, h * 0.92f),
            strokeWidth = 2.6f,
        )

        // Progressive visual terrain cracks for Colossal / Zord arena destruction levels (1..3)
        if (state.inZordPhase && state.arenaDestructionLevel > 0) {
            val cracks = state.arenaDestructionLevel.coerceIn(1, 3)
            for (c in 0 until cracks) {
                val cx = w * (0.34f + c * 0.16f)
                val cy = horizonY + (h - horizonY) * (0.48f + (c % 2) * 0.18f)
                drawLine(
                    color = Color(0xFF070508).copy(alpha = 0.72f),
                    start = Offset(cx - 22f, cy - 6f),
                    end = Offset(cx + 26f, cy + 10f),
                    strokeWidth = 2.5f,
                )
                drawLine(
                    color = environment.horizonGlowColor.copy(alpha = 0.35f),
                    start = Offset(cx - 20f, cy - 5f),
                    end = Offset(cx + 24f, cy + 11f),
                    strokeWidth = 1.1f,
                )
            }
        }
    }

    private fun DrawScope.drawPerspectiveTacticalPads(
        camera: BattlefieldCameraState,
        state: BattleState,
        baseSpriteScale: Float,
        environment: BattlefieldEnvironmentSpec,
        animPhase: Float,
    ) {
        val w = camera.stageWidthPx
        val h = camera.stageHeightPx
        for (slot in 0 until TacticalGridEngine.TOTAL_SLOTS) {
            val isFront = TacticalGridEngine.isFrontSlot(slot)

            val allyProj = BattlefieldCameraAndProjection.projectTacticalSlot(
                slot = slot,
                isAllySide = true,
                camera = camera,
                baseSpriteScale = baseSpriteScale,
            )
            val aPadW = w * 0.132f * allyProj.perspectiveScale
            val aPadH = h * 0.072f * allyProj.perspectiveScale
            val aOccupied = state.allies.any { it.isAlive && it.gridSlot == slot }
            val aColor = if (isFront) DragonEmerald else CyberCyan
            drawOval(
                color = aColor.copy(alpha = if (aOccupied) 0.19f + animPhase * 0.05f else 0.055f),
                topLeft = Offset(allyProj.footAnchor.x - aPadW / 2f, allyProj.footAnchor.y - aPadH * 0.50f),
                size = Size(aPadW, aPadH),
            )
            drawOval(
                color = aColor.copy(alpha = if (aOccupied) 0.56f else 0.18f),
                topLeft = Offset(allyProj.footAnchor.x - aPadW / 2f, allyProj.footAnchor.y - aPadH * 0.50f),
                size = Size(aPadW, aPadH),
                style = Stroke(width = if (isFront) 1.7f else 1.15f),
            )

            val enemyProj = BattlefieldCameraAndProjection.projectTacticalSlot(
                slot = slot,
                isAllySide = false,
                camera = camera,
                baseSpriteScale = baseSpriteScale,
            )
            val ePadW = w * 0.132f * enemyProj.perspectiveScale
            val ePadH = h * 0.072f * enemyProj.perspectiveScale
            val eOccupied = state.enemies.any { it.isAlive && it.gridSlot == slot }
            val eColor = if (isFront) RangerCrimson else environment.groundGridAccent
            drawOval(
                color = eColor.copy(alpha = if (eOccupied) 0.19f + animPhase * 0.05f else 0.055f),
                topLeft = Offset(enemyProj.footAnchor.x - ePadW / 2f, enemyProj.footAnchor.y - ePadH * 0.50f),
                size = Size(ePadW, ePadH),
            )
            drawOval(
                color = eColor.copy(alpha = if (eOccupied) 0.56f else 0.18f),
                topLeft = Offset(enemyProj.footAnchor.x - ePadW / 2f, enemyProj.footAnchor.y - ePadH * 0.50f),
                size = Size(ePadW, ePadH),
                style = Stroke(width = if (isFront) 1.7f else 1.15f),
            )
        }
    }

    private fun DrawScope.drawColossalArenaBattleRing(
        camera: BattlefieldCameraState,
        environment: BattlefieldEnvironmentSpec,
        animPhase: Float,
        destructionLevel: Int,
    ) {
        val w = camera.stageWidthPx
        val h = camera.stageHeightPx
        val ringW = w * 0.84f
        val ringH = h * 0.24f
        val center = Offset(w * 0.50f, camera.horizonYPx + camera.groundPlaneHeightPx * 0.62f)
        drawOval(
            color = environment.horizonGlowColor.copy(alpha = 0.08f + animPhase * 0.03f),
            topLeft = Offset(center.x - ringW / 2f, center.y - ringH / 2f),
            size = Size(ringW, ringH),
        )
        drawOval(
            color = (if (destructionLevel >= 2) RangerCrimson else MorphinGold).copy(alpha = 0.34f),
            topLeft = Offset(center.x - ringW / 2f, center.y - ringH / 2f),
            size = Size(ringW, ringH),
            style = Stroke(width = 2.0f),
        )
    }

    private fun DrawScope.drawUnitGroundedShadow(
        placement: ProjectedCombatantPlacement,
        rimColor: Color,
        unitAccent: Color,
        isColossal: Boolean,
    ) {
        val cx = placement.footAnchor.x
        val cy = placement.footAnchor.y
        val rx = placement.shadowRadiusX
        val ry = placement.shadowRadiusY

        // Soft outer cast ground shadow
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Black.copy(alpha = if (isColossal) 0.72f else 0.58f),
                    Color.Black.copy(alpha = 0.22f),
                    Color.Transparent,
                ),
                center = Offset(cx, cy),
                radius = rx * 1.25f,
            ),
            topLeft = Offset(cx - rx * 1.25f, cy - ry * 1.15f),
            size = Size(rx * 2.50f, ry * 2.30f),
        )

        // Core ambient occlusion footprint directly under feet/treads
        drawOval(
            color = Color(0xFF04060A).copy(alpha = if (isColossal) 0.78f else 0.64f),
            topLeft = Offset(cx - rx * 0.78f, cy - ry * 0.62f),
            size = Size(rx * 1.56f, ry * 1.24f),
        )

        // Subtle environment-matched rim reflection anchoring sprite to floor material
        drawOval(
            color = rimColor.copy(alpha = if (isColossal) 0.22f else 0.14f),
            topLeft = Offset(cx - rx * 0.92f, cy - ry * 0.72f),
            size = Size(rx * 1.84f, ry * 1.44f),
            style = Stroke(width = if (isColossal) 1.5f else 1.0f),
        )
        if (isColossal) {
            drawOval(
                color = unitAccent.copy(alpha = 0.18f),
                topLeft = Offset(cx - rx * 1.12f, cy - ry * 0.92f),
                size = Size(rx * 2.24f, ry * 1.84f),
                style = Stroke(width = 1.2f),
            )
        }
    }

    private fun DrawScope.drawAtmosphereParticles(
        kind: AtmosphereParticleKind,
        rimColor: Color,
        glowColor: Color,
        stageClockSec: Float,
        parallaxX: Float,
    ) {
        val w = size.width
        val h = size.height
        val count = 12
        for (i in 0 until count) {
            val seed = (i * 0.6180339f) % 1f
            val speed = 0.08f + (i % 4) * 0.035f
            val cycle = (stageClockSec * speed + seed) % 1f
            val x = when (kind) {
                AtmosphereParticleKind.DUST_DRIFT, AtmosphereParticleKind.SEA_MIST ->
                    ((seed + stageClockSec * (0.04f + (i % 3) * 0.015f)) % 1f) * w + parallaxX
                else ->
                    (seed * w + sin(stageClockSec * 1.1f + i * 1.7f) * 14f + parallaxX)
            }.let { ((it % w) + w) % w }
            val y = when (kind) {
                AtmosphereParticleKind.SPARK_EMBER, AtmosphereParticleKind.STEAM_PLUME, AtmosphereParticleKind.NEON_MOTE ->
                    h * (1f - cycle * 0.82f)
                AtmosphereParticleKind.STAR_SHIMMER ->
                    h * (0.08f + seed * 0.42f)
                AtmosphereParticleKind.ENERGY_STATIC ->
                    h * (0.18f + ((seed * 1.37f + cycle) % 0.72f))
                AtmosphereParticleKind.DUST_DRIFT, AtmosphereParticleKind.SEA_MIST ->
                    h * (0.28f + seed * 0.64f) + sin(stageClockSec * 1.3f + i) * 6f
            }
            val fade = sin(cycle * PI.toFloat()).coerceIn(0f, 1f)
            val particleColor = when (kind) {
                AtmosphereParticleKind.SPARK_EMBER -> if (i % 2 == 0) glowColor else MorphinGold
                AtmosphereParticleKind.STAR_SHIMMER -> Color.White
                AtmosphereParticleKind.SEA_MIST, AtmosphereParticleKind.STEAM_PLUME -> rimColor
                else -> if (i % 2 == 0) rimColor else glowColor
            }
            val radius = when (kind) {
                AtmosphereParticleKind.SEA_MIST, AtmosphereParticleKind.STEAM_PLUME -> 5.5f + (i % 3) * 2.5f
                AtmosphereParticleKind.SPARK_EMBER -> 1.8f + (i % 2) * 1.1f
                else -> 1.6f + (i % 3) * 0.9f
            }
            val alpha = when (kind) {
                AtmosphereParticleKind.SEA_MIST, AtmosphereParticleKind.STEAM_PLUME -> fade * 0.14f
                AtmosphereParticleKind.STAR_SHIMMER -> (0.22f + 0.50f * fade)
                else -> fade * 0.46f
            }
            drawCircle(
                color = particleColor.copy(alpha = alpha),
                radius = radius,
                center = Offset(x, y),
            )
        }
    }
}
