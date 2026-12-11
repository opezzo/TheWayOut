package com.example.combat

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.combat.battlefield.BattlefieldCameraState
import com.example.combat.vfx.CombatVfxEvent
import com.example.ui.hd2d.anim.HdEnemyAnimState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class Prompt4UnitAnimOverride(
    val unitId: String,
    val animState: HdEnemyAnimState,
    val expiresAtMs: Long,
) {
    fun isActiveAt(nowMs: Long): Boolean = nowMs < expiresAtMs
}

data class Prompt4StageVisualCue(
    val hook: Prompt3CombatAnimHook,
    val actorId: String,
    val targetId: String? = null,
    val accentColor: Color,
    val startedAtMs: Long,
    val expiresAtMs: Long,
) {
    fun isActiveAt(nowMs: Long): Boolean = nowMs < expiresAtMs

    fun progressAt(nowMs: Long): Float {
        val span = (expiresAtMs - startedAtMs).coerceAtLeast(1L)
        return ((nowMs - startedAtMs).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }
}

data class Prompt4ResolvedHookBundle(
    val vfxEvents: List<CombatVfxEvent> = emptyList(),
    val animOverride: Prompt4UnitAnimOverride? = null,
    val stageCue: Prompt4StageVisualCue? = null,
    val triggersMondoEarSparks: Boolean = false,
    val mondoUnitId: String? = null,
)

class Prompt4EventPlaybackTracker {
    private var seenCount: Int = 0

    fun drainUnseenEvents(events: List<Prompt3AnimEventRecord>): List<Prompt3AnimEventRecord> {
        if (events.size < seenCount) {
            seenCount = 0
        }
        if (events.size <= seenCount) return emptyList()
        val slice = events.subList(seenCount, events.size)
        seenCount = events.size
        return slice
    }
}

object MachineMoonBasePrompt4VfxBridge {
    fun resolveHook(
        rec: Prompt3AnimEventRecord,
        state: BattleState,
        nowMs: Long,
    ): Prompt4ResolvedHookBundle {
        val accent = when (rec.hook) {
            Prompt3CombatAnimHook.BOSS_INVULNERABLE_BLOCK -> Color(0xFF38BDF8)
            Prompt3CombatAnimHook.BOSS_MECHANIC_SUCCESS,
            Prompt3CombatAnimHook.BOSS_DAMAGE_PHASE_OPEN -> Color(0xFF22C55E)
            Prompt3CombatAnimHook.BOSS_MECHANIC_FAILURE,
            Prompt3CombatAnimHook.BOSS_ORBUS_ENLARGE -> Color(0xFFEF4444)
            Prompt3CombatAnimHook.BOSS_PHASE_TRANSITION -> Color(0xFFFACC15)
            Prompt3CombatAnimHook.BOSS_DEFEAT -> Color(0xFFFDE047)
            else -> Color(0xFF38BDF8)
        }
        val overrideState = when (rec.hook) {
            Prompt3CombatAnimHook.BOSS_INVULNERABLE_BLOCK -> HdEnemyAnimState.GUARD_SHIELD
            Prompt3CombatAnimHook.BOSS_MECHANIC_SUCCESS,
            Prompt3CombatAnimHook.BOSS_DAMAGE_PHASE_OPEN -> HdEnemyAnimState.VULNERABLE_EXPOSED
            Prompt3CombatAnimHook.BOSS_PHASE_TRANSITION,
            Prompt3CombatAnimHook.BOSS_ORBUS_ENLARGE -> HdEnemyAnimState.PHASE_TRANSITION
            Prompt3CombatAnimHook.BOSS_DEFEAT -> HdEnemyAnimState.DEFEAT
            else -> null
        }
        val triggersSparks = rec.hook == Prompt3CombatAnimHook.BOSS_MECHANIC_SUCCESS &&
            rec.actorId.contains("mondo", ignoreCase = true)
        val animOverride = overrideState?.let { st ->
            Prompt4UnitAnimOverride(
                unitId = rec.actorId,
                animState = st,
                expiresAtMs = nowMs + 1_100L,
            )
        }
        val stageCue = Prompt4StageVisualCue(
            hook = rec.hook,
            actorId = rec.actorId,
            targetId = rec.targetId,
            accentColor = accent,
            startedAtMs = nowMs,
            expiresAtMs = nowMs + 950L,
        )
        return Prompt4ResolvedHookBundle(
            vfxEvents = emptyList(),
            animOverride = animOverride,
            stageCue = stageCue,
            triggersMondoEarSparks = triggersSparks,
            mondoUnitId = if (triggersSparks) rec.actorId else null,
        )
    }
}

object MachineMoonBaseStageVisualOverlay {
    fun DrawScope.drawRoomAmbientMoodOverlay(
        state: BattleState,
        camera: BattlefieldCameraState,
        idlePulse: Float,
    ) {
        if (state.dungeonRoomId.isBlank() && state.dungeonFloorNumber !in 1..6) return
        val pulseAlpha = if (state.isPedestalActivatedRoom) {
            0.14f + 0.05f * sin(idlePulse * 2f * PI.toFloat())
        } else {
            0.04f + 0.02f * sin(idlePulse * 2f * PI.toFloat())
        }
        val topTint = if (state.isPedestalActivatedRoom) {
            Color(0xFFFDE047)
        } else {
            when (state.dungeonFloorNumber) {
                1 -> Color(0xFFF97316)
                2 -> Color(0xFFFACC15)
                3 -> Color(0xFF3B82F6)
                4 -> Color(0xFF22C55E)
                5 -> Color(0xFFEF4444)
                6 -> Color(0xFFD97706)
                else -> Color(0xFFFACC15)
            }
        }
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    topTint.copy(alpha = pulseAlpha),
                    Color.Transparent,
                    Color(0xFF05070C).copy(alpha = 0.16f),
                ),
            ),
            size = size,
        )
    }

    fun DrawScope.drawRoomCombatHazardLayer(
        state: BattleState,
        camera: BattlefieldCameraState,
        idlePulse: Float,
        stageClockSec: Float,
    ) {
        if (state.dungeonRoomId.isBlank() && state.dungeonFloorNumber !in 1..6) return
        val hazard = state.roomCombatHazard ?: return
        val accent = hazard.linkedZeoMechanic?.accentColor ?: Color(0xFF38BDF8)

        when (hazard.state) {
            CombatHazardState.INACTIVE,
            CombatHazardState.DISABLED_WEEKLY,
            -> {
                // Dormant / disabled machinery stays completely quiet and unlit (no false hazard glow!)
            }
            CombatHazardState.WARNING -> {
                val warnPulse = 0.28f + 0.25f * sin(stageClockSec * 7f)
                val deckY = camera.horizonYPx + camera.groundPlaneHeightPx * 0.22f
                drawLine(
                    color = accent.copy(alpha = warnPulse),
                    start = Offset(size.width * 0.08f, deckY),
                    end = Offset(size.width * 0.92f, deckY),
                    strokeWidth = 2.4f,
                )
            }
            CombatHazardState.ACTIVE,
            CombatHazardState.OVERLOADED,
            -> {
                val intensity = if (hazard.state == CombatHazardState.OVERLOADED) 1.0f else 0.72f
                val pulse = 0.55f + 0.45f * cos(stageClockSec * 8.5f)
                val bandY = camera.horizonYPx + camera.groundPlaneHeightPx * 0.18f
                drawLine(
                    color = accent.copy(alpha = 0.65f * intensity * pulse),
                    start = Offset(size.width * 0.06f, bandY),
                    end = Offset(size.width * 0.94f, bandY),
                    strokeWidth = if (hazard.state == CombatHazardState.OVERLOADED) 4.2f else 2.8f,
                )
                // Directional steam / electrical / optical discharge particles along hazard lane
                val count = if (hazard.state == CombatHazardState.OVERLOADED) 6 else 4
                for (i in 0 until count) {
                    val t = (stageClockSec * 0.9f + i / count.toFloat()) % 1f
                    val px = size.width * (0.12f + 0.76f * ((i + 0.5f) / count.toFloat()))
                    val py = bandY - t * 28f
                    drawCircle(
                        color = accent.copy(alpha = (1f - t) * 0.55f * intensity),
                        radius = 3.5f + t * 5f,
                        center = Offset(px, py),
                    )
                }
            }
        }
    }

    fun DrawScope.drawBossInvulnerabilityAndEnlargementField(
        state: BattleState,
        unit: CombatUnit,
        pos: Offset,
        baseSpriteScale: Float,
        idlePulse: Float,
    ) {
        val isMachineBossInvuln = state.machineBossState?.isBossInvulnerable == true && unit.isBossInvulnerable
        if (!unit.isAlive || (unit.barrierShieldHp <= 0 && !isMachineBossInvuln)) return
        val radius = 58f * baseSpriteScale * (1f + 0.05f * sin(idlePulse * 2f * PI.toFloat()))
        val shieldColor = if (isMachineBossInvuln) {
            state.machineBossState?.nextRequiredCondition?.zeoMechanic?.accentColor ?: Color(0xFFFACC15)
        } else {
            Color(0xFF38BDF8)
        }
        drawCircle(
            color = shieldColor.copy(alpha = 0.34f),
            radius = radius,
            center = Offset(pos.x, pos.y - radius * 0.55f),
            style = Stroke(width = 3.2f),
        )
    }

    fun DrawScope.drawActivePrompt4StageCues(
        cues: List<Prompt4StageVisualCue>,
        nowMs: Long,
        baseSpriteScale: Float,
        resolveAnchor: (String) -> Offset?,
    ) {
        cues.forEach { cue ->
            if (!cue.isActiveAt(nowMs)) return@forEach
            val anchor = resolveAnchor(cue.targetId ?: cue.actorId) ?: Offset(size.width * 0.5f, size.height * 0.58f)
            val p = cue.progressAt(nowMs)
            val radius = (28f + 78f * p) * baseSpriteScale
            val alpha = (1f - p).coerceIn(0f, 1f) * 0.65f
            drawCircle(
                color = cue.accentColor.copy(alpha = alpha),
                radius = radius,
                center = anchor,
                style = Stroke(width = 3.5f * (1f - p * 0.5f)),
            )
        }
    }
}
