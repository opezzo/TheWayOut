package com.example.combat.battlefield

import androidx.compose.ui.geometry.Offset
import com.example.combat.BattleState
import com.example.combat.CombatUnit
import com.example.combat.VfxKind
import com.example.model.TacticalGridEngine
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

/**
 * Dimensional 2.5D battlefield camera state derived deterministically from stage geometry,
 * active environment, combat phase (Standard vs Colossal Zord/Megazord), and restrained combat feedback.
 */
data class BattlefieldCameraState(
    val stageWidthPx: Float,
    val stageHeightPx: Float,
    val horizonYFraction: Float,
    val vanishingPointXFraction: Float,
    val groundTopY: Float,
    val groundBottomY: Float,
    val parallaxOffsetXPx: Float,
    val parallaxOffsetYPx: Float,
    val cameraZoom: Float,
    val isColossalFraming: Boolean,
) {
    val horizonYPx: Float get() = stageHeightPx * horizonYFraction
    val vanishingPointX: Float get() = stageWidthPx * vanishingPointXFraction
    val groundPlaneHeightPx: Float get() = (groundBottomY - groundTopY).coerceAtLeast(1f)
}

/**
 * Projected stage placement for a single combatant on the dimensional ground plane.
 * Shared identically by sprite rendering, grounding shadows, hitboxes, damage popups,
 * and PixelVfxEngine anchors so visuals and VFX stay 100% locked together.
 */
data class ProjectedCombatantPlacement(
    val unitId: String,
    val isAlly: Boolean,
    val anchor: Offset,
    val footAnchor: Offset,
    val depthFactor: Float,
    val perspectiveScale: Float,
    val shadowRadiusX: Float,
    val shadowRadiusY: Float,
    val zOrder: Float,
)

/**
 * Authoritative 2.5D dimensional projection & camera math for Ranger Saga battlefields.
 * Portrait-friendly elevated 3/4 tactical camera with true depth foreshortening,
 * grounded foot planes, and monumental Zord/Megazord framing.
 */
object BattlefieldCameraAndProjection {

    /**
     * Computes the active dimensional camera state for the current frame.
     */
    fun computeCamera(
        stageWidthPx: Float,
        stageHeightPx: Float,
        environment: BattlefieldEnvironmentSpec,
        state: BattleState,
        animPhase: Float,
        vfxProgress: Float,
    ): BattlefieldCameraState {
        val safeW = stageWidthPx.coerceAtLeast(320f)
        val safeH = stageHeightPx.coerceAtLeast(240f)
        val isColossal = state.inZordPhase ||
            state.allies.any { it.isZord || it.isMegazord } ||
            state.enemies.any { it.isGiant }

        val baseHorizon = if (isColossal) {
            environment.horizonFractionColossal
        } else {
            environment.horizonFractionStandard
        }

        // Restrained turn-ownership lean + gentle ambient camera breath (never jarring in portrait)
        val turnLean = when {
            state.result != null -> 0f
            state.isPlayerTurn -> -0.012f
            else -> 0.012f
        }
        val ambientSway = sin(animPhase * 2f * PI.toFloat()) * 0.008f * environment.parallaxIntensity

        // Restrained camera zoom impulse during Ultimates, Combos, and Zord Finishers
        val vfx = state.activeVfx
        val heavyCinematic = vfx != null && when (vfx.kind) {
            VfxKind.ULTIMATE, VfxKind.COMBO, VfxKind.ZORD_FINISHER, VfxKind.BOSS_PHASE_SHIFT -> true
            else -> false
        }
        val impactPulse = if (heavyCinematic) {
            sin(vfxProgress.coerceIn(0f, 1f) * PI.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        val cameraZoom = 1.0f + impactPulse * 0.036f
        val horizonYFraction = (baseHorizon - impactPulse * 0.012f).coerceIn(0.20f, 0.36f)
        val vanishingXFrac = (0.50f + turnLean + ambientSway).coerceIn(0.45f, 0.55f)

        val horizonPx = safeH * horizonYFraction
        val groundTopY = (horizonPx + safeH * 0.025f).coerceIn(safeH * 0.22f, safeH * 0.42f)
        val groundBottomY = safeH * 0.965f

        val parallaxX = (turnLean * 0.65f + ambientSway) * safeW * 0.55f
        val parallaxY = sin(animPhase * 2f * PI.toFloat() + 0.9f) * safeH * 0.004f * environment.parallaxIntensity

        return BattlefieldCameraState(
            stageWidthPx = safeW,
            stageHeightPx = safeH,
            horizonYFraction = horizonYFraction,
            vanishingPointXFraction = vanishingXFrac,
            groundTopY = groundTopY,
            groundBottomY = groundBottomY,
            parallaxOffsetXPx = parallaxX,
            parallaxOffsetYPx = parallaxY,
            cameraZoom = cameraZoom,
            isColossalFraming = isColossal,
        )
    }

    /**
     * Computes responsive base sprite scale for standard Ranger/Enemy battles.
     */
    fun computeBaseSpriteScale(
        stageWidthPx: Float,
        stageHeightPx: Float,
        isCrowdedGrid: Boolean,
    ): Float {
        val gridFitScale = min(stageWidthPx / 345f, stageHeightPx / 255f)
            .coerceIn(1.24f, 2.70f)
        return if (isCrowdedGrid) {
            gridFitScale
        } else {
            (gridFitScale * 1.14f).coerceAtMost((stageHeightPx / 228f).coerceAtLeast(1.42f))
        }
    }

    /**
     * Computes responsive colossal sprite scale for Zords, Megazords, and Giant Kaiju.
     */
    fun computeColossalSpriteScale(
        stageWidthPx: Float,
        stageHeightPx: Float,
        isMultiZordGrid: Boolean,
    ): Float {
        val baseColossal = min(stageWidthPx / 258f, stageHeightPx / 206f)
            .coerceIn(1.62f, 3.18f)
        return if (isMultiZordGrid) {
            (baseColossal * 0.78f).coerceIn(1.26f, 2.46f)
        } else {
            baseColossal
        }
    }

    /**
     * Maps a 3x2 tactical grid slot to its projected perspective anchor and depth foreshortening.
     * Lane 0 = far/back row (higher on ground plane, slightly pulled toward vanishing point, 0.89x scale)
     * Lane 1 = center tactical lane (1.00x scale)
     * Lane 2 = near/foreground lane (lower on ground plane, wider spread, 1.11x scale)
     */
    fun projectTacticalSlot(
        slot: Int,
        isAllySide: Boolean,
        camera: BattlefieldCameraState,
        baseSpriteScale: Float,
    ): SlotProjection {
        val safeSlot = slot.coerceIn(0, TacticalGridEngine.TOTAL_SLOTS - 1)
        val isFront = TacticalGridEngine.isFrontSlot(safeSlot)
        val lane = TacticalGridEngine.laneRow(safeSlot)

        val depthFactor = when (lane) {
            0 -> 0.16f
            1 -> 0.56f
            else -> 0.94f
        }
        val perspectiveScale = when (lane) {
            0 -> 0.89f
            1 -> 1.00f
            else -> 1.11f
        }
        val yFrac = when (lane) {
            0 -> 0.42f
            1 -> 0.63f
            else -> 0.835f
        }
        // True perspective horizontal spread: narrower near the horizon, wider near the camera
        val perspectiveSpread = 0.89f + depthFactor * 0.17f
        val baseOffsetFromCenter = if (isFront) 0.155f else 0.355f
        val laneStagger = when (lane) {
            0 -> -0.014f
            1 -> 0.008f
            else -> 0.020f
        }
        val signedSide = if (isAllySide) -1f else 1f
        val xFrac = (0.50f + signedSide * (baseOffsetFromCenter * perspectiveSpread - laneStagger))
            .coerceIn(0.11f, 0.89f)

        val anchor = Offset(camera.stageWidthPx * xFrac, camera.stageHeightPx * yFrac)
        val footY = (anchor.y + 34f * baseSpriteScale * perspectiveScale)
            .coerceAtMost(camera.groundBottomY)
        return SlotProjection(
            anchor = anchor,
            footAnchor = Offset(anchor.x, footY),
            depthFactor = depthFactor,
            perspectiveScale = perspectiveScale,
        )
    }

    /**
     * Projects every combatant on one side (allies or enemies) onto the dimensional battlefield plane,
     * applying perspective depth scaling, grounded foot offsets, and colossal/Megazord framing.
     */
    fun projectUnits(
        units: List<CombatUnit>,
        isAllySide: Boolean,
        state: BattleState,
        camera: BattlefieldCameraState,
        baseSpriteScale: Float,
        colossalSpriteScale: Float,
    ): List<ProjectedCombatantPlacement> {
        val w = camera.stageWidthPx
        val h = camera.stageHeightPx
        return units.mapIndexed { idx, unit ->
            val unitIsColossal = state.inZordPhase || unit.isZord || unit.isMegazord || unit.isGiant
            if (unitIsColossal) {
                if (units.size <= 1) {
                    val xFrac = if (isAllySide) 0.255f else 0.745f
                    val yFrac = if (isAllySide) 0.655f else 0.635f
                    val anchor = Offset(w * xFrac, h * yFrac)
                    val pScale = if (unit.isMegazord || unit.isGiant) 1.04f else 0.98f
                    val footY = (anchor.y + 39f * colossalSpriteScale).coerceAtMost(camera.groundBottomY)
                    ProjectedCombatantPlacement(
                        unitId = unit.id,
                        isAlly = isAllySide,
                        anchor = anchor,
                        footAnchor = Offset(anchor.x, footY),
                        depthFactor = 0.68f,
                        perspectiveScale = pScale,
                        shadowRadiusX = (w * 0.145f).coerceIn(38f, 92f),
                        shadowRadiusY = (h * 0.044f).coerceIn(12f, 28f),
                        zOrder = anchor.y,
                    )
                } else {
                    val slot = (if (unit.gridSlot in 0..2) unit.gridSlot else idx).coerceIn(0, 2)
                    val (xFrac, yFrac, depth, pScale) = when (slot) {
                        0 -> Quad(if (isAllySide) 0.31f else 0.69f, 0.63f, 0.58f, 1.02f)
                        1 -> Quad(if (isAllySide) 0.165f else 0.835f, 0.455f, 0.22f, 0.90f)
                        else -> Quad(if (isAllySide) 0.175f else 0.825f, 0.815f, 0.92f, 1.10f)
                    }
                    val anchor = Offset(w * xFrac, h * yFrac)
                    val footY = (anchor.y + 36f * colossalSpriteScale * pScale).coerceAtMost(camera.groundBottomY)
                    ProjectedCombatantPlacement(
                        unitId = unit.id,
                        isAlly = isAllySide,
                        anchor = anchor,
                        footAnchor = Offset(anchor.x, footY),
                        depthFactor = depth,
                        perspectiveScale = pScale,
                        shadowRadiusX = (w * 0.105f * pScale).coerceIn(28f, 68f),
                        shadowRadiusY = (h * 0.034f * pScale).coerceIn(9f, 22f),
                        zOrder = anchor.y,
                    )
                }
            } else {
                val slotProj = projectTacticalSlot(
                    slot = unit.gridSlot.coerceIn(0, 5),
                    isAllySide = isAllySide,
                    camera = camera,
                    baseSpriteScale = baseSpriteScale,
                )
                val tierShadowBoost = when (unit.enemyVisualTier) {
                    com.example.model.EnemyVisualTier.BOSS -> 1.24f
                    com.example.model.EnemyVisualTier.MAJOR_ELITE -> 1.14f
                    com.example.model.EnemyVisualTier.LESSER_ELITE -> 1.06f
                    com.example.model.EnemyVisualTier.STANDARD -> 1.0f
                }
                ProjectedCombatantPlacement(
                    unitId = unit.id,
                    isAlly = isAllySide,
                    anchor = slotProj.anchor,
                    footAnchor = slotProj.footAnchor,
                    depthFactor = slotProj.depthFactor,
                    perspectiveScale = slotProj.perspectiveScale,
                    shadowRadiusX = (w * 0.072f * slotProj.perspectiveScale * tierShadowBoost).coerceIn(20f, 52f),
                    shadowRadiusY = (h * 0.025f * slotProj.perspectiveScale * tierShadowBoost).coerceIn(7f, 18f),
                    zOrder = slotProj.anchor.y,
                )
            }
        }
    }

    /**
     * Projects Grid Dungeon interactive environmental objects cleanly onto the dimensional stage.
     */
    fun projectEnvObjectAnchor(
        slotPosition: String,
        camera: BattlefieldCameraState,
    ): Offset {
        val w = camera.stageWidthPx
        val h = camera.stageHeightPx
        return when (slotPosition.uppercase()) {
            "OVERHEAD_RIGHT" -> Offset(w * 0.74f, h * 0.30f)
            "OVERHEAD_LEFT" -> Offset(w * 0.28f, h * 0.30f)
            "WALL_MID" -> Offset(w * 0.54f, h * 0.48f)
            "FLOOR_SWITCH" -> Offset(w * 0.50f, h * 0.76f)
            "THRONE_CONDUIT" -> Offset(w * 0.53f, h * 0.59f)
            else -> Offset(w * 0.52f, h * 0.51f)
        }
    }

    data class SlotProjection(
        val anchor: Offset,
        val footAnchor: Offset,
        val depthFactor: Float,
        val perspectiveScale: Float,
    )

    private data class Quad(
        val xFrac: Float,
        val yFrac: Float,
        val depth: Float,
        val scale: Float,
    )
}
