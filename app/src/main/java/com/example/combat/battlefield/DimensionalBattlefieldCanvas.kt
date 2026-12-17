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
import com.example.combat.battlefield.living.LivingEnvironmentController
import com.example.combat.battlefield.living.LivingEnvironmentRenderer
import com.example.combat.battlefield.living.LivingEnvironmentRuntimeState
import com.example.model.TacticalGridEngine
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders the 5-layer straight-on fighting-game battlefield environment in crisp 90s Arcade HD
 * Pixel Art with Cinematic Lighting (inspired by straight-on Mortal Kombat X environmental staging):
 * 1. Far Background Sky & Open Backdrop Integration (reveals environment artwork cleanly above the horizon)
 * 2. Upright Midground Architecture, Landmarks & Restrained Animated World Elements
 * 3. Straight-On Stage Curb, Parapet Seam & Near-Stage Architectural Framing Pillars
 * 4. Shallow Straight-On Fighting-Plane Floor Deck, Low-Profile Tactical Stance Markers & Grounded Shadows
 * 5. Foreground Stage Apron Framing, Atmospheric Depth Particles, Light Shafts & Subtle Impact Feedback
 *
 * Strictly zero per-frame allocations for particle arrays — all ambient animation uses
 * deterministic trigonometric progression from [animPhase] and [stageClockSec].
 */
object DimensionalBattlefieldCanvas {

    private val scratchBeamPath = Path()
    private val scratchLandmarkPath = Path()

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
        livingController: LivingEnvironmentController? = null,
        livingRuntimeState: LivingEnvironmentRuntimeState? = null,
        eligibleRangerObjectIds: Set<String> = emptySet(),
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

        // === LAYER 1: OPEN STRAIGHT-ON BACKDROP ATMOSPHERE & HORIZON LIGHTING ===
        // Keep the mid-upper sky transparent enough for the pixel-art environment backdrop to shine clearly
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.00f to environment.skyZenithColor.copy(alpha = 0.44f),
                    0.34f to environment.ambientFogColor.copy(alpha = 0.12f),
                    0.78f to environment.ambientFogColor.copy(alpha = 0.20f),
                    1.00f to environment.horizonGlowColor.copy(alpha = 0.28f + combatFlash * 0.42f),
                ),
                startY = 0f,
                endY = horizonY,
            ),
            topLeft = Offset.Zero,
            size = Size(w, horizonY),
        )

        // Atmospheric horizon mist/glow separating distant backdrop from midground structures
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    activeGlowColor.copy(alpha = 0.20f + combatFlash * 0.36f),
                    environment.horizonGlowColor.copy(alpha = 0.08f),
                    Color.Transparent,
                ),
                center = Offset(vpX, horizonY),
                radius = w * 0.58f,
            ),
            topLeft = Offset(vpX - w * 0.58f, horizonY - h * 0.18f),
            size = Size(w * 1.16f, h * 0.30f),
        )

        // === LAYER 2: UPRIGHT MIDGROUND ARCHITECTURAL LANDMARKS ===
        drawMidgroundLandmarks(
            environment = environment,
            camera = camera,
            stageClockSec = stageClockSec,
            animPhase = animPhase,
            combatFlash = combatFlash,
        )
        if (livingController != null) {
            with(LivingEnvironmentRenderer) {
                drawLivingMidgroundLayer(
                    controller = livingController,
                    camera = camera,
                )
            }
        }

        if (environment.isZeroGravitySpaceOrSky) {
            drawZeroGravitySpaceAndSkyContinuum(
                environment = environment,
                camera = camera,
                stageClockSec = stageClockSec,
                combatFlash = combatFlash,
                activeGlowColor = activeGlowColor,
            )
        } else {
            // === LAYER 4 (BASE): STRAIGHT-ON FIGHTING-PLANE FLOOR DECK & ARCHITECTURAL CURB ===
            drawStraightOnFightingFloor(
                environment = environment,
                camera = camera,
                state = state,
                stageClockSec = stageClockSec,
                combatFlash = combatFlash,
                activeGlowColor = activeGlowColor,
            )

            // === LAYER 3: NEAR-STAGE ARCHITECTURAL FRAMING & DESTRUCTION DEBRIS ===
            drawNearStageFraming(
                environment = environment,
                camera = camera,
                state = state,
                animPhase = animPhase,
                combatFlash = combatFlash,
            )
            drawPerspectiveWallMachinery(
                environment = environment,
                camera = camera,
                stageClockSec = stageClockSec,
                animPhase = animPhase,
            )

            // === LAYER 4 (TACTICAL): LOW-PROFILE FIGHTING-PLANE STANCE MARKERS & UNIT CONTACT SHADOWS ===
            if (!state.inZordPhase) {
                drawStraightOnTacticalStanceMarkers(
                    camera = camera,
                    state = state,
                    baseSpriteScale = baseSpriteScale,
                    environment = environment,
                    animPhase = animPhase,
                )
            } else {
                drawColossalFightingZoneBand(
                    camera = camera,
                    state = state,
                    allyPlacements = allyPlacements,
                    enemyPlacements = enemyPlacements,
                    environment = environment,
                    animPhase = animPhase,
                    destructionLevel = state.arenaDestructionLevel,
                )
            }
        }

        if (livingController != null && livingRuntimeState != null) {
            with(LivingEnvironmentRenderer) {
                drawLivingObjectsAndHazardsLayer(
                    controller = livingController,
                    runtimeState = livingRuntimeState,
                    camera = camera,
                    eligibleRangerObjectIds = eligibleRangerObjectIds,
                )
            }
        }

        // Grounded multi-layered contact shadows & rim reflections anchoring every fighter onto the floor
        // (or zero-gravity thruster aura in open space/atmosphere scenes)
        state.allies.forEachIndexed { idx, unit ->
            if (unit.isAlive && idx in allyPlacements.indices) {
                if (environment.isZeroGravitySpaceOrSky) {
                    drawUnitZeroGravityThrusterAura(
                        placement = allyPlacements[idx],
                        rimColor = environment.rimLightColor,
                        unitAccent = unit.primaryColor,
                        stageClockSec = stageClockSec,
                        seedIndex = idx,
                    )
                } else {
                    drawUnitGroundedShadow(
                        placement = allyPlacements[idx],
                        rimColor = environment.rimLightColor,
                        unitAccent = unit.primaryColor,
                        isColossal = state.inZordPhase || unit.isZord || unit.isMegazord,
                    )
                }
            }
        }
        state.enemies.forEachIndexed { idx, unit ->
            if (unit.isAlive && idx in enemyPlacements.indices) {
                if (environment.isZeroGravitySpaceOrSky) {
                    drawUnitZeroGravityThrusterAura(
                        placement = enemyPlacements[idx],
                        rimColor = environment.rimLightColor,
                        unitAccent = unit.primaryColor,
                        stageClockSec = stageClockSec,
                        seedIndex = idx + 10,
                    )
                } else {
                    drawUnitGroundedShadow(
                        placement = enemyPlacements[idx],
                        rimColor = environment.rimLightColor,
                        unitAccent = unit.primaryColor,
                        isColossal = state.inZordPhase || unit.isGiant,
                    )
                }
            }
        }
    }

    private fun DrawScope.drawZeroGravitySpaceAndSkyContinuum(
        environment: BattlefieldEnvironmentSpec,
        camera: BattlefieldCameraState,
        stageClockSec: Float,
        combatFlash: Float,
        activeGlowColor: Color,
    ) {
        val w = size.width
        val h = size.height
        val horizonY = camera.horizonYPx
        val isUpperAtmosphere = environment.id == "env_act3_upper_atmosphere"

        // Translucent atmospheric/deep-space depth veil so the full-bleed space/sky artwork
        // shows right through the lower stage without any flat floor, parapet curb, or pavement grid.
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    environment.ambientFogColor.copy(alpha = if (isUpperAtmosphere) 0.16f else 0.18f),
                    environment.skyZenithColor.copy(alpha = if (isUpperAtmosphere) 0.28f else 0.34f),
                ),
                startY = horizonY * 0.85f,
                endY = h,
            ),
            topLeft = Offset(0f, horizonY * 0.85f),
            size = Size(w, (h - horizonY * 0.85f).coerceAtLeast(1f)),
        )

        if (isUpperAtmosphere) {
            // Drifting stratospheric cloud wisps & upper-atmosphere slipstream streaks below the ships
            for (i in 0 until 7) {
                val drift = ((stageClockSec * (0.045f + (i % 3) * 0.018f) + i * 0.17f) % 1.25f) - 0.12f
                val cx = w * (1.05f - drift)
                val cy = horizonY + (h - horizonY) * (0.18f + (i * 0.12f) % 0.72f)
                val cloudW = w * (0.24f + (i % 3) * 0.09f)
                val cloudH = h * (0.042f + (i % 2) * 0.018f)
                drawOval(
                    color = environment.rimLightColor.copy(alpha = 0.11f + (i % 3) * 0.03f),
                    topLeft = Offset(cx - cloudW * 0.5f, cy - cloudH * 0.5f),
                    size = Size(cloudW, cloudH),
                )
            }
            for (s in 0 until 10) {
                val slip = ((stageClockSec * 0.55f + s * 0.13f) % 1f)
                val sx = w * (1f - slip)
                val sy = h * (0.34f + (s * 0.062f) % 0.58f)
                val streakLen = w * (0.07f + (s % 3) * 0.03f)
                drawLine(
                    color = Color.White.copy(alpha = 0.16f),
                    start = Offset(sx, sy),
                    end = Offset(sx + streakLen, sy),
                    strokeWidth = 1.6f,
                )
            }
        } else {
            // Deep-space nebula glow & starfield continuing seamlessly across the lower half of the screen
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        environment.horizonGlowColor.copy(alpha = 0.18f + combatFlash * 0.08f),
                        environment.ambientFogColor.copy(alpha = 0.09f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.48f, h * 0.74f),
                    radius = w * 0.52f,
                ),
                topLeft = Offset(0f, horizonY),
                size = Size(w, (h - horizonY).coerceAtLeast(1f)),
            )
        }

        // Foreground & lower-stage starfield so deep space / upper stratosphere feels open and three-dimensional
        val starCount = if (isUpperAtmosphere) 16 else 34
        for (i in 0 until starCount) {
            val seed = (i * 97 + 31) % 100
            val driftX = (stageClockSec * (0.018f + (i % 4) * 0.009f)) % 1f
            val sx = ((seed / 100f) - driftX + 1f) % 1f * w
            val sy = horizonY * 0.65f + ((i * 53 + 19) % 100) / 100f * (h - horizonY * 0.65f)
            val twinkle = 0.35f + 0.65f * kotlin.math.abs(sin((stageClockSec * 1.9f + i * 0.7f).toDouble())).toFloat()
            val starRadius = if (i % 6 == 0) 2.2f else 1.35f
            val starColor = when {
                i % 5 == 0 -> environment.rimLightColor
                i % 3 == 0 -> activeGlowColor
                else -> Color.White
            }
            drawCircle(
                color = starColor.copy(alpha = (if (isUpperAtmosphere) 0.42f else 0.78f) * twinkle),
                radius = starRadius,
                center = Offset(sx, sy),
            )
        }
    }

    private fun DrawScope.drawUnitZeroGravityThrusterAura(
        placement: ProjectedCombatantPlacement,
        rimColor: Color,
        unitAccent: Color,
        stageClockSec: Float,
        seedIndex: Int,
    ) {
        val pulse = 0.82f + 0.18f * sin((stageClockSec * 4.2f + seedIndex * 1.3f).toDouble()).toFloat()
        val rx = placement.shadowRadiusX * 0.88f * pulse
        val ry = placement.shadowRadiusY * 0.72f * pulse
        val center = Offset(placement.footAnchor.x, placement.footAnchor.y - ry * 0.35f)
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    rimColor.copy(alpha = 0.26f * pulse),
                    unitAccent.copy(alpha = 0.12f * pulse),
                    Color.Transparent,
                ),
                center = center,
                radius = rx.coerceAtLeast(12f),
            ),
            topLeft = Offset(center.x - rx, center.y - ry),
            size = Size(rx * 2f, ry * 2f),
        )
    }

    /**
     * Draws Layer 5 (Foreground stage apron lip, restrained depth particles, volumetric light shafts,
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
        livingController: LivingEnvironmentController? = null,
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

        // Subtle volumetric diagonal light shafts from upper stage lighting rig/sky
        val ambientThrottle = livingController?.effectiveAmbientThrottle ?: 1.0f
        val shaftDrift = sin(stageClockSec * 0.45f) * w * 0.03f
        val shaftAlpha = ((environment.lightShaftAlpha + impactAlpha * 0.4f) * ambientThrottle).coerceAtMost(0.20f)
        for (i in 0..1) {
            val topX = w * (0.18f + i * 0.58f) + shaftDrift * (if (i == 0) 1f else -0.8f)
            val beamW = w * 0.13f
            val skew = if (i == 0) w * 0.08f else -w * 0.08f
            scratchBeamPath.reset()
            scratchBeamPath.moveTo(topX, 0f)
            scratchBeamPath.lineTo(topX + beamW, 0f)
            scratchBeamPath.lineTo(topX + beamW + skew, h * 0.78f)
            scratchBeamPath.lineTo(topX + skew, h * 0.78f)
            scratchBeamPath.close()
            drawPath(
                path = scratchBeamPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        environment.lightShaftColor.copy(alpha = shaftAlpha),
                        environment.lightShaftColor.copy(alpha = shaftAlpha * 0.32f),
                        Color.Transparent,
                    ),
                    startY = 0f,
                    endY = h * 0.78f,
                ),
            )
        }

        // Restrained foreground atmospheric particles (12 deterministic motes — zero allocations)
        drawAtmosphereParticles(
            kind = environment.atmosphereKind,
            rimColor = environment.rimLightColor,
            glowColor = environment.horizonGlowColor,
            stageClockSec = stageClockSec,
            parallaxX = camera.parallaxOffsetXPx * 1.45f,
            ambientThrottle = ambientThrottle,
        )

        // Pooled combat-reactive environmental lighting echoes (throttled during intense combat)
        if (livingController != null) {
            with(LivingEnvironmentRenderer) {
                drawLivingForegroundReactionsLayer(
                    controller = livingController,
                    camera = camera,
                )
            }
        }

        // Act III environmental storytelling overlays (upper-atmosphere fog, EMP pulse, distinct ship interiors, Grid mutation portal)
        state.environmentCue?.let { cue ->
            drawAct3EnvironmentCueOverlay(
                cue = cue,
                camera = camera,
                stageClockSec = stageClockSec,
            )
        }

        if (!environment.isZeroGravitySpaceOrSky) {
            // Subtle foreground stage apron silhouette at bottom edge for MK-style foreground depth framing
            val apronTop = (camera.groundBottomY - h * 0.015f).coerceAtLeast(h * 0.90f)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFF03050B).copy(alpha = 0.58f),
                        Color(0xFF020408).copy(alpha = 0.84f),
                    ),
                    startY = apronTop,
                    endY = h,
                ),
                topLeft = Offset(0f, apronTop),
                size = Size(w, (h - apronTop).coerceAtLeast(1f)),
            )

            // Prompt 4 Reusable Game-Wide Foreground Environmental Framing (peripheral edges only —
            // hanging cables, corner girders, rotating foreground gear silhouettes, ambient warning lights;
            // strictly outside central combatant band so Rangers, enemies, and HUD stay 100% clear)
            drawDimensionalForegroundFraming(
                environment = environment,
                camera = camera,
                stageClockSec = stageClockSec,
                animPhase = animPhase,
            )
        }

        // Subtle CRT arcade scanline texture (very light, preserves crisp HD pixel art)
        var sy = 0f
        while (sy < h) {
            drawLine(
                color = Color.Black.copy(alpha = 0.036f),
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
                    center = Offset(w * 0.5f, h * 0.62f),
                    radius = w * 0.78f,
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
                        RangerCrimson.copy(alpha = 0.14f + animPhase * 0.07f),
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

        // Distinct architectural silhouettes for Machine Moon Base Floors 2–5 so each floor
        // communicates its unique mechanical bay rather than reading as a recolored copy.
        when (environment.id) {
            "env_moon_f2_power_workshop" -> {
                // Twin brass dynamo stator coils + overhead amber power busbar conduits
                val coilXs = listOf(w * 0.14f + px, w * 0.86f + px)
                coilXs.forEach { cx ->
                    val cw = w * 0.095f
                    val ch = h * 0.24f
                    drawRect(
                        color = Color(0xFF241B0D).copy(alpha = 0.78f),
                        topLeft = Offset(cx - cw * 0.5f, horizonY - ch),
                        size = Size(cw, ch),
                    )
                    for (ring in 0..3) {
                        val ry = horizonY - ch * (0.20f + ring * 0.20f)
                        drawLine(
                            color = MorphinGold.copy(alpha = 0.42f + pulse * 0.30f),
                            start = Offset(cx - cw * 0.58f, ry),
                            end = Offset(cx + cw * 0.58f, ry),
                            strokeWidth = 3.2f,
                        )
                    }
                }
                drawLine(
                    color = MorphinGold.copy(alpha = 0.28f + pulse * 0.24f),
                    start = Offset(w * 0.14f + px, horizonY - h * 0.21f),
                    end = Offset(w * 0.86f + px, horizonY - h * 0.21f),
                    strokeWidth = 2.4f,
                )
                return
            }
            "env_moon_f3_targeting_gallery" -> {
                // Cobalt tactical rangefinder towers & slow optical radar dish sweep
                val towerXs = listOf(w * 0.13f + px, w * 0.87f + px)
                towerXs.forEachIndexed { idx, tx ->
                    val tw = w * 0.062f
                    val th = h * 0.29f
                    drawRect(
                        color = Color(0xFF0E1B30).copy(alpha = 0.78f),
                        topLeft = Offset(tx - tw * 0.5f, horizonY - th),
                        size = Size(tw, th),
                    )
                    val dishY = horizonY - th * 0.82f
                    val sweep = sin(stageClockSec * 1.2f + idx * 1.6f) * w * 0.10f
                    drawLine(
                        color = Color(0xFF38BDF8).copy(alpha = 0.18f + pulse * 0.14f),
                        start = Offset(tx, dishY),
                        end = Offset(w * 0.50f + sweep, horizonY - h * 0.06f),
                        strokeWidth = 2.0f,
                    )
                    drawCircle(
                        color = Color(0xFF60A5FA).copy(alpha = 0.45f + pulse * 0.28f),
                        radius = w * 0.026f,
                        center = Offset(tx, dishY),
                        style = Stroke(width = 1.8f),
                    )
                }
                // Central optical reticle ring projected behind horizon
                drawCircle(
                    color = Color(0xFF38BDF8).copy(alpha = 0.20f + pulse * 0.14f),
                    radius = w * 0.095f,
                    center = Offset(w * 0.50f + px * 0.5f, horizonY - h * 0.13f),
                    style = Stroke(width = 1.5f),
                )
                return
            }
            "env_moon_f4_voltage_arena" -> {
                // Twin emerald Tesla capacitor spires with stacked ceramic insulator rings & corona
                val teslaXs = listOf(w * 0.15f + px, w * 0.85f + px)
                teslaXs.forEachIndexed { idx, tx ->
                    val th = h * 0.30f
                    val topY = horizonY - th
                    drawRect(
                        color = Color(0xFF092119).copy(alpha = 0.80f),
                        topLeft = Offset(tx - w * 0.026f, topY),
                        size = Size(w * 0.052f, th),
                    )
                    for (disc in 0..4) {
                        val dy = topY + th * (0.16f + disc * 0.16f)
                        drawLine(
                            color = DragonEmerald.copy(alpha = 0.46f + pulse * 0.26f),
                            start = Offset(tx - w * 0.044f, dy),
                            end = Offset(tx + w * 0.044f, dy),
                            strokeWidth = 2.6f,
                        )
                    }
                    val coronaAlpha = (0.30f + 0.52f * sin(stageClockSec * 5.2f + idx * 1.9f).coerceAtLeast(0f))
                    drawCircle(
                        color = Color(0xFF34D399).copy(alpha = coronaAlpha.coerceIn(0.12f, 0.85f)),
                        radius = 6.5f + animPhase * 2.5f,
                        center = Offset(tx, topY),
                    )
                }
                return
            }
            "env_moon_f5_optical_spire" -> {
                // Faceted crimson optical crystal monoliths & diagonal prism refraction beams
                val prismXs = listOf(w * 0.16f + px, w * 0.50f + px * 0.5f, w * 0.84f + px)
                prismXs.forEachIndexed { idx, pxPos ->
                    val ph = if (idx == 1) h * 0.27f else h * 0.23f
                    val halfW = if (idx == 1) w * 0.042f else w * 0.032f
                    scratchLandmarkPath.reset()
                    scratchLandmarkPath.moveTo(pxPos - halfW, horizonY)
                    scratchLandmarkPath.lineTo(pxPos - halfW * 0.6f, horizonY - ph * 0.80f)
                    scratchLandmarkPath.lineTo(pxPos, horizonY - ph)
                    scratchLandmarkPath.lineTo(pxPos + halfW * 0.6f, horizonY - ph * 0.80f)
                    scratchLandmarkPath.lineTo(pxPos + halfW, horizonY)
                    scratchLandmarkPath.close()
                    drawPath(scratchLandmarkPath, color = Color(0xFF240914).copy(alpha = 0.78f))
                    drawPath(
                        scratchLandmarkPath,
                        color = RangerCrimson.copy(alpha = 0.44f + pulse * 0.26f),
                        style = Stroke(width = 1.6f),
                    )
                }
                drawLine(
                    color = Color(0xFFFCA5A5).copy(alpha = 0.22f + pulse * 0.18f),
                    start = Offset(w * 0.16f + px, horizonY - h * 0.21f),
                    end = Offset(w * 0.50f + px * 0.5f, horizonY - h * 0.25f),
                    strokeWidth = 2.0f,
                )
                drawLine(
                    color = Color(0xFFFCA5A5).copy(alpha = 0.22f + pulse * 0.18f),
                    start = Offset(w * 0.84f + px, horizonY - h * 0.21f),
                    end = Offset(w * 0.50f + px * 0.5f, horizonY - h * 0.25f),
                    strokeWidth = 2.0f,
                )
                return
            }
        }

        when (environment.landmarkKind) {
            MidgroundLandmarkKind.CITY_SKYLINE_BEACONS -> {
                // Upright Angel Grove plaza streetlamps, skyline silhouettes & animated searchlights
                for (i in 0..3) {
                    val bx = w * (0.12f + i * 0.25f) + px
                    val towerW = w * 0.09f
                    val towerH = h * (0.14f + (i % 2) * 0.07f)
                    val topY = horizonY - towerH
                    drawRect(
                        color = environment.skyZenithColor.copy(alpha = 0.48f),
                        topLeft = Offset(bx - towerW * 0.5f, topY),
                        size = Size(towerW, towerH),
                    )
                    val sweep = sin(stageClockSec * (0.7f + i * 0.15f) + i) * w * 0.06f
                    drawLine(
                        color = environment.rimLightColor.copy(alpha = 0.11f + combatFlash * 0.18f),
                        start = Offset(bx, topY),
                        end = Offset(bx + sweep, 0f),
                        strokeWidth = 5.5f,
                        cap = StrokeCap.Round,
                    )
                    drawCircle(
                        color = (if (i % 2 == 0) CyberCyan else MorphinGold).copy(alpha = 0.48f + pulse * 0.34f),
                        radius = 2.6f,
                        center = Offset(bx, topY),
                    )
                }
            }

            MidgroundLandmarkKind.TOWER_PYLONS, MidgroundLandmarkKind.REACTOR_CONDUITS -> {
                // Upright armored energy pylons standing on the rear stage deck edge
                val pylonXs = listOf(w * 0.11f + px, w * 0.89f + px)
                pylonXs.forEachIndexed { idx, xPos ->
                    val pylonW = w * 0.056f
                    val pylonH = h * 0.32f
                    val topY = horizonY - pylonH
                    drawRect(
                        color = environment.skyZenithColor.copy(alpha = 0.76f),
                        topLeft = Offset(xPos - pylonW / 2f, topY),
                        size = Size(pylonW, pylonH),
                    )
                    drawRect(
                        color = environment.rimLightColor.copy(alpha = 0.26f),
                        topLeft = Offset(xPos - pylonW / 2f, topY),
                        size = Size(pylonW, pylonH),
                        style = Stroke(width = 1.2f),
                    )
                    val nodeColor = if (environment.landmarkKind == MidgroundLandmarkKind.REACTOR_CONDUITS) {
                        environment.horizonGlowColor
                    } else {
                        environment.rimLightColor
                    }
                    for (seg in 0..3) {
                        val phase = ((stageClockSec * 0.85f + seg * 0.25f + idx * 0.3f) % 1f)
                        val ry = topY + pylonH * (1f - phase)
                        drawRect(
                            color = nodeColor.copy(alpha = (0.35f + 0.45f * sin(phase * PI.toFloat())).coerceIn(0.1f, 0.85f)),
                            topLeft = Offset(xPos - pylonW * 0.34f, ry),
                            size = Size(pylonW * 0.68f, 3.2f),
                        )
                    }
                }
            }

            MidgroundLandmarkKind.ZEDD_LIGHTNING_SPIRES -> {
                // Towering crimson citadel spires anchored directly onto the fighting terrace parapet
                val spireXs = listOf(w * 0.14f + px, w * 0.86f + px)
                spireXs.forEachIndexed { idx, sx ->
                    val spireH = h * 0.28f
                    scratchLandmarkPath.reset()
                    scratchLandmarkPath.moveTo(sx - w * 0.036f, horizonY)
                    scratchLandmarkPath.lineTo(sx, horizonY - spireH)
                    scratchLandmarkPath.lineTo(sx + w * 0.036f, horizonY)
                    scratchLandmarkPath.close()
                    drawPath(scratchLandmarkPath, color = Color(0xFF1A070F).copy(alpha = 0.78f))
                    val arcAlpha = (0.30f + 0.45f * sin(stageClockSec * 4.5f + idx * 2.1f).coerceAtLeast(0f)) + combatFlash * 0.3f
                    drawCircle(
                        color = RangerCrimson.copy(alpha = arcAlpha.coerceIn(0f, 0.85f)),
                        radius = 4.6f + animPhase * 2f,
                        center = Offset(sx, horizonY - spireH),
                    )
                    val midX = sx + (if (idx == 0) 1f else -1f) * w * 0.045f * sin(stageClockSec * 3.2f)
                    drawLine(
                        color = MorphinGold.copy(alpha = (arcAlpha * 0.55f).coerceIn(0f, 0.55f)),
                        start = Offset(sx, horizonY - spireH),
                        end = Offset(midX, horizonY - spireH - h * 0.08f),
                        strokeWidth = 1.6f,
                    )
                }
            }

            MidgroundLandmarkKind.FOUNDRY_SMELTERS -> {
                // Straight-on industrial smelter chimneys & glowing furnace vents along the rear wall
                for (i in 0..2) {
                    val fx = w * (0.16f + i * 0.34f) + px
                    val ventW = w * 0.11f
                    val ventH = h * 0.06f
                    drawRect(
                        color = Color(0xFF1A1110).copy(alpha = 0.65f),
                        topLeft = Offset(fx - ventW * 0.62f, horizonY - h * 0.16f),
                        size = Size(ventW * 1.24f, h * 0.16f),
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                environment.horizonGlowColor.copy(alpha = 0.38f + pulse * 0.24f),
                                Color.Transparent,
                            ),
                            startY = horizonY - ventH,
                            endY = horizonY,
                        ),
                        topLeft = Offset(fx - ventW / 2f, horizonY - ventH),
                        size = Size(ventW, ventH),
                    )
                }
            }

            MidgroundLandmarkKind.THRONE_MONOLITHS -> {
                // Straight-on imperial gilded monolith columns framing the throne sanctum wall
                val xs = listOf(w * 0.16f + px, w * 0.50f + px * 0.5f, w * 0.84f + px)
                xs.forEachIndexed { idx, mx ->
                    val mw = if (idx == 1) w * 0.072f else w * 0.048f
                    val mh = if (idx == 1) h * 0.24f else h * 0.30f
                    drawRect(
                        color = Color(0xFF1A0D24).copy(alpha = 0.68f),
                        topLeft = Offset(mx - mw / 2f, horizonY - mh),
                        size = Size(mw, mh),
                    )
                    drawLine(
                        color = MorphinGold.copy(alpha = 0.42f + pulse * 0.26f),
                        start = Offset(mx, horizonY - mh + 6f),
                        end = Offset(mx, horizonY),
                        strokeWidth = 2f,
                    )
                }
            }

            MidgroundLandmarkKind.HIGHWAY_GANTRIES, MidgroundLandmarkKind.SPEEDWAY_NEON_ARCHES -> {
                // Upright overhead highway gantry / speedway arch standing cleanly behind the fighting lane
                val archY = horizonY - h * 0.18f
                val leftPostX = w * 0.09f + px
                val rightPostX = w * 0.91f + px
                drawLine(
                    color = environment.skyZenithColor.copy(alpha = 0.72f),
                    start = Offset(leftPostX, archY),
                    end = Offset(leftPostX, horizonY),
                    strokeWidth = 5f,
                )
                drawLine(
                    color = environment.skyZenithColor.copy(alpha = 0.72f),
                    start = Offset(rightPostX, archY),
                    end = Offset(rightPostX, horizonY),
                    strokeWidth = 5f,
                )
                drawLine(
                    color = environment.groundGridAccent.copy(alpha = 0.48f + pulse * 0.22f),
                    start = Offset(leftPostX, archY),
                    end = Offset(rightPostX, archY),
                    strokeWidth = 2.6f,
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
                // Straight-on layered quarry cliff wall & rocky mesa silhouette behind the fighting plateau
                scratchLandmarkPath.reset()
                scratchLandmarkPath.moveTo(0f, horizonY)
                scratchLandmarkPath.lineTo(w * 0.12f + px, horizonY - h * 0.11f)
                scratchLandmarkPath.lineTo(w * 0.28f + px, horizonY - h * 0.09f)
                scratchLandmarkPath.lineTo(w * 0.40f + px, horizonY - h * 0.04f)
                scratchLandmarkPath.lineTo(w * 0.62f + px, horizonY - h * 0.05f)
                scratchLandmarkPath.lineTo(w * 0.76f + px, horizonY - h * 0.12f)
                scratchLandmarkPath.lineTo(w * 0.90f + px, horizonY - h * 0.09f)
                scratchLandmarkPath.lineTo(w, horizonY)
                scratchLandmarkPath.close()
                drawPath(scratchLandmarkPath, color = Color(0xFF241612).copy(alpha = 0.56f))
            }

            MidgroundLandmarkKind.COSMIC_STARS_RINGS -> {
                // Distant orbital arc rising over the horizon & twinkling starfield
                drawArc(
                    color = environment.rimLightColor.copy(alpha = 0.24f + pulse * 0.14f),
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(w * 0.10f + px, horizonY - h * 0.26f),
                    size = Size(w * 0.80f, h * 0.40f),
                    style = Stroke(width = 1.8f),
                )
                for (i in 0..6) {
                    val sx = w * (0.09f + i * 0.135f) + px * 0.4f
                    val sy = horizonY * (0.18f + (i % 3) * 0.22f)
                    val twinkle = 0.25f + 0.60f * sin(stageClockSec * 2.4f + i * 1.3f).coerceAtLeast(0f)
                    drawCircle(
                        color = Color.White.copy(alpha = twinkle),
                        radius = 1.8f,
                        center = Offset(sx, sy),
                    )
                }
            }

            MidgroundLandmarkKind.COASTAL_LIGHTHOUSE -> {
                // Distant cliff beacon sweeping across the straight-on coastal horizon
                val origin = Offset(w * 0.84f + px, horizonY - h * 0.14f)
                val sweepAngle = (-0.30f + sin(stageClockSec * 0.8f) * 0.24f)
                val beamLen = w * 0.58f
                val endPt = Offset(
                    origin.x - cos(sweepAngle) * beamLen,
                    origin.y + sin(sweepAngle) * beamLen * 0.18f,
                )
                drawLine(
                    color = environment.rimLightColor.copy(alpha = 0.18f + pulse * 0.08f),
                    start = origin,
                    end = endPt,
                    strokeWidth = 10f,
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.76f),
                    radius = 3.2f,
                    center = origin,
                )
            }

            MidgroundLandmarkKind.SUBCRAFT_BULKHEADS -> {
                // Upright reinforced submarine bulkhead ribs + sonar pulse behind the hydro deck
                for (i in 0..2) {
                    val bx = w * (0.16f + i * 0.34f) + px * 0.5f
                    drawRect(
                        color = Color(0xFF0A1F2E).copy(alpha = 0.54f),
                        topLeft = Offset(bx - w * 0.03f, horizonY - h * 0.22f),
                        size = Size(w * 0.06f, h * 0.22f),
                    )
                }
                val sonarPhase = (stageClockSec * 0.42f) % 1f
                drawCircle(
                    color = environment.rimLightColor.copy(alpha = (1f - sonarPhase) * 0.26f),
                    radius = w * 0.06f + sonarPhase * w * 0.22f,
                    center = Offset(w * 0.50f + px, horizonY - h * 0.09f),
                    style = Stroke(width = 1.6f),
                )
            }

            MidgroundLandmarkKind.EARTH_PRIME_RUINED_SKYLINE -> {
                // Shattered metropolitan ruins, ember-cracked concrete silhouettes & twilight rift glow
                val ruinXs = floatArrayOf(0.11f, 0.34f, 0.68f, 0.89f)
                val ruinHs = floatArrayOf(0.19f, 0.13f, 0.15f, 0.21f)
                for (i in ruinXs.indices) {
                    val rx = w * ruinXs[i] + px
                    val rw = w * 0.095f
                    val rh = h * ruinHs[i]
                    val topY = horizonY - rh
                    scratchLandmarkPath.reset()
                    scratchLandmarkPath.moveTo(rx - rw * 0.5f, horizonY)
                    scratchLandmarkPath.lineTo(rx - rw * 0.5f, topY + rh * 0.16f)
                    scratchLandmarkPath.lineTo(rx - rw * 0.12f, topY)
                    scratchLandmarkPath.lineTo(rx + rw * 0.18f, topY + rh * 0.24f)
                    scratchLandmarkPath.lineTo(rx + rw * 0.5f, topY + rh * 0.08f)
                    scratchLandmarkPath.lineTo(rx + rw * 0.5f, horizonY)
                    scratchLandmarkPath.close()
                    drawPath(scratchLandmarkPath, color = Color(0xFF15121B).copy(alpha = 0.62f))
                    // Subtle smoldering orange ember flicker inside shattered windows
                    drawRect(
                        color = environment.horizonGlowColor.copy(alpha = 0.22f + pulse * 0.20f + combatFlash * 0.22f),
                        topLeft = Offset(rx - rw * 0.16f, topY + rh * 0.44f),
                        size = Size(rw * 0.32f, rh * 0.12f),
                    )
                }
            }

            MidgroundLandmarkKind.RESISTANCE_WAREHOUSE_BAYS -> {
                // Steel overhead skylight rafters, rear security door mullions & amber emergency beacons
                val bayXs = floatArrayOf(0.14f, 0.50f, 0.86f)
                for (i in bayXs.indices) {
                    val bx = w * bayXs[i] + px * 0.55f
                    val colW = w * 0.042f
                    val colH = h * 0.28f
                    drawRect(
                        color = Color(0xFF131922).copy(alpha = 0.64f),
                        topLeft = Offset(bx - colW * 0.5f, horizonY - colH),
                        size = Size(colW, colH),
                    )
                    // Amber/emerald emergency bulkhead lamp
                    val beaconColor = if (i == 1) DragonEmerald else MorphinGold
                    drawCircle(
                        color = beaconColor.copy(alpha = 0.42f + pulse * 0.32f),
                        radius = 3.0f,
                        center = Offset(bx, horizonY - colH + 8f),
                    )
                }
                // Horizontal warehouse gantry beam tying columns cleanly above fighters
                drawLine(
                    color = Color(0xFF1E293B).copy(alpha = 0.68f),
                    start = Offset(0f, horizonY - h * 0.25f),
                    end = Offset(w, horizonY - h * 0.25f),
                    strokeWidth = 3.5f,
                )
            }

            MidgroundLandmarkKind.TERRA_VENTURE_ORBITAL_DOME -> {
                // Sweeping geodesic space-colony dome ribs & navigation beacons across orbital starfield
                val domeTop = horizonY - h * 0.30f
                drawArc(
                    color = environment.rimLightColor.copy(alpha = 0.26f + pulse * 0.16f),
                    startAngle = 190f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(w * 0.08f + px * 0.45f, domeTop),
                    size = Size(w * 0.84f, h * 0.44f),
                    style = Stroke(width = 2.0f),
                )
                drawArc(
                    color = environment.horizonGlowColor.copy(alpha = 0.18f + pulse * 0.12f),
                    startAngle = 202f,
                    sweepAngle = 136f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f + px * 0.45f, domeTop + h * 0.05f),
                    size = Size(w * 0.64f, h * 0.34f),
                    style = Stroke(width = 1.4f),
                )
                for (b in 0..3) {
                    val bx = w * (0.20f + b * 0.20f) + px * 0.45f
                    val by = horizonY - h * (0.15f + (if (b == 1 || b == 2) 0.08f else 0.02f))
                    val blink = 0.32f + 0.58f * sin(stageClockSec * 2.8f + b * 1.1f).coerceAtLeast(0f)
                    drawCircle(
                        color = (if (b % 2 == 0) CyberCyan else DragonEmerald).copy(alpha = blink),
                        radius = 2.4f,
                        center = Offset(bx, by),
                    )
                }
            }
        }
    }

    /**
     * Renders the shallow, eye-level straight-on fighting-plane floor deck with an architectural
     * back-wall curb/parapet lip and material-authentic surface detailing (NO tilted top-down grid!).
     */
    private fun DrawScope.drawStraightOnFightingFloor(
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

        if (environment.isZeroGravitySpaceOrSky) {
            // In zero-gravity deep space or high-altitude clouds, warships and Megazords float weightlessly.
            // Omit terrestrial ground slabs, parapet curbs, asphalt lines, and slab seams.
            val spaceFadeTop = horizonY * 0.90f
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        environment.ambientFogColor.copy(alpha = 0.06f),
                        environment.groundFarColor.copy(alpha = 0.16f),
                        environment.groundNearColor.copy(alpha = 0.28f),
                    ),
                    startY = spaceFadeTop,
                    endY = h,
                ),
                topLeft = Offset(0f, spaceFadeTop),
                size = Size(w, h - spaceFadeTop),
            )
            // Weightless floating clash zone aurora pool
            val pulseShift = sin(stageClockSec * 1.4f) * w * 0.02f
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        activeGlowColor.copy(alpha = 0.14f + combatFlash * 0.18f),
                        environment.horizonGlowColor.copy(alpha = 0.05f),
                        Color.Transparent,
                    ),
                    center = Offset(vpX + pulseShift, h * 0.65f),
                    radius = w * 0.45f,
                ),
                topLeft = Offset(vpX + pulseShift - w * 0.45f, h * 0.52f),
                size = Size(w * 0.90f, h * 0.26f),
            )
            return
        }

        val groundH = (h - horizonY).coerceAtLeast(1f)
        val curbHeight = (groundH * 0.065f).coerceIn(5f, 14f)

        // 1. Solid grounded fighting-plane floor slab gradient
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.00f to environment.groundFarColor.copy(alpha = 0.88f),
                    0.28f to environment.groundFarColor.copy(alpha = 0.92f),
                    0.76f to environment.groundNearColor.copy(alpha = 0.96f),
                    1.00f to Color(0xFF04060D).copy(alpha = 0.99f),
                ),
                startY = horizonY,
                endY = h,
            ),
            topLeft = Offset(0f, horizonY),
            size = Size(w, groundH),
        )

        // 2. Architectural straight-on rear stage curb / parapet bevel anchoring backdrop to floor
        drawRect(
            color = Color(0xFF05070E).copy(alpha = 0.72f),
            topLeft = Offset(0f, horizonY),
            size = Size(w, curbHeight),
        )
        val horizonLineColor = when {
            state.inZordPhase -> MorphinGold
            !state.isPlayerTurn -> RangerCrimson
            else -> environment.horizonGlowColor
        }
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    horizonLineColor.copy(alpha = 0.24f),
                    horizonLineColor.copy(alpha = 0.76f + combatFlash * 0.22f),
                    horizonLineColor.copy(alpha = 0.24f),
                ),
            ),
            start = Offset(0f, horizonY),
            end = Offset(w, horizonY),
            strokeWidth = 2.4f,
        )
        drawLine(
            color = environment.rimLightColor.copy(alpha = 0.22f),
            start = Offset(0f, horizonY + curbHeight),
            end = Offset(w, horizonY + curbHeight),
            strokeWidth = 1.2f,
        )

        // 3. Subtle straight-on fighting-plane horizontal floor bands (3 clean depth strata, NOT a grid)
        val floorTop = horizonY + curbHeight
        val playableFloorH = (h - floorTop).coerceAtLeast(1f)
        val strataFractions = floatArrayOf(0.24f, 0.54f, 0.82f)
        val seamAlpha = when (environment.surfaceMaterial) {
            GroundSurfaceMaterial.ASPHALT_GRID, GroundSurfaceMaterial.METAL_DECK, GroundSurfaceMaterial.VAULT_CONDUIT -> 0.16f
            GroundSurfaceMaterial.FOUNDRY_GRATE, GroundSurfaceMaterial.CITADEL_OBSIDIAN -> 0.14f
            GroundSurfaceMaterial.CANYON_ROCK, GroundSurfaceMaterial.COSMIC_SAND, GroundSurfaceMaterial.COASTAL_STONE -> 0.10f
        }
        strataFractions.forEachIndexed { idx, frac ->
            val y = floorTop + playableFloorH * frac
            drawLine(
                color = environment.groundGridAccent.copy(alpha = seamAlpha * (0.65f + idx * 0.18f)),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.0f + idx * 0.35f,
            )
        }

        // 4. Environment-authentic surface joints (gentle side-view fighting-stage floor slabs)
        val slabCount = 5
        for (i in 1 until slabCount) {
            val topFrac = i.toFloat() / slabCount.toFloat()
            val topX = w * topFrac
            val bottomX = vpX + (topX - vpX) * 1.48f
            drawLine(
                color = environment.groundGridAccent.copy(alpha = seamAlpha * 0.58f),
                start = Offset(topX, floorTop),
                end = Offset(bottomX, h),
                strokeWidth = 1.1f,
            )
        }

        // Material-specific subtle surface accents (highway dashes, foundry grating ribs, stone highlights)
        when (environment.surfaceMaterial) {
            GroundSurfaceMaterial.ASPHALT_GRID -> {
                val laneY = floorTop + playableFloorH * 0.40f
                for (d in 0..5) {
                    val sx = w * (0.06f + d * 0.165f)
                    drawLine(
                        color = environment.groundGridAccent.copy(alpha = 0.22f),
                        start = Offset(sx, laneY),
                        end = Offset(sx + w * 0.085f, laneY),
                        strokeWidth = 2.0f,
                    )
                }
            }
            GroundSurfaceMaterial.FOUNDRY_GRATE, GroundSurfaceMaterial.VAULT_CONDUIT -> {
                val grateY = floorTop + playableFloorH * 0.14f
                for (g in 0..4) {
                    val gx = w * (0.12f + g * 0.19f)
                    drawRect(
                        color = environment.horizonGlowColor.copy(alpha = 0.10f + combatFlash * 0.14f),
                        topLeft = Offset(gx - w * 0.05f, grateY),
                        size = Size(w * 0.10f, playableFloorH * 0.09f),
                    )
                }
            }
            else -> Unit
        }

        // 5. Center fighting-stage rim pool framing the clash zone between allies and enemies
        val pulseShift = sin(stageClockSec * 1.4f) * w * 0.02f
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    activeGlowColor.copy(alpha = 0.12f + combatFlash * 0.26f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.50f + pulseShift, floorTop + playableFloorH * 0.44f),
                radius = w * 0.44f,
            ),
            topLeft = Offset(w * 0.06f + pulseShift, floorTop + playableFloorH * 0.12f),
            size = Size(w * 0.88f, playableFloorH * 0.62f),
        )
    }

    /**
     * Draws grounded left/right near-stage architectural framing pillars/buttresses at the outer
     * edges so the stage has deep Mortal Kombat-style environmental framing without covering units.
     */
    private fun DrawScope.drawNearStageFraming(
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
        val pillarW = (w * 0.036f).coerceIn(10f, 26f)
        val pillarColor = environment.skyZenithColor.copy(alpha = 0.74f)
        val rimColor = environment.rimLightColor.copy(alpha = 0.28f + animPhase * 0.08f + combatFlash * 0.22f)

        // Left & right near-stage framing columns seated down to the fighting floor edge
        drawRect(
            color = pillarColor,
            topLeft = Offset((px * 0.18f).coerceAtMost(0f), horizonY - h * 0.36f),
            size = Size(pillarW, h * 0.38f),
        )
        drawLine(
            color = rimColor,
            start = Offset(pillarW + (px * 0.18f).coerceAtMost(0f), horizonY - h * 0.36f),
            end = Offset(pillarW + (px * 0.18f).coerceAtMost(0f), horizonY + h * 0.02f),
            strokeWidth = 2.0f,
        )

        val rightLeft = (w - pillarW + (px * 0.18f).coerceAtLeast(0f)).coerceAtMost(w - pillarW)
        drawRect(
            color = pillarColor,
            topLeft = Offset(rightLeft, horizonY - h * 0.36f),
            size = Size(pillarW, h * 0.38f),
        )
        drawLine(
            color = rimColor,
            start = Offset(rightLeft, horizonY - h * 0.36f),
            end = Offset(rightLeft, horizonY + h * 0.02f),
            strokeWidth = 2.0f,
        )

        // Progressive visual terrain cracks for Colossal / Zord arena destruction levels (1..3)
        if (state.inZordPhase && state.arenaDestructionLevel > 0) {
            val cracks = state.arenaDestructionLevel.coerceIn(1, 3)
            for (c in 0 until cracks) {
                val cx = w * (0.32f + c * 0.18f)
                val cy = horizonY + (h - horizonY) * (0.44f + (c % 2) * 0.20f)
                drawLine(
                    color = Color(0xFF070508).copy(alpha = 0.76f),
                    start = Offset(cx - 24f, cy - 5f),
                    end = Offset(cx + 26f, cy + 8f),
                    strokeWidth = 2.5f,
                )
                drawLine(
                    color = environment.horizonGlowColor.copy(alpha = 0.38f),
                    start = Offset(cx - 22f, cy - 4f),
                    end = Offset(cx + 24f, cy + 9f),
                    strokeWidth = 1.1f,
                )
            }
        }
    }

    /**
     * Draws restrained, flat fighting-plane stance markers at each 6v6 tactical slot's grounded feet.
     * Preserves complete 6v6 Front/Back positional clarity without turning the floor into a tilted grid.
     */
    private fun DrawScope.drawStraightOnTacticalStanceMarkers(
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
            val padZoom = BattlefieldCameraAndProjection.BATTLEFIELD_ZOOM_OUT_FACTOR
            val aPadW = w * 0.118f * allyProj.perspectiveScale * padZoom
            val aPadH = h * 0.028f * allyProj.perspectiveScale * padZoom
            val aOccupied = state.allies.any { it.isAlive && it.gridSlot == slot }
            val aColor = if (isFront) DragonEmerald else CyberCyan
            if (aOccupied) {
                drawOval(
                    color = aColor.copy(alpha = 0.14f + animPhase * 0.04f),
                    topLeft = Offset(allyProj.footAnchor.x - aPadW / 2f, allyProj.footAnchor.y - aPadH * 0.50f),
                    size = Size(aPadW, aPadH),
                )
            }
            drawOval(
                color = aColor.copy(alpha = if (aOccupied) 0.42f else 0.11f),
                topLeft = Offset(allyProj.footAnchor.x - aPadW / 2f, allyProj.footAnchor.y - aPadH * 0.50f),
                size = Size(aPadW, aPadH),
                style = Stroke(width = if (isFront && aOccupied) 1.4f else 0.9f),
            )

            val enemyProj = BattlefieldCameraAndProjection.projectTacticalSlot(
                slot = slot,
                isAllySide = false,
                camera = camera,
                baseSpriteScale = baseSpriteScale,
            )
            val ePadW = w * 0.118f * enemyProj.perspectiveScale * padZoom
            val ePadH = h * 0.028f * enemyProj.perspectiveScale * padZoom
            val eOccupied = state.enemies.any { it.isAlive && it.gridSlot == slot }
            val eColor = if (isFront) RangerCrimson else environment.groundGridAccent
            if (eOccupied) {
                drawOval(
                    color = eColor.copy(alpha = 0.14f + animPhase * 0.04f),
                    topLeft = Offset(enemyProj.footAnchor.x - ePadW / 2f, enemyProj.footAnchor.y - ePadH * 0.50f),
                    size = Size(ePadW, ePadH),
                )
            }
            drawOval(
                color = eColor.copy(alpha = if (eOccupied) 0.42f else 0.11f),
                topLeft = Offset(enemyProj.footAnchor.x - ePadW / 2f, enemyProj.footAnchor.y - ePadH * 0.50f),
                size = Size(ePadW, ePadH),
                style = Stroke(width = if (isFront && eOccupied) 1.4f else 0.9f),
            )
        }
    }

    private fun DrawScope.drawColossalFightingZoneBand(
        camera: BattlefieldCameraState,
        state: BattleState,
        allyPlacements: List<ProjectedCombatantPlacement>,
        enemyPlacements: List<ProjectedCombatantPlacement>,
        environment: BattlefieldEnvironmentSpec,
        animPhase: Float,
        destructionLevel: Int,
    ) {
        val w = camera.stageWidthPx
        val h = camera.stageHeightPx
        val isMultiZord = state.allies.size > 1 || state.enemies.size > 1
        val ringW = w * (if (isMultiZord) 0.91f else 0.86f)
        val ringH = h * (if (isMultiZord) 0.135f else 0.11f)
        val center = Offset(w * 0.50f, camera.horizonYPx + camera.groundPlaneHeightPx * 0.60f)
        drawOval(
            color = environment.horizonGlowColor.copy(alpha = 0.08f + animPhase * 0.03f),
            topLeft = Offset(center.x - ringW / 2f, center.y - ringH / 2f),
            size = Size(ringW, ringH),
        )
        drawOval(
            color = (if (destructionLevel >= 2) RangerCrimson else MorphinGold).copy(alpha = 0.34f),
            topLeft = Offset(center.x - ringW / 2f, center.y - ringH / 2f),
            size = Size(ringW, ringH),
            style = Stroke(width = 1.8f),
        )
        if (isMultiZord) {
            val padZoom = BattlefieldCameraAndProjection.BATTLEFIELD_ZOOM_OUT_FACTOR
            allyPlacements.forEachIndexed { idx, p ->
                val alive = state.allies.getOrNull(idx)?.isAlive == true
                if (alive) {
                    val pw = w * 0.165f * p.perspectiveScale * padZoom
                    val ph = h * 0.036f * p.perspectiveScale * padZoom
                    drawOval(
                        color = CyberCyan.copy(alpha = 0.12f + animPhase * 0.03f),
                        topLeft = Offset(p.footAnchor.x - pw / 2f, p.footAnchor.y - ph * 0.50f),
                        size = Size(pw, ph),
                    )
                    drawOval(
                        color = MorphinGold.copy(alpha = 0.42f),
                        topLeft = Offset(p.footAnchor.x - pw / 2f, p.footAnchor.y - ph * 0.50f),
                        size = Size(pw, ph),
                        style = Stroke(width = 1.3f),
                    )
                }
            }
            enemyPlacements.forEachIndexed { idx, p ->
                val alive = state.enemies.getOrNull(idx)?.isAlive == true
                if (alive) {
                    val pw = w * 0.165f * p.perspectiveScale * padZoom
                    val ph = h * 0.036f * p.perspectiveScale * padZoom
                    drawOval(
                        color = RangerCrimson.copy(alpha = 0.12f + animPhase * 0.03f),
                        topLeft = Offset(p.footAnchor.x - pw / 2f, p.footAnchor.y - ph * 0.50f),
                        size = Size(pw, ph),
                    )
                    drawOval(
                        color = RangerCrimson.copy(alpha = 0.44f),
                        topLeft = Offset(p.footAnchor.x - pw / 2f, p.footAnchor.y - ph * 0.50f),
                        size = Size(pw, ph),
                        style = Stroke(width = 1.3f),
                    )
                }
            }
        }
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

        // Soft outer cast ground shadow on the fighting plane
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Black.copy(alpha = if (isColossal) 0.74f else 0.62f),
                    Color.Black.copy(alpha = 0.24f),
                    Color.Transparent,
                ),
                center = Offset(cx, cy),
                radius = rx * 1.25f,
            ),
            topLeft = Offset(cx - rx * 1.25f, cy - ry * 1.15f),
            size = Size(rx * 2.50f, ry * 2.30f),
        )

        // Core ambient occlusion footprint directly under boots/treads
        drawOval(
            color = Color(0xFF04060A).copy(alpha = if (isColossal) 0.82f else 0.70f),
            topLeft = Offset(cx - rx * 0.80f, cy - ry * 0.62f),
            size = Size(rx * 1.60f, ry * 1.24f),
        )

        // Subtle environment-matched floor rim reflection anchoring crisp 2D sprite to stage
        drawOval(
            color = rimColor.copy(alpha = if (isColossal) 0.20f else 0.13f),
            topLeft = Offset(cx - rx * 0.94f, cy - ry * 0.74f),
            size = Size(rx * 1.88f, ry * 1.48f),
            style = Stroke(width = if (isColossal) 1.4f else 1.0f),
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
        ambientThrottle: Float = 1.0f,
    ) {
        val w = size.width
        val h = size.height
        val count = 12
        val throttleScale = ambientThrottle.coerceIn(0.35f, 1.0f)
        for (i in 0 until count) {
            val seed = (i * 0.6180339f) % 1f
            val speed = when (kind) {
                AtmosphereParticleKind.COASTAL_RAIN -> 0.46f + (i % 4) * 0.09f
                AtmosphereParticleKind.ASH_SMOKE -> 0.065f + (i % 4) * 0.025f
                else -> 0.08f + (i % 4) * 0.035f
            }
            val cycle = (stageClockSec * speed + seed) % 1f
            val x = when (kind) {
                AtmosphereParticleKind.DUST_DRIFT, AtmosphereParticleKind.SEA_MIST ->
                    ((seed + stageClockSec * (0.04f + (i % 3) * 0.015f)) % 1f) * w + parallaxX
                AtmosphereParticleKind.COASTAL_RAIN ->
                    ((seed + cycle * 0.14f) % 1f) * w + parallaxX
                AtmosphereParticleKind.ASH_SMOKE ->
                    ((seed + stageClockSec * 0.025f) % 1f) * w + sin(stageClockSec * 0.9f + i * 1.4f) * 12f + parallaxX
                else ->
                    (seed * w + sin(stageClockSec * 1.1f + i * 1.7f) * 14f + parallaxX)
            }.let { ((it % w) + w) % w }
            val y = when (kind) {
                AtmosphereParticleKind.SPARK_EMBER, AtmosphereParticleKind.STEAM_PLUME, AtmosphereParticleKind.NEON_MOTE ->
                    h * (1f - cycle * 0.82f)
                AtmosphereParticleKind.ASH_SMOKE ->
                    h * (0.94f - cycle * 0.76f)
                AtmosphereParticleKind.COASTAL_RAIN ->
                    h * (cycle * 0.96f)
                AtmosphereParticleKind.STAR_SHIMMER ->
                    h * (0.08f + seed * 0.42f)
                AtmosphereParticleKind.ENERGY_STATIC ->
                    h * (0.18f + ((seed * 1.37f + cycle) % 0.72f))
                AtmosphereParticleKind.DUST_DRIFT, AtmosphereParticleKind.SEA_MIST ->
                    h * (0.28f + seed * 0.64f) + sin(stageClockSec * 1.3f + i) * 6f
            }
            val fade = sin(cycle * PI.toFloat()).coerceIn(0f, 1f)
            if (kind == AtmosphereParticleKind.COASTAL_RAIN) {
                val streakLen = 10f + (i % 3) * 4f
                drawLine(
                    color = rimColor.copy(alpha = (fade * 0.34f * throttleScale).coerceIn(0f, 0.42f)),
                    start = Offset(x, y),
                    end = Offset(x - streakLen * 0.30f, y + streakLen),
                    strokeWidth = 1.3f,
                    cap = StrokeCap.Round,
                )
                continue
            }
            val particleColor = when (kind) {
                AtmosphereParticleKind.SPARK_EMBER -> if (i % 2 == 0) glowColor else MorphinGold
                AtmosphereParticleKind.ASH_SMOKE -> if (i % 3 == 0) glowColor else Color(0xFFD1D5DB)
                AtmosphereParticleKind.STAR_SHIMMER -> Color.White
                AtmosphereParticleKind.SEA_MIST, AtmosphereParticleKind.STEAM_PLUME -> rimColor
                else -> if (i % 2 == 0) rimColor else glowColor
            }
            val radius = when (kind) {
                AtmosphereParticleKind.SEA_MIST, AtmosphereParticleKind.STEAM_PLUME -> 5.5f + (i % 3) * 2.5f
                AtmosphereParticleKind.ASH_SMOKE -> if (i % 3 == 0) 2.2f else 4.2f + (i % 2) * 2.0f
                AtmosphereParticleKind.SPARK_EMBER -> 1.8f + (i % 2) * 1.1f
                else -> 1.6f + (i % 3) * 0.9f
            }
            val alpha = when (kind) {
                AtmosphereParticleKind.SEA_MIST, AtmosphereParticleKind.STEAM_PLUME -> fade * 0.14f
                AtmosphereParticleKind.ASH_SMOKE -> if (i % 3 == 0) fade * 0.46f else fade * 0.15f
                AtmosphereParticleKind.STAR_SHIMMER -> (0.22f + 0.50f * fade)
                else -> fade * 0.44f
            } * throttleScale
            drawCircle(
                color = particleColor.copy(alpha = alpha.coerceIn(0f, 0.85f)),
                radius = radius,
                center = Offset(x, y),
            )
        }
    }

    /**
     * Reusable three-quarter perspective wall-mounted machinery layer (Layer 3B):
     * Draws angled diagnostic screens, rotating industrial gears, and vented pipe housings
     * on the far-left and far-right peripheral flanks (x <= 0.12w and x >= 0.88w) so every
     * battlefield feels like a deep dimensional CPS-2 arcade stage while keeping the central
     * fighting lanes 100% unobstructed. Zero per-frame allocations.
     */
    private fun DrawScope.drawPerspectiveWallMachinery(
        environment: BattlefieldEnvironmentSpec,
        camera: BattlefieldCameraState,
        stageClockSec: Float,
        animPhase: Float,
    ) {
        val isMechanicalStage = environment.surfaceMaterial == GroundSurfaceMaterial.FOUNDRY_GRATE ||
            environment.surfaceMaterial == GroundSurfaceMaterial.METAL_DECK ||
            environment.surfaceMaterial == GroundSurfaceMaterial.CITADEL_OBSIDIAN ||
            environment.surfaceMaterial == GroundSurfaceMaterial.VAULT_CONDUIT ||
            environment.id == "env_resistance_warehouse"
        if (!isMechanicalStage) return

        val w = size.width
        val h = size.height
        val horizonY = camera.horizonYPx
        val pxShift = camera.parallaxOffsetXPx * 0.42f
        val outlineInk = Color(0xFF05070C)
        val steelBody = Color(0xFF1A2232)
        val accent = environment.horizonGlowColor
        val rim = environment.rimLightColor

        // Left & right angled three-quarter mounted telemetry consoles
        val monitorH = (h * 0.12f).coerceIn(28f, 54f)
        val monitorW = (w * 0.075f).coerceIn(24f, 44f)
        val monitorTop = (horizonY - monitorH * 1.18f).coerceAtLeast(h * 0.14f)
        val flicker = 0.72f + 0.28f * sin(stageClockSec * 5.2f + animPhase * 3.1f).coerceIn(-1f, 1f) * 0.5f

        for (side in -1..1 step 2) {
            val isLeft = side < 0
            val outerX = if (isLeft) pxShift * 0.35f else w + pxShift * 0.35f
            val innerX = if (isLeft) outerX + monitorW else outerX - monitorW
            val skewY = monitorH * 0.16f

            scratchBeamPath.reset()
            scratchBeamPath.moveTo(outerX, monitorTop)
            scratchBeamPath.lineTo(innerX, monitorTop + skewY)
            scratchBeamPath.lineTo(innerX, monitorTop + monitorH - skewY)
            scratchBeamPath.lineTo(outerX, monitorTop + monitorH)
            scratchBeamPath.close()

            drawPath(path = scratchBeamPath, color = steelBody.copy(alpha = 0.88f))
            drawPath(path = scratchBeamPath, color = outlineInk, style = Stroke(width = 2.2f))

            // Glowing perspective screen face
            val screenOuterX = if (isLeft) outerX + 3f else outerX - 3f
            val screenInnerX = if (isLeft) innerX - 4f else innerX + 4f
            scratchBeamPath.reset()
            scratchBeamPath.moveTo(screenOuterX, monitorTop + 5f)
            scratchBeamPath.lineTo(screenInnerX, monitorTop + skewY + 4f)
            scratchBeamPath.lineTo(screenInnerX, monitorTop + monitorH - skewY - 5f)
            scratchBeamPath.lineTo(screenOuterX, monitorTop + monitorH - 5f)
            scratchBeamPath.close()
            drawPath(path = scratchBeamPath, color = accent.copy(alpha = 0.24f * flicker))
            drawPath(path = scratchBeamPath, color = rim.copy(alpha = 0.55f * flicker), style = Stroke(width = 1.2f))

            // Horizontal telemetry scanlines inside the angled screen
            for (lineIdx in 0..2) {
                val frac = 0.26f + lineIdx * 0.22f
                val lyOuter = monitorTop + monitorH * frac
                val lyInner = (monitorTop + skewY) + (monitorH - skewY * 2f) * frac
                drawLine(
                    color = rim.copy(alpha = 0.52f * flicker),
                    start = Offset(screenOuterX, lyOuter),
                    end = Offset(screenInnerX, lyInner),
                    strokeWidth = 1.3f,
                )
            }

            // Rotating partial gear tucked into the flanking bulkhead beside each console
            val gearCenter = Offset(
                x = if (isLeft) outerX + monitorW * 0.25f else outerX - monitorW * 0.25f,
                y = monitorTop + monitorH + monitorW * 0.34f,
            )
            drawGearSilhouette(
                center = gearCenter,
                radius = monitorW * 0.52f,
                teeth = 8,
                angleRad = stageClockSec * (if (isLeft) 0.55f else -0.55f),
                fillColor = Color(0xFF141B29).copy(alpha = 0.72f),
                rimColor = accent.copy(alpha = 0.38f),
                outlineColor = outlineInk,
            )
        }
    }

    /**
     * Reusable game-wide Foreground Environmental Framing Layer (Layer 5B):
     * Adds subtle peripheral framing elements (corner overhead girders, softly swaying hanging cables,
     * lower corner riveted pipe/gear accents, and peripheral warning lights) strictly along the
     * outer edges so every Ranger Saga battlefield gains arcade diorama depth without ever
     * covering fighters, effects, or HUD widgets.
     */
    private fun DrawScope.drawDimensionalForegroundFraming(
        environment: BattlefieldEnvironmentSpec,
        camera: BattlefieldCameraState,
        stageClockSec: Float,
        animPhase: Float,
    ) {
        val w = size.width
        val h = size.height
        val fgShift = camera.parallaxOffsetXPx * 1.35f
        val outlineInk = Color(0xFF05070C)
        val fgDark = Color(0xFF080C15)
        val accent = environment.horizonGlowColor
        val isIndustrial = environment.surfaceMaterial == GroundSurfaceMaterial.FOUNDRY_GRATE ||
            environment.surfaceMaterial == GroundSurfaceMaterial.METAL_DECK ||
            environment.surfaceMaterial == GroundSurfaceMaterial.CITADEL_OBSIDIAN ||
            environment.surfaceMaterial == GroundSurfaceMaterial.VAULT_CONDUIT

        // Top corner diagonal overhead framing trusses (strictly top 8% & outer 12% corners)
        val cornerW = w * 0.11f
        val cornerH = h * 0.085f
        for (side in -1..1 step 2) {
            val isLeft = side < 0
            val edgeX = if (isLeft) fgShift * 0.25f else w + fgShift * 0.25f
            val tipX = if (isLeft) edgeX + cornerW else edgeX - cornerW
            scratchBeamPath.reset()
            scratchBeamPath.moveTo(edgeX, 0f)
            scratchBeamPath.lineTo(tipX, 0f)
            scratchBeamPath.lineTo(edgeX, cornerH)
            scratchBeamPath.close()
            drawPath(path = scratchBeamPath, color = fgDark.copy(alpha = 0.72f))
            drawPath(path = scratchBeamPath, color = outlineInk.copy(alpha = 0.90f), style = Stroke(width = 2.0f))

            // Subtle blinking overhead warning diode tucked cleanly in the corner strut
            val blink = 0.35f + 0.65f * ((sin(stageClockSec * 3.0f + if (isLeft) 0f else 1.57f) + 1f) * 0.5f)
            val beaconX = if (isLeft) edgeX + cornerW * 0.26f else edgeX - cornerW * 0.26f
            val beaconY = cornerH * 0.32f
            drawCircle(
                color = accent.copy(alpha = 0.26f * blink),
                radius = 7f,
                center = Offset(beaconX, beaconY),
            )
            drawCircle(
                color = accent.copy(alpha = 0.85f * blink),
                radius = 2.4f,
                center = Offset(beaconX, beaconY),
            )
        }

        if (isIndustrial) {
            // Softly swaying foreground hanging cables tucked into top-left and top-right margins
            val sway = sin(stageClockSec * 1.15f) * 3.5f
            val leftStart = Offset(w * 0.02f + fgShift * 0.2f, 0f)
            val leftEnd = Offset(w * 0.13f + fgShift * 0.2f, 0f)
            val leftDip = Offset(w * 0.075f + fgShift * 0.2f + sway, h * 0.075f)
            scratchBeamPath.reset()
            scratchBeamPath.moveTo(leftStart.x, leftStart.y)
            scratchBeamPath.quadraticBezierTo(leftDip.x, leftDip.y, leftEnd.x, leftEnd.y)
            drawPath(path = scratchBeamPath, color = outlineInk.copy(alpha = 0.75f), style = Stroke(width = 3.2f, cap = StrokeCap.Round))
            drawPath(path = scratchBeamPath, color = accent.copy(alpha = 0.24f), style = Stroke(width = 1.1f, cap = StrokeCap.Round))

            val rightStart = Offset(w * 0.87f + fgShift * 0.2f, 0f)
            val rightEnd = Offset(w * 0.98f + fgShift * 0.2f, 0f)
            val rightDip = Offset(w * 0.925f + fgShift * 0.2f - sway, h * 0.070f)
            scratchBeamPath.reset()
            scratchBeamPath.moveTo(rightStart.x, rightStart.y)
            scratchBeamPath.quadraticBezierTo(rightDip.x, rightDip.y, rightEnd.x, rightEnd.y)
            drawPath(path = scratchBeamPath, color = outlineInk.copy(alpha = 0.75f), style = Stroke(width = 3.2f, cap = StrokeCap.Round))
            drawPath(path = scratchBeamPath, color = accent.copy(alpha = 0.24f), style = Stroke(width = 1.1f, cap = StrokeCap.Round))

            // Bottom corner foreground rotating gear silhouettes nestled into the lower apron edge
            val fgGearR = (w * 0.048f).coerceIn(16f, 28f)
            drawGearSilhouette(
                center = Offset(fgGearR * 0.25f + fgShift * 0.3f, h - fgGearR * 0.15f),
                radius = fgGearR,
                teeth = 10,
                angleRad = -stageClockSec * 0.42f,
                fillColor = fgDark.copy(alpha = 0.86f),
                rimColor = accent.copy(alpha = 0.34f + animPhase * 0.12f),
                outlineColor = outlineInk,
            )
            drawGearSilhouette(
                center = Offset(w - fgGearR * 0.25f + fgShift * 0.3f, h - fgGearR * 0.15f),
                radius = fgGearR,
                teeth = 10,
                angleRad = stageClockSec * 0.42f,
                fillColor = fgDark.copy(alpha = 0.86f),
                rimColor = accent.copy(alpha = 0.34f + animPhase * 0.12f),
                outlineColor = outlineInk,
            )
        } else {
            // Peripheral foreground diorama silhouettes for urban / ruins / canyon / coastal stages
            // (strictly outer 10% bottom corners & top-edge cable droop; zero central combatant overlap)
            val cornerBaseW = w * 0.095f
            val cornerBaseH = h * 0.068f
            for (side in -1..1 step 2) {
                val isLeft = side < 0
                val edgeX = if (isLeft) fgShift * 0.28f else w + fgShift * 0.28f
                val innerX = if (isLeft) edgeX + cornerBaseW else edgeX - cornerBaseW
                val midX = if (isLeft) edgeX + cornerBaseW * 0.48f else edgeX - cornerBaseW * 0.48f
                scratchBeamPath.reset()
                scratchBeamPath.moveTo(edgeX, h)
                scratchBeamPath.lineTo(edgeX, h - cornerBaseH)
                scratchBeamPath.lineTo(midX, h - cornerBaseH * 0.62f)
                scratchBeamPath.lineTo(innerX, h)
                scratchBeamPath.close()
                drawPath(path = scratchBeamPath, color = fgDark.copy(alpha = 0.84f))
                drawPath(path = scratchBeamPath, color = accent.copy(alpha = 0.26f), style = Stroke(width = 1.4f))
            }
            if (environment.surfaceMaterial == GroundSurfaceMaterial.ASPHALT_GRID) {
                val sway = sin(stageClockSec * 1.05f) * 2.8f
                scratchBeamPath.reset()
                scratchBeamPath.moveTo(w * 0.01f + fgShift * 0.18f, 0f)
                scratchBeamPath.quadraticBezierTo(w * 0.065f + fgShift * 0.18f + sway, h * 0.062f, w * 0.12f + fgShift * 0.18f, 0f)
                drawPath(path = scratchBeamPath, color = outlineInk.copy(alpha = 0.68f), style = Stroke(width = 2.6f, cap = StrokeCap.Round))
            }
        }
    }

    private fun DrawScope.drawGearSilhouette(
        center: Offset,
        radius: Float,
        teeth: Int,
        angleRad: Float,
        fillColor: Color,
        rimColor: Color,
        outlineColor: Color,
    ) {
        val innerR = radius * 0.74f
        val step = (2.0 * PI / teeth).toFloat()
        scratchBeamPath.reset()
        for (i in 0 until teeth) {
            val a0 = angleRad + i * step
            val a1 = a0 + step * 0.28f
            val a2 = a0 + step * 0.52f
            val a3 = a0 + step * 0.80f
            val p0 = Offset(center.x + cos(a0) * innerR, center.y + sin(a0) * innerR)
            val p1 = Offset(center.x + cos(a1) * radius, center.y + sin(a1) * radius)
            val p2 = Offset(center.x + cos(a2) * radius, center.y + sin(a2) * radius)
            val p3 = Offset(center.x + cos(a3) * innerR, center.y + sin(a3) * innerR)
            if (i == 0) scratchBeamPath.moveTo(p0.x, p0.y) else scratchBeamPath.lineTo(p0.x, p0.y)
            scratchBeamPath.lineTo(p1.x, p1.y)
            scratchBeamPath.lineTo(p2.x, p2.y)
            scratchBeamPath.lineTo(p3.x, p3.y)
        }
        scratchBeamPath.close()
        drawPath(path = scratchBeamPath, color = fillColor)
        drawPath(path = scratchBeamPath, color = outlineColor, style = Stroke(width = 2.0f))
        drawCircle(color = rimColor, radius = radius * 0.36f, center = center, style = Stroke(width = 1.6f))
    }

    /**
     * Zero-allocation atmospheric and dramatic event overlays for Act III missions:
     * - ACT3_UPPER_ATMOSPHERE: Drifting sunlit high-altitude cloud & fog ribbons
     * - ACT3_EMP_DISABLE: Sweeping Dark Fortress EMP disruption wave rings & static bars
     * - ACT3_ASTRO_INTERIOR: Crisp cyan Astro Megaship tactical bridge framing & alert pulses
     * - ACT3_SHUTTLE_INTERIOR: Warm amber Terra Venture Civilian Shuttle rescue bay lighting
     * - ACT3_GRID_MUTATION: Overhead Morphin Grid Portal rift vortex & crackling mutation arcs
     */
    private fun DrawScope.drawAct3EnvironmentCueOverlay(
        cue: String,
        camera: BattlefieldCameraState,
        stageClockSec: Float,
    ) {
        val w = size.width
        val h = size.height
        val horizonY = camera.horizonYPx
        when (cue) {
            "ACT3_UPPER_ATMOSPHERE" -> {
                // High-altitude rolling cloud banks and volumetric atmospheric fog
                for (i in 0..5) {
                    val drift = ((stageClockSec * (18f + i * 8f) + i * w * 0.22f) % (w * 1.5f)) - w * 0.25f
                    val bandY = h * (0.35f + (i % 3) * 0.18f)
                    val bandW = w * (0.50f + (i % 2) * 0.22f)
                    val bandH = h * (0.12f + (i % 2) * 0.06f)
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0x44E0F2FE),
                                Color(0x227DD3FC),
                                Color(0x1038BDF8),
                                Color.Transparent,
                            ),
                            center = Offset(drift + bandW * 0.5f, bandY),
                            radius = bandW * 0.55f,
                        ),
                        topLeft = Offset(drift, bandY - bandH * 0.5f),
                        size = Size(bandW, bandH),
                    )
                }
                // Low-altitude horizon fog layer blanketing the lower fighting plane
                val lowFogY = h * 0.62f
                val lowFogDrift = sin(stageClockSec * 0.8f) * (w * 0.05f)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x24BAE6FD),
                            Color(0x38E0F2FE),
                            Color(0x1538BDF8),
                        ),
                        startY = lowFogY,
                        endY = h,
                    ),
                    topLeft = Offset(0f, lowFogY),
                    size = Size(w, h - lowFogY),
                )
            }
            "ACT3_EMP_DISABLE" -> {
                val pulseCycle = (stageClockSec * 0.55f) % 1f
                val pulseRadius = w * (0.12f + pulseCycle * 0.78f)
                val pulseAlpha = ((1f - pulseCycle) * 0.44f).coerceIn(0f, 0.44f)
                val empOrigin = Offset(w * 0.76f, horizonY * 0.62f)
                drawCircle(
                    color = Color(0xFFA855F7).copy(alpha = pulseAlpha),
                    radius = pulseRadius,
                    center = empOrigin,
                    style = Stroke(width = 3.2f),
                )
                drawCircle(
                    color = Color(0xFFEF4444).copy(alpha = pulseAlpha * 0.72f),
                    radius = (pulseRadius * 0.72f).coerceAtLeast(8f),
                    center = empOrigin,
                    style = Stroke(width = 2.0f),
                )
                // Horizontal EMP scanline flicker across affected vessels
                val flicker = (0.08f + 0.06f * sin(stageClockSec * 14f)).coerceIn(0.02f, 0.14f)
                for (i in 0..4) {
                    val y = h * (0.18f + i * 0.15f) + sin(stageClockSec * 9f + i) * 6f
                    drawLine(
                        color = Color(0xFFC084FC).copy(alpha = flicker),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.6f,
                    )
                }
            }
            "ACT3_ASTRO_INTERIOR" -> {
                val alertAlpha = (0.10f + 0.08f * sin(stageClockSec * 3.8f)).coerceIn(0.03f, 0.18f)
                drawLine(
                    color = CyberCyan.copy(alpha = alertAlpha * 2.2f),
                    start = Offset(0f, h * 0.04f),
                    end = Offset(w, h * 0.04f),
                    strokeWidth = 3f,
                )
                drawLine(
                    color = CyberCyan.copy(alpha = alertAlpha * 1.5f),
                    start = Offset(0f, horizonY),
                    end = Offset(w, horizonY),
                    strokeWidth = 1.8f,
                )
            }
            "ACT3_SHUTTLE_INTERIOR" -> {
                val beaconAlpha = (0.10f + 0.09f * sin(stageClockSec * 4.5f)).coerceIn(0.03f, 0.19f)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MorphinGold.copy(alpha = beaconAlpha),
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = h * 0.24f,
                    ),
                    topLeft = Offset.Zero,
                    size = Size(w, h * 0.24f),
                )
                drawLine(
                    color = Color(0xFFF59E0B).copy(alpha = beaconAlpha * 2.0f),
                    start = Offset(0f, h * 0.045f),
                    end = Offset(w, h * 0.045f),
                    strokeWidth = 3f,
                )
            }
            "ACT3_GRID_MUTATION" -> {
                val portalCenter = Offset(w * 0.72f, horizonY * 0.34f)
                val breathe = 1f + 0.10f * sin(stageClockSec * 3.4f)
                val outerR = w * 0.16f * breathe
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x66EF4444),
                            Color(0x4DA855F7),
                            Color.Transparent,
                        ),
                        center = portalCenter,
                        radius = outerR,
                    ),
                    radius = outerR,
                    center = portalCenter,
                )
                drawCircle(
                    color = Color(0xFFF43F5E).copy(alpha = 0.55f),
                    radius = outerR * 0.56f,
                    center = portalCenter,
                    style = Stroke(width = 2.4f),
                )
                // Crackling mutation conduits descending from the Grid Portal toward the wreckage/colossus
                for (i in 0..2) {
                    val jitterX = sin(stageClockSec * 12f + i * 2.1f) * w * 0.03f
                    val targetX = portalCenter.x + (i - 1) * w * 0.06f + jitterX
                    drawLine(
                        color = if (i == 1) Color(0xCCF43F5E) else Color(0x99A855F7),
                        start = portalCenter,
                        end = Offset(targetX, horizonY * 1.04f),
                        strokeWidth = if (i == 1) 2.6f else 1.8f,
                        cap = StrokeCap.Round,
                    )
                }
            }
            "EARTH_PRIME_PORTAL_SURGE" -> {
                // Overhead cyan-and-gold Morphin Grid anomaly rift crackling above devastated Earth Prime
                val riftCenter = Offset(w * 0.56f, horizonY * 0.28f)
                val breathe = 1f + 0.09f * sin(stageClockSec * 3.1f)
                val outerR = w * 0.15f * breathe
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            CyberCyan.copy(alpha = 0.36f),
                            MorphinGold.copy(alpha = 0.22f),
                            Color.Transparent,
                        ),
                        center = riftCenter,
                        radius = outerR,
                    ),
                    radius = outerR,
                    center = riftCenter,
                )
                drawCircle(
                    color = CyberCyan.copy(alpha = 0.52f),
                    radius = outerR * 0.54f,
                    center = riftCenter,
                    style = Stroke(width = 2.2f),
                )
                for (i in 0..1) {
                    val jitter = sin(stageClockSec * 10.5f + i * 2.4f) * w * 0.025f
                    drawLine(
                        color = (if (i == 0) CyberCyan else MorphinGold).copy(alpha = 0.54f),
                        start = riftCenter,
                        end = Offset(riftCenter.x + (if (i == 0) -w * 0.05f else w * 0.05f) + jitter, horizonY * 0.96f),
                        strokeWidth = 1.8f,
                        cap = StrokeCap.Round,
                    )
                }
            }
            "ACT2_LIGHTS_OF_ORION" -> {
                // Golden Lights of Orion starlight column descending through the warehouse skylight
                val colX = w * 0.38f
                val pulse = 0.65f + 0.35f * sin(stageClockSec * 3.6f)
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            MorphinGold.copy(alpha = 0.18f * pulse),
                            Color(0xFFFEF08A).copy(alpha = 0.24f * pulse),
                            MorphinGold.copy(alpha = 0.18f * pulse),
                            Color.Transparent,
                        ),
                        startX = colX - w * 0.12f,
                        endX = colX + w * 0.12f,
                    ),
                    topLeft = Offset(colX - w * 0.12f, 0f),
                    size = Size(w * 0.24f, horizonY * 1.06f),
                )
            }
        }
    }
}
