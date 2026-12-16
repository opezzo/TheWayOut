package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import com.example.model.ExpeditionBiome
import com.example.ui.hd2d.ApprovedRangerArtworkRegistry
import com.example.ui.hd2d.OverhaulPipelineCatalog
import com.example.ui.hd2d.ZordVisualForm
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.zordVisualFormFor
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.sin

/**
 * Pure, deterministic viewport-proportional composition metrics for [ExpeditionPixelSceneCanvas].
 *
 * All sprite scales and anchor centers are computed directly from the rendered canvas dimensions
 * `(widthPx, heightPx)` so Rangers, Turbo vehicles, and Megazords retain consistent, prominent
 * visual proportions across every screen density (`mdpi` through `xxxhdpi` / Galaxy S25) with
 * grounded contact shadows and zero edge or HUD clipping.
 */
data class ExpeditionBannerLayoutMetrics(
    val canvasWidthPx: Float,
    val canvasHeightPx: Float,
    val rangerScale: Float,
    val featuredRangerDrawSizePx: Float,
    val deployedRangerDrawSizePx: Float,
    val zordScale: Float,
    val zordDrawSizePx: Float,
    val featuredCenter: Offset,
    val deployedCenter: Offset?,
    val zordCenter: Offset?,
    val featuredGroundY: Float,
    val deployedGroundY: Float,
    val zordGroundY: Float,
    val featuredVisibleTopY: Float,
    val deployedVisibleTopY: Float?,
    val zordVisibleTopY: Float?,
    val featuredShadowRadiusX: Float,
    val deployedShadowRadiusX: Float,
    val zordShadowRadiusX: Float,
    val backdropScaleX: Float,
    val backdropScaleY: Float,
    val maxActivePanFraction: Float,
    val maxIdlePanFraction: Float,
)

/**
 * Per-frame continuous animation sample produced by [ExpeditionBannerMotionClock].
 * Every periodic channel uses an exact integer divisor of [ExpeditionBannerMotionClock.MASTER_LOOP_MS]
 * so the 60-second infinite loop wraps with zero discontinuity in position or opacity.
 */
data class ExpeditionBannerMotionFrame(
    val elapsedMs: Long,
    val scrollPhase: Float,
    val idleWave: Float,
    val backdropPanFraction: Float,
    val deployedIsSkirmishBurst: Boolean,
    val deployedBurstPhase: Float,
    val deployedBurstEnvelope: Float,
    val featuredIsSkirmishBurst: Boolean,
    val featuredBurstPhase: Float,
    val featuredBurstEnvelope: Float,
    val zordIsTurboRush: Boolean,
    val zordBurstPhase: Float,
    val zordBurstEnvelope: Float,
)

object ExpeditionBannerComposition {

    const val BACKDROP_SCALE_X = 1.07f
    const val BACKDROP_SCALE_Y = 1.03f
    const val MAX_ACTIVE_PAN_FRACTION = 0.022f
    const val MAX_IDLE_PAN_FRACTION = 0.010f

    private const val RANGER_BASE_SIZE_PX = 94f
    private const val RANGER_GROUND_OFFSET_FACTOR = 0.43f
    private const val HD_PIVOT_GROUND_Y = 0.922f

    // Target sprite cell heights expressed as fractions of banner viewport height `h`.
    private const val RANGER_HEIGHT_FRACTION = 0.62f
    private const val RANGER_MAX_WIDTH_FRACTION = 0.34f
    private const val LOW_PROFILE_VEHICLE_HEIGHT_FRACTION = 0.96f
    private const val TALL_VEHICLE_HEIGHT_FRACTION = 0.88f
    private const val GIANT_ZORD_HEIGHT_FRACTION = 0.80f
    private const val VEHICLE_MAX_WIDTH_FRACTION = 0.44f
    private const val GIANT_ZORD_MAX_WIDTH_FRACTION = 0.40f

    // Approximate top-margin fraction inside each 256x256 / 1024x1024 cell above the visible subject.
    private const val RANGER_CELL_TOP_PADDING_FRACTION = 0.16f
    private const val LOW_PROFILE_VEHICLE_TOP_PADDING_FRACTION = 0.38f
    private const val TALL_VEHICLE_TOP_PADDING_FRACTION = 0.24f
    private const val GIANT_ZORD_TOP_PADDING_FRACTION = 0.14f

    private val LOW_PROFILE_VEHICLE_IDS = setOf(
        "zord_turbo_red_lightning",
        "zord_turbo_wind_chaser",
        "zord_robo_racer_cruiser",
    )

    private val TALL_TURBO_VEHICLE_IDS = setOf(
        "zord_turbo_mountain_blaster",
        "zord_turbo_desert_thunder",
        "zord_turbo_dune_star",
    )

    /**
     * Canonical showcase vehicle or Zord associated with each Expedition banner when the player
     * has not deployed a different Zord into the slot. Ensures every Turbo Expedition and
     * Angel Grove Recon displays its signature Ranger-and-vehicle/Zord pairing immediately.
     */
    fun defaultShowcaseZordId(expeditionId: String, featuredRangerId: String): String? = when (expeditionId) {
        "exp_grid_recon" -> "zord_dino_megazord"
        "exp_turbo_red" -> "zord_turbo_red_lightning"
        "exp_turbo_blue" -> "zord_turbo_mountain_blaster"
        "exp_turbo_green" -> "zord_turbo_desert_thunder"
        "exp_turbo_yellow" -> "zord_turbo_dune_star"
        "exp_turbo_pink" -> "zord_turbo_wind_chaser"
        "exp_turbo_prestige_phantom" -> "zord_robo_racer"
        else -> when (featuredRangerId) {
            "mmpr_red" -> "zord_dino_megazord"
            "turbo_red" -> "zord_turbo_red_lightning"
            "turbo_blue" -> "zord_turbo_mountain_blaster"
            "turbo_green" -> "zord_turbo_desert_thunder"
            "turbo_yellow" -> "zord_turbo_dune_star"
            "turbo_pink" -> "zord_turbo_wind_chaser"
            "turbo_blue_centurion" -> "zord_robo_racer"
            else -> null
        }
    }

    /**
     * Default Zord form when showcasing an Expedition's signature vehicle (e.g., Robo Racer
     * Patrol Cruiser mode for Blue Senturion's Divatox Subcraft Vault expedition).
     */
    fun defaultShowcaseZordFormId(expeditionId: String): String = when (expeditionId) {
        "exp_turbo_prestige_phantom" -> "cruiser"
        else -> ""
    }

    fun isLowProfileVehicle(zordId: String, formId: String): Boolean =
        zordId in LOW_PROFILE_VEHICLE_IDS ||
            (zordId == "zord_robo_racer" && formId.equals("cruiser", ignoreCase = true))

    fun isTallTurboVehicle(zordId: String): Boolean = zordId in TALL_TURBO_VEHICLE_IDS

    fun computeLayout(
        widthPx: Float,
        heightPx: Float,
        featuredRangerId: String,
        featuredRangerSuitId: String? = null,
        deployedRangerId: String? = null,
        deployedRangerSuitId: String? = null,
        zordId: String? = null,
        zordFormId: String = "",
        zordHasHdAtlas: Boolean = zordId?.let { HdSpriteAnimationRegistry.resolveZordPackage(it, zordFormId) != null } ?: false,
    ): ExpeditionBannerLayoutMetrics {
        val w = widthPx.coerceAtLeast(1f)
        val h = heightPx.coerceAtLeast(1f)
        val isDeployed = !deployedRangerId.isNullOrBlank()
        val hasZord = !zordId.isNullOrBlank()

        val featuredCharMult = ApprovedRangerArtworkRegistry.scaleForRanger(featuredRangerId, featuredRangerSuitId)
        val deployedCharMult = deployedRangerId?.let {
            ApprovedRangerArtworkRegistry.scaleForRanger(it, deployedRangerSuitId)
        } ?: 1f

        // Uniform baseline Ranger cell height derived strictly from banner viewport dimensions.
        val targetBaseRangerCellPx = min(h * RANGER_HEIGHT_FRACTION, w * RANGER_MAX_WIDTH_FRACTION)
        val rangerScale = (targetBaseRangerCellPx / RANGER_BASE_SIZE_PX).coerceAtLeast(0.55f)
        val featuredDrawSize = RANGER_BASE_SIZE_PX * rangerScale * featuredCharMult
        val deployedDrawSize = RANGER_BASE_SIZE_PX * rangerScale * deployedCharMult

        val featuredGroundY = h * 0.895f
        val deployedGroundY = h * 0.910f
        val edgePad = (w * 0.03f).coerceAtLeast(4f)
        val featuredHalfW = featuredDrawSize * 0.40f
        val deployedHalfW = deployedDrawSize * 0.40f

        val featuredX = when {
            isDeployed && hasZord -> (w * 0.19f).coerceIn(featuredHalfW + edgePad, w * 0.30f)
            isDeployed -> (w * 0.31f).coerceIn(featuredHalfW + edgePad, w * 0.40f)
            hasZord -> (w * 0.26f).coerceIn(featuredHalfW + edgePad, w * 0.36f)
            else -> (w * 0.44f).coerceIn(featuredHalfW + edgePad, w - featuredHalfW - edgePad)
        }
        val featuredCenterY = featuredGroundY - featuredDrawSize * RANGER_GROUND_OFFSET_FACTOR
        val featuredCenter = Offset(featuredX, featuredCenterY)
        val featuredCellTopY = featuredGroundY - featuredDrawSize * HD_PIVOT_GROUND_Y
        val featuredVisibleTopY = featuredCellTopY + featuredDrawSize * RANGER_CELL_TOP_PADDING_FRACTION

        val deployedCenter = if (isDeployed) {
            val rawDeployedX = if (hasZord) w * 0.45f else w * 0.67f
            val clampedX = rawDeployedX.coerceIn(deployedHalfW + edgePad, w - deployedHalfW - edgePad)
            Offset(clampedX, deployedGroundY - deployedDrawSize * RANGER_GROUND_OFFSET_FACTOR)
        } else {
            null
        }
        val deployedVisibleTopY = if (isDeployed) {
            val cellTop = deployedGroundY - deployedDrawSize * HD_PIVOT_GROUND_Y
            cellTop + deployedDrawSize * RANGER_CELL_TOP_PADDING_FRACTION
        } else {
            null
        }

        // Compute vehicle / Zord scale & grounded center using the exact renderer span equation.
        var zordScale = 0f
        var zordDrawSize = 0f
        var zordGroundY = h * 0.900f
        var zordCenter: Offset? = null
        var zordVisibleTopY: Float? = null

        if (hasZord && zordId != null) {
            val approvedSpec = OverhaulPipelineCatalog.resolveForZord(zordId, zordFormId)
            val hdPkg = HdSpriteAnimationRegistry.resolveZordPackage(zordId, zordFormId)
            val visualForm = zordVisualFormFor(zordId, zordFormId)
            val isCombinedMegazord = visualForm == ZordVisualForm.COMBINED_MEGAZORD
            val megazordBoost = if (isCombinedMegazord) 1.09f else 1.0f

            val baseRuleSpan = approvedSpec?.let {
                it.scaleRule.baseReferenceSpanPx * it.scaleRule.displayScaleMultiplier
            } ?: (136f * (hdPkg?.pivot?.referenceScale ?: 1f))
            val effectiveSpanAtScale1 = (baseRuleSpan * megazordBoost).coerceAtLeast(1f)

            val lowProfile = isLowProfileVehicle(zordId, zordFormId)
            val tallVehicle = isTallTurboVehicle(zordId)
            val isVehicle = lowProfile || tallVehicle || visualForm == ZordVisualForm.VEHICLE

            val targetZordHeightFrac = when {
                lowProfile -> LOW_PROFILE_VEHICLE_HEIGHT_FRACTION
                tallVehicle || isVehicle -> TALL_VEHICLE_HEIGHT_FRACTION
                else -> GIANT_ZORD_HEIGHT_FRACTION
            }
            val targetZordWidthFrac = if (isVehicle) VEHICLE_MAX_WIDTH_FRACTION else GIANT_ZORD_MAX_WIDTH_FRACTION
            val targetZordCellPx = min(h * targetZordHeightFrac, w * targetZordWidthFrac)

            zordScale = (targetZordCellPx / effectiveSpanAtScale1).coerceAtLeast(0.42f)
            zordDrawSize = effectiveSpanAtScale1 * zordScale
            zordGroundY = if (isVehicle) h * 0.905f else h * 0.895f

            val zordHalfW = zordDrawSize * 0.44f
            val rawZordX = if (isDeployed) w * 0.76f else w * 0.70f
            val clampedZordX = rawZordX.coerceIn(
                minimumValue = (w * 0.56f).coerceAtMost(w - zordHalfW - edgePad),
                maximumValue = (w - zordHalfW - edgePad).coerceAtLeast(zordHalfW + edgePad),
            )

            val zordCenterY = if (zordHasHdAtlas) {
                zordGroundY - zordDrawSize * 0.35f
            } else {
                val anchorFactor = approvedSpec?.scaleRule?.verticalAnchorOffsetFactor ?: -0.02f
                zordGroundY - zordDrawSize * (0.44f + anchorFactor)
            }
            zordCenter = Offset(clampedZordX, zordCenterY)

            val topPadFrac = when {
                lowProfile -> LOW_PROFILE_VEHICLE_TOP_PADDING_FRACTION
                tallVehicle || isVehicle -> TALL_VEHICLE_TOP_PADDING_FRACTION
                else -> GIANT_ZORD_TOP_PADDING_FRACTION
            }
            val zordCellTopY = if (zordHasHdAtlas) {
                zordGroundY - zordDrawSize * HD_PIVOT_GROUND_Y
            } else {
                val anchorFactor = approvedSpec?.scaleRule?.verticalAnchorOffsetFactor ?: -0.02f
                (zordCenterY + zordDrawSize * anchorFactor) - zordDrawSize * 0.50f
            }
            zordVisibleTopY = zordCellTopY + zordDrawSize * topPadFrac
        }

        return ExpeditionBannerLayoutMetrics(
            canvasWidthPx = w,
            canvasHeightPx = h,
            rangerScale = rangerScale,
            featuredRangerDrawSizePx = featuredDrawSize,
            deployedRangerDrawSizePx = deployedDrawSize,
            zordScale = zordScale,
            zordDrawSizePx = zordDrawSize,
            featuredCenter = featuredCenter,
            deployedCenter = deployedCenter,
            zordCenter = zordCenter,
            featuredGroundY = featuredGroundY,
            deployedGroundY = deployedGroundY,
            zordGroundY = zordGroundY,
            featuredVisibleTopY = featuredVisibleTopY,
            deployedVisibleTopY = deployedVisibleTopY,
            zordVisibleTopY = zordVisibleTopY,
            featuredShadowRadiusX = featuredDrawSize * 0.34f,
            deployedShadowRadiusX = deployedDrawSize * 0.34f,
            zordShadowRadiusX = zordDrawSize * 0.40f,
            backdropScaleX = BACKDROP_SCALE_X,
            backdropScaleY = BACKDROP_SCALE_Y,
            maxActivePanFraction = MAX_ACTIVE_PAN_FRACTION,
            maxIdlePanFraction = MAX_IDLE_PAN_FRACTION,
        )
    }

    /**
     * Returns the biome-accurate focal anchor `(xFrac, yFrac)` for localized ambient effects
     * (e.g., Coastal Wind Cliffs lighthouse lantern, Subcraft Vault main viewport sonar).
     */
    fun biomeAmbientFocalPoint(biome: ExpeditionBiome): Offset = when (biome) {
        ExpeditionBiome.COASTAL_WIND_CLIFFS -> Offset(0.36f, 0.32f)
        ExpeditionBiome.SUBCRAFT_VAULT -> Offset(0.50f, 0.45f)
        else -> Offset(0.50f, 0.35f)
    }
}

/**
 * Harmonic motion clock for [ExpeditionPixelSceneCanvas].
 *
 * Every cycle period evenly divides [MASTER_LOOP_MS] (`60_000L`), guaranteeing exact loop
 * continuity at the 60-second wrap boundary and smooth sinusoidal easing with zero binary flicker.
 */
object ExpeditionBannerMotionClock {

    const val MASTER_LOOP_MS = 60_000L

    // All periods below are exact integer divisors of 60,000 ms.
    const val ACTIVE_SCROLL_PERIOD_MS = 2_000L   // 30 cycles / 60s
    const val IDLE_SCROLL_PERIOD_MS = 4_000L     // 15 cycles / 60s
    const val ACTIVE_IDLE_PERIOD_MS = 1_200L     // 50 cycles / 60s
    const val IDLE_IDLE_PERIOD_MS = 2_000L       // 30 cycles / 60s
    const val ACTIVE_PAN_PERIOD_MS = 6_000L      // 10 cycles / 60s
    const val IDLE_PAN_PERIOD_MS = 12_000L       //  5 cycles / 60s

    const val DEPLOYED_BURST_CYCLE_MS = 5_000L   // 12 cycles / 60s
    const val DEPLOYED_ATTACK_WINDOW_MS = 1_000L
    const val FEATURED_BURST_CYCLE_MS = 6_000L   // 10 cycles / 60s
    const val FEATURED_BURST_OFFSET_MS = 3_000L
    const val FEATURED_ATTACK_WINDOW_MS = 1_000L
    const val ZORD_BURST_CYCLE_MS = 7_500L       //  8 cycles / 60s
    const val ZORD_BURST_OFFSET_MS = 1_500L
    const val ZORD_ATTACK_WINDOW_MS = 1_200L

    // Candidate HD sprite-sheet loop durations that evenly divide 60,000 ms.
    private val HARMONIC_SEQUENCE_DIVISORS_MS = intArrayOf(
        500, 600, 750, 800, 1000, 1200, 1500, 2000, 2400, 2500, 3000, 4000, 5000, 6000,
    )

    fun evaluate(
        elapsedMs: Long,
        isDeployed: Boolean,
        isReadyToClaim: Boolean,
    ): ExpeditionBannerMotionFrame {
        val wrappedMs = ((elapsedMs % MASTER_LOOP_MS) + MASTER_LOOP_MS) % MASTER_LOOP_MS
        val isActiveRun = isDeployed && !isReadyToClaim

        val scrollPeriod = if (isActiveRun) ACTIVE_SCROLL_PERIOD_MS else IDLE_SCROLL_PERIOD_MS
        val scrollPhase = ((wrappedMs % scrollPeriod).toDouble() / scrollPeriod.toDouble()).toFloat()

        val idlePeriod = if (isDeployed) ACTIVE_IDLE_PERIOD_MS else IDLE_IDLE_PERIOD_MS
        val idlePhase = (wrappedMs % idlePeriod).toDouble() / idlePeriod.toDouble()
        // Smooth C-infinity cosine bell in [0f, 1f] (eliminates triangle-wave cusps).
        val idleWave = (0.5 - 0.5 * cos(idlePhase * 2.0 * PI)).toFloat()

        val panPeriod = if (isActiveRun) ACTIVE_PAN_PERIOD_MS else IDLE_PAN_PERIOD_MS
        val panAmplitude = if (isActiveRun) {
            ExpeditionBannerComposition.MAX_ACTIVE_PAN_FRACTION
        } else {
            ExpeditionBannerComposition.MAX_IDLE_PAN_FRACTION
        }
        val panRadians = ((wrappedMs % panPeriod).toDouble() / panPeriod.toDouble()) * 2.0 * PI
        val backdropPanFraction = (sin(panRadians) * panAmplitude).toFloat()

        val deployedMod = wrappedMs % DEPLOYED_BURST_CYCLE_MS
        val deployedBurst = isActiveRun && deployedMod < DEPLOYED_ATTACK_WINDOW_MS
        val deployedPhase = if (deployedBurst) {
            (deployedMod.toFloat() / DEPLOYED_ATTACK_WINDOW_MS.toFloat()).coerceIn(0f, 0.999f)
        } else {
            0f
        }
        val deployedEnvelope = if (deployedBurst) smoothBurstEnvelope(deployedPhase) else 0f

        val featuredMod = (wrappedMs + FEATURED_BURST_OFFSET_MS) % FEATURED_BURST_CYCLE_MS
        val featuredBurst = isActiveRun && featuredMod < FEATURED_ATTACK_WINDOW_MS
        val featuredPhase = if (featuredBurst) {
            (featuredMod.toFloat() / FEATURED_ATTACK_WINDOW_MS.toFloat()).coerceIn(0f, 0.999f)
        } else {
            0f
        }
        val featuredEnvelope = if (featuredBurst) smoothBurstEnvelope(featuredPhase) else 0f

        val zordMod = (wrappedMs + ZORD_BURST_OFFSET_MS) % ZORD_BURST_CYCLE_MS
        val zordRush = isActiveRun && zordMod < ZORD_ATTACK_WINDOW_MS
        val zordPhase = if (zordRush) {
            (zordMod.toFloat() / ZORD_ATTACK_WINDOW_MS.toFloat()).coerceIn(0f, 0.999f)
        } else {
            0f
        }
        val zordEnvelope = if (zordRush) smoothBurstEnvelope(zordPhase) else 0f

        return ExpeditionBannerMotionFrame(
            elapsedMs = wrappedMs,
            scrollPhase = scrollPhase,
            idleWave = idleWave,
            backdropPanFraction = backdropPanFraction,
            deployedIsSkirmishBurst = deployedBurst,
            deployedBurstPhase = deployedPhase,
            deployedBurstEnvelope = deployedEnvelope,
            featuredIsSkirmishBurst = featuredBurst,
            featuredBurstPhase = featuredPhase,
            featuredBurstEnvelope = featuredEnvelope,
            zordIsTurboRush = zordRush,
            zordBurstPhase = zordPhase,
            zordBurstEnvelope = zordEnvelope,
        )
    }

    /**
     * Smooth C1 bell envelope in `[0f, 1f]` with zero slope at entry (`phase = 0`) and
     * exit (`phase = 1`), preventing abrupt lunge snaps or hard-cut spark pop-in.
     */
    fun smoothBurstEnvelope(phase: Float): Float {
        val clamped = phase.coerceIn(0f, 1f)
        val s = sin(clamped * PI).toFloat()
        return s * s
    }

    /**
     * Smooth continuous alpha pulse in `[minAlpha, maxAlpha]` for ambient atmospheric particles.
     */
    fun smoothPulse(phase: Float, minAlpha: Float, maxAlpha: Float): Float {
        val normalized = (0.5 + 0.5 * sin(phase.toDouble() * 2.0 * PI)).toFloat()
        return minAlpha + (maxAlpha - minAlpha) * normalized
    }

    /**
     * Snaps a sprite-sheet sequence's duration to the closest exact divisor of [MASTER_LOOP_MS]
     * so HD multi-frame animations maintain natural frame pacing while looping with zero frame
     * skip across the 60-second master clock boundary.
     */
    fun nearestHarmonicPeriodMs(sequenceDurationMs: Int): Long {
        if (sequenceDurationMs <= 0) return 1_000L
        var best = HARMONIC_SEQUENCE_DIVISORS_MS[0]
        var bestDelta = abs(sequenceDurationMs - best)
        for (i in 1 until HARMONIC_SEQUENCE_DIVISORS_MS.size) {
            val candidate = HARMONIC_SEQUENCE_DIVISORS_MS[i]
            val delta = abs(sequenceDurationMs - candidate)
            if (delta < bestDelta) {
                best = candidate
                bestDelta = delta
            }
        }
        return best.toLong()
    }

    fun harmonicSequenceLoopPhase(
        elapsedMs: Long,
        sequenceDurationMs: Int?,
        staggerFraction: Float = 0f,
        fallbackLoopPhase: Float = 0f,
    ): Float {
        val dur = sequenceDurationMs ?: return ((fallbackLoopPhase % 1f) + 1f) % 1f
        if (dur <= 0) return 0f
        val period = nearestHarmonicPeriodMs(dur)
        val wrappedMs = ((elapsedMs % MASTER_LOOP_MS) + MASTER_LOOP_MS) % MASTER_LOOP_MS
        val raw = (wrappedMs.toDouble() / period.toDouble()) + staggerFraction.toDouble()
        val wrapped = raw - floor(raw)
        return wrapped.toFloat().coerceIn(0f, 0.9999f)
    }
}
