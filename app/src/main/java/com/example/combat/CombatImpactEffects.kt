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
import com.example.ui.theme.MorphinGold
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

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
 * Maps an attack's [VfxKind] and critical-hit flag into tuned hit-stop freeze duration,
 * screen-shake amplitude, and impact flash intensity, respecting [VfxQualityPreset].
 */
fun resolveCombatImpactSpec(
    kind: VfxKind,
    isCrit: Boolean,
    qualityPreset: VfxQualityPreset = VfxQualityPreset.HIGH,
): CombatImpactSpec {
    val base = when (kind) {
        VfxKind.ULTIMATE -> CombatImpactSpec(
            impactDelayMs = 155L,
            hitStopDurationMs = 240L,
            shakeAmplitudeDp = 28f,
            shakeDurationMs = 560,
            impactFlashAlpha = 0.50f,
            zoomScale = 1.048f,
        )
        VfxKind.COMBO, VfxKind.ZORD_FINISHER -> CombatImpactSpec(
            impactDelayMs = 150L,
            hitStopDurationMs = 215L,
            shakeAmplitudeDp = 24f,
            shakeDurationMs = 520,
            impactFlashAlpha = 0.44f,
            zoomScale = 1.040f,
        )
        VfxKind.GRID_POWER -> CombatImpactSpec(
            impactDelayMs = 140L,
            hitStopDurationMs = 185L,
            shakeAmplitudeDp = 20f,
            shakeDurationMs = 460,
            impactFlashAlpha = 0.38f,
            zoomScale = 1.034f,
        )
        VfxKind.WEAPON_ABILITY, VfxKind.SPECIAL, VfxKind.ZORD_BEAM -> CombatImpactSpec(
            impactDelayMs = 135L,
            hitStopDurationMs = 165L,
            shakeAmplitudeDp = 18f,
            shakeDurationMs = 430,
            impactFlashAlpha = 0.36f,
            zoomScale = 1.030f,
        )
        VfxKind.MELEE, VfxKind.ZORD_PHYSICAL -> CombatImpactSpec(
            impactDelayMs = 115L,
            hitStopDurationMs = 120L,
            shakeAmplitudeDp = 12f,
            shakeDurationMs = 340,
            impactFlashAlpha = 0.26f,
            zoomScale = 1.020f,
        )
        VfxKind.ENEMY_ABILITY -> CombatImpactSpec(
            impactDelayMs = 125L,
            hitStopDurationMs = 135L,
            shakeAmplitudeDp = 14f,
            shakeDurationMs = 380,
            impactFlashAlpha = 0.30f,
            zoomScale = 1.024f,
        )
        VfxKind.PHYSICAL, VfxKind.ENEMY_STRIKE -> CombatImpactSpec(
            impactDelayMs = 105L,
            hitStopDurationMs = 85L,
            shakeAmplitudeDp = 8f,
            shakeDurationMs = 280,
            impactFlashAlpha = 0.18f,
            zoomScale = 1.014f,
        )
        VfxKind.BOSS_PHASE_SHIFT -> CombatImpactSpec(
            impactDelayMs = 120L,
            hitStopDurationMs = 150L,
            shakeAmplitudeDp = 16f,
            shakeDurationMs = 420,
            impactFlashAlpha = 0.34f,
            zoomScale = 1.028f,
        )
    }

    val scaled = if (!isCrit) {
        base
    } else {
        base.copy(
            hitStopDurationMs = (base.hitStopDurationMs * 1.3f).toLong(),
            shakeAmplitudeDp = base.shakeAmplitudeDp * 1.35f,
            shakeDurationMs = (base.shakeDurationMs * 1.15f).toInt(),
            impactFlashAlpha = (base.impactFlashAlpha + 0.12f).coerceAtMost(0.55f),
            zoomScale = (base.zoomScale + 0.012f).coerceAtMost(1.055f),
        )
    }

    return scaled.copy(
        shakeAmplitudeDp = scaled.shakeAmplitudeDp * qualityPreset.shakeAmplitudeScale,
        impactFlashAlpha = scaled.impactFlashAlpha * if (qualityPreset == VfxQualityPreset.LOW) 0.72f else 1.0f,
    )
}

/**
 * Orchestrates wind-up -> hit-stop freeze -> damped multi-axis screen shake whenever a new
 * combat ability or preview strike lands.
 */
@Composable
fun rememberCombatImpactState(
    triggerId: Long?,
    kind: VfxKind?,
    isCrit: Boolean,
    accentColor: Color,
    qualityPreset: VfxQualityPreset = VfxQualityPreset.HIGH,
): CombatImpactState {
    val density = LocalDensity.current
    val shakeProgress = remember { Animatable(1f) }
    var isHitStopped by remember { mutableStateOf(false) }
    var activeSpec by remember { mutableStateOf<CombatImpactSpec?>(null) }
    var flashAlpha by remember { mutableStateOf(0f) }

    LaunchedEffect(triggerId) {
        if (triggerId == null || kind == null) {
            isHitStopped = false
            activeSpec = null
            flashAlpha = 0f
            shakeProgress.snapTo(1f)
            return@LaunchedEffect
        }

        val spec = resolveCombatImpactSpec(kind, isCrit, qualityPreset)
        activeSpec = spec
        isHitStopped = false
        flashAlpha = 0f
        shakeProgress.snapTo(0f)

        // Short wind-up before the strike connects
        delay(spec.impactDelayMs)

        // Hit-stop freeze-frame with brief high-contrast impact flash
        isHitStopped = true
        flashAlpha = spec.impactFlashAlpha
        delay(spec.hitStopDurationMs)
        isHitStopped = false
        flashAlpha = spec.impactFlashAlpha * 0.35f

        // Violent damped screen shake release immediately after hit-stop
        shakeProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = spec.shakeDurationMs, easing = LinearEasing),
        )
        flashAlpha = 0f
    }

    val spec = activeSpec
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
 * Full-bleed impact flash & diagonal speed-glint overlay rendered briefly during hit-stop.
 */
@Composable
fun CombatHitStopFlashOverlay(
    impact: CombatImpactState,
    modifier: Modifier = Modifier,
) {
    if (impact.flashAlpha <= 0.01f && !impact.isHitStopped) return

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = impact.flashAlpha),
                    impact.flashColor.copy(alpha = impact.flashAlpha * 0.55f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.65f, size.height * 0.48f),
                radius = size.maxDimension * 0.75f,
            ),
        )
        if (impact.isHitStopped) {
            // Crisp 90s Tokusatsu impact cross-glint
            val cx = size.width * 0.68f
            val cy = size.height * 0.48f
            drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = Offset(cx - size.width * 0.35f, cy - size.height * 0.16f),
                end = Offset(cx + size.width * 0.35f, cy + size.height * 0.16f),
                strokeWidth = 6f,
            )
            drawLine(
                color = MorphinGold.copy(alpha = 0.8f),
                start = Offset(cx + size.width * 0.25f, cy - size.height * 0.22f),
                end = Offset(cx - size.width * 0.25f, cy + size.height * 0.22f),
                strokeWidth = 4f,
            )
        }
    }
}
