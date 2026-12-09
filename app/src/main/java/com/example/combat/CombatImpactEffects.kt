package com.example.combat

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.combat.vfx.VfxQualityPreset
import com.example.ui.theme.MorphinGold
import kotlinx.coroutines.delay
import kotlin.math.cos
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

