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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.example.ui.hd2d.drawApprovedPixelAsset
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
import com.example.model.StoryDifficulty
import com.example.model.TacticalGridEngine
import com.example.combat.vfx.CombatUnitVfxSnapshot
import com.example.combat.vfx.CombatVfxEventBridge
import com.example.combat.vfx.CombatVfxManager
import com.example.combat.vfx.HdPixelVfxCanvasRenderer
import com.example.combat.vfx.VfxQualityPreset
import com.example.combat.vfx.VfxSpriteSheetStore
import com.example.combat.vfx.VfxStageMetrics
import com.example.ui.components.ArchetypeBadgeRow
import com.example.ui.components.StatusEffectIconBadge
import com.example.ui.components.ZordMoveClassBadge
import com.example.ui.hd2d.ApprovedRangerBitmapStore
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.theme.ArcadeCabinetDark
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePanelDeep
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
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
    onSelectEnvObject: (String) -> Unit = {},
) {
    val context = LocalContext.current
    remember(context) { ApprovedRangerBitmapStore.init(context) }
    val vfxProgress = remember { Animatable(0f) }

    // Centralized Combat VFX Manager (presentation-only, auto-cleaned on dispose)
    val vfxManager = remember { CombatVfxManager(VfxQualityPreset.HIGH) }
    var vfxDispatchPulse by remember { mutableLongStateOf(0L) }
    var vfxFrameTick by remember { mutableLongStateOf(0L) }
    var prevInZordPhase by remember { mutableStateOf(state.inZordPhase) }
    var prevVictory by remember { mutableStateOf(state.result?.victory == true) }
    var prevUnitSnapshots by remember {
        mutableStateOf((state.allies + state.enemies).associate { it.id to CombatUnitVfxSnapshot.from(it) })
    }

    DisposableEffect(vfxManager) {
        onDispose { vfxManager.clearAll() }
    }

    val combatHdPackages = remember(state.allies, state.enemies) {
        (state.allies + state.enemies).mapNotNull { unit ->
            if (unit.isZord) {
                com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveZordPackage(unit.id, unit.zordFormId)
            } else {
                com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerPackage(unit.id, unit.suitFormId)
            }
        }.distinctBy { it.entityId }
    }
    LaunchedEffect(context, combatHdPackages) {
        if (combatHdPackages.isEmpty()) return@LaunchedEffect
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            com.example.ui.hd2d.anim.HdSpriteAtlasStore.init(context)
            combatHdPackages.forEach { pkg ->
                val combatKeys = if (pkg.entityClass == com.example.ui.hd2d.anim.HdEntityClass.ZORD) {
                    listOf(
                        com.example.ui.hd2d.anim.HdZordAnimState.BATTLE_STANCE.stateKey,
                        com.example.ui.hd2d.anim.HdZordAnimState.DRILL_ATTACK.stateKey,
                        com.example.ui.hd2d.anim.HdZordAnimState.TAIL_ATTACK.stateKey,
                        com.example.ui.hd2d.anim.HdZordAnimState.BASIC_ATTACK.stateKey,
                        com.example.ui.hd2d.anim.HdZordAnimState.HIT_REACTION.stateKey,
                    )
                } else {
                    listOf(
                        com.example.ui.hd2d.anim.HdRangerAnimState.BATTLE_IDLE.stateKey,
                        com.example.ui.hd2d.anim.HdRangerAnimState.BASIC_GRID_ATTACK.stateKey,
                        com.example.ui.hd2d.anim.HdRangerAnimState.WEAPON_ATTACK.stateKey,
                        com.example.ui.hd2d.anim.HdRangerAnimState.UNIQUE_ABILITY.stateKey,
                        com.example.ui.hd2d.anim.HdRangerAnimState.HIT_REACTION.stateKey,
                    )
                }
                com.example.ui.hd2d.anim.HdSpriteAtlasStore.preloadSequences(pkg, combatKeys)
            }
        }
    }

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
    val hdIdlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1150, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "hdIdlePhase",
    )
    var hdStageClockMs by remember { mutableLongStateOf(0L) }
    val speedMult = state.combatSpeedMultiplier.coerceIn(1, 3)
    LaunchedEffect(combatHdPackages.isNotEmpty(), isHitStopped, speedMult) {
        if (combatHdPackages.isEmpty() || isHitStopped) return@LaunchedEffect
        var lastFrameMs = 0L
        while (true) {
            withFrameMillis { nowMs ->
                if (lastFrameMs != 0L) {
                    val deltaMs = (nowMs - lastFrameMs).coerceIn(0L, 64L) * speedMult
                    hdStageClockMs += deltaMs
                }
                lastFrameMs = nowMs
            }
        }
    }
    val reticleRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "reticleRotation",
    )

    // Immediate Special Boss Archetype Phase Transition Alert Banner (auto-hides after 2.6s)
    var visibleBossPhaseAlert by remember { mutableStateOf<BossPhaseAlertState?>(null) }
    LaunchedEffect(state.bossPhaseAlert?.id) {
        val alert = state.bossPhaseAlert
        visibleBossPhaseAlert = alert
        if (alert != null) {
            delay(2600L / speedMult)
            if (visibleBossPhaseAlert?.id == alert.id) {
                visibleBossPhaseAlert = null
            }
        }
    }

    // Bridge authoritative activeVfx events into centralized CombatVfxManager
    LaunchedEffect(state.activeVfx?.id) {
        val vfx = state.activeVfx ?: return@LaunchedEffect
        vfxManager.dispatch(CombatVfxEventBridge.toPrimaryCombatEvent(vfx, state))
        vfxDispatchPulse++
        vfxProgress.snapTo(0f)
        val baseDuration = when (vfx.kind) {
            VfxKind.COMBO, VfxKind.ZORD_FINISHER, VfxKind.ULTIMATE -> 1360
            VfxKind.ZORD_BEAM, VfxKind.ZORD_PHYSICAL, VfxKind.SPECIAL, VfxKind.GRID_POWER, VfxKind.WEAPON_ABILITY, VfxKind.BOSS_PHASE_SHIFT -> 1080
            VfxKind.ENEMY_ABILITY -> 840
            else -> 760
        }
        val duration = (baseDuration / speedMult).coerceAtLeast(180)
        vfxProgress.animateTo(1f, animationSpec = tween(durationMillis = duration, easing = LinearEasing))
        vfxManager.syncExternalProgress(vfx.id, 1f)
    }

    // Bridge reactive read-only state transitions (defeat dissolve, shield shatter, component break, status, Zord summon, victory)
    LaunchedEffect(state.allies, state.enemies, state.inZordPhase, state.result?.victory) {
        val reactiveEvents = CombatVfxEventBridge.diffReactiveEvents(
            prevInZordPhase = prevInZordPhase,
            prevVictory = prevVictory,
            prevUnits = prevUnitSnapshots,
            currentState = state,
        )
        if (reactiveEvents.isNotEmpty()) {
            reactiveEvents.forEach { vfxManager.dispatch(it) }
            vfxDispatchPulse++
        }
        prevInZordPhase = state.inZordPhase
        prevVictory = state.result?.victory == true
        prevUnitSnapshots = (state.allies + state.enemies).associate { it.id to CombatUnitVfxSnapshot.from(it) }
    }

    // Frame-paced VFX timeline runner (pauses automatically when zero effects are active)
    LaunchedEffect(vfxDispatchPulse, isHitStopped, speedMult) {
        if (isHitStopped || vfxManager.activeInstances().isEmpty()) return@LaunchedEffect
        var lastFrameMs = 0L
        while (vfxManager.activeInstances().isNotEmpty()) {
            withFrameMillis { nowMs ->
                if (lastFrameMs != 0L) {
                    val deltaMs = (nowMs - lastFrameMs).coerceIn(0L, 64L) * speedMult
                    vfxManager.advanceTime(deltaMs)
                }
                lastFrameMs = nowMs
                vfxFrameTick = nowMs
            }
        }
    }

    LaunchedEffect(isHitStopped, state.activeVfx?.id, speedMult) {
        val vfx = state.activeVfx ?: return@LaunchedEffect
        if (isHitStopped) {
            vfxProgress.stop()
        } else if (vfxProgress.value < 0.99f) {
            val baseDuration = when (vfx.kind) {
                VfxKind.COMBO, VfxKind.ZORD_FINISHER, VfxKind.ULTIMATE -> 1360
                VfxKind.ZORD_BEAM, VfxKind.ZORD_PHYSICAL, VfxKind.SPECIAL, VfxKind.GRID_POWER, VfxKind.WEAPON_ABILITY, VfxKind.BOSS_PHASE_SHIFT -> 1080
                VfxKind.ENEMY_ABILITY -> 840
                else -> 760
            }
            val totalDuration = (baseDuration / speedMult).coerceAtLeast(180)
            val remainingMs = ((1f - vfxProgress.value) * totalDuration).roundToInt().coerceAtLeast(100)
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
        val stageWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(320f)
        val stageHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(240f)
        val isCrowdedGrid = !state.inZordPhase && (state.allies.size >= 4 || state.enemies.size >= 4)

        // Responsive sprite scale sized to the actual stage dimensions so Rangers, Enemies,
        // Megazords, and Giant Kaiju render large, crisp, and 100% visible without clipping.
        val baseSpriteScale = remember(stageWidthPx, stageHeightPx, isCrowdedGrid) {
            val gridFitScale = kotlin.math.min(stageWidthPx / 345f, stageHeightPx / 255f)
                .coerceIn(1.28f, 2.75f)
            if (isCrowdedGrid) {
                gridFitScale
            } else {
                (gridFitScale * 1.15f).coerceAtMost((stageHeightPx / 225f).coerceAtLeast(1.45f))
            }
        }
        val isMultiZordGrid = state.inZordPhase && (state.allies.size > 1 || state.enemies.size > 1)
        val colossalSpriteScale = remember(stageWidthPx, stageHeightPx, isMultiZordGrid) {
            val baseColossal = kotlin.math.min(stageWidthPx / 260f, stageHeightPx / 210f)
                .coerceIn(1.60f, 3.15f)
            if (isMultiZordGrid) {
                (baseColossal * 0.78f).coerceIn(1.24f, 2.45f)
            } else {
                baseColossal
            }
        }

        // Smooth step-forward animation value for active ally
        val activeAllyStepFraction by animateFloatAsState(
            targetValue = if (state.isPlayerTurn && !state.isAnimating) 1f else 0f,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
            label = "allyStepForward",
        )

        // Helper mapping 3x2 grid slots (0..2 Frontline, 3..5 Backline) to well-spaced stage anchors
        // repositioned downward to make full use of the space freed by the thinner move interface
        // and keep the top sky & popup banners completely clear of sprites.
        fun slotAnchor(slot: Int, isAllySide: Boolean): Offset {
            val isFront = TacticalGridEngine.isFrontSlot(slot)
            val lane = TacticalGridEngine.laneRow(slot)
            val yFrac = when (lane) {
                0 -> 0.40f
                1 -> 0.62f
                else -> 0.84f
            }
            // Stagger backline & frontline slightly per lane so sprites never eclipse one another
            val laneStagger = when (lane) {
                0 -> -0.022f
                1 -> 0.008f
                else -> 0.024f
            }
            val xFrac = if (isAllySide) {
                (if (isFront) 0.35f else 0.14f) + laneStagger
            } else {
                (if (isFront) 0.65f else 0.86f) - laneStagger
            }
            return Offset(stageWidthPx * xFrac, stageHeightPx * yFrac)
        }

        // Precompute anchor coordinates shared by Canvas sprites, Target Tap Zones, and Damage Popups
        val allyBasePositions = remember(state.allies.map { it.id to it.gridSlot }, state.inZordPhase, stageWidthPx, stageHeightPx) {
            state.allies.mapIndexed { idx, unit ->
                if (state.inZordPhase || unit.isZord) {
                    if (state.allies.size <= 1) {
                        Offset(stageWidthPx * 0.26f, stageHeightPx * 0.65f)
                    } else {
                        val slot = (if (unit.gridSlot in 0..2) unit.gridSlot else idx).coerceIn(0, 2)
                        when (slot) {
                            0 -> Offset(stageWidthPx * 0.31f, stageHeightPx * 0.62f)
                            1 -> Offset(stageWidthPx * 0.16f, stageHeightPx * 0.44f)
                            else -> Offset(stageWidthPx * 0.17f, stageHeightPx * 0.81f)
                        }
                    }
                } else {
                    slotAnchor(unit.gridSlot.coerceIn(0, 5), isAllySide = true)
                }
            }
        }

        val enemyBasePositions = remember(state.enemies.map { Triple(it.id, it.gridSlot, it.isGiant) }, state.inZordPhase, stageWidthPx, stageHeightPx) {
            state.enemies.mapIndexed { idx, enemy ->
                if (state.inZordPhase || enemy.isGiant) {
                    if (state.enemies.size <= 1) {
                        Offset(stageWidthPx * 0.74f, stageHeightPx * 0.63f)
                    } else {
                        val slot = (if (enemy.gridSlot in 0..2) enemy.gridSlot else idx).coerceIn(0, 2)
                        when (slot) {
                            0 -> Offset(stageWidthPx * 0.69f, stageHeightPx * 0.62f)
                            1 -> Offset(stageWidthPx * 0.84f, stageHeightPx * 0.44f)
                            else -> Offset(stageWidthPx * 0.83f, stageHeightPx * 0.81f)
                        }
                    }
                } else {
                    slotAnchor(enemy.gridSlot.coerceIn(0, 5), isAllySide = false)
                }
            }
        }

        val envObjAnchors = remember(state.dungeonEnvObjects.map { it.id to it.slotPosition }, stageWidthPx, stageHeightPx) {
            state.dungeonEnvObjects.associate { obj ->
                val anchor = when (obj.slotPosition.uppercase()) {
                    "OVERHEAD_RIGHT" -> Offset(stageWidthPx * 0.74f, stageHeightPx * 0.30f)
                    "OVERHEAD_LEFT" -> Offset(stageWidthPx * 0.28f, stageHeightPx * 0.30f)
                    "WALL_MID" -> Offset(stageWidthPx * 0.54f, stageHeightPx * 0.48f)
                    "FLOOR_SWITCH" -> Offset(stageWidthPx * 0.50f, stageHeightPx * 0.76f)
                    "THRONE_CONDUIT" -> Offset(stageWidthPx * 0.53f, stageHeightPx * 0.59f)
                    else -> Offset(stageWidthPx * 0.52f, stageHeightPx * 0.51f)
                }
                obj.id to anchor
            }
        }

        // HD 32-Bit Pixel-Art Arcade Arena Background with distinct Ranger vs. Zord / Grid Dungeon framing
        Image(
            painter = painterResource(id = state.customBackdropResId ?: R.drawable.img_pixel_arena_cityscape),
            contentDescription = if (state.mode == BattleMode.GRID_DUNGEON) {
                "Grid Dungeon Room Environment"
            } else {
                "HD Pixel-Art Battle Arena"
            },
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        if (state.customBackdropTintHex != 0L) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(state.customBackdropTintHex)),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (state.inZordPhase) {
                            listOf(
                                ObsidianVoid.copy(alpha = 0.62f),
                                RangerCrimson.copy(alpha = 0.14f),
                                ObsidianVoid.copy(alpha = 0.86f),
                            )
                        } else {
                            listOf(
                                ObsidianVoid.copy(alpha = 0.56f),
                                ObsidianVoid.copy(alpha = 0.24f),
                                ObsidianVoid.copy(alpha = 0.82f),
                            )
                        },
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
                                RangerCrimson.copy(alpha = 0.20f + idlePulse * 0.10f),
                            ),
                        ),
                    ),
            )
        }

        // Cinematic background vignette dimming during heavy/special/ultimate attacks
        val isCinematicAttack = vfx != null && when (vfx.kind) {
            VfxKind.ULTIMATE,
            VfxKind.COMBO,
            VfxKind.ZORD_FINISHER,
            VfxKind.GRID_POWER,
            VfxKind.SPECIAL,
            VfxKind.BOSS_PHASE_SHIFT -> true
            else -> false
        }
        if (isCinematicAttack) {
            val cinematicDim = (sin(p.coerceIn(0f, 1f) * PI.toFloat()) * 0.55f).coerceIn(0f, 0.55f)
            if (cinematicDim > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = cinematicDim * 0.60f),
                                    Color.Black.copy(alpha = cinematicDim),
                                ),
                            ),
                        ),
                )
            }
        }

        val activeHasSingleAllySupport = !state.inZordPhase &&
            state.allies.getOrNull(state.activeAllyIndex)?.moves?.any {
                it.isSupport && it.range == MoveRange.ALLY_SINGLE
            } == true

        // Main Animated Battlefield Canvas (Floor Grid, Spotlights, Pedestal HP/EP Bars, Large Sprites, VFX)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val horizonY = h * 0.29f

            // Atmospheric 1990s Arcade Morphin Grid horizon & floor perspective lines
            val horizonColor = when {
                state.inZordPhase -> MorphinGold
                state.isPlayerTurn -> DragonEmerald
                else -> RangerCrimson
            }
            drawLine(
                color = horizonColor.copy(alpha = 0.52f),
                start = Offset(0f, horizonY),
                end = Offset(w, horizonY),
                strokeWidth = 2.5f,
            )
            for (i in 0..6) {
                val x = w * (i / 6f)
                drawLine(
                    color = (if (state.inZordPhase) RangerCrimson else MorphinGold).copy(alpha = 0.18f),
                    start = Offset(w * 0.5f + (x - w * 0.5f) * 0.45f, horizonY),
                    end = Offset(x, h),
                    strokeWidth = 1.5f,
                )
            }
            // Subtle horizontal arcade CRT scanlines over stage
            var sy = 0f
            while (sy < h) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.06f),
                    start = Offset(0f, sy),
                    end = Offset(w, sy),
                    strokeWidth = 1f,
                )
                sy += 6f
            }
            // Distinct Kaiju / Zord Clash top & bottom hazard frame strips
            if (state.inZordPhase) {
                val stripeW = 22f
                var sx = 0f
                var toggle = true
                while (sx < w) {
                    drawRect(
                        color = if (toggle) MorphinGold.copy(alpha = 0.45f) else RangerCrimson.copy(alpha = 0.45f),
                        topLeft = Offset(sx, 0f),
                        size = Size(stripeW, 5f),
                    )
                    sx += stripeW
                    toggle = !toggle
                }
            }

            // Draw 6v6 Tactical Grid Floor Pads (Frontline & Backline columns for both sides)
            if (!state.inZordPhase) {
                val padW = w * 0.135f
                val padH = h * 0.092f
                val padYOffset = 34f * baseSpriteScale
                for (slot in 0 until TacticalGridEngine.TOTAL_SLOTS) {
                    val isFront = TacticalGridEngine.isFrontSlot(slot)
                    val aPos = slotAnchor(slot, isAllySide = true)
                    val aOccupied = state.allies.any { it.isAlive && it.gridSlot == slot }
                    drawOval(
                        color = (if (isFront) DragonEmerald else CyberCyan).copy(alpha = if (aOccupied) 0.22f else 0.07f),
                        topLeft = Offset(aPos.x - padW / 2f, aPos.y + padYOffset - padH * 0.45f),
                        size = Size(padW, padH),
                    )
                    drawOval(
                        color = (if (isFront) DragonEmerald else CyberCyan).copy(alpha = if (aOccupied) 0.55f else 0.20f),
                        topLeft = Offset(aPos.x - padW / 2f, aPos.y + padYOffset - padH * 0.45f),
                        size = Size(padW, padH),
                        style = Stroke(width = if (isFront) 1.8f else 1.2f),
                    )

                    val ePos = slotAnchor(slot, isAllySide = false)
                    val eOccupied = state.enemies.any { it.isAlive && it.gridSlot == slot }
                    drawOval(
                        color = (if (isFront) RangerCrimson else MorphinGold).copy(alpha = if (eOccupied) 0.22f else 0.07f),
                        topLeft = Offset(ePos.x - padW / 2f, ePos.y + padYOffset - padH * 0.45f),
                        size = Size(padW, padH),
                    )
                    drawOval(
                        color = (if (isFront) RangerCrimson else MorphinGold).copy(alpha = if (eOccupied) 0.55f else 0.20f),
                        topLeft = Offset(ePos.x - padW / 2f, ePos.y + padYOffset - padH * 0.45f),
                        size = Size(padW, padH),
                        style = Stroke(width = if (isFront) 1.8f else 1.2f),
                    )
                }
            }

            // Destructible Zord Arena Cracks, Shattered Concrete, & Rising Embers (Visual on ALL difficulties; hazards gated separately)
            if (state.inZordPhase && state.arenaDestructionLevel > 0) {
                val lvl = state.arenaDestructionLevel.coerceIn(1, 3)
                val crackColor = when {
                    state.activeArenaHazard != null -> state.activeArenaHazard.accentColor
                    lvl >= 3 -> DangerRed
                    else -> MorphinGold
                }
                for (cIdx in 0 until (lvl * 3)) {
                    val cx = w * (0.14f + (cIdx * 0.11f) % 0.72f)
                    val cy = h * (0.64f + (cIdx % 3) * 0.08f)
                    val spread = w * (0.04f + lvl * 0.015f)
                    drawOval(
                        color = ObsidianVoid.copy(alpha = 0.55f),
                        topLeft = Offset(cx - spread * 0.6f, cy - spread * 0.18f),
                        size = Size(spread * 1.2f, spread * 0.36f),
                    )
                    drawLine(
                        color = crackColor.copy(alpha = 0.42f + lvl * 0.12f),
                        start = Offset(cx - spread, cy - spread * 0.14f),
                        end = Offset(cx + spread * 0.85f, cy + spread * 0.18f),
                        strokeWidth = 1.6f + lvl * 0.6f,
                    )
                    drawLine(
                        color = crackColor.copy(alpha = 0.34f + lvl * 0.10f),
                        start = Offset(cx, cy - spread * 0.2f),
                        end = Offset(cx - spread * 0.45f, cy + spread * 0.25f),
                        strokeWidth = 1.4f,
                    )
                }
                // Rising sparks/smoke embers in background skyline
                val emberCount = lvl * 5
                for (e in 0 until emberCount) {
                    val drift = ((idlePulse + e * 0.19f) % 1f)
                    val ex = w * ((0.08f + e * 0.07f) % 0.86f)
                    val ey = h * (0.82f - drift * 0.52f)
                    drawCircle(
                        color = (if (e % 2 == 0) MorphinGold else RangerCrimson).copy(alpha = (1f - drift) * (0.30f + lvl * 0.12f)),
                        radius = 1.8f + lvl * 0.8f,
                        center = Offset(ex, ey),
                    )
                }
            }

            // Compute live animated sprite positions (heavy colossal windup/stride/braking for Zords & Megazords)
            val liveAllyPositions = state.allies.mapIndexed { idx, unit ->
                val base = allyBasePositions[idx]
                val isActing = unit.id == actingUnitId && unit.isAlive
                val heavyScale = if (unit.isMegazord) 0.72f else if (unit.isZord) 0.86f else 1.0f
                val stepForward = if (isActing && state.isPlayerTurn) w * 0.045f * activeAllyStepFraction * heavyScale else 0f
                val isAttacking = vfx != null && vfx.attackerId == unit.id && p < 0.82f
                val lunge = if (isAttacking) {
                    val windupEnd = if (unit.isMegazord) 0.20f else 0.12f
                    if (p < windupEnd) {
                        -(p / windupEnd) * (w * if (unit.isZord) 0.042f else 0.03f)
                    } else {
                        val dashP = ((p - windupEnd) / (0.82f - windupEnd)).coerceIn(0f, 1f)
                        val curve = sin(dashP * PI).toFloat()
                        val heavyEase = if (unit.isMegazord) curve * curve else curve
                        heavyEase * (w * if (unit.isMegazord) 0.18f else 0.24f)
                    }
                } else 0f
                val isHit = vfx != null && unit.id in vfx.targetIds && (isHitStopped || p in 0.22f..0.72f)
                val recoil = if (isHit) -w * (if (unit.isBracing) 0.012f else 0.025f) else 0f
                val heavyDrop = if (unit.isZord && unit.isBracing) h * 0.016f else 0f
                Offset(base.x + stepForward + lunge + recoil, base.y + heavyDrop)
            }

            val liveEnemyPositions = state.enemies.mapIndexed { idx, unit ->
                val base = enemyBasePositions[idx]
                val isActing = unit.id == actingUnitId && unit.isAlive && !state.isPlayerTurn
                val stepForward = if (isActing) -w * (if (unit.isGiant) 0.028f else 0.038f) else 0f
                val isAttacking = vfx != null && vfx.attackerId == unit.id && p < 0.80f
                val lunge = if (isAttacking) {
                    val windupEnd = if (unit.isGiant) 0.18f else 0.12f
                    if (p < windupEnd) {
                        (p / windupEnd) * (w * 0.035f)
                    } else {
                        val dashP = ((p - windupEnd) / (0.80f - windupEnd)).coerceIn(0f, 1f)
                        -sin(dashP * PI).toFloat() * (w * if (unit.isGiant) 0.18f else 0.22f)
                    }
                } else 0f
                val isHit = vfx != null && unit.id in vfx.targetIds && (isHitStopped || p in 0.22f..0.72f)
                val recoil = if (isHit) w * (if (unit.isStaggered) 0.042f else 0.028f) else 0f
                val staggerJitter = if (unit.isStaggered) sin(idlePulse * PI * 4f).toFloat() * 4f else 0f
                Offset(base.x + stepForward + lunge + recoil + staggerJitter, base.y)
            }

            // 1. LAYER 1 (FLOOR LAYER — UNDERNEATH ALL SPRITES):
            // Draw Floor Spotlights, Target Reticles, and Under-Foot Pedestal HP/EP Bars BEFORE sprites
            // so zero UI elements or text boxes ever cover any Ranger or Enemy sprite!
            state.allies.forEachIndexed { idx, unit ->
                if (unit.isAlive) {
                    val pos = liveAllyPositions[idx]
                    val isActing = unit.id == actingUnitId && state.isPlayerTurn
                    val isSelectedAlly = idx == state.selectedAllyTargetIndex &&
                        state.isPlayerTurn &&
                        activeHasSingleAllySupport
                    val unitScale = if (unit.isZord) colossalSpriteScale else if (isActing) baseSpriteScale * 1.08f else baseSpriteScale
                    if (isActing) {
                        drawActiveTurnSpotlight(
                            center = pos,
                            isAlly = true,
                            isGiant = unit.isZord,
                            pulsePhase = idlePulse,
                            rotationAngle = reticleRotation,
                            scale = unitScale,
                        )
                    }
                    drawUnitFloorPedestalBars(
                        center = pos,
                        unit = unit,
                        isHighlighted = isActing || isSelectedAlly,
                        highlightColor = if (isActing) DragonEmerald else CyberCyan,
                        scale = unitScale,
                    )
                }
            }
            state.enemies.forEachIndexed { idx, unit ->
                if (unit.isAlive) {
                    val pos = liveEnemyPositions[idx]
                    val isActingEnemy = unit.id == actingUnitId && !state.isPlayerTurn
                    val isSelectedEnemy = idx == state.selectedTargetIndex && state.isPlayerTurn
                    val isColossal = unit.isGiant || unit.isZord
                    val unitScale = if (isColossal) colossalSpriteScale else if (isActingEnemy) baseSpriteScale * 1.08f else baseSpriteScale
                    if (isActingEnemy) {
                        drawActiveTurnSpotlight(
                            center = pos,
                            isAlly = false,
                            isGiant = isColossal,
                            pulsePhase = idlePulse,
                            rotationAngle = reticleRotation,
                            scale = unitScale,
                        )
                    }
                    if (isSelectedEnemy) {
                        drawTargetLockReticle(
                            center = pos,
                            isGiant = isColossal,
                            pulsePhase = idlePulse,
                            rotationAngle = reticleRotation,
                            scale = unitScale,
                        )
                    }
                    drawUnitFloorPedestalBars(
                        center = pos,
                        unit = unit,
                        isHighlighted = isActingEnemy || isSelectedEnemy,
                        highlightColor = if (isActingEnemy) RangerCrimson else MorphinGold,
                        scale = unitScale,
                    )
                }
            }

            // Observe frame tick for smooth centralized VFX redraws
            @Suppress("UNUSED_VARIABLE")
            val frameObserver = vfxFrameTick
            val activeManagedVfx = vfxManager.activeInstances()
            val protectedAllyAnchor = if (!state.inZordPhase && state.protectedAlly != null) {
                Offset(w * 0.22f, h * 0.78f)
            } else {
                null
            }
            val resolveUnitAnchor: (String) -> Offset? = { unitId ->
                val aIdx = state.allies.indexOfFirst { it.id == unitId }
                if (aIdx >= 0) {
                    liveAllyPositions[aIdx]
                } else {
                    val eIdx = state.enemies.indexOfFirst { it.id == unitId }
                    if (eIdx >= 0) {
                        liveEnemyPositions[eIdx]
                    } else if (state.protectedAlly?.id == unitId) {
                        protectedAllyAnchor
                    } else {
                        envObjAnchors[unitId]
                    }
                }
            }
            val resolveUnitScaleRatio: (String) -> Float = { unitId ->
                val unit = state.allies.firstOrNull { it.id == unitId }
                    ?: state.enemies.firstOrNull { it.id == unitId }
                when {
                    unit == null -> 1f
                    unit.isMegazord -> (colossalSpriteScale / baseSpriteScale).coerceIn(1.25f, 1.85f) * 1.12f
                    unit.isZord || unit.isGiant -> (colossalSpriteScale / baseSpriteScale).coerceIn(1.18f, 1.75f)
                    unit.enemyVisualTier == com.example.model.EnemyVisualTier.BOSS -> 1.18f
                    unit.enemyVisualTier == com.example.model.EnemyVisualTier.MAJOR_ELITE -> 1.09f
                    unit.enemyVisualTier == com.example.model.EnemyVisualTier.LESSER_ELITE -> 1.04f
                    else -> 1f
                }
            }
            val topHudClearancePx = with(density) {
                (if (state.inZordPhase && state.lastZordClash != null) 54.dp else 36.dp).toPx()
            }.coerceIn(28f, h * 0.24f)
            val bottomHudClearancePx = with(density) {
                (if (vfx?.bannerTitle != null) 34.dp else 18.dp).toPx()
            }.coerceIn(14f, h * 0.18f)
            val sideHudClearancePx = with(density) { 10.dp.toPx() }.coerceIn(8f, w * 0.08f)
            val vfxStageMetrics = VfxStageMetrics(
                baseUnitSpanPx = (94f * baseSpriteScale).coerceIn(72f, h * 0.52f),
                resolveUnitScale = resolveUnitScaleRatio,
                safeTopPx = topHudClearancePx,
                safeBottomPx = bottomHudClearancePx,
                safeHorizontalPx = sideHudClearancePx,
            )

            // Layer 1B: Floor & Behind-Unit VFX (ground cracks, dust clouds, Zord summon pillars)
            if (activeManagedVfx.isNotEmpty()) {
                with(HdPixelVfxCanvasRenderer) {
                    drawBackgroundVfxPass(
                        instances = activeManagedVfx,
                        quality = vfxManager.qualityPreset,
                        resolveAnchor = resolveUnitAnchor,
                        stageCenter = Offset(w * 0.5f, h * 0.56f),
                        metrics = vfxStageMetrics,
                    )
                }
            }

            // 2. LAYER 2 (UNOBSTRUCTED SPRITE LAYER — SORTED BY Y BACK-TO-FRONT):
            // Draw all living Ally and Enemy sprites sorted by vertical Y position so front-row
            // fighters naturally overlap behind-row floor pads and every sprite is 100% visible.
            data class DepthSortedSprite(
                val y: Float,
                val isAlly: Boolean,
                val index: Int,
                val unit: CombatUnit,
                val livePos: Offset,
                val basePos: Offset,
            )

            val sortedSprites = buildList {
                state.allies.forEachIndexed { idx, unit ->
                    if (unit.isAlive) {
                        add(
                            DepthSortedSprite(
                                y = liveAllyPositions[idx].y,
                                isAlly = true,
                                index = idx,
                                unit = unit,
                                livePos = liveAllyPositions[idx],
                                basePos = allyBasePositions[idx],
                            ),
                        )
                    }
                }
                state.enemies.forEachIndexed { idx, unit ->
                    if (unit.isAlive) {
                        add(
                            DepthSortedSprite(
                                y = liveEnemyPositions[idx].y,
                                isAlly = false,
                                index = idx,
                                unit = unit,
                                livePos = liveEnemyPositions[idx],
                                basePos = enemyBasePositions[idx],
                            ),
                        )
                    }
                }
            }.sortedBy { it.y }

            if (!state.inZordPhase && state.protectedAlly != null && protectedAllyAnchor != null) {
                val guarded = state.protectedAlly
                val guardedHit = guarded.isHit ||
                    (vfx != null && guarded.id in vfx.targetIds && (isHitStopped || p in 0.20f..0.76f))
                val padW = w * 0.16f
                val padH = h * 0.085f
                val padColor = if (guarded.hpFraction <= 0.35f) DangerRed else DragonEmerald
                drawOval(
                    color = padColor.copy(alpha = 0.24f),
                    topLeft = Offset(protectedAllyAnchor.x - padW * 0.5f, protectedAllyAnchor.y + 22f * baseSpriteScale - padH * 0.45f),
                    size = Size(padW, padH),
                )
                drawOval(
                    color = padColor.copy(alpha = 0.72f),
                    topLeft = Offset(protectedAllyAnchor.x - padW * 0.5f, protectedAllyAnchor.y + 22f * baseSpriteScale - padH * 0.45f),
                    size = Size(padW, padH),
                    style = Stroke(width = 2.2f),
                )
                val downedBitmap = ApprovedRangerBitmapStore.loadDrawable(guarded.downedSpriteRes)
                val spriteSpan = 86f * baseSpriteScale
                val recoilX = if (guardedHit) -6f else 0f
                val hitFilter = if (guardedHit) {
                    ColorFilter.colorMatrix(
                        ColorMatrix().apply {
                            setToScale(1.45f, 0.70f, 0.70f, 1f)
                        },
                    )
                } else {
                    null
                }
                if (downedBitmap != null) {
                    drawApprovedPixelAsset(
                        bitmap = downedBitmap,
                        centerX = protectedAllyAnchor.x + recoilX,
                        centerY = protectedAllyAnchor.y - 4f * baseSpriteScale,
                        drawWidthPx = spriteSpan,
                        drawHeightPx = spriteSpan,
                        alpha = if (guarded.isAlive) 1f else 0.35f,
                        colorFilter = hitFilter,
                    )
                } else {
                    drawCircle(
                        color = guarded.accentColor,
                        radius = 18f * baseSpriteScale,
                        center = protectedAllyAnchor,
                    )
                }
            }

            sortedSprites.forEach { entry ->
                val unit = entry.unit
                val pos = entry.livePos
                val idx = entry.index
                if (entry.isAlly) {
                    val isActing = unit.id == actingUnitId && state.isPlayerTurn
                    val isSelfUtility = vfx != null && vfx.attackerId == unit.id && unit.id in vfx.targetIds
                    val isHelpfulVfx = vfx?.abilityEffectType == AbilityEffectType.HEAL ||
                        vfx?.abilityEffectType == AbilityEffectType.SHIELD ||
                        isSelfUtility
                    val isAttacking = vfx != null && vfx.attackerId == unit.id &&
                        (vfx.kind == VfxKind.MODE_CHANGE || p < 0.78f) &&
                        !(unit.isZord && isSelfUtility)
                    val isHit = vfx != null && unit.id in vfx.targetIds && !isHelpfulVfx && (isHitStopped || p in 0.22f..0.76f)
                    val unitScale = if (unit.isZord) colossalSpriteScale else if (isActing) baseSpriteScale * 1.08f else baseSpriteScale
                    val isMoving = kotlin.math.abs(pos.x - entry.basePos.x) > 10f && p < 0.25f
                    val allyHdPkg = if (unit.isZord) {
                        com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveZordPackage(unit.id, unit.zordFormId)
                    } else {
                        com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerPackage(unit.id, unit.suitFormId)
                    }
                    val hasHdPkg = allyHdPkg != null
                    val rangerPose = when {
                        isHit -> Hd2dRangerAnimPose.HIT
                        isAttacking -> when {
                            vfx?.abilityEffectType == AbilityEffectType.SHIELD ||
                                vfx?.abilityEffectType == AbilityEffectType.HEAL -> Hd2dRangerAnimPose.ATTACK_SUPPORT
                            vfx?.kind == VfxKind.SPECIAL || vfx?.kind == VfxKind.GRID_POWER ||
                                vfx?.kind == VfxKind.WEAPON_ABILITY || vfx?.kind == VfxKind.ULTIMATE ||
                                vfx?.kind == VfxKind.COMBO -> Hd2dRangerAnimPose.ATTACK_SPECIAL
                            vfx?.kind == VfxKind.PHYSICAL -> Hd2dRangerAnimPose.ATTACK_RANGED
                            else -> Hd2dRangerAnimPose.ATTACK_MELEE
                        }
                        isActing -> Hd2dRangerAnimPose.SELECTED
                        else -> Hd2dRangerAnimPose.IDLE
                    }
                    val animCategory = when {
                        isHit -> com.example.ui.hd2d.RangerAnimCategory.DAMAGE_REACTION
                        isMoving -> com.example.ui.hd2d.RangerAnimCategory.MOVEMENT
                        isAttacking -> when {
                            vfx?.abilityEffectType == AbilityEffectType.SHIELD ||
                                vfx?.abilityEffectType == AbilityEffectType.HEAL -> com.example.ui.hd2d.RangerAnimCategory.DEFENSIVE_REACTION
                            vfx?.kind == VfxKind.WEAPON_ABILITY -> com.example.ui.hd2d.RangerAnimCategory.WEAPON_ATTACK
                            vfx?.kind == VfxKind.SPECIAL || vfx?.kind == VfxKind.ULTIMATE ||
                                vfx?.kind == VfxKind.COMBO -> com.example.ui.hd2d.RangerAnimCategory.SIGNATURE_ATTACK
                            else -> com.example.ui.hd2d.RangerAnimCategory.BASIC_ATTACK
                        }
                        isActing -> com.example.ui.hd2d.RangerAnimCategory.SELECTION
                        else -> com.example.ui.hd2d.RangerAnimCategory.IDLE
                    }
                    val hdRangerState = if (!unit.isZord) {
                        com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerState(
                            category = if (!unit.isAlive) {
                                com.example.ui.hd2d.RangerAnimCategory.DEFEAT
                            } else if (state.result?.victory == true) {
                                com.example.ui.hd2d.RangerAnimCategory.VICTORY
                            } else {
                                animCategory
                            },
                            pose = rangerPose,
                            isActing = isActing,
                            isAttacking = isAttacking,
                            isHit = isHit,
                            inCombat = true,
                            vfxKind = if (isAttacking) vfx?.kind else null,
                            abilityName = if (isAttacking) (vfx?.abilityName ?: vfx?.bannerTitle) else null,
                        )
                    } else {
                        null
                    }
                    val hdZordState = if (unit.isZord) {
                        com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveZordState(
                            isHit = isHit,
                            isAttacking = isAttacking,
                            isMoving = isMoving,
                            isStaggered = unit.isStaggered,
                            isBracing = unit.isBracing || isSelfUtility,
                            isVictory = state.result?.victory == true,
                            isDefeat = !unit.isAlive,
                            inCombat = true,
                            zordAttackType = if (isAttacking) state.lastZordAttackType else null,
                            abilityName = if (isAttacking) (vfx?.abilityName ?: vfx?.bannerTitle) else null,
                        )
                    } else {
                        null
                    }
                    val allyActiveHdSeq = when {
                        allyHdPkg == null -> null
                        hdZordState != null -> allyHdPkg.sequenceFor(hdZordState)
                        hdRangerState != null -> allyHdPkg.sequenceFor(hdRangerState)
                        else -> null
                    }
                    val allyPacedLoopPhase = com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveLoopPhaseForSequence(
                        sequence = allyActiveHdSeq,
                        elapsedMs = hdStageClockMs,
                        staggerFraction = idx * 0.17f,
                        fallbackLoopPhase = hdIdlePhase + idx * 0.17f,
                    )
                    val animPhase = com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveCombatSpritePhase(
                        isAttacking = isAttacking,
                        isHit = isHit,
                        vfxProgress = p,
                        hdLoopPhase = allyPacedLoopPhase,
                        proceduralLoopPhase = (idlePulse + idx * 0.31f) % 1f,
                        hasHdPackage = hasHdPkg,
                    )
                    if (isAttacking && kotlin.math.abs(pos.x - entry.basePos.x) > 18f && p in 0.12f..0.70f) {
                        val lungeDelta = pos - entry.basePos
                        val ghost1Pos = Offset(pos.x - lungeDelta.x * 0.32f, pos.y)
                        val ghost2Pos = Offset(pos.x - lungeDelta.x * 0.58f, pos.y)
                        drawArticulatedCombatUnit(
                            center = ghost2Pos,
                            unit = unit,
                            isActing = false,
                            isHit = false,
                            isAttacking = isAttacking,
                            idleWave = animPhase,
                            scaleMultiplier = unitScale,
                            rangerPose = rangerPose,
                            animCategory = animCategory,
                            hdRangerAnimState = hdRangerState,
                            hdZordAnimState = hdZordState,
                            alpha = 0.22f,
                        )
                        drawArticulatedCombatUnit(
                            center = ghost1Pos,
                            unit = unit,
                            isActing = false,
                            isHit = false,
                            isAttacking = isAttacking,
                            idleWave = animPhase,
                            scaleMultiplier = unitScale,
                            rangerPose = rangerPose,
                            animCategory = animCategory,
                            hdRangerAnimState = hdRangerState,
                            hdZordAnimState = hdZordState,
                            alpha = 0.42f,
                        )
                    }
                    drawArticulatedCombatUnit(
                        center = pos,
                        unit = unit,
                        isActing = isActing,
                        isHit = isHit,
                        isAttacking = isAttacking,
                        idleWave = animPhase,
                        scaleMultiplier = unitScale,
                        rangerPose = rangerPose,
                        animCategory = animCategory,
                        hdRangerAnimState = hdRangerState,
                        hdZordAnimState = hdZordState,
                    )
                } else {
                    val isActing = unit.id == actingUnitId && !state.isPlayerTurn
                    val isSelfUtility = vfx != null && vfx.attackerId == unit.id && unit.id in vfx.targetIds
                    val isHelpfulVfx = vfx?.abilityEffectType == AbilityEffectType.HEAL ||
                        vfx?.abilityEffectType == AbilityEffectType.SHIELD ||
                        isSelfUtility
                    val isAttacking = vfx != null && vfx.attackerId == unit.id && p < 0.78f && !(unit.isZord && isSelfUtility)
                    val isHit = vfx != null && unit.id in vfx.targetIds && !isHelpfulVfx && (isHitStopped || p in 0.22f..0.76f)
                    val isColossal = unit.isGiant || unit.isZord
                    val tierScaleBoost = when (unit.enemyVisualTier) {
                        com.example.model.EnemyVisualTier.STANDARD -> 1.0f
                        com.example.model.EnemyVisualTier.LESSER_ELITE -> 1.04f
                        com.example.model.EnemyVisualTier.MAJOR_ELITE -> 1.09f
                        com.example.model.EnemyVisualTier.BOSS -> 1.15f
                    }
                    val unitScale = if (isColossal) colossalSpriteScale else (if (isActing) baseSpriteScale * 1.08f else baseSpriteScale) * tierScaleBoost

                    // Distinct visual ground aura & tier presence for Lesser Elite, Major Elite, and Boss units
                    if (!isColossal && unit.enemyVisualTier != com.example.model.EnemyVisualTier.STANDARD) {
                        val auraColor = unit.enemyVisualTier.accentColor
                        val auraR = 30f * unitScale + sin(idlePulse * PI.toFloat() * 2f) * 4f
                        drawOval(
                            color = auraColor.copy(alpha = if (unit.enemyVisualTier == com.example.model.EnemyVisualTier.BOSS) 0.42f else 0.28f),
                            topLeft = Offset(pos.x - auraR, pos.y + 18f * unitScale - auraR * 0.25f),
                            size = Size(auraR * 2f, auraR * 0.50f),
                            style = Stroke(width = if (unit.enemyVisualTier == com.example.model.EnemyVisualTier.BOSS) 4f else 2.6f),
                        )
                        if (unit.enemyVisualTier == com.example.model.EnemyVisualTier.BOSS ||
                            unit.enemyVisualTier == com.example.model.EnemyVisualTier.MAJOR_ELITE
                        ) {
                            drawOval(
                                color = MorphinGold.copy(alpha = 0.24f),
                                topLeft = Offset(pos.x - auraR * 1.18f, pos.y + 18f * unitScale - auraR * 0.30f),
                                size = Size(auraR * 2.36f, auraR * 0.60f),
                                style = Stroke(width = 1.6f),
                            )
                        }
                    }

                    val enemyHdPkg = com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveZordPackage(unit.id, unit.zordFormId)
                    val enemyHasHdZord = enemyHdPkg != null
                    val enemyHdZordState = if (enemyHasHdZord) {
                        com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveZordState(
                            isHit = isHit,
                            isAttacking = isAttacking,
                            isStaggered = unit.isStaggered,
                            isBracing = unit.isBracing || isSelfUtility,
                            isDefeat = !unit.isAlive,
                            inCombat = true,
                            abilityName = if (isAttacking) (vfx?.abilityName ?: vfx?.bannerTitle) else null,
                        )
                    } else {
                        null
                    }
                    val enemyPacedLoopPhase = com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveLoopPhaseForSequence(
                        sequence = if (enemyHdPkg != null && enemyHdZordState != null) enemyHdPkg.sequenceFor(enemyHdZordState) else null,
                        elapsedMs = hdStageClockMs,
                        staggerFraction = idx * 0.23f,
                        fallbackLoopPhase = hdIdlePhase + idx * 0.23f,
                    )
                    val enemyAnimPhase = com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveCombatSpritePhase(
                        isAttacking = isAttacking,
                        isHit = isHit,
                        vfxProgress = p,
                        hdLoopPhase = enemyPacedLoopPhase,
                        proceduralLoopPhase = (idlePulse + idx * 0.27f + 0.45f) % 1f,
                        hasHdPackage = enemyHasHdZord,
                    )

                    if (isAttacking && kotlin.math.abs(pos.x - entry.basePos.x) > 18f && p in 0.12f..0.70f) {
                        val lungeDelta = pos - entry.basePos
                        val ghost1Pos = Offset(pos.x - lungeDelta.x * 0.32f, pos.y)
                        val ghost2Pos = Offset(pos.x - lungeDelta.x * 0.58f, pos.y)
                        drawArticulatedCombatUnit(
                            center = ghost2Pos,
                            unit = unit,
                            isActing = false,
                            isHit = false,
                            isAttacking = isAttacking,
                            idleWave = enemyAnimPhase,
                            scaleMultiplier = unitScale,
                            hdZordAnimState = enemyHdZordState,
                            alpha = 0.22f,
                        )
                        drawArticulatedCombatUnit(
                            center = ghost1Pos,
                            unit = unit,
                            isActing = false,
                            isHit = false,
                            isAttacking = isAttacking,
                            idleWave = enemyAnimPhase,
                            scaleMultiplier = unitScale,
                            hdZordAnimState = enemyHdZordState,
                            alpha = 0.42f,
                        )
                    }

                    drawArticulatedCombatUnit(
                        center = pos,
                        unit = unit,
                        isActing = isActing,
                        isHit = isHit,
                        isAttacking = isAttacking,
                        idleWave = enemyAnimPhase,
                        scaleMultiplier = unitScale,
                        hdZordAnimState = enemyHdZordState,
                    )
                }
            }

            // Layer 2A: Grid Dungeon Interactive Environmental Objects (Ceiling Turrets, Breakable Panels, Tactical Switches)
            if (state.dungeonEnvObjects.isNotEmpty()) {
                state.dungeonEnvObjects.forEach { obj ->
                    val pos = envObjAnchors[obj.id] ?: return@forEach
                    val isSelectedObj = state.selectedEnvObjectId == obj.id && obj.isTargetable
                    val isStruck = vfx != null && obj.id in vfx.targetIds && p in 0.18f..0.78f
                    val jitterX = if (isStruck) sin(p * PI * 6f).toFloat() * 5f else 0f
                    val center = Offset(pos.x + jitterX, pos.y)

                    if (isSelectedObj) {
                        drawTargetLockReticle(
                            center = center,
                            isGiant = false,
                            pulsePhase = idlePulse,
                            rotationAngle = reticleRotation,
                            scale = baseSpriteScale * 0.78f,
                        )
                    }

                    when (obj.kind) {
                        com.example.model.DungeonEnvObjectKind.CEILING_TURRET -> {
                            val boxW = 36f * baseSpriteScale
                            val boxH = 22f * baseSpriteScale
                            val bodyColor = if (obj.isDestroyed) Color(0xFF282E3A) else Color(0xFF475569)
                            val accentColor = when {
                                obj.isDestroyed -> Color(0xFF4B5563)
                                isStruck -> Color.White
                                else -> RangerCrimson
                            }
                            drawLine(
                                color = Color(0xFF64748B).copy(alpha = if (obj.isDestroyed) 0.35f else 0.85f),
                                start = Offset(center.x, 0f),
                                end = Offset(center.x, center.y - boxH * 0.4f),
                                strokeWidth = 3f * baseSpriteScale,
                            )
                            drawRect(
                                color = bodyColor.copy(alpha = if (obj.isDestroyed) 0.45f else 0.96f),
                                topLeft = Offset(center.x - boxW * 0.5f, center.y - boxH * 0.5f),
                                size = Size(boxW, boxH),
                            )
                            drawRect(
                                color = accentColor,
                                topLeft = Offset(center.x - boxW * 0.5f, center.y - boxH * 0.5f),
                                size = Size(boxW, boxH),
                                style = Stroke(width = 2.2f),
                            )
                            if (!obj.isDestroyed) {
                                drawCircle(
                                    color = RangerCrimson.copy(alpha = 0.65f + idlePulse * 0.35f),
                                    radius = 5.5f * baseSpriteScale,
                                    center = Offset(center.x - boxW * 0.18f, center.y + 1f),
                                )
                                drawLine(
                                    color = Color(0xFF94A3B8),
                                    start = Offset(center.x - boxW * 0.35f, center.y + 3f),
                                    end = Offset(center.x - boxW * 0.80f, center.y + 8f),
                                    strokeWidth = 4f * baseSpriteScale,
                                )
                            }
                        }
                        com.example.model.DungeonEnvObjectKind.BREAKABLE_PANEL -> {
                            val pw = 34f * baseSpriteScale
                            val ph = 38f * baseSpriteScale
                            val plateAlpha = if (obj.isDestroyed) 0.25f else 0.95f
                            drawRect(
                                color = Color(0xFF334155).copy(alpha = plateAlpha),
                                topLeft = Offset(center.x - pw * 0.5f, center.y - ph * 0.5f),
                                size = Size(pw, ph),
                            )
                            drawRect(
                                color = (if (obj.isDestroyed) BorderSteel else MorphinGold).copy(alpha = plateAlpha),
                                topLeft = Offset(center.x - pw * 0.5f, center.y - ph * 0.5f),
                                size = Size(pw, ph),
                                style = Stroke(width = 2.2f),
                            )
                            if (!obj.isDestroyed) {
                                drawLine(
                                    color = MorphinGold.copy(alpha = 0.72f),
                                    start = Offset(center.x - pw * 0.36f, center.y - ph * 0.36f),
                                    end = Offset(center.x + pw * 0.36f, center.y + ph * 0.36f),
                                    strokeWidth = 2.2f,
                                )
                                if (obj.hpFraction < 0.75f) {
                                    drawLine(
                                        color = CyberCyan,
                                        start = Offset(center.x + pw * 0.30f, center.y - ph * 0.32f),
                                        end = Offset(center.x - pw * 0.24f, center.y + ph * 0.26f),
                                        strokeWidth = 2f,
                                    )
                                }
                            }
                        }
                        com.example.model.DungeonEnvObjectKind.ENV_SWITCH -> {
                            val swR = 16f * baseSpriteScale
                            val switchColor = when {
                                obj.isActivated -> SuccessGreen
                                !obj.isUnlocked -> Color(0xFF4B5563)
                                else -> CyberCyan
                            }
                            drawCircle(
                                color = ObsidianVoid.copy(alpha = 0.88f),
                                radius = swR,
                                center = center,
                            )
                            drawCircle(
                                color = switchColor.copy(alpha = if (obj.isUnlocked && !obj.isActivated) 0.65f + idlePulse * 0.35f else 0.9f),
                                radius = swR * 0.72f,
                                center = center,
                                style = Stroke(width = 2.6f),
                            )
                            drawCircle(
                                color = switchColor.copy(alpha = if (obj.isActivated) 0.95f else if (obj.isUnlocked) 0.75f else 0.30f),
                                radius = swR * 0.36f,
                                center = center,
                            )
                        }
                        com.example.model.DungeonEnvObjectKind.HAZARD_VENT -> {
                            val vw = 30f * baseSpriteScale
                            val vh = 20f * baseSpriteScale
                            drawRect(
                                color = Color(0xFF1F2937).copy(alpha = if (obj.isDestroyed) 0.35f else 0.92f),
                                topLeft = Offset(center.x - vw * 0.5f, center.y - vh * 0.5f),
                                size = Size(vw, vh),
                            )
                            drawRect(
                                color = if (obj.isDestroyed) BorderSteel else RangerYellow,
                                topLeft = Offset(center.x - vw * 0.5f, center.y - vh * 0.5f),
                                size = Size(vw, vh),
                                style = Stroke(width = 2f),
                            )
                        }
                    }

                    // Compact HP bar above destructible props
                    if (!obj.isDestroyed && obj.kind != com.example.model.DungeonEnvObjectKind.ENV_SWITCH) {
                        val barW = 36f * baseSpriteScale
                        val barH = 4.5f * baseSpriteScale
                        val barTop = center.y + 20f * baseSpriteScale
                        drawRect(
                            color = ObsidianVoid.copy(alpha = 0.88f),
                            topLeft = Offset(center.x - barW * 0.5f, barTop),
                            size = Size(barW, barH),
                        )
                        drawRect(
                            color = if (obj.kind == com.example.model.DungeonEnvObjectKind.CEILING_TURRET) RangerCrimson else MorphinGold,
                            topLeft = Offset(center.x - barW * 0.5f, barTop),
                            size = Size(barW * obj.hpFraction, barH),
                        )
                    }
                }
            }

            // Layer 2B: Non-Color-Only Geometric Status Indicators (VFX 06) cleanly above sprites
            with(HdPixelVfxCanvasRenderer) {
                state.allies.forEachIndexed { idx, unit ->
                    if (unit.isAlive && unit.statuses.isNotEmpty()) {
                        val unitScale = if (unit.isZord) colossalSpriteScale else baseSpriteScale
                        drawSustainedStatusIndicators(
                            unit = unit,
                            unitCenter = liveAllyPositions[idx],
                            unitScale = unitScale,
                            pulsePhase = idlePulse,
                            safeTopPx = vfxStageMetrics.safeTopPx,
                        )
                    }
                }
                state.enemies.forEachIndexed { idx, unit ->
                    if (unit.isAlive && unit.statuses.isNotEmpty()) {
                        val unitScale = if (unit.isGiant || unit.isZord) colossalSpriteScale else baseSpriteScale
                        drawSustainedStatusIndicators(
                            unit = unit,
                            unitCenter = liveEnemyPositions[idx],
                            unitScale = unitScale,
                            pulsePhase = idlePulse,
                            safeTopPx = vfxStageMetrics.safeTopPx,
                        )
                    }
                }
            }

            // 3. LAYER 3: Exclusive Centralized HD Pixel-Art Combat VFX Manager Pass
            if (activeManagedVfx.isNotEmpty()) {
                with(HdPixelVfxCanvasRenderer) {
                    drawForegroundVfxPass(
                        instances = activeManagedVfx,
                        quality = vfxManager.qualityPreset,
                        resolveAnchor = resolveUnitAnchor,
                        stageCenter = Offset(w * 0.5f, h * 0.55f),
                        spriteSheetLookup = { resName -> VfxSpriteSheetStore.resolve(context, resName) },
                        metrics = vfxStageMetrics,
                    )
                }
            }
        }

        // Transparent Direct Tap-To-Target Hitboxes over Ally & Enemy Sprites (Zero Visual Obstruction!)
        val allyTapSizeDp = if (isCrowdedGrid) 88.dp else 104.dp
        val allyTapBoxPx = with(density) { allyTapSizeDp.toPx() }
        state.allies.forEachIndexed { idx, unit ->
            if (unit.isAlive && (!state.inZordPhase || state.allies.size > 1)) {
                val base = allyBasePositions[idx]
                Box(
                    modifier = Modifier
                        .size(allyTapSizeDp)
                        .offset {
                            IntOffset(
                                x = (base.x - allyTapBoxPx / 2f).roundToInt(),
                                y = (base.y - allyTapBoxPx * 0.58f).roundToInt(),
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
        }

        val enemyTapSizeDp = when {
            isCrowdedGrid -> 92.dp
            isMultiZordGrid -> 96.dp
            else -> 112.dp
        }
        val enemyTapBoxPx = with(density) { enemyTapSizeDp.toPx() }
        state.enemies.forEachIndexed { idx, unit ->
            if (unit.isAlive) {
                val base = enemyBasePositions[idx]
                Box(
                    modifier = Modifier
                        .size(enemyTapSizeDp)
                        .offset {
                            IntOffset(
                                x = (base.x - enemyTapBoxPx / 2f).roundToInt(),
                                y = (base.y - enemyTapBoxPx * 0.58f).roundToInt(),
                            )
                        }
                        .semantics { contentDescription = "Target ${unit.name}" }
                        .clickable(
                            role = Role.Button,
                            onClick = { onSelectEnemy(idx) },
                        )
                        .testTag("stage_enemy_target_$idx"),
                )
            }
        }

        // Interactive Hitboxes for Grid Dungeon Environmental Objects (>=48.dp touch target)
        val envTapSizeDp = 56.dp
        val envTapBoxPx = with(density) { envTapSizeDp.toPx() }
        state.dungeonEnvObjects.forEach { obj ->
            val anchor = envObjAnchors[obj.id]
            if (obj.isTargetable && anchor != null) {
                Box(
                    modifier = Modifier
                        .size(envTapSizeDp)
                        .offset {
                            IntOffset(
                                x = (anchor.x - envTapBoxPx / 2f).roundToInt().coerceIn(0, (stageWidthPx - envTapBoxPx).roundToInt().coerceAtLeast(0)),
                                y = (anchor.y - envTapBoxPx / 2f).roundToInt().coerceIn(0, (stageHeightPx - envTapBoxPx).roundToInt().coerceAtLeast(0)),
                            )
                        }
                        .semantics { contentDescription = "Target ${obj.name}" }
                        .clickable(
                            role = Role.Button,
                            onClick = { onSelectEnvObject(obj.id) },
                        )
                        .testTag("stage_env_target_${obj.id}"),
                )
            }
        }

        if (!state.inZordPhase && state.protectedAlly != null) {
            val guarded = state.protectedAlly
            val hudColor = pokemonStyleHpColor(guarded.hpFraction)
            Surface(
                color = ArcadeCabinetDark.copy(alpha = 0.94f),
                border = BorderStroke(1.5.dp, hudColor),
                shape = ArcadePixelShapeSmall,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 8.dp, bottom = 22.dp)
                    .testTag("protected_ally_hud"),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "PROTECT ${guarded.name.uppercase()}",
                            fontFamily = PixelifySansFamily,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ArcadeNeonGold,
                            maxLines = 1,
                        )
                        Text(
                            text = "${guarded.hp}/${guarded.maxHp}",
                            fontFamily = PixelifySansFamily,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = hudColor,
                            maxLines = 1,
                        )
                    }
                    PokemonArcadeHealthBar(
                        hpFraction = guarded.hpFraction,
                        modifier = Modifier.width(132.dp),
                    )
                }
            }
        }

        // Docked Top-Edge Tactical Lock-On Telemetry Strip (Sits in the top sky margin above all sprites!)
        val displayedAlly = remember(state.allies, state.activeAllyIndex, state.selectedAllyTargetIndex, activeHasSingleAllySupport) {
            if (activeHasSingleAllySupport) {
                state.allies.getOrNull(state.selectedAllyTargetIndex)?.takeIf { it.isAlive }
                    ?: state.allies.getOrNull(state.activeAllyIndex)?.takeIf { it.isAlive }
                    ?: state.allies.firstOrNull { it.isAlive }
            } else {
                state.allies.getOrNull(state.activeAllyIndex)?.takeIf { it.isAlive }
                    ?: state.allies.firstOrNull { it.isAlive }
            }
        }
        val displayedEnemy = remember(state.enemies, state.selectedTargetIndex, actingUnitId, state.isPlayerTurn) {
            if (!state.isPlayerTurn) {
                state.enemies.firstOrNull { it.id == actingUnitId && it.isAlive }
                    ?: state.enemies.getOrNull(state.selectedTargetIndex)?.takeIf { it.isAlive }
                    ?: state.enemies.firstOrNull { it.isAlive }
            } else {
                state.enemies.getOrNull(state.selectedTargetIndex)?.takeIf { it.isAlive }
                    ?: state.enemies.firstOrNull { it.isAlive }
            }
        }

        var inspectedSkyStatus by remember { mutableStateOf<ActiveStatus?>(null) }

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            TacticalStageSkyTelemetryBar(
                ally = displayedAlly,
                allyIsSupportTarget = activeHasSingleAllySupport &&
                    displayedAlly?.id == state.allies.getOrNull(state.selectedAllyTargetIndex)?.id,
                enemy = displayedEnemy,
                activeAttackerProfile = activeAllyProfile,
                isEnemyTurn = !state.isPlayerTurn,
                inZordPhase = state.inZordPhase,
                onInspectStatus = { inspectedSkyStatus = it },
                modifier = Modifier.fillMaxWidth(),
            )
            if (state.inZordPhase && state.lastZordClash != null) {
                val clash = state.lastZordClash
                Surface(
                    color = ArcadeCabinetDark.copy(alpha = 0.92f),
                    border = BorderStroke(1.2.dp, clash.outcome.accentColor.copy(alpha = 0.90f)),
                    shape = ArcadePixelShapeSmall,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .testTag("zord_last_clash_badge"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "LAST CLASH",
                            fontFamily = PixelifySansFamily,
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                        )
                        ZordMoveClassBadge(classification = clash.playerClassification, compact = true)
                        Text(
                            text = "VS",
                            fontFamily = PixelifySansFamily,
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                        )
                        ZordMoveClassBadge(classification = clash.enemyClassification, compact = true)
                        Text(
                            text = clash.outcome.shortBadge,
                            fontFamily = PixelifySansFamily,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = clash.outcome.accentColor,
                        )
                    }
                }
            }
        }

        inspectedSkyStatus?.let { activeSt ->
            StatusInspectorDialog(
                status = activeSt,
                onDismiss = { inspectedSkyStatus = null },
            )
        }

        // Spatial Floating Damage, Multi-Hit Breakdown, & CRIT Numbers positioned high above struck units
        if (vfx != null && p in 0.18f..0.95f) {
            val liftPx = ((p - 0.18f) / 0.77f * -48f).roundToInt()
            val headClearancePx = (52f * baseSpriteScale).roundToInt()
            vfx.damageNumbers.entries.forEach { (targetId, dmg) ->
                val anchor = state.enemies.indexOfFirst { it.id == targetId }
                    .takeIf { it >= 0 }?.let { enemyBasePositions[it] }
                    ?: state.allies.indexOfFirst { it.id == targetId }
                        .takeIf { it >= 0 }?.let { allyBasePositions[it] }
                    ?: state.protectedAlly?.takeIf { it.id == targetId }
                        ?.let { Offset(stageWidthPx * 0.22f, stageHeightPx * 0.78f) }
                    ?: envObjAnchors[targetId]
                    ?: Offset(stageWidthPx * 0.5f, stageHeightPx * 0.45f)
                val hits = vfx.perHitDamages[targetId].orEmpty()
                val isMultiHit = hits.size > 1

                Surface(
                    color = ObsidianVoid.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, if (vfx.isCrit || isMultiHit) MorphinGold else RangerCrimson),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.offset {
                        IntOffset(
                            x = (anchor.x - 46f).roundToInt().coerceIn(8, (stageWidthPx - 124f).roundToInt().coerceAtLeast(8)),
                            y = (anchor.y - headClearancePx + liftPx).roundToInt().coerceAtLeast(40),
                        )
                    },
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    ) {
                        if (isMultiHit) {
                            Text(
                                text = "${hits.size}x HIT",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyberCyan,
                                maxLines = 1,
                            )
                        }
                        Text(
                            text = if (vfx.isCrit) "CRIT -$dmg!" else "-$dmg",
                            style = MaterialTheme.typography.labelLarge,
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
                    ?: state.protectedAlly?.takeIf { it.id == targetId }
                        ?.let { Offset(stageWidthPx * 0.22f, stageHeightPx * 0.78f) }
                    ?: envObjAnchors[targetId]
                    ?: Offset(stageWidthPx * 0.5f, stageHeightPx * 0.45f)
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, CyberCyan),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.offset {
                        IntOffset(
                            x = (anchor.x - 38f).roundToInt().coerceIn(8, (stageWidthPx - 100f).roundToInt().coerceAtLeast(8)),
                            y = (anchor.y - headClearancePx + liftPx).roundToInt().coerceAtLeast(40),
                        )
                    },
                ) {
                    Text(
                        text = "EVADED!",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }
        }

        // Immediate Special Boss Archetype Phase Transition Alert Banner (docked at top sky edge)
        AnimatedVisibility(
            visible = visibleBossPhaseAlert != null,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.86f, animationSpec = tween(220)),
            exit = fadeOut(tween(260)) + scaleOut(targetScale = 1.04f, animationSpec = tween(260)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 34.dp, start = 12.dp, end = 12.dp),
        ) {
            visibleBossPhaseAlert?.let { alert ->
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.92f),
                    border = BorderStroke(1.5.dp, MorphinGold),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .testTag("boss_phase_alert_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "⚠ ${alert.phaseTitle.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        ArchetypeBadgeRow(profile = alert.newProfile, compact = true)
                    }
                }
            }
        }

        // Slim Combo / Finisher Callout Ribbon docked at the bottom frame border below all sprites
        if (vfx?.bannerTitle != null && p < 0.85f) {
            val equippedVfxDef = com.example.model.ProfileCatalog.getCosmetic(state.equippedAbilityVfxId)
            val vfxBorderColor = equippedVfxDef?.accentColor ?: vfx.primaryColor
            Surface(
                color = ObsidianVoid.copy(alpha = 0.84f),
                border = BorderStroke(1.5.dp, vfxBorderColor),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp),
            ) {
                Text(
                    text = vfx.bannerTitle.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MorphinGold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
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

/**
 * Option B 1990s Arcade HD-2D information bubbles docked in the top sky margin of the battlefield stage.
 * Pairs Pokémon-style color-shifting health bars (Green >50%, Amber 21%..50%, Crimson <=20%) with
 * clean numerical HP readouts, status badges, and archetype matchup indicators without covering sprites.
 */
@Composable
private fun TacticalStageSkyTelemetryBar(
    ally: CombatUnit?,
    allyIsSupportTarget: Boolean,
    enemy: CombatUnit?,
    activeAttackerProfile: ArchetypeProfile?,
    isEnemyTurn: Boolean,
    inZordPhase: Boolean = false,
    onInspectStatus: (ActiveStatus) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left Information Bubble: Active Ranger (or Active Zord)
        if (ally != null) {
            val allyAccent = if (allyIsSupportTarget) ArcadeNeonCyan else DragonEmerald
            val allyHpFraction = (ally.hp.toFloat() / ally.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
            val allyShieldFraction = (ally.barrierShieldHp.toFloat() / ally.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
            val allyHpColor = pokemonStyleHpColor(allyHpFraction)
            Surface(
                color = ArcadeCabinetDark.copy(alpha = 0.92f),
                border = BorderStroke(1.4.dp, allyAccent.copy(alpha = 0.85f)),
                shape = ArcadePixelShapeSmall,
                modifier = Modifier
                    .weight(1f)
                    .testTag("battle_ally_info_bubble"),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.5.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = ally.name.uppercase(),
                            fontFamily = PixelifySansFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        ally.statuses.take(4).forEach { st ->
                            StatusEffectIconBadge(
                                type = st.type,
                                turnsRemaining = st.turnsRemaining,
                                stacks = st.stacks,
                                compact = true,
                                onClick = { onInspectStatus(st) },
                                modifier = Modifier.testTag(
                                    if (inZordPhase || ally.isZord) {
                                        "zord_status_chip_${st.type.name.lowercase()}"
                                    } else {
                                        "ranger_status_chip_${st.type.name.lowercase()}"
                                    },
                                ),
                            )
                        }
                        if (ally.barrierShieldHp > 0) {
                            Text(
                                text = "+${ally.barrierShieldHp}",
                                fontFamily = PixelifySansFamily,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyberCyan,
                            )
                        }
                        Text(
                            text = "${ally.hp}/${ally.maxHp}",
                            fontFamily = PixelifySansFamily,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = allyHpColor,
                            maxLines = 1,
                        )
                    }
                    PokemonArcadeHealthBar(
                        hpFraction = allyHpFraction,
                        shieldFraction = allyShieldFraction,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        // Right Information Bubble: Locked Enemy Target (never reveals upcoming Zord move classification!)
        if (enemy != null) {
            val enemyAccent = if (isEnemyTurn) RangerCrimson else ArcadeNeonGold
            val enemyHpFraction = (enemy.hp.toFloat() / enemy.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
            val enemyShieldFraction = (enemy.barrierShieldHp.toFloat() / enemy.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
            val enemyHpColor = pokemonStyleHpColor(enemyHpFraction)
            val matchupIndicator = if (activeAttackerProfile != null) {
                when (ArchetypeMatchupEngine.evaluate(activeAttackerProfile, enemy.archetypeProfile).verdict) {
                    MatchupVerdict.ADVANTAGE -> "▲" to DragonEmerald
                    MatchupVerdict.DISADVANTAGE -> "▼" to DangerRed
                    MatchupVerdict.MIXED -> "◆" to MorphinGold
                    MatchupVerdict.NEUTRAL -> null
                }
            } else null

            Surface(
                color = ArcadeCabinetDark.copy(alpha = 0.92f),
                border = BorderStroke(1.4.dp, enemyAccent.copy(alpha = 0.88f)),
                shape = ArcadePixelShapeSmall,
                modifier = Modifier
                    .weight(1f)
                    .testTag("battle_enemy_info_bubble"),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.5.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GpsFixed,
                            contentDescription = null,
                            tint = enemyAccent,
                            modifier = Modifier.size(10.dp),
                        )
                        if (enemy.enemyVisualTier != com.example.model.EnemyVisualTier.STANDARD) {
                            Text(
                                text = enemy.enemyVisualTier.shortBadge,
                                fontFamily = PixelifySansFamily,
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Black,
                                color = enemy.enemyVisualTier.accentColor,
                            )
                        }
                        Text(
                            text = enemy.name.uppercase(),
                            fontFamily = PixelifySansFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isEnemyTurn) RangerCrimson else ArcadeNeonGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (inZordPhase && enemy.isStaggered) {
                            Text(
                                text = "STAGGERED",
                                fontFamily = PixelifySansFamily,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                            )
                        } else if (inZordPhase && enemy.maxStagger > 0) {
                            Text(
                                text = "STG ${enemy.staggerMeter}%",
                                fontFamily = PixelifySansFamily,
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyberCyan,
                            )
                        }
                        enemy.statuses.take(4).forEach { st ->
                            StatusEffectIconBadge(
                                type = st.type,
                                turnsRemaining = st.turnsRemaining,
                                stacks = st.stacks,
                                compact = true,
                                onClick = { onInspectStatus(st) },
                                modifier = Modifier.testTag("enemy_status_chip_${st.type.name.lowercase()}"),
                            )
                        }
                        if (matchupIndicator != null) {
                            Text(
                                text = matchupIndicator.first,
                                fontFamily = PixelifySansFamily,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = matchupIndicator.second,
                            )
                        }
                        Text(
                            text = "${enemy.hp}/${enemy.maxHp}",
                            fontFamily = PixelifySansFamily,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = enemyHpColor,
                            maxLines = 1,
                        )
                    }
                    PokemonArcadeHealthBar(
                        hpFraction = enemyHpFraction,
                        shieldFraction = enemyShieldFraction,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

private fun pokemonStyleHpColor(hpFraction: Float): Color = when {
    hpFraction > 0.50f -> Color(0xFF22C55E)
    hpFraction > 0.20f -> Color(0xFFFACC15)
    else -> Color(0xFFEF4444)
}

private fun pokemonStyleHpHighlightColor(hpFraction: Float): Color = when {
    hpFraction > 0.50f -> Color(0xFF86EFAC)
    hpFraction > 0.20f -> Color(0xFFFEF08A)
    else -> Color(0xFFFCA5A5)
}

/**
 * Pokémon-style color-shifting arcade health bar with an inline "HP" pixel badge,
 * 3-stage color shift (Green >50%, Amber 21%..50%, Crimson <=20%), top specular shine,
 * and 25%/50%/75% pixel gauge ticks aligned with the Option B 1990s Arcade HD-2D Art Bible.
 */
@Composable
private fun PokemonArcadeHealthBar(
    hpFraction: Float,
    shieldFraction: Float = 0f,
    modifier: Modifier = Modifier,
) {
    val clampedHp by animateFloatAsState(
        targetValue = hpFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "pokemonHpFill",
    )
    val clampedShield = shieldFraction.coerceIn(0f, 1f)
    val fillColor = pokemonStyleHpColor(clampedHp)
    val highlightColor = pokemonStyleHpHighlightColor(clampedHp)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Surface(
            color = Color(0xFF05070C),
            border = BorderStroke(0.8.dp, ArcadeNeonGold.copy(alpha = 0.80f)),
            shape = ArcadePixelShapeSmall,
        ) {
            Text(
                text = "HP",
                fontFamily = PixelifySansFamily,
                fontSize = 7.sp,
                fontWeight = FontWeight.Black,
                color = ArcadeNeonGold,
                modifier = Modifier.padding(horizontal = 3.5.dp, vertical = 0.5.dp),
            )
        }
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(6.dp),
        ) {
            val w = size.width
            val h = size.height
            // Outer ink-black pixel frame (#05070C)
            drawRect(
                color = Color(0xFF05070C),
                topLeft = Offset.Zero,
                size = Size(w, h),
            )
            // Missing HP recessed track
            val inset = 1.dp.toPx()
            val trackW = (w - inset * 2f).coerceAtLeast(1f)
            val trackH = (h - inset * 2f).coerceAtLeast(1f)
            drawRect(
                color = Color(0xFF161E31),
                topLeft = Offset(inset, inset),
                size = Size(trackW, trackH),
            )
            if (clampedHp > 0f) {
                val fillW = (trackW * clampedHp).coerceAtLeast(2f)
                drawRect(
                    color = fillColor,
                    topLeft = Offset(inset, inset),
                    size = Size(fillW, trackH),
                )
                drawRect(
                    color = highlightColor.copy(alpha = 0.85f),
                    topLeft = Offset(inset, inset),
                    size = Size(fillW, (trackH * 0.32f).coerceAtLeast(1f)),
                )
            }
            if (clampedShield > 0f) {
                val shieldW = (trackW * clampedShield).coerceAtLeast(3f).coerceAtMost(trackW)
                drawRect(
                    color = CyberCyan.copy(alpha = 0.92f),
                    topLeft = Offset(inset, inset),
                    size = Size(shieldW, (trackH * 0.42f).coerceAtLeast(1.2f)),
                )
            }
            // 25% / 50% / 75% arcade pixel ticks
            for (i in 1..3) {
                val tx = inset + trackW * (i * 0.25f)
                drawRect(
                    color = Color(0xFF05070C).copy(alpha = 0.55f),
                    topLeft = Offset(tx - 0.5f, inset),
                    size = Size(1f, trackH),
                )
            }
        }
    }
}

