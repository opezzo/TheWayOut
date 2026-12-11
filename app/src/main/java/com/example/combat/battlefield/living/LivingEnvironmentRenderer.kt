package com.example.combat.battlefield.living

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.combat.battlefield.BattlefieldCameraState
import com.example.combat.vfx.ActiveVfxInstance
import com.example.combat.vfx.CombatVfxEventType
import com.example.combat.vfx.CombatVfxManager
import com.example.combat.vfx.VfxQualityPreset
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Presentation-only renderer for the Living Battlefield Environment System.
 * Integrates directly into the existing 5-layer straight-on fighting-game stage without
 * introducing a competing VFX renderer or obscuring fighters / combat HUD.
 *
 * All combat-triggered and environmental particle/burst VFX are dispatched strictly through
 * [LivingEnvironmentVfxBridge] -> [CombatVfxManager] -> PixelVfxEngine.
 */
object LivingEnvironmentRenderer {

    /**
     * Resolves the stage pixel anchor for an environmental object so tap hitboxes, visual props,
     * and PixelVfxEngine cues align on the exact same straight-on coordinate plane.
     */
    fun resolveObjectAnchor(
        placement: EnvStagePlacement,
        stageWidth: Float,
        stageHeight: Float,
        camera: BattlefieldCameraState,
    ): Offset {
        val x = (stageWidth * placement.xFraction + camera.parallaxOffsetXPx * when (placement.renderLayer) {
            2 -> 0.45f
            3 -> 0.72f
            else -> 0.90f
        }).coerceIn(stageWidth * 0.05f, stageWidth * 0.95f)
        val minY = (camera.horizonYPx - stageHeight * 0.06f).coerceAtLeast(stageHeight * 0.36f)
        val maxY = (camera.groundBottomY - stageHeight * 0.04f).coerceAtLeast(minY + 12f)
        val y = (stageHeight * placement.yFraction).coerceIn(minY, maxY)
        return Offset(x, y)
    }

    /**
     * Layers 1–2: Renders natural real-time periodic environmental events and subtle ambient world
     * motion strictly BEHIND combatants (driven by [LivingEnvironmentController.ambientClockSec],
     * independent of 1x / 2x / 3x combat speed).
     */
    fun DrawScope.drawLivingMidgroundLayer(
        controller: LivingEnvironmentController,
        camera: BattlefieldCameraState,
    ) {
        val w = size.width
        val h = size.height
        val horizonY = camera.horizonYPx
        val clock = controller.ambientClockSec
        val throttle = controller.effectiveAmbientThrottle
        val profile = controller.profile

        // Subtle continuous ambient pulse tailored to the active environment's AmbientMotionKind
        val ambientPulse = (0.5f + 0.5f * sin(clock * 1.15f)) * throttle
        drawAmbientMotionAccent(
            motionKind = profile.ambient.motionKind,
            primary = profile.ambient.primaryAccent,
            secondary = profile.ambient.secondaryAccent,
            horizonY = horizonY,
            clock = clock,
            throttle = throttle,
            ambientPulse = ambientPulse,
            parallaxX = camera.parallaxOffsetXPx * 0.45f,
        )

        // Timed natural periodic background event (only draws when in its active real-time window)
        if (controller.isPeriodicEventActive) {
            val p = controller.periodicEventProgress
            val envelope = sin(p * PI.toFloat()).coerceIn(0f, 1f) * throttle
            if (envelope > 0.01f) {
                drawPeriodicEventVisual(
                    kind = profile.periodicEvent.eventKind,
                    accent = profile.periodicEvent.accentColor,
                    progress = p,
                    envelope = envelope,
                    horizonY = horizonY,
                    parallaxX = camera.parallaxOffsetXPx * 0.40f,
                )
            }
        }
    }

    /**
     * Layers 3–4: Renders tactical hazard warning floor bands (ONLY when a hazard is actively
     * telegraphing on specific lanes) and grounded environmental objects with unmistakable
     * INTACT / DAMAGED / CRITICAL / DESTROYED visual feedback.
     */
    fun DrawScope.drawLivingObjectsAndHazardsLayer(
        controller: LivingEnvironmentController,
        runtimeState: LivingEnvironmentRuntimeState?,
        camera: BattlefieldCameraState,
        eligibleRangerObjectIds: Set<String> = emptySet(),
    ) {
        if (runtimeState == null) return
        val clock = controller.ambientClockSec
        val throttle = controller.effectiveAmbientThrottle

        // 1. Tactical lane-scoped hazard warning bands (distinct from attack VFX)
        runtimeState.hazards.forEach { hz ->
            if (hz.isWarningActive && !hz.isDisabledByCounterplay) {
                drawHazardWarningFloorBand(
                    hazard = hz,
                    camera = camera,
                    clock = clock,
                    throttle = throttle,
                )
            }
        }

        // 2. Grounded environmental objects in Layer 3/4 framing slots (never obscuring fighters)
        runtimeState.objects.forEach { obj ->
            val anchor = resolveObjectAnchor(obj.placement, size.width, size.height, camera)
            val isEligibleNow = obj.defId in eligibleRangerObjectIds && !obj.isDestroyed
            drawLivingEnvObject(
                obj = obj,
                anchor = anchor,
                clock = clock,
                isEligibleForRanger = isEligibleNow,
            )
        }
    }

    /**
     * Layer 5: Renders throttled combat-reactive environmental lighting echoes AFTER sprites and
     * PixelVfxEngine passes, capped cleanly so fighters and UI remain 100% readable.
     */
    fun DrawScope.drawLivingForegroundReactionsLayer(
        controller: LivingEnvironmentController,
        camera: BattlefieldCameraState,
    ) {
        val w = size.width
        val h = size.height
        val throttle = controller.effectiveAmbientThrottle
        val reactionStyle = controller.profile.combatReactive.reactionStyle

        controller.forEachActiveReaction { slot ->
            val p = slot.progress()
            val env = sin(p * PI.toFloat()).coerceIn(0f, 1f) * slot.intensity * (0.55f + 0.45f * throttle)
            if (env > 0.008f) {
                val color = slot.accentColor
                when (reactionStyle) {
                    CombatReactionStyle.CITADEL_CRIMSON_LIGHTNING_RESPONSE,
                    CombatReactionStyle.REACTOR_OVERLOAD_ARC,
                    CombatReactionStyle.MOON_F4_HIGH_VOLTAGE_SURGE,
                    CombatReactionStyle.NEON_TRACK_OVERDRIVE_STROBE,
                    CombatReactionStyle.ACT3_BRIDGE_ALERT_RIM_PULSE,
                    -> {
                        // Rim edge electric flicker along outer stage frame (keeps center fighters crisp)
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colorStops = arrayOf(
                                    0.00f to color.copy(alpha = env * 0.72f),
                                    0.14f to Color.Transparent,
                                    0.86f to Color.Transparent,
                                    1.00f to color.copy(alpha = env * 0.72f),
                                ),
                            ),
                            topLeft = Offset.Zero,
                            size = Size(w, h),
                        )
                    }
                    CombatReactionStyle.FOUNDRY_SPARK_CASCADE,
                    CombatReactionStyle.MOON_F2_CLOCKWORK_SPARK_BURST,
                    CombatReactionStyle.DESERT_EMBER_ERUPTION,
                    CombatReactionStyle.CANYON_DUST_CLOUD_SURGE,
                    CombatReactionStyle.LUNAR_DUST_SHOCK_RING,
                    CombatReactionStyle.ACT3_CABIN_PRESSURE_SHUDDER,
                    -> {
                        // Ground-level impact dust/heat glow rising softly from the fighting plane
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, color.copy(alpha = env * 0.55f)),
                                startY = camera.groundTopY,
                                endY = camera.groundBottomY,
                            ),
                            topLeft = Offset(0f, camera.groundTopY),
                            size = Size(w, (camera.groundBottomY - camera.groundTopY).coerceAtLeast(1f)),
                        )
                    }
                    else -> {
                        // Atmospheric horizon rim echo that enriches lighting without obscuring center action
                        drawRect(
                            brush = Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.00f to color.copy(alpha = env * 0.35f),
                                    0.35f to Color.Transparent,
                                    0.78f to Color.Transparent,
                                    1.00f to color.copy(alpha = env * 0.45f),
                                ),
                            ),
                            topLeft = Offset.Zero,
                            size = Size(w, h),
                        )
                    }
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // INTERNAL DRAWING HELPERS (ZERO ALLOCATION HOT PATHS)
    // -------------------------------------------------------------------------

    private fun DrawScope.drawAmbientMotionAccent(
        motionKind: AmbientMotionKind,
        primary: Color,
        secondary: Color,
        horizonY: Float,
        clock: Float,
        throttle: Float,
        ambientPulse: Float,
        parallaxX: Float,
    ) {
        val w = size.width
        when (motionKind) {
            AmbientMotionKind.SKYLINE_SEARCHLIGHTS_AND_TRAFFIC -> {
                for (i in 0..1) {
                    val baseX = w * (0.24f + i * 0.52f) + parallaxX
                    val sway = sin(clock * (0.55f + i * 0.18f) + i) * w * 0.12f
                    drawLine(
                        color = primary.copy(alpha = 0.08f * throttle),
                        start = Offset(baseX, horizonY),
                        end = Offset(baseX + sway, 0f),
                        strokeWidth = w * 0.045f,
                        cap = StrokeCap.Round,
                    )
                }
            }
            AmbientMotionKind.COMMAND_PYLON_ENERGY_HUM,
            AmbientMotionKind.REACTOR_PLASMA_CONDUIT_PULSE,
            AmbientMotionKind.MOON_ORBITAL_PRISM_SWEEP,
            AmbientMotionKind.MOON_TESLA_COIL_DISCHARGE,
            AmbientMotionKind.MOON_OPTICAL_CRYSTAL_RESONANCE,
            AmbientMotionKind.SANCTUM_IMPERIAL_MONOLITH_HUM,
            AmbientMotionKind.ASTRO_BRIDGE_HOLO_TELEMETRY,
            -> {
                val bandY = horizonY * 0.86f
                drawLine(
                    color = primary.copy(alpha = (0.10f + ambientPulse * 0.12f).coerceAtMost(0.24f)),
                    start = Offset(w * 0.06f + parallaxX, bandY),
                    end = Offset(w * 0.94f + parallaxX, bandY),
                    strokeWidth = 2.5f,
                )
            }
            AmbientMotionKind.CITADEL_STORM_EMBER_DRIFT,
            AmbientMotionKind.FOUNDRY_SMELTER_HEAT_SHIMMER,
            AmbientMotionKind.MOON_DYNAMO_CLOCKWORK_HUM,
            AmbientMotionKind.DESERT_FORGE_HEAT_HAZE,
            AmbientMotionKind.SHUTTLE_CABIN_EMERGENCY_STROBE,
            -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, primary.copy(alpha = 0.09f * ambientPulse)),
                        startY = horizonY * 0.52f,
                        endY = horizonY,
                    ),
                    topLeft = Offset(0f, horizonY * 0.52f),
                    size = Size(w, horizonY * 0.48f),
                )
            }
            AmbientMotionKind.COSMIC_AURORA_STARDRIFT,
            AmbientMotionKind.DEEP_SPACE_NEBULA_DRIFT,
            -> {
                val drift = sin(clock * 0.35f) * w * 0.08f
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(primary.copy(alpha = 0.14f * throttle), secondary.copy(alpha = 0.06f * throttle), Color.Transparent),
                        center = Offset(w * 0.50f + drift + parallaxX, horizonY * 0.38f),
                        radius = w * 0.45f,
                    ),
                    topLeft = Offset(w * 0.05f + drift + parallaxX, horizonY * 0.05f),
                    size = Size(w * 0.90f, horizonY * 0.65f),
                )
            }
            AmbientMotionKind.HYDRO_VAULT_BUBBLES_AND_STEAM,
            AmbientMotionKind.COASTAL_SPRAY_AND_LIGHTHOUSE,
            AmbientMotionKind.UPPER_ATMOSPHERE_CLOUD_SLIPSTREAM,
            -> {
                for (i in 0..4) {
                    val phase = (clock * 0.28f + i * 0.21f) % 1f
                    val bx = w * (0.12f + i * 0.19f) + sin(clock + i) * 8f + parallaxX
                    val by = horizonY * (0.94f - phase * 0.65f)
                    drawCircle(
                        color = primary.copy(alpha = (1f - phase) * 0.16f * throttle),
                        radius = 3.2f + (i % 2) * 1.6f,
                        center = Offset(bx, by),
                    )
                }
            }
            else -> {
                // Wind streaks / circuit pulses / beacon sweeps along horizon
                for (i in 0..2) {
                    val t = (clock * 0.35f + i * 0.33f) % 1f
                    val sx = w * t
                    val sy = horizonY * (0.45f + i * 0.18f)
                    drawLine(
                        color = secondary.copy(alpha = 0.11f * throttle * sin(t * PI.toFloat()).coerceIn(0f, 1f)),
                        start = Offset(sx - w * 0.06f, sy),
                        end = Offset(sx + w * 0.06f, sy),
                        strokeWidth = 2f,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }

    private fun DrawScope.drawPeriodicEventVisual(
        kind: PeriodicEventKind,
        accent: Color,
        progress: Float,
        envelope: Float,
        horizonY: Float,
        parallaxX: Float,
    ) {
        val w = size.width
        when (kind) {
            PeriodicEventKind.ANGEL_GROVE_SKY_TRANSIT_SWEEP,
            PeriodicEventKind.LUNAR_ORBITAL_SHUTTLE_PASS,
            PeriodicEventKind.HIGHWAY_PATROL_HEADLIGHT_STREAK,
            PeriodicEventKind.SPEEDWAY_TURBO_LAP_FLASH,
            PeriodicEventKind.ACT3_STRATOSPHERE_JET_STREAM,
            -> {
                val trackY = horizonY * when (kind) {
                    PeriodicEventKind.LUNAR_ORBITAL_SHUTTLE_PASS,
                    PeriodicEventKind.ACT3_STRATOSPHERE_JET_STREAM,
                    -> 0.28f
                    PeriodicEventKind.ANGEL_GROVE_SKY_TRANSIT_SWEEP -> 0.68f
                    else -> 0.86f
                }
                val leadX = -w * 0.12f + (w * 1.24f) * progress + parallaxX
                val trailLen = w * 0.16f
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, accent.copy(alpha = 0.42f * envelope), Color.White.copy(alpha = 0.65f * envelope)),
                        startX = leadX - trailLen,
                        endX = leadX,
                    ),
                    start = Offset(leadX - trailLen, trackY),
                    end = Offset(leadX, trackY),
                    strokeWidth = 4.5f,
                    cap = StrokeCap.Round,
                )
            }
            PeriodicEventKind.ZEDD_LIGHTNING_ARC_DISCHARGE,
            PeriodicEventKind.MOON_F4_TESLA_ARC_SURGE,
            -> {
                val boltX = w * 0.50f + parallaxX + sin(progress * 14f) * w * 0.04f
                val path = Path().apply {
                    moveTo(boltX, 0f)
                    lineTo(boltX - w * 0.03f, horizonY * 0.34f)
                    lineTo(boltX + w * 0.025f, horizonY * 0.62f)
                    lineTo(boltX - w * 0.015f, horizonY)
                }
                drawPath(path, color = accent.copy(alpha = 0.48f * envelope), style = Stroke(width = 3.2f, cap = StrokeCap.Round))
            }
            PeriodicEventKind.COASTAL_LIGHTHOUSE_FOG_SWEEP -> {
                val origin = Offset(w * 0.14f + parallaxX, horizonY * 0.44f)
                val angle = -0.35f + progress * 0.70f
                val beamLen = w * 0.72f
                val endX = origin.x + cos(angle) * beamLen
                val endY = origin.y + sin(angle) * beamLen * 0.35f
                drawLine(
                    color = accent.copy(alpha = 0.18f * envelope),
                    start = origin,
                    end = Offset(endX, endY),
                    strokeWidth = horizonY * 0.18f,
                    cap = StrokeCap.Round,
                )
            }
            PeriodicEventKind.STARLIGHT_COMET_TRANSIT,
            PeriodicEventKind.ACT3_TERRA_VENTURE_BEACON_PASS,
            -> {
                val cx = w * (0.12f + progress * 0.78f) + parallaxX
                val cy = horizonY * (0.14f + progress * 0.32f)
                drawLine(
                    color = accent.copy(alpha = 0.55f * envelope),
                    start = Offset(cx - w * 0.12f, cy - horizonY * 0.05f),
                    end = Offset(cx, cy),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round,
                )
                drawCircle(color = Color.White.copy(alpha = 0.72f * envelope), radius = 3.8f, center = Offset(cx, cy))
            }
            PeriodicEventKind.SUBCRAFT_SONAR_AND_BALLAST_CYCLE,
            PeriodicEventKind.THRONE_BARRIER_HARMONIC_PULSE,
            PeriodicEventKind.SPIRE_GRID_RELAY_SURGE,
            PeriodicEventKind.MOON_F2_DYNAMO_BUS_PULSE,
            PeriodicEventKind.MOON_F3_RANGEFINDER_SWEEP,
            PeriodicEventKind.MOON_F5_OPTICAL_PRISM_SWEEP,
            PeriodicEventKind.ACT3_MEGASHIP_SHIELD_DIAGNOSTIC,
            -> {
                val radius = w * (0.10f + progress * 0.44f)
                drawCircle(
                    color = accent.copy(alpha = 0.24f * envelope),
                    radius = radius,
                    center = Offset(w * 0.50f + parallaxX, horizonY * 0.78f),
                    style = Stroke(width = 2.6f),
                )
            }
            else -> {
                // Vent plumes / molten pour glow / rockfall dust rising cleanly near horizon
                val plumeX = w * 0.76f + parallaxX
                val plumeH = horizonY * (0.18f + progress * 0.26f)
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.30f * envelope), Color.Transparent),
                        center = Offset(plumeX, horizonY - plumeH * 0.5f),
                        radius = w * 0.14f,
                    ),
                    topLeft = Offset(plumeX - w * 0.14f, horizonY - plumeH),
                    size = Size(w * 0.28f, plumeH),
                )
            }
        }
    }

    private fun DrawScope.drawHazardWarningFloorBand(
        hazard: EnvHazardState,
        camera: BattlefieldCameraState,
        clock: Float,
        throttle: Float,
    ) {
        val pulse = (0.45f + 0.55f * sin(clock * 6.5f)) * throttle
        val groundSpan = (camera.groundBottomY - camera.groundTopY).coerceAtLeast(18f)
        val bandH = (groundSpan / 3.4f).coerceAtLeast(10f)
        val w = size.width

        hazard.affectedLanes.forEach { lane ->
            val laneIndex = lane.coerceIn(0, 2)
            val laneCenterY = camera.groundTopY + groundSpan * (0.20f + laneIndex * 0.30f)
            val topY = laneCenterY - bandH * 0.42f
            drawRect(
                brush = Brush.horizontalGradient(
                    colorStops = arrayOf(
                        0.00f to Color.Transparent,
                        0.12f to hazard.warningColor.copy(alpha = 0.14f * pulse),
                        0.50f to hazard.warningColor.copy(alpha = 0.22f * pulse),
                        0.88f to hazard.warningColor.copy(alpha = 0.14f * pulse),
                        1.00f to Color.Transparent,
                    ),
                ),
                topLeft = Offset(0f, topY),
                size = Size(w, bandH * 0.84f),
            )
            // Tactical warning rail border lines (visually distinct from combat spell rings)
            drawLine(
                color = hazard.warningColor.copy(alpha = 0.48f * pulse),
                start = Offset(w * 0.08f, topY),
                end = Offset(w * 0.92f, topY),
                strokeWidth = 1.6f,
            )
            drawLine(
                color = hazard.warningColor.copy(alpha = 0.48f * pulse),
                start = Offset(w * 0.08f, topY + bandH * 0.84f),
                end = Offset(w * 0.92f, topY + bandH * 0.84f),
                strokeWidth = 1.6f,
            )
        }
    }

    private fun DrawScope.drawLivingEnvObject(
        obj: LivingEnvObjectState,
        anchor: Offset,
        clock: Float,
        isEligibleForRanger: Boolean,
    ) {
        val baseW = (size.width * 0.056f).coerceIn(22f, 44f)
        val baseH = (size.height * 0.075f).coerceIn(24f, 48f)

        // Contact shadow anchoring the environmental object onto the straight-on stage
        drawOval(
            color = Color.Black.copy(alpha = 0.42f),
            topLeft = Offset(anchor.x - baseW * 0.68f, anchor.y + baseH * 0.34f),
            size = Size(baseW * 1.36f, baseH * 0.26f),
        )

        if (obj.destructionState == DestructionState.DESTROYED) {
            // Destroyed rubble/wreckage silhouette
            drawRoundRect(
                color = Color(0xFF1F242D),
                topLeft = Offset(anchor.x - baseW * 0.56f, anchor.y + baseH * 0.08f),
                size = Size(baseW * 1.12f, baseH * 0.32f),
                cornerRadius = CornerRadius(4f, 4f),
            )
            drawLine(
                color = Color(0xFF4B5563),
                start = Offset(anchor.x - baseW * 0.42f, anchor.y + baseH * 0.14f),
                end = Offset(anchor.x + baseW * 0.38f, anchor.y + baseH * 0.34f),
                strokeWidth = 2f,
            )
            return
        }

        val bodyColor = when (obj.category) {
            EnvObjectCategory.EXPLOSIVE_OBJECT -> Color(0xFF3F1D18)
            EnvObjectCategory.FORCE_FIELD_SECURITY -> Color(0xFF1E293B)
            EnvObjectCategory.GENERATOR_CONDUIT -> Color(0xFF162436)
            else -> Color(0xFF202837)
        }
        val frameColor = when (obj.destructionState) {
            DestructionState.CRITICAL -> Color(0xFFEF4444)
            DestructionState.DAMAGED -> Color(0xFFF59E0B)
            else -> obj.accentColor
        }

        // Main grounded chassis silhouette
        drawRoundRect(
            color = bodyColor,
            topLeft = Offset(anchor.x - baseW * 0.5f, anchor.y - baseH * 0.5f),
            size = Size(baseW, baseH),
            cornerRadius = CornerRadius(6f, 6f),
        )
        drawRoundRect(
            color = frameColor.copy(alpha = if (obj.isActivated) 0.55f else 0.85f),
            topLeft = Offset(anchor.x - baseW * 0.5f, anchor.y - baseH * 0.5f),
            size = Size(baseW, baseH),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 2.0f),
        )

        // Category-distinctive illuminated core / status indicator
        val corePulse = 0.55f + 0.45f * sin(clock * (if (obj.destructionState == DestructionState.CRITICAL) 9f else 3.2f))
        drawCircle(
            color = frameColor.copy(alpha = (0.45f + 0.45f * corePulse).coerceIn(0f, 1f)),
            radius = baseW * 0.20f,
            center = Offset(anchor.x, anchor.y - baseH * 0.08f),
        )

        // Active security field dome indicator
        if (obj.isSecurityFieldActive) {
            drawCircle(
                color = obj.accentColor.copy(alpha = 0.22f * corePulse),
                radius = baseW * 0.72f,
                center = anchor,
                style = Stroke(width = 2f),
            )
        }

        // Progressive structural cracks for DAMAGED and CRITICAL states
        if (obj.destructionState == DestructionState.DAMAGED || obj.destructionState == DestructionState.CRITICAL) {
            drawLine(
                color = Color(0xFF0B0E14),
                start = Offset(anchor.x - baseW * 0.32f, anchor.y - baseH * 0.25f),
                end = Offset(anchor.x + baseW * 0.14f, anchor.y + baseH * 0.18f),
                strokeWidth = 2.2f,
            )
        }
        if (obj.destructionState == DestructionState.CRITICAL) {
            drawLine(
                color = Color(0xFFF97316),
                start = Offset(anchor.x + baseW * 0.28f, anchor.y - baseH * 0.30f),
                end = Offset(anchor.x - baseW * 0.18f, anchor.y + baseH * 0.26f),
                strokeWidth = 2.4f,
            )
        }

        // Subtle contextual interactive highlight ring ONLY when eligible for the active Ranger
        if (isEligibleForRanger) {
            val ringPulse = 0.5f + 0.5f * sin(clock * 4.5f)
            drawCircle(
                color = obj.accentColor.copy(alpha = 0.30f + 0.38f * ringPulse),
                radius = baseW * (0.64f + 0.08f * ringPulse),
                center = anchor,
                style = Stroke(width = 2.2f),
            )
        }
    }
}

/**
 * Sole bridge from Living Battlefield Environment gameplay/reaction cues into [CombatVfxManager]
 * and PixelVfxEngine, enforcing quality-preset concurrency caps without adding any competing renderer.
 */
object LivingEnvironmentVfxBridge {

    fun dispatchCue(
        vfxManager: CombatVfxManager,
        cue: EnvVfxDispatchCue,
        qualityPreset: VfxQualityPreset = vfxManager.qualityPreset,
    ): ActiveVfxInstance? {
        // Respect active PixelVfxEngine concurrency budget so combat readability always wins
        if (vfxManager.activeInstances().size >= qualityPreset.maxConcurrentEffects) {
            return null
        }
        return vfxManager.triggerById(
            effectId = cue.effectId,
            attackerId = cue.anchorKey,
            targetIds = cue.targetIds.ifEmpty { listOf(cue.anchorKey) },
            primaryColor = cue.primaryColor,
            secondaryColor = cue.secondaryColor,
            eventType = if (cue.isHazardCue) {
                CombatVfxEventType.ATTACK_CONNECTED
            } else {
                CombatVfxEventType.BUFF_APPLIED
            },
            isCrit = false,
            hitCount = 1,
        )
    }
}
