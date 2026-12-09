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
 * Straight-on fighting-game camera state derived deterministically from stage geometry,
 * active environment, combat phase (Standard vs Colossal Zord/Megazord), and restrained combat feedback.
 *
 * Eye-level horizon (~0.55..0.59 standard, ~0.49..0.53 colossal) frames crisp 2D HD pixel-art
 * combatants standing upright on a shallow dimensional fighting plane in front of open scenic
 * midground and background environments.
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
 * Projected stage placement for a single combatant on the straight-on fighting plane.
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
 * Authoritative straight-on fighting-game projection & camera math for Ranger Saga battlefields.
 * Replaces the elevated 3/4 tilted-grid look with an eye-level side-view fighting plane while
 * preserving the full 6v6 tactical grid (all 12 positions), crisp flat 2D HD pixel-art sprites,
 * accurate depth ordering, grounded shadows, and monumental Zord/Megazord framing.
 */
object BattlefieldCameraAndProjection {

    /**
     * Global 15% zoom-out factor applied across all Battle UI screens (Ranger, Zord, and Multi-Zord)
     * and the Grid Dungeon exploration room stage to reveal more of the battlefield and formations.
     */
    const val BATTLEFIELD_ZOOM_OUT_FACTOR: Float = 0.85f

    /**
     * Computes the active straight-on fighting-game camera state for the current frame.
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

        // Restrained turn-ownership horizontal camera lean + subtle parallax breathing
        val turnLean = when {
            state.result != null -> 0f
            state.isPlayerTurn -> -0.014f
            else -> 0.014f
        }
        val ambientSway = sin(animPhase * 2f * PI.toFloat()) * 0.007f * environment.parallaxIntensity

        // Restrained fighting-game camera punch during Ultimates, Combos, and Zord Finishers
        val vfx = state.activeVfx
        val heavyCinematic = vfx != null && when (vfx.kind) {
            VfxKind.ULTIMATE, VfxKind.COMBO, VfxKind.ZORD_FINISHER, VfxKind.BOSS_PHASE_SHIFT,
            VfxKind.MODE_CHANGE, VfxKind.GRID_POWER, VfxKind.SPECIAL,
            -> true
            else -> false
        }
        val impactPulse = if (heavyCinematic) {
            sin(vfxProgress.coerceIn(0f, 1f) * PI.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        val zoomBoost = when (vfx?.kind) {
            VfxKind.ULTIMATE, VfxKind.COMBO, VfxKind.ZORD_FINISHER -> 0.044f
            VfxKind.MODE_CHANGE, VfxKind.BOSS_PHASE_SHIFT -> 0.032f
            else -> 0.020f
        }
        val cameraZoom = 1.0f + impactPulse * zoomBoost
        val horizonYFraction = (baseHorizon - impactPulse * 0.010f).coerceIn(0.45f, 0.62f)
        val vanishingXFrac = (0.50f + turnLean + ambientSway).coerceIn(0.45f, 0.55f)

        val horizonPx = safeH * horizonYFraction
        val groundTopY = (horizonPx + safeH * 0.012f).coerceIn(safeH * 0.46f, safeH * 0.65f)
        val groundBottomY = safeH * 0.972f

        val parallaxX = (turnLean * 0.72f + ambientSway) * safeW * 0.58f
        val parallaxY = sin(animPhase * 2f * PI.toFloat() + 0.9f) * safeH * 0.003f * environment.parallaxIntensity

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
     * Computes responsive base sprite scale for standard Ranger/Enemy battles on the straight-on plane.
     * Zoomed out by 15% ([BATTLEFIELD_ZOOM_OUT_FACTOR]) so more of the scenic battlefield and 6v6
     * squad formations remain cleanly visible.
     */
    fun computeBaseSpriteScale(
        stageWidthPx: Float,
        stageHeightPx: Float,
        isCrowdedGrid: Boolean,
    ): Float {
        val gridFitScale = min(stageWidthPx / 326f, stageHeightPx / 246f)
            .coerceIn(1.16f, 2.52f)
        val rawScale = if (isCrowdedGrid) {
            gridFitScale * 0.93f
        } else {
            (gridFitScale * 1.05f).coerceAtMost((stageHeightPx / 218f).coerceAtLeast(1.35f))
        }
        return rawScale * BATTLEFIELD_ZOOM_OUT_FACTOR
    }

    /**
     * Computes responsive colossal sprite scale for Zords, Megazords, and Giant Kaiju.
     * Zoomed out by 15% ([BATTLEFIELD_ZOOM_OUT_FACTOR]) for both single-Zord and multi-Zord battles.
     */
    fun computeColossalSpriteScale(
        stageWidthPx: Float,
        stageHeightPx: Float,
        isMultiZordGrid: Boolean,
    ): Float {
        val baseColossal = min(stageWidthPx / 238f, stageHeightPx / 192f)
            .coerceIn(1.58f, 3.10f)
        val rawScale = if (isMultiZordGrid) {
            (baseColossal * 0.76f).coerceIn(1.24f, 2.40f)
        } else {
            baseColossal * 0.92f
        }
        return rawScale * BATTLEFIELD_ZOOM_OUT_FACTOR
    }

    /**
     * Maps a 3x2 tactical grid slot onto the shallow straight-on fighting plane.
     * Preserves all 6 distinct tactical slots per side (Front 0,1,2 / Back 3,4,5 across 3 lanes):
     * - Lane 0 = back fighting depth sub-plane (0.92x scale)
     * - Lane 1 = center fighting line (1.00x scale)
     * - Lane 2 = front fighting depth sub-plane (1.07x scale)
     *
     * Balanced horizontal staggering opens a clean central clash channel for bold weapon arcs,
     * projectiles, and casting circles while keeping every front/back and adjacent-lane silhouette
     * distinct on both Standard Battles and Grid Dungeons.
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
            0 -> 0.22f
            1 -> 0.56f
            else -> 0.90f
        }
        val perspectiveScale = when (lane) {
            0 -> 0.92f
            1 -> 1.00f
            else -> 1.07f
        }

        // Anchor each lane cleanly on the shallow straight-on floor deck below the horizon seam
        val floorSpan = (camera.groundBottomY - camera.horizonYPx).coerceAtLeast(camera.stageHeightPx * 0.28f)
        val laneFloorFrac = when (lane) {
            0 -> 0.14f
            1 -> 0.41f
            else -> 0.68f
        }
        val anchorY = (camera.horizonYPx + floorSpan * laneFloorFrac)
            .coerceIn(camera.horizonYPx + camera.stageHeightPx * 0.045f, camera.stageHeightPx * 0.855f)

        // Straight-on horizontal formation: open center clash channel with clear Front vs Back depth separation
        val baseOffsetFromCenter = if (isFront) {
            when (lane) {
                0 -> 0.175f
                1 -> 0.155f
                else -> 0.140f
            }
        } else {
            when (lane) {
                0 -> 0.358f
                1 -> 0.378f
                else -> 0.398f
            }
        }
        val signedSide = if (isAllySide) -1f else 1f
        val xFrac = (0.50f + signedSide * baseOffsetFromCenter).coerceIn(0.098f, 0.902f)

        val anchor = Offset(camera.stageWidthPx * xFrac, anchorY)
        val footY = (anchor.y + 32f * baseSpriteScale * perspectiveScale)
            .coerceAtMost(camera.groundBottomY)
        return SlotProjection(
            anchor = anchor,
            footAnchor = Offset(anchor.x, footY),
            depthFactor = depthFactor,
            perspectiveScale = perspectiveScale,
        )
    }

    /**
     * Projects every combatant on one side (allies or enemies) onto the straight-on fighting plane,
     * applying subtle depth scaling, grounded contact shadows, and monumental Zord/Megazord framing.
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
        val floorSpan = (camera.groundBottomY - camera.horizonYPx).coerceAtLeast(h * 0.30f)

        return units.mapIndexed { idx, unit ->
            val unitIsColossal = state.inZordPhase || unit.isZord || unit.isMegazord || unit.isGiant
            if (unitIsColossal) {
                if (units.size <= 1) {
                    val xFrac = if (isAllySide) 0.240f else 0.760f
                    val anchorY = (camera.horizonYPx + floorSpan * (if (isAllySide) 0.44f else 0.41f))
                        .coerceIn(camera.horizonYPx + h * 0.08f, h * 0.76f)
                    val anchor = Offset(w * xFrac, anchorY)
                    val pScale = if (unit.isMegazord || unit.isGiant) 1.05f else 0.99f
                    val footY = (anchor.y + 39f * colossalSpriteScale).coerceAtMost(camera.groundBottomY)
                    ProjectedCombatantPlacement(
                        unitId = unit.id,
                        isAlly = isAllySide,
                        anchor = anchor,
                        footAnchor = Offset(anchor.x, footY),
                        depthFactor = 0.65f,
                        perspectiveScale = pScale,
                        shadowRadiusX = (w * 0.148f * BATTLEFIELD_ZOOM_OUT_FACTOR).coerceIn(34f, 84f),
                        shadowRadiusY = (h * 0.036f * BATTLEFIELD_ZOOM_OUT_FACTOR).coerceIn(8f, 21f),
                        zOrder = anchor.y,
                    )
                } else {
                    val slot = (if (unit.gridSlot in 0..2) unit.gridSlot else idx).coerceIn(0, 2)
                    // Spread out multi-Zord & multi-giant stance zones across depth and width
                    // so every Zord and enemy giant has crisp separation and a wide center clash channel.
                    val (xFrac, floorFrac, depth, pScale) = when (slot) {
                        0 -> Quad(if (isAllySide) 0.310f else 0.690f, 0.43f, 0.56f, 1.01f)
                        1 -> Quad(if (isAllySide) 0.125f else 0.875f, 0.14f, 0.22f, 0.91f)
                        else -> Quad(if (isAllySide) 0.165f else 0.835f, 0.74f, 0.90f, 1.08f)
                    }
                    val anchorY = (camera.horizonYPx + floorSpan * floorFrac)
                        .coerceIn(camera.horizonYPx + h * 0.05f, h * 0.865f)
                    val anchor = Offset(w * xFrac, anchorY)
                    val footY = (anchor.y + 35f * colossalSpriteScale * pScale).coerceAtMost(camera.groundBottomY)
                    ProjectedCombatantPlacement(
                        unitId = unit.id,
                        isAlly = isAllySide,
                        anchor = anchor,
                        footAnchor = Offset(anchor.x, footY),
                        depthFactor = depth,
                        perspectiveScale = pScale,
                        shadowRadiusX = (w * 0.105f * pScale * BATTLEFIELD_ZOOM_OUT_FACTOR).coerceIn(24f, 58f),
                        shadowRadiusY = (h * 0.028f * pScale * BATTLEFIELD_ZOOM_OUT_FACTOR).coerceIn(7f, 17f),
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
                    // Flatter, tighter contact shadow ellipses matching a straight-on eye-level fighting camera
                    shadowRadiusX = (w * 0.072f * slotProj.perspectiveScale * tierShadowBoost * BATTLEFIELD_ZOOM_OUT_FACTOR).coerceIn(17f, 45f),
                    shadowRadiusY = (h * 0.019f * slotProj.perspectiveScale * tierShadowBoost * BATTLEFIELD_ZOOM_OUT_FACTOR).coerceIn(5f, 12f),
                    zOrder = slotProj.anchor.y,
                )
            }
        }
    }

    /**
     * Projects Grid Dungeon interactive environmental objects cleanly onto the straight-on stage.
     */
    fun projectEnvObjectAnchor(
        slotPosition: String,
        camera: BattlefieldCameraState,
    ): Offset {
        val w = camera.stageWidthPx
        val h = camera.stageHeightPx
        val horizonY = camera.horizonYPx
        return when (slotPosition.uppercase()) {
            "OVERHEAD_RIGHT" -> Offset(w * 0.74f, (horizonY * 0.48f).coerceIn(h * 0.22f, h * 0.34f))
            "OVERHEAD_LEFT" -> Offset(w * 0.28f, (horizonY * 0.48f).coerceIn(h * 0.22f, h * 0.34f))
            "WALL_MID" -> Offset(w * 0.52f, (horizonY - h * 0.08f).coerceIn(h * 0.36f, h * 0.52f))
            "FLOOR_SWITCH" -> Offset(w * 0.50f, (horizonY + camera.groundPlaneHeightPx * 0.46f).coerceIn(h * 0.68f, h * 0.84f))
            "THRONE_CONDUIT" -> Offset(w * 0.52f, (horizonY + camera.groundPlaneHeightPx * 0.14f).coerceIn(h * 0.54f, h * 0.68f))
            else -> Offset(w * 0.52f, horizonY)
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
