package com.example.combat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AbilityEffectType
import com.example.model.ArchetypeMatchupEngine
import com.example.model.ArchetypeProfile
import com.example.model.MatchupVerdict
import com.example.model.MoveRange
import com.example.model.StatusEffectType
import com.example.model.TacticalGridEngine
import com.example.ui.components.ArchetypeBadgeRow
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CombatStageCanvas(
    state: BattleState,
    onSelectEnemy: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isHitStopped: Boolean = false,
    onSelectAlly: (Int) -> Unit = {},
) {
    val vfxProgress = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "stageAnimations")
    val idlePulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "idlePulse",
    )
    val reticleRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "reticleRotation",
    )
    val pointerBob by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(740, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pointerBob",
    )

    // Brief non-blocking Phase Transition Callout Ribbon whenever player/enemy turn or Zord phase shifts
    var phaseBannerText by remember { mutableStateOf<String?>(null) }
    var phaseBannerColor by remember { mutableStateOf(DragonEmerald) }
    LaunchedEffect(state.isPlayerTurn, state.inZordPhase, state.turnNumber) {
        val label = when {
            state.result != null -> null
            state.inZordPhase && state.isPlayerTurn -> "MEGAZORD PHASE • TURN ${state.turnNumber}"
            state.isPlayerTurn -> "YOUR TURN • ROUND ${state.turnNumber}"
            else -> "ENEMY TURN!"
        }
        phaseBannerText = label
        phaseBannerColor = when {
            !state.isPlayerTurn -> RangerCrimson
            state.inZordPhase -> MorphinGold
            else -> DragonEmerald
        }
        if (label != null) {
            delay(1050L)
            phaseBannerText = null
        }
    }

    // Immediate Special Boss Archetype Phase Transition Alert Banner (auto-hides after 2.6s)
    var visibleBossPhaseAlert by remember { mutableStateOf<BossPhaseAlertState?>(null) }
    LaunchedEffect(state.bossPhaseAlert?.id) {
        val alert = state.bossPhaseAlert
        visibleBossPhaseAlert = alert
        if (alert != null) {
            delay(2600L)
            if (visibleBossPhaseAlert?.id == alert.id) {
                visibleBossPhaseAlert = null
            }
        }
    }

    LaunchedEffect(state.activeVfx?.id) {
        val vfx = state.activeVfx ?: return@LaunchedEffect
        vfxProgress.snapTo(0f)
        val duration = when (vfx.kind) {
            VfxKind.COMBO, VfxKind.ZORD_FINISHER -> 1360
            VfxKind.ZORD_BEAM, VfxKind.SPECIAL, VfxKind.BOSS_PHASE_SHIFT -> 1050
            else -> 760
        }
        vfxProgress.animateTo(1f, animationSpec = tween(durationMillis = duration, easing = LinearEasing))
    }

    LaunchedEffect(isHitStopped, state.activeVfx?.id) {
        val vfx = state.activeVfx ?: return@LaunchedEffect
        if (isHitStopped) {
            vfxProgress.stop()
        } else if (vfxProgress.value < 0.99f) {
            val totalDuration = when (vfx.kind) {
                VfxKind.COMBO, VfxKind.ZORD_FINISHER -> 1360
                VfxKind.ZORD_BEAM, VfxKind.SPECIAL -> 1050
                else -> 760
            }
            val remainingMs = ((1f - vfxProgress.value) * totalDuration).roundToInt().coerceAtLeast(150)
            vfxProgress.animateTo(1f, animationSpec = tween(durationMillis = remainingMs, easing = LinearEasing))
        }
    }

    val vfx = state.activeVfx
    val p = vfxProgress.value
    val density = LocalDensity.current

    // Determine exact currently acting unit ID & active player attacker profile for matchup indicators
    val actingUnitId = remember(state.isPlayerTurn, state.activeAllyIndex, state.allies, state.enemies, vfx?.attackerId) {
        if (state.isPlayerTurn) {
            state.allies.getOrNull(state.activeAllyIndex)?.takeIf { it.isAlive }?.id
                ?: state.allies.firstOrNull { it.isAlive }?.id
        } else {
            val activeAttacker = vfx?.attackerId?.takeIf { id -> state.enemies.any { it.id == id && it.isAlive } }
            activeAttacker ?: state.enemies.filter { it.isAlive }.maxByOrNull { it.spd }?.id
        }
    }
    val activeAllyProfile = remember(state.activeAllyIndex, state.allies) {
        state.allies.getOrNull(state.activeAllyIndex)?.takeIf { it.isAlive }?.archetypeProfile
            ?: state.allies.firstOrNull { it.isAlive }?.archetypeProfile
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianVoid)
            .testTag("combat_stage_canvas"),
    ) {
        val stageWidthPx = with(density) { maxWidth.toPx() }
        val stageHeightPx = with(density) { maxHeight.toPx() }
        val isCrowdedGrid = !state.inZordPhase && (state.allies.size >= 4 || state.enemies.size >= 4)
        val plateWidth = if (isCrowdedGrid) {
            (maxWidth * 0.235f).coerceIn(76.dp, 98.dp)
        } else {
            (maxWidth * 0.29f).coerceIn(94.dp, 122.dp)
        }
        val plateWidthPx = with(density) { plateWidth.toPx() }

        // Smooth step-forward animation value for active ally
        val activeAllyStepFraction by animateFloatAsState(
            targetValue = if (state.isPlayerTurn && !state.isAnimating) 1f else 0f,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
            label = "allyStepForward",
        )

        // Helper mapping 3x2 grid slots (0..2 Frontline, 3..5 Backline) to perspective stage anchors
        fun slotAnchor(slot: Int, isAllySide: Boolean): Offset {
            val isFront = TacticalGridEngine.isFrontSlot(slot)
            val lane = TacticalGridEngine.laneRow(slot)
            val yFrac = when (lane) {
                0 -> 0.26f
                1 -> 0.50f
                else -> 0.74f
            }
            val perspectiveSkew = (lane - 1) * 0.014f
            val xFrac = if (isAllySide) {
                (if (isFront) 0.31f else 0.13f) + perspectiveSkew
            } else {
                (if (isFront) 0.69f else 0.87f) - perspectiveSkew
            }
            return Offset(stageWidthPx * xFrac, stageHeightPx * yFrac)
        }

        // Precompute anchor coordinates shared by Canvas sprites, Nameplates, Target Tap Zones, and Damage Popups
        val allyBasePositions = remember(state.allies.map { it.id to it.gridSlot }, state.inZordPhase, stageWidthPx, stageHeightPx) {
            state.allies.mapIndexed { idx, unit ->
                if (state.inZordPhase || unit.isZord) {
                    Offset(stageWidthPx * 0.25f, stageHeightPx * 0.56f)
                } else {
                    slotAnchor(unit.gridSlot.coerceIn(0, 5), isAllySide = true)
                }
            }
        }

        val enemyBasePositions = remember(state.enemies.map { Triple(it.id, it.gridSlot, it.isGiant) }, state.inZordPhase, stageWidthPx, stageHeightPx) {
            state.enemies.mapIndexed { idx, enemy ->
                if (state.inZordPhase || enemy.isGiant) {
                    Offset(stageWidthPx * 0.74f, stageHeightPx * 0.54f)
                } else {
                    slotAnchor(enemy.gridSlot.coerceIn(0, 5), isAllySide = false)
                }
            }
        }

        // Arena Background with dynamic turn mood vignette
        Image(
            painter = painterResource(id = R.drawable.img_arena_cityscape),
            contentDescription = "Battle Arena",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianVoid.copy(alpha = 0.62f),
                            ObsidianVoid.copy(alpha = 0.34f),
                            ObsidianVoid.copy(alpha = 0.86f),
                        ),
                    ),
                ),
        )
        // Subtle red danger rim glow during Enemy Turn so turn ownership is unmistakable peripherally
        if (!state.isPlayerTurn && state.result == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Transparent,
                                RangerCrimson.copy(alpha = 0.16f + idlePulse * 0.08f),
                            ),
                        ),
                    ),
            )
        }

        // Main Animated Battlefield Canvas (Floor Grid, Spotlights, Articulated Sprites, VFX)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val horizonY = h * 0.34f

            // Atmospheric Morphin Grid horizon & floor perspective lines
            drawLine(
                color = (if (state.isPlayerTurn) DragonEmerald else RangerCrimson).copy(alpha = 0.40f),
                start = Offset(0f, horizonY),
                end = Offset(w, horizonY),
                strokeWidth = 2f,
            )
            for (i in 0..6) {
                val x = w * (i / 6f)
                drawLine(
                    color = MorphinGold.copy(alpha = 0.14f),
                    start = Offset(w * 0.5f + (x - w * 0.5f) * 0.45f, horizonY),
                    end = Offset(x, h),
                    strokeWidth = 1.4f,
                )
            }

            // Draw 6v6 Tactical Grid Floor Pads (Frontline & Backline columns for both sides)
            if (!state.inZordPhase) {
                val padW = w * 0.115f
                val padH = h * 0.085f
                for (slot in 0 until TacticalGridEngine.TOTAL_SLOTS) {
                    val isFront = TacticalGridEngine.isFrontSlot(slot)
                    val aPos = slotAnchor(slot, isAllySide = true)
                    val aOccupied = state.allies.any { it.isAlive && it.gridSlot == slot }
                    drawOval(
                        color = (if (isFront) DragonEmerald else CyberCyan).copy(alpha = if (aOccupied) 0.22f else 0.08f),
                        topLeft = Offset(aPos.x - padW / 2f, aPos.y + padH * 0.22f),
                        size = Size(padW, padH),
                    )
                    drawOval(
                        color = (if (isFront) DragonEmerald else CyberCyan).copy(alpha = if (aOccupied) 0.55f else 0.24f),
                        topLeft = Offset(aPos.x - padW / 2f, aPos.y + padH * 0.22f),
                        size = Size(padW, padH),
                        style = Stroke(width = if (isFront) 1.6f else 1.2f),
                    )

                    val ePos = slotAnchor(slot, isAllySide = false)
                    val eOccupied = state.enemies.any { it.isAlive && it.gridSlot == slot }
                    drawOval(
                        color = (if (isFront) RangerCrimson else MorphinGold).copy(alpha = if (eOccupied) 0.22f else 0.08f),
                        topLeft = Offset(ePos.x - padW / 2f, ePos.y + padH * 0.22f),
                        size = Size(padW, padH),
                    )
                    drawOval(
                        color = (if (isFront) RangerCrimson else MorphinGold).copy(alpha = if (eOccupied) 0.55f else 0.24f),
                        topLeft = Offset(ePos.x - padW / 2f, ePos.y + padH * 0.22f),
                        size = Size(padW, padH),
                        style = Stroke(width = if (isFront) 1.6f else 1.2f),
                    )
                }
            }

            // Compute live animated sprite positions (step-forward + anticipation crouch + dash lunge + hit recoil)
            val liveAllyPositions = state.allies.mapIndexed { idx, unit ->
                val base = allyBasePositions[idx]
                val isActing = unit.id == actingUnitId && unit.isAlive
                val stepForward = if (isActing && state.isPlayerTurn) w * 0.055f * activeAllyStepFraction else 0f
                val isAttacking = vfx != null && vfx.attackerId == unit.id && p < 0.78f
                val lunge = if (isAttacking) {
                    if (p < 0.12f) {
                        // Anticipation pull-back
                        -(p / 0.12f) * (w * 0.03f)
                    } else {
                        val dashP = ((p - 0.12f) / 0.66f).coerceIn(0f, 1f)
                        sin(dashP * PI).toFloat() * (w * 0.24f)
                    }
                } else 0f
                val isHit = vfx != null && unit.id in vfx.targetIds && (isHitStopped || p in 0.22f..0.72f)
                val recoil = if (isHit) -w * 0.025f else 0f
                Offset(base.x + stepForward + lunge + recoil, base.y)
            }

            val liveEnemyPositions = state.enemies.mapIndexed { idx, unit ->
                val base = enemyBasePositions[idx]
                val isActing = unit.id == actingUnitId && unit.isAlive && !state.isPlayerTurn
                val stepForward = if (isActing) -w * 0.04f else 0f
                val isAttacking = vfx != null && vfx.attackerId == unit.id && p < 0.78f
                val lunge = if (isAttacking) {
                    if (p < 0.12f) {
                        (p / 0.12f) * (w * 0.03f)
                    } else {
                        val dashP = ((p - 0.12f) / 0.66f).coerceIn(0f, 1f)
                        -sin(dashP * PI).toFloat() * (w * 0.22f)
                    }
                } else 0f
                val isHit = vfx != null && unit.id in vfx.targetIds && (isHitStopped || p in 0.22f..0.72f)
                val recoil = if (isHit) w * 0.028f else 0f
                Offset(base.x + stepForward + lunge + recoil, base.y)
            }

            // 1. Draw Floor Spotlights & Target Reticle underneath sprites
            state.allies.forEachIndexed { idx, unit ->
                if (unit.isAlive && unit.id == actingUnitId && state.isPlayerTurn) {
                    drawActiveTurnSpotlight(
                        center = liveAllyPositions[idx],
                        isAlly = true,
                        isGiant = unit.isZord,
                        pulsePhase = idlePulse,
                        rotationAngle = reticleRotation,
                    )
                }
            }
            state.enemies.forEachIndexed { idx, unit ->
                if (unit.isAlive) {
                    val pos = liveEnemyPositions[idx]
                    if (unit.id == actingUnitId && !state.isPlayerTurn) {
                        drawActiveTurnSpotlight(
                            center = pos,
                            isAlly = false,
                            isGiant = unit.isGiant || unit.isZord,
                            pulsePhase = idlePulse,
                            rotationAngle = reticleRotation,
                        )
                    }
                    if (idx == state.selectedTargetIndex && state.isPlayerTurn) {
                        drawTargetLockReticle(
                            center = pos,
                            isGiant = unit.isGiant || unit.isZord,
                            pulsePhase = idlePulse,
                            rotationAngle = reticleRotation,
                        )
                    }
                }
            }

            // 2. Draw Articulated Ally Sprites (+ Dash Afterimages & Individualized Poses)
            val baseSpriteScale = if (isCrowdedGrid) 0.90f else 1.12f
            state.allies.forEachIndexed { idx, unit ->
                if (unit.isAlive) {
                    val pos = liveAllyPositions[idx]
                    val isActing = unit.id == actingUnitId && state.isPlayerTurn
                    val isAttacking = vfx != null && vfx.attackerId == unit.id && p < 0.78f
                    val isHit = vfx != null && unit.id in vfx.targetIds && (isHitStopped || p in 0.22f..0.76f)
                    val rangerPose = when {
                        isHit -> Hd2dRangerAnimPose.HIT
                        isAttacking -> when {
                            vfx?.abilityEffectType == AbilityEffectType.SHIELD ||
                                vfx?.abilityEffectType == AbilityEffectType.HEAL -> Hd2dRangerAnimPose.ATTACK_SUPPORT
                            vfx?.kind == VfxKind.SPECIAL || vfx?.kind == VfxKind.COMBO -> Hd2dRangerAnimPose.ATTACK_SPECIAL
                            vfx?.kind == VfxKind.PHYSICAL -> Hd2dRangerAnimPose.ATTACK_RANGED
                            else -> Hd2dRangerAnimPose.ATTACK_MELEE
                        }
                        isActing -> Hd2dRangerAnimPose.SELECTED
                        else -> Hd2dRangerAnimPose.IDLE
                    }
                    if (isAttacking) {
                        drawDashAfterimages(pos, allyBasePositions[idx], unit.primaryColor, unit.isZord)
                    }
                    drawArticulatedCombatUnit(
                        center = pos,
                        unit = unit,
                        isActing = isActing,
                        isHit = isHit,
                        isAttacking = isAttacking,
                        idleWave = (idlePulse + idx * 0.31f) % 1f,
                        scaleMultiplier = if (unit.isZord) 1.14f else if (isActing) baseSpriteScale * 1.10f else baseSpriteScale,
                        rangerPose = rangerPose,
                    )
                }
            }

            // 3. Draw Articulated Enemy Sprites (+ Dash Afterimages)
            state.enemies.forEachIndexed { idx, unit ->
                if (unit.isAlive) {
                    val pos = liveEnemyPositions[idx]
                    val isActing = unit.id == actingUnitId && !state.isPlayerTurn
                    val isAttacking = vfx != null && vfx.attackerId == unit.id && p < 0.78f
                    val isHit = vfx != null && unit.id in vfx.targetIds && (isHitStopped || p in 0.22f..0.76f)
                    if (isAttacking) {
                        drawDashAfterimages(pos, enemyBasePositions[idx], unit.primaryColor, unit.isGiant || unit.isZord)
                    }
                    drawArticulatedCombatUnit(
                        center = pos,
                        unit = unit,
                        isActing = isActing,
                        isHit = isHit,
                        isAttacking = isAttacking,
                        idleWave = (idlePulse + idx * 0.27f + 0.45f) % 1f,
                        scaleMultiplier = if (unit.isGiant || unit.isZord) 1.14f else if (isActing) baseSpriteScale * 1.10f else baseSpriteScale,
                    )
                }
            }

            // 4. Draw Active Attack VFX (Slashes, Beams, Signature Pair Combos)
            if (vfx != null && p < 0.98f) {
                val attackerPos = state.allies.indexOfFirst { it.id == vfx.attackerId }
                    .takeIf { it >= 0 }?.let { liveAllyPositions[it] }
                    ?: state.enemies.indexOfFirst { it.id == vfx.attackerId }
                        .takeIf { it >= 0 }?.let { liveEnemyPositions[it] }
                    ?: Offset(w * 0.25f, h * 0.55f)

                val targetPositions = vfx.targetIds.mapNotNull { tid ->
                    val aIdx = state.allies.indexOfFirst { it.id == tid }
                    if (aIdx >= 0) liveAllyPositions[aIdx]
                    else {
                        val eIdx = state.enemies.indexOfFirst { it.id == tid }
                        if (eIdx >= 0) liveEnemyPositions[eIdx] else null
                    }
                }.ifEmpty { listOf(Offset(w * 0.75f, h * 0.55f)) }

                drawUpgradedCombatVfx(
                    vfx = vfx,
                    p = p,
                    origin = attackerPos,
                    targets = targetPositions,
                    stageSize = size,
                )
            }
        }

        // Spatial On-Stage Unit Nameplates, Turn Pointers, & Direct Tap-To-Target Ally/Enemy Hitboxes
        val activeHasSingleAllySupport = !state.inZordPhase &&
            state.allies.getOrNull(state.activeAllyIndex)?.moves?.any {
                it.isSupport && it.range == MoveRange.ALLY_SINGLE
            } == true

        state.allies.forEachIndexed { idx, unit ->
            if (unit.isAlive) {
                val base = allyBasePositions[idx]
                val isActing = unit.id == actingUnitId && state.isPlayerTurn
                val isSelectedAlly = idx == state.selectedAllyTargetIndex &&
                    state.isPlayerTurn &&
                    activeHasSingleAllySupport
                val headOffsetY = with(density) {
                    if (unit.isZord) 104.dp.toPx() else if (isCrowdedGrid) 66.dp.toPx() else 74.dp.toPx()
                }
                val plateOffsetY = with(density) {
                    if (unit.isZord) 66.dp.toPx() else if (isCrowdedGrid) 42.dp.toPx() else 48.dp.toPx()
                }
                val tapBoxPx = with(density) { 84.dp.toPx() }

                if (!state.inZordPhase) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .offset {
                                IntOffset(
                                    x = (base.x - tapBoxPx / 2f).roundToInt(),
                                    y = (base.y - tapBoxPx * 0.6f).roundToInt(),
                                )
                            }
                            .semantics { contentDescription = "Select ally ${unit.name} for support" }
                            .clickable(
                                role = Role.Button,
                                onClick = { onSelectAlly(idx) },
                            )
                            .testTag("stage_ally_target_$idx"),
                    )
                }

                if (isActing && !state.isAnimating) {
                    StagePointerTag(
                        text = if (isSelectedAlly) "ACTING • BUFF ▼" else "ACTING ▼",
                        accentColor = DragonEmerald,
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (base.x - plateWidthPx * 0.34f).roundToInt().coerceAtLeast(6),
                                    y = (base.y - headOffsetY + pointerBob).roundToInt().coerceAtLeast(6),
                                )
                            },
                    )
                } else if (isSelectedAlly && !state.isAnimating) {
                    StagePointerTag(
                        text = "ALLY TARGET ▼",
                        accentColor = CyberCyan,
                        showTargetIcon = true,
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (base.x - plateWidthPx * 0.36f).roundToInt().coerceAtLeast(6),
                                    y = (base.y - headOffsetY + pointerBob).roundToInt().coerceAtLeast(6),
                                )
                            },
                    )
                }

                SpatialUnitPlate(
                    unit = unit,
                    isHighlighted = isActing || isSelectedAlly,
                    highlightColor = if (isActing) DragonEmerald else CyberCyan,
                    isTarget = isSelectedAlly && !isActing,
                    onClick = if (!state.inZordPhase) { { onSelectAlly(idx) } } else null,
                    modifier = Modifier
                        .width(plateWidth)
                        .offset {
                            IntOffset(
                                x = (base.x - plateWidthPx / 2f).roundToInt()
                                    .coerceIn(6, (stageWidthPx - plateWidthPx - 6).roundToInt().coerceAtLeast(6)),
                                y = (base.y + plateOffsetY).roundToInt()
                                    .coerceIn(6, (stageHeightPx - 86).roundToInt().coerceAtLeast(6)),
                            )
                        },
                )
            }
        }

        state.enemies.forEachIndexed { idx, unit ->
            if (unit.isAlive) {
                val base = enemyBasePositions[idx]
                val isSelected = idx == state.selectedTargetIndex && state.isPlayerTurn
                val isActingEnemy = unit.id == actingUnitId && !state.isPlayerTurn
                val headOffsetY = with(density) {
                    if (unit.isGiant || unit.isZord) 104.dp.toPx() else if (isCrowdedGrid) 66.dp.toPx() else 74.dp.toPx()
                }
                val plateOffsetY = with(density) {
                    if (unit.isGiant || unit.isZord) 66.dp.toPx() else if (isCrowdedGrid) 42.dp.toPx() else 48.dp.toPx()
                }
                val tapBoxPx = with(density) { 92.dp.toPx() }

                // Generous transparent tap target right over the enemy sprite so players can tap the monster itself!
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .offset {
                            IntOffset(
                                x = (base.x - tapBoxPx / 2f).roundToInt(),
                                y = (base.y - tapBoxPx * 0.6f).roundToInt(),
                            )
                        }
                        .semantics { contentDescription = "Target ${unit.name}" }
                        .clickable(
                            role = Role.Button,
                            onClick = { onSelectEnemy(idx) },
                        )
                        .testTag("stage_enemy_target_$idx"),
                )

                if (isActingEnemy) {
                    StagePointerTag(
                        text = "ATTACKING ▼",
                        accentColor = RangerCrimson,
                        modifier = Modifier.offset {
                            IntOffset(
                                x = (base.x - plateWidthPx * 0.38f).roundToInt()
                                    .coerceIn(6, (stageWidthPx - plateWidthPx).roundToInt().coerceAtLeast(6)),
                                y = (base.y - headOffsetY + pointerBob).roundToInt().coerceAtLeast(6),
                            )
                        },
                    )
                } else if (isSelected && !state.isAnimating) {
                    StagePointerTag(
                        text = "TARGET ▼",
                        accentColor = MorphinGold,
                        showTargetIcon = true,
                        modifier = Modifier.offset {
                            IntOffset(
                                x = (base.x - plateWidthPx * 0.34f).roundToInt()
                                    .coerceIn(6, (stageWidthPx - plateWidthPx).roundToInt().coerceAtLeast(6)),
                                y = (base.y - headOffsetY + pointerBob).roundToInt().coerceAtLeast(6),
                            )
                        },
                    )
                }

                SpatialUnitPlate(
                    unit = unit,
                    isHighlighted = isActingEnemy || isSelected,
                    highlightColor = if (isActingEnemy) RangerCrimson else MorphinGold,
                    isTarget = isSelected,
                    activeAttackerProfile = activeAllyProfile,
                    onClick = { onSelectEnemy(idx) },
                    modifier = Modifier
                        .width(plateWidth)
                        .offset {
                            IntOffset(
                                x = (base.x - plateWidthPx / 2f).roundToInt()
                                    .coerceIn(6, (stageWidthPx - plateWidthPx - 6).roundToInt().coerceAtLeast(6)),
                                y = (base.y + plateOffsetY).roundToInt()
                                    .coerceIn(6, (stageHeightPx - 86).roundToInt().coerceAtLeast(6)),
                            )
                        },
                )
            }
        }

        // Spatial Floating Damage, Multi-Hit Breakdown, & CRIT Numbers positioned right over each struck unit
        if (vfx != null && p in 0.18f..0.95f) {
            val liftPx = ((p - 0.18f) / 0.77f * -56f).roundToInt()
            vfx.damageNumbers.entries.forEach { (targetId, dmg) ->
                val anchor = state.enemies.indexOfFirst { it.id == targetId }
                    .takeIf { it >= 0 }?.let { enemyBasePositions[it] }
                    ?: state.allies.indexOfFirst { it.id == targetId }
                        .takeIf { it >= 0 }?.let { allyBasePositions[it] }
                    ?: Offset(stageWidthPx * 0.5f, stageHeightPx * 0.45f)
                val hits = vfx.perHitDamages[targetId].orEmpty()
                val isMultiHit = hits.size > 1

                Surface(
                    color = ObsidianVoid.copy(alpha = 0.86f),
                    border = BorderStroke(1.5.dp, if (vfx.isCrit || isMultiHit) MorphinGold else RangerCrimson),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.offset {
                        IntOffset(
                            x = (anchor.x - 52f).roundToInt().coerceIn(8, (stageWidthPx - 132f).roundToInt().coerceAtLeast(8)),
                            y = (anchor.y - 58f + liftPx).roundToInt().coerceAtLeast(8),
                        )
                    },
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        if (isMultiHit) {
                            Text(
                                text = "${hits.size}x HIT • ${hits.joinToString(" ") { "-$it" }}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyberCyan,
                                maxLines = 1,
                            )
                        }
                        Text(
                            text = if (vfx.isCrit) "CRIT -$dmg!" else "-$dmg",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (vfx.isCrit) MorphinGold else Color.White,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
            // Floating EVADED! callouts when accuracy rolls miss (archetype accuracy/evasion)
            vfx.evadedTargetIds.forEach { targetId ->
                val anchor = state.enemies.indexOfFirst { it.id == targetId }
                    .takeIf { it >= 0 }?.let { enemyBasePositions[it] }
                    ?: state.allies.indexOfFirst { it.id == targetId }
                        .takeIf { it >= 0 }?.let { allyBasePositions[it] }
                    ?: Offset(stageWidthPx * 0.5f, stageHeightPx * 0.45f)
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.88f),
                    border = BorderStroke(1.5.dp, CyberCyan),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.offset {
                        IntOffset(
                            x = (anchor.x - 42f).roundToInt().coerceIn(8, (stageWidthPx - 108f).roundToInt().coerceAtLeast(8)),
                            y = (anchor.y - 54f + liftPx).roundToInt().coerceAtLeast(8),
                        )
                    },
                ) {
                    Text(
                        text = "EVADED!",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }

        // Immediate Special Boss Archetype Phase Transition Alert Banner
        AnimatedVisibility(
            visible = visibleBossPhaseAlert != null,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.86f, animationSpec = tween(220)),
            exit = fadeOut(tween(260)) + scaleOut(targetScale = 1.04f, animationSpec = tween(260)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp, start = 12.dp, end = 12.dp),
        ) {
            visibleBossPhaseAlert?.let { alert ->
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.94f),
                    border = BorderStroke(2.dp, MorphinGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .testTag("boss_phase_alert_banner"),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "⚠ ${alert.phaseTitle.uppercase()}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            ArchetypeBadgeRow(profile = alert.newProfile, compact = true)
                        }
                        Text(
                            text = alert.announcement,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Brief Non-Blocking Animated Phase Transition Callout Ribbon
        AnimatedVisibility(
            visible = phaseBannerText != null && vfx == null && visibleBossPhaseAlert == null,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.88f, animationSpec = tween(220)),
            exit = fadeOut(tween(240)) + scaleOut(targetScale = 1.04f, animationSpec = tween(240)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp),
        ) {
            Surface(
                color = ObsidianVoid.copy(alpha = 0.88f),
                border = BorderStroke(1.5.dp, phaseBannerColor),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.testTag("combat_phase_callout"),
            ) {
                Text(
                    text = phaseBannerText.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = phaseBannerColor,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
        }

        // Dramatic Nostalgic Banner Overlay on Combos / Specials / Zord Finishers
        if (vfx?.bannerTitle != null && p < 0.85f) {
            val vfxBorderColor = when (state.equippedAbilityVfxId) {
                "vfx_prismatic_surge" -> CyberCyan
                "vfx_crimson_dragon_flame" -> RangerCrimson
                else -> vfx.primaryColor
            }
            Surface(
                color = ObsidianVoid.copy(alpha = 0.90f),
                border = BorderStroke(2.dp, vfxBorderColor),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp),
            ) {
                Text(
                    text = vfx.bannerTitle.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MorphinGold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
        }

        // Cinematic Finishing Sequence for Hidden 2nd-Stage Zord Boss & Endgame Finishers
        AnimatedVisibility(
            visible = !state.cinematicFinisherTitle.isNullOrBlank(),
            enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.86f, animationSpec = tween(260)),
            exit = fadeOut(tween(260)) + scaleOut(targetScale = 1.05f, animationSpec = tween(260)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                MorphinGold.copy(alpha = 0.34f),
                                RangerCrimson.copy(alpha = 0.28f),
                                ObsidianVoid.copy(alpha = 0.82f),
                            ),
                        ),
                    )
                    .testTag("cinematic_finisher_overlay"),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.94f),
                    border = BorderStroke(
                        width = 2.5.dp,
                        brush = Brush.horizontalGradient(listOf(MorphinGold, CyberCyan, RangerCrimson)),
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(horizontal = 18.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "FINISHING SEQUENCE ENGAGED",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = CyberCyan,
                        )
                        Text(
                            text = state.cinematicFinisherTitle.orEmpty().uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StagePointerTag(
    text: String,
    accentColor: Color,
    showTargetIcon: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = ObsidianVoid.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, accentColor),
        shape = RoundedCornerShape(999.dp),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            if (showTargetIcon) {
                Icon(
                    imageVector = Icons.Filled.GpsFixed,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(11.dp),
                )
            }
            Text(
                text = text,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SpatialUnitPlate(
    unit: CombatUnit,
    isHighlighted: Boolean,
    highlightColor: Color,
    isTarget: Boolean,
    activeAttackerProfile: ArchetypeProfile? = null,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val hpFraction by animateFloatAsState(
        targetValue = (unit.hp.toFloat() / unit.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "hpAnim_${unit.id}",
    )
    val epFraction by animateFloatAsState(
        targetValue = (unit.ep.toFloat() / unit.maxEp.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "epAnim_${unit.id}",
    )

    Surface(
        color = SteelSurface.copy(alpha = 0.90f),
        border = BorderStroke(
            width = if (isHighlighted) 1.5.dp else 1.dp,
            color = if (isHighlighted) highlightColor else Color.White.copy(alpha = 0.16f),
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = unit.name,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    fontWeight = if (isHighlighted) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = if (isTarget) MorphinGold else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                val badgeText = unit.statuses.firstOrNull()?.let { st ->
                    when (st.type) {
                        StatusEffectType.BURN -> "BRN"
                        StatusEffectType.STUN -> "STN"
                        StatusEffectType.ARMOR_BREAK -> "BRK"
                        StatusEffectType.SHIELD -> "SHD"
                        StatusEffectType.SLEEP -> "SLP"
                        StatusEffectType.POISON -> "PSN"
                        StatusEffectType.ATK_UP -> "ATK+"
                        StatusEffectType.DEF_UP -> "DEF+"
                        StatusEffectType.WEAKEN -> "WKN"
                    }
                } ?: if (!unit.isZord && !unit.isGiant) {
                    TacticalGridEngine.slotShortCode(unit.gridSlot)
                } else {
                    unit.enemyTier?.shortLabel
                }
                if (badgeText != null) {
                    val badgeColor = when (unit.statuses.firstOrNull()?.type) {
                        StatusEffectType.STUN -> MorphinGold
                        StatusEffectType.BURN -> Color(0xFFFF7043)
                        StatusEffectType.ARMOR_BREAK -> DangerRed
                        StatusEffectType.SHIELD -> CyberCyan
                        StatusEffectType.SLEEP -> Color(0xFFB388FF)
                        StatusEffectType.POISON -> Color(0xFF00E676)
                        StatusEffectType.ATK_UP -> MorphinGold
                        StatusEffectType.DEF_UP -> CyberCyan
                        StatusEffectType.WEAKEN -> Color(0xFFCE93D8)
                        null -> if (TacticalGridEngine.isFrontSlot(unit.gridSlot)) MorphinGold else CyberCyan
                    }
                    Surface(
                        color = badgeColor.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(3.dp),
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp),
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { hpFraction },
                color = if (unit.isAlly) SuccessGreen else DangerRed,
                trackColor = ObsidianVoid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
            )

            if (unit.isAlly) {
                LinearProgressIndicator(
                    progress = { epFraction },
                    color = if (unit.isZord) MorphinGold else RangerYellow,
                    trackColor = ObsidianVoid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp)),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${unit.hp}/${unit.maxHp}",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary.copy(alpha = 0.82f),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Compact Archetype indicator (and live Advantage/Disadvantage badge on enemy plates)
                    Surface(
                        color = unit.archetypeProfile.primary.color.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(3.dp),
                    ) {
                        Text(
                            text = unit.archetypeProfile.compactLabel,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = unit.archetypeProfile.primary.color,
                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 0.5.dp),
                        )
                    }
                    if (!unit.isAlly && activeAttackerProfile != null) {
                        val matchup = ArchetypeMatchupEngine.evaluate(activeAttackerProfile, unit.archetypeProfile)
                        val indicator = when (matchup.verdict) {
                            MatchupVerdict.ADVANTAGE -> "▲" to DragonEmerald
                            MatchupVerdict.DISADVANTAGE -> "▼" to DangerRed
                            MatchupVerdict.MIXED -> "◆" to MorphinGold
                            MatchupVerdict.NEUTRAL -> null
                        }
                        if (indicator != null) {
                            Text(
                                text = indicator.first,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = indicator.second,
                            )
                        }
                    } else if (unit.isAlly) {
                        Text(
                            text = "${unit.ep}EP",
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = RangerYellow,
                        )
                    }
                }
            }
        }
    }
}
