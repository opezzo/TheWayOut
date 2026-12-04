package com.example.combat

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.combat.vfx.VfxQualityPreset
import com.example.combat.vfx.pixel.PixelHitStopFlashRenderer
import com.example.combat.vfx.pixel.PixelVfxBuffer
import com.example.ui.theme.MorphinGold
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sin

/**
 * Authoritative combat animation and turn pacing curve for Ranger Saga.
 * - `1x` delivers deliberate, cinematic fighting-game beats (wind-up -> cast/travel -> hit-stop -> impact -> recovery).
 * - `2x` (`1.85x` rate) and `3x` (`2.75x` rate) preserve the exact same choreography proportionally
 *   without cutting off casting circles, beams, or impact frames.
 */
object CombatPacing {
    fun speedRate(speedMultiplier: Int): Float = when (speedMultiplier.coerceIn(1, 3)) {
        1 -> 1.00f
        2 -> 1.85f
        else -> 2.75f
    }

    fun baseVfxDurationMs(kind: VfxKind): Long = when (kind) {
        VfxKind.ULTIMATE -> 1820L
        VfxKind.COMBO, VfxKind.ZORD_FINISHER -> 1740L
        VfxKind.MODE_CHANGE -> 1560L
        VfxKind.GRID_POWER, VfxKind.SPECIAL, VfxKind.WEAPON_ABILITY,
        VfxKind.ZORD_BEAM, VfxKind.BOSS_PHASE_SHIFT,
        -> 1380L
        VfxKind.ZORD_PHYSICAL, VfxKind.MELEE, VfxKind.ENEMY_ABILITY -> 1160L
        VfxKind.PHYSICAL, VfxKind.ENEMY_STRIKE -> 1020L
    }

    fun scaledVfxDurationMs(kind: VfxKind, speedMultiplier: Int): Long =
        scaleDurationMs(baseVfxDurationMs(kind), speedMultiplier, minMs = 260L)

    fun scaleDurationMs(baseMs: Long, speedMultiplier: Int, minMs: Long = 180L): Long {
        val rate = speedRate(speedMultiplier)
        return (baseMs / rate).roundToLong().coerceAtLeast(minMs)
    }

    fun scaleDelayMs(baseMs: Long, speedMultiplier: Int, minMs: Long = 110L): Long {
        val rate = speedRate(speedMultiplier)
        return (baseMs / rate).roundToLong().coerceAtLeast(minMs)
    }

    fun autoBattlePauseMs(speedMultiplier: Int): Long =
        scaleDelayMs(baseMs = 620L, speedMultiplier = speedMultiplier, minMs = 200L)

    fun isRangedOrSpellKind(kind: VfxKind): Boolean = when (kind) {
        VfxKind.SPECIAL,
        VfxKind.GRID_POWER,
        VfxKind.WEAPON_ABILITY,
        VfxKind.ZORD_BEAM,
        VfxKind.ZORD_FINISHER,
        VfxKind.COMBO,
        VfxKind.ULTIMATE,
        VfxKind.ENEMY_ABILITY,
        -> true
        else -> false
    }
}

data class CombatImpactSpec(
    val impactDelayMs: Long,
    val hitStopDurationMs: Long,
    val shakeAmplitudeDp: Float,
    val shakeDurationMs: Int,
    val impactFlashAlpha: Float,
    val zoomScale: Float,
)

data class CombatImpactState(
    val isHitStopped: Boolean = false,
    val shakeX: Float = 0f,
    val shakeY: Float = 0f,
    val impactScale: Float = 1f,
    val flashAlpha: Float = 0f,
    val flashColor: Color = MorphinGold,
)

/**
 * Maps an attack's [VfxKind], critical-hit flag, and [speedMultiplier] into tuned hit-stop freeze
 * duration, screen-shake amplitude, and impact flash intensity aligned with [CombatPacing].
 */
fun resolveCombatImpactSpec(
    kind: VfxKind,
    isCrit: Boolean,
    qualityPreset: VfxQualityPreset = VfxQualityPreset.HIGH,
    speedMultiplier: Int = 1,
): CombatImpactSpec {
    val base = when (kind) {
        VfxKind.ULTIMATE -> CombatImpactSpec(
            impactDelayMs = 460L,
            hitStopDurationMs = 220L,
            shakeAmplitudeDp = 26f,
            shakeDurationMs = 540,
            impactFlashAlpha = 0.48f,
            zoomScale = 1.046f,
        )
        VfxKind.COMBO, VfxKind.ZORD_FINISHER, VfxKind.MODE_CHANGE -> CombatImpactSpec(
            impactDelayMs = 420L,
            hitStopDurationMs = 195L,
            shakeAmplitudeDp = 22f,
            shakeDurationMs = 500,
            impactFlashAlpha = 0.42f,
            zoomScale = 1.038f,
        )
        VfxKind.GRID_POWER -> CombatImpactSpec(
            impactDelayMs = 370L,
            hitStopDurationMs = 170L,
            shakeAmplitudeDp = 18f,
            shakeDurationMs = 440,
            impactFlashAlpha = 0.36f,
            zoomScale = 1.032f,
        )
        VfxKind.WEAPON_ABILITY, VfxKind.SPECIAL, VfxKind.ZORD_BEAM -> CombatImpactSpec(
            impactDelayMs = 360L,
            hitStopDurationMs = 155L,
            shakeAmplitudeDp = 16f,
            shakeDurationMs = 420,
            impactFlashAlpha = 0.34f,
            zoomScale = 1.028f,
        )
        VfxKind.MELEE, VfxKind.ZORD_PHYSICAL -> CombatImpactSpec(
            impactDelayMs = 265L,
            hitStopDurationMs = 125L,
            shakeAmplitudeDp = 12f,
            shakeDurationMs = 340,
            impactFlashAlpha = 0.26f,
            zoomScale = 1.020f,
        )
        VfxKind.ENEMY_ABILITY -> CombatImpactSpec(
            impactDelayMs = 310L,
            hitStopDurationMs = 135L,
            shakeAmplitudeDp = 14f,
            shakeDurationMs = 380,
            impactFlashAlpha = 0.30f,
            zoomScale = 1.024f,
        )
        VfxKind.PHYSICAL, VfxKind.ENEMY_STRIKE -> CombatImpactSpec(
            impactDelayMs = 235L,
            hitStopDurationMs = 95L,
            shakeAmplitudeDp = 8f,
            shakeDurationMs = 290,
            impactFlashAlpha = 0.18f,
            zoomScale = 1.014f,
        )
        VfxKind.BOSS_PHASE_SHIFT -> CombatImpactSpec(
            impactDelayMs = 320L,
            hitStopDurationMs = 150L,
            shakeAmplitudeDp = 16f,
            shakeDurationMs = 420,
            impactFlashAlpha = 0.34f,
            zoomScale = 1.028f,
        )
    }

    val critScaled = if (!isCrit) {
        base
    } else {
        base.copy(
            hitStopDurationMs = (base.hitStopDurationMs * 1.25f).toLong(),
            shakeAmplitudeDp = base.shakeAmplitudeDp * 1.30f,
            shakeDurationMs = (base.shakeDurationMs * 1.12f).toInt(),
            impactFlashAlpha = (base.impactFlashAlpha + 0.10f).coerceAtMost(0.52f),
            zoomScale = (base.zoomScale + 0.010f).coerceAtMost(1.052f),
        )
    }

    return critScaled.copy(
        impactDelayMs = CombatPacing.scaleDurationMs(critScaled.impactDelayMs, speedMultiplier, minMs = 75L),
        hitStopDurationMs = CombatPacing.scaleDurationMs(critScaled.hitStopDurationMs, speedMultiplier, minMs = 45L),
        shakeDurationMs = CombatPacing.scaleDurationMs(critScaled.shakeDurationMs.toLong(), speedMultiplier, minMs = 110L).toInt(),
        shakeAmplitudeDp = critScaled.shakeAmplitudeDp * qualityPreset.shakeAmplitudeScale,
        impactFlashAlpha = critScaled.impactFlashAlpha * if (qualityPreset == VfxQualityPreset.LOW) 0.72f else 1.0f,
    )
}

/**
 * Orchestrates wind-up -> hit-stop freeze -> damped multi-axis screen shake whenever a new
 * combat ability or preview strike lands, cleanly synchronized with [speedMultiplier] (1x/2x/3x).
 */
@Composable
fun rememberCombatImpactState(
    triggerId: Long?,
    kind: VfxKind?,
    isCrit: Boolean,
    accentColor: Color,
    qualityPreset: VfxQualityPreset = VfxQualityPreset.HIGH,
    screenShakeEnabled: Boolean = true,
    speedMultiplier: Int = 1,
): CombatImpactState {
    val density = LocalDensity.current
    val shakeProgress = remember { Animatable(1f) }
    var isHitStopped by remember { mutableStateOf(false) }
    var activeSpec by remember { mutableStateOf<CombatImpactSpec?>(null) }
    var flashAlpha by remember { mutableStateOf(0f) }

    LaunchedEffect(triggerId, speedMultiplier) {
        if (triggerId == null || kind == null) {
            isHitStopped = false
            activeSpec = null
            flashAlpha = 0f
            shakeProgress.snapTo(1f)
            return@LaunchedEffect
        }

        val spec = resolveCombatImpactSpec(kind, isCrit, qualityPreset, speedMultiplier)
        activeSpec = spec
        isHitStopped = false
        flashAlpha = 0f
        shakeProgress.snapTo(0f)

        // Deliberate wind-up / cast / travel before the strike connects
        delay(spec.impactDelayMs)

        // Hit-stop freeze-frame with crisp high-contrast impact flash
        isHitStopped = true
        flashAlpha = spec.impactFlashAlpha
        delay(spec.hitStopDurationMs)
        isHitStopped = false
        flashAlpha = spec.impactFlashAlpha * 0.35f

        // Damped screen shake release immediately after hit-stop
        shakeProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = spec.shakeDurationMs, easing = LinearEasing),
        )
        flashAlpha = 0f
    }

    val rawSpec = activeSpec
    val spec = remember(rawSpec, screenShakeEnabled) {
        if (rawSpec != null && !screenShakeEnabled) rawSpec.copy(shakeAmplitudeDp = 0f) else rawSpec
    }
    val p = shakeProgress.value
    val maxPx = if (spec != null) with(density) { spec.shakeAmplitudeDp.dp.toPx() } else 0f

    return if (spec == null || (!isHitStopped && p >= 0.99f)) {
        CombatImpactState()
    } else if (isHitStopped) {
        // Hold crisp micro-offset + impact punch zoom during freeze frame
        CombatImpactState(
            isHitStopped = true,
            shakeX = maxPx * 0.22f,
            shakeY = -maxPx * 0.14f,
            impactScale = spec.zoomScale,
            flashAlpha = flashAlpha,
            flashColor = accentColor,
        )
    } else {
        val damping = (1f - p) * (1f - p)
        val shakeX = sin(p * 44f) * maxPx * damping
        val shakeY = cos(p * 35f) * maxPx * 0.65f * damping
        val scale = 1f + (spec.zoomScale - 1f) * damping
        CombatImpactState(
            isHitStopped = false,
            shakeX = shakeX,
            shakeY = shakeY,
            impactScale = scale,
            flashAlpha = flashAlpha * damping,
            flashColor = accentColor,
        )
    }
}

/**
 * Controlled HD Pixel Art with Cinematic Lighting hit-stop impact flash & stepped starburst glint.
 * Uses the bundled `vfx_sheet_crit_impact` sprite sheet (`FilterQuality.None`) + `#05070C`-outlined
 * pixel-snapped glint arms + localized radial bloom sized dynamically to the combat stage safe area
 * so character silhouettes and HUD bars stay crisp and readable.
 */
@Composable
fun CombatHitStopFlashOverlay(
    impact: CombatImpactState,
    modifier: Modifier = Modifier,
) {
    if (impact.flashAlpha <= 0.01f && !impact.isHitStopped) return
    val context = androidx.compose.ui.platform.LocalContext.current
    val critSheet = remember(context) {
        com.example.combat.vfx.VfxSpriteSheetStore.resolve(context, "vfx_sheet_crit_impact")
    }
    val glintBuffer = remember { PixelVfxBuffer(160, 90) }

    Canvas(modifier = modifier.fillMaxSize()) {
        val cx = size.width * 0.66f
        val cy = size.height * 0.50f
        val safeSpan = kotlin.math.min(size.width, size.height)
        val px = (safeSpan / 110f).coerceIn(2.2f, 5.0f)
        val bloomRadius = (safeSpan * 0.42f).coerceAtLeast(48f)
        val cappedFlash = impact.flashAlpha.coerceIn(0f, 0.42f)

        // 1. Controlled localized impact bloom (never washes out HUD or silhouettes)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = cappedFlash),
                    impact.flashColor.copy(alpha = cappedFlash * 0.52f),
                    Color.Transparent,
                ),
                center = Offset(cx, cy),
                radius = bloomRadius,
            ),
            radius = bloomRadius,
            center = Offset(cx, cy),
        )

        if (impact.isHitStopped) {
            // 2. Bundled HD pixel-art impact sheet peak frame (nearest-neighbor crispness)
            if (critSheet != null) {
                val cols = 3
                val rows = 3
                val srcW = (critSheet.width / cols).coerceAtLeast(1)
                val srcH = (critSheet.height / rows).coerceAtLeast(1)
                val dstSize = (safeSpan * 0.40f).toInt().coerceIn(72, 240)
                val dstLeft = (cx - dstSize * 0.5f).toInt().coerceIn(8, (size.width - dstSize - 8).toInt().coerceAtLeast(8))
                val dstTop = (cy - dstSize * 0.5f).toInt().coerceIn(34, (size.height - dstSize - 16).toInt().coerceAtLeast(34))
                drawImage(
                    image = critSheet,
                    srcOffset = androidx.compose.ui.unit.IntOffset(srcW, srcH), // Peak impact frame (cell 4)
                    srcSize = androidx.compose.ui.unit.IntSize(srcW, srcH),
                    dstOffset = androidx.compose.ui.unit.IntOffset(dstLeft, dstTop),
                    dstSize = androidx.compose.ui.unit.IntSize(dstSize, dstSize),
                    alpha = 0.88f,
                    filterQuality = androidx.compose.ui.graphics.FilterQuality.None,
                )
            }

            // 3. Crisp #05070C ink-accented pixel-snapped cross-glint via PixelVfxEngine buffer
            var renderedGlintViaBuffer = false
            try {
                val targetW = (size.width / 2f).roundToInt().coerceIn(80, 320)
                val targetH = (size.height / 2f).roundToInt().coerceIn(64, 240)
                if (glintBuffer.width != targetW || glintBuffer.height != targetH) {
                    glintBuffer.resize(targetW, targetH)
                }
                val flashArgb = android.graphics.Color.argb(
                    (impact.flashColor.alpha * 255).toInt(),
                    (impact.flashColor.red * 255).toInt(),
                    (impact.flashColor.green * 255).toInt(),
                    (impact.flashColor.blue * 255).toInt(),
                )
                val scaleX = targetW.toFloat() / size.width.coerceAtLeast(1f)
                val scaleY = targetH.toFloat() / size.height.coerceAtLeast(1f)
                PixelHitStopFlashRenderer.renderCrossGlint(
                    buffer = glintBuffer,
                    cx = cx * scaleX,
                    cy = cy * scaleY,
                    safeSpan = kotlin.math.min(targetW, targetH).toFloat(),
                    flashColorArgb = flashArgb,
                )
                val glintBitmap = glintBuffer.updateBitmap()
                drawImage(
                    image = glintBitmap,
                    dstOffset = androidx.compose.ui.unit.IntOffset.Zero,
                    dstSize = androidx.compose.ui.unit.IntSize(
                        size.width.roundToInt().coerceAtLeast(1),
                        size.height.roundToInt().coerceAtLeast(1),
                    ),
                    filterQuality = androidx.compose.ui.graphics.FilterQuality.None,
                )
                renderedGlintViaBuffer = true
            } catch (_: Exception) {
                renderedGlintViaBuffer = false
            }

            if (!renderedGlintViaBuffer) {
                val armHalf = (safeSpan * 0.16f).coerceIn(28f, 110f)
                val steps = 10
                for (s in -steps..steps) {
                    val frac = s.toFloat() / steps
                    val taper = (1f - kotlin.math.abs(frac) * 0.72f).coerceIn(0.35f, 1.15f)
                    val hx = kotlin.math.floor((cx + frac * armHalf) / px) * px
                    val hy = kotlin.math.floor((cy + frac * armHalf * 0.34f) / px) * px
                    drawRect(
                        color = com.example.combat.vfx.VfxPaletteTokens.InkOutline.copy(alpha = 0.80f),
                        topLeft = Offset(hx - px * 0.5f, hy - px * 0.5f),
                        size = androidx.compose.ui.geometry.Size(px * (2.2f * taper), px * (2.2f * taper)),
                    )
                    drawRect(
                        color = if (kotlin.math.abs(s) <= 3) Color.White.copy(alpha = 0.94f) else MorphinGold.copy(alpha = 0.88f),
                        topLeft = Offset(hx, hy),
                        size = androidx.compose.ui.geometry.Size(px * (1.3f * taper), px * (1.3f * taper)),
                    )
                }
            }
        }
    }
}
